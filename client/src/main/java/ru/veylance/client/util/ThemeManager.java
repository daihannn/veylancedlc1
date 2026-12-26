package ru.veylance.client.util;
import ru.veylance.client.config.AtomicProperties;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.gui.LabelTranslations;
import ru.veylance.client.gui.MenuTheme;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

public final class ThemeManager {
    private static final Path configPath;
    private static final int[] draftPalette;
    private final List themes = new ArrayList();
    private long revision;
    private int activeThemeIndex;
    private int draftPrimary;
    private int draftSecond;
    private boolean presetsV4Migrated;
    private int blur;
    private int opacity;
    private int radius;
    private boolean glow;
    private boolean animations;
    private boolean gradient;
    private boolean tooltips;
    private int fontSize;
    public static final int count308 = 0;
    public static final int count309 = 1;
    public static final int count310 = 2;
    public static final String[] labelArray42;
    private int mode;
    public static final String[] labelArray43;
    public static final ThemeManager INSTANCE;
    private int preset;
    private int accent;
    private int round;
    private int windowOpacity;
    private int font;
    private int blurStrength;
    private boolean sounds;
    private String customFont;
    private final List customLooks;
    private int customAccent;
    private final ThemeManager.Eased easedPrimary;
    private final ThemeManager.Eased easedSecond;

    private static ThemeManager.Theme[] builtinThemes() {
        return new ThemeManager.Theme[]{
            new ThemeManager.Theme("Veylance", -9586689, -11568129),
            new ThemeManager.Theme("Sakura", -546600, -3697942),
            new ThemeManager.Theme("Mint", -9508952, -11546136),
            new ThemeManager.Theme("Amethyst", -5796870, -757066),
            new ThemeManager.Theme("Sunset", -19129, -39296),
            new ThemeManager.Theme("Mono", -1, -6511697),
            new ThemeManager.Theme("Crimson", -38015, -19129),
            new ThemeManager.Theme("Ocean", -11546136, -9586689),
            new ThemeManager.Theme("Lime", -4656533, -9508952),
            new ThemeManager.Theme("Indigo", -8286984, -4160260),
            new ThemeManager.Theme("Rose Gold", -739680, -546600),
            new ThemeManager.Theme("Aurora", -10556716, -5796870),
            new ThemeManager.Theme("Lava", -38339, -16059),
            new ThemeManager.Theme("Toxic", -6029489, -13639504),
            new ThemeManager.Theme("Frost", -4267009, -8410881),
            new ThemeManager.Theme("Peach", -20071, -33098),
            new ThemeManager.Theme("Galaxy", -8626945, -41784),
            new ThemeManager.Theme("Gold", -11413, -24765)
        };
    }

    private ThemeManager() {
        this.draftPrimary = draftPalette[0];
        this.draftSecond = draftPalette[1];
        this.blur = 30;
        this.opacity = 72;
        this.radius = 9;
        this.glow = true;
        this.animations = true;
        this.gradient = true;
        this.tooltips = true;
        this.fontSize = 12;
        this.mode = 0;
        this.preset = 0;
        this.round = 14;
        this.windowOpacity = 96;
        this.blurStrength = 40;
        this.sounds = true;
        this.customFont = "";
        this.customLooks = new ArrayList();
        this.customAccent = 8162559;
        this.easedPrimary = new ThemeManager.Eased();
        this.easedSecond = new ThemeManager.Eased();
        this.load();
        this.migrateBuiltinThemes();
    }

