# Shaders

Call `rosetta.shaders("shaders.json")` in a [mod or library build](targets.md). For standalone use, set `deps.minecraft` or `rosetta.shaders.minecraft` before applying the plugin.

```kotlin
extra["rosetta.shaders.manifest"] = "shaders.json"
apply(plugin = "net.rasanovum.rosetta.shaders")
```

The manifest and `sourceDirectory` resolve from the repository root.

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

`generateRosettaShaders` expands quoted imports under `build/generated/rosetta-shaders`. Use `legacyOnly` for entries targeting versions before 26.1.

On 26.3+, Rosetta converts namespaced imports to `#include` and enables separate shader objects.

- Declare unique locations per direction for all inputs and outputs.
- Set `vertexShader` on a fragment entry to check locations and types against the listed vertex shader.
- Set `vanillaTransforms` to rewrite the `DynamicTransforms` block.
