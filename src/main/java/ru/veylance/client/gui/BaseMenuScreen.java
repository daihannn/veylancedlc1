package ru.veylance.client.gui;
import ru.veylance.client.account.AccountManager;
import ru.veylance.client.util.ThemeManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;
import net.minecraft.SharedConstants;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import ru.veylance.client.util.RecordSupport;

public abstract class BaseMenuScreen extends Screen {
    private static final Identifier FIGMA_BACKGROUND = Identifier.fromNamespaceAndPath("veylance", "textures/menu/mainmenu_figma_pink_blur.png");
    protected static final GuiShapeRenderer guiShapeRenderer16;
    protected static final FontRenderer fontRenderer1;
    protected static final FontRenderer.Face face1;
    protected static final FontRenderer.Face face12;
    protected static final int count121 = -15852762;
    protected static final int count122 = -1546916;
    protected final Screen screen5;
    protected float ratio144 = -1.0F;
    protected float ratio145 = -1.0F;
    protected float ratio146;
    protected boolean enabled39;
    private long stamp18;
    protected final Map table11 = new HashMap();
    private List entries14 = new ArrayList();
    private List entries15 = new ArrayList();
    protected final List entries16 = new ArrayList();
    private String label121;
    private float ratio147;
    private float ratio148;
    private float ratio149;
    private String label123 = "";
    protected static final float ratio150 = 374.0F;
    protected static final float ratio151 = 1172.0F;
    protected static final float ratio152 = 1546.0F;
    protected static final float ratio153 = 150.0F;
    protected static final float ratio154 = 44.0F;
    private BaseMenuScreen.Scroll scroll1;
    private float ratio155;
    private float ratio156;
    private float ratio157;
    private float ratio158;
    protected static final float ratio159 = 1240.0F;
    protected static final float ratio160 = 712.0F;
    protected static final float ratio161 = 340.0F;
    protected static final float ratio162 = 184.0F;
    protected static final float ratio163 = 76.0F;
    protected static final float ratio164 = 260.0F;
    protected static final int count123 = -11870592;
    protected static final int count124 = -674492;
    protected static final int count125 = -495247;
    private static final String[] labelArray12;
    private static final String[] labelArray13;
    private float ratio165 = 1.0F;
    private float ratio166;
    private int count126 = -1;
    private Screen screen6;

    protected BaseMenuScreen(Component component, Screen screen) {
        super(component);
        this.screen5 = screen;
    }

    protected abstract void drawPanel(GuiGraphicsExtractor graphics, float f, long l);

    @Override
    public void added() {
        super.added();
        this.ratio146 = 0.0F;
        this.enabled39 = false;
        this.stamp18 = 0L;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        if (this.minecraft.level != null) {
            super.extractBackground(graphics, i, i2, f);
        }
    }

    protected boolean inWorld() {
        return this.minecraft.level != null;
    }

    private static float compute13(float f) {
        float obj = 1.0F - Math.max(0.0F, Math.min(1.0F, f));
        return 1.0F - obj * obj * obj;
    }

