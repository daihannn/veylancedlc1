package ru.veylance.client.util;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.script.LuaScriptRuntime;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.module.misc.ScriptModule;
import ru.veylance.client.script.ScriptRepository;
import ru.veylance.client.gui.ScriptWorldRenderer;
import ru.veylance.client.module.Setting;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.gui.WidgetDrawing;

import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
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
import org.mozilla.javascript.Context;
import org.mozilla.javascript.ContextFactory;
import org.mozilla.javascript.Function;
import org.mozilla.javascript.RhinoException;
import org.mozilla.javascript.ScriptableObject;

public final class JavascriptRuntime {
    public static final JavascriptRuntime INSTANCE;
    private static final int MAX_ERRORS = 5;
    private static final Object API_PREFIX;
    private static final Object FACTORY;
    private final Map<String, JavascriptRuntime.Running> running;
    public Object graphics;

    private JavascriptRuntime() {
        this.running = new LinkedHashMap<>();
    }

    public boolean isRunning(String file) {
        return isRunningImpl(this, file);
    }

    public void start(String file) {
        startImpl(this, file);
    }

    public void stop(String file, boolean notifyDisable) {
        stopImpl(this, file, notifyDisable);
    }

    public void reload(String file) {
        reloadImpl(this, file);
    }

    public void event(String callback, Object... arguments) {
        eventImpl(this, callback, arguments);
    }

    public boolean any(String callback) {
        return anyImpl(this, callback);
    }

    public void render2D(GuiGraphicsExtractor graphics, float width, float height) {
        render2DImpl(this, graphics, width, height);
    }

    public void render3D() {
        render3DImpl(this);
    }

    public static double num(Object[] arguments, int index, double fallback) {
        return numImpl(arguments, index, fallback);
    }

    public static float f(Object[] var0_arg, int i, double d) {
        Object obj = var0_arg;
        return (float)numImpl(obj, i, d);
        }

    public static int color(Object[] arguments, int index) {
        return colorImpl(arguments, index);
    }

    public static boolean flag(Object[] arguments_arg, int index, boolean fallback) {
        Object arguments = arguments_arg;
        boolean obj = fallback;
        int length = Array.getLength(arguments);
        if (index < length && ((Object[])arguments)[index] != null) {
            Object obj2 = ((Object[])arguments)[index];
            boolean flag2 = obj2 instanceof Boolean;
            if (flag2) {
                obj = (Boolean)obj2;
            }

            return obj;
        } else {
            return fallback;
        }

        }

    public static Entity entity(Object value) {
        return (Entity)entityImpl(value);
    }

    public static Object readValue1000() {
        return API_PREFIX;
    }

    public static boolean anyImpl(Object instance, Object callback) {
        Object obj = callback;

        for (Object obj2 : ((JavascriptRuntime)instance).running.values()) {
            boolean obj3 = ScriptableObject.getProperty(((JavascriptRuntime.Running)obj2).scope, (String)obj) instanceof Function;
            if (obj3) {
                return true;
            }
        }

        return false;
    }

    public static int colorImpl(Object arguments, int index) {
        return (int)((long)numImpl(arguments, index, 4.294967295E9));
    }

    public static Object entityImpl(Object value) {
        boolean obj = value instanceof JavascriptRuntime.Target;
        if (obj) {
            return ScriptWorldRenderer.entityById(((JavascriptRuntime.Target)value).id);
        }

        boolean obj2 = value instanceof Number;
        return obj2 ? ScriptWorldRenderer.entityById(((Number)value).intValue()) : null;
    }

    public static void eventImpl(Object instance, Object callback, Object arguments) {
        Object obj = instance;
        Object obj2 = callback;
        Object obj3 = arguments;
        Collection col = ((JavascriptRuntime)instance).running.values();
        JavascriptRuntime.Running[] runningArr = new JavascriptRuntime.Running[0];
        Object[] args = col.toArray(runningArr);
        JavascriptRuntime.Running[] runningArr2 = (JavascriptRuntime.Running[])args;
        int length = Array.getLength(runningArr2);

        for (int i = 0; i < length; i++) {
            Object obj4 = runningArr2[i];
            execStep718(obj, obj4, obj2, obj3);
        }

    }

