package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.module.player.ClickActionModule;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.killaura.RotationController;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.InteractionResult.SwingSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.veylance.mixin.MultiPlayerGameModeAccessor1;

public final class ClickActionController {
    private static final long stamp358 = 400000000L;
    private final ClickActionModule clickActionModule1;
    private Object state511;
    private Object state512;
    private Object state513;
    private Object state514;
    private Object state515;
    private int count1026 = -1;
    private int count1027;
    private long stamp359;
    private Predicate predicate2;
    private static final Predicate predicate3;
    private BooleanSupplier booleanSupplier1;
    private ClickActionController.Phase phase12;
    private int count1028;
    private int count1029;
    private int count1030;
    private boolean enabled408;
    private boolean enabled409;
    private int count1031;
    private ItemStack itemStack10;
    private boolean enabled410;
    private long stamp360;
    private long stamp361;
    private int count1032;
    private long stamp362;
    private long stamp363;
    private Object state516;
    private boolean enabled411;
    private int count1033;
    private long stamp364;
    private long stamp365;
    private long stamp366;
    private long stamp367;
    private long stamp368;
    private long stamp369;
    private long stamp370;
    private long stamp371;
    private ItemStack itemStack11;
    private ItemStack itemStack12;
    private Object state517;
    private int count1034;
    private int count1035;
    private ItemStack itemStack13;
    private ItemStack itemStack14;
    private ItemStack itemStack15;
    private long stamp372;
    private boolean enabled412;
    private int count1036;
    private WindHopRotation windHopRotation;
    private float ratio1325;
    private float ratio1326;
    private int count1037;
    private float ratio1327;
    private boolean enabled413;
    private boolean enabled414;
    private boolean enabled415;
    private float ratio1328;
    private float ratio1329;
    private boolean enabled416;
    private static final long stamp373 = 50000000L;
    private boolean enabled417;
    private long stamp374;
    private long stamp375;
    private long stamp376;

    public ClickActionController(ClickActionModule clickActionModule) {
        this.predicate2 = predicate3;
        this.booleanSupplier1 = resolveBooleanSupplier61();
        this.phase12 = ClickActionController.Phase.IDLE;
        this.count1028 = -1;
        this.count1029 = -1;
        this.count1030 = -1;
        this.itemStack10 = ItemStack.EMPTY;
        this.stamp363 = -1L;
        this.itemStack11 = ItemStack.EMPTY;
        this.itemStack12 = ItemStack.EMPTY;
        this.count1034 = -1;
        this.count1035 = -1;
        this.itemStack13 = ItemStack.EMPTY;
        this.itemStack14 = ItemStack.EMPTY;
        this.itemStack15 = ItemStack.EMPTY;
        this.count1036 = -1;
        this.clickActionModule1 = clickActionModule;
    }

    public boolean check246() {
        return runStep203(this);
    }

    public void setThrowDown(boolean flag) {
        setThrowDownImpl(this, flag);
    }

    public void setSilent(boolean flag) {
        setSilentImpl(this, flag);
    }

    public void holdInHand(int i, int i2) {
        holdInHandImpl(this, i, i2);
    }

    public boolean hasMatch19() {
        return runStep243(this);
    }

    public boolean hasMatch18() {
        return runStep343(this);
    }

    public long computeKey18() {
        return runStep336(this);
    }

    public ClickActionController.Phase resolvePhase2() {
        return (ClickActionController.Phase)resolveObject61(this);
    }

    public int computeIndex136() {
        return runStep300(this);
    }

    public int computeIndex137() {
        return runStep296(this);
    }

    public static boolean check245(Minecraft mc) {
        return runStep206(mc);
    }

    public boolean request(Minecraft mc, ClickActionController.Action action) {
        return requestImpl(this, mc, action);
    }

    public boolean check247(Minecraft mc, ClickActionController.Action action, Item item, BooleanSupplier booleanSupplier) {
        return runStep78(this, mc, action, item, booleanSupplier);
    }

    public boolean check248(Minecraft mc, ClickActionController.Action action, Item item, BooleanSupplier booleanSupplier, int i, int i2, int i3) {
        return runStep34(this, mc, action, item, booleanSupplier, i, i2, i3);
    }

    public boolean check249(Minecraft mc, ClickActionController.Action action, Item item, Predicate pred, BooleanSupplier booleanSupplier, int i, int i2, int i3) {
        return runStep114(this, mc, action, item, pred, booleanSupplier, i, i2, i3);
    }

    public boolean requestExtractedItem(Minecraft mc, Item item, int i, Predicate pred, BooleanSupplier booleanSupplier, int i2, int i3, int i4) {
        return requestExtractedItemImpl(this, mc, item, i, pred, booleanSupplier, i2, i3, i4);
    }

    public void update157(Minecraft mc) {
        execStep434(this, mc);
    }

    public void update156(Minecraft mc) {
        execStep506(this, mc);
    }

    public void update153(Minecraft mc, LocalPlayer player) {
        execStep305(this, mc, player);
    }

    public void update154(Minecraft mc, ClientPacketListener clientPacketListener, Packet packet) {
        execStep861(this, mc, clientPacketListener, packet);
    }

    public void cancel(Minecraft mc) {
        cancelImpl(this, mc);
    }

    public void update155(Minecraft mc, LocalPlayer player) {
        execStep390(this, mc, player);
    }

    public static int computeIndex134(LocalPlayer var0_arg, Item var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Predicate pred = predicate3;
        return runStep7(obj, obj2, pred);
        }

    public static int computeIndex135(LocalPlayer player, Item item, Predicate pred) {
        return runStep7(player, item, pred);
    }

    private static boolean lmb_reset_0() {
        return false;
        }

    private void lmb_restore_0(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
        int i = ((ClickActionController)obj).count1028;
        int i2 = ((ClickActionController)obj).count1029;
        ContainerInput swap = ContainerInput.SWAP;
        Object obj3 = ((ClickActionController)obj).state511;
        gameMode.handleContainerInput(0, i, i2, swap, (Player)obj3);
        }

    private void lmb_combined_1(Minecraft var1_arg, boolean flag) {
        Object obj = this;
        Object obj2 = var1_arg;
        execStep214(obj, obj2);
        ClickActionController.Phase restore = ClickActionController.Phase.RESTORE;
        execStep29(obj, obj2, flag, restore);
        execStep685(obj, obj2);
        }

    private void lmb_combined_0(boolean flag, Minecraft var2_arg) {
        Object obj = this;
        Object obj2 = var2_arg;
        if (flag) {
            MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
            int i = ((ClickActionController)obj).count1028;
            int i2 = ((ClickActionController)obj).count1029;
            ContainerInput swap = ContainerInput.SWAP;
            Object obj3 = ((ClickActionController)obj).state511;
            gameMode.handleContainerInput(0, i, i2, swap, (Player)obj3);
        }
        }

    private void lmb_equip_0(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
        int i = ((ClickActionController)obj).count1028;
        int i2 = ((ClickActionController)obj).count1029;
        ContainerInput swap = ContainerInput.SWAP;
        Object obj3 = ((ClickActionController)obj).state511;
        gameMode.handleContainerInput(0, i, i2, swap, (Player)obj3);
        }

    private boolean lmb_request_0(ClickActionController.Action var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        return ClickActionModule.actionEnabledImpl(((ClickActionController)obj).clickActionModule1, obj2);
        }

    private static boolean lmb_new_0() {
        return false;
        }

    private static boolean lmb_static_0(ItemStack var0_arg) {
        Object obj = var0_arg;
        return true;
        }

    private static BooleanSupplier resolveBooleanSupplier61() {
        return ((BooleanSupplier)(() -> ClickActionController.readValue127()));
    }

    private static BooleanSupplier resolveBooleanSupplier24(ClickActionController clickActionController, ClickActionController.Action action) {
        return makeReturn633(clickActionController, action);
    }

    private static Runnable resolveRunnable195(ClickActionController clickActionController, Minecraft mc) {
        return makeReturn634(clickActionController, mc);
    }

    private static Runnable resolveRunnable110(ClickActionController clickActionController, boolean flag, Minecraft mc) {
        return makeReturn635(clickActionController, flag, mc);
    }

    private static Runnable resolveRunnable134(ClickActionController clickActionController, Minecraft mc, boolean flag) {
        return makeReturn636(clickActionController, mc, flag);
    }

    private static Runnable resolveRunnable178(ClickActionController clickActionController, Minecraft mc) {
        return makeReturn637(clickActionController, mc);
    }

    private static BooleanSupplier resolveBooleanSupplier8() {
        return ((BooleanSupplier)(() -> ClickActionController.readValue129()));
    }

    private static Predicate<ItemStack> resolvePredicate169() {
        return ((Predicate)((_p0) -> ClickActionController.readValue131((ItemStack)_p0)));
    }

    public static void cancelImpl(Object instance, Object obj) {
        if (runStep203(instance)) {
            ClickActionController.Phase obj2 = ((ClickActionController)instance).phase12;
            ClickActionController.Phase restoreSync = ClickActionController.Phase.RESTORE_SYNC;
            if (obj2 != restoreSync) {
                if (!evalCheck342(instance, obj)) {
                    execStep933(instance);
                    return;
                }

                ClickActionController.Phase restore = ClickActionController.Phase.RESTORE;
                ((ClickActionController)instance).phase12 = restore;
                return;
            }
        }
    }

    public static void holdInHandImpl(Object instance, int i, int i2) {
        if (runStep203(instance)) {
            label14: {
                ((ClickActionController)instance).enabled417 = true;
                long l = i * 1000000L;
                ((ClickActionController)instance).stamp374 = l;
                long l2 = Math.max(i, i2) * 1000000L;
                ((ClickActionController)instance).stamp375 = l2;
                long l3 = ((ClickActionController)instance).stamp365;
                long l4 = ((ClickActionController)instance).stamp374;
                if (Long.compare(l3, l4) >= 0) {
                    long obj = ((ClickActionController)instance).stamp365;
                    long l5 = ((ClickActionController)instance).stamp375;
                    if (Long.compare(obj, l5) <= 0) {
                        break label14;
                    }
                }

                long obj2 = ((ClickActionController)instance).stamp374;
                ((ClickActionController)instance).stamp365 = obj2;
            }

            ((ClickActionController)instance).stamp366 = 0L;
            ((ClickActionController)instance).stamp364 = 0L;
        }
    }

    public static boolean requestExtractedItemImpl(Object instance, Object obj, Object obj2, int i, Object obj3, Object obj4, int i2, int i3, int i4) {
        if (runStep203(instance)) {
            return false;
        }

        if (!((BooleanSupplier)obj4).getAsBoolean()) {
            return false;
        }

        if (!runStep206(obj)) {
            return false;
        }

        if (!evalCheck273(obj)) {
            return false;
        }

        ItemStack item = ((Minecraft)obj).player.getInventory().getItem(i);
        if (!item.is((Item)obj2)) {
            return false;
        }

        if (!((Predicate)obj3).test(item)) {
            return false;
        }

        if (((Minecraft)obj).player.getCooldowns().isOnCooldown(item)) {
            return false;
        }

        ClickActionController.Action item2 = ClickActionController.Action.ITEM;
        execStep370(instance, obj, item2, obj2, obj3, obj4, i2, i3, i4);
        ((ClickActionController)instance).count1026 = i;
        long l = System.nanoTime() + 1500000000L;
        ((ClickActionController)instance).stamp361 = l;
        return true;
    }

    public static void setSilentImpl(Object instance, boolean flag) {
        if (runStep203(instance)) {
            ((ClickActionController)instance).enabled416 = flag;
        }
    }

    public static void setThrowDownImpl(Object instance, boolean flag) {
        if (runStep203(instance)) {
            ((ClickActionController)instance).enabled415 = flag;
        }
    }

    public static void execStep305(Object obj, Object obj2, Object obj3) {
        Object obj4 = ((ClickActionController)obj).state511;
        if (obj3 == obj4) {
            execStep247(obj, obj2, true);
        }
    }

