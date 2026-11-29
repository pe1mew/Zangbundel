// SPDX-License-Identifier: Apache-2.0
#if DEBUG
import CoreBluetooth
import SwiftUI
import ZangbundelCore

/// The radio probe of `design/proposals/2026-11-29-ios-specification.md` section 3: what an iPhone hears of an
/// Android leader, and what it can send as a leader. Debug builds only (assessment SP-46): it advertises the
/// fixed test name, sends nothing personal and keeps nothing; what it finds is shown on the screen and printed
/// as counts.
final class RadioProbe: NSObject, ObservableObject, CBCentralManagerDelegate, CBPeripheralDelegate, CBPeripheralManagerDelegate {
    // Listening
    @Published var bluetooth = "not asked yet"
    @Published var extendedScan = "unknown"
    @Published var listening = false
    @Published var seconds = 0
    @Published var advertisements = 0          // every advertisement delivered, of any device
    @Published var beacons = 0
    @Published var beaconText = "none seen"
    @Published var legacyFrames = 0
    @Published var extendedFrames = 0
    @Published var distinctFrames = 0
    @Published var largestPayload = 0
    @Published var otherTestPayloads = 0       // company 0xFFFF but neither beacon nor frame
    @Published var connection = "not tried"

    // Sending
    @Published var sending = "off"
    @Published var sentName = ""
    @Published var reads = 0
    @Published var subscribers = 0
    @Published var visitor = "no phone has connected"   // what a connected phone's own name reads as

    private var central: CBCentralManager?
    private var peripheralManager: CBPeripheralManager?
    private var leader: CBPeripheral?
    private var visitorPeripheral: CBPeripheral?
    private var seen = Set<String>()
    private var timer: Timer?
    private var wantScan = false
    private var pendingName: String?
    private var seq: Int32 = 1

    private let constants = ProtocolConstants.shared
    private var serviceUUID: CBUUID { CBUUID(string: constants.uuidOf(attribute: constants.CHAR_SERVICE)) }
    /// Not a characteristic of the protocol: something for the observer to read.
    private var probeUUID: CBUUID { CBUUID(string: constants.uuidOf(attribute: 0x7F7F)) }

    // MARK: Listening

    func startListening() {
        resetCounts()
        wantScan = true
        if central == nil { central = CBCentralManager(delegate: self, queue: .main) } else { scanIfReady() }
    }

    func stopListening() {
        wantScan = false
        central?.stopScan()
        timer?.invalidate()
        listening = false
        report()
    }

    private func resetCounts() {
        seconds = 0; advertisements = 0; beacons = 0; legacyFrames = 0; extendedFrames = 0
        distinctFrames = 0; largestPayload = 0; otherTestPayloads = 0; seen.removeAll()
        beaconText = "none seen"; connection = "not tried"
    }

    private func scanIfReady() {
        guard let central, wantScan, central.state == .poweredOn else { return }
        extendedScan = CBCentralManager.supports(.extendedScanAndConnect) ? "supported" : "not supported"
        central.scanForPeripherals(withServices: nil, options: [CBCentralManagerScanOptionAllowDuplicatesKey: true])
        listening = true
        timer?.invalidate()
        timer = Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { [weak self] _ in self?.seconds += 1 }
    }

    func centralManagerDidUpdateState(_ central: CBCentralManager) {
        bluetooth = Self.describe(central.state)
        scanIfReady()
    }

    func centralManager(_ central: CBCentralManager, didDiscover peripheral: CBPeripheral,
                        advertisementData: [String: Any], rssi RSSI: NSNumber) {
        advertisements += 1
        if let name = advertisementData[CBAdvertisementDataLocalNameKey] as? String, name.hasPrefix("ZB"),
           let beacon = BeaconCodec.shared.decodeB(localName: name) {
            noteBeacon(beacon, from: peripheral, how: "text form")
        }
        guard let data = advertisementData[CBAdvertisementDataManufacturerDataKey] as? Data, data.count > 2,
              Int(data[0]) | Int(data[1]) << 8 == Int(constants.COMPANY_ID) else { return }
        let payload = data.dropFirst(2)
        largestPayload = max(largestPayload, payload.count)
        let bytes = Self.kotlin(payload)
        if let frame = FrameCodec.shared.decode(payload: bytes) {
            if frame.carrier == Carrier.extended { extendedFrames += 1 } else { legacyFrames += 1 }
            if seen.insert("\(frame.doc)/\(frame.dv)/\(frame.idx)").inserted { distinctFrames = seen.count }
        } else if let beacon = BeaconCodec.shared.decodeA(payload: bytes) {
            noteBeacon(beacon, from: peripheral, how: "manufacturer data")
        } else {
            otherTestPayloads += 1
        }
    }

