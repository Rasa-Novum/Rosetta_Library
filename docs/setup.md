# Setup

Choose [artifacts](README.md) for your [Minecraft version and loader](../README.md). Append `-<minecraft>-<loader>` to each artifact name. Use `26.1` for 26.1 through 26.1.2.

```kotlin
repositories {
    maven("https://raw.githubusercontent.com/Rasa-Novum/Rosetta_Library/maven/")
}

dependencies {
    implementation("net.rasanovum.rosetta:rosetta-26.3-fabric:0.2.4.2")
    implementation("net.rasanovum.rosetta:rosetta-networking-26.3-fabric:0.2.4.2")
}
```

Use `modImplementation` on remapped Fabric targets. Install or bundle the runtime jars and their dependencies. For local builds, run [`publishMavenArtifacts`](building.md) and use Rosetta's `build/maven-repository` as the Maven repository.

| Artifact | Loader mod ID |
| --- | --- |
| Core | `rosetta_library` |
| Networking | `rosetta_networking` |
| Attachments | `rosetta_attachments` |
| Config | `rosetta_config` |
| Resources | `rosetta_resources` |
| Resources Sync | `rosetta_resources_sync` |

[Gradle plugins](gradle/README.md) have separate setup instructions.
