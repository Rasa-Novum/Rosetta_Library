package net.rasanovum.rosetta.permission;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

//? if forge {
/*import net.minecraftforge.server.permission.events.PermissionGatherEvent;
*///?} else if neoforge {
/*import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
*///?}

/** Register permission nodes during mod initialization, before server startup. */
public final class Permissions {
    private static final Map<String, PermissionNode> NODES = new LinkedHashMap<>();
    private static volatile Consumer<ServerPlayer> syncHandler;
    private static volatile Map<String, Boolean> clientValues;

    private Permissions() {}

    public static synchronized PermissionNode register(String node, int defaultLevel) {
        if (node == null || node.indexOf('.') <= 0 || node.endsWith(".") || node.contains("..")
                || node.codePoints().anyMatch(c -> Character.isWhitespace(c) || Character.isSpaceChar(c))) {
            throw new IllegalArgumentException("Invalid permission node: " + node);
        }
        if (defaultLevel < 0 || defaultLevel > 4) {
            throw new IllegalArgumentException("Permission level must be between 0 and 4: " + defaultLevel);
        }
        if (NODES.containsKey(node)) {
            throw new IllegalArgumentException("Duplicate permission node: " + node);
        }
        PermissionNode permission = new PermissionNode(node, defaultLevel);
        NODES.put(node, permission);
        return permission;
    }

    public static synchronized Collection<PermissionNode> syncedNodes() {
        return NODES.values().stream().filter(PermissionNode::isSynced).toList();
    }

    public static void sync(ServerPlayer player) {
        Objects.requireNonNull(player, "player");
        Consumer<ServerPlayer> handler = syncHandler;
        if (handler != null) handler.accept(player);
    }

    public static void syncAll(MinecraftServer server) {
        Objects.requireNonNull(server, "server");
        Consumer<ServerPlayer> handler = syncHandler;
        if (handler != null) server.getPlayerList().getPlayers().forEach(handler);
    }

    /** Internal bridge for rosetta-networking. */
    public static void setSyncHandler(Consumer<ServerPlayer> handler) {
        syncHandler = handler;
    }

    /** Internal bridge for rosetta-networking. Pass {@code null} to clear cached values. */
    public static void applyClientSync(Map<String, Boolean> values) {
        clientValues = values == null ? null : Map.copyOf(values);
    }

    static Boolean clientValue(String id) {
        Map<String, Boolean> values = clientValues;
        return values == null ? null : values.get(id);
    }

    //? if forge || neoforge {
    /*public static synchronized void gatherNodes(PermissionGatherEvent.Nodes event) {
        for (PermissionNode node : NODES.values()) {
            event.addNodes(node.nativeNode);
        }
    }
    *///?}
}
