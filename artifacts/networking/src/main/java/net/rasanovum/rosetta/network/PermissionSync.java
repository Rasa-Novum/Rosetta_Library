package net.rasanovum.rosetta.network;

//? if fabric && >=1.21 {
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//?}
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.rasanovum.rosetta.event.ClientHooks;
import net.rasanovum.rosetta.event.ServerHooks;
import net.rasanovum.rosetta.loaders.Platform;
import net.rasanovum.rosetta.permission.PermissionNode;
import net.rasanovum.rosetta.permission.Permissions;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PermissionSync {
    private static final int MAX_ENTRIES = 1024;
    private static final int MAX_ID_LENGTH = 128;
    static final Set<UUID> JOINED_PLAYERS = ConcurrentHashMap.newKeySet();
    private static boolean initialized;

    private PermissionSync() {}

    public static synchronized void initialize() {
        if (initialized) return;

        RosettaNetwork.channel("rosetta_permissions").clientbound(
                "sync", SyncPacket.class, SyncPacket::new,
                (packet, player) -> Permissions.applyClientSync(packet.values()));
        Permissions.setSyncHandler(PermissionSync::sendToPlayer);
        ServerHooks.register(new ServerHooks.Callbacks() {
            @Override
            public void onPlayerJoin(ServerPlayer player) {
                JOINED_PLAYERS.add(player.getUUID());
                sendToPlayer(player);
            }

            @Override
            public void onPlayerLeave(ServerPlayer player) {
                JOINED_PLAYERS.remove(player.getUUID());
            }

            @Override
            public void onPlayerChangedDimension(ServerPlayer player) {
                sendToPlayer(player);
            }

            @Override
            public void onCommandsSent(ServerPlayer player) {
                if (shouldSyncOnCommandsSent(player.getUUID())) {
                    sendToPlayer(player);
                }
            }

            @Override
            public void onDataPackReload(MinecraftServer server) {
                Permissions.syncAll(server);
            }

            @Override
            public void onServerStopping(MinecraftServer server) {
                JOINED_PLAYERS.clear();
            }
        });
        if (Platform.INSTANCE.isClientSide()) {
            ClientBridge.register();
        }
        initialized = true;
    }

    static boolean shouldSyncOnCommandsSent(UUID playerId) {
        return playerId != null && JOINED_PLAYERS.contains(playerId);
    }

    private static void sendToPlayer(ServerPlayer player) {
        if (player.connection == null) return;
        var nodes = Permissions.syncedNodes();
        if (nodes.isEmpty()) return;

        Map<String, Boolean> values = new LinkedHashMap<>();
        for (PermissionNode node : nodes) {
            values.put(node.id(), node.test(player));
        }
        SyncPacket packet = new SyncPacket(values);
        //? if fabric && >=1.21 {
        if (!ServerPlayNetworking.canSend(player, packet.type())) return;
        //?}
        RosettaNetwork.sendToPlayer(packet, player);
    }

    private static final class ClientBridge {
        private static void register() {
            ClientHooks.register(new ClientHooks.Callbacks() {
                @Override
                public void onDisconnect() {
                    Permissions.applyClientSync(null);
                }
            });
        }
    }

    record SyncPacket(Map<String, Boolean> values) implements RosettaPacket {
        SyncPacket(FriendlyByteBuf buffer) {
            this(readValues(buffer));
        }

        private static Map<String, Boolean> readValues(FriendlyByteBuf buffer) {
            Map<String, Boolean> values = new LinkedHashMap<>();
            for (var entry : PacketCollections.read(buffer, MAX_ENTRIES,
                    b -> Map.entry(b.readUtf(MAX_ID_LENGTH), b.readBoolean()))) {
                values.put(entry.getKey(), entry.getValue());
            }
            return values;
        }

        @Override
        public void write(FriendlyByteBuf buffer) {
            if (values.size() > MAX_ENTRIES) {
                throw new IllegalArgumentException("Too many synced permissions: " + values.size());
            }
            PacketCollections.write(buffer, values.entrySet(), (b, entry) -> {
                b.writeUtf(entry.getKey(), MAX_ID_LENGTH);
                b.writeBoolean(entry.getValue());
            });
        }
    }
}
