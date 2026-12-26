package ru.veylance.client.gui;
import ru.veylance.client.account.ProxyConnectivityTest;
import ru.veylance.client.account.ProxyManager;

import java.lang.reflect.Array;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import ru.veylance.client.util.Exceptions;

public final class ProxyScreen extends BaseMenuScreen {
    private static final float ratio575 = 445.0F;
    private static final float ratio576 = 417.0F;
    private static final float ratio577 = 384.0F;
    private static final float ratio578 = 68.0F;
    private static final float ratio579 = 78.0F;
    private static final float ratio580 = 875.0F;
    private static final float ratio581 = 368.0F;
    private static final float ratio582 = 600.0F;
    private static final float ratio583 = 400.0F;
    private static final int count287 = -1;
    private final ProxyManager proxyManager1 = ProxyManager.INSTANCE;
    private final MenuTextField menuTextField7;
    private final MenuTextField menuTextField8;
    private final MenuTextField menuTextField9;
    private ProxyManager.Type type1;
    private static final Object state128;
    private static final Object state129;
    private int count288;
    private String label259;
    private long stamp100;
    private boolean enabled101;

    public ProxyScreen(Screen screen) {
        super(Component.literal("Прокси"), screen);
        Runnable task = resolveRunnable111(this);
        this.menuTextField7 = new MenuTextField("185.22.14.9:1080 или целая строка", 512, task);
        Runnable task2 = resolveRunnable118();
        this.menuTextField8 = new MenuTextField("необязательно", 128, task2);
        Runnable task3 = resolveRunnable182();
        this.menuTextField9 = new MenuTextField("необязательно", 128, task3);
        this.type1 = ProxyManager.Type.SOCKS5;
        this.count288 = -2;
        this.label259 = "";
        List list = this.entries16;
        MenuTextField menuTextField = this.menuTextField7;
        list.add(menuTextField);
        List list2 = this.entries16;
        MenuTextField menuTextField2 = this.menuTextField8;
        list2.add(menuTextField2);
        List list3 = this.entries16;
        MenuTextField menuTextField3 = this.menuTextField9;
        list3.add(menuTextField3);
        MenuTextField menuTextField4 = this.menuTextField9;
        menuTextField4.enabled43 = true;
    }

    @Override
    protected boolean themed() {
        Object instance = this;
        return true;
        }

    @Override
    protected void drawPanel(GuiGraphicsExtractor var1_arg, float f, long l) {
        Object instance = this;
        Object obj = var1_arg;
        Object proxiesResult = ProxyManager.proxiesImpl(((ProxyScreen)instance).proxyManager1);
        Object activeResult = ProxyManager.activeImpl(((ProxyScreen)instance).proxyManager1);
        if (((ProxyScreen)instance).count288 == -2) {
            boolean empty = ((List)proxiesResult).isEmpty();
            int i;
            if (empty) {
                i = -1;
            } else {
                int obj2 = ProxyManager.selectedIndexImpl(((ProxyScreen)instance).proxyManager1);
                i = Math.max(0, obj2);
            }

            execStep904(instance, i);
        }

        int obj3 = ((ProxyScreen)instance).count288;
        int i2 = ((List)proxiesResult).size();
        if (obj3 >= i2) {
            boolean empty2 = ((List)proxiesResult).isEmpty();
            int i3;
            if (empty2) {
                i3 = -1;
            } else {
                i3 = ((List)proxiesResult).size() - 1;
            }

            execStep904(instance, i3);
        }

        ((ProxyScreen)instance).chrome((GuiGraphicsExtractor)obj, 1, f);
        int i4 = ((List)proxiesResult).size();
        String str = plural(((List)proxiesResult).size(), "прокси", "прокси", "прокси");
        String str2;
        if (activeResult != null) {
            Object addressResult = ProxyManager.Proxy.addressImpl(activeResult);
            str2 = (" · подключён " + addressResult);
        } else {
            str2 = " · игра идёт напрямую";
        }

        String obj4 = (i4 + " " + str + str2);
        FontRenderer.Face face = UiDrawing.face16;
        int i5 = UiDrawing.computeIndex47();
        UiDrawing.text((GuiGraphicsExtractor)obj, face, "Прокси", 445.0F, 322.0F, 30.0F, i5);
        FontRenderer.Face face2 = UiDrawing.face14;
        int i6 = MenuTheme.sub();
        UiDrawing.measure11((GuiGraphicsExtractor)obj, "px.subtitle", face2, obj4, 445.0F, 352.0F, 13.0F, i6);
        Runnable task = resolveRunnable211((ProxyScreen)instance);
        float f2 = ((ProxyScreen)instance)
                .tool((GuiGraphicsExtractor)obj, "add", 1475.0F, 311.0F, "plus", "Добавить прокси", (String)null, 0, 1, f, task)
            + 12.0F;
        float f3 = 1475.0F - f2;
        if (!((List)proxiesResult).isEmpty()) {
            Runnable obj5 = resolveRunnable32((ProxyScreen)instance);
            ((ProxyScreen)instance).tool((GuiGraphicsExtractor)obj, "checkAll", f3, 311.0F, "refresh", "Проверить все", (String)null, 0, 0, f, obj5);
        }

        execStep590(instance, obj, proxiesResult, activeResult, f);
        execStep571(instance, obj, proxiesResult, activeResult, f, l);
        }

