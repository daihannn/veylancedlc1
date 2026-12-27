package ru.veylance.client.hud;
import ru.veylance.client.config.AtomicProperties;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.gui.LabelTranslations;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.MultiSelectOption;
import ru.veylance.client.module.misc.UnhookModule;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import ru.veylance.client.util.Exceptions;

public final class HudSettings {
    private static final Path configPath;
    public static final HudSettings INSTANCE;
    private final EnumMap enabledByWidget = new EnumMap<>(HudSettings.Widget.class);
    private final EnumMap xByWidget = new EnumMap<>(HudSettings.Widget.class);
    private final EnumMap yByWidget = new EnumMap<>(HudSettings.Widget.class);
    private final EnumMap anchorXByWidget = new EnumMap<>(HudSettings.Widget.class);
    private final EnumMap anchorYByWidget = new EnumMap<>(HudSettings.Widget.class);
    private static final float referenceWidth = 1920.0F;
    private static final float referenceHeight = 1080.0F;
    private final EnumMap stylesByWidget = new EnumMap<>(HudSettings.Widget.class);
    private final MultiSelectOption elementsSetting = new MultiSelectOption(
        "Elements", List.of(HudSettings.Widget.values()), makePredicate11(this), makeConsumer(this)
    );
    private boolean moduleEnabled = true;
    private boolean snapToGrid;
    private String watermarkLabel = "Veylance";

    public HudSettings.Style style(HudSettings.Widget widget) {
        return (Style)(this.stylesByWidget.computeIfAbsent(widget, ((Function)((_p0) -> HudSettings.readValue419((HudSettings.Widget)_p0)))));
    }

    public void resetPosition(HudSettings.Widget widget) {
        this.place(widget, widget.defaultX, widget.defaultY);
        this.save();
    }

    private HudSettings() {
        for (HudSettings.Widget widget : HudSettings.Widget.values()) {
            this.enabledByWidget.put(widget, widget.enabledByDefault);
            this.place(widget, widget.defaultX, widget.defaultY);
        }

        this.load();
    }

    public boolean enabled(HudSettings.Widget widget) {
        return widget != HudSettings.Widget.ITEMS && (Boolean)this.enabledByWidget.get(widget);
    }

    public static HudSettings.Widget[] editableWidgets() {
        return (HudSettings.Widget[])Arrays.stream(HudSettings.Widget.values()).filter(((Predicate)((_p0) -> HudSettings.readValue420((HudSettings.Widget)_p0)))).toArray((java.util.function.IntFunction<HudSettings.Widget[]>)((IntFunction)((_p0) -> HudSettings.readValue421(_p0))));
    }

    public boolean isActive() {
        return this.moduleEnabled && !ModuleSuspension.isSuspended();
    }

    public boolean isConfiguredEnabled() {
        return this.moduleEnabled;
    }

    public void toggleEnabled() {
        this.setEnabled(!this.moduleEnabled);
    }

    public void setEnabled(boolean enabled) {
        if (!UnhookModule.check149() && this.moduleEnabled != enabled) {
            this.moduleEnabled = enabled;
            this.save();
        }
    }

    public MultiSelectOption elementsSetting() {
        return this.elementsSetting;
    }

    public boolean active(HudSettings.Widget widget) {
        return this.isActive() && this.enabled(widget);
    }

    public void toggle(HudSettings.Widget widget) {
        this.enabledByWidget.put(widget, !this.enabled(widget));
        this.save();
    }

    public float x(HudSettings.Widget widget) {
        return (Float)this.xByWidget.get(widget) + ((Integer)this.anchorXByWidget.get(widget)).intValue() * (viewSize()[0] - 1920.0F) * 0.5F;
    }

    public float y(HudSettings.Widget widget) {
        return (Float)this.yByWidget.get(widget) + ((Integer)this.anchorYByWidget.get(widget)).intValue() * (viewSize()[1] - 1080.0F) * 0.5F;
    }

