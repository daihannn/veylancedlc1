package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class CollisionPathPlanner {
    private static final int DEFAULT_NODE_BUDGET = 14000;
    private static final double CLEARANCE_SAMPLE_STEP = 0.35;
    private static final int[][] NEIGHBORS;
    private Object pathPoints;
    private int pathIndex;
    private Object pathTarget;
    private Object lastPosition;
    private int stalledTicks;
    private int replanCooldown;
    private int escapeTicks;
    private Object escapeTarget;
    private final boolean avoidHazards;
    private final int nodeBudget;

    public CollisionPathPlanner() {
        this(false);
    }

    public CollisionPathPlanner(boolean flag) {
        this(flag, 14000);
    }

    public CollisionPathPlanner(boolean flag, int i) {
        this.avoidHazards = flag;
        this.nodeBudget = i;
    }

    public void reset() {
        resetImpl(this);
    }

    public Vec3 aim(LocalPlayer player, Vec3 target) {
        return (Vec3)aimImpl(this, player, target);
    }

    public static boolean clear(LocalPlayer player_arg, Vec3 from_arg, Vec3 to_arg) {
        Object player = player_arg;
        Object from = from_arg;
        Object to = to_arg;
        return clearSweptImpl(player, from, to, false);
        }

    public static boolean clear(LocalPlayer player, Vec3 from, Vec3 to, boolean avoidHazards) {
        return clearSweptImpl(player, from, to, avoidHazards);
    }

    public static boolean containsHazard(Level level, AABB bounds) {
        return containsHazardImpl(level, bounds);
    }

    public static List path(LocalPlayer player_arg, Vec3 from_arg, Vec3 to_arg) {
        Object player = player_arg;
        Object from = from_arg;
        Object to = to_arg;
        return (List)(smoothedPathImpl(player, from, to, false));
        }

    public static List path(LocalPlayer player, Vec3 from, Vec3 to, boolean avoidHazards) {
        return (List)smoothedPathImpl(player, from, to, avoidHazards);
    }

    private static int lmb_plan_0(CollisionPathPlanner.Node var0_arg, CollisionPathPlanner.Node var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        double d = CollisionPathPlanner.Node.readF((CollisionPathPlanner.Node)obj);
        double d2 = CollisionPathPlanner.Node.readF((CollisionPathPlanner.Node)obj2);
        return Double.compare(d, d2);
        }

    private static Comparator<CollisionPathPlanner.Node> nodePriorityComparator() {
        return ((Comparator)((_p0, _p1) -> CollisionPathPlanner.readValue556((CollisionPathPlanner.Node)_p0, (CollisionPathPlanner.Node)_p1)));
    }

    public static Object aimImpl(Object instance, Object player, Object target) {
        Object obj = instance;
        Object obj2 = player;
        Object obj3 = target;
        Level level2 = ((LocalPlayer)player).level();
        Vec3 vec = ((LocalPlayer)player).position();
        observeProgressImpl(instance, vec);
        if (((CollisionPathPlanner)instance).replanCooldown > 0) {
            int replanCooldown = ((CollisionPathPlanner)instance).replanCooldown - 1;
            ((CollisionPathPlanner)instance).replanCooldown = replanCooldown;
        }

        if (((CollisionPathPlanner)instance).escapeTicks > 0) {
            int escapeTicks = ((CollisionPathPlanner)instance).escapeTicks - 1;
            ((CollisionPathPlanner)instance).escapeTicks = escapeTicks;
            if (((CollisionPathPlanner)instance).escapeTarget != null) {
                Object escapeTarget = ((CollisionPathPlanner)instance).escapeTarget;
                double d = vec.distanceToSqr((Vec3)escapeTarget);
                int i = d != 0.36 ? (!Double.isNaN(d) && !Double.isNaN(0.36) ? Double.compare(d, 0.36) : -1) : 0;
                if (i > 0) {
                    Object escapeTarget2 = ((CollisionPathPlanner)instance).escapeTarget;
                    boolean avoidHazards = ((CollisionPathPlanner)instance).avoidHazards;
                    if (clearSweptImpl(player, vec, escapeTarget2, avoidHazards)) {
                        return ((CollisionPathPlanner)instance).escapeTarget;
                    }
                }
            }

            ((CollisionPathPlanner)instance).escapeTicks = 0;
            ((CollisionPathPlanner)instance).pathPoints = null;
        } else if (((CollisionPathPlanner)instance).stalledTicks >= 12) {
            boolean avoidHazards2 = ((CollisionPathPlanner)instance).avoidHazards;
            Object escapeTarget3 = resolveObject167(player, vec, avoidHazards2);
            ((CollisionPathPlanner)instance).escapeTarget = escapeTarget3;
            ((CollisionPathPlanner)instance).stalledTicks = 0;
            ((CollisionPathPlanner)instance).pathPoints = null;
            if (((CollisionPathPlanner)instance).escapeTarget != null) {
                ((CollisionPathPlanner)instance).escapeTicks = 30;
                return ((CollisionPathPlanner)instance).escapeTarget;
            }
        }

        Vec3 obj4 = ((Vec3)target).subtract(vec);
        double d2 = obj4.length();
        int i2 = d2 != 24.0 ? (!Double.isNaN(d2) && !Double.isNaN(24.0) ? Double.compare(d2, 24.0) : -1) : 0;
        Object obj6;
        if (i2 > 0) {
            double obj5 = 24.0 / d2;
            Vec3 vec2 = obj4.scale(obj5);
            obj6 = vec.add(vec2);
        } else {
            obj6 = target;
        }

        boolean avoidHazards3 = ((CollisionPathPlanner)instance).avoidHazards;
        if (clearSweptImpl(player, vec, obj6, avoidHazards3) && ((CollisionPathPlanner)instance).stalledTicks < 12) {
            ((CollisionPathPlanner)instance).pathPoints = null;
            return target;
        }

        boolean obj8;
        label170: {
            if (((CollisionPathPlanner)instance).pathTarget != null) {
                double obj7 = ((Vec3)((CollisionPathPlanner)instance).pathTarget).distanceToSqr((Vec3)target);
                int i3 = obj7 != 4.0 ? (!Double.isNaN(obj7) && !Double.isNaN(4.0) ? Double.compare(obj7, 4.0) : -1) : 0;
                if (i3 <= 0) {
                    obj8 = false;
                    break label170;
                }
            }

            obj8 = true;
        }

        boolean obj10;
        label158: {
            if (((CollisionPathPlanner)instance).pathPoints != null) {
                int pathIndex = ((CollisionPathPlanner)instance).pathIndex;
                int i4 = ((List)((CollisionPathPlanner)instance).pathPoints).size();
                if (pathIndex < i4) {
                    Object pathPoints = ((CollisionPathPlanner)instance).pathPoints;
                    int pathIndex2 = ((CollisionPathPlanner)instance).pathIndex;
                    Object obj9 = ((List)pathPoints).get(pathIndex2);
                    Vec3 vec3 = (Vec3)obj9;
                    boolean avoidHazards4 = ((CollisionPathPlanner)instance).avoidHazards;
                    if (!clearSweptImpl(player, vec, vec3, avoidHazards4)) {
                        obj10 = true;
                        break label158;
                    }
                }
            }

            obj10 = false;
        }

        label152: {
            if (((CollisionPathPlanner)instance).pathPoints != null && !obj8 && !obj10) {
                int pathIndex3 = ((CollisionPathPlanner)instance).pathIndex;
                int i5 = ((List)((CollisionPathPlanner)instance).pathPoints).size();
                if (pathIndex3 < i5) {
                    break label152;
                }
            }

            if (((CollisionPathPlanner)instance).replanCooldown == 0) {
                Object pathPoints2 = resolveObject176(instance, player, level2, vec, target);
                ((CollisionPathPlanner)instance).pathPoints = pathPoints2;
                ((CollisionPathPlanner)instance).pathIndex = 0;
                ((CollisionPathPlanner)instance).pathTarget = target;
                ((CollisionPathPlanner)instance).stalledTicks = 0;
                ((CollisionPathPlanner)instance).replanCooldown = 5;
            }
        }

        if (((CollisionPathPlanner)instance).pathPoints != null && !((List)((CollisionPathPlanner)instance).pathPoints).isEmpty()) {
            while (true) {
                int pathIndex4 = ((CollisionPathPlanner)obj).pathIndex;
                int i6 = ((List)((CollisionPathPlanner)obj).pathPoints).size() - 1;
                if (pathIndex4 >= i6) {
                    break;
                }

                Object pathPoints3 = ((CollisionPathPlanner)obj).pathPoints;
                int pathIndex5 = ((CollisionPathPlanner)obj).pathIndex;
                Object obj11 = ((List)pathPoints3).get(pathIndex5);
                Vec3 vec4 = (Vec3)obj11;
                double d3 = vec.distanceToSqr(vec4);
                int i7 = d3 != 0.81 ? (!Double.isNaN(d3) && !Double.isNaN(0.81) ? Double.compare(d3, 0.81) : 1) : 0;
                if (i7 >= 0) {
                    break;
                }

                int pathIndex6 = ((CollisionPathPlanner)obj).pathIndex + 1;
                ((CollisionPathPlanner)obj).pathIndex = pathIndex6;
            }

            int pathIndex7 = ((CollisionPathPlanner)obj).pathIndex;
            int i8 = ((List)((CollisionPathPlanner)obj).pathPoints).size() - 1;

            while (true) {
                int pathIndex8 = ((CollisionPathPlanner)obj).pathIndex;
                if (i8 <= pathIndex8) {
                    break;
                }

                Object obj12 = ((List)((CollisionPathPlanner)obj).pathPoints).get(i8);
                Vec3 vec5 = (Vec3)obj12;
                double d4 = vec.distanceToSqr(vec5);
                int i9 = d4 != 400.0 ? (!Double.isNaN(d4) && !Double.isNaN(400.0) ? Double.compare(d4, 400.0) : -1) : 0;
                if (i9 <= 0) {
                    Object obj13 = ((List)((CollisionPathPlanner)obj).pathPoints).get(i8);
                    Vec3 vec6 = (Vec3)obj13;
                    boolean avoidHazards5 = ((CollisionPathPlanner)obj).avoidHazards;
                    if (clearSweptImpl(obj2, vec, vec6, avoidHazards5)) {
                        pathIndex7 = i8;
                        break;
                    }
                }

                i8--;
            }

            ((CollisionPathPlanner)obj).pathIndex = pathIndex7;
            int pathIndex9 = ((CollisionPathPlanner)obj).pathIndex;
            int i10 = ((List)((CollisionPathPlanner)obj).pathPoints).size() - 1;
            if (pathIndex9 == i10) {
                Object pathPoints4 = ((CollisionPathPlanner)obj).pathPoints;
                int pathIndex10 = ((CollisionPathPlanner)obj).pathIndex;
                Object obj14 = ((List)pathPoints4).get(pathIndex10);
                Vec3 vec7 = (Vec3)obj14;
                double d5 = vec.distanceToSqr(vec7);
                int i11 = d5 != 0.81 ? (!Double.isNaN(d5) && !Double.isNaN(0.81) ? Double.compare(d5, 0.81) : 1) : 0;
                if (i11 < 0) {
                    ((CollisionPathPlanner)obj).pathPoints = null;
                }
            }

            if (((CollisionPathPlanner)obj).pathPoints != null) {
                Object pathPoints5 = ((CollisionPathPlanner)obj).pathPoints;
                int pathIndex11 = ((CollisionPathPlanner)obj).pathIndex;
                Object obj15 = ((List)pathPoints5).get(pathIndex11);
                obj3 = (Vec3)obj15;
            }

            return obj3;
        } else {
            return target;
        }
    }

    public static boolean clearSweptImpl(Object player, Object from, Object to, boolean avoidHazards) {
        Object obj = player;
        boolean flag = avoidHazards;
        Vec3 vec = ((Vec3)to).subtract((Vec3)from);
        double d = vec.length();
        AABB boundingBox = ((LocalPlayer)player).getBoundingBox();
        Vec3 vec2 = ((LocalPlayer)player).position();
        Vec3 vec3 = ((Vec3)from).subtract(vec2);
        AABB box = boundingBox.move(vec3).deflate(0.02);
        int i = (int)Math.ceil(d / 0.35);
        int i2 = Math.max(1, i);

        for (int i3 = 1; i3 <= i2; i3++) {
            double obj2 = i3;
            double d2 = i2;
            double d3 = obj2 / d2;
            Vec3 vec4 = vec.scale(d3);
            AABB box2 = box.move(vec4);
            if (!((LocalPlayer)obj).level().noCollision((Entity)obj, box2)) {
                return false;
            }

            if (flag && containsHazardImpl(((LocalPlayer)obj).level(), box2)) {
                return false;
            }
        }

        return true;
    }

    public static Object smoothedPathImpl(Object player, Object from, Object to, boolean avoidHazards) {
        Object obj = player;
        boolean flag = avoidHazards;
        boolean clearSweptResult = clearSweptImpl(player, from, to, avoidHazards);
        Object obj2;
        if (clearSweptResult) {
            obj2 = List.of(from, to);
        } else {
            CollisionPathPlanner collisionPathPlanner = new CollisionPathPlanner(avoidHazards);
            Level level2 = ((LocalPlayer)player).level();
            obj2 = CollisionPathPlanner.Node.resolveObject125(collisionPathPlanner, player, level2, from, to, 150000);
        }

        if (obj2 != null && !((List)obj2).isEmpty()) {
            Object last = ((List)obj2).getLast();
            double d = ((Vec3)last).distanceToSqr((Vec3)to);
            int i = d != 0.25 ? (!Double.isNaN(d) && !Double.isNaN(0.25) ? Double.compare(d, 0.25) : -1) : 0;
            if (i <= 0) {
                ArrayList obj3 = new ArrayList();
                obj3.add(from);
                int i2 = 0;

                while (true) {
                    int obj4 = ((List)obj2).size() - 1;
                    if (i2 >= obj4) {
                        Object last2 = obj3.getLast();
                        double d2 = ((Vec3)last2).distanceToSqr((Vec3)to);
                        int i4 = d2 != 1.0E-4 ? (!Double.isNaN(d2) && !Double.isNaN(1.0E-4) ? Double.compare(d2, 1.0E-4) : -1) : 0;
                        if (i4 > 0) {
                            obj3.add(to);
                        }

                        return obj3;
                    }

                    int obj5 = i2 + 1;
                    int i3 = ((List)obj2).size() - 1;

                    while (true) {
                        int obj6 = i2 + 1;
                        if (i3 <= obj6) {
                            break;
                        }

                        Object last3 = obj3.getLast();
                        Vec3 vec = (Vec3)last3;
                        Object obj7 = ((List)obj2).get(i3);
                        Vec3 vec2 = (Vec3)obj7;
                        if (clearSweptImpl(obj, vec, vec2, flag)) {
                            obj5 = i3;
                            break;
                        }

                        i3--;
                    }

                    Object obj8 = ((List)obj2).get(obj5);
                    Vec3 vec3 = (Vec3)obj8;
                    obj3.add(vec3);
                    i2 = obj5;
                }
            }
        }

        return null;
    }

    public static void resetImpl(Object instance) {
        ((CollisionPathPlanner)instance).pathPoints = null;
        ((CollisionPathPlanner)instance).pathIndex = 0;
        ((CollisionPathPlanner)instance).pathTarget = null;
        ((CollisionPathPlanner)instance).lastPosition = null;
        ((CollisionPathPlanner)instance).escapeTicks = 0;
        ((CollisionPathPlanner)instance).replanCooldown = 0;
        ((CollisionPathPlanner)instance).stalledTicks = 0;
        ((CollisionPathPlanner)instance).escapeTarget = null;
    }

    public static boolean containsHazardImpl(Object level, Object bounds) {
        Object obj = level;
        AABB box = ((AABB)bounds).inflate(0.25);
        MutableBlockPos mutableBlockPos = new MutableBlockPos();
        int i = (int)Math.floor(box.maxX);
        int i2 = (int)Math.floor(box.maxY);
        int i3 = (int)Math.floor(box.maxZ);
        double d = Math.floor(box.minX);

        for (int i4 = (int)d; i4 <= i; i4++) {
            double obj2 = Math.floor(box.minY);

            for (int i5 = (int)obj2; i5 <= i2; i5++) {
                double obj3 = Math.floor(box.minZ);

                for (int i6 = (int)obj3; i6 <= i3; i6++) {
                    MutableBlockPos obj4 = mutableBlockPos.set(i4, i5, i6);
                    if (isHazardStateImpl(((Level)obj).getBlockState(obj4))) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static Comparator readValue1210() {
        return nodePriorityComparator();
    }

    public static int[][] readValue3() {
        return NEIGHBORS;
    }

    public static boolean readAvoidHazards(CollisionPathPlanner collisionPathPlanner) {
        return collisionPathPlanner.avoidHazards;
    }

    public static Object resolveObject167(Object obj, Object obj2, boolean flag) {
        Object obj3 = obj;
        Object obj4 = obj2;
        boolean flag2 = flag;

        for (int i = 6; i >= 2; i--) {
            double obj5 = i;
            Vec3 vec = ((Vec3)obj4).add(0.0, obj5, 0.0);
            if (clearSweptImpl(obj3, obj4, vec, flag2)) {
                return vec;
            }
        }

        return null;
    }

    public static Object resolveObject176(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        int nodeBudget = ((CollisionPathPlanner)obj).nodeBudget;
        return CollisionPathPlanner.Node.resolveObject125(obj, obj2, obj3, obj4, obj5, nodeBudget);
    }

    public static void observeProgressImpl(Object instance, Object position) {
        label25: {
            if (((CollisionPathPlanner)instance).lastPosition != null) {
                Object lastPosition = ((CollisionPathPlanner)instance).lastPosition;
                double d = ((Vec3)position).distanceToSqr((Vec3)lastPosition);
                int i = d != 4.0E-4 ? (!Double.isNaN(d) && !Double.isNaN(4.0E-4) ? Double.compare(d, 4.0E-4) : 1) : 0;
                if (i < 0) {
                    int stalledTicks = ((CollisionPathPlanner)instance).stalledTicks + 1;
                    ((CollisionPathPlanner)instance).stalledTicks = stalledTicks;
                    break label25;
                }
            }

            int obj = ((CollisionPathPlanner)instance).stalledTicks - 2;
            int stalledTicks2 = Math.max(0, obj);
            ((CollisionPathPlanner)instance).stalledTicks = stalledTicks2;
        }

        ((CollisionPathPlanner)instance).lastPosition = position;
    }

    public static boolean isHazardStateImpl(Object state) {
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

    public static Object createNeighborsImpl() {
        ArrayList obj = new ArrayList();

        for (int i = -1; i <= 1; i++) {
            for (int i2 = -1; i2 <= 1; i2++) {
                for (int i3 = -1; i3 <= 1; i3++) {
                    if (i != 0 || i2 != 0 || i3 != 0) {
                        int[] obj2 = new int[]{i, i2, i3};
                        obj.add(obj2);
                    }
                }
            }
        }

        int[][] obj3 = new int[0][];
        Object[] args = obj.toArray((Object[])obj3);
        return (int[][])args;
    }

    public static boolean evalCheck95(Object obj, Object obj2, Object obj3) {
        Pose standing = Pose.STANDING;
        EntityDimensions dimensions = ((LocalPlayer)obj2).getDimensions(standing);
        Vec3 vec = ((ItemEntity)obj3).position();
        AABB box = dimensions.makeBoundingBox(vec);
        AABB boundingBox = ((ItemEntity)obj3).getBoundingBox();
        if (containsHazard((Level)obj, boundingBox)) {
            return false;
        }

        AABB obj4 = box.deflate(0.01);
        return !((ClientLevel)obj).noCollision((Entity)obj2, obj4) ? false : !containsHazard((Level)obj, box);
    }

    public static Object resolveObject16(Object obj, Object obj2, Object obj3) {
        double x = ((Vec3)obj3).x;
        double d = -25.0;
        double z = ((Vec3)obj3).z;
        Vec3 vec3 = new Vec3(x, d, z);
        Level level2 = ((LocalPlayer)obj).level();
        BlockPos pos = BlockPos.containing((Position)obj3);
        if (!level2.hasChunkAt(pos)) {
            return vec3;
        }

        if (clear((LocalPlayer)obj, vec3, (Vec3)obj3)) {
            return vec3;
        }

        Object safeResult = WardenChestRoute.safeImpl(obj2);
        if (clear((LocalPlayer)obj, (Vec3)safeResult, (Vec3)obj3)) {
            return WardenChestRoute.safeImpl(obj2);
        }

        double x2 = ((Vec3)WardenChestRoute.safeImpl(obj2)).x;
        double d2 = -25.0;
        double z2 = ((Vec3)WardenChestRoute.safeImpl(obj2)).z;
        Object obj4 = new Vec3(x2, d2, z2);
        Level level3 = ((LocalPlayer)obj).level();
        Pose standing = Pose.STANDING;
        AABB box = ((LocalPlayer)obj).getDimensions(standing).makeBoundingBox((Vec3)obj4).deflate(0.02);
        if (!level3.noCollision((Entity)obj, box)) {
            obj4 = WardenChestRoute.safeImpl(obj2);
        }

        return obj4;
    }

    public static double calcScalar69(Object obj, Object obj2, Object obj3, Object obj4, boolean flag, double d, Object obj5, double d2) {
        boolean obj6 = flag;
        double eyeHeight = ((LocalPlayer)obj2).getEyeHeight();
        Vec3 vec = ((Vec3)obj4).add(0.0, eyeHeight, 0.0);
        Vec3 vec2 = InteractionPositionCandidates.closestPoint(new AABB((BlockPos)obj3).deflate(0.05), vec);
        double d3 = d - 0.35;
        double d4 = vec.distanceToSqr(vec2);
        double d5 = d3 * d3;
        int i = d4 != d5 ? (!Double.isNaN(d4) && !Double.isNaN(d5) ? Double.compare(d4, d5) : -1) : 0;
        if (i > 0) {
            return Double.POSITIVE_INFINITY;
        }

        Vec3 obj7 = Vec3.atCenterOf((Vec3i)obj3);
        double x = ((Vec3)obj4).x;
        double x2 = obj7.x;
        double d6 = x - x2;
        double z = ((Vec3)obj4).z;
        double z2 = obj7.z;
        double d7 = z - z2;
        double d8 = Math.hypot(d6, d7);
        double y = vec.y;
        double y2 = ((BlockPos)obj3).getY();
        int i2 = y != y2 ? (!Double.isNaN(y) && !Double.isNaN(y2) ? Double.compare(y, y2) : 1) : 0;
        boolean flag2 = i2 < 0;
        double d9 = ((Vec3)obj4).distanceTo((Vec3)obj5) * 0.15;
        double d10;
        if (flag2) {
            d10 = 0.0;
        } else {
            d10 = 3.0;
        }

        double obj8 = d9 + d10;
        double d11 = d8 * 1.2;
        double d12 = obj8 + d11;
        double d13;
        if (obj6) {
            d13 = 5.0;
        } else {
            d13 = 0.0;
        }

        double obj9 = d12 - d13;
        int i3 = obj9 != d2 ? (!Double.isNaN(obj9) && !Double.isNaN(d2) ? Double.compare(obj9, d2) : -1) : 0;
        if (i3 >= 0) {
            return Double.POSITIVE_INFINITY;
        }

        Pose standing = Pose.STANDING;
        AABB box = ((LocalPlayer)obj2).getDimensions(standing).makeBoundingBox((Vec3)obj4);
        AABB box2 = box.deflate(0.01);
        if (((ClientLevel)obj).noCollision((Entity)obj2, box2)
            && !containsHazard((Level)obj, box)
            && GlowstoneHarvestController.visible_pointImpl(obj, obj2, vec, obj3, d) != null) {
            AABB obj10 = box.inflate(1.5);
            if (containsHazard((Level)obj, obj10)) {
                obj9 += 4.0;
            }

            return obj9;
        } else {
            return Double.POSITIVE_INFINITY;
        }
    }

    public static int readValue556(CollisionPathPlanner.Node node, CollisionPathPlanner.Node node2) {
        return lmb_plan_0(node, node2);
    }

    static {
        Object neighbors = createNeighborsImpl();
        NEIGHBORS = (int[][])neighbors;
    }

    public record Node(long key, int x, int y, int z, double g, double f, CollisionPathPlanner.Node parent) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText25((CollisionPathPlanner.Node)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum209((CollisionPathPlanner.Node)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public long key() {
            return keyImpl(this);
        }

        public int x() {
            Object obj = this;
            return ((CollisionPathPlanner.Node)obj).x;
                }

        public int y() {
            Object obj = this;
            return ((CollisionPathPlanner.Node)obj).y;
                }

        public int z() {
            Object obj = this;
            return ((CollisionPathPlanner.Node)obj).z;
                }

        public double g() {
            Object obj = this;
            return ((CollisionPathPlanner.Node)obj).g;
                }

        public double f() {
            Object obj = this;
            return ((CollisionPathPlanner.Node)obj).f;
                }

        public CollisionPathPlanner.Node parent() {
            Object instance = this;
            return (CollisionPathPlanner.Node)(((CollisionPathPlanner.Node)instance).parent);
                }

        private static String buildText25(CollisionPathPlanner.Node node) {
            return RecordSupport.toString(node, CollisionPathPlanner.Node.class, "key;x;y;z;g;f;parent", "1:key\n1:x\n1:y\n1:z\n1:g\n1:f\n1:parent");
        }

        private static int calcNum209(CollisionPathPlanner.Node node) {
            return RecordSupport.hashCode(node, CollisionPathPlanner.Node.class, "key;x;y;z;g;f;parent", "1:key\n1:x\n1:y\n1:z\n1:g\n1:f\n1:parent");
        }

        private static boolean evalCheck566(CollisionPathPlanner.Node node, Object obj) {
            return RecordSupport.equals(node, obj, CollisionPathPlanner.Node.class, "key;x;y;z;g;f;parent", "1:key\n1:x\n1:y\n1:z\n1:g\n1:f\n1:parent");
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck566((CollisionPathPlanner.Node)instance, other);
        }

        public static long keyImpl(Object instance) {
            return ((CollisionPathPlanner.Node)instance).key;
        }

        public static double readF(CollisionPathPlanner.Node node) {
            return node.f;
        }

        public static Object resolveObject125(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, int i) {
            Object obj6 = obj;
            Object obj7 = obj3;
            int i2 = i;
            double x = ((Vec3)obj4).x;
            double d = ((Vec3)obj4).y + 0.1;
            double z = ((Vec3)obj4).z;
            BlockPos pos = BlockPos.containing(x, d, z);
            int x2 = pos.getX();
            int y = pos.getY();
            int z2 = pos.getZ();
            if (!evalCheck19(obj3, x2, y, z2)) {
                int x3 = pos.getX();
                int i3 = pos.getY() + 1;
                int z3 = pos.getZ();
                if (!evalCheck19(obj3, x3, i3, z3)) {
                    return null;
                }

                pos = pos.above();
            }

            BlockPos obj8 = BlockPos.containing((Position)obj5);
            Comparator comparator = CollisionPathPlanner.readValue1210();
            PriorityQueue priorityQueue = new PriorityQueue(comparator);
            HashMap map = new HashMap();
            long l = pos.asLong();
            int x4 = pos.getX();
            int y2 = pos.getY();
            int z4 = pos.getZ();
            int x5 = pos.getX();
            int y3 = pos.getY();
            int z5 = pos.getZ();
            double d2 = calcScalar65(x5, y3, z5, obj8);
            CollisionPathPlanner.Node node = new CollisionPathPlanner.Node(l, x4, y2, z4, 0.0, d2, (CollisionPathPlanner.Node)null);
            priorityQueue.add(node);
            Long key = node.key;
            Double d3 = 0.0;
            map.put(key, d3);
            CollisionPathPlanner.Node node3 = node;
            double f = node.f;
            int i4 = 0;

            while (!priorityQueue.isEmpty() && i4++ < i2) {
                Object obj9 = priorityQueue.poll();
                CollisionPathPlanner.Node node4 = (CollisionPathPlanner.Node)obj9;
                double g = node4.g;
                Long key2 = node4.key;
                Double maxValue = Double.MAX_VALUE;
                Object orDefault = map.getOrDefault(key2, maxValue);
                double d4 = (Double)orDefault;
                int i5 = g != d4 ? (!Double.isNaN(g) && !Double.isNaN(d4) ? Double.compare(g, d4) : -1) : 0;
                if (i5 <= 0) {
                    int x6 = node4.x;
                    int y4 = node4.y;
                    int z6 = node4.z;
                    double d5 = calcScalar65(x6, y4, z6, obj8);
                    int i6 = d5 != f ? (!Double.isNaN(d5) && !Double.isNaN(f) ? Double.compare(d5, f) : 1) : 0;
                    if (i6 < 0) {
                        f = d5;
                        node3 = node4;
                    }

                    int obj10 = d5 != 1.5 ? (!Double.isNaN(d5) && !Double.isNaN(1.5) ? Double.compare(d5, 1.5) : 1) : 0;
                    if (obj10 <= 0) {
                        node3 = node4;
                        break;
                    }

                    int[][] obj11 = CollisionPathPlanner.readValue3();
                    int length = Array.getLength(obj11);

                    for (int i7 = 0; i7 < length; i7++) {
                        Object obj12 = ((Object[])obj11)[i7];
                        int x7 = node4.x;
                        int i8 = ((int[])obj12)[0];
                        int i9 = x7 + i8;
                        int y5 = node4.y;
                        int i10 = ((int[])obj12)[1];
                        int i11 = y5 + i10;
                        int z7 = node4.z;
                        int i12 = ((int[])obj12)[2];
                        int i13 = z7 + i12;
                        BlockPos blockPos = new BlockPos(i9, i11, i13);
                        if (((Level)obj7).hasChunkAt(blockPos)) {
                            int obj13 = ((Level)obj7).getMinY() + 1;
                            if (i11 >= obj13) {
                                int obj14 = ((Level)obj7).getMaxY() - 2;
                                if (i11 <= obj14 && evalCheck19(obj7, i9, i11, i13)) {
                                    if (CollisionPathPlanner.readAvoidHazards((CollisionPathPlanner)obj6)) {
                                        if (runStep219(obj7, i9, i11, i13)) {
                                            continue;
                                        }

                                        int obj15 = i11 + 1;
                                        if (runStep219(obj7, i9, obj15, i13)) {
                                            continue;
                                        }
                                    }

                                    if (((int[])obj12)[0] != 0 && ((int[])obj12)[2] != 0) {
                                        int x8 = node4.x;
                                        int i14 = ((int[])obj12)[0];
                                        int i15 = x8 + i14;
                                        int y6 = node4.y;
                                        int z8 = node4.z;
                                        if (!evalCheck19(obj7, i15, y6, z8)) {
                                            continue;
                                        }

                                        int x9 = node4.x;
                                        int y7 = node4.y;
                                        int z9 = node4.z;
                                        int i16 = ((int[])obj12)[2];
                                        int i17 = z9 + i16;
                                        if (!evalCheck19(obj7, x9, y7, i17)) {
                                            continue;
                                        }
                                    }

                                    int obj16 = ((int[])obj12)[1];
                                    if (obj16 != 0 && (((int[])obj12)[0] != 0 || ((int[])obj12)[2] != 0)) {
                                        int x10 = node4.x;
                                        int z10 = node4.z;
                                        if (!evalCheck19(obj7, x10, i11, z10)) {
                                            continue;
                                        }

                                        int y8 = node4.y;
                                        if (!evalCheck19(obj7, i9, y8, i13)) {
                                            continue;
                                        }
                                    }

                                    int obj17 = ((int[])obj12)[0];
                                    int i18 = ((int[])obj12)[0];
                                    int i19 = obj17 * i18;
                                    int i20 = ((int[])obj12)[1];
                                    int i21 = ((int[])obj12)[1];
                                    int i22 = i20 * i21;
                                    int i23 = i19 + i22;
                                    int i24 = ((int[])obj12)[2];
                                    int i25 = ((int[])obj12)[2];
                                    int i26 = i24 * i25;
                                    double d6 = Math.sqrt(i23 + i26);
                                    double d7 = node4.g + d6;
                                    boolean flag = evalCheck214(obj7, i9, i11, i13);
                                    double d8;
                                    if (flag) {
                                        d8 = 0.6;
                                    } else {
                                        d8 = 0.0;
                                    }

                                    double obj18 = d7 + d8;
                                    double d9;
                                    if (CollisionPathPlanner.readAvoidHazards((CollisionPathPlanner)obj6)
                                        && evalCheck223(obj7, i9, i11, i13)) {
                                        d9 = 3.0;
                                    } else {
                                        d9 = 0.0;
                                    }

                                    double obj19 = obj18 + d9;
                                    long l2 = BlockPos.asLong(i9, i11, i13);
                                    Long l3 = l2;
                                    Double maxValue2 = Double.MAX_VALUE;
                                    Object orDefault2 = map.getOrDefault(l3, maxValue2);
                                    double d10 = (Double)orDefault2;
                                    int i27 = obj19 != d10
                                        ? (!Double.isNaN(obj19) && !Double.isNaN(d10) ? Double.compare(obj19, d10) : -1)
                                        : 0;
                                    if (i27 < 0) {
                                        Long obj20 = l2;
                                        Double d11 = obj19;
                                        map.put(obj20, d11);
                                        double d12 = calcScalar65(i9, i11, i13, obj8) * 1.3;
                                        double d13 = obj19 + d12;
                                        CollisionPathPlanner.Node node2 = new CollisionPathPlanner.Node(
                                            l2, i9, i11, i13, obj19, d13, node4
                                        );
                                        priorityQueue.add(node2);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (node3 == node) {
                return null;
            }

            ArrayList obj21 = new ArrayList();

            while (node3 != null) {
                double obj22 = node3.x + 0.5;
                double d14 = node3.y + 0.05;
                double d15 = node3.z + 0.5;
                Vec3 vec3 = new Vec3(obj22, d14, d15);
                obj21.add(vec3);
                node3 = node3.parent;
            }

            Collections.reverse(obj21);
            int i28 = f != 1.5 ? (!Double.isNaN(f) && !Double.isNaN(1.5) ? Double.compare(f, 1.5) : 1) : 0;
            if (i28 <= 0) {
                obj21.add(obj5);
            }

            return obj21;

        }

        public static boolean evalCheck19(Object obj, int i, int i2, int i3) {
            if (!evalCheck176(obj, i, i2, i3)) {
                return false;
            }

            int obj2 = i2 + 1;
            if (!evalCheck176(obj, i, obj2, i3)) {
                return false;
            }

            int obj3 = i2 - 1;
            return !evalCheck143(obj, i, obj3, i3);
        }

        public static double calcScalar65(int i, int i2, int i3, Object obj) {
            int x = ((BlockPos)obj).getX();
            double d = i - x;
            int y = ((BlockPos)obj).getY();
            double d2 = i2 - y;
            int z = ((BlockPos)obj).getZ();
            double d3 = i3 - z;
            double d4 = d * d;
            double d5 = d2 * d2;
            double d6 = d4 + d5;
            double d7 = d3 * d3;
            return Math.sqrt(d6 + d7);
        }

        public static boolean evalCheck214(Object obj, int i, int i2, int i3) {
            int obj2 = i + 1;
            if (!evalCheck176(obj, obj2, i2, i3)) {
                return true;
            }

            int obj3 = i - 1;
            if (!evalCheck176(obj, obj3, i2, i3)) {
                return true;
            }

            int obj4 = i3 + 1;
            if (!evalCheck176(obj, i, i2, obj4)) {
                return true;
            }

            int obj5 = i3 - 1;
            if (!evalCheck176(obj, i, i2, obj5)) {
                return true;
            }

            int obj6 = i2 + 2;
            if (!evalCheck176(obj, i, obj6, i3)) {
                return true;
            }

            int obj7 = i2 - 1;
            return !evalCheck176(obj, i, obj7, i3);
        }

        public static boolean evalCheck223(Object obj, int i, int i2, int i3) {
            Object obj2 = obj;
            int i4 = i;
            int i5 = i2;
            int i6 = i3;
            int i7 = 0;

            while (true) {
                if (i7 > 1) {
                    int obj7 = i5 + 2;
                    if (runStep219(obj2, i4, obj7, i6)) {
                        return true;
                    }

                    int obj8 = i5 - 1;
                    return runStep219(obj2, i4, obj8, i6);
                }

                int obj3 = i4 + 1;
                int i8 = i5 + i7;
                if (runStep219(obj2, obj3, i8, i6)) {
                    break;
                }

                int obj4 = i4 - 1;
                int i9 = i5 + i7;
                if (runStep219(obj2, obj4, i9, i6)) {
                    break;
                }

                int obj5 = i5 + i7;
                int i10 = i6 + 1;
                if (runStep219(obj2, i4, obj5, i10)) {
                    break;
                }

                int obj6 = i5 + i7;
                int i11 = i6 - 1;
                if (runStep219(obj2, i4, obj6, i11)) {
                    break;
                }

                i7++;
            }

            return true;
        }

        public static boolean runStep219(Object obj, int i, int i2, int i3) {
            BlockPos blockPos = new BlockPos(i, i2, i3);
            return CollisionPathPlanner.isHazardStateImpl(((Level)obj).getBlockState(blockPos));
        }

        public static boolean evalCheck143(Object obj, int i, int i2, int i3) {
            BlockPos blockPos = new BlockPos(i, i2, i3);
            VoxelShape collisionShape = ((Level)obj).getBlockState(blockPos).getCollisionShape((BlockGetter)obj, blockPos);
            if (collisionShape.isEmpty()) {
                return false;
            }

            Axis y = Axis.Y;
            double d = collisionShape.max(y);
            int i4 = d != 1.0 ? (!Double.isNaN(d) && !Double.isNaN(1.0) ? Double.compare(d, 1.0) : -1) : 0;
            return i4 > 0;
        }

        public static boolean evalCheck176(Object obj, int i, int i2, int i3) {
            BlockPos blockPos = new BlockPos(i, i2, i3);
            BlockState blockState = ((Level)obj).getBlockState(blockPos);
            if (!blockState.getCollisionShape((BlockGetter)obj, blockPos).isEmpty()) {
                return false;
            }

            FluidState fluidState = blockState.getFluidState();
            TagKey lava = FluidTags.LAVA;
            return !fluidState.is(lava);
        }
    }

}
