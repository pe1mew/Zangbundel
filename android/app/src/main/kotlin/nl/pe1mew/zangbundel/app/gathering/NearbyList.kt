// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.app.gathering

import nl.pe1mew.zangbundel.core.model.GatheringId

/**
 * The list of campfires on the home screen (FR-GATH-03, FR-GATH-04, ble-protocol 6.4, guiDesign D-22):
 * built from the leader's own beacons (a relay's are ignored, whatever they say), one entry for each `gid`, the one heard
 * strongest first. An entry goes when no running beacon of its gathering is heard for the timeout, and
 * sooner when its beacons say "ended" for [ENDED_GRACE_MS] with no running one in between: at the first
 * "ended" beacon heard that long after the first. The wait is there because a
 * beacon is not signed (assessment SP-51): a running leader sends several beacons in that time, so
 * someone else's "ended" beacon does not take a running campfire off the list.
 * Pure functions on the list, so that the scan callback and the clock loop can each apply one atomically.
 */
internal object NearbyList {
    const val ENDED_GRACE_MS = 1_000L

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
        if (relay) return list
        if (ended) {
            val entry = list.firstOrNull { it.gid == gid } ?: return list
            val since = entry.endedAt ?: return list.map { if (it.gid == gid) it.copy(endedAt = now) else it }
            return if (now - since >= ENDED_GRACE_MS) list.filterNot { it.gid == gid } else list
        }
        return (list.filterNot { it.gid == gid } + Gathering.Nearby(gid, name, rssi, codeRequired, now)).sortedByDescending { it.rssi }
    }

    fun current(list: List<Gathering.Nearby>, now: Long, timeoutMs: Long): List<Gathering.Nearby> =
        if (list.all { now - it.seenAt <= timeoutMs }) list else list.filter { now - it.seenAt <= timeoutMs }
}
