plugins {
    `kotlin-dsl`
    `java-gradle-plugin`
    `maven-publish`
}
group = "net.rasanovum.rosetta"
version = "0.1.0"
repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/") { content { includeGroup("net.fabricmc") } }
    gradlePluginPortal()
    maven("https://maven.neoforged.net/releases")
    maven("https://maven.kikugie.dev/releases")
}
dependencies {
    compileOnly("net.fabricmc:fabric-loom:1.15.5") { isTransitive = false }
    compileOnly("me.modmuss50:mod-publish-plugin:0.8.4") { isTransitive = false }
    compileOnly("dev.kikugie:stonecutter:0.9.7")
    compileOnly("net.neoforged:moddev-gradle:2.0.147") { isTransitive = false }
    implementation("org.ow2.asm:asm-tree:9.9.1")
    implementation("com.google.code.gson:gson:2.10.1")
    testImplementation(platform("org.junit:junit-bom:5.10.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
tasks.test { useJUnitPlatform() }
java { toolchain.languageVersion.set(JavaLanguageVersion.of(21)) }
gradlePlugin {
    plugins {
        create("mod") {
            id = "net.rasanovum.rosetta.mod"
            implementationClass = "net.rasanovum.rosetta.gradle.RosettaModPlugin"
        }
        create("library") {
            id = "net.rasanovum.rosetta.library"
            implementationClass = "net.rasanovum.rosetta.gradle.RosettaLibraryPlugin"
        }
        create("release") {
            id = "net.rasanovum.rosetta.release"
            implementationClass = "net.rasanovum.rosetta.gradle.RosettaReleasePlugin"
        }
        create("stonecutter") {
            id = "net.rasanovum.rosetta.stonecutter"
            implementationClass = "net.rasanovum.rosetta.gradle.RosettaStonecutterPlugin"
        }
        create("localDependencies") {
            id = "net.rasanovum.rosetta.local-dependencies"
            implementationClass = "net.rasanovum.rosetta.gradle.RosettaLocalDependenciesPlugin"
        }
        create("packMetadata") {
            id = "net.rasanovum.rosetta.pack-metadata"
            implementationClass = "net.rasanovum.rosetta.gradle.RosettaPackMetadataPlugin"
        }
        create("data") {
            id = "net.rasanovum.rosetta.data"
            implementationClass = "net.rasanovum.rosetta.gradle.RosettaDataPlugin"
        }
        create("shaders") {
            id = "net.rasanovum.rosetta.shaders"
            implementationClass = "net.rasanovum.rosetta.gradle.RosettaShadersPlugin"
        }
    }
}
publishing { repositories { maven { name = "local"; url = uri(layout.buildDirectory.dir("maven-repository")) } } }
