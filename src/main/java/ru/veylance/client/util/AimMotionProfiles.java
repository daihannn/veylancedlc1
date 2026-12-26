package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Random;
import java.util.function.DoubleUnaryOperator;
import java.util.function.Supplier;
import java.util.stream.DoubleStream;

public final class AimMotionProfiles {
    public static final double MAX_YAW_STEP = 87.48002;
    public static final double MAX_PITCH_STEP = 21.3000014;
    public static final double MAX_YAW_ACCELERATION = 69.955752;
    public static final double MAX_PITCH_ACCELERATION = 20.4;
    public static final double MAX_YAW_JERK = 89.1643825;
    public static final double MAX_PITCH_JERK = 32.1;
    private static final AimMotionProfiles.Profile[] PROFILES;
    private static final Object selectionWeights;

    public static AimMotionProfiles.Profile get(int index) {
        return (AimMotionProfiles.Profile)getImpl(index);
    }

    public static int select(Random random, double angle, double distance, double speed, double targetSpeed, int previousIndex) {
        return selectImpl(random, angle, distance, speed, targetSpeed, previousIndex);
    }

    private static double[] cumulative(double[] samples_arg, boolean absolute) {
        Object samples = samples_arg;
        Object obj = samples;
        boolean flag = absolute;
        int i = Array.getLength(samples) + 1;
        double[] doubles = new double[i];
        int i2 = 0;

        while (true) {
            int length = Array.getLength(obj);
            if (i2 >= length) {
                return (double[])(doubles);
            }

            int obj2 = i2 + 1;
            double d = doubles[i2];
            double d2;
            if (flag) {
                d2 = Math.abs(((double[])obj)[i2]);
            } else {
                d2 = ((double[])obj)[i2];
            }

            double obj3 = d + d2;
            doubles[obj2] = obj3;
            i2++;
        }

        }

    private static double interpolate(double[] samples_arg, double tick) {
        Object samples = samples_arg;
        double obj = Math.min(Array.getLength(samples) - 1, tick);
        double d = Math.max(0.0, obj);
        int i = (int)d;
        int i2 = Array.getLength(samples) - 1;
        double d2;
        if (i == i2) {
            d2 = ((double[])samples)[i];
        } else {
            double obj2 = ((double[])samples)[i];
            int i3 = i + 1;
            double d3 = ((double[])samples)[i3];
            double d4 = ((double[])samples)[i];
            double d5 = d3 - d4;
            double d6 = i;
            double d7 = d - d6;
            double d8 = d5 * d7;
            d2 = obj2 + d8;
        }

        return d2;

        }

    private static double differencePeak(double[] samples_arg, int order) {
        Object samples = samples_arg;
        int obj = order;
        int i = Array.getLength(samples) + order + 1;
        double[] doubles = Arrays.copyOf((double[])samples, i);

        for (int i2 = 0; i2 < obj; i2++) {
            double obj2 = 0.0;
            int i3 = 0;

            while (true) {
                int length = Array.getLength(doubles);
                if (i3 >= length) {
                    break;
                }

                double obj3 = doubles[i3];
                double d = doubles[i3] - obj2;
                doubles[i3] = d;
                obj2 = obj3;
                i3++;
            }
        }

        DoubleStream obj4 = Arrays.stream(doubles);
        DoubleUnaryOperator doubleUnaryOperator = absoluteValueOperator();
        return obj4.map(doubleUnaryOperator).max().orElse(0.0);

        }

    private AimMotionProfiles() {
    }

    private static double[] lmb_static_0() {
        int length = Array.getLength(PROFILES);
        return (double[])(new double[length]);

        }

    private static DoubleUnaryOperator absoluteValueOperator() {
        return ((DoubleUnaryOperator)((_p0) -> Math.abs(_p0)));
    }

    private static Supplier<double[]> weightBufferFactory() {
        return ((Supplier)(() -> AimMotionProfiles.readValue541()));
    }

