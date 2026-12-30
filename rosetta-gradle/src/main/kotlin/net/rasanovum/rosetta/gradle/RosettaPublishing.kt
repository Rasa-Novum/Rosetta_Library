package net.rasanovum.rosetta.gradle

import dev.kikugie.stonecutter.controller.StonecutterControllerExtension
import me.modmuss50.mpp.ModPublishExtension
import me.modmuss50.mpp.ReleaseType
import org.gradle.api.Project
import org.gradle.api.attributes.Usage
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.tasks.bundling.AbstractArchiveTask
import org.gradle.kotlin.dsl.*

internal data class PublishedDependency(val coordinate: String, val scope: String = "compile")

internal fun RosettaTarget.configureLibrary() = with(project) {
    val artifactName = libraryArtifact(module)
    if (!fabric) {
        // JarJar derives coordinates from the selected variant.
        configurations.consumable("bundledJar") {
            extendsFrom(configurations.getByName(if (forge) "reobfRuntimeElements" else "runtimeElements"))
            attributes.attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
            outgoing.capability("$group:$artifactName:$version")
        }
    }
    val source = optional("publish.sources") ?: required("mod.sources")
    val publication = extensions.getByType<PublishingExtension>().run {
        repositories.maven {
            name = "local"
            url = rootProject.layout.buildDirectory.dir("maven-repository").get().asFile.toURI()
        }
        publications.create<MavenPublication>("library") {
            artifactId = artifactName
            pom {
                name.set("${required("mod.name")} (${project.name})")
                description.set(required("mod.description"))
                url.set(source)
                developers {
                    required("mod.authors").split(',').forEach { author -> developer { name.set(author.trim()) } }
                }
                licenses {
                    license {
                        name.set(required("mod.license"))
                        url.set("$source/blob/main/LICENSE.md")
                    }
                }
                scm {
                    connection.set("scm:git:$source.git")
                    developerConnection.set("scm:git:ssh://${source.removePrefix("https://")}.git")
                    url.set(source)
                }
                withXml {
                    val dependencies = asNode().appendNode("dependencies")
                    for ((coordinate, scope) in published) {
                        val (group, artifact, version) = coordinate.split(':')
                        val node = dependencies.appendNode("dependency")
                        node.appendNode("groupId", group)
                        node.appendNode("artifactId", artifact)
                        node.appendNode("version", version)
                        node.appendNode("scope", scope)
                    }
                }
            }
        }
    }
    afterEvaluate {
        publication.artifact(tasks.named<AbstractArchiveTask>(extra["rosetta.releaseTask"].toString())) { classifier = null }
        publication.artifact(tasks.named<AbstractArchiveTask>(extra["rosetta.sourcesTask"].toString())) { classifier = "sources" }
    }
}

internal fun RosettaTarget.configurePublishing(beta: Boolean, modrinth: List<String>, curseforge: List<String>?) = with(project) {
    pluginManager.apply("me.modmuss50.mod-publish-plugin")
    val versions = (optional("publish.minecraft_versions") ?: minecraft).split(',').map(String::trim)
    val common = if (fabric) listOf("fabric-api") else emptyList()
    val release = extensions.getByType<RosettaRelease>()
    extensions.configure<ModPublishExtension> {
        file.set(release.file)
        changelog.set(providers.fileContents(rootProject.layout.projectDirectory.file("CHANGELOG.md")).asText.orElse("No changelog provided"))
        type.set(if (beta) ReleaseType.BETA else ReleaseType.STABLE)
        modLoaders.add(loader)
        modrinth {
            accessToken.set(providers.environmentVariable("MODRINTH_TOKEN"))
            projectId.set(required("publish.modrinth"))
            minecraftVersions.addAll(versions)
            for (dep in common + modrinth) requires { slug.set(dep) }
        }
        if (curseforge != null) curseforge {
            accessToken.set(providers.environmentVariable("CURSEFORGE_TOKEN"))
            projectId.set(required("publish.curseforge"))
            minecraftVersions.addAll(versions)
            clientRequired.set(true)
            serverRequired.set(true)
            for (dep in common + curseforge) requires { slug.set(dep) }
        }
    }
}

fun Project.rosettaPublishing(vararg libraries: String) {
    val controller = extensions.getByType<StonecutterControllerExtension>()
    controller.tasks.order("publishModrinth")
    if (findProperty("publish.curseforge")?.toString()?.toIntOrNull()?.let { it > 0 } == true) {
        controller.tasks.order("publishCurseforge")
    }
    fun publish(suffix: String, paths: List<String>) = tasks.register("publish$suffix") {
        group = "publishing"
        dependsOn(paths)
    }
    for ((version, targets) in controller.versions.groupBy { it.version }) {
        publish(version, targets.map { ":${it.project}:publishMods" })
        for (target in targets) {
            val loader = target.project.substringAfterLast('-').replaceFirstChar(Char::titlecase)
            publish("$version$loader", listOf(":${target.project}:publishMods"))
        }
    }
    if (libraries.isNotEmpty()) {
        val all = libraries.map { module ->
            val label = module.split('-').joinToString("") { it.replaceFirstChar(Char::uppercase) }
            publish("${label}MavenArtifacts", controller.versions.map { ":$module:${it.project}:publishLibraryPublicationToLocalRepository" }).name
        }
        publish("MavenArtifacts", all)
    }
}
