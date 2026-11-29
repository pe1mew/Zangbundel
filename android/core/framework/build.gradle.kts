// SPDX-License-Identifier: Apache-2.0
// core/framework: packages the shared core as the framework the iOS app links (architecture A-29).
// Apple targets only; nothing here is part of the Android app. It adds no code of its own to the core but the
// corpus check, so the iOS app can run the conformance corpus on a real phone.
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    iosArm64()
    iosSimulatorArm64()
    applyDefaultHierarchyTemplate()
    targets.withType<KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "ZangbundelCore"
            isStatic = true
            export(project(":core:model"))
            export(project(":core:songformat"))
            export(project(":core:protocol"))
        }
    }
    sourceSets {
        appleMain {
            kotlin.srcDir("../songformat/src/corpusCheck/kotlin")
            dependencies {
                api(project(":core:model"))
                api(project(":core:songformat"))
                api(project(":core:protocol"))
                implementation(project(":platform:apple")) // the transport and the crypto binding (A-30, A-31)
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.serialization.json) // the corpus check reads expected.json
            }
        }
    }
}
