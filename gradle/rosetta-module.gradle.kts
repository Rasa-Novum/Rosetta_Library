import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.tasks.bundling.AbstractArchiveTask

plugins.apply("maven-publish")

val module = if (project.parent == rootProject) "core" else project.parent!!.name
val displayName = project.property("archives_base_name").toString().replace("-", " ")
val publicationName = when (module) { "core" -> "rosetta"; "config" -> "rosettaConfig"; else -> "rosettaModule" }
val target = project.name
val modJar = tasks.named<AbstractArchiveTask>(extra["rosetta.releaseTask"].toString())
val sourcesJar = tasks.named<AbstractArchiveTask>(extra["rosetta.sourcesTask"].toString())

val dependenciesByModule = mapOf(
    "core" to emptyList(),
    "networking" to listOf("core"),
    "attachments" to listOf("core", "networking"),
    "resources" to listOf("core"),
    "resources-sync" to listOf("core", "networking", "resources"),
    "config" to listOf("core", "networking"),
)
val legacyFabric = project.name.endsWith("-fabric") && !project.name.startsWith("26.")
val requiredModules = dependenciesByModule.getValue(module)
fun optional(dependency: String) = module == "config" && dependency == "networking"
requiredModules.forEach { dependency ->
    val path = if (dependency == "core") ":${project.name}" else ":$dependency:${project.name}"
    val targetDependency = if (legacyFabric) {
        dependencies.project(mapOf("path" to path, "configuration" to "namedElements"))
    } else {
        dependencies.project(mapOf("path" to path))
    }
    if (optional(dependency)) {
        dependencies.add("compileOnly", targetDependency)
        dependencies.add("testImplementation", targetDependency)
    } else {
        dependencies.add("implementation", targetDependency)
    }
}

extensions.configure<PublishingExtension> {
    repositories {
        maven {
            name = "local"
            url = rootProject.layout.buildDirectory.dir("maven-repository").get().asFile.toURI()
        }
    }
    publications {
        create<MavenPublication>(publicationName) {
            groupId = "net.rasanovum.rosetta"
            artifactId = if (module == "core") "rosetta-$target" else "rosetta-$module-$target"
            version = project.version.toString()

            artifact(modJar) {
                classifier = null
            }
            artifact(sourcesJar) {
                classifier = "sources"
            }

            pom.withXml {
                val dependencies = asNode().appendNode("dependencies")
                fun dependency(group: String, artifact: String, version: String, optional: Boolean = false) {
                    val node = dependencies.appendNode("dependency")
                    node.appendNode("groupId", group)
                    node.appendNode("artifactId", artifact)
                    node.appendNode("version", version)
                    node.appendNode("scope", "compile")
                    if (optional) node.appendNode("optional", "true")
                }
                for (dep in requiredModules) {
                    val artifact = if (dep == "core") "rosetta" else "rosetta-$dep"
                    val versionKey = if (dep == "core") "mod_version" else "module_version"
                    dependency("net.rasanovum.rosetta", "$artifact-$target", rootProject.property(versionKey).toString(), optional(dep))
                }
                if (module == "config") dependency("net.rasanovum.rosetta", "midnightlib-$target", project.version.toString())
            }
            pom {
                name = "$displayName ($target)"
                description = project.property("mod_description").toString()
                url = "https://github.com/Rasa-Novum/Rosetta_Library"
                developers {
                    rootProject.property("mod_authors").toString().split(",").forEach { author ->
                        developer { name = author.trim() }
                    }
                }
                licenses {
                    license {
                        name = "The MIT License"
                        url = "https://opensource.org/license/mit"
                    }
                }
                scm {
                    connection = "scm:git:https://github.com/Rasa-Novum/Rosetta_Library.git"
                    developerConnection = "scm:git:ssh://github.com/Rasa-Novum/Rosetta_Library.git"
                    url = "https://github.com/Rasa-Novum/Rosetta_Library"
                }
            }
        }
    }
}

apply(from = rootProject.file("gradle/rosetta-pack-metadata.gradle.kts"))
if (module == "config") apply(from = rootProject.file("gradle/rosetta-midnight.gradle.kts"))
apply(from = rootProject.file("gradle/rosetta-release-size.gradle.kts"))
