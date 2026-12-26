package ru.veylance.client.util;

import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;

public final class InventoryHoldController {
    private static final long SWAP_DELAY_MILLIS = 100L;
    private static final int HOTBAR_MENU_OFFSET = 36;
    private final MillisTimer swapTimer;

    public InventoryHoldController() {
        this.swapTimer = new MillisTimer();
    }

    public static int find(LocalPlayer player, Predicate predicate) {
        return findImpl(player, predicate);
    }

    public boolean hold(Minecraft minecraft, LocalPlayer player, int slot) {
        return runStep107(this, minecraft, player, slot);
    }

    public boolean hold(Minecraft minecraft, LocalPlayer player, Predicate predicate) {
        return runStep91(this, minecraft, player, predicate);
    }

    public static int findImpl(Object player, Object predicate) {
        Object obj = player;
        Object obj2 = predicate;
        int selectedSlot = ((LocalPlayer)player).getInventory().getSelectedSlot();
        int i = 36 + selectedSlot;
        ItemStack item = ((LocalPlayer)player).inventoryMenu.getSlot(i).getItem();
        if (((Predicate)predicate).test(item)) {
            return i;
        }

        for (int i2 = 9; i2 < 45; i2++) {
            ItemStack item2 = ((LocalPlayer)obj).inventoryMenu.getSlot(i2).getItem();
            if (((Predicate)obj2).test(item2)) {
                return i2;
            }
        }

        return -1;
    }

    public static boolean runStep107(Object obj, Object obj2, Object obj3, int i) {
        int selectedSlot = ((LocalPlayer)obj3).getInventory().getSelectedSlot();
        int i2 = 36 + selectedSlot;
        if (i == i2) {
            return true;
        }

        AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
        if (containerMenu != inventoryMenu) {
            ((LocalPlayer)obj3).closeContainer();
            MillisTimer.resetImpl(((InventoryHoldController)obj).swapTimer);
            return false;
        }

        if (((LocalPlayer)obj3).inventoryMenu.getCarried().isEmpty() && MillisTimer.hasElapsedImpl(((InventoryHoldController)obj).swapTimer, 100L)) {
            if (i >= 36) {
                Inventory inventory = ((LocalPlayer)obj3).getInventory();
                int i3 = i - 36;
                inventory.setSelectedSlot(i3);
                int i4 = i - 36;
                HotbarSlotSync.sync((Minecraft)obj2, i4);
            } else {
                MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                ContainerInput swap = ContainerInput.SWAP;
                gameMode.handleContainerInput(0, i, selectedSlot, swap, (Player)obj3);
                ClientPacketListener connection = ((LocalPlayer)obj3).connection;
                ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(0);
                connection.send(serverboundContainerClosePacket);
            }

            MillisTimer.resetImpl(((InventoryHoldController)obj).swapTimer);
            return false;
        } else {
            return false;
        }
    }

    public static boolean runStep91(Object obj, Object obj2, Object obj3, Object obj4) {
        int findResult = findImpl(obj3, obj4);
        return findResult >= 0 && runStep107(obj, obj2, obj3, findResult);
    }
}
