# Setup

For Stonecutter, start with [mod and library builds](gradle/targets.md). For local artifacts, run [`publishMavenArtifacts`](building.md) and set `rosetta.maven=local`.

## Manual Maven setup

Choose [modules](README.md) and a [target](../versions/). Set `deps.rosetta` to the [release version](../gradle.properties).

```kotlin
val target = "1.21.1-neoforge"
val rosetta = property("deps.rosetta")

repositories {
    maven("https://raw.githubusercontent.com/Rasa-Novum/Rosetta_Library/maven/")
}

dependencies {
    implementation("net.rasanovum.rosetta:rosetta-$target:$rosetta")
    implementation("net.rasanovum.rosetta:rosetta-networking-$target:$rosetta")
}
```

Use `modImplementation` on Forge and remapped Fabric. Install or bundle all runtime dependencies.