    public static double[] readValue253(double[] doubles, boolean flag) {
        return cumulative(doubles, flag);
    }

    public static double readValue326(double[] doubles, int i) {
        return differencePeak(doubles, i);
    }

    public static double readValue1007(double[] doubles, double d) {
        return interpolate(doubles, d);
    }

    public static Object getImpl(int index) {
        return PROFILES[index];
    }

    public static int selectImpl(Object random, double angle, double distance, double speed, double targetSpeed, int previousIndex) {
        double obj = angle;
        double d = distance;
        double d2 = speed;
        double d3 = targetSpeed;
        int i = previousIndex;
        Object obj2 = ((ThreadLocal)selectionWeights).get();
        double[] doubles = (double[])obj2;
        double d4 = 0.0;
        int i2 = 0;

        while (true) {
            int length = Array.getLength(PROFILES);
            if (i2 >= length) {
                double obj5 = ((Random)random).nextDouble() * d4;
                int i4 = 0;

                while (true) {
                    int length2 = Array.getLength(doubles);
                    if (i4 >= length2) {
                        return 0;
                    }

                    double obj6 = doubles[i4];
                    double d21 = obj5 - obj6;
                    obj5 = d21;
                    int i5 = d21 != 0.0 ? (!Double.isNaN(d21) && !Double.isNaN(0.0) ? Double.compare(d21, 0.0) : 1) : 0;
                    if (i5 <= 0) {
                        double obj7 = doubles[i4];
                        int i6 = obj7 != 0.0 ? (!Double.isNaN(obj7) && !Double.isNaN(0.0) ? Double.compare(obj7, 0.0) : -1) : 0;
                        if (i6 > 0) {
                            return i4;
                        }
                    }

                    i4++;
                }
            }

            Object obj3 = PROFILES[i2];
            double d5 = obj + 1.0;
            double d6 = AimMotionProfiles.Profile.angleImpl(obj3) + 1.0;
            double d7 = Math.abs(Math.log(d5 / d6)) * 2.5;
            double ticksResult = AimMotionProfiles.Profile.ticksImpl(obj3);
            int i3 = obj != 45.0 ? (!Double.isNaN(obj) && !Double.isNaN(45.0) ? Double.compare(obj, 45.0) : -1) : 0;
            double d8;
            if (i3 > 0) {
                d8 = 0.12;
            } else {
                d8 = 0.055;
            }

            double obj4 = ticksResult * d8;
            double d9 = d7 + obj4;
            double d10 = AimMotionProfiles.Profile.readDistance3((AimMotionProfiles.Profile)obj3);
            double d11 = Math.abs(d - d10) * 0.035;
            double d12 = d9 + d11;
            double d13 = AimMotionProfiles.Profile.readSpeed2((AimMotionProfiles.Profile)obj3);
            double d14 = Math.abs(d2 - d13) * 0.3;
            double d15 = d12 + d14;
            double d16 = AimMotionProfiles.Profile.readTargetSpeed2((AimMotionProfiles.Profile)obj3);
            double d17 = Math.abs(d3 - d16) * 0.3;
            double d18 = d15 + d17;
            double d19;
            if (i2 == i) {
                d19 = 0.0;
            } else {
                d19 = Math.exp(-d18 * 4.0);
            }

            doubles[i2] = d19;
            double d20 = doubles[i2];
            d4 += d20;
            i2++;
        }

    }

    public static double[] readValue541() {
        return lmb_static_0();
    }

