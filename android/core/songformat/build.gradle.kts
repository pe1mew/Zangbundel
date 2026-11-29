// SPDX-License-Identifier: Apache-2.0
// core/songformat: parser, canonical form, hash, line list, library file, report codes,
// setlists, archive and snapshot reader (song-format sections 4–13). No Android, network or storage.
// Kotlin Multiplatform (architecture A-27): common code in src/main/kotlin, what the platform supplies in
// src/jvmMain and src/appleMain. The JVM tests (src/test) and the fuzz targets (src/fuzz) stay on the JVM;
// src/commonTest runs on every target.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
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
                implementation(libs.kotlinx.serialization.json)
            }
        }
        commonTest {
            kotlin.srcDir("src/corpusCheck/kotlin") // the corpus check, compiled into core/framework too (A-29)
            dependencies { implementation(kotlin("test")) }
        }
        jvmTest {
            kotlin.srcDir("src/test/kotlin")
            dependencies {
                implementation(libs.junit)
                implementation(libs.kotlin.test.junit)
                implementation(project(":core:testing")) // conformance vectors (test plan 3.2)
            }
        }
    }
}

// The native tests read the corpus from the file system.
val corpusDir = rootProject.file("core/testing/src/main/resources/conformance").absolutePath
tasks.withType<org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeTest>().configureEach {
    environment("ZB_CORPUS", corpusDir)
    environment("SIMCTL_CHILD_ZB_CORPUS", corpusDir) // the simulator passes this on as ZB_CORPUS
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
