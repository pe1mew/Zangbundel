// SPDX-License-Identifier: Apache-2.0
@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package nl.pe1mew.zangbundel.platform.apple

import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import nl.pe1mew.zangbundel.core.protocol.ProtocolConstants
import nl.pe1mew.zangbundel.core.protocol.Transport
import platform.CoreBluetooth.CBAdvertisementDataLocalNameKey
import platform.CoreBluetooth.CBAdvertisementDataManufacturerDataKey
import platform.CoreBluetooth.CBAdvertisementDataServiceUUIDsKey
import platform.CoreBluetooth.CBCentralManager
import platform.CoreBluetooth.CBCentralManagerDelegateProtocol
import platform.CoreBluetooth.CBCentralManagerScanOptionAllowDuplicatesKey
import platform.CoreBluetooth.CBCharacteristic
import platform.CoreBluetooth.CBCharacteristicWriteWithResponse
import platform.CoreBluetooth.CBCharacteristicWriteWithoutResponse
import platform.CoreBluetooth.CBManagerStatePoweredOff
import platform.CoreBluetooth.CBManagerStatePoweredOn
import platform.CoreBluetooth.CBManagerStateUnauthorized
import platform.CoreBluetooth.CBManagerStateUnsupported
import platform.CoreBluetooth.CBPeripheral
import platform.CoreBluetooth.CBPeripheralDelegateProtocol
import platform.CoreBluetooth.CBService
import platform.CoreBluetooth.CBUUID
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSNumber
import platform.Foundation.create
import platform.darwin.NSObject
import platform.posix.memcpy

/**
 * The protocol's [Transport] over CoreBluetooth (architecture A-30, ble-protocol 15.2). So far the singer's
 * half: scanning in the foreground with duplicates allowed, which is what delivers the leader's broadcast, and
 * a GATT client for registration and repair. The leader's half (advertising, the GATT server) is not built.
 *
 * Everything here runs on the main queue: CoreBluetooth calls back there, and the callers use the main
 * dispatcher, so the tables need no lock. Bytes from the air are handed on as they came; the core decodes
 * them. What this class keeps per device is bounded (assessment SP-46, point 4).
 */
class AppleTransport : Transport {
    /** Bluetooth as the app may use it. */
    enum class Radio { UNKNOWN, ON, OFF, NOT_ALLOWED, NOT_SUPPORTED }

    private val radioState = MutableStateFlow(Radio.UNKNOWN)
    val radio: StateFlow<Radio> = radioState

    override val capabilities = Transport.Capabilities(
        peripheralMode = false, multipleAdvertisingSets = false, extendedAdvertising = false, maxAdvertisingDataLength = 0,
    )

