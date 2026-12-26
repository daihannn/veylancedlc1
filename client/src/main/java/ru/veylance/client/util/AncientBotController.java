package ru.veylance.client.util;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.player.KTLeaveModule;
import ru.veylance.client.module.combat.killaura.LookRotation;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.killaura.RotationController;

import java.util.ArrayList;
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
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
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

public final class AncientBotController {
    private static final Object state330;
    private static final long stamp219 = 2500L;
    private static final long stamp220 = 900000L;
    private static final long stamp221 = 300L;
    private static final long stamp222 = 180000L;
    private static final double coord191 = 64.0;
    private static final double coord192 = 3.0;
    private static final long stamp223 = 20000L;
    private static final int count797 = 2;
    private static final int count798 = 4;
    private static final double coord193 = 0.05;
    private static final long stamp224 = 4000L;
    private static final long stamp225 = 15000L;
    private static final int count799 = 2;
    private static final int count800 = 4000;
    private final Consumer onMessage;
    private final Object state331;
    private final BotAimController botAimController;
    private final AncientDebrisIndex ancientDebrisIndex1;
    private final ClientMiningGrid clientMiningGrid1;
    private final MiningPathFollower miningPathFollower1;
    private final BlockMiningController blockMiningController1;
    private final DebrisHarvestController debrisHarvestController1;
    private final TntExcavationController tntExcavationController1;
    private final BotStorageController botStorageController1;
    private final TeleportCommandController teleportCommandController1;
    private final BotFlightModifierController botFlightModifierController;
    private final FireResistanceController fireResistanceController;
    private final CollisionPathPlanner collisionPathPlanner1;
    private final MillisTimer millisTimer1;
    private final MillisTimer millisTimer3;
    private final MillisTimer millisTimer4;
    private final MillisTimer millisTimer5;
    private final MillisTimer millisTimer6;
    private final List entries95;
    private Object state332;
    private Object state333;
    private int count801;
    private int count802;
    private boolean enabled255;
    private long stamp226;
    private int count803;
    private AncientBotController.Phase phase9;
    private volatile boolean enabled256;
    private int count804;
    private boolean enabled257;
    private Object state334;
    private double coord194;
    private boolean enabled258;
    private boolean enabled259;
    private boolean enabled260;
    private Object state335;
    private boolean enabled261;
    private Object state336;
    private String label362;
    private double coord195;

    public AncientBotController(Consumer consumer) {
        this.state331 = new Object();
        Object obj = this.state331;
        this.botAimController = new BotAimController(obj);
        this.ancientDebrisIndex1 = new AncientDebrisIndex();
        this.clientMiningGrid1 = new ClientMiningGrid();
        this.miningPathFollower1 = new MiningPathFollower();
        this.blockMiningController1 = new BlockMiningController();
        this.debrisHarvestController1 = new DebrisHarvestController();
        this.tntExcavationController1 = new TntExcavationController();
        this.botStorageController1 = new BotStorageController();
        this.teleportCommandController1 = new TeleportCommandController();
        this.botFlightModifierController = new BotFlightModifierController(this);
        this.fireResistanceController = new FireResistanceController();
        this.collisionPathPlanner1 = new CollisionPathPlanner(true, 4000);
        this.millisTimer1 = new MillisTimer();
        this.millisTimer3 = new MillisTimer();
        this.millisTimer4 = new MillisTimer();
        this.millisTimer5 = new MillisTimer();
        this.millisTimer6 = new MillisTimer();
        this.entries95 = new ArrayList();
        this.phase9 = AncientBotController.Phase.start;
        this.label362 = "Ожидание";
        this.coord195 = 4.3;
        this.onMessage = consumer;
    }

    public void update103(Minecraft mc) {
        execStep743(this, mc);
    }

    public void update102(Minecraft mc) {
        execStep446(this, mc);
    }

    public String status() {
        return (String)statusImpl(this);
    }

    public int computeIndex107() {
        return runStep37(this);
    }

    public int computeIndex102() {
        return runStep146(this);
    }

    public String resolveLabel48() {
        return (String)resolveObject464(this);
    }

    public double compute171() {
        return runStep106(this);
    }

    public int computeIndex103() {
        return runStep62(this);
    }

    public int computeIndex109(Minecraft mc) {
        return runStep163(this, mc);
    }

    public int computeIndex110() {
        return runStep209(this);
    }

    public boolean check153() {
        return runStep354(this);
    }

    public BlockPos target() {
        return (BlockPos)targetImpl(this);
    }

    public boolean check154() {
        return runStep32(this);
    }

    public boolean digging(Minecraft mc) {
        return diggingImpl(this, mc);
    }

    public static int debris(LocalPlayer player) {
        return debrisImpl(player);
    }

    public static int tnt(LocalPlayer player, String str) {
        return tntImpl(player, str);
    }

    public static int computeIndex106(LocalPlayer player) {
        return runStep369(player);
    }

    public static int computeIndex108(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        Object obj2 = obj;
        int i = -1;

        for (int i2 = 9; i2 < 45; i2++) {
            ItemStack item = ((LocalPlayer)obj2).inventoryMenu.getSlot(i2).getItem();
            Item netheritePickaxe = Items.NETHERITE_PICKAXE;
            if (!item.is(netheritePickaxe)) {
                Item diamondPickaxe = Items.DIAMOND_PICKAXE;
                if (!item.is(diamondPickaxe)) {
                    continue;
                }
            }

            int obj3 = AncientMiningRules.remainingDurability(item);
            i = Math.max(i, obj3);
        }

        return i;
        }

    public static int computeIndex104(LocalPlayer player) {
        return runStep134(player);
    }

