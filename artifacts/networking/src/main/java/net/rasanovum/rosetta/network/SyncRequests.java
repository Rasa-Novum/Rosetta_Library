package net.rasanovum.rosetta.network;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.rasanovum.rosetta.event.ServerHooks;
import net.rasanovum.rosetta.util.EntityCompat;

/** Server-thread gate for client-requested full snapshots. Server-initiated sends bypass it. */
public final class SyncRequests<T> implements ServerHooks.Callbacks {
    private static final int COOLDOWN = 100;
    private final Map<UUID, Window<T>> windows = new HashMap<>();
    private final BinaryOperator<T> combine;
    private final BiConsumer<T, ServerPlayer> send;

    private record Window<T>(ServerLevel level, long until, T pending) {}

    public SyncRequests(BinaryOperator<T> combine, BiConsumer<T, ServerPlayer> send) {
        this.combine = combine;
        this.send = send;
        ServerHooks.register(this);
    }

    public void request(T request, ServerPlayer player) {
        ServerLevel level = EntityCompat.getPlayerServerLevel(player);
        UUID id = player.getUUID();
        Window<T> window = windows.get(id);
        if (window != null && window.level() == level) {
            if (window.pending() != null) request = combine.apply(window.pending(), request);
            if (level.getGameTime() < window.until()) {
                windows.put(id, new Window<>(level, window.until(), request));
                return;
            }
        }
        windows.put(id, new Window<>(level, level.getGameTime() + COOLDOWN, null));
        send.accept(request, player);
    }

    @Override
    public void onServerLevelTick(ServerLevel level) {
        if (windows.isEmpty()) return;
        long now = level.getGameTime();
        for (ServerPlayer player : level.players()) {
            Window<T> window = windows.get(player.getUUID());
            if (window == null || window.level() != level || now < window.until()) continue;
            windows.remove(player.getUUID());
            if (window.pending() != null) request(window.pending(), player);
        }
    }

    @Override
    public void onPlayerLeave(ServerPlayer player) { windows.remove(player.getUUID()); }

    @Override
    public void onPlayerChangedDimension(ServerPlayer player) { onPlayerLeave(player); }

    @Override
    public void onServerStopping(MinecraftServer server) { windows.clear(); }
}
