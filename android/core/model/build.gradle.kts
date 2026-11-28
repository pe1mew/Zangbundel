// SPDX-License-Identifier: Apache-2.0
// core/model: ids, song references, setlist entries, gathering and role states.
// May depend on the Kotlin standard library only (architecture section 4).
// Kotlin Multiplatform (architecture A-27): all of it is common code, in src/main/kotlin.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    jvmToolchain(17)
    jvm()
    iosArm64()
    iosSimulatorArm64()
    macosArm64()
    sourceSets {
        commonMain { kotlin.srcDir("src/main/kotlin") }
        commonTest {
            kotlin.srcDir("src/test/kotlin")
            dependencies { implementation(kotlin("test")) }
        }
    }
}
