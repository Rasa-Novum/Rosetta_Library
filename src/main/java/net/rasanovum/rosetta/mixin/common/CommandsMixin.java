package net.rasanovum.rosetta.mixin.common;

import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.rasanovum.rosetta.event.ServerHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public abstract class CommandsMixin {
    @Inject(method = "sendCommands", at = @At("TAIL"))
    private void rosetta$onSendCommands(ServerPlayer player, CallbackInfo ci) {
        ServerHooks.commandsSent(player);
    }
}
