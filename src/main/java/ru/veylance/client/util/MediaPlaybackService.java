package ru.veylance.client.util;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.api.SoundCloudPlayer;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.lang.reflect.Array;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

public final class MediaPlaybackService {
    private static final Logger LOGGER;
    public static final MediaPlaybackService INSTANCE;
    private static final Identifier COVER_TEXTURE_ID;
    private volatile MediaPlaybackService.Track currentTrack;
    private volatile long seekHoldUntilNanos;
    private volatile NativeImage pendingCoverImage;
    private volatile boolean coverDirty;
    private Identifier coverTexture;
    public volatile byte[] coverBytes;
    public volatile String coverKey = "";
    private int coverRevision;
    private Process bridgeProcess;
    private BufferedWriter commandWriter;
    private long retryAtNanos;
    private boolean shutdownHookRegistered;
    private volatile boolean soundCloudCoverActive;
    private volatile String label308;
    private volatile boolean shuffleEnabled;
    private volatile int repeatMode;
    private volatile String application = "";

    private MediaPlaybackService() {
    }

    public MediaPlaybackService.Track track() {
        this.uploadCover();
        if (SoundCloudPlayer.INSTANCE.active()) {
            return SoundCloudPlayer.INSTANCE.track();
        }

        this.ensureRunning();
        if (this.soundCloudCoverActive) {
            this.soundCloudCoverActive = false;
            this.coverDirty = true;
            this.label308 = null;
        }

        return this.currentTrack;
    }

    public MediaPlaybackService.Track peekTrack() {
        return SoundCloudPlayer.INSTANCE.active() ? SoundCloudPlayer.INSTANCE.track() : this.currentTrack;
    }

    public void acceptSoundCloudCover(byte[] bytes, String trackKey) {
        this.soundCloudCoverActive = true;
        if (bytes == null) {
            this.coverDirty = true;
        } else {
            try {
                NativeImage obj = MusicArtworkCache.decodeImage(bytes);
                this.coverBytes = bytes;
                this.coverKey = trackKey;
                NativeImage nativeImage = this.pendingCoverImage;
                this.pendingCoverImage = obj;
                if (nativeImage != null) {
                    nativeImage.close();
                }
            } catch (Throwable $recoveredCaught2404) {
                if (!($recoveredCaught2404 instanceof Exception ex)) {
                    throw Exceptions.rethrow($recoveredCaught2404);
                }

                LOGGER.debug("Unreadable SoundCloud cover", ex);
            }
        }

    }

    public Identifier cover() {
        SoundCloudPlayer.Result obj = SoundCloudPlayer.INSTANCE.current();
        return obj != null ? MusicArtworkCache.get(obj.artwork()) : this.coverTexture;
    }

    public void toggle() {
        if (SoundCloudPlayer.INSTANCE.active()) {
            SoundCloudPlayer.INSTANCE.toggle();
        } else {
            this.send("toggle");
        }
    }

    public void next() {
        if (SoundCloudPlayer.INSTANCE.active()) {
            SoundCloudPlayer.INSTANCE.next();
        } else {
            this.send("next");
        }
    }

    public void previous() {
        if (SoundCloudPlayer.INSTANCE.active()) {
            SoundCloudPlayer.INSTANCE.previous();
        } else {
            this.send("previous");
        }
    }

    public void shuffle() {
        if (SoundCloudPlayer.INSTANCE.active()) {
            SoundCloudPlayer.INSTANCE.toggleShuffle();
        } else {
            this.send("shuffle");
        }
    }

    public void repeat() {
        if (SoundCloudPlayer.INSTANCE.active()) {
            SoundCloudPlayer.INSTANCE.cycleRepeatMode();
        } else {
            this.send("repeat");
        }
    }

    public boolean shuffleEnabled() {
        return SoundCloudPlayer.INSTANCE.active() ? SoundCloudPlayer.INSTANCE.shuffle() : this.shuffleEnabled;
    }

    public int repeatMode() {
        return SoundCloudPlayer.INSTANCE.active() ? SoundCloudPlayer.INSTANCE.repeatMode() : this.repeatMode;
    }

