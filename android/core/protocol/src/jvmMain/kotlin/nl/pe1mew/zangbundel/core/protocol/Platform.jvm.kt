// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol

internal actual class Lock

@Suppress("NOTHING_TO_INLINE")
internal actual inline fun <T> Lock.withLock(block: () -> T): T = synchronized(this, block)
