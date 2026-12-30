plugins { id("net.rasanovum.rosetta.release"); id("net.rasanovum.rosetta.pack-metadata"); id("net.neoforged.moddev.legacyforge") }

apply(from = rootProject.file("gradle/rosetta-common.gradle.kts"))
fun prop(name: String): String = property(name).toString()

val legacy = parent == rootProject && prop("deps.minecraft") in setOf("1.18.2", "1.19.2")
legacyForge {
    version = prop("deps.forge")
    if (legacy) {
        accessTransformers.from(file("accesstransformer.cfg"))
    }
    mods { register(prop("mod_id")) { sourceSet(sourceSets.main.get()) } }
}

when (parent) {
    rootProject -> {
        val configs = buildList {
            add("rosetta-common.mixins.json")
            add("rosetta-client.mixins.json")
            if (prop("deps.minecraft") == "1.18.2") add("rosetta-legacy.mixins.json")
        }
        rosettaRelease.forgeMixins("rosetta", *configs.toTypedArray())
        if (legacy) tasks.jar { from("accesstransformer.cfg") { into("META-INF") } }
    }
    project(":config") -> rosettaRelease.forgeMixins("rosetta-config")
    project(":attachments") -> rosettaRelease.forgeMixins("rosetta-attachments", "rosetta-attachments.forge.mixins.json")
    project(":resources") -> {
        rosettaRelease.forgeMixins("runeweaver", "runeweaver.forge.mixins.json")
        dependencies {
            compileOnly(annotationProcessor("io.github.llamalad7:mixinextras-common:${prop("deps.mixinextras")}")!!)
            jarJar(implementation("io.github.llamalad7:mixinextras-forge:${prop("deps.mixinextras")}")!!)
        }
    }
}

apply(from = rootProject.file("gradle/rosetta-module.gradle.kts"))
