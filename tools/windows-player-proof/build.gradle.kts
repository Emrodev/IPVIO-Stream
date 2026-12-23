import org.gradle.internal.os.OperatingSystem
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "2.5.0"
    kotlin("plugin.compose") version "2.5.0"
    id("org.jetbrains.compose") version "1.13.0"
}

val mediamp = "0.6.0"

// The unpacked native libraries lie next to the program. -PnativeJar=<file> takes our own build (tools/windows-native).
val nativeLibraries: Configuration by configurations.creating { isTransitive = false }

dependencies {
    implementation(compose.desktop.currentOs)
    implementation("org.openani.mediamp:mediamp-mpv:$mediamp")
    implementation("net.java.dev.jna:jna:5.19.1")
    testImplementation("junit:junit:4.13.2")

    val ownBuild = providers.gradleProperty("nativeJar").orNull
    val system = if (OperatingSystem.current().isWindows) "windows-x64" else "linux-x64"
    if (ownBuild != null) nativeLibraries(files(ownBuild))
    else nativeLibraries("org.openani.mediamp:mediamp-mpv-runtime-$system:$mediamp")
}

kotlin {
    jvmToolchain(21)
    // The engine is the one of the Windows app, not a copy
    val app = "../../desktop/src"
    sourceSets["main"].kotlin.srcDir("$app/main/kotlin/com/ipvio/stream/desktop/player/engine")
    sourceSets["main"].kotlin.srcDir(layout.buildDirectory.dir("engine-interface"))
    sourceSets["test"].kotlin.srcDir("$app/test/kotlin/com/ipvio/stream/desktop/player/engine")
}

val engineInterface by tasks.registering(Sync::class) {
    from("../../desktop/src/main/kotlin/com/ipvio/stream/desktop/player/MpvEngine.kt")
    into(layout.buildDirectory.dir("engine-interface"))
}
tasks.named("compileKotlin") { dependsOn(engineInterface) }

val programFiles by tasks.registering(Sync::class) {
    from(nativeLibraries.elements.map { jars -> jars.map { zipTree(it) } }) {
        exclude("META-INF/**")
        into("common/mpv")
    }
    // -PsamplesDir and -PnoticesDir: folders that the workflow prepares
    providers.gradleProperty("samplesDir").orNull?.let { from(it) { into("common/samples") } }
    providers.gradleProperty("noticesDir").orNull?.let { from(it) { into("common/licenses") } }
    into(layout.buildDirectory.dir("program-files"))
}
tasks.matching { it.name == "prepareAppResources" }.configureEach { dependsOn(programFiles) }

compose.desktop {
    application {
        mainClass = "com.ipvio.stream.proof.MainKt"
        jvmArgs += listOf("-Xmx512m", "-Dfile.encoding=UTF-8")
        nativeDistributions {
            targetFormats(TargetFormat.Msi)
            packageName = "IPVIO-Player-Proof"
            packageVersion = "0.1.0"
            description = "Player proof for the Windows version of IPVIO Stream"
            vendor = "IPVIO"
            modules("jdk.httpserver", "jdk.management", "jdk.unsupported", "jdk.crypto.ec")
            appResourcesRootDir.set(layout.buildDirectory.dir("program-files"))
        }
    }
}
