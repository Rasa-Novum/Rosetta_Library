package net.rasanovum.rosetta.config.mixin;

import com.google.gson.*;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import eu.midnightdust.lib.config.EntryInfo;
import eu.midnightdust.lib.config.MidnightConfig;
import java.io.Reader;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.function.Consumer;
import net.rasanovum.rosetta.loaders.Platform;
import net.rasanovum.rosetta.config.ConfigSync;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value = MidnightConfig.class, remap = false)
public abstract class ConfigPersistenceMixin {
    @Shadow protected String modid;
    @Shadow public Class<? extends MidnightConfig> configClass;

    // Registration and refresh share MidnightConfig's global maps across all mod IDs.
    @WrapMethod(method = "init")
    private static void rosettaConfig$init(String id, Class<? extends MidnightConfig> type, Operation<Void> original) {
        synchronized (MidnightConfig.class) {
            original.call(id, type);
        }
    }

    @WrapMethod(method = "createInstance")
    private static MidnightConfig rosettaConfig$createInstance(String id, Class<? extends MidnightConfig> type,
                                                              Operation<MidnightConfig> original) {
        synchronized (MidnightConfig.class) {
            return original.call(id, type);
        }
    }

    @WrapMethod(method = "addClientEntry")
    private void rosettaConfig$addClientEntry(Field field, EntryInfo entry, Operation<Void> original) {
        synchronized (MidnightConfig.class) {
            original.call(field, entry);
        }
    }

    @WrapMethod(method = "write")
    private static void rosettaConfig$write(String id, Operation<Void> original) {
        synchronized (MidnightConfig.class) {
            original.call(id);
        }
    }

    @WrapMethod(method = "getDefaultValue")
    private static Object rosettaConfig$getDefaultValue(String id, String entry, Operation<Object> original) {
        synchronized (MidnightConfig.class) {
            return original.call(id, entry);
        }
    }

    @WrapMethod(method = {"loadValuesFromJson", "writeChanges()V"})
    private void rosettaConfig$persist(Operation<Void> original) {
        synchronized (MidnightConfig.class) {
            original.call();
        }
        if (!ConfigSync.fields(configClass).isEmpty()) ConfigSync.changed(modid);
    }

    @Redirect(method = "loadValuesFromJson", at = @At(value = "INVOKE",
            target = "Lcom/google/gson/Gson;fromJson(Ljava/io/Reader;Ljava/lang/Class;)Ljava/lang/Object;"))
    private Object rosettaConfig$loadLocalValues(Gson gson, Reader reader, Class<?> type) {
        boolean serverLoad = ConfigSync.onServerThread();
        boolean clientLoad = !serverLoad && Platform.INSTANCE.isClientSide() && ConfigSync.ClientSync.playing();
        if (ConfigSync.fields(type).isEmpty() || !serverLoad && !clientLoad) return gson.fromJson(reader, type);
        JsonObject values = JsonParser.parseReader(reader).getAsJsonObject();
        var serverFields = ConfigSync.fields(type).stream().map(Field::getName).toList();
        values.entrySet().removeIf(entry -> serverFields.contains(entry.getKey()) != serverLoad);
        return gson.fromJson(values, type);
    }

    @Redirect(method = "loadValuesFromJson", at = @At(value = "INVOKE",
            target = "Ljava/util/Collection;forEach(Ljava/util/function/Consumer;)V"))
    private void rosettaConfig$refreshOwnEntries(Collection<?> entries, Consumer<Object> refresh) {
        if (ConfigSync.networkingAvailable() && !ConfigSync.fields(configClass).isEmpty()) {
            if (ConfigSync.onServerThread()) return;
            if (Platform.INSTANCE.isClientSide()) {
                ConfigSync.ClientSync.refreshEntries(modid, entries, refresh);
                return;
            }
        }
        entries.forEach(refresh);
    }

    @Redirect(method = "writeChanges()V", at = @At(value = "INVOKE",
            target = "Lcom/google/gson/Gson;toJson(Ljava/lang/Object;)Ljava/lang/String;"))
    private String rosettaConfig$localValues(Gson gson, Object config) {
        if (!ConfigSync.networkingAvailable() || !Platform.INSTANCE.isClientSide() || ConfigSync.onServerThread() || ConfigSync.fields(configClass).isEmpty()) {
            return gson.toJson(config);
        }
        JsonObject values = gson.toJsonTree(config).getAsJsonObject();
        ConfigSync.ClientSync.preserveLocalValues(values, configClass, gson);
        return gson.toJson(values);
    }
}
