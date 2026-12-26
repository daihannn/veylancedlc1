package ru.veylance.client.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Random;

public final class AimStyleProfile {
    private static final double coord73 = 0.065;
    private static final double coord74 = 0.4;
    private static final double coord75 = 12.0;
    private static final double coord76 = 0.8;
    private static final double coord77 = 0.5;
    private static final double coord78 = 2.0;
    private double coord79 = 0.8;
    private double coord80;

    public synchronized double tremor() {
        return tremorImpl(this);
    }

    public synchronized int computeIndex85() {
        return runStep312(this);
    }

    public synchronized void process160(double d, double d2, double d3) {
        execStep868(this, d, d2, d3);
    }

    public double duration(double d) {
        return durationImpl(this, d);
    }

    public AimStyleProfile.Style resolveStyle(double d, Random rng) {
        return (AimStyleProfile.Style)resolveObject58(this, d, rng);
    }

    public synchronized void load(Path path) {
        loadImpl(this, path);
    }

    public void save(Path path) {
        saveImpl(this, path);
    }

    public static double durationImpl(Object instance, double d) {
        double obj = Math.pow(Math.max(0.2, d), 0.4);
        return 0.065 * obj;
    }

    public static void loadImpl(Object instance, Object obj) {
        Object obj2 = instance;
        Object obj3 = obj;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (Files.isRegularFile((Path)obj, linkOptionArr)) {
            try {
                Charset utf8 = StandardCharsets.UTF_8;
                JsonObject asJsonObject = JsonParser.parseString(Files.readString((Path)obj3, utf8)).getAsJsonObject();
                if (asJsonObject.has("tremor")) {
                    double asDouble = asJsonObject.get("tremor").getAsDouble();
                    if (Double.isFinite(asDouble)) {
                        double obj4 = Math.min(20.0, asDouble);
                        double d = Math.max(0.0, obj4);
                        ((AimStyleProfile)obj2).coord79 = d;
                    }
                }

                ((AimStyleProfile)obj2).coord80 = 0.0;
            } catch (Throwable failure) {
                if (!(failure instanceof Exception asJsonObject)) {
                    throw Exceptions.rethrow(failure);
                }
            }
        }

    }

