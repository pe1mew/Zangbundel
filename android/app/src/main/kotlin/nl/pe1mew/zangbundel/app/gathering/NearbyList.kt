// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.app.gathering

import nl.pe1mew.zangbundel.core.model.GatheringId
import nl.pe1mew.zangbundel.core.protocol.beacon.GatheringList

/**
 * The list of campfires on the home screen (FR-GATH-03, FR-GATH-04, ble-protocol 6.4, guiDesign D-22):
 * built from the leader's own beacons (a relay's are ignored, whatever they say), one entry for each `gid`, the one heard
 * strongest first. An entry goes when no running beacon of its gathering is heard for the timeout, and
 * sooner when its beacons say "ended" for [ENDED_GRACE_MS] with no running one in between: at the first
 * "ended" beacon heard that long after the first. The wait is there because a
 * beacon is not signed (assessment SP-51): a running leader sends several beacons in that time, so
 * someone else's "ended" beacon does not take a running campfire off the list.
 * The rule is [GatheringList]'s, shared with the iOS app. Pure functions on the list, so that the scan callback and the clock loop can each apply one atomically.
 */
internal object NearbyList {
    const val ENDED_GRACE_MS = GatheringList.ENDED_GRACE_MS

    fun heard(
        list: List<Gathering.Nearby>,
        gid: GatheringId,
        name: String,
        rssi: Int,
        codeRequired: Boolean,
        ended: Boolean,
        relay: Boolean,
        now: Long,
    ): List<Gathering.Nearby> {
        val entry = list.firstOrNull { it.gid == gid }
        return when (GatheringList.on(ended, relay, entry != null, entry?.endedAt, now)) {
            GatheringList.Action.IGNORE -> list
            GatheringList.Action.LIST -> (list.filterNot { it.gid == gid } + Gathering.Nearby(gid, name, rssi, codeRequired, now)).sortedByDescending { it.rssi }
            GatheringList.Action.MARK -> list.map { if (it.gid == gid) it.copy(endedAt = now) else it }
            GatheringList.Action.REMOVE -> list.filterNot { it.gid == gid }
        }
    }

    fun current(list: List<Gathering.Nearby>, now: Long, timeoutMs: Long): List<Gathering.Nearby> =
        if (list.all { now - it.seenAt <= timeoutMs }) list else list.filter { now - it.seenAt <= timeoutMs }
}
