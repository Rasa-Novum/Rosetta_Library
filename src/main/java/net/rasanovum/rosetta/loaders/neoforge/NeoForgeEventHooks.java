package net.rasanovum.rosetta.loaders.neoforge;

//? if neoforge {
/*import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
//? if >=26.2 {
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
//?} else {
import net.neoforged.neoforge.event.level.BlockEvent;
//?}
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import net.rasanovum.rosetta.event.ServerHooks;
import net.rasanovum.rosetta.permission.Permissions;

@EventBusSubscriber(modid = "rosetta_library")
public final class NeoForgeEventHooks {
    private static volatile MinecraftServer server;

    private NeoForgeEventHooks() {}

    @SubscribeEvent
    public static void playerJoined(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ServerHooks.playerJoined(player);
    }

    @SubscribeEvent
    public static void playerLeft(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ServerHooks.playerLeft(player);
    }

    @SubscribeEvent
    public static void levelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) ServerHooks.serverLevelTick(level);
    }

    @SubscribeEvent
    public static void serverStarting(ServerStartingEvent event) {
        server = event.getServer();
        ServerHooks.serverStarting(server);
    }

    @SubscribeEvent
    public static void serverStarted(ServerStartedEvent event) {
        ServerHooks.serverStarted(event.getServer());
    }

    @SubscribeEvent
    public static void serverStopping(ServerStoppingEvent event) {
        ServerHooks.serverStopping(event.getServer());
        server = null;
    }

    @SubscribeEvent
    public static void dataPackReloaded(TagsUpdatedEvent event) {
        //? if >=26.2 {
        if (!(event instanceof TagsUpdatedEvent.ServerDataLoad)) return;
        //?} else {
        if (event.getUpdateCause() != TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) return;
        //?}
        MinecraftServer currentServer = server;
        if (currentServer == null) return;
        currentServer.execute(() -> {
            if (server == currentServer) ServerHooks.dataPackReloaded(currentServer);
        });
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player) ServerHooks.entityTracked(player, event.getTarget());
    }

    @SubscribeEvent
    public static void dimensionChanged(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ServerHooks.playerChangedDimension(player);
    }

    @SubscribeEvent
    public static void chunkSent(ChunkWatchEvent.Sent event) {
        ServerHooks.chunkSent(event.getPlayer(), event.getLevel(), event.getChunk());
    }

    @SubscribeEvent
    public static void chunkUnwatch(ChunkWatchEvent.UnWatch event) {
        ServerHooks.chunkUnwatched(event.getPlayer(), event.getLevel(), event.getPos());
    }

    @SubscribeEvent
    //? if >=26.2 {
    public static void blockBreak(BreakBlockEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player &&
                !ServerHooks.beforeBlockBreak(event.getLevel(), event.getPos(), player)) {
            event.setCanceled(true);
            event.setNotifyClient(true);
        }
    }
    //?} else {
    public static void blockBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player &&
                !ServerHooks.beforeBlockBreak(event.getLevel(), event.getPos(), player)) event.setCanceled(true);
    }
    //?}

    @SubscribeEvent
    public static void gatherPermissions(PermissionGatherEvent.Nodes event) {
        Permissions.gatherNodes(event);
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        ServerHooks.registerCommands(event.getDispatcher());
    }
}
*///?}