    private void lmb_drawDetails_4(ProxyManager.Proxy var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = resolveObject431(obj);
        if (obj3 == null) {
            execStep747(obj, "Неверный адрес или порт");
        } else {
            label17:
            if (obj2 != null) {
                Object addressResult = ProxyManager.Proxy.addressImpl(obj2);
                Object addressResult2 = ProxyManager.Proxy.addressImpl(obj3);
                if (((String)addressResult).equalsIgnoreCase((String)addressResult2)) {
                    Object userResult = ProxyManager.Proxy.userImpl(obj2);
                    Object userResult2 = ProxyManager.Proxy.userImpl(obj3);
                    if (((String)userResult).equals(userResult2)) {
                        break label17;
                    }
                }

                ProxyManager obj4 = ((ProxyScreen)obj).proxyManager1;
                int i = ((ProxyScreen)obj).count288;
                ProxyManager.removeImpl(obj4, i);
            }

            ProxyManager.addImpl(((ProxyScreen)obj).proxyManager1, obj3);
            int i2 = ProxyManager.selectedIndexImpl(((ProxyScreen)obj).proxyManager1);
            execStep904(obj, i2);
            ProxyManager proxyManager = ((ProxyScreen)obj).proxyManager1;
            int i3 = ProxyManager.selectedIndexImpl(((ProxyScreen)obj).proxyManager1);
            ProxyManager.selectImpl(proxyManager, i3);
            ProxyManager.setEnabledImpl(((ProxyScreen)obj).proxyManager1, true);
            execStep110(obj, obj3);
            execStep747(obj, "Сохранено · новые соединения идут через прокси");
        }
        }

    private void lmb_drawDetails_3() {
        Object obj = this;
        ProxyManager.setEnabledImpl(((ProxyScreen)obj).proxyManager1, false);
        execStep747(obj, "Прокси выключен");
        }

    private void lmb_drawDetails_2() {
        Object obj = this;
        Object obj2 = resolveObject431(obj);
        execStep110(obj, obj2);
        }

    private void lmb_drawDetails_1(ProxyManager.Type var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ((ProxyScreen)obj).type1 = (ProxyManager.Type)obj2;
        }

    private void lmb_drawDetails_0() {
        Object obj = this;
        ProxyManager proxyManager = ((ProxyScreen)obj).proxyManager1;
        int i = ((ProxyScreen)obj).count288;
        ProxyManager.removeImpl(proxyManager, i);
        boolean empty = ((List)ProxyManager.proxiesImpl(((ProxyScreen)obj).proxyManager1)).isEmpty();
        byte b;
        if (empty) {
            b = -1;
        } else {
            b = 0;
        }

        execStep904(obj, b);
        execStep747(obj, "Прокси удалён");
        }

    private void lmb_drawList_2(int i) {
        Object obj = this;
        ProxyManager.removeImpl(((ProxyScreen)obj).proxyManager1, i);
        boolean empty = ((List)ProxyManager.proxiesImpl(((ProxyScreen)obj).proxyManager1)).isEmpty();
        byte b;
        if (empty) {
            b = -1;
        } else {
            b = 0;
        }

        execStep904(obj, b);
        execStep747(obj, "Прокси удалён");
        }

    private void lmb_drawList_1(int i) {
        Object obj = this;
        execStep904(obj, i);
        }

    private void lmb_drawList_0(ProxyManager.Proxy var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        execStep110(obj, obj2);
        }

    private void lmb_drawPanel_1() {
        Object obj = this;
        Object obj2 = obj;

        for (Object obj3 : (List)ProxyManager.proxiesImpl(((ProxyScreen)obj).proxyManager1)) {
            ProxyManager.Proxy obj4 = (ProxyManager.Proxy)obj3;
            execStep110(obj2, obj4);
        }
        }

    private void lmb_drawPanel_0() {
        Object obj = this;
        execStep904(obj, -1);
        }

    private void lmb_check_0(String var1_arg, ProxyConnectivityTest.Result var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Minecraft minecraft = ((ProxyScreen)obj).minecraft;
        Runnable task = resolveRunnable246((String)obj2, (ProxyConnectivityTest.Result)obj3);
        minecraft.execute(task);
        }

    private static void lmb_check_1(String var0_arg, ProxyConnectivityTest.Result var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        ((Map)state128).put(obj, obj2);
        ((Map)state129).remove(obj);
        }

    private static void lmb_new_2() {
        }

    private static void lmb_new_1() {
        }

    private void lmb_new_0() {
        Object obj = this;
        execStep686(obj);
        }

    private static Runnable resolveRunnable111(ProxyScreen proxyScreen) {
        return makeReturn435(proxyScreen);
    }

    private static Runnable resolveRunnable118() {
        return ((Runnable)(() -> { ProxyScreen.writeValue639(); }));
    }

    private static Runnable resolveRunnable182() {
        return ((Runnable)(() -> { ProxyScreen.writeValue640(); }));
    }

    private static Consumer<ProxyConnectivityTest.Result> resolveConsumer17(ProxyScreen proxyScreen, String str) {
        return makeReturn480(proxyScreen, str);
    }

    private static Runnable resolveRunnable211(ProxyScreen proxyScreen) {
        return makeReturn481(proxyScreen);
    }

    private static Runnable resolveRunnable32(ProxyScreen proxyScreen) {
        return makeReturn482(proxyScreen);
    }

    private static Runnable resolveRunnable35(ProxyScreen proxyScreen, ProxyManager.Proxy proxy) {
        return makeReturn483(proxyScreen, proxy);
    }

    private static Runnable resolveRunnable218(ProxyScreen proxyScreen, int i) {
        return makeReturn484(proxyScreen, i);
    }

    private static Runnable resolveRunnable191(ProxyScreen proxyScreen, int i) {
        return makeReturn485(proxyScreen, i);
    }

    private static Runnable resolveRunnable240(ProxyScreen proxyScreen) {
        return makeReturn486(proxyScreen);
    }

    private static Runnable resolveRunnable141(ProxyScreen proxyScreen, ProxyManager.Type type) {
        return makeReturn487(proxyScreen, type);
    }

    private static Runnable resolveRunnable214(ProxyScreen proxyScreen) {
        return makeReturn488(proxyScreen);
    }

    private static Runnable resolveRunnable116(ProxyScreen proxyScreen) {
        return makeReturn489(proxyScreen);
    }

    private static Runnable resolveRunnable180(ProxyScreen proxyScreen, ProxyManager.Proxy proxy) {
        return makeReturn490(proxyScreen, proxy);
    }

    private static Runnable resolveRunnable246(String str, ProxyConnectivityTest.Result result) {
        return makeReturn491(str, result);
    }

