package ru.veylance.client.hud;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.util.ThemeManager;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ChatScreen;
import org.lwjgl.sdl.SDLMouse;
import ru.veylance.client.util.RecordSupport;

public final class HudEditorControls {
    private static final GuiShapeRenderer guiShapeRenderer25;
    private static final float ratio862 = 1.0F;
    private static final float ratio863 = 236.0F;
    private static final float ratio864 = 6.0F;
    private static final float ratio865 = 28.0F;
    private static final float ratio866 = 24.0F;
    private static final float ratio867 = 6.0F;
    private static final int count404 = -16052972;
    private static final int count405 = -1748141;
    private static final float ratio868 = 14.0F;
    private static final float ratio869 = 204.0F;
    private final HudDragController hudDragController1;
    private final List entries61 = new ArrayList();
    private final List entries62 = new ArrayList();
    private final Map table57 = new HashMap();
    private HudSettings.Widget widget1;
    private HudSettings.Widget widget3;
    private float ratio870;
    private float ratio871;
    private float ratio872;
    private float ratio873;
    private float ratio874;
    private float ratio875;
    private float ratio876;
    private long stamp123;
    private boolean enabled143;
    private float ratio877;
    private float ratio878;
    private float ratio879;
    private float ratio880;
    private float ratio881;
    private float ratio882;
    private float ratio883;
    private float ratio884 = 44.0F;
    private String label293;
    private float ratio885;
    private float ratio886 = -1.0F;
    private float ratio887 = -1.0F;
    private String label294;
    private HudSettings.Widget widget4;
    private float ratio888;
    private float ratio889;
    private float ratio890;
    private boolean enabled144;
    private HudSettings.Widget widget5;
    private float ratio891;
    private HudSettings.Widget widget6;
    private int count406 = -1;
    private float ratio892;
    private float ratio893;
    private float ratio894;
    private float ratio895;
    private float ratio896 = 0.016F;
    private float ratio897;
    private float ratio898 = 1.0F;

    public HudEditorControls(HudDragController hudDragController) {
        this.hudDragController1 = hudDragController;
    }

    private static float compute115(float f) {
        f = Math.max(0.0F, Math.min(1.0F, f));
        return f * f * (3.0F - 2.0F * f);
    }

    private static boolean check59() {
        return (SDLMouse.nSDL_GetMouseState(0L, 0L) & SDLMouse.SDL_BUTTON_LMASK) != 0;
    }

    private int blendColor7() {
        HudSettings.Widget obj = this.widget3;
        if (obj == null) {
            return UiDrawing.accent();
        }

        int obj2 = HudSettings.Style.accentColors[HudSettings.INSTANCE.style(obj).accent];
        return obj2 != 0 ? obj2 : UiDrawing.accent();
    }

    private int computeIndex74(float f) {
        return Math.round(Math.max(0.0F, Math.min(1.0F, f)) * 255.0F) << 24 | this.blendColor7() & 16777215;
    }

    private static boolean check58() {
        return Minecraft.getInstance().gui.screen() instanceof ChatScreen;
    }

    private float compute113(String str, float f, float f2, float f3) {
        float orDefault = (Float)(this.table57.getOrDefault(str, f));
        float f4 = orDefault + (f - orDefault) * (1.0F - (float)Math.exp(-f2 * f3));
        if (Math.abs(f - f4) < 0.001F) {
            f4 = f;
        }

        this.table57.put(str, f4);
        return f4;
    }

