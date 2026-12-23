import java.util.Properties
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes

// Windows app of IPVIO Stream (T-486, ADR 0013). Its dependencies stay in this file; :app keeps its own.
buildscript {
    repositories { mavenCentral() }
    dependencies { classpath("org.ow2.asm:asm:9.10.1") }   // class RedirectCalls below; not part of the app
}
plugins {
    // No version here: the Kotlin Gradle plugin already is on the class path of the root project (2.5.0, through kotlin-compose)
    id("org.jetbrains.kotlin.jvm")
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

// ---- Shared sources: app/src/main/java, unchanged

fun listFile(name: String) = providers.fileContents(layout.projectDirectory.file(name)).asText.get().lines()
    .map { it.substringBefore('#').trim() }.filter { it.isNotEmpty() }

val appSources = rootProject.file("app/src/main/java")
val appTests = rootProject.file("app/src/test/java")
/** Files that are not compiled as they are. */
val appExclude: Set<String> = listFile("app-exclude.txt").toSet()
val testExclude: Set<String> = listFile("test-exclude.txt").toSet()
/** Files of which only the named declarations are used. */
val appExtract: List<String> = listFile("app-extract.txt")

/** Copies single declarations out of files that otherwise need Media3 or a WebView, so nothing is written twice. */
abstract class ExtractShared : DefaultTask() {
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val sources: DirectoryProperty
    @get:Input abstract val rules: ListProperty<String>
    @get:OutputDirectory abstract val out: DirectoryProperty

    private val decl = Regex("""^(@\w[^ ]*(\([^)]*\))? )*(internal |private |data |enum |sealed |abstract |open |suspend |const |inline |lateinit )*(object|class|interface|fun|val|var|typealias)\s+(<[^>]*>\s*)?([\w.]+)""")
    private val foreign = Regex("""^import (androidx\.media3|com\.wireguard|android\.webkit|android\.view\.(TextureView|SurfaceView|ViewGroup)|android\.widget\.FrameLayout|androidx\.compose\.ui\.viewinterop|android\.media\.MediaCodecList|android\.net\.http)\b.*""")

    @TaskAction fun run() {
        val dir = out.get().asFile
        dir.deleteRecursively(); dir.mkdirs()
        for (rule in rules.get()) {
            val (file, wanted) = rule.split(':', limit = 2).map { it.trim() }
            val lines = sources.get().asFile.resolve("com/ipvio/stream/$file").readLines()
            val first = lines.indexOfLast { it.startsWith("import ") } + 1
            val parts = LinkedHashMap<String, List<String>>()
            var i = first
            while (i < lines.size) {
                val from = i
                while (i < lines.size && !decl.containsMatchIn(lines[i])) i++
                if (i >= lines.size) break
                val name = decl.find(lines[i])!!.groupValues[6]
                i++
                while (i < lines.size && !decl.containsMatchIn(lines[i]) && !lines[i].startsWith("/**") && !lines[i].startsWith("@") && !lines[i].startsWith("//")) i++
                parts[name] = lines.subList(from, i)
            }
            val body = wanted.split(' ').filter { it.isNotEmpty() }.flatMap { w ->
                val names = w.split('-')
                var part = parts[names[0]] ?: error("$file has no declaration ${names[0]}")
                for (m in names.drop(1)) { part = without(part, m, file) ?: error("$file has no member $m"); while (true) part = without(part, m, file) ?: break }
                part
            }
            dir.resolve(file.removeSuffix(".kt") + "Parts.kt").writeText((listOf("// Generated from $file, see desktop/app-extract.txt") +
                lines.subList(0, first).filterNot { foreign.matches(it) } + body).joinToString("\n") + "\n")
        }
    }

    /** Leaves out one member, with its comment, by the indentation of the file (4 spaces). */
    private fun without(part: List<String>, member: String, file: String): List<String>? {
        val at = part.indexOfFirst { Regex("""^    (@\w+ |\w+ )*(fun|val|var|class|object) $member\b""").containsMatchIn(it) }
        if (at < 0) return null
        var from = at
        while (Regex("""^    ( ?\*|/\*\*|//|@).*""").matches(part[from - 1])) from--
        var to = at + 1
        while (part[to].isNotBlank() && !part[to].startsWith("    }") && part[to] != "}") to++
        if (part[to].startsWith("    }")) to++ else if (part[at].trimEnd().endsWith("{")) while (!part[to++].startsWith("    }")) { }
        return part.subList(0, from) + part.subList(to, part.size)
    }
}
val extractShared = tasks.register<ExtractShared>("extractShared") {
    sources = appSources
    rules = appExtract
    out = layout.buildDirectory.dir("generated/shared")
}

// ---- BuildConfig and R, which the Android plugin generates for :app

val secrets = Properties().apply { rootProject.file("secrets.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) } }
fun secret(name: String, extra: String = ""): String =
    (secrets.getProperty(name) ?: System.getenv(name) ?: "").trim().filter { it.isLetterOrDigit() || it in extra }
val appBuild = providers.fileContents(rootProject.layout.projectDirectory.file("app/build.gradle.kts")).asText.get()
val appCode = Regex("""versionCode = (\d+)""").find(appBuild)!!.groupValues[1]
val appVersion = Regex("""versionName = "([^"]+)"""").find(appBuild)!!.groupValues[1]
val appRes = rootProject.file("app/src/main/res")

abstract class GenerateAndroidNames : DefaultTask() {
    @get:Input abstract val config: MapProperty<String, String>
    @get:Input abstract val resources: ListProperty<String>
    @get:OutputDirectory abstract val out: DirectoryProperty

    @TaskAction fun run() {
        val dir = out.get().asFile
        dir.deleteRecursively(); dir.mkdirs()
        dir.resolve("BuildConfig.kt").writeText("package com.ipvio.stream\n\nobject BuildConfig {\n    const val DEBUG = false\n" +
            config.get().toSortedMap().entries.joinToString("") { (k, v) -> "    const val $k = $v\n" } + "}\n")
        val ids = resources.get().sorted().mapIndexed { i, p -> p to i + 1 }
        val byKind = ids.groupBy { it.first.substringBefore('/') }
        dir.resolve("R.kt").writeText("package com.ipvio.stream\n\nobject R {\n" + byKind.entries.joinToString("") { (k, l) ->
            "    object $k {\n" + l.joinToString("") { (p, id) -> "        const val ${p.substringAfter('/').substringBeforeLast('.')} = $id\n" } + "    }\n"
        } + "}\n\ninternal object ResourceTable {\n    private val paths = arrayOf(" + ids.joinToString { "\"${it.first}\"" } + ")\n    fun path(id: Int): String = paths[id - 1]\n}\n")
    }
}
val generateAndroidNames = tasks.register<GenerateAndroidNames>("generateAndroidNames") {
    config = mapOf(
        "BUILD_TYPE" to "\"release\"", "VERSION_CODE" to appCode, "VERSION_NAME" to "\"$appVersion\"",
        "TMDB_KEY" to "\"${secret("TMDB_KEY")}\"", "OMDB_KEY" to "\"${secret("OMDB_KEY")}\"",
        "GOOGLE_CLIENT_ID" to "\"${secret("GOOGLE_CLIENT_ID", "-._")}\"", "GOOGLE_CLIENT_SECRET" to "\"${secret("GOOGLE_CLIENT_SECRET", "-._")}\"",
        "TRAKT_CLIENT_ID" to "\"${secret("TRAKT_CLIENT_ID", "-._")}\""
    )
    resources = listOf("font", "drawable").flatMap { d -> appRes.resolve(d).list().orEmpty().filter { !it.endsWith(".xml") }.map { "$d/$it" } }
    out = layout.buildDirectory.dir("generated/names")
}

kotlin {
    jvmToolchain(21)
    // Parts of Compose that Android has declared stable and the desktop version still marks as experimental
    compilerOptions.optIn.addAll("androidx.compose.foundation.ExperimentalFoundationApi", "androidx.compose.ui.text.ExperimentalTextApi")
    sourceSets.main {
        kotlin.srcDir(appSources)
        kotlin.srcDir(extractShared)
        kotlin.srcDir(generateAndroidNames)
        // Only below app/: a desktop version of a file may have the same name and package
        val (root, names) = appSources.path to appExclude
        kotlin.exclude { it.file.path.startsWith(root) && it.name in names }
    }
    sourceSets.test {
        // The JVM tests of the app run against the desktop build as well
        kotlin.srcDir(appTests)
        val (root, names) = appTests.path to testExclude
        kotlin.exclude { it.file.path.startsWith(root) && it.name in names }
    }
}

tasks.processResources {
    from(appRes) { include("font/*", "drawable/*.png") }
}

// ---- Calls that behave differently here than on Android

/**
 * Changes the target of a few calls in the compiled shared code, so app/ stays as it is.
 *
 * `File.renameTo`: Android replaces an existing file, Windows refuses. About twenty places of the app write "new file, then
 * rename over the old one". They go to `FileMoves`.
 *
 * `Dialog` and `Popup` of Compose: they go to `KeyLayers.kt`, which knows the open dialogs and gives them the arrow keys and Back.
 *
 * `AutoStartRow` of BoomerSettings.kt goes to `MenuEntries.kt`, which leaves it out.
 *
 * `PhoneImport.localIp`: goes to `LanAddress`, which skips the virtual network cards of a PC.
 *
 * `Reminders.fire`: goes to `DesktopReminders`; the card in the window reports the reminder, also after a minimized window.
 *
 * `Recorder.delete`: goes to `RecordingFiles`; a running recording closes its file first, else Windows keeps it.
 */
class RedirectCalls(private val dir: Provider<Directory>) : Action<Task> {
    override fun execute(t: Task) {
        val classes = dir.get().asFile
        val own = "com/ipvio/stream/desktop/platform"
        val windows = setOf("androidx/compose/ui/window/Dialog_skikoKt", "androidx/compose/ui/window/Popup_skikoKt")
        classes.walk().filter { it.extension == "class" && own !in it.invariantSeparatorsPath }.forEach { f ->
            var hit = false
            val reader = ClassReader(f.readBytes())
            val writer = ClassWriter(reader, 0)
            reader.accept(object : ClassVisitor(Opcodes.ASM9, writer) {
                override fun visitMethod(a: Int, n: String?, d: String?, s: String?, e: Array<out String>?): MethodVisitor =
                    object : MethodVisitor(Opcodes.ASM9, super.visitMethod(a, n, d, s, e)) {
                        override fun visitMethodInsn(op: Int, owner: String, name: String, desc: String, itf: Boolean) {
                            if (owner == "java/io/File" && name == "renameTo") {
                                hit = true
                                super.visitMethodInsn(Opcodes.INVOKESTATIC, "$own/FileMoves", "renameTo", "(Ljava/io/File;Ljava/io/File;)Z", false)
                            } else if (owner in windows && (name == "Dialog" || name == "Popup")) {
                                hit = true
                                super.visitMethodInsn(op, "$own/KeyLayersKt", name, desc, itf)
                            } else if (owner == "com/ipvio/stream/BoomerSettingsKt" && name == "AutoStartRow") {
                                hit = true
                                super.visitMethodInsn(op, "$own/MenuEntries", name, desc, itf)
                            } else if (owner == "com/ipvio/stream/Reminders" && name == "fire") {
                                hit = true
                                super.visitMethodInsn(Opcodes.INVOKESTATIC, "com/ipvio/stream/DesktopReminders", name, "(L$owner;" + desc.substring(1), false)
                            } else if (owner == "com/ipvio/stream/Recorder" && name == "delete") {
                                hit = true
                                super.visitMethodInsn(Opcodes.INVOKESTATIC, "com/ipvio/stream/RecordingFiles", name, "(L$owner;" + desc.substring(1), false)
                            } else if (owner == "com/ipvio/stream/PhoneImport\$Companion" && name == "localIp") {
                                hit = true
                                super.visitMethodInsn(Opcodes.INVOKESTATIC, "com/ipvio/stream/desktop/remote/LanAddress", name, "(L$owner;" + desc.substring(1), false)
                            } else super.visitMethodInsn(op, owner, name, desc, itf)
                        }
                    }
            }, 0)
            if (hit) f.writeBytes(writer.toByteArray())
        }
    }
}
tasks.named<KotlinCompile>("compileKotlin") {
    doLast(RedirectCalls(destinationDirectory))
}

dependencies {
    // Skia and Skiko of the machine that builds: Windows on the runner, Linux for development under Xvfb
    implementation(compose.desktop.currentOs)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.11.0")

    // Same versions as in app/build.gradle.kts
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Behind the coil.* names of Coil 2 that the shared code uses
    implementation("io.coil-kt.coil3:coil-compose:3.7.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.7.0")
    // Behind android.database.sqlite
    implementation("org.xerial:sqlite-jdbc:3.55.0.0")
    // Windows DPAPI for logins
    implementation("net.java.dev.jna:jna-platform:5.19.1")

    // The player (libmpv) for player/engine. The native Windows library is separate: tools/windows-native
    implementation("org.openani.mediamp:mediamp-mpv:0.6.0")

    testImplementation("junit:junit:4.13.2")
    // The real mpv for RealPlaybackTest, tests only: published for Windows and Linux. The app gets its own build, see packaging
    testRuntimeOnly("org.openani.mediamp:mediamp-mpv-runtime-" + (if (System.getProperty("os.name").startsWith("Windows")) "windows-x64" else "linux-x64") + ":0.6.0")
}

compose.desktop {
    application {
        // Without this the app would run on and be packaged with the JVM of the Gradle daemon (25), not the project's 21
        javaHome = javaToolchains.launcherFor(java.toolchain).get().metadata.installationPath.asFile.absolutePath
        mainClass = "com.ipvio.stream.desktop.MainKt"
        nativeDistributions {
            packageName = "IPVIO Stream"
            // Parts of Java the app needs beyond the minimum: SQLite, name lookup, TLS, JNA, coroutines
            modules("java.instrument", "java.management", "java.naming", "java.sql", "jdk.crypto.ec", "jdk.management", "jdk.unsupported")
            // The Windows certificate store, for the player's certificate check (TlsTrust). The module exists on Windows only
            if (System.getProperty("os.name").startsWith("Windows")) modules("jdk.crypto.mscapi")
        }
    }
}

tasks.test {
    // Some tests of the app read its sources, with paths that start in app/
    workingDir = rootProject.file("app")
    systemProperty("ipvio.home", layout.buildDirectory.dir("test-home").get().asFile.path)
}

/** The whole app in a real window against a made-up provider, see AppCheck.kt. Needs a screen. */
tasks.register<JavaExec>("appCheck") {
    group = "verification"
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "com.ipvio.stream.desktop.check.AppCheckKt"
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
    systemProperty("check.out", layout.buildDirectory.dir("app-check").get().asFile.path)
}

// The Windows installer (T-486 W4, owned by W3/W4)
apply(from = "packaging/windows.gradle")
