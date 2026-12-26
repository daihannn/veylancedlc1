package zako.opt;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import ru.veylance.client.util.RecordSupport;

public abstract class Panel extends PanelScreen {
    public static final int PANEL = -168827182;
    public static final int FRAME = -7703728;
    public static final int LINE = -2569296;
    public static final int HOVER = -1647419;
    public static final int SELECTED = -1911368;
    public static final int TEXT = -13753320;
    public static final int STRONG = -15068148;
    public static final int MUTED = -8754606;
    public static final int DIM = -6254470;
    public static final int BLOCKED = -5222358;
    public static final int LINK = -13997408;
    public static final int ACCENT = -12940742;
    public static final int ON = -9783190;
    public static final int KNOB_ON = -1;
    public static final int OFF = -3556450;
    public static final int KNOB_OFF = -6649232;
    public static final int PIP = -3900902;
    public static final int VISUAL = -6661616;
    public static final int MARK = -866709;
    public static final int MASTER_OFF = -2569296;
    public static final int MASTER_OFF_FRAME = -7701920;
    public static final int BUTTON = -1911368;
    public static final int BUTTON_FRAME = -5730192;
    public static final int BUTTON_HOVER = -10859984;
    protected static final int BUTTON_HEIGHT = 14;
    private final List<Panel.Hit> hits = new ArrayList<>();
    protected int mx;
    protected int my;
    private Panel.Hit dragging;
    private int clipTop;
    private int clipBottom;
    private double scroll;
    private int contentHeight;
    private int scrollTop;
    private int scrollBottom;
    private int scrollX1;

    protected Panel(Component title) {
        super(title);
    }

    protected abstract void paint(Canvas canvas);

    protected void changed() {
    }

    @Override
    protected final void draw(Canvas c, int mouseX, int mouseY) {
        this.hits.clear();
        this.clipTop = 0;
        this.clipBottom = this.height;
        this.mx = mouseX;
        this.my = mouseY;
        this.paint(c);
    }

    protected boolean over(int x0, int y0, int x1, int y1) {
        return this.mx >= x0 && this.mx < x1 && this.my >= y0 && this.my < y1 && this.my >= this.clipTop && this.my < this.clipBottom;
    }

    protected void frame(Canvas c, int x0, int y0, int x1, int y1) {
        c.fill(x0 - 2, y0 - 2, x1 + 2, y1 + 2, -7703728);
        c.fill(x0, y0, x1, y1, -168827182);
    }

    protected int lines(Canvas c, Component text, int x, int y, int width, int color) {
        for (FormattedCharSequence line : this.font.split(text, width)) {
            c.text(line, x, y, color);
            y += 10;
        }

        return y;
    }

    protected FormattedCharSequence firstLine(Component text, int width) {
        List<FormattedCharSequence> lines = this.font.split(text, width);
        return lines.isEmpty() ? FormattedCharSequence.EMPTY : lines.getFirst();
    }

    protected int lineCount(Component text, int width) {
        return this.font.split(text, width).size();
    }

    protected void toggle(Canvas c, int x, int y, boolean on, boolean blocked) {
        c.fill(x, y, x + 18, y + 8, on ? -9783190 : -3556450);
        int kx = on ? x + 11 : x + 1;
        c.fill(kx, y + 1, kx + 6, y + 7, blocked ? -7703728 : (on ? -1 : -6649232));
    }

    protected int buttonWidth(Component label) {
        return this.font.width(label) + 16;
    }

    protected boolean button(Canvas c, int x, int y, Component label, Runnable click) {
        return this.button(c, x, y, this.buttonWidth(label), label, -1911368, -5730192, true, click);
    }

    protected boolean button(Canvas c, int x, int y, int w, Component label, int fill, int frame, boolean active, Runnable click) {
        boolean over = this.over(x, y, x + w, y + 14);
        c.fill(x, y, x + w, y + 14, active && over ? -10859984 : frame);
        c.fill(x + 1, y + 1, x + w - 1, y + 14 - 1, fill);
        c.text(label, x + (w - this.font.width(label)) / 2, y + 3, active ? -13753320 : -6254470);
        if (active) {
            this.hit(x, y, x + w, y + 14, click, null);
        }

        return over;
    }

