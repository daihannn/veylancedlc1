package ru.veylance.client.util;

public final class TargetMotionHistory {
    private static final int count521 = 40;
    private static final int count522 = 8;
    private static final int count523 = 6;
    private static final double coord99 = 0.08;
    private static final double coord100 = 0.98;
    private static final double coord101 = 0.42;
    private static final double coord102 = 6.0;
    private static final double coord103 = 0.04;
    private static final double coord104 = 100.0;
    private final double[] coordArray = new double[40];
    private final double[] coordArray2 = new double[40];
    private final double[] coordArray3 = new double[40];
    private final boolean[] enabledArray4 = new boolean[40];
    private final long[] stampArray4 = new long[40];
    private int count524;
    private int count525;
    private final int[] countArray27 = new int[8];
    private int count526;
    private int count527;
    private int count528;
    private long stamp157 = -1L;
    private double coord105;
    private final int[] countArray28 = new int[6];
    private int count529;
    private int count530;
    private long stamp158 = -1L;
    private double coord106;

    public long computeKey7() {
        return runStep90(this);
    }

    public void process162(long l, double d, double d2, double d3, boolean flag, double d4, double d5) {
        execStep876(this, l, d, d2, d3, flag, d4, d5);
    }

    public void reset() {
        resetImpl(this);
    }

    public double compute152() {
        return runStep302(this);
    }

    public double compute151() {
        return runStep170(this);
    }

    public double compute153() {
        Object obj = this;
        return ((TargetMotionHistory)obj).coord106;
        }

    public double[] predict(
        double d,
        double d2,
        double d3,
        boolean flag,
        double d4,
        double d5,
        double d6,
        double d7,
        double d8,
        TargetMotionHistory.GroundProbe groundProbe
    ) {
        return (double[])predictImpl(this, d, d2, d3, flag, d4, d5, d6, d7, d8, groundProbe);
    }

