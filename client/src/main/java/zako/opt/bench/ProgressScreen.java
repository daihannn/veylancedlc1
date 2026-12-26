package zako.opt.bench;

import java.lang.management.ManagementFactory;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import zako.opt.Canvas;
import zako.opt.DebugToggle;
import zako.opt.Panel;
import zako.opt.ZakoOptConfig;

public class ProgressScreen extends Panel {
    static final int WIDTH = 300;
    static final int FRAMES = 24;
    static final int MEMORY = 16;
    static final int TRACK = -2964314;
    static final float LEGEND = 0.75F;
    private static final long LOAD_NS = 500000000L;
    private static final int[] FRAME_COLORS = new int[]{-12940742, -3110374, -5222358};
    private static final Component[] FRAME_LEGEND = new Component[]{
        Component.translatable("zakoopt.bench.legend.smooth"),
        Component.translatable("zakoopt.bench.legend.stutter"),
        Component.translatable("zakoopt.bench.legend.big_stutter")
    };
    private static final int[] MEMORY_COLORS = new int[]{-13997408, -5728128, -3900902};
    private static final Component[] MEMORY_LEGEND = new Component[]{
        Component.translatable("zakoopt.bench.legend.heap"),
        Component.translatable("zakoopt.bench.legend.gc"),
        Component.translatable("zakoopt.bench.legend.native")
    };
    private static final Component CPU = Component.translatable("zakoopt.bench.cpu");
    private static final Component GPU = Component.translatable("zakoopt.bench.gpu");
    private static final Component MEMORY_TITLE = Component.translatable("zakoopt.bench.memory.title");
    private static final Component NONE = Component.literal("—");
    private static long lastLoad;
    private static long painted;
    private static long lastCpuNs;
    private static double cpu = -1.0;
    private static double gpu = -1.0;
    private static Component cpuText = NONE;
    private static Component gpuText = NONE;

    public ProgressScreen() {
        super(Component.translatable("zakoopt.bench.title"));
    }

    public static boolean open() {
        return System.nanoTime() - painted < 2000000000L;
    }

    protected Component stage() {
        return Bench.status().stage();
    }

    protected Component note() {
        return Bench.status().note();
    }

    protected int percent() {
        return Bench.status().percent();
    }

    protected Component hint() {
        return Component.translatable("zakoopt.bench.hands");
    }

    @Override
    protected boolean overScene() {
        return true;
    }

    @Override
    protected void paint(Canvas c) {
        painted = System.nanoTime();
        if (!DebugToggle.visible()) {
            load();
            int w = Math.min(300, this.width - 16);
            int inner = w - 16;
            int frameRows = this.legendRows(FRAME_LEGEND, inner);
            int memoryRows = this.legendRows(MEMORY_LEGEND, inner);
            int h = 153 + 8 * (frameRows + memoryRows);
            int y = Math.max(8, Math.min(this.height / 2 - h / 2, this.height - 78 - h));
            int l = 16;
            this.frame(c, 8, y, 8 + w, y + h);
            Component note = this.note();
            int noteWidth = this.font.width(note);
            FormattedCharSequence stage = this.firstLine(this.stage(), noteWidth > 0 ? inner - noteWidth - 6 : inner);
            c.text(stage, l, y + 6, -15068148);
            if (noteWidth > 0) {
                c.text(note, l + this.font.width(stage) + 6, y + 6, -8754606);
            }

            if (this.percent() >= 0) {
                c.fill(l, y + 18, l + inner, y + 22, -3556450);
                c.fill(l, y + 18, l + inner * Math.min(this.percent(), 100) / 100, y + 22, -12940742);
            }

            Component fps = FrameGraph.fps();
            c.text(fps, l, y + 26, -15068148, 2.0F);
            c.text(FrameGraph.frame(), l + 2 * this.font.width(fps) + 6, y + 33, -8754606);
            int row = y + 46 + 24;
            FrameGraph.draw(c, l, row, inner, 24);
            row = this.legend(c, l, row + 3, inner, FRAME_LEGEND, FRAME_COLORS) + 1;
            int half = (inner - 10) / 2;
            this.load(c, l, row, half, CPU, cpu, cpuText);
            this.load(c, l + inner - half, row, half, GPU, gpu, gpuText);
            row += 11;
            int titleWidth = this.font.width(MEMORY_TITLE);
            c.text(MEMORY_TITLE, l, row, -8754606);
            c.fill(l + titleWidth + 4, row + 4, l + inner, row + 5, -2569296);
            row += 28;
            MemoryGraph.draw(c, l, row, inner, 16);
            row = this.legend(c, l, row + 3, inner, MEMORY_LEGEND, MEMORY_COLORS) + 1;
            c.text(MemoryGraph.label(), l, row, -13753320);
            c.text(MemoryGraph.garbage(), l, row + 10, -8754606);
            c.text(this.firstLine(this.hint(), inner), l, row + 21, -6254470);
        }
    }

