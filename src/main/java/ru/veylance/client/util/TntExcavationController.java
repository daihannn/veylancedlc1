package ru.veylance.client.util;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleRegistry;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.mixin.LocalPlayerAccessor1;

public final class TntExcavationController {
    private static final Object LOGGER;
    private static final int count812 = 16;
    private static final int count813 = 6000;
    private static final int count814 = 700;
    private static final int count815 = 20;
    private static final int count816 = 8000;
    private static final int count817 = 900;
    private static final int count818 = 4000;
    private static final int count819 = 512;
    private static final int[][] TERRAIN_SAMPLE_OFFSETS;
    private static final int[][] HAZARD_SAMPLE_OFFSETS;
    private static final long stamp227 = 600000L;
    private static final long stamp228 = 12000L;
    private static final long stamp229 = 3000L;
    private static final long stamp230 = 400L;
    private static final long stamp231 = 1200L;
    private static final long stamp232 = 1500L;
    private static final long stamp233 = 300L;
    private static final long stamp234 = 8000L;
    private static final long stamp235 = 700L;
    private static final long stamp236 = 60000L;
    private static final int count820 = 3;
    private static final int count821 = 3;
    private static final int count822 = 2;
    private static final int count823 = 3;
    private static final int count824 = 20;
    private static final int count825 = 3;
    private static final int count826 = 10;
    private static final int count827 = 2;
    private static final double coord197 = 5.0;
    private static final double coord198 = 0.95;
    private static final int[][] SEARCH_OFFSETS;
    private static final int count828 = 2500;
    private static final int count829 = 200;
    private static final int count830 = 3;
    private static final long stamp237 = 500L;
    private static final long stamp238 = 15000L;
    private static final long stamp239 = 90000L;
    private static final Direction[] HORIZONTAL_DIRECTIONS;
    private static final String[] DIRECTION_LABELS;
    private final InventoryHoldController inventorySelector;
    private final BlockPositionHistory positionHistory;
    private final List entries96;
    private final Map table80;
    private final MillisTimer millisTimer7;
    private final MillisTimer millisTimer8;
    private final MillisTimer millisTimer9;
    private TntExcavationController.Stage stage;
    private Object state337;
    private int count831;
    private int count832;
    private int count833;
    private Object spot;
    private Object state338;
    private Object state339;
    private Object state340;
    private Object state341;
    private int placementAttempts;
    private int count834;
    private TntExcavationController.Pending pendingAction;
    private int count835;
    private int count836;
    private float ratio1290;
    private float ratio1291;
    private Object explosionPosition;
    private float explosionRadius;
    private int explosionBlockCount;
    private int count837;
    private int completedCount;
    private boolean[] enabledArray8;
    private double craterRadius;
    private final List entries97;
    private int count838;
    private boolean enabled262;
    private int count839;
    private double coord199;
    private String status;
    private String failure;
    private String lastResult;

    public TntExcavationController() {
        this.inventorySelector = new InventoryHoldController();
        this.positionHistory = new BlockPositionHistory();
        this.entries96 = new ArrayList();
        this.table80 = new HashMap();
        this.millisTimer7 = new MillisTimer();
        this.millisTimer8 = new MillisTimer();
        this.millisTimer9 = new MillisTimer();
        this.stage = TntExcavationController.Stage.idle;
        this.count832 = -1;
        this.pendingAction = TntExcavationController.Pending.none;
        this.count835 = -1;
        this.explosionRadius = -1.0F;
        this.explosionBlockCount = -1;
        this.count837 = -1;
        this.entries97 = new ArrayList();
        this.status = "";
        this.failure = "";
        this.lastResult = "";
    }

    public void reset(Minecraft minecraft, MiningPathFollower follower, BlockMiningController miner) {
        resetImpl(this, minecraft, follower, miner);
    }

    public void cancel(Minecraft minecraft, MiningPathFollower follower, BlockMiningController miner) {
        cancelImpl(this, minecraft, follower, miner);
    }

    public void drop() {
        dropImpl(this);
    }

    public boolean committed() {
        return committedImpl(this);
    }

    public boolean surveying() {
        return surveyingImpl(this);
    }

    public double crater_radius() {
        return craterRadiusImpl(this);
    }

    public boolean active() {
        return activeImpl(this);
    }

    public String status() {
        return (String)statusImpl(this);
    }

    public String failure() {
        return (String)failureImpl(this);
    }

    public int count() {
        return countImpl(this);
    }

    public String last_result() {
        return (String)last_resultImpl(this);
    }

    public BlockPos spot() {
        return (BlockPos)spotImpl(this);
    }

    public void observe(BlockPos position) {
        observeImpl(this, position);
    }

    public void explosion(Vec3 position, float radius, int blockCount) {
        explosionImpl(this, position, radius, blockCount);
    }

    public MiningPathFollower.Step tick(
        Minecraft minecraft,
        TntExcavationController.Settings settings,
        ClientMiningGrid grid,
        MiningPathFollower follower,
        BlockMiningController miner,
        double maxSpeed
    ) {
        return (MiningPathFollower.Step)tickImpl(this, minecraft, settings, grid, follower, miner, maxSpeed);
    }

    public static boolean untouched(ClientLevel level, BlockPos position) {
        return untouchedImpl(level, position);
    }

    public static int[][] sphere(int radius) {
        return (int[][])sphereImpl(radius);
    }

    public void after_tick(Minecraft minecraft) {
        after_tickImpl(this, minecraft);
    }

    public static double crater_radius(BlockPos center, List positions) {
        return estimateCraterRadiusImpl(center, positions);
    }

    public static List survey_points(BlockPathfinder.Grid grid, BlockPos pos, List list, double d, BlockPos pos2) {
        return (List)survey_pointsImpl(grid, pos, list, d, pos2);
    }

    private static void lmb_junk_0(Minecraft var0_arg, int i, LocalPlayer var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        ContainerInput containerInput = ContainerInput.THROW;
        gameMode.handleContainerInput(0, i, 1, containerInput, (Player)obj2);
        }

    private static boolean lmb_place_1(TntExcavationController.Settings var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object tnt_nameResult = TntExcavationController.Settings.tnt_nameImpl(obj);
        return AncientMiningRules.tnt((ItemStack)obj2, (String)tnt_nameResult);
        }

    private static boolean lmb_place_0(TntExcavationController.Settings var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object tnt_nameResult = TntExcavationController.Settings.tnt_nameImpl(obj);
        return AncientMiningRules.tnt((ItemStack)obj2, (String)tnt_nameResult);
        }

    private static double lmb_candidates_0(BlockPos origin_arg, BlockPos candidate_arg) {
        Object origin = origin_arg;
        Object candidate = candidate_arg;
        double d = Math.sqrt(((BlockPos)candidate).distSqr((Vec3i)origin));
        int y = ((BlockPos)candidate).getY();
        int y2 = ((BlockPos)origin).getY();
        double d2 = Math.abs(y - y2);
        double d3 = 0.5 * d2;
        return d + d3;
        }

    private static boolean lmb_tick_0(Long var0_arg) {
        Object obj = var0_arg;
        long l = (Long)obj;
        long l2 = System.currentTimeMillis();
        int i = Long.compare(l, l2);
        return i <= 0;
        }

    private static Predicate<Long> resolvePredicate22() {
        return ((Predicate)((_p0) -> TntExcavationController.readValue121((Long)_p0)));
    }

    private static ToDoubleFunction resolveToDoubleFunction16(BlockPos pos) {
        return makeReturn626(pos);
    }

    private static Predicate<ItemStack> resolvePredicate150(TntExcavationController.Settings settings) {
        return makeReturn627(settings);
    }

    private static Predicate<ItemStack> resolvePredicate225(TntExcavationController.Settings settings) {
        return makeReturn628(settings);
    }

    private static Runnable resolveRunnable53(Minecraft mc, int i, LocalPlayer player) {
        return makeReturn629(mc, i, player);
    }

