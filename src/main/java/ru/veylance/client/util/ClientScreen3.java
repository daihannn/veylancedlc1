package ru.veylance.client.util;
import ru.veylance.client.gui.BaseMenuScreen;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.gui.IconRenderer;
import ru.veylance.client.gui.MenuTheme;

import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class ClientScreen3 extends BaseMenuScreen {
    private static final float ratio672 = 560.0F;
    private static final float ratio673 = 300.0F;
    private static final float ratio674 = 680.0F;
    private static final float ratio675 = 390.0F;
    private static final float ratio676 = 32.0F;
    private static final float ratio677 = 560.0F;
    private static final float ratio678 = 230.0F;
    private static final float ratio679 = 48.0F;
    private static final float ratio680 = 610.0F;
    private float ratio681;

    public ClientScreen3(Screen screen) {
        super(Component.literal("ViaFabricPlus"), screen);
        ClientSupport7.start();
    }

    @Override
    protected void drawPanel(GuiGraphicsExtractor var1_arg, float f, long l) {
        Object instance = this;
        Object obj = var1_arg;
        ((ClientScreen3)instance).panel((GuiGraphicsExtractor)obj, 680.0F, 390.0F, 560.0F, 300.0F);
        ((ClientScreen3)instance).title((GuiGraphicsExtractor)obj, "ViaFabricPlus", (String)null, 712.0F, 1208.0F, 448.0F);
        Object obj2 = ClientSupport7.state144;
        int[] caseByInstallState = ViaFabricInstallStateSwitch.CASE_BY_INSTALL_STATE;
        int i = ((ClientKindState)obj2).ordinal();
        int i2 = caseByInstallState[i];

        String str = switch (i2) {
            case 1 -> "Установлен. Перезапустите игру, чтобы он заработал.";
            case 2 -> {
                Object obj3 = ClientSupport7.state145;
                yield ("Не удалось скачать: " + obj3);
            }
            default -> "Нужен для игры на серверах любых версий. Скачиваем…";
        };
        ClientKindState failed = ClientKindState.FAILED;
        int i3;
        if (obj2 == failed) {
            i3 = -1546916;
        } else {
            i3 = -7432797;
        }

        MenuTheme.text((GuiGraphicsExtractor)obj, str, 712.0F, 490.0F, 14.0F, i3);
        if (!((String)ClientSupport7.state146).isEmpty()) {
            Object obj4 = ClientSupport7.state146;
            MenuTheme.text((GuiGraphicsExtractor)obj, (String)obj4, 712.0F, 516.0F, 12.0F, -10590861);
        }

        label81: {
            float obj5 = ((ClientScreen3)instance).ratio681;
            float f2 = ClientSupport7.ratio671;
            float f3 = MenuTheme.approach(obj5, f2, f, 10.0F);
            ((ClientScreen3)instance).ratio681 = f3;
            guiShapeRenderer16.render191((GuiGraphicsExtractor)obj, 712.0F, 560.0F, 496.0F, 6.0F, 3.0F, 536870911);
            ClientKindState downloading = ClientKindState.DOWNLOADING;
            if (obj2 == downloading) {
                float obj6 = ClientSupport7.ratio671;
                int i4 = obj6 != 0.0F ? (!Float.isNaN(obj6) && !Float.isNaN(0.0F) ? Float.compare(obj6, 0.0F) : 1) : 0;
                if (i4 <= 0) {
                    float obj7 = (float)l / 1.0E9F * 0.8F % 1.0F;
                    float f4 = 124.0F;
                    float f5 = 496.0F + f4;
                    float f6 = obj7 * f5 - f4;
                    float f7 = Math.max(0.0F, f6);
                    float f8 = 496.0F + f4;
                    float f9 = obj7 * f8;
                    float f10 = Math.min(496.0F, f9);
                    int i5 = f10 != f7 ? (!Float.isNaN(f10) && !Float.isNaN(f7) ? Float.compare(f10, f7) : -1) : 0;
                    if (i5 > 0) {
                        GuiShapeRenderer obj8 = guiShapeRenderer16;
                        float f11 = 712.0F + f7;
                        float f12 = f10 - f7;
                        int i6 = MenuTheme.accent();
                        obj8.render191((GuiGraphicsExtractor)obj, f11, 560.0F, f12, 6.0F, 3.0F, i6);
                    }
                    break label81;
                }
            }

            GuiShapeRenderer obj9 = guiShapeRenderer16;
            float f13 = ((ClientScreen3)instance).ratio681;
            float f14 = 496.0F * f13;
            float f15 = Math.max(6.0F, f14);
            ClientKindState failed2 = ClientKindState.FAILED;
            int i7;
            if (obj2 == failed2) {
                i7 = -1546916;
            } else {
                i7 = MenuTheme.accent();
            }

            obj9.render191((GuiGraphicsExtractor)obj, 712.0F, 560.0F, f15, 6.0F, 3.0F, i7);
        }

        ClientKindState downloading2 = ClientKindState.DOWNLOADING;
        if (obj2 == downloading2) {
            int obj10 = MenuTheme.accent();
            spinner((GuiGraphicsExtractor)obj, 1196.0F, 440.0F, 10.0F, obj10, l);
        }

        ClientKindState done = ClientKindState.DONE;
        boolean flag;
        boolean flag2;
        if (obj2 == done) {
            flag = true;
            flag2 = true;
        } else {
            flag = false;
            flag2 = false;
        }

        float obj11 = 978.0F;
        String str2;
        if (flag2) {
            str2 = "Закрыть игру";
        } else {
            str2 = "Выйти";
        }

        IconRenderer.Set client = IconRenderer.Set.CLIENT;
        Minecraft minecraft = ((ClientScreen3)instance).minecraft;
        Objects.requireNonNull(minecraft);
        Runnable task = resolveRunnable127(minecraft);
        ((ClientScreen3)instance).button((GuiGraphicsExtractor)obj, "quit", obj11, 610.0F, 230.0F, 48.0F, str2, client, 0, flag, true, f, task);
        ClientKindState failed3 = ClientKindState.FAILED;
        if (obj2 == failed3) {
            float obj12 = 736.0F;
            Runnable task2 = resolveRunnable123();
            ((ClientScreen3)instance)
                .button((GuiGraphicsExtractor)obj, "retry", obj12, 610.0F, 230.0F, 48.0F, "Повторить", (IconRenderer.Set)null, 0, true, true, f, task2);
        }
        }

    public static boolean check41() {
        return ClientSupport7.needed();
        }

    @Override
    public void onClose() {
        onCloseImpl(this);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        Object instance = this;
        return false;
        }

    private static Runnable resolveRunnable127(Minecraft mc) {
        return makeReturn469(mc);
    }

    private static Runnable resolveRunnable123() {
        return ((Runnable)(() -> { ClientSupport7.start(); }));
    }

    public void execStep964() {
        super.added();
    }

    public static void execStep899(Object obj) {
        ((ClientScreen3)obj).execStep964();
    }

    public boolean evalCheck447() {
        return super.capturesInput();
    }

    public static boolean evalCheck264(Object obj) {
        return ((ClientScreen3)obj).evalCheck447();
    }

    public boolean evalCheck448(CharacterEvent characterEvent) {
        return super.charTyped(characterEvent);
    }

    public static boolean evalCheck17(Object obj, Object obj2) {
        return ((ClientScreen3)obj).evalCheck448((CharacterEvent)obj2);
    }

    public void execStep965(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractBackground(graphics, i, i2, f);
    }

    public static void execStep316(Object obj, Object obj2, int i, int i2, float f) {
        ((ClientScreen3)obj).execStep965((GuiGraphicsExtractor)obj2, i, i2, f);
    }

    public void execStep966(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractRenderState(graphics, i, i2, f);
    }

    public static void execStep611(Object obj, Object obj2, int i, int i2, float f) {
        ((ClientScreen3)obj).execStep966((GuiGraphicsExtractor)obj2, i, i2, f);
    }

    public boolean evalCheck450() {
        return super.isInputCaptured();
    }

    public static boolean evalCheck293(Object obj) {
        return ((ClientScreen3)obj).evalCheck450();
    }

    public boolean evalCheck451() {
        return super.isPauseScreen();
    }

    public static boolean evalCheck90(Object obj) {
        return ((ClientScreen3)obj).evalCheck451();
    }

    public boolean evalCheck452(KeyEvent keyEvent) {
        return super.keyPressed(keyEvent);
    }

    public static boolean evalCheck99(Object obj, Object obj2) {
        return ((ClientScreen3)obj).evalCheck452((KeyEvent)obj2);
    }

    public boolean evalCheck453(MouseButtonEvent mouseButtonEvent, boolean flag) {
        return super.mouseClicked(mouseButtonEvent, flag);
    }

    public static boolean evalCheck380(Object obj, Object obj2, boolean flag) {
        return ((ClientScreen3)obj).evalCheck453((MouseButtonEvent)obj2, flag);
    }

    public boolean evalCheck454(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        return super.mouseDragged(mouseButtonEvent, d, d2);
    }

    public static boolean evalCheck187(Object obj, Object obj2, double d, double d2) {
        return ((ClientScreen3)obj).evalCheck454((MouseButtonEvent)obj2, d, d2);
    }

    public boolean evalCheck455(MouseButtonEvent mouseButtonEvent) {
        return super.mouseReleased(mouseButtonEvent);
    }

    public static boolean evalCheck107(Object obj, Object obj2) {
        return ((ClientScreen3)obj).evalCheck455((MouseButtonEvent)obj2);
    }

    public boolean evalCheck456(double d, double d2, double d3, double d4) {
        return super.mouseScrolled(d, d2, d3, d4);
    }

    public static boolean evalCheck164(Object obj, double d, double d2, double d3, double d4) {
        return ((ClientScreen3)obj).evalCheck456(d, d2, d3, d4);
    }

    public static void onCloseImpl(Object instance) {
    }

    public void execStep967() {
        super.removed();
    }

    public static void execStep601(Object obj) {
        ((ClientScreen3)obj).execStep967();
    }

    public static Runnable makeReturn469(Minecraft mc) {
        return () -> { mc.stop(); };
    }

    @Override
    public boolean isPauseScreen() {
        return super.isPauseScreen();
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