    public static boolean isRunningImpl(Object instance, Object file) {
        return ((JavascriptRuntime)instance).running.containsKey(file);
    }

    public static double numImpl(Object arguments, int index, double fallback) {
        Object obj = arguments;
        int i = index;
        double d = fallback;
        int length = Array.getLength(arguments);
        if (index < length && ((Object[])arguments)[index] != null) {
            Object obj2 = ((Object[])arguments)[index];
            boolean flag = obj2 instanceof Number;
            if (flag) {
                Number obj3 = (Number)obj2;
                if (!Double.isNaN(obj3.doubleValue())) {
                    d = obj3.doubleValue();
                }

                return d;
            } else {
                try {
                    return Double.parseDouble(String.valueOf(((Object[])obj)[i]));
                } catch (NumberFormatException failure) {
                    return fallback;
                }
            }
        } else {
            return fallback;
        }

    }

    public static void reloadImpl(Object instance, Object file) {
        if (((JavascriptRuntime)instance).running.containsKey(file)) {
            stopImpl(instance, file, true);
            startImpl(instance, file);
        }
    }

    public static void render2DImpl(Object instance, Object obj, float width, float height) {
        Object obj2 = instance;
        float f = width;
        float f2 = height;
        if (!((JavascriptRuntime)instance).running.isEmpty()) {
            ((JavascriptRuntime)instance).graphics = obj;

            try {
                Object[] obj3 = new Object[1];
                double d = f;
                double d2 = f2;
                JavascriptRuntime.Ctx2D ctx2D = new JavascriptRuntime.Ctx2D(d, d2);
                obj3[0] = ctx2D;
                eventImpl(obj2, "onRender2D", obj3);
            } catch (Throwable failure) {
                ((JavascriptRuntime)instance).graphics = null;
                throw Exceptions.rethrow(failure);
            }

            ((JavascriptRuntime)instance).graphics = null;
        }

    }

    public static void render3DImpl(Object instance) {
        if (!((JavascriptRuntime)instance).running.isEmpty()) {
            Object[] obj = new Object[1];
            JavascriptRuntime.Ctx3D ctx3D = new JavascriptRuntime.Ctx3D();
            obj[0] = ctx3D;
            eventImpl(instance, "onRender3D", obj);
        }
    }

