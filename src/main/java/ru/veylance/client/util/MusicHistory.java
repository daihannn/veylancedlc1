package ru.veylance.client.util;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.api.SoundCloudPlayer;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

public final class MusicHistory {
    private static final Object LOGGER;
    public static final MusicHistory INSTANCE;
    private final Path historyFile;
    private final Map entries;
    private String currentTrackKey;
    private long lastSaveMillis;
    private boolean dirty;
    private final Path coverDirectory;
    private final Map coverTextures;
    private final Set missingCoverKeys;

    private MusicHistory() {
        String[] obj = new String[0];
        this.historyFile = ClientPaths.resolvePath("veylance-music.json", obj);
        this.entries = new LinkedHashMap();
        this.currentTrackKey = "";
        String[] strings = new String[0];
        this.coverDirectory = ClientPaths.resolvePath("veylance-music-covers", strings);
        this.coverTextures = new HashMap();
        this.missingCoverKeys = new HashSet();
        loadImpl(this);
    }

    public void observe() {
        observeImpl(this);
    }

    public Identifier cover(MusicHistory.Entry var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = instance;
        Object obj3 = MusicHistory.Entry.keyImpl(obj);
        Object obj4 = ((MusicHistory)instance).coverTextures.get(obj3);
        Identifier id = (Identifier)obj4;
        if (id == null && !((MusicHistory)instance).missingCoverKeys.contains(obj3)) {
            Object obj5 = coverPathImpl(instance, obj3);
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (!Files.exists((Path)obj5, linkOptionArr)) {
                int obj6 = ((MusicHistory)instance).coverTextures.size();
                int i = ((MusicHistory)instance).missingCoverKeys.size();
                if (obj6 + i < 400) {
                    ((MusicHistory)instance).missingCoverKeys.add(obj3);
                }

                return null;
            } else {
                try {
                    NativeImage obj7 = MusicArtworkCache.decodeImage(Files.readAllBytes((Path)obj5));
                    int i2 = ((MusicHistory)obj2).coverTextures.size();
                    String str = ("music/cover_" + i2);
                    Identifier id2 = Identifier.fromNamespaceAndPath("veylance", str);
                    id = id2;
                    TextureManager textureManager = Minecraft.getInstance().getTextureManager();
                    Supplier supplier = coverLabelSupplier();
                    DynamicTexture dynamicTexture = new DynamicTexture(supplier, obj7);
                    textureManager.register(id2, dynamicTexture);
                    ((MusicHistory)obj2).coverTextures.put(obj3, id2);
                } catch (Throwable $recoveredCaught9652) {
                    if (!($recoveredCaught9652 instanceof Exception ex)) {
                        throw Exceptions.rethrow($recoveredCaught9652);
                    }

                    ((MusicHistory)instance).missingCoverKeys.add(obj3);
                }

                return (Identifier)(id);
            }
        } else {
            return (Identifier)(id);
        }

        }

    public Identifier artwork(MusicHistory.Entry entry) {
        return (Identifier)artworkImpl(this, entry);
    }

    public void forgetMissing() {
        Object instance = this;
        ((MusicHistory)instance).missingCoverKeys.clear();
        }

    public List unfamiliar(int limit) {
        Object instance = this;
        Stream stream2 = ((MusicHistory)instance).entries.values().stream();
        Predicate pred = unfamiliarPredicate();
        Stream stream3 = stream2.filter(pred);
        Comparator comparator = Comparator.comparingLong(unfamiliarTimestamp());
        Comparator comparator2 = comparator.reversed();
        Stream stream4 = stream3.sorted(comparator2);
        long l = limit;
        return (List)(stream4.limit(l).toList());
        }

    public List recent(int limit) {
        Object instance = this;
        Stream stream2 = ((MusicHistory)instance).entries.values().stream();
        Comparator comparator = Comparator.comparingLong(recentTimestamp());
        Comparator comparator2 = comparator.reversed();
        Stream stream3 = stream2.sorted(comparator2);
        long l = limit;
        return (List)(stream3.limit(l).toList());
        }

