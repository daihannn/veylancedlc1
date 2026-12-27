package ru.veylance.client.gui;
import ru.veylance.client.module.ActionSetting;
import ru.veylance.client.util.AvatarTextures;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.visuals.ClickGuiModule;
import ru.veylance.client.util.ClientChatService;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.ClientProfile;
import ru.veylance.client.util.ClientScreen;
import ru.veylance.client.module.ColorSetting;
import ru.veylance.client.module.visuals.HUDModule;
import ru.veylance.client.hud.HudEditorScreen;
import ru.veylance.client.hud.HudSettings;
import ru.veylance.client.util.InlineTextField;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModuleDescriptionCatalog;
import ru.veylance.client.util.ModulePreviewAnimator;
import ru.veylance.client.util.ModulePreviewSelection;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.ModuleSearch;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.api.VeylanceApiClient;
import ru.veylance.client.module.Setting;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.module.StringSetting;
import ru.veylance.client.util.ThemeManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.joml.Vector2f;
import ru.veylance.client.util.RecordSupport;

public class ClickGuiScreen extends Screen {
    public static final float ratio360 = 233.0F;
    public static final float ratio361 = 71.0F;
    public static float ratio362 = 330.0F;
    public static float ratio363 = 150.0F;
    public static float ratio364 = 1260.0F;
    public static float ratio365 = 780.0F;
    public static float ratio366;
    public static float ratio367;
    public static float ratio368;
    public static float ratio369;
    private static final float ratio370 = 14.0F;
    private static final float ratio371 = 10.0F;
    private static float ratio372;
    private float ratio373 = -1.0F;
    private float ratio374 = -1.0F;
    private static final ModuleCategory[] moduleCategoryArray;
    private static final String[] labelArray22;
    private static final String[] labelArray23;
    public static final int count230 = 5;
    public static final int count231 = 6;
    public static final int count232 = 7;
    public static final int count233 = 8;
    public static final int count234 = 9;
    public static final int count235 = 10;
    public static final int count236 = 11;
    public static final int count237 = 12;
    public static final int count238 = 13;
    public static final int count239 = 14;
    private static final String[] labelArray24;
    private static final String[] labelArray25;
    private final List entries34 = new ArrayList();
    private List entries35 = List.of();
    private final Map table26 = new HashMap();
    public final InlineTextField inlineTextField7;
    public int count240;
    private float ratio375;
    private boolean enabled72;
    private long stamp67;
    public float ratio376 = -1.0F;
    public float ratio377 = -1.0F;
    private float ratio378;
    private float ratio379;
    private float ratio380;
    private final Set tracked8 = new HashSet();
    private ClientModule clientModule1;
    private KeyBindSetting keyBindSetting1;
    private SliderSetting sliderSetting1;
    private float ratio381;
    private float ratio382;
    private ChoiceSetting choiceSetting1;
    private float ratio383;
    private float ratio384;
    private float ratio385;
    private float ratio386;
    private ChoiceSetting choiceSetting2;
    private static final float ratio387 = 28.0F;
    private float ratio388;
    private float ratio389;
    private float ratio390;
    private float ratio391;
    private long stamp68;
    private float ratio392;
    private float ratio393;
    private float ratio394;
    private float ratio395;
    private Runnable runnable2;
    private final ClickGuiColorPicker clickGuiColorPicker1;
    private Screen screen7;
    public static final float ratio396 = 1.0F;
    public static final float ratio397 = 1.26F;
    private MenuTheme.Layout layout4;
    private float ratio398 = 1.0F;
    private float ratio399;
    private float ratio400;
    private double coord6;
    private double coord7;
    private ClickGuiScreen.Confirm confirm1;
    private ClickGuiScreen.Confirm confirm3;
    private float ratio401;
    private int count241 = -1;
    private float ratio402 = 1.0F;
    private boolean enabled73;
    private static final int[] countArray8;
    private static final String[] labelArray26;
    private int count242 = -1;
    private int count243;
    private float ratio403;
    private long stamp69;
    private static final float ratio404 = 0.56F;
    private String label214;
    private static final String[] labelArray27;
    private final Map table27 = new HashMap();
    private final Map table28 = new HashMap();
    private boolean enabled74;
    private boolean enabled75;
    private String label215;
    private String label216 = "";
    private float ratio405;
    private float ratio406;
    private float ratio407;
    private static final Comparator comparator1;
    private static final float ratio408 = 392.0F;
    private ClientModule clientModule2;
    private ClientModule clientModule3;
    private long stamp70;
    private static final int[] countArray9;
    private final Map table29 = new HashMap();
    private float ratio409;
    private float ratio410;
    private float ratio411;
    private final float[] ratioArray26 = new float[4];
    private String label218;
    private final Map table30 = new HashMap();
    private final Map table31 = new HashMap();
    private InlineTextField inlineTextField8;
    private float ratio412 = 0.016F;
    private float ratio413;
    private long stamp71 = -1L;
    private float ratio414;
    private float ratio415;
    private float ratio416 = 1.0F;
    private int count244;
    public final ClientScreen cls_02281 = new ClientScreen(this);
    public Consumer consumer1;
    private float ratio417;
    private float ratio418 = 960.0F;
    private float ratio419 = 540.0F;
    private final Map table32 = new HashMap();
    private static final float ratio420 = 208.0F;
    private static final float ratio421 = 12.0F;
    private static final float ratio422 = 37.0F;
    private static final float ratio423 = 30.0F;
    private static final float ratio424 = 100.0F;
    private final float[] ratioArray27;
    private int count245;
    private int count246;
    private long stamp72;
    private float ratio425;
    private float ratio426;
    private float ratio427;
    private float ratio428;
    private static final float ratio429 = 0.45F;
    private static final float ratio430 = 244.0F;
    private static final float ratio431 = 16.0F;
    private static final float ratio432 = 194.0F;
    private static final float ratio433 = 620.0F;
    private static final float ratio434 = 46.0F;
    private static final float ratio435 = 32.0F;
    private static final float ratio436 = 2.0F;
    private static final int[] countArray10;
    private static final String[] labelArray28;
    private static final Identifier resourceId5;
    private final float[] ratioArray28;
    private final float[] ratioArray29;
    private final float[] ratioArray30;
    private final float[] ratioArray31;
    private final boolean[] enabledArray3;
    private ChoiceSetting choiceSetting3;
    private ClientModule clientModule4;
    private ClientModule clientModule5;
    private float ratio437;
    private float ratio438;
    private float ratio439;
    private static final float ratio440 = 14.0F;
    private static final String[] labelArray29;
    private String label219;
    private int count247;
    private static final String[][] labelArray30;
    private static final int[] countArray11;
    private static final float ratio441 = 96.0F;
    private ClientModule clientModule6;
    private float ratio442;
    private float ratio443;
    private float ratio444;
    private float ratio445;
    private float ratio446;
    private long stamp73;
    private boolean enabled76;
    private static final float ratio447 = 420.0F;
    private boolean enabled77;
    private float ratio448;
    private float ratio449;
    private float ratio450;
    private final float[] ratioArray32;
    private float ratio451;
    private int count248;
    private int count249;
    private int count250;
    private float ratio452;
    private long stamp74;
    private boolean enabled78;

    private static void process48(float f, float f2) {
        ratio364 = f;
        ratio365 = f2;
        ratio362 = 960.0F - f / 2.0F;
        ratio363 = 540.0F - f2 / 2.0F;
        ratio366 = ratio362 + 233.0F;
        ratio367 = ratio363 + 71.0F;
        ratio368 = ratio364 - 233.0F;
        ratio369 = ratio365 - 71.0F;
        ratio372 = (ratio368 - 28.0F - 10.0F) / 2.0F;
    }

    public ClickGuiScreen returningTo(Screen screen) {
        this.screen7 = screen;
        return this;
    }

    public ClickGuiScreen(int i) {
        this();
        this.count240 = Math.max(0, Math.min(15, i));
        this.inlineTextField7.text="";
    }

    public ClickGuiScreen() {
        super(Component.literal("Veylance"));

        this.ratioArray27 = new float[moduleCategoryArray.length];
        this.count245 = -2;
        this.count246 = -1;
        this.ratioArray28 = new float[moduleCategoryArray.length];
        this.ratioArray29 = new float[moduleCategoryArray.length];
        this.ratioArray30 = new float[moduleCategoryArray.length];
        this.ratioArray31 = new float[moduleCategoryArray.length];
        this.enabledArray3 = new boolean[moduleCategoryArray.length];
        this.label219 = "";
        this.ratio446 = 1.0F;
        this.ratioArray32 = new float[4];
        this.ratio451 = 200.0F;
        this.count248 = -2;
        this.count249 = 1;
        this.count250 = -1;
        ClickGuiSettings instance = ClickGuiSettings.INSTANCE;
        this.count240 = Math.max(0, Math.min(15, instance.category()));

        for (String str : (Iterable<String>)(Object)(instance.expandedModules())) {
            if (str.startsWith("sel.")) {
                String[] obj = str.split("[.]", 3);
                if (obj.length == 3) {
                    try {
                        this.table29.put(Integer.parseInt(obj[1]), obj[2]);
                    } catch (NumberFormatException numberFormatException) {
                    }
                }
            } else {
                this.tracked8.add(str);
            }
        }

        this.inlineTextField7 = new InlineTextField("Поиск модулей", 32, makeRunnable61(this));
        this.inlineTextField7.text=instance.moduleSearch();
                this.count244=isModulePage(this.count240)?moduleIndex(this.count240):instance.searchCategory();
        this.clickGuiColorPicker1 = new ClickGuiColorPicker(this);
        Map map = instance.scrolls();

        for (int i = 0; i < this.ratioArray28.length; i++) {
            this.ratioArray28[i] = this.ratioArray29[i] = (Float)map.getOrDefault("col." + i, 0.0F);
        }

        this.cls_02281.restoreScrolls(map);

    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int i, int i2, float f) {
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        boolean obj = this.inlineTextField7.focused || this.check32() || this.clickGuiColorPicker1.typing() || this.cls_02281.typing();
        if (obj != this.enabled78 && this.minecraft != null && this.minecraft.getWindow() != null && this.minecraft.textInputManager() != null) {
            this.enabled78 = obj;
            this.minecraft.onTextInputFocusChange(this, obj);
        }

        UiDrawing.ratio217 = 1.0F * ThemeManager.INSTANCE.fontSize() / 12.0F;
        UiDrawing.draw5(1);
        UiDrawing.process40(this.stamp67 == 0L ? 0.016F : Math.min(0.1F, (float)(System.nanoTime() - this.stamp67) / 1.0E9F));
        ClickGuiModule clickGuiModule = (ClickGuiModule)ModuleRegistry.INSTANCE.getByClass(ClickGuiModule.class);
        if (clickGuiModule != null) {
            clickGuiModule.process184();
        }

        UiDrawing.enabled49 = true;

        try {
            this.render71(graphics, i, i2, f);
        } finally {
            UiDrawing.ratio217 = 1.0F;
            UiDrawing.enabled49 = false;
        }
    }

    private void render71(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        long obj = System.nanoTime();
        float f2 = this.stamp67 == 0L ? 0.016F : Math.min(0.1F, (float)(obj - this.stamp67) / 1.0E9F);
        this.stamp67 = obj;
        this.ratio412 = f2;
        process48(1260.0F, 780.0F);
        this.ratio375 = Math.max(0.0F, Math.min(1.0F, this.ratio375 + (this.enabled72 ? -f2 / 0.14F : f2 / 0.22F)));
        if (this.enabled72 && this.ratio375 <= 0.0F) {
            this.minecraft.gui.setScreen(this.screen7);
        } else {
            float obj2 = UiDrawing.smooth(this.ratio375);
            ThemeManager instance = ThemeManager.INSTANCE;
            if (this.minecraft.level == null) {
                UiDrawing.guiShapeRenderer20.render190(graphics, net.minecraft.resources.Identifier.fromNamespaceAndPath("veylance", "textures/menu/mainmenu_figma_pink_blur.png"), 0.0F, 0.0F, graphics.guiWidth(), graphics.guiHeight(), 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);

            }

            this.coord6 = i;
            this.coord7 = i2;
            MenuTheme.Layout layout2 = MenuTheme.layout(graphics.guiWidth(), graphics.guiHeight());
            this.ratio418 = graphics.guiWidth() / (2.0F * layout2.scale());
            this.ratio419 = graphics.guiHeight() / (2.0F * layout2.scale());
            float f3 = Math.min(this.ratio419 / 420.0F, this.ratio418 / 878.0F);
            float f4 = Math.min(this.anim("gui.scale", ClickGuiSettings.INSTANCE.scale(), f2, 9.0F) * 1.10F, f3)
                * (0.96F + 0.04F * obj2);
            if (isModulePage(this.count240)) {
                this.count244 = moduleIndex(this.count240);
            }

            ModulePreviewSelection.setSelectedModuleId(null);
            ModulePreviewAnimator.INSTANCE.release();
            boolean figmaModules = true;
            float offsetX = 334F;
            this.ratio400 = -offsetX * f4;
            graphics.fillGradient(0, 0, graphics.guiWidth(), graphics.guiHeight(), MenuTheme.computeIndex11(328966, 0.3F * obj2), MenuTheme.computeIndex11(328966, 0.5F * obj2));
            MenuTheme.Layout layout3 = MenuTheme.layout(graphics.guiWidth(), graphics.guiHeight());
            MenuTheme.begin(graphics, layout3);
            graphics.pose().translate(960.0F, 540.0F);
            graphics.pose().scale(f4, f4);
            graphics.pose().translate(-960.0F + offsetX, -477.0F + (1.0F - obj2) * 10.0F);
            this.layout4 = layout3;
            this.ratio398 = f4;
            this.ratio399 = 63F + (1.0F - obj2) * 10.0F;
            this.process45(i, i2);
            float f5 = UiDrawing.guiShapeRenderer20.opacity();
            UiDrawing.guiShapeRenderer20.draw41(f5 * obj2);
            this.entries34.clear();
            if (this.minecraft.level != null) {
                WorldBlurRenderer.request();
            }

            UiDrawing.ratio216 = 1.0F;
            this.anim("win.opacity.user", instance.windowOpacity() / 100.0F, f2, 12.0F);
            if (figmaModules) {
                this.surface(graphics,106,130,1040,700,16);

            }
            this.render48(graphics, f2, obj);
            this.clickGuiColorPicker1.draw(graphics, f2, obj);
            this.render50(graphics, f2);
            this.render51(graphics, f2);
            this.render47(graphics, f2);
            UiDrawing.guiShapeRenderer20.draw41(f5);
            UiDrawing.guiShapeRenderer20.draw37();
            MenuTheme.end(graphics);
            this.entries35 = List.copyOf(this.entries34);
        }
    }

    private void process45(double d, double d2) {
        if (this.layout4 != null) {
            this.ratio376 = 960.0F + (this.layout4.x(d) + this.ratio400 - 960.0F) / this.ratio398;
            this.ratio377 = 540.0F + (this.layout4.y(d2) - 540.0F) / this.ratio398 - this.ratio399;
        }
    }

    public void confirm(ClickGuiScreen.Confirm confirm2) {
        this.confirm1 = confirm2;
        this.confirm3 = confirm2;
    }

    private void reset5(boolean flag) {
        ClickGuiScreen.Confirm obj = this.confirm1;
        this.confirm1 = null;
        if (flag && obj != null) {
            obj.onConfirm().run();
        }
    }

    public void floatPanel(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5) {
        this.floatPanel(graphics, f, f2, f3, f4, f5, 0.72F);
    }

    public void floatPanel(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, float f6) {
        boolean obj = ThemeManager.INSTANCE.mode() == 2;
        if (obj && this.minecraft.level != null && WorldBlurRenderer.ready()) {
            Vector2f obj2 = graphics.pose().transformPosition(f, f2, new Vector2f());
            Vector2f vector2f = graphics.pose().transformPosition(f + f3, f2 + f4, new Vector2f());
            float f7 = graphics.guiWidth();
            float f8 = graphics.guiHeight();
            UiDrawing.guiShapeRenderer20
                .render190(
                    graphics,
                    WorldBlurRenderer.TEXTURE_ID,
                    f,
                    f2,
                    f3,
                    f4,
                    f5,
                    obj2.x / f7,
                    vector2f.x / f7,
                    1.0F - obj2.y / f8,
                    1.0F - vector2f.y / f8,
                    -1,
                    false
                );
            UiDrawing.guiShapeRenderer20.render191(graphics, f, f2, f3, f4, f5, MenuTheme.computeIndex11(UiDrawing.computeIndex50(), f6));
        } else if (obj && this.minecraft.level == null) {
            MenuTheme.frostedGlass(graphics, f, f2, f3, f4, f5, MenuTheme.computeIndex11(UiDrawing.computeIndex50(), f6), -1, false);
        } else {
            UiDrawing.guiShapeRenderer20.render191(graphics, f, f2, f3, f4, f5, UiDrawing.computeIndex37());
        }

        UiDrawing.guiShapeRenderer20.outline(graphics, f, f2, f3, f4, f5, UiDrawing.line(), 1.25F);
    }

    private void render47(GuiGraphicsExtractor graphics, float f) {
        this.ratio401 = this.anim("confirm.shown", this.confirm1 != null ? 1.0F : 0.0F, f, 14.0F);
        if (this.confirm3 != null && !(this.ratio401 < 0.003F)) {
            ClickGuiScreen.Confirm obj = this.confirm3;
            float f2 = UiDrawing.smooth(this.ratio401);
            float f3 = UiDrawing.guiShapeRenderer20.opacity();
            UiDrawing.guiShapeRenderer20.draw41(f3 * f2);
            UiDrawing.guiShapeRenderer20.render191(graphics, ratio362, ratio363, ratio364, ratio365, UiDrawing.compute15(), MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.4F));
            if (this.confirm1 != null) {
                this.clickable(ratio362, ratio363, ratio364, ratio365, makeRunnable62(this), ((Runnable)(() -> { ClickGuiScreen.writeValue344(); })));
            }

            List obj2 = resolveList5(UiDrawing.face15, obj.text(), 12.0F, 300.0F);
            float f4 = 21 + (obj.icon() != null ? 34 : 0) + 21 + 5 + obj2.size() * 16 + 14 + (obj.card() != null ? 65 : 0) + 36 + 19;
            float f5 = 780.0F;
            float f6 = ratio363 + ratio365 / 2.0F - f4 / 2.0F + (1.0F - f2) * 10.0F;
            graphics.pose().pushMatrix();
            float f7 = 0.96F + 0.04F * f2;
            graphics.pose().translate(960.0F, f6 + f4 / 2.0F);
            graphics.pose().scale(f7, f7);
            graphics.pose().translate(-960.0F, -(f6 + f4 / 2.0F));
            UiDrawing.guiShapeRenderer20.render186(graphics, f5 - 12.0F, f6 - 6.0F, 384.0F, f4 + 24.0F, 22.0F, ThemeManager.INSTANCE.light() ? 570425344 : 1426063360, 3);
            this.floatPanel(graphics, f5, f6, 360.0F, f4, UiDrawing.compute15() - 6.0F);
            int i = obj.kind() == 3 ? UiDrawing.computeIndex49() : UiDrawing.computeIndex25();
            float f8 = f6 + 21.0F;
            if (obj.icon() != null) {
                UiDrawing.icon(graphics, obj.icon(), 950.0F, f8, 20.0F, i);
                f8 += 34.0F;
            }

            UiDrawing.measure8(graphics, UiDrawing.face16, obj.title(), 960.0F, f8 + 10.5F, 16.5F, UiDrawing.computeIndex47());
            float f11 = f8 + 26.0F;

            for (String str : (Iterable<String>)(Object)(obj2)) {
                UiDrawing.measure8(graphics, UiDrawing.face15, str, 960.0F, f11 + 8.0F, 12.0F, UiDrawing.computeIndex43());
                f11 += 16.0F;
            }

            float obj3 = f11 + 14.0F;
            if (obj.card() != null) {
                UiDrawing.guiShapeRenderer20.render191(graphics, f5 + 21.0F, obj3, 318.0F, 51.0F, 9.0F, UiDrawing.computeIndex18());
                UiDrawing.text(graphics, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, obj.card(), 13.0F, 294.0F), f5 + 32.0F, obj3 + 18.0F, 13.0F, UiDrawing.computeIndex47());
                if (obj.cardSub() != null) {
                    UiDrawing.text(
                        graphics, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, obj.cardSub(), 11.0F, 294.0F), f5 + 32.0F, obj3 + 34.0F, 11.0F, UiDrawing.computeIndex43()
                    );
                }

