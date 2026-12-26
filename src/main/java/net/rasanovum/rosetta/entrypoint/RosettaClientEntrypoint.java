package net.rasanovum.rosetta.entrypoint;

import net.rasanovum.rosetta.event.ClientHooks;
import net.rasanovum.rosetta.event.ClientRenderHooks;

public interface RosettaClientEntrypoint extends ClientHooks.Callbacks, ClientRenderHooks.Callbacks {
    default void initialize() {}
}
