// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.platform.apple

import nl.pe1mew.zangbundel.core.protocol.ProtocolConstants
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * What [AppleTransport] keeps of bytes from the air is bounded (assessment SP-46, point 4). These are the bounds
 * that need no Bluetooth peripheral: the size of manufacturer data, of a characteristic value, and the number of
 * devices remembered. The cap on queued notifications and the name cut sit on objects CoreBluetooth makes and are
 * read in the code, not run here.
 */
class AppleTransportBoundsTest {
    private val company = byteArrayOf(0xFF.toByte(), 0xFF.toByte()) // 0xFFFF, little-endian

    @Test
    fun `manufacturer data up to an extended frame is taken and one byte more is not`() {
        val largest = ByteArray(ProtocolConstants.EXTENDED_FRAME_MAX_BYTES) { it.toByte() }
        assertContentEquals(largest, protocolPayload((company + largest).toNSData()))
        assertNull(protocolPayload((company + largest + 0).toNSData()))
        assertNull(protocolPayload(ByteArray(64 * 1024).toNSData()))
    }

    @Test
    fun `manufacturer data of another company or too short is not ours`() {
        assertNull(protocolPayload((byteArrayOf(0x4C, 0x00) + ByteArray(20)).toNSData())) // Apple's 0x004C
        assertNull(protocolPayload(company.toNSData()))
        assertNull(protocolPayload(ByteArray(0).toNSData()))
        assertContentEquals(byteArrayOf(7), protocolPayload((company + 7).toNSData()))
    }

    @Test
    fun `the bounds are the ones the assessment names`() {
        // Pinned here so that raising a constant fails this test instead of moving the other tests with it.
        assertEquals(247, AppleTransport.MAX_PAYLOAD_BYTES)
        assertEquals(512, AppleTransport.MAX_VALUE_BYTES)
        assertEquals(32, AppleTransport.MAX_KNOWN_DEVICES)
        assertEquals(64, AppleTransport.MAX_NAME_CHARS)
        assertEquals(4096, AppleTransport.MAX_QUEUED_NOTIFICATIONS)
    }

    @Test
    fun `a value longer than its bound is refused and not cut`() {
        val value = ByteArray(AppleTransport.MAX_VALUE_BYTES) { 1 }
        assertContentEquals(value, value.toNSData().toByteArray(AppleTransport.MAX_VALUE_BYTES))
        assertNull((value + 1).toNSData().toByteArray(AppleTransport.MAX_VALUE_BYTES))
        assertContentEquals(ByteArray(0), ByteArray(0).toNSData().toByteArray(0))
    }

    @Test
    fun `at most the cap of devices is remembered and the newest kept`() {
        val known = LinkedHashMap<String, Int>()
        val max = AppleTransport.MAX_KNOWN_DEVICES
        repeat(max * 10) { known.putNewest("device-$it", it, max) }
        assertEquals(max, known.size)
        assertEquals("device-${max * 9}", known.keys.first())
        // Seen again, a device becomes the newest and is not dropped for it.
        known.putNewest("device-${max * 9}", 0, max)
        known.putNewest("one-more", 0, max)
        assertEquals(max, known.size)
        assertEquals("device-${max * 9}", known.keys.toList()[max - 2])
        // device-${max * 9 + 1} was the oldest after the re-seen one moved to the end, so one-more dropped it.
        assertEquals("device-${max * 9 + 2}", known.keys.first())
    }
}
