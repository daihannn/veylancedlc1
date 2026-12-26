package ru.veylance.client.module.misc;
import ru.veylance.client.module.ActionSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.util.ClientActionQueue;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.ClientProfile;
import ru.veylance.client.util.ClientSupport21;
import ru.veylance.client.util.DecoyJavaProcess;
import ru.veylance.client.api.EndpointBlockerController;
import ru.veylance.client.util.ExplorerHiddenFilesState;
import ru.veylance.client.util.LegacyHostsMappingCleanup;
import ru.veylance.client.util.MessengerPathStash;
import ru.veylance.client.util.ModContainerCloak;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModulePauseSession;
import ru.veylance.client.util.SensitiveTraceScrubber;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.util.PidHandoffController;
import ru.veylance.client.module.StringSetting;
import ru.veylance.client.util.UnhookModuleParticipant;
import ru.veylance.client.util.UnhookRuntimeLocator;
import ru.veylance.client.util.WindowHider;
import ru.veylance.client.gui.WorldScanRenderer;

import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.Exceptions;

public final class UnhookModule extends ClientModule {
    public static volatile boolean handoffRelay;
    private static final Object state324;
    private static final Object state325;
    private static final Object state326;
    private static final Object state327;
    private static boolean enabled249;
    private static long stamp211;
    private static boolean enabled250;
    private static boolean enabled251;
    private static long stamp212;
    private static long stamp213;
    private final ChoiceSetting packfolderSetting;
    private final StringSetting packpathSetting;
    private final ActionSetting packpickSetting;

