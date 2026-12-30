# Mod and library builds

[Include Rosetta](README.md). In the Stonecutter controller, declare loader plugins and Mod Publish with `apply false`. Set `deps.rosetta` in `gradle.properties` and loader versions in `versions/<target>/gradle.properties`.

## Mods

Use one script across loaders.

```kotlin
plugins { id("net.rasanovum.rosetta.mod") }

rosetta {
    runs()
    modules("core", "networking")
    forgeMixins()
    publishing(modrinth = listOf("bookshelf-lib"))
}
```

- `modules` bundles the listed JARs. Use `deps.rosetta_config` to pin Config separately.
- `forgeMixins()` registers `<mod.id>.mixins.json` on Forge. For multiple configs, pass filenames together.
- `publishing()` enables Modrinth. Pass required slugs per platform. Use `curseforge = emptyList()` to enable CurseForge without extra requirements. Fabric API is automatic.

## Libraries

With `net.rasanovum.rosetta.library`, `modules` declares Maven dependencies. Use `api = true` for public types, `runtimeLibrary` for runtime dependencies and `libraryDependency` for sibling libraries. The mod bundles sibling projects with `bundleProjects("example")`.

## Publishing

Import `net.rasanovum.rosetta.gradle.rosettaPublishing` in the controller. Call `rosettaPublishing()` for version and loader tasks or `rosettaPublishing("example")` to include a library. Both plugins run [release checks](release.md).
