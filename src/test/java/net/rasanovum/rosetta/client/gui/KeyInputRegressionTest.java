package net.rasanovum.rosetta.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.events.GuiEventListener;
//? if >=26.1 {
/*import net.minecraft.client.input.KeyEvent;
*///?}
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KeyInputRegressionTest {
    //? if >=26.1 {
    /*private static KeyEvent keyEvent(int key) {
        //? if >=26.4 {
        return new KeyEvent(key, 77, 1, false);
        //?} else {
        return new KeyEvent(key, 77, 1);
        //?}
    }
    *///?}

    private static KeyInput input(int key) {
        //? if >=26.1 {
        /*return new KeyInput(keyEvent(key));
        *///?} else {
        return new KeyInput(key, 77, 1);
        //?}
    }

    @Test
    void distinguishesSelectionAndConfirmation() {
        assertTrue(input(InputConstants.KEY_RETURN).isConfirmation());
        assertTrue(input(InputConstants.KEY_NUMPADENTER).isConfirmation());
        assertTrue(input(InputConstants.KEY_SPACE).isSelection());
        assertFalse(input(InputConstants.KEY_SPACE).isConfirmation());
        assertTrue(input(InputConstants.KEY_ESCAPE).isEscape());
        assertTrue(input(InputConstants.KEY_TAB).isCycleFocus());
        assertTrue(input(InputConstants.KEY_BACKSPACE).isBackspace());
        assertFalse(input(InputConstants.KEY_BACKSPACE).isSelection());
    }

    @Test
    void forwardsOriginalArgumentsAndListenerResult() {
        //? if >=26.1 {
        /*var event = keyEvent(InputConstants.KEY_LEFT);
        var key = new KeyInput(event);
        *///?} else {
        var key = input(InputConstants.KEY_LEFT);
        //?}
        assertTrue(key.isLeft());
        assertEquals(77, key.scanCode());
        assertEquals(1, key.modifiers());
        var calls = new ArrayList<String>();
        var listener = (GuiEventListener) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{GuiEventListener.class}, (proxy, method, args) -> {
                    calls.add(method.getName());
                    //? if >=26.1 {
                    /*assertSame(event, args[0]);
                    *///?} else {
                    assertArrayEquals(new Object[]{InputConstants.KEY_LEFT, 77, 1}, args);
                    //?}
                    return method.getName().equals("keyPressed");
                });
        assertTrue(key.press(listener));
        assertFalse(key.release(listener));
        assertEquals(List.of("keyPressed", "keyReleased"), calls);
    }
}
