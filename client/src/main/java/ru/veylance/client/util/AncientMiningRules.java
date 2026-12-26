package ru.veylance.client.util;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Collection;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.FormattedText.StyledContentConsumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class AncientMiningRules {
    public static final int count805 = 9;
    public static final int count806 = 45;
    public static final int count807 = 4;
    public static final double coord196 = 0.85;
    public static final int count808 = 6;
    public static final int count809 = 118;
    public static final int count810 = 6;
    public static final float MAX_TUNNEL_HARDNESS = 5.0F;
    public static final int MIN_TOOL_DURABILITY = 30;
    public static final int count811 = 80;
    public static final int ESTIMATED_TICK_MARGIN = 12;

    private AncientMiningRules() {
    }

    public static String normalizeName(String value) {
        return (String)normalizeNameImpl(value);
    }

    public static boolean containsNameWords(String value, String query) {
        return containsNameWordsImpl(value, query);
    }

    public static String plain_name(ItemStack stack) {
        return (String)plain_nameImpl(stack);
    }

    public static String customItemId(ItemStack stack) {
        return (String)customItemIdImpl(stack);
    }

    public static boolean tnt(ItemStack stack_arg, String query_arg) {
        Object stack = stack_arg;
        Object query = query_arg;
        Item tnt = Items.TNT;
        if (!((ItemStack)stack).is(tnt)) {
            return false;
        } else {
            return containsNameWordsImpl(plain_nameImpl(stack), query) ? true : containsNameWordsImpl(customItemIdImpl(stack), query);
        }
        }

    public static boolean isNetherMiningTerrain(BlockState state_arg) {
        Object state = state_arg;
        Block netherrack = Blocks.NETHERRACK;
        if (((BlockState)state).is(netherrack)) {
            return true;
        }

        Block magmaBlock = Blocks.MAGMA_BLOCK;
        if (((BlockState)state).is(magmaBlock)) {
            return true;
        }

        Block netherQuartzOre = Blocks.NETHER_QUARTZ_ORE;
        if (((BlockState)state).is(netherQuartzOre)) {
            return true;
        }

        Block netherGoldOre = Blocks.NETHER_GOLD_ORE;
        if (((BlockState)state).is(netherGoldOre)) {
            return true;
        }

        Block ancientDebris = Blocks.ANCIENT_DEBRIS;
        return ((BlockState)state).is(ancientDebris);
        }

    public static boolean isIgnitionItem(ItemStack stack_arg) {
        Object stack = stack_arg;
        Item flintAndSteel = Items.FLINT_AND_STEEL;
        if (((ItemStack)stack).is(flintAndSteel)) {
            return true;
        }

        Item fireCharge = Items.FIRE_CHARGE;
        return ((ItemStack)stack).is(fireCharge);
        }

    public static boolean isDebrisOrScrap(ItemStack stack_arg) {
        Object stack = stack_arg;
        Item ancientDebris = Items.ANCIENT_DEBRIS;
        if (((ItemStack)stack).is(ancientDebris)) {
            return true;
        }

        Item netheriteScrap = Items.NETHERITE_SCRAP;
        return ((ItemStack)stack).is(netheriteScrap);
        }

    public static boolean isUsableDebrisPickaxe(ItemStack stack_arg) {
        Object stack = stack_arg;
        Item netheritePickaxe = Items.NETHERITE_PICKAXE;
        if (!((ItemStack)stack).is(netheritePickaxe)) {
            Item diamondPickaxe = Items.DIAMOND_PICKAXE;
            if (!((ItemStack)stack).is(diamondPickaxe)) {
                return false;
            }
        }

        return remainingDurabilityImpl(stack) > 30 & true;
        }

    public static int remainingDurability(ItemStack stack) {
        return remainingDurabilityImpl(stack);
    }

    public static int count(AbstractContainerMenu menu, int startSlot, int endSlot, Predicate predicate) {
        return countImpl(menu, startSlot, endSlot, predicate);
    }

    public static int countEmptySlots(AbstractContainerMenu menu_arg, int startSlot, int endSlot) {
        Object menu = menu_arg;
        Object obj = menu;
        int i = startSlot;
        int i2 = endSlot;
        int i3 = 0;

        while (i < i2) {
            if (((AbstractContainerMenu)obj).getSlot(i).getItem().isEmpty()) {
                i3++;
            }

            i++;
        }

        return i3;
        }

    public static boolean canAcceptDebris(AbstractContainerMenu menu_arg, int startSlot, int endSlot) {
        Object menu = menu_arg;
        Object obj = menu;
        int i = startSlot;
        int i2 = endSlot;

        while (true) {
            if (i >= i2) {
                return false;
            }

            ItemStack item = ((AbstractContainerMenu)obj).getSlot(i).getItem();
            if (item.isEmpty()) {
                break;
            }

            Item ancientDebris = Items.ANCIENT_DEBRIS;
            if (item.is(ancientDebris)) {
                int count = item.getCount();
                int maxStackSize = item.getMaxStackSize();
                if (count < maxStackSize) {
                    break;
                }
            }

            i++;
        }

        return true;
        }

    public static boolean hasRequiredCount(int available, int required) {
        return required > 0 && available >= required;
        }

    public static int hardnessDigCost(float hardness) {
        int obj = hardness != 0.0F ? (!Float.isNaN(hardness) && !Float.isNaN(0.0F) ? Float.compare(hardness, 0.0F) : 1) : 0;
        if (obj >= 0) {
            int obj2 = hardness != 5.0F ? (!Float.isNaN(hardness) && !Float.isNaN(5.0F) ? Float.compare(hardness, 5.0F) : -1) : 0;
            if (obj2 <= 0) {
                int obj3 = (int)Math.ceil(hardness * 2.0F);
                return 1 + obj3;
            }
        }

        return -1;
        }

    public static boolean meetsTerrainCoverage(int matchingCount, int totalCount, int disqualifyingCount) {
        if (disqualifyingCount == 0 && totalCount > 0) {
            double obj = matchingCount;
            double d = totalCount;
            double d2 = 0.85 * d;
            int i = obj != d2 ? (!Double.isNaN(obj) && !Double.isNaN(d2) ? Double.compare(obj, d2) : -1) : 0;
            return i >= 0;
        } else {
            return false;
        }
        }

    public static boolean isOutsideExclusionRadius(BlockPos position_arg, Collection excludedPositions_arg, double radius) {
        Object position = position_arg;
        Object excludedPositions = excludedPositions_arg;
        Object obj = position;
        double d = radius * radius;

        for (Object obj2 : (Collection)excludedPositions) {
            double obj3 = ((BlockPos)obj2).distSqr((Vec3i)obj);
            int i = obj3 != d ? (!Double.isNaN(obj3) && !Double.isNaN(d) ? Double.compare(obj3, d) : 1) : 0;
            if (i < 0) {
                return false;
            }
        }

        return true;
        }

    public static int estimateTravelTicks(int distance, double speed) {
        return estimateTravelTicksImpl(distance, speed);
    }

    public static boolean fitsTravelBudget(int distance, double speed, int maxTicks) {
        int estimateTravelTicksResult = estimateTravelTicksImpl(distance, speed);
        return estimateTravelTicksResult <= maxTicks;
        }

    private static Optional lmb_plain_name_0(StringBuilder output_arg, Style style_arg, String text_arg) {
        Object output = output_arg;
        Object style = style_arg;
        Object text = text_arg;
        if (!((Style)style).isObfuscated()) {
            ((StringBuilder)output).append((String)text);
        }

        return (Optional)(Optional.empty());
        }

    private static StyledContentConsumer readableNameConsumer(StringBuilder output) {
        return makeReturn267(output);
    }

    public static int countImpl(Object menu, int startSlot, int endSlot, Object predicate) {
        Object obj = menu;
        int i = startSlot;
        int i2 = endSlot;
        Object obj2 = predicate;
        int i3 = 0;

        while (i < i2) {
            ItemStack item = ((AbstractContainerMenu)obj).getSlot(i).getItem();
            if (((Predicate)obj2).test(item)) {
                int count = item.getCount();
                i3 += count;
            }

            i++;
        }

        return i3;
    }

    public static int estimateTravelTicksImpl(int distance, double speed) {
        double obj = distance;
        double d = Math.max(0.05, speed);
        return (int)Math.ceil(obj / d) + 12;
    }

    public static Object customItemIdImpl(Object stack) {
        DataComponentType customData = DataComponents.CUSTOM_DATA;
        Object obj = ((ItemStack)stack).get(customData);
        CustomData customData2 = (CustomData)obj;
        return customData2 != null && !customData2.isEmpty() ? customData2.copyTag().getCompoundOrEmpty("PublicBukkitValues").getStringOr("minecraft:ftid", "") : "";
    }

    public static boolean containsNameWordsImpl(Object value, Object query) {
        Object normalizeNameResult = normalizeNameImpl(query);
        if (((String)normalizeNameResult).isEmpty()) {
            return true;
        }

        Object normalizeNameResult2 = normalizeNameImpl(value);
        String str = (" " + normalizeNameResult2 + " ");
        String str2 = (" " + normalizeNameResult + " ");
        return str.contains(str2);
    }

    public static Object normalizeNameImpl(Object value) {
        Locale root = Locale.ROOT;
        return ((String)value).toLowerCase(root).replace('ё', 'е').replaceAll("[^\\p{L}\\p{N}]+", " ").strip();
    }

    public static Object plain_nameImpl(Object stack) {
        StringBuilder stringBuilder = new StringBuilder();
        Component hoverName = ((ItemStack)stack).getHoverName();
        StyledContentConsumer styledContentConsumer = readableNameConsumer(stringBuilder);
        Style empty = Style.EMPTY;
        hoverName.visit(styledContentConsumer, empty);
        return stringBuilder.toString();
    }

    public static int remainingDurabilityImpl(Object stack) {
        boolean damageableItem = ((ItemStack)stack).isDamageableItem();
        int i2;
        if (damageableItem) {
            int maxDamage = ((ItemStack)stack).getMaxDamage();
            int damageValue = ((ItemStack)stack).getDamageValue();
            int i = maxDamage - damageValue;
            i2 = Math.max(0, i);
        } else {
            i2 = Integer.MAX_VALUE;
        }

        return i2;
    }

    public static int findBestToolSlotImpl(Object player, Object state) {
        Object obj = player;
        Object obj2 = state;
        Block ancientDebris = Blocks.ANCIENT_DEBRIS;
        boolean flag = ((BlockState)state).is(ancientDebris);
        int i = -1;
        double d = 0.0;
        int selectedSlot = ((LocalPlayer)player).getInventory().getSelectedSlot();
        int i2 = 36 + selectedSlot;

        for (int i3 = 9; i3 < 45; i3++) {
            ItemStack item = ((LocalPlayer)obj).inventoryMenu.getSlot(i3).getItem();
            boolean empty = item.isEmpty();
            if (!empty && (!flag || isUsableDebrisPickaxe(item)) && (!item.isDamageableItem() || remainingDurability(item) > 30)) {
                double destroySpeed = item.getDestroySpeed((BlockState)obj2);
                int i4 = destroySpeed != 1.0 ? (!Double.isNaN(destroySpeed) && !Double.isNaN(1.0) ? Double.compare(destroySpeed, 1.0) : 1) : 0;
                if (i4 > 0) {
                    int obj3 = 0;

                    for (Object obj4 : item.getEnchantments().entrySet()) {
                        Entry obj5 = (Entry)obj4;
                        Object key = obj5.getKey();
                        Holder holder = (Holder)key;
                        ResourceKey efficiency = Enchantments.EFFICIENCY;
                        if (holder.is(efficiency)) {
                            int intValue = obj5.getIntValue();
                            obj3 = Math.max(obj3, intValue);
                        }
                    }

                    double obj6 = obj3 * obj3;
                    double d2 = destroySpeed + obj6 + 1.0;
                    boolean correctToolForDrops = item.isCorrectToolForDrops((BlockState)obj2);
                    double d3;
                    if (correctToolForDrops) {
                        d3 = 1000.0;
                    } else {
                        d3 = 0.0;
                    }

                    double obj7 = d2 + d3;
                    double d4;
                    if (i3 == i2) {
                        d4 = 0.5;
                    } else {
                        d4 = 0.0;
                    }

                    double obj8 = obj7 + d4;
                    int i5 = obj8 != d ? (!Double.isNaN(obj8) && !Double.isNaN(d) ? Double.compare(obj8, d) : -1) : 0;
                    if (i5 > 0) {
                        d = obj8;
                        i = i3;
                    }
                }
            }
        }

        return i;
    }

    public static boolean hasSpareInventoryCapacityImpl(Object player) {
        int obj = countEmptySlots(((LocalPlayer)player).inventoryMenu, 9, 45);
        return obj >= 4;
    }

    public static StyledContentConsumer makeReturn267(StringBuilder sb) {
        return (_p0, _p1) -> AncientMiningRules.readValue522(sb, _p0, _p1);
    }

    public static Optional readValue522(StringBuilder sb, Style style, String str) {
        return lmb_plain_name_0(sb, style, str);
    }

}
