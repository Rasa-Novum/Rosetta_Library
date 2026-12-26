package net.rasanovum.rosetta.event;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import com.mojang.blaze3d.systems.RenderSystem;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Loader-neutral client connection and lifecycle hooks. */
public final class ClientHooks {
    private static final List<Callbacks> CALLBACKS = new CopyOnWriteArrayList<>();
    private static boolean initialized;

    private ClientHooks() {}

    public static void register(Callbacks callbacks) {
        if (callbacks == null) throw new IllegalArgumentException("callbacks cannot be null");
        synchronized (CALLBACKS) {
            CALLBACKS.add(callbacks);
            if (!initialized) return;
        }
        Minecraft.getInstance().execute(callbacks::onClientInitialize);
    }

    public static void clientInitialized() {
        List<Callbacks> pending;
        synchronized (CALLBACKS) {
            if (initialized) return;
            pending = List.copyOf(CALLBACKS);
            initialized = true;
        }
        pending.forEach(Callbacks::onClientInitialize);
    }
    public static void joined(Player player) {
        CALLBACKS.forEach(c -> c.onJoin(player));
    }

    public static void disconnected() {
        Minecraft.getInstance().execute(() -> CALLBACKS.forEach(Callbacks::onDisconnect));
    }

    public static void movementInput(LocalPlayer player) {
        CALLBACKS.forEach(c -> c.onMovementInput(player));
    }

    public static void chunkUnloaded(LevelChunk chunk) {
        CALLBACKS.forEach(c -> c.onChunkUnloaded(chunk));
    }

    public static void entityUntracked(Entity entity) {
        CALLBACKS.forEach(c -> c.onEntityUntracked(entity));
    }

    public static void endClientTick() {
        CALLBACKS.forEach(Callbacks::onEndClientTick);
    }

    public static void clientStopping() {
        RenderSystem.assertOnRenderThread();
        CALLBACKS.forEach(Callbacks::onClientStopping);
    }

    public static <S extends SharedSuggestionProvider> void registerCommands(CommandDispatcher<S> dispatcher) {
        CALLBACKS.forEach(c -> c.registerCommands(dispatcher));
    }

    public interface Callbacks {
        default <S extends SharedSuggestionProvider> void registerCommands(CommandDispatcher<S> dispatcher) {}
        default void onClientInitialize() {}
        default void onJoin(Player player) {}
        default void onDisconnect() {}
        default void onMovementInput(LocalPlayer player) {}
        default void onChunkUnloaded(LevelChunk chunk) {}
        default void onEntityUntracked(Entity entity) {}
        default void onEndClientTick() {}
        default void onClientStopping() {}
    }
}
