# Shaders

After [plugin setup](README.md), apply the plugin once `deps.minecraft` is available. Set `rosetta.shaders.minecraft` first to override the version.

```kotlin
extra["rosetta.shaders.manifest"] = "shaders.json"
apply(plugin = "net.rasanovum.rosetta.shaders")
```

Resolve the manifest and `sourceDirectory` from the repository root. Shader paths start at `sourceDirectory`.

```json
{
  "sourceDirectory": "src/main/resources",
  "shaders": {
    "assets/example/shaders/core/icon.fsh": {
      "inputs": { "texCoord0": 0, "vertexColor": 1 },
      "outputs": { "fragColor": 0 },
      "vanillaTransforms": true
    }
  }
}
```

`generateRosettaShaders` writes replacements under `build/generated/rosetta-shaders`. Checked-in shaders stay unchanged.

- On 26.3+, declare locations for each input and output. The plugin expands relative imports, converts namespaced imports, adds the separate shader objects extension and optionally rewrites `DynamicTransforms`.
- Set `vertexShader` on a fragment entry to check its input locations and types against a listed vertex shader. Missing or duplicate locations and mismatched stages fail the build.
- `legacyOnly` entries apply before 26.1. Forge can qualify quoted imports with `rosetta.shaders.legacyNamespace`. Minecraft 1.18.2 expands relative imports directly.
