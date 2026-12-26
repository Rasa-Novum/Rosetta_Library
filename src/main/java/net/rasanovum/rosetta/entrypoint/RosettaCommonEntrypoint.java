package net.rasanovum.rosetta.entrypoint;

import net.rasanovum.rosetta.event.ServerHooks;

public interface RosettaCommonEntrypoint {
    default ServerHooks.Callbacks serverHooks() {
        return new ServerHooks.Callbacks() {};
    }

    default RosettaClientEntrypoint clientEntrypoint() {
        return null;
    }
}
