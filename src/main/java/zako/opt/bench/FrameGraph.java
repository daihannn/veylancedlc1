package zako.opt.bench;

import java.util.Arrays;
import lombok.Generated;
import net.minecraft.network.chat.Component;
import zako.opt.Canvas;

public final class FrameGraph {
    private static final long LABEL_NS = 500000000L;
    public static final int SMOOTH = -12940742;
    public static final int STUTTER = -3110374;
    public static final int BIG_STUTTER = -5222358;
    private static final long[] frames = new long[1024];
    private static final long[] sorted = new long[1024];
    private static final int[] RECTS = new int[5120];
    private static long lastLabel;
    private static Component fps = Component.empty();
    private static Component frame = Component.empty();

    public static void draw(Canvas c, int x, int bottom, int width, int height) {
        c.fill(x, bottom - height, x + width, bottom, -2569296);
        int n = Bench.lastFrames(frames, Math.min(width, frames.length));
        if (n != 0) {
            System.arraycopy(frames, 0, sorted, 0, n);
            Arrays.sort(sorted, 0, n);
            double median = Math.max(sorted[n / 2], 1L);
            int q = 0;

            for (int i = 0; i < n; i++) {
                double ratio = frames[i] / median;
                int h = (int)Math.max(1.0, Math.min(height, ratio / 3.0 * height));
                int column = x + width - n + i;
                q = Canvas.rect(RECTS, q, column, bottom - h, column + 1, bottom, ratio >= 2.5 ? -5222358 : (ratio >= 1.5 ? -3110374 : -12940742));
            }

            c.fills(RECTS, n);
        }
    }

    public static Component fps() {
        long now = System.nanoTime();
        if (now - lastLabel >= 500000000L) {
            lastLabel = now;
            double recent = Bench.recentFps();
            long tenths = recent > 0.0 ? Math.round(10000.0 / recent) : 0L;
            fps = Component.translatable("zakoopt.bench.fps", Math.round(recent));
            frame = Component.translatable("zakoopt.bench.frame", tenths / 10L, tenths % 10L);
        }

        return fps;
    }

    public static Component frame() {
        return frame;
    }

    @Generated
    private FrameGraph() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
