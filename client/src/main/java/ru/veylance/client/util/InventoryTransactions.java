package ru.veylance.client.util;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleRegistry;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.HashedStack;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.BundleContents.Mutable;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class InventoryTransactions {
    private InventoryTransactions() {
    }

    public static boolean run(Minecraft mc, Runnable task) {
        return runImpl(mc, task);
    }

    public static void click(Minecraft mc, int i, int i2, ContainerInput containerInput) {
        clickImpl(mc, i, i2, containerInput);
    }

    public static int toMenuSlot(int inventorySlot) {
        return toMenuSlotImpl(inventorySlot);
    }

    public static InventoryTransactions.Taken takeFrom(Minecraft var0_arg, Predicate var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = resolveObject118(obj);
        if (obj3 == null) {
            return null;
        }

        Object obj4 = resolveObject586(obj3, obj2);
        if (((List)obj4).isEmpty()) {
            return null;
        }

        Object obj5 = resolveObject623(obj, obj3, obj4);
        if (obj5 != null) {
            return (InventoryTransactions.Taken)(obj5);
        }

        Object obj6 = resolveObject51(obj, obj3, obj4, obj2);
        if (obj6 != null) {
            return (InventoryTransactions.Taken)(obj6);
        }

        Object obj7 = resolveObject245(obj, obj3, obj4, obj2);
        if (obj7 != null) {
            return (InventoryTransactions.Taken)(obj7);
        }

        Object obj8 = resolveObject458(obj, obj3, obj4);
        if (obj8 != null) {
            return (InventoryTransactions.Taken)(obj8);
        }

        Object obj9 = resolveObject123(obj, obj3, obj4, obj2);
        return (InventoryTransactions.Taken)(obj9 != null ? obj9 : resolveObject676(obj, obj3, obj4));
        }

    public static boolean requestResync(Minecraft var0_arg) {
        Object obj = var0_arg;
        Object obj2 = resolveObject118(obj);
        if (obj2 != null && ((LocalPlayer)obj2).inventoryMenu.getCarried().isEmpty()) {
            int obj3 = ((LocalPlayer)obj2).inventoryMenu.getStateId() + 7919;
            ContainerInput pickup = ContainerInput.PICKUP;
            Int2ObjectMap int2ObjectMap = Int2ObjectMaps.emptyMap();
            HashedStack empty = HashedStack.EMPTY;
            ServerboundContainerClickPacket serverboundContainerClickPacket = new ServerboundContainerClickPacket(
                0, obj3, (short)0, (byte)0, pickup, int2ObjectMap, empty
            );
            Runnable task = resolveRunnable148((LocalPlayer)obj2, serverboundContainerClickPacket);
            return runImpl(obj, task);
        } else {
            return false;
        }
        }

    public static InventoryTransactions.GridTake takeIntoGrid(Minecraft var0_arg, Predicate var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = resolveObject118(obj);
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        if (obj3 == null) {
            return null;
        }

        if (inventoryMoveModule != null && InventoryMoveModule.runStep384(inventoryMoveModule)) {
            return null;
        }

        Object obj4 = resolveObject586(obj3, obj2);
        if (((List)obj4).isEmpty()) {
            return null;
        }

        Object first = ((List)obj4).getFirst();
        InventoryTransactions.BundledStack bundledStack = (InventoryTransactions.BundledStack)first;
        ArrayList list = new ArrayList();

        for (int i = 1; i < 5; i++) {
            if (((LocalPlayer)obj3).inventoryMenu.getSlot(i).getItem().isEmpty()) {
                Integer obj5 = i;
                list.add(obj5);
            }
        }

        int count = ((ItemStack)InventoryTransactions.BundledStack.stackImpl(bundledStack)).getCount();
        boolean flag = count == 1;
        if (!list.isEmpty()) {
            if (!flag && list.size() < 2) {
                return null;
            }

            int obj6;
            label56: {
                Inventory inventory = ((LocalPlayer)obj3).getInventory();
                obj6 = inventory.getSelectedSlot();
                int toMenuSlotResult = toMenuSlotImpl(obj6);
                int slotResult = InventoryTransactions.BundledStack.slotImpl(bundledStack);
                if (toMenuSlotResult != slotResult) {
                    int count2 = inventory.getItem(obj6).getCount();
                    int maxStackSize = inventory.getItem(obj6).getMaxStackSize();
                    if (count2 <= maxStackSize) {
                        break label56;
                    }
                }

                int slotResult2 = InventoryTransactions.BundledStack.slotImpl(bundledStack);
                obj6 = calcNum14(obj3, slotResult2, -1);
            }

            if (obj6 < 0) {
                return null;
            }

            Object first2 = list.getFirst();
            int i2 = (Integer)first2;
            int slotResult3 = InventoryTransactions.BundledStack.slotImpl(bundledStack);
            int indexResult = InventoryTransactions.BundledStack.indexImpl(bundledStack);
            execStep733(obj, obj3, slotResult3, indexResult);
            ContainerInput pickup = ContainerInput.PICKUP;
            clickImpl(obj, i2, 1, pickup);
            if (!((LocalPlayer)obj3).inventoryMenu.getCarried().isEmpty()) {
                Object obj7 = list.get(1);
                int i3 = (Integer)obj7;
                ContainerInput pickup2 = ContainerInput.PICKUP;
                clickImpl(obj, i3, 0, pickup2);
            }

            if (!((LocalPlayer)obj3).inventoryMenu.getCarried().isEmpty()) {
                int slotResult4 = InventoryTransactions.BundledStack.slotImpl(bundledStack);
                ContainerInput pickup3 = ContainerInput.PICKUP;
                clickImpl(obj, slotResult4, 0, pickup3);
            }

            ContainerInput swap = ContainerInput.SWAP;
            clickImpl(obj, i2, obj6, swap);
            int slotResult5 = InventoryTransactions.BundledStack.slotImpl(bundledStack);
            return (InventoryTransactions.GridTake)(new InventoryTransactions.GridTake(slotResult5, obj6, i2));
        } else {
            return null;
        }
        }

    public static void finishGrid(Minecraft var0_arg, InventoryTransactions.GridTake var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && ((Minecraft)obj).gameMode != null) {
            int craftResult = InventoryTransactions.GridTake.craftImpl(obj2);
            int hotbarResult = InventoryTransactions.GridTake.hotbarImpl(obj2);
            ContainerInput swap = ContainerInput.SWAP;
            clickImpl(obj, craftResult, hotbarResult, swap);
            ClientPacketListener connection = player.connection;
            ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(0);
            connection.send(serverboundContainerClosePacket);
        }
        }

    public static void requestResyncDirect(Minecraft var0_arg) {
        Object obj = var0_arg;
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null) {
            ClientPacketListener connection = player.connection;
            int i = player.inventoryMenu.getStateId() + 7919;
            ContainerInput pickup = ContainerInput.PICKUP;
            Int2ObjectMap int2ObjectMap = Int2ObjectMaps.emptyMap();
            HashedStack empty = HashedStack.EMPTY;
            ServerboundContainerClickPacket serverboundContainerClickPacket = new ServerboundContainerClickPacket(
                0, i, (short)0, (byte)0, pickup, int2ObjectMap, empty
            );
            connection.send(serverboundContainerClickPacket);
        }
        }

    public static boolean restoreFromBundle(Minecraft var0_arg, InventoryTransactions.Taken var1_arg, Predicate var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        if (!InventoryTransactions.Taken.needsRestoreImpl(obj2)) {
            return true;
        }

        Object obj4 = resolveObject118(obj);
        if (obj4 == null) {
            return false;
        }

        int slotResult = InventoryTransactions.Taken.slotImpl(obj2);
        InventoryTransactions.Taken.bundleImpl(obj2);
        ItemStack item = ((LocalPlayer)obj4).getInventory().getItem(slotResult);
        if (!item.isEmpty() && !((Predicate)obj3).test(item)) {
            return true;
        }

        boolean obj5;
        label40: {
            if (InventoryTransactions.Taken.swapMenuSlotImpl(obj2) >= 0) {
                InventoryMenu inventoryMenu = ((LocalPlayer)obj4).inventoryMenu;
                int swapMenuSlotResult = InventoryTransactions.Taken.swapMenuSlotImpl(obj2);
                ItemStack item2 = inventoryMenu.getSlot(swapMenuSlotResult).getItem();
                Object swappedHotbarResult = InventoryTransactions.Taken.swappedHotbarImpl(obj2);
                if (ItemStack.matches(item2, (ItemStack)swappedHotbarResult)) {
                    obj5 = true;
                    break label40;
                }
            }

            obj5 = false;
        }

        int obj6 = ((InventoryTransactions.ParkingKind)InventoryTransactions.Taken.kindImpl(obj2)).ordinal();

        return switch (obj6) {
            case 0 -> true;
            case 1 -> evalCheck328(obj, obj4, obj2, item, obj5);
            case 2 -> evalCheck295(obj, obj4, obj2, item, obj5);
            case 3 -> evalCheck133(obj, obj4, obj2, item, obj5);
            default -> {
                throw Exceptions.rethrow(new MatchException((String)null, (Throwable)null));
            }
        };

        }

    public static boolean equipFromBundle(Minecraft var0_arg, int i, ToIntFunction var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        Object obj3 = obj2;
        Object obj4 = resolveObject118(obj);
        if (obj4 == null) {
            return false;
        }

        Slot slot = ((LocalPlayer)obj4).inventoryMenu.getSlot(i);
        if (!slot.mayPickup((Player)obj4)) {
            return false;
        }

        ItemStack item = slot.getItem();
        InventoryTransactions.BundledStack bundledStack = null;
        int i2 = -1;

        for (Object obj5 : (List)InventoryTransactions.BundledStack.resolveObject508(obj4)) {
            InventoryTransactions.BundledStack obj6 = (InventoryTransactions.BundledStack)obj5;
            Object stackResult = InventoryTransactions.BundledStack.stackImpl(obj6);
            int i3 = ((ToIntFunction)obj3).applyAsInt(stackResult);
            if (i3 > i2) {
                Object stackResult2 = InventoryTransactions.BundledStack.stackImpl(obj6);
                if (!ItemStack.isSameItemSameComponents(item, (ItemStack)stackResult2)) {
                    Object stackResult3 = InventoryTransactions.BundledStack.stackImpl(obj6);
                    if (slot.mayPlace((ItemStack)stackResult3)) {
                        int count = ((ItemStack)InventoryTransactions.BundledStack.stackImpl(obj6)).getCount();
                        Object stackResult4 = InventoryTransactions.BundledStack.stackImpl(obj6);
                        int maxStackSize = slot.getMaxStackSize((ItemStack)stackResult4);
                        if (count <= maxStackSize && (item.isEmpty() || evalCheck262(resolveObject561(obj4, obj6), item))) {
                            bundledStack = obj6;
                            i2 = i3;
                        }
                    }
                }
            }
        }

        if (bundledStack == null) {
            return false;
        }

        Runnable obj7 = resolveRunnable6((Minecraft)obj, (LocalPlayer)obj4, bundledStack, i, item);
        return runImpl(obj, obj7);
        }

    private static void lmb_equipFromBundle_0(Minecraft var0_arg, LocalPlayer var1_arg, InventoryTransactions.BundledStack var2_arg, int i, ItemStack var4_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var4_arg;
        int slotResult = InventoryTransactions.BundledStack.slotImpl(obj3);
        int indexResult = InventoryTransactions.BundledStack.indexImpl(obj3);
        execStep733(obj, obj2, slotResult, indexResult);
        ContainerInput pickup = ContainerInput.PICKUP;
        clickImpl(obj, i, 0, pickup);
        if (!((ItemStack)obj4).isEmpty()) {
            int slotResult2 = InventoryTransactions.BundledStack.slotImpl(obj3);
            ContainerInput pickup2 = ContainerInput.PICKUP;
            clickImpl(obj, slotResult2, 0, pickup2);
        }
        }

    private static void lmb_restoreNestedBundle_0(boolean flag, Minecraft var1_arg, int i, int i2, LocalPlayer var4_arg, int i3, InventoryTransactions.Taken var6_arg, boolean flag2) {
        Object obj = var1_arg;
        Object obj2 = var4_arg;
        Object obj3 = var6_arg;
        boolean flag3 = flag;
        boolean flag4 = flag2;
        if (flag3) {
            int toMenuSlotResult = toMenuSlotImpl(i);
            ContainerInput pickup = ContainerInput.PICKUP;
            clickImpl(obj, toMenuSlotResult, 0, pickup);
            ContainerInput pickup2 = ContainerInput.PICKUP;
            clickImpl(obj, i2, 0, pickup2);
        }

        ItemStack item = ((LocalPlayer)obj2).inventoryMenu.getSlot(i3).getItem();
        DataComponentType bundleContents = DataComponents.BUNDLE_CONTENTS;
        Object obj4 = item.get(bundleContents);
        BundleContents bundleContents2 = (BundleContents)obj4;
        int i4;
        if (bundleContents2 == null) {
            i4 = -1;
        } else {
            Object parkedResult = InventoryTransactions.Taken.parkedImpl(obj3);
            i4 = calcNum113(bundleContents2, parkedResult, 1);
        }

        if (i4 >= 0) {
            execStep733(obj, obj2, i3, i4);
            int toMenuSlotResult2 = toMenuSlotImpl(i);
            ContainerInput pickup3 = ContainerInput.PICKUP;
            clickImpl(obj, toMenuSlotResult2, 0, pickup3);
            if (flag4) {
                int swapMenuSlotResult = InventoryTransactions.Taken.swapMenuSlotImpl(obj3);
                ContainerInput swap = ContainerInput.SWAP;
                clickImpl(obj, swapMenuSlotResult, i, swap);
            }
        }
        }

    private static void lmb_restoreFromBundles_0(Minecraft var0_arg, LocalPlayer var1_arg, List var2_arg, int[] var3_arg, int i, int i2, boolean flag, InventoryTransactions.Taken var7_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = var7_arg;
        Object obj6 = obj;
        Object obj7 = obj2;
        Object obj8 = obj3;
        Object obj9 = obj4;
        int i3 = i;
        boolean flag2 = flag;
        Object first = ((List)obj3).getFirst();
        int bundleMenuSlotResult = InventoryTransactions.ParkedPart.bundleMenuSlotImpl((InventoryTransactions.ParkedPart)first);
        int i4 = ((int[])obj4)[0];
        execStep733(obj, obj2, bundleMenuSlotResult, i4);
        int toMenuSlotResult = toMenuSlotImpl(i);
        ContainerInput pickup = ContainerInput.PICKUP;
        clickImpl(obj, toMenuSlotResult, 0, pickup);
        if (!((LocalPlayer)obj2).inventoryMenu.getCarried().isEmpty()) {
            ContainerInput pickup2 = ContainerInput.PICKUP;
            clickImpl(obj, i2, 0, pickup2);
        }

        int obj10 = 1;

        while (true) {
            int obj11 = ((List)obj8).size();
            if (obj10 >= obj11) {
                if (flag2) {
                    int swapMenuSlotResult = InventoryTransactions.Taken.swapMenuSlotImpl(obj5);
                    ContainerInput swap = ContainerInput.SWAP;
                    clickImpl(obj6, swapMenuSlotResult, i3, swap);
                }

                return;
            }

            Object obj12 = ((List)obj8).get(obj10);
            int bundleMenuSlotResult2 = InventoryTransactions.ParkedPart.bundleMenuSlotImpl((InventoryTransactions.ParkedPart)obj12);
            int i5 = ((int[])obj9)[obj10];
            execStep733(obj6, obj7, bundleMenuSlotResult2, i5);
            int toMenuSlotResult2 = toMenuSlotImpl(i3);
            ContainerInput pickup3 = ContainerInput.PICKUP;
            clickImpl(obj6, toMenuSlotResult2, 0, pickup3);
            obj10++;
        }
        }

    private static void lmb_restoreFromSlot_0(boolean flag, Minecraft var1_arg, int i, int i2, int i3, boolean flag2, InventoryTransactions.Taken var6_arg) {
        Object obj = var1_arg;
        Object obj2 = var6_arg;
        boolean flag3 = flag;
        boolean flag4 = flag2;
        if (flag3) {
            int toMenuSlotResult = toMenuSlotImpl(i);
            ContainerInput pickup = ContainerInput.PICKUP;
            clickImpl(obj, toMenuSlotResult, 0, pickup);
            ContainerInput pickup2 = ContainerInput.PICKUP;
            clickImpl(obj, i2, 0, pickup2);
        }

        ContainerInput swap = ContainerInput.SWAP;
        clickImpl(obj, i3, i, swap);
        if (flag4) {
            int swapMenuSlotResult = InventoryTransactions.Taken.swapMenuSlotImpl(obj2);
            ContainerInput swap2 = ContainerInput.SWAP;
            clickImpl(obj, swapMenuSlotResult, i, swap2);
        }
        }

    private static void lmb_takeByMergingStacks_2(Minecraft var0_arg, int i, int i2, int i3, LocalPlayer var4_arg, InventoryTransactions.BundledStack var5_arg) {
        Object obj = var0_arg;
        Object obj2 = var4_arg;
        Object obj3 = var5_arg;
        ContainerInput pickup = ContainerInput.PICKUP;
        clickImpl(obj, i, 0, pickup);
        ContainerInput pickup2 = ContainerInput.PICKUP;
        clickImpl(obj, i2, 0, pickup2);
        ContainerInput swap = ContainerInput.SWAP;
        clickImpl(obj, i, i3, swap);
        int slotResult = InventoryTransactions.BundledStack.slotImpl(obj3);
        int indexResult = InventoryTransactions.BundledStack.indexImpl(obj3);
        execStep733(obj, obj2, slotResult, indexResult);
        int toMenuSlotResult = toMenuSlotImpl(i3);
        ContainerInput pickup3 = ContainerInput.PICKUP;
        clickImpl(obj, toMenuSlotResult, 0, pickup3);
        }

    private static void lmb_takeByMergingStacks_1(Minecraft var0_arg, int i, int i2, LocalPlayer var3_arg, InventoryTransactions.BundledStack var4_arg) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        Object obj3 = var4_arg;
        ContainerInput pickup = ContainerInput.PICKUP;
        clickImpl(obj, i, 0, pickup);
        ContainerInput pickup2 = ContainerInput.PICKUP;
        clickImpl(obj, i2, 0, pickup2);
        int slotResult = InventoryTransactions.BundledStack.slotImpl(obj3);
        int indexResult = InventoryTransactions.BundledStack.indexImpl(obj3);
        execStep733(obj, obj2, slotResult, indexResult);
        ContainerInput pickup3 = ContainerInput.PICKUP;
        clickImpl(obj, i, 0, pickup3);
        }

    private static void lmb_takeByMergingStacks_0(Minecraft var0_arg, int i, int i2, LocalPlayer var3_arg, InventoryTransactions.BundledStack var4_arg) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        Object obj3 = var4_arg;
        ContainerInput pickup = ContainerInput.PICKUP;
        clickImpl(obj, i, 0, pickup);
        ContainerInput pickup2 = ContainerInput.PICKUP;
        clickImpl(obj, i2, 0, pickup2);
        int slotResult = InventoryTransactions.BundledStack.slotImpl(obj3);
        int indexResult = InventoryTransactions.BundledStack.indexImpl(obj3);
        execStep733(obj, obj2, slotResult, indexResult);
        ContainerInput pickup3 = ContainerInput.PICKUP;
        clickImpl(obj, i, 0, pickup3);
        }

    private static void lmb_takeByParkingInArmor_0(int i, Minecraft var1_arg, int i2, int i3, LocalPlayer var4_arg, InventoryTransactions.BundledStack var5_arg) {
        Object obj = var1_arg;
        Object obj2 = var4_arg;
        Object obj3 = var5_arg;
        if (i >= 0) {
            ContainerInput swap = ContainerInput.SWAP;
            clickImpl(obj, i, i2, swap);
        }

        ContainerInput swap2 = ContainerInput.SWAP;
        clickImpl(obj, i3, i2, swap2);
        int slotResult = InventoryTransactions.BundledStack.slotImpl(obj3);
        int indexResult = InventoryTransactions.BundledStack.indexImpl(obj3);
        execStep733(obj, obj2, slotResult, indexResult);
        int toMenuSlotResult = toMenuSlotImpl(i2);
        ContainerInput pickup = ContainerInput.PICKUP;
        clickImpl(obj, toMenuSlotResult, 0, pickup);
        }

    private static void lmb_takeByNestingBundle_0(int i, Minecraft var1_arg, int i2, int i3, LocalPlayer var4_arg, InventoryTransactions.BundledStack var5_arg, int i4) {
        Object obj = var1_arg;
        Object obj2 = var4_arg;
        Object obj3 = var5_arg;
        if (i >= 0) {
            ContainerInput swap = ContainerInput.SWAP;
            clickImpl(obj, i, i2, swap);
        }

        ContainerInput pickup = ContainerInput.PICKUP;
        clickImpl(obj, i3, 0, pickup);
        int toMenuSlotResult = toMenuSlotImpl(i2);
        ContainerInput pickup2 = ContainerInput.PICKUP;
        clickImpl(obj, toMenuSlotResult, 0, pickup2);
        ContainerInput pickup3 = ContainerInput.PICKUP;
        clickImpl(obj, i3, 0, pickup3);
        int slotResult = InventoryTransactions.BundledStack.slotImpl(obj3);
        execStep733(obj, obj2, slotResult, i4);
        int toMenuSlotResult2 = toMenuSlotImpl(i2);
        ContainerInput pickup4 = ContainerInput.PICKUP;
        clickImpl(obj, toMenuSlotResult2, 0, pickup4);
        }

    private static void lmb_takeBySplittingAcrossBundles_0(int i, Minecraft var1_arg, int i2, LocalPlayer var3_arg, InventoryTransactions.BundledStack var4_arg, List var5_arg) {
        Object obj = var1_arg;
        Object obj2 = var3_arg;
        Object obj3 = var4_arg;
        Object obj4 = var5_arg;
        Object obj5 = obj;
        if (i >= 0) {
            ContainerInput swap = ContainerInput.SWAP;
            clickImpl(obj, i, i2, swap);
        }

        int slotResult = InventoryTransactions.BundledStack.slotImpl(obj3);
        int indexResult = InventoryTransactions.BundledStack.indexImpl(obj3);
        execStep733(obj, obj2, slotResult, indexResult);
        int toMenuSlotResult = toMenuSlotImpl(i2);
        ContainerInput pickup = ContainerInput.PICKUP;
        clickImpl(obj, toMenuSlotResult, 0, pickup);

        for (Object obj6 : (List)obj4) {
            int bundleMenuSlotResult = InventoryTransactions.ParkedPart.bundleMenuSlotImpl((InventoryTransactions.ParkedPart)obj6);
            ContainerInput pickup2 = ContainerInput.PICKUP;
            clickImpl(obj5, bundleMenuSlotResult, 0, pickup2);
        }
        }

    private static void lmb_takeByParkingInBundle_0(int i, Minecraft var1_arg, int i2, LocalPlayer var3_arg, InventoryTransactions.BundledStack var4_arg, int i3) {
        Object obj = var1_arg;
        Object obj2 = var3_arg;
        Object obj3 = var4_arg;
        if (i >= 0) {
            ContainerInput swap = ContainerInput.SWAP;
            clickImpl(obj, i, i2, swap);
        }

        int slotResult = InventoryTransactions.BundledStack.slotImpl(obj3);
        int indexResult = InventoryTransactions.BundledStack.indexImpl(obj3);
        execStep733(obj, obj2, slotResult, indexResult);
        int toMenuSlotResult = toMenuSlotImpl(i2);
        ContainerInput pickup = ContainerInput.PICKUP;
        clickImpl(obj, toMenuSlotResult, 0, pickup);
        ContainerInput pickup2 = ContainerInput.PICKUP;
        clickImpl(obj, i3, 0, pickup2);
        }

    private static void lmb_takeIntoEmptyOrOffhand_2(Minecraft var0_arg, LocalPlayer var1_arg, InventoryTransactions.BundledStack var2_arg, int i) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        int slotResult = InventoryTransactions.BundledStack.slotImpl(obj3);
        int indexResult = InventoryTransactions.BundledStack.indexImpl(obj3);
        execStep733(obj, obj2, slotResult, indexResult);
        int toMenuSlotResult = toMenuSlotImpl(i);
        ContainerInput pickup = ContainerInput.PICKUP;
        clickImpl(obj, toMenuSlotResult, 0, pickup);
        }

    private static void lmb_takeIntoEmptyOrOffhand_1(Minecraft var0_arg, int i, int i2, LocalPlayer var3_arg, InventoryTransactions.BundledStack var4_arg) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        Object obj3 = var4_arg;
        ContainerInput swap = ContainerInput.SWAP;
        clickImpl(obj, i, i2, swap);
        int slotResult = InventoryTransactions.BundledStack.slotImpl(obj3);
        int indexResult = InventoryTransactions.BundledStack.indexImpl(obj3);
        execStep733(obj, obj2, slotResult, indexResult);
        int toMenuSlotResult = toMenuSlotImpl(i2);
        ContainerInput pickup = ContainerInput.PICKUP;
        clickImpl(obj, toMenuSlotResult, 0, pickup);
        }

    private static void lmb_takeIntoEmptyOrOffhand_0(Minecraft var0_arg, LocalPlayer var1_arg, InventoryTransactions.BundledStack var2_arg, int i) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        int slotResult = InventoryTransactions.BundledStack.slotImpl(obj3);
        int indexResult = InventoryTransactions.BundledStack.indexImpl(obj3);
        execStep733(obj, obj2, slotResult, indexResult);
        int toMenuSlotResult = toMenuSlotImpl(i);
        ContainerInput pickup = ContainerInput.PICKUP;
        clickImpl(obj, toMenuSlotResult, 0, pickup);
        }

    private static void lmb_requestResync_0(LocalPlayer var0_arg, ServerboundContainerClickPacket var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        ((LocalPlayer)obj).connection.send((Packet<?>)obj2);
        }

    private static void lmb_run_0(Runnable var0_arg, Minecraft var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        ((Runnable)obj).run();
        execStep330(obj2);
        }

    private static Runnable resolveRunnable61(Runnable task, Minecraft mc) {
        return makeReturn667(task, mc);
    }

    private static Runnable resolveRunnable148(LocalPlayer player, ServerboundContainerClickPacket serverboundContainerClickPacket) {
        return makeReturn668(player, serverboundContainerClickPacket);
    }

    private static Runnable resolveRunnable105(Minecraft mc, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i) {
        return makeReturn669(mc, player, bundledStack, i);
    }

    private static Runnable resolveRunnable149(Minecraft mc, int i, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        return makeReturn670(mc, i, i2, player, bundledStack);
    }

    private static Runnable resolveRunnable46(Minecraft mc, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i) {
        return makeReturn672(mc, player, bundledStack, i);
    }

    private static Runnable resolveRunnable244(int i, Minecraft mc, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i3) {
        return makeReturn674(i, mc, i2, player, bundledStack, i3);
    }

    private static Runnable resolveRunnable151(int i, Minecraft mc, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, List list) {
        return makeReturn681(i, mc, i2, player, bundledStack, list);
    }

    private static Runnable resolveRunnable186(int i, Minecraft mc, int i2, int i3, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i4) {
        return makeReturn690(i, mc, i2, i3, player, bundledStack, i4);
    }

    private static Runnable resolveRunnable34(int i, Minecraft mc, int i2, int i3, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        return makeReturn701(i, mc, i2, i3, player, bundledStack);
    }

    private static Runnable resolveRunnable54(Minecraft mc, int i, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        return makeReturn(mc, i, i2, player, bundledStack);
    }

    private static Runnable resolveRunnable193(Minecraft mc, int i, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        return makeReturn12(mc, i, i2, player, bundledStack);
    }

    private static Runnable resolveRunnable75(Minecraft mc, int i, int i2, int i3, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        return makeReturn23(mc, i, i2, i3, player, bundledStack);
    }

    private static Runnable resolveRunnable15(boolean flag, Minecraft mc, int i, int i2, int i3, boolean flag2, InventoryTransactions.Taken taken) {
        return makeReturn28(flag, mc, i, i2, i3, flag2, taken);
    }

    private static Runnable resolveRunnable115(Minecraft mc, LocalPlayer player, List list, int[] ints, int i, int i2, boolean flag, InventoryTransactions.Taken taken) {
        return makeReturn31(mc, player, list, ints, i, i2, flag, taken);
    }

    private static Runnable resolveRunnable109(boolean flag, Minecraft mc, int i, int i2, LocalPlayer player, int i3, InventoryTransactions.Taken taken, boolean flag2) {
        return makeReturn34(flag, mc, i, i2, player, i3, taken, flag2);
    }

    private static Runnable resolveRunnable6(Minecraft mc, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i, ItemStack stack) {
        return makeReturn35(mc, player, bundledStack, i, stack);
    }

    public static void clickImpl(Object obj, int i, int i2, Object obj2) {
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        int containerId = ((Minecraft)obj).player.inventoryMenu.containerId;
        LocalPlayer player = ((Minecraft)obj).player;
        gameMode.handleContainerInput(containerId, i, i2, (ContainerInput)obj2, player);
    }

    public static boolean runImpl(Object obj, Object obj2) {
        if (((Minecraft)obj).player == null) {
            return false;
        }

        if (((Minecraft)obj).gameMode == null) {
            return false;
        }

        Runnable obj3 = resolveRunnable61((Runnable)obj2, (Minecraft)obj);
        boolean flag = BackgroundClientManager.check6();
        InventoryMoveModule inventoryMoveModule;
        if (flag) {
            inventoryMoveModule = null;
        } else {
            ModuleRegistry instance = ModuleRegistry.INSTANCE;
            Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
            inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        }

        if (inventoryMoveModule != null) {
            return InventoryMoveModule.runStep353(inventoryMoveModule, obj, obj3);
        }

        obj3.run();
        if (((Minecraft)obj).getConnection() != null) {
            ClientPacketListener connection = ((Minecraft)obj).getConnection();
            ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(0);
            connection.send(serverboundContainerClosePacket);
        }

        return true;
    }

    public static int toMenuSlotImpl(int inventorySlot) {
        int obj = inventorySlot;
        if (inventorySlot == 40) {
            return 45;
        }

        if (Inventory.isHotbarSlot(inventorySlot)) {
            obj = inventorySlot + 36;
        }

        return obj;
    }

    public static Object resolveObject51(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj2;
        Object obj6 = obj3;
        Object obj7 = obj4;
        Inventory inventory = ((LocalPlayer)obj2).getInventory();
        Object obj8 = resolveObject654(inventory);

        for (int i = 0; i < 2; i++) {
            boolean obj9 = i == 0;

            for (Object obj10 : (List)obj6) {
                InventoryTransactions.BundledStack obj11 = (InventoryTransactions.BundledStack)obj10;
                int slotResult = InventoryTransactions.BundledStack.slotImpl(obj11);
                Object obj12 = resolveObject29(obj5, slotResult);
                Object obj13 = obj8;
                int length = Array.getLength(obj8);

                for (int i2 = 0; i2 < length; i2++) {
                    int obj14 = ((int[])obj13)[i2];
                    boolean flag = obj14 < 9;
                    if (flag == obj9) {
                        ItemStack item = inventory.getItem(obj14);
                        if (evalCheck363(item, obj11, obj7)) {
                            for (Object obj15 : (List)obj12) {
                                int obj16 = (Integer)obj15;
                                if (evalCheck221(resolveObject87(obj5, obj11, obj16), item)) {
                                    int obj17;
                                    if (obj9) {
                                        obj17 = obj14;
                                    } else {
                                        int slotResult2 = InventoryTransactions.BundledStack.slotImpl(obj11);
                                        obj17 = calcNum14(obj5, slotResult2, obj16);
                                    }

                                    if (obj17 >= 0) {
                                        if (obj9) {
                                            obj14 = -1;
                                        }

                                        ItemStack obj18 = item.copy();
                                        ItemStack stack;
                                        if (obj14 >= 0) {
                                            stack = inventory.getItem(obj17).copy();
                                        } else {
                                            stack = ItemStack.EMPTY;
                                        }

                                        int count = obj18.getCount();
                                        List list = List.of(new InventoryTransactions.ParkedPart(obj16, count));
                                        Runnable task = resolveRunnable244(obj14, (Minecraft)obj, obj17, (LocalPlayer)obj5, obj11, obj16);
                                        boolean runResult = runImpl(obj, task);
                                        InventoryTransactions.Taken taken;
                                        if (runResult) {
                                            int slotResult3 = InventoryTransactions.BundledStack.slotImpl(obj11);
                                            InventoryTransactions.ParkingKind bundle = InventoryTransactions.ParkingKind.BUNDLE;
                                            taken = new InventoryTransactions.Taken(obj17, slotResult3, bundle, -1, obj14, obj18, stack, list);
                                        } else {
                                            taken = null;
                                        }

                                        return taken;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return null;

    }

    public static int calcNum14(Object obj, int i, int i2) {
        int obj2 = i;
        int i3 = i2;
        Inventory inventory = ((LocalPlayer)obj).getInventory();
        int selectedSlot = inventory.getSelectedSlot();

        for (int i4 = 0; i4 < 9; i4++) {
            int obj3 = (selectedSlot + 1 + i4) % 9;
            int toMenuSlotResult = toMenuSlotImpl(obj3);
            if (toMenuSlotResult != obj2 && toMenuSlotResult != i3) {
                ItemStack item = inventory.getItem(obj3);
                int count = item.getCount();
                int maxStackSize = item.getMaxStackSize();
                if (count <= maxStackSize) {
                    return obj3;
                }
            }
        }

        return -1;
    }

    public static Object resolveObject118(Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && ((Minecraft)obj).gameMode != null && ((Minecraft)obj).gui.screen() == null) {
            AbstractContainerMenu containerMenu = player.containerMenu;
            InventoryMenu inventoryMenu = player.inventoryMenu;
            if (containerMenu == inventoryMenu && player.inventoryMenu.getCarried().isEmpty()) {
                return player;
            }
        }

        return null;
    }

    public static Object resolveObject123(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj2;
        Object obj6 = obj4;
        ArrayList list = new ArrayList();

        for (int i = 5; i < 9; i++) {
            if (!((LocalPlayer)obj5).inventoryMenu.getSlot(i).hasItem()) {
                Integer obj7 = i;
                list.add(obj7);
            }
        }

        if (list.isEmpty()) {
            return null;
        }

        Inventory inventory = ((LocalPlayer)obj5).getInventory();
        Object obj8 = resolveObject654(inventory);

        for (Object obj9 : (List)obj3) {
            InventoryTransactions.BundledStack obj10 = (InventoryTransactions.BundledStack)obj9;
            Object obj11 = obj8;
            int length = Array.getLength(obj8);

            for (int i2 = 0; i2 < length; i2++) {
                int obj12 = ((int[])obj11)[i2];
                ItemStack item = inventory.getItem(obj12);
                if (!item.isEmpty()) {
                    boolean obj13 = item.getItem() instanceof BundleItem;
                    if (!obj13) {
                        DataComponentType bundleContents = DataComponents.BUNDLE_CONTENTS;
                        if (!item.has(bundleContents) && !((Predicate)obj6).test(item)) {
                            Object stackResult = InventoryTransactions.BundledStack.stackImpl(obj10);
                            if (!ItemStack.isSameItemSameComponents(item, (ItemStack)stackResult)) {
                                if (!((LocalPlayer)obj5).isCreative()) {
                                    DataComponentType preventArmorChange = EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE;
                                    if (EnchantmentHelper.has(item, preventArmorChange)) {
                                        continue;
                                    }
                                }

                                for (Object obj14 : list) {
                                    int obj15 = (Integer)obj14;
                                    Slot slot = ((LocalPlayer)obj5).inventoryMenu.getSlot(obj15);
                                    if (slot.mayPlace(item)) {
                                        int count = item.getCount();
                                        int maxStackSize = slot.getMaxStackSize(item);
                                        if (count <= maxStackSize) {
                                            boolean obj16 = obj12 < 9;
                                            int i3;
                                            if (obj16) {
                                                i3 = obj12;
                                            } else {
                                                int slotResult = InventoryTransactions.BundledStack.slotImpl(obj10);
                                                i3 = calcNum14(obj5, slotResult, -1);
                                            }

                                            if (i3 >= 0) {
                                                if (obj16) {
                                                    obj12 = -1;
                                                }

                                                ItemStack obj17 = item.copy();
                                                ItemStack stack;
                                                if (obj12 >= 0) {
                                                    stack = inventory.getItem(i3).copy();
                                                } else {
                                                    stack = ItemStack.EMPTY;
                                                }

                                                Runnable obj18 = resolveRunnable34(obj12, (Minecraft)obj, i3, obj15, (LocalPlayer)obj5, obj10);
                                                boolean runResult = runImpl(obj, obj18);
                                                InventoryTransactions.Taken taken;
                                                if (runResult) {
                                                    int slotResult2 = InventoryTransactions.BundledStack.slotImpl(obj10);
                                                    InventoryTransactions.ParkingKind slot2 = InventoryTransactions.ParkingKind.SLOT;
                                                    List list2 = List.of();
                                                    taken = new InventoryTransactions.Taken(i3, slotResult2, slot2, obj15, obj12, obj17, stack, list2);
                                                } else {
                                                    taken = null;
                                                }

                                                return taken;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return null;

    }

    public static Object resolveObject245(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj2;
        Object obj6 = obj4;
        Inventory inventory = ((LocalPlayer)obj2).getInventory();
        Object obj7 = resolveObject654(inventory);

        for (Object obj8 : (List)obj3) {
            InventoryTransactions.BundledStack obj9 = (InventoryTransactions.BundledStack)obj8;
            int slotResult = InventoryTransactions.BundledStack.slotImpl(obj9);
            Object obj10 = resolveObject29(obj5, slotResult);
            if (((List)obj10).size() >= 2) {
                Object obj11 = obj7;
                int length = Array.getLength(obj7);

                for (int i = 0; i < length; i++) {
                    int obj12 = ((int[])obj11)[i];
                    ItemStack item = inventory.getItem(obj12);
                    if (evalCheck363(item, obj9, obj6) && item.isStackable() && item.getCount() >= 2) {
                        ArrayList obj13 = new ArrayList();
                        ItemStack stack = item.copy();

                        for (Object obj14 : (List)obj10) {
                            int obj15 = (Integer)obj14;
                            if (stack.isEmpty()) {
                                break;
                            }

                            Object obj16 = resolveObject87(obj5, obj9, obj15);
                            if (obj16 != null && calcNum62(obj16, stack) < 0) {
                                int obj17 = ((BundleContents)obj16).asMutable().tryInsert(stack);
                                if (obj17 > 0) {
                                    InventoryTransactions.ParkedPart parkedPart = new InventoryTransactions.ParkedPart(obj15, obj17);
                                    obj13.add(parkedPart);
                                }
                            }
                        }

                        if (stack.isEmpty() && obj13.size() >= 2) {
                            boolean obj18 = obj12 < 9;
                            int i2;
                            if (obj18) {
                                i2 = obj12;
                            } else {
                                int slotResult2 = InventoryTransactions.BundledStack.slotImpl(obj9);
                                i2 = calcNum165(obj5, slotResult2, obj13);
                            }

                            if (i2 >= 0) {
                                if (obj18) {
                                    obj12 = -1;
                                }

                                ItemStack obj19 = item.copy();
                                ItemStack stack2;
                                if (obj12 >= 0) {
                                    stack2 = inventory.getItem(i2).copy();
                                } else {
                                    stack2 = ItemStack.EMPTY;
                                }

                                List obj20 = List.copyOf(obj13);
                                Runnable task = resolveRunnable151(obj12, (Minecraft)obj, i2, (LocalPlayer)obj5, obj9, obj20);
                                boolean runResult = runImpl(obj, task);
                                InventoryTransactions.Taken taken;
                                if (runResult) {
                                    int slotResult3 = InventoryTransactions.BundledStack.slotImpl(obj9);
                                    InventoryTransactions.ParkingKind bundle = InventoryTransactions.ParkingKind.BUNDLE;
                                    taken = new InventoryTransactions.Taken(i2, slotResult3, bundle, -1, obj12, obj19, stack2, obj20);
                                } else {
                                    taken = null;
                                }

                                return taken;
                            }
                        }
                    }
                }
            }
        }

        return null;

    }

    public static boolean evalCheck133(Object obj, Object obj2, Object obj3, Object obj4, boolean flag) {
        int slotResult = InventoryTransactions.Taken.slotImpl(obj3);
        int bundleResult = InventoryTransactions.Taken.bundleImpl(obj3);
        int parkingMenuSlotResult = InventoryTransactions.Taken.parkingMenuSlotImpl(obj3);
        ItemStack item = ((LocalPlayer)obj2).inventoryMenu.getSlot(parkingMenuSlotResult).getItem();
        if (!evalCheck381(item)) {
            return true;
        }

        DataComponentType bundleContents = DataComponents.BUNDLE_CONTENTS;
        Object obj5 = item.get(bundleContents);
        BundleContents bundleContents2 = (BundleContents)obj5;
        if (bundleContents2 != null) {
            Object parkedResult = InventoryTransactions.Taken.parkedImpl(obj3);
            if (calcNum113(bundleContents2, parkedResult, 1) >= 0) {
                if (!((ItemStack)obj4).isEmpty()) {
                    if (!evalCheck381(((LocalPlayer)obj2).inventoryMenu.getSlot(bundleResult).getItem())) {
                        return true;
                    }

                    if (!evalCheck262(resolveObject267(obj2, bundleResult), obj4)) {
                        return true;
                    }
                }

                boolean empty = ((ItemStack)obj4).isEmpty();
                boolean flag2 = !empty;
                Runnable task = resolveRunnable109(
                    flag2, (Minecraft)obj, slotResult, bundleResult, (LocalPlayer)obj2, parkingMenuSlotResult, (InventoryTransactions.Taken)obj3, flag
                );
                return runImpl(obj, task);
            }
        }

        return true;
    }

    public static boolean evalCheck145(Object obj, Object obj2, int i) {
        if (i < 0) {
            return false;
        }

        AbstractContainerMenu containerMenu = ((LocalPlayer)obj2).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)obj2).inventoryMenu;
        if (containerMenu != inventoryMenu) {
            return false;
        }

        if (((Minecraft)obj).gameMode == null) {
            return false;
        }

        int obj3 = toMenuSlot(i);
        ContainerInput swap = ContainerInput.SWAP;
        click((Minecraft)obj, obj3, 0, swap);
        ContainerInput swap2 = ContainerInput.SWAP;
        click((Minecraft)obj, 6, 0, swap2);
        ContainerInput swap3 = ContainerInput.SWAP;
        click((Minecraft)obj, obj3, 0, swap3);
        return true;
    }

    public static void execStep330(Object obj) {
        Object obj2 = obj;
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && !player.inventoryMenu.getCarried().isEmpty()) {
            for (int i = 9; i <= 45 && !player.inventoryMenu.getCarried().isEmpty(); i++) {
                ItemStack item = player.inventoryMenu.getSlot(i).getItem();
                boolean flag = evalCheck381(item);
                BundleContents bundleContents2;
                if (flag) {
                    DataComponentType bundleContents = DataComponents.BUNDLE_CONTENTS;
                    Object obj3 = item.get(bundleContents);
                    bundleContents2 = (BundleContents)obj3;
                } else {
                    bundleContents2 = null;
                }

                if (bundleContents2 != null && !bundleContents2.weight().isError()) {
                    Mutable obj4 = bundleContents2.asMutable();
                    ItemStack stack = player.inventoryMenu.getCarried().copy();
                    if (obj4.tryInsert(stack) > 0) {
                        ContainerInput pickup = ContainerInput.PICKUP;
                        clickImpl(obj2, i, 0, pickup);
                    }
                }
            }

            for (int i2 = 9; i2 < 45 && !player.inventoryMenu.getCarried().isEmpty(); i2++) {
                if (player.inventoryMenu.getSlot(i2).getItem().isEmpty()) {
                    ContainerInput pickup2 = ContainerInput.PICKUP;
                    clickImpl(obj2, i2, 0, pickup2);
                }
            }
        }
    }

    public static Object resolveObject458(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Inventory inventory = ((LocalPlayer)obj2).getInventory();
        Object obj5 = resolveObject654(inventory);

        for (Object obj6 : (List)obj3) {
            InventoryTransactions.BundledStack obj7 = (InventoryTransactions.BundledStack)obj6;
            int slotResult = InventoryTransactions.BundledStack.slotImpl(obj7);
            Object obj8 = resolveObject29(obj4, slotResult);
            if (((List)obj8).size() >= 2) {
                ArrayList obj9 = new ArrayList();
                Object obj10 = obj5;
                int length = Array.getLength(obj5);

                for (int i = 0; i < length; i++) {
                    int toMenuSlotResult = toMenuSlotImpl(((int[])obj10)[i]);
                    int slotResult2 = InventoryTransactions.BundledStack.slotImpl(obj7);
                    if (toMenuSlotResult != slotResult2 && evalCheck381(((LocalPlayer)obj4).inventoryMenu.getSlot(toMenuSlotResult).getItem())) {
                        Integer obj11 = toMenuSlotResult;
                        obj9.add(obj11);
                    }
                }

                if (InventoryTransactions.BundledStack.slotImpl(obj7) != 45
                    && evalCheck381(((LocalPlayer)obj4).inventoryMenu.getSlot(45).getItem())) {
                    Integer obj12 = 45;
                    obj9.add(obj12);
                }

                for (Object obj13 : obj9) {
                    int obj14 = (Integer)obj13;
                    ItemStack item = ((LocalPlayer)obj4).inventoryMenu.getSlot(obj14).getItem();

                    for (Object obj15 : (List)obj8) {
                        int obj16 = (Integer)obj15;
                        if (obj16 != obj14 && evalCheck262(resolveObject267(obj4, obj16), item)) {
                            boolean obj17;
                            if (obj14 >= 36 && obj14 < 45) {
                                obj17 = true;
                            } else {
                                obj17 = false;
                            }

                            int obj18;
                            if (obj17) {
                                obj18 = obj14 - 36;
                            } else {
                                int slotResult3 = InventoryTransactions.BundledStack.slotImpl(obj7);
                                obj18 = calcNum14(obj4, slotResult3, obj16);
                            }

                            if (obj18 >= 0) {
                                if (obj17) {
                                    obj14 = -1;
                                }

                                ItemStack obj19 = item.copy();
                                ItemStack stack;
                                if (obj14 >= 0) {
                                    stack = inventory.getItem(obj18).copy();
                                } else {
                                    stack = ItemStack.EMPTY;
                                }

                                int slotResult4 = InventoryTransactions.BundledStack.slotImpl(obj7);
                                int i2;
                                if (obj16 == slotResult4) {
                                    i2 = InventoryTransactions.BundledStack.indexImpl(obj7) + 1;
                                } else {
                                    i2 = InventoryTransactions.BundledStack.indexImpl(obj7);
                                }

                                Runnable obj20 = resolveRunnable186(obj14, (Minecraft)obj, obj18, obj16, (LocalPlayer)obj4, obj7, i2);
                                boolean runResult = runImpl(obj, obj20);
                                InventoryTransactions.Taken taken;
                                if (runResult) {
                                    int slotResult5 = InventoryTransactions.BundledStack.slotImpl(obj7);
                                    InventoryTransactions.ParkingKind nestedBundle = InventoryTransactions.ParkingKind.NESTED_BUNDLE;
                                    List list = List.of();
                                    taken = new InventoryTransactions.Taken(obj18, slotResult5, nestedBundle, obj16, obj14, obj19, stack, list);
                                } else {
                                    taken = null;
                                }

                                return taken;
                            }
                        }
                    }
                }
            }
        }

        return null;

    }

    public static boolean evalCheck262(Object obj, Object obj2) {
        if (obj == null) {
            return false;
        }

        ItemStack obj3 = ((ItemStack)obj2).copy();
        int i = ((Mutable)obj).tryInsert(obj3);
        int count = ((ItemStack)obj2).getCount();
        return i == count;
    }

    public static int calcNum113(Object obj, Object obj2, int i) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i2 = i;
        int i3 = 0;

        while (true) {
            int obj5 = ((BundleContents)obj3).size();
            if (i3 >= obj5) {
                return -1;
            }

            Object obj6 = ((BundleContents)obj3).items().get(i3);
            ItemStack stack = ((ItemStackTemplate)obj6).create();
            if (stack.getCount() == i2 && ItemStack.isSameItemSameComponents(stack, (ItemStack)obj4)) {
                return i3;
            }

            i3++;
        }
    }

    public static boolean evalCheck295(Object obj, Object obj2, Object obj3, Object obj4, boolean flag) {
        Object obj5 = obj2;
        Object obj6 = obj3;
        int slotResult = InventoryTransactions.Taken.slotImpl(obj3);
        int bundleResult = InventoryTransactions.Taken.bundleImpl(obj3);
        Object bundlePartsResult = InventoryTransactions.Taken.bundlePartsImpl(obj3);
        if (((List)bundlePartsResult).isEmpty()) {
            return true;
        }

        int obj7 = ((List)bundlePartsResult).size();
        int[] ints = new int[obj7];
        int i = 0;

        while (true) {
            int obj8 = ((List)bundlePartsResult).size();
            if (i >= obj8) {
                if (!((ItemStack)obj4).isEmpty()) {
                    if (!evalCheck381(((LocalPlayer)obj5).inventoryMenu.getSlot(bundleResult).getItem())) {
                        return true;
                    }

                    Object first = ((List)bundlePartsResult).getFirst();
                    int bundleMenuSlotResult = InventoryTransactions.ParkedPart.bundleMenuSlotImpl((InventoryTransactions.ParkedPart)first);
                    Object obj12;
                    if (bundleMenuSlotResult == bundleResult) {
                        int obj11 = ints[0];
                        Object parkedResult = InventoryTransactions.Taken.parkedImpl(obj6);
                        Object first2 = ((List)bundlePartsResult).getFirst();
                        int countResult = InventoryTransactions.ParkedPart.countImpl((InventoryTransactions.ParkedPart)first2);
                        ItemStack stack = ((ItemStack)parkedResult).copyWithCount(countResult);
                        InventoryTransactions.BundledStack bundledStack = new InventoryTransactions.BundledStack(bundleResult, obj11, stack);
                        obj12 = resolveObject561(obj5, bundledStack);
                    } else {
                        obj12 = resolveObject267(obj5, bundleResult);
                    }

                    if (!evalCheck262(obj12, obj4)) {
                        return true;
                    }
                }

                Runnable obj13 = resolveRunnable115(
                    (Minecraft)obj, (LocalPlayer)obj5, (List)bundlePartsResult, ints, slotResult, bundleResult, flag, (InventoryTransactions.Taken)obj6
                );
                return runImpl(obj, obj13);
            }

            Object obj9 = ((List)bundlePartsResult).get(i);
            InventoryTransactions.ParkedPart parkedPart = (InventoryTransactions.ParkedPart)obj9;
            InventoryMenu inventoryMenu = ((LocalPlayer)obj5).inventoryMenu;
            int bundleMenuSlotResult2 = InventoryTransactions.ParkedPart.bundleMenuSlotImpl(parkedPart);
            ItemStack item = inventoryMenu.getSlot(bundleMenuSlotResult2).getItem();
            if (!evalCheck381(item)) {
                return true;
            }

            DataComponentType bundleContents = DataComponents.BUNDLE_CONTENTS;
            Object obj10 = item.get(bundleContents);
            BundleContents bundleContents2 = (BundleContents)obj10;
            int i2;
            if (bundleContents2 == null) {
                i2 = -1;
            } else {
                Object parkedResult2 = InventoryTransactions.Taken.parkedImpl(obj6);
                int countResult2 = InventoryTransactions.ParkedPart.countImpl(parkedPart);
                i2 = calcNum113(bundleContents2, parkedResult2, countResult2);
            }

            if (i2 < 0) {
                return true;
            }

            ints[i] = i2;
            i++;
        }
    }

    public static Object resolveObject561(Object obj, Object obj2) {
        int slotResult = InventoryTransactions.BundledStack.slotImpl(obj2);
        Object obj3 = resolveObject267(obj, slotResult);
        if (obj3 == null) {
            return null;
        }

        ((Mutable)obj3).toggleSelectedItem(-1);
        int indexResult = InventoryTransactions.BundledStack.indexImpl(obj2);
        ((Mutable)obj3).toggleSelectedItem(indexResult);
        if (((Mutable)obj3).removeOne() == null) {
            obj3 = null;
        }

        return obj3;
    }

    public static void execStep733(Object obj, Object obj2, int i, int i2) {
        ((LocalPlayer)obj2).inventoryMenu.setSelectedBundleItemIndex(i, -1);
        ClientPacketListener connection = ((LocalPlayer)obj2).connection;
        ServerboundSelectBundleItemPacket serverboundSelectBundleItemPacket = new ServerboundSelectBundleItemPacket(i, -1);
        connection.send(serverboundSelectBundleItemPacket);
        ((LocalPlayer)obj2).inventoryMenu.setSelectedBundleItemIndex(i, i2);
        ClientPacketListener connection2 = ((LocalPlayer)obj2).connection;
        ServerboundSelectBundleItemPacket serverboundSelectBundleItemPacket2 = new ServerboundSelectBundleItemPacket(i, i2);
        connection2.send(serverboundSelectBundleItemPacket2);
        ContainerInput pickup = ContainerInput.PICKUP;
        clickImpl(obj, i, 1, pickup);
    }

    public static Object resolveObject586(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        ArrayList list = new ArrayList();

        for (Object obj5 : (List)InventoryTransactions.BundledStack.resolveObject508(obj)) {
            InventoryTransactions.BundledStack obj6 = (InventoryTransactions.BundledStack)obj5;
            Object stackResult = InventoryTransactions.BundledStack.stackImpl(obj6);
            if (((Predicate)obj4).test(stackResult)) {
                int count = ((ItemStack)InventoryTransactions.BundledStack.stackImpl(obj6)).getCount();
                int maxStackSize = ((ItemStack)InventoryTransactions.BundledStack.stackImpl(obj6)).getMaxStackSize();
                if (count <= maxStackSize) {
                    ItemCooldowns cooldowns = ((LocalPlayer)obj3).getCooldowns();
                    Object stackResult2 = InventoryTransactions.BundledStack.stackImpl(obj6);
                    if (!cooldowns.isOnCooldown((ItemStack)stackResult2)) {
                        list.add(obj6);
                    }
                }
            }
        }

        return list;
    }

    public static boolean evalCheck328(Object obj, Object obj2, Object obj3, Object obj4, boolean flag) {
        int slotResult = InventoryTransactions.Taken.slotImpl(obj3);
        int bundleResult = InventoryTransactions.Taken.bundleImpl(obj3);
        int parkingMenuSlotResult = InventoryTransactions.Taken.parkingMenuSlotImpl(obj3);
        Slot slot = ((LocalPlayer)obj2).inventoryMenu.getSlot(parkingMenuSlotResult);
        if (slot.mayPickup((Player)obj2)) {
            ItemStack item = slot.getItem();
            Object parkedResult = InventoryTransactions.Taken.parkedImpl(obj3);
            if (ItemStack.matches(item, (ItemStack)parkedResult)) {
                boolean obj5;
                if (parkingMenuSlotResult >= 5 && parkingMenuSlotResult < 9) {
                    obj5 = true;
                } else {
                    obj5 = false;
                }

                boolean obj6 = parkingMenuSlotResult == 45;
                boolean empty = ((ItemStack)obj4).isEmpty();
                boolean flag2;
                boolean flag3;
                if (!empty && (obj5 || obj6)) {
                    flag2 = true;
                    flag3 = true;
                } else {
                    flag2 = false;
                    flag3 = false;
                }

                if (flag3
                    && (
                        !evalCheck381(((LocalPlayer)obj2).inventoryMenu.getSlot(bundleResult).getItem())
                            || !evalCheck262(resolveObject267(obj2, bundleResult), obj4)
                    )) {
                    if (obj5) {
                        return true;
                    }

                    flag2 = false;
                }

                Runnable obj7 = resolveRunnable15(flag2, (Minecraft)obj, slotResult, bundleResult, parkingMenuSlotResult, flag, (InventoryTransactions.Taken)obj3);
                return runImpl(obj, obj7);
            }
        }

        return true;
    }

    public static Object resolveObject623(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Inventory inventory = ((LocalPlayer)obj2).getInventory();
        int i = calcNum115(inventory);
        if (i >= 0 && i < 9) {
            Object first = ((List)obj3).getFirst();
            InventoryTransactions.BundledStack bundledStack = (InventoryTransactions.BundledStack)first;
            Runnable task = resolveRunnable105((Minecraft)obj, (LocalPlayer)obj2, bundledStack, i);
            boolean runResult = runImpl(obj, task);
            InventoryTransactions.Taken taken;
            if (runResult) {
                int slotResult = InventoryTransactions.BundledStack.slotImpl(bundledStack);
                InventoryTransactions.ParkingKind none = InventoryTransactions.ParkingKind.NONE;
                ItemStack empty = ItemStack.EMPTY;
                ItemStack empty2 = ItemStack.EMPTY;
                List list = List.of();
                taken = new InventoryTransactions.Taken(i, slotResult, none, -1, -1, empty, empty2, list);
            } else {
                taken = null;
            }

            return taken;
        } else {
            int obj5;
            if (i >= 9) {
                obj5 = toMenuSlotImpl(i);
            } else if (((LocalPlayer)obj2).getOffhandItem().isEmpty()) {
                obj5 = 45;
            } else {
                obj5 = -1;
            }

            if (obj5 < 0) {
                return null;
            }

            for (Object obj6 : (List)obj3) {
                InventoryTransactions.BundledStack obj7 = (InventoryTransactions.BundledStack)obj6;
                int slotResult3 = InventoryTransactions.BundledStack.slotImpl(obj7);
                int i2 = calcNum14(obj4, slotResult3, -1);
                if (i2 >= 0) {
                    ItemStack obj8 = inventory.getItem(i2).copy();
                    Runnable task2 = resolveRunnable149((Minecraft)obj, obj5, i2, (LocalPlayer)obj4, obj7);
                    boolean runResult3 = runImpl(obj, task2);
                    InventoryTransactions.Taken taken2;
                    if (runResult3) {
                        int slotResult4 = InventoryTransactions.BundledStack.slotImpl(obj7);
                        InventoryTransactions.ParkingKind slot = InventoryTransactions.ParkingKind.SLOT;
                        ItemStack empty5 = ItemStack.EMPTY;
                        List list2 = List.of();
                        taken2 = new InventoryTransactions.Taken(i2, slotResult4, slot, obj5, -1, obj8, empty5, list2);
                    } else {
                        taken2 = null;
                    }

                    return taken2;
                }
            }

            if (i >= 9) {
                Object first2 = ((List)obj3).getFirst();
                InventoryTransactions.BundledStack bundledStack2 = (InventoryTransactions.BundledStack)first2;
                Runnable task3 = resolveRunnable46((Minecraft)obj, (LocalPlayer)obj4, bundledStack2, i);
                boolean runResult2 = runImpl(obj, task3);
                InventoryTransactions.Taken taken3;
                if (runResult2) {
                    int slotResult2 = InventoryTransactions.BundledStack.slotImpl(bundledStack2);
                    InventoryTransactions.ParkingKind none2 = InventoryTransactions.ParkingKind.NONE;
                    ItemStack empty3 = ItemStack.EMPTY;
                    ItemStack empty4 = ItemStack.EMPTY;
                    List list3 = List.of();
                    taken3 = new InventoryTransactions.Taken(i, slotResult2, none2, -1, -1, empty3, empty4, list3);
                } else {
                    taken3 = null;
                }

                return taken3;
            } else {
                return null;
            }
        }
    }

    public static Object resolveObject676(Object obj, Object obj2, Object obj3) {
        Inventory inventory = ((LocalPlayer)obj2).getInventory();
        Object obj4 = resolveObject654(inventory);
        int i = -1;
        int i2 = -1;
        int i3 = 0;

        label75:
        while (true) {
            int length = Array.getLength(obj4);
            if (i3 >= length) {
                break;
            }

            int obj5 = ((int[])obj4)[i3];
            ItemStack item = inventory.getItem(obj5);
            if (!item.isEmpty() && item.isStackable()) {
                boolean obj6 = item.getItem() instanceof BundleItem;
                if (!obj6) {
                    int count = item.getCount();
                    int maxStackSize = item.getMaxStackSize();
                    if (count < maxStackSize) {
                        int obj7 = i3 + 1;

                        while (true) {
                            int length2 = Array.getLength(obj4);
                            if (obj7 >= length2) {
                                break;
                            }

                            int obj8 = ((int[])obj4)[obj7];
                            ItemStack item2 = inventory.getItem(obj8);
                            if (!item2.isEmpty() && ItemStack.isSameItemSameComponents(item, item2)) {
                                int count2 = item.getCount();
                                int count3 = item2.getCount();
                                int i4 = count2 + count3;
                                int maxStackSize2 = item.getMaxStackSize();
                                if (i4 <= maxStackSize2) {
                                    i = obj5;
                                    i2 = obj8;
                                    break label75;
                                }
                            }

                            obj7++;
                        }
                    }
                }
            }

            i3++;
        }

        if (i < 0) {
            return null;
        }

        Object first = ((List)obj3).getFirst();
        InventoryTransactions.BundledStack bundledStack = (InventoryTransactions.BundledStack)first;
        int toMenuSlotResult = toMenuSlotImpl(i);
        int toMenuSlotResult2 = toMenuSlotImpl(i2);
        if (i < 9) {
            Runnable obj9 = resolveRunnable54((Minecraft)obj, toMenuSlotResult, toMenuSlotResult2, (LocalPlayer)obj2, bundledStack);
            boolean runResult = runImpl(obj, obj9);
            InventoryTransactions.Taken taken;
            if (runResult) {
                int slotResult = InventoryTransactions.BundledStack.slotImpl(bundledStack);
                InventoryTransactions.ParkingKind none = InventoryTransactions.ParkingKind.NONE;
                ItemStack empty = ItemStack.EMPTY;
                ItemStack empty2 = ItemStack.EMPTY;
                List list = List.of();
                taken = new InventoryTransactions.Taken(i, slotResult, none, -1, -1, empty, empty2, list);
            } else {
                taken = null;
            }

            return taken;
        } else {
            int slotResult2 = InventoryTransactions.BundledStack.slotImpl(bundledStack);
            int i5 = calcNum14(obj2, slotResult2, toMenuSlotResult2);
            if (i5 < 0) {
                Runnable obj10 = resolveRunnable193((Minecraft)obj, toMenuSlotResult, toMenuSlotResult2, (LocalPlayer)obj2, bundledStack);
                boolean runResult2 = runImpl(obj, obj10);
                InventoryTransactions.Taken taken2;
                if (runResult2) {
                    int slotResult3 = InventoryTransactions.BundledStack.slotImpl(bundledStack);
                    InventoryTransactions.ParkingKind none2 = InventoryTransactions.ParkingKind.NONE;
                    ItemStack empty3 = ItemStack.EMPTY;
                    ItemStack empty4 = ItemStack.EMPTY;
                    List list2 = List.of();
                    taken2 = new InventoryTransactions.Taken(i, slotResult3, none2, -1, -1, empty3, empty4, list2);
                } else {
                    taken2 = null;
                }

                return taken2;
            } else {
                ItemStack obj11 = inventory.getItem(i5).copy();
                Runnable task = resolveRunnable75((Minecraft)obj, toMenuSlotResult, toMenuSlotResult2, i5, (LocalPlayer)obj2, bundledStack);
                boolean runResult3 = runImpl(obj, task);
                InventoryTransactions.Taken taken3;
                if (runResult3) {
                    int slotResult4 = InventoryTransactions.BundledStack.slotImpl(bundledStack);
                    InventoryTransactions.ParkingKind slot = InventoryTransactions.ParkingKind.SLOT;
                    ItemStack empty5 = ItemStack.EMPTY;
                    List list3 = List.of();
                    taken3 = new InventoryTransactions.Taken(i5, slotResult4, slot, toMenuSlotResult, -1, obj11, empty5, list3);
                } else {
                    taken3 = null;
                }

                return taken3;
            }
        }

    }

    public static Object resolveObject29(Object obj, int i) {
        Object obj2 = obj;
        int i2 = i;
        ArrayList list = new ArrayList();
        if (evalCheck381(((LocalPlayer)obj).inventoryMenu.getSlot(i).getItem())) {
            Integer obj3 = i;
            list.add(obj3);
        }

        for (int i3 = 9; i3 <= 45; i3++) {
            if (i3 != i2 && evalCheck381(((LocalPlayer)obj2).inventoryMenu.getSlot(i3).getItem())) {
                Integer obj4 = i3;
                list.add(obj4);
            }
        }

        return list;
    }

    public static Object resolveObject87(Object obj, Object obj2, int i) {
        ItemStack item = ((LocalPlayer)obj).inventoryMenu.getSlot(i).getItem();
        if (!evalCheck381(item)) {
            return null;
        }

        int slotResult = InventoryTransactions.BundledStack.slotImpl(obj2);
        if (i == slotResult) {
            Object obj3 = resolveObject561(obj, obj2);
            BundleContents bundleContents2;
            if (obj3 == null) {
                bundleContents2 = null;
            } else {
                bundleContents2 = ((Mutable)obj3).toImmutable();
            }

            return bundleContents2;
        } else {
            DataComponentType bundleContents = DataComponents.BUNDLE_CONTENTS;
            Object obj4 = item.get(bundleContents);
            BundleContents bundleContents3 = (BundleContents)obj4;
            return bundleContents3 != null && !bundleContents3.weight().isError() ? bundleContents3 : null;
        }
    }

    public static Object resolveObject267(Object obj, int i) {
        ItemStack item = ((LocalPlayer)obj).inventoryMenu.getSlot(i).getItem();
        DataComponentType bundleContents = DataComponents.BUNDLE_CONTENTS;
        Object obj2 = item.get(bundleContents);
        BundleContents bundleContents2 = (BundleContents)obj2;
        return bundleContents2 != null && !bundleContents2.weight().isError() ? bundleContents2.asMutable() : null;
    }

    public static int calcNum62(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i = 0;

        while (true) {
            int obj5 = ((BundleContents)obj3).size();
            if (i >= obj5) {
                return -1;
            }

            Object obj6 = ((BundleContents)obj3).items().get(i);
            if (ItemStack.isSameItemSameComponents(((ItemStackTemplate)obj6).create(), (ItemStack)obj4)) {
                return i;
            }

            i++;
        }
    }

    public static boolean evalCheck221(Object obj, Object obj2) {
        if (obj == null || ((BundleContents)obj).weight().isError()) {
            return false;
        }

        if (((ItemStack)obj2).isStackable() && calcNum62(obj, obj2) >= 0) {
            return false;
        }

        Mutable obj3 = ((BundleContents)obj).asMutable();
        ItemStack stack = ((ItemStack)obj2).copy();
        int i = obj3.tryInsert(stack);
        int count = ((ItemStack)obj2).getCount();
        return i == count;
    }

    public static int calcNum115(Object obj) {
        Object obj2 = obj;
        int selectedSlot = ((Inventory)obj).getSelectedSlot();

        for (int i = 0; i < 36; i++) {
            if (i != selectedSlot && ((Inventory)obj2).getItem(i).isEmpty()) {
                return i;
            }
        }

        if (!((Inventory)obj2).getItem(selectedSlot).isEmpty()) {
            selectedSlot = -1;
        }

        return selectedSlot;
    }

    public static boolean evalCheck363(Object obj, Object obj2, Object obj3) {
        if (((ItemStack)obj).isEmpty()) {
            return false;
        }

        boolean obj4 = ((ItemStack)obj).getItem() instanceof BundleItem;
        if (obj4) {
            return false;
        }

        DataComponentType bundleContents = DataComponents.BUNDLE_CONTENTS;
        if (((ItemStack)obj).has(bundleContents)) {
            return false;
        }

        int count = ((ItemStack)obj).getCount();
        int maxStackSize = ((ItemStack)obj).getMaxStackSize();
        if (count > maxStackSize) {
            return false;
        }

        if (!BundleContents.canItemBeInBundle((ItemStack)obj)) {
            return false;
        }

        if (((Predicate)obj3).test(obj)) {
            return false;
        }

        Object stackResult = InventoryTransactions.BundledStack.stackImpl(obj2);
        return !ItemStack.isSameItemSameComponents((ItemStack)obj, (ItemStack)stackResult);
    }

    public static Object resolveObject654(Object obj) {
        int[] obj2 = new int[36];
        int selectedSlot = ((Inventory)obj).getSelectedSlot();

        for (int i = 0; i < 9; i++) {
            int obj3 = (selectedSlot + 1 + i) % 9;
            obj2[i] = obj3;
        }

        int obj4 = 9;

        while (obj4 < 36) {
            obj2[obj4] = obj4++;
        }

        return obj2;
    }

    public static boolean evalCheck381(Object obj) {
        boolean obj2 = ((ItemStack)obj).getItem() instanceof BundleItem;
        if (!obj2) {
            return false;
        }

        if (((ItemStack)obj).getCount() != 1) {
            return false;
        }

        DataComponentType bundleContents = DataComponents.BUNDLE_CONTENTS;
        return ((ItemStack)obj).has(bundleContents);
    }

    public static int calcNum165(Object obj, int i, Object obj2) {
        int obj3 = i;
        Object obj4 = obj2;
        Inventory inventory = ((LocalPlayer)obj).getInventory();
        int selectedSlot = inventory.getSelectedSlot();

        label26:
        for (int i2 = 0; i2 < 9; i2++) {
            int obj5 = (selectedSlot + 1 + i2) % 9;
            int toMenuSlotResult = toMenuSlotImpl(obj5);
            if (toMenuSlotResult != obj3) {
                for (Object obj6 : (List)obj4) {
                    int obj7 = InventoryTransactions.ParkedPart.bundleMenuSlotImpl((InventoryTransactions.ParkedPart)obj6);
                    if (obj7 == toMenuSlotResult) {
                        continue label26;
                    }
                }

                ItemStack item = inventory.getItem(obj5);
                int count = item.getCount();
                int maxStackSize = item.getMaxStackSize();
                if (count <= maxStackSize) {
                    return obj5;
                }
            }
        }

        return -1;
    }

    public static Runnable makeReturn667(Runnable task, Minecraft mc) {
        return () -> { InventoryTransactions.writeValue676(task, mc); };
    }

    public static Runnable makeReturn668(LocalPlayer player, ServerboundContainerClickPacket serverboundContainerClickPacket) {
        return () -> { InventoryTransactions.writeValue677(player, serverboundContainerClickPacket); };
    }

    public static Runnable makeReturn669(Minecraft mc, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i) {
        return () -> { InventoryTransactions.writeValue678(mc, player, bundledStack, i); };
    }

    public static Runnable makeReturn670(Minecraft mc, int i, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        return () -> { InventoryTransactions.writeValue679(mc, i, i2, player, bundledStack); };
    }

    public static Runnable makeReturn672(Minecraft mc, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i) {
        return () -> { InventoryTransactions.writeValue680(mc, player, bundledStack, i); };
    }

    public static Runnable makeReturn674(int i, Minecraft mc, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i3) {
        return () -> { InventoryTransactions.writeValue681(i, mc, i2, player, bundledStack, i3); };
    }

    public static Runnable makeReturn681(int i, Minecraft mc, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, List list) {
        return () -> { InventoryTransactions.writeValue682(i, mc, i2, player, bundledStack, list); };
    }

    public static Runnable makeReturn690(
        int i, Minecraft mc, int i2, int i3, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i4
    ) {
        return () -> { InventoryTransactions.writeValue683(i, mc, i2, i3, player, bundledStack, i4); };
    }

    public static Runnable makeReturn701(int i, Minecraft mc, int i2, int i3, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        return () -> { InventoryTransactions.writeValue684(i, mc, i2, i3, player, bundledStack); };
    }

    public static Runnable makeReturn(Minecraft mc, int i, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        return () -> { InventoryTransactions.writeValue685(mc, i, i2, player, bundledStack); };
    }

    public static Runnable makeReturn12(Minecraft mc, int i, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        return () -> { InventoryTransactions.writeValue686(mc, i, i2, player, bundledStack); };
    }

    public static Runnable makeReturn23(Minecraft mc, int i, int i2, int i3, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        return () -> { InventoryTransactions.writeValue687(mc, i, i2, i3, player, bundledStack); };
    }

    public static Runnable makeReturn28(boolean flag, Minecraft mc, int i, int i2, int i3, boolean flag2, InventoryTransactions.Taken taken) {
        return () -> { InventoryTransactions.writeValue688(flag, mc, i, i2, i3, flag2, taken); };
    }

    public static Runnable makeReturn31(
        Minecraft mc, LocalPlayer player, List list, int[] ints, int i, int i2, boolean flag, InventoryTransactions.Taken taken
    ) {
        return () -> {
            InventoryTransactions.writeValue689(
            mc, player, list, ints, i, i2, flag, taken
            );
        };
    }

    public static Runnable makeReturn34(
        boolean flag, Minecraft mc, int i, int i2, LocalPlayer player, int i3, InventoryTransactions.Taken taken, boolean flag2
    ) {
        return () -> {
            InventoryTransactions.writeValue690(
            flag, mc, i, i2, player, i3, taken, flag2
            );
        };
    }

    public static Runnable makeReturn35(Minecraft mc, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i, ItemStack stack) {
        return () -> { InventoryTransactions.writeValue691(mc, player, bundledStack, i, stack); };
    }

    public static void writeValue676(Runnable task, Minecraft mc) {
        lmb_run_0(task, mc);
    }

    public static void writeValue677(LocalPlayer player, ServerboundContainerClickPacket serverboundContainerClickPacket) {
        lmb_requestResync_0(player, serverboundContainerClickPacket);
    }

    public static void writeValue678(Minecraft mc, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i) {
        lmb_takeIntoEmptyOrOffhand_0(mc, player, bundledStack, i);
    }

    public static void writeValue679(Minecraft mc, int i, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        lmb_takeIntoEmptyOrOffhand_1(mc, i, i2, player, bundledStack);
    }

    public static void writeValue680(Minecraft mc, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i) {
        lmb_takeIntoEmptyOrOffhand_2(mc, player, bundledStack, i);
    }

    public static void writeValue681(int i, Minecraft mc, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i3) {
        lmb_takeByParkingInBundle_0(i, mc, i2, player, bundledStack, i3);
    }

    public static void writeValue682(int i, Minecraft mc, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, List list) {
        lmb_takeBySplittingAcrossBundles_0(i, mc, i2, player, bundledStack, list);
    }

    public static void writeValue683(int i, Minecraft mc, int i2, int i3, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i4) {
        lmb_takeByNestingBundle_0(i, mc, i2, i3, player, bundledStack, i4);
    }

    public static void writeValue684(int i, Minecraft mc, int i2, int i3, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        lmb_takeByParkingInArmor_0(i, mc, i2, i3, player, bundledStack);
    }

    public static void writeValue685(Minecraft mc, int i, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        lmb_takeByMergingStacks_0(mc, i, i2, player, bundledStack);
    }

    public static void writeValue686(Minecraft mc, int i, int i2, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        lmb_takeByMergingStacks_1(mc, i, i2, player, bundledStack);
    }

    public static void writeValue687(Minecraft mc, int i, int i2, int i3, LocalPlayer player, InventoryTransactions.BundledStack bundledStack) {
        lmb_takeByMergingStacks_2(mc, i, i2, i3, player, bundledStack);
    }

    public static void writeValue688(boolean flag, Minecraft mc, int i, int i2, int i3, boolean flag2, InventoryTransactions.Taken taken) {
        lmb_restoreFromSlot_0(flag, mc, i, i2, i3, flag2, taken);
    }

    public static void writeValue689(
        Minecraft mc, LocalPlayer player, List list, int[] ints, int i, int i2, boolean flag, InventoryTransactions.Taken taken
    ) {
        lmb_restoreFromBundles_0(mc, player, list, ints, i, i2, flag, taken);
    }

    public static void writeValue690(
        boolean flag, Minecraft mc, int i, int i2, LocalPlayer player, int i3, InventoryTransactions.Taken taken, boolean flag2
    ) {
        lmb_restoreNestedBundle_0(flag, mc, i, i2, player, i3, taken, flag2);
    }

    public static void writeValue691(Minecraft mc, LocalPlayer player, InventoryTransactions.BundledStack bundledStack, int i, ItemStack stack) {
        lmb_equipFromBundle_0(mc, player, bundledStack, i, stack);
    }

    public record BundledStack(int slot, int index, ItemStack stack) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public int slot() {
            return slotImpl(this);
        }

        public int index() {
            return indexImpl(this);
        }

        public ItemStack stack() {
            return (ItemStack)stackImpl(this);
        }

        private static String buildText120(InventoryTransactions.BundledStack bundledStack) {
            return RecordSupport.toString(bundledStack, InventoryTransactions.BundledStack.class, "slot;index;stack", "1:slot\n1:index\n1:stack");
        }

        private static int calcNum296(InventoryTransactions.BundledStack bundledStack) {
            return RecordSupport.hashCode(bundledStack, InventoryTransactions.BundledStack.class, "slot;index;stack", "1:slot\n1:index\n1:stack");
        }

        private static boolean evalCheck571(InventoryTransactions.BundledStack bundledStack, Object obj) {
            return RecordSupport.equals(bundledStack, obj, InventoryTransactions.BundledStack.class, "slot;index;stack", "1:slot\n1:index\n1:stack");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck571((InventoryTransactions.BundledStack)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum296((InventoryTransactions.BundledStack)instance);
        }

        public static int indexImpl(Object instance) {
            return ((InventoryTransactions.BundledStack)instance).index;
        }

        public static int slotImpl(Object instance) {
            return ((InventoryTransactions.BundledStack)instance).slot;
        }

        public static Object stackImpl(Object instance) {
            return ((InventoryTransactions.BundledStack)instance).stack;
        }

        public static Object toStringImpl(Object instance) {
            return buildText120((InventoryTransactions.BundledStack)instance);
        }

        public static Object resolveObject508(Object obj) {
            Object obj2 = obj;
            ArrayList list = new ArrayList();

            for (int i = 9; i <= 45; i++) {
                ItemStack item = ((LocalPlayer)obj2).inventoryMenu.getSlot(i).getItem();
                if (InventoryTransactions.evalCheck381(item)) {
                    DataComponentType bundleContents = DataComponents.BUNDLE_CONTENTS;
                    Object obj3 = item.get(bundleContents);
                    BundleContents bundleContents2 = (BundleContents)obj3;
                    if (bundleContents2 != null) {
                        int obj4 = 0;

                        while (true) {
                            int obj5 = bundleContents2.size();
                            if (obj4 >= obj5) {
                                break;
                            }

                            Object obj6 = bundleContents2.items().get(obj4);
                            ItemStack stack = ((ItemStackTemplate)obj6).create();
                            InventoryTransactions.BundledStack bundledStack = new InventoryTransactions.BundledStack(i, obj4, stack);
                            list.add(bundledStack);
                            obj4++;
                        }
                    }
                }
            }

            return list;
        }
    }

    public record GridTake(int bundle, int hotbar, int craft) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public int bundle() {
            return bundleImpl(this);
        }

        public int hotbar() {
            return hotbarImpl(this);
        }

        public int craft() {
            return craftImpl(this);
        }

        private static String buildText41(InventoryTransactions.GridTake gridTake) {
            return RecordSupport.toString(gridTake, InventoryTransactions.GridTake.class, "bundle;hotbar;craft", "1:bundle\n1:hotbar\n1:craft");
        }

        private static int calcNum208(InventoryTransactions.GridTake gridTake) {
            return RecordSupport.hashCode(gridTake, InventoryTransactions.GridTake.class, "bundle;hotbar;craft", "1:bundle\n1:hotbar\n1:craft");
        }

        private static boolean evalCheck502(InventoryTransactions.GridTake gridTake, Object obj) {
            return RecordSupport.equals(gridTake, obj, InventoryTransactions.GridTake.class, "bundle;hotbar;craft", "1:bundle\n1:hotbar\n1:craft");
        }

        public static int bundleImpl(Object instance) {
            return ((InventoryTransactions.GridTake)instance).bundle;
        }

        public static int craftImpl(Object instance) {
            return ((InventoryTransactions.GridTake)instance).craft;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck502((InventoryTransactions.GridTake)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum208((InventoryTransactions.GridTake)instance);
        }

        public static int hotbarImpl(Object instance) {
            return ((InventoryTransactions.GridTake)instance).hotbar;
        }

        public static Object toStringImpl(Object instance) {
            return buildText41((InventoryTransactions.GridTake)instance);
        }
    }

    public record ParkedPart(int bundleMenuSlot, int count) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public int bundleMenuSlot() {
            return bundleMenuSlotImpl(this);
        }

        public int count() {
            return countImpl(this);
        }

        private static String buildText88(InventoryTransactions.ParkedPart parkedPart) {
            return RecordSupport.toString(parkedPart, InventoryTransactions.ParkedPart.class, "bundleMenuSlot;count", "1:bundleMenuSlot\n1:count");
        }

        private static int calcNum242(InventoryTransactions.ParkedPart parkedPart) {
            return RecordSupport.hashCode(parkedPart, InventoryTransactions.ParkedPart.class, "bundleMenuSlot;count", "1:bundleMenuSlot\n1:count");
        }

        private static boolean evalCheck578(InventoryTransactions.ParkedPart parkedPart, Object obj) {
            return RecordSupport.equals(parkedPart, obj, InventoryTransactions.ParkedPart.class, "bundleMenuSlot;count", "1:bundleMenuSlot\n1:count");
        }

        public static int bundleMenuSlotImpl(Object instance) {
            return ((InventoryTransactions.ParkedPart)instance).bundleMenuSlot;
        }

        public static int countImpl(Object instance) {
            return ((InventoryTransactions.ParkedPart)instance).count;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck578((InventoryTransactions.ParkedPart)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum242((InventoryTransactions.ParkedPart)instance);
        }

        public static Object toStringImpl(Object instance) {
            return buildText88((InventoryTransactions.ParkedPart)instance);
        }
    }

    public enum ParkingKind {
        NONE,
        SLOT,
        BUNDLE,
        NESTED_BUNDLE;

        public static Object resolveObject733(Object obj) {
            Enum obj2 = Enum.valueOf(InventoryTransactions.ParkingKind.class, (String)obj);
            return (InventoryTransactions.ParkingKind)obj2;
        }

        public static Object resolveObject42() {
            return (InventoryTransactions.ParkingKind[])values().clone();
        }

        public static Object resolveObject300() {
            InventoryTransactions.ParkingKind[] obj = new InventoryTransactions.ParkingKind[4];
            InventoryTransactions.ParkingKind none = NONE;
            obj[0] = none;
            InventoryTransactions.ParkingKind slot = SLOT;
            obj[1] = slot;
            InventoryTransactions.ParkingKind bundle = BUNDLE;
            obj[2] = bundle;
            InventoryTransactions.ParkingKind nestedBundle = NESTED_BUNDLE;
            obj[3] = nestedBundle;
            return obj;
        }
    }

    public record Taken(
        int slot,
        int bundle,
        InventoryTransactions.ParkingKind kind,
        int parkingMenuSlot,
        int swapMenuSlot,
        ItemStack parked,
        ItemStack swappedHotbar,
        List<InventoryTransactions.ParkedPart> bundleParts
    ) {
        public boolean needsRestore() {
            return needsRestoreImpl(this);
        }

        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public int slot() {
            return slotImpl(this);
        }

        public int bundle() {
            return bundleImpl(this);
        }

        public InventoryTransactions.ParkingKind kind() {
            return (InventoryTransactions.ParkingKind)kindImpl(this);
        }

        public int parkingMenuSlot() {
            return parkingMenuSlotImpl(this);
        }

        public int swapMenuSlot() {
            return swapMenuSlotImpl(this);
        }

        public ItemStack parked() {
            return (ItemStack)parkedImpl(this);
        }

        public ItemStack swappedHotbar() {
            return (ItemStack)swappedHotbarImpl(this);
        }

        public List<InventoryTransactions.ParkedPart> bundleParts() {
            return (List<InventoryTransactions.ParkedPart>)bundlePartsImpl(this);
        }

        private static String buildText26(InventoryTransactions.Taken taken) {
            return RecordSupport.toString(
                taken,
                InventoryTransactions.Taken.class,
                "slot;bundle;kind;parkingMenuSlot;swapMenuSlot;parked;swappedHotbar;bundleParts",
                "1:slot\n1:bundle\n1:kind\n1:parkingMenuSlot\n1:swapMenuSlot\n1:parked\n1:swappedHotbar\n1:bundleParts"
            );
        }

        private static int calcNum234(InventoryTransactions.Taken taken) {
            return RecordSupport.hashCode(
                taken,
                InventoryTransactions.Taken.class,
                "slot;bundle;kind;parkingMenuSlot;swapMenuSlot;parked;swappedHotbar;bundleParts",
                "1:slot\n1:bundle\n1:kind\n1:parkingMenuSlot\n1:swapMenuSlot\n1:parked\n1:swappedHotbar\n1:bundleParts"
            );
        }

        private static boolean evalCheck551(InventoryTransactions.Taken taken, Object obj) {
            return RecordSupport.equals(
                taken,
                obj,
                InventoryTransactions.Taken.class,
                "slot;bundle;kind;parkingMenuSlot;swapMenuSlot;parked;swappedHotbar;bundleParts",
                "1:slot\n1:bundle\n1:kind\n1:parkingMenuSlot\n1:swapMenuSlot\n1:parked\n1:swappedHotbar\n1:bundleParts"
            );
        }

        public static int bundleImpl(Object instance) {
            return ((InventoryTransactions.Taken)instance).bundle;
        }

        public static Object bundlePartsImpl(Object instance) {
            return ((InventoryTransactions.Taken)instance).bundleParts;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck551((InventoryTransactions.Taken)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum234((InventoryTransactions.Taken)instance);
        }

        public static Object kindImpl(Object instance) {
            return ((InventoryTransactions.Taken)instance).kind;
        }

        public static boolean needsRestoreImpl(Object instance) {
            InventoryTransactions.ParkingKind kind = ((InventoryTransactions.Taken)instance).kind;
            InventoryTransactions.ParkingKind none = InventoryTransactions.ParkingKind.NONE;
            return kind != none;
        }

        public static Object parkedImpl(Object instance) {
            return ((InventoryTransactions.Taken)instance).parked;
        }

        public static int parkingMenuSlotImpl(Object instance) {
            return ((InventoryTransactions.Taken)instance).parkingMenuSlot;
        }

        public static int slotImpl(Object instance) {
            return ((InventoryTransactions.Taken)instance).slot;
        }

        public static int swapMenuSlotImpl(Object instance) {
            return ((InventoryTransactions.Taken)instance).swapMenuSlot;
        }

        public static Object swappedHotbarImpl(Object instance) {
            return ((InventoryTransactions.Taken)instance).swappedHotbar;
        }

        public static Object toStringImpl(Object instance) {
            return buildText26((InventoryTransactions.Taken)instance);
        }
    }
}