    static {
        AimMotionProfiles.Profile[] profiles = new AimMotionProfiles.Profile[36];
        double[] doubles = new double[]{1.7995605, 8.850098, 3.0002441};
        double[] doubles2 = new double[]{-0.8999939, -5.8499928, 0.2999992};
        AimMotionProfiles.Profile profile = new AimMotionProfiles.Profile(0.0139691, 0.2433168, 0.1259618, doubles, doubles2);
        profiles[0] = profile;
        double[] doubles3 = new double[]{3.4484863, 8.248779, 2.848877};
        double[] doubles4 = new double[]{0.300003, -0.1500015, 0.1500015};
        AimMotionProfiles.Profile profile2 = new AimMotionProfiles.Profile(0.6626662, 0.1951833, 0.1598904, doubles3, doubles4);
        profiles[1] = profile2;
        double[] doubles5 = new double[]{2.8486328, 6.449951, 1.9499512};
        double[] doubles6 = new double[]{1.2000122, -3.1500092, -19.649998};
        AimMotionProfiles.Profile profile3 = new AimMotionProfiles.Profile(0.1437468, 0.2128454, 0.1321699, doubles5, doubles6);
        profiles[2] = profile3;
        double[] doubles7 = new double[]{11.8498535, 18.29956, 8.850342};
        double[] doubles8 = new double[]{-13.050003, -10.800002, -0.3000002};
        AimMotionProfiles.Profile profile4 = new AimMotionProfiles.Profile(1.0549441, 0.1579389, 0.1932233, doubles7, doubles8);
        profiles[3] = profile4;
        double[] doubles9 = new double[]{0.4494629, 4.9501953, 13.950195, 12.150391};
        double[] doubles10 = new double[]{5.7000046, 7.799999, 11.099991, 2.4000015};
        AimMotionProfiles.Profile profile5 = new AimMotionProfiles.Profile(0.0444214, 0.2381783, 0.1236088, doubles9, doubles10);
        profiles[4] = profile5;
        double[] doubles11 = new double[]{8.399414, 19.799316, 9.300293};
        double[] doubles12 = new double[]{-1.9499931, -2.9999943, -5.700001};
        AimMotionProfiles.Profile profile6 = new AimMotionProfiles.Profile(0.6575918, 0.2079108, 0.1765167, doubles11, doubles12);
        profiles[5] = profile6;
        double[] doubles13 = new double[]{1.7993164, 14.549805, 22.948486, 18.599121};
        double[] doubles14 = new double[]{0.0, -0.7500038, -8.85, -11.100004};
        AimMotionProfiles.Profile profile7 = new AimMotionProfiles.Profile(1.7771862, 0.179293, 0.1524484, doubles13, doubles14);
        profiles[6] = profile7;
        double[] doubles15 = new double[]{9.0, 36.450684, 22.950928, 5.8498535};
        double[] doubles16 = new double[]{-2.2499962, -0.7499981, 4.649994, 2.5499954};
        AimMotionProfiles.Profile profile8 = new AimMotionProfiles.Profile(1.2899411, 0.1710833, 0.1907092, doubles15, doubles16);
        profiles[7] = profile8;
        double[] doubles17 = new double[]{0.7495117, 4.048584, 14.099609, 34.198486, 4.7993164};
        double[] doubles18 = new double[]{2.4000168, 3.450016, 2.4000092, -16.199997, -16.35};
        AimMotionProfiles.Profile profile9 = new AimMotionProfiles.Profile(0.2544348, 0.0816732, 0.0, doubles17, doubles18);
        profiles[8] = profile9;
        double[] doubles19 = new double[]{37.80005, 54.0, 32.699463};
        double[] doubles20 = new double[]{-14.549988, -4.199997, -4.500002};
        AimMotionProfiles.Profile profile10 = new AimMotionProfiles.Profile(0.6597578, 0.1078408, 0.1722421, doubles19, doubles20);
        profiles[9] = profile10;
        double[] doubles21 = new double[]{26.250488, 57.0, 41.70117, 40.35083};
        double[] doubles22 = new double[]{-6.5999947, -9.449982, -2.099987, 2.250019};
        AimMotionProfiles.Profile profile11 = new AimMotionProfiles.Profile(0.0, 0.1278689, 0.1238136, doubles21, doubles22);
        profiles[10] = profile11;
        double[] doubles23 = new double[]{1.8007812, 25.5, 84.599365, 52.50049};
        double[] doubles24 = new double[]{8.10001, 11.100018, -9.599991, -8.849979};
        AimMotionProfiles.Profile profile12 = new AimMotionProfiles.Profile(0.4573524, 0.1501831, 0.2333689, doubles23, doubles24);
        profiles[11] = profile12;
        double[] doubles25 = new double[]{3.2999878, 5.550003, 0.8999786};
        double[] doubles26 = new double[]{3.899999, 7.950001, 5.250002};
        AimMotionProfiles.Profile profile13 = new AimMotionProfiles.Profile(1.1312111, 0.4370151, 0.2513514, doubles25, doubles26);
        profiles[12] = profile13;
        double[] doubles27 = new double[]{3.0000305, 11.25, 1.3500061};
        double[] doubles28 = new double[]{0.2999992, 2.699995, 1.3499966};
        AimMotionProfiles.Profile profile14 = new AimMotionProfiles.Profile(1.5189835, 0.1574177, 0.0567001, doubles27, doubles28);
        profiles[13] = profile14;
        double[] doubles29 = new double[]{2.3999977, 4.5, 1.9500008};
        double[] doubles30 = new double[]{-0.8999977, -1.4999962, 0.2999992};
        AimMotionProfiles.Profile profile15 = new AimMotionProfiles.Profile(1.9059171, 0.0480018, 0.2234077, doubles29, doubles30);
        profiles[14] = profile15;
        double[] doubles31 = new double[]{7.6500244, 15.150024, 8.400024};
        double[] doubles32 = new double[]{0.9000092, -3.4500008, -9.299999};
        AimMotionProfiles.Profile profile16 = new AimMotionProfiles.Profile(1.8613813, 0.0, 0.3105348, doubles31, doubles32);
        profiles[15] = profile16;
        double[] doubles33 = new double[]{4.8000183, 8.549957, 8.550018, 2.8500366};
        double[] doubles34 = new double[]{-10.800001, -1.0500011, 3.6000023, 5.1000004};
        AimMotionProfiles.Profile profile17 = new AimMotionProfiles.Profile(1.0271773, 0.1775186, 0.1615187, doubles33, doubles34);
        profiles[16] = profile17;
        double[] doubles35 = new double[]{1.6500244, 6.8999634, 19.649963, 0.4500122};
        double[] doubles36 = new double[]{1.0499992, -6.6000023, -15.450003, 0.4499989};
        AimMotionProfiles.Profile profile18 = new AimMotionProfiles.Profile(0.9665977, 0.0773969, 0.1592862, doubles35, doubles36);
        profiles[17] = profile18;
        double[] doubles37 = new double[]{3.899994, 13.199951, 28.949982, 17.699982};
        double[] doubles38 = new double[]{0.1499996, 1.7999992, 4.649994, 1.5000038};
        AimMotionProfiles.Profile profile19 = new AimMotionProfiles.Profile(0.7850009, 0.1712541, 0.1030369, doubles37, doubles38);
        profiles[18] = profile19;
        double[] doubles39 = new double[]{4.9499817, 29.100037, 10.200012, 1.2000122, 5.100006};
        double[] doubles40 = new double[]{-2.5500011, -19.200003, -29.850004, -17.250004, -10.799999};
        AimMotionProfiles.Profile profile20 = new AimMotionProfiles.Profile(2.6609281, 0.2623268, 0.0187257, doubles39, doubles40);
        profiles[19] = profile20;
        double[] doubles41 = new double[]{19.650002, 35.850014, 24.450005, 6.5999985};
        double[] doubles42 = new double[]{-1.0499992, 0.0, 2.25, -0.7499981};
        AimMotionProfiles.Profile profile21 = new AimMotionProfiles.Profile(0.8267778, 0.1800141, 0.1858962, doubles41, doubles42);
        profiles[20] = profile21;
        double[] doubles43 = new double[]{13.649963, 43.950012, 62.100098, 12.150024};
        double[] doubles44 = new double[]{5.3999996, 7.199999, 6.9000053, -1.9500008};
        AimMotionProfiles.Profile profile22 = new AimMotionProfiles.Profile(0.3008718, 0.1494448, 0.0358085, doubles43, doubles44);
        profiles[21] = profile22;
        double[] doubles45 = new double[]{8.399998, 40.50001, 71.09999, 42.600006, 5.25};
        double[] doubles46 = new double[]{-3.300003, -6.1500053, -5.0999994, -1.1999989, 0.4499989};
        AimMotionProfiles.Profile profile23 = new AimMotionProfiles.Profile(1.548491, 0.2325113, 0.2868069, doubles45, doubles46);
        profiles[22] = profile23;
        double[] doubles47 = new double[]{5.699997, 32.549995, 44.850014, 16.050003};
        double[] doubles48 = new double[]{-0.5999985, -7.199997, -13.500008, -7.5};
        AimMotionProfiles.Profile profile24 = new AimMotionProfiles.Profile(0.6695054, 0.0596471, 0.0, doubles47, doubles48);
        profiles[23] = profile24;
        double[] doubles49 = new double[]{2.1, 6.15, 1.65};
        double[] doubles50 = new double[]{1.65, -4.5, -19.05};
        AimMotionProfiles.Profile profile25 = new AimMotionProfiles.Profile(1.7952, 0.0, 0.0, doubles49, doubles50);
        profiles[24] = profile25;
        double[] doubles51 = new double[]{2.4, 5.25, 0.75};
        double[] doubles52 = new double[]{0.6, 0.9, 0.75};
        AimMotionProfiles.Profile profile26 = new AimMotionProfiles.Profile(1.652, 0.0, 0.0, doubles51, doubles52);
        profiles[25] = profile26;
        double[] doubles53 = new double[]{3.75, 10.8, 4.2};
        double[] doubles54 = new double[]{1.65, 2.25, -2.1};
        AimMotionProfiles.Profile profile27 = new AimMotionProfiles.Profile(2.2941, 0.0, 0.0, doubles53, doubles54);
        profiles[26] = profile27;
        double[] doubles55 = new double[]{2.5493, 13.5, 8.2495};
        double[] doubles56 = new double[]{3.0, 7.8, 8.4};
        AimMotionProfiles.Profile profile28 = new AimMotionProfiles.Profile(1.7447, 0.0, 0.0, doubles55, doubles56);
        profiles[27] = profile28;
        double[] doubles57 = new double[]{4.35, 21.7499, 17.4};
        double[] doubles58 = new double[]{1.2, -4.65, -3.6};
        AimMotionProfiles.Profile profile29 = new AimMotionProfiles.Profile(1.0583, 0.0, 0.0, doubles57, doubles58);
        profiles[28] = profile29;
        double[] doubles59 = new double[]{8.4, 13.65, 2.7};
        double[] doubles60 = new double[]{1.05, 3.0, -2.25};
        AimMotionProfiles.Profile profile30 = new AimMotionProfiles.Profile(0.3869, 0.0, 0.0, doubles59, doubles60);
        profiles[29] = profile30;
        double[] doubles61 = new double[]{14.2502, 29.5498, 15.3};
        double[] doubles62 = new double[]{-3.9, 2.4, 3.0};
        AimMotionProfiles.Profile profile31 = new AimMotionProfiles.Profile(0.5198, 0.0, 0.0, doubles61, doubles62);
        profiles[30] = profile31;
        double[] doubles63 = new double[]{2.1, 24.9, 23.55, 4.2};
        double[] doubles64 = new double[]{0.15, -18.9, -12.15, -2.4};
        AimMotionProfiles.Profile profile32 = new AimMotionProfiles.Profile(0.16835, 0.0, 0.0, doubles63, doubles64);
        profiles[31] = profile32;
        double[] doubles65 = new double[]{3.3, 21.3, 34.65, 16.35};
        double[] doubles66 = new double[]{1.35, 5.7, 5.7, 3.9};
        AimMotionProfiles.Profile profile33 = new AimMotionProfiles.Profile(1.5607, 0.0, 0.0, doubles65, doubles66);
        profiles[32] = profile33;
        double[] doubles67 = new double[]{13.8, 15.3, 54.0001, 51.15, 2.25};
        double[] doubles68 = new double[]{-9.0, 3.9, 12.0, 2.85, 1.65};
        AimMotionProfiles.Profile profile34 = new AimMotionProfiles.Profile(1.2772, 0.0, 0.0, doubles67, doubles68);
        profiles[33] = profile34;
        double[] doubles69 = new double[]{9.75, 15.0005, 73.6504, 68.25, 16.0503};
        double[] doubles70 = new double[]{0.3, 2.25, -1.35, 4.8, 4.2};
        AimMotionProfiles.Profile profile35 = new AimMotionProfiles.Profile(1.0524, 0.0, 0.0, doubles69, doubles70);
        profiles[34] = profile35;
        double[] doubles71 = new double[]{4.3496, 27.6006, 45.4497, 26.9995};
        double[] doubles72 = new double[]{1.95, 12.0, 6.3, 0.15};
        AimMotionProfiles.Profile profile36 = new AimMotionProfiles.Profile(0.2562, 0.0, 0.0, doubles71, doubles72);
        profiles[35] = profile36;
        PROFILES = profiles;
        ThreadLocal selectionWeights2 = ThreadLocal.withInitial(weightBufferFactory());
        selectionWeights = selectionWeights2;
    }

