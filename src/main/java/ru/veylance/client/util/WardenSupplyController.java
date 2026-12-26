package ru.veylance.client.util;
import ru.veylance.client.module.player.KTLeaveModule;
import ru.veylance.client.module.combat.killaura.LookRotation;
import ru.veylance.client.module.combat.killaura.RotationController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WardenSupplyController {
    private static final Object state452;
    private final ContainerTransferSession containerTransferSession;
    private final Map table84;
    private final MillisTimer millisTimer54;
    private final MillisTimer millisTimer55;
    private final MillisTimer millisTimer56;
    private final MillisTimer millisTimer57;
    private boolean enabled325;
    private int count937;
    private int count938;
    private boolean enabled326;
    private final Consumer consumer4;
    private final Object state453;
    private final WardenModifierTimers wardenModifierTimers1;
    private WardenSupplyController.Mode mode3;
    private WardenSupplyController.Stage stage5;
    private volatile boolean enabled327;
    private boolean enabled328;
    private boolean enabled329;
    private boolean enabled330;
    private int count939;
    private Object state454;
    private Object state455;
    private Object state456;
    private String label389;

    public WardenSupplyController(Object obj, WardenModifierTimers wardenModifierTimers, Consumer consumer) {
        this.containerTransferSession = new ContainerTransferSession();
        this.table84 = new HashMap();
        this.millisTimer54 = new MillisTimer();
        this.millisTimer55 = new MillisTimer();
        this.millisTimer56 = new MillisTimer();
        this.millisTimer57 = new MillisTimer();
        this.enabled325 = true;
        this.count938 = -1;
        this.mode3 = WardenSupplyController.Mode.deposit;
        this.stage5 = WardenSupplyController.Stage.deposit;
        this.label389 = "Разгрузка на складе";
        this.state453 = obj;
        this.wardenModifierTimers1 = wardenModifierTimers;
        this.consumer4 = consumer;
    }

    public void process231(WardenSupplyController.Mode mode) {
        execStep491(this, mode);
    }

    public void cancel(Minecraft mc) {
        cancelImpl(this, mc);
    }

    public boolean check200() {
        return runStep85(this);
    }

    public boolean active() {
        return activeImpl(this);
    }

    public boolean complete() {
        return completeImpl(this);
    }

    public boolean check207() {
        return runStep248(this);
    }

    public boolean check206() {
        return runStep89(this);
    }

    public Vec3 resolveVec310() {
        return (Vec3)resolveObject141(this);
    }

    public BlockPos target() {
        return (BlockPos)targetImpl(this);
    }

    public BlockPos resolveBlockPos() {
        return (BlockPos)resolveObject185(this);
    }

    public String status() {
        return (String)statusImpl(this);
    }

    public boolean check204(Minecraft mc) {
        return runStep267(this, mc);
    }

    public boolean check205(Minecraft mc) {
        return runStep265(this, mc);
    }

    public boolean check203(Minecraft mc) {
        return runStep345(this, mc);
    }

    public void update127(Minecraft mc, Packet packet) {
        execStep405(this, mc, packet);
    }

    public void update128(Minecraft mc, WardenRouteConfig wardenRouteConfig, WardenSupplyController.Mode mode, boolean flag) {
        execStep281(this, mc, wardenRouteConfig, mode, flag);
    }

    public static boolean check201(ItemStack var0_arg) {
        Object obj = var0_arg;
        return !((ItemStack)obj).isEmpty()
            && !runStep266(obj)
            && !runStep200(obj)
            && !evalCheck49(obj)
            && !KTLeaveModule.check259((ItemStack)obj);
        }

    private static boolean check208(ItemStack stack) {
        return runStep266(stack);
    }

    private static boolean check202(ItemStack stack) {
        return runStep200(stack);
    }

    private static void lmb_equip_0(Minecraft var0_arg, int i) {
        Object obj = var0_arg;
        InventoryMenu inventoryMenu = ((Minecraft)obj).player.inventoryMenu;
        if (!inventoryMenu.getCarried().isEmpty()) {
            ContainerInput pickup = ContainerInput.PICKUP;
            InventoryTransactions.click((Minecraft)obj, i, 0, pickup);
        }

        ContainerInput pickup2 = ContainerInput.PICKUP;
        InventoryTransactions.click((Minecraft)obj, i, 0, pickup2);
        ContainerInput pickup3 = ContainerInput.PICKUP;
        InventoryTransactions.click((Minecraft)obj, 6, 0, pickup3);
        if (!inventoryMenu.getCarried().isEmpty()) {
            ContainerInput pickup4 = ContainerInput.PICKUP;
            InventoryTransactions.click((Minecraft)obj, i, 0, pickup4);
        }
        }

    private void lmb_tick_0(Minecraft var1_arg, RandomizableContainerBlockEntity var2_arg, String var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        ClientLevel level = ((Minecraft)obj2).level;
        BlockPos blockPos = ((RandomizableContainerBlockEntity)obj3).getBlockPos();
        if (level.getBlockEntity(blockPos) == obj3) {
            Map obj5 = ((WardenSupplyController)obj).table84;
            String str = ((String)obj4).strip();
            obj5.put(str, obj3);
        }
        }

    private static Predicate<ItemStack> resolvePredicate210() {
        return ((Predicate)((_p0) -> WardenSupplyController.readValue673((ItemStack)_p0)));
    }

    private static BiConsumer<RandomizableContainerBlockEntity, String> resolveBiConsumer3(WardenSupplyController wardenSupplyController, Minecraft mc) {
        return makeReturn339(wardenSupplyController, mc);
    }

    private static Predicate<ItemStack> resolvePredicate53() {
        return ((Predicate)((_p0) -> WardenSupplyController.readValue673((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate136() {
        return ((Predicate)((_p0) -> WardenSupplyController.readValue673((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate39() {
        return ((Predicate)((_p0) -> WardenSupplyController.readValue673((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate132() {
        return ((Predicate)((_p0) -> WardenSupplyController.readValue673((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate35() {
        return ((Predicate)((_p0) -> WardenSupplyController.readValue674((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate140() {
        return ((Predicate)((_p0) -> WardenSupplyController.readValue673((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate137() {
        return ((Predicate)((_p0) -> WardenSupplyController.readValue674((ItemStack)_p0)));
    }

    private static Runnable resolveRunnable260(Minecraft mc, int i) {
        return makeReturn340(mc, i);
    }

    private static Predicate<ItemStack> resolvePredicate176() {
        return ((Predicate)((_p0) -> WardenSupplyController.readValue673((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate94() {
        return ((Predicate)((_p0) -> WardenSupplyController.readValue674((ItemStack)_p0)));
    }

    public static boolean activeImpl(Object instance) {
        return ((WardenSupplyController)instance).enabled327;
    }

    public static void cancelImpl(Object instance, Object obj) {
        ContainerTransferSession.resetImpl(((WardenSupplyController)instance).containerTransferSession, obj);
        if (((WardenSupplyController)instance).enabled327) {
            WardenSupplyController.Stage obj2 = ((WardenSupplyController)instance).stage5;
            WardenSupplyController.Stage equip = WardenSupplyController.Stage.equip;
            if (obj2 == equip && ((WardenSupplyController)instance).enabled330 && ((Minecraft)obj).player != null) {
                AbstractContainerMenu containerMenu = ((Minecraft)obj).player.containerMenu;
                InventoryMenu inventoryMenu = ((Minecraft)obj).player.inventoryMenu;
                if (containerMenu == inventoryMenu) {
                    ((Minecraft)obj).player.closeContainer();
                }
            }
        }

        WardenModifierTimers.markPendingImpl(((WardenSupplyController)instance).wardenModifierTimers1, null);
        ((WardenSupplyController)instance).enabled327 = false;
        ((WardenSupplyController)instance).enabled329 = false;
        ((WardenSupplyController)instance).state454 = null;
        ((WardenSupplyController)instance).state455 = null;
        ((WardenSupplyController)instance).state456 = null;
    }

    public static boolean completeImpl(Object instance) {
        if (!((WardenSupplyController)instance).enabled327) {
            return false;
        }

        WardenSupplyController.Stage obj = ((WardenSupplyController)instance).stage5;
        WardenSupplyController.Stage complete = WardenSupplyController.Stage.complete;
        return obj == complete;
    }

    public static Object statusImpl(Object instance) {
        return ((WardenSupplyController)instance).label389;
    }

    public static Object targetImpl(Object instance) {
        return ((WardenSupplyController)instance).state455;
    }

    public static boolean runStep85(Object obj) {
        return ((WardenSupplyController)obj).enabled327 && ContainerTransferSession.activeImpl(((WardenSupplyController)obj).containerTransferSession);
    }

    public static void execStep491(Object obj, Object obj2) {
        ((WardenSupplyController)obj).mode3 = (WardenSupplyController.Mode)obj2;
        WardenSupplyController.Mode deposit = WardenSupplyController.Mode.deposit;
        WardenSupplyController.Stage stage;
        if (obj2 == deposit) {
            stage = WardenSupplyController.Stage.deposit;
        } else {
            stage = WardenSupplyController.Stage.supplies;
        }

        ((WardenSupplyController)obj).stage5 = stage;
        ((WardenSupplyController)obj).table84.clear();
        ((WardenSupplyController)obj).enabled328 = false;
        ((WardenSupplyController)obj).enabled329 = false;
        ((WardenSupplyController)obj).count937 = 0;
        ((WardenSupplyController)obj).enabled326 = false;
        ((WardenSupplyController)obj).count938 = -1;
        ((WardenSupplyController)obj).enabled330 = false;
        ((WardenSupplyController)obj).count939 = 0;
        MillisTimer.resetImpl(((WardenSupplyController)obj).millisTimer54);
        MillisTimer.setElapsedMillisImpl(((WardenSupplyController)obj).millisTimer55, 200L);
        ((WardenSupplyController)obj).enabled327 = true;
    }

    public static Object resolveObject141(Object obj) {
        return ((WardenSupplyController)obj).state454;
    }

    public static boolean runStep200(Object obj) {
        Item feather = Items.FEATHER;
        if (!((ItemStack)obj).is(feather)) {
            return false;
        }

        if (WardenModifierTimers.is_modifier((ItemStack)obj)) {
            return true;
        }

        DataComponentType lore = DataComponents.LORE;
        return ((ItemStack)obj).has(lore);
    }

    public static boolean runStep345(Object obj, Object obj2) {
        if (((Minecraft)obj2).player == null) {
            return false;
        }

        Predicate obj3 = resolvePredicate210();
        return runStep237(obj2, obj3) >= 0;
    }

    public static boolean runStep267(Object obj, Object obj2) {
        return ((Minecraft)obj2).player != null && evalCheck385(obj2);
    }

    public static boolean runStep265(Object obj, Object obj2) {
        return ((Minecraft)obj2).player != null && !evalCheck21(obj2);
    }

    public static boolean runStep89(Object obj) {
        if (!((WardenSupplyController)obj).enabled327) {
            return false;
        }

        WardenSupplyController.Stage obj2 = ((WardenSupplyController)obj).stage5;
        WardenSupplyController.Stage activate = WardenSupplyController.Stage.activate;
        if (obj2 == activate) {
            return true;
        }

        WardenSupplyController.Stage obj3 = ((WardenSupplyController)obj).stage5;
        WardenSupplyController.Stage flight = WardenSupplyController.Stage.flight;
        return obj3 == flight;
    }

    public static boolean runStep248(Object obj) {
        return ((WardenSupplyController)obj).enabled328;
    }

    public static void execStep405(Object obj, Object obj2, Object obj3) {
        ContainerTransferSession.onPacketImpl(((WardenSupplyController)obj).containerTransferSession, obj2, obj3);
    }

    public static Object resolveObject185(Object obj) {
        return ((WardenSupplyController)obj).state456;
    }

    public static void execStep281(Object obj, Object obj2, Object obj3, Object obj4, boolean flag) {
        boolean obj5 = flag;
        if (!((WardenSupplyController)obj).enabled327 || ((WardenSupplyController)obj).mode3 != obj4) {
            execStep491(obj, obj4);
        }

        int supply_anarchyResult = WardenRouteConfig.supply_anarchyImpl(obj3);
        int storage_anarchyResult = WardenRouteConfig.storage_anarchyImpl(obj3);
        boolean flag2;
        boolean flag3;
        if (supply_anarchyResult == storage_anarchyResult) {
            flag2 = true;
            flag3 = true;
        } else {
            flag2 = false;
            flag3 = false;
        }

        ((WardenSupplyController)obj).state454 = null;
        ((WardenSupplyController)obj).state455 = null;
        ((WardenSupplyController)obj).state456 = null;
        ContainerTransferSession.tickImpl(((WardenSupplyController)obj).containerTransferSession, obj2);
        Object obj6 = ContainerTransferSession.failureImpl(((WardenSupplyController)obj).containerTransferSession);
        if (!((String)obj6).isEmpty()) {
            ((WardenSupplyController)obj).consumer4.accept(obj6);
        } else {
            WardenSupplyController.Stage obj7 = ((WardenSupplyController)obj).stage5;
            WardenSupplyController.Stage deposit = WardenSupplyController.Stage.deposit;
            if (obj7 != deposit) {
                WardenSupplyController.Stage obj8 = ((WardenSupplyController)obj).stage5;
                WardenSupplyController.Stage supplies = WardenSupplyController.Stage.supplies;
                if (obj8 != supplies) {
                    WardenSupplyController.Stage obj31 = ((WardenSupplyController)obj).stage5;
                    WardenSupplyController.Stage equip = WardenSupplyController.Stage.equip;
                    if (obj31 == equip) {
                        WardenSupplyController.Mode deposit2 = WardenSupplyController.Mode.deposit;
                        if (obj4 == deposit2 && !flag3 && evalCheck21(obj2)) {
                            ((WardenSupplyController)obj).enabled328 = true;
                            WardenSupplyController.Stage complete = WardenSupplyController.Stage.complete;
                            execStep391(obj, complete);
                            return;
                        }

                        execStep275(obj, obj2);
                        return;
                    }

                    WardenSupplyController.Mode supply = WardenSupplyController.Mode.supply;
                    if (obj4 == supply && !flag3) {
                        WardenSupplyController.Stage obj32 = ((WardenSupplyController)obj).stage5;
                        WardenSupplyController.Stage activate = WardenSupplyController.Stage.activate;
                        if (obj32 == activate) {
                            WardenModifierTimers obj33 = ((WardenSupplyController)obj).wardenModifierTimers1;
                            Item feather = Items.FEATHER;
                            if (WardenModifierTimers.activeImpl(obj33, feather)) {
                                WardenSupplyController.Stage complete2 = WardenSupplyController.Stage.complete;
                                execStep391(obj, complete2);
                                return;
                            }

                            Predicate obj34 = resolvePredicate53();
                            int i2 = runStep237(obj2, obj34);
                            if (i2 < 0) {
                                ((WardenSupplyController)obj).consumer4.accept("В инвентаре нет модификатора полёта");
                                return;
                            }

                            if (!evalCheck386(obj, obj2, i2)) {
                                return;
                            }

                            ((WardenSupplyController)obj).enabled329 = true;
                            WardenSupplyController.Stage flight = WardenSupplyController.Stage.flight;
                            execStep391(obj, flight);
                            return;
                        }

                        ((WardenSupplyController)obj).label389 = "Подтверждаю активацию модификатора";
                        if (evalCheck251(obj, obj2)) {
                            return;
                        }

                        WardenModifierTimers obj35 = ((WardenSupplyController)obj).wardenModifierTimers1;
                        Item feather2 = Items.FEATHER;
                        boolean activeResult = WardenModifierTimers.activeImpl(obj35, feather2);
                        label188:
                        if (!activeResult) {
                            if (((WardenSupplyController)obj).enabled329) {
                                Predicate obj36 = resolvePredicate136();
                                if (runStep237(obj2, obj36) < 0 && MillisTimer.hasElapsedImpl(((WardenSupplyController)obj).millisTimer54, 350L)) {
                                    break label188;
                                }
                            }

                            if (MillisTimer.hasElapsedImpl(((WardenSupplyController)obj).millisTimer54, 8000L)) {
                                ((WardenSupplyController)obj).consumer4.accept("Сервер не подтвердил активацию модификатора полёта");
                            }

                            return;
                        }

                        WardenSupplyController.Stage complete3 = WardenSupplyController.Stage.complete;
                        execStep391(obj, complete3);
                        return;
                    }

                    if (obj5) {
                        WardenSupplyController.Stage complete4 = WardenSupplyController.Stage.complete;
                        execStep391(obj, complete4);
                        return;
                    }

                    WardenSupplyController.Stage obj37 = ((WardenSupplyController)obj).stage5;
                    WardenSupplyController.Stage activate2 = WardenSupplyController.Stage.activate;
                    if (obj37 == activate2) {
                        WardenModifierTimers obj38 = ((WardenSupplyController)obj).wardenModifierTimers1;
                        Item feather3 = Items.FEATHER;
                        if (WardenModifierTimers.activeImpl(obj38, feather3)) {
                            WardenSupplyController.Stage flight2 = WardenSupplyController.Stage.flight;
                            execStep391(obj, flight2);
                            return;
                        }

                        Predicate obj39 = resolvePredicate39();
                        int i3 = runStep237(obj2, obj39);
                        if (i3 < 0) {
                            WardenSupplyController.Mode deposit3 = WardenSupplyController.Mode.deposit;
                            if (obj4 == deposit3 && !flag3) {
                                WardenSupplyController.Stage flight3 = WardenSupplyController.Stage.flight;
                                execStep391(obj, flight3);
                                return;
                            }

                            ((WardenSupplyController)obj).consumer4.accept("В инвентаре нет модификатора полёта");
                            return;
                        }

                        if (!evalCheck386(obj, obj2, i3)) {
                            return;
                        }

                        ((WardenSupplyController)obj).enabled329 = true;
                        WardenSupplyController.Stage flight4 = WardenSupplyController.Stage.flight;
                        execStep391(obj, flight4);
                        return;
                    }

                    ((WardenSupplyController)obj).label389 = "Включаю полёт";
                    if (evalCheck251(obj, obj2)) {
                        return;
                    }

                    if (MillisTimer.pollImpl(((WardenSupplyController)obj).millisTimer56, 1200L)) {
                        WardenCommandSender.send((Minecraft)obj2, "fly");
                    }

                    MillisTimer obj40 = ((WardenSupplyController)obj).millisTimer54;
                    WardenSupplyController.Mode deposit4 = WardenSupplyController.Mode.deposit;
                    long l;
                    if (obj4 == deposit4 && !flag3) {
                        l = 3200L;
                    } else {
                        l = 5000L;
                    }

                    if (MillisTimer.hasElapsedImpl(obj40, l)) {
                        WardenSupplyController.Mode deposit5 = WardenSupplyController.Mode.deposit;
                        if (obj4 == deposit5 && !flag3) {
                            ((WardenSupplyController)obj).enabled328 = true;
                            WardenSupplyController.Stage complete5 = WardenSupplyController.Stage.complete;
                            execStep391(obj, complete5);
                            return;
                        }

                        ((WardenSupplyController)obj).consumer4.accept("Сервер не подтвердил полёт после снабжения");
                    }

                    return;
                }
            }

            WardenSupplyController.Stage obj9 = ((WardenSupplyController)obj).stage5;
            WardenSupplyController.Stage deposit6 = WardenSupplyController.Stage.deposit;
            if (obj9 == deposit6 && !ContainerTransferSession.activeImpl(((WardenSupplyController)obj).containerTransferSession) && !evalCheck385(obj2)) {
                WardenSupplyController.Stage obj10;
                if (flag3) {
                    obj10 = WardenSupplyController.Stage.supplies;
                } else {
                    obj10 = WardenSupplyController.Stage.equip;
                }

                execStep391(obj, obj10);
            } else {
                WardenSupplyController.Stage obj11 = ((WardenSupplyController)obj).stage5;
                WardenSupplyController.Stage supplies2 = WardenSupplyController.Stage.supplies;
                if (obj11 == supplies2
                    && !ContainerTransferSession.activeImpl(((WardenSupplyController)obj).containerTransferSession)
                    && !MillisTimer.hasElapsedImpl(((WardenSupplyController)obj).millisTimer54, 150L)) {
                    ((WardenSupplyController)obj).label389 = "Перехожу к снабжению";
                } else {
                    if (MillisTimer.pollImpl(((WardenSupplyController)obj).millisTimer55, 200L)) {
                        ((WardenSupplyController)obj).table84.clear();
                        ClientLevel level = ((Minecraft)obj2).level;
                        List list = LoadedChunkIndex.blockEntities(((Minecraft)obj2).level);
                        Vec3 vec = ((Minecraft)obj2).player.position();
                        BiConsumer biConsumer = resolveBiConsumer3((WardenSupplyController)obj, (Minecraft)obj2);
                        ContainerSignScanner.scan(level, list, vec, biConsumer);
                    }

                    boolean obj12;
                    boolean flag4;
                    if (flag3 && obj5) {
                        obj12 = true;
                        flag4 = true;
                    } else {
                        obj12 = false;
                        flag4 = false;
                    }

                    boolean obj14;
                    label241: {
                        if (!flag4) {
                            WardenModifierTimers obj13 = ((WardenSupplyController)obj).wardenModifierTimers1;
                            Item feather4 = Items.FEATHER;
                            if (!WardenModifierTimers.activeImpl(obj13, feather4)) {
                                obj14 = true;
                                break label241;
                            }
                        }

                        obj14 = false;
                    }

                    ((WardenSupplyController)obj).enabled325 = obj14;
                    WardenSupplyController.Stage stage = ((WardenSupplyController)obj).stage5;
                    WardenSupplyController.Stage supplies3 = WardenSupplyController.Stage.supplies;
                    if (stage == supplies3 && !evalCheck21(obj2) && !evalCheck77(obj, obj2, obj12)) {
                        InventoryMenu inventoryMenu = ((Minecraft)obj2).player.inventoryMenu;
                        boolean flag5 = ((WardenSupplyController)obj).enabled325;
                        if (calcNum54(obj2, inventoryMenu, 9, 45, flag5) < 0
                            && (!((WardenSupplyController)obj).enabled325 || calcNum134(((Minecraft)obj2).player.inventoryMenu, 9, 45) <= 1)) {
                            ContainerTransferSession.closeImpl(((WardenSupplyController)obj).containerTransferSession, obj2);
                            stage = WardenSupplyController.Stage.equip;
                            execStep391(obj, stage);
                            return;
                        }
                    }

                    WardenSupplyController.Stage obj15 = ((WardenSupplyController)obj).stage5;
                    WardenSupplyController.Stage deposit7 = WardenSupplyController.Stage.deposit;
                    Object obj16;
                    if (obj15 == deposit7) {
                        obj16 = WardenRouteConfig.loot_containerImpl(obj3);
                    } else {
                        obj16 = WardenRouteConfig.supply_containerImpl(obj3);
                    }

                    Object obj17 = ((WardenSupplyController)obj).table84.get(obj16);
                    RandomizableContainerBlockEntity randomizableContainerBlockEntity = (RandomizableContainerBlockEntity)obj17;
                    if (randomizableContainerBlockEntity != null) {
                        ClientLevel level2 = ((Minecraft)obj2).level;
                        BlockPos blockPos = randomizableContainerBlockEntity.getBlockPos();
                        if (level2.getBlockEntity(blockPos) == randomizableContainerBlockEntity) {
                            ClientLevel level3 = ((Minecraft)obj2).level;
                            Vec3 eyePosition = ((Minecraft)obj2).player.getEyePosition();
                            BlockPos pos = ContainerSignScanner.nearestContainerHalf(level3, randomizableContainerBlockEntity, eyePosition);
                            ((WardenSupplyController)obj).state455 = pos;
                            double d = BlockInteractionPosition.cappedReach((Minecraft)obj2);
                            ClientLevel level4 = ((Minecraft)obj2).level;
                            Object obj20 = ((WardenSupplyController)obj).state455;
                            BlockState blockState = level4.getBlockState((BlockPos)obj20);
                            ClientLevel level5 = ((Minecraft)obj2).level;
                            Object obj21 = ((WardenSupplyController)obj).state455;
                            VoxelShape shape = blockState.getShape(level5, (BlockPos)obj21);
                            boolean empty = shape.isEmpty();
                            AABB box;
                            if (empty) {
                                Object obj22 = ((WardenSupplyController)obj).state455;
                                box = new AABB((BlockPos)obj22);
                            } else {
                                AABB obj23 = shape.bounds();
                                Object obj24 = ((WardenSupplyController)obj).state455;
                                box = obj23.move((BlockPos)obj24);
                            }

                            AABB obj25 = box.deflate(0.05);
                            Vec3 eyePosition2 = ((Minecraft)obj2).player.getEyePosition();
                            Vec3 vec2 = InteractionPositionCandidates.closestPoint(obj25, eyePosition2);
                            if (!ContainerTransferSession.activeImpl(((WardenSupplyController)obj).containerTransferSession)) {
                                Object obj26 = ((WardenSupplyController)obj).state455;
                                Vec3 vec3 = ((Minecraft)obj2).player.position();
                                Vec3 vec4 = BlockInteractionPosition.position((Minecraft)obj2, (BlockPos)obj26, vec3, d);
                                ((WardenSupplyController)obj).state454 = vec4;
                                String str2 = ("Подлетаю к сундуку «" + obj16 + "»");
                                ((WardenSupplyController)obj).label389 = str2;
                                double d2 = ((Minecraft)obj2).player.getEyePosition().distanceToSqr(vec2);
                                double d3 = d * d;
                                int i = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : -1) : 0;
                                if (i > 0) {
                                    return;
                                }

                                ContainerTransferSession.beginImpl(((WardenSupplyController)obj).containerTransferSession);
                            }

                            Vec3 obj27 = ((Minecraft)obj2).player.position();
                            ((WardenSupplyController)obj).state454 = obj27;
                            if (ContainerTransferSession.pollOpenRetryImpl(((WardenSupplyController)obj).containerTransferSession)) {
                                Object obj28 = ((WardenSupplyController)obj).state455;
                                ((WardenSupplyController)obj).state456 = obj28;
                            }

                            if (!ContainerTransferSession.readyImpl(((WardenSupplyController)obj).containerTransferSession)) {
                                String obj29 = ("Жду ответ сундука «" + obj16 + "»");
                                ((WardenSupplyController)obj).label389 = obj29;
                                return;
                            }

                            WardenSupplyController.Stage obj30 = ((WardenSupplyController)obj).stage5;
                            WardenSupplyController.Stage deposit8 = WardenSupplyController.Stage.deposit;
                            if (obj30 == deposit8) {
                                execStep30(obj, obj2, flag2);
                            } else if (!evalCheck350(obj, obj2)) {
                                execStep300(obj, obj2);
                            }

                            return;
                        }
                    }

                    String obj18 = ("Ищу сундук с табличкой «" + obj16 + "»");
                    ((WardenSupplyController)obj).label389 = obj18;
                    if (MillisTimer.hasElapsedImpl(((WardenSupplyController)obj).millisTimer54, 5000L)) {
                        Consumer obj19 = ((WardenSupplyController)obj).consumer4;
                        String str = ("Не найден сундук с табличкой «" + obj16 + "»");
                        obj19.accept(str);
                    }
                }
            }
        }
    }

    public static boolean runStep266(Object obj) {
        Item elytra = Items.ELYTRA;
        return ((ItemStack)obj).is(elytra) && !((ItemStack)obj).nextDamageWillBreak();
    }

    public static void execStep30(Object obj, Object obj2, boolean flag) {
        boolean obj3 = flag;
        AbstractContainerMenu containerMenu = ((Minecraft)obj2).player.containerMenu;
        int i = ContainerTransferSession.containerSlotsImpl(((WardenSupplyController)obj).containerTransferSession);
        ((WardenSupplyController)obj).label389 = "Складываю добычу в сундук";
        int i2 = i;

        while (true) {
            int obj4 = containerMenu.slots.size();
            if (i2 >= obj4) {
                ContainerTransferSession.closeImpl(((WardenSupplyController)obj).containerTransferSession, obj2);
                WardenSupplyController.Stage stage;
                if (obj3) {
                    stage = WardenSupplyController.Stage.supplies;
                } else {
                    stage = WardenSupplyController.Stage.equip;
                }

                execStep391(obj, stage);
                return;
            }

            ItemStack item = containerMenu.getSlot(i2).getItem();
            if (!item.isEmpty() && !runStep266(item) && !runStep200(item) && !evalCheck49(item) && !KTLeaveModule.check259(item)) {
                if (!evalCheck365(containerMenu, i, item)) {
                    ((WardenSupplyController)obj).consumer4.accept("Сундук для добычи заполнен; предметы оставлены в инвентаре");
                    return;
                }

                ContainerTransferSession.quickMoveImpl(((WardenSupplyController)obj).containerTransferSession, obj2, i2);
                return;
            }

            i2++;
        }
    }

    public static boolean evalCheck21(Object obj) {
        if (!evalCheck375(obj)) {
            return false;
        }

        Predicate obj2 = resolvePredicate94();
        return runStep237(obj, obj2) < 0;
    }

    public static boolean evalCheck49(Object obj) {
        Item enderPearl = Items.ENDER_PEARL;
        if (!((ItemStack)obj).is(enderPearl)) {
            return false;
        }

        if (WardenModifierTimers.is_modifier((ItemStack)obj)) {
            return true;
        }

        DataComponentType lore = DataComponents.LORE;
        return ((ItemStack)obj).has(lore);
    }

    public static boolean evalCheck77(Object obj, Object obj2, boolean flag) {
        if (flag) {
            return false;
        }

        WardenModifierTimers obj3 = ((WardenSupplyController)obj).wardenModifierTimers1;
        Item feather = Items.FEATHER;
        if (WardenModifierTimers.activeImpl(obj3, feather)) {
            return false;
        }

        Predicate obj4 = resolvePredicate176();
        return runStep237(obj2, obj4) < 0;
    }

    public static void execStep275(Object obj, Object obj2) {
        ((WardenSupplyController)obj).label389 = "Надеваю элитры";
        if (!evalCheck375(obj2)) {
            WardenSupplyController.Stage activate = WardenSupplyController.Stage.activate;
            execStep391(obj, activate);
        } else if (((WardenSupplyController)obj).enabled330) {
            if (MillisTimer.hasElapsedImpl(((WardenSupplyController)obj).millisTimer54, 1500L)) {
                execStep532(obj, obj2, "элитры не появились в слоте нагрудника");
            }
        } else {
            MillisTimer obj3 = ((WardenSupplyController)obj).millisTimer54;
            int i = ((WardenSupplyController)obj).count939;
            long l;
            if (i == 0) {
                l = 0L;
            } else {
                l = 400L;
            }

            if (MillisTimer.hasElapsedImpl(obj3, l)) {
                Predicate obj4 = resolvePredicate137();
                int i2 = runStep237(obj2, obj4);
                if (i2 < 0) {
                    ((WardenSupplyController)obj).consumer4.accept("В инвентаре нет исправных элитр для экипировки");
                } else {
                    AbstractContainerMenu containerMenu = ((Minecraft)obj2).player.containerMenu;
                    InventoryMenu inventoryMenu = ((Minecraft)obj2).player.inventoryMenu;
                    if (containerMenu != inventoryMenu) {
                        ((Minecraft)obj2).player.closeContainer();
                    }

                    Runnable obj5 = resolveRunnable260((Minecraft)obj2, i2);
                    if (InventoryTransactions.run((Minecraft)obj2, obj5)) {
                        ((WardenSupplyController)obj).enabled330 = true;
                        MillisTimer.resetImpl(((WardenSupplyController)obj).millisTimer54);
                    }
                }
            }
        }
    }

    public static void execStep300(Object obj, Object obj2) {
        boolean obj3 = evalCheck21(obj2);
        Predicate pred;
        if (obj3) {
            pred = resolvePredicate35();
        } else {
            pred = resolvePredicate140();
        }

        AbstractContainerMenu containerMenu = ((Minecraft)obj2).player.containerMenu;
        int i = ContainerTransferSession.containerSlotsImpl(((WardenSupplyController)obj).containerTransferSession);
        int i2 = calcNum168(containerMenu, 0, i, pred);
        String str;
        if (obj3) {
            str = "Беру элитры из снабжения";
        } else {
            str = "Беру модификатор полёта";
        }

        ((WardenSupplyController)obj).label389 = str;
        if (i2 < 0) {
            Consumer obj4 = ((WardenSupplyController)obj).consumer4;
            String str2;
            if (obj3) {
                str2 = "В сундуке снабжения нет исправных элитр";
            } else {
                str2 = "В сундуке снабжения нет модификатора полёта";
            }

            obj4.accept(str2);
        } else {
            ContainerTransferSession.quickMoveImpl(((WardenSupplyController)obj).containerTransferSession, obj2, i2);
        }
    }

    public static int calcNum54(Object obj, Object obj2, int i, int i2, boolean flag) {
        Object obj3 = obj2;
        int i3 = i;
        int i4 = i2;
        boolean flag2 = flag;
        boolean flag3 = evalCheck375(obj);

        while (i3 < i4) {
            ItemStack item = ((AbstractContainerMenu)obj3).getSlot(i3).getItem();
            if (runStep266(item)) {
                if (!flag3) {
                    return i3;
                }

                flag3 = false;
            } else if (runStep200(item)) {
                if (!flag2) {
                    return i3;
                }

                flag2 = false;
            } else if (evalCheck49(item)) {
                return i3;
            }

            i3++;
        }

        return -1;
    }

    public static void execStep391(Object obj, Object obj2) {
        ((WardenSupplyController)obj).stage5 = (WardenSupplyController.Stage)obj2;
        MillisTimer.resetImpl(((WardenSupplyController)obj).millisTimer54);
        MillisTimer.setElapsedMillisImpl(((WardenSupplyController)obj).millisTimer56, 1200L);
    }

    public static boolean evalCheck251(Object obj, Object obj2) {
        if (!((WardenSupplyController)obj).enabled329) {
            return false;
        }

        WardenModifierTimers obj3 = ((WardenSupplyController)obj).wardenModifierTimers1;
        Item feather = Items.FEATHER;
        if (WardenModifierTimers.activeImpl(obj3, feather)) {
            return false;
        }

        int obj4;
        boolean flag;
        label45: {
            obj4 = calcNum122(obj2);
            if (((WardenSupplyController)obj).count938 >= 0) {
                int obj5 = ((WardenSupplyController)obj).count938;
                if (obj4 < obj5) {
                    flag = true;
                    break label45;
                }
            }

            flag = false;
        }

        if (!((WardenSupplyController)obj).enabled326) {
            if (flag || obj4 == 0) {
                return false;
            }

            if (((WardenSupplyController)obj).count937 >= 4) {
                return false;
            }

            if (!MillisTimer.hasElapsedImpl(((WardenSupplyController)obj).millisTimer57, 900L)) {
                return false;
            }
        }

        Predicate obj6 = resolvePredicate132();
        int i = runStep237(obj2, obj6);
        if (i < 0) {
            return false;
        }

        ((WardenSupplyController)obj).enabled326 = true;
        ((WardenSupplyController)obj).label389 = "Повторно активирую модификатор полёта";
        if (!evalCheck386(obj, obj2, i)) {
            return true;
        }

        ((WardenSupplyController)obj).enabled326 = false;
        return true;
    }

    public static int runStep237(Object obj, Object obj2) {
        return calcNum168(((Minecraft)obj).player.inventoryMenu, 9, 45, obj2);
    }

    public static int calcNum134(Object obj, int i, int i2) {
        Object obj2 = obj;
        int i3 = i;
        int i4 = i2;
        int i5 = 0;

        while (i3 < i4) {
            if (runStep200(((AbstractContainerMenu)obj2).getSlot(i3).getItem())) {
                int count = ((AbstractContainerMenu)obj2).getSlot(i3).getItem().getCount();
                i5 += count;
            }

            i3++;
        }

        return i5;
    }

    public static boolean evalCheck350(Object obj, Object obj2) {
        AbstractContainerMenu containerMenu = ((Minecraft)obj2).player.containerMenu;
        int i = ContainerTransferSession.containerSlotsImpl(((WardenSupplyController)obj).containerTransferSession);
        if (evalCheck9(obj, obj2, containerMenu, i)) {
            return true;
        } else {
            int obj3 = containerMenu.slots.size();
            boolean flag = ((WardenSupplyController)obj).enabled325;
            int i2 = calcNum54(obj2, containerMenu, i, obj3, flag);
            if (i2 < 0) {
                return false;
            } else {
                ((WardenSupplyController)obj).label389 = "Складываю элитры и модификаторы в снабжение";
                ItemStack item = containerMenu.getSlot(i2).getItem();
                if (!evalCheck365(containerMenu, i, item)) {
                    ((WardenSupplyController)obj).consumer4.accept("Сундук снабжения заполнен; лишние элитры и модификаторы оставлены в инвентаре");
                    return true;
                } else {
                    ContainerTransferSession.quickMoveImpl(((WardenSupplyController)obj).containerTransferSession, obj2, i2);
                    return true;
                }
            }
        }
    }

    public static boolean evalCheck385(Object obj) {
        InventoryMenu inventoryMenu = ((Minecraft)obj).player.inventoryMenu;

        for (int i = 9; i < 45; i++) {
            ItemStack item = inventoryMenu.getSlot(i).getItem();
            if (!item.isEmpty() && !runStep266(item) && !runStep200(item) && !evalCheck49(item) && !KTLeaveModule.check259(item)) {
                return true;
            }
        }

        return false;
    }

    public static boolean evalCheck386(Object obj, Object obj2, int i) {
        AbstractContainerMenu containerMenu = ((Minecraft)obj2).player.containerMenu;
        InventoryMenu inventoryMenu = ((Minecraft)obj2).player.inventoryMenu;
        if (containerMenu != inventoryMenu) {
            ((Minecraft)obj2).player.closeContainer();
            MillisTimer.resetImpl(((WardenSupplyController)obj).millisTimer57);
            return false;
        }

        if (!((Minecraft)obj2).player.inventoryMenu.getCarried().isEmpty()) {
            return false;
        }

        if (!runStep200(((Minecraft)obj2).player.inventoryMenu.getSlot(44).getItem())) {
            MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
            ContainerInput swap = ContainerInput.SWAP;
            LocalPlayer player = ((Minecraft)obj2).player;
            gameMode.handleContainerInput(0, i, 8, swap, player);
            ClientPacketListener connection = ((Minecraft)obj2).player.connection;
            ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(0);
            connection.send(serverboundContainerClosePacket);
            MillisTimer.resetImpl(((WardenSupplyController)obj).millisTimer57);
            return false;
        }

        if (((Minecraft)obj2).player.getInventory().getSelectedSlot() != 8) {
            ((Minecraft)obj2).player.getInventory().setSelectedSlot(8);
            HotbarSlotSync.sync((Minecraft)obj2, 8);
            MillisTimer.resetImpl(((WardenSupplyController)obj).millisTimer57);
            return false;
        }

        if (!MillisTimer.hasElapsedImpl(((WardenSupplyController)obj).millisTimer57, 100L)) {
            return false;
        }

        int obj3 = calcNum122(obj2);
        ((WardenSupplyController)obj).count938 = obj3;
        int i2 = ((WardenSupplyController)obj).count937 + 1;
        ((WardenSupplyController)obj).count937 = i2;
        MillisTimer.resetImpl(((WardenSupplyController)obj).millisTimer57);
        boolean flag = RotationController.check280(((Minecraft)obj2).player);
        float f;
        if (flag) {
            f = RotationController.yaw();
        } else {
            f = ((Minecraft)obj2).player.getYRot();
        }

        LookRotation lookRotation = new LookRotation(90.0F, f);
        Object obj4 = ((WardenSupplyController)obj).state453;
        LocalPlayer player2 = ((Minecraft)obj2).player;
        RotationController.setOwnedRotation(obj4, player2, f, 90.0F, 2);
        ClientPacketListener connection2 = ((Minecraft)obj2).player.connection;
        Input input = new Input(false, false, false, false, false, true, false);
        ServerboundPlayerInputPacket serverboundPlayerInputPacket = new ServerboundPlayerInputPacket(input);
        connection2.send(serverboundPlayerInputPacket);
        WardenModifierTimers wardenModifierTimers = ((WardenSupplyController)obj).wardenModifierTimers1;
        Item feather = Items.FEATHER;
        WardenModifierTimers.markPendingImpl(wardenModifierTimers, feather);
        BlockInteractionPackets.use_item((Minecraft)obj2, lookRotation);
        ClientPacketListener connection3 = ((Minecraft)obj2).player.connection;
        Input keyPresses = ((Minecraft)obj2).player.input.keyPresses;
        ServerboundPlayerInputPacket serverboundPlayerInputPacket2 = new ServerboundPlayerInputPacket(keyPresses);
        connection3.send(serverboundPlayerInputPacket2);
        return true;
    }

    public static boolean evalCheck9(Object obj, Object obj2, Object obj3, int i) {
        Object obj4 = obj3;
        int i2 = i;
        if (((WardenSupplyController)obj).enabled325
            && ContainerTransferSession.readyImpl(((WardenSupplyController)obj).containerTransferSession)
            && ((AbstractContainerMenu)obj3).getCarried().isEmpty()) {
            int obj5 = 0;
            int i3 = i;

            while (true) {
                int obj6 = ((AbstractContainerMenu)obj4).slots.size();
                if (i3 >= obj6) {
                    if (obj5 <= 1) {
                        return false;
                    }

                    int obj7 = i;

                    while (true) {
                        int obj8 = ((AbstractContainerMenu)obj4).slots.size();
                        if (obj7 >= obj8) {
                            return false;
                        }

                        ItemStack item = ((AbstractContainerMenu)obj4).getSlot(obj7).getItem();
                        if (runStep200(item)) {
                            if (!evalCheck365(obj4, i, item)) {
                                ((WardenSupplyController)obj).consumer4.accept("Сундук снабжения заполнен; лишние модификаторы оставлены в инвентаре");
                                return true;
                            }

                            ((WardenSupplyController)obj).label389 = "Складываю лишние модификаторы полёта в снабжение";
                            if (item.getCount() > 1) {
                                int count = item.getCount();
                                if (obj5 == count) {
                                    int obj9 = -1;

                                    for (int i4 = 0; i4 < i2 && obj9 < 0; i4++) {
                                        ItemStack item2 = ((AbstractContainerMenu)obj4).getSlot(i4).getItem();
                                        if (!item2.isEmpty()) {
                                            if (!ItemStack.isSameItemSameComponents(item2, item)) {
                                                continue;
                                            }

                                            int count2 = item2.getCount();
                                            int count3 = item.getCount();
                                            int i5 = count2 + count3 - 1;
                                            int maxStackSize = ((AbstractContainerMenu)obj4).getSlot(i4).getMaxStackSize(item);
                                            if (i5 > maxStackSize) {
                                                continue;
                                            }
                                        }

                                        obj9 = i4;
                                    }

                                    if (obj9 < 0) {
                                        ((WardenSupplyController)obj).consumer4.accept("Сундук снабжения заполнен; лишние модификаторы оставлены в инвентаре");
                                        return true;
                                    }

                                    LocalPlayer player = ((Minecraft)obj2).player;
                                    MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                                    int containerId = ((AbstractContainerMenu)obj4).containerId;
                                    ContainerInput pickup = ContainerInput.PICKUP;
                                    gameMode.handleContainerInput(containerId, obj7, 0, pickup, player);
                                    MultiPlayerGameMode gameMode2 = ((Minecraft)obj2).gameMode;
                                    int containerId2 = ((AbstractContainerMenu)obj4).containerId;
                                    ContainerInput pickup2 = ContainerInput.PICKUP;
                                    gameMode2.handleContainerInput(containerId2, obj7, 1, pickup2, player);
                                    MultiPlayerGameMode gameMode3 = ((Minecraft)obj2).gameMode;
                                    int containerId3 = ((AbstractContainerMenu)obj4).containerId;
                                    ContainerInput pickup3 = ContainerInput.PICKUP;
                                    gameMode3.handleContainerInput(containerId3, obj9, 0, pickup3, player);
                                    return true;
                                }
                            }

                            ContainerTransferSession.quickMoveImpl(((WardenSupplyController)obj).containerTransferSession, obj2, obj7);
                            return true;
                        }

                        obj7++;
                    }
                }

                if (runStep200(((AbstractContainerMenu)obj4).getSlot(i3).getItem())) {
                    int count4 = ((AbstractContainerMenu)obj4).getSlot(i3).getItem().getCount();
                    obj5 += count4;
                }

                i3++;
            }
        } else {
            return false;
        }
    }

    public static void execStep532(Object obj, Object obj2, Object obj3) {
        int obj4 = ((WardenSupplyController)obj).count939 + 1;
        ((WardenSupplyController)obj).count939 = obj4;
        if (obj4 >= 5) {
            Consumer obj5 = ((WardenSupplyController)obj).consumer4;
            String str = ("Сервер не подтвердил надевание элитр (" + obj3 + ")");
            obj5.accept(str);
        } else {
            Object obj6 = state452;
            Integer i = ((WardenSupplyController)obj).count939;
            ((Logger)obj6).info("Надевание элитр: повтор {} ({})", i, obj3);
            ContainerClickPackets.closeContainer(((Minecraft)obj2).player, 0);
            InventoryMenu inventoryMenu = ((Minecraft)obj2).player.inventoryMenu;
            ItemStack empty = ItemStack.EMPTY;
            inventoryMenu.setCarried(empty);
            ((WardenSupplyController)obj).enabled330 = false;
            MillisTimer.resetImpl(((WardenSupplyController)obj).millisTimer54);
        }
    }

    public static int calcNum122(Object obj) {
        Object obj2 = obj;
        int i = 0;

        for (int i2 = 9; i2 < 45; i2++) {
            ItemStack item = ((Minecraft)obj2).player.inventoryMenu.getSlot(i2).getItem();
            if (runStep200(item)) {
                int count = item.getCount();
                i += count;
            }
        }

        return i;
    }

    public static boolean evalCheck365(Object obj, int i, Object obj2) {
        Object obj3 = obj;
        int i2 = i;
        Object obj4 = obj2;
        int i3 = 0;

        while (true) {
            if (i3 >= i2) {
                return false;
            }

            ItemStack item = ((AbstractContainerMenu)obj3).getSlot(i3).getItem();
            if (item.isEmpty()) {
                break;
            }

            if (ItemStack.isSameItemSameComponents(item, (ItemStack)obj4)) {
                int count = item.getCount();
                int maxStackSize = ((AbstractContainerMenu)obj3).getSlot(i3).getMaxStackSize((ItemStack)obj4);
                if (count < maxStackSize) {
                    break;
                }
            }

            i3++;
        }

        return true;
    }

    public static boolean evalCheck375(Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        boolean flag = runStep266(player.getItemBySlot(chest));
        return !flag;
    }

    public static int calcNum168(Object obj, int i, int i2, Object obj2) {
        Object obj3 = obj;
        int i3 = i;
        int i4 = i2;
        Object obj4 = obj2;

        while (i3 < i4) {
            ItemStack item = ((AbstractContainerMenu)obj3).getSlot(i3).getItem();
            if (((Predicate)obj4).test(item)) {
                return i3;
            }

            i3++;
        }

        return -1;
    }

    public static BiConsumer<RandomizableContainerBlockEntity, String> makeReturn339(WardenSupplyController wardenSupplyController, Minecraft mc) {
        return (_p0, _p1) -> { WardenSupplyController.writeValue457(wardenSupplyController, mc, (RandomizableContainerBlockEntity)_p0, (String)_p1); };
    }

    public static Runnable makeReturn340(Minecraft mc, int i) {
        return () -> { WardenSupplyController.writeValue458(mc, i); };
    }

    public static boolean readValue673(ItemStack stack) {
        return check202(stack);
    }

    public static void writeValue457(WardenSupplyController wardenSupplyController, Minecraft mc, RandomizableContainerBlockEntity randomizableContainerBlockEntity, String str) {
        wardenSupplyController.lmb_tick_0(mc, randomizableContainerBlockEntity, str);
    }

    public static boolean readValue674(ItemStack stack) {
        return check208(stack);
    }

    public static void writeValue458(Minecraft mc, int i) {
        lmb_equip_0(mc, i);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/auto-warden");
        state452 = logger;
    }

    public enum Mode {
        deposit,
        supply;

        public static Object resolveObject304(Object obj) {
            Enum obj2 = Enum.valueOf(WardenSupplyController.Mode.class, (String)obj);
            return (WardenSupplyController.Mode)obj2;
        }

        public static Object resolveObject462() {
            return (WardenSupplyController.Mode[])values().clone();
        }

        public static Object resolveObject517() {
            WardenSupplyController.Mode[] obj = new WardenSupplyController.Mode[2];
            WardenSupplyController.Mode deposit2 = deposit;
            obj[0] = deposit2;
            WardenSupplyController.Mode supply2 = supply;
            obj[1] = supply2;
            return obj;
        }
    }

    public enum Stage {
        deposit,
        supplies,
        equip,
        activate,
        flight,
        complete;

        public static Object resolveObject113(Object obj) {
            Enum obj2 = Enum.valueOf(WardenSupplyController.Stage.class, (String)obj);
            return (WardenSupplyController.Stage)obj2;
        }

        public static Object resolveObject427() {
            return (WardenSupplyController.Stage[])values().clone();
        }

        public static Object resolveObject291() {
            WardenSupplyController.Stage[] obj = new WardenSupplyController.Stage[6];
            WardenSupplyController.Stage deposit2 = deposit;
            obj[0] = deposit2;
            WardenSupplyController.Stage supplies2 = supplies;
            obj[1] = supplies2;
            WardenSupplyController.Stage equip2 = equip;
            obj[2] = equip2;
            WardenSupplyController.Stage activate2 = activate;
            obj[3] = activate2;
            WardenSupplyController.Stage flight2 = flight;
            obj[4] = flight2;
            WardenSupplyController.Stage complete2 = complete;
            obj[5] = complete2;
            return obj;
        }
    }
}