    public static void startImpl(Object instance, Object file) {
        Object obj = instance;
        Object obj2 = file;
        stopImpl(instance, file, false);

        String str;
        try {
            Path obj3 = ((Path)ScriptRepository.directoryImpl(ScriptRepository.INSTANCE)).resolve((String)obj2);
            Charset utf8 = StandardCharsets.UTF_8;
            str = Files.readString(obj3, utf8);
        } catch (Throwable failure) {
            if (failure instanceof Exception ex) {
                ScriptRepository instance2 = ScriptRepository.INSTANCE;
                String str2 = ("Не удалось прочитать " + file);
                ScriptRepository.execStep515(instance2, str2, false);
                return;
            }

            throw Exceptions.rethrow(failure);
        }

        Context obj4 = ((ContextFactory)FACTORY).enterContext();

        label41: {
            try {
                try {
                    JavascriptRuntime.Budget budget = new JavascriptRuntime.Budget();
                    budget.left = 2000;
                    Class<JavascriptRuntime.Budget> clazz = JavascriptRuntime.Budget.class;
                    obj4.putThreadLocal(clazz, budget);
                    ScriptableObject scriptableObject = obj4.initSafeStandardObjects();
                    JavascriptRuntime.Api api = new JavascriptRuntime.Api((String)obj2);
                    Object obj5 = Context.javaToJS(api, scriptableObject);
                    ScriptableObject.putProperty(scriptableObject, "__api", obj5);
                    Object obj6 = Context.javaToJS(api.settings, scriptableObject);
                    ScriptableObject.putProperty(scriptableObject, "settings", obj6);
                    Object obj7 = Context.javaToJS(api.chat, scriptableObject);
                    ScriptableObject.putProperty(scriptableObject, "chat", obj7);
                    Object obj8 = Context.javaToJS(api.player, scriptableObject);
                    ScriptableObject.putProperty(scriptableObject, "player", obj8);
                    Object obj9 = Context.javaToJS(api.world, scriptableObject);
                    ScriptableObject.putProperty(scriptableObject, "world", obj9);
                    Object obj10 = Context.javaToJS(api.client, scriptableObject);
                    ScriptableObject.putProperty(scriptableObject, "client", obj10);
                    Object obj11 = Context.javaToJS(api.theme, scriptableObject);
                    ScriptableObject.putProperty(scriptableObject, "theme", obj11);
                    obj4.evaluateString(
                        scriptableObject,
                        "function print(){__api.print(Array.prototype.join.call(arguments,' '));}function notify(a,b){__api.notify(String(a||''),String(b||''));}",
                        "<veylance>",
                        1,
                        null
                    );
                    obj4.evaluateString(scriptableObject, str, (String)obj2, 1, null);
                    JavascriptRuntime.Running running = new JavascriptRuntime.Running((String)obj2, scriptableObject);
                    ((JavascriptRuntime)obj).running.put((String)obj2, running);
                    Object[] args = new Object[0];
                    execStep718(obj, running, "onEnable", args);
                    ScriptRepository instance3 = ScriptRepository.INSTANCE;
                    String str3 = ("Запущен " + obj2);
                    ScriptRepository.execStep515(instance3, str3, true);
                    break label41;
                } catch (Error | RhinoException failure2) {
                    ScriptRepository instance4 = ScriptRepository.INSTANCE;
                    Object obj12 = resolveObject475(failure2);
                    String str4 = (obj2 + ": " + obj12);
                    ScriptRepository.execStep515(instance4, str4, false);
                }
            } catch (Throwable failure3) {
                Context.exit();
                throw Exceptions.rethrow(failure3);
            }

            Context.exit();
            return;
        }

        Context.exit();

    }

    public static void stopImpl(Object instance, Object file, boolean notifyDisable) {
        boolean obj = notifyDisable;
        Object obj2 = ((JavascriptRuntime)instance).running.remove(file);
        JavascriptRuntime.Running running2 = (JavascriptRuntime.Running)obj2;
        if (running2 != null && obj) {
            Object[] obj3 = new Object[0];
            execStep718(instance, running2, "onDisable", obj3);
        }
    }

    public static Object resolveObject475(Object obj) {
        boolean obj2 = obj instanceof RhinoException;
        String str2;
        if (obj2) {
            RhinoException obj3 = (RhinoException)obj;
            String str = obj3.details();
            int i = obj3.lineNumber();
            str2 = (str + " (строка " + i + ")");
        } else {
            str2 = ((Throwable)obj).getMessage();
        }

        if (str2 == null) {
            str2 = "ошибка";
        }

        return str2;
    }