    public static Object predictImpl(
        Object instance, double d, double d2, double d3, boolean flag, double d4, double d5, double d6, double d7, double d8, Object obj
    ) {
        Object obj2 = instance;
        double d9 = d2;
        boolean flag2 = flag;
        double d10 = d4;
        double[] doubles = new double[]{d, d2, d3};
        if (((TargetMotionHistory)instance).count524 >= 3) {
            int obj3 = d5 != 0.0 ? (!Double.isNaN(d5) && !Double.isNaN(0.0) ? Double.compare(d5, 0.0) : -1) : 0;
            if (obj3 > 0) {
                double obj4 = Math.min(d5, 100.0);
                double[] doubles2 = ((TargetMotionHistory)instance).coordArray;
                double d11 = calcScalar29(instance, doubles2);
                double[] doubles3 = ((TargetMotionHistory)instance).coordArray3;
                double d12 = calcScalar29(instance, doubles3);
                int i = calcNum68(instance, 0);
                int i2 = calcNum68(instance, 1);
                double d13 = ((TargetMotionHistory)instance).coordArray2[i];
                double d14 = ((TargetMotionHistory)instance).coordArray2[i2];
                double d15 = d13 - d14;
                if (!flag2) {
                    d15 = (d15 - 0.08) * 0.98;
                }

                double obj5 = Math.hypot(d11, d12);
                double d16 = d - d6;
                double d17 = d3 - d7;
                double d18 = Math.hypot(d16, d17);
                int i3 = d18 != 0.001 ? (!Double.isNaN(d18) && !Double.isNaN(0.001) ? Double.compare(d18, 0.001) : -1) : 0;
                double d19;
                if (i3 > 0) {
                    d19 = d16 / d18;
                } else {
                    d19 = 0.0;
                }

                int obj6 = d18 != 0.001 ? (!Double.isNaN(d18) && !Double.isNaN(0.001) ? Double.compare(d18, 0.001) : -1) : 0;
                double d20;
                if (obj6 > 0) {
                    d20 = d17 / d18;
                } else {
                    d20 = 1.0;
                }

                double obj7;
                double d21;
                double d22;
                double d25;
                double d26;
                double d28;
                double d32;
                label303: {
                    obj7 = -d20;
                    d21 = d19;
                    d22 = runStep302(instance);
                    double d23 = d11 * d19;
                    double d24 = d12 * d20;
                    d25 = d23 + d24;
                    d26 = ((TargetMotionHistory)instance).count528;
                    double d27 = ((TargetMotionHistory)instance).stamp157;
                    d28 = d4 - d27;
                    double d29 = Math.abs(((TargetMotionHistory)instance).coord106);
                    int i4 = d29 != 0.02 ? (!Double.isNaN(d29) && !Double.isNaN(0.02) ? Double.compare(d29, 0.02) : -1) : 0;
                    if (i4 > 0) {
                        int obj8 = obj5 != 0.08 ? (!Double.isNaN(obj5) && !Double.isNaN(0.08) ? Double.compare(obj5, 0.08) : -1) : 0;
                        if (obj8 > 0) {
                            double obj9 = -0.35;
                            double d30 = ((TargetMotionHistory)instance).coord106;
                            double d31 = Math.min(0.35, d30);
                            d32 = Math.max(obj9, d31);
                            break label303;
                        }
                    }

                    d32 = 0.0;
                }

                int obj10 = d32 != 0.0 ? (!Double.isNaN(d32) && !Double.isNaN(0.0) ? Double.compare(d32, 0.0) : -1) : 0;
                if (obj10 != 0) {
                    double obj11 = ((TargetMotionHistory)instance).coordArray[i];
                    double d33 = ((TargetMotionHistory)instance).coordArray[i2];
                    d11 = obj11 - d33;
                    double d34 = ((TargetMotionHistory)instance).coordArray3[i];
                    double d35 = ((TargetMotionHistory)instance).coordArray3[i2];
                    d12 = d34 - d35;
                }

                int obj12 = obj5 != 0.15 ? (!Double.isNaN(obj5) && !Double.isNaN(0.15) ? Double.compare(obj5, 0.15) : -1) : 0;
                double d36;
                if (obj12 > 0) {
                    d36 = runStep170(instance);
                } else {
                    d36 = -1.0;
                }

                int obj13 = d36 != 0.0 ? (!Double.isNaN(d36) && !Double.isNaN(0.0) ? Double.compare(d36, 0.0) : -1) : 0;
                double d37;
                if (obj13 > 0 && Long.compare(((TargetMotionHistory)instance).stamp158, 0L) >= 0) {
                    d37 = ((TargetMotionHistory)instance).stamp158 + d36;
                } else {
                    d37 = Double.longBitsToDouble(9221120237041090560L);
                }

                while (true) {
                    obj13 = d36 != 0.0 ? (!Double.isNaN(d36) && !Double.isNaN(0.0) ? Double.compare(d36, 0.0) : -1) : 0;
                    if (obj13 <= 0) {
                        break;
                    }

                    int obj14 = d37 != d10 ? (!Double.isNaN(d37) && !Double.isNaN(d10) ? Double.compare(d37, d10) : 1) : 0;
                    if (obj14 > 0) {
                        break;
                    }

                    d37 += d36;
                }

                double obj15;
                if (obj == null) {
                    obj15 = Double.longBitsToDouble(9221120237041090560L);
                } else {
                    double obj16 = d2 + 0.5;
                    obj15 = ((TargetMotionHistory.GroundProbe)obj).compute154(d, obj16, d3);
                }

                label245: {
                    if (Double.isFinite(obj15)) {
                        double obj17 = d2 + 0.6;
                        int i5 = obj15 != obj17 ? (!Double.isNaN(obj15) && !Double.isNaN(obj17) ? Double.compare(obj15, obj17) : -1) : 0;
                        if (i5 <= 0) {
                            break label245;
                        }
                    }

                    if (flag2) {
                        obj15 = d2;
                    } else {
                        obj15 = d2 - 64.0;
                    }
                }

                boolean obj18 = !flag2;
                double d38 = 0.0;
                double d39 = 0.0;
                int i6 = (int)Math.ceil(obj4);
                double d40 = 0.0;
                double d41 = 0.0;
                double d42 = d2;

                for (int i7 = 0; i7 < i6; i7++) {
                    label345: {
                        d40 = d38;
                        d41 = d39;
                        d42 = d9;
                        d10++;
                        int i8 = d22 != 0.0 ? (!Double.isNaN(d22) && !Double.isNaN(0.0) ? Double.compare(d22, 0.0) : -1) : 0;
                        if (i8 > 0) {
                            int obj19 = d26 != 0.0 ? (!Double.isNaN(d26) && !Double.isNaN(0.0) ? Double.compare(d26, 0.0) : -1) : 0;
                            if (obj19 != 0) {
                                double obj20 = d25 * d19;
                                double d43 = ((TargetMotionHistory)obj2).coord105;
                                double d44 = d26 * d43 * obj7;
                                double d45 = obj20 + d44;
                                d38 += d45;
                                double d46 = d25 * d20;
                                double d47 = ((TargetMotionHistory)obj2).coord105;
                                double d48 = d26 * d47 * d21;
                                double d49 = d46 + d48;
                                d39 += d49;
                                d28++;
                                int i9 = d28 != d22 ? (!Double.isNaN(d28) && !Double.isNaN(d22) ? Double.compare(d28, d22) : -1) : 0;
                                if (i9 >= 0) {
                                    d26 = -d26;
                                    d28 -= d22;
                                }
                                break label345;
                            }
                        }

                        int obj21 = d32 != 0.0 ? (!Double.isNaN(d32) && !Double.isNaN(0.0) ? Double.compare(d32, 0.0) : -1) : 0;
                        if (obj21 != 0) {
                            double obj22 = Math.cos(d32);
                            double d50 = Math.sin(d32);
                            double d51 = d11 * obj22;
                            double d52 = d12 * d50;
                            double d53 = d51 - d52;
                            double d54 = d11 * d50;
                            double d55 = d12 * obj22;
                            d12 = d54 + d55;
                            d11 = d53;
                        }

                        d38 += d11;
                        d39 += d12;
                    }

                    if (!obj18 && !Double.isNaN(d37)) {
                        int obj23 = d10 != d37 ? (!Double.isNaN(d10) && !Double.isNaN(d37) ? Double.compare(d10, d37) : -1) : 0;
                        if (obj23 >= 0) {
                            obj18 = true;
                            d15 = 0.42;
                            d37 += d36;
                        }
                    }

                    if (obj18) {
                        d9 += d15;
                        d15 = (d15 - 0.08) * 0.98;
                        int i10 = d9 != obj15 ? (!Double.isNaN(d9) && !Double.isNaN(obj15) ? Double.compare(d9, obj15) : 1) : 0;
                        if (i10 <= 0) {
                            d9 = obj15;
                            d15 = 0.0;
                            obj18 = false;
                        }
                    }
                }

                double obj24 = i6 - 1;
                double d56 = obj4 - obj24;
                double d57 = (d38 - d40) * d56;
                double d58 = (d40 + d57) * d8;
                double d59 = d + d58;
                doubles[0] = d59;
                double d60 = (d9 - d42) * d56;
                double d61 = d42 + d60;
                doubles[1] = d61;
                double d62 = (d39 - d41) * d56;
                double d63 = (d41 + d62) * d8;
                double d64 = d3 + d63;
                doubles[2] = d64;
                return doubles;
            }
        }

        return doubles;
    }

