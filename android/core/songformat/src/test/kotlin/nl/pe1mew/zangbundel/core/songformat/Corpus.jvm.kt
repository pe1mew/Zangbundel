// SPDX-License-Identifier: Apache-2.0
package nl.pe1mew.zangbundel.core.songformat

actual fun corpus(name: String): ByteArray =
    checkNotNull(object {}.javaClass.classLoader.getResourceAsStream("conformance/$name")) { "missing $name" }.use { it.readBytes() }
actual val platformName: String = "jvm"
