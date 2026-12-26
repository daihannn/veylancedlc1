package ru.veylance.client.util;

import java.util.OptionalDouble;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;

public final class ItemAttackDamage {
    private ItemAttackDamage() {
    }

    public static double maxAttackModifier(ItemStack stack_arg, EquipmentSlot slot_arg, double fallback) {
        Object stack = stack_arg;
        Object slot = slot_arg;
        Object obj = slot;
        DataComponentType attributeModifiers = DataComponents.ATTRIBUTE_MODIFIERS;
        ItemAttributeModifiers empty = ItemAttributeModifiers.EMPTY;
        Object orDefault = ((ItemStack)stack).getOrDefault(attributeModifiers, empty);
        ItemAttributeModifiers itemAttributeModifiers = (ItemAttributeModifiers)orDefault;
        Object obj2 = Attributes.ATTACK_DAMAGE.unwrapKey().orElse(null);
        ResourceKey resourceKey = (ResourceKey)obj2;
        double negativeInfinity = Double.NEGATIVE_INFINITY;
        boolean flag = false;

        for (Object obj3 : itemAttributeModifiers.modifiers()) {
            Entry obj4 = (Entry)obj3;
            if (obj4.attribute().is(resourceKey) && obj4.slot().test((EquipmentSlot)obj)) {
                double obj5 = obj4.modifier().amount();
                negativeInfinity = Math.max(negativeInfinity, obj5);
                flag = true;
            }
        }

        if (!flag) {
            negativeInfinity = fallback;
        }

        return negativeInfinity;
        }

    public static double loreDamage(ItemStack stack_arg, double fallback) {
        Object stack = stack_arg;
        Object obj = maxLoreValueImpl(stack, " урон атаки");
        Object obj2 = maxLoreValueImpl(stack, " к урону");
        double d = ((OptionalDouble)maxLoreValueImpl(stack, " к силе")).orElse(fallback);
        double d2 = ((OptionalDouble)obj2).orElse(d);
        return ((OptionalDouble)obj).orElse(d2);
        }

    public static OptionalDouble maxLoreValue(ItemStack stack, String suffix) {
        return (OptionalDouble)maxLoreValueImpl(stack, suffix);
    }

    public static Object maxLoreValueImpl(Object stack, Object suffix) {
        Object obj = suffix;
        DataComponentType lore = DataComponents.LORE;
        ItemLore empty = ItemLore.EMPTY;
        Object orDefault = ((ItemStack)stack).getOrDefault(lore, empty);
        ItemLore itemLore = (ItemLore)orDefault;
        double negativeInfinity = Double.NEGATIVE_INFINITY;
        boolean flag = false;

        for (Object obj2 : itemLore.lines()) {
            String obj3 = ((Component)obj2).getString().toLowerCase();
            if (obj3.contains((CharSequence)obj)) {
                double obj4 = Double.parseDouble(obj3.replace((CharSequence)obj, "").replace("+", ""));
                negativeInfinity = Math.max(negativeInfinity, obj4);
                flag = true;
            }
        }

        OptionalDouble obj5;
        if (flag) {
            obj5 = OptionalDouble.of(negativeInfinity);
        } else {
            obj5 = OptionalDouble.empty();
        }

        return obj5;

    }
}
