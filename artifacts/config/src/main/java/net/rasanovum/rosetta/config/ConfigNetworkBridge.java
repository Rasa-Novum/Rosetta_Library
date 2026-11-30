package net.rasanovum.rosetta.config;

import com.google.gson.Gson;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.rasanovum.rosetta.network.RosettaNetwork;
import net.rasanovum.rosetta.network.RosettaPacket;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import static net.rasanovum.rosetta.config.ConfigSync.MAX_LENGTH;

final class ConfigNetworkBridge {
    private static final Gson JSON = new Gson();

    private ConfigNetworkBridge() {}

    static void initialize() {
        RosettaNetwork.channel("rosetta_config")
                .serverbound("edit", Edit.class, Edit::new,
                        (packet, sender) -> ConfigSync.handleEdit(packet.modId(), packet.values(), sender))
                .clientbound("sync", Sync.class, Sync::new,
                        (packet, player) -> ConfigSync.ClientSync.receive(packet.modId(), packet.values(), packet.editable()));
    }

    static void sendEdit(String id, String values) {
        RosettaNetwork.sendToServer(new Edit(id, values));
    }

    static void sendSync(String id, String values, Set<String> editable, ServerPlayer player) {
        RosettaNetwork.sendToPlayer(new Sync(id, values, editable), player);
    }

    private static Set<String> readEditable(FriendlyByteBuf buffer) {
        String[] names = JSON.fromJson(buffer.readUtf(MAX_LENGTH), String[].class);
        if (names == null) return Set.of();
        Set<String> editable = new LinkedHashSet<>();
        for (String name : names) {
            if (name != null) editable.add(name);
        }
        return Collections.unmodifiableSet(editable);
    }

    record Edit(String modId, String values) implements RosettaPacket {
        Edit(FriendlyByteBuf buf) { this(buf.readUtf(64), buf.readUtf(MAX_LENGTH)); }
        @Override
        public void write(FriendlyByteBuf buf) { buf.writeUtf(modId, 64); buf.writeUtf(values, MAX_LENGTH); }
    }

    record Sync(String modId, String values, Set<String> editable) implements RosettaPacket {
        Sync(FriendlyByteBuf buf) { this(buf.readUtf(64), buf.readUtf(MAX_LENGTH), readEditable(buf)); }
        @Override
        public void write(FriendlyByteBuf buf) { buf.writeUtf(modId, 64); buf.writeUtf(values, MAX_LENGTH); buf.writeUtf(JSON.toJson(editable), MAX_LENGTH); }
    }
}
