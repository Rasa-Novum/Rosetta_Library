package net.rasanovum.rosetta.permission;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.rasanovum.rosetta.util.EntityCompat;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

//? if fabric {
import net.fabricmc.fabric.api.util.TriState;
import java.util.function.Supplier;

//? if >=26.2 {
/*import net.minecraft.resources.Identifier;
import net.rasanovum.rosetta.loaders.Platform;
*///?}

//?} else {
/*import net.rasanovum.rosetta.Rosetta;

import java.util.concurrent.atomic.AtomicBoolean;
//? if forge {
import net.minecraftforge.server.permission.PermissionAPI;
import net.minecraftforge.server.permission.exceptions.UnregisteredPermissionException;
import net.minecraftforge.server.permission.nodes.PermissionTypes;
//?} else {
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.exceptions.UnregisteredPermissionException;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;
//? if >=26.4 {
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode.PermissionResolver;
import java.util.UUID;
//?}
//?}
*///?}

public final class PermissionNode {
    private final String id;
    private final int defaultLevel;
    private volatile boolean synced;

    //? if fabric && >=26.2 {
    /*final Identifier fabricKey;
    *///?}

    //? if forge || neoforge {
    /*private static final ThreadLocal<CommandSourceStack> CURRENT_SOURCE = new ThreadLocal<>();
    private final AtomicBoolean warnedUnavailable = new AtomicBoolean();
    //? if forge {
    final net.minecraftforge.server.permission.nodes.PermissionNode<Boolean> nativeNode;
    //?} else {
    final net.neoforged.neoforge.server.permission.nodes.PermissionNode<Boolean> nativeNode;
    //?}
    *///?}

    PermissionNode(String id, int defaultLevel) {
        this.id = id;
        this.defaultLevel = defaultLevel;
        //? if (fabric && >=26.2) || forge || neoforge {
        /*int dot = id.indexOf('.');
        String namespace = id.substring(0, dot);
        String path = id.substring(dot + 1);
        //? if fabric && >=26.2 {
        fabricKey = Identifier.tryBuild(namespace, path);
        //?} else if forge {
        nativeNode = new net.minecraftforge.server.permission.nodes.PermissionNode<>(
                namespace, path, PermissionTypes.BOOLEAN,
                (player, uuid, context) -> nativeDefault(player));
        //?} else {
        nativeNode = new net.neoforged.neoforge.server.permission.nodes.PermissionNode<>(
                namespace, path, PermissionTypes.BOOLEAN,
                //? if >=26.4 {
                (PlayerResolver<Boolean>)
                //?}
                (player, uuid, context) -> nativeDefault(player));
        //?}
        *///?}
    }

    //? if neoforge && >=26.4 {
    /*// NeoForge 26.4.1 passes ParseContext.of(player) where 26.4 passed the player directly.
    // Keep both erased signatures in the same jar so either loader can invoke the resolver.
    @FunctionalInterface
    private interface PlayerResolver<T> extends PermissionResolver<T> {
        T resolve(ServerPlayer player, UUID uuid, PermissionDynamicContext<?>... context);

        default T resolve(PermissionSetSupplier source, UUID uuid, PermissionDynamicContext<?>... context) {
            return resolve(source instanceof SenderContext sender ? sender.player() : null, uuid, context);
        }
    }
    *///?}

    public String id() {
        return id;
    }

    public int defaultLevel() {
        return defaultLevel;
    }

    public PermissionNode synced() {
        synced = true;
        return this;
    }

    public boolean isSynced() {
        return synced;
    }

    public boolean test(Player player) {
        Objects.requireNonNull(player, "player");
        if (player instanceof ServerPlayer serverPlayer) {
            return test(serverPlayer);
        }
        return testClient(player.isLocalPlayer(), () -> EntityCompat.hasPermission(player, defaultLevel));
    }

    boolean testClient(boolean localPlayer, BooleanSupplier fallback) {
        if (synced && localPlayer) {
            Boolean value = Permissions.clientValue(id);
            if (value != null) return value;
        }
        return fallback.getAsBoolean();
    }

