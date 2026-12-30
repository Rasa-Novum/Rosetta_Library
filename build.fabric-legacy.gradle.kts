plugins { id("net.rasanovum.rosetta.release"); id("net.rasanovum.rosetta.pack-metadata"); id("fabric-loom") }

apply(from = rootProject.file("gradle/rosetta-common.gradle.kts"))
fun prop(name: String): String = property(name).toString()

dependencies {
    minecraft("com.mojang:minecraft:${prop("deps.minecraft")}")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${prop("deps.loader")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${prop("deps.fabric-api")}")
}

apply(from = rootProject.file("gradle/rosetta-module.gradle.kts"))