    private func noteBeacon(_ beacon: Beacon, from peripheral: CBPeripheral, how: String) {
        beacons += 1
        leader = peripheral
        let bcast = beacon.flags & constants.FLAG_BCAST != 0, ext = beacon.flags & constants.FLAG_EXT != 0
        beaconText = "\"\(beacon.name)\" seq \(beacon.seq), broadcast \(bcast ? "on" : "off"), extended \(ext ? "on" : "off"), as \(how)"
    }

    /// Connects to the leader last heard, reads what iOS negotiated and how the phone names itself, and leaves.
    func connectOnce() {
        guard let central, let leader else { connection = "no leader heard yet"; return }
        connection = "connecting…"
        leader.delegate = self
        central.connect(leader)
        DispatchQueue.main.asyncAfter(deadline: .now() + 10) { [weak self] in
            guard let self, self.connection == "connecting…" else { return }
            central.cancelPeripheralConnection(leader)
            self.connection = "no connection within 10 s"
        }
    }

    func centralManager(_ central: CBCentralManager, didConnect peripheral: CBPeripheral) {
        if peripheral === visitorPeripheral { noteVisitor(peripheral); return }
        connection = "connected, looking for the service…"
        peripheral.discoverServices([serviceUUID])
    }

    func centralManager(_ central: CBCentralManager, didFailToConnect peripheral: CBPeripheral, error: Error?) {
        connection = "failed: \(error?.localizedDescription ?? "no reason given")"
    }

