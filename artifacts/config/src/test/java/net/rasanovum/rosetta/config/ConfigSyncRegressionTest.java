package net.rasanovum.rosetta.config;

import eu.midnightdust.lib.config.MidnightConfig;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.rasanovum.rosetta.loaders.Platform;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class ConfigSyncRegressionTest {
    @MidnightConfig.Entry(min = -2, max = 3)
    public static double bounded;

    @MidnightConfig.Entry
    public static double unbounded;

    @MidnightConfig.Entry
    public static List<String> strings;

    @Test
    void validatesNumericBoundsAndListContents() throws ReflectiveOperationException {
        var boundedField = getClass().getField("bounded");
        ConfigSync.validate(boundedField, -2.0);
        ConfigSync.validate(boundedField, 3.0f);
        for (Number value : List.of(-3, 4, Float.NaN, Double.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY)) {
            assertThrows(IllegalArgumentException.class, () -> ConfigSync.validate(boundedField, value));
        }
        ConfigSync.validate(getClass().getField("unbounded"), -8.0);
        var listField = getClass().getField("strings");
        ConfigSync.validate(listField, List.of("valid"));
        assertThrows(IllegalArgumentException.class, () -> ConfigSync.validate(listField, Arrays.asList("valid", null)));
    }

    @Test
    void readsNullAndDuplicateEditableNames() {
        assertEquals(Set.of(), readPermissions("null"));
        assertEquals(Set.of("enabled", "limit"), readPermissions("[\"enabled\",null,\"enabled\",\"limit\"]"));
    }

    @Test
    void configEntryPointsWorkWithoutNetworking() throws Exception {
        // Fabric exposes its empty mod list outside the game; Forge/NeoForge require a loader session.
        assumeTrue(Platform.INSTANCE.loader().equals("fabric"));
        assertFalse(Platform.INSTANCE.isModLoaded("rosetta_networking"));
        URL classes = ConfigSync.class.getProtectionDomain().getCodeSource().getLocation();
        try (var loader = new URLClassLoader(new URL[]{classes}, getClass().getClassLoader()) {
            @Override protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                if (name.startsWith("net.rasanovum.rosetta.network.") || name.startsWith(ConfigNetworkBridge.class.getName())) {
                    throw new ClassNotFoundException(name);
                }
                if (!name.startsWith("net.rasanovum.rosetta.config.")) return super.loadClass(name, resolve);
                Class<?> type = findLoadedClass(name);
                if (type == null) type = findClass(name);
                if (resolve) resolveClass(type);
                return type;
            }
        }) {
            assertThrows(ClassNotFoundException.class, () -> loader.loadClass("net.rasanovum.rosetta.network.RosettaPacket"));
            var mod = loader.loadClass(ConfigMod.class.getName());
            mod.getMethod("onInitialize").invoke(mod.getConstructor().newInstance());
            var sync = loader.loadClass(ConfigSync.class.getName());
            assertEquals(false, sync.getMethod("networkingAvailable").invoke(null));
            sync.getMethod("sync", String.class, ServerPlayer.class).invoke(null, "test", null);
            assertEquals(false, sync.getMethod("onServerThread").invoke(null));
            var client = loader.loadClass(ConfigSync.ClientSync.class.getName());
            assertEquals(false, client.getMethod("playing").invoke(null));
            assertEquals(true, client.getMethod("canEdit", String.class, Field.class)
                    .invoke(null, "test", getClass().getField("bounded")));
            client.getMethod("request", String.class).invoke(null, "test");
        }
    }

    private static Set<String> readPermissions(String encoded) {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeUtf("test");
            buffer.writeUtf("{}");
            buffer.writeUtf(encoded);
            return new ConfigNetworkBridge.Sync(buffer).editable();
        } finally {
            buffer.release();
        }
    }
}
