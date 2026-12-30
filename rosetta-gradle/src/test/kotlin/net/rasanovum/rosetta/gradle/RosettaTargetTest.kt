package net.rasanovum.rosetta.gradle

import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RosettaTargetTest {
    private fun target(name: String, vararg configurations: String, library: Boolean = false): RosettaTarget {
        val root = ProjectBuilder.builder().withName("example").build()
        val project = ProjectBuilder.builder().withName(name).withParent(root).build()
        val props = project.extensions.extraProperties
        props.set("mod.id", "example")
        props.set("deps.rosetta", "1")
        props.set("deps.rosetta_config", "2")
        configurations.forEach { project.configurations.create(it) }
        return RosettaTarget(project, library)
    }

    private fun RosettaTarget.jars(scope: String) =
        project.configurations.getByName(scope).dependencies.map { "${it.name}:${it.version}" }

    @Test
    fun forgeKeepsMidnightLibOnTheClasspathWithoutBundlingItTwice() {
        val target = target("1.20.1-forge", "modImplementation", "jarJar")
        target.modules("core", "config")
        val bundled = listOf("rosetta-1.20.1-forge:1", "rosetta-config-1.20.1-forge:2")
        assertEquals(bundled, target.jars("jarJar"))
        assertEquals(bundled + "midnightlib-1.20.1-forge:2", target.jars("modImplementation"))
    }

    @Test
    fun onlyRemappedFabricNeedsPermissionsOnTheDevClasspath() {
        val legacy = target("1.21.1-fabric", "modImplementation", "modRuntimeOnly", "include")
        legacy.modules("core")
        assertEquals(legacy.jars("include"), legacy.jars("modImplementation"))
        assertEquals(listOf("fabric-permissions-api:0.3.1"), legacy.jars("modRuntimeOnly"))

        val modern = target("26.4-fabric", "implementation", "include")
        modern.modules("core")
        assertEquals(modern.jars("include"), modern.jars("implementation"))
    }

    @Test
    fun libraryPublishesApiAndRuntimeDependenciesWithoutNestingThem() {
        val library = target("26.4-neoforge", "api", "implementation", library = true)
        library.modules("core", api = true)
        library.runtimeLibrary("example:storage:3")
        assertEquals(listOf("rosetta-26.4-neoforge:1"), library.jars("api"))
        assertEquals(listOf("storage:3"), library.jars("implementation"))
        assertEquals(listOf(PublishedDependency("net.rasanovum.rosetta:rosetta-26.4-neoforge:1"),
            PublishedDependency("example:storage:3", "runtime")), library.published)
    }
}
