// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.app.gathering

import nl.pe1mew.zangbundel.core.model.GatheringId

/**
 * Other gatherings heard while leading (FR-GATH-17, ble-protocol 10.1 step 6, guiDesign D-68): relays and
 * this gathering's own `gid` are ignored; one heard within [timeoutMs] is near, and the one heard last is
 * named. One whose last beacon said "ended", [NearbyList.ENDED_GRACE_MS] or more before [near] is asked,
 * is no longer near. Weaker than [NearbyList]'s rule, and accepted (assessment SP-51): the leader listens
 * 2 s in 30 at a low duty, so a second "ended" beacon is seldom heard in one listen; a forged one can hide
 * the note until the next listen, and the note is information only (D-68).
 * Thread-safe: the scan callback adds, the scan loop reads.
 */
internal class OtherCampfires(
    private val own: GatheringId,
    private val timeoutMs: Long,
    /** The two words of a gathering in the app's language (FR-GATH-18, guiDesign D-36). */
    private val wordsOf: (GatheringId) -> String,
) {
    private class Heard(val name: String, val at: Long, val endedAt: Long?)
    private val heard = HashMap<GatheringId, Heard>()

    @Synchronized
    fun seen(gid: GatheringId, name: String, ended: Boolean, relay: Boolean, now: Long) {
        if (gid == own || relay) return
        if (ended) {
            val h = heard[gid] ?: return
            if (h.endedAt == null) heard[gid] = Heard(h.name, h.at, now)
            return
        }
        heard[gid] = Heard(name, now, null)
    }

    /**
     * How the other gathering heard last is named in the drawer, or null when none was heard within the
     * timeout: its name, or its two words (FR-GATH-18) when the name is this gathering's own [ownName],
     * as two default names of the same day are (owner, 2026-10-27).
     */
    @Synchronized
    fun near(now: Long, ownName: String): String? {
        heard.entries.removeAll { now - it.value.at > timeoutMs || it.value.endedAt?.let { since -> now - since >= NearbyList.ENDED_GRACE_MS } == true }
        val (gid, h) = heard.maxByOrNull { it.value.at }?.let { it.key to it.value } ?: return null
        return if (h.name.trim().equals(ownName.trim(), ignoreCase = true)) wordsOf(gid) else h.name
    }
}
