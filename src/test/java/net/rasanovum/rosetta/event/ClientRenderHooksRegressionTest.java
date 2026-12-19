package net.rasanovum.rosetta.event;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClientRenderHooksRegressionTest {
    @Test
    void wrapsOnceInRegistrationOrderAndUnwindsOnFailure() throws ReflectiveOperationException {
        var hud = ClientRenderHooks.class.getDeclaredField("hud");
        hud.setAccessible(true);
        Object original = hud.get(null);
        var calls = new ArrayList<String>();
        try {
            for (String name : List.of("outer", "inner")) {
                ClientRenderHooks.wrapHud((graphics, partialTick, render) -> {
                    assertEquals(0.25f, partialTick);
                    calls.add(name);
                    try {
                        render.run();
                    } finally {
                        calls.add("end " + name);
                    }
                });
            }
            assertThrows(IllegalStateException.class, () -> ClientRenderHooks.renderHud(null, 0.25f, () -> {
                calls.add("hud");
                throw new IllegalStateException();
            }));
            assertEquals(List.of("outer", "inner", "hud", "end inner", "end outer"), calls);
        } finally {
            hud.set(null, original);
        }
    }
}