    private void migrateBuiltinThemes() {
        if (!this.presetsV4Migrated) {
            this.presetsV4Migrated = true;
            String str = this.activeThemeIndex >= 0 && this.activeThemeIndex < this.themes.size()
                ? ((ThemeManager.Theme)this.themes.get(this.activeThemeIndex)).name()
                : "Veylance";
            ArrayList list = new ArrayList();

            for (ThemeManager.Theme theme : (Iterable<ThemeManager.Theme>)(Object)(this.themes)) {
                boolean obj = false;

                for (ThemeManager.Theme theme2 : builtinThemes()) {
                    if (theme2.name().equalsIgnoreCase(theme.name())) {
                        obj = true;
                    }
                }

                if (theme.name().matches("(?iu)(red|blue|green) theme|(красная|синяя|зелёная|зеленая) тема")) {
                    obj = true;
                }

                for (ThemeManager.Theme theme3 : (Iterable<ThemeManager.Theme>)(Object)(list)) {
                    if (theme3.name().equals(theme.name()) && theme3.primary() == theme.primary() && theme3.second() == theme.second()) {
                        obj = true;
                    }
                }

                if (!obj) {
                    list.add(theme);
                }
            }

            this.themes.clear();
            this.themes.addAll(List.of(builtinThemes()));
            this.themes.addAll(list);
            this.activeThemeIndex = 0;

            for (int activeThemeIndex = 0; activeThemeIndex < this.themes.size(); activeThemeIndex++) {
                if (((ThemeManager.Theme)this.themes.get(activeThemeIndex)).name().equals(str)) {
                    this.activeThemeIndex = activeThemeIndex;
                    break;
                }
            }

            this.revision++;

            try {
                this.save();
            } catch (RuntimeException runtimeException) {
            }
        }
    }

    public int mode() {
        return this.mode;
    }

    public boolean light() {
        return this.mode == 1;
    }

    public void setMode(int mode) {
        int obj = Math.max(0, Math.min(2, mode));
        if (obj != this.mode) {
            this.setPreset(obj);
        }
    }

    public int preset() {
        return this.preset;
    }

    public void setPreset(int preset) {
        this.preset = Math.max(0, Math.min(labelArray43.length - 1, preset));
        this.mode = this.preset == 5 ? 1 : (this.preset >= 3 ? 0 : this.preset);
        this.revision++;
        this.save();
    }

    public int accent() {
        return this.accent;
    }

    public void setAccent(int accent) {
        this.accent = Math.max(0, Math.min(5, accent));
        this.save();
    }

    public int customAccent() {
        return this.customAccent;
    }

    public void setCustomAccent(int rgb) {
        this.customAccent = rgb & 16777215;
        this.accent = 5;
        this.save();
    }

    public int round() {
        return this.round;
    }

    public void setRound(int round) {
        this.round = Math.max(0, Math.min(20, round));
        this.save();
    }

    public int windowOpacity() {
        return this.windowOpacity;
    }

    public int blurStrength() {
        return this.blurStrength;
    }

    public void setBlurStrength(int strength) {
        this.blurStrength = Math.max(40, Math.min(100, strength));
        this.save();
    }

    public void setWindowOpacity(int opacity) {
        this.windowOpacity = Math.max(40, Math.min(100, opacity));
        this.save();
    }

    public int font() {
        return this.font;
    }

    public void setFont(int font) {
        this.font = Math.max(0, Math.min(3, font));
        this.save();
    }

    public String customFont() {
        return this.customFont;
    }

    public void setCustomFont(String fontName) {
        this.customFont = fontName == null ? "" : fontName;
        this.font = 3;
        this.save();
    }

    public boolean sounds() {
        return this.sounds;
    }

    public void setSounds(boolean enabled) {
        this.sounds = enabled;
        this.save();
    }

    public List customLooks() {
        ArrayList obj = new ArrayList();
        Iterator it = this.customLooks.iterator();

        while (it.hasNext()) {
            String[] obj2 = ((String)it.next()).split("[|]");
            if (obj2.length == 6) {
                obj.add(obj2);
            }
        }

        return obj;
    }

    public String saveCustomLook() {
        String obj = "Своя тема " + (this.customLooks.size() + 1);
        this.customLooks.add(obj + "|" + this.preset + "|" + this.accent + "|" + this.round + "|" + this.windowOpacity + "|" + this.font);
        this.save();
        return obj;
    }

