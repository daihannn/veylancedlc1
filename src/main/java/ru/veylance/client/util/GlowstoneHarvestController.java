package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.veylance.mixin.LocalPlayerAccessor1;

public final class GlowstoneHarvestController {
    private static final long stamp262 = 120000L;
    private static final long stamp263 = 600000L;
    private static final long stamp264 = 25000L;
    private static final long stamp265 = 4000L;
    public static final long stamp266 = 5000L;
    private static final long stamp267 = 5000L;
    private static final long stamp268 = 30000L;
    private static final double coord208 = 16.0;
    private static final double coord209 = 14.0;
    private static final double coord210 = 6.0;
    private static final double coord211 = 6.0;
    private static final int count879 = 3;
    private static final int count880 = 48;
    private final Map avoidUntilMillis;
    private final Map table81;
    private final List recentBroken;
    private final Set ignoredDropIds;
    private final MillisTimer millisTimer18;
    private final MillisTimer millisTimer19;
    private final MillisTimer millisTimer20;
    private Object targetPosition;
    private Object state352;
    private boolean enabled272;
    private Object breakingPosition;
    private int pickupEntityId;
    private int brokenCount;
    private int count881;

    public GlowstoneHarvestController() {
        this.avoidUntilMillis = new HashMap();
        this.table81 = new HashMap();
        this.recentBroken = new ArrayList();
        this.ignoredDropIds = new HashSet();
        this.millisTimer18 = new MillisTimer();
        this.millisTimer19 = new MillisTimer();
        this.millisTimer20 = new MillisTimer();
        this.pickupEntityId = -1;
    }

    public void reset(Minecraft minecraft) {
        resetImpl(this, minecraft);
    }

    public void abort(Minecraft minecraft) {
        abortImpl(this, minecraft);
    }

    public int broken() {
        return brokenImpl(this);
    }

    public void reset_counter() {
        reset_counterImpl(this);
    }

    public BlockPos target() {
        return (BlockPos)targetImpl(this);
    }

    public boolean digging(Minecraft minecraft) {
        return diggingImpl(this, minecraft);
    }

    public GlowstoneHarvestController.Plan tick(Minecraft mc, GlowstoneIndex glowstoneIndex, boolean flag) {
        return (GlowstoneHarvestController.Plan)tickImpl(this, mc, glowstoneIndex, flag);
    }

    public boolean workable(ClientLevel level, BlockPos position) {
        return workableImpl(this, level, position);
    }

    public static Vec3 visible_point(ClientLevel level, LocalPlayer player, Vec3 eyePosition, BlockPos position, double range) {
        return (Vec3)visible_pointImpl(level, player, eyePosition, position, range);
    }

    private boolean lmb_drop_0(ItemEntity var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (!GlowstoneInventory.check167(((ItemEntity)obj2).getItem())) {
            return false;
        }

        Set ignoredDropIds = ((GlowstoneHarvestController)obj).ignoredDropIds;
        Integer id = ((ItemEntity)obj2).getId();
        return !ignoredDropIds.contains(id);
        }

    private void lmb_skip_around_0(BlockPos center_arg, double radiusSquared, long deadlineMillis, BlockPos candidate_arg) {
        Object instance = this;
        Object center = center_arg;
        Object candidate = candidate_arg;
        double d = ((BlockPos)candidate).distSqr((Vec3i)center);
        int i = d != radiusSquared ? (!Double.isNaN(d) && !Double.isNaN(radiusSquared) ? Double.compare(d, radiusSquared) : 1) : 0;
        if (i <= 0) {
            Map avoidUntilMillis = ((GlowstoneHarvestController)instance).avoidUntilMillis;
            Long l = deadlineMillis;
            avoidUntilMillis.put(candidate, l);
        }
        }

    private static boolean lmb_select_0(BlockPos position_arg, GlowstoneHarvestController.Broken broken_arg) {
        Object position = position_arg;
        Object broken = broken_arg;
        return ((BlockPos)GlowstoneHarvestController.Broken.positionImpl(broken)).equals(position);
        }

    private static double lmb_choose_4(Vec3 origin_arg, BlockPos position_arg) {
        Object origin = origin_arg;
        Object position = position_arg;
        Vec3 vec = Vec3.atCenterOf((Vec3i)position);
        return ((Vec3)origin).distanceToSqr(vec);
        }

    private static double lmb_choose_2(Vec3 var0_arg, List var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Stream stream2 = ((List)obj2).stream();
        ToDoubleFunction toDoubleFunction = resolveToDoubleFunction3((Vec3)obj);
        double d = stream2.mapToDouble(toDoubleFunction).min().orElse(1.0E9);
        int i = ((List)obj2).size();
        return GlowstoneInventory.compute174(d, i);
        }

    private static double lmb_choose_3(Vec3 vec, BlockPos pos) {
        return distanceImpl(vec, pos);
    }

    private static double lmb_choose_1(Vec3 origin_arg, BlockPos position_arg) {
        Object origin = origin_arg;
        Object position = position_arg;
        Vec3 vec = Vec3.atCenterOf((Vec3i)position);
        return ((Vec3)origin).distanceToSqr(vec);
        }

    private void lmb_choose_0(List candidates_arg, BlockPos position_arg) {
        Object instance = this;
        Object candidates = candidates_arg;
        Object position = position_arg;
        if (!((GlowstoneHarvestController)instance).avoidUntilMillis.containsKey(position)) {
            ((List)candidates).add(position);
        }
        }

    private static boolean lmb_tick_1(long nowMillis, GlowstoneHarvestController.Broken broken_arg) {
        Object broken = broken_arg;
        long timeResult = GlowstoneHarvestController.Broken.timeImpl(broken);
        int i = Long.compare(nowMillis - timeResult, 30000L);
        return i > 0;
        }

    private static boolean lmb_tick_0(long nowMillis, Long deadlineMillis_arg) {
        Object deadlineMillis = deadlineMillis_arg;
        int i = Long.compare((Long)deadlineMillis, nowMillis);
        return i <= 0;
        }

    private static Predicate<Long> resolvePredicate101(long l) {
        return makeReturn621(l);
    }

