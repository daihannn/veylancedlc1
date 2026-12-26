package ru.veylance.client.gui;
import ru.veylance.client.util.ClientSupportVersion;
import ru.veylance.client.util.ClientSupport17;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class ProtocolVersionScreen extends BaseMenuScreen {
    private static final float ratio682 = 360.0F;
    private static final float ratio683 = 364.0F;
    private static final float ratio684 = 832.0F;
    private static final float ratio685 = 1220.0F;
    private static final float ratio686 = 284.0F;
    private static final float ratio687 = 70.0F;
    private static final float ratio688 = 368.0F;
    private static final float ratio689 = 872.0F;
    private static final int count305 = 8;
    private static final float ratio690 = 8.0F;
    private static final float ratio691 = 97.0F;
    private static final float ratio692 = 54.0F;
    private final List entries57 = ClientSupport17.versions();
    private final BaseMenuScreen.Scroll scroll8;
    private final MenuTextField menuTextField18;
    private ClientSupportVersion version1;

    public ProtocolVersionScreen(Screen screen) {
        super(Component.literal("ViaFabricPlus"), screen);
        this.scroll8 = new BaseMenuScreen.Scroll();
        BaseMenuScreen.Scroll scroll = this.scroll8;
        Objects.requireNonNull(scroll);
        Runnable task = resolveRunnable204(scroll);
        this.menuTextField18 = new MenuTextField("Поиск версии", 32, task);
        List list = this.entries16;
        MenuTextField menuTextField = this.menuTextField18;
        list.add(menuTextField);
        String str = ClientSupport17.targetName();

        for (Object obj : this.entries57) {
            ClientSupportVersion obj2 = (ClientSupportVersion)obj;
            if (((String)ClientSupportVersion.nameImpl(obj2)).equals(str)) {
                this.version1 = obj2;
            }
        }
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
        String str = ClientSupport17.targetName();
        boolean flag = ClientSupport17.autoDetect();
        boolean empty = ((ProtocolVersionScreen)instance).entries57.isEmpty();
        String str2;
        if (empty) {
            str2 = "ViaFabricPlus не установлен";
        } else {
            str2 = "Версия протокола для серверов";
        }

        ((ProtocolVersionScreen)instance).window((GuiGraphicsExtractor)obj, "ViaFabricPlus", str2, f);
        float f2 = 205.0F;
        float f3 = 1556.0F;
        float f4 = wbuttonWidth("check", "Применить");
        String str3 = "apply";
        float f5 = f3 - f4;
        float f6 = 0.0F;
        float f7 = 34.0F;
        String str4 = "check";
        String str5 = "Применить";
        byte b = 1;
        boolean flag2;
        if (((ProtocolVersionScreen)instance).version1 != null && !((String)ClientSupportVersion.nameImpl(((ProtocolVersionScreen)instance).version1)).equals(str)) {
            flag2 = true;
        } else {
            flag2 = false;
        }

        Runnable obj2 = resolveRunnable99((ProtocolVersionScreen)instance);
        ((ProtocolVersionScreen)instance).wbutton((GuiGraphicsExtractor)obj, str3, f5, f2, f6, f7, str4, str5, b, flag2, f, obj2);
        float f8 = wbuttonWidth("refresh", "Авто");
        float f9 = f3 - f4 - 8.0F - f8;
        Runnable task = resolveRunnable16();
        ((ProtocolVersionScreen)instance).wbutton((GuiGraphicsExtractor)obj, "auto", f9, f2, 0.0F, 34.0F, "refresh", "Авто", 0, true, f, task);
        MenuTextField menuTextField = ((ProtocolVersionScreen)instance).menuTextField18;
        float f10 = f3 - f4 - 8.0F - f8 - 8.0F - 220.0F;
        float f11 = f2 + 1.0F;
        ((ProtocolVersionScreen)instance).wfield((GuiGraphicsExtractor)obj, menuTextField, "search", f10, f11, 220.0F, 32.0F, f, l);
        execStep182(instance, obj, flag, f);
        execStep555(instance, obj, str, flag, f);
        execStep13(instance, obj, str, flag, f);
        }

    @Override
    protected boolean scrolled(float f, float f2, double d) {
        Object instance = this;
        if (!MenuTheme.inside(f, f2, 360.0F, 368.0F, 840.0F, 504.0F)) {
            return false;
        }

        BaseMenuScreen.Scroll obj = ((ProtocolVersionScreen)instance).scroll8;
        float f3 = obj.ratio143;
        float f4 = (float)d * 62.0F;
        float f5 = f3 - f4;
        obj.ratio143 = f5;
        return true;
        }

    private static void lmb_drawDetails_1() {
        ClientSupport17.setAutoDetect(true);
        }

    private void lmb_drawDetails_0() {
        Object obj = this;
        ClientSupportVersion version = ((ProtocolVersionScreen)obj).version1;
        execStep132(obj, version);
        }

    private void lmb_drawGrid_1(ClientSupportVersion var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ((ProtocolVersionScreen)obj).version1 = (ClientSupportVersion)obj2;
        execStep132(obj, obj2);
        }

    private void lmb_drawGrid_0(ClientSupportVersion var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ((ProtocolVersionScreen)obj).version1 = (ClientSupportVersion)obj2;
        }

    private static void lmb_drawAuto_0(boolean flag) {
        boolean obj = flag;
        boolean flag2 = !obj;
        ClientSupport17.setAutoDetect(flag2);
        }

    private static void lmb_drawPanel_1() {
        ClientSupport17.setAutoDetect(true);
        }

    private void lmb_drawPanel_0() {
        Object obj = this;
        ClientSupportVersion version = ((ProtocolVersionScreen)obj).version1;
        execStep132(obj, version);
        }

    private static Runnable resolveRunnable204(BaseMenuScreen.Scroll scroll) {
        return makeReturn609(scroll);
    }

    private static Runnable resolveRunnable99(ProtocolVersionScreen protocolVersionScreen) {
        return makeReturn611(protocolVersionScreen);
    }

    private static Runnable resolveRunnable16() {
        return ((Runnable)(() -> { ProtocolVersionScreen.writeValue29(); }));
    }

    private static Runnable resolveRunnable146(boolean flag) {
        return makeReturn612(flag);
    }

    private static Runnable resolveRunnable12(ProtocolVersionScreen protocolVersionScreen, ClientSupportVersion version) {
        return makeReturn613(protocolVersionScreen, version);
    }

    private static Runnable resolveRunnable92(ProtocolVersionScreen protocolVersionScreen, ClientSupportVersion version) {
        return makeReturn614(protocolVersionScreen, version);
    }

    private static Runnable resolveRunnable227(ProtocolVersionScreen protocolVersionScreen) {
        return makeReturn615(protocolVersionScreen);
    }

    private static Runnable resolveRunnable158() {
        return ((Runnable)(() -> { ProtocolVersionScreen.writeValue34(); }));
    }

    public void execStep947() {
        super.added();
    }

    public static void execStep394(Object obj) {
        ((ProtocolVersionScreen)obj).execStep947();
    }

    public boolean evalCheck413() {
        return super.capturesInput();
    }

    public static boolean evalCheck32(Object obj) {
        return ((ProtocolVersionScreen)obj).evalCheck413();
    }

    public boolean evalCheck414(CharacterEvent characterEvent) {
        return super.charTyped(characterEvent);
    }

    public static boolean evalCheck18(Object obj, Object obj2) {
        return ((ProtocolVersionScreen)obj).evalCheck414((CharacterEvent)obj2);
    }

    public void execStep948(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractBackground(graphics, i, i2, f);
    }

    public static void execStep425(Object obj, Object obj2, int i, int i2, float f) {
        ((ProtocolVersionScreen)obj).execStep948((GuiGraphicsExtractor)obj2, i, i2, f);
    }

    public void execStep949(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractRenderState(graphics, i, i2, f);
    }

    public static void execStep12(Object obj, Object obj2, int i, int i2, float f) {
        ((ProtocolVersionScreen)obj).execStep949((GuiGraphicsExtractor)obj2, i, i2, f);
    }

    public boolean evalCheck416() {
        return super.isInputCaptured();
    }

    public static boolean evalCheck292(Object obj) {
        return ((ProtocolVersionScreen)obj).evalCheck416();
    }

    public boolean evalCheck417() {
        return super.isPauseScreen();
    }

    public static boolean evalCheck217(Object obj) {
        return ((ProtocolVersionScreen)obj).evalCheck417();
    }

    public boolean evalCheck418(KeyEvent keyEvent) {
        return super.keyPressed(keyEvent);
    }

    public static boolean evalCheck46(Object obj, Object obj2) {
        return ((ProtocolVersionScreen)obj).evalCheck418((KeyEvent)obj2);
    }

    public boolean evalCheck419(MouseButtonEvent mouseButtonEvent, boolean flag) {
        return super.mouseClicked(mouseButtonEvent, flag);
    }

    public static boolean evalCheck333(Object obj, Object obj2, boolean flag) {
        return ((ProtocolVersionScreen)obj).evalCheck419((MouseButtonEvent)obj2, flag);
    }

    public boolean evalCheck420(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        return super.mouseDragged(mouseButtonEvent, d, d2);
    }

    public static boolean evalCheck320(Object obj, Object obj2, double d, double d2) {
        return ((ProtocolVersionScreen)obj).evalCheck420((MouseButtonEvent)obj2, d, d2);
    }

    public boolean evalCheck421(MouseButtonEvent mouseButtonEvent) {
        return super.mouseReleased(mouseButtonEvent);
    }

    public static boolean evalCheck162(Object obj, Object obj2) {
        return ((ProtocolVersionScreen)obj).evalCheck421((MouseButtonEvent)obj2);
    }

    public boolean evalCheck422(double d, double d2, double d3, double d4) {
        return super.mouseScrolled(d, d2, d3, d4);
    }

    public static boolean evalCheck261(Object obj, double d, double d2, double d3, double d4) {
        return ((ProtocolVersionScreen)obj).evalCheck422(d, d2, d3, d4);
    }

    public void execStep950() {
        super.onClose();
    }

    public static void execStep221(Object obj) {
        ((ProtocolVersionScreen)obj).execStep950();
    }

    public void execStep952() {
        super.removed();
    }

    public static void execStep520(Object obj) {
        ((ProtocolVersionScreen)obj).execStep952();
    }

    public boolean evalCheck423() {
        return super.shouldCloseOnEsc();
    }

    public static boolean evalCheck340(Object obj) {
        return ((ProtocolVersionScreen)obj).evalCheck423();
    }

    public static void execStep13(Object obj, Object obj2, Object obj3, boolean flag, float f) {
        boolean obj4 = flag;
        GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
        int i = UiDrawing.line();
        guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, 1220.0F, 260.0F, 1.0F, 635.0F, 0.0F, i);
        float f2 = 1245.0F;
        float f3 = 310.0F;
        float f4 = 284.0F;
        ClientSupportVersion version = ((ProtocolVersionScreen)obj).version1;
        FontRenderer.Face face = UiDrawing.face20;
        String str;
        if (((ProtocolVersionScreen)obj).version1 != null && !((String)ClientSupportVersion.nameImpl(((ProtocolVersionScreen)obj).version1)).equals(obj3)) {
            str = "ВЫБРАНА · НЕ ПРИМЕНЕНА";
        } else if (obj4) {
            str = "СЕЙЧАС · АВТО";
        } else {
            str = "ВЫБРАННАЯ ВЕРСИЯ";
        }

        float obj5 = f4 + 6.0F;
        i = MenuTheme.mute();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, str, f2, obj5, 10.0F, i);
        float f5 = f4 + 22.0F;
        Object obj6;
        if (version != null) {
            obj6 = ClientSupportVersion.nameImpl(version);
        } else if (obj4) {
            obj6 = "Авто";
        } else if (((String)obj3).isEmpty()) {
            obj6 = "—";
        } else {
            obj6 = obj3;
        }

        FontRenderer.Face obj7 = UiDrawing.face20;
        float f6 = f5 + 20.0F;
        int i2 = UiDrawing.computeIndex47();
        float f7 = UiDrawing.measure11((GuiGraphicsExtractor)obj2, "via.name", obj7, (String)obj6, f2, f6, 34.0F, i2);
        Object obj8;
        if (version == null) {
            obj8 = "";
        } else if (((String)ClientSupportVersion.groupImpl(version)).equals("Release")) {
            obj8 = "Java";
        } else {
            obj8 = ClientSupportVersion.groupImpl(version);
        }

        if (!((String)obj8).isEmpty()) {
            float obj9 = f2 + f7 + 10.0F;
            float f8 = f5 + 21.0F;
            int i3 = UiDrawing.computeIndex47();
            wchip((GuiGraphicsExtractor)obj2, (String)obj8, obj9, f8, i3);
        }

        float obj10 = f5 + 46.0F;
        int i4;
        if (version == null) {
            i4 = -1;
        } else {
            i4 = ClientSupport17.protocol(ClientSupportVersion.handleImpl(version));
        }

        FontRenderer.Face obj11 = UiDrawing.face15;
        String str2;
        if (i4 >= 0) {
            str2 = ("протокол " + i4);
        } else if (obj4) {
            str2 = "определяется при входе на сервер";
        } else {
            str2 = "";
        }

        float obj12 = obj10 + 6.0F;
        int i5 = MenuTheme.sub();
        UiDrawing.measure11((GuiGraphicsExtractor)obj2, "via.proto", obj11, str2, f2, obj12, 12.0F, i5);
        float f9 = obj10 + 28.0F;
        boolean flag2;
        boolean flag3;
        if (((ProtocolVersionScreen)obj).version1 != null && (obj4 || !((String)ClientSupportVersion.nameImpl(((ProtocolVersionScreen)obj).version1)).equals(obj3))) {
            flag2 = true;
            flag3 = true;
        } else {
            flag2 = false;
            flag3 = false;
        }

        String obj13;
        if (flag3) {
            Object nameResult = ClientSupportVersion.nameImpl(((ProtocolVersionScreen)obj).version1);
            obj13 = ("Применить " + nameResult);
        } else {
            obj13 = "Применено";
        }

        Runnable obj14 = resolveRunnable227((ProtocolVersionScreen)obj);
        ((ProtocolVersionScreen)obj).wbutton((GuiGraphicsExtractor)obj2, "via.apply", f2, f9, f3, 40.0F, "play", obj13, 1, flag2, f, obj14);
        float f10 = f9 + 48.0F;
        boolean flag4 = !obj4;
        Runnable task = resolveRunnable158();
        ((ProtocolVersionScreen)obj)
            .wbutton((GuiGraphicsExtractor)obj2, "via.auto", f2, f10, f3, 38.0F, "refresh", "Вернуть авто", 0, flag4, f, task);
    }

    public static void execStep132(Object obj, Object obj2) {
        if (obj2 != null) {
            ClientSupport17.setAutoDetect(false);
            ClientSupport17.setTarget((ClientSupportVersion)obj2);
        }
    }

    public static void execStep182(Object obj, Object obj2, boolean flag, float f) {
        boolean obj3 = flag;
        float f2 = ((ProtocolVersionScreen)obj).hover("autoCard", 364.0F, 284.0F, 832.0F, 70.0F, f);
        float f3;
        if (obj3) {
            f3 = 1.0F;
        } else {
            f3 = 0.0F;
        }

        float obj4 = ((ProtocolVersionScreen)obj).animate("autoOn", f3, f, 14.0F);
        GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
        float f4 = 0.03F * f2;
        float f5 = 0.06F + f4;
        float f6 = 0.04F * obj4;
        int i = tint(f5 + f6);
        guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, 364.0F, 284.0F, 832.0F, 70.0F, 12.0F, i);
        GuiShapeRenderer guiShapeRenderer2 = guiShapeRenderer16;
        int i2 = UiDrawing.line();
        int i3 = tint(0.55F);
        int i4 = UiDrawing.mix(i2, i3, obj4);
        guiShapeRenderer2.outline((GuiGraphicsExtractor)obj2, 364.0F, 284.0F, 832.0F, 70.0F, 12.0F, i4, 1.0F);
        GuiShapeRenderer guiShapeRenderer3 = guiShapeRenderer16;
        float f7 = 296.0F;
        int i5 = tint(0.08F);
        guiShapeRenderer3.render191((GuiGraphicsExtractor)obj2, 377.0F, f7, 46.0F, 46.0F, 10.0F, i5);
        float f8 = 319.0F;
        int i6 = MenuTheme.sub();
        UiDrawing.render37((GuiGraphicsExtractor)obj2, "refresh", 400.0F, f8, 18.0F, i6);
        FontRenderer.Face face = UiDrawing.face16;
        float f9 = 310.0F;
        int i7 = UiDrawing.computeIndex47();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, "Авто — по серверу", 435.0F, f9, 14.0F, i7);
        FontRenderer.Face face2 = UiDrawing.face15;
        float f10 = 329.0F;
        int i8 = MenuTheme.sub();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face2, "Veylance сам выбирает версию по ответу сервера при подключении", 435.0F, f10, 12.0F, i8);
        float f11 = 309.0F;
        UiDrawing.toggle((GuiGraphicsExtractor)obj2, 1142.0F, f11, 38.0F, 20.0F, obj4, f2);
        Runnable task = resolveRunnable146(flag);
        ((ProtocolVersionScreen)obj).clickable(364.0F, 284.0F, 832.0F, 70.0F, task, (Runnable)null);
    }

    public static void execStep555(Object obj, Object obj2, Object obj3, boolean flag, float f) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        boolean flag2 = flag;
        float f2 = f;
        String str = ((ProtocolVersionScreen)obj).menuTextField18.label146.strip();
        Locale root = Locale.ROOT;
        String str2 = str.toLowerCase(root);
        ArrayList list = new ArrayList();
        ArrayList list2 = new ArrayList();
        ArrayList list3 = new ArrayList();
        List list4 = List.of(list, list2, list3);

        for (Object obj7 : ((ProtocolVersionScreen)obj).entries57) {
            ClientSupportVersion obj8 = (ClientSupportVersion)obj7;
            if (!evalCheck109(obj8)) {
                if (!str2.isEmpty()) {
                    Object nameResult3 = ClientSupportVersion.nameImpl(obj8);
                    Locale root3 = Locale.ROOT;
                    if (!((String)nameResult3).toLowerCase(root3).contains(str2)) {
                        continue;
                    }
                }

                int obj9 = calcNum32(obj8);
                Object obj10 = list4.get(obj9);
                ((List)obj10).add(obj8);
            }
        }

        String[] obj11 = new String[]{"НОВЫЕ", "ПОПУЛЯРНЫЕ НА СЕРВЕРАХ", "СТАРЫЕ"};
        ScreenRectangle screenRectangle = guiShapeRenderer16.resolveScreenRectangle2();
        guiShapeRenderer16.render185((GuiGraphicsExtractor)obj2, 360.0F, 368.0F, 840.0F, 504.0F);
        ((ProtocolVersionScreen)obj).scroll8.animate(f);
        float f3 = ((ProtocolVersionScreen)obj).scroll8.ratio142;
        float f4 = 368.0F - f3;
        float f5 = ((ProtocolVersionScreen)obj).ratio144;
        float f6 = ((ProtocolVersionScreen)obj).ratio145;
        boolean flag3 = MenuTheme.inside(f5, f6, 360.0F, 368.0F, 840.0F, 504.0F);
        int i = 0;

        while (true) {
            int obj12 = list4.size();
            if (i >= obj12) {
                guiShapeRenderer16.draw40(screenRectangle);
                float f26 = ((ProtocolVersionScreen)obj4).scroll8.ratio142;
                float f27 = f4 + f26 - 368.0F;
                ((ProtocolVersionScreen)obj4).scroll8.clamp(f27, 504.0F);
                BaseMenuScreen.Scroll scroll = ((ProtocolVersionScreen)obj4).scroll8;
                ((ProtocolVersionScreen)obj4).scrollbar((GuiGraphicsExtractor)obj5, 1206.0F, 368.0F, 504.0F, f27, scroll);
                return;
            }

            Object obj13 = list4.get(i);
            List list5 = (List)obj13;
            if (!list5.isEmpty()) {
                FontRenderer.Face obj14 = UiDrawing.face20;
                Object obj15 = obj11[i];
                float f7 = f4 + 6.0F;
                int i2 = MenuTheme.mute();
                UiDrawing.text((GuiGraphicsExtractor)obj5, obj14, (String)obj15, 364.0F, f7, 10.0F, i2);
                float f8 = f4 + 22.0F;
                int i3 = 0;

                while (true) {
                    int obj16 = list5.size();
                    if (i3 >= obj16) {
                        float obj26 = (list5.size() + 8 - 1) / 8 * 62.0F + 8.0F;
                        f4 = f8 + obj26;
                        break;
                    }

                    Object obj17 = list5.get(i3);
                    ClientSupportVersion version = (ClientSupportVersion)obj17;
                    float f9 = i3 % 8 * 105.0F;
                    float f10 = 364.0F + f9;
                    float f11 = i3 / 8 * 62.0F;
                    float f12 = f8 + f11;
                    float f13 = f12 + 54.0F;
                    int i4 = f13 != 368.0F ? (!Float.isNaN(f13) && !Float.isNaN(368.0F) ? Float.compare(f13, 368.0F) : 1) : 0;
                    if (i4 >= 0) {
                        int obj18 = f12 != 872.0F ? (!Float.isNaN(f12) && !Float.isNaN(872.0F) ? Float.compare(f12, 872.0F) : -1) : 0;
                        if (obj18 <= 0) {
                            boolean obj19;
                            if (!flag2 && ((String)ClientSupportVersion.nameImpl(version)).equals(obj6)) {
                                obj19 = true;
                            } else {
                                obj19 = false;
                            }

                            ClientSupportVersion obj20 = ((ProtocolVersionScreen)obj4).version1;
                            boolean flag4 = obj20 == version;
                            Object nameResult = ClientSupportVersion.nameImpl(version);
                            String str3 = ("v." + nameResult);
                            float f14;
                            if (flag3) {
                                f14 = ((ProtocolVersionScreen)obj4).hover(str3, f10, f12, 97.0F, 54.0F, f2);
                            } else {
                                f14 = 0.0F;
                            }

                            String obj21 = (str3 + ".on");
                            float f15;
                            if (obj19) {
                                f15 = 1.0F;
                            } else {
                                f15 = 0.0F;
                            }

                            float obj22 = ((ProtocolVersionScreen)obj4).animate(obj21, f15, f2, 14.0F);
                            String str4 = (str3 + ".pick");
                            float f16;
                            if (flag4) {
                                f16 = 1.0F;
                            } else {
                                f16 = 0.0F;
                            }

                            float obj23 = ((ProtocolVersionScreen)obj4).animate(str4, f16, f2, 14.0F);
                            GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
                            float f17 = 0.04F * f14;
                            int i5 = tint(0.06F + f17);
                            int i6 = UiDrawing.accent();
                            int i7 = UiDrawing.mix(i5, i6, obj22);
                            guiShapeRenderer.render191((GuiGraphicsExtractor)obj5, f10, f12, 97.0F, 54.0F, 10.0F, i7);
                            GuiShapeRenderer guiShapeRenderer2 = guiShapeRenderer16;
                            int i8 = UiDrawing.line();
                            int i9 = tint(0.6F);
                            float f18 = 1.0F - obj22;
                            float f19 = Math.max(obj23 * f18, 0.0F);
                            int i10 = UiDrawing.mix(i8, i9, f19);
                            float f20 = 1.0F + obj23;
                            guiShapeRenderer2.outline((GuiGraphicsExtractor)obj5, f10, f12, 97.0F, 54.0F, 10.0F, i10, f20);
                            int i11 = UiDrawing.computeIndex47();
                            int i12 = UiDrawing.computeIndex36();
                            int i13 = UiDrawing.mix(i11, i12, obj22);
                            FontRenderer.Face face = UiDrawing.face20;
                            FontRenderer.Face face2 = UiDrawing.face20;
                            Object nameResult2 = ClientSupportVersion.nameImpl(version);
                            String str5 = UiDrawing.resolveLabel5(face2, (String)nameResult2, 13.0F, 77.0F);
                            float f21 = f10 + 12.0F;
                            float f22 = f12 + 20.0F;
                            UiDrawing.text((GuiGraphicsExtractor)obj5, face, str5, f21, f22, 13.0F, i13);
                            int i14 = ClientSupport17.protocol(ClientSupportVersion.handleImpl(version));
                            boolean flag5 = ((String)ClientSupportVersion.groupImpl(version)).equals("Release");
                            String str6;
                            if (flag5) {
                                if (i14 >= 0) {
                                    str6 = String.valueOf(i14);
                                } else {
                                    str6 = "";
                                }
                            } else {
                                Object groupResult = ClientSupportVersion.groupImpl(version);
                                Locale root2 = Locale.ROOT;
                                str6 = ((String)groupResult).toLowerCase(root2);
                            }

                            FontRenderer.Face obj24 = UiDrawing.face15;
                            float f23 = f10 + 12.0F;
                            float f24 = f12 + 38.0F;
                            int i15 = MenuTheme.mute();
                            int i16 = UiDrawing.computeIndex36();
                            float f25 = obj22 * 0.7F;
                            int i17 = UiDrawing.mix(i15, i16, f25);
                            UiDrawing.text((GuiGraphicsExtractor)obj5, obj24, str6, f23, f24, 10.5F, i17);
                            if (flag3) {
                                Runnable obj25 = resolveRunnable12((ProtocolVersionScreen)obj4, version);
                                Runnable task = resolveRunnable92((ProtocolVersionScreen)obj4, version);
                                ((ProtocolVersionScreen)obj4).clickable(f10, f12, 97.0F, 54.0F, obj25, task);
                            }
                        }
                    }

                    i3++;
                }
            }

            i++;
        }
    }

    public static int calcNum32(Object obj) {
        Object nameResult = ClientSupportVersion.nameImpl(obj);
        if (!((String)nameResult).isEmpty() && Character.isDigit(((String)nameResult).charAt(0)) && !((String)nameResult).startsWith("1.")) {
            return 0;
        } else {
            int obj2 = calcNum66(nameResult);
            if (obj2 >= 19) {
                return 0;
            } else {
                return obj2 < 12 && obj2 != 8 ? 2 : 1;
            }
        }
    }

    public static boolean evalCheck109(Object obj) {
        Object nameResult = ClientSupportVersion.nameImpl(obj);
        Locale root = Locale.ROOT;
        return ((String)nameResult).toLowerCase(root).contains("auto");
    }

    public static int calcNum66(Object obj) {
        Object obj2 = obj;
        if (!((String)obj).startsWith("1.")) {
            return -1;
        }

        int obj3 = 2;

        while (true) {
            int obj4 = ((String)obj2).length();
            if (obj3 >= obj4 || !Character.isDigit(((String)obj2).charAt(obj3))) {
                try {
                    return Integer.parseInt(((String)obj2).substring(2, obj3));
                } catch (NumberFormatException failure) {
                    return -1;
                }
            }

            obj3++;
        }

    }

    public static Runnable makeReturn609(BaseMenuScreen.Scroll scroll) {
        return () -> { scroll.reset(); };
    }

    public static Runnable makeReturn611(ProtocolVersionScreen protocolVersionScreen) {
        return () -> { ProtocolVersionScreen.writeValue28(protocolVersionScreen); };
    }

    public static Runnable makeReturn612(boolean flag) {
        return () -> { ProtocolVersionScreen.writeValue30(flag); };
    }

    public static Runnable makeReturn613(ProtocolVersionScreen protocolVersionScreen, ClientSupportVersion version) {
        return () -> { ProtocolVersionScreen.writeValue31(protocolVersionScreen, version); };
    }

    public static Runnable makeReturn614(ProtocolVersionScreen protocolVersionScreen, ClientSupportVersion version) {
        return () -> { ProtocolVersionScreen.writeValue32(protocolVersionScreen, version); };
    }

    public static Runnable makeReturn615(ProtocolVersionScreen protocolVersionScreen) {
        return () -> { ProtocolVersionScreen.writeValue33(protocolVersionScreen); };
    }

    public static void writeValue28(ProtocolVersionScreen protocolVersionScreen) {
        protocolVersionScreen.lmb_drawPanel_0();
    }

    public static void writeValue29() {
        lmb_drawPanel_1();
    }

    public static void writeValue30(boolean flag) {
        lmb_drawAuto_0(flag);
    }

    public static void writeValue31(ProtocolVersionScreen protocolVersionScreen, ClientSupportVersion version) {
        protocolVersionScreen.lmb_drawGrid_0(version);
    }

    public static void writeValue32(ProtocolVersionScreen protocolVersionScreen, ClientSupportVersion version) {
        protocolVersionScreen.lmb_drawGrid_1(version);
    }

    public static void writeValue33(ProtocolVersionScreen protocolVersionScreen) {
        protocolVersionScreen.lmb_drawDetails_0();
    }

    public static void writeValue34() {
        lmb_drawDetails_1();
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

}
