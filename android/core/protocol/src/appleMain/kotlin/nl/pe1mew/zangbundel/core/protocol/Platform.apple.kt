// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol

import platform.Foundation.NSRecursiveLock

internal actual class Lock {
    @PublishedApi internal val native = NSRecursiveLock()
}

internal actual inline fun <T> Lock.withLock(block: () -> T): T {
    native.lock()
    try {
        return block()
    } finally {
        native.unlock()
    }
}