    public String exportLook() {
        return "veylance-look:" + this.preset + ";" + this.accent + ";" + this.round + ";" + this.windowOpacity + ";" + this.font;
    }

    public boolean importLook(String encodedLook) {
        if (!encodedLook.startsWith("veylance-look:")) {
            return false;
        }

        String[] obj = encodedLook.substring(13).split(";");
        if (obj.length != 5) {
            return false;
        }

        try {
            this.customLooks
                .add(
                    "Импорт "
                        + (this.customLooks.size() + 1)
                        + "|"
                        + Integer.parseInt(obj[0])
                        + "|"
                        + Integer.parseInt(obj[1])
                        + "|"
                        + Integer.parseInt(obj[2])
                        + "|"
                        + Integer.parseInt(obj[3])
                        + "|"
                        + Integer.parseInt(obj[4])
                );
        } catch (NumberFormatException failure) {
            return false;
        }

        this.save();
        return true;

    }

    public void applyCustomLook(String[] look) {
        try {
            this.accent = Integer.parseInt(look[2]);
            this.round = Integer.parseInt(look[3]);
            this.windowOpacity = Integer.parseInt(look[4]);
            this.font = Integer.parseInt(look[5]);
            this.setPreset(Integer.parseInt(look[1]));
        } catch (NumberFormatException numberFormatException) {
        }

    }

    public void removeCustomLook(int index) {
        if (index >= 0 && index < this.customLooks.size()) {
            this.customLooks.remove(index);
            this.save();
        }
    }

    public void resetUi() {
        this.accent = 0;
        this.round = 14;
        this.windowOpacity = 96;
        this.blurStrength = 40;
        this.font = 1;
        this.fontSize = 12;
        this.sounds = true;
        this.animations = true;
        this.gradient = true;
        this.tooltips = true;
        this.glow = true;
        this.setPreset(this.preset);
    }

    public void cycleMode() {
        this.setMode((this.mode + 1) % 3);
    }

    public int blur() {
        return this.blur;
    }

    public int opacity() {
        return this.opacity;
    }

    public int radius() {
        return this.radius;
    }

    public boolean glow() {
        return this.glow;
    }

    public boolean animations() {
        return this.animations;
    }

    public void setBlur(int blur) {
        this.blur = Math.max(0, Math.min(100, blur));
        this.save();
    }

    public void setOpacity(int opacity) {
        this.opacity = Math.max(30, Math.min(100, opacity));
        this.save();
    }

    public void setRadius(int radius) {
        this.radius = Math.max(0, Math.min(16, radius));
        this.save();
    }

    public void setGlow(boolean enabled) {
        this.glow = enabled;
        this.save();
    }

    public void setAnimations(boolean enabled) {
        this.animations = enabled;
        this.save();
    }

    public boolean gradient() {
        return this.gradient;
    }

    public void setGradient(boolean enabled) {
        this.gradient = enabled;
        this.save();
    }

    public boolean tooltips() {
        return this.tooltips;
    }

    public void setTooltips(boolean enabled) {
        this.tooltips = enabled;
        this.save();
    }

    public int fontSize() {
        return this.fontSize;
    }

    public void setFontSize(int fontSize) {
        this.fontSize = Math.max(11, Math.min(13, fontSize));
        this.save();
    }

    public int secondColor() {
        return this.easedSecond.toward(ThemeManager.Theme.readSecond((ThemeManager.Theme)this.themes.get(this.activeThemeIndex)));
    }

    public void setThemeColors(ThemeManager.Theme theme, int primary, int second) {
        int obj = this.themes.indexOf(theme);
        if (obj >= 0) {
            this.themes.set(obj, new ThemeManager.Theme(theme.name(), 0xFF000000 | primary, 0xFF000000 | second));
            this.revision++;
            this.save();
        }
    }

    public boolean add(String str, int i, int i2) {
        this.draftPrimary = 0xFF000000 | i;
        this.draftSecond = 0xFF000000 | i2;
        return this.add(str);
    }