    private static Predicate<GlowstoneHarvestController.Broken> resolvePredicate7(long l) {
        return makeReturn622(l);
    }

    private static Consumer<BlockPos> resolveConsumer(GlowstoneHarvestController glowstoneHarvestController, List list) {
        return makeReturn623(glowstoneHarvestController, list);
    }

    private static ToDoubleFunction resolveToDoubleFunction13(Vec3 vec) {
        return makeReturn624(vec);
    }

    private static ToDoubleFunction resolveToDoubleFunction17(Vec3 vec) {
        return makeReturn625(vec);
    }

    private static ToDoubleFunction resolveToDoubleFunction6(Vec3 vec) {
        return makeReturn630(vec);
    }

    private static Predicate<GlowstoneHarvestController.Broken> resolvePredicate49(BlockPos pos) {
        return makeReturn638(pos);
    }

    private static BiFunction<Integer, Integer, Integer> resolveBiFunction() {
        return ((BiFunction)((_p0, _p1) -> new Integer(Integer.sum(((Integer)_p0).intValue(), ((Integer)_p1).intValue()))));
    }

    private static Consumer<BlockPos> resolveConsumer31(GlowstoneHarvestController glowstoneHarvestController, BlockPos pos, double d, long l) {
        return makeReturn653(glowstoneHarvestController, pos, d, l);
    }

    private static Predicate<ItemEntity> resolvePredicate131(GlowstoneHarvestController glowstoneHarvestController) {
        return makeReturn660(glowstoneHarvestController);
    }

    private static ToDoubleFunction resolveToDoubleFunction3(Vec3 vec) {
        return makeReturn666(vec);
    }

    public static void abortImpl(Object instance, Object minecraft) {
        if (((GlowstoneHarvestController)instance).breakingPosition != null
            && ((Minecraft)minecraft).gameMode != null
            && ((Minecraft)minecraft).gameMode.isDestroying()) {
            ((Minecraft)minecraft).gameMode.stopDestroyBlock();
        }

        ((GlowstoneHarvestController)instance).breakingPosition = null;
    }

    public static int brokenImpl(Object instance) {
        return ((GlowstoneHarvestController)instance).brokenCount;
    }

    public static boolean diggingImpl(Object instance, Object minecraft) {
        if (((GlowstoneHarvestController)instance).breakingPosition == null) {
            return false;
        } else {
            Object breakingPosition = ((GlowstoneHarvestController)instance).breakingPosition;
            Object targetPosition = ((GlowstoneHarvestController)instance).targetPosition;
            if (!((BlockPos)breakingPosition).equals(targetPosition)) {
                return false;
            } else {
                return ((Minecraft)minecraft).gameMode == null ? false : ((Minecraft)minecraft).gameMode.isDestroying();
            }
        }
    }

    public static double distanceImpl(Object origin, Object position) {
        Vec3 obj = Vec3.atCenterOf((Vec3i)position);
        return Math.sqrt(((Vec3)origin).distanceToSqr(obj));
    }

    public static void resetImpl(Object instance, Object minecraft) {
        abortImpl(instance, minecraft);
        ((GlowstoneHarvestController)instance).targetPosition = null;
        ((GlowstoneHarvestController)instance).state352 = null;
        ((GlowstoneHarvestController)instance).avoidUntilMillis.clear();
        ((GlowstoneHarvestController)instance).table81.clear();
        ((GlowstoneHarvestController)instance).recentBroken.clear();
        ((GlowstoneHarvestController)instance).ignoredDropIds.clear();
        ((GlowstoneHarvestController)instance).pickupEntityId = -1;
    }

    public static void reset_counterImpl(Object instance) {
        ((GlowstoneHarvestController)instance).brokenCount = 0;
    }

    public static Object targetImpl(Object instance) {
        return ((GlowstoneHarvestController)instance).targetPosition;
    }

