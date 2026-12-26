package ru.veylance.client.gui;
import ru.veylance.client.account.AccountManager;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.ClientProfile;
import ru.veylance.client.util.ClientSupport;
import ru.veylance.client.util.UiComponent3;
import ru.veylance.client.util.ClientSupport17;
import ru.veylance.client.util.ServerPingStateSwitch;
import ru.veylance.client.util.StartupSounds;
import ru.veylance.client.util.ThemeManager;
import ru.veylance.client.util.UiSounds;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.BufferedReader;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.ServerStatusPinger;
import net.minecraft.client.multiplayer.ServerData.State;
import net.minecraft.client.multiplayer.ServerData.Type;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.EventLoopGroupHolder;
import net.minecraft.util.Util;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class MainMenuScreen extends Screen {
    private static final Identifier FIGMA_MAIN_MENU_BACKGROUND = Identifier.fromNamespaceAndPath("veylance", "textures/menu/mainmenu_figma_pink.png");
    private static final Identifier[] FIGMA_ICONS = new Identifier[]{
        Identifier.fromNamespaceAndPath("veylance", "textures/menu/figma/profile_2user.png"),
        Identifier.fromNamespaceAndPath("veylance", "textures/menu/figma/frame.png"),
        Identifier.fromNamespaceAndPath("veylance", "textures/menu/figma/profile_circle.png"),
        Identifier.fromNamespaceAndPath("veylance", "textures/menu/figma/setting_2.png"),
        Identifier.fromNamespaceAndPath("veylance", "textures/menu/figma/forbidden_2.png")
    };
    private static final Identifier FIGMA_HOME_ICON = Identifier.fromNamespaceAndPath("veylance", "textures/menu/figma/home.png");
    private static final String[] FIGMA_ACTIONS = {"Multiplayer", "Singleplayer", "Accounts", "Settings", "Exit"};
    private static final int[] FIGMA_ACTION_INDEX = {1, 0, 2, 4, 5};
    private static final MainMenuScreen.Item[] itemArray;
    private static final int count61 = 5;
    private static final int count62 = 3;
    private static final int count63 = 5;
    private static final GuiShapeRenderer guiShapeRenderer1;
    private static final ServerStatusPinger serverStatusPinger1;
    private static final long stamp12;
    private static final float ratio92 = 960.0F;
    private static final float ratio93 = 32.0F;
    private static final float ratio94 = 44.0F;
    private static final float ratio95 = 1008.0F;
    private static final float ratio96 = 32.0F;
    private static final float ratio97 = 4.0F;
    private static final float ratio98 = 24.0F;
    private static final float ratio99 = 48.0F;
    private static final float ratio100 = 1896.0F;
    private static final float ratio101 = 308.0F;
    private static final float ratio102 = 80.0F;
    private static final float ratio103 = 1588.0F;
    private static final float ratio104 = 44.0F;
    private static final float ratio105 = 46.0F;
    private static final int count64 = 5;
    private static final float ratio106 = 460.0F;
    private static final float ratio107 = 84.0F;
    private static final float ratio108 = 440.0F;
    private static final float ratio109 = 740.0F;
    private static final float ratio110 = 168.0F;
    private static final float ratio111 = 95.0F;
    private static final float ratio112 = 129.0F;
    private static final float ratio113 = 12.0F;
    private static final float ratio114 = 12.0F;
    private static final float ratio115 = 66.0F;
    private static final int count65 = 2;
    private static final Identifier resourceId3;
    private static final Identifier resourceId4;
    private static final int count66 = -11870592;
    private static final int count67 = 72;
    private static final float[] ratioArray10;
    private static final float[] ratioArray11;
    private static final float[] ratioArray12;
    private static final float[] ratioArray13;
    private static final float[] ratioArray14;
    private static final float[] ratioArray15;
    private static final float[] ratioArray16;
    private static boolean enabled28;
    private final float[] ratioArray17;
    private final float[] ratioArray18;
    private final float[] ratioArray19;
    private float ratio116;
    private float ratio117;
    private float ratio118;
    private long stamp13;
    private float ratio119;
    private float ratio120;
    private float ratio121;
    private float ratio122;
    private Screen screen4;
    private int count68;
    private String label110;
    private long stamp14;
    private final Map table8;
    private boolean enabled29;
    private float ratio123;
    private float ratio124;
    private float ratio125;
    private float ratio126;
    private final MenuTextField menuTextField5;
    private boolean enabled30;
    private float ratio127;
    private long stamp15;
    private ServerData serverData3;
    private FaviconTexture faviconTexture;
    private boolean enabled31;
    private String label114;
    private String label116;
    private boolean enabled32;
    private float ratio128;
    private float ratio129;
    private float ratio130;
    private final Map table9;
    private final Map table10;
    private final Set tracked5;
    private int count69;
    private float ratio131;
    private float ratio132;
    private float ratio133;
    private float ratio134;
    private float ratio135;
    private static boolean enabled33;
    private static int count70;
    private static boolean enabled34;
    private int count71;
    private boolean enabled35;
    private float ratio136;
    private static boolean enabled36;
    private float ratio137;
    private static final String[] labelArray10;
    private static final Identifier[] resourceIdArray3;
    private static final int[] countArray4;
    private static final String[] labelArray11;
    private static final float ratio138 = 24.0F;
    private static final float ratio139 = 1010.0F;
    private static Properties properties1;
    private float ratio140;
    private AccountManager.Account account3;
    private AccountManager.Account account4;
    private long stamp16;
    private AccountManager.Account account5;
    private AccountManager.Account account6;
    private long stamp17;
    private final List entries13;

    public MainMenuScreen() {
        super(Component.literal("Veylance"));
        this.ratioArray17 = new float[itemArray.length];
        this.ratioArray18 = new float[itemArray.length];
        this.ratioArray19 = new float[itemArray.length];
        this.ratio121 = 1.0F;
        this.ratio122 = 1.0F;
        this.count68 = -1;
        this.label110 = "";
        this.table8 = new HashMap();
        this.ratio126 = -1.0F;
        this.menuTextField5 = new MenuTextField("Ник для быстрого входа", 16, ((Runnable)(() -> { MainMenuScreen.writeValue80(); })));
        this.menuTextField5.enabled44 = true;
        this.menuTextField5.enabled45 = true;
        this.menuTextField5.label148 = null;
        this.menuTextField5.ratio182 = 12.5F;
        this.menuTextField5.intPredicate1 = ((IntPredicate)((_p0) -> MainMenuScreen.readValue104(_p0)));
        this.label114 = "";
        this.label116 = "";
        this.table9 = new HashMap();
        this.table10 = new HashMap();
        this.tracked5 = new HashSet();
        this.count69 = -1;
        this.count71 = -1;
        this.ratio136 = 1.0F;
        this.entries13 = new ArrayList();
    }

    public static void arriving(int i, boolean flag) {
        count70 = i;
        enabled34 = flag;
    }

    public static void openPickerOnReturn() {
        enabled36 = true;
    }

    @Override
    public void added() {
        super.added();
        this.ratio119 = enabled33 ? 1.0F : 0.0F;
        this.ratio121 = enabled33 ? 0.0F : 1.0F;
        this.stamp13 = 0L;
        this.count71 = enabled33 ? count70 : -1;
        this.enabled35 = enabled33 && !enabled34;
        count70 = -1;
        enabled34 = true;
        if (enabled36) {
            enabled36 = false;
            this.enabled32 = true;
            this.ratio129 = 0.0F;
            this.count71 = 3;
        }

        AccountManager.INSTANCE.process13();
        enabled33 = true;
    }

    @Override
    protected void init() {
        AccountManager.INSTANCE.active();
        MenuBackgrounds.refresh();
        if (!enabled28) {
            enabled28 = true;
            int i = MenuBackgrounds.all().size();
            if (MenuBackdropSettings.INSTANCE.randomStart && i > 1) {
                MenuBackgrounds.select(new Random().nextInt(i));
            }
        }

        this.draw1();
        this.process28();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int i, int i2, float f) {
    }

    @Override
    public void tick() {
        serverStatusPinger1.tick();
    }

    @Override
    public void removed() {
        this.process31();
        serverStatusPinger1.removeAll();
        if (this.serverData3 != null && this.serverData3.state() == State.PINGING) {
            this.serverData3.setState(State.INITIAL);
        }

        if (this.faviconTexture != null) {
            this.faviconTexture.close();
            this.faviconTexture = null;
        }

        this.enabled31 = false;
        MenuBackdropSettings.INSTANCE.save();
        super.removed();
    }

    private static boolean light() {
        return ThemeManager.INSTANCE.light();
    }

    private static boolean check14() {
        return ThemeManager.INSTANCE.mode() == 2;
    }

    private static int fill() {
        return light() ? -637534209 : -1206972137;
    }

    private static void render24(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5) {
        MenuTheme.frostedGlass(graphics, f, f2, f3, f4, f5, fill(), -1, false);
    }

    private static float interpolate2() {
        return (float)(System.nanoTime() - stamp12) / 1.0E9F;
    }

    private static float smooth(float f) {
        return MenuTheme.smooth(f);
    }

    private static float compute4(float f) {
        f = Math.max(0.0F, Math.min(1.0F, f));
        float f2 = f - 1.0F;
        return 1.0F + 2.2F * f2 * f2 * f2 + 1.2F * f2 * f2;
    }

    private static float interpolate1(float f) {
        f = Math.max(0.0F, Math.min(1.0F, f));
        float f2 = 1.0F - f;
        return 1.0F - f2 * f2 * f2;
    }

    private float anim(String str, float f, float f2) {
        float obj = MenuTheme.approach((Float)this.table8.getOrDefault(str, f), f, this.ratio120, f2);
        this.table8.put(str, obj);
        return obj;
    }

    private float compute7(String str, boolean flag) {
        return this.anim(str, flag ? 1.0F : 0.0F, 16.0F);
    }

    private void draw2(String str) {
        this.label110 = str;
        this.stamp14 = System.nanoTime();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        boolean obj = UiDrawing.enabled49;
        UiDrawing.enabled49 = true;
        UiDrawing.draw5();

        try {
            this.render23(graphics, i, i2);
        } finally {
            UiDrawing.enabled49 = obj;
        }
    }

    private void render23(GuiGraphicsExtractor graphics, int i, int i2) {
        long obj = System.nanoTime();
        this.ratio120 = this.stamp13 == 0L ? 0.016F : Math.min(0.05F, (float)(obj - this.stamp13) / 1.0E9F);
        this.stamp13 = obj;
        UiDrawing.draw5(1);
        UiDrawing.process40(this.ratio120);
        MenuTheme.updateGlassBoost(this.ratio120);
        this.ratio119 = UiComponent3.check13() ? 0.0F : Math.min(1.0F, this.ratio119 + this.ratio120 / 1.1F);
        if (!UiComponent3.check13()) {
            StartupSounds.onArrival();
        }

        if (this.minecraft.gui.overlay() == null) {
            UiSounds.preload();
        }

        this.ratio123 = Math.max(0.0F, Math.min(1.0F, this.ratio123 + (this.enabled29 ? this.ratio120 / 0.6F : -this.ratio120 / 0.3F)));
        this.ratio128 = Math.max(0.0F, Math.min(1.0F, this.ratio128 + (this.enabled32 ? this.ratio120 / 0.5F : -this.ratio120 / 0.3F)));
        if (!this.enabled29 && this.ratio123 <= 0.0F) {
            this.ratio126 = -1.0F;
        }

        MenuBackdropSettings instance = MenuBackdropSettings.INSTANCE;
        MenuTheme.updateParallax(graphics, i, i2, this.ratio120);
        float f = MenuTheme.ratio174;
        float f2 = MenuTheme.ratio175;
        if (this.screen4 != null) {
            this.ratio121 = Math.max(0.0F, this.ratio121 - this.ratio120 / 0.2F);
            if (this.ratio121 <= 0.0F) {
                Screen obj2 = this.screen4;
                this.screen4 = null;
                this.minecraft.gui.setScreen(obj2);
                return;
            }
        } else {
            this.ratio121 = Math.min(1.0F, this.ratio121 + this.ratio120 / 0.34F);
        }

        MenuTheme.Layout obj4 = MenuTheme.layout(graphics.guiWidth(), graphics.guiHeight());
        float f3 = obj4.x(i);
        float f4 = obj4.y(i2);
        float f5 = this.anim("bg.blur", instance.blur, 10.0F);
        float f6 = this.anim("bg.dim", instance.dim, 10.0F);
        UiDrawing.guiShapeRenderer20.render190(
            graphics,
            FIGMA_MAIN_MENU_BACKGROUND,
            0.0F,
            0.0F,
            graphics.guiWidth(),
            graphics.guiHeight(),
            0.0F,
            0.0F,
            1.0F,
            0.0F,
            1.0F,
            -1,
            false
        );
        // Figma's full-frame #e83085 color blend is baked into this background.
        float f7 = 1.0F - (1.0F - this.ratio121) * (1.0F - this.ratio121) * (1.0F - this.ratio121);
        this.ratio136 = f7;
        if (this.screen4 == null && this.ratio121 >= 1.0F) {
            this.count71 = -1;
            this.enabled35 = false;
        }

        graphics.pose().pushMatrix();
        MenuTheme.begin(graphics, obj4);
        this.draw1();
        float f8 = guiShapeRenderer1.opacity();
        this.ratio122 = f8;
        guiShapeRenderer1.draw41(f8 * f7 * MainMenuIntro.menuOpacity());
        for (int gridX = 45; gridX < 1920; gridX += 122) {
            guiShapeRenderer1.render191(graphics, gridX, 0.0F, 1.0F, 1080.0F, 0.0F, 0x03FFFFFF);
        }
        this.renderFigmaMenu(graphics, f3, f4);
        MainMenuIntro.draw(graphics);

        if (!this.label110.isEmpty() && obj - this.stamp14 < 3000000000L) {
            float obj3 = Math.min(1.0F, (float)(3000000000L - (obj - this.stamp14)) / 4.0E8F);
            guiShapeRenderer1.draw41(f8 * obj3);
            float f9 = UiDrawing.width(UiDrawing.face15, this.label110, 12.0F) + 28.0F;
            render24(graphics, 960.0F - f9 / 2.0F, 956.0F, f9, 32.0F, 10.0F);
            UiDrawing.measure8(graphics, UiDrawing.face15, this.label110, 960.0F, 972.0F, 12.0F, UiDrawing.computeIndex47());
        }

        guiShapeRenderer1.draw41(f8);
        MenuTheme.end(graphics);
        graphics.pose().popMatrix();
    }

    public void resumeFromMusic() { this.ratio121 = 1F; this.screen4 = null; this.enabled35 = false; }

    private void renderFigmaMenu(GuiGraphicsExtractor graphics, float mouseX, float mouseY) {
        final float x = 770.0F;
        final float w = 380.0F;
        final int pink = 0xFFFF63AE;
        final int white = 0xFFFFFFFF;
        final int muted = 0x8CFFFFFF;
        final int glass = 0x11FFFFFF;

        if (!(this.minecraft.gui.screen() instanceof MusicPopupScreen)) {
        FigmaUi.glass(graphics, 811.5F, 40.0F, 297.0F, 42.0F, 21.0F, 0x0DFF63AE);
        var media = ru.veylance.client.util.MediaPlaybackService.INSTANCE;
        var track = media.track();
        boolean playing = track != null && track.playing();
        var cover = track == null ? null : media.cover();
        if (cover != null) guiShapeRenderer1.render190(graphics,cover,822.5F,51,20,20,10,0,1,0,1,-1,false);
        else FigmaUi.icon(graphics, "cover", 822.5F, 51, 20, 20, -1);
        var medium = FontRenderer.Face.SF_MEDIUM;
        var regular = FontRenderer.Face.SF_REGULAR;
        String title = track == null ? "Music" : java.util.Objects.toString(track.title(),"Music");
        String artist = track == null ? "Nothing playing" : java.util.Objects.toString(track.artist(),"");
        UiDrawing.text(graphics,medium,UiDrawing.resolveLabel5(medium,title,14,99),852.5F,61,14,white);
        UiDrawing.text(graphics,regular,UiDrawing.resolveLabel5(regular,artist,14,115),959,61,14,0x66FFFFFF);
        for (int i = 0; i < 6; i++) {
            int height = playing ? 3 + (int)(7 * Math.abs(Math.sin(System.nanoTime() / 160000000.0 + i))) : 3;
            guiShapeRenderer1.render191(graphics, 1082.5F + i * 2.0F, 67.0F - height, 1.0F, height, 0.5F, pink);
        }

        }

        FigmaUi.glass(graphics, 901.0F, 220.0F, 118.0F, 36.0F, 18.0F, 0x0DFF63AE);
        guiShapeRenderer1.render190(graphics, FIGMA_HOME_ICON, 912.0F, 231.0F, 14.0F, 14.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
        UiDrawing.text(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_SEMIBOLD, "Main menu", 936.0F, 240.0F, 12.0F, pink);
        UiDrawing.measure8(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_MEDIUM, "Welcome to", 960.0F, 286.0F, 16.0F, white);
        UiDrawing.measure8(graphics, FontRenderer.Face.UNBOUNDED_SEMIBOLD, "Veylance", 960.0F, 321.0F, 36.0F, pink);
        UiDrawing.measure8(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_REGULAR, "Everything is ready to launch", 960.0F, 367.0F, 14.0F, 0x59FFFFFF);
        UiDrawing.measure8(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_REGULAR, "Choose a mode and dominate everyone.", 960.0F, 383.0F, 14.0F, 0x59FFFFFF);

        for (int i = 0; i < FIGMA_ACTIONS.length; i++) {
            float bx = i < 3 ? x : x + (i == 4 ? 196.0F : 0.0F);
            float by = i < 3 ? 452.0F + i * 60.0F : 632.0F;
            float bw = i < 3 ? w : 184.0F;
            boolean hovered = MenuTheme.inside(mouseX, mouseY, bx, by, bw, 48.0F);
            boolean focused = this.count68 == i;
            float hover = this.anim("figma.button." + i, hovered || focused ? 1F : 0F, 14F);
            int fill = MenuTheme.mix(i == 0 ? pink : glass, i == 0 ? 0xFFFF82BF : 0x25FFFFFF, hover);
            FigmaUi.glass(graphics, bx, by, bw, 48, 12, i == 0 ? (fill & 0xFFFFFF) | 0xF9_000000 : fill);
            UiDrawing.text(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_MEDIUM, FIGMA_ACTIONS[i], bx + 19.0F, by + 24.0F, 14.0F, i == 0 ? white : MenuTheme.mix(muted, white, hover));
            guiShapeRenderer1.render190(graphics, FIGMA_ICONS[i], bx + bw - 31.0F, by + 17.0F, 14.0F, 14.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
        }

        UiDrawing.measure8(graphics, FontRenderer.Face.GOOGLE_SANS_FLEX_MEDIUM, "Kazan", 960.0F, 901.0F, 14.0F, white);
        UiDrawing.measure8(graphics, FontRenderer.Face.UNBOUNDED_SEMIBOLD, LocalTime.now(java.time.ZoneId.of("Europe/Moscow")).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")), 960.0F, 936.0F, 36.0F, pink);
        FigmaUi.footer(graphics);
    }

    private void render18(GuiGraphicsExtractor graphics) {
        float obj = interpolate2();
        float f = smooth(this.ratio119 * 1.6F);
        MenuBackgrounds.Background background = MenuBackgrounds.current();
        MenuBackgrounds.Background background2 = MenuBackgrounds.previous();
        int i = background2 == null ? background.particles() : MenuTheme.mix(background2.particles(), background.particles(), smooth(MenuBackgrounds.transition()));

        for (int i2 = 0; i2 < 72; i2++) {
            float obj2 = ((ratioArray11[i2] + obj * ratioArray13[i2]) % 1180.0F + 1180.0F) % 1180.0F - 50.0F;
            float f2 = ratioArray10[i2] + (float)Math.sin(obj * 0.45 + ratioArray15[i2]) * ratioArray14[i2] + MenuTheme.ratio174 * ratioArray12[i2] * 4.0F;
            float f3 = smooth((obj2 + 40.0F) / 140.0F) * smooth((1100.0F - obj2) / 180.0F);
            float f4 = 0.6F + 0.4F * (float)Math.sin(obj * 1.3F + ratioArray15[i2] * 3.0F);
            float f5 = ratioArray16[i2] * f3 * f4 * f;
            if (!(f5 < 0.01F)) {
                guiShapeRenderer1.dot(graphics, f2, obj2, ratioArray12[i2], MenuTheme.computeIndex11(i, f5));
            }
        }
    }

    private static String resolveLabel4() {
        int hour = LocalTime.now().getHour();
        return hour >= 5 && hour < 12
            ? "Доброе утро,"
            : (hour >= 12 && hour < 17 ? "Добрый день," : (hour >= 17 && hour < 23 ? "Добрый вечер," : "Доброй ночи,"));
    }

    private void render17(GuiGraphicsExtractor graphics, float f, float f2) {
        float obj = smooth(this.ratio119 * 1.6F);
        float f3 = (1.0F - obj) * 14.0F;
        float f4 = guiShapeRenderer1.opacity();
        guiShapeRenderer1.draw41(this.ratio122 * obj);
        UiDrawing.icon(graphics, "moon", 42.0F, 35.0F, 22.0F, UiDrawing.computeIndex47());
        float f5 = UiDrawing.text(graphics, UiDrawing.face16, "Veylance", 72.0F, 46.5F, 19.0F, UiDrawing.computeIndex47());
        UiDrawing.text(graphics, UiDrawing.face18, SharedConstants.getCurrentVersion().name(), 72.0F + f5 + 5.0F, 47.5F, 10.0F, MenuTheme.sub());
        guiShapeRenderer1.draw41(f4 * obj);
        float f6 = 80.0F * interpolate1(this.ratio128);
        float f7 = 440.0F + f3 - f6 + (1.0F - this.ratio136) * 16.0F;
        guiShapeRenderer1.draw41(f4 * obj * (1.0F - interpolate1(Math.min(1.0F, this.ratio128 * 1.6F))));
        UiDrawing.measure8(graphics, UiDrawing.face15, resolveLabel4(), 960.0F, f7 + 10.0F, 15.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.82F));
        String str = ClientProfile.name();
        UiDrawing.measure8(graphics, UiDrawing.face16, str, 960.0F, f7 + 56.0F, 52.0F, UiDrawing.computeIndex47());
        guiShapeRenderer1.draw41(f4);
        this.render21(graphics, f, f2, f7 + 116.0F);
    }

    private void process28() {
        String lastMpIp = this.minecraft.options.lastMpIp;
        if (lastMpIp != null && !lastMpIp.isBlank()) {
            if (this.serverData3 == null || !lastMpIp.equals(this.label114)) {
                ServerList serverList = new ServerList(this.minecraft);
                serverList.load();
                ServerData serverData = serverList.get(lastMpIp);
                this.serverData3 = serverData != null ? serverData : new ServerData(lastMpIp, lastMpIp, Type.OTHER);
                this.label114 = lastMpIp;
                this.label116 = this.serverData3.name;
                if (this.faviconTexture != null) {
                    this.faviconTexture.close();
                    this.faviconTexture = null;
                }
            }

            if (this.faviconTexture == null) {
                this.faviconTexture = FaviconTexture.forServer(this.minecraft.getTextureManager(), this.serverData3.ip);
                this.enabled31 = false;
                this.process32(this.serverData3.getIconBytes());
            }

            if (this.serverData3.state() != State.SUCCESSFUL && this.serverData3.state() != State.PINGING) {
                this.ping(this.serverData3);
            }
        } else {
            this.serverData3 = null;
            this.label114 = "";
        }
    }

    private void ping(ServerData serverData) {
        serverData.setState(State.PINGING);
        serverData.ping = -1L;
        Util.nonCriticalIoPool().execute(makeRunnable356(this, serverData));
    }

    private void process32(byte[] bytes) {
        if (this.faviconTexture != null && bytes != null) {
            try {
                this.faviconTexture.upload(NativeImage.read(bytes));
                this.enabled31 = true;
            } catch (Throwable failure) {
                if (!(failure instanceof Exception ex)) {
                    throw Exceptions.rethrow(failure);
                }

                this.enabled31 = false;
            }
        }

    }

    private String formatText() {
        if (this.serverData3 == null) {
            return "";
        }

        if (this.serverData3.players != null) {
            return String.format(Locale.ROOT, "%,d", this.serverData3.players.online()).replace(',', ' ') + " онлайн";
        }

        return switch (ServerPingStateSwitch.CASE_BY_PING_STATE[this.serverData3.state().ordinal()]) {
            case 1 -> "проверяем…";
            case 2 -> "не отвечает";
            default -> "";
        };
    }

    private void render21(GuiGraphicsExtractor graphics, float f, float f2, float f3) {
        this.ratio137 = f3;
        if (this.serverData3 != null) {
            float obj = smooth((this.ratio119 - 0.32F) / 0.5F) * (1.0F - interpolate1(this.ratio128 * 1.6F));
            if (!(obj <= 0.002F)) {
                float obj3 = f3 + (1.0F - obj) * 14.0F;
                float f4 = guiShapeRenderer1.opacity();
                guiShapeRenderer1.draw41(f4 * obj);
                float f5 = this.compute7("srv", MenuTheme.inside(f, f2, 730.0F, this.ratio137, 460.0F, 84.0F));
                render24(graphics, 730.0F, obj3, 460.0F, 84.0F, 14.0F);
                if (f5 > 0.01F) {
                    guiShapeRenderer1.render191(graphics, 730.0F, obj3, 460.0F, 84.0F, 14.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.03F * f5));
                }

                if (this.enabled31 && this.faviconTexture != null && !this.faviconTexture.isClosed()) {
                    guiShapeRenderer1.render190(graphics, this.faviconTexture.textureLocation(), 746.0F, obj3 + 16.0F, 52.0F, 52.0F, 11.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
                } else {
                    guiShapeRenderer1.render191(graphics, 746.0F, obj3 + 16.0F, 52.0F, 52.0F, 11.0F, UiDrawing.computeIndex18());
                    String str = this.label116.isBlank() ? "?" : this.label116.substring(0, Math.min(2, this.label116.length())).toUpperCase(Locale.ROOT);
                    UiDrawing.measure8(graphics, UiDrawing.face16, str, 772.0F, obj3 + 42.0F, 16.0F, UiDrawing.computeIndex47());
                }

                float obj4 = 814.0F;
                float f6 = 1060.0F;
                float f7 = f6 - 14.0F - obj4;
                UiDrawing.text(graphics, UiDrawing.face14, "Последний сервер", obj4, obj3 + 25.0F, 10.5F, MenuTheme.mute());
                UiDrawing.text(graphics, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, this.label116, 15.0F, f7), obj4, obj3 + 43.0F, 15.0F, UiDrawing.computeIndex47());
                float f8 = UiDrawing.text(
                    graphics, UiDrawing.face18, UiDrawing.resolveLabel5(UiDrawing.face18, this.serverData3.ip, 10.5F, f7 * 0.6F), obj4, obj3 + 62.0F, 10.5F, MenuTheme.sub()
                );
                String str2 = this.formatText();
                if (!str2.isEmpty()) {
                    UiDrawing.text(graphics, UiDrawing.face14, str2, obj4 + f8 + 16.0F, obj3 + 62.0F, 10.5F, MenuTheme.mute());
                }

                float obj2 = this.compute7("srv.play", MenuTheme.inside(f, f2, f6, this.ratio137 + 22.0F, 114.0F, 40.0F));
                guiShapeRenderer1.render191(graphics, f6, obj3 + 22.0F, 114.0F, 40.0F, 10.0F, UiDrawing.computeIndex30(obj2));
                float f9 = 21.0F + UiDrawing.width(UiDrawing.face16, "Играть", 12.5F);
                float f10 = f6 + (114.0F - f9) / 2.0F;
                UiDrawing.icon(graphics, "play", f10, obj3 + 35.5F, 13.0F, UiDrawing.computeIndex36());
                UiDrawing.text(graphics, UiDrawing.face16, "Играть", f10 + 21.0F, obj3 + 42.0F, 12.5F, UiDrawing.computeIndex36());
                guiShapeRenderer1.draw41(f4);
            }
        }
    }

    private void draw1() {
        float obj = 6.0F;

        for (int i = 0; i < itemArray.length; i++) {
            this.ratioArray18[i] = 31.0F + UiDrawing.width(UiDrawing.face15, itemArray[i].label(), 11.5F) + 12.0F;
            if (i == 5) {
                obj += 9.0F;
            }

            obj += this.ratioArray18[i] + (i < itemArray.length - 1 ? 4.0F : 0.0F);
        }

        this.ratio117 = obj + 6.0F;
        this.ratio116 = Math.round(960.0F - this.ratio117 / 2.0F);
        float f = this.ratio116 + 6.0F;

        for (int i2 = 0; i2 < itemArray.length; i2++) {
            if (i2 == 5) {
                f += 2.0F;
                this.ratio118 = f;
                f += 7.0F;
            }

            this.ratioArray17[i2] = f;
            f += this.ratioArray18[i2] + 4.0F;
        }
    }

    private void render14(GuiGraphicsExtractor graphics, float f, float f2) {
        float obj = smooth((this.ratio119 - 0.22F) / 0.5F);
        if (!(obj <= 0.001F)) {
            float obj2 = guiShapeRenderer1.opacity();
            guiShapeRenderer1.draw41(this.ratio122 * obj);
            graphics.pose().pushMatrix();
            graphics.pose().translate(0.0F, (1.0F - obj) * 30.0F);
            render24(graphics, this.ratio116, 1008.0F, this.ratio117, 44.0F, 14.0F);
            guiShapeRenderer1.render191(graphics, this.ratio118, 1020.0F, 1.0F, 20.0F, 0.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.08F));
            float f3 = interpolate1(this.ratio128);

            for (int i = 0; i < itemArray.length; i++) {
                MainMenuScreen.Item obj3 = itemArray[i];
                float f4 = this.ratioArray18[i];
                boolean flag = MenuTheme.inside(f, f2, this.ratioArray17[i], 1014.0F, f4, 32.0F) || this.count68 == i;
                this.ratioArray19[i] = MenuTheme.approach(this.ratioArray19[i], flag ? 1.0F : 0.0F, this.ratio120, 16.0F);
                float f5 = this.ratioArray19[i];
                float f6 = i == 3 ? f3 : 0.0F;
                float f7 = i == this.count71 ? 1.0F - this.ratio136 : 0.0F;
                if (i == 5 && f5 > 0.01F) {
                    guiShapeRenderer1.render191(graphics, this.ratioArray17[i], 1014.0F, f4, 32.0F, 9.0F, MenuTheme.computeIndex11(15029075, 0.14F * f5));
                } else if (f5 > 0.01F) {
                    guiShapeRenderer1.render191(graphics, this.ratioArray17[i], 1014.0F, f4, 32.0F, 9.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.07F * f5 * (1.0F - f6) * (1.0F - f7)));
                }

                if (f6 > 0.01F) {
                    guiShapeRenderer1.render191(graphics, this.ratioArray17[i], 1014.0F, f4, 32.0F, 9.0F, MenuTheme.computeIndex11(UiDrawing.accent(), 0.22F * f6));
                }

                if (f7 > 0.01F) {
                    guiShapeRenderer1.render191(graphics, this.ratioArray17[i], 1014.0F, f4, 32.0F, 9.0F, MenuTheme.computeIndex11(UiDrawing.accent(), 0.16F * f7));
                }

                int obj4 = i == 5 ? -1748141 : UiDrawing.mix(UiDrawing.mix(MenuTheme.sub(), UiDrawing.computeIndex47(), f5), UiDrawing.computeIndex47(), Math.max(f6, f7));
                float f8 = this.ratioArray17[i] + 11.0F;
                float f9 = 1030.0F;
                if (obj3.icon().equals("gallery")) {
                    galleryIcon(graphics, f8, f9 - 6.5F, 13.0F, obj4);
                } else {
                    UiDrawing.icon(graphics, obj3.icon(), f8, f9 - 6.5F, 13.0F, obj4);
                }

                UiDrawing.text(graphics, UiDrawing.face15, obj3.label(), f8 + 20.0F, f9, 11.5F, obj4);
            }

            graphics.pose().popMatrix();
            guiShapeRenderer1.draw41(obj2);
        }
    }

    public static void galleryIcon(GuiGraphicsExtractor graphics, float f, float f2, float f3, int i) {
        float obj = f3 / 16.0F;
        guiShapeRenderer1.outline(graphics, f + 1.0F * obj, f2 + 2.0F * obj, 14.0F * obj, 12.0F * obj, 2.2F * obj, i, 1.5F * obj);
        guiShapeRenderer1.render191(graphics, f + 4.0F * obj, f2 + 5.0F * obj, 2.6F * obj, 2.6F * obj, 1.3F * obj, i);
        guiShapeRenderer1.render191(graphics, f + 3.5F * obj, f2 + 10.4F * obj, 9.0F * obj, 1.5F * obj, 0.75F * obj, i);
    }

    private static String link(int i) {
        if (properties1 == null) {
            properties1 = new Properties();
            Path path = ClientPaths.resolvePath("veylance/links.properties");

            try (BufferedReader bufferedReader = Files.newBufferedReader(path)) {
                properties1.load(bufferedReader);
            } catch (Throwable failure) {
                if (!(failure instanceof Exception ex)) {
                    throw Exceptions.rethrow(failure);
                }
            }
        }

        String obj = properties1.getProperty(labelArray10[i], "").trim();
        return obj.startsWith("https://") ? obj : labelArray11[i];

    }

    private void render15(GuiGraphicsExtractor graphics, float f, float f2) {
        float obj = smooth((this.ratio119 - 0.45F) / 0.5F);
        if (!(obj <= 0.001F)) {
            float obj2 = guiShapeRenderer1.opacity();
            guiShapeRenderer1.draw41(obj2 * obj);
            float f3 = 24.0F;

            for (int i = 0; i < labelArray10.length; i++) {
                float obj3 = this.compute7("social." + i, MenuTheme.inside(f, f2, f3, 1010.0F, 40.0F, 40.0F));
                float f4 = obj3 * obj3 * (3.0F - 2.0F * obj3);
                float f5 = 1.0F + 0.1F * f4;
                float f6 = f3 + 20.0F;
                float f7 = 1030.0F - 3.0F * f4;
                if (f4 > 0.01F) {
                    guiShapeRenderer1.render186(graphics, f6 - 28.0F, f7 - 28.0F, 56.0F, 56.0F, 28.0F, MenuTheme.computeIndex11(countArray4[i], 0.4F * f4), 3);
                }

                guiShapeRenderer1.render190(
                    graphics,
                    resourceIdArray3[i],
                    f6 - 20.0F * f5,
                    f7 - 20.0F * f5,
                    40.0F * f5,
                    40.0F * f5,
                    20.0F * f5,
                    0.0F,
                    1.0F,
                    0.0F,
                    1.0F,
                    -1,
                    false
                );
                f3 += 48.0F;
            }

            guiShapeRenderer1.draw41(obj2);
        }
    }

    private int computeIndex9(float f, float f2) {
        float obj = 24.0F;

        for (int i = 0; i < labelArray10.length; i++) {
            if (MenuTheme.inside(f, f2, obj, 1010.0F, 40.0F, 40.0F)) {
                return i;
            }

            obj += 48.0F;
        }

        return -1;
    }

    private static String resolveLabel3(AccountManager.Account account) {
        return account.launcher() ? "Лаунчер" : (account.microsoft() ? "Microsoft · лицензия" : "Обычный");
    }

    private float measure1() {
        AccountManager.Account obj = AccountManager.INSTANCE.active();
        if (obj == null) {
            return 0.0F;
        }

        float obj2 = Math.max(Math.min(200.0F, UiDrawing.width(UiDrawing.face16, obj.name(), 12.5F)), UiDrawing.width(UiDrawing.face14, resolveLabel3(obj), 10.5F));
        return Math.max(230.0F, 49.0F + obj2 + 16.0F + 10.0F + 14.0F);
    }

    private void render20(GuiGraphicsExtractor graphics, float f, float f2) {
        AccountManager.Account obj = AccountManager.INSTANCE.active();
        float f3 = smooth((this.ratio119 - 0.3F) / 0.5F);
        if (obj != null && !(f3 <= 0.001F)) {
            AccountScreen.touch(obj);
            float f4 = guiShapeRenderer1.opacity();
            guiShapeRenderer1.draw41(this.ratio122 * f3 * (this.enabled35 ? this.ratio136 : 1.0F));
            float f5 = this.measure1();
            this.ratio140 = this.ratio140 <= 0.0F ? f5 : MenuTheme.approach(this.ratio140, f5, this.ratio120, 9.0F);
            if (Math.abs(this.ratio140 - f5) < 0.05F) {
                this.ratio140 = f5;
            }

            float obj2 = this.ratio140;
            float f6 = 1896.0F - obj2;
            float f7 = interpolate1(this.ratio123);
            float f8 = this.compute7("profile", MenuTheme.inside(f, f2, f6, 24.0F, obj2, 48.0F));
            render24(graphics, f6, 24.0F, obj2, 48.0F, 14.0F);
            if (f8 > 0.01F) {
                guiShapeRenderer1.render191(graphics, f6, 24.0F, obj2, 48.0F, 14.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.05F * f8));
            }

            if (!obj.equals(this.account3)) {
                this.account4 = this.account3;
                this.account3 = obj;
                this.stamp16 = System.nanoTime();
            }

            float obj3 = this.account4 == null ? 1.0F : interpolate1((float)(System.nanoTime() - this.stamp16) / 4.5E8F);
            if (obj3 >= 1.0F) {
                this.account4 = null;
            }

            float obj4 = guiShapeRenderer1.opacity();
            if (this.account4 != null) {
                guiShapeRenderer1.draw41(obj4 * (1.0F - obj3));
                float f9 = 1.0F - 0.25F * obj3;
                graphics.pose().pushMatrix();
                graphics.pose().translate(f6 + 24.0F, 48.0F);
                graphics.pose().scale(f9, f9);
                graphics.pose().translate(-f6 - 24.0F, -48.0F);
                MenuTheme.avatar(graphics, this.account4, f6 + 9.0F, 33.0F, 30.0F, 8.0F);
                graphics.pose().popMatrix();
            }

            guiShapeRenderer1.draw41(obj4 * obj3);
            float f10 = 0.75F + 0.25F * obj3;
            graphics.pose().pushMatrix();
            graphics.pose().translate(f6 + 24.0F, 48.0F);
            graphics.pose().scale(f10, f10);
            graphics.pose().translate(-f6 - 24.0F, -48.0F);
            MenuTheme.avatar(graphics, obj, f6 + 9.0F, 33.0F, 30.0F, 8.0F);
            graphics.pose().popMatrix();
            guiShapeRenderer1.draw41(obj4);
            guiShapeRenderer1.render191(graphics, f6 + 31.0F, 55.0F, 10.0F, 10.0F, 5.0F, fill() | 0xFF000000);
            guiShapeRenderer1.render191(graphics, f6 + 32.0F, 56.0F, 8.0F, 8.0F, 4.0F, -11746422);
            UiDrawing.measure11(
                graphics, "menu.account.name", UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, obj.name(), 12.5F, 200.0F), f6 + 49.0F, 40.0F, 12.5F, UiDrawing.computeIndex47()
            );
            UiDrawing.measure11(graphics, "menu.account.kind", UiDrawing.face14, resolveLabel3(obj), f6 + 49.0F, 57.0F, 10.5F, MenuTheme.mute());
            boolean flag = AccountManager.INSTANCE.resolveAccount() != null;
            graphics.pose().pushMatrix();
            graphics.pose().translate(f6 + obj2 - 18.0F, 48.0F);
            graphics.pose().rotate(flag ? interpolate2() * 6.0F : (float) Math.PI * f7);
            UiDrawing.icon(graphics, flag ? "refresh" : "chevd", -5.0F, -5.0F, 10.0F, UiDrawing.mix(MenuTheme.sub(), UiDrawing.computeIndex47(), Math.max(f8, f7)));
            graphics.pose().popMatrix();
            guiShapeRenderer1.draw41(f4);
        }
    }

    private static List resolveList() {
        AccountManager instance = AccountManager.INSTANCE;
        AccountManager.Account account = instance.active();
        ArrayList list = new ArrayList();

        for (AccountManager.Account account2 : (Iterable<AccountManager.Account>)(Object)(instance.accounts())) {
            if (!account2.equals(account)) {
                list.add(account2);
            }
        }

        return list;
    }

    private int computeIndex8() {
        return Math.max(1, Math.min(5, resolveList().size()));
    }

    private float compute9() {
        return 90.0F;
    }

    private float compute5() {
        return this.compute9() + this.computeIndex8() * 46.0F + 4.0F;
    }

    private float compute3() {
        return this.compute5() + 38.0F + 2.0F + 15.0F;
    }

    private float compute11() {
        return this.compute3() + 34.0F + 8.0F;
    }

    private float compute10(int i) {
        float obj = Math.min(0.45F, 0.08F + 0.05F * i);
        return interpolate1((this.ratio123 - obj) / 0.4F);
    }

    private void render22(GuiGraphicsExtractor graphics, float f, float f2, long l) {
        AccountManager instance = AccountManager.INSTANCE;
        AccountManager.Account account = instance.active();
        List list = resolveList();
        float f3 = this.compute11();
        this.ratio126 = this.ratio126 < 0.0F ? f3 : MenuTheme.approach(this.ratio126, f3, this.ratio120, 14.0F);
        float f4 = Math.max(0.0F, Math.min(1.0F, this.ratio123 / 0.6F));
        float f5 = 1.0F - (float)Math.pow(1.0F - f4, 4.0);
        float f6 = Math.max(48.0F, this.ratio126 * f5);
        float f7 = guiShapeRenderer1.opacity();
        guiShapeRenderer1.draw41(f7 * smooth(this.ratio123 / 0.25F));
        graphics.pose().pushMatrix();
        graphics.pose().translate(0.0F, -(1.0F - f5) * 6.0F);
        render24(graphics, 1588.0F, 80.0F, 308.0F, f6, 16.0F);
        guiShapeRenderer1.render184(graphics, 1588.0F, 80.0F, 308.0F, f6);
        float f8 = this.compute10(0);
        guiShapeRenderer1.draw41(f7 * f8);
        if (account != null && !account.equals(this.account5)) {
            this.account6 = this.account5;
            this.account5 = account;
            this.stamp17 = l;
        }

        float obj = this.account6 == null ? 1.0F : Math.min(1.0F, (float)(l - this.stamp17) / 5.6E8F);
        float f9 = obj < 0.5F ? 4.0F * obj * obj * obj : 1.0F - (float)Math.pow(-2.0F * obj + 2.0F, 3.0) / 2.0F;
        if (f9 >= 1.0F) {
            this.account6 = null;
        }

        float obj2 = 88.0F;
        guiShapeRenderer1.render191(graphics, 1596.0F, obj2, 292.0F, 54.0F, 11.0F, UiDrawing.computeIndex18());
        guiShapeRenderer1.render184(graphics, 1596.0F, obj2, 292.0F, 54.0F);
        if (this.account6 != null) {
            guiShapeRenderer1.draw41(f7 * f8 * (1.0F - f9));
            this.render13(graphics, this.account6, 1596.0F + 308.0F * f9, obj2, 292.0F, 1.0F - f9);
        }

        if (account != null) {
            guiShapeRenderer1.draw41(f7 * f8 * Math.min(1.0F, f9 * 1.4F));
            this.render13(graphics, account, 1596.0F - 308.0F * (1.0F - f9), obj2, 292.0F, this.account6 == null ? 1.0F : f9);
        }

        guiShapeRenderer1.render184(graphics, 1588.0F, 80.0F, 308.0F, f6);
        guiShapeRenderer1.draw41(f7 * f8);
        UiDrawing.text(graphics, UiDrawing.face18, "ДРУГИЕ АККАУНТЫ", 1604.0F, 80.0F + this.compute9() - 9.0F, 9.5F, MenuTheme.mute());
        float f10 = 80.0F + this.compute9();
        float f11 = this.computeIndex8() * 46.0F;
        this.ratio124 = Math.max(0.0F, Math.min(Math.max(0.0F, (list.size() - 5) * 46.0F), this.ratio124));
        this.ratio125 = MenuTheme.approach(this.ratio125, this.ratio124, this.ratio120, 16.0F);
        guiShapeRenderer1.render184(graphics, 1588.0F, f10, 308.0F, Math.max(0.0F, Math.min(f11, 80.0F + f6 - f10)));
        if (list.isEmpty()) {
            guiShapeRenderer1.draw41(f7 * this.compute10(1));
            UiDrawing.text(graphics, UiDrawing.face15, "Добавьте ник ниже или войдите через Microsoft", 1604.0F, f10 + 22.0F, 11.5F, MenuTheme.mute());
        }

        for (int i = 0; i < list.size(); i++) {
            AccountManager.Account obj3 = (AccountManager.Account)list.get(i);
            String str = "sw.y." + obj3.id();
            if (!this.table8.containsKey(str)) {
                this.table8.put(str, i * 46.0F);
                if (this.ratio123 > 0.95F) {
                    this.table8.put("sw.p." + obj3.id(), 0.0F);
                }
            }

            float obj4 = f10 + this.anim(str, i * 46.0F, 13.0F) - this.ratio125;
            float f12 = this.anim("sw.p." + obj3.id(), 1.0F, 9.0F);
            if (!(obj4 + 44.0F < f10) && !(obj4 > f10 + f11)) {
                float obj5 = this.compute10(1 + Math.min(i, 5)) * Math.max(f12, 0.35F + 0.65F * f12);
                if (!(obj5 <= 0.002F)) {
                    guiShapeRenderer1.draw41(f7 * obj5);
                    float f13 = f12 < 0.999F ? -(1.0F - f12) * 308.0F : (1.0F - obj5) * 12.0F;
                    boolean flag = !this.enabled30 && MenuTheme.inside(f, f2, 1596.0F, obj4, 292.0F, 44.0F) && f2 >= f10 && f2 < f10 + f11;
                    float f14 = this.compute7("sw.row." + obj3.id(), flag);
                    if (f14 > 0.01F) {
                        guiShapeRenderer1.render191(graphics, 1596.0F + f13, obj4, 292.0F, 44.0F, 10.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.06F * f14));
                    }

                    MenuTheme.avatar(graphics, obj3, 1596.0F + f13 + 8.0F, obj4 + 8.0F, 28.0F, 7.0F);
                    float f15 = 1596.0F + f13 + 46.0F;
                    float f16 = UiDrawing.text(
                        graphics, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, obj3.name(), 13.0F, 176.0F), f15, obj4 + 16.0F, 13.0F, UiDrawing.computeIndex47()
                    );
                    if (instance.check7(obj3)) {
                        UiDrawing.icon(graphics, "star", f15 + f16 + 6.0F, obj4 + 10.5F, 11.0F, UiDrawing.computeIndex47());
                    }

                    float obj6 = f15;
                    if (obj3.microsoft()) {
                        AccountScreen.microsoftLogo(graphics, f15, obj4 + 26.0F, 8.0F);
                        obj6 = f15 + 13.0F;
                    }

                    String obj7 = obj3.microsoft() ? "Microsoft" : "Обычный";
                    long l2 = AccountScreen.lastLogin(obj3);
                    if (l2 > 0L) {
                        obj7 = obj7 + " · " + AccountScreen.ago(l2, false);
                    }

                    UiDrawing.text(graphics, UiDrawing.face18, UiDrawing.resolveLabel5(UiDrawing.face18, obj7, 10.0F, 176.0F), obj6, obj4 + 30.0F, 10.0F, MenuTheme.mute());
                    float f18 = 1596.0F + f13 + 292.0F - 8.0F;
                    if (obj3.equals(instance.resolveAccount())) {
                        graphics.pose().pushMatrix();
                        graphics.pose().translate(f18 - 9.0F, obj4 + 22.0F);
                        graphics.pose().rotate(interpolate2() * 6.0F);
                        UiDrawing.icon(graphics, "refresh", -6.0F, -6.0F, 12.0F, MenuTheme.mute());
                        graphics.pose().popMatrix();
                    } else {
                        float obj8 = UiDrawing.width(UiDrawing.face16, "Войти", 11.5F) + 16.0F;
                        if (f14 < 0.99F && i < 9) {
                            float obj9 = guiShapeRenderer1.opacity();
                            guiShapeRenderer1.draw41(obj9 * (1.0F - f14));
                            guiShapeRenderer1.render191(graphics, f18 - 20.0F, obj4 + 12.0F, 20.0F, 20.0F, 5.0F, UiDrawing.computeIndex18());
                            UiDrawing.measure8(graphics, UiDrawing.face18, String.valueOf(i + 1), f18 - 10.0F, obj4 + 22.0F, 10.0F, MenuTheme.mute());
                            guiShapeRenderer1.draw41(obj9);
                        }

                        if (f14 > 0.01F) {
                            float obj11 = guiShapeRenderer1.opacity();
                            guiShapeRenderer1.draw41(obj11 * f14);
                            guiShapeRenderer1.render191(graphics, f18 - obj8, obj4 + 10.0F, obj8, 24.0F, 6.0F, UiDrawing.accent());
                            UiDrawing.measure8(graphics, UiDrawing.face16, "Войти", f18 - obj8 / 2.0F, obj4 + 22.0F, 11.5F, UiDrawing.computeIndex36());
                            guiShapeRenderer1.draw41(obj11);
                        }
                    }
                }
            }
        }

        this.render16(graphics, 1596.0F, f10, 292.0F, f7 * this.compute10(1));
        guiShapeRenderer1.render184(graphics, 1588.0F, 80.0F, 308.0F, f6);
        float f19 = 80.0F + this.compute5();
        float f20 = this.compute10(7);
        guiShapeRenderer1.draw41(f7 * f20);
        this.ratio127 = Math.max(0.0F, this.ratio127 - this.ratio120 / 0.6F);
        float f21 = this.ratio127 > 0.0F ? (float)Math.sin((l - this.stamp15) / 1.0E9 * 55.0) * 5.0F * this.ratio127 * this.ratio127 : 0.0F;
        float f22 = 1596.0F + f21;
        float f23 = this.anim("sw.field", this.enabled30 ? 1.0F : 0.0F, 14.0F);
        boolean flag2 = AccountManager.check12(this.menuTextField5.label146.strip());
        guiShapeRenderer1.render191(graphics, f22, f19, 292.0F, 38.0F, 10.0F, UiDrawing.computeIndex18());
        int i2 = UiDrawing.mix(UiDrawing.mix(UiDrawing.line(), MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.45F), f23), MenuTheme.computeIndex11(16737920, 0.9F), this.ratio127);
        UiDrawing.icon(graphics, flag2 && this.enabled30 ? "user" : "plus", f22 + 11.0F, f19 + 12.5F, 13.0F, flag2 && this.enabled30 ? UiDrawing.computeIndex47() : MenuTheme.mute());
        this.menuTextField5.count139 = UiDrawing.computeIndex47();
        this.menuTextField5.count140 = MenuTheme.mute();
        this.menuTextField5.count141 = UiDrawing.computeIndex47();
        this.menuTextField5.draw(graphics, f22 + 31.0F, f19, 225.0F, 38.0F, this.ratio120, l);
        guiShapeRenderer1.render184(graphics, 1588.0F, 80.0F, 308.0F, f6);
        float f24 = this.compute7("sw.dice", MenuTheme.inside(f, f2, f22 + 292.0F - 31.0F, f19 + 7.0F, 24.0F, 24.0F));
        guiShapeRenderer1.render191(graphics, f22 + 292.0F - 31.0F, f19 + 7.0F, 24.0F, 24.0F, 6.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.08F + 0.06F * f24));
        UiDrawing.render37(graphics, this.enabled30 && flag2 ? "login" : "dice", f22 + 292.0F - 19.0F, f19 + 19.0F, 13.0F, UiDrawing.computeIndex47());
        float f25 = 80.0F + this.compute3();
        float f26 = this.compute10(8);
        guiShapeRenderer1.draw41(f7 * f26);
        guiShapeRenderer1.render191(graphics, 1596.0F, f25 - 8.0F, 292.0F * f26, 1.0F, 0.0F, UiDrawing.line());
        float f27 = 143.0F;
        String[] strings = new String[]{"Microsoft", "Все аккаунты"};

        for (int i3 = 0; i3 < 2; i3++) {
            float obj10 = 1596.0F + i3 * (f27 + 6.0F) + (1.0F - f26) * 10.0F;
            float f17 = this.compute7("sw.act." + i3, MenuTheme.inside(f, f2, 1596.0F + i3 * (f27 + 6.0F), f25, f27, 34.0F));
            guiShapeRenderer1.render191(graphics, obj10, f25, f27, 34.0F, 10.0F, UiDrawing.mix(UiDrawing.computeIndex18(), MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.14F), 0.5F * f17));
            float f28 = 20.0F + UiDrawing.width(UiDrawing.face16, strings[i3], 12.0F);
            float f29 = obj10 + (f27 - f28) / 2.0F;
            if (i3 == 0) {
                AccountScreen.microsoftLogo(graphics, f29, f25 + 11.0F, 12.0F);
            } else {
                UiDrawing.icon(graphics, "users", f29, f25 + 10.5F, 13.0F, UiDrawing.computeIndex47());
            }

            UiDrawing.text(graphics, UiDrawing.face16, strings[i3], f29 + 20.0F, f25 + 17.0F, 12.0F, UiDrawing.computeIndex47());
        }

        guiShapeRenderer1.draw37();
        graphics.pose().popMatrix();
        guiShapeRenderer1.draw41(f7);
    }

    private void render13(GuiGraphicsExtractor graphics, AccountManager.Account account, float f, float f2, float f3, float f4) {
        MenuTheme.avatar(graphics, account, f + 8.0F, f2 + 8.0F, 38.0F, 9.0F);
        float f5 = 13.0F * f4;
        float f6 = 9.0F * f4;
        guiShapeRenderer1.render191(graphics, f + 8.0F + 34.5F - f5 / 2.0F, f2 + 8.0F + 34.5F - f5 / 2.0F, f5, f5, f5 / 2.0F, fill() | 0xFF000000);
        guiShapeRenderer1.render191(graphics, f + 8.0F + 34.5F - f6 / 2.0F, f2 + 8.0F + 34.5F - f6 / 2.0F, f6, f6, f6 / 2.0F, -11870592);
        UiDrawing.text(graphics, UiDrawing.face16, UiDrawing.resolveLabel5(UiDrawing.face16, account.name(), 14.0F, f3 - 90.0F), f + 57.0F, f2 + 20.0F, 14.0F, UiDrawing.computeIndex47());
        float f7 = f + 57.0F;
        if (account.microsoft()) {
            AccountScreen.microsoftLogo(graphics, f7, f2 + 32.0F, 9.0F);
            f7 += 15.0F;
        }

        UiDrawing.text(graphics, UiDrawing.face18, resolveLabel3(account), f7, f2 + 37.0F, 10.0F, MenuTheme.sub());
        graphics.pose().pushMatrix();
        graphics.pose().translate(f + f3 - 16.0F, f2 + 27.0F);
        graphics.pose().scale(f4, f4);
        UiDrawing.icon(graphics, "check", -7.0F, -7.0F, 14.0F, UiDrawing.computeIndex47());
        graphics.pose().popMatrix();
    }

    private void process27(boolean flag) {
        if (this.enabled29 != flag) {
            this.enabled29 = flag;
            if (flag) {
                this.enabled32 = false;
                this.ratio125 = this.ratio124;
            } else {
                this.process31();
            }
        }
    }

    private void process29() {
        if (!this.enabled30) {
            this.enabled30 = true;
            this.menuTextField5.setFocused(true);
            if (this.minecraft != null && this.minecraft.textInputManager() != null) {
                this.minecraft.onTextInputFocusChange(this, true);
            }
        }
    }

    private void process31() {
        if (this.enabled30) {
            this.enabled30 = false;
            this.menuTextField5.setFocused(false);
            if (this.minecraft != null && this.minecraft.textInputManager() != null) {
                this.minecraft.onTextInputFocusChange(this, false);
            }
        }
    }

    private void apply4() {
        AccountManager instance = AccountManager.INSTANCE;
        String str = this.menuTextField5.label146.strip();
        AccountManager.Account account = AccountManager.check12(str) ? instance.add(str) : null;
        if (account == null) {
            this.ratio127 = 1.0F;
            this.stamp15 = System.nanoTime();
            this.draw2(str.isEmpty() ? "Введите ник" : (AccountManager.check12(str) ? instance.status() : "Ник: 3–16 латинских букв, цифр или _"));
        } else {
            AccountScreen.touch(instance.active());
            if (!instance.activate(account)) {
                this.draw2(instance.status());
            }

            this.menuTextField5.clear();
            this.process31();
            this.ratio124 = 0.0F;
        }
    }

    private void process22(int i) {
        List obj = resolveList();
        if (i >= 0 && i < obj.size()) {
            AccountManager instance = AccountManager.INSTANCE;
            AccountScreen.touch(instance.active());
            AccountManager.Account account = (AccountManager.Account)obj.get(i);
            AccountManager.Account account2 = instance.active();
            float orDefault = (Float)(this.table8.getOrDefault("sw.y." + account.id(), i * 46.0F));
            if (instance.activate(account)) {
                this.entries13.add(new MainMenuScreen.Ghost(account, orDefault, System.nanoTime(), false));
                this.ratio124 = 0.0F;
                if (account2 != null) {
                    this.table8.remove("sw.y." + account2.id());
                    this.table8.put("sw.p." + account2.id(), 0.0F);
                }
            } else {
                this.draw2(instance.status());
            }
        }
    }

    private void apply3(int i) {
        List obj = resolveList();
        if (i >= 0 && i < obj.size()) {
            AccountManager.Account obj2 = (AccountManager.Account)obj.get(i);
            float orDefault = (Float)(this.table8.getOrDefault("sw.y." + obj2.id(), i * 46.0F));
            if (AccountManager.INSTANCE.remove(obj2)) {
                this.entries13.add(new MainMenuScreen.Ghost(obj2, orDefault, System.nanoTime(), true));
                this.draw2("Удалён: " + obj2.name());
            } else {
                this.draw2(AccountManager.INSTANCE.status());
            }
        }
    }

    private void render16(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        long obj = System.nanoTime();
        this.entries13.removeIf(makePredicate54(obj));

        for (MainMenuScreen.Ghost ghost : (Iterable<MainMenuScreen.Ghost>)(Object)(this.entries13)) {
            float obj2 = (float)(obj - ghost.at()) / 3.4E8F;
            float f5 = 1.0F - (1.0F - obj2) * (1.0F - obj2) * (1.0F - obj2);
            float f6 = f + (ghost.removed() ? 70.0F * f5 : (f3 + 16.0F) * f5);
            float f7 = f2 + ghost.y() - this.ratio125;
            guiShapeRenderer1.draw41(f4 * (1.0F - f5));
            if (ghost.removed()) {
                guiShapeRenderer1.render191(graphics, f6, f7, f3, 44.0F, 10.0F, MenuTheme.computeIndex11(16281969, 0.12F * (1.0F - f5)));
            }

            MenuTheme.avatar(graphics, ghost.account(), f6 + 8.0F, f7 + 8.0F, 28.0F, 7.0F);
            UiDrawing.text(
                graphics,
                UiDrawing.face16,
                UiDrawing.resolveLabel5(UiDrawing.face16, ghost.account().name(), 13.0F, f3 - 46.0F - 70.0F),
                f6 + 46.0F,
                f7 + 16.0F,
                13.0F,
                UiDrawing.computeIndex47()
            );
            UiDrawing.text(
                graphics, UiDrawing.face18, ghost.removed() ? "удалён" : "выбран", f6 + 46.0F, f7 + 30.0F, 10.0F, ghost.removed() ? -495247 : MenuTheme.mute()
            );
        }

        guiShapeRenderer1.draw41(f4);
    }

    private int computeIndex10() {
        return (MenuBackgrounds.all().size() + 1 + 3) / 4;
    }

    private float compute6() {
        int obj = Math.min(2, this.computeIndex10());
        return obj * 129.0F + (obj - 1) * 12.0F;
    }

    private float compute8() {
        return 66.0F + this.compute6() + 14.0F + 1.0F + 14.0F + 39.0F + 14.0F + 62.0F + 14.0F + 34.0F + 16.0F;
    }

    private void process26() {
        this.ratio135 = this.compute8();
        float f = this.ratioArray17[3] + this.ratioArray18[3] / 2.0F;
        this.ratio133 = Math.round(Math.min(1148.0F, Math.max(32.0F, f - 370.0F)));
        this.ratio134 = Math.round(994.0F - this.ratio135);
    }

    private void process23() {
        List obj = MenuBackgrounds.all();
        boolean empty = this.table9.isEmpty();
        int i = 0;
        Iterator it = obj.iterator();

        while (it.hasNext()) {
            String obj2 = ((MenuBackgrounds.Background)it.next()).id();
            boolean flag = this.tracked5.contains(obj2);
            float f = MenuTheme.approach((Float)this.table9.getOrDefault(obj2, empty ? 1.0F : 0.0F), flag ? 0.0F : 1.0F, this.ratio120, flag ? 14.0F : 10.0F);
            this.table9.put(obj2, f);
            float f2 = i;
            this.table10.put(obj2, this.table10.containsKey(obj2) ? MenuTheme.approach((Float)this.table10.get(obj2), f2, this.ratio120, 12.0F) : f2);
            if (!flag) {
                i++;
            }
        }

        this.table10.put("+add", this.table10.containsKey("+add") ? MenuTheme.approach((Float)this.table10.get("+add"), i, this.ratio120, 12.0F) : i);

        for (String str : (Iterable<String>)(Object)(List.copyOf(this.tracked5))) {
            if (!((Float)this.table9.getOrDefault(str, 0.0F) > 0.02F)) {
                this.tracked5.remove(str);
                this.table9.remove(str);
                this.table10.remove(str);
                List list = MenuBackgrounds.all();

                for (int i2 = 0; i2 < list.size(); i2++) {
                    if (((MenuBackgrounds.Background)list.get(i2)).id().equals(str)) {
                        MenuBackgrounds.delete(i2);
                        break;
                    }
                }
            }
        }
    }

    private float[] compute12(float f) {
        int obj = (int)Math.floor(f);
        float f2 = f - obj;
        float f3 = this.ratio133 + 16.0F + obj % 4 * 180.0F;
        float f4 = this.ratio134 + 66.0F + obj / 4 * 141.0F - this.ratio130;
        int i = obj + 1;
        float f5 = this.ratio133 + 16.0F + i % 4 * 180.0F;
        float f6 = this.ratio134 + 66.0F + i / 4 * 141.0F - this.ratio130;
        return new float[]{f3 + (f5 - f3) * f2, f4 + (f6 - f4) * f2, obj % 4};
    }

    private void render19(GuiGraphicsExtractor graphics, float f, float f2, long l) {
        this.process23();
        this.process26();
        MenuBackdropSettings instance = MenuBackdropSettings.INSTANCE;
        float f3 = guiShapeRenderer1.opacity();
        float f4 = compute4(Math.min(1.0F, this.ratio128 / 0.75F));
        float f5 = this.ratioArray17[3];
        float f6 = this.ratioArray18[3];
        float f7 = f5 + (this.ratio133 - f5) * f4;
        float f8 = 1014.0F + (this.ratio134 - 1014.0F) * f4;
        float f9 = f6 + (740.0F - f6) * f4;
        float f10 = 32.0F + (this.ratio135 - 32.0F) * f4;
        guiShapeRenderer1.draw41(f3 * Math.min(1.0F, this.ratio128 * 4.0F));
        render24(graphics, f7, f8, Math.max(1.0F, f9), Math.max(1.0F, f10), 13.0F + 5.0F * Math.min(1.0F, f4));
        guiShapeRenderer1.render191(graphics, f7, f8, Math.max(1.0F, f9), Math.max(1.0F, f10), 13.0F + 5.0F * Math.min(1.0F, f4), light() ? -2130706433 : 1712263447);
        float f11 = smooth((this.ratio128 - 0.3F) / 0.6F);
        if (f11 <= 0.005F) {
            guiShapeRenderer1.draw41(f3);
        } else {
            guiShapeRenderer1.draw41(f3 * f11);
            guiShapeRenderer1.render184(graphics, f7, f8, Math.max(1.0F, f9), Math.max(1.0F, f10));
            graphics.pose().pushMatrix();
            graphics.pose().translate(0.0F, (1.0F - f11) * 10.0F);
            float f12 = this.ratio133 + 16.0F;
            float f13 = this.ratio134 + 16.0F;
            UiDrawing.text(graphics, UiDrawing.face16, "Фон меню", f12, f13 + 10.0F, 15.0F, UiDrawing.computeIndex47());
            UiDrawing.text(graphics, UiDrawing.face14, "Клик — применить, ПКМ по своему фону — удалить", f12, f13 + 29.5F, 11.5F, MenuTheme.sub());
            List list = MenuBackgrounds.all();
            int i = 0;
            Iterator it = list.iterator();

            while (it.hasNext()) {
                if (((MenuBackgrounds.Background)it.next()).custom()) {
                    i++;
                }
            }

            String obj6 = list.size() + " сцен" + (i > 0 ? " · " + i + " своих" : "");
            float f29 = UiDrawing.width(UiDrawing.face18, obj6, 10.5F);
            UiDrawing.text(graphics, UiDrawing.face18, obj6, f12 + 708.0F - 24.0F - f29, f13 + 10.0F, 10.5F, MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.7F));
            float f14 = this.compute7("pick.close", MenuTheme.inside(f, f2, f12 + 708.0F - 18.0F, f13, 20.0F, 20.0F));
            UiDrawing.render37(graphics, "x", f12 + 708.0F - 7.0F, f13 + 10.0F, 14.0F, UiDrawing.mix(MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.7F), UiDrawing.computeIndex47(), f14));
            float f15 = this.ratio134 + 66.0F;
            float f16 = this.compute6();
            float f17 = Math.max(0.0F, this.computeIndex10() * 141.0F - 12.0F - f16);
            this.ratio129 = Math.max(0.0F, Math.min(f17, this.ratio129));
            this.ratio130 = MenuTheme.approach(this.ratio130, this.ratio129, this.ratio120, 16.0F);
            ScreenRectangle screenRectangle = guiShapeRenderer1.resolveScreenRectangle2();
            guiShapeRenderer1.render185(graphics, this.ratio133, f15 - 2.0F, 740.0F, f16 + 4.0F);
            int i2 = MenuBackgrounds.index();

            for (int i3 = 0; i3 <= list.size(); i3++) {
                boolean obj = i3 == list.size();
                String str = obj ? "+add" : ((MenuBackgrounds.Background)list.get(i3)).id();
                float f18 = (Float)(obj ? 1.0F : ((Float)smooth((Float)this.table9.getOrDefault(str, 1.0F))));
                if (!(f18 < 0.01F)) {
                    float[] obj2 = this.compute12((Float)this.table10.getOrDefault(str, (float)i3));
                    float f19 = obj2[0];
                    float f20 = obj2[1];
                    if (!(f20 + 129.0F < f15) && !(f20 > f15 + f16)) {
                        boolean obj3 = !this.tracked5.contains(str)
                            && MenuTheme.inside(f, f2, f19, f20, 168.0F, 95.0F)
                            && f2 >= f15
                            && f2 <= f15 + f16;
                        float f21 = this.compute7("tile." + str, obj3);
                        float f22 = guiShapeRenderer1.opacity();
                        guiShapeRenderer1.draw41(f22 * f18);
                        graphics.pose().pushMatrix();
                        float f23 = 0.85F + 0.15F * f18;
                        float f24 = f19 + 84.0F;
                        float f25 = f20 + 47.5F;
                        graphics.pose().translate(f24, f25);
                        graphics.pose().scale(f23, f23);
                        graphics.pose().translate(-f24, -f25);
                        if (obj) {
                            guiShapeRenderer1.render191(graphics, f19, f20, 168.0F, 95.0F, 10.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.04F + 0.04F * f21));
                            render12(graphics, f19, f20, 168.0F, 95.0F, MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.25F + 0.25F * f21));
                            UiDrawing.render37(graphics, "upload", f19 + 84.0F, f20 + 32.0F - f21 * 1.5F, 16.0F, UiDrawing.computeIndex47());
                            UiDrawing.measure8(graphics, UiDrawing.face16, "Свой фон", f19 + 84.0F, f20 + 56.0F, 12.0F, UiDrawing.computeIndex47());
                            UiDrawing.text(graphics, UiDrawing.face15, "Файл", f19 + 2.0F, f20 + 95.0F + 16.0F, 12.5F, MenuTheme.sub());
                            UiDrawing.text(graphics, UiDrawing.face14, "PNG · GIF · MP4", f19 + 2.0F, f20 + 95.0F + 30.5F, 10.5F, MenuTheme.sub());
                        } else {
                            MenuBackgrounds.Background obj4 = (MenuBackgrounds.Background)list.get(i3);
                            boolean flag = i3 == i2;
                            float f26 = this.anim("tile.sel." + str, flag ? 1.0F : 0.0F, 14.0F);
                            float f27 = Math.min(1.0F, 0.99473685F);
                            float f28 = Math.min(1.0F, 1.005291F);
                            int i4 = MenuTheme.mix(-3618616, -1, Math.max(f21, f26));
                            guiShapeRenderer1.render190(
                                graphics,
                                obj4.thumbnail(),
                                f19,
                                f20,
                                168.0F,
                                95.0F,
                                10.0F,
                                0.5F - f27 / 2.0F,
                                0.5F + f27 / 2.0F,
                                0.5F - f28 / 2.0F,
                                0.5F + f28 / 2.0F,
                                i4,
                                false
                            );
                            if (f26 > 0.01F) {
                                float obj5 = 22.0F * interpolate1(f26);
                                guiShapeRenderer1.render191(graphics, f19 + 168.0F - 19.0F - obj5 / 2.0F, f20 + 19.0F - obj5 / 2.0F, obj5, obj5, obj5 / 2.0F, UiDrawing.accent());
                                if (f26 > 0.5F) {
                                    UiDrawing.render37(graphics, "check", f19 + 168.0F - 19.0F, f20 + 19.0F, 11.0F, UiDrawing.computeIndex36());
                                }
                            }

                            if (obj4.animated()) {
                                guiShapeRenderer1.render191(graphics, f19 + 6.0F, f20 + 95.0F - 22.0F, 38.0F, 16.0F, 5.0F, -1946157056);
                                UiDrawing.icon(graphics, "play", f19 + 10.0F, f20 + 95.0F - 18.0F, 8.0F, -1);
                                UiDrawing.text(graphics, UiDrawing.face18, "live", f19 + 21.0F, f20 + 95.0F - 14.0F, 9.5F, -1);
                            }

                            String obj8 = obj4.animated() ? "Живой фон" : (obj4.custom() ? "Свой фон" : "Встроенный");
                            UiDrawing.text(
                                graphics,
                                flag ? UiDrawing.face16 : UiDrawing.face15,
                                UiDrawing.resolveLabel5(UiDrawing.face16, obj4.name(), 12.5F, 164.0F),
                                f19 + 2.0F,
                                f20 + 95.0F + 16.0F,
                                12.5F,
                                flag ? UiDrawing.computeIndex47() : MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.85F)
                            );
                            UiDrawing.text(graphics, UiDrawing.face14, obj8, f19 + 2.0F, f20 + 95.0F + 30.5F, 10.5F, MenuTheme.sub());
                        }

                        graphics.pose().popMatrix();
                        guiShapeRenderer1.draw41(f22);
                    }
                }
            }

            guiShapeRenderer1.draw40(screenRectangle);
            if (f17 > 0.0F) {
                float obj7 = Math.max(24.0F, f16 * f16 / (f16 + f17));
                float f31 = f15 + (f16 - obj7) * this.ratio130 / f17;
                guiShapeRenderer1.render191(graphics, this.ratio133 + 740.0F - 7.0F, f31, 3.0F, obj7, 1.5F, UiDrawing.line());
            }

            f13 = f15 + f16 + 14.0F;
            guiShapeRenderer1.render191(graphics, f12, f13, 708.0F, 1.0F, 0.0F, UiDrawing.line());
            f13 += 15.0F;
            float f30 = 342.0F;
            this.slider(graphics, 0, "Размытие", instance.blur, f12, f13, f30, f, f2);
            this.slider(graphics, 1, "Затемнение", instance.dim, f12 + f30 + 24.0F, f13, f30, f, f2);
            f13 += 53.0F;
            this.render25(graphics, "Параллакс от мыши", instance.parallax, f12, f13, 708.0F, "pick.parallax");
            this.render25(graphics, "Случайный фон при запуске", instance.randomStart, f12, f13 + 38.0F, 708.0F, "pick.random");
            f13 += 76.0F;
            float f32 = 350.0F;
            float f33 = this.compute7("pick.folder", MenuTheme.inside(f, f2, f12, f13, f32, 34.0F));
            guiShapeRenderer1.render191(graphics, f12, f13, f32, 34.0F, 10.0F, UiDrawing.mix(UiDrawing.computeIndex18(), MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.14F), 0.5F * f33));
            float f34 = 22.0F + UiDrawing.width(UiDrawing.face16, "Папка фонов", 13.0F);
            float f35 = f12 + (f32 - f34) / 2.0F;
            UiDrawing.icon(graphics, "folder", f35, f13 + 10.0F, 14.0F, UiDrawing.computeIndex47());
            UiDrawing.text(graphics, UiDrawing.face16, "Папка фонов", f35 + 22.0F, f13 + 17.0F, 13.0F, UiDrawing.computeIndex47());
            float f36 = this.compute7("pick.apply", MenuTheme.inside(f, f2, f12 + f32 + 8.0F, f13, f32, 34.0F));
            guiShapeRenderer1.render191(graphics, f12 + f32 + 8.0F, f13, f32, 34.0F, 10.0F, UiDrawing.computeIndex30(f36));
            UiDrawing.measure8(graphics, UiDrawing.face16, "Готово", f12 + f32 + 8.0F + f32 / 2.0F, f13 + 17.0F, 13.0F, UiDrawing.computeIndex36());
            graphics.pose().popMatrix();
            guiShapeRenderer1.draw37();
            guiShapeRenderer1.draw41(f3);
        }
    }

    private static void render12(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, int i) {
        float obj = 10.0F;

        for (float f5 = f + obj; f5 < f + f3 - obj; f5 += 8.0F) {
            float obj2 = Math.min(4.0F, f + f3 - obj - f5);
            guiShapeRenderer1.render191(graphics, f5, f2, obj2, 1.0F, 0.0F, i);
            guiShapeRenderer1.render191(graphics, f5, f2 + f4 - 1.0F, obj2, 1.0F, 0.0F, i);
        }

        for (float f6 = f2 + obj; f6 < f2 + f4 - obj; f6 += 8.0F) {
            float obj3 = Math.min(4.0F, f2 + f4 - obj - f6);
            guiShapeRenderer1.render191(graphics, f, f6, 1.0F, obj3, 0.0F, i);
            guiShapeRenderer1.render191(graphics, f + f3 - 1.0F, f6, 1.0F, obj3, 0.0F, i);
        }
    }

    private void slider(GuiGraphicsExtractor graphics, int i, String str, float f, float f2, float f3, float f4, float f5, float f6) {
        UiDrawing.text(graphics, UiDrawing.face15, str, f2, f3 + 7.0F, 12.5F, UiDrawing.computeIndex47());
        String str2 = Math.round(f * 100.0F) + "%";
        UiDrawing.measure10(graphics, UiDrawing.face18, str2, f2 + f4, f3 + 7.0F, 11.0F, MenuTheme.sub());
        float f7 = this.compute7("pick.sl." + i, this.count69 == i || MenuTheme.inside(f5, f6, f2 - 4.0F, f3 + 18.0F, f4 + 8.0F, 20.0F));
        float f8 = this.anim("pick.slv." + i, f, 22.0F);
        UiDrawing.slider(graphics, f2, f3 + 30.0F, f4, f8, f7, 4.0F, 14.0F);
    }

    private void render25(GuiGraphicsExtractor graphics, String str, boolean flag, float f, float f2, float f3, String str2) {
        UiDrawing.text(graphics, UiDrawing.face15, str, f, f2 + 12.0F, 12.5F, UiDrawing.computeIndex47());
        UiDrawing.toggle(graphics, f + f3 - 38.0F, f2 + 2.0F, 38.0F, 20.0F, this.anim(str2, flag ? 1.0F : 0.0F, 14.0F), 0.0F);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
        if (MainMenuIntro.active()) return true;
        if (mouseButtonEvent.button() != 1) {
            return false;
        }
        MenuTheme.Layout layout = MenuTheme.layout(this.width, this.height);
        float x = layout.x(mouseButtonEvent.x());
        float y = layout.y(mouseButtonEvent.y());
        if (MenuTheme.inside(x, y, 811.5F,40,297,42)) {
            this.minecraft.gui.setScreen(new MusicPopupScreen(this));
            return true;
        }
        for (int i = 0; i < FIGMA_ACTIONS.length; i++) {
            float bx = i < 3 ? 770.0F : 770.0F + (i == 4 ? 196.0F : 0.0F);
            float by = i < 3 ? 452.0F + i * 60.0F : 632.0F;
            float bw = i < 3 ? 380.0F : 184.0F;
            if (MenuTheme.inside(x, y, bx, by, bw, 48.0F)) {
                this.activate(FIGMA_ACTION_INDEX[i]);
                return true;
            }
        }
        return false;
    }

    private boolean click(MouseButtonEvent mouseButtonEvent) {
        MenuTheme.Layout obj = MenuTheme.layout(this.width, this.height);
        float f = obj.x(mouseButtonEvent.x());
        float f2 = obj.y(mouseButtonEvent.y());
        this.count68 = -1;
        boolean flag = mouseButtonEvent.button() == 1;
        boolean flag2 = mouseButtonEvent.button() == 3;
        if (!flag && !flag2) {
            return false;
        }

        float obj2 = this.measure1();
        if (flag && MenuTheme.inside(f, f2, 1896.0F - obj2, 24.0F, obj2, 48.0F)) {
            this.process27(!this.enabled29);
            return true;
        }

        if (this.enabled29) {
            if (MenuTheme.inside(f, f2, 1588.0F, 80.0F, 308.0F, this.compute11())) {
                if (this.ratio123 < 0.4F) {
                    return true;
                }

                float obj4 = 80.0F + this.compute5();
                if (MenuTheme.inside(f, f2, 1596.0F, obj4, 292.0F, 38.0F)) {
                    if (!flag) {
                        return true;
                    }

                    if (f >= 1857.0F) {
                        if (this.enabled30 && AccountManager.check12(this.menuTextField5.label146.strip())) {
                            this.apply4();
                        } else {
                            this.menuTextField5.set(ClientSupport.candidate());
                            this.process29();
                        }
                    } else {
                        this.process29();
                        this.menuTextField5.press(f, false);
                    }

                    return true;
                }

                this.process31();
                float f3 = 80.0F + this.compute9();
                float f4 = this.computeIndex8() * 46.0F;
                if (f2 >= f3 && f2 < f3 + f4) {
                    int obj7 = (int)((f2 - f3 + this.ratio124) / 46.0F);
                    List list = resolveList();
                    if (obj7 >= 0 && obj7 < list.size()) {
                        if (flag2) {
                            this.apply3(obj7);
                        } else {
                            this.process22(obj7);
                        }
                    }

                    return true;
                }

                float obj5 = 80.0F + this.compute3();
                if (flag && f2 >= obj5 && f2 < obj5 + 34.0F) {
                    this.process27(false);
                    if (f < 1742.0F) {
                        this.minecraft.gui.setScreen(new AccountScreen(this).microsoft());
                    } else {
                        this.minecraft.gui.setScreen(new AccountScreen(this));
                    }
                }

                return true;
            }

            this.process27(false);
        }

        if (this.enabled32) {
            if (MenuTheme.inside(f, f2, this.ratio133, this.ratio134, 740.0F, this.ratio135)) {
                this.process25(f, f2, flag);
                return true;
            }

            if (!MenuTheme.inside(f, f2, this.ratioArray17[3], 1008.0F, this.ratioArray18[3], 44.0F)) {
                this.enabled32 = false;
                if (!flag) {
                    return true;
                }
            }
        }

        if (!flag) {
            return false;
        }

        for (int i = 0; i < itemArray.length; i++) {
            if (MenuTheme.inside(f, f2, this.ratioArray17[i], 1014.0F, this.ratioArray18[i], 32.0F)) {
                this.activate(i);
                return true;
            }
        }

        int obj6 = this.computeIndex9(f, f2);
        if (obj6 >= 0) {
            String obj3 = link(obj6);
            if (obj3 != null) {
                Blaze3D.openUri(URI.create(obj3));
            } else {
                this.draw2("Ссылка не задана: config/veylance/links.properties");
            }

            return true;
        } else if (this.serverData3 != null && this.ratio128 < 0.05F && MenuTheme.inside(f, f2, 730.0F, this.ratio137, 460.0F, 84.0F)) {
            ClientSupport17.prepare(this.serverData3);
            ConnectScreen.startConnecting(this, this.minecraft, ServerAddress.parseString(this.serverData3.ip), this.serverData3, false, null);
            return true;
        } else {
            return false;
        }
    }

    private void process25(float f, float f2, boolean flag) {
        MenuBackdropSettings instance = MenuBackdropSettings.INSTANCE;
        float f3 = this.ratio133 + 16.0F;
        if (flag && MenuTheme.inside(f, f2, f3 + 708.0F - 20.0F, this.ratio134 + 14.0F, 24.0F, 24.0F)) {
            this.enabled32 = false;
        } else {
            float obj = this.ratio134 + 66.0F;
            float f4 = this.compute6();
            if (f2 >= obj && f2 <= obj + f4) {
                List obj5 = MenuBackgrounds.all();

                for (int i = 0; i <= obj5.size(); i++) {
                    boolean obj6 = i == obj5.size();
                    String str = obj6 ? "+add" : ((MenuBackgrounds.Background)obj5.get(i)).id();
                    if (!this.tracked5.contains(str)) {
                        float[] obj7 = this.compute12((Float)this.table10.getOrDefault(str, (float)i));
                        if (MenuTheme.inside(f, f2, obj7[0], obj7[1], 168.0F, 129.0F)) {
                            if (obj6) {
                                if (flag) {
                                    MenuBackgrounds.openFolder();
                                    MenuBackgrounds.refresh();
                                }
                            } else if (flag) {
                                MenuBackgrounds.select(i);
                            } else if (((MenuBackgrounds.Background)obj5.get(i)).custom()) {
                                this.tracked5.add(str);
                            }

                            return;
                        }
                    }
                }
            } else if (flag) {
                float obj2 = obj + f4 + 29.0F;
                float f5 = 342.0F;
                if (f2 >= obj2 + 18.0F && f2 <= obj2 + 42.0F) {
                    if (f >= f3 - 6.0F && f <= f3 + f5 + 6.0F) {
                        this.process30(0, f3, f5, f);
                    } else if (f >= f3 + f5 + 24.0F - 6.0F && f <= f3 + 708.0F + 6.0F) {
                        this.process30(1, f3 + f5 + 24.0F, f5, f);
                    }
                } else {
                    float obj3 = obj2 + 39.0F + 14.0F;
                    if (f2 >= obj3 && f2 < obj3 + 26.0F) {
                        instance.parallax = !instance.parallax;
                        instance.save();
                    } else if (f2 >= obj3 + 38.0F && f2 < obj3 + 64.0F) {
                        instance.randomStart = !instance.randomStart;
                        instance.save();
                    } else {
                        float obj4 = obj3 + 62.0F + 14.0F;
                        float f6 = 350.0F;
                        if (f2 >= obj4 && f2 < obj4 + 34.0F) {
                            if (f < f3 + f6 + 4.0F) {
                                MenuBackgrounds.openFolder();
                                MenuBackgrounds.refresh();
                            } else {
                                this.enabled32 = false;
                            }
                        }
                    }
                }
            }
        }
    }

    private void process30(int i, float f, float f2, float f3) {
        this.count69 = i;
        this.ratio131 = f;
        this.ratio132 = f2;
        this.process24(f3);
    }

    private void process24(float f) {
        float obj = Math.round(Math.max(0.0F, Math.min(1.0F, (f - this.ratio131) / this.ratio132)) * 20.0F) / 20.0F;
        if (this.count69 == 0) {
            MenuBackdropSettings.INSTANCE.blur = obj;
        } else if (this.count69 == 1) {
            MenuBackdropSettings.INSTANCE.dim = obj;
        }
    }

    @Override
    public boolean charTyped(CharacterEvent characterEvent) {
        return this.enabled30 && this.menuTextField5.charTyped(characterEvent) ? true : super.charTyped(characterEvent);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        MenuTheme.Layout obj = MenuTheme.layout(this.width, this.height);
        if (this.count69 >= 0) {
            this.process24(obj.x(mouseButtonEvent.x()));
            return true;
        } else {
            return this.enabled30 && this.menuTextField5.drag(obj.x(mouseButtonEvent.x())) ? true : super.mouseDragged(mouseButtonEvent, d, d2);
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        if (this.count69 >= 0) {
            this.count69 = -1;
            MenuBackdropSettings.INSTANCE.save();
            return true;
        } else {
            return this.enabled30 && this.menuTextField5.release() ? true : super.mouseReleased(mouseButtonEvent);
        }
    }

    @Override
    public boolean capturesInput() {
        return this.enabled30;
    }

    @Override
    public boolean isInputCaptured() {
        return this.enabled30 || super.isInputCaptured();
    }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        MenuTheme.Layout obj = MenuTheme.layout(this.width, this.height);
        float f = obj.x(d);
        float f2 = obj.y(d2);
        if (this.enabled29 && MenuTheme.inside(f, f2, 1588.0F, 80.0F, 308.0F, this.compute11())) {
            this.ratio124 = Math.max(0.0F, Math.min(Math.max(0.0F, (resolveList().size() - 5) * 46.0F), this.ratio124 - (float)d4 * 46.0F));
            return true;
        } else if (this.enabled32 && MenuTheme.inside(f, f2, this.ratio133, this.ratio134, 740.0F, this.ratio135)) {
            this.ratio129 -= (float)d4 * 60.0F;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        int obj = keyEvent.key();
        if (obj == 66 && Boolean.getBoolean("veylance.verifyIntro")) { MainMenuIntro.toggleVerificationHold(); return true; }
        if (obj == 65 && Boolean.getBoolean("veylance.verifyIntro")) { MainMenuIntro.replayForVerification(); return true; }
        if ((obj == 229 || obj == 63) && this.screen4 == null) {
            this.minecraft.gui.setScreen(new ClickGuiScreen().returningTo(this));
            return true;
        }
        if (this.enabled30) {
            if (obj == 41) {
                this.process31();
                return true;
            } else if (obj != 40 && obj != 88) {
                this.menuTextField5.keyPressed(keyEvent, this.minecraft);
                return true;
            } else {
                this.apply4();
                return true;
            }
        } else if (obj == 41) {
            this.process27(false);
            this.enabled32 = false;
            return true;
        } else if (this.enabled29 && obj >= 30 && obj <= 38) {
            this.process22(obj - 30);
            return true;
        } else if (obj == 79 || obj == 43 || obj == 81) {
            this.count68 = (this.count68 + 1) % FIGMA_ACTIONS.length;
            return true;
        } else if (obj == 80 || obj == 82) {
            this.count68 = (this.count68 + FIGMA_ACTIONS.length - 1) % FIGMA_ACTIONS.length;
            return true;
        } else if (obj == 40 && this.count68 >= 0) {
            this.activate(FIGMA_ACTION_INDEX[this.count68]);
            return true;
        } else {
            return super.keyPressed(keyEvent);
        }
    }

    private void activate(int i) {
        this.process27(false);
        if (i != 3) {
            this.enabled32 = false;
        }

        switch (i) {
            case 0:
                this.screen4 = new net.minecraft.client.gui.screens.worldselection.SelectWorldScreen(this);
                this.count71 = 0;
                break;
            case 1:
                this.screen4 = new net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen(this);
                this.count71 = 1;
                break;
            case 2:
                this.screen4 = new AccountScreen(this);
                this.count71 = 2;
                this.enabled35 = true;
                break;
            case 3:
                this.enabled32 = !this.enabled32;
                if (this.enabled32) {
                    this.ratio129 = 0.0F;
                }
                break;
            case 4:
                this.screen4 = new OptionsScreen(this, this.minecraft.options);
                this.count71 = 4;
                break;
            case 5:
                this.minecraft.stop();
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static boolean lmb_drawGhosts_0(long l, MainMenuScreen.Ghost ghost) {
        return l - ghost.at() > 340000000L;
    }

    private void lmb_ping_0(ServerData serverData) {
        try {
            serverStatusPinger1.pingServer(
                serverData,
                makeServerData2(this, serverData),
                makeRunnable357(this, serverData),
                EventLoopGroupHolder.remote(this.minecraft.options.useNativeTransport())
            );
        } catch (Throwable failure) {
            if (!(failure instanceof Exception ex)) {
                throw Exceptions.rethrow(failure);
            }

            serverData.setState(State.UNREACHABLE);
        }

    }

    private void lmb_ping_3(ServerData serverData) {
        this.minecraft.execute(makeRunnable358(serverData));
    }

    private static void lmb_ping_4(ServerData serverData) {
        serverData.setState(serverData.protocol == SharedConstants.getCurrentVersion().protocolVersion() ? State.SUCCESSFUL : State.INCOMPATIBLE);
    }

    private void lmb_ping_1(ServerData serverData) {
        this.minecraft.execute(makeRunnable359(this, serverData));
    }

    private void lmb_ping_2(ServerData serverData) {
        if (serverData == this.serverData3) {
            this.process32(serverData.getIconBytes());
        }
    }

    private static boolean lmb_new_1(int i) {
        return i == 95 || i >= 97 && i <= 122 || i >= 65 && i <= 90 || i >= 48 && i <= 57;
    }

    private static void lmb_new_0() {
    }

    public static Runnable makeRunnable356(MainMenuScreen mainMenuScreen, ServerData serverData) {
        return () -> { MainMenuScreen.writeValue81(mainMenuScreen, serverData); };
    }

    public static Predicate<MainMenuScreen.Ghost> makePredicate54(long l) {
        return (_p0) -> MainMenuScreen.readValue105(l, (MainMenuScreen.Ghost)_p0);
    }

    public static Runnable makeServerData2(MainMenuScreen mainMenuScreen, ServerData serverData) {
        return () -> { MainMenuScreen.writeValue82(mainMenuScreen, serverData); };
    }

    public static Runnable makeRunnable357(MainMenuScreen mainMenuScreen, ServerData serverData) {
        return () -> { MainMenuScreen.writeValue83(mainMenuScreen, serverData); };
    }

    public static Runnable makeRunnable358(ServerData serverData) {
        return () -> { MainMenuScreen.writeValue84(serverData); };
    }

    public static Runnable makeRunnable359(MainMenuScreen mainMenuScreen, ServerData serverData) {
        return () -> { MainMenuScreen.writeValue85(mainMenuScreen, serverData); };
    }

    public static void writeValue80() {
        lmb_new_0();
    }

    public static boolean readValue104(int i) {
        return lmb_new_1(i);
    }

    public static void writeValue81(MainMenuScreen mainMenuScreen, ServerData serverData) {
        mainMenuScreen.lmb_ping_0(serverData);
    }

    public static boolean readValue105(long l, MainMenuScreen.Ghost ghost) {
        return lmb_drawGhosts_0(l, ghost);
    }

    public static void writeValue82(MainMenuScreen mainMenuScreen, ServerData serverData) {
        mainMenuScreen.lmb_ping_1(serverData);
    }

    public static void writeValue83(MainMenuScreen mainMenuScreen, ServerData serverData) {
        mainMenuScreen.lmb_ping_3(serverData);
    }

    public static void writeValue84(ServerData serverData) {
        lmb_ping_4(serverData);
    }

    public static void writeValue85(MainMenuScreen mainMenuScreen, ServerData serverData) {
        mainMenuScreen.lmb_ping_2(serverData);
    }

    static {
        MainMenuScreen.Item[] obj = new MainMenuScreen.Item[6];
        MainMenuScreen.Item item = new MainMenuScreen.Item("Singleplayer", "user", 88.0F);
        obj[0] = item;
        MainMenuScreen.Item item2 = new MainMenuScreen.Item("Multiplayer", "globe", 88.0F);
        obj[1] = item2;
        MainMenuScreen.Item item3 = new MainMenuScreen.Item("Accounts", "users", 88.0F);
        obj[2] = item3;
        MainMenuScreen.Item item4 = new MainMenuScreen.Item("Фон", "gallery", 88.0F);
        obj[3] = item4;
        MainMenuScreen.Item item5 = new MainMenuScreen.Item("Settings", "sliders", 76.0F);
        obj[4] = item5;
        MainMenuScreen.Item item6 = new MainMenuScreen.Item("Exit", "power", 64.0F);
        obj[5] = item6;
        itemArray = obj;
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer1 = instance;
        ServerStatusPinger serverStatusPinger = new ServerStatusPinger();
        serverStatusPinger1 = serverStatusPinger;
        long l = System.nanoTime();
        stamp12 = l;
        Identifier id = Identifier.fromNamespaceAndPath("veylance", "textures/gui/splash/moon_w.png");
        resourceId3 = id;
        Identifier id2 = Identifier.fromNamespaceAndPath("veylance", "textures/gui/splash/moon_k.png");
        resourceId4 = id2;
        float[] floats = new float[72];
        ratioArray10 = floats;
        float[] floats2 = new float[72];
        ratioArray11 = floats2;
        float[] floats3 = new float[72];
        ratioArray12 = floats3;
        float[] floats4 = new float[72];
        ratioArray13 = floats4;
        float[] floats5 = new float[72];
        ratioArray14 = floats5;
        float[] floats6 = new float[72];
        ratioArray15 = floats6;
        float[] floats7 = new float[72];
        ratioArray16 = floats7;
        Random random = new Random(26L);

        for (int i = 0; i < 72; i++) {
            float[] obj2 = ratioArray10;
            float f = -60.0F;
            float f2 = random.nextFloat() * 2040.0F;
            float f3 = f + f2;
            obj2[i] = f3;
            float[] floats8 = ratioArray11;
            float f4 = random.nextFloat() * 1180.0F;
            floats8[i] = f4;
            float[] floats9 = ratioArray12;
            float f5 = random.nextFloat();
            float f6 = random.nextFloat();
            float f7 = f5 * f6 * 3.4F;
            float f8 = 1.6F + f7;
            floats9[i] = f8;
            float[] floats10 = ratioArray13;
            float f9 = random.nextFloat() * 16.0F;
            float f10 = 7.0F + f9;
            floats10[i] = f10;
            float[] floats11 = ratioArray14;
            float f11 = random.nextFloat() * 22.0F;
            float f12 = 6.0F + f11;
            floats11[i] = f12;
            float[] floats12 = ratioArray15;
            float f13 = random.nextFloat() * 6.2832F;
            floats12[i] = f13;
            float[] floats13 = ratioArray16;
            float f14 = random.nextFloat() * 0.5F;
            float f15 = 0.25F + f14;
            floats13[i] = f15;
        }

        count70 = -1;
        enabled34 = true;
        String[] strings = new String[]{"telegram", "discord"};
        labelArray10 = strings;
        Identifier[] idArr = new Identifier[2];
        Identifier id3 = Identifier.fromNamespaceAndPath("veylance", "textures/gui/social/telegram.png");
        idArr[0] = id3;
        Identifier id4 = Identifier.fromNamespaceAndPath("veylance", "textures/gui/social/discord.png");
        idArr[1] = id4;
        resourceIdArray3 = idArr;
        int[] ints = new int[]{-13980690, -10983950};
        countArray4 = ints;
        String[] strings2 = new String[]{"https://t.me/VeylanceDevBlog", "https://discord.gg/yDebEyAq5w"};
        labelArray11 = strings2;
    }

    public record Ghost(AccountManager.Account account, float y, long at, boolean removed) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, MainMenuScreen.Ghost.class, "account;y;at;removed", "1:account\n1:y\n1:at\n1:removed");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, MainMenuScreen.Ghost.class, "account;y;at;removed", "1:account\n1:y\n1:at\n1:removed");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, MainMenuScreen.Ghost.class, "account;y;at;removed", "1:account\n1:y\n1:at\n1:removed");
        }
    }

    public record Item(String label, String icon, float width) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, MainMenuScreen.Item.class, "label;icon;width", "1:label\n1:icon\n1:width");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, MainMenuScreen.Item.class, "label;icon;width", "1:label\n1:icon\n1:width");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, MainMenuScreen.Item.class, "label;icon;width", "1:label\n1:icon\n1:width");
        }
    }

}

