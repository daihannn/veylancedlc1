package ru.veylance.client.util;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.player.KTLeaveModule;
import ru.veylance.client.module.combat.killaura.LookRotation;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.killaura.RotationController;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.mixin.BossHealthOverlayAccessor;

public final class AutoGlowstoneController {
    private static final Object state346;
    private static final long stamp244 = 2500L;
    private static final long stamp245 = 6000L;
    private static final long stamp246 = 30000L;
    private static final long stamp247 = 900000L;
    private static final long stamp248 = 1000L;
    private static final long stamp249 = 300L;
    private static final double coord204 = 64.0;
    private static final long stamp250 = 20000L;
    private static final int count864 = 2;
    private static final int count865 = 4;
    private static final double coord205 = 0.05;
    private static final long stamp251 = 4000L;
    private static final long stamp252 = 15000L;
    private final Consumer onMessage;
    private final Object state347;
    private final BotAimController botAimController2;
    private final GlowstoneIndex glowstoneIndex1;
    private final GlowstoneHarvestController glowstoneHarvestController1;
    private final GlowstoneExplorationPlanner glowstoneExplorationPlanner1;
    private final GlowstoneChunkMemory glowstoneChunkMemory1;
    private final BotStorageController botStorageController2;
    private final TeleportCommandController teleportCommandController2;
    private final WaypointProgressTracker waypointProgressTracker;
    private final BotFlightModifierController botFlightModifierController2;
    private final FireResistanceController fireResistanceController2;
    private final MillisTimer millisTimer10;
    private final MillisTimer millisTimer11;
    private final MillisTimer millisTimer12;
    private final MillisTimer millisTimer13;
    private final MillisTimer millisTimer14;
    private final MillisTimer millisTimer15;
    private Object state348;
    private int count866;
    private boolean enabled264;
    private long stamp253;
    private int count867;
    private final List entries98;
    private AutoGlowstoneController.Phase phase10;
    private volatile boolean enabled265;
    private int count868;
    private boolean enabled266;
    private Object state349;
    private boolean enabled267;
    private boolean enabled268;
    private Object state350;
    private boolean enabled269;
    private Object state351;
    private int count869;
    private String label364;

    public AutoGlowstoneController(Consumer consumer) {
        this.state347 = new Object();
        Object obj = this.state347;
        this.botAimController2 = new BotAimController(obj);
        this.glowstoneIndex1 = new GlowstoneIndex();
        this.glowstoneHarvestController1 = new GlowstoneHarvestController();
        this.glowstoneExplorationPlanner1 = new GlowstoneExplorationPlanner();
        this.glowstoneChunkMemory1 = new GlowstoneChunkMemory();
        this.botStorageController2 = new BotStorageController();
        this.teleportCommandController2 = new TeleportCommandController();
        this.waypointProgressTracker = new WaypointProgressTracker();
        this.botFlightModifierController2 = new BotFlightModifierController(this);
        this.fireResistanceController2 = new FireResistanceController();
        this.millisTimer10 = new MillisTimer();
        this.millisTimer11 = new MillisTimer();
        this.millisTimer12 = new MillisTimer();
        this.millisTimer13 = new MillisTimer();
        this.millisTimer14 = new MillisTimer();
        this.millisTimer15 = new MillisTimer();
        this.entries98 = new ArrayList();
        this.phase10 = AutoGlowstoneController.Phase.start;
        this.label364 = "Ожидание";
        this.onMessage = consumer;
    }

    public void update113(Minecraft mc) {
        execStep929(this, mc);
    }

    public void update112(Minecraft mc) {
        execStep309(this, mc);
    }

    public String status() {
        return (String)statusImpl(this);
    }

    public int computeIndex112() {
        return runStep148(this);
    }

    public int computeIndex113() {
        return runStep20(this);
    }

    public int computeIndex121() {
        Object obj = this;
        return ((AutoGlowstoneController)obj).count869;
        }

    public int computeIndex119() {
        return runStep68(this);
    }

    public int computeIndex115() {
        return runStep215(this);
    }

    public int computeIndex120() {
        return runStep268(this);
    }

    public static int computeIndex117(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        int i = FireResistanceController.left((LocalPlayer)obj);
        int maxValue = Integer.MAX_VALUE;
        int i2;
        if (i == maxValue) {
            i2 = -1;
        } else {
            i2 = i / 20;
        }

        return i2;
        }

    public static int computeIndex116(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        return FireResistanceController.potions((LocalPlayer)obj);
        }

    public static int computeIndex118(LocalPlayer player) {
        return runStep262(player);
    }

    public boolean check158() {
        return runStep293(this);
    }

    public BlockPos target() {
        return (BlockPos)targetImpl(this);
    }

    public boolean digging(Minecraft mc) {
        return diggingImpl(this, mc);
    }

    public void update115(Minecraft mc, Packet packet) {
        execStep734(this, mc, packet);
    }

    public void chat(String str) {
        chatImpl(this, str);
    }

    public boolean check157() {
        return runStep5(this);
    }

    public void update116(Minecraft mc) {
        execStep388(this, mc);
    }

    public void process209(BlockPos pos, BlockState state) {
        execStep919(this, pos, state);
    }

    public void update111(Minecraft mc, AutoGlowstoneController.Settings settings) {
        execStep735(this, mc, settings);
    }

    public void update110(Minecraft mc) {
        execStep591(this, mc);
    }

    public Vec3 resolveVec36(LocalPlayer player, Vec3 vec, double d) {
        return (Vec3)resolveObject229(this, player, vec, d);
    }

    public void update114(Minecraft mc) {
        execStep109(this, mc);
    }

    public static int computeIndex114(LocalPlayer player) {
        return runStep39(player);
    }

    private static boolean lmb_restart_announced_0(LerpingBossEvent var0_arg) {
        Object obj = var0_arg;
        return ((LerpingBossEvent)obj).getName().getString().contains("осталось времени");
        }

    private void lmb_evaluate_chunks_0(boolean[] var1_arg, Minecraft var2_arg, BlockPos var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        if (!((boolean[])obj2)[0]) {
            GlowstoneHarvestController obj5 = ((AutoGlowstoneController)obj).glowstoneHarvestController1;
            ClientLevel level = ((Minecraft)obj3).level;
            if (GlowstoneHarvestController.workableImpl(obj5, level, obj4)) {
                ((boolean[])obj2)[0] = true;
            }
        }
        }

    private static void lmb_throw_junk_0(Minecraft var0_arg, int i, LocalPlayer var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        ContainerInput containerInput = ContainerInput.THROW;
        gameMode.handleContainerInput(0, i, 1, containerInput, (Player)obj2);
        }

    private static boolean lmb_go_nether_0() {
        return false;
        }

    private static boolean lmb_go_stash_0(Minecraft var0_arg, AutoGlowstoneController.Settings var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return runStep159(obj, obj2);
        }

    private static boolean lmb_died_0(long l, Long var2_arg) {
        Object obj = var2_arg;
        long l2 = (Long)obj;
        int i = Long.compare(l - l2, 900000L);
        return i > 0;
        }

    private static Predicate<Long> resolvePredicate168(long l) {
        return makeReturn516(l);
    }

    private static BooleanSupplier resolveBooleanSupplier9(Minecraft mc, AutoGlowstoneController.Settings settings) {
        return makeReturn517(mc, settings);
    }

    private static BooleanSupplier resolveBooleanSupplier45() {
        return ((BooleanSupplier)(() -> AutoGlowstoneController.readValue1163()));
    }

    private static Runnable resolveRunnable51(Minecraft mc, int i, LocalPlayer player) {
        return makeReturn518(mc, i, player);
    }

    private static Consumer<BlockPos> resolveConsumer11(AutoGlowstoneController autoGlowstoneController, boolean[] flags, Minecraft mc) {
        return makeReturn519(autoGlowstoneController, flags, mc);
    }

