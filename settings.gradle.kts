pluginManagement {
    includeBuild("rosetta-gradle")
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.kikugie.dev/releases")
        maven("https://maven.fabricmc.net/")
        maven("https://maven.minecraftforge.net/")
        maven("https://maven.neoforged.net/releases/")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    id("dev.kikugie.stonecutter") version "0.9.7"
}

rootProject.name = "Rosetta"

include("config", "networking", "attachments", "resources", "resources-sync")
for (module in listOf("config", "networking", "attachments", "resources", "resources-sync")) {
    project(":$module").projectDir = file("artifacts/$module")
}

stonecutter {
    for (module in listOf(rootProject, project(":config"), project(":networking"),
        project(":attachments"), project(":resources"), project(":resources-sync"))) {
        create(module.path.removePrefix(":")) {
            val prefix = if (module == rootProject) "" else "../../"
            fun target(mc: String, loader: String, script: String = loader) {
                version("$mc-$loader", mc).buildscript("${prefix}build.$script.gradle.kts")
            }
            for (mc in listOf("26.4", "26.3", "26.2", "26.1")) {
                target(mc, "fabric", "fabric-modern")
                target(mc, "neoforge")
            }
            target("1.21.1", "fabric", "fabric-legacy")
            target("1.21.1", "neoforge")
            target("1.18.2", "forge")
            target("1.19.2", "forge")
            target("1.20.1", "fabric", "fabric-legacy")
            target("1.20.1", "forge")
            vcsVersion = if (module.name in setOf("resources", "resources-sync")) "26.1-fabric" else "1.21.1-fabric"
        }
    }
}
