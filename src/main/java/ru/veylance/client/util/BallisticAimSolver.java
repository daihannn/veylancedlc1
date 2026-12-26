package ru.veylance.client.util;


public final class BallisticAimSolver {
    public static final double coord81 = 0.99;
    public static final double coord82 = 0.05;
    public static final double coord83 = 200.0;
    private static final double coord84 = -89.0;
    private static final double coord85 = 89.0;

    private BallisticAimSolver() {
    }

    public static double measure28(double d, double d2) {
        return runStep233(d, d2);
    }

    public static double height(double d, double d2, double d3, double d4) {
        return heightImpl(d, d2, d3, d4);
    }

    public static BallisticAimSolver.Solution resolveSolution(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9) {
        if (evalCheck94(d)
            && evalCheck94(d2)
            && evalCheck94(d3)
            && evalCheck94(d4)
            && evalCheck94(d5)
            && evalCheck94(d6)
            && evalCheck94(d7)) {
            int obj = d4 != 0.0 ? (!Double.isNaN(d4) && !Double.isNaN(0.0) ? Double.compare(d4, 0.0) : 1) : 0;
            if (obj > 0) {
                int obj2 = d8 != 0.0 ? (!Double.isNaN(d8) && !Double.isNaN(0.0) ? Double.compare(d8, 0.0) : 1) : 0;
                if (obj2 > 0) {
                    int obj3 = d8 != 1.0 ? (!Double.isNaN(d8) && !Double.isNaN(1.0) ? Double.compare(d8, 1.0) : -1) : 0;
                    if (obj3 < 0) {
                        int obj4 = d9 != 0.0 ? (!Double.isNaN(d9) && !Double.isNaN(0.0) ? Double.compare(d9, 0.0) : 1) : 0;
                        if (obj4 >= 0) {
                            double obj5 = Math.hypot(d, d3);
                            int i = obj5 != 0.001 ? (!Double.isNaN(obj5) && !Double.isNaN(0.001) ? Double.compare(obj5, 0.001) : 1) : 0;
                            if (i < 0) {
                                return null;
                            }

                            double obj6 = d / obj5;
                            double d10 = d3 / obj5;
                            BallisticAimSolver.Shot shot = new BallisticAimSolver.Shot(obj6, d10, obj5, d2, d4, d5, d6, d7, d8, d9);
                            double d11 = -89.0;
                            double d12 = 89.0;

                            for (int i2 = 0; i2 < 80; i2++) {
                                double obj7 = (d12 - d11) / 3.0;
                                double d13 = d11 + obj7;
                                double d14 = (d12 - d11) / 3.0;
                                double d15 = d12 - d14;
                                double missResult4 = BallisticAimSolver.Shot.missImpl(shot, d13);
                                double missResult5 = BallisticAimSolver.Shot.missImpl(shot, d15);
                                int i3 = missResult4 != missResult5
                                    ? (!Double.isNaN(missResult4) && !Double.isNaN(missResult5) ? Double.compare(missResult4, missResult5) : 1)
                                    : 0;
                                if (i3 < 0) {
                                    d11 = d13;
                                } else {
                                    d12 = d15;
                                }
                            }

                            double obj8 = (d11 + d12) / 2.0;
                            double missResult = BallisticAimSolver.Shot.missImpl(shot, obj8);
                            int i4 = missResult != 0.0 ? (!Double.isNaN(missResult) && !Double.isNaN(0.0) ? Double.compare(missResult, 0.0) : -1) : 0;
                            if (i4 < 0) {
                                double negativeInfinity = Double.NEGATIVE_INFINITY;
                                int i5 = missResult != negativeInfinity
                                    ? (!Double.isNaN(missResult) && !Double.isNaN(negativeInfinity) ? Double.compare(missResult, negativeInfinity) : -1)
                                    : 0;
                                if (i5 == 0) {
                                    obj8 = Math.toDegrees(Math.atan2(d2, obj5));
                                }

                                return (BallisticAimSolver.Solution)(BallisticAimSolver.Shot.solutionImpl(shot, obj8, false));
                            }

                            double obj9 = -89.0;
                            double missResult2 = BallisticAimSolver.Shot.missImpl(shot, obj9);
                            int i6 = missResult2 != 0.0 ? (!Double.isNaN(missResult2) && !Double.isNaN(0.0) ? Double.compare(missResult2, 0.0) : -1) : 0;
                            if (i6 >= 0) {
                                return (BallisticAimSolver.Solution)(BallisticAimSolver.Shot.solutionImpl(shot, obj9, true));
                            }

                            for (int i7 = 0; i7 < 60; i7++) {
                                double obj10 = (obj9 + obj8) / 2.0;
                                double missResult3 = BallisticAimSolver.Shot.missImpl(shot, obj10);
                                int i8 = missResult3 != 0.0 ? (!Double.isNaN(missResult3) && !Double.isNaN(0.0) ? Double.compare(missResult3, 0.0) : 1) : 0;
                                if (i8 < 0) {
                                    obj9 = obj10;
                                } else {
                                    obj8 = obj10;
                                }
                            }

                            double obj11 = (obj9 + obj8) / 2.0;
                            return (BallisticAimSolver.Solution)(BallisticAimSolver.Shot.solutionImpl(shot, obj11, true));
                        }
                    }
                }
            }
        }

        return null;
        }

