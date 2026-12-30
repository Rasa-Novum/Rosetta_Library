package net.rasanovum.rosetta.gradle

import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import net.neoforged.moddevgradle.legacyforge.dsl.MixinExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.bundling.AbstractArchiveTask
import org.gradle.api.tasks.bundling.Jar
import org.gradle.kotlin.dsl.*
import org.gradle.language.jvm.tasks.ProcessResources

class RosettaReleasePlugin : Plugin<Project> {
    override fun apply(project: Project) = with(project) {
        val loader = name.substringAfterLast('-')
        val forge = loader == "forge"
        val remapped = loader == "fabric" && !name.startsWith("26.")
        val archive = when {
            forge -> "reobfJar"
            remapped -> "remapJar"
            else -> "jar"
        }
        extra["rosetta.releaseTask"] = archive
        extra["rosetta.sourcesTask"] = if (remapped) "remapSourcesJar" else "sourcesJar"
        val release = RosettaRelease(project, archive)
        extensions.add("rosettaRelease", release)
        val verify = tasks.register<VerifyReleaseJar>("verifyReleaseJar") {
            group = "verification"
            artifact.set(release.file)
            if (forge) {
                dependsOn("createMinecraftArtifacts")
                mappings.set(layout.buildDirectory.file("moddev/artifacts/namedToIntermediate.tsrg"))
            }
        }
        tasks.configureEach {
            if (name == "check" || name.startsWith("publish")) dependsOn(verify)
        }
    }
}

class RosettaRelease(private val project: Project, private val archive: String) {
    val file get() = project.tasks.named<AbstractArchiveTask>(archive).flatMap { it.archiveFile }

    fun forgeMixins(id: String, vararg configs: String) = with(project) {
        val names = configs.toList().ifEmpty { listOf("$id.mixins.json") }
        val refmap = "$id.refmap.json"
        val mixin = extensions.getByType<MixinExtension>()
        mixin.add(extensions.getByType<SourceSetContainer>().getByName("main"), refmap)
        names.forEach(mixin::config)
        dependencies.add("annotationProcessor", "org.spongepowered:mixin:0.8.7:processor")
        tasks.named<Jar>("jar") { manifest.attributes["MixinConfigs"] = names.joinToString(",") }
        tasks.named<ProcessResources>("processResources") {
            inputs.property("forgeMixinConfigs", names)
            inputs.property("forgeRefmap", refmap)
            val output = destinationDir
            doLast {
                val gson = GsonBuilder().setPrettyPrinting().create()
                for (name in names) {
                    val file = output.resolve(name)
                    val config = JsonParser.parseString(file.readText()).asJsonObject
                    config.addProperty("refmap", refmap)
                    file.writeText(gson.toJson(config))
                }
            }
        }
        Unit
    }
}