    public static boolean runStep343(Object obj) {
        ClickActionController.Phase obj2 = ((ClickActionController)obj).phase12;
        ClickActionController.Phase idle = ClickActionController.Phase.IDLE;
        if (obj2 == idle) {
            return false;
        }

        ClickActionController.Phase obj3 = ((ClickActionController)obj).phase12;
        ClickActionController.Phase restoreSync = ClickActionController.Phase.RESTORE_SYNC;
        return obj3 != restoreSync;
    }

    public static boolean runStep206(Object obj) {
        if (obj == null) {
            return false;
        } else if (((Minecraft)obj).player == null) {
            return false;
        } else if (((Minecraft)obj).level == null) {
            return false;
        } else if (((Minecraft)obj).gameMode == null) {
            return false;
        } else if (!((Minecraft)obj).player.isAlive()) {
            return false;
        } else if (((Minecraft)obj).player.isSpectator()) {
            return false;
        } else if (((Minecraft)obj).gameMode.isSpectator()) {
            return false;
        } else if (!((Minecraft)obj).player.connection.hasClientLoaded()) {
            return false;
        } else if (!((Minecraft)obj).player.connection.getConnection().isConnected()) {
            return false;
        } else {
            Entity cameraEntity = ((Minecraft)obj).getCameraEntity();
            LocalPlayer player = ((Minecraft)obj).player;
            if (cameraEntity != player) {
                return false;
            } else if (((Minecraft)obj).player.isUsingItem()) {
                return false;
            } else if (((Minecraft)obj).player.isHandsBusy()) {
                return false;
            } else if (((Minecraft)obj).gameMode.isDestroying()) {
                return false;
            } else if (((Minecraft)obj).gui.screen() != null) {
                return false;
            } else if (((Minecraft)obj).gui.overlay() != null) {
                return false;
            } else {
                return !((Minecraft)obj).isWindowActive() ? false : !((Minecraft)obj).isPaused();
            }
        }
    }

    public static int runStep7(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        int selectedSlot = ((LocalPlayer)obj).getInventory().getSelectedSlot();
        ItemStack item = ((LocalPlayer)obj).getInventory().getItem(selectedSlot);
        if (item.is((Item)obj2) && ((Predicate)obj3).test(item)) {
            return selectedSlot;
        }

        int obj7 = -1;

        for (int i = 0; i < 36; i++) {
            ItemStack item2 = ((LocalPlayer)obj4).getInventory().getItem(i);
            if (item2.is((Item)obj5) && ((Predicate)obj6).test(item2)) {
                DataComponentType customName = DataComponents.CUSTOM_NAME;
                if (item2.has(customName)) {
                    return i;
                }

                if (obj7 < 0) {
                    obj7 = i;
                }
            }
        }

        return obj7;
    }

    public static Object resolveObject61(Object obj) {
        return ((ClickActionController)obj).phase12;
    }

    public static int runStep300(Object obj) {
        return ((ClickActionController)obj).count1028;
    }

    public static int runStep296(Object obj) {
        return ((ClickActionController)obj).count1029;
    }

    public static boolean runStep203(Object obj) {
        ClickActionController.Phase obj2 = ((ClickActionController)obj).phase12;
        ClickActionController.Phase idle = ClickActionController.Phase.IDLE;
        return obj2 != idle;
    }

    public static boolean runStep243(Object obj) {
        Object obj2 = ((ClickActionController)obj).state517;
        return obj2 != null;
    }

    public static long runStep336(Object obj) {
        return ((ClickActionController)obj).stamp359;
    }

    public static void execStep861(Object obj, Object obj2, Object obj3, Object obj4) {
        ClientPacketListener connection = ((Minecraft)obj2).getConnection();
        if (obj3 == connection) {
            if (((ClickActionController)obj).state516 != obj3) {
                ((ClickActionController)obj).state516 = obj3;
                ((ClickActionController)obj).stamp362 = 0L;
                ((ClickActionController)obj).enabled411 = false;
            }

            boolean obj5 = obj4 instanceof ServerboundMovePlayerPacket;
            if (!obj5) {
                boolean obj6 = obj4 instanceof ServerboundClientTickEndPacket;
                if (!obj6) {
                    boolean obj10 = obj4 instanceof ServerboundAttackPacket;
                    if (!obj10) {
                        boolean obj11 = obj4 instanceof ServerboundInteractPacket;
                        if (!obj11) {
                            boolean obj12 = obj4 instanceof ServerboundUseItemPacket;
                            if (!obj12) {
                                boolean obj13 = obj4 instanceof ServerboundUseItemOnPacket;
                                if (!obj13) {
                                    boolean obj14 = obj4 instanceof ServerboundPlayerActionPacket;
                                    if (!obj14) {
                                        return;
                                    }
                                }
                            }
                        }
                    }

                    ((ClickActionController)obj).enabled411 = true;
                    return;
                }
            }

            long obj7 = ((ClickActionController)obj).stamp362 + 1L;
            ((ClickActionController)obj).stamp362 = obj7;
            ((ClickActionController)obj).enabled411 = false;
            boolean flag = obj4 instanceof ServerboundClientTickEndPacket;
            if (flag) {
                boolean obj8 = evalCheck141(obj);
                int i;
                if (obj8) {
                    int obj9 = ((ClickActionController)obj).count1033 + 1;
                    i = Math.min(2, obj9);
                } else {
                    i = 0;
                }

                ((ClickActionController)obj).count1033 = i;
            }
        }
    }

    public static void execStep390(Object obj, Object obj2, Object obj3) {
        ClickActionController.Phase obj4 = ((ClickActionController)obj).phase12;
        ClickActionController.Phase jump = ClickActionController.Phase.JUMP;
        if (obj4 == jump && ((ClickActionController)obj).clickActionModule1.windJump()) {
            Object obj5 = ((ClickActionController)obj).state511;
            if (obj3 == obj5 && evalCheck342(obj, obj2)) {
                Object obj6 = ((ClickActionController)obj).state512;
                if (evalCheck53(obj3, obj6)) {
                    Input keyPresses = ((LocalPlayer)obj3).input.keyPresses;
                    ClientInput input = ((LocalPlayer)obj3).input;
                    boolean flag = keyPresses.forward();
                    boolean flag2 = keyPresses.backward();
                    boolean flag3 = keyPresses.left();
                    boolean flag4 = keyPresses.right();
                    boolean flag5 = keyPresses.shift();
                    boolean flag6 = keyPresses.sprint();
                    Input keyPresses2 = new Input(flag, flag2, flag3, flag4, true, flag5, flag6);
                    input.keyPresses = keyPresses2;
                    return;
                }
            }
        }
    }

    public static boolean requestImpl(Object instance, Object obj, Object obj2) {
        Object obj3 = ClickActionController.Action.resolveObject703(obj2);
        BooleanSupplier booleanSupplier = resolveBooleanSupplier24((ClickActionController)instance, (ClickActionController.Action)obj2);
        return runStep78(instance, obj, obj2, obj3, booleanSupplier);
    }

    public static boolean runStep78(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        return runStep34(obj, obj2, obj3, obj4, obj5, 0, 0, 0);
    }

    public static boolean runStep34(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, int i, int i2, int i3) {
        Predicate obj6 = predicate3;
        return runStep114(obj, obj2, obj3, obj4, obj6, obj5, i, i2, i3);
    }

    public static boolean runStep114(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6, int i, int i2, int i3) {
        if (runStep203(obj) || obj4 == null) {
            return false;
        }

        if (!((BooleanSupplier)obj6).getAsBoolean()) {
            return false;
        }

        if (!runStep206(obj2)) {
            return false;
        }

        if (!evalCheck273(obj2)) {
            return false;
        }

        LocalPlayer player = ((Minecraft)obj2).player;
        int i4 = runStep7(player, obj4, obj5);
        if (i4 < 0) {
            return false;
        }

        ItemCooldowns cooldowns = player.getCooldowns();
        ItemStack item = player.getInventory().getItem(i4);
        if (cooldowns.isOnCooldown(item)) {
            return false;
        }

        execStep370(obj, obj2, obj3, obj4, obj5, obj6, i, i2, i3);
        return true;
    }

    public static void execStep506(Object obj, Object obj2) {
        execStep911(obj, obj2);
    }

    public static void execStep434(Object obj, Object obj2) {
        execStep911(obj, obj2);
        execStep247(obj, obj2, false);
    }

    public static void execStep29(Object obj, Object obj2, boolean flag, Object obj3) {
        boolean obj4;
        Object obj5;
        Object obj6;
        SwingAnimation swingAnimation;
        float f;
        float f2;
        AutoCrystallModule autoCrystallModule;
        AttackAuraModule attackAuraModule;
        boolean flag2;
        label108: {
            obj5 = obj;
            obj6 = obj2;
            obj4 = flag;
            swingAnimation = ((LocalPlayer)((ClickActionController)obj).state511).getMainHandItem().getInteractAnimation();
            f = ((LocalPlayer)((ClickActionController)obj).state511).getYRot();
            f2 = ((LocalPlayer)((ClickActionController)obj).state511).getXRot();
            ModuleRegistry instance = ModuleRegistry.INSTANCE;
            Class<AutoCrystallModule> clazz = AutoCrystallModule.class;
            autoCrystallModule = (AutoCrystallModule)instance.getByClass(clazz);
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<AttackAuraModule> clazz2 = AttackAuraModule.class;
            attackAuraModule = (AttackAuraModule)instance2.getByClass(clazz2);
            if (autoCrystallModule != null) {
                Object obj7 = ((ClickActionController)obj).state511;
                if (AutoCrystallModule.runStep42(autoCrystallModule, obj7)) {
                    flag2 = true;
                    break label108;
                }
            }

            flag2 = false;
        }

        float obj9;
        if (flag2) {
            Object obj8 = ((ClickActionController)obj).state511;
            obj9 = AutoCrystallModule.runStep135(autoCrystallModule, obj8);
        } else if (attackAuraModule == null) {
            obj9 = f;
        } else {
            Object obj10 = ((ClickActionController)obj).state511;
            obj9 = AttackAuraModule.runStep279(attackAuraModule, obj10);
        }

        float obj12;
        if (flag2) {
            Object obj11 = ((ClickActionController)obj).state511;
            obj12 = AutoCrystallModule.runStep357(autoCrystallModule, obj11);
        } else if (attackAuraModule == null) {
            obj12 = f2;
        } else {
            Object obj13 = ((ClickActionController)obj).state511;
            obj12 = AttackAuraModule.runStep372(attackAuraModule, obj13);
        }

        boolean obj14;
        boolean flag3;
        label102: {
            obj14 = ((LocalPlayer)((ClickActionController)obj).state511).isUsingItem();
            if (obj4 && ((ClickActionController)obj).count1036 >= 0 && RotationController.check280((LocalPlayer)((ClickActionController)obj).state511)) {
                float obj15 = RotationController.pitch();
                int i = obj15 != 60.0F ? (!Float.isNaN(obj15) && !Float.isNaN(60.0F) ? Float.compare(obj15, 60.0F) : -1) : 0;
                if (i > 0) {
                    flag3 = true;
                    break label102;
                }
            }

            flag3 = false;
        }

        InteractionResult obj19;
        try {
            Object obj16 = ((ClickActionController)obj5).state511;
            if (flag3) {
                obj9 = RotationController.yaw();
            }

            ((LocalPlayer)obj16).setYRot(obj9);
            Object obj17 = ((ClickActionController)obj5).state511;
            if (flag3) {
                obj12 = RotationController.pitch();
            } else if (obj4) {
                obj12 = 90.0F;
            }

            ((LocalPlayer)obj17).setXRot(obj12);
            if (obj4) {
                ((ClickActionController)obj5).enabled414 = true;
                float yRot = ((LocalPlayer)((ClickActionController)obj5).state511).getYRot();
                ((ClickActionController)obj5).ratio1328 = yRot;
                float xRot = ((LocalPlayer)((ClickActionController)obj5).state511).getXRot();
                ((ClickActionController)obj5).ratio1329 = xRot;
            }

            MultiPlayerGameMode gameMode = ((Minecraft)obj6).gameMode;
            Object obj18 = ((ClickActionController)obj5).state511;
            InteractionHand mainHand = InteractionHand.MAIN_HAND;
            obj19 = gameMode.useItem((Player)obj18, mainHand);
        } catch (Throwable failure) {
            if (!obj14 && ((LocalPlayer)((ClickActionController)obj).state511).isUsingItem()) {
                ((LocalPlayer)((ClickActionController)obj).state511).stopUsingItem();
            }

            ((LocalPlayer)((ClickActionController)obj).state511).setYRot(f);
            ((LocalPlayer)((ClickActionController)obj).state511).setXRot(f2);
            long l3 = ((ClickActionController)obj).stamp362;
            ((ClickActionController)obj).stamp363 = l3;
            long l4 = System.nanoTime();
            ((ClickActionController)obj).stamp359 = l4;
            ClickActionController.Phase restore = ClickActionController.Phase.RESTORE;
            ((ClickActionController)obj).phase12 = restore;
            ((ClickActionController)obj).enabled413 = true;
            throw Exceptions.rethrow(failure);
        }

        if (!obj14 && ((LocalPlayer)((ClickActionController)obj).state511).isUsingItem()) {
            ((LocalPlayer)((ClickActionController)obj).state511).stopUsingItem();
        }

        ((LocalPlayer)((ClickActionController)obj).state511).setYRot(f);
        ((LocalPlayer)((ClickActionController)obj).state511).setXRot(f2);
        long l = ((ClickActionController)obj).stamp362;
        ((ClickActionController)obj).stamp363 = l;
        long l2 = System.nanoTime();
        ((ClickActionController)obj).stamp359 = l2;
        ClickActionController.Phase restore2 = ClickActionController.Phase.RESTORE;
        ((ClickActionController)obj).phase12 = restore2;
        ((ClickActionController)obj).enabled413 = true;
        boolean flag4 = obj19 instanceof Success;
        if (flag4) {
            Success obj20 = (Success)obj19;
            ((ClickActionController)obj).phase12 = (ClickActionController.Phase)obj3;
            SwingSource swingSource2 = obj20.swingSource();
            SwingSource predicted = SwingSource.PREDICTED;
            if (swingSource2 == predicted) {
                Object obj21 = ((ClickActionController)obj).state511;
                InteractionHand mainHand2 = InteractionHand.MAIN_HAND;
                ((LocalPlayer)obj21).swing(mainHand2, swingAnimation, false);
            }

            Object obj22 = ((ClickActionController)obj).state511;
            InteractionHand mainHand3 = InteractionHand.MAIN_HAND;
            ((LocalPlayer)obj22).itemUsed(mainHand3);
        }


    }