    private static Predicate<LerpingBossEvent> resolvePredicate184() {
        return ((Predicate)((_p0) -> AutoGlowstoneController.readValue1164((LerpingBossEvent)_p0)));
    }

    public static void chatImpl(Object instance, Object obj) {
        TeleportCommandController.chatImpl(((AutoGlowstoneController)instance).teleportCommandController2, obj);
        WardenModifierTimers.observeChatImpl(((AutoGlowstoneController)instance).botFlightModifierController2.modifierTimers, obj);
    }

    public static boolean diggingImpl(Object instance, Object obj) {
        AutoGlowstoneController.Phase obj2 = ((AutoGlowstoneController)instance).phase10;
        AutoGlowstoneController.Phase mining = AutoGlowstoneController.Phase.mining;
        return obj2 == mining && GlowstoneHarvestController.diggingImpl(((AutoGlowstoneController)instance).glowstoneHarvestController1, obj);
    }

    public static Object statusImpl(Object instance) {
        return ((AutoGlowstoneController)instance).label364;
    }

    public static Object targetImpl(Object instance) {
        AutoGlowstoneController.Phase obj = ((AutoGlowstoneController)instance).phase10;
        AutoGlowstoneController.Phase mining = AutoGlowstoneController.Phase.mining;
        Object obj2;
        if (obj == mining) {
            obj2 = GlowstoneHarvestController.targetImpl(((AutoGlowstoneController)instance).glowstoneHarvestController1);
        } else {
            obj2 = null;
        }

        return obj2;
    }

    public static void execStep591(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        if (player != null && player.isAlive()) {
            if (((AutoGlowstoneController)obj).state350 != null) {
                Object obj3 = ((AutoGlowstoneController)obj).state350;
                ((AutoGlowstoneController)obj).state350 = null;
                Object obj4 = InteractionPositionCandidates.resolveObject443(obj2, obj3);
                if (BotStorageController.transferringImpl(((AutoGlowstoneController)obj).botStorageController2) && obj4 != null) {
                    boolean obj7;
                    label78: {
                        LookRotation obj5 = LookRotation.between(player.getEyePosition(), (Vec3)obj4);
                        RotationController.execStep234(obj, obj2, obj5);
                        double d = BlockInteractionPosition.cappedReach((Minecraft)obj2) + 0.5;
                        if (!BlockInteractionPackets.check286((Minecraft)obj2, (BlockPos)obj3, d, obj5)) {
                            double obj6 = BlockInteractionPosition.cappedReach((Minecraft)obj2) + 0.5;
                            if (!BlockInteractionPackets.check287((Minecraft)obj2, (BlockPos)obj3, obj6, obj5)) {
                                obj7 = false;
                                break label78;
                            }
                        }

                        obj7 = true;
                    }

                    if (obj7) {
                        InteractionHand mainHand = InteractionHand.MAIN_HAND;
                        BlockInteractionPackets.swing((Minecraft)obj2, mainHand);
                    }
                }
            }

            if (!((AutoGlowstoneController)obj).enabled267 && !((AutoGlowstoneController)obj).enabled268 && ((AutoGlowstoneController)obj).enabled265) {
                EquipmentSlot chest = EquipmentSlot.CHEST;
                ItemStack itemBySlot = player.getItemBySlot(chest);
                Item elytra = Items.ELYTRA;
                if (itemBySlot.is(elytra)) {
                    boolean obj10;
                    boolean flag;
                    label68: {
                        if (((AutoGlowstoneController)obj).state349 != null) {
                            Vec3 obj8 = player.position();
                            Object obj9 = ((AutoGlowstoneController)obj).state349;
                            double d2 = obj8.distanceToSqr((Vec3)obj9);
                            int i = d2 != 0.04 ? (!Double.isNaN(d2) && !Double.isNaN(0.04) ? Double.compare(d2, 0.04) : -1) : 0;
                            if (i > 0) {
                                obj10 = true;
                                flag = true;
                                break label68;
                            }
                        }

                        obj10 = false;
                        flag = false;
                    }

                    if (!flag && player.onGround()) {
                        double fallDistance = player.fallDistance;
                        int i2 = fallDistance != 0.0 ? (!Double.isNaN(fallDistance) && !Double.isNaN(0.0) ? Double.compare(fallDistance, 0.0) : -1) : 0;
                        if (i2 <= 0) {
                            return;
                        }
                    }

                    execStep180(player, obj10);
                    if (!flag) {
                        Vec3 zero = Vec3.ZERO;
                        player.setDeltaMovement(zero);
                    }

                    return;
                }
            }
        }
    }

    public static void execStep735(Object obj, Object obj2, Object obj3) {
        LocalPlayer player = ((Minecraft)obj2).player;
        ((AutoGlowstoneController)obj).state349 = null;
        ((AutoGlowstoneController)obj).enabled267 = false;
        ((AutoGlowstoneController)obj).enabled268 = false;
        if (!player.isAlive()) {
            execStep386(obj, obj2);
        } else {
            AutoGlowstoneController.Phase obj4 = ((AutoGlowstoneController)obj).phase10;
            AutoGlowstoneController.Phase dead = AutoGlowstoneController.Phase.dead;
            if (obj4 == dead) {
                Object obj5 = ((AutoGlowstoneController)obj).state351;
                if (player == obj5) {
                    boolean obj6 = ((Minecraft)obj2).gui.screen() instanceof DeathScreen;
                    if (obj6) {
                        ((AutoGlowstoneController)obj).label364 = "Возрождаюсь";
                        return;
                    }
                }

                ((AutoGlowstoneController)obj).state351 = null;
                AutoGlowstoneController.Phase start = AutoGlowstoneController.Phase.start;
                ((AutoGlowstoneController)obj).phase10 = start;
            }

            if (KTLeaveModule.check261()) {
                GlowstoneHarvestController.abortImpl(((AutoGlowstoneController)obj).glowstoneHarvestController1, obj2);
                FireResistanceController.stopImpl(((AutoGlowstoneController)obj).fireResistanceController2, obj2);
                BotAimController.pauseImpl(((AutoGlowstoneController)obj).botAimController2);
                ((AutoGlowstoneController)obj).label364 = "KTLeave: выход из боя";
            } else if (!((String)TeleportCommandController.failureImpl(((AutoGlowstoneController)obj).teleportCommandController2)).isEmpty()) {
                Consumer onMessage = ((AutoGlowstoneController)obj).onMessage;
                Object obj7 = TeleportCommandController.failureImpl(((AutoGlowstoneController)obj).teleportCommandController2);
                onMessage.accept(obj7);
            } else {
                if (evalCheck403(obj2) && !((AutoGlowstoneController)obj).enabled269) {
                    ((AutoGlowstoneController)obj).enabled269 = true;
                    AutoGlowstoneController.Phase phase = ((AutoGlowstoneController)obj).phase10;
                    AutoGlowstoneController.Phase stash = AutoGlowstoneController.Phase.stash;
                    if (phase != stash) {
                        AutoGlowstoneController.Phase obj8 = ((AutoGlowstoneController)obj).phase10;
                        AutoGlowstoneController.Phase to_stash = AutoGlowstoneController.Phase.to_stash;
                        if (obj8 != to_stash) {
                            if (GlowstoneInventory.calcNum33(player) == 0) {
                                ((AutoGlowstoneController)obj).onMessage.accept("Скоро перезапуск анархии");
                                return;
                            }

                            execStep361(obj, obj2, obj3, "Скоро перезапуск, сдаю пыль на стеш");
                        }
                    }
                }

                Object obj9 = null;
                int i = ((AutoGlowstoneController)obj).phase10.ordinal();
                switch (i) {
                    case 0:
                        execStep227(obj, obj2, obj3);
                        break;
                    case 1:
                        execStep125(obj, player);
                        FireResistanceController.runStep301(((AutoGlowstoneController)obj).fireResistanceController2, obj2, player);
                        Object obj10 = resolveObject707(obj);
                        String str = ("Телепорт на стеш: " + obj10);
                        ((AutoGlowstoneController)obj).label364 = str;
                        if (TeleportCommandController.tickImpl(((AutoGlowstoneController)obj).teleportCommandController2, obj2)) {
                            BotStorageController.beginImpl(((AutoGlowstoneController)obj).botStorageController2);
                            ((AutoGlowstoneController)obj).count868 = 0;
                            AutoGlowstoneController.Phase stash2 = AutoGlowstoneController.Phase.stash;
                            ((AutoGlowstoneController)obj).phase10 = stash2;
                        }
                        break;
                    case 2:
                        execStep843(obj, obj2, obj3);
                        break;
                    case 3:
                        execStep125(obj, player);
                        FireResistanceController.runStep301(((AutoGlowstoneController)obj).fireResistanceController2, obj2, player);
                        Object obj11 = resolveObject707(obj);
                        String str2 = ("Телепорт в ад: " + obj11);
                        ((AutoGlowstoneController)obj).label364 = str2;
                        if (TeleportCommandController.tickImpl(((AutoGlowstoneController)obj).teleportCommandController2, obj2)) {
                            if (!evalCheck370(obj2)) {
                                Consumer onMessage2 = ((AutoGlowstoneController)obj).onMessage;
                                Object nether_homeResult = AutoGlowstoneController.Settings.nether_homeImpl(obj3);
                                String str3 = ("Хом «" + nether_homeResult + "» не в аду");
                                onMessage2.accept(str3);
                                return;
                            }

                            execStep781(obj);
                        }
                        break;
                    case 4:
                        obj9 = resolveObject601(obj, obj2, obj3);
                    case 5:
                }

                if (obj9 != null) {
                    BotAimController.targetImpl(((AutoGlowstoneController)obj).botAimController2, obj2, obj9);
                } else {
                    BotAimController.pauseImpl(((AutoGlowstoneController)obj).botAimController2);
                }
            }
        }
    }

