package net.rasanovum.rosetta.config;

import com.google.gson.*;
import eu.midnightdust.lib.config.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.rasanovum.rosetta.event.*;
import net.rasanovum.rosetta.loaders.Platform;
import net.rasanovum.rosetta.util.EntityCompat;
import net.rasanovum.rosetta.config.mixin.ConfigEntryAccessor;
//? if >=26.1 {
/*import net.minecraft.server.players.NameAndId;
*///?}
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class ConfigSync {
    public static final int MAX_LENGTH = 30000;
    private static final Gson JSON = new Gson();
    private static final Map<String, Consumer<MinecraftServer>> SERVER_CHANGES = new ConcurrentHashMap<>();
    private static final Map<String, String> SERVER_SNAPSHOTS = new HashMap<>();
    private static final ClassValue<List<Field>> SERVER_FIELDS = new ClassValue<>() {
        @Override protected List<Field> computeValue(Class<?> type) {
            return Arrays.stream(type.getFields()).filter(ConfigSync::isServerSetting).toList();
        }
    };
    private static final ClassValue<EditAccess> EDIT_ACCESS = new ClassValue<>() {
        @Override protected EditAccess computeValue(Class<?> type) {
            int minimumLevel = Integer.MAX_VALUE;
            boolean allowOwner = false;
            for (Field field : fields(type)) {
                ServerSetting setting = field.getAnnotation(ServerSetting.class);
                minimumLevel = Math.min(minimumLevel, permissionLevel(setting));
                allowOwner |= !setting.requireCheats();
            }
            return new EditAccess(minimumLevel, allowOwner);
        }
    };
    private static final double DEFAULT_MIN = defaultMinimum();
    private static volatile MinecraftServer server;

    private record EditAccess(int minimumLevel, boolean allowOwner) {
        boolean allows(ServerPlayer player) {
            return (minimumLevel != Integer.MAX_VALUE && EntityCompat.hasPermission(player, minimumLevel))
                    || (allowOwner && isSingleplayerOwner(player));
        }
    }

    private ConfigSync() {}

    public static boolean networkingAvailable() {
        return Platform.INSTANCE.isModLoaded("rosetta_networking");
    }

    static void initialize() {
        if (!networkingAvailable()) return;
        ConfigNetworkBridge.initialize();
        ServerHooks.register(new ServerHooks.Callbacks() {
            @Override public void onServerStarting(MinecraftServer active) {
                synchronized (MidnightConfig.class) {
                    MidnightConfig.configInstances.forEach((id, config) ->
                            SERVER_SNAPSHOTS.put(id, snapshot(config).toString()));
                }
                server = active;
            }

            @Override public void onServerStopping(MinecraftServer active) {
                server = null;
                SERVER_SNAPSHOTS.clear();
            }

            @Override public void onPlayerJoin(ServerPlayer player) {
                List<String> ids;
                synchronized (MidnightConfig.class) {
                    ids = List.copyOf(MidnightConfig.configInstances.keySet());
                }
                ids.forEach(id -> sync(id, player));
            }
        });
        if (Platform.INSTANCE.isClientSide()) {
            ClientHooks.register(new ClientHooks.Callbacks() {
                @Override public void onDisconnect() { ClientSync.disconnect(); }
            });
        }
    }

    public static void onServerChange(String id, Consumer<MinecraftServer> callback) {
        SERVER_CHANGES.put(id, Objects.requireNonNull(callback));
    }

    private static MidnightConfig registeredConfig(String id) {
        synchronized (MidnightConfig.class) {
            return MidnightConfig.configInstances.get(id);
        }
    }

    public static boolean onServerThread() {
        MinecraftServer active = server;
        return active != null && active.isSameThread();
    }

    public static void changed(String id) {
        if (!onServerThread()) return;
        MidnightConfig config = registeredConfig(id);
        if (config == null) return;
        String values = snapshot(config).toString();
        if (values.equals(SERVER_SNAPSHOTS.put(id, values))) return;
        try {
            Consumer<MinecraftServer> callback = SERVER_CHANGES.get(id);
            if (callback != null) callback.accept(server);
        } catch (RuntimeException error) {
            System.getLogger(ConfigSync.class.getName()).log(System.Logger.Level.ERROR, id + " config refresh failed", error);
        } finally {
            if (canSync(id, values)) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) sendSync(id, config, values, player);
            }
        }
    }

    public static boolean isServerSetting(Field field) {
        return field != null && field.isAnnotationPresent(ServerSetting.class)
                && field.isAnnotationPresent(MidnightConfig.Entry.class)
                && Modifier.isStatic(field.getModifiers()) && !Modifier.isFinal(field.getModifiers());
    }

    public static List<Field> fields(Class<?> type) {
        return SERVER_FIELDS.get(type);
    }

    public static Object copy(Object value) { return value instanceof List<?> list ? new ArrayList<>(list) : value; }

    public static Object read(Field field) {
        try {
            return copy(field.get(null));
        } catch (IllegalAccessException error) {
            throw new IllegalStateException(error);
        }
    }

    private static void set(Field field, Object value) {
        try {
            field.set(null, copy(value));
        } catch (IllegalAccessException error) {
            throw new IllegalStateException(error);
        }
    }

    private static boolean canEdit(ServerPlayer player, Field field) {
        ServerSetting setting = field.getAnnotation(ServerSetting.class);
        return EntityCompat.hasPermission(player, permissionLevel(setting))
                || (!setting.requireCheats() && isSingleplayerOwner(player));
    }

    private static int permissionLevel(ServerSetting setting) {
        return setting.requireCheats() ? Math.max(2, setting.permissionLevel()) : setting.permissionLevel();
    }

    private static boolean isSingleplayerOwner(ServerPlayer player) {
        MinecraftServer active = EntityCompat.getPlayerServer(player);
        if (active == null) return false;
        //? if >=26.1 {
        /*return active.isSingleplayerOwner(new NameAndId(player.getGameProfile()));
        *///?} else {
        return active.isSingleplayerOwner(player.getGameProfile());
        //?}
    }

    private static JsonObject snapshot(MidnightConfig config) {
        JsonObject values = new JsonObject();
        fields(config.configClass).forEach(field -> values.add(field.getName(), JSON.toJsonTree(read(field))));
        return values;
    }

    private static boolean canSync(String id, String values) {
        if (values.length() > MAX_LENGTH) {
            System.getLogger(ConfigSync.class.getName()).log(System.Logger.Level.ERROR, id + " config exceeds sync packet limit");
            return false;
        }
        return !values.equals("{}");
    }

    public static void sync(String id, ServerPlayer player) {
        if (!networkingAvailable()) return;
        MidnightConfig config = registeredConfig(id);
        if (config == null) return;
        String values = snapshot(config).toString();
        if (onServerThread()) SERVER_SNAPSHOTS.putIfAbsent(id, values);
        if (canSync(id, values)) sendSync(id, config, values, player);
    }

    private static void sendSync(String id, MidnightConfig config, String values, ServerPlayer player) {
        Set<String> editable = new HashSet<>();
        for (Field field : fields(config.configClass)) {
            if (canEdit(player, field)) editable.add(field.getName());
        }
        ConfigNetworkBridge.sendSync(id, values, editable, player);
    }

    private static Map<Field, Object> decode(MidnightConfig config, String json) {
        if (json.length() > MAX_LENGTH) throw new IllegalArgumentException("Config update is too large");
        Map<Field, Object> values = new LinkedHashMap<>();
        for (var entry : JsonParser.parseString(json).getAsJsonObject().entrySet()) {
            try {
                Field field = config.configClass.getField(entry.getKey());
                if (!isServerSetting(field)) throw new IllegalArgumentException("Not a server setting: " + entry.getKey());
                Object value = JSON.fromJson(entry.getValue(), field.getGenericType());
                if (value == null) throw new IllegalArgumentException("Missing value: " + entry.getKey());
                values.put(field, value);
            } catch (NoSuchFieldException error) {
                throw new IllegalArgumentException("Unknown setting: " + entry.getKey(), error);
            }
        }
        return values;
    }

    private static double defaultMinimum() {
        try {
            return (double) MidnightConfig.Entry.class.getMethod("min").getDefaultValue();
        } catch (NoSuchMethodException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    static void validate(Field field, Object value) {
        MidnightConfig.Entry bounds = field.getAnnotation(MidnightConfig.Entry.class);
        if (value instanceof List<?> list) {
            for (Object element : list) {
                if (element == null) throw new IllegalArgumentException("Null list element: " + field.getName());
                validateNumber(field, bounds, element);
            }
        } else {
            validateNumber(field, bounds, value);
        }
    }

    private static void validateNumber(Field field, MidnightConfig.Entry bounds, Object value) {
        if (!(value instanceof Number number)) return;
        double numeric = number.doubleValue();
        if (!Double.isFinite(numeric)) {
            throw new IllegalArgumentException("Non-finite numeric value: " + field.getName());
        }
        if (bounds != null && ((bounds.min() != DEFAULT_MIN && numeric < bounds.min()) || numeric > bounds.max())) {
            throw new IllegalArgumentException("Value outside permitted bounds: " + field.getName());
        }
    }

    static void handleEdit(String modId, String values, ServerPlayer sender) {
        MidnightConfig config = registeredConfig(modId);
        if (config == null || !EDIT_ACCESS.get(config.configClass).allows(sender)) return;
        if (values.isEmpty()) {
            sync(modId, sender);
            return;
        }
        try {
            if (!onServerThread()) throw new IllegalStateException("Config edits require the server thread");
            Map<Field, Object> decoded = decode(config, values);
            if (decoded.keySet().stream().anyMatch(field -> !canEdit(sender, field))) {
                sync(modId, sender);
                return;
            }
            if (decoded.isEmpty()) return;
            decoded.forEach(ConfigSync::validate);
            JsonObject combined = snapshot(config);
            decoded.forEach((field, value) -> combined.add(field.getName(), JSON.toJsonTree(value)));
            if (combined.toString().length() > MAX_LENGTH) throw new IllegalArgumentException("Combined config exceeds sync limit");
            decoded.forEach(ConfigSync::set);
            MidnightConfig.write(modId);
        } catch (RuntimeException error) {
            EntityCompat.displayClientMessage(sender, Component.literal(modId + " config update rejected: " + error.getMessage()), false);
            sync(modId, sender);
        }
    }

    public static final class ClientSync extends MidnightConfig {
        private static final Map<Field, Object> LOCAL_VALUES = new HashMap<>();
        private static final Map<String, Set<String>> PERMISSIONS = new HashMap<>();
        private static final Map<String, Runnable> CHANGES = new ConcurrentHashMap<>();
        // MidnightLib widened entries from LinkedHashMap (1.9.x) to Map (1.10.x).
        private static final Field ENTRIES_FIELD = resolveEntriesField();

        private static Field resolveEntriesField() {
            try {
                Field field = MidnightConfig.class.getDeclaredField("entries");
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException error) {
                throw new ExceptionInInitializerError(error);
            }
        }

        @SuppressWarnings("unchecked")
        private static Map<?, EntryInfo> allEntries() {
            try {
                return (Map<?, EntryInfo>) ENTRIES_FIELD.get(null);
            } catch (IllegalAccessException error) {
                throw new IllegalStateException(error);
            }
        }

        private static List<EntryInfo> serverEntries(String id) {
            synchronized (MidnightConfig.class) {
                return allEntries().values().stream().filter(info -> id.equals(info.modid) && isServerSetting(info.field)).toList();
            }
        }

        public static boolean playing() { return networkingAvailable() && Minecraft.getInstance().getConnection() != null; }
        public static boolean canEdit(String id, Field field) { return !playing() || PERMISSIONS.getOrDefault(id, Set.of()).contains(field.getName()); }
        public static void onChange(String id, Runnable callback) { CHANGES.put(id, Objects.requireNonNull(callback)); }
        public static void changed(String id) {
            Runnable callback = CHANGES.get(id);
            if (callback != null) callback.run();
        }

        static void receive(String modId, String json, Set<String> editable) {
            MidnightConfig config = registeredConfig(modId);
            if (config == null) return;
            Map<Field, Object> values = decode(config, json);
            PERMISSIONS.put(modId, editable);
            if (!Minecraft.getInstance().hasSingleplayerServer()) {
                values.forEach((field, value) -> LOCAL_VALUES.putIfAbsent(field, read(field)));
                values.forEach(ConfigSync::set);
            }
            serverEntries(modId).forEach(ClientSync::resetEntry);
            //? if >=26.2 {
            /*var currentScreen = Minecraft.getInstance().gui.screen();
            *///?} else {
            var currentScreen = Minecraft.getInstance().screen;
            //?}
            if (currentScreen instanceof MidnightConfigScreen screen
                    && modId.equals(screen.modid)) {
                screen.updateList();
            }
            changed(modId);
        }

        public static void disconnect() {
            LOCAL_VALUES.forEach(ConfigSync::set);
            LOCAL_VALUES.clear();
            Set<String> ids = new HashSet<>(PERMISSIONS.keySet());
            PERMISSIONS.clear();
            ids.forEach(ClientSync::changed);
        }

        public static void preserveLocalValues(JsonObject values, Class<?> type, Gson gson) {
            fields(type).forEach(field -> {
                if (LOCAL_VALUES.containsKey(field)) values.add(field.getName(), gson.toJsonTree(LOCAL_VALUES.get(field)));
            });
        }

        private static void resetEntry(EntryInfo info) {
            ConfigEntryAccessor access = (ConfigEntryAccessor) info;
            access.rosettaConfig$value(read(info.field));
            access.rosettaConfig$tempValue(info.toTemporaryValue());
        }

        public static void refreshEntries(String id, Collection<?> source, Consumer<Object> refresh) {
            for (Object item : source) {
                EntryInfo info = (EntryInfo) item;
                if (!id.equals(info.modid)) continue;
                refresh.accept(info);
                if (isServerSetting(info.field)) resetEntry(info);
            }
        }

        public static void prepare(MidnightConfigScreen screen) {
            if (!playing()) return;
            for (EntryInfo info : serverEntries(screen.modid)) {
                ConfigEntryAccessor access = (ConfigEntryAccessor) info;
                if (!canEdit(screen.modid, info.field)) resetEntry(info);
                else if (access.rosettaConfig$value() == access.rosettaConfig$defaultValue()) {
                    access.rosettaConfig$value(copy(access.rosettaConfig$value()));
                }
            }
        }

        public static void permissions(MidnightConfigScreen screen) {
            if (screen.list == null) return;
            for (var row : screen.list.children()) {
                if (row.info != null && isServerSetting(row.info.field) && !canEdit(screen.modid, row.info.field) && row.buttons != null) {
                    row.buttons.forEach(button -> {
                        button.active = false;
                        if (button instanceof EditBox textField) {
                            textField.setEditable(false);
                            textField.setTextColorUneditable(0xFF707070);
                        }
                    });
                }
            }
        }

        public static void request(String id) {
            if (!playing()) return;
            MidnightConfig config = registeredConfig(id);
            if (config != null && !fields(config.configClass).isEmpty()) sendEdit(id, "");
        }

        private static void sendEdit(String id, String values) {
            if (networkingAvailable()) ConfigNetworkBridge.sendEdit(id, values);
        }

        public static void save(String id) {
            JsonObject changes = new JsonObject();
            if (playing()) {
                for (EntryInfo info : serverEntries(id)) {
                    if (!canEdit(id, info.field)) continue;
                    Object value = ((ConfigEntryAccessor) info).rosettaConfig$value();
                    if (!Objects.equals(value, read(info.field))) changes.add(info.fieldName, JSON.toJsonTree(value));
                }
            }
            MidnightConfig.write(id);
            changed(id);
            if (changes.size() > 0) sendEdit(id, changes.toString());
        }
    }
}