                obj3 += 65.0F;
            }

            float obj4 = this.hover("confirm.cancel", f5 + 21.0F, obj3, 156.0F, 36.0F, f);
            float f12 = this.hover("confirm.ok", f5 + 185.0F, obj3, 154.0F, 36.0F, f);
            UiDrawing.guiShapeRenderer20.render191(graphics, f5 + 21.0F, obj3, 156.0F, 36.0F, 9.0F, UiDrawing.mix(UiDrawing.computeIndex18(), UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.16F), 0.6F * obj4));
            UiDrawing.guiShapeRenderer20.outline(graphics, f5 + 21.0F, obj3, 156.0F, 36.0F, 9.0F, UiDrawing.line(), 1.0F);
            UiDrawing.measure8(graphics, UiDrawing.face15, "Отмена", f5 + 21.0F + 78.0F, obj3 + 18.0F, 13.0F, UiDrawing.computeIndex47());
            UiDrawing.guiShapeRenderer20.render191(graphics, f5 + 185.0F, obj3, 154.0F, 36.0F, 9.0F, UiDrawing.computeIndex30(f12));
            float f9 = UiDrawing.width(UiDrawing.face16, obj.action(), 13.0F) + (obj.actionIcon() != null ? 19 : 0);
            float f10 = f5 + 185.0F + (154.0F - f9) / 2.0F;
            if (obj.actionIcon() != null) {
                UiDrawing.icon(graphics, obj.actionIcon(), f10, obj3 + 12.0F, 12.0F, UiDrawing.computeIndex36());
            }

            UiDrawing.text(graphics, UiDrawing.face16, obj.action(), f10 + (obj.actionIcon() != null ? 19 : 0), obj3 + 18.0F, 13.0F, UiDrawing.computeIndex36());
            graphics.pose().popMatrix();
            if (this.confirm1 != null) {
                this.clickable(f5, f6, 360.0F, f4, ((Runnable)(() -> { ClickGuiScreen.writeValue345(); })), ((Runnable)(() -> { ClickGuiScreen.writeValue346(); })));
                this.clickable(f5 + 21.0F, obj3, 156.0F, 36.0F, makeRunnable63(this), null);
                this.clickable(f5 + 185.0F, obj3, 154.0F, 36.0F, makeRunnable64(this), null);
            }

            UiDrawing.guiShapeRenderer20.draw41(f3);
        } else if (this.confirm1 == null) {
            this.confirm3 = null;
        }
    }

    private static List resolveList5(FontRenderer.Face face, String str, float f, float f2) {
        ArrayList obj = new ArrayList();
        StringBuilder stringBuilder = new StringBuilder();

        for (String str2 : str.split(" ")) {
            String obj2 = stringBuilder.isEmpty() ? str2 : stringBuilder + " " + str2;
            if (!stringBuilder.isEmpty() && UiDrawing.width(face, obj2, f) > f2) {
                obj.add(stringBuilder.toString());
                stringBuilder = new StringBuilder(str2);
            } else {
                stringBuilder = new StringBuilder(obj2);
            }
        }

        if (!stringBuilder.isEmpty()) {
            obj.add(stringBuilder.toString());
        }

        return obj;
    }

    public void clickable(float f, float f2, float f3, float f4, Runnable task, Runnable task2) {
        this.entries34.add(new ClickGuiScreen.Region(f, f2, f3, f4, task, task2, null));
    }

    public void clickable(float f, float f2, float f3, float f4, Runnable task, Runnable task2, Runnable task3) {
        this.entries34.add(new ClickGuiScreen.Region(f, f2, f3, f4, task, task2, task3));
    }

    private void process43(int i, float f, float f2) {
        for (int i2 = this.entries34.size() - 1; i2 >= i; i2--) {
            ClickGuiScreen.Region obj = (ClickGuiScreen.Region)this.entries34.get(i2);
            float f3 = Math.max(obj.y(), f);
            float f4 = Math.min(obj.y() + obj.h(), f2);
            if (f4 <= f3) {
                this.entries34.remove(i2);
            } else if (f3 != obj.y() || f4 != obj.y() + obj.h()) {
                this.entries34.set(i2, new ClickGuiScreen.Region(obj.x(), f3, obj.w(), f4 - f3, obj.left(), obj.right(), obj.middle()));
            }
        }
    }

    public void resetAnim(String str, float f) {
        this.table26.put(str, f);
    }

    public float appear(String str, float f) {
        this.table26.putIfAbsent(str, 0.0F);
        return UiDrawing.smooth(this.anim(str, 1.0F, f, 9.0F));
    }

    public void appearing(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, float f4, float f5, Runnable task) {
        float obj = this.appear(str, f5);
        if (obj >= 0.999F) {
            task.run();
        } else {
            float obj2 = UiDrawing.guiShapeRenderer20.opacity();
            float f6 = 0.94F + 0.06F * obj;
            UiDrawing.guiShapeRenderer20.draw41(obj2 * obj);
            graphics.pose().pushMatrix();
            graphics.pose().translate(f + f3 / 2.0F, f2 + f4 / 2.0F + (1.0F - obj) * 8.0F);
            graphics.pose().scale(f6, f6);
            graphics.pose().translate(-f - f3 / 2.0F, -f2 - f4 / 2.0F);
            task.run();
            graphics.pose().popMatrix();
            UiDrawing.guiShapeRenderer20.draw41(obj2);
        }
    }

    public float anim(String str, float f, float f2, float f3) {
        if (!ThemeManager.INSTANCE.animations()) {
            this.table26.put(str, f);
            return f;
        } else {
            float obj = UiDrawing.approach((Float)this.table26.getOrDefault(str, f), f, f2, f3);
            this.table26.put(str, obj);
            return obj;
        }
    }

    public float hover(String str, float f, float f2, float f3, float f4, float f5) {
        return this.anim(str, !this.enabled72 && UiDrawing.check20(this.ratio376, this.ratio377, f, f2, f3, f4) ? 1.0F : 0.0F, f5, 16.0F);
    }

    private void reset6(int i) {
        if (i == 14) {
            this.process46();
            this.minecraft.gui.setScreen(new HudEditorScreen(this));
        } else if (i != this.count240 || !this.inlineTextField7.text.isBlank()) {
            this.clickGuiColorPicker1.close();
            this.count240 = i;
            if(isModulePage(i)) this.ratioArray28[moduleIndex(i)]=this.ratioArray29[moduleIndex(i)]=0;
            if(i==15) this.tracked8.add("open.doublejoiner");
            this.inlineTextField7.clear();
            this.inlineTextField7.focused = false;
            this.choiceSetting1 = null;
            this.choiceSetting3 = null;
            this.table26.keySet().removeIf(((Predicate)((_p0) -> ClickGuiScreen.readValue471((String)_p0))));
        }
    }

    public void pickColor(int i, float f, float f2, IntConsumer intConsumer) {
        float obj = Math.max(ratio362 + 8.0F, Math.min(f, ratio362 + ratio364 - 220.0F - 8.0F));
        float f3 = Math.max(ratio363 + 8.0F, Math.min(f2, ratio363 + ratio365 - 183.0F - 8.0F));
        this.clickGuiColorPicker1.open(i, obj, f3, intConsumer);
    }

    public void tooltip(String str, float f, float f2) {
        this.label215 = str;
        this.ratio405 = f;
        this.ratio406 = f2;
    }

    private void render51(GuiGraphicsExtractor graphics, float f) {
        if (this.label215 != null) {
            this.label216 = this.label215;
            this.enabled75 = this.enabled74;
        }

        this.enabled74 = false;
        this.ratio407 = UiDrawing.approach(this.ratio407, this.label215 != null ? 1.0F : 0.0F, f, 18.0F);
        this.label215 = null;
        if (!(this.ratio407 < 0.01F) && !this.label216.isEmpty()) {
            float obj = UiDrawing.guiShapeRenderer20.opacity();
            float f2 = UiDrawing.width(UiDrawing.face15, this.label216, 12.0F) + 20.0F;
            UiDrawing.guiShapeRenderer20.draw41(obj * this.ratio407);
            if (this.enabled75) {
                float obj3 = 960.0F + (960.0F - this.compute27()) - 8.0F;
                float f4 = this.ratio405 + 12.0F + (1.0F - this.ratio407) * -6.0F;
                if (f4 + f2 > obj3) {
                    f4 = this.ratio405 - f2 - 12.0F - 420.0F + 8.0F;
                }

                this.floatPanel(graphics, f4, this.ratio406 - 14.0F, f2, 28.0F, 8.0F);
                UiDrawing.text(graphics, UiDrawing.face15, this.label216, f4 + 10.0F, this.ratio406, 12.0F, UiDrawing.computeIndex47());
                UiDrawing.guiShapeRenderer20.draw41(obj);
            } else {
                float obj2 = this.ratio406 - 28.0F + (1.0F - this.ratio407) * 3.0F;
                float f3 = Math.max(this.compute27() + 8.0F + f2 / 2.0F, Math.min(960.0F + (960.0F - this.compute27()) - 8.0F - f2 / 2.0F, this.ratio405));
                if (obj2 < this.compute28() + 4.0F) {
                    obj2 = this.ratio406 + 34.0F;
                }

                this.floatPanel(graphics, f3 - f2 / 2.0F, obj2, f2, 28.0F, 8.0F);
                UiDrawing.measure8(graphics, UiDrawing.face15, this.label216, f3, obj2 + 14.0F, 12.0F, UiDrawing.computeIndex47());
                UiDrawing.guiShapeRenderer20.draw41(obj);
            }
        }
    }

    private static boolean check31(ClientModule clientModule) {
        return clientModule instanceof HUDModule || clientModule.getSettings().stream().anyMatch(((Predicate)((_p0) -> ((Setting)_p0).isVisible())));
    }

    private void reset7(String str) {
        if (!this.tracked8.remove(str)) {
            this.tracked8.add(str);
            this.label218 = str;
        } else if (str.equals(this.label218)) {
            this.label218 = null;
        }
    }

    private boolean check32() {
        return this.inlineTextField8 != null && this.inlineTextField8.focused;
    }

    private void reset3() {
        if (this.inlineTextField8 != null) {
            this.inlineTextField8.focused = false;
        }

        this.inlineTextField8 = null;
    }

    private String resolveLabel9(String str, String str2, float f) {
        double obj;
        try {
            obj = Double.parseDouble(str2.replace(',', '.'));
        } catch (NumberFormatException failure) {
            return str2;
        }

        int obj2 = str2.replace(',', '.').indexOf(46);
        int i = obj2 < 0 ? 0 : str2.length() - obj2 - 1;
        float f2 = this.anim(str, (float)obj, f, 16.0F);
        return Math.abs(f2 - obj) < Math.pow(10.0, -i) * 0.5 ? str2 : String.format(Locale.ROOT, "%." + i + "f", f2);

    }

    private void process44(float f, float f2) {
        this.ratio381 = this.ratio414 + (f - this.ratio414) * this.ratio416;
        this.ratio382 = f2 * this.ratio416;
    }

    private void process47(float f) {
        if (this.sliderSetting1 != null) {
            float obj = Math.max(0.0F, Math.min(1.0F, (f - this.ratio381) / this.ratio382));
            int i = this.sliderSetting1.getMax() - this.sliderSetting1.getMin();
            int i2 = Math.round(obj * i / this.sliderSetting1.getStep());
            this.sliderSetting1.setValue(this.sliderSetting1.getMin() + i2 * this.sliderSetting1.getStep());
        }
    }

    private void render50(GuiGraphicsExtractor graphics, float f) {
        this.ratio386 = UiDrawing.approach(this.ratio386, this.choiceSetting1 != null ? 1.0F : 0.0F, f, 18.0F);
        ChoiceSetting choiceSetting = this.choiceSetting1 != null ? this.choiceSetting1 : this.choiceSetting2;
        if (choiceSetting != null && !(this.ratio386 < 0.01F)) {
            List localizedOptions = choiceSetting.getLocalizedOptions();
            float f2 = Math.max(0.0F, localizedOptions.size() * 28.0F - 1.0F);
            float f3 = this.ratio394 - 4.0F;
            float f4 = this.compute26() - 8.0F - this.ratio384;
            float f5 = f3 - this.compute28() - 8.0F;
            boolean flag = f4 < f2 + 6.0F && f5 > f4;
            float f6 = Math.min(f2 + 6.0F, Math.max(6.0F, flag ? f5 : f4));
            this.ratio389 = f6;
            this.ratio391 = Math.max(0.0F, f2 - (f6 - 6.0F));
            int selectedIndex = choiceSetting.getSelectedIndex();
            if (this.ratio390 < 0.0F) {
                this.ratio390 = selectedIndex * 28.0F - (f6 - 6.0F - 28.0F) / 2.0F;
            }

            this.ratio390 = Math.clamp(this.ratio390, 0.0F, this.ratio391);
            float f7 = UiDrawing.smooth(this.ratio386);
            float f8 = UiDrawing.guiShapeRenderer20.opacity();
            UiDrawing.guiShapeRenderer20.draw41(f8 * f7);
            float f9 = (flag ? f3 - f6 : this.ratio384) - (1.0F - f7) * 4.0F;
            this.ratio388 = f9;
            WidgetDrawing.drawEditorPanel(graphics, this.ratio383, f9, this.ratio385, f6, 7.0F);
            graphics.pose().pushMatrix();
            graphics.pose().translate(this.ratio383, f9);
            WidgetDrawing.render148(graphics, this.ratio385, f6, 7.0F, this.stamp68, UiDrawing.accent());
            graphics.pose().popMatrix();
            if (this.choiceSetting1 != null) {
                this.clickable(this.ratio383, f9, this.ratio385, f6, ((Runnable)(() -> { ClickGuiScreen.writeValue349(); })), ((Runnable)(() -> { ClickGuiScreen.writeValue350(); })));
            }

            ScreenRectangle obj = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
            UiDrawing.guiShapeRenderer20.render185(graphics, this.ratio383, f9 + 3.0F, this.ratio385, f6 - 6.0F);
            int i = this.entries34.size();
            boolean flag2 = UiDrawing.check20(this.ratio376, this.ratio377, this.ratio383, f9 + 3.0F, this.ratio385, f6 - 6.0F);

            for (int i2 = 0; i2 < localizedOptions.size(); i2++) {
                float obj2 = f9 + 3.0F + i2 * 28.0F - this.ratio390;
                if (!(obj2 + 27.0F <= f9 + 3.0F) && !(obj2 >= f9 + f6 - 3.0F)) {
                    boolean obj3 = i2 == selectedIndex;
                    float f10 = flag2 ? this.hover("drop." + i2, this.ratio383 + 3.0F, obj2, this.ratio385 - 6.0F, 27.0F, f) : 0.0F;
                    float f11 = this.anim("drop.sel." + choiceSetting.getId() + "." + i2, obj3 ? 1.0F : 0.0F, f, 16.0F);
                    if (Math.max(f11, f10) > 0.01F) {
                        UiDrawing.guiShapeRenderer20.render191(graphics, this.ratio383 + 3.0F, obj2, this.ratio385 - 6.0F, 27.0F, 5.0F, UiDrawing.blendColor3(UiDrawing.computeIndex18(), Math.max(f11, 0.7F * f10)));
                    }

                    UiDrawing.text(
                        graphics,
                        UiDrawing.face15,
                        (String)localizedOptions.get(i2),
                        this.ratio383 + 10.0F,
                        obj2 + 13.5F,
                        12.0F,
                        UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), Math.max(f11, f10))
                    );
                    if (f11 > 0.01F) {
                        UiDrawing.icon(graphics, "check", this.ratio383 + this.ratio385 - 10.0F - 12.0F, obj2 + 7.5F, 12.0F, UiDrawing.blendColor3(UiDrawing.computeIndex47(), f11));
                    }

                    if (this.choiceSetting1 != null) {
                        this.clickable(this.ratio383 + 3.0F, obj2, this.ratio385 - 6.0F, 27.0F, makeRunnable65(this, choiceSetting, i2), null);
                    }
                }
            }

            UiDrawing.guiShapeRenderer20.draw40(obj);
            this.process43(i, f9 + 3.0F, f9 + f6 - 3.0F);
            if (this.ratio391 > 0.0F) {
                float obj4 = f6 - 6.0F;
                float f12 = Math.min(obj4, Math.max(16.0F, obj4 * obj4 / f2));
                float f13 = f9 + 3.0F + (obj4 - f12) * this.ratio390 / this.ratio391;
                UiDrawing.guiShapeRenderer20.render191(graphics, this.ratio383 + this.ratio385 - 3.0F, f13, 2.0F, f12, 1.0F, UiDrawing.mute());
            }

            UiDrawing.guiShapeRenderer20.draw41(f8);
        }
    }

    private float compute24(float f) {
        return this.ratio414 + (f - this.ratio414) * this.ratio416;
    }

    private float compute25(float f) {
        return this.ratio415 + (f - this.ratio415) * this.ratio416;
    }

    public void selectLayoutSection(int i) {
        this.reset6(i);
    }

    private float compute27() {
        return 960.0F - this.ratio418 / this.ratio398;
    }

    private float compute28() {
        return 540.0F - this.ratio419 / this.ratio398;
    }

    private float compute26() {
        return 540.0F + this.ratio419 / this.ratio398;
    }

    public void updateStandaloneMusicPointer(float x, float y) { this.ratio376 = x; this.ratio377 = y; }
    public void beginStandaloneMusic() { this.entries34.clear(); }
    public boolean clickStandaloneMusic(float x, float y) {
        for (int index = this.entries34.size() - 1; index >= 0; index--) {
            Region region = (Region)this.entries34.get(index);
            if (x >= region.x() && x <= region.x() + region.w() && y >= region.y() && y <= region.y() + region.h() && region.left() != null) {
                region.left().run(); return true;
            }
        }
        return false;
    }

    public void surface(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5) {
        ThemeManager instance = ThemeManager.INSTANCE;
        boolean musicMode = this.count240 == 10;
        int i = musicMode ? 2 : instance.mode();
        float f6 = UiDrawing.r(f5);
        float f7 = musicMode ? 1.0F : instance.blurStrength() / 100.0F;
        boolean flag = i == 2 && this.minecraft.level != null && WorldBlurRenderer.ready() && f7 > 0.01F;
        boolean outerPanel = f3 >= 1000 && f4 >= 650;
        if (flag && outerPanel) {
            Vector2f obj = graphics.pose().transformPosition(f, f2, new Vector2f());
            Vector2f vector2f = graphics.pose().transformPosition(f + f3, f2 + f4, new Vector2f());
            float f8 = graphics.guiWidth();
            float f9 = graphics.guiHeight();
            UiDrawing.guiShapeRenderer20
                .render190(
                    graphics,
                    WorldBlurRenderer.TEXTURE_ID,
                    f,
                    f2,
                    f3,
                    f4,
                    f6,
                    obj.x / f8,
                    vector2f.x / f8,
                    1.0F - obj.y / f9,
                    1.0F - vector2f.y / f9,
                    MenuTheme.computeIndex11(16777215, f7),
                    false
                );
        }
        int obj2 = switch (i) {
            case 1 -> flag ? -520553988 : -168232452;
            case 2 -> flag ? -2060241344 : -432851392;
            default -> -619901164;
        };
        float f10 = musicMode ? 0.60F : Math.min(1.0F, (Float)this.table26.getOrDefault("win.opacity.user", instance.windowOpacity() / 100.0F));

        if (!outerPanel) {
            // The world is already blurred behind the window. Reapplying it to each
            // control creates a bright fringe where two antialiased masks overlap.
            obj2 = i == 1 ? 0x10000000 : 0x08FFFFFF;
        }
        if (instance.preset()==6 && !musicMode) obj2=outerPanel?0xFF0D0F14:0xFF17191F;
        else if (i==1 && !musicMode) obj2=outerPanel?0xFFFFFFFF:0xFFF1F2F5;
        else if (i == 0) obj2 = outerPanel ? (instance.preset() == 4 ? 0xFF24262B : 0xFF000000)
            : (instance.preset() == 4 ? 0xFF2C2E34 : 0xFF111113);
        else obj2 = Math.round((obj2 >>> 24) * f10) << 24 | obj2 & 16777215;
        UiDrawing.guiShapeRenderer20.render191(graphics, f, f2, f3, f4, f6, obj2);
        
    }

    public int regionMark() {
        return this.entries34.size();
    }

    public void clipRegions(int i, float f, float f2) {
        this.process43(i, f, f2);
    }

    private List resolveList3(int i, String str) {
        ArrayList obj = new ArrayList();

        for (int category = 0; category < moduleCategoryArray.length; category++) {
            if (str.isBlank() && category != i) continue;
            for (ClientModule module : ModuleRegistry.INSTANCE.getModulesByCategory(moduleCategoryArray[category])) {
                if (ModuleSearch.matches(module, str)) obj.add(module);
            }
        }

        obj.sort(comparator1);
        return obj;
    }

    private void render46(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, int i) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(f, f2);
        graphics.pose().rotate((float) Math.PI * (1.0F - f4));
        UiDrawing.icon(graphics, "chevu", -f3 / 2.0F, -f3 / 2.0F, f3, i);
        graphics.pose().popMatrix();
    }

    private static boolean isModulePage(int page) { return page >= 0 && page < 5 || page == 15; }
    private static int moduleIndex(int page) { return page == 15 ? 5 : page; }

    private static int computeIndex53(int i) {
        return isModulePage(i) ? -1 : i;
    }

    private static int computeIndex54(float f) {
        return UiDrawing.blendColor3(UiDrawing.computeIndex47(), f);
    }

    private static String resolveLabel7(ClientModule clientModule) {
        for (int i = 0; i < moduleCategoryArray.length; i++) {
            if (moduleCategoryArray[i] == clientModule.getCategory()) {
                return labelArray28[i];
            }
        }

        return "Misc";
    }

    private static float interpolate5(float f, float f2, float f3, float f4, float f5, float f6) {
        float obj = (f + f2) / 2.0F;
        float f7 = 1.0F;
        if (f5 > 0.0F) {
            f7 *= 1.0F - f5 * (1.0F - UiDrawing.smooth(Math.clamp((obj - f3) / 36.0F, 0.0F, 1.0F)));
        }

        if (f6 > 0.0F) {
            f7 *= 1.0F - f6 * (1.0F - UiDrawing.smooth(Math.clamp((f4 - obj) / 64.0F, 0.0F, 1.0F)));
        }

        return f7;
    }

    private void render48(GuiGraphicsExtractor graphics, float f, long l) {
        int obj = this.inlineTextField7.text.isBlank() ? computeIndex53(this.count240) : -1;
        if (this.count245 == -2 || obj != this.count245) {
            if (this.count245 != -2) {
                this.count246 = this.count245;
                this.stamp72 = System.nanoTime();
            }

            this.count245 = obj;
        }

        float obj2 = Math.min(1.0F, (float)(System.nanoTime() - this.stamp72) / 1.0E9F / 0.45F);
        float f2 = obj2 < 0.5F ? 4.0F * obj2 * obj2 * obj2 : 1.0F - (float)Math.pow(-2.0F * obj2 + 2.0F, 3.0) / 2.0F;
        boolean flag = obj2 < 1.0F && this.count246 != this.count245 && ThemeManager.INSTANCE.animations();
        float f3 = UiDrawing.guiShapeRenderer20.opacity();
        this.clientModule4 = null;
        if (flag) {
            int obj3 = this.count240;
            int i = this.entries34.size();
            this.count240 = this.count246 < 0 ? (this.count244 == 5 ? 15 : this.count244) : this.count246;
            graphics.pose().pushMatrix();
            graphics.pose().translate(-f2 * 120.0F, 0.0F);
            UiDrawing.guiShapeRenderer20.draw41(f3 * (1.0F - f2));
            this.render49(graphics, f, l, false);
            graphics.pose().popMatrix();

            while (this.entries34.size() > i) {
                this.entries34.remove(this.entries34.size() - 1);
            }

            this.count240 = obj3;
        }

        graphics.pose().pushMatrix();
        if (flag) {
            graphics.pose().translate((1.0F - f2) * 120.0F, 0.0F);
            UiDrawing.guiShapeRenderer20.draw41(f3 * f2);
        }

        this.render49(graphics, f, l, true);
        graphics.pose().popMatrix();
        UiDrawing.guiShapeRenderer20.draw41(f3);
        this.render63(graphics, f, l);
        if (obj >= 5) {
            this.cls_02281.drawStatus(graphics, 834.0F);
        }

        this.renderFigmaSidebar(graphics);
        this.renderProfileActions(graphics);
        this.render70(graphics, f);
    }

    private void render49(GuiGraphicsExtractor graphics, float f, long l, boolean flag) {
        if (!isModulePage(this.count240) && this.inlineTextField7.text.isBlank()) {
            this.cls_02281.dropDown(graphics, this.count240, 194.0F, f, l);
        } else {
            this.render58(graphics, f, flag);
        }
    }

    private long saveResultUntil;
    private boolean savedProfile;

    private void renderProfileActions(GuiGraphicsExtractor graphics) {
        var profiles = ru.veylance.client.config.ConfigProfileStore.INSTANCE;
        String profile = profiles.active();
        boolean compact = true;
        if (!compact) {
        this.surface(graphics, 856, 140, 64, 40, 12);
        UiDrawing.measure8(graphics,UiDrawing.face16,"HUD",888,160,13,UiDrawing.computeIndex47());
        this.clickable(856,140,64,40,() -> this.reset6(14),null);
        }
        float profileX = compact ? 885 : 932;
        graphics.pose().pushMatrix();
        graphics.pose().translate(profileX-932,0);
        this.surface(graphics, 932, 140, compact ? 195 : 210, 48, 8);
        FigmaUi.icon(graphics,"file",946,157,14,14,UiDrawing.computeIndex47());
        UiDrawing.text(graphics,UiDrawing.face15,UiDrawing.resolveLabel5(UiDrawing.face15,
            profile == null || profile.isBlank() ? "Configs" : profile,13,112),968,164,13,UiDrawing.computeIndex47());
        FigmaUi.icon(graphics,"arrows",1100,157,14,14,UiDrawing.mute());
        this.clickable(profileX,140,195,48,() -> this.reset6(5),null);
        this.surface(graphics,1135,140,48,48,8);
        FigmaUi.icon(graphics,"save",1135,140,48,48,System.nanoTime() < saveResultUntil ?
            (savedProfile ? 0xFF59D59A : 0xFFFF6565) : UiDrawing.computeIndex47());
        this.clickable(profileX+203,140,48,48,() -> {
            if (profile == null || profile.isBlank()) this.reset6(5);
            else {
                savedProfile = profiles.save(profile);
                saveResultUntil = System.nanoTime() + 1500000000L;
            }
        },null);
        graphics.pose().popMatrix();
    }

    private static final String[] MAIN_ICONS = {"combat", "move", "visual", "player", "misc", "player"};
    private static final String[] EXTRA_ICONS = {"file", null, "scripts", null, "cosm", null, "irc", null, null};

    private String activePageLabel() {
        if (this.count240 == 15) return "Safe Mode";
        for (int i = 0; i < countArray8.length; i++) if (countArray8[i] == this.count240) return labelArray24[i];
        return "";
    }

    private float sidebarScroll;
    private float sidebarTarget;

    private void renderFigmaSidebar(GuiGraphicsExtractor graphics) {
        boolean extra = !isModulePage(this.count240) && this.inlineTextField7.text.isBlank();
        float x = 115;
        this.surface(graphics, x, 140, 196, 92, 12);
        FigmaUi.icon(graphics, "logo", x, 140, 196, 92, UiDrawing.computeIndex47());
        this.surface(graphics, x, 240, 196, 574, 12);
        UiDrawing.text(graphics, UiDrawing.face16, "Main", x + 20, 261, 12, UiDrawing.mute());
        
        sidebarScroll=UiDrawing.approach(sidebarScroll,sidebarTarget,0.016F,14);
        int[] pages = {0,1,2,3,4,15,9,11,7,5,6,10,8,12,13,14};
        String[] names = {labelArray28[0],labelArray28[1],"Visual",labelArray28[3],labelArray28[4],"Safe Mode","Cosmetics","IRC","Scripts","Configs","Themes","Music","Macros","AutoBuy","Bots","HUD"};
        String[] icons = {"combat","move","visual","player","misc","player","cosm","irc","scripts","file","palette","music","macro","cart","bots","hud"};
        String[] fallback={"sword","wind","eye","user","box","user","shirt","chat","code","folder","palette","music","macro","cart","user","settings"};
        ScreenRectangle oldClip=UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
        UiDrawing.guiShapeRenderer20.render185(graphics,x+4,274,188,478);
        int regions=this.regionMark();
        for (int i=0;i<pages.length;i++) {
            int page=pages[i];
            float y=(i<5 ? 294+i*40 : 526+(i-5)*40)-sidebarScroll;
            if(y+19<274 || y-19>752) continue;
            boolean selected=this.count240==page;
            float highlight=this.anim("nav.active."+page,selected ? 1:0,0.016F,14);
            float over=this.hover("nav.hover."+page,x+8,y-19,180,38,0.016F);
            if(highlight>0.001F || over>0.001F)
                UiDrawing.guiShapeRenderer20.render191(graphics,x+8,y-19,180,38,6,
                    UiDrawing.blendColor3(UiDrawing.computeIndex47(),0.09F*highlight+0.035F*over));
            int ink=UiDrawing.mix(UiDrawing.computeIndex43(),UiDrawing.accent(),highlight);
            if(icons[i]!=null)FigmaUi.icon(graphics,icons[i],x+22,y-7,14,14,ink);
            else FigmaUi.icon(graphics,"misc",x+22,y-7,14,14,ink);
            UiDrawing.text(graphics,FontRenderer.Face.SF_REGULAR,names[i],x+51,y,13,ink);
            this.clickable(x+8,y-19,180,38,()->this.reset6(page),null);
        }
        UiDrawing.guiShapeRenderer20.draw40(oldClip);
        this.clipRegions(regions,274,752);
        var account=ru.veylance.client.account.AccountManager.INSTANCE.active();
        MenuTheme.avatar(graphics,account,x+13,770,34,17);
        UiDrawing.text(graphics,FontRenderer.Face.SF_BOLD,account==null ? "Player" : account.name(),x+57,780,12,UiDrawing.computeIndex47());
        UiDrawing.text(graphics,FontRenderer.Face.SF_REGULAR,activePageLabel().isEmpty() ? "Veylance" : activePageLabel(),x+57,796,12,UiDrawing.computeIndex43());
        if (extra) {
            this.surface(graphics, 318, 140, 319, 48, 8);
            UiDrawing.text(graphics, UiDrawing.face15, "Other", 340, 164, 13, UiDrawing.mute());
            FigmaUi.icon(graphics, "right", 390, 158, 12, 12, UiDrawing.mute());
            UiDrawing.text(graphics, UiDrawing.face16, activePageLabel(), 414, 164, 13, UiDrawing.accent());
        }
    }

    private void render58(GuiGraphicsExtractor graphics, float f, boolean flag) {
        this.renderFigmaModules(graphics, f, flag);
    }

    private void renderFigmaModules(GuiGraphicsExtractor graphics, float f, boolean flag) {
        int category = isModulePage(this.count240) ? moduleIndex(this.count240) : this.count244;
        String search = this.inlineTextField7.text.strip().toLowerCase(Locale.ROOT);
        List<ClientModule> modules = this.resolveList3(category, search);
        this.surface(graphics, 318.0F, 140.0F, 319.0F, 48.0F, 12.0F);
        FigmaUi.icon(graphics,"house",334,157,14,14,UiDrawing.mute());
        UiDrawing.text(graphics,UiDrawing.face15,"Main",358,164,13,UiDrawing.mute());
        FigmaUi.icon(graphics,"right",397,158,12,12,UiDrawing.mute());
        FigmaUi.icon(graphics,MAIN_ICONS[category],422,157,14,14,UiDrawing.accent());
        UiDrawing.text(graphics,UiDrawing.face16,search.isEmpty() ? labelArray28[category] : "Search",448,164,13,UiDrawing.computeIndex47());
        boolean safeMode = this.count240 == 15 && search.isEmpty();
        float[] bottoms = {196, 196};
        this.ratioArray28[category]=UiDrawing.approach(this.ratioArray28[category],this.ratioArray29[category],f,14);
        float scroll = this.ratioArray28[category];
        float[] xs = safeMode ? new float[]{318} : new float[]{318, 731};
        ScreenRectangle oldClip = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
        UiDrawing.guiShapeRenderer20.render185(graphics, 318, 196, 818, 626);
        ScreenRectangle cardClip = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
        int regionStart = this.entries34.size();
        for (int index = 0; index < modules.size(); index++) {
            ClientModule module = modules.get(index);
            int column = index % xs.length;
            float y = bottoms[column] - scroll;
            float height = this.interpolate6(module, f);
            if (y + height > 196.0F && y < 822.0F) {
                this.render62(graphics, module, xs[column], y, 405.0F, height,
                    flag && UiDrawing.check20(this.ratio376, this.ratio377, xs[column], 196.0F, 405.0F, 626.0F),
                    f, cardClip, 196.0F, 822.0F, 1.0F, 1.0F);
            }
            bottoms[column] += height + 8.0F;
        }
        UiDrawing.guiShapeRenderer20.draw40(oldClip);
        if (flag) this.process43(regionStart, 196.0F, 822.0F);
        this.ratioArray30[category] = Math.max(0.0F, Math.max(bottoms[0],bottoms[1]) - 822.0F);
        this.ratioArray29[category] = Math.clamp(this.ratioArray29[category], 0.0F, this.ratioArray30[category]);
        this.ratioArray31[category] = 330.0F;
        if (safeMode) this.renderSafeModeStatus(graphics);
    }

    private void renderSafeModeStatus(GuiGraphicsExtractor graphics) {
        String address = dev.veylance.misc.DoubleJoiner.DoubleJoiner.vdsAddress();
        String nickname = dev.veylance.misc.DoubleJoiner.DoubleJoiner.vdsGuestName();
        this.surface(graphics, 731, 196, 405, 444, 12);
        UiDrawing.text(graphics, FontRenderer.Face.SF_BOLD, "Два устройства", 751, 224, 14, UiDrawing.computeIndex47());
        UiDrawing.text(graphics, FontRenderer.Face.SF_REGULAR, "Один игровой канал основного ПК", 751, 247, 12, UiDrawing.mute());
        int stateColor = address.isEmpty() ? UiDrawing.mute() : 0xFF59D59A;
        UiDrawing.text(graphics, FontRenderer.Face.SF_REGULAR,
            UiDrawing.resolveLabel5(FontRenderer.Face.SF_REGULAR, dev.veylance.misc.DoubleJoiner.DoubleJoiner.vdsStatus(), 12, 365),
            751, 281, 12, stateColor);
        UiDrawing.guiShapeRenderer20.render191(graphics, 751, 300, 365, 40, 8, UiDrawing.accent(0.08F));
        UiDrawing.text(graphics, FontRenderer.Face.SF_BOLD, address.isEmpty() ? "Вход закрыт" : address,
            765, 325, 12, UiDrawing.computeIndex47());
        this.clickable(751, 300, 365, 40, dev.veylance.misc.DoubleJoiner.DoubleJoiner::copyVdsAddress, null);
        UiDrawing.guiShapeRenderer20.render191(graphics, 751, 346, 365, 28, 7, UiDrawing.accent(0.12F));
        UiDrawing.text(graphics, FontRenderer.Face.SF_BOLD, "Открыть через VDS", 765, 364, 11.5F, UiDrawing.computeIndex47());
        this.clickable(751, 346, 365, 28, dev.veylance.misc.DoubleJoiner.DoubleJoiner::startVds, null);
        UiDrawing.text(graphics, FontRenderer.Face.SF_REGULAR, "Ник чистого клиента", 751, 391, 12, UiDrawing.mute());
        UiDrawing.text(graphics, FontRenderer.Face.SF_BOLD, nickname.isEmpty() ? "Появится после подключения VDS" : nickname,
            751, 414, 12, UiDrawing.computeIndex47());
        this.clickable(751, 398, 365, 28, dev.veylance.misc.DoubleJoiner.DoubleJoiner::copyVdsGuestName, null);
        String[] steps = {"1. На втором ПК задай указанный ник.",
            "2. Вставь адрес в «Прямое подключение».", "3. Передай управление. F10 — вернуть."};
        for (int i = 0; i < steps.length; i++)
            UiDrawing.text(graphics, FontRenderer.Face.SF_REGULAR, steps[i], 751, 441 + i * 17, 11, UiDrawing.mute());
        UiDrawing.guiShapeRenderer20.render191(graphics, 751, 494, 365, 34, 8, UiDrawing.accent(0.12F));
        UiDrawing.text(graphics, FontRenderer.Face.SF_BOLD, "Исправить лог: play.funtime.su", 573, 515, 11.5F, UiDrawing.computeIndex47());
        this.clickable(751, 494, 365, 34, dev.veylance.misc.DoubleJoiner.SecondPcLogCleaner::rewriteServerLog, null);
        UiDrawing.guiShapeRenderer20.render191(graphics, 751, 534, 365, 34, 8, UiDrawing.accent(0.08F));
        UiDrawing.text(graphics, FontRenderer.Face.SF_REGULAR, "Скопировать PowerShell FixLog", 573, 555, 11.5F, UiDrawing.computeIndex47());
        this.clickable(751, 534, 365, 34, dev.veylance.misc.DoubleJoiner.SecondPcLogCleaner::copyPowerShellFixCommand, null);
        String diagnostic = dev.veylance.misc.DoubleJoiner.DoubleJoiner.diagnostic();
        java.util.List<String> diagnosticLines = resolveList5(FontRenderer.Face.SF_REGULAR, diagnostic, 10.5F, 365);
        for (int i = 0; i < Math.min(3, diagnosticLines.size()); i++) {
            UiDrawing.text(graphics, FontRenderer.Face.SF_REGULAR, diagnosticLines.get(i), 751, 586 + i * 14, 10.5F, UiDrawing.computeIndex47());
        }
        this.clickable(751, 573, 365, 52, dev.veylance.misc.DoubleJoiner.DoubleJoiner::copyDiagnostic, null);
    }

    private void renderLegacyModules(GuiGraphicsExtractor graphics, float f, boolean flag) {
        String obj = this.inlineTextField7.text.strip().toLowerCase(Locale.ROOT);
        float f2 = countArray10.length * 244.0F + (countArray10.length - 1) * 16.0F;
        float f3 = 960.0F - f2 / 2.0F;

        for (int i = 0; i < countArray10.length; i++) {
            int obj2 = countArray10[i];
            List list = this.resolveList3(obj2, obj);
            List list2 = obj.isEmpty() ? list : this.resolveList3(obj2, "");
            float f4 = f3 + i * 260.0F;
            this.ratioArray31[obj2] = f4;
            float f5 = this.appear("dd.in." + obj2, f);
            float f6 = UiDrawing.guiShapeRenderer20.opacity();
            float f7 = this.anim("e.col.dim." + obj2, !obj.isEmpty() && list.isEmpty() ? 1.0F : 0.0F, f, 12.0F);
            UiDrawing.guiShapeRenderer20.draw41(f6 * Math.min(1.0F, f5 * 1.2F) * (1.0F - 0.45F * f7));
            graphics.pose().pushMatrix();
            graphics.pose().translate(0.0F, (1.0F - f5) * (10 + i * 3));
            this.surface(graphics, f4, 194.0F, 244.0F, 620.0F, 14.0F);
            WidgetDrawing.drawWidgetIcon(graphics, labelArray23[obj2], f4 + 21.0F, 217.0F, 14.0F, UiDrawing.accent());
            UiDrawing.text(graphics, UiDrawing.face16, labelArray28[obj2], f4 + 36.0F, 217.0F, 13.0F, UiDrawing.computeIndex47());
            long l = list.stream().filter(((Predicate)((_p0) -> ((ClientModule)_p0).isEnabled()))).count();
            WidgetDrawing.value(
                graphics, "e.count." + obj2, l + " / " + list.size(), f4 + 244.0F - 14.0F, 217.5F, 11.0F, UiDrawing.mute(), UiDrawing.face14, true
            );
            UiDrawing.guiShapeRenderer20.render191(graphics, f4 + 12.0F, 239.0F, 220.0F, 1.0F, 0.0F, UiDrawing.line());
            if (this.enabledArray3[obj2]) {
                this.ratioArray29[obj2] = Math.clamp(this.ratioArray29[obj2], 0.0F, this.ratioArray30[obj2]);
            }

            this.ratioArray28[obj2] = UiDrawing.approach(this.ratioArray28[obj2], this.ratioArray29[obj2], f, 16.0F);
            float f8 = this.ratioArray28[obj2];
            float f9 = Math.min(1.0F, f8 / 24.0F);
            float f10 = Math.min(1.0F, Math.max(0.0F, this.ratioArray30[obj2] - f8) / 24.0F);
            ScreenRectangle screenRectangle = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
            UiDrawing.guiShapeRenderer20.render185(graphics, f4, 240.0F, 244.0F, 574.0F);
            ScreenRectangle screenRectangle2 = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
            int i2 = this.entries34.size();
            boolean flag2 = flag && UiDrawing.check20(this.ratio376, this.ratio377, f4, 240.0F, 244.0F, 574.0F);
            float f11 = 246.0F - f8;
            float f12 = 6.0F;
            HashSet set = obj.isEmpty() ? null : new HashSet(list);
            int i3 = 0;

            for (ClientModule clientModule : (Iterable<ClientModule>)(Object)(list2)) {
                boolean obj3 = set == null || set.contains(clientModule);
                float f13 = UiDrawing.smooth(
                    this.anim("e.match." + clientModule.getId(), obj3 ? 1.0F : 0.0F, f, obj3 ? 13.0F - Math.min(6.0F, i3 * 0.6F) : 16.0F)
                );
                if (obj3) {
                    i3++;
                }

                if (!(f13 < 0.004F)) {
                    float obj4 = this.interpolate6(clientModule, f);
                    float f14 = obj4 * f13;
                    float f15 = 2.0F * f13;
                    if (obj3 && clientModule.getId().equals(this.label218)) {
                        float obj5 = 58.0F + this.compute18(null, clientModule, 0.0F, 0.0F, 208.0F, false, f, null, 0.0F, 0.0F, 0.0F, 0.0F);
                        float f16 = 574.0F;
                        float f17 = Math.min(f12 - 6.0F, f12 + obj5 - f16 + 8.0F);
                        if (f17 > this.ratioArray29[obj2]) {
                            this.ratioArray29[obj2] = Math.min(f17, Math.max(this.ratioArray30[obj2], f17));
                        }

                        if ((Float)this.table26.getOrDefault("card.open." + clientModule.getId(), 0.0F) > 0.995F) {
                            this.label218 = null;
                        }
                    }

                    if (f11 + f14 >= 236.0F && f11 <= 818.0F) {
                        float obj8 = UiDrawing.guiShapeRenderer20.opacity();
                        ScreenRectangle screenRectangle3 = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
                        if (f13 < 0.999F) {
                            UiDrawing.guiShapeRenderer20.render185(graphics, f4, f11, 244.0F, f14);
                            UiDrawing.guiShapeRenderer20.draw41(obj8 * f13 * f13);
                            graphics.pose().pushMatrix();
                            graphics.pose().translate((1.0F - f13) * (obj3 ? -10 : 10), (1.0F - f13) * -4.0F);
                        }

                        this.render62(
                            graphics,
                            clientModule,
                            f4 + 6.0F,
                            f11,
                            232.0F,
                            obj4,
                            flag2 && f13 > 0.9F,
                            f,
                            f13 < 0.999F ? UiDrawing.guiShapeRenderer20.resolveScreenRectangle2() : screenRectangle2,
                            240.0F,
                            814.0F,
                            f9,
                            f10
                        );
                        if (f13 < 0.999F) {
                            graphics.pose().popMatrix();
                            UiDrawing.guiShapeRenderer20.draw41(obj8);
                            UiDrawing.guiShapeRenderer20.draw40(screenRectangle3);
                        }
                    }

                    f11 += f14 + f15;
                    f12 += f14 + f15;
                }
            }

            float obj6 = f12 + (6.0F - (list.isEmpty() ? 0.0F : 2.0F));
            float f18 = this.anim("e.col.empty." + obj2, list.isEmpty() ? 1.0F : 0.0F, f, 12.0F);
            if (f18 > 0.01F) {
                float obj7 = UiDrawing.guiShapeRenderer20.opacity();
                UiDrawing.guiShapeRenderer20.draw41(obj7 * f18);
                UiDrawing.measure8(
                    graphics, UiDrawing.face14, obj.isEmpty() ? "Пусто" : "Ничего не найдено", f4 + 122.0F, 266.0F + (1.0F - f18) * 6.0F, 11.0F, UiDrawing.mute()
                );
                UiDrawing.guiShapeRenderer20.draw41(obj7);
            }

            UiDrawing.guiShapeRenderer20.draw40(screenRectangle);
            if (flag) {
                this.process43(i2, 240.0F, 814.0F);
            }

            this.ratioArray30[obj2] = Math.max(0.0F, obj6 - 574.0F);
            this.enabledArray3[obj2] = true;
            graphics.pose().popMatrix();
            UiDrawing.guiShapeRenderer20.draw41(f6);
        }
    }

    private boolean check30(float f) {
        for (int i = 0; i < this.ratioArray31.length; i++) {
            if (i == (isModulePage(this.count240) ? moduleIndex(this.count240) : this.count244)
                && UiDrawing.check20(this.ratio376, this.ratio377, 318, 196, 818, 626)) {
                this.ratioArray29[i] = Math.clamp(this.ratioArray29[i] - f * 48.0F, 0.0F, this.ratioArray30[i]);
                return true;
            }
        }

        return false;
    }

    private float interpolate6(ClientModule clientModule, float f) {
        float obj = UiDrawing.smooth(this.anim("card.open." + clientModule.getId(), check31(clientModule) && this.tracked8.contains("open."+clientModule.getId()) ? 1.0F : 0.0F, f, 14.0F));
        return obj < 0.002F ? 60.0F : 60.0F + (13.0F + this.compute18(null, clientModule, 0.0F, 0.0F, 377.0F, false, f, null, 0.0F, 0.0F, 0.0F, 0.0F) + 13.0F) * obj;
    }

    private void render62(
        GuiGraphicsExtractor graphics,
        ClientModule clientModule,
        float f,
        float f2,
        float f3,
        float f4,
        boolean flag,
        float f5,
        ScreenRectangle screenRectangle,
        float f6,
        float f7,
        float f8,
        float f9
    ) {
        String id = clientModule.getId();
        boolean flag2 = check31(clientModule);
        float f10 = this.anim("card.on." + id, clientModule.isEnabled() ? 1.0F : 0.0F, f5, 14.0F);
        float orDefault = (Float)(this.table26.getOrDefault("card.open." + id, 0.0F));
        float f11 = flag ? this.hover("e.row." + id, f, f2, f3, 60.0F, f5) : this.anim("e.row." + id, 0.0F, f5, 16.0F);
        if (flag && f11 > 0.5F) {
            this.clientModule4 = clientModule;
            this.ratio437 = f + f3;
            this.ratio438 = f2 + 60.0F;
        }

        float obj = UiDrawing.guiShapeRenderer20.opacity();
        UiDrawing.guiShapeRenderer20.draw41(obj);
        UiDrawing.guiShapeRenderer20.render191(graphics,f,f2,f3,f4,UiDrawing.r(8),computeIndex54(0.075F));
        if(f10>0.01F) UiDrawing.guiShapeRenderer20.render191(graphics,f,f2,f3,f4,UiDrawing.r(8),UiDrawing.accent(f10*0.025F));
        UiDrawing.guiShapeRenderer20.draw41(obj*interpolate5(f2,f2+60,f6,f7,f8,f9));
        if (f11 > 0.01F && orDefault < 0.99F) {
            UiDrawing.guiShapeRenderer20.render191(graphics, f, f2, f3, 60.0F, UiDrawing.r(8.0F), computeIndex54(0.04F * f11 * (1.0F - orDefault)));
        }

        float obj3 = f2 + 20.0F;
        if (f10 > 0.01F) {
            UiDrawing.guiShapeRenderer20.render191(graphics, f, f2 + 10.0F, 3.0F, 40.0F, 1.5F, UiDrawing.accent(f10));
        }

        float toggleX=f+f3-52;
        UiDrawing.guiShapeRenderer20.render191(graphics,toggleX,f2+19,38,20,10,
            UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(),0.24F),UiDrawing.accent(),f10));
        UiDrawing.guiShapeRenderer20.render191(graphics,toggleX+3+18*f10,f2+22,14,14,7,UiDrawing.computeIndex47());
        
        float obj4 = f + f3 - 62.0F;
        if (false) {
            this.render46(
                graphics, obj4 - 7.0F, obj3, 10.0F, orDefault, UiDrawing.mix(UiDrawing.mix(UiDrawing.mute(), UiDrawing.computeIndex43(), f11), UiDrawing.computeIndex47(), orDefault)
            );
            obj4 -= 18.0F;
        }

        float obj2 = this.compute21(graphics, clientModule, obj4, f2+29, f5);
        if (obj2 > 0.0F) {
            obj4 -= obj2 + 8.0F;
        }

        String categoryIcon = "misc";
        for (int category = 0; category < Math.min(moduleCategoryArray.length, MAIN_ICONS.length); category++) {
            if (moduleCategoryArray[category] == clientModule.getCategory()) {
                categoryIcon = MAIN_ICONS[category];
                break;
            }
        }
        FigmaUi.icon(graphics, categoryIcon, f + 15, f2 + 22, 16, 16,
            UiDrawing.mix(UiDrawing.mute(), UiDrawing.accent(), f10));
        float textX = f + 43;
        float textWidth = Math.max(0, obj4 - textX - 10);
        UiDrawing.guiShapeRenderer20.render185(graphics, textX, f2, textWidth, 60);
        UiDrawing.text(graphics, FontRenderer.Face.SF_BOLD,
            UiDrawing.resolveLabel5(FontRenderer.Face.SF_BOLD, clientModule.getName(), 14, textWidth),
            textX, f2 + 20, 14,
            UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), Math.max(f10, 0.5F * f11)));
        UiDrawing.text(graphics, FontRenderer.Face.SF_REGULAR,
            UiDrawing.resolveLabel5(FontRenderer.Face.SF_REGULAR, ModuleDescriptionCatalog.description(id), 12, textWidth),
            textX, f2 + 40, 12, UiDrawing.computeIndex43());
        UiDrawing.guiShapeRenderer20.draw40(screenRectangle);
        UiDrawing.guiShapeRenderer20.draw41(obj);
        if (flag) {
            Objects.requireNonNull(clientModule);
            this.clickable(
                f, f2, f3, 60.0F, make0F(clientModule), flag2 ? () -> { String key="open."+id; if (!this.tracked8.remove(key)) this.tracked8.add(key); } : null, makeRunnable67(this, clientModule)
            );
        }

        if (orDefault > 0.01F && flag2) {
            UiDrawing.guiShapeRenderer20.render185(graphics, f, f2 + 60.0F, f3, f4 - 60.0F);
            UiDrawing.guiShapeRenderer20.draw41(obj * Math.min(1.0F, orDefault * 1.4F));
            this.compute18(graphics, clientModule, f + 14.0F, f2 + 73.0F, f3 - 28.0F, flag && orDefault > 0.9F, f5, screenRectangle, f6, f7, f8, f9);
            UiDrawing.guiShapeRenderer20.draw41(obj);
            UiDrawing.guiShapeRenderer20.draw40(screenRectangle);
        }
    }

    private float compute21(GuiGraphicsExtractor graphics, ClientModule clientModule, float f, float f2, float f3) {
        String id = clientModule.getId();
        boolean flag = this.clientModule1 == clientModule;
        boolean flag2 = clientModule.getKeyBind() >= 0;
        if (flag2) {
            this.table32.put(id, KeybindNames.bind(clientModule.getKeyBind()));
        }

        float obj = this.anim("e.kc.on." + id, !flag && !flag2 ? 0.0F : 1.0F, f3, 14.0F);
        if (obj < 0.01F) {
            return 0.0F;
        }

        String obj2 = flag ? "..." : (String)this.table32.getOrDefault(id, "");
        float f4 = this.anim("e.kc.w." + id, Math.max(20.0F, UiDrawing.width(UiDrawing.face15, obj2, 10.0F) + 12.0F), f3, 16.0F) * UiDrawing.smooth(obj);
        if (f4 < 1.0F) {
            return 0.0F;
        }

        float obj3 = UiDrawing.guiShapeRenderer20.opacity();
        UiDrawing.guiShapeRenderer20.draw41(obj3 * obj);
        UiDrawing.guiShapeRenderer20.render191(graphics, f - f4, f2 - 10.0F, f4, 20.0F, UiDrawing.r(5.0F), computeIndex54(0.06F));
        if (flag) {
            UiDrawing.guiShapeRenderer20.outline(graphics, f - f4, f2 - 10.0F, f4, 20.0F, UiDrawing.r(5.0F), UiDrawing.accent(0.6F), 1.0F);
        }

        UiDrawing.measure8(graphics, UiDrawing.face15, obj2, f - f4 / 2.0F, f2, 10.0F, flag ? UiDrawing.accent() : UiDrawing.computeIndex43());
        UiDrawing.guiShapeRenderer20.draw41(obj3);
        return f4;
    }

    private float compute18(
        GuiGraphicsExtractor graphics,
        ClientModule clientModule,
        float f,
        float f2,
        float f3,
        boolean flag,
        float f4,
        ScreenRectangle screenRectangle,
        float f5,
        float f6,
        float f7,
        float f8
    ) {
        boolean obj = graphics != null;
        float f9 = f2;
        float f10 = obj ? UiDrawing.guiShapeRenderer20.opacity() : 1.0F;
        String id = clientModule.getId();
        BiConsumer biConsumer = makeBiConsumer2(obj, f10, f5, f6, f7, f8);
        if (clientModule instanceof HUDModule) {
            HudSettings.Widget[] obj2 = HudSettings.editableWidgets();
            String[] strings = new String[obj2.length];
            boolean[] flags = new boolean[obj2.length];
            Runnable[] taskArr = new Runnable[obj2.length];

            for (int i = 0; i < obj2.length; i++) {
                HudSettings.Widget obj3 = obj2[i];
                strings[i] = LabelTranslations.label(obj3.label);
                flags[i] = HudSettings.INSTANCE.enabled(obj3);
                taskArr[i] = makeRunnable68(obj3);
            }

            float obj6 = 22.0F + compute19(strings, f3);
            biConsumer.accept(f2, obj6);
            if (obj) {
                this.render56(graphics, "Элементы", "hud", strings, flags, taskArr, f, f2, f3, flag, f4);
            }

            float obj4 = f2 + (obj6 + 13.0F);
            biConsumer.accept(obj4, 16.0F);
            if (obj) {
                boolean obj8 = HudSettings.INSTANCE.snapToGrid();
                HudSettings instance = HudSettings.INSTANCE;
                Objects.requireNonNull(HudSettings.INSTANCE);
                this.render69(graphics, "Привязка к сетке", "hud.snap", obj8, makeRunnable69(instance), f, obj4, f3, flag, f4);
            }

            f2 = obj4 + 29.0F;

        }

        if(clientModule instanceof ru.veylance.client.module.visuals.TargetESPModule targetEsp) {
            biConsumer.accept(f2,274F);
            if(obj) {
                UiDrawing.guiShapeRenderer20.render191(graphics,f,f2,f3,266F,10F,computeIndex54(.04F));
                UiDrawing.text(graphics,FontRenderer.Face.SF_BOLD,"Предпросмотр",f+12,f2+19,12,UiDrawing.computeIndex47());
                GuiTargetPreview.draw(graphics,targetEsp,f+8,f2+28,f3-16,230F);
            }
            f2+=282F;
        }

        for (Setting setting : clientModule.getSettings()) {
            String obj5 = id + "." + setting.getId();
            float f11 = obj
                ? this.anim("set.vis." + obj5, setting.isVisible() ? 1.0F : 0.0F, f4, 14.0F)
                : (Float)this.table26.getOrDefault("set.vis." + obj5, setting.isVisible() ? 1.0F : 0.0F);
            if (!(f11 < 0.005F)) {
                float obj7 = this.compute22(setting, obj5, f3);
                if (obj) {
                    biConsumer.accept(f2, Math.min(obj7, 40.0F));
                    float f12 = UiDrawing.guiShapeRenderer20.opacity();
                    UiDrawing.guiShapeRenderer20.draw41(f12 * f11 * f11);
                    this.render65(graphics, setting, obj5, f, f2, f3, flag && f11 > 0.9F, f4);
                    UiDrawing.guiShapeRenderer20.draw41(f12);
                }

                f2 += (obj7 + 13.0F) * f11;
            }
        }

        if (obj) {
            UiDrawing.guiShapeRenderer20.draw41(f10);
        }

        return Math.max(0.0F, f2 - f9 - 13.0F);
    }

    private float compute22(Setting setting, String str, float f) {
        if (setting instanceof BooleanSetting) {
            return 16.0F + compute20(setting.getName(), f - 40.0F);
        } else if (setting instanceof ColorSetting colorSetting) {
            return 16.0F + compute20(setting.getName(), measure14(colorSetting, f));
        } else if (setting instanceof SliderSetting sliderSetting) {
            return 33.0F + compute20(setting.getName(), measure16(sliderSetting, f));
        } else if (setting instanceof StringSetting) {
            return 50.0F;
        } else if (setting instanceof MultiSelectSetting) {
            String[] obj2 = (String[])((MultiSelectSetting)setting).getOptions().stream().map(((Function)((_p0) -> ((BooleanSetting)_p0).getName()))).toArray((java.util.function.IntFunction<String[]>)((IntFunction)((_p0) -> ClickGuiScreen.readValue472(_p0))));
            return 27F + (this.tracked8.contains("multi."+str) ? 22F+compute19(obj2,f) : 0);
        } else if (setting instanceof ChoiceSetting choiceSetting) {
            float obj = UiDrawing.smooth((Float)this.table26.getOrDefault("e.sel." + str, 0.0F));
            float f2 = Math.max(0.0F, compute20(setting.getName(), f - measure15(choiceSetting, f) - 8.0F) - 6.0F);
            return 24.0F + f2 + (6 + choiceSetting.getLocalizedOptions().size() * 25 + 3) * obj;
        } else {
            return !(setting instanceof ActionSetting) && !(setting instanceof KeyBindSetting) ? 16.0F : 24.0F;
        }
    }

    private void render65(GuiGraphicsExtractor graphics, Setting setting, String str, float f, float f2, float f3, boolean flag, float f4) {
        if (setting instanceof BooleanSetting booleanSetting) {
            String name = setting.getName();
            boolean flag2 = booleanSetting.getValue();
            Objects.requireNonNull(booleanSetting);
            this.render69(graphics, name, str, flag2, makeRunnable73(booleanSetting), f, f2, f3, flag, f4);
        } else if (setting instanceof SliderSetting sliderSetting) {
            this.render66(graphics, sliderSetting, str, f, f2, f3, flag, f4);
        } else if (setting instanceof ChoiceSetting choiceSetting) {
            this.render64(graphics, choiceSetting, str, f, f2, f3, flag, f4);
        } else if (setting instanceof ColorSetting colorSetting) {
            this.render57(graphics, colorSetting, str, f, f2, f3, flag, f4);
        } else if (setting instanceof MultiSelectSetting multiSelectSetting) {
            List options = multiSelectSetting.getOptions();
            String[] strings = new String[options.size()];
            boolean[] flags = new boolean[options.size()];
            Runnable[] taskArr = new Runnable[options.size()];

            for (int i = 0; i < options.size(); i++) {
                BooleanSetting obj = (BooleanSetting)options.get(i);
                strings[i] = obj.getName();
                flags[i] = obj.getValue();
                taskArr[i] = makeRunnable74(multiSelectSetting, obj);
            }

            UiDrawing.text(graphics,FontRenderer.Face.SF_REGULAR,
                UiDrawing.resolveLabel5(FontRenderer.Face.SF_REGULAR,setting.getName(),13.5F,f3*0.44F),f,f2+13.5F,13.5F,UiDrawing.computeIndex43());
            java.util.List<String> chosen = new java.util.ArrayList<>();
            for(int i=0;i<strings.length;i++) if(flags[i]) chosen.add(strings[i]);
            String summary=chosen.isEmpty() ? "—" : String.join(", ",chosen);
            UiDrawing.measure10(graphics,FontRenderer.Face.SF_REGULAR,
                UiDrawing.resolveLabel5(FontRenderer.Face.SF_REGULAR,summary,13,f3*0.5F-16),
                f+f3-16,f2+13.5F,13,UiDrawing.computeIndex43());
            FigmaUi.icon(graphics,"arrows",f+f3-10,f2+9,8,10,UiDrawing.computeIndex43());
            String expandedKey="multi."+str;
            if(flag)this.clickable(f,f2,f3,27,()->{
                if(!this.tracked8.remove(expandedKey))this.tracked8.add(expandedKey);
            },null);
            if(this.tracked8.contains(expandedKey))
                this.render56(graphics,"",str,strings,flags,taskArr,f,f2+27,f3,flag,f4);
        } else if (setting instanceof KeyBindSetting keyBindSetting) {
            this.render52(graphics, keyBindSetting, str, f, f2, f3, flag, f4);
        } else if (setting instanceof ActionSetting actionSetting) {
            this.render53(graphics, actionSetting, str, f, f2, f3, flag, f4);
        } else if (setting instanceof StringSetting stringSetting) {
            this.render67(graphics, stringSetting, str, f, f2, f3, flag, f4);
        }
    }

    private void render60(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3) {
        UiDrawing.measure9(graphics, UiDrawing.face15, str, f, f2, 11.5F, UiDrawing.computeIndex47(), f3);
    }

    private static List resolveList4(String str, float f) {
        List obj = resolveList5(UiDrawing.face15, str, 11.5F, Math.max(24.0F, f));
        if (obj.isEmpty()) {
            return List.of("");
        } else {
            return obj.size() <= 2
                ? obj
                : List.of((String)obj.get(0), UiDrawing.resolveLabel5(UiDrawing.face15, String.join(" ", obj.subList(1, obj.size())), 11.5F, Math.max(24.0F, f)));
        }
    }

    private static float compute20(String str, float f) {
        return (resolveList4(str, f).size() - 1) * 14.0F;
    }

    private void render61(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3) {
        List obj = resolveList4(str, f3);

        for (int i = 0; i < obj.size(); i++) {
            UiDrawing.text(graphics, FontRenderer.Face.SF_REGULAR, (String)obj.get(i), f, f2 + i * 14.0F, 13.5F, UiDrawing.computeIndex47());
        }
    }

    private static float measure16(SliderSetting sliderSetting, float f) {
        String localizedUnit = sliderSetting.getLocalizedUnit();
        float f2 = UiDrawing.width(UiDrawing.face15, sliderSetting.getFormattedValue(), 11.0F)
            + (localizedUnit.isEmpty() ? 0.0F : UiDrawing.width(UiDrawing.face14, localizedUnit, 11.0F) + 2.0F);
        return f - f2 - 8.0F;
    }

    private static float measure15(ChoiceSetting choiceSetting, float f) {
        float obj = 9.0F + UiDrawing.width(UiDrawing.face15, choiceSetting.getLocalizedValue(), 11.0F) + 1.0F + 6.0F + 10.0F + 7.0F;
        float f2 = f - UiDrawing.width(UiDrawing.face15, choiceSetting.getName(), 11.5F) - 8.0F;
        return Math.min(obj, Math.max(f * 0.6F, f2));
    }

    private static float measure14(ColorSetting colorSetting, float f) {
        return f - 14.0F - 8.0F - UiDrawing.width(UiDrawing.face14, ClickGuiColorPicker.hex(colorSetting.getValue()), 10.5F) - 8.0F;
    }

    private void render69(
        GuiGraphicsExtractor graphics, String str, String str2, boolean flag, Runnable task, float f, float f2, float f3, boolean flag2, float f4
    ) {
        this.render61(graphics, str, f, f2 + 8.0F, f3 - 40.0F);
        float f5 = compute20(str, f3 - 40.0F);
        float f6 = this.anim("set.on." + str2, flag ? 1.0F : 0.0F, f4, 14.0F);
        float f7 = flag2 ? this.hover("set." + str2, f, f2, f3, 16.0F + f5, f4) : 0.0F;
        float checkboxX=f+f3-20;
        float checkboxY=f2+f5/2;
        UiDrawing.guiShapeRenderer20.render191(graphics,checkboxX,checkboxY,20,20,6,
            UiDrawing.mix(UiDrawing.blendColor3(UiDrawing.computeIndex47(),0.18F),UiDrawing.accent(),f6));
        if(f6>0.01F) UiDrawing.icon(graphics,"check",checkboxX+4,checkboxY+4,12,UiDrawing.blendColor3(0xFFFFFFFF,f6));
        if (flag2) {
            this.clickable(f, f2 - 3.0F, f3, 22.0F + f5, task, null);
        }
    }

    private void render66(GuiGraphicsExtractor graphics, SliderSetting slider, String id, float x, float y, float width, boolean active, float delta) {
        float center=y+13.5F;
        UiDrawing.text(graphics,FontRenderer.Face.SF_REGULAR,
            UiDrawing.resolveLabel5(FontRenderer.Face.SF_REGULAR,slider.getName(),13.5F,124),x,center,13.5F,UiDrawing.computeIndex43());
        String value=slider.getFormattedValue();
        UiDrawing.measure10(graphics,FontRenderer.Face.SF_REGULAR,value,x+width,center,13,UiDrawing.computeIndex47());
        float trackX=x+126;
        float trackWidth=Math.max(48,width-184);
        float normalized=this.anim("set.val."+id,slider.getNormalizedValue(),delta,22);
        float hover=active ? this.hover("set."+id,trackX-6,center-12,trackWidth+12,24,delta) : 0;
        if(this.sliderSetting1==slider) {
            this.process44(trackX,trackWidth);
            hover=1;
        }
        var renderer=UiDrawing.guiShapeRenderer20;
        renderer.render191(graphics,trackX,center-1.5F,trackWidth,3,1.5F,
            UiDrawing.blendColor3(UiDrawing.computeIndex47(),0.18F));
        renderer.render191(graphics,trackX,center-1.5F,Math.max(2,trackWidth*normalized),3,1.5F,UiDrawing.accent());
        renderer.render191(graphics,trackX+trackWidth*normalized-8,center-6,16,12,6,UiDrawing.computeIndex47());
        if(active)this.clickable(trackX-6,center-12,trackWidth+12,24,
            makeRunnable75(this,slider,trackX,trackWidth),makeRunnable76(slider));
    }

    private void render64(GuiGraphicsExtractor graphics, ChoiceSetting choiceSetting, String str, float f, float f2, float f3, boolean flag, float f4) {
        boolean obj = this.choiceSetting3 == choiceSetting;
        float f5 = UiDrawing.smooth(this.anim("e.sel." + str, obj ? 1.0F : 0.0F, f4, 16.0F));
        String localizedValue = choiceSetting.getLocalizedValue();
        float f6 = measure15(choiceSetting, f3);
        float f7 = f + f3 - f6;
        float f8 = Math.max(0.0F, compute20(choiceSetting.getName(), f7 - f - 8.0F) - 6.0F);
        this.render61(graphics, choiceSetting.getName(), f, f8 > 0.0F ? f2 + 5.0F : f2 + 12.0F, f7 - f - 8.0F);
        float f13 = f2 + f8 / 2.0F;
        float f9 = flag ? this.hover("set." + str, f7, f13, f6, 24.0F, f4) : 0.0F;
        UiDrawing.guiShapeRenderer20.render191(graphics, f7, f13, f6, 24.0F, UiDrawing.r(6.0F), computeIndex54(0.04F * f9));
        UiDrawing.text(graphics, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, localizedValue, 11.0F, f6 - 31.0F), f7 + 9.0F, f13 + 12.0F, 11.0F, UiDrawing.computeIndex47());
        this.render46(graphics, f7 + f6 - 12.0F, f13 + 12.0F, 10.0F, f5, UiDrawing.computeIndex43());
        if (flag) {
            Runnable obj3 = makeRunnable77(this, obj, choiceSetting);
            Objects.requireNonNull(choiceSetting);
            this.clickable(f, f13, f3, 24.0F, obj3, makeRunnable78(choiceSetting));
        }

        if (!(f5 < 0.01F)) {
            List localizedOptions = choiceSetting.getLocalizedOptions();
            float f10 = localizedOptions.size() * 25 + 7;
            float f11 = f13 + 30.0F + f8 / 2.0F;
            ScreenRectangle screenRectangle = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
            UiDrawing.guiShapeRenderer20.render185(graphics, f, f11, f3, f10 * f5);
            UiDrawing.guiShapeRenderer20.render191(graphics, f, f11, f3, f10, UiDrawing.r(8.0F), computeIndex54(0.04F));
            int selectedIndex = choiceSetting.getSelectedIndex();

            for (int i = 0; i < localizedOptions.size(); i++) {
                float obj2 = f11 + 4.0F + i * 25;
                boolean flag2 = i == selectedIndex;
                float f12 = flag && obj ? this.hover("e.opt." + str + "." + i, f + 4.0F, obj2, f3 - 8.0F, 24.0F, f4) : 0.0F;
                if (flag2 || f12 > 0.01F) {
                    UiDrawing.guiShapeRenderer20.render191(graphics, f + 4.0F, obj2, f3 - 8.0F, 24.0F, UiDrawing.r(6.0F), computeIndex54(flag2 ? 0.06F : 0.04F * f12));
                }

                UiDrawing.text(
                    graphics,
                    flag2 ? UiDrawing.face15 : UiDrawing.face14,
                    UiDrawing.resolveLabel5(UiDrawing.face14, (String)localizedOptions.get(i), 11.0F, f3 - 40.0F),
                    f + 13.0F,
                    obj2 + 12.0F,
                    11.0F,
                    flag2 ? UiDrawing.computeIndex47() : UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f12)
                );
                if (flag2) {
                    UiDrawing.icon(graphics, "check", f + f3 - 12.0F - 11.0F, obj2 + 6.5F, 11.0F, UiDrawing.accent());
                }

                if (flag && obj && f5 > 0.9F) {
                    this.clickable(f + 4.0F, obj2, f3 - 8.0F, 24.0F, makeRunnable80(this, choiceSetting, i), null);
                }
            }

            UiDrawing.guiShapeRenderer20.draw40(screenRectangle);
        }
    }

    private static float measure13(String str) {
        return 18.0F + UiDrawing.width(UiDrawing.face15, str, 10.5F);
    }

    private static float compute19(String[] strings, float f) {
        int obj = 1;
        float f2 = 0.0F;

        for (String str : strings) {
            float obj2 = measure13(str);
            if (f2 > 0.0F && f2 + obj2 > f) {
                obj++;
                f2 = 0.0F;
            }

            f2 += obj2 + 4.0F;
        }

        return obj * 22 + (obj - 1) * 4;
    }

    private void render56(
        GuiGraphicsExtractor graphics,
        String str,
        String str2,
        String[] strings,
        boolean[] flags,
        Runnable[] taskArr,
        float f,
        float f2,
        float f3,
        boolean flag,
        float f4
    ) {
        int obj = 0;

        for (boolean flag2 : flags) {
            if (flag2) {
                obj++;
            }
        }

        float obj4 = UiDrawing.measure10(graphics, UiDrawing.face14, obj + " / " + strings.length, f + f3, f2 + 7.5F, 11.0F, UiDrawing.mute());
        this.render60(graphics, str, f, f2 + 7.5F, f3 - obj4 - 8.0F);
        float f6 = f;
        float f7 = f2 + 22.0F;

        for (int i = 0; i < strings.length; i++) {
            float obj2 = measure13(strings[i]);
            if (f6 > f && f6 + obj2 > f + f3) {
                f6 = f;
                f7 += 26.0F;
            }

            float obj3 = this.anim("chip." + str2 + "." + i, flags[i] ? 1.0F : 0.0F, f4, 16.0F);
            float f5 = flag ? this.hover("chiph." + str2 + "." + i, f6, f7, obj2, 22.0F, f4) : 0.0F;
            UiDrawing.guiShapeRenderer20.render191(graphics, f6, f7, obj2, 22.0F, UiDrawing.r(6.0F), UiDrawing.mix(computeIndex54(0.05F + 0.03F * f5), UiDrawing.accent(0.16F), obj3));
            UiDrawing.text(
                graphics,
                UiDrawing.face15,
                strings[i],
                f6 + 9.0F,
                f7 + 11.0F,
                10.5F,
                UiDrawing.mix(UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f5), UiDrawing.accent(), obj3)
            );
            if (flag) {
                this.clickable(f6, f7, obj2, 22.0F, taskArr[i], null);
            }

            f6 += obj2 + 4.0F;
        }
    }

    private void render57(GuiGraphicsExtractor graphics, ColorSetting colorSetting, String str, float f, float f2, float f3, boolean flag, float f4) {
        float obj = f + f3 - 14.0F;
        String str2 = ClickGuiColorPicker.hex(colorSetting.getValue());
        float f5 = flag ? this.hover("set." + str, f + f3 - 90.0F, f2 - 3.0F, 90.0F, 22.0F, f4) : 0.0F;
        float f6 = UiDrawing.measure10(graphics, UiDrawing.face14, str2, obj - 8.0F, f2 + 8.0F, 10.5F, UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f5));
        this.render61(graphics, colorSetting.getName(), f, f2 + 8.0F, measure14(colorSetting, f3));
        UiDrawing.guiShapeRenderer20.render191(graphics, obj, f2 + 1.0F, 14.0F, 14.0F, UiDrawing.r(4.0F), 0xFF000000 | colorSetting.getValue());
        UiDrawing.guiShapeRenderer20.outline(graphics, obj, f2 + 1.0F, 14.0F, 14.0F, UiDrawing.r(4.0F), UiDrawing.white(0.12F + 0.2F * f5), 1.0F);
        if (flag) {
            this.clickable(f + f3 - 90.0F, f2 - 3.0F, 90.0F, 22.0F, makeRunnable81(this, obj, f2, colorSetting), makeRunnable82(colorSetting));
        }
    }

    private void render67(GuiGraphicsExtractor graphics, StringSetting stringSetting, String str, float f, float f2, float f3, boolean flag, float f4) {
        InlineTextField obj = (InlineTextField)(this.table31.computeIfAbsent(str, makeFunction11(stringSetting)));
        if (!obj.focused && !obj.text.equals(stringSetting.getValue())) {
            obj.set(stringSetting.getValue());
        }

        float obj2 = UiDrawing.measure10(graphics, UiDrawing.face14, obj.text.length() + " / " + obj.maxCodepoints, f + f3, f2 + 7.5F, 11.0F, UiDrawing.mute());
        this.render60(graphics, stringSetting.getName(), f, f2 + 7.5F, f3 - obj2 - 8.0F);
        float f5 = f2 + 22.0F;
        float f6 = flag ? this.hover("set." + str, f, f5, f3, 28.0F, f4) : 0.0F;
        float f7 = this.anim("set.focus." + str, obj.focused ? 1.0F : 0.0F, f4, 16.0F);
        UiDrawing.guiShapeRenderer20.render191(graphics, f, f5, f3, 28.0F, UiDrawing.r(7.0F), computeIndex54(0.05F + 0.02F * f6));
        if (f7 > 0.01F) {
            UiDrawing.guiShapeRenderer20.outline(graphics, f, f5, f3, 28.0F, UiDrawing.r(7.0F), UiDrawing.accent(0.45F * f7), 1.0F);
        }

        obj.draw(graphics, f + 11.0F, f5 + 14.0F, f3 - 22.0F, 11.5F, UiDrawing.computeIndex47(), UiDrawing.mute(), f4, System.nanoTime());
        if (obj.focused && !obj.text.equals(stringSetting.getValue())) {
            stringSetting.setValue(obj.text);
        }

        if (flag) {
            Runnable obj3 = makeRunnable83(this, obj);
            Objects.requireNonNull(obj);
            this.clickable(f, f5, f3, 28.0F, obj3, makeRunnable84(obj));
        }
    }

    private void render52(GuiGraphicsExtractor graphics, KeyBindSetting keyBindSetting, String str, float f, float f2, float f3, boolean flag, float f4) {
        boolean obj = this.keyBindSetting1 == keyBindSetting;
        String str2 = obj ? "..." : (keyBindSetting.getKeyCode() < 0 ? "—" : keyBindSetting.getKeyName());
        float f5 = this.anim("set.bindw." + str, Math.max(20.0F, UiDrawing.width(UiDrawing.face15, str2, 10.0F) + 12.0F), f4, 16.0F);
        float f6 = f2 + 12.0F;
        this.render60(graphics, keyBindSetting.getName(), f, f6, f3 - f5 - 8.0F);
        float f7 = flag ? this.hover("set." + str, f + f3 - f5, f6 - 10.0F, f5, 20.0F, f4) : 0.0F;
        UiDrawing.guiShapeRenderer20.render191(graphics, f + f3 - f5, f6 - 10.0F, f5, 20.0F, UiDrawing.r(5.0F), computeIndex54(0.06F + 0.04F * f7));
        if (obj) {
            UiDrawing.guiShapeRenderer20.outline(graphics, f + f3 - f5, f6 - 10.0F, f5, 20.0F, UiDrawing.r(5.0F), UiDrawing.accent(0.6F), 1.0F);
        }

        UiDrawing.measure8(graphics, UiDrawing.face15, str2, f + f3 - f5 / 2.0F, f6, 10.0F, obj ? UiDrawing.accent() : UiDrawing.computeIndex43());
        if (flag) {
            this.clickable(f + f3 - f5, f6 - 10.0F, f5, 20.0F, makeRunnable85(this, keyBindSetting), makeRunnable86(keyBindSetting));
        }
    }

    private void render53(GuiGraphicsExtractor graphics, ActionSetting actionSetting, String str, float f, float f2, float f3, boolean flag, float f4) {
        String buttonLabel = actionSetting.getButtonLabel();
        float f5 = Math.min(f3 * 0.62F, UiDrawing.width(UiDrawing.face15, buttonLabel, 11.0F) + 9.0F + 11.0F + 6.0F + 10.0F);
        float f6 = f + f3 - f5;
        this.render60(graphics, actionSetting.getName(), f, f2 + 12.0F, f3 - f5 - 8.0F);
        float f7 = flag ? this.hover("set." + str, f6, f2, f5, 24.0F, f4) : 0.0F;
        float f8 = this.anim("set.press." + str, 0.0F, f4, 10.0F);
        UiDrawing.guiShapeRenderer20.render191(graphics, f6, f2, f5, 24.0F, UiDrawing.r(6.0F), computeIndex54(0.06F + 0.04F * f7 + 0.06F * f8));
        UiDrawing.icon(graphics, actionSetting.icon(), f6 + 9.0F, f2 + 6.5F, 11.0F, UiDrawing.computeIndex47());
        UiDrawing.text(
            graphics, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, buttonLabel, 11.0F, f5 - 36.0F), f6 + 9.0F + 11.0F + 6.0F, f2 + 12.0F, 11.0F, UiDrawing.computeIndex47()
        );
        String description = actionSetting.getDescription();
        if (flag && !description.isEmpty() && f7 > 0.6F) {
            this.label215 = description;
            this.ratio405 = f6 + f5 / 2.0F;
            this.ratio406 = f2 - 6.0F;
        }

        if (flag) {
            this.clickable(f6, f2, f5, 24.0F, makeRunnable87(this, str, actionSetting), null);
        }
    }

    private static String resolveLabel8(int i, String str, String str2, String str3) {
        int obj = i % 10;
        int i2 = i % 100;
        if (obj == 1 && i2 != 11) {
            return str;
        } else {
            return obj >= 2 && obj <= 4 && (i2 < 12 || i2 > 14) ? str2 : str3;
        }
    }

    private void render63(GuiGraphicsExtractor graphics, float delta, long now) {
        float x=645, y=140, width=232, height=48;
        this.surface(graphics,x,y,width,height,8);
        FigmaUi.icon(graphics,"search",x+14,y+17,14,14,UiDrawing.mute());
        this.inlineTextField7.placeholder="Поиск";
        ScreenRectangle clip=UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
        UiDrawing.guiShapeRenderer20.render185(graphics,x+36,y,width-50,height);
        this.inlineTextField7.draw(graphics,x+38,y+24,width-52,12.5F,UiDrawing.computeIndex47(),UiDrawing.mute(),delta,now);
        UiDrawing.guiShapeRenderer20.draw40(clip);
        this.clickable(x,y,width,height,makeRunnable88(this),makeRunnable89(this.inlineTextField7));
    }

    private void render59(GuiGraphicsExtractor graphics, float f) {
        float[] obj = new float[labelArray30.length];
        float f2 = 12 + 4 * (labelArray30.length - 1);

        for (int i = 0; i < labelArray30.length; i++) {
            obj[i] = 31.0F + UiDrawing.width(UiDrawing.face16, labelArray30[i][1], 11.5F) + 12.0F;
            f2 += obj[i];
        }

        float obj5 = 960.0F - f2 / 2.0F;
        float f3 = this.compute26() - 72.0F;
        float f4 = f3 + 22.0F;
        this.surface(graphics, obj5, f3, f2, 44.0F, 14.0F);
        float f5 = -1.0F;
        float f6 = 0.0F;
        float f7 = obj5 + 6.0F;

        for (int i2 = 0; i2 < labelArray30.length; i2++) {
            if (this.check29(i2)) {
                f5 = f7;
                f6 = obj[i2];
            }

            f7 += obj[i2] + 4.0F;
        }

        float obj7 = this.anim("e.dock.on", f5 >= 0.0F ? 1.0F : 0.0F, f, 14.0F);
        if (f5 >= 0.0F && !this.table26.containsKey("e.dock.x")) {
            this.table26.put("e.dock.x", f5);
            this.table26.put("e.dock.w", f6);
        }

        float obj2 = f5 >= 0.0F ? this.anim("e.dock.x", f5, f, 13.0F) : (Float)this.table26.getOrDefault("e.dock.x", 0.0F);
        float f8 = f5 >= 0.0F ? this.anim("e.dock.w", f6, f, 13.0F) : (Float)this.table26.getOrDefault("e.dock.w", 0.0F);
        if (obj7 > 0.01F) {
            UiDrawing.guiShapeRenderer20.render191(graphics, obj2, f3 + 6.0F, f8, 32.0F, UiDrawing.r(9.0F), UiDrawing.accent(0.14F * obj7));
        }

        float obj6 = obj5 + 6.0F;

        for (int i3 = 0; i3 < labelArray30.length; i3++) {
            float obj3 = Math.clamp(Math.max(0.0F, Math.min(obj6 + obj[i3], obj2 + f8) - Math.max(obj6, obj2)) / obj[i3] * obj7, 0.0F, 1.0F);
            float f9 = this.hover("e.dock." + i3, obj6, f3 + 6.0F, obj[i3], 32.0F, f);
            if (f9 > 0.01F && obj3 < 0.99F) {
                UiDrawing.guiShapeRenderer20.render191(graphics, obj6, f3 + 6.0F, obj[i3], 32.0F, UiDrawing.r(9.0F), computeIndex54(0.04F * f9 * (1.0F - obj3)));
            }

            WidgetDrawing.drawWidgetIcon(
                graphics,
                labelArray30[i3][0],
                obj6 + 17.5F,
                f4,
                13.0F,
                UiDrawing.mix(UiDrawing.mix(UiDrawing.mute(), UiDrawing.computeIndex43(), f9), UiDrawing.accent(), obj3)
            );
            UiDrawing.text(
                graphics,
                obj3 > 0.5F ? UiDrawing.face16 : UiDrawing.face15,
                labelArray30[i3][1],
                obj6 + 31.0F,
                f4,
                11.5F,
                UiDrawing.mix(UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), f9), UiDrawing.computeIndex47(), obj3)
            );
            if (countArray11[i3] == 11 && ClientChatService.unread() > 0) {
                UiDrawing.guiShapeRenderer20.render191(graphics, obj6 + obj[i3] - 9.0F, f3 + 11.0F, 5.0F, 5.0F, 2.5F, UiDrawing.computeIndex25());
            }

            int obj4 = countArray11[i3];
            this.clickable(obj6, f3 + 6.0F, obj[i3], 32.0F, makeRunnable90(this, obj4), null);
            obj6 += obj[i3] + 4.0F;
        }
    }

    private boolean check29(int i) {
        if (!this.inlineTextField7.text.isBlank()) {
            return i == 0;
        }

        int obj = countArray11[i];
        return obj < 0 ? isModulePage(this.count240) : this.count240 == obj;
    }

    private float measure12() {
        Class<ClientProfile> obj = ClientProfile.class;
        String str = "UID " + ClientProfile.uid();
        float f = Math.max(
            UiDrawing.width(UiDrawing.face16, ClientProfile.name(), 13.0F),
            Math.max(UiDrawing.width(UiDrawing.face15, ClientProfile.role(), 11.0F), UiDrawing.width(UiDrawing.face18, str, 10.5F))
        );
        return Math.max(220.0F, 98.0F + f + 16.0F);
    }

    private void render54(GuiGraphicsExtractor graphics, float f) {
        float obj = this.measure12();
        float f2 = this.compute27() + 24.0F;
        float f3 = this.compute26() - 24.0F - 96.0F;
        float f4 = this.anim("e.cards.room", !(f2 + obj + 16.0F <= 318.0F) && !(f3 >= 830.0F) ? 0.0F : 1.0F, f, 12.0F);
        if (!(f4 < 0.01F)) {
            float obj2 = UiDrawing.guiShapeRenderer20.opacity();
            UiDrawing.guiShapeRenderer20.draw41(obj2 * f4);

            try {
                this.render55(graphics, f2, f3, obj, f);
            } finally {
                UiDrawing.guiShapeRenderer20.draw41(obj2);
            }
        }
    }

    private void render55(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        String obj = ClientProfile.name();
        String str = ClientProfile.role();
        String str2 = "UID " + ClientProfile.uid();
        this.render72(graphics, f, f2, f3, f4);
        float f5 = this.hover("e.profile", f, f2, f3, 96.0F, f4);
        this.surface(graphics, f, f2, f3, 96.0F, 14.0F);
        if (f5 > 0.01F) {
            UiDrawing.guiShapeRenderer20.render191(graphics, f, f2, f3, 96.0F, UiDrawing.r(14.0F), UiDrawing.blendColor3(UiDrawing.computeIndex47(), 0.03F * f5));
        }

        float obj2 = f + 12.0F;
        float f6 = f2 + 12.0F;
        if (!AvatarTextures.drawUrl(graphics, ClientProfile.avatar(), obj2, f6, 72.0F, UiDrawing.r(12.0F))) {
            UiDrawing.guiShapeRenderer20.render190(graphics, resourceId5, obj2, f6, 72.0F, 72.0F, UiDrawing.r(12.0F), 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
        }

        UiDrawing.guiShapeRenderer20.outline(graphics, obj2, f6, 72.0F, 72.0F, UiDrawing.r(12.0F), 352321535, 1.0F);
        float f7 = obj2 + 72.0F + 14.0F;
        float f8 = f3 - (f7 - f) - 12.0F;
        UiDrawing.text(graphics, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, obj, 13.0F, f8), f7, f2 + 30.0F, 13.0F, UiDrawing.computeIndex47());
        UiDrawing.text(graphics, UiDrawing.face15, UiDrawing.resolveLabel5(UiDrawing.face15, str, 11.0F, f8), f7, f2 + 49.0F, 11.0F, UiDrawing.accent());
        UiDrawing.text(graphics, UiDrawing.face18, UiDrawing.resolveLabel5(UiDrawing.face18, str2, 10.5F, f8), f7, f2 + 67.0F, 10.5F, UiDrawing.mute());
        this.clickable(f, f2, f3, 96.0F, makeRunnable91(this), null);
    }

    private int computeIndex55() {
        return switch (ThemeManager.INSTANCE.mode()) {
            case 1 -> -83886081;
            case 2 -> 0xF01C1D22;
            default -> -15263198;
        };
    }

    private float compute23(ClientModule clientModule, float f) {
        return 36 + resolveList5(UiDrawing.face14, ModuleDescriptionCatalog.description(clientModule.getId()), 11.0F, f).size() * 15 + 8 + 1 + 8 + 14 + 12;
    }

    private void render70(GuiGraphicsExtractor graphics, float f) {
        ClientModule obj = this.clientModule4;
        long l = System.nanoTime();
        boolean flag = ThemeManager.INSTANCE.tooltips()
            && obj != null
            && this.choiceSetting1 == null
            && !this.clickGuiColorPicker1.open
            && this.choiceSetting3 == null
            && !ModuleDescriptionCatalog.description(obj.getId()).isEmpty();
        float f2 = obj == null ? 0.0F : this.anim("e.tip.dwell." + obj.getId(), flag ? 1.0F : 0.0F, f, 2.6F);
        boolean flag2 = this.ratio439 > 0.35F;
        if (flag && (f2 > 0.75F || flag2)) {
            if (this.clientModule5 != obj) {
                if (this.clientModule5 != null && flag2) {
                    this.clientModule6 = this.clientModule5;
                    this.ratio446 = 0.0F;
                } else {
                    this.clientModule6 = null;
                    this.ratio446 = 1.0F;
                }

                this.clientModule5 = obj;
            }

            this.stamp73 = l;
        }

        boolean obj2 = this.clientModule5 != null && l - this.stamp73 < 140000000L;
        boolean flag3 = this.clientModule5 != null && (flag && this.clientModule5 == obj || obj2);
        this.ratio439 = UiDrawing.approach(this.ratio439, flag3 ? 1.0F : 0.0F, f, flag3 ? 14.0F : 18.0F);
        if (!(this.ratio439 < 0.01F) && this.clientModule5 != null) {
            ClientModule obj3 = this.clientModule5;
            this.ratio446 = UiDrawing.approach(this.ratio446, 1.0F, f, 12.0F);
            float f3 = 206.0F;
            float f4 = this.compute23(obj3, f3);
            float f5 = this.ratio437 - 34.0F;
            float f6 = this.ratio438 - 6.0F;
            float f7 = 960.0F + (960.0F - this.compute27()) - 8.0F;
            float f8 = this.compute26() - 8.0F;
            if (f5 + 232.0F > f7) {
                f5 = this.ratio437 - 244.0F + 34.0F - 232.0F;
            }

            if (f6 + f4 > f8) {
                f6 = this.ratio438 - 32.0F - f4 + 6.0F;
            }

            boolean obj4 = this.ratio439 < 0.05F || this.ratio444 == 0.0F;
            this.ratio442 = obj4 ? f5 : UiDrawing.approach(this.ratio442, f5, f, 16.0F);
            this.ratio443 = obj4 ? f6 : UiDrawing.approach(this.ratio443, f6, f, 16.0F);
            this.ratio444 = 232.0F;
            this.ratio445 = obj4 ? f4 : UiDrawing.approach(this.ratio445, f4, f, 18.0F);
            float f9 = UiDrawing.smooth(this.ratio439);
            float f10 = 0.96F + 0.04F * f9;
            float f11 = this.ratio442;
            float f12 = this.ratio443 + (1.0F - f9) * 6.0F;
            float f13 = this.ratio445;
            float f14 = UiDrawing.guiShapeRenderer20.opacity();
            graphics.pose().pushMatrix();
            graphics.pose().translate(f11 + 116.0F, f12);
            graphics.pose().scale(f10, f10);
            graphics.pose().translate(-(f11 + 116.0F), -f12);
            UiDrawing.guiShapeRenderer20.draw41(f14 * f9);
            UiDrawing.guiShapeRenderer20.render191(graphics, f11, f12, 232.0F, f13, UiDrawing.r(10.0F), this.computeIndex55());

            ScreenRectangle screenRectangle = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
            UiDrawing.guiShapeRenderer20.render185(graphics, f11, f12, 232.0F, f13);
            float f15 = UiDrawing.smooth(this.ratio446);
            if (this.clientModule6 != null && f15 < 0.999F) {
                UiDrawing.guiShapeRenderer20.draw41(f14 * f9 * (1.0F - f15));
                this.render68(graphics, this.clientModule6, f11, f12 - f15 * 6.0F, 232.0F, f3);
            }

            UiDrawing.guiShapeRenderer20.draw41(f14 * f9 * (this.clientModule6 != null ? f15 : 1.0F));
            this.render68(graphics, obj3, f11, f12 + (this.clientModule6 != null ? (1.0F - f15) * 6.0F : 0.0F), 232.0F, f3);
            if (f15 >= 0.999F) {
                this.clientModule6 = null;
            }

            UiDrawing.guiShapeRenderer20.draw40(screenRectangle);
            UiDrawing.guiShapeRenderer20.draw41(f14);
            graphics.pose().popMatrix();
        } else if (this.ratio439 < 0.01F) {
            this.clientModule5 = null;
            this.clientModule6 = null;
        }
    }

    private void render68(GuiGraphicsExtractor graphics, ClientModule clientModule, float f, float f2, float f3, float f4) {
        List obj = resolveList5(UiDrawing.face14, ModuleDescriptionCatalog.description(clientModule.getId()), 11.0F, f4);
        String str = resolveLabel7(clientModule);
        float f5 = UiDrawing.width(UiDrawing.face15, str, 9.5F) + 12.0F;
        UiDrawing.text(
            graphics, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, clientModule.getName(), 12.5F, f4 - f5 - 6.0F), f + 13.0F, f2 + 20.0F, 12.5F, UiDrawing.computeIndex47()
        );
        UiDrawing.guiShapeRenderer20.render191(graphics, f + f3 - 13.0F - f5, f2 + 12.0F, f5, 16.0F, UiDrawing.r(5.0F), UiDrawing.accent(0.14F));
        UiDrawing.measure8(graphics, UiDrawing.face15, str, f + f3 - 13.0F - f5 / 2.0F, f2 + 20.0F, 9.5F, UiDrawing.accent());
        float f6 = f2 + 36.0F;

        for (String str2 : (Iterable<String>)(Object)(obj)) {
            UiDrawing.text(graphics, UiDrawing.face14, str2, f + 13.0F, f6 + 7.5F, 11.0F, UiDrawing.computeIndex43());
            f6 += 15.0F;
        }

        f6 += 8.0F;
        UiDrawing.guiShapeRenderer20.render191(graphics, f + 13.0F, f6, f4, 1.0F, 0.0F, UiDrawing.line());
        float f7 = f6 + 9.0F;
        float f8 = f + 13.0F;

        for (String[] strings : new String[][]{{"ЛКМ", "вкл"}, {"ПКМ", "настройки"}, {"СКМ", "бинд"}}) {
            float obj2 = UiDrawing.width(UiDrawing.face15, strings[0], 9.0F) + 8.0F;
            UiDrawing.guiShapeRenderer20.render191(graphics, f8, f7, obj2, 14.0F, UiDrawing.r(4.0F), computeIndex54(0.06F));
            UiDrawing.measure8(graphics, UiDrawing.face15, strings[0], f8 + obj2 / 2.0F, f7 + 7.0F, 9.0F, UiDrawing.computeIndex43());
            f8 += obj2 + 4.0F;
            f8 += UiDrawing.text(graphics, UiDrawing.face14, strings[1], f8, f7 + 7.5F, 10.0F, UiDrawing.mute()) + 10.0F;
        }
    }

    private void render45(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        VeylanceApiClient.State obj = VeylanceApiClient.state();

        String str = switch (ClickGuiApiStateSwitch.CASE_BY_API_STATE[obj.ordinal()]) {
            case 1 -> "в сети · " + VeylanceApiClient.ping() + " мс";
            case 2 -> "подключение…";
            case 3 -> UiDrawing.resolveLabel5(UiDrawing.face18, VeylanceApiClient.error(), 11.0F, f3 - 90.0F);
            default -> "не подключено";
        };
        UiDrawing.text(graphics, UiDrawing.face15, "Сервер", f + 12.0F, f2 + 8.0F, 12.0F, UiDrawing.computeIndex43());
        UiDrawing.measure10(
            graphics, UiDrawing.face18, str, f + f3 - 12.0F, f2 + 8.0F, 11.0F, obj == VeylanceApiClient.State.ONLINE ? UiDrawing.computeIndex47() : UiDrawing.mute()
        );
    }

    private void render72(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        float obj = UiDrawing.smooth(this.anim("profile.info", this.enabled76 ? 1.0F : 0.0F, f4, 12.0F));
        if (!(obj < 0.005F)) {
            String[][] obj2 = new String[][]{
                {"Роль", ClientProfile.role()},
                {"Ник", ClientProfile.name()},
                {"UID", ClientProfile.uid()},
                {"Сессия", ClientProfile.resolveLabel28()},
                {"Регистрация", ClientProfile.registered()}
            };
            float f5 = (14 + obj2.length * 21 + 8 + 26) * obj;
            float f6 = f2 - 8.0F - f5;
            float f7 = UiDrawing.guiShapeRenderer20.opacity();
            UiDrawing.guiShapeRenderer20.draw41(f7 * obj);
            this.floatPanel(graphics, f, f6, f3, Math.max(2.0F, f5), 12.0F);
            ScreenRectangle screenRectangle = UiDrawing.guiShapeRenderer20.resolveScreenRectangle2();
            UiDrawing.guiShapeRenderer20.render185(graphics, f, f6, f3, f5);

            for (int i = 0; i < obj2.length; i++) {
                float obj3 = f6 + 18.0F + i * 21;
                UiDrawing.text(graphics, UiDrawing.face15, obj2[i][0], f + 12.0F, obj3, 12.0F, UiDrawing.computeIndex43());
                UiDrawing.measure10(graphics, UiDrawing.face18, obj2[i][1], f + f3 - 12.0F, obj3, 11.0F, UiDrawing.computeIndex47());
            }

            float obj4 = f6 + 18.0F + obj2.length * 21 - 6.0F;
            this.render45(graphics, f, obj4, f3, f4);
            UiDrawing.guiShapeRenderer20.draw40(screenRectangle);
            UiDrawing.guiShapeRenderer20.draw41(f7);
            if (this.enabled76) {
                this.clickable(f, f6, f3, f5, ((Runnable)(() -> { ClickGuiScreen.writeValue373(); })), null);
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
        if (!this.enabled72 && !(this.ratio375 < 0.6F)) {
            this.process45(mouseButtonEvent.x(), mouseButtonEvent.y());
            int i = mouseButtonEvent.button();
            if (this.clientModule1 == null && this.keyBindSetting1 == null) {
                boolean obj = i == 1;
                boolean flag2 = i == 3;
                if (i == 2) {
                    this.coord6 = mouseButtonEvent.x();
                    this.coord7 = mouseButtonEvent.y();

                    for (int i3 = this.entries35.size() - 1; i3 >= 0; i3--) {
                        ClickGuiScreen.Region obj4 = (ClickGuiScreen.Region)this.entries35.get(i3);
                        if (obj4.middle() != null && UiDrawing.check20(this.ratio376, this.ratio377, obj4.x(), obj4.y(), obj4.w(), obj4.h())) {
                            obj4.middle().run();
                            return true;
                        }
                    }

                    return false;
                } else {
                    if (!obj && !flag2) {
                        return false;
                    }

                    this.coord6 = mouseButtonEvent.x();
                    this.coord7 = mouseButtonEvent.y();
                    float f = this.ratio376;
                    float f2 = this.ratio377;
                    if (this.cls_02281.dismissPopup(f, f2)) {
                        return true;
                    }

                    if (this.clickGuiColorPicker1.open && !this.clickGuiColorPicker1.contains(f, f2)) {
                        this.clickGuiColorPicker1.close();
                    }

                    if (this.choiceSetting1 != null && !UiDrawing.check20(f, f2, this.ratio383, this.ratio388, this.ratio385, this.ratio389)) {
                        this.choiceSetting1 = null;
                        if (UiDrawing.check20(f, f2, this.ratio392, this.ratio394, this.ratio393, this.ratio395)) {
                            return true;
                        }

                        for (int i2 = this.entries35.size() - 1; i2 >= 0; i2--) {
                            ClickGuiScreen.Region obj2 = (ClickGuiScreen.Region)this.entries35.get(i2);
                            if (UiDrawing.check20(f, f2, obj2.x(), obj2.y(), obj2.w(), obj2.h()) && obj2.y() >= this.ratio384) {
                                return true;
                            }
                        }
                    }

                    this.inlineTextField7.focused = false;
                    this.reset3();
                    this.cls_02281.blur();

                    for (int i4 = this.entries35.size() - 1; i4 >= 0; i4--) {
                        ClickGuiScreen.Region obj5 = (ClickGuiScreen.Region)this.entries35.get(i4);
                        if (UiDrawing.check20(f, f2, obj5.x(), obj5.y(), obj5.w(), obj5.h())) {
                            Runnable obj3 = obj ? obj5.left() : obj5.right();
                            if (obj3 != null) {
                                obj3.run();
                                return true;
                            }
                        }
                    }

                    return true;
                }
            } else {
                if (i != 1 && i != 3) {
                    this.reset2(KeybindNames.encodeMouseButton(i));
                } else {
                    this.reset4();
                }

                return true;
            }
        } else {
            return true;
        }
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        this.process45(mouseButtonEvent.x(), mouseButtonEvent.y());
        this.coord6 = mouseButtonEvent.x();
        this.coord7 = mouseButtonEvent.y();
        if (this.clickGuiColorPicker1.dragging()) {
            this.clickGuiColorPicker1.drag(this.ratio376, this.ratio377);
            return true;
        } else if (this.sliderSetting1 != null) {
            this.process47(this.ratio376);
            return true;
        } else if (this.consumer1 != null) {
            this.consumer1.accept(this.ratio376);
            return true;
        } else {
            return true;
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        this.clickGuiColorPicker1.release();
        if (this.sliderSetting1 != null) {
            this.sliderSetting1 = null;
            ModuleRegistry.INSTANCE.save();
        }

        this.consumer1 = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        this.process45(d, d2);
        if (UiDrawing.check20(this.ratio376,this.ratio377,115,274,196,478) && d4!=0) {
            sidebarTarget=Math.clamp(sidebarTarget-(float)d4*40,0,193);
            return true;
        }
        if (this.confirm1 == null && d4 != 0.0 && Double.isFinite(d4)) {
            if (this.choiceSetting1 != null) {
                if (UiDrawing.check20(this.ratio376, this.ratio377, this.ratio383, this.ratio388, this.ratio385, this.ratio389)) {
                    this.ratio390 = Math.clamp(this.ratio390 - (float)d4 * 28.0F * 2.0F, 0.0F, this.ratio391);
                    return true;
                }

                this.choiceSetting1 = null;
            }

            if (!isModulePage(this.count240) && this.inlineTextField7.text.isBlank()) {
                if (this.count240 == 7 && this.cls_02281.scrollCode(this.ratio376, this.ratio377, d4)) {
                    return true;
                }

                this.cls_02281.scroll(this.ratio376, this.ratio377, (float)d4);
            } else {
                this.check30((float)d4);
            }

            return true;
        } else {
            return true;
        }
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        if (isModulePage(this.count240) && !this.inlineTextField7.focused && !this.check32() && this.confirm1 == null) {
            int key=keyEvent.key();
            int category=moduleIndex(this.count240);
            if(key==74 || key==77 || key==75 || key==78) {
                if(key==74)this.ratioArray29[category]=0;
                if(key==77)this.ratioArray29[category]=this.ratioArray30[category];
                if(key==75)this.ratioArray29[category]=Math.max(0,this.ratioArray29[category]-420);
                if(key==78)this.ratioArray29[category]=Math.min(this.ratioArray30[category],this.ratioArray29[category]+420);
                return true;
            }
        }

        if (this.confirm1 != null) {
            int obj3 = keyEvent.key();
            if (obj3 == 41) {
                this.reset5(false);
                return true;
            }

            if (obj3 != 40 && obj3 != 88) {
                return true;
            }

            this.reset5(true);
            return true;
        } else if (this.clientModule1 != null || this.keyBindSetting1 != null) {
            int obj2 = keyEvent.key();
            if (obj2 == 41) {
                this.reset4();
            } else if (obj2 == 42 || obj2 == 76) {
                this.reset2(-1);
            } else if (KeybindNames.isValidBind(obj2)) {
                this.reset2(obj2);
            }

            return true;
        } else {
            if (this.cls_02281.typing() && this.cls_02281.keyPressed(keyEvent)) {
                return true;
            }

            if (this.clickGuiColorPicker1.keyPressed(keyEvent)) {
                return true;
            }

            if (this.clickGuiColorPicker1.open && keyEvent.key() == 41) {
                this.clickGuiColorPicker1.close();
                return true;
            }

            if (this.choiceSetting1 != null && keyEvent.key() == 41) {
                this.choiceSetting1 = null;
                return true;
            }

            if (this.inlineTextField7.focused) {
                if (keyEvent.key() == 41) {
                    this.inlineTextField7.focused = false;
                    return true;
                }

                if (this.inlineTextField7.keyPressed(keyEvent, this.minecraft)) {
                    return true;
                }
            }

            if (this.check32()) {
                int obj = keyEvent.key();
                if (obj != 41 && obj != 40 && obj != 88) {
                    this.inlineTextField8.keyPressed(keyEvent, this.minecraft);
                    return true;
                } else {
                    this.reset3();
                    ModuleRegistry.INSTANCE.save();
                    return true;
                }
            } else if (!keyEvent.hasControlDown() || keyEvent.key() != 46 && keyEvent.key() != 45) {
                if (keyEvent.key() == 9 && keyEvent.hasControlDown()) {
                    this.inlineTextField7.focused = true;
                    return true;
                }

                if (keyEvent.key() != 41 && keyEvent.key() != 229) {
                    return super.keyPressed(keyEvent);
                }

                this.onClose();
                return true;
            } else {
                ClickGuiSettings.INSTANCE.setScale(ClickGuiSettings.INSTANCE.scale() + (keyEvent.key() == 46 ? 0.05F : -0.05F));
                return true;
            }
        }
    }

    @Override
    public boolean charTyped(CharacterEvent characterEvent) {
        if (this.cls_02281.typing() && this.cls_02281.charTyped(characterEvent)) {
            return true;
        } else if (this.clickGuiColorPicker1.charTyped(characterEvent)) {
            return true;
        } else if (this.inlineTextField7.focused && this.inlineTextField7.charTyped(characterEvent)) {
            return true;
        } else {
            return this.check32() && this.inlineTextField8.charTyped(characterEvent) ? true : super.charTyped(characterEvent);
        }
    }

    private void reset2(int i) {
        if (this.keyBindSetting1 != null) {
            this.keyBindSetting1.setKeyCode(i);
        } else if (this.clientModule1 != null) {
            this.clientModule1.setKeyBind(i);
        }

        this.reset4();
        ModuleRegistry.INSTANCE.save();
    }

    private void reset4() {
        this.clientModule1 = null;
        this.keyBindSetting1 = null;
    }

    @Override
    public boolean capturesInput() {
        return this.clientModule1 != null || this.keyBindSetting1 != null || this.inlineTextField7.focused || this.check32() || this.clickGuiColorPicker1.typing() || this.cls_02281.typing();
    }

    @Override
    public boolean isInputCaptured() {
        return this.capturesInput() || super.isInputCaptured();
    }

    public boolean check28() {
        return !this.isInputCaptured();
    }

    private void process46() {
        if(this.screen7!=null && this.count240==10)return;
        ClickGuiSettings.INSTANCE.rememberSearch(this.inlineTextField7.text,this.count244);
        HashSet obj = new HashSet(this.tracked8);
        this.table29.forEach(makeBiConsumer3(obj));
        ClickGuiSettings.INSTANCE.rememberLayout(Math.min(this.count240, 14), obj, false, ClickGuiSettings.INSTANCE.expandedGroups(), 0.0F, 0);
        HashMap map = new HashMap(this.cls_02281.scrollPositions());

        for (int i = 0; i < this.ratioArray29.length; i++) {
            map.put("col." + i, this.ratioArray29[i]);
        }

        ClickGuiSettings.INSTANCE.rememberScrolls(map);
        ClickGuiSettings.INSTANCE.save();
    }

    @Override
    public void onClose() {
        if (!this.enabled72) {
            this.process46();
            this.reset4();
            this.choiceSetting1 = null;
            this.clickGuiColorPicker1.close();
            this.inlineTextField7.focused = false;
            this.reset3();
            this.enabled72 = true;
            HudSettings.INSTANCE.save();
            ModuleRegistry.INSTANCE.save();
        }
    }

    @Override
    public void removed() {
        UiDrawing.ratio216 = 1.0F;
        ModulePreviewSelection.setSelectedModuleId(null);
        ModulePreviewAnimator.INSTANCE.release();
        if (this.enabled78 && this.minecraft != null && this.minecraft.textInputManager() != null) {
            this.enabled78 = false;
            this.minecraft.onTextInputFocusChange(this, false);
        }

        if (!this.enabled72) {
            this.process46();
        }

        this.reset4();
        this.clickGuiColorPicker1.close();
        super.removed();
    }

    private static void lmb_rememberView_0(Set set, Integer i, String str) {
        if (i >= 0) {
            set.add("sel." + i + "." + str);
        }
    }

    private static void lmb_profileInfo_0() {
    }

    private void lmb_eCardsDraw_0() {
        this.enabled76 = !this.enabled76;
    }

    private void lmb_eDock_0(int i) {
        this.inlineTextField7.clear();
        this.inlineTextField7.focused = false;
        this.reset6(i < 0 ? this.count244 : i);
    }

    private void lmb_eSearch_0() {
        this.inlineTextField7.focused = true;
        this.inlineTextField7.press(this.ratio376);
    }

    private void lmb_eButton_0(String str, ActionSetting actionSetting) {
        this.table26.put("set.press." + str, 1.0F);
        actionSetting.execute();
    }

    private static void lmb_eBind_1(KeyBindSetting keyBindSetting) {
        keyBindSetting.setKeyCode(-1);
    }

    private void lmb_eBind_0(KeyBindSetting keyBindSetting) {
        this.keyBindSetting1 = keyBindSetting;
        this.clientModule1 = null;
    }

    private void lmb_eText_2(InlineTextField inlineTextField) {
        if (this.inlineTextField8 != inlineTextField) {
            this.reset3();
        }

        this.inlineTextField8 = inlineTextField;
        inlineTextField.focused = true;
        inlineTextField.press(this.ratio376);
    }

    private static InlineTextField lmb_eText_0(StringSetting stringSetting, String str) {
        return new InlineTextField("", stringSetting.getMaxLength(), ((Runnable)(() -> { ClickGuiScreen.writeValue375(); })));
    }

    private static void lmb_eText_1() {
    }

    private static void lmb_eColor_1(ColorSetting colorSetting) {
        colorSetting.setValue(colorSetting.getDefaultValue());
    }

    private void lmb_eColor_0(float f, float f2, ColorSetting colorSetting) {
        float obj = Math.max(this.compute27() + 8.0F, Math.min(f + 14.0F - 220.0F, 960.0F + (960.0F - this.compute27()) - 220.0F - 8.0F));
        float f3 = f2 + 22.0F + 183.0F <= this.compute26() - 8.0F ? f2 + 22.0F : Math.max(this.compute28() + 8.0F, f2 - 183.0F - 8.0F);
        ClickGuiColorPicker clickGuiColorPicker = this.clickGuiColorPicker1;
        int i = colorSetting.getValue();
        Objects.requireNonNull(colorSetting);
        clickGuiColorPicker.open(i, obj, f3, makeIntConsumer3(colorSetting));
    }

    private void lmb_eSelect_1(ChoiceSetting choiceSetting, int i) {
        choiceSetting.setSelectedIndex(i);
        this.choiceSetting3 = null;
    }

    private void lmb_eSelect_0(boolean flag, ChoiceSetting choiceSetting) {
        this.choiceSetting3 = flag ? null : choiceSetting;
    }

    private static void lmb_eSlider_1(SliderSetting sliderSetting) {
        sliderSetting.setValue(sliderSetting.getDefaultValue());
    }

    private void lmb_eSlider_0(SliderSetting sliderSetting, float f, float f2) {
        this.sliderSetting1 = sliderSetting;
        this.process44(f, f2);
        this.process47(this.ratio376);
    }

    private static void lmb_eSetting_0(MultiSelectSetting multiSelectSetting, BooleanSetting booleanSetting) {
        multiSelectSetting.toggle(booleanSetting);
    }

    private static String[] lmb_eSettingHeight_0(int i) {
        return new String[i];
    }

    private static void lmb_eBody_4(ThemeManager themeManager) {
        themeManager.setMode(2);
    }

    private static void lmb_eBody_3(ThemeManager themeManager) {
        themeManager.setMode(1);
    }

    private static void lmb_eBody_2(ThemeManager themeManager) {
        themeManager.setMode(0);
    }

    private static void lmb_eBody_1(HudSettings.Widget widget) {
        HudSettings.INSTANCE.toggle(widget);
    }

    private static void lmb_eBody_0(boolean flag, float f, float f2, float f3, float f4, float f5, Float f6, Float f7) {
        if (flag) {
            UiDrawing.guiShapeRenderer20.draw41(f * interpolate5(f6, f6 + f7, f2, f3, f4, f5));
        }
    }

    private void lmb_eRow_1(ClientModule clientModule) {
        this.clientModule1 = clientModule;
        this.keyBindSetting1 = null;
    }

    private void lmb_eRow_0(String str) {
        this.reset7(str);
    }

    private void lmb_drawDropdown_2(ChoiceSetting choiceSetting, int i) {
        choiceSetting.setSelectedIndex(i);
        this.choiceSetting1 = null;
    }

    private static void lmb_drawDropdown_1() {
    }

    private static void lmb_drawDropdown_0() {
    }

    private static String lmb_static_0(ClientModule clientModule) {
        return clientModule.getName().toLowerCase(Locale.ROOT);
    }

    private static boolean lmb_select_0(String str) {
        return str.startsWith("page.");
    }

    private void lmb_drawConfirm_5() {
        this.reset5(true);
    }

    private void lmb_drawConfirm_4() {
        this.reset5(false);
    }

    private static void lmb_drawConfirm_3() {
    }

    private static void lmb_drawConfirm_2() {
    }

    private static void lmb_drawConfirm_1() {
    }

    private void lmb_drawConfirm_0() {
        this.reset5(false);
    }

    private void lmb_new_0() {
        this.ratio379 = 0.0F;
    }

    private static Function<ClientModule, String> resolveFunction92() {
        return ((Function)((_p0) -> ClickGuiScreen.readValue476((ClientModule)_p0)));
    }

    private static Function<ClientModule, String> resolveFunction5() {
        return ((Function)((_p0) -> ((ClientModule)_p0).getName()));
    }

    public static Runnable makeRunnable61(ClickGuiScreen clickGuiScreen) {
        return () -> { ClickGuiScreen.writeValue342(clickGuiScreen); };
    }

    public static Runnable makeRunnable62(ClickGuiScreen clickGuiScreen) {
        return () -> { ClickGuiScreen.writeValue343(clickGuiScreen); };
    }

    public static Runnable makeRunnable63(ClickGuiScreen clickGuiScreen) {
        return () -> { ClickGuiScreen.writeValue347(clickGuiScreen); };
    }

    public static Runnable makeRunnable64(ClickGuiScreen clickGuiScreen) {
        return () -> { ClickGuiScreen.writeValue348(clickGuiScreen); };
    }

    public static Runnable makeRunnable65(ClickGuiScreen clickGuiScreen, ChoiceSetting choiceSetting, int i) {
        return () -> { ClickGuiScreen.writeValue351(clickGuiScreen, choiceSetting, i); };
    }

    public static Runnable make0F(ClientModule clientModule) {
        return () -> { clientModule.toggle(); };
    }

    public static Runnable makeRunnable66(ClickGuiScreen clickGuiScreen, String str) {
        return () -> { ClickGuiScreen.writeValue352(clickGuiScreen, str); };
    }

    public static Runnable makeRunnable67(ClickGuiScreen clickGuiScreen, ClientModule clientModule) {
        return () -> { ClickGuiScreen.writeValue353(clickGuiScreen, clientModule); };
    }

    public static BiConsumer<Float, Float> makeBiConsumer2(boolean flag, float f, float f2, float f3, float f4, float f5) {
        return (_p0, _p1) -> { ClickGuiScreen.writeValue354(flag, f, f2, f3, f4, f5, (Float)_p0, (Float)_p1); };
    }

    public static Runnable makeRunnable68(HudSettings.Widget widget) {
        return () -> { ClickGuiScreen.writeValue355(widget); };
    }

    public static Runnable makeRunnable69(HudSettings hudSettings) {
        return () -> { hudSettings.toggleSnapToGrid(); };
    }

    public static Runnable makeRunnable70(ThemeManager themeManager) {
        return () -> { ClickGuiScreen.writeValue356(themeManager); };
    }

    public static Runnable makeRunnable71(ThemeManager themeManager) {
        return () -> { ClickGuiScreen.writeValue357(themeManager); };
    }

    public static Runnable makeRunnable72(ThemeManager themeManager) {
        return () -> { ClickGuiScreen.writeValue358(themeManager); };
    }

    public static Runnable makeRunnable73(BooleanSetting booleanSetting) {
        return () -> { booleanSetting.toggle(); };
    }

    public static Runnable makeRunnable74(MultiSelectSetting multiSelectSetting, BooleanSetting booleanSetting) {
        return () -> { ClickGuiScreen.writeValue359(multiSelectSetting, booleanSetting); };
    }

    public static Runnable makeRunnable75(ClickGuiScreen clickGuiScreen, SliderSetting sliderSetting, float f, float f2) {
        return () -> { ClickGuiScreen.writeValue360(clickGuiScreen, sliderSetting, f, f2); };
    }

    public static Runnable makeRunnable76(SliderSetting sliderSetting) {
        return () -> { ClickGuiScreen.writeValue361(sliderSetting); };
    }

    public static Runnable makeRunnable77(ClickGuiScreen clickGuiScreen, boolean flag, ChoiceSetting choiceSetting) {
        return () -> { ClickGuiScreen.writeValue362(clickGuiScreen, flag, choiceSetting); };
    }

    public static Runnable makeRunnable78(ChoiceSetting choiceSetting) {
        return () -> { choiceSetting.cycle(); };
    }

    public static Runnable makeRunnable80(ClickGuiScreen clickGuiScreen, ChoiceSetting choiceSetting, int i) {
        return () -> { ClickGuiScreen.writeValue363(clickGuiScreen, choiceSetting, i); };
    }

    public static Runnable makeRunnable81(ClickGuiScreen clickGuiScreen, float f, float f2, ColorSetting colorSetting) {
        return () -> { ClickGuiScreen.writeValue364(clickGuiScreen, f, f2, colorSetting); };
    }

    public static Runnable makeRunnable82(ColorSetting colorSetting) {
        return () -> { ClickGuiScreen.writeValue365(colorSetting); };
    }

    public static Function<String, InlineTextField> makeFunction11(StringSetting stringSetting) {
        return (_p0) -> ClickGuiScreen.readValue473(stringSetting, (String)_p0);
    }

    public static Runnable makeRunnable83(ClickGuiScreen clickGuiScreen, InlineTextField inlineTextField) {
        return () -> { ClickGuiScreen.writeValue366(clickGuiScreen, inlineTextField); };
    }

    public static Runnable makeRunnable84(InlineTextField inlineTextField) {
        return () -> { inlineTextField.clear(); };
    }

    public static Runnable makeRunnable85(ClickGuiScreen clickGuiScreen, KeyBindSetting keyBindSetting) {
        return () -> { ClickGuiScreen.writeValue367(clickGuiScreen, keyBindSetting); };
    }

    public static Runnable makeRunnable86(KeyBindSetting keyBindSetting) {
        return () -> { ClickGuiScreen.writeValue368(keyBindSetting); };
    }

    public static Runnable makeRunnable87(ClickGuiScreen clickGuiScreen, String str, ActionSetting actionSetting) {
        return () -> { ClickGuiScreen.writeValue369(clickGuiScreen, str, actionSetting); };
    }

    public static Runnable makeRunnable88(ClickGuiScreen clickGuiScreen) {
        return () -> { ClickGuiScreen.writeValue370(clickGuiScreen); };
    }

    public static Runnable makeRunnable89(InlineTextField inlineTextField) {
        return () -> { inlineTextField.clear(); };
    }

    public static Runnable makeRunnable90(ClickGuiScreen clickGuiScreen, int i) {
        return () -> { ClickGuiScreen.writeValue371(clickGuiScreen, i); };
    }

    public static Runnable makeRunnable91(ClickGuiScreen clickGuiScreen) {
        return () -> { ClickGuiScreen.writeValue372(clickGuiScreen); };
    }

    public static BiConsumer<Integer, String> makeBiConsumer3(Set set) {
        return (_p0, _p1) -> { ClickGuiScreen.writeValue374(set, (Integer)_p0, (String)_p1); };
    }

    public static IntConsumer makeIntConsumer3(ColorSetting colorSetting) {
        return (_p0) -> { colorSetting.setValue(new Integer(_p0)); };
    }

    public static void writeValue342(ClickGuiScreen clickGuiScreen) {
        clickGuiScreen.lmb_new_0();
    }

    public static void writeValue343(ClickGuiScreen clickGuiScreen) {
        clickGuiScreen.lmb_drawConfirm_0();
    }

    public static void writeValue344() {
        lmb_drawConfirm_1();
    }

    public static void writeValue345() {
        lmb_drawConfirm_2();
    }

    public static void writeValue346() {
        lmb_drawConfirm_3();
    }

    public static void writeValue347(ClickGuiScreen clickGuiScreen) {
        clickGuiScreen.lmb_drawConfirm_4();
    }

    public static void writeValue348(ClickGuiScreen clickGuiScreen) {
        clickGuiScreen.lmb_drawConfirm_5();
    }

    public static boolean readValue471(String str) {
        return lmb_select_0(str);
    }

    public static void writeValue349() {
        lmb_drawDropdown_0();
    }

    public static void writeValue350() {
        lmb_drawDropdown_1();
    }

    public static void writeValue351(ClickGuiScreen clickGuiScreen, ChoiceSetting choiceSetting, int i) {
        clickGuiScreen.lmb_drawDropdown_2(choiceSetting, i);
    }

    public static void writeValue352(ClickGuiScreen clickGuiScreen, String str) {
        clickGuiScreen.lmb_eRow_0(str);
    }

    public static void writeValue353(ClickGuiScreen clickGuiScreen, ClientModule clientModule) {
        clickGuiScreen.lmb_eRow_1(clientModule);
    }

    public static void writeValue354(boolean flag, float f, float f2, float f3, float f4, float f5, Float f6, Float f7) {
        lmb_eBody_0(flag, f, f2, f3, f4, f5, f6, f7);
    }

    public static void writeValue355(HudSettings.Widget widget) {
        lmb_eBody_1(widget);
    }

    public static void writeValue356(ThemeManager themeManager) {
        lmb_eBody_2(themeManager);
    }

    public static void writeValue357(ThemeManager themeManager) {
        lmb_eBody_3(themeManager);
    }

    public static void writeValue358(ThemeManager themeManager) {
        lmb_eBody_4(themeManager);
    }

    public static String[] readValue472(int i) {
        return lmb_eSettingHeight_0(i);
    }

    public static void writeValue359(MultiSelectSetting multiSelectSetting, BooleanSetting booleanSetting) {
        lmb_eSetting_0(multiSelectSetting, booleanSetting);
    }

    public static void writeValue360(ClickGuiScreen clickGuiScreen, SliderSetting sliderSetting, float f, float f2) {
        clickGuiScreen.lmb_eSlider_0(sliderSetting, f, f2);
    }

    public static void writeValue361(SliderSetting sliderSetting) {
        lmb_eSlider_1(sliderSetting);
    }

    public static void writeValue362(ClickGuiScreen clickGuiScreen, boolean flag, ChoiceSetting choiceSetting) {
        clickGuiScreen.lmb_eSelect_0(flag, choiceSetting);
    }

    public static void writeValue363(ClickGuiScreen clickGuiScreen, ChoiceSetting choiceSetting, int i) {
        clickGuiScreen.lmb_eSelect_1(choiceSetting, i);
    }

    public static void writeValue364(ClickGuiScreen clickGuiScreen, float f, float f2, ColorSetting colorSetting) {
        clickGuiScreen.lmb_eColor_0(f, f2, colorSetting);
    }

    public static void writeValue365(ColorSetting colorSetting) {
        lmb_eColor_1(colorSetting);
    }

    public static InlineTextField readValue473(StringSetting stringSetting, String str) {
        return lmb_eText_0(stringSetting, str);
    }

    public static void writeValue366(ClickGuiScreen clickGuiScreen, InlineTextField inlineTextField) {
        clickGuiScreen.lmb_eText_2(inlineTextField);
    }

    public static void writeValue367(ClickGuiScreen clickGuiScreen, KeyBindSetting keyBindSetting) {
        clickGuiScreen.lmb_eBind_0(keyBindSetting);
    }

    public static void writeValue368(KeyBindSetting keyBindSetting) {
        lmb_eBind_1(keyBindSetting);
    }

    public static void writeValue369(ClickGuiScreen clickGuiScreen, String str, ActionSetting actionSetting) {
        clickGuiScreen.lmb_eButton_0(str, actionSetting);
    }

    public static void writeValue370(ClickGuiScreen clickGuiScreen) {
        clickGuiScreen.lmb_eSearch_0();
    }

    public static void writeValue371(ClickGuiScreen clickGuiScreen, int i) {
        clickGuiScreen.lmb_eDock_0(i);
    }

    public static void writeValue372(ClickGuiScreen clickGuiScreen) {
        clickGuiScreen.lmb_eCardsDraw_0();
    }

    public static void writeValue373() {
        lmb_profileInfo_0();
    }

    public static void writeValue374(Set set, Integer i, String str) {
        lmb_rememberView_0(set, i, str);
    }

    public static void writeValue375() {
        lmb_eText_1();
    }

    public static String readValue476(ClientModule clientModule) {
        return lmb_static_0(clientModule);
    }

    static {
        float obj = ratio362 + 233.0F;
        ratio366 = obj;
        float f = ratio363 + 71.0F;
        ratio367 = f;
        float f2 = ratio364 - 233.0F;
        ratio368 = f2;
        float f3 = ratio365 - 71.0F;
        ratio369 = f3;
        float f4 = (ratio368 - 28.0F - 10.0F) / 2.0F;
        ratio372 = f4;
        ModuleCategory[] moduleCategoryArr = new ModuleCategory[6];
        ModuleCategory combat = ModuleCategory.COMBAT;
        moduleCategoryArr[0] = combat;
        ModuleCategory movement = ModuleCategory.MOVEMENT;
        moduleCategoryArr[1] = movement;
        ModuleCategory visuals = ModuleCategory.VISUALS;
        moduleCategoryArr[2] = visuals;
        ModuleCategory player = ModuleCategory.PLAYER;
        moduleCategoryArr[3] = player;
        ModuleCategory misc = ModuleCategory.MISC;
        moduleCategoryArr[4] = misc;
        moduleCategoryArr[5] = ModuleCategory.SAFE_MODE;
                moduleCategoryArray = moduleCategoryArr;
        String[] strings = new String[]{"Combat", "Movement", "Render", "Player", "Misc", "Safe Mode"};
        labelArray22 = strings;
        String[] strings2 = new String[]{"sword", "wind", "eye", "user", "box", "cosm"};
        labelArray23 = strings2;
        String[] strings3 = new String[]{"Configs", "Themes", "Scripts", "Macros", "Cosmetics", "Music", "IRC", "AutoBuy", "Bots"};
        labelArray24 = strings3;
        String[] strings4 = new String[]{"folder", "palette", "code", "macro", "shirt", "music", "chat", "cart"};
        labelArray25 = strings4;
        int[] ints = new int[]{5, 6, 7, 8, 9, 10, 11, 12, 13};
        countArray8 = ints;
        String[] strings5 = new String[]{"Конфиги", "Темы", "Скрипты", "Макросы", "Косметика", "Музыка", "IRC", "AutoBuy", "Боты"};
        labelArray26 = strings5;
        String[] strings6 = new String[]{
            "Сохраняйте, делитесь и синхронизируйте настройки",
            "Готовые темы и своя настройка оформления",
            "JavaScript API клиента · пишите и запускайте прямо здесь",
            "Цепочки действий по одной клавише",
            "Крылья, часы и питомцы — видны другим игрокам Veylance",
            "SoundCloud прямо в игре",
            "Чат между пользователями Veylance",
            "Скупка предметов на аукционе"
        };
        labelArray27 = strings6;
        Comparator comparator = Comparator.comparing(resolveFunction92());
        Function function = resolveFunction5();
        Comparator comparator2 = comparator.thenComparing(function);
        comparator1 = comparator2;
        int[] ints2 = new int[]{16777215, 12434882, 8026752, 3815999, 657931};
        countArray9 = ints2;
        int[] ints3 = new int[]{0, 1, 2, 3, 4};
        countArray10 = ints3;
        String[] strings7 = new String[]{"Combat", "Movement", "Visuals", "Player", "Misc", "Safe Mode"};
        labelArray28 = strings7;
        Identifier id = Identifier.fromNamespaceAndPath("veylance", "textures/gui/clickgui/card.png");
        resourceId5 = id;
        String[] strings8 = new String[]{
            "Поиск по настройкам конфигов",
            "Поиск по настройкам темы",
            "Поиск скриптов",
            "Поиск макросов",
            "Поиск косметики",
            "Поиск треков",
            "Поиск по чату",
            "Поиск предметов",
            "Поиск ботов"
        };
        labelArray29 = strings8;
        String[][] strings9 = new String[9][];
        String[] strings10 = new String[]{"grid", "Модули"};
        ((Object[])strings9)[0] = strings10;
        String[] strings11 = new String[]{"palette", "Темы"};
        ((Object[])strings9)[1] = strings11;
        String[] strings12 = new String[]{"code", "Скрипты"};
        ((Object[])strings9)[2] = strings12;
        String[] strings13 = new String[]{"macro", "Макросы"};
        ((Object[])strings9)[3] = strings13;
        String[] strings14 = new String[]{"cloud", "Конфиги"};
        ((Object[])strings9)[4] = strings14;
        String[] strings15 = new String[]{"shirt", "Косметика"};
        ((Object[])strings9)[5] = strings15;
        String[] strings16 = new String[]{"music", "Музыка"};
        ((Object[])strings9)[6] = strings16;
        String[] strings17 = new String[]{"chat", "IRC"};
        ((Object[])strings9)[7] = strings17;
        String[] strings18 = new String[]{"users", "Боты"};
        ((Object[])strings9)[8] = strings18;
        labelArray30 = strings9;
        int[] ints4 = new int[]{-1, 6, 7, 8, 5, 9, 10, 11, 13};
        countArray11 = ints4;
    }

    public record Confirm(String icon, String title, String text, String card, String cardSub, String action, String actionIcon, int kind, Runnable onConfirm) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ClickGuiScreen.Confirm.class,
                "icon;title;text;card;cardSub;action;actionIcon;kind;onConfirm",
                "1:icon\n1:title\n1:text\n1:card\n1:cardSub\n1:action\n1:actionIcon\n1:kind\n1:onConfirm");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ClickGuiScreen.Confirm.class,
                "icon;title;text;card;cardSub;action;actionIcon;kind;onConfirm",
                "1:icon\n1:title\n1:text\n1:card\n1:cardSub\n1:action\n1:actionIcon\n1:kind\n1:onConfirm");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, ClickGuiScreen.Confirm.class,
                "icon;title;text;card;cardSub;action;actionIcon;kind;onConfirm",
                "1:icon\n1:title\n1:text\n1:card\n1:cardSub\n1:action\n1:actionIcon\n1:kind\n1:onConfirm");
        }
    }

    public interface CsRow {
        public float height(float f);

        public void draw(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, boolean flag);
    }

    public record Region(float x, float y, float w, float h, Runnable left, Runnable right, Runnable middle) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ClickGuiScreen.Region.class, "x;y;w;h;left;right;middle", "1:x\n1:y\n1:w\n1:h\n1:left\n1:right\n1:middle");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ClickGuiScreen.Region.class, "x;y;w;h;left;right;middle", "1:x\n1:y\n1:w\n1:h\n1:left\n1:right\n1:middle");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, ClickGuiScreen.Region.class, "x;y;w;h;left;right;middle", "1:x\n1:y\n1:w\n1:h\n1:left\n1:right\n1:middle");
        }
    }
}






