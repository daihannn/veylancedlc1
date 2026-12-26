package ru.veylance.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

public final class ContainerTransferSession {
    private final MillisTimer contentTimer;
    private final MillisTimer openRetryTimer;
    private final MillisTimer transferTimer;
    private volatile boolean active;
    private int containerId;
    private int containerSlots;
    private int pendingSlot;
    private ItemStack pendingStack;
    private boolean contentReceived;
    private String failure;

    public ContainerTransferSession() {
        this.contentTimer = new MillisTimer();
        this.openRetryTimer = new MillisTimer();
        this.transferTimer = new MillisTimer();
        this.containerId = -1;
        this.pendingSlot = -1;
        this.pendingStack = ItemStack.EMPTY;
        this.failure = "";
    }

    public void begin() {
        beginImpl(this);
    }

    public boolean active() {
        return activeImpl(this);
    }

    public boolean ready() {
        return readyImpl(this);
    }

    public int containerSlots() {
        return containerSlotsImpl(this);
    }

    public String failure() {
        return (String)failureImpl(this);
    }

    public boolean pollOpenRetry() {
        return pollOpenRetryImpl(this);
    }

    public void onPacket(Minecraft minecraft, Packet packet) {
        onPacketImpl(this, minecraft, packet);
    }

    public void tick(Minecraft minecraft) {
        tickImpl(this, minecraft);
    }

    public void quickMove(Minecraft minecraft, int slot) {
        quickMoveImpl(this, minecraft, slot);
    }

    public void close(Minecraft minecraft) {
        closeImpl(this, minecraft);
    }

    public void reset(Minecraft minecraft) {
        resetImpl(this, minecraft);
    }

    public static boolean activeImpl(Object instance) {
        return ((ContainerTransferSession)instance).active;
    }

    public static boolean readyImpl(Object instance) {
        return ((ContainerTransferSession)instance).active
            && ((ContainerTransferSession)instance).contentReceived
            && ((ContainerTransferSession)instance).pendingSlot < 0;
    }

    public static void resetImpl(Object instance, Object minecraft) {
        closeImpl(instance, minecraft);
        ((ContainerTransferSession)instance).failure = "";
    }

    public static void beginImpl(Object instance) {
        ((ContainerTransferSession)instance).containerId = -1;
        ((ContainerTransferSession)instance).pendingSlot = -1;
        ((ContainerTransferSession)instance).contentReceived = false;
        ItemStack empty = ItemStack.EMPTY;
        ((ContainerTransferSession)instance).pendingStack = empty;
        ((ContainerTransferSession)instance).failure = "";
        MillisTimer.resetImpl(((ContainerTransferSession)instance).contentTimer);
        MillisTimer.setElapsedMillisImpl(((ContainerTransferSession)instance).openRetryTimer, 250L);
        ((ContainerTransferSession)instance).active = true;
    }

    public static void closeImpl(Object instance, Object minecraft) {
        ((ContainerTransferSession)instance).active = false;
        if (((Minecraft)minecraft).player != null && ((ContainerTransferSession)instance).containerId >= 0) {
            int containerId = ((Minecraft)minecraft).player.containerMenu.containerId;
            int containerId2 = ((ContainerTransferSession)instance).containerId;
            if (containerId == containerId2) {
                ((Minecraft)minecraft).player.closeContainer();
            }
        }
    }

    public static int containerSlotsImpl(Object instance) {
        return ((ContainerTransferSession)instance).containerSlots;
    }

    public static Object failureImpl(Object instance) {
        return ((ContainerTransferSession)instance).failure;
    }

