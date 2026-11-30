package net.rasanovum.rosetta.network.loaders.fabric;

//? if fabric {
import net.fabricmc.api.ModInitializer;
import net.rasanovum.rosetta.network.PermissionSync;

public final class NetworkingFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        PermissionSync.initialize();
    }
}
//?}