    public List themes() {
        return List.copyOf(this.themes);
    }

    public long revision() {
        return this.revision;
    }

    public int activeThemeIndex() {
        return this.activeThemeIndex;
    }

    public int primaryColor() {
        this.easedSecond.toward(ThemeManager.Theme.readSecond((ThemeManager.Theme)this.themes.get(this.activeThemeIndex)));
        return this.easedPrimary.toward(ThemeManager.Theme.readPrimary((ThemeManager.Theme)this.themes.get(this.activeThemeIndex)));
    }

    public int draftPrimary() {
        return this.draftPrimary;
    }

    public int draftSecond() {
        return this.draftSecond;
    }

    public void resetThemeDefaults() {
        this.activeThemeIndex = 0;
        this.blur = 30;
        this.opacity = 72;
        this.radius = 9;
        this.glow = true;
        this.animations = true;
        this.save();
    }

    public void selectTheme(ThemeManager.Theme theme) {
        int activeThemeIndex = this.themes.indexOf(theme);
        if (activeThemeIndex >= 0) {
            this.activeThemeIndex = activeThemeIndex;
            this.save();
        }
    }

    public void cycleDraftColor(boolean primary) {
        int obj = primary ? this.draftPrimary : this.draftSecond;
        int i = draftPalette[0];

        for (int i2 = 0; i2 < draftPalette.length; i2++) {
            if (draftPalette[i2] == obj) {
                i = draftPalette[(i2 + 1) % draftPalette.length];
                break;
            }
        }

        if (primary) {
            this.draftPrimary = i;
        } else {
            this.draftSecond = i;
        }

        this.save();
    }

    public void setDraftColor(boolean primary, int argb) {
        if (primary) {
            this.draftPrimary = argb;
        } else {
            this.draftSecond = argb;
        }

        this.save();
    }

    public boolean add(String str) {
        String obj = str.strip();
        if (!obj.isEmpty() && this.themes.size() < 48) {
            if (obj.length() > 24) {
                obj = obj.substring(0, 24).strip();
            }

            this.themes.add(new ThemeManager.Theme(obj, this.draftPrimary, this.draftSecond));
            this.activeThemeIndex = this.themes.size() - 1;
            this.revision++;
            this.save();
            return true;
        } else {
            return false;
        }
    }

    public boolean isBuiltinTheme(ThemeManager.Theme theme) {
        for (ThemeManager.Theme theme2 : builtinThemes()) {
            if (theme2.name().equalsIgnoreCase(theme.name())) {
                return true;
            }
        }

        return false;
    }

    public boolean addCustomTheme(int primary, int second) {
        int obj = 1;
        Iterator it = this.themes.iterator();

        while (it.hasNext()) {
            if (!this.isBuiltinTheme((ThemeManager.Theme)it.next())) {
                obj++;
            }
        }

        return this.add("Своя " + obj, primary, second);
    }

    public boolean remove(ThemeManager.Theme theme) {
        if (this.themes.size() <= 1) {
            return false;
        }

        int obj = this.themes.indexOf(theme);
        if (obj < 0) {
            return false;
        }

        this.themes.remove(obj);
        if (this.activeThemeIndex >= this.themes.size()) {
            this.activeThemeIndex = this.themes.size() - 1;
        } else if (obj < this.activeThemeIndex) {
            this.activeThemeIndex--;
        }

        this.revision++;
        this.save();
        return true;
    }

    public boolean renameThemeUsingDraft(ThemeManager.Theme theme, String name) {
        int obj = this.themes.indexOf(theme);
        String str = name.strip();
        if (obj >= 0 && !str.isEmpty()) {
            if (str.length() > 24) {
                str = str.substring(0, 24).strip();
            }

            this.themes.set(obj, new ThemeManager.Theme(str, this.draftPrimary, this.draftSecond));
            this.revision++;
            this.save();
            return true;
        } else {
            return false;
        }
    }

