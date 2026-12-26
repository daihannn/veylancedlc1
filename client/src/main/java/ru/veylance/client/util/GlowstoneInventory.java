package ru.veylance.client.util;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ItemLore;

public final class GlowstoneInventory {
    public static final int count882 = 64;
    public static final int count883 = 9;
    public static final int count884 = 45;
    private static final Object state353;

    private GlowstoneInventory() {
    }

    public static boolean check165(ItemStack stack) {
        return runStep181(stack);
    }

    public static int computeIndex127(AbstractContainerMenu var0_arg, int i, int i2) {
        Object obj = var0_arg;
        Object obj2 = obj;
        int i3 = i;
        int i4 = i2;
        int i5 = 0;

        while (i3 < i4) {
            ItemStack item = ((AbstractContainerMenu)obj2).getSlot(i3).getItem();
            if (runStep181(item)) {
                int count = item.getCount();
                i5 += count;
            }

            i3++;
        }

        return i5;
        }

    public static boolean check163(ItemStack stack) {
        return runStep71(stack);
    }

    public static int computeIndex123(AbstractContainerMenu var0_arg, int i, int i2) {
        Object obj = var0_arg;
        Object obj2 = obj;
        int i3 = i;
        int i4 = i2;
        int i5 = 0;

        while (i3 < i4) {
            ItemStack item = ((AbstractContainerMenu)obj2).getSlot(i3).getItem();
            if (runStep71(item)) {
                int count = item.getCount();
                i5 += count;
            }

            i3++;
        }

        return i5;
        }

    public static boolean check164(int i, boolean flag, int i2) {
        boolean obj = flag;
        return !obj && i <= i2;
        }

    public static boolean junk(ItemStack stack) {
        return junkImpl(stack);
    }

    public static int computeIndex126(AbstractContainerMenu var0_arg, int i, int i2) {
        Object obj = var0_arg;
        Object obj2 = obj;
        int i3 = i;

        for (int i4 = i2; i3 < i4; i3++) {
            if (junkImpl(((AbstractContainerMenu)obj2).getSlot(i3).getItem())) {
                return i3;
            }
        }

        return -1;
        }

    public static int computeIndex122(AbstractContainerMenu var0_arg, int i, int i2) {
        Object obj = var0_arg;
        Object obj2 = obj;
        int i3 = i;

        for (int i4 = i2; i3 < i4; i3++) {
            if (((AbstractContainerMenu)obj2).getSlot(i3).getItem().isEmpty()) {
                return i3;
            }
        }

        return -1;
        }

    public static boolean check167(ItemStack stack) {
        return runStep379(stack);
    }

    public static int computeIndex128(ItemStack stack) {
        return runStep327(stack);
    }

    public static int remaining(int i, int i2) {
        return remainingImpl(i, i2);
    }

    public static boolean check166(ItemStack stack, int i) {
        return runStep220(stack, i);
    }

    public static boolean fresh(int i, int i2) {
        return freshImpl(i, i2);
    }

    public static boolean check169(ItemStack var0_arg, int i) {
        Object obj = var0_arg;
        Item elytra = Items.ELYTRA;
        return ((ItemStack)obj).is(elytra) && !runStep220(obj, i);
        }

    public static int computeIndex124(AbstractContainerMenu var0_arg, int i, int i2) {
        Object obj = var0_arg;
        Object obj2 = obj;
        int i3 = i;
        int i4 = i2;
        int i5 = 0;

        while (i3 < i4) {
            ItemStack item = ((AbstractContainerMenu)obj2).getSlot(i3).getItem();
            if (runStep379(item)) {
                int count = item.getCount();
                i5 += count;
            }

            i3++;
        }

        return i5;
        }