    protected boolean themed() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        if (!this.themed()) {
            this.render28(graphics, i, i2);
        } else {
            boolean obj = UiDrawing.enabled49;
            UiDrawing.enabled49 = true;
            UiDrawing.draw5();

            try {
                this.render28(graphics, i, i2);
            } finally {
                UiDrawing.enabled49 = obj;
            }
        }
    }

    private void render28(GuiGraphicsExtractor graphics, int i, int i2) {
        long obj = System.nanoTime();
        float f = this.stamp18 == 0L ? 0.016F : Math.min(0.1F, (float)(obj - this.stamp18) / 1.0E9F);
        this.stamp18 = obj;
        boolean flag = this.screen6 != null || this.themed() && this.screen5 instanceof MainMenuScreen;
        this.ratio146 = Math.max(0.0F, Math.min(1.0F, this.ratio146 + (this.enabled39 ? -1 : 1) * f / (this.enabled39 && flag ? 0.2F : (this.themed() ? 0.34F : 0.26F))));
        if (this.enabled39 && this.ratio146 == 0.0F) {
            Screen obj4 = this.screen6 != null ? this.screen6 : this.screen5;
            this.screen6 = null;
            if (obj4 instanceof MainMenuScreen) {
                MainMenuScreen.arriving(this.count126, true);
            }

            this.minecraft.gui.setScreen(obj4);
        } else {
            float obj2 = this.themed() ? compute13(this.ratio146) : MenuTheme.smooth(this.ratio146);
            float f2 = this.zoom();
            if (this.themed()) {
                UiDrawing.process40(f);
                MenuTheme.updateGlassBoost(f);
                MenuTheme.updateParallax(graphics, i, i2, f);
                float blur = Math.max(0.65F, MenuBackdropSettings.INSTANCE.blur);
                if (!this.inWorld()) {
                    if (this instanceof MultiplayerScreen || this instanceof WorldSelectionScreen) MenuTheme.background(graphics, 0.85F);
                    else guiShapeRenderer16.render190(graphics, FIGMA_BACKGROUND, 0.0F, 0.0F, graphics.guiWidth(), graphics.guiHeight(), 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
                    if (this instanceof MultiplayerScreen || this instanceof WorldSelectionScreen) graphics.fill(0,0,graphics.guiWidth(),graphics.guiHeight(),0x6412070B);
                }

                boolean obj3 = ThemeManager.INSTANCE.mode() == 2;
                float dim = MenuBackdropSettings.INSTANCE.dim;
                float f4 = light() ? 0.05F + 0.4F * dim : 0.08F + 0.55F * dim;
                if (!light()) {
                    float var14x = obj3 ? 0.25F : 0.55F;
                }

                // The Figma color treatment, blur, and dimming are in the texture.
            } else if (!this.inWorld()) {
                MenuTheme.background(graphics, MenuBackdropSettings.INSTANCE.blur);
                MenuTheme.shade(graphics, 0.55F * obj2, 0.6F * obj2, 0.85F * obj2);
            }

            MenuTheme.Layout obj5 = MenuTheme.layout(graphics.guiWidth(), graphics.guiHeight());
            MenuTheme.begin(graphics, obj5);
            this.ratio144 = 960.0F + (obj5.x(i) - 960.0F) / f2;
            this.ratio145 = 540.0F + (obj5.y(i2) - 540.0F) / f2;
            float f3 = guiShapeRenderer16.opacity();
            this.ratio165 = f3;
            this.ratio166 = this.themed() ? (1.0F - obj2) * 16.0F : 0.0F;
            guiShapeRenderer16.draw41(f3 * obj2);
            graphics.pose().translate(960.0F, 540.0F);
            graphics.pose().scale(f2, f2);
            graphics.pose().translate(-960.0F, -540.0F + (this.themed() ? (1.0F - obj2) * 16.0F : 0.0F));
            this.entries15 = new ArrayList();
            this.label121 = null;
            this.drawPanel(graphics, f, obj);
            this.render27(graphics, f);
            this.entries14 = this.entries15;
            guiShapeRenderer16.draw41(f3);
            MenuTheme.end(graphics);
        }
    }

    protected int frost() {
        return this.inWorld() ? -435483372 : -1727329004;
    }

    protected void card(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, float f6) {
        UiDrawing.glass(graphics, f, f2, f3, f4, f5, MenuTheme.mix(this.frost(), this.inWorld() ? -266986972 : -1206511068, f6));
    }

    protected float headerY() {
        return 150.0F;
    }

    protected void header(GuiGraphicsExtractor graphics, String str, String str2, float f) {
        float obj = this.headerY();
        float f2 = obj + 2.0F;
        float f3 = this.hover("back", 374.0F, f2, 40.0F, 40.0F, f);
        this.card(graphics, 374.0F, f2, 40.0F, 40.0F, 10.0F, f3);
        UiDrawing.icon(graphics, "back", 386.5F - f3 * 1.5F, f2 + 12.5F, 15.0F, UiDrawing.mix(UiDrawing.white(0.85F), MenuTheme.accent(), f3));
        this.clickable(374.0F, f2, 40.0F, 40.0F, makeRunnable310(this), null);
        boolean flag = str2 != null && !str2.isEmpty();
        float f4 = obj + 22.0F;
        UiDrawing.text(graphics, UiDrawing.face17, str, 428.0F, flag ? f4 - 8.0F : f4, 24.0F, UiDrawing.white(0.97F));
        if (flag) {
            UiDrawing.measure11(graphics, "page.subtitle." + this.getClass().getSimpleName(), UiDrawing.face15, str2, 428.0F, f4 + 16.0F, 11.0F, UiDrawing.white(0.45F));
        }
    }

    protected static float buttonWidth(String str, String str2) {
        return 28 + (str == null ? 0 : 20) + UiDrawing.width(UiDrawing.face16, str2, 12.0F);
    }

    protected float button(
        GuiGraphicsExtractor graphics, String str, float f, float f2, String str2, String str3, int i, boolean flag, float f3, Runnable task
    ) {
        float obj = buttonWidth(str2, str3);
        float f4 = flag ? this.hover(str, f, f2, obj, 34.0F, f3) : this.animate(str, 0.0F, f3, 16.0F);
        float f5 = this.animate(str + ".usable", flag ? 1.0F : 0.0F, f3, 10.0F);
        float f6 = this.animate(str + ".press", 0.0F, f3, 9.0F);
        float f7 = guiShapeRenderer16.opacity();
        guiShapeRenderer16.draw41(f7 * (0.4F + 0.6F * f5));
        if (i == 1 && ThemeManager.INSTANCE.glow()) {
            guiShapeRenderer16.render186(graphics, f - 6.0F, f2 - 6.0F, obj + 12.0F, 46.0F, 10.0F, MenuTheme.computeIndex11(MenuTheme.accent(), (0.35F + 0.15F * f4) * f5), 3);
        }

        float obj2 = 1.0F + 0.035F * MenuTheme.smooth(f4) - 0.07F * (float)Math.sin(Math.PI * Math.min(1.0F, f6));
        graphics.pose().pushMatrix();
        graphics.pose().translate(f + obj * 0.5F, f2 + 17.0F);
        graphics.pose().scale(obj2, obj2);
        graphics.pose().translate(-f - obj * 0.5F, -f2 - 17.0F);
        if (i == 0) {
            MenuTheme.frostedGlass(graphics, f, f2, obj, 34.0F, 8.0F, 0, -1, false);
        }

        UiDrawing.measure6(graphics, f, f2, 34.0F, str2, str3, i, obj, f4, 12.0F);
        graphics.pose().popMatrix();
        guiShapeRenderer16.draw41(f7);
        if (flag && task != null) {
            this.clickable(f, f2, obj, 34.0F, makeRunnable311(this, str, task), null);
        }

        return obj;
    }

    protected static float stagger(float f, int i) {
        return MenuTheme.smooth(f * 1.6F - i * 0.15F);
    }

    protected void entrance(GuiGraphicsExtractor graphics, float f, Runnable task) {
        float obj = guiShapeRenderer16.opacity();
        guiShapeRenderer16.draw41(obj * f);
        graphics.pose().pushMatrix();
        graphics.pose().translate(0.0F, (1.0F - f) * 10.0F);
        task.run();
        graphics.pose().popMatrix();
        guiShapeRenderer16.draw41(obj);
    }

    protected void search(GuiGraphicsExtractor graphics, MenuTextField menuTextField, float f, float f2, float f3, float f4, long l) {
        menuTextField.enabled44 = true;
        menuTextField.draw(graphics, f, f2, f3, 34.0F, f4, l);
    }

    protected void panel(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        MenuTheme.glass(graphics, f, f2, f3, f4, 28.0F, this.inWorld() ? -301199596 : -653521132);
    }

    protected float animate(String str, float f, float f2, float f3) {
        float obj = MenuTheme.approach((Float)this.table11.getOrDefault(str, f == 1.0F ? 0.0F : f), f, f2, f3);
        this.table11.put(str, obj);
        return obj;
    }

    protected void animateSet(String str, float f) {
        this.table11.put(str, f);
    }

    protected float hover(String str, float f, float f2, float f3, float f4, float f5) {
        boolean obj = !this.enabled39 && MenuTheme.inside(this.ratio144, this.ratio145, f, f2, f3, f4);
        return this.animate(str, obj ? 1.0F : 0.0F, f5, 16.0F);
    }

    protected void clickable(float f, float f2, float f3, float f4, Runnable task, Runnable task2) {
        this.entries15.add(new BaseMenuScreen.Region(f, f2, f3, f4, task, task2));
    }

    protected void button(
        GuiGraphicsExtractor graphics,
        String str,
        float f,
        float f2,
        float f3,
        float f4,
        String str2,
        IconRenderer.Set set,
        int i,
        boolean flag,
        boolean flag2,
        float f5,
        Runnable task
    ) {
        float obj = flag2 ? this.hover(str, f, f2, f3, f4, f5) : this.animate(str, 0.0F, f5, 16.0F);
        float f6 = guiShapeRenderer16.opacity();
        if (!flag2) {
            guiShapeRenderer16.draw41(f6 * 0.4F);
        }

        if (flag) {
            guiShapeRenderer16.render191(graphics, f, f2, f3, f4, 14.0F, MenuTheme.computeIndex12(obj));
        } else {
            guiShapeRenderer16.render191(graphics, f, f2, f3, f4, 14.0F, MenuTheme.mix(352321535, 620756991, obj));
        }

        int obj2 = flag ? -15852762 : -657672;
        float f7 = fontRenderer1.width(face1, str2, 14.0F);
        float f8 = i > 0 ? 22.0F : 0.0F;
        float f9 = f + (f3 - f7 - f8) * 0.5F;
        if (i > 0) {
            guiShapeRenderer16.icon(graphics, set, i, f9, f2 + f4 * 0.5F - 8.0F, 16.0F, obj2);
        }

        MenuTheme.text(graphics, face1, str2, f9 + f8, f2 + f4 * 0.5F + 5.0F, 14.0F, obj2);
        guiShapeRenderer16.draw41(f6);
        if (flag2 && task != null) {
            this.clickable(f, f2, f3, f4, task, null);
        }
    }

    protected void iconButton(
        GuiGraphicsExtractor graphics,
        String str,
        float f,
        float f2,
        float f3,
        IconRenderer.Set set,
        int i,
        int i2,
        int i3,
        String str2,
        float f4,
        float f5,
        Runnable task
    ) {
        float obj = f4 > 0.5F ? this.hover(str, f, f2, f3, f3, f5) : this.animate(str, 0.0F, f5, 16.0F);
        if (!(f4 <= 0.01F)) {
            float obj2 = guiShapeRenderer16.opacity();
            guiShapeRenderer16.draw41(obj2 * f4);
            if (obj > 0.01F) {
                guiShapeRenderer16.render191(graphics, f, f2, f3, f3, 9.0F, MenuTheme.computeIndex11(i3, 0.14F * obj));
            }

            float obj3 = Math.round(f3 * 0.55F);
            guiShapeRenderer16.icon(graphics, set, i, f + (f3 - obj3) * 0.5F, f2 + (f3 - obj3) * 0.5F, obj3, MenuTheme.mix(i2, i3, obj));
            guiShapeRenderer16.draw41(obj2);
            if (str2 != null && obj > 0.5F) {
                this.showTooltip(str2, f + f3 * 0.5F, f2 - 8.0F);
            }

            if (f4 > 0.5F && task != null) {
                this.clickable(f, f2, f3, f3, task, null);
            }
        }
    }

    protected void showTooltip(String str, float f, float f2) {
        this.label121 = str;
        this.ratio147 = f;
        this.ratio148 = f2;
    }

    private void render27(GuiGraphicsExtractor graphics, float f) {
        if (this.label121 != null) {
            this.label123 = this.label121;
        }

        this.ratio149 = MenuTheme.approach(this.ratio149, this.label121 != null ? 1.0F : 0.0F, f, 18.0F);
        if (!(this.ratio149 < 0.01F) && !this.label123.isEmpty()) {
            float obj = guiShapeRenderer16.opacity();
            float f2 = fontRenderer1.width(MenuTheme.face13, this.label123, 12.0F) + 24.0F;
            guiShapeRenderer16.draw41(obj * this.ratio149);
            float f3 = this.ratio148 - 30.0F + (1.0F - this.ratio149) * 5.0F;
            MenuTheme.glass(graphics, this.ratio147 - f2 * 0.5F, f3, f2, 30.0F, 10.0F, -233827560);
            MenuTheme.centeredText(graphics, this.label123, this.ratio147, f3 + 19.5F, 12.0F, -657672);
            guiShapeRenderer16.draw41(obj);
        }
    }

    protected void backButton(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5) {
        float obj = this.hover("back", f, f2, f3, f4, f5);
        guiShapeRenderer16.render191(graphics, f, f2, f3, f4, 14.0F, MenuTheme.mix(318767103, 587202559, obj));
        graphics.pose().pushMatrix();
        graphics.pose().translate(f + f3 * 0.5F - 27.0F - obj * 3.0F, f2 + f4 * 0.5F);
        graphics.pose().rotate((float) Math.PI);
        guiShapeRenderer16.icon(graphics, "menu-arrow", -7.0F, -7.0F, 14.0F, -657672);
        graphics.pose().popMatrix();
        MenuTheme.text(graphics, face1, "Назад", f + f3 * 0.5F - 11.0F, f2 + f4 * 0.5F + 6.0F, 15.0F, -657672);
        this.clickable(f, f2, f3, f4, makeRunnable312(this), null);
    }

    protected void title(GuiGraphicsExtractor graphics, String str, String str2, float f, float f2, float f3) {
        MenuTheme.text(graphics, face12, str, f, f3, 28.0F, -657672);
        if (str2 != null && !str2.isEmpty()) {
            MenuTheme.text(graphics, str2, f2 - fontRenderer1.width(MenuTheme.face13, str2, 13.0F), f3, 13.0F, -7432797);
        }
    }

    protected static void spinner(GuiGraphicsExtractor graphics, float f, float f2, float f3, int i, long l) {
        float obj = (float)l / 1.0E9F * 1.4F;

        for (int i2 = 0; i2 < 8; i2++) {
            double obj2 = i2 / 8.0 * Math.PI * 2.0;
            float f4 = (float)(((obj - i2 / 8.0) % 1.0 + 1.0) % 1.0);
            float f5 = f3 * 0.42F;
            guiShapeRenderer16.dot(
                graphics,
                f + (float)Math.cos(obj2) * f3 - f5 / 2.0F,
                f2 + (float)Math.sin(obj2) * f3 - f5 / 2.0F,
                f5,
                MenuTheme.computeIndex11(i, 0.25F + 0.75F * (1.0F - f4))
            );
        }
    }

    protected void emptyNote(GuiGraphicsExtractor graphics, IconRenderer.Set set, int i, String str, float f, float f2, float f3, long l) {
        if (!(f3 <= 0.01F)) {
            float obj = MenuTheme.smooth(f3);
            float f4 = guiShapeRenderer16.opacity();
            float f5 = (float)Math.sin(l / 1.0E9 * 2.2) * 3.0F;
            guiShapeRenderer16.draw41(f4 * obj);
            guiShapeRenderer16.icon(graphics, set, i, f - 15.0F, f2 - 36.0F + (1.0F - obj) * 12.0F + f5, 30.0F, -10590861);
            MenuTheme.centeredText(graphics, str, f, f2 + 20.0F + (1.0F - obj) * 12.0F, 16.0F, -7432797);
            guiShapeRenderer16.draw41(f4);
        }
    }

    protected static float component(GuiGraphicsExtractor graphics, Component component2, float f, float f2, float f3, int i, float f4) {
        TextWrapAccumulator textWrapAccumulator = new TextWrapAccumulator(i, f, f4, graphics, f2, f3);
        StringDecomposer.iterateFormatted(component2, Style.EMPTY, makeFormattedCharSink5(i, textWrapAccumulator));
        textWrapAccumulator.flush();
        return textWrapAccumulator.ratio141 - f;
    }

    protected void scrollbar(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, BaseMenuScreen.Scroll scroll) {
        if (!(f4 <= f3)) {
            float obj = Math.max(36.0F, f3 * f3 / f4);
            float f5 = f2 + (f3 - obj) * scroll.ratio142 / (f4 - f3);
            float f6 = Math.max(
                this.scroll1 == scroll ? 1.0F : 0.0F, this.hover("scrollbar:" + System.identityHashCode(scroll), f - 6.0F, f2, 15.0F, f3, 0.016F)
            );
            float f7 = 3.0F + 2.0F * f6;
            guiShapeRenderer16.render191(graphics, f - (f7 - 3.0F) * 0.5F, f2, f7, f3, f7 * 0.5F, 352321535);
            guiShapeRenderer16.render191(graphics, f - (f7 - 3.0F) * 0.5F, f5, f7, obj, f7 * 0.5F, MenuTheme.computeIndex11(MenuTheme.accent(), 0.7F + 0.3F * f6));
            this.clickable(f - 6.0F, f2, 15.0F, f3, makeRunnable313(this, scroll, f2, f3, f4, obj), null);
        }
    }

    private void process33(float f) {
        BaseMenuScreen.Scroll obj = this.scroll1;
        if (obj != null) {
            float obj2 = Math.max(36.0F, this.ratio156 * this.ratio156 / this.ratio157);
            float f2 = (f - this.ratio158 - this.ratio155) / Math.max(1.0F, this.ratio156 - obj2);
            obj.ratio143 = Math.max(0.0F, Math.min(1.0F, f2)) * (this.ratio157 - this.ratio156);
            obj.ratio142 = obj.ratio143;
        }
    }

    public static String plural(int i, String str, String str2, String str3) {
        int obj = i % 100;
        int i2 = i % 10;
        if (obj >= 11 && obj <= 14) {
            return str3;
        } else {
            return i2 == 1 ? str : (i2 >= 2 && i2 <= 4 ? str2 : str3);
        }
    }

    protected static boolean light() {
        return ThemeManager.INSTANCE.light();
    }

    protected int winFill() {
        return this.inWorld() ? MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.96F) : MenuTheme.glassFill(0.6F, light() ? 0.94F : 0.88F);
    }

    protected void dialogGlass(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i) {
        MenuTheme.frostedGlass(graphics, f, f2, f3, f4, f5, this.winFill(), -1, false);
        guiShapeRenderer16.render191(graphics, f, f2, f3, f4, f5, i);
        guiShapeRenderer16.render191(graphics, f, f2, f3, f4, f5, this.winFill());
    }

    protected static int tint(float f) {
        return MenuTheme.computeIndex11(UiDrawing.computeIndex47(), f);
    }

    protected void window(GuiGraphicsExtractor graphics, String str, String str2, float f) {
        MenuTheme.frostedGlass(graphics, 340.0F, 184.0F, 1240.0F, 712.0F, 22.0F, this.winFill(), -1, false);
        guiShapeRenderer16.outline(graphics, 340.0F, 184.0F, 1240.0F, 712.0F, 22.0F, UiDrawing.line(), 1.0F);
        guiShapeRenderer16.render191(graphics, 341.0F, 260.0F, 1238.0F, 1.0F, 0.0F, UiDrawing.line());
        float f2 = this.hover("w.back", 364.0F, 203.0F, 38.0F, 38.0F, f);
        guiShapeRenderer16.render191(graphics, 364.0F, 203.0F, 38.0F, 38.0F, 10.0F, UiDrawing.mix(UiDrawing.computeIndex18(), tint(0.14F), 0.5F * f2));
        guiShapeRenderer16.outline(graphics, 364.0F, 203.0F, 38.0F, 38.0F, 10.0F, UiDrawing.line(), 1.0F);
        UiDrawing.icon(graphics, "back", 375.0F - f2 * 1.5F, 214.0F, 16.0F, UiDrawing.computeIndex47());
        this.clickable(364.0F, 203.0F, 38.0F, 38.0F, makeRunnable314(this), null);
        UiDrawing.text(graphics, UiDrawing.face16, str, 416.0F, 215.0F, 20.0F, UiDrawing.computeIndex47());
        if (str2 != null && !str2.isEmpty()) {
            UiDrawing.measure11(graphics, "w.sub." + this.getClass().getSimpleName(), UiDrawing.face15, str2, 416.0F, 236.0F, 12.0F, MenuTheme.sub());
        }
    }

    protected float wbutton(
        GuiGraphicsExtractor graphics,
        String str,
        float f,
        float f2,
        float f3,
        float f4,
        String str2,
        String str3,
        int i,
        boolean flag,
        float f5,
        Runnable task
    ) {
        float obj = (str2 == null ? 0 : 13 + (str3 == null ? 0 : 7)) + (str3 == null ? 0.0F : UiDrawing.width(UiDrawing.face16, str3, 12.5F));
        float f6 = f3 > 0.0F ? f3 : obj + 28.0F;
        float f7 = flag ? this.hover(str, f, f2, f6, f4, f5) : this.animate(str, 0.0F, f5, 16.0F);
        float f8 = this.animate(str + ".usable", flag ? 1.0F : 0.0F, f5, 10.0F);
        float f9 = guiShapeRenderer16.opacity();
        guiShapeRenderer16.draw41(f9 * (0.4F + 0.6F * f8));
        int i2;
        if (i == 1) {
            guiShapeRenderer16.render191(graphics, f, f2, f6, f4, 9.0F, UiDrawing.computeIndex30(f7));
            i2 = UiDrawing.computeIndex36();
        } else if (i == 2) {
            guiShapeRenderer16.render191(graphics, f, f2, f6, f4, 9.0F, MenuTheme.computeIndex11(-495247, 0.12F + 0.08F * f7));
            i2 = -495247;
        } else {
            guiShapeRenderer16.render191(graphics, f, f2, f6, f4, 9.0F, UiDrawing.mix(UiDrawing.computeIndex18(), tint(0.14F), 0.5F * f7));
            i2 = UiDrawing.computeIndex47();
        }

        float obj2 = f + (f6 - obj) / 2.0F;
        float f10 = f2 + f4 / 2.0F;
        if (str2 != null) {
            UiDrawing.icon(graphics, str2, obj2, f10 - 6.5F, 13.0F, i2);
            obj2 += 20.0F;
        }

        if (str3 != null) {
            UiDrawing.text(graphics, UiDrawing.face16, str3, obj2, f10, 12.5F, i2);
        }

        guiShapeRenderer16.draw41(f9);
        if (flag && task != null) {
            this.clickable(f, f2, f6, f4, task, null);
        }

        return f6;
    }

    protected static float wbuttonWidth(String str, String str2) {
        return (str == null ? 0 : 13 + (str2 == null ? 0 : 7)) + (str2 == null ? 0.0F : UiDrawing.width(UiDrawing.face16, str2, 12.5F)) + 28.0F;
    }

    protected void wfield(GuiGraphicsExtractor graphics, MenuTextField menuTextField, String str, float f, float f2, float f3, float f4, float f5, long l) {
        float obj = this.animate("wf." + System.identityHashCode(menuTextField), menuTextField.focused() ? 1.0F : 0.0F, f5, 16.0F);
        guiShapeRenderer16.render191(graphics, f, f2, f3, f4, 9.0F, UiDrawing.computeIndex18());
        guiShapeRenderer16.outline(graphics, f, f2, f3, f4, 9.0F, UiDrawing.mix(UiDrawing.line(), tint(0.45F), obj), 1.0F);
        UiDrawing.icon(graphics, str, f + 10.0F, f2 + f4 / 2.0F - 6.5F, 13.0F, UiDrawing.mix(MenuTheme.mute(), UiDrawing.computeIndex47(), obj));
        menuTextField.enabled45 = true;
        menuTextField.enabled44 = true;
        menuTextField.label148 = null;
        menuTextField.ratio182 = 12.0F;
        menuTextField.count139 = UiDrawing.computeIndex47();
        menuTextField.count140 = MenuTheme.mute();
        menuTextField.count141 = UiDrawing.computeIndex47();
        menuTextField.draw(graphics, f + 29.0F, f2, f3 - 36.0F, f4, f5, l);
    }

    protected static float wchip(GuiGraphicsExtractor graphics, String str, float f, float f2, int i) {
        float obj = UiDrawing.width(UiDrawing.face18, str, 10.0F) + 12.0F;
        guiShapeRenderer16.render191(graphics, f, f2 - 9.0F, obj, 18.0F, 5.0F, light() ? tint(0.08F) : MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.55F));
        UiDrawing.text(graphics, UiDrawing.face18, str, f + 6.0F, f2 + 0.5F, 10.0F, i);
        return obj;
    }

    protected static void wdetail(GuiGraphicsExtractor graphics, String str, String str2, float f, float f2, float f3, boolean flag, int i) {
        UiDrawing.text(graphics, UiDrawing.face15, str, f, f2, 12.5F, MenuTheme.sub());
        FontRenderer.Face face = flag ? UiDrawing.face18 : UiDrawing.face16;
        float f4 = flag ? 11.5F : 12.5F;
        UiDrawing.measure11(graphics, "wd." + str, face, str2, f + f3 - UiDrawing.width(face, str2, f4), f2, f4, i);
    }

    protected float wtabs(GuiGraphicsExtractor graphics, String str, String[] strings, String[] strings2, int i, float f, float f2, float f3, IntConsumer intConsumer) {
        float[] obj = new float[strings.length];
        float[] floats = new float[strings.length];
        float f4 = f;

        for (int i2 = 0; i2 < strings.length; i2++) {
            floats[i2] = 11.0F
                + UiDrawing.width(UiDrawing.face16, strings[i2], 12.0F)
                + (strings2 == null ? 0.0F : 7.0F + UiDrawing.width(UiDrawing.face18, strings2[i2], 10.5F))
                + 11.0F;
            obj[i2] = f4;
            f4 += floats[i2] + 6.0F;
            guiShapeRenderer16.render191(graphics, obj[i2], f2, floats[i2], 30.0F, 8.0F, UiDrawing.computeIndex18());
        }

        if (!this.table11.containsKey(str + ".px")) {
            this.table11.put(str + ".px", obj[i]);
            this.table11.put(str + ".pw", floats[i]);
        }

        float obj3 = this.animate(str + ".px", obj[i], f3, 14.0F);
        float f5 = this.animate(str + ".pw", floats[i], f3, 14.0F);
        guiShapeRenderer16.render191(graphics, obj3, f2, f5, 30.0F, 8.0F, VeylanceMenuStyle.ACCENT);

        for (int i3 = 0; i3 < strings.length; i3++) {
            float obj2 = Math.max(0.0F, 1.0F - Math.abs(obj3 - obj[i3]) / Math.max(1.0F, floats[i3]));
            float f6 = this.hover(str + ".h" + i3, obj[i3], f2, floats[i3], 30.0F, f3);
            float f7 = UiDrawing.text(
                graphics,
                UiDrawing.face16,
                strings[i3],
                obj[i3] + 11.0F,
                f2 + 15.0F,
                12.0F,
                UiDrawing.mix(UiDrawing.mix(MenuTheme.sub(), UiDrawing.computeIndex47(), f6), UiDrawing.computeIndex36(), obj2)
            );
            if (strings2 != null) {
                UiDrawing.text(
                    graphics,
                    UiDrawing.face18,
                    strings2[i3],
                    obj[i3] + 11.0F + f7 + 7.0F,
                    f2 + 15.5F,
                    10.5F,
                    UiDrawing.mix(MenuTheme.mute(), UiDrawing.computeIndex36(), obj2)
                );
            }

            this.clickable(obj[i3], f2, floats[i3], 30.0F, makeRunnable315(intConsumer, i3), null);
        }

        return f4 - 6.0F - f;
    }

    protected void switchTo(Screen screen) {
        if (!this.enabled39) {
            this.screen6 = screen;
            this.enabled39 = true;
        }
    }

    protected void chrome(GuiGraphicsExtractor graphics, int i, float f) {
        float obj = guiShapeRenderer16.opacity();
        guiShapeRenderer16.draw41(this.ratio165);
        graphics.pose().pushMatrix();
        graphics.pose().translate(0.0F, -this.ratio166);

        try {
            this.render26(graphics, i, f);
        } finally {
            graphics.pose().popMatrix();
            guiShapeRenderer16.draw41(obj);
        }
    }

    private void render26(GuiGraphicsExtractor graphics, int i, float f) {
        this.count126 = i;
    }

    protected void pageField(GuiGraphicsExtractor graphics, MenuTextField menuTextField, String str, float f, float f2, float f3, float f4, float f5, long l) {
        float obj = this.animate("pf." + System.identityHashCode(menuTextField), menuTextField.focused() ? 1.0F : 0.0F, f5, 16.0F);
        this.glass(graphics, f, f2, f3, f4, 11.0F);
        if (obj > 0.01F) {
            guiShapeRenderer16.outline(graphics, f, f2, f3, f4, 11.0F, MenuTheme.computeIndex11(VeylanceMenuStyle.ACCENT, 0.5F * obj), 1.0F);
        }

        UiDrawing.icon(graphics, str, f + 14.0F, f2 + f4 / 2.0F - 7.0F, 14.0F, UiDrawing.mix(MenuTheme.mute(), UiDrawing.computeIndex47(), obj));
        menuTextField.enabled45 = true;
        menuTextField.enabled44 = true;
        menuTextField.label148 = null;
        menuTextField.ratio182 = 12.5F;
        menuTextField.count139 = UiDrawing.computeIndex47();
        menuTextField.count140 = MenuTheme.mute();
        menuTextField.count141 = UiDrawing.computeIndex47();
        menuTextField.draw(graphics, f + 36.0F, f2, f3 - 46.0F, f4, f5, l);
    }

    protected int chromeFill() {
        return this.inWorld() ? MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.96F) : (light() ? -637534209 : -1206972137);
    }

    protected void glass(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5) {
        if (this.inWorld()) {
            guiShapeRenderer16.render191(graphics, f, f2, f3, f4, f5, this.chromeFill());
        } else {
            MenuTheme.frostedGlass(graphics, f, f2, f3, f4, f5, this.chromeFill(), -1, false);
        }
    }

    private void process34(int i) {
        Object obj = this.screen5 instanceof MainMenuScreen ? this.screen5 : this;
        switch (i) {
            case 0:
                if (!(this instanceof WorldSelectionScreen)) {
                    this.switchTo(new net.minecraft.client.gui.screens.worldselection.SelectWorldScreen((Screen)obj));
                }
                break;
            case 1:
                if (!(this instanceof MultiplayerScreen)) {
                    this.switchTo(new net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen((Screen)obj));
                }
                break;
            case 2:
                this.switchTo(new AccountScreen((Screen)obj));
                break;
            case 3:
                if (obj instanceof MainMenuScreen) {
                    MainMenuScreen.openPickerOnReturn();
                }

                this.switchTo((Screen)(obj == this ? this.screen5 : obj));
                break;
            case 4:
                this.switchTo(new OptionsScreen(this, this.minecraft.options));
                break;
            case 5:
                this.minecraft.stop();
        }
    }

    protected void pageTitle(GuiGraphicsExtractor graphics, String str, String str2) {
        UiDrawing.text(graphics, UiDrawing.face16, str, 120.0F, 233.5F, 30.0F, UiDrawing.computeIndex47());
        if (str2 != null && !str2.isEmpty()) {
            UiDrawing.measure11(graphics, "page.sub." + this.getClass().getSimpleName(), UiDrawing.face14, str2, 120.0F, 264.5F, 13.0F, MenuTheme.sub());
        }
    }

    protected float filters(
        GuiGraphicsExtractor graphics, String str, String[] strings, String[] strings2, int i, float f, float f2, float f3, IntConsumer intConsumer
    ) {
        float[] obj = new float[strings.length];
        float[] floats = new float[strings.length];
        float f4 = f + 4.0F;

        for (int i2 = 0; i2 < strings.length; i2++) {
            floats[i2] = 12.0F
                + UiDrawing.width(UiDrawing.face15, strings[i2], 12.0F)
                + (strings2 == null ? 0.0F : 8.0F + UiDrawing.width(UiDrawing.face18, strings2[i2], 10.5F))
                + 12.0F;
            obj[i2] = f4;
            f4 += floats[i2] + 4.0F;
        }

        float obj4 = f4 - f;
        this.glass(graphics, f, f2, obj4, 36.0F, 10.0F);
        if (!this.table11.containsKey(str + ".px")) {
            this.table11.put(str + ".px", obj[i]);
            this.table11.put(str + ".pw", floats[i]);
        }

        float obj2 = this.animate(str + ".px", obj[i], f3, 14.0F);
        float f5 = this.animate(str + ".pw", floats[i], f3, 14.0F);
        guiShapeRenderer16.render191(graphics, obj2, f2 + 4.0F, f5, 28.0F, 7.0F, MenuTheme.computeIndex11(VeylanceMenuStyle.ACCENT, 0.16F));

        for (int i3 = 0; i3 < strings.length; i3++) {
            float obj3 = Math.max(0.0F, 1.0F - Math.abs(obj2 - obj[i3]) / Math.max(1.0F, floats[i3]));
            float f6 = this.hover(str + ".h" + i3, obj[i3], f2 + 4.0F, floats[i3], 28.0F, f3);
            float f7 = UiDrawing.text(
                graphics,
                UiDrawing.face15,
                strings[i3],
                obj[i3] + 12.0F,
                f2 + 18.0F,
                12.0F,
                UiDrawing.mix(UiDrawing.mix(MenuTheme.sub(), UiDrawing.computeIndex47(), f6), UiDrawing.computeIndex47(), obj3)
            );
            if (strings2 != null) {
                UiDrawing.text(
                    graphics,
                    UiDrawing.face18,
                    strings2[i3],
                    obj[i3] + 12.0F + f7 + 8.0F,
                    f2 + 18.5F,
                    10.5F,
                    UiDrawing.mix(MenuTheme.mute(), VeylanceMenuStyle.ACCENT, obj3)
                );
            }

            this.clickable(obj[i3], f2 + 4.0F, floats[i3], 28.0F, makeRunnable321(intConsumer, i3), null);
        }

        return obj4;
    }

    protected float tool(
        GuiGraphicsExtractor graphics, String str, float f, float f2, String str2, String str3, String str4, int i, int i2, float f3, Runnable task
    ) {
        float obj = 14 + (str2 == null ? 0 : 22)
            + UiDrawing.width(i2 == 1 ? UiDrawing.face16 : UiDrawing.face15, str3, 12.5F)
            + (str4 == null ? 0.0F : 14.0F + UiDrawing.width(UiDrawing.face18, str4, 10.5F))
            + 16.0F;
        float f4 = f - obj;
        float f5 = this.hover(str, f4, f2, obj, 40.0F, f3);
        int i3;
        if (i2 == 1) {
            guiShapeRenderer16.render191(graphics, f4, f2, obj, 40.0F, 11.0F, UiDrawing.computeIndex30(f5));
            i3 = UiDrawing.computeIndex36();
        } else {
            this.glass(graphics, f4, f2, obj, 40.0F, 11.0F);
            if (f5 > 0.01F) {
                guiShapeRenderer16.render191(graphics, f4, f2, obj, 40.0F, 11.0F, tint(0.06F * f5));
            }

            i3 = UiDrawing.computeIndex47();
        }

        float obj2 = f4 + 14.0F;
        if (str2 != null) {
            UiDrawing.icon(graphics, str2, obj2, f2 + 13.0F, 14.0F, i2 == 1 ? i3 : MenuTheme.sub());
            obj2 += 22.0F;
        }

        float obj3 = obj2 + UiDrawing.text(graphics, i2 == 1 ? UiDrawing.face16 : UiDrawing.face15, str3, obj2, f2 + 20.0F, 12.5F, i3);
        if (str4 != null) {
            UiDrawing.text(graphics, UiDrawing.face18, str4, obj3 + 14.0F, f2 + 20.5F, 10.5F, i);
        }

        if (task != null) {
            this.clickable(f4, f2, obj, 40.0F, task, null);
        }

        return obj;
    }

    protected float zoom() {
        return this.themed() ? 1.0F : (0.94F + 0.06F * MenuTheme.smooth(this.ratio146)) * 1.25F;
    }

    protected float designX(double d) {
        return 960.0F + (MenuTheme.layout(this.width, this.height).x(d) - 960.0F) / this.zoom();
    }

    protected float designY(double d) {
        return 540.0F + (MenuTheme.layout(this.width, this.height).y(d) - 540.0F) / this.zoom();
    }

    protected boolean ready() {
        return !this.enabled39 && this.ratio146 >= 0.85F;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
        if (!this.ready()) {
            return true;
        }

        boolean obj = mouseButtonEvent.button() == 1;
        boolean flag2 = mouseButtonEvent.button() == 3;
        if (!obj && !flag2) {
            return false;
        }

        MenuTheme.Layout obj2 = MenuTheme.layout(this.width, this.height);
        float f = this.designX(mouseButtonEvent.x());
        float f2 = this.designY(mouseButtonEvent.y());
        MenuTextField menuTextField = null;

        for (MenuTextField menuTextField2 : (Iterable<MenuTextField>)(Object)(this.entries16)) {
            if (menuTextField2.contains(f, f2)) {
                menuTextField = menuTextField2;
            }
        }

        this.focus(obj ? menuTextField : null);
        if (menuTextField != null && obj) {
            menuTextField.press(f, flag);
            return true;
        }

        for (int i = this.entries14.size() - 1; i >= 0; i--) {
            BaseMenuScreen.Region obj4 = (BaseMenuScreen.Region)this.entries14.get(i);
            if (MenuTheme.inside(f, f2, obj4.x(), obj4.y(), obj4.width(), obj4.height())) {
                Runnable obj3 = obj ? obj4.left() : obj4.right();
                if (obj3 != null) {
                    if (obj) {
                        this.playClick();
                    }

                    obj3.run();
                    return true;
                }
            }
        }

        return this.clickedElsewhere(f, f2, obj, flag);
    }

    protected boolean clickedElsewhere(float f, float f2, boolean flag, boolean flag2) {
        return false;
    }

    protected void playClick() {
    }

    protected void focus(MenuTextField menuTextField) {
        for (MenuTextField menuTextField2 : (Iterable<MenuTextField>)(Object)(this.entries16)) {
            boolean obj = menuTextField2 == menuTextField;
            if (menuTextField2.focused() != obj) {
                menuTextField2.setFocused(obj);
                if (this.minecraft != null && this.minecraft.getWindow() != null && this.minecraft.textInputManager() != null) {
                    this.minecraft.onTextInputFocusChange(this, obj);
                }
            }
        }
    }

    protected MenuTextField focusedField() {
        for (MenuTextField menuTextField : (Iterable<MenuTextField>)(Object)(this.entries16)) {
            if (menuTextField.focused()) {
                return menuTextField;
            }
        }

        return null;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        if (this.scroll1 != null) {
            this.process33(this.designY(mouseButtonEvent.y()));
            return true;
        } else {
            MenuTextField obj = this.focusedField();
            return obj != null && obj.drag(this.designX(mouseButtonEvent.x()));
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        if (this.scroll1 != null) {
            this.scroll1 = null;
            return true;
        } else {
            MenuTextField obj = this.focusedField();
            return obj != null && obj.release();
        }
    }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        return this.scrolled(this.designX(d), this.designY(d2), d4);
    }

    protected boolean scrolled(float f, float f2, double d) {
        return false;
    }

    @Override
    public boolean charTyped(CharacterEvent characterEvent) {
        MenuTextField obj = this.focusedField();
        return obj != null && obj.charTyped(characterEvent) ? true : super.charTyped(characterEvent);
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        MenuTextField obj = this.focusedField();
        if (keyEvent.key() == 41) {
            if (obj != null) {
                this.focus(null);
            } else {
                this.onClose();
            }

            return true;
        } else if (keyEvent.key() == 43 && !this.entries16.isEmpty()) {
            this.focus(obj == null ? (MenuTextField)this.entries16.getFirst() : null);
            return true;
        } else if (obj != null && obj.keyPressed(keyEvent, this.minecraft)) {
            return true;
        } else if (obj != null && keyEvent.key() == 40 && this.submit()) {
            return true;
        } else {
            return obj == null && this.keyWithoutFocus(keyEvent) ? true : super.keyPressed(keyEvent);
        }
    }

    protected boolean submit() {
        return false;
    }

    protected boolean keyWithoutFocus(KeyEvent keyEvent) {
        return false;
    }

    @Override
    public boolean capturesInput() {
        return this.focusedField() != null;
    }

    @Override
    public boolean isInputCaptured() {
        return this.focusedField() != null || super.isInputCaptured();
    }

    @Override
    public void removed() {
        this.focus(null);
        super.removed();
    }

    @Override
    public void onClose() {
        this.focus(null);
        this.enabled39 = true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return this.inWorld();
    }

    private static void lmb_filters_0(IntConsumer intConsumer, int i) {
        intConsumer.accept(i);
    }

    private void lmb_chromeBody_1(int i) {
        this.process34(i);
    }

    private void lmb_chromeBody_0() {
        this.process34(2);
    }

    private static void lmb_wtabs_0(IntConsumer intConsumer, int i) {
        intConsumer.accept(i);
    }

    private void lmb_scrollbar_0(BaseMenuScreen.Scroll scroll, float f, float f2, float f3, float f4) {
        this.scroll1 = scroll;
        this.ratio155 = f;
        this.ratio156 = f2;
        this.ratio157 = f3;
        float f5 = f + (f2 - f4) * scroll.ratio142 / (f3 - f2);
        this.ratio158 = this.ratio145 >= f5 && this.ratio145 <= f5 + f4 ? this.ratio145 - f5 : f4 * 0.5F;
        this.process33(this.ratio145);
    }

    private static boolean lmb_component_0(int i, TextWrapAccumulator textWrapAccumulator, int i2, Style style, int i3) {
        if (i3 == 10) {
            i3 = 32;
        }

        int obj = style.getColor() != null ? 0xFF000000 | style.getColor().getValue() : i;
        boolean bold = style.isBold();
        if (obj != textWrapAccumulator.count120 || bold != textWrapAccumulator.enabled38) {
            textWrapAccumulator.flush();
            textWrapAccumulator.count120 = obj;
            textWrapAccumulator.enabled38 = bold;
        }

        if (!style.isObfuscated()) {
            textWrapAccumulator.stringBuilder1.appendCodePoint(i3);
        }

        return true;
    }

    private void lmb_button_0(String str, Runnable task) {
        this.table11.put(str + ".press", 1.0F);
        task.run();
    }

    public static Runnable makeRunnable310(BaseMenuScreen baseMenuScreen) {
        return () -> { baseMenuScreen.onClose(); };
    }

    public static Runnable makeRunnable311(BaseMenuScreen baseMenuScreen, String str, Runnable task) {
        return () -> { BaseMenuScreen.writeValue663(baseMenuScreen, str, task); };
    }

    public static Runnable makeRunnable312(BaseMenuScreen baseMenuScreen) {
        return () -> { baseMenuScreen.onClose(); };
    }

    public static FormattedCharSink makeFormattedCharSink5(int i, TextWrapAccumulator textWrapAccumulator) {
        return new BaseMenuScreen.FormattedCharSinkHandler3(i, textWrapAccumulator);
    }

    public static Runnable makeRunnable313(BaseMenuScreen baseMenuScreen, BaseMenuScreen.Scroll scroll, float f, float f2, float f3, float f4) {
        return () -> { BaseMenuScreen.writeValue664(baseMenuScreen, scroll, f, f2, f3, f4); };
    }

    public static Runnable makeRunnable314(BaseMenuScreen baseMenuScreen) {
        return () -> { baseMenuScreen.onClose(); };
    }

    public static Runnable makeRunnable315(IntConsumer intConsumer, int i) {
        return () -> { BaseMenuScreen.writeValue665(intConsumer, i); };
    }

    public static Runnable makeRunnable318(BaseMenuScreen baseMenuScreen) {
        return () -> { BaseMenuScreen.writeValue666(baseMenuScreen); };
    }

    public static Runnable makeRunnable320(BaseMenuScreen baseMenuScreen, int i) {
        return () -> { BaseMenuScreen.writeValue667(baseMenuScreen, i); };
    }

    public static Runnable makeRunnable321(IntConsumer intConsumer, int i) {
        return () -> { BaseMenuScreen.readINSTANCE17(intConsumer, i); };
    }

    public static void writeValue663(BaseMenuScreen baseMenuScreen, String str, Runnable task) {
        baseMenuScreen.lmb_button_0(str, task);
    }

    public static boolean readValue1032(int i, TextWrapAccumulator textWrapAccumulator, int i2, Style style, int i3) {
        return lmb_component_0(i, textWrapAccumulator, i2, style, i3);
    }

    public static void writeValue664(BaseMenuScreen baseMenuScreen, BaseMenuScreen.Scroll scroll, float f, float f2, float f3, float f4) {
        baseMenuScreen.lmb_scrollbar_0(scroll, f, f2, f3, f4);
    }

    public static void writeValue665(IntConsumer intConsumer, int i) {
        lmb_wtabs_0(intConsumer, i);
    }

    public static void writeValue666(BaseMenuScreen baseMenuScreen) {
        baseMenuScreen.lmb_chromeBody_0();
    }

    public static void writeValue667(BaseMenuScreen baseMenuScreen, int i) {
        baseMenuScreen.lmb_chromeBody_1(i);
    }

    public static void readINSTANCE17(IntConsumer intConsumer, int i) {
        lmb_filters_0(intConsumer, i);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer16 = instance;
        FontRenderer instance2 = FontRenderer.INSTANCE;
        fontRenderer1 = instance2;
        FontRenderer.Face sfMedium = FontRenderer.Face.SF_MEDIUM;
        face1 = sfMedium;
        FontRenderer.Face sfBold = FontRenderer.Face.SF_BOLD;
        face12 = sfBold;
        String[] strings = new String[]{"Одиночная", "Сетевая", "Аккаунты", "Фон", "Настройки", "Выход"};
        labelArray12 = strings;
        String[] strings2 = new String[]{"user", "globe", "users", "gallery", "sliders", "power"};
        labelArray13 = strings2;
    }

    public static final class FormattedCharSinkHandler3 implements FormattedCharSink {
        private final int capture0;
        private final TextWrapAccumulator capture1;

        public FormattedCharSinkHandler3(int i, TextWrapAccumulator textWrapAccumulator) {
            this.capture0 = i;
            this.capture1 = textWrapAccumulator;
        }

        @Override
        public boolean accept(int i, Style style, int i2) {
            return BaseMenuScreen.readValue1032(this.capture0, this.capture1, i, style, i2);
        }
    }

    public record Region(float x, float y, float width, float height, Runnable left, Runnable right) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, BaseMenuScreen.Region.class, "x;y;width;height;left;right", "1:x\n1:y\n1:width\n1:height\n1:left\n1:right");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, BaseMenuScreen.Region.class, "x;y;width;height;left;right", "1:x\n1:y\n1:width\n1:height\n1:left\n1:right");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, BaseMenuScreen.Region.class, "x;y;width;height;left;right", "1:x\n1:y\n1:width\n1:height\n1:left\n1:right");
        }
    }

    public static final class Scroll {
        public float ratio142;
        public float ratio143;

        protected Scroll() {
        }

        public void animate(float f) {
            this.ratio142 = MenuTheme.approach(this.ratio142, this.ratio143, f, 14.0F);
        }

        public void clamp(float f, float f2) {
            this.ratio143 = Math.max(0.0F, Math.min(this.ratio143, Math.max(0.0F, f - f2)));
        }

        public void reset() {
            this.ratio143 = 0.0F;
        }
    }
}
