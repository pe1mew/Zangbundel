// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.platform.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertisingSet
import android.bluetooth.le.AdvertisingSetCallback
import android.bluetooth.le.AdvertisingSetParameters
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.ParcelUuid
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import nl.pe1mew.zangbundel.core.protocol.ProtocolConstants
import nl.pe1mew.zangbundel.core.protocol.Transport
import java.util.UUID

/**
 * The protocol's Transport on Android BLE (architecture A-07, ble-protocol 15.1). The Android rules
 * live here and nowhere else: advertising sets opened until the stack refuses, frames replaced with
 * `setAdvertisingData`, the beacon connectable with the service UUID and never the device name, one
 * continuous scan per gathering with filters on the service UUID and the company identifier.
 *
 * GATT: the server and the client connection are in `AndroidGatt.kt`.
 *
 * Callers hold the runtime permissions before calling: `BLUETOOTH_ADVERTISE`, `BLUETOOTH_SCAN` and
 * `BLUETOOTH_CONNECT` on Android 12 and later, location on Android 8 to 11 for scanning.
 */
@SuppressLint("MissingPermission")
class AndroidTransport(private val context: Context, private val adapter: BluetoothAdapter) : Transport {

    override val capabilities: Transport.Capabilities = Transport.Capabilities(
        peripheralMode = adapter.bluetoothLeAdvertiser != null,
        multipleAdvertisingSets = adapter.isMultipleAdvertisementSupported,
        extendedAdvertising = adapter.isLeExtendedAdvertisingSupported,
        maxAdvertisingDataLength = adapter.leMaximumAdvertisingDataLength,
    )

    private class SetHandle : AdvertisingSetCallback() {
        val started = CompletableDeferred<Int>()
        @Volatile var set: AdvertisingSet? = null
        override fun onAdvertisingSetStarted(advertisingSet: AdvertisingSet?, txPower: Int, status: Int) {
            set = advertisingSet
            started.complete(status)
        }
        val dataSet = AtomicInteger()
        override fun onAdvertisingDataSet(advertisingSet: AdvertisingSet?, status: Int) {
            if (status == ADVERTISE_SUCCESS) dataSet.incrementAndGet()
        }
    }

    /** Diagnostic: data updates the stack confirmed on each legacy data set, Set S first. */
    fun legacyDataConfirmed(): List<Int> = legacySets.map { it.dataSet.get() }

    private var beaconSet: SetHandle? = null
    /** Read by [legacyDataConfirmed] from another thread while [restore] refills it. */
    private val legacySets = CopyOnWriteArrayList<SetHandle>()
    private var extendedSet: SetHandle? = null
    private val advertiser get() = adapter.bluetoothLeAdvertiser ?: throw IllegalStateException("this phone cannot advertise")

    /** Orders the advertising calls and [restore]; the leader's loop and the adapter's broadcast come on different threads. */
    private val advLock = Mutex()
    /**
     * What the leader asked for, apart from the handles that happen to be alive: [restore] opens from this, so
     * that an attempt that failed half way loses nothing for the next one. Guarded by [advLock].
     */
    private var lastBeacon: ByteArray? = null
    private var wantedLegacy = 0
    private var wantedExtended = false
    private val lastFrames = HashMap<Int, ByteArray>()
    private var serverHandler: Transport.ServerHandler? = null
    /**
     * Raised whenever the leader stops something and each time Bluetooth comes back, so that a [restore] asked
     * for before that does nothing more: one restore at a time, and none for a gathering that was stopped.
     */
    private val epoch = AtomicInteger()
    /** True while this transport advertises or serves; then the adapter is watched as it is for a scan. */
    @Volatile private var leading = false

    /** Diagnostic: how often the sets and the server were opened again after Bluetooth came back. */
    @Volatile var restores: Int = 0
        private set
    /** Diagnostic: true when the last such attempt did not bring everything back. */
    @Volatile var restoreFailed: Boolean = false
        private set

    // ---- advertising ----

    override suspend fun setBeacon(beacon: ByteArray) = advLock.withLock {
        val first = lastBeacon == null
        lastBeacon = beacon
        val running = beaconSet?.set
        when {
            // A set that died with Bluetooth takes the call or throws, depending on the phone; either way [restore] sends these bytes.
            running != null -> { runCatching { running.setScanResponseData(manufacturer(beacon)) }; Unit }
            // The start of a gathering: a refusal is the caller's to show.
            first -> try { beaconSet = startBeaconSet(beacon); lead() } catch (e: Throwable) { lastBeacon = null; throw e }
            // A running gathering whose beacon is gone (Bluetooth off, or a restore that failed): not an error of this call.
            else -> runCatching { beaconSet = startBeaconSet(beacon) }.onFailure { restoreFailed = true }.let { }
        }
    }

