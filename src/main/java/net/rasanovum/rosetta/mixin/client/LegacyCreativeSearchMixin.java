package net.rasanovum.rosetta.mixin.client;

//? if <1.19.3 {
/*import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.rasanovum.rosetta.registry.LegacyCreativeTabHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if <1.19 {
import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Consumer;

@Mixin(Minecraft.class)
public abstract class LegacyCreativeSearchMixin {
    @Redirect(method = "createSearchTrees", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/core/NonNullList;forEach(Ljava/util/function/Consumer;)V"))
    private void rosetta$indexCreativeItems(NonNullList<ItemStack> stacks, Consumer<ItemStack> index) {
        LegacyCreativeTabHooks.append(CreativeModeTab.TAB_SEARCH, stacks);
        stacks.forEach(index);
    }
}
//?} else {
/^import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;

@Mixin(ClientPacketListener.class)
public abstract class LegacyCreativeSearchMixin {
    @ModifyArg(method = "handleUpdateTags", index = 1, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/Minecraft;populateSearchTree(Lnet/minecraft/client/searchtree/SearchRegistry$Key;Ljava/util/List;)V"))
    private List<ItemStack> rosetta$indexCreativeItems(List<ItemStack> stacks) {
        // Both creative indexes consume this same list.
        LegacyCreativeTabHooks.append(CreativeModeTab.TAB_SEARCH, stacks);
        return stacks;
    }
}
^///?}
*///?}
