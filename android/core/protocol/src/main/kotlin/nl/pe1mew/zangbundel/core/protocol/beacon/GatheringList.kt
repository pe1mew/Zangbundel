// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol.beacon

/**
 * What a list of gatherings does with one beacon (ble-protocol 6.4), the same in the Android and the iOS
 * app. A beacon is not signed (assessment SP-51), so one that says "ended" does not take a gathering off
 * the list by itself: it marks the entry, a running beacon clears the mark, and the entry goes at an
 * "ended" beacon heard [ENDED_GRACE_MS] or more after the mark. A running leader sends several beacons
 * in that time. A relay's beacon is ignored, whatever it says.
 */
object GatheringList {
    const val ENDED_GRACE_MS = 1_000L

    enum class Action {
        /** Nothing changes. */
        IGNORE,
        /** A running gathering: list it, or replace its entry, without a mark. */
        LIST,
        /** The first "ended" beacon for a listed gathering: remember [now] on its entry. */
        MARK,
        /** "Ended" for long enough: take the entry away. */
        REMOVE,
    }

    /** [listed]: the gathering has an entry; [endedSince]: the mark on it, null while none. */
    fun on(ended: Boolean, relay: Boolean, listed: Boolean, endedSince: Long?, now: Long): Action = when {
        relay -> Action.IGNORE
        !ended -> Action.LIST
        !listed -> Action.IGNORE
        endedSince == null -> Action.MARK
        now - endedSince >= ENDED_GRACE_MS -> Action.REMOVE
        else -> Action.IGNORE
    }
}