    private suspend fun startBeaconSet(beacon: ByteArray): SetHandle {
        val advertisement = AdvertiseData.Builder()
            .addServiceUuid(ParcelUuid(SERVICE_UUID))
            .setIncludeDeviceName(false)
            .setIncludeTxPowerLevel(false)
            .build()
        val handle = SetHandle()
        advertiser.startAdvertisingSet(beaconParameters(), advertisement, manufacturer(beacon), null, null, handle)
        val status = started(handle)
        if (status == AdvertisingSetCallback.ADVERTISE_FAILED_TOO_MANY_ADVERTISERS) throw Transport.NoFreeAdvertiser("no free advertiser for the beacon")
        check(status == AdvertisingSetCallback.ADVERTISE_SUCCESS) { "beacon set did not start (status $status)" }
        return handle
    }

    /**
     * Waits for the stack's answer to a start and returns its status, null when none came. A set that is not confirmed is stopped, also when the caller is
     * cancelled while waiting: the stack may have started it, and nobody else holds its handle.
     */
    private suspend fun started(handle: SetHandle): Int? {
        val status = try {
            withTimeoutOrNull(START_TIMEOUT_MS) { handle.started.await() }
        } catch (e: Throwable) {
            stop(handle)
            throw e
        }
        if (status != AdvertisingSetCallback.ADVERTISE_SUCCESS) stop(handle)
        return status
    }

    override suspend fun openLegacyDataSets(max: Int): Int = advLock.withLock {
        while (legacySets.size < max) legacySets += startLegacySet(EMPTY_FRAME) ?: break
        wantedLegacy = legacySets.size
        legacySets.size
    }

    private suspend fun startLegacySet(frame: ByteArray): SetHandle? {
        val handle = SetHandle()
        advertiser.startAdvertisingSet(legacyParameters(), manufacturer(frame), EMPTY, null, null, handle)
        return if (started(handle) == AdvertisingSetCallback.ADVERTISE_SUCCESS) handle else null
    }

    override suspend fun openExtendedDataSet(): Boolean = advLock.withLock {
        if (extendedSet != null) return@withLock true
        if (!capabilities.extendedAdvertising) return@withLock false
        extendedSet = startExtendedSet(EMPTY_FRAME)
        wantedExtended = extendedSet != null
        wantedExtended
    }

    private suspend fun startExtendedSet(frame: ByteArray): SetHandle? {
        val handle = SetHandle()
        advertiser.startAdvertisingSet(extendedParameters(), manufacturer(frame), null, null, null, handle)
        return if (started(handle) == AdvertisingSetCallback.ADVERTISE_SUCCESS) handle else null
    }

    override suspend fun setFrame(set: Int, frame: ByteArray) = advLock.withLock {
        lastFrames[set] = frame
        val handle = if (set == Transport.EXTENDED_SET) extendedSet else legacySets.getOrNull(set)
        // As in [setBeacon]: a set that died with Bluetooth must not end the leader's loop.
        runCatching { handle?.set?.setAdvertisingData(manufacturer(frame)) }
        Unit
    }

    override suspend fun stopAdvertising() = advLock.withLock {
        epoch.incrementAndGet()
        (listOfNotNull(beaconSet, extendedSet) + legacySets).forEach(::stop)
        beaconSet = null
        extendedSet = null
        legacySets.clear()
        lastBeacon = null
        wantedLegacy = 0
        wantedExtended = false
        lastFrames.clear()
        idle()
    }

    /** Stops one set if there is an advertiser to tell; with Bluetooth off the set is gone already. */
    private fun stop(handle: SetHandle) {
        runCatching { adapter.bluetoothLeAdvertiser?.stopAdvertisingSet(handle) }
    }

