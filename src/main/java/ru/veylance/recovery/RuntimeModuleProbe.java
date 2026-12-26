package ru.veylance.recovery;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RuntimeModuleProbe {
    private RuntimeModuleProbe() {
    }

    public static void start() {
        if (Boolean.getBoolean("veylance.recovery.moduleProbe")) {
            Path report = Path.of("logs/recovery-module-probe.tsv").toAbsolutePath();

            try {
                Files.createDirectories(report.getParent());
                Files.writeString(report, "PENDING: waiting for Minecraft window and completed module initialization\n");
            } catch (Exception failure) {
                throw new IllegalStateException(failure);
            }

            Thread.ofPlatform().daemon().name("Recovery module probe").start(() -> {
                try {
                    Class<?> api = Class.forName("net.fabricmc.loader.api.FabricLoader");
                    Object loader = api.getMethod("getInstance").invoke(null);

                    for (int attempt = 0; attempt < 1200; attempt++) {
                        Object game = api.getMethod("getGameInstance").invoke(loader);
                        if (game != null && game.getClass().getMethod("getWindow").invoke(game) != null) {
                            game.getClass().getMethod("execute", Runnable.class).invoke(game, (Runnable)() -> {
                                verify(game, report);
                                verifyHudProperties(game);
                                verifyGuiProperties(game);
                            });
                            observePaths(game);
                            return;
                        }

                        Thread.sleep(200L);
                    }

                    Files.writeString(report, "FAIL: Minecraft window unavailable after 240 seconds\n");
                } catch (Throwable failure) {
                    writeFailure(report, failure);
                }
            });
        }
    }

    static void verifyHudProperties(Object game) {
        Path report = Path.of("logs/recovery-hud-properties-probe.tsv");

        try {
            Class<?> type = Class.forName("ru.veylance.client.hud.HudSettings", true, game.getClass().getClassLoader());
            Object global = type.getField("INSTANCE").get(null);
            Method serialize = type.getMethod("toProperties");
            Properties globalBefore = (Properties)serialize.invoke(global);
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object isolated = constructor.newInstance();
            Properties input = new Properties();
            input.putAll(globalBefore);
            input.setProperty("layoutVersion", "10");
            input.setProperty("moduleEnabled", "false");
            input.setProperty("watermarkLabel", "RecoveryProbe");
            input.setProperty("target.scale", "1000");
            input.setProperty("target.opacity", "-1000");
            input.setProperty("target.blur", "999");
            input.setProperty("target.columns", "999");
            input.setProperty("target.order", " alpha , beta ");
            input.setProperty("target.hidden", " alpha ");
            input.setProperty("target.flipped", " beta ");
            Method apply = type.getDeclaredMethod("applyProperties", Properties.class);
            apply.setAccessible(true);
            apply.invoke(isolated, input);
            Properties result = (Properties)serialize.invoke(isolated);
            Map<String, String> expected = Map.of(
                "layoutVersion",
                "10",
                "moduleEnabled",
                "false",
                "watermarkLabel",
                "RecoveryProbe",
                "target.scale",
                "2.5",
                "target.opacity",
                "10",
                "target.blur",
                "100",
                "target.columns",
                "64",
                "target.order",
                "alpha,beta",
                "target.hidden",
                "alpha",
                "target.flipped",
                "beta"
            );

            for (Entry<String, String> entry : expected.entrySet()) {
                if (!entry.getValue().equals(result.getProperty(entry.getKey()))) {
                    throw new AssertionError(entry.getKey() + " expected=" + entry.getValue() + " actual=" + result.getProperty(entry.getKey()));
                }
            }

            apply.invoke(isolated, globalBefore);
            if (!globalBefore.equals(serialize.invoke(global))) {
                throw new AssertionError("Global HUD state changed during isolated properties probe");
            }

            Files.writeString(
                report, "PASS\tisolated HUD properties: canonical keys, bounds, ordering, hidden/flipped parts; global state unchanged; no save invoked\n"
            );
        } catch (Throwable failure) {
            writeFailure(report, failure);
        }
    }

    static void verifyGuiProperties(Object game) {
        Path report = Path.of("logs/recovery-gui-properties-probe.tsv");

        try {
            Class<?> type = Class.forName("ru.veylance.client.gui.ClickGuiSettings", true, game.getClass().getClassLoader());
            Object global = type.getField("INSTANCE").get(null);
            Method serialize = type.getMethod("toProperties");
            Properties before = (Properties)serialize.invoke(global);
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object isolated = constructor.newInstance();
            Method apply = type.getDeclaredMethod("applyProperties", Properties.class, boolean.class);
            apply.setAccessible(true);
            Properties input = new Properties();
            input.setProperty("scale", "1000");
            input.setProperty("scaleVersion", "2");
            input.setProperty("musicPause", "false");
            input.setProperty("musicHotkeys", "false");
            input.setProperty("category", "999");
            input.setProperty("page", "-2");
            input.setProperty("scroll", "NaN");
            input.setProperty("elementsOpen", "true");
            input.setProperty("expandedModules", "zeta,alpha,bad key");
            input.setProperty("expandedGroups", "group_b,group_a");
            input.setProperty("scrolls", "valid:200000,bad key:1,infinite:Infinity,small:0.5,negative:-1");
            apply.invoke(isolated, input, true);
            Properties result = (Properties)serialize.invoke(isolated);
            Map<String, String> expected = Map.of(
                "scale",
                "1.1",
                "musicPause",
                "false",
                "musicHotkeys",
                "false",
                "category",
                "13",
                "page",
                "0",
                "scroll",
                "0.0",
                "elementsOpen",
                "true",
                "expandedModules",
                "alpha,zeta",
                "expandedGroups",
                "group_a,group_b",
                "scrolls",
                "valid:100000.0"
            );

            for (Entry<String, String> entry : expected.entrySet()) {
                if (!entry.getValue().equals(result.getProperty(entry.getKey()))) {
                    throw new AssertionError(entry.getKey() + " expected=" + entry.getValue() + " actual=" + result.getProperty(entry.getKey()));
                }
            }

            Properties preset = new Properties();
            preset.setProperty("scale", "0.78");
            apply.invoke(isolated, preset, false);
            Properties migrated = (Properties)serialize.invoke(isolated);
            if (!"0.84".equals(migrated.getProperty("scale"))
                || !"13".equals(migrated.getProperty("category"))
                || !"alpha,zeta".equals(migrated.getProperty("expandedModules"))) {
                throw new AssertionError("Scale migration or preset layout preservation failed");
            }

            if (!before.equals(serialize.invoke(global))) {
                throw new AssertionError("Global GUI state changed");
            }

            Files.writeString(
                report,
                "PASS\tisolated ClickGUI properties: scale migration/clamps, category/page/scroll bounds, expanded-ID and per-key scroll filters, preset layout preservation; global state unchanged; no save invoked\n"
            );
        } catch (Throwable failure) {
            writeFailure(report, failure);
        }
    }

    static void observePaths(Object game) throws Exception {
        Path report = Path.of("logs/recovery-runtime-paths.tsv");
        Files.writeString(report, "# Read-only observations on the game thread; no input or module changes are injected\n");
        Map<String, String> previous = new HashMap<>();
        AtomicBoolean pending = new AtomicBoolean();

        for (int sample = 0; sample < 1800; sample++) {
            Thread.sleep(1000L);
            if (pending.compareAndSet(false, true)) {
                game.getClass().getMethod("execute", Runnable.class).invoke(game, (Runnable)() -> {
                    try {
                        Object gui = game.getClass().getField("gui").get(game);
                        Object screen = gui.getClass().getMethod("screen").invoke(gui);
                        boolean world = game.getClass().getField("level").get(game) != null;
                        recordChange(report, previous, "screen", (screen == null ? "<none>" : screen.getClass().getName()) + "\tworld=" + world);
                        Class<?> registryType = Class.forName("ru.veylance.client.module.ModuleRegistry", false, game.getClass().getClassLoader());
                        Object registry = registryType.getField("INSTANCE").get(null);

                        for (Object module : (List)registryType.getMethod("getModules").invoke(registry)) {
                            String id = (String)module.getClass().getMethod("getId").invoke(module);
                            boolean enabled = (Boolean)module.getClass().getMethod("isConfiguredEnabled").invoke(module);
                            recordChange(report, previous, "module:" + id, Boolean.toString(enabled));
                        }
                    } catch (Throwable failure) {
                        writeFailure(Path.of("logs/recovery-runtime-observer-error.log"), failure);
                    } finally {
                        pending.set(false);
                    }
                });
            }
        }
    }

    static void recordChange(Path report, Map<String, String> previous, String key, String value) throws Exception {
        if (!value.equals(previous.put(key, value))) {
            Files.writeString(report, Instant.now() + "\t" + key + "\t" + value + "\n", StandardOpenOption.APPEND);
        }
    }

    static void verify(Object game, Path report) {
        try {
            Set<String> expected = new TreeSet<>();
            Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(Files.readString(Path.of(System.getProperty("veylance.recovery.moduleInventory"))));

            while (matcher.find()) {
                if (!matcher.group(1).equals("<dynamic>")) {
                    expected.add(matcher.group(1));
                }
            }

            Class<?> registryType = Class.forName("ru.veylance.client.module.ModuleRegistry", false, game.getClass().getClassLoader());
            Object registry = registryType.getField("INSTANCE").get(null);
            List<?> modules = (List<?>)registryType.getMethod("getModules").invoke(registry);
            Set<String> observed = new TreeSet<>();
            List<String> lines = new ArrayList<>();
            int settingCount = 0;

            for (Object module : modules) {
                String id = (String)module.getClass().getMethod("getId").invoke(module);
                if (!observed.add(id)) {
                    throw new AssertionError("Duplicate module ID " + id);
                }

                List<?> settings = (List<?>)module.getClass().getMethod("getSettings").invoke(module);
                Set<String> ids = new HashSet<>();

                for (Object setting : settings) {
                    String key = (String)setting.getClass().getMethod("getId").invoke(setting);
                    if (!ids.add(key)) {
                        throw new AssertionError("Duplicate setting " + id + "/" + key);
                    }

                    if (setting.getClass().getSimpleName().equals("MultiSelectSetting")) {
                        List<?> options = (List<?>)setting.getClass().getMethod("getOptions").invoke(setting);
                        Set<String> optionIds = new HashSet<>();

                        for (Object option : options) {
                            if (!optionIds.add((String)option.getClass().getMethod("getId").invoke(option))) {
                                throw new AssertionError("Duplicate selection option " + id + "/" + key);
                            }
                        }
                    }

                    settingCount++;
                }

                lines.add(id + "\tPASS\t" + module.getClass().getName() + "\tsettings=" + settings.size());
            }

            Set<String> missing = new TreeSet<>(expected);
            missing.removeAll(observed);
            if (!missing.isEmpty()) {
                throw new AssertionError("Missing fixed modules " + missing);
            }

            lines.add(
                "PASS\tfixedModules="
                    + expected.size()
                    + "\tregistered="
                    + observed.size()
                    + "\tsettings="
                    + settingCount
                    + "\tthread="
                    + Thread.currentThread().getName()
            );
            Files.write(report, lines);
            System.out.println("Recovery module probe passed: " + expected.size() + " fixed modules, " + settingCount + " settings");
        } catch (Throwable failure) {
            writeFailure(report, failure);
        }
    }

    static void writeFailure(Path report, Throwable failure) {
        try {
            StringWriter detail = new StringWriter();
            failure.printStackTrace(new PrintWriter(detail));
            Files.writeString(report, "FAIL\n" + detail);
        } catch (Exception writeFailure) {
            failure.addSuppressed(writeFailure);
            failure.printStackTrace();
        }
    }
}
