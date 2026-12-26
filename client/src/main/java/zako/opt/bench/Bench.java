package zako.opt.bench;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.function.Supplier;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;
import zako.opt.Blocked;
import zako.opt.ConfirmPanel;
import zako.opt.ZakoOptConfig;
import zako.opt.ZakoOptions;
import zako.opt.feature.Feature;
import zako.opt.feature.Features;
import zako.opt.update.UpdateUi;

public final class Bench {
    @Generated
    private static final Logger log = LoggerFactory.getLogger("zakoopt");
    private static final String WORLD = "zakoopt-benchmark";
    private static final int SETTLE_MS = 500;
    private static final int SEGMENT_MS = 1500;
    private static final double MIN_GAIN = 0.03;
    private static final long[] FRAME_NS = new long[65536];
    private static final long[] RECENT = new long[65536];
    private static volatile int frames;
    private static long lastFrame;
    private static volatile boolean running;
    private static volatile boolean joined;
    private static volatile boolean cancelled;
    private static volatile Bench.Status status = new Bench.Status(Component.empty(), Component.empty(), 0);

    public static boolean running() {
        return running;
    }

    public static Bench.Status status() {
        return status;
    }

    public static void cancel() {
        cancelled = true;
    }

    public static void frame(long now) {
        if (running) {
            Idle.keepAwake();
        }

        if ((running || ProgressScreen.open()) && lastFrame != 0L) {
            FRAME_NS[frames & FRAME_NS.length - 1] = now - lastFrame;
            frames++;
            MemoryGraph.frame(now);
        }

        lastFrame = now;
    }

    public static void resetFrames() {
        frames = 0;
    }

    public static void confirm(Screen parent) {
        ask(parent, "zakoopt.bench.title", "zakoopt.bench.intro", "zakoopt.bench.start", "gui.cancel");
    }

    public static void welcome(Screen parent) {
        ask(parent, "zakoopt.welcome.title", "zakoopt.welcome", "zakoopt.welcome.start", "zakoopt.welcome.later");
    }

    private static void ask(Screen parent, String title, String body, String yes, String no) {
        UpdateUi.setScreen(
            new ConfirmPanel(
                makeBooleanConsumer2(parent),
                Component.translatable(title),
                Component.translatable(body),
                Component.translatable(yes),
                Component.translatable(no)
            )
        );
    }

    public static void compare(Screen parent) {
        start(parent, true);
    }

    private static void start(Screen parent, boolean compareOnly) {
        running = true;
        joined = false;
        cancelled = false;
        status = new Bench.Status(Component.empty(), Component.empty(), 0);
        MemoryGraph.reset();
        Minecraft mc = Minecraft.getInstance();
        boolean pause = mc.options.pauseOnLostFocus;
        mc.options.pauseOnLostFocus = false;
        Map<String, Object> saved = Features.snapshot();
        boolean wasEnabled = ZakoOptConfig.enabled;
        Thread thread = new Thread(makeRunnable166(mc, parent, saved, compareOnly, pause, wasEnabled), "ZakoOpt benchmark");
        thread.setDaemon(true);
        thread.start();
    }

