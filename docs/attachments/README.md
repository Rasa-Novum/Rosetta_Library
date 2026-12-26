# Attachments

[Install](../setup.md) `rosetta-attachments` with core and [networking](../networking/README.md). Register keys during common initialization.

```java
static final LevelAttachmentKey<Integer> VISITS = RosettaAttachments.level("example_mod")
        .persistent("visits", () -> 0, Codec.INT)
        .synced();
```

## Storage

Choose `RosettaAttachments.level`, `player`, `entity`, `chunk` or `blockEntity`. Chunk keys accept proto-chunks and generated chunks. Player data survives respawn by default. Use `persistent(path, false, factory, codec)` to opt out.

| Operation | Effect |
| --- | --- |
| `find(owner)` | Read without creating a value. |
| `getOrCreate(owner)` | Install the default if absent. |
| `set(owner, value)` / `remove(owner)` | Replace or remove the value and notify clients if synced. |
| `markDirty(owner)` | Persist and sync an in-place change. |
| `RosettaAttachments.nbtCodec(factory, save, load)` | Adapt existing compound save and load methods to a codec. |

## Client sync

`synced()` uses the persistence codec. `synced(writer, reader)` supplies a separate wire format. Both limit each encoded value to 256 KiB. Read the client copy with `findClient(owner)`, which can be empty before the first update.

Level updates go to players in that dimension. Player updates go to the owner. Chunk, block entity and entity updates go to chunk watchers. Clients discard entity updates outside tracking range. Use `sync(owner)` to resend or `syncTo(owner, player)` for one recipient.

Rosetta clears cached values on disconnect or level replacement. A same-level respawn refreshes player data without clearing level data. Chunk unload and entity untracking evict their cached values.

## Custom level snapshots

Use `LevelAttachmentKey.customSynced(clearClient, syncToPlayer)` for paged snapshots or deltas. Rosetta requests the initial snapshot and clears the client copy. Your packets carry the data.

Apply snapshots with `applyClientSnapshot(dimension, mutator)`. `applyClientDelta(dimension, mutator)` returns false until a snapshot establishes that dimension. Read `client()` and use `clientRevision()` to detect updates or resets.