    public static void resetImpl(Object instance) {
        ((TargetMotionHistory)instance).count525 = 0;
        ((TargetMotionHistory)instance).count524 = 0;
        ((TargetMotionHistory)instance).count528 = 0;
        ((TargetMotionHistory)instance).count527 = 0;
        ((TargetMotionHistory)instance).count526 = 0;
        ((TargetMotionHistory)instance).stamp158 = -1L;
        ((TargetMotionHistory)instance).stamp157 = -1L;
        ((TargetMotionHistory)instance).coord106 = 0.0;
        ((TargetMotionHistory)instance).coord105 = 0.0;
        ((TargetMotionHistory)instance).count530 = 0;
        ((TargetMotionHistory)instance).count529 = 0;
    }

    public static double runStep170(Object obj) {
        Object obj2 = obj;
        int i = Math.min(((TargetMotionHistory)obj).count529, 6);
        if (i < 2) {
            return -1.0;
        }

        int maxValue = Integer.MAX_VALUE;
        int minValue = Integer.MIN_VALUE;
        int i2 = 0;

        for (int i3 = 0; i3 < i; i3++) {
            int[] obj3 = ((TargetMotionHistory)obj2).countArray28;
            int i4 = Math.floorMod(((TargetMotionHistory)obj2).count530 - 1 - i3, 6);
            int i5 = obj3[i4];
            maxValue = Math.min(maxValue, i5);
            minValue = Math.max(minValue, i5);
            i2 += i5;
        }

        int obj4 = minValue - maxValue;
        double d2;
        if (obj4 <= 3) {
            double obj5 = i2;
            double d = i;
            d2 = obj5 / d;
        } else {
            d2 = -1.0;
        }

        return d2;
    }

