package zako.opt.bench;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.network.chat.Component;
import zako.opt.Canvas;
import zako.opt.Panel;
import zako.opt.ZakoOptions;

public class PickScreen extends Panel {
    private final List<ZakoOptions.Option> options;
    private final String hint;
    private final CompletableFuture<Void> done;
    private boolean touched;

    public PickScreen(List<ZakoOptions.Option> options, String hint, CompletableFuture<Void> done) {
        super(Component.translatable(hint));
        this.options = options;
        this.hint = hint;
        this.done = done;
    }

    @Override
    protected boolean overScene() {
        return true;
    }

    @Override
    protected void changed() {
        this.touched = true;
    }

    @Override
    protected void paint(Canvas c) {
        if (!this.touched) {
            Component text = Component.translatable(this.hint + ".hint");
            int tw = Math.min(300, this.width - 40);
            int th = this.lineCount(text, tw) * 10;
            int tx = this.width / 2 - tw / 2;
            int ty = this.height / 2 - th / 2 - 20;
            this.frame(c, tx - 8, ty - 6, tx + tw + 8, ty + th + 4);
            this.lines(c, text, tx, ty, tw, -13753320);
        }

        int w = Math.min(300, this.width - 16);
        int x0 = this.width / 2 - w / 2;
        int x1 = x0 + w;
        int h = 32 + this.options.size() * 16 + 4 + 14 + 8;
        int y0 = this.height - 8 - h;
        this.frame(c, x0, y0, x1, y0 + h);
        c.text(this.firstLine(this.title, w - 16), x0 + 8, y0 + 8, -15068148);
        c.text(Component.literal(Math.round(Bench.recentFps()) + " FPS"), x0 + 8, y0 + 20, -8754606);
        int y = y0 + 34;

        for (ZakoOptions.Option option : this.options) {
            this.setting(c, option, x0 + 8, x1 - 8, y);
            y += 16;
        }

        Component close = Component.translatable("gui.done");
        this.button(c, x0 + w / 2 - 40, y + 2, 80, close, -1911368, -5730192, true, makeRunnable180(this));
    }

    @Override
    public void onClose() {
        this.done.complete(null);
        super.onClose();
    }

    public static Runnable makeRunnable180(PickScreen pickScreen) {
        return () -> { pickScreen.onClose(); };
    }

}
