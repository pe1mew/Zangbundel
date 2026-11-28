// SPDX-License-Identifier: Apache-2.0
@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlin.experimental.ExperimentalNativeApi::class)

package nl.pe1mew.zangbundel.core.songformat

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.toKString
import kotlinx.cinterop.usePinned
import platform.posix.SEEK_END
import platform.posix.SEEK_SET
import platform.posix.fclose
import platform.posix.fopen
import platform.posix.fread
import platform.posix.fseek
import platform.posix.ftell
import platform.posix.getenv

actual fun corpus(name: String): ByteArray {
    val root = getenv("ZB_CORPUS")?.toKString() ?: getenv("SIMCTL_CHILD_ZB_CORPUS")?.toKString() ?: error("ZB_CORPUS is not set")
    val f = fopen("$root/$name", "rb") ?: error("missing $root/$name")
    try {
        fseek(f, 0, SEEK_END)
        val size = ftell(f).toInt()
        fseek(f, 0, SEEK_SET)
        val out = ByteArray(size)
        if (size > 0) out.usePinned { fread(it.addressOf(0), 1u, size.toULong(), f) }
        return out
    } finally {
        fclose(f)
    }
}
actual val platformName: String = kotlin.native.Platform.osFamily.name + "/" + kotlin.native.Platform.cpuArchitecture.name