    public String app() {
        return SoundCloudPlayer.INSTANCE.active() ? "SoundCloud" : this.application;
    }

    public void seek(long positionMillis) {
        if (SoundCloudPlayer.INSTANCE.active()) {
            SoundCloudPlayer.INSTANCE.process143(positionMillis);
        } else {
            MediaPlaybackService.Track obj = this.currentTrack;
            if (obj != null) {
                long obj2 = Math.max(0L, obj.duration() > 0L ? Math.min(obj.duration(), positionMillis) : positionMillis);
                this.currentTrack = new MediaPlaybackService.Track(
                    obj.title(), obj.artist(), obj.album(), obj.playing(), obj2, obj.duration(), System.nanoTime()
                );
                this.seekHoldUntilNanos = System.nanoTime() + 1200000000L;
                this.send("seek " + obj2);
            }
        }
    }

    private synchronized void send(String command) {
        if (this.commandWriter != null) {
            try {
                this.commandWriter.write(command);
                this.commandWriter.newLine();
                this.commandWriter.flush();
            } catch (Throwable $recoveredCaught4572) {
                if (!($recoveredCaught4572 instanceof Exception ex)) {
                    throw Exceptions.rethrow($recoveredCaught4572);
                }

                LOGGER.debug("Media command failed", ex);
            }
        }

    }

