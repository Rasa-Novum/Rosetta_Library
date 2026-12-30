# Gradle plugins

Include the [plugin build](../../rosetta-gradle/build.gradle.kts) in `settings.gradle.kts`.

```kotlin
pluginManagement {
    includeBuild("path/to/Rosetta_Library/rosetta-gradle")
}
```

| Plugin ID | Guide |
| --- | --- |
| `net.rasanovum.rosetta.mod` and `net.rasanovum.rosetta.library` | [Mod and library builds](targets.md) |
| `net.rasanovum.rosetta.release` | [Release JARs and mixins](release.md) |
| `net.rasanovum.rosetta.stonecutter` | [Shared source replacements](stonecutter.md) |
| `net.rasanovum.rosetta.shaders` | [Shader processing](shaders.md) |
| `net.rasanovum.rosetta.local-dependencies` | [Local development jars](local-dependencies.md) |
| `net.rasanovum.rosetta.data` | [Datapack JSON](data.md) |
| `net.rasanovum.rosetta.pack-metadata` | [Resource pack formats](data.md#pack-metadata) |

For `apply(plugin = "...")`, declare the plugin with `apply false` at the root.