    public static void execStep919(Object obj, Object obj2, Object obj3) {
        GlowstoneIndex.blockChangedImpl(((AutoGlowstoneController)obj).glowstoneIndex1, obj2, obj3);
    }

    public static int runStep148(Object obj) {
        return GlowstoneHarvestController.brokenImpl(((AutoGlowstoneController)obj).glowstoneHarvestController1);
    }

    public static int runStep20(Object obj) {
        return BotStorageController.depositRunsImpl(((AutoGlowstoneController)obj).botStorageController2);
    }

    public static void execStep309(Object obj, Object obj2) {
        execStep357(obj, obj2);
        GlowstoneIndex.resetImpl(((AutoGlowstoneController)obj).glowstoneIndex1);
        GlowstoneChunkMemory.saveImpl(((AutoGlowstoneController)obj).glowstoneChunkMemory1);
        AutoGlowstoneController.Phase start = AutoGlowstoneController.Phase.start;
        ((AutoGlowstoneController)obj).phase10 = start;
        ((AutoGlowstoneController)obj).label364 = "Выключен";
    }

    public static int runStep39(Object obj) {
        EquipmentSlot chest = EquipmentSlot.CHEST;
        ItemStack itemBySlot = ((LocalPlayer)obj).getItemBySlot(chest);
        Item elytra = Items.ELYTRA;
        boolean flag = itemBySlot.is(elytra);
        int i;
        if (flag) {
            i = GlowstoneInventory.computeIndex128(itemBySlot);
        } else {
            i = 0;
        }

        return i;
    }

    public static void execStep929(Object obj, Object obj2) {
        execStep357(obj, obj2);
        GlowstoneHarvestController.resetImpl(((AutoGlowstoneController)obj).glowstoneHarvestController1, obj2);
        GlowstoneHarvestController.reset_counterImpl(((AutoGlowstoneController)obj).glowstoneHarvestController1);
        GlowstoneExplorationPlanner.resetImpl(((AutoGlowstoneController)obj).glowstoneExplorationPlanner1);
        GlowstoneIndex.resetImpl(((AutoGlowstoneController)obj).glowstoneIndex1);
        ((AutoGlowstoneController)obj).entries98.clear();
        AutoGlowstoneController.Phase start = AutoGlowstoneController.Phase.start;
        ((AutoGlowstoneController)obj).phase10 = start;
        ((AutoGlowstoneController)obj).enabled269 = false;
        ((AutoGlowstoneController)obj).state351 = null;
        ((AutoGlowstoneController)obj).count869 = 0;
        ((AutoGlowstoneController)obj).count867 = 0;
        ((AutoGlowstoneController)obj).enabled264 = false;
        ((AutoGlowstoneController)obj).stamp253 = 0L;
        ((AutoGlowstoneController)obj).count866 = 0;
        ((AutoGlowstoneController)obj).state348 = null;
        ((AutoGlowstoneController)obj).enabled266 = false;
        boolean flag;
        if (((Minecraft)obj2).player != null && ((Minecraft)obj2).player.getAbilities().mayfly) {
            flag = true;
        } else {
            flag = false;
        }

        ((AutoGlowstoneController)obj).enabled265 = flag;
        ((AutoGlowstoneController)obj).label364 = "Запуск";
    }

    public static boolean runStep5(Object obj) {
        return BotStorageController.transferringImpl(((AutoGlowstoneController)obj).botStorageController2);
    }

    public static int runStep215(Object obj) {
        return GlowstoneChunkMemory.exploredImpl(((AutoGlowstoneController)obj).glowstoneChunkMemory1);
    }

    public static boolean runStep293(Object obj) {
        return BotFlightModifierController.modifierActiveImpl(((AutoGlowstoneController)obj).botFlightModifierController2);
    }

    public static int runStep262(Object obj) {
        return GlowstoneInventory.computeIndex127(((LocalPlayer)obj).inventoryMenu, 9, 45);
    }

    public static void execStep109(Object obj, Object obj2) {
        BotAimController.interpolateFrameImpl(((AutoGlowstoneController)obj).botAimController2, obj2);
    }

    public static int runStep68(Object obj) {
        return GlowstoneIndex.countImpl(((AutoGlowstoneController)obj).glowstoneIndex1);
    }

    public static int runStep268(Object obj) {
        return GlowstoneChunkMemory.leftoversImpl(((AutoGlowstoneController)obj).glowstoneChunkMemory1);
    }

    public static Object resolveObject229(Object obj, Object obj2, Object obj3, double d) {
        if (((AutoGlowstoneController)obj).state349 == null) {
            return obj3;
        }

        Vec3 obj4 = ((LocalPlayer)obj2).position();
        if (((AutoGlowstoneController)obj).enabled267) {
            double y = ((Vec3)obj3).y;
            double d2 = -0.04;
            double d3 = Math.min(y, d2);
            return new Vec3(0.0, d3, 0.0);
        }

        if (((AutoGlowstoneController)obj).enabled268) {
            double x = ((Vec3)((AutoGlowstoneController)obj).state349).x;
            double y2 = obj4.y;
            double z = ((Vec3)((AutoGlowstoneController)obj).state349).z;
            Vec3 vec3 = new Vec3(x, y2, z);
            double d4 = Math.min(d, 0.2);
            Vec3 vec = FixedDepthRouteGeometry.cappedDelta(obj4, vec3, d4);
            double x2 = vec.x;
            double y3 = ((Vec3)obj3).y;
            double z2 = vec.z;
            return new Vec3(x2, y3, z2);
        }

        Object obj5 = ((AutoGlowstoneController)obj).state349;
        double d5 = obj4.distanceToSqr((Vec3)obj5);
        int i = d5 != 1.0E-6 ? (!Double.isNaN(d5) && !Double.isNaN(1.0E-6) ? Double.compare(d5, 1.0E-6) : 1) : 0;
        if (i < 0) {
            return Vec3.ZERO;
        }

        WaypointProgressTracker obj6 = ((AutoGlowstoneController)obj).waypointProgressTracker;
        Object obj7 = ((AutoGlowstoneController)obj).state349;
        Object waypointResult = WaypointProgressTracker.waypointImpl(obj6, obj2, obj7);
        Vec3 vec2 = FixedDepthRouteGeometry.cappedDelta(obj4, (Vec3)waypointResult, d);
        AABB boundingBox = ((LocalPlayer)obj2).getBoundingBox();
        if (!CollisionPathPlanner.containsHazard(((LocalPlayer)obj2).level(), boundingBox)) {
            Level obj8 = ((LocalPlayer)obj2).level();
            AABB box = boundingBox.move(vec2);
            if (CollisionPathPlanner.containsHazard(obj8, box)) {
                WaypointProgressTracker.replanImpl(((AutoGlowstoneController)obj).waypointProgressTracker);
                return Vec3.ZERO;
            }
        }

        return vec2;
    }

