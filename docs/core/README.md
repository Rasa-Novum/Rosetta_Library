# Core

[Install](../setup.md) `rosetta` for shared registration, lifecycle and compatibility APIs under [`net.rasanovum.rosetta`](../../src/main/java/net/rasanovum/rosetta).

## Registries

Declare content before attaching a `ModRegistrar`. Paths are relative to the mod namespace and must be unique within a registry.

```java
static final ModRegistrar CONTENT = new ModRegistrar("example_mod");
static final RegistryHandle<Item> TOKEN =
        CONTENT.item("token", Item::new, new Item.Properties());
```

Call `CONTENT.register(context)` once in the loader entrypoint. Use `RegistrationContext.create()` on Fabric or `RegistrationContext.create(modEventBus)` on Forge and NeoForge. `TOKEN.get()` throws until registration completes.

| Entry point | Use |
| --- | --- |
| `block`, `blockWithItem`, `blockEntity`, `item` | Declare content and keep the returned handles. |
| `register(registry, path, factory)` | Register another vanilla registry value. |
| `customStat(path, formatter)` | Award with `player.awardStat(handle.get())`. Translate `stat.<namespace>.<path>`. |
| `creativeTab(tab)` | Use `add` for fixed entries, `addStack` or `addStacks` for variants rebuilt on demand. `addAfter` appends when the loader lacks ordered insertion. |
| `ClientCompat.refreshCreativeTabs(minecraft)` | Refresh tabs and search indexes on the client thread. Returns false before 1.19.3, when tabs populate on demand. |

Create `GameRuleCompat(namespace)` and declare rules with `registerBool` or `registerInt`. On NeoForge 26.1+, call `register(modEventBus)`. Read values with `GameRuleCompat.get(server, key)` or `get(level, key)`.

## Commands

Override `registerCommands` in `ServerHooks.Callbacks` for server commands or `RosettaClientEntrypoint` for local commands. Server dispatchers use `CommandSourceStack`. Client dispatchers accept `S extends SharedSuggestionProvider`.

## Permissions

Register nodes before server startup. Use `node.test(player)` for gameplay and `.requires(node::test)` for commands. Fabric 26.2+ checks its built-in permission API before the bundled Fabric Permissions API. Unset nodes fall back to the specified vanilla permission level (0 to 4).

```java
static final PermissionNode EDIT = Permissions.register("example_mod.edit", 2).synced();
```

With [networking](../networking/README.md), `synced()` refreshes the local player's result on join, dimension change, datapack reload and command tree updates. For other changes call `Permissions.sync(player)` or `Permissions.syncAll(server)`. Check permission again on the server before applying edits.

## NBT and item data

| Entry point | Contract |
| --- | --- |
| `NbtStreams.writeCompound(buffer, tag)` | Write uncompressed disk NBT with an empty root name, independent of packet format. |
| `NbtStreams.readCompound(buffer, maxBytes, allowLegacy)` | Limit input bytes and NBT allocation accounting. Pass `true` only for separately framed records that may lack a root name. The caller owns the buffer. |
| `NbtStreams.readCompound(input, maxBytes)` | Read named NBT from `DataInput` with allocation accounting. |
| `NbtStreams.parse` / `parseCompressed` | Stream to a visitor. Bound input separately before 1.20.2 because those parsers ignore `maxBytes`. |
| `ItemCompat.copyCustomData` / `setCustomData` / `clearCustomData` | Read a detached copy or replace the data. Null or empty input clears it. Before 1.20.5 this affects the whole stack tag. From 1.20.5 onward it affects only `CUSTOM_DATA`. |

## Entities and worlds

- `EntityCompat.tryTeleportTo(entity, level, x, y, z, yRot, xRot)` returns success. Before 1.19.3 a non-player changing dimensions gets a replacement entity. The original `teleportTo` keeps its void return type for binary compatibility.
- `WorldCompat.getFullChunk(level, x, z)` returns a loaded chunk or null without requesting a load.
- `BiomeCompat` adapts biome sampling and generator settings. Close files returned by `RegionFileCompat.open`.

## Client lifecycle and rendering

`ClientHooks.Callbacks.onDisconnect` runs on the client thread. `onClientStopping` runs on the render thread before graphics teardown. Release GPU resources synchronously and allow cleanup to run twice.

| Entry point | Contract |
| --- | --- |
| `GuiCompat.blitOverlay(guiGraphics, texture, x, y, width, height, color)` | Scale the texture to a GUI rectangle with an ARGB colour. Legacy rendering preserves low alpha and restores blend and depth state. |
| `GuiCompat.fullscreenOverlay(guiGraphics, texture, color)` | Cover the GUI-scaled viewport. Zero alpha skips the draw. |
| `ClientCompat.releaseTexture(manager, id)` | Release a registered texture on the render thread. On Forge 1.18.2 and 1.19.2 this also closes the dynamic texture's image. |
| `GeometryBuffers` | Use `getBuffer` and `endBatch(type)` per render type, then `endFrame` after the pass. Call `close` on disconnect and shutdown. Reuse on reconnect. |
| `GpuCompat` | Create or resize texture targets. On 26.1+ adapt buffer writes, passes and draws. Close your own resources and never retain mapped buffers after the callback. |
| `LegacyRenderState` | Preserve legacy framebuffer and shader state across immediate draws. |
| `ClientShaderHooks.register` | Before 26.1, register a callback that loads core shaders on resource reload. |
| `VertexEmitter` / `TexturedQuadEmitter` | Emit vertices or textured quads. The caller controls batching and render state. |
| `TextureCompat.configure` | Set filtering and per-axis wrapping. |

## GUI adapters

Use `ClientCompat.screen`, `setScreen`, `mainCamera`, `isHudHidden` and `showDebugScreen` for screen, camera and HUD access.

Subclass `CompatScreen`, `CompatWidget`, `CompatAbstractButton`, `CompatButton` or `CompatEditBox` for shared input hooks. Implement `drawWidget` on custom controls. Keep screen changes and input handling on the client thread.

In `onMouseClick(input, next)`, call `next.getAsBoolean()` once to forward to vanilla or `input.click(child)` to pass the native event to a child. Left, right and middle use indices 0, 1 and 2. Legacy events lack double-click information.

Use `GuiCompat.renderWidget` for existing controls. On legacy Forge, `scheduleTooltip` draws above screen contents and `renderTooltip` draws immediately.