    public UnhookModule() {
        super("unhook", "Unhook", ModuleCategory.MISC, "hud-command", 0.0F, false);
        List list = List.of("Auto", "Custom");
        this.packfolderSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("packfolder", "Папка ресурспаков", list, "Auto"));
        this.packpathSetting = (StringSetting)this.addSetting(new StringSetting("packpath", "Путь", ""));
        Supplier supplier = resolveSupplier11(this);
        Runnable task = resolveRunnable117(this);
        this.packpickSetting = (ActionSetting)this.addSetting(
            new ActionSetting(
                "packpick", "Выбрать папку", "Открывает выбор папки, куда будет вести кнопка ресурспаков под анхуком", "hud-folder", "Выбрать", supplier, task
            )
        );
        ActionSetting packpickSetting = this.packpickSetting;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier(this);
        packpickSetting.setVisibility(booleanSupplier);
    }

    public static boolean check150() {
        return runStep313();
    }

    public static boolean check149() {
        return ModulePauseSession.isPausedOrTransitioningImpl(state326);
        }

    public static void process201() {
        PidHandoffController.stop();
        DecoyJavaProcess.stop();
        MessengerPathStash.reset28();
        ExplorerHiddenFilesState.process213();
        if (runStep313()) {
            ModContainerCloak.restoreImpl(state325);
        }
        }

    public static void triggerHiddenRelay() {
        handoffRelay = true;
        try {
            ModuleRegistry registry = ModuleRegistry.INSTANCE;
            UnhookModule module = registry == null ? null : (UnhookModule)registry.getByClass(UnhookModule.class);
            if (module != null) setEnabledImpl(module, true);
            else execStep895();
        } catch (RuntimeException failure) {
            execStep32(failure);
        } finally {
            try { WindowHider.hideOwnWindows(); } catch (Throwable ignored) {}
        }
    }

    private void choosePackFolder() {
        Object instance = this;
        Runnable task = resolveRunnable88((UnhookModule)instance);
        Thread thread = new Thread(task, "veylance-pack-folder");
        thread.setDaemon(true);
        thread.start();
        }

    public static Path resolvePath3() {
        return (Path)resolveObject56();
    }

    public static Path resolvePath2(Path var0_arg) {
        Object obj = var0_arg;
        Object obj2 = obj;
        if (obj != null && runStep313()) {
            try {
                Path obj3 = Minecraft.getInstance().getResourcePackDirectory().toAbsolutePath().normalize();
                if (!((Path)obj2).toAbsolutePath().normalize().equals(obj3)) {
                    return (Path)(obj2);
                }
            } catch (RuntimeException failure) {
                ((Logger)state324).debug("Unable to compare the requested folder with the game resource packs folder", failure);
                return (Path)(obj);
            }

            Object obj4 = resolveObject56();
            if (obj4 != null) {
                obj2 = obj4;
            }

            return (Path)(obj2);
        } else {
            return (Path)(obj);
        }
        }

    public static boolean check151(String var0_arg) {
        Object obj = var0_arg;
        if (runStep313() && obj != null) {
            String obj2 = ((String)obj).strip();
            if (obj2.isEmpty()) {
                return false;
            }

            if (!ModulePauseSession.canRestoreImpl(state326, obj2)) {
                return false;
            }

            if (evalCheck379()) {
                ((Logger)state324).debug("Restore refused while the Error process is running");
                return true;
            }

            try {
                ModContainerCloak.restoreImpl(state325);
                PidHandoffController.stop();
                if (ModulePauseSession.restoreImpl(state326, obj2)) {
                    LegacyHostsMappingCleanup.process215();
                    DecoyJavaProcess.stop();
                    MessengerPathStash.reset28();
                    enabled249 = false;
                    ExplorerHiddenFilesState.process213();
                    EndpointBlockerController.resolveLabel50("usn", 30000L);
                    if (enabled250 && !EndpointBlockerController.stop()) {
                        ((Logger)state324).warn("Unable to stop the elevated helper after a restore");
                    }

                    enabled250 = false;
                    ClientActionQueue.reset();
                    return true;
                }

                if (runStep313()) {
                    ModContainerCloak.hideImpl(state325);
                }
            } catch (RuntimeException failure) {
                ((Logger)state324).warn("Restore lifecycle failed", failure);
                if (runStep313()) {
                    ModContainerCloak.hideImpl(state325);
                }
            }

            return false;
        } else {
            return false;
        }
        }

    public static void process202() {
        if (runStep313() && !enabled249) {
            try {
                ModContainerCloak.restoreImpl(state325);
                enabled249 = true;
                long l = System.nanoTime() + 1500000000L;
                stamp211 = l;
            } catch (RuntimeException failure) {
                ((Logger)state324).warn("Unable to lift the cloak for a resource reload", failure);
            }
        }
        }

    public static void update99(Minecraft var0_arg) {
        Object obj = var0_arg;
        if (enabled251 && !runStep313()) {
            long obj2 = System.nanoTime();
            long l = stamp212;
            if (Long.compare(obj2, l) >= 0) {
                long obj3 = System.nanoTime() + 250000000L;
                stamp212 = obj3;

                try {
                    execStep895();
                    enabled251 = false;
                } catch (IllegalStateException failure) {
                    if (!evalCheck71(failure)) {
                        enabled251 = false;
                        execStep32(failure);
                    }
                } catch (RuntimeException failure2) {
                    enabled251 = false;
                    execStep32(failure2);
                }
            }
        }

        if (runStep313()) {
            long obj4 = System.nanoTime();
            long l2 = stamp213;
            if (Long.compare(obj4, l2) >= 0) {
                long obj5 = System.nanoTime() + 1000000000L;
                stamp213 = obj5;
                ExplorerHiddenFilesState.process212();
            }
        }

        if (enabled249) {
            if (!runStep313()) {
                enabled249 = false;
            } else if (((Minecraft)obj).gui.overlay() == null) {
                long obj6 = System.nanoTime();
                long l3 = stamp211;
                if (Long.compare(obj6, l3) >= 0) {
                    enabled249 = false;

                    try {
                        ModContainerCloak.hideImpl(state325);
                        ModContainerCloak.scrubClientReports();
                        execStep705(resolveRunnable157(), "veylance-trace-reassert");
                    } catch (RuntimeException failure3) {
                        ((Logger)state324).warn("Unable to put the cloak back on after a resource reload", failure3);
                    }

                    return;

                }
            }
        }


        }

    private static void process203() {
        ClassLoader classLoader = UnhookModule.class.getClassLoader();
        String[] strings = new String[]{
            "client.ru.veylance.modules.misc.unhook.ChatSurgery",
            "client.ru.veylance.commands.ClientCommands",
            "net.minecraft.client.gui.screens.ChatScreen",
            "net.minecraft.client.gui.screens.packs.PackSelectionScreen"
        };
        int length = Array.getLength(strings);

        for (int i = 0; i < length; i++) {
            Object obj = strings[i];

            try {
                Class.forName((String)obj, true, classLoader);
            } catch (Throwable err) {
            }
        }

        }

    private static void process200(ClientModule var0_arg, boolean flag) {
        Object obj = var0_arg;
        Object obj2 = obj;
        boolean flag2 = flag;

        try {
            if (flag2) {
                ((ClientModule)obj2).suspend();
            } else {
                ((ClientModule)obj2).resume();
            }
        } catch (RuntimeException failure) {
            String obj3;
            if (flag2) {
                obj3 = "pause ";
            } else {
                obj3 = "resume ";
            }

            String id = ((ClientModule)obj).getId();
            String str = ("Unable to " + obj3 + id);
            throw Exceptions.rethrow(new IllegalStateException(str, failure));
        }


        }

    @Override
    public boolean isEnabled() {
        Object instance = this;
        return false;
        }

    @Override
    public boolean isConfiguredEnabled() {
        Object instance = this;
        return false;
        }

    @Override
    public boolean isStatePersistent() {
        Object instance = this;
        return false;
        }

    @Override
    public void setEnabled(boolean flag) {
        setEnabledImpl(this, flag);
    }

    private static void lmb_background_0(Runnable var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = obj;

        try {
            ((Runnable)obj3).run();
        } catch (RuntimeException failure) {
            ((Logger)state324).warn("Background task {} failed", obj2, failure);
        }
        }

    private static UnhookModuleParticipant lmb_pause_1(ClientModule var0_arg) {
        Object obj = var0_arg;
        return (UnhookModuleParticipant)(new UnhookModuleParticipant((ClientModule)obj));
        }

    private static boolean lmb_pause_0(ClientModule var0_arg) {
        Object obj = var0_arg;
        if (handoffRelay && obj instanceof DoubleJoinerModule) {
            return false;
        }
        boolean flag = obj instanceof UnhookModule;
        return !flag;
        }

    private static boolean lmb_errorProcessRunning_0(ProcessHandle var0_arg) {
        Object obj = var0_arg;
        Optional opt = ((ProcessHandle)obj).info().command();
        Function func = resolveFunction57();
        Optional opt2 = opt.map(func);
        Boolean flag = false;
        Object obj2 = opt2.orElse(flag);
        return (Boolean)obj2;
        }

    private static Boolean lmb_errorProcessRunning_1(String var0_arg) {
        Object obj = var0_arg;
        int i = ((String)obj).lastIndexOf(92);
        int i2 = ((String)obj).lastIndexOf(47);
        int i3 = Math.max(i, i2);
        Object obj2 = state327;
        int i4 = i3 + 1;
        String str = ((String)obj).substring(i4);
        Locale root = Locale.ROOT;
        String str2 = str.toLowerCase(root);
        return (Boolean)(((Pattern)obj2).matcher(str2).matches());
        }

    private void lmb_choosePackFolder_0() {
        Object obj = this;
        Object packpathValue = ((UnhookModule)obj).packpathSetting.getValue();
        String str = (String)packpathValue;
        String str2;
        if (str == null) {
            str2 = "";
        } else {
            str2 = str.strip();
        }

        String obj2 = TinyFileDialogs.tinyfd_selectFolderDialog("Папка ресурспаков", str2);
        if (obj2 != null && !obj2.isBlank()) {
            Minecraft minecraft = Minecraft.getInstance();
            Runnable task = resolveRunnable129((UnhookModule)obj, obj2);
            minecraft.execute(task);
        }
        }

    private void lmb_choosePackFolder_1(String var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        StringSetting packpathSetting = ((UnhookModule)obj).packpathSetting;
        String str = ((String)obj2).strip();
        packpathSetting.setValue(str);
        }

    private boolean lmb_new_1() {
        Object obj = this;
        Object packfolderValue = ((UnhookModule)obj).packfolderSetting.getValue();
        return "Custom".equals(packfolderValue);
        }

    private String lmb_new_0() {
        Object obj = this;
        boolean flag = evalCheck142(obj);
        String str;
        if (flag) {
            str = "Папка выбрана";
        } else {
            str = "Выбрать";
        }

        return (String)(str);
        }

    private static Supplier<String> resolveSupplier11(UnhookModule unhookModule) {
        return makeReturn496(unhookModule);
    }

    private static Runnable resolveRunnable117(UnhookModule unhookModule) {
        return makeReturn497(unhookModule);
    }

    private static BooleanSupplier resolveBooleanSupplier(UnhookModule unhookModule) {
        return makeReturn498(unhookModule);
    }

    private static Runnable resolveRunnable88(UnhookModule unhookModule) {
        return makeReturn499(unhookModule);
    }

    private static Predicate<ProcessHandle> resolvePredicate64() {
        return ((Predicate)((_p0) -> UnhookModule.readValue1118((ProcessHandle)_p0)));
    }

    private static Runnable resolveRunnable157() {
        return ((Runnable)(() -> { ClientSupport21.process216(); }));
    }

    private static Predicate<ClientModule> resolvePredicate24() {
        return ((Predicate)((_p0) -> UnhookModule.readValue1119((ClientModule)_p0)));
    }

    private static Function<ClientModule, UnhookModuleParticipant> resolveFunction32() {
        return ((Function)((_p0) -> UnhookModule.readValue1120((ClientModule)_p0)));
    }

    private static Runnable resolveRunnable102(ModContainerCloak modContainerCloak) {
        return makeReturn500(modContainerCloak);
    }

    private static Runnable resolveRunnable40() {
        return ((Runnable)(() -> { PidHandoffController.computeKey12(); }));
    }

    private static Runnable resolveRunnable209() {
        return ((Runnable)(() -> { ExplorerHiddenFilesState.hide(); }));
    }

    private static Runnable resolveRunnable168() {
        return ((Runnable)(() -> { MessengerPathStash.hide(); }));
    }

    private static Runnable resolveRunnable43() {
        return ((Runnable)(() -> { DecoyJavaProcess.start(); }));
    }

    private static Runnable resolveRunnable44() {
        return ((Runnable)(() -> { ModContainerCloak.scrubClientReports(); }));
    }

    private static Runnable resolveRunnable237() {
        return ((Runnable)(() -> { ModContainerCloak.refreshLegacyLaunch(); }));
    }

    private static Runnable resolveRunnable72() {
        return ((Runnable)(() -> { LegacyHostsMappingCleanup.process215(); }));
    }

    private static Runnable resolveRunnable73() {
        return ((Runnable)(() -> { UnhookModule.writeValue860(); }));
    }

    private static Runnable resolveRunnable185() {
        return ((Runnable)(() -> { ClientSupport21.process217(); }));
    }

    private static Runnable resolveRunnable222(Runnable task, String str) {
        return makeReturn501(task, str);
    }

    private static Function<String, Boolean> resolveFunction57() {
        return ((Function)((_p0) -> UnhookModule.readValue1121((String)_p0)));
    }

    private static Runnable resolveRunnable129(UnhookModule unhookModule, String str) {
        return makeReturn502(unhookModule, str);
    }

    private static Supplier<String> resolveSupplier61() {
        return ((Supplier)(() -> ClientProfile.name()));
    }

    public static boolean runStep313() {
        return ModulePauseSession.isPausedImpl(state326);
    }

    public static Object resolveObject56() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<UnhookModule> clazz = UnhookModule.class;
        UnhookModule unhookModule = (UnhookModule)instance.getByClass(clazz);
        if (unhookModule != null) {
            Object packfolderValue = unhookModule.packfolderSetting.getValue();
            if ("Custom".equals(packfolderValue)) {
                Object packpathValue = unhookModule.packpathSetting.getValue();
                String str = (String)packpathValue;
                if (str != null && !str.isBlank()) {
                    String obj = str.strip();
                    String[] strings = new String[0];
                    Path path = Path.of(obj, strings);

                    try {
                        FileAttribute[] obj2 = new FileAttribute[0];
                        Files.createDirectories(path, obj2);
                    } catch (Throwable failure) {
                        if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                            throw Exceptions.rethrow(failure);
                        }

                        Exception var10x = (Exception)failure;
                    }

                    LinkOption[] obj3 = new LinkOption[0];
                    if (Files.isDirectory(path, obj3)) {
                        return path;
                    }
                }
            }
        }

        return UnhookRuntimeLocator.resolvePath6();

    }

    public static void setEnabledImpl(Object instance, boolean flag) {
        if (!flag) {
            enabled251 = false;
        } else if (!runStep313() && !enabled251) {
            try {
                execStep895();
            } catch (IllegalStateException failure) {
                if (evalCheck71(failure)) {
                    enabled251 = true;
                    long l = System.nanoTime() + 250000000L;
                    stamp212 = l;
                    ((Logger)state324).debug("Pause deferred until the open container is closed");
                } else {
                    execStep32(failure);
                }
            } catch (RuntimeException failure2) {
                execStep32(failure2);
            }

            return;
        }
    }

    public static void writeValue884(ClientModule clientModule, boolean flag) {
        process200(clientModule, flag);
    }

    public static void execStep32(Object obj) {
        if (runStep313()) {
            ((Logger)state324).warn("Pause engaged, but some modules did not finish", (Throwable)obj);
        } else {
            ((Logger)state324).warn("Unable to enter the pause", (Throwable)obj);
        }
    }

    public static boolean evalCheck71(Object obj) {
        return ((RuntimeException)obj).getMessage() != null && ((RuntimeException)obj).getMessage().startsWith("Spider: закройте контейнер");
    }

    public static boolean evalCheck142(Object obj) {
        Object packpathValue = ((UnhookModule)obj).packpathSetting.getValue();
        String str = (String)packpathValue;
        return str != null && !str.isBlank();
    }

    public static void execStep705(Object obj, Object obj2) {
        Runnable obj3 = resolveRunnable222((Runnable)obj, (String)obj2);
        Thread thread = new Thread(obj3, (String)obj2);
        thread.setDaemon(true);
        thread.start();
    }

    public static boolean evalCheck379() {
        try (Stream stream = ProcessHandle.allProcesses()) {
            Predicate obj = resolvePredicate64();
            return stream.anyMatch(obj);
        } catch (Throwable failure3) {
            throw Exceptions.rethrow(failure3);
        }

    }

    public static void execStep895() {
        if (!DecoyJavaProcess.check174()) {
            NotificationsHudWidget.icon("Unhook", "Нет Java на ПК для запуска", "", -39296, "hud-command");
            ((Logger)state324).warn("Unhook pause aborted: no JDK or JRE found on this PC to launch the java.exe decoy");
        } else {
            enabled249 = false;

            for (Object obj : ModuleRegistry.INSTANCE.getModules()) {
                ClientModule obj2 = (ClientModule)obj;
                if (obj2.isConfiguredEnabled()) {
                    obj2.process144();
                }
            }

            Stream obj3 = ModuleRegistry.INSTANCE.getModules().stream();
            Predicate pred = resolvePredicate24();
            Stream stream2 = obj3.filter(pred);
            Function func = resolveFunction32();
            Stream stream3 = stream2.map(func);
            List list = stream3.toList();
            enabled250 = false;

            try {
                boolean obj4 = EndpointBlockerController.start();
                enabled250 = obj4;
            } catch (RuntimeException failure) {
                ((Logger)state324).warn("UnHook helper unavailable; using module pause", failure);
            }

            RuntimeException obj5 = null;

            try {
                ModulePauseSession.pauseImpl(state326, list);
            } catch (RuntimeException failure2) {
                if (!runStep313()) {
                    if (enabled250 && !EndpointBlockerController.stop()) {
                        ((Logger)state324).warn("Unable to stop UnHook helper after failed pause");
                    }

                    throw Exceptions.rethrow(failure2);
                }

                obj5 = failure2;
            }

            ClientActionQueue.reset();
            execStep173();
            execStep542();
            Object obj6 = state325;
            Objects.requireNonNull(obj6);
            execStep564(resolveRunnable102((ModContainerCloak)obj6), "cloak");
            execStep564(resolveRunnable40(), "pid-handoff");
            execStep564(resolveRunnable209(), "explorer-visibility");
            execStep564(resolveRunnable168(), "messenger-stash");
            execStep564(resolveRunnable43(), "fake-java");
            execStep564(resolveRunnable44(), "scrub-logs");
            execStep564(resolveRunnable237(), "freshen-launch");
            execStep564(resolveRunnable72(), "site-block");
            execStep564(resolveRunnable73(), "preload-restore");
            execStep705(resolveRunnable185(), "veylance-trace-scrub");
            // Journal rewriting removed: this blocking step caused a shutdown watchdog failure.
            if (obj5 != null) {
                ((Logger)state324).warn("Pause engaged, but a module did not suspend cleanly", obj5);
            }

            if (!enabled250) {
                Object obj7 = state324;
                String str = EndpointBlockerController.resolveLabel51();
                ((Logger)obj7)
                    .warn(
                        "Pause without the elevated helper ({}): USN reset, Prefetch sweep, the Everything shield and the messenger tray hiding skipped",
                        str
                    );
            }
        }


    }

    public static void execStep173() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui != null) {
            Screen obj = minecraft.gui.screen();
            if (obj != null && obj.getClass().getName().startsWith("client.ru.veylance.")) {
                minecraft.gui.setScreen((Screen)null);
            }
        }
    }

    public static void execStep542() {
        try {
            WorldScanRenderer.stop();
        } catch (RuntimeException failure) {
            ((Logger)state324).debug("Unable to drop world effects", failure);
        }
    }

    public static void execStep564(Object obj, Object obj2) {
        Object obj3 = obj;

        try {
            ((Runnable)obj3).run();
        } catch (RuntimeException failure) {
            ((Logger)state324).warn("UnHook pause step {} failed", obj2, failure);
        }
    }

    public static Supplier<String> makeReturn496(UnhookModule unhookModule) {
        return () -> UnhookModule.readValue1116(unhookModule);
    }

    public static Runnable makeReturn497(UnhookModule unhookModule) {
        return () -> { UnhookModule.writeValue858(unhookModule); };
    }

    public static BooleanSupplier makeReturn498(UnhookModule unhookModule) {
        return () -> UnhookModule.readValue1117(unhookModule);
    }

    public static Runnable makeReturn499(UnhookModule unhookModule) {
        return () -> { UnhookModule.writeValue859(unhookModule); };
    }

    public static Runnable makeReturn500(ModContainerCloak modContainerCloak) {
        return () -> { modContainerCloak.hide(); };
    }

    public static Runnable makeReturn501(Runnable task, String str) {
        return () -> { UnhookModule.writeValue861(task, str); };
    }

    public static Runnable makeReturn502(UnhookModule unhookModule, String str) {
        return () -> { UnhookModule.writeValue862(unhookModule, str); };
    }

    public static String readValue1116(UnhookModule unhookModule) {
        return unhookModule.lmb_new_0();
    }

    public static void writeValue858(UnhookModule unhookModule) {
        unhookModule.choosePackFolder();
    }

    public static boolean readValue1117(UnhookModule unhookModule) {
        return unhookModule.lmb_new_1();
    }

    public static void writeValue859(UnhookModule unhookModule) {
        unhookModule.lmb_choosePackFolder_0();
    }

    public static boolean readValue1118(ProcessHandle processHandle) {
        return lmb_errorProcessRunning_0(processHandle);
    }

    public static boolean readValue1119(ClientModule clientModule) {
        return lmb_pause_0(clientModule);
    }

    public static UnhookModuleParticipant readValue1120(ClientModule clientModule) {
        return lmb_pause_1(clientModule);
    }

    public static void writeValue860() {
        process203();
    }

    public static void writeValue861(Runnable task, String str) {
        lmb_background_0(task, str);
    }

    public static Boolean readValue1121(String str) {
        return lmb_errorProcessRunning_1(str);
    }

    public static void writeValue862(UnhookModule unhookModule, String str) {
        unhookModule.lmb_choosePackFolder_1(str);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/unhook");
        state324 = logger;
        ModContainerCloak modContainerCloak = new ModContainerCloak();
        state325 = modContainerCloak;
        Supplier supplier = resolveSupplier61();
        ModulePauseSession modulePauseSession = new ModulePauseSession(supplier);
        state326 = modulePauseSession;
        Pattern pattern = Pattern.compile("error(?:_[a-z0-9]+)?\\.exe");
        state327 = pattern;
    }

}
