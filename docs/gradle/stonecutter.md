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

| Profile | Purpose |
| --- | --- |
| `common` | Loader constants, `mc_26`, identifiers, `Mth.clamp`, GUI graphics, client command signatures and primitive Brigadier arguments. Includes `legacyGui` and `legacy1182`. |
| `legacyGui` | Adapt legacy GUI drawing contexts. |
| `legacy1182` | Adapt text factories and Forge names. |
| `legacy1192Registries` | Adapt registry, colour and vector types. |
| `widgets` | Map qualified widget types to [core adapters](../core/README.md#gui-adapters). |
| `rendering` | Adapt GPU types, textures and paired view/sampler reads. |
| `renderingMethods` | Adapt rendering calls and buffer access. |
| `clientAnnotations` | Select client annotations by loader. |
| `vanillaPackages` | Update imports for relocated Minecraft classes. |
| `guiMethods` | Adapt rendering overrides, superclass calls and backgrounds. |

For Brigadier arguments, use qualified calls such as `IntegerArgumentType.integer(1, 32)` or named static imports. Use `var` or `ArgumentType<T>` for the result.

Use `widgetTypes` to select [built-in adapters](../../src/main/java/net/rasanovum/rosetta/client/gui/legacy/). An empty set disables them. Custom `widgetAdapters` still map qualified names or package prefixes.
