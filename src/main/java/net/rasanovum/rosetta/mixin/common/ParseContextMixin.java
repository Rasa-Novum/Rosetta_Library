package net.rasanovum.rosetta.mixin.common;

//? if >=26.4 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;
import net.minecraft.server.level.ServerPlayer;
import net.rasanovum.rosetta.permission.SenderContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Wrap after Fabric's own permission context has been attached.
@Mixin(value = ParseContext.class, priority = 900)
public interface ParseContextMixin {
    @ModifyReturnValue(method = "of(Lnet/minecraft/commands/CommandSourceStack;)Lnet/minecraft/commands/ParseContext;", at = @At("RETURN"))
    private static ParseContext rosetta$command(ParseContext context, CommandSourceStack source) {
        return SenderContext.wrap(context, source);
    }

    @ModifyReturnValue(method = "of(Lnet/minecraft/server/level/ServerPlayer;)Lnet/minecraft/commands/ParseContext;", at = @At("RETURN"))
    private static ParseContext rosetta$player(ParseContext context, ServerPlayer player) {
        return SenderContext.wrap(context, player.createCommandSourceStack());
    }
}
*///?}
