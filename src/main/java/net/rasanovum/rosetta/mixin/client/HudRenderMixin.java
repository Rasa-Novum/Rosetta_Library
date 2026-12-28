package net.rasanovum.rosetta.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.rasanovum.rosetta.event.ClientRenderHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=1.21.1 {
import net.minecraft.client.DeltaTracker;
//?}
//? if >=26.2 {
/*import net.minecraft.client.gui.Hud;

@Mixin(Gui.class)
*///?} else {
import net.minecraft.client.renderer.GameRenderer;

@Mixin(GameRenderer.class)
//?}
abstract class HudRenderMixin {
    //? if <1.20 {
    /*@WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;render(Lcom/mojang/blaze3d/vertex/PoseStack;F)V"))
    *///?} else if <1.21.1 {
    /*@WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;render(Lnet/minecraft/client/gui/GuiGraphics;F)V"))
    *///?} else if <26.1 {
    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
    //?} else if <26.2 {
    /*@WrapOperation(method = "extractGui", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"))
    *///?} else if >=26.4 {
    /*@WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    *///?} else {
    /*@WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Hud;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"))
    *///?}
    //? if <1.21.1 {
    /*private void rosetta$hud(Gui gui, GuiGraphics graphics, float tick, Operation<Void> original) {
    *///?} else if >=26.4 {
    /*private void rosetta$hud(Hud gui, GuiGraphics graphics, Operation<Void> original) {
        DeltaTracker tick = graphics.deltaTracker();
    *///?} else if >=26.2 {
    /*private void rosetta$hud(Hud gui, GuiGraphics graphics, DeltaTracker tick, Operation<Void> original) {
    *///?} else {
    private void rosetta$hud(Gui gui, GuiGraphics graphics, DeltaTracker tick, Operation<Void> original) {
    //?}
        //? if >=1.21.1 {
        float partialTick = tick.getGameTimeDeltaPartialTick(false);
        //?} else {
        /*float partialTick = tick;
        *///?}
        //? if >=26.4 {
        /*ClientRenderHooks.renderHud(graphics, partialTick, () -> original.call(gui, graphics));
        *///?} else {
        ClientRenderHooks.renderHud(graphics, partialTick, () -> original.call(gui, graphics, tick));
        //?}
    }
}