    public void step(Minecraft mc, float f) {
        this.ratio896 = f;
        this.ratio897 = this.ratio897 + ((HudSettings.INSTANCE.snapToGrid() ? 1 : 0) - this.ratio897) * (1.0F - (float)Math.exp(-f * 9.0F));
        boolean flag = check58();
        if (!flag) {
            this.widget1 = null;
            this.label293 = null;
            this.label294 = null;
        }

        if (this.widget1 != null && !HudSettings.INSTANCE.active(this.widget1)) {
            this.widget1 = null;
        }

        this.ratio874 = this.ratio874 + ((flag ? 1 : 0) - this.ratio874) * (1.0F - (float)Math.exp(-f * 9.0F));
        this.ratio873 = this.ratio873 + ((this.widget1 != null ? 1 : 0) - this.ratio873) * (1.0F - (float)Math.exp(-f * 12.0F));
        if (this.widget1 != null) {
            this.widget3 = this.widget1;
        }

        if (this.ratio873 < 0.005F && this.widget1 == null) {
            this.widget3 = null;
        }

        this.ratio876 = this.ratio876 + (this.ratio875 - this.ratio876) * (1.0F - (float)Math.exp(-f * 16.0F));
        HudSettings.Widget widget = this.hudDragController1.selected();
        if (widget != null && !HudSettings.INSTANCE.active(widget)) {
            widget = null;
        }

        if (this.widget5 == null || this.ratio891 < 0.02F) {
            this.widget5 = widget;
        }

        float obj = widget != null && widget == this.widget5 ? 1.0F : 0.0F;
        this.ratio891 = this.ratio891 + (obj - this.ratio891) * (1.0F - (float)Math.exp(-f * (obj > this.ratio891 ? 16 : 12)));
        if (this.ratio891 < 0.005F && obj == 0.0F) {
            this.ratio891 = 0.0F;
            this.widget5 = widget;
        }

        float obj2 = HudRenderer.scale(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
        this.ratio886 = (float)mc.mouseHandler.getScaledXPos(mc.getWindow()) / obj2;
        this.ratio887 = (float)mc.mouseHandler.getScaledYPos(mc.getWindow()) / obj2;
        this.process136();
        this.update22(mc);
        this.update23(mc);
        if (this.label293 != null) {
            if (!check59()) {
                this.label293 = null;
                HudSettings.INSTANCE.save();
            } else if (this.widget3 != null) {
                this.process135(this.label293, (this.compute116(this.ratio886) - 14.0F) / 204.0F);
            }
        }
    }

    private void update23(Minecraft mc) {
        if (this.widget1 == null) {
            this.enabled143 = false;
        } else if (this.enabled143) {
            if (!check59()) {
                this.enabled143 = false;
            } else {
                this.ratio870 = this.ratio886 - this.ratio877;
                this.ratio871 = this.ratio887 - this.ratio878;
                this.update21(mc);
                this.ratio879 = this.ratio870 - this.hudDragController1.x(this.widget1);
                this.ratio880 = this.ratio871 - this.hudDragController1.y(this.widget1);
            }
        } else if (this.hudDragController1.isDragging(this.widget1)) {
            this.ratio870 = this.hudDragController1.x(this.widget1) + this.ratio879;
            this.ratio871 = this.hudDragController1.y(this.widget1) + this.ratio880;
            this.update21(mc);
        }
    }

    private void update21(Minecraft mc) {
        float obj = HudRenderer.viewWidth(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
        float f = HudRenderer.viewHeight(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
        this.ratio870 = Math.max(8.0F, Math.min(obj - 236.0F - 8.0F, this.ratio870));
        this.ratio871 = Math.max(8.0F, Math.min(f - this.ratio872 * 1.0F - 8.0F, this.ratio871));
    }

    private float compute116(float f) {
        return (f - this.ratio870) / 1.0F;
    }

    private float compute117(float f) {
        return (f - this.ratio871) / 1.0F;
    }

    private void process135(String str, float f) {
        float obj = Math.max(0.0F, Math.min(1.0F, f));
        HudSettings.Style style2 = HudSettings.INSTANCE.style(this.widget3);
        switch (str) {
            case "blur":
                style2.blur = Math.round(obj * 100.0F);
                break;
            case "opacity":
                style2.opacity = Math.max(10, Math.round(obj * 100.0F));
                break;
            default:
                style2.scale = Math.round((0.5F + obj) * 20.0F) / 20.0F;
        }
    }

    public boolean click(double d, double d2, int i) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && check58()) {
            float obj = HudRenderer.scale(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
            float f = (float)d / obj;
            float f2 = (float)d2 / obj;
            if (this.widget1 != null) {
                float obj2 = this.compute116(f);
                float f3 = this.compute117(f2);
                if (obj2 >= 0.0F && obj2 < 236.0F && f3 >= 0.0F && f3 < this.ratio872) {
                    if (i == 1 && f3 < 35.0F && obj2 < 190.0F) {
                        this.enabled143 = true;
                        this.ratio877 = f - this.ratio870;
                        this.ratio878 = f2 - this.ratio871;
                        return true;
                    }

                    if (i == 0 || i == 1) {
                        for (int i2 = this.entries61.size() - 1; i2 >= 0; i2--) {
                            HudEditorControls.Hit obj6 = (HudEditorControls.Hit)this.entries61.get(i2);
                            if (obj6.contains(obj2, f3)) {
                                if (obj6.id() != null && obj6.id().startsWith("part:")) {
                                    this.label294 = obj6.id().substring(5);
                                    this.enabled144 = false;
                                    this.ratio889 = f3;
                                    this.ratio888 = f3 - obj6.y();
                                } else if (obj6.id() != null) {
                                    this.label293 = obj6.id();
                                    this.process135(this.label293, (obj2 - 14.0F) / 204.0F);
                                } else if (obj6.action() != null) {
                                    obj6.action().run();
                                }
                                break;
                            }
                        }
                    }

                    return true;
                }

                if (i == 1 && this.hudDragController1.at(minecraft, f, f2) == this.widget1) {
                    return false;
                }

                this.widget1 = null;
                if (i == 1) {
                    return true;
                }
            }

            if (i == 1 && this.check57(minecraft, f, f2)) {
                return true;
            }

            if (i == 2) {
                HudSettings.Widget obj4 = this.hudDragController1.at(minecraft, f, f2);
                if (obj4 == null) {
                    return false;
                }

                float obj5 = HudRenderer.INSTANCE.scaleOf(obj4);
                float f4 = HudRenderer.INSTANCE.width(minecraft, obj4);
                float f5 = HudRenderer.INSTANCE.height(minecraft, obj4);
                float f6 = this.hudDragController1.x(obj4) + f4 / 2.0F;
                float f7 = this.hudDragController1.y(obj4) + f5 / 2.0F;
                HudSettings.INSTANCE.style(obj4).scale = 1.0F;
                HudSettings.INSTANCE.move(obj4, f6 - f4 / obj5 / 2.0F, f7 - f5 / obj5 / 2.0F);
                HudSettings.INSTANCE.save();
                this.hudDragController1.select(obj4);
                return true;
            } else {
                if (i == 1 && this.hudDragController1.at(minecraft, f, f2) == null) {
                    this.hudDragController1.select(null);
                }

                if (i == 3) {
                    HudSettings.Widget obj3 = this.hudDragController1.at(minecraft, f, f2);
                    if (obj3 == null) {
                        return false;
                    }

                    this.process134(obj3, f, f2);
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    public boolean scroll(double d, double d2, double d3) {
        if (this.widget1 == null) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        float f = HudRenderer.scale(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
        float f2 = this.compute116((float)d / f);
        float f3 = this.compute117((float)d2 / f);
        return !(f2 < 0.0F) && !(f2 >= 236.0F) && !(f3 < 0.0F) && !(f3 >= this.ratio872);
    }

    private void process134(HudSettings.Widget widget, float f, float f2) {
        Minecraft minecraft = Minecraft.getInstance();
        this.hudDragController1.select(widget);
        if (this.widget1 != widget) {
            this.ratio873 = 0.0F;
            this.stamp123 = System.nanoTime();
        }

        this.widget1 = widget;
        this.ratio872 = height(widget);
        float f3 = HudRenderer.viewWidth(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
        float f4 = HudRenderer.viewHeight(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
        this.ratio870 = f + 12.0F;
        if (this.ratio870 + 236.0F > f3 - 8.0F) {
            this.ratio870 = f - 12.0F - 236.0F;
        }

        this.ratio871 = Math.max(8.0F, Math.min(f2 - 12.0F, f4 - this.ratio872 * 1.0F - 40.0F));
        this.ratio870 = Math.max(8.0F, this.ratio870);
        this.ratio879 = this.ratio870 - this.hudDragController1.x(widget);
        this.ratio880 = this.ratio871 - this.hudDragController1.y(widget);
    }

    public void drawGrid(GuiGraphicsExtractor graphics, float f, float f2) {
        boolean obj = UiDrawing.enabled49;
        UiDrawing.enabled49 = true;

        try {
            this.render141(graphics, f, f2);
        } finally {
            UiDrawing.enabled49 = obj;
        }
    }

    private void render141(GuiGraphicsExtractor graphics, float f, float f2) {
        if (!(this.ratio874 < 0.01F)) {
            float obj = guiShapeRenderer25.opacity();
            guiShapeRenderer25.draw41(obj * compute115(this.ratio874));
            guiShapeRenderer25.render191(graphics, 0.0F, 0.0F, f, f2, 0.0F, 772081420);
            if (this.ratio897 > 0.005F) {
                float obj2 = guiShapeRenderer25.opacity();
                guiShapeRenderer25.draw41(obj2 * compute115(this.ratio897));

                for (float f3 = 32.0F; f3 < f; f3 += 32.0F) {
                    guiShapeRenderer25.render191(graphics, f3, 0.0F, 1.0F, f2, 0.0F, f3 % 160.0F == 0.0F ? 285212671 : 150994943);
                }

                for (float f4 = 32.0F; f4 < f2; f4 += 32.0F) {
                    guiShapeRenderer25.render191(graphics, 0.0F, f4, f, 1.0F, 0.0F, f4 % 160.0F == 0.0F ? 285212671 : 150994943);
                }

                guiShapeRenderer25.draw41(obj2);
            }

            guiShapeRenderer25.draw41(obj);
        }
    }

    public void draw(GuiGraphicsExtractor graphics, Minecraft mc, float f) {
        boolean oldDarkControls = WidgetDrawing.darkControls;
        WidgetDrawing.darkControls = true;
        boolean obj = UiDrawing.enabled49;
        UiDrawing.enabled49 = true;

        try {
            this.render142(graphics, mc, f);
        } finally {
            WidgetDrawing.darkControls = oldDarkControls;
            UiDrawing.enabled49 = obj;
        }
    }

    private void render142(GuiGraphicsExtractor graphics, Minecraft mc, float f) {
        if (!(this.ratio874 < 0.01F)) {
            float obj = guiShapeRenderer25.opacity();
            guiShapeRenderer25.draw41(obj * compute115(this.ratio874));
            if (this.widget5 != null && this.ratio891 > 0.005F && HudSettings.INSTANCE.active(this.widget5)) {
                guiShapeRenderer25.draw41(obj * compute115(this.ratio874) * compute115(this.ratio891));
                this.render146(graphics, mc, this.widget5);
                guiShapeRenderer25.draw41(obj * compute115(this.ratio874));
            }

            guiShapeRenderer25.draw41(obj);
            if (this.widget3 != null && this.ratio873 > 0.01F) {
                float obj2 = compute115(this.ratio873);
                guiShapeRenderer25.draw41(obj * compute115(this.ratio874) * Math.min(1.0F, this.ratio873 * 1.8F));
                float f2 = this.ratio873 - 1.0F;
                float f3 = this.widget1 != null ? 1.0F + 2.7F * f2 * f2 * f2 + 1.7F * f2 * f2 : obj2;
                float f4 = 0.6F + 0.4F * f3;
                graphics.pose().pushMatrix();
                graphics.pose().translate(this.ratio870, this.ratio871);
                graphics.pose().scale(1.0F * f4, 1.0F * (0.75F + 0.25F * f3) * f4);
                graphics.pose().rotate((1.0F - obj2) * -0.06F);
                this.ratio898 = obj2;
                this.menu(graphics, this.widget3);
                graphics.pose().popMatrix();
                guiShapeRenderer25.draw41(obj);
            }
        }
    }

    private float[][] measure23(Minecraft mc, HudSettings.Widget widget) {
        float obj = this.hudDragController1.x(widget) - 4.0F;
        float f = this.hudDragController1.y(widget) - 4.0F;
        float f2 = HudRenderer.INSTANCE.width(mc, widget) + 8.0F;
        float f3 = HudRenderer.INSTANCE.height(mc, widget) + 8.0F;
        float[][] floats = new float[][]{{obj, f}, {obj + f2, f}, {obj, f + f3}, {obj + f2, f + f3}, {obj + f2 / 2.0F, f + f3}};
        return widget == HudSettings.Widget.HELPER ? floats : Arrays.copyOf(floats, 4);
    }

    private boolean check57(Minecraft mc, float f, float f2) {
        HudSettings.Widget obj = this.widget5;
        if (obj != null && !(this.ratio891 < 0.5F) && HudSettings.INSTANCE.active(obj) && !HudSettings.INSTANCE.style(obj).pinned) {
            float[][] obj2 = this.measure23(mc, obj);

            for (int i = obj2.length - 1; i >= 0; i--) {
                if (!(Math.abs(f - obj2[i][0]) > 7.0F) && !(Math.abs(f2 - obj2[i][1]) > 7.0F)) {
                    float obj3 = HudRenderer.INSTANCE.scaleOf(obj);
                    float f3 = this.hudDragController1.x(obj);
                    float f4 = this.hudDragController1.y(obj);
                    float f5 = HudRenderer.INSTANCE.width(mc, obj);
                    float f6 = HudRenderer.INSTANCE.height(mc, obj);
                    this.ratio894 = f5 / obj3;
                    this.ratio895 = f6 / obj3;
                    this.ratio892 = i < 4 && i % 2 == 0 ? f3 + f5 : f3;
                    this.ratio893 = i < 4 && i < 2 ? f4 + f6 : f4;
                    this.widget6 = obj;
                    this.count406 = i;
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private void update22(Minecraft mc) {
        if (this.widget6 != null) {
            if (check59() && check58() && HudSettings.INSTANCE.active(this.widget6)) {
                HudSettings.Style obj = HudSettings.INSTANCE.style(this.widget6);
                if (this.count406 >= 4) {
                    float obj3 = HudRenderer.INSTANCE.scaleOf(this.widget6);
                    float f4 = (this.ratio887 - this.hudDragController1.y(this.widget6)) / obj3;
                    obj.columns = HelperHudWidget.computeIndex79(mc, f4);
                } else {
                    float obj2 = Math.abs(this.ratio886 - this.ratio892);
                    float f = Math.abs(this.ratio887 - this.ratio893);
                    float scale = (obj2 + f) / Math.max(1.0F, this.ratio894 + this.ratio895);
                    scale = Math.max(0.4F, Math.min(2.5F, Math.round(scale * 40.0F) / 40.0F));
                    obj.scale = scale;
                    float f2 = this.count406 % 2 == 0 ? this.ratio892 - this.ratio894 * scale : this.ratio892;
                    float f3 = this.count406 < 2 ? this.ratio893 - this.ratio895 * scale : this.ratio893;
                    HudSettings.INSTANCE.move(this.widget6, f2, f3);
                }
            } else {
                this.widget6 = null;
                this.count406 = -1;
                HudSettings.INSTANCE.save();
            }
        }
    }

    private void render146(GuiGraphicsExtractor graphics, Minecraft mc, HudSettings.Widget widget) {
        float obj = HudRenderer.INSTANCE.width(mc, widget);
        float f = HudRenderer.INSTANCE.height(mc, widget);
        float f2 = this.hudDragController1.x(widget) - 4.0F;
        float f3 = this.hudDragController1.y(widget) - 4.0F;
        float f4 = obj + 8.0F;
        float f5 = f + 8.0F;
        int i = UiDrawing.accent();
        float f6 = (float)System.nanoTime() / 1.0E9F * 10.0F * 1.0F % 7.0F;

        for (float f7 = -f6; f7 < f4; f7 += 7.0F) {
            float obj2 = Math.max(0.0F, f7);
            float f8 = Math.min(f7 + 4.0F, f4) - obj2;
            if (!(f8 <= 0.0F)) {
                guiShapeRenderer25.render191(graphics, f2 + obj2, f3, f8, 1.5F, 0.0F, i);
                guiShapeRenderer25.render191(graphics, f2 + f4 - obj2 - f8, f3 + f5 - 1.5F, f8, 1.5F, 0.0F, i);
            }
        }

        for (float f12 = -f6; f12 < f5; f12 += 7.0F) {
            float obj4 = Math.max(0.0F, f12);
            float f13 = Math.min(f12 + 4.0F, f5) - obj4;
            if (!(f13 <= 0.0F)) {
                guiShapeRenderer25.render191(graphics, f2 + f4 - 1.5F, f3 + obj4, 1.5F, f13, 0.0F, i);
                guiShapeRenderer25.render191(graphics, f2, f3 + f5 - obj4 - f13, 1.5F, f13, 0.0F, i);
            }
        }

        float[][] obj5 = this.measure23(mc, widget);

        for (int i2 = 0; i2 < obj5.length; i2++) {
            float obj3 = obj5[i2][0];
            float f9 = obj5[i2][1];
            float f10 = i2 == 4 ? 16.0F : 7.0F;
            float f11 = i2 == 4 ? 5.0F : 7.0F;
            guiShapeRenderer25.render191(graphics, obj3 - f10 / 2.0F, f9 - f11 / 2.0F, f10, f11, 2.0F, i);
            guiShapeRenderer25.render191(graphics, obj3 - f10 / 2.0F + 1.5F, f9 - f11 / 2.0F + 1.5F, f10 - 3.0F, f11 - 3.0F, 1.2F, -1);
        }

        String obj6 = widget.label + " · " + Math.round(obj / 1.0F) + " × " + Math.round(f / 1.0F);
        float f14 = UiDrawing.width(UiDrawing.face18, obj6, 10.0F) + 12.0F;
        float f15 = f3 - 17.0F - 6.0F;
        guiShapeRenderer25.render191(graphics, f2, f15, f14, 17.0F, 5.0F, i);
        UiDrawing.text(graphics, UiDrawing.face18, obj6, f2 + 6.0F, f15 + 8.5F, 10.0F, UiDrawing.computeIndex36());
    }

    private void render138(GuiGraphicsExtractor graphics, float f) {
        this.entries62.clear();
        String[][] strings = new String[][]{{"move", "ЛКМ", "перетащить"}, {"mouse", "ПКМ", "настройки"}, {"grid", "Shift", "без привязки"}};
        float f2 = 20.0F + UiDrawing.width(UiDrawing.face16, "HUD Editor", 12.0F);
        float f3 = 0.0F;

        for (String[] strings2 : strings) {
            f3 += 18.0F + UiDrawing.width(UiDrawing.face16, strings2[1], 10.0F) + 10.0F + 6.0F + UiDrawing.width(UiDrawing.face15, strings2[2], 11.0F);
        }

        float obj = UiDrawing.width(UiDrawing.face15, "Сетка", 11.0F) + 6.0F + 26.0F;
        float f7 = 30.0F + UiDrawing.width(UiDrawing.face16, "Готово", 11.5F) + 12.0F;
        float f8 = 12.0F + f2 + 14.0F + 1.0F + 14.0F + f3 + 28.0F + 14.0F + 1.0F + 14.0F + obj + 14.0F + f7 + 6.0F;
        this.ratio883 = f8 * 1.0F;
        this.ratio881 = (f - this.ratio883) / 2.0F;
        this.ratio882 = 16.0F - (1.0F - compute115(this.ratio874)) * 18.0F;
        graphics.pose().pushMatrix();
        graphics.pose().translate(this.ratio881, this.ratio882);
        graphics.pose().scale(1.0F, 1.0F);
        WidgetDrawing.drawPanel(graphics, 0.0F, 0.0F, f8, this.ratio884, 12.0F);
        guiShapeRenderer25.render191(graphics, 0.0F, 0.0F, f8, this.ratio884, 12.0F, 1712000276);
        float f9 = this.ratio884 / 2.0F;
        float f4 = 12.0F;
        UiDrawing.icon(graphics, "grid", f4, f9 - 6.5F, 13.0F, UiDrawing.accent());
        f4 += 20.0F;
        f4 += UiDrawing.text(graphics, UiDrawing.face16, "HUD Editor", f4, f9, 12.0F, UiDrawing.white(0.95F)) + 14.0F;
        guiShapeRenderer25.render191(graphics, f4, f9 - 8.0F, 1.0F, 16.0F, 0.0F, UiDrawing.white(0.1F));
        float f10 = f4 + 15.0F;

        for (String[] strings3 : strings) {
            render143(graphics, strings3[0], f10, f9 - 6.0F, 12.0F, UiDrawing.white(0.55F));
            f4 = f10 + 18.0F;
            float f5 = UiDrawing.width(UiDrawing.face16, strings3[1], 10.0F) + 10.0F;
            guiShapeRenderer25.render191(graphics, f4, f9 - 9.0F, f5, 18.0F, 4.0F, UiDrawing.white(0.1F));
            UiDrawing.text(graphics, UiDrawing.face16, strings3[1], f4 + 5.0F, f9, 10.0F, UiDrawing.white(0.9F));
            f4 += f5 + 6.0F;
            f10 = f4 + (UiDrawing.text(graphics, UiDrawing.face15, strings3[2], f4, f9, 11.0F, UiDrawing.white(0.55F)) + 14.0F);
        }

        guiShapeRenderer25.render191(graphics, f10, f9 - 8.0F, 1.0F, 16.0F, 0.0F, UiDrawing.white(0.1F));
        f4 = f10 + 15.0F;
        float f11 = f4 + (UiDrawing.text(graphics, UiDrawing.face15, "Сетка", f4, f9, 11.0F, UiDrawing.white(0.6F)) + 6.0F);
        boolean flag = HudSettings.INSTANCE.snapToGrid();
        float f12 = this.compute113("bar.gridHover", this.check56(f4, f11 + 26.0F) ? 1.0F : 0.0F, this.ratio896, 14.0F);
        UiDrawing.toggle(graphics, f11, f9 - 7.0F, 26.0F, 14.0F, this.compute113("bar.grid", flag ? 1.0F : 0.0F, this.ratio896, 12.0F), f12);
        List list = this.entries62;
        float f13 = this.ratio881 + f4 * 1.0F;
        float f14 = this.ratio882;
        float f15 = (f11 + 26.0F - f4) * 1.0F;
        float f16 = this.ratio884 * 1.0F;
        HudSettings instance = HudSettings.INSTANCE;
        Objects.requireNonNull(HudSettings.INSTANCE);
        list.add(new HudEditorControls.Hit(f13, f14, f15, f16, null, makeRunnable11(instance)));
        f4 = f11 + 40.0F;
        float f6 = this.compute113("bar.doneHover", this.check56(f4, f4 + f7) ? 1.0F : 0.0F, this.ratio896, 14.0F);
        guiShapeRenderer25.render186(graphics, f4 - 4.0F, f9 - 19.0F, f7 + 8.0F, 38.0F, 12.0F, UiDrawing.accent(0.35F + 0.2F * f6), 3);
        guiShapeRenderer25.render191(graphics, f4, f9 - 15.0F, f7, 30.0F, 8.0F, UiDrawing.mix(UiDrawing.accent(), -1, 0.12F * f6));
        UiDrawing.icon(graphics, "check", f4 + 12.0F, f9 - 6.0F, 12.0F, -16052972);
        UiDrawing.text(graphics, UiDrawing.face16, "Готово", f4 + 30.0F, f9, 11.5F, -16052972);
        this.entries62.add(new HudEditorControls.Hit(this.ratio881 + f4 * 1.0F, this.ratio882 + (f9 - 15.0F) * 1.0F, f7 * 1.0F, 30.0F, null, ((Runnable)(() -> { HudEditorControls.writeValue158(); }))));
        graphics.pose().popMatrix();
    }

    private boolean check56(float f, float f2) {
        float obj = (this.ratio886 - this.ratio881) / 1.0F;
        float f3 = (this.ratio887 - this.ratio882) / 1.0F;
        return obj >= f && obj < f2 && f3 >= 0.0F && f3 < this.ratio884;
    }

    private static void render143(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, int i) {
        switch (str) {
            case "move":
                guiShapeRenderer25.render191(graphics, f + f3 / 2.0F - 0.6F, f2 + 1.0F, 1.2F, f3 - 2.0F, 0.6F, i);
                guiShapeRenderer25.render191(graphics, f + 1.0F, f2 + f3 / 2.0F - 0.6F, f3 - 2.0F, 1.2F, 0.6F, i);
                guiShapeRenderer25.render191(graphics, f + f3 / 2.0F - 2.0F, f2 + 1.0F, 4.0F, 1.2F, 0.6F, i);
                guiShapeRenderer25.render191(graphics, f + f3 / 2.0F - 2.0F, f2 + f3 - 2.2F, 4.0F, 1.2F, 0.6F, i);
                guiShapeRenderer25.render191(graphics, f + 1.0F, f2 + f3 / 2.0F - 2.0F, 1.2F, 4.0F, 0.6F, i);
                guiShapeRenderer25.render191(graphics, f + f3 - 2.2F, f2 + f3 / 2.0F - 2.0F, 1.2F, 4.0F, 0.6F, i);
                break;
            case "mouse":
                guiShapeRenderer25.outline(graphics, f + f3 * 0.2F, f2 + 0.5F, f3 * 0.6F, f3 - 1.0F, f3 * 0.3F, i, 1.1F);
                guiShapeRenderer25.render191(graphics, f + f3 / 2.0F - 0.55F, f2 + 2.5F, 1.1F, 3.0F, 0.5F, i);
                break;
            case "align0":
            case "align1":
            case "align2":
                int obj = str.charAt(5) - '0';
                float[] floats = new float[]{f3, f3 * 0.6F, f3 * 0.85F, f3 * 0.45F};

                for (int i2 = 0; i2 < 4; i2++) {
                    float obj2 = floats[i2];
                    float f4 = obj == 0 ? f : (obj == 1 ? f + (f3 - obj2) / 2.0F : f + f3 - obj2);
                    guiShapeRenderer25.render191(graphics, f4, f2 + 1.0F + i2 * (f3 - 2.0F) / 3.2F, obj2, 1.2F, 0.6F, i);
                }
                break;
            default:
                UiDrawing.icon(graphics, str, f, f2, f3, i);
        }
    }

    private static float height(HudSettings.Widget widget2) {
        HudWidget obj = HudRenderer.widget(widget2);
        int i = obj.parts().size();
        int i2 = 1 + obj.toggles().size();
        float f = 46.0F;
        float f2 = f + 85.0F;
        if (widget2 == HudSettings.Widget.TARGET) {
            f2 += 57.0F;
        }

        f = f2 + 172.0F;
        float f3 = f + i2 * 30;
        if (i > 0) {
            f3 += 41.0F + i * 24.0F + 2.0F;
        }

        return f3 + 111.0F;
    }

    private void render139(GuiGraphicsExtractor graphics, float f, float f2, float f3) {
        render140(graphics, f, f2, f3, this.stamp123, this.blendColor7());
    }

    public static void render140(GuiGraphicsExtractor graphics, float f, float f2, float f3, long l, int i) {
        float obj = (float)(System.nanoTime() - l) / 1.0E9F;
        float f4 = Math.min(1.0F, obj / 0.6F);
        float f9 = 1.0F - (1.0F - f4) * (1.0F - f4) * (1.0F - f4);
        float f5 = 2.0F * (f - 2.0F * f3) + 2.0F * (f2 - 2.0F * f3) + (float)((Math.PI * 2) * f3);
        int i2 = Math.max(48, Math.round(f5 / 3.0F));
        float[] floats = new float[i2 + 1];
        float[] floats2 = new float[i2 + 1];

        for (int i3 = 0; i3 <= i2; i3++) {
            float[] obj2 = compute118(f, f2, f3, (float)i3 / i2 * f5, f5);
            floats[i3] = obj2[0];
            floats2[i3] = obj2[1];
        }

        float obj5 = obj / 3.2F % 1.0F;

        for (int i4 = 0; i4 < i2; i4++) {
            float obj3 = (i4 + 0.5F) / i2;
            float f6 = Math.min(obj3, 1.0F - obj3) * 2.0F <= f9 ? 0.34F : 0.0F;
            float f7 = obj5 - obj3;
            if (f7 < 0.0F) {
                f7++;
            }

            float obj4 = f7 < 0.2F ? 1.0F - f7 / 0.2F : 0.0F;
            float f8 = Math.max(f6, obj4 * obj4 * 0.95F * f9);
            if (!(f8 < 0.02F)) {
                render145(
                    graphics,
                    floats[i4],
                    floats2[i4],
                    floats[i4 + 1],
                    floats2[i4 + 1],
                    obj4 > 0.6F ? 1.6F : 1.2F,
                    Math.round(Math.min(1.0F, f8) * 255.0F) << 24 | i & 16777215
                );
            }
        }
    }

    private static float[] compute118(float f, float f2, float f3, float f4, float f5) {
        float obj = f - 2.0F * f3;
        float f6 = f2 - 2.0F * f3;
        float f7 = (float)((Math.PI / 2) * f3);
        float f9 = (f4 % f5 + f5) % f5;
        float f8 = obj / 2.0F;
        if (f9 < f8) {
            return new float[]{f / 2.0F + f9, 0.0F};
        }

        f4 = f9 - f8;
        if (f4 < f7) {
            return invoke9(f - f3, f3, -90.0F + f4 / f7 * 90.0F, f3);
        }

        float obj2 = f4 - f7;
        if (obj2 < f6) {
            return new float[]{f, f3 + obj2};
        }

        f4 = obj2 - f6;
        if (f4 < f7) {
            return invoke9(f - f3, f2 - f3, f4 / f7 * 90.0F, f3);
        }

        float obj3 = f4 - f7;
        if (obj3 < obj) {
            return new float[]{f - f3 - obj3, f2};
        }

        f4 = obj3 - obj;
        if (f4 < f7) {
            return invoke9(f3, f2 - f3, 90.0F + f4 / f7 * 90.0F, f3);
        }

        float obj4 = f4 - f7;
        if (obj4 < f6) {
            return new float[]{0.0F, f2 - f3 - obj4};
        }

        f4 = obj4 - f6;
        if (f4 < f7) {
            return invoke9(f3, f3, 180.0F + f4 / f7 * 90.0F, f3);
        }

        f4 -= f7;
        return new float[]{f3 + Math.min(f4, f8), 0.0F};
    }

    private static float[] invoke9(float f, float f2, float f3, float f4) {
        double obj = Math.toRadians(f3);
        return new float[]{f + (float)Math.cos(obj) * f4, f2 + (float)Math.sin(obj) * f4};
    }

    private static void render145(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i) {
        float obj = f3 - f;
        float f6 = f4 - f2;
        float f7 = (float)Math.sqrt(obj * obj + f6 * f6);
        if (!(f7 < 0.001F)) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(f, f2);
            graphics.pose().rotate((float)Math.atan2(f6, obj));
            guiShapeRenderer25.render191(graphics, -0.3F, -f5 / 2.0F, f7 + 0.6F, f5, f5 / 2.0F, i);
            graphics.pose().popMatrix();
        }
    }

    private boolean hover(float f, float f2, float f3, float f4) {
        float obj = this.compute116(this.ratio886);
        float f5 = this.compute117(this.ratio887);
        return this.widget1 != null && obj >= f && obj < f + f3 && f5 >= f2 && f5 < f2 + f4;
    }

    private void menu(GuiGraphicsExtractor graphics, HudSettings.Widget widget2) {
        this.entries61.clear();
        HudSettings.Style style2 = HudSettings.INSTANCE.style(widget2);
        HudWidget hudWidget = HudRenderer.widget(widget2);
        float f = this.compute113("menu.h", height(widget2), this.ratio896, 15.0F);
        this.ratio872 = f;
        WidgetDrawing.drawPanel(graphics, 0.0F, 0.0F, 236.0F, f, 12.0F);
        this.render139(graphics, 236.0F, f, 12.0F);
        ScreenRectangle screenRectangle = guiShapeRenderer25.resolveScreenRectangle2();
        guiShapeRenderer25.render185(graphics, 0.0F, 0.0F, 236.0F, f);
        float f2 = 6.0F;
        float f3 = f2 + 14.5F;
        UiDrawing.icon(graphics, "sliders", 14.0F, f3 - 7.0F, 14.0F, this.blendColor7());
        UiDrawing.measure11(graphics, "hud.menu.title", UiDrawing.face16, widget2.label, 36.0F, f3, 13.0F, WidgetDrawing.textArgb());
        if (this.hover(6.0F, f2, 180.0F, 29.0F) || this.enabled143) {
            render143(graphics, "move", 180.0F, f3 - 5.0F, 10.0F, UiDrawing.mix(WidgetDrawing.dim(), WidgetDrawing.textArgb(), this.enabled143 ? 0.7F : 0.3F));
        }

        guiShapeRenderer25.render191(graphics, 196.0F, f3 - 7.0F, 28.0F, 14.0F, 4.0F, WidgetDrawing.track(0.05F));
        UiDrawing.measure8(graphics, UiDrawing.face18, "ПКМ", 210.0F, f3, 9.5F, WidgetDrawing.invoke10());
        f2 += 29.0F;
        f2 = compute114(graphics, f2);
        int globalTheme = FigmaHudSkin.theme();
        int i = switch(globalTheme){case 1->0;case 2->1;case 3->2;default->3;};
        int i2 = style2.mode >= 0 ? style2.mode : i;
        f2 = label(graphics, "Стиль", f2);
        float f8 = this.compute120(graphics, "mode." + widget2.name(), new String[]{"Тёмный", "Светлый", "Блюр", "Классический"}, i2, f2, makeIntConsumer(style2));
        if (widget2 == HudSettings.Widget.TARGET) {
            f2 = label(graphics, "Вид HP", f8);
            f8 = this.compute120(graphics, "hp." + widget2.name(), new String[]{"Полоска", "Круг"}, style2.hpView, f2, makeIntConsumer2(style2));
        }

        f2 = compute114(graphics, f8);
        f2 = this.slider(graphics, f2, "Размер", "scale", Math.round(style2.scale * 100.0F) + "%", style2.scale - 0.5F);
        f2 = this.slider(graphics, f2, "Блюр", "blur", Math.round(style2.blur * 0.32F) + " px", style2.blur / 100.0F);
        f2 = this.slider(graphics, f2, "Прозрачность", "opacity", style2.opacity + "%", style2.opacity / 100.0F);
        f2 = compute114(graphics, f2);
        float f9 = this.toggle(graphics, f2, "Фон", widget2.name() + ".bg", style2.background, makeRunnable12(style2));

        for (HudFlipOption hudFlipOption : (Iterable<HudFlipOption>)(Object)(hudWidget.toggles())) {
            f9 = this.toggle(graphics, f9, hudFlipOption.label(), widget2.name() + "." + hudFlipOption.id(), hudFlipOption.on(widget2), makeRunnable13(hudFlipOption, widget2));
        }

        List obj2 = HudPartOption.ordered(widget2, hudWidget.parts());
        if (!obj2.isEmpty()) {
            f2 = compute114(graphics, f9);
            int i4 = 0;

            for (HudPartOption hudPartOption : (Iterable<HudPartOption>)(Object)(obj2)) {
                if (HudPartOption.visible(widget2, hudPartOption)) {
                    i4++;
                }
            }

            UiDrawing.text(graphics, UiDrawing.face15, "Элементы", 14.0F, f2 + 11.0F, 11.0F, WidgetDrawing.invoke10());
            String str = i4 + " из " + obj2.size();
            UiDrawing.measure11(
                graphics,
                "hud.menu.count." + widget2.name(),
                UiDrawing.face18,
                str,
                222.0F - UiDrawing.width(UiDrawing.face18, str, 10.0F),
                f2 + 11.0F,
                10.0F,
                this.blendColor7()
            );
            float f10 = f2 + 22.0F;
            float f4 = 8.0F + obj2.size() * 24.0F;
            guiShapeRenderer25.render191(graphics, 6.0F, f10, 224.0F, f4, 8.0F, WidgetDrawing.track(0.04F));
            this.ratio890 = f10 + 4.0F;
            this.widget4 = widget2;
            HudPartOption hudPartOption2 = null;
            float f5 = 0.0F;

            for (int i3 = 0; i3 < obj2.size(); i3++) {
                HudPartOption obj = (HudPartOption)obj2.get(i3);
                boolean flag = obj.id().equals(this.label294) && this.enabled144;
                float f6 = this.ratio890 + i3 * 24.0F;
                float f7 = flag
                    ? Math.max(this.ratio890, Math.min(this.ratio890 + (obj2.size() - 1) * 24.0F, this.compute117(this.ratio887) - this.ratio888))
                    : this.compute113("part.y." + widget2.name() + "." + obj.id(), f6, this.ratio896, 12.0F);
                if (flag) {
                    this.table57.put("part.y." + widget2.name() + "." + obj.id(), f7);
                    hudPartOption2 = obj;
                    f5 = f7;
                } else {
                    this.render144(graphics, widget2, obj, 6.0F, f7, 224.0F, false);
                    this.entries61.add(new HudEditorControls.Hit(10.0F, f6, 216.0F, 24.0F, "part:" + obj.id(), null));
                }
            }

            if (hudPartOption2 != null) {
                this.render144(graphics, widget2, hudPartOption2, 6.0F, f5, 224.0F, true);
            }

            f9 = f10 + (f4 + 2.0F);
        }

        f2 = compute114(graphics, f9);
        f2 = this.compute111(graphics, f2, "reset", "Сбросить настройки", false, makeRunnable14(style2, widget2));
        f2 = this.compute111(graphics, f2, "lock", style2.pinned ? "Открепить позицию" : "Закрепить позицию", false, makeRunnable15(style2));
        this.compute111(graphics, f2, "f-eye-off", "Скрыть элемент", true, makeRunnable16(this, widget2));
        guiShapeRenderer25.draw40(screenRectangle);
    }

    private static float compute114(GuiGraphicsExtractor graphics, float f) {
        guiShapeRenderer25.render191(graphics, 14.0F, f + 4.0F, 208.0F, 1.0F, 0.0F, WidgetDrawing.track(0.07F));
        return f + 11.0F;
    }

    private static float label(GuiGraphicsExtractor graphics, String str, float f) {
        UiDrawing.text(graphics, UiDrawing.face15, str, 14.0F, f + 11.0F, 11.0F, WidgetDrawing.invoke10());
        return f + 22.0F;
    }

    private float compute120(GuiGraphicsExtractor graphics,String str,String[] strings,int selected,float y,IntConsumer change) {
        int columns=strings.length>3 ? 2 : strings.length;
        int rows=(strings.length+columns-1)/columns;
        float width=(208F-4F*(columns-1))/columns;
        for(int index=0;index<strings.length;index++) {
            float x=14F+(index%columns)*(width+4F);
            float top=y+2F+(index/columns)*28F;
            boolean active=index==selected;
            int fill=active ? UiDrawing.blendColor3(this.blendColor7(),0.24F) : 0x14FFFFFF;
            guiShapeRenderer25.render191(graphics,x,top,width,25F,5F,fill);
            UiDrawing.measure8(graphics,UiDrawing.face15,strings[index],x+width/2F,top+12.5F,11.5F,active?0xFFF4F4F7:0xFFB7BAC7);
            this.entries61.add(new HudEditorControls.Hit(x,top,width,25F,null,makeRunnable17(change,index)));
        }
        return y+rows*28F+7F;
    }

    private float slider(GuiGraphicsExtractor graphics, float f, String str, String str2, String str3, float f2) {
        boolean obj = str2.equals(this.label293);
        boolean flag = this.hover(6.0F, f, 224.0F, 48.0F) || obj;
        float f3 = this.compute113("s.h." + str2, flag ? 1.0F : 0.0F, this.ratio896, 14.0F);
        float f4 = this.compute113("s.held." + str2, obj ? 1.0F : 0.0F, this.ratio896, 16.0F);
        float f5 = f + 14.0F;
        UiDrawing.text(graphics, UiDrawing.face15, str, 14.0F, f5, 12.0F, WidgetDrawing.textArgb());
        UiDrawing.measure10(graphics, UiDrawing.face18, str3, 222.0F, f5, 11.0F, UiDrawing.mix(WidgetDrawing.invoke10(), this.blendColor7(), f4));
        float f6 = Math.max(0.0F, Math.min(1.0F, this.compute113("s." + str2, f2, this.ratio896, obj ? 30.0F : 18.0F)));
        float f7 = f + 35.0F;
        guiShapeRenderer25.render191(graphics, 14.0F, f7 - 2.0F, 204.0F, 4.0F, 2.0F, WidgetDrawing.track(0.12F));
        float f8 = Math.max(4.0F, 204.0F * f6);
        guiShapeRenderer25.render191(graphics, 14.0F, f7 - 2.0F, f8, 4.0F, 2.0F, this.blendColor7());
        float f9 = 10.0F + 2.0F * f3 + 1.0F * f4;
        float f10 = 14.0F + 204.0F * f6;
        guiShapeRenderer25.render191(graphics, f10 - f9 / 2.0F, f7 - f9 / 2.0F, f9, f9, f9 / 2.0F, -1);
        this.entries61.add(new HudEditorControls.Hit(8.0F, f + 24.0F, 216.0F, 22.0F, str2, null));
        return f + 50.0F;
    }

    private float toggle(GuiGraphicsExtractor graphics, float f, String str, String str2, boolean flag, Runnable task) {
        boolean obj = this.hover(6.0F, f, 224.0F, 28.0F);
        float f2 = this.compute113("t.h." + str2, obj ? 1.0F : 0.0F, this.ratio896, 14.0F);
        if (f2 > 0.01F) {
            guiShapeRenderer25.render191(graphics, 6.0F, f, 224.0F, 28.0F, 8.0F, WidgetDrawing.track(0.04F * f2));
        }

        UiDrawing.text(graphics, UiDrawing.face15, str, 14.0F, f + 14.0F, 12.0F, WidgetDrawing.textArgb());
        UiDrawing.toggle(graphics, 194.0F, f + 6.0F, 28.0F, 16.0F, this.compute113("t." + str2, flag ? 1.0F : 0.0F, this.ratio896, 12.0F), f2);
        this.entries61.add(new HudEditorControls.Hit(6.0F, f, 224.0F, 28.0F, null, makeRunnable18(task)));
        return f + 30.0F;
    }

    private float compute111(GuiGraphicsExtractor graphics, float f, String str, String str2, boolean flag, Runnable task) {
        boolean obj = this.hover(6.0F, f, 224.0F, 30.0F);
        float f2 = this.compute113("a.h." + str, obj ? 1.0F : 0.0F, this.ratio896, 14.0F);
        if (f2 > 0.01F) {
            guiShapeRenderer25.render191(graphics, 6.0F, f, 224.0F, 30.0F, 8.0F, flag ? UiDrawing.blendColor3(-1748141, 0.1F * f2) : WidgetDrawing.track(0.05F * f2));
        }

        int obj2 = flag ? -1748141 : WidgetDrawing.textArgb();
        UiDrawing.icon(graphics, str, 14.0F, f + 8.0F, 14.0F, flag ? -1748141 : UiDrawing.mix(WidgetDrawing.invoke10(), WidgetDrawing.textArgb(), f2));
        UiDrawing.text(graphics, UiDrawing.face15, str2, 36.0F, f + 15.0F, 12.0F, obj2);
        this.entries61.add(new HudEditorControls.Hit(6.0F, f, 224.0F, 30.0F, null, task));
        return f + 32.0F;
    }

    private void render144(GuiGraphicsExtractor graphics, HudSettings.Widget widget, HudPartOption hudPartOption, float f, float f2, float f3, boolean flag) {
        boolean obj = HudPartOption.visible(widget, hudPartOption);
        float f4 = this.compute113("part.lift." + hudPartOption.id(), flag ? 1.0F : 0.0F, this.ratio896, 15.0F);
        boolean flag2 = this.hover(f + 4.0F, f2, f3 - 8.0F, 24.0F);
        if (f4 > 0.01F) {
            guiShapeRenderer25.render186(graphics, f, f2 - 4.0F, f3, 32.0F, 9.0F, UiDrawing.accent(0.18F * f4), 3);
        }

        float obj2 = Math.max(flag2 ? 0.07F : 0.0F, 0.1F * f4);
        if (obj2 > 0.0F) {
            guiShapeRenderer25.render191(graphics, f + 4.0F, f2, f3 - 8.0F, 24.0F, 5.0F, UiDrawing.white(obj2));
        }

        if (f4 > 0.01F) {
            guiShapeRenderer25.outline(graphics, f + 4.0F, f2, f3 - 8.0F, 24.0F, 5.0F, UiDrawing.accent(0.5F * f4), 1.0F);
        }

        float obj3 = guiShapeRenderer25.opacity();
        if (hudPartOption.locked()) {
            guiShapeRenderer25.draw41(obj3 * 0.55F);
        }

        UiDrawing.render36(graphics, f + 10.0F, f2 + 5.5F, 13.0F, this.compute113("part.on." + widget.name() + "." + hudPartOption.id(), obj ? 1.0F : 0.0F, this.ratio896, 20.0F));
        guiShapeRenderer25.draw41(obj3);
        float f5 = this.compute113("part.text." + widget.name() + "." + hudPartOption.id(), obj ? 0.9F : 0.45F, this.ratio896, 15.0F);
        UiDrawing.text(graphics, UiDrawing.face15, hudPartOption.label(), f + 31.0F, f2 + 12.0F, 11.0F, UiDrawing.white(f5));
        if (hudPartOption.locked()) {
            UiDrawing.icon(
                graphics, "lock", f + 31.0F + UiDrawing.width(UiDrawing.face15, hudPartOption.label(), 11.0F) + 6.0F, f2 + 12.0F - 4.5F, 9.0F, UiDrawing.white(0.3F)
            );
        }

        render143(graphics, "move", f + f3 - 10.0F - 10.0F, f2 + 7.0F, 10.0F, UiDrawing.mix(UiDrawing.white(flag2 ? 0.55F : 0.3F), UiDrawing.accent(), f4));
    }

    private void process136() {
        if (this.label294 != null) {
            Minecraft minecraft = Minecraft.getInstance();
            HudSettings.Style style2 = HudSettings.INSTANCE.style(this.widget4);
            List list = HudPartOption.ordered(this.widget4, HudRenderer.widget(this.widget4).parts());
            float f = this.compute117(this.ratio887);
            if (!check59()) {
                if (!this.enabled144) {
                    for (HudPartOption hudPartOption2 : (Iterable<HudPartOption>)(Object)(list)) {
                        if (hudPartOption2.id().equals(this.label294) && !hudPartOption2.locked() && !style2.hidden.remove(hudPartOption2.id())) {
                            style2.hidden.add(hudPartOption2.id());
                        }
                    }
                }

                this.label294 = null;
                this.enabled144 = false;
                HudSettings.INSTANCE.save();
            } else {
                if (!this.enabled144 && Math.abs(f - this.ratio889) > 3.0F) {
                    this.enabled144 = true;
                }

                if (this.enabled144) {
                    int obj = -1;

                    for (int i = 0; i < list.size(); i++) {
                        if (((HudPartOption)list.get(i)).id().equals(this.label294)) {
                            obj = i;
                        }
                    }

                    if (obj < 0) {
                        this.label294 = null;
                    } else {
                        int obj3 = Math.round((f - this.ratio888 - this.ratio890) / 24.0F);
                        int i2 = Math.max(0, Math.min(list.size() - 1, obj3));
                        if (i2 != obj) {
                            ArrayList obj2 = new ArrayList(list);
                            obj2.add(i2, (HudPartOption)obj2.remove(obj));
                            style2.order.clear();

                            for (HudPartOption hudPartOption : (Iterable<HudPartOption>)(Object)(obj2)) {
                                style2.order.add(hudPartOption.id());
                            }
                        }
                    }
                }
            }
        }
    }

    private float compute119(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, boolean flag) {
        float obj = this.compute113("hover." + str, flag ? 1.0F : 0.0F, this.ratio896, 14.0F);
        if (obj > 0.01F) {
            guiShapeRenderer25.render191(graphics, f, f2, f3, 28.0F, 6.0F, UiDrawing.white(0.055F * obj));
            guiShapeRenderer25.render191(graphics, f + 1.0F, f2 + 14.0F - 6.0F * obj, 2.0F, 12.0F * obj, 1.0F, this.computeIndex74(0.8F * obj));
        }

        return obj;
    }

    private float compute123(GuiGraphicsExtractor graphics, float f, float f2, float f3, String str, String str2, boolean flag, Runnable task) {
        float obj = this.compute119(graphics, "t." + str2, f, f2, f3, this.hover(f, f2, f3, 28.0F));
        UiDrawing.text(graphics, UiDrawing.face15, str, f + 8.0F + 2.0F * obj, f2 + 14.0F, 11.5F, UiDrawing.white(0.8F + 0.15F * obj));
        UiDrawing.toggle(graphics, f + f3 - 8.0F - 26.0F, f2 + 7.0F, 26.0F, 14.0F, this.compute113("t." + str2, flag ? 1.0F : 0.0F, this.ratio896, 12.0F), obj);
        this.entries61.add(new HudEditorControls.Hit(f, f2, f3, 28.0F, null, makeRunnable19(task)));
        return f2 + 28.0F + 2.0F;
    }

    private float compute122(GuiGraphicsExtractor graphics, float f, float f2, float f3, String str, String str2, String str3, float f4) {
        boolean obj = str2.equals(this.label293);
        float f5 = this.compute119(graphics, "s." + str2, f, f2, f3, this.hover(f, f2, f3, 28.0F) || obj);
        float f6 = this.compute113("s.held." + str2, obj ? 1.0F : 0.0F, this.ratio896, 16.0F);
        UiDrawing.text(graphics, UiDrawing.face15, str, f + 8.0F + 2.0F * f5, f2 + 14.0F, 11.5F, UiDrawing.white(0.8F + 0.15F * f5));
        float f7 = f + f3 - 8.0F - 70.0F;
        float f8 = f2 + 14.0F;
        WidgetDrawing.drawRightAlignedText(graphics, UiDrawing.face16, str3, f7 - 8.0F, f8, 10.5F, UiDrawing.mix(UiDrawing.white(0.55F), this.blendColor7(), f6));
        float f9 = Math.max(0.0F, Math.min(1.0F, this.compute113("s." + str2, f4, this.ratio896, obj ? 30.0F : 18.0F)));
        float f10 = 3.0F + f5;
        guiShapeRenderer25.render191(graphics, f7, f8 - f10 / 2.0F, 70.0F, f10, f10 / 2.0F, UiDrawing.white(0.1F));
        float f11 = Math.max(f10, 70.0F * f9);
        guiShapeRenderer25.render186(graphics, f7 - 4.0F, f8 - f10 / 2.0F - 4.0F, f11 + 8.0F, f10 + 8.0F, f10 / 2.0F + 4.0F, this.computeIndex74(0.35F * (0.4F + 0.6F * f5)), 3);
        guiShapeRenderer25.render191(graphics, f7, f8 - f10 / 2.0F, f11, f10, f10 / 2.0F, this.blendColor7());
        float f12 = 9.0F + 2.0F * f5 + 2.0F * f6;
        float f13 = f7 + 70.0F * f9;
        if (f6 > 0.01F) {
            guiShapeRenderer25.render186(graphics, f13 - f12, f8 - f12, f12 * 2.0F, f12 * 2.0F, f12, this.computeIndex74(0.4F * f6), 3);
        }

        guiShapeRenderer25.render191(graphics, f13 - f12 / 2.0F, f8 - f12 / 2.0F, f12, f12, f12 / 2.0F, -1);
        guiShapeRenderer25.render191(graphics, f13 - f12 / 2.0F + 2.5F, f8 - f12 / 2.0F + 2.5F, f12 - 5.0F, f12 - 5.0F, (f12 - 5.0F) / 2.0F, this.computeIndex74(f6));
        this.entries61.add(new HudEditorControls.Hit(f7 - 8.0F, f2, 86.0F, 28.0F, str2, null));
        return f2 + 28.0F + 2.0F;
    }

    private float compute112(GuiGraphicsExtractor graphics, float f, float f2, float f3, String str, String str2, int i, Runnable task) {
        float obj = this.compute119(graphics, "a." + str, f, f2, f3, this.hover(f, f2, f3, 28.0F));
        UiDrawing.icon(
            graphics,
            str,
            f + 8.0F + 2.0F * obj,
            f2 + 14.0F - 6.0F,
            12.0F,
            i == -1748141 ? -1748141 : UiDrawing.mix(UiDrawing.white(0.7F), this.blendColor7(), obj * 0.6F)
        );
        UiDrawing.text(graphics, UiDrawing.face15, str2, f + 28.0F + 2.0F * obj, f2 + 14.0F, 11.5F, i);
        this.entries61.add(new HudEditorControls.Hit(f, f2, f3, 28.0F, null, task));
        return f2 + 28.0F + 2.0F;
    }

    private static float compute121(GuiGraphicsExtractor graphics, float f, float f2, float f3) {
        guiShapeRenderer25.render191(graphics, f - 6.0F, f2 + 1.0F, f3 + 12.0F, 1.0F, 0.0F, UiDrawing.white(0.06F));
        return f2 + 3.0F;
    }

    private static void lmb_toggleRow_0(Runnable task) {
        task.run();
        HudSettings.INSTANCE.save();
    }

    private static void lmb_toggle_0(Runnable task) {
        task.run();
        HudSettings.INSTANCE.save();
    }

    private static void lmb_segmented_0(IntConsumer intConsumer, int i) {
        intConsumer.accept(i);
    }

    private void lmb_menu_6(HudSettings.Widget widget) {
        if (HudSettings.INSTANCE.enabled(widget)) HudSettings.INSTANCE.toggle(widget);
        this.widget1 = null;
        this.hudDragController1.select(null);
    }

    private static void lmb_menu_5(HudSettings.Style style) {
        style.pinned = !style.pinned;
        HudSettings.INSTANCE.save();
    }

    private static void lmb_menu_4(HudSettings.Style style2, HudSettings.Widget widget) {
        HudSettings.Style style = new HudSettings.Style();
        style2.copy(style);
        style2.hpView = 0;
        style2.pinned = false;
        style2.flipped.clear();
        style2.hidden.clear();
        style2.order.clear();
        HudSettings.INSTANCE.resetPosition(widget);
        HudSettings.INSTANCE.save();
    }

    private static void lmb_menu_3(HudFlipOption hudFlipOption, HudSettings.Widget widget) {
        hudFlipOption.toggle(widget);
        HudSettings.INSTANCE.save();
    }

    private static void lmb_menu_2(HudSettings.Style style) {
        style.background = !style.background;
        HudSettings.INSTANCE.save();
    }

    private static void lmb_menu_1(HudSettings.Style style, int i) {
        style.hpView = i;
        HudSettings.INSTANCE.save();
    }

    private static void lmb_menu_0(HudSettings.Style style, int i) {
        style.mode = i;
        HudSettings.INSTANCE.save();
    }

    private static void lmb_bar_0() {
        HudSettings.INSTANCE.save();
        Minecraft.getInstance().gui.setScreen(null);
    }

    public static Runnable makeRunnable11(HudSettings hudSettings) {
        return () -> { hudSettings.toggleSnapToGrid(); };
    }

    public static IntConsumer makeIntConsumer(HudSettings.Style style) {
        return (_p0) -> { HudEditorControls.writeValue159(style, _p0); };
    }

    public static IntConsumer makeIntConsumer2(HudSettings.Style style) {
        return (_p0) -> { HudEditorControls.writeValue160(style, _p0); };
    }

    public static Runnable makeRunnable12(HudSettings.Style style) {
        return () -> { HudEditorControls.writeValue161(style); };
    }

    public static Runnable makeRunnable13(HudFlipOption hudFlipOption, HudSettings.Widget widget) {
        return () -> { HudEditorControls.writeValue163(hudFlipOption, widget); };
    }

    public static Runnable makeRunnable14(HudSettings.Style style, HudSettings.Widget widget) {
        return () -> { HudEditorControls.writeValue164(style, widget); };
    }

    public static Runnable makeRunnable15(HudSettings.Style style) {
        return () -> { HudEditorControls.writeValue165(style); };
    }

    public static Runnable makeRunnable16(HudEditorControls hudEditorControls, HudSettings.Widget widget) {
        return () -> { HudEditorControls.writeValue166(hudEditorControls, widget); };
    }

    public static Runnable makeRunnable17(IntConsumer intConsumer, int i) {
        return () -> { HudEditorControls.writeValue167(intConsumer, i); };
    }

    public static Runnable makeRunnable18(Runnable task) {
        return () -> { HudEditorControls.writeValue168(task); };
    }

    public static Runnable makeRunnable19(Runnable task) {
        return () -> { HudEditorControls.readINSTANCE3(task); };
    }

    public static void writeValue158() {
        lmb_bar_0();
    }

    public static void writeValue159(HudSettings.Style style, int i) {
        lmb_menu_0(style, i);
    }

    public static void writeValue160(HudSettings.Style style, int i) {
        lmb_menu_1(style, i);
    }

    public static void writeValue161(HudSettings.Style style) {
        lmb_menu_2(style);
    }

    public static void writeValue163(HudFlipOption hudFlipOption, HudSettings.Widget widget) {
        lmb_menu_3(hudFlipOption, widget);
    }

    public static void writeValue164(HudSettings.Style style, HudSettings.Widget widget) {
        lmb_menu_4(style, widget);
    }

    public static void writeValue165(HudSettings.Style style) {
        lmb_menu_5(style);
    }

    public static void writeValue166(HudEditorControls hudEditorControls, HudSettings.Widget widget) {
        hudEditorControls.lmb_menu_6(widget);
    }

    public static void writeValue167(IntConsumer intConsumer, int i) {
        lmb_segmented_0(intConsumer, i);
    }

    public static void writeValue168(Runnable task) {
        lmb_toggle_0(task);
    }

    public static void readINSTANCE3(Runnable task) {
        lmb_toggleRow_0(task);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer25 = instance;
    }

    public record Hit(float x, float y, float w, float h, String id, Runnable action) {
        public boolean contains(float f, float f2) {
            return f >= this.x && f < this.x + this.w && f2 >= this.y && f2 < this.y + this.h;
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, HudEditorControls.Hit.class, "x;y;w;h;id;action", "1:x\n1:y\n1:w\n1:h\n1:id\n1:action");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, HudEditorControls.Hit.class, "x;y;w;h;id;action", "1:x\n1:y\n1:w\n1:h\n1:id\n1:action");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, HudEditorControls.Hit.class, "x;y;w;h;id;action", "1:x\n1:y\n1:w\n1:h\n1:id\n1:action");
        }
    }

}