    public static void execStep718(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj;
        Object obj6 = obj2;
        Object obj7 = obj3;
        Object obj8 = obj4;
        Object property = ScriptableObject.getProperty(((JavascriptRuntime.Running)obj2).scope, (String)obj3);
        boolean flag = property instanceof Function;
        if (flag) {
            Function obj9 = (Function)property;
            Context context = ((ContextFactory)FACTORY).enterContext();

            label51: {
                try {
                    try {
                        JavascriptRuntime.Budget budget = new JavascriptRuntime.Budget();
                        budget.left = 500;
                        Class<JavascriptRuntime.Budget> clazz = JavascriptRuntime.Budget.class;
                        context.putThreadLocal(clazz, budget);
                        int length = Array.getLength(obj8);
                        Object[] args = new Object[length];
                        int i = 0;

                        while (true) {
                            int length2 = Array.getLength(obj8);
                            if (i >= length2) {
                                ScriptableObject scope = ((JavascriptRuntime.Running)obj6).scope;
                                ScriptableObject scope2 = ((JavascriptRuntime.Running)obj6).scope;
                                obj9.call(context, scope, scope2, args);
                                break label51;
                            }

                            Object obj10 = ((Object[])obj8)[i];
                            ScriptableObject scope3 = ((JavascriptRuntime.Running)obj6).scope;
                            Object obj11 = Context.javaToJS(obj10, scope3);
                            args[i] = obj11;
                            i++;
                        }
                    } catch (Error | RhinoException failure) {
                        int errors = ((JavascriptRuntime.Running)obj6).errors + 1;
                        ((JavascriptRuntime.Running)obj6).errors = errors;
                        ScriptRepository instance = ScriptRepository.INSTANCE;
                        String file = ((JavascriptRuntime.Running)obj6).file;
                        Object obj12 = resolveObject475(failure);
                        String str = (file + " · " + obj7 + ": " + obj12);
                        ScriptRepository.execStep515(instance, str, false);
                        if (((JavascriptRuntime.Running)obj6).errors >= 5) {
                            Map running = ((JavascriptRuntime)obj5).running;
                            String file2 = ((JavascriptRuntime.Running)obj6).file;
                            running.remove(file2);
                            ScriptRepository instance2 = ScriptRepository.INSTANCE;
                            String file3 = ((JavascriptRuntime.Running)obj6).file;
                            String str2 = ("Остановлен " + file3 + " после 5 ошибок");
                            ScriptRepository.execStep515(instance2, str2, false);
                            ModuleRegistry instance3 = ModuleRegistry.INSTANCE;
                            String str3 = ScriptModule.id(((JavascriptRuntime.Running)obj6).file);
                            ClientModule byId = instance3.getById(str3);
                            if (byId != null && byId.isEnabled()) {
                                byId.setEnabled(false);
                            }
                        }
                    }
                } catch (Throwable failure2) {
                    Context.exit();
                    throw Exceptions.rethrow(failure2);
                }

                Context.exit();
                return;
            }

            Context.exit();
        }


    }

    static {
        JavascriptRuntime instance = new JavascriptRuntime();
        INSTANCE = instance;
        String apiPrefix = (JavascriptRuntime.class.getName() + "$");
        API_PREFIX = apiPrefix;
        BudgetedJavascriptContextFactory factory = new BudgetedJavascriptContextFactory();
        FACTORY = factory;
    }

    public static final class Api {
        public final String file;
        public final JavascriptRuntime.Settings settings;
        public final JavascriptRuntime.Chat chat;
        public final JavascriptRuntime.PlayerApi player;
        public final JavascriptRuntime.World world;
        public final JavascriptRuntime.ClientApi client;
        public final JavascriptRuntime.Theme theme;

        public Api(String str) {
            this.chat = new JavascriptRuntime.Chat();
            this.player = new JavascriptRuntime.PlayerApi();
            this.world = new JavascriptRuntime.World();
            this.client = new JavascriptRuntime.ClientApi();
            this.theme = new JavascriptRuntime.Theme();
            this.file = str;
            this.settings = new JavascriptRuntime.Settings(str);
        }

        public void print(String text) {
            printImpl(this, text);
        }

        public void notify(String title_arg, String detail_arg) {
            Object instance = this;
            Object title = title_arg;
            Object detail = detail_arg;
            Object obj = title;
            if (!((String)detail).isEmpty()) {
                obj = (title + " — " + detail);
            }

            NotificationsHudWidget.push((String)obj, "code");
                }

        public static void printImpl(Object instance, Object text) {
            ScriptRepository instance2 = ScriptRepository.INSTANCE;
            String str = ((((JavascriptRuntime.Api)instance).file) + ": " + text);
            ScriptRepository.execStep515(instance2, str, true);
        }
    }

    public static final class Budget {
        public int left;
    }

    public static final class Chat {
        public void send(String text) {
            sendImpl(this, text);
        }