    public List favorites() {
        Object instance = this;
        Stream stream2 = ((MusicHistory)instance).entries.values().stream();
        Predicate pred = favoritePredicate();
        Stream stream3 = stream2.filter(pred);
        Comparator comparator = Comparator.comparingLong(favoriteTimestamp());
        Comparator comparator2 = comparator.reversed();
        return (List)(stream3.sorted(comparator2).toList());
        }

    public List top(int limit) {
        return (List)topImpl(this, limit);
    }

    public MusicHistory.Entry entry(MediaPlaybackService.Track track) {
        return (MusicHistory.Entry)entryImpl(this, track);
    }

    public boolean favorite(MediaPlaybackService.Track track_arg) {
        Object instance = this;
        Object track = track_arg;
        Object obj = entryImpl(instance, track);
        return obj != null && ((MusicHistory.Entry)obj).favorite;
        }

    public void toggleFavorite(MusicHistory.Entry entry) {
        execStep34(this, entry);
    }

    public void toggleFavorite(MediaPlaybackService.Track var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (obj2 != null) {
            Map obj3 = ((MusicHistory)obj).entries;
            String str = ((MediaPlaybackService.Track)obj2).key();
            Function func = favoriteEntryFactory((MediaPlaybackService.Track)obj2);
            Object obj4 = obj3.computeIfAbsent(str, func);
            MusicHistory.Entry entry = (MusicHistory.Entry)obj4;
            execStep34(obj, entry);
        }
        }

    private void load() {
        loadImpl(this);
    }

    private static long lmb_save_0(MusicHistory.Entry var0_arg) {
        Object obj = var0_arg;
        return ((MusicHistory.Entry)obj).lastPlayedMillis;
        }

    private static MusicHistory.Entry lmb_toggleFavorite_0(MediaPlaybackService.Track var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        String str = ((MediaPlaybackService.Track)obj).title();
        String str2 = ((MediaPlaybackService.Track)obj).artist();
        String str3 = ((MediaPlaybackService.Track)obj).album();
        return (MusicHistory.Entry)(new MusicHistory.Entry(str, str2, str3));
        }

    private static int lmb_top_0(MusicHistory.Entry var0_arg) {
        Object obj = var0_arg;
        return ((MusicHistory.Entry)obj).plays;
        }

    private static long lmb_favorites_1(MusicHistory.Entry var0_arg) {
        Object obj = var0_arg;
        return ((MusicHistory.Entry)obj).lastPlayedMillis;
        }

    private static boolean lmb_favorites_0(MusicHistory.Entry var0_arg) {
        Object obj = var0_arg;
        return ((MusicHistory.Entry)obj).favorite;
        }

    private static long lmb_recent_0(MusicHistory.Entry var0_arg) {
        Object obj = var0_arg;
        return ((MusicHistory.Entry)obj).lastPlayedMillis;
        }

    private static long lmb_unfamiliar_1(MusicHistory.Entry var0_arg) {
        Object obj = var0_arg;
        return ((MusicHistory.Entry)obj).lastPlayedMillis;
        }

    private static boolean lmb_unfamiliar_0(MusicHistory.Entry var0_arg) {
        Object obj = var0_arg;
        int i = ((MusicHistory.Entry)obj).plays;
        return i <= 1;
        }

    private void lmb_artwork_0(MusicHistory.Entry var1_arg, String var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        if (obj3 != null && !((String)obj3).isEmpty()) {
            Minecraft obj4 = Minecraft.getInstance();
            Runnable task = applyArtworkTask((MusicHistory)obj, (MusicHistory.Entry)obj2, (String)obj3);
            obj4.execute(task);
        }
        }

    private void lmb_artwork_1(MusicHistory.Entry var1_arg, String var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        ((MusicHistory.Entry)obj2).artworkUrl = (String)obj3;
        ((MusicHistory)obj).dirty = true;
        }

    private static String lmb_cover_0() {
        return (String)("Veylance music cover");
        }