    public static long runStep90(Object obj) {
        int obj2 = ((TargetMotionHistory)obj).count524;
        long l;
        if (obj2 == 0) {
            l = Long.MIN_VALUE;
        } else {
            long[] obj3 = ((TargetMotionHistory)obj).stampArray4;
            int i = calcNum68(obj, 0);
            l = obj3[i];
        }

        return l;
    }

    public static double runStep302(Object obj) {
        Object obj2 = obj;
        int i = Math.min(((TargetMotionHistory)obj).count526, 6);
        if (i < 3) {
            return -1.0;
        }

        double obj3 = 0.0;
        double d = 0.0;

        for (int i2 = 0; i2 < i; i2++) {
            int[] obj4 = ((TargetMotionHistory)obj2).countArray27;
            int i3 = Math.floorMod(((TargetMotionHistory)obj2).count527 - 1 - i2, 8);
            int i4 = obj4[i3];
            double d2 = i4;
            obj3 += d2;
            double d3 = i4;
            double d4 = i4;
            double d5 = d3 * d4;
            d += d5;
        }

        double obj5 = i;
        double d6 = obj3 / obj5;
        double d7 = i;
        double d8 = d / d7;
        double d9 = d6 * d6;
        double d10 = d8 - d9;
        double d11 = Math.sqrt(Math.max(0.0, d10));
        int i5 = d6 != 3.0 ? (!Double.isNaN(d6) && !Double.isNaN(3.0) ? Double.compare(d6, 3.0) : -1) : 0;
        if (i5 >= 0) {
            int obj6 = d6 != 40.0 ? (!Double.isNaN(d6) && !Double.isNaN(40.0) ? Double.compare(d6, 40.0) : 1) : 0;
            if (obj6 <= 0) {
                double obj7 = d11 / d6;
                int i6 = obj7 != 0.35 ? (!Double.isNaN(obj7) && !Double.isNaN(0.35) ? Double.compare(obj7, 0.35) : 1) : 0;
                if (i6 < 0) {
                    return d6;
                }
            }
        }

        return -1.0;
    }