    public static double heightImpl(double d, double d2, double d3, double d4) {
        double obj = 1.0 - d3;
        double d5 = d4 / obj;
        double d6 = d + d5;
        double d7 = runStep233(d2, d3);
        double d8 = d6 * d7;
        double d9 = d5 * d2;
        return d8 - d9;
    }

    public static double runStep233(double d, double d2) {
        double obj = Math.pow(d2, d);
        double d3 = 1.0 - obj;
        double d4 = 1.0 - d2;
        return d3 / d4;
    }

    public static boolean evalCheck94(double d) {
        return Double.isFinite(d);
    }

    public record Shot(double ux, double uz, double distance, double dy, double speed, double mx, double my, double mz, double drag, double gravity) {
        public double miss(double d) {
            return missImpl(this, d);
        }

        public double ticks(double d) {
            return ticksImpl(this, d);
        }

        public double sideSine(double d) {
            return sideSineImpl(this, d);
        }

        public BallisticAimSolver.Solution solution(double d, boolean flag) {
            return (BallisticAimSolver.Solution)solutionImpl(this, d, flag);
        }

        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public double ux() {
            Object obj = this;
            return ((BallisticAimSolver.Shot)obj).ux;
                }

        public double uz() {
            Object obj = this;
            return ((BallisticAimSolver.Shot)obj).uz;
                }

        public double distance() {
            return distanceImpl(this);
        }

        public double dy() {
            Object obj = this;
            return ((BallisticAimSolver.Shot)obj).dy;
                }

        public double speed() {
            return speedImpl(this);
        }

        public double mx() {
            Object obj = this;
            return ((BallisticAimSolver.Shot)obj).mx;
                }

        public double my() {
            Object obj = this;
            return ((BallisticAimSolver.Shot)obj).my;
                }

        public double mz() {
            Object obj = this;
            return ((BallisticAimSolver.Shot)obj).mz;
                }

        public double drag() {
            Object instance = this;
            return ((BallisticAimSolver.Shot)instance).drag;
                }

        public double gravity() {
            Object instance = this;
            return ((BallisticAimSolver.Shot)instance).gravity;
                }

        private static String buildText65(BallisticAimSolver.Shot shot) {
            return RecordSupport.toString(
                shot,
                BallisticAimSolver.Shot.class,
                "ux;uz;distance;dy;speed;mx;my;mz;drag;gravity",
                "1:ux\n1:uz\n1:distance\n1:dy\n1:speed\n1:mx\n1:my\n1:mz\n1:drag\n1:gravity"
            );
        }

        private static int calcNum288(BallisticAimSolver.Shot shot) {
            return RecordSupport.hashCode(
                shot,
                BallisticAimSolver.Shot.class,
                "ux;uz;distance;dy;speed;mx;my;mz;drag;gravity",
                "1:ux\n1:uz\n1:distance\n1:dy\n1:speed\n1:mx\n1:my\n1:mz\n1:drag\n1:gravity"
            );
        }