    public static boolean evalCheck53(Object obj, Object obj2) {
        if (((LocalPlayer)obj).onGround() && evalCheck235(obj)) {
            Vec3 obj3 = ((LocalPlayer)obj).position();
            Vec3 vec = obj3.add(0.0, 0.25, 0.0);
            double d = -1.5;
            Vec3 vec2 = obj3.add(0.0, d, 0.0);
            Block collider = Block.COLLIDER;
            Fluid none = Fluid.NONE;
            ClipContext clipContext = new ClipContext(vec, vec2, collider, none, (Entity)obj);
            BlockHitResult blockHitResult = ((ClientLevel)obj2).clip(clipContext);
            Type type = blockHitResult.getType();
            Type block = Type.BLOCK;
            if (type != block) {
                return false;
            }

            Direction direction = blockHitResult.getDirection();
            Direction up = Direction.UP;
            return direction == up;
        } else {
            return false;
        }
    }

    public static void execStep214(Object obj, Object obj2) {
        Inventory inventory = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
        int i = ((ClickActionController)obj).count1029;
        inventory.setSelectedSlot(i);
        ((ClickActionController)obj).enabled410 = true;
        int tickCount = ((LocalPlayer)((ClickActionController)obj).state511).tickCount;
        ((ClickActionController)obj).count1027 = tickCount;
        ((MultiPlayerGameModeAccessor1)((Minecraft)obj2).gameMode).veylance$syncSelectedSlot();
    }

