package net.rasanovum.rosetta.network.loaders.fabric;

//? if fabric {
import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.rasanovum.rosetta.network.NetworkBackend;
import net.rasanovum.rosetta.network.PacketDefinition;
import net.rasanovum.rosetta.network.RosettaPacket;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//? if >=1.21 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}

public final class FabricNetworkBackend implements NetworkBackend {
    private final Map<Class<?>, PacketDefinition<?>> definitions = new ConcurrentHashMap<>();

    @Override
    public <T extends RosettaPacket> void registerServerbound(PacketDefinition<T> definition) {
        remember(definition);
        //? if >=1.21 {
        var payloadType = registerPayload(definition, true);
        ServerPlayNetworking.registerGlobalReceiver(payloadType, (packet, context) ->
                definition.serverboundHandler().handle(packet, context.player()));
        //?} else {
        /*ServerPlayNetworking.registerGlobalReceiver(definition.id(), (server, player, listener, buffer, responseSender) -> {
            T packet = definition.reader().apply(buffer);
            server.execute(() -> {
                if (listener.player == player && player.connection == listener && !player.isRemoved()) {
                    definition.serverboundHandler().handle(packet, player);
                }
            });
        });
        *///?}
    }

    @Override
    public <T extends RosettaPacket> void registerClientbound(PacketDefinition<T> definition) {
        remember(definition);
        //? if >=1.21 {
        var payloadType = registerPayload(definition, false);
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            Client.register(payloadType, definition);
        }
        //?} else {
        /*if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            Client.register(definition);
        }
        *///?}
    }

    //? if >=1.21 {
    private static <T extends RosettaPacket> CustomPacketPayload.Type<T> registerPayload(
            PacketDefinition<T> definition, boolean serverbound) {
        CustomPacketPayload.Type<T> payloadType = new CustomPacketPayload.Type<>(definition.id());
        var codec = CustomPacketPayload.codec(RosettaPacket::write, definition.reader()::apply);
        //? if >=26.1 {
        /*var registry = serverbound ? PayloadTypeRegistry.serverboundPlay() : PayloadTypeRegistry.clientboundPlay();
        *///?} else {
        var registry = serverbound ? PayloadTypeRegistry.playC2S() : PayloadTypeRegistry.playS2C();
        //?}
        registry.register(payloadType, codec);
        RosettaPacket.registerType(definition.type(), payloadType);
        return payloadType;
    }
    //?}

    @Override
    public void sendToServer(RosettaPacket packet) {
        //? if >=1.21 {
        Client.send(packet);
        //?} else {
        /*PacketDefinition<RosettaPacket> definition = definition(packet);
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        packet.write(buffer);
        Client.send(definition, buffer);
        *///?}
    }

    @Override
    public void sendToPlayer(RosettaPacket packet, ServerPlayer player) {
        //? if >=1.21 {
        ServerPlayNetworking.send(player, packet);
        //?} else {
        /*PacketDefinition<RosettaPacket> definition = definition(packet);
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        packet.write(buffer);
        ServerPlayNetworking.send(player, definition.id(), buffer);
        *///?}
    }

    private void remember(PacketDefinition<?> definition) {
        if (definitions.putIfAbsent(definition.type(), definition) != null) {
            throw new IllegalArgumentException("Packet class was registered twice: " + definition.type().getName());
        }
    }

    @SuppressWarnings("unchecked")
    private PacketDefinition<RosettaPacket> definition(RosettaPacket packet) {
        PacketDefinition<?> definition = definitions.get(packet.getClass());
        if (definition == null) throw new IllegalStateException("Packet was not registered: " + packet.getClass().getName());
        return (PacketDefinition<RosettaPacket>) definition;
    }

    private static final class Client {
        //? if >=1.21 {
        private static <T extends RosettaPacket> void register(
                CustomPacketPayload.Type<T> type, PacketDefinition<T> definition
        ) {
            ClientPlayNetworking.registerGlobalReceiver(type, (packet, context) -> {
                var client = context.client();
                if (client.level != null && client.player != null) {
                    definition.clientboundHandler().handle(packet, client.player);
                }
            });
        }

        private static void send(RosettaPacket packet) {
            ClientPlayNetworking.send(packet);
        }
        //?} else {
        /*private static <T extends RosettaPacket> void register(PacketDefinition<T> definition) {
            ClientPlayNetworking.registerGlobalReceiver(definition.id(), (client, listener, buffer, responseSender) -> {
                T packet = definition.reader().apply(buffer);
                client.execute(() -> {
                    if (client.getConnection() == listener && client.level != null && client.player != null) {
                        definition.clientboundHandler().handle(packet, client.player);
                    }
                });
            });
        }

        private static void send(PacketDefinition<?> definition, FriendlyByteBuf buffer) {
            ClientPlayNetworking.send(definition.id(), buffer);
        }
        *///?}
    }
}
//?}
