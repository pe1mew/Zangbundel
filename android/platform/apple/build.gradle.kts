// SPDX-License-Identifier: Apache-2.0
// platform/apple: what the shared core needs from an iPhone, written in Kotlin (architecture A-30, A-31):
// the Transport over CoreBluetooth and the Crypto interface over libsodium. Apple targets only; nothing here
// is part of the Android app. macosArm64 is here so the crypto tests run on the Mac without a simulator.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    iosArm64()
    iosSimulatorArm64()
    macosArm64()
    applyDefaultHierarchyTemplate()
    sourceSets {
        appleMain {
            dependencies {
                api(project(":core:protocol"))
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.libsodium.bindings)
            }
        }
        appleTest {
            dependencies { implementation(kotlin("test")) }
        }
    }
}
