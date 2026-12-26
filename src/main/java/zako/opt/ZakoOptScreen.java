package zako.opt;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Items;
import ru.veylance.client.util.RecordSupport;
import zako.opt.bench.Bench;
import zako.opt.bench.MonitorScreen;
import zako.opt.feature.Feature;
import zako.opt.feature.FeatureGroup;
import zako.opt.feature.Features;
import zako.opt.update.UpdateUi;

public class ZakoOptScreen extends Panel {
    static int BAR = 22;
    static int ROW = 16;
    static int PAD = 6;
    static int FIELD = -659745;
    static int FIELD_FOCUSED = -132365;
    private final Screen parent;
    private final List<ZakoOptScreen.Section> sections = new ArrayList<>();
    private int selected;
    private Component settingHint;
    private Component visualHint;
    private String query = "";
    private boolean focused;
    private int fieldX0;
    private int fieldX1;
    private int fieldY;
    private final int[] heads;
    private static final String[] EYE = new String[]{"....###....", "..##...##..", ".#..###..#.", "#..#####..#", ".#..###..#.", "..##...##..", "....###...."};
    private static final String[] LENS = new String[]{
        "..####...", ".#....#..", "#......#.", "#......#.", "#......#.", "#......#.", ".#....#..", "..####.#.", "........#"
    };

    public ZakoOptScreen(Screen parent) {
        super(Component.literal("ZakoOpt"));
        this.parent = parent;

        for (ZakoOptions.Group group : ZakoOptions.GROUPS) {
            List<ZakoOptScreen.Item> items = new ArrayList<>();

            for (ZakoOptions.Option option : group.available()) {
                Feature feature = Features.byKey(option.key());
                if (feature != null) {
                    items.add(new ZakoOptScreen.Item(feature, (ZakoOptions.Toggle)option, new ArrayList<>()));
                } else if (!items.isEmpty()) {
                    items.getLast().settings().add(option);
                }
            }

            if (!items.isEmpty()) {
                this.sections.add(new ZakoOptScreen.Section(group, items, icon(group.type())));
            }
        }

        this.heads = new int[this.sections.size()];
    }

    private static net.minecraft.world.item.Item icon(FeatureGroup group) {
        return switch (group) {
            case RENDER -> Items.COMPARATOR;
            case ITEMS -> Items.DIAMOND;
            case SPAWNERS -> Items.SPAWNER;
            case BLOCKS -> Items.GRASS_BLOCK;
            case PARTICLES -> Items.GLOWSTONE_DUST;
            case INTERFACE -> Items.NAME_TAG;
            case MEMORY -> Items.CHEST;
            case CREATE -> Items.PISTON;
        };
    }

    @Override
    protected void changed() {
        ZakoOptConfig.save();
    }