        private static boolean evalCheck543(BallisticAimSolver.Shot shot, Object obj) {
            return RecordSupport.equals(
                shot,
                obj,
                BallisticAimSolver.Shot.class,
                "ux;uz;distance;dy;speed;mx;my;mz;drag;gravity",
                "1:ux\n1:uz\n1:distance\n1:dy\n1:speed\n1:mx\n1:my\n1:mz\n1:drag\n1:gravity"
            );
        }

        public static double distanceImpl(Object instance) {
            return ((BallisticAimSolver.Shot)instance).distance;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck543((BallisticAimSolver.Shot)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum288((BallisticAimSolver.Shot)instance);
        }

        public static double missImpl(Object instance, double d) {
            double ticksResult = ticksImpl(instance, d);
            if (Double.isNaN(ticksResult)) {
                return Double.NEGATIVE_INFINITY;
            }

            double speed = ((BallisticAimSolver.Shot)instance).speed;
            double d2 = Math.sin(Math.toRadians(d));
            double d3 = speed * d2;
            double my = ((BallisticAimSolver.Shot)instance).my;
            double d4 = d3 + my;
            double drag = ((BallisticAimSolver.Shot)instance).drag;
            double gravity = ((BallisticAimSolver.Shot)instance).gravity;
            double d5 = BallisticAimSolver.height(d4, ticksResult, drag, gravity);
            double dy = ((BallisticAimSolver.Shot)instance).dy;
            return d5 - dy;
        }

        public static double sideSineImpl(Object instance, double d) {
            double obj = -((BallisticAimSolver.Shot)instance).mx;
            double uz = ((BallisticAimSolver.Shot)instance).uz;
            double d2 = obj * uz;
            double mz = ((BallisticAimSolver.Shot)instance).mz;
            double ux = ((BallisticAimSolver.Shot)instance).ux;
            double d3 = mz * ux;
            double d4 = d2 + d3;
            int i = d != 1.0E-6 ? (!Double.isNaN(d) && !Double.isNaN(1.0E-6) ? Double.compare(d, 1.0E-6) : 1) : 0;
            if (i > 0) {
                double obj2 = Math.abs(d4);
                int i2 = obj2 != d ? (!Double.isNaN(obj2) && !Double.isNaN(d) ? Double.compare(obj2, d) : -1) : 0;
                if (i2 < 0) {
                    return -d4 / d;
                }
            }

            return Double.longBitsToDouble(9221120237041090560L);
        }

        public static Object solutionImpl(Object instance, double d, boolean flag) {
            double speed = ((BallisticAimSolver.Shot)instance).speed;
            double d2 = Math.cos(Math.toRadians(d));
            double d3 = speed * d2;
            double sideSineResult = sideSineImpl(instance, d3);
            if (Double.isNaN(sideSineResult)) {
                sideSineResult = 0.0;
            }

            double obj = sideSineResult * sideSineResult;
            double d4 = Math.sqrt(1.0 - obj);
            double ux = ((BallisticAimSolver.Shot)instance).ux;
            double d5 = d4 * ux;
            double uz = ((BallisticAimSolver.Shot)instance).uz;
            double d6 = sideSineResult * uz;
            double d7 = d5 - d6;
            double uz2 = ((BallisticAimSolver.Shot)instance).uz;
            double d8 = d4 * uz2;
            double ux2 = ((BallisticAimSolver.Shot)instance).ux;
            double d9 = sideSineResult * ux2;
            double d10 = d8 + d9;
            float f = (float)Math.toDegrees(Math.atan2(-d7, d10));
            double ticksResult = ticksImpl(instance, d);
            float f2 = (float)(-d);
            if (Double.isNaN(ticksResult)) {
                ticksResult = 200.0;
            }

            return new BallisticAimSolver.Solution(f, f2, ticksResult, flag);
        }

        public static double speedImpl(Object instance) {
            return ((BallisticAimSolver.Shot)instance).speed;
        }

        public static double ticksImpl(Object instance, double d) {
            double speed = ((BallisticAimSolver.Shot)instance).speed;
            double d2 = Math.cos(Math.toRadians(d));
            double d3 = speed * d2;
            double sideSineResult = sideSineImpl(instance, d3);
            if (Double.isNaN(sideSineResult)) {
                return Double.longBitsToDouble(9221120237041090560L);
            }

            double obj = sideSineResult * sideSineResult;
            double d4 = Math.sqrt(1.0 - obj);
            double d5 = d3 * d4;
            double mx = ((BallisticAimSolver.Shot)instance).mx;
            double ux = ((BallisticAimSolver.Shot)instance).ux;
            double d6 = mx * ux;
            double mz = ((BallisticAimSolver.Shot)instance).mz;
            double uz = ((BallisticAimSolver.Shot)instance).uz;
            double d7 = mz * uz;
            double d8 = d6 + d7;
            double d9 = d5 + d8;
            int i = d9 != 1.0E-6 ? (!Double.isNaN(d9) && !Double.isNaN(1.0E-6) ? Double.compare(d9, 1.0E-6) : 1) : 0;
            if (i <= 0) {
                return Double.longBitsToDouble(9221120237041090560L);
            }

            double obj2 = ((BallisticAimSolver.Shot)instance).distance / d9;
            double drag = ((BallisticAimSolver.Shot)instance).drag;
            double d10 = 1.0 - drag;
            double d11 = obj2 * d10;
            int i2 = d11 != 1.0 ? (!Double.isNaN(d11) && !Double.isNaN(1.0) ? Double.compare(d11, 1.0) : -1) : 0;
            if (i2 >= 0) {
                return Double.longBitsToDouble(9221120237041090560L);
            }

            double obj3 = Math.log(1.0 - d11);
            double d12 = Math.log(((BallisticAimSolver.Shot)instance).drag);
            double d13 = obj3 / d12;
            int i3 = d13 != 200.0 ? (!Double.isNaN(d13) && !Double.isNaN(200.0) ? Double.compare(d13, 200.0) : -1) : 0;
            if (i3 > 0) {
                d13 = Double.longBitsToDouble(9221120237041090560L);
            }

            return d13;
        }

        public static Object toStringImpl(Object instance) {
            return buildText65((BallisticAimSolver.Shot)instance);
        }

    }

