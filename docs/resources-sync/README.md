# Resources Sync

[Install](../setup.md) `rosetta-resources-sync` with core, networking and resources. Register [`AssetChannel`](../../artifacts/resources-sync/src/main/java/net/rasanovum/runeweaver/rosetta/AssetChannel.java) on both sides during initialization.

```java
AssetChannel.register(id, "icons", ".png", 256 * 1024, 4 * 1024 * 1024L, 128,
        (channel, assets) -> replaceIcons(assets));
```

The server builds a snapshot on startup and datapack reload. It broadcasts updates and sends the current snapshot to joining players. The client callback receives the channel ID and a complete map of resource IDs to bytes. Replace the previous map, including when the new one is empty.

| Limit | Maximum | On overflow |
| --- | --- | --- |
| Bytes per file | 16 MiB | Skip the file. Unreadable files are also skipped. |
| Total file bytes | 32 MiB | Stop collecting files. |
| File count | 4096 | Stop collecting files. |

Files are processed in resource ID order. The encoded snapshot also stops at 40 MiB including framing.
