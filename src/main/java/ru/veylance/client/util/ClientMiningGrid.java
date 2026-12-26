package ru.veylance.client.util;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public final class ClientMiningGrid implements BlockPathfinder.Grid {
    private static final long AVOID_DURATION_MILLIS = 120000L;
    private final Map avoidUntilMillis;
    private final Long2IntOpenHashMap kindCache;
    private final MutableBlockPos cursor;
    private Object level;

    public ClientMiningGrid() {
        this.avoidUntilMillis = new HashMap();
        this.kindCache = new Long2IntOpenHashMap();
        this.cursor = new MutableBlockPos();
    }

    public ClientMiningGrid bind(ClientLevel level) {
        return (ClientMiningGrid)bindImpl(this, level);
    }

    public void avoid(BlockPos position) {
        avoidImpl(this, position);
    }

    public ClientMiningGrid fresh() {
        return (ClientMiningGrid)freshImpl(this);
    }

    public void clear() {
        clearImpl(this);
    }

    @Override
    public int kind(int x, int y, int z) {
        return cachedKindImpl(this, x, y, z);
    }

    @Override
    public int digCost(int x, int y, int z) {
        Object instance = this;
        ((ClientMiningGrid)instance).cursor.set(x, y, z);
        Object level = ((ClientMiningGrid)instance).level;
        MutableBlockPos cursor = ((ClientMiningGrid)instance).cursor;
        BlockState blockState = ((ClientLevel)level).getBlockState(cursor);
        Object level2 = ((ClientMiningGrid)instance).level;
        MutableBlockPos cursor2 = ((ClientMiningGrid)instance).cursor;
        int i = AncientMiningRules.hardnessDigCost(blockState.getDestroySpeed((BlockGetter)level2, cursor2));
        return Math.max(1, i);
        }

    public int kind(BlockPos position) {
        return kindAtImpl(this, position);
    }

    public boolean open(BlockPos position) {
        return openImpl(this, position);
    }

    public static boolean hazard(BlockState state) {
        return hazardImpl(state);
    }

    private static boolean lmb_bind_0(long nowMillis, Long deadlineMillis_arg) {
        Object deadlineMillis = deadlineMillis_arg;
        int i = Long.compare((Long)deadlineMillis, nowMillis);
        return i <= 0;
        }

    private static Predicate<Long> expiredAvoidancePredicate(long nowMillis) {
        return makeReturn42(nowMillis);
    }

    public static void avoidImpl(Object instance, Object position) {
        Map avoidUntilMillis = ((ClientMiningGrid)instance).avoidUntilMillis;
        Long l = ((BlockPos)position).asLong();
        Long l2 = System.currentTimeMillis() + 120000L;
        avoidUntilMillis.put(l, l2);
        Long2IntOpenHashMap kindCache = ((ClientMiningGrid)instance).kindCache;
        long l3 = ((BlockPos)position).asLong();
        kindCache.remove(l3);
    }

    public static Object bindImpl(Object instance, Object obj) {
        ((ClientMiningGrid)instance).kindCache.clear();
        Object level = ((ClientMiningGrid)instance).level;
        if (obj != level) {
            ((ClientMiningGrid)instance).level = obj;
            ((ClientMiningGrid)instance).avoidUntilMillis.clear();
        }

        long obj2 = System.currentTimeMillis();
        Collection col = ((ClientMiningGrid)instance).avoidUntilMillis.values();
        Predicate pred = expiredAvoidancePredicate(obj2);
        col.removeIf(pred);
        return instance;
    }

    public static void clearImpl(Object instance) {
        ((ClientMiningGrid)instance).avoidUntilMillis.clear();
        ((ClientMiningGrid)instance).kindCache.clear();
        ((ClientMiningGrid)instance).level = null;
    }

    public static Object freshImpl(Object instance) {
        ((ClientMiningGrid)instance).kindCache.clear();
        return instance;
    }

    public static boolean hazardImpl(Object state) {
        Fluid type = ((BlockState)state).getFluidState().getType();
        FlowingFluid lava = Fluids.LAVA;
        if (type.isSame(lava)) {
            return true;
        }

        Block fire = Blocks.FIRE;
        if (((BlockState)state).is(fire)) {
            return true;
        }

        Block soulFire = Blocks.SOUL_FIRE;
        if (((BlockState)state).is(soulFire)) {
            return true;
        }

        TagKey fire2 = BlockTags.FIRE;
        return ((BlockState)state).is(fire2);
    }

    public static int cachedKindImpl(Object instance, int x, int y, int z) {
        long obj = BlockPos.asLong(x, y, z);
        if (((ClientMiningGrid)instance).kindCache.containsKey(obj)) {
            return ((ClientMiningGrid)instance).kindCache.get(obj);
        }

        int classifyCellResult = classifyCellImpl(instance, x, y, z);
        ((ClientMiningGrid)instance).kindCache.put(obj, classifyCellResult);
        return classifyCellResult;
    }

    public static int kindAtImpl(Object instance, Object position) {
        int x = ((BlockPos)position).getX();
        int y = ((BlockPos)position).getY();
        int z = ((BlockPos)position).getZ();
        return cachedKindImpl(instance, x, y, z);
    }

    public static boolean openImpl(Object instance, Object position) {
        if (kindAtImpl(instance, position) != 0) {
            return false;
        }

        int x = ((BlockPos)position).getX();
        int i = ((BlockPos)position).getY() + 1;
        int z = ((BlockPos)position).getZ();
        return cachedKindImpl(instance, x, i, z) == 0;
    }

    public static int classifyCellImpl(Object instance, int x, int y, int z) {
        Object level = ((ClientMiningGrid)instance).level;
        int i = x >> 4;
        int i2 = z >> 4;
        if (!((ClientLevel)level).hasChunk(i, i2)) {
            return 5;
        }

        int minY = ((ClientLevel)((ClientMiningGrid)instance).level).getMinY();
        if (y >= minY) {
            int maxY = ((ClientLevel)((ClientMiningGrid)instance).level).getMaxY();
            if (y <= maxY) {
                ((ClientMiningGrid)instance).cursor.set(x, y, z);
                Object level2 = ((ClientMiningGrid)instance).level;
                MutableBlockPos cursor = ((ClientMiningGrid)instance).cursor;
                BlockState blockState = ((ClientLevel)level2).getBlockState(cursor);
                if (hazardImpl(blockState)) {
                    return 2;
                }

                Block netherPortal = Blocks.NETHER_PORTAL;
                if (blockState.is(netherPortal)) {
                    return 3;
                }

                Object level3 = ((ClientMiningGrid)instance).level;
                MutableBlockPos cursor2 = ((ClientMiningGrid)instance).cursor;
                if (blockState.getCollisionShape((BlockGetter)level3, cursor2).isEmpty()) {
                    return 0;
                }

                Map avoidUntilMillis = ((ClientMiningGrid)instance).avoidUntilMillis;
                Long l = ((ClientMiningGrid)instance).cursor.asLong();
                if (!avoidUntilMillis.containsKey(l) && !blockState.hasBlockEntity()) {
                    Block ancientDebris = Blocks.ANCIENT_DEBRIS;
                    if (!blockState.is(ancientDebris)) {
                        boolean obj = blockState.getBlock() instanceof FallingBlock;
                        if (obj) {
                            return 4;
                        }

                        Object level4 = ((ClientMiningGrid)instance).level;
                        MutableBlockPos cursor3 = ((ClientMiningGrid)instance).cursor;
                        int i3 = AncientMiningRules.hardnessDigCost(blockState.getDestroySpeed((BlockGetter)level4, cursor3));
                        byte b;
                        if (i3 < 0) {
                            b = 3;
                        } else {
                            b = 1;
                        }

                        return b;
                    }
                }

                return 3;
            }
        }

        return 3;
    }

    public static Predicate<Long> makeReturn42(long l) {
        return (_p0) -> ClientMiningGrid.readValue237(l, (Long)_p0);
    }

    public static boolean readValue237(long l, Long l2) {
        return lmb_bind_0(l, l2);
    }

}