    private static void load() {
        long now = System.nanoTime();
        if (now - lastLoad >= 500000000L) {
            long cpuNs = ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();
            cpu = lastLoad != 0L && lastCpuNs > 0L && cpuNs >= 0L ? (cpuNs - lastCpuNs) * 100.0 / (now - lastLoad) : -1.0;
            lastCpuNs = cpuNs;
            lastLoad = now;
            gpu = GpuLoad.get();
            cpuText = percentText(cpu);
            gpuText = percentText(gpu);
        }
    }

    private static Component percentText(double value) {
        return value < 0.0 ? NONE : Component.literal(Math.round(Math.min(value, 100.0)) + "%");
    }

    private void load(Canvas c, int x, int y, int width, Component name, double value, Component text) {
        int bar = x + this.font.width(name) + 4;
        int end = x + width - this.font.width("100%") - 4;
        c.text(name, x, y, -13753320);
        c.fill(bar, y + 1, end, y + 6, -2964314);
        if (value > 0.0) {
            c.fill(bar, y + 1, bar + (int)((end - bar) * Math.min(value, 100.0) / 100.0), y + 6, -12940742);
        }

        c.text(text, x + width - this.font.width(text), y, -13753320);
    }

    private int legendRows(Component[] names, int width) {
        int rows = 1;
        int at = 0;

        for (Component name : names) {
            int item = 6 + (int)Math.ceil(this.font.width(name) * 0.75F);
            if (at > 0 && at + item > width) {
                rows++;
                at = 0;
            }

            at += item + 6;
        }

        return rows;
    }

    private int legend(Canvas c, int x, int y, int width, Component[] names, int[] colors) {
        int at = 0;

        for (int i = 0; i < names.length; i++) {
            int item = 6 + (int)Math.ceil(this.font.width(names[i]) * 0.75F);
            if (at > 0 && at + item > width) {
                y += 8;
                at = 0;
            }

            c.fill(x + at, y + 1, x + at + 4, y + 5, colors[i]);
            c.text(names[i], x + at + 6, y, -8754606, 0.75F);
            at += item + 6;
        }

        return y + 8;
    }

    protected void modToggle(Canvas c, int x, int y, int width) {
        boolean on = ZakoOptConfig.enabled;
        Component toggle = Component.translatable(on ? "zakoopt.bench.compare.toggle.on" : "zakoopt.bench.compare.toggle.off");
        this.button(c, x, y, width, toggle, on ? -9783190 : -2569296, on ? -12940742 : -7701920, true, ((Runnable)(() -> { ProgressScreen.lmb_modToggle_0(); })));
    }

    protected void closed() {
        Bench.cancel();
    }

    @Override
    public void onClose() {
        this.closed();
        super.onClose();
    }

    private static void lmb_modToggle_0() {
        ZakoOptConfig.enabled = !ZakoOptConfig.enabled;
    }

}