    public static void execStep247(Object obj, Object obj2, boolean flag) {
        boolean obj3 = flag;
        if (runStep203(obj)) {
            if (evalCheck342(obj, obj2) && !((LocalPlayer)((ClickActionController)obj).state511).isDeadOrDying()) {
                Object obj4 = ModuleRegistry.resolveObject333();
                if (((ClickActionController)obj).enabled408 && obj4 != null) {
                    long obj5 = InventoryMoveModule.runStep122(obj4);
                    long l = ((ClickActionController)obj).stamp360;
                    if (Long.compare(obj5, l) == 0) {
                        ClickActionController.Phase obj6 = ((ClickActionController)obj).phase12;
                        ClickActionController.Phase restoreSync = ClickActionController.Phase.RESTORE_SYNC;
                        if (obj6 != restoreSync && !evalCheck207(obj4) && !((ClickActionController)obj).enabled409) {
                            ((ClickActionController)obj).enabled409 = true;
                            long l2 = InventoryMoveModule.runStep96(obj4);
                            ((ClickActionController)obj).stamp369 = l2;
                            long l3 = ((ClickActionController)obj).stamp368;
                            long l4 = ((ClickActionController)obj).stamp369;
                            long l5 = Math.max(l3, l4);
                            ((ClickActionController)obj).stamp368 = l5;
                        }
                    } else if (!evalCheck66(obj, obj4)) {
                        return;
                    }
                }

                ClickActionController.Phase obj7 = ((ClickActionController)obj).phase12;
                ClickActionController.Phase restoreSync2 = ClickActionController.Phase.RESTORE_SYNC;
                if (obj7 == restoreSync2) {
                    if (!evalCheck207(obj4)) {
                        execStep933(obj);
                    } else if (((ClickActionController)obj).enabled414) {
                        Object obj8 = ((ClickActionController)obj).state511;
                        float f = ((ClickActionController)obj).ratio1328;
                        float f2 = ((ClickActionController)obj).ratio1329;
                        RotationController.setRotation((LocalPlayer)obj8, f, f2, 2);
                    }

                    return;
                }

                if (((ClickActionController)obj).enabled408 && obj4 != null) {
                    ClickActionController.Phase obj9 = ((ClickActionController)obj).phase12;
                    ClickActionController.Phase jump = ClickActionController.Phase.JUMP;
                    if (obj9 != jump) {
                        InventoryMoveModule.execStep235(obj4, obj2);
                    }
                }

                ClickActionController.Phase obj10 = ((ClickActionController)obj).phase12;
                ClickActionController.Phase restore = ClickActionController.Phase.RESTORE;
                label361:
                if (obj10 != restore) {
                    if (((ClickActionController)obj).booleanSupplier1.getAsBoolean()) {
                        long obj11 = System.nanoTime();
                        long l6 = ((ClickActionController)obj).stamp361;
                        if (Long.compare(obj11 - l6, 0L) < 0) {
                            if (!runStep206(obj2)) {
                                boolean obj13;
                                label354: {
                                    label374: {
                                        if (((ClickActionController)obj).count1026 < 0) {
                                            long obj12 = System.nanoTime();
                                            long l7 = ((ClickActionController)obj).stamp367;
                                            if (Long.compare(obj12 - l7, 400000000L) >= 0) {
                                                break label374;
                                            }
                                        }

                                        if (evalCheck273(obj2)
                                            && ((Minecraft)obj2).isWindowActive()
                                            && !((Minecraft)obj2).isPaused()
                                            && ((LocalPlayer)((ClickActionController)obj).state511).isAlive()
                                            && !((LocalPlayer)((ClickActionController)obj).state511).isSpectator()
                                            && !((Minecraft)obj2).gameMode.isSpectator()
                                            && (
                                                ((LocalPlayer)((ClickActionController)obj).state511).isUsingItem()
                                                    || ((LocalPlayer)((ClickActionController)obj).state511).isHandsBusy()
                                                    || ((Minecraft)obj2).gameMode.isDestroying()
                                            )) {
                                            obj13 = true;
                                            break label354;
                                        }
                                    }

                                    obj13 = false;
                                }

                                if (obj13) {
                                    if (obj3 && ((Minecraft)obj2).gameMode.isDestroying()) {
                                        ((Minecraft)obj2).gameMode.stopDestroyBlock();
                                    }

                                    return;
                                }

                                ClickActionController.Phase restore2 = ClickActionController.Phase.RESTORE;
                                ((ClickActionController)obj).phase12 = restore2;
                            }
                            break label361;
                        }
                    }

                    ClickActionController.Phase restore3 = ClickActionController.Phase.RESTORE;
                    ((ClickActionController)obj).phase12 = restore3;
                }

                if (!obj3) {
                    return;
                }

                ClickActionController.Phase obj14 = ((ClickActionController)obj).phase12;
                ClickActionController.Phase restore4 = ClickActionController.Phase.RESTORE;
                if (obj14 == restore4) {
                    execStep431(obj, obj2, obj4);
                    return;
                }

                Object obj15 = ((ClickActionController)obj).state516;
                Object obj16 = ((ClickActionController)obj).state513;
                if (obj15 == obj16 && ((ClickActionController)obj).enabled411) {
                    return;
                }

                if (evalCheck207(obj4)) {
                    return;
                }

                if (!evalCheck273(obj2)) {
                    ClickActionController.Phase restore5 = ClickActionController.Phase.RESTORE;
                    ((ClickActionController)obj).phase12 = restore5;
                    execStep431(obj, obj2, obj4);
                    return;
                }

                ClickActionController.Phase obj17 = ((ClickActionController)obj).phase12;
                ClickActionController.Phase prepare = ClickActionController.Phase.PREPARE;
                if (obj17 == prepare && ((ClickActionController)obj).count1026 < 0 && !evalCheck68(obj)) {
                    Object obj18 = ((ClickActionController)obj).state514;
                    ClickActionController.Action windAuto = ClickActionController.Action.WIND_AUTO;
                    if (obj18 != windAuto) {
                        Object obj19 = ((ClickActionController)obj).state514;
                        ClickActionController.Action windCamera = ClickActionController.Action.WIND_CAMERA;
                        if (obj19 != windCamera && obj4 != null && ((InventoryMoveModule)obj4).isEnabled()) {
                            Object obj20 = ((ClickActionController)obj).state511;
                            Object obj21 = ((ClickActionController)obj).state515;
                            Predicate pred = ((ClickActionController)obj).predicate2;
                            if (runStep7(obj20, obj21, pred) >= 9) {
                                Object obj22 = ((ClickActionController)obj).state514;
                                ClickActionController.Action windAuto2 = ClickActionController.Action.WIND_AUTO;
                                if (obj22 == windAuto2) {
                                    Object obj23 = ((ClickActionController)obj).state511;
                                    Object obj24 = ((ClickActionController)obj).state512;
                                    if (evalCheck122(obj23, obj24, 2.5) && !evalCheck378(obj, obj2)) {
                                        return;
                                    }
                                }

                                execStep412(obj, obj2, obj4);
                                return;
                            }
                        }
                    }
                }

                Object obj25 = ((ClickActionController)obj).state514;
                ClickActionController.Action windAuto3 = ClickActionController.Action.WIND_AUTO;
                if (obj25 == windAuto3) {
                    boolean obj26 = ((ClickActionController)obj).enabled413;
                    label321:
                    if (!obj26) {
                        ClickActionController.Phase obj27 = ((ClickActionController)obj).phase12;
                        ClickActionController.Phase prepare2 = ClickActionController.Phase.PREPARE;
                        if (obj27 != prepare2) {
                            ClickActionController.Phase obj28 = ((ClickActionController)obj).phase12;
                            ClickActionController.Phase equip = ClickActionController.Phase.EQUIP;
                            if (obj28 != equip) {
                                ClickActionController.Phase obj29 = ((ClickActionController)obj).phase12;
                                ClickActionController.Phase hold = ClickActionController.Phase.HOLD;
                                if (obj29 != hold) {
                                    break label321;
                                }
                            }
                        }

                        if (!((ClickActionController)obj).enabled412) {
                            Object obj30 = ((ClickActionController)obj).state511;
                            Object obj31 = ((ClickActionController)obj).state512;
                            if (!evalCheck53(obj30, obj31)) {
                                Object obj32 = ((ClickActionController)obj).state511;
                                Object obj33 = ((ClickActionController)obj).state512;
                                if (!evalCheck122(obj32, obj33, 2.5)) {
                                    break label321;
                                }
                            }
                        }

                        evalCheck378(obj, obj2);
                    }
                }

                ClickActionController.Phase obj34 = ((ClickActionController)obj).phase12;
                ClickActionController.Phase prepare3 = ClickActionController.Phase.PREPARE;
                if (obj34 == prepare3) {
                    int obj35 = calcNum53(obj);
                    if (((ClickActionController)obj).count1026 >= 0 && obj35 < 0) {
                        return;
                    }

                    if (obj35 >= 9 && (obj4 == null || !((InventoryMoveModule)obj4).isEnabled()) && !evalCheck392(obj)) {
                        if (obj4 != null) {
                            InventoryMoveModule.execStep235(obj4, obj2);
                        }

                        return;
                    }

                    if (!evalCheck202(obj, obj2, obj4)) {
                        return;
                    }

                    ClickActionController.Phase equip2 = ClickActionController.Phase.EQUIP;
                    ((ClickActionController)obj).phase12 = equip2;
                    long l8 = System.nanoTime();
                    ((ClickActionController)obj).stamp368 = l8;
                    if (((ClickActionController)obj).enabled408 && obj4 != null) {
                        InventoryMoveModule.execStep235(obj4, obj2);
                    }

                    if (evalCheck207(obj4)) {
                        return;
                    }
                }

                label396: {
                    ClickActionController.Phase obj36 = ((ClickActionController)obj).phase12;
                    ClickActionController.Phase equip3 = ClickActionController.Phase.EQUIP;
                    if (obj36 != equip3) {
                        ClickActionController.Phase obj37 = ((ClickActionController)obj).phase12;
                        ClickActionController.Phase hold2 = ClickActionController.Phase.HOLD;
                        if (obj37 != hold2) {
                            break label396;
                        }
                    }

                    Inventory inventory = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
                    int i = ((ClickActionController)obj).count1029;
                    ItemStack stack = inventory.getItem(i);
                    boolean flag2;
                    if (evalCheck263(obj) && (((ClickActionController)obj).count1026 < 0 || ((ClickActionController)obj).predicate2.test(stack))) {
                        flag2 = true;
                    } else {
                        flag2 = false;
                    }

                    boolean onCooldown = ((LocalPlayer)((ClickActionController)obj).state511).getCooldowns().isOnCooldown(stack);
                    if (((ClickActionController)obj).count1026 >= 0 && (!flag2 || onCooldown)) {
                        return;
                    }

                    if (!flag2 || onCooldown) {
                        ClickActionController.Phase restore6 = ClickActionController.Phase.RESTORE;
                        ((ClickActionController)obj).phase12 = restore6;
                        execStep431(obj, obj2, obj4);
                        return;
                    }
                }

                ClickActionController.Phase obj38 = ((ClickActionController)obj).phase12;
                ClickActionController.Phase hold3 = ClickActionController.Phase.HOLD;
                if (obj38 == hold3) {
                    int selectedSlot = ((LocalPlayer)((ClickActionController)obj).state511).getInventory().getSelectedSlot();
                    boolean flag3 = ((ClickActionController)obj).enabled416;
                    int i2;
                    if (flag3) {
                        i2 = ((ClickActionController)obj).count1030;
                    } else {
                        i2 = ((ClickActionController)obj).count1029;
                    }

                    if (selectedSlot != i2) {
                        ClickActionController.Phase restore7 = ClickActionController.Phase.RESTORE;
                        ((ClickActionController)obj).phase12 = restore7;
                        execStep431(obj, obj2, obj4);
                        return;
                    }

                    long obj39 = System.nanoTime();
                    boolean flag4 = ((ClickActionController)obj).enabled417;
                    boolean flag5;
                    if (flag4) {
                        flag5 = !evalCheck52(obj, obj39);
                    } else {
                        long obj40 = ((ClickActionController)obj).stamp370;
                        long l9 = obj39 - obj40;
                        long l10 = ((ClickActionController)obj).stamp365;
                        flag5 = Long.compare(l9, l10) < 0;
                    }

                    if (!flag5) {
                        if (((ClickActionController)obj).count1026 >= 0) {
                            int tickCount = ((LocalPlayer)((ClickActionController)obj).state511).tickCount;
                            int i3 = ((ClickActionController)obj).count1027;
                            if (tickCount == i3) {
                                return;
                            }
                        }

                        if (((ClickActionController)obj).enabled416) {
                            execStep51(obj, obj2);
                        } else {
                            execStep184(obj, obj2);
                        }

                        if (((ClickActionController)obj).enabled417 && ((ClickActionController)obj).enabled408) {
                            ClickActionController.Phase obj41 = ((ClickActionController)obj).phase12;
                            ClickActionController.Phase restore8 = ClickActionController.Phase.RESTORE;
                            if (obj41 == restore8) {
                                execStep431(obj, obj2, obj4);
                            }
                        }

                        return;
                    }

                    return;
                }

                ClickActionController.Phase obj42 = ((ClickActionController)obj).phase12;
                ClickActionController.Phase equip4 = ClickActionController.Phase.EQUIP;
                if (obj42 == equip4) {
                    int selectedSlot2 = ((LocalPlayer)((ClickActionController)obj).state511).getInventory().getSelectedSlot();
                    int i4 = ((ClickActionController)obj).count1030;
                    if (selectedSlot2 != i4) {
                        ClickActionController.Phase restore9 = ClickActionController.Phase.RESTORE;
                        ((ClickActionController)obj).phase12 = restore9;
                        execStep431(obj, obj2, obj4);
                        return;
                    }

                    if (((ClickActionController)obj).enabled408) {
                        long obj43 = System.nanoTime();
                        long l11 = ((ClickActionController)obj).stamp368;
                        long l12 = obj43 - l11;
                        long l13 = ((ClickActionController)obj).stamp364;
                        if (Long.compare(l12, l13) < 0) {
                            return;
                        }
                    }

                    if (((ClickActionController)obj).enabled416) {
                        int tickCount2 = ((LocalPlayer)((ClickActionController)obj).state511).tickCount;
                        ((ClickActionController)obj).count1027 = tickCount2;
                        long l14 = System.nanoTime();
                        ((ClickActionController)obj).stamp370 = l14;
                        if (!evalCheck68(obj) && ((ClickActionController)obj).count1026 < 0) {
                            execStep51(obj, obj2);
                            return;
                        }

                        ClickActionController.Phase hold4 = ClickActionController.Phase.HOLD;
                        ((ClickActionController)obj).phase12 = hold4;
                        return;
                    }

                    execStep214(obj, obj2);
                    if (!evalCheck68(obj) && ((ClickActionController)obj).count1026 < 0) {
                        execStep184(obj, obj2);
                        ClickActionController.Phase phase = ((ClickActionController)obj).phase12;
                        ClickActionController.Phase equip5 = ClickActionController.Phase.EQUIP;
                        if (phase == equip5) {
                            long obj46 = System.nanoTime();
                            ((ClickActionController)obj).stamp370 = obj46;
                            ClickActionController.Phase hold5 = ClickActionController.Phase.HOLD;
                            ((ClickActionController)obj).phase12 = hold5;
                        }

                        return;
                    }

                    long obj44 = System.nanoTime();
                    ((ClickActionController)obj).stamp370 = obj44;
                    if (((ClickActionController)obj).enabled417) {
                        long obj45 = calcNum111(obj, obj4);
                        ((ClickActionController)obj).stamp376 = obj45;
                    }

                    ClickActionController.Phase hold6 = ClickActionController.Phase.HOLD;
                    ((ClickActionController)obj).phase12 = hold6;
                    return;
                }

                ClickActionController.Phase obj47 = ((ClickActionController)obj).phase12;
                ClickActionController.Phase jump2 = ClickActionController.Phase.JUMP;
                if (obj47 == jump2) {
                    int tickCount3 = ((LocalPlayer)((ClickActionController)obj).state511).tickCount;
                    int i5 = ((ClickActionController)obj).count1032;
                    if (tickCount3 <= i5) {
                        return;
                    }

                    ClickActionController.Phase restore10 = ClickActionController.Phase.RESTORE;
                    ((ClickActionController)obj).phase12 = restore10;
                }

                ClickActionController.Phase obj48 = ((ClickActionController)obj).phase12;
                ClickActionController.Phase restore11 = ClickActionController.Phase.RESTORE;
                if (obj48 == restore11) {
                    execStep431(obj, obj2, obj4);
                }

                return;
            }

            execStep933(obj);
        }
    }

    public static boolean evalCheck141(Object obj) {
        if (((ClickActionController)obj).state511 != null && !((LocalPlayer)((ClickActionController)obj).state511).isSprinting()) {
            Input keyPresses = ((LocalPlayer)((ClickActionController)obj).state511).input.keyPresses;
            return !keyPresses.forward() && !keyPresses.backward() && !keyPresses.left() && !keyPresses.right() && !keyPresses.sprint();
        } else {
            return false;
        }
    }

    public static void execStep370(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6, int i, int i2, int i3) {
        int obj7 = i3;
        Object obj8 = ((ClickActionController)obj).state517;
        LocalPlayer player = ((Minecraft)obj2).player;
        if (obj8 != player) {
            ((ClickActionController)obj).state517 = null;
        }

        label15: {
            LocalPlayer player2 = ((Minecraft)obj2).player;
            ((ClickActionController)obj).state511 = player2;
            ClientLevel level = ((Minecraft)obj2).level;
            ((ClickActionController)obj).state512 = level;
            ClientPacketListener connection = ((LocalPlayer)((ClickActionController)obj).state511).connection;
            ((ClickActionController)obj).state513 = connection;
            ((ClickActionController)obj).state514 = obj3;
            ((ClickActionController)obj).state515 = obj4;
            ((ClickActionController)obj).predicate2 = (Predicate)obj5;
            ((ClickActionController)obj).booleanSupplier1 = (BooleanSupplier)obj6;
            ((ClickActionController)obj).count1033 = 0;
            ClickActionController.Phase prepare = ClickActionController.Phase.PREPARE;
            ((ClickActionController)obj).phase12 = prepare;
            long l = i * 1000000L;
            ((ClickActionController)obj).stamp364 = l;
            long l2 = i2 * 1000000L;
            ((ClickActionController)obj).stamp365 = l2;
            ClickActionController.Action windAuto = ClickActionController.Action.WIND_AUTO;
            if (obj3 != windAuto) {
                ClickActionController.Action windCamera = ClickActionController.Action.WIND_CAMERA;
                if (obj3 != windCamera) {
                    break label15;
                }
            }

            obj7 = 0;
        }

        long obj9 = obj7 * 1000000L;
        ((ClickActionController)obj).stamp366 = obj9;
        long l3 = System.nanoTime();
        ((ClickActionController)obj).stamp367 = l3;
        ((ClickActionController)obj).stamp371 = 0L;
        ((ClickActionController)obj).stamp370 = 0L;
        ((ClickActionController)obj).stamp369 = 0L;
        ((ClickActionController)obj).stamp368 = 0L;
        long l4 = ((ClickActionController)obj).stamp367 + 8000000000L;
        ((ClickActionController)obj).stamp361 = l4;
    }