    private static MusicHistory.Entry lmb_observe_0(MediaPlaybackService.Track var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        String str = ((MediaPlaybackService.Track)obj).title();
        String str2 = ((MediaPlaybackService.Track)obj).artist();
        String str3 = ((MediaPlaybackService.Track)obj).album();
        return (MusicHistory.Entry)(new MusicHistory.Entry(str, str2, str3));
        }

    private static Function<String, MusicHistory.Entry> observedEntryFactory(MediaPlaybackService.Track track) {
        return makeReturn331(track);
    }

    private static Supplier<String> coverLabelSupplier() {
        return ((Supplier)(() -> MusicHistory.readValue645()));
    }

    private static Consumer<String> artworkResultConsumer(MusicHistory instance, MusicHistory.Entry entry) {
        return makeReturn332(instance, entry);
    }

    private static Predicate<MusicHistory.Entry> unfamiliarPredicate() {
        return ((Predicate)((_p0) -> MusicHistory.readValue646((MusicHistory.Entry)_p0)));
    }

    private static ToLongFunction unfamiliarTimestamp() {
        return ((ToLongFunction)((_p0) -> MusicHistory.readValue647((MusicHistory.Entry)_p0)));
    }

    private static ToLongFunction recentTimestamp() {
        return ((ToLongFunction)((_p0) -> MusicHistory.readValue648((MusicHistory.Entry)_p0)));
    }

    private static Predicate<MusicHistory.Entry> favoritePredicate() {
        return ((Predicate)((_p0) -> MusicHistory.readValue649((MusicHistory.Entry)_p0)));
    }

    private static ToLongFunction favoriteTimestamp() {
        return ((ToLongFunction)((_p0) -> MusicHistory.readValue650((MusicHistory.Entry)_p0)));
    }

    private static ToIntFunction playCountFunction() {
        return ((ToIntFunction)((_p0) -> MusicHistory.readValue652((MusicHistory.Entry)_p0)));
    }

    private static Function<String, MusicHistory.Entry> favoriteEntryFactory(MediaPlaybackService.Track track) {
        return makeReturn333(track);
    }

    private static ToLongFunction savedTimestamp() {
        return ((ToLongFunction)((_p0) -> MusicHistory.readValue654((MusicHistory.Entry)_p0)));
    }

    private static Runnable applyArtworkTask(MusicHistory instance, MusicHistory.Entry entry, String url) {
        return makeReturn334(instance, entry, url);
    }

    public static Object artworkImpl(Object instance, Object obj) {
        if (!((MusicHistory.Entry)obj).artworkUrl.isEmpty()) {
            return MusicArtworkCache.get(((MusicHistory.Entry)obj).artworkUrl);
        }

        if (!((MusicHistory.Entry)obj).artworkRequested && SoundCloudPlayer.hasClientIdImpl(SoundCloudPlayer.INSTANCE)) {
            ((MusicHistory.Entry)obj).artworkRequested = true;
            SoundCloudPlayer soundCloudPlayer = SoundCloudPlayer.INSTANCE;
            String str = ((MusicHistory.Entry)obj).artist;
            String str2 = ((MusicHistory.Entry)obj).title;
            String str3 = (str + " " + str2);
            Object obj2 = SoundCloudPlayer.artworkForImpl(soundCloudPlayer, str3);
            Consumer consumer = artworkResultConsumer((MusicHistory)instance, (MusicHistory.Entry)obj);
            ((CompletableFuture)obj2).thenAccept(consumer);
        }

        return null;
    }

    public static Object entryImpl(Object instance, Object track) {
        MusicHistory.Entry obj;
        if (track == null) {
            obj = null;
        } else {
            Map obj2 = ((MusicHistory)instance).entries;
            String str = ((MediaPlaybackService.Track)track).key();
            Object obj3 = obj2.get(str);
            obj = (MusicHistory.Entry)obj3;
        }

        return obj;
    }

