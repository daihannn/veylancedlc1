package ru.veylance.client.neuro;

import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.util.Mth;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class NeuralRotationReplay {
    private static final int MAX_SAMPLES = 60000;
    private final List samples;
    private int cursor;
    private int clipTicksRemaining;

    private NeuralRotationReplay(List samples) {
        this.samples = samples;
        boolean flag = samples.isEmpty();
        int i;
        if (flag) {
            i = 0;
        } else {
            ThreadLocalRandom obj = ThreadLocalRandom.current();
            int i2 = samples.size();
            i = obj.nextInt(i2);
        }

        this.cursor = i;
    }

    public static NeuralRotationReplay load(String name) {
        return (NeuralRotationReplay)loadImpl(name);
    }

    public boolean available() {
        return availableImpl(this);
    }

    public void blend(float[] delta, float yawError, float pitchError, double distance, boolean onTarget, float attackAgeTicks) {
        blendImpl(this, delta, yawError, pitchError, distance, onTarget, attackAgeTicks);
    }

    private static boolean lmb_load_0(Path path_arg) {
        Object path = path_arg;
        return ((Path)path).getFileName().toString().endsWith(".csv");
        }

    private static Predicate<Path> csvPathFilter() {
        return ((Predicate)((_p0) -> NeuralRotationReplay.readValue663((Path)_p0)));
    }

    public static boolean availableImpl(Object instance) {
        int obj = ((NeuralRotationReplay)instance).samples.size();
        return obj >= 40;
    }

    public static void blendImpl(Object instance, Object delta, float yawError, float pitchError, double distance, boolean onTarget, float attackAgeTicks) {
        boolean obj = onTarget;
        if (availableImpl(instance)) {
            if (((NeuralRotationReplay)instance).clipTicksRemaining <= 0) {
                int obj2 = attackAgeTicks != 2.5F ? (!Float.isNaN(attackAgeTicks) && !Float.isNaN(2.5F) ? Float.compare(attackAgeTicks, 2.5F) : 1) : 0;
                boolean flag = obj2 < 0;
                int i = selectClipStartImpl(instance, distance, onTarget, flag);
                ((NeuralRotationReplay)instance).cursor = i;
                int i2 = ThreadLocalRandom.current().nextInt(9, 31);
                ((NeuralRotationReplay)instance).clipTicksRemaining = i2;
            }

            List obj3 = ((NeuralRotationReplay)instance).samples;
            int i3 = ((NeuralRotationReplay)instance).cursor;
            Object obj4 = obj3.get(i3);
            NeuralRotationReplay.Sample sample = (NeuralRotationReplay.Sample)obj4;
            int i4 = ((NeuralRotationReplay)instance).cursor + 1;
            int i5 = ((NeuralRotationReplay)instance).samples.size();
            int i6 = i4 % i5;
            ((NeuralRotationReplay)instance).cursor = i6;
            int i7 = ((NeuralRotationReplay)instance).clipTicksRemaining - 1;
            ((NeuralRotationReplay)instance).clipTicksRemaining = i7;
            double d = yawError / 25.0F;
            double d2 = pitchError / 16.0F;
            float f = (float)Math.hypot(d, d2);
            float f2 = Math.min(1.0F, f);
            float f3 = (1.0F - f2) * 0.38F;
            float f4 = 0.18F + f3;
            float f5;
            if (obj) {
                f5 = 0.12F;
            } else {
                f5 = 0.0F;
            }

            float obj5 = Mth.clamp(f4 + f5, 0.18F, 0.64F);
            float f6 = NeuralRotationReplay.Sample.readDyaw(sample);
            float f7 = -18.0F;
            float f8 = Mth.clamp(f6, f7, 18.0F);
            float f9 = NeuralRotationReplay.Sample.readDpitch(sample);
            float f10 = -11.0F;
            float f11 = Mth.clamp(f9, f10, 11.0F);
            float f12 = Math.abs(yawError);
            int i8 = f12 != 8.0F ? (!Float.isNaN(f12) && !Float.isNaN(8.0F) ? Float.compare(f12, 8.0F) : -1) : 0;
            if (i8 > 0) {
                float obj6 = Math.signum(f8);
                float f13 = Math.signum(yawError);
                int i9 = obj6 != f13 ? (!Float.isNaN(obj6) && !Float.isNaN(f13) ? Float.compare(obj6, f13) : -1) : 0;
                if (i9 != 0) {
                    obj5 *= 0.45F;
                }
            }

            float obj7 = Math.abs(pitchError);
            int i10 = obj7 != 6.0F ? (!Float.isNaN(obj7) && !Float.isNaN(6.0F) ? Float.compare(obj7, 6.0F) : -1) : 0;
            if (i10 > 0) {
                float obj8 = Math.signum(f11);
                float f14 = Math.signum(pitchError);
                int i11 = obj8 != f14 ? (!Float.isNaN(obj8) && !Float.isNaN(f14) ? Float.compare(obj8, f14) : -1) : 0;
                if (i11 != 0) {
                    obj5 *= 0.55F;
                }
            }

            float obj9 = NeuralRotationModel.gcd();
            float f15 = ((float[])delta)[0];
            float f16 = quantizeDeltaImpl(Mth.lerp(obj5, f15, f8), obj9);
            ((float[])delta)[0] = f16;
            float f17 = ((float[])delta)[1];
            float f18 = quantizeDeltaImpl(Mth.lerp(obj5, f17, f11), obj9);
            ((float[])delta)[1] = f18;
        }
    }

    public static Object loadImpl(Object name) {
        ArrayList obj = new ArrayList();
        Path path = NeuralRotationModel.DATA_DIRECTORY;
        String str = (name + ".csv");
        Path path2 = path.resolve(str);
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (Files.isRegularFile(path2, linkOptionArr)) {
            NeuralRotationReplay.Sample.appendCsvSamplesImpl(path2, obj);
        } else {
            try {
                Path obj2 = NeuralRotationModel.DATA_DIRECTORY;
                FileAttribute[] fileAttributeArr = new FileAttribute[0];
                Files.createDirectories(obj2, fileAttributeArr);

                try (Stream stream = Files.list(NeuralRotationModel.DATA_DIRECTORY)) {
                    Predicate obj3 = csvPathFilter();

                    for (Object obj4 : stream.filter(obj3).sorted().toList()) {
                        NeuralRotationReplay.Sample.appendCsvSamplesImpl((Path)obj4, obj);
                        int i = obj.size();
                        char ch = '\uea60';
                        if (i >= ch) {
                            break;
                        }
                    }
                }
            } catch (Throwable $recoveredCaught7258) {
                if (!($recoveredCaught7258 instanceof Exception fileAttributeArr)) {
                    throw Exceptions.rethrow($recoveredCaught7258);
                }
            }
        }

        if (obj.size() > 60000) {
            int obj5 = obj.size() - 60000;
            obj.subList(0, obj5).clear();
        }

        List obj6 = List.copyOf(obj);
        return new NeuralRotationReplay(obj6);

    }

    public static int selectClipStartImpl(Object replay, double distance, boolean onTarget, boolean recentAttack) {
        Object obj = replay;
        double d = distance;
        boolean flag = onTarget;
        boolean flag2 = recentAttack;
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        int i = ((NeuralRotationReplay)replay).samples.size();
        int i2 = threadLocalRandom.nextInt(i);
        float f = Float.MAX_VALUE;
        int i3 = ((NeuralRotationReplay)replay).samples.size();
        int i4 = Math.min(320, i3);

        for (int i5 = 0; i5 < i4; i5++) {
            int obj2 = ((NeuralRotationReplay)obj).samples.size();
            int i6 = threadLocalRandom.nextInt(obj2);
            Object obj3 = ((NeuralRotationReplay)obj).samples.get(i6);
            NeuralRotationReplay.Sample sample = (NeuralRotationReplay.Sample)obj3;
            float f2 = (float)Math.abs(NeuralRotationReplay.Sample.readDistance4(sample) - d) * 0.18F;
            if (NeuralRotationReplay.Sample.readOnTarget(sample) != flag) {
                f2 += 1.2F;
            }

            if (NeuralRotationReplay.Sample.readAttack(sample) != flag2) {
                f2 += 0.8F;
            }

            float obj4 = Math.abs(NeuralRotationReplay.Sample.readDyaw(sample)) - 16.0F;
            float f3 = Math.max(0.0F, obj4) * 0.06F;
            float f4 = f2 + f3;
            int i7 = f4 != f ? (!Float.isNaN(f4) && !Float.isNaN(f) ? Float.compare(f4, f) : 1) : 0;
            if (i7 < 0) {
                f = f4;
                i2 = i6;
            }
        }

        return i2;
    }

    public static float quantizeDeltaImpl(float delta, float gcd) {
        float obj = delta;
        int i = gcd != 0.0F ? (!Float.isNaN(gcd) && !Float.isNaN(0.0F) ? Float.compare(gcd, 0.0F) : -1) : 0;
        if (i > 0) {
            obj = Math.round(delta / gcd) * gcd;
        }

        return obj;
    }

    public static boolean readValue663(Path path) {
        return lmb_load_0(path);
    }

    public record Sample(float dyaw, float dpitch, double distance, boolean onTarget, boolean attack) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(recordToString((NeuralRotationReplay.Sample)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return recordHashCode((NeuralRotationReplay.Sample)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public float dyaw() {
            Object instance = this;
            return ((NeuralRotationReplay.Sample)instance).dyaw;
                }

        public float dpitch() {
            Object instance = this;
            return ((NeuralRotationReplay.Sample)instance).dpitch;
                }

        public double distance() {
            return distanceImpl(this);
        }

        public boolean onTarget() {
            Object instance = this;
            return ((NeuralRotationReplay.Sample)instance).onTarget;
                }

        public boolean attack() {
            return attackImpl(this);
        }

        private static String recordToString(NeuralRotationReplay.Sample sample) {
            return RecordSupport.toString(
                sample, NeuralRotationReplay.Sample.class, "dyaw;dpitch;distance;onTarget;attack", "1:dyaw\n1:dpitch\n1:distance\n1:onTarget\n1:attack"
            );
        }

        private static int recordHashCode(NeuralRotationReplay.Sample sample) {
            return RecordSupport.hashCode(
                sample, NeuralRotationReplay.Sample.class, "dyaw;dpitch;distance;onTarget;attack", "1:dyaw\n1:dpitch\n1:distance\n1:onTarget\n1:attack"
            );
        }

        private static boolean recordEquals(NeuralRotationReplay.Sample sample, Object other) {
            return RecordSupport.equals(
                sample, other, NeuralRotationReplay.Sample.class, "dyaw;dpitch;distance;onTarget;attack", "1:dyaw\n1:dpitch\n1:distance\n1:onTarget\n1:attack"
            );
        }

        public static float readDyaw(NeuralRotationReplay.Sample sample) {
            return sample.dyaw;
        }

        public static float readDpitch(NeuralRotationReplay.Sample sample) {
            return sample.dpitch;
        }

        public static boolean attackImpl(Object instance) {
            return ((NeuralRotationReplay.Sample)instance).attack;
        }

        public static double distanceImpl(Object instance) {
            return ((NeuralRotationReplay.Sample)instance).distance;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((NeuralRotationReplay.Sample)instance, other);
        }

        public static double readDistance4(NeuralRotationReplay.Sample sample) {
            return sample.distance;
        }

        public static boolean readOnTarget(NeuralRotationReplay.Sample sample) {
            return sample.onTarget;
        }

        public static boolean readAttack(NeuralRotationReplay.Sample sample) {
            return sample.attack;
        }

        public static void appendCsvSamplesImpl(Object path, Object samples) {
            Object obj = path;
            Object obj2 = samples;

            try {
                Charset obj3 = StandardCharsets.UTF_8;

                try (Stream stream = Files.lines((Path)obj, obj3)) {
                    for (Object obj4 : stream.toList()) {
                        String obj5 = (String)obj4;
                        if (!obj5.isBlank() && !obj5.startsWith("t,")) {
                            String[] obj6 = obj5.split(",");
                            if (Array.getLength(obj6) >= 21) {
                                try {
                                    float obj7 = Float.parseFloat(obj6[5]);
                                    float f = Float.parseFloat(obj6[6]);
                                    double d = Double.parseDouble(obj6[14]);
                                    boolean flag = parseCsvBooleanImpl(obj6[16]);
                                    boolean flag2 = parseCsvBooleanImpl(obj6[17]);
                                    if (Float.isFinite(obj7) && Float.isFinite(f) && Double.isFinite(d)) {
                                        NeuralRotationReplay.Sample obj8 = new NeuralRotationReplay.Sample(obj7, f, d, flag, flag2);
                                        ((List)obj2).add(obj8);
                                    }
                                } catch (RuntimeException var18x) {
                                }
                            }
                        }
                    }
                }
            } catch (Throwable $recoveredCaught15448) {
                if (!($recoveredCaught15448 instanceof Exception stream)) {
                    throw Exceptions.rethrow($recoveredCaught15448);
                }
            }


        }

        public static boolean parseCsvBooleanImpl(Object text) {
            return "1".equals(text) || "true".equalsIgnoreCase((String)text);
        }
    }
}
