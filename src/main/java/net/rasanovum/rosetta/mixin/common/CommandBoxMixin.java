package net.rasanovum.rosetta.mixin.common;

//? if >=26.4 {
/*import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.CommandBox;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.rasanovum.rosetta.permission.CommandPermission;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(CommandBox.class)
public abstract class CommandBoxMixin {
    @Inject(method = "convertNodePermissionCheck", at = @At("HEAD"), cancellable = true)
    private static void rosetta$convert(Predicate<? extends PermissionSetSupplier> original,
                                        CallbackInfoReturnable<Predicate<PermissionSetSupplier>> cir) {
        if (original instanceof CommandPermission<?> check) cir.setReturnValue(check.forAnySource());
    }

    @Inject(method = "canNodeRun", at = @At("HEAD"), cancellable = true)
    private static void rosetta$canRun(CommandNode<? extends PermissionSetSupplier> node, PermissionSetSupplier context,
                                       CallbackInfoReturnable<Boolean> cir) {
        if (node.getRequirement() instanceof CommandPermission<?> check) {
            cir.setReturnValue(check.forAnySource().test(context));
        }
    }
}
*///?}
