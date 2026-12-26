package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;

public final class BlockPathfinder {
    public static final int count845 = 0;
    public static final int count846 = 1;
    public static final int count847 = 2;
    public static final int count848 = 3;
    public static final int count849 = 4;
    public static final int count850 = 5;
    private static final double coord202 = 1.4;
    private static final double coord203 = 5.0;
    private static final int[][] NEIGHBORS;

    private BlockPathfinder() {
    }

    public static BlockPathfinder.Path findPath(BlockPathfinder.Grid grid_arg, BlockPos start_arg, BlockPathfinder.Goal goal_arg, int maxExpandedNodes, int maxCost) {
        Object grid = grid_arg;
        Object start = start_arg;
        Object goal = goal_arg;
        int x = ((BlockPos)start).getX();
        int y = ((BlockPos)start).getY();
        int z = ((BlockPos)start).getZ();
        if (((BlockPathfinder.Goal)goal).isReached(x, y, z)) {
            List obj = List.of();
            return (BlockPathfinder.Path)(new BlockPathfinder.Path(obj, 0, 0));
        }

        int obj2 = maxExpandedNodes / 4;
        Object obj3 = resolveObject450(grid, start, goal, obj2, maxCost, 1.4);
        if (obj3 == null) {
            int obj4 = maxExpandedNodes - obj2;
            obj3 = resolveObject450(grid, start, goal, obj4, maxCost, 5.0);
        }

        return (BlockPathfinder.Path)(obj3);
        }

    public static int[] enter(BlockPathfinder.Grid grid, int x, int y, int z) {
        return (int[])enterImpl(grid, x, y, z);
    }

    public static boolean opens_lava(BlockPathfinder.Grid grid_arg, int x, int y, int z) {
        Object grid = grid_arg;
        int i = x + 1;
        if (((BlockPathfinder.Grid)grid).kind(i, y, z) == 2) {
            return true;
        }

        int obj = x - 1;
        if (((BlockPathfinder.Grid)grid).kind(obj, y, z) == 2) {
            return true;
        }

        int obj2 = z + 1;
        if (((BlockPathfinder.Grid)grid).kind(x, y, obj2) == 2) {
            return true;
        }

        int obj3 = z - 1;
        if (((BlockPathfinder.Grid)grid).kind(x, y, obj3) == 2) {
            return true;
        }

        int obj4 = y + 1;
        return ((BlockPathfinder.Grid)grid).kind(x, obj4, z) == 2;
        }

    public static boolean near_hazard(BlockPathfinder.Grid grid, int x, int y, int z) {
        return near_hazardImpl(grid, x, y, z);
    }

    public static BlockPathfinder.Goal interactingWith(BlockPos position_arg) {
        Object position = position_arg;
        int x = ((BlockPos)position).getX();
        int y = ((BlockPos)position).getY();
        int z = ((BlockPos)position).getZ();
        return (BlockPathfinder.Goal)(new BlockInteractionGoal(x, z, y));
        }

    public static BlockPathfinder.Goal adjacentTo(BlockPos position_arg) {
        Object position = position_arg;
        int x = ((BlockPos)position).getX();
        int y = ((BlockPos)position).getY();
        int z = ((BlockPos)position).getZ();
        return (BlockPathfinder.Goal)(new AdjacentBlockGoal(y, x, z));
        }

    public static BlockPathfinder.Goal at(BlockPos var0_arg) {
        Object obj = var0_arg;
        int x = ((BlockPos)obj).getX();
        int y = ((BlockPos)obj).getY();
        int z = ((BlockPos)obj).getZ();
        return (BlockPathfinder.Goal)(new BlockPositionGoal(x, y, z));
        }

    public static BlockPathfinder.Goal awayFrom(BlockPos position_arg, double minimumDistance) {
        Object position = position_arg;
        double d = ((BlockPos)position).getX() + 0.5;
        double d2 = ((BlockPos)position).getY() + 0.5;
        double d3 = ((BlockPos)position).getZ() + 0.5;
        return (BlockPathfinder.Goal)(new MinimumDistanceGoal(minimumDistance, d, d2, d3));
        }

    public static BlockPathfinder.Goal layer(int centerX, int centerZ, int layerY, int radius) {
        return (BlockPathfinder.Goal)(new LayerAreaGoal(layerY, centerX, radius, centerZ));
        }

    private static int lmb_search_0(BlockPathfinder.Node var0_arg, BlockPathfinder.Node var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        double priority = ((BlockPathfinder.Node)obj).priority;
        double priority2 = ((BlockPathfinder.Node)obj2).priority;
        return Double.compare(priority, priority2);
        }