    public static void onPacketImpl(Object instance, Object minecraft, Object packet) {
        if (((ContainerTransferSession)instance).active) {
            boolean obj = packet instanceof ClientboundOpenScreenPacket;
            if (obj) {
                ClientboundOpenScreenPacket obj2 = (ClientboundOpenScreenPacket)packet;
                AbstractContainerMenu containerMenu = ((Minecraft)minecraft).player.containerMenu;
                boolean flag = containerMenu instanceof ChestMenu;
                if (flag) {
                    ChestMenu obj3 = (ChestMenu)containerMenu;
                    int containerId = obj2.getContainerId();
                    ((ContainerTransferSession)instance).containerId = containerId;
                    int containerSlots = obj3.getRowCount() * 9;
                    ((ContainerTransferSession)instance).containerSlots = containerSlots;
                    ((ContainerTransferSession)instance).contentReceived = false;
                    ((ContainerTransferSession)instance).pendingSlot = -1;
                    MillisTimer.resetImpl(((ContainerTransferSession)instance).contentTimer);
                }
            }

            boolean obj4 = packet instanceof ClientboundContainerSetContentPacket;
            if (obj4) {
                ClientboundContainerSetContentPacket obj5 = (ClientboundContainerSetContentPacket)packet;
                int i = obj5.containerId();
                int containerId2 = ((ContainerTransferSession)instance).containerId;
                if (i == containerId2) {
                    int obj6 = obj5.items().size();
                    int i2 = ((ContainerTransferSession)instance).containerSlots + 36;
                    boolean contentReceived = obj6 >= i2;
                    ((ContainerTransferSession)instance).contentReceived = contentReceived;
                    MillisTimer.resetImpl(((ContainerTransferSession)instance).contentTimer);
                }
            }
        }
    }

    public static void quickMoveImpl(Object instance, Object minecraft, int slot) {
        if (readyImpl(instance)) {
            ((ContainerTransferSession)instance).pendingSlot = slot;
            ItemStack pendingStack = ((Minecraft)minecraft).player.containerMenu.getSlot(slot).getItem().copy();
            ((ContainerTransferSession)instance).pendingStack = pendingStack;
            MillisTimer.resetImpl(((ContainerTransferSession)instance).transferTimer);
            LocalPlayer player = ((Minecraft)minecraft).player;
            int containerId = ((ContainerTransferSession)instance).containerId;
            int stateId = ((Minecraft)minecraft).player.containerMenu.getStateId();
            ContainerInput quickMove = ContainerInput.QUICK_MOVE;
            ContainerClickPackets.sendClickWithState(player, containerId, stateId, slot, 0, quickMove);
        }
    }

    public static boolean pollOpenRetryImpl(Object instance) {
        return ((ContainerTransferSession)instance).active
            && ((ContainerTransferSession)instance).containerId < 0
            && MillisTimer.pollImpl(((ContainerTransferSession)instance).openRetryTimer, 250L);
    }

    public static void tickImpl(Object instance, Object minecraft) {
        if (((ContainerTransferSession)instance).active) {
            if (((ContainerTransferSession)instance).containerId >= 0) {
                int containerId = ((Minecraft)minecraft).player.containerMenu.containerId;
                int containerId2 = ((ContainerTransferSession)instance).containerId;
                if (containerId != containerId2) {
                    failImpl(instance, minecraft, "Сундук был закрыт до завершения переноса");
                    return;
                }
            }

            if (!((ContainerTransferSession)instance).contentReceived && MillisTimer.hasElapsedImpl(((ContainerTransferSession)instance).contentTimer, 2500L)) {
                failImpl(instance, minecraft, "Сервер не прислал содержимое сундука");
                return;
            }

            if (((ContainerTransferSession)instance).pendingSlot >= 0) {
                AbstractContainerMenu containerMenu = ((Minecraft)minecraft).player.containerMenu;
                int pendingSlot = ((ContainerTransferSession)instance).pendingSlot;
                ItemStack item = containerMenu.getSlot(pendingSlot).getItem();
                ItemStack pendingStack = ((ContainerTransferSession)instance).pendingStack;
                if (!ItemStack.matches(item, pendingStack)) {
                    ((ContainerTransferSession)instance).pendingSlot = -1;
                    ItemStack empty = ItemStack.EMPTY;
                    ((ContainerTransferSession)instance).pendingStack = empty;
                } else if (MillisTimer.hasElapsedImpl(((ContainerTransferSession)instance).transferTimer, 1500L)) {
                    failImpl(instance, minecraft, "Сервер не подтвердил перенос предмета");
                }
            }
        }
    }

    public static void failImpl(Object instance, Object minecraft, Object message) {
        ((ContainerTransferSession)instance).failure = (String)message;
        closeImpl(instance, minecraft);
    }
}