    private val results = MutableSharedFlow<Transport.ScanResult>(extraBufferCapacity = SCAN_BUFFER, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    private val service = CBUUID.UUIDWithString(ProtocolConstants.uuidOf(ProtocolConstants.CHAR_SERVICE))
    /** Devices that showed the Zangbundel service or a beacon, by identifier, newest last; the ones a singer may connect to. */
    private val connectable = LinkedHashMap<String, CBPeripheral>()
    private val links = HashMap<String, Link>()
    private var scanning = false
    private val delegate = CentralDelegate(this)
    private var manager: CBCentralManager? = null

    /** Creating the manager is what makes iOS ask for Bluetooth, so it waits until the first use. */
    private fun central(): CBCentralManager = manager ?: CBCentralManager(delegate, null).also { manager = it }

    // ---- leader's half: not built ----

    override suspend fun setBeacon(beacon: ByteArray): Unit = notBuilt()
    override suspend fun openLegacyDataSets(max: Int): Int = notBuilt()
    override suspend fun openExtendedDataSet(): Boolean = notBuilt()
    override suspend fun setFrame(set: Int, frame: ByteArray): Unit = notBuilt()
    override suspend fun stopAdvertising() = Unit
    override suspend fun startServer(handler: Transport.ServerHandler): Unit = notBuilt()
    override suspend fun stopServer() = Unit
    private fun notBuilt(): Nothing = throw UnsupportedOperationException("leading from an iPhone is not built yet")

    // ---- scanning ----

    override fun scanResults(): Flow<Transport.ScanResult> = results

    /** Scans in the foreground with duplicates; every mode is the same on iOS. Waits for Bluetooth to come on. */
    override suspend fun startScan(mode: Transport.ScanMode) {
        scanning = true
        val c = central()
        if (radioState.value != Radio.ON) radioState.first { it != Radio.UNKNOWN }
        if (scanning && radioState.value == Radio.ON) scan(c)
    }

    override suspend fun stopScan() {
        scanning = false
        manager?.let { if (radioState.value == Radio.ON) it.stopScan() }
    }

    private fun scan(c: CBCentralManager) =
        c.scanForPeripheralsWithServices(null, mapOf<Any?, Any?>(CBCentralManagerScanOptionAllowDuplicatesKey to true))

    internal fun radioChanged(state: Long) {
        radioState.value = when (state) {
            CBManagerStatePoweredOn -> Radio.ON
            CBManagerStatePoweredOff -> Radio.OFF
            CBManagerStateUnauthorized -> Radio.NOT_ALLOWED
            CBManagerStateUnsupported -> Radio.NOT_SUPPORTED
            else -> Radio.UNKNOWN
        }
        if (radioState.value == Radio.ON) { if (scanning) manager?.let(::scan) } else links.values.toList().forEach { it.lost("Bluetooth went off") }
    }

    internal fun discovered(peripheral: CBPeripheral, advertisement: Map<Any?, *>, rssi: Int) {
        val payload = (advertisement[CBAdvertisementDataManufacturerDataKey] as? NSData)?.let(::protocolPayload)
        val name = advertisement[CBAdvertisementDataLocalNameKey] as? String
        val hasService = (advertisement[CBAdvertisementDataServiceUUIDsKey] as? List<*>)?.any { it == service } ?: false
        if (payload == null && !hasService) return // somebody else's advertisement: not ours to look at
        val id = peripheral.identifier.UUIDString
        if (hasService) {
            connectable.putNewest(id, peripheral, MAX_KNOWN_DEVICES)
        }
        results.tryEmit(Transport.ScanResult(Transport.DeviceAddress(id), payload, name?.take(MAX_NAME_CHARS), hasService, rssi))
    }

    // ---- GATT client ----

    override suspend fun connect(address: Transport.DeviceAddress): Transport.Connection {
        val peripheral = connectable[address.value] ?: throw Transport.GattException(Transport.CONNECTION_FAILED, "device not seen")
        if (radioState.value != Radio.ON) throw Transport.GattException(Transport.CONNECTION_FAILED, "Bluetooth is not on")
        links[address.value]?.lost("replaced by a new connection")
        val link = Link(this, peripheral, address.value)
        links[address.value] = link
        peripheral.delegate = link.delegate
        central().connectPeripheral(peripheral, null)
        try {
            withTimeoutOrNull(CONNECT_TIMEOUT_MS) { link.connected.await() } ?: link.fail("connect timeout")
            peripheral.discoverServices(listOf(service))
            withTimeoutOrNull(DISCOVERY_TIMEOUT_MS) { link.discovered.await() } ?: link.fail("discovery timeout")
        } catch (e: Transport.GattException) {
            drop(link)
            throw e
        }
        return link
    }

    internal fun connected(peripheral: CBPeripheral) { links[peripheral.identifier.UUIDString]?.connected?.complete(Unit) }
    internal fun disconnected(peripheral: CBPeripheral, why: String) { links[peripheral.identifier.UUIDString]?.lost(why) }

    internal fun drop(link: Link) {
        if (links[link.id] === link) links.remove(link.id)
        manager?.cancelPeripheralConnection(link.peripheral)
    }

    /** One GATT connection to a leader. One operation at a time, as CoreBluetooth answers them in order. */
    internal class Link(private val owner: AppleTransport, val peripheral: CBPeripheral, val id: String) : Transport.Connection {
        val delegate = PeripheralDelegate(this)
        val connected = CompletableDeferred<Unit>()
        val discovered = CompletableDeferred<Unit>()
        private val characteristics = HashMap<String, CBCharacteristic>()
        private val channels = HashMap<String, Channel<ByteArray>>()
        private val operation = Mutex()
        private var pending: CompletableDeferred<ByteArray>? = null
        private var pendingFor: String? = null
        private var closed = false
        private var awaitedCharacteristics = 0

        override val mtu: Int get() = peripheral.maximumWriteValueLengthForType(CBCharacteristicWriteWithoutResponse).toInt() + 3

        fun fail(why: String): Nothing = throw Transport.GattException(Transport.CONNECTION_FAILED, why)

        fun lost(why: String) {
            if (closed) return
            closed = true
            val gone = Transport.GattException(Transport.CONNECTION_FAILED, why)
            connected.completeExceptionally(gone)
            discovered.completeExceptionally(gone)
            pending?.completeExceptionally(gone)
            channels.values.forEach { it.close() }
            owner.drop(this)
        }

        fun servicesFound(error: NSError?) {
            val ours = peripheral.services?.filterIsInstance<CBService>()?.firstOrNull { it.UUID == owner.service }
            if (error != null || ours == null) return lost("the Zangbundel service is not there")
            awaitedCharacteristics = 1
            peripheral.discoverCharacteristics(null, ours)
        }

        fun characteristicsFound(found: CBService, error: NSError?) {
            if (error != null) return lost("the characteristics could not be read")
            found.characteristics?.filterIsInstance<CBCharacteristic>()?.take(MAX_CHARACTERISTICS)?.forEach { characteristics[it.UUID.UUIDString.lowercase()] = it }
            if (--awaitedCharacteristics <= 0) discovered.complete(Unit)
        }

        private fun find(which: Int): CBCharacteristic =
            characteristics[ProtocolConstants.uuidOf(which).lowercase()]
                ?: throw Transport.GattException(ProtocolConstants.ERR_MALFORMED, "the leader has no characteristic $which")

        private suspend fun run(c: CBCharacteristic, start: () -> Unit): ByteArray = operation.withLock {
            if (closed) fail("disconnected")
            val done = CompletableDeferred<ByteArray>()
            pending = done
            pendingFor = c.UUID.UUIDString
            start()
            try {
                withTimeoutOrNull(OP_TIMEOUT_MS) { done.await() } ?: fail("no answer")
            } finally {
                pending = null
                pendingFor = null
            }
        }

        override suspend fun read(characteristic: Int): ByteArray = find(characteristic).let { c -> run(c) { peripheral.readValueForCharacteristic(c) } }

        override suspend fun write(characteristic: Int, value: ByteArray) {
            val c = find(characteristic)
            run(c) { peripheral.writeValue(value.toNSData(), c, CBCharacteristicWriteWithResponse) }
        }

        override suspend fun subscribe(characteristic: Int): ReceiveChannel<ByteArray> {
            val c = find(characteristic)
            val channel = channels.getOrPut(c.UUID.UUIDString) { Channel(MAX_QUEUED_NOTIFICATIONS) }
            run(c) { peripheral.setNotifyValue(true, c) }
            return channel
        }

        override suspend fun close() = lost("closed")

        /** The answer to the operation in flight, or a notification. */
        fun valueArrived(c: CBCharacteristic, error: NSError?) {
            val key = c.UUID.UUIDString
            val waiting = pending
            val reading = waiting != null && pendingFor == key && !waiting.isCompleted && channels[key] == null
            if (reading) return finish(error) { c.value?.toByteArray(MAX_VALUE_BYTES) ?: ByteArray(0) }
            if (error != null) return
            val value = c.value?.toByteArray(MAX_VALUE_BYTES) ?: return
            // A leader that sends faster than the singer reads, without end, is cut off rather than buffered.
            if (channels[key]?.trySend(value)?.isSuccess == false) lost("too many notifications waiting")
        }

        fun written(error: NSError?) = finish(error) { ByteArray(0) }
        fun subscribed(error: NSError?) = finish(error) { ByteArray(0) }

        private fun finish(error: NSError?, value: () -> ByteArray) {
            val waiting = pending ?: return
            if (error != null) waiting.completeExceptionally(Transport.GattException(error.code.toInt(), "status ${error.code}"))
            else waiting.complete(value())
        }
    }

    internal companion object {
        const val CONNECT_TIMEOUT_MS = 10_000L
        const val DISCOVERY_TIMEOUT_MS = 5_000L
        const val OP_TIMEOUT_MS = 5_000L
        const val SCAN_BUFFER = 512
        const val MAX_KNOWN_DEVICES = 32
        const val MAX_NAME_CHARS = 64
        /** An extended frame is the largest thing the protocol puts in manufacturer data. */
        const val MAX_PAYLOAD_BYTES = ProtocolConstants.EXTENDED_FRAME_MAX_BYTES
        /** A characteristic value is at most 512 bytes (ble-protocol 3). */
        const val MAX_VALUE_BYTES = 512
        const val MAX_CHARACTERISTICS = 32
        const val MAX_QUEUED_NOTIFICATIONS = 4096
    }
}

internal class CentralDelegate(private val owner: AppleTransport) : NSObject(), CBCentralManagerDelegateProtocol {
    override fun centralManagerDidUpdateState(central: CBCentralManager) = owner.radioChanged(central.state)

