plugins { id("net.rasanovum.rosetta.pack-metadata"); id("fabric-loom") }

apply(from = rootProject.file("gradle/rosetta-common.gradle.kts"))
fun prop(name: String): String = property(name).toString()

dependencies {
    minecraft("com.mojang:minecraft:${prop("deps.minecraft")}")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${prop("deps.loader")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${prop("deps.fabric-api")}")
    if (project.name == "1.20.1-fabric") {
        testImplementation("net.fabricmc:fabric-loader-junit:${prop("deps.loader")}")
        val permissionsVersion = rootProject.project(":${project.name}").property("deps.fabric-permissions-api")
        testRuntimeOnly("me.lucko:fabric-permissions-api:$permissionsVersion")
    }
}

if (project.name == "1.20.1-fabric") {
    tasks.test { systemProperty("fabric.debug.disableModIds", "rosetta_networking") }
}

apply(from = rootProject.file("gradle/rosetta-publishing.gradle.kts"))
apply(from = rootProject.file("gradle/rosetta-pack-metadata.gradle.kts"))

apply(from = rootProject.file("gradle/rosetta-midnight.gradle.kts"))
dependencies {
    implementation(project(path = ":${project.name}", configuration = "namedElements"))
}

apply(from = rootProject.file("gradle/rosetta-release-size.gradle.kts"))

apply(from = rootProject.file("gradle/rosetta-module-dependencies.gradle.kts"))