    func peripheral(_ peripheral: CBPeripheral, didDiscoverServices error: Error?) {
        let found = peripheral.services?.contains { $0.uuid == serviceUUID } ?? false
        let mtu = peripheral.maximumWriteValueLength(for: .withoutResponse) + 3
        // The name is shown so the tester can judge it; only its kind is printed (it may be a person's name).
        let name = peripheral.name
        connection = "MTU \(mtu), service \(found ? "found" : "not found"), device name: \(name.map { "\"\($0)\"" } ?? "none")"
        print("probe connect: MTU \(mtu), service \(found ? "found" : "not found"), device name \(name == nil ? "absent" : "present, \(name!.count) characters")")
        central?.cancelPeripheralConnection(peripheral)
    }

    private func report() {
        print("probe listen: Bluetooth \(bluetooth), \(seconds) s, extended scan \(extendedScan), \(advertisements) advertisements, \(beacons) beacons, "
              + "\(legacyFrames) legacy frames, \(extendedFrames) extended frames, \(distinctFrames) distinct, "
              + "largest payload \(largestPayload) bytes, \(otherTestPayloads) other test payloads")
    }

    // MARK: Sending

    /// Advertises as an iOS leader would: the service and a local name. `ruler` sends a counting pattern of the
    /// same length instead, so the observer can read off where the name is cut.
    func startSending(ruler: Bool) {
        let gid = GatheringId(bytes: Self.kotlin(Data([0x54, 0x45, 0x53, 0x54, 0x00])))
        let beacon = Beacon(ver: constants.PROTOCOL_MAJOR, gid: gid, seq: seq, flags: 0, pos: 0, name: "Testvuur", cdv: 0)
        let name = BeaconCodec.shared.encodeB(beacon: beacon)
        pendingName = ruler ? String("ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".prefix(name.utf8.count)) : name
        if peripheralManager == nil { peripheralManager = CBPeripheralManager(delegate: self, queue: .main) } else { advertiseIfReady() }
    }

    /// The change an iOS leader makes on every push: a new `seq`, so advertising restarts with a new name.
    func changeName() {
        seq += 1
        startSending(ruler: false)
    }

    func stopSending() {
        peripheralManager?.stopAdvertising()
        peripheralManager?.removeAllServices()
        pendingName = nil
        sending = "off"
    }

    private func advertiseIfReady() {
        guard let peripheralManager, let name = pendingName, peripheralManager.state == .poweredOn else { return }
        peripheralManager.stopAdvertising()
        peripheralManager.removeAllServices()
        // The probe's own characteristic, and the readable ones a singer asks for first, so that a Zangbundel
        // singer that tries to join makes a request and the probe learns which phone is connected. They answer
        // with nothing, which a singer must treat as malformed.
        let types = [probeUUID] + [constants.CHAR_INFO, constants.CHAR_STATE].map { CBUUID(string: constants.uuidOf(attribute: $0)) }
        let service = CBMutableService(type: serviceUUID, primary: true)
        service.characteristics = types.map { CBMutableCharacteristic(type: $0, properties: [.read, .notify], value: nil, permissions: [.readable]) }
        peripheralManager.add(service)
        peripheralManager.startAdvertising([CBAdvertisementDataLocalNameKey: name, CBAdvertisementDataServiceUUIDsKey: [serviceUUID]])
        sentName = name
        sending = "starting…"
    }

    func peripheralManagerDidUpdateState(_ peripheral: CBPeripheralManager) {
        bluetooth = Self.describe(peripheral.state)
        advertiseIfReady()
    }

    func peripheralManagerDidStartAdvertising(_ peripheral: CBPeripheralManager, error: Error?) {
        sending = error.map { "refused: \($0.localizedDescription)" } ?? "advertising since \(Date().formatted(date: .omitted, time: .standard))"
        print("probe send: \(sending), local name of \(sentName.utf8.count) bytes")
    }

    func peripheralManager(_ peripheral: CBPeripheralManager, didReceiveRead request: CBATTRequest) {
        reads += 1
        request.value = request.characteristic.uuid == probeUUID ? Data("probe".utf8) : Data()
        peripheral.respond(to: request, withResult: .success)
        lookAtVisitor(request.central)
    }

    /// Can a leader's phone read the name of a singer's phone? The phone that connected to us is looked up as a
    /// peripheral over the same link, and iOS then knows the name that phone gives itself. Only shown and counted.
    private func lookAtVisitor(_ visitor: CBCentral) {
        guard visitorPeripheral == nil else { return }
        if central == nil { central = CBCentralManager(delegate: self, queue: .main) }
        guard let central, central.state == .poweredOn,
              let found = central.retrievePeripherals(withIdentifiers: [visitor.identifier]).first else {
            self.visitor = "a phone connected; it could not be looked up yet"
            return
        }
        visitorPeripheral = found
        self.visitor = "a phone connected; asking for its name…"
        central.connect(found)
    }

    private func noteVisitor(_ peripheral: CBPeripheral) {
        let name = peripheral.name
        visitor = "the connected phone names itself: \(name.map { "\"\($0)\"" } ?? "nothing")"
        print("probe visitor: device name \(name == nil ? "absent" : "present, \(name!.count) characters, factory name of the S9: \(name == "Galaxy S9")")")
    }

    func peripheralManager(_ peripheral: CBPeripheralManager, central: CBCentral, didSubscribeTo characteristic: CBCharacteristic) {
        subscribers += 1
    }

    // MARK: Driven from the Mac

    /// `listen`: 60 s of listening with a line every 10 s, one connection at 30 s if a leader was heard.
    /// `send` and `ruler`: advertise until the app is stopped; `send` changes the name once after 30 s.
    func run(_ script: String) {
        switch script {
        case "listen":
            startListening()
            for t in stride(from: 10, through: 60, by: 10) {
                DispatchQueue.main.asyncAfter(deadline: .now() + .seconds(t)) { [weak self] in
                    guard let self else { return }
                    if t == 30 { self.connectOnce() }
                    if t == 60 { self.stopListening(); print("probe done") } else { self.report() }
                }
            }
        case "send", "ruler":
            if central == nil { central = CBCentralManager(delegate: self, queue: .main) }
            startSending(ruler: script == "ruler")
            if script == "send" {
                DispatchQueue.main.asyncAfter(deadline: .now() + 30) { [weak self] in self?.changeName(); print("probe send: name changed") }
            }
            Timer.scheduledTimer(withTimeInterval: 5, repeats: true) { [weak self] _ in
                guard let self else { return }
                print("probe send: \(self.reads) reads, \(self.subscribers) subscriptions; \(self.visitor.hasPrefix("the connected") ? "visitor name read" : self.visitor)")
            }
        default:
            print("probe: unknown script \(script)")
        }
    }

    // MARK: Helpers

    private static func kotlin(_ data: Data) -> KotlinByteArray {
        let out = KotlinByteArray(size: Int32(data.count))
        for (i, byte) in data.enumerated() { out.set(index: Int32(i), value: Int8(bitPattern: byte)) }
        return out
    }

    private static func describe(_ state: CBManagerState) -> String {
        switch state {
        case .poweredOn: return "on"
        case .poweredOff: return "off"
        case .unauthorized: return "not allowed"
        case .unsupported: return "not supported"
        case .resetting: return "resetting"
        default: return "unknown"
        }
    }
}

