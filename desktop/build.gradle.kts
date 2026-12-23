// Windows app of IPVIO Stream (T-486, ADR 0013). Its dependencies stay in this file; :app keeps its own.
plugins {
    // No version here: the Kotlin Gradle plugin already is on the class path of the root project (2.5.0, through kotlin-compose)
    id("org.jetbrains.kotlin.jvm")
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

// The shared sources of the app, unchanged, without the files listed in app-exclude.txt (one name per line, "#" = why)
val appSources = rootProject.file("app/src/main/java")
val appExclude: Set<String> = providers.fileContents(layout.projectDirectory.file("app-exclude.txt")).asText.get().lines()
    .map { it.substringBefore('#').trim() }.filter { it.isNotEmpty() }.toSet()

kotlin {
    jvmToolchain(21)
    sourceSets.main {
        kotlin.srcDir(appSources)
        // Only below app/: a desktop version of a file may have the same name and package
        val (root, names) = appSources.path to appExclude
        kotlin.exclude { it.file.path.startsWith(root) && it.name in names }
        // Until the compatibility layer is in: needs PlayerUaLogic and StalkerStreamLogic, which need Item and Kind
        kotlin.exclude("com/ipvio/stream/desktop/player/MpvSetup.kt")
    }
    sourceSets.test { kotlin.exclude("com/ipvio/stream/desktop/player/MpvSetupTest.kt") }
}

dependencies {
    // Skia and Skiko of the machine that builds: Windows on the runner, Linux for development under Xvfb
    implementation(compose.desktop.currentOs)

    // Same versions as in app/build.gradle.kts
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // Android's own org.json (Android brings it with the system)
    implementation("com.vaadin.external.google:android-json:0.0.20131108.vaadin1")

    // The player (libmpv) for player/engine. The native Windows library is separate: tools/windows-native
    implementation("org.openani.mediamp:mediamp-mpv:0.6.0")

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

// The Windows installer (T-486 W4, owned by W3/W4)
apply(from = "packaging/windows.gradle")
