package net.rasanovum.rosetta.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
/*import net.minecraft.client.input.KeyEvent;
*///?}
import java.util.function.BooleanSupplier;

public abstract class CompatScreen extends net.minecraft.client.gui.screens.Screen {
    protected CompatScreen(Component title) { super(title); }

    //? if >=26.4 {
    /*@Override
    public void extractRenderState(GuiGraphics graphics) {
        GuiCompat.drawWithInput(graphics, this::drawScreen);
    }

    @Override
    public void extractBackground(GuiGraphics graphics) {
        GuiCompat.drawWithInput(graphics, this::drawBackground);
    }
    *///?} else {
    @Override
    //? if >=26.1 {
    /*public void extractRenderState(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    *///?} else {
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //? if <=1.20.1
        /*drawBackground(graphics, mouseX, mouseY, partialTick);*/
    //?}
        drawScreen(graphics, mouseX, mouseY, partialTick);
    }

    //? if >1.20.1 {
    @Override
    //? if >=26.1 {
    /*public void extractBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    *///?} else {
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    //?}
        drawBackground(graphics, mouseX, mouseY, partialTick);
    }
    //?}
    //?}

    /** Call super where vanilla should draw the screen's widgets. */
    protected void drawScreen(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //? if >=26.4 {
        /*super.extractRenderState(graphics);
        *///?} else if >=26.1 {
        /*super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        *///?} else {
        super.render(graphics, mouseX, mouseY, partialTick);
        //?}
    }

    /** Override without calling super to suppress the automatic background. */
    protected void drawBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        //? if >=26.4 {
        /*super.extractBackground(graphics);
        *///?} else if >=26.1 {
        /*super.extractBackground(graphics, mouseX, mouseY, partialTick);
        *///?} else if >1.20.1 {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        //?}
        // Through 1.20.1 vanilla only draws a background on explicit request.
    }

    protected void drawWorldBackground(GuiGraphics graphics) {
        //? if >=26.1 {
        /*extractTransparentBackground(graphics);
        *///?} else if >1.20.1 {
        renderTransparentBackground(graphics);
        //?} else {
        /*super.renderBackground(graphics);
        *///?}
    }

    //? if >=26.1 {
    /*@Override
    public boolean keyPressed(KeyEvent event) {
        return onKeyPress(new KeyInput(event), () -> super.keyPressed(event));
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        return onKeyRelease(new KeyInput(event), () -> super.keyReleased(event));
    }
    *///?} else {
    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        return onKeyPress(new KeyInput(key, scanCode, modifiers), () -> super.keyPressed(key, scanCode, modifiers));
    }

    @Override
    public boolean keyReleased(int key, int scanCode, int modifiers) {
        return onKeyRelease(new KeyInput(key, scanCode, modifiers), () -> super.keyReleased(key, scanCode, modifiers));
    }
    //?}

    protected boolean onKeyPress(KeyInput input, BooleanSupplier next) {
        return next.getAsBoolean();
    }

    protected boolean onKeyRelease(KeyInput input, BooleanSupplier next) {
        return next.getAsBoolean();
    }

    //? if >=26.1 {
    /*@Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubled) {
        return onMouseClick(new MouseInput(event, doubled), () -> super.mouseClicked(event, doubled));
    }
    *///?} else {
    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return onMouseClick(new MouseInput(x, y, button), () -> super.mouseClicked(x, y, button));
    }
    //?}

    protected boolean onMouseClick(MouseInput input, BooleanSupplier next) {
        return next.getAsBoolean();
    }

    //? if >=26.1 {
    /*@Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dragX, double dragY) {
        return onMouseDrag(new MouseInput(event, false), dragX, dragY, () -> super.mouseDragged(event, dragX, dragY));
    }
    *///?} else {
    @Override
    public boolean mouseDragged(double x, double y, int button, double dragX, double dragY) {
        return onMouseDrag(new MouseInput(x, y, button), dragX, dragY, () -> super.mouseDragged(x, y, button, dragX, dragY));
    }
    //?}

    protected boolean onMouseDrag(MouseInput input, double dragX, double dragY, BooleanSupplier next) {
        return next.getAsBoolean();
    }

    //? if <1.20.2 {
    /*@Override
    public boolean mouseScrolled(double x, double y, double scrollY) {
        return onMouseScroll(x, y, 0, scrollY, () -> super.mouseScrolled(x, y, scrollY));
    }
    *///?} else {
    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return onMouseScroll(x, y, scrollX, scrollY, () -> super.mouseScrolled(x, y, scrollX, scrollY));
    }
    //?}

    protected boolean onMouseScroll(double x, double y, double scrollX, double scrollY, BooleanSupplier next) {
        return next.getAsBoolean();
    }
}