    public static void saveImpl(Object instance, Object obj) {
        Object obj2 = instance;
        Object obj3 = obj;
        JsonObject jsonObject = new JsonObject();
        synchronized (instance) {
            Integer ex = 2;
            jsonObject.addProperty("version", ex);
            Double d = ((AimStyleProfile)obj2).coord79;
            jsonObject.addProperty("tremor", d);
            ((AimStyleProfile)obj2).coord80 = 0.0;
        }

        try {
            Path parent = ((Path)obj3).getParent();
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(parent, fileAttributeArr);
            String str = ((String.valueOf(((Path)obj3).getFileName())) + ".tmp");
            Path path = ((Path)obj3).resolveSibling(str);
            String str2 = jsonObject.toString();
            Charset utf8 = StandardCharsets.UTF_8;
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString(path, str2, utf8, openOptionArr);
            CopyOption[] copyOptionArr = new CopyOption[1];
            StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
            copyOptionArr[0] = replaceExisting;
            Files.move(path, (Path)obj3, copyOptionArr);
        } catch (Throwable failure) {
            if (!(failure instanceof Exception ex)) {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static double tremorImpl(Object instance) {
        double obj = ((AimStyleProfile)instance).coord79 * 0.5;
        return Math.min(2.0, obj);
    }

    public static void execStep868(Object obj, double d, double d2, double d3) {
        int obj2 = d3 != 0.0 ? (!Double.isNaN(d3) && !Double.isNaN(0.0) ? Double.compare(d3, 0.0) : -1) : 0;
        if (obj2 > 0) {
            int obj3 = d3 != 0.25 ? (!Double.isNaN(d3) && !Double.isNaN(0.25) ? Double.compare(d3, 0.25) : -1) : 0;
            if (obj3 <= 0 && Double.isFinite(d) && Double.isFinite(d2)) {
                double obj4 = Math.hypot(d, d2) / d3;
                int i = obj4 != 12.0 ? (!Double.isNaN(obj4) && !Double.isNaN(12.0) ? Double.compare(obj4, 12.0) : -1) : 0;
                if (i >= 0) {
                    return;
                }

                double obj5 = Math.exp(-d3 / 2.0);
                double d4 = 1.0 - obj5;
                double d5 = ((AimStyleProfile)obj).coord79;
                double d6 = ((AimStyleProfile)obj).coord79;
                double d7 = d5 * d6;
                double d8 = obj4 * obj4;
                double d9 = ((AimStyleProfile)obj).coord79;
                double d10 = ((AimStyleProfile)obj).coord79;
                double d11 = d9 * d10;
                double d12 = (d8 - d11) * d4;
                double d13 = Math.sqrt(d7 + d12);
                ((AimStyleProfile)obj).coord79 = d13;
                double d14 = ((AimStyleProfile)obj).coord80 + d3;
                ((AimStyleProfile)obj).coord80 = d14;
                return;
            }
        }
    }

    public static Object resolveObject58(Object obj, double d, Object obj2) {
        double obj3 = Math.exp(((Random)obj2).nextGaussian() * 0.15);
        double d2 = ((Random)obj2).nextGaussian() * 0.05;
        double d3 = 0.42 + d2;
        double d4 = ((Random)obj2).nextGaussian() * 0.04;
        double d5 = ((Random)obj2).nextFloat();
        int i = d5 != 0.15 ? (!Double.isNaN(d5) && !Double.isNaN(0.15) ? Double.compare(d5, 0.15) : 1) : 0;
        double d6;
        if (i < 0) {
            double obj4 = ((Random)obj2).nextFloat() * 0.05;
            d6 = 0.03 + obj4;
        } else {
            d6 = 0.0;
        }

        return new AimStyleProfile.Style(obj3, d3, d4, d6);
    }

    public static int runStep312(Object obj) {
        return (int)((AimStyleProfile)obj).coord80;
    }

    public record Style(double durationScale, double peakAt, double curvature, double overshoot) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText123((AimStyleProfile.Style)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum299((AimStyleProfile.Style)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public double durationScale() {
            return durationScaleImpl(this);
        }

        public double peakAt() {
            return peakAtImpl(this);
        }

        public double curvature() {
            return curvatureImpl(this);
        }

        public double overshoot() {
            return overshootImpl(this);
        }

        private static String buildText123(AimStyleProfile.Style style) {
            return RecordSupport.toString(
                style, AimStyleProfile.Style.class, "durationScale;peakAt;curvature;overshoot", "1:durationScale\n1:peakAt\n1:curvature\n1:overshoot"
            );
        }

        private static int calcNum299(AimStyleProfile.Style style) {
            return RecordSupport.hashCode(
                style, AimStyleProfile.Style.class, "durationScale;peakAt;curvature;overshoot", "1:durationScale\n1:peakAt\n1:curvature\n1:overshoot"
            );
        }

        private static boolean evalCheck547(AimStyleProfile.Style style, Object obj) {
            return RecordSupport.equals(
                style, obj, AimStyleProfile.Style.class, "durationScale;peakAt;curvature;overshoot", "1:durationScale\n1:peakAt\n1:curvature\n1:overshoot"
            );
        }

        public static double curvatureImpl(Object instance) {
            return ((AimStyleProfile.Style)instance).curvature;
        }

        public static double durationScaleImpl(Object instance) {
            return ((AimStyleProfile.Style)instance).durationScale;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck547((AimStyleProfile.Style)instance, obj);
        }

        public static double overshootImpl(Object instance) {
            return ((AimStyleProfile.Style)instance).overshoot;
        }

        public static double peakAtImpl(Object instance) {
            return ((AimStyleProfile.Style)instance).peakAt;
        }

    }
}
