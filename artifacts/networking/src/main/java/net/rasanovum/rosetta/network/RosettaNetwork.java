package net.rasanovum.rosetta.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.rasanovum.rosetta.util.RegistryCompat;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class RosettaNetwork {
    private static final Map<Class<?>, ClientboundHandler<?>> CLIENT_HANDLERS = new ConcurrentHashMap<>();

    private RosettaNetwork() {}

    public static Channel channel(String namespace) {
        return new Channel(namespace);
    }

    public static void sendToServer(RosettaPacket packet) {
        NetworkBackend.INSTANCE.sendToServer(packet);
    }

    public static void sendToPlayer(RosettaPacket packet, ServerPlayer player) {
        NetworkBackend.INSTANCE.sendToPlayer(packet, player);
    }

    public static <T extends RosettaPacket> void registerClientHandler(Class<T> type, ClientboundHandler<T> handler) {
        Objects.requireNonNull(type, "Packet type is required");
        Objects.requireNonNull(handler, "Clientbound handler is required");
        if (CLIENT_HANDLERS.putIfAbsent(type, handler) != null) {
            throw new IllegalArgumentException("Clientbound handler was registered twice: " + type.getName());
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends RosettaPacket> ClientboundHandler<T> dispatchClientbound(Class<T> type) {
        // Client setup can bind the handler after common code registers the packet.
        return (packet, player) -> {
            ClientboundHandler<T> handler = (ClientboundHandler<T>) CLIENT_HANDLERS.get(type);
            if (handler != null) handler.handle(packet, player);
        };
    }

    @FunctionalInterface
    public interface ServerboundHandler<T> {
        void handle(T packet, ServerPlayer sender);
    }

    @FunctionalInterface
    public interface ClientboundHandler<T> {
        void handle(T packet, Player player);
    }

    public static final class Channel {
        private final String namespace;
        private final Set<String> ids = ConcurrentHashMap.newKeySet();

        private Channel(String namespace) {
            this.namespace = namespace;
        }

        public <T extends RosettaPacket> Channel serverbound(
                String id, Class<T> type, Function<FriendlyByteBuf, T> reader, ServerboundHandler<T> handler
        ) {
            NetworkBackend.INSTANCE.registerServerbound(PacketDefinition.serverbound(packetId(id), type, reader, handler));
            return this;
        }

        public <T extends RosettaPacket> Channel clientbound(
                String id, Class<T> type, Function<FriendlyByteBuf, T> reader
        ) {
            NetworkBackend.INSTANCE.registerClientbound(
                    PacketDefinition.clientbound(packetId(id), type, reader, dispatchClientbound(type))
            );
            return this;
        }

        public <T extends RosettaPacket> Channel clientbound(
                String id, Class<T> type, Function<FriendlyByteBuf, T> reader, ClientboundHandler<T> handler
        ) {
            registerClientHandler(type, handler);
            return clientbound(id, type, reader);
        }

        public <T extends RosettaPacket> Channel clientHandler(Class<T> type, ClientboundHandler<T> handler) {
            registerClientHandler(type, handler);
            return this;
        }

        private ResourceLocation packetId(String id) {
            if (!ids.add(id)) {
                throw new IllegalArgumentException("Duplicate packet id: " + namespace + ":" + id);
            }
            return RegistryCompat.getLocation(namespace, id);
        }
    }
}