    public record Solution(float yaw, float pitch, double ticks, boolean reachable) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public float yaw() {
            return yawImpl(this);
        }

        public float pitch() {
            return pitchImpl(this);
        }

        public double ticks() {
            return ticksImpl(this);
        }

        public boolean reachable() {
            Object instance = this;
            return ((BallisticAimSolver.Solution)instance).reachable;
                }

        private static String buildText93(BallisticAimSolver.Solution solution) {
            return RecordSupport.toString(solution, BallisticAimSolver.Solution.class, "yaw;pitch;ticks;reachable", "1:yaw\n1:pitch\n1:ticks\n1:reachable");
        }

        private static int calcNum278(BallisticAimSolver.Solution solution) {
            return RecordSupport.hashCode(solution, BallisticAimSolver.Solution.class, "yaw;pitch;ticks;reachable", "1:yaw\n1:pitch\n1:ticks\n1:reachable");
        }

        private static boolean evalCheck463(BallisticAimSolver.Solution solution, Object obj) {
            return RecordSupport.equals(solution, obj, BallisticAimSolver.Solution.class, "yaw;pitch;ticks;reachable", "1:yaw\n1:pitch\n1:ticks\n1:reachable");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck463((BallisticAimSolver.Solution)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum278((BallisticAimSolver.Solution)instance);
        }

        public static float pitchImpl(Object instance) {
            return ((BallisticAimSolver.Solution)instance).pitch;
        }

        public static double ticksImpl(Object instance) {
            return ((BallisticAimSolver.Solution)instance).ticks;
        }

        public static Object toStringImpl(Object instance) {
            return buildText93((BallisticAimSolver.Solution)instance);
        }

        public static float yawImpl(Object instance) {
            return ((BallisticAimSolver.Solution)instance).yaw;
        }
    }
}
