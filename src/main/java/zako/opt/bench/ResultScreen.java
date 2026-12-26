package zako.opt.bench;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import zako.opt.Canvas;
import zako.opt.Panel;
import zako.opt.ZakoOptions;
import zako.opt.update.UpdateUi;

public class ResultScreen extends Panel {
    static int PAD = 6;
    static int ROW = 14;
    private final Screen parent;
    private final Component gain;
    private final Map<String, Boolean> chosen;
    private final Map<String, Object> picks;
    private final List<String> changes;
    private final Runnable apply;
    private final List<ZakoOptions.Toggle> tested = new ArrayList<>();
    private final List<ZakoOptions.Toggle> other = new ArrayList<>();

    public ResultScreen(Screen parent, Component gain, Map<String, Boolean> chosen, Map<String, Object> picks, List<String> changes, Runnable apply) {
        super(Component.translatable("zakoopt.bench.done"));
        this.parent = parent;
        this.gain = gain;
        this.chosen = chosen;
        this.picks = picks;
        this.changes = changes;
        this.apply = apply;
        Iterator it = ZakoOptions.GROUPS.iterator();

        while (it.hasNext()) {
            for (ZakoOptions.Option option : ((ZakoOptions.Group)it.next()).available()) {
                if (option instanceof ZakoOptions.Toggle t && !t.key().equals("update_check")) {
                    (chosen.containsKey(t.key()) ? this.tested : this.other).add(t);
                }
            }
        }
    }

    @Override
    protected void paint(Canvas c) {
        int w = Math.min(this.width - 2 * PAD, 520);
        int x0 = (this.width - w) / 2;
        int x1 = x0 + w;
        int y0 = PAD;
        int y1 = this.height - PAD;
        this.frame(c, x0, y0, x1, y1);
        c.text(this.title, x0 + 8, y0 + 7, -15068148);
        c.text(this.gain, x0 + 8, y0 + 19, -13753320);
        int top = y0 + 32;
        c.fill(x0, top, x1, top + 2, -2569296);
        int bottom = y1 - 24;
        int y = this.beginScroll(c, x0, top + 2, x1, bottom) + 6;
        y = this.lines(c, Component.translatable("zakoopt.bench.legend"), x0 + 8, y, w - 16, -8754606) + 4;
        y = this.header(c, Component.translatable("zakoopt.bench.result.tested"), x0, x1, y);
        y = this.rows(c, this.tested, x0, x1, y);
        int i = this.header(c, Component.translatable("zakoopt.bench.result.other"), x0, x1, y + 6);

        for (Entry<String, Object> pick : this.picks.entrySet()) {
            if (pick.getValue() instanceof Integer distance) {
                c.text(
                    Component.translatable("zakoopt.option." + pick.getKey())
                        .append(": ")
                        .append(Component.translatable(this.unit(pick.getKey()), distance))
                        .append(this.changes.contains(pick.getKey()) ? " *" : ""),
                    x0 + 12,
                    i + 2,
                    -13753320
                );
                i += ROW;
            }
        }

        y = this.rows(c, this.other, x0, x1, i);
        this.endScroll(c, y + 6);
        c.fill(x0, bottom, x1, bottom + 2, -2569296);
        int byx = bottom + 6;
        if (this.changes.isEmpty()) {
            Component close = Component.translatable("gui.done");
            this.button(c, x1 - 6 - this.buttonWidth(close), byx, close, makeRunnable181(this));
        } else {
            Component keep = Component.translatable("zakoopt.bench.keep");
            int kx = x1 - 6 - this.buttonWidth(keep);
            this.button(c, kx, byx, keep, makeRunnable182(this));
            Component applyLabel = Component.translatable("zakoopt.bench.apply");
            int aw = this.buttonWidth(applyLabel);
            this.button(c, kx - 6 - aw, byx, aw, applyLabel, -9783190, -12940742, true, makeRunnable183(this));
        }
    }

    private String unit(String key) {
        ZakoOptions.Option obj = Bench.option(key);
        String str;
        if (obj instanceof ZakoOptions.Distance) {
            str = ((ZakoOptions.Distance)obj).unit();
        } else {
            str = "zakoopt.blocks";
        }

        return str;
    }

    private int header(Canvas c, Component text, int x0, int x1, int y) {
        c.text(text, x0 + 8, y + 2, -15068148);
        c.fill(x0 + 8, y + 12, x1 - 8, y + 13, -2569296);
        return y + 16;
    }

    private int rows(Canvas c, List<ZakoOptions.Toggle> toggles, int x0, int x1, int y) {
        int column = (x1 - x0 - 16) / 2;

        for (int i = 0; i < toggles.size(); i++) {
            ZakoOptions.Toggle t = toggles.get(i);
            int x = x0 + 12 + i % 2 * column;
            boolean flag;
            if (this.chosen.containsKey(t.key())) {
                flag = this.chosen.get(t.key());
            } else {
                Object obj = this.picks.get(t.key());
                if (obj instanceof Boolean) {
                    flag = (Boolean)obj;
                } else {
                    flag = t.get().get();
                }
            }

            boolean on = flag;
            this.toggle(c, x, y + 2, on, false);
            Component name = Component.translatable("zakoopt.option." + t.key()).append(this.changes.contains(t.key()) ? " *" : "");
            c.text(this.firstLine(name, column - 30), x + 24, y + 2, on ? -13753320 : -8754606);
            if (i % 2 == 1 || i == toggles.size() - 1) {
                y += ROW;
            }
        }

        return y;
    }

    @Override
    public void onClose() {
        UpdateUi.setScreen(this.parent);
    }

    private void lmb_paint_0() {
        this.apply.run();
        this.onClose();
    }

    public static Runnable makeRunnable181(ResultScreen resultScreen) {
        return () -> { resultScreen.onClose(); };
    }

    public static Runnable makeRunnable182(ResultScreen resultScreen) {
        return () -> { resultScreen.onClose(); };
    }

    public static Runnable makeRunnable183(ResultScreen resultScreen) {
        return () -> { resultScreen.lmb_paint_0(); };
    }

}