    /** Pass directly to Brigadier's requires so Minecraft can convert the command tree. */
    public Predicate<CommandSourceStack> requirement() {
        //? if >=26.4 {
        /*return new CommandPermission<>(this);
        *///?} else {
        return this::test;
        //?}
    }

    public boolean test(CommandSourceStack source) {
        Objects.requireNonNull(source, "source");
        //? if fabric {
        return testFabric(source, () -> me.lucko.fabric.api.permissions.v0.Permissions.getPermissionValue(source, id),
                () -> defaultPermission(source.getEntity() instanceof ServerPlayer player ? player : null,
                        () -> EntityCompat.hasPermission(source, defaultLevel)));
        //?} else {
        /*if (!(source.getEntity() instanceof ServerPlayer player)) {
            return EntityCompat.hasPermission(source, defaultLevel);
        }
        CommandSourceStack previous = CURRENT_SOURCE.get();
        CURRENT_SOURCE.set(source);
        try {
            return test(player);
        } finally {
            if (previous == null) CURRENT_SOURCE.remove();
            else CURRENT_SOURCE.set(previous);
        }
        *///?}
    }

    public boolean test(ServerPlayer player) {
        Objects.requireNonNull(player, "player");
        //? if fabric {
        return testFabric(player, () -> me.lucko.fabric.api.permissions.v0.Permissions.getPermissionValue(player, id),
                () -> defaultPermission(player, () -> EntityCompat.hasPermission(player, defaultLevel)));
        //?} else {
        /*if (PermissionAPI.getActivePermissionHandler() != null) {
            try {
                return PermissionAPI.getPermission(player, nativeNode);
            } catch (UnregisteredPermissionException ignored) {
                // Nodes added after the gather event must wait for the next server start.
            }
        }
        if (warnedUnavailable.compareAndSet(false, true)) {
            Rosetta.LOGGER.warn("Permission '{}' is unavailable; using its default resolver", id);
        }
        return nativeDefault(player);
        *///?}
    }

    private boolean defaultPermission(ServerPlayer player, BooleanSupplier vanilla) {
        return resolveDefault(FtbRanksSupport.query(player, id), vanilla);
    }

    static boolean resolveDefault(Boolean ftbRanks, BooleanSupplier vanilla) {
        return ftbRanks != null ? ftbRanks : vanilla.getAsBoolean();
    }

    //? if fabric {
    private boolean testFabric(Object subject, Supplier<TriState> v0, BooleanSupplier fallback) {
        //? if >=26.2 {
        /*return testFabricV1(subject, Platform.INSTANCE.isModLoaded("fabric-permission-api-v1"), v0, fallback);
        *///?} else {
        return resolve(v0.get(), fallback);
        //?}
    }

    //? if >=26.2 {
    /*boolean testFabricV1(Object subject, boolean loaded, Supplier<TriState> v0, BooleanSupplier fallback) {
        TriState v1 = loaded ? FabricV1.query(subject, fabricKey) : TriState.DEFAULT;
        return resolve(v1 == TriState.DEFAULT ? v0.get() : v1, fallback);
    }

    static final class FabricV1 {
        static TriState query(Object subject, Identifier key) {
            if (key != null && subject instanceof net.fabricmc.fabric.api.permission.v1.PermissionContextOwner owner) {
                return owner.checkPermission(key);
            }
            return TriState.DEFAULT;
        }
    }
    *///?}

    static boolean resolve(TriState state, BooleanSupplier fallback) {
        if (state == TriState.TRUE) return true;
        if (state == TriState.FALSE) return false;
        return fallback.getAsBoolean();
    }
    //?} else {
    /*private boolean nativeDefault(ServerPlayer player) {
        return defaultPermission(player, () -> vanillaDefault(player));
    }

    private boolean vanillaDefault(ServerPlayer player) {
        CommandSourceStack source = CURRENT_SOURCE.get();
        if (source != null && source.getEntity() == player) {
            return EntityCompat.hasPermission(source, defaultLevel);
        }
        return player != null ? EntityCompat.hasPermission(player, defaultLevel) : defaultLevel == 0;
    }
    *///?}

    @Override
    public String toString() {
        return id;
    }
}
