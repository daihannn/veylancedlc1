package zako.opt;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.network.chat.Component;

public class ConfirmPanel extends Panel {
    private final Component text;
    private final Component yes;
    private final Component no;
    private final BooleanConsumer answer;

    public ConfirmPanel(BooleanConsumer answer, Component title, Component text, Component yes, Component no) {
        super(title);
        this.text = text;
        this.yes = yes;
        this.no = no;
        this.answer = answer;
    }

    @Override
    protected void paint(Canvas c) {
        int w = Math.min(this.width - 12, 360);
        int x0 = (this.width - w) / 2;
        int x1 = x0 + w;
        int inner = w - 20;
        int h = Math.min(this.height - 12, 24 + this.lineCount(this.text, inner) * 10 + 8 + 14 + 10);
        int y0 = (this.height - h) / 2;
        int y1 = y0 + h;
        this.frame(c, x0, y0, x1, y1);
        c.text(this.title, x0 + 10, y0 + 8, -15068148);
        int bottom = y1 - 14 - 16;
        this.endScroll(c, this.lines(c, this.text, x0 + 10, this.beginScroll(c, x0, y0 + 22, x1, bottom) + 2, inner, -13753320));
        int nw = this.buttonWidth(this.no);
        int by = y1 - 14 - 8;
        this.button(c, x1 - 8 - nw, by, this.no, makeRunnable154(this));
        int yw = this.buttonWidth(this.yes);
        this.button(c, x1 - 8 - nw - 6 - yw, by, yw, this.yes, -9783190, -12940742, true, makeRunnable155(this));
    }

    @Override
    public void onClose() {
        this.answer.accept(false);
    }

    private void lmb_paint_1() {
        this.answer.accept(true);
    }

    private void lmb_paint_0() {
        this.answer.accept(false);
    }

    public static Runnable makeRunnable154(ConfirmPanel confirmPanel) {
        return () -> { confirmPanel.lmb_paint_0(); };
    }

    public static Runnable makeRunnable155(ConfirmPanel confirmPanel) {
        return () -> { confirmPanel.lmb_paint_1(); };
    }

}
