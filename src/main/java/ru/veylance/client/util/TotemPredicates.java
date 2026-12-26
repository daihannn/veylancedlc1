package ru.veylance.client.util;

import java.util.Objects;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class TotemPredicates {
    private TotemPredicates() {
    }

    public static boolean isTotem(ItemStack stack) {
        return isTotemImpl(stack);
    }

    public static boolean isCustomTotem(ItemStack stack) {
        return isCustomTotemImpl(stack);
    }

    public static boolean isGlowingTotem(ItemStack stack) {
        return isGlowingTotemImpl(stack);
    }

    public static boolean isPlainTotem(ItemStack stack_arg) {
        Object stack = stack_arg;
        return isTotemImpl(stack) && !isCustomTotemImpl(stack);
        }

    public static boolean isGlowingTotemImpl(Object stack) {
        if (!isTotemImpl(stack)) {
            return false;
        }

        if (((ItemStack)stack).isEnchanted()) {
            return true;
        }

        Boolean obj = Boolean.TRUE;
        DataComponentType enchantmentGlintOverride = DataComponents.ENCHANTMENT_GLINT_OVERRIDE;
        Object obj2 = ((ItemStack)stack).get(enchantmentGlintOverride);
        return obj.equals(obj2);
    }

    public static boolean isCustomTotemImpl(Object stack) {
        if (!isTotemImpl(stack)) {
            return false;
        }

        DataComponentType attributeModifiers = DataComponents.ATTRIBUTE_MODIFIERS;
        ItemAttributeModifiers empty = ItemAttributeModifiers.EMPTY;
        Object orDefault = ((ItemStack)stack).getOrDefault(attributeModifiers, empty);
        if (!((ItemAttributeModifiers)orDefault).modifiers().isEmpty()) {
            return true;
        }

        DataComponentType customName = DataComponents.CUSTOM_NAME;
        if (!((ItemStack)stack).has(customName)) {
            DataComponentType itemName = DataComponents.ITEM_NAME;
            Object obj = ((ItemStack)stack).get(itemName);
            DataComponentMap dataComponentMap = Items.TOTEM_OF_UNDYING.components();
            DataComponentType itemName2 = DataComponents.ITEM_NAME;
            Object obj2 = dataComponentMap.get(itemName2);
            if (Objects.equals(obj, obj2)) {
                return isGlowingTotemImpl(stack);
            }
        }

        return true;
    }

    public static boolean isTotemImpl(Object stack) {
        if (stack == null) {
            return false;
        }

        Item totemOfUndying = Items.TOTEM_OF_UNDYING;
        return ((ItemStack)stack).is(totemOfUndying);
    }

    public static int calcNum78(Object obj, boolean flag) {
        Object obj2 = obj;
        boolean flag2 = flag;
        int i = -1;

        for (int i2 = 0; i2 < 36; i2++) {
            ItemStack item = ((LocalPlayer)obj2).getInventory().getItem(i2);
            if (isPlainTotem(item)) {
                return i2;
            }

            if (i < 0 && (flag2 ? isGlowingTotem(item) : isTotem(item))) {
                i = i2;
            }
        }

        return i;
    }
}
