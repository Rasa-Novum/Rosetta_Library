package net.rasanovum.rosetta.mixin.client;

//? if <1.19.3 {
/*import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.rasanovum.rosetta.registry.LegacyCreativeTabHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class LegacyCreativeTabMixin {
    @Shadow private EditBox searchBox;

    @Redirect(method = {"selectTab", "refreshSearchResults"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/CreativeModeTab;fillItemList(Lnet/minecraft/core/NonNullList;)V"))
    private void rosetta$fillItems(CreativeModeTab tab, NonNullList<ItemStack> stacks) {
        tab.fillItemList(stacks);
        LegacyCreativeTabHooks.append(tab, stacks);
    }

    @Inject(method = "refreshSearchResults", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$ItemPickerMenu;scrollTo(F)V"))
    private void rosetta$addUnfilteredSearchEntries(CallbackInfo ci) {
        if (searchBox.getValue().isEmpty()) {
            var screen = (CreativeModeInventoryScreen) (Object) this;
            LegacyCreativeTabHooks.append(CreativeModeTab.TAB_SEARCH, screen.getMenu().items);
        }
    }
}
*///?}