    @Override
    protected void paint(Canvas c) {
        this.settingHint = null;
        int w = Math.min(this.width - 2 * PAD, 520);
        int x0 = (this.width - w) / 2;
        int x1 = x0 + w;
        int y0 = PAD;
        int y1 = this.height - PAD;
        this.frame(c, x0, y0, x1, y1);
        this.visualHint = null;
        c.text(Component.literal("ZakoOpt"), x0 + 8, y0 + 7, -15068148);
        int vx = x0 + 8 + this.font.width("ZakoOpt") + 5;
        c.text(Component.literal(ZakoOptions.VERSION), vx, y0 + 7, -6254470);
        boolean inWorld = this.minecraft.level != null;
        boolean benchOk = !inWorld && !Bench.running();
        Component bench = Component.translatable("zakoopt.bench.button");
        int bx = x1 - 6 - this.buttonWidth(bench);
        boolean overBench = this.button(c, bx, y0 + 4, this.buttonWidth(bench), bench, -1911368, -5730192, benchOk, makeRunnable158(this));
        Component compare = Component.translatable(inWorld ? "zakoopt.monitor.button" : "zakoopt.bench.compare.button");
        bx -= 6 + this.buttonWidth(compare);
        boolean overCompare = this.button(
            c, bx, y0 + 4, this.buttonWidth(compare), compare, -1911368, -5730192, !Bench.running(), makeRunnable159(this, inWorld)
        );
        Component master = Component.translatable(ZakoOptConfig.enabled ? "zakoopt.screen.on" : "zakoopt.screen.off");
        int masterWidth = Math.max(this.buttonWidth(master), this.buttonWidth(Component.translatable("zakoopt.screen.on")));
        int masterX = bx - 6 - masterWidth;
        boolean overMaster = this.button(
            c,
            masterX,
            y0 + 4,
            masterWidth,
            master,
            ZakoOptConfig.enabled ? -9783190 : -2569296,
            ZakoOptConfig.enabled ? -12940742 : -7701920,
            true,
            ((Runnable)(() -> { ZakoOptScreen.lmb_paint_2(); }))
        );
        this.searchField(c, vx + this.font.width(ZakoOptions.VERSION) + 8, masterX - 6, y0 + 4);
        c.fill(x0, y0 + BAR, x1, y0 + BAR + 2, -2569296);
        String needle = norm(this.query.strip());
        boolean searching = !needle.isEmpty();
        List<List<ZakoOptScreen.Item>> found = new ArrayList<>();
        int total = 0;

        for (ZakoOptScreen.Section s : this.sections) {
            List<ZakoOptScreen.Item> items = searching ? s.items().stream().filter(makePredicate39(needle)).toList() : s.items();
            found.add(items);
            total += items.size();
        }

        int sidex = 0;

        for (ZakoOptScreen.Section s : this.sections) {
            sidex = Math.max(sidex, this.font.width(s.group().type().title()) + this.font.width(s.items().size() + "/" + s.items().size()) + 34);
        }

        int top = y0 + BAR + 2;
        int bottom = y1 - BAR - 2;
        int sx1 = x0 + Math.min(sidex, w / 3);
        c.fill(sx1, top, sx1 + 2, bottom, -2569296);

        for (int i = 0; i < this.sections.size(); i++) {
            ZakoOptScreen.Section s = this.sections.get(i);
            int ry = top + 4 + i * ROW;
            boolean empty = searching && found.get(i).isEmpty();
            boolean over = !empty && this.over(x0, ry, sx1, ry + ROW);
            boolean current = !searching && i == this.selected;
            if (current) {
                c.fill(x0, ry, sx1, ry + ROW, -1911368);
                c.fill(x0, ry, x0 + 2, ry + ROW, -12940742);
            } else if (over) {
                c.fill(x0, ry, sx1, ry + ROW, -1647419);
            }

            c.item(s.icon(), x0 + 6, ry + 3, 0.625F);
            c.text(s.group().type().title(), x0 + 20, ry + 4, empty ? -3556450 : (current ? -15068148 : (over ? -13753320 : -8754606)));
            String count = searching
                ? String.valueOf(found.get(i).size())
                : s.items().stream().filter(((Predicate)((_p0) -> ZakoOptScreen.lmb_paint_4((ZakoOptScreen.Item)_p0)))).count() + "/" + s.items().size();
            c.text(Component.literal(count), sx1 - 6 - this.font.width(count), ry + 4, empty ? -3556450 : (searching ? -6661616 : -8754606));
            if (searching) {
                if (!empty) {
                    this.hit(x0, ry, sx1, ry + ROW, makeRunnable160(this, i), null);
                }
            } else {
                this.hit(x0, ry, sx1, ry + ROW, makeRunnable161(this, i), null);
            }
        }

        int start = this.beginScroll(c, sx1 + 2, top, x1, bottom);
        int y = start;
        if (!searching) {
            for (ZakoOptScreen.Item item : this.sections.get(this.selected).items()) {
                y = this.item(c, item, sx1 + 2, x1, y, top, bottom, needle);
            }
        } else {
            for (int i = 0; i < this.sections.size(); i++) {
                List<ZakoOptScreen.Item> items = found.get(i);
                if (!items.isEmpty()) {
                    this.heads[i] = y - start;
                    c.text(Component.empty().append(this.sections.get(i).group().type().title()).append(" · " + items.size()), sx1 + 10, y + 5, -8754606);
                    c.fill(sx1 + 2, y + 15, x1, y + 17, -2569296);
                    y += 17;

                    for (ZakoOptScreen.Item item : items) {
                        y = this.item(c, item, sx1 + 2, x1, y, top, bottom, needle);
                    }
                }
            }
        }

        this.endScroll(c, y);
        if (searching && total == 0) {
            int cx = (sx1 + 2 + x1) / 2;
            int cy = (top + bottom) / 2 - 10;
            Component none = Component.translatable("zakoopt.search.none", this.query.strip());
            c.text(none, cx - this.font.width(none) / 2, cy, -15068148);
            Component noneHint = Component.translatable("zakoopt.search.none.hint");
            c.text(noneHint, cx - this.font.width(noneHint) / 2, cy + 12, -8754606);
        }

        c.fill(x0, bottom, x1, bottom + 2, -2569296);
        int by = bottom + 6;
        Component done = Component.translatable("gui.done");
        int dx = x1 - 6 - this.buttonWidth(done);
        this.button(c, dx, by, done, makeRunnable162(this));
        Component defaults = Component.translatable("zakoopt.screen.defaults");
        int defaultsX = dx - 6 - this.buttonWidth(defaults);
        this.button(c, defaultsX, by, defaults, makeRunnable163(this));
        Component hint = this.settingHint != null
            ? this.settingHint
            : (
                this.visualHint != null
                    ? this.visualHint
                    : (
                        overMaster
                            ? Component.translatable("zakoopt.option.enabled.tooltip")
                            : (
                                overCompare
                                    ? Component.translatable(
                                        Bench.running()
                                            ? "zakoopt.bench.running"
                                            : (inWorld ? "zakoopt.monitor.tooltip" : "zakoopt.bench.compare.button.tooltip"),
                                        Component.empty()
                                    )
                                    : (
                                        overBench
                                            ? Component.translatable(
                                                benchOk
                                                    ? "zakoopt.bench.button.tooltip"
                                                    : (inWorld ? "zakoopt.bench.button.in_world" : "zakoopt.bench.running")
                                            )
                                            : (searching ? Component.translatable("zakoopt.search.esc") : null)
                                    )
                            )
                    )
            );
        if (hint != null) {
            List<FormattedCharSequence> lines = this.font.split(hint, defaultsX - x0 - 16);
            int hy = lines.size() > 1 ? bottom + 4 : bottom + 9;

            for (FormattedCharSequence line : lines.subList(0, Math.min(2, lines.size()))) {
                c.text(line, x0 + 8, hy, -8754606);
                hy += 9;
            }
        }
    }

