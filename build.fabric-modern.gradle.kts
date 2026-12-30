plugins { id("net.rasanovum.rosetta.release"); id("net.rasanovum.rosetta.pack-metadata"); id("net.fabricmc.fabric-loom") }

apply(from = rootProject.file("gradle/rosetta-common.gradle.kts"))
fun prop(name: String): String = property(name).toString()

dependencies {
    minecraft("com.mojang:minecraft:${prop("deps.minecraft")}")
    implementation("net.fabricmc:fabric-loader:${prop("deps.loader")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${prop("deps.fabric-api")}")
}

apply(from = rootProject.file("gradle/rosetta-module.gradle.kts"))