    public static void execStep876(Object obj, long l, double d, double d2, double d3, boolean flag, double d4, double d5) {
        if (Double.isFinite(d) && Double.isFinite(d2) && Double.isFinite(d3)) {
            int obj2 = ((TargetMotionHistory)obj).count524;
            label39:
            if (obj2 > 0) {
                int obj3 = calcNum68(obj, 0);
                long l2 = ((TargetMotionHistory)obj).stampArray4[obj3];
                if (Long.compare(l, l2) <= 0) {
                    return;
                }

                double obj4 = ((TargetMotionHistory)obj).coordArray[obj3];
                double d6 = calcScalar42(d - obj4);
                double d7 = ((TargetMotionHistory)obj).coordArray2[obj3];
                double d8 = calcScalar42(d2 - d7);
                double d9 = d6 + d8;
                double d10 = ((TargetMotionHistory)obj).coordArray3[obj3];
                double d11 = calcScalar42(d3 - d10);
                double d12 = Math.sqrt(d9 + d11);
                long l3 = ((TargetMotionHistory)obj).stampArray4[obj3];
                if (Long.compare(l - l3, 5L) <= 0) {
                    int obj5 = d12 != 6.0 ? (!Double.isNaN(d12) && !Double.isNaN(6.0) ? Double.compare(d12, 6.0) : -1) : 0;
                    if (obj5 <= 0) {
                        break label39;
                    }
                }

                resetImpl(obj);
            }

            int obj6 = (((TargetMotionHistory)obj).count525 + 1) % 40;
            ((TargetMotionHistory)obj).count525 = obj6;
            double[] doubles = ((TargetMotionHistory)obj).coordArray;
            int i = ((TargetMotionHistory)obj).count525;
            doubles[i] = d;
            double[] doubles2 = ((TargetMotionHistory)obj).coordArray2;
            int i2 = ((TargetMotionHistory)obj).count525;
            doubles2[i2] = d2;
            double[] doubles3 = ((TargetMotionHistory)obj).coordArray3;
            int i3 = ((TargetMotionHistory)obj).count525;
            doubles3[i3] = d3;
            boolean[] flags = ((TargetMotionHistory)obj).enabledArray4;
            int i4 = ((TargetMotionHistory)obj).count525;
            flags[i4] = flag;
            long[] longs = ((TargetMotionHistory)obj).stampArray4;
            int i5 = ((TargetMotionHistory)obj).count525;
            longs[i5] = l;
            int i6 = Math.min(((TargetMotionHistory)obj).count524 + 1, 40);
            ((TargetMotionHistory)obj).count524 = i6;
            if (((TargetMotionHistory)obj).count524 >= 3) {
                execStep124(obj, l, d4, d5);
                execStep721(obj, l);
                execStep912(obj);
            }
        }
    }