    private void load() {
        if (Files.isRegularFile(configPath)) {
            try {
                this.applyProperties(AtomicProperties.load(configPath));
            } catch (Throwable failure) {
                if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                    throw Exceptions.rethrow(failure);
                }

                Exception obj = (Exception)failure;
                this.themes.clear();
            }
        }

        if (this.themes.isEmpty()) {
            this.resetBuiltinThemes();
        }

    }

    public void loadAndSaveProperties(Properties properties) {
        this.applyProperties(properties);
        this.revision++;
        this.save();
    }

    private void applyProperties(Properties properties) {
        this.themes.clear();

        try {
            int obj = Math.max(0, Math.min(256, Integer.parseInt(properties.getProperty("count", "0"))));

            for (int i = 0; i < obj; i++) {
                String property = properties.getProperty(i + ".name");
                if (property != null && !property.isBlank()) {
                    this.themes
                        .add(
                            new ThemeManager.Theme(
                                property.strip(),
                                parseRgb(properties.getProperty(i + ".primary"), draftPalette[0]),
                                parseRgb(properties.getProperty(i + ".second"), draftPalette[1])
                            )
                        );
                }
            }

            this.activeThemeIndex = Math.max(0, Math.min(this.themes.size() - 1, Integer.parseInt(properties.getProperty("active", "0"))));
            this.draftPrimary = parseRgb(properties.getProperty("draftPrimary"), draftPalette[0]);
            this.draftSecond = parseRgb(properties.getProperty("draftSecond"), draftPalette[1]);
            this.presetsV4Migrated = Boolean.parseBoolean(properties.getProperty("presets.v4", "false"));
            this.blur = Math.max(0, Math.min(100, Integer.parseInt(properties.getProperty("ui.blur", "30"))));
            this.opacity = Math.max(30, Math.min(100, Integer.parseInt(properties.getProperty("ui.opacity", "72"))));
            this.radius = Math.max(0, Math.min(16, Integer.parseInt(properties.getProperty("ui.radius", "9"))));
            this.glow = Boolean.parseBoolean(properties.getProperty("ui.glow", "true"));
            this.animations = Boolean.parseBoolean(properties.getProperty("ui.animations", "true"));
            this.mode = Math.max(0, Math.min(2, Integer.parseInt(properties.getProperty("ui.mode", "0"))));
            this.preset = Math.max(0, Math.min(labelArray43.length - 1, Integer.parseInt(properties.getProperty("ui.preset", Integer.toString(this.mode)))));
            this.mode = this.preset == 5 ? 1 : (this.preset >= 3 ? 0 : this.preset);
            this.accent = Math.max(0, Math.min(5, Integer.parseInt(properties.getProperty("ui.accent", "0"))));

            try {
                this.customAccent = Integer.parseUnsignedInt(properties.getProperty("ui.accentCustom", "7C8CFF"), 16) & 16777215;
            } catch (NumberFormatException numberFormatException) {
            }

            this.round = Math.max(0, Math.min(20, Integer.parseInt(properties.getProperty("ui.round", "14"))));
            this.windowOpacity = Math.max(40, Math.min(100, Integer.parseInt(properties.getProperty("ui.windowOpacity", "96"))));
            this.blurStrength = Math.max(40, Math.min(100, Integer.parseInt(properties.getProperty("ui.blurStrength", "40"))));
            this.font = Math.max(0, Math.min(3, Integer.parseInt(properties.getProperty("ui.font", "1"))));
            this.customFont = properties.getProperty("ui.customFont", "");
            this.sounds = Boolean.parseBoolean(properties.getProperty("ui.sounds", "true"));
            this.gradient = Boolean.parseBoolean(properties.getProperty("ui.gradient", "true"));
            this.tooltips = Boolean.parseBoolean(properties.getProperty("ui.tooltips", "true"));
            this.fontSize = Math.max(11, Math.min(13, Integer.parseInt(properties.getProperty("ui.fontSize", "12"))));
            this.customLooks.clear();
            int i2 = Math.max(0, Math.min(64, Integer.parseInt(properties.getProperty("custom.count", "0"))));

            for (int i3 = 0; i3 < i2; i3++) {
                String property2 = properties.getProperty("custom." + i3);
                if (property2 != null) {
                    this.customLooks.add(property2);
                }
            }
        } catch (RuntimeException failure2) {
            this.themes.clear();
        }

        if (this.themes.isEmpty()) {
            this.resetBuiltinThemes();
        }

        this.migrateBuiltinThemes();

    }

    private void resetBuiltinThemes() {
        this.themes.clear();
        this.themes.addAll(List.of(builtinThemes()));
        this.presetsV4Migrated = true;
        this.activeThemeIndex = 0;
        this.draftPrimary = draftPalette[0];
        this.draftSecond = draftPalette[0];
    }

    public Properties toProperties() {
        Properties properties = new Properties();
        properties.setProperty("count", Integer.toString(this.themes.size()));
        properties.setProperty("active", Integer.toString(this.activeThemeIndex));
        properties.setProperty("draftPrimary", String.format(Locale.ROOT, "%06X", this.draftPrimary & 16777215));
        properties.setProperty("draftSecond", String.format(Locale.ROOT, "%06X", this.draftSecond & 16777215));
        properties.setProperty("presets.v4", Boolean.toString(this.presetsV4Migrated));
        properties.setProperty("ui.blur", Integer.toString(this.blur));
        properties.setProperty("ui.opacity", Integer.toString(this.opacity));
        properties.setProperty("ui.radius", Integer.toString(this.radius));
        properties.setProperty("ui.glow", Boolean.toString(this.glow));
        properties.setProperty("ui.animations", Boolean.toString(this.animations));
        properties.setProperty("ui.mode", Integer.toString(this.mode));
        properties.setProperty("ui.preset", Integer.toString(this.preset));
        properties.setProperty("ui.accent", Integer.toString(this.accent));
        properties.setProperty("ui.accentCustom", String.format("%06X", this.customAccent));
        properties.setProperty("ui.round", Integer.toString(this.round));
        properties.setProperty("ui.windowOpacity", Integer.toString(this.windowOpacity));
        properties.setProperty("ui.blurStrength", Integer.toString(this.blurStrength));
        properties.setProperty("ui.font", Integer.toString(this.font));
        properties.setProperty("ui.customFont", this.customFont);
        properties.setProperty("ui.sounds", Boolean.toString(this.sounds));
        properties.setProperty("ui.gradient", Boolean.toString(this.gradient));
        properties.setProperty("ui.tooltips", Boolean.toString(this.tooltips));
        properties.setProperty("ui.fontSize", Integer.toString(this.fontSize));
        properties.setProperty("custom.count", Integer.toString(this.customLooks.size()));

        for (int i = 0; i < this.customLooks.size(); i++) {
            properties.setProperty("custom." + i, (String)this.customLooks.get(i));
        }

        for (int i2 = 0; i2 < this.themes.size(); i2++) {
            ThemeManager.Theme obj = (ThemeManager.Theme)this.themes.get(i2);
            properties.setProperty(i2 + ".name", ThemeManager.Theme.readName(obj));
            properties.setProperty(i2 + ".primary", String.format(Locale.ROOT, "%06X", ThemeManager.Theme.readPrimary(obj) & 16777215));
            properties.setProperty(i2 + ".second", String.format(Locale.ROOT, "%06X", ThemeManager.Theme.readSecond(obj) & 16777215));
        }

        return properties;
    }

    private void save() {
        Properties obj = this.toProperties();

        try {
            AtomicProperties.store(configPath, obj, "Veylance themes");
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    private static int parseRgb(String value, int fallback) {
        if (value != null && !value.isBlank()) {
            try {
                return 0xFF000000 | Integer.parseInt(value.trim(), 16);
            } catch (NumberFormatException failure) {
                return fallback;
            }
        } else {
            return fallback;
        }

    }

    public static int calcNum19() {
        boolean obj = INSTANCE.light();
        float f;
        if (obj) {
            f = 0.94F;
        } else {
            f = 0.88F;
        }

        return MenuTheme.glassFill(0.6F, f);
    }

    public static boolean evalCheck72() {
        return INSTANCE.light();
    }

    public static boolean evalCheck388() {
        int obj = INSTANCE.mode();
        return obj == 2;
    }

    static {
        String[] obj = new String[0];
        Path configPath2 = ClientPaths.resolvePath("veylance-themes.properties", obj);
        configPath = configPath2;
        int[] draftPalette2 = new int[]{-8090625, -9533736, -3902862, -7356566, -2051750, -2848040};
        draftPalette = draftPalette2;
        String[] strings = new String[]{"Тёмное", "Светлое", "Блюр"};
        labelArray42 = strings;
        String[] strings2 = new String[]{"Dark", "Light", "Blur", "AMOLED", "Graphite", "Paper", "Classic"};
        labelArray43 = strings2;
        ThemeManager instance = new ThemeManager();
        INSTANCE = instance;
    }

    public static final class Eased {
        private float ratio715 = -1.0F;
        private float ratio716;
        private float ratio717;
        private long stamp112;

        public int toward(int i) {
            float obj = i >> 16 & 0xFF;
            float f = i >> 8 & 0xFF;
            float f2 = i & 0xFF;
            long l = System.nanoTime();
            if (this.ratio715 < 0.0F) {
                this.ratio715 = obj;
                this.ratio716 = f;
                this.ratio717 = f2;
                this.stamp112 = l;
            }

            float obj2 = Math.min(0.1F, (float)(l - this.stamp112) / 1.0E9F);
            this.stamp112 = l;
            float f3 = 1.0F - (float)Math.exp(-obj2 * 9.0F);
            this.ratio715 = this.ratio715 + (obj - this.ratio715) * f3;
            this.ratio716 = this.ratio716 + (f - this.ratio716) * f3;
            this.ratio717 = this.ratio717 + (f2 - this.ratio717) * f3;
            if (Math.abs(obj - this.ratio715) < 0.5F) {
                this.ratio715 = obj;
            }

            if (Math.abs(f - this.ratio716) < 0.5F) {
                this.ratio716 = f;
            }

            if (Math.abs(f2 - this.ratio717) < 0.5F) {
                this.ratio717 = f2;
            }

            return i & 0xFF000000 | Math.round(this.ratio715) << 16 | Math.round(this.ratio716) << 8 | Math.round(this.ratio717);
        }
    }

    public record Theme(String name, int primary, int second) {
        public String displayName() {
            label41:
            if (this.primary == this.second) {
                String name = this.name;
                switch (name) {
                    case "Red theme":
                        if (this.primary != -31612) {
                            break label41;
                        }
                        break;
                    case "Blue theme":
                        if (this.primary != -8081409) {
                            break label41;
                        }
                        break;
                    case "Green theme":
                        if (this.primary != -3080316) {
                            break label41;
                        }
                        break;
                    default:
                        break label41;
                }

                boolean obj = true;
                return obj ? LabelTranslations.label(this.name) : this.name;
            }

            boolean obj = false;
            return obj ? LabelTranslations.label(this.name) : this.name;
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, ThemeManager.Theme.class, "name;primary;second", "1:name\n1:primary\n1:second");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ThemeManager.Theme.class, "name;primary;second", "1:name\n1:primary\n1:second");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, ThemeManager.Theme.class, "name;primary;second", "1:name\n1:primary\n1:second");
        }

        public static int readSecond(ThemeManager.Theme theme) {
            return theme.second;
        }

        public static int readPrimary(ThemeManager.Theme theme) {
            return theme.primary;
        }

        public static String readName(ThemeManager.Theme theme) {
            return theme.name;
        }
    }
}