    public static void execStep734(Object obj, Object obj2, Object obj3) {
        label45: {
            BotStorageController.onPacketImpl(((AutoGlowstoneController)obj).botStorageController2, obj2, obj3);
            boolean flag = obj3 instanceof ClientboundSetHealthPacket;
            if (flag) {
                float health = ((ClientboundSetHealthPacket)obj3).getHealth();
                int i = health != 0.0F ? (!Float.isNaN(health) && !Float.isNaN(0.0F) ? Float.compare(health, 0.0F) : 1) : 0;
                if (i <= 0) {
                    break label45;
                }
            }

            boolean obj4 = obj3 instanceof ClientboundPlayerCombatKillPacket;
            if (obj4) {
                int obj5 = ((ClientboundPlayerCombatKillPacket)obj3).playerId();
                int id = ((Minecraft)obj2).player.getId();
                if (obj5 == id) {
                    break label45;
                }
            }

            boolean obj6 = obj3 instanceof ClientboundPlayerAbilitiesPacket;
            if (obj6) {
                boolean fly = ((ClientboundPlayerAbilitiesPacket)obj3).canFly();
                ((AutoGlowstoneController)obj).enabled265 = fly;
                return;
            }

            boolean obj7 = obj3 instanceof ClientboundRespawnPacket;
            if (obj7) {
                GlowstoneIndex.resetImpl(((AutoGlowstoneController)obj).glowstoneIndex1);
                WaypointProgressTracker.resetImpl(((AutoGlowstoneController)obj).waypointProgressTracker);
                GlowstoneExplorationPlanner.drop_goalImpl(((AutoGlowstoneController)obj).glowstoneExplorationPlanner1);
                ((AutoGlowstoneController)obj).state350 = null;
                boolean mayfly = ((Minecraft)obj2).player.getAbilities().mayfly;
                ((AutoGlowstoneController)obj).enabled265 = mayfly;
                return;
            }

            boolean obj8 = obj3 instanceof ClientboundPlayerPositionPacket;
            if (obj8) {
                TeleportCommandController obj9 = ((AutoGlowstoneController)obj).teleportCommandController2;
                Vec3 vec = ((Minecraft)obj2).player.position();
                TeleportCommandController.onPositionCorrectionImpl(obj9, vec);
                WaypointProgressTracker.replanImpl(((AutoGlowstoneController)obj).waypointProgressTracker);
            }

            return;
        }

        execStep386(obj, obj2);
    }

    public static void execStep388(Object obj, Object obj2) {
        FireResistanceController.execStep698(((AutoGlowstoneController)obj).fireResistanceController2, obj2);
    }

    public static void execStep125(Object obj, Object obj2) {
        Vec3 obj3 = ((LocalPlayer)obj2).position();
        ((AutoGlowstoneController)obj).state349 = obj3;
    }