    private static Predicate<ItemStack> resolvePredicate199() {
        return ((Predicate)((_p0) -> AncientMiningRules.isIgnitionItem((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate113() {
        return ((Predicate)((_p0) -> AncientMiningRules.isIgnitionItem((ItemStack)_p0)));
    }

    private static Predicate<PrimedTnt> resolvePredicate67() {
        return ((Predicate)((_p0) -> ((PrimedTnt)_p0).isAlive()));
    }

    public static boolean activeImpl(Object instance) {
        TntExcavationController.Stage stage = ((TntExcavationController)instance).stage;
        TntExcavationController.Stage idle = TntExcavationController.Stage.idle;
        return stage != idle;
    }

    public static void after_tickImpl(Object instance, Object minecraft) {
        TntExcavationController.Pending pendingAction = ((TntExcavationController)instance).pendingAction;
        TntExcavationController.Pending none = TntExcavationController.Pending.none;
        if (pendingAction != none && ((Minecraft)minecraft).player != null && ((Minecraft)minecraft).level != null) {
            LocalPlayer player = ((Minecraft)minecraft).player;
            LocalPlayerAccessor1 localPlayerAccessor1 = (LocalPlayerAccessor1)player;
            Vec3 eyePosition = player.getEyePosition();
            float f = localPlayerAccessor1.veylance$lastSentPitch();
            float f2 = localPlayerAccessor1.veylance$lastSentYaw();
            Vec3 vec = Vec3.directionFromRotation(f, f2);
            ClientLevel level = ((Minecraft)minecraft).level;
            double d = player.blockInteractionRange();
            Vec3 vec2 = vec.scale(d);
            Vec3 vec3 = eyePosition.add(vec2);
            Block outline = Block.OUTLINE;
            Fluid none2 = Fluid.NONE;
            ClipContext clipContext = new ClipContext(eyePosition, vec3, outline, none2, player);
            BlockHitResult blockHitResult = level.clip(clipContext);
            Type type = blockHitResult.getType();
            Type block = Type.BLOCK;
            if (type == block) {
                boolean obj3;
                label42: {
                    TntExcavationController.Pending pendingAction2 = ((TntExcavationController)instance).pendingAction;
                    TntExcavationController.Pending place = TntExcavationController.Pending.place;
                    if (pendingAction2 == place && ((TntExcavationController)instance).state339 != null) {
                        BlockPos blockPos = blockHitResult.getBlockPos();
                        Object obj = ((TntExcavationController)instance).state339;
                        if (blockPos.equals(obj)) {
                            Direction direction = blockHitResult.getDirection();
                            Object obj2 = ((TntExcavationController)instance).state340;
                            if (direction == obj2) {
                                obj3 = true;
                                break label42;
                            }
                        }
                    }

                    obj3 = false;
                }

                boolean obj4;
                label35: {
                    TntExcavationController.Pending pendingAction3 = ((TntExcavationController)instance).pendingAction;
                    TntExcavationController.Pending ignite = TntExcavationController.Pending.ignite;
                    if (pendingAction3 == ignite) {
                        BlockPos blockPos2 = blockHitResult.getBlockPos();
                        Object spot = ((TntExcavationController)instance).spot;
                        if (blockPos2.equals(spot)) {
                            obj4 = true;
                            break label35;
                        }
                    }

                    obj4 = false;
                }

                if (obj3 || obj4) {
                    InteractionHand mainHand = InteractionHand.MAIN_HAND;
                    BlockInteractionPackets.place((Minecraft)minecraft, mainHand, blockHitResult);
                    InteractionHand mainHand2 = InteractionHand.MAIN_HAND;
                    SwingAnimation attackAnimation = player.getMainHandItem().getAttackAnimation();
                    player.swing(mainHand2, attackAnimation, false);
                    InteractionHand mainHand3 = InteractionHand.MAIN_HAND;
                    BlockInteractionPackets.swing((Minecraft)minecraft, mainHand3);
                    TntExcavationController.Pending none3 = TntExcavationController.Pending.none;
                    ((TntExcavationController)instance).pendingAction = none3;
                    int placementAttempts = ((TntExcavationController)instance).placementAttempts + 1;
                    ((TntExcavationController)instance).placementAttempts = placementAttempts;
                    MillisTimer.resetImpl(((TntExcavationController)instance).millisTimer8);
                    if (obj4) {
                        float health = player.getHealth();
                        ((TntExcavationController)instance).ratio1290 = health;
                    }
                }
            }
        }
    }

    public static void cancelImpl(Object instance, Object minecraft, Object follower, Object miner) {
        TntExcavationController.Stage stage = ((TntExcavationController)instance).stage;
        TntExcavationController.Stage idle = TntExcavationController.Stage.idle;
        if (stage != idle) {
            MiningPathFollower.stopImpl(follower, minecraft, miner);
        }

        dropImpl(instance);
    }

    public static boolean committedImpl(Object instance) {
        int obj = ((TntExcavationController)instance).stage.ordinal();

        return switch (obj) {
            case 8 -> ((TntExcavationController)instance).placementAttempts > 0;
            case 9, 10, 11, 12, 13 -> true;
            default -> false;
        };
    }

    public static int countImpl(Object instance) {
        return ((TntExcavationController)instance).completedCount;
    }

    public static double craterRadiusImpl(Object instance) {
        return ((TntExcavationController)instance).craterRadius;
    }

    public static double estimateCraterRadiusImpl(Object center, Object positions) {
        Object obj = center;
        Object obj2 = positions;
        if (((List)positions).size() < 5) {
            return 0.0;
        }

        int obj3 = ((List)positions).size();
        double[] doubles = new double[obj3];
        int i = 0;

        while (true) {
            int length = Array.getLength(doubles);
            if (i >= length) {
                Arrays.sort(doubles);
                int i2 = Array.getLength(doubles) - 1;
                double d2 = Array.getLength(doubles) - 1;
                int i3 = (int)Math.floor(0.95 * d2);
                int i4 = Math.min(i2, i3);
                return doubles[i4];
            }

            Object obj4 = ((List)obj2).get(i);
            double d = Math.sqrt(((BlockPos)obj4).distSqr((Vec3i)obj));
            doubles[i] = d;
            i++;
        }

    }

    public static void dropImpl(Object instance) {
        TntExcavationController.Stage idle = TntExcavationController.Stage.idle;
        ((TntExcavationController)instance).stage = idle;
        ((TntExcavationController)instance).state337 = null;
        ((TntExcavationController)instance).spot = null;
        ((TntExcavationController)instance).state338 = null;
        ((TntExcavationController)instance).state339 = null;
        ((TntExcavationController)instance).state341 = null;
        TntExcavationController.Pending none = TntExcavationController.Pending.none;
        ((TntExcavationController)instance).pendingAction = none;
        ((TntExcavationController)instance).count835 = -1;
        ((TntExcavationController)instance).explosionPosition = null;
        ((TntExcavationController)instance).enabledArray8 = (boolean[])null;
        ((TntExcavationController)instance).entries97.clear();
    }

    public static void explosionImpl(Object instance, Object position, float radius, int blockCount) {
        if (((TntExcavationController)instance).spot != null) {
            Vec3 obj = Vec3.atCenterOf((Vec3i)((TntExcavationController)instance).spot);
            double d = ((Vec3)position).distanceTo(obj);
            int i = d != 3.0 ? (!Double.isNaN(d) && !Double.isNaN(3.0) ? Double.compare(d, 3.0) : 1) : 0;
            if (i <= 0) {
                ((TntExcavationController)instance).explosionPosition = position;
                ((TntExcavationController)instance).explosionRadius = radius;
                ((TntExcavationController)instance).explosionBlockCount = blockCount;
            }
        }
    }

    public static Object failureImpl(Object instance) {
        return ((TntExcavationController)instance).failure;
    }

    public static Object last_resultImpl(Object instance) {
        return ((TntExcavationController)instance).lastResult;
    }

    public static void observeImpl(Object instance, Object position) {
        BlockPositionHistory.recordImpl(((TntExcavationController)instance).positionHistory, position);
    }

    public static void resetImpl(Object instance, Object minecraft, Object follower, Object miner) {
        cancelImpl(instance, minecraft, follower, miner);
        BlockPositionHistory.clearImpl(((TntExcavationController)instance).positionHistory);
        ((TntExcavationController)instance).entries96.clear();
        ((TntExcavationController)instance).table80.clear();
        ((TntExcavationController)instance).count832 = -1;
        ((TntExcavationController)instance).count833 = 0;
        ((TntExcavationController)instance).count834 = 0;
        ((TntExcavationController)instance).completedCount = 0;
        ((TntExcavationController)instance).craterRadius = 0.0;
        ((TntExcavationController)instance).lastResult = "";
        ((TntExcavationController)instance).failure = "";
    }

    public static Object sphereImpl(int radius) {
        int obj = radius;
        ArrayList list = new ArrayList();

        for (int i = -radius; i <= obj; i++) {
            for (int i2 = -obj; i2 <= obj; i2++) {
                for (int i3 = -obj; i3 <= obj; i3++) {
                    int obj2 = i * i;
                    int i4 = i2 * i2;
                    int i5 = obj2 + i4;
                    int i6 = i3 * i3;
                    int i7 = i5 + i6;
                    int i8 = obj * obj;
                    if (i7 <= i8) {
                        int[] obj3 = new int[]{i, i2, i3};
                        list.add(obj3);
                    }
                }
            }
        }

        int[][] obj4 = new int[0][];
        Object[] args = list.toArray((Object[])obj4);
        return (int[][])args;
    }

    public static Object spotImpl(Object instance) {
        return ((TntExcavationController)instance).spot;
    }

    public static Object statusImpl(Object instance) {
        return ((TntExcavationController)instance).status;
    }

    public static Object survey_pointsImpl(Object obj, Object obj2, Object obj3, double d, Object obj4) {
        Object obj5 = obj;
        Object obj6 = obj2;
        Object obj7 = obj4;
        ArrayList list = new ArrayList();

        for (Object obj8 : (List)obj3) {
            BlockPos obj9 = (BlockPos)obj8;
            int x2 = obj9.getX();
            int y2 = obj9.getY();
            int z2 = obj9.getZ();
            if (((BlockPathfinder.Grid)obj5).kind(x2, y2, z2) == 0) {
                int x3 = obj9.getX();
                int i = obj9.getY() + 1;
                int z3 = obj9.getZ();
                if (((BlockPathfinder.Grid)obj5).kind(x3, i, z3) == 0) {
                    list.add(obj9);
                }
            }
        }

        if (list.isEmpty()) {
            return List.of();
        }

        double obj10 = d / 2.0;
        double d2 = Math.max(1.0, obj10);
        double d3 = Math.sqrt(0.5);
        double d4 = d2 * d3;
        double[][] doubles = new double[11][];
        double[] doubles2 = new double[]{0.0, 0.0, 0.0};
        ((Object[])doubles)[0] = doubles2;
        double[] doubles3 = new double[]{d2, 0.0, 0.0};
        ((Object[])doubles)[1] = doubles3;
        double[] doubles4 = new double[3];
        double d5 = -d2;
        doubles4[0] = d5;
        doubles4[1] = 0.0;
        doubles4[2] = 0.0;
        ((Object[])doubles)[2] = doubles4;
        double[] doubles5 = new double[]{0.0, 0.0, d2};
        ((Object[])doubles)[3] = doubles5;
        double[] doubles6 = new double[]{0.0, 0.0, 0.0};
        double d6 = -d2;
        doubles6[2] = d6;
        ((Object[])doubles)[4] = doubles6;
        double[] doubles7 = new double[]{0.0, d2, 0.0};
        ((Object[])doubles)[5] = doubles7;
        double[] doubles8 = new double[]{0.0, 0.0, 0.0};
        double d7 = -d2;
        doubles8[1] = d7;
        doubles8[2] = 0.0;
        ((Object[])doubles)[6] = doubles8;
        double[] doubles9 = new double[]{d4, 0.0, d4};
        ((Object[])doubles)[7] = doubles9;
        double[] doubles10 = new double[]{d4, 0.0, 0.0};
        double d8 = -d4;
        doubles10[2] = d8;
        ((Object[])doubles)[8] = doubles10;
        double[] doubles11 = new double[3];
        double d9 = -d4;
        doubles11[0] = d9;
        doubles11[1] = 0.0;
        doubles11[2] = d4;
        ((Object[])doubles)[9] = doubles11;
        double[] doubles12 = new double[3];
        double d10 = -d4;
        doubles12[0] = d10;
        doubles12[1] = 0.0;
        double d11 = -d4;
        doubles12[2] = d11;
        ((Object[])doubles)[10] = doubles12;
        ArrayList list2 = new ArrayList();
        int length = Array.getLength(doubles);

        for (int i2 = 0; i2 < length; i2++) {
            Object obj11 = ((Object[])doubles)[i2];
            double x = ((BlockPos)obj6).getX();
            double d12 = ((double[])obj11)[0];
            double d13 = x + d12;
            double y = ((BlockPos)obj6).getY();
            double d14 = ((double[])obj11)[1];
            double d15 = y + d14;
            double z = ((BlockPos)obj6).getZ();
            double d16 = ((double[])obj11)[2];
            double d17 = z + d16;
            BlockPos pos = null;
            double positiveInfinity = Double.POSITIVE_INFINITY;

            for (Object obj12 : list) {
                BlockPos obj13 = (BlockPos)obj12;
                double d18 = obj13.getX() - d13;
                double d19 = obj13.getY() - d15;
                double d20 = obj13.getZ() - d17;
                double d21 = d18 * d18;
                double d22 = d19 * d19;
                double d23 = d21 + d22;
                double d24 = d20 * d20;
                double d25 = d23 + d24;
                int i3 = d25 != positiveInfinity
                    ? (!Double.isNaN(d25) && !Double.isNaN(positiveInfinity) ? Double.compare(d25, positiveInfinity) : 1)
                    : 0;
                if (i3 < 0) {
                    positiveInfinity = d25;
                    pos = obj13;
                }
            }

            boolean obj14 = false;

            for (Object obj15 : list2) {
                double obj16 = ((BlockPos)obj15).distSqr(pos);
                int i4 = obj16 != 9.0 ? (!Double.isNaN(obj16) && !Double.isNaN(9.0) ? Double.compare(obj16, 9.0) : 1) : 0;
                boolean flag = i4 < 0;
                obj14 |= flag;
            }

            if (!obj14) {
                list2.add(pos);
            }
        }

        ArrayList obj17 = new ArrayList();

        while (!list2.isEmpty()) {
            Object first = list2.getFirst();
            BlockPos pos2 = (BlockPos)first;

            for (Object obj18 : list2) {
                BlockPos obj19 = (BlockPos)obj18;
                double d26 = obj19.distSqr((Vec3i)obj7);
                double d27 = pos2.distSqr((Vec3i)obj7);
                int i5 = d26 != d27 ? (!Double.isNaN(d26) && !Double.isNaN(d27) ? Double.compare(d26, d27) : 1) : 0;
                if (i5 < 0) {
                    pos2 = obj19;
                }
            }

            list2.remove(pos2);
            obj17.add(pos2);
            obj7 = pos2;
        }

        return obj17;

    }

    public static boolean surveyingImpl(Object instance) {
        TntExcavationController.Stage stage = ((TntExcavationController)instance).stage;
        TntExcavationController.Stage survey = TntExcavationController.Stage.survey;
        return stage == survey;
    }

    public static Object tickImpl(Object instance, Object minecraft, Object settings, Object grid, Object follower, Object miner, double maxSpeed) {
        LocalPlayer player = ((Minecraft)minecraft).player;
        Collection col = ((TntExcavationController)instance).table80.values();
        Predicate pred = resolvePredicate22();
        col.removeIf(pred);
        TntExcavationController.Stage stage = ((TntExcavationController)instance).stage;
        TntExcavationController.Stage idle = TntExcavationController.Stage.idle;
        if (stage == idle) {
            TntExcavationController.Stage search = TntExcavationController.Stage.search;
            ((TntExcavationController)instance).stage = search;
            ((TntExcavationController)instance).state337 = null;
            MillisTimer.resetImpl(((TntExcavationController)instance).millisTimer7);
        }

        int obj = ((TntExcavationController)instance).stage.ordinal();

        return switch (obj) {
            case 0, 1 -> resolveObject274(instance, minecraft, settings, grid, follower, miner, maxSpeed);
            case 2 -> resolveObject329(instance, minecraft, settings, grid, follower, miner, maxSpeed);
            case 3 -> resolveObject522(instance, minecraft, grid, follower, miner, maxSpeed);
            case 4 -> resolveObject6(instance, minecraft, grid, follower, miner);
            case 5 -> resolveObject496(instance, minecraft, settings, grid, follower, miner);
            case 6, 7 -> resolveObject379(instance, minecraft, grid, follower, miner, maxSpeed);
            case 8 -> resolveObject558(instance, minecraft, settings, grid, follower, miner);
            case 9 -> resolveObject116(instance, minecraft, follower, miner);
            case 10 -> resolveObject363(instance, minecraft, grid, follower, miner);
            case 11 -> resolveObject697(instance, minecraft, grid, follower, miner, maxSpeed);
            case 12 -> resolveObject295(instance, minecraft, grid);
            case 13 -> resolveObject293(instance, minecraft, grid);
            case 14 -> resolveObject238(instance, minecraft, grid, follower, miner, maxSpeed);
            default -> {
                throw Exceptions.rethrow(new MatchException((String)null, (Throwable)null));
            }
        };

    }

    public static boolean untouchedImpl(Object level, Object position) {
        Object obj = level;
        Object obj2 = position;
        int i = ((BlockPos)position).getX() - 6 >> 4;

        while (true) {
            int obj3 = ((BlockPos)obj2).getX() + 6 >> 4;
            if (i > obj3) {
                MutableBlockPos mutableBlockPos = new MutableBlockPos();
                int length = Array.getLength(TERRAIN_SAMPLE_OFFSETS);
                double length2 = Array.getLength(TERRAIN_SAMPLE_OFFSETS);
                int i2 = (int)Math.ceil(0.85 * length2);
                int i3 = length - i2;
                int i4 = 0;
                int i5 = 0;
                int[][] terrainSampleOffsets = TERRAIN_SAMPLE_OFFSETS;
                int length3 = Array.getLength(terrainSampleOffsets);

                for (int i6 = 0; i6 < length3; i6++) {
                    Object obj6 = ((Object[])terrainSampleOffsets)[i6];
                    int x = ((BlockPos)obj2).getX();
                    int i7 = ((int[])obj6)[0];
                    int i8 = x + i7;
                    int y = ((BlockPos)obj2).getY();
                    int i9 = ((int[])obj6)[1];
                    int i10 = y + i9;
                    int z = ((BlockPos)obj2).getZ();
                    int i11 = ((int[])obj6)[2];
                    int i12 = z + i11;
                    mutableBlockPos.set(i8, i10, i12);
                    if (AncientMiningRules.isNetherMiningTerrain(((ClientLevel)obj).getBlockState(mutableBlockPos))) {
                        i4++;
                    } else if (++i5 > i3) {
                        return false;
                    }
                }

                int[][] hazardSampleOffsets = HAZARD_SAMPLE_OFFSETS;
                int length4 = Array.getLength(hazardSampleOffsets);

                for (int i13 = 0; i13 < length4; i13++) {
                    Object obj7 = ((Object[])hazardSampleOffsets)[i13];
                    int x2 = ((BlockPos)obj2).getX();
                    int i14 = ((int[])obj7)[0];
                    int i15 = x2 + i14;
                    int y2 = ((BlockPos)obj2).getY();
                    int i16 = ((int[])obj7)[1];
                    int i17 = y2 + i16;
                    int z2 = ((BlockPos)obj2).getZ();
                    int i18 = ((int[])obj7)[2];
                    int i19 = z2 + i18;
                    mutableBlockPos.set(i15, i17, i19);
                    if (ClientMiningGrid.hazard(((ClientLevel)obj).getBlockState(mutableBlockPos))) {
                        return false;
                    }
                }

                int length5 = Array.getLength(TERRAIN_SAMPLE_OFFSETS);
                return AncientMiningRules.meetsTerrainCoverage(i4, length5, 0);
            }

            int obj4 = ((BlockPos)obj2).getZ() - 6 >> 4;

            while (true) {
                int obj5 = ((BlockPos)obj2).getZ() + 6 >> 4;
                if (obj4 > obj5) {
                    i++;
                    break;
                }

                if (!((ClientLevel)obj).hasChunk(i, obj4)) {
                    return false;
                }

                obj4++;
            }
        }

    }

    public static Object resolveObject6(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        LocalPlayer player = ((Minecraft)obj2).player;
        Object spot = ((TntExcavationController)obj).spot;
        int kindAtResult = ClientMiningGrid.kindAtImpl(obj3, spot);
        if (kindAtResult == 0) {
            BlockMiningController.abortImpl(obj5, obj2);
            TntExcavationController.Stage shelter = TntExcavationController.Stage.shelter;
            enterStageImpl(obj, shelter);
            return MiningPathFollower.Step.hold(player, "Прокладываю отход");
        }

        if (kindAtResult == 1) {
            int x = ((BlockPos)((TntExcavationController)obj).spot).getX();
            int y = ((BlockPos)((TntExcavationController)obj).spot).getY();
            int z = ((BlockPos)((TntExcavationController)obj).spot).getZ();
            if (!BlockPathfinder.opens_lava((BlockPathfinder.Grid)obj3, x, y, z) && !MillisTimer.hasElapsedImpl(((TntExcavationController)obj).millisTimer7, 12000L)) {
                ClientLevel level = ((Minecraft)obj2).level;
                Object spot2 = ((TntExcavationController)obj).spot;
                Vec3 vec = BlockMiningController.aim_point(level, player, (BlockPos)spot2);
                Vec3 vec2 = player.position();
                Object obj6 = ((TntExcavationController)obj).state338;
                boolean flag = MiningPathFollower.at(vec2, (BlockPos)obj6);
                if (vec != null && flag) {
                    Object spot3 = ((TntExcavationController)obj).spot;
                    BlockMiningController.tickImpl(obj5, obj2, spot3);
                }

                double obj7;
                boolean flag2;
                Vec3 vec3;
                label28: {
                    vec3 = MiningPathFollower.center((BlockPos)((TntExcavationController)obj).state338);
                    obj7 = 0.6;
                    if (flag) {
                        Object obj8 = ((TntExcavationController)obj).state338;
                        if (evalCheck287(obj3, obj8)) {
                            flag2 = true;
                            break label28;
                        }
                    }

                    flag2 = false;
                }

                if (vec == null) {
                    vec = Vec3.atCenterOf((Vec3i)((TntExcavationController)obj).spot);
                }

                return new MiningPathFollower.Step(vec3, obj7, flag2, vec, "Выкапываю место для TNT");
            }
        }

        Object spot4 = ((TntExcavationController)obj).spot;
        ClientMiningGrid.avoidImpl(obj3, spot4);
        return runStep272(obj, obj2, obj4, obj5, "Клетку под TNT не выкопать");
    }

    public static Object resolveObject116(Object obj, Object obj2, Object obj3, Object obj4) {
        LocalPlayer player = ((Minecraft)obj2).player;
        ClientLevel level = ((Minecraft)obj2).level;
        if (resolveObject308(obj, level) == null) {
            ClientLevel level2 = ((Minecraft)obj2).level;
            Object spot = ((TntExcavationController)obj).spot;
            BlockState blockState = level2.getBlockState((BlockPos)spot);
            net.minecraft.world.level.block.Block tnt = Blocks.TNT;
            if (blockState.is(tnt)) {
                ModuleRegistry instance = ModuleRegistry.INSTANCE;
                Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
                InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
                boolean flag;
                if (inventoryMoveModule != null
                    && (InventoryMoveModule.runStep384(inventoryMoveModule) || InventoryMoveModule.runStep33(inventoryMoveModule, player))
                    )
                 {
                    flag = true;
                } else {
                    flag = false;
                }

                AbstractContainerMenu containerMenu = player.containerMenu;
                InventoryMenu inventoryMenu = player.inventoryMenu;
                boolean flag2;
                if (containerMenu == inventoryMenu && player.inventoryMenu.getCarried().isEmpty() && ((Minecraft)obj2).gui.screen() == null) {
                    flag2 = true;
                } else {
                    flag2 = false;
                }

                int obj5;
                if (flag2) {
                    obj5 = GlowstoneInventory.computeIndex126(player.inventoryMenu, 9, 45);
                } else {
                    obj5 = -1;
                }

                if ((obj5 >= 0 || flag) && !MillisTimer.hasElapsedImpl(((TntExcavationController)obj).millisTimer7, 8000L)) {
                    if (obj5 >= 0 && !flag && MillisTimer.hasElapsedImpl(((TntExcavationController)obj).millisTimer8, 300L)) {
                        Runnable obj6 = resolveRunnable53((Minecraft)obj2, obj5, player);
                        if (InventoryTransactions.run((Minecraft)obj2, obj6)) {
                            MillisTimer.resetImpl(((TntExcavationController)obj).millisTimer8);
                        }
                    }

                    Vec3 obj7 = MiningPathFollower.center((BlockPos)((TntExcavationController)obj).state338);
                    Vec3 vec = Vec3.atCenterOf((Vec3i)((TntExcavationController)obj).spot);
                    return new MiningPathFollower.Step(obj7, 0.6, false, vec, "Выкидываю мусор к TNT");
                }

                TntExcavationController.Stage ignite = TntExcavationController.Stage.ignite;
                enterStageImpl(obj, ignite);
                ((TntExcavationController)obj).placementAttempts = 0;
                return MiningPathFollower.Step.hold(player, "Поджигаю TNT");
            }
        }

        return runStep16(obj, obj2, obj3, "TNT подожгли или он пропал");
    }

    public static Object resolveObject238(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, double d) {
        LocalPlayer player = ((Minecraft)obj2).player;
        int i = ((TntExcavationController)obj).count838;
        int i2 = ((TntExcavationController)obj).entries97.size();
        if (i < i2 && !MillisTimer.hasElapsedImpl(((TntExcavationController)obj).millisTimer7, 90000L)) {
            List obj6 = ((TntExcavationController)obj).entries97;
            int i7 = ((TntExcavationController)obj).count838;
            Object obj7 = obj6.get(i7);
            BlockPos pos = (BlockPos)obj7;
            BlockPos pos2 = MiningPathFollower.feet(player);
            int i8 = ((TntExcavationController)obj).count838 + 1;
            int i9 = ((TntExcavationController)obj).entries97.size();
            String str = ("Облетаю воронку, чтобы прогрузились обломки (" + i8 + " из " + i9 + ")");
            if (pos2.equals(pos)) {
                if (!((TntExcavationController)obj).enabled262) {
                    ((TntExcavationController)obj).enabled262 = true;
                    MillisTimer.resetImpl(((TntExcavationController)obj).millisTimer8);
                }

                if (MillisTimer.hasElapsedImpl(((TntExcavationController)obj).millisTimer8, 500L)) {
                    execStep325(obj, obj2, obj4, obj5);
                }

                Vec3 obj8 = MiningPathFollower.center(pos);
                return new MiningPathFollower.Step(obj8, 0.6, false, (Vec3)null, str);
            } else {
                if (!MiningPathFollower.activeImpl(obj4)) {
                    Object freshResult = ClientMiningGrid.freshImpl(obj3);
                    BlockPathfinder.Goal goal = BlockPathfinder.at(pos);
                    BlockPathfinder.Path path = BlockPathfinder.findPath((BlockPathfinder.Grid)freshResult, pos2, goal, 2500, 200);
                    if (path == null || ((List)BlockPathfinder.Path.cellsImpl(path)).isEmpty()) {
                        execStep325(obj, obj2, obj4, obj5);
                        return MiningPathFollower.Step.hold(player, str);
                    }

                    Object cellsResult = BlockPathfinder.Path.cellsImpl(path);
                    MiningPathFollower.followImpl(obj4, player, cellsResult);
                }

                Object tickResult = MiningPathFollower.tickImpl(obj4, obj2, obj3, obj5, d);
                Object stateResult = MiningPathFollower.stateImpl(obj4);
                MiningPathFollower.State failed = MiningPathFollower.State.failed;
                if (stateResult == failed || MillisTimer.hasElapsedImpl(((TntExcavationController)obj).millisTimer9, 15000L)) {
                    execStep325(obj, obj2, obj4, obj5);
                    return MiningPathFollower.Step.hold(player, str);
                } else if (tickResult == null) {
                    Vec3 obj9 = MiningPathFollower.center(pos);
                    return new MiningPathFollower.Step(obj9, 0.6, false, (Vec3)null, str);
                } else {
                    Object destinationResult = MiningPathFollower.Step.destinationImpl(tickResult);
                    double speedResult = MiningPathFollower.Step.speedImpl(tickResult);
                    boolean standingResult = MiningPathFollower.Step.standingImpl(tickResult);
                    Object lookResult = MiningPathFollower.Step.lookImpl(tickResult);
                    return new MiningPathFollower.Step((Vec3)destinationResult, speedResult, standingResult, (Vec3)lookResult, str);
                }
            }
        } else {
            MiningPathFollower.stopImpl(obj4, obj2, obj5);
            Object logger = LOGGER;
            int i3 = ((TntExcavationController)obj).count838;
            int i4 = ((TntExcavationController)obj).entries97.size();
            Integer i5 = Math.min(i3, i4);
            Integer i6 = ((TntExcavationController)obj).entries97.size();
            ((Logger)logger).info("Воронка облетена: {} из {} точек", i5, i6);
            ((TntExcavationController)obj).spot = null;
            ((TntExcavationController)obj).entries97.clear();
            TntExcavationController.Stage idle = TntExcavationController.Stage.idle;
            ((TntExcavationController)obj).stage = idle;
            ((TntExcavationController)obj).state337 = null;
            return null;
        }
    }

    public static Object resolveObject274(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6, double d) {
        Object obj7 = obj;
        Object obj8 = obj2;
        Object obj9 = obj3;
        Object obj10 = obj4;
        LocalPlayer player = ((Minecraft)obj2).player;
        BlockPos pos = MiningPathFollower.feet(player);
        if (((TntExcavationController)obj).state337 == null) {
            Object obj11 = resolveObject446(pos, obj3);
            ((TntExcavationController)obj).state337 = obj11;
            ((TntExcavationController)obj).count831 = 0;
        }

        boolean obj12 = false;

        for (int i = 0; i < 16; i++) {
            int obj13 = ((TntExcavationController)obj7).count831;
            int i2 = ((List)((TntExcavationController)obj7).state337).size();
            if (obj13 >= i2 || obj12) {
                break;
            }

            Object obj14 = ((TntExcavationController)obj7).state337;
            int i3 = ((TntExcavationController)obj7).count831;
            int i4 = i3 + 1;
            ((TntExcavationController)obj7).count831 = i4;
            Object obj15 = ((List)obj14).get(i3);
            BlockPos pos2 = (BlockPos)obj15;
            if (!((TntExcavationController)obj7).table80.containsKey(pos2)) {
                List obj16 = ((TntExcavationController)obj7).entries96;
                double effectiveSpacingResult = effectiveSpacingImpl(obj7, obj9);
                if (AncientMiningRules.isOutsideExclusionRadius(pos2, obj16, effectiveSpacingResult)
                    && ClientMiningGrid.kindAtImpl(obj10, pos2) == 1
                    && AncientMiningRules.isNetherMiningTerrain(((Minecraft)obj8).level.getBlockState(pos2))
                    && untouchedImpl(((Minecraft)obj8).level, pos2)) {
                    obj12 = true;
                    Object freshResult = ClientMiningGrid.freshImpl(obj10);
                    BlockPathfinder.Goal goal = BlockPathfinder.adjacentTo(pos2);
                    BlockPathfinder.Path path = BlockPathfinder.findPath((BlockPathfinder.Grid)freshResult, pos, goal, 6000, 700);
                    if (path != null) {
                        BlockPos spot = pos2.immutable();
                        ((TntExcavationController)obj7).spot = spot;
                        if (!((List)BlockPathfinder.Path.cellsImpl(path)).isEmpty()) {
                            Object last = ((List)BlockPathfinder.Path.cellsImpl(path)).getLast();
                            pos = (BlockPos)last;
                        }

                        ((TntExcavationController)obj7).state338 = pos;
                        ((TntExcavationController)obj7).count833 = 0;
                        Object logger = LOGGER;
                        Object[] args = new Object[4];
                        String str = ((BlockPos)((TntExcavationController)obj7).spot).toShortString();
                        args[0] = str;
                        String str2 = ((BlockPos)((TntExcavationController)obj7).state338).toShortString();
                        args[1] = str2;
                        Integer i5 = ((List)BlockPathfinder.Path.cellsImpl(path)).size();
                        args[2] = i5;
                        Integer dugResult = BlockPathfinder.Path.dugImpl(path);
                        args[3] = dugResult;
                        ((Logger)logger).info("Место для TNT {} (стою в {}), путь {} клеток, копать {}", args);
                        if (((List)BlockPathfinder.Path.cellsImpl(path)).isEmpty()) {
                            MiningPathFollower.stopImpl(obj5, obj8, obj6);
                        } else {
                            Object cellsResult = BlockPathfinder.Path.cellsImpl(path);
                            MiningPathFollower.followImpl(obj5, player, cellsResult);
                        }

                        TntExcavationController.Stage approach = TntExcavationController.Stage.approach;
                        enterStageImpl(obj7, approach);
                        ((TntExcavationController)obj7).status = "Копаю к нетронутому месту";
                        String status = ((TntExcavationController)obj7).status;
                        return MiningPathFollower.Step.hold(player, status);
                    }

                    Map obj17 = ((TntExcavationController)obj7).table80;
                    Long l = System.currentTimeMillis() + 600000L;
                    obj17.put(pos2, l);
                }
            }
        }

        int obj18 = ((TntExcavationController)obj7).count831;
        int i6 = ((List)((TntExcavationController)obj7).state337).size();
        if (obj18 < i6) {
            int obj19 = ((TntExcavationController)obj7).count831;
            int i7 = ((List)((TntExcavationController)obj7).state337).size();
            String status2 = ("Ищу нетронутое место (" + obj19 + " из " + i7 + ")");
            ((TntExcavationController)obj7).status = status2;
            String status3 = ((TntExcavationController)obj7).status;
            return MiningPathFollower.Step.hold(player, status3);
        } else {
            ((TntExcavationController)obj7).state337 = null;
            return runStep292(obj7, obj8, obj9, obj10, obj5, obj6, d);
        }
    }

    public static Object resolveObject293(Object obj, Object obj2, Object obj3) {
        LocalPlayer player = ((Minecraft)obj2).player;
        float f = ((TntExcavationController)obj).ratio1291;
        float health = player.getHealth();
        float f2 = Math.min(f, health);
        ((TntExcavationController)obj).ratio1291 = f2;
        if (!MillisTimer.hasElapsedImpl(((TntExcavationController)obj).millisTimer7, 700L)) {
            return MiningPathFollower.Step.hold(player, "Взрыв, жду обновление блоков");
        }

        int completedCount = ((TntExcavationController)obj).completedCount + 1;
        ((TntExcavationController)obj).completedCount = completedCount;
        List list = ((TntExcavationController)obj).entries96;
        Object spot = ((TntExcavationController)obj).spot;
        list.add(spot);
        if (((TntExcavationController)obj).entries96.size() > 512) {
            ((TntExcavationController)obj).entries96.removeFirst();
        }

        ClientLevel level = ((Minecraft)obj2).level;
        Object obj4 = resolveObject151(obj, level);
        double estimateCraterRadiusResult = estimateCraterRadiusImpl(((TntExcavationController)obj).spot, obj4);
        double craterRadius = Math.max(((TntExcavationController)obj).craterRadius, estimateCraterRadiusResult);
        ((TntExcavationController)obj).craterRadius = craterRadius;
        float f3 = ((TntExcavationController)obj).ratio1290;
        float f4 = ((TntExcavationController)obj).ratio1291;
        float f5 = f3 - f4;
        float f6 = Math.max(0.0F, f5);
        float explosionRadius = ((TntExcavationController)obj).explosionRadius;
        int i = explosionRadius != 0.0F ? (!Float.isNaN(explosionRadius) && !Float.isNaN(0.0F) ? Float.compare(explosionRadius, 0.0F) : -1) : 0;
        String str2;
        if (i >= 0) {
            Locale root = Locale.ROOT;
            Object[] args = new Object[1];
            Float explosionRadius2 = ((TntExcavationController)obj).explosionRadius;
            args[0] = explosionRadius2;
            String str = String.format(root, "%.1f", args);
            int explosionBlockCount = ((TntExcavationController)obj).explosionBlockCount;
            str2 = ("сила " + str + ", блоков " + explosionBlockCount);
        } else {
            str2 = "без пакета взрыва";
        }

        boolean empty = ((List)obj4).isEmpty();
        String str3;
        if (empty) {
            str3 = "?";
        } else {
            Locale root2 = Locale.ROOT;
            Object[] args2 = new Object[1];
            Double d = estimateCraterRadiusResult;
            args2[0] = d;
            String str4 = String.format(root2, "%.1f", args2);
            int i2 = estimateCraterRadiusResult != 19.0
                ? (!Double.isNaN(estimateCraterRadiusResult) && !Double.isNaN(19.0) ? Double.compare(estimateCraterRadiusResult, 19.0) : -1)
                : 0;
            String str5;
            if (i2 >= 0) {
                str5 = "+";
            } else {
                str5 = "";
            }

            str3 = ("" + str4 + str5);
        }

        int obj5 = ((TntExcavationController)obj).count837;
        String str6;
        if (obj5 >= 0) {
            str6 = ((((TntExcavationController)obj).count837) + " т");
        } else {
            str6 = "?";
        }

        Locale root3 = Locale.ROOT;
        Object[] args3 = new Object[1];
        Float f7 = f6;
        args3[0] = f7;
        String str7 = String.format(root3, "%.1f", args3);
        String lastResult = (str2 + ", воронка " + str3 + ", фитиль " + str6 + ", урон " + str7);
        ((TntExcavationController)obj).lastResult = lastResult;
        Object logger = LOGGER;
        Object[] args4 = new Object[6];
        Integer completedCount2 = ((TntExcavationController)obj).completedCount;
        args4[0] = completedCount2;
        String str8 = ((BlockPos)((TntExcavationController)obj).spot).toShortString();
        args4[1] = str8;
        String lastResult2 = ((TntExcavationController)obj).lastResult;
        args4[2] = lastResult2;
        Integer i3 = ((List)obj4).size();
        args4[3] = i3;
        Locale root4 = Locale.ROOT;
        Object[] args5 = new Object[1];
        double craterRadius2 = ((TntExcavationController)obj).craterRadius;
        Double d2 = Math.max(2.0 * craterRadius2, 0.0);
        args5[0] = d2;
        String str9 = String.format(root4, "%.1f", args5);
        args4[4] = str9;
        Locale root5 = Locale.ROOT;
        Object[] args6 = new Object[1];
        Double d3 = ((TntExcavationController)obj).craterRadius + 5.0;
        args6[0] = d3;
        String str10 = String.format(root5, "%.1f", args6);
        args4[5] = str10;
        ((Logger)logger).info("Взрыв №{} в {}: {}; разрушено {} блоков, теперь между TNT {} и отход {} блоков", args4);
        ((TntExcavationController)obj).enabledArray8 = (boolean[])null;
        ((TntExcavationController)obj).entries97.clear();
        List list2 = ((TntExcavationController)obj).entries97;
        Object spot2 = ((TntExcavationController)obj).spot;
        BlockPos pos = MiningPathFollower.feet(player);
        Object survey_pointsResult = survey_pointsImpl(obj3, spot2, obj4, estimateCraterRadiusResult, pos);
        list2.addAll((Collection)survey_pointsResult);
        ((TntExcavationController)obj).count838 = 0;
        ((TntExcavationController)obj).enabled262 = false;
        ((TntExcavationController)obj).state338 = null;
        ((TntExcavationController)obj).state339 = null;
        ((TntExcavationController)obj).state341 = null;
        ((TntExcavationController)obj).count835 = -1;
        ((TntExcavationController)obj).explosionPosition = null;
        TntExcavationController.Stage survey = TntExcavationController.Stage.survey;
        enterStageImpl(obj, survey);
        return MiningPathFollower.Step.hold(player, "Облетаю воронку");
    }

    public static Object resolveObject295(Object obj, Object obj2, Object obj3) {
        execStep706(obj, obj2);
        TntExcavationController.Stage stage = ((TntExcavationController)obj).stage;
        TntExcavationController.Stage wait = TntExcavationController.Stage.wait;
        if (stage != wait) {
            LocalPlayer player = ((Minecraft)obj2).player;
            String status = ((TntExcavationController)obj).status;
            return MiningPathFollower.Step.hold(player, status);
        } else if (MillisTimer.hasElapsedImpl(((TntExcavationController)obj).millisTimer7, 60000L)) {
            ((TntExcavationController)obj).failure = "TNT не взорвался за минуту";
            return null;
        } else {
            LocalPlayer player2 = ((Minecraft)obj2).player;
            return runStep184(obj, obj3, player2, null, "Жду взрыва");
        }
    }

    public static Object resolveObject329(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6, double d) {
        Object tickResult = MiningPathFollower.tickImpl(obj5, obj2, obj4, obj6, d);
        Object stateResult = MiningPathFollower.stateImpl(obj5);
        MiningPathFollower.State failed = MiningPathFollower.State.failed;
        if (stateResult == failed) {
            int obj7 = ((TntExcavationController)obj).count832 + 1;
            int length = Array.getLength(HORIZONTAL_DIRECTIONS);
            int i = obj7 % length;
            ((TntExcavationController)obj).count832 = i;
            TntExcavationController.Stage search = TntExcavationController.Stage.search;
            enterStageImpl(obj, search);
            Object failureResult = MiningPathFollower.failureImpl(obj5);
            String status = ("Разведка: " + failureResult + ", меняю направление");
            ((TntExcavationController)obj).status = status;
            LocalPlayer player = ((Minecraft)obj2).player;
            String status2 = ((TntExcavationController)obj).status;
            return MiningPathFollower.Step.hold(player, status2);
        } else if (tickResult == null) {
            TntExcavationController.Stage search2 = TntExcavationController.Stage.search;
            enterStageImpl(obj, search2);
            ((TntExcavationController)obj).state337 = null;
            return MiningPathFollower.Step.hold(((Minecraft)obj2).player, "Ищу нетронутое место");
        } else {
            Object destinationResult = MiningPathFollower.Step.destinationImpl(tickResult);
            double speedResult = MiningPathFollower.Step.speedImpl(tickResult);
            boolean standingResult = MiningPathFollower.Step.standingImpl(tickResult);
            Object lookResult = MiningPathFollower.Step.lookImpl(tickResult);
            String status3 = ((TntExcavationController)obj).status;
            return new MiningPathFollower.Step((Vec3)destinationResult, speedResult, standingResult, (Vec3)lookResult, status3);
        }

    }

    public static Object resolveObject363(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        LocalPlayer player = ((Minecraft)obj2).player;
        ClientLevel level = ((Minecraft)obj2).level;
        if (resolveObject308(obj, level) != null) {
            return runStep16(obj, obj2, obj4, "TNT горит");
        }

        if (((TntExcavationController)obj).placementAttempts > 0) {
            Object spot = ((TntExcavationController)obj).spot;
            BlockState blockState = level.getBlockState((BlockPos)spot);
            net.minecraft.world.level.block.Block tnt = Blocks.TNT;
            if (!blockState.is(tnt)) {
                return runStep16(obj, obj2, obj4, "TNT исчез после поджига");
            }
        }

        if (((TntExcavationController)obj).placementAttempts > 0 && !MillisTimer.hasElapsedImpl(((TntExcavationController)obj).millisTimer8, 1500L)) {
            Vec3 obj6 = Vec3.atCenterOf((Vec3i)((TntExcavationController)obj).spot);
            return runStep184(obj, obj3, player, obj6, "Жду, загорится ли TNT");
        }

        Object spot2 = ((TntExcavationController)obj).spot;
        BlockState blockState2 = level.getBlockState((BlockPos)spot2);
        net.minecraft.world.level.block.Block tnt2 = Blocks.TNT;
        if (blockState2.is(tnt2) && ((TntExcavationController)obj).placementAttempts < 3) {
            Predicate obj8 = resolvePredicate199();
            if (InventoryHoldController.find(player, obj8) < 0) {
                ((TntExcavationController)obj).failure = "Нечем поджечь TNT: нет огнива и огненных зарядов";
                return null;
            }

            InventoryHoldController inventorySelector = ((TntExcavationController)obj).inventorySelector;
            Predicate pred = resolvePredicate113();
            if (!InventoryHoldController.runStep91(inventorySelector, obj2, player, pred)) {
                return runStep184(obj, obj3, player, null, "Беру огниво в руку");
            }

            TntExcavationController.Pending pendingAction = ((TntExcavationController)obj).pendingAction;
            TntExcavationController.Pending none = TntExcavationController.Pending.none;
            if (pendingAction == none) {
                TntExcavationController.Pending ignite = TntExcavationController.Pending.ignite;
                ((TntExcavationController)obj).pendingAction = ignite;
                MillisTimer.resetImpl(((TntExcavationController)obj).millisTimer9);
            }

            if (MillisTimer.hasElapsedImpl(((TntExcavationController)obj).millisTimer9, 3000L)) {
                TntExcavationController.Pending none2 = TntExcavationController.Pending.none;
                ((TntExcavationController)obj).pendingAction = none2;
                int placementAttempts = ((TntExcavationController)obj).placementAttempts + 1;
                ((TntExcavationController)obj).placementAttempts = placementAttempts;
                MillisTimer.resetImpl(((TntExcavationController)obj).millisTimer8);
            }

            Object spot3 = ((TntExcavationController)obj).spot;
            Object obj9 = ((TntExcavationController)obj).state338;
            Object directionBetweenResult = directionBetweenImpl(spot3, obj9);
            Object facePointResult = facePointImpl(((TntExcavationController)obj).spot, directionBetweenResult);
            return runStep184(obj, obj3, player, facePointResult, "Поджигаю TNT");
        } else {
            TntExcavationController.Pending none3 = TntExcavationController.Pending.none;
            ((TntExcavationController)obj).pendingAction = none3;
            int i = ((TntExcavationController)obj).count834 + 1;
            ((TntExcavationController)obj).count834 = i;
            if (i >= 2) {
                int obj7 = ((TntExcavationController)obj).count834;
                String failure = ("Сервер не поджигает TNT (" + obj7 + " места подряд)");
                ((TntExcavationController)obj).failure = failure;
                return null;
            }

            Object spot4 = ((TntExcavationController)obj).spot;
            BlockState blockState3 = level.getBlockState((BlockPos)spot4);
            net.minecraft.world.level.block.Block tnt3 = Blocks.TNT;
            boolean flag = blockState3.is(tnt3);
            String str;
            if (flag) {
                str = "TNT не поджигается";
            } else {
                str = "TNT пропал";
            }

            return runStep272(obj, obj2, obj4, obj5, str);
        }
    }

    public static Object resolveObject379(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, double d) {
        Object tickResult = MiningPathFollower.tickImpl(obj4, obj2, obj3, obj5, d);
        Object stateResult = MiningPathFollower.stateImpl(obj4);
        MiningPathFollower.State failed = MiningPathFollower.State.failed;
        if (stateResult == failed) {
            Object failureResult = MiningPathFollower.failureImpl(obj4);
            String str = ("Отход не докопать: " + failureResult);
            return runStep272(obj, obj2, obj4, obj5, str);
        }

        if (tickResult != null) {
            Object destinationResult = MiningPathFollower.Step.destinationImpl(tickResult);
            double speedResult = MiningPathFollower.Step.speedImpl(tickResult);
            boolean standingResult = MiningPathFollower.Step.standingImpl(tickResult);
            Object lookResult = MiningPathFollower.Step.lookImpl(tickResult);
            TntExcavationController.Stage stage = ((TntExcavationController)obj).stage;
            TntExcavationController.Stage shelter_dig = TntExcavationController.Stage.shelter_dig;
            String str2;
            if (stage == shelter_dig) {
                str2 = "Докапываю отход";
            } else {
                str2 = "Возвращаюсь к месту для TNT";
            }

            return new MiningPathFollower.Step((Vec3)destinationResult, speedResult, standingResult, (Vec3)lookResult, str2);
        } else {
            TntExcavationController.Stage stage2 = ((TntExcavationController)obj).stage;
            TntExcavationController.Stage shelter_dig2 = TntExcavationController.Stage.shelter_dig;
            if (stage2 == shelter_dig2) {
                Object obj6 = ((TntExcavationController)obj).state341;
                int i = ((List)((TntExcavationController)obj).state341).size() - 1;
                List list = ((List)obj6).subList(0, i);
                ArrayList list2 = new ArrayList(list);
                Collections.reverse(list2);
                Object obj7 = ((TntExcavationController)obj).state338;
                list2.add(obj7);
                LocalPlayer player = ((Minecraft)obj2).player;
                MiningPathFollower.followImpl(obj4, player, list2);
                TntExcavationController.Stage shelter_return = TntExcavationController.Stage.shelter_return;
                enterStageImpl(obj, shelter_return);
                return MiningPathFollower.Step.hold(((Minecraft)obj2).player, "Возвращаюсь к месту для TNT");
            } else {
                TntExcavationController.Stage place = TntExcavationController.Stage.place;
                enterStageImpl(obj, place);
                ((TntExcavationController)obj).placementAttempts = 0;
                return MiningPathFollower.Step.hold(((Minecraft)obj2).player, "Ставлю TNT");
            }
        }
    }

    public static Object resolveObject496(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6) {
        LocalPlayer player = ((Minecraft)obj2).player;
        double effectiveRetreatResult = effectiveRetreatImpl(obj, obj3);
        ((TntExcavationController)obj).coord199 = effectiveRetreatResult;
        Object freshResult = ClientMiningGrid.freshImpl(obj4);
        Object backResult = BlockPositionHistory.backImpl(((TntExcavationController)obj).positionHistory);
        Object obj7 = ((TntExcavationController)obj).state338;
        Object spot = ((TntExcavationController)obj).spot;
        double d = ((TntExcavationController)obj).coord199;
        RetreatRoutePlanner.Route route = RetreatRoutePlanner.plan(
            (BlockPathfinder.Grid)freshResult, (List)backResult, (BlockPos)obj7, (BlockPos)spot, d, 4000
        );
        if (route != null && !((List)RetreatRoutePlanner.Route.cellsImpl(route)).isEmpty()) {
            if (!AncientMiningRules.fitsTravelBudget((int)Math.ceil(RetreatRoutePlanner.Route.lengthImpl(route)), 0.6, 80)) {
                return runStep272(obj, obj2, obj5, obj6, "Отход слишком длинный, не успею до взрыва");
            } else {
                Object cellsResult = RetreatRoutePlanner.Route.cellsImpl(route);
                ((TntExcavationController)obj).state341 = cellsResult;
                Object logger = LOGGER;
                Object[] args = new Object[5];
                Object last = ((List)((TntExcavationController)obj).state341).getLast();
                String str = ((BlockPos)last).toShortString();
                args[0] = str;
                Integer i = ((List)((TntExcavationController)obj).state341).size();
                args[1] = i;
                Locale root = Locale.ROOT;
                Object[] args2 = new Object[1];
                Double lengthResult = RetreatRoutePlanner.Route.lengthImpl(route);
                args2[0] = lengthResult;
                String str2 = String.format(root, "%.1f", args2);
                args[2] = str2;
                Locale root2 = Locale.ROOT;
                Object[] args3 = new Object[1];
                Object last2 = ((List)((TntExcavationController)obj).state341).getLast();
                BlockPos pos = (BlockPos)last2;
                Object spot2 = ((TntExcavationController)obj).spot;
                Double d2 = RetreatRoutePlanner.range(pos, (BlockPos)spot2);
                args3[0] = d2;
                String str3 = String.format(root2, "%.1f", args3);
                args[3] = str3;
                Integer dugResult = RetreatRoutePlanner.Route.dugImpl(route);
                args[4] = dugResult;
                ((Logger)logger).info("Отход до {}: {} клеток ({} блоков пути, {} от TNT по прямой), докопать {}", args);
                if (RetreatRoutePlanner.Route.dugImpl(route) == 0) {
                    TntExcavationController.Stage place = TntExcavationController.Stage.place;
                    enterStageImpl(obj, place);
                    ((TntExcavationController)obj).placementAttempts = 0;
                    return MiningPathFollower.Step.hold(player, "Отход есть, ставлю TNT");
                } else {
                    Object obj8 = ((TntExcavationController)obj).state341;
                    MiningPathFollower.followImpl(obj5, player, obj8);
                    TntExcavationController.Stage shelter_dig = TntExcavationController.Stage.shelter_dig;
                    enterStageImpl(obj, shelter_dig);
                    return MiningPathFollower.Step.hold(player, "Докапываю отход");
                }
            }
        } else {
            return runStep272(obj, obj2, obj5, obj6, "Отойти от TNT некуда");
        }
    }

    public static Object resolveObject522(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, double d) {
        boolean activeResult = MiningPathFollower.activeImpl(obj4);
        Object obj6;
        if (activeResult) {
            obj6 = MiningPathFollower.tickImpl(obj4, obj2, obj3, obj5, d);
        } else {
            obj6 = null;
        }

        Object stateResult = MiningPathFollower.stateImpl(obj4);
        MiningPathFollower.State failed = MiningPathFollower.State.failed;
        if (stateResult == failed) {
            Object failureResult = MiningPathFollower.failureImpl(obj4);
            String str = ("Не докопался до места: " + failureResult);
            return runStep272(obj, obj2, obj4, obj5, str);
        }

        if (obj6 != null) {
            Object destinationResult = MiningPathFollower.Step.destinationImpl(obj6);
            double speedResult = MiningPathFollower.Step.speedImpl(obj6);
            boolean standingResult = MiningPathFollower.Step.standingImpl(obj6);
            Object lookResult = MiningPathFollower.Step.lookImpl(obj6);
            return new MiningPathFollower.Step((Vec3)destinationResult, speedResult, standingResult, (Vec3)lookResult, "Копаю к месту для TNT");
        }

        BlockPos obj7 = MiningPathFollower.feet(((Minecraft)obj2).player);
        Object obj8 = ((TntExcavationController)obj).state338;
        if (!obj7.equals(obj8)) {
            return runStep272(obj, obj2, obj4, obj5, "Встал не там, где планировал");
        }

        TntExcavationController.Stage open_spot = TntExcavationController.Stage.open_spot;
        enterStageImpl(obj, open_spot);
        return MiningPathFollower.Step.hold(((Minecraft)obj2).player, "Готовлю место для TNT");
    }

    public static Object resolveObject558(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6) {
        LocalPlayer player = ((Minecraft)obj2).player;
        ClientLevel level = ((Minecraft)obj2).level;
        if (resolveObject308(obj, level) != null) {
            return runStep16(obj, obj2, obj5, "TNT подожжён сразу при установке");
        }

        Object spot = ((TntExcavationController)obj).spot;
        BlockState blockState = level.getBlockState((BlockPos)spot);
        net.minecraft.world.level.block.Block tnt = Blocks.TNT;
        if (blockState.is(tnt)) {
            if (MillisTimer.hasElapsedImpl(((TntExcavationController)obj).millisTimer8, 400L)) {
                execStep91(obj, level);
                TntExcavationController.Stage junk = TntExcavationController.Stage.junk;
                enterStageImpl(obj, junk);
                return MiningPathFollower.Step.hold(player, "TNT стоит");
            } else {
                Vec3 obj7 = Vec3.atCenterOf((Vec3i)((TntExcavationController)obj).spot);
                return runStep184(obj, obj4, player, obj7, "Жду подтверждения TNT");
            }
        } else {
            if (((TntExcavationController)obj).placementAttempts > 0 && !MillisTimer.hasElapsedImpl(((TntExcavationController)obj).millisTimer8, 1200L)) {
                Vec3 obj8 = Vec3.atCenterOf((Vec3i)((TntExcavationController)obj).spot);
                return runStep184(obj, obj4, player, obj8, "Жду подтверждения TNT");
            }

            if (((TntExcavationController)obj).placementAttempts >= 3) {
                return runStep272(obj, obj2, obj5, obj6, "Сервер не даёт поставить TNT");
            }

            Vec3 obj9 = player.position();
            Object obj10 = ((TntExcavationController)obj).state338;
            if (!MiningPathFollower.at(obj9, (BlockPos)obj10)) {
                Vec3 obj11 = MiningPathFollower.center((BlockPos)((TntExcavationController)obj).state338);
                return new MiningPathFollower.Step(obj11, 0.6, false, (Vec3)null, "Встаю у места для TNT");
            }

            Predicate obj12 = resolvePredicate150((TntExcavationController.Settings)obj3);
            if (InventoryHoldController.find(player, obj12) < 0) {
                Object tnt_nameResult = TntExcavationController.Settings.tnt_nameImpl(obj3);
                String failure = ("Кончился TNT «" + tnt_nameResult + "»");
                ((TntExcavationController)obj).failure = failure;
                return null;
            }

            InventoryHoldController inventorySelector = ((TntExcavationController)obj).inventorySelector;
            Predicate pred = resolvePredicate225((TntExcavationController.Settings)obj3);
            if (!InventoryHoldController.runStep91(inventorySelector, obj2, player, pred)) {
                return runStep184(obj, obj4, player, null, "Беру TNT в руку");
            }

            if (((TntExcavationController)obj).state339 == null && !evalCheck368(obj, level, player)) {
                return runStep272(obj, obj2, obj5, obj6, "TNT не на что поставить");
            }

            Object obj13 = ((TntExcavationController)obj).state339;
            Object obj14 = ((TntExcavationController)obj).state340;
            Object facePointResult = facePointImpl(obj13, obj14);
            TntExcavationController.Pending pendingAction = ((TntExcavationController)obj).pendingAction;
            TntExcavationController.Pending none = TntExcavationController.Pending.none;
            if (pendingAction == none) {
                TntExcavationController.Pending place = TntExcavationController.Pending.place;
                ((TntExcavationController)obj).pendingAction = place;
                MillisTimer.resetImpl(((TntExcavationController)obj).millisTimer9);
            }

            if (MillisTimer.hasElapsedImpl(((TntExcavationController)obj).millisTimer9, 3000L)) {
                TntExcavationController.Pending none2 = TntExcavationController.Pending.none;
                ((TntExcavationController)obj).pendingAction = none2;
                ((TntExcavationController)obj).state339 = null;
                int placementAttempts = ((TntExcavationController)obj).placementAttempts + 1;
                ((TntExcavationController)obj).placementAttempts = placementAttempts;
                MillisTimer.resetImpl(((TntExcavationController)obj).millisTimer8);
            }

            return runStep184(obj, obj4, player, facePointResult, "Ставлю TNT");
        }
    }

    public static Object resolveObject697(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, double d) {
        LocalPlayer player = ((Minecraft)obj2).player;
        execStep706(obj, obj2);
        TntExcavationController.Stage stage = ((TntExcavationController)obj).stage;
        TntExcavationController.Stage flee = TntExcavationController.Stage.flee;
        if (stage != flee) {
            String status = ((TntExcavationController)obj).status;
            return MiningPathFollower.Step.hold(player, status);
        }

        Object tickResult = MiningPathFollower.tickImpl(obj4, obj2, obj3, obj5, d);
        if (tickResult != null) {
            Object destinationResult = MiningPathFollower.Step.destinationImpl(tickResult);
            double d2 = Math.max(MiningPathFollower.Step.speedImpl(tickResult), 0.6);
            return new MiningPathFollower.Step((Vec3)destinationResult, d2, false, (Vec3)null, "Отхожу от TNT");
        }

        double obj7;
        label46: {
            BlockPos obj6 = MiningPathFollower.feet(player);
            Object spot = ((TntExcavationController)obj).spot;
            obj7 = RetreatRoutePlanner.range(obj6, (BlockPos)spot);
            Object stateResult = MiningPathFollower.stateImpl(obj4);
            MiningPathFollower.State failed = MiningPathFollower.State.failed;
            if (stateResult != failed) {
                double obj8 = ((TntExcavationController)obj).coord199;
                int i = obj7 != obj8 ? (!Double.isNaN(obj7) && !Double.isNaN(obj8) ? Double.compare(obj7, obj8) : 1) : 0;
                if (i >= 0) {
                    break label46;
                }
            }

            if (((TntExcavationController)obj).count839 < 2) {
                int obj9 = ((TntExcavationController)obj).count839 + 1;
                ((TntExcavationController)obj).count839 = obj9;
                Object freshResult = ClientMiningGrid.freshImpl(obj3);
                Object spot2 = ((TntExcavationController)obj).spot;
                BlockPathfinder.Grid grid = RetreatRoutePlanner.guard((BlockPathfinder.Grid)freshResult, (BlockPos)spot2);
                BlockPos pos = MiningPathFollower.feet(player);
                Object spot3 = ((TntExcavationController)obj).spot;
                double d3 = ((TntExcavationController)obj).coord199;
                BlockPathfinder.Goal goal = BlockPathfinder.awayFrom((BlockPos)spot3, d3);
                BlockPathfinder.Path path = BlockPathfinder.findPath(grid, pos, goal, 4000, 400);
                Object logger = LOGGER;
                Object[] args = new Object[3];
                Object stateResult2 = MiningPathFollower.stateImpl(obj4);
                MiningPathFollower.State failed2 = MiningPathFollower.State.failed;
                Object obj10;
                if (stateResult2 == failed2) {
                    obj10 = MiningPathFollower.failureImpl(obj4);
                } else {
                    obj10 = "кончился";
                }

                args[0] = obj10;
                Locale root = Locale.ROOT;
                Object[] args2 = new Object[1];
                Double d4 = obj7;
                args2[0] = d4;
                String str = String.format(root, "%.1f", args2);
                args[1] = str;
                String str2;
                if (path == null) {
                    str2 = "не найден";
                } else {
                    str2 = ((((List)BlockPathfinder.Path.cellsImpl(path)).size()) + " клеток");
                }

                args[2] = str2;
                ((Logger)logger).info("Отход: {} в {} блоках от TNT, новый путь {}", args);
                if (path != null && !((List)BlockPathfinder.Path.cellsImpl(path)).isEmpty()) {
                    Object cellsResult = BlockPathfinder.Path.cellsImpl(path);
                    MiningPathFollower.followImpl(obj4, player, cellsResult);
                    return MiningPathFollower.Step.hold(player, "Отхожу от TNT");
                }
            }
        }

        Object logger2 = LOGGER;
        Locale root2 = Locale.ROOT;
        Object[] args3 = new Object[1];
        Double d5 = obj7;
        args3[0] = d5;
        String str3 = String.format(root2, "%.1f", args3);
        ((Logger)logger2).info("Жду взрыва в {} блоках от TNT", str3);
        TntExcavationController.Stage wait = TntExcavationController.Stage.wait;
        enterStageImpl(obj, wait);
        return runStep184(obj, obj3, player, null, "Жду взрыва");
    }

    public static Object runStep16(Object obj, Object obj2, Object obj3, Object obj4) {
        LocalPlayer player = ((Minecraft)obj2).player;
        ClientLevel level = ((Minecraft)obj2).level;
        Object obj5 = resolveObject308(obj, level);
        TntExcavationController.Pending none = TntExcavationController.Pending.none;
        ((TntExcavationController)obj).pendingAction = none;
        int i;
        if (obj5 == null) {
            i = -1;
        } else {
            i = ((PrimedTnt)obj5).getId();
        }

        ((TntExcavationController)obj).count835 = i;
        int i2;
        if (obj5 == null) {
            i2 = -1;
        } else {
            i2 = ((PrimedTnt)obj5).getFuse();
        }

        ((TntExcavationController)obj).count837 = i2;
        ((TntExcavationController)obj).count836 = 0;
        ((TntExcavationController)obj).explosionPosition = null;
        float explosionRadius = -1.0F;
        ((TntExcavationController)obj).explosionRadius = explosionRadius;
        ((TntExcavationController)obj).explosionBlockCount = -1;
        float health = player.getHealth();
        ((TntExcavationController)obj).ratio1290 = health;
        float f = ((TntExcavationController)obj).ratio1290;
        ((TntExcavationController)obj).ratio1291 = f;
        ((TntExcavationController)obj).count834 = 0;
        ((TntExcavationController)obj).count839 = 0;
        if (((TntExcavationController)obj).enabledArray8 == null) {
            ClientLevel level2 = ((Minecraft)obj2).level;
            execStep91(obj, level2);
        }

        Object logger = LOGGER;
        Object[] args = new Object[]{obj4, null, null};
        Integer i3 = ((TntExcavationController)obj).count837;
        args[1] = i3;
        Object obj6 = ((TntExcavationController)obj).state341;
        int i4;
        if (obj6 == null) {
            i4 = 0;
        } else {
            i4 = ((List)((TntExcavationController)obj).state341).size();
        }

        Integer obj7 = i4;
        args[2] = obj7;
        ((Logger)logger).info("{}: фитиль {} тиков, отхожу назад по маршруту ({} клеток)", args);
        if (((TntExcavationController)obj).state341 != null && !((List)((TntExcavationController)obj).state341).isEmpty()) {
            Object obj8 = ((TntExcavationController)obj).state341;
            MiningPathFollower.followImpl(obj3, player, obj8);
        }

        TntExcavationController.Stage flee = TntExcavationController.Stage.flee;
        enterStageImpl(obj, flee);
        return MiningPathFollower.Step.hold(player, "Отхожу от TNT");
    }

    public static void execStep91(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        MutableBlockPos mutableBlockPos = new MutableBlockPos();
        int length = Array.getLength(SEARCH_OFFSETS);
        boolean[] flags = new boolean[length];
        ((TntExcavationController)obj).enabledArray8 = flags;
        int i = 0;

        while (true) {
            int length2 = Array.getLength(SEARCH_OFFSETS);
            if (i >= length2) {
                return;
            }

            Object obj5 = ((Object[])SEARCH_OFFSETS)[i];
            int x = ((BlockPos)((TntExcavationController)obj3).spot).getX();
            int i2 = ((int[])obj5)[0];
            int i3 = x + i2;
            int y = ((BlockPos)((TntExcavationController)obj3).spot).getY();
            int i4 = ((int[])obj5)[1];
            int i5 = y + i4;
            int z = ((BlockPos)((TntExcavationController)obj3).spot).getZ();
            int i6 = ((int[])obj5)[2];
            int i7 = z + i6;
            mutableBlockPos.set(i3, i5, i7);
            boolean[] flags2 = ((TntExcavationController)obj3).enabledArray8;
            boolean drySolid = isDrySolidImpl(((ClientLevel)obj4).getBlockState(mutableBlockPos));
            flags2[i] = drySolid;
            i++;
        }

    }

    public static Object resolveObject151(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        ArrayList list = new ArrayList();
        if (((TntExcavationController)obj).enabledArray8 != null && ((TntExcavationController)obj).spot != null) {
            MutableBlockPos mutableBlockPos = new MutableBlockPos();
            int i = 0;

            while (true) {
                int length = Array.getLength(SEARCH_OFFSETS);
                if (i >= length) {
                    return list;
                }

                if (((TntExcavationController)obj3).enabledArray8[i]) {
                    Object obj5 = ((Object[])SEARCH_OFFSETS)[i];
                    int x = ((BlockPos)((TntExcavationController)obj3).spot).getX();
                    int i2 = ((int[])obj5)[0];
                    int i3 = x + i2;
                    int y = ((BlockPos)((TntExcavationController)obj3).spot).getY();
                    int i4 = ((int[])obj5)[1];
                    int i5 = y + i4;
                    int z = ((BlockPos)((TntExcavationController)obj3).spot).getZ();
                    int i6 = ((int[])obj5)[2];
                    int i7 = z + i6;
                    mutableBlockPos.set(i3, i5, i7);
                    if (((ClientLevel)obj4).getBlockState(mutableBlockPos).isAir()) {
                        BlockPos obj6 = mutableBlockPos.immutable();
                        list.add(obj6);
                    }
                }

                i++;
            }
        } else {
            return list;
        }

    }

    public static void execStep325(Object obj, Object obj2, Object obj3, Object obj4) {
        MiningPathFollower.stopImpl(obj3, obj2, obj4);
        int i = ((TntExcavationController)obj).count838 + 1;
        ((TntExcavationController)obj).count838 = i;
        ((TntExcavationController)obj).enabled262 = false;
        MillisTimer.resetImpl(((TntExcavationController)obj).millisTimer9);
    }

    public static double effectiveSpacingImpl(Object instance, Object settings) {
        double spacingResult = TntExcavationController.Settings.spacingImpl(settings);
        double craterRadius = ((TntExcavationController)instance).craterRadius;
        double d = 2.0 * craterRadius;
        return Math.max(spacingResult, d);
    }

    public static Object resolveObject308(Object obj, Object obj2) {
        if (((TntExcavationController)obj).spot == null) {
            return null;
        }

        Class<PrimedTnt> obj3 = PrimedTnt.class;
        Object spot = ((TntExcavationController)obj).spot;
        AABB box = new AABB((BlockPos)spot).inflate(1.5);
        Predicate pred = resolvePredicate67();
        List entitiesOfClass = ((ClientLevel)obj2).getEntitiesOfClass(obj3, box, pred);
        boolean empty = entitiesOfClass.isEmpty();
        PrimedTnt primedTnt;
        if (empty) {
            primedTnt = null;
        } else {
            Object first = entitiesOfClass.getFirst();
            primedTnt = (PrimedTnt)first;
        }

        return primedTnt;
    }

    public static Object runStep184(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        BlockPos obj6 = MiningPathFollower.feet((LocalPlayer)obj3);
        boolean flag = MiningPathFollower.at(((LocalPlayer)obj3).position(), obj6);
        ((TntExcavationController)obj).status = (String)obj5;
        Vec3 vec = MiningPathFollower.center(obj6);
        return flag && evalCheck287(obj2, obj6)
            ? new MiningPathFollower.Step(vec, 0.6, true, (Vec3)obj4, (String)obj5)
            : new MiningPathFollower.Step(vec, 0.6, false, (Vec3)obj4, (String)obj5);
    }

    public static Object directionBetweenImpl(Object from, Object to) {
        int x = ((BlockPos)to).getX();
        int x2 = ((BlockPos)from).getX();
        float f = x - x2;
        int y = ((BlockPos)to).getY();
        int y2 = ((BlockPos)from).getY();
        float f2 = y - y2;
        int z = ((BlockPos)to).getZ();
        int z2 = ((BlockPos)from).getZ();
        float f3 = z - z2;
        return Direction.getApproximateNearest(f, f2, f3);
    }

    public static Object facePointImpl(Object position, Object face) {
        Vec3 obj = Vec3.atCenterOf((Vec3i)position);
        Vec3 vec = Vec3.atLowerCornerOf(((Direction)face).getUnitVec3i()).scale(0.49);
        return obj.add(vec);
    }

    public static Object resolveObject446(Object obj, Object obj2) {
        Object obj3 = obj;
        ArrayList list = new ArrayList();
        int search_radiusResult = TntExcavationController.Settings.search_radiusImpl(obj2);

        for (int i = -search_radiusResult; i <= search_radiusResult; i += 2) {
            for (int i2 = -search_radiusResult; i2 <= search_radiusResult; i2 += 2) {
                for (int i3 = -search_radiusResult; i3 <= search_radiusResult; i3 += 2) {
                    int obj4 = ((BlockPos)obj3).getY() + i3;
                    int i4 = i * i;
                    int i5 = i3 * i3;
                    int i6 = i4 + i5;
                    int i7 = i2 * i2;
                    int i8 = i6 + i7;
                    int i9 = search_radiusResult * search_radiusResult;
                    if (i8 <= i9 && obj4 >= 6 && obj4 <= 118) {
                        int obj5 = ((BlockPos)obj3).getX() + i;
                        int i10 = ((BlockPos)obj3).getZ() + i2;
                        BlockPos blockPos = new BlockPos(obj5, obj4, i10);
                        list.add(blockPos);
                    }
                }
            }
        }

        Comparator obj6 = Comparator.comparingDouble(resolveToDoubleFunction16((BlockPos)obj3));
        list.sort(obj6);
        return list;
    }

    public static void enterStageImpl(Object instance, Object stage) {
        ((TntExcavationController)instance).stage = (TntExcavationController.Stage)stage;
        MillisTimer.resetImpl(((TntExcavationController)instance).millisTimer7);
        MillisTimer.resetImpl(((TntExcavationController)instance).millisTimer8);
        MillisTimer.resetImpl(((TntExcavationController)instance).millisTimer9);
    }

    public static boolean evalCheck287(Object obj, Object obj2) {
        BlockPos obj3 = ((BlockPos)obj2).below();
        int kindAtResult = ClientMiningGrid.kindAtImpl(obj, obj3);
        return kindAtResult != 0 && kindAtResult != 2;
    }

    public static Object runStep272(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        Object logger = LOGGER;
        Object spot = ((TntExcavationController)obj).spot;
        String str;
        if (spot == null) {
            str = "-";
        } else {
            str = ((BlockPos)((TntExcavationController)obj).spot).toShortString();
        }

        ((Logger)logger).info("Место {} отброшено: {}", str, obj5);
        if (((TntExcavationController)obj).spot != null) {
            Map obj6 = ((TntExcavationController)obj).table80;
            Object spot2 = ((TntExcavationController)obj).spot;
            Long l = System.currentTimeMillis() + 600000L;
            obj6.put(spot2, l);
        }

        MiningPathFollower.stopImpl(obj3, obj2, obj4);
        BlockMiningController.abortImpl(obj4, obj2);
        ((TntExcavationController)obj).spot = null;
        ((TntExcavationController)obj).state338 = null;
        ((TntExcavationController)obj).state339 = null;
        ((TntExcavationController)obj).state341 = null;
        TntExcavationController.Pending none = TntExcavationController.Pending.none;
        ((TntExcavationController)obj).pendingAction = none;
        TntExcavationController.Stage search = TntExcavationController.Stage.search;
        enterStageImpl(obj, search);
        ((TntExcavationController)obj).status = (String)obj5;
        return MiningPathFollower.Step.hold(((Minecraft)obj2).player, (String)obj5);
    }

    public static void execStep706(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        float f = ((TntExcavationController)obj).ratio1291;
        float health = player.getHealth();
        float f2 = Math.min(f, health);
        ((TntExcavationController)obj).ratio1291 = f2;
        int i = ((TntExcavationController)obj).count835;
        Entity entity;
        if (i >= 0) {
            ClientLevel level = ((Minecraft)obj2).level;
            int i2 = ((TntExcavationController)obj).count835;
            entity = level.getEntity(i2);
        } else {
            entity = null;
        }

        boolean obj3;
        if (((TntExcavationController)obj).count835 >= 0 && (entity == null || !entity.isAlive())) {
            obj3 = true;
        } else {
            obj3 = false;
        }

        int obj4;
        if (obj3) {
            obj4 = ((TntExcavationController)obj).count836 + 1;
        } else {
            obj4 = 0;
        }

        ((TntExcavationController)obj).count836 = obj4;
        if (((TntExcavationController)obj).count835 < 0) {
            ClientLevel level2 = ((Minecraft)obj2).level;
            Object obj5 = resolveObject308(obj, level2);
            if (obj5 != null) {
                int id = ((PrimedTnt)obj5).getId();
                ((TntExcavationController)obj).count835 = id;
                int fuse = ((PrimedTnt)obj5).getFuse();
                ((TntExcavationController)obj).count837 = fuse;
            }
        }

        if (((TntExcavationController)obj).explosionPosition == null && ((TntExcavationController)obj).count836 < 3) {
            ClientLevel level3 = ((Minecraft)obj2).level;
            if (!evalCheck80(obj, level3)) {
                return;
            }
        }

        TntExcavationController.Stage settle = TntExcavationController.Stage.settle;
        enterStageImpl(obj, settle);
        ((TntExcavationController)obj).status = "Взрыв, жду обновление блоков";
    }

    public static Object runStep292(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6, double d) {
        Object obj7 = obj;
        Object obj8 = obj4;
        LocalPlayer player = ((Minecraft)obj2).player;
        if (((TntExcavationController)obj).count832 < 0) {
            int obj9 = Math.floorMod(Math.round(player.getYRot() / 90.0F) + 2, 4);
            ((TntExcavationController)obj).count832 = obj9;
        }

        BlockPos obj10 = MiningPathFollower.feet(player);
        int i = 0;

        while (true) {
            int length = Array.getLength(HORIZONTAL_DIRECTIONS);
            if (i >= length) {
                int obj15 = ((TntExcavationController)obj7).count833 + 1;
                ((TntExcavationController)obj7).count833 = obj15;
                if (obj15 >= 3) {
                    ((TntExcavationController)obj7).failure = "Вокруг нет нетронутого камня, и прокопать дальше не получается";
                    return null;
                }

                TntExcavationController.Stage search = TntExcavationController.Stage.search;
                enterStageImpl(obj7, search);
                ((TntExcavationController)obj7).status = "Некуда копать, ищу снова";
                String status = ((TntExcavationController)obj7).status;
                return MiningPathFollower.Step.hold(player, status);
            }

            Direction[] horizontalDirections = HORIZONTAL_DIRECTIONS;
            int i2 = ((TntExcavationController)obj7).count832;
            Object obj11 = horizontalDirections[i2];
            int x = obj10.getX();
            int i3 = ((Direction)obj11).getStepX() * 20;
            int i4 = x + i3;
            int z = obj10.getZ();
            int i5 = ((Direction)obj11).getStepZ() * 20;
            int i6 = z + i5;
            int i7 = Math.clamp(obj10.getY(), 10, 114);
            Object freshResult = ClientMiningGrid.freshImpl(obj8);
            BlockPathfinder.Goal goal = BlockPathfinder.layer(i4, i6, i7, 3);
            BlockPathfinder.Path path = BlockPathfinder.findPath((BlockPathfinder.Grid)freshResult, obj10, goal, 8000, 900);
            if (path != null && !((List)BlockPathfinder.Path.cellsImpl(path)).isEmpty()) {
                Object cellsResult = BlockPathfinder.Path.cellsImpl(path);
                MiningPathFollower.followImpl(obj5, player, cellsResult);
                TntExcavationController.Stage explore = TntExcavationController.Stage.explore;
                enterStageImpl(obj7, explore);
                String[] directionLabels = DIRECTION_LABELS;
                int i8 = ((TntExcavationController)obj7).count832;
                Object obj12 = directionLabels[i8];
                String status2 = ("Рядом всё взорвано, копаю на " + obj12);
                ((TntExcavationController)obj7).status = status2;
                Object logger = LOGGER;
                Object[] args = new Object[3];
                String[] directionLabels2 = DIRECTION_LABELS;
                int i9 = ((TntExcavationController)obj7).count832;
                Object obj13 = directionLabels2[i9];
                args[0] = obj13;
                Integer i10 = ((List)BlockPathfinder.Path.cellsImpl(path)).size();
                args[1] = i10;
                Integer dugResult = BlockPathfinder.Path.dugImpl(path);
                args[2] = dugResult;
                ((Logger)logger).info("Разведка на {}: путь {} клеток, копать {}", args);
                String status3 = ((TntExcavationController)obj7).status;
                return MiningPathFollower.Step.hold(player, status3);
            }

            int obj14 = ((TntExcavationController)obj7).count832 + 1;
            int length2 = Array.getLength(HORIZONTAL_DIRECTIONS);
            int i11 = obj14 % length2;
            ((TntExcavationController)obj7).count832 = i11;
            i++;
        }

    }

    public static double effectiveRetreatImpl(Object instance, Object settings) {
        double retreatResult = TntExcavationController.Settings.retreatImpl(settings);
        double d = ((TntExcavationController)instance).craterRadius + 5.0;
        return Math.max(retreatResult, d);
    }

    public static boolean evalCheck368(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        Object obj7 = ((TntExcavationController)obj).state338;
        Object spot = ((TntExcavationController)obj).spot;
        Object directionBetweenResult = directionBetweenImpl(obj7, spot);
        Direction down = Direction.DOWN;
        Direction clockWise = ((Direction)directionBetweenResult).getClockWise();
        Direction counterClockWise = ((Direction)directionBetweenResult).getCounterClockWise();
        Direction up = Direction.UP;
        List list = List.of(down, (Direction)directionBetweenResult, clockWise, counterClockWise, up);
        ArrayList list2 = new ArrayList(list);
        Object obj8 = ((TntExcavationController)obj).state338;
        BlockPos pos = ((BlockPos)((TntExcavationController)obj).state338).above();
        List list3 = List.of(obj8, pos);
        HashSet set = new HashSet(list3);

        for (Object obj9 : list2) {
            Direction obj10 = (Direction)obj9;
            BlockPos pos2 = ((BlockPos)((TntExcavationController)obj4).spot).relative(obj10);
            Direction opposite = obj10.getOpposite();
            if (!set.contains(pos2) && ((ClientLevel)obj5).getBlockState(pos2).isFaceSturdy((BlockGetter)obj5, pos2, opposite)) {
                Object facePointResult = facePointImpl(pos2, opposite);
                Vec3 eyePosition = ((LocalPlayer)obj6).getEyePosition();
                Vec3 vec = Vec3.atLowerCornerOf(opposite.getUnitVec3i());
                double d = -0.02;
                Vec3 vec2 = vec.scale(d);
                Vec3 vec3 = ((Vec3)facePointResult).add(vec2);
                Block outline = Block.OUTLINE;
                Fluid none = Fluid.NONE;
                ClipContext clipContext = new ClipContext(eyePosition, vec3, outline, none, (Entity)obj6);
                BlockHitResult blockHitResult = ((ClientLevel)obj5).clip(clipContext);
                Type type = blockHitResult.getType();
                Type block = Type.BLOCK;
                if (type == block && blockHitResult.getBlockPos().equals(pos2) && blockHitResult.getDirection() == opposite) {
                    BlockPos obj11 = pos2.immutable();
                    ((TntExcavationController)obj4).state339 = obj11;
                    ((TntExcavationController)obj4).state340 = opposite;
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean evalCheck80(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        if (((TntExcavationController)obj).enabledArray8 != null && ((TntExcavationController)obj).spot != null) {
            MutableBlockPos mutableBlockPos = new MutableBlockPos();
            int i = 0;
            int i2 = 0;

            while (true) {
                int length = Array.getLength(SEARCH_OFFSETS);
                if (i2 >= length) {
                    return false;
                }

                Object obj5 = ((Object[])SEARCH_OFFSETS)[i2];
                if (((TntExcavationController)obj3).enabledArray8[i2]) {
                    int obj6 = ((int[])obj5)[0];
                    int i3 = ((int[])obj5)[0];
                    int i4 = obj6 * i3;
                    int i5 = ((int[])obj5)[1];
                    int i6 = ((int[])obj5)[1];
                    int i7 = i5 * i6;
                    int i8 = i4 + i7;
                    int i9 = ((int[])obj5)[2];
                    int i10 = ((int[])obj5)[2];
                    int i11 = i9 * i10;
                    if (i8 + i11 <= 9) {
                        int x = ((BlockPos)((TntExcavationController)obj3).spot).getX();
                        int i12 = ((int[])obj5)[0];
                        int i13 = x + i12;
                        int y = ((BlockPos)((TntExcavationController)obj3).spot).getY();
                        int i14 = ((int[])obj5)[1];
                        int i15 = y + i14;
                        int z = ((BlockPos)((TntExcavationController)obj3).spot).getZ();
                        int i16 = ((int[])obj5)[2];
                        int i17 = z + i16;
                        mutableBlockPos.set(i13, i15, i17);
                        if (((ClientLevel)obj4).getBlockState(mutableBlockPos).isAir()) {
                            if (++i >= 10) {
                                return true;
                            }
                        }
                    }
                }

                i2++;
            }
        } else {
            return false;
        }

    }

    public static boolean isDrySolidImpl(Object state) {
        return !((BlockState)state).isAir() && ((BlockState)state).getFluidState().isEmpty();
    }

    public static ToDoubleFunction makeReturn626(BlockPos pos) {
        return (_p0) -> TntExcavationController.readValue122(pos, (BlockPos)_p0);
    }

    public static Predicate<ItemStack> makeReturn627(TntExcavationController.Settings settings) {
        return (_p0) -> TntExcavationController.readValue123(settings, (ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeReturn628(TntExcavationController.Settings settings) {
        return (_p0) -> TntExcavationController.readValue124(settings, (ItemStack)_p0);
    }

    public static Runnable makeReturn629(Minecraft mc, int i, LocalPlayer player) {
        return () -> { TntExcavationController.writeValue91(mc, i, player); };
    }

    public static boolean readValue121(Long l) {
        return lmb_tick_0(l);
    }

    public static double readValue122(BlockPos pos, BlockPos pos2) {
        return lmb_candidates_0(pos, pos2);
    }

    public static boolean readValue123(TntExcavationController.Settings settings, ItemStack stack) {
        return lmb_place_0(settings, stack);
    }

    public static boolean readValue124(TntExcavationController.Settings settings, ItemStack stack) {
        return lmb_place_1(settings, stack);
    }

    public static void writeValue91(Minecraft mc, int i, LocalPlayer player) {
        lmb_junk_0(mc, i, player);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/ancient-bot");
        LOGGER = logger;
        Object sphereResult = sphereImpl(4);
        TERRAIN_SAMPLE_OFFSETS = (int[][])sphereResult;
        Object sphereResult2 = sphereImpl(6);
        HAZARD_SAMPLE_OFFSETS = (int[][])sphereResult2;
        Object sphereResult3 = sphereImpl(20);
        SEARCH_OFFSETS = (int[][])sphereResult3;
        Direction[] horizontalDirections = new Direction[4];
        Direction north = Direction.NORTH;
        horizontalDirections[0] = north;
        Direction east = Direction.EAST;
        horizontalDirections[1] = east;
        Direction south = Direction.SOUTH;
        horizontalDirections[2] = south;
        Direction west = Direction.WEST;
        horizontalDirections[3] = west;
        HORIZONTAL_DIRECTIONS = horizontalDirections;
        String[] directionLabels = new String[]{"север", "восток", "юг", "запад"};
        DIRECTION_LABELS = directionLabels;
    }

    public enum Pending {
        none,
        place,
        ignite;

        public static Object resolveObject659(Object obj) {
            Enum obj2 = Enum.valueOf(TntExcavationController.Pending.class, (String)obj);
            return (TntExcavationController.Pending)obj2;
        }

        public static Object resolveObject600() {
            return (TntExcavationController.Pending[])values().clone();
        }

        public static Object resolveObject615() {
            TntExcavationController.Pending[] obj = new TntExcavationController.Pending[3];
            TntExcavationController.Pending none2 = none;
            obj[0] = none2;
            TntExcavationController.Pending place2 = place;
            obj[1] = place2;
            TntExcavationController.Pending ignite2 = ignite;
            obj[2] = ignite2;
            return obj;
        }
    }

    public record Settings(String tnt_name, double spacing, int search_radius, int retreat) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText85((TntExcavationController.Settings)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum241((TntExcavationController.Settings)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public String tnt_name() {
            return (String)tnt_nameImpl(this);
        }

        public double spacing() {
            return spacingImpl(this);
        }

        public int search_radius() {
            return search_radiusImpl(this);
        }

        public int retreat() {
            return retreatImpl(this);
        }

        private static String buildText85(TntExcavationController.Settings settings) {
            return RecordSupport.toString(
                settings, TntExcavationController.Settings.class, "tnt_name;spacing;search_radius;retreat", "1:tnt_name\n1:spacing\n1:search_radius\n1:retreat"
            );
        }

        private static int calcNum241(TntExcavationController.Settings settings) {
            return RecordSupport.hashCode(
                settings, TntExcavationController.Settings.class, "tnt_name;spacing;search_radius;retreat", "1:tnt_name\n1:spacing\n1:search_radius\n1:retreat"
            );
        }

        private static boolean evalCheck483(TntExcavationController.Settings settings, Object obj) {
            return RecordSupport.equals(
                settings,
                obj,
                TntExcavationController.Settings.class,
                "tnt_name;spacing;search_radius;retreat",
                "1:tnt_name\n1:spacing\n1:search_radius\n1:retreat"
            );
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck483((TntExcavationController.Settings)instance, other);
        }

        public static int retreatImpl(Object instance) {
            return ((TntExcavationController.Settings)instance).retreat;
        }

        public static int search_radiusImpl(Object instance) {
            return ((TntExcavationController.Settings)instance).search_radius;
        }

        public static double spacingImpl(Object instance) {
            return ((TntExcavationController.Settings)instance).spacing;
        }

        public static Object tnt_nameImpl(Object instance) {
            return ((TntExcavationController.Settings)instance).tnt_name;
        }

    }

    public enum Stage {
        idle,
        search,
        explore,
        approach,
        open_spot,
        shelter,
        shelter_dig,
        shelter_return,
        place,
        junk,
        ignite,
        flee,
        wait,
        settle,
        survey;

        public static Object resolveObject136(Object obj) {
            Enum obj2 = Enum.valueOf(TntExcavationController.Stage.class, (String)obj);
            return (TntExcavationController.Stage)obj2;
        }

        public static Object resolveObject397() {
            return (TntExcavationController.Stage[])values().clone();
        }

        public static Object resolveObject376() {
            TntExcavationController.Stage[] obj = new TntExcavationController.Stage[15];
            TntExcavationController.Stage idle2 = idle;
            obj[0] = idle2;
            TntExcavationController.Stage search2 = search;
            obj[1] = search2;
            TntExcavationController.Stage explore2 = explore;
            obj[2] = explore2;
            TntExcavationController.Stage approach2 = approach;
            obj[3] = approach2;
            TntExcavationController.Stage open_spot2 = open_spot;
            obj[4] = open_spot2;
            TntExcavationController.Stage shelter2 = shelter;
            obj[5] = shelter2;
            TntExcavationController.Stage shelter_dig2 = shelter_dig;
            obj[6] = shelter_dig2;
            TntExcavationController.Stage shelter_return2 = shelter_return;
            obj[7] = shelter_return2;
            TntExcavationController.Stage place2 = place;
            obj[8] = place2;
            TntExcavationController.Stage junk2 = junk;
            obj[9] = junk2;
            TntExcavationController.Stage ignite2 = ignite;
            obj[10] = ignite2;
            TntExcavationController.Stage flee2 = flee;
            obj[11] = flee2;
            TntExcavationController.Stage wait2 = wait;
            obj[12] = wait2;
            TntExcavationController.Stage settle2 = settle;
            obj[13] = settle2;
            TntExcavationController.Stage survey2 = survey;
            obj[14] = survey2;
            return obj;
        }
    }
}
