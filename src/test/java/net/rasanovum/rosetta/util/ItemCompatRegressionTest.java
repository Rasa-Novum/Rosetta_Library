package net.rasanovum.rosetta.util;

//? if fabric {
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemCompatRegressionTest {
    @Test
    void copiesCustomDataInBothDirectionsAndClearsEmptyValues() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        // Direct holders have an empty component map before 26.x loads world data.
        var stack = new ItemStack(Holder.direct(Items.STICK));
        assertTrue(ItemCompat.copyCustomData(stack).isEmpty());

        var tag = new CompoundTag();
        tag.putInt("variant", 1);
        ItemCompat.setCustomData(stack, tag);
        tag.remove("variant");
        var copy = ItemCompat.copyCustomData(stack);
        assertTrue(copy.contains("variant"));
        copy.remove("variant");
        assertTrue(ItemCompat.copyCustomData(stack).contains("variant"));

        ItemCompat.setCustomData(stack, null);
        assertTrue(ItemCompat.copyCustomData(stack).isEmpty());
        tag.putInt("variant", 2);
        ItemCompat.setCustomData(stack, tag);
        ItemCompat.setCustomData(stack, new CompoundTag());
        //? if <1.20.5 {
        /*assertFalse(stack.hasTag());
        *///?} else {
        assertFalse(stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA));
        //?}
    }
}
//?}
