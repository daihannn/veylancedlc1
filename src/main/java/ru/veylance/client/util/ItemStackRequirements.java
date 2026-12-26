package ru.veylance.client.util;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;

public final class ItemStackRequirements {
    private ItemStackRequirements() {
    }

    public static boolean isSatisfiedBy(ItemStack required_arg, ItemStack candidate_arg) {
        Object required = required_arg;
        Object candidate = candidate_arg;
        Item item = ((ItemStack)required).getItem();
        if (!((ItemStack)candidate).is(item)) {
            return false;
        }

        if (!hasRequiredPotionEffectsImpl(required, candidate)) {
            return false;
        }

        DataComponentType customData = DataComponents.CUSTOM_DATA;
        CustomData empty = CustomData.EMPTY;
        Object orDefault = ((ItemStack)required).getOrDefault(customData, empty);
        CompoundTag compoundTag = ((CustomData)orDefault).copyTag();
        DataComponentType customData2 = DataComponents.CUSTOM_DATA;
        CustomData empty2 = CustomData.EMPTY;
        Object orDefault2 = ((ItemStack)candidate).getOrDefault(customData2, empty2);
        CompoundTag compoundTag2 = ((CustomData)orDefault2).copyTag();
        Object obj = compoundTag.getString("id").orElse("");
        String str = (String)obj;
        Object obj2 = compoundTag.getString("lore").orElse("");
        String str2 = (String)obj2;
        if (!str.isEmpty() && !compoundTag2.toString().contains(str)) {
            return false;
        }

        if (!str2.isEmpty()) {
            DataComponentType lore = DataComponents.LORE;
            ItemLore empty3 = ItemLore.EMPTY;
            Object orDefault3 = ((ItemStack)candidate).getOrDefault(lore, empty3);
            if (!((ItemLore)orDefault3).toString().contains(str2)) {
                Object obj3 = compoundTag2.getString("lore").orElse("");
                if (!((String)obj3).equalsIgnoreCase(str2)) {
                    return false;
                }
            }
        }

        DataComponentType attributeModifiers = DataComponents.ATTRIBUTE_MODIFIERS;
        ItemAttributeModifiers empty4 = ItemAttributeModifiers.EMPTY;
        Object orDefault4 = ((ItemStack)required).getOrDefault(attributeModifiers, empty4);
        List list = ((ItemAttributeModifiers)orDefault4).modifiers();
        DataComponentMap dataComponentMap = ((ItemStack)required).getItem().components();
        DataComponentType attributeModifiers2 = DataComponents.ATTRIBUTE_MODIFIERS;
        ItemAttributeModifiers empty5 = ItemAttributeModifiers.EMPTY;
        Object orDefault5 = dataComponentMap.getOrDefault(attributeModifiers2, empty5);
        List list2 = ((ItemAttributeModifiers)orDefault5).modifiers();
        if (list.isEmpty()) {
            return true;
        }

        if (list.equals(list2)) {
            return true;
        }

        DataComponentType attributeModifiers3 = DataComponents.ATTRIBUTE_MODIFIERS;
        ItemAttributeModifiers empty6 = ItemAttributeModifiers.EMPTY;
        Object orDefault6 = ((ItemStack)candidate).getOrDefault(attributeModifiers3, empty6);
        List list3 = ((ItemAttributeModifiers)orDefault6).modifiers();

        for (Object obj4 : list) {
            boolean obj5 = containsRequiredAttributeImpl((Entry)obj4, list3);
            if (!obj5) {
                return false;
            }
        }

        return true;
        }

    public static boolean hasRequiredPotionEffectsImpl(Object required, Object candidate) {
        DataComponentType potionContents = DataComponents.POTION_CONTENTS;
        PotionContents empty = PotionContents.EMPTY;
        Object orDefault = ((ItemStack)required).getOrDefault(potionContents, empty);
        Iterable allEffects = ((PotionContents)orDefault).getAllEffects();
        DataComponentType potionContents2 = DataComponents.POTION_CONTENTS;
        PotionContents empty2 = PotionContents.EMPTY;
        Object orDefault2 = ((ItemStack)candidate).getOrDefault(potionContents2, empty2);
        Iterable allEffects2 = ((PotionContents)orDefault2).getAllEffects();

        for (Object obj : allEffects) {
            boolean obj2 = containsRequiredEffectImpl((MobEffectInstance)obj, allEffects2);
            if (!obj2) {
                return false;
            }
        }

        return true;
    }

    public static boolean containsRequiredAttributeImpl(Object required, Object candidates) {
        Object obj = required;

        for (Object obj2 : (List)candidates) {
            Entry obj3 = (Entry)obj2;
            Optional opt = obj3.attribute().unwrapKey();
            Optional opt2 = ((Entry)obj).attribute().unwrapKey();
            if (opt.equals(opt2)) {
                int obj4 = obj3.modifier().operation().id();
                int i = ((Entry)obj).modifier().operation().id();
                if (obj4 == i) {
                    double obj5 = obj3.modifier().amount();
                    double d = ((Entry)obj).modifier().amount();
                    int i2 = obj5 != d ? (!Double.isNaN(obj5) && !Double.isNaN(d) ? Double.compare(obj5, d) : -1) : 0;
                    if (i2 >= 0) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static boolean containsRequiredEffectImpl(Object required, Object candidates) {
        Object obj = required;

        for (Object obj2 : (Iterable)candidates) {
            MobEffectInstance obj3 = (MobEffectInstance)obj2;
            Holder effect = obj3.getEffect();
            Holder effect2 = ((MobEffectInstance)obj).getEffect();
            if (effect.equals(effect2)) {
                int amplifier = obj3.getAmplifier();
                int amplifier2 = ((MobEffectInstance)obj).getAmplifier();
                if (amplifier >= amplifier2) {
                    int duration = obj3.getDuration();
                    int duration2 = ((MobEffectInstance)obj).getDuration();
                    if (duration >= duration2) {
                        return true;
                    }
                }
            }
        }

        return false;
    }
}