    public static void loadImpl(Object instance) {
        Object obj = instance;
        Path path = ((MusicHistory)instance).historyFile;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (Files.isRegularFile(path, linkOptionArr)) {
            try {
                Path obj2 = ((MusicHistory)obj).historyFile;
                Charset charset = StandardCharsets.UTF_8;

                for (Object obj3 : JsonParser.parseString(Files.readString(obj2, charset)).getAsJsonArray()) {
                    JsonObject obj4 = ((JsonElement)obj3).getAsJsonObject();
                    String str = obj4.get("title").getAsString();
                    String str2 = obj4.get("artist").getAsString();
                    boolean flag = obj4.has("album");
                    String str3;
                    if (flag) {
                        str3 = obj4.get("album").getAsString();
                    } else {
                        str3 = "";
                    }

                    MusicHistory.Entry obj5 = new MusicHistory.Entry(str, str2, str3);
                    boolean flag2 = obj4.has("plays");
                    int i;
                    if (flag2) {
                        i = obj4.get("plays").getAsInt();
                    } else {
                        i = 0;
                    }

                    obj5.plays = i;
                    boolean flag3 = obj4.has("last");
                    long l;
                    if (flag3) {
                        l = obj4.get("last").getAsLong();
                    } else {
                        l = 0L;
                    }

                    obj5.lastPlayedMillis = l;
                    boolean flag4;
                    if (obj4.has("favorite") && obj4.get("favorite").getAsBoolean()) {
                        flag4 = true;
                    } else {
                        flag4 = false;
                    }

                    obj5.favorite = flag4;
                    boolean flag5 = obj4.has("duration");
                    long l2;
                    if (flag5) {
                        l2 = obj4.get("duration").getAsLong();
                    } else {
                        l2 = 0L;
                    }

                    obj5.durationMillis = l2;
                    boolean flag6 = obj4.has("art");
                    String str4;
                    if (flag6) {
                        str4 = obj4.get("art").getAsString();
                    } else {
                        str4 = "";
                    }

                    obj5.artworkUrl = str4;
                    Map map = ((MusicHistory)obj).entries;
                    Object obj6 = MusicHistory.Entry.keyImpl(obj5);
                    map.put(obj6, obj5);
                }
            } catch (Throwable $recoveredCaught14534) {
                if (!($recoveredCaught14534 instanceof Exception ex)) {
                    throw Exceptions.rethrow($recoveredCaught14534);
                }

                ((Logger)LOGGER).warn("Unable to read music history", ex);
            }
        }

    }

    public static void execStep34(Object obj, Object obj2) {
        boolean obj3 = ((MusicHistory.Entry)obj2).favorite;
        boolean flag = !obj3;
        ((MusicHistory.Entry)obj2).favorite = flag;
        saveHistoryImpl(obj);
    }

    public static Object topImpl(Object instance, int limit) {
        Stream obj = ((MusicHistory)instance).entries.values().stream();
        Comparator comparator = Comparator.comparingInt(playCountFunction());
        Comparator comparator2 = comparator.reversed();
        Stream stream2 = obj.sorted(comparator2);
        long l = limit;
        return stream2.limit(l).toList();
    }

