package ru.veylance.client.module.misc;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.NameProtectionText;
import ru.veylance.client.module.StringSetting;

import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import ru.veylance.client.util.RecordSupport;

public final class NameProtectModule extends ClientModule {
    public static final String label355 = "Veylance.fun";
    public static final String label356 = "1337";
    private static volatile NameProtectModule nameProtectModule1;
    private static final AtomicInteger atomicInteger3;
    private static final AtomicInteger atomicInteger4;
    private static final ThreadLocal threadLocal1;
    private static final ThreadLocal threadLocal3;
    private final StringSetting nameSetting = (StringSetting)this.addSetting(new StringSetting("name", "Nickname", "Veylance.fun"));
    private final BooleanSetting booleanSetting16 = (BooleanSetting)this.addSetting(new BooleanSetting("friends", "Hide friends", false));
    private final BooleanSetting booleanSetting17 = (BooleanSetting)this.addSetting(new BooleanSetting("anarchy", "Hide anarchy", true));
    private volatile NameProtectModule.CachedSnapshot cachedSnapshot1;

    public NameProtectModule() {
        super("nameprotect", "NameProtect", ModuleCategory.MISC, "hud-incognito", 0.0F, false);
        nameProtectModule1 = this;
        this.nameSetting.setVisibility(((BooleanSupplier)(() -> NameProtectModule.readValue182())));
        Runnable task = makeRunnable364(this);
        this.nameSetting.setChangeListener(task);
        this.booleanSetting16.setChangeListener(task);
        this.booleanSetting17.setChangeListener(task);
    }

    public String normalizeText6() {
        String obj = this.nameSetting.getValue();
        if (obj == null) {
            return "Veylance.fun";
        }

        String obj2 = obj.strip();
        return obj2.isEmpty() ? "Veylance.fun" : obj2;
    }

    public boolean check137() {
        return this.booleanSetting16.getValue();
    }

    public boolean isValid8() {
        return this.booleanSetting17.getValue();
    }

    @Override
    protected void onEnable() {
        this.reset25();
    }

    @Override
    protected void onDisable() {
        this.reset25();
    }

    public static boolean active() {
        NameProtectModule obj = nameProtectModule1;
        return obj != null && obj.isEnabled();
    }

    public static int version() {
        NameProtectModule obj = nameProtectModule1;
        if (obj != null) {
            obj.resolveSnapshot();
        }

        return atomicInteger3.get();
    }

    public static void reset26() {
        atomicInteger4.incrementAndGet();
        NameProtectModule nameProtectModule = nameProtectModule1;
        if (nameProtectModule != null) {
            nameProtectModule.cachedSnapshot1 = null;
            atomicInteger3.incrementAndGet();
            if (nameProtectModule.isEnabled() && nameProtectModule.booleanSetting16.getValue()) {
                process196();
            }
        }
    }

    public static void process193() {
        threadLocal1.set((Integer)threadLocal1.get() + 1);
    }

    public static void process195() {
        int obj = (Integer)threadLocal1.get() - 1;
        threadLocal1.set(Math.max(0, obj));
    }

    public static boolean check139() {
        return (Integer)threadLocal1.get() > 0;
    }

    public static void process192() {
        threadLocal3.set((Integer)threadLocal3.get() + 1);
    }

    public static void process194() {
        int obj = (Integer)threadLocal3.get() - 1;
        threadLocal3.set(Math.max(0, obj));
    }

    public static boolean check138() {
        return (Integer)threadLocal3.get() > 0;
    }

    public static String resolveLabel47(String str) {
        NameProtectModule obj = resolveNameProtectModule();
        return obj != null && !check139() ? obj.normalizeText6() : str;
    }

    public static String resolveLabel46(String str) {
        if (str != null && !str.isEmpty() && !check139()) {
            NameProtectModule obj = resolveNameProtectModule();
            if (obj == null) {
                return str;
            }

            NameProtectionText.Snapshot obj2 = obj.resolveSnapshot();
            boolean flag = check138() && obj.booleanSetting17.getValue();
            return obj2.isEmpty() && !flag ? str : NameProtectionText.protect(str, obj2, flag);
        } else {
            return str;
        }
    }

    public static FormattedCharSequence resolveFormattedCharSequence(FormattedCharSequence formattedCharSequence) {
        if (formattedCharSequence != null && !check139()) {
            NameProtectModule obj = resolveNameProtectModule();
            if (obj == null) {
                return formattedCharSequence;
            }

            NameProtectionText.Snapshot obj2 = obj.resolveSnapshot();
            boolean flag = check138() && obj.booleanSetting17.getValue();
            return obj2.isEmpty() && !flag ? formattedCharSequence : NameProtectionText.protect(formattedCharSequence, obj2, flag);
        } else {
            return formattedCharSequence;
        }
    }

    public static FormattedText resolveFormattedText(FormattedText formattedText) {
        if (formattedText != null && !check139()) {
            NameProtectModule obj = resolveNameProtectModule();
            if (obj == null) {
                return formattedText;
            }

            NameProtectionText.Snapshot obj2 = obj.resolveSnapshot();
            boolean flag = check138() && obj.booleanSetting17.getValue();
            return obj2.isEmpty() && !flag ? formattedText : NameProtectionText.protect(formattedText, obj2, flag);
        } else {
            return formattedText;
        }
    }

    public static Component resolveComponent3(Component component) {
        if (component != null && !check139()) {
            NameProtectModule obj = resolveNameProtectModule();
            if (obj == null) {
                return component;
            }

            NameProtectionText.Snapshot obj2 = obj.resolveSnapshot();
            boolean flag = check138() && obj.booleanSetting17.getValue();
            return obj2.isEmpty() && !flag ? component : NameProtectionText.protect(component, obj2, flag);
        } else {
            return component;
        }
    }