    private static Comparator<BlockPathfinder.Node> resolveComparator2() {
        return ((Comparator)((_p0, _p1) -> BlockPathfinder.readValue398((BlockPathfinder.Node)_p0, (BlockPathfinder.Node)_p1)));
    }

    public static Object enterImpl(Object grid, int x, int y, int z) {
        Object obj = grid;
        int i = x;
        int i2 = y;
        int i3 = z;
        int i4 = ((BlockPathfinder.Grid)grid).kind(x, y, z);
        int i5 = y + 1;
        int i6 = ((BlockPathfinder.Grid)grid).kind(x, i5, z);
        int i7 = 1;
        int i8 = 0;

        for (int i9 = 0; i9 < 2; i9++) {
            int obj2;
            if (i9 == 0) {
                obj2 = i4;
            } else {
                obj2 = i6;
            }

            if (obj2 != 0) {
                if (obj2 != 1) {
                    return null;
                }

                int obj3 = i2 + i9;
                int i10 = ((BlockPathfinder.Grid)obj).digCost(i, obj3, i3);
                i7 += i10;
                i8++;
            }
        }

        if (i6 == 1) {
            int obj4 = i2 + 2;
            if (((BlockPathfinder.Grid)obj).kind(i, obj4, i3) == 4) {
                return null;
            }
        }

        return !near_hazardImpl(obj, i, i2, i3) ? new int[]{i7, i8} : null;
    }

