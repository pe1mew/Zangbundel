// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.app.gathering

/**
 * A singer of a gathering with a join code sees nothing of it until the leader accepts the code
 * (FR-GATH-05, guiDesign D-26, assessment SP-43). The broadcast is heard from the start, so what it
 * carries is held here, in order of arrival, and shown once [admit] is called. A singer that joins
 * without a code is admitted from the start, so an open gathering shows its songs as soon as they come.
 *
 * At most [cap] items are held; beyond that the oldest goes, so a refused singer that stays in the
 * dialog cannot fill the memory with songs it will never see.
 */
internal class Admission<T>(admitted: Boolean, private val cap: Int = HELD_MAX) {
    @Volatile var admitted: Boolean = admitted
        private set

    private val held = ArrayDeque<T>()

    /** What to show now: [item] itself once admitted; before that nothing, and [item] is held. */
    @Synchronized
    fun offer(item: T): List<T> {
        if (admitted) return listOf(item)
        if (held.size >= cap) held.removeFirst()
        held.addLast(item)
        return emptyList()
    }

    /** The leader accepted the code: everything held, oldest first; from now on [offer] passes through. */
    @Synchronized
    fun admit(): List<T> {
        admitted = true
        return held.toList().also { held.clear() }
    }

    internal companion object {
        const val HELD_MAX = 64
    }
}
