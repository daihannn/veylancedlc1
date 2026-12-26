package ru.veylance.client.util;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class WardenLootFilter {
    private static final Object UNWANTED_PATHS;
    private static final Object CHECKED_DIAMOND_ITEMS;
    private static final Object RETAINED_SPAWN_EGGS;
    private static final Object ALWAYS_DISCARDED_PATHS;

    private WardenLootFilter() {
    }

    public static boolean shouldDiscard(ItemStack stack_arg) {
        Object stack = stack_arg;
        DefaultedRegistry item = BuiltInRegistries.ITEM;
        Item item2 = ((ItemStack)stack).getItem();
        String path = item.getKey(item2).getPath();
        if (((Set)ALWAYS_DISCARDED_PATHS).contains(path)) {
            return true;
        } else if (hasCustomMetadataImpl(stack)) {
            return false;
        } else if (path.equals("enchanted_book")) {
            boolean valuableStoredEnchantment = hasValuableStoredEnchantmentImpl(stack);
            return !valuableStoredEnchantment;
        } else if (((Set)CHECKED_DIAMOND_ITEMS).contains(path)) {
            boolean valuableEquipmentEnchantment = hasValuableEquipmentEnchantmentImpl(stack);
            return !valuableEquipmentEnchantment;
        } else {
            return unwantedImpl(path);
        }
        }

    public static boolean unwanted(String itemPath) {
        return unwantedImpl(itemPath);
    }

    public static boolean unwantedImpl(Object itemPath) {
        if (((Set)UNWANTED_PATHS).contains(itemPath) || ((String)itemPath).startsWith("music_disc_")) {
            return true;
        } else if (((String)itemPath).endsWith("_spawn_egg")) {
            boolean obj = ((Set)RETAINED_SPAWN_EGGS).contains(itemPath);
            return !obj;
        } else {
            return ((String)itemPath).endsWith("_banner")
                || ((String)itemPath).endsWith("_banner_pattern")
                || ((String)itemPath).endsWith("_armor_trim_smithing_template");
        }
    }

    public static boolean hasValuableStoredEnchantmentImpl(Object stack) {
        DataComponentType storedEnchantments = DataComponents.STORED_ENCHANTMENTS;
        Object obj = ((ItemStack)stack).get(storedEnchantments);
        ItemEnchantments itemEnchantments = (ItemEnchantments)obj;
        if (itemEnchantments == null) {
            return false;
        }

        if (itemEnchantments.isEmpty()) {
            return false;
        }

        Iterator obj2 = itemEnchantments.entrySet().iterator();

        Holder holder;
        int intValue;
        ResourceKey swiftSneak;
        do {
            if (!obj2.hasNext()) {
                return false;
            }

            Object obj3 = obj2.next();
            Entry entry = (Entry)obj3;
            Object key = entry.getKey();
            holder = (Holder)key;
            intValue = entry.getIntValue();
            Object obj4 = holder.value();
            int maxLevel = ((Enchantment)obj4).getMaxLevel();
            if (intValue > maxLevel) {
                break;
            }

            ResourceKey mending = Enchantments.MENDING;
            if (holder.is(mending)) {
                break;
            }

            ResourceKey silkTouch = Enchantments.SILK_TOUCH;
            if (holder.is(silkTouch)) {
                break;
            }

            ResourceKey unbreaking = Enchantments.UNBREAKING;
            if (holder.is(unbreaking) && intValue >= 3) {
                break;
            }

            ResourceKey protection = Enchantments.PROTECTION;
            if (holder.is(protection) && intValue >= 4) {
                break;
            }

            ResourceKey sharpness = Enchantments.SHARPNESS;
            if (holder.is(sharpness) && intValue >= 5) {
                break;
            }

            ResourceKey efficiency = Enchantments.EFFICIENCY;
            if (holder.is(efficiency) && intValue >= 5) {
                break;
            }

            ResourceKey looting = Enchantments.LOOTING;
            if (holder.is(looting) && intValue >= 3) {
                break;
            }

            ResourceKey fortune = Enchantments.FORTUNE;
            if (holder.is(fortune) && intValue >= 3) {
                break;
            }

            swiftSneak = Enchantments.SWIFT_SNEAK;
        } while (!holder.is(swiftSneak) || intValue < 3);

        return true;
    }

    public static boolean hasCustomMetadataImpl(Object stack) {
        DataComponentType customName = DataComponents.CUSTOM_NAME;
        if (((ItemStack)stack).has(customName)) {
            return true;
        }

        DataComponentType lore = DataComponents.LORE;
        Object obj = ((ItemStack)stack).get(lore);
        ItemLore itemLore = (ItemLore)obj;
        if (itemLore != null && !itemLore.lines().isEmpty()) {
            return true;
        }

        DataComponentType customData = DataComponents.CUSTOM_DATA;
        Object obj2 = ((ItemStack)stack).get(customData);
        CustomData customData2 = (CustomData)obj2;
        if (customData2 != null && !customData2.isEmpty()) {
            return true;
        }

        DataComponentType itemName = DataComponents.ITEM_NAME;
        Object obj3 = ((ItemStack)stack).get(itemName);
        Component component = (Component)obj3;
        if (component == null) {
            return false;
        }

        String string = ((ItemStack)stack).getItem().getDefaultInstance().getHoverName().getString();
        return !component.getString().equals(string);
    }

    public static boolean hasValuableEquipmentEnchantmentImpl(Object stack) {
        DataComponentType enchantments = DataComponents.ENCHANTMENTS;
        Object obj = ((ItemStack)stack).get(enchantments);
        ItemEnchantments itemEnchantments = (ItemEnchantments)obj;
        if (itemEnchantments == null) {
            return false;
        }

        if (itemEnchantments.isEmpty()) {
            return false;
        }

        Iterator obj2 = itemEnchantments.entrySet().iterator();

        Holder holder;
        int intValue;
        ResourceKey sharpness;
        do {
            if (!obj2.hasNext()) {
                return false;
            }

            Object obj3 = obj2.next();
            Entry entry = (Entry)obj3;
            Object key = entry.getKey();
            holder = (Holder)key;
            intValue = entry.getIntValue();
            Object obj4 = holder.value();
            int maxLevel = ((Enchantment)obj4).getMaxLevel();
            if (intValue > maxLevel) {
                break;
            }

            ResourceKey mending = Enchantments.MENDING;
            if (holder.is(mending)) {
                break;
            }

            ResourceKey unbreaking = Enchantments.UNBREAKING;
            if (holder.is(unbreaking) && intValue >= 4) {
                break;
            }

            ResourceKey protection = Enchantments.PROTECTION;
            if (holder.is(protection) && intValue >= 4) {
                break;
            }

            sharpness = Enchantments.SHARPNESS;
        } while (!holder.is(sharpness) || intValue < 5);

        return true;
    }

    static {
        String[] obj = new String[]{
            "cooked_porkchop",
            "pufferfish",
            "book",
            "sculk",
            "glass_bottle",
            "honey_bottle",
            "bookshelf",
            "anvil",
            "chipped_anvil",
            "damaged_anvil",
            "leather",
            "name_tag",
            "sculk_sensor",
            "wither_rose",
            "cooked_mutton",
            "sculk_catalyst",
            "ink_sac",
            "enchanting_table",
            "echo_shard"
        };
        Set unwantedPaths = Set.of(obj);
        UNWANTED_PATHS = unwantedPaths;
        Set checkedDiamondItems = Set.of(
            "diamond_shovel",
            "diamond_pickaxe",
            "diamond_axe",
            "diamond_hoe",
            "diamond_sword",
            "diamond_helmet",
            "diamond_chestplate",
            "diamond_leggings",
            "diamond_boots",
            "diamond_horse_armor"
        );
        CHECKED_DIAMOND_ITEMS = checkedDiamondItems;
        Set retainedSpawnEggs = Set.of(
            "villager_spawn_egg",
            "zombie_villager_spawn_egg",
            "creeper_spawn_egg",
            "witch_spawn_egg",
            "shulker_spawn_egg",
            "evoker_spawn_egg",
            "blaze_spawn_egg"
        );
        RETAINED_SPAWN_EGGS = retainedSpawnEggs;
        Set alwaysDiscardedPaths = Set.of("dragon_breath", "arrow", "spectral_arrow", "tipped_arrow");
        ALWAYS_DISCARDED_PATHS = alwaysDiscardedPaths;
    }
}