    public static boolean evalCheck273(Object obj) {
        if (obj == null) {
            return false;
        } else if (((Minecraft)obj).player == null) {
            return false;
        } else if (((Minecraft)obj).gameMode == null) {
            return false;
        } else {
            AbstractContainerMenu containerMenu = ((Minecraft)obj).player.containerMenu;
            InventoryMenu inventoryMenu = ((Minecraft)obj).player.inventoryMenu;
            if (containerMenu != inventoryMenu) {
                return false;
            } else if (!((Minecraft)obj).player.inventoryMenu.getCarried().isEmpty()) {
                return false;
            } else {
                return ((Minecraft)obj).gui.screen() != null ? false : ((Minecraft)obj).gui.overlay() == null;
            }
        }
    }

    public static void execStep685(Object obj, Object obj2) {
        if (((ClickActionController)obj).enabled410 && ((Minecraft)obj2).gameMode != null) {
            int selectedSlot = ((LocalPlayer)((ClickActionController)obj).state511).getInventory().getSelectedSlot();
            int i = ((ClickActionController)obj).count1029;
            if (selectedSlot == i) {
                Inventory inventory = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
                int i2 = ((ClickActionController)obj).count1030;
                inventory.setSelectedSlot(i2);
                ((MultiPlayerGameModeAccessor1)((Minecraft)obj2).gameMode).veylance$syncSelectedSlot();
            }

            ((ClickActionController)obj).enabled410 = false;
        }
    }

    public static boolean evalCheck342(Object obj, Object obj2) {
        if (obj2 == null) {
            return false;
        }

        if (((ClickActionController)obj).state511 == null) {
            return false;
        }

        LocalPlayer player = ((Minecraft)obj2).player;
        Object obj3 = ((ClickActionController)obj).state511;
        if (player != obj3) {
            return false;
        }

        ClientLevel level = ((Minecraft)obj2).level;
        Object obj4 = ((ClickActionController)obj).state512;
        if (level != obj4) {
            return false;
        }

        ClientPacketListener connection = ((Minecraft)obj2).getConnection();
        Object obj5 = ((ClickActionController)obj).state513;
        return connection != obj5 ? false : ((ClientPacketListener)((ClickActionController)obj).state513).getConnection().isConnected();
    }

    public static void execStep911(Object obj, Object obj2) {
        if (runStep203(obj) && ((ClickActionController)obj).enabled408) {
            ClickActionController.Phase obj3 = ((ClickActionController)obj).phase12;
            ClickActionController.Phase restoreSync = ClickActionController.Phase.RESTORE_SYNC;
            if (obj3 != restoreSync && evalCheck342(obj, obj2)) {
                AbstractContainerMenu containerMenu = ((LocalPlayer)((ClickActionController)obj).state511).containerMenu;
                InventoryMenu inventoryMenu = ((LocalPlayer)((ClickActionController)obj).state511).inventoryMenu;
                if (containerMenu == inventoryMenu && ((LocalPlayer)((ClickActionController)obj).state511).inventoryMenu.getCarried().isEmpty()) {
                    execStep458(obj);
                }
            }
        }

        if (((ClickActionController)obj).state517 != null) {
            LocalPlayer player = ((Minecraft)obj2).player;
            Object obj4 = ((ClickActionController)obj).state517;
            if (player == obj4) {
                long obj5 = System.nanoTime();
                long l = ((ClickActionController)obj).stamp372;
                if (Long.compare(obj5 - l, 0L) < 0) {
                    if (runStep203(obj) && ((ClickActionController)obj).enabled408) {
                        ClickActionController.Phase obj6 = ((ClickActionController)obj).phase12;
                        ClickActionController.Phase restoreSync2 = ClickActionController.Phase.RESTORE_SYNC;
                        if (obj6 != restoreSync2) {
                            int obj7 = ((ClickActionController)obj).count1035;
                            int i = ((ClickActionController)obj).count1029;
                            if (obj7 == i) {
                                return;
                            }

                            int obj8 = ((ClickActionController)obj).count1034;
                            int i2 = ((ClickActionController)obj).count1028;
                            if (obj8 == i2) {
                                return;
                            }

                            int obj9 = ((ClickActionController)obj).count1034;
                            int i3 = ((ClickActionController)obj).count1029;
                            if (obj9 == i3) {
                                return;
                            }

                            int obj10 = ((ClickActionController)obj).count1035;
                            int i4 = ((ClickActionController)obj).count1028;
                            if (obj10 == i4) {
                                return;
                            }
                        }
                    }

                    AbstractContainerMenu containerMenu2 = ((LocalPlayer)((ClickActionController)obj).state517).containerMenu;
                    InventoryMenu inventoryMenu2 = ((LocalPlayer)((ClickActionController)obj).state517).inventoryMenu;
                    if (containerMenu2 == inventoryMenu2 && ((LocalPlayer)((ClickActionController)obj).state517).inventoryMenu.getCarried().isEmpty()) {
                        Inventory obj11;
                        ItemStack stack2;
                        label90: {
                            obj11 = ((LocalPlayer)((ClickActionController)obj).state517).getInventory();
                            int i5 = ((ClickActionController)obj).count1034;
                            ItemStack stack = obj11.getItem(i5);
                            int i6 = ((ClickActionController)obj).count1035;
                            stack2 = obj11.getItem(i6);
                            ItemStack stack3 = ((ClickActionController)obj).itemStack13;
                            boolean flag = evalCheck366(stack2, stack3);
                            if (!flag) {
                                if (stack2.isEmpty()) {
                                    break label90;
                                }

                                Item item = ((ClickActionController)obj).itemStack15.getItem();
                                if (stack2.is(item)) {
                                    break label90;
                                }
                            }

                            if (!((ClickActionController)obj).itemStack13.isEmpty()) {
                                ItemStack obj16 = ((ClickActionController)obj).itemStack13;
                                if (evalCheck366(stack2, obj16)) {
                                    ItemStack obj17 = ((ClickActionController)obj).itemStack13;
                                    if (evalCheck366(stack, obj17)) {
                                        ItemStack obj18 = ((ClickActionController)obj).itemStack14;
                                        ItemStack stack6 = ((ClickActionController)obj).itemStack13;
                                        if (!evalCheck366(obj18, stack6)) {
                                            int obj19 = ((ClickActionController)obj).count1034;
                                            ItemStack stack7 = ((ClickActionController)obj).itemStack14.copy();
                                            obj11.setItem(obj19, stack7);
                                            execStep658(obj);
                                        }
                                    }
                                }
                            }

                            return;
                        }

                        ItemStack obj12 = stack2.copy();
                        ((ClickActionController)obj).itemStack14 = obj12;
                        ClickActionController.Phase phase = ((ClickActionController)obj).phase12;
                        ClickActionController.Phase restoreSync3 = ClickActionController.Phase.RESTORE_SYNC;
                        if (phase == restoreSync3) {
                            int obj13 = ((ClickActionController)obj).count1028;
                            int i7 = ((ClickActionController)obj).count1034;
                            if (obj13 == i7) {
                                ItemStack obj14 = ((ClickActionController)obj).itemStack14.copy();
                                ((ClickActionController)obj).itemStack10 = obj14;
                            }
                        }

                        int obj15 = ((ClickActionController)obj).count1034;
                        ItemStack stack4 = ((ClickActionController)obj).itemStack14.copy();
                        obj11.setItem(obj15, stack4);
                        int i8 = ((ClickActionController)obj).count1035;
                        ItemStack stack5 = ((ClickActionController)obj).itemStack13.copy();
                        obj11.setItem(i8, stack5);
                        execStep658(obj);
                        return;
                    }

                    return;
                }
            }

            ((ClickActionController)obj).state517 = null;
        }
    }

    public static void execStep933(Object obj) {
        if (((ClickActionController)obj).count1036 >= 0 && !((ClickActionController)obj).enabled413 && ((ClickActionController)obj).state511 != null) {
            RotationController.update175((LocalPlayer)((ClickActionController)obj).state511);
        }

        ((ClickActionController)obj).enabled412 = false;
        ((ClickActionController)obj).enabled414 = false;
        ((ClickActionController)obj).enabled415 = false;
        ((ClickActionController)obj).enabled416 = false;
        ((ClickActionController)obj).enabled417 = false;
        ((ClickActionController)obj).stamp376 = 0L;
        ((ClickActionController)obj).stamp375 = 0L;
        ((ClickActionController)obj).stamp374 = 0L;
        ((ClickActionController)obj).count1033 = 0;
        ((ClickActionController)obj).count1036 = -1;
        ((ClickActionController)obj).windHopRotation = null;
        ((ClickActionController)obj).enabled413 = false;
        ((ClickActionController)obj).state511 = null;
        ((ClickActionController)obj).state512 = null;
        ((ClickActionController)obj).state513 = null;
        ((ClickActionController)obj).state514 = null;
        ((ClickActionController)obj).state515 = null;
        ((ClickActionController)obj).count1026 = -1;
        Predicate pred = predicate3;
        ((ClickActionController)obj).predicate2 = pred;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier8();
        ((ClickActionController)obj).booleanSupplier1 = booleanSupplier;
        ClickActionController.Phase idle = ClickActionController.Phase.IDLE;
        ((ClickActionController)obj).phase12 = idle;
        ((ClickActionController)obj).count1028 = -1;
        ((ClickActionController)obj).count1029 = -1;
        ((ClickActionController)obj).count1030 = -1;
        ((ClickActionController)obj).enabled408 = false;
        ((ClickActionController)obj).enabled409 = false;
        ((ClickActionController)obj).count1031 = 0;
        ItemStack empty = ItemStack.EMPTY;
        ((ClickActionController)obj).itemStack10 = empty;
        ((ClickActionController)obj).enabled410 = false;
        ((ClickActionController)obj).stamp363 = -1L;
        ((ClickActionController)obj).stamp366 = 0L;
        ((ClickActionController)obj).stamp365 = 0L;
        ((ClickActionController)obj).stamp364 = 0L;
        ((ClickActionController)obj).stamp371 = 0L;
        ((ClickActionController)obj).stamp370 = 0L;
        ((ClickActionController)obj).stamp369 = 0L;
        ((ClickActionController)obj).stamp368 = 0L;
        ((ClickActionController)obj).stamp367 = 0L;
        ItemStack empty2 = ItemStack.EMPTY;
        ((ClickActionController)obj).itemStack11 = empty2;
        ItemStack empty3 = ItemStack.EMPTY;
        ((ClickActionController)obj).itemStack12 = empty3;
    }

    public static void execStep51(Object obj, Object obj2) {
        execStep214(obj, obj2);
        execStep184(obj, obj2);
        execStep685(obj, obj2);
    }

    public static boolean evalCheck52(Object obj, long l) {
        if (Long.compare(((ClickActionController)obj).stamp376, 0L) == 0) {
            return true;
        }

        long obj2 = ((ClickActionController)obj).stamp376;
        long l2 = l - obj2;
        long l3 = ((ClickActionController)obj).stamp374;
        if (Long.compare(l2, l3) < 0) {
            return false;
        }

        long obj3 = ((ClickActionController)obj).stamp365;
        if (Long.compare(l2, obj3) >= 0) {
            return true;
        }

        long obj4 = l2 + 50000000L;
        long l4 = ((ClickActionController)obj).stamp375;
        return Long.compare(obj4, l4) > 0;
    }

    public static boolean evalCheck66(Object obj, Object obj2) {
        long obj3 = InventoryMoveModule.runStep122(obj2);
        ((ClickActionController)obj).stamp360 = obj3;
        Inventory inventory = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
        int i = ((ClickActionController)obj).count1028;
        ItemStack item = inventory.getItem(i);
        int i2 = ((ClickActionController)obj).count1029;
        ItemStack item2 = inventory.getItem(i2);
        ClickActionController.Phase phase = ((ClickActionController)obj).phase12;
        ClickActionController.Phase restoreSync = ClickActionController.Phase.RESTORE_SYNC;
        if (phase == restoreSync) {
            ((ClickActionController)obj).state517 = null;
            if (((ClickActionController)obj).count1031 >= 3) {
                execStep933(obj);
                return false;
            }

            ItemStack obj4 = ((ClickActionController)obj).itemStack10;
            if (evalCheck366(item, obj4)) {
                ItemStack obj5 = ((ClickActionController)obj).itemStack11;
                if (evalCheck366(item2, obj5)) {
                    execStep74(obj);
                }
            }

            ClickActionController.Phase restore = ClickActionController.Phase.RESTORE;
            ((ClickActionController)obj).phase12 = restore;
        } else if (!((ClickActionController)obj).enabled409) {
            if (evalCheck263(obj)) {
                ItemStack obj6 = ((ClickActionController)obj).itemStack11;
                if (evalCheck366(item, obj6)) {
                    execStep74(obj);
                }
            }

            ((ClickActionController)obj).enabled408 = false;
            ClickActionController.Phase restore2 = ClickActionController.Phase.RESTORE;
            ((ClickActionController)obj).phase12 = restore2;
        }

        return true;
    }