    private static Bench.Result run(Minecraft mc, Screen parent, Map<String, Object> saved, boolean compareOnly) {
        main(mc, makeSupplier16(mc, parent));
        long deadline = System.currentTimeMillis() + 120000L;

        while (mc.player == null || mc.getSingleplayerServer() == null) {
            if (System.currentTimeMillis() > deadline) {
                throw new IllegalStateException("benchmark world did not load");
            }

            sleep(200L);
        }

        joined = true;
        main(mc, makeSupplier17(mc));
        List<Bench.Test> tests = Features.all()
            .stream()
            .filter(((Predicate)((_p0) -> Bench.lmb_run_3((Feature)_p0))))
            .sorted(Comparator.comparing(((Function)((_p0) -> Bench.lmb_run_4((Feature)_p0)))))
            .map(((Function)((_p0) -> Bench.lmb_run_5((Feature)_p0))))
            .toList();
        if (!compareOnly) {
            main(mc, ((Supplier)(() -> Bench.lmb_run_6())));
        }

        Scene.View o = Scene.OVERVIEW;
        server(mc, tp(o));
        sleep(3000L);
        List<String> setup = new ArrayList<>(Scene.base());
        setup.addAll(tp(o));
        server(mc, setup);
        sleep(2000L);
        settle(mc);
        double base = fps(mc, 3000);
        double target = Math.max(Math.min(base / 2.0, 144.0), 30.0);
        log.info("Benchmark: empty scene {} fps, target {}", Math.round(base), Math.round(target));
        double t0 = 1000.0 / base;
        double targetMs = 1000.0 / target;
        int level = 0;
        int next = 2;
        int step = 0;

        while (true) {
            progress(
                Component.translatable("zakoopt.bench.ramp", ++step),
                Component.translatable("zakoopt.bench.target", Math.round(target)),
                step * 10 / (step + 1)
            );
            List<String> add = new ArrayList<>();

            for (int lv = level; lv < next; lv++) {
                add.addAll(Scene.level(lv));
            }

            server(mc, add);
            level = next;
            sleep(1000L);
            double fps = fps(mc, 2000);
            log.info("Benchmark: level {} {} fps", next, Math.round(fps));
            double t = 1000.0 / fps;
            if (t >= targetMs * 0.85 || next == 60) {
                progress(status.stage(), status.percent());
                if (compareOnly) {
                    server(mc, tp(o));
                    compare(mc);
                    return null;
                }

                Map<String, Double> gains = new LinkedHashMap<>();
                Map<String, Object> picks = new LinkedHashMap<>();
                String view = null;

                for (int i = 0; i < tests.size(); i++) {
                    Bench.Test test = tests.get(i);
                    ZakoOptions.Toggle toggle = toggle(test.key());
                    if (!test.key().equals("ring_zero_copy") || Features.IMMEDIATE_RING.value) {
                        if (!test.view().equals(view)) {
                            view = test.view();
                            Scene.View v = Scene.views().stream().filter(makePredicate41(test)).findFirst().orElseThrow();
                            server(mc, tp(v));
                            sleep(2000L);
                            server(mc, tp(v));
                            if (v.key().equals("terrain")) {
                                settle(mc);
                            }
                            List<String> pick = switch (view) {
                                case "crowd" -> Scene.MANNEQUIN ? List.of("entity_lod_distance", "player_lod_distance") : List.of("entity_lod_distance");
                                case "items" -> List.of("item_single_copy");
                                case "blocks" -> List.of("spawner_cull", "spawner_distance");
                                default -> List.of();
                            };

                            Scene.View at = switch (view) {
                                case "crowd" -> Scene.LOD;
                                case "items" -> Scene.ITEMS_CLOSE;
                                default -> Scene.SPAWNERS;
                            };
                            if (pick(mc, saved, pick, at, "zakoopt.bench." + at.key(), picks)) {
                                server(mc, tp(v));
                                sleep(2000L);
                            }
                        }

                        Component name = Component.translatable("zakoopt.option." + test.key());
                        int percent = 10 + i * 85 / tests.size();
                        boolean byDefault = toggle.get().get();
                        double ratio = abba(mc, test, toggle, name, i, tests.size(), percent);
                        if (byDefault ? ratio >= 1.03 : ratio <= 0.970873786407767) {
                            double again = abba(mc, test, toggle, name, i, tests.size(), percent);
                            ratio = byDefault ? Math.min(ratio, again) : Math.max(ratio, again);
                        }

                        boolean keep = byDefault ? ratio < 1.03 : ratio <= 0.970873786407767;
                        log.info("Benchmark: {} -> {}", test.key(), keep ? "on" : "off");
                        if (byDefault && !keep) {
                            gains.put(test.key(), ratio - 1.0);
                        }

                        main(mc, makeSupplier18(toggle, keep));
                    }
                }

                ZakoOptions.Toggle scale = toggle("render_scale");
                if (option("far_leaves") != null || scale != null) {
                    Scene.View forest = Scene.FOREST;
                    server(mc, Scene.forestLoaded(true));
                    server(mc, tp(forest));
                    waitForestLoaded(mc);
                    server(mc, Scene.forest());
                    sleep(3000L);
                    if (scale != null && option("render_scale_percent") instanceof ZakoOptions.Distance percentx) {
                        main(mc, makeSupplier19(percentx));
                        double ratiox = abba(
                            mc, new Bench.Test(scale.key(), forest.key()), scale, Component.translatable("zakoopt.option.render_scale"), 0, 1, 96
                        );
                        log.info("Benchmark: render scale at 50% {}%", Math.round((1.0 / ratiox - 1.0) * 100.0));
                        main(mc, makeSupplier20(scale, saved, percentx));
                        if (ratiox <= 0.970873786407767) {
                            pick(mc, saved, List.of("render_scale", "render_scale_percent"), forest, "zakoopt.bench.render_scale", picks);
                        }
                    }

                    if (option("far_leaves") != null) {
                        pick(mc, saved, List.of("far_leaves", "far_leaves_distance"), forest, "zakoopt.bench.forest", picks);
                    }

                    server(mc, Scene.forestLoaded(false));
                }

                server(mc, tp(o));
                sleep(2000L);
                server(mc, tp(o));
                progress(Component.translatable("zakoopt.bench.final"), 97);
                Map<String, Boolean> chosen = new LinkedHashMap<>();
                tests.forEach(makeConsumer12(chosen));
                double with1 = master(mc, true);
                double without1 = master(mc, false);
                double without2 = master(mc, false);
                double with2 = master(mc, true);
                double modGain = (with1 + with2) / (without1 + without2) - 1.0;
                log.info("Benchmark: level {}, mod {}%, off {}", next, Math.round(modGain * 100.0), gains);
                compare(mc);
                return new Bench.Result(next, modGain, gains, chosen, picks);
            }

            double k = Math.max((t - t0) / next, 1.0E-6);
            next = Math.min(60, Math.min(2 * next, Math.max(next + 1, (int)Math.round(0.8 * (targetMs - t0) / k))));
        }
    }