    public static Object tickImpl(Object instance, Object obj, Object obj2, boolean flag) {
        boolean obj3 = flag;
        LocalPlayer player = ((Minecraft)obj).player;
        ClientLevel level = ((Minecraft)obj).level;
        long l = System.currentTimeMillis();
        ((GlowstoneHarvestController)instance).count881 = 0;
        Collection col = ((GlowstoneHarvestController)instance).avoidUntilMillis.values();
        Predicate pred = resolvePredicate101(l);
        col.removeIf(pred);
        List recentBroken = ((GlowstoneHarvestController)instance).recentBroken;
        Predicate pred2 = resolvePredicate7(l);
        recentBroken.removeIf(pred2);
        if (((GlowstoneHarvestController)instance).targetPosition != null) {
            Object targetPosition = ((GlowstoneHarvestController)instance).targetPosition;
            BlockState blockState = level.getBlockState((BlockPos)targetPosition);
            Block glowstone = Blocks.GLOWSTONE;
            if (!blockState.is(glowstone)) {
                Object targetPosition2 = ((GlowstoneHarvestController)instance).targetPosition;
                Object breakingPosition = ((GlowstoneHarvestController)instance).breakingPosition;
                if (((BlockPos)targetPosition2).equals(breakingPosition)) {
                    int brokenCount = ((GlowstoneHarvestController)instance).brokenCount + 1;
                    ((GlowstoneHarvestController)instance).brokenCount = brokenCount;
                    List recentBroken2 = ((GlowstoneHarvestController)instance).recentBroken;
                    Object targetPosition3 = ((GlowstoneHarvestController)instance).targetPosition;
                    GlowstoneHarvestController.Broken broken = new GlowstoneHarvestController.Broken((BlockPos)targetPosition3, l);
                    recentBroken2.add(broken);
                }

                Object targetPosition4 = ((GlowstoneHarvestController)instance).targetPosition;
                GlowstoneIndex.forgetImpl(obj2, targetPosition4);
                ((GlowstoneHarvestController)instance).breakingPosition = null;
                ((GlowstoneHarvestController)instance).targetPosition = null;
                ((GlowstoneHarvestController)instance).state352 = null;
            }
        }

        boolean obj4;
        label109: {
            if (((GlowstoneHarvestController)instance).targetPosition != null) {
                Object targetPosition5 = ((GlowstoneHarvestController)instance).targetPosition;
                Object breakingPosition2 = ((GlowstoneHarvestController)instance).breakingPosition;
                if (((BlockPos)targetPosition5).equals(breakingPosition2) && ((Minecraft)obj).gameMode.isDestroying()) {
                    obj4 = true;
                    break label109;
                }
            }

            obj4 = false;
        }

        if (!obj4) {
            Object obj5 = resolveObject324(instance, level, player, l);
            if (obj5 != null) {
                abortImpl(instance, obj);
                Vec3 vec = ((ItemEntity)obj5).position();
                Vec3 vec2 = ((ItemEntity)obj5).getDeltaMovement().scale(3.0);
                Vec3 vec3 = vec.add(vec2);
                return new GlowstoneHarvestController.Plan(vec3, false, (Vec3)null, "Подбираю пыль");
            }
        }

        if (((GlowstoneHarvestController)instance).targetPosition == null) {
            evalCheck170(instance, obj, obj2);
            if (((GlowstoneHarvestController)instance).targetPosition == null) {
                int obj6 = ((GlowstoneHarvestController)instance).count881;
                Object obj7;
                if (obj6 >= 3) {
                    obj7 = GlowstoneHarvestController.Plan.resolveObject69(player, "Ищу, откуда ломать светокамень");
                } else {
                    obj7 = null;
                }

                return obj7;
            }
        }

        if (MillisTimer.hasElapsedImpl(((GlowstoneHarvestController)instance).millisTimer18, 25000L)) {
            Object targetPosition6 = ((GlowstoneHarvestController)instance).targetPosition;
            execStep562(instance, obj, targetPosition6, 120000L);
            return GlowstoneHarvestController.Plan.resolveObject69(player, "Светокамень не ломается, беру другой");
        }

        Vec3 obj9;
        Object obj10;
        boolean flag2;
        label99: {
            double obj8 = calcScalar140(player);
            obj9 = player.getEyePosition();
            Object targetPosition7 = ((GlowstoneHarvestController)instance).targetPosition;
            obj10 = visible_pointImpl(level, player, obj9, targetPosition7, obj8);
            if (((GlowstoneHarvestController)instance).state352 != null) {
                Vec3 obj11 = player.position();
                Object obj12 = ((GlowstoneHarvestController)instance).state352;
                double d = obj11.distanceToSqr((Vec3)obj12);
                int i = d != 0.0625 ? (!Double.isNaN(d) && !Double.isNaN(0.0625) ? Double.compare(d, 0.0625) : 1) : 0;
                if (i < 0) {
                    flag2 = true;
                    break label99;
                }
            }

            flag2 = false;
        }

        if (obj10 != null && (!((GlowstoneHarvestController)instance).enabled272 || flag2 || obj4)) {
            execStep145(instance, obj, player, obj9);
            boolean flag3;
            boolean flag4;
            if (flag2 && ((GlowstoneHarvestController)instance).enabled272) {
                flag3 = true;
                flag4 = true;
            } else {
                flag3 = false;
                flag4 = false;
            }

            Object obj14;
            if (flag4) {
                obj14 = ((GlowstoneHarvestController)instance).state352;
            } else {
                obj14 = player.position();
            }

            String obj15;
            if (flag4) {
                obj15 = "Ломаю светокамень стоя";
            } else {
                obj15 = "Ломаю светокамень";
            }

            return new GlowstoneHarvestController.Plan((Vec3)obj14, flag3, (Vec3)obj10, obj15);
        } else {
            if (obj3 && !obj4) {
                Object targetPosition8 = ((GlowstoneHarvestController)instance).targetPosition;
                execStep202(instance, obj2, targetPosition8, 6.0, 120000L);
                Object targetPosition9 = ((GlowstoneHarvestController)instance).targetPosition;
                execStep562(instance, obj, targetPosition9, 120000L);
                return GlowstoneHarvestController.Plan.resolveObject69(player, "Не долетаю до этой кучки светокамня, беру другую");
            }

            if (!obj4) {
                abortImpl(instance, obj);
            }

            MillisTimer.resetImpl(((GlowstoneHarvestController)instance).millisTimer19);
            Object obj13 = ((GlowstoneHarvestController)instance).state352;
            return new GlowstoneHarvestController.Plan((Vec3)obj13, false, (Vec3)obj10, "Лечу к светокамню");
        }
    }

    public static Object visible_pointImpl(Object level, Object player, Object eyePosition, Object position, double range) {
        Object obj = level;
        Object obj2 = player;
        Object obj3 = eyePosition;
        Object obj4 = position;
        double d = range;
        AABB box = new AABB((BlockPos)position).deflate(0.1);
        Vec3 vec = Vec3.atCenterOf((Vec3i)position);
        Vec3[] vecArr = new Vec3[8];
        Vec3 vec2 = InteractionPositionCandidates.closestPoint(box, (Vec3)eyePosition);
        vecArr[0] = vec2;
        vecArr[1] = vec;
        double d2 = -0.4;
        Vec3 vec3 = vec.add(0.0, d2, 0.0);
        vecArr[2] = vec3;
        Vec3 vec4 = vec.add(0.0, 0.4, 0.0);
        vecArr[3] = vec4;
        Vec3 vec5 = vec.add(0.4, 0.0, 0.0);
        vecArr[4] = vec5;
        double d3 = -0.4;
        Vec3 vec6 = vec.add(d3, 0.0, 0.0);
        vecArr[5] = vec6;
        Vec3 vec7 = vec.add(0.0, 0.0, 0.4);
        vecArr[6] = vec7;
        double d4 = -0.4;
        Vec3 vec8 = vec.add(0.0, 0.0, d4);
        vecArr[7] = vec8;
        int length = Array.getLength(vecArr);

        for (int i = 0; i < length; i++) {
            Object obj5 = vecArr[i];
            double d5 = ((Vec3)obj3).distanceToSqr((Vec3)obj5);
            double d6 = d * d;
            int i2 = d5 != d6 ? (!Double.isNaN(d5) && !Double.isNaN(d6) ? Double.compare(d5, d6) : -1) : 0;
            if (i2 <= 0) {
                net.minecraft.world.level.ClipContext.Block outline = net.minecraft.world.level.ClipContext.Block.OUTLINE;
                Fluid none = Fluid.NONE;
                ClipContext clipContext = new ClipContext((Vec3)obj3, (Vec3)obj5, outline, none, (Entity)obj2);
                BlockHitResult blockHitResult = ((ClientLevel)obj).clip(clipContext);
                Type type = blockHitResult.getType();
                Type block = Type.BLOCK;
                if (type == block && blockHitResult.getBlockPos().equals(obj4)) {
                    return obj5;
                }
            }
        }

        return null;

    }

