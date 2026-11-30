// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.protocol

/*
 * The platform seam of core/protocol (architecture A-27), with `payload/PlatformDeflate.kt`: a lock for the
 * classes other threads call into (`LeaderGattService`, `Admission`), and raw DEFLATE. Java gives them in src/jvmMain, Foundation and zlib in
 * src/appleMain. Everything else is common Kotlin, with core/model's `Portable.kt` for what Java used to give.
 */

/**
 * A re-entrant lock. On the JVM it is a plain object used with `synchronized`, exactly what `LeaderGattService`
 * had before the module became multiplatform; on Apple platforms an `NSRecursiveLock`. Never held across a
 * suspension point.
 */
internal expect class Lock()

/** Runs [block] holding the lock. */
internal expect inline fun <T> Lock.withLock(block: () -> T): T