    public void execStep944() {
        super.added();
    }

    public static void execStep699(Object obj) {
        ((ProxyScreen)obj).execStep944();
    }

    public boolean evalCheck407() {
        return super.capturesInput();
    }

    public static boolean evalCheck288(Object obj) {
        return ((ProxyScreen)obj).evalCheck407();
    }

    public boolean evalCheck415(CharacterEvent characterEvent) {
        return super.charTyped(characterEvent);
    }

    public static boolean evalCheck384(Object obj, Object obj2) {
        return ((ProxyScreen)obj).evalCheck415((CharacterEvent)obj2);
    }

    public void execStep951(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractBackground(graphics, i, i2, f);
    }

    public static void execStep161(Object obj, Object obj2, int i, int i2, float f) {
        ((ProxyScreen)obj).execStep951((GuiGraphicsExtractor)obj2, i, i2, f);
    }

    public void execStep955(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractRenderState(graphics, i, i2, f);
    }

    public static void execStep296(Object obj, Object obj2, int i, int i2, float f) {
        ((ProxyScreen)obj).execStep955((GuiGraphicsExtractor)obj2, i, i2, f);
    }

    public boolean evalCheck435() {
        return super.isInputCaptured();
    }

    public static boolean evalCheck324(Object obj) {
        return ((ProxyScreen)obj).evalCheck435();
    }

    public boolean evalCheck443() {
        return super.isPauseScreen();
    }

    public static boolean evalCheck117(Object obj) {
        return ((ProxyScreen)obj).evalCheck443();
    }

    public boolean evalCheck449(KeyEvent keyEvent) {
        return super.keyPressed(keyEvent);
    }

    public static boolean evalCheck224(Object obj, Object obj2) {
        return ((ProxyScreen)obj).evalCheck449((KeyEvent)obj2);
    }

    public boolean evalCheck457(MouseButtonEvent mouseButtonEvent, boolean flag) {
        return super.mouseClicked(mouseButtonEvent, flag);
    }

    public static boolean evalCheck332(Object obj, Object obj2, boolean flag) {
        return ((ProxyScreen)obj).evalCheck457((MouseButtonEvent)obj2, flag);
    }

    public boolean evalCheck458(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        return super.mouseDragged(mouseButtonEvent, d, d2);
    }

    public static boolean evalCheck138(Object obj, Object obj2, double d, double d2) {
        return ((ProxyScreen)obj).evalCheck458((MouseButtonEvent)obj2, d, d2);
    }

    public boolean evalCheck408(MouseButtonEvent mouseButtonEvent) {
        return super.mouseReleased(mouseButtonEvent);
    }

    public static boolean evalCheck305(Object obj, Object obj2) {
        return ((ProxyScreen)obj).evalCheck408((MouseButtonEvent)obj2);
    }

    public boolean evalCheck409(double d, double d2, double d3, double d4) {
        return super.mouseScrolled(d, d2, d3, d4);
    }

    public static boolean evalCheck276(Object obj, double d, double d2, double d3, double d4) {
        return ((ProxyScreen)obj).evalCheck409(d, d2, d3, d4);
    }

    public void execStep945() {
        super.onClose();
    }

    public static void execStep400(Object obj) {
        ((ProxyScreen)obj).execStep945();
    }

    public void execStep946() {
        super.removed();
    }

    public static void execStep941(Object obj) {
        ((ProxyScreen)obj).execStep946();
    }

    public boolean evalCheck410() {
        return super.shouldCloseOnEsc();
    }

    public static boolean evalCheck87(Object obj) {
        return ((ProxyScreen)obj).evalCheck410();
    }

    public static void execStep110(Object obj, Object obj2) {
        Object obj3 = resolveObject140(obj2);
        if (!((Map)state129).containsKey(obj3)) {
            CompletableFuture obj4 = ProxyConnectivityTest.test((ProxyManager.Proxy)obj2);
            ((Map)state129).put(obj3, obj4);
            Consumer consumer = resolveConsumer17((ProxyScreen)obj, (String)obj3);
            obj4.thenAccept(consumer);
        }
    }

    public static Object resolveObject431(Object obj) {
        ProxyManager.Type obj2 = ((ProxyScreen)obj).type1;
        String str = ((ProxyScreen)obj).menuTextField7.label146;
        String str2 = ((ProxyScreen)obj).menuTextField8.label146;
        String str3 = ((ProxyScreen)obj).menuTextField9.label146;
        return ProxyManager.parse(obj2, str, str2, str3);
    }

