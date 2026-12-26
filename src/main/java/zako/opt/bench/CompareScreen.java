package zako.opt.bench;

import java.util.concurrent.CompletableFuture;
import net.minecraft.network.chat.Component;
import zako.opt.Canvas;
import zako.opt.ZakoOptConfig;
import zako.opt.cpu.CorePin;
import zako.opt.feature.Features;

public class CompareScreen extends ProgressScreen {
    private final CompletableFuture<Void> done;
    private int view = Scene.views().indexOf(Scene.OVERVIEW);

    public CompareScreen(CompletableFuture<Void> done) {
        this.done = done;
    }

    @Override
    protected Component stage() {
        return Component.translatable(ZakoOptConfig.enabled ? "zakoopt.bench.compare.on" : "zakoopt.bench.compare.off");
    }

    @Override
    protected int percent() {
        return -1;
    }

    @Override
    protected Component hint() {
        return Component.translatable("zakoopt.bench.compare.hint");
    }

    @Override
    protected void paint(Canvas c) {
        super.paint(c);
        int x0 = this.width / 2 - 120;
        int x1 = x0 + 240;
        int y0 = this.height - 8 - 66;
        int inner = 224;
        this.frame(c, x0, y0, x1, y0 + 66);
        this.modToggle(c, x0 + 8, y0 + 8, inner);
        int ry = y0 + 26;
        this.button(c, x0 + 8, ry, 20, Component.literal("◀"), -1911368, -5730192, true, makeRunnable174(this));
        this.button(c, x1 - 28, ry, 20, Component.literal("▶"), -1911368, -5730192, true, makeRunnable175(this));
        Component name = Component.translatable("zakoopt.bench.view." + Scene.views().get(this.view).key());
        c.text(name, x0 + 120 - this.font.width(name) / 2, ry + 3, -15068148);
        int i = ry + 18;
        Component close = Component.translatable("gui.done");
        if (CorePin.available()) {
            int half = (inner - 6) / 2;
            Component cores = Component.translatable(
                "zakoopt.bench.compare.cores",
                Component.translatable(Features.CORE_PIN.value ? "zakoopt.bench.compare.cores.best" : "zakoopt.bench.compare.cores.all")
            );
            this.button(c, x0 + 8, i, half, cores, -1911368, -5730192, true, ((Runnable)(() -> { CompareScreen.lmb_paint_2(); })));
            this.button(c, x1 - 8 - half, i, half, close, -1911368, -5730192, true, makeRunnable177(this));
        } else {
            this.button(c, x0 + 8, i, inner, close, -1911368, -5730192, true, makeRunnable178(this));
        }
    }

    private void move(int step) {
        this.view = (this.view + step) % Scene.views().size();
        Bench.teleport(Scene.views().get(this.view));
    }

    @Override
    protected void closed() {
        this.done.complete(null);
    }

    private static void lmb_paint_2() {
        Features.CORE_PIN.value = !Features.CORE_PIN.value;
    }

    private void lmb_paint_1() {
        this.move(1);
    }

    private void lmb_paint_0() {
        this.move(Scene.views().size() - 1);
    }

    public static Runnable makeRunnable174(CompareScreen compareScreen) {
        return () -> { compareScreen.lmb_paint_0(); };
    }

    public static Runnable makeRunnable175(CompareScreen compareScreen) {
        return () -> { compareScreen.lmb_paint_1(); };
    }

    public static Runnable makeRunnable177(CompareScreen compareScreen) {
        return () -> { compareScreen.onClose(); };
    }

    public static Runnable makeRunnable178(CompareScreen compareScreen) {
        return () -> { compareScreen.onClose(); };
    }

}