    private static void compare(Minecraft mc) {
        CompletableFuture<Void> compared = new CompletableFuture<>();
        main(mc, makeSupplier21(compared));
        waitWhile(makeBooleanSupplier52(compared));
    }

    private static boolean pick(Minecraft mc, Map<String, Object> saved, List<String> keys, Scene.View at, String hint, Map<String, Object> picks) {
        List<ZakoOptions.Option> options = keys.stream().map(((Function)((_p0) -> Bench.option((String)_p0)))).filter(((Predicate)((_p0) -> Bench.lmb_pick_0((ZakoOptions.Option)_p0)))).toList();
        if (options.isEmpty()) {
            return false;
        }

        server(mc, tp(at));
        sleep(2000L);
        server(mc, tp(at));
        if (at == Scene.LOD) {
            server(mc, Scene.ruler(Component.translatable("zakoopt.blocks", "%d").getString()));
        }

        if (at == Scene.SPAWNERS) {
            server(mc, Scene.spawnerLabels(Component.translatable("zakoopt.blocks", "%d").getString()));
            grow(mc, (ZakoOptions.Toggle)options.getFirst(), 15, ((IntFunction)((_p0) -> Scene.spawnerStrip(_p0))), "spawner field %d spawners", 100);
        }

        if (at == Scene.ITEMS_CLOSE) {
            grow(mc, (ZakoOptions.Toggle)options.getFirst(), 10, ((IntFunction)((_p0) -> Scene.pile(_p0))), "item pile %d stacks", 200);
        }

        CompletableFuture<Void> done = new CompletableFuture<>();
        main(mc, makeSupplier22(options, saved, hint, done));
        waitWhile(makeBooleanSupplier53(done));
        List<String> clear = new ArrayList<>(List.of("tp @e[tag=zakoopt_ruler] -7 -300 0", "kill @e[tag=zakoopt_ruler]", "kill @e[tag=zakoopt_pile]"));
        if (at == Scene.SPAWNERS) {
            clear.addAll(Scene.clearSpawnerField());
        }

        server(mc, clear);
        main(mc, ((Supplier)(() -> Bench.lmb_pick_4())));
        options.forEach(makeConsumer13(picks));
        log.info("Benchmark: picked {}", picks);
        return true;
    }

    private static void grow(Minecraft mc, ZakoOptions.Toggle toggle, int batches, IntFunction<List<String>> batch, String what, int perBatch) {
        main(mc, makeSupplier23(toggle));
        sleep(1000L);
        double start = fps(mc, 1000);

        for (int i = 0; i < batches; i++) {
            server(mc, batch.apply(i));
            sleep(500L);
            double now = fps(mc, 1000);
            log.info("Benchmark: {} {} fps", what.formatted((i + 1) * perBatch), Math.round(now));
            if (now < start * 0.7) {
                break;
            }
        }
    }