    public static void execStep180(Object obj, boolean flag) {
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

    public static void execStep227(Object obj, Object obj2, Object obj3) {
        LocalPlayer obj4 = ((Minecraft)obj2).player;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        ItemStack itemBySlot = obj4.getItemBySlot(chest);
        int elytra_thresholdResult = AutoGlowstoneController.Settings.elytra_thresholdImpl(obj3);
        boolean flag = GlowstoneInventory.check166(itemBySlot, elytra_thresholdResult);
        int i = GlowstoneInventory.calcNum33(obj4);
        boolean flag2;
        if (FireResistanceController.potions(obj4) == 0 && FireResistanceController.left(obj4) <= 1800) {
            flag2 = true;
        } else {
            flag2 = false;
        }

        if (evalCheck370(obj2)) {
            if (flag) {
                int deposit_stacksResult = AutoGlowstoneController.Settings.deposit_stacksImpl(obj3);
                if (!GlowstoneInventory.check162(i, deposit_stacksResult) && evalCheck127(obj4) && !flag2) {
                    execStep781(obj);
                    return;
                }
            }

            execStep361(obj, obj2, obj3, "Начинаю со стеша");
        } else {
            int obj5 = FireResistanceController.potions(obj4);
            elytra_thresholdResult = AutoGlowstoneController.Settings.fire_stockImpl(obj3);
            boolean flag3;
            if (obj5 < elytra_thresholdResult
                || runStep262(obj4) == 0 && !BotFlightModifierController.modifierActiveImpl(((AutoGlowstoneController)obj).botFlightModifierController2)) {
                flag3 = true;
            } else {
                flag3 = false;
            }

            if (flag && i <= 0 && !flag3) {
                execStep592(obj, obj2, obj3, "Телепорт в ад");
            } else {
                execStep361(obj, obj2, obj3, "Начинаю со стеша");
            }
        }
    }

    public static void execStep357(Object obj, Object obj2) {
        GlowstoneHarvestController.abortImpl(((AutoGlowstoneController)obj).glowstoneHarvestController1, obj2);
        BotStorageController.cancelImpl(((AutoGlowstoneController)obj).botStorageController2, obj2);
        TeleportCommandController.cancelImpl(((AutoGlowstoneController)obj).teleportCommandController2);
        WaypointProgressTracker.resetImpl(((AutoGlowstoneController)obj).waypointProgressTracker);
        FireResistanceController.stopImpl(((AutoGlowstoneController)obj).fireResistanceController2, obj2);
        BotFlightModifierController.cancelImpl(((AutoGlowstoneController)obj).botFlightModifierController2);
        BotAimController.resetImpl(((AutoGlowstoneController)obj).botAimController2);
        RotationController.release(obj);
        ((AutoGlowstoneController)obj).state349 = null;
        ((AutoGlowstoneController)obj).enabled267 = false;
        ((AutoGlowstoneController)obj).enabled268 = false;
        ((AutoGlowstoneController)obj).state350 = null;
    }

    public static void execStep361(Object obj, Object obj2, Object obj3, Object obj4) {
        AutoGlowstoneController.Phase obj5 = ((AutoGlowstoneController)obj).phase10;
        AutoGlowstoneController.Phase mining = AutoGlowstoneController.Phase.mining;
        if (obj5 == mining && !((AutoGlowstoneController)obj).enabled269) {
            boolean elapsed = MillisTimer.hasElapsedImpl(((AutoGlowstoneController)obj).millisTimer14, 20000L);
            int i;
            if (elapsed) {
                i = 0;
            } else {
                i = ((AutoGlowstoneController)obj).count867 + 1;
            }

            ((AutoGlowstoneController)obj).count867 = i;
            if (((AutoGlowstoneController)obj).count867 >= 2) {
                Consumer onMessage = ((AutoGlowstoneController)obj).onMessage;
                String str = ("Стеш не помогает, снова на стеш сразу после ада: " + obj4);
                onMessage.accept(str);
                return;
            }
        }

        GlowstoneHarvestController.abortImpl(((AutoGlowstoneController)obj).glowstoneHarvestController1, obj2);
        BotStorageController.cancelImpl(((AutoGlowstoneController)obj).botStorageController2, obj2);
        WaypointProgressTracker.resetImpl(((AutoGlowstoneController)obj).waypointProgressTracker);
        TeleportCommandController.cancelImpl(((AutoGlowstoneController)obj).teleportCommandController2);
        ((AutoGlowstoneController)obj).label364 = (String)obj4;
        Object obj6 = state346;
        Object[] args = new Object[]{obj4, null, null};
        Integer i2 = GlowstoneInventory.calcNum33(((Minecraft)obj2).player);
        args[1] = i2;
        Integer i3 = runStep39(((Minecraft)obj2).player);
        args[2] = i3;
        ((Logger)obj6).info("На стеш: {} (пыль {}, элитры {})", args);
        if (runStep159(obj2, obj3)) {
            BotStorageController.beginImpl(((AutoGlowstoneController)obj).botStorageController2);
            ((AutoGlowstoneController)obj).count868 = 0;
            AutoGlowstoneController.Phase stash = AutoGlowstoneController.Phase.stash;
            ((AutoGlowstoneController)obj).phase10 = stash;
        } else {
            TeleportCommandController obj7 = ((AutoGlowstoneController)obj).teleportCommandController2;
            Object stash_homeResult = AutoGlowstoneController.Settings.stash_homeImpl(obj3);
            String str2 = ("clan home " + stash_homeResult);
            BooleanSupplier booleanSupplier = resolveBooleanSupplier9((Minecraft)obj2, (AutoGlowstoneController.Settings)obj3);
            TeleportCommandController.beginImpl(obj7, obj2, str2, booleanSupplier);
            AutoGlowstoneController.Phase to_stash = AutoGlowstoneController.Phase.to_stash;
            ((AutoGlowstoneController)obj).phase10 = to_stash;
        }
    }

    public static void execStep386(Object obj, Object obj2) {
        AutoGlowstoneController.Phase obj3 = ((AutoGlowstoneController)obj).phase10;
        AutoGlowstoneController.Phase dead = AutoGlowstoneController.Phase.dead;
        if (obj3 != dead) {
            long obj4 = System.currentTimeMillis();
            List list = ((AutoGlowstoneController)obj).entries98;
            Predicate pred = resolvePredicate168(obj4);
            list.removeIf(pred);
            List list2 = ((AutoGlowstoneController)obj).entries98;
            Long l = obj4;
            list2.add(l);
            Object obj5 = state346;
            Object[] args = new Object[3];
            Integer i = ((AutoGlowstoneController)obj).entries98.size();
            args[0] = i;
            AutoGlowstoneController.Phase phase = ((AutoGlowstoneController)obj).phase10;
            args[1] = phase;
            String str = ((AutoGlowstoneController)obj).label364;
            args[2] = str;
            ((Logger)obj5).info("Смерть ({} за 15 минут), фаза {}, статус: {}", args);
            if (((AutoGlowstoneController)obj).entries98.size() >= 3) {
                ((AutoGlowstoneController)obj).onMessage.accept("Три смерти за 15 минут");
            } else {
                execStep357(obj, obj2);
                AutoGlowstoneController.Phase dead2 = AutoGlowstoneController.Phase.dead;
                ((AutoGlowstoneController)obj).phase10 = dead2;
                LocalPlayer player = ((Minecraft)obj2).player;
                ((AutoGlowstoneController)obj).state351 = player;
                ((AutoGlowstoneController)obj).label364 = "Смерть, возрождаюсь";
                ((Minecraft)obj2).player.respawn();
            }
        }
    }

    public static boolean runStep159(Object obj, Object obj2) {
        if (evalCheck370(obj)) {
            return false;
        }

        Object loot_labelResult = AutoGlowstoneController.Settings.loot_labelImpl(obj2);
        Object supply_labelResult = AutoGlowstoneController.Settings.supply_labelImpl(obj2);
        return BotStorageController.nearby((Minecraft)obj, (String)loot_labelResult, (String)supply_labelResult, 64.0);
    }

    public static Object resolveObject601(Object obj, Object obj2, Object obj3) {
        LocalPlayer player = ((Minecraft)obj2).player;
        if (!evalCheck370(obj2)) {
            AutoGlowstoneController.Phase start = AutoGlowstoneController.Phase.start;
            ((AutoGlowstoneController)obj).phase10 = start;
            ((AutoGlowstoneController)obj).label364 = "Оказался не в аду";
            return null;
        }

        GlowstoneIndex obj4 = ((AutoGlowstoneController)obj).glowstoneIndex1;
        ClientLevel level = ((Minecraft)obj2).level;
        GlowstoneIndex.tickImpl(obj4, level);
        GlowstoneChunkMemory glowstoneChunkMemory = ((AutoGlowstoneController)obj).glowstoneChunkMemory1;
        Object obj5 = ClientPaths.resolveObject47(obj2, obj3);
        GlowstoneChunkMemory.bindImpl(glowstoneChunkMemory, obj5);
        GlowstoneChunkMemory glowstoneChunkMemory2 = ((AutoGlowstoneController)obj).glowstoneChunkMemory1;
        Object chunk_keysResult = GlowstoneIndex.chunk_keysImpl(((AutoGlowstoneController)obj).glowstoneIndex1);
        GlowstoneChunkMemory.syncImpl(glowstoneChunkMemory2, chunk_keysResult);
        if (MillisTimer.pollImpl(((AutoGlowstoneController)obj).millisTimer12, 1000L)) {
            execStep922(obj, obj2);
        }

        GlowstoneChunkMemory.tick_saveImpl(((AutoGlowstoneController)obj).glowstoneChunkMemory1);
        EquipmentSlot chest = EquipmentSlot.CHEST;
        ItemStack itemBySlot = player.getItemBySlot(chest);
        int i = GlowstoneInventory.calcNum33(player);
        int elytra_thresholdResult = AutoGlowstoneController.Settings.elytra_thresholdImpl(obj3);
        if (!GlowstoneInventory.check166(itemBySlot, elytra_thresholdResult)) {
            Item elytra = Items.ELYTRA;
            boolean flag = itemBySlot.is(elytra);
            String str;
            if (flag) {
                int obj6 = runStep39(player);
                str = ("Элитры износились (" + obj6 + "), еду на стеш");
            } else {
                str = "Нет элитр, еду на стеш";
            }

            execStep361(obj, obj2, obj3, str);
            return null;
        } else {
            int deposit_stacksResult = AutoGlowstoneController.Settings.deposit_stacksImpl(obj3);
            if (GlowstoneInventory.check162(i, deposit_stacksResult)) {
                String obj7 = ("Набрал " + i + " пыли, еду на стеш");
                execStep361(obj, obj2, obj3, obj7);
                return null;
            }

            if (!evalCheck127(player)) {
                execStep361(obj, obj2, obj3, "Инвентарь заполнен, еду на стеш");
                return null;
            }

            if (FireResistanceController.potions(player) == 0
                && FireResistanceController.left(player) <= 1800
                && !FireResistanceController.runStep246(((AutoGlowstoneController)obj).fireResistanceController2)) {
                execStep361(obj, obj2, obj3, "Кончились зелья огнестойкости, еду на стеш");
                return null;
            }

            if (!((AutoGlowstoneController)obj).enabled265) {
                GlowstoneHarvestController.abortImpl(((AutoGlowstoneController)obj).glowstoneHarvestController1, obj2);
                FireResistanceController.stopImpl(((AutoGlowstoneController)obj).fireResistanceController2, obj2);
                Object obj8 = BotFlightModifierController.tickImpl(((AutoGlowstoneController)obj).botFlightModifierController2, obj2, false);
                BotFlightModifierController.State failed = BotFlightModifierController.State.failed;
                if (obj8 == failed) {
                    Consumer onMessage = ((AutoGlowstoneController)obj).onMessage;
                    Object obj9 = BotFlightModifierController.failureImpl(((AutoGlowstoneController)obj).botFlightModifierController2);
                    onMessage.accept(obj9);
                    return null;
                }

                BotFlightModifierController.State missing_modifier = BotFlightModifierController.State.missing_modifier;
                if (obj8 == missing_modifier) {
                    if (((AutoGlowstoneController)obj).enabled266) {
                        Consumer onMessage2 = ((AutoGlowstoneController)obj).onMessage;
                        Object supply_labelResult = AutoGlowstoneController.Settings.supply_labelImpl(obj3);
                        String str2 = ("Нет модификатора полёта: в инвентаре пусто, в «" + supply_labelResult + "» не было");
                        onMessage2.accept(str2);
                    } else {
                        execStep361(obj, obj2, obj3, "Нет модификатора полёта, еду на стеш");
                    }

                    return null;
                } else {
                    Object statusResult = BotFlightModifierController.statusImpl(((AutoGlowstoneController)obj).botFlightModifierController2);
                    ((AutoGlowstoneController)obj).label364 = (String)statusResult;
                    return null;
                }
            } else {
                BotFlightModifierController.tickImpl(((AutoGlowstoneController)obj).botFlightModifierController2, obj2, true);
                if (FireResistanceController.runStep301(((AutoGlowstoneController)obj).fireResistanceController2, obj2, player)) {
                    GlowstoneHarvestController.abortImpl(((AutoGlowstoneController)obj).glowstoneHarvestController1, obj2);
                    execStep125(obj, player);
                    ((AutoGlowstoneController)obj).label364 = "Пью огнестойкость";
                    return null;
                }

                execStep726(obj, player);
                if (evalCheck26(obj, obj2, player)) {
                    execStep125(obj, player);
                    ((AutoGlowstoneController)obj).label364 = "Выкидываю мусор";
                    return null;
                }

                GlowstoneHarvestController obj10 = ((AutoGlowstoneController)obj).glowstoneHarvestController1;
                GlowstoneIndex glowstoneIndex = ((AutoGlowstoneController)obj).glowstoneIndex1;
                boolean stalledResult = WaypointProgressTracker.stalledImpl(((AutoGlowstoneController)obj).waypointProgressTracker, 5000L);
                Object tickResult = GlowstoneHarvestController.tickImpl(obj10, obj2, glowstoneIndex, stalledResult);
                if (tickResult != null) {
                    GlowstoneExplorationPlanner.drop_goalImpl(((AutoGlowstoneController)obj).glowstoneExplorationPlanner1);
                    MillisTimer.resetImpl(((AutoGlowstoneController)obj).millisTimer11);
                    Object destinationResult = GlowstoneHarvestController.Plan.destinationImpl(tickResult);
                    ((AutoGlowstoneController)obj).state349 = destinationResult;
                    boolean standingResult = GlowstoneHarvestController.Plan.standingImpl(tickResult);
                    ((AutoGlowstoneController)obj).enabled267 = standingResult;
                    Object statusResult2 = GlowstoneHarvestController.Plan.statusImpl(tickResult);
                    ((AutoGlowstoneController)obj).label364 = (String)statusResult2;
                    return GlowstoneHarvestController.Plan.lookImpl(tickResult);
                }

                GlowstoneExplorationPlanner obj11 = ((AutoGlowstoneController)obj).glowstoneExplorationPlanner1;
                ClientLevel level2 = ((Minecraft)obj2).level;
                GlowstoneChunkMemory glowstoneChunkMemory3 = ((AutoGlowstoneController)obj).glowstoneChunkMemory1;
                boolean stalledResult2 = WaypointProgressTracker.stalledImpl(((AutoGlowstoneController)obj).waypointProgressTracker, 6000L);
                Object tickResult2 = GlowstoneExplorationPlanner.tickImpl(obj11, level2, player, glowstoneChunkMemory3, stalledResult2);
                if (tickResult2 != null) {
                    MillisTimer.resetImpl(((AutoGlowstoneController)obj).millisTimer11);
                    ((AutoGlowstoneController)obj).state349 = tickResult2;
                    boolean flag2 = GlowstoneIndex.scanningImpl(((AutoGlowstoneController)obj).glowstoneIndex1);
                    String str3;
                    if (flag2) {
                        str3 = "Сканирую чанки";
                    } else {
                        str3 = "Разведка: лечу в неосмотренные места";
                    }

                    ((AutoGlowstoneController)obj).label364 = str3;
                    return null;
                } else {
                    execStep125(obj, player);
                    if (GlowstoneIndex.scanningImpl(((AutoGlowstoneController)obj).glowstoneIndex1)) {
                        MillisTimer.resetImpl(((AutoGlowstoneController)obj).millisTimer11);
                        ((AutoGlowstoneController)obj).label364 = "Сканирую чанки";
                        return null;
                    }

                    ((AutoGlowstoneController)obj).label364 = "Нет свободного пути для разведки";
                    if (MillisTimer.hasElapsedImpl(((AutoGlowstoneController)obj).millisTimer11, 30000L)) {
                        execStep592(obj, obj2, obj3, "Застрял, возвращаюсь на хом в аду");
                    }

                    return null;
                }
            }
        }
    }

    public static void execStep781(Object obj) {
        AutoGlowstoneController.Phase mining = AutoGlowstoneController.Phase.mining;
        ((AutoGlowstoneController)obj).phase10 = mining;
        MillisTimer.resetImpl(((AutoGlowstoneController)obj).millisTimer14);
        BotFlightModifierController.resetImpl(((AutoGlowstoneController)obj).botFlightModifierController2);
        MillisTimer.resetImpl(((AutoGlowstoneController)obj).millisTimer11);
        WaypointProgressTracker.resetImpl(((AutoGlowstoneController)obj).waypointProgressTracker);
        GlowstoneExplorationPlanner.drop_goalImpl(((AutoGlowstoneController)obj).glowstoneExplorationPlanner1);
        int i = ((AutoGlowstoneController)obj).count869 + 1;
        ((AutoGlowstoneController)obj).count869 = i;
    }

    public static void execStep843(Object obj, Object obj2, Object obj3) {
        LocalPlayer player = ((Minecraft)obj2).player;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        ItemStack itemBySlot = player.getItemBySlot(chest);
        Item elytra = Items.ELYTRA;
        boolean flag = itemBySlot.is(elytra);
        if (FireResistanceController.runStep246(((AutoGlowstoneController)obj).fireResistanceController2)
            && FireResistanceController.runStep301(((AutoGlowstoneController)obj).fireResistanceController2, obj2, player)) {
            execStep125(obj, player);
            ((AutoGlowstoneController)obj).label364 = "Пью огнестойкость";
        } else {
            if (!((AutoGlowstoneController)obj).enabled265
                && flag
                && ((AutoGlowstoneController)obj).count868 < 3
                && MillisTimer.pollImpl(((AutoGlowstoneController)obj).millisTimer10, 2500L)) {
                QueuedCommandScheduler.sendDirect(player.connection, "fly", (Runnable)null);
                int i = ((AutoGlowstoneController)obj).count868 + 1;
                ((AutoGlowstoneController)obj).count868 = i;
            }

            boolean obj4 = ((AutoGlowstoneController)obj).enabled265;
            boolean flag2 = !obj4 || !flag;
            ((AutoGlowstoneController)obj).enabled268 = flag2;
            BotStorageController botStorageController = ((AutoGlowstoneController)obj).botStorageController2;
            Object loot_labelResult = AutoGlowstoneController.Settings.loot_labelImpl(obj3);
            Object supply_labelResult = AutoGlowstoneController.Settings.supply_labelImpl(obj3);
            int elytra_thresholdResult = AutoGlowstoneController.Settings.elytra_thresholdImpl(obj3);
            int fire_stockResult = AutoGlowstoneController.Settings.fire_stockImpl(obj3);
            BotStorageController.tickImpl(botStorageController, obj2, loot_labelResult, supply_labelResult, elytra_thresholdResult, fire_stockResult);
            if (!((String)BotStorageController.failureImpl(((AutoGlowstoneController)obj).botStorageController2)).isEmpty()) {
                Consumer onMessage = ((AutoGlowstoneController)obj).onMessage;
                Object obj5 = BotStorageController.failureImpl(((AutoGlowstoneController)obj).botStorageController2);
                onMessage.accept(obj5);
            } else {
                Object obj6 = BotStorageController.destinationImpl(((AutoGlowstoneController)obj).botStorageController2);
                ((AutoGlowstoneController)obj).state349 = obj6;
                Object statusResult = BotStorageController.statusImpl(((AutoGlowstoneController)obj).botStorageController2);
                ((AutoGlowstoneController)obj).label364 = (String)statusResult;
                Object obj7 = BotStorageController.targetImpl(((AutoGlowstoneController)obj).botStorageController2);
                if (obj7 != null) {
                    Object obj8 = InteractionPositionCandidates.resolveObject443(obj2, obj7);
                    if (obj8 != null) {
                        LookRotation obj9 = LookRotation.between(player.getEyePosition(), (Vec3)obj8);
                        RotationController.execStep234(obj, obj2, obj9);
                        ((AutoGlowstoneController)obj).state350 = obj7;
                    }
                }

                if (BotStorageController.completeImpl(((AutoGlowstoneController)obj).botStorageController2)) {
                    if (!((String)BotStorageController.warningImpl(((AutoGlowstoneController)obj).botStorageController2)).isEmpty()) {
                        Object obj10 = state346;
                        Object obj11 = BotStorageController.warningImpl(((AutoGlowstoneController)obj).botStorageController2);
                        ((Logger)obj10).info((String)obj11);
                        Object obj12 = BotStorageController.warningImpl(((AutoGlowstoneController)obj).botStorageController2);
                        MutableComponent component = Component.literal(("AutoGlowstone: " + obj12));
                        player.sendOverlayMessage(component);
                    }

                    boolean obj13 = BotStorageController.missingFlightModifierImpl(((AutoGlowstoneController)obj).botStorageController2);
                    ((AutoGlowstoneController)obj).enabled266 = obj13;
                    BotStorageController.cancelImpl(((AutoGlowstoneController)obj).botStorageController2, obj2);
                    if (((AutoGlowstoneController)obj).enabled269) {
                        ((AutoGlowstoneController)obj).onMessage.accept("Пыль сложена, анархия скоро перезапустится");
                    } else if (!evalCheck127(player)) {
                        ((AutoGlowstoneController)obj).onMessage.accept("Инвентарь забит не пылью, некуда добывать — освободи место");
                    } else {
                        execStep592(obj, obj2, obj3, "Стеш обслужен, телепорт в ад");
                    }
                }
            }
        }
    }

    public static boolean evalCheck370(Object obj) {
        if (((Minecraft)obj).level == null) {
            return false;
        }

        ResourceKey obj2 = ((Minecraft)obj).level.dimension();
        ResourceKey nether = Level.NETHER;
        return obj2 == nether;
    }

    public static Object resolveObject707(Object obj) {
        Object commandResult = TeleportCommandController.commandImpl(((AutoGlowstoneController)obj).teleportCommandController2);
        int i = TeleportCommandController.attemptsImpl(((AutoGlowstoneController)obj).teleportCommandController2);
        String str = ("/" + commandResult + ", попытка " + i + " из 4");
        if (!((String)TeleportCommandController.lastChatImpl(((AutoGlowstoneController)obj).teleportCommandController2)).isEmpty()) {
            Object obj2 = TeleportCommandController.lastChatImpl(((AutoGlowstoneController)obj).teleportCommandController2);
            str = (str + " — «" + obj2 + "»");
        }

        return str;
    }

    public static boolean evalCheck403(Object obj) {
        Stream obj2 = ((BossHealthOverlayAccessor)((Minecraft)obj).gui.hud.getBossOverlay()).veylance$events().values().stream();
        Predicate pred = resolvePredicate184();
        return obj2.anyMatch(pred);
    }

    public static boolean evalCheck26(Object obj, Object obj2, Object obj3) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        boolean flag;
        if (inventoryMoveModule != null
            && (InventoryMoveModule.runStep384(inventoryMoveModule) || InventoryMoveModule.runStep33(inventoryMoveModule, obj3))) {
            flag = true;
        } else {
            flag = false;
        }

        AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
        boolean flag2;
        if (containerMenu == inventoryMenu && ((LocalPlayer)obj3).inventoryMenu.getCarried().isEmpty() && ((Minecraft)obj2).gui.screen() == null) {
            flag2 = true;
        } else {
            flag2 = false;
        }

        int obj4;
        if (flag2) {
            obj4 = GlowstoneInventory.computeIndex126(((LocalPlayer)obj3).inventoryMenu, 9, 45);
        } else {
            obj4 = -1;
        }

        if (((AutoGlowstoneController)obj).enabled264) {
            if (MillisTimer.hasElapsedImpl(((AutoGlowstoneController)obj).millisTimer15, 4000L)) {
                ((AutoGlowstoneController)obj).enabled264 = false;
                long l = System.currentTimeMillis() + 15000L;
                ((AutoGlowstoneController)obj).stamp253 = l;
                return false;
            }

            if (obj4 < 0 && !flag) {
                ((AutoGlowstoneController)obj).enabled264 = false;
                return false;
            }
        } else {
            if (obj4 < 0) {
                return false;
            }

            if (((AutoGlowstoneController)obj).count866 < 4) {
                return false;
            }

            if (GlowstoneHarvestController.diggingImpl(((AutoGlowstoneController)obj).glowstoneHarvestController1, obj2)) {
                return false;
            }

            if (FireResistanceController.runStep246(((AutoGlowstoneController)obj).fireResistanceController2)) {
                return false;
            }

            long obj5 = System.currentTimeMillis();
            long l2 = ((AutoGlowstoneController)obj).stamp253;
            if (Long.compare(obj5, l2) < 0) {
                return false;
            }

            ((AutoGlowstoneController)obj).enabled264 = true;
            MillisTimer.resetImpl(((AutoGlowstoneController)obj).millisTimer15);
        }

        if (obj4 >= 0 && !flag && MillisTimer.hasElapsedImpl(((AutoGlowstoneController)obj).millisTimer13, 300L)) {
            Runnable obj6 = resolveRunnable51((Minecraft)obj2, obj4, (LocalPlayer)obj3);
            if (InventoryTransactions.run((Minecraft)obj2, obj6)) {
                MillisTimer.resetImpl(((AutoGlowstoneController)obj).millisTimer13);
            }
        }

        return true;
    }

