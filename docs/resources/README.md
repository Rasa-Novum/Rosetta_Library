# Resources

[Install](../setup.md) `rosetta-resources` with core to edit files during resource loading. For static recipes, advancements and tags, use the [data plugin](../gradle/data.md).

| Entry point | Use |
| --- | --- |
| [`Runeweaver.registerEvent`](../../artifacts/resources/src/main/java/net/rasanovum/runeweaver/Runeweaver.java) | Register a predicate and callback with a priority, lifetime and error policy. Use `Lifetime.PERSISTENT` for edits that survive reloads. |
| [`RuneweaverEventBuilder<T>`](../../artifacts/resources/src/main/java/net/rasanovum/runeweaver/RuneweaverEventBuilder.java) | Match an ID without its extension using `setResourceId` or the full filename using `setResourceFilePredicate`. |
| `RuneweaverCodecs` | Decode JSON, PNG or NBT. |
| `Runeweaver.registerReference` | Capture a resource for a later operation. |

In an [`EventContext`](../../artifacts/resources/src/main/java/net/rasanovum/runeweaver/EventContext.java) callback, use `getIndex()` to identify the resource. Edit `getFile()` in place or replace it with `setFile(value)`. Use `createResource` to add a file or `markForDeletion(true)` to remove the current file.