    private static Object value(ZakoOptions.Option option) {
        Objects.requireNonNull(option);

        return switch (calcNum174(option, 0)) {
            case 0 -> {
                ZakoOptions.Toggle t = (ZakoOptions.Toggle)option;
                yield t.get().get();
            }
            case 1 -> {
                ZakoOptions.Distance d = (ZakoOptions.Distance)option;
                yield d.get().get();
            }
            default -> throw new MatchException(null, null);
        };
    }

    private static void set(ZakoOptions.Option option, Object value) {
        Objects.requireNonNull(option);
        switch (calcNum175(option, 0)) {
            case 0:
                ((ZakoOptions.Toggle)option).set().accept((Boolean)value);
                break;
            case 1:
                ((ZakoOptions.Distance)option).set().accept((Integer)value);
                break;
            default:
                throw new MatchException(null, null);
        }
    }

    private static double abba(Minecraft mc, Bench.Test test, ZakoOptions.Toggle toggle, Component name, int i, int n, int percent) {
        double on1 = measure(mc, toggle, true, name, i, n, percent);
        double off1 = measure(mc, toggle, false, name, i, n, percent);
        double off2 = measure(mc, toggle, false, name, i, n, percent);
        double on2 = measure(mc, toggle, true, name, i, n, percent);
        log.info("Benchmark: {} on {}/{} off {}/{}", test.key(), Math.round(on1), Math.round(on2), Math.round(off1), Math.round(off2));
        return off1 > on1 == off2 > on2 ? (off1 + off2) / (on1 + on2) : 1.0;
    }

    private static double measure(Minecraft mc, ZakoOptions.Toggle toggle, boolean on, Component name, int i, int n, int percent) {
        main(mc, makeSupplier24(toggle, on));
        progress(Component.translatable("zakoopt.bench.test", name, i + 1, n), percent);
        sleep(500L);
        return fps(mc, 1500);
    }

    private static double master(Minecraft mc, boolean on) {
        main(mc, makeSupplier25(on));
        sleep(500L);
        return fps(mc, 2000);
    }

    private static Screen report(Bench.Result r, Screen parent) {
        List<String> changes = new ArrayList<>(r.chosen().entrySet().stream().filter(((Predicate)((_p0) -> Bench.lmb_report_0((Entry)_p0)))).map(((Function)((_p0) -> (String)((Entry)_p0).getKey()))).toList());
        r.picks().forEach(makeBiConsumer5(changes));
        Component gain = Component.translatable("zakoopt.bench.gain", "%+d%%".formatted(Math.round(r.modGain() * 100.0)));
        return new ResultScreen(parent, gain, r.chosen(), r.picks(), changes, makeRunnable170(changes, r));
    }

    private static ZakoOptions.Toggle toggle(String key) {
        return option(key) instanceof ZakoOptions.Toggle t && Blocked.reason(key) == null ? t : null;
    }

    static ZakoOptions.Option option(String key) {
        Iterator obj = ZakoOptions.GROUPS.iterator();

        while (obj.hasNext()) {
            for (ZakoOptions.Option option : ((ZakoOptions.Group)obj.next()).available()) {
                if (option.key().equals(key)) {
                    return option;
                }
            }
        }

        return null;
    }

    private static List<String> tp(Scene.View v) {
        List<String> c = new ArrayList<>(Scene.zone(v));
        c.addAll(
            List.of(
                "fill %d %d %d %d %d %d minecraft:barrier".formatted(v.x() - 1, v.y() - 1, v.z() - 1, v.x() + 1, v.y() - 1, v.z() + 1),
                "tp @a %d.5 %d %d.5 %d %d".formatted(v.x(), v.y(), v.z(), v.yaw(), v.pitch())
            )
        );
        return c;
    }

    private static void progress(Component what, int percent) {
        progress(what, Component.empty(), percent);
    }

    private static void progress(Component what, Component note, int percent) {
        status = new Bench.Status(what, note, percent);
    }

    public static double recentFps() {
        int n = 0;
        int last = frames;
        long sum = 0L;
        long[] times = RECENT;

        for (int max = Math.min(last, FRAME_NS.length); n < max && sum < 1000000000L; sum += times[n++]) {
            times[n] = FRAME_NS[last - 1 - n & FRAME_NS.length - 1];
        }

        Arrays.sort(times, 0, n);
        return n == 0 ? 0.0 : 1.0E9 / times[n / 2];
    }

    private static void settle(Minecraft mc) {
        long end = System.currentTimeMillis() + 30000L;
        double last = fps(mc, 1000);

        while (System.currentTimeMillis() < end) {
            double now = fps(mc, 1000);
            if (Math.abs(now - last) < last * 0.05) {
                return;
            }

            last = now;
        }
    }

