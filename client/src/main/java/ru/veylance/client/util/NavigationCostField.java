package ru.veylance.client.util;

import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class NavigationCostField {
    private static final int[][] countArray49;
    private static final int MAX_VISITED = 60000;
    private final NavigationCostField.Grid grid;
    private final BlockPos startPosition;
    private final double coord238;
    private final double coord239;
    private final double coord240;
    private final int count982;
    private final Long2FloatOpenHashMap costs;
    private final PriorityQueue open;
    private boolean done;

    public NavigationCostField(LocalPlayer player, double d, double d2, double d3) {
        this(grid(new NavigationWorldQueries(player.level())), start(player), d, d2, d3, 5);
    }

    public NavigationCostField(NavigationCostField.Grid grid2, BlockPos pos, double d, double d2, double d3, int i) {
        this.costs = new Long2FloatOpenHashMap();
        Comparator comparator = resolveComparator8();
        this.open = new PriorityQueue(comparator);
        this.grid = grid2;
        this.startPosition = pos.immutable();
        this.coord238 = d;
        this.coord239 = d2;
        this.coord240 = d3 * d3;
        this.count982 = i;
        Long2FloatOpenHashMap long2FloatOpenHashMap = this.costs;
        float f = Float.intBitsToFloat(2143289344);
        long2FloatOpenHashMap.defaultReturnValue(f);
        Long2FloatOpenHashMap long2FloatOpenHashMap2 = this.costs;
        long l = this.startPosition.asLong();
        long2FloatOpenHashMap2.put(l, 0.0F);
        PriorityQueue priorityQueue = this.open;
        int i2 = this.startPosition.getX();
        int i3 = this.startPosition.getY();
        int i4 = this.startPosition.getZ();
        NavigationCostField.Open open2 = new NavigationCostField.Open(i2, i3, i4, 0.0F);
        priorityQueue.add(open2);
    }

    public static BlockPos start(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        Level level2 = ((LocalPlayer)obj).level();
        NavigationWorldQueries navigationWorldQueries = new NavigationWorldQueries(level2);
        return (BlockPos)(NavigationController.startPos((LocalPlayer)obj, navigationWorldQueries));
        }

    public static List resolveList25(Level var0_arg, int i, int i2, int i3, int i4, int i5, int i6) {
        Object obj = var0_arg;
        int i7 = i;
        int i8 = i2;
        int i9 = i3;
        int i10 = i4;
        int i11 = i5;
        int i12 = i6;
        NavigationWorldQueries navigationWorldQueries = new NavigationWorldQueries((Level)obj);
        ArrayList list = new ArrayList();

        while (i7 <= i10) {
            for (int i13 = i9; i13 <= i12; i13++) {
                if (NavigationWorldQueries.loadedImpl(navigationWorldQueries, i7, i13)) {
                    for (int i14 = i8; i14 <= i11; i14++) {
                        if (NavigationWorldQueries.standableImpl(navigationWorldQueries, i7, i14, i13)) {
                            BlockPos obj2 = new BlockPos(i7, i14, i13);
                            list.add(obj2);
                        }
                    }
                }
            }

            i7++;
        }

        return (List)(list);
        }

    public BlockPos start() {
        return (BlockPos)resolveObject107(this);
    }

    public boolean done() {
        return doneImpl(this);
    }

    public int size() {
        Object instance = this;
        return ((NavigationCostField)instance).costs.size();
        }

    public float cost(BlockPos position) {
        return costImpl(this, position);
    }

    public boolean advance(int expansionBudget) {
        return advanceImpl(this, expansionBudget);
    }

    private static NavigationCostField.Grid grid(NavigationWorldQueries var0_arg) {
        Object obj = var0_arg;
        return (NavigationCostField.Grid)(new NavigationWorldGrid((NavigationWorldQueries)obj));
        }

    private static int lmb_new_0(NavigationCostField.Open var0_arg, NavigationCostField.Open var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        float f = NavigationCostField.Open.readCost((NavigationCostField.Open)obj);
        float f2 = NavigationCostField.Open.readCost((NavigationCostField.Open)obj2);
        return Float.compare(f, f2);
        }

    private static Comparator<NavigationCostField.Open> resolveComparator8() {
        return ((Comparator)((_p0, _p1) -> NavigationCostField.readValue456((NavigationCostField.Open)_p0, (NavigationCostField.Open)_p1)));
    }

    public static boolean doneImpl(Object instance) {
        return ((NavigationCostField)instance).done;
    }

    public static Object resolveObject107(Object obj) {
        return ((NavigationCostField)obj).startPosition;
    }

    public static float costImpl(Object instance, Object position) {
        Long2FloatOpenHashMap obj = ((NavigationCostField)instance).costs;
        long l = ((BlockPos)position).asLong();
        return obj.get(l);
    }

    public static boolean advanceImpl(Object instance, int expansionBudget) {
        Object obj = instance;
        int i = expansionBudget;

        while (!((NavigationCostField)obj).done) {
            int obj2 = i--;
            if (obj2 <= 0) {
                break;
            }

            Object obj3 = ((NavigationCostField)obj).open.poll();
            NavigationCostField.Open open2 = (NavigationCostField.Open)obj3;
            if (open2 == null || ((NavigationCostField)obj).costs.size() > 60000) {
                ((NavigationCostField)obj).done = true;
                ((NavigationCostField)obj).open.clear();
                break;
            }

            float obj4 = NavigationCostField.Open.readCost(open2);
            Long2FloatOpenHashMap long2FloatOpenHashMap = ((NavigationCostField)obj).costs;
            int i2 = NavigationCostField.Open.readX6(open2);
            int i3 = NavigationCostField.Open.readY7(open2);
            int i4 = NavigationCostField.Open.readZ5(open2);
            long l = BlockPos.asLong(i2, i3, i4);
            float f = long2FloatOpenHashMap.get(l);
            int i5 = obj4 != f ? (!Float.isNaN(obj4) && !Float.isNaN(f) ? Float.compare(obj4, f) : -1) : 0;
            if (i5 <= 0) {
                execStep294(obj, open2);
            }
        }

        return ((NavigationCostField)obj).done;
    }

    public static void execStep294(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i = NavigationCostField.Open.readX6((NavigationCostField.Open)obj2);
        int i2 = NavigationCostField.Open.readY7((NavigationCostField.Open)obj2);
        int i3 = NavigationCostField.Open.readZ5((NavigationCostField.Open)obj2);
        int[][] ints = countArray49;
        int i4 = Array.getLength(ints);

        for (int i5 = 0; i5 < i4; i5++) {
            Object obj5 = ((Object[])ints)[i5];
            int i6 = ((int[])obj5)[0];
            int i7 = ((int[])obj5)[1];
            int i8 = i + i6;
            int i9 = i3 + i7;
            if (evalCheck104(obj3, i8, i9) && ((NavigationCostField)obj3).grid.loaded(i8, i9)) {
                boolean obj6 = i6 != 0 && i7 != 0;
                if (obj6) {
                    NavigationCostField.Grid obj7 = ((NavigationCostField)obj3).grid;
                    int i10 = i + i6;
                    if (!obj7.free(i10, i2, i3)) {
                        continue;
                    }

                    NavigationCostField.Grid obj8 = ((NavigationCostField)obj3).grid;
                    int i11 = i + i6;
                    int i12 = i2 + 1;
                    if (!obj8.free(i11, i12, i3)) {
                        continue;
                    }

                    NavigationCostField.Grid obj9 = ((NavigationCostField)obj3).grid;
                    int i13 = i3 + i7;
                    if (!obj9.free(i, i2, i13)) {
                        continue;
                    }

                    NavigationCostField.Grid obj10 = ((NavigationCostField)obj3).grid;
                    int i14 = i2 + 1;
                    int i15 = i3 + i7;
                    if (!obj10.free(i, i14, i15)) {
                        continue;
                    }
                }

                if (((NavigationCostField)obj3).grid.standable(i8, i2, i9)) {
                    float obj11 = NavigationCostField.Open.readCost((NavigationCostField.Open)obj4);
                    float f;
                    if (obj6) {
                        f = NavigationMoveKind.DIAGONAL.cost;
                    } else {
                        f = NavigationMoveKind.WALK.cost;
                    }

                    float obj12 = obj11 + f;
                    execStep804(obj3, i8, i2, i9, obj12);
                } else if (!obj6) {
                    NavigationCostField.Grid obj13 = ((NavigationCostField)obj3).grid;
                    int i16 = i2 + 1;
                    if (obj13.standable(i8, i16, i9)) {
                        NavigationCostField.Grid obj14 = ((NavigationCostField)obj3).grid;
                        int i17 = i2 + 2;
                        if (obj14.free(i, i17, i3)) {
                            int obj15 = i2 + 1;
                            float f2 = NavigationCostField.Open.readCost((NavigationCostField.Open)obj4);
                            float f3 = NavigationMoveKind.ASCEND.cost;
                            float f4 = f2 + f3;
                            execStep804(obj3, i8, obj15, i9, f4);
                            continue;
                        }
                    }

                    if (((NavigationCostField)obj3).grid.free(i8, i2, i9)) {
                        NavigationCostField.Grid obj16 = ((NavigationCostField)obj3).grid;
                        int i18 = i2 + 1;
                        if (obj16.free(i8, i18, i9)) {
                            int obj17 = 1;

                            while (true) {
                                int obj18 = ((NavigationCostField)obj3).count982 + 1;
                                if (obj17 > obj18) {
                                    break;
                                }

                                NavigationCostField.Grid obj19 = ((NavigationCostField)obj3).grid;
                                int i19 = i2 - obj17;
                                if (obj19.standable(i8, i19, i9)) {
                                    int obj20 = i2 - obj17;
                                    float f5 = NavigationCostField.Open.readCost((NavigationCostField.Open)obj4);
                                    float f6;
                                    if (obj17 == 1) {
                                        f6 = NavigationMoveKind.DESCEND.cost;
                                    } else {
                                        float obj21 = NavigationMoveKind.FALL.cost;
                                        float f7 = obj17 * 1.3F;
                                        f6 = obj21 + f7;
                                    }

                                    float obj22 = f5 + f6;
                                    execStep804(obj3, i8, obj20, i9, obj22);
                                    break;
                                }

                                NavigationCostField.Grid obj23 = ((NavigationCostField)obj3).grid;
                                int i20 = i2 - obj17;
                                if (!obj23.free(i8, i20, i9)) {
                                    break;
                                }

                                obj17++;
                            }
                        }
                    }
                }
            }
        }

    }

    public static boolean evalCheck104(Object obj, int i, int i2) {
        double obj2 = i + 0.5;
        double d = ((NavigationCostField)obj).coord238;
        double d2 = obj2 - d;
        double d3 = i2 + 0.5;
        double d4 = ((NavigationCostField)obj).coord239;
        double d5 = d3 - d4;
        double d6 = d2 * d2;
        double d7 = d5 * d5;
        double d8 = d6 + d7;
        double d9 = ((NavigationCostField)obj).coord240;
        int i3 = d8 != d9 ? (!Double.isNaN(d8) && !Double.isNaN(d9) ? Double.compare(d8, d9) : 1) : 0;
        return i3 <= 0;
    }

    public static void execStep804(Object obj, int i, int i2, int i3, float f) {
        long obj2 = BlockPos.asLong(i, i2, i3);
        float f2 = ((NavigationCostField)obj).costs.get(obj2);
        int i4 = f2 != f ? (!Float.isNaN(f2) && !Float.isNaN(f) ? Float.compare(f2, f) : 1) : 0;
        if (i4 > 0) {
            ((NavigationCostField)obj).costs.put(obj2, f);
            PriorityQueue priorityQueue = ((NavigationCostField)obj).open;
            NavigationCostField.Open open2 = new NavigationCostField.Open(i, i2, i3, f);
            priorityQueue.add(open2);
        }
    }

    public static int readValue456(NavigationCostField.Open open2, NavigationCostField.Open open3) {
        return lmb_new_0(open2, open3);
    }

    static {
        int[][] obj = new int[8][];
        int[] ints = new int[]{1, 0};
        ((Object[])obj)[0] = ints;
        int[] ints2 = new int[]{-1, 0};
        ((Object[])obj)[1] = ints2;
        int[] ints3 = new int[]{0, 1};
        ((Object[])obj)[2] = ints3;
        int[] ints4 = new int[]{0, -1};
        ((Object[])obj)[3] = ints4;
        int[] ints5 = new int[]{1, 1};
        ((Object[])obj)[4] = ints5;
        int[] ints6 = new int[]{1, -1};
        ((Object[])obj)[5] = ints6;
        int[] ints7 = new int[]{-1, 1};
        ((Object[])obj)[6] = ints7;
        int[] ints8 = new int[]{-1, -1};
        ((Object[])obj)[7] = ints8;
        countArray49 = obj;
    }

    public interface Grid {
        public boolean loaded(int i, int i2);

        public boolean free(int i, int i2, int i3);

        public boolean standable(int i, int i2, int i3);
    }

    public record Open(int x, int y, int z, float cost) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText34((NavigationCostField.Open)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum191((NavigationCostField.Open)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public int x() {
            Object obj = this;
            return ((NavigationCostField.Open)obj).x;
                }

        public int y() {
            Object obj = this;
            return ((NavigationCostField.Open)obj).y;
                }

        public int z() {
            Object obj = this;
            return ((NavigationCostField.Open)obj).z;
                }

        public float cost() {
            return costImpl(this);
        }

        private static String buildText34(NavigationCostField.Open open2) {
            return RecordSupport.toString(open2, NavigationCostField.Open.class, "x;y;z;cost", "1:x\n1:y\n1:z\n1:cost");
        }

        private static int calcNum191(NavigationCostField.Open open2) {
            return RecordSupport.hashCode(open2, NavigationCostField.Open.class, "x;y;z;cost", "1:x\n1:y\n1:z\n1:cost");
        }

        private static boolean evalCheck570(NavigationCostField.Open open2, Object obj) {
            return RecordSupport.equals(open2, obj, NavigationCostField.Open.class, "x;y;z;cost", "1:x\n1:y\n1:z\n1:cost");
        }

        public static float readCost(NavigationCostField.Open open2) {
            return open2.cost;
        }

        public static int readX6(NavigationCostField.Open open2) {
            return open2.x;
        }

        public static int readY7(NavigationCostField.Open open2) {
            return open2.y;
        }

        public static int readZ5(NavigationCostField.Open open2) {
            return open2.z;
        }

        public static float costImpl(Object instance) {
            return ((NavigationCostField.Open)instance).cost;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck570((NavigationCostField.Open)instance, obj);
        }

    }

}
