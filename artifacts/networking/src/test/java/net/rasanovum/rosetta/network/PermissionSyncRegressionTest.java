package net.rasanovum.rosetta.network;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PermissionSyncRegressionTest {
    @Test
    void gatesCommandTreeResyncsToJoinedPlayersOnly() {
        UUID player = UUID.randomUUID();
        try {
            PermissionSync.JOINED_PLAYERS.clear();
            assertFalse(PermissionSync.shouldSyncOnCommandsSent(null));
            assertFalse(PermissionSync.shouldSyncOnCommandsSent(player));

            PermissionSync.JOINED_PLAYERS.add(player);
            assertTrue(PermissionSync.shouldSyncOnCommandsSent(player));

            PermissionSync.JOINED_PLAYERS.remove(player);
            assertFalse(PermissionSync.shouldSyncOnCommandsSent(player));

            PermissionSync.JOINED_PLAYERS.add(player);
            PermissionSync.JOINED_PLAYERS.clear();
            assertFalse(PermissionSync.shouldSyncOnCommandsSent(player));
        } finally {
            PermissionSync.JOINED_PLAYERS.clear();
        }
    }
    @Test
    void roundTripsAllowedDeniedAndEmptySnapshots() {
        roundTrip(Map.of("testmod.allowed", true, "testmod.denied", false));
        roundTrip(Map.of());
    }

    @Test
    void acceptsMaximumEntryCountAndIdLength() {
        Map<String, Boolean> values = new LinkedHashMap<>();
        for (int i = 0; i < 1023; i++) {
            values.put("testmod.node" + i, i % 2 == 0);
        }
        values.put("testmod." + "a".repeat(120), false);
        roundTrip(values);
    }

    @Test
    void rejectsInvalidEntryCountsBeforeReadingEntries() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            for (int invalid : new int[] {-1, 1025}) {
                buffer.clear();
                buffer.writeVarInt(invalid);
                assertThrows(IllegalArgumentException.class, () -> new PermissionSync.SyncPacket(buffer));
            }
            buffer.clear();
            Map<String, Boolean> values = new LinkedHashMap<>();
            for (int i = 0; i < 1025; i++) values.put("testmod.node" + i, true);
            assertThrows(IllegalArgumentException.class,
                    () -> new PermissionSync.SyncPacket(values).write(buffer));
        } finally {
            buffer.release();
        }
    }

    private static void roundTrip(Map<String, Boolean> values) {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            new PermissionSync.SyncPacket(values).write(buffer);
            assertEquals(values, new PermissionSync.SyncPacket(buffer).values());
            assertEquals(0, buffer.readableBytes());
        } finally {
            buffer.release();
        }
    }
}