    public static boolean check168(AbstractContainerMenu var0_arg, int i, int i2) {
        Object obj = var0_arg;
        Object obj2 = obj;
        int i3 = i;
        int i4 = i2;

        while (true) {
            if (i3 >= i4) {
                return false;
            }

            ItemStack item = ((AbstractContainerMenu)obj2).getSlot(i3).getItem();
            if (item.isEmpty()) {
                break;
            }

            Item glowstoneDust = Items.GLOWSTONE_DUST;
            if (item.is(glowstoneDust)) {
                int count = item.getCount();
                int maxStackSize = item.getMaxStackSize();
                if (count < maxStackSize) {
                    break;
                }
            }

            i3++;
        }

        return true;
        }

    public static boolean check162(int i, int i2) {
        if (i2 <= 0) {
            return false;
        }

        int obj = i2 * 64;
        return i >= obj;
        }

    public static List resolveList24(Collection var0_arg) {
        Object obj = var0_arg;
        HashSet set = new HashSet((Collection)obj);
        ArrayList list = new ArrayList();
        ArrayDeque arrayDeque = new ArrayDeque();

        while (!set.isEmpty()) {
            Object obj2 = set.iterator().next();
            BlockPos pos = (BlockPos)obj2;
            set.remove(pos);
            arrayDeque.add(pos);
            ArrayList list2 = new ArrayList();

            while (!arrayDeque.isEmpty()) {
                Object obj3 = arrayDeque.poll();
                BlockPos pos2 = (BlockPos)obj3;
                list2.add(pos2);

                for (int i = -1; i <= 1; i++) {
                    for (int i2 = -1; i2 <= 1; i2++) {
                        for (int i3 = -1; i3 <= 1; i3++) {
                            if (i != 0 || i2 != 0 || i3 != 0) {
                                BlockPos obj4 = pos2.offset(i, i2, i3);
                                if (set.remove(obj4)) {
                                    arrayDeque.add(obj4);
                                }
                            }
                        }
                    }
                }
            }

            list.add(list2);
        }

        return (List)(list);
        }

    public static double compute174(double d, int i) {
        double obj = Math.min(i, 30);
        double d2 = 2.0 * obj;
        return d - d2;
        }

    public static double compute176(double d, double d2) {
        double obj = Math.abs(Math.toDegrees(d - d2)) % 360.0;
        int i = obj != 180.0 ? (!Double.isNaN(obj) && !Double.isNaN(180.0) ? Double.compare(obj, 180.0) : -1) : 0;
        if (i > 0) {
            obj = 360.0 - obj;
        }

        return obj;
        }

    public static int computeIndex125(double d, int i) {
        double obj = Math.PI * 2;
        double d2 = i;
        double d3 = obj / d2;
        return Math.floorMod((int)Math.round(d / d3), i);
        }

    public static double compute175(double d, double d2, boolean flag, boolean flag2) {
        boolean obj = flag;
        boolean flag3 = flag2;
        double d3 = Math.abs(d2);
        double d4 = Math.min(180.0, d3);
        double d5 = 0.5 * d4;
        double d6 = d + d5;
        if (obj) {
            d6 -= 400.0;
        }

        if (flag3) {
            d6 += 600.0;
        }

        return d6;
        }

    public static boolean freshImpl(int i, int i2) {
        return i > i2;
    }

    public static boolean junkImpl(Object obj) {
        if (((ItemStack)obj).isEmpty()) {
            return false;
        }

        Object obj2 = state353;
        Item item = ((ItemStack)obj).getItem();
        if (!((Set)obj2).contains(item)) {
            return false;
        }

        DataComponentType customName = DataComponents.CUSTOM_NAME;
        if (((ItemStack)obj).has(customName)) {
            return false;
        }

        DataComponentType customData = DataComponents.CUSTOM_DATA;
        if (((ItemStack)obj).has(customData)) {
            return false;
        }

        DataComponentType lore = DataComponents.LORE;
        ItemLore empty = ItemLore.EMPTY;
        Object orDefault = ((ItemStack)obj).getOrDefault(lore, empty);
        return ((ItemLore)orDefault).lines().isEmpty();
    }