    public static boolean workableImpl(Object instance, Object level, Object position) {
        return !((GlowstoneHarvestController)instance).avoidUntilMillis.containsKey(position) && evalCheck82(level, position);
    }

    public static void execStep145(Object obj, Object obj2, Object obj3, Object obj4) {
        LocalPlayerAccessor1 obj5 = (LocalPlayerAccessor1)obj3;
        float f = obj5.veylance$lastSentPitch();
        float f2 = obj5.veylance$lastSentYaw();
        Vec3 vec = Vec3.directionFromRotation(f, f2);
        double d = ((LocalPlayer)obj3).blockInteractionRange();
        Vec3 vec2 = vec.scale(d);
        Vec3 vec3 = ((Vec3)obj4).add(vec2);
        ClientLevel level = ((Minecraft)obj2).level;
        net.minecraft.world.level.ClipContext.Block outline = net.minecraft.world.level.ClipContext.Block.OUTLINE;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext((Vec3)obj4, vec3, outline, none, (Entity)obj3);
        BlockHitResult blockHitResult = level.clip(clipContext);
        Type type = blockHitResult.getType();
        Type block = Type.BLOCK;
        if (type == block) {
            BlockPos blockPos = blockHitResult.getBlockPos();
            Object targetPosition = ((GlowstoneHarvestController)obj).targetPosition;
            if (blockPos.equals(targetPosition)) {
                boolean obj6;
                label34: {
                    MillisTimer.resetImpl(((GlowstoneHarvestController)obj).millisTimer19);
                    if (((Minecraft)obj2).gameMode.isDestroying()) {
                        Object targetPosition2 = ((GlowstoneHarvestController)obj).targetPosition;
                        Object breakingPosition = ((GlowstoneHarvestController)obj).breakingPosition;
                        if (((BlockPos)targetPosition2).equals(breakingPosition)) {
                            obj6 = true;
                            break label34;
                        }
                    }

                    obj6 = false;
                }

                if (!obj6 && HotbarSlotSync.evalCheck116(obj2, obj3)) {
                    return;
                }

                boolean obj7;
                if (obj6) {
                    MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                    Object targetPosition3 = ((GlowstoneHarvestController)obj).targetPosition;
                    Direction direction = blockHitResult.getDirection();
                    obj7 = gameMode.continueDestroyBlock((BlockPos)targetPosition3, direction);
                } else {
                    MultiPlayerGameMode gameMode2 = ((Minecraft)obj2).gameMode;
                    Object targetPosition4 = ((GlowstoneHarvestController)obj).targetPosition;
                    Direction direction2 = blockHitResult.getDirection();
                    obj7 = gameMode2.startDestroyBlock((BlockPos)targetPosition4, direction2);
                }

                Object breakingPosition2 = ((GlowstoneHarvestController)obj).targetPosition;
                ((GlowstoneHarvestController)obj).breakingPosition = breakingPosition2;
                if (obj7) {
                    InteractionHand mainHand = InteractionHand.MAIN_HAND;
                    SwingAnimation attackAnimation = ((LocalPlayer)obj3).getMainHandItem().getAttackAnimation();
                    ((LocalPlayer)obj3).swing(mainHand, attackAnimation, false);
                    InteractionHand mainHand2 = InteractionHand.MAIN_HAND;
                    BlockInteractionPackets.swing((Minecraft)obj2, mainHand2);
                }

                return;
            }
        }

        if (MillisTimer.hasElapsedImpl(((GlowstoneHarvestController)obj).millisTimer19, 4000L)) {
            Object targetPosition5 = ((GlowstoneHarvestController)obj).targetPosition;
            execStep562(obj, obj2, targetPosition5, 120000L);
        }
    }

    public static boolean evalCheck82(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        BlockState blockState = ((ClientLevel)obj).getBlockState((BlockPos)obj2);
        Block glowstone = Blocks.GLOWSTONE;
        if (!blockState.is(glowstone)) {
            return false;
        }

        boolean obj5 = false;
        Direction[] directionArr = Direction.values();
        int length = Array.getLength(directionArr);

        for (int i = 0; i < length; i++) {
            Object obj6 = directionArr[i];
            BlockPos pos = ((BlockPos)obj4).relative((Direction)obj6);
            BlockState blockState2 = ((ClientLevel)obj3).getBlockState(pos);
            net.minecraft.world.level.material.Fluid type = blockState2.getFluidState().getType();
            FlowingFluid lava = Fluids.LAVA;
            if (type.isSame(lava)) {
                return false;
            }

            if (blockState2.getCollisionShape((BlockGetter)obj3, pos).isEmpty()) {
                obj5 = true;
            }
        }

        return obj5;

    }

    public static void execStep202(Object obj, Object obj2, Object obj3, double d, long l) {
        long obj4 = System.currentTimeMillis() + l;
        double d2 = d * d;
        Consumer consumer = resolveConsumer31((GlowstoneHarvestController)obj, (BlockPos)obj3, d2, obj4);
        GlowstoneIndex.forEachImpl(obj2, consumer);
    }