    public void move(HudSettings.Widget widget, float f, float f2) {
        float[] obj = viewSize();
        float defaultWidth = widget.defaultWidth;
        float defaultHeight = widget.defaultHeight;

        try {
            Minecraft minecraft = Minecraft.getInstance();
            defaultWidth = HudRenderer.INSTANCE.width(minecraft, widget);
            defaultHeight = widget == HudSettings.Widget.NOTIFICATIONS ? 40.0F : HudRenderer.INSTANCE.height(minecraft, widget);
        } catch (RuntimeException runtimeException) {
        }

        int obj2 = anchorIndex(f, defaultWidth, obj[0]);
        int i = anchorIndex(f2, defaultHeight, obj[1]);
        this.anchorXByWidget.put(widget, obj2);
        this.anchorYByWidget.put(widget, i);
        this.xByWidget.put(widget, f - obj2 * (obj[0] - 1920.0F) * 0.5F);
        this.yByWidget.put(widget, f2 - i * (obj[1] - 1080.0F) * 0.5F);
    }

    private void place(HudSettings.Widget widget, float f, float f2) {
        this.xByWidget.put(widget, f);
        this.yByWidget.put(widget, f2);
        this.anchorXByWidget.put(widget, anchorIndex(f, widget.defaultWidth, 1920.0F));
        this.anchorYByWidget.put(widget, anchorIndex(f2, widget.defaultHeight, 1080.0F));
    }

    private static int anchorIndex(float position, float size, float extent) {
        float obj = position + size * 0.5F;
        return obj < extent / 3.0F ? 0 : (obj > extent * 2.0F / 3.0F ? 2 : 1);
    }