    public static boolean evalCheck127(Object obj) {
        return GlowstoneInventory.check168(((LocalPlayer)obj).inventoryMenu, 9, 45);
    }

    public static void execStep592(Object obj, Object obj2, Object obj3, Object obj4) {
        GlowstoneHarvestController.abortImpl(((AutoGlowstoneController)obj).glowstoneHarvestController1, obj2);
        BotStorageController.cancelImpl(((AutoGlowstoneController)obj).botStorageController2, obj2);
        WaypointProgressTracker.resetImpl(((AutoGlowstoneController)obj).waypointProgressTracker);
        TeleportCommandController teleportCommandController = ((AutoGlowstoneController)obj).teleportCommandController2;
        Object nether_homeResult = AutoGlowstoneController.Settings.nether_homeImpl(obj3);
        String str = ("home " + nether_homeResult);
        BooleanSupplier booleanSupplier = resolveBooleanSupplier45();
        TeleportCommandController.beginImpl(teleportCommandController, obj2, str, booleanSupplier);
        AutoGlowstoneController.Phase to_nether = AutoGlowstoneController.Phase.to_nether;
        ((AutoGlowstoneController)obj).phase10 = to_nether;
        ((AutoGlowstoneController)obj).label364 = (String)obj4;
    }

    public static void execStep726(Object obj, Object obj2) {
        Vec3 obj3;
        int i2;
        label25: {
            obj3 = ((LocalPlayer)obj2).position();
            if (((AutoGlowstoneController)obj).state348 != null) {
                Object obj4 = ((AutoGlowstoneController)obj).state348;
                double d = obj3.distanceToSqr((Vec3)obj4);
                int i = d != 0.0025000000000000005
                    ? (!Double.isNaN(d) && !Double.isNaN(0.0025000000000000005) ? Double.compare(d, 0.0025000000000000005) : 1)
                    : 0;
                if (i < 0) {
                    i2 = ((AutoGlowstoneController)obj).count866 + 1;
                    break label25;
                }
            }

            i2 = 0;
        }

        ((AutoGlowstoneController)obj).count866 = i2;
        ((AutoGlowstoneController)obj).state348 = obj3;
    }