    public static int remainingImpl(int i, int i2) {
        int obj = i - i2;
        return Math.max(0, obj);
    }

    public static boolean runStep71(Object obj) {
        Item potion = Items.POTION;
        if (!((ItemStack)obj).is(potion)) {
            return false;
        }

        DataComponentType potionContents = DataComponents.POTION_CONTENTS;
        PotionContents empty = PotionContents.EMPTY;
        Object orDefault = ((ItemStack)obj).getOrDefault(potionContents, empty);

        for (Object obj2 : ((PotionContents)orDefault).getAllEffects()) {
            Holder effect = ((MobEffectInstance)obj2).getEffect();
            Holder fireResistance = MobEffects.FIRE_RESISTANCE;
            boolean flag = effect.equals(fireResistance);
            if (flag) {
                return true;
            }
        }

        return false;
    }

    public static boolean runStep181(Object obj) {
        Item feather = Items.FEATHER;
        if (!((ItemStack)obj).is(feather)) {
            return false;
        }

        if (WardenModifierTimers.is_modifier((ItemStack)obj)) {
            return true;
        }

        DataComponentType lore = DataComponents.LORE;
        ItemLore empty = ItemLore.EMPTY;
        Object orDefault = ((ItemStack)obj).getOrDefault(lore, empty);
        return !((ItemLore)orDefault).lines().isEmpty();
    }

    public static boolean runStep220(Object obj, int i) {
        Item elytra = Items.ELYTRA;
        return ((ItemStack)obj).is(elytra) && !((ItemStack)obj).nextDamageWillBreak() && freshImpl(runStep327(obj), i);
    }

    public static boolean runStep379(Object obj) {
        Item glowstoneDust = Items.GLOWSTONE_DUST;
        if (((ItemStack)obj).is(glowstoneDust)) {
            return true;
        }

        Item glowstone = Items.GLOWSTONE;
        return ((ItemStack)obj).is(glowstone);
    }

    public static int runStep327(Object obj) {
        boolean damageableItem = ((ItemStack)obj).isDamageableItem();
        int i;
        if (damageableItem) {
            int maxDamage = ((ItemStack)obj).getMaxDamage();
            int damageValue = ((ItemStack)obj).getDamageValue();
            i = remainingImpl(maxDamage, damageValue);
        } else {
            i = Integer.MAX_VALUE;
        }

        return i;
    }

    public static int calcNum33(Object obj) {
        return computeIndex124(((LocalPlayer)obj).inventoryMenu, 9, 45);
    }

