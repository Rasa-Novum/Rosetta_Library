# Core

`rosetta` provides compatibility helpers and lifecycle hooks. See [setup](../setup.md).

## Registries


Use `ModRegistrar` to declare content in common source. It handles registration timing for each loader and returns `RegistryHandle` values.

```java
public final class ExampleContent {
    public static final ModRegistrar REGISTRAR = new ModRegistrar("example_mod");

    public static final ModRegistrar.BlockItemEntry<MachineBlock, MachineBlockItem> MACHINE =
            REGISTRAR.blockWithItem(
                    "machine",
                    MachineBlock::new,
                    BlockBehaviour.Properties.of().strength(3.0F),
                    MachineBlockItem::new,
                    new Item.Properties());

    public static final RegistryHandle<BlockEntityType<MachineBlockEntity>> MACHINE_ENTITY =
            REGISTRAR.blockEntity("machine", MachineBlockEntity::new, MACHINE.block());

    public static final RegistryHandle<BroadKnifeItem> BROAD_KNIFE =
            REGISTRAR.item("broad_knife", BroadKnifeItem::new, new Item.Properties());

    static {
        REGISTRAR.creativeTab(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .add(MACHINE)
                .addStacks("generated_machine_variants", output ->
                        createMachineVariantStacks().forEach(output::accept));

        REGISTRAR.creativeTab(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .add(BROAD_KNIFE);
    }

    private ExampleContent() {}
}
```

Attach the registrar exactly once from each ordinary loader entrypoint:

```java
// Fabric
ExampleContent.REGISTRAR.register(RegistrationContext.create());

// Forge / NeoForge
ExampleContent.REGISTRAR.register(RegistrationContext.create(modEventBus));
```

Use `handle.get()` wherever the registered value is needed. Calling it before that registry's loader event finishes throws an error naming the unavailable identifier. `register(BuiltInRegistries.SOME_REGISTRY, path, factory)` covers other vanilla registries; paths are namespace-relative and duplicate paths in the same registry are rejected.

Creative-tab declarations are attached by the same single `register(RegistrationContext)` call. `add(handle)`, `add(BlockItemEntry)`, and `add(ItemLike)` cover ordinary entries. `addStack(key, supplier)` creates one dynamic stack per rebuild, while `addStacks(key, output -> ...)` can emit any number of configured variants. Entries appear in declaration order. Register all entries before attaching the registrar; duplicate entries and callback keys are rejected.

When dynamic entries change, call `ClientCompat.refreshCreativeTabs(minecraft)` on the client thread. It returns true when it rebuilds tabs and search indexes. Before 1.19.3, tabs populate on demand and this call returns false.


## Custom statistics

Declare a statistic with the same registrar used for other content:

```java
var machinesUsed = REGISTRAR.customStat("machines_used", StatFormatter.DEFAULT);
// After registration, on the server:
player.awardStat(machinesUsed.get());
```

The registrar initializes the formatter after registry insertion. Add a translation
such as `stat.example_mod.machines_used` for its display name.

## Gamerules

```java
var rules = new GameRuleCompat("example_mod");
var enabled = rules.registerBool("enabled", GameRuleCompat.Category.MISC, true);
var limit = rules.registerInt("limit", GameRuleCompat.Category.PLAYER, 10);

// During gameplay:
boolean active = GameRuleCompat.get(server, enabled);
```

## Compatibility helpers

`ItemCompat.copyCustomData` returns a detached tag, empty if absent. `setCustomData` copies its input and clears on null or empty, just like `clearCustomData`. These methods use the entire stack tag before 1.20.5 and only the custom-data component afterward. `hurtAndBreak` takes the entity and interaction hand.

NBT, worlds, biomes, attributes, entities, GUI rendering, gamerules, and platform queries have helpers under `net.rasanovum.rosetta`. Browse the [source](../../src/main/java/net/rasanovum/rosetta) for available methods. Use Stonecutter for version-specific overrides, method signatures, and mixin targets.

## Command registration

Override the command callback in your common entrypoint's `ServerHooks.Callbacks`
for server commands, or in your `RosettaClientEntrypoint` for local client commands:

```java
// ServerHooks.Callbacks
@Override
public void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
    dispatcher.register(Commands.literal("example_server").executes(ctx -> 1));
}

// RosettaClientEntrypoint
@Override
public <S extends SharedSuggestionProvider> void registerCommands(CommandDispatcher<S> dispatcher) {
    dispatcher.register(LiteralArgumentBuilder.<S>literal("example_client").executes(ctx -> 1));
}
```

## Permissions

Register named permissions during mod initialization, before the server starts:

```java
import net.rasanovum.rosetta.permission.PermissionNode;
import net.rasanovum.rosetta.permission.Permissions;

public static final PermissionNode RELOAD =
        Permissions.register("examplemod.commands.reload", 2);
```

Use the same node for command registration and other server-side gameplay checks:

```java
dispatcher.register(Commands.literal("example_reload")
        .requires(RELOAD::test)
        .executes(ctx -> 1));

if (RELOAD.test(player)) {
    // Perform action
}
```

