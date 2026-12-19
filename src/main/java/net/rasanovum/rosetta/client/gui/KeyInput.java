package net.rasanovum.rosetta.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.events.GuiEventListener;
//? if >=26.1 {
/*import net.minecraft.client.input.KeyEvent;
*///?} else {
import net.minecraft.client.gui.screens.Screen;
//?}

/** Forwarding retains the original key event, including platform-specific modifiers. */
public final class KeyInput {
    //? if >=26.1 {
    /*private final KeyEvent event;

    public KeyInput(KeyEvent event) {
        this.event = event;
    }

    public int key() { return event.key(); }
    //? if >=26.3 {
    public int scanCode() { return event.keycode(); }
    //?} else {
    public int scanCode() { return event.scancode(); }
    //?}
    public int modifiers() { return event.modifiers(); }

    public boolean isConfirmation() { return event.isConfirmation(); }
    public boolean isEscape() { return event.isEscape(); }
    public boolean isSelection() { return event.isSelection(); }
    public boolean isLeft() { return event.isLeft(); }
    public boolean isRight() { return event.isRight(); }
    public boolean isUp() { return event.isUp(); }
    public boolean isDown() { return event.isDown(); }
    public boolean isCycleFocus() { return event.isCycleFocus(); }
    public boolean hasShiftDown() { return event.hasShiftDown(); }
    public boolean hasControlDown() { return event.hasControlDown(); }
    public boolean hasAltDown() { return event.hasAltDown(); }

    public boolean press(GuiEventListener listener) { return listener.keyPressed(event); }
    public boolean release(GuiEventListener listener) { return listener.keyReleased(event); }
    *///?} else {
    private final int key;
    private final int scanCode;
    private final int modifiers;

    public KeyInput(int key, int scanCode, int modifiers) {
        this.key = key;
        this.scanCode = scanCode;
        this.modifiers = modifiers;
    }

    public int key() { return key; }
    public int scanCode() { return scanCode; }
    public int modifiers() { return modifiers; }

    public boolean isConfirmation() { return key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER; }
    public boolean isEscape() { return key == InputConstants.KEY_ESCAPE; }
    public boolean isSelection() { return isConfirmation() || key == InputConstants.KEY_SPACE; }
    public boolean isLeft() { return key == InputConstants.KEY_LEFT; }
    public boolean isRight() { return key == InputConstants.KEY_RIGHT; }
    public boolean isUp() { return key == InputConstants.KEY_UP; }
    public boolean isDown() { return key == InputConstants.KEY_DOWN; }
    public boolean isCycleFocus() { return key == InputConstants.KEY_TAB; }
    public boolean hasShiftDown() { return Screen.hasShiftDown(); }
    public boolean hasControlDown() { return Screen.hasControlDown(); }
    public boolean hasAltDown() { return Screen.hasAltDown(); }

    public boolean press(GuiEventListener listener) { return listener.keyPressed(key, scanCode, modifiers); }
    public boolean release(GuiEventListener listener) { return listener.keyReleased(key, scanCode, modifiers); }
    //?}

    public boolean isBackspace() { return key() == InputConstants.KEY_BACKSPACE; }
}
