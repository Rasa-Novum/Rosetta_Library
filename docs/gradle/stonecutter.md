# Stonecutter

Apply the [controller plugin](README.md) alongside Stonecutter 0.9.7. Only `common` is enabled by default.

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

| Profile | Replacements |
| --- | --- |
| `common` | Loader constants, `mc_26`, `ResourceLocation` / `Identifier`, `GuiGraphics` / `GuiGraphicsExtractor`, plus `legacyGui` and `legacy1182`. |
| `legacyGui` | Before 1.20, map GUI graphics to `PoseStack` and adapt the context accessor. |
| `legacy1182` | Adapt text factories and legacy Forge names for 1.18.2. |
| `legacy1192Registries` | Before 1.19.3, adapt registry imports and keys, material colours and `Vector4f`. |
| `widgets` | Before 1.20, map qualified widget types to [core](../core/README.md) adapters. |
| `rendering` | Map Blaze3D and RenderPearl packages. |
| `renderingMethods` | Adapt rendering calls and types for 26.2. |
| `clientAnnotations` | Select client annotations by loader. |
| `vanillaPackages` | Move `ChunkStatus` in 1.21 and `RenderType` and `Util` in 26.1. |
| `guiMethods` | Adapt GUI render and extraction overrides, superclass calls and backgrounds. Use typed adapters for input. |

`widgets` includes `Button`, `AbstractButton`, `AbstractWidget`, `Tooltip`, `EditBox`, `TextAndImageButton` and `MultiLineTextWidget` by default. An empty `widgetTypes` set disables built-ins. Custom `widgetAdapters` still map qualified names or package prefixes to your own adapters.
