package net.rasanovum.rosetta.config.mixin;

import eu.midnightdust.lib.config.MidnightConfigScreen;
//? if <1.20 {
/*import net.rasanovum.rosetta.client.gui.legacy.Button;
import net.rasanovum.rosetta.client.gui.legacy.Tooltip;
*///?} else {
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
//?}
//? if <1.19 {
/*import net.minecraft.network.chat.TranslatableComponent;
*///?} else {
import net.minecraft.network.chat.Component;
//?}
import net.rasanovum.rosetta.config.ConfigSync;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = MidnightConfigScreen.class, remap = false)
public abstract class ConfigScreenMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void rosettaConfig$request(CallbackInfo ci) {
        ConfigSync.ClientSync.request(((MidnightConfigScreen) (Object) this).modid);
    }

    @Inject(method = "updateList", at = @At("HEAD"))
    private void rosettaConfig$prepare(CallbackInfo ci) {
        ConfigSync.ClientSync.prepare((MidnightConfigScreen) (Object) this);
    }

    @Inject(method = "updateList", at = @At("TAIL"))
    private void rosettaConfig$listIndexTooltips(CallbackInfo ci) {
        MidnightConfigScreen screen = (MidnightConfigScreen) (Object) this;
        if (screen.list == null) return;
        for (var row : screen.list.children()) {
            if (row.info == null || row.buttons == null || row.buttons.size() < 3
                    || row.info.field.getType() != List.class) continue;
            if (!(((ConfigEntryAccessor) row.info).rosettaConfig$value() instanceof List<?> values)) continue;

            if (row.buttons.get(row.buttons.size() - 1) instanceof Button indexButton) {
                String position = indexButton.getMessage().getString() + " / " + values.size();
                //? if <1.19 {
                /*indexButton.setTooltip(Tooltip.create(new TranslatableComponent("midnightconfig.action.list_index", position)));
                *///?} else {
                indexButton.setTooltip(Tooltip.create(Component.translatable("midnightconfig.action.list_index", position)));
                //?}
            }
        }
    }

    @Inject(method = "updateButtons", at = @At("TAIL"))
    private void rosettaConfig$permissions(CallbackInfo ci) {
        ConfigSync.ClientSync.permissions((MidnightConfigScreen) (Object) this);
    }

    // Target the save call because MidnightLib changes lambda names between releases.
    @Redirect(method = "*", at = @At(value = "INVOKE",
            target = "Leu/midnightdust/lib/config/MidnightConfig;write(Ljava/lang/String;)V"))
    private void rosettaConfig$save(String id) {
        ConfigSync.ClientSync.save(id);
    }
}
