// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol.engine

import nl.pe1mew.zangbundel.core.protocol.Lock
import nl.pe1mew.zangbundel.core.protocol.withLock

/**
 * A singer of a gathering with a join code sees nothing of it until the leader accepts the code
 * (FR-GATH-05, guiDesign D-26, assessment SP-43 and SP-49). The broadcast is heard from the start, so what
 * it carries is held here, in order of arrival, and shown once [admit] is called. A singer that joins
 * without a code is admitted from the start, so an open gathering shows its songs as soon as they come.
 *
 * At most [cap] items are held; beyond that the oldest goes, so a refused singer that stays in the
 * dialog cannot fill the memory with songs it will never see.
 *
 * Only what [keep] accepts is held. The engine reports every frame it hears, several a second, and none
 * of that is for the page: held with the rest, it pushed the songs out of the [cap] within half a minute,
 * and a singer accepted after that saw an empty page (found on a phone on 2026-11-30). Once admitted,
 * everything passes, kept or not.
 *
 * Both apps use this class: the Android app in `Gathering`, the iOS app in `SingerSession`.
 */
class Admission<T>(admitted: Boolean, private val cap: Int = HELD_MAX, private val keep: (T) -> Boolean = { true }) {
    private val lock = Lock()
    private var open = admitted
    private val held = ArrayDeque<T>()

    val admitted: Boolean get() = lock.withLock { open }

    /** What to show now: [item] itself once admitted; before that nothing, and [item] is held. */
    fun offer(item: T): List<T> = lock.withLock {
        if (open) return@withLock listOf(item)
        if (!keep(item)) return@withLock emptyList()
        if (held.size >= cap) held.removeFirst()
        held.addLast(item)
        emptyList()
    }

    /** The leader accepted the code: everything held, oldest first; from now on [offer] passes through. */
    fun admit(): List<T> = lock.withLock {
        open = true
        held.toList().also { held.clear() }
    }

    companion object {
        const val HELD_MAX = 64
    }
}
