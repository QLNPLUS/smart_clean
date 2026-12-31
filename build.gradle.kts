import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile

plugins { base }

@Suppress("UNCHECKED_CAST")
val matrix = JsonSlurper().parse(file("targets.json")) as Map<String, Any>
@Suppress("UNCHECKED_CAST")
val nodes = matrix.getValue("nodes") as Map<String, Map<String, Any>>
val requested = providers.gradleProperty("node").orNull
val requestedFamily = providers.gradleProperty("family").orNull
val offline = gradle.startParameter.isOffline
val windows = System.getProperty("os.name").lowercase().contains("win")
val javaSuffix = if (windows) "java.exe" else "java"
fun resolveJdk(major: Int): File {
    val raw = System.getenv("JAVA${major}_HOME")
        ?: if (Runtime.version().feature() == major) System.getProperty("java.home") else null
        ?: throw GradleException("Set JAVA${major}_HOME to JDK $major")
    val home = file(raw).canonicalFile
    check(File(home, "bin/$javaSuffix").isFile) { "Invalid JDK $major home" }
    return home
}
fun key(node: String) = node.replace('.', '_').replace('-', '_')

// Stonecutter, not this normalizer, chooses the active version branch.
// Only remove its reviewed two-arm comment scaffold to keep debug line numbers.
val conditional = Regex("""(?ms)^([ \t]*)//\? if [^\n]+ \{\n(.*?)^\1(\*/)?//\?\} else \{\n(.*?)^\1(\*/)?//\?\}\n""")
fun normalizeJava(input: String): String {
    val source = input.replace("\r\n", "\n")
    val output = conditional.replace(source) { m ->
        val (indent, modern, modernEnd, legacy, legacyEnd) = m.destructured
        val a = modern.trimStart().startsWith("/*")
        val b = legacy.trimStart().startsWith("/*")
        val selected = when {
            a && modernEnd == "*/" && !b && legacyEnd.isEmpty() -> legacy
            b && legacyEnd == "*/" && !a && modernEnd.isEmpty() -> modern
            else -> throw GradleException("Ambiguous or unsupported generated conditional")
        }
        check(selected.endsWith("\n") && selected.startsWith(indent) && !selected.contains("//?")) {
            "Malformed active Stonecutter arm"
        }
        selected
    }
    check(!output.contains("//? if") && !output.contains("//?}")) {
        "Unsupported nested/version scaffold; use an explicit native adapter or simple two-arm condition"
    }
    return output
}
val generateTasks = linkedMapOf<String, TaskProvider<Task>>()
val nativeTasks = linkedMapOf<String, TaskProvider<Exec>>()
val noticeTasks = linkedMapOf<String, TaskProvider<Exec>>()
nodes.forEach { (node, meta) ->
    val family = meta.getValue("family").toString()
    val export = file("families/$family/versions/$node/build/smartclean-export")
    val nativeDir = file("platforms/$node")
    val output = layout.buildDirectory.dir("generated/stonecutter/$node")
    val gen = tasks.register("generate_${key(node)}") {
        group = "smartclean"
        description = "Generate $node family source only"
        dependsOn(gradle.includedBuild(family).task(":$node:exportSmartClean"))
        inputs.dir(export)
        outputs.dir(output)
        doLast {
            val dest = output.get().asFile.canonicalFile
            val generatedRoot = layout.buildDirectory.dir("generated/stonecutter").get().asFile.canonicalFile
            check(dest.parentFile == generatedRoot && dest.name == node) { "Unexpected generated path" }
            check(export.isDirectory) { "Missing Stonecutter output for $node" }
            val files = fileTree(export).matching { include("**/*.java") }.files.sortedBy { it.relativeTo(export).invariantSeparatorsPath }
            check(files.isNotEmpty()) { "Empty generated source for $node" }
            project.delete(dest)
            dest.mkdirs()
            files.forEach { src ->
                val rel = src.relativeTo(export).invariantSeparatorsPath
                check(!File(nativeDir, "src/main/java/$rel").exists()) { "Duplicate Java source $node/$rel" }
                val target = File(dest, rel)
                target.parentFile.mkdirs()
                target.writeText(normalizeJava(src.readText(Charsets.UTF_8)), Charsets.UTF_8)
            }
            File(dest, ".smartclean-generated").writeText("$node\n")
            logger.lifecycle("$node: generated ${files.size} shared source files")
        }
    }
    generateTasks[node] = gen
    val run = tasks.register<Exec>("build_${key(node)}") {
        group = "smartclean"
        description = "Build $node with its native Gradle wrapper"
        dependsOn(gen)
        workingDir(nativeDir)
        doFirst {
            val daemon = resolveJdk((meta.getValue("nativeDaemonJava") as Number).toInt())
            val target = resolveJdk((meta.getValue("java") as Number).toInt())
            environment("JAVA_HOME", daemon.path)
            environment("PATH", File(daemon, "bin").path + File.pathSeparator + System.getenv("PATH").orEmpty())
            val installations = listOf(daemon, target).distinct().joinToString(",") { it.path }
            val pre = if (windows) listOf("cmd.exe", "/d", "/c", "gradlew.bat") else listOf("sh", "gradlew")
            val contract = if (meta.getValue("businessNotices") == true && meta["loader"] != "neoforge") listOf("-I", "tools/check-notice.gradle", "noticeContract") else emptyList()
            commandLine(pre + listOf("build", "--no-daemon", "--no-build-cache", "--max-workers=2", "--console=plain",
                "-Porg.gradle.java.installations.paths=$installations") + contract + if (offline) listOf("--offline") else emptyList())
            logger.lifecycle("$node: native Gradle ${meta["gradle"]}, daemon Java ${meta["nativeDaemonJava"]}, toolchain Java ${meta["java"]}")
        }
        doLast {
            val artifact = File(nativeDir, "build/libs/${meta["artifact"]}")
            check(artifact.isFile) { "Expected artifact missing: ${artifact.name}" }
            logger.lifecycle("$node: ${artifact.relativeTo(rootDir)}")
        }
    }
    nativeTasks[node] = run
    if (meta.getValue("businessNotices") == true) {
        noticeTasks[node] = tasks.register<Exec>("verifyNotice_${key(node)}") {
            group = "verification"
            description = "Run $node's original native notice contract; NeoForge requires an explicitly prepared local server fixture"
            dependsOn(gen)
            workingDir(nativeDir)
            doFirst {
                if (meta["loader"] == "neoforge") {
                    check(File(nativeDir, "build/notice-server/eula.txt").isFile) {
                        "Prepare the isolated server with its accepted EULA before requesting the NeoForge runtime contract."
                    }
                }
                val daemon = resolveJdk((meta.getValue("nativeDaemonJava") as Number).toInt())
                val target = resolveJdk((meta.getValue("java") as Number).toInt())
                environment("JAVA_HOME", daemon.path)
                environment("PATH", File(daemon, "bin").path + File.pathSeparator + System.getenv("PATH").orEmpty())
                val installations = listOf(daemon, target).distinct().joinToString(",") { it.path }
                val pre = if (windows) listOf("cmd.exe", "/d", "/c", "gradlew.bat") else listOf("sh", "gradlew")
                commandLine(pre + listOf("-I", "tools/check-notice.gradle", "noticeContract",
                    "--no-daemon", "--max-workers=2", "--console=plain", "-Porg.gradle.java.installations.paths=$installations") +
                    if (offline) listOf("--offline") else emptyList())
            }
        }
    }
}
fun requireNode() = check(requested in nodes) { "Set -Pnode to one of: ${nodes.keys.joinToString()}" }
tasks.register("targetMatrix") {
    group = "smartclean"
    doLast { println(JsonOutput.prettyPrint(JsonOutput.toJson(nodes))) }
}
tasks.register("generateNode") {
    group = "smartclean"
    if (requested in nodes) dependsOn(generateTasks.getValue(requested!!))
    doLast { requireNode() }
}
tasks.register("generateMatrix") {
    group = "smartclean"
    dependsOn(generateTasks.values)
}
tasks.register("buildNode") {
    group = "smartclean"
    if (requested in nodes) dependsOn(nativeTasks.getValue(requested!!))
    doLast { requireNode() }
}
tasks.register("verifyNoticeNode") {
    group = "verification"
    if (requested in noticeTasks) dependsOn(noticeTasks.getValue(requested!!))
    doLast { check(requested in noticeTasks) { "Select a notice-enabled node" } }
}
tasks.register("buildMatrix") {
    group = "smartclean"
    dependsOn(nativeTasks.values)
}
tasks.register("buildFamily") {
    group = "smartclean"
    dependsOn(nativeTasks.filterKeys { nodes.getValue(it)["family"] == requestedFamily }.values)
    doLast { check(nodes.values.any { it["family"] == requestedFamily }) { "Set -Pfamily to a supported family" } }
}
fun checksum(file: File) = MessageDigest.getInstance("SHA-256").let { md ->
    file.inputStream().use { stream ->
        val buffer = ByteArray(65536)
        while (true) {
            val count = stream.read(buffer)
            if (count < 0) break
            md.update(buffer, 0, count)
        }
    }
    md.digest().joinToString("") { "%02x".format(it) }
}
tasks.register("releaseDryRun") {
    group = "verification"
    description = "Validate an already-built local JAR; writes local manifest only, never publishes"
    mustRunAfter(nativeTasks.values)
    doLast {
        requireNode()
        val node = requested!!
        val meta = nodes.getValue(node)
        val artifact = file("platforms/$node/build/libs/${meta["artifact"]}")
        check(artifact.isFile) { "Run buildNode first" }
        val descriptor = when (meta["loader"]) {
            "fabric" -> "fabric.mod.json"
            "forge" -> "META-INF/mods.toml"
            else -> "META-INF/neoforge.mods.toml"
        }
        val text = ZipFile(artifact).use { zip ->
            check(zip.getEntry(descriptor) != null) { "Unexpected loader descriptor" }
            zip.getInputStream(zip.getEntry(descriptor)).bufferedReader(Charsets.UTF_8).readText()
        }
        check(text.contains("smartclean") && text.contains(meta.getValue("modVersion").toString())) { "Unexpected product identity" }
        check(text.contains(meta.getValue("mc").toString())) { "Unexpected Minecraft compatibility metadata" }
        ZipFile(artifact).use { zip ->
            val notice = zip.getEntry("dev/qln/smartclean/util/BusinessNotice.class") != null
            check(notice == (meta.getValue("businessNotices") == true)) { "Unexpected business notice version feature" }
        }
        val manifest = linkedMapOf(
            "mode" to "local-validation-only",
            "publicationAllowed" to false,
            "node" to node,
            "minecraft" to meta["mc"],
            "loader" to meta["loader"],
            "loaderPin" to meta["loaderVersion"],
            "modVersion" to meta["modVersion"],
            "artifact" to artifact.name,
            "sha256" to checksum(artifact),
            "bytes" to artifact.length(),
            "descriptor" to descriptor,
            "descriptorContent" to text
        )
        val dest = layout.buildDirectory.file("release-dry-run/$node.json").get().asFile
        dest.parentFile.mkdirs()
        dest.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(manifest)) + "\n")
        logger.lifecycle("Local dry-run only: ${dest.relativeTo(rootDir)}")
    }
}