    public static void execStep571(Object obj, Object obj2, Object obj3, Object obj4, float f, long l) {
        float obj5;
        Object obj6;
        Object obj7;
        float f2;
        float f3;
        float f4;
        ProxyManager.Proxy proxy;
        label144: {
            obj6 = obj;
            obj7 = obj2;
            obj5 = f;
            ((ProxyScreen)obj).glass((GuiGraphicsExtractor)obj2, 875.0F, 368.0F, 600.0F, 400.0F, 16.0F);
            f2 = 903.0F;
            f3 = 544.0F;
            f4 = 368.0F;
            if (((ProxyScreen)obj).count288 >= 0) {
                int obj8 = ((ProxyScreen)obj).count288;
                int i = ((List)obj3).size();
                if (obj8 < i) {
                    int obj9 = ((ProxyScreen)obj).count288;
                    Object obj10 = ((List)obj3).get(obj9);
                    proxy = (ProxyManager.Proxy)obj10;
                    break label144;
                }
            }

            proxy = null;
        }

        boolean obj11;
        if (proxy != null && ProxyManager.Proxy.equalsImpl(proxy, obj4)) {
            obj11 = true;
        } else {
            obj11 = false;
        }

        Object obj12;
        if (proxy != null) {
            obj12 = proxy;
        } else {
            obj12 = resolveObject431(obj);
        }

        ProxyConnectivityTest.Result obj13;
        if (obj12 == null) {
            obj13 = null;
        } else {
            Object obj14 = state128;
            Object obj15 = resolveObject140(obj12);
            Object obj16 = ((Map)obj14).get(obj15);
            obj13 = (ProxyConnectivityTest.Result)obj16;
        }

        boolean obj19;
        label133: {
            if (obj12 != null) {
                Object obj17 = state129;
                Object obj18 = resolveObject140(obj12);
                if (((Map)obj17).containsKey(obj18)) {
                    obj19 = true;
                    break label133;
                }
            }

            obj19 = false;
        }

        FontRenderer.Face obj20 = UiDrawing.face16;
        String str;
        if (proxy == null) {
            str = "Новый прокси";
        } else {
            FontRenderer.Face obj21 = UiDrawing.face16;
            Object hostResult = ProxyManager.Proxy.hostImpl(proxy);
            str = UiDrawing.resolveLabel5(obj21, (String)hostResult, 18.0F, 380.0F);
        }

        float obj22 = f4 + 37.5F;
        int i2 = UiDrawing.computeIndex47();
        float f5 = UiDrawing.measure11((GuiGraphicsExtractor)obj2, "px.title", obj20, str, f2, obj22, 18.0F, i2);
        if (obj11) {
            float obj23 = UiDrawing.width(UiDrawing.face20, "● Подключён", 10.0F) + 14.0F;
            GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
            float f6 = f2 + f5 + 10.0F;
            float f7 = f4 + 28.5F;
            int i3 = MenuTheme.computeIndex11(-11870592, 0.14F);
            guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, f6, f7, obj23, 18.0F, 5.0F, i3);
            FontRenderer.Face face = UiDrawing.face20;
            float f8 = f2 + f5 + 17.0F;
            float f9 = f4 + 38.0F;
            UiDrawing.text((GuiGraphicsExtractor)obj2, face, "● Подключён", f8, f9, 10.0F, -11870592);
        }

        String obj24;
        if (obj19) {
            obj24 = "Проверяем соединение…";
        } else if (obj13 != null && ProxyConnectivityTest.Result.runStep318(obj13)) {
            long millisResult = ProxyConnectivityTest.Result.millisImpl(obj13);
            Object textResult = ProxyConnectivityTest.Result.textImpl(obj13);
            obj24 = ("Пинг " + millisResult + " ms · внешний IP " + textResult);
        } else if (obj13 != null) {
            obj24 = "Прокси не ответил";
        } else if (obj11) {
            obj24 = "Весь трафик Minecraft идёт через этот прокси";
        } else {
            obj24 = "Проверим соединение перед сохранением";
        }

        String obj25 = "px.sub";
        FontRenderer.Face face2 = UiDrawing.face14;
        float f10 = f4 + 62.0F;
        float f11 = 12.0F;
        int i4;
        if (obj13 != null && !ProxyConnectivityTest.Result.runStep318(obj13) && !obj19) {
            i4 = -1086613;
        } else {
            i4 = MenuTheme.sub();
        }

        UiDrawing.measure11((GuiGraphicsExtractor)obj2, obj25, face2, obj24, f2, f10, f11, i4);
        if (proxy != null) {
            float obj26 = f4 + 24.0F;
            float f12 = ((ProxyScreen)obj).hover("px.del", 1423.0F, obj26, 28.0F, 28.0F, f);
            float f13 = f4 + 31.0F;
            int i5 = UiDrawing.mix(MenuTheme.mute(), -495247, f12);
            UiDrawing.icon((GuiGraphicsExtractor)obj2, "trash", 1430.0F, f13, 14.0F, i5);
            float f14 = f4 + 24.0F;
            Runnable task = resolveRunnable240((ProxyScreen)obj);
            ((ProxyScreen)obj).clickable(1423.0F, f14, 28.0F, 28.0F, task, (Runnable)null);
        }

        float obj27 = f4 + 92.0F;
        UiDrawing.execStep563(obj, obj2, "Тип", f2, obj27);
        float f15 = obj27 + 20.0F;
        ProxyManager.Type[] typeArr = ProxyManager.Type.values();
        float f16 = f3 - 6.0F;
        int i6 = Array.getLength(typeArr) - 1;
        float f17 = 2 * i6;
        float f18 = f16 - f17;
        float length = Array.getLength(typeArr);
        float f19 = f18 / length;
        GuiShapeRenderer guiShapeRenderer2 = guiShapeRenderer16;
        int i7 = tint(0.04F);
        guiShapeRenderer2.render191((GuiGraphicsExtractor)obj2, f2, f15, f3, 36.0F, 10.0F, i7);
        float f20 = ((ProxyScreen)obj).type1.ordinal();
        float f21 = ((ProxyScreen)obj).animate("px.type", f20, f, 16.0F);
        GuiShapeRenderer guiShapeRenderer3 = guiShapeRenderer16;
        float f22 = f2 + 3.0F;
        float f23 = f19 + 2.0F;
        float f24 = f21 * f23;
        float f25 = f22 + f24;
        float f26 = f15 + 3.0F;
        int i8 = MenuTheme.computeIndex11(UiDrawing.accent(), 0.18F);
        guiShapeRenderer3.render191((GuiGraphicsExtractor)obj2, f25, f26, f19, 30.0F, 8.0F, i8);
        int i9 = 0;

