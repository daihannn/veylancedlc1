package ru.veylance.client.util;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.player.KTLeaveModule;
import ru.veylance.client.module.combat.killaura.LookRotation;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.killaura.RotationController;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.veylance.mixin.BossHealthOverlayAccessor;

public final class AutoWardenController {
    public final WardenWorldState worldState;
    public final WardenModifierTimers modifierTimers;
    public final WardenAnarchySwitcher anarchySwitcher;
    public final WardenHomeDiscovery homeDiscovery;
    public final WardenChestLooter chestLooter;
    public final WardenExitController exitController;
    public final WardenRouteSelector routeSelector;
    public final WardenSupplyController supplyController;
    public final MillisTimer millisTimer23;
    public boolean enabled293;
    private final TickTaskScheduler tickTaskScheduler1;
    private final MillisTimer millisTimer24;
    private final MillisTimer millisTimer25;
    private final MillisTimer millisTimer26;
    private final MillisTimer millisTimer27;
    private final MillisTimer millisTimer28;
    private final MillisTimer millisTimer29;
    private final MillisTimer millisTimer30;
    private final MillisTimer millisTimer31;
    private final MillisTimer millisTimer32;
    private final MillisTimer millisTimer33;
    private final MillisTimer millisTimer34;
    private final MillisTimer millisTimer35;
    private final MillisTimer millisTimer36;
    private final Consumer onMessage;
    private final BotAimController botAimController3;
    private final WardenPathFallback wardenPathFallback;
    private final List entries100;
    private boolean enabled294;
    private int count922;
    private boolean enabled295;
    private long stamp305;
    private boolean enabled296;
    private long stamp306;
    private long stamp307;
    private Object state432;
    private Object state433;
    private final MillisTimer millisTimer37;
    private int count923;
    private Object state434;
    private Object state435;
    private boolean enabled297;
    private boolean enabled298;
    private Object state436;
    private Object state437;
    private boolean enabled299;
    private AutoWardenController.ServiceTask serviceTask;
    private boolean enabled300;
    private boolean enabled301;
    private volatile boolean enabled302;
    private volatile boolean enabled303;
    private Object state438;
    private Object state439;
    private boolean enabled304;
    private boolean enabled305;
    private boolean enabled306;
    private boolean enabled307;
    private boolean enabled308;
    private boolean enabled309;
    private boolean enabled310;
    private volatile boolean enabled311;
    private volatile boolean enabled312;
    private boolean enabled313;
    private Object state440;
    private int count924;
    private boolean enabled314;
    private Object state441;
    private int count925;
    private int count926;
    private List entries101;
    private final Set tracked27;
    private long stamp308;
    private static final float ratio1296 = 7.0F;
    private static final float ratio1297 = 5.0F;
    private double coord213;
    private Object state442;
    private String label386;

    public AutoWardenController(Consumer consumer) {
        this.worldState = new WardenWorldState();
        this.modifierTimers = new WardenModifierTimers();
        this.anarchySwitcher = new WardenAnarchySwitcher();
        this.chestLooter = new WardenChestLooter();
        this.exitController = new WardenExitController();
        this.routeSelector = new WardenRouteSelector();
        this.millisTimer23 = new MillisTimer();
        this.tickTaskScheduler1 = new TickTaskScheduler();
        this.millisTimer24 = new MillisTimer();
        this.millisTimer25 = new MillisTimer();
        this.millisTimer26 = new MillisTimer();
        this.millisTimer27 = new MillisTimer();
        this.millisTimer28 = new MillisTimer();
        this.millisTimer29 = new MillisTimer();
        this.millisTimer30 = new MillisTimer();
        this.millisTimer31 = new MillisTimer();
        this.millisTimer32 = new MillisTimer();
        this.millisTimer33 = new MillisTimer();
        this.millisTimer34 = new MillisTimer();
        this.millisTimer35 = new MillisTimer();
        this.millisTimer36 = new MillisTimer();
        Object obj = new Object();
        this.botAimController3 = new BotAimController(obj);
        this.wardenPathFallback = new WardenPathFallback();
        this.entries100 = new ArrayList();
        this.millisTimer37 = new MillisTimer();
        this.serviceTask = AutoWardenController.ServiceTask.none;
        this.count924 = -1;
        this.count925 = -1;
        this.count926 = -1;
        List list = List.of();
        this.entries101 = list;
        this.tracked27 = new HashSet();
        this.coord213 = 4.3;
        this.label386 = "Ожидание";
        this.onMessage = consumer;
        WardenWorldState worldState = this.worldState;
        WardenAnarchySwitcher anarchySwitcher = this.anarchySwitcher;
        this.homeDiscovery = new WardenHomeDiscovery(worldState, anarchySwitcher, consumer);
        WardenModifierTimers modifierTimers = this.modifierTimers;
        this.supplyController = new WardenSupplyController(this, modifierTimers, consumer);
    }

    public void update120(Minecraft mc) {
        execStep224(this, mc);
    }

    public void process224() {
        execStep89(this);
    }

    public void process227() {
        execStep59(this);
    }

    public void died(Minecraft mc) {
        diedImpl(this, mc);
    }

    public void update122(Minecraft mc) {
        execStep468(this, mc);
    }

    public String status() {
        return (String)statusImpl(this);
    }

    public void process225(String str) {
        execStep683(this, str);
    }

    public void process226(String str) {
        execStep450(this, str);
    }

    public Vec3 resolveVec38() {
        Object obj = this;
        return (Vec3)(((AutoWardenController)obj).state436);
        }

    public void update123(Minecraft mc) {
        execStep457(this, mc);
    }

    public void update121(Minecraft mc) {
        execStep46(this, mc);
    }

    public Vec3 resolveVec37(LocalPlayer player, Vec3 vec, double d) {
        return (Vec3)resolveObject378(this, player, vec, d);
    }

    public void update119(Minecraft mc, WardenRouteConfig wardenRouteConfig, double d) {
        execStep643(this, mc, wardenRouteConfig, d);
    }

    public void update118(Minecraft mc) {
        execStep421(this, mc);
    }

    public boolean check186(Vec3 vec, int i) {
        return runStep275(this, vec, i);
    }

    public int computeIndex129(List list) {
        return runStep92(this, list);
    }

    private static void lmb_restore_elytra_0(Minecraft var0_arg, int i) {
        Object obj = var0_arg;
        ContainerInput pickup = ContainerInput.PICKUP;
        InventoryTransactions.click((Minecraft)obj, i, 0, pickup);
        ContainerInput pickup2 = ContainerInput.PICKUP;
        InventoryTransactions.click((Minecraft)obj, 6, 0, pickup2);
        }

    private static void lmb_stow_elytra_0(Minecraft var0_arg, int i) {
        Object obj = var0_arg;
        ContainerInput pickup = ContainerInput.PICKUP;
        InventoryTransactions.click((Minecraft)obj, 6, 0, pickup);
        ContainerInput pickup2 = ContainerInput.PICKUP;
        InventoryTransactions.click((Minecraft)obj, i, 0, pickup2);
        }

    private static void lmb_equip_elytra_0(Minecraft var0_arg, int i, LocalPlayer var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        ContainerInput quickMove = ContainerInput.QUICK_MOVE;
        gameMode.handleContainerInput(0, i, 0, quickMove, (Player)obj2);
        }

