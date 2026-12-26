package zako.opt.bench;

import com.sun.management.OperatingSystemMXBean;
import com.sun.management.ThreadMXBean;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;
import lombok.Generated;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import zako.opt.Canvas;

public final class MemoryGraph {
    private static final long SAMPLE_NS = 250000000L;
    private static final long LABEL_NS = 500000000L;
    private static final long GARBAGE_NS = 1000000000L;
    private static final int HISTORY = 512;
    private static final int[] RECTS = new int[7680];
    public static final int HEAP = -13997408;
    public static final int NATIVE = -3900902;
    public static final int GC = -5728128;
    private static final float[] used = new float[512];
    private static final float[] committed = new float[512];
    private static final float[] process = new float[512];
    private static final boolean[] gc = new boolean[512];
    private static final List<GarbageCollectorMXBean> GCS = ManagementFactory.getGarbageCollectorMXBeans();
    static final OperatingSystemMXBean OS;
    private static int samples;
    private static long lastSample;
    private static long lastLabel;
    private static long lastGarbage;
    private static long gcCount;
    private static long gcAtGarbage;
    private static long allocated;
    private static int garbageFrames;
    private static final ThreadMXBean THREADS;
    private static Component label;
    private static Component garbage;

    public static void reset() {
        samples = 0;
        lastSample = 0L;
        lastGarbage = 0L;
        gcCount = -1L;
        gcAtGarbage = -1L;
        allocated = -1L;
        garbageFrames = 0;
        label = Component.empty();
        garbage = Component.empty();
    }

    private static long allocatedBytes() {
        try {
            return THREADS == null ? -1L : THREADS.getCurrentThreadAllocatedBytes();
        } catch (UnsupportedOperationException failure) {
            return -1L;
        }
    }

    public static void frame(long now) {
        garbageFrames++;
        if (now - lastSample >= 250000000L) {
            lastSample = now;
            Runtime rt = Runtime.getRuntime();
            long count = 0L;

            for (GarbageCollectorMXBean bean : GCS) {
                count += Math.max(0L, bean.getCollectionCount());
            }

            int ix = samples & 511;
            used[ix] = (float)(rt.totalMemory() - rt.freeMemory()) / 1048576.0F;
            committed[ix] = (float)rt.totalMemory() / 1048576.0F;
            process[ix] = OS == null ? 0.0F : (float)OS.getCommittedVirtualMemorySize() / 1048576.0F;
            gc[ix] = gcCount >= 0L && count != gcCount;
            gcCount = count;
            samples++;
            if (now - lastLabel >= 500000000L) {
                lastLabel = now;
                label = Component.translatable(
                    "zakoopt.bench.memory",
                    Component.literal(String.valueOf((int)used[ix])).withColor(-13997408),
                    String.valueOf(rt.maxMemory() >> 20),
                    OS == null ? Component.literal("?") : size(Math.max(0.0F, process[ix] - committed[ix])).withColor(-3900902)
                );
            }

            if (now - lastGarbage >= 1000000000L) {
                long bytes = allocatedBytes();
                String rate = allocated >= 0L && bytes >= 0L && garbageFrames != 0
                    ? String.valueOf(Math.round((bytes - allocated) / 1024.0 / garbageFrames))
                    : "—";
                Component gcs = gcAtGarbage < 0L ? Component.literal("—") : times(count - gcAtGarbage);
                allocated = bytes;
                garbageFrames = 0;
                gcAtGarbage = count;
                lastGarbage = now;
                garbage = Component.translatable("zakoopt.bench.garbage", rate, gcs);
            }
        }
    }

    public static Component label() {
        return label;
    }

    public static Component garbage() {
        return garbage;
    }

    public static void draw(Canvas c, int x, int bottom, int width, int height) {
        c.fill(x, bottom - height, x + width, bottom, -2569296);
        int n = Math.min(samples, Math.min(width, 512));
        float scale = 1.0F;

        for (int k = samples - n; k < samples; k++) {
            int i = k & 511;
            scale = Math.max(scale, Math.max(committed[i], process[i] - committed[i]));
        }

        int q = 0;

        for (int k = samples - n; k < samples; k++) {
            int i = k & 511;
            int cx = x + width - (samples - k);
            if (gc[i]) {
                q = Canvas.rect(RECTS, q, cx, bottom - height, cx + 1, bottom, -5728128);
            }

            q = Canvas.rect(RECTS, q, cx, y(bottom, height, used[i], scale), cx + 1, bottom, -13997408);
            if (OS != null) {
                int ny = y(bottom, height, process[i] - committed[i], scale);
                q = Canvas.rect(RECTS, q, cx, ny, cx + 1, ny + 1, -3900902);
            }
        }

        c.fills(RECTS, q / 5);
    }

    private static int y(int bottom, int height, float mb, float scale) {
        return bottom - Math.max(1, Math.min(height, Math.round(mb / scale * height)));
    }

    private static MutableComponent size(float mb) {
        long tenths = Math.round(mb / 102.4);
        return mb < 1024.0F ? Component.translatable("zakoopt.bench.mb", (int)mb) : Component.translatable("zakoopt.bench.gb", tenths / 10L, tenths % 10L);
    }

    private static Component times(long n) {
        String form = n == 1L
            ? "once"
            : (n % 10L == 1L && n % 100L != 11L ? "one" : (n % 10L >= 2L && n % 10L <= 4L && (n % 100L < 12L || n % 100L > 14L) ? "few" : "many"));
        return Component.translatable("zakoopt.bench.times." + form, n);
    }

    @Generated
    private MemoryGraph() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    static {
        OS = ManagementFactory.getOperatingSystemMXBean() instanceof OperatingSystemMXBean os ? os : null;
        gcCount = -1L;
        gcAtGarbage = -1L;
        allocated = -1L;
        THREADS = ManagementFactory.getThreadMXBean() instanceof ThreadMXBean threads ? threads : null;
        label = Component.empty();
        garbage = Component.empty();
    }
}