    public static void execStep124(Object obj, long l, double d, double d2) {
        int obj2 = calcNum68(obj, 0);
        int i = calcNum68(obj, 1);
        double d3 = ((TargetMotionHistory)obj).coordArray[obj2];
        double d4 = ((TargetMotionHistory)obj).coordArray[i];
        double d5 = d3 - d4;
        double d6 = ((TargetMotionHistory)obj).coordArray3[obj2];
        double d7 = ((TargetMotionHistory)obj).coordArray3[i];
        double d8 = d6 - d7;
        double d9 = ((TargetMotionHistory)obj).coordArray[obj2] - d;
        double d10 = ((TargetMotionHistory)obj).coordArray3[obj2] - d2;
        double d11 = Math.hypot(d9, d10);
        int i2 = d11 != 0.001 ? (!Double.isNaN(d11) && !Double.isNaN(0.001) ? Double.compare(d11, 0.001) : 1) : 0;
        if (i2 >= 0) {
            double obj3 = -d10 / d11;
            double d12 = d5 * obj3;
            double d13 = d9 / d11;
            double d14 = d8 * d13;
            double d15 = d12 + d14;
            double d16 = Math.abs(d15);
            int i3 = d16 != 0.04 ? (!Double.isNaN(d16) && !Double.isNaN(0.04) ? Double.compare(d16, 0.04) : 1) : 0;
            if (i3 >= 0) {
                int obj4 = d15 != 0.0 ? (!Double.isNaN(d15) && !Double.isNaN(0.0) ? Double.compare(d15, 0.0) : -1) : 0;
                byte b;
                if (obj4 > 0) {
                    b = 1;
                } else {
                    b = -1;
                }

                label52: {
                    double obj5 = ((TargetMotionHistory)obj).coord105;
                    double d17 = Math.abs(d15);
                    double d18 = ((TargetMotionHistory)obj).coord105;
                    double d19 = (d17 - d18) * 0.3;
                    double d20 = obj5 + d19;
                    ((TargetMotionHistory)obj).coord105 = d20;
                    if (((TargetMotionHistory)obj).count528 != 0) {
                        int obj6 = ((TargetMotionHistory)obj).count528;
                        if (b != obj6) {
                            int obj7 = Long.compare(((TargetMotionHistory)obj).stamp157, 0L);
                            if (obj7 >= 0) {
                                long obj8 = ((TargetMotionHistory)obj).stamp157;
                                long l2 = l - obj8;
                                if (Long.compare(l2, 2L) >= 0 && Long.compare(l2, 60L) <= 0) {
                                    int[] obj9 = ((TargetMotionHistory)obj).countArray27;
                                    int i4 = ((TargetMotionHistory)obj).count527;
                                    int i5 = (int)l2;
                                    obj9[i4] = i5;
                                    int i6 = (((TargetMotionHistory)obj).count527 + 1) % 8;
                                    ((TargetMotionHistory)obj).count527 = i6;
                                    int i7 = ((TargetMotionHistory)obj).count526 + 1;
                                    ((TargetMotionHistory)obj).count526 = i7;
                                } else {
                                    ((TargetMotionHistory)obj).count526 = 0;
                                }
                            }

                            ((TargetMotionHistory)obj).stamp157 = l;
                            break label52;
                        }
                    }

                    if (Long.compare(((TargetMotionHistory)obj).stamp157, 0L) >= 0) {
                        long obj10 = ((TargetMotionHistory)obj).stamp157;
                        if (Long.compare(l - obj10, 60L) > 0) {
                            ((TargetMotionHistory)obj).count526 = 0;
                        }
                    }
                }

                ((TargetMotionHistory)obj).count528 = b;
            }
        }
    }

    public static double calcScalar29(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i = Math.min(((TargetMotionHistory)obj).count524, 5);
        double d = 0.0;
        double d2 = 0.0;

        for (int i2 = 0; i2 < i; i2++) {
            long[] obj5 = ((TargetMotionHistory)obj3).stampArray4;
            int i3 = calcNum68(obj3, i2);
            double d3 = obj5[i3];
            d += d3;
            int i4 = calcNum68(obj3, i2);
            double d4 = ((double[])obj4)[i4];
            d2 += d4;
        }

        double obj6 = i;
        double d5 = d / obj6;
        double d6 = i;
        double d7 = d2 / d6;
        double d8 = 0.0;
        double d9 = 0.0;

        for (int i5 = 0; i5 < i; i5++) {
            long[] obj7 = ((TargetMotionHistory)obj3).stampArray4;
            int i6 = calcNum68(obj3, i5);
            double d10 = obj7[i6] - d5;
            int i7 = calcNum68(obj3, i5);
            double d11 = ((double[])obj4)[i7] - d7;
            double d12 = d10 * d11;
            d8 += d12;
            double d13 = d10 * d10;
            d9 += d13;
        }

        int obj8 = d9 != 0.0 ? (!Double.isNaN(d9) && !Double.isNaN(0.0) ? Double.compare(d9, 0.0) : -1) : 0;
        double d14;
        if (obj8 > 0) {
            d14 = d8 / d9;
        } else {
            d14 = 0.0;
        }

        return d14;
    }

    public static double calcScalar42(double d) {
        return d * d;
    }

    public static int calcNum68(Object obj, int i) {
        return Math.floorMod(((TargetMotionHistory)obj).count525 - i, 40);
    }

