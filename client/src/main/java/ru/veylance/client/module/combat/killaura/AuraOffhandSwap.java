package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.util.AnarchyServerContext;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.util.ContainerClickPackets;
import ru.veylance.client.util.ItemAttackDamage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class AuraOffhandSwap {
    private static final int count534 = 1;
    private Object player;
    private Object menu;
    private Object state229;
    private ItemStack swappedStack;
    private Object state230;
    private int count535;
    private int count536;

    public AuraOffhandSwap() {
        this.swappedStack = ItemStack.EMPTY;

    }

    public void update69(LocalPlayer player2) {
        execStep939(this, player2);
    }

    public boolean check104(AttackAuraModule attackAuraModule, LocalPlayer player2) {
        return runStep98(this, attackAuraModule, player2);
    }

    public boolean check105(LocalPlayer player2) {
        return runStep58(this, player2);
    }

    public void update68(AttackAuraModule attackAuraModule, LocalPlayer player2) {
        execStep138(this, attackAuraModule, player2);
    }

    public void update66(LocalPlayer player2) {
        execStep166(this, player2);
    }

    public void update67(LocalPlayer player2) {
        execStep268(this, player2);
    }

    public void reset(LocalPlayer player) {
        resetImpl(this, player);
    }

    public static void resetImpl(Object instance, Object obj) {
        ((AuraOffhandSwap)instance).state230 = null;
        execStep344(instance, obj);
    }

    public static void execStep166(Object obj, Object obj2) {
        if (((AuraOffhandSwap)obj).state229 != null) {
            if (AnarchyServerContext.isFuntime() && AnarchyServerContext.anarchy() > 100) {
                return;
            }

            execStep344(obj, obj2);
        }
    }

    public static void execStep268(Object obj, Object obj2) {
        execStep344(obj, obj2);
    }

    public static void execStep138(Object obj, Object obj2, Object obj3) {
        Object obj4 = ((BooleanSetting)AttackAuraModule.resolveObject492(obj2)).getValue();
        if ((Boolean)obj4 && ((AuraOffhandSwap)obj).state229 == null) {
            Object obj5 = resolveObject257(obj3);
            if (obj5 != null) {
                ItemStack swappedStack = ((Slot)obj5).getItem().copy();
                ((AuraOffhandSwap)obj).swappedStack = swappedStack;
                execStep7(obj3, obj5);
                ((AuraOffhandSwap)obj).player = obj3;
                AbstractContainerMenu menu = ((LocalPlayer)obj3).containerMenu;
                ((AuraOffhandSwap)obj).menu = menu;
                ((AuraOffhandSwap)obj).state229 = obj5;
                ((AuraOffhandSwap)obj).state230 = null;
            }
        }
    }

    public static void execStep939(Object obj, Object obj2) {
        execStep344(obj, obj2);
        if (!evalCheck60(obj, obj2)) {
            ((AuraOffhandSwap)obj).state230 = null;
        }
    }

    public static boolean runStep98(Object obj, Object obj2, Object obj3) {
        Object obj4 = ((BooleanSetting)AttackAuraModule.resolveObject492(obj2)).getValue();
        if (!(Boolean)obj4 || ((AuraOffhandSwap)obj).state229 != null || resolveObject257(obj3) == null) {
            ((AuraOffhandSwap)obj).state230 = null;
            return true;
        }

        if (evalCheck60(obj, obj3)) {
            int tickCount = ((LocalPlayer)obj3).tickCount;
            ((AuraOffhandSwap)obj).count536 = tickCount;
            int tickCount2 = ((LocalPlayer)obj3).tickCount;
            int i = ((AuraOffhandSwap)obj).count535;
            int i2 = tickCount2 - i;
            return i2 >= 1;
        }

        if (evalCheck234(obj3)) {
            return true;
        }

        ((AuraOffhandSwap)obj).state230 = obj3;
        int tickCount3 = ((LocalPlayer)obj3).tickCount;
        ((AuraOffhandSwap)obj).count536 = tickCount3;
        ((AuraOffhandSwap)obj).count535 = tickCount3;
        return false;
    }

    public static boolean runStep58(Object obj, Object obj2) {
        return ((AuraOffhandSwap)obj).player == obj2 && ((AuraOffhandSwap)obj).state229 != null ? true : evalCheck60(obj, obj2) & true;
    }

    public static void execStep7(Object obj, Object obj2) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gameMode != null) {
            MultiPlayerGameMode gameMode = minecraft.gameMode;
            int containerId = ((LocalPlayer)obj).containerMenu.containerId;
            int index = ((Slot)obj2).index;
            ContainerInput swap = ContainerInput.SWAP;
            gameMode.handleContainerInput(containerId, index, 40, swap, (Player)obj);
        }
    }

    public static boolean evalCheck60(Object obj, Object obj2) {
        if (obj2 != null && ((AuraOffhandSwap)obj).state230 == obj2) {
            int tickCount = ((LocalPlayer)obj2).tickCount;
            int i = ((AuraOffhandSwap)obj).count536;
            int i2 = tickCount - i;
            int tickCount2 = ((LocalPlayer)obj2).tickCount;
            int i3 = ((AuraOffhandSwap)obj).count535;
            return tickCount2 >= i3 && i2 >= 0 && i2 <= 1;
        } else {
            return false;
        }
    }

    public static Object resolveObject257(Object obj) {
        AbstractContainerMenu containerMenu = ((LocalPlayer)obj).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)obj).inventoryMenu;
        if (containerMenu != inventoryMenu) {
            return null;
        }

        InventoryMenu inventoryMenu2 = ((LocalPlayer)obj).inventoryMenu;
        ItemStack offhandItem = ((LocalPlayer)obj).getOffhandItem();
        EquipmentSlot offhand = EquipmentSlot.OFFHAND;
        double d = ItemAttackDamage.maxAttackModifier(offhandItem, offhand, 0.0);
        int selectedSlot = ((LocalPlayer)obj).getInventory().getSelectedSlot();
        int i = 36 + selectedSlot;
        Slot slot2 = null;

        for (int i2 = 9; i2 < 45; i2++) {
            if (i2 != i) {
                Slot slot = inventoryMenu2.getSlot(i2);
                ItemStack item = slot.getItem();
                EquipmentSlot offhand2 = EquipmentSlot.OFFHAND;
                double d2 = ItemAttackDamage.maxAttackModifier(item, offhand2, 0.0);
                int i3 = d2 != d ? (!Double.isNaN(d2) && !Double.isNaN(d) ? Double.compare(d2, d) : 1) : 0;
                if (i3 > 0) {
                    d = d2;
                    slot2 = slot;
                }
            }
        }

        return slot2;
    }

    public static void execStep344(Object obj, Object obj2) {
        Object obj3;
        ItemStack stack;
        boolean flag;
        label22: {
            obj3 = ((AuraOffhandSwap)obj).state229;
            stack = ((AuraOffhandSwap)obj).swappedStack;
            if (((AuraOffhandSwap)obj).player == obj2 && obj2 != null) {
                Object menu = ((AuraOffhandSwap)obj).menu;
                AbstractContainerMenu containerMenu = ((LocalPlayer)obj2).containerMenu;
                if (menu == containerMenu) {
                    flag = true;
                    break label22;
                }
            }

            flag = false;
        }

        ((AuraOffhandSwap)obj).player = null;
        ((AuraOffhandSwap)obj).menu = null;
        ((AuraOffhandSwap)obj).state229 = null;
        ItemStack swappedStack = ItemStack.EMPTY;
        ((AuraOffhandSwap)obj).swappedStack = swappedStack;
        if (obj3 != null && flag && ItemStack.isSameItemSameComponents(((LocalPlayer)obj2).getOffhandItem(), stack)) {
            execStep7(obj2, obj3);
            int containerId = ((LocalPlayer)obj2).containerMenu.containerId;
            ContainerClickPackets.closeContainer((LocalPlayer)obj2, containerId);
        }
    }

    public static boolean evalCheck234(Object obj) {
        Input keyPresses = ((LocalPlayer)obj).input.keyPresses;
        if (keyPresses.forward()) {
            return false;
        }

        if (keyPresses.backward()) {
            return false;
        }

        if (keyPresses.left()) {
            return false;
        }

        if (keyPresses.right()) {
            return false;
        }

        double obj2 = ((LocalPlayer)obj).getDeltaMovement().horizontalDistanceSqr();
        int i = obj2 != 1.0E-4 ? (!Double.isNaN(obj2) && !Double.isNaN(1.0E-4) ? Double.compare(obj2, 1.0E-4) : 1) : 0;
        return i < 0;
    }
}
