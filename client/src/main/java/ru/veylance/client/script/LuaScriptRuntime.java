package ru.veylance.client.script;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.util.JavascriptRuntime;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.misc.ScriptModule;
import ru.veylance.client.gui.ScriptWorldRenderer;
import ru.veylance.client.gui.WidgetDrawing;

import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaBoolean;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaInteger;
import org.luaj.vm2.LuaString;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.jse.JsePlatform;
import ru.veylance.client.util.Exceptions;

public final class LuaScriptRuntime {
    public static final LuaScriptRuntime INSTANCE;
    private static final int count278 = 5;
    private final Map runningScripts;
    private Object graphics;
    private float viewWidth;
    private float viewHeight;
    public final ScriptWorldRenderer scriptWorldRenderer1;

    private LuaScriptRuntime() {
        this.runningScripts = new LinkedHashMap();
        this.scriptWorldRenderer1 = new ScriptWorldRenderer();
    }

    public void start(String str) {
        startImpl(this, str);
    }

    public void stop(String str, boolean flag) {
        stopImpl(this, str, flag);
    }

    public void reload(String str) {
        reloadImpl(this, str);
    }

    public boolean isRunning(String str) {
        return isRunningImpl(this, str);
    }

    public void tick() {
        tickImpl(this);
    }

    public void chat(String str) {
        chatImpl(this, str);
    }

    public void key(String str, boolean flag) {
        keyImpl(this, str, flag);
    }

    public void render2D(GuiGraphicsExtractor graphics, float viewWidth, float viewHeight) {
        render2DImpl(this, graphics, viewWidth, viewHeight);
    }

    public void render3D(LevelRenderContext context) {
        render3DImpl(this, context);
    }

    private static Entity resolveEntity(LuaValue var0_arg) {
        Object obj = var0_arg;
        boolean flag = ((LuaValue)obj).istable();
        int i;
        if (flag) {
            i = ((LuaValue)obj).get("id").optint(-1);
        } else {
            i = ((LuaValue)obj).optint(-1);
        }

        Entity obj2;
        if (i < 0) {
            obj2 = null;
        } else {
            obj2 = ScriptWorldRenderer.entityById(i);
        }

        return (Entity)(obj2);
        }

    private static float f(Varargs var0_arg, int i) {
        Object obj = var0_arg;
        return (float)((Varargs)obj).arg(i).optdouble(0.0);
        }

    private static int color(Varargs varargs, int i) {
        return colorImpl(varargs, i);
    }

    private static LuaValue lmb_sandbox_13() {
        return (LuaValue)(LuaValue.valueOf(WidgetDrawing.accent()));
        }

    private static LuaValue lmb_sandbox_12(long l) {
        return (LuaValue)(LuaValue.valueOf((System.nanoTime() - l) / 1.0E9));
        }