    public static void execStep721(Object obj, long l) {
        int obj2 = calcNum68(obj, 0);
        int i = calcNum68(obj, 1);
        if (((TargetMotionHistory)obj).enabledArray4[i] && !((TargetMotionHistory)obj).enabledArray4[obj2]) {
            double obj3 = ((TargetMotionHistory)obj).coordArray2[obj2];
            double d = ((TargetMotionHistory)obj).coordArray2[i];
            double d2 = obj3 - d;
            int i2 = d2 != 0.1 ? (!Double.isNaN(d2) && !Double.isNaN(0.1) ? Double.compare(d2, 0.1) : 1) : 0;
            if (i2 >= 0) {
                if (Long.compare(((TargetMotionHistory)obj).stamp158, 0L) >= 0) {
                    long obj4 = ((TargetMotionHistory)obj).stamp158;
                    long l2 = l - obj4;
                    if (Long.compare(l2, 25L) <= 0) {
                        int[] obj5 = ((TargetMotionHistory)obj).countArray28;
                        int i3 = ((TargetMotionHistory)obj).count530;
                        int i4 = (int)l2;
                        obj5[i3] = i4;
                        int i5 = (((TargetMotionHistory)obj).count530 + 1) % 6;
                        ((TargetMotionHistory)obj).count530 = i5;
                        int i6 = ((TargetMotionHistory)obj).count529 + 1;
                        ((TargetMotionHistory)obj).count529 = i6;
                    } else {
                        ((TargetMotionHistory)obj).count529 = 0;
                    }
                }

                ((TargetMotionHistory)obj).stamp158 = l;
                return;
            }
        }
    }

    public static void execStep912(Object obj) {
        int obj2 = calcNum68(obj, 0);
        int i = calcNum68(obj, 1);
        int i2 = calcNum68(obj, 2);
        double d = ((TargetMotionHistory)obj).coordArray[obj2];
        double d2 = ((TargetMotionHistory)obj).coordArray[i];
        double d3 = d - d2;
        double d4 = ((TargetMotionHistory)obj).coordArray3[obj2];
        double d5 = ((TargetMotionHistory)obj).coordArray3[i];
        double d6 = d4 - d5;
        double d7 = ((TargetMotionHistory)obj).coordArray[i];
        double d8 = ((TargetMotionHistory)obj).coordArray[i2];
        double d9 = d7 - d8;
        double d10 = ((TargetMotionHistory)obj).coordArray3[i];
        double d11 = ((TargetMotionHistory)obj).coordArray3[i2];
        double d12 = d10 - d11;
        double d13 = Math.hypot(d3, d6);
        int i3 = d13 != 0.05 ? (!Double.isNaN(d13) && !Double.isNaN(0.05) ? Double.compare(d13, 0.05) : 1) : 0;
        if (i3 >= 0) {
            double obj3 = Math.hypot(d9, d12);
            int i4 = obj3 != 0.05 ? (!Double.isNaN(obj3) && !Double.isNaN(0.05) ? Double.compare(obj3, 0.05) : 1) : 0;
            if (i4 >= 0) {
                double obj5 = d9 * d6;
                double d14 = d12 * d3;
                double d15 = obj5 - d14;
                double d16 = d9 * d3;
                double d17 = d12 * d6;
                double d18 = d16 + d17;
                double d19 = Math.atan2(d15, d18);
                double d20 = ((TargetMotionHistory)obj).coord106;
                double d21 = ((TargetMotionHistory)obj).coord106;
                double d22 = (d19 - d21) * 0.35;
                double d23 = d20 + d22;
                ((TargetMotionHistory)obj).coord106 = d23;
                return;
            }
        }

        double obj4 = ((TargetMotionHistory)obj).coord106 * 0.6;
        ((TargetMotionHistory)obj).coord106 = obj4;
    }

    public interface GroundProbe {
        public double compute154(double d, double d2, double d3);
    }
}