    public static int lastFrames(long[] out, int n) {
        int last = frames;
        int count = Math.min(n, Math.min(last, FRAME_NS.length));

        for (int i = 0; i < count; i++) {
            out[i] = FRAME_NS[last - count + i & FRAME_NS.length - 1];
        }

        return count;
    }

    private static double fps(Minecraft mc, int ms) {
        return fps(mc, ms, 5);
    }

    private static double fps(Minecraft mc, int ms, int tries) {
        Objects.requireNonNull(mc);
        waitWhile(makeBooleanSupplier54(mc));
        int start = frames;
        sleep(ms);
        if (mc.isPaused()) {
            return fps(mc, ms, tries);
        }

        int n = Math.min(frames - start, FRAME_NS.length);
        if (n < 3 && tries > 1) {
            return fps(mc, ms, tries - 1);
        }

        long[] times = new long[n];
        lastFrames(times, n);
        Arrays.sort(times);
        return n == 0 ? 0.0 : 1.0E9 / times[n / 2];
    }

    public static void teleport(Scene.View view) {
        IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
        if (server != null) {
            server.execute(makeRunnable171(view, server));
        }
    }

    private static void waitForestLoaded(Minecraft mc) {
        IntegratedServer server = mc.getSingleplayerServer();
        BlockPos from = new BlockPos(-10, 249, -130);
        BlockPos to = new BlockPos(74, 249, -46);

        for (int i = 0; i < 120 && server != null && !server.submit(makeSupplier26(server, from, to)).join(); i++) {
            sleep(250L);
        }

        sleep(1000L);
    }

    private static void server(Minecraft mc, List<String> commands) {
        IntegratedServer server = mc.getSingleplayerServer();
        if (server == null) {
            throw new Bench.Aborted();
        }

        server.submit(makeRunnable172(server, commands)).join();
    }

    private static <T> T main(Minecraft mc, Supplier<T> task) {
        return mc.submit(task).join();
    }

