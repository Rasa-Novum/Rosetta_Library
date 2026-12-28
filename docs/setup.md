# Setup

Choose [artifacts and mod IDs](README.md) and a [target](../versions/). Use the target directory name as the Maven suffix. Its `gradle.properties` lists supported versions under `deps.minecraft_range` or `deps.minecraft`.

In your `gradle.properties`, set `minecraft_version` and `loader` from that suffix. Pin `rosetta_version` to one release for all modules.

```kotlin
val target = "${property("minecraft_version")}-${property("loader")}"
val rosetta_version = property("rosetta_version")

repositories {
    maven("https://raw.githubusercontent.com/Rasa-Novum/Rosetta_Library/maven/")
}

dependencies {
    implementation("net.rasanovum.rosetta:rosetta-${target}:${rosetta_version}")
    implementation("net.rasanovum.rosetta:rosetta-networking-${target}:${rosetta_version}")
}
```

Use `modImplementation` on remapped Fabric targets. Install or bundle the runtime jars and their dependencies.

For local builds, run [`publishMavenArtifacts`](building.md) and point Maven at Rosetta's `build/maven-repository`.

[Gradle plugins](gradle/README.md) have separate setup instructions.