    private static float[] viewSize() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.getWindow() != null) {
            int guiScaledWidth = minecraft.getWindow().getGuiScaledWidth();
            int guiScaledHeight = minecraft.getWindow().getGuiScaledHeight();
            return guiScaledWidth > 0 && guiScaledHeight > 0
                ? new float[]{HudRenderer.viewWidth(guiScaledWidth, guiScaledHeight), HudRenderer.viewHeight(guiScaledWidth, guiScaledHeight)}
                : new float[]{1920.0F, 1080.0F};
        } else {
            return new float[]{1920.0F, 1080.0F};
        }
    }

    public boolean snapToGrid() {
        return this.snapToGrid;
    }

    public void toggleSnapToGrid() {
        this.snapToGrid = !this.snapToGrid;
        this.save();
    }

    public String watermarkLabel() {
        return this.watermarkLabel;
    }

    public void setWatermarkLabel(String label) {
        this.watermarkLabel = label;
    }

    public void reset() {
        this.moduleEnabled = true;

        for (HudSettings.Widget widget : HudSettings.Widget.values()) {
            this.enabledByWidget.put(widget, widget.enabledByDefault);
            this.place(widget, widget.defaultX, widget.defaultY);
            this.stylesByWidget.put(widget, new HudSettings.Style());
        }

        this.snapToGrid = false;
        this.watermarkLabel = "Veylance";
        this.save();
    }

    public Properties toProperties() {
        Properties properties = new Properties();
        properties.setProperty("layoutVersion", "11");
        properties.setProperty("moduleEnabled", Boolean.toString(this.moduleEnabled));

        for (HudSettings.Widget widget : HudSettings.Widget.values()) {
            String obj = widget.name().toLowerCase() + ".";
            properties.setProperty(obj + "enabled", Boolean.toString(this.enabled(widget)));
            properties.setProperty(obj + "x", Float.toString((Float)this.xByWidget.get(widget)));
            properties.setProperty(obj + "y", Float.toString((Float)this.yByWidget.get(widget)));
            properties.setProperty(obj + "anchorX", Integer.toString((Integer)this.anchorXByWidget.get(widget)));
            properties.setProperty(obj + "anchorY", Integer.toString((Integer)this.anchorYByWidget.get(widget)));
            HudSettings.Style style2 = this.style(widget);
            properties.setProperty(obj + "background", Boolean.toString(style2.background));
            properties.setProperty(obj + "indicator", Boolean.toString(style2.indicator));
            properties.setProperty(obj + "pinned", Boolean.toString(style2.pinned));
            properties.setProperty(obj + "blur", Integer.toString(style2.blur));
            properties.setProperty(obj + "mode", Integer.toString(style2.mode));
            properties.setProperty(obj + "opacity", Integer.toString(style2.opacity));
            properties.setProperty(obj + "hpView", Integer.toString(style2.hpView));
            properties.setProperty(obj + "scale", Float.toString(style2.scale));
            properties.setProperty(obj + "align", Integer.toString(style2.align));
            properties.setProperty(obj + "accent", Integer.toString(style2.accent));
            properties.setProperty(obj + "columns", Integer.toString(style2.columns));
            properties.setProperty(obj + "order", String.join(",", style2.order));
            properties.setProperty(obj + "hidden", String.join(",", style2.hidden));
            properties.setProperty(obj + "flipped", String.join(",", style2.flipped));
        }

        properties.setProperty("snapToGrid", Boolean.toString(this.snapToGrid));
        properties.setProperty("watermarkLabel", this.watermarkLabel);
        return properties;
    }

    public void save() {
        Properties obj = this.toProperties();

        try {
            AtomicProperties.store(configPath, obj, "Veylance HUD settings");
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public Path configFile() {
        return configPath;
    }

    public void loadPreset(Path path) throws IOException {
        this.readProperties(path);
        this.save();

    }

    private void load() {
        if (Files.isRegularFile(configPath)) {
            try {
                this.readProperties(configPath);
            } catch (Throwable failure) {
                if (!(failure instanceof IOException ioEx)) {
                    throw Exceptions.rethrow(failure);
                }
            }
        }

    }

    private void readProperties(Path path) throws IOException {
        Properties properties = new Properties();

        try (InputStream inputStream = Files.newInputStream(path)) {
            properties.load(inputStream);
        }

        this.applyProperties(properties);

    }

    public void loadAndSaveProperties(Properties properties) {
        this.applyProperties(properties);
        this.save();
    }

    private void applyProperties(Properties properties) {
        this.moduleEnabled = Boolean.parseBoolean(properties.getProperty("moduleEnabled", "true"));
        this.snapToGrid = Boolean.parseBoolean(properties.getProperty("snapToGrid", "false"));
        this.watermarkLabel = properties.getProperty("watermarkLabel", "Veylance");
        String property = properties.getProperty("layoutVersion", "1");
        boolean flag = !"11".equals(property);

        for (HudSettings.Widget widget : HudSettings.Widget.values()) {
            String obj = widget.name().toLowerCase() + ".";
            if (widget == Widget.GLOBALS && !properties.containsKey("globals.enabled") && properties.containsKey("party.enabled")) {
                obj = "party.";
            }
            boolean flag2 = Boolean.parseBoolean(properties.getProperty(obj + "enabled", Boolean.toString(widget.enabledByDefault)));
            float f = flag ? widget.defaultX : parseFloat(properties.getProperty(obj + "x"), widget.defaultX);
            float f2 = flag ? widget.defaultY : parseFloat(properties.getProperty(obj + "y"), widget.defaultY);
            this.enabledByWidget.put(widget, flag2);
            HudSettings.Style style2 = this.style(widget);
            style2.pinned = Boolean.parseBoolean(properties.getProperty(obj + "pinned", "false"));
            style2.background = Boolean.parseBoolean(properties.getProperty(obj + "background", "true"));
            style2.mode = Math.round(Math.max(-1.0F, Math.min(3.0F, parseFloat(properties.getProperty(obj + "mode"), -1.0F))));
            style2.opacity = Math.round(Math.max(10.0F, Math.min(100.0F, parseFloat(properties.getProperty(obj + "opacity"), 100.0F))));
            style2.hpView = Math.round(Math.max(0.0F, Math.min(1.0F, parseFloat(properties.getProperty(obj + "hpView"), 0.0F))));
            style2.blur = Math.round(Math.max(0.0F, Math.min(100.0F, parseFloat(properties.getProperty(obj + "blur"), 100.0F))));
            style2.scale = Math.max(0.4F, Math.min(2.5F, parseFloat(properties.getProperty(obj + "scale"), 1.0F)));
            style2.columns = Math.round(Math.max(0.0F, Math.min(64.0F, parseFloat(properties.getProperty(obj + "columns"), 0.0F))));
            style2.order.clear();
            style2.hidden.clear();

            for (String str : properties.getProperty(obj + "order", "").split(",")) {
                if (!str.isBlank()) {
                    style2.order.add(str.strip());
                }
            }

            for (String str2 : properties.getProperty(obj + "hidden", "").split(",")) {
                if (!str2.isBlank()) {
                    style2.hidden.add(str2.strip());
                }
            }

            style2.flipped.clear();

            for (String str3 : properties.getProperty(obj + "flipped", "").split(",")) {
                if (!str3.isBlank()) {
                    style2.flipped.add(str3.strip());
                }
            }

            this.place(widget, f, f2);
            if (!flag) {
                this.anchorXByWidget.put(widget, parseAnchor(properties.getProperty(obj + "anchorX"), (Integer)this.anchorXByWidget.get(widget)));
                this.anchorYByWidget.put(widget, parseAnchor(properties.getProperty(obj + "anchorY"), (Integer)this.anchorYByWidget.get(widget)));
            }
        }
    }

    private static int parseAnchor(String value, int fallback) {
        if (value == null) {
            return fallback;
        }

        try {
            int obj = Integer.parseInt(value.strip());
            return obj >= 0 && obj <= 2 ? obj : fallback;
        } catch (NumberFormatException failure) {
            return fallback;
        }

    }

    private static float parseFloat(String value, float fallback) {
        if (value == null) {
            return fallback;
        }

        try {
            float obj = Float.parseFloat(value);
            return Float.isFinite(obj) ? obj : fallback;
        } catch (NumberFormatException failure) {
            return fallback;
        }

    }

    private static HudSettings.Widget[] lmb_listed_1(int i) {
        return new HudSettings.Widget[i];
    }

    private static boolean lmb_listed_0(HudSettings.Widget widget) {
        return widget != HudSettings.Widget.ITEMS;
    }

    private static HudSettings.Style lmb_style_0(HudSettings.Widget widget) {
        return new HudSettings.Style();
    }

    public static Predicate<HudSettings.Widget> makePredicate11(HudSettings hudSettings) {
        return (_p0) -> hudSettings.enabled((HudSettings.Widget)_p0);
    }

    public static Consumer<HudSettings.Widget> makeConsumer(HudSettings hudSettings) {
        return (_p0) -> { hudSettings.toggle((HudSettings.Widget)_p0); };
    }

    public static HudSettings.Style readValue419(HudSettings.Widget widget) {
        return lmb_style_0(widget);
    }

    public static boolean readValue420(HudSettings.Widget widget) {
        return lmb_listed_0(widget);
    }

    public static HudSettings.Widget[] readValue421(int i) {
        return lmb_listed_1(i);
    }

    static {
        String[] obj = new String[0];
        Path configPath2 = ClientPaths.resolvePath("veylance-hud.properties", obj);
        configPath = configPath2;
        HudSettings instance = new HudSettings();
        INSTANCE = instance;
    }

    public static final class Style {
        public static final int[] accentColors;
        public static final String[] accentNames;
        public boolean background = true;
        public boolean indicator = true;
        public boolean pinned;
        public int blur = 100;
        public int mode = -1;
        public int opacity = 100;
        public int hpView;
        public float scale = 1.0F;
        public int align;
        public int accent;
        public int columns;
        public final List order = new ArrayList();
        public final Set hidden = new HashSet();
        public final Set flipped = new HashSet();

        public void copy(HudSettings.Style style) {
            this.background = style.background;
            this.indicator = style.indicator;
            this.blur = style.blur;
            this.scale = style.scale;
            this.align = style.align;
            this.accent = style.accent;
            this.mode = style.mode;
            this.opacity = style.opacity;
        }

        static {
            int[] accentColors2 = new int[]{0, -9586689, -39296, -9508952, -11413, -3697942};
            accentColors = accentColors2;
            String[] accentNames2 = new String[]{"Как в теме", "Голубой", "Розовый", "Зелёный", "Жёлтый", "Фиолетовый"};
            accentNames = accentNames2;
        }
    }

    public enum Widget {
        WATERMARK("Watermark", 20.0F, 20.0F, 291.88F, 36.0F, true, true),
        COORDINATES("Info", 20.0F, 982.0F, 251.3F, 78.0F, true, true),
        STAFF("Staff list", 1636.0F, 560.0F, 184.0F, 116.0F, true, true),
        KEYBINDS("Keybinds", 280.0F, 420.0F, 196.0F, 138.0F, true, true),
        POTIONS("Potions", 140.0F, 140.0F, 184.0F, 182.0F, true, true),
        COOLDOWNS("Cooldowns", 100.0F, 700.0F, 184.0F, 122.0F, true, true),
        NEAR_PLAYERS("Near players", 1616.0F, 80.0F, 184.0F, 158.0F, true, true),
        NOTIFICATIONS("Notifications", 841.27F, 860.0F, 237.47F, 120.0F, true, true),
        ITEMS("Item timers", 812.0F, 900.0F, 300.0F, 30.0F, true),
        TARGET("Target info", 857.0F, 673.0F, 206.0F, 91.0F, true, true),
        MEDIA("Media player", 827.6F, 20.0F, 264.8F, 36.0F, true, true),
        GLOBALS("Globals", 1476.0F, 340.0F, 184.0F, 131.0F, true, true),
        INVENTORY("Inventory", 1684.0F, 950.0F, 216.0F, 110.0F, true, true),
        HELPER("Helper", 1716.0F, 885.0F, 184.0F, 55.0F, true, true),
        HOTBAR("Hotbar", 794.0F, 1016.0F, 332.0F, 44.0F, true, true),
        ARMOR("Armor", 612.0F, 1016.0F, 136.0F, 44.0F, true, true);

        public final String label;
        public final float defaultX;
        public final float defaultY;
        public final float defaultWidth;
        public final float defaultHeight;
        public final boolean enabledByDefault;

        Widget(String str, float f, float f2, float f3, float f4, boolean flag) {
            this(str, f, f2, f3, f4, flag, false);
        }

        Widget(String str, float f, float f2, float f3, float f4, boolean flag, boolean flag2) {
            this.label = LabelTranslations.label(str);
            this.defaultX = flag2 ? f : grow(f, f3, 1920.0F);
            this.defaultY = flag2 ? f2 : grow(f2, f4, 1080.0F);
            this.defaultWidth = f3 * 1.0F;
            this.defaultHeight = f4 * 1.0F;
            this.enabledByDefault = flag;
        }

        public static float grow(float f, float f2, float f3) {
            float obj = f + f2 * 0.5F;
            if (obj < f3 / 3.0F) {
                return f * 1.0F;
            } else {
                return obj > f3 * 2.0F / 3.0F
                    ? f3 - (f3 - f - f2) * 1.0F - f2 * 1.0F
                    : f3 * 0.5F + (obj - f3 * 0.5F) * 1.0F - f2 * 1.0F * 0.5F;
            }
        }

        private static HudSettings.Widget[] $values() {
            return new HudSettings.Widget[]{
                WATERMARK,
                COORDINATES,
                STAFF,
                KEYBINDS,
                POTIONS,
                COOLDOWNS,
                NEAR_PLAYERS,
                NOTIFICATIONS,
                ITEMS,
                TARGET,
                MEDIA,
                GLOBALS,
                INVENTORY,
                HELPER,
                HOTBAR,
                ARMOR
            };
        }
    }
}
