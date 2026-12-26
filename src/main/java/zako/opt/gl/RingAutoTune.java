package zako.opt.gl;

import java.util.Arrays;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RingAutoTune {
    @Generated
    private static final Logger log = LoggerFactory.getLogger("zakoopt");
    private static final long FIRST_DELAY = 3000000000L;
    private static final long NOISY_RETRY = 10000000000L;
    private static final long WINDOW = 250000000L;
    private static final int WINDOWS = 25;
    private static final int SKIP = 5;
    private static final double MIN_GAIN = 0.98;
    private static final double MAX_SPREAD = 0.1;
    private static final double[] MEANS = new double[25];
    private static final boolean BENCH = "second".equals(System.getProperty("zakobench.monitor"));
    private static boolean testing;
    private static boolean done;
    private static boolean keep;
    private static long result;
    private static long delay = 3000000000L;
    private static long calmSince;
    private static Object level;
    private static long last;
    private static long windowStart;
    private static int window;
    private static int frames;
    private static long sum;

    public static boolean ringAllowed() {
        return testing ? window % 2 == 1 : keep;
    }

    public static String status() {
        return done ? (keep ? "on" : "off") + " (" + result + "% frame time)" : (testing ? "testing" : "test pending");
    }

    public static void frame() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && !done) {
            long now = System.nanoTime();
            long dt = now - last;
            last = now;
            if (mc.level != null && mc.level == level && (mc.mouseHandler.isMouseGrabbed() || BENCH)) {
                if (!testing) {
                    if (now - calmSince >= delay) {
                        testing = true;
                        window = 0;
                        frames = 0;
                        sum = 0L;
                        windowStart = now;
                    }
                } else {
                    if (++frames > 5) {
                        sum += dt;
                    }

                    if (now - windowStart >= 250000000L) {
                        MEANS[window++] = (double)sum / Math.max(1, frames - 5);
                        frames = 0;
                        sum = 0L;
                        windowStart = now;
                        if (window == 25) {
                            decide();
                            testing = false;
                            calmSince = now;
                        }
                    }
                }
            } else {
                level = mc.level;
                testing = false;
                calmSince = now;
            }
        }
    }

    private static void decide() {
        double[] ratios = new double[12];

        for (int i = 1; i < 24; i += 2) {
            ratios[i / 2] = MEANS[i] / ((MEANS[i - 1] + MEANS[i + 1]) / 2.0);
        }

        Arrays.sort(ratios);
        double median = ratios[ratios.length / 2];
        double spread = ratios[ratios.length * 3 / 4] - ratios[ratios.length / 4];
        if (spread > 0.1) {
            delay = 10000000000L;
            log.info("Immediate ring test too noisy (spread {}), retrying later", Math.round(spread * 100.0));
        } else {
            keep = median < 0.98;
            result = Math.round(median * 100.0);
            done = true;
            log.info("Immediate ring test: {}% frame time with it -> {}", Math.round(median * 100.0), keep ? "kept" : "off");
        }
    }

    @Generated
    private RingAutoTune() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