    public static boolean evalCheck68(Object obj) {
        return Long.compare(((ClickActionController)obj).stamp364, 0L) > 0
            || Long.compare(((ClickActionController)obj).stamp365, 0L) > 0
            || Long.compare(((ClickActionController)obj).stamp366, 0L) > 0;
    }

    public static void execStep184(Object obj, Object obj2) {
        Object obj3 = ((ClickActionController)obj).state514;
        ClickActionController.Action windAuto = ClickActionController.Action.WIND_AUTO;
        if (obj3 != windAuto) {
            boolean obj13 = ((ClickActionController)obj).enabled415;
            ClickActionController.Phase restore = ClickActionController.Phase.RESTORE;
            execStep29(obj, obj2, obj13, restore);
            long l = System.nanoTime();
            ((ClickActionController)obj).stamp371 = l;
        } else {
            if (!((ClickActionController)obj).enabled412) {
                boolean obj8;
                label36: {
                    Object obj4 = ((ClickActionController)obj).state511;
                    Object obj5 = ((ClickActionController)obj).state512;
                    if (!evalCheck53(obj4, obj5)) {
                        Object obj6 = ((ClickActionController)obj).state511;
                        Object obj7 = ((ClickActionController)obj).state512;
                        if (!evalCheck122(obj6, obj7, 2.5)) {
                            obj8 = false;
                            break label36;
                        }
                    }

                    obj8 = true;
                }

                ((ClickActionController)obj).enabled412 = obj8;
            }

            if (((ClickActionController)obj).enabled412 && !evalCheck378(obj, obj2)) {
                return;
            }

            Object obj9 = ((ClickActionController)obj).state511;
            Object obj10 = ((ClickActionController)obj).state512;
            boolean flag = evalCheck53(obj9, obj10);
            boolean flag2 = ((ClickActionController)obj).enabled412;
            ClickActionController.Phase phase;
            if (flag) {
                phase = ClickActionController.Phase.JUMP;
            } else {
                phase = ClickActionController.Phase.RESTORE;
            }

            execStep29(obj, obj2, flag2, phase);
            ClickActionController.Phase phase2 = ((ClickActionController)obj).phase12;
            ClickActionController.Phase jump = ClickActionController.Phase.JUMP;
            if (phase2 == jump) {
                int tickCount = ((LocalPlayer)((ClickActionController)obj).state511).tickCount;
                ((ClickActionController)obj).count1032 = tickCount;
                Object obj11 = ModuleRegistry.resolveObject333();
                if (obj11 != null) {
                    InventoryMoveModule.execStep484(obj11, obj2);
                }
            }

            long obj12 = System.nanoTime();
            ((ClickActionController)obj).stamp371 = obj12;
        }
    }

    public static boolean evalCheck122(Object obj, Object obj2, double d) {
        Vec3 obj3 = ((LocalPlayer)obj).position();
        double d2 = -d;
        Vec3 vec = obj3.add(0.0, d2, 0.0);
        Block collider = Block.COLLIDER;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext(obj3, vec, collider, none, (Entity)obj);
        BlockHitResult blockHitResult = ((ClientLevel)obj2).clip(clipContext);
        Type type = blockHitResult.getType();
        Type block = Type.BLOCK;
        if (type != block) {
            return false;
        }

        Direction direction = blockHitResult.getDirection();
        Direction up = Direction.UP;
        return direction == up;
    }

    public static int calcNum53(Object obj) {
        if (((ClickActionController)obj).count1026 < 0) {
            Object obj2 = ((ClickActionController)obj).state511;
            Object obj3 = ((ClickActionController)obj).state515;
            Predicate pred = ((ClickActionController)obj).predicate2;
            return runStep7(obj2, obj3, pred);
        } else {
            Inventory inventory = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
            int i = ((ClickActionController)obj).count1026;
            ItemStack item = inventory.getItem(i);
            Object obj4 = ((ClickActionController)obj).state515;
            return item.is((Item)obj4) && ((ClickActionController)obj).predicate2.test(item) ? ((ClickActionController)obj).count1026 : -1;
        }
    }

    public static void execStep412(Object obj, Object obj2, Object obj3) {
        Object obj4 = ((ClickActionController)obj).state511;
        Object obj5 = ((ClickActionController)obj).state515;
        Predicate pred = ((ClickActionController)obj).predicate2;
        int i = runStep7(obj4, obj5, pred);
        ((ClickActionController)obj).count1028 = i;
        if (((ClickActionController)obj).count1028 < 0) {
            execStep933(obj);
        } else {
            int selectedSlot = ((LocalPlayer)((ClickActionController)obj).state511).getInventory().getSelectedSlot();
            ((ClickActionController)obj).count1030 = selectedSlot;
            int i2 = ((ClickActionController)obj).count1028;
            int i3;
            if (i2 < 9) {
                i3 = ((ClickActionController)obj).count1028;
            } else {
                i3 = ((ClickActionController)obj).count1030;
            }

            ((ClickActionController)obj).count1029 = i3;
            Inventory inventory = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
            int i4 = ((ClickActionController)obj).count1028;
            ItemStack stack = inventory.getItem(i4).copy();
            ((ClickActionController)obj).itemStack12 = stack;
            ItemCooldowns cooldowns = ((LocalPlayer)((ClickActionController)obj).state511).getCooldowns();
            ItemStack stack2 = ((ClickActionController)obj).itemStack12;
            if (cooldowns.isOnCooldown(stack2)) {
                execStep933(obj);
            } else {
                int obj6 = ((ClickActionController)obj).count1028;
                boolean flag;
                boolean flag2;
                if (obj6 >= 9) {
                    flag = true;
                    flag2 = true;
                } else {
                    flag = false;
                    flag2 = false;
                }

                ItemStack obj7;
                if (flag2) {
                    Inventory inventory2 = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
                    int i5 = ((ClickActionController)obj).count1029;
                    obj7 = inventory2.getItem(i5).copy();
                } else {
                    obj7 = ItemStack.EMPTY;
                }

                Runnable obj8;
                boolean flag4;
                label43: {
                    label42: {
                        ((ClickActionController)obj).itemStack11 = obj7;
                        obj8 = resolveRunnable110((ClickActionController)obj, flag, (Minecraft)obj2);
                        boolean flag3 = ((ClickActionController)obj).enabled415;
                        if (!flag3) {
                            Object obj9 = ((ClickActionController)obj).state514;
                            ClickActionController.Action windAuto = ClickActionController.Action.WIND_AUTO;
                            if (obj9 != windAuto) {
                                break label42;
                            }

                            Object obj10 = ((ClickActionController)obj).state511;
                            Object obj11 = ((ClickActionController)obj).state512;
                            if (!evalCheck122(obj10, obj11, 2.5)) {
                                break label42;
                            }
                        }

                        flag4 = true;
                        break label43;
                    }

                    flag4 = false;
                }

                Runnable obj12 = resolveRunnable134((ClickActionController)obj, (Minecraft)obj2, flag4);
                if (InventoryMoveModule.runStep143(obj3, obj2, obj8, obj12, obj8)) {
                    ((ClickActionController)obj).enabled408 = false;
                    long l = InventoryMoveModule.runStep122(obj3);
                    ((ClickActionController)obj).stamp360 = l;
                    ClickActionController.Phase restoreSync = ClickActionController.Phase.RESTORE_SYNC;
                    ((ClickActionController)obj).phase12 = restoreSync;
                    if (!evalCheck207(obj3)) {
                        execStep933(obj);
                    } else if (((ClickActionController)obj).enabled414) {
                        Object obj13 = ((ClickActionController)obj).state511;
                        float f = ((ClickActionController)obj).ratio1328;
                        float f2 = ((ClickActionController)obj).ratio1329;
                        RotationController.setRotation((LocalPlayer)obj13, f, f2, 2);
                    }
                }
            }
        }
    }

    public static void execStep431(Object obj, Object obj2, Object obj3) {
        boolean obj4;
        if (((ClickActionController)obj).enabled417 && ((ClickActionController)obj).enabled408 && obj3 != null && ((InventoryMoveModule)obj3).isEnabled()) {
            obj4 = true;
        } else {
            obj4 = false;
        }

        if (!obj4 && Long.compare(((ClickActionController)obj).stamp363, 0L) >= 0) {
            long obj5 = ((ClickActionController)obj).stamp362;
            long l = ((ClickActionController)obj).stamp363;
            if (Long.compare(obj5, l) <= 0) {
                return;
            }
        }

        if (Long.compare(((ClickActionController)obj).stamp371, 0L) != 0) {
            long obj6 = System.nanoTime();
            long l2 = ((ClickActionController)obj).stamp371;
            long l3 = obj6 - l2;
            long l4 = ((ClickActionController)obj).stamp366;
            if (Long.compare(l3, l4) < 0) {
                return;
            }
        }

        execStep685(obj, obj2);
        if (!((ClickActionController)obj).enabled408) {
            execStep933(obj);
        } else {
            if (!((ClickActionController)obj).enabled409 && obj3 != null && InventoryMoveModule.runStep102(obj3, obj2)) {
                if (evalCheck263(obj)) {
                    Inventory inventory = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
                    int i = ((ClickActionController)obj).count1028;
                    ItemStack item = inventory.getItem(i);
                    ItemStack stack = ((ClickActionController)obj).itemStack11;
                    if (evalCheck366(item, stack)) {
                        execStep74(obj);
                    }
                }

                ((ClickActionController)obj).enabled408 = false;
                execStep933(obj);
                return;
            }

            if (!evalCheck207(obj3) && evalCheck129(obj2)) {
                if ((obj3 == null || !((InventoryMoveModule)obj3).isEnabled()) && !evalCheck392(obj)) {
                    return;
                }

                Inventory inventory2 = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
                int i2 = ((ClickActionController)obj).count1028;
                ItemStack item2 = inventory2.getItem(i2);
                Inventory inventory3 = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
                int i3 = ((ClickActionController)obj).count1029;
                ItemStack item3 = inventory3.getItem(i3);
                ItemStack stack2 = ((ClickActionController)obj).itemStack11;
                boolean flag = evalCheck366(item2, stack2);
                label79:
                if (flag) {
                    if (!item3.isEmpty()) {
                        Item item4 = ((ClickActionController)obj).itemStack12.getItem();
                        if (!item3.is(item4)) {
                            break label79;
                        }
                    }

                    Runnable obj7 = resolveRunnable178((ClickActionController)obj, (Minecraft)obj2);
                    boolean flag2;
                    if (obj3 != null) {
                        flag2 = InventoryMoveModule.runStep36(obj3, obj2, obj7);
                    } else {
                        obj7.run();
                        flag2 = true;
                    }

                    if (!flag2) {
                        return;
                    }

                    Object obj8 = ((ClickActionController)obj).state511;
                    ((ClickActionController)obj).state517 = obj8;
                    int i4 = ((ClickActionController)obj).count1028;
                    ((ClickActionController)obj).count1034 = i4;
                    int i5 = ((ClickActionController)obj).count1029;
                    ((ClickActionController)obj).count1035 = i5;
                    ItemStack stack3 = ((ClickActionController)obj).itemStack11.copy();
                    ((ClickActionController)obj).itemStack13 = stack3;
                    ItemStack stack4 = item3.copy();
                    ((ClickActionController)obj).itemStack14 = stack4;
                    ItemStack stack5 = ((ClickActionController)obj).itemStack12.copy();
                    ((ClickActionController)obj).itemStack15 = stack5;
                    long l5 = System.nanoTime();
                    int i6 = Long.compare(((ClickActionController)obj).stamp371, 0L);
                    long l6;
                    if (i6 != 0) {
                        l6 = 3000000000L;
                    } else {
                        l6 = 1500000000L;
                    }

                    long obj9 = l5 + l6;
                    ((ClickActionController)obj).stamp372 = obj9;
                    ItemStack stack6 = item3.copy();
                    ((ClickActionController)obj).itemStack10 = stack6;
                    int i7 = ((ClickActionController)obj).count1031 + 1;
                    ((ClickActionController)obj).count1031 = i7;
                    ClickActionController.Phase restoreSync = ClickActionController.Phase.RESTORE_SYNC;
                    ((ClickActionController)obj).phase12 = restoreSync;
                    long l7;
                    if (obj3 == null) {
                        l7 = 0L;
                    } else {
                        l7 = InventoryMoveModule.runStep122(obj3);
                    }

                    ((ClickActionController)obj).stamp360 = l7;
                    if (!evalCheck207(obj3)) {
                        execStep933(obj);
                    }

                    return;
                }

                execStep933(obj);
                return;
            }
        }
    }