    private void lmb_service_storage_0(Minecraft var1_arg, LookRotation var2_arg, BlockPos var3_arg, double d) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        if (WardenSupplyController.runStep85(((AutoWardenController)obj).supplyController)) {
            execStep503(obj, obj2, obj3, 2);
            BlockInteractionPackets.evalCheck126(obj2, obj4, d, obj3);
        }
        }

    private static void lmb_has_storage_container_0(WardenRouteConfig var0_arg, boolean[] var1_arg, RandomizableContainerBlockEntity var2_arg, String var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        String str = ((String)obj4).strip();
        Object loot_containerResult = WardenRouteConfig.loot_containerImpl(obj);
        if (!str.equals(loot_containerResult)) {
            Object supply_containerResult = WardenRouteConfig.supply_containerImpl(obj);
            if (!str.equals(supply_containerResult)) {
                return;
            }
        }

        ((boolean[])obj2)[0] = true;
        }

    private static boolean lmb_return_to_warden_0(WardenRouteConfig var0_arg, WardenHome var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object nameResult = WardenHome.nameImpl(obj2);
        Object warden_homeResult = WardenRouteConfig.warden_homeImpl(obj);
        return ((String)nameResult).equalsIgnoreCase((String)warden_homeResult);
        }

    private void lmb_return_home_0(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        if (((Minecraft)obj2).player == obj3 && ((LocalPlayer)obj3).isAlive()) {
            WardenExitController.leaveImpl(((AutoWardenController)obj).exitController, obj2);
            ((AutoWardenController)obj).enabled299 = false;
            ClientPacketDelayBuffer.resetImpl(ClientPacketDelayBuffer.INSTANCE);
        }
        }

    private void lmb_queue_chest_open_0(Minecraft var1_arg, BlockPos var2_arg, Vec3 var3_arg, double d) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        if (WardenChestLooter.runStep93(((AutoWardenController)obj).chestLooter)
            && WardenChestLooter.runStep258(((AutoWardenController)obj).chestLooter)
            && ((Minecraft)obj2).player != null
            && ((Minecraft)obj2).level != null) {
            Object obj5 = resolveObject38(obj2, obj3);
            if (obj5 == null) {
                obj5 = obj4;
            }

            LookRotation obj6 = LookRotation.between(((Minecraft)obj2).player.getEyePosition(), (Vec3)obj5);
            execStep503(obj, obj2, obj6, 2);
            WardenChestLooter chestLooter = ((AutoWardenController)obj).chestLooter;
            boolean flag = BlockInteractionPackets.evalCheck126(obj2, obj3, d, obj6);
            WardenChestLooter.execStep938(chestLooter, flag);
        }
        }

    private static double lmb_choose_chest_7(Entry var0_arg) {
        Object obj = var0_arg;
        Object obj2 = ((Entry)obj).getValue();
        return WardenChestState.secondsUntilOpeningImpl((WardenChestState)obj2);
        }

    private static boolean lmb_choose_chest_6(Entry var0_arg) {
        Object obj = var0_arg;
        Object obj2 = ((Entry)obj).getValue();
        if (!WardenChestState.runStep131((WardenChestState)obj2)) {
            return false;
        }

        Object obj3 = ((Entry)obj).getValue();
        float secondsUntilOpeningResult = WardenChestState.secondsUntilOpeningImpl((WardenChestState)obj3);
        int i = secondsUntilOpeningResult != 4.0F
            ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(4.0F) ? Float.compare(secondsUntilOpeningResult, 4.0F) : -1)
            : 0;
        return i >= 0;
        }

    private static double lmb_choose_chest_5(Entry var0_arg) {
        Object obj = var0_arg;
        Object obj2 = ((Entry)obj).getValue();
        return WardenChestState.secondsUntilOpeningImpl((WardenChestState)obj2);
        }

    private static boolean lmb_choose_chest_4(Entry var0_arg) {
        Object obj = var0_arg;
        Object obj2 = ((Entry)obj).getValue();
        return WardenChestState.runStep131((WardenChestState)obj2);
        }

    private static double lmb_choose_chest_3(Vec3 var0_arg, double d, Entry var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        Object key = ((Entry)obj2).getKey();
        WardenChestRoute wardenChestRoute = WardenChestRoutes.find((Vec3)key);
        double d2;
        if (wardenChestRoute == null) {
            d2 = 0.0;
        } else {
            Object approachResult = WardenChestRoute.approachImpl(wardenChestRoute);
            d2 = FixedDepthRouteGeometry.distance((Vec3)obj, (Vec3)approachResult) / d;
        }

        Object obj3 = ((Entry)obj2).getValue();
        double d3 = Math.max(WardenChestState.secondsUntilOpeningImpl((WardenChestState)obj3), d2);
        double d4 = d2 * 0.1;
        return d3 + d4;
        }

    private static boolean lmb_choose_chest_2(Entry var0_arg) {
        Object obj = var0_arg;
        Object obj2 = ((Entry)obj).getValue();
        return WardenChestState.runStep304((WardenChestState)obj2);
        }

    private static boolean lmb_choose_chest_1(Entry var0_arg, float f, Entry var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        if (obj2 == obj) {
            return false;
        }

        Object obj3 = ((Entry)obj2).getValue();
        if (!WardenChestState.runStep304((WardenChestState)obj3)) {
            return false;
        }

        Object obj4 = ((Entry)obj2).getValue();
        float secondsUntilOpeningResult = WardenChestState.secondsUntilOpeningImpl((WardenChestState)obj4);
        int i = secondsUntilOpeningResult != f
            ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(f) ? Float.compare(secondsUntilOpeningResult, f) : 1)
            : 0;
        return i < 0;
        }

    private boolean lmb_choose_chest_0(int i, Entry var2_arg) {
        Object obj = this;
        Object obj2 = var2_arg;
        Object obj3 = ((AutoWardenController)obj).state432;
        Object key = ((Entry)obj2).getKey();
        Vec3 vec = (Vec3)key;
        if (!WardenApproachSession.matchesImpl(obj3, vec, i)) {
            return false;
        }

        Object obj4 = ((Entry)obj2).getValue();
        return WardenChestState.runStep289((WardenChestState)obj4);
        }

    private static boolean lmb_chests_0(Entry var0_arg) {
        Object obj = var0_arg;
        Object key = ((Entry)obj).getKey();
        WardenChestRoute wardenChestRoute = WardenChestRoutes.find((Vec3)key);
        return wardenChestRoute != null;
        }

    private static boolean lmb_before_tick_3(WardenRouteConfig var0_arg, WardenHome var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object nameResult = WardenHome.nameImpl(obj2);
        Object warden_homeResult = WardenRouteConfig.warden_homeImpl(obj);
        return ((String)nameResult).equalsIgnoreCase((String)warden_homeResult);
        }

    private static boolean lmb_before_tick_2(WardenRouteConfig var0_arg, WardenHome var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object nameResult = WardenHome.nameImpl(obj2);
        Object warden_homeResult = WardenRouteConfig.warden_homeImpl(obj);
        return ((String)nameResult).equalsIgnoreCase((String)warden_homeResult);
        }

    private static boolean lmb_before_tick_1(LerpingBossEvent var0_arg) {
        Object obj = var0_arg;
        return ((LerpingBossEvent)obj).getName().getString().contains("осталось времени");
        }

    private static boolean lmb_before_tick_0(LerpingBossEvent var0_arg) {
        Object obj = var0_arg;
        return ((LerpingBossEvent)obj).getName().getString().contains("PvP");
        }

    private static boolean lmb_died_0(Vec3 var0_arg, WardenHome var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        double d = ((Vec3)WardenHome.positionImpl(obj2)).distanceToSqr((Vec3)obj);
        int i = d != 256.0 ? (!Double.isNaN(d) && !Double.isNaN(256.0) ? Double.compare(d, 256.0) : 1) : 0;
        return i <= 0;
        }

    private static Predicate<WardenHome> resolvePredicate209(Vec3 vec) {
        return makeReturn345(vec);
    }

    private static Predicate<LerpingBossEvent> resolvePredicate197() {
        return ((Predicate)((_p0) -> AutoWardenController.readValue678((LerpingBossEvent)_p0)));
    }

    private static Predicate<LerpingBossEvent> resolvePredicate191() {
        return ((Predicate)((_p0) -> AutoWardenController.readValue679((LerpingBossEvent)_p0)));
    }

    private static Predicate<WardenHome> resolvePredicate153(WardenRouteConfig wardenRouteConfig) {
        return makeReturn346(wardenRouteConfig);
    }

    private static Predicate<WardenHome> resolvePredicate96(WardenRouteConfig wardenRouteConfig) {
        return makeReturn347(wardenRouteConfig);
    }

    private static Predicate<Entry> resolvePredicate109() {
        return ((Predicate)((_p0) -> AutoWardenController.readValue682((Entry)_p0)));
    }

    private static Predicate<WardenChestState> resolvePredicate102() {
        return ((Predicate)((_p0) -> ((WardenChestState)_p0).check177()));
    }

    private static ToDoubleFunction resolveToDoubleFunction26() {
        return ((ToDoubleFunction)((_p0) -> ((WardenChestState)_p0).secondsUntilOpening()));
    }

    private static Predicate<Entry> resolvePredicate224(AutoWardenController autoWardenController, int i) {
        return makeReturn348(autoWardenController, i);
    }

    private static Predicate<Entry> resolvePredicate119(Entry entry, float f) {
        return makeReturn349(entry, f);
    }

    private static Predicate<Entry> resolvePredicate104() {
        return ((Predicate)((_p0) -> AutoWardenController.readValue685((Entry)_p0)));
    }

    private static ToDoubleFunction resolveToDoubleFunction14(Vec3 vec, double d) {
        return makeReturn350(vec, d);
    }

    private static Predicate<Entry> resolvePredicate100() {
        return ((Predicate)((_p0) -> AutoWardenController.readValue688((Entry)_p0)));
    }

    private static ToDoubleFunction resolveToDoubleFunction8() {
        return ((ToDoubleFunction)((_p0) -> AutoWardenController.readValue689((Entry)_p0)));
    }

    private static Predicate<Entry> resolvePredicate217() {
        return ((Predicate)((_p0) -> AutoWardenController.readValue690((Entry)_p0)));
    }

    private static ToDoubleFunction resolveToDoubleFunction9() {
        return ((ToDoubleFunction)((_p0) -> AutoWardenController.readValue691((Entry)_p0)));
    }

    private static Runnable resolveRunnable152(AutoWardenController autoWardenController, Minecraft mc, BlockPos pos, Vec3 vec, double d) {
        return makeReturn351(autoWardenController, mc, pos, vec, d);
    }

    private static Runnable resolveRunnable25(AutoWardenController autoWardenController, Minecraft mc, LocalPlayer player) {
        return makeReturn352(autoWardenController, mc, player);
    }

    private static Predicate<WardenHome> resolvePredicate204(WardenRouteConfig wardenRouteConfig) {
        return makeReturn353(wardenRouteConfig);
    }

    private static BiConsumer<RandomizableContainerBlockEntity, String> resolveBiConsumer16(WardenRouteConfig wardenRouteConfig, boolean[] flags) {
        return makeReturn354(wardenRouteConfig, flags);
    }

    private static Runnable resolveRunnable172(AutoWardenController autoWardenController, Minecraft mc, LookRotation lookRotation, BlockPos pos, double d) {
        return makeReturn355(autoWardenController, mc, lookRotation, pos, d);
    }

    private static Runnable resolveRunnable78(Minecraft mc, int i, LocalPlayer player) {
        return makeReturn356(mc, i, player);
    }

    private static Runnable resolveRunnable14(Minecraft mc, int i) {
        return makeReturn357(mc, i);
    }

    private static Runnable resolveRunnable10(Minecraft mc, int i) {
        return makeReturn358(mc, i);
    }

    public static Object statusImpl(Object instance) {
        return ((AutoWardenController)instance).label386;
    }

    public static void execStep421(Object obj, Object obj2) {
        TickTaskScheduler.tickImpl(((AutoWardenController)obj).tickTaskScheduler1);
        LocalPlayer player = ((Minecraft)obj2).player;
        if (player != null && player.isAlive()) {
            if (((AutoWardenController)obj).enabled293) {
                MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer36);
            }

            if (((AutoWardenController)obj).enabled293 && ((AutoWardenController)obj).count924 < 0 && !((AutoWardenController)obj).enabled314) {
                EquipmentSlot chest = EquipmentSlot.CHEST;
                ItemStack itemBySlot = player.getItemBySlot(chest);
                Item elytra = Items.ELYTRA;
                if (itemBySlot.is(elytra)) {
                    boolean obj5;
                    boolean flag;
                    label69: {
                        if (((AutoWardenController)obj).state434 != null && !((AutoWardenController)obj).enabled306) {
                            Vec3 obj3 = player.position();
                            Object obj4 = ((AutoWardenController)obj).state434;
                            double d = obj3.distanceToSqr((Vec3)obj4);
                            int i = d != 0.04 ? (!Double.isNaN(d) && !Double.isNaN(0.04) ? Double.compare(d, 0.04) : -1) : 0;
                            if (i > 0) {
                                obj5 = true;
                                flag = true;
                                break label69;
                            }
                        }

                        obj5 = false;
                        flag = false;
                    }

                    if (!flag && player.onGround()) {
                        double fallDistance = player.fallDistance;
                        int i2 = fallDistance != 0.0 ? (!Double.isNaN(fallDistance) && !Double.isNaN(0.0) ? Double.compare(fallDistance, 0.0) : -1) : 0;
                        if (i2 <= 0) {
                            return;
                        }
                    }

                    execStep37(player, obj5);
                    if (!flag) {
                        Vec3 zero = Vec3.ZERO;
                        player.setDeltaMovement(zero);
                    }

                    return;
                }
            }

            if (ClientPacketDelayBuffer.isActiveImpl(ClientPacketDelayBuffer.INSTANCE) && !((AutoWardenController)obj).enabled306) {
                player.resetFallDistance();
            }
        }
    }

    public static void execStep643(Object obj, Object obj2, Object obj3, double d) {
        LocalPlayer player = ((Minecraft)obj2).player;
        double d2 = Math.max(0.1, d);
        ((AutoWardenController)obj).coord213 = d2;
        if (player != null && ((Minecraft)obj2).level != null) {
            if (!player.isAlive()) {
                diedImpl(obj, obj2);
            } else {
                if (((AutoWardenController)obj).enabled313) {
                    Object obj4 = ((AutoWardenController)obj).state441;
                    if (player == obj4) {
                        boolean obj5 = ((Minecraft)obj2).gui.screen() instanceof DeathScreen;
                        if (obj5) {
                            return;
                        }
                    }

                    ((AutoWardenController)obj).enabled313 = false;
                    ((AutoWardenController)obj).state441 = null;
                }

                ((AutoWardenController)obj).state434 = null;
                ((AutoWardenController)obj).state435 = null;
                ((AutoWardenController)obj).enabled297 = false;
                ((AutoWardenController)obj).enabled298 = false;
                ((AutoWardenController)obj).state436 = null;
                ((AutoWardenController)obj).state437 = null;
                int anarchyResult = WardenRouteConfig.anarchyImpl(obj3);
                ((AutoWardenController)obj).count925 = anarchyResult;
                Object anarchiesResult = WardenRouteConfig.anarchiesImpl(obj3);
                ((AutoWardenController)obj).entries101 = (List)anarchiesResult;
                if (((AutoWardenController)obj).enabled314 && !evalCheck344(obj, obj2)) {
                    ((AutoWardenController)obj).label386 = "Надеваю элитры после сундука";
                } else {
                    if (((AutoWardenController)obj).enabled295) {
                        ((AutoWardenController)obj).enabled295 = false;
                        int i = ((AutoWardenController)obj).count922 + 1;
                        ((AutoWardenController)obj).count922 = i;
                        if (i >= 2) {
                            ((AutoWardenController)obj).count922 = 0;
                            long l = System.currentTimeMillis() + 120000L;
                            ((AutoWardenController)obj).stamp305 = l;
                        }
                    }

                    long obj6 = System.currentTimeMillis();
                    long l2 = ((AutoWardenController)obj).stamp305;
                    if (Long.compare(obj6, l2) < 0) {
                        long obj7 = ((AutoWardenController)obj).stamp305;
                        long l3 = System.currentTimeMillis();
                        long l4 = (obj7 - l3 + 999L) / 1000L;
                        String str = ("Пауза после смертей у точки дома: " + l4 + " с");
                        ((AutoWardenController)obj).label386 = str;
                    } else {
                        long obj8 = System.currentTimeMillis();
                        if (KTLeaveModule.check261()) {
                            ((AutoWardenController)obj).label386 = "KTLeave: выход из боя";
                            if (((AutoWardenController)obj).enabled296) {
                                long obj9 = ((AutoWardenController)obj).stamp306;
                                if (Long.compare(obj8 - obj9, 30000L) > 0) {
                                    ModuleRegistry instance = ModuleRegistry.INSTANCE;
                                    Class<KTLeaveModule> clazz = KTLeaveModule.class;
                                    KTLeaveModule ktLeaveModule = (KTLeaveModule)instance.getByClass(clazz);
                                    if (ktLeaveModule != null) {
                                        ktLeaveModule.setEnabled(false);
                                    }
                                }
                            }
                        } else {
                            if (((AutoWardenController)obj).enabled296) {
                                ((AutoWardenController)obj).enabled296 = false;
                                long l5 = obj8 + 20000L;
                                ((AutoWardenController)obj).stamp307 = l5;
                                ((AutoWardenController)obj).label386 = "KTLeave завершён";
                            }

                            long obj10 = ((AutoWardenController)obj).stamp307;
                            int i2 = Long.compare(obj8, obj10);
                            if (i2 >= 0 && (player.hurtTime > 0 || !MillisTimer.hasElapsedImpl(((AutoWardenController)obj).millisTimer27, 3000L))) {
                                int obj11 = AnarchyServerContext.anarchy();
                                int anarchyResult2 = WardenRouteConfig.anarchyImpl(obj3);
                                if (obj11 == anarchyResult2 && KTLeaveModule.evalCheck194(player)) {
                                    Stream obj12 = ((BossHealthOverlayAccessor)((Minecraft)obj2).gui.hud.getBossOverlay()).veylance$events().values().stream();
                                    Predicate pred = resolvePredicate197();
                                    if (obj12.anyMatch(pred)) {
                                        ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
                                        Class<KTLeaveModule> clazz2 = KTLeaveModule.class;
                                        KTLeaveModule ktLeaveModule2 = (KTLeaveModule)instance2.getByClass(clazz2);
                                        if (ktLeaveModule2 != null) {
                                            execStep59(obj);
                                            WardenAnarchySwitcher.cancelImpl(((AutoWardenController)obj).anarchySwitcher);
                                            WardenExitController.resetImpl(((AutoWardenController)obj).exitController);
                                            ((AutoWardenController)obj).enabled299 = false;
                                            AutoWardenController.ServiceTask none = AutoWardenController.ServiceTask.none;
                                            ((AutoWardenController)obj).serviceTask = none;
                                            ((AutoWardenController)obj).enabled300 = false;
                                            execStep667(obj);
                                            ((AutoWardenController)obj).enabled304 = false;
                                            execStep742(obj);
                                            ((AutoWardenController)obj).enabled296 = true;
                                            ((AutoWardenController)obj).stamp306 = obj8;
                                            ktLeaveModule2.setEnabled(true);
                                            ((AutoWardenController)obj).label386 = "KTLeave: выход из боя";
                                            return;
                                        }
                                    }
                                }
                            }

                            if (player.hurtTime > 0) {
                                MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer27);
                            }

                            boolean obj13;
                            if (!((AutoWardenController)obj).enabled293 && !ClientPacketDelayBuffer.isActiveImpl(ClientPacketDelayBuffer.INSTANCE)) {
                                obj13 = true;
                            } else {
                                obj13 = false;
                            }

                            ((AutoWardenController)obj).enabled307 = obj13;
                            boolean flag = ((AutoWardenController)obj).enabled307;
                            ((AutoWardenController)obj).enabled306 = flag;
                            if (!((String)WardenExitController.resolveObject529(((AutoWardenController)obj).exitController)).isEmpty()) {
                                Consumer onMessage = ((AutoWardenController)obj).onMessage;
                                Object obj14 = WardenExitController.resolveObject529(((AutoWardenController)obj).exitController);
                                onMessage.accept(obj14);
                            } else {
                                if (WardenChestLooter.activeImpl(((AutoWardenController)obj).chestLooter)) {
                                    Object chestPositionResult = WardenChestLooter.chestPositionImpl(((AutoWardenController)obj).chestLooter);
                                    ((AutoWardenController)obj).state436 = chestPositionResult;
                                    BlockPos pos = BlockPos.containing(
                                            (Position)WardenChestLooter.chestPositionImpl(((AutoWardenController)obj).chestLooter)
                                        )
                                        .below();
                                    double d3 = calcScalar125(obj2);
                                    Object obj15 = resolveObject38(obj2, pos);
                                    boolean flag2 = WardenChestLooter.runStep93(((AutoWardenController)obj).chestLooter);
                                    String str2;
                                    if (flag2) {
                                        str2 = "Жду открытия сундука";
                                    } else {
                                        str2 = "Забираю предметы";
                                    }

                                    label340: {
                                        ((AutoWardenController)obj).label386 = str2;
                                        if (obj15 != null) {
                                            double obj16 = player.getEyePosition().distanceToSqr((Vec3)obj15);
                                            double d4 = d3 * d3;
                                            int i3 = obj16 != d4
                                                ? (!Double.isNaN(obj16) && !Double.isNaN(d4) ? Double.compare(obj16, d4) : -1)
                                                : 0;
                                            if (i3 > 0) {
                                                Vec3 obj17 = player.position();
                                                Object obj18 = InteractionPositionCandidates.resolveObject674(obj2, pos, d3, obj17);
                                                if (obj18 == null) {
                                                    Vec3 obj19 = player.position();
                                                    double d5 = Math.min(d3 - 0.2, 3.75);
                                                    obj18 = BlockInteractionPosition.position((Minecraft)obj2, pos, obj19, d5);
                                                }

                                                ((AutoWardenController)obj).state434 = obj18;
                                                Object obj20 = ((AutoWardenController)obj).state434;
                                                ((AutoWardenController)obj).state435 = obj20;
                                                ((AutoWardenController)obj).enabled297 = true;
                                                break label340;
                                            }
                                        }

                                        Vec3 obj21 = player.position();
                                        ((AutoWardenController)obj).state434 = obj21;
                                        Object obj22 = ((AutoWardenController)obj).state434;
                                        ((AutoWardenController)obj).state435 = obj22;
                                    }

                                    if (WardenChestLooter.runStep388(((AutoWardenController)obj).chestLooter) && obj15 != null) {
                                        double obj23 = player.getEyePosition().distanceToSqr((Vec3)obj15);
                                        double d6 = d3 * d3;
                                        int i4 = obj23 != d6
                                            ? (!Double.isNaN(obj23) && !Double.isNaN(d6) ? Double.compare(obj23, d6) : 1)
                                            : 0;
                                        if (i4 <= 0) {
                                            execStep935(obj, obj2, pos, d3, obj15);
                                        }
                                    }

                                    if (WardenChestLooter.runStep277(((AutoWardenController)obj).chestLooter, obj2)) {
                                        return;
                                    }

                                    ((AutoWardenController)obj).state432 = null;
                                    if (((AutoWardenController)obj).count924 >= 0 && !evalCheck344(obj, obj2)) {
                                        ((AutoWardenController)obj).enabled314 = true;
                                    }

                                    WardenWorldState worldState = ((AutoWardenController)obj).worldState;
                                    int anarchyResult3 = WardenChestLooter.anarchyImpl(((AutoWardenController)obj).chestLooter);
                                    Object chestPositionResult2 = WardenChestLooter.chestPositionImpl(((AutoWardenController)obj).chestLooter);
                                    int openingCycleResult = WardenChestLooter.openingCycleImpl(((AutoWardenController)obj).chestLooter);
                                    boolean flag3 = WardenChestLooter.runStep344(((AutoWardenController)obj).chestLooter);
                                    boolean flag4 = WardenChestLooter.runStep205(((AutoWardenController)obj).chestLooter);
                                    WardenWorldState.execStep660(worldState, anarchyResult3, chestPositionResult2, openingCycleResult, flag3, flag4);
                                    execStep49(player);
                                    if (!((String)WardenChestLooter.statusImpl(((AutoWardenController)obj).chestLooter)).isEmpty()) {
                                        Consumer onMessage2 = ((AutoWardenController)obj).onMessage;
                                        Object statusResult = WardenChestLooter.statusImpl(((AutoWardenController)obj).chestLooter);
                                        onMessage2.accept(statusResult);
                                        return;
                                    }

                                    boolean obj25;
                                    label311: {
                                        if (!WardenChestLooter.runStep344(((AutoWardenController)obj).chestLooter)) {
                                            boolean obj24 = WardenChestLooter.runStep363(((AutoWardenController)obj).chestLooter);
                                            if (!obj24
                                                && (((AutoWardenController)obj).enabled293 || !ClientPacketDelayBuffer.isActiveImpl(ClientPacketDelayBuffer.INSTANCE))
                                                )
                                             {
                                                obj25 = false;
                                                break label311;
                                            }
                                        }

                                        obj25 = true;
                                    }

                                    ((AutoWardenController)obj).enabled299 = obj25;
                                    if (!((AutoWardenController)obj).enabled299) {
                                        ClientPacketDelayBuffer.resetImpl(ClientPacketDelayBuffer.INSTANCE);
                                    }

                                    MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer24);
                                    boolean flag5 = WardenChestLooter.runStep363(((AutoWardenController)obj).chestLooter);
                                    String str3;
                                    if (flag5) {
                                        str3 = "Инвентарь заполнен, возврат на склад";
                                    } else if (WardenChestLooter.runStep344(((AutoWardenController)obj).chestLooter)) {
                                        str3 = "Лут получен, возврат на точку";
                                    } else if (((AutoWardenController)obj).enabled299) {
                                        str3 = "Восстановление полёта через точку дома";
                                    } else {
                                        str3 = "Сундук пропущен, продолжаю обход";
                                    }

                                    ((AutoWardenController)obj).label386 = str3;
                                    if (((AutoWardenController)obj).enabled314) {
                                        return;
                                    }
                                }

                                if (AnarchyServerContext.isFuntime() && TickTaskScheduler.isEmptyImpl(((AutoWardenController)obj).tickTaskScheduler1)) {
                                    Stream obj26 = ((BossHealthOverlayAccessor)((Minecraft)obj2).gui.hud.getBossOverlay()).veylance$events().values().stream();
                                    Predicate pred2 = resolvePredicate191();
                                    if (obj26.anyMatch(pred2)) {
                                        ((AutoWardenController)obj).onMessage.accept("На анархии осталось времени до перезапуска");
                                    } else {
                                        int obj27 = AnarchyServerContext.anarchy();
                                        if (WardenExitController.leavingImpl(((AutoWardenController)obj).exitController)) {
                                            WardenAnarchySwitcher.cancelImpl(((AutoWardenController)obj).anarchySwitcher);
                                            boolean flag6 = WardenExitController.runStep370(((AutoWardenController)obj).exitController);
                                            String str4;
                                            if (flag6) {
                                                str4 = "Выбрасываю ресурсы под себя";
                                            } else {
                                                str4 = "Выход через /hub";
                                            }

                                            ((AutoWardenController)obj).label386 = str4;
                                            if (WardenExitController.runStep370(((AutoWardenController)obj).exitController)) {
                                                boolean obj28 = player.onGround();
                                                Object obj29;
                                                if (obj28) {
                                                    obj29 = player.position();
                                                } else {
                                                    obj29 = resolveObject64(obj2, player);
                                                }

                                                ((AutoWardenController)obj).state434 = obj29;
                                                float yawResult = LookRotation.yawImpl(RotationController.resolveObject174(player));
                                                RotationController.update174(player, yawResult, 90.0F, 3);
                                            }

                                            if (WardenExitController.leftImpl(((AutoWardenController)obj).exitController, obj2, obj27)) {
                                                execStep652(obj);
                                            }
                                        } else if (((AutoWardenController)obj).enabled304) {
                                            execStep723(obj, obj2, obj3, obj27);
                                        } else {
                                            AutoWardenController.ServiceTask obj30 = ((AutoWardenController)obj).serviceTask;
                                            AutoWardenController.ServiceTask deposit = AutoWardenController.ServiceTask.deposit;
                                            if (obj30 == deposit) {
                                                int storage_anarchyResult = WardenRouteConfig.storage_anarchyImpl(obj3);
                                                if (obj27 != storage_anarchyResult) {
                                                    ((AutoWardenController)obj).enabled300 = false;
                                                    execStep667(obj);
                                                    WardenSupplyController.cancelImpl(((AutoWardenController)obj).supplyController, obj2);
                                                    WardenAnarchySwitcher anarchySwitcher = ((AutoWardenController)obj).anarchySwitcher;
                                                    int storage_anarchyResult2 = WardenRouteConfig.storage_anarchyImpl(obj3);
                                                    WardenAnarchySwitcher.requestImpl(anarchySwitcher, storage_anarchyResult2);
                                                    int storage_anarchyResult3 = WardenRouteConfig.storage_anarchyImpl(obj3);
                                                    String str5 = ("Переход на склад, анархия " + storage_anarchyResult3);
                                                    ((AutoWardenController)obj).label386 = str5;
                                                } else if (!((AutoWardenController)obj).enabled300) {
                                                    execStep903(obj, obj2, obj3);
                                                } else {
                                                    WardenSupplyController.Mode deposit2 = WardenSupplyController.Mode.deposit;
                                                    execStep432(obj, obj2, obj3, deposit2);
                                                }
                                            } else {
                                                AutoWardenController.ServiceTask obj31 = ((AutoWardenController)obj).serviceTask;
                                                AutoWardenController.ServiceTask supply = AutoWardenController.ServiceTask.supply;
                                                if (obj31 == supply) {
                                                    int supply_anarchyResult = WardenRouteConfig.supply_anarchyImpl(obj3);
                                                    if (obj27 != supply_anarchyResult) {
                                                        ((AutoWardenController)obj).enabled300 = false;
                                                        execStep667(obj);
                                                        WardenSupplyController.cancelImpl(((AutoWardenController)obj).supplyController, obj2);
                                                        WardenAnarchySwitcher anarchySwitcher2 = ((AutoWardenController)obj).anarchySwitcher;
                                                        int supply_anarchyResult2 = WardenRouteConfig.supply_anarchyImpl(obj3);
                                                        WardenAnarchySwitcher.requestImpl(anarchySwitcher2, supply_anarchyResult2);
                                                        int supply_anarchyResult3 = WardenRouteConfig.supply_anarchyImpl(obj3);
                                                        String str6 = ("Переход за ресурсами на анархию " + supply_anarchyResult3);
                                                        ((AutoWardenController)obj).label386 = str6;
                                                    } else {
                                                        int supply_anarchyResult4 = WardenRouteConfig.supply_anarchyImpl(obj3);
                                                        int storage_anarchyResult4 = WardenRouteConfig.storage_anarchyImpl(obj3);
                                                        if (supply_anarchyResult4 == storage_anarchyResult4) {
                                                            if (!((AutoWardenController)obj).enabled300) {
                                                                execStep903(obj, obj2, obj3);
                                                                return;
                                                            }
                                                        } else {
                                                            if (!((AutoWardenController)obj).enabled310) {
                                                                ((AutoWardenController)obj).enabled310 = true;
                                                                WardenCommandSender.send((Minecraft)obj2, "modifiers");
                                                            }

                                                            if (!MillisTimer.hasElapsedImpl(((AutoWardenController)obj).anarchySwitcher.millisTimer58, 300L)) {
                                                                int supply_anarchyResult5 = WardenRouteConfig.supply_anarchyImpl(obj3);
                                                                String str7 = ("Ожидание прогрузки анархии снабжения " + supply_anarchyResult5);
                                                                ((AutoWardenController)obj).label386 = str7;
                                                                return;
                                                            }
                                                        }

                                                        WardenSupplyController.Mode supply2 = WardenSupplyController.Mode.supply;
                                                        execStep432(obj, obj2, obj3, supply2);
                                                    }
                                                } else if (WardenExitController.collectingImpl(((AutoWardenController)obj).exitController)) {
                                                    int anarchyResult4 = WardenRouteConfig.anarchyImpl(obj3);
                                                    if (obj27 != anarchyResult4) {
                                                        WardenExitController.pauseImpl(((AutoWardenController)obj).exitController);
                                                        execStep652(obj);
                                                    } else {
                                                        Object tick_pickupResult = WardenExitController.tick_pickupImpl(
                                                            ((AutoWardenController)obj).exitController, obj2
                                                        );
                                                        Object obj32 = WardenExitController.resolveObject688(((AutoWardenController)obj).exitController);
                                                        if (obj32 == null) {
                                                            obj32 = player.position();
                                                        }

                                                        ((AutoWardenController)obj).state434 = obj32;
                                                        ((AutoWardenController)obj).label386 = "Подбираю ресурсы на точке дома";
                                                        WardenExitController.Pickup failed = WardenExitController.Pickup.failed;
                                                        if (tick_pickupResult == failed) {
                                                            Consumer onMessage3 = ((AutoWardenController)obj).onMessage;
                                                            Object obj33 = WardenExitController.resolveObject529(
                                                                ((AutoWardenController)obj).exitController
                                                            );
                                                            onMessage3.accept(obj33);
                                                        } else {
                                                            WardenExitController.Pickup complete = WardenExitController.Pickup.complete;
                                                            if (tick_pickupResult != complete) {
                                                                WardenExitController.Pickup full = WardenExitController.Pickup.full;
                                                                if (tick_pickupResult != full) {
                                                                    return;
                                                                }
                                                            }

                                                            execStep49(player);
                                                            ClientPacketDelayBuffer.resetImpl(ClientPacketDelayBuffer.INSTANCE);
                                                            if (!WardenSupplyController.runStep267(
                                                                    ((AutoWardenController)obj).supplyController, obj2
                                                                )
                                                                && WardenSupplyController.runStep265(
                                                                    ((AutoWardenController)obj).supplyController, obj2
                                                                )) {
                                                                execStep222(obj2, player);
                                                                execStep652(obj);
                                                                ((AutoWardenController)obj).label386 = "Добычи нет, только элитры — возвращаюсь на варден";
                                                            } else if (!WardenSupplyController.runStep267(
                                                                    ((AutoWardenController)obj).supplyController, obj2
                                                                )
                                                                && !WardenSupplyController.runStep265(
                                                                    ((AutoWardenController)obj).supplyController, obj2
                                                                )) {
                                                                execStep240(obj);
                                                                ((AutoWardenController)obj).label386 = "Элитры закончились, переход на анархию снабжения";
                                                            } else {
                                                                execStep796(obj);
                                                                ((AutoWardenController)obj).label386 = "Ресурсы подобраны, телепорт на склад";
                                                            }
                                                        }
                                                    }
                                                } else if (((AutoWardenController)obj).enabled299) {
                                                    int anarchyResult5 = WardenRouteConfig.anarchyImpl(obj3);
                                                    if (obj27 != anarchyResult5) {
                                                        execStep652(obj);
                                                    } else {
                                                        Stream obj34 = ((List)WardenWorldState.homesImpl(((AutoWardenController)obj).worldState, obj27))
                                                            .stream();
                                                        Predicate pred3 = resolvePredicate153((WardenRouteConfig)obj3);
                                                        Object obj35 = obj34.filter(pred3).findFirst().orElse(null);
                                                        WardenHome wardenHome = (WardenHome)obj35;
                                                        if (wardenHome == null) {
                                                            execStep652(obj);
                                                            Object warden_homeResult = WardenRouteConfig.warden_homeImpl(obj3);
                                                            String str8 = ("Загрузка точки " + warden_homeResult);
                                                            ((AutoWardenController)obj).label386 = str8;
                                                        } else {
                                                            if (MillisTimer.isDueImpl(((AutoWardenController)obj).millisTimer24)) {
                                                                execStep178(obj, obj2, obj27, wardenHome);
                                                            }
                                                        }
                                                    }
                                                } else if (evalCheck394(obj, obj2)) {
                                                    EquipmentSlot chest = EquipmentSlot.CHEST;
                                                    ItemStack itemBySlot = player.getItemBySlot(chest);
                                                    int anarchyResult6 = WardenRouteConfig.anarchyImpl(obj3);
                                                    if (obj27 == anarchyResult6) {
                                                        Item elytra = Items.ELYTRA;
                                                        if (itemBySlot.is(elytra)
                                                            && !itemBySlot.nextDamageWillBreak()
                                                            && !WardenSupplyController.runStep345(((AutoWardenController)obj).supplyController, obj2)
                                                            && !MillisTimer.hasElapsedImpl(((AutoWardenController)obj).millisTimer36, 2200L)) {
                                                            if (MillisTimer.pollImpl(((AutoWardenController)obj).millisTimer35, 1000L)) {
                                                                WardenCommandSender.send((Minecraft)obj2, "fly");
                                                            }

                                                            Vec3 obj36 = player.position();
                                                            ((AutoWardenController)obj).state434 = obj36;
                                                            ((AutoWardenController)obj).label386 = "Включаю /fly";
                                                            return;
                                                        }
                                                    }

                                                    label276: {
                                                        boolean obj37 = WardenSupplyController.runStep267(
                                                            ((AutoWardenController)obj).supplyController, obj2
                                                        );
                                                        if (!obj37) {
                                                            if (!WardenSupplyController.runStep265(
                                                                ((AutoWardenController)obj).supplyController, obj2
                                                            )) {
                                                                break label276;
                                                            }

                                                            WardenModifierTimers modifierTimers = ((AutoWardenController)obj).modifierTimers;
                                                            Item feather = Items.FEATHER;
                                                            if (!WardenModifierTimers.activeImpl(modifierTimers, feather)
                                                                && !WardenSupplyController.runStep345(
                                                                    ((AutoWardenController)obj).supplyController, obj2
                                                                )) {
                                                                break label276;
                                                            }
                                                        }

                                                        execStep796(obj);
                                                        ((AutoWardenController)obj).label386 = "Телепорт на склад";
                                                        return;
                                                    }

                                                    execStep240(obj);
                                                    int supply_anarchyResult6 = WardenRouteConfig.supply_anarchyImpl(obj3);
                                                    String str9 = ("Возврат за ресурсами на анархию " + supply_anarchyResult6);
                                                    ((AutoWardenController)obj).label386 = str9;
                                                } else {
                                                    MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer36);
                                                    int anarchyResult7 = WardenRouteConfig.anarchyImpl(obj3);
                                                    if (obj27 == anarchyResult7) {
                                                        AABB obj38 = ((AutoWardenController)obj).worldState.aABB1;
                                                        AABB boundingBox = player.getBoundingBox();
                                                        label286:
                                                        if (!obj38.intersects(boundingBox)) {
                                                            Stream obj39 = ((List)WardenWorldState.homesImpl(((AutoWardenController)obj).worldState, obj27))
                                                                .stream();
                                                            Predicate pred4 = resolvePredicate96((WardenRouteConfig)obj3);
                                                            Object obj40 = obj39.filter(pred4).findFirst().orElse(null);
                                                            WardenHome wardenHome2 = (WardenHome)obj40;
                                                            if (wardenHome2 != null) {
                                                                AABB obj41 = ((AutoWardenController)obj).worldState.aABB1;
                                                                Object positionResult = WardenHome.positionImpl(wardenHome2);
                                                                if (!obj41.contains((Vec3)positionResult)) {
                                                                    break label286;
                                                                }
                                                            }

                                                            execStep652(obj);
                                                            ((AutoWardenController)obj).label386 = "Вне региона Warden, телепорт на точку дома";
                                                            return;
                                                        }
                                                    }

                                                    int anarchyResult8 = WardenRouteConfig.anarchyImpl(obj3);
                                                    execStep858(obj, obj2, anarchyResult8, obj27);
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
        }
    }

    public static void diedImpl(Object instance, Object obj) {
        if (!((AutoWardenController)instance).enabled313 && !KTLeaveModule.check261()) {
            ((AutoWardenController)instance).enabled313 = true;
            LocalPlayer player = ((Minecraft)obj).player;
            ((AutoWardenController)instance).state441 = player;
            int i = AnarchyServerContext.anarchy();
            Vec3 vec = ((Minecraft)obj).player.position();
            int i2 = ((AutoWardenController)instance).count925;
            if (i == i2) {
                Stream obj2 = ((List)WardenWorldState.homesImpl(((AutoWardenController)instance).worldState, i)).stream();
                Predicate pred = resolvePredicate209(vec);
                if (obj2.anyMatch(pred)) {
                    ((AutoWardenController)instance).enabled295 = true;
                }
            }

            execStep59(instance);
            WardenAnarchySwitcher.cancelImpl(((AutoWardenController)instance).anarchySwitcher);
            WardenHomeDiscovery.cancelImpl(((AutoWardenController)instance).homeDiscovery);
            WardenExitController.pauseImpl(((AutoWardenController)instance).exitController);
            ((AutoWardenController)instance).enabled299 = false;
            ((AutoWardenController)instance).enabled304 = false;
            execStep742(instance);
            execStep240(instance);
            ((AutoWardenController)instance).enabled293 = false;
            ((AutoWardenController)instance).label386 = "Восстановление после смерти";
            ((Minecraft)obj).player.respawn();
        }
    }

    public static void execStep89(Object obj) {
        WardenAnarchySwitcher.cancelImpl(((AutoWardenController)obj).anarchySwitcher);
        WardenHomeDiscovery.cancelImpl(((AutoWardenController)obj).homeDiscovery);
        WardenWorldState.execStep298(((AutoWardenController)obj).worldState);
        execStep59(obj);
        WardenExitController.resetImpl(((AutoWardenController)obj).exitController);
        ((AutoWardenController)obj).enabled299 = false;
        AutoWardenController.ServiceTask none = AutoWardenController.ServiceTask.none;
        ((AutoWardenController)obj).serviceTask = none;
        ((AutoWardenController)obj).enabled300 = false;
        execStep667(obj);
        ((AutoWardenController)obj).enabled304 = false;
        execStep742(obj);
        ((AutoWardenController)obj).count925 = -1;
        ((AutoWardenController)obj).enabled313 = false;
        ((AutoWardenController)obj).state441 = null;
        ((AutoWardenController)obj).enabled293 = false;
        ((AutoWardenController)obj).label386 = "Выключен";
    }

    public static void execStep224(Object obj, Object obj2) {
        execStep59(obj);
        WardenAnarchySwitcher.cancelImpl(((AutoWardenController)obj).anarchySwitcher);
        WardenHomeDiscovery.execStep213(((AutoWardenController)obj).homeDiscovery, obj2);
        WardenWorldState.execStep298(((AutoWardenController)obj).worldState);
        WardenExitController.resetImpl(((AutoWardenController)obj).exitController);
        ((AutoWardenController)obj).enabled299 = false;
        AutoWardenController.ServiceTask none = AutoWardenController.ServiceTask.none;
        ((AutoWardenController)obj).serviceTask = none;
        ((AutoWardenController)obj).enabled300 = false;
        execStep667(obj);
        ((AutoWardenController)obj).enabled304 = false;
        execStep742(obj);
        ((AutoWardenController)obj).enabled313 = false;
        ((AutoWardenController)obj).state441 = null;
        ((AutoWardenController)obj).count925 = -1;
        ((AutoWardenController)obj).enabled306 = false;
        ((AutoWardenController)obj).count922 = 0;
        ((AutoWardenController)obj).enabled295 = false;
        ((AutoWardenController)obj).stamp305 = 0L;
        ((AutoWardenController)obj).enabled296 = false;
        ((AutoWardenController)obj).stamp307 = 0L;
        MillisTimer.setElapsedMillisImpl(((AutoWardenController)obj).millisTimer27, 60000L);
        WardenRouteSelector.resetImpl(((AutoWardenController)obj).routeSelector);
        boolean flag;
        if (((Minecraft)obj2).player != null && ((Minecraft)obj2).player.getAbilities().mayfly) {
            flag = true;
        } else {
            flag = false;
        }

        ((AutoWardenController)obj).enabled293 = flag;
        ((AutoWardenController)obj).enabled308 = true;
        ((AutoWardenController)obj).enabled309 = false;
        ((AutoWardenController)obj).enabled310 = false;
        ((AutoWardenController)obj).count926 = -1;
        ((AutoWardenController)obj).tracked27.clear();
        execStep652(obj);
        ((AutoWardenController)obj).label386 = "Телепорт на точку дома";
    }

    public static void execStep46(Object obj, Object obj2) {
        BotAimController.interpolateFrameImpl(((AutoWardenController)obj).botAimController3, obj2);
    }

    public static void execStep683(Object obj, Object obj2) {
        ((AutoWardenController)obj).state434 = null;
        ((AutoWardenController)obj).state435 = null;
        ((AutoWardenController)obj).state436 = null;
        ((AutoWardenController)obj).state437 = null;
        ((AutoWardenController)obj).label386 = (String)obj2;
    }

    public static Object resolveObject378(Object obj, Object obj2, Object obj3, double d) {
        if (((AutoWardenController)obj).state434 == null) {
            WardenPathFallback.pauseImpl(((AutoWardenController)obj).wardenPathFallback);
            return obj3;
        }

        Vec3 obj4 = ((LocalPlayer)obj2).position();
        Object obj5 = ((AutoWardenController)obj).state435;
        Object obj6;
        if (obj5 == null) {
            obj6 = ((AutoWardenController)obj).state434;
        } else {
            obj6 = ((AutoWardenController)obj).state435;
        }

        if (evalCheck28(obj, obj2, obj6)) {
            WardenPathFallback.pauseImpl(((AutoWardenController)obj).wardenPathFallback);
            if (!WardenSupplyController.activeImpl(((AutoWardenController)obj).supplyController)
                && !WardenExitController.collectingImpl(((AutoWardenController)obj).exitController)) {
                return obj3;
            }

            double x = ((Vec3)((AutoWardenController)obj).state434).x;
            double y = obj4.y;
            double z = ((Vec3)((AutoWardenController)obj).state434).z;
            Vec3 vec3 = new Vec3(x, y, z);
            double d2 = Math.min(d, 0.2);
            Vec3 vec = FixedDepthRouteGeometry.cappedDelta(obj4, vec3, d2);
            double x2 = vec.x;
            double y2 = ((Vec3)obj3).y;
            double z2 = vec.z;
            return new Vec3(x2, y2, z2);
        } else {
            WardenPathFallback obj7 = ((AutoWardenController)obj).wardenPathFallback;
            Object obj8 = ((AutoWardenController)obj).state434;
            Object obj9 = ((AutoWardenController)obj).state435;
            Object obj10;
            if (obj9 == null) {
                obj10 = ((AutoWardenController)obj).state434;
            } else {
                obj10 = ((AutoWardenController)obj).state435;
            }

            boolean obj11 = ((AutoWardenController)obj).enabled297;
            boolean flag = ((AutoWardenController)obj).enabled298;
            Object obj12 = WardenPathFallback.aimImpl(obj7, obj2, obj8, obj10, obj11, flag);
            double speedResult = WardenPathFallback.speedImpl(((AutoWardenController)obj).wardenPathFallback, d);
            return FixedDepthRouteGeometry.cappedDelta(obj4, (Vec3)obj12, speedResult);
        }
    }

    public static void execStep450(Object obj, Object obj2) {
        Locale root = Locale.ROOT;
        String str = ((String)obj2).toLowerCase(root);
        if (((AutoWardenController)obj).enabled304 && ((AutoWardenController)obj).enabled305) {
            if (((String)obj2).contains("Телепортирование к")) {
                MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer30);
                MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer29);
                ((AutoWardenController)obj).enabled312 = true;
                ((AutoWardenController)obj).enabled311 = true;
            } else if (str.contains("отменен")) {
                ((AutoWardenController)obj).enabled311 = false;
                ((AutoWardenController)obj).enabled312 = false;
            } else if (((String)obj2).contains("Телепортация!")) {
                MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer29);
                ((AutoWardenController)obj).enabled311 = true;
            }
        } else {
            AutoWardenController.ServiceTask obj3 = ((AutoWardenController)obj).serviceTask;
            AutoWardenController.ServiceTask none = AutoWardenController.ServiceTask.none;
            if (obj3 != none && !((AutoWardenController)obj).enabled300 && ((AutoWardenController)obj).enabled301) {
                if (!str.contains("телепортирование") && !str.contains("телепортирован")) {
                    if (str.contains("отменен")) {
                        ((AutoWardenController)obj).enabled302 = false;
                        ((AutoWardenController)obj).enabled303 = false;
                    } else if (str.contains("телепортация")) {
                        MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer33);
                        ((AutoWardenController)obj).enabled302 = true;
                        return;
                    }

                    return;
                }

                MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer34);
                MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer33);
                ((AutoWardenController)obj).enabled303 = true;
                ((AutoWardenController)obj).enabled302 = true;
            }
        }
    }

    public static void execStep59(Object obj) {
        WardenChestLooter chestLooter = ((AutoWardenController)obj).chestLooter;
        Minecraft minecraft = Minecraft.getInstance();
        WardenChestLooter.cancelImpl(chestLooter, minecraft);
        ClientPacketDelayBuffer.resetImpl(ClientPacketDelayBuffer.INSTANCE);
        if (((AutoWardenController)obj).count924 >= 0) {
            ((AutoWardenController)obj).enabled314 = true;
            Minecraft minecraft2 = Minecraft.getInstance();
            evalCheck344(obj, minecraft2);
        }

        WardenRouteSelector.clearSelectionImpl(((AutoWardenController)obj).routeSelector);
        WardenSupplyController supplyController = ((AutoWardenController)obj).supplyController;
        Minecraft minecraft3 = Minecraft.getInstance();
        WardenSupplyController.cancelImpl(supplyController, minecraft3);
        TickTaskScheduler.resetImpl(((AutoWardenController)obj).tickTaskScheduler1);
        WardenPathFallback.resetImpl(((AutoWardenController)obj).wardenPathFallback);
        ((AutoWardenController)obj).entries100.clear();
        ((AutoWardenController)obj).enabled294 = false;
        ((AutoWardenController)obj).state434 = null;
        ((AutoWardenController)obj).state435 = null;
        ((AutoWardenController)obj).state436 = null;
        ((AutoWardenController)obj).state437 = null;
        ((AutoWardenController)obj).state432 = null;
        BotAimController.resetImpl(((AutoWardenController)obj).botAimController3);
        RotationController.release(obj);
    }

    public static void execStep468(Object obj, Object obj2) {
        execStep59(obj);
        ((AutoWardenController)obj).enabled313 = false;
        ((AutoWardenController)obj).state441 = null;
        boolean mayfly = ((Minecraft)obj2).player.getAbilities().mayfly;
        ((AutoWardenController)obj).enabled293 = mayfly;
        if (((AutoWardenController)obj).enabled300) {
            ((AutoWardenController)obj).enabled300 = false;
            execStep667(obj);
        }
    }

    public static int runStep92(Object obj, Object obj2) {
        Integer obj3 = ((AutoWardenController)obj).count926;
        if (!((List)obj2).contains(obj3)) {
            int obj4 = AnarchyServerContext.anarchy();
            Integer i = obj4;
            if (!((List)obj2).contains(i)) {
                Object first = ((List)obj2).getFirst();
                obj4 = (Integer)first;
            }

            ((AutoWardenController)obj).count926 = obj4;
        }

        return ((AutoWardenController)obj).count926;
    }

    public static boolean runStep275(Object obj, Object obj2, int i) {
        if (((AutoWardenController)obj).count925 <= 0) {
            return false;
        }

        if (i >= 0) {
            int obj3 = ((AutoWardenController)obj).count925;
            if (i != obj3) {
                return false;
            }
        }

        Vec3 vec3 = new Vec3(0.5, 90.0, 0.5);
        if (((Vec3)obj2).equals(vec3)) {
            return false;
        }

        if (((AutoWardenController)obj).enabled304 && ((AutoWardenController)obj).enabled305) {
            ((AutoWardenController)obj).state442 = obj2;
            MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer26);
            return true;
        }

        AutoWardenController.ServiceTask obj4 = ((AutoWardenController)obj).serviceTask;
        AutoWardenController.ServiceTask none = AutoWardenController.ServiceTask.none;
        if (obj4 == none) {
            return false;
        }

        if (((AutoWardenController)obj).enabled300) {
            return false;
        }

        if (!((AutoWardenController)obj).enabled301) {
            return false;
        }

        ((AutoWardenController)obj).state439 = obj2;
        MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer26);
        return true;
    }

    public static void execStep457(Object obj, Object obj2) {
        boolean obj7;
        label70: {
            if (((Minecraft)obj2).player != null && ((AutoWardenController)obj).state434 != null) {
                Vec3 obj3 = ((Minecraft)obj2).player.position();
                Object obj4 = ((AutoWardenController)obj).state435;
                Object obj5;
                if (obj4 == null) {
                    obj5 = ((AutoWardenController)obj).state434;
                } else {
                    obj5 = ((AutoWardenController)obj).state435;
                }

                double obj6 = obj3.distanceToSqr((Vec3)obj5);
                int i = obj6 != 4.0 ? (!Double.isNaN(obj6) && !Double.isNaN(4.0) ? Double.compare(obj6, 4.0) : 1) : 0;
                if (i < 0) {
                    obj7 = true;
                    break label70;
                }
            }

            obj7 = false;
        }

        boolean obj9;
        label56: {
            if (((AutoWardenController)obj).state436 != null && ((AutoWardenController)obj).state437 == null) {
                WardenRouteSelector routeSelector = ((AutoWardenController)obj).routeSelector;
                Object obj8 = ((AutoWardenController)obj).state436;
                if (WardenRouteSelector.runStep162(routeSelector, obj8)) {
                    obj9 = true;
                    break label56;
                }
            }

            obj9 = false;
        }

        if (((AutoWardenController)obj).state436 != null) {
            LocalPlayer player = ((Minecraft)obj2).player;
            if (player != null
                && (obj9 || ((AutoWardenController)obj).state437 != null && obj7)
                && !WardenChestLooter.activeImpl(((AutoWardenController)obj).chestLooter)
                && TickTaskScheduler.isEmptyImpl(((AutoWardenController)obj).tickTaskScheduler1)
                && !WardenSupplyController.runStep89(((AutoWardenController)obj).supplyController)) {
                BotAimController obj10 = ((AutoWardenController)obj).botAimController3;
                Object obj11 = ((AutoWardenController)obj).state437;
                Object obj12;
                if (obj11 == null) {
                    obj12 = ((AutoWardenController)obj).state436;
                } else {
                    obj12 = ((AutoWardenController)obj).state437;
                }

                BotAimController.targetImpl(obj10, obj2, obj12);
                return;
            }
        }

        BotAimController.pauseImpl(((AutoWardenController)obj).botAimController3);
    }

    public static void execStep37(Object obj, boolean flag) {
        boolean obj2 = flag;
        Abilities abilities = ((LocalPlayer)obj).getAbilities();
        if (!abilities.mayfly) {
            abilities.mayfly = true;
        }

        if (!abilities.flying) {
            if (obj2 && ((LocalPlayer)obj).onGround()) {
                ((LocalPlayer)obj).jumpFromGround();
            }

            abilities.flying = true;
            ((LocalPlayer)obj).onUpdateAbilities();
        }

        ((LocalPlayer)obj).resetFallDistance();
    }

    public static void execStep49(Object obj) {
        Object obj2 = obj;
        AbstractContainerMenu containerMenu = ((LocalPlayer)obj).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)obj).inventoryMenu;
        if (containerMenu == inventoryMenu) {
            for (int i = 36; i < 45; i++) {
                ItemStack item = ((LocalPlayer)obj2).inventoryMenu.getSlot(i).getItem();
                if (!item.isEmpty()) {
                    DataComponentType equippable = DataComponents.EQUIPPABLE;
                    if (!item.has(equippable)) {
                        int stateId = ((LocalPlayer)obj2).inventoryMenu.getStateId();
                        ContainerInput quickMove = ContainerInput.QUICK_MOVE;
                        ContainerClickPackets.sendClickWithState((LocalPlayer)obj2, 0, stateId, i, 0, quickMove);
                    }
                }
            }
        }
    }

    public static Object resolveObject38(Object obj, Object obj2) {
        BlockState blockState = ((Minecraft)obj).level.getBlockState((BlockPos)obj2);
        ClientLevel level = ((Minecraft)obj).level;
        VoxelShape shape = blockState.getShape(level, (BlockPos)obj2);
        if (shape.isEmpty()) {
            return null;
        }

        AABB obj3 = shape.bounds().move((BlockPos)obj2).deflate(0.1);
        Vec3 eyePosition = ((Minecraft)obj).player.getEyePosition();
        return InteractionPositionCandidates.closestPoint(obj3, eyePosition);
    }

    public static boolean evalCheck28(Object obj, Object obj2, Object obj3) {
        boolean obj4 = ((AutoWardenController)obj).enabled306;
        return obj4 && obj3 != null;
    }

    public static Object resolveObject64(Object obj, Object obj2) {
        Object obj3 = obj;
        MutableBlockPos mutableBlockPos = ((LocalPlayer)obj2).blockPosition().mutable();

        for (int i = 0; i < 64; i++) {
            int y = mutableBlockPos.getY();
            int minY = ((Minecraft)obj3).level.getMinY();
            if (y <= minY) {
                break;
            }

            mutableBlockPos.move(0, -1, 0);
            BlockState blockState = ((Minecraft)obj3).level.getBlockState(mutableBlockPos);
            ClientLevel level = ((Minecraft)obj3).level;
            VoxelShape collisionShape = blockState.getCollisionShape(level, mutableBlockPos);
            if (!collisionShape.isEmpty()) {
                double x = ((LocalPlayer)obj2).getX();
                double y2 = mutableBlockPos.getY();
                Axis y3 = Axis.Y;
                double d = collisionShape.max(y3);
                double d2 = y2 + d;
                double z = ((LocalPlayer)obj2).getZ();
                return new Vec3(x, d2, z);
            }
        }

        return ((LocalPlayer)obj2).position();
    }

    public static void execStep178(Object obj, Object obj2, int i, Object obj3) {
        Object positionResult = WardenHome.positionImpl(obj3);
        double d = ((Minecraft)obj2).player.distanceToSqr((Vec3)positionResult);
        LocalPlayer player = ((Minecraft)obj2).player;
        boolean flag = evalCheck28(obj, player, positionResult);
        double d2;
        if (flag) {
            d2 = 4.0;
        } else {
            d2 = 1.0;
        }

        int obj4 = d != d2 ? (!Double.isNaN(d) && !Double.isNaN(d2) ? Double.compare(d, d2) : -1) : 0;
        if (obj4 > 0) {
            execStep320(obj, obj2, positionResult);
            ((AutoWardenController)obj).label386 = "Возврат с добычей на точку";
        } else {
            WardenHomeDiscovery.cancelImpl(((AutoWardenController)obj).homeDiscovery);
            WardenAnarchySwitcher.cancelImpl(((AutoWardenController)obj).anarchySwitcher);
            WardenExitController.execStep68(((AutoWardenController)obj).exitController, i, positionResult);
            Vec3 vec = ((Minecraft)obj2).player.position();
            ((AutoWardenController)obj).state434 = vec;
            LocalPlayer player2 = ((Minecraft)obj2).player;
            float yawResult = LookRotation.yawImpl(RotationController.resolveObject174(player2));
            RotationController.update174(player2, yawResult, 90.0F, 3);
            TickTaskScheduler tickTaskScheduler = ((AutoWardenController)obj).tickTaskScheduler1;
            Runnable task = resolveRunnable25((AutoWardenController)obj, (Minecraft)obj2, player2);
            TickTaskScheduler.enqueueAfterImpl(tickTaskScheduler, task, 0);
            ((AutoWardenController)obj).label386 = "Оставляю ресурсы на точке и выхожу через /hub";
        }
    }

    public static void execStep222(Object obj, Object obj2) {
        Object obj3 = obj2;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        ItemStack itemBySlot = ((LocalPlayer)obj2).getItemBySlot(chest);
        Item elytra = Items.ELYTRA;
        if (!itemBySlot.is(elytra)) {
            for (int i = 9; i < 45; i++) {
                ItemStack item = ((LocalPlayer)obj3).inventoryMenu.getSlot(i).getItem();
                Item elytra2 = Items.ELYTRA;
                if (item.is(elytra2) && !item.nextDamageWillBreak()) {
                    Runnable obj4 = resolveRunnable78((Minecraft)obj, i, (LocalPlayer)obj3);
                    InventoryTransactions.run((Minecraft)obj, obj4);
                    return;
                }
            }
        }
    }

    public static void execStep240(Object obj) {
        AutoWardenController.ServiceTask supply = AutoWardenController.ServiceTask.supply;
        ((AutoWardenController)obj).serviceTask = supply;
        ((AutoWardenController)obj).enabled300 = false;
        execStep667(obj);
        MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer32);
        WardenHomeDiscovery.cancelImpl(((AutoWardenController)obj).homeDiscovery);
    }

    public static void execStep432(Object obj, Object obj2, Object obj3, Object obj4) {
        WardenSupplyController supplyController = ((AutoWardenController)obj).supplyController;
        boolean flag = ((AutoWardenController)obj).enabled293;
        WardenSupplyController.execStep281(supplyController, obj2, obj3, obj4, flag);
        Object obj5 = WardenSupplyController.resolveObject141(((AutoWardenController)obj).supplyController);
        ((AutoWardenController)obj).state434 = obj5;
        Object statusResult = WardenSupplyController.statusImpl(((AutoWardenController)obj).supplyController);
        ((AutoWardenController)obj).label386 = (String)statusResult;
        Object targetResult = WardenSupplyController.targetImpl(((AutoWardenController)obj).supplyController);
        if (targetResult != null) {
            Vec3 obj6 = Vec3.atCenterOf(((BlockPos)targetResult).above());
            ((AutoWardenController)obj).state436 = obj6;
            Object obj7 = resolveObject38(obj2, targetResult);
            ((AutoWardenController)obj).state437 = obj7;
        }

        Object obj8 = WardenSupplyController.resolveObject185(((AutoWardenController)obj).supplyController);
        if (obj8 != null) {
            Object obj9 = resolveObject38(obj2, obj8);
            if (obj9 != null) {
                LookRotation obj10 = LookRotation.between(((Minecraft)obj2).player.getEyePosition(), (Vec3)obj9);
                double d = calcScalar125(obj2);
                execStep503(obj, obj2, obj10, 2);
                TickTaskScheduler tickTaskScheduler = ((AutoWardenController)obj).tickTaskScheduler1;
                Runnable task = resolveRunnable172((AutoWardenController)obj, (Minecraft)obj2, obj10, (BlockPos)obj8, d);
                TickTaskScheduler.enqueueAfterImpl(tickTaskScheduler, task, 0);
            }
        }

        if (WardenSupplyController.completeImpl(((AutoWardenController)obj).supplyController)) {
            WardenSupplyController.Mode deposit = WardenSupplyController.Mode.deposit;
            boolean flag2;
            if (obj4 == deposit && WardenSupplyController.runStep248(((AutoWardenController)obj).supplyController)) {
                flag2 = true;
            } else {
                flag2 = false;
            }

            WardenSupplyController.cancelImpl(((AutoWardenController)obj).supplyController, obj2);
            if (flag2) {
                execStep240(obj);
                int supply_anarchyResult = WardenRouteConfig.supply_anarchyImpl(obj3);
                String str = ("Ресурсы закончились, переход на анархию снабжения " + supply_anarchyResult);
                ((AutoWardenController)obj).label386 = str;
            } else {
                AutoWardenController.ServiceTask none = AutoWardenController.ServiceTask.none;
                ((AutoWardenController)obj).serviceTask = none;
                ((AutoWardenController)obj).enabled300 = false;
                execStep667(obj);
                ((AutoWardenController)obj).enabled309 = true;
                execStep652(obj);
                WardenSupplyController.Mode supply = WardenSupplyController.Mode.supply;
                String str2;
                if (obj4 == supply) {
                    int anarchyResult = WardenRouteConfig.anarchyImpl(obj3);
                    str2 = ("Снабжение получено, возврат на анархию " + anarchyResult);
                } else {
                    str2 = "Добыча сложена, возврат на варден";
                }

                ((AutoWardenController)obj).label386 = str2;
            }
        }
    }

    public static void execStep503(Object obj, Object obj2, Object obj3, int i) {
        Object obj4 = RotationController.resolveObject174(((Minecraft)obj2).player);
        Object obj5 = ((Minecraft)obj2).options.sensitivity().get();
        double d = (Double)obj5;
        Object quantizedResult = LookRotation.quantizedImpl(obj3, obj4, d);
        LocalPlayer player = ((Minecraft)obj2).player;
        float yawResult = LookRotation.yawImpl(quantizedResult);
        float pitchResult = LookRotation.pitchImpl(quantizedResult);
        RotationController.setOwnedRotation(obj, player, yawResult, pitchResult, i);
    }

    public static void execStep652(Object obj) {
        ((AutoWardenController)obj).enabled304 = true;
        execStep742(obj);
        WardenHomeDiscovery.cancelImpl(((AutoWardenController)obj).homeDiscovery);
    }

    public static void execStep667(Object obj) {
        ((AutoWardenController)obj).enabled301 = false;
        ((AutoWardenController)obj).enabled302 = false;
        ((AutoWardenController)obj).enabled303 = false;
        ((AutoWardenController)obj).state438 = null;
        ((AutoWardenController)obj).state439 = null;
    }

    public static void execStep723(Object obj, Object obj2, Object obj3, int i) {
        int anarchyResult = WardenRouteConfig.anarchyImpl(obj3);
        if (i != anarchyResult) {
            execStep742(obj);
            WardenAnarchySwitcher anarchySwitcher = ((AutoWardenController)obj).anarchySwitcher;
            int anarchyResult2 = WardenRouteConfig.anarchyImpl(obj3);
            WardenAnarchySwitcher.requestImpl(anarchySwitcher, anarchyResult2);
            int anarchyResult3 = WardenRouteConfig.anarchyImpl(obj3);
            String str = ("Возвращаюсь на анархию " + anarchyResult3);
            ((AutoWardenController)obj).label386 = str;
        } else {
            label90: {
                if (((AutoWardenController)obj).enabled305
                    && ((AutoWardenController)obj).state442 != null
                    && MillisTimer.hasElapsedImpl(((AutoWardenController)obj).millisTimer26, 50L)) {
                    if (((AutoWardenController)obj).enabled312) {
                        long timestampMillisResult = MillisTimer.timestampMillisImpl(((AutoWardenController)obj).millisTimer26);
                        long timestampMillisResult2 = MillisTimer.timestampMillisImpl(((AutoWardenController)obj).millisTimer30);
                        if (Long.compare(Math.abs(timestampMillisResult - timestampMillisResult2), 1500L) <= 0) {
                            break label90;
                        }
                    }

                    AABB obj4 = ((AutoWardenController)obj).worldState.aABB1;
                    Object obj5 = ((AutoWardenController)obj).state442;
                    if (obj4.contains((Vec3)obj5)) {
                        break label90;
                    }
                }

                if (!((AutoWardenController)obj).enabled308
                    && !((AutoWardenController)obj).enabled309
                    && !((AutoWardenController)obj).enabled305
                    && !WardenExitController.runStep14(((AutoWardenController)obj).exitController)
                    && MillisTimer.hasElapsedImpl(((AutoWardenController)obj).anarchySwitcher.millisTimer58, 100L)) {
                    AABB obj7 = ((AutoWardenController)obj).worldState.aABB1;
                    AABB boundingBox = ((Minecraft)obj2).player.getBoundingBox();
                    if (obj7.intersects(boundingBox)) {
                        Stream obj8 = ((List)WardenWorldState.homesImpl(((AutoWardenController)obj).worldState, i)).stream();
                        Predicate pred = resolvePredicate204((WardenRouteConfig)obj3);
                        if (obj8.anyMatch(pred)) {
                            ((AutoWardenController)obj).enabled304 = false;
                            execStep742(obj);
                            MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer23);
                            WardenRouteSelector.clearSelectionImpl(((AutoWardenController)obj).routeSelector);
                            ((AutoWardenController)obj).label386 = "Уже в регионе Warden, /home не нужен";
                            return;
                        }
                    }
                }

                if (((AutoWardenController)obj).enabled305 && ((AutoWardenController)obj).enabled311 && MillisTimer.hasElapsedImpl(((AutoWardenController)obj).millisTimer29, 12000L)) {
                    ((AutoWardenController)obj).enabled311 = false;
                    ((AutoWardenController)obj).enabled312 = false;
                }

                boolean elapsed = MillisTimer.hasElapsedImpl(((AutoWardenController)obj).anarchySwitcher.millisTimer58, 100L);
                if (elapsed
                    && (
                        !((AutoWardenController)obj).enabled305
                            || !((AutoWardenController)obj).enabled311 && MillisTimer.hasElapsedImpl(((AutoWardenController)obj).millisTimer28, 900L)
                    )) {
                    if (!((AutoWardenController)obj).enabled305) {
                        MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer25);
                    }

                    Object warden_homeResult = WardenRouteConfig.warden_homeImpl(obj3);
                    String str2 = ("home " + warden_homeResult);
                    WardenCommandSender.send((Minecraft)obj2, str2);
                    ((AutoWardenController)obj).enabled305 = true;
                    ((AutoWardenController)obj).state442 = null;
                    MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer28);
                }

                if (((AutoWardenController)obj).enabled305 && MillisTimer.hasElapsedImpl(((AutoWardenController)obj).millisTimer25, 45000L)) {
                    Consumer onMessage = ((AutoWardenController)obj).onMessage;
                    Object warden_homeResult2 = WardenRouteConfig.warden_homeImpl(obj3);
                    String str3 = ("Сервер не подтвердил /home " + warden_homeResult2);
                    onMessage.accept(str3);
                    return;
                }

                Object warden_homeResult3 = WardenRouteConfig.warden_homeImpl(obj3);
                String str4 = ("Возвращаюсь через /home " + warden_homeResult3);
                ((AutoWardenController)obj).label386 = str4;
                return;
            }

            WardenWorldState worldState = ((AutoWardenController)obj).worldState;
            Object warden_homeResult4 = WardenRouteConfig.warden_homeImpl(obj3);
            Object obj6 = ((AutoWardenController)obj).state442;
            MillisTimer millisTimer = new MillisTimer();
            WardenHome wardenHome = new WardenHome((String)warden_homeResult4, (Vec3)obj6, i, millisTimer);
            WardenWorldState.register_homeImpl(worldState, wardenHome);
            ((AutoWardenController)obj).enabled304 = false;
            ((AutoWardenController)obj).enabled308 = false;
            ((AutoWardenController)obj).enabled309 = false;
            execStep742(obj);
            MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer23);
            WardenRouteSelector.clearSelectionImpl(((AutoWardenController)obj).routeSelector);
            if (!((AutoWardenController)obj).enabled310) {
                ((AutoWardenController)obj).enabled310 = true;
                WardenCommandSender.send((Minecraft)obj2, "modifiers");
            }

            if (WardenExitController.runStep14(((AutoWardenController)obj).exitController)) {
                WardenExitController.execStep771(((AutoWardenController)obj).exitController);
            }

            ((AutoWardenController)obj).label386 = "Возврат на точку подтверждён";
        }
    }

    public static void execStep742(Object obj) {
        ((AutoWardenController)obj).enabled305 = false;
        ((AutoWardenController)obj).enabled311 = false;
        ((AutoWardenController)obj).enabled312 = false;
        ((AutoWardenController)obj).state442 = null;
    }

    public static boolean evalCheck344(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        if (((AutoWardenController)obj).count924 >= 0 && player != null) {
            Object obj3 = ((AutoWardenController)obj).state440;
            if (player == obj3 && player.isAlive()) {
                EquipmentSlot chest = EquipmentSlot.CHEST;
                if (!player.getItemBySlot(chest).isEmpty()) {
                    EquipmentSlot chest2 = EquipmentSlot.CHEST;
                    ItemStack itemBySlot = player.getItemBySlot(chest2);
                    Item elytra = Items.ELYTRA;
                    if (!itemBySlot.is(elytra)) {
                        return false;
                    }

                    ((AutoWardenController)obj).count924 = -1;
                    ((AutoWardenController)obj).state440 = null;
                    ((AutoWardenController)obj).enabled314 = false;
                    return true;
                }

                int obj4 = ((AutoWardenController)obj).count924;
                ItemStack item = player.inventoryMenu.getSlot(obj4).getItem();
                Item elytra2 = Items.ELYTRA;
                if (!item.is(elytra2)) {
                    return false;
                }

                Runnable obj5 = resolveRunnable10((Minecraft)obj2, obj4);
                if (!InventoryTransactions.run((Minecraft)obj2, obj5)) {
                    return false;
                }

                ((AutoWardenController)obj).count924 = -1;
                ((AutoWardenController)obj).state440 = null;
                ((AutoWardenController)obj).enabled314 = false;
                return true;
            }
        }

        ((AutoWardenController)obj).count924 = -1;
        ((AutoWardenController)obj).state440 = null;
        ((AutoWardenController)obj).enabled314 = false;
        return false;
    }

    public static void execStep796(Object obj) {
        AutoWardenController.ServiceTask deposit = AutoWardenController.ServiceTask.deposit;
        ((AutoWardenController)obj).serviceTask = deposit;
        ((AutoWardenController)obj).enabled300 = false;
        execStep667(obj);
        MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer32);
        WardenHomeDiscovery.cancelImpl(((AutoWardenController)obj).homeDiscovery);
    }

    public static double calcScalar125(Object obj) {
        double obj2 = ((Minecraft)obj).player.blockInteractionRange();
        return Math.min(4.5, obj2);
    }

    public static void execStep858(Object obj, Object obj2, int i, int i2) {
        if (i2 != i) {
            execStep177(obj, i);
        } else {
            Object obj3 = ((AutoWardenController)obj).state432;
            Entry entry;
            if (obj3 == null) {
                entry = null;
            } else {
                Object obj4 = resolveObject472(obj, i2);
                Predicate pred = resolvePredicate224((AutoWardenController)obj, i2);
                Object obj5 = ((Stream)obj4).filter(pred).findFirst().orElse(null);
                entry = (Entry)obj5;
            }

            Entry obj6;
            obj6 = null;
            label119:
            if (entry != null) {
                Object obj7 = entry.getValue();
                float secondsUntilOpeningResult = WardenChestState.secondsUntilOpeningImpl((WardenChestState)obj7);
                Object obj8 = resolveObject472(obj, i2);
                Predicate pred2 = resolvePredicate119(entry, secondsUntilOpeningResult);
                boolean flag = ((Stream)obj8).anyMatch(pred2);
                int i3 = secondsUntilOpeningResult != 8.0F
                    ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(8.0F) ? Float.compare(secondsUntilOpeningResult, 8.0F) : 1)
                    : 0;
                if (i3 >= 0) {
                    int obj9 = secondsUntilOpeningResult != 45.0F
                        ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(45.0F) ? Float.compare(secondsUntilOpeningResult, 45.0F) : 1)
                        : 0;
                    if (obj9 >= 0 || flag) {
                        break label119;
                    }
                }

                obj6 = entry;
            }

            if (obj6 == null) {
                ((AutoWardenController)obj).state432 = null;
                Vec3 vec = ((Minecraft)obj2).player.position();
                double d = ((AutoWardenController)obj).coord213 * 20.0;
                double d2 = Math.max(0.1, d);
                Object obj10 = resolveObject472(obj, i2);
                Predicate pred3 = resolvePredicate104();
                Stream stream = ((Stream)obj10).filter(pred3);
                Comparator comparator = Comparator.comparingDouble(resolveToDoubleFunction14(vec, d2));
                Object obj11 = stream.min(comparator).orElse(null);
                obj6 = (Entry)obj11;
            }

            int obj12 = ((AutoWardenController)obj).count924;
            label111:
            if (obj12 >= 0) {
                if (obj6 != null && ((AutoWardenController)obj).state432 != null) {
                    Object obj13 = ((AutoWardenController)obj).state432;
                    Object key = obj6.getKey();
                    Vec3 vec2 = (Vec3)key;
                    if (WardenApproachSession.matchesImpl(obj13, vec2, i2)) {
                        break label111;
                    }
                }

                if (!evalCheck344(obj, obj2)) {
                    ((AutoWardenController)obj).enabled314 = true;
                    ((AutoWardenController)obj).label386 = "Надеваю элитры после осмотра сундука";
                    return;
                }
            }

            if (obj6 != null) {
                WardenRouteSelector.clearSelectionImpl(((AutoWardenController)obj).routeSelector);
                execStep139(obj, obj2, obj6);
            } else {
                AABB obj14 = ((AutoWardenController)obj).worldState.aABB1;
                AABB boundingBox = ((Minecraft)obj2).player.getBoundingBox();
                if (!obj14.intersects(boundingBox)) {
                    ((AutoWardenController)obj).label386 = "Подойди к региону Warden";
                } else {
                    if (WardenRouteSelector.completedCyclesImpl(((AutoWardenController)obj).routeSelector, i2) > 0) {
                        Set obj15 = ((AutoWardenController)obj).tracked27;
                        Integer i4 = i2;
                        obj15.add(i4);
                        Object obj16 = resolveObject472(obj, i2);
                        Predicate pred4 = resolvePredicate100();
                        Stream stream2 = ((Stream)obj16).filter(pred4);
                        ToDoubleFunction toDoubleFunction = resolveToDoubleFunction8();
                        OptionalDouble optionalDouble = stream2.mapToDouble(toDoubleFunction).min();
                        double maxValue = Float.MAX_VALUE;
                        float f = (float)optionalDouble.orElse(maxValue);
                        if (runStep196(obj, i2, f, true)) {
                            return;
                        }
                    }

                    WardenRouteSelector routeSelector = ((AutoWardenController)obj).routeSelector;
                    WardenWorldState worldState = ((AutoWardenController)obj).worldState;
                    Vec3 vec4 = ((Minecraft)obj2).player.position();
                    Object nextResult = WardenRouteSelector.nextImpl(routeSelector, worldState, i2, vec4);
                    if (nextResult != null) {
                        Object chestResult = WardenChestRoute.chestImpl(nextResult);
                        ((AutoWardenController)obj).state436 = chestResult;
                        Object aimPositionResult = WardenRouteSelector.aimPositionImpl(((AutoWardenController)obj).routeSelector);
                        execStep320(obj, obj2, aimPositionResult);
                        int visitedCountResult = WardenRouteSelector.visitedCountImpl(((AutoWardenController)obj).routeSelector, i2);
                        int i5 = WardenChestRoutes.ROUTES.size();
                        String str = ("Обход Warden: " + visitedCountResult + "/" + i5);
                        ((AutoWardenController)obj).label386 = str;
                    } else {
                        Object obj17 = resolveObject472(obj, i2);
                        Predicate pred5 = resolvePredicate217();
                        Stream stream3 = ((Stream)obj17).filter(pred5);
                        Comparator comparator2 = Comparator.comparingDouble(resolveToDoubleFunction9());
                        Object obj18 = stream3.min(comparator2).orElse(null);
                        Entry entry2 = (Entry)obj18;
                        Set set = ((AutoWardenController)obj).tracked27;
                        Integer i6 = i2;
                        set.add(i6);
                        float f2;
                        if (entry2 == null) {
                            f2 = Float.MAX_VALUE;
                        } else {
                            Object obj19 = entry2.getValue();
                            f2 = WardenChestState.secondsUntilOpeningImpl((WardenChestState)obj19);
                        }

                        if (!evalCheck67(obj, i2, f2)) {
                            if (entry2 != null) {
                                Object key2 = entry2.getKey();
                                Vec3 vec5 = (Vec3)key2;
                                ((AutoWardenController)obj).state436 = vec5;
                                Object key3 = entry2.getKey();
                                WardenChestRoute wardenChestRoute = WardenChestRoutes.find((Vec3)key3);
                                Vec3 vec6;
                                if (wardenChestRoute != null) {
                                    double x = ((Vec3)WardenChestRoute.approachImpl(wardenChestRoute)).x;
                                    double d3 = -25.0;
                                    double z = ((Vec3)WardenChestRoute.approachImpl(wardenChestRoute)).z;
                                    vec6 = new Vec3(x, d3, z);
                                } else {
                                    double x2 = ((Minecraft)obj2).player.getX();
                                    double d4 = -25.0;
                                    double z2 = ((Minecraft)obj2).player.getZ();
                                    vec6 = new Vec3(x2, d4, z2);
                                }

                                double obj20 = ((Minecraft)obj2).player.position().distanceToSqr(vec6);
                                int i7 = obj20 != 1.0 ? (!Double.isNaN(obj20) && !Double.isNaN(1.0) ? Double.compare(obj20, 1.0) : -1) : 0;
                                if (i7 > 0) {
                                    execStep320(obj, obj2, vec6);
                                } else {
                                    Vec3 obj21 = ((Minecraft)obj2).player.position();
                                    ((AutoWardenController)obj).state434 = obj21;
                                }

                                Object obj22 = entry2.getValue();
                                int i8 = (int)Math.ceil(WardenChestState.secondsUntilOpeningImpl((WardenChestState)obj22));
                                String str2 = ("До открытия сундука: " + i8 + " с");
                                ((AutoWardenController)obj).label386 = str2;
                            } else {
                                double y = ((Minecraft)obj2).player.getY();
                                double d5 = -26.0;
                                int i9 = y != d5 ? (!Double.isNaN(y) && !Double.isNaN(d5) ? Double.compare(y, d5) : 1) : 0;
                                if (i9 < 0) {
                                    double x3 = ((Minecraft)obj2).player.getX();
                                    double d6 = -25.0;
                                    double z3 = ((Minecraft)obj2).player.getZ();
                                    Vec3 vec3 = new Vec3(x3, d6, z3);
                                    execStep320(obj, obj2, vec3);
                                }

                                ((AutoWardenController)obj).label386 = "Круг завершён, обновляю таймеры";
                            }
                        }
                    }
                }
            }
        }
    }

    public static void execStep903(Object obj, Object obj2, Object obj3) {
        label93: {
            if (((AutoWardenController)obj).enabled301 && ((AutoWardenController)obj).state439 != null && MillisTimer.hasElapsedImpl(((AutoWardenController)obj).millisTimer26, 50L)) {
                if (((AutoWardenController)obj).enabled303) {
                    long timestampMillisResult = MillisTimer.timestampMillisImpl(((AutoWardenController)obj).millisTimer26);
                    long timestampMillisResult2 = MillisTimer.timestampMillisImpl(((AutoWardenController)obj).millisTimer34);
                    if (Long.compare(Math.abs(timestampMillisResult - timestampMillisResult2), 1500L) <= 0) {
                        break label93;
                    }
                }

                if (((AutoWardenController)obj).state438 != null) {
                    Object obj4 = ((AutoWardenController)obj).state439;
                    Object obj5 = ((AutoWardenController)obj).state438;
                    double d = ((Vec3)obj4).distanceToSqr((Vec3)obj5);
                    int i = d != 16.0 ? (!Double.isNaN(d) && !Double.isNaN(16.0) ? Double.compare(d, 16.0) : -1) : 0;
                    if (i > 0) {
                        break label93;
                    }
                }

                AABB obj6 = ((AutoWardenController)obj).worldState.aABB1;
                AABB boundingBox = ((Minecraft)obj2).player.getBoundingBox();
                if (!obj6.intersects(boundingBox) && evalCheck98(obj2, obj3)) {
                    break label93;
                }
            }

            if (((AutoWardenController)obj).enabled301 && ((AutoWardenController)obj).enabled302 && MillisTimer.hasElapsedImpl(((AutoWardenController)obj).millisTimer33, 12000L)) {
                ((AutoWardenController)obj).enabled302 = false;
                ((AutoWardenController)obj).enabled303 = false;
            }

            boolean elapsed = MillisTimer.hasElapsedImpl(((AutoWardenController)obj).anarchySwitcher.millisTimer58, 100L);
            if (elapsed
                && (
                    !((AutoWardenController)obj).enabled301 && MillisTimer.hasElapsedImpl(((AutoWardenController)obj).millisTimer32, 100L)
                        || ((AutoWardenController)obj).enabled301
                            && !((AutoWardenController)obj).enabled302
                            && MillisTimer.hasElapsedImpl(((AutoWardenController)obj).millisTimer32, 5500L)
                )) {
                if (!((AutoWardenController)obj).enabled301) {
                    MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer31);
                    Vec3 vec = ((Minecraft)obj2).player.position();
                    ((AutoWardenController)obj).state438 = vec;
                }

                Object storage_clan_homeResult = WardenRouteConfig.storage_clan_homeImpl(obj3);
                String str = ("clan home " + storage_clan_homeResult);
                WardenCommandSender.send((Minecraft)obj2, str);
                ((AutoWardenController)obj).enabled301 = true;
                ((AutoWardenController)obj).state439 = null;
                MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer32);
            }

            if (((AutoWardenController)obj).enabled301 && MillisTimer.hasElapsedImpl(((AutoWardenController)obj).millisTimer31, 45000L)) {
                Consumer onMessage = ((AutoWardenController)obj).onMessage;
                Object storage_clan_homeResult2 = WardenRouteConfig.storage_clan_homeImpl(obj3);
                String str2 = ("Сервер не подтвердил /clan home " + storage_clan_homeResult2);
                onMessage.accept(str2);
                return;
            }

            Object storage_clan_homeResult3 = WardenRouteConfig.storage_clan_homeImpl(obj3);
            String str3 = ("Телепорт на склад /clan home " + storage_clan_homeResult3);
            ((AutoWardenController)obj).label386 = str3;
            return;
        }

        ((AutoWardenController)obj).enabled300 = true;
        execStep667(obj);
        MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer23);
        if (!((AutoWardenController)obj).enabled310) {
            ((AutoWardenController)obj).enabled310 = true;
            WardenCommandSender.send((Minecraft)obj2, "modifiers");
        }

        ((AutoWardenController)obj).label386 = "Прибыл на клан хом склада";
    }

    public static boolean evalCheck394(Object obj, Object obj2) {
        if (((AutoWardenController)obj).count924 >= 0) {
            return false;
        }

        if (((AutoWardenController)obj).enabled314) {
            return false;
        }

        LocalPlayer player = ((Minecraft)obj2).player;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        ItemStack itemBySlot = player.getItemBySlot(chest);
        Item elytra = Items.ELYTRA;
        return itemBySlot.is(elytra) && !itemBySlot.nextDamageWillBreak()
            ? !((AutoWardenController)obj).enabled293
                && !ClientPacketDelayBuffer.isActiveImpl(ClientPacketDelayBuffer.INSTANCE)
                && MillisTimer.hasElapsedImpl(((AutoWardenController)obj).anarchySwitcher.millisTimer58, 800L)
            : true;
    }

    public static void execStep935(Object obj, Object obj2, Object obj3, double d, Object obj4) {
        LookRotation obj5 = LookRotation.between(((Minecraft)obj2).player.getEyePosition(), (Vec3)obj4);
        execStep503(obj, obj2, obj5, 2);
        TickTaskScheduler tickTaskScheduler = ((AutoWardenController)obj).tickTaskScheduler1;
        Runnable task = resolveRunnable152((AutoWardenController)obj, (Minecraft)obj2, (BlockPos)obj3, (Vec3)obj4, d);
        TickTaskScheduler.enqueueAfterImpl(tickTaskScheduler, task, 0);
    }

    public static void execStep139(Object obj, Object obj2, Object obj3) {
        LocalPlayer player = ((Minecraft)obj2).player;
        AABB box = ((AutoWardenController)obj).worldState.aABB1;
        AABB boundingBox = player.getBoundingBox();
        if (!box.intersects(boundingBox)) {
            ((AutoWardenController)obj).label386 = "Подойди к региону Warden";
        } else {
            if (((AutoWardenController)obj).state432 != null && WardenApproachSession.waitingImpl(((AutoWardenController)obj).state432)) {
                WardenPathFallback.resetProgressTimerImpl(((AutoWardenController)obj).wardenPathFallback);
            }

            if (((AutoWardenController)obj).state432 != null && WardenPathFallback.hasTimedOutImpl(((AutoWardenController)obj).wardenPathFallback)) {
                Object obj4 = ((Entry)obj3).getValue();
                WardenChestState.execStep363((WardenChestState)obj4);
                ((AutoWardenController)obj).state432 = null;
                WardenPathFallback.resetImpl(((AutoWardenController)obj).wardenPathFallback);
                ((AutoWardenController)obj).label386 = "Нет пути к сундуку, пропускаю";
                return;
            }

            Object key = ((Entry)obj3).getKey();
            WardenChestRoute wardenChestRoute = WardenChestRoutes.find((Vec3)key);
            Object key2 = ((Entry)obj3).getKey();
            Vec3 vec = (Vec3)key2;
            ((AutoWardenController)obj).state436 = vec;
            Object obj5 = ((Entry)obj3).getValue();
            double secondsUntilOpeningResult = WardenChestState.secondsUntilOpeningImpl((WardenChestState)obj5);
            Object key3 = ((Entry)obj3).getKey();
            BlockPos pos = BlockPos.containing((Position)key3).below();
            double d = calcScalar125(obj2);
            if (((AutoWardenController)obj).state432 == null) {
                Object obj6 = resolveObject192(obj2, pos, wardenChestRoute, d);
                int i = AnarchyServerContext.anarchy();
                Object obj7 = CollisionPathPlanner.resolveObject16(player, wardenChestRoute, obj6);
                WardenApproachSession wardenApproachSession = new WardenApproachSession(wardenChestRoute, i, (Vec3)obj7, (Vec3)obj6);
                ((AutoWardenController)obj).state432 = wardenApproachSession;
                ((AutoWardenController)obj).state433 = null;
                ((AutoWardenController)obj).count923 = 0;
            } else if (((Minecraft)obj2).level.hasChunkAt(pos)) {
                Object obj8 = WardenApproachSession.approachPositionImpl(((AutoWardenController)obj).state432);
                double d2 = d - 0.05;
                if (!evalCheck154(obj2, pos, obj8, d2)) {
                    Object approachResult = WardenChestRoute.approachImpl(wardenChestRoute);
                    Object obj9 = InteractionPositionCandidates.resolveObject674(obj2, pos, d, approachResult);
                    if (obj9 != null) {
                        Object obj10 = ((AutoWardenController)obj).state432;
                        Object obj11 = CollisionPathPlanner.resolveObject16(player, wardenChestRoute, obj9);
                        WardenApproachSession.updatePositionsImpl(obj10, obj11, obj9);
                    }
                }
            }

            if (!WardenApproachSession.isPathPreparedImpl(((AutoWardenController)obj).state432) && ((Minecraft)obj2).level.hasChunkAt(pos)) {
                Object obj12 = ((AutoWardenController)obj).state432;
                execStep398(player, wardenChestRoute, obj12);
            }

            Object key4 = ((Entry)obj3).getKey();
            Vec3 vec2 = (Vec3)key4;
            boolean flag = FriendsManager.evalCheck300(obj, obj2, vec2);
            Object obj13 = WardenApproachSession.waitPositionImpl(((AutoWardenController)obj).state432);
            Object obj14 = WardenApproachSession.approachPositionImpl(((AutoWardenController)obj).state432);
            double d3 = ((Vec3)obj13).distanceTo((Vec3)obj14);
            double d4 = ((AutoWardenController)obj).coord213 * 20.0;
            double d5 = d3 / d4;
            double d7;
            if (flag) {
                double obj15 = d5 + 0.35;
                double d6 = Math.max(1.15, obj15);
                d7 = Math.min(1.8, d6);
            } else {
                double obj16 = d5 + 0.5;
                d7 = Math.max(1.6, obj16);
            }

            Object obj17 = ((AutoWardenController)obj).state432;
            Vec3 vec3 = player.position();
            Object obj18 = WardenApproachSession.targetImpl(obj17, vec3, secondsUntilOpeningResult, d7);
            boolean flag2 = WardenApproachSession.isApproachReleasedImpl(((AutoWardenController)obj).state432);
            Object obj20;
            if (flag2) {
                Object obj19 = ((AutoWardenController)obj).state432;
                Vec3 vec4 = player.position();
                obj20 = WardenApproachSession.pathWaypointImpl(obj19, vec4);
            } else if (WardenApproachSession.waitingImpl(((AutoWardenController)obj).state432)) {
                obj20 = obj18;
            } else {
                obj20 = FixedDepthRouteGeometry.nextWaypoint(player.position(), (Vec3)obj18);
            }

            ((AutoWardenController)obj).state434 = obj20;
            ((AutoWardenController)obj).state435 = obj18;
            boolean flag3 = WardenApproachSession.isApproachReleasedImpl(((AutoWardenController)obj).state432);
            ((AutoWardenController)obj).enabled297 = flag3;
            boolean waitingResult = WardenApproachSession.waitingImpl(((AutoWardenController)obj).state432);
            ((AutoWardenController)obj).enabled298 = waitingResult;
            if (WardenApproachSession.isApproachReleasedImpl(((AutoWardenController)obj).state432)) {
                if (!((AutoWardenController)obj).enabled294) {
                    ((AutoWardenController)obj).entries100.clear();
                    ((AutoWardenController)obj).enabled294 = true;
                    if (WardenApproachSession.pathImpl(((AutoWardenController)obj).state432) != null) {
                        List obj21 = ((AutoWardenController)obj).entries100;
                        Object obj22 = WardenApproachSession.pathImpl(((AutoWardenController)obj).state432);
                        obj21.addAll((Collection)obj22);
                    }
                }

                Object obj23 = WardenApproachSession.pathImpl(((AutoWardenController)obj).state432);
                label173:
                if (obj23 == null) {
                    if (!((AutoWardenController)obj).entries100.isEmpty()) {
                        Object last = ((AutoWardenController)obj).entries100.getLast();
                        Vec3 vec5 = (Vec3)last;
                        Vec3 vec6 = player.position();
                        double d8 = vec5.distanceToSqr(vec6);
                        int i2 = d8 != 1.0 ? (!Double.isNaN(d8) && !Double.isNaN(1.0) ? Double.compare(d8, 1.0) : -1) : 0;
                        if (i2 < 0) {
                            break label173;
                        }
                    }

                    List obj24 = ((AutoWardenController)obj).entries100;
                    Vec3 vec7 = player.position();
                    obj24.add(vec7);
                }
            } else {
                ((AutoWardenController)obj).enabled294 = false;
                Object obj25 = resolveObject663(obj, player);
                if (obj25 != null) {
                    ((AutoWardenController)obj).state434 = obj25;
                    ((AutoWardenController)obj).state435 = obj25;
                    ((AutoWardenController)obj).enabled298 = false;
                }
            }

            Object obj26 = resolveObject38(obj2, pos);
            if (obj26 == null) {
                Vec3 obj27 = player.position();
                Vec3 vec8 = Vec3.atCenterOf(pos);
                double d9 = obj27.distanceToSqr(vec8);
                int i3 = d9 != 36.0 ? (!Double.isNaN(d9) && !Double.isNaN(36.0) ? Double.compare(d9, 36.0) : 1) : 0;
                if (i3 < 0) {
                    Object obj28 = ((Entry)obj3).getValue();
                    WardenChestState.execStep363((WardenChestState)obj28);
                    ((AutoWardenController)obj).state432 = null;
                    ((AutoWardenController)obj).label386 = "Сундука нет на месте, пропускаю";
                }
            } else {
                ((AutoWardenController)obj).state437 = obj26;
                boolean waitingResult2 = WardenApproachSession.waitingImpl(((AutoWardenController)obj).state432);
                String str;
                if (waitingResult2) {
                    int obj29 = (int)Math.ceil(secondsUntilOpeningResult);
                    int i4 = Math.max(0, obj29);
                    str = ("Жду над сундуком: " + i4 + " с");
                } else if (WardenApproachSession.isApproachReleasedImpl(((AutoWardenController)obj).state432)) {
                    str = "Спуск к сундуку";
                } else {
                    str = "Лечу над сундуком";
                }

                boolean obj30;
                ((AutoWardenController)obj).label386 = str;
                double d10 = player.getEyePosition().distanceToSqr((Vec3)obj26);
                double d11 = d * d;
                int i5 = d10 != d11 ? (!Double.isNaN(d10) && !Double.isNaN(d11) ? Double.compare(d10, d11) : 1) : 0;
                obj30 = i5 <= 0;
                boolean flag4 = WardenApproachSession.isApproachReleasedImpl(((AutoWardenController)obj).state432);
                label158:
                if (flag4 && !obj30) {
                    if (((AutoWardenController)obj).state433 != null) {
                        Vec3 obj31 = player.position();
                        Object obj32 = ((AutoWardenController)obj).state433;
                        double d12 = obj31.distanceToSqr((Vec3)obj32);
                        int i6 = d12 != 0.25 ? (!Double.isNaN(d12) && !Double.isNaN(0.25) ? Double.compare(d12, 0.25) : -1) : 0;
                        if (i6 <= 0) {
                            if (!MillisTimer.hasElapsedImpl(((AutoWardenController)obj).millisTimer37, 2500L)) {
                                break label158;
                            }

                            MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer37);
                            int i7 = ((AutoWardenController)obj).count923 + 1;
                            ((AutoWardenController)obj).count923 = i7;
                            if (i7 > 3) {
                                Object obj34 = ((Entry)obj3).getValue();
                                WardenChestState.execStep363((WardenChestState)obj34);
                                ((AutoWardenController)obj).state432 = null;
                                ((AutoWardenController)obj).state433 = null;
                                ((AutoWardenController)obj).count923 = 0;
                                ((AutoWardenController)obj).label386 = "Не могу подлететь к сундуку, пропускаю";
                                return;
                            }

                            label144: {
                                Vec3 obj35 = player.position();
                                Object obj36 = InteractionPositionCandidates.resolveObject674(obj2, pos, d, obj35);
                                if (obj36 != null) {
                                    Object obj37 = WardenApproachSession.approachPositionImpl(((AutoWardenController)obj).state432);
                                    if (!((Vec3)obj36).equals(obj37)) {
                                        Object obj38 = ((AutoWardenController)obj).state432;
                                        Object obj39 = WardenApproachSession.waitPositionImpl(((AutoWardenController)obj).state432);
                                        WardenApproachSession.updatePositionsImpl(obj38, obj39, obj36);
                                        break label144;
                                    }
                                }

                                WardenApproachSession.clearPathImpl(((AutoWardenController)obj).state432);
                            }

                            ((AutoWardenController)obj).label386 = "Перестраиваю путь к сундуку";
                            break label158;
                        }
                    }

                    Vec3 obj33 = player.position();
                    ((AutoWardenController)obj).state433 = obj33;
                    MillisTimer.resetImpl(((AutoWardenController)obj).millisTimer37);
                } else {
                    ((AutoWardenController)obj).state433 = null;
                }

                Object obj40 = ((Entry)obj3).getValue();
                if (WardenChestState.runStep221((WardenChestState)obj40) && obj30) {
                    ((AutoWardenController)obj).label386 = "Открытие сундука";
                    Vec3 vec9 = player.position();
                    ((AutoWardenController)obj).state434 = vec9;
                    Object obj41 = ((AutoWardenController)obj).state434;
                    ((AutoWardenController)obj).state435 = obj41;
                    if (((AutoWardenController)obj).count924 < 0) {
                        EquipmentSlot chest = EquipmentSlot.CHEST;
                        ItemStack itemBySlot = player.getItemBySlot(chest);
                        Item elytra = Items.ELYTRA;
                        if (itemBySlot.is(elytra) && !evalCheck291(obj, obj2)) {
                            return;
                        }
                    }

                    ModuleRegistry instance = ModuleRegistry.INSTANCE;
                    Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
                    InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
                    if (inventoryMoveModule != null && InventoryMoveModule.runStep384(inventoryMoveModule)) {
                        ((AutoWardenController)obj).label386 = "Жду снятия элитр на сервере";
                        return;
                    }

                    ContainerClickPackets.closeContainer(player, 0);
                    WardenChestLooter chestLooter = ((AutoWardenController)obj).chestLooter;
                    Object key5 = ((Entry)obj3).getKey();
                    Vec3 vec10 = (Vec3)key5;
                    int i8 = AnarchyServerContext.anarchy();
                    Object obj42 = ((Entry)obj3).getValue();
                    int openingCycleResult = WardenChestState.openingCycleImpl((WardenChestState)obj42);
                    WardenChestLooter.startImpl(chestLooter, vec10, i8, openingCycleResult);
                    ClientPacketDelayBuffer.set_delayImpl(ClientPacketDelayBuffer.INSTANCE, 500);
                    execStep935(obj, obj2, pos, d, obj26);
                }
            }
        }
    }

    public static boolean evalCheck67(Object obj, int i, float f) {
        return runStep196(obj, i, f, true);
    }

    public static void execStep177(Object obj, int i) {
        ((AutoWardenController)obj).enabled309 = true;
        execStep652(obj);
        String str = ("Переход на анархию " + i);
        ((AutoWardenController)obj).label386 = str;
    }

    public static boolean evalCheck98(Object obj, Object obj2) {
        boolean[] obj3 = new boolean[]{false};
        ClientLevel level = ((Minecraft)obj).level;
        List list = LoadedChunkIndex.blockEntities(((Minecraft)obj).level);
        Vec3 vec = ((Minecraft)obj).player.position();
        BiConsumer biConsumer = resolveBiConsumer16((WardenRouteConfig)obj2, obj3);
        ContainerSignScanner.scan(level, list, vec, biConsumer);
        return obj3[0];
    }

    public static void execStep320(Object obj, Object obj2, Object obj3) {
        ((AutoWardenController)obj).enabled294 = false;
        LocalPlayer player = ((Minecraft)obj2).player;
        Object obj4 = resolveObject663(obj, player);
        if (obj4 != null) {
            ((AutoWardenController)obj).state434 = obj4;
            ((AutoWardenController)obj).state435 = obj4;
        } else {
            Vec3 obj5 = FixedDepthRouteGeometry.nextWaypoint(((Minecraft)obj2).player.position(), (Vec3)obj3);
            ((AutoWardenController)obj).state434 = obj5;
            ((AutoWardenController)obj).state435 = obj3;
        }
    }

    public static boolean runStep196(Object obj, int i, float f, boolean flag) {
        Object obj2 = obj;
        int i2 = i;
        boolean flag2 = flag;
        if (((AutoWardenController)obj).entries101.size() < 2) {
            return false;
        }

        int obj3 = -1;
        float maxValue = Float.MAX_VALUE;

        for (Object obj4 : ((AutoWardenController)obj).entries101) {
            int obj5 = (Integer)obj4;
            if (obj5 != i2) {
                Set obj6 = ((AutoWardenController)obj2).tracked27;
                Integer i3 = obj5;
                boolean flag3 = obj6.contains(i3);
                float f2;
                if (!flag3) {
                    if (!flag2) {
                        continue;
                    }

                    f2 = 0.0F;
                } else {
                    Map chestsByAnarchy = ((AutoWardenController)obj2).worldState.chestsByAnarchy;
                    Integer i4 = obj5;
                    Object obj7 = chestsByAnarchy.get(i4);
                    Map map = (Map)obj7;
                    if (map == null) {
                        f2 = Float.MAX_VALUE;
                    } else {
                        Stream obj8 = map.values().stream();
                        Predicate pred = resolvePredicate102();
                        Stream stream2 = obj8.filter(pred);
                        ToDoubleFunction toDoubleFunction = resolveToDoubleFunction26();
                        OptionalDouble optionalDouble = stream2.mapToDouble(toDoubleFunction).min();
                        double maxValue3 = Float.MAX_VALUE;
                        f2 = (float)optionalDouble.orElse(maxValue3);
                    }
                }

                int obj9 = f2 != maxValue ? (!Float.isNaN(f2) && !Float.isNaN(maxValue) ? Float.compare(f2, maxValue) : 1) : 0;
                if (obj9 < 0) {
                    maxValue = f2;
                    obj3 = obj5;
                }
            }
        }

        if (obj3 < 0) {
            return false;
        }

        float maxValue2 = Float.MAX_VALUE;
        int i5 = maxValue != maxValue2 ? (!Float.isNaN(maxValue) && !Float.isNaN(maxValue2) ? Float.compare(maxValue, maxValue2) : -1) : 0;
        if (i5 == 0) {
            return false;
        }

        int obj10 = f != 7.0F ? (!Float.isNaN(f) && !Float.isNaN(7.0F) ? Float.compare(f, 7.0F) : 1) : 0;
        if (obj10 <= 0) {
            return false;
        }

        float obj11 = f - 5.0F;
        int i6 = maxValue != obj11 ? (!Float.isNaN(maxValue) && !Float.isNaN(obj11) ? Float.compare(maxValue, obj11) : -1) : 0;
        if (i6 >= 0) {
            return false;
        }

        long obj12 = System.currentTimeMillis();
        long l = ((AutoWardenController)obj2).stamp308;
        if (Long.compare(obj12 - l, 30000L) < 0) {
            return false;
        }

        ((AutoWardenController)obj2).stamp308 = obj12;
        ((AutoWardenController)obj2).count926 = obj3;
        execStep177(obj2, obj3);
        String str = ("Сундук раньше откроется на анархии " + obj3);
        ((AutoWardenController)obj2).label386 = str;
        return true;
    }

    public static Object resolveObject472(Object obj, int i) {
        if (i < 0) {
            return Stream.empty();
        }

        Stream obj2 = ((Map)WardenWorldState.chestsImpl(((AutoWardenController)obj).worldState, i)).entrySet().stream();
        Predicate pred = resolvePredicate109();
        return obj2.filter(pred);
    }

    public static Object resolveObject192(Object obj, Object obj2, Object obj3, double d) {
        if (!((Minecraft)obj).level.hasChunkAt((BlockPos)obj2)) {
            return WardenChestRoute.approachImpl(obj3);
        }

        Object approachResult = WardenChestRoute.approachImpl(obj3);
        double d2 = d - 0.05;
        if (evalCheck154(obj, obj2, approachResult, d2)) {
            return WardenChestRoute.approachImpl(obj3);
        }

        Object approachResult2 = WardenChestRoute.approachImpl(obj3);
        double d3 = Math.min(d - 0.15, 3.75);
        Vec3 vec = BlockInteractionPosition.position((Minecraft)obj, (BlockPos)obj2, (Vec3)approachResult2, d3);
        double d4 = d - 0.05;
        if (evalCheck154(obj, obj2, vec, d4)) {
            return vec;
        }

        Object approachResult3 = WardenChestRoute.approachImpl(obj3);
        Object obj4 = InteractionPositionCandidates.resolveObject674(obj, obj2, d, approachResult3);
        if (obj4 == null) {
            obj4 = vec;
        }

        return obj4;
    }

    public static boolean evalCheck154(Object obj, Object obj2, Object obj3, double d) {
        BlockState blockState = ((Minecraft)obj).level.getBlockState((BlockPos)obj2);
        ClientLevel level = ((Minecraft)obj).level;
        VoxelShape shape = blockState.getShape(level, (BlockPos)obj2);
        if (shape.isEmpty()) {
            return true;
        }

        double eyeHeight = ((Minecraft)obj).player.getEyeHeight();
        Vec3 vec = ((Vec3)obj3).add(0.0, eyeHeight, 0.0);
        Vec3 vec2 = InteractionPositionCandidates.closestPoint(shape.bounds().move((BlockPos)obj2).deflate(0.1), vec);
        double d2 = vec.distanceToSqr(vec2);
        double d3 = d * d;
        int i = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : 1) : 0;
        if (i > 0) {
            return false;
        }

        ClientLevel level2 = ((Minecraft)obj).level;
        LocalPlayer player = ((Minecraft)obj).player;
        LocalPlayer player2 = ((Minecraft)obj).player;
        Pose standing = Pose.STANDING;
        AABB box = player2.getDimensions(standing).makeBoundingBox((Vec3)obj3).deflate(0.02);
        return level2.noCollision(player, box);
    }

    public static void execStep398(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = WardenApproachSession.approachPositionImpl(obj3);
        Vec3[] vecArr = new Vec3[5];
        boolean flag = WardenApproachSession.isApproachReleasedImpl(obj3);
        Object obj6;
        if (flag) {
            obj6 = ((LocalPlayer)obj).position();
        } else {
            obj6 = WardenApproachSession.waitPositionImpl(obj3);
        }

        vecArr[0] = (Vec3)(obj6);
        Object obj7 = WardenApproachSession.waitPositionImpl(obj3);
        vecArr[1] = (Vec3)(obj7);
        double x = ((Vec3)obj5).x;
        double d = -25.0;
        double z = ((Vec3)obj5).z;
        Vec3 vec3 = new Vec3(x, d, z);
        vecArr[2] = vec3;
        Object safeResult = WardenChestRoute.safeImpl(obj2);
        vecArr[3] = (Vec3)(safeResult);
        double x2 = ((Vec3)WardenChestRoute.safeImpl(obj2)).x;
        double d2 = -25.0;
        double z2 = ((Vec3)WardenChestRoute.safeImpl(obj2)).z;
        Vec3 vec32 = new Vec3(x2, d2, z2);
        vecArr[4] = vec32;
        int length = Array.getLength(vecArr);

        for (int i = 0; i < length; i++) {
            Object obj8 = vecArr[i];
            Level level2 = ((LocalPlayer)obj4).level();
            Pose standing = Pose.STANDING;
            AABB box = ((LocalPlayer)obj4).getDimensions(standing).makeBoundingBox((Vec3)obj8).deflate(0.02);
            if (level2.noCollision((Entity)obj4, box)) {
                List obj9 = CollisionPathPlanner.path((LocalPlayer)obj4, (Vec3)obj8, (Vec3)obj5);
                if (obj9 != null) {
                    WardenApproachSession.setWaitPositionAndPathImpl(obj3, obj8, obj9);
                    return;
                }
            }
        }

        WardenApproachSession.setPathImpl(obj3, null);

    }

    public static boolean evalCheck291(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        int freeSlot = player.getInventory().getFreeSlot();
        if (freeSlot < 0) {
            ((AutoWardenController)obj).onMessage.accept("Нет свободного слота, чтобы снять элитры перед лутанием");
            return false;
        } else {
            int obj3 = InventoryTransactions.toMenuSlot(freeSlot);
            Runnable task = resolveRunnable14((Minecraft)obj2, obj3);
            if (!InventoryTransactions.run((Minecraft)obj2, task)) {
                ((AutoWardenController)obj).label386 = "Жду инвентарь, чтобы снять элитры";
                return false;
            } else {
                ((AutoWardenController)obj).state440 = player;
                ((AutoWardenController)obj).count924 = obj3;
                return true;
            }
        }
    }

    public static Object resolveObject663(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        Vec3 vec = ((LocalPlayer)obj2).position();

        while (!((AutoWardenController)obj3).entries100.isEmpty()) {
            Object last = ((AutoWardenController)obj3).entries100.getLast();
            Vec3 vec2 = (Vec3)last;
            double d = vec.distanceTo(vec2);
            int i = d != 8.0 ? (!Double.isNaN(d) && !Double.isNaN(8.0) ? Double.compare(d, 8.0) : -1) : 0;
            if (i > 0) {
                ((AutoWardenController)obj3).entries100.clear();
                return null;
            }

            int obj5 = d != 1.0 ? (!Double.isNaN(d) && !Double.isNaN(1.0) ? Double.compare(d, 1.0) : -1) : 0;
            if (obj5 >= 0) {
                break;
            }

            ((AutoWardenController)obj3).entries100.removeLast();
        }

        if (((AutoWardenController)obj3).entries100.isEmpty()) {
            return null;
        }

        int obj6 = 0;

        while (true) {
            int obj7 = ((AutoWardenController)obj3).entries100.size() - 1;
            if (obj6 >= obj7) {
                break;
            }

            Object obj8 = ((AutoWardenController)obj3).entries100.get(obj6);
            Vec3 vec3 = (Vec3)obj8;
            if (CollisionPathPlanner.clear((LocalPlayer)obj4, vec, vec3)) {
                List obj9 = ((AutoWardenController)obj3).entries100;
                int i2 = obj6 + 1;
                int i3 = ((AutoWardenController)obj3).entries100.size();
                obj9.subList(i2, i3).clear();
                break;
            }

            obj6 += 3;
        }

        Object last2 = ((AutoWardenController)obj3).entries100.getLast();
        return (Vec3)last2;
    }

    public static Predicate<WardenHome> makeReturn345(Vec3 vec) {
        return (_p0) -> AutoWardenController.readValue677(vec, (WardenHome)_p0);
    }

    public static Predicate<WardenHome> makeReturn346(WardenRouteConfig wardenRouteConfig) {
        return (_p0) -> AutoWardenController.readValue680(wardenRouteConfig, (WardenHome)_p0);
    }

    public static Predicate<WardenHome> makeReturn347(WardenRouteConfig wardenRouteConfig) {
        return (_p0) -> AutoWardenController.readValue681(wardenRouteConfig, (WardenHome)_p0);
    }

    public static Predicate<Entry> makeReturn348(AutoWardenController autoWardenController, int i) {
        return (_p0) -> AutoWardenController.readValue683(autoWardenController, i, (Entry)_p0);
    }

    public static Predicate<Entry> makeReturn349(Entry entry, float f) {
        return (_p0) -> AutoWardenController.readValue684(entry, f, (Entry)_p0);
    }

    public static ToDoubleFunction makeReturn350(Vec3 vec, double d) {
        return (_p0) -> AutoWardenController.readValue687(vec, d, (Entry)_p0);
    }

    public static Runnable makeReturn351(AutoWardenController autoWardenController, Minecraft mc, BlockPos pos, Vec3 vec, double d) {
        return () -> { AutoWardenController.writeValue464(autoWardenController, mc, pos, vec, d); };
    }

    public static Runnable makeReturn352(AutoWardenController autoWardenController, Minecraft mc, LocalPlayer player) {
        return () -> { AutoWardenController.writeValue465(autoWardenController, mc, player); };
    }

    public static Predicate<WardenHome> makeReturn353(WardenRouteConfig wardenRouteConfig) {
        return (_p0) -> AutoWardenController.readValue692(wardenRouteConfig, (WardenHome)_p0);
    }

    public static BiConsumer<RandomizableContainerBlockEntity, String> makeReturn354(WardenRouteConfig wardenRouteConfig, boolean[] flags) {
        return (_p0, _p1) -> { AutoWardenController.writeValue466(wardenRouteConfig, flags, (RandomizableContainerBlockEntity)_p0, (String)_p1); };
    }

    public static Runnable makeReturn355(AutoWardenController autoWardenController, Minecraft mc, LookRotation lookRotation, BlockPos pos, double d) {
        return () -> { AutoWardenController.writeValue467(autoWardenController, mc, lookRotation, pos, d); };
    }

    public static Runnable makeReturn356(Minecraft mc, int i, LocalPlayer player) {
        return () -> { AutoWardenController.writeValue468(mc, i, player); };
    }

    public static Runnable makeReturn357(Minecraft mc, int i) {
        return () -> { AutoWardenController.writeValue469(mc, i); };
    }

    public static Runnable makeReturn358(Minecraft mc, int i) {
        return () -> { AutoWardenController.writeValue470(mc, i); };
    }

    public static boolean readValue677(Vec3 vec, WardenHome wardenHome) {
        return lmb_died_0(vec, wardenHome);
    }

    public static boolean readValue678(LerpingBossEvent lerpingBossEvent) {
        return lmb_before_tick_0(lerpingBossEvent);
    }

    public static boolean readValue679(LerpingBossEvent lerpingBossEvent) {
        return lmb_before_tick_1(lerpingBossEvent);
    }

    public static boolean readValue680(WardenRouteConfig wardenRouteConfig, WardenHome wardenHome) {
        return lmb_before_tick_2(wardenRouteConfig, wardenHome);
    }

    public static boolean readValue681(WardenRouteConfig wardenRouteConfig, WardenHome wardenHome) {
        return lmb_before_tick_3(wardenRouteConfig, wardenHome);
    }

    public static boolean readValue682(Entry entry) {
        return lmb_chests_0(entry);
    }

    public static boolean readValue683(AutoWardenController autoWardenController, int i, Entry entry) {
        return autoWardenController.lmb_choose_chest_0(i, entry);
    }

    public static boolean readValue684(Entry entry, float f, Entry entry2) {
        return lmb_choose_chest_1(entry, f, entry2);
    }

    public static boolean readValue685(Entry entry) {
        return lmb_choose_chest_2(entry);
    }

    public static double readValue687(Vec3 vec, double d, Entry entry) {
        return lmb_choose_chest_3(vec, d, entry);
    }

    public static boolean readValue688(Entry entry) {
        return lmb_choose_chest_4(entry);
    }

    public static double readValue689(Entry entry) {
        return lmb_choose_chest_5(entry);
    }

    public static boolean readValue690(Entry entry) {
        return lmb_choose_chest_6(entry);
    }

    public static double readValue691(Entry entry) {
        return lmb_choose_chest_7(entry);
    }

    public static void writeValue464(AutoWardenController autoWardenController, Minecraft mc, BlockPos pos, Vec3 vec, double d) {
        autoWardenController.lmb_queue_chest_open_0(mc, pos, vec, d);
    }

    public static void writeValue465(AutoWardenController autoWardenController, Minecraft mc, LocalPlayer player) {
        autoWardenController.lmb_return_home_0(mc, player);
    }

    public static boolean readValue692(WardenRouteConfig wardenRouteConfig, WardenHome wardenHome) {
        return lmb_return_to_warden_0(wardenRouteConfig, wardenHome);
    }

    public static void writeValue466(WardenRouteConfig wardenRouteConfig, boolean[] flags, RandomizableContainerBlockEntity randomizableContainerBlockEntity, String str) {
        lmb_has_storage_container_0(wardenRouteConfig, flags, randomizableContainerBlockEntity, str);
    }

    public static void writeValue467(AutoWardenController autoWardenController, Minecraft mc, LookRotation lookRotation, BlockPos pos, double d) {
        autoWardenController.lmb_service_storage_0(mc, lookRotation, pos, d);
    }

    public static void writeValue468(Minecraft mc, int i, LocalPlayer player) {
        lmb_equip_elytra_0(mc, i, player);
    }

    public static void writeValue469(Minecraft mc, int i) {
        lmb_stow_elytra_0(mc, i);
    }

    public static void writeValue470(Minecraft mc, int i) {
        lmb_restore_elytra_0(mc, i);
    }

    public enum ServiceTask {
        none,
        deposit,
        supply;

        public static Object resolveObject481(Object obj) {
            Enum obj2 = Enum.valueOf(AutoWardenController.ServiceTask.class, (String)obj);
            return (AutoWardenController.ServiceTask)obj2;
        }

        public static Object resolveObject111() {
            return (AutoWardenController.ServiceTask[])values().clone();
        }

        public static Object resolveObject621() {
            AutoWardenController.ServiceTask[] obj = new AutoWardenController.ServiceTask[3];
            AutoWardenController.ServiceTask none2 = none;
            obj[0] = none2;
            AutoWardenController.ServiceTask deposit2 = deposit;
            obj[1] = deposit2;
            AutoWardenController.ServiceTask supply2 = supply;
            obj[2] = supply2;
            return obj;
        }
    }
}
