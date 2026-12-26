package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;

public final class InventoryTransferHelpers {
    private InventoryTransferHelpers() {
    }

    public static boolean canAcceptStack(LocalPlayer player_arg, ItemStack stack_arg) {
        Object player = player_arg;
        Object stack = stack_arg;
        Object obj = player;
        Object obj2 = stack;
        if (((ItemStack)stack).isEmpty()) {
            return false;
        }

        int obj3 = 9;

        while (true) {
            if (obj3 >= 45) {
                return false;
            }

            ItemStack item = ((LocalPlayer)obj).inventoryMenu.getSlot(obj3).getItem();
            if (item.isEmpty()) {
                break;
            }

            if (ItemStack.isSameItemSameComponents(item, (ItemStack)obj2)) {
                int count = item.getCount();
                int maxStackSize = item.getMaxStackSize();
                if (count < maxStackSize) {
                    break;
                }
            }

            obj3++;
        }

        return true;
        }

    public static List matchingInventorySlots(LocalPlayer player_arg, Predicate predicate_arg) {
        Object player = player_arg;
        Object predicate = predicate_arg;
        Object obj = player;
        Object obj2 = predicate;
        ArrayList list = new ArrayList();

        for (int i = 0; i < 36; i++) {
            InventoryMenu inventoryMenu = ((LocalPlayer)obj).inventoryMenu;
            int i2 = i + 9;
            ItemStack item = inventoryMenu.getSlot(i2).getItem();
            if (((Predicate)obj2).test(item)) {
                Integer obj3 = i;
                list.add(obj3);
            }
        }

        return (List)(list);
        }

    public static List emptyInventoryAndOffhandSlots(LocalPlayer player_arg) {
        Object player = player_arg;
        Object obj = player;
        ArrayList list = new ArrayList();

        for (int i = 0; i < 37; i++) {
            InventoryMenu inventoryMenu = ((LocalPlayer)obj).inventoryMenu;
            int i2 = i + 9;
            if (inventoryMenu.getSlot(i2).getItem().isEmpty()) {
                Integer obj2 = i;
                list.add(obj2);
            }
        }

        return (List)(list);
        }

    public static void deposit(LocalPlayer player, AtomicInteger containerIds, int containerSlots, List sourceSlots, BiConsumer beforeDeposit) {
        depositImpl(player, containerIds, containerSlots, sourceSlots, beforeDeposit);
    }

    public static void clickTransferSequence(LocalPlayer player_arg, AtomicInteger containerIds_arg, int containerSlots, List sourceSlots_arg, List restoreSlots_arg) {
        Object player = player_arg;
        Object containerIds = containerIds_arg;
        Object sourceSlots = sourceSlots_arg;
        Object restoreSlots = restoreSlots_arg;
        Object obj = player;
        int i = containerSlots;
        int i2 = ((AtomicInteger)containerIds).incrementAndGet();

        for (Object obj2 : (List)sourceSlots) {
            int obj3 = (Integer)obj2;
            int i3 = i + obj3;
            ContainerInput pickup3 = ContainerInput.PICKUP;
            ContainerClickPackets.sendClick((LocalPlayer)obj, i2, i3, 0, pickup3);
        }

        for (int i4 = 0; i4 < i; i4++) {
            ContainerInput pickup = ContainerInput.PICKUP;
            ContainerClickPackets.sendClick((LocalPlayer)obj, i2, i4, 0, pickup);
        }

        for (Object obj4 : (List)restoreSlots) {
            int obj5 = (Integer)obj4;
            int i5 = i + obj5;
            ContainerInput pickup2 = ContainerInput.PICKUP;
            ContainerClickPackets.sendClick((LocalPlayer)obj, i2, i5, 0, pickup2);
        }
        }

    public static void depositImpl(Object player, Object containerIds, int containerSlots, Object sourceSlots, Object beforeDeposit) {
        Object obj = player;
        int i = containerSlots;
        int i2 = ((AtomicInteger)containerIds).incrementAndGet();
        Boolean flag = false;
        Integer i3 = containerSlots;
        ((BiConsumer)beforeDeposit).accept(flag, i3);

        for (Object obj2 : (List)sourceSlots) {
            int obj3 = (Integer)obj2;
            int i4 = i + obj3;
            ContainerInput pickup = ContainerInput.PICKUP;
            ContainerClickPackets.sendClick((LocalPlayer)obj, i2, i4, 0, pickup);
        }

        ContainerClickPackets.closeContainer((LocalPlayer)obj, i2);
    }

}