    private int item(Canvas c, ZakoOptScreen.Item item, int x0, int x1, int y, int top, int bottom, String needle) {
        Feature f = item.feature();
        Component blocked = Blocked.reason(f.key());
        boolean on = f.value && blocked == null;
        Component text = blocked != null ? blocked : Component.translatable("zakoopt.option." + f.key() + ".tooltip");
        List<ZakoOptions.Option> settings = on ? item.settings() : List.of();
        Component title = Component.translatable("zakoopt.option." + f.key());
        int height = 16 + this.lineCount(text, x1 - x0 - 48) * 10 + settings.size() * 14 + 5;
        if (y + height > top && y < bottom) {
            if (this.over(x0, y, x1, y + height)) {
                c.fill(x0, y, x1, y + height, -1647419);
            }

            this.toggle(c, x0 + 10, y + 5, on, blocked != null);
            if (!needle.isEmpty()) {
                this.mark(c, text("zakoopt.option." + f.key()), needle, x0 + 34, y + 3);
            }

            c.text(title, x0 + 34, y + 4, blocked != null ? -6254470 : -15068148);
            if (f.data().visual()) {
                int ex = x1 - 10 - EYE[0].length();
                int ey = y + 5;
                pixels(c, EYE, ex, ey, blocked != null ? -6254470 : -6661616);
                if (this.over(ex - 2, ey - 2, ex + EYE[0].length() + 2, ey + EYE.length + 2)) {
                    this.visualHint = Component.translatable("zakoopt.visual." + f.key());
                }
            }

            int ly = this.lines(c, text, x0 + 34, y + 16, x1 - x0 - 48, blocked != null ? -5222358 : -8754606);
            if (blocked == null) {
                this.hit(x0, y, x1, ly, makeRunnable164(f), null);
            }

            for (ZakoOptions.Option s : settings) {
                String tooltip = "zakoopt.option." + s.key() + ".tooltip";
                if (this.setting(c, s, x0 + 34, x1 - 12, ly + 2) && Language.getInstance().has(tooltip)) {
                    this.settingHint = Component.translatable(tooltip);
                }

                ly += 14;
            }

            c.fill(x0 + 6, y + height - 1, x1 - 6, y + height, -2569296);
            return y + height;
        } else {
            return y + height;
        }
    }