    private static LuaValue lmb_sandbox_11() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return (LuaValue)(LuaValue.valueOf(0));
        }

        ClientPacketListener connection = minecraft.player.connection;
        UUID uuid = minecraft.player.getUUID();
        PlayerInfo playerInfo = connection.getPlayerInfo(uuid);
        int i;
        if (playerInfo == null) {
            i = 0;
        } else {
            i = playerInfo.getLatency();
        }

        return (LuaValue)(LuaValue.valueOf(i));
        }

    private static LuaValue lmb_sandbox_10() {
        return (LuaValue)(LuaValue.valueOf(Minecraft.getInstance().getFps()));
        }

    private static LuaValue lmb_sandbox_6() {
        Minecraft minecraft = Minecraft.getInstance();
        LuaTable luaTable = new LuaTable();
        if (minecraft.level != null && minecraft.player != null) {
            int obj = 1;

            for (Object obj2 : minecraft.level.players()) {
                Player obj3 = (Player)obj2;
                LocalPlayer player = minecraft.player;
                if (obj3 != player) {
                    LuaTable luaTable2 = new LuaTable();
                    String str = obj3.getGameProfile().name();
                    float health = obj3.getHealth();
                    LocalPlayer player2 = minecraft.player;
                    double d = obj3.distanceTo(player2);
                    LuaInteger luaInteger = LuaValue.valueOf(obj3.getId());
                    luaTable2.set("id", luaInteger);
                    Object obj4 = LuaSupplierFunction.resolveObject166(resolveSupplier5(str));
                    luaTable2.set("name", (LuaValue)obj4);
                    Object obj5 = LuaSupplierFunction.resolveObject166(resolveSupplier26(health));
                    luaTable2.set("health", (LuaValue)obj5);
                    Object obj6 = LuaSupplierFunction.resolveObject166(resolveSupplier29(d));
                    luaTable2.set("distance", (LuaValue)obj6);
                    int i = obj++;
                    luaTable.set(i, luaTable2);
                }
            }

            return (LuaValue)(luaTable);
        } else {
            return (LuaValue)(luaTable);
        }
        }

    private static LuaValue lmb_sandbox_9(double d) {
        return (LuaValue)(LuaValue.valueOf(d));
        }

    private static LuaValue lmb_sandbox_8(float f) {
        return (LuaValue)(LuaValue.valueOf(f));
        }

    private static LuaValue lmb_sandbox_7(String var0_arg) {
        Object obj = var0_arg;
        return (LuaValue)(LuaValue.valueOf((String)obj));
        }

    private static LuaValue lmb_sandbox_5() {
        return (LuaValue)(Minecraft.getInstance().player != null && Minecraft.getInstance().player.isShiftKeyDown() ? LuaValue.valueOf(true) : LuaValue.valueOf(false));
        }

    private static LuaValue lmb_sandbox_4() {
        return (LuaValue)(Minecraft.getInstance().player != null && Minecraft.getInstance().player.onGround() ? LuaValue.valueOf(true) : LuaValue.valueOf(false));
        }

    private static LuaValue lmb_sandbox_3() {
        LocalPlayer player = Minecraft.getInstance().player;
        Object obj;
        if (player == null) {
            obj = LuaValue.valueOf(0);
        } else {
            obj = LuaValue.valueOf(Minecraft.getInstance().player.getHealth());
        }

        return (LuaValue)(obj);
        }

    private static LuaValue lmb_sandbox_2() {
        return (LuaValue)(LuaValue.valueOf(Minecraft.getInstance().getUser().getName()));
        }

    private static LuaValue lmb_sandbox_1(LuaValue var0_arg) {
        Object obj = var0_arg;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            ChatComponent chat = minecraft.gui.hud.getChat();
            MutableComponent component = Component.literal(((LuaValue)obj).tojstring());
            chat.addClientSystemMessage(component);
        }

        return (LuaValue)(LuaValue.NIL);
        }

    private static LuaValue lmb_sandbox_0(LuaValue var0_arg) {
        Object obj = var0_arg;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return (LuaValue)(LuaValue.NIL);
        }

        String obj2 = ((LuaValue)obj).checkjstring();
        if (obj2.startsWith("/")) {
            ClientPacketListener connection = minecraft.player.connection;
            String str = obj2.substring(1);
            connection.sendCommand(str);
        } else {
            minecraft.player.connection.sendChat(obj2);
        }

        return (LuaValue)(LuaValue.NIL);
        }

    private static Function<LuaValue, LuaValue> resolveFunction77() {
        return ((Function)((_p0) -> LuaScriptRuntime.readValue288((LuaValue)_p0)));
    }

    private static Function<LuaValue, LuaValue> resolveFunction27() {
        return ((Function)((_p0) -> LuaScriptRuntime.readValue289((LuaValue)_p0)));
    }

    private static Supplier<LuaValue> resolveSupplier38() {
        return ((Supplier)(() -> LuaScriptRuntime.readValue290()));
    }

    private static Supplier<LuaValue> resolveSupplier31() {
        return ((Supplier)(() -> LuaScriptRuntime.readValue291()));
    }

    private static Supplier<LuaValue> resolveSupplier84() {
        return ((Supplier)(() -> LuaScriptRuntime.readValue292()));
    }

    private static Supplier<LuaValue> resolveSupplier22() {
        return ((Supplier)(() -> LuaScriptRuntime.readValue293()));
    }

    private static Supplier<LuaValue> resolveSupplier16() {
        return ((Supplier)(() -> LuaScriptRuntime.readValue294()));
    }

    private static Supplier<LuaValue> resolveSupplier36() {
        return ((Supplier)(() -> LuaScriptRuntime.readValue295()));
    }

    private static Supplier<LuaValue> resolveSupplier66() {
        return ((Supplier)(() -> LuaScriptRuntime.readValue296()));
    }

    private static Supplier<LuaValue> resolveSupplier28(long l) {
        return makeReturn81(l);
    }

    private static Supplier<LuaValue> resolveSupplier97() {
        return ((Supplier)(() -> LuaScriptRuntime.readValue298()));
    }

    private static Supplier<LuaValue> resolveSupplier5(String str) {
        return makeReturn82(str);
    }

    private static Supplier<LuaValue> resolveSupplier26(float f) {
        return makeReturn83(f);
    }

    private static Supplier<LuaValue> resolveSupplier29(double d) {
        return makeReturn84(d);
    }

    public static Object readGraphics(LuaScriptRuntime luaScriptRuntime) {
        return luaScriptRuntime.graphics;
    }

    public static float readValue447(Varargs varargs, int i) {
        return f(varargs, i);
    }

    public static int readValue474(Varargs varargs, int i) {
        return color(varargs, i);
    }

    public static Entity readValue544(LuaValue luaValue) {
        return resolveEntity(luaValue);
    }

    public static void chatImpl(Object instance, Object obj) {
        Object obj2 = instance;
        if (!ModuleSuspension.isSuspended()) {
            LuaString obj3 = LuaValue.valueOf((String)obj);
            Collection col = ((LuaScriptRuntime)instance).runningScripts.values();
            LuaScriptRuntime.Running[] runningArr = new LuaScriptRuntime.Running[0];
            Object[] args = col.toArray(runningArr);
            LuaScriptRuntime.Running[] runningArr2 = (LuaScriptRuntime.Running[])args;
            int length = Array.getLength(runningArr2);

            for (int i = 0; i < length; i++) {
                Object obj4 = runningArr2[i];
                LuaValue[] luaValueArr = new LuaValue[]{obj3};
                execStep638(obj2, obj4, "onChat", luaValueArr);
            }

            JavascriptRuntime instance2 = JavascriptRuntime.INSTANCE;
            Object[] args2 = new Object[]{obj};
            JavascriptRuntime.eventImpl(instance2, "onChat", args2);
        }

    }

    public static int colorImpl(Object obj, int i) {
        return (int)((long)((Varargs)obj).arg(i).optdouble(4.294967295E9));
    }

    public static boolean isRunningImpl(Object instance, Object obj) {
        return ((LuaScriptRuntime)instance).runningScripts.containsKey(obj) || JavascriptRuntime.isRunningImpl(JavascriptRuntime.INSTANCE, obj);
    }

    public static void keyImpl(Object instance, Object obj, boolean flag) {
        Object obj2 = instance;
        Object obj3 = obj;
        boolean flag2 = flag;
        if (!ModuleSuspension.isSuspended()) {
            Collection obj4 = ((LuaScriptRuntime)instance).runningScripts.values();
            LuaScriptRuntime.Running[] runningArr = new LuaScriptRuntime.Running[0];
            Object[] args = obj4.toArray(runningArr);
            LuaScriptRuntime.Running[] runningArr2 = (LuaScriptRuntime.Running[])args;
            int length = Array.getLength(runningArr2);

            for (int i = 0; i < length; i++) {
                Object obj5 = runningArr2[i];
                LuaValue[] luaValueArr = new LuaValue[2];
                LuaString luaString = LuaValue.valueOf((String)obj3);
                luaValueArr[0] = luaString;
                LuaBoolean luaBoolean = LuaValue.valueOf(flag2);
                luaValueArr[1] = luaBoolean;
                execStep638(obj2, obj5, "onKey", luaValueArr);
            }

            JavascriptRuntime instance2 = JavascriptRuntime.INSTANCE;
            Object[] args2 = new Object[]{obj3, null};
            Boolean flag3 = flag2;
            args2[1] = flag3;
            JavascriptRuntime.eventImpl(instance2, "onKey", args2);
        }

    }

    public static void reloadImpl(Object instance, Object obj) {
        if (((LuaScriptRuntime)instance).runningScripts.containsKey(obj) || JavascriptRuntime.isRunningImpl(JavascriptRuntime.INSTANCE, obj)) {
            stopImpl(instance, obj, true);
            startImpl(instance, obj);
        }
    }

    public static void startImpl(Object instance, Object obj) {
        Object obj2 = obj;
        stopImpl(instance, obj, false);
        Locale root = Locale.ROOT;
        if (((String)obj).toLowerCase(root).endsWith(".js")) {
            JavascriptRuntime.startImpl(JavascriptRuntime.INSTANCE, obj);
        } else {
            String obj4;
            try {
                Path obj3 = ((Path)ScriptRepository.directoryImpl(ScriptRepository.INSTANCE)).resolve((String)obj2);
                Charset utf8 = StandardCharsets.UTF_8;
                obj4 = Files.readString(obj3, utf8);
            } catch (Throwable failure) {
                if (failure instanceof Exception ex) {
                    ScriptRepository instance2 = ScriptRepository.INSTANCE;
                    String str = ("Не удалось прочитать " + obj);
                    ScriptRepository.execStep515(instance2, str, false);
                    return;
                }

                throw Exceptions.rethrow(failure);
            }

            Object obj5 = resolveObject348(instance, obj);
            LuaScriptRuntime.Running running = new LuaScriptRuntime.Running((String)obj, (Globals)obj5);
            LuaScriptRuntime.Running.execStep76(running);
            running.count277 = 2000;

            try {
                String obj6 = ("@" + obj2);
                ((Globals)obj5).load(obj4, obj6).call();
            } catch (LuaError failure2) {
                ScriptRepository instance3 = ScriptRepository.INSTANCE;
                Object obj7 = resolveObject500(failure2);
                String str2 = (obj + ": " + obj7);
                ScriptRepository.execStep515(instance3, str2, false);
                return;
            }

            ((LuaScriptRuntime)instance).runningScripts.put(obj, running);
            LuaValue[] luaValueArr = new LuaValue[0];
            execStep638(instance, running, "onEnable", luaValueArr);
            ScriptRepository instance4 = ScriptRepository.INSTANCE;
            String str3 = ("Запущен " + obj);
            ScriptRepository.execStep515(instance4, str3, true);
        }

    }

    public static void stopImpl(Object instance, Object obj, boolean flag) {
        boolean obj2 = flag;
        JavascriptRuntime.stopImpl(JavascriptRuntime.INSTANCE, obj, flag);
        Object obj3 = ((LuaScriptRuntime)instance).runningScripts.remove(obj);
        LuaScriptRuntime.Running running = (LuaScriptRuntime.Running)obj3;
        if (running != null && obj2) {
            LuaValue[] obj4 = new LuaValue[0];
            execStep638(instance, running, "onDisable", obj4);
        }
    }

    public static void render2DImpl(Object instance, Object obj, float f, float f2) {
        Object obj2 = instance;
        if (!ModuleSuspension.isSuspended()) {
            JavascriptRuntime.render2DImpl(JavascriptRuntime.INSTANCE, obj, f, f2);
            if (!((LuaScriptRuntime)instance).runningScripts.isEmpty()) {
                ((LuaScriptRuntime)instance).graphics = obj;
                ((LuaScriptRuntime)instance).viewWidth = f;
                ((LuaScriptRuntime)instance).viewHeight = f2;

                try {
                    Collection obj3 = ((LuaScriptRuntime)obj2).runningScripts.values();
                    LuaScriptRuntime.Running[] runningArr = new LuaScriptRuntime.Running[0];
                    Object[] args = obj3.toArray(runningArr);
                    LuaScriptRuntime.Running[] runningArr2 = (LuaScriptRuntime.Running[])args;
                    int length = Array.getLength(runningArr2);

                    for (int i = 0; i < length; i++) {
                        Object obj4 = runningArr2[i];
                        if (((LuaScriptRuntime.Running)obj4).globals1.get("onRender2D").isfunction()) {
                            LuaValue[] obj5 = new LuaValue[1];
                            Object obj6 = resolveObject145(obj2, obj4);
                            obj5[0] = (LuaValue)(obj6);
                            execStep638(obj2, obj4, "onRender2D", obj5);
                        }
                    }
                } catch (Throwable failure) {
                    ((LuaScriptRuntime)obj2).graphics = null;
                    throw Exceptions.rethrow(failure);
                }

                ((LuaScriptRuntime)obj2).graphics = null;
            }
        }

    }

    public static void render3DImpl(Object instance, Object context) {
        Object obj = instance;
        if (!ModuleSuspension.isSuspended()) {
            if (((LuaScriptRuntime)instance).runningScripts.isEmpty() && !JavascriptRuntime.anyImpl(JavascriptRuntime.INSTANCE, "onRender3D")) {
                return;
            }

            ScriptWorldRenderer.beginImpl(((LuaScriptRuntime)instance).scriptWorldRenderer1, context);
            Object obj2 = LuaBlockBoxFunction.resolveObject591(instance);
            Collection col = ((LuaScriptRuntime)instance).runningScripts.values();
            LuaScriptRuntime.Running[] runningArr = new LuaScriptRuntime.Running[0];
            Object[] args = col.toArray(runningArr);
            LuaScriptRuntime.Running[] runningArr2 = (LuaScriptRuntime.Running[])args;
            int length = Array.getLength(runningArr2);

            for (int i = 0; i < length; i++) {
                Object obj3 = runningArr2[i];
                if (((LuaScriptRuntime.Running)obj3).globals1.get("onRender3D").isfunction()) {
                    LuaValue[] obj4 = new LuaValue[1];
                    obj4[0] = (LuaValue)(obj2);
                    execStep638(obj, obj3, "onRender3D", obj4);
                }
            }

            JavascriptRuntime.render3DImpl(JavascriptRuntime.INSTANCE);
            ScriptWorldRenderer.endImpl(((LuaScriptRuntime)obj).scriptWorldRenderer1, context);
        }

    }

    public static void tickImpl(Object instance) {
        Object obj = instance;
        if (!ModuleSuspension.isSuspended()) {
            Collection obj2 = ((LuaScriptRuntime)instance).runningScripts.values();
            LuaScriptRuntime.Running[] runningArr = new LuaScriptRuntime.Running[0];
            Object[] args = obj2.toArray(runningArr);
            LuaScriptRuntime.Running[] runningArr2 = (LuaScriptRuntime.Running[])args;
            int length = Array.getLength(runningArr2);

            for (int i = 0; i < length; i++) {
                Object obj3 = runningArr2[i];
                LuaValue[] luaValueArr = new LuaValue[0];
                execStep638(obj, obj3, "onTick", luaValueArr);
            }

            JavascriptRuntime instance2 = JavascriptRuntime.INSTANCE;
            Object[] args2 = new Object[0];
            JavascriptRuntime.eventImpl(instance2, "onTick", args2);
        }

    }

    public static Object resolveObject145(Object obj, Object obj2) {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        LuaTable luaTable = new LuaTable();
        double viewWidth = ((LuaScriptRuntime)obj).viewWidth;
        luaTable.set("width", (double)viewWidth);
        double viewHeight = ((LuaScriptRuntime)obj).viewHeight;
        luaTable.set("height", (double)viewHeight);
        LuaRectFunction luaRectFunction = new LuaRectFunction((LuaScriptRuntime)obj, instance);
        luaTable.set("rect", luaRectFunction);
        LuaOutlineFunction luaOutlineFunction = new LuaOutlineFunction((LuaScriptRuntime)obj, instance);
        luaTable.set("outline", luaOutlineFunction);
        LuaTextFunction luaTextFunction = new LuaTextFunction((LuaScriptRuntime)obj);
        luaTable.set("text", luaTextFunction);
        LuaTextWidthFunction luaTextWidthFunction = new LuaTextWidthFunction((LuaScriptRuntime)obj);
        luaTable.set("textWidth", luaTextWidthFunction);
        LuaIconFunction luaIconFunction = new LuaIconFunction((LuaScriptRuntime)obj);
        luaTable.set("icon", luaIconFunction);
        LuaBlurFunction luaBlurFunction = new LuaBlurFunction((LuaScriptRuntime)obj);
        luaTable.set("blur", luaBlurFunction);
        return luaTable;
    }

    public static Object resolveObject348(Object obj, Object obj2) {
        Globals obj3 = JsePlatform.debugGlobals();
        LuaValue luaValue = obj3.get("debug").get("sethook");
        obj3.set("__sethook", luaValue);
        String[] strings = new String[]{"io", "luajava", "dofile", "loadfile", "require", "package", "debug", "collectgarbage"};
        int length = Array.getLength(strings);

        for (int i = 0; i < length; i++) {
            Object obj4 = strings[i];
            LuaValue nil = LuaValue.NIL;
            obj3.set((String)obj4, nil);
        }

        LuaTable luaTable = new LuaTable();
        LuaValue luaValue2 = obj3.get("os").get("time");
        luaTable.set("time", luaValue2);
        LuaValue luaValue3 = obj3.get("os").get("clock");
        luaTable.set("clock", luaValue3);
        LuaValue luaValue4 = obj3.get("os").get("date");
        luaTable.set("date", luaValue4);
        obj3.set("os", luaTable);
        LuaPrintFunction luaPrintFunction = new LuaPrintFunction((LuaScriptRuntime)obj, (String)obj2);
        obj3.set("print", luaPrintFunction);
        LuaTable luaTable2 = new LuaTable();
        LuaGetFunction luaGetFunction = new LuaGetFunction((LuaScriptRuntime)obj, (String)obj2);
        luaTable2.set("get", luaGetFunction);
        obj3.set("settings", luaTable2);
        LuaTable luaTable3 = new LuaTable();
        Object obj5 = resolveObject352(resolveFunction77());
        luaTable3.set("send", (LuaValue)obj5);
        Object obj6 = resolveObject352(resolveFunction27());
        luaTable3.set("print", (LuaValue)obj6);
        obj3.set("chat", luaTable3);
        LuaTable luaTable4 = new LuaTable();
        Object obj7 = LuaSupplierFunction.resolveObject166(resolveSupplier38());
        luaTable4.set("name", (LuaValue)obj7);
        Object obj8 = LuaSupplierFunction.resolveObject166(resolveSupplier31());
        luaTable4.set("health", (LuaValue)obj8);
        Object obj9 = LuaSupplierFunction.resolveObject166(resolveSupplier84());
        luaTable4.set("onGround", (LuaValue)obj9);
        Object obj10 = LuaSupplierFunction.resolveObject166(resolveSupplier22());
        luaTable4.set("sneaking", (LuaValue)obj10);
        LuaPosFunction luaPosFunction = new LuaPosFunction((LuaScriptRuntime)obj);
        luaTable4.set("pos", luaPosFunction);
        obj3.set("player", luaTable4);
        LuaTable luaTable5 = new LuaTable();
        Object obj11 = LuaSupplierFunction.resolveObject166(resolveSupplier16());
        luaTable5.set("players", (LuaValue)obj11);
        obj3.set("world", luaTable5);
        LuaTable luaTable6 = new LuaTable();
        Object obj12 = LuaSupplierFunction.resolveObject166(resolveSupplier36());
        luaTable6.set("fps", (LuaValue)obj12);
        Object obj13 = LuaSupplierFunction.resolveObject166(resolveSupplier66());
        luaTable6.set("ping", (LuaValue)obj13);
        Object obj14 = LuaSupplierFunction.resolveObject166(resolveSupplier28(System.nanoTime()));
        luaTable6.set("time", (LuaValue)obj14);
        obj3.set("client", luaTable6);
        LuaTable luaTable7 = new LuaTable();
        Object obj15 = LuaSupplierFunction.resolveObject166(resolveSupplier97());
        luaTable7.set("accent", (LuaValue)obj15);
        obj3.set("theme", luaTable7);
        LuaNotifyFunction luaNotifyFunction = new LuaNotifyFunction((LuaScriptRuntime)obj);
        obj3.set("notify", luaNotifyFunction);
        return obj3;

    }

    public static Object resolveObject500(Object obj) {
        String message = ((LuaError)obj).getMessage();
        String str;
        if (message == null) {
            str = "ошибка";
        } else {
            str = ((LuaError)obj).getMessage();
        }

        int obj2 = str.indexOf(10);
        if (obj2 > 0) {
            str = str.substring(0, obj2);
        }

        return str;
    }

    public static void execStep638(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj4;
        LuaValue luaValue = ((LuaScriptRuntime.Running)obj2).globals1.get((String)obj3);
        if (luaValue.isfunction()) {
            ((LuaScriptRuntime.Running)obj2).count277 = 500;

            try {
                Varargs obj6 = LuaValue.varargsOf((LuaValue[])obj5);
                luaValue.invoke(obj6);
            } catch (StackOverflowError | LuaError failure) {
                int obj7 = ((LuaScriptRuntime.Running)obj2).count276 + 1;
                ((LuaScriptRuntime.Running)obj2).count276 = obj7;
                ScriptRepository instance = ScriptRepository.INSTANCE;
                String str = ((LuaScriptRuntime.Running)obj2).label258;
                boolean flag = failure instanceof LuaError;
                Object obj8;
                if (flag) {
                    obj8 = resolveObject500((LuaError)failure);
                } else {
                    obj8 = "переполнение стека";
                }

                String obj9 = (str + " · " + obj3 + ": " + obj8);
                ScriptRepository.execStep515(instance, obj9, false);
                if (((LuaScriptRuntime.Running)obj2).count276 >= 5) {
                    Map runningScripts = ((LuaScriptRuntime)obj).runningScripts;
                    String str2 = ((LuaScriptRuntime.Running)obj2).label258;
                    runningScripts.remove(str2);
                    ScriptRepository instance2 = ScriptRepository.INSTANCE;
                    String str3 = ((LuaScriptRuntime.Running)obj2).label258;
                    String str4 = ("Остановлен " + str3 + " после 5 ошибок");
                    ScriptRepository.execStep515(instance2, str4, false);
                    ModuleRegistry instance3 = ModuleRegistry.INSTANCE;
                    String str5 = ScriptModule.id(((LuaScriptRuntime.Running)obj2).label258);
                    ClientModule byId = instance3.getById(str5);
                    if (byId != null && byId.isEnabled()) {
                        byId.setEnabled(false);
                    }
                }
            }
        }
    }

    public static Object resolveObject352(Object obj) {
        return new LuaUnaryFunction((Function)obj);
    }

    public static Supplier<LuaValue> makeReturn81(long l) {
        return () -> LuaScriptRuntime.readValue297(l);
    }

    public static Supplier<LuaValue> makeReturn82(String str) {
        return () -> LuaScriptRuntime.readValue299(str);
    }

    public static Supplier<LuaValue> makeReturn83(float f) {
        return () -> LuaScriptRuntime.readValue300(f);
    }

    public static Supplier<LuaValue> makeReturn84(double d) {
        return () -> LuaScriptRuntime.readValue301(d);
    }

    public static LuaValue readValue288(LuaValue luaValue) {
        return lmb_sandbox_0(luaValue);
    }

    public static LuaValue readValue289(LuaValue luaValue) {
        return lmb_sandbox_1(luaValue);
    }

    public static LuaValue readValue290() {
        return lmb_sandbox_2();
    }

    public static LuaValue readValue291() {
        return lmb_sandbox_3();
    }

    public static LuaValue readValue292() {
        return lmb_sandbox_4();
    }

    public static LuaValue readValue293() {
        return lmb_sandbox_5();
    }

    public static LuaValue readValue294() {
        return lmb_sandbox_6();
    }

    public static LuaValue readValue295() {
        return lmb_sandbox_10();
    }

    public static LuaValue readValue296() {
        return lmb_sandbox_11();
    }

    public static LuaValue readValue297(long l) {
        return lmb_sandbox_12(l);
    }

    public static LuaValue readValue298() {
        return lmb_sandbox_13();
    }

    public static LuaValue readValue299(String str) {
        return lmb_sandbox_7(str);
    }

    public static LuaValue readValue300(float f) {
        return lmb_sandbox_8(f);
    }

    public static LuaValue readValue301(double d) {
        return lmb_sandbox_9(d);
    }

    static {
        LuaScriptRuntime instance = new LuaScriptRuntime();
        INSTANCE = instance;
    }

    public static final class Running {
        public final String label258;
        public final Globals globals1;
        public int count276;
        public int count277;

        public Running(String str, Globals globals) {
            this.label258 = str;
            this.globals1 = globals;
        }

        public static void execStep76(Object obj) {
            LuaValue obj2 = ((LuaScriptRuntime.Running)obj).globals1.get("__sethook");
            Globals globals = ((LuaScriptRuntime.Running)obj).globals1;
            LuaValue nil = LuaValue.NIL;
            globals.set("__sethook", nil);
            LuaValue[] luaValueArr = new LuaValue[3];
            LuaInstructionBudgetHook luaInstructionBudgetHook = new LuaInstructionBudgetHook((LuaScriptRuntime.Running)obj);
            luaValueArr[0] = luaInstructionBudgetHook;
            LuaString luaString = LuaValue.valueOf("");
            luaValueArr[1] = luaString;
            LuaInteger luaInteger = LuaValue.valueOf(10000);
            luaValueArr[2] = luaInteger;
            Varargs varargs = LuaValue.varargsOf(luaValueArr);
            obj2.invoke(varargs);
        }
    }
}