    /**
     * Android drops every advertising set and the GATT server when Bluetooth is switched off, and brings none
     * back: a leader would show a running campfire that nobody hears. When the adapter is on again, the server,
     * the beacon and as many data sets as the leader had are opened once more, each set with the bytes it sent
     * last (ble-protocol 15.1). Singers keep their registration: the table is the leader's, not the server's.
     * The first try lets go of everything that was open, dead as it is; each try then opens what is missing, and
     * what still is missing is tried again, [RESTORE_TRIES] times in all, without touching what came back.
     * [asked]: the [epoch] this restore was started with.
     */
    private suspend fun restore(asked: Int) {
        repeat(RESTORE_TRIES) { attempt ->
            if (attempt > 0) delay(RESTORE_RETRY_MS)
            val ok = advLock.withLock {
                if (epoch.get() != asked) return
                if (attempt == 0) {
                    runCatching { server?.stop() }
                    server = null
                    (listOfNotNull(beaconSet, extendedSet) + legacySets).forEach(::stop)
                    beaconSet = null
                    extendedSet = null
                    confirmedBefore = legacySets.map { it.dataSet.get() }
                    legacySets.clear()
                }
                val handler = serverHandler
                if (handler != null && server == null) runCatching { server = AndroidGattServer(context, gattScope, handler).also { it.start() } }
                val beacon = lastBeacon
                if (beacon != null && beaconSet == null) runCatching { beaconSet = startBeaconSet(beacon) }
                while (legacySets.size < wantedLegacy) {
                    val i = legacySets.size
                    val handle = runCatching { startLegacySet(lastFrames[i] ?: EMPTY_FRAME) }.getOrNull() ?: break
                    handle.dataSet.set(confirmedBefore.getOrElse(i) { 0 })      // the diagnostic count goes on where it was
                    legacySets += handle
                }
                if (wantedExtended && extendedSet == null) extendedSet = runCatching { startExtendedSet(lastFrames[Transport.EXTENDED_SET] ?: EMPTY_FRAME) }.getOrNull()
                val all = (handler == null || server != null) && (beacon == null || beaconSet != null) &&
                    legacySets.size == wantedLegacy && (!wantedExtended || extendedSet != null)
                restoreFailed = !all
                restores++
                all
            }
            if (ok) return
        }
    }

    /** The diagnostic counts of the sets a [restore] let go of. Guarded by [advLock]. */
    private var confirmedBefore: List<Int> = emptyList()

    private fun lead() = synchronized(scanLock) { leading = true; watch() }
    private fun idle() = synchronized(scanLock) { leading = lastBeacon != null || serverHandler != null; unwatchIfIdle() }

    private fun beaconParameters() = AdvertisingSetParameters.Builder()
        .setLegacyMode(true).setConnectable(true).setScannable(true)
        .setInterval(AdvertisingSetParameters.INTERVAL_LOW)
        .setTxPowerLevel(AdvertisingSetParameters.TX_POWER_HIGH)
        .build()

    /** 7.1, 15.1: legacy data sets non-connectable and scannable, 100 ms. */
    private fun legacyParameters() = AdvertisingSetParameters.Builder()
        .setLegacyMode(true).setConnectable(false).setScannable(true)
        .setInterval(AdvertisingSetParameters.INTERVAL_LOW)
        .setTxPowerLevel(AdvertisingSetParameters.TX_POWER_HIGH)
        .build()

    /** 7.1, 15.1: extended, non-connectable, 1M primary, 2M secondary where supported. */
    private fun extendedParameters() = AdvertisingSetParameters.Builder()
        .setLegacyMode(false).setConnectable(false).setScannable(false)
        .setPrimaryPhy(BluetoothDevice.PHY_LE_1M)
        .setSecondaryPhy(if (adapter.isLe2MPhySupported) BluetoothDevice.PHY_LE_2M else BluetoothDevice.PHY_LE_1M)
        .setInterval(AdvertisingSetParameters.INTERVAL_LOW)
        .setTxPowerLevel(AdvertisingSetParameters.TX_POWER_HIGH)
        .build()

    private fun manufacturer(payload: ByteArray): AdvertiseData = AdvertiseData.Builder()
        .setIncludeDeviceName(false)
        .setIncludeTxPowerLevel(false)
        .addManufacturerData(ProtocolConstants.COMPANY_ID, payload)
        .build()

    // ---- scanning ----

