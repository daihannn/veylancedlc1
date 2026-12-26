package ru.veylance.client.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.lang.Thread.Builder.OfVirtual;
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
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;

public final class LyricsService {
    private static final Object LOGGER;
    public static final LyricsService INSTANCE;
    private static final Object HTTP_CLIENT;
    private static final Object LRC_LINE_PATTERN;
    private static final Object TITLE_ANNOTATION_PATTERN;
    private static final Object FEATURED_ARTIST_PATTERN;
    private static final Object CREDIT_LINE_PATTERN;
    private volatile String currentTrackKey = "";
    private volatile List cachedLines;

    private LyricsService() {
        List obj = List.of();
        this.cachedLines = obj;
    }

    public List lines(MediaPlaybackService.Track track_arg) {
        Object instance = this;
        Object track = track_arg;
        if (track == null) {
            return (List)(List.of());
        }

        String obj = ((MediaPlaybackService.Track)track).key();
        String str = ((LyricsService)instance).currentTrackKey;
        if (!obj.equals(str)) {
            ((LyricsService)instance).currentTrackKey = obj;
            List list = List.of();
            ((LyricsService)instance).cachedLines = list;
            OfVirtual ofVirtual2 = Thread.ofVirtual().name("veylance-lyrics");
            Runnable task = lyricsLookupTask((LyricsService)instance, (MediaPlaybackService.Track)track, obj);
            ofVirtual2.start(task);
        }

        return (List)(((LyricsService)instance).cachedLines);
        }

    public static List queries(MediaPlaybackService.Track track) {
        return (List)queriesImpl(track);
    }

    private static int lmb_parseLrc_0(LyricsService.Line var0_arg, LyricsService.Line var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        long l = LyricsService.Line.timeImpl(obj);
        long l2 = LyricsService.Line.timeImpl(obj2);
        return Long.compare(l, l2);
        }

    private static int lmb_netEase_0(String var0_arg, String var1_arg, long l, JsonObject var4_arg, JsonObject var5_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var4_arg;
        Object obj4 = var5_arg;
        double d = calcScalar30(obj3, obj, obj2, l);
        double d2 = calcScalar30(obj4, obj, obj2, l);
        return Double.compare(d, d2);
        }

    private static boolean lmb_queries_0(LyricsService.Query var0_arg) {
        Object obj = var0_arg;
        return ((String)LyricsService.Query.titleImpl(obj)).isBlank();
        }

    private static int lmb_qq_0(String var0_arg, String var1_arg, long l, JsonObject var4_arg, JsonObject var5_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var4_arg;
        Object obj4 = var5_arg;
        double d = calcScalar57(obj3, obj, obj2, l);
        double d2 = calcScalar57(obj4, obj, obj2, l);
        return Double.compare(d, d2);
        }

    private void lmb_lines_0(MediaPlaybackService.Track var1_arg, String var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        execStep443(obj, obj2, obj3);
        }

    private static Runnable lyricsLookupTask(LyricsService instance, MediaPlaybackService.Track track, String trackKey) {
        return makeReturn473(instance, track, trackKey);
    }

    private static Comparator<JsonObject> netEaseMatchComparator(String title, String artist, long durationSeconds) {
        return makeReturn474(title, artist, durationSeconds);
    }