    private static void delete(Minecraft mc) {
        try {
            if (mc.getLevelSource().levelExists("zakoopt-benchmark")) {
                try (LevelStorageAccess access = mc.getLevelSource().createAccess("zakoopt-benchmark")) {
                    access.deleteLevel();
                } catch (Throwable failure) {
                    if (!(failure instanceof Exception ex)) {
                        throw Exceptions.rethrow(failure);
                    }

                    log.warn("Could not delete the benchmark world", ex);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static void waitWhile(BooleanSupplier condition) {
        while (condition.getAsBoolean()) {
            sleep(200L);
        }
    }

    private static void sleep(long ms) {
        try {
            try {
                long end = System.currentTimeMillis() + ms;

                while (System.currentTimeMillis() < end) {
                    Thread.sleep(Math.min(100L, end - System.currentTimeMillis() + 1L));
                    if (cancelled || joined && Minecraft.getInstance().level == null) {
                        throw new Bench.Aborted();
                    }
                }
            } catch (Throwable failure) {
                if (failure instanceof InterruptedException) {
                    throw Exceptions.rethrow((InterruptedException)failure);
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Generated
    private Bench() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static void lmb_server_0(IntegratedServer server, List commands) {
        CommandSourceStack source = server.createCommandSourceStack().withSuppressedOutput();
        commands.forEach(makeConsumer14(server, source));
    }

    private static void lmb_server_1(IntegratedServer server, CommandSourceStack source, String c) {
        server.getCommands().performPrefixedCommand(source, c);
    }

    private static Boolean lmb_waitForestLoaded_0(IntegratedServer server, BlockPos from, BlockPos to) {
        return server.overworld().hasChunksAt(from, to);
    }

    private static void lmb_teleport_0(Scene.View view, IntegratedServer server) {
        tp(view).forEach(makeConsumer15(server));
    }

    private static void lmb_teleport_1(IntegratedServer server, String c) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), c);
    }

    private static void lmb_report_2(List changes, Bench.Result r) {
        changes.forEach(makeConsumer16(r));
        ZakoOptConfig.save();
    }

    private static void lmb_report_3(Bench.Result r, String key) {
        set(option(key), r.picks().containsKey(key) ? r.picks().get(key) : r.chosen().get(key));
    }

    private static void lmb_report_1(List changes, String key, Object value) {
        if (!value.equals(value(option(key)))) {
            changes.add(key);
        }
    }

    private static boolean lmb_report_0(Entry e) {
        return (Boolean)e.getValue() != toggle((String)e.getKey()).get().get();
    }

    private static Object lmb_master_0(boolean on) {
        ZakoOptConfig.enabled = on;
        return null;
    }

    private static Object lmb_measure_0(ZakoOptions.Toggle toggle, boolean on) {
        toggle.set().accept(on);
        return null;
    }

    private static Object lmb_grow_0(ZakoOptions.Toggle toggle) {
        toggle.set().accept(false);
        return null;
    }

    private static void lmb_pick_5(Map picks, ZakoOptions.Option o) {
        picks.put(o.key(), value(o));
    }

    private static Object lmb_pick_4() {
        UpdateUi.setScreen(new ProgressScreen());
        return null;
    }

    private static boolean lmb_pick_3(CompletableFuture done) {
        return !done.isDone();
    }

    private static Object lmb_pick_1(List options, Map saved, String hint, CompletableFuture done) {
        options.forEach(makeConsumer17(saved));
        UpdateUi.setScreen(new PickScreen(options, hint, done));
        return null;
    }

    private static void lmb_pick_2(Map saved, ZakoOptions.Option o) {
        set(o, saved.get(o.key()));
    }

    private static boolean lmb_pick_0(ZakoOptions.Option o) {
        return o != null && Blocked.reason(o.key()) == null;
    }

    private static boolean lmb_compare_1(CompletableFuture compared) {
        return !compared.isDone();
    }

    private static Object lmb_compare_0(CompletableFuture compared) {
        UpdateUi.setScreen(new CompareScreen(compared));
        return null;
    }

    private static void lmb_run_11(Map chosen, Bench.Test t) {
        chosen.put(t.key(), toggle(t.key()).get().get());
    }

    private static Object lmb_run_10(ZakoOptions.Toggle scale, Map saved, ZakoOptions.Distance percent) {
        set(scale, saved.get(scale.key()));
        set(percent, saved.get(percent.key()));
        return null;
    }

    private static Object lmb_run_9(ZakoOptions.Distance percent) {
        percent.set().accept(50);
        return null;
    }

    private static Object lmb_run_8(ZakoOptions.Toggle toggle, boolean keep) {
        toggle.set().accept(keep);
        return null;
    }

    private static boolean lmb_run_7(Bench.Test test, Scene.View x) {
        return x.key().equals(test.view());
    }

    private static Object lmb_run_6() {
        Features.restore(Features.defaults());
        ZakoOptConfig.enabled = true;
        Features.IMMEDIATE_RING.force = true;
        return null;
    }

    private static Bench.Test lmb_run_5(Feature f) {
        return new Bench.Test(f.key(), f.data().bench().key());
    }

    private static BenchView lmb_run_4(Feature f) {
        return f.data().bench();
    }

    private static boolean lmb_run_3(Feature f) {
        return f.data().bench() != BenchView.NONE && toggle(f.key()) != null;
    }

    private static Object lmb_run_2(Minecraft mc) {
        Scene.terrainAt(mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ());
        UpdateUi.setScreen(new ProgressScreen());
        return null;
    }

    private static Object lmb_run_0(Minecraft mc, Screen parent) {
        delete(mc);
        mc.createWorldOpenFlows()
            .createFreshLevel(
                "zakoopt-benchmark", BenchWorld.settings("zakoopt-benchmark"), new WorldOptions(7L, false, false), ((Function)((_p0) -> Bench.lmb_run_1((Provider)_p0))), parent
            );
        return null;
    }

    private static WorldDimensions lmb_run_1(Provider registries) {
        return registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions();
    }

    private static void lmb_start_0(Minecraft mc, Screen parent, Map saved, boolean compareOnly, boolean pause, boolean wasEnabled) {
        try {
            Bench.Result result = null;
            boolean flag = false;

            label89: {
                label88: {
                    try {
                        flag = true;
                        result = run(mc, parent, saved, compareOnly);
                        flag = false;
                        break label89;
                    } catch (Throwable failure) {
                        if (!(failure instanceof Bench.Aborted aborted)) {
                            if (!(failure instanceof Exception ex)) {
                                throw Exceptions.rethrow(failure);
                            }

                            log.error("Benchmark failed", ex);
                            flag = false;
                            break label88;
                        }

                        log.info("Benchmark cancelled");
                        flag = false;
                    } finally {
                        if (flag) {
                            main(mc, makeSupplier30(mc, pause, saved, wasEnabled, result, parent));
                            running = false;
                        }
                    }

                    main(mc, makeSupplier28(mc, pause, saved, wasEnabled, result, parent));
                    running = false;
                    return;
                }

                main(mc, makeSupplier29(mc, pause, saved, wasEnabled, result, parent));
                running = false;
                return;
            }

            main(mc, makeSupplier27(mc, pause, saved, wasEnabled, result, parent));
            running = false;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static Object lmb_start_1(Minecraft mc, boolean pause, Map saved, boolean wasEnabled, Bench.Result shown, Screen parent) {
        if (mc.level != null) {
            BenchWorld.leave(mc);
        }

        delete(mc);
        mc.options.pauseOnLostFocus = pause;
        Features.restore(saved);
        ZakoOptConfig.enabled = wasEnabled;
        UpdateUi.setScreen(shown == null ? parent : report(shown, parent));
        log.info("Benchmark finished");
        return null;
    }

    private static void lmb_ask_0(Screen parent, boolean ok) {
        if (ok) {
            start(parent, false);
        } else {
            UpdateUi.setScreen(parent);
        }
    }

    private static int calcNum174(ZakoOptions.Option option, int i) {
        if (option == null) {
            return -1;
        } else if (i <= 0 && option instanceof ZakoOptions.Toggle) {
            return 0;
        } else {
            return i <= 1 && option instanceof ZakoOptions.Distance ? 1 : 2;
        }
    }

    private static int calcNum175(ZakoOptions.Option option, int i) {
        if (option == null) {
            return -1;
        } else if (i <= 0 && option instanceof ZakoOptions.Toggle) {
            return 0;
        } else {
            return i <= 1 && option instanceof ZakoOptions.Distance ? 1 : 2;
        }
    }

    public static BooleanConsumer makeBooleanConsumer2(Screen screen) {
        return (_p0) -> { Bench.lmb_ask_0(screen, _p0); };
    }

    public static Runnable makeRunnable166(Minecraft mc, Screen screen, Map map, boolean flag, boolean flag2, boolean flag3) {
        return () -> { Bench.lmb_start_0(mc, screen, map, flag, flag2, flag3); };
    }

    public static Supplier<Object> makeSupplier16(Minecraft mc, Screen screen) {
        return () -> Bench.lmb_run_0(mc, screen);
    }

    public static Supplier<Object> makeSupplier17(Minecraft mc) {
        return () -> Bench.lmb_run_2(mc);
    }

    public static Predicate<Scene.View> makePredicate41(Bench.Test test) {
        return (_p0) -> Bench.lmb_run_7(test, (Scene.View)_p0);
    }

    public static Supplier<Object> makeSupplier18(ZakoOptions.Toggle toggle, boolean flag) {
        return () -> Bench.lmb_run_8(toggle, flag);
    }

    public static Supplier<Object> makeSupplier19(ZakoOptions.Distance distance) {
        return () -> Bench.lmb_run_9(distance);
    }

    public static Supplier<Object> makeSupplier20(ZakoOptions.Toggle toggle, Map map, ZakoOptions.Distance distance) {
        return () -> Bench.lmb_run_10(toggle, map, distance);
    }

    public static Consumer<Bench.Test> makeConsumer12(Map map) {
        return (_p0) -> { Bench.lmb_run_11(map, (Bench.Test)_p0); };
    }

    public static Supplier<Object> makeSupplier21(CompletableFuture completableFuture) {
        return () -> Bench.lmb_compare_0(completableFuture);
    }

    public static BooleanSupplier makeBooleanSupplier52(CompletableFuture completableFuture) {
        return () -> Bench.lmb_compare_1(completableFuture);
    }

    public static Supplier<Object> makeSupplier22(List list, Map map, String str, CompletableFuture completableFuture) {
        return () -> Bench.lmb_pick_1(list, map, str, completableFuture);
    }

    public static BooleanSupplier makeBooleanSupplier53(CompletableFuture completableFuture) {
        return () -> Bench.lmb_pick_3(completableFuture);
    }

    public static Consumer<ZakoOptions.Option> makeConsumer13(Map map) {
        return (_p0) -> { Bench.lmb_pick_5(map, (ZakoOptions.Option)_p0); };
    }

    public static Supplier<Object> makeSupplier23(ZakoOptions.Toggle toggle) {
        return () -> Bench.lmb_grow_0(toggle);
    }

    public static Supplier<Object> makeSupplier24(ZakoOptions.Toggle toggle, boolean flag) {
        return () -> Bench.lmb_measure_0(toggle, flag);
    }

    public static Supplier<Object> makeSupplier25(boolean flag) {
        return () -> Bench.lmb_master_0(flag);
    }

    public static BiConsumer<String, Object> makeBiConsumer5(List list) {
        return (_p0, _p1) -> { Bench.lmb_report_1(list, (String)_p0, _p1); };
    }

    public static Runnable makeRunnable170(List list, Bench.Result result) {
        return () -> { Bench.lmb_report_2(list, result); };
    }

    public static BooleanSupplier makeBooleanSupplier54(Minecraft mc) {
        return () -> mc.isPaused();
    }

    public static Runnable makeRunnable171(Scene.View view, IntegratedServer integratedServer) {
        return () -> { Bench.lmb_teleport_0(view, integratedServer); };
    }

    public static Supplier<Boolean> makeSupplier26(IntegratedServer integratedServer, BlockPos pos, BlockPos pos2) {
        return () -> Bench.lmb_waitForestLoaded_0(integratedServer, pos, pos2);
    }

    public static Runnable makeRunnable172(IntegratedServer integratedServer, List list) {
        return () -> { Bench.lmb_server_0(integratedServer, list); };
    }

    public static Consumer<String> makeConsumer14(IntegratedServer integratedServer, CommandSourceStack commandSourceStack) {
        return (_p0) -> { Bench.lmb_server_1(integratedServer, commandSourceStack, (String)_p0); };
    }

    public static Consumer<String> makeConsumer15(IntegratedServer integratedServer) {
        return (_p0) -> { Bench.lmb_teleport_1(integratedServer, (String)_p0); };
    }

    public static Consumer<String> makeConsumer16(Bench.Result result) {
        return (_p0) -> { Bench.lmb_report_3(result, (String)_p0); };
    }

    public static Consumer<ZakoOptions.Option> makeConsumer17(Map map) {
        return (_p0) -> { Bench.lmb_pick_2(map, (ZakoOptions.Option)_p0); };
    }

    public static Supplier<Object> makeSupplier27(Minecraft mc, boolean flag, Map map, boolean flag2, Bench.Result result, Screen screen) {
        return () -> Bench.lmb_start_1(mc, flag, map, flag2, result, screen);
    }

    public static Supplier<Object> makeSupplier28(Minecraft mc, boolean flag, Map map, boolean flag2, Bench.Result result, Screen screen) {
        return () -> Bench.lmb_start_1(mc, flag, map, flag2, result, screen);
    }

    public static Supplier<Object> makeSupplier29(Minecraft mc, boolean flag, Map map, boolean flag2, Bench.Result result, Screen screen) {
        return () -> Bench.lmb_start_1(mc, flag, map, flag2, result, screen);
    }

    public static Supplier<Object> makeSupplier30(Minecraft mc, boolean flag, Map map, boolean flag2, Bench.Result result, Screen screen) {
        return () -> Bench.lmb_start_1(mc, flag, map, flag2, result, screen);
    }

    private static final class Aborted extends RuntimeException {
    }

    private record Result(int level, double modGain, Map<String, Double> off, Map<String, Boolean> chosen, Map<String, Object> picks) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, Bench.Result.class, "level;modGain;off;chosen;picks", "1:level\n1:modGain\n1:off\n1:chosen\n1:picks");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, Bench.Result.class, "level;modGain;off;chosen;picks", "1:level\n1:modGain\n1:off\n1:chosen\n1:picks");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, Bench.Result.class, "level;modGain;off;chosen;picks", "1:level\n1:modGain\n1:off\n1:chosen\n1:picks");
        }
    }

    public record Status(Component stage, Component note, int percent) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, Bench.Status.class, "stage;note;percent", "1:stage\n1:note\n1:percent");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, Bench.Status.class, "stage;note;percent", "1:stage\n1:note\n1:percent");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, Bench.Status.class, "stage;note;percent", "1:stage\n1:note\n1:percent");
        }
    }

    private record Test(String key, String view) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, Bench.Test.class, "key;view", "1:key\n1:view");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, Bench.Test.class, "key;view", "1:key\n1:view");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, Bench.Test.class, "key;view", "1:key\n1:view");
        }
    }
}