struct RadioProbeView: View {
    @StateObject private var probe = RadioProbe()
    /// Started from the Mac with `-probe <script>`: `listen`, `send` or `ruler`. Nil when opened by hand.
    var script: String? = nil

    private func rate(_ count: Int) -> String {
        probe.seconds > 0 ? String(format: "%d (%.1f per s)", count, Double(count) / Double(probe.seconds)) : "\(count)"
    }

    var body: some View {
        List {
            Section("Bluetooth") {
                LabeledContent("State", value: probe.bluetooth)
                LabeledContent("Extended scanning", value: probe.extendedScan)
            }
            Section("Listening: an Android phone leads nearby") {
                Button(probe.listening ? "Stop listening" : "Start listening") {
                    probe.listening ? probe.stopListening() : probe.startListening()
                }
                LabeledContent("Time", value: "\(probe.seconds) s")
                LabeledContent("All advertisements", value: rate(probe.advertisements))
                LabeledContent("Beacons", value: rate(probe.beacons))
                Text(probe.beaconText).font(.footnote).foregroundStyle(.secondary)
                LabeledContent("Legacy frames", value: rate(probe.legacyFrames))
                LabeledContent("Extended frames", value: rate(probe.extendedFrames))
                LabeledContent("Distinct frames", value: "\(probe.distinctFrames)")
                LabeledContent("Largest payload", value: "\(probe.largestPayload) bytes")
                LabeledContent("Other test payloads", value: "\(probe.otherTestPayloads)")
                Button("Connect once to the leader") { probe.connectOnce() }
                Text(probe.connection).font(.footnote).foregroundStyle(.secondary)
            }
            Section("Sending: an Android phone watches") {
                Button("Advertise as an iOS leader (Testvuur)") { probe.startSending(ruler: false) }
                Button("Advertise a ruler of the same length") { probe.startSending(ruler: true) }
                Button("Change the name (new seq)") { probe.changeName() }
                Button("Stop sending", role: .destructive) { probe.stopSending() }
                LabeledContent("State", value: probe.sending)
                Text(probe.sentName.isEmpty ? "nothing sent" : "\(probe.sentName) (\(probe.sentName.utf8.count) bytes)")
                    .font(.footnote.monospaced())
                LabeledContent("Reads by a connected phone", value: "\(probe.reads)")
                LabeledContent("Subscriptions", value: "\(probe.subscribers)")
                Text(probe.visitor).font(.footnote).foregroundStyle(.secondary)
            }
        }
        .navigationTitle("Radio probe")
        .onAppear { UIApplication.shared.isIdleTimerDisabled = true; if let script { probe.run(script) } }
        .onDisappear { UIApplication.shared.isIdleTimerDisabled = false; probe.stopListening(); probe.stopSending() }
    }
}
#endif