    public static boolean evalCheck202(Object obj, Object obj2, Object obj3) {
        int obj4 = calcNum53(obj);
        ((ClickActionController)obj).count1028 = obj4;
        if (((ClickActionController)obj).count1028 < 0) {
            execStep933(obj);
            return false;
        }

        int selectedSlot = ((LocalPlayer)((ClickActionController)obj).state511).getInventory().getSelectedSlot();
        ((ClickActionController)obj).count1030 = selectedSlot;
        int i = ((ClickActionController)obj).count1028;
        int i2;
        if (i < 9) {
            i2 = ((ClickActionController)obj).count1028;
        } else {
            i2 = ((ClickActionController)obj).count1030;
        }

        ((ClickActionController)obj).count1029 = i2;
        Inventory inventory = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
        int i3 = ((ClickActionController)obj).count1028;
        ItemStack stack = inventory.getItem(i3).copy();
        ((ClickActionController)obj).itemStack12 = stack;
        ItemCooldowns cooldowns = ((LocalPlayer)((ClickActionController)obj).state511).getCooldowns();
        ItemStack stack2 = ((ClickActionController)obj).itemStack12;
        if (cooldowns.isOnCooldown(stack2)) {
            execStep933(obj);
            return false;
        }

        if (((ClickActionController)obj).count1028 < 9) {
            return true;
        }

        Object obj5 = ((ClickActionController)obj).state517;
        label48:
        if (obj5 != null) {
            int obj6 = ((ClickActionController)obj).count1034;
            int i4 = ((ClickActionController)obj).count1028;
            if (obj6 != i4) {
                int obj7 = ((ClickActionController)obj).count1034;
                int i5 = ((ClickActionController)obj).count1029;
                if (obj7 != i5) {
                    break label48;
                }
            }

            ((ClickActionController)obj).state517 = null;
        }

        Inventory inventory2 = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
        int i6 = ((ClickActionController)obj).count1029;
        ItemStack stack3 = inventory2.getItem(i6).copy();
        ((ClickActionController)obj).itemStack11 = stack3;
        Runnable task = resolveRunnable195((ClickActionController)obj, (Minecraft)obj2);
        boolean flag;
        if (obj3 != null) {
            flag = InventoryMoveModule.runStep353(obj3, obj2, task);
        } else {
            task.run();
            flag = true;
        }

        if (!flag) {
            return false;
        }

        ((ClickActionController)obj).enabled408 = true;
        boolean flag2 = evalCheck207(obj3);
        boolean flag3 = !flag2;
        ((ClickActionController)obj).enabled409 = flag3;
        if (((ClickActionController)obj).enabled409) {
            long obj8 = System.nanoTime();
            ((ClickActionController)obj).stamp369 = obj8;
        }

        long obj9;
        if (obj3 == null) {
            obj9 = 0L;
        } else {
            obj9 = InventoryMoveModule.runStep122(obj3);
        }

        ((ClickActionController)obj).stamp360 = obj9;
        return true;
    }

    public static void execStep458(Object obj) {
        Inventory inventory = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
        int i = ((ClickActionController)obj).count1028;
        ItemStack item = inventory.getItem(i);
        int i2 = ((ClickActionController)obj).count1029;
        ItemStack item2 = inventory.getItem(i2);
        Object obj2 = ((ClickActionController)obj).state517;
        Object obj3 = ((ClickActionController)obj).state511;
        if (obj2 == obj3) {
            long obj4 = System.nanoTime();
            long l = ((ClickActionController)obj).stamp372;
            if (Long.compare(obj4 - l, 0L) < 0) {
                int obj5 = ((ClickActionController)obj).count1035;
                int i3 = ((ClickActionController)obj).count1029;
                if (obj5 == i3) {
                    int obj6 = ((ClickActionController)obj).count1034;
                    int i4 = ((ClickActionController)obj).count1028;
                    if (obj6 != i4) {
                        int obj7 = ((ClickActionController)obj).count1034;
                        int i5 = ((ClickActionController)obj).count1029;
                        if (obj7 != i5) {
                            ItemStack obj8 = ((ClickActionController)obj).itemStack11;
                            if (!evalCheck366(item2, obj8)) {
                                ItemStack obj9 = ((ClickActionController)obj).itemStack12;
                                boolean flag = evalCheck366(item2, obj9);
                                label125:
                                if (!flag) {
                                    if (!item2.isEmpty()) {
                                        Item item3 = ((ClickActionController)obj).itemStack15.getItem();
                                        if (!item2.is(item3)) {
                                            break label125;
                                        }
                                    }

                                    ItemStack obj10 = item2.copy();
                                    ((ClickActionController)obj).itemStack14 = obj10;
                                    int i6 = ((ClickActionController)obj).count1034;
                                    ItemStack stack = ((ClickActionController)obj).itemStack14.copy();
                                    inventory.setItem(i6, stack);
                                    if (Long.compare(((ClickActionController)obj).stamp371, 0L) == 0) {
                                        int obj11 = ((ClickActionController)obj).count1029;
                                        ItemStack stack2 = ((ClickActionController)obj).itemStack12.copy();
                                        inventory.setItem(obj11, stack2);
                                    }

                                    execStep658(obj);
                                    int i7 = ((ClickActionController)obj).count1028;
                                    item = inventory.getItem(i7);
                                    int i8 = ((ClickActionController)obj).count1029;
                                    item2 = inventory.getItem(i8);
                                }
                            }
                        }
                    }
                }
            }
        }

        Object obj12 = ModuleRegistry.resolveObject333();
        if (((ClickActionController)obj).enabled409 || evalCheck207(obj12)) {
            ItemStack obj13 = ((ClickActionController)obj).itemStack12;
            ItemStack stack3 = ((ClickActionController)obj).itemStack11;
            if (!evalCheck366(obj13, stack3)) {
                if (!((ClickActionController)obj).itemStack11.isEmpty() || Long.compare(((ClickActionController)obj).stamp371, 0L) == 0) {
                    ItemStack obj14 = ((ClickActionController)obj).itemStack11;
                    if (evalCheck366(item2, obj14)) {
                        ItemStack obj15 = ((ClickActionController)obj).itemStack11;
                        if (evalCheck366(item, obj15)) {
                            if (!((ClickActionController)obj).itemStack11.isEmpty()) {
                                ItemStack obj16 = item2.copy();
                                ((ClickActionController)obj).itemStack11 = obj16;
                            }

                            int obj17 = ((ClickActionController)obj).count1028;
                            ItemStack stack4 = ((ClickActionController)obj).itemStack11.copy();
                            inventory.setItem(obj17, stack4);
                            if (Long.compare(((ClickActionController)obj).stamp371, 0L) == 0) {
                                int obj18 = ((ClickActionController)obj).count1029;
                                ItemStack stack5 = ((ClickActionController)obj).itemStack12.copy();
                                inventory.setItem(obj18, stack5);
                            }

                            return;
                        }
                    }
                }

                ItemStack obj19 = ((ClickActionController)obj).itemStack12;
                if (evalCheck366(item, obj19)) {
                    ItemStack obj20 = ((ClickActionController)obj).itemStack12;
                    if (evalCheck366(item2, obj20) || Long.compare(((ClickActionController)obj).stamp371, 0L) != 0 && item2.isEmpty()) {
                        if (Long.compare(((ClickActionController)obj).stamp371, 0L) == 0 && ((ClickActionController)obj).predicate2.test(item)) {
                            obj19 = item.copy();
                            ((ClickActionController)obj).itemStack12 = obj19;
                            int i9 = ((ClickActionController)obj).count1029;
                            ItemStack stack6 = ((ClickActionController)obj).itemStack12.copy();
                            inventory.setItem(i9, stack6);
                        }

                        int obj21 = ((ClickActionController)obj).count1028;
                        obj20 = ((ClickActionController)obj).itemStack11.copy();
                        inventory.setItem(obj21, obj20);
                        return;
                    }
                }

                ItemStack obj22 = ((ClickActionController)obj).itemStack11;
                if (evalCheck366(item2, obj22)) {
                    ItemStack obj23 = ((ClickActionController)obj).itemStack12;
                    if (evalCheck366(item, obj23)) {
                        int obj24 = Long.compare(((ClickActionController)obj).stamp369, 0L);
                        long l2;
                        if (obj24 != 0) {
                            l2 = ((ClickActionController)obj).stamp369;
                        } else if (obj12 != null) {
                            l2 = InventoryMoveModule.runStep96(obj12);
                        } else {
                            l2 = ((ClickActionController)obj).stamp368;
                        }

                        boolean obj26;
                        label95: {
                            if (((ClickActionController)obj).enabled409 && Long.compare(l2, 0L) != 0) {
                                long obj25 = System.nanoTime() - l2;
                                long l3 = calcNum125(obj);
                                if (Long.compare(obj25, l3) >= 0) {
                                    obj26 = false;
                                    break label95;
                                }
                            }

                            obj26 = true;
                        }

                        if (obj26) {
                            if (!((ClickActionController)obj).itemStack11.isEmpty()) {
                                ItemStack obj27 = item2.copy();
                                ((ClickActionController)obj).itemStack11 = obj27;
                            }

                            if (Long.compare(((ClickActionController)obj).stamp371, 0L) == 0 && ((ClickActionController)obj).predicate2.test(item)) {
                                ItemStack obj28 = item.copy();
                                ((ClickActionController)obj).itemStack12 = obj28;
                            }

                            int obj29 = ((ClickActionController)obj).count1028;
                            ItemStack stack7 = ((ClickActionController)obj).itemStack11.copy();
                            inventory.setItem(obj29, stack7);
                            if (Long.compare(((ClickActionController)obj).stamp371, 0L) == 0) {
                                int obj30 = ((ClickActionController)obj).count1029;
                                ItemStack stack8 = ((ClickActionController)obj).itemStack12.copy();
                                inventory.setItem(obj30, stack8);
                                return;
                            }
                        } else if (Long.compare(((ClickActionController)obj).stamp371, 0L) == 0) {
                            ((ClickActionController)obj).enabled408 = false;
                            ((ClickActionController)obj).enabled409 = false;
                            ClickActionController.Phase restore = ClickActionController.Phase.RESTORE;
                            ((ClickActionController)obj).phase12 = restore;
                            return;
                        }

                        return;
                    }
                }
            }
        }
    }

    public static boolean evalCheck207(Object obj) {
        return obj != null && InventoryMoveModule.runStep384(obj);
    }

    public static boolean evalCheck235(Object obj) {
        return !((LocalPlayer)obj).isInWater()
            && !((LocalPlayer)obj).isInLava()
            && !((LocalPlayer)obj).onClimbable()
            && !((LocalPlayer)obj).isPassenger()
            && !((LocalPlayer)obj).isFallFlying()
            && !((LocalPlayer)obj).getAbilities().flying;
    }

