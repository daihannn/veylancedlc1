package ru.veylance.client.gui;
import ru.veylance.client.config.AtomicProperties;
import ru.veylance.client.config.ClientPaths;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import ru.veylance.client.util.Exceptions;

public final class ClickGuiSettings {
    private static final Path CONFIG_PATH;
    public static final ClickGuiSettings INSTANCE;
    public static final int LAYOUT = 1;
    private boolean musicPause = true;
    private boolean musicHotkeys = true;
    private float scale = 0.84F;
    private static final int MAX_CATEGORY = 13;
    private static final String SCROLL_KEY_PATTERN = "[A-Za-z0-9_.-]{1,64}";
    private static final int MAX_SCROLL_ENTRIES = 64;
    private static final float MAX_SCROLL = 100000.0F;
    private int category = 3;
    private String moduleSearch="";
    private int searchCategory=0;
    public String moduleSearch() { return moduleSearch; }
    public int searchCategory() { return searchCategory; }
    public void rememberSearch(String text,int category) { moduleSearch=text==null?"":text.substring(0,Math.min(32,text.length()));searchCategory=Math.clamp(category,0,4); }
    private int page;
    private float scroll;
    private boolean elementsOpen;
    private Set expandedModules = Set.of();
    private Set expandedGroups = Set.of();
    private Map scrolls = Map.of();