    private void searchField(Canvas c, int left, int right, int y) {
        int w = Math.min(120, right - left);
        this.fieldX0 = right - w;
        this.fieldX1 = w < 40 ? this.fieldX0 : right;
        this.fieldY = y;
        if (w >= 40) {
            int x = this.fieldX0;
            int tx = x + 6 + LENS[0].length();
            c.fill(x, y, right, y + 14, this.focused ? -15068148 : (this.over(x, y, right, y + 14) ? -10859984 : -5730192));
            c.fill(x + 1, y + 1, right - 1, y + 14 - 1, this.focused ? FIELD_FOCUSED : FIELD);
            pixels(c, LENS, x + 4, y + 3, -8754606);
            String shown = this.query;

            while (this.font.width(shown) > right - tx - 4) {
                shown = shown.substring(1);
            }

            int cx = tx + this.font.width(shown);
            if (!this.query.isEmpty()) {
                c.text(Component.literal(shown), tx, y + 3, -15068148);
            } else {
                Component placeholder = Component.translatable("zakoopt.search.focused");
                if (!this.focused || this.font.width(placeholder) > right - tx - 6) {
                    placeholder = Component.translatable("zakoopt.search");
                }

                c.text(placeholder, tx + (this.focused ? 2 : 0), y + 3, -6254470);
            }

            if (this.focused && System.currentTimeMillis() / 500L % 2L == 0L) {
                c.fill(cx, y + 2, cx + 1, y + 12, -15068148);
            }
        }
    }

    private static String text(String key) {
        return Language.getInstance().getOrDefault(key);
    }

    private static String norm(String s) {
        return s.toLowerCase(Locale.ROOT).replace('ё', 'е');
    }

    private static boolean matches(ZakoOptScreen.Item item, String needle) {
        String key = item.feature().key();
        if (!norm(text("zakoopt.option." + key)).contains(needle)
            && !norm(text("zakoopt.option." + key + ".tooltip")).contains(needle)
            && (!item.feature().data().visual() || !norm(text("zakoopt.visual." + key)).contains(needle))) {
            for (ZakoOptions.Option s : item.settings()) {
                if (norm(text("zakoopt.option." + s.key())).contains(needle)) {
                    return true;
                }
            }

            return false;
        } else {
            return true;
        }
    }

    private void mark(Canvas c, String text, String needle, int x, int y) {
        String n = norm(text);
        if (n.length() == text.length()) {
            for (int i = n.indexOf(needle); i >= 0; i = n.indexOf(needle, i + needle.length())) {
                int hx = x + this.font.width(text.substring(0, i));
                c.fill(hx - 1, y, hx + this.font.width(text.substring(i, i + needle.length())), y + 10, -866709);
            }
        }
    }

    @Override
    protected boolean click(double x, double y, int button) {
        this.focused = button == 0 && x >= this.fieldX0 && x < this.fieldX1 && y >= this.fieldY && y < this.fieldY + 14;
        return super.click(x, y, button) || this.focused;
    }

    @Override
    protected boolean escape() {
        if (this.query.isEmpty()) {
            if (!this.focused) {
                return false;
            }

            this.focused = false;
            return true;
        } else {
            this.search("");
            this.focused = false;
            return true;
        }
    }

    @Override
    protected boolean erase(boolean all) {
        if (this.query.isEmpty()) {
            return false;
        }

        this.search(all ? "" : this.query.substring(0, this.query.length() - 1));
        return true;
    }

    @Override
    protected boolean typed(int codepoint) {
        if (!Character.isISOControl(codepoint) && (codepoint != 32 || !this.query.isEmpty())) {
            if (this.query.length() < 64) {
                this.search(this.query + Character.toString(codepoint));
            }

            return true;
        } else {
            return false;
        }
    }

    private void search(String query) {
        this.query = query;
        this.focused = true;
        this.resetScroll();
    }

    private void confirmDefaults() {
        UpdateUi.setScreen(
            new ConfirmPanel(
                makeBooleanConsumer(this),
                Component.translatable("zakoopt.screen.defaults.title"),
                Component.translatable("zakoopt.screen.defaults.confirm"),
                Component.translatable("zakoopt.screen.defaults.yes"),
                Component.translatable("gui.cancel")
            )
        );
    }