    private static String decodeText(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    private static Predicate<LyricsService.Query> blankQueryPredicate() {
        return ((Predicate)((_p0) -> LyricsService.readValue920((LyricsService.Query)_p0)));
    }

    private static Comparator<JsonObject> qqMatchComparator(String title, String artist, long durationSeconds) {
        return makeReturn475(title, artist, durationSeconds);
    }

    private static Comparator<LyricsService.Line> chronologicalLineComparator() {
        return ((Comparator)((_p0, _p1) -> LyricsService.readValue922((LyricsService.Line)_p0, (LyricsService.Line)_p1)));
    }

    public static Object queriesImpl(Object track) {
        Object obj = resolveObject400(((MediaPlaybackService.Track)track).title());
        Object obj2 = resolveObject720(((MediaPlaybackService.Track)track).artist());
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        int i = calcNum146(obj);
        if (i > 0) {
            String obj3 = ((String)obj).substring(0, i).strip();
            String str = ((String)obj).substring(i).replaceFirst("^\\s*[-–—]\\s*", "").strip();
            if (!obj3.isEmpty() && !str.isEmpty()) {
                LyricsService.Query obj4 = new LyricsService.Query(str, obj3);
                linkedHashSet.add(obj4);
                if (!((String)obj2).isBlank()) {
                    LyricsService.Query obj5 = new LyricsService.Query(str, (String)obj2);
                    linkedHashSet.add(obj5);
                }
            }
        }

        if (!((String)obj).isBlank()) {
            LyricsService.Query obj6 = new LyricsService.Query((String)obj, (String)obj2);
            linkedHashSet.add(obj6);
            Object obj7 = resolveObject210(obj2);
            LyricsService.Query query = new LyricsService.Query((String)obj, (String)obj7);
            linkedHashSet.add(query);
        }

        Predicate obj8 = blankQueryPredicate();
        linkedHashSet.removeIf(obj8);
        return List.copyOf(linkedHashSet);
    }

    public static double calcScalar30(Object obj, Object obj2, Object obj3, long l) {
        Object obj4 = obj3;
        Object obj5 = resolveObject547(((JsonObject)obj).get("name").getAsString());
        boolean flag = ((String)obj5).equals(obj2);
        double d;
        if (flag) {
            d = 0.0;
        } else if (!((String)obj5).contains((CharSequence)obj2) && !((String)obj2).contains((CharSequence)obj5)) {
            d = 100.0;
        } else {
            d = 10.0;
        }

        if (!((String)obj3).isEmpty() && ((JsonObject)obj).has("artists")) {
            boolean obj6 = false;

            for (Object obj7 : ((JsonObject)obj).getAsJsonArray("artists")) {
                Object obj8 = resolveObject547(((JsonElement)obj7).getAsJsonObject().get("name").getAsString());
                if (!((String)obj8).isEmpty() && (((String)obj4).contains((CharSequence)obj8) || ((String)obj8).contains((CharSequence)obj4))) {
                    obj6 = true;
                }
            }

            if (!obj6) {
                d += 30.0;
            }
        }

        if (Long.compare(l, 0L) > 0 && ((JsonObject)obj).has("duration")) {
            double obj9 = ((JsonObject)obj).get("duration").getAsLong() / 1000.0;
            double d2 = l;
            double d3 = Math.abs(obj9 - d2);
            double d4 = Math.min(40.0, d3);
            d += d4;
        }

        return d;
    }

    public static Object resolveObject210(Object obj) {
        return ((String)obj).split("\\s*(,|&|\\sx\\s|\\sи\\s|/|;)\\s*")[0].strip();
    }

    public static double calcScalar57(Object obj, Object obj2, Object obj3, long l) {
        ArrayList obj4 = new ArrayList();
        if (((JsonObject)obj).has("singer")) {
            for (Object obj5 : ((JsonObject)obj).getAsJsonArray("singer")) {
                String obj6 = ((JsonElement)obj5).getAsJsonObject().get("name").getAsString();
                obj4.add(obj6);
            }
        }

        boolean obj7 = ((JsonObject)obj).has("interval");
        long l2;
        if (obj7) {
            l2 = ((JsonObject)obj).get("interval").getAsLong();
        } else {
            l2 = -1L;
        }

        return calcScalar45(((JsonObject)obj).get("songname").getAsString(), obj4, l2, obj2, obj3, l);
    }

    public static void execStep443(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;

        try {
            Object obj7 = resolveObject440(obj5);
            String str = ((LyricsService)obj4).currentTrackKey;
            if (((String)obj6).equals(str)) {
                ((LyricsService)obj4).cachedLines = (List)obj7;
            }
        } catch (RuntimeException runtimeException) {
            ((Logger)LOGGER).debug("Lyrics lookup failed", runtimeException);
        }
    }

    public static Object resolveObject400(Object obj) {
        Object obj2 = obj;
        if (obj == null) {
            obj2 = "";
        }

        String obj3 = ((Pattern)TITLE_ANNOTATION_PATTERN).matcher((CharSequence)obj2).replaceAll("");
        return ((Pattern)FEATURED_ARTIST_PATTERN).matcher(obj3).replaceAll("").replaceAll("[\"«»“”]", "").replaceAll("\\s+", " ").strip();
    }

    public static int calcNum146(Object obj) {
        Object obj2 = obj;
        String[] strings = new String[]{" - ", " – ", " — "};
        int i = Array.getLength(strings);

        for (int i2 = 0; i2 < i; i2++) {
            Object obj3 = strings[i2];
            int i3 = ((String)obj2).indexOf((String)obj3);
            if (i3 > 0) {
                return i3;
            }
        }

        return -1;

    }

    public static Object resolveObject720(Object obj) {
        return ((String)resolveObject400(obj)).replaceAll("(?i)\\s*-\\s*topic$", "").replaceAll("(?i)vevo$", "").strip();
    }

    public static double calcScalar45(Object obj, Object obj2, long l, Object obj3, Object obj4, long l2) {
        Object obj5 = obj4;
        Object obj6 = resolveObject547(obj);
        boolean flag = ((String)obj6).equals(obj3);
        double d;
        if (flag) {
            d = 0.0;
        } else if (!((String)obj6).isEmpty() && (((String)obj6).contains((CharSequence)obj3) || ((String)obj3).contains((CharSequence)obj6))) {
            d = 10.0;
        } else {
            d = 100.0;
        }

        if (!((String)obj4).isEmpty()) {
            boolean obj7 = false;

            for (Object obj8 : (List)obj2) {
                Object obj9 = resolveObject547((String)obj8);
                if (!((String)obj9).isEmpty() && (((String)obj5).contains((CharSequence)obj9) || ((String)obj9).contains((CharSequence)obj5))) {
                    obj7 = true;
                }
            }

            if (!obj7) {
                d += 30.0;
            }
        }

        if (Long.compare(l2, 0L) > 0 && Long.compare(l, 0L) > 0) {
            long obj10 = Math.abs(l - l2);
            double d2 = Math.min(40L, obj10);
            d += d2;
        }

        return d;
    }

    public static Object resolveObject440(Object obj) {
        Object obj2 = MediaPlaybackService.Track.resolveObject691(obj);

        try {
            LinkOption[] obj3 = new LinkOption[0];
            if (Files.isRegularFile((Path)obj2, obj3)) {
                Charset obj4 = StandardCharsets.UTF_8;
                Object obj5 = resolveObject173(Files.readString((Path)obj2, obj4));
                if (!((List)obj5).isEmpty()) {
                    return obj5;
                }
            }
        } catch (Throwable $recoveredCaught19292) {
            if (!($recoveredCaught19292 instanceof IOException $recoveredCaught20019)) {
                throw Exceptions.rethrow($recoveredCaught19292);
            }
        }

        Object obj6 = MediaPlaybackService.Track.resolveObject365(obj);
        if (!((List)obj6).isEmpty()) {
            try {
                Path obj7 = ((Path)obj2).getParent();
                FileAttribute[] fileAttributeArr = new FileAttribute[0];
                Files.createDirectories(obj7, fileAttributeArr);
                StringBuilder sb = new StringBuilder();

                for (Object obj8 : (List)obj6) {
                    LyricsService.Line obj9 = (LyricsService.Line)obj8;
                    Locale locale = Locale.ROOT;
                    Object[] args = new Object[3];
                    Long l = LyricsService.Line.timeImpl(obj9) / 60000L;
                    args[0] = l;
                    Double d = LyricsService.Line.timeImpl(obj9) % 60000L / 1000.0;
                    args[1] = d;
                    Object obj10 = LyricsService.Line.textImpl(obj9);
                    args[2] = obj10;
                    String str = String.format(locale, "[%02d:%05.2f]%s%n", args);
                    sb.append(str);
                }

                Charset obj11 = StandardCharsets.UTF_8;
                OpenOption[] openOptionArr = new OpenOption[0];
                Files.writeString((Path)obj2, sb, obj11, openOptionArr);
            } catch (Throwable $recoveredCaught20019) {
                if (!($recoveredCaught20019 instanceof IOException ioEx)) {
                    throw Exceptions.rethrow($recoveredCaught20019);
                }

                ((Logger)LOGGER).debug("Lyrics cache write failed", ioEx);
            }
        }

        return obj6;

    }

    public static Object resolveObject547(Object obj) {
        Object obj2 = resolveObject400(obj);
        Locale locale = Locale.ROOT;
        return ((String)obj2).toLowerCase(locale).replace('ё', 'е').replaceAll("[^\\p{L}\\p{N}]+", "");
    }

    public static Object resolveObject173(Object obj) {
        ArrayList obj2 = new ArrayList();
        String[] strings = ((String)obj).split("\n");
        int i = Array.getLength(strings);

        for (int i2 = 0; i2 < i; i2++) {
            Object obj3 = strings[i2];
            Object obj4 = LRC_LINE_PATTERN;
            String str = ((String)obj3).strip();
            Matcher matcher2 = ((Pattern)obj4).matcher(str);
            if (matcher2.matches()) {
                String obj5 = matcher2.group(3).strip();
                if (!((Pattern)CREDIT_LINE_PATTERN).matcher(obj5).matches()) {
                    long obj6 = Long.parseLong(matcher2.group(1)) * 60000L;
                    long l = Math.round(Double.parseDouble(matcher2.group(2).replace(':', '.')) * 1000.0);
                    long l2 = obj6 + l;
                    if (Long.compare(l2, 1000L) >= 0 || !obj5.contains(" - ")) {
                        if (obj5.isEmpty()) {
                            obj5 = "♪";
                        }

                        LyricsService.Line obj7 = new LyricsService.Line(l2, obj5);
                        obj2.add(obj7);
                    }
                }
            }
        }

        Comparator obj8 = chronologicalLineComparator();
        obj2.sort(obj8);
        return List.copyOf(obj2);

    }

    public static Object resolveObject345(Object obj, long l) {
        long obj2 = l;
        Object obj3 = LyricsService.Query.artistImpl(obj);
        Object obj4 = LyricsService.Query.titleImpl(obj);
        Object obj5 = resolveObject610((obj3 + " " + obj4).strip());
        int i = Long.compare(l, 0L);
        String str;
        if (i > 0) {
            long obj6 = l * 1000L;
            str = ("&duration=" + obj6);
        } else {
            str = "";
        }

        Object obj7 = resolveObject710(("https://lyrics.kugou.com/search?ver=1&man=yes&client=pc&keyword=" + obj5 + str));

        try {
            JsonArray obj8 = ((JsonElement)obj7).getAsJsonObject().getAsJsonArray("candidates");
            JsonObject jsonObject = null;
            double d = Double.MAX_VALUE;

            for (Object obj9 : obj8) {
                JsonObject obj10 = ((JsonElement)obj9).getAsJsonObject();
                double d3;
                if (Long.compare(obj2, 0L) > 0 && obj10.has("duration")) {
                    double obj11 = obj10.get("duration").getAsLong() / 1000.0;
                    double d2 = obj2;
                    d3 = Math.abs(obj11 - d2);
                } else {
                    d3 = 0.0;
                }

                if (Long.compare(obj2, 0L) > 0) {
                    int obj12 = d3 != 10.0 ? (!Double.isNaN(d3) && !Double.isNaN(10.0) ? Double.compare(d3, 10.0) : -1) : 0;
                    if (obj12 > 0) {
                        continue;
                    }
                }

                int obj13 = d3 != d ? (!Double.isNaN(d3) && !Double.isNaN(d) ? Double.compare(d3, d) : 1) : 0;
                if (obj13 < 0) {
                    d = d3;
                    jsonObject = obj10;
                }
            }

            if (jsonObject == null) {
                return List.of();
            }

            Object obj14 = resolveObject610(jsonObject.get("id").getAsString());
            Object obj15 = resolveObject610(jsonObject.get("accesskey").getAsString());
            String str2 = ((JsonElement)resolveObject710(
                    ("https://lyrics.kugou.com/download?ver=1&client=pc&fmt=lrc&charset=utf8&id=" + obj14 + "&accesskey=" + obj15)
                ))
                .getAsJsonObject()
                .get("content")
                .getAsString();
            byte[] bytes = Base64.getDecoder().decode(str2);
            Charset charset = StandardCharsets.UTF_8;
            Object obj16 = resolveObject173(decodeText(bytes, charset));
            if (((List)obj16).size() < 3) {
                obj16 = List.of();
            }

            return obj16;
        } catch (RuntimeException runtimeException) {
            return List.of();
        }
    }

    public static Object resolveObject442(Object obj, long l) {
        long obj2 = l;
        Object obj3 = LyricsService.Query.artistImpl(obj);
        Object obj4 = LyricsService.Query.titleImpl(obj);
        Object obj5 = resolveObject610((obj3 + " " + obj4).strip());
        Object obj6 = resolveObject710(("https://music.163.com/api/search/get?type=1&limit=10&s=" + obj5));
        if (obj6 != null && ((JsonElement)obj6).isJsonObject()) {
            JsonObject obj7 = ((JsonElement)obj6).getAsJsonObject();
            if (obj7.has("result") && obj7.get("result").isJsonObject()) {
                JsonObject obj8 = obj7.getAsJsonObject("result");
                if (!obj8.has("songs")) {
                    return List.of();
                }

                JsonArray obj9 = obj8.getAsJsonArray("songs");
                Object obj10 = resolveObject547(LyricsService.Query.titleImpl(obj));
                Object obj11 = resolveObject547(LyricsService.Query.artistImpl(obj));
                ArrayList list = new ArrayList();

                for (Object obj12 : obj9) {
                    JsonObject obj13 = ((JsonElement)obj12).getAsJsonObject();
                    list.add(obj13);
                }

                Comparator obj14 = qqMatchComparator((String)obj10, (String)obj11, l);
                list.sort(obj14);
                int i = 0;

                for (Object obj15 : list) {
                    JsonObject obj16 = (JsonObject)obj15;
                    double d = calcScalar30(obj16, obj10, obj11, obj2);
                    int i2 = d != 100.0 ? (!Double.isNaN(d) && !Double.isNaN(100.0) ? Double.compare(d, 100.0) : -1) : 0;
                    if (i2 >= 0 || i++ >= 3) {
                        break;
                    }

                    long obj17 = obj16.get("id").getAsLong();
                    Object obj18 = resolveObject710(("https://music.163.com/api/song/lyric?lv=1&tv=-1&id=" + obj17));
                    if (obj18 != null && ((JsonElement)obj18).isJsonObject()) {
                        JsonObject obj19 = ((JsonElement)obj18).getAsJsonObject().getAsJsonObject("lrc");
                        if (obj19 != null && obj19.has("lyric") && !obj19.get("lyric").isJsonNull()) {
                            Object obj20 = resolveObject173(obj19.get("lyric").getAsString());
                            if (((List)obj20).size() >= 3) {
                                return obj20;
                            }
                        }
                    }
                }

                return List.of();
            } else {
                return List.of();
            }
        } else {
            return List.of();
        }
    }

    public static Object resolveObject527(Object obj, long l) {
        Object obj2 = obj;
        long l2 = l;
        Object obj3 = LyricsService.Query.artistImpl(obj);
        Object obj4 = LyricsService.Query.titleImpl(obj);
        Object obj5 = resolveObject610((obj3 + " " + obj4).strip());
        Object obj6 = runStep218(
            ("https://c.y.qq.com/soso/fcgi-bin/client_search_cp?format=json&n=10&w=" + obj5), "https://y.qq.com/"
        );

        try {
            JsonArray obj7 = ((JsonElement)obj6).getAsJsonObject().getAsJsonObject("data").getAsJsonObject("song").getAsJsonArray("list");
            Object obj8 = resolveObject547(LyricsService.Query.titleImpl(obj2));
            Object obj9 = resolveObject547(LyricsService.Query.artistImpl(obj2));
            ArrayList list = new ArrayList();

            for (Object obj10 : obj7) {
                JsonObject obj11 = ((JsonElement)obj10).getAsJsonObject();
                list.add(obj11);
            }

            Comparator obj12 = netEaseMatchComparator((String)obj8, (String)obj9, l2);
            list.sort(obj12);
            int i = 0;

            for (Object obj13 : list) {
                JsonObject obj14 = (JsonObject)obj13;
                double d = calcScalar57(obj14, obj8, obj9, l2);
                int i2 = d != 100.0 ? (!Double.isNaN(d) && !Double.isNaN(100.0) ? Double.compare(d, 100.0) : -1) : 0;
                if (i2 >= 0) {
                    return List.of();
                }

                if (i++ >= 3) {
                    return List.of();
                }

                Object obj15 = resolveObject610(obj14.get("songmid").getAsString());
                Object obj16 = runStep218(
                    ("https://c.y.qq.com/lyric/fcgi-bin/fcg_query_lyric_new.fcg?format=json&nobase64=1&g_tk=5381&songmid=" + obj15),
                    "https://y.qq.com/"
                );
                if (obj16 != null && ((JsonElement)obj16).isJsonObject() && ((JsonElement)obj16).getAsJsonObject().has("lyric")) {
                    Object obj17 = resolveObject173(((JsonElement)obj16).getAsJsonObject().get("lyric").getAsString());
                    if (((List)obj17).size() >= 3) {
                        return obj17;
                    }
                }
            }

            return List.of();
        } catch (RuntimeException runtimeException) {
            return List.of();
        }
    }

    public static Object resolveObject610(Object obj) {
        Charset obj2 = StandardCharsets.UTF_8;
        return URLEncoder.encode((String)obj, obj2);
    }

    public static Object resolveObject710(Object obj) {
        return runStep218(obj, null);
    }

    public static Object runStep218(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        for (int i = 0; i < 2; i++) {
            try {
                Builder obj5 = HttpRequest.newBuilder(URI.create((String)obj3));
                Duration duration = Duration.ofSeconds(8L);
                Builder builder = obj5.timeout(duration).header("User-Agent", "Mozilla/5.0 (Veylance client; lyrics)");
                if (obj4 != null) {
                    builder.header("Referer", (String)obj4);
                }

                HttpRequest obj6 = builder.GET().build();
                Object obj7 = HTTP_CLIENT;
                BodyHandler bodyHandler = BodyHandlers.ofString(StandardCharsets.UTF_8);
                HttpResponse httpResponse = ((HttpClient)obj7).send(obj6, bodyHandler);
                if (httpResponse.statusCode() == 200) {
                    Object obj8 = httpResponse.body();
                    return JsonParser.parseString((String)obj8);
                }

                if (httpResponse.statusCode() != 429 && httpResponse.statusCode() < 500) {
                    return null;
                }
            } catch (Throwable $recoveredCaught40305) {
                if ($recoveredCaught40305 instanceof InterruptedException interruptedException2) {
                    Thread.currentThread().interrupt();
                    return null;
                }

                if (!($recoveredCaught40305 instanceof Exception ex)) {
                    throw Exceptions.rethrow($recoveredCaught40305);
                }

                ((Logger)LOGGER).debug("Lyrics request failed: {}", obj3, ex);
            }

            try {
                long obj9 = i + 1;
                Thread.sleep(700L * obj9);
            } catch (Throwable $recoveredCaught42180) {
                if ($recoveredCaught42180 instanceof InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    return null;
                }

                throw Exceptions.rethrow($recoveredCaught42180);
            }
        }

        return null;

    }

    public static Runnable makeReturn473(LyricsService lyricsService, MediaPlaybackService.Track track, String str) {
        return () -> { LyricsService.writeValue580(lyricsService, track, str); };
    }

    public static Comparator<JsonObject> makeReturn474(String str, String str2, long l) {
        return (_p0, _p1) -> LyricsService.readValue919(str, str2, l, (JsonObject)_p0, (JsonObject)_p1);
    }

    public static Comparator<JsonObject> makeReturn475(String str, String str2, long l) {
        return (_p0, _p1) -> LyricsService.readValue921(str, str2, l, (JsonObject)_p0, (JsonObject)_p1);
    }

    public static void writeValue580(LyricsService lyricsService, MediaPlaybackService.Track track, String str) {
        lyricsService.lmb_lines_0(track, str);
    }

    public static int readValue919(String str, String str2, long l, JsonObject jsonObject, JsonObject jsonObject2) {
        return lmb_qq_0(str, str2, l, jsonObject, jsonObject2);
    }

    public static boolean readValue920(LyricsService.Query query) {
        return lmb_queries_0(query);
    }

    public static int readValue921(String str, String str2, long l, JsonObject jsonObject, JsonObject jsonObject2) {
        return lmb_netEase_0(str, str2, l, jsonObject, jsonObject2);
    }

    public static int readValue922(LyricsService.Line line, LyricsService.Line line2) {
        return lmb_parseLrc_0(line, line2);
    }

    static {
        Logger obj = LogUtils.getLogger();
        LOGGER = obj;
        LyricsService lyricsService = new LyricsService();
        INSTANCE = lyricsService;
        java.net.http.HttpClient.Builder builder = HttpClient.newBuilder();
        ProxySelector proxySelector = HttpProxyDiscovery.selector();
        java.net.http.HttpClient.Builder builder2 = builder.proxy(proxySelector);
        Duration duration = Duration.ofSeconds(6L);
        java.net.http.HttpClient.Builder builder3 = builder2.connectTimeout(duration);
        Redirect redirect = Redirect.NORMAL;
        HttpClient httpClient = builder3.followRedirects(redirect).build();
        HTTP_CLIENT = httpClient;
        Pattern pattern = Pattern.compile("\\[(\\d+):(\\d+(?:[.:]\\d+)?)]\\s*(.*)");
        LRC_LINE_PATTERN = pattern;
        Pattern pattern2 = Pattern.compile(
            "\\s*[(\\[【][^)\\]】]*(official|video|audio|lyric|клип|премьера|prod|visuali[sz]er|remaster|hd|hq|4k|mv|live|explicit|текст)[^)\\]】]*[)\\]】]", 2
        );
        TITLE_ANNOTATION_PATTERN = pattern2;
        Pattern pattern3 = Pattern.compile("\\s*[(\\[]?\\s*(feat\\.?|ft\\.?|featuring|при уч\\.?)\\s+[^)\\]]*[)\\]]?", 2);
        FEATURED_ARTIST_PATTERN = pattern3;
        Pattern pattern4 = Pattern.compile(
            ".*[\\u4e00-\\u9fff].*[:：].*|.*：.*|(?i)(lyrics|composed|written|produced|arranged|music|words|mixed|mastered)\\s*(by)?\\s*[:：].*"
        );
        CREDIT_LINE_PATTERN = pattern4;
    }

    public record Line(long time, String text) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public long time() {
            return timeImpl(this);
        }

        public String text() {
            return (String)textImpl(this);
        }

        private static String buildText54(LyricsService.Line line) {
            return RecordSupport.toString(line, LyricsService.Line.class, "time;text", "1:time\n1:text");
        }

        private static int calcNum300(LyricsService.Line line) {
            return RecordSupport.hashCode(line, LyricsService.Line.class, "time;text", "1:time\n1:text");
        }

        private static boolean evalCheck531(LyricsService.Line line, Object obj) {
            return RecordSupport.equals(line, obj, LyricsService.Line.class, "time;text", "1:time\n1:text");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck531((LyricsService.Line)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum300((LyricsService.Line)instance);
        }

        public static Object textImpl(Object instance) {
            return ((LyricsService.Line)instance).text;
        }

        public static long timeImpl(Object instance) {
            return ((LyricsService.Line)instance).time;
        }

        public static Object toStringImpl(Object instance) {
            return buildText54((LyricsService.Line)instance);
        }
    }

    public record Query(String title, String artist) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public String title() {
            return (String)titleImpl(this);
        }

        public String artist() {
            return (String)artistImpl(this);
        }

        private static String buildText32(LyricsService.Query query) {
            return RecordSupport.toString(query, LyricsService.Query.class, "title;artist", "1:title\n1:artist");
        }

        private static int calcNum178(LyricsService.Query query) {
            return RecordSupport.hashCode(query, LyricsService.Query.class, "title;artist", "1:title\n1:artist");
        }

        private static boolean evalCheck523(LyricsService.Query query, Object obj) {
            return RecordSupport.equals(query, obj, LyricsService.Query.class, "title;artist", "1:title\n1:artist");
        }

        public static Object artistImpl(Object instance) {
            return ((LyricsService.Query)instance).artist;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck523((LyricsService.Query)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum178((LyricsService.Query)instance);
        }

        public static Object titleImpl(Object instance) {
            return ((LyricsService.Query)instance).title;
        }

        public static Object toStringImpl(Object instance) {
            return buildText32((LyricsService.Query)instance);
        }
    }

}
