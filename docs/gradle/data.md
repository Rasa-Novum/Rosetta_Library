# Datapack JSON

Apply `net.rasanovum.rosetta.data` per target. Author Minecraft 1.21.1 JSON. `processResources` runs `generateRosettaData` and includes `build/generated/rosetta-data`. Duplicate paths, invalid JSON and unsupported fields fail the build.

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

Select a version or a version-loader pair in `$rosetta`.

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
- `overrides` merges version changes before loader changes. Null deletes fields. Arrays replace existing arrays.
- `native` replaces the entire body, bypassing schema conversion and validation. Loader-specific bodies take precedence. Path mapping still applies.

## Pack metadata

`pack.json` generates `pack.mcmeta`. Supply `description` and an optional `kind` of `combined` (default), `data` or `resources`. [PackMetadata.kt](../../rosetta-gradle/src/main/kotlin/net/rasanovum/rosetta/gradle/PackMetadata.kt) defines formats by version.

[Library builds](targets.md#libraries) expand `${pack_format_fields}` inside the `pack` object of a resource-only `pack.mcmeta`. For standalone builds, apply `net.rasanovum.rosetta.pack-metadata` to `<minecraft>-<loader>` and expand `project.extra["rosetta.packFormatFields"]` there.