    public static final class Profile {
        private final int ticks;
        private final double distance;
        private final double speed;
        private final double targetSpeed;
        private final double[] yawCumulative;
        private final double[] pitchCumulative;
        private final double[] signedPitchCumulative;
        private final double angle;
        private final double pitchMagnitude;
        private final double netPitch;
        private final double peakYaw;
        private final double peakPitch;
        private final double accelerationYaw;
        private final double accelerationPitch;
        private final double jerkYaw;
        private final double jerkPitch;

        public Profile(double d, double d2, double d3, double[] doubles, double[] doubles2) {
            this.ticks = Array.getLength(doubles);
            this.distance = d;
            this.speed = d2;
            this.targetSpeed = d3;
            this.yawCumulative = AimMotionProfiles.readValue253(doubles, true);
            this.pitchCumulative = AimMotionProfiles.readValue253(doubles2, true);
            this.signedPitchCumulative = AimMotionProfiles.readValue253(doubles2, false);
            double[] yawCumulative = this.yawCumulative;
            int length = Array.getLength(doubles);
            this.angle = yawCumulative[length];
            double[] pitchCumulative = this.pitchCumulative;
            int length2 = Array.getLength(doubles2);
            this.pitchMagnitude = pitchCumulative[length2];
            double[] signedPitchCumulative = this.signedPitchCumulative;
            int length3 = Array.getLength(doubles2);
            this.netPitch = signedPitchCumulative[length3];
            this.peakYaw = AimMotionProfiles.readValue326(doubles, 0);
            this.peakPitch = AimMotionProfiles.readValue326(doubles2, 0);
            this.accelerationYaw = AimMotionProfiles.readValue326(doubles, 1);
            this.accelerationPitch = AimMotionProfiles.readValue326(doubles2, 1);
            this.jerkYaw = AimMotionProfiles.readValue326(doubles, 2);
            this.jerkPitch = AimMotionProfiles.readValue326(doubles2, 2);

        }

