package net.rasanovum.rosetta.config;

import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.rasanovum.rosetta.event.ServerHooks;
import net.rasanovum.rosetta.network.RosettaNetwork;

import java.util.ArrayList;
import java.util.List;

/** Run with tests/config/run.py against the server and networking stubs. */
public class ConfigReloadRegressionTest {
    public static void main(String[] args) {
        new ConfigMod().onInitialize();
        MidnightConfig.init("alpha", Fixtures.Alpha.class);
        MinecraftServer server = new MinecraftServer();
        ServerHooks.hooks.onServerStarting(server);
        ServerPlayer player = new ServerPlayer(server);
        List<MinecraftServer> changes = new ArrayList<>();
        ConfigSync.onServerChange("alpha", changes::add);

        Fixtures.Alpha.personal = false;
        ConfigSync.changed("alpha");
        assert changes.isEmpty() && RosettaNetwork.sent.isEmpty();

        Fixtures.Alpha.radius++;
        ConfigSync.changed("alpha");
        assert changes.equals(List.of(server));
        assert RosettaNetwork.sent.containsKey(player);

        RosettaNetwork.sent.clear();
        ConfigSync.changed("alpha");
        assert changes.size() == 1 && RosettaNetwork.sent.isEmpty();

        ConfigSync.sync("alpha", player);
        assert RosettaNetwork.sent.containsKey(player);
        ServerHooks.hooks.onServerStopping(server);
        Fixtures.Alpha.radius++;
        ServerHooks.hooks.onServerStarting(server);
        ConfigSync.changed("alpha");
        assert changes.size() == 1;
        ServerHooks.hooks.onServerStopping(server);
        System.out.println("ConfigReloadRegressionTest passed");
    }
}