    public static int computeIndex105(LocalPlayer var0_arg) {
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

    public void update105(Minecraft mc, Packet packet) {
        execStep228(this, mc, packet);
    }

    public void explosion(ClientboundExplodePacket clientboundExplodePacket) {
        explosionImpl(this, clientboundExplodePacket);
    }

    public void chat(String str) {
        chatImpl(this, str);
    }

    public boolean check152() {
        return runStep216(this);
    }

    public void update106(Minecraft mc) {
        execStep647(this, mc);
    }

    public void process205(BlockPos pos, BlockState state) {
        execStep153(this, pos, state);
    }

    public void update101(Minecraft mc, AncientBotController.Settings settings) {
        execStep880(this, mc, settings);
    }

    public void process206(double d) {
        execStep545(this, d);
    }

    public void update100(Minecraft mc) {
        execStep257(this, mc);
    }

    public Vec3 resolveVec35(LocalPlayer player, Vec3 vec, double d) {
        return (Vec3)resolveObject418(this, player, vec, d);
    }

    public void update104(Minecraft mc) {
        execStep657(this, mc);
    }

    private static boolean lmb_restart_announced_0(LerpingBossEvent var0_arg) {
        Object obj = var0_arg;
        return ((LerpingBossEvent)obj).getName().getString().contains("осталось времени");
        }

    private static void lmb_throw_junk_0(Minecraft var0_arg, int i, LocalPlayer var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        ContainerInput containerInput = ContainerInput.THROW;
        gameMode.handleContainerInput(0, i, 1, containerInput, (Player)obj2);
        }

    private static boolean lmb_tick_mining_0(AncientBotController.Settings var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object tnt_nameResult = AncientBotController.Settings.tnt_nameImpl(obj);
        return AncientMiningRules.tnt((ItemStack)obj2, (String)tnt_nameResult);
        }

    private static boolean lmb_go_nether_0() {
        return false;
        }

    private static boolean lmb_go_stash_0(Minecraft var0_arg, AncientBotController.Settings var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return runStep374(obj, obj2);
        }

    private static boolean lmb_died_0(long l, Long var2_arg) {
        Object obj = var2_arg;
        long l2 = (Long)obj;
        int i = Long.compare(l - l2, 900000L);
        return i > 0;
        }

    private static boolean lmb_tnt_0(String var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return AncientMiningRules.tnt((ItemStack)obj2, (String)obj);
        }

    private static Predicate<ItemStack> resolvePredicate85() {
        return AncientBotController.PredicateHandler13.INSTANCE;
    }

    private static Predicate<ItemStack> resolvePredicate146(String str) {
        return makeReturn566(str);
    }

    private static Predicate<ItemStack> resolvePredicate66() {
        return AncientBotController.PredicateHandler15.INSTANCE;
    }

    private static Predicate<Long> resolvePredicate44(long l) {
        return makeReturn567(l);
    }

    private static BooleanSupplier resolveBooleanSupplier65(Minecraft mc, AncientBotController.Settings settings) {
        return makeReturn568(mc, settings);
    }

    private static BooleanSupplier resolveBooleanSupplier32() {
        return AncientBotController.BooleanSupplierHandler2.INSTANCE;
    }

    private static Predicate<ItemStack> resolvePredicate63(AncientBotController.Settings settings) {
        return makeReturn569(settings);
    }

    private static Predicate<ItemStack> resolvePredicate143() {
        return AncientBotController.PredicateHandler18.INSTANCE;
    }

    private static Runnable resolveRunnable165(Minecraft mc, int i, LocalPlayer player) {
        return makeReturn570(mc, i, player);
    }

    private static Predicate<LerpingBossEvent> resolvePredicate38() {
        return AncientBotController.PredicateHandler19.INSTANCE;
    }

    public static void chatImpl(Object instance, Object obj) {
        TeleportCommandController.chatImpl(((AncientBotController)instance).teleportCommandController1, obj);
        WardenModifierTimers.observeChatImpl(((AncientBotController)instance).botFlightModifierController.modifierTimers, obj);
    }

    public static int debrisImpl(Object obj) {
        InventoryMenu inventoryMenu = ((LocalPlayer)obj).inventoryMenu;
        Predicate pred = resolvePredicate85();
        return AncientMiningRules.count(inventoryMenu, 9, 45, pred);
    }

    public static boolean diggingImpl(Object instance, Object obj) {
        AncientBotController.Phase obj2 = ((AncientBotController)instance).phase9;
        AncientBotController.Phase mining = AncientBotController.Phase.mining;
        return obj2 == mining && BlockMiningController.diggingImpl(((AncientBotController)instance).blockMiningController1, obj);
    }

    public static void explosionImpl(Object instance, Object obj) {
        TntExcavationController obj2 = ((AncientBotController)instance).tntExcavationController1;
        Vec3 vec = ((ClientboundExplodePacket)obj).center();
        float f = ((ClientboundExplodePacket)obj).radius();
        int i = ((ClientboundExplodePacket)obj).blockCount();
        TntExcavationController.explosionImpl(obj2, vec, f, i);
    }

    public static Object statusImpl(Object instance) {
        return ((AncientBotController)instance).label362;
    }

    public static Object targetImpl(Object instance) {
        AncientBotController.Phase obj = ((AncientBotController)instance).phase9;
        AncientBotController.Phase mining = AncientBotController.Phase.mining;
        if (obj != mining) {
            return null;
        }

        Object targetResult = DebrisHarvestController.targetImpl(((AncientBotController)instance).debrisHarvestController1);
        Object obj2;
        if (targetResult != null) {
            obj2 = DebrisHarvestController.targetImpl(((AncientBotController)instance).debrisHarvestController1);
        } else {
            obj2 = TntExcavationController.spotImpl(((AncientBotController)instance).tntExcavationController1);
        }

        return obj2;
    }

    public static int tntImpl(Object obj, Object obj2) {
        InventoryMenu inventoryMenu = ((LocalPlayer)obj).inventoryMenu;
        Predicate pred = resolvePredicate146((String)obj2);
        return AncientMiningRules.count(inventoryMenu, 9, 45, pred);
    }

    public static void execStep257(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        if (player != null && player.isAlive()) {
            AncientBotController.Phase obj3 = ((AncientBotController)obj).phase9;
            AncientBotController.Phase mining = AncientBotController.Phase.mining;
            if (obj3 == mining) {
                TntExcavationController.after_tickImpl(((AncientBotController)obj).tntExcavationController1, obj2);
            }

            if (((AncientBotController)obj).state335 != null) {
                Object obj4 = ((AncientBotController)obj).state335;
                ((AncientBotController)obj).state335 = null;
                Object obj5 = InteractionPositionCandidates.resolveObject23(obj2, obj4);
                if (BotStorageController.transferringImpl(((AncientBotController)obj).botStorageController1) && obj5 != null) {
                    boolean obj8;
                    label90: {
                        LookRotation obj6 = LookRotation.between(player.getEyePosition(), (Vec3)obj5);
                        RotationController.execStep785(obj, obj2, obj6);
                        double d = BlockInteractionPosition.cappedReach((Minecraft)obj2) + 0.5;
                        if (!BlockInteractionPackets.check286((Minecraft)obj2, (BlockPos)obj4, d, obj6)) {
                            double obj7 = BlockInteractionPosition.cappedReach((Minecraft)obj2) + 0.5;
                            if (!BlockInteractionPackets.check287((Minecraft)obj2, (BlockPos)obj4, obj7, obj6)) {
                                obj8 = false;
                                break label90;
                            }
                        }

                        obj8 = true;
                    }

                    if (obj8) {
                        InteractionHand mainHand = InteractionHand.MAIN_HAND;
                        BlockInteractionPackets.swing((Minecraft)obj2, mainHand);
                    }
                }
            }

            if (!((AncientBotController)obj).enabled259 && !((AncientBotController)obj).enabled260 && ((AncientBotController)obj).enabled256) {
                EquipmentSlot chest = EquipmentSlot.CHEST;
                ItemStack itemBySlot = player.getItemBySlot(chest);
                Item elytra = Items.ELYTRA;
                if (itemBySlot.is(elytra)) {
                    boolean obj11;
                    label80: {
                        if (((AncientBotController)obj).state334 != null) {
                            Vec3 obj9 = player.position();
                            Object obj10 = ((AncientBotController)obj).state334;
                            double d2 = obj9.distanceToSqr((Vec3)obj10);
                            int i = d2 != 0.04 ? (!Double.isNaN(d2) && !Double.isNaN(0.04) ? Double.compare(d2, 0.04) : -1) : 0;
                            if (i > 0) {
                                obj11 = true;
                                break label80;
                            }
                        }

                        obj11 = false;
                    }

                    if (!obj11 && player.onGround()) {
                        double fallDistance = player.fallDistance;
                        int i2 = fallDistance != 0.0 ? (!Double.isNaN(fallDistance) && !Double.isNaN(0.0) ? Double.compare(fallDistance, 0.0) : -1) : 0;
                        if (i2 <= 0) {
                            return;
                        }
                    }

                    boolean obj12;
                    if (obj11 && !((AncientBotController)obj).enabled258) {
                        obj12 = true;
                    } else {
                        obj12 = false;
                    }

                    execStep687(player, obj12);
                    if (!obj11) {
                        Vec3 zero = Vec3.ZERO;
                        player.setDeltaMovement(zero);
                    }

                    return;
                }
            }
        }
    }

    public static void execStep880(Object obj, Object obj2, Object obj3) {
        LocalPlayer player = ((Minecraft)obj2).player;
        ((AncientBotController)obj).state334 = null;
        ((AncientBotController)obj).enabled258 = false;
        ((AncientBotController)obj).enabled259 = false;
        ((AncientBotController)obj).enabled260 = false;
        if (!player.isAlive()) {
            execStep751(obj, obj2);
        } else {
            AncientBotController.Phase obj4 = ((AncientBotController)obj).phase9;
            AncientBotController.Phase dead = AncientBotController.Phase.dead;
            if (obj4 == dead) {
                Object obj5 = ((AncientBotController)obj).state336;
                if (player == obj5) {
                    boolean obj6 = ((Minecraft)obj2).gui.screen() instanceof DeathScreen;
                    if (obj6) {
                        ((AncientBotController)obj).label362 = "Возрождаюсь";
                        return;
                    }
                }

                ((AncientBotController)obj).state336 = null;
                AncientBotController.Phase start = AncientBotController.Phase.start;
                ((AncientBotController)obj).phase9 = start;
            }

            if (KTLeaveModule.check261()) {
                BlockMiningController.abortImpl(((AncientBotController)obj).blockMiningController1, obj2);
                FireResistanceController.stopImpl(((AncientBotController)obj).fireResistanceController, obj2);
                BotAimController.pauseImpl(((AncientBotController)obj).botAimController);
                ((AncientBotController)obj).label362 = "KTLeave: выход из боя";
            } else if (!((String)TeleportCommandController.failureImpl(((AncientBotController)obj).teleportCommandController1)).isEmpty()) {
                Consumer onMessage = ((AncientBotController)obj).onMessage;
                Object obj7 = TeleportCommandController.failureImpl(((AncientBotController)obj).teleportCommandController1);
                onMessage.accept(obj7);
            } else {
                if (evalCheck245(obj2) && !((AncientBotController)obj).enabled261 && !TntExcavationController.committedImpl(((AncientBotController)obj).tntExcavationController1)) {
                    ((AncientBotController)obj).enabled261 = true;
                    AncientBotController.Phase phase = ((AncientBotController)obj).phase9;
                    AncientBotController.Phase stash = AncientBotController.Phase.stash;
                    if (phase != stash) {
                        AncientBotController.Phase obj8 = ((AncientBotController)obj).phase9;
                        AncientBotController.Phase to_stash = AncientBotController.Phase.to_stash;
                        if (obj8 != to_stash) {
                            if (debrisImpl(player) == 0) {
                                ((AncientBotController)obj).onMessage.accept("Скоро перезапуск анархии");
                                return;
                            }

                            execStep44(obj, obj2, obj3, "Скоро перезапуск, сдаю обломки на склад");
                        }
                    }
                }

                Object obj9 = null;
                int i = ((AncientBotController)obj).phase9.ordinal();
                switch (i) {
                    case 0:
                        execStep274(obj, obj2, obj3);
                        break;
                    case 1:
                        execStep841(obj, player);
                        FireResistanceController.runStep301(((AncientBotController)obj).fireResistanceController, obj2, player);
                        Object obj10 = resolveObject298(obj);
                        String str = ("Телепорт на склад: " + obj10);
                        ((AncientBotController)obj).label362 = str;
                        if (TeleportCommandController.tickImpl(((AncientBotController)obj).teleportCommandController1, obj2)) {
                            BotStorageController.beginImpl(((AncientBotController)obj).botStorageController1);
                            ((AncientBotController)obj).count804 = 0;
                            AncientBotController.Phase stash2 = AncientBotController.Phase.stash;
                            ((AncientBotController)obj).phase9 = stash2;
                        }
                        break;
                    case 2:
                        execStep894(obj, obj2, obj3);
                        break;
                    case 3:
                        execStep841(obj, player);
                        FireResistanceController.runStep301(((AncientBotController)obj).fireResistanceController, obj2, player);
                        Object obj11 = resolveObject298(obj);
                        String str2 = ("Телепорт в ад: " + obj11);
                        ((AncientBotController)obj).label362 = str2;
                        if (TeleportCommandController.tickImpl(((AncientBotController)obj).teleportCommandController1, obj2)) {
                            if (!evalCheck97(obj2)) {
                                Consumer onMessage2 = ((AncientBotController)obj).onMessage;
                                Object nether_homeResult = AncientBotController.Settings.nether_homeImpl(obj3);
                                String str3 = ("Хом «" + nether_homeResult + "» не в аду");
                                onMessage2.accept(str3);
                                return;
                            }

                            execStep635(obj);
                        }
                        break;
                    case 4:
                        obj9 = resolveObject96(obj, obj2, obj3);
                    case 5:
                }

                if (obj9 != null) {
                    BotAimController.targetImpl(((AncientBotController)obj).botAimController, obj2, obj9);
                } else {
                    BotAimController.pauseImpl(((AncientBotController)obj).botAimController);
                }
            }
        }
    }

    public static int runStep146(Object obj) {
        return TntExcavationController.countImpl(((AncientBotController)obj).tntExcavationController1);
    }

    public static void execStep153(Object obj, Object obj2, Object obj3) {
        AncientDebrisIndex.block_changedImpl(((AncientBotController)obj).ancientDebrisIndex1, obj2, obj3);
    }

    public static double runStep106(Object obj) {
        return TntExcavationController.craterRadiusImpl(((AncientBotController)obj).tntExcavationController1);
    }

    public static int runStep62(Object obj) {
        return BotStorageController.depositRunsImpl(((AncientBotController)obj).botStorageController1);
    }

    public static void execStep446(Object obj, Object obj2) {
        execStep230(obj, obj2);
        AncientDebrisIndex.resetImpl(((AncientBotController)obj).ancientDebrisIndex1);
        ClientMiningGrid.clearImpl(((AncientBotController)obj).clientMiningGrid1);
        AncientBotController.Phase start = AncientBotController.Phase.start;
        ((AncientBotController)obj).phase9 = start;
        ((AncientBotController)obj).label362 = "Выключен";
    }

    public static int runStep134(Object obj) {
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

    public static void execStep743(Object obj, Object obj2) {
        execStep230(obj, obj2);
        DebrisHarvestController debrisHarvestController = ((AncientBotController)obj).debrisHarvestController1;
        MiningPathFollower miningPathFollower = ((AncientBotController)obj).miningPathFollower1;
        BlockMiningController blockMiningController = ((AncientBotController)obj).blockMiningController1;
        DebrisHarvestController.resetImpl(debrisHarvestController, obj2, miningPathFollower, blockMiningController);
        DebrisHarvestController.reset_counterImpl(((AncientBotController)obj).debrisHarvestController1);
        TntExcavationController tntExcavationController = ((AncientBotController)obj).tntExcavationController1;
        MiningPathFollower miningPathFollower2 = ((AncientBotController)obj).miningPathFollower1;
        BlockMiningController blockMiningController2 = ((AncientBotController)obj).blockMiningController1;
        TntExcavationController.resetImpl(tntExcavationController, obj2, miningPathFollower2, blockMiningController2);
        AncientDebrisIndex.resetImpl(((AncientBotController)obj).ancientDebrisIndex1);
        ClientMiningGrid.clearImpl(((AncientBotController)obj).clientMiningGrid1);
        ((AncientBotController)obj).entries95.clear();
        AncientBotController.Phase start = AncientBotController.Phase.start;
        ((AncientBotController)obj).phase9 = start;
        ((AncientBotController)obj).enabled261 = false;
        ((AncientBotController)obj).state336 = null;
        ((AncientBotController)obj).count803 = 0;
        ((AncientBotController)obj).enabled255 = false;
        ((AncientBotController)obj).stamp226 = 0L;
        ((AncientBotController)obj).count802 = 0;
        ((AncientBotController)obj).state332 = null;
        ((AncientBotController)obj).state333 = null;
        ((AncientBotController)obj).enabled257 = false;
        boolean flag;
        if (((Minecraft)obj2).player != null && ((Minecraft)obj2).player.getAbilities().mayfly) {
            flag = true;
        } else {
            flag = false;
        }

        ((AncientBotController)obj).enabled256 = flag;
        ((AncientBotController)obj).label362 = "Запуск";
    }

    public static boolean runStep216(Object obj) {
        return BotStorageController.transferringImpl(((AncientBotController)obj).botStorageController1);
    }

    public static boolean runStep354(Object obj) {
        return BotFlightModifierController.modifierActiveImpl(((AncientBotController)obj).botFlightModifierController);
    }

    public static void execStep657(Object obj, Object obj2) {
        BotAimController.interpolateFrameImpl(((AncientBotController)obj).botAimController, obj2);
    }

    public static int runStep369(Object obj) {
        InventoryMenu inventoryMenu = ((LocalPlayer)obj).inventoryMenu;
        Predicate pred = resolvePredicate66();
        return AncientMiningRules.count(inventoryMenu, 9, 45, pred);
    }

    public static Object resolveObject464(Object obj) {
        return TntExcavationController.last_resultImpl(((AncientBotController)obj).tntExcavationController1);
    }

    public static int runStep37(Object obj) {
        return DebrisHarvestController.minedImpl(((AncientBotController)obj).debrisHarvestController1);
    }

    public static Object resolveObject418(Object obj, Object obj2, Object obj3, double d) {
        if (((AncientBotController)obj).state334 == null) {
            return obj3;
        }

        Vec3 obj4 = ((LocalPlayer)obj2).position();
        if (((AncientBotController)obj).enabled259) {
            double y = ((Vec3)obj3).y;
            double d2 = -0.04;
            double d3 = Math.min(y, d2);
            return new Vec3(0.0, d3, 0.0);
        }

        if (((AncientBotController)obj).enabled260) {
            double x = ((Vec3)((AncientBotController)obj).state334).x;
            double y2 = obj4.y;
            double z = ((Vec3)((AncientBotController)obj).state334).z;
            Vec3 vec3 = new Vec3(x, y2, z);
            double d4 = Math.min(d, 0.2);
            Vec3 vec = FixedDepthRouteGeometry.cappedDelta(obj4, vec3, d4);
            double x2 = vec.x;
            double y3 = ((Vec3)obj3).y;
            double z2 = vec.z;
            return new Vec3(x2, y3, z2);
        }

        Object obj5 = ((AncientBotController)obj).state334;
        double d5 = obj4.distanceToSqr((Vec3)obj5);
        int i = d5 != 1.0E-6 ? (!Double.isNaN(d5) && !Double.isNaN(1.0E-6) ? Double.compare(d5, 1.0E-6) : 1) : 0;
        if (i < 0) {
            return Vec3.ZERO;
        }

        boolean obj6 = ((AncientBotController)obj).enabled258;
        Vec3 vec2;
        if (obj6) {
            Object obj7 = ((AncientBotController)obj).state334;
            double d6 = ((AncientBotController)obj).coord194;
            double d7 = Math.min(d, d6);
            vec2 = FixedDepthRouteGeometry.cappedDelta(obj4, (Vec3)obj7, d7);
        } else {
            CollisionPathPlanner obj8 = ((AncientBotController)obj).collisionPathPlanner1;
            Object obj9 = ((AncientBotController)obj).state334;
            Object aimResult = CollisionPathPlanner.aimImpl(obj8, obj2, obj9);
            vec2 = FixedDepthRouteGeometry.cappedDelta(obj4, (Vec3)aimResult, d);
        }

        AABB boundingBox = ((LocalPlayer)obj2).getBoundingBox();
        if (!CollisionPathPlanner.containsHazard(((LocalPlayer)obj2).level(), boundingBox)) {
            Level obj10 = ((LocalPlayer)obj2).level();
            AABB box = boundingBox.move(vec2);
            if (CollisionPathPlanner.containsHazard(obj10, box)) {
                CollisionPathPlanner.resetImpl(((AncientBotController)obj).collisionPathPlanner1);
                return Vec3.ZERO;
            }
        }

        return vec2;
    }

    public static void execStep545(Object obj, double d) {
        ((AncientBotController)obj).coord195 = d;
    }

    public static void execStep228(Object obj, Object obj2, Object obj3) {
        label49: {
            BotStorageController.onPacketImpl(((AncientBotController)obj).botStorageController1, obj2, obj3);
            boolean flag = obj3 instanceof ClientboundSetHealthPacket;
            if (flag) {
                float health = ((ClientboundSetHealthPacket)obj3).getHealth();
                int i = health != 0.0F ? (!Float.isNaN(health) && !Float.isNaN(0.0F) ? Float.compare(health, 0.0F) : 1) : 0;
                if (i <= 0) {
                    break label49;
                }
            }

            boolean obj4 = obj3 instanceof ClientboundPlayerCombatKillPacket;
            if (obj4) {
                int obj5 = ((ClientboundPlayerCombatKillPacket)obj3).playerId();
                int id = ((Minecraft)obj2).player.getId();
                if (obj5 == id) {
                    break label49;
                }
            }

            boolean obj6 = obj3 instanceof ClientboundPlayerAbilitiesPacket;
            if (obj6) {
                boolean fly = ((ClientboundPlayerAbilitiesPacket)obj3).canFly();
                ((AncientBotController)obj).enabled256 = fly;
                return;
            }

            boolean obj7 = obj3 instanceof ClientboundRespawnPacket;
            if (obj7) {
                AncientDebrisIndex.resetImpl(((AncientBotController)obj).ancientDebrisIndex1);
                CollisionPathPlanner.resetImpl(((AncientBotController)obj).collisionPathPlanner1);
                DebrisHarvestController debrisHarvestController = ((AncientBotController)obj).debrisHarvestController1;
                MiningPathFollower miningPathFollower = ((AncientBotController)obj).miningPathFollower1;
                BlockMiningController blockMiningController = ((AncientBotController)obj).blockMiningController1;
                DebrisHarvestController.releaseImpl(debrisHarvestController, obj2, miningPathFollower, blockMiningController);
                if (!TntExcavationController.committedImpl(((AncientBotController)obj).tntExcavationController1)) {
                    TntExcavationController obj8 = ((AncientBotController)obj).tntExcavationController1;
                    MiningPathFollower miningPathFollower2 = ((AncientBotController)obj).miningPathFollower1;
                    BlockMiningController blockMiningController2 = ((AncientBotController)obj).blockMiningController1;
                    TntExcavationController.cancelImpl(obj8, obj2, miningPathFollower2, blockMiningController2);
                }

                ((AncientBotController)obj).state335 = null;
                boolean mayfly = ((Minecraft)obj2).player.getAbilities().mayfly;
                ((AncientBotController)obj).enabled256 = mayfly;
                return;
            }

            boolean obj9 = obj3 instanceof ClientboundPlayerPositionPacket;
            if (obj9) {
                TeleportCommandController obj10 = ((AncientBotController)obj).teleportCommandController1;
                Vec3 vec = ((Minecraft)obj2).player.position();
                TeleportCommandController.onPositionCorrectionImpl(obj10, vec);
                CollisionPathPlanner.resetImpl(((AncientBotController)obj).collisionPathPlanner1);
                MiningPathFollower miningPathFollower3 = ((AncientBotController)obj).miningPathFollower1;
                LocalPlayer player = ((Minecraft)obj2).player;
                MiningPathFollower.resyncImpl(miningPathFollower3, player);
            }

            return;
        }

        execStep751(obj, obj2);
    }

    public static int runStep163(Object obj, Object obj2) {
        ClientLevel level = ((Minecraft)obj2).level;
        int i;
        if (level == null) {
            i = 0;
        } else {
            AncientDebrisIndex obj3 = ((AncientBotController)obj).ancientDebrisIndex1;
            ClientLevel level2 = ((Minecraft)obj2).level;
            i = AncientDebrisIndex.real_countImpl(obj3, level2);
        }

        return i;
    }

    public static int runStep209(Object obj) {
        return AncientDebrisIndex.seen_countImpl(((AncientBotController)obj).ancientDebrisIndex1);
    }

    public static boolean runStep32(Object obj) {
        AncientBotController.Phase obj2 = ((AncientBotController)obj).phase9;
        AncientBotController.Phase mining = AncientBotController.Phase.mining;
        return obj2 == mining && DebrisHarvestController.targetImpl(((AncientBotController)obj).debrisHarvestController1) != null;
    }

    public static void execStep647(Object obj, Object obj2) {
        FireResistanceController.execStep698(((AncientBotController)obj).fireResistanceController, obj2);
    }

    public static void execStep44(Object obj, Object obj2, Object obj3, Object obj4) {
        AncientBotController.Phase obj5 = ((AncientBotController)obj).phase9;
        AncientBotController.Phase mining = AncientBotController.Phase.mining;
        if (obj5 == mining && !((AncientBotController)obj).enabled261) {
            boolean elapsed = MillisTimer.hasElapsedImpl(((AncientBotController)obj).millisTimer5, 20000L);
            int i;
            if (elapsed) {
                i = 0;
            } else {
                i = ((AncientBotController)obj).count803 + 1;
            }

            ((AncientBotController)obj).count803 = i;
            if (((AncientBotController)obj).count803 >= 2) {
                Consumer onMessage = ((AncientBotController)obj).onMessage;
                String str = ("Склад не помогает, снова на склад сразу после ада: " + obj4);
                onMessage.accept(str);
                return;
            }
        }

        DebrisHarvestController obj6 = ((AncientBotController)obj).debrisHarvestController1;
        MiningPathFollower miningPathFollower = ((AncientBotController)obj).miningPathFollower1;
        BlockMiningController blockMiningController = ((AncientBotController)obj).blockMiningController1;
        DebrisHarvestController.releaseImpl(obj6, obj2, miningPathFollower, blockMiningController);
        TntExcavationController tntExcavationController = ((AncientBotController)obj).tntExcavationController1;
        MiningPathFollower miningPathFollower2 = ((AncientBotController)obj).miningPathFollower1;
        BlockMiningController blockMiningController2 = ((AncientBotController)obj).blockMiningController1;
        TntExcavationController.cancelImpl(tntExcavationController, obj2, miningPathFollower2, blockMiningController2);
        MiningPathFollower miningPathFollower3 = ((AncientBotController)obj).miningPathFollower1;
        BlockMiningController blockMiningController3 = ((AncientBotController)obj).blockMiningController1;
        MiningPathFollower.stopImpl(miningPathFollower3, obj2, blockMiningController3);
        BotStorageController.cancelImpl(((AncientBotController)obj).botStorageController1, obj2);
        CollisionPathPlanner.resetImpl(((AncientBotController)obj).collisionPathPlanner1);
        TeleportCommandController.cancelImpl(((AncientBotController)obj).teleportCommandController1);
        ((AncientBotController)obj).label362 = (String)obj4;
        Object obj7 = state330;
        Object[] args = new Object[4];
        args[0] = obj4;
        Integer debrisResult = debrisImpl(((Minecraft)obj2).player);
        args[1] = debrisResult;
        LocalPlayer player = ((Minecraft)obj2).player;
        Object tnt_nameResult = AncientBotController.Settings.tnt_nameImpl(obj3);
        Integer tntResult = tntImpl(player, tnt_nameResult);
        args[2] = tntResult;
        Integer i2 = runStep134(((Minecraft)obj2).player);
        args[3] = i2;
        ((Logger)obj7).info("На склад: {} (обломков {}, TNT {}, элитры {})", args);
        if (runStep374(obj2, obj3)) {
            BotStorageController.beginImpl(((AncientBotController)obj).botStorageController1);
            ((AncientBotController)obj).count804 = 0;
            AncientBotController.Phase stash = AncientBotController.Phase.stash;
            ((AncientBotController)obj).phase9 = stash;
        } else {
            TeleportCommandController obj8 = ((AncientBotController)obj).teleportCommandController1;
            Object stash_homeResult = AncientBotController.Settings.stash_homeImpl(obj3);
            String str2 = ("clan home " + stash_homeResult);
            BooleanSupplier booleanSupplier = resolveBooleanSupplier65((Minecraft)obj2, (AncientBotController.Settings)obj3);
            TeleportCommandController.beginImpl(obj8, obj2, str2, booleanSupplier);
            AncientBotController.Phase to_stash = AncientBotController.Phase.to_stash;
            ((AncientBotController)obj).phase9 = to_stash;
        }
    }

    public static Object resolveObject96(Object obj, Object obj2, Object obj3) {
        LocalPlayer player = ((Minecraft)obj2).player;
        if (!evalCheck97(obj2)) {
            AncientBotController.Phase start = AncientBotController.Phase.start;
            ((AncientBotController)obj).phase9 = start;
            ((AncientBotController)obj).label362 = "Оказался не в аду";
            return null;
        }

        AncientDebrisIndex obj4 = ((AncientBotController)obj).ancientDebrisIndex1;
        ClientLevel level = ((Minecraft)obj2).level;
        AncientDebrisIndex.tickImpl(obj4, level);
        ClientMiningGrid clientMiningGrid = ((AncientBotController)obj).clientMiningGrid1;
        ClientLevel level2 = ((Minecraft)obj2).level;
        ClientMiningGrid.bindImpl(clientMiningGrid, level2);
        TntExcavationController tntExcavationController = ((AncientBotController)obj).tntExcavationController1;
        BlockPos pos = MiningPathFollower.feet(player);
        TntExcavationController.observeImpl(tntExcavationController, pos);
        boolean committedResult = TntExcavationController.committedImpl(((AncientBotController)obj).tntExcavationController1);
        if (!committedResult && evalCheck61(obj, obj2, obj3, player)) {
            return null;
        }

        if (!((AncientBotController)obj).enabled256 && !committedResult) {
            BlockMiningController.abortImpl(((AncientBotController)obj).blockMiningController1, obj2);
            FireResistanceController.stopImpl(((AncientBotController)obj).fireResistanceController, obj2);
            Object obj5 = BotFlightModifierController.tickImpl(((AncientBotController)obj).botFlightModifierController, obj2, false);
            BotFlightModifierController.State failed = BotFlightModifierController.State.failed;
            if (obj5 == failed) {
                Consumer onMessage = ((AncientBotController)obj).onMessage;
                Object obj6 = BotFlightModifierController.failureImpl(((AncientBotController)obj).botFlightModifierController);
                onMessage.accept(obj6);
                return null;
            }

            BotFlightModifierController.State missing_modifier = BotFlightModifierController.State.missing_modifier;
            if (obj5 == missing_modifier) {
                if (((AncientBotController)obj).enabled257) {
                    Consumer onMessage2 = ((AncientBotController)obj).onMessage;
                    Object supply_labelResult = AncientBotController.Settings.supply_labelImpl(obj3);
                    String str = ("Нет модификатора полёта: в инвентаре пусто, в «" + supply_labelResult + "» не было");
                    onMessage2.accept(str);
                } else {
                    execStep44(obj, obj2, obj3, "Нет модификатора полёта, еду на склад");
                }

                return null;
            } else {
                Object statusResult = BotFlightModifierController.statusImpl(((AncientBotController)obj).botFlightModifierController);
                ((AncientBotController)obj).label362 = (String)statusResult;
                return null;
            }
        } else {
            if (((AncientBotController)obj).enabled256) {
                BotFlightModifierController.tickImpl(((AncientBotController)obj).botFlightModifierController, obj2, true);
            }

            if (!committedResult && FireResistanceController.runStep301(((AncientBotController)obj).fireResistanceController, obj2, player)) {
                BlockMiningController.abortImpl(((AncientBotController)obj).blockMiningController1, obj2);
                execStep841(obj, player);
                ((AncientBotController)obj).label362 = "Пью огнестойкость";
                return null;
            }

            execStep205(obj, player);
            Object obj8;
            if (!committedResult && !TntExcavationController.surveyingImpl(((AncientBotController)obj).tntExcavationController1)) {
                if (evalCheck351(obj, obj2, player)) {
                    execStep841(obj, player);
                    ((AncientBotController)obj).label362 = "Выкидываю мусор";
                    return null;
                }

                DebrisHarvestController obj9 = ((AncientBotController)obj).debrisHarvestController1;
                AncientDebrisIndex ancientDebrisIndex = ((AncientBotController)obj).ancientDebrisIndex1;
                ClientMiningGrid clientMiningGrid3 = ((AncientBotController)obj).clientMiningGrid1;
                MiningPathFollower miningPathFollower2 = ((AncientBotController)obj).miningPathFollower1;
                BlockMiningController blockMiningController2 = ((AncientBotController)obj).blockMiningController1;
                double d2 = ((AncientBotController)obj).coord195;
                obj8 = DebrisHarvestController.tickImpl(obj9, obj2, ancientDebrisIndex, clientMiningGrid3, miningPathFollower2, blockMiningController2, d2);
                if (DebrisHarvestController.lacks_pickaxeImpl(((AncientBotController)obj).debrisHarvestController1)) {
                    execStep44(obj, obj2, obj3, "Нет кирки для обломков, еду на склад");
                    return null;
                }

                if (DebrisHarvestController.busyImpl(((AncientBotController)obj).debrisHarvestController1)) {
                    if (TntExcavationController.activeImpl(((AncientBotController)obj).tntExcavationController1)) {
                        TntExcavationController.dropImpl(((AncientBotController)obj).tntExcavationController1);
                    }
                } else if (obj8 == null || TntExcavationController.activeImpl(((AncientBotController)obj).tntExcavationController1)) {
                    int debrisResult = debrisImpl(player);
                    int depositResult = AncientBotController.Settings.depositImpl(obj3);
                    if (AncientMiningRules.hasRequiredCount(debrisResult, depositResult)) {
                        String obj10 = ("Набрал " + debrisResult + " обломков и добил видимые, еду на склад");
                        execStep44(obj, obj2, obj3, obj10);
                        return null;
                    }

                    Predicate obj11 = resolvePredicate63((AncientBotController.Settings)obj3);
                    if (InventoryHoldController.find(player, obj11) < 0) {
                        execStep44(obj, obj2, obj3, "Кончился TNT, еду на склад");
                        return null;
                    }

                    Predicate obj12 = resolvePredicate143();
                    if (InventoryHoldController.find(player, obj12) < 0) {
                        execStep44(obj, obj2, obj3, "Нечем поджигать, еду на склад");
                        return null;
                    }

                    TntExcavationController obj13 = ((AncientBotController)obj).tntExcavationController1;
                    Object blastResult = AncientBotController.Settings.blastImpl(obj3);
                    ClientMiningGrid clientMiningGrid4 = ((AncientBotController)obj).clientMiningGrid1;
                    MiningPathFollower miningPathFollower3 = ((AncientBotController)obj).miningPathFollower1;
                    BlockMiningController blockMiningController3 = ((AncientBotController)obj).blockMiningController1;
                    double d3 = ((AncientBotController)obj).coord195;
                    obj8 = TntExcavationController.tickImpl(obj13, obj2, blastResult, clientMiningGrid4, miningPathFollower3, blockMiningController3, d3);
                }
            } else {
                TntExcavationController obj7 = ((AncientBotController)obj).tntExcavationController1;
                Object blastResult2 = AncientBotController.Settings.blastImpl(obj3);
                ClientMiningGrid clientMiningGrid2 = ((AncientBotController)obj).clientMiningGrid1;
                MiningPathFollower miningPathFollower = ((AncientBotController)obj).miningPathFollower1;
                BlockMiningController blockMiningController = ((AncientBotController)obj).blockMiningController1;
                double d = ((AncientBotController)obj).coord195;
                obj8 = TntExcavationController.tickImpl(obj7, obj2, blastResult2, clientMiningGrid2, miningPathFollower, blockMiningController, d);
            }

            if (!((String)TntExcavationController.failureImpl(((AncientBotController)obj).tntExcavationController1)).isEmpty()) {
                Consumer onMessage3 = ((AncientBotController)obj).onMessage;
                Object failureResult = TntExcavationController.failureImpl(((AncientBotController)obj).tntExcavationController1);
                onMessage3.accept(failureResult);
                return null;
            }

            execStep376(obj, obj2, obj3, player);
            if (obj8 == null) {
                execStep841(obj, player);
                ((AncientBotController)obj).enabled258 = true;
                ((AncientBotController)obj).coord194 = 0.6;
                boolean activeResult = TntExcavationController.activeImpl(((AncientBotController)obj).tntExcavationController1);
                Object obj14;
                if (activeResult) {
                    obj14 = TntExcavationController.statusImpl(((AncientBotController)obj).tntExcavationController1);
                } else {
                    obj14 = "Думаю";
                }

                ((AncientBotController)obj).label362 = (String)obj14;
                return null;
            } else {
                Object destinationResult = MiningPathFollower.Step.destinationImpl(obj8);
                ((AncientBotController)obj).state334 = destinationResult;
                double speedResult = MiningPathFollower.Step.speedImpl(obj8);
                ((AncientBotController)obj).coord194 = speedResult;
                boolean standingResult = MiningPathFollower.Step.standingImpl(obj8);
                ((AncientBotController)obj).enabled259 = standingResult;
                ((AncientBotController)obj).enabled258 = true;
                Object statusResult2 = MiningPathFollower.Step.statusImpl(obj8);
                ((AncientBotController)obj).label362 = (String)statusResult2;
                return MiningPathFollower.Step.lookImpl(obj8);
            }
        }
    }

    public static boolean evalCheck97(Object obj) {
        if (((Minecraft)obj).level == null) {
            return false;
        }

        ResourceKey obj2 = ((Minecraft)obj).level.dimension();
        ResourceKey nether = Level.NETHER;
        return obj2 == nether;
    }

    public static void execStep230(Object obj, Object obj2) {
        DebrisHarvestController obj3 = ((AncientBotController)obj).debrisHarvestController1;
        MiningPathFollower miningPathFollower = ((AncientBotController)obj).miningPathFollower1;
        BlockMiningController blockMiningController = ((AncientBotController)obj).blockMiningController1;
        DebrisHarvestController.releaseImpl(obj3, obj2, miningPathFollower, blockMiningController);
        TntExcavationController tntExcavationController = ((AncientBotController)obj).tntExcavationController1;
        MiningPathFollower miningPathFollower2 = ((AncientBotController)obj).miningPathFollower1;
        BlockMiningController blockMiningController2 = ((AncientBotController)obj).blockMiningController1;
        TntExcavationController.cancelImpl(tntExcavationController, obj2, miningPathFollower2, blockMiningController2);
        MiningPathFollower miningPathFollower3 = ((AncientBotController)obj).miningPathFollower1;
        BlockMiningController blockMiningController3 = ((AncientBotController)obj).blockMiningController1;
        MiningPathFollower.stopImpl(miningPathFollower3, obj2, blockMiningController3);
        BlockMiningController.abortImpl(((AncientBotController)obj).blockMiningController1, obj2);
        BotStorageController.cancelImpl(((AncientBotController)obj).botStorageController1, obj2);
        TeleportCommandController.cancelImpl(((AncientBotController)obj).teleportCommandController1);
        CollisionPathPlanner.resetImpl(((AncientBotController)obj).collisionPathPlanner1);
        FireResistanceController.stopImpl(((AncientBotController)obj).fireResistanceController, obj2);
        BotFlightModifierController.cancelImpl(((AncientBotController)obj).botFlightModifierController);
        BotAimController.resetImpl(((AncientBotController)obj).botAimController);
        RotationController.release(obj);
        ((AncientBotController)obj).state334 = null;
        ((AncientBotController)obj).enabled258 = false;
        ((AncientBotController)obj).enabled259 = false;
        ((AncientBotController)obj).enabled260 = false;
        ((AncientBotController)obj).state335 = null;
    }

    public static void execStep274(Object obj, Object obj2, Object obj3) {
        LocalPlayer obj4 = ((Minecraft)obj2).player;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        ItemStack itemBySlot = obj4.getItemBySlot(chest);
        int elytra_thresholdResult = AncientBotController.Settings.elytra_thresholdImpl(obj3);
        boolean flag = GlowstoneInventory.check166(itemBySlot, elytra_thresholdResult);
        boolean flag2;
        if (FireResistanceController.potions(obj4) == 0 && FireResistanceController.left(obj4) <= 1800) {
            flag2 = true;
        } else {
            flag2 = false;
        }

        if (evalCheck97(obj2)) {
            if (flag) {
                int debrisResult = debrisImpl(obj4);
                int depositResult = AncientBotController.Settings.depositImpl(obj3);
                if (!AncientMiningRules.hasRequiredCount(debrisResult, depositResult)
                    && evalCheck335(obj4)
                    && !flag2
                    && !evalCheck341(obj, obj4, obj3)) {
                    execStep635(obj);
                    return;
                }
            }

            execStep44(obj, obj2, obj3, "Начинаю со склада");
        } else {
            int obj5 = FireResistanceController.potions(obj4);
            elytra_thresholdResult = AncientBotController.Settings.fire_stockImpl(obj3);
            boolean flag3;
            if (obj5 >= elytra_thresholdResult
                && (GlowstoneInventory.computeIndex127(obj4.inventoryMenu, 9, 45) != 0 || BotFlightModifierController.modifierActiveImpl(((AncientBotController)obj).botFlightModifierController))
                && !evalCheck341(obj, obj4, obj3)) {
                flag3 = false;
            } else {
                flag3 = true;
            }

            if (flag && debrisImpl(obj4) <= 0 && !flag3) {
                execStep424(obj, obj2, obj3, "Телепорт в ад");
                return;
            }

            execStep44(obj, obj2, obj3, "Начинаю со склада");
        }
    }

    public static Object resolveObject298(Object obj) {
        Object commandResult = TeleportCommandController.commandImpl(((AncientBotController)obj).teleportCommandController1);
        int i = TeleportCommandController.attemptsImpl(((AncientBotController)obj).teleportCommandController1);
        String str = ("/" + commandResult + ", попытка " + i + " из 4");
        if (!((String)TeleportCommandController.lastChatImpl(((AncientBotController)obj).teleportCommandController1)).isEmpty()) {
            Object obj2 = TeleportCommandController.lastChatImpl(((AncientBotController)obj).teleportCommandController1);
            str = (str + " — «" + obj2 + "»");
        }

        return str;
    }

    public static boolean evalCheck245(Object obj) {
        Stream obj2 = ((BossHealthOverlayAccessor)((Minecraft)obj).gui.hud.getBossOverlay()).veylance$events().values().stream();
        Predicate pred = resolvePredicate38();
        return obj2.anyMatch(pred);
    }

    public static void execStep635(Object obj) {
        AncientBotController.Phase mining = AncientBotController.Phase.mining;
        ((AncientBotController)obj).phase9 = mining;
        MillisTimer.resetImpl(((AncientBotController)obj).millisTimer5);
        MillisTimer.resetImpl(((AncientBotController)obj).millisTimer6);
        ((AncientBotController)obj).state333 = null;
        BotFlightModifierController.resetImpl(((AncientBotController)obj).botFlightModifierController);
        CollisionPathPlanner.resetImpl(((AncientBotController)obj).collisionPathPlanner1);
    }

    public static void execStep687(Object obj, boolean flag) {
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

    public static void execStep751(Object obj, Object obj2) {
        AncientBotController.Phase obj3 = ((AncientBotController)obj).phase9;
        AncientBotController.Phase dead = AncientBotController.Phase.dead;
        if (obj3 != dead) {
            long obj4 = System.currentTimeMillis();
            List list = ((AncientBotController)obj).entries95;
            Predicate pred = resolvePredicate44(obj4);
            list.removeIf(pred);
            List list2 = ((AncientBotController)obj).entries95;
            Long l = obj4;
            list2.add(l);
            Object obj5 = state330;
            Object[] args = new Object[3];
            Integer i = ((AncientBotController)obj).entries95.size();
            args[0] = i;
            AncientBotController.Phase phase = ((AncientBotController)obj).phase9;
            args[1] = phase;
            String str = ((AncientBotController)obj).label362;
            args[2] = str;
            ((Logger)obj5).info("Смерть ({} за 15 минут), фаза {}, статус: {}", args);
            if (((AncientBotController)obj).entries95.size() >= 3) {
                ((AncientBotController)obj).onMessage.accept("Три смерти за 15 минут");
            } else {
                execStep230(obj, obj2);
                AncientBotController.Phase dead2 = AncientBotController.Phase.dead;
                ((AncientBotController)obj).phase9 = dead2;
                LocalPlayer player = ((Minecraft)obj2).player;
                ((AncientBotController)obj).state336 = player;
                ((AncientBotController)obj).label362 = "Смерть, возрождаюсь";
                ((Minecraft)obj2).player.respawn();
            }
        }
    }

    public static void execStep841(Object obj, Object obj2) {
        Vec3 obj3 = ((LocalPlayer)obj2).position();
        ((AncientBotController)obj).state334 = obj3;
    }

    public static void execStep894(Object obj, Object obj2, Object obj3) {
        LocalPlayer player = ((Minecraft)obj2).player;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        ItemStack itemBySlot = player.getItemBySlot(chest);
        Item elytra = Items.ELYTRA;
        boolean flag = itemBySlot.is(elytra);
        if (FireResistanceController.runStep246(((AncientBotController)obj).fireResistanceController)
            && FireResistanceController.runStep301(((AncientBotController)obj).fireResistanceController, obj2, player)) {
            execStep841(obj, player);
            ((AncientBotController)obj).label362 = "Пью огнестойкость";
        } else {
            if (!((AncientBotController)obj).enabled256
                && flag
                && ((AncientBotController)obj).count804 < 3
                && MillisTimer.pollImpl(((AncientBotController)obj).millisTimer1, 2500L)) {
                QueuedCommandScheduler.sendDirect(player.connection, "fly", (Runnable)null);
                int i = ((AncientBotController)obj).count804 + 1;
                ((AncientBotController)obj).count804 = i;
            }

            boolean obj4 = ((AncientBotController)obj).enabled256;
            boolean flag2 = !obj4 || !flag;
            ((AncientBotController)obj).enabled260 = flag2;
            BotStorageController botStorageController = ((AncientBotController)obj).botStorageController1;
            Object loot_labelResult = AncientBotController.Settings.loot_labelImpl(obj3);
            Object supply_labelResult = AncientBotController.Settings.supply_labelImpl(obj3);
            int elytra_thresholdResult = AncientBotController.Settings.elytra_thresholdImpl(obj3);
            int fire_stockResult = AncientBotController.Settings.fire_stockImpl(obj3);
            Object loadoutResult = AncientBotController.Settings.loadoutImpl(obj3);
            BotStorageController.tickLoadoutImpl(botStorageController, obj2, loot_labelResult, supply_labelResult, elytra_thresholdResult, fire_stockResult, loadoutResult);
            if (!((String)BotStorageController.failureImpl(((AncientBotController)obj).botStorageController1)).isEmpty()) {
                Consumer onMessage = ((AncientBotController)obj).onMessage;
                Object obj5 = BotStorageController.failureImpl(((AncientBotController)obj).botStorageController1);
                onMessage.accept(obj5);
            } else {
                Object obj6 = BotStorageController.destinationImpl(((AncientBotController)obj).botStorageController1);
                ((AncientBotController)obj).state334 = obj6;
                Object statusResult = BotStorageController.statusImpl(((AncientBotController)obj).botStorageController1);
                ((AncientBotController)obj).label362 = (String)statusResult;
                Object obj7 = BotStorageController.targetImpl(((AncientBotController)obj).botStorageController1);
                if (obj7 != null) {
                    Object obj8 = InteractionPositionCandidates.resolveObject23(obj2, obj7);
                    if (obj8 != null) {
                        LookRotation obj9 = LookRotation.between(player.getEyePosition(), (Vec3)obj8);
                        RotationController.execStep785(obj, obj2, obj9);
                        ((AncientBotController)obj).state335 = obj7;
                    }
                }

                if (BotStorageController.completeImpl(((AncientBotController)obj).botStorageController1)) {
                    if (!((String)BotStorageController.warningImpl(((AncientBotController)obj).botStorageController1)).isEmpty()) {
                        Object obj10 = state330;
                        Object obj11 = BotStorageController.warningImpl(((AncientBotController)obj).botStorageController1);
                        ((Logger)obj10).info((String)obj11);
                        Object obj12 = BotStorageController.warningImpl(((AncientBotController)obj).botStorageController1);
                        MutableComponent component = Component.literal(("AncientBot: " + obj12));
                        player.sendOverlayMessage(component);
                    }

                    boolean obj13 = BotStorageController.missingFlightModifierImpl(((AncientBotController)obj).botStorageController1);
                    ((AncientBotController)obj).enabled257 = obj13;
                    BotStorageController.cancelImpl(((AncientBotController)obj).botStorageController1, obj2);
                    if (((AncientBotController)obj).enabled261) {
                        ((AncientBotController)obj).onMessage.accept("Обломки сложены, анархия скоро перезапустится");
                    } else if (!evalCheck335(player)) {
                        ((AncientBotController)obj).onMessage.accept("Инвентарь забит не обломками, некуда добывать — освободи место");
                    } else if (evalCheck341(obj, player, obj3)) {
                        ((AncientBotController)obj).onMessage.accept("После склада всё ещё нет TNT, огнива или кирки для обломков");
                    } else {
                        execStep424(obj, obj2, obj3, "Склад обслужен, телепорт в ад");
                    }
                }
            }
        }
    }

    public static boolean runStep374(Object obj, Object obj2) {
        if (evalCheck97(obj)) {
            return false;
        }

        Object loot_labelResult = AncientBotController.Settings.loot_labelImpl(obj2);
        Object supply_labelResult = AncientBotController.Settings.supply_labelImpl(obj2);
        return BotStorageController.nearby((Minecraft)obj, (String)loot_labelResult, (String)supply_labelResult, 64.0);
    }

    public static boolean evalCheck61(Object obj, Object obj2, Object obj3, Object obj4) {
        EquipmentSlot chest = EquipmentSlot.CHEST;
        ItemStack itemBySlot = ((LocalPlayer)obj4).getItemBySlot(chest);
        String str = null;
        int elytra_thresholdResult = AncientBotController.Settings.elytra_thresholdImpl(obj3);
        if (!GlowstoneInventory.check166(itemBySlot, elytra_thresholdResult)) {
            Item elytra = Items.ELYTRA;
            if (itemBySlot.is(elytra)) {
                int obj5 = runStep134(obj4);
                str = ("Элитры износились (" + obj5 + "), еду на склад");
            } else {
                str = "Нет элитр, еду на склад";
            }
        } else if (!evalCheck335(obj4) && GlowstoneInventory.computeIndex126(((LocalPlayer)obj4).inventoryMenu, 9, 45) < 0) {
            str = "Инвентарь заполнен, еду на склад";
        } else if (FireResistanceController.potions((LocalPlayer)obj4) == 0
            && FireResistanceController.left((LocalPlayer)obj4) <= 1800
            && !FireResistanceController.runStep246(((AncientBotController)obj).fireResistanceController)) {
            str = "Кончились зелья огнестойкости, еду на склад";
        } else if (!BlockMiningController.has_debris_pickaxe((LocalPlayer)obj4)) {
            DebrisHarvestController obj6 = ((AncientBotController)obj).debrisHarvestController1;
            BlockMiningController blockMiningController = ((AncientBotController)obj).blockMiningController1;
            if (!DebrisHarvestController.diggingImpl(obj6, obj2, blockMiningController)) {
                str = "Кирка для обломков износилась, еду на склад";
            }
        }

        if (str == null) {
            return false;
        }

        execStep44(obj, obj2, obj3, str);
        return true;
    }

    public static void execStep205(Object obj, Object obj2) {
        Vec3 obj3;
        int i2;
        label25: {
            obj3 = ((LocalPlayer)obj2).position();
            if (((AncientBotController)obj).state332 != null) {
                Object obj4 = ((AncientBotController)obj).state332;
                double d = obj3.distanceToSqr((Vec3)obj4);
                int i = d != 0.0025000000000000005
                    ? (!Double.isNaN(d) && !Double.isNaN(0.0025000000000000005) ? Double.compare(d, 0.0025000000000000005) : 1)
                    : 0;
                if (i < 0) {
                    i2 = ((AncientBotController)obj).count802 + 1;
                    break label25;
                }
            }

            i2 = 0;
        }

        ((AncientBotController)obj).count802 = i2;
        ((AncientBotController)obj).state332 = obj3;
    }

    public static void execStep376(Object obj, Object obj2, Object obj3, Object obj4) {
        int minedResult = DebrisHarvestController.minedImpl(((AncientBotController)obj).debrisHarvestController1);
        int countResult = TntExcavationController.countImpl(((AncientBotController)obj).tntExcavationController1);
        int i = minedResult + countResult;
        if (((AncientBotController)obj).state333 != null) {
            int obj5 = ((AncientBotController)obj).count801;
            if (i == obj5) {
                Vec3 obj6 = ((LocalPlayer)obj4).position();
                Object obj7 = ((AncientBotController)obj).state333;
                double d = obj6.distanceTo((Vec3)obj7);
                int i2 = d != 3.0 ? (!Double.isNaN(d) && !Double.isNaN(3.0) ? Double.compare(d, 3.0) : -1) : 0;
                if (i2 <= 0 && !TntExcavationController.committedImpl(((AncientBotController)obj).tntExcavationController1)) {
                    if (MillisTimer.hasElapsedImpl(((AncientBotController)obj).millisTimer6, 180000L)) {
                        execStep424(obj, obj2, obj3, "Три минуты без продвижения, возвращаюсь на хом в аду");
                    }

                    return;
                }
            }
        }

        Vec3 obj8 = ((LocalPlayer)obj4).position();
        ((AncientBotController)obj).state333 = obj8;
        ((AncientBotController)obj).count801 = i;
        MillisTimer.resetImpl(((AncientBotController)obj).millisTimer6);
    }

    public static void execStep424(Object obj, Object obj2, Object obj3, Object obj4) {
        DebrisHarvestController obj5 = ((AncientBotController)obj).debrisHarvestController1;
        MiningPathFollower miningPathFollower = ((AncientBotController)obj).miningPathFollower1;
        BlockMiningController blockMiningController = ((AncientBotController)obj).blockMiningController1;
        DebrisHarvestController.releaseImpl(obj5, obj2, miningPathFollower, blockMiningController);
        TntExcavationController tntExcavationController = ((AncientBotController)obj).tntExcavationController1;
        MiningPathFollower miningPathFollower2 = ((AncientBotController)obj).miningPathFollower1;
        BlockMiningController blockMiningController2 = ((AncientBotController)obj).blockMiningController1;
        TntExcavationController.cancelImpl(tntExcavationController, obj2, miningPathFollower2, blockMiningController2);
        MiningPathFollower miningPathFollower3 = ((AncientBotController)obj).miningPathFollower1;
        BlockMiningController blockMiningController3 = ((AncientBotController)obj).blockMiningController1;
        MiningPathFollower.stopImpl(miningPathFollower3, obj2, blockMiningController3);
        BotStorageController.cancelImpl(((AncientBotController)obj).botStorageController1, obj2);
        CollisionPathPlanner.resetImpl(((AncientBotController)obj).collisionPathPlanner1);
        TeleportCommandController teleportCommandController = ((AncientBotController)obj).teleportCommandController1;
        Object nether_homeResult = AncientBotController.Settings.nether_homeImpl(obj3);
        String str = ("home " + nether_homeResult);
        BooleanSupplier booleanSupplier = resolveBooleanSupplier32();
        TeleportCommandController.beginImpl(teleportCommandController, obj2, str, booleanSupplier);
        AncientBotController.Phase to_nether = AncientBotController.Phase.to_nether;
        ((AncientBotController)obj).phase9 = to_nether;
        ((AncientBotController)obj).label362 = (String)obj4;
    }

    public static boolean evalCheck335(Object obj) {
        return AncientMiningRules.canAcceptDebris(((LocalPlayer)obj).inventoryMenu, 9, 45);
    }

    public static boolean evalCheck341(Object obj, Object obj2, Object obj3) {
        Object tnt_nameResult = AncientBotController.Settings.tnt_nameImpl(obj3);
        return tntImpl(obj2, tnt_nameResult) == 0 || runStep369(obj2) == 0 || !BlockMiningController.has_debris_pickaxe((LocalPlayer)obj2);
    }

    public static boolean evalCheck351(Object obj, Object obj2, Object obj3) {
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

        int obj4 = AncientMiningRules.countEmptySlots(((LocalPlayer)obj3).inventoryMenu, 9, 45);
        boolean flag3 = obj4 < 2;
        int i;
        if (flag2) {
            i = GlowstoneInventory.computeIndex126(((LocalPlayer)obj3).inventoryMenu, 9, 45);
        } else {
            i = -1;
        }

        boolean obj5 = ((AncientBotController)obj).enabled255;
        if (obj5) {
            if (MillisTimer.hasElapsedImpl(((AncientBotController)obj).millisTimer4, 4000L)) {
                ((AncientBotController)obj).enabled255 = false;
                long l = System.currentTimeMillis() + 15000L;
                ((AncientBotController)obj).stamp226 = l;
                return false;
            }

            if ((i < 0 || !flag3 && AncientMiningRules.hasSpareInventoryCapacityImpl(obj3)) && !flag) {
                ((AncientBotController)obj).enabled255 = false;
                return false;
            }
        } else {
            if (!flag3 || i < 0) {
                return false;
            }

            if (((AncientBotController)obj).count802 < 4) {
                return false;
            }

            if (BlockMiningController.diggingImpl(((AncientBotController)obj).blockMiningController1, obj2)) {
                return false;
            }

            if (FireResistanceController.runStep246(((AncientBotController)obj).fireResistanceController)) {
                return false;
            }

            long obj6 = System.currentTimeMillis();
            long l2 = ((AncientBotController)obj).stamp226;
            if (Long.compare(obj6, l2) < 0) {
                return false;
            }

            ((AncientBotController)obj).enabled255 = true;
            MillisTimer.resetImpl(((AncientBotController)obj).millisTimer4);
        }

        if (i >= 0 && !flag && MillisTimer.hasElapsedImpl(((AncientBotController)obj).millisTimer3, 300L)) {
            Runnable obj7 = resolveRunnable165((Minecraft)obj2, i, (LocalPlayer)obj3);
            if (InventoryTransactions.run((Minecraft)obj2, obj7)) {
                MillisTimer.resetImpl(((AncientBotController)obj).millisTimer3);
            }
        }

        return true;
    }

    public static Predicate<ItemStack> makeReturn566(String str) {
        return new AncientBotController.PredicateHandler14(str);
    }

    public static Predicate<Long> makeReturn567(long l) {
        return new AncientBotController.PredicateHandler16(l);
    }

    public static BooleanSupplier makeReturn568(Minecraft mc, AncientBotController.Settings settings) {
        return new AncientBotController.BooleanSupplierHandler(mc, settings);
    }

    public static Predicate<ItemStack> makeReturn569(AncientBotController.Settings settings) {
        return new AncientBotController.PredicateHandler17(settings);
    }

    public static Runnable makeReturn570(Minecraft mc, int i, LocalPlayer player) {
        return new AncientBotController.RunnableHandler5(mc, i, player);
    }

    public static boolean readValue16(String str, ItemStack stack) {
        return lmb_tnt_0(str, stack);
    }

    public static boolean readValue18(long l, Long l2) {
        return lmb_died_0(l, l2);
    }

    public static boolean readValue19(Minecraft mc, AncientBotController.Settings settings) {
        return lmb_go_stash_0(mc, settings);
    }

    public static boolean readValue20() {
        return lmb_go_nether_0();
    }

    public static boolean readValue21(AncientBotController.Settings settings, ItemStack stack) {
        return lmb_tick_mining_0(settings, stack);
    }

    public static void writeValue8(Minecraft mc, int i, LocalPlayer player) {
        lmb_throw_junk_0(mc, i, player);
    }

    public static boolean readValue22(LerpingBossEvent lerpingBossEvent) {
        return lmb_restart_announced_0(lerpingBossEvent);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/ancient-bot");
        state330 = logger;
    }

    public enum Phase {
        start,
        to_stash,
        stash,
        to_nether,
        mining,
        dead;

        public static Object resolveObject394(Object obj) {
            Enum obj2 = Enum.valueOf(AncientBotController.Phase.class, (String)obj);
            return (AncientBotController.Phase)obj2;
        }

        public static Object resolveObject303() {
            return (AncientBotController.Phase[])values().clone();
        }

        public static Object resolveObject590() {
            AncientBotController.Phase[] obj = new AncientBotController.Phase[6];
            AncientBotController.Phase start2 = start;
            obj[0] = start2;
            AncientBotController.Phase to_stash2 = to_stash;
            obj[1] = to_stash2;
            AncientBotController.Phase stash2 = stash;
            obj[2] = stash2;
            AncientBotController.Phase to_nether2 = to_nether;
            obj[3] = to_nether2;
            AncientBotController.Phase mining2 = mining;
            obj[4] = mining2;
            AncientBotController.Phase dead2 = dead;
            obj[5] = dead2;
            return obj;
        }
    }

    public static final class PredicateHandler13 implements Predicate {
        public static final AncientBotController.PredicateHandler13 INSTANCE = new AncientBotController.PredicateHandler13();

        @Override
        public boolean test(Object obj) {
            return AncientMiningRules.isDebrisOrScrap((ItemStack)obj);
        }
    }

    public static final class PredicateHandler14 implements Predicate {
        private final String capture0;

        public PredicateHandler14(String str) {
            this.capture0 = str;
        }

        @Override
        public boolean test(Object obj) {
            return AncientBotController.readValue16(this.capture0, (ItemStack)obj);
        }
    }

    public static final class PredicateHandler15 implements Predicate {
        public static final AncientBotController.PredicateHandler15 INSTANCE = new AncientBotController.PredicateHandler15();

        @Override
        public boolean test(Object obj) {
            return AncientMiningRules.isIgnitionItem((ItemStack)obj);
        }
    }

    public static final class PredicateHandler16 implements Predicate {
        private final long capture0;

        public PredicateHandler16(long l) {
            this.capture0 = l;
        }

        @Override
        public boolean test(Object obj) {
            return AncientBotController.readValue18(this.capture0, (Long)obj);
        }
    }

    public static final class BooleanSupplierHandler implements BooleanSupplier {
        private final Minecraft capture0;
        private final AncientBotController.Settings capture1;

        public BooleanSupplierHandler(Minecraft mc, AncientBotController.Settings settings) {
            this.capture0 = mc;
            this.capture1 = settings;
        }

        @Override
        public boolean getAsBoolean() {
            return AncientBotController.readValue19(this.capture0, this.capture1);
        }
    }

    public static final class BooleanSupplierHandler2 implements BooleanSupplier {
        public static final AncientBotController.BooleanSupplierHandler2 INSTANCE = new AncientBotController.BooleanSupplierHandler2();

        @Override
        public boolean getAsBoolean() {
            return AncientBotController.readValue20();
        }
    }

    public static final class PredicateHandler17 implements Predicate {
        private final AncientBotController.Settings capture0;

        public PredicateHandler17(AncientBotController.Settings settings) {
            this.capture0 = settings;
        }

        @Override
        public boolean test(Object obj) {
            return AncientBotController.readValue21(this.capture0, (ItemStack)obj);
        }
    }

    public static final class PredicateHandler18 implements Predicate {
        public static final AncientBotController.PredicateHandler18 INSTANCE = new AncientBotController.PredicateHandler18();

        @Override
        public boolean test(Object obj) {
            return AncientMiningRules.isIgnitionItem((ItemStack)obj);
        }
    }

    public static final class RunnableHandler5 implements Runnable {
        private final Minecraft capture0;
        private final int capture1;
        private final LocalPlayer capture2;

        public RunnableHandler5(Minecraft mc, int i, LocalPlayer player) {
            this.capture0 = mc;
            this.capture1 = i;
            this.capture2 = player;
        }

        @Override
        public void run() {
            AncientBotController.writeValue8(this.capture0, this.capture1, this.capture2);
        }
    }

    public static final class PredicateHandler19 implements Predicate {
        public static final AncientBotController.PredicateHandler19 INSTANCE = new AncientBotController.PredicateHandler19();

        @Override
        public boolean test(Object obj) {
            return AncientBotController.readValue22((LerpingBossEvent)obj);
        }
    }

    public record Settings(
        String stash_home,
        String nether_home,
        String loot_label,
        String supply_label,
        String tnt_name,
        int deposit,
        int tnt_stock,
        int igniter_stock,
        int elytra_threshold,
        int fire_stock,
        int spacing,
        int search_radius,
        int retreat
    ) {
        public TntExcavationController.Settings blast() {
            return (TntExcavationController.Settings)blastImpl(this);
        }

        public BotStorageController.Loadout loadout() {
            return (BotStorageController.Loadout)loadoutImpl(this);
        }

        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText72((AncientBotController.Settings)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum193((AncientBotController.Settings)instance);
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

        public String tnt_name() {
            return (String)tnt_nameImpl(this);
        }

        public int deposit() {
            return depositImpl(this);
        }

        public int tnt_stock() {
            Object instance = this;
            return ((AncientBotController.Settings)instance).tnt_stock;
                }

        public int igniter_stock() {
            Object instance = this;
            return ((AncientBotController.Settings)instance).igniter_stock;
                }

        public int elytra_threshold() {
            return elytra_thresholdImpl(this);
        }

        public int fire_stock() {
            return fire_stockImpl(this);
        }

        public int spacing() {
            return spacingImpl(this);
        }

        public int search_radius() {
            return search_radiusImpl(this);
        }

        public int retreat() {
            return retreatImpl(this);
        }

        private boolean lmb_loadout_0(ItemStack var1_arg) {
            Object obj = this;
            Object obj2 = var1_arg;
            String tnt_name = ((AncientBotController.Settings)obj).tnt_name;
            return AncientMiningRules.tnt((ItemStack)obj2, tnt_name);
                }

        private static Predicate<ItemStack> resolvePredicate208() {
            return AncientBotController.Settings.PredicateHandler21.INSTANCE;
        }

        private static Predicate<ItemStack> resolvePredicate3(AncientBotController.Settings settings) {
            return makeReturn673(settings);
        }

        private static Predicate<ItemStack> resolvePredicate37() {
            return AncientBotController.Settings.PredicateHandler23.INSTANCE;
        }

        private static Predicate<ItemStack> resolvePredicate195() {
            return AncientBotController.Settings.PredicateHandler24.INSTANCE;
        }

        private static String buildText72(AncientBotController.Settings settings) {
            return RecordSupport.toString(
                settings,
                AncientBotController.Settings.class,
                "stash_home;nether_home;loot_label;supply_label;tnt_name;deposit;tnt_stock;igniter_stock;elytra_threshold;fire_stock;spacing;search_radius;retreat",
                "1:stash_home\n1:nether_home\n1:loot_label\n1:supply_label\n1:tnt_name\n1:deposit\n1:tnt_stock\n1:igniter_stock\n1:elytra_threshold\n1:fire_stock\n1:spacing\n1:search_radius\n1:retreat"
            );
        }

        private static int calcNum193(AncientBotController.Settings settings) {
            return RecordSupport.hashCode(
                settings,
                AncientBotController.Settings.class,
                "stash_home;nether_home;loot_label;supply_label;tnt_name;deposit;tnt_stock;igniter_stock;elytra_threshold;fire_stock;spacing;search_radius;retreat",
                "1:stash_home\n1:nether_home\n1:loot_label\n1:supply_label\n1:tnt_name\n1:deposit\n1:tnt_stock\n1:igniter_stock\n1:elytra_threshold\n1:fire_stock\n1:spacing\n1:search_radius\n1:retreat"
            );
        }

        private static boolean evalCheck462(AncientBotController.Settings settings, Object obj) {
            return RecordSupport.equals(
                settings,
                obj,
                AncientBotController.Settings.class,
                "stash_home;nether_home;loot_label;supply_label;tnt_name;deposit;tnt_stock;igniter_stock;elytra_threshold;fire_stock;spacing;search_radius;retreat",
                "1:stash_home\n1:nether_home\n1:loot_label\n1:supply_label\n1:tnt_name\n1:deposit\n1:tnt_stock\n1:igniter_stock\n1:elytra_threshold\n1:fire_stock\n1:spacing\n1:search_radius\n1:retreat"
            );
        }

        public static Object blastImpl(Object instance) {
            String tnt_name = ((AncientBotController.Settings)instance).tnt_name;
            double spacing = ((AncientBotController.Settings)instance).spacing;
            int search_radius = ((AncientBotController.Settings)instance).search_radius;
            int retreat = ((AncientBotController.Settings)instance).retreat;
            return new TntExcavationController.Settings(tnt_name, spacing, search_radius, retreat);
        }

        public static int depositImpl(Object instance) {
            return ((AncientBotController.Settings)instance).deposit;
        }

        public static int elytra_thresholdImpl(Object instance) {
            return ((AncientBotController.Settings)instance).elytra_threshold;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck462((AncientBotController.Settings)instance, obj);
        }

        public static int fire_stockImpl(Object instance) {
            return ((AncientBotController.Settings)instance).fire_stock;
        }

        public static Object loadoutImpl(Object instance) {
            Predicate obj = resolvePredicate208();
            String tnt_name = ((AncientBotController.Settings)instance).tnt_name;
            String str = ("TNT «" + tnt_name + "»");
            Predicate pred = resolvePredicate3((AncientBotController.Settings)instance);
            int tnt_stock = ((AncientBotController.Settings)instance).tnt_stock;
            BotStorageController.Stock stock = new BotStorageController.Stock(str, pred, tnt_stock, true, true);
            Predicate pred2 = resolvePredicate37();
            int igniter_stock = ((AncientBotController.Settings)instance).igniter_stock;
            BotStorageController.Stock stock2 = new BotStorageController.Stock("огниво", pred2, igniter_stock, true, false);
            Predicate pred3 = resolvePredicate195();
            BotStorageController.Stock stock3 = new BotStorageController.Stock("кирку для обломков", pred3, 1, true, false);
            List list = List.of(stock, stock2, stock3);
            return new BotStorageController.Loadout("обломки", obj, list);
        }

        public static Object loot_labelImpl(Object instance) {
            return ((AncientBotController.Settings)instance).loot_label;
        }

        public static Object nether_homeImpl(Object instance) {
            return ((AncientBotController.Settings)instance).nether_home;
        }

        public static int retreatImpl(Object instance) {
            return ((AncientBotController.Settings)instance).retreat;
        }

        public static int search_radiusImpl(Object instance) {
            return ((AncientBotController.Settings)instance).search_radius;
        }

        public static int spacingImpl(Object instance) {
            return ((AncientBotController.Settings)instance).spacing;
        }

        public static Object stash_homeImpl(Object instance) {
            return ((AncientBotController.Settings)instance).stash_home;
        }

        public static Object supply_labelImpl(Object instance) {
            return ((AncientBotController.Settings)instance).supply_label;
        }

        public static Object tnt_nameImpl(Object instance) {
            return ((AncientBotController.Settings)instance).tnt_name;
        }

        public static Predicate<ItemStack> makeReturn673(AncientBotController.Settings settings) {
            return new AncientBotController.Settings.PredicateHandler22(settings);
        }

        public static boolean readValue188(AncientBotController.Settings settings, ItemStack stack) {
            return settings.lmb_loadout_0(stack);
        }

        public static final class PredicateHandler21 implements Predicate {
            public static final AncientBotController.Settings.PredicateHandler21 INSTANCE = new AncientBotController.Settings.PredicateHandler21();

            @Override
            public boolean test(Object obj) {
                return AncientMiningRules.isDebrisOrScrap((ItemStack)obj);
            }
        }

        public static final class PredicateHandler22 implements Predicate {
            private final AncientBotController.Settings capture0;

            public PredicateHandler22(AncientBotController.Settings settings) {
                this.capture0 = settings;
            }

            @Override
            public boolean test(Object obj) {
                return AncientBotController.Settings.readValue188(this.capture0, (ItemStack)obj);
            }
        }

        public static final class PredicateHandler23 implements Predicate {
            public static final AncientBotController.Settings.PredicateHandler23 INSTANCE = new AncientBotController.Settings.PredicateHandler23();

            @Override
            public boolean test(Object obj) {
                return AncientMiningRules.isIgnitionItem((ItemStack)obj);
            }
        }

        public static final class PredicateHandler24 implements Predicate {
            public static final AncientBotController.Settings.PredicateHandler24 INSTANCE = new AncientBotController.Settings.PredicateHandler24();

            @Override
            public boolean test(Object obj) {
                return AncientMiningRules.isUsableDebrisPickaxe((ItemStack)obj);
            }
        }
    }
}
