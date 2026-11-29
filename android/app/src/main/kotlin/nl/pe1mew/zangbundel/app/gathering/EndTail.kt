// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.app.gathering

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The tail of an ended campfire: for a minute after *Afsluiten* the old session keeps sending the end, in the
 * background, while the user is back on the home screen (ble-protocol 10.10); then it lets go of the radio and
 * of the foreground service.
 *
 * A campfire started or joined inside that minute uses the same radio and the same service. Left alone, the
 * tail's stop would take both away from it when the minute was up: seen on 2026-11-29 on a Samsung S9, where a
 * second campfire was left with its beacon only and no singer received a song. So whatever starts next calls
 * [finish] first, which cuts the tail short and returns only when it has let go.
 */
internal class EndTail(private val scope: CoroutineScope) {
    private var job: Job? = null

    /** Whether an ended campfire is still sending its end. */
    val running: Boolean get() = job?.isActive == true

    /**
     * Runs [linger] in the background, which sends the end and stops the radio when it is done or cancelled, and
     * after it [release], which lets go of everything else; [release] runs also when the tail is cut short.
     */
    fun start(linger: suspend () -> Unit, release: suspend () -> Unit) {
        job = scope.launch {
            try {
                linger()
            } finally {
                withContext(NonCancellable) { release() }
            }
        }
    }

    /** Cuts a running tail short and waits until it has let go; returns at once when none runs. */
    suspend fun finish() {
        job?.cancelAndJoin()
        job = null
    }
}