    protected boolean setting(Canvas c, ZakoOptions.Option option, int x0, int x1, int y) {
        Component name = Component.translatable("zakoopt.option." + option.key());
        Objects.requireNonNull(option);
        switch (calcNum173(option, 0)) {
            case 0:
                ZakoOptions.Toggle t = (ZakoOptions.Toggle)option;
                this.toggle(c, x0, y + 1, t.get().get(), false);
                c.text(name, x0 + 24, y, -13753320);
                this.hit(x0, y - 2, x0 + 24 + this.font.width(name), y + 11, makeRunnable157(t), null);
                break;
            case 1:
                ZakoOptions.Distance d = (ZakoOptions.Distance)option;
                int labelWidth = Math.min(this.font.width(name) + 12, (x1 - x0) / 2);
                c.text(this.firstLine(name, labelWidth - 4), x0, y, -13753320);
                int tx0 = x0 + labelWidth;
                int tx1 = x1 - 40;
                int value = d.get().get();
                int kx = tx0 + (tx1 - tx0) * (value - d.min()) / Math.max(1, d.max() - d.min());
                c.fill(tx0, y + 3, tx1, y + 5, -3556450);
                c.fill(tx0, y + 3, kx, y + 5, -12940742);
                c.fill(kx - 2, y - 1, kx + 2, y + 9, -12940742);
                c.fill(kx - 1, y, kx + 1, y + 8, this.dragging != null && this.dragging.slider() == d ? -15068148 : -1);
                Component text = Component.translatable(d.unit(), value);
                c.text(text, x1 - this.font.width(text), y, -13753320);
                this.hit(tx0 - 4, y - 3, tx1 + 4, y + 11, null, d);
                break;
            default:
                throw new MatchException(null, null);
        }

        return this.over(x0, y - 2, x1, y + 12);
    }

    protected int beginScroll(Canvas c, int x0, int top, int x1, int bottom) {
        this.scrollTop = top;
        this.scrollBottom = bottom;
        this.scrollX1 = x1;
        this.scroll = Mth.clamp(this.scroll, 0.0, Math.max(0, this.contentHeight - (bottom - top)));
        c.clip(x0, top, x1, bottom);
        this.clipTop = top;
        this.clipBottom = bottom;
        return top - (int)this.scroll;
    }

    protected void endScroll(Canvas c, int y) {
        this.contentHeight = y + (int)this.scroll - this.scrollTop;
        c.unclip();
        this.clipTop = 0;
        this.clipBottom = this.height;
        int view = this.scrollBottom - this.scrollTop;
        if (this.contentHeight > view) {
            int barHeight = Math.max(12, view * view / this.contentHeight);
            int barY = this.scrollTop + (int)((view - barHeight) * this.scroll / (this.contentHeight - view));
            c.fill(this.scrollX1 - 3, barY, this.scrollX1 - 1, barY + barHeight, -7703728);
        }
    }

    protected void resetScroll() {
        this.scroll = 0.0;
    }

    protected void scrollTo(double y) {
        this.scroll = y;
    }

    protected void hit(int x0, int y0, int x1, int y1, Runnable click, ZakoOptions.Distance slider) {
        if (Math.max(y0, this.clipTop) < Math.min(y1, this.clipBottom)) {
            this.hits.add(new Panel.Hit(x0, Math.max(y0, this.clipTop), x1, Math.min(y1, this.clipBottom), click, slider));
        }
    }

    @Override
    protected boolean click(double x, double y, int button) {
        if (button != 0) {
            return false;
        }

        for (Panel.Hit hit : this.hits.reversed()) {
            if (hit.contains(x, y)) {
                if (hit.slider() != null) {
                    this.dragging = hit;
                    this.slide(x);
                } else {
                    hit.click().run();
                    this.changed();
                }

                return true;
            }
        }

        return false;
    }

    @Override
    protected void drag(double x, double y) {
        if (this.dragging != null) {
            this.slide(x);
        }
    }

    @Override
    protected void release() {
        if (this.dragging != null) {
            this.dragging = null;
            this.changed();
        }
    }

    private void slide(double x) {
        ZakoOptions.Distance d = this.dragging.slider();
        double t = Mth.clamp((x - this.dragging.x0() - 4.0) / (this.dragging.x1() - this.dragging.x0() - 8), 0.0, 1.0);
        d.set().accept(d.min() + (int)Math.round(t * (d.max() - d.min())));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        this.scroll -= scrollY * 24.0;
        return true;
    }

    private static void lmb_setting_0(ZakoOptions.Toggle t) {
        t.set().accept(!t.get().get());
    }

    private static int calcNum173(ZakoOptions.Option option, int i) {
        if (option == null) {
            return -1;
        } else if (i <= 0 && option instanceof ZakoOptions.Toggle) {
            return 0;
        } else {
            return i <= 1 && option instanceof ZakoOptions.Distance ? 1 : 2;
        }
    }

    public static Runnable makeRunnable157(ZakoOptions.Toggle toggle) {
        return () -> { Panel.lmb_setting_0(toggle); };
    }

    private record Hit(int x0, int y0, int x1, int y1, Runnable click, ZakoOptions.Distance slider) {
        boolean contains(double x, double y) {
            return x >= this.x0 && x < this.x1 && y >= this.y0 && y < this.y1;
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, Panel.Hit.class, "x0;y0;x1;y1;click;slider", "1:x0\n1:y0\n1:x1\n1:y1\n1:click\n1:slider");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, Panel.Hit.class, "x0;y0;x1;y1;click;slider", "1:x0\n1:y0\n1:x1\n1:y1\n1:click\n1:slider");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, Panel.Hit.class, "x0;y0;x1;y1;click;slider", "1:x0\n1:y0\n1:x1\n1:y1\n1:click\n1:slider");
        }
    }

}