    private synchronized void ensureRunning() {
        if (this.bridgeProcess == null || !this.bridgeProcess.isAlive()) {
            long obj = System.nanoTime();
            if (obj >= this.retryAtNanos) {
                this.retryAtNanos = obj + 10000000000L;
                this.currentTrack = null;
                if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
                    try {
                        Path obj2 = Files.createTempFile("np-", ".ps1");
                        obj2.toFile().deleteOnExit();

                        try (InputStream inputStream = MediaPlaybackService.class.getResourceAsStream("/assets/veylance/media/now_playing.ps1")) {
                            if (inputStream == null) {
                                return;
                            }

                            Files.copy(inputStream, obj2, StandardCopyOption.REPLACE_EXISTING);
                        }

                        this.bridgeProcess = new ProcessBuilder(
                                "powershell.exe", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass", "-File", obj2.toString()
                            )
                            .redirectErrorStream(false)
                            .start();
                        this.commandWriter = new BufferedWriter(new OutputStreamWriter(this.bridgeProcess.getOutputStream(), StandardCharsets.UTF_8));
                        Process process = this.bridgeProcess;
                        Thread thread = new Thread(makeRunnable(this, process), "Veylance media bridge");
                        thread.setDaemon(true);
                        thread.start();
                        Thread thread2 = new Thread(makeRunnable2(process), "Veylance media bridge errors");
                        thread2.setDaemon(true);
                        thread2.start();
                        if (!this.shutdownHookRegistered) {
                            this.shutdownHookRegistered = true;
                            Runtime.getRuntime().addShutdownHook(new Thread(makeRunnable3(this)));
                        }

                        return;
                    } catch (Throwable $recoveredCaught5123) {
                        if (!($recoveredCaught5123 instanceof Exception ex)) {
                            throw Exceptions.rethrow($recoveredCaught5123);
                        }

                        LOGGER.warn("Unable to start the media bridge", ex);
                        this.bridgeProcess = null;
                    }
                }
            }
        }

    }

    private void readBridgeOutput(Process process) {
        String obj;
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            while ((obj = bufferedReader.readLine()) != null) {
                String obj2 = obj.strip();
                if (obj2.startsWith("{")) {
                    try {
                        this.accept(JsonParser.parseString(obj2).getAsJsonObject());
                    } catch (RuntimeException runtimeException) {
                        LOGGER.debug("Bad media line {}", obj2, runtimeException);
                    }
                }
            }
        } catch (Throwable $recoveredCaught6781) {
            if (!($recoveredCaught6781 instanceof Exception ex)) {
                throw Exceptions.rethrow($recoveredCaught6781);
            }

            LOGGER.debug("Media bridge closed", ex);
        }

        this.currentTrack = null;

    }

    private void accept(JsonObject message) {
        if (message.has("active") && message.get("active").getAsBoolean()) {
            String obj = jsonString(message, "title");
            String str = jsonString(message, "artist");
            this.shuffleEnabled = message.has("shuffle") && !message.get("shuffle").isJsonNull() && message.get("shuffle").getAsBoolean();
            this.repeatMode = message.has("repeat") && !message.get("repeat").isJsonNull() ? message.get("repeat").getAsInt() : 0;
            this.application = jsonString(message, "app");
            if (obj.isBlank()) {
                this.currentTrack = null;
            } else {
                MediaPlaybackService.Track obj2 = this.currentTrack;
                MediaPlaybackService.Track track = new MediaPlaybackService.Track(
                    obj,
                    str,
                    jsonString(message, "album"),
                    message.has("playing") && message.get("playing").getAsBoolean(),
                    message.has("position") ? message.get("position").getAsLong() : 0L,
                    message.has("duration") ? message.get("duration").getAsLong() : 0L,
                    System.nanoTime()
                );
                if (obj2 == null || !obj2.key().equals(track.key())) {
                    this.coverDirty = true;
                } else if (System.nanoTime() < this.seekHoldUntilNanos) {
                    track = new MediaPlaybackService.Track(
                        track.title(), track.artist(), track.album(), track.playing(), obj2.positionNow(), track.duration(), System.nanoTime()
                    );
                }

                String obj3 = jsonString(message, "cover");
                if (!obj3.isEmpty() && !SoundCloudPlayer.INSTANCE.active()) {
                    try {
                        byte[] obj4 = Base64.getDecoder().decode(obj3);
                        this.coverBytes = obj4;
                        this.coverKey = track.key();
                        NativeImage nativeImage = MusicArtworkCache.decodeImage(obj4);
                        NativeImage nativeImage2 = this.pendingCoverImage;
                        this.pendingCoverImage = nativeImage;
                        if (nativeImage2 != null) {
                            nativeImage2.close();
                        }
                    } catch (Throwable $recoveredCaught8824) {
                        if (!($recoveredCaught8824 instanceof Exception ex)) {
                            throw Exceptions.rethrow($recoveredCaught8824);
                        }

                        LOGGER.debug("Unreadable cover", ex);
                    }
                }

                this.currentTrack = track;
            }
        } else {
            this.currentTrack = null;
            this.coverDirty = true;
        }

    }

    private void uploadCover() {
        TextureManager obj = Minecraft.getInstance().getTextureManager();
        if (this.coverDirty && this.pendingCoverImage == null && this.coverTexture != null) {
            this.coverDirty = false;
            obj.release(this.coverTexture);
            this.coverTexture = null;
        }

        NativeImage obj2 = this.pendingCoverImage;
        if (obj2 != null) {
            this.pendingCoverImage = null;
            this.coverDirty = false;
            if (this.coverTexture != null) {
                obj.release(this.coverTexture);
            }

            this.coverTexture = COVER_TEXTURE_ID.withSuffix("_" + ++this.coverRevision);
            obj.register(this.coverTexture, new DynamicTexture(((Supplier)(() -> MediaPlaybackService.readValue199())), obj2));
        }
    }

    private static String jsonString(JsonObject object, String key) {
        return object.has(key) && !object.get(key).isJsonNull() ? object.get(key).getAsString() : "";
    }

    private static String lmb_uploadCover_0() {
        return "Veylance media cover";
    }

    private void lmb_ensureRunning_2() {
        Process obj = this.bridgeProcess;
        if (obj != null) {
            obj.destroy();
        }
    }

    private static void lmb_ensureRunning_1(Process process) {
        try {
            process.getErrorStream().transferTo(MediaPlaybackService.OutputStreamDiscard.INSTANCE);
        } catch (Throwable $recoveredCaught10584) {
            if (!($recoveredCaught10584 instanceof Exception ex)) {
                throw Exceptions.rethrow($recoveredCaught10584);
            }
        }

    }

    private void lmb_ensureRunning_0(Process process) {
        this.readBridgeOutput(process);
    }

    public static Runnable makeRunnable(MediaPlaybackService mediaPlaybackService, Process process) {
        return () -> { MediaPlaybackService.writeValue132(mediaPlaybackService, process); };
    }

    public static Runnable makeRunnable2(Process process) {
        return () -> { MediaPlaybackService.writeValue133(process); };
    }

    public static Runnable makeRunnable3(MediaPlaybackService mediaPlaybackService) {
        return () -> { MediaPlaybackService.writeValue134(mediaPlaybackService); };
    }

    public static void writeValue132(MediaPlaybackService mediaPlaybackService, Process process) {
        mediaPlaybackService.lmb_ensureRunning_0(process);
    }

    public static void writeValue133(Process process) {
        lmb_ensureRunning_1(process);
    }

    public static void writeValue134(MediaPlaybackService mediaPlaybackService) {
        mediaPlaybackService.lmb_ensureRunning_2();
    }

    public static String readValue199() {
        return lmb_uploadCover_0();
    }

    static {
        Logger obj = LogUtils.getLogger();
        LOGGER = obj;
        MediaPlaybackService mediaPlaybackService = new MediaPlaybackService();
        INSTANCE = mediaPlaybackService;
        Identifier id = Identifier.fromNamespaceAndPath("veylance", "hud/media_cover");
        COVER_TEXTURE_ID = id;
    }

    public static final class OutputStreamDiscard extends OutputStream {
        public static final MediaPlaybackService.OutputStreamDiscard INSTANCE;

        private OutputStreamDiscard() {
        }

        @Override
        public void write(int i) {
        }

        @Override
        public void write(byte[] bytes, int i, int i2) {
        }

        static {
            MediaPlaybackService.OutputStreamDiscard obj = new MediaPlaybackService.OutputStreamDiscard();
            INSTANCE = obj;
        }
    }

    public record Track(String title, String artist, String album, boolean playing, long position, long duration, long received) {
        public long positionNow() {
            long obj = this.position + (this.playing ? (System.nanoTime() - this.received) / 1000000L : 0L);
            return this.duration > 0L ? Math.min(this.duration, Math.max(0L, obj)) : Math.max(0L, obj);
        }

        public String key() {
            return this.title + "\u0000" + this.artist;
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                MediaPlaybackService.Track.class,
                "title;artist;album;playing;position;duration;received",
                "1:title\n1:artist\n1:album\n1:playing\n1:position\n1:duration\n1:received"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                MediaPlaybackService.Track.class,
                "title;artist;album;playing;position;duration;received",
                "1:title\n1:artist\n1:album\n1:playing\n1:position\n1:duration\n1:received"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                MediaPlaybackService.Track.class,
                "title;artist;album;playing;position;duration;received",
                "1:title\n1:artist\n1:album\n1:playing\n1:position\n1:duration\n1:received"
            );
        }

        public static Object resolveObject365(Object obj) {
            Object obj2 = obj;
            Object obj3 = LyricsService.queriesImpl(obj);
            int i = Long.compare(((MediaPlaybackService.Track)obj).duration(), 0L);
            long l;
            if (i > 0) {
                l = Math.round(((MediaPlaybackService.Track)obj).duration() / 1000.0);
            } else {
                l = 0L;
            }

            for (Object obj4 : (List)obj3) {
                LyricsService.Query obj5 = (LyricsService.Query)obj4;
                Object obj6 = LyricsService.resolveObject610(LyricsService.Query.titleImpl(obj5));
                Object obj7 = LyricsService.resolveObject610(LyricsService.Query.artistImpl(obj5));
                int i2 = Long.compare(l, 0L);
                String str;
                if (i2 > 0) {
                    str = ("&duration=" + l);
                } else {
                    str = "";
                }

                String obj8 = ("https://lrclib.net/api/get?track_name=" + obj6 + "&artist_name=" + obj7 + str);
                if (!((String)LyricsService.Query.artistImpl(obj5)).isBlank()) {
                    Object obj9 = resolveObject15(LyricsService.resolveObject710(obj8));
                    if (!((List)obj9).isEmpty()) {
                        return obj9;
                    }
                }

                Object obj10 = LyricsService.resolveObject610(LyricsService.Query.titleImpl(obj5));
                boolean flag = ((String)LyricsService.Query.artistImpl(obj5)).isBlank();
                String str2;
                if (flag) {
                    str2 = "";
                } else {
                    Object obj11 = LyricsService.resolveObject610(LyricsService.Query.artistImpl(obj5));
                    str2 = ("&artist_name=" + obj11);
                }

                Object obj12 = resolveObject15(
                    resolveObject641(
                        LyricsService.resolveObject710(("https://lrclib.net/api/search?track_name=" + obj10 + str2)), l
                    )
                );
                if (!((List)obj12).isEmpty()) {
                    return obj12;
                }

                Object obj13 = LyricsService.resolveObject442(obj5, l);
                if (!((List)obj13).isEmpty()) {
                    return obj13;
                }

                Object obj14 = LyricsService.resolveObject527(obj5, l);
                if (!((List)obj14).isEmpty()) {
                    return obj14;
                }

                Object obj15 = LyricsService.resolveObject345(obj5, l);
                boolean flag2 = ((List)obj15).isEmpty();
                if (!flag2) {
                    return obj15;
                }
            }

            for (Object obj16 : (List)obj3) {
                LyricsService.Query obj17 = (LyricsService.Query)obj16;
                Object obj18 = LyricsService.Query.artistImpl(obj17);
                Object obj19 = LyricsService.Query.titleImpl(obj17);
                Object obj20 = LyricsService.resolveObject610((obj18 + " " + obj19).strip());
                Object obj21 = resolveObject641(LyricsService.resolveObject710(("https://lrclib.net/api/search?q=" + obj20)), l);
                Object obj22 = resolveObject15(obj21);
                if (!((List)obj22).isEmpty()) {
                    return obj22;
                }

                long obj23 = ((MediaPlaybackService.Track)obj2).duration();
                Object obj24 = resolveObject743(obj21, obj23);
                boolean flag3 = ((List)obj24).isEmpty();
                if (!flag3) {
                    return obj24;
                }
            }

            for (Object obj25 : (List)obj3) {
                LyricsService.Query obj26 = (LyricsService.Query)obj25;
                if (!((String)LyricsService.Query.artistImpl(obj26)).isBlank()) {
                    Object obj27 = resolveObject234(LyricsService.Query.artistImpl(obj26));
                    Object obj28 = resolveObject234(LyricsService.Query.titleImpl(obj26));
                    Object obj29 = LyricsService.resolveObject710(("https://api.lyrics.ovh/v1/" + obj27 + "/" + obj28));
                    if (obj29 != null && ((JsonElement)obj29).isJsonObject() && ((JsonElement)obj29).getAsJsonObject().has("lyrics")) {
                        String obj30 = ((JsonElement)obj29).getAsJsonObject().get("lyrics").getAsString();
                        long l2 = ((MediaPlaybackService.Track)obj2).duration();
                        Object obj31 = resolveObject371(obj30, l2);
                        if (!((List)obj31).isEmpty()) {
                            return obj31;
                        }
                    }
                }
            }

            return List.of();
        }

        public static Object resolveObject691(Object obj) {
            Object obj2 = LyricsService.resolveObject547(((MediaPlaybackService.Track)obj).title());
            Object obj3 = LyricsService.resolveObject547(((MediaPlaybackService.Track)obj).artist());
            String str = Integer.toHexString((obj2 + "|" + obj3).hashCode());
            String str2 = ("veylance/lyrics/" + str + ".lrc");
            String[] strings = new String[0];
            return ClientPaths.resolvePath(str2, strings);
        }

        public static Object resolveObject15(Object obj) {
            if (obj != null && ((JsonElement)obj).isJsonObject()) {
                JsonObject obj2 = ((JsonElement)obj).getAsJsonObject();
                return obj2.has("syncedLyrics") && !obj2.get("syncedLyrics").isJsonNull()
                    ? LyricsService.resolveObject173(obj2.get("syncedLyrics").getAsString())
                    : List.of();
            } else {
                return List.of();
            }
        }

        public static Object resolveObject234(Object obj) {
            return ((String)LyricsService.resolveObject610(obj)).replace("+", "%20");
        }

        public static Object resolveObject371(Object obj, long l) {
            if (Long.compare(l, 0L) <= 0) {
                return List.of();
            }

            ArrayList obj2 = new ArrayList();
            String[] strings = ((String)obj).replace("\r", "").split("\n");
            int i = Array.getLength(strings);

            for (int i2 = 0; i2 < i; i2++) {
                Object obj3 = strings[i2];
                if (!((String)obj3).isBlank()) {
                    String obj4 = ((String)obj3).strip();
                    obj2.add(obj4);
                }
            }

            if (obj2.size() < 3) {
                return List.of();
            }

            long obj5 = l / 10L;
            long l2 = Math.min(10000L, obj5);
            long l3 = l - l2;
            long l4 = l / 10L;
            long l5 = Math.min(10000L, l4);
            long l6 = l3 - l5;
            long l7 = Math.max(1L, l6);
            ArrayList list = new ArrayList();
            int i3 = 0;

            while (true) {
                int obj6 = obj2.size();
                if (i3 >= obj6) {
                    return List.copyOf(list);
                }

                long obj7 = i3;
                long l8 = l7 * obj7;
                long l9 = obj2.size();
                long l10 = l8 / l9;
                long l11 = l2 + l10;
                Object obj8 = obj2.get(i3);
                String str = (String)obj8;
                LyricsService.Line line = new LyricsService.Line(l11, str);
                list.add(line);
                i3++;
            }

        }

        public static Object resolveObject641(Object obj, long l) {
            long obj2 = l;
            if (obj != null && ((JsonElement)obj).isJsonArray()) {
                JsonElement obj3 = null;
                double d = Double.MAX_VALUE;

                for (Object obj4 : ((JsonElement)obj).getAsJsonArray()) {
                    JsonElement obj5 = (JsonElement)obj4;
                    JsonObject jsonObject = obj5.getAsJsonObject();
                    boolean flag;
                    if (jsonObject.has("syncedLyrics") && !jsonObject.get("syncedLyrics").isJsonNull()) {
                        flag = true;
                    } else {
                        flag = false;
                    }

                    boolean obj6;
                    if (jsonObject.has("plainLyrics") && !jsonObject.get("plainLyrics").isJsonNull()) {
                        obj6 = true;
                    } else {
                        obj6 = false;
                    }

                    if (flag || obj6) {
                        double obj8;
                        if (Long.compare(obj2, 0L) > 0 && jsonObject.has("duration") && !jsonObject.get("duration").isJsonNull()) {
                            double obj7 = jsonObject.get("duration").getAsDouble();
                            double d2 = obj2;
                            obj8 = Math.abs(obj7 - d2);
                        } else {
                            obj8 = 0.0;
                        }

                        if (Long.compare(obj2, 0L) > 0) {
                            int obj9 = obj8 != 15.0 ? (!Double.isNaN(obj8) && !Double.isNaN(15.0) ? Double.compare(obj8, 15.0) : -1) : 0;
                            if (obj9 > 0) {
                                continue;
                            }
                        }

                        short obj10;
                        if (flag) {
                            obj10 = 0;
                        } else {
                            obj10 = 1000;
                        }

                        double obj11 = obj10;
                        double d3 = obj8 + obj11;
                        int i = d3 != d ? (!Double.isNaN(d3) && !Double.isNaN(d) ? Double.compare(d3, d) : 1) : 0;
                        if (i < 0) {
                            d = d3;
                            obj3 = obj5;
                        }
                    }
                }

                return obj3;
            } else {
                return obj;
            }
        }

        public static Object resolveObject743(Object obj, long l) {
            if (obj != null && ((JsonElement)obj).isJsonObject() && Long.compare(l, 0L) > 0) {
                JsonObject obj2 = ((JsonElement)obj).getAsJsonObject();
                return obj2.has("plainLyrics") && !obj2.get("plainLyrics").isJsonNull()
                    ? resolveObject371(obj2.get("plainLyrics").getAsString(), l)
                    : List.of();
            } else {
                return List.of();
            }
        }
    }
}