        public int ticks() {
            return ticksImpl(this);
        }

        public double angle() {
            return angleImpl(this);
        }

        public double pitchMagnitude() {
            return pitchMagnitudeImpl(this);
        }

        public double peakYaw() {
            return peakYawImpl(this);
        }

        public double peakPitch() {
            return peakPitchImpl(this);
        }

        public double accelerationYaw() {
            return accelerationYawImpl(this);
        }

        public double accelerationPitch() {
            return accelerationPitchImpl(this);
        }

        public double jerkYaw() {
            return jerkYawImpl(this);
        }

        public double jerkPitch() {
            return jerkPitchImpl(this);
        }

        public double yawProgress(double tick) {
            return yawProgressImpl(this, tick);
        }

        public double pitchProgress(double tick) {
            return pitchProgressImpl(this, tick);
        }

        public double pitchArc(double tick) {
            return pitchArcImpl(this, tick);
        }

        public static double accelerationPitchImpl(Object instance) {
            return ((AimMotionProfiles.Profile)instance).accelerationPitch;
        }

        public static double accelerationYawImpl(Object instance) {
            return ((AimMotionProfiles.Profile)instance).accelerationYaw;
        }

        public static double angleImpl(Object instance) {
            return ((AimMotionProfiles.Profile)instance).angle;
        }

