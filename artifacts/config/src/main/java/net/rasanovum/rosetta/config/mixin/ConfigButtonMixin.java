package net.rasanovum.rosetta.config.mixin;

//? if neoforge {
/*import eu.midnightdust.core.config.MidnightLibConfig;
import net.rasanovum.rosetta.loaders.Platform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = MidnightLibConfig.class, remap = false)
public abstract class ConfigButtonMixin {
    @Redirect(method = "shouldShowButton", at = @At(value = "FIELD",
            target = "Leu/midnightdust/core/config/MidnightLibConfig;HAS_MODMENU:Z"))
    private static boolean rosettaConfig$hasModMenu() {
        return Platform.INSTANCE.isModLoaded("modmenu");
    }
}
*///?}
