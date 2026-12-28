package net.rasanovum.rosetta.permission;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.junit.jupiter.api.Test;

//? if fabric {
import net.fabricmc.fabric.api.util.TriState;
//? if >=26.2 {
/*import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.minecraft.resources.Identifier;
*///?}
//?} else if forge {
/*import net.minecraftforge.server.permission.events.PermissionGatherEvent;
*///?} else if neoforge {
/*import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
*///?}

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class PermissionsRegressionTest {
    @Test
    void registersValidNodes() {
        for (int level = 0; level <= 4; level++) {
            String id = "testmod.commands.level" + level;
            PermissionNode node = Permissions.register(id, level);
            assertEquals(id, node.id());
            assertEquals(level, node.defaultLevel());
            assertEquals(id, node.toString());
        }
    }

    @Test
    void rejectsDuplicateNodes() {
        Permissions.register("testmod.duplicate", 2);
        assertThrows(IllegalArgumentException.class, () -> Permissions.register("testmod.duplicate", 2));
        assertThrows(IllegalArgumentException.class, () -> Permissions.register("testmod.duplicate", 4));
    }

    @Test
    void rejectsInvalidNamesAndLevels() {
        for (String name : new String[]{null, "", ".", "namespace", ".path", "namespace.",
                "namespace..path", "namespace.path.", " namespace.path", "namespace.path ",
                "name space.path", "namespace.pa\tth", "namespace.pa\nth", "namespace.\u00a0path"}) {
            assertThrows(IllegalArgumentException.class, () -> Permissions.register(name, 2));
        }
        assertThrows(IllegalArgumentException.class, () -> Permissions.register("testmod.invalidLevel", -1));
        assertThrows(IllegalArgumentException.class, () -> Permissions.register("testmod.invalidLevel", 5));
        assertEquals(2, Permissions.register("testmod.invalidLevel", 2).defaultLevel());
    }

    @Test
    void integratesWithBrigadierAndRejectsNullSubjects() {
        PermissionNode node = Permissions.register("testmod.brigadier", 2);
        var command = LiteralArgumentBuilder.<CommandSourceStack>literal("test").requires(node.requirement()).build();
        assertNotNull(command.getRequirement());
        assertThrows(NullPointerException.class, () -> command.getRequirement().test(null));
        Predicate<ServerPlayer> serverCheck = node::test;
        Predicate<Player> playerCheck = node::test;
        assertThrows(NullPointerException.class, () -> serverCheck.test(null));
        assertThrows(NullPointerException.class, () -> playerCheck.test(null));
    }

    //? if >=26.4 {
    /*@Test
    void convertedCommandRequirementsUseVanillaLevelsForSenderlessContexts() {
        PermissionNode node = Permissions.register("testmod.converted", 2);
        var command = LiteralArgumentBuilder.<CommandSourceStack>literal("test").requires(node.requirement()).build();
        assertTrue(command.getRequirement() instanceof CommandPermission<?>);
        //? if fabric {
        var converted = CommandProbe.convert(command.getRequirement());
        assertFalse(CommandProbe.allowed(command, net.minecraft.server.permissions.PermissionSet.NO_PERMISSIONS));
        assertTrue(CommandProbe.allowed(command, net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS));
        //?} else {
        var converted = ((CommandPermission<?>) command.getRequirement()).forAnySource();
        //?}
        assertSame(node, ((CommandPermission<?>) converted).node());
        assertFalse(converted.test(() -> net.minecraft.server.permissions.PermissionSet.NO_PERMISSIONS));
        assertTrue(converted.test(() -> net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS));
        assertTrue(converted.test(() -> permission -> permission instanceof net.minecraft.server.permissions.Permission.HasCommandLevel level
                && level.level().id() == 2));
    }
    //? if fabric {
    private static class CommandProbe extends net.minecraft.commands.CommandBox<net.minecraft.commands.ParseContext> {
        private CommandProbe() { super(new com.mojang.brigadier.CommandDispatcher<>()); }

        static Predicate<net.minecraft.server.permissions.PermissionSetSupplier> convert(Predicate<CommandSourceStack> requirement) {
            return convertNodePermissionCheck(requirement);
        }

        static boolean allowed(com.mojang.brigadier.tree.CommandNode<CommandSourceStack> command,
                               net.minecraft.server.permissions.PermissionSet permissions) {
            return canNodeRun(command, () -> permissions);
        }
    }
    //?}
    *///?}

    @Test
    void synchronizationIsOptInAndSnapshotsPreserveRegistrationOrder() {
        var first = Permissions.register("testmod.sync.first", 2);
        var second = Permissions.register("testmod.sync.second", 0);
        var unsynced = Permissions.register("testmod.sync.unsynced", 4);
        assertFalse(first.isSynced());
        assertFalse(Permissions.syncedNodes().contains(first));
        assertSame(second, second.synced());
        var snapshot = Permissions.syncedNodes();
        assertSame(first, first.synced());
        assertSame(first, first.synced());
        assertTrue(first.isSynced());
        assertFalse(unsynced.isSynced());
        assertFalse(snapshot.contains(first));
        assertTrue(snapshot.contains(second));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.clear());
        assertEquals(List.of(first, second), Permissions.syncedNodes().stream()
                .filter(node -> node == first || node == second).toList());
        assertFalse(Permissions.syncedNodes().contains(unsynced));
    }

    @Test
    void clientSyncReplacesTheSnapshotAndCopiesItsInput() {
        var values = new LinkedHashMap<String, Boolean>();
        values.put("testmod.allowed", true);
        values.put("testmod.denied", false);
        try {
            Permissions.applyClientSync(null);
            assertNull(Permissions.clientValue("testmod.allowed"));
            Permissions.applyClientSync(values);
            values.put("testmod.allowed", false);
            assertEquals(Boolean.TRUE, Permissions.clientValue("testmod.allowed"));
            assertEquals(Boolean.FALSE, Permissions.clientValue("testmod.denied"));
            assertNull(Permissions.clientValue("testmod.missing"));
            Permissions.applyClientSync(Map.of("testmod.new", true));
            assertNull(Permissions.clientValue("testmod.allowed"));
            assertEquals(Boolean.TRUE, Permissions.clientValue("testmod.new"));
            Permissions.applyClientSync(Map.of());
            assertNull(Permissions.clientValue("testmod.new"));
            Permissions.applyClientSync(Map.of("testmod.allowed", true));
            Permissions.applyClientSync(null);
            assertNull(Permissions.clientValue("testmod.allowed"));
        } finally {
            Permissions.applyClientSync(null);
        }
    }

    @Test
    void clientTestUsesCacheOnlyForSyncedNodesOnLocalPlayerAndPreservesDenials() {
        var synced = Permissions.register("testmod.client.synced", 2).synced();
        var unsynced = Permissions.register("testmod.client.unsynced", 2);
        try {
            Permissions.applyClientSync(Map.of(
                    synced.id(), false,
                    unsynced.id(), true));
            // Explicit denial overrides vanilla true without evaluating fallback
            assertFalse(synced.testClient(true, () -> fail("fallback should not be evaluated when cached")));
            // Remote client player ignores local player's cache and uses fallback
            assertTrue(synced.testClient(false, () -> true));
            assertFalse(synced.testClient(false, () -> false));
            // Unsynced node ignores cache and uses fallback
            assertFalse(unsynced.testClient(true, () -> false));

            Permissions.applyClientSync(Map.of(synced.id(), true));
            assertTrue(synced.testClient(true, () -> fail("fallback should not be evaluated when cached")));

            // Cache miss falls back to vanilla
            Permissions.applyClientSync(null);
            assertTrue(synced.testClient(true, () -> true));
            assertFalse(synced.testClient(true, () -> false));
        } finally {
            Permissions.applyClientSync(null);
        }
    }

    @Test
    void syncRejectsNullSubjectsWithOrWithoutNetworking() {
        try {
            Permissions.setSyncHandler(null);
            assertThrows(NullPointerException.class, () -> Permissions.sync(null));
            assertThrows(NullPointerException.class, () -> Permissions.syncAll(null));
            Permissions.setSyncHandler(player -> fail("Null player reached sync handler"));
            assertThrows(NullPointerException.class, () -> Permissions.sync(null));
            assertThrows(NullPointerException.class, () -> Permissions.syncAll(null));
        } finally {
            Permissions.setSyncHandler(null);
        }
    }

    @Test
    void interpretsFtbRanksBooleanDefaults() {
        assertEquals(Boolean.TRUE, FtbRanksSupport.interpret(true, true));
        assertEquals(Boolean.FALSE, FtbRanksSupport.interpret(false, false));
        assertNull(FtbRanksSupport.interpret(false, true));
    }

    @Test
    void ftbRanksOverridesVanillaOnlyWhenExplicit() {
        assertFalse(PermissionNode.resolveDefault(Boolean.FALSE, () -> true));
        assertTrue(PermissionNode.resolveDefault(Boolean.TRUE, () -> false));
        assertTrue(PermissionNode.resolveDefault(null, () -> true));
        assertFalse(PermissionNode.resolveDefault(null, () -> false));
    }

    @Test
    void absentFtbRanksAndOfflineSubjectsLeavePermissionsUnset() {
        assertNull(FtbRanksSupport.queryIfLoaded(false, null, "testmod.absent"));
        assertNull(FtbRanksSupport.query(null, "testmod.offline"));
    }

    //? if fabric {
    @Test
    void explicitProviderValuesOverrideFtbRanksAndVanillaWithoutEvaluatingFallback() {
        assertTrue(PermissionNode.resolve(TriState.TRUE, () -> { throw new AssertionError(); }));
        assertFalse(PermissionNode.resolve(TriState.FALSE, () -> { throw new AssertionError(); }));
        assertTrue(PermissionNode.resolve(TriState.DEFAULT, () -> true));
        assertFalse(PermissionNode.resolve(TriState.DEFAULT, () -> false));
        assertFalse(PermissionNode.resolve(TriState.DEFAULT,
                () -> PermissionNode.resolveDefault(Boolean.FALSE, () -> true)));
        assertTrue(PermissionNode.resolve(TriState.DEFAULT,
                () -> PermissionNode.resolveDefault(Boolean.TRUE, () -> false)));
    }
    //? if >=26.2 {
    /*@Test
    void fabricV1UsesIdentifiersAndPreservesProviderPrecedence() {
        PermissionNode node = Permissions.register("examplemod.commands.reload", 2);
        assertEquals(Identifier.fromNamespaceAndPath("examplemod", "commands.reload"), node.fabricKey);
        PermissionNode legacy = Permissions.register("testmod.MixedCase", 2);
        assertNull(legacy.fabricKey);

        PermissionContextOwner allowed = ownerReturning(node.fabricKey, Boolean.TRUE);
        PermissionContextOwner denied = ownerReturning(node.fabricKey, Boolean.FALSE);
        PermissionContextOwner unset = ownerReturning(node.fabricKey, null);
        assertEquals(TriState.TRUE, PermissionNode.FabricV1.query(allowed, node.fabricKey));
        assertEquals(TriState.FALSE, PermissionNode.FabricV1.query(denied, node.fabricKey));
        assertEquals(TriState.DEFAULT, PermissionNode.FabricV1.query(unset, node.fabricKey));
        assertEquals(TriState.DEFAULT, PermissionNode.FabricV1.query(new Object(), node.fabricKey));

        assertTrue(node.testFabricV1(allowed, true, () -> fail("v0 called"), () -> fail("fallback called")));
        assertFalse(node.testFabricV1(denied, true, () -> fail("v0 called"), () -> fail("fallback called")));
        assertTrue(node.testFabricV1(unset, true, () -> TriState.TRUE, () -> fail("fallback called")));
        assertFalse(node.testFabricV1(unset, true, () -> TriState.FALSE, () -> fail("fallback called")));
        assertFalse(node.testFabricV1(unset, true, () -> TriState.DEFAULT,
                () -> PermissionNode.resolveDefault(Boolean.FALSE, () -> fail("vanilla called"))));
        assertTrue(node.testFabricV1(unset, true, () -> TriState.DEFAULT,
                () -> PermissionNode.resolveDefault(null, () -> true)));
        assertFalse(node.testFabricV1(allowed, false, () -> TriState.FALSE, () -> fail("fallback called")));
        assertTrue(legacy.testFabricV1(denied, true, () -> TriState.TRUE, () -> fail("fallback called")));
    }

    private static PermissionContextOwner ownerReturning(Identifier key, Boolean value) {
        return new PermissionContextOwner() {
            @Override
            public <T> T checkPermission(net.fabricmc.fabric.api.permission.v1.PermissionNode<T> permission) {
                assertEquals(key, permission.key());
                return permission.cast(value);
            }
        };
    }
    *///?}
    //?} else {
    /*@Test
    void gathersNativeNodesAgainOnEachServerStart() {
        PermissionNode everyone = Permissions.register("testmod.gather.everyone", 0);
        PermissionNode operators = Permissions.register("testmod.gather.operators", 2);
        for (int i = 0; i < 2; i++) {
            var event = new PermissionGatherEvent.Nodes();
            Permissions.gatherNodes(event);
            assertTrue(event.getNodes().contains(everyone.nativeNode));
            assertTrue(event.getNodes().contains(operators.nativeNode));
        }
        assertEquals(everyone.id(), everyone.nativeNode.getNodeName());
        assertEquals(operators.id(), operators.nativeNode.getNodeName());
        UUID offline = UUID.randomUUID();
        assertTrue(everyone.nativeNode.getDefaultResolver().resolve(null, offline));
        assertFalse(operators.nativeNode.getDefaultResolver().resolve(null, offline));
    }
    *///?}
}
