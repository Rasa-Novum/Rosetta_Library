package net.rasanovum.rosetta.event;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
//? if >=26.3 {
/*import net.minecraft.commands.SharedSuggestionProvider;
*///?}
import net.rasanovum.rosetta.entrypoint.RosettaClientEntrypoint;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ClientCommandsRegressionTest {
    @Test
    void forwardsTheLoadersDispatcherAndSource() throws Exception {
        var dispatcher = new CommandDispatcher<Object>();
        var source = new Object();
        var client = new RosettaClientEntrypoint() {
            @Override
            public <S> void registerCommands(CommandDispatcher<S> received) {
                assertSame(dispatcher, received);
                received.register(LiteralArgumentBuilder.<S>literal("probe").executes(context -> {
                    assertSame(source, context.getSource());
                    return 7;
                }));
            }
        };
        var callbacks = ClientHooks.class.getDeclaredField("CALLBACKS");
        callbacks.setAccessible(true);
        ClientHooks.register(client);
        try {
            ClientHooks.registerCommands(dispatcher);
            assertEquals(7, dispatcher.execute("probe", source));
        } finally {
            ((List<?>) callbacks.get(null)).remove(client);
        }
    }

    //? if >=26.3 {
    /*// Compile the previous callback declaration through the common Stonecutter profile.
    private static class ExistingClient implements RosettaClientEntrypoint {
        @Override
        public <S extends SharedSuggestionProvider> void registerCommands(CommandDispatcher<S> dispatcher) {}
    }
    *///?}
}
