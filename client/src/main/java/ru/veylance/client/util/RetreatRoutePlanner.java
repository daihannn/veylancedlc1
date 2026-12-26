package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;

public final class RetreatRoutePlanner {
    private static final int SEARCH_COST_DISTANCE_FACTOR = 8;
    private static final double HISTORY_DISTANCE_FACTOR = 3.0;

    private RetreatRoutePlanner() {
    }

    public static RetreatRoutePlanner.Route plan(BlockPathfinder.Grid grid_arg, List history_arg, BlockPos start_arg, BlockPos dangerPosition_arg, double minimumDistance, int maxExpandedNodes) {
        Object grid = grid_arg;
        Object history = history_arg;
        Object start = start_arg;
        Object dangerPosition = dangerPosition_arg;
        Object obj = dangerPosition;
        double d = minimumDistance;
        Object guardResult = guardImpl(grid, dangerPosition);
        ArrayList list = new ArrayList();
        int i = (int)Math.ceil(minimumDistance * 3.0);
        int i2 = -1;
        double rangeResult = rangeImpl(start, dangerPosition);

        for (Object obj2 : (List)history) {
            BlockPos obj3 = (BlockPos)obj2;
            if (list.size() >= i) {
                break;
            }

            int x = obj3.getX();
            int y = obj3.getY();
            int z = obj3.getZ();
            if (BlockPathfinder.enter((BlockPathfinder.Grid)guardResult, x, y, z) == null) {
                break;
            }

            list.add(obj3);
            double rangeResult2 = rangeImpl(obj3, obj);
            int i3 = rangeResult2 != d ? (!Double.isNaN(rangeResult2) && !Double.isNaN(d) ? Double.compare(rangeResult2, d) : -1) : 0;
            if (i3 >= 0) {
                double pathLengthResult = pathLengthImpl(start, list);
                return (RetreatRoutePlanner.Route)(new RetreatRoutePlanner.Route(list, 0, pathLengthResult));
            }

            int obj4 = rangeResult2 != rangeResult
                ? (!Double.isNaN(rangeResult2) && !Double.isNaN(rangeResult) ? Double.compare(rangeResult2, rangeResult) : -1)
                : 0;
            if (obj4 > 0) {
                rangeResult = rangeResult2;
                i2 = list.size() - 1;
            }
        }

        int obj5 = i2 + 1;
        List list2 = list.subList(0, obj5);
        ArrayList list3 = new ArrayList(list2);
        boolean empty = list3.isEmpty();
        Object obj6;
        if (empty) {
            obj6 = start;
        } else {
            Object last = list3.getLast();
            obj6 = (BlockPos)last;
        }

        BlockPathfinder.Goal obj7 = BlockPathfinder.awayFrom((BlockPos)obj, d);
        int i4 = (int)Math.ceil(8.0 * d);
        BlockPathfinder.Path path = BlockPathfinder.findPath((BlockPathfinder.Grid)guardResult, (BlockPos)obj6, obj7, maxExpandedNodes, i4);
        if (path == null) {
            return null;
        }

        Object cellsResult = BlockPathfinder.Path.cellsImpl(path);
        list3.addAll((Collection)cellsResult);
        boolean empty2 = list3.isEmpty();
        RetreatRoutePlanner.Route route;
        if (empty2) {
            route = null;
        } else {
            int dugResult = BlockPathfinder.Path.dugImpl(path);
            double pathLengthResult2 = pathLengthImpl(start, list3);
            route = new RetreatRoutePlanner.Route(list3, dugResult, pathLengthResult2);
        }

        return (RetreatRoutePlanner.Route)(route);
        }

    public static double range(BlockPos from, BlockPos to) {
        return rangeImpl(from, to);
    }

    public static BlockPathfinder.Grid guard(BlockPathfinder.Grid grid, BlockPos protectedPosition) {
        return (BlockPathfinder.Grid)guardImpl(grid, protectedPosition);
    }

    public static Object guardImpl(Object grid, Object protectedPosition) {
        int x = ((BlockPos)protectedPosition).getX();
        int y = ((BlockPos)protectedPosition).getY();
        int z = ((BlockPos)protectedPosition).getZ();
        return new NavigationStartCellGrid(x, y, z, (BlockPathfinder.Grid)grid);
    }

    public static double rangeImpl(Object from, Object to) {
        return Math.sqrt(((BlockPos)from).distSqr((Vec3i)to));
    }

    public static double pathLengthImpl(Object start, Object cells) {
        Object obj = start;
        double d = 0.0;

        for (Object obj2 : (List)cells) {
            BlockPos obj3 = (BlockPos)obj2;
            double d2 = Math.sqrt(((BlockPos)obj).distSqr(obj3));
            d += d2;
            obj = obj3;
        }

        return d;
    }

    public record Route(List<BlockPos> cells, int dug, double length) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText51((RetreatRoutePlanner.Route)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum287((RetreatRoutePlanner.Route)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public List<BlockPos> cells() {
            return (List<BlockPos>)cellsImpl(this);
        }

        public int dug() {
            return dugImpl(this);
        }

        public double length() {
            return lengthImpl(this);
        }

        private static String buildText51(RetreatRoutePlanner.Route route) {
            return RecordSupport.toString(route, RetreatRoutePlanner.Route.class, "cells;dug;length", "1:cells\n1:dug\n1:length");
        }

        private static int calcNum287(RetreatRoutePlanner.Route route) {
            return RecordSupport.hashCode(route, RetreatRoutePlanner.Route.class, "cells;dug;length", "1:cells\n1:dug\n1:length");
        }

        private static boolean evalCheck475(RetreatRoutePlanner.Route route, Object obj) {
            return RecordSupport.equals(route, obj, RetreatRoutePlanner.Route.class, "cells;dug;length", "1:cells\n1:dug\n1:length");
        }

        public static Object cellsImpl(Object instance) {
            return ((RetreatRoutePlanner.Route)instance).cells;
        }

        public static int dugImpl(Object instance) {
            return ((RetreatRoutePlanner.Route)instance).dug;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck475((RetreatRoutePlanner.Route)instance, other);
        }

        public static double lengthImpl(Object instance) {
            return ((RetreatRoutePlanner.Route)instance).length;
        }

    }
}
