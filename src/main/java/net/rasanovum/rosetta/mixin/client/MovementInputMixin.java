package net.rasanovum.rosetta.mixin.client;

import net.minecraft.client.player.LocalPlayer;
import net.rasanovum.rosetta.event.ClientHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.1 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.player.KeyboardInput;

@Mixin(KeyboardInput.class)
abstract class MovementInputMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void rosetta$movementInput(CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.input == (Object) this) ClientHooks.movementInput(player);
    }
*///?} else {

@Mixin(LocalPlayer.class)
abstract class MovementInputMixin {
    @Inject(method = "aiStep", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            //? if <1.19 {
            /*target = "Lnet/minecraft/client/player/Input;tick(Z)V"))
            *///?} else {
            target = "Lnet/minecraft/client/player/Input;tick(ZF)V"))
            //?}
    private void rosetta$movementInput(CallbackInfo ci) {
        ClientHooks.movementInput((LocalPlayer) (Object) this);
    }
    //?}
}
