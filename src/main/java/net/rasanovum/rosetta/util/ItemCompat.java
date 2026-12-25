package net.rasanovum.rosetta.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
//?}
//? if >=1.21 {
import net.minecraft.world.entity.EquipmentSlot;
//?}

/** Item stack data and durability helpers. */
public final class ItemCompat {
    private ItemCompat() {}

    public static CompoundTag copyCustomData(ItemStack stack) {
        //? if <1.20.5 {
        /*CompoundTag tag = stack.getTag();
        return tag == null ? new CompoundTag() : tag.copy();
        *///?} else {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        //?}
    }

    public static void setCustomData(ItemStack stack, CompoundTag tag) {
        if (tag == null || tag.isEmpty()) {
            clearCustomData(stack);
            return;
        }
        //? if <1.20.5 {
        /*stack.setTag(tag.copy());
        *///?} else {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        //?}
    }

    public static void clearCustomData(ItemStack stack) {
        //? if <1.20.5 {
        /*stack.setTag(null);
        *///?} else {
        stack.remove(DataComponents.CUSTOM_DATA);
        //?}
    }

    public static void hurtAndBreak(ItemStack stack, int amount, LivingEntity entity, InteractionHand hand) {
        //? if <1.21 {
        /*stack.hurtAndBreak(amount, entity, broken -> broken.broadcastBreakEvent(hand));
        *///?} else {
        stack.hurtAndBreak(amount, entity, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        //?}
    }
}
