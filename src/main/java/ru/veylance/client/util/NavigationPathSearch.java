package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public final class NavigationPathSearch {
    private static final int[][] NEIGHBOR_OFFSETS;
    private static final int MAX_NODES = 160000;
    private final NavigationWorldQueries world;
    private final NavigationCostModel costModel;
    private final int goalX;
    private final int goalY;
    private final int goalZ;
    private final boolean ignoreGoalY;
    private final double goalRadius;
    private final int maxFall;
    private final boolean allowParkour;
    private final Map nodesByPosition;
    private final PriorityQueue openNodes;
    private NavigationPathSearch.Node bestPartialNode;
    private Object reachedNode;
    private float bestHeuristic;
    private boolean done;

    public NavigationPathSearch(
        NavigationWorldQueries world,
        NavigationCostModel costModel,
        BlockPos start,
        int goalX,
        int goalY,
        int goalZ,
        boolean ignoreGoalY,
        double goalRadius,
        int maxFall,
        boolean allowParkour
    ) {
        this.nodesByPosition = new HashMap();
        Comparator comparator = nodeCostComparator();
        this.openNodes = new PriorityQueue(comparator);
        this.bestHeuristic = Float.MAX_VALUE;
        this.world = world;
        this.costModel = costModel;
        this.goalX = goalX;
        this.goalY = goalY;
        this.goalZ = goalZ;
        this.ignoreGoalY = ignoreGoalY;
        this.goalRadius = goalRadius;
        this.maxFall = maxFall;
        this.allowParkour = allowParkour;
        int x = start.getX();
        int y = start.getY();
        int z = start.getZ();
        NavigationPathSearch.Node node = new NavigationPathSearch.Node(x, y, z);
        int x2 = node.x;
        int y2 = node.y;
        int z2 = node.z;
        float estimatedTotalCost = heuristicImpl(this, x2, y2, z2);
        node.estimatedTotalCost = estimatedTotalCost;
        Map nodesByPosition = this.nodesByPosition;
        Long keyResult = NavigationPathSearch.Node.keyImpl(node);
        nodesByPosition.put(keyResult, node);
        this.openNodes.add(node);
        this.bestPartialNode = node;
    }

    public boolean done() {
        return doneImpl(this);
    }

    public boolean reached() {
        return reachedImpl(this);
    }

    public boolean step(int nodeBudget) {
        return stepImpl(this, nodeBudget);
    }

    public List path() {
        return (List)pathImpl(this);
    }

    private float heuristic(int x, int y, int z) {
        return heuristicImpl(this, x, y, z);
    }

    private static int lmb_new_0(NavigationPathSearch.Node first_arg, NavigationPathSearch.Node second_arg) {
        Object first = first_arg;
        Object second = second_arg;
        float estimatedTotalCost = ((NavigationPathSearch.Node)first).estimatedTotalCost;
        float estimatedTotalCost2 = ((NavigationPathSearch.Node)second).estimatedTotalCost;
        return Float.compare(estimatedTotalCost, estimatedTotalCost2);
        }

    private static Comparator<NavigationPathSearch.Node> nodeCostComparator() {
        return ((Comparator)((_p0, _p1) -> NavigationPathSearch.readValue1122((NavigationPathSearch.Node)_p0, (NavigationPathSearch.Node)_p1)));
    }

    public static boolean doneImpl(Object instance) {
        return ((NavigationPathSearch)instance).done;
    }

    public static float heuristicImpl(Object instance, int x, int y, int z) {
        int goalX = ((NavigationPathSearch)instance).goalX;
        int i = Math.abs(x - goalX);
        int goalZ = ((NavigationPathSearch)instance).goalZ;
        int i2 = Math.abs(z - goalZ);
        float f = Math.max(i, i2);
        float f2 = Math.min(i, i2);
        float f3 = 0.4142F * f2;
        float f4 = f + f3;
        float cost = NavigationMoveKind.WALK.cost;
        float f5 = f4 * cost;
        if (!((NavigationPathSearch)instance).ignoreGoalY) {
            int goalY = ((NavigationPathSearch)instance).goalY;
            float f6;
            if (y < goalY) {
                f6 = (((NavigationPathSearch)instance).goalY - y) * 4.5F;
            } else {
                int goalY2 = ((NavigationPathSearch)instance).goalY;
                f6 = (y - goalY2) * 1.2F;
            }

            f5 += f6;
        }

        return f5 * 1.08F;
    }

    public static Object pathImpl(Object instance) {
        Object reachedNode = ((NavigationPathSearch)instance).reachedNode;
        Object obj;
        if (reachedNode != null) {
            obj = ((NavigationPathSearch)instance).reachedNode;
        } else {
            obj = ((NavigationPathSearch)instance).bestPartialNode;
        }

        ArrayList obj2 = new ArrayList();

        while (obj != null) {
            obj2.add(obj);
            obj = ((NavigationPathSearch.Node)obj).parent;
        }

        Collections.reverse(obj2);
        return obj2;
    }

    public static boolean reachedImpl(Object instance) {
        Object reachedNode = ((NavigationPathSearch)instance).reachedNode;
        return reachedNode != null;
    }

    public static boolean stepImpl(Object instance, int nodeBudget) {
        Object obj = instance;
        int i = nodeBudget;
        if (((NavigationPathSearch)instance).done) {
            return true;
        }

        while (true) {
            int obj2 = i--;
            if (obj2 <= 0) {
                return false;
            }

            Object obj3 = ((NavigationPathSearch)obj).openNodes.poll();
            NavigationPathSearch.Node node = (NavigationPathSearch.Node)obj3;
            if (node == null || ((NavigationPathSearch)obj).nodesByPosition.size() > 160000) {
                ((NavigationPathSearch)obj).done = true;
                return true;
            }

            if (!node.closed) {
                node.closed = true;
                if (isGoalImpl(obj, node)) {
                    ((NavigationPathSearch)obj).reachedNode = node;
                    ((NavigationPathSearch)obj).done = true;
                    return true;
                }

                int x = node.x;
                int y = node.y;
                int z = node.z;
                float bestHeuristic = heuristicImpl(obj, x, y, z);
                float bestHeuristic2 = ((NavigationPathSearch)obj).bestHeuristic;
                int i2 = bestHeuristic != bestHeuristic2
                    ? (!Float.isNaN(bestHeuristic) && !Float.isNaN(bestHeuristic2) ? Float.compare(bestHeuristic, bestHeuristic2) : 1)
                    : 0;
                if (i2 < 0) {
                    ((NavigationPathSearch)obj).bestHeuristic = bestHeuristic;
                    ((NavigationPathSearch)obj).bestPartialNode = node;
                }

                expandNeighborsImpl(obj, node);
            }
        }
    }

    public static boolean isGoalImpl(Object instance, Object node) {
        double obj = ((NavigationPathSearch.Node)node).x + 0.5;
        double d = ((NavigationPathSearch)instance).goalX + 0.5;
        double d2 = obj - d;
        double d3 = ((NavigationPathSearch.Node)node).z + 0.5;
        double d4 = ((NavigationPathSearch)instance).goalZ + 0.5;
        double d5 = d3 - d4;
        double d6 = d2 * d2;
        double d7 = d5 * d5;
        double d8 = d6 + d7;
        double goalRadius = ((NavigationPathSearch)instance).goalRadius;
        double goalRadius2 = ((NavigationPathSearch)instance).goalRadius;
        double d9 = goalRadius * goalRadius2;
        double d10 = Math.max(0.01, d9);
        int i = d8 != d10 ? (!Double.isNaN(d8) && !Double.isNaN(d10) ? Double.compare(d8, d10) : -1) : 0;
        if (i > 0) {
            return false;
        }

        if (((NavigationPathSearch)instance).ignoreGoalY) {
            return true;
        }

        int y = ((NavigationPathSearch.Node)node).y;
        int goalY = ((NavigationPathSearch)instance).goalY;
        int i2 = Math.abs(y - goalY);
        double goalRadius3 = ((NavigationPathSearch)instance).goalRadius;
        int i3 = goalRadius3 != 1.0 ? (!Double.isNaN(goalRadius3) && !Double.isNaN(1.0) ? Double.compare(goalRadius3, 1.0) : -1) : 0;
        byte b;
        if (i3 >= 0) {
            b = 1;
        } else {
            b = 0;
        }

        return i2 <= b;
    }

    public static void expandNeighborsImpl(Object instance, Object node) {
        Object obj = instance;
        Object obj2 = node;
        int x = ((NavigationPathSearch.Node)node).x;
        int y = ((NavigationPathSearch.Node)node).y;
        int z = ((NavigationPathSearch.Node)node).z;
        boolean waterResult = NavigationWorldQueries.waterImpl(((NavigationPathSearch)instance).world, x, y, z);
        int[][] neighborOffsets = NEIGHBOR_OFFSETS;
        int length = Array.getLength(neighborOffsets);

        for (int i = 0; i < length; i++) {
            Object obj3 = ((Object[])neighborOffsets)[i];
            int i2 = ((int[])obj3)[0];
            int i3 = ((int[])obj3)[1];
            int i4 = x + i2;
            int i5 = z + i3;
            if (NavigationWorldQueries.loadedImpl(((NavigationPathSearch)obj).world, i4, i5)) {
                boolean obj4 = i2 != 0 && i3 != 0;
                if (obj4) {
                    NavigationWorldQueries world = ((NavigationPathSearch)obj).world;
                    int i6 = x + i2;
                    if (!NavigationWorldQueries.freeImpl(world, i6, y, z)) {
                        continue;
                    }

                    NavigationWorldQueries world2 = ((NavigationPathSearch)obj).world;
                    int i7 = x + i2;
                    int i8 = y + 1;
                    if (!NavigationWorldQueries.freeImpl(world2, i7, i8, z)) {
                        continue;
                    }

                    NavigationWorldQueries world3 = ((NavigationPathSearch)obj).world;
                    int i9 = z + i3;
                    if (!NavigationWorldQueries.freeImpl(world3, x, y, i9)) {
                        continue;
                    }

                    NavigationWorldQueries world4 = ((NavigationPathSearch)obj).world;
                    int i10 = y + 1;
                    int i11 = z + i3;
                    if (!NavigationWorldQueries.freeImpl(world4, x, i10, i11)) {
                        continue;
                    }
                }

                if (NavigationWorldQueries.standableImpl(((NavigationPathSearch)obj).world, i4, y, i5)) {
                    boolean waterResult2 = NavigationWorldQueries.waterImpl(((NavigationPathSearch)obj).world, i4, y, i5);
                    NavigationMoveKind navigationMoveKind;
                    if (waterResult2 || waterResult) {
                        navigationMoveKind = NavigationMoveKind.SWIM;
                    } else if (obj4) {
                        navigationMoveKind = NavigationMoveKind.DIAGONAL;
                    } else {
                        navigationMoveKind = NavigationMoveKind.WALK;
                    }

                    relaxNeighborImpl(obj, obj2, i4, y, i5, navigationMoveKind, 0.0F);
                } else if (!obj4) {
                    NavigationWorldQueries world5 = ((NavigationPathSearch)obj).world;
                    int i12 = y + 1;
                    if (NavigationWorldQueries.standableImpl(world5, i4, i12, i5)) {
                        NavigationWorldQueries world6 = ((NavigationPathSearch)obj).world;
                        int i13 = y + 2;
                        if (NavigationWorldQueries.freeImpl(world6, x, i13, z)) {
                            int obj5 = y + 1;
                            NavigationMoveKind ascend = NavigationMoveKind.ASCEND;
                            relaxNeighborImpl(obj, obj2, i4, obj5, i5, ascend, 0.0F);
                            continue;
                        }
                    }

                    if (NavigationWorldQueries.freeImpl(((NavigationPathSearch)obj).world, i4, y, i5)) {
                        NavigationWorldQueries world7 = ((NavigationPathSearch)obj).world;
                        int i14 = y + 1;
                        if (NavigationWorldQueries.freeImpl(world7, i4, i14, i5)) {
                            boolean obj6 = false;
                            int i15 = 1;

                            while (true) {
                                int obj7 = ((NavigationPathSearch)obj).maxFall + 1;
                                if (i15 > obj7) {
                                    break;
                                }

                                NavigationWorldQueries world8 = ((NavigationPathSearch)obj).world;
                                int i16 = y - i15;
                                if (NavigationWorldQueries.standableImpl(world8, i4, i16, i5)) {
                                    int obj8 = y - i15;
                                    NavigationMoveKind navigationMoveKind2;
                                    if (i15 == 1) {
                                        navigationMoveKind2 = NavigationMoveKind.DESCEND;
                                    } else {
                                        navigationMoveKind2 = NavigationMoveKind.FALL;
                                    }

                                    float obj9;
                                    if (i15 > 1) {
                                        obj9 = i15 * 1.3F;
                                    } else {
                                        obj9 = 0.0F;
                                    }

                                    relaxNeighborImpl(obj, obj2, i4, obj8, i5, navigationMoveKind2, obj9);
                                    obj6 = true;
                                    break;
                                }

                                NavigationWorldQueries world9 = ((NavigationPathSearch)obj).world;
                                int i17 = y - i15;
                                if (!NavigationWorldQueries.freeImpl(world9, i4, i17, i5)) {
                                    break;
                                }

                                i15++;
                            }

                            if (!obj6 && ((NavigationPathSearch)obj).allowParkour) {
                                NavigationWorldQueries world10 = ((NavigationPathSearch)obj).world;
                                int i18 = y + 2;
                                if (NavigationWorldQueries.freeImpl(world10, i4, i18, i5)) {
                                    NavigationWorldQueries world11 = ((NavigationPathSearch)obj).world;
                                    int i19 = y + 2;
                                    if (NavigationWorldQueries.freeImpl(world11, x, i19, z)) {
                                        NavigationWorldQueries world12 = ((NavigationPathSearch)obj).world;
                                        int i20 = 2 * i2;
                                        int i21 = x + i20;
                                        int i22 = 2 * i3;
                                        int i23 = z + i22;
                                        if (NavigationWorldQueries.loadedImpl(world12, i21, i23)) {
                                            NavigationWorldQueries world13 = ((NavigationPathSearch)obj).world;
                                            int i24 = 2 * i2;
                                            int i25 = x + i24;
                                            int i26 = 2 * i3;
                                            int i27 = z + i26;
                                            if (NavigationWorldQueries.standableImpl(world13, i25, y, i27)) {
                                                NavigationWorldQueries world14 = ((NavigationPathSearch)obj).world;
                                                int i28 = 2 * i2;
                                                int i29 = x + i28;
                                                int i30 = y + 2;
                                                int i31 = 2 * i3;
                                                int i32 = z + i31;
                                                if (NavigationWorldQueries.freeImpl(world14, i29, i30, i32)) {
                                                    int obj10 = 2 * i2;
                                                    int i33 = x + obj10;
                                                    int i34 = 2 * i3;
                                                    int i35 = z + i34;
                                                    NavigationMoveKind parkour = NavigationMoveKind.PARKOUR;
                                                    relaxNeighborImpl(obj, obj2, i33, y, i35, parkour, 0.0F);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (waterResult) {
            NavigationWorldQueries world15 = ((NavigationPathSearch)obj).world;
            int i36 = y + 1;
            boolean freeResult = NavigationWorldQueries.freeImpl(world15, x, i36, z);
            label89:
            if (freeResult) {
                NavigationWorldQueries world16 = ((NavigationPathSearch)obj).world;
                int i37 = y + 1;
                if (!NavigationWorldQueries.waterImpl(world16, x, i37, z)) {
                    NavigationWorldQueries world17 = ((NavigationPathSearch)obj).world;
                    int i38 = y + 1;
                    if (!NavigationWorldQueries.standableImpl(world17, x, i38, z)) {
                        break label89;
                    }
                }

                int obj11 = y + 1;
                NavigationMoveKind swim = NavigationMoveKind.SWIM;
                relaxNeighborImpl(obj, obj2, x, obj11, z, swim, 0.0F);
            }

            NavigationWorldQueries world18 = ((NavigationPathSearch)obj).world;
            int i39 = y - 1;
            if (NavigationWorldQueries.waterImpl(world18, x, i39, z)) {
                NavigationWorldQueries world19 = ((NavigationPathSearch)obj).world;
                int i40 = y - 1;
                if (NavigationWorldQueries.freeImpl(world19, x, i40, z)) {
                    int obj12 = y - 1;
                    NavigationMoveKind swim2 = NavigationMoveKind.SWIM;
                    relaxNeighborImpl(obj, obj2, x, obj12, z, swim2, 0.0F);
                }
            }
        }

    }

    public static void relaxNeighborImpl(Object instance, Object parent, int x, int y, int z, Object moveKind, float surcharge) {
        long obj = BlockPos.asLong(x, y, z);
        float cost = ((NavigationMoveKind)moveKind).cost;
        float scaleResult = NavigationCostModel.scaleImpl(((NavigationPathSearch)instance).costModel, moveKind);
        float f = cost * scaleResult + surcharge;
        float penaltyResult = NavigationCostModel.penaltyImpl(((NavigationPathSearch)instance).costModel, obj);
        float f2 = f + penaltyResult;
        float pathCost = ((NavigationPathSearch.Node)parent).pathCost + f2;
        Map nodesByPosition = ((NavigationPathSearch)instance).nodesByPosition;
        Long l = obj;
        Object obj2 = nodesByPosition.get(l);
        NavigationPathSearch.Node node = (NavigationPathSearch.Node)obj2;
        if (node == null) {
            node = new NavigationPathSearch.Node(x, y, z);
            Map nodesByPosition2 = ((NavigationPathSearch)instance).nodesByPosition;
            Long l2 = obj;
            nodesByPosition2.put(l2, node);
        } else {
            if (node.closed) {
                return;
            }

            float pathCost2 = node.pathCost;
            int i = pathCost != pathCost2 ? (!Float.isNaN(pathCost) && !Float.isNaN(pathCost2) ? Float.compare(pathCost, pathCost2) : -1) : 0;
            if (i >= 0) {
                return;
            }
        }

        node.pathCost = pathCost;
        float heuristicResult = heuristicImpl(instance, x, y, z);
        float estimatedTotalCost = pathCost + heuristicResult;
        node.estimatedTotalCost = estimatedTotalCost;
        node.parent = parent;
        node.moveKind = (NavigationMoveKind)moveKind;
        ((NavigationPathSearch)instance).openNodes.add(node);
    }

    public static int readValue1122(NavigationPathSearch.Node node, NavigationPathSearch.Node node2) {
        return lmb_new_0(node, node2);
    }

    static {
        int[][] neighborOffsets = new int[8][];
        int[] ints = new int[]{1, 0};
        ((Object[])neighborOffsets)[0] = ints;
        int[] ints2 = new int[]{-1, 0};
        ((Object[])neighborOffsets)[1] = ints2;
        int[] ints3 = new int[]{0, 1};
        ((Object[])neighborOffsets)[2] = ints3;
        int[] ints4 = new int[]{0, -1};
        ((Object[])neighborOffsets)[3] = ints4;
        int[] ints5 = new int[]{1, 1};
        ((Object[])neighborOffsets)[4] = ints5;
        int[] ints6 = new int[]{1, -1};
        ((Object[])neighborOffsets)[5] = ints6;
        int[] ints7 = new int[]{-1, 1};
        ((Object[])neighborOffsets)[6] = ints7;
        int[] ints8 = new int[]{-1, -1};
        ((Object[])neighborOffsets)[7] = ints8;
        NEIGHBOR_OFFSETS = neighborOffsets;
    }

    public static final class Node {
        public final int x;
        public final int y;
        public final int z;
        public float pathCost;
        public float estimatedTotalCost;
        public Object parent;
        public NavigationMoveKind moveKind = NavigationMoveKind.START;
        public boolean closed;

        public Node(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public long key() {
            return keyImpl(this);
        }

        public static long keyImpl(Object instance) {
            int x = ((NavigationPathSearch.Node)instance).x;
            int y = ((NavigationPathSearch.Node)instance).y;
            int z = ((NavigationPathSearch.Node)instance).z;
            return BlockPos.asLong(x, y, z);
        }

        public static boolean hasPlayerArrivedImpl(Object player, Object node) {
            Vec3 obj = ((LocalPlayer)player).position();
            double x = obj.x;
            double d = ((NavigationPathSearch.Node)node).x + 0.5;
            double d2 = x - d;
            double z = obj.z;
            double d3 = ((NavigationPathSearch.Node)node).z + 0.5;
            double d4 = z - d3;
            double d5 = Math.hypot(d2, d4);
            NavigationMoveKind moveKind = ((NavigationPathSearch.Node)node).moveKind;
            NavigationMoveKind ascend = NavigationMoveKind.ASCEND;
            if (moveKind != ascend) {
                NavigationMoveKind moveKind2 = ((NavigationPathSearch.Node)node).moveKind;
                NavigationMoveKind parkour = NavigationMoveKind.PARKOUR;
                if (moveKind2 != parkour) {
                    NavigationMoveKind moveKind3 = ((NavigationPathSearch.Node)node).moveKind;
                    NavigationMoveKind fall = NavigationMoveKind.FALL;
                    if (moveKind3 != fall) {
                        NavigationMoveKind moveKind4 = ((NavigationPathSearch.Node)node).moveKind;
                        NavigationMoveKind descend = NavigationMoveKind.DESCEND;
                        if (moveKind4 != descend) {
                            int obj4 = d5 != 0.55 ? (!Double.isNaN(d5) && !Double.isNaN(0.55) ? Double.compare(d5, 0.55) : 1) : 0;
                            if (obj4 >= 0) {
                                return false;
                            }

                            double y = obj.y;
                            double y4 = ((NavigationPathSearch.Node)node).y;
                            double d8 = Math.abs(y - y4);
                            int i3 = d8 != 1.1 ? (!Double.isNaN(d8) && !Double.isNaN(1.1) ? Double.compare(d8, 1.1) : 1) : 0;
                            return i3 < 0;
                        }
                    }

                    int obj3 = d5 != 0.6 ? (!Double.isNaN(d5) && !Double.isNaN(0.6) ? Double.compare(d5, 0.6) : 1) : 0;
                    if (obj3 >= 0) {
                        return false;
                    }

                    double y2 = obj.y;
                    double d7 = ((NavigationPathSearch.Node)node).y + 0.6;
                    int i2 = y2 != d7 ? (!Double.isNaN(y2) && !Double.isNaN(d7) ? Double.compare(y2, d7) : 1) : 0;
                    return i2 < 0;
                }
            }

            int obj2 = d5 != 0.45 ? (!Double.isNaN(d5) && !Double.isNaN(0.45) ? Double.compare(d5, 0.45) : 1) : 0;
            if (obj2 >= 0) {
                return false;
            }

            double y3 = obj.y;
            double d6 = ((NavigationPathSearch.Node)node).y - 0.05;
            int i = y3 != d6 ? (!Double.isNaN(y3) && !Double.isNaN(d6) ? Double.compare(y3, d6) : -1) : 0;
            return i >= 0;
        }
    }

}