        public void print(String text) {
            printImpl(this, text);
        }

        public static void printImpl(Object instance, Object text) {
            if (Minecraft.getInstance().player != null) {
                ChatComponent chat = Minecraft.getInstance().gui.hud.getChat();
                MutableComponent component = Component.literal((String)text);
                chat.addClientSystemMessage(component);
            }
        }

        public static void sendImpl(Object instance, Object text) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
                if (((String)text).startsWith("/")) {
                    ClientPacketListener connection = player.connection;
                    String str = ((String)text).substring(1);
                    connection.sendCommand(str);
                } else {
                    player.connection.sendChat((String)text);
                }
            }
        }
    }

    public static final class ClientApi {
        private final long started = System.nanoTime();

        public int fps() {
            Object instance = this;
            return Minecraft.getInstance().getFps();
                }

        public int ping() {
            Object instance = this;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null) {
                return 0;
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

            return i;
                }

        public double time() {
            return timeImpl(this);
        }

        public static double timeImpl(Object instance) {
            long obj = System.nanoTime();
            long started = ((JavascriptRuntime.ClientApi)instance).started;
            return (obj - started) / 1.0E9;
        }
    }

    public static final class Ctx2D {
        public final double width;
        public final double height;

        public Ctx2D(double d, double d2) {
            this.width = d;
            this.height = d2;
        }

        public void rect(Object... arguments_arg) {
            Object instance = this;
            Object arguments = arguments_arg;
            if (resolveObject393() != null) {
                GuiShapeRenderer instance2 = GuiShapeRenderer.INSTANCE;
                Object obj = resolveObject393();
                float f2 = JavascriptRuntime.f((Object[])arguments, 0, 0.0);
                float f3 = JavascriptRuntime.f((Object[])arguments, 1, 0.0);
                float f4 = JavascriptRuntime.f((Object[])arguments, 2, 0.0);
                float f5 = JavascriptRuntime.f((Object[])arguments, 3, 0.0);
                float f6 = JavascriptRuntime.f((Object[])arguments, 4, 0.0);
                int i = JavascriptRuntime.color((Object[])arguments, 5);
                instance2.render191((GuiGraphicsExtractor)obj, f2, f3, f4, f5, f6, i);
            }
                }

        public void outline(Object... arguments_arg) {
            Object instance = this;
            Object arguments = arguments_arg;
            if (resolveObject393() != null) {
                GuiShapeRenderer instance2 = GuiShapeRenderer.INSTANCE;
                Object obj = resolveObject393();
                float f2 = JavascriptRuntime.f((Object[])arguments, 0, 0.0);
                float f3 = JavascriptRuntime.f((Object[])arguments, 1, 0.0);
                float f4 = JavascriptRuntime.f((Object[])arguments, 2, 0.0);
                float f5 = JavascriptRuntime.f((Object[])arguments, 3, 0.0);
                float f6 = JavascriptRuntime.f((Object[])arguments, 4, 0.0);
                int i = JavascriptRuntime.color((Object[])arguments, 5);
                float f7 = JavascriptRuntime.f((Object[])arguments, 6, 1.0);
                instance2.outline((GuiGraphicsExtractor)obj, f2, f3, f4, f5, f6, i, f7);
            }
                }

        public double text(Object... arguments) {
            return textImpl(this, arguments);
        }

        public double textWidth(Object... arguments_arg) {
            Object instance = this;
            Object arguments = arguments_arg;
            int length = Array.getLength(arguments);
            double d;
            if (length == 0) {
                d = 0.0;
            } else {
                FontRenderer.Face obj = UiDrawing.face15;
                String str = String.valueOf(((Object[])arguments)[0]);
                float f2 = JavascriptRuntime.f((Object[])arguments, 1, 11.0);
                d = UiDrawing.width(obj, str, f2);
            }

            return d;

                }

        public void icon(Object... arguments) {
            iconImpl(this, arguments);
        }

        public void blur(Object... arguments_arg) {
            Object instance = this;
            Object arguments = arguments_arg;
            if (resolveObject393() != null) {
                Object obj = resolveObject393();
                float f2 = JavascriptRuntime.f((Object[])arguments, 0, 0.0);
                float f3 = JavascriptRuntime.f((Object[])arguments, 1, 0.0);
                float f4 = JavascriptRuntime.f((Object[])arguments, 2, 0.0);
                float f5 = JavascriptRuntime.f((Object[])arguments, 3, 0.0);
                float f6 = JavascriptRuntime.f((Object[])arguments, 4, 9.0);
                WidgetDrawing.drawPanel((GuiGraphicsExtractor)obj, f2, f3, f4, f5, f6);
            }
                }

        public static void iconImpl(Object instance, Object arguments) {
            if (resolveObject393() != null && Array.getLength(arguments) > 0) {
                Object obj = resolveObject393();
                String str = String.valueOf(((Object[])arguments)[0]);
                float f2 = JavascriptRuntime.f((Object[])arguments, 1, 0.0);
                float f3 = JavascriptRuntime.f((Object[])arguments, 2, 0.0);
                float f4 = JavascriptRuntime.f((Object[])arguments, 3, 12.0);
                int length = Array.getLength(arguments);
                int i;
                if (length > 4) {
                    i = JavascriptRuntime.color((Object[])arguments, 4);
                } else {
                    i = -1;
                }

                UiDrawing.icon((GuiGraphicsExtractor)obj, str, f2, f3, f4, i);
            }

        }

        public static double textImpl(Object instance, Object arguments) {
            if (resolveObject393() != null && Array.getLength(arguments) != 0) {
                float obj = JavascriptRuntime.f((Object[])arguments, 3, 11.0);
                Object obj2 = resolveObject393();
                FontRenderer.Face face = UiDrawing.face15;
                String str = String.valueOf(((Object[])arguments)[0]);
                float f2 = JavascriptRuntime.f((Object[])arguments, 1, 0.0);
                float f3 = JavascriptRuntime.f((Object[])arguments, 2, 0.0);
                float f4 = obj * 0.5F;
                float f5 = f3 + f4;
                int length = Array.getLength(arguments);
                int i;
                if (length > 4) {
                    i = JavascriptRuntime.color((Object[])arguments, 4);
                } else {
                    i = -1;
                }

                return UiDrawing.text((GuiGraphicsExtractor)obj2, face, str, f2, f5, obj, i);
            } else {
                return 0.0;
            }

        }

        public static Object resolveObject393() {
            return JavascriptRuntime.INSTANCE.graphics;
        }
    }

    public static final class Ctx3D {
        public void box(Object... arguments) {
            boxImpl(this, arguments);
        }

        public void blockBox(Object... arguments_arg) {
            Object instance = this;
            Object arguments = arguments_arg;
            double d = Math.floor(JavascriptRuntime.num((Object[])arguments, 0, 0.0));
            double d2 = Math.floor(JavascriptRuntime.num((Object[])arguments, 1, 0.0));
            double d3 = Math.floor(JavascriptRuntime.num((Object[])arguments, 2, 0.0));
            Object obj = resolveObject153();
            double d4 = d + 1.0;
            double d5 = d2 + 1.0;
            double d6 = d3 + 1.0;
            int i = JavascriptRuntime.color((Object[])arguments, 3);
            boolean flag2 = JavascriptRuntime.flag((Object[])arguments, 4, true);
            ScriptWorldRenderer.boxImpl(obj, d, d2, d3, d4, d5, d6, i, flag2);
                }

        public void area(Object... arguments_arg) {
            Object instance = this;
            Object arguments = arguments_arg;
            Object obj = resolveObject153();
            double d = JavascriptRuntime.num((Object[])arguments, 0, 0.0);
            double d2 = JavascriptRuntime.num((Object[])arguments, 1, 0.0);
            double d3 = JavascriptRuntime.num((Object[])arguments, 2, 0.0);
            double d4 = JavascriptRuntime.num((Object[])arguments, 3, 0.0);
            double d5 = JavascriptRuntime.num((Object[])arguments, 4, 0.0);
            double d6 = JavascriptRuntime.num((Object[])arguments, 5, 0.0);
            int i = JavascriptRuntime.color((Object[])arguments, 6);
            boolean flag2 = JavascriptRuntime.flag((Object[])arguments, 7, true);
            ScriptWorldRenderer.boxImpl(obj, d, d2, d3, d4, d5, d6, i, flag2);
                }

        public void line(Object... arguments) {
            lineImpl(this, arguments);
        }

        public void tracer(Object... arguments) {
            tracerImpl(this, arguments);
        }

        public static void boxImpl(Object instance, Object arguments) {
            int length = Array.getLength(arguments);
            Entity entity2;
            if (length > 0) {
                entity2 = JavascriptRuntime.entity(((Object[])arguments)[0]);
            } else {
                entity2 = null;
            }

            if (entity2 != null) {
                Object obj = resolveObject153();
                int i = JavascriptRuntime.color((Object[])arguments, 1);
                boolean flag2 = JavascriptRuntime.flag((Object[])arguments, 2, true);
                ScriptWorldRenderer.entityImpl(obj, entity2, i, flag2);
            }

        }

        public static void lineImpl(Object instance, Object arguments) {
            Object obj = resolveObject153();
            double d = JavascriptRuntime.num((Object[])arguments, 0, 0.0);
            double d2 = JavascriptRuntime.num((Object[])arguments, 1, 0.0);
            double d3 = JavascriptRuntime.num((Object[])arguments, 2, 0.0);
            double d4 = JavascriptRuntime.num((Object[])arguments, 3, 0.0);
            double d5 = JavascriptRuntime.num((Object[])arguments, 4, 0.0);
            double d6 = JavascriptRuntime.num((Object[])arguments, 5, 0.0);
            int i = JavascriptRuntime.color((Object[])arguments, 6);
            ScriptWorldRenderer.lineImpl(obj, d, d2, d3, d4, d5, d6, i);
        }

        public static void tracerImpl(Object instance, Object arguments) {
            int length = Array.getLength(arguments);
            Entity entity2;
            if (length > 0) {
                entity2 = JavascriptRuntime.entity(((Object[])arguments)[0]);
            } else {
                entity2 = null;
            }

            if (entity2 != null) {
                Object obj = resolveObject153();
                int i = JavascriptRuntime.color((Object[])arguments, 1);
                ScriptWorldRenderer.tracerImpl(obj, entity2, i);
            }

        }

        public static Object resolveObject153() {
            return LuaScriptRuntime.INSTANCE.scriptWorldRenderer1;
        }
    }

    public static final class PlayerApi {
        public String name() {
            return (String)nameImpl(this);
        }

        public double health() {
            return healthImpl(this);
        }

        public double x() {
            return runStep308(this);
        }

        public double y() {
            return runStep141(this);
        }

        public double z() {
            return runStep124(this);
        }

        public double[] pos() {
            return (double[])posImpl(this);
        }

        public boolean onGround() {
            Object instance = this;
            LocalPlayer player = Minecraft.getInstance().player;
            return player != null && player.onGround();
                }

        public boolean sneaking() {
            Object instance = this;
            LocalPlayer player = Minecraft.getInstance().player;
            return player != null && player.isShiftKeyDown();
                }

        public static double healthImpl(Object instance) {
            LocalPlayer player = Minecraft.getInstance().player;
            double d;
            if (player == null) {
                d = 0.0;
            } else {
                d = player.getHealth();
            }

            return d;
        }

        public static Object nameImpl(Object instance) {
            return Minecraft.getInstance().getUser().getName();
        }

        public static Object posImpl(Object instance) {
            double[] obj = new double[3];
            double d = runStep308(instance);
            obj[0] = d;
            double d2 = runStep141(instance);
            obj[1] = d2;
            double d3 = runStep124(instance);
            obj[2] = d3;
            return obj;
        }

        public static double runStep308(Object obj) {
            LocalPlayer player = Minecraft.getInstance().player;
            double d;
            if (player == null) {
                d = 0.0;
            } else {
                d = player.getX();
            }

            return d;
        }

        public static double runStep141(Object obj) {
            LocalPlayer player = Minecraft.getInstance().player;
            double d;
            if (player == null) {
                d = 0.0;
            } else {
                d = player.getY();
            }

            return d;
        }

        public static double runStep124(Object obj) {
            LocalPlayer player = Minecraft.getInstance().player;
            double d;
            if (player == null) {
                d = 0.0;
            } else {
                d = player.getZ();
            }

            return d;
        }
    }

    public static final class Running {
        public final String file;
        public final ScriptableObject scope;
        public int errors;

        public Running(String str, ScriptableObject scriptableObject) {
            this.file = str;
            this.scope = scriptableObject;
        }
    }

    public static final class Settings {
        private final String file;

        public Settings(String str) {
            this.file = str;
        }

        public Object get(String id) {
            return getImpl(this, id);
        }

        public static Object getImpl(Object instance, Object id) {
            Object obj = id;
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            String str = ScriptModule.id(((JavascriptRuntime.Settings)instance).file);
            ClientModule byId = instance2.getById(str);
            if (byId == null) {
                return null;
            }

            for (Object obj2 : byId.getSettings()) {
                Setting obj3 = (Setting)obj2;
                boolean flag = obj3.getId().equals(obj);
                if (flag) {
                    boolean obj4 = obj3 instanceof BooleanSetting;
                    if (obj4) {
                        return ((BooleanSetting)obj3).getValue();
                    }

                    boolean obj5 = obj3 instanceof SliderSetting;
                    if (obj5) {
                        Object obj6 = ((SliderSetting)obj3).getValue();
                        return (double)((Integer)obj6).intValue();
                    }

                    boolean obj7 = obj3 instanceof ChoiceSetting;
                    if (obj7) {
                        return ((ChoiceSetting)obj3).getValue();
                    }

                    Object obj8 = obj3.getValue();
                    return String.valueOf(obj8);
                }
            }

            return null;
        }
    }

    public static final class Target {
        public final int id;
        private final String name;
        private final double health;
        private final double distance;

        public Target(Player player2, Player player3) {
            this.id = player2.getId();
            this.name = player2.getGameProfile().name();
            this.health = player2.getHealth();
            this.distance = player2.distanceTo(player3);
        }

        public String name() {
            return (String)nameImpl(this);
        }

        public double health() {
            return healthImpl(this);
        }

        public double distance() {
            return distanceImpl(this);
        }

        public static double distanceImpl(Object instance) {
            return ((JavascriptRuntime.Target)instance).distance;
        }

        public static double healthImpl(Object instance) {
            return ((JavascriptRuntime.Target)instance).health;
        }

        public static Object nameImpl(Object instance) {
            return ((JavascriptRuntime.Target)instance).name;
        }
    }

    public static final class Theme {
        public double accent() {
            Object instance = this;
            return WidgetDrawing.accent() & 4294967295L;
                }

    }

    public static final class World {
        public JavascriptRuntime.Target[] players() {
            Object instance = this;
            Minecraft minecraft = Minecraft.getInstance();
            ArrayList list = new ArrayList();
            if (minecraft.level != null && minecraft.player != null) {
                for (Object obj : minecraft.level.players()) {
                    Player obj2 = (Player)obj;
                    LocalPlayer player = minecraft.player;
                    if (obj2 != player) {
                        LocalPlayer player2 = minecraft.player;
                        JavascriptRuntime.Target target = new JavascriptRuntime.Target(obj2, player2);
                        list.add(target);
                    }
                }
            }

            JavascriptRuntime.Target[] obj3 = new JavascriptRuntime.Target[0];
            Object[] args = list.toArray(obj3);
            return (JavascriptRuntime.Target[])((JavascriptRuntime.Target[])args);
                }

    }
}