    private static NameProtectModule resolveNameProtectModule() {
        NameProtectModule obj = nameProtectModule1;
        return obj != null && obj.isEnabled() ? obj : null;
    }

    private NameProtectionText.Snapshot resolveSnapshot() {
        boolean enabled = this.isEnabled();
        String str = this.normalizeText6();
        boolean flag = this.booleanSetting16.getValue();
        int i = atomicInteger4.get();
        Minecraft minecraft = Minecraft.getInstance();
        String str2 = minecraft != null && minecraft.getUser() != null ? minecraft.getUser().getName() : "";
        String str3 = minecraft != null && minecraft.player != null ? minecraft.player.getGameProfile().name() : "";
        NameProtectModule.CachedSnapshot cachedSnapshot = this.cachedSnapshot1;
        if (cachedSnapshot != null && cachedSnapshot.matches(enabled, str, flag, i, str2, str3)) {
            return NameProtectModule.CachedSnapshot.readSnapshot(cachedSnapshot);
        }

        NameProtectionText.Snapshot obj;
        if (!enabled) {
            obj = NameProtectionText.Snapshot.snapshot1;
        } else {
            ArrayList obj2 = new ArrayList();
            if (str2 != null && !str2.isBlank()) {
                obj2.add(str2);
            }

            if (str3 != null && !str3.isBlank()) {
                obj2.add(str3);
            }

            if (flag) {
                obj2.addAll(FriendsManager.INSTANCE.list());
            }

            obj = new NameProtectionText.Snapshot(str, obj2);
        }

        this.cachedSnapshot1 = new NameProtectModule.CachedSnapshot(enabled, str, flag, i, str2, str3, obj);
        atomicInteger3.incrementAndGet();
        return obj;
    }

    private void reset25() {
        this.cachedSnapshot1 = null;
        atomicInteger3.incrementAndGet();
        process196();
    }

    private static void process196() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null) {
            minecraft.execute(makeRunnable365(minecraft));
        }
    }

    private static void lmb_refreshChat_0(Minecraft mc) {
        if (mc.gui != null && mc.gui.hud != null && mc.gui.hud.getChat() != null) {
            mc.gui.hud.getChat().rescaleChat();
        }
    }

    private void lmb_new_1() {
        this.notifyStateChanged();
        this.reset25();
    }

    private static boolean lmb_new_0() {
        return true;
    }

    private static Integer lmb_static_1() {
        return 0;
    }

    private static Integer lmb_static_0() {
        return 0;
    }

    private static Supplier<Integer> resolveSupplier77() {
        return ((Supplier)(() -> NameProtectModule.readValue183()));
    }

    private static Supplier<Integer> resolveSupplier39() {
        return ((Supplier)(() -> NameProtectModule.readValue184()));
    }

    public static Runnable makeRunnable364(NameProtectModule nameProtectModule) {
        return () -> { NameProtectModule.writeValue112(nameProtectModule); };
    }

    public static Runnable makeRunnable365(Minecraft mc) {
        return () -> { NameProtectModule.writeValue113(mc); };
    }

    public static boolean readValue182() {
        return lmb_new_0();
    }

    public static void writeValue112(NameProtectModule nameProtectModule) {
        nameProtectModule.lmb_new_1();
    }

    public static void writeValue113(Minecraft mc) {
        lmb_refreshChat_0(mc);
    }

    public static Integer readValue183() {
        return lmb_static_0();
    }

    public static Integer readValue184() {
        return lmb_static_1();
    }

    static {
        AtomicInteger atomicInteger = new AtomicInteger(1);
        atomicInteger3 = atomicInteger;
        AtomicInteger atomicInteger2 = new AtomicInteger(0);
        atomicInteger4 = atomicInteger2;
        ThreadLocal threadLocal = ThreadLocal.withInitial(resolveSupplier77());
        threadLocal1 = threadLocal;
        ThreadLocal threadLocal2 = ThreadLocal.withInitial(resolveSupplier39());
        threadLocal3 = threadLocal2;
    }

    public record CachedSnapshot(
        boolean enabled, String replacement, boolean hideFriends, int friendEpoch, String userNick, String playerNick, NameProtectionText.Snapshot snapshot
    ) {
        public boolean matches(boolean flag, String str, boolean flag2, int i, String str2, String str3) {
            return this.enabled == flag
                && this.hideFriends == flag2
                && this.friendEpoch == i
                && Objects.equals(this.replacement, str)
                && Objects.equals(this.userNick, str2)
                && Objects.equals(this.playerNick, str3);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                NameProtectModule.CachedSnapshot.class,
                "enabled;replacement;hideFriends;friendEpoch;userNick;playerNick;snapshot",
                "1:enabled\n1:replacement\n1:hideFriends\n1:friendEpoch\n1:userNick\n1:playerNick\n1:snapshot"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                NameProtectModule.CachedSnapshot.class,
                "enabled;replacement;hideFriends;friendEpoch;userNick;playerNick;snapshot",
                "1:enabled\n1:replacement\n1:hideFriends\n1:friendEpoch\n1:userNick\n1:playerNick\n1:snapshot"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                NameProtectModule.CachedSnapshot.class,
                "enabled;replacement;hideFriends;friendEpoch;userNick;playerNick;snapshot",
                "1:enabled\n1:replacement\n1:hideFriends\n1:friendEpoch\n1:userNick\n1:playerNick\n1:snapshot"
            );
        }

        public static NameProtectionText.Snapshot readSnapshot(NameProtectModule.CachedSnapshot cachedSnapshot) {
            return cachedSnapshot.snapshot;
        }
    }

}