    public static boolean near_hazardImpl(Object grid, int x, int y, int z) {
        Object obj = grid;
        int i = x;
        int i2 = y;
        int i3 = z;

        for (int i4 = -1; i4 <= 2; i4++) {
            for (int i5 = -1; i5 <= 1; i5++) {
                for (int i6 = -1; i6 <= 1; i6++) {
                    int obj2 = i + i5;
                    int i7 = i2 + i4;
                    int i8 = i3 + i6;
                    if (((BlockPathfinder.Grid)obj).kind(obj2, i7, i8) == 2) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static Object resolveObject450(Object obj, Object obj2, Object obj3, int i, int i2, double d) {
        Object obj4 = obj;
        Object obj5 = obj3;
        int i3 = i;
        int i4 = i2;
        double d2 = d;
        HashMap map = new HashMap();
        Comparator comparator = resolveComparator2();
        PriorityQueue priorityQueue = new PriorityQueue(comparator);
        int x = ((BlockPos)obj2).getX();
        int y = ((BlockPos)obj2).getY();
        int z = ((BlockPos)obj2).getZ();
        BlockPathfinder.Node node = new BlockPathfinder.Node(x, y, z, (BlockPathfinder.Node)null, 0, 0);
        int x2 = node.x;
        int y2 = node.y;
        int z2 = node.z;
        double d3 = ((BlockPathfinder.Goal)obj3).estimateCost(x2, y2, z2);
        double priority = d * d3;
        node.priority = priority;
        int x3 = node.x;
        int y3 = node.y;
        int z3 = node.z;
        Long l = BlockPos.asLong(x3, y3, z3);
        map.put(l, node);
        priorityQueue.add(node);
        int i5 = 0;

        while (!priorityQueue.isEmpty() && i5 < i3) {
            Object obj6 = priorityQueue.poll();
            BlockPathfinder.Node node3 = (BlockPathfinder.Node)obj6;
            if (!node3.closed) {
                node3.closed = true;
                i5++;
                int x4 = node3.x;
                int y4 = node3.y;
                int z4 = node3.z;
                if (((BlockPathfinder.Goal)obj5).isReached(x4, y4, z4)) {
                    return BlockPathfinder.Node.resolveObject99(node3);
                }

                int[][] neighbors = NEIGHBORS;
                int length = Array.getLength(neighbors);

                for (int i6 = 0; i6 < length; i6++) {
                    Object obj7 = ((Object[])neighbors)[i6];
                    int x5 = node3.x;
                    int i7 = ((int[])obj7)[0];
                    int i8 = x5 + i7;
                    int y5 = node3.y;
                    int i9 = ((int[])obj7)[1];
                    int i10 = y5 + i9;
                    int z5 = node3.z;
                    int i11 = ((int[])obj7)[2];
                    int i12 = z5 + i11;
                    Object enterResult = enterImpl(obj4, i8, i10, i12);
                    if (enterResult != null) {
                        int cost = node3.cost;
                        int i13 = ((int[])enterResult)[0];
                        int i14 = cost + i13;
                        if (i14 <= i4) {
                            long obj8 = BlockPos.asLong(i8, i10, i12);
                            Long l2 = obj8;
                            Object obj9 = map.get(l2);
                            BlockPathfinder.Node node4 = (BlockPathfinder.Node)obj9;
                            if (node4 == null || !node4.closed && node4.cost > i14) {
                                int dug = node3.dug;
                                int i15 = ((int[])enterResult)[1];
                                int i16 = dug + i15;
                                BlockPathfinder.Node node2 = new BlockPathfinder.Node(i8, i10, i12, node3, i14, i16);
                                double d4 = i14;
                                double d5 = ((BlockPathfinder.Goal)obj5).estimateCost(i8, i10, i12);
                                double d6 = d2 * d5;
                                double priority2 = d4 + d6;
                                node2.priority = priority2;
                                Long l3 = obj8;
                                map.put(l3, node2);
                                priorityQueue.add(node2);
                            }
                        }
                    }
                }
            }
        }

        return null;

    }

    public static int readValue398(BlockPathfinder.Node node, BlockPathfinder.Node node2) {
        return lmb_search_0(node, node2);
    }

    static {
        int[][] neighbors = new int[6][];
        int[] ints = new int[]{1, 0, 0};
        ((Object[])neighbors)[0] = ints;
        int[] ints2 = new int[]{-1, 0, 0};
        ((Object[])neighbors)[1] = ints2;
        int[] ints3 = new int[]{0, 0, 1};
        ((Object[])neighbors)[2] = ints3;
        int[] ints4 = new int[]{0, 0, -1};
        ((Object[])neighbors)[3] = ints4;
        int[] ints5 = new int[]{0, 1, 0};
        ((Object[])neighbors)[4] = ints5;
        int[] ints6 = new int[]{0, -1, 0};
        ((Object[])neighbors)[5] = ints6;
        NEIGHBORS = neighbors;
    }

    public interface Goal {
        public boolean isReached(int i, int i2, int i3);

        public double estimateCost(int i, int i2, int i3);
    }

    public interface Grid {
        public int kind(int i, int i2, int i3);

        public int digCost(int i, int i2, int i3);
    }

    public static final class Node {
        public final int x;
        public final int y;
        public final int z;
        public final int cost;
        public final int dug;
        public final BlockPathfinder.Node parent;
        public double priority;
        public boolean closed;

        public Node(int i, int i2, int i3, BlockPathfinder.Node node, int i4, int i5) {
            this.x = i;
            this.y = i2;
            this.z = i3;
            this.parent = node;
            this.cost = i4;
            this.dug = i5;
        }

        public static Object resolveObject99(Object obj) {
            ArrayList obj2 = new ArrayList();

            for (Object obj3 = obj; ((BlockPathfinder.Node)obj3).parent != null; obj3 = ((BlockPathfinder.Node)obj3).parent) {
                int x = ((BlockPathfinder.Node)obj3).x;
                int y = ((BlockPathfinder.Node)obj3).y;
                int z = ((BlockPathfinder.Node)obj3).z;
                BlockPos blockPos = new BlockPos(x, y, z);
                obj2.add(blockPos);
            }

            Collections.reverse(obj2);
            int cost = ((BlockPathfinder.Node)obj).cost;
            int dug = ((BlockPathfinder.Node)obj).dug;
            return new BlockPathfinder.Path(obj2, cost, dug);
        }
    }

    public record Path(List<BlockPos> cells, int cost, int dug) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText36((BlockPathfinder.Path)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum295((BlockPathfinder.Path)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public List<BlockPos> cells() {
            return (List<BlockPos>)cellsImpl(this);
        }

        public int cost() {
            return costImpl(this);
        }

        public int dug() {
            return dugImpl(this);
        }

        private static String buildText36(BlockPathfinder.Path path) {
            return RecordSupport.toString(path, BlockPathfinder.Path.class, "cells;cost;dug", "1:cells\n1:cost\n1:dug");
        }

        private static int calcNum295(BlockPathfinder.Path path) {
            return RecordSupport.hashCode(path, BlockPathfinder.Path.class, "cells;cost;dug", "1:cells\n1:cost\n1:dug");
        }

        private static boolean evalCheck565(BlockPathfinder.Path path, Object obj) {
            return RecordSupport.equals(path, obj, BlockPathfinder.Path.class, "cells;cost;dug", "1:cells\n1:cost\n1:dug");
        }

        public static Object cellsImpl(Object instance) {
            return ((BlockPathfinder.Path)instance).cells;
        }

        public static int costImpl(Object instance) {
            return ((BlockPathfinder.Path)instance).cost;
        }

        public static int dugImpl(Object instance) {
            return ((BlockPathfinder.Path)instance).dug;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck565((BlockPathfinder.Path)instance, obj);
        }

    }

}