    override fun centralManager(central: CBCentralManager, didDiscoverPeripheral: CBPeripheral, advertisementData: Map<Any?, *>, RSSI: NSNumber) =
        owner.discovered(didDiscoverPeripheral, advertisementData, RSSI.intValue)

    override fun centralManager(central: CBCentralManager, didConnectPeripheral: CBPeripheral) = owner.connected(didConnectPeripheral)

    @ObjCSignatureOverride
    override fun centralManager(central: CBCentralManager, didFailToConnectPeripheral: CBPeripheral, error: NSError?) =
        owner.disconnected(didFailToConnectPeripheral, "could not connect")

    @ObjCSignatureOverride
    override fun centralManager(central: CBCentralManager, didDisconnectPeripheral: CBPeripheral, error: NSError?) =
        owner.disconnected(didDisconnectPeripheral, "disconnected")
}

internal class PeripheralDelegate(private val link: AppleTransport.Link) : NSObject(), CBPeripheralDelegateProtocol {
    override fun peripheral(peripheral: CBPeripheral, didDiscoverServices: NSError?) = link.servicesFound(didDiscoverServices)

    override fun peripheral(peripheral: CBPeripheral, didDiscoverCharacteristicsForService: CBService, error: NSError?) =
        link.characteristicsFound(didDiscoverCharacteristicsForService, error)