        while (true) {
            int length2 = Array.getLength(typeArr);
            if (i9 >= length2) {
                float obj30 = f15 + 54.0F;
                UiDrawing.execStep563(obj6, obj7, "Адрес и порт", f2, obj30);
                MenuTextField menuTextField = ((ProxyScreen)obj6).menuTextField7;
                float f41 = obj30 + 20.0F;
                MenuTextField.execStep409(obj6, obj7, menuTextField, f2, f41, f3, obj5, l);
                float f42 = obj30 + 78.0F;
                float f43 = (f3 - 12.0F) / 2.0F;
                UiDrawing.execStep563(obj6, obj7, "Логин", f2, f42);
                float f44 = f2 + f43 + 12.0F;
                UiDrawing.execStep563(obj6, obj7, "Пароль", f44, f42);
                MenuTextField menuTextField2 = ((ProxyScreen)obj6).menuTextField8;
                float f45 = f42 + 20.0F;
                MenuTextField.execStep409(obj6, obj7, menuTextField2, f2, f45, f43, obj5, l);
                MenuTextField menuTextField3 = ((ProxyScreen)obj6).menuTextField9;
                float f46 = f2 + f43 + 12.0F;
                float f47 = f42 + 20.0F;
                MenuTextField.execStep409(obj6, obj7, menuTextField3, f46, f47, f43, obj5, l);
                float f48 = f42 + 82.0F;
                Object obj31 = resolveObject431(obj6);
                boolean flag;
                boolean flag2;
                if (obj31 != null) {
                    flag = true;
                    flag2 = true;
                } else {
                    flag = false;
                    flag2 = false;
                }

                String obj32;
                if (obj19) {
                    obj32 = "Проверка…";
                } else {
                    obj32 = "Проверить";
                }

                boolean obj33 = flag2 && !obj19;
                Runnable task3 = resolveRunnable214((ProxyScreen)obj6);
                ((ProxyScreen)obj6)
                    .wbutton((GuiGraphicsExtractor)obj7, "px.check", f2, f48, 200.0F, 48.0F, (String)null, obj32, 0, obj33, obj5, task3);
                float f49 = f2 + 210.0F;
                float f50 = f3 - 210.0F;
                if (obj11) {
                    Runnable obj34 = resolveRunnable116((ProxyScreen)obj6);
                    ((ProxyScreen)obj6)
                        .wbutton((GuiGraphicsExtractor)obj7, "px.conn", f49, f48, f50, 48.0F, (String)null, "Отключить", 0, true, obj5, obj34);
                } else {
                    Runnable obj35 = resolveRunnable180((ProxyScreen)obj6, proxy);
                    ((ProxyScreen)obj6)
                        .wbutton(
                            (GuiGraphicsExtractor)obj7,
                            "px.save",
                            f49,
                            f48,
                            f50,
                            48.0F,
                            (String)null,
                            "Сохранить и включить",
                            1,
                            flag,
                            obj5,
                            obj35
                        );
                }

                String obj36;
                float f51;
                label102: {
                    obj36 = "px.status";
                    if (!((ProxyScreen)obj6).label259.isEmpty()) {
                        long obj37 = System.nanoTime();
                        long l2 = ((ProxyScreen)obj6).stamp100;
                        if (Long.compare(obj37 - l2, 3000000000L) < 0) {
                            f51 = 1.0F;
                            break label102;
                        }
                    }

                    f51 = 0.0F;
                }

                float obj38 = ((ProxyScreen)obj6).animate(obj36, f51, obj5, 10.0F);
                int i15 = obj38 != 0.01F ? (!Float.isNaN(obj38) && !Float.isNaN(0.01F) ? Float.compare(obj38, 0.01F) : -1) : 0;
                if (i15 > 0) {
                    float obj39 = guiShapeRenderer16.opacity();
                    GuiShapeRenderer guiShapeRenderer4 = guiShapeRenderer16;
                    float f52 = obj39 * obj38;
                    guiShapeRenderer4.draw41(f52);
                    FontRenderer.Face face4 = UiDrawing.face15;
                    String str4 = ((ProxyScreen)obj6).label259;
                    int i16 = MenuTheme.sub();
                    UiDrawing.measure8((GuiGraphicsExtractor)obj7, face4, str4, 1175.0F, 790.0F, 12.0F, i16);
                    guiShapeRenderer16.draw41(obj39);
                }

                return;
            }

            float obj28 = f2 + 3.0F;
            float f27 = i9;
            float f28 = f19 + 2.0F;
            float f29 = f27 * f28;
            float f30 = obj28 + f29;
            float f31 = i9;
            float f32 = Math.abs(f21 - f31);
            float f33 = 1.0F - f32;
            float f34 = Math.max(0.0F, f33);
            String str2 = ("px.t" + i9);
            float f35 = f15 + 3.0F;
            float f36 = ((ProxyScreen)obj6).hover(str2, f30, f35, f19, 30.0F, obj5);
            FontRenderer.Face face3 = UiDrawing.face15;
            String str3 = typeArr[i9].label;
            float f37 = f19 / 2.0F;
            float f38 = f30 + f37;
            float f39 = f15 + 18.0F;
            int i10 = MenuTheme.sub();
            int i11 = UiDrawing.computeIndex47();
            int i12 = UiDrawing.mix(i10, i11, f36);
            int i13 = UiDrawing.computeIndex47();
            int i14 = UiDrawing.mix(i12, i13, f34);
            UiDrawing.measure8((GuiGraphicsExtractor)obj7, face3, str3, f38, f39, 12.0F, i14);
            Object obj29 = typeArr[i9];
            float f40 = f15 + 3.0F;
            Runnable task2 = resolveRunnable141((ProxyScreen)obj6, (ProxyManager.Type)obj29);
            ((ProxyScreen)obj6).clickable(f30, f40, f19, 30.0F, task2, (Runnable)null);
            i9++;
        }

    }

    public static void execStep590(Object obj, Object obj2, Object obj3, Object obj4, float f) {
        Object obj5 = obj;
        Object obj6 = obj2;
        Object obj7 = obj3;
        Object obj8 = obj4;
        float f2 = f;
        float f3 = 384.0F;
        if (((List)obj3).isEmpty()) {
            ((ProxyScreen)obj).glass((GuiGraphicsExtractor)obj2, 445.0F, f3, 417.0F, 68.0F, 14.0F);
            FontRenderer.Face face = UiDrawing.face15;
            float f4 = f3 + 25.0F;
            int i = UiDrawing.computeIndex47();
            UiDrawing.text((GuiGraphicsExtractor)obj2, face, "Прокси пока нет", 465.0F, f4, 14.0F, i);
            FontRenderer.Face face2 = UiDrawing.face14;
            float f5 = f3 + 45.0F;
            int i2 = MenuTheme.mute();
            UiDrawing.text((GuiGraphicsExtractor)obj2, face2, "SOCKS5, SOCKS4 или HTTP — заполните форму справа", 465.0F, f5, 11.5F, i2);
        } else {
            int obj9 = 0;

            while (true) {
                int obj10 = ((List)obj7).size();
                if (obj9 >= obj10) {
                    break;
                }

                float obj11 = f3 + 68.0F;
                int i3 = obj11 != 984.0F ? (!Float.isNaN(obj11) && !Float.isNaN(984.0F) ? Float.compare(obj11, 984.0F) : 1) : 0;
                if (i3 > 0) {
                    break;
                }

                Object obj12 = ((List)obj7).get(obj9);
                ProxyManager.Proxy proxy = (ProxyManager.Proxy)obj12;
                Object obj13 = resolveObject140(proxy);
                Object obj14 = ((Map)state128).get(obj13);
                ProxyConnectivityTest.Result result = (ProxyConnectivityTest.Result)obj14;
                boolean equalsResult = ProxyManager.Proxy.equalsImpl(proxy, obj8);
                boolean flag = ((Map)state129).containsKey(obj13);
                String str = ("row.p" + obj9);
                float f6 = ((ProxyScreen)obj5).hover(str, 445.0F, f3, 417.0F, 68.0F, f2);
                String str2 = ("rowSel.p" + obj9);
                int i4 = ((ProxyScreen)obj5).count288;
                float f7;
                if (i4 == obj9) {
                    f7 = 1.0F;
                } else {
                    f7 = 0.0F;
                }

                float obj15 = ((ProxyScreen)obj5).animate(str2, f7, f2, 14.0F);
                ((ProxyScreen)obj5).glass((GuiGraphicsExtractor)obj6, 445.0F, f3, 417.0F, 68.0F, 14.0F);
                int i5 = f6 != 0.01F ? (!Float.isNaN(f6) && !Float.isNaN(0.01F) ? Float.compare(f6, 0.01F) : -1) : 0;
                if (i5 > 0) {
                    GuiShapeRenderer obj16 = guiShapeRenderer16;
                    int i6 = tint(0.035F * f6);
                    obj16.render191((GuiGraphicsExtractor)obj6, 445.0F, f3, 417.0F, 68.0F, 14.0F, i6);
                }

                int obj17 = obj15 != 0.01F ? (!Float.isNaN(obj15) && !Float.isNaN(0.01F) ? Float.compare(obj15, 0.01F) : -1) : 0;
                if (obj17 > 0) {
                    GuiShapeRenderer obj18 = guiShapeRenderer16;
                    int i7 = UiDrawing.accent();
                    float f8 = 0.1F * obj15;
                    int i8 = MenuTheme.computeIndex11(i7, f8);
                    obj18.render191((GuiGraphicsExtractor)obj6, 445.0F, f3, 417.0F, 68.0F, 14.0F, i8);
                }

                boolean obj19;
                if (result != null && !ProxyConnectivityTest.Result.runStep318(result)) {
                    obj19 = true;
                } else {
                    obj19 = false;
                }

                FontRenderer.Face obj20 = UiDrawing.face16;
                FontRenderer.Face face3 = UiDrawing.face16;
                Object hostResult = ProxyManager.Proxy.hostImpl(proxy);
                String str3 = UiDrawing.resolveLabel5(face3, (String)hostResult, 14.0F, 190.0F);
                float f9 = f3 + 23.0F;
                int i9;
                if (obj19) {
                    i9 = MenuTheme.sub();
                } else {
                    i9 = UiDrawing.computeIndex47();
                }

                float obj21 = UiDrawing.text((GuiGraphicsExtractor)obj6, obj20, str3, 465.0F, f9, 14.0F, i9);
                if (equalsResult) {
                    GuiShapeRenderer obj22 = guiShapeRenderer16;
                    float f10 = 465.0F + obj21 + 8.0F;
                    float f11 = f3 + 19.0F;
                    obj22.render191((GuiGraphicsExtractor)obj6, f10, f11, 8.0F, 8.0F, 4.0F, -11870592);
                }

                FontRenderer.Face obj23 = UiDrawing.face18;
                FontRenderer.Face face4 = UiDrawing.face18;
                Object addressResult = ProxyManager.Proxy.addressImpl(proxy);
                boolean login = ProxyManager.Proxy.hasLoginImpl(proxy);
                String str4;
                if (login) {
                    Object userResult = ProxyManager.Proxy.userImpl(proxy);
                    str4 = (" · " + userResult);
                } else {
                    str4 = "";
                }

                String obj24 = ("" + addressResult + str4);
                String str5 = UiDrawing.resolveLabel5(face4, obj24, 11.5F, 190.0F);
                float f12 = f3 + 45.0F;
                int i10 = MenuTheme.mute();
                UiDrawing.text((GuiGraphicsExtractor)obj6, obj23, str5, 465.0F, f12, 11.5F, i10);
                FontRenderer.Face face5 = UiDrawing.face18;
                String str6 = ((ProxyManager.Type)ProxyManager.Proxy.typeImpl(proxy)).label;
                float f13 = f3 + 34.0F;
                int i11 = MenuTheme.sub();
                UiDrawing.text((GuiGraphicsExtractor)obj6, face5, str6, 675.0F, f13, 10.5F, i11);
                String str7;
                if (flag) {
                    str7 = "…";
                } else if (result == null) {
                    str7 = "—";
                } else if (ProxyConnectivityTest.Result.runStep318(result)) {
                    str7 = (ProxyConnectivityTest.Result.millisImpl(result) + " ms");
                } else {
                    str7 = "не отвечает";
                }

                int obj25;
                if (obj19) {
                    obj25 = -1086613;
                } else if (result != null && Long.compare(ProxyConnectivityTest.Result.millisImpl(result), 80L) >= 0) {
                    obj25 = -670639;
                } else if (result == null) {
                    obj25 = MenuTheme.mute();
                } else {
                    obj25 = UiDrawing.computeIndex47();
                }

                FontRenderer.Face obj26 = UiDrawing.face15;
                float f14 = f3 + 34.0F;
                UiDrawing.text((GuiGraphicsExtractor)obj6, obj26, str7, 735.0F, f14, 12.0F, obj25);
                String str8 = ("row.check" + obj9);
                float f15 = f3 + 20.0F;
                float f16 = ((ProxyScreen)obj5).hover(str8, 820.0F, f15, 28.0F, 28.0F, f2);
                float f17 = f3 + 26.5F;
                int i12 = MenuTheme.mute();
                int i13 = UiDrawing.computeIndex47();
                float f18;
                if (flag) {
                    f18 = 1.0F;
                } else {
                    f18 = 0.0F;
                }

                float obj27 = Math.max(f16, f18);
                int i14 = UiDrawing.mix(i12, i13, obj27);
                UiDrawing.icon((GuiGraphicsExtractor)obj6, "refresh", 827.0F, f17, 15.0F, i14);
                float f19 = f3 + 20.0F;
                Runnable task = resolveRunnable35((ProxyScreen)obj5, proxy);
                ((ProxyScreen)obj5).clickable(820.0F, f19, 28.0F, 28.0F, task, (Runnable)null);
                Runnable task2 = resolveRunnable218((ProxyScreen)obj5, obj9);
                Runnable task3 = resolveRunnable191((ProxyScreen)obj5, obj9);
                ((ProxyScreen)obj5).clickable(445.0F, f3, 417.0F, 68.0F, task2, task3);
                f3 += 78.0F;
                obj9++;
            }
        }
    }

    public static void execStep686(Object obj) {
        Object obj2 = obj;
        if (!((ProxyScreen)obj).enabled101) {
            String obj3 = ((ProxyScreen)obj).menuTextField7.label146.strip();
            if (!obj3.contains("@") && !obj3.contains("://") && Array.getLength(obj3.split(":")) != 4) {
                return;
            }

            Locale root = Locale.ROOT;
            String str = obj3.toLowerCase(root);
            boolean flag = str.startsWith("http");
            ProxyManager.Type type;
            if (flag) {
                type = ProxyManager.Type.HTTP;
            } else if (str.startsWith("socks4")) {
                type = ProxyManager.Type.SOCKS4;
            } else {
                type = ProxyManager.Type.SOCKS5;
            }

            if (obj3.contains("://")) {
                int obj4 = obj3.indexOf("://") + 3;
                obj3 = obj3.substring(obj4);
            }

            int obj5 = obj3.lastIndexOf(64);
            String str2;
            Object obj8;
            Object obj9;
            if (obj5 <= 0) {
                String[] obj11 = obj3.split(":");
                if (Array.getLength(obj11) != 4) {
                    return;
                }

                Object obj12 = obj11[0];
                Object obj13 = obj11[1];
                str2 = (obj12 + ":" + obj13);
                obj8 = obj11[2];
                obj9 = obj11[3];
            } else {
                str2 = obj3.substring(0, obj5);
                int i = obj5 + 1;
                String str3 = obj3.substring(i);
                boolean flag2;
                if (str2.matches("[\\w.-]+:\\d{1,5}") && !str3.matches("[\\w.-]+:\\d{1,5}")) {
                    flag2 = true;
                } else {
                    flag2 = false;
                }

                String obj6;
                if (flag2) {
                    obj6 = str3;
                } else {
                    obj6 = str2;
                }

                if (!flag2) {
                    str2 = str3;
                }

                int obj7 = obj6.indexOf(58);
                if (obj7 < 0) {
                    obj8 = obj6;
                } else {
                    obj8 = obj6.substring(0, obj7);
                }

                if (obj7 < 0) {
                    obj9 = "";
                } else {
                    int obj10 = obj7 + 1;
                    obj9 = obj6.substring(obj10);
                }
            }

            ((ProxyScreen)obj).enabled101 = true;

            try {
                ((ProxyScreen)obj2).type1 = type;
                ((ProxyScreen)obj2).menuTextField7.set(str2);
                ((ProxyScreen)obj2).menuTextField8.set((String)obj8);
                ((ProxyScreen)obj2).menuTextField9.set((String)obj9);
            } catch (Throwable failure) {
                ((ProxyScreen)obj).enabled101 = false;
                throw Exceptions.rethrow(failure);
            }

            ((ProxyScreen)obj).enabled101 = false;
            execStep747(obj, "Заполнено из строки");
        }


    }

    public static void execStep747(Object obj, Object obj2) {
        ((ProxyScreen)obj).label259 = (String)obj2;
        long l = System.nanoTime();
        ((ProxyScreen)obj).stamp100 = l;
    }

    public static void execStep904(Object obj, int i) {
        ((ProxyScreen)obj).count288 = i;
        Object proxiesResult = ProxyManager.proxiesImpl(((ProxyScreen)obj).proxyManager1);
        if (i >= 0) {
            int obj2 = ((List)proxiesResult).size();
            if (i < obj2) {
                Object obj3 = ((List)proxiesResult).get(i);
                ProxyManager.Proxy proxy = (ProxyManager.Proxy)obj3;
                Object typeResult = ProxyManager.Proxy.typeImpl(proxy);
                ((ProxyScreen)obj).type1 = (ProxyManager.Type)typeResult;
                MenuTextField menuTextField = ((ProxyScreen)obj).menuTextField7;
                Object addressResult = ProxyManager.Proxy.addressImpl(proxy);
                menuTextField.set((String)addressResult);
                MenuTextField menuTextField2 = ((ProxyScreen)obj).menuTextField8;
                Object userResult = ProxyManager.Proxy.userImpl(proxy);
                menuTextField2.set((String)userResult);
                MenuTextField menuTextField3 = ((ProxyScreen)obj).menuTextField9;
                Object passwordResult = ProxyManager.Proxy.passwordImpl(proxy);
                menuTextField3.set((String)passwordResult);
                return;
            }
        }

        ProxyManager.Type sockS5 = ProxyManager.Type.SOCKS5;
        ((ProxyScreen)obj).type1 = sockS5;
        ((ProxyScreen)obj).menuTextField7.set("");
        ((ProxyScreen)obj).menuTextField8.set("");
        ((ProxyScreen)obj).menuTextField9.set("");
    }

    public static Object resolveObject140(Object obj) {
        String obj2 = String.valueOf(ProxyManager.Proxy.typeImpl(obj));
        Object addressResult = ProxyManager.Proxy.addressImpl(obj);
        Object userResult = ProxyManager.Proxy.userImpl(obj);
        return (obj2 + " " + addressResult + " " + userResult);
    }

    public static Runnable makeReturn435(ProxyScreen proxyScreen) {
        return () -> { ProxyScreen.writeValue638(proxyScreen); };
    }

    public static Consumer<ProxyConnectivityTest.Result> makeReturn480(ProxyScreen proxyScreen, String str) {
        return (_p0) -> { ProxyScreen.writeValue641(proxyScreen, str, (ProxyConnectivityTest.Result)_p0); };
    }

    public static Runnable makeReturn481(ProxyScreen proxyScreen) {
        return () -> { ProxyScreen.writeValue642(proxyScreen); };
    }

    public static Runnable makeReturn482(ProxyScreen proxyScreen) {
        return () -> { ProxyScreen.writeValue643(proxyScreen); };
    }

    public static Runnable makeReturn483(ProxyScreen proxyScreen, ProxyManager.Proxy proxy) {
        return () -> { ProxyScreen.writeValue644(proxyScreen, proxy); };
    }

    public static Runnable makeReturn484(ProxyScreen proxyScreen, int i) {
        return () -> { ProxyScreen.writeValue645(proxyScreen, i); };
    }

    public static Runnable makeReturn485(ProxyScreen proxyScreen, int i) {
        return () -> { ProxyScreen.writeValue646(proxyScreen, i); };
    }

    public static Runnable makeReturn486(ProxyScreen proxyScreen) {
        return () -> { ProxyScreen.writeValue647(proxyScreen); };
    }

    public static Runnable makeReturn487(ProxyScreen proxyScreen, ProxyManager.Type type) {
        return () -> { ProxyScreen.writeValue648(proxyScreen, type); };
    }

    public static Runnable makeReturn488(ProxyScreen proxyScreen) {
        return () -> { ProxyScreen.writeValue649(proxyScreen); };
    }

    public static Runnable makeReturn489(ProxyScreen proxyScreen) {
        return () -> { ProxyScreen.writeValue650(proxyScreen); };
    }

    public static Runnable makeReturn490(ProxyScreen proxyScreen, ProxyManager.Proxy proxy) {
        return () -> { ProxyScreen.writeValue651(proxyScreen, proxy); };
    }

    public static Runnable makeReturn491(String str, ProxyConnectivityTest.Result result) {
        return () -> { ProxyScreen.writeValue652(str, result); };
    }

    public static void writeValue638(ProxyScreen proxyScreen) {
        proxyScreen.lmb_new_0();
    }

    public static void writeValue639() {
        lmb_new_1();
    }

    public static void writeValue640() {
        lmb_new_2();
    }

    public static void writeValue641(ProxyScreen proxyScreen, String str, ProxyConnectivityTest.Result result) {
        proxyScreen.lmb_check_0(str, result);
    }

    public static void writeValue642(ProxyScreen proxyScreen) {
        proxyScreen.lmb_drawPanel_0();
    }

    public static void writeValue643(ProxyScreen proxyScreen) {
        proxyScreen.lmb_drawPanel_1();
    }

    public static void writeValue644(ProxyScreen proxyScreen, ProxyManager.Proxy proxy) {
        proxyScreen.lmb_drawList_0(proxy);
    }

    public static void writeValue645(ProxyScreen proxyScreen, int i) {
        proxyScreen.lmb_drawList_1(i);
    }

    public static void writeValue646(ProxyScreen proxyScreen, int i) {
        proxyScreen.lmb_drawList_2(i);
    }

    public static void writeValue647(ProxyScreen proxyScreen) {
        proxyScreen.lmb_drawDetails_0();
    }

    public static void writeValue648(ProxyScreen proxyScreen, ProxyManager.Type type) {
        proxyScreen.lmb_drawDetails_1(type);
    }

    public static void writeValue649(ProxyScreen proxyScreen) {
        proxyScreen.lmb_drawDetails_2();
    }

    public static void writeValue650(ProxyScreen proxyScreen) {
        proxyScreen.lmb_drawDetails_3();
    }

    public static void writeValue651(ProxyScreen proxyScreen, ProxyManager.Proxy proxy) {
        proxyScreen.lmb_drawDetails_4(proxy);
    }

    public static void writeValue652(String str, ProxyConnectivityTest.Result result) {
        lmb_check_1(str, result);
    }

    @Override
    public boolean isPauseScreen() {
        return super.isPauseScreen();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return super.shouldCloseOnEsc();
    }

    @Override
    public void onClose() {
        super.onClose();
    }

    @Override
    public void removed() {
        super.removed();
    }

    @Override
    public boolean isInputCaptured() {
        return super.isInputCaptured();
    }

    @Override
    public boolean capturesInput() {
        return super.capturesInput();
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        return super.keyPressed(keyEvent);
    }

    @Override
    public boolean charTyped(CharacterEvent characterEvent) {
        return super.charTyped(characterEvent);
    }

    @Override
    public boolean mouseScrolled(double d3, double d, double d2, double d4) {
        return super.mouseScrolled(d3, d, d2, d4);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        return super.mouseReleased(mouseButtonEvent);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        return super.mouseDragged(mouseButtonEvent, d, d2);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
        return super.mouseClicked(mouseButtonEvent, flag);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractRenderState(graphics, i, i2, f);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractBackground(graphics, i, i2, f);
    }

    @Override
    public void added() {
        super.added();
    }

    static {
        HashMap obj = new HashMap();
        state128 = obj;
        HashMap hashMap = new HashMap();
        state129 = hashMap;
    }

}