        public static double jerkPitchImpl(Object instance) {
            return ((AimMotionProfiles.Profile)instance).jerkPitch;
        }

        public static double jerkYawImpl(Object instance) {
            return ((AimMotionProfiles.Profile)instance).jerkYaw;
        }

        public static double peakPitchImpl(Object instance) {
            return ((AimMotionProfiles.Profile)instance).peakPitch;
        }

        public static double peakYawImpl(Object instance) {
            return ((AimMotionProfiles.Profile)instance).peakYaw;
        }

        public static double pitchArcImpl(Object instance, double tick) {
            double obj = AimMotionProfiles.readValue1007(((AimMotionProfiles.Profile)instance).signedPitchCumulative, tick);
            double netPitch = ((AimMotionProfiles.Profile)instance).netPitch;
            double yawProgressResult = yawProgressImpl(instance, tick);
            double d = netPitch * yawProgressResult;
            double d2 = obj - d;
            double angle = ((AimMotionProfiles.Profile)instance).angle;
            return d2 / angle;
        }

        public static double pitchMagnitudeImpl(Object instance) {
            return ((AimMotionProfiles.Profile)instance).pitchMagnitude;
        }

        public static double pitchProgressImpl(Object instance, double tick) {
            double pitchMagnitude = ((AimMotionProfiles.Profile)instance).pitchMagnitude;
            int i = pitchMagnitude != 0.01 ? (!Double.isNaN(pitchMagnitude) && !Double.isNaN(0.01) ? Double.compare(pitchMagnitude, 0.01) : 1) : 0;
            double d;
            if (i < 0) {
                d = yawProgressImpl(instance, tick);
            } else {
                double obj = AimMotionProfiles.readValue1007(((AimMotionProfiles.Profile)instance).pitchCumulative, tick);
                double pitchMagnitude2 = ((AimMotionProfiles.Profile)instance).pitchMagnitude;
                d = obj / pitchMagnitude2;
            }

            return d;
        }

        public static int ticksImpl(Object instance) {
            return ((AimMotionProfiles.Profile)instance).ticks;
        }

        public static double yawProgressImpl(Object instance, double tick) {
            double obj = AimMotionProfiles.readValue1007(((AimMotionProfiles.Profile)instance).yawCumulative, tick);
            double angle = ((AimMotionProfiles.Profile)instance).angle;
            return obj / angle;
        }

        public static double readDistance3(AimMotionProfiles.Profile profile) {
            return profile.distance;
        }

        public static double readSpeed2(AimMotionProfiles.Profile profile) {
            return profile.speed;
        }

        public static double readTargetSpeed2(AimMotionProfiles.Profile profile) {
            return profile.targetSpeed;
        }
    }

}