    private ClickGuiSettings() {
        try {
            this.loadProperties(CONFIG_PATH, true);
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public int layout() {
        return 1;
    }

    public boolean musicPause() {
        return this.musicPause;
    }

    public void setMusicPause(boolean enabled) {
        this.musicPause = enabled;
        this.save();
    }

    public boolean musicHotkeys() {
        return this.musicHotkeys;
    }

    public void setMusicHotkeys(boolean enabled) {
        this.musicHotkeys = enabled;
        this.save();
    }

    public float scale() {
        return this.scale;
    }

    public int category() {
        return this.category;
    }

    public int page() {
        return this.page;
    }

    public float scroll() {
        return this.scroll;
    }

    public boolean elementsOpen() {
        return this.elementsOpen;
    }

    public Set expandedModules() {
        return this.expandedModules;
    }

    public Set expandedGroups() {
        return this.expandedGroups;
    }

    public Map scrolls() {
        return this.scrolls;
    }

    public void rememberScrolls(Map scrolls) {
        HashMap obj = new HashMap();
        scrolls.forEach(makeBiConsumer7(obj));
        this.scrolls = Map.copyOf(obj);
    }

    public void rememberLayout(int category, Set expandedModules, boolean elementsOpen, Set expandedGroups, float scroll, int page) {
        this.category = Math.max(0, Math.min(14, category));
        this.expandedModules = Set.copyOf(expandedModules);
        this.elementsOpen = elementsOpen;
        this.expandedGroups = Set.copyOf(expandedGroups);
        this.scroll = Float.isFinite(scroll) ? Math.max(0.0F, scroll) : 0.0F;
        this.page = Math.max(0, page);
    }

    public void setScale(float scale) {
        this.scale = Math.max(0.6F, Math.min(1.1F, scale));
        this.save();
    }

    public Properties toProperties() {
        Properties properties = new Properties();
        properties.setProperty("scale", Float.toString(this.scale));
        properties.setProperty("scaleVersion", "2");
        properties.setProperty("musicPause", Boolean.toString(this.musicPause));
        properties.setProperty("musicHotkeys", Boolean.toString(this.musicHotkeys));
        properties.setProperty("category", Integer.toString(this.category));
        properties.setProperty("moduleSearch",this.moduleSearch);
        properties.setProperty("searchCategory",Integer.toString(this.searchCategory));
        properties.setProperty("expandedModules", joinIds(this.expandedModules));
        properties.setProperty("expandedGroups", joinIds(this.expandedGroups));
        properties.setProperty("elementsOpen", Boolean.toString(this.elementsOpen));
        properties.setProperty("scroll", Float.toString(this.scroll));
        properties.setProperty("page", Integer.toString(this.page));
        properties.setProperty(
            "scrolls", (String)this.scrolls.entrySet().stream().sorted(Entry.comparingByKey()).map(((Function)((_p0) -> ClickGuiSettings.readValue186((Entry)_p0)))).collect(Collectors.joining(","))
        );
        return properties;
    }

    public void save() {
        Properties obj = this.toProperties();

        try {
            AtomicProperties.store(CONFIG_PATH, obj, "Veylance GUI");
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public Path configFile() {
        return CONFIG_PATH;
    }

    public void loadPreset(Path path) throws IOException {
        this.loadProperties(path, false);
        this.save();

    }

    private static String joinIds(Set ids) {
        return (String)(ids.stream().sorted().collect(Collectors.joining(",")));
    }

    private static Set parseIds(String value) {
        return (Set)Arrays.stream(value.split(",")).filter(((Predicate)((_p0) -> ClickGuiSettings.readValue187((String)_p0)))).limit(512L).collect(Collectors.toUnmodifiableSet());
    }

    private void loadProperties(Path path, boolean includeLayout) throws IOException {
        Properties properties = new Properties();

        try (InputStream inputStream = Files.newInputStream(path)) {
            properties.load(inputStream);
        }

        this.applyProperties(properties, includeLayout);

    }

    public void applyAndSaveProperties(Properties properties) {
        this.applyProperties(properties, true);
        this.save();
    }

    private void applyProperties(Properties properties, boolean includeLayout) {
        try {
            float obj = Float.parseFloat(properties.getProperty("scale", "0.84"));
            if (!properties.containsKey("scaleVersion") && Math.abs(obj - 0.78F) < 0.001F) {
                obj = 0.84F;
            }

            this.scale = Float.isFinite(obj) ? Math.max(0.6F, Math.min(1.1F, obj)) : 0.84F;
        } catch (NumberFormatException failure) {
            this.scale = 0.84F;
        }

        this.musicPause = Boolean.parseBoolean(properties.getProperty("musicPause", "true"));
        this.musicHotkeys = Boolean.parseBoolean(properties.getProperty("musicHotkeys", "true"));
        if (includeLayout) {
            String savedSearch=properties.getProperty("moduleSearch", "");
            int savedCategory=0;
            try { savedCategory=Integer.parseInt(properties.getProperty("searchCategory","0")); } catch(NumberFormatException ignored) {}
            rememberSearch(savedSearch,savedCategory);
            try {
                this.category = Math.max(0, Math.min(14, Integer.parseInt(properties.getProperty("category", "3"))));
            } catch (NumberFormatException failure2) {
                this.category = 3;
            }

            this.expandedModules = parseIds(properties.getProperty("expandedModules", ""));
            this.expandedGroups = parseIds(properties.getProperty("expandedGroups", ""));
            this.elementsOpen = Boolean.parseBoolean(properties.getProperty("elementsOpen", "false"));

            try {
                this.scroll = Float.parseFloat(properties.getProperty("scroll", "0"));
                if (!Float.isFinite(this.scroll) || this.scroll < 0.0F) {
                    this.scroll = 0.0F;
                }
            } catch (NumberFormatException failure3) {
                this.scroll = 0.0F;
            }

            try {
                this.page = Math.max(0, Integer.parseInt(properties.getProperty("page", "0")));
            } catch (NumberFormatException failure4) {
                this.page = 0;
            }

            HashMap obj3 = new HashMap();

            for (String str : properties.getProperty("scrolls", "").split(",")) {
                int obj2 = str.lastIndexOf(58);
                if (obj2 > 0) {
                    try {
                        obj3.put(str.substring(0, obj2), Float.parseFloat(str.substring(obj2 + 1)));
                    } catch (NumberFormatException numberFormatException) {
                    }
                }
            }

            this.rememberScrolls(obj3);
        }

    }

    private static boolean lmb_ids_0(String str) {
        return str.matches("[A-Za-z0-9_.-]{1,128}");
    }

    private static String lmb_snapshot_0(Entry entry) {
        return (String)entry.getKey() + ":" + entry.getValue();
    }

    private static void lmb_rememberScrolls_0(Map map, String str, Float f) {
        if (str.matches("[A-Za-z0-9_.-]{1,64}") && f != null && Float.isFinite(f) && f > 0.5F && map.size() < 64) {
            map.put(str, Math.min(f, 100000.0F));
        }
    }

    public static BiConsumer<String, Float> makeBiConsumer7(Map map) {
        return (_p0, _p1) -> { ClickGuiSettings.writeValue115(map, (String)_p0, (Float)_p1); };
    }

    public static void writeValue115(Map map, String str, Float f) {
        lmb_rememberScrolls_0(map, str, f);
    }

    public static String readValue186(Entry entry) {
        return lmb_snapshot_0(entry);
    }

    public static boolean readValue187(String str) {
        return lmb_ids_0(str);
    }

    static {
        String[] obj = new String[0];
        Path configPath = ClientPaths.resolvePath("veylance-gui.properties", obj);
        CONFIG_PATH = configPath;
        ClickGuiSettings instance = new ClickGuiSettings();
        INSTANCE = instance;
    }

}
