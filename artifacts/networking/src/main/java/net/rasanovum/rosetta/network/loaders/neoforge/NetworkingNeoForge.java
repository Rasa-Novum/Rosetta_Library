package net.rasanovum.rosetta.network.loaders.neoforge;
//? if neoforge {
/*import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;
import net.rasanovum.rosetta.network.NetworkBackend;
import net.rasanovum.rosetta.network.PermissionSync;
@Mod("rosetta_networking")
public final class NetworkingNeoForge {
    public NetworkingNeoForge(IEventBus bus) {
        NeoForgeNetworkBackend backend = (NeoForgeNetworkBackend) NetworkBackend.INSTANCE;
        PermissionSync.initialize();
        bus.addListener(backend::registerPayloads);
    }
}
*///?}