    @ObjCSignatureOverride
    override fun peripheral(peripheral: CBPeripheral, didUpdateValueForCharacteristic: CBCharacteristic, error: NSError?) =
        link.valueArrived(didUpdateValueForCharacteristic, error)

    @ObjCSignatureOverride
    override fun peripheral(peripheral: CBPeripheral, didWriteValueForCharacteristic: CBCharacteristic, error: NSError?) = link.written(error)

    @ObjCSignatureOverride
    override fun peripheral(peripheral: CBPeripheral, didUpdateNotificationStateForCharacteristic: CBCharacteristic, error: NSError?) = link.subscribed(error)
}

/** The manufacturer data after the company identifier, when it is the protocol's and no longer than a frame. */
internal fun protocolPayload(data: NSData): ByteArray? {
    val bytes = data.toByteArray(AppleTransport.MAX_PAYLOAD_BYTES + 2) ?: return null
    if (bytes.size < 3) return null
    val company = (bytes[0].toInt() and 0xFF) or ((bytes[1].toInt() and 0xFF) shl 8)
    return if (company == ProtocolConstants.COMPANY_ID) bytes.copyOfRange(2, bytes.size) else null
}

/** Puts [value] as the newest entry and drops the oldest ones beyond [max]. */
internal fun <K, V> LinkedHashMap<K, V>.putNewest(key: K, value: V, max: Int) {
    remove(key)
    this[key] = value
    while (size > max) remove(keys.first())
}

/** The bytes of an `NSData`, or null when there are more than [max]. */
internal fun NSData.toByteArray(max: Int): ByteArray? {
    val size = length.toInt()
    if (size > max) return null
    val out = ByteArray(size)
    if (size > 0) out.usePinned { memcpy(it.addressOf(0), bytes, size.convert()) }
    return out
}

internal fun ByteArray.toNSData(): NSData =
    if (isEmpty()) NSData() else usePinned { NSData.create(bytes = it.addressOf(0), length = size.convert()) }
