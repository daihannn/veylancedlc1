package ru.veylance.client.api;
import ru.veylance.client.config.ClientPaths;

import com.google.gson.Gson;
import com.mojang.logging.LogUtils;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class SoundCloudWave {
    private static final Logger LOGGER;
    public static final SoundCloudWave INSTANCE;
    private static final int MAX_PLAYED_HISTORY = 300;
    private static final int MAX_QUERY_HISTORY = 40;
    private static final int REFILL_THRESHOLD = 3;
    public static final List ACTIVITIES;
    public static final List MODES;
    private final Path tasteFile = ClientPaths.resolvePath("veylance/soundcloud-wave.json");
    private SoundCloudWave.Taste taste = new SoundCloudWave.Taste();
    private volatile boolean active;
    private volatile boolean building;
    private volatile int activityIndex = -1;
    private volatile int mode;
    private final Set emittedIds = new HashSet();

    private SoundCloudWave() {
        try {
            if (Files.isRegularFile(this.tasteFile)) {
                SoundCloudWave.Taste taste = new Gson().fromJson(Files.readString(this.tasteFile, StandardCharsets.UTF_8), SoundCloudWave.Taste.class);
                if (taste != null) {
                    this.taste = taste;
                }
            }
        } catch (Throwable failure) {
            if (!(failure instanceof Exception ex)) {
                throw Exceptions.rethrow(failure);
            }
        }

        if (this.taste.played == null) {
            this.taste.played = new ArrayList<>();
        }

        if (this.taste.artists == null) {
            this.taste.artists = new HashMap<>();
        }

        if (this.taste.queries == null) {
            this.taste.queries = new ArrayList<>();
        }

        if (this.taste.liked == null) {
            this.taste.liked = new ArrayList<>();
        }

        if (this.taste.disliked == null) {
            this.taste.disliked = new ArrayList<>();
        }

        if (this.taste.dislikedArtists == null) {
            this.taste.dislikedArtists = new HashMap<>();
        }

    }

    public boolean active() {
        return this.active;
    }

    public boolean building() {
        return this.building;
    }

    public int activity() {
        return this.activityIndex;
    }

    public int mode() {
        return this.mode;
    }

    public int historyAndLikesCount() {
        return this.taste.played.size() + this.taste.liked.size();
    }

    public int queryCount() {
        return this.taste.queries.size();
    }

    public synchronized List topArtists(int limit) {
        return this.taste.artists.entrySet().stream().sorted(((Comparator)((_p0, _p1) -> SoundCloudWave.readValue1028((Entry)_p0, (Entry)_p1)))).limit(limit).map(((Function)((_p0) -> (String)((Entry)_p0).getKey()))).toList();
    }

    public synchronized void onPlayed(SoundCloudPlayer.Result track) {
        this.taste.played.remove(track.id());
        this.taste.played.add(track.id());

        while (this.taste.played.size() > 300) {
            this.taste.played.removeFirst();
        }

        if (!track.artist().isBlank()) {
            this.taste.artists.merge(track.artist(), 1, ((BiFunction)((_p0, _p1) -> new Integer(Integer.sum(((Integer)_p0).intValue(), ((Integer)_p1).intValue())))));
        }

        this.save();
    }

    public synchronized void onSearch(String query) {
        this.taste.queries.remove(query);
        this.taste.queries.add(query);

        while (this.taste.queries.size() > 40) {
            this.taste.queries.removeFirst();
        }

        this.save();
    }

    public synchronized void dislike(SoundCloudPlayer.Result track) {
        if (track != null) {
            if (!this.taste.disliked.contains(track.id())) {
                this.taste.disliked.add(track.id());
            }

            this.taste.played.remove(track.id());
            this.taste.liked.remove(track.id());
            if (!track.artist().isBlank()) {
                this.taste.dislikedArtists.merge(track.artist(), 1, ((BiFunction)((_p0, _p1) -> new Integer(Integer.sum(((Integer)_p0).intValue(), ((Integer)_p1).intValue())))));
                this.taste.artists.computeIfPresent(track.artist(), ((BiFunction)((_p0, _p1) -> SoundCloudWave.readValue1029((String)_p0, (Integer)_p1))));
            }

            this.save();
        }
    }

    public synchronized void toggleLike(long trackId) {
        if (!this.taste.liked.remove(trackId)) {
            this.taste.liked.add(trackId);
        }

        this.save();
    }

    private void save() {
        try {
            Files.createDirectories(this.tasteFile.getParent());
            Files.writeString(this.tasteFile, new Gson().toJson(this.taste), StandardCharsets.UTF_8);
        } catch (Throwable failure) {
            if (!(failure instanceof Exception ex)) {
                throw Exceptions.rethrow(failure);
            }

            LOGGER.debug("Wave save failed", ex);
        }

    }

    public void start() {
        SoundCloudPlayer.INSTANCE.leaveFavourites();
        this.active = true;
        this.emittedIds.clear();
        this.build().thenAccept(makeConsumer38(this));
    }

    public void toggleActivity(int index) {
        this.activityIndex = this.activityIndex == index ? -1 : index;
        if (this.active) {
            this.start();
        }
    }

    public void setMode(int mode) {
        this.mode = mode;
        if (this.active) {
            this.start();
        }
    }

    public void stop() {
        this.active = false;
    }

    public void refill(List queue, int index) {
        if (this.active && !this.building && queue.size() - index <= 3) {
            this.build().thenAccept(makeConsumer40(this));
        }
    }

    private CompletableFuture build() {
        this.building = true;
        List list;
        ArrayList list2;
        HashSet set;
        synchronized (this) {
            ArrayList obj2 = new ArrayList<>(this.taste.liked);
            int i = Math.max(0, this.taste.played.size() - 40);
            obj2.addAll(this.taste.played.subList(i, this.taste.played.size()));
            Collections.shuffle(obj2);
            list = obj2.stream().distinct().limit(3L).toList();
            list2 = new ArrayList<>(this.taste.queries);
            int i2 = Math.max(0, this.taste.played.size() - 60);
            set = new HashSet<>(this.taste.played.subList(i2, this.taste.played.size()));
        }

        String obj = this.activityIndex < 0 ? "" : ((SoundCloudWave.Activity)ACTIVITIES.get(this.activityIndex)).query();
        int mode = this.mode;
        HashSet set2 = new HashSet();
        HashSet set4;
        HashSet set3;
        synchronized (this) {
            set3 = new HashSet<>(this.taste.artists.keySet());
            set4 = new HashSet<>(this.taste.disliked);
            this.taste.dislikedArtists.forEach(makeBiConsumer6(set2));
        }

        ArrayList obj3 = new ArrayList();
        if (mode == 2) {
            obj3.add(SoundCloudPlayer.INSTANCE.find(obj.isEmpty() ? "top hits" : obj + " popular"));
            obj3.add(SoundCloudPlayer.INSTANCE.find("русский рэп хиты"));
        } else {
            for (long l : (Iterable<Long>)(Object)(list)) {
                obj3.add(SoundCloudPlayer.INSTANCE.related(l));
            }

            if (!obj.isEmpty()) {
                obj3.add(SoundCloudPlayer.INSTANCE.find(obj + (mode == 0 ? " " + this.randomPreferredArtist() : "")));
            }

            if (list.isEmpty()) {
                String obj4 = !list2.isEmpty() ? (String)list2.get(ThreadLocalRandom.current().nextInt(list2.size())) : (obj.isEmpty() ? "русский рэп" : obj);
                obj3.add(SoundCloudPlayer.INSTANCE.find(obj4));
            }
        }

        return CompletableFuture.allOf((CompletableFuture<?>[])obj3.toArray((java.util.function.IntFunction<CompletableFuture<?>[]>)((IntFunction)((_p0) -> SoundCloudWave.readValue1030(_p0))))).handle(makeBiFunction2(this, obj3, set, set4, set2, mode, set3));
    }

    private synchronized String randomPreferredArtist() {
        List obj = this.topArtists(5);
        return obj.isEmpty() ? "" : (String)obj.get(ThreadLocalRandom.current().nextInt(obj.size()));
    }

    private List lmb_build_2(List list, Set set, Set set2, Set set3, int i, Set set4, Void val, Throwable err) {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        ArrayList list2 = new ArrayList();
        Iterator it = list.iterator();

        while (it.hasNext()) {
            List now = (List)(((CompletableFuture)it.next()).getNow(List.of()));
            if (now != null) {
                list2.add(new ArrayList(now));
            }
        }

        for (int i2 = 0; i2 < 30; i2++) {
            for (List list3 : (Iterable<List>)(Object)(list2)) {
                if (i2 < list3.size()) {
                    linkedHashSet.add((SoundCloudPlayer.Result)list3.get(i2));
                }
            }
        }

        ArrayList obj = new ArrayList();
        HashSet set5 = new HashSet();

        for (SoundCloudPlayer.Result result : (Iterable<SoundCloudPlayer.Result>)(Object)(linkedHashSet)) {
            if (!set.contains(result.id())
                && !this.emittedIds.contains(result.id())
                && set5.add(result.id())
                && !set2.contains(result.id())
                && !set3.contains(result.artist())
                && (i != 1 || !set4.contains(result.artist()))) {
                obj.add(result);
            }
        }

        Collections.shuffle(obj);
        List list4 = obj.subList(0, Math.min(20, obj.size()));

        for (SoundCloudPlayer.Result result2 : (Iterable<SoundCloudPlayer.Result>)(Object)(list4)) {
            this.emittedIds.add(result2.id());
        }

        this.building = false;
        return List.copyOf(list4);
    }

    private static CompletableFuture[] lmb_build_1(int i) {
        return new CompletableFuture[i];
    }

    private static void lmb_build_0(Set set, String str, Integer i) {
        if (i >= 2) {
            set.add(str);
        }
    }

    private void lmb_refill_0(List list) {
        Minecraft.getInstance().execute(makeRunnable308(this, list));
    }

    private void lmb_refill_1(List list) {
        if (this.active && !list.isEmpty()) {
            SoundCloudPlayer.INSTANCE.extendQueue(list);
        }
    }

    private void lmb_start_0(List list) {
        Minecraft.getInstance().execute(makeRunnable309(this, list));
    }

    private void lmb_start_1(List list) {
        if (this.active) {
            if (list.isEmpty()) {
                this.active = false;
            } else {
                SoundCloudPlayer.INSTANCE.playWave(list);
            }
        }
    }

    private static Integer lmb_dislike_0(String str, Integer i) {
        return i > 2 ? i - 2 : null;
    }

    private static int lmb_topArtists_0(Entry entry, Entry entry2) {
        return (Integer)entry2.getValue() - (Integer)entry.getValue();
    }

    public static Consumer<List> makeConsumer38(SoundCloudWave soundCloudWave) {
        return (_p0) -> { SoundCloudWave.writeValue658(soundCloudWave, (List)_p0); };
    }

    public static Consumer<List> makeConsumer40(SoundCloudWave soundCloudWave) {
        return (_p0) -> { SoundCloudWave.writeValue659(soundCloudWave, (List)_p0); };
    }

    public static BiConsumer<String, Integer> makeBiConsumer6(Set set) {
        return (_p0, _p1) -> { SoundCloudWave.writeValue660(set, (String)_p0, (Integer)_p1); };
    }

    public static BiFunction<Void, Throwable, List> makeBiFunction2(SoundCloudWave soundCloudWave, List list, Set set, Set set2, Set set3, int i, Set set4) {
        return (_p0, _p1) -> {
            return SoundCloudWave.readValue1031(
            soundCloudWave, list, set, set2, set3, i, set4, (Void)_p0, (Throwable)_p1
            );
        };
    }

    public static Runnable makeRunnable308(SoundCloudWave soundCloudWave, List list) {
        return () -> { SoundCloudWave.writeValue661(soundCloudWave, list); };
    }

    public static Runnable makeRunnable309(SoundCloudWave soundCloudWave, List list) {
        return () -> { SoundCloudWave.writeValue662(soundCloudWave, list); };
    }

    public static int readValue1028(Entry entry, Entry entry2) {
        return lmb_topArtists_0(entry, entry2);
    }

    public static Integer readValue1029(String str, Integer i) {
        return lmb_dislike_0(str, i);
    }

    public static void writeValue658(SoundCloudWave soundCloudWave, List list) {
        soundCloudWave.lmb_start_0(list);
    }

    public static void writeValue659(SoundCloudWave soundCloudWave, List list) {
        soundCloudWave.lmb_refill_0(list);
    }

    public static void writeValue660(Set set, String str, Integer i) {
        lmb_build_0(set, str, i);
    }

    public static CompletableFuture[] readValue1030(int i) {
        return lmb_build_1(i);
    }

    public static List readValue1031(SoundCloudWave soundCloudWave, List list, Set set, Set set2, Set set3, int i, Set set4, Void val, Throwable err) {
        return soundCloudWave.lmb_build_2(list, set, set2, set3, i, set4, val, err);
    }

    public static void writeValue661(SoundCloudWave soundCloudWave, List list) {
        soundCloudWave.lmb_refill_1(list);
    }

    public static void writeValue662(SoundCloudWave soundCloudWave, List list) {
        soundCloudWave.lmb_start_1(list);
    }

    static {
        Logger logger = LogUtils.getLogger();
        LOGGER = logger;
        SoundCloudWave instance = new SoundCloudWave();
        INSTANCE = instance;
        SoundCloudWave.Activity activity = new SoundCloudWave.Activity("PvP", "phonk");
        SoundCloudWave.Activity activity2 = new SoundCloudWave.Activity("Стройка", "lofi chill");
        SoundCloudWave.Activity activity3 = new SoundCloudWave.Activity("AFK", "ambient");
        List activities = List.of(activity, activity2, activity3);
        ACTIVITIES = activities;
        List modes = List.of("Любимое", "Незнакомое", "Популярное");
        MODES = modes;
    }

    public record Activity(String name, String query) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, SoundCloudWave.Activity.class, "name;query", "1:name\n1:query");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, SoundCloudWave.Activity.class, "name;query", "1:name\n1:query");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, SoundCloudWave.Activity.class, "name;query", "1:name\n1:query");
        }
    }

    public static final class Taste {
        public List<Long> played = new ArrayList<>();
        public Map<String, Integer> artists = new HashMap<>();
        public List<String> queries = new ArrayList<>();
        public List<Long> liked = new ArrayList<>();
        public List<Long> disliked = new ArrayList<>();
        public Map<String, Integer> dislikedArtists = new HashMap<>();
    }
}