    public static boolean evalCheck263(Object obj) {
        if (((ClickActionController)obj).count1029 < 0) {
            return false;
        }

        if (((ClickActionController)obj).itemStack12.isEmpty()) {
            return false;
        }

        Inventory inventory = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
        int i = ((ClickActionController)obj).count1029;
        ItemStack item = inventory.getItem(i);
        Item item2 = ((ClickActionController)obj).itemStack12.getItem();
        return item.is(item2);
    }

    public static long calcNum111(Object obj, Object obj2) {
        if (((ClickActionController)obj).enabled408) {
            int obj3 = Long.compare(((ClickActionController)obj).stamp369, 0L);
            long l;
            if (obj3 != 0) {
                l = ((ClickActionController)obj).stamp369;
            } else {
                l = System.nanoTime();
            }

            return l;
        } else {
            int obj4 = ((ClickActionController)obj).count1029;
            int i = ((ClickActionController)obj).count1030;
            if (obj4 != i) {
                return ((ClickActionController)obj).stamp370;
            } else if (((ClickActionController)obj).count1026 < 0) {
                return 0L;
            } else {
                return obj2 != null && Long.compare(InventoryMoveModule.runStep96(obj2), 0L) != 0
                    ? InventoryMoveModule.runStep96(obj2)
                    : ((ClickActionController)obj).stamp370;
            }
        }
    }

    public static void execStep658(Object obj) {
        long obj2 = System.nanoTime() + 1500000000L;
        long l = ((ClickActionController)obj).stamp372;
        if (Long.compare(obj2 - l, 0L) > 0) {
            ((ClickActionController)obj).stamp372 = obj2;
        }
    }

    public static boolean evalCheck366(Object obj, Object obj2) {
        boolean empty = ((ItemStack)obj).isEmpty();
        boolean flag;
        if (empty) {
            flag = ((ItemStack)obj2).isEmpty();
        } else {
            if (!((ItemStack)obj2).isEmpty()) {
                Item item = ((ItemStack)obj2).getItem();
                if (((ItemStack)obj).is(item)) {
                    return true;
                }
            }

            flag = false;
        }

        return flag;
    }

    private boolean prepareWindHop() {
        LocalPlayer player = (LocalPlayer)state511;
        if (player == null) return false;
        if (count1036 < 0) {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            count1036 = player.tickCount;
            ratio1325 = player.getYRot() + (float)random.nextGaussian() * 2.5F;
            ratio1326 = random.nextFloat(83.5F, 90F);
            ratio1327 = random.nextFloat(72F, 80F);
            windHopRotation = new WindHopRotation();
        }
        if (player.tickCount - count1036 > 12) {
            phase12 = Phase.RESTORE;
            return false;
        }
        if (windHopRotation == null) windHopRotation = new WindHopRotation();
        float yaw = RotationController.check280(player) ? RotationController.yaw() : player.getYRot();
        float pitch = RotationController.check280(player) ? RotationController.pitch() : player.getXRot();
        float[] next = windHopRotation.step(player.tickCount, yaw, pitch, ratio1325, ratio1326);
        RotationController.setOwnedRotation(this, player, next[0], next[1], 2);
        return next[1] >= ratio1327;
    }

    public static boolean evalCheck378(Object obj, Object obj2) {
        ClickActionController controller = (ClickActionController)obj;
        if ("WindHop".equals(controller.clickActionModule1.resolveChoiceSetting9().getValue())) {
            return controller.prepareWindHop();
        }
        if (!ClickActionModule.neuroWindRotationImpl(controller.clickActionModule1)) {
            return true;
        }

        ThreadLocalRandom obj3 = ThreadLocalRandom.current();
        if (((ClickActionController)obj).count1036 < 0) {
            int tickCount = ((LocalPlayer)((ClickActionController)obj).state511).tickCount;
            ((ClickActionController)obj).count1036 = tickCount;
            float yRot = ((LocalPlayer)((ClickActionController)obj).state511).getYRot();
            float f = (float)obj3.nextGaussian() * 2.5F;
            float f2 = yRot + f;
            ((ClickActionController)obj).ratio1325 = f2;
            float f3 = obj3.nextFloat() * 6.5F;
            float f4 = 83.5F + f3;
            float f5 = Math.min(90.0F, f4);
            ((ClickActionController)obj).ratio1326 = f5;
            int i = obj3.nextInt(3);
            int i2 = 1 + i;
            ((ClickActionController)obj).count1037 = i2;
            float f6 = obj3.nextFloat() * 8.0F;
            float f7 = 72.0F + f6;
            ((ClickActionController)obj).ratio1327 = f7;
        }

        int tickCount2 = ((LocalPlayer)((ClickActionController)obj).state511).tickCount;
        int i3 = ((ClickActionController)obj).count1036;
        if (tickCount2 - i3 > 12) {
            return true;
        }

        Object obj4 = ((ClickActionController)obj).state511;
        float f8 = ((ClickActionController)obj).ratio1325;
        float f9 = ((ClickActionController)obj).ratio1326;
        int i4 = ((ClickActionController)obj).count1037;
        RotationController.update173((LocalPlayer)obj4, f8, f9, i4);
        if (!RotationController.check280((LocalPlayer)((ClickActionController)obj).state511)) {
            return false;
        }

        float obj5 = RotationController.pitch();
        float f10 = ((ClickActionController)obj).ratio1327;
        int i5 = obj5 != f10 ? (!Float.isNaN(obj5) && !Float.isNaN(f10) ? Float.compare(obj5, f10) : -1) : 0;
        return i5 >= 0;
    }

    public static boolean evalCheck392(Object obj) {
        return ((ClickActionController)obj).count1033 > 0 && evalCheck141(obj);
    }

    public static void execStep74(Object obj) {
        Inventory inventory = ((LocalPlayer)((ClickActionController)obj).state511).getInventory();
        int i = ((ClickActionController)obj).count1028;
        ItemStack stack = inventory.getItem(i).copy();
        int i2 = ((ClickActionController)obj).count1028;
        int i3 = ((ClickActionController)obj).count1029;
        ItemStack stack2 = inventory.getItem(i3).copy();
        inventory.setItem(i2, stack2);
        int i4 = ((ClickActionController)obj).count1029;
        inventory.setItem(i4, stack);
    }

    public static boolean evalCheck129(Object obj) {
        if (obj == null) {
            return false;
        }

        if (((Minecraft)obj).player == null) {
            return false;
        }

        if (((Minecraft)obj).gameMode == null) {
            return false;
        }

        AbstractContainerMenu containerMenu = ((Minecraft)obj).player.containerMenu;
        InventoryMenu inventoryMenu = ((Minecraft)obj).player.inventoryMenu;
        if (containerMenu != inventoryMenu) {
            return false;
        }

        if (!((Minecraft)obj).player.inventoryMenu.getCarried().isEmpty()) {
            return false;
        }

        boolean obj2 = ((Minecraft)obj).gui.screen() instanceof AbstractContainerScreen;
        return obj2 ? false : ((Minecraft)obj).gui.overlay() == null;
    }

    public static long calcNum125(Object obj) {
        int obj2 = 0;
        if (((ClickActionController)obj).state513 != null && ((ClickActionController)obj).state511 != null) {
            Object obj3 = ((ClickActionController)obj).state513;
            UUID uuid = ((LocalPlayer)((ClickActionController)obj).state511).getUUID();
            PlayerInfo playerInfo = ((ClientPacketListener)obj3).getPlayerInfo(uuid);
            if (playerInfo != null) {
                obj2 = playerInfo.getLatency();
            }
        }

        int obj4 = obj2 + 80;
        int i = Math.min(500, obj4);
        return Math.max(150, i) * 1000000L;
    }

    public static BooleanSupplier makeReturn633(ClickActionController clickActionController, ClickActionController.Action action) {
        return () -> ClickActionController.readValue128(clickActionController, action);
    }

    public static Runnable makeReturn634(ClickActionController clickActionController, Minecraft mc) {
        return () -> { ClickActionController.writeValue93(clickActionController, mc); };
    }

    public static Runnable makeReturn635(ClickActionController clickActionController, boolean flag, Minecraft mc) {
        return () -> { ClickActionController.writeValue94(clickActionController, flag, mc); };
    }

    public static Runnable makeReturn636(ClickActionController clickActionController, Minecraft mc, boolean flag) {
        return () -> { ClickActionController.writeValue95(clickActionController, mc, flag); };
    }

    public static Runnable makeReturn637(ClickActionController clickActionController, Minecraft mc) {
        return () -> { ClickActionController.writeValue96(clickActionController, mc); };
    }

    public static boolean readValue127() {
        return lmb_new_0();
    }

    public static boolean readValue128(ClickActionController clickActionController, ClickActionController.Action action) {
        return clickActionController.lmb_request_0(action);
    }

    public static void writeValue93(ClickActionController clickActionController, Minecraft mc) {
        clickActionController.lmb_equip_0(mc);
    }

    public static void writeValue94(ClickActionController clickActionController, boolean flag, Minecraft mc) {
        clickActionController.lmb_combined_0(flag, mc);
    }

    public static void writeValue95(ClickActionController clickActionController, Minecraft mc, boolean flag) {
        clickActionController.lmb_combined_1(mc, flag);
    }

    public static void writeValue96(ClickActionController clickActionController, Minecraft mc) {
        clickActionController.lmb_restore_0(mc);
    }

    public static boolean readValue129() {
        return lmb_reset_0();
    }

    public static boolean readValue131(ItemStack stack) {
        return lmb_static_0(stack);
    }

    static {
        Predicate obj = resolvePredicate169();
        predicate3 = obj;
    }

    public enum Action {
        WIND_AUTO,
        WIND_CAMERA,
        PEARL,
        ITEM;

        public static Object resolveObject451(Object obj) {
            Enum obj2 = Enum.valueOf(ClickActionController.Action.class, (String)obj);
            return (ClickActionController.Action)obj2;
        }

        public static Object resolveObject677() {
            return (ClickActionController.Action[])values().clone();
        }

        public static Object resolveObject212() {
            ClickActionController.Action[] obj = new ClickActionController.Action[4];
            ClickActionController.Action windAuto = WIND_AUTO;
            obj[0] = windAuto;
            ClickActionController.Action windCamera = WIND_CAMERA;
            obj[1] = windCamera;
            ClickActionController.Action pearl = PEARL;
            obj[2] = pearl;
            ClickActionController.Action item = ITEM;
            obj[3] = item;
            return obj;
        }

        public static Object resolveObject703(Object obj) {
            ClickActionController.Action pearl = PEARL;
            Item item;
            if (obj == pearl) {
                item = Items.ENDER_PEARL;
            } else {
                item = Items.WIND_CHARGE;
            }

            return item;
        }
    }

    public enum Phase {
        IDLE,
        PREPARE,
        EQUIP,
        HOLD,
        JUMP,
        RESTORE,
        RESTORE_SYNC;

        public static Object resolveObject5(Object obj) {
            Enum obj2 = Enum.valueOf(ClickActionController.Phase.class, (String)obj);
            return (ClickActionController.Phase)obj2;
        }

        public static Object resolveObject367() {
            return (ClickActionController.Phase[])values().clone();
        }

        public static Object resolveObject702() {
            ClickActionController.Phase[] obj = new ClickActionController.Phase[7];
            ClickActionController.Phase idle = IDLE;
            obj[0] = idle;
            ClickActionController.Phase prepare = PREPARE;
            obj[1] = prepare;
            ClickActionController.Phase equip = EQUIP;
            obj[2] = equip;
            ClickActionController.Phase hold = HOLD;
            obj[3] = hold;
            ClickActionController.Phase jump = JUMP;
            obj[4] = jump;
            ClickActionController.Phase restore = RESTORE;
            obj[5] = restore;
            ClickActionController.Phase restoreSync = RESTORE_SYNC;
            obj[6] = restoreSync;
            return obj;
        }
    }

}