    private val results = MutableSharedFlow<Transport.ScanResult>(
        extraBufferCapacity = 4096,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) { emit(result) }
        override fun onBatchScanResults(batch: MutableList<ScanResult>) { batch.forEach(::emit) }
        override fun onScanFailed(errorCode: Int) { scanFailure = errorCode }
    }

    /**
     * Whether the scan filters run in the Bluetooth controller (15.1) or in the app. Off is a
     * diagnostic: some stacks report fewer results when filters are offloaded. Takes effect at the
     * next [startScan].
     */
    @Volatile var hardwareFilters: Boolean = true

    /** The last scan error code from the stack, for the diagnostics screen; null while none. */
    @Volatile var scanFailure: Int? = null
        private set

    private fun emit(r: ScanResult) {
        val record = r.scanRecord
        val manufacturer = record?.getManufacturerSpecificData(ProtocolConstants.COMPANY_ID)
        val service = record?.serviceUuids?.contains(ParcelUuid(SERVICE_UUID)) == true
        if (manufacturer == null && !service) return      // the app's own filter when the controller's is off
        // The device object keeps the address type a random address needs to be connected to (8.2).
        synchronized(devices) { devices[r.device.address] = r.device }
        results.tryEmit(
            Transport.ScanResult(
                address = Transport.DeviceAddress(r.device.address),
                manufacturerData = manufacturer,
                localName = record?.deviceName,
                serviceUuid = service,
                rssi = r.rssi,
            ),
        )
    }

    override fun scanResults(): Flow<Transport.ScanResult> = results

    /** The mode of the scan the caller asked for and has not stopped; null while none. Guarded by [scanLock]. */
    private var wanted: Transport.ScanMode? = null
    private var watching = false
    private val scanLock = Any()

    /**
     * Android ends every scan when Bluetooth is switched off and starts none when it comes back, so a singer
     * would hear nothing more of its campfire (FR-GATH-10). When the adapter is on again, the scan the caller
     * still wants is started once more, and so is what a leader had on the air ([restore]). The broadcast is the
     * system's own; the receiver is not exported.
     */
    private val adapterWatch = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != BluetoothAdapter.ACTION_STATE_CHANGED) return
            if (intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR) != BluetoothAdapter.STATE_ON) return
            // A start the stack refuses shows as [scanFailure] on the diagnostics screen, like any other.
            synchronized(scanLock) { wanted?.let { mode -> runCatching { begin(mode) }.onFailure { scanFailure = RESTART_FAILED } } }
            if (leading) { val asked = epoch.incrementAndGet(); gattScope.launch { restore(asked) } }
        }
    }

    /** Both under [scanLock]: the receiver is registered while a scan is wanted or this transport leads. */
    private fun watch() {
        if (watching) return
        ContextCompat.registerReceiver(context, adapterWatch, IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED)
        watching = true
    }

    private fun unwatchIfIdle() {
        if (!watching || wanted != null || leading) return
        runCatching { context.unregisterReceiver(adapterWatch) }
        watching = false
    }

    /** One continuous scan; 15.1: never restarted (Android throttles more than 5 starts in 30 s), except once each time Bluetooth comes back on. */
    override suspend fun startScan(mode: Transport.ScanMode) {
        synchronized(scanLock) {
            begin(mode)
            wanted = mode
            watch()
        }
    }

    private fun begin(mode: Transport.ScanMode) {
        val scanner = adapter.bluetoothLeScanner ?: throw IllegalStateException("Bluetooth is off")
        val filters = listOf(
            ScanFilter.Builder().setServiceUuid(ParcelUuid(SERVICE_UUID)).build(),
            ScanFilter.Builder().setManufacturerData(ProtocolConstants.COMPANY_ID, ByteArray(0)).build(),
        )
        val settings = ScanSettings.Builder()
            .setScanMode(if (mode == Transport.ScanMode.LOW_DUTY) ScanSettings.SCAN_MODE_LOW_POWER else ScanSettings.SCAN_MODE_LOW_LATENCY)
            .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
            .setReportDelay(0)
            .apply { if (capabilities.extendedAdvertising) setLegacy(false) }
            .build()
        scanFailure = null
        // Without filters Android stops the scan while the screen is off (8.1 and later); diagnostics only.
        scanner.startScan(if (hardwareFilters) filters else emptyList(), settings, scanCallback)
    }

    override suspend fun stopScan() {
        synchronized(scanLock) {
            wanted = null
            unwatchIfIdle()
            // Inside the lock: a start that came in between would otherwise be stopped while still wanted.
            adapter.bluetoothLeScanner?.stopScan(scanCallback)
        }
    }

    // ---- GATT (AndroidGatt.kt) ----

    /** GATT callbacks arrive on binder threads; the handler's suspending calls run here. */
    private val gattScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val devices = object : LinkedHashMap<String, BluetoothDevice>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, BluetoothDevice>?) = size > 64
    }
    private var server: AndroidGattServer? = null

    override suspend fun connect(address: Transport.DeviceAddress): Transport.Connection {
        val device = synchronized(devices) { devices[address.value] } ?: adapter.getRemoteDevice(address.value)
        return AndroidGattConnection.open(context, device)
    }

    override suspend fun startServer(handler: Transport.ServerHandler) = advLock.withLock {
        runCatching { server?.stop() }
        server = null
        server = AndroidGattServer(context, gattScope, handler).also { it.start() }
        serverHandler = handler
        lead()
    }

    override suspend fun stopServer() = advLock.withLock {
        epoch.incrementAndGet()
        runCatching { server?.stop() }
        server = null
        serverHandler = null
        idle()
    }

    companion object {
        val SERVICE_UUID: UUID = UUID.fromString(ProtocolConstants.uuidOf(ProtocolConstants.CHAR_SERVICE))
        private const val START_TIMEOUT_MS = 3_000L
        private const val RESTORE_TRIES = 3
        private const val RESTORE_RETRY_MS = 2_000L
        /** [scanFailure] when the scan could not be started again after Bluetooth came back; not one of Android's codes. */
        const val RESTART_FAILED = -1
        /** Placeholder until the first frame: not a frame magic, not a beacon version. */
        private val EMPTY_FRAME = byteArrayOf(0x7F)
        private val EMPTY = AdvertiseData.Builder().build()
    }
}
