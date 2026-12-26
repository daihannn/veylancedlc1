package ru.veylance.client.util;

import java.util.List;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class NavigationWorldQueries {
    private final Level level;
    private final MutableBlockPos mutablePosition;
    private static final double MAX_FLOOR_TOP = 1.000001;
    private static final double MIN_FLOOR_AREA = 0.25;
    private static final double TOP_FACE_TOLERANCE = 0.0625;

    public NavigationWorldQueries(Level level) {
        this.mutablePosition = new MutableBlockPos();
        this.level = level;
    }

    public Level level() {
        return (Level)levelImpl(this);
    }

    public boolean loaded(int x, int z) {
        return loadedImpl(this, x, z);
    }

    public boolean free(int x, int y, int z) {
        return freeImpl(this, x, y, z);
    }

    public boolean water(int x, int y, int z) {
        return waterImpl(this, x, y, z);
    }

    public boolean floor(int x, int y, int z) {
        return floorImpl(this, x, y, z);
    }

    public static double topArea(List boxes, double topY) {
        return topAreaImpl(boxes, topY);
    }

    public boolean standable(int x, int y, int z) {
        return standableImpl(this, x, y, z);
    }

    public static boolean floorImpl(Object instance, int x, int y, int z) {
        Object blockStateResult = blockStateImpl(instance, x, y, z);
        if (!isHazardImpl(blockStateResult)) {
            Block magmaBlock = Blocks.MAGMA_BLOCK;
            if (!((BlockState)blockStateResult).is(magmaBlock)) {
                Level level = ((NavigationWorldQueries)instance).level;
                MutableBlockPos mutablePosition = ((NavigationWorldQueries)instance).mutablePosition;
                VoxelShape collisionShape = ((BlockState)blockStateResult).getCollisionShape(level, mutablePosition);
                if (collisionShape.isEmpty()) {
                    return false;
                }

                Axis y2 = Axis.Y;
                double d = collisionShape.max(y2);
                int i = d != 0.5 ? (!Double.isNaN(d) && !Double.isNaN(0.5) ? Double.compare(d, 0.5) : -1) : 0;
                if (i < 0) {
                    return false;
                }

                int obj = d != 1.000001 ? (!Double.isNaN(d) && !Double.isNaN(1.000001) ? Double.compare(d, 1.000001) : 1) : 0;
                if (obj > 0) {
                    return false;
                }

                double topAreaResult = topAreaImpl(collisionShape.toAabbs(), d);
                int i2 = topAreaResult != 0.25 ? (!Double.isNaN(topAreaResult) && !Double.isNaN(0.25) ? Double.compare(topAreaResult, 0.25) : -1) : 0;
                return i2 >= 0;
            }
        }

        return false;
    }

    public static boolean freeImpl(Object instance, int x, int y, int z) {
        Object blockStateResult = blockStateImpl(instance, x, y, z);
        if (isHazardImpl(blockStateResult)) {
            return false;
        }

        FluidState fluidState = ((BlockState)blockStateResult).getFluidState();
        TagKey lava = FluidTags.LAVA;
        if (fluidState.is(lava)) {
            return false;
        }

        Level level = ((NavigationWorldQueries)instance).level;
        MutableBlockPos mutablePosition = ((NavigationWorldQueries)instance).mutablePosition;
        return ((BlockState)blockStateResult).getCollisionShape(level, mutablePosition).isEmpty();
    }

    public static Object levelImpl(Object instance) {
        return ((NavigationWorldQueries)instance).level;
    }

    public static boolean loadedImpl(Object instance, int x, int z) {
        return ((NavigationWorldQueries)instance).level.hasChunkAt(x, z);
    }

    public static boolean standableImpl(Object instance, int x, int y, int z) {
        if (freeImpl(instance, x, y, z)) {
            int obj = y + 1;
            if (freeImpl(instance, x, obj, z)) {
                int obj2 = y - 1;
                return floorImpl(instance, x, obj2, z) || waterImpl(instance, x, y, z);
            }
        }

        return false;
    }

    public static double topAreaImpl(Object boxes, double topY) {
        double obj = topY;
        double d = 0.0;

        for (Object obj2 : (List)boxes) {
            AABB obj3 = (AABB)obj2;
            double maxY = obj3.maxY;
            double d2 = obj - 0.0625;
            int i = maxY != d2 ? (!Double.isNaN(maxY) && !Double.isNaN(d2) ? Double.compare(maxY, d2) : -1) : 0;
            if (i >= 0) {
                double maxX = obj3.maxX;
                double minX = obj3.minX;
                double d3 = maxX - minX;
                double maxZ = obj3.maxZ;
                double minZ = obj3.minZ;
                double d4 = maxZ - minZ;
                double d5 = d3 * d4;
                d += d5;
            }
        }

        return d;
    }

    public static boolean waterImpl(Object instance, int x, int y, int z) {
        FluidState fluidState = ((BlockState)blockStateImpl(instance, x, y, z)).getFluidState();
        TagKey water = FluidTags.WATER;
        return fluidState.is(water);
    }

    public static Object blockStateImpl(Object instance, int x, int y, int z) {
        Level level = ((NavigationWorldQueries)instance).level;
        MutableBlockPos mutableBlockPos = ((NavigationWorldQueries)instance).mutablePosition.set(x, y, z);
        return level.getBlockState(mutableBlockPos);
    }

    public static boolean isHazardImpl(Object state) {
        Block fire = Blocks.FIRE;
        if (((BlockState)state).is(fire)) {
            return true;
        }

        Block soulFire = Blocks.SOUL_FIRE;
        if (((BlockState)state).is(soulFire)) {
            return true;
        }

        Block cactus = Blocks.CACTUS;
        if (((BlockState)state).is(cactus)) {
            return true;
        }

        Block sweetBerryBush = Blocks.SWEET_BERRY_BUSH;
        if (((BlockState)state).is(sweetBerryBush)) {
            return true;
        }

        Block powderSnow = Blocks.POWDER_SNOW;
        if (((BlockState)state).is(powderSnow)) {
            return true;
        }

        Block witherRose = Blocks.WITHER_ROSE;
        if (((BlockState)state).is(witherRose)) {
            return true;
        }

        Block lava = Blocks.LAVA;
        if (((BlockState)state).is(lava)) {
            return true;
        }

        TagKey campfires = BlockTags.CAMPFIRES;
        if (((BlockState)state).is(campfires)) {
            return true;
        }

        Block cobweb = Blocks.COBWEB;
        return ((BlockState)state).is(cobweb);
    }
}
