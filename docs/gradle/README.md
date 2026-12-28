# Gradle plugins

Include the [plugin build](../../rosetta-gradle/build.gradle.kts) in `settings.gradle.kts`.

```kotlin
pluginManagement {
    includeBuild("path/to/Rosetta_Library/rosetta-gradle")
}
```

| Plugin ID | Guide |
| --- | --- |
| `net.rasanovum.rosetta.stonecutter` | [Shared source replacements](stonecutter.md) |
| `net.rasanovum.rosetta.shaders` | [Shader processing](shaders.md) |
| `net.rasanovum.rosetta.local-dependencies` | [Local development jars](local-dependencies.md) |
| `net.rasanovum.rosetta.data` | [Datapack JSON](data.md) |
| `net.rasanovum.rosetta.pack-metadata` | [Resource pack formats](data.md#pack-metadata) |

For applied scripts, declare the plugin in the root `plugins` block with `apply false`, then call `apply(plugin = "...")` in the target script.
