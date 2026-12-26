package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class DebrisHarvestController {
    private static final long stamp240 = 300000L;
    private static final long stamp241 = 30000L;
    private static final long stamp242 = 90000L;
    private static final long stamp243 = 15000L;
    private static final double coord200 = 48.0;
    private static final double coord201 = 32.0;
    private static final int count840 = 2;
    private static final int count841 = 5000;
    private static final int count842 = 400;
    private static final int count843 = 3000;
    private static final int count844 = 250;
    private final Map avoidUntilMillis;
    private final Set ignoredDropIds;
    private final MillisTimer miningTimer;
    private final MillisTimer pickupTimer;
    private Object miningTarget;
    private Object pickupTarget;
    private int pickupEntityId;
    private int minedCount;
    private boolean missingPickaxe;

    public DebrisHarvestController() {
        this.avoidUntilMillis = new HashMap();
        this.ignoredDropIds = new HashSet();
        this.miningTimer = new MillisTimer();
        this.pickupTimer = new MillisTimer();
        this.pickupEntityId = -1;
    }

    public void reset(Minecraft minecraft, MiningPathFollower follower, BlockMiningController miner) {
        resetImpl(this, minecraft, follower, miner);
    }

    public void release(Minecraft minecraft, MiningPathFollower follower, BlockMiningController miner) {
        releaseImpl(this, minecraft, follower, miner);
    }

    public int mined() {
        return minedImpl(this);
    }

    public void reset_counter() {
        reset_counterImpl(this);
    }

    public BlockPos target() {
        return (BlockPos)targetImpl(this);
    }

    public boolean busy() {
        return busyImpl(this);
    }

    public boolean lacks_pickaxe() {
        return lacks_pickaxeImpl(this);
    }

    public boolean digging(Minecraft minecraft, BlockMiningController miner) {
        return diggingImpl(this, minecraft, miner);
    }

    public MiningPathFollower.Step tick(
        Minecraft minecraft, AncientDebrisIndex index, ClientMiningGrid grid, MiningPathFollower follower, BlockMiningController miner, double maxSpeed
    ) {
        return (MiningPathFollower.Step)tickImpl(this, minecraft, index, grid, follower, miner, maxSpeed);
    }

    private boolean lmb_drop_0(ItemEntity entity_arg) {
        Object instance = this;
        Object entity = entity_arg;
        if (!AncientMiningRules.isDebrisOrScrap(((ItemEntity)entity).getItem())) {
            return false;
        }

        Set ignoredDropIds = ((DebrisHarvestController)instance).ignoredDropIds;
        Integer id = ((ItemEntity)entity).getId();
        return !ignoredDropIds.contains(id);
        }

    private static double lmb_choose_1(Vec3 position_arg, BlockPos candidate_arg) {
        Object position = position_arg;
        Object candidate = candidate_arg;
        Vec3 vec = Vec3.atCenterOf((Vec3i)candidate);
        return ((Vec3)position).distanceToSqr(vec);
        }

    private void lmb_choose_0(Vec3 position_arg, List candidates_arg, BlockPos candidate_arg) {
        Object instance = this;
        Object position = position_arg;
        Object candidates = candidates_arg;
        Object candidate = candidate_arg;
        if (!((DebrisHarvestController)instance).avoidUntilMillis.containsKey(candidate)) {
            Vec3 obj = Vec3.atCenterOf((Vec3i)candidate);
            double d = ((Vec3)position).distanceToSqr(obj);
            int i = d != 2304.0 ? (!Double.isNaN(d) && !Double.isNaN(2304.0) ? Double.compare(d, 2304.0) : 1) : 0;
            if (i <= 0) {
                ((List)candidates).add(candidate);
            }
        }
        }

    private static boolean lmb_tick_0(long nowMillis, Long deadlineMillis_arg) {
        Object deadlineMillis = deadlineMillis_arg;
        int i = Long.compare((Long)deadlineMillis, nowMillis);
        return i <= 0;
        }

    private static Predicate<Long> expiredTargetPredicate(long nowMillis) {
        return makeReturn388(nowMillis);
    }

    private static Consumer<BlockPos> candidateCollector(DebrisHarvestController instance, Vec3 position, List candidates) {
        return makeReturn389(instance, position, candidates);
    }

    private static ToDoubleFunction candidateDistanceFunction(Vec3 position) {
        return makeReturn390(position);
    }

    private static Predicate<ItemEntity> collectibleDropPredicate(DebrisHarvestController instance) {
        return makeReturn391(instance);
    }

    public static boolean busyImpl(Object instance) {
        return ((DebrisHarvestController)instance).miningTarget != null || ((DebrisHarvestController)instance).pickupTarget != null;
    }

    public static boolean diggingImpl(Object instance, Object minecraft, Object miner) {
        if (((DebrisHarvestController)instance).miningTarget == null) {
            return false;
        }

        Object miningTarget = ((DebrisHarvestController)instance).miningTarget;
        Object breakingResult = BlockMiningController.breakingImpl(miner);
        return !((BlockPos)miningTarget).equals(breakingResult) ? false : BlockMiningController.diggingImpl(miner, minecraft);
    }

    public static boolean lacks_pickaxeImpl(Object instance) {
        return ((DebrisHarvestController)instance).missingPickaxe;
    }

    public static int minedImpl(Object instance) {
        return ((DebrisHarvestController)instance).minedCount;
    }

    public static void releaseImpl(Object instance, Object minecraft, Object follower, Object miner) {
        if (((DebrisHarvestController)instance).miningTarget != null) {
            Object miningTarget = ((DebrisHarvestController)instance).miningTarget;
            Object breakingResult = BlockMiningController.breakingImpl(miner);
            if (((BlockPos)miningTarget).equals(breakingResult)) {
                BlockMiningController.abortImpl(miner, minecraft);
            }
        }

        if (((DebrisHarvestController)instance).miningTarget != null || ((DebrisHarvestController)instance).pickupTarget != null) {
            MiningPathFollower.stopImpl(follower, minecraft, miner);
        }

        ((DebrisHarvestController)instance).miningTarget = null;
        ((DebrisHarvestController)instance).pickupTarget = null;
        ((DebrisHarvestController)instance).missingPickaxe = false;
    }

    public static void resetImpl(Object instance, Object minecraft, Object follower, Object miner) {
        releaseImpl(instance, minecraft, follower, miner);
        ((DebrisHarvestController)instance).avoidUntilMillis.clear();
        ((DebrisHarvestController)instance).ignoredDropIds.clear();
        ((DebrisHarvestController)instance).pickupEntityId = -1;
        ((DebrisHarvestController)instance).pickupTarget = null;
    }

    public static void reset_counterImpl(Object instance) {
        ((DebrisHarvestController)instance).minedCount = 0;
    }

    public static Object targetImpl(Object instance) {
        return ((DebrisHarvestController)instance).miningTarget;
    }

    public static Object tickImpl(Object instance, Object minecraft, Object index, Object grid, Object follower, Object miner, double maxSpeed) {
        LocalPlayer player = ((Minecraft)minecraft).player;
        ClientLevel level = ((Minecraft)minecraft).level;
        long l = System.currentTimeMillis();
        Collection col = ((DebrisHarvestController)instance).avoidUntilMillis.values();
        Predicate pred = expiredTargetPredicate(l);
        col.removeIf(pred);
        ((DebrisHarvestController)instance).missingPickaxe = false;
        if (((DebrisHarvestController)instance).miningTarget != null) {
            Object miningTarget = ((DebrisHarvestController)instance).miningTarget;
            BlockState blockState = level.getBlockState((BlockPos)miningTarget);
            Block ancientDebris = Blocks.ANCIENT_DEBRIS;
            if (!blockState.is(ancientDebris)) {
                Object miningTarget2 = ((DebrisHarvestController)instance).miningTarget;
                Object breakingResult = BlockMiningController.breakingImpl(miner);
                if (((BlockPos)miningTarget2).equals(breakingResult)) {
                    int minedCount = ((DebrisHarvestController)instance).minedCount + 1;
                    ((DebrisHarvestController)instance).minedCount = minedCount;
                }

                Object miningTarget3 = ((DebrisHarvestController)instance).miningTarget;
                AncientDebrisIndex.forgetImpl(index, miningTarget3);
                MiningPathFollower.stopImpl(follower, minecraft, miner);
                ((DebrisHarvestController)instance).miningTarget = null;
            }
        }

        if (!diggingImpl(instance, minecraft, miner)) {
            Object collectDropStepResult = collectDropStepImpl(instance, minecraft, grid, follower, miner, maxSpeed, l);
            if (collectDropStepResult != null) {
                return collectDropStepResult;
            }
        }

        if (((DebrisHarvestController)instance).miningTarget == null) {
            Object chooseTargetResult = chooseTargetImpl(instance, minecraft, index, grid, follower);
            DebrisHarvestController.Search none = DebrisHarvestController.Search.none;
            if (chooseTargetResult == none) {
                return null;
            }

            DebrisHarvestController.Search later = DebrisHarvestController.Search.later;
            if (chooseTargetResult == later) {
                return MiningPathFollower.Step.hold(player, "Ищу путь к обломкам");
            }
        }

        if (MillisTimer.hasElapsedImpl(((DebrisHarvestController)instance).miningTimer, 90000L)) {
            Object miningTarget4 = ((DebrisHarvestController)instance).miningTarget;
            avoidTargetImpl(instance, minecraft, follower, miner, miningTarget4, 300000L);
            return MiningPathFollower.Step.hold(player, "Обломок не добывается, беру другой");
        }

        BlockPos obj = MiningPathFollower.feet(player);
        if (!MiningPathFollower.activeImpl(follower)) {
            BlockPathfinder.Goal obj2 = BlockPathfinder.interactingWith((BlockPos)((DebrisHarvestController)instance).miningTarget);
            int x = obj.getX();
            int y = obj.getY();
            int z = obj.getZ();
            if (obj2.isReached(x, y, z)) {
                return mineTargetStepImpl(instance, minecraft, grid, follower, miner, obj);
            }
        }

        if (!MiningPathFollower.activeImpl(follower)) {
            Object freshResult = ClientMiningGrid.freshImpl(grid);
            BlockPathfinder.Goal goal = BlockPathfinder.interactingWith((BlockPos)((DebrisHarvestController)instance).miningTarget);
            BlockPathfinder.Path path = BlockPathfinder.findPath((BlockPathfinder.Grid)freshResult, obj, goal, 5000, 400);
            if (path == null) {
                Object miningTarget5 = ((DebrisHarvestController)instance).miningTarget;
                avoidTargetImpl(instance, minecraft, follower, miner, miningTarget5, 30000L);
                return MiningPathFollower.Step.hold(player, "Не добраться до обломка, беру другой");
            }

            Object cellsResult = BlockPathfinder.Path.cellsImpl(path);
            MiningPathFollower.followImpl(follower, player, cellsResult);
        }

        Object tickResult = MiningPathFollower.tickImpl(follower, minecraft, grid, miner, maxSpeed);
        Object stateResult = MiningPathFollower.stateImpl(follower);
        MiningPathFollower.State failed = MiningPathFollower.State.failed;
        if (stateResult == failed) {
            Object failureResult = MiningPathFollower.failureImpl(follower);
            Object miningTarget6 = ((DebrisHarvestController)instance).miningTarget;
            avoidTargetImpl(instance, minecraft, follower, miner, miningTarget6, 30000L);
            String str = (failureResult + ", беру другой обломок");
            return MiningPathFollower.Step.hold(player, str);
        }

        if (tickResult == null) {
            return MiningPathFollower.Step.hold(player, "Добрался до обломка");
        }

        Object destinationResult = MiningPathFollower.Step.destinationImpl(tickResult);
        double speedResult = MiningPathFollower.Step.speedImpl(tickResult);
        boolean standingResult = MiningPathFollower.Step.standingImpl(tickResult);
        Object lookResult = MiningPathFollower.Step.lookImpl(tickResult);
        boolean flag = ((String)MiningPathFollower.Step.statusImpl(tickResult)).equals("Копаю");
        String str2;
        if (flag) {
            str2 = "Прокапываюсь к обломку";
        } else {
            str2 = "Иду к обломку";
        }

        return new MiningPathFollower.Step((Vec3)destinationResult, speedResult, standingResult, (Vec3)lookResult, str2);
    }

    public static void avoidTargetImpl(Object instance, Object minecraft, Object follower, Object miner, Object position, long durationMillis) {
        Object breakingResult = BlockMiningController.breakingImpl(miner);
        if (((BlockPos)position).equals(breakingResult)) {
            BlockMiningController.abortImpl(miner, minecraft);
        }

        MiningPathFollower.stopImpl(follower, minecraft, miner);
        Map avoidUntilMillis = ((DebrisHarvestController)instance).avoidUntilMillis;
        Long l = System.currentTimeMillis() + durationMillis;
        avoidUntilMillis.put(position, l);
        Object miningTarget = ((DebrisHarvestController)instance).miningTarget;
        if (((BlockPos)position).equals(miningTarget)) {
            ((DebrisHarvestController)instance).miningTarget = null;
        }
    }

    public static Object collectDropStepImpl(Object instance, Object minecraft, Object grid, Object follower, Object miner, double maxSpeed, long nowMillis) {
        LocalPlayer player = ((Minecraft)minecraft).player;
        ClientLevel level = ((Minecraft)minecraft).level;
        Object findPickupDropResult = findPickupDropImpl(instance, level, player);
        if (findPickupDropResult == null) {
            if (((DebrisHarvestController)instance).pickupTarget != null) {
                MiningPathFollower.stopImpl(follower, minecraft, miner);
                ((DebrisHarvestController)instance).pickupTarget = null;
            }

            return null;
        } else {
            label39: {
                BlockPos pickupTarget = ((ItemEntity)findPickupDropResult).blockPosition();
                Object pickupTarget2 = ((DebrisHarvestController)instance).pickupTarget;
                if (pickupTarget.equals(pickupTarget2)) {
                    if (MiningPathFollower.activeImpl(follower)) {
                        break label39;
                    }

                    Object stateResult = MiningPathFollower.stateImpl(follower);
                    MiningPathFollower.State arrived = MiningPathFollower.State.arrived;
                    if (stateResult == arrived) {
                        break label39;
                    }
                }

                Object freshResult = ClientMiningGrid.freshImpl(grid);
                BlockPos pos = MiningPathFollower.feet(player);
                BlockPathfinder.Goal goal = BlockPathfinder.at(pickupTarget);
                BlockPathfinder.Path path = BlockPathfinder.findPath((BlockPathfinder.Grid)freshResult, pos, goal, 3000, 250);
                if (path == null) {
                    Set ignoredDropIds = ((DebrisHarvestController)instance).ignoredDropIds;
                    Integer id = ((ItemEntity)findPickupDropResult).getId();
                    ignoredDropIds.add(id);
                    ((DebrisHarvestController)instance).pickupEntityId = -1;
                    ((DebrisHarvestController)instance).pickupTarget = null;
                    return null;
                }

                Object cellsResult = BlockPathfinder.Path.cellsImpl(path);
                MiningPathFollower.followImpl(follower, player, cellsResult);
                ((DebrisHarvestController)instance).pickupTarget = pickupTarget;
            }

            Object tickResult = MiningPathFollower.tickImpl(follower, minecraft, grid, miner, maxSpeed);
            Object stateResult2 = MiningPathFollower.stateImpl(follower);
            MiningPathFollower.State failed = MiningPathFollower.State.failed;
            if (stateResult2 == failed) {
                Set ignoredDropIds2 = ((DebrisHarvestController)instance).ignoredDropIds;
                Integer id2 = ((ItemEntity)findPickupDropResult).getId();
                ignoredDropIds2.add(id2);
                ((DebrisHarvestController)instance).pickupEntityId = -1;
                ((DebrisHarvestController)instance).pickupTarget = null;
                return MiningPathFollower.Step.hold(player, "Не достать выпавший обломок");
            } else if (tickResult == null) {
                Vec3 obj = ((ItemEntity)findPickupDropResult).position();
                return new MiningPathFollower.Step(obj, 0.6, false, (Vec3)null, "Подбираю обломок");
            } else {
                Object destinationResult = MiningPathFollower.Step.destinationImpl(tickResult);
                double speedResult = MiningPathFollower.Step.speedImpl(tickResult);
                boolean standingResult = MiningPathFollower.Step.standingImpl(tickResult);
                Object lookResult = MiningPathFollower.Step.lookImpl(tickResult);
                return new MiningPathFollower.Step((Vec3)destinationResult, speedResult, standingResult, (Vec3)lookResult, "Подбираю обломок");
            }
        }
    }

    public static Object mineTargetStepImpl(Object instance, Object minecraft, Object grid, Object follower, Object miner, Object feet) {
        LocalPlayer obj;
        label63: {
            obj = ((Minecraft)minecraft).player;
            ClientLevel level = ((Minecraft)minecraft).level;
            Object miningTarget = ((DebrisHarvestController)instance).miningTarget;
            Vec3 vec = BlockMiningController.aim_point(level, obj, (BlockPos)miningTarget);
            Object miningTarget2 = ((DebrisHarvestController)instance).miningTarget;
            if (vec == null) {
                ClientLevel level2 = ((Minecraft)minecraft).level;
                Object miningTarget3 = ((DebrisHarvestController)instance).miningTarget;
                BlockPos pos = BlockMiningController.first_in_way(level2, obj, (BlockPos)miningTarget3);
                Object miningTarget4 = ((DebrisHarvestController)instance).miningTarget;
                if (pos.equals(miningTarget4) || ClientMiningGrid.kindAtImpl(grid, pos) != 1) {
                    break label63;
                }

                int x = pos.getX();
                int y = pos.getY();
                int z = pos.getZ();
                if (BlockPathfinder.opens_lava((BlockPathfinder.Grid)grid, x, y, z)) {
                    break label63;
                }

                miningTarget2 = pos;
                vec = Vec3.atCenterOf(pos);
            }

            boolean obj2;
            boolean flag;
            label48: {
                obj2 = MiningPathFollower.at(obj.position(), (BlockPos)feet);
                BlockPos pos2 = ((BlockPos)feet).below();
                if (ClientMiningGrid.kindAtImpl(grid, pos2) != 0) {
                    BlockPos obj3 = ((BlockPos)feet).below();
                    if (ClientMiningGrid.kindAtImpl(grid, obj3) != 2) {
                        flag = true;
                        break label48;
                    }
                }

                flag = false;
            }

            if (obj2) {
                Object tickResult = BlockMiningController.tickImpl(miner, minecraft, miningTarget2);
                BlockMiningController.Result no_tool = BlockMiningController.Result.no_tool;
                if (tickResult == no_tool) {
                    ((DebrisHarvestController)instance).missingPickaxe = true;
                    return MiningPathFollower.Step.hold(obj, "Нет кирки для обломков");
                }
            }

            Vec3 obj4 = MiningPathFollower.center((BlockPos)feet);
            boolean flag2 = obj2 && flag;
            Object miningTarget5 = ((DebrisHarvestController)instance).miningTarget;
            boolean flag3 = ((BlockPos)miningTarget2).equals(miningTarget5);
            String str;
            if (flag3) {
                if (obj2 && flag) {
                    str = "Добываю обломок стоя";
                } else {
                    str = "Добываю обломок";
                }
            } else {
                str = "Расчищаю обзор на обломок";
            }

            return new MiningPathFollower.Step(obj4, 0.6, flag2, vec, str);
        }

        Object miningTarget6 = ((DebrisHarvestController)instance).miningTarget;
        avoidTargetImpl(instance, minecraft, follower, miner, miningTarget6, 30000L);
        return MiningPathFollower.Step.hold(obj, "Обломок не видно, беру другой");
    }

    public static Object chooseTargetImpl(Object instance, Object minecraft, Object index, Object grid, Object follower) {
        Object obj = instance;
        Object obj2 = grid;
        LocalPlayer player = ((Minecraft)minecraft).player;
        Vec3 eyePosition = player.getEyePosition();
        ArrayList list = new ArrayList();
        ClientLevel level = ((Minecraft)minecraft).level;
        Consumer consumer = candidateCollector((DebrisHarvestController)instance, eyePosition, list);
        AncientDebrisIndex.each_realImpl(index, level, consumer);
        if (list.isEmpty()) {
            return DebrisHarvestController.Search.none;
        }

        Comparator obj3 = Comparator.comparingDouble(candidateDistanceFunction(eyePosition));
        list.sort(obj3);
        BlockPos pos = MiningPathFollower.feet(player);
        int i = 0;

        for (Object obj4 : list) {
            BlockPos obj5 = (BlockPos)obj4;
            if (!isSafeToMineImpl(obj2, obj5)) {
                Map avoidUntilMillis = ((DebrisHarvestController)obj).avoidUntilMillis;
                Long l = System.currentTimeMillis() + 300000L;
                avoidUntilMillis.put(obj5, l);
            } else {
                if (i >= 2) {
                    return DebrisHarvestController.Search.later;
                }

                i++;
                Object freshResult = ClientMiningGrid.freshImpl(obj2);
                BlockPathfinder.Goal goal = BlockPathfinder.interactingWith(obj5);
                BlockPathfinder.Path path = BlockPathfinder.findPath((BlockPathfinder.Grid)freshResult, pos, goal, 5000, 400);
                if (path != null) {
                    BlockPos miningTarget = obj5.immutable();
                    ((DebrisHarvestController)obj).miningTarget = miningTarget;
                    MillisTimer.resetImpl(((DebrisHarvestController)obj).miningTimer);
                    if (!((List)BlockPathfinder.Path.cellsImpl(path)).isEmpty()) {
                        Object cellsResult = BlockPathfinder.Path.cellsImpl(path);
                        MiningPathFollower.followImpl(follower, player, cellsResult);
                    }

                    return DebrisHarvestController.Search.found;
                }

                Map avoidUntilMillis2 = ((DebrisHarvestController)obj).avoidUntilMillis;
                Long l2 = System.currentTimeMillis() + 30000L;
                avoidUntilMillis2.put(obj5, l2);
            }
        }

        return DebrisHarvestController.Search.none;
    }

    public static boolean isSafeToMineImpl(Object grid, Object position) {
        int x = ((BlockPos)position).getX();
        int y = ((BlockPos)position).getY();
        int z = ((BlockPos)position).getZ();
        boolean flag = BlockPathfinder.opens_lava((BlockPathfinder.Grid)grid, x, y, z);
        return !flag;
    }

    public static Object findPickupDropImpl(Object instance, Object level, Object player) {
        Object obj = level;
        Object obj2 = player;
        if (((DebrisHarvestController)instance).pickupEntityId >= 0) {
            int pickupEntityId = ((DebrisHarvestController)instance).pickupEntityId;
            Entity entity = ((ClientLevel)level).getEntity(pickupEntityId);
            boolean flag = entity instanceof ItemEntity;
            if (flag) {
                ItemEntity obj3 = (ItemEntity)entity;
                if (obj3.isAlive()
                    && !MillisTimer.hasElapsedImpl(((DebrisHarvestController)instance).pickupTimer, 15000L)
                    && isDropHazardFreeImpl(level, obj3)) {
                    return obj3;
                }
            }

            if (entity != null && entity.isAlive()) {
                Set ignoredDropIds = ((DebrisHarvestController)instance).ignoredDropIds;
                Integer pickupEntityId2 = ((DebrisHarvestController)instance).pickupEntityId;
                ignoredDropIds.add(pickupEntityId2);
            }

            ((DebrisHarvestController)instance).pickupEntityId = -1;
        }

        AABB obj4 = ((LocalPlayer)player).getBoundingBox().inflate(1.0, 0.5, 1.0);
        ItemEntity itemEntity = null;
        double positiveInfinity = Double.POSITIVE_INFINITY;
        Class<ItemEntity> clazz = ItemEntity.class;
        AABB box = ((LocalPlayer)player).getBoundingBox().inflate(32.0);
        Predicate pred = collectibleDropPredicate((DebrisHarvestController)instance);

        for (Object obj5 : ((ClientLevel)level).getEntitiesOfClass(clazz, box, pred)) {
            ItemEntity obj6 = (ItemEntity)obj5;
            if (!obj6.getBoundingBox().intersects(obj4) && isDropHazardFreeImpl(obj, obj6)) {
                double obj7 = obj6.distanceToSqr((Entity)obj2);
                int i = obj7 != positiveInfinity
                    ? (!Double.isNaN(obj7) && !Double.isNaN(positiveInfinity) ? Double.compare(obj7, positiveInfinity) : 1)
                    : 0;
                if (i < 0) {
                    positiveInfinity = obj7;
                    itemEntity = obj6;
                }
            }
        }

        if (itemEntity != null) {
            int id = itemEntity.getId();
            ((DebrisHarvestController)instance).pickupEntityId = id;
            MillisTimer.resetImpl(((DebrisHarvestController)instance).pickupTimer);
        }

        return itemEntity;
    }

    public static boolean isDropHazardFreeImpl(Object level, Object entity) {
        AABB boundingBox = ((ItemEntity)entity).getBoundingBox();
        boolean flag = CollisionPathPlanner.containsHazard((Level)level, boundingBox);
        return !flag;
    }

    public static Predicate<Long> makeReturn388(long l) {
        return (_p0) -> DebrisHarvestController.readValue748(l, (Long)_p0);
    }

    public static Consumer<BlockPos> makeReturn389(DebrisHarvestController debrisHarvestController, Vec3 vec, List list) {
        return (_p0) -> { DebrisHarvestController.writeValue489(debrisHarvestController, vec, list, (BlockPos)_p0); };
    }

    public static ToDoubleFunction makeReturn390(Vec3 vec) {
        return (_p0) -> DebrisHarvestController.readValue749(vec, (BlockPos)_p0);
    }

    public static Predicate<ItemEntity> makeReturn391(DebrisHarvestController debrisHarvestController) {
        return (_p0) -> DebrisHarvestController.readValue750(debrisHarvestController, (ItemEntity)_p0);
    }

    public static boolean readValue748(long l, Long l2) {
        return lmb_tick_0(l, l2);
    }

    public static void writeValue489(DebrisHarvestController debrisHarvestController, Vec3 vec, List list, BlockPos pos) {
        debrisHarvestController.lmb_choose_0(vec, list, pos);
    }

    public static double readValue749(Vec3 vec, BlockPos pos) {
        return lmb_choose_1(vec, pos);
    }

    public static boolean readValue750(DebrisHarvestController debrisHarvestController, ItemEntity itemEntity) {
        return debrisHarvestController.lmb_drop_0(itemEntity);
    }

    public enum Search {
        found,
        none,
        later;

        public static Object resolveObject455(Object obj) {
            Enum obj2 = Enum.valueOf(DebrisHarvestController.Search.class, (String)obj);
            return (DebrisHarvestController.Search)obj2;
        }

        public static Object resolveObject36() {
            return (DebrisHarvestController.Search[])values().clone();
        }

        public static Object resolveObject168() {
            DebrisHarvestController.Search[] obj = new DebrisHarvestController.Search[3];
            DebrisHarvestController.Search found2 = found;
            obj[0] = found2;
            DebrisHarvestController.Search none2 = none;
            obj[1] = none2;
            DebrisHarvestController.Search later2 = later;
            obj[2] = later2;
            return obj;
        }
    }
}