    public static void execStep922(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        Object live_chunksResult = GlowstoneChunkMemory.live_chunksImpl(((AutoGlowstoneController)obj).glowstoneChunkMemory1);

        for (Object obj5 : new ArrayList((Collection)live_chunksResult)) {
            long obj6 = (Long)obj5;
            boolean[] flags = new boolean[]{false};
            GlowstoneIndex glowstoneIndex = ((AutoGlowstoneController)obj3).glowstoneIndex1;
            Consumer consumer = resolveConsumer11((AutoGlowstoneController)obj3, flags, (Minecraft)obj4);
            GlowstoneIndex.each_inImpl(glowstoneIndex, obj6, consumer);
            GlowstoneChunkMemory glowstoneChunkMemory = ((AutoGlowstoneController)obj3).glowstoneChunkMemory1;
            boolean flag = flags[0];
            GlowstoneChunkMemory.evaluateImpl(glowstoneChunkMemory, obj6, flag);
        }
    }

    public static Predicate<Long> makeReturn516(long l) {
        return (_p0) -> AutoGlowstoneController.readValue1161(l, (Long)_p0);
    }

    public static BooleanSupplier makeReturn517(Minecraft mc, AutoGlowstoneController.Settings settings) {
        return () -> AutoGlowstoneController.readValue1162(mc, settings);
    }

