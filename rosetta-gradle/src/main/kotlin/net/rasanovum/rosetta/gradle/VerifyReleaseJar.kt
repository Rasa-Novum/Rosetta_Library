package net.rasanovum.rosetta.gradle

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.*
import org.gradle.work.DisableCachingByDefault
import org.objectweb.asm.ClassReader
import org.objectweb.asm.Type
import org.objectweb.asm.tree.AnnotationNode
import org.objectweb.asm.tree.ClassNode
import java.io.File
import java.io.InputStream
import java.util.jar.Manifest
import java.util.zip.ZipInputStream

@DisableCachingByDefault(because = "Checks the packaged archive without producing output")
abstract class VerifyReleaseJar : DefaultTask() {
    @get:InputFile @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val artifact: RegularFileProperty
    @get:Optional @get:InputFile @get:PathSensitive(PathSensitivity.NONE)
    abstract val mappings: RegularFileProperty

    @TaskAction
    fun verify() {
        verifyArchive(artifact.get().asFile, mappings.orNull?.asFile)
    }
}

internal fun verifyArchive(jar: File, mappings: File?) {
    val references = mutableListOf<Reference>()
    jar.inputStream().use { inspect(it, jar.name, mappings != null, references) }
    if (mappings != null && references.isNotEmpty()) verifyNames(mappings, references)
}

private fun ByteArray.json() = JsonParser.parseString(toString(Charsets.UTF_8)).asJsonObject

private fun inspect(stream: InputStream, path: String, forge: Boolean, refs: MutableList<Reference>) {
    val entries = mutableMapOf<String, ByteArray>()
    val classes = mutableSetOf<String>()
    ZipInputStream(stream.buffered()).use { zip ->
        while (true) {
            val name = zip.nextEntry?.name ?: break
            if (name.endsWith(".class")) classes.add(name)
            if (name == "META-INF/MANIFEST.MF" || name.endsWith(".json") || (forge && name.endsWith(".class")) ||
                name.startsWith("META-INF/") && name.endsWith(".jar")) {
                entries[name] = zip.readBytes()
            }
        }
    }
    fun entry(name: String) = checkNotNull(entries[name]) { "$path is missing $name" }
    val configs = entries.keys.filter { it.endsWith(".mixins.json") }
    if (configs.isNotEmpty()) {
        if (forge) {
            val manifest = Manifest(entry("META-INF/MANIFEST.MF").inputStream())
            val declared = manifest.mainAttributes.getValue("MixinConfigs").orEmpty().split(',').map(String::trim)
            for (config in configs) check(config in declared) { "$path does not register $config in MixinConfigs" }
            for (config in declared) entry(config)
        }
        for (name in configs) {
            val config = entry(name).json()
            val pkg = config["package"].asString.replace('.', '/')
            val refmap = config["refmap"]?.let { entry(it.asString).json() }
            val table = refmap?.getAsJsonObject("data")?.getAsJsonObject("searge") ?: refmap?.getAsJsonObject("mappings")
            for (side in listOf("mixins", "client", "server")) {
                for (mixin in config.getAsJsonArray(side) ?: continue) {
                    val cls = "$pkg/${mixin.asString.replace('.', '/')}"
                    check("$cls.class" in classes) { "$path!$name declares missing mixin $cls" }
                    if (!forge) continue
                    val node = ClassNode()
                    ClassReader(entry("$cls.class")).accept(node, ClassReader.SKIP_CODE)
                    collect(node, "$path!$cls", table?.getAsJsonObject(cls), refs)
                }
            }
        }
    }
    for ((name, bytes) in entries) if (name.endsWith(".jar")) {
        inspect(bytes.inputStream(), "$path!$name", forge, refs)
    }
}

private data class Reference(
    val location: String, val owner: String, val selector: String, val mapped: String?,
    val field: Boolean, val descriptor: String?
)

private operator fun AnnotationNode.get(key: String): Any? =
    values?.chunked(2)?.firstOrNull { it[0] == key }?.get(1)

private fun collect(node: ClassNode, location: String, table: JsonObject?, refs: MutableList<Reference>) {
    val mixin = node.invisibleAnnotations.orEmpty().first { it.desc.endsWith("/Mixin;") }
    val owners = (mixin["value"] as? List<*>).orEmpty().map { (it as Type).internalName } +
        (mixin["targets"] as? List<*>).orEmpty().map { it.toString().replace('.', '/') }
    fun record(selector: String, field: Boolean = false, shadow: Boolean = false, descriptor: String? = null) {
        val targets = if (selector.startsWith('L') && ';' in selector.substringBefore('(')) {
            listOf(selector.substringAfter('L').substringBefore(';'))
        } else owners
        val mapped = if (shadow) null else table?.get(selector)?.asString
        val desc = descriptor ?: selector.indexOf('(').takeIf { it >= 0 }?.let { selector.substring(it) }
        for (owner in targets) refs.add(Reference(location, owner, selector, mapped, field || ':' in selector, desc))
    }
    for (field in node.fields) {
        if (field.visibleAnnotations.orEmpty().any { it.desc.endsWith("/Shadow;") }) record(field.name, field = true, shadow = true)
    }
    fun visit(value: Any?) {
        when (value) {
            is List<*> -> value.forEach(::visit)
            is AnnotationNode -> {
                if (value.desc.endsWith("/At;")) (value["target"] as? String)?.let { record(it) }
                value.values?.forEach(::visit)
            }
        }
    }
    for (method in node.methods) {
        for (annotation in method.visibleAnnotations.orEmpty() + method.invisibleAnnotations.orEmpty()) {
            when (annotation.desc.substringAfterLast('/')) {
                "Shadow;" -> record(method.name + method.desc, shadow = true)
                "Accessor;" -> (annotation["value"] as? String)?.let { record(it, field = true) }
                "Invoker;" -> (annotation["value"] as? String)?.let { record(it, descriptor = method.desc) }
                else -> {
                    (annotation["method"] as? List<*>)?.filterIsInstance<String>()?.forEach { record(it) }
                    visit(annotation)
                }
            }
        }
    }
}

// A mixin targeting another mod can still inject at a mapped Minecraft call.
private fun verifyNames(file: File, references: List<Reference>) {
    val byOwner = references.groupBy { it.owner }
    val candidates = mutableMapOf<Reference, MutableSet<String>>()
    var active: List<Reference>? = null
    file.forEachLine { line ->
        if (!line.startsWith('\t')) {
            active = byOwner[line.substringBefore(' ')]
        } else if (active != null) {
            val parts = line.trim().split(' ')
            val name = parts.first()
            val descriptor = parts.getOrNull(1)?.takeIf { it.startsWith('(') }
            for (ref in active.orEmpty()) {
                if (ref.field != (descriptor == null)) continue
                val member = ref.selector.removePrefix("L${ref.owner};")
                if (member.substringBefore('(').substringBefore(':') != name) continue
                if (ref.descriptor != null && ref.descriptor != descriptor) continue
                candidates.getOrPut(ref) { mutableSetOf() }.add(parts.last() + descriptor.orEmpty())
            }
        }
    }
    val failures = candidates.mapNotNull { (ref, expected) ->
        val resolved = ref.mapped ?: ref.selector
        val member = resolved.removePrefix("L${ref.owner};").substringBefore(':')
        if (expected.any { it == member || it.substringBefore('(') == member && '(' !in member }) null
        else "${ref.location}: ${ref.selector} requires ${expected.joinToString()}, found ${ref.mapped ?: "no mapping"}"
    }
    check(failures.isEmpty()) { failures.joinToString("\n") }
}