    public static void observeImpl(Object instance) {
        if (!ModuleSuspension.isSuspended()) {
            MediaPlaybackService.Track obj = MediaPlaybackService.INSTANCE.peekTrack();
            if (obj != null && !obj.title().isBlank()) {
                String obj2 = obj.key();
                String str = ((MusicHistory)instance).currentTrackKey;
                if (!obj2.equals(str)) {
                    ((MusicHistory)instance).currentTrackKey = obj2;
                    Map map = ((MusicHistory)instance).entries;
                    Function func = observedEntryFactory(obj);
                    Object obj3 = map.computeIfAbsent(obj2, func);
                    MusicHistory.Entry entry = (MusicHistory.Entry)obj3;
                    int i = entry.plays + 1;
                    entry.plays = i;
                    if (Minecraft.getInstance().player != null) {
                        String obj4 = obj.title();
                        NotificationsHudWidget.icon("Сейчас играет", obj4, "", -9586689, "music");
                    }

                    long obj5 = System.currentTimeMillis();
                    entry.lastPlayedMillis = obj5;
                    ((MusicHistory)instance).dirty = true;
                }

                Object obj6 = ((MusicHistory)instance).entries.get(obj2);
                MusicHistory.Entry entry2 = (MusicHistory.Entry)obj6;
                if (entry2 != null && Long.compare(obj.duration(), 0L) > 0) {
                    long obj7 = entry2.durationMillis;
                    long l = obj.duration();
                    if (Long.compare(obj7, l) != 0) {
                        long obj8 = obj.duration();
                        entry2.durationMillis = obj8;
                        ((MusicHistory)instance).dirty = true;
                    }
                }

                Object obj9 = SoundCloudPlayer.currentImpl(SoundCloudPlayer.INSTANCE);
                if (entry2 != null && obj9 != null && !((String)SoundCloudPlayer.Result.artworkImpl(obj9)).isEmpty()) {
                    Object obj10 = SoundCloudPlayer.Result.artworkImpl(obj9);
                    String str2 = entry2.artworkUrl;
                    if (!((String)obj10).equals(str2)) {
                        Object obj11 = SoundCloudPlayer.Result.artworkImpl(obj9);
                        entry2.artworkUrl = (String)obj11;
                        ((MusicHistory)instance).dirty = true;
                    }
                }

                MediaPlaybackService obj12 = MediaPlaybackService.INSTANCE;
                byte[] bytes = obj12.coverBytes;
                if (bytes != null) {
                    String obj13 = obj12.coverKey;
                    if (obj2.equals(obj13)) {
                        Object obj14 = coverPathImpl(instance, obj2);
                        LinkOption[] linkOptionArr = new LinkOption[0];
                        if (!Files.exists((Path)obj14, linkOptionArr)) {
                            try {
                                Path obj15 = ((Path)obj14).getParent();
                                FileAttribute[] fileAttributeArr = new FileAttribute[0];
                                Files.createDirectories(obj15, fileAttributeArr);
                                OpenOption[] openOptionArr = new OpenOption[0];
                                Files.write((Path)obj14, bytes, openOptionArr);
                            } catch (Throwable $recoveredCaught24787) {
                                if (!($recoveredCaught24787 instanceof Exception ex)) {
                                    throw Exceptions.rethrow($recoveredCaught24787);
                                }

                                ((Logger)LOGGER).debug("Unable to keep a cover", ex);
                            }
                        }
                    }
                }

                if (((MusicHistory)instance).dirty) {
                    long obj16 = System.currentTimeMillis();
                    long l2 = ((MusicHistory)instance).lastSaveMillis;
                    if (Long.compare(obj16 - l2, 10000L) > 0) {
                        saveHistoryImpl(instance);
                    }
                }

                return;
            }
        }

    }

    public static void saveHistoryImpl(Object instance) {
        Object obj = instance;
        ((MusicHistory)instance).dirty = false;
        long l = System.currentTimeMillis();
        ((MusicHistory)instance).lastSaveMillis = l;
        JsonArray jsonArray = new JsonArray();
        Collection col = ((MusicHistory)instance).entries.values();
        ArrayList list = new ArrayList(col);
        Comparator comparator = Comparator.comparingLong(savedTimestamp());
        Comparator comparator2 = comparator.reversed();
        list.sort(comparator2);
        int i = 0;

        for (Object obj2 : list) {
            MusicHistory.Entry obj3 = (MusicHistory.Entry)obj2;
            if (i++ < 300 || obj3.favorite) {
                JsonObject obj4 = new JsonObject();
                String str = obj3.title;
                obj4.addProperty("title", str);
                String str2 = obj3.artist;
                obj4.addProperty("artist", str2);
                String str3 = obj3.album;
                obj4.addProperty("album", str3);
                Integer i2 = obj3.plays;
                obj4.addProperty("plays", i2);
                String str4 = obj3.artworkUrl;
                obj4.addProperty("art", str4);
                Long l2 = obj3.lastPlayedMillis;
                obj4.addProperty("last", l2);
                if (obj3.favorite) {
                    Boolean obj5 = true;
                    obj4.addProperty("favorite", obj5);
                }

                if (Long.compare(obj3.durationMillis, 0L) > 0) {
                    Long obj6 = obj3.durationMillis;
                    obj4.addProperty("duration", obj6);
                }

                jsonArray.add(obj4);
            }
        }

        try {
            Path obj7 = ((MusicHistory)obj).historyFile;
            String str5 = new GsonBuilder().setPrettyPrinting().create().toJson(jsonArray);
            Charset charset = StandardCharsets.UTF_8;
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString(obj7, str5, charset, openOptionArr);
        } catch (Throwable $recoveredCaught26946) {
            if (!($recoveredCaught26946 instanceof Exception ex)) {
                throw Exceptions.rethrow($recoveredCaught26946);
            }

            ((Logger)LOGGER).warn("Unable to save music history", ex);
        }

    }

