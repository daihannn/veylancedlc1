package ru.veylance.client.api;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.util.HttpProxyDiscovery;
import ru.veylance.client.util.MediaPlaybackService;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.lang.reflect.Array;
import java.net.ProxySelector;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandler;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.sounds.SoundSource;
import org.slf4j.Logger;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class SoundCloudPlayer {
    private static final Object LOGGER;
    public static final SoundCloudPlayer INSTANCE;
    private static final Object HTTP_CLIENT;
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Safari/537.36";
    private static final Object state188;
    private static final Object state189;
    private volatile Object state190;
    private volatile String label309 = (String)resolveObject715();
    private volatile List searchResults;
    private volatile boolean searching;
    private volatile String label310;
    private volatile String error;
    private List queue;
    private int queueIndex;
    private volatile Object currentResult;
    private volatile boolean enabled146;
    private volatile boolean enabled147;
    private volatile boolean shuffle;
    private volatile boolean enabled148;
    private volatile boolean enabled149;
    private volatile int repeatMode;
    private volatile long positionMillis;
    private volatile long durationMillis;
    private volatile long stamp131;
    private volatile long stamp132;
    private Object state191;
    private Object state192;
    private boolean enabled150;
    private long stamp133;
    private float ratio1009;
    private volatile float volume;
    private Object favourites;
    private int favouriteIndex;
    private final Map table63;
    private final Map table64;
    private static final long stamp134 = 240000000000L;

    private SoundCloudPlayer() {
        List obj = List.of();
        this.searchResults = obj;
        this.label310 = "";
        this.error = "";
        List list = List.of();
        this.queue = list;
        this.queueIndex = -1;
        this.ratio1009 = -1.0F;
        this.volume = runStep95();
        this.table63 = new ConcurrentHashMap();
        this.table64 = new ConcurrentHashMap();
    }

    public List searchResults() {
        Object instance = this;
        return (List)(((SoundCloudPlayer)instance).searchResults);
        }

    public void process142() {
        Object obj = this;
        List list = List.of();
        ((SoundCloudPlayer)obj).searchResults = list;
        ((SoundCloudPlayer)obj).error = "";
        }

    public boolean searching() {
        Object instance = this;
        return ((SoundCloudPlayer)instance).searching;
        }

    public String error() {
        Object instance = this;
        return (String)(((SoundCloudPlayer)instance).error);
        }

    public String key() {
        return (String)keyImpl(this);
    }

    public float volume() {
        Object instance = this;
        return ((SoundCloudPlayer)instance).volume;
        }

    public void setVolume(float f) {
        Object instance = this;
        Object obj = instance;
        float f2 = Math.min(1.0F, f);
        float f3 = Math.max(0.0F, f2);
        ((SoundCloudPlayer)instance).volume = f3;
        ((SoundCloudPlayer)instance).stamp133 = 0L;
        execStep874(instance);

        try {
            Path obj2 = ((Path)resolveObject512()).getParent();
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(obj2, fileAttributeArr);
            Object obj3 = resolveObject512();
            Locale locale = Locale.ROOT;
            Object[] args = new Object[1];
            Float f4 = ((SoundCloudPlayer)obj).volume;
            args[0] = f4;
            String str = String.format(locale, "%.3f", args);
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString((Path)obj3, str, openOptionArr);
        } catch (Throwable $recoveredCaught49516) {
            if (!($recoveredCaught49516 instanceof IOException fileAttributeArr)) {
                throw Exceptions.rethrow($recoveredCaught49516);
            }
        }

        }

    private static float compute135() {
        return runStep95();
    }

    public boolean hasClientId() {
        return hasClientIdImpl(this);
    }

    public boolean check65(String var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        String obj3;
        if (obj2 == null) {
            obj3 = "";
        } else {
            obj3 = ((String)obj2).strip();
        }

        Matcher obj4 = Pattern.compile("client_id=([A-Za-z0-9]{32})").matcher(obj3);
        if (obj4.find()) {
            obj3 = obj4.group(1);
        }

        if (!obj3.isEmpty() && !obj3.matches("[A-Za-z0-9]{32}")) {
            return false;
        }

        ((SoundCloudPlayer)obj).label309 = obj3;
        ((SoundCloudPlayer)obj).state190 = null;
        ((SoundCloudPlayer)obj).error = "";

        try {
            Path obj5 = ((Path)resolveObject642()).getParent();
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(obj5, fileAttributeArr);
            Object obj6 = resolveObject642();
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString((Path)obj6, obj3, openOptionArr);
        } catch (Throwable $recoveredCaught48526) {
            if (!($recoveredCaught48526 instanceof IOException ioEx)) {
                throw Exceptions.rethrow($recoveredCaught48526);
            }

            ((Logger)LOGGER).warn("Could not save the SoundCloud key", ioEx);
        }

        return true;

        }

    private static String resolveLabel39() {
        return (String)resolveObject715();
    }

    public String resolveLabel38() {
        Object obj = this;
        return (String)(((SoundCloudPlayer)obj).label310);
        }

    public SoundCloudPlayer.Result current() {
        return (SoundCloudPlayer.Result)currentImpl(this);
    }

    public boolean active() {
        return activeImpl(this);
    }

    public boolean shuffle() {
        Object instance = this;
        return ((SoundCloudPlayer)instance).shuffle;
        }

    public int repeatMode() {
        Object instance = this;
        return ((SoundCloudPlayer)instance).repeatMode;
        }

    public MediaPlaybackService.Track track() {
        return (MediaPlaybackService.Track)trackImpl(this);
    }

    public void search(String query_arg) {
        Object instance = this;
        Object query = query_arg;
        String str = ((String)query).strip();
        if (!str.isEmpty()) {
            ((SoundCloudPlayer)instance).label310 = str;
            ((SoundCloudPlayer)instance).searching = true;
            ((SoundCloudPlayer)instance).error = "";
            SoundCloudWave.INSTANCE.onSearch(str);
            Object obj = resolveObject672(instance);
            Function func = resolveFunction83(str);
            CompletableFuture completableFuture = ((CompletableFuture)obj).thenCompose(func);
            BiConsumer biConsumer = resolveBiConsumer5((SoundCloudPlayer)instance, str);
            completableFuture.whenComplete(biConsumer);
        }
        }

    public void reset24(List var1_arg, int i) {
        Object obj = this;
        Object obj2 = var1_arg;
        SoundCloudWave.INSTANCE.stop();
        ((SoundCloudPlayer)obj).favourites = null;
        playImpl(obj, obj2, i);
        }

    public void playWave(List tracks_arg) {
        Object instance = this;
        Object tracks = tracks_arg;
        playImpl(instance, tracks, 0);
        }

    public void extendQueue(List tracks_arg) {
        Object instance = this;
        Object tracks = tracks_arg;
        List list = ((SoundCloudPlayer)instance).queue;
        ArrayList list2 = new ArrayList(list);
        list2.addAll((Collection)tracks);
        List list3 = List.copyOf(list2);
        ((SoundCloudPlayer)instance).queue = list3;
        }

    public List queue() {
        Object instance = this;
        return (List)(((SoundCloudPlayer)instance).queue);
        }

    public int queueIndex() {
        Object instance = this;
        return ((SoundCloudPlayer)instance).queueIndex;
        }

    public CompletableFuture related(long trackId) {
        Object instance = this;
        Object obj = resolveObject672(instance);
        Function func = resolveFunction24(trackId);
        CompletableFuture completableFuture = ((CompletableFuture)obj).thenCompose(func);
        Function func2 = resolveFunction15();
        CompletableFuture completableFuture2 = completableFuture.thenApply(func2);
        Function func3 = resolveFunction45();
        return (CompletableFuture)(completableFuture2.exceptionally(func3));
        }

    public CompletableFuture artworkFor(String query) {
        return (CompletableFuture)artworkForImpl(this, query);
    }

    public CompletableFuture find(String query) {
        return (CompletableFuture)findImpl(this, query);
    }

    public void leaveFavourites() {
        Object instance = this;
        ((SoundCloudPlayer)instance).favourites = null;
        }

    public void playFavourite(List tracks, int index) {
        playFavouriteImpl(this, tracks, index);
    }

    public void searchAndPlay(String query_arg) {
        Object instance = this;
        Object query = query_arg;
        String str = ((String)query).strip();
        if (!str.isEmpty()) {
            ((SoundCloudPlayer)instance).label310 = str;
            ((SoundCloudPlayer)instance).searching = true;
            Object obj = resolveObject672(instance);
            Function func = resolveFunction66(str);
            CompletableFuture completableFuture = ((CompletableFuture)obj).thenCompose(func);
            BiConsumer biConsumer = resolveBiConsumer7((SoundCloudPlayer)instance);
            completableFuture.whenComplete(biConsumer);
        }
        }

    public void play(List tracks, int index) {
        playImpl(this, tracks, index);
    }

    public void toggle() {
        toggleImpl(this);
    }

    public void process143(long l) {
        execStep731(this, l);
    }

    public void next() {
        nextImpl(this);
    }

    public void previous() {
        previousImpl(this);
    }

    public void toggleShuffle() {
        Object instance = this;
        boolean flag = ((SoundCloudPlayer)instance).shuffle;
        boolean flag2 = !flag;
        ((SoundCloudPlayer)instance).shuffle = flag2;
        }

    public void cycleRepeatMode() {
        Object instance = this;
        int i = (((SoundCloudPlayer)instance).repeatMode + 1) % 3;
        ((SoundCloudPlayer)instance).repeatMode = i;
        }

    public void stop() {
        stopImpl(this);
    }

    private static String lmb_request_1(Throwable var0_arg) {
        Object obj = var0_arg;
        return null;
        }

    private static String lmb_request_0(HttpResponse var0_arg) {
        Object obj = var0_arg;
        int i = ((HttpResponse)obj).statusCode();
        String str;
        if (i == 200) {
            Object obj2 = ((HttpResponse)obj).body();
            str = (String)obj2;
        } else {
            str = null;
        }

        return (String)(str);
        }

    private void lmb_read_0() {
        Object obj = this;
        if (((SoundCloudPlayer)obj).repeatMode == 1) {
            execStep731(obj, 0L);
            execStep815(obj, "resume");
        } else {
            nextImpl(obj);
        }
        }

    private void lmb_ensureRunning_1() {
        Object obj = this;
        Object obj2 = ((SoundCloudPlayer)obj).state191;
        if (obj2 != null) {
            ((Process)obj2).destroy();
        }
        }

    private void lmb_ensureRunning_0(Process var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        execStep81(obj, obj2);
        }

    private void lmb_loadCover_0(SoundCloudPlayer.Result var1_arg, HttpResponse var2_arg, Throwable var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        if (((SoundCloudPlayer)obj).currentResult == obj2 && obj3 != null && ((HttpResponse)obj3).statusCode() == 200) {
            MediaPlaybackService obj5 = MediaPlaybackService.INSTANCE;
            Object obj6 = ((HttpResponse)obj3).body();
            byte[] bytes = (byte[])obj6;
            Object obj7 = SoundCloudPlayer.Result.titleImpl(obj2);
            Object obj8 = SoundCloudPlayer.Result.artistImpl(obj2);
            String str = (obj7 + "\u0000" + obj8);
            obj5.acceptSoundCloudCover(bytes, str);
        }
        }

    private CompletionStage lmb_tryStreams_0(SoundCloudPlayer.Result var1_arg, List var2_arg, int i, String var4_arg, String var5_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var4_arg;
        Object obj5 = var5_arg;
        Object obj6 = obj5;

        try {
            if (obj6 != null) {
                JsonObject obj7 = JsonParser.parseString((String)obj6).getAsJsonObject();
                if (obj7.has("url")) {
                    return (CompletionStage)(CompletableFuture.completedFuture(obj7.get("url").getAsString()));
                }
            }
        } catch (RuntimeException runtimeException) {
            ((Logger)LOGGER).debug("Bad stream answer", runtimeException);
        }

        int obj8 = i + 1;
        return (CompletionStage)(resolveObject114(obj, obj2, obj3, obj8, obj4));

        }

    private CompletionStage lmb_streamUrl_1(SoundCloudPlayer.Result var1_arg, List var2_arg, String var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        return (CompletionStage)(resolveObject114(obj, obj2, obj3, 0, obj4));
        }

    private static int lmb_streamUrl_0(JsonObject var0_arg, JsonObject var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        int i = calcNum17(obj2);
        int i2 = calcNum17(obj);
        return Integer.compare(i, i2);
        }

    private static String lmb_prefetchAround_2(Throwable var0_arg) {
        Object obj = var0_arg;
        return null;
        }

    private static boolean lmb_prefetchAround_0(List var0_arg, Long var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Stream stream2 = ((List)obj).stream();
        Predicate pred = resolvePredicate206((Long)obj2);
        return stream2.noneMatch(pred);
        }

    private static boolean lmb_prefetchAround_1(Long var0_arg, SoundCloudPlayer.Result var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        long l = SoundCloudPlayer.Result.runStep67(obj2);
        long l2 = (Long)obj;
        int i = Long.compare(l, l2);
        return i == 0;
        }

    private CompletionStage lmb_cachedStream_0(SoundCloudPlayer.Result var1_arg, String var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4;
        if (obj3 != null) {
            obj4 = CompletableFuture.completedFuture(obj3);
        } else {
            obj4 = runStep367(obj, obj2);
        }

        return (CompletionStage)(obj4);
        }

    private void lmb_play_0(SoundCloudPlayer.Result var1_arg, String var2_arg, Throwable var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        if (((SoundCloudPlayer)obj).currentResult == obj2) {
            if (obj3 == null) {
                ((SoundCloudPlayer)obj).error = "Трек не играет";
                Object obj5 = LOGGER;
                Object obj6 = SoundCloudPlayer.Result.titleImpl(obj2);
                ((Logger)obj5).debug("No SoundCloud stream for {}", obj6, obj4);
                Minecraft mc = Minecraft.getInstance();
                Runnable task = resolveRunnable108((SoundCloudPlayer)obj);
                mc.execute(task);
            } else {
                long obj7 = System.nanoTime();
                ((SoundCloudPlayer)obj).stamp132 = obj7;
                ((SoundCloudPlayer)obj).enabled149 = false;
                String str = ("play " + obj3);
                execStep815(obj, str);
                float f = -1.0F;
                ((SoundCloudPlayer)obj).ratio1009 = f;
                execStep779(obj);
            }
        }
        }

    private CompletionStage lmb_findId_0(List var1_arg, int i, String var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var3_arg;
        if (obj3 != null) {
            Matcher obj4 = ((Pattern)state189).matcher((CharSequence)obj3);
            if (obj4.find()) {
                return (CompletionStage)(CompletableFuture.completedFuture(obj4.group(1)));
            }
        }

        int obj5 = i + 1;
        return (CompletionStage)(resolveObject609(obj, obj2, obj5));
        }

    private String lmb_clientId_1(String var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ((SoundCloudPlayer)obj).state190 = obj2;
        return (String)(obj2);
        }

    private CompletionStage lmb_clientId_0(String var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (obj2 == null) {
            return (CompletionStage)(CompletableFuture.failedFuture(new IllegalStateException("no page")));
        }

        ArrayList obj3 = new ArrayList();
        Matcher matcher2 = ((Pattern)state188).matcher((CharSequence)obj2);

        while (matcher2.find()) {
            String obj4 = matcher2.group(1);
            obj3.add(obj4);
        }

        Collections.reverse(obj3);
        return (CompletionStage)(resolveObject609(obj, obj3, 0));
        }

    private void lmb_searchAndPlay_1(String var1_arg, Throwable var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        ((SoundCloudPlayer)obj).searching = false;
        Object obj4;
        if (obj2 == null) {
            obj4 = List.of();
        } else {
            obj4 = resolveObject438(obj2);
        }

        if (((List)obj4).isEmpty()) {
            ((SoundCloudPlayer)obj).error = "Не нашлось на SoundCloud";
        } else {
            ((SoundCloudPlayer)obj).searchResults = (List)obj4;
            Minecraft mc = Minecraft.getInstance();
            Runnable task = resolveRunnable153((SoundCloudPlayer)obj, (List)obj4);
            mc.execute(task);
        }
        }

    private void lmb_searchAndPlay_2(List var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        playImpl(obj, obj2, 0);
        }

    private static CompletionStage lmb_searchAndPlay_0(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = resolveObject327(obj);
        return (CompletionStage)(resolveObject713(("https://api-v2.soundcloud.com/search/tracks?q=" + obj3 + "&client_id=" + obj2 + "&limit=10")));
        }

    private void lmb_playFavourite_0(int i, List var2_arg) {
        Object obj = this;
        Object obj2 = var2_arg;
        Minecraft mc = Minecraft.getInstance();
        Runnable task = resolveRunnable245((SoundCloudPlayer)obj, i, (List)obj2);
        mc.execute(task);
        }

    private void lmb_playFavourite_1(int i, List var2_arg) {
        Object obj = this;
        Object obj2 = var2_arg;
        if (((SoundCloudPlayer)obj).favourites != null && ((SoundCloudPlayer)obj).favouriteIndex == i) {
            if (((List)obj2).isEmpty()) {
                ((SoundCloudPlayer)obj).error = "Не нашлось на SoundCloud";
            } else {
                Object obj3 = ((List)obj2).getFirst();
                List list = List.of((SoundCloudPlayer.Result)obj3);
                playImpl(obj, list, 0);
            }
        }
        }

    private static List lmb_find_2(Throwable var0_arg) {
        Object obj = var0_arg;
        return (List)(List.of());
        }

    private static List lmb_find_1(String var0_arg) {
        Object obj = var0_arg;
        Object obj2;
        if (obj == null) {
            obj2 = List.of();
        } else {
            obj2 = resolveObject438(obj);
        }

        return (List)(obj2);
        }

    private static CompletionStage lmb_find_0(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = resolveObject327(obj);
        return (CompletionStage)(resolveObject713(("https://api-v2.soundcloud.com/search/tracks?q=" + obj3 + "&client_id=" + obj2 + "&limit=20")));
        }

    private static String lmb_artworkFor_0(List var0_arg) {
        Object obj = var0_arg;
        boolean flag = ((List)obj).isEmpty();
        Object obj2;
        if (flag) {
            obj2 = null;
        } else {
            Object obj3 = ((List)obj).getFirst();
            obj2 = SoundCloudPlayer.Result.artworkImpl((SoundCloudPlayer.Result)obj3);
        }

        return (String)(obj2);
        }

    private static List lmb_related_2(Throwable var0_arg) {
        Object obj = var0_arg;
        return (List)(List.of());
        }

    private static List lmb_related_1(String var0_arg) {
        Object obj = var0_arg;
        Object obj2;
        if (obj == null) {
            obj2 = List.of();
        } else {
            obj2 = resolveObject438(obj);
        }

        return (List)(obj2);
        }

    private static CompletionStage lmb_related_0(long l, String var2_arg) {
        Object obj = var2_arg;
        return (CompletionStage)(resolveObject713(("https://api-v2.soundcloud.com/tracks/" + l + "/related?client_id=" + obj + "&limit=20")));
        }

    private void lmb_search_1(String var1_arg, String var2_arg, Throwable var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        ((SoundCloudPlayer)obj).searching = false;
        String str = ((SoundCloudPlayer)obj).label310;
        if (((String)obj2).equals(str)) {
            if (obj4 == null && obj3 != null) {
                Object obj5 = resolveObject438(obj3);
                ((SoundCloudPlayer)obj).searchResults = (List)obj5;
                if (((List)obj5).isEmpty()) {
                    ((SoundCloudPlayer)obj).error = "Ничего не найдено";
                }
            } else {
                ((SoundCloudPlayer)obj).state190 = null;
                boolean flag = hasClientIdImpl(obj);
                String str2;
                if (flag) {
                    str2 = "Ключ не подошёл или SoundCloud не ответил";
                } else {
                    str2 = "Нужен ключ SoundCloud";
                }

                ((SoundCloudPlayer)obj).error = str2;
            }
        }
        }

    private static CompletionStage lmb_search_0(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = resolveObject327(obj);
        return (CompletionStage)(resolveObject713(("https://api-v2.soundcloud.com/search/tracks?q=" + obj3 + "&client_id=" + obj2 + "&limit=30")));
        }

    private static Runnable resolveRunnable212(SoundCloudPlayer soundCloudPlayer) {
        return makeReturn639(soundCloudPlayer);
    }

    private static Function<String, CompletionStage> resolveFunction83(String str) {
        return makeReturn640(str);
    }

    private static BiConsumer<String, Throwable> resolveBiConsumer5(SoundCloudPlayer soundCloudPlayer, String str) {
        return makeReturn641(soundCloudPlayer, str);
    }

    private static Function<String, CompletionStage> resolveFunction24(long l) {
        return makeReturn642(l);
    }

    private static Function<String, List> resolveFunction15() {
        return ((Function)((_p0) -> SoundCloudPlayer.readValue134((String)_p0)));
    }

    private static Function<Throwable, List> resolveFunction45() {
        return ((Function)((_p0) -> SoundCloudPlayer.readValue135((Throwable)_p0)));
    }

    private static Function<List, String> resolveFunction12() {
        return ((Function)((_p0) -> SoundCloudPlayer.readValue136((List)_p0)));
    }

    private static Function<String, CompletionStage> resolveFunction14(String str) {
        return makeReturn643(str);
    }

    private static Function<String, List> resolveFunction52() {
        return ((Function)((_p0) -> SoundCloudPlayer.readValue138((String)_p0)));
    }

    private static Function<Throwable, List> resolveFunction9() {
        return ((Function)((_p0) -> SoundCloudPlayer.readValue139((Throwable)_p0)));
    }

    private static Consumer<List> resolveConsumer10(SoundCloudPlayer soundCloudPlayer, int i) {
        return makeReturn644(soundCloudPlayer, i);
    }

    private static Function<String, CompletionStage> resolveFunction66(String str) {
        return makeReturn645(str);
    }

    private static BiConsumer<String, Throwable> resolveBiConsumer7(SoundCloudPlayer soundCloudPlayer) {
        return makeReturn646(soundCloudPlayer);
    }

    private static Function<String, CompletionStage> resolveFunction65(SoundCloudPlayer soundCloudPlayer) {
        return makeReturn647(soundCloudPlayer);
    }

    private static Function<String, String> resolveFunction10(SoundCloudPlayer soundCloudPlayer) {
        return makeReturn648(soundCloudPlayer);
    }

    private static Function<String, CompletionStage> resolveFunction79(SoundCloudPlayer soundCloudPlayer, List list, int i) {
        return makeReturn649(soundCloudPlayer, list, i);
    }

    private static BiConsumer<String, Throwable> resolveBiConsumer6(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result) {
        return makeReturn650(soundCloudPlayer, result);
    }

    private static Function<String, CompletionStage> resolveFunction53(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result) {
        return makeReturn651(soundCloudPlayer, result);
    }

    private static Predicate<Long> resolvePredicate170(List list) {
        return makeReturn652(list);
    }

    private static Function<Throwable, String> resolveFunction67() {
        return ((Function)((_p0) -> SoundCloudPlayer.readValue147((Throwable)_p0)));
    }

    private static Comparator<JsonObject> resolveComparator5() {
        return ((Comparator)((_p0, _p1) -> SoundCloudPlayer.readValue148((JsonObject)_p0, (JsonObject)_p1)));
    }

    private static Function<String, CompletionStage> resolveFunction91(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result, List list) {
        return makeReturn654(soundCloudPlayer, result, list);
    }

    private static Function<String, CompletionStage> resolveFunction30(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result, List list, int i, String str) {
        return makeReturn655(soundCloudPlayer, result, list, i, str);
    }

    private static BiConsumer<HttpResponse, Throwable> resolveBiConsumer8(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result) {
        return makeReturn656(soundCloudPlayer, result);
    }

    private static Runnable resolveRunnable80(SoundCloudPlayer soundCloudPlayer, Process process) {
        return makeReturn657(soundCloudPlayer, process);
    }

    private static Runnable resolveRunnable9(SoundCloudPlayer soundCloudPlayer) {
        return makeReturn658(soundCloudPlayer);
    }

    private static Runnable resolveRunnable205(SoundCloudPlayer soundCloudPlayer) {
        return makeReturn659(soundCloudPlayer);
    }

    private static Function<HttpResponse, String> resolveFunction88() {
        return ((Function)((_p0) -> SoundCloudPlayer.readValue151((HttpResponse)_p0)));
    }

    private static Function<Throwable, String> resolveFunction93() {
        return ((Function)((_p0) -> SoundCloudPlayer.readValue152((Throwable)_p0)));
    }

    private static Predicate<SoundCloudPlayer.Result> resolvePredicate206(Long l) {
        return makeReturn661(l);
    }

    private static Runnable resolveRunnable108(SoundCloudPlayer soundCloudPlayer) {
        return makeReturn662(soundCloudPlayer);
    }

    private static Runnable resolveRunnable153(SoundCloudPlayer soundCloudPlayer, List list) {
        return makeReturn663(soundCloudPlayer, list);
    }

    private static Runnable resolveRunnable245(SoundCloudPlayer soundCloudPlayer, int i, List list) {
        return makeReturn664(soundCloudPlayer, i, list);
    }

    public static boolean activeImpl(Object instance) {
        Object obj = ((SoundCloudPlayer)instance).currentResult;
        return obj != null;
    }

    public static Object currentImpl(Object instance) {
        return ((SoundCloudPlayer)instance).currentResult;
    }

    public static Object findImpl(Object instance, Object query) {
        String obj = ((String)query).strip();
        if (obj.isEmpty()) {
            List obj2 = List.of();
            return CompletableFuture.completedFuture(obj2);
        } else {
            Object obj3 = resolveObject672(instance);
            Function func = resolveFunction14(obj);
            CompletableFuture completableFuture = ((CompletableFuture)obj3).thenCompose(func);
            Function func2 = resolveFunction52();
            CompletableFuture completableFuture2 = completableFuture.thenApply(func2);
            Function func3 = resolveFunction9();
            return completableFuture2.exceptionally(func3);
        }
    }

    public static Object keyImpl(Object instance) {
        return ((SoundCloudPlayer)instance).label309;
    }

    public static void nextImpl(Object instance) {
        if (((SoundCloudPlayer)instance).favourites != null) {
            int obj2;
            if (((SoundCloudPlayer)instance).shuffle && ((List)((SoundCloudPlayer)instance).favourites).size() > 1) {
                double obj = Math.random();
                double d = ((List)((SoundCloudPlayer)instance).favourites).size();
                obj2 = (int)(obj * d);
            } else {
                obj2 = ((SoundCloudPlayer)instance).favouriteIndex + 1;
            }

            int obj3 = ((List)((SoundCloudPlayer)instance).favourites).size();
            if (obj2 >= obj3) {
                if (((SoundCloudPlayer)instance).repeatMode != 2) {
                    stopImpl(instance);
                    return;
                }

                obj2 = 0;
            }

            Object obj4 = ((SoundCloudPlayer)instance).favourites;
            playFavouriteImpl(instance, obj4, obj2);
        } else if (!((SoundCloudPlayer)instance).queue.isEmpty()) {
            int obj6;
            if (((SoundCloudPlayer)instance).shuffle && ((SoundCloudPlayer)instance).queue.size() > 1) {
                int obj5 = ((SoundCloudPlayer)instance).queueIndex + 1;
                double d2 = Math.random();
                double d3 = ((SoundCloudPlayer)instance).queue.size() - 1;
                int i = (int)(d2 * d3);
                int i2 = obj5 + i;
                int i3 = ((SoundCloudPlayer)instance).queue.size();
                obj6 = i2 % i3;
            } else {
                obj6 = ((SoundCloudPlayer)instance).queueIndex + 1;
            }

            int obj7 = ((SoundCloudPlayer)instance).queue.size();
            if (obj6 >= obj7) {
                if (((SoundCloudPlayer)instance).repeatMode != 2) {
                    stopImpl(instance);
                    return;
                }

                obj6 = 0;
            }

            List obj8 = ((SoundCloudPlayer)instance).queue;
            playImpl(instance, obj8, obj6);
        }
    }

    public static void playImpl(Object instance, Object tracks, int index) {
        if (!((List)tracks).isEmpty() && index >= 0) {
            int obj = ((List)tracks).size();
            if (index < obj) {
                List obj2 = List.copyOf((Collection)tracks);
                ((SoundCloudPlayer)instance).queue = obj2;
                ((SoundCloudPlayer)instance).queueIndex = index;
                Object obj3 = ((SoundCloudPlayer)instance).queue.get(index);
                SoundCloudPlayer.Result result = (SoundCloudPlayer.Result)obj3;
                ((SoundCloudPlayer)instance).currentResult = result;
                SoundCloudWave.INSTANCE.onPlayed(result);
                SoundCloudWave soundCloudWave = SoundCloudWave.INSTANCE;
                List list = ((SoundCloudPlayer)instance).queue;
                soundCloudWave.refill(list, index);
                ((SoundCloudPlayer)instance).positionMillis = 0L;
                long l = SoundCloudPlayer.Result.durationImpl(result);
                ((SoundCloudPlayer)instance).durationMillis = l;
                long l2 = System.nanoTime();
                ((SoundCloudPlayer)instance).stamp131 = l2;
                long l3 = System.nanoTime();
                ((SoundCloudPlayer)instance).stamp132 = l3;
                ((SoundCloudPlayer)instance).enabled146 = false;
                ((SoundCloudPlayer)instance).enabled147 = true;
                ((SoundCloudPlayer)instance).enabled148 = false;
                ((SoundCloudPlayer)instance).enabled149 = true;
                execStep436(instance, result);
                Object obj4 = resolveObject228(instance, result);
                BiConsumer biConsumer = resolveBiConsumer6((SoundCloudPlayer)instance, result);
                ((CompletableFuture)obj4).whenComplete(biConsumer);
                return;
            }
        }
    }

    public static void previousImpl(Object instance) {
        if (!((SoundCloudPlayer)instance).queue.isEmpty()) {
            if (((SoundCloudPlayer)instance).favourites != null) {
                if (Long.compare(((SoundCloudPlayer)instance).positionMillis, 3000L) <= 0 && ((SoundCloudPlayer)instance).favouriteIndex != 0) {
                    Object obj = ((SoundCloudPlayer)instance).favourites;
                    int i = ((SoundCloudPlayer)instance).favouriteIndex - 1;
                    playFavouriteImpl(instance, obj, i);
                    return;
                }

                execStep731(instance, 0L);
            } else {
                if (Long.compare(((SoundCloudPlayer)instance).positionMillis, 3000L) <= 0 && ((SoundCloudPlayer)instance).queueIndex != 0) {
                    List obj2 = ((SoundCloudPlayer)instance).queue;
                    int i2 = ((SoundCloudPlayer)instance).queueIndex - 1;
                    playImpl(instance, obj2, i2);
                    return;
                }

                execStep731(instance, 0L);
            }
        }
    }

    public static void stopImpl(Object instance) {
        SoundCloudWave.INSTANCE.stop();
        ((SoundCloudPlayer)instance).favourites = null;
        execStep815(instance, "stop");
        ((SoundCloudPlayer)instance).currentResult = null;
        ((SoundCloudPlayer)instance).enabled147 = false;
        ((SoundCloudPlayer)instance).enabled146 = false;
    }

    public static void toggleImpl(Object instance) {
        if (((SoundCloudPlayer)instance).currentResult != null) {
            boolean obj = ((SoundCloudPlayer)instance).enabled146;
            boolean flag = !obj;
            ((SoundCloudPlayer)instance).enabled146 = flag;
            long l = System.nanoTime();
            ((SoundCloudPlayer)instance).stamp131 = l;
            execStep815(instance, "toggle");
        }
    }

    public static Object trackImpl(Object instance) {
        Object obj = ((SoundCloudPlayer)instance).currentResult;
        if (obj == null) {
            return null;
        }

        execStep874(instance);
        if (((SoundCloudPlayer)instance).currentResult == obj && !((SoundCloudPlayer)instance).enabled148) {
            long obj2 = System.nanoTime();
            long l = ((SoundCloudPlayer)instance).stamp132;
            if (Long.compare(obj2 - l, 15000000000L) > 0) {
                long obj3 = System.nanoTime();
                ((SoundCloudPlayer)instance).stamp132 = obj3;
                Minecraft mc = Minecraft.getInstance();
                Runnable task = resolveRunnable212((SoundCloudPlayer)instance);
                mc.execute(task);
            }
        }

        int obj4 = Long.compare(((SoundCloudPlayer)instance).durationMillis, 0L);
        long l2;
        if (obj4 > 0) {
            l2 = ((SoundCloudPlayer)instance).durationMillis;
        } else {
            l2 = SoundCloudPlayer.Result.durationImpl(obj);
        }

        Object obj5 = SoundCloudPlayer.Result.titleImpl(obj);
        Object obj6 = SoundCloudPlayer.Result.artistImpl(obj);
        String str = "SoundCloud";
        boolean flag;
        if (!((SoundCloudPlayer)instance).enabled146 && !((SoundCloudPlayer)instance).enabled147) {
            flag = false;
        } else {
            flag = true;
        }

        long obj7 = ((SoundCloudPlayer)instance).positionMillis;
        boolean flag2 = ((SoundCloudPlayer)instance).enabled147;
        long l3;
        if (flag2) {
            l3 = System.nanoTime();
        } else {
            l3 = ((SoundCloudPlayer)instance).stamp131;
        }

        return new MediaPlaybackService.Track((String)obj5, (String)obj6, str, flag, obj7, l2, l3);
    }

    public static Object artworkForImpl(Object instance, Object query) {
        Object obj = findImpl(instance, query);
        Function func = resolveFunction12();
        return ((CompletableFuture)obj).thenApply(func);
    }

    public static boolean hasClientIdImpl(Object instance) {
        boolean obj = ((SoundCloudPlayer)instance).label309.isEmpty();
        return !obj;
    }

    public static Object resolveObject715() {
        try {
            Object obj = resolveObject642();
            LinkOption[] linkOptionArr = new LinkOption[0];
            boolean flag = Files.isRegularFile((Path)obj, linkOptionArr);
            String str;
            if (flag) {
                str = Files.readString((Path)resolveObject642()).strip();
            } else {
                str = "";
            }

            if (!str.matches("[A-Za-z0-9]{32}")) {
                str = "";
            }

            return str;
        } catch (Throwable $recoveredCaught43695) {
            if ($recoveredCaught43695 instanceof IOException ioEx) {
                return "";
            } else {
                throw Exceptions.rethrow($recoveredCaught43695);
            }
        }

    }

    public static float runStep95() {
        try {
            Object obj = resolveObject512();
            LinkOption[] linkOptionArr = new LinkOption[0];
            boolean flag = Files.isRegularFile((Path)obj, linkOptionArr);
            float f2;
            if (flag) {
                float obj2 = Float.parseFloat(Files.readString((Path)resolveObject512()).strip());
                float f = Math.min(1.0F, obj2);
                f2 = Math.max(0.0F, f);
            } else {
                f2 = 0.7F;
            }

            return f2;
        } catch (Throwable $recoveredCaught44479) {
            if ($recoveredCaught44479 instanceof Exception ex) {
                return 0.7F;
            } else {
                throw Exceptions.rethrow($recoveredCaught44479);
            }
        }

    }

    public static void playFavouriteImpl(Object instance, Object tracks, int index) {
        if (index >= 0) {
            int obj = ((List)tracks).size();
            if (index < obj) {
                SoundCloudWave.INSTANCE.stop();
                List list = List.copyOf((Collection)tracks);
                ((SoundCloudPlayer)instance).favourites = list;
                ((SoundCloudPlayer)instance).favouriteIndex = index;
                Object obj2 = ((List)tracks).get(index);
                String str = (String)obj2;
                Object obj3 = findImpl(instance, str);
                Consumer consumer = resolveConsumer10((SoundCloudPlayer)instance, index);
                ((CompletableFuture)obj3).thenAccept(consumer);
                return;
            }
        }
    }

    public static void execStep731(Object obj, long l) {
        if (((SoundCloudPlayer)obj).currentResult != null) {
            long obj2 = Math.max(0L, l);
            ((SoundCloudPlayer)obj).positionMillis = obj2;
            long l2 = System.nanoTime();
            ((SoundCloudPlayer)obj).stamp131 = l2;
            long l3 = ((SoundCloudPlayer)obj).positionMillis;
            String str = ("seek " + l3);
            execStep815(obj, str);
        }
    }

    public static void execStep81(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        try {
            InputStream obj5 = ((Process)obj4).getInputStream();
            Charset charset = StandardCharsets.UTF_8;
            InputStreamReader inputStreamReader = new InputStreamReader(obj5, charset);

            try (BufferedReader bufferedReader = new BufferedReader(inputStreamReader)) {
                while (true) {
                    String obj6 = bufferedReader.readLine();
                    if (obj6 == null) {
                        break;
                    }

                    String obj7 = obj6.strip();
                    if (obj7.startsWith("{")) {
                        try {
                            JsonObject obj8 = JsonParser.parseString(obj7).getAsJsonObject();
                            if (((SoundCloudPlayer)obj3).currentResult != null && !((SoundCloudPlayer)obj3).enabled149) {
                                boolean obj9 = obj8.get("playing").getAsBoolean();
                                ((SoundCloudPlayer)obj3).enabled146 = obj9;
                                boolean flag;
                                if (obj8.has("buffering") && obj8.get("buffering").getAsBoolean()) {
                                    flag = true;
                                } else {
                                    flag = false;
                                }

                                ((SoundCloudPlayer)obj3).enabled147 = flag;
                                long l = obj8.get("duration").getAsLong();
                                long l2 = obj8.get("position").getAsLong();
                                long l3 = System.nanoTime();
                                long l4 = ((SoundCloudPlayer)obj3).stamp132;
                                int i = Long.compare(l3 - l4, 3000000000L);
                                boolean flag2 = i < 0;
                                if (Long.compare(l, 0L) > 0) {
                                    ((SoundCloudPlayer)obj3).durationMillis = l;
                                }

                                if (!flag2 && (((SoundCloudPlayer)obj3).enabled146 || Long.compare(l2, 0L) > 0)) {
                                    ((SoundCloudPlayer)obj3).enabled148 = true;
                                }

                                ((SoundCloudPlayer)obj3).positionMillis = l2;
                                long l5 = System.nanoTime();
                                ((SoundCloudPlayer)obj3).stamp131 = l5;
                                if (!flag2 && obj8.has("ended") && obj8.get("ended").getAsBoolean()) {
                                    Minecraft obj10 = Minecraft.getInstance();
                                    Runnable task = resolveRunnable205((SoundCloudPlayer)obj3);
                                    obj10.execute(task);
                                }
                            }
                        } catch (RuntimeException runtimeException) {
                            ((Logger)LOGGER).debug("Bad player line {}", obj7, runtimeException);
                        }
                    }
                }
            }
        } catch (Throwable $recoveredCaught50904) {
            if (!($recoveredCaught50904 instanceof Exception ex)) {
                throw Exceptions.rethrow($recoveredCaught50904);
            }

            ((Logger)LOGGER).debug("SoundCloud player closed", ex);
        }


    }

    public static int calcNum17(Object obj) {
        boolean obj2 = ((JsonObject)obj).has("format");
        JsonObject jsonObject;
        if (obj2) {
            jsonObject = ((JsonObject)obj).getAsJsonObject("format");
        } else {
            jsonObject = new JsonObject();
        }

        Object obj3 = resolveObject685(jsonObject, "protocol");
        Object obj4 = resolveObject685(jsonObject, "mime_type");
        if (((String)obj3).contains("encrypted")) {
            return 0;
        }

        if ("progressive".equals(obj3)) {
            return 4;
        }

        if ("hls".equals(obj3)) {
            boolean obj5 = ((String)obj4).contains("mp4");
            byte b;
            if (obj5) {
                b = 3;
            } else {
                b = 1;
            }

            return b;
        } else {
            return 0;
        }
    }

    public static Object resolveObject114(Object obj, Object obj2, Object obj3, int i, Object obj4) {
        int obj5 = ((List)obj3).size();
        if (i >= obj5) {
            return CompletableFuture.completedFuture(null);
        }

        Object obj6 = ((List)obj3).get(i);
        Object obj7 = resolveObject685((JsonObject)obj6, "url");
        boolean flag = ((String)obj7).contains("?");
        String str;
        if (flag) {
            str = "&";
        } else {
            str = "?";
        }

        boolean obj8 = ((String)SoundCloudPlayer.Result.authorizationImpl(obj2)).isEmpty();
        String str2;
        if (obj8) {
            str2 = "";
        } else {
            Object obj9 = SoundCloudPlayer.Result.authorizationImpl(obj2);
            str2 = ("&track_authorization=" + obj9);
        }

        Object obj10 = resolveObject713(("" + obj7 + str + "client_id=" + obj4 + str2));
        Function func = resolveFunction30((SoundCloudPlayer)obj, (SoundCloudPlayer.Result)obj2, (List)obj3, i, (String)obj4);
        return ((CompletableFuture)obj10).thenCompose(func);
    }

    public static Object resolveObject228(Object obj, Object obj2) {
        Map obj3 = ((SoundCloudPlayer)obj).table63;
        Long l = SoundCloudPlayer.Result.runStep67(obj2);
        Object obj4 = obj3.remove(l);
        CompletableFuture completableFuture = (CompletableFuture)obj4;
        Map map = ((SoundCloudPlayer)obj).table64;
        Long l2 = SoundCloudPlayer.Result.runStep67(obj2);
        Object obj5 = map.remove(l2);
        Long l3 = (Long)obj5;
        if (completableFuture != null && l3 != null) {
            long obj6 = System.nanoTime();
            long l4 = l3;
            if (Long.compare(obj6 - l4, 240000000000L) < 0 && !completableFuture.isCompletedExceptionally()) {
                Function obj7 = resolveFunction53((SoundCloudPlayer)obj, (SoundCloudPlayer.Result)obj2);
                return completableFuture.thenCompose(obj7);
            }
        }

        return runStep367(obj, obj2);
    }

    public static Object resolveObject327(Object obj) {
        Charset obj2 = StandardCharsets.UTF_8;
        return URLEncoder.encode((String)obj, obj2);
    }

    public static void execStep436(Object obj, Object obj2) {
        if (((String)SoundCloudPlayer.Result.artworkImpl(obj2)).isEmpty()) {
            MediaPlaybackService obj3 = MediaPlaybackService.INSTANCE;
            Object obj4 = SoundCloudPlayer.Result.titleImpl(obj2);
            Object obj5 = SoundCloudPlayer.Result.artistImpl(obj2);
            String str = (obj4 + "\u0000" + obj5);
            obj3.acceptSoundCloudCover((byte[])null, str);
        } else {
            Builder obj6 = HttpRequest.newBuilder(URI.create((String)SoundCloudPlayer.Result.artworkImpl(obj2)));
            Duration duration = Duration.ofSeconds(8L);
            HttpRequest httpRequest = obj6.timeout(duration)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Safari/537.36")
                .GET()
                .build();
            Object obj7 = HTTP_CLIENT;
            BodyHandler bodyHandler = BodyHandlers.ofByteArray();
            CompletableFuture completableFuture = ((HttpClient)obj7).sendAsync(httpRequest, bodyHandler);
            BiConsumer biConsumer = resolveBiConsumer8((SoundCloudPlayer)obj, (SoundCloudPlayer.Result)obj2);
            completableFuture.whenComplete(biConsumer);
        }
    }

    public static Object resolveObject438(Object obj) {
        Object obj2 = obj;
        ArrayList list = new ArrayList();

        try {
            for (Object obj3 : JsonParser.parseString((String)obj2).getAsJsonObject().getAsJsonArray("collection")) {
                JsonObject obj4 = ((JsonElement)obj3).getAsJsonObject();
                Object obj5 = resolveObject685(obj4, "policy");
                if (!"SNIP".equals(obj5) && !"BLOCK".equals(obj5) && obj4.has("media") && !obj4.get("media").isJsonNull()) {
                    JsonArray obj6 = obj4.getAsJsonObject("media").getAsJsonArray("transcodings");
                    if (obj6 != null && !obj6.isEmpty()) {
                        boolean obj7 = false;

                        for (Object obj8 : obj6) {
                            JsonElement obj9 = (JsonElement)obj8;
                            boolean flag;
                            if (obj9.isJsonObject() && calcNum17(obj9.getAsJsonObject()) > 0) {
                                flag = true;
                            } else {
                                flag = false;
                            }

                            obj7 |= flag;
                        }

                        if (obj7) {
                            JsonObject obj10;
                            if (obj4.has("user") && obj4.get("user").isJsonObject()) {
                                obj10 = obj4.getAsJsonObject("user");
                            } else {
                                obj10 = new JsonObject();
                            }

                            Object obj11 = resolveObject685(obj4, "artwork_url");
                            if (((String)obj11).isEmpty()) {
                                obj11 = resolveObject685(obj10, "avatar_url");
                            }

                            long obj12 = obj4.get("id").getAsLong();
                            Object obj13 = resolveObject685(obj4, "title");
                            Object obj14 = resolveObject685(obj10, "username");
                            boolean flag2 = obj4.has("duration");
                            long l;
                            if (flag2) {
                                l = obj4.get("duration").getAsLong();
                            } else {
                                l = 0L;
                            }

                            String obj15 = ((String)obj11).replace("-large.", "-t300x300.");
                            Object obj16 = resolveObject685(obj4, "track_authorization");
                            SoundCloudPlayer.Result result = new SoundCloudPlayer.Result(
                                obj12, (String)obj13, (String)obj14, l, obj15, obj6, (String)obj16
                            );
                            list.add(result);
                        }
                    }
                }
            }
        } catch (RuntimeException runtimeException) {
            ((Logger)LOGGER).debug("Bad SoundCloud search answer", runtimeException);
        }

        return list;

    }

    public static Object resolveObject512() {
        String[] obj = new String[0];
        return ClientPaths.resolvePath("veylance/soundcloud-volume.txt", obj);
    }

    public static void execStep779(Object obj) {
        Object obj2 = obj;
        List list = ((SoundCloudPlayer)obj).queue;
        int i = ((SoundCloudPlayer)obj).queueIndex;
        Set set = ((SoundCloudPlayer)obj).table63.keySet();
        Predicate pred = resolvePredicate170(list);
        set.removeIf(pred);
        int[] ints = new int[]{1, -1};
        int i2 = Array.getLength(ints);

        for (int i3 = 0; i3 < i2; i3++) {
            int obj3 = ints[i3];
            int i4 = i + obj3;
            if (i4 >= 0) {
                int obj4 = list.size();
                if (i4 < obj4) {
                    Object obj5 = list.get(i4);
                    SoundCloudPlayer.Result result = (SoundCloudPlayer.Result)obj5;
                    Map map = ((SoundCloudPlayer)obj2).table64;
                    Long l = SoundCloudPlayer.Result.runStep67(result);
                    Object obj6 = map.get(l);
                    Long l2 = (Long)obj6;
                    if (l2 != null) {
                        long obj7 = System.nanoTime();
                        long l3 = l2;
                        if (Long.compare(obj7 - l3, 240000000000L) < 0) {
                            continue;
                        }
                    }

                    Map obj8 = ((SoundCloudPlayer)obj2).table64;
                    Long l4 = SoundCloudPlayer.Result.runStep67(result);
                    Long l5 = System.nanoTime();
                    obj8.put(l4, l5);
                    Map map2 = ((SoundCloudPlayer)obj2).table63;
                    Long l6 = SoundCloudPlayer.Result.runStep67(result);
                    Object obj9 = runStep367(obj2, result);
                    Function func = resolveFunction67();
                    CompletableFuture completableFuture = ((CompletableFuture)obj9).exceptionally(func);
                    map2.put(l6, completableFuture);
                }
            }
        }

    }

    public static Object resolveObject609(Object obj, Object obj2, int i) {
        int obj3 = ((List)obj2).size();
        if (i >= obj3) {
            return CompletableFuture.failedFuture(new IllegalStateException("no client id"));
        } else {
            Object obj4 = ((List)obj2).get(i);
            Object obj5 = resolveObject713((String)obj4);
            Function func = resolveFunction79((SoundCloudPlayer)obj, (List)obj2, i);
            return ((CompletableFuture)obj5).thenCompose(func);
        }
    }

    public static void execStep815(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        execStep85(obj);
        if (((SoundCloudPlayer)obj).state192 != null) {
            try {
                ((BufferedWriter)((SoundCloudPlayer)obj3).state192).write((String)obj4);
                ((BufferedWriter)((SoundCloudPlayer)obj3).state192).newLine();
                ((BufferedWriter)((SoundCloudPlayer)obj3).state192).flush();
            } catch (Throwable $recoveredCaught72898) {
                if (!($recoveredCaught72898 instanceof Exception ex)) {
                    throw Exceptions.rethrow($recoveredCaught72898);
                }

                ((Logger)LOGGER).debug("SoundCloud command failed", ex);
                ((SoundCloudPlayer)obj).state191 = null;
                ((SoundCloudPlayer)obj).state192 = null;
            }
        }

    }

    public static Object resolveObject642() {
        String[] obj = new String[0];
        return ClientPaths.resolvePath("veylance/soundcloud-key.txt", obj);
    }

    public static Object resolveObject672(Object obj) {
        if (hasClientIdImpl(obj)) {
            return CompletableFuture.completedFuture(((SoundCloudPlayer)obj).label309);
        }

        Object obj2 = ((SoundCloudPlayer)obj).state190;
        if (obj2 != null) {
            return CompletableFuture.completedFuture(obj2);
        }

        Object obj3 = resolveObject713("https://soundcloud.com/");
        Function func = resolveFunction65((SoundCloudPlayer)obj);
        CompletableFuture completableFuture = ((CompletableFuture)obj3).thenCompose(func);
        Function func2 = resolveFunction10((SoundCloudPlayer)obj);
        return completableFuture.thenApply(func2);
    }

    public static void execStep874(Object obj) {
        long obj2 = System.nanoTime();
        long l = ((SoundCloudPlayer)obj).stamp133;
        if (Long.compare(obj2, l) >= 0) {
            long obj3 = obj2 + 100000000L;
            ((SoundCloudPlayer)obj).stamp133 = obj3;
            Options options2 = Minecraft.getInstance().options;
            SoundSource soundSource = SoundSource.MASTER;
            float f = options2.getSoundSourceVolume(soundSource);
            float f2 = ((SoundCloudPlayer)obj).volume;
            float f3 = f * f2;
            float f4 = ((SoundCloudPlayer)obj).ratio1009;
            float f5 = Math.abs(f3 - f4);
            int i = f5 != 0.005F ? (!Float.isNaN(f5) && !Float.isNaN(0.005F) ? Float.compare(f5, 0.005F) : 1) : 0;
            if (i >= 0) {
                ((SoundCloudPlayer)obj).ratio1009 = f3;
                Locale locale = Locale.ROOT;
                Object[] args = new Object[1];
                Float f6 = f3;
                args[0] = f6;
                String str = String.format(locale, "volume %.3f", args);
                execStep815(obj, str);
            }
        }
    }

    public static Object runStep367(Object obj, Object obj2) {
        ArrayList obj3 = new ArrayList();

        for (Object obj4 : (JsonArray)SoundCloudPlayer.Result.transcodingsImpl(obj2)) {
            JsonObject obj5 = ((JsonElement)obj4).getAsJsonObject();
            if (calcNum17(obj5) > 0) {
                obj3.add(obj5);
            }
        }

        Comparator obj6 = resolveComparator5();
        obj3.sort(obj6);
        Object obj7 = resolveObject672(obj);
        Function func = resolveFunction91((SoundCloudPlayer)obj, (SoundCloudPlayer.Result)obj2, obj3);
        return ((CompletableFuture)obj7).thenCompose(func);
    }

    public static Object resolveObject713(Object obj) {
        Builder obj2 = HttpRequest.newBuilder(URI.create((String)obj));
        Duration duration = Duration.ofSeconds(10L);
        HttpRequest httpRequest = obj2.timeout(duration)
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Safari/537.36")
            .header("Accept", "*/*")
            .GET()
            .build();
        Object obj3 = HTTP_CLIENT;
        BodyHandler bodyHandler = BodyHandlers.ofString(StandardCharsets.UTF_8);
        CompletableFuture completableFuture = ((HttpClient)obj3).sendAsync(httpRequest, bodyHandler);
        Function func = resolveFunction88();
        CompletableFuture completableFuture2 = completableFuture.thenApply(func);
        Function func2 = resolveFunction93();
        return completableFuture2.exceptionally(func2);
    }

    public static void execStep85(Object obj) {
        Object obj2 = obj;
        if (((SoundCloudPlayer)obj).state191 == null || !((Process)((SoundCloudPlayer)obj).state191).isAlive()) {
            if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
                try {
                    FileAttribute[] obj3 = new FileAttribute[0];
                    Path path = Files.createTempFile("veylance-soundcloud", ".ps1", obj3);
                    path.toFile().deleteOnExit();

                    try (InputStream inputStream = SoundCloudPlayer.class.getResourceAsStream("/assets/veylance/media/soundcloud_player.ps1")) {
                        if (inputStream == null) {
                            return;
                        }

                        CopyOption[] obj4 = new CopyOption[1];
                        StandardCopyOption standardCopyOption = StandardCopyOption.REPLACE_EXISTING;
                        obj4[0] = standardCopyOption;
                        Files.copy(inputStream, path, obj4);
                    }

                    String[] obj5 = new String[]{"powershell.exe", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass", "-File", null};
                    String str = path.toString();
                    obj5[6] = str;
                    Process process = new ProcessBuilder(obj5).redirectErrorStream(true).start();
                    ((SoundCloudPlayer)obj2).state191 = process;
                    OutputStream outputStream = ((Process)((SoundCloudPlayer)obj2).state191).getOutputStream();
                    Charset charset = StandardCharsets.UTF_8;
                    OutputStreamWriter outputStreamWriter = new OutputStreamWriter(outputStream, charset);
                    BufferedWriter bufferedWriter = new BufferedWriter(outputStreamWriter);
                    ((SoundCloudPlayer)obj2).state192 = bufferedWriter;
                    Object obj6 = ((SoundCloudPlayer)obj2).state191;
                    Runnable task = resolveRunnable80((SoundCloudPlayer)obj2, (Process)obj6);
                    Thread thread = new Thread(task, "Veylance SoundCloud player");
                    thread.setDaemon(true);
                    thread.start();
                    if (!((SoundCloudPlayer)obj2).enabled150) {
                        ((SoundCloudPlayer)obj2).enabled150 = true;
                        Runtime runtime = Runtime.getRuntime();
                        Runnable task2 = resolveRunnable9((SoundCloudPlayer)obj2);
                        Thread thread2 = new Thread(task2);
                        runtime.addShutdownHook(thread2);
                    }

                    return;
                } catch (Throwable $recoveredCaught78515) {
                    if (!($recoveredCaught78515 instanceof Exception ex)) {
                        throw Exceptions.rethrow($recoveredCaught78515);
                    }

                    ((Logger)LOGGER).warn("Unable to start the SoundCloud player", ex);
                    ((SoundCloudPlayer)obj).state191 = null;
                }
            }
        }


    }

    public static Object resolveObject685(Object obj, Object obj2) {
        return ((JsonObject)obj).has((String)obj2) && !((JsonObject)obj).get((String)obj2).isJsonNull()
            ? ((JsonObject)obj).get((String)obj2).getAsString()
            : "";
    }

    public static Runnable makeReturn639(SoundCloudPlayer soundCloudPlayer) {
        return () -> { soundCloudPlayer.next(); };
    }

    public static Function<String, CompletionStage> makeReturn640(String str) {
        return (_p0) -> SoundCloudPlayer.readValue132(str, (String)_p0);
    }

    public static BiConsumer<String, Throwable> makeReturn641(SoundCloudPlayer soundCloudPlayer, String str) {
        return (_p0, _p1) -> { SoundCloudPlayer.writeValue97(soundCloudPlayer, str, (String)_p0, (Throwable)_p1); };
    }

    public static Function<String, CompletionStage> makeReturn642(long l) {
        return (_p0) -> SoundCloudPlayer.readValue133(l, (String)_p0);
    }

    public static Function<String, CompletionStage> makeReturn643(String str) {
        return (_p0) -> SoundCloudPlayer.readValue137(str, (String)_p0);
    }

    public static Consumer<List> makeReturn644(SoundCloudPlayer soundCloudPlayer, int i) {
        return (_p0) -> { SoundCloudPlayer.writeValue98(soundCloudPlayer, i, (List)_p0); };
    }

    public static Function<String, CompletionStage> makeReturn645(String str) {
        return (_p0) -> SoundCloudPlayer.readValue141(str, (String)_p0);
    }

    public static BiConsumer<String, Throwable> makeReturn646(SoundCloudPlayer soundCloudPlayer) {
        return (_p0, _p1) -> { SoundCloudPlayer.writeValue99(soundCloudPlayer, (String)_p0, (Throwable)_p1); };
    }

    public static Function<String, CompletionStage> makeReturn647(SoundCloudPlayer soundCloudPlayer) {
        return (_p0) -> SoundCloudPlayer.readValue142(soundCloudPlayer, (String)_p0);
    }

    public static Function<String, String> makeReturn648(SoundCloudPlayer soundCloudPlayer) {
        return (_p0) -> SoundCloudPlayer.readValue143(soundCloudPlayer, (String)_p0);
    }

    public static Function<String, CompletionStage> makeReturn649(SoundCloudPlayer soundCloudPlayer, List list, int i) {
        return (_p0) -> SoundCloudPlayer.readValue144(soundCloudPlayer, list, i, (String)_p0);
    }

    public static BiConsumer<String, Throwable> makeReturn650(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result) {
        return (_p0, _p1) -> { SoundCloudPlayer.writeValue100(soundCloudPlayer, result, (String)_p0, (Throwable)_p1); };
    }

    public static Function<String, CompletionStage> makeReturn651(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result) {
        return (_p0) -> SoundCloudPlayer.readValue145(soundCloudPlayer, result, (String)_p0);
    }

    public static Predicate<Long> makeReturn652(List list) {
        return (_p0) -> SoundCloudPlayer.readValue146(list, (Long)_p0);
    }

    public static Function<String, CompletionStage> makeReturn654(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result, List list) {
        return (_p0) -> SoundCloudPlayer.readValue149(soundCloudPlayer, result, list, (String)_p0);
    }

    public static Function<String, CompletionStage> makeReturn655(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result, List list, int i, String str) {
        return (_p0) -> SoundCloudPlayer.readValue150(soundCloudPlayer, result, list, i, str, (String)_p0);
    }

    public static BiConsumer<HttpResponse, Throwable> makeReturn656(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result) {
        return (_p0, _p1) -> { SoundCloudPlayer.writeValue101(soundCloudPlayer, result, (HttpResponse)_p0, (Throwable)_p1); };
    }

    public static Runnable makeReturn657(SoundCloudPlayer soundCloudPlayer, Process process) {
        return () -> { SoundCloudPlayer.writeValue102(soundCloudPlayer, process); };
    }

    public static Runnable makeReturn658(SoundCloudPlayer soundCloudPlayer) {
        return () -> { SoundCloudPlayer.writeValue103(soundCloudPlayer); };
    }

    public static Runnable makeReturn659(SoundCloudPlayer soundCloudPlayer) {
        return () -> { SoundCloudPlayer.writeValue104(soundCloudPlayer); };
    }

    public static Predicate<SoundCloudPlayer.Result> makeReturn661(Long l) {
        return (_p0) -> SoundCloudPlayer.readValue153(l, (SoundCloudPlayer.Result)_p0);
    }

    public static Runnable makeReturn662(SoundCloudPlayer soundCloudPlayer) {
        return () -> { soundCloudPlayer.next(); };
    }

    public static Runnable makeReturn663(SoundCloudPlayer soundCloudPlayer, List list) {
        return () -> { SoundCloudPlayer.writeValue105(soundCloudPlayer, list); };
    }

    public static Runnable makeReturn664(SoundCloudPlayer soundCloudPlayer, int i, List list) {
        return () -> { SoundCloudPlayer.writeValue106(soundCloudPlayer, i, list); };
    }

    public static CompletionStage readValue132(String str, String str2) {
        return lmb_search_0(str, str2);
    }

    public static void writeValue97(SoundCloudPlayer soundCloudPlayer, String str, String str2, Throwable err) {
        soundCloudPlayer.lmb_search_1(str, str2, err);
    }

    public static CompletionStage readValue133(long l, String str) {
        return lmb_related_0(l, str);
    }

    public static List readValue134(String str) {
        return lmb_related_1(str);
    }

    public static List readValue135(Throwable err) {
        return lmb_related_2(err);
    }

    public static String readValue136(List list) {
        return lmb_artworkFor_0(list);
    }

    public static CompletionStage readValue137(String str, String str2) {
        return lmb_find_0(str, str2);
    }

    public static List readValue138(String str) {
        return lmb_find_1(str);
    }

    public static List readValue139(Throwable err) {
        return lmb_find_2(err);
    }

    public static void writeValue98(SoundCloudPlayer soundCloudPlayer, int i, List list) {
        soundCloudPlayer.lmb_playFavourite_0(i, list);
    }

    public static CompletionStage readValue141(String str, String str2) {
        return lmb_searchAndPlay_0(str, str2);
    }

    public static void writeValue99(SoundCloudPlayer soundCloudPlayer, String str, Throwable err) {
        soundCloudPlayer.lmb_searchAndPlay_1(str, err);
    }

    public static CompletionStage readValue142(SoundCloudPlayer soundCloudPlayer, String str) {
        return soundCloudPlayer.lmb_clientId_0(str);
    }

    public static String readValue143(SoundCloudPlayer soundCloudPlayer, String str) {
        return soundCloudPlayer.lmb_clientId_1(str);
    }

    public static CompletionStage readValue144(SoundCloudPlayer soundCloudPlayer, List list, int i, String str) {
        return soundCloudPlayer.lmb_findId_0(list, i, str);
    }

    public static void writeValue100(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result, String str, Throwable err) {
        soundCloudPlayer.lmb_play_0(result, str, err);
    }

    public static CompletionStage readValue145(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result, String str) {
        return soundCloudPlayer.lmb_cachedStream_0(result, str);
    }

    public static boolean readValue146(List list, Long l) {
        return lmb_prefetchAround_0(list, l);
    }

    public static String readValue147(Throwable err) {
        return lmb_prefetchAround_2(err);
    }

    public static int readValue148(JsonObject jsonObject, JsonObject jsonObject2) {
        return lmb_streamUrl_0(jsonObject, jsonObject2);
    }

    public static CompletionStage readValue149(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result, List list, String str) {
        return soundCloudPlayer.lmb_streamUrl_1(result, list, str);
    }

    public static CompletionStage readValue150(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result, List list, int i, String str, String str2) {
        return soundCloudPlayer.lmb_tryStreams_0(result, list, i, str, str2);
    }

    public static void writeValue101(SoundCloudPlayer soundCloudPlayer, SoundCloudPlayer.Result result, HttpResponse httpResponse, Throwable err) {
        soundCloudPlayer.lmb_loadCover_0(result, httpResponse, err);
    }

    public static void writeValue102(SoundCloudPlayer soundCloudPlayer, Process process) {
        soundCloudPlayer.lmb_ensureRunning_0(process);
    }

    public static void writeValue103(SoundCloudPlayer soundCloudPlayer) {
        soundCloudPlayer.lmb_ensureRunning_1();
    }

    public static void writeValue104(SoundCloudPlayer soundCloudPlayer) {
        soundCloudPlayer.lmb_read_0();
    }

    public static String readValue151(HttpResponse httpResponse) {
        return lmb_request_0(httpResponse);
    }

    public static String readValue152(Throwable err) {
        return lmb_request_1(err);
    }

    public static boolean readValue153(Long l, SoundCloudPlayer.Result result) {
        return lmb_prefetchAround_1(l, result);
    }

    public static void writeValue105(SoundCloudPlayer soundCloudPlayer, List list) {
        soundCloudPlayer.lmb_searchAndPlay_2(list);
    }

    public static void writeValue106(SoundCloudPlayer soundCloudPlayer, int i, List list) {
        soundCloudPlayer.lmb_playFavourite_1(i, list);
    }

    static {
        Logger obj = LogUtils.getLogger();
        LOGGER = obj;
        SoundCloudPlayer soundCloudPlayer = new SoundCloudPlayer();
        INSTANCE = soundCloudPlayer;
        java.net.http.HttpClient.Builder builder = HttpClient.newBuilder();
        ProxySelector proxySelector = HttpProxyDiscovery.selector();
        java.net.http.HttpClient.Builder builder2 = builder.proxy(proxySelector);
        Duration duration = Duration.ofSeconds(8L);
        java.net.http.HttpClient.Builder builder3 = builder2.connectTimeout(duration);
        Redirect redirect = Redirect.NORMAL;
        HttpClient httpClient = builder3.followRedirects(redirect).build();
        HTTP_CLIENT = httpClient;
        Pattern pattern = Pattern.compile("<script crossorigin src=\"(https://a-v2\\.sndcdn\\.com/assets/[^\"]+\\.js)\"");
        state188 = pattern;
        Pattern pattern2 = Pattern.compile("client_id\\s*[:=]\\s*\"?([A-Za-z0-9]{32})");
        state189 = pattern2;
    }

    public record Result(long id, String title, String artist, long duration, String artwork, JsonArray transcodings, String authorization) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText78((SoundCloudPlayer.Result)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum261((SoundCloudPlayer.Result)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public long id() {
            return runStep67(this);
        }

        public String title() {
            return (String)titleImpl(this);
        }

        public String artist() {
            return (String)artistImpl(this);
        }

        public long duration() {
            return durationImpl(this);
        }

        public String artwork() {
            return (String)artworkImpl(this);
        }

        public JsonArray transcodings() {
            return (JsonArray)transcodingsImpl(this);
        }

        public String authorization() {
            return (String)authorizationImpl(this);
        }

        private static String buildText78(SoundCloudPlayer.Result result) {
            return RecordSupport.toString(
                result,
                SoundCloudPlayer.Result.class,
                "id;title;artist;duration;artwork;transcodings;authorization",
                "1:id\n1:title\n1:artist\n1:duration\n1:artwork\n1:transcodings\n1:authorization"
            );
        }

        private static int calcNum261(SoundCloudPlayer.Result result) {
            return RecordSupport.hashCode(
                result,
                SoundCloudPlayer.Result.class,
                "id;title;artist;duration;artwork;transcodings;authorization",
                "1:id\n1:title\n1:artist\n1:duration\n1:artwork\n1:transcodings\n1:authorization"
            );
        }

        private static boolean evalCheck521(SoundCloudPlayer.Result result, Object obj) {
            return RecordSupport.equals(
                result,
                obj,
                SoundCloudPlayer.Result.class,
                "id;title;artist;duration;artwork;transcodings;authorization",
                "1:id\n1:title\n1:artist\n1:duration\n1:artwork\n1:transcodings\n1:authorization"
            );
        }

        public static Object artistImpl(Object instance) {
            return ((SoundCloudPlayer.Result)instance).artist;
        }

        public static Object artworkImpl(Object instance) {
            return ((SoundCloudPlayer.Result)instance).artwork;
        }

        public static Object authorizationImpl(Object instance) {
            return ((SoundCloudPlayer.Result)instance).authorization;
        }

        public static long durationImpl(Object instance) {
            return ((SoundCloudPlayer.Result)instance).duration;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck521((SoundCloudPlayer.Result)instance, obj);
        }

        public static long runStep67(Object obj) {
            return ((SoundCloudPlayer.Result)obj).id;
        }

        public static Object titleImpl(Object instance) {
            return ((SoundCloudPlayer.Result)instance).title;
        }

        public static Object transcodingsImpl(Object instance) {
            return ((SoundCloudPlayer.Result)instance).transcodings;
        }
    }
}
