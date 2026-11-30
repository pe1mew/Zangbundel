// SPDX-License-Identifier: Apache-2.0
// core/protocol: CBOR codec, documents, frames, reassembly, carousel, state machines,
// Transport and Crypto interfaces (design/ble-protocol.md). No Android, network, storage or crypto library.
// Kotlin Multiplatform (architecture A-27): common code in src/main/kotlin, what the platform supplies in
// src/jvmMain and src/appleMain. The JVM tests (src/test) and the fuzz targets (src/fuzz) stay on the JVM;
// src/commonTest runs on every target. src/engineTest holds the tests that run a leader and singers on the
// simulated radio: compiled into the JVM tests and into the Apple tests, where they run the engines as the
// iPhone does, with the simulation from core/testing's source and the crypto of platform/apple.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    jvmToolchain(17)
    jvm {
        val main = compilations.getByName("main")
        compilations.create("fuzz") {
            associateWith(main)
            defaultSourceSet {
                kotlin.srcDir("src/fuzz/kotlin")
                resources.srcDir("src/fuzz/resources")
                dependencies {
                    implementation(libs.jazzer.junit)
                    implementation(project(":core:testing"))
                    runtimeOnly(libs.junit.jupiter.engine)
                    runtimeOnly(libs.junit.platform.launcher)
                }
            }
        }
    }
    iosArm64()
    iosSimulatorArm64()
    macosArm64()
    applyDefaultHierarchyTemplate()
    sourceSets {
        commonMain {
            kotlin.srcDir("src/main/kotlin")
            dependencies {
                api(project(":core:model"))
                implementation(project(":core:songformat"))
                implementation(libs.kotlinx.coroutines.core)
            }
        }
        commonTest {
            dependencies {
                implementation(kotlin("test"))
                implementation(libs.kotlinx.coroutines.test)
            }
        }
        jvmTest {
            kotlin.srcDir("src/test/kotlin")
            kotlin.srcDir("src/engineTest/kotlin")
            dependencies {
                implementation(libs.junit)
                implementation(libs.kotlin.test.junit)
                implementation(libs.kotlinx.coroutines.test)
                implementation(project(":core:testing")) // JvmSodiumCrypto, fake clock
            }
        }
        appleTest {
            kotlin.srcDir("src/engineTest/kotlin")
            kotlin.srcDir("../testing/src/simulation/kotlin") // core/testing is a JVM module; its simulation is plain Kotlin
            dependencies {
                implementation(project(":platform:apple")) // AppleCrypto; a test dependency only, so no cycle
            }
        }
    }
}

// Fuzzing (test plan 3.4, architecture A-21, release check G-09): Jazzer targets in src/fuzz, on the JUnit 5
// platform in their own source set so the JUnit 4 tests stay as they are. Without JAZZER_FUZZ=1 every target
// runs its fixed and seed inputs (part of `check`); with JAZZER_FUZZ=1 Jazzer fuzzes one target per run,
// chosen with --tests, for the budget set in -Pfuzz.seconds (scripts/fuzz.sh).
val fuzzCompilation = kotlin.jvm().compilations.getByName("fuzz")
val fuzzTest by tasks.registering(Test::class) {
    description = "Runs the Jazzer targets; fuzzes when JAZZER_FUZZ=1."
    group = "verification"
    testClassesDirs = fuzzCompilation.output.classesDirs
    classpath = fuzzCompilation.output.allOutputs + fuzzCompilation.runtimeDependencyFiles + kotlin.jvm().compilations.getByName("main").output.allOutputs
    useJUnitPlatform()
    (project.findProperty("fuzz.seconds") as String?)?.let { systemProperty("jazzer.max_duration", it + "s") }
    environment("JAZZER_FUZZ", System.getenv("JAZZER_FUZZ") ?: "")
    outputs.upToDateWhen { false }
}
tasks.named("check") { dependsOn(fuzzTest) }