    static {
        Item[] obj = new Item[48];
        Item netherBrick = Items.NETHER_BRICK;
        obj[0] = netherBrick;
        Item netherBricks = Items.NETHER_BRICKS;
        obj[1] = netherBricks;
        Item crackedNetherBricks = Items.CRACKED_NETHER_BRICKS;
        obj[2] = crackedNetherBricks;
        Item chiseledNetherBricks = Items.CHISELED_NETHER_BRICKS;
        obj[3] = chiseledNetherBricks;
        Item netherBrickStairs = Items.NETHER_BRICK_STAIRS;
        obj[4] = netherBrickStairs;
        Item netherBrickSlab = Items.NETHER_BRICK_SLAB;
        obj[5] = netherBrickSlab;
        Item netherBrickFence = Items.NETHER_BRICK_FENCE;
        obj[6] = netherBrickFence;
        Item netherBrickWall = Items.NETHER_BRICK_WALL;
        obj[7] = netherBrickWall;
        Item redNetherBricks = Items.RED_NETHER_BRICKS;
        obj[8] = redNetherBricks;
        Item redNetherBrickStairs = Items.RED_NETHER_BRICK_STAIRS;
        obj[9] = redNetherBrickStairs;
        Item redNetherBrickSlab = Items.RED_NETHER_BRICK_SLAB;
        obj[10] = redNetherBrickSlab;
        Item redNetherBrickWall = Items.RED_NETHER_BRICK_WALL;
        obj[11] = redNetherBrickWall;
        Item netherrack = Items.NETHERRACK;
        obj[12] = netherrack;
        Item blackstone = Items.BLACKSTONE;
        obj[13] = blackstone;
        Item polishedBlackstone = Items.POLISHED_BLACKSTONE;
        obj[14] = polishedBlackstone;
        Item polishedBlackstoneBricks = Items.POLISHED_BLACKSTONE_BRICKS;
        obj[15] = polishedBlackstoneBricks;
        Item crackedPolishedBlackstoneBricks = Items.CRACKED_POLISHED_BLACKSTONE_BRICKS;
        obj[16] = crackedPolishedBlackstoneBricks;
        Item basalt = Items.BASALT;
        obj[17] = basalt;
        Item smoothBasalt = Items.SMOOTH_BASALT;
        obj[18] = smoothBasalt;
        Item polishedBasalt = Items.POLISHED_BASALT;
        obj[19] = polishedBasalt;
        Item soulSand = Items.SOUL_SAND;
        obj[20] = soulSand;
        Item soulSoil = Items.SOUL_SOIL;
        obj[21] = soulSoil;
        Item magmaBlock = Items.MAGMA_BLOCK;
        obj[22] = magmaBlock;
        Item gravel = Items.GRAVEL;
        obj[23] = gravel;
        Item cobblestone = Items.COBBLESTONE;
        obj[24] = cobblestone;
        Item netherQuartzOre = Items.NETHER_QUARTZ_ORE;
        obj[25] = netherQuartzOre;
        Item netherGoldOre = Items.NETHER_GOLD_ORE;
        obj[26] = netherGoldOre;
        Item crimsonNylium = Items.CRIMSON_NYLIUM;
        obj[27] = crimsonNylium;
        Item warpedNylium = Items.WARPED_NYLIUM;
        obj[28] = warpedNylium;
        Item crimsonStem = Items.CRIMSON_STEM;
        obj[29] = crimsonStem;
        Item warpedStem = Items.WARPED_STEM;
        obj[30] = warpedStem;
        Item crimsonFungus = Items.CRIMSON_FUNGUS;
        obj[31] = crimsonFungus;
        Item warpedFungus = Items.WARPED_FUNGUS;
        obj[32] = warpedFungus;
        Item crimsonRoots = Items.CRIMSON_ROOTS;
        obj[33] = crimsonRoots;
        Item warpedRoots = Items.WARPED_ROOTS;
        obj[34] = warpedRoots;
        Item netherSprouts = Items.NETHER_SPROUTS;
        obj[35] = netherSprouts;
        Item weepingVines = Items.WEEPING_VINES;
        obj[36] = weepingVines;
        Item twistingVines = Items.TWISTING_VINES;
        obj[37] = twistingVines;
        Item netherWartBlock = Items.NETHER_WART_BLOCK;
        obj[38] = netherWartBlock;
        Item warpedWartBlock = Items.WARPED_WART_BLOCK;
        obj[39] = warpedWartBlock;
        Item shroomlight = Items.SHROOMLIGHT;
        obj[40] = shroomlight;
        Item redMushroom = Items.RED_MUSHROOM;
        obj[41] = redMushroom;
        Item brownMushroom = Items.BROWN_MUSHROOM;
        obj[42] = brownMushroom;
        Item rottenFlesh = Items.ROTTEN_FLESH;
        obj[43] = rottenFlesh;
        Item bone = Items.BONE;
        obj[44] = bone;
        Item arrow = Items.ARROW;
        obj[45] = arrow;
        Item string = Items.STRING;
        obj[46] = string;
        Item glassBottle = Items.GLASS_BOTTLE;
        obj[47] = glassBottle;
        Set set = Set.of(obj);
        state353 = set;
    }
}