LuckPerms, FTB Ranks, and other loader permission providers are supported. Fabric 26.2+ checks Fabric's official permission API before the bundled
Fabric Permissions API. Nodes fall back to their vanilla operator level (0-4) when unset.

With `rosetta-networking` installed, opt in to client synchronization per node:

```java
public static final PermissionNode EDIT =
        Permissions.register("examplemod.edit", 2).synced();
```

Synced nodes are sent on join, dimension change, datapack reload, and whenever
Minecraft resends a player's command tree (such as `/op`, `/deop`, LuckPerms, or
FTB Ranks updates). For other custom permission changes, call
`Permissions.sync(serverPlayer)` or `Permissions.syncAll(server)` to refresh the
affected clients.

## Client lifecycle and rendering


`ClientHooks.onDisconnect` callbacks run on the Minecraft client thread, even when a loader reports the disconnect from a networking thread. `onClientStopping` runs synchronously on the render thread before graphics teardown; do not defer GPU cleanup from that callback. Callbacks that release resources should tolerate a disconnect followed by shutdown.

`ClientCompat.screen`, `setScreen`, `mainCamera`, `isHudHidden`, and `showDebugScreen` hide client GUI, camera, and debug-overlay API changes. These helpers do not schedule calls: screen changes still belong on the client thread.

`GeometryBuffers` provides `getBuffer`, `endBatch`, `endFrame`, and `close` for immediate world overlays across all supported versions. Keep an adapter in the consumer, flush each completed render type, call `endFrame` after the overlay pass, and call `close` on disconnect and shutdown. Operations require the render thread. Storage is allocated lazily and can be recreated after closing on reconnect. Use Rosetta's client lifecycle hooks for cleanup.

`GpuCompat.createTextureTarget` and `resizeTextureTarget` bridge offscreen RGBA8 targets across supported versions. The caller owns allocation lifetime and sampling policy; legacy callers preserve framebuffer state explicitly with `LegacyRenderState`.

For 26.1 and newer, `GpuCompat` also adapts buffer writes, render passes that preserve existing attachments, vertex slot zero, non-instanced indexed draws, uniform-buffer/sampler bindings, and quad pipeline layout. The consumer owns textures, buffers, pipeline policy, and render-pass lifetime. A `writeBuffer` callback must not retain its mapped byte buffer. These helpers neither submit the frame nor free caller-owned resources.

## Opt-in GUI adapters

The `client.gui` package provides `CompatScreen`, `CompatWidget`,
`CompatAbstractButton`, `CompatButton`, and `CompatEditBox`. These are explicit
base classes for custom controls; they do not replace Minecraft-owned widgets.
Custom controls implement `drawWidget` instead of branching on render/extract
method names. `CompatButton` supplies default narration in its constructor.

Screens and widgets can override `onMouseClick(MouseInput, BooleanSupplier next)`.
The `next` callback invokes the original superclass handler with the original
native event. Invoke it once when forwarding to vanilla, or return false to stop
handling. `MouseInput.click(child)` forwards an event to a child without losing
modern modifiers or double-click information. Button indices are consistently
left=0, right=1, middle=2. Legacy events cannot report double clicks and read their
modifier state from the legacy Screen API.

`CompatScreen` also adapts dragging and scrolling; `CompatWidget` adapts scrolling;
`CompatAbstractButton` adapts mouse release and mouse activation. The ordinary
vanilla methods remain available for less common overrides. Widget input and
rendering stay on the client thread.

Use `GuiCompat.renderWidget` to draw an existing widget and
`GuiCompat.scheduleTooltip` for a tooltip that must appear above legacy Forge
screen contents. `renderTooltip` retains its immediate legacy behavior.

## Additional compatibility operations

- `ClientShaderHooks.register`: register legacy core shaders from a Rosetta client
  entrypoint. Fabric, Forge and NeoForge dispatch registrations on resource reload;
  modern render pipelines remain caller-owned.
- `TextCompat.showText`, `AttributeCompat.amount`, and
  `ResourceCompat.blockTagDirectory` hide small API differences.
- `NbtStreams.parse` / `parseCompressed` take an explicit accounting budget.
  Older Minecraft parsers have no accounting overload; callers still need input
  bounds. `RegionFileCompat.open` adapts region-file constructors and returns a
  caller-owned resource to close.
- `BiomeCompat` adapts generator settings, biome registries, and protochunk access.
  Synthetic terrain generation and biome-profiling policy belong to the caller.
- `VertexEmitter.lit`, `fullBright`, and `line` emit lit textured, full-bright textured, and line vertices with explicit normals.
  `TexturedQuadEmitter.emit` emits a textured quad using normalized float RGBA.
  `TextureCompat.configure` configures texture filtering and per-axis wrap addressing (`repeat` or separate `repeatS` / `repeatT`).
  `WorldCompat.getFullChunk` fetches a loaded `LevelChunk` without loading or branching on `ChunkStatus` package moves.
  Callers retain buffer ownership, batching, pipelines, and render-state policy.

Creative tabs additionally support `addAfter(anchor, handle)`. Fabric and NeoForge
preserve native insertion ordering; Forge and legacy creative hooks append when
no equivalent insertion operation is available.