    private static void pixels(Canvas c, String[] image, int x, int y, int color) {
        for (int row = 0; row < image.length; row++) {
            String line = image[row];

            for (int i = 0; i < line.length(); i++) {
                if (line.charAt(i) == '#') {
                    int start = i;

                    while (i < line.length() && line.charAt(i) == '#') {
                        i++;
                    }

                    c.fill(x + start, y + row, x + i, y + row + 1, color);
                }
            }
        }
    }

    @Override
    public void onClose() {
        UpdateUi.setScreen(this.parent);
    }

    private void lmb_confirmDefaults_0(boolean yes) {
        if (yes) {
            Features.restore(Features.defaults());
            this.changed();
        }

        UpdateUi.setScreen(this);
    }

    private static void lmb_item_0(Feature f) {
        f.value = !f.value;
    }

    private void lmb_paint_6(int index) {
        this.selected = index;
        this.resetScroll();
    }

    private void lmb_paint_5(int index) {
        this.scrollTo(this.heads[index]);
    }

    private static boolean lmb_paint_4(ZakoOptScreen.Item it) {
        return it.feature().value && it.feature().blocked() == null;
    }

    private static boolean lmb_paint_3(String needle, ZakoOptScreen.Item it) {
        return matches(it, needle);
    }

    private static void lmb_paint_2() {
        ZakoOptConfig.enabled = !ZakoOptConfig.enabled;
    }

    private void lmb_paint_1(boolean inWorld) {
        if (inWorld) {
            MonitorScreen.show();
            UpdateUi.setScreen(null);
        } else {
            Bench.compare(this);
        }
    }

    private void lmb_paint_0() {
        Bench.confirm(this);
    }

    public static Runnable makeRunnable158(ZakoOptScreen zakoOptScreen) {
        return () -> { zakoOptScreen.lmb_paint_0(); };
    }

    public static Runnable makeRunnable159(ZakoOptScreen zakoOptScreen, boolean flag) {
        return () -> { zakoOptScreen.lmb_paint_1(flag); };
    }

    public static Predicate<ZakoOptScreen.Item> makePredicate39(String str) {
        return (_p0) -> ZakoOptScreen.lmb_paint_3(str, (ZakoOptScreen.Item)_p0);
    }

    public static Runnable makeRunnable160(ZakoOptScreen zakoOptScreen, int i) {
        return () -> { zakoOptScreen.lmb_paint_5(i); };
    }

    public static Runnable makeRunnable161(ZakoOptScreen zakoOptScreen, int i) {
        return () -> { zakoOptScreen.lmb_paint_6(i); };
    }

    public static Runnable makeRunnable162(ZakoOptScreen zakoOptScreen) {
        return () -> { zakoOptScreen.onClose(); };
    }

    public static Runnable makeRunnable163(ZakoOptScreen zakoOptScreen) {
        return () -> { zakoOptScreen.confirmDefaults(); };
    }

    public static Runnable makeRunnable164(Feature feature) {
        return () -> { ZakoOptScreen.lmb_item_0(feature); };
    }

    public static BooleanConsumer makeBooleanConsumer(ZakoOptScreen zakoOptScreen) {
        return (_p0) -> { zakoOptScreen.lmb_confirmDefaults_0(_p0); };
    }

    private record Item(Feature feature, ZakoOptions.Toggle toggle, List<ZakoOptions.Option> settings) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ZakoOptScreen.Item.class, "feature;toggle;settings", "1:feature\n1:toggle\n1:settings");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ZakoOptScreen.Item.class, "feature;toggle;settings", "1:feature\n1:toggle\n1:settings");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, ZakoOptScreen.Item.class, "feature;toggle;settings", "1:feature\n1:toggle\n1:settings");
        }
    }

    private record Section(ZakoOptions.Group group, List<ZakoOptScreen.Item> items, net.minecraft.world.item.Item icon) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ZakoOptScreen.Section.class, "group;items;icon", "1:group\n1:items\n1:icon");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ZakoOptScreen.Section.class, "group;items;icon", "1:group\n1:items\n1:icon");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, ZakoOptScreen.Section.class, "group;items;icon", "1:group\n1:items\n1:icon");
        }
    }
}
