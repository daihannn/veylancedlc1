package ru.veylance.client.module.misc;
import ru.veylance.client.module.ActionSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.api.VeylanceApiClient;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.module.StringSetting;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.veylance.client.util.Exceptions;

public final class PartyModule extends ClientModule {
    private final StringSetting codeSetting;
    private final ActionSetting joinSetting;
    private final ActionSetting createSetting;
    private volatile String label358;
    private volatile String label359;
    private volatile long stamp210;
    private volatile boolean enabled247;
    private final ActionSetting copySetting;
    private final KeyBindSetting markSetting;
    private boolean enabled248;

    public PartyModule() {
        super("party", "Party", ModuleCategory.MISC, "hud-box", 0.0F, false);
        this.codeSetting = (StringSetting)this.addSetting(new StringSetting("code", "Код пати", ""));
        Supplier supplier = resolveSupplier27(this);
        Runnable task = resolveRunnable3(this);
        this.joinSetting = (ActionSetting)this.addSetting(
            new ActionSetting("join", "Вступить по коду", "6 цифр от создателя пати", "users", "Вступить", supplier, task)
        );
        Supplier supplier2 = resolveSupplier12(this);
        Runnable task2 = resolveRunnable166(this);
        this.createSetting = (ActionSetting)this.addSetting(
            new ActionSetting("create", "Пати", "Создать свою или выйти из текущей", "plus", "Создать", supplier2, task2)
        );
        this.label358 = "";
        this.label359 = "";
        Supplier supplier3 = resolveSupplier56();
        Runnable task3 = resolveRunnable76(this);
        this.copySetting = (ActionSetting)this.addSetting(
            new ActionSetting("copy", "Код текущей пати", "Скопировать, чтобы отправить друзьям", "copy", "—", supplier3, task3)
        );
        this.markSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("mark", "Поставить метку"));
        StringSetting codeSetting = this.codeSetting;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier76();
        codeSetting.setVisibility(booleanSupplier);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        VeylanceApiClient.process105();
        }

    private void createOrLeave() {
        Object instance = this;
        if (!((PartyModule)instance).enabled247) {
            if (VeylanceApiClient.party() != null) {
                VeylanceApiClient.reset19();
                execStep229(instance, "create", "Вы вышли из пати", false);
            } else {
                Runnable obj = resolveRunnable200((PartyModule)instance);
                execStep126(instance, "create", obj);
            }
        }
        }

    private void join() {
        Object instance = this;
        if (!((PartyModule)instance).enabled247) {
            Object codeValue = ((PartyModule)instance).codeSetting.getValue();
            String str = ((String)codeValue).replaceAll("\\D", "");
            if (str.length() != 6) {
                execStep229(instance, "join", "Введите 6 цифр в «Код пати»", false);
            } else {
                Runnable obj = resolveRunnable69((PartyModule)instance, str);
                execStep126(instance, "join", obj);
            }
        }
        }

    private void process199() {
        Object obj = this;
        VeylanceApiClient.Party party2 = VeylanceApiClient.party();
        if (party2 != null) {
            KeyboardHandler keyboardHandler = Minecraft.getInstance().keyboardHandler;
            Object codeResult = VeylanceApiClient.Party.codeImpl(party2);
            keyboardHandler.setClipboard((String)codeResult);
            Object codeResult2 = VeylanceApiClient.Party.codeImpl(party2);
            NotificationsHudWidget.push(("Код " + codeResult2 + " скопирован"), "copy");
        }
        }

    public void handleKey(Minecraft var1_arg, int i, int i2) {
        Object instance = this;
        Object obj = var1_arg;
        int keyCode = ((PartyModule)instance).markSetting.getKeyCode();
        if (i == keyCode && KeybindNames.isValidBind(i)) {
            if (i2 == 0) {
                ((PartyModule)instance).enabled248 = false;
            } else if (i2 == 1
                && !((PartyModule)instance).enabled248
                && ((PartyModule)instance).isEnabled()
                && ((Minecraft)obj).gui.screen() == null
                && ((Minecraft)obj).player != null
                && ((Minecraft)obj).level != null) {
                ((PartyModule)instance).enabled248 = true;
                if (VeylanceApiClient.party() == null) {
                    NotificationsHudWidget.push("Сначала создайте пати или вступите", "pin");
                } else {
                    HitResult obj2 = ((Minecraft)obj).player.pick(256.0, 1.0F, false);
                    Type type = obj2.getType();
                    Type block = Type.BLOCK;
                    Vec3 vec;
                    if (type == block) {
                        vec = Vec3.atCenterOf(((BlockHitResult)obj2).getBlockPos()).add(0.0, 0.5, 0.0);
                    } else {
                        vec = obj2.getLocation();
                    }

                    Type type2 = obj2.getType();
                    Type block2 = Type.BLOCK;
                    String str;
                    if (type2 == block2) {
                        ClientLevel level = ((Minecraft)obj).level;
                        BlockPos blockPos = ((BlockHitResult)obj2).getBlockPos();
                        str = level.getBlockState(blockPos).getBlock().getName().getString();
                    } else {
                        str = "";
                    }

                    double x = vec.x;
                    double y = vec.y;
                    double z = vec.z;
                    String str2 = ((Minecraft)obj).level.dimension().identifier().toString();
                    Consumer consumer = resolveConsumer33();
                    VeylanceApiClient.mark(x, y, z, str2, str, consumer);
                    NotificationsHudWidget.push("Метка отправлена пати", "pin");
                }
            }
        }
        }

    private static void lmb_handleKey_0(String var0_arg) {
        Object obj = var0_arg;
        NotificationsHudWidget.push(("Метка: " + obj), "pin");
        }

    private void lmb_online_0(Runnable var1_arg, String var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        long obj4 = System.currentTimeMillis() + 10000L;

        while (true) {
            VeylanceApiClient.State obj5 = VeylanceApiClient.state();
            VeylanceApiClient.State online = VeylanceApiClient.State.ONLINE;
            if (obj5 == online || Long.compare(System.currentTimeMillis(), obj4) >= 0) {
                Minecraft minecraft = Minecraft.getInstance();
                Runnable task = resolveRunnable177((PartyModule)obj, (Runnable)obj2, (String)obj3);
                minecraft.execute(task);
                return;
            }

            try {
                Thread.sleep(100L);
            } catch (Throwable failure) {
                if (failure instanceof InterruptedException interruptedException) {
                    return;
                }

                throw Exceptions.rethrow(failure);
            }
        }

        }

    private void lmb_online_1(Runnable var1_arg, String var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        VeylanceApiClient.State state2 = VeylanceApiClient.state();
        VeylanceApiClient.State online = VeylanceApiClient.State.ONLINE;
        if (state2 == online) {
            ((Runnable)obj2).run();
        } else {
            execStep229(obj, obj3, "Нет связи с сервером Veylance", false);
        }
        }

    private void lmb_join_0(String var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Consumer consumer = resolveConsumer14((PartyModule)obj);
        Consumer consumer2 = resolveConsumer32((PartyModule)obj);
        VeylanceApiClient.partyJoin((String)obj2, consumer, consumer2);
        }

    private void lmb_join_2(String var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        String str = ("Ошибка: " + obj2);
        execStep229(obj, "join", str, false);
        }

    private void lmb_join_1(String var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        String str = ("Вы в пати " + obj2);
        execStep229(obj, "join", str, false);
        }

    private void lmb_createOrLeave_0() {
        Object obj = this;
        Consumer consumer = resolveConsumer27((PartyModule)obj);
        Consumer consumer2 = resolveConsumer21((PartyModule)obj);
        VeylanceApiClient.partyCreate(consumer, consumer2);
        }

    private void lmb_createOrLeave_2(String var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        String str = ("Ошибка: " + obj2);
        execStep229(obj, "create", str, false);
        }

    private void lmb_createOrLeave_1(String var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Minecraft.getInstance().keyboardHandler.setClipboard((String)obj2);
        ((PartyModule)obj).codeSetting.setValue((String)obj2);
        String str = ("Код " + obj2 + " скопирован");
        execStep229(obj, "create", str, false);
        }

    private static boolean lmb_new_3() {
        return true;
        }

    private static String lmb_new_2() {
        VeylanceApiClient.Party obj = VeylanceApiClient.party();
        Object obj2;
        if (obj == null) {
            obj2 = "нет пати";
        } else {
            obj2 = VeylanceApiClient.Party.codeImpl(VeylanceApiClient.party());
        }

        return (String)(obj2);
        }

    private String lmb_new_1() {
        Object obj = this;
        VeylanceApiClient.Party party2 = VeylanceApiClient.party();
        String str;
        if (party2 == null) {
            str = "Создать";
        } else {
            str = "Выйти";
        }

        return (String)(resolveObject463(obj, "create", str));
        }

    private String lmb_new_0() {
        Object obj = this;
        return (String)(resolveObject463(obj, "join", "Вступить"));
        }

    private static Supplier<String> resolveSupplier27(PartyModule partyModule) {
        return makeReturn55(partyModule);
    }

    private static Runnable resolveRunnable3(PartyModule partyModule) {
        return makeReturn56(partyModule);
    }

    private static Supplier<String> resolveSupplier12(PartyModule partyModule) {
        return makeReturn57(partyModule);
    }

    private static Runnable resolveRunnable166(PartyModule partyModule) {
        return makeReturn58(partyModule);
    }

    private static Supplier<String> resolveSupplier56() {
        return ((Supplier)(() -> PartyModule.readValue270()));
    }

    private static Runnable resolveRunnable76(PartyModule partyModule) {
        return makeReturn59(partyModule);
    }

    private static BooleanSupplier resolveBooleanSupplier76() {
        return ((BooleanSupplier)(() -> PartyModule.readValue272()));
    }

    private static Runnable resolveRunnable200(PartyModule partyModule) {
        return makeReturn60(partyModule);
    }

    private static Runnable resolveRunnable69(PartyModule partyModule, String str) {
        return makeReturn61(partyModule, str);
    }

    private static Runnable resolveRunnable233(PartyModule partyModule, Runnable task, String str) {
        return makeReturn62(partyModule, task, str);
    }

    private static Consumer<String> resolveConsumer33() {
        return ((Consumer)((_p0) -> { PartyModule.writeValue183((String)_p0); }));
    }

    private static Runnable resolveRunnable177(PartyModule partyModule, Runnable task, String str) {
        return makeReturn63(partyModule, task, str);
    }

    private static Consumer<String> resolveConsumer14(PartyModule partyModule) {
        return makeReturn64(partyModule);
    }

    private static Consumer<String> resolveConsumer32(PartyModule partyModule) {
        return makeReturn65(partyModule);
    }

    private static Consumer<String> resolveConsumer27(PartyModule partyModule) {
        return makeReturn66(partyModule);
    }

    private static Consumer<String> resolveConsumer21(PartyModule partyModule) {
        return makeReturn67(partyModule);
    }

    public static void execStep126(Object obj, Object obj2, Object obj3) {
        VeylanceApiClient.State obj4 = VeylanceApiClient.state();
        VeylanceApiClient.State online = VeylanceApiClient.State.ONLINE;
        if (obj4 == online) {
            execStep229(obj, obj2, "…", true);
            ((Runnable)obj3).run();
        } else {
            execStep229(obj, obj2, "Подключение…", true);
            VeylanceApiClient.process105();
            Runnable task = resolveRunnable233((PartyModule)obj, (Runnable)obj3, (String)obj2);
            Thread thread = new Thread(task, "Veylance party connect");
            thread.setDaemon(true);
            thread.start();
        }
    }

    public static void execStep229(Object obj, Object obj2, Object obj3, boolean flag) {
        boolean obj4 = flag;
        ((PartyModule)obj).label358 = (String)obj2;
        ((PartyModule)obj).label359 = (String)obj3;
        long l = System.currentTimeMillis();
        ((PartyModule)obj).stamp210 = l;
        ((PartyModule)obj).enabled247 = flag;
        if (!obj4) {
            NotificationsHudWidget.push((String)obj3, "users");
        }
    }

    public static Object resolveObject463(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj3;
        String str = ((PartyModule)obj).label358;
        if (!((String)obj2).equals(str)) {
            return obj3;
        }

        if (((PartyModule)obj).enabled247) {
            return ((PartyModule)obj).label359;
        }

        long obj5 = System.currentTimeMillis();
        long l = ((PartyModule)obj).stamp210;
        if (Long.compare(obj5 - l, 4000L) < 0) {
            obj4 = ((PartyModule)obj).label359;
        }

        return obj4;
    }

    public static Supplier<String> makeReturn55(PartyModule partyModule) {
        return () -> PartyModule.readValue268(partyModule);
    }

    public static Runnable makeReturn56(PartyModule partyModule) {
        return () -> { PartyModule.writeValue177(partyModule); };
    }

    public static Supplier<String> makeReturn57(PartyModule partyModule) {
        return () -> PartyModule.readValue269(partyModule);
    }

    public static Runnable makeReturn58(PartyModule partyModule) {
        return () -> { PartyModule.writeValue178(partyModule); };
    }

    public static Runnable makeReturn59(PartyModule partyModule) {
        return () -> { PartyModule.writeValue179(partyModule); };
    }

    public static Runnable makeReturn60(PartyModule partyModule) {
        return () -> { PartyModule.writeValue180(partyModule); };
    }

    public static Runnable makeReturn61(PartyModule partyModule, String str) {
        return () -> { PartyModule.writeValue181(partyModule, str); };
    }

    public static Runnable makeReturn62(PartyModule partyModule, Runnable task, String str) {
        return () -> { PartyModule.writeValue182(partyModule, task, str); };
    }

    public static Runnable makeReturn63(PartyModule partyModule, Runnable task, String str) {
        return () -> { PartyModule.writeValue184(partyModule, task, str); };
    }

    public static Consumer<String> makeReturn64(PartyModule partyModule) {
        return (_p0) -> { PartyModule.writeValue185(partyModule, (String)_p0); };
    }

    public static Consumer<String> makeReturn65(PartyModule partyModule) {
        return (_p0) -> { PartyModule.writeValue186(partyModule, (String)_p0); };
    }

    public static Consumer<String> makeReturn66(PartyModule partyModule) {
        return (_p0) -> { PartyModule.writeValue187(partyModule, (String)_p0); };
    }

    public static Consumer<String> makeReturn67(PartyModule partyModule) {
        return (_p0) -> { PartyModule.writeValue188(partyModule, (String)_p0); };
    }

    public static String readValue268(PartyModule partyModule) {
        return partyModule.lmb_new_0();
    }

    public static void writeValue177(PartyModule partyModule) {
        partyModule.join();
    }

    public static String readValue269(PartyModule partyModule) {
        return partyModule.lmb_new_1();
    }

    public static void writeValue178(PartyModule partyModule) {
        partyModule.createOrLeave();
    }

    public static String readValue270() {
        return lmb_new_2();
    }

    public static void writeValue179(PartyModule partyModule) {
        partyModule.process199();
    }

    public static boolean readValue272() {
        return lmb_new_3();
    }

    public static void writeValue180(PartyModule partyModule) {
        partyModule.lmb_createOrLeave_0();
    }

    public static void writeValue181(PartyModule partyModule, String str) {
        partyModule.lmb_join_0(str);
    }

    public static void writeValue182(PartyModule partyModule, Runnable task, String str) {
        partyModule.lmb_online_0(task, str);
    }

    public static void writeValue183(String str) {
        lmb_handleKey_0(str);
    }

    public static void writeValue184(PartyModule partyModule, Runnable task, String str) {
        partyModule.lmb_online_1(task, str);
    }

    public static void writeValue185(PartyModule partyModule, String str) {
        partyModule.lmb_join_1(str);
    }

    public static void writeValue186(PartyModule partyModule, String str) {
        partyModule.lmb_join_2(str);
    }

    public static void writeValue187(PartyModule partyModule, String str) {
        partyModule.lmb_createOrLeave_1(str);
    }

    public static void writeValue188(PartyModule partyModule, String str) {
        partyModule.lmb_createOrLeave_2(str);
    }

}