    public static boolean evalCheck170(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        LocalPlayer player = ((Minecraft)obj2).player;
        ClientLevel level = ((Minecraft)obj2).level;
        Vec3 eyePosition = player.getEyePosition();
        double d = calcScalar140(player);
        ArrayList list = new ArrayList();
        Consumer consumer = resolveConsumer((GlowstoneHarvestController)obj, list);
        GlowstoneIndex.forEachImpl(obj3, consumer);
        if (list.isEmpty()) {
            return false;
        }

        Comparator obj6 = Comparator.comparingDouble(resolveToDoubleFunction13(eyePosition));
        list.sort(obj6);
        boolean flag = player.onGround();
        BlockPos pos;
        if (flag) {
            double x = player.getX();
            double d2 = player.getY() - 0.05;
            double z = player.getZ();
            pos = BlockPos.containing(x, d2, z);
        } else {
            pos = null;
        }

        int obj7 = 0;

        while (true) {
            int obj8 = list.size();
            int i = Math.min(48, obj8);
            if (obj7 >= i) {
                break;
            }

            Object obj9 = list.get(obj7);
            BlockPos pos2 = (BlockPos)obj9;
            Vec3 vec = Vec3.atCenterOf(pos2);
            double d3 = eyePosition.distanceToSqr(vec);
            double d4 = d + 1.0;
            double d5 = d + 1.0;
            double d6 = d4 * d5;
            int i2 = d3 != d6 ? (!Double.isNaN(d3) && !Double.isNaN(d6) ? Double.compare(d3, d6) : -1) : 0;
            if (i2 > 0) {
                break;
            }

            if (!pos2.equals(pos) && evalCheck82(level, pos2) && visible_pointImpl(level, player, eyePosition, pos2, d) != null) {
                Vec3 obj10 = player.position();
                boolean flag2 = player.onGround();
                execStep645(obj, pos2, obj10, flag2);
                return true;
            }

            obj7++;
        }

        for (Object obj11 : list) {
            BlockPos obj12 = (BlockPos)obj11;
            Vec3 vec2 = Vec3.atCenterOf(obj12);
            double d7 = eyePosition.distanceToSqr(vec2);
            int i3 = d7 != 256.0 ? (!Double.isNaN(d7) && !Double.isNaN(256.0) ? Double.compare(d7, 256.0) : -1) : 0;
            if (i3 > 0) {
                break;
            }

            if (evalCheck210(obj4, obj5, obj12)) {
                return true;
            }

            if (((GlowstoneHarvestController)obj4).count881 >= 3) {
                return false;
            }
        }

        List obj13 = GlowstoneInventory.resolveList24(list);
        Comparator comparator = Comparator.comparingDouble(resolveToDoubleFunction17(eyePosition));
        obj13.sort(comparator);

        for (Object obj14 : obj13) {
            List obj15 = (List)obj14;
            Comparator comparator2 = Comparator.comparingDouble(resolveToDoubleFunction6(eyePosition));
            obj15.sort(comparator2);
            int i4 = 0;

            for (Object obj16 : obj15) {
                BlockPos obj17 = (BlockPos)obj16;
                if (evalCheck210(obj4, obj5, obj17)) {
                    return true;
                }

                if (((GlowstoneHarvestController)obj4).count881 >= 3) {
                    return false;
                }

                i4++;
                byte b = 3;
                if (i4 >= b) {
                    break;
                }
            }
        }

        return false;
    }

    public static Object resolveObject324(Object obj, Object obj2, Object obj3, long l) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        if (((GlowstoneHarvestController)obj).pickupEntityId >= 0) {
            int pickupEntityId = ((GlowstoneHarvestController)obj).pickupEntityId;
            Entity entity = ((ClientLevel)obj2).getEntity(pickupEntityId);
            boolean flag = entity instanceof ItemEntity;
            if (flag) {
                ItemEntity obj7 = (ItemEntity)entity;
                if (obj7.isAlive()
                    && !MillisTimer.hasElapsedImpl(((GlowstoneHarvestController)obj).millisTimer20, 5000L)
                    && CollisionPathPlanner.evalCheck95(obj2, obj3, obj7)) {
                    return obj7;
                }
            }

            if (entity != null && entity.isAlive()) {
                Set ignoredDropIds = ((GlowstoneHarvestController)obj).ignoredDropIds;
                Integer pickupEntityId2 = ((GlowstoneHarvestController)obj).pickupEntityId;
                ignoredDropIds.add(pickupEntityId2);
            }

            ((GlowstoneHarvestController)obj).pickupEntityId = -1;
        }

        if (((GlowstoneHarvestController)obj).recentBroken.isEmpty()) {
            return null;
        }

        AABB obj8 = ((LocalPlayer)obj3).getBoundingBox().inflate(1.0, 0.5, 1.0);
        ItemEntity itemEntity = null;
        double positiveInfinity = Double.POSITIVE_INFINITY;
        Class<ItemEntity> clazz = ItemEntity.class;
        AABB box = ((LocalPlayer)obj3).getBoundingBox().inflate(14.0);
        Predicate pred = resolvePredicate131((GlowstoneHarvestController)obj);

        for (Object obj9 : ((ClientLevel)obj2).getEntitiesOfClass(clazz, box, pred)) {
            ItemEntity obj10 = (ItemEntity)obj9;
            if (!obj10.getBoundingBox().intersects(obj8)) {
                Vec3 obj11 = obj10.position();
                if (evalCheck314(obj4, obj11) && CollisionPathPlanner.evalCheck95(obj5, obj6, obj10)) {
                    double obj12 = obj10.distanceToSqr((Entity)obj6);
                    int i = obj12 != positiveInfinity
                        ? (!Double.isNaN(obj12) && !Double.isNaN(positiveInfinity) ? Double.compare(obj12, positiveInfinity) : 1)
                        : 0;
                    if (i < 0) {
                        positiveInfinity = obj12;
                        itemEntity = obj10;
                    }
                }
            }
        }

        if (itemEntity != null) {
            int id = itemEntity.getId();
            ((GlowstoneHarvestController)obj4).pickupEntityId = id;
            MillisTimer.resetImpl(((GlowstoneHarvestController)obj4).millisTimer20);
        }

