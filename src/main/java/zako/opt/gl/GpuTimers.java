package zako.opt.gl;

import it.unimi.dsi.fastutil.objects.Object2LongLinkedOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Supplier;
import lombok.Generated;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL15C;
import zako.opt.DebugInfo;
import zako.opt.DebugToggle;
import zako.opt.bench.ProgressScreen;

public final class GpuTimers {
    private static final int SLOTS = 4;
    private static final int MARKS = 64;
    private static boolean supported;
    private static boolean checked;
    private static boolean active;
    private static boolean shown;
    private static int slot;
    private static final int[][] queries = new int[4][];
    private static final String[][] names = new String[4][64];
    private static final int[] counts = new int[4];
    private static final boolean[] pending = new boolean[4];
    private static final Object2LongLinkedOpenHashMap<String> totals = new Object2LongLinkedOpenHashMap<>();
    private static long frameTotal;
    private static long frames;
    private static long windowStart;
    private static long lastFrameNs;
    private static long cpuFrameNs;
    private static long cpuFrames;
    private static double utilization = -1.0;
    private static List<String> lines = List.of();

    public static List<String> lines() {
        return shown ? lines : List.of();
    }

    public static double utilization() {
        return utilization;
    }

    public static void beginFrame() {
        boolean f3 = DebugToggle.visible();
        active = (f3 || ProgressScreen.open()) && supported();
        shown = active && f3;
        if (!active) {
            lastFrameNs = 0L;
        } else {
            long now = System.nanoTime();
            if (lastFrameNs != 0L) {
                cpuFrameNs = cpuFrameNs + (now - lastFrameNs);
                cpuFrames++;
            }

            lastFrameNs = now;
            slot = (slot + 1) % 4;
            harvest(slot);
            counts[slot] = 0;
            mark("before world");
        }
    }

    public static void mark(String name) {
        if (active && counts[slot] != (shown ? 64 : 1)) {
            if (counts[slot] > 0) {
                GL15C.glEndQuery(35007);
            }

            int i = counts[slot]++;
            names[slot][i] = name;
            GL15C.glBeginQuery(35007, queries[slot][i]);
        }
    }

    public static void endFrame() {
        if (active) {
            if (counts[slot] > 0) {
                GL15C.glEndQuery(35007);
            }

            pending[slot] = true;
            active = false;
            window();
        }
    }

    public static void vanilla(double gpuUtilization) {
        utilization = gpuUtilization;
    }

    public static boolean supported() {
        if (!checked) {
            checked = true;

            try {
                supported = GL.getCapabilities().OpenGL33 || GL.getCapabilities().GL_ARB_timer_query;
            } catch (IllegalStateException failure) {
                supported = false;
            }

            if (supported) {
                for (int s = 0; s < 4; s++) {
                    queries[s] = new int[64];
                    GL15C.glGenQueries(queries[s]);
                }
            }
        }

        return supported;
    }

    private static void harvest(int s) {
        if (pending[s]) {
            pending[s] = false;
            int n = counts[s];
            if (n != 0 && GL15C.glGetQueryObjecti(queries[s][n - 1], 34919) != 0) {
                for (int i = 0; i < n; i++) {
                    long ns = Integer.toUnsignedLong(GL15C.glGetQueryObjecti(queries[s][i], 34918));
                    totals.addTo(names[s][i], ns);
                    frameTotal += ns;
                }

                frames++;
            }
        }
    }

    private static void window() {
        long now = System.nanoTime();
        if (windowStart == 0L) {
            windowStart = now;
        }

        if (now - windowStart >= 500000000L && frames != 0L) {
            utilization = cpuFrames == 0L ? 0.0 : Math.min(100.0, (double)frameTotal / frames * 100.0 / ((double)cpuFrameNs / cpuFrames));
            if (shown) {
                formatLines();
            }

            totals.clear();
            cpuFrames = 0L;
            cpuFrameNs = 0L;
            frames = 0L;
            frameTotal = 0L;
            windowStart = now;
        }
    }

    private static void formatLines() {
        List<Entry<String, Long>> sorted = new ArrayList<>(totals.entrySet());
        sorted.sort(Entry.<String, Long>comparingByValue().reversed());
        List<String> parts = new ArrayList<>();

        for (Entry<String, Long> e : sorted) {
            double ms = e.getValue().longValue() / 1000000.0 / frames;
            if (ms >= 0.05) {
                parts.add("%s %.2f".formatted(e.getKey(), ms));
            }
        }

        List<String> outx = new ArrayList<>();
        StringBuilder line = new StringBuilder("GPU %.2f ms/frame:".formatted(frameTotal / 1000000.0 / frames));

        for (String part : parts) {
            if (line.length() + part.length() > 110) {
                outx.add(line.toString());
                line = new StringBuilder(" ");
            }

            line.append(' ').append(part).append(',');
        }

        outx.add(line.substring(0, line.length() - 1));
        lines = outx;
    }

    @Generated
    private GpuTimers() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    static {
        DebugInfo.EXTRA.add((java.util.function.Supplier<java.util.List<String>>)(java.util.function.Supplier<?>)((Supplier)(() -> GpuTimers.lines())));
    }

}
