package net.rasanovum.rosetta.util;
//? if >=26.1 {
/*import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionSet;
*///?}

import java.util.Set;
import net.minecraft.network.chat.Component;
//? if >1.20.1
import net.minecraft.advancements.AdvancementHolder;
//? if <1.21
/*import net.minecraft.advancements.Advancement;*/
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.rasanovum.rosetta.Rosetta;

public final class EntityCompat {
    private EntityCompat() {}

    public static Level level(Entity entity) {
        //? if <1.20 {
        /*return entity.level;
        *///?} else {
        return entity.level();
        //?}
    }

    public static MinecraftServer getPlayerServer(ServerPlayer player) {
        //? if >=26.1 {
        /*return player.level().getServer();
        *///?} else {
        return player.server;
        //?}
    }

    public static ServerLevel getPlayerServerLevel(ServerPlayer player) {
        //? if >=26.1 {
        /*return player.level();
        *///?} else {
        //? if <1.19.3 {
        /*return player.getLevel();
        *///?} else {
        return player.serverLevel();
        //?}
        //?}
    }

    public static void awardAdvancement(ServerPlayer player, String advancementId) {
        try {
            //? if <1.21 {
            /*Advancement advancement = player.server.getAdvancements().getAdvancement(new net.minecraft.resources.ResourceLocation(advancementId));
            if (advancement != null) {
                AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
                if (!progress.isDone()) for (String criterion : progress.getRemainingCriteria()) player.getAdvancements().award(advancement, criterion);
            }
            *///?} else {
            AdvancementHolder advancement = getPlayerServer(player).getAdvancements().get(RegistryCompat.getLocation(advancementId));
            if (advancement != null) {
                AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
                if (!progress.isDone()) {
                    boolean grantedAny = false;
                    for (String criterion : progress.getRemainingCriteria()) {
                        if (player.getAdvancements().award(advancement, criterion)) grantedAny = true;
                    }
                    if (grantedAny) {
                        //? if >=26.1 {
                        /*player.getAdvancements().flushDirty(player, false);
                        *///?} else {
                        player.getAdvancements().flushDirty(player);
                        //?}
                    }
                }
            }
            //?}
        } catch (Exception e) {
            Rosetta.LOGGER.warn("Failed to award advancement {} to player {}: {}", advancementId, player.getName().getString(), e.getMessage());
        }
    }

    //? if >=26.1 {
    /*public static boolean hasPermission(PermissionSet permissions, int requiredLevel) {
        return permissions.hasPermission(new Permission.HasCommandLevel(PermissionLevel.byId(requiredLevel)));
    }
    *///?}

    public static boolean hasPermission(Player player, int requiredLevel) {
        //? if >=26.1 {
        /*return hasPermission(player.permissions(), requiredLevel);
        *///?} else {
        return player.hasPermissions(requiredLevel);
        //?}
    }

    public static boolean hasPermission(net.minecraft.commands.CommandSourceStack source, int requiredLevel) {
        //? if >=26.1 {
        /*return hasPermission(source.permissions(), requiredLevel);
        *///?} else {
        return source.hasPermission(requiredLevel);
        //?}
    }

    public static void displayClientMessage(Player player, Component message, boolean actionBar) {
        //? if >=26.1 {
        /*if (actionBar) player.sendOverlayMessage(message);
        else player.sendSystemMessage(message);
        *///?} else {
        player.displayClientMessage(message, actionBar);
        //?}
    }

    public static boolean startRiding(Entity rider, Entity vehicle, boolean force) {
        //? if >=26.1 {
        /*return rider.startRiding(vehicle, force, false);
        *///?} else {
        return rider.startRiding(vehicle, force);
        //?}
    }

    public static boolean isItemOnCooldown(Player player, net.minecraft.world.item.Item item, net.minecraft.world.item.ItemStack stack) {
        //? if >=26.1 {
        /*return player.getCooldowns().isOnCooldown(stack);
        *///?} else {
        return player.getCooldowns().isOnCooldown(item);
        //?}
    }

    // Keep the void descriptor for mods compiled before tryTeleportTo was added.
    public static void teleportTo(Entity entity, ServerLevel level, double x, double y, double z, float yRot, float xRot) {
        tryTeleportTo(entity, level, x, y, z, yRot, xRot);
    }

    public static boolean tryTeleportTo(Entity entity, ServerLevel level, double x, double y, double z,
                                        float yRot, float xRot) {
        //? if >=26.1 {
        /*return entity.teleportTo(level, x, y, z, Set.of(), yRot, xRot, false);
        *///?}
        // Before 1.19.3, non-player entities need a replacement when crossing dimensions.
        //? if <1.19.3 {
        /*if (entity instanceof ServerPlayer player) {
            player.teleportTo(level, x, y, z, yRot, xRot);
        } else if (entity.level == level) {
            entity.moveTo(x, y, z, yRot, xRot);
        } else {
            Entity replacement = entity.getType().create(level);
            if (replacement == null) return false;
            replacement.restoreFrom(entity);
            replacement.moveTo(x, y, z, yRot, xRot);
            entity.setRemoved(Entity.RemovalReason.CHANGED_DIMENSION);
            level.addDuringTeleport(replacement);
            return level.getEntity(replacement.getUUID()) == replacement;
        }
        return entity.level == level && !entity.isRemoved();
        *///?}
        //? if >=1.19.3 && <26.1
        return entity.teleportTo(level, x, y, z, Set.of(), yRot, xRot);
    }
}
