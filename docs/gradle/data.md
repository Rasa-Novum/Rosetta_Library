# Datapack JSON

Author recipes, advancements and tags in Minecraft 1.21.1 JSON. Apply the [data plugin](README.md) to each target.

```kotlin
plugins { id("net.rasanovum.rosetta.data") }
```

`processResources` runs `generateRosettaData` and includes `build/generated/rosetta-data`. Duplicate output paths, invalid JSON and unsupported fields fail the build.

| `rosettaData` option | Gradle property | Default |
| --- | --- | --- |
| `sourceDirectory` | `rosetta.data.source` | `src/main/rosetta-data` under the repository root |
| `minecraftVersion` | `rosetta.data.minecraft` | `deps.minecraft` |
| `loader` | `rosetta.data.loader` | Project name suffix |

## Source layout

Use singular directory names. Rosetta maps them to older paths through 1.20.1.

| Example path | Supported content |
| --- | --- |
| `data/example/recipe/button.json` | Shaped and shapeless crafting, smelting, blasting, smoking, campfire cooking and stonecutting. |
| `data/example/advancement/root.json` | `minecraft:inventory_changed`, `minecraft:tick` and `minecraft:impossible`. Inventory predicates accept item IDs, lists or a tag, plus count and slot bounds. |
| `data/example/tags/block/path.json` | Registry tags with required or optional entries. Registry existence is unchecked. |
| `pack.json` | Optional [pack metadata](#pack-metadata). |

Ingredients take `{"item":"minecraft:stone"}`, `{"tag":"minecraft:planks"}` or a nonempty list of alternatives. On 26.x, a tag must stand alone. Through 1.20.1, cooking produces one item and crafting produces at most 64.

## Target overrides

Add `$rosetta` to a recipe, advancement or tag. A selector names a supported version or an exact version and loader.

```json
{
  "type": "minecraft:crafting_shapeless",
  "ingredients": [{ "item": "minecraft:stone" }],
  "result": { "id": "minecraft:stone_button" },
  "$rosetta": {
    "overrides": {
      "1.20.1": { "group": "legacy_buttons" },
      "1.20.1-fabric": { "group": null }
    },
    "native": { "26.3": { "type": "example:custom_recipe", "custom_field": true } },
    "exclude": ["26.2-neoforge"]
  }
}
```

- `exclude` skips matching targets.
- `overrides` merges version changes first, then loader changes. Null deletes a field. Arrays replace arrays.
- `native` supplies a complete target body for custom serializers, components, NBT or unsupported triggers. Loader-specific bodies take precedence. Rosetta maps paths but skips schema conversion and validation.

## Pack metadata

Use `{"description":"Example resources","kind":"combined"}` in `pack.json`. Choose `combined` (default), `data` or `resources`. The generated `pack.mcmeta` uses separate Forge fields on 1.18.2 and 1.19.2, `supported_formats` for combined packs on 1.21.1, and `min_format` and `max_format` on 26.x.

| Minecraft | Data | Resources |
| --- | --- | --- |
| 1.18.2 | 9 | 8 |
| 1.19.2 | 10 | 9 |
| 1.20.1 | 15 | 15 |
| 1.21.1 | 48 | 34 |
| 26.1 | 101.1 | 84.0 |
| 26.2 | 107.1 | 88.0 |
| 26.3 | 121.0 | 97.1 |

For resource-only jars, apply `net.rasanovum.rosetta.pack-metadata` to a `<minecraft>-<loader>` project. Expand `project.extra["rosetta.packFormatFields"]` into the `pack` object of your `pack.mcmeta` template.