    public static Object coverPathImpl(Object instance, Object trackKey) {
        Path obj = ((MusicHistory)instance).coverDirectory;
        String str = Integer.toHexString(((String)trackKey).hashCode());
        long l = ((String)trackKey).length() * 31L;
        long l2 = ((String)trackKey).chars().sum();
        long l3 = Math.abs(l + l2);
        String str2 = (str + "_" + l3 + ".img");
        return obj.resolve(str2);
    }

    public static Function<String, MusicHistory.Entry> makeReturn331(MediaPlaybackService.Track track) {
        return (_p0) -> MusicHistory.readValue644(track, (String)_p0);
    }

    public static Consumer<String> makeReturn332(MusicHistory musicHistory, MusicHistory.Entry entry) {
        return (_p0) -> { MusicHistory.writeValue454(musicHistory, entry, (String)_p0); };
    }

    public static Function<String, MusicHistory.Entry> makeReturn333(MediaPlaybackService.Track track) {
        return (_p0) -> MusicHistory.readValue653(track, (String)_p0);
    }

    public static Runnable makeReturn334(MusicHistory musicHistory, MusicHistory.Entry entry, String str) {
        return () -> { MusicHistory.writeValue455(musicHistory, entry, str); };
    }

    public static MusicHistory.Entry readValue644(MediaPlaybackService.Track track, String str) {
        return lmb_observe_0(track, str);
    }

    public static String readValue645() {
        return lmb_cover_0();
    }

    public static void writeValue454(MusicHistory musicHistory, MusicHistory.Entry entry, String str) {
        musicHistory.lmb_artwork_0(entry, str);
    }

    public static boolean readValue646(MusicHistory.Entry entry) {
        return lmb_unfamiliar_0(entry);
    }

    public static long readValue647(MusicHistory.Entry entry) {
        return lmb_unfamiliar_1(entry);
    }

    public static long readValue648(MusicHistory.Entry entry) {
        return lmb_recent_0(entry);
    }

    public static boolean readValue649(MusicHistory.Entry entry) {
        return lmb_favorites_0(entry);
    }

    public static long readValue650(MusicHistory.Entry entry) {
        return lmb_favorites_1(entry);
    }

    public static int readValue652(MusicHistory.Entry entry) {
        return lmb_top_0(entry);
    }

    public static MusicHistory.Entry readValue653(MediaPlaybackService.Track track, String str) {
        return lmb_toggleFavorite_0(track, str);
    }

    public static long readValue654(MusicHistory.Entry entry) {
        return lmb_save_0(entry);
    }

    public static void writeValue455(MusicHistory musicHistory, MusicHistory.Entry entry, String str) {
        musicHistory.lmb_artwork_1(entry, str);
    }

    static {
        Logger obj = LogUtils.getLogger();
        LOGGER = obj;
        MusicHistory musicHistory = new MusicHistory();
        INSTANCE = musicHistory;
    }

    public static final class Entry {
        public final String title;
        public final String artist;
        public final String album;
        public int plays;
        public long lastPlayedMillis;
        public long durationMillis;
        public boolean favorite;
        public String artworkUrl = "";
        public boolean artworkRequested;

        public Entry(String str, String str2, String str3) {
            this.title = str;
            this.artist = str2;
            this.album = str3;
        }

        public String key() {
            return (String)keyImpl(this);
        }

        public static Object keyImpl(Object instance) {
            String obj = ((MusicHistory.Entry)instance).title;
            String str = ((MusicHistory.Entry)instance).artist;
            return (obj + "\u0000" + str);
        }
    }

}
