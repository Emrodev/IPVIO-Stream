// Windows app of IPVIO Stream (T-486, ADR 0013). Its dependencies stay in this file; :app keeps its own.
plugins {
    // No version here: the Kotlin Gradle plugin already is on the class path of the root project (2.5.0, through kotlin-compose)
    id("org.jetbrains.kotlin.jvm")
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    // Skia and Skiko of the machine that builds: Windows on the runner, Linux for development under Xvfb
    implementation(compose.desktop.currentOs)

    testImplementation("junit:junit:4.13.2")
}

compose.desktop {
    application {
        // Without this the app would run on and be packaged with the JVM of the Gradle daemon (25), not the project's 21
        javaHome = javaToolchains.launcherFor(java.toolchain).get().metadata.installationPath.asFile.absolutePath
        mainClass = "com.ipvio.stream.desktop.MainKt"
        nativeDistributions {
            packageName = "IPVIO Stream"
        }
    }
}
