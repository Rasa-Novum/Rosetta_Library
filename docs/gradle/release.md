# Release JARs and mixins

[Mod and library builds](targets.md) include `net.rasanovum.rosetta.release`. Standalone builds apply it per target.

```kotlin
rosettaRelease.forgeMixins("example") // Forge only, after setting the loader version
publishMods { file = rosettaRelease.file }
```

Keep refmaps out of shared templates. Forge generates `example.refmap.json` for `example.mixins.json`.

`rosettaRelease.file` selects `reobfJar` on Forge, `remapJar` on pre-26 Fabric and `jar` otherwise. Maven scripts can use `extra["rosetta.releaseTask"]` and `extra["rosetta.sourcesTask"]`.

`check` and publishing run `verifyReleaseJar` on packaged and nested mixins. Forge checks registration and explicit SRG mappings. Test inherited, dynamic and unmapped targets in Axon Production mode.