        return itemEntity;
    }

    public static void execStep562(Object obj, Object obj2, Object obj3, long l) {
        abortImpl(obj, obj2);
        Map avoidUntilMillis = ((GlowstoneHarvestController)obj).avoidUntilMillis;
        Long l2 = System.currentTimeMillis() + l;
        avoidUntilMillis.put(obj3, l2);
        ((GlowstoneHarvestController)obj).targetPosition = null;
        ((GlowstoneHarvestController)obj).state352 = null;
    }

    public static double calcScalar140(Object obj) {
        double obj2 = ((LocalPlayer)obj).blockInteractionRange();
        return Math.min(4.5, obj2) - 0.2;
    }

    public static boolean evalCheck210(Object obj, Object obj2, Object obj3) {
        if (!evalCheck82(((Minecraft)obj2).level, obj3)) {
            Map avoidUntilMillis = ((GlowstoneHarvestController)obj).avoidUntilMillis;
            Long l = System.currentTimeMillis() + 120000L;
            avoidUntilMillis.put(obj3, l);
            return false;
        } else {
            int obj4 = ((GlowstoneHarvestController)obj).count881 + 1;
            ((GlowstoneHarvestController)obj).count881 = obj4;
            ClientLevel level = ((Minecraft)obj2).level;
            LocalPlayer player = ((Minecraft)obj2).player;
            double d = calcScalar140(((Minecraft)obj2).player);
            Object obj5 = GlowstoneHarvestController.Stand.resolveObject71(level, player, obj3, d);
            if (obj5 == null) {
                Map avoidUntilMillis2 = ((GlowstoneHarvestController)obj).avoidUntilMillis;
                Long l2 = System.currentTimeMillis() + 120000L;
                avoidUntilMillis2.put(obj3, l2);
                return false;
            } else {
                Object feetResult = GlowstoneHarvestController.Stand.feetImpl(obj5);
                boolean groundedResult = GlowstoneHarvestController.Stand.groundedImpl(obj5);
                execStep645(obj, obj3, feetResult, groundedResult);
                return true;
            }
        }
    }

    public static void execStep645(Object obj, Object obj2, Object obj3, boolean flag) {
        long obj4 = System.currentTimeMillis();
        List recentBroken = ((GlowstoneHarvestController)obj).recentBroken;
        Predicate pred = resolvePredicate49((BlockPos)obj2);
        if (recentBroken.removeIf(pred)) {
            int obj5 = ((GlowstoneHarvestController)obj).brokenCount - 1;
            int brokenCount = Math.max(0, obj5);
            ((GlowstoneHarvestController)obj).brokenCount = brokenCount;
            Map map = ((GlowstoneHarvestController)obj).table81;
            Integer i = 1;
            BiFunction biFunction = resolveBiFunction();
            Object obj6 = map.merge(obj2, i, biFunction);
            if ((Integer)obj6 >= 3) {
                Map avoidUntilMillis = ((GlowstoneHarvestController)obj).avoidUntilMillis;
                Long l = obj4 + 600000L;
                avoidUntilMillis.put(obj2, l);
                return;
            }
        }

        BlockPos targetPosition = ((BlockPos)obj2).immutable();
        ((GlowstoneHarvestController)obj).targetPosition = targetPosition;
        ((GlowstoneHarvestController)obj).state352 = obj3;
        ((GlowstoneHarvestController)obj).enabled272 = flag;
        MillisTimer.resetImpl(((GlowstoneHarvestController)obj).millisTimer18);
        MillisTimer.resetImpl(((GlowstoneHarvestController)obj).millisTimer19);
    }

    public static boolean evalCheck314(Object obj, Object obj2) {
        Object obj3 = obj2;

        for (Object obj4 : ((GlowstoneHarvestController)obj).recentBroken) {
            Vec3 obj5 = Vec3.atCenterOf((Vec3i)GlowstoneHarvestController.Broken.positionImpl((GlowstoneHarvestController.Broken)obj4));
            double x = ((Vec3)obj3).x;
            double x2 = obj5.x;
            double d = x - x2;
            double z = ((Vec3)obj3).z;
            double z2 = obj5.z;
            double d2 = z - z2;
            double d3 = Math.hypot(d, d2);
            int i = d3 != 6.0 ? (!Double.isNaN(d3) && !Double.isNaN(6.0) ? Double.compare(d3, 6.0) : 1) : 0;
            if (i <= 0) {
                double y = ((Vec3)obj3).y;
                double d4 = obj5.y + 1.0;
                int i2 = y != d4 ? (!Double.isNaN(y) && !Double.isNaN(d4) ? Double.compare(y, d4) : 1) : 0;
                if (i2 <= 0) {
                    return true;
                }
            }
        }

        return false;
    }

    public static Predicate<Long> makeReturn621(long l) {
        return (_p0) -> GlowstoneHarvestController.readValue1039(l, (Long)_p0);
    }

    public static Predicate<GlowstoneHarvestController.Broken> makeReturn622(long l) {
        return (_p0) -> GlowstoneHarvestController.readValue1040(l, (GlowstoneHarvestController.Broken)_p0);
    }

    public static Consumer<BlockPos> makeReturn623(GlowstoneHarvestController glowstoneHarvestController, List list) {
        return (_p0) -> { GlowstoneHarvestController.writeValue674(glowstoneHarvestController, list, (BlockPos)_p0); };
    }

    public static ToDoubleFunction makeReturn624(Vec3 vec) {
        return (_p0) -> GlowstoneHarvestController.readValue1041(vec, (BlockPos)_p0);
    }

    public static ToDoubleFunction makeReturn625(Vec3 vec) {
        return (_p0) -> GlowstoneHarvestController.readValue1042(vec, (List)_p0);
    }

    public static ToDoubleFunction makeReturn630(Vec3 vec) {
        return (_p0) -> GlowstoneHarvestController.readValue1043(vec, (BlockPos)_p0);
    }

    public static Predicate<GlowstoneHarvestController.Broken> makeReturn638(BlockPos pos) {
        return (_p0) -> GlowstoneHarvestController.readValue1044(pos, (GlowstoneHarvestController.Broken)_p0);
    }

    public static Consumer<BlockPos> makeReturn653(GlowstoneHarvestController glowstoneHarvestController, BlockPos pos, double d, long l) {
        return (_p0) -> { GlowstoneHarvestController.writeValue675(glowstoneHarvestController, pos, d, l, (BlockPos)_p0); };
    }

    public static Predicate<ItemEntity> makeReturn660(GlowstoneHarvestController glowstoneHarvestController) {
        return (_p0) -> GlowstoneHarvestController.readValue1045(glowstoneHarvestController, (ItemEntity)_p0);
    }

    public static ToDoubleFunction makeReturn666(Vec3 vec) {
        return (_p0) -> GlowstoneHarvestController.readValue1047(vec, (BlockPos)_p0);
    }

    public static boolean readValue1039(long l, Long l2) {
        return lmb_tick_0(l, l2);
    }

    public static boolean readValue1040(long l, GlowstoneHarvestController.Broken broken) {
        return lmb_tick_1(l, broken);
    }

    public static void writeValue674(GlowstoneHarvestController glowstoneHarvestController, List list, BlockPos pos) {
        glowstoneHarvestController.lmb_choose_0(list, pos);
    }

    public static double readValue1041(Vec3 vec, BlockPos pos) {
        return lmb_choose_1(vec, pos);
    }

    public static double readValue1042(Vec3 vec, List list) {
        return lmb_choose_2(vec, list);
    }

    public static double readValue1043(Vec3 vec, BlockPos pos) {
        return lmb_choose_4(vec, pos);
    }

    public static boolean readValue1044(BlockPos pos, GlowstoneHarvestController.Broken broken) {
        return lmb_select_0(pos, broken);
    }

    public static void writeValue675(GlowstoneHarvestController glowstoneHarvestController, BlockPos pos, double d, long l, BlockPos pos2) {
        glowstoneHarvestController.lmb_skip_around_0(pos, d, l, pos2);
    }

    public static boolean readValue1045(GlowstoneHarvestController glowstoneHarvestController, ItemEntity itemEntity) {
        return glowstoneHarvestController.lmb_drop_0(itemEntity);
    }

    public static double readValue1047(Vec3 vec, BlockPos pos) {
        return lmb_choose_3(vec, pos);
    }

    public record Broken(BlockPos position, long time) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public BlockPos position() {
            return (BlockPos)positionImpl(this);
        }

        public long time() {
            return timeImpl(this);
        }

        private static String buildText101(GlowstoneHarvestController.Broken broken) {
            return RecordSupport.toString(broken, GlowstoneHarvestController.Broken.class, "position;time", "1:position\n1:time");
        }

        private static int calcNum265(GlowstoneHarvestController.Broken broken) {
            return RecordSupport.hashCode(broken, GlowstoneHarvestController.Broken.class, "position;time", "1:position\n1:time");
        }

        private static boolean evalCheck481(GlowstoneHarvestController.Broken broken, Object obj) {
            return RecordSupport.equals(broken, obj, GlowstoneHarvestController.Broken.class, "position;time", "1:position\n1:time");
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck481((GlowstoneHarvestController.Broken)instance, other);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum265((GlowstoneHarvestController.Broken)instance);
        }

        public static Object positionImpl(Object instance) {
            return ((GlowstoneHarvestController.Broken)instance).position;
        }

        public static long timeImpl(Object instance) {
            return ((GlowstoneHarvestController.Broken)instance).time;
        }

        public static Object toStringImpl(Object instance) {
            return buildText101((GlowstoneHarvestController.Broken)instance);
        }
    }

    public record Plan(Vec3 destination, boolean standing, Vec3 look, String status) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public Vec3 destination() {
            return (Vec3)destinationImpl(this);
        }

        public boolean standing() {
            return standingImpl(this);
        }

        public Vec3 look() {
            return (Vec3)lookImpl(this);
        }

        public String status() {
            return (String)statusImpl(this);
        }

        private static String buildText74(GlowstoneHarvestController.Plan plan) {
            return RecordSupport.toString(
                plan, GlowstoneHarvestController.Plan.class, "destination;standing;look;status", "1:destination\n1:standing\n1:look\n1:status"
            );
        }

        private static int calcNum253(GlowstoneHarvestController.Plan plan) {
            return RecordSupport.hashCode(
                plan, GlowstoneHarvestController.Plan.class, "destination;standing;look;status", "1:destination\n1:standing\n1:look\n1:status"
            );
        }

        private static boolean evalCheck479(GlowstoneHarvestController.Plan plan, Object obj) {
            return RecordSupport.equals(
                plan, obj, GlowstoneHarvestController.Plan.class, "destination;standing;look;status", "1:destination\n1:standing\n1:look\n1:status"
            );
        }

        public static Object destinationImpl(Object instance) {
            return ((GlowstoneHarvestController.Plan)instance).destination;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck479((GlowstoneHarvestController.Plan)instance, other);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum253((GlowstoneHarvestController.Plan)instance);
        }

        public static Object lookImpl(Object instance) {
            return ((GlowstoneHarvestController.Plan)instance).look;
        }

        public static boolean standingImpl(Object instance) {
            return ((GlowstoneHarvestController.Plan)instance).standing;
        }

        public static Object statusImpl(Object instance) {
            return ((GlowstoneHarvestController.Plan)instance).status;
        }

        public static Object toStringImpl(Object instance) {
            return buildText74((GlowstoneHarvestController.Plan)instance);
        }

        public static Object resolveObject69(Object obj, Object obj2) {
            Vec3 obj3 = ((LocalPlayer)obj).position();
            return new GlowstoneHarvestController.Plan(obj3, false, (Vec3)null, (String)obj2);
        }
    }

    public record Stand(Vec3 feet, boolean grounded) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public Vec3 feet() {
            return (Vec3)feetImpl(this);
        }

        public boolean grounded() {
            return groundedImpl(this);
        }

        private static String buildText62(GlowstoneHarvestController.Stand stand) {
            return RecordSupport.toString(stand, GlowstoneHarvestController.Stand.class, "feet;grounded", "1:feet\n1:grounded");
        }

        private static int calcNum183(GlowstoneHarvestController.Stand stand) {
            return RecordSupport.hashCode(stand, GlowstoneHarvestController.Stand.class, "feet;grounded", "1:feet\n1:grounded");
        }

        private static boolean evalCheck558(GlowstoneHarvestController.Stand stand, Object obj) {
            return RecordSupport.equals(stand, obj, GlowstoneHarvestController.Stand.class, "feet;grounded", "1:feet\n1:grounded");
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck558((GlowstoneHarvestController.Stand)instance, other);
        }

        public static Object feetImpl(Object instance) {
            return ((GlowstoneHarvestController.Stand)instance).feet;
        }

        public static boolean groundedImpl(Object instance) {
            return ((GlowstoneHarvestController.Stand)instance).grounded;
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum183((GlowstoneHarvestController.Stand)instance);
        }

        public static Object toStringImpl(Object instance) {
            return buildText62((GlowstoneHarvestController.Stand)instance);
        }

        public static Object resolveObject71(Object obj, Object obj2, Object obj3, double d) {
            Object obj4 = obj;
            Object obj5 = obj2;
            Object obj6 = obj3;
            double d2 = d;
            double eyeHeight = ((LocalPlayer)obj2).getEyeHeight();
            Vec3 vec = Vec3.atCenterOf((Vec3i)obj3);
            Vec3 vec2 = ((LocalPlayer)obj2).position();
            GlowstoneHarvestController.Stand stand = null;
            double positiveInfinity = Double.POSITIVE_INFINITY;
            double[] doubles = new double[6];
            double d3 = ((BlockPos)obj3).getY() - 0.4;
            doubles[0] = d3;
            double d4 = ((BlockPos)obj3).getY() - 1.2;
            doubles[1] = d4;
            double d5 = ((BlockPos)obj3).getY() - 2.0;
            doubles[2] = d5;
            double d6 = ((BlockPos)obj3).getY() - 2.8;
            doubles[3] = d6;
            double d7 = ((BlockPos)obj3).getY() + 0.5;
            doubles[4] = d7;
            double d8 = ((BlockPos)obj3).getY() + 1.5;
            doubles[5] = d8;
            int length = Array.getLength(doubles);

            for (int i = 0; i < length; i++) {
                double obj7 = doubles[i];
                double[] doubles2 = new double[]{0.0, 1.0, 1.7, 2.4, 3.1};
                int length2 = Array.getLength(doubles2);

                for (int i2 = 0; i2 < length2; i2++) {
                    double obj8 = doubles2[i2];
                    int i3 = obj8 != 0.0 ? (!Double.isNaN(obj8) && !Double.isNaN(0.0) ? Double.compare(obj8, 0.0) : -1) : 0;
                    byte b;
                    if (i3 == 0) {
                        b = 1;
                    } else {
                        b = 12;
                    }

                    for (int i4 = 0; i4 < b; i4++) {
                        double obj9 = i4;
                        double pi = Math.PI;
                        double d9 = obj9 * pi * 2.0;
                        double d10 = b;
                        double d11 = d9 / d10;
                        double x = vec.x;
                        double d12 = Math.cos(d11) * obj8;
                        double d13 = x + d12;
                        double d14 = obj7 - eyeHeight;
                        double z = vec.z;
                        double d15 = Math.sin(d11) * obj8;
                        double d16 = z + d15;
                        Vec3 vec3 = new Vec3(d13, d14, d16);
                        double d17 = CollisionPathPlanner.calcScalar69(obj4, obj5, obj6, vec3, false, d2, vec2, positiveInfinity);
                        int i5 = d17 != positiveInfinity
                            ? (!Double.isNaN(d17) && !Double.isNaN(positiveInfinity) ? Double.compare(d17, positiveInfinity) : 1)
                            : 0;
                        if (i5 < 0) {
                            positiveInfinity = d17;
                            stand = new GlowstoneHarvestController.Stand(vec3, false);
                        }
                    }
                }
            }

            MutableBlockPos mutableBlockPos = new MutableBlockPos();

            for (int i6 = -5; i6 <= 2; i6++) {
                for (int i7 = -4; i7 <= 4; i7++) {
                    for (int i8 = -4; i8 <= 4; i8++) {
                        int obj10 = ((BlockPos)obj6).getX() + i7;
                        int i9 = ((BlockPos)obj6).getY() + i6;
                        int i10 = ((BlockPos)obj6).getZ() + i8;
                        mutableBlockPos.set(obj10, i9, i10);
                        if (!mutableBlockPos.equals(obj6)) {
                            VoxelShape collisionShape = ((ClientLevel)obj4)
                                .getBlockState(mutableBlockPos)
                                .getCollisionShape((BlockGetter)obj4, mutableBlockPos);
                            if (!collisionShape.isEmpty()) {
                                Axis y = Axis.Y;
                                double d18 = collisionShape.max(y);
                                int i11 = d18 != 0.5 ? (!Double.isNaN(d18) && !Double.isNaN(0.5) ? Double.compare(d18, 0.5) : 1) : 0;
                                if (i11 >= 0) {
                                    int obj11 = d18 != 1.0 ? (!Double.isNaN(d18) && !Double.isNaN(1.0) ? Double.compare(d18, 1.0) : -1) : 0;
                                    if (obj11 <= 0) {
                                        double obj12 = mutableBlockPos.getX() + 0.5;
                                        double d19 = mutableBlockPos.getY() + d18;
                                        double d20 = mutableBlockPos.getZ() + 0.5;
                                        Vec3 vec32 = new Vec3(obj12, d19, d20);
                                        double d21 = CollisionPathPlanner.calcScalar69(
                                            obj4, obj5, obj6, vec32, true, d2, vec2, positiveInfinity
                                        );
                                        int i12 = d21 != positiveInfinity
                                            ? (!Double.isNaN(d21) && !Double.isNaN(positiveInfinity) ? Double.compare(d21, positiveInfinity) : 1)
                                            : 0;
                                        if (i12 < 0) {
                                            positiveInfinity = d21;
                                            stand = new GlowstoneHarvestController.Stand(vec32, true);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            return stand;

        }
    }
}
