package net.rasanovum.rosetta.gradle

import com.google.gson.Gson
import org.gradle.api.file.DuplicatesStrategy
import org.gradle.kotlin.dsl.*
import org.gradle.language.jvm.tasks.ProcessResources

internal fun RosettaTarget.configureMetadata(javaVersion: Int) = with(project) {
    val gson = Gson()
    fun escape(value: String) = gson.toJson(value).removeSurrounding("\"")
    fun names(key: String) = required(key).split(',').joinToString("\",\"") { escape(it.trim()) }
    val forgeVersion = optional("deps.forge_version").orEmpty()
    val range = optional("deps.minecraft_range")
    val props = mapOf(
        "version" to version.toString(), "modId" to modId,
        "modName" to required("mod.name"), "mod_name" to required("mod.name"),
        "modDescription" to required("mod.description"), "description" to required("mod.description"),
        "description_json" to escape(required("mod.description")),
        "authors_json" to names("mod.authors"), "contributors_json" to names("mod.contributors"),
        "rosetta" to moduleVersion("core"), "rosetta_config" to moduleVersion("config"),
        "rosetta_resources" to moduleVersion("resources"), "java" to javaVersion,
        "mc" to (range ?: minecraft), "minecraft" to (range ?: if (loader == "neoforge") "[$minecraft]" else minecraft),
        "icon_property" to if (modern && minecraft.split('.')[1].toInt() >= 2) "iconFile" else "logoFile",
        "fl" to (optional("deps.fabric_loader_min") ?: optional("deps.fabric_loader").orEmpty()),
        "fapi" to (optional("deps.fabric_api_min") ?: optional("deps.fabric_api").orEmpty()),
        "forge" to forgeVersion, "forgeLoader" to forgeVersion.substringBefore('.'),
        "neoforge" to (optional("deps.neoforge_min") ?: optional("deps.neoforge_version").orEmpty())
    ) + listOf("authors", "contributors", "license", "homepage", "issues", "sources").associateWith { required("mod.$it") }
    tasks.named<ProcessResources>("processResources") {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        val values = props + metadata
        inputs.properties(values)
        val manifests = mapOf("fabric" to "fabric.mod.json", "forge" to "META-INF/mods.toml", "neoforge" to "META-INF/neoforge.mods.toml")
        exclude(manifests.filterKeys { it != loader }.values)
        if (!fabric) exclude("**/*.accesswidener")
        filesMatching(manifests.getValue(loader)) { expand(values) }
        if (library) {
            val pack = project.extra["rosetta.packFormatFields"]!!
            inputs.property("pack_format_fields", pack)
            filesMatching(listOf("$module.mixins.json", "pack.mcmeta")) { expand(values + ("pack_format_fields" to pack)) }
        }
    }
}
