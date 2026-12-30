# Stonecutter

Apply the [controller plugin](README.md) alongside Stonecutter. Only `common` is enabled by default.

```kotlin
plugins {
    id("dev.kikugie.stonecutter")
    id("net.rasanovum.rosetta.stonecutter")
}

rosettaStonecutter {
    profiles.set(setOf("common", "widgets", "rendering"))
    widgetTypes.set(setOf("Button", "Tooltip"))
}
```

| Profile | Adapts |
| --- | --- |
| `common` | Loader constants, `mc_26`, identifiers, `Mth.clamp`, GUI graphics, client commands and Brigadier arguments. Includes `legacyGui` and `legacy1182`. |
| `legacyGui` | GUI drawing contexts |
| `legacy1182` | Text factories and Forge names |
| `legacy1192Registries` | Registry, colour and vector types |
| `widgets` | Qualified widget types via [core adapters](../core/README.md#gui-adapters) |
| `rendering` | GPU types, textures and paired view/sampler reads |
| `renderingMethods` | Rendering calls and buffer access |
| `clientAnnotations` | Loader annotations. `modernClientAnnotation` overrides the NeoForge 26.x replacement. |
| `vanillaPackages` | Relocated Minecraft imports |
| `guiMethods` | Rendering overrides, superclass calls and backgrounds |

Use qualified Brigadier calls such as `IntegerArgumentType.integer(1, 32)` or named static imports. Store results in `var` or `ArgumentType<T>`.

`widgetTypes` selects [built-in adapters](../../src/main/java/net/rasanovum/rosetta/client/gui/legacy/). An empty set leaves only custom `widgetAdapters` for qualified names or package prefixes.
