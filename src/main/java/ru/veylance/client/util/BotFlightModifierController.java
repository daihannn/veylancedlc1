package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.LookRotation;
import ru.veylance.client.module.combat.killaura.RotationController;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class BotFlightModifierController {
    private static final int count876 = 44;
    private static final int count877 = 8;
    private static final int count878 = 4;
    private static final long stamp256 = 2500L;
    private static final long stamp257 = 2600L;
    private static final long stamp258 = 12000L;
    private static final long stamp259 = 900L;
    private static final long stamp260 = 8000L;
    private static final long stamp261 = 100L;
    public final WardenModifierTimers modifierTimers;
    private final Object rotationOwner;
    private final MillisTimer commandTimer;
    private final MillisTimer admissionTimer;
    private final MillisTimer activationTimer;
    private final MillisTimer inventoryTimer;
    private boolean started;
    private boolean activationPending;
    private boolean activationObserved;
    private int activationAttempts;
    private int previousModifierCount;
    private String status;
    private String failure;

    public BotFlightModifierController(Object obj) {
        this.modifierTimers = new WardenModifierTimers();
        this.commandTimer = new MillisTimer();
        this.admissionTimer = new MillisTimer();
        this.activationTimer = new MillisTimer();
        this.inventoryTimer = new MillisTimer();
        this.previousModifierCount = -1;
        this.status = "";
        this.failure = "";
        this.rotationOwner = obj;
    }

    public void reset() {
        resetImpl(this);
    }

    public void cancel() {
        cancelImpl(this);
    }

    public String status() {
        return (String)statusImpl(this);
    }

    public String failure() {
        return (String)failureImpl(this);
    }

    public boolean modifierActive() {
        return modifierActiveImpl(this);
    }

    public BotFlightModifierController.State tick(Minecraft minecraft, boolean flightAllowed) {
        return (BotFlightModifierController.State)tickImpl(this, minecraft, flightAllowed);
    }

    public static void cancelImpl(Object instance) {
        WardenModifierTimers.markPendingImpl(((BotFlightModifierController)instance).modifierTimers, null);
        resetImpl(instance);
    }

    public static Object statusImpl(Object instance) {
        return ((BotFlightModifierController)instance).status;
    }

    public static Object failureImpl(Object instance) {
        return ((BotFlightModifierController)instance).failure;
    }

    public static boolean modifierActiveImpl(Object instance) {
        WardenModifierTimers modifierTimers = ((BotFlightModifierController)instance).modifierTimers;
        Item feather = Items.FEATHER;
        return WardenModifierTimers.activeImpl(modifierTimers, feather);
    }

    public static void resetImpl(Object instance) {
        ((BotFlightModifierController)instance).started = false;
        ((BotFlightModifierController)instance).activationPending = false;
        ((BotFlightModifierController)instance).activationObserved = false;
        ((BotFlightModifierController)instance).activationAttempts = 0;
        ((BotFlightModifierController)instance).previousModifierCount = -1;
        ((BotFlightModifierController)instance).failure = "";
    }

    public static Object tickImpl(Object instance, Object minecraft, boolean flightAllowed) {
        boolean obj = flightAllowed;
        LocalPlayer player = ((Minecraft)minecraft).player;
        if (obj) {
            resetImpl(instance);
            return BotFlightModifierController.State.allowed;
        }

        if (!((BotFlightModifierController)instance).started) {
            ((BotFlightModifierController)instance).started = true;
            MillisTimer.resetImpl(((BotFlightModifierController)instance).admissionTimer);
            MillisTimer.setElapsedMillisImpl(((BotFlightModifierController)instance).commandTimer, 2500L);
        }

        if (((BotFlightModifierController)instance).activationPending) {
            int obj2;
            boolean flag;
            label96: {
                obj2 = GlowstoneInventory.computeIndex127(player.inventoryMenu, 9, 45);
                if (((BotFlightModifierController)instance).previousModifierCount >= 0) {
                    int previousModifierCount = ((BotFlightModifierController)instance).previousModifierCount;
                    if (obj2 < previousModifierCount) {
                        flag = true;
                        break label96;
                    }
                }

                flag = false;
            }

            WardenModifierTimers modifierTimers = ((BotFlightModifierController)instance).modifierTimers;
            Item feather = Items.FEATHER;
            boolean activeResult = WardenModifierTimers.activeImpl(modifierTimers, feather);
            if (!activeResult && !flag) {
                if (MillisTimer.hasElapsedImpl(((BotFlightModifierController)instance).activationTimer, 8000L)
                    || ((BotFlightModifierController)instance).activationAttempts >= 4
                        && MillisTimer.hasElapsedImpl(((BotFlightModifierController)instance).activationTimer, 2700L)) {
                    ((BotFlightModifierController)instance).failure = "Сервер не подтвердил активацию модификатора полёта";
                    return BotFlightModifierController.State.failed;
                }

                if (!MillisTimer.hasElapsedImpl(((BotFlightModifierController)instance).activationTimer, 900L)
                    || ((BotFlightModifierController)instance).activationAttempts >= 4
                    || obj2 <= 0) {
                    ((BotFlightModifierController)instance).status = "Жду активацию модификатора полёта";
                    return BotFlightModifierController.State.working;
                }

                ((BotFlightModifierController)instance).activationPending = false;
            } else {
                ((BotFlightModifierController)instance).activationPending = false;
                ((BotFlightModifierController)instance).activationObserved = true;
                MillisTimer.resetImpl(((BotFlightModifierController)instance).admissionTimer);
                MillisTimer.setElapsedMillisImpl(((BotFlightModifierController)instance).commandTimer, 2500L);
            }
        }

        if (MillisTimer.pollImpl(((BotFlightModifierController)instance).commandTimer, 2500L)) {
            QueuedCommandScheduler.sendDirect(player.connection, "fly", (Runnable)null);
        }

        if (!((BotFlightModifierController)instance).activationObserved) {
            WardenModifierTimers modifierTimers2 = ((BotFlightModifierController)instance).modifierTimers;
            Item feather2 = Items.FEATHER;
            if (!WardenModifierTimers.activeImpl(modifierTimers2, feather2)) {
                if (!MillisTimer.hasElapsedImpl(((BotFlightModifierController)instance).admissionTimer, 2600L)
                    && ((BotFlightModifierController)instance).activationAttempts == 0) {
                    ((BotFlightModifierController)instance).status = "Включаю /fly";
                    return BotFlightModifierController.State.working;
                }

                int obj3 = -1;

                for (int i = 9; i < 45 && obj3 < 0; i++) {
                    if (GlowstoneInventory.check165(player.inventoryMenu.getSlot(i).getItem())) {
                        obj3 = i;
                    }
                }

                if (obj3 < 0) {
                    return BotFlightModifierController.State.missing_modifier;
                }

                ((BotFlightModifierController)instance).status = "Активирую модификатор полёта";
                if (activateModifierImpl(instance, minecraft, player, obj3)) {
                    ((BotFlightModifierController)instance).activationPending = true;
                    MillisTimer.resetImpl(((BotFlightModifierController)instance).activationTimer);
                }

                return BotFlightModifierController.State.working;
            }
        }

        if (MillisTimer.hasElapsedImpl(((BotFlightModifierController)instance).admissionTimer, 12000L)) {
            ((BotFlightModifierController)instance).failure = "Модификатор полёта активен, но сервер не включил /fly";
            return BotFlightModifierController.State.failed;
        } else {
            ((BotFlightModifierController)instance).status = "Включаю /fly";
            return BotFlightModifierController.State.working;
        }
    }

    public static boolean activateModifierImpl(Object instance, Object minecraft, Object player, int slot) {
        AbstractContainerMenu containerMenu = ((LocalPlayer)player).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)player).inventoryMenu;
        if (containerMenu != inventoryMenu) {
            ((LocalPlayer)player).closeContainer();
            MillisTimer.resetImpl(((BotFlightModifierController)instance).inventoryTimer);
            return false;
        }

        if (!((LocalPlayer)player).inventoryMenu.getCarried().isEmpty()) {
            return false;
        }

        if (!GlowstoneInventory.check165(((LocalPlayer)player).inventoryMenu.getSlot(44).getItem())) {
            MultiPlayerGameMode gameMode = ((Minecraft)minecraft).gameMode;
            ContainerInput swap = ContainerInput.SWAP;
            gameMode.handleContainerInput(0, slot, 8, swap, (Player)player);
            ClientPacketListener connection = ((LocalPlayer)player).connection;
            ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(0);
            connection.send(serverboundContainerClosePacket);
            MillisTimer.resetImpl(((BotFlightModifierController)instance).inventoryTimer);
            return false;
        }

        if (((LocalPlayer)player).getInventory().getSelectedSlot() != 8) {
            ((LocalPlayer)player).getInventory().setSelectedSlot(8);
            HotbarSlotSync.sync((Minecraft)minecraft, 8);
            MillisTimer.resetImpl(((BotFlightModifierController)instance).inventoryTimer);
            return false;
        }

        if (!MillisTimer.hasElapsedImpl(((BotFlightModifierController)instance).inventoryTimer, 100L)) {
            return false;
        }

        int previousModifierCount = GlowstoneInventory.computeIndex127(((LocalPlayer)player).inventoryMenu, 9, 45);
        ((BotFlightModifierController)instance).previousModifierCount = previousModifierCount;
        int activationAttempts = ((BotFlightModifierController)instance).activationAttempts + 1;
        ((BotFlightModifierController)instance).activationAttempts = activationAttempts;
        MillisTimer.resetImpl(((BotFlightModifierController)instance).inventoryTimer);
        boolean flag = RotationController.check280((LocalPlayer)player);
        float f;
        if (flag) {
            f = RotationController.yaw();
        } else {
            f = ((LocalPlayer)player).getYRot();
        }

        LookRotation lookRotation = new LookRotation(90.0F, f);
        RotationController.setOwnedRotation(((BotFlightModifierController)instance).rotationOwner, (LocalPlayer)player, f, 90.0F, 2);
        ClientPacketListener connection2 = ((LocalPlayer)player).connection;
        Input input = new Input(false, false, false, false, false, true, false);
        ServerboundPlayerInputPacket serverboundPlayerInputPacket = new ServerboundPlayerInputPacket(input);
        connection2.send(serverboundPlayerInputPacket);
        WardenModifierTimers modifierTimers = ((BotFlightModifierController)instance).modifierTimers;
        Item feather = Items.FEATHER;
        WardenModifierTimers.markPendingImpl(modifierTimers, feather);
        BlockInteractionPackets.use_item((Minecraft)minecraft, lookRotation);
        ClientPacketListener connection3 = ((LocalPlayer)player).connection;
        Input keyPresses = ((LocalPlayer)player).input.keyPresses;
        ServerboundPlayerInputPacket serverboundPlayerInputPacket2 = new ServerboundPlayerInputPacket(keyPresses);
        connection3.send(serverboundPlayerInputPacket2);
        return true;
    }

    public enum State {
        allowed,
        working,
        missing_modifier,
        failed;

        public static Object resolveObject34(Object obj) {
            Enum obj2 = Enum.valueOf(BotFlightModifierController.State.class, (String)obj);
            return (BotFlightModifierController.State)obj2;
        }

        public static Object resolveObject633() {
            return (BotFlightModifierController.State[])values().clone();
        }

        public static Object resolveObject476() {
            BotFlightModifierController.State[] obj = new BotFlightModifierController.State[4];
            BotFlightModifierController.State allowed2 = allowed;
            obj[0] = allowed2;
            BotFlightModifierController.State working2 = working;
            obj[1] = working2;
            BotFlightModifierController.State missing_modifier2 = missing_modifier;
            obj[2] = missing_modifier2;
            BotFlightModifierController.State failed2 = failed;
            obj[3] = failed2;
            return obj;
        }
    }
}
