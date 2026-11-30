package net.rasanovum.rosetta.permission;

import net.minecraft.server.level.ServerPlayer;
import net.rasanovum.rosetta.Rosetta;
import net.rasanovum.rosetta.loaders.Platform;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

final class FtbRanksSupport {
    private static final AtomicBoolean WARNED = new AtomicBoolean();

    private FtbRanksSupport() {}

    static Boolean query(ServerPlayer player, String node) {
        if (player == null) return null;
        return queryIfLoaded(Platform.INSTANCE.isModLoaded("ftbranks"), player, node);
    }

    static Boolean queryIfLoaded(boolean loaded, ServerPlayer player, String node) {
        if (!loaded) return null;
        Api api = LazyApi.INSTANCE;
        if (api == null) return null;
        try {
            Object value = api.getPermissionValue.invoke(null, player, node);
            return interpret((boolean) api.asBooleanOrFalse.invoke(value),
                    (boolean) api.asBooleanOrTrue.invoke(value));
        } catch (InvocationTargetException e) {
            // FTB Ranks has no RankManager outside the server lifecycle.
            if (!(e.getCause() instanceof NullPointerException)) warn(e.getCause());
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            warn(e);
        }
        return null;
    }

    static Boolean interpret(boolean orFalse, boolean orTrue) {
        if (orFalse) return Boolean.TRUE;
        if (!orTrue) return Boolean.FALSE;
        return null;
    }

    private static void warn(Throwable error) {
        if (WARNED.compareAndSet(false, true)) {
            Rosetta.LOGGER.warn("FTB Ranks permission API is unavailable; using the vanilla permission default", error);
        }
    }

    private record Api(Method getPermissionValue, Method asBooleanOrFalse, Method asBooleanOrTrue) {}

    private static final class LazyApi {
        private static final Api INSTANCE = resolve();

        private static Api resolve() {
            try {
                Class<?> api = Class.forName("dev.ftb.mods.ftbranks.api.FTBRanksAPI", false, FtbRanksSupport.class.getClassLoader());
                Class<?> value = Class.forName("dev.ftb.mods.ftbranks.api.PermissionValue", false, FtbRanksSupport.class.getClassLoader());
                return new Api(api.getMethod("getPermissionValue", ServerPlayer.class, String.class),
                        value.getMethod("asBooleanOrFalse"), value.getMethod("asBooleanOrTrue"));
            } catch (ReflectiveOperationException | LinkageError | SecurityException e) {
                warn(e);
                return null;
            }
        }
    }
}