    public static Runnable makeReturn518(Minecraft mc, int i, LocalPlayer player) {
        return () -> { AutoGlowstoneController.writeValue881(mc, i, player); };
    }

    public static Consumer<BlockPos> makeReturn519(AutoGlowstoneController autoGlowstoneController, boolean[] flags, Minecraft mc) {
        return (_p0) -> { AutoGlowstoneController.writeValue882(autoGlowstoneController, flags, mc, (BlockPos)_p0); };
    }

    public static boolean readValue1161(long l, Long l2) {
        return lmb_died_0(l, l2);
    }

    public static boolean readValue1162(Minecraft mc, AutoGlowstoneController.Settings settings) {
        return lmb_go_stash_0(mc, settings);
    }

    public static boolean readValue1163() {
        return lmb_go_nether_0();
    }

    public static void writeValue881(Minecraft mc, int i, LocalPlayer player) {
        lmb_throw_junk_0(mc, i, player);
    }

    public static void writeValue882(AutoGlowstoneController autoGlowstoneController, boolean[] flags, Minecraft mc, BlockPos pos) {
        autoGlowstoneController.lmb_evaluate_chunks_0(flags, mc, pos);
    }

    public static boolean readValue1164(LerpingBossEvent lerpingBossEvent) {
        return lmb_restart_announced_0(lerpingBossEvent);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/auto-glowstone");
        state346 = logger;
    }

    public enum Phase {
        start,
        to_stash,
        stash,
        to_nether,
        mining,
        dead;

        public static Object resolveObject555(Object obj) {
            Enum obj2 = Enum.valueOf(AutoGlowstoneController.Phase.class, (String)obj);
            return (AutoGlowstoneController.Phase)obj2;
        }

        public static Object resolveObject746() {
            return (AutoGlowstoneController.Phase[])values().clone();
        }

        public static Object resolveObject640() {
            AutoGlowstoneController.Phase[] obj = new AutoGlowstoneController.Phase[6];
            AutoGlowstoneController.Phase start2 = start;
            obj[0] = start2;
            AutoGlowstoneController.Phase to_stash2 = to_stash;
            obj[1] = to_stash2;
            AutoGlowstoneController.Phase stash2 = stash;
            obj[2] = stash2;
            AutoGlowstoneController.Phase to_nether2 = to_nether;
            obj[3] = to_nether2;
            AutoGlowstoneController.Phase mining2 = mining;
            obj[4] = mining2;
            AutoGlowstoneController.Phase dead2 = dead;
            obj[5] = dead2;
            return obj;
        }
    }

    public record Settings(
        String stash_home, String nether_home, String loot_label, String supply_label, int deposit_stacks, int elytra_threshold, int fire_stock
    ) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText121((AutoGlowstoneController.Settings)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum308((AutoGlowstoneController.Settings)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public String stash_home() {
            return (String)stash_homeImpl(this);
        }

        public String nether_home() {
            return (String)nether_homeImpl(this);
        }

        public String loot_label() {
            return (String)loot_labelImpl(this);
        }

        public String supply_label() {
            return (String)supply_labelImpl(this);
        }

        public int deposit_stacks() {
            return deposit_stacksImpl(this);
        }

        public int elytra_threshold() {
            return elytra_thresholdImpl(this);
        }

        public int fire_stock() {
            return fire_stockImpl(this);
        }

        private static String buildText121(AutoGlowstoneController.Settings settings) {
            return RecordSupport.toString(
                settings,
                AutoGlowstoneController.Settings.class,
                "stash_home;nether_home;loot_label;supply_label;deposit_stacks;elytra_threshold;fire_stock",
                "1:stash_home\n1:nether_home\n1:loot_label\n1:supply_label\n1:deposit_stacks\n1:elytra_threshold\n1:fire_stock"
            );
        }

        private static int calcNum308(AutoGlowstoneController.Settings settings) {
            return RecordSupport.hashCode(
                settings,
                AutoGlowstoneController.Settings.class,
                "stash_home;nether_home;loot_label;supply_label;deposit_stacks;elytra_threshold;fire_stock",
                "1:stash_home\n1:nether_home\n1:loot_label\n1:supply_label\n1:deposit_stacks\n1:elytra_threshold\n1:fire_stock"
            );
        }

        private static boolean evalCheck509(AutoGlowstoneController.Settings settings, Object obj) {
            return RecordSupport.equals(
                settings,
                obj,
                AutoGlowstoneController.Settings.class,
                "stash_home;nether_home;loot_label;supply_label;deposit_stacks;elytra_threshold;fire_stock",
                "1:stash_home\n1:nether_home\n1:loot_label\n1:supply_label\n1:deposit_stacks\n1:elytra_threshold\n1:fire_stock"
            );
        }

        public static int deposit_stacksImpl(Object instance) {
            return ((AutoGlowstoneController.Settings)instance).deposit_stacks;
        }

        public static int elytra_thresholdImpl(Object instance) {
            return ((AutoGlowstoneController.Settings)instance).elytra_threshold;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck509((AutoGlowstoneController.Settings)instance, obj);
        }

        public static int fire_stockImpl(Object instance) {
            return ((AutoGlowstoneController.Settings)instance).fire_stock;
        }

        public static Object loot_labelImpl(Object instance) {
            return ((AutoGlowstoneController.Settings)instance).loot_label;
        }

        public static Object nether_homeImpl(Object instance) {
            return ((AutoGlowstoneController.Settings)instance).nether_home;
        }

        public static Object stash_homeImpl(Object instance) {
            return ((AutoGlowstoneController.Settings)instance).stash_home;
        }

        public static Object supply_labelImpl(Object instance) {
            return ((AutoGlowstoneController.Settings)instance).supply_label;
        }

    }
}
