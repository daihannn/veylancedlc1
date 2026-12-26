package ru.veylance.client.gui;
import ru.veylance.client.module.combat.killaura.CustomRotationProfile;
import ru.veylance.client.module.combat.killaura.CustomRotationProfiles;
import ru.veylance.client.module.combat.killaura.CustomRotationSettings;
import ru.veylance.client.module.combat.killaura.RotationOptionKindSwitch;
import ru.veylance.client.util.ThemeManager;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector2f;
import org.joml.Vector3f;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Objects;
import java.util.Random;

public final class RotationEditorScreen extends BaseMenuScreen {
    private static final float ratio602 = 160.0F;
    private static final float ratio603 = 90.0F;
    private static final float ratio604 = 1600.0F;
    private static final float ratio605 = 900.0F;
    private static final float ratio606 = 76.0F;
    private static final float ratio607 = 250.0F;
    private static final float ratio608 = 426.0F;
    private static final float ratio609 = 182.0F;
    private static final float ratio610 = 700.0F;
    private static final float ratio611 = 566.0F;
    private static final float ratio612 = 426.0F;
    private static final float ratio613 = 760.0F;
    private static final float ratio614 = 700.0F;
    private static final float ratio615 = 212.0F;
    private static final float ratio616 = 474.0F;
    private static final float ratio617 = 824.0F;
    private static final float ratio618 = 630.0F;
    private static final float ratio619 = 112.0F;
    private static final float ratio620 = 1142.0F;
    private static final float ratio621 = 598.0F;
    private static final float ratio622 = 230.0F;
    private static final float ratio623 = 0.6F;
    private static final float ratio624 = 40.0F;
    private static final float ratio625 = -10.0F;
    private static final String[] labelArray36;
    private static final float[] ratioArray41;
    private static final float ratio626 = 46.0F;
    private static final float ratio627 = 34.0F;
    private final CustomRotationProfiles customRotationProfiles1 = CustomRotationProfiles.INSTANCE;
    private final MenuTextField menuTextField10;
    private Object state132;
    private Object state133;
    private Object state134;
    private RotationEditorScreen.Drag drag1;
    private float ratio628;
    private float ratio629;
    private int count296;
    private String label261;
    private long stamp101;
    private float ratio630;
    private float ratio631;
    private final BaseMenuScreen.Scroll scroll3;
    private float ratio632;
    private float ratio633;
    private final Map table43;
    private final Map table44;
    private final List entries51;
    private float ratio634;
    private Object state135;
    private Object state136;
    private float ratio635;
    private float ratio636;
    private float ratio637;
    private float ratio638;
    private long stamp102;
    private final float[] ratioArray42;
    private boolean enabled104;
    private final RotationEditorScreen$Preview preview1;

    private RotationEditorScreen(Screen screen) {
        super(Component.literal("Конструктор ротаций"), screen);
        Runnable task = resolveRunnable91();
        this.menuTextField10 = new MenuTextField("Название пресета", 32, task);
        this.drag1 = RotationEditorScreen.Drag.NONE;
        this.label261 = "";
        this.ratio630 = 1.8F;
        this.ratio631 = 0.016F;
        this.scroll3 = new BaseMenuScreen.Scroll();
        this.table43 = new IdentityHashMap();
        this.table44 = new IdentityHashMap();
        this.entries51 = new ArrayList();
        this.ratio634 = Float.intBitsToFloat(2143289344);
        this.ratioArray42 = new float[4];
        this.enabled104 = true;
        this.preview1 = new RotationEditorScreen$Preview(this);
        List list = this.entries16;
        MenuTextField menuTextField = this.menuTextField10;
        list.add(menuTextField);
        MenuTextField menuTextField2 = this.menuTextField10;
        String name = ((CustomRotationProfile)presetImpl(this)).name;
        menuTextField2.setQuiet(name);
    }

    public static void process85() {
        Minecraft minecraft = Minecraft.getInstance();
        Gui gui = minecraft.gui;
        Screen screen2 = minecraft.gui.screen();
        RotationEditorScreen rotationEditorScreen = new RotationEditorScreen(screen2);
        gui.setScreen(rotationEditorScreen);
        }

    @Override
    protected boolean themed() {
        Object instance = this;
        return true;
        }

    public boolean check37() {
        return runStep195(this);
    }

    @Override
    public boolean isPauseScreen() {
        Object instance = this;
        return false;
        }

    @Override
    public void extractBackground(GuiGraphicsExtractor var1_arg, int i, int i2, float f) {
        Object instance = this;
        Object obj = var1_arg;
        if (((RotationEditorScreen)instance).minecraft.level != null) {
            float obj2 = MenuTheme.smooth(((RotationEditorScreen)instance).ratio146);
            int i3 = ((GuiGraphicsExtractor)obj).guiWidth();
            int i4 = ((GuiGraphicsExtractor)obj).guiHeight();
            float f2 = 0.3F * obj2;
            int i5 = MenuTheme.computeIndex11(328966, f2);
            float f3 = 0.5F * obj2;
            int i6 = MenuTheme.computeIndex11(328966, f3);
            ((GuiGraphicsExtractor)obj).fillGradient(0, 0, i3, i4, i5, i6);
        }
        }

    private CustomRotationProfile preset() {
        return (CustomRotationProfile)presetImpl(this);
    }

    @Override
    protected void drawPanel(GuiGraphicsExtractor var1_arg, float f, long l) {
        Object instance = this;
        Object obj = var1_arg;
        ((RotationEditorScreen)instance).ratio631 = f;
        Object presetResult = presetImpl(instance);
        Object obj2 = resolveObject560(instance, presetResult);
        if (((RotationEditorScreen)instance).state132 != null) {
            Object obj3 = ((RotationEditorScreen)instance).state132;
            if (!((List)obj2).contains(obj3)) {
                ((RotationEditorScreen)instance).state132 = null;
            }
        }

        if (((RotationEditorScreen)instance).state132 == null && !((List)obj2).isEmpty()) {
            Object first = ((List)obj2).getFirst();
            CustomRotationProfile.AimPoint aimPoint = (CustomRotationProfile.AimPoint)first;
            ((RotationEditorScreen)instance).state132 = aimPoint;
        }

        execStep483(instance, obj);
        GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
        int i = UiDrawing.line();
        guiShapeRenderer.render191((GuiGraphicsExtractor)obj, 161.0F, 166.0F, 1598.0F, 1.0F, 0.0F, i);
        GuiShapeRenderer guiShapeRenderer2 = guiShapeRenderer16;
        int i2 = UiDrawing.line();
        guiShapeRenderer2.render191((GuiGraphicsExtractor)obj, 410.0F, 167.0F, 1.0F, 822.0F, 0.0F, i2);
        execStep763(instance, obj, presetResult, f);
        execStep613(instance, obj, presetResult, f);
        execStep584(instance, obj, presetResult, f);
        execStep856(instance, obj, presetResult, f);
        execStep353(instance, obj, presetResult, f, l);
        execStep111(instance, obj, f);
        }

    private void mirror() {
        Object instance = this;
        if (((RotationEditorScreen)instance).state132 != null) {
            resolveObject502(instance);
            Object obj = ((RotationEditorScreen)instance).state132;
            float u = -((CustomRotationProfile.AimPoint)((RotationEditorScreen)instance).state132).u;
            ((CustomRotationProfile.AimPoint)obj).u = u;
            execStep846(instance);
        }
        }

    private void process84() {
        execStep133(this);
    }

    private void process86() {
        execStep526(this);
    }

    @Override
    protected boolean submit() {
        return submitImpl(this);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent var1_arg, double d, double d2) {
        Object instance = this;
        Object obj = var1_arg;
        RotationEditorScreen.Drag drag = ((RotationEditorScreen)instance).drag1;
        RotationEditorScreen.Drag none = RotationEditorScreen.Drag.NONE;
        if (drag == none) {
            return ((RotationEditorScreen)instance).evalCheck440((MouseButtonEvent)obj, d, d2);
        }

        double obj2 = ((MouseButtonEvent)obj).x();
        float f = ((RotationEditorScreen)instance).designX(obj2);
        double d3 = ((MouseButtonEvent)obj).y();
        float f2 = ((RotationEditorScreen)instance).designY(d3);
        int i = ((RotationEditorScreen)instance).drag1.ordinal();
        switch (i) {
            case 1:
                execStep624(instance, f, f2);
                break;
            case 2:
                execStep108(instance, f, f2);
                break;
            case 3:
                Object presetResult = presetImpl(instance);
                float hitT = calcScalar122(calcScalar34(f), 0.5F, 12.0F);
                ((CustomRotationProfile)presetResult).hitT = hitT;
                break;
            case 4:
            case 5:
            case 6:
                execStep313(instance, f);
        }

        return true;
        }

    @Override
    public boolean mouseReleased(MouseButtonEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        RotationEditorScreen.Drag drag = ((RotationEditorScreen)instance).drag1;
        RotationEditorScreen.Drag none = RotationEditorScreen.Drag.NONE;
        if (drag == none) {
            return ((RotationEditorScreen)instance).evalCheck441((MouseButtonEvent)obj);
        }

        RotationEditorScreen.Drag none2 = RotationEditorScreen.Drag.NONE;
        ((RotationEditorScreen)instance).drag1 = none2;
        ((RotationEditorScreen)instance).state133 = null;
        ((RotationEditorScreen)instance).state134 = null;
        execStep846(instance);
        return true;
        }

    @Override
    protected boolean scrolled(float f, float f2, double d) {
        Object instance = this;
        float f3 = ((RotationEditorScreen)instance).ratio632;
        float f4 = ((RotationEditorScreen)instance).ratio633;
        float f5 = ((RotationEditorScreen)instance).ratio632;
        float f6 = f4 - f5;
        if (MenuTheme.inside(f, f2, 1142.0F, f3, 598.0F, f6)) {
            ((RotationEditorScreen)instance).state135 = null;
            BaseMenuScreen.Scroll scroll = ((RotationEditorScreen)instance).scroll3;
            float f7 = scroll.ratio143;
            float f8 = (float)d * 60.0F;
            float f9 = f7 - f8;
            scroll.ratio143 = f9;
            return true;
        }

        if (((RotationEditorScreen)instance).state132 == null) {
            return false;
        }

        if (!MenuTheme.inside(f, f2, 426.0F, 182.0F, 700.0F, 566.0F)) {
            return false;
        }

        Object presetResult = presetImpl(instance);
        if (evalCheck284(instance, presetResult)) {
            return false;
        }

        resolveObject502(instance);
        Object obj = ((RotationEditorScreen)instance).state132;
        float spread = ((CustomRotationProfile.AimPoint)((RotationEditorScreen)instance).state132).spread;
        float f10 = (float)d * 0.01F;
        float spread2 = calcScalar122(Math.round((spread + f10) * 100.0F) / 100.0F, 0.0F, 0.3F);
        ((CustomRotationProfile.AimPoint)obj).spread = spread2;
        execStep846(instance);
        return true;
        }

    @Override
    public boolean mouseClicked(MouseButtonEvent var1_arg, boolean flag) {
        Object instance = this;
        Object obj = var1_arg;
        if (((MouseButtonEvent)obj).button() != 1 && ((MouseButtonEvent)obj).button() != 3) {
            return ((RotationEditorScreen)instance).evalCheck439((MouseButtonEvent)obj, flag);
        }

        double obj2 = ((MouseButtonEvent)obj).x();
        float f = ((RotationEditorScreen)instance).designX(obj2);
        ((RotationEditorScreen)instance).ratio144 = f;
        double d = ((MouseButtonEvent)obj).y();
        float f2 = ((RotationEditorScreen)instance).designY(d);
        ((RotationEditorScreen)instance).ratio145 = f2;
        if (((RotationEditorScreen)instance).state135 != null) {
            float obj3 = ((RotationEditorScreen)instance).ratio144;
            float f3 = ((RotationEditorScreen)instance).ratio145;
            float f4 = ((RotationEditorScreen)instance).ratioArray42[0];
            float f5 = ((RotationEditorScreen)instance).ratioArray42[1];
            float f6 = ((RotationEditorScreen)instance).ratioArray42[2];
            float f7 = ((RotationEditorScreen)instance).ratioArray42[3];
            if (!MenuTheme.inside(obj3, f3, f4, f5, f6, f7)) {
                ((RotationEditorScreen)instance).state135 = null;
                return true;
            }
        }

        return ((RotationEditorScreen)instance).evalCheck439((MouseButtonEvent)obj, flag);
        }

    @Override
    protected boolean keyWithoutFocus(KeyEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (((KeyEvent)obj).key() != 41) {
            return false;
        }

        if (((RotationEditorScreen)instance).state135 == null) {
            return false;
        }

        ((RotationEditorScreen)instance).state135 = null;
        return true;
        }

    @Override
    public boolean keyPressed(KeyEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (((KeyEvent)obj).key() == 41 && ((RotationEditorScreen)instance).state135 != null) {
            ((RotationEditorScreen)instance).state135 = null;
            return true;
        } else {
            return ((RotationEditorScreen)instance).evalCheck438((KeyEvent)obj);
        }
        }

    private void lmb_slider_0(RotationEditorScreen.Drag var1_arg, CustomRotationSettings.Def var2_arg, float f, float f2) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        resolveObject502(obj);
        ((RotationEditorScreen)obj).drag1 = (RotationEditorScreen.Drag)obj2;
        ((RotationEditorScreen)obj).state134 = obj3;
        ((RotationEditorScreen)obj).ratio628 = f;
        ((RotationEditorScreen)obj).ratio629 = f2;
        float f3 = ((RotationEditorScreen)obj).ratio144;
        execStep313(obj, f3);
        }

    private void lmb_drawDropdown_0(CustomRotationSettings.Def var1_arg, int i) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = resolveObject502(obj);
        Object obj4 = CustomRotationSettings.Def.resolveObject441(obj2);
        float f = i;
        CustomRotationProfile.setImpl(obj3, obj4, f);
        execStep846(obj);
        ((RotationEditorScreen)obj).state135 = null;
        }

    private void lmb_drawSetting_2(CustomRotationSettings.Def var1_arg, int i, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = resolveObject502(obj);
        Object obj4 = CustomRotationSettings.Def.resolveObject441(obj2);
        float f = (i + 1) % i2;
        CustomRotationProfile.setImpl(obj3, obj4, f);
        execStep846(obj);
        }

    private void lmb_drawSetting_1(CustomRotationSettings.Def var1_arg, float f, float f2, float f3) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (((RotationEditorScreen)obj).state135 == obj2) {
            ((RotationEditorScreen)obj).state135 = null;
        } else {
            ((RotationEditorScreen)obj).state135 = obj2;
            ((RotationEditorScreen)obj).state136 = obj2;
            ((RotationEditorScreen)obj).ratio637 = f;
            ((RotationEditorScreen)obj).ratio635 = f2;
            float f4 = f3 + 18.0F;
            ((RotationEditorScreen)obj).ratio636 = f4;
            ((RotationEditorScreen)obj).ratio638 = 0.0F;
            long l = System.nanoTime();
            ((RotationEditorScreen)obj).stamp102 = l;
        }
        }

    private void lmb_drawSetting_0(CustomRotationSettings.Def var1_arg, float f) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = resolveObject502(obj);
        Object obj4 = CustomRotationSettings.Def.resolveObject441(obj2);
        int i = f != 0.5F ? (!Float.isNaN(f) && !Float.isNaN(0.5F) ? Float.compare(f, 0.5F) : -1) : 0;
        float f2;
        if (i >= 0) {
            f2 = 0.0F;
        } else {
            f2 = 1.0F;
        }

        CustomRotationProfile.setImpl(obj3, obj4, f2);
        execStep846(obj);
        }

    private void lmb_drawPoint_0() {
        Object obj = this;
        resolveObject502(obj);
        Object obj2 = ((RotationEditorScreen)obj).state132;
        boolean holdAfterHit = ((CustomRotationProfile.AimPoint)((RotationEditorScreen)obj).state132).holdAfterHit;
        boolean holdAfterHit2 = !holdAfterHit;
        ((CustomRotationProfile.AimPoint)obj2).holdAfterHit = holdAfterHit2;
        execStep846(obj);
        }

    private static int lmb_moveKey_0(CustomRotationProfile.Key var0_arg, CustomRotationProfile.Key var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        float t = ((CustomRotationProfile.Key)obj).t;
        float t2 = ((CustomRotationProfile.Key)obj2).t;
        return Float.compare(t, t2);
        }

    private static int lmb_pressCurve_0(CustomRotationProfile.Key var0_arg, CustomRotationProfile.Key var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        float t = ((CustomRotationProfile.Key)obj).t;
        float t2 = ((CustomRotationProfile.Key)obj2).t;
        return Float.compare(t, t2);
        }

    private void lmb_drawCurve_1() {
        Object obj = this;
        execStep351(obj, false);
        }

    private void lmb_drawCurve_0() {
        Object obj = this;
        execStep351(obj, true);
        }

    private static int lmb_shownCurve_1(CustomRotationProfile.Key var0_arg, CustomRotationProfile.Key var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        float t = ((CustomRotationProfile.Key)obj).t;
        float t2 = ((CustomRotationProfile.Key)obj2).t;
        return Float.compare(t, t2);
        }

    private static float[] lmb_shownCurve_0(CustomRotationProfile.Key var0_arg) {
        Object obj = var0_arg;
        float[] floats = new float[2];
        float t = ((CustomRotationProfile.Key)obj).t;
        floats[0] = t;
        float f = ((CustomRotationProfile.Key)obj).value;
        floats[1] = f;
        return (float[])(floats);
        }

    private void lmb_drawViewport_4() {
        Object obj = this;
        execStep165(obj, false);
        }

    private void lmb_drawViewport_3() {
        Object obj = this;
        execStep165(obj, true);
        }

    private void lmb_drawViewport_2() {
        Object obj = this;
        boolean flag = ((RotationEditorScreen)obj).enabled104;
        boolean flag2 = !flag;
        ((RotationEditorScreen)obj).enabled104 = flag2;
        }

    private void lmb_drawViewport_1(int i) {
        Object obj = this;
        ((RotationEditorScreen)obj).count296 = i;
        ((RotationEditorScreen)obj).state132 = null;
        }

    private static boolean lmb_drawViewport_0(List var0_arg, CustomRotationProfile var1_arg, CustomRotationProfile.AimPoint var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        return !((List)obj).contains(obj3)
            && !((List)CustomRotationProfile.effectivePointsImpl(obj2, 0)).contains(obj3)
            && !((List)CustomRotationProfile.pointsForImpl(obj2, 1)).contains(obj3)
            && !((List)CustomRotationProfile.pointsForImpl(obj2, 2)).contains(obj3);
        }

    private float[] lmb_shown_0(CustomRotationProfile.AimPoint var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        float[] floats = new float[3];
        float f = CustomRotationProfile.AimPoint.calcScalar78(obj, obj2);
        floats[0] = f;
        float f2 = calcScalar137(obj, obj2);
        floats[1] = f2;
        floats[2] = 0.0F;
        return (float[])(floats);
        }

    private void lmb_presetGroup_0(CustomRotationProfile var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        execStep104(obj, obj2);
        }

    private void lmb_drawPresets_0() {
        Object obj = this;
        CustomRotationProfiles customRotationProfiles = ((RotationEditorScreen)obj).customRotationProfiles1;
        Object first = ((List)CustomRotationProfiles.builtInsImpl(((RotationEditorScreen)obj).customRotationProfiles1)).getFirst();
        CustomRotationProfile customRotationProfile = (CustomRotationProfile)first;
        Object obj2 = CustomRotationProfiles.duplicateImpl(customRotationProfiles, customRotationProfile, "Мой пресет");
        execStep104(obj, obj2);
        execStep360(obj, "Новый пресет");
        }

    private void lmb_drawTop_0(int i) {
        Object obj = this;
        execStep191(obj, i);
        }

    private static void lmb_new_0() {
        }

    private static Runnable resolveRunnable91() {
        return ((Runnable)(() -> { RotationEditorScreen.writeValue251(); }));
    }

    private static Runnable resolveRunnable232(RotationEditorScreen rotationEditorScreen) {
        return makeReturn175(rotationEditorScreen);
    }

    private static Runnable resolveRunnable230(RotationEditorScreen rotationEditorScreen, int i) {
        return makeReturn176(rotationEditorScreen, i);
    }

    private static Runnable resolveRunnable135(RotationEditorScreen rotationEditorScreen) {
        return makeReturn177(rotationEditorScreen);
    }

    private static Runnable resolveRunnable223(RotationEditorScreen rotationEditorScreen, CustomRotationProfile customRotationProfile) {
        return makeReturn178(rotationEditorScreen, customRotationProfile);
    }

    private static Function<CustomRotationProfile.AimPoint, float[]> resolveFunction85(RotationEditorScreen rotationEditorScreen) {
        return makeReturn179(rotationEditorScreen);
    }

    private static Predicate<CustomRotationProfile.AimPoint> resolvePredicate43(List list, CustomRotationProfile customRotationProfile) {
        return makeReturn180(list, customRotationProfile);
    }

    private static Runnable resolveRunnable137(RotationEditorScreen rotationEditorScreen, int i) {
        return makeReturn181(rotationEditorScreen, i);
    }

    private static Runnable resolveRunnable30(RotationEditorScreen rotationEditorScreen) {
        return makeReturn182(rotationEditorScreen);
    }

    private static Runnable resolveRunnable101(RotationEditorScreen rotationEditorScreen) {
        return makeReturn183(rotationEditorScreen);
    }

    private static Runnable resolveRunnable18(RotationEditorScreen rotationEditorScreen) {
        return makeReturn184(rotationEditorScreen);
    }

    private static Runnable resolveRunnable183(RotationEditorScreen rotationEditorScreen) {
        return makeReturn185(rotationEditorScreen);
    }

    private static Runnable resolveRunnable250(RotationEditorScreen rotationEditorScreen) {
        return makeReturn186(rotationEditorScreen);
    }

    private static Function<CustomRotationProfile.Key, float[]> resolveFunction23() {
        return ((Function)((_p0) -> RotationEditorScreen.readValue415((CustomRotationProfile.Key)_p0)));
    }

    private static Comparator<CustomRotationProfile.Key> resolveComparator3() {
        return ((Comparator)((_p0, _p1) -> RotationEditorScreen.readValue416((CustomRotationProfile.Key)_p0, (CustomRotationProfile.Key)_p1)));
    }

    private static Runnable resolveRunnable126(RotationEditorScreen rotationEditorScreen) {
        return makeReturn187(rotationEditorScreen);
    }

    private static Runnable resolveRunnable95(RotationEditorScreen rotationEditorScreen) {
        return makeReturn188(rotationEditorScreen);
    }

    private static Comparator<CustomRotationProfile.Key> resolveComparator9() {
        return ((Comparator)((_p0, _p1) -> RotationEditorScreen.readValue417((CustomRotationProfile.Key)_p0, (CustomRotationProfile.Key)_p1)));
    }

    private static Comparator<CustomRotationProfile.Key> resolveComparator4() {
        return ((Comparator)((_p0, _p1) -> RotationEditorScreen.readValue418((CustomRotationProfile.Key)_p0, (CustomRotationProfile.Key)_p1)));
    }

    private static Runnable resolveRunnable179(RotationEditorScreen rotationEditorScreen) {
        return makeReturn189(rotationEditorScreen);
    }

    private static Runnable resolveRunnable37(RotationEditorScreen rotationEditorScreen) {
        return makeReturn190(rotationEditorScreen);
    }

    private static Runnable resolveRunnable124(RotationEditorScreen rotationEditorScreen, CustomRotationSettings.Def def, float f) {
        return makeReturn191(rotationEditorScreen, def, f);
    }

    private static Runnable resolveRunnable198(RotationEditorScreen rotationEditorScreen, CustomRotationSettings.Def def, float f, float f2, float f3) {
        return makeReturn192(rotationEditorScreen, def, f, f2, f3);
    }

    private static Runnable resolveRunnable24(RotationEditorScreen rotationEditorScreen, CustomRotationSettings.Def def, int i, int i2) {
        return makeReturn193(rotationEditorScreen, def, i, i2);
    }

    private static Runnable resolveRunnable236(RotationEditorScreen rotationEditorScreen, CustomRotationSettings.Def def, int i) {
        return makeReturn194(rotationEditorScreen, def, i);
    }

    private static Runnable resolveRunnable28(RotationEditorScreen rotationEditorScreen, RotationEditorScreen.Drag drag, CustomRotationSettings.Def def, float f, float f2) {
        return makeReturn195(rotationEditorScreen, drag, def, f, f2);
    }

    public static int readValue961(RotationEditorScreen rotationEditorScreen) {
        return rotationEditorScreen.count296;
    }

    public void execStep958() {
        super.added();
    }

    public static void execStep430(Object obj) {
        ((RotationEditorScreen)obj).execStep958();
    }

    public boolean evalCheck434() {
        return super.capturesInput();
    }

    public static boolean evalCheck167(Object obj) {
        return ((RotationEditorScreen)obj).evalCheck434();
    }

    public boolean evalCheck436(CharacterEvent characterEvent) {
        return super.charTyped(characterEvent);
    }

    public static boolean evalCheck250(Object obj, Object obj2) {
        return ((RotationEditorScreen)obj).evalCheck436((CharacterEvent)obj2);
    }

    public void execStep959(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractRenderState(graphics, i, i2, f);
    }

    public static void execStep102(Object obj, Object obj2, int i, int i2, float f) {
        ((RotationEditorScreen)obj).execStep959((GuiGraphicsExtractor)obj2, i, i2, f);
    }

    public boolean evalCheck437() {
        return super.isInputCaptured();
    }

    public static boolean evalCheck101(Object obj) {
        return ((RotationEditorScreen)obj).evalCheck437();
    }

    public boolean evalCheck438(KeyEvent keyEvent) {
        return super.keyPressed(keyEvent);
    }

    public boolean evalCheck439(MouseButtonEvent mouseButtonEvent, boolean flag) {
        return super.mouseClicked(mouseButtonEvent, flag);
    }

    public boolean evalCheck440(MouseButtonEvent mouseButtonEvent, double d, double d2) {
        return super.mouseDragged(mouseButtonEvent, d, d2);
    }

    public boolean evalCheck441(MouseButtonEvent mouseButtonEvent) {
        return super.mouseReleased(mouseButtonEvent);
    }

    public boolean evalCheck442(double d, double d2, double d3, double d4) {
        return super.mouseScrolled(d, d2, d3, d4);
    }

    public static boolean evalCheck144(Object obj, double d, double d2, double d3, double d4) {
        return ((RotationEditorScreen)obj).evalCheck442(d, d2, d3, d4);
    }

    public void execStep960() {
        super.onClose();
    }

    public static void execStep415(Object obj) {
        ((RotationEditorScreen)obj).execStep960();
    }

    public static Object presetImpl(Object instance) {
        return CustomRotationProfiles.activeImpl(((RotationEditorScreen)instance).customRotationProfiles1);
    }

    public void execStep961() {
        super.removed();
    }

    public static void execStep311(Object obj) {
        ((RotationEditorScreen)obj).execStep961();
    }

    public boolean evalCheck444() {
        return super.shouldCloseOnEsc();
    }

    public static boolean evalCheck345(Object obj) {
        return ((RotationEditorScreen)obj).evalCheck444();
    }

    public static boolean submitImpl(Object instance) {
        execStep526(instance);
        return true;
    }

    public static boolean runStep195(Object obj) {
        MenuTextField obj2 = ((RotationEditorScreen)obj).focusedField();
        return obj2 == null;
    }

    public static void execStep133(Object obj) {
        Object obj2 = resolveObject502(obj);
        int i = ((RotationEditorScreen)obj).count296;
        Object obj3 = CustomRotationProfile.pointsForImpl(obj2, i);
        if (((RotationEditorScreen)obj).state132 != null && ((List)obj3).size() > 1) {
            Object obj4 = ((RotationEditorScreen)obj).state132;
            if (((List)obj3).contains(obj4)) {
                Object obj5 = ((RotationEditorScreen)obj).state132;
                execStep801(obj, obj5);
                Object obj6 = ((RotationEditorScreen)obj).state132;
                ((List)obj3).remove(obj6);
                Object first = ((List)obj3).getFirst();
                CustomRotationProfile.AimPoint aimPoint = (CustomRotationProfile.AimPoint)first;
                ((RotationEditorScreen)obj).state132 = aimPoint;
                execStep846(obj);
                return;
            }
        }
    }

    public static void execStep526(Object obj) {
        Object presetResult = presetImpl(obj);
        CustomRotationProfiles customRotationProfiles = ((RotationEditorScreen)obj).customRotationProfiles1;
        String str = ((RotationEditorScreen)obj).menuTextField10.label146;
        if (CustomRotationProfiles.renameImpl(customRotationProfiles, presetResult, str)) {
            execStep360(obj, "Переименовано");
            ((RotationEditorScreen)obj).focus((MenuTextField)null);
        } else {
            execStep360(obj, "Имя занято или пустое");
            MenuTextField menuTextField = ((RotationEditorScreen)obj).menuTextField10;
            String name = ((CustomRotationProfile)presetResult).name;
            menuTextField.setQuiet(name);
        }
    }

    public static void execStep104(Object obj, Object obj2) {
        CustomRotationProfiles.selectImpl(((RotationEditorScreen)obj).customRotationProfiles1, obj2);
        ((RotationEditorScreen)obj).state132 = null;
        MenuTextField menuTextField = ((RotationEditorScreen)obj).menuTextField10;
        String name = ((CustomRotationProfile)obj2).name;
        menuTextField.setQuiet(name);
        ((RotationEditorScreen)obj).table43.clear();
        ((RotationEditorScreen)obj).table44.clear();
        float f = Float.intBitsToFloat(2143289344);
        ((RotationEditorScreen)obj).ratio634 = f;
        ((RotationEditorScreen)obj).focus((MenuTextField)null);
    }

    public static void execStep108(Object obj, float f, float f2) {
        Object presetResult = presetImpl(obj);
        if (((RotationEditorScreen)obj).state133 != null) {
            List curve = ((CustomRotationProfile)presetResult).curve;
            Object obj2 = ((RotationEditorScreen)obj).state133;
            if (curve.contains(obj2)) {
                Object first = ((CustomRotationProfile)presetResult).curve.getFirst();
                Object obj3 = ((RotationEditorScreen)obj).state133;
                boolean flag = first == obj3;
                if (!flag) {
                    Object obj4 = ((RotationEditorScreen)obj).state133;
                    float t = calcScalar122(calcScalar34(f), 0.05F, 12.0F);
                    ((CustomRotationProfile.Key)obj4).t = t;
                }

                Object obj5 = ((RotationEditorScreen)obj).state133;
                float f3 = calcScalar98(f2);
                float f4 = -10.0F;
                float f5 = calcScalar122(f3, f4, 40.0F);
                ((CustomRotationProfile.Key)obj5).value = f5;
                List curve2 = ((CustomRotationProfile)presetResult).curve;
                Comparator comparator = resolveComparator4();
                curve2.sort(comparator);
                return;
            }
        }
    }

    public static void execStep111(Object obj, Object obj2, float f) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        float f3 = ((RotationEditorScreen)obj).ratio638;
        Object obj5 = ((RotationEditorScreen)obj).state135;
        float f4;
        if (obj5 != null) {
            f4 = 1.0F;
        } else {
            f4 = 0.0F;
        }

        float obj6 = MenuTheme.approach(f3, f4, f, 18.0F);
        ((RotationEditorScreen)obj).ratio638 = obj6;
        Object obj7 = ((RotationEditorScreen)obj).state135;
        Object obj8;
        if (obj7 != null) {
            obj8 = ((RotationEditorScreen)obj).state135;
        } else {
            obj8 = ((RotationEditorScreen)obj).state136;
        }

        if (obj8 != null) {
            float obj9 = ((RotationEditorScreen)obj).ratio638;
            int i = obj9 != 0.01F ? (!Float.isNaN(obj9) && !Float.isNaN(0.01F) ? Float.compare(obj9, 0.01F) : 1) : 0;
            if (i >= 0) {
                Object optionsResult = CustomRotationSettings.Def.optionsImpl(obj8);
                float f5 = Array.getLength(optionsResult) * 28.0F;
                float f6 = 6.0F + f5;
                float f7 = ((RotationEditorScreen)obj).ratio636 + f6;
                int i2 = f7 != 982.0F ? (!Float.isNaN(f7) && !Float.isNaN(982.0F) ? Float.compare(f7, 982.0F) : -1) : 0;
                float f8;
                if (i2 > 0) {
                    f8 = ((RotationEditorScreen)obj).ratio636 - 36.0F - f6;
                } else {
                    f8 = ((RotationEditorScreen)obj).ratio636;
                }

                float obj10 = MenuTheme.smooth(((RotationEditorScreen)obj).ratio638);
                float f9 = guiShapeRenderer16.opacity();
                GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
                float f10 = f9 * obj10;
                guiShapeRenderer.draw41(f10);
                float f11 = 0.4F * obj10;
                float f12 = 0.6F + f11;
                float f13 = f6 * f12;
                ScreenRectangle screenRectangle = guiShapeRenderer16.resolveScreenRectangle2();
                GuiShapeRenderer guiShapeRenderer2 = guiShapeRenderer16;
                float f14 = ((RotationEditorScreen)obj).ratio635 - 2.0F;
                float f15 = f8 - 2.0F;
                float f16 = ((RotationEditorScreen)obj).ratio637 + 4.0F;
                float f17 = f13 + 4.0F;
                guiShapeRenderer2.render185((GuiGraphicsExtractor)obj2, f14, f15, f16, f17);
                float f18 = ((RotationEditorScreen)obj).ratio635;
                float f19 = ((RotationEditorScreen)obj).ratio637;
                WidgetDrawing.drawEditorPanel((GuiGraphicsExtractor)obj2, f18, f8, f19, f6, 8.0F);
                ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
                Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
                float f20 = ((RotationEditorScreen)obj).ratio635;
                matrix3x2fStack.translate(f20, f8);
                float f21 = ((RotationEditorScreen)obj).ratio637;
                long l = ((RotationEditorScreen)obj).stamp102;
                int i3 = UiDrawing.accent();
                WidgetDrawing.render148((GuiGraphicsExtractor)obj2, f21, f6, 8.0F, l, i3);
                ((GuiGraphicsExtractor)obj2).pose().popMatrix();
                Object presetResult = presetImpl(obj);
                Object obj11 = CustomRotationSettings.Def.resolveObject441(obj8);
                int i4 = Math.round(CustomRotationProfile.getImpl(presetResult, obj11));
                int i5 = 0;

                while (true) {
                    int length = Array.getLength(optionsResult);
                    if (i5 >= length) {
                        guiShapeRenderer16.draw40(screenRectangle);
                        guiShapeRenderer16.draw41(f9);
                        float[] floats = ((RotationEditorScreen)obj3).ratioArray42;
                        float f44 = ((RotationEditorScreen)obj3).ratio635;
                        floats[0] = f44;
                        float[] floats2 = ((RotationEditorScreen)obj3).ratioArray42;
                        floats2[1] = f8;
                        float[] floats3 = ((RotationEditorScreen)obj3).ratioArray42;
                        float f45 = ((RotationEditorScreen)obj3).ratio637;
                        floats3[2] = f45;
                        float[] floats4 = ((RotationEditorScreen)obj3).ratioArray42;
                        floats4[3] = f6;
                        return;
                    }

                    float obj12 = f8 + 3.0F;
                    float f22 = i5 * 28.0F;
                    float f23 = obj12 + f22;
                    Object obj13 = ((RotationEditorScreen)obj3).state135;
                    float f27;
                    if (obj13 != null) {
                        String obj14 = ("rc.drop." + i5);
                        float f24 = ((RotationEditorScreen)obj3).ratio635 + 3.0F;
                        float f25 = ((RotationEditorScreen)obj3).ratio637 - 6.0F;
                        float f26 = 27.0F;
                        f27 = ((RotationEditorScreen)obj3).hover(obj14, f24, f23, f25, f26, f2);
                    } else {
                        f27 = 0.0F;
                    }

                    Object obj15 = CustomRotationSettings.Def.resolveObject441(obj8);
                    String str = ("rc.drop.sel." + obj15 + "." + i5);
                    float f28;
                    if (i5 == i4) {
                        f28 = 1.0F;
                    } else {
                        f28 = 0.0F;
                    }

                    float obj16 = ((RotationEditorScreen)obj3).animate(str, f28, f2, 16.0F);
                    float f29 = Math.max(obj16, f27);
                    int i6 = f29 != 0.01F ? (!Float.isNaN(f29) && !Float.isNaN(0.01F) ? Float.compare(f29, 0.01F) : -1) : 0;
                    if (i6 > 0) {
                        GuiShapeRenderer obj17 = guiShapeRenderer16;
                        float f30 = ((RotationEditorScreen)obj3).ratio635 + 3.0F;
                        float f31 = ((RotationEditorScreen)obj3).ratio637 - 6.0F;
                        float f32 = 27.0F;
                        int i7 = UiDrawing.computeIndex18();
                        float f33 = 0.7F * f27;
                        float f34 = Math.max(obj16, f33);
                        int i8 = MenuTheme.computeIndex11(i7, f34);
                        obj17.render191((GuiGraphicsExtractor)obj4, f30, f23, f31, f32, 6.0F, i8);
                    }

                    FontRenderer.Face obj18 = UiDrawing.face15;
                    Object obj19 = ((Object[])optionsResult)[i5];
                    float f35 = ((RotationEditorScreen)obj3).ratio635 + 12.0F;
                    float f36 = 13.5F;
                    float f37 = f23 + f36;
                    int i9 = MenuTheme.sub();
                    int i10 = UiDrawing.computeIndex47();
                    float f38 = Math.max(obj16, f27);
                    int i11 = UiDrawing.mix(i9, i10, f38);
                    UiDrawing.text((GuiGraphicsExtractor)obj4, obj18, (String)obj19, f35, f37, 12.0F, i11);
                    int i12 = obj16 != 0.01F ? (!Float.isNaN(obj16) && !Float.isNaN(0.01F) ? Float.compare(obj16, 0.01F) : -1) : 0;
                    if (i12 > 0) {
                        float obj20 = ((RotationEditorScreen)obj3).ratio635;
                        float f39 = ((RotationEditorScreen)obj3).ratio637;
                        float f40 = obj20 + f39 - 12.0F - 12.0F;
                        float f41 = f23 + 7.5F;
                        int i13 = MenuTheme.computeIndex11(UiDrawing.computeIndex47(), obj16);
                        UiDrawing.icon((GuiGraphicsExtractor)obj4, "check", f40, f41, 12.0F, i13);
                    }

                    if (((RotationEditorScreen)obj3).state135 != null) {
                        float obj21 = ((RotationEditorScreen)obj3).ratio635 + 3.0F;
                        float f42 = ((RotationEditorScreen)obj3).ratio637 - 6.0F;
                        float f43 = 27.0F;
                        Runnable task = resolveRunnable236((RotationEditorScreen)obj3, (CustomRotationSettings.Def)obj8, i5);
                        ((RotationEditorScreen)obj3).clickable(obj21, f23, f42, f43, task, (Runnable)null);
                    }

                    i5++;
                }
            }
        }

    }

    public static void execStep165(Object obj, boolean flag) {
        boolean obj2 = flag;
        Object presetResult = presetImpl(obj);
        Object obj3 = resolveObject560(obj, presetResult);
        float f = ((RotationEditorScreen)obj).ratio144;
        float f2 = ((RotationEditorScreen)obj).ratio145;
        Object obj4 = resolveObject744(obj, obj3, f, f2);
        if (!obj2) {
            if (obj4 != null && ((List)resolveObject560(obj, presetResult)).size() > 1) {
                ((RotationEditorScreen)obj).state132 = obj4;
                execStep133(obj);
            }
        } else if (obj4 != null) {
            ((RotationEditorScreen)obj).state132 = obj4;
            if (evalCheck284(obj, presetResult) || ((CustomRotationProfile)presetResult).builtIn) {
                resolveObject502(obj);
            }

            RotationEditorScreen.Drag point = RotationEditorScreen.Drag.POINT;
            ((RotationEditorScreen)obj).drag1 = point;
        } else {
            float obj5 = ((RotationEditorScreen)obj).ratio144;
            float f3 = calcScalar40(obj);
            float f4 = (obj5 - f3) / 138.0F;
            float f5 = calcScalar51(obj);
            float f6 = (((RotationEditorScreen)obj).ratio630 / 2.0F + 0.0625F) * 230.0F;
            float f7 = f5 + f6;
            float f8 = ((RotationEditorScreen)obj).ratio145;
            float f9 = f7 - f8;
            float f10 = ((RotationEditorScreen)obj).ratio630 * 230.0F;
            float f11 = f9 / f10;
            float f12 = Math.abs(f4);
            int i = f12 != 0.75F ? (!Float.isNaN(f12) && !Float.isNaN(0.75F) ? Float.compare(f12, 0.75F) : -1) : 0;
            if (i <= 0) {
                float obj6 = -0.1F;
                int i2 = f11 != obj6 ? (!Float.isNaN(f11) && !Float.isNaN(obj6) ? Float.compare(f11, obj6) : 1) : 0;
                if (i2 >= 0) {
                    int obj7 = f11 != 1.1F ? (!Float.isNaN(f11) && !Float.isNaN(1.1F) ? Float.compare(f11, 1.1F) : -1) : 0;
                    if (obj7 <= 0) {
                        if (!evalCheck284(obj, presetResult)) {
                            int obj8 = ((RotationEditorScreen)obj).count296;
                            if (((List)CustomRotationProfile.pointsForImpl(presetResult, obj8)).size() >= 8) {
                                execStep360(obj, "Не больше 8 точек");
                                return;
                            }
                        }

                        Object obj9 = resolveObject502(obj);
                        int i3 = ((RotationEditorScreen)obj).count296;
                        Object obj10 = CustomRotationProfile.pointsForImpl(obj9, i3);
                        if (((List)obj10).size() >= 8) {
                            execStep360(obj, "Не больше 8 точек");
                            return;
                        }

                        float obj11 = -0.5F;
                        float f13 = calcScalar122(f4, obj11, 0.5F);
                        float f14 = calcScalar122(f11, 0.0F, 1.0F);
                        CustomRotationProfile.AimPoint aimPoint = new CustomRotationProfile.AimPoint(f13, f14, 0.25F, 0.06F, false);
                        ((List)obj10).add(aimPoint);
                        Map map = ((RotationEditorScreen)obj).table43;
                        float[] floats = new float[3];
                        float f15 = ((RotationEditorScreen)obj).ratio144;
                        floats[0] = f15;
                        float f16 = ((RotationEditorScreen)obj).ratio145;
                        floats[1] = f16;
                        floats[2] = 0.0F;
                        map.put(aimPoint, floats);
                        ((RotationEditorScreen)obj).state132 = aimPoint;
                        RotationEditorScreen.Drag point2 = RotationEditorScreen.Drag.POINT;
                        ((RotationEditorScreen)obj).drag1 = point2;
                        execStep846(obj);
                        return;
                    }
                }
            }
        }
    }

    public static void execStep191(Object obj, int i) {
        Object presetResult = presetImpl(obj);
        switch (i) {
            case 0:
                CustomRotationProfiles.removeImpl(((RotationEditorScreen)obj).customRotationProfiles1, presetResult);
                Object activeResult = CustomRotationProfiles.activeImpl(((RotationEditorScreen)obj).customRotationProfiles1);
                execStep104(obj, activeResult);
                execStep360(obj, "Пресет удалён");
                break;
            case 1:
                CustomRotationProfiles obj2 = ((RotationEditorScreen)obj).customRotationProfiles1;
                String str = ((((CustomRotationProfile)presetResult).name) + " (копия)");
                Object obj3 = CustomRotationProfiles.duplicateImpl(obj2, presetResult, str);
                execStep104(obj, obj3);
                execStep360(obj, "Скопировано");
                break;
            case 2:
                KeyboardHandler keyboardHandler = ((RotationEditorScreen)obj).minecraft.keyboardHandler;
                Object obj4 = CustomRotationProfiles.exportJsonImpl(((RotationEditorScreen)obj).customRotationProfiles1, presetResult);
                keyboardHandler.setClipboard((String)obj4);
                execStep360(obj, "Пресет скопирован в буфер обмена");
                break;
            case 3:
                CustomRotationProfiles obj5 = ((RotationEditorScreen)obj).customRotationProfiles1;
                String clipboard = ((RotationEditorScreen)obj).minecraft.keyboardHandler.getClipboard();
                Object obj6 = CustomRotationProfiles.importJsonImpl(obj5, clipboard);
                if (obj6 == null) {
                    execStep360(obj, "В буфере обмена нет пресета");
                } else {
                    execStep104(obj, obj6);
                    String name = ((CustomRotationProfile)obj6).name;
                    String str2 = ("Импортирован «" + name + "»");
                    execStep360(obj, str2);
                }
        }
    }

    public static float calcScalar34(float f) {
        return (f - 474.0F) / 630.0F * 12.0F;
    }

    public static void execStep313(Object obj, float f) {
        float obj2 = ((RotationEditorScreen)obj).ratio628;
        float f2 = f - obj2;
        float f3 = ((RotationEditorScreen)obj).ratio629;
        float f4 = calcScalar122(f2 / f3, 0.0F, 1.0F);
        RotationEditorScreen.Drag drag = ((RotationEditorScreen)obj).drag1;
        RotationEditorScreen.Drag setting = RotationEditorScreen.Drag.SETTING;
        if (drag == setting && ((RotationEditorScreen)obj).state134 != null) {
            Object presetResult = presetImpl(obj);
            Object obj3 = CustomRotationSettings.Def.resolveObject441(((RotationEditorScreen)obj).state134);
            float minResult = CustomRotationSettings.Def.minImpl(((RotationEditorScreen)obj).state134);
            float maxResult = CustomRotationSettings.Def.maxImpl(((RotationEditorScreen)obj).state134);
            float minResult2 = CustomRotationSettings.Def.minImpl(((RotationEditorScreen)obj).state134);
            float f5 = maxResult - minResult2;
            float f6 = f4 * f5;
            float f7 = minResult + f6;
            CustomRotationProfile.setImpl(presetResult, obj3, f7);
        } else {
            if (((RotationEditorScreen)obj).state132 != null) {
                RotationEditorScreen.Drag obj4 = ((RotationEditorScreen)obj).drag1;
                RotationEditorScreen.Drag weight = RotationEditorScreen.Drag.WEIGHT;
                if (obj4 == weight) {
                    Object obj5 = ((RotationEditorScreen)obj).state132;
                    float weight2 = Math.max(0.01F, f4);
                    ((CustomRotationProfile.AimPoint)obj5).weight = weight2;
                } else {
                    RotationEditorScreen.Drag obj6 = ((RotationEditorScreen)obj).drag1;
                    RotationEditorScreen.Drag spread = RotationEditorScreen.Drag.SPREAD;
                    if (obj6 == spread) {
                        Object obj7 = ((RotationEditorScreen)obj).state132;
                        float spread2 = Math.round(f4 * 0.3F * 100.0F) / 100.0F;
                        ((CustomRotationProfile.AimPoint)obj7).spread = spread2;
                    }
                }
            }
        }
    }

    public static void execStep351(Object obj, boolean flag) {
        boolean obj2 = flag;
        Object presetResult = presetImpl(obj);
        float f = ((RotationEditorScreen)obj).ratio144;
        float f2 = ((RotationEditorScreen)obj).ratio145;
        Object obj3 = CustomRotationProfile.Key.resolveObject467(obj, presetResult, f, f2);
        int i;
        if (obj3 == null) {
            i = -1;
        } else {
            i = ((CustomRotationProfile)presetResult).curve.indexOf(obj3);
        }

        if (!obj2) {
            if (obj3 != null && i > 0 && ((CustomRotationProfile)presetResult).curve.size() > 2) {
                ((CustomRotationProfile)resolveObject502(obj)).curve.remove(i);
                execStep846(obj);
            }
        } else if (obj3 != null) {
            ((RotationEditorScreen)obj).state133 = obj3;
            Object obj4 = ((CustomRotationProfile)resolveObject502(obj)).curve.get(i);
            CustomRotationProfile.Key key4 = (CustomRotationProfile.Key)obj4;
            ((RotationEditorScreen)obj).state133 = key4;
            RotationEditorScreen.Drag key = RotationEditorScreen.Drag.KEY;
            ((RotationEditorScreen)obj).drag1 = key;
        } else {
            float obj5 = ((RotationEditorScreen)obj).ratio144;
            float f3 = calcScalar89(((CustomRotationProfile)presetResult).hitT);
            float f4 = Math.abs(obj5 - f3);
            int i2 = f4 != 6.0F ? (!Float.isNaN(f4) && !Float.isNaN(6.0F) ? Float.compare(f4, 6.0F) : 1) : 0;
            if (i2 <= 0) {
                resolveObject502(obj);
                RotationEditorScreen.Drag hit = RotationEditorScreen.Drag.HIT;
                ((RotationEditorScreen)obj).drag1 = hit;
            } else if (((CustomRotationProfile)presetResult).curve.size() >= 16) {
                execStep360(obj, "Не больше 16 точек на кривой");
            } else {
                Object obj6 = resolveObject502(obj);
                float f5 = calcScalar122(calcScalar34(((RotationEditorScreen)obj).ratio144), 0.05F, 12.0F);
                float f6 = calcScalar98(((RotationEditorScreen)obj).ratio145);
                float f7 = -10.0F;
                float f8 = calcScalar122(f6, f7, 40.0F);
                CustomRotationProfile.Key key2 = new CustomRotationProfile.Key(f5, f8);
                Map map = ((RotationEditorScreen)obj).table44;
                float[] floats = new float[]{f5, 0.0F};
                float f9 = CustomRotationProfile.valueImpl(obj6, f5);
                floats[1] = f9;
                map.put(key2, floats);
                ((CustomRotationProfile)obj6).curve.add(key2);
                List curve = ((CustomRotationProfile)obj6).curve;
                Comparator comparator = resolveComparator9();
                curve.sort(comparator);
                ((RotationEditorScreen)obj).state133 = key2;
                RotationEditorScreen.Drag key3 = RotationEditorScreen.Drag.KEY;
                ((RotationEditorScreen)obj).drag1 = key3;
            }
        }
    }

    public static void execStep353(Object obj, Object obj2, Object obj3, float f, long l) {
        FontRenderer.Face obj4 = UiDrawing.face18;
        float f2 = 1144.0F;
        float f3 = 188.0F;
        int i = MenuTheme.mute();
        UiDrawing.text((GuiGraphicsExtractor)obj2, obj4, "ПРЕСЕТ", f2, f3, 10.0F, i);
        float f4 = 200.0F;
        if (((CustomRotationProfile)obj3).builtIn) {
            GuiShapeRenderer obj5 = guiShapeRenderer16;
            int i2 = UiDrawing.computeIndex18();
            obj5.render191((GuiGraphicsExtractor)obj2, 1142.0F, f4, 598.0F, 36.0F, 9.0F, i2);
            GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
            int i3 = UiDrawing.line();
            guiShapeRenderer.outline((GuiGraphicsExtractor)obj2, 1142.0F, f4, 598.0F, 36.0F, 9.0F, i3, 1.0F);
            FontRenderer.Face face = UiDrawing.face16;
            String name = ((CustomRotationProfile)obj3).name;
            float f5 = 1154.0F;
            float f6 = f4 + 18.0F;
            int i4 = UiDrawing.computeIndex47();
            UiDrawing.text((GuiGraphicsExtractor)obj2, face, name, f5, f6, 13.0F, i4);
            FontRenderer.Face face2 = UiDrawing.face15;
            float f7 = 1728.0F;
            float f8 = f4 + 18.0F;
            int i5 = MenuTheme.mute();
            UiDrawing.measure10((GuiGraphicsExtractor)obj2, face2, "встроенный — переименовать можно копию", f7, f8, 11.5F, i5);
        } else {
            float obj6 = wbuttonWidth((String)null, "Переименовать");
            MenuTextField menuTextField = ((RotationEditorScreen)obj).menuTextField10;
            float f9 = 598.0F - obj6 - 8.0F;
            ((RotationEditorScreen)obj).wfield((GuiGraphicsExtractor)obj2, menuTextField, "edit", 1142.0F, f4, f9, 36.0F, f, l);
            float f10 = 1740.0F - obj6;
            float f11 = f4 + 1.0F;
            Runnable task = resolveRunnable179((RotationEditorScreen)obj);
            ((RotationEditorScreen)obj)
                .wbutton((GuiGraphicsExtractor)obj2, "rc.rename", f10, f11, obj6, 34.0F, (String)null, "Переименовать", 0, true, f, task);
        }

        float obj7 = f4 + 52.0F;
        float f12 = calcScalar17(obj, obj2, obj3, 1142.0F, obj7, 598.0F, f);
        float f13 = f12 + 16.0F;
        float f14 = f12 + 16.0F;
        float f15 = 974.0F - f14;
        execStep341(obj, obj2, obj3, 1142.0F, f13, 598.0F, f15, f);
    }

    public static void execStep360(Object obj, Object obj2) {
        ((RotationEditorScreen)obj).label261 = (String)obj2;
        long l = System.nanoTime();
        ((RotationEditorScreen)obj).stamp101 = l;
    }

    public static void execStep483(Object obj, Object obj2) {
        ThemeManager instance = ThemeManager.INSTANCE;
        int i = instance.mode();
        boolean flag = i == 2;
        float f = instance.windowOpacity() / 100.0F;
        if (flag) {
            if (WorldBlurRenderer.ready() && ((RotationEditorScreen)obj).minecraft.level != null) {
                f = 0.62F * f / 0.96F;
            } else {
                f = 0.95F;
            }
        }

        int obj3 = Math.round(Math.min(1.0F, f) * 255.0F) << 24;
        int i2 = UiDrawing.computeIndex50();
        int i3 = obj3 | i2;
        GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
        int i4 = MenuTheme.computeIndex11(0, 0.35F);
        guiShapeRenderer.render186((GuiGraphicsExtractor)obj2, 142.0F, 82.0F, 1636.0F, 940.0F, 40.0F, i4, 3);
        if (flag) {
            MenuTheme.frostedGlass((GuiGraphicsExtractor)obj2, 160.0F, 90.0F, 1600.0F, 900.0F, 22.0F, i3, -1, false);
        } else {
            guiShapeRenderer16.render191((GuiGraphicsExtractor)obj2, 160.0F, 90.0F, 1600.0F, 900.0F, 22.0F, i3);
        }

        GuiShapeRenderer obj4 = guiShapeRenderer16;
        int i5 = UiDrawing.line();
        obj4.outline((GuiGraphicsExtractor)obj2, 160.0F, 90.0F, 1600.0F, 900.0F, 22.0F, i5, 1.0F);
    }

    public static void execStep584(Object obj, Object obj2, Object obj3, float f) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        float f2 = f;
        GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
        int i = UiDrawing.computeIndex18();
        guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, 426.0F, 182.0F, 700.0F, 566.0F, 14.0F, i);
        GuiShapeRenderer guiShapeRenderer2 = guiShapeRenderer16;
        int i2 = UiDrawing.accent(0.1F);
        guiShapeRenderer2.render186((GuiGraphicsExtractor)obj2, 516.0F, 222.0F, 520.0F, 460.0F, 260.0F, i2, 3);
        GuiShapeRenderer guiShapeRenderer3 = guiShapeRenderer16;
        int i3 = UiDrawing.line();
        guiShapeRenderer3.outline((GuiGraphicsExtractor)obj2, 426.0F, 182.0F, 700.0F, 566.0F, 14.0F, i3, 1.0F);
        float f3 = calcScalar105(obj);

        for (int i4 = 0; i4 < 7; i4++) {
            GuiShapeRenderer obj7 = guiShapeRenderer16;
            float f4 = f3 + 4.0F;
            float f5 = i4 * i4 * 2.2F;
            float f6 = f4 + f5;
            int i5 = tint(0.05F);
            obj7.render191((GuiGraphicsExtractor)obj5, 427.0F, f6, 698.0F, 1.0F, 0.0F, i5);
        }

        GuiShapeRenderer obj8 = guiShapeRenderer16;
        float f7 = calcScalar40(obj) - 95.0F;
        float f8 = f3 - 6.0F;
        int i6 = MenuTheme.computeIndex11(0, 0.35F);
        obj8.render191((GuiGraphicsExtractor)obj5, f7, f8, 190.0F, 14.0F, 7.0F, i6);
        execStep727(obj, obj5, f);
        float f9 = calcScalar80(obj);
        float f10 = calcScalar40(obj);
        float f11 = 69.0F;
        float f12 = f10 - f11;
        float f13 = f3 - f9;
        int i7 = tint(0.35F);
        execStep757(obj5, f12, f9, 138.0F, f13, i7);
        FontRenderer.Face face = UiDrawing.face18;
        Locale root = Locale.ROOT;
        Object[] args = new Object[1];
        Float f14 = ((RotationEditorScreen)obj).ratio630;
        args[0] = f14;
        String str = String.format(root, "%.1f", args);
        String str2 = ("хитбокс 0.6 × " + str);
        float f15 = f12 + 138.0F + 8.0F;
        float f16 = f9 + 6.0F;
        int i8 = MenuTheme.mute();
        UiDrawing.text((GuiGraphicsExtractor)obj5, face, str2, f15, f16, 10.0F, i8);
        int i9 = ((RotationEditorScreen)obj).entries51.size();

        for (int i10 = i9 - 1; i10 >= 0; i10--) {
            Object obj9 = ((RotationEditorScreen)obj4).entries51.get(i10);
            float[] floats = (float[])obj9;
            float f17 = floats[2];
            float f18 = f2 * 6.0F;
            float f19 = f17 - f18;
            floats[2] = f19;
            float f20 = floats[2];
            int i11 = f20 != 0.0F ? (!Float.isNaN(f20) && !Float.isNaN(0.0F) ? Float.compare(f20, 0.0F) : 1) : 0;
            if (i11 <= 0) {
                ((RotationEditorScreen)obj4).entries51.remove(i10);
            } else {
                float obj10 = floats[2];
                float f21 = 13.0F * obj10;
                GuiShapeRenderer guiShapeRenderer4 = guiShapeRenderer16;
                float f22 = floats[0];
                float f23 = f21 / 2.0F;
                float f24 = f22 - f23;
                float f25 = floats[1];
                float f26 = f21 / 2.0F;
                float f27 = f25 - f26;
                float f28 = f21 / 2.0F;
                float f29 = floats[2];
                int i12 = MenuTheme.computeIndex11(16777215, f29);
                guiShapeRenderer4.render191((GuiGraphicsExtractor)obj5, f24, f27, f21, f21, f28, i12);
            }
        }

        Object obj11 = resolveObject560(obj4, obj3);
        boolean flag = evalCheck284(obj4, obj3);
        Set set = ((RotationEditorScreen)obj4).table43.keySet();
        Predicate pred = resolvePredicate43((List)obj11, (CustomRotationProfile)obj3);
        set.removeIf(pred);
        float f30 = calcScalar40(obj4) + 150.0F;
        float f31 = guiShapeRenderer16.opacity();
        if (flag) {
            GuiShapeRenderer obj12 = guiShapeRenderer16;
            float f32 = f31 * 0.45F;
            obj12.draw41(f32);
        }

        int obj13 = 0;

        while (true) {
            int obj14 = ((List)obj11).size();
            if (obj13 >= obj14) {
                guiShapeRenderer16.draw41(f31);
                boolean flag3 = ((RotationEditorScreen)obj4).enabled104;
                float f77;
                if (flag3) {
                    f77 = 1.0F;
                } else {
                    f77 = 0.0F;
                }

                float obj24 = ((RotationEditorScreen)obj4).animate("rc.preview", f77, f2, 10.0F);
                int i36 = obj24 != 0.01F ? (!Float.isNaN(obj24) && !Float.isNaN(0.01F) ? Float.compare(obj24, 0.01F) : -1) : 0;
                if (i36 > 0) {
                    float obj25 = guiShapeRenderer16.opacity();
                    GuiShapeRenderer guiShapeRenderer12 = guiShapeRenderer16;
                    float f78 = obj25 * obj24;
                    guiShapeRenderer12.draw41(f78);
                    RotationEditorScreen$Preview.drawImpl(((RotationEditorScreen)obj4).preview1, obj5, obj3, f2);
                    guiShapeRenderer16.draw41(obj25);
                }

                if (flag) {
                    String[] obj26 = labelArray36;
                    int i37 = ((RotationEditorScreen)obj4).count296;
                    Object obj27 = obj26[i37];
                    String str6 = ("Для «" + obj27 + "» точек нет — берутся точки «Спереди». Поставь точку, и набор начнётся с их копии.");
                    float f79 = UiDrawing.width(UiDrawing.face15, str6, 11.5F) + 24.0F;
                    GuiShapeRenderer guiShapeRenderer13 = guiShapeRenderer16;
                    float f80 = calcScalar40(obj4);
                    float f81 = f79 / 2.0F;
                    float f82 = f80 - f81;
                    int i38 = MenuTheme.computeIndex11(-674492, 0.12F);
                    guiShapeRenderer13.render191((GuiGraphicsExtractor)obj5, f82, 238.0F, f79, 28.0F, 8.0F, i38);
                    FontRenderer.Face face3 = UiDrawing.face15;
                    float f83 = calcScalar40(obj4);
                    UiDrawing.measure8((GuiGraphicsExtractor)obj5, face3, str6, f83, 252.0F, 11.5F, -674492);
                }

                float obj28 = 6.0F;
                String[] strings = labelArray36;
                int length = Array.getLength(strings);

                for (int i39 = 0; i39 < length; i39++) {
                    Object obj29 = strings[i39];
                    float f84 = UiDrawing.width(UiDrawing.face16, (String)obj29, 12.0F) + 22.0F + 2.0F;
                    obj28 += f84;
                }

                float obj30 = 1112.0F - obj28;
                GuiShapeRenderer guiShapeRenderer14 = guiShapeRenderer16;
                int i40 = MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.85F);
                guiShapeRenderer14.render191((GuiGraphicsExtractor)obj5, obj30, 196.0F, obj28, 30.0F, 9.0F, i40);
                float f85 = obj30 + 3.0F;
                int length2 = Array.getLength(labelArray36);
                float[] floats2 = new float[length2];
                int length3 = Array.getLength(labelArray36);
                float[] floats3 = new float[length3];
                int i41 = 0;

                while (true) {
                    int length4 = Array.getLength(labelArray36);
                    if (i41 >= length4) {
                        int obj33 = ((RotationEditorScreen)obj4).count296;
                        float f88 = floats2[obj33];
                        float f89 = ((RotationEditorScreen)obj4).animate("rc.vx", f88, f2, 14.0F);
                        int i42 = ((RotationEditorScreen)obj4).count296;
                        float f90 = floats3[i42];
                        float f91 = ((RotationEditorScreen)obj4).animate("rc.vw", f90, f2, 14.0F);
                        GuiShapeRenderer guiShapeRenderer15 = guiShapeRenderer16;
                        float f92 = 199.0F;
                        int i43 = UiDrawing.accent();
                        guiShapeRenderer15.render191((GuiGraphicsExtractor)obj5, f89, f92, f91, 24.0F, 7.0F, i43);
                        int i44 = 0;

                        while (true) {
                            int length5 = Array.getLength(labelArray36);
                            if (i44 >= length5) {
                                Object obj38 = ((RotationEditorScreen)obj4).state132;
                                boolean flag5;
                                boolean flag6;
                                if (obj38 != null && !flag) {
                                    flag5 = true;
                                    flag6 = true;
                                } else {
                                    flag5 = false;
                                    flag6 = false;
                                }

                                Runnable obj39 = resolveRunnable30((RotationEditorScreen)obj4);
                                float f102 = ((RotationEditorScreen)obj4)
                                        .wbutton(
                                            (GuiGraphicsExtractor)obj5,
                                            "rc.mirror",
                                            440.0F,
                                            196.0F,
                                            0.0F,
                                            30.0F,
                                            (String)null,
                                            "Отразить",
                                            0,
                                            flag5,
                                            f2,
                                            obj39
                                        )
                                    + 6.0F;
                                float f103 = 440.0F + f102;
                                String str7 = "rc.delpt";
                                float f104 = 0.0F;
                                float f105 = 30.0F;
                                Object obj40 = null;
                                String str8 = "Удалить точку";
                                byte b = 2;
                                boolean flag7;
                                if (flag6 && ((List)obj11).size() > 1) {
                                    flag7 = true;
                                } else {
                                    flag7 = false;
                                }

                                obj39 = resolveRunnable101((RotationEditorScreen)obj4);
                                f102 = ((RotationEditorScreen)obj4)
                                        .wbutton(
                                            (GuiGraphicsExtractor)obj5,
                                            str7,
                                            f103,
                                            196.0F,
                                            f104,
                                            f105,
                                            (String)obj40,
                                            str8,
                                            b,
                                            flag7,
                                            f2,
                                            obj39
                                        )
                                    + 6.0F;
                                float f106 = f103 + f102;
                                boolean flag8 = ((RotationEditorScreen)obj4).enabled104;
                                String str9;
                                if (flag8) {
                                    str9 = "Превью: вкл";
                                } else {
                                    str9 = "Превью: выкл";
                                }

                                boolean obj41 = ((RotationEditorScreen)obj4).enabled104;
                                byte b2;
                                if (obj41) {
                                    b2 = 1;
                                } else {
                                    b2 = 0;
                                }

                                Runnable obj42 = resolveRunnable18((RotationEditorScreen)obj4);
                                ((RotationEditorScreen)obj4)
                                    .wbutton(
                                        (GuiGraphicsExtractor)obj5,
                                        "rc.preview.b",
                                        f106,
                                        196.0F,
                                        0.0F,
                                        30.0F,
                                        (String)null,
                                        str9,
                                        b2,
                                        true,
                                        f2,
                                        obj42
                                    );
                                float f107 = 442.0F;
                                String[] strings2 = new String[]{"ЛКМ — поставить и тащить", "ПКМ — удалить", "Колесо — разброс"};
                                int length6 = Array.getLength(strings2);

                                for (int i47 = 0; i47 < length6; i47++) {
                                    Object obj43 = strings2[i47];
                                    FontRenderer.Face face4 = UiDrawing.face15;
                                    int i48 = MenuTheme.mute();
                                    float f108 = UiDrawing.text((GuiGraphicsExtractor)obj5, face4, (String)obj43, f107, 730.0F, 11.0F, i48)
                                        + 18.0F;
                                    f107 += f108;
                                }

                                Runnable obj44 = resolveRunnable183((RotationEditorScreen)obj4);
                                Runnable task2 = resolveRunnable250((RotationEditorScreen)obj4);
                                ((RotationEditorScreen)obj4).clickable(426.0F, 232.0F, 700.0F, 486.0F, obj44, task2);
                                return;
                            }

                            float obj34 = floats2[i44];
                            float f93 = Math.abs(f89 - obj34);
                            float f94 = floats3[i44];
                            float f95 = Math.max(1.0F, f94);
                            float f96 = f93 / f95;
                            float f97 = 1.0F - f96;
                            float f98 = Math.max(0.0F, f97);
                            boolean flag4;
                            if (i44 != 0 && ((List)CustomRotationProfile.pointsForImpl(obj6, i44)).isEmpty()) {
                                flag4 = false;
                            } else {
                                flag4 = true;
                            }

                            FontRenderer.Face obj35 = UiDrawing.face16;
                            Object obj36 = labelArray36[i44];
                            f94 = floats2[i44];
                            f95 = floats3[i44] / 2.0F;
                            f96 = f94 + f95;
                            f97 = 211.0F;
                            int i45;
                            if (flag4) {
                                i45 = MenuTheme.sub();
                            } else {
                                i45 = MenuTheme.mute();
                            }

                            int obj37 = UiDrawing.computeIndex36();
                            int i46 = UiDrawing.mix(i45, obj37, f98);
                            UiDrawing.measure8((GuiGraphicsExtractor)obj5, obj35, (String)obj36, f96, f97, 12.0F, i46);
                            float f99 = floats2[i44];
                            float f100 = 199.0F;
                            float f101 = floats3[i44];
                            Runnable task = resolveRunnable137((RotationEditorScreen)obj4, i44);
                            ((RotationEditorScreen)obj4).clickable(f99, f100, f101, 24.0F, task, (Runnable)null);
                            i44++;
                        }
                    }

                    FontRenderer.Face obj31 = UiDrawing.face16;
                    Object obj32 = labelArray36[i41];
                    float f86 = UiDrawing.width(obj31, (String)obj32, 12.0F) + 22.0F;
                    floats3[i41] = f86;
                    floats2[i41] = f85;
                    float f87 = floats3[i41] + 2.0F;
                    f85 += f87;
                    i41++;
                }
            }

            Object obj15 = ((List)obj11).get(obj13);
            CustomRotationProfile.AimPoint aimPoint = (CustomRotationProfile.AimPoint)obj15;
            Object obj16 = ((RotationEditorScreen)obj4).state132;
            boolean flag2 = aimPoint == obj16 && !flag;
            Object obj17 = resolveObject428(obj4, aimPoint);
            float f33 = ((float[])obj17)[0];
            float f34 = ((float[])obj17)[1];
            float f35 = ((float[])obj17)[2];
            int i13 = System.identityHashCode(aimPoint);
            String str3 = ("rc.sel." + i13);
            float f36;
            if (flag2) {
                f36 = 1.0F;
            } else {
                f36 = 0.0F;
            }

            float obj18 = ((RotationEditorScreen)obj4).animate(str3, f36, f2, 12.0F);
            int i14 = obj18 != 0.01F ? (!Float.isNaN(obj18) && !Float.isNaN(0.01F) ? Float.compare(obj18, 0.01F) : -1) : 0;
            if (i14 > 0) {
                float obj19 = aimPoint.spread * 230.0F;
                float f37 = Math.max(6.0F, obj19);
                float f38 = 0.15F * obj18;
                float f39 = 0.85F + f38;
                float f40 = f37 * f39 * f35;
                GuiShapeRenderer guiShapeRenderer5 = guiShapeRenderer16;
                float f41 = f33 - f40;
                float f42 = f34 - f40;
                float f43 = f40 * 2.0F;
                float f44 = f40 * 2.0F;
                int i15 = UiDrawing.accent();
                float f45 = 0.12F * obj18;
                int i16 = MenuTheme.computeIndex11(i15, f45);
                guiShapeRenderer5.render191((GuiGraphicsExtractor)obj5, f41, f42, f43, f44, f40, i16);
                GuiShapeRenderer guiShapeRenderer6 = guiShapeRenderer16;
                float f46 = f33 - f40;
                float f47 = f34 - f40;
                float f48 = f40 * 2.0F;
                float f49 = f40 * 2.0F;
                int i17 = UiDrawing.accent();
                float f50 = 0.7F * obj18;
                int i18 = MenuTheme.computeIndex11(i17, f50);
                guiShapeRenderer6.outline((GuiGraphicsExtractor)obj5, f46, f47, f48, f49, f40, i18, 1.0F);
            }

            float obj20 = 5.0F * obj18;
            float f51 = (13.0F + obj20) * f35;
            GuiShapeRenderer guiShapeRenderer7 = guiShapeRenderer16;
            float f52 = f51 / 2.0F;
            float f53 = f33 - f52 - 2.0F;
            float f54 = f51 / 2.0F;
            float f55 = f34 - f54 - 2.0F;
            float f56 = f51 + 4.0F;
            float f57 = f51 + 4.0F;
            float f58 = f51 / 2.0F + 2.0F;
            int i19 = MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.6F);
            int i20 = UiDrawing.computeIndex47();
            int i21 = UiDrawing.mix(i19, i20, obj18);
            guiShapeRenderer7.render191((GuiGraphicsExtractor)obj5, f53, f55, f56, f57, f58, i21);
            GuiShapeRenderer guiShapeRenderer8 = guiShapeRenderer16;
            float f59 = f51 / 2.0F;
            float f60 = f33 - f59;
            float f61 = f51 / 2.0F;
            float f62 = f34 - f61;
            float f63 = f51 / 2.0F;
            int i22 = UiDrawing.computeIndex47();
            int i23 = UiDrawing.accent();
            int i24 = UiDrawing.mix(i22, i23, obj18);
            guiShapeRenderer8.render191((GuiGraphicsExtractor)obj5, f60, f62, f51, f51, f63, i24);
            int i25 = obj13 + 1;
            Object obj21 = resolveObject179(aimPoint.v);
            int i26 = Math.round(CustomRotationProfile.AimPoint.normalizedWeightImpl(obj11, aimPoint) * 100.0F);
            String str4 = (i25 + "  " + obj21 + "  " + i26 + "%");
            float f64 = UiDrawing.width(UiDrawing.face16, str4, 12.0F) + 16.0F;
            float f65 = f34 - 12.0F;
            float f66 = guiShapeRenderer16.opacity();
            GuiShapeRenderer guiShapeRenderer9 = guiShapeRenderer16;
            float f67 = f66 * f35;
            guiShapeRenderer9.draw41(f67);
            GuiShapeRenderer guiShapeRenderer10 = guiShapeRenderer16;
            float f68 = f51 / 2.0F;
            float f69 = f33 + f68 + 3.0F;
            float f70 = f34 - 0.5F;
            float f71 = f30 - f33;
            float f72 = f51 / 2.0F;
            float f73 = f71 - f72 - 3.0F;
            float f74 = Math.max(0.0F, f73);
            float f75 = 0.42F * obj18;
            int i27 = tint(0.18F + f75);
            guiShapeRenderer10.render191((GuiGraphicsExtractor)obj5, f69, f70, f74, 1.0F, 0.0F, i27);
            GuiShapeRenderer guiShapeRenderer11 = guiShapeRenderer16;
            int i28 = MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.9F);
            int i29 = UiDrawing.accent();
            int i30 = UiDrawing.mix(i28, i29, obj18);
            guiShapeRenderer11.render191((GuiGraphicsExtractor)obj5, f30, f65, f64, 24.0F, 7.0F, i30);
            int i31 = obj18 != 0.99F ? (!Float.isNaN(obj18) && !Float.isNaN(0.99F) ? Float.compare(obj18, 0.99F) : 1) : 0;
            if (i31 < 0) {
                GuiShapeRenderer obj22 = guiShapeRenderer16;
                int i32 = UiDrawing.line();
                obj22.outline((GuiGraphicsExtractor)obj5, f30, f65, f64, 24.0F, 7.0F, i32, 1.0F);
            }

            int obj23 = System.identityHashCode(aimPoint);
            String str5 = ("rc.tag." + obj23);
            FontRenderer.Face face2 = UiDrawing.face16;
            float f76 = f30 + 8.0F;
            int i33 = UiDrawing.computeIndex47();
            int i34 = UiDrawing.computeIndex36();
            int i35 = UiDrawing.mix(i33, i34, obj18);
            UiDrawing.measure11((GuiGraphicsExtractor)obj5, str5, face2, str4, f76, f34, 12.0F, i35);
            guiShapeRenderer16.draw41(f66);
            obj13++;
        }

    }

    public static void execStep613(Object obj, Object obj2, Object obj3, float f) {
        Object obj4 = CustomRotationProfiles.builtInsImpl(((RotationEditorScreen)obj).customRotationProfiles1);
        float f2 = calcScalar37(obj, obj2, "ВСТРОЕННЫЕ", obj4, obj3, 176.0F, 184.0F, 218.0F, f);
        Object obj5 = CustomRotationProfiles.userProfilesImpl(((RotationEditorScreen)obj).customRotationProfiles1);
        float f3 = f2 + 8.0F;
        float f4 = calcScalar37(obj, obj2, "МОИ", obj5, obj3, 176.0F, f3, 218.0F, f);
        float f5 = f4 + 4.0F;
        float f6 = ((RotationEditorScreen)obj).hover("rc.new", 176.0F, f5, 218.0F, 36.0F, f);
        GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
        float f7 = f4 + 4.0F;
        float f8 = 0.05F * f6;
        int i = tint(0.03F + f8);
        guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, 176.0F, f7, 218.0F, 36.0F, 9.0F, i);
        GuiShapeRenderer guiShapeRenderer2 = guiShapeRenderer16;
        float f9 = f4 + 4.0F;
        int i2 = tint(0.14F);
        guiShapeRenderer2.outline((GuiGraphicsExtractor)obj2, 176.0F, f9, 218.0F, 36.0F, 9.0F, i2, 1.0F);
        float f10 = 188.0F;
        float f11 = f4 + 16.0F;
        int i3 = MenuTheme.sub();
        UiDrawing.icon((GuiGraphicsExtractor)obj2, "plus", f10, f11, 12.0F, i3);
        FontRenderer.Face face = UiDrawing.face15;
        float f12 = 208.0F;
        float f13 = f4 + 22.0F;
        int i4 = MenuTheme.sub();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, "Новый пресет", f12, f13, 12.5F, i4);
        float f14 = f4 + 4.0F;
        Runnable task = resolveRunnable135((RotationEditorScreen)obj);
        ((RotationEditorScreen)obj).clickable(176.0F, f14, 218.0F, 36.0F, task, (Runnable)null);
    }

    public static void execStep624(Object obj, float f, float f2) {
        if (((RotationEditorScreen)obj).state132 != null) {
            Object obj2 = resolveObject502(obj);
            int i = ((RotationEditorScreen)obj).count296;
            Object obj3 = CustomRotationProfile.pointsForImpl(obj2, i);
            Object obj4 = ((RotationEditorScreen)obj).state132;
            if (((List)obj3).contains(obj4)) {
                if (((RotationEditorScreen)obj).count296 != 1) {
                    Object obj5 = ((RotationEditorScreen)obj).state132;
                    float f3 = calcScalar40(obj);
                    float f4 = (f - f3) / 138.0F;
                    float f5 = -0.5F;
                    float u = calcScalar122(f4, f5, 0.5F);
                    ((CustomRotationProfile.AimPoint)obj5).u = u;
                }

                Object obj6 = ((RotationEditorScreen)obj).state132;
                float f6 = calcScalar51(obj);
                float f7 = (((RotationEditorScreen)obj).ratio630 / 2.0F + 0.0625F) * 230.0F;
                float f8 = f6 + f7 - f2;
                float f9 = ((RotationEditorScreen)obj).ratio630 * 230.0F;
                float v = calcScalar122(f8 / f9, 0.0F, 1.0F);
                ((CustomRotationProfile.AimPoint)obj6).v = v;
            }
        }
    }

    public static Object resolveObject502(Object obj) {
        Object obj2 = obj;
        Object presetResult = presetImpl(obj);
        if (((CustomRotationProfile)presetResult).builtIn) {
            Object obj3 = resolveObject560(obj, presetResult);
            Object obj4 = ((RotationEditorScreen)obj).state132;
            int i;
            if (obj4 == null) {
                i = -1;
            } else {
                Object obj5 = ((RotationEditorScreen)obj).state132;
                i = ((List)obj3).indexOf(obj5);
            }

            Object obj6 = ((RotationEditorScreen)obj).state133;
            int i2;
            if (obj6 == null) {
                i2 = -1;
            } else {
                List curve = ((CustomRotationProfile)presetResult).curve;
                Object obj7 = ((RotationEditorScreen)obj).state133;
                i2 = curve.indexOf(obj7);
            }

            CustomRotationProfiles obj8 = ((RotationEditorScreen)obj).customRotationProfiles1;
            String str = ((((CustomRotationProfile)presetResult).name) + " (копия)");
            presetResult = CustomRotationProfiles.duplicateImpl(obj8, presetResult, str);
            CustomRotationProfiles.selectImpl(((RotationEditorScreen)obj).customRotationProfiles1, presetResult);
            MenuTextField menuTextField = ((RotationEditorScreen)obj).menuTextField10;
            String name = ((CustomRotationProfile)presetResult).name;
            menuTextField.setQuiet(name);
            if (i >= 0) {
                Object obj9 = ((List)resolveObject560(obj, presetResult)).get(i);
                CustomRotationProfile.AimPoint aimPoint = (CustomRotationProfile.AimPoint)obj9;
                ((RotationEditorScreen)obj).state132 = aimPoint;
            }

            if (i2 >= 0) {
                Object obj10 = ((CustomRotationProfile)presetResult).curve.get(i2);
                CustomRotationProfile.Key key = (CustomRotationProfile.Key)obj10;
                ((RotationEditorScreen)obj).state133 = key;
            }

            String name2 = ((CustomRotationProfile)presetResult).name;
            String str2 = ("Создана копия «" + name2 + "»");
            execStep360(obj, str2);
        }

        if (evalCheck284(obj, presetResult)) {
            int obj11 = ((RotationEditorScreen)obj).count296;
            Object obj12 = CustomRotationProfile.pointsForImpl(presetResult, obj11);
            Object obj13 = ((RotationEditorScreen)obj).state132;
            int i3;
            if (obj13 == null) {
                i3 = -1;
            } else {
                List points = ((CustomRotationProfile)presetResult).points;
                Object obj14 = ((RotationEditorScreen)obj).state132;
                i3 = points.indexOf(obj14);
            }

            for (Object obj15 : ((CustomRotationProfile)presetResult).points) {
                CustomRotationProfile.AimPoint obj16 = (CustomRotationProfile.AimPoint)obj15;
                Object copyResult = CustomRotationProfile.AimPoint.copyImpl(obj16);
                ((List)obj12).add(copyResult);
                Object obj17 = ((RotationEditorScreen)obj2).table43.get(obj16);
                float[] floats = (float[])obj17;
                if (floats != null) {
                    Map obj18 = ((RotationEditorScreen)obj2).table43;
                    float[] floats2 = (float[])floats.clone();
                    obj18.put(copyResult, floats2);
                }
            }

            if (i3 >= 0) {
                Object obj19 = ((List)obj12).get(i3);
                CustomRotationProfile.AimPoint aimPoint2 = (CustomRotationProfile.AimPoint)obj19;
                ((RotationEditorScreen)obj2).state132 = aimPoint2;
            }
        }

        return presetResult;
    }

    public static boolean evalCheck284(Object obj, Object obj2) {
        if (((RotationEditorScreen)obj).count296 == 0) {
            return false;
        }

        int obj3 = ((RotationEditorScreen)obj).count296;
        return ((List)CustomRotationProfile.pointsForImpl(obj2, obj3)).isEmpty();
    }

    public static Object resolveObject560(Object obj, Object obj2) {
        int obj3 = ((RotationEditorScreen)obj).count296;
        return CustomRotationProfile.effectivePointsImpl(obj2, obj3);
    }

    public static void execStep763(Object obj, Object obj2, Object obj3, float f) {
        Object obj4 = obj;
        Object obj5 = obj2;
        float f2 = f;
        float f3 = ((RotationEditorScreen)obj).hover("rc.back", 184.0F, 109.0F, 38.0F, 38.0F, f);
        GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
        int i = UiDrawing.computeIndex18();
        int i2 = tint(0.14F);
        float f4 = 0.5F * f3;
        int i3 = UiDrawing.mix(i, i2, f4);
        guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, 184.0F, 109.0F, 38.0F, 38.0F, 10.0F, i3);
        GuiShapeRenderer guiShapeRenderer2 = guiShapeRenderer16;
        int i4 = UiDrawing.line();
        guiShapeRenderer2.outline((GuiGraphicsExtractor)obj2, 184.0F, 109.0F, 38.0F, 38.0F, 10.0F, i4, 1.0F);
        float f5 = 195.0F;
        float f6 = f3 * 1.5F;
        float f7 = f5 - f6;
        float f8 = 120.0F;
        int i5 = UiDrawing.computeIndex47();
        UiDrawing.icon((GuiGraphicsExtractor)obj2, "back", f7, f8, 16.0F, i5);
        Runnable task = resolveRunnable232((RotationEditorScreen)obj);
        ((RotationEditorScreen)obj).clickable(184.0F, 109.0F, 38.0F, 38.0F, task, (Runnable)null);
        FontRenderer.Face face = UiDrawing.face16;
        int i6 = UiDrawing.computeIndex47();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, "Конструктор ротаций", 236.0F, 120.0F, 20.0F, i6);
        FontRenderer.Face face2 = UiDrawing.face15;
        String name = ((CustomRotationProfile)obj3).name;
        String str = ("Пресет «" + name + "»");
        int i7 = MenuTheme.sub();
        float f9 = UiDrawing.measure11((GuiGraphicsExtractor)obj2, "rc.sub", face2, str, 236.0F, 142.0F, 12.0F, i7);
        boolean flag = ((CustomRotationProfile)obj3).builtIn;
        String str2;
        if (flag) {
            str2 = "встроенный · правка создаст копию";
        } else {
            str2 = "свой · сохраняется сам";
        }

        float obj6 = 236.0F + f9 + 8.0F;
        boolean flag2 = ((CustomRotationProfile)obj3).builtIn;
        int i8;
        if (flag2) {
            i8 = -674492;
        } else {
            i8 = -11870592;
        }

        wchip((GuiGraphicsExtractor)obj2, str2, obj6, 142.0F, i8);
        float f10 = 1736.0F;
        boolean flag3 = ((CustomRotationProfile)obj3).builtIn;
        boolean flag4 = !flag3;
        String[] strings = new String[]{"Удалить", "Дублировать", "Экспорт", "Импорт"};
        int i9 = 0;

        while (true) {
            int length = Array.getLength(strings);
            if (i9 >= length) {
                String obj10;
                float f13;
                label58: {
                    obj10 = "rc.status";
                    if (!((RotationEditorScreen)obj4).label261.isEmpty()) {
                        long obj11 = System.nanoTime();
                        long l = ((RotationEditorScreen)obj4).stamp101;
                        if (Long.compare(obj11 - l, 2500000000L) < 0) {
                            f13 = 1.0F;
                            break label58;
                        }
                    }

                    f13 = 0.0F;
                }

                float obj12 = ((RotationEditorScreen)obj4).animate(obj10, f13, f2, 10.0F);
                int i10 = obj12 != 0.01F ? (!Float.isNaN(obj12) && !Float.isNaN(0.01F) ? Float.compare(obj12, 0.01F) : -1) : 0;
                if (i10 > 0) {
                    float obj13 = guiShapeRenderer16.opacity();
                    GuiShapeRenderer guiShapeRenderer3 = guiShapeRenderer16;
                    float f14 = obj13 * obj12;
                    guiShapeRenderer3.draw41(f14);
                    FontRenderer.Face face3 = UiDrawing.face15;
                    String str4 = ((RotationEditorScreen)obj4).label261;
                    float f15 = f10 - 6.0F;
                    int i11 = MenuTheme.sub();
                    UiDrawing.measure10((GuiGraphicsExtractor)obj5, face3, str4, f15, 128.0F, 12.0F, i11);
                    guiShapeRenderer16.draw41(obj13);
                }

                return;
            }

            if (i9 != 0 || flag4) {
                Object obj7 = strings[i9];
                float f11 = wbuttonWidth((String)null, (String)obj7);
                float f12 = f10 - f11;
                String str3 = ("rc.top" + i9);
                Object obj8 = strings[i9];
                byte b;
                if (i9 == 0) {
                    b = 2;
                } else {
                    b = 0;
                }

                Runnable obj9 = resolveRunnable230((RotationEditorScreen)obj4, i9);
                ((RotationEditorScreen)obj4)
                    .wbutton((GuiGraphicsExtractor)obj5, str3, f12, 111.0F, 0.0F, 34.0F, (String)null, (String)obj8, b, true, f2, obj9);
                f10 = f12 - 8.0F;
            }

            i9++;
        }

    }

    public static void execStep801(Object obj, Object obj2) {
        Object obj3 = ((RotationEditorScreen)obj).table43.remove(obj2);
        float[] floats = (float[])obj3;
        if (floats != null) {
            List obj4 = ((RotationEditorScreen)obj).entries51;
            float[] floats2 = new float[3];
            float f = floats[0];
            floats2[0] = f;
            float f2 = floats[1];
            floats2[1] = f2;
            float f3 = floats[2];
            floats2[2] = f3;
            obj4.add(floats2);
        }
    }

    public static float calcScalar122(float f, float f2, float f3) {
        float obj = Math.min(f3, f);
        return Math.max(f2, obj);
    }

    public static void execStep846(Object obj) {
        Object presetResult = presetImpl(obj);
        if (!((CustomRotationProfile)presetResult).builtIn) {
            CustomRotationProfiles.saveImpl(((RotationEditorScreen)obj).customRotationProfiles1, presetResult);
        }
    }

    public static void execStep856(Object obj, Object obj2, Object obj3, float f) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        float f2 = f;
        GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
        int i = UiDrawing.computeIndex18();
        guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, 426.0F, 760.0F, 700.0F, 212.0F, 14.0F, i);
        GuiShapeRenderer guiShapeRenderer2 = guiShapeRenderer16;
        int i2 = UiDrawing.line();
        guiShapeRenderer2.outline((GuiGraphicsExtractor)obj2, 426.0F, 760.0F, 700.0F, 212.0F, 14.0F, i2, 1.0F);
        FontRenderer.Face face = UiDrawing.face16;
        int i3 = UiDrawing.computeIndex47();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, "Кривая наведения", 442.0F, 780.0F, 13.0F, i3);
        FontRenderer.Face face2 = UiDrawing.face15;
        int i4 = MenuTheme.mute();
        UiDrawing.text(
            (GuiGraphicsExtractor)obj2, face2, "угол до точки по тикам · ЛКМ — точка, ПКМ — убрать, тяни красную линию — удар", 442.0F, 798.0F, 11.0F, i4
        );
        int i5 = 40;

        while (true) {
            float obj7 = i5;
            float f3 = -10.0F;
            int i6 = obj7 != f3 ? (!Float.isNaN(obj7) && !Float.isNaN(f3) ? Float.compare(obj7, f3) : -1) : 0;
            if (i6 < 0) {
                int obj10 = 0;

                while (true) {
                    float obj11 = obj10;
                    int i8 = obj11 != 12.0F ? (!Float.isNaN(obj11) && !Float.isNaN(12.0F) ? Float.compare(obj11, 12.0F) : 1) : 0;
                    if (i8 > 0) {
                        if (Float.isNaN(((RotationEditorScreen)obj).ratio634)) {
                            float hitT = ((CustomRotationProfile)obj3).hitT;
                            ((RotationEditorScreen)obj).ratio634 = hitT;
                        }

                        float obj13 = ((RotationEditorScreen)obj).ratio634;
                        float hitT2 = ((CustomRotationProfile)obj3).hitT;
                        float f6 = ((RotationEditorScreen)obj).ratio634;
                        float f7 = hitT2 - f6;
                        float f8 = (float)Math.exp(-f * 16.0F);
                        float f9 = 1.0F - f8;
                        float f10 = f7 * f9;
                        float f11 = obj13 + f10;
                        ((RotationEditorScreen)obj).ratio634 = f11;
                        float f12 = calcScalar89(((RotationEditorScreen)obj).ratio634);
                        GuiShapeRenderer guiShapeRenderer4 = guiShapeRenderer16;
                        float f13 = 1104.0F - f12;
                        int i10 = MenuTheme.computeIndex11(-495247, 0.04F);
                        guiShapeRenderer4.render191((GuiGraphicsExtractor)obj5, f12, 824.0F, f13, 112.0F, 0.0F, i10);
                        Object obj14 = resolveObject584(obj, obj3, f);
                        float f14 = Float.intBitsToFloat(2143289344);
                        float f15 = 0.0F;
                        float f16 = 0.0F;

                        while (true) {
                            int obj15 = f16 != 12.0001F ? (!Float.isNaN(f16) && !Float.isNaN(12.0001F) ? Float.compare(f16, 12.0001F) : 1) : 0;
                            if (obj15 > 0) {
                                GuiShapeRenderer obj21 = guiShapeRenderer16;
                                float f33 = f12 - 0.5F;
                                int i16 = MenuTheme.computeIndex11(-495247, 0.75F);
                                obj21.render191((GuiGraphicsExtractor)obj5, f33, 818.0F, 1.0F, 118.0F, 0.0F, i16);
                                float f34 = UiDrawing.width(UiDrawing.face18, "удар", 10.0F) + 12.0F;
                                GuiShapeRenderer guiShapeRenderer6 = guiShapeRenderer16;
                                float f35 = f12 + 4.0F;
                                int i17 = MenuTheme.computeIndex11(-495247, 0.2F);
                                guiShapeRenderer6.render191((GuiGraphicsExtractor)obj5, f35, 818.0F, f34, 18.0F, 5.0F, i17);
                                FontRenderer.Face face4 = UiDrawing.face18;
                                float f36 = f12 + 10.0F;
                                UiDrawing.text((GuiGraphicsExtractor)obj5, face4, "удар", f36, 827.0F, 10.0F, -495247);

                                for (Object obj22 : ((CustomRotationProfile)obj3).curve) {
                                    CustomRotationProfile.Key obj23 = (CustomRotationProfile.Key)obj22;
                                    Object obj24 = ((RotationEditorScreen)obj4).table44.get(obj23);
                                    float[] floats = (float[])obj24;
                                    float f37;
                                    if (floats == null) {
                                        f37 = obj23.t;
                                    } else {
                                        f37 = floats[0];
                                    }

                                    float obj25 = calcScalar89(f37);
                                    float f38;
                                    if (floats == null) {
                                        f38 = obj23.value;
                                    } else {
                                        f38 = floats[1];
                                    }

                                    float obj26 = calcScalar62(f38);
                                    Object obj27 = ((RotationEditorScreen)obj4).state133;
                                    boolean flag = obj23 == obj27;
                                    float f39;
                                    if (flag) {
                                        f39 = 1.0F;
                                    } else {
                                        f39 = 0.0F;
                                    }

                                    int obj28 = System.identityHashCode(obj23);
                                    String str3 = ("rc.k." + obj28);
                                    float f40 = obj25 - 8.0F;
                                    float f41 = obj26 - 8.0F;
                                    float f42 = ((RotationEditorScreen)obj4).hover(str3, f40, f41, 16.0F, 16.0F, f2);
                                    float f43 = Math.max(f39, f42);
                                    float f44 = 3.0F * f43;
                                    float f45 = 9.0F + f44;
                                    GuiShapeRenderer guiShapeRenderer7 = guiShapeRenderer16;
                                    float f46 = f45 / 2.0F;
                                    float f47 = obj25 - f46 - 2.0F;
                                    float f48 = f45 / 2.0F;
                                    float f49 = obj26 - f48 - 2.0F;
                                    float f50 = f45 + 4.0F;
                                    float f51 = f45 + 4.0F;
                                    float f52 = f45 / 2.0F + 2.0F;
                                    int i18 = UiDrawing.computeIndex50();
                                    int i19 = 0xFF000000 | i18;
                                    guiShapeRenderer7.render191((GuiGraphicsExtractor)obj5, f47, f49, f50, f51, f52, i19);
                                    float f53 = obj23.value;
                                    float f54 = -0.5F;
                                    int i20 = f53 != f54 ? (!Float.isNaN(f53) && !Float.isNaN(f54) ? Float.compare(f53, f54) : 1) : 0;
                                    int i21;
                                    if (i20 < 0) {
                                        i21 = -674492;
                                    } else {
                                        float t = obj23.t;
                                        float hitT3 = ((CustomRotationProfile)obj6).hitT;
                                        int i22 = t != hitT3 ? (!Float.isNaN(t) && !Float.isNaN(hitT3) ? Float.compare(t, hitT3) : -1) : 0;
                                        if (i22 > 0) {
                                            i21 = MenuTheme.sub();
                                        } else {
                                            i21 = UiDrawing.computeIndex47();
                                        }
                                    }

                                    GuiShapeRenderer obj29 = guiShapeRenderer16;
                                    float f55 = f45 / 2.0F;
                                    float f56 = obj25 - f55;
                                    float f57 = f45 / 2.0F;
                                    float f58 = obj26 - f57;
                                    float f59 = f45 / 2.0F;
                                    if (flag) {
                                        i21 = UiDrawing.accent();
                                    }

                                    obj29.render191((GuiGraphicsExtractor)obj5, f56, f58, f45, f45, f59, i21);
                                    int i23 = f43 != 0.5F ? (!Float.isNaN(f43) && !Float.isNaN(0.5F) ? Float.compare(f43, 0.5F) : -1) : 0;
                                    if (i23 > 0) {
                                        Locale root = Locale.ROOT;
                                        Object[] args = new Object[2];
                                        Float t2 = obj23.t;
                                        args[0] = t2;
                                        Float f60 = obj23.value;
                                        args[1] = f60;
                                        String str4 = String.format(root, "%.1f т · %.1f°", args);
                                        float f61 = UiDrawing.width(UiDrawing.face18, str4, 10.0F) + 12.0F;
                                        float f62 = guiShapeRenderer16.opacity();
                                        GuiShapeRenderer guiShapeRenderer8 = guiShapeRenderer16;
                                        float f63 = f43 - 0.5F;
                                        float f64 = f62 * f63 * 2.0F;
                                        guiShapeRenderer8.draw41(f64);
                                        GuiShapeRenderer guiShapeRenderer9 = guiShapeRenderer16;
                                        float f65 = f61 / 2.0F;
                                        float f66 = obj25 - f65;
                                        float f67 = obj26 - 30.0F;
                                        int i24 = MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.95F);
                                        guiShapeRenderer9.render191((GuiGraphicsExtractor)obj5, f66, f67, f61, 18.0F, 5.0F, i24);
                                        FontRenderer.Face face5 = UiDrawing.face18;
                                        float f68 = obj26 - 21.0F;
                                        int i25 = UiDrawing.computeIndex47();
                                        UiDrawing.measure8((GuiGraphicsExtractor)obj5, face5, str4, obj25, f68, 10.0F, i25);
                                        guiShapeRenderer16.draw41(f62);
                                    }
                                }

                                Runnable obj30 = resolveRunnable126((RotationEditorScreen)obj4);
                                Runnable task = resolveRunnable95((RotationEditorScreen)obj4);
                                ((RotationEditorScreen)obj4).clickable(464.0F, 814.0F, 650.0F, 132.0F, obj30, task);
                                return;
                            }

                            label178: {
                                float obj16 = calcScalar89(f16);
                                float f17 = calcScalar62(CustomRotationProfile.valueOf((List<CustomRotationProfile.Key>)obj14, f16));
                                if (!Float.isNaN(f14)) {
                                    float obj17 = obj16 - f14;
                                    float f18 = f17 - f15;
                                    float f19 = obj17 * obj17;
                                    float f20 = f18 * f18;
                                    float f21 = (float)Math.sqrt(f19 + f20);
                                    int i11 = f21 != 0.7F ? (!Float.isNaN(f21) && !Float.isNaN(0.7F) ? Float.compare(f21, 0.7F) : 1) : 0;
                                    if (i11 < 0) {
                                        break label178;
                                    }

                                    int obj18 = (int)(f21 / 0.7F);

                                    for (int i12 = 1; i12 <= obj18; i12++) {
                                        float obj19 = i12;
                                        float f22 = obj18;
                                        float f23 = obj19 / f22;
                                        float f24 = obj17 * f23;
                                        float f25 = f14 + f24;
                                        float f26 = f18 * f23;
                                        float f27 = f15 + f26;
                                        GuiShapeRenderer guiShapeRenderer5 = guiShapeRenderer16;
                                        float f28 = f25 - 1.3F;
                                        float f29 = f27 - 1.3F;
                                        float f30 = ((RotationEditorScreen)obj4).ratio634;
                                        int i13 = f16 != f30 ? (!Float.isNaN(f16) && !Float.isNaN(f30) ? Float.compare(f16, f30) : 1) : 0;
                                        int i14;
                                        if (i13 <= 0) {
                                            i14 = UiDrawing.computeIndex47();
                                        } else {
                                            i14 = MenuTheme.computeIndex11(UiDrawing.computeIndex47(), 0.55F);
                                        }

                                        guiShapeRenderer5.render191((GuiGraphicsExtractor)obj5, f28, f29, 2.6F, 2.6F, 1.3F, i14);
                                    }
                                } else {
                                    GuiShapeRenderer obj20 = guiShapeRenderer16;
                                    float f31 = obj16 - 1.3F;
                                    float f32 = f17 - 1.3F;
                                    int i15 = UiDrawing.computeIndex47();
                                    obj20.render191((GuiGraphicsExtractor)obj5, f31, f32, 2.6F, 2.6F, 1.3F, i15);
                                }

                                f14 = obj16;
                                f15 = f17;
                            }

                            f16 += 0.0075F;
                        }
                    }

                    FontRenderer.Face obj12 = UiDrawing.face18;
                    String str2 = String.valueOf(obj10);
                    float f5 = calcScalar89(obj10);
                    int i9 = MenuTheme.mute();
                    UiDrawing.measure8((GuiGraphicsExtractor)obj5, obj12, str2, f5, 948.0F, 9.5F, i9);
                    obj10 += 2;
                }
            }

            float obj8 = calcScalar62(i5);
            GuiShapeRenderer guiShapeRenderer3 = guiShapeRenderer16;
            float f4;
            if (i5 == 0) {
                f4 = 0.14F;
            } else {
                f4 = 0.05F;
            }

            int obj9 = tint(f4);
            guiShapeRenderer3.render191((GuiGraphicsExtractor)obj5, 474.0F, obj8, 630.0F, 1.0F, 0.0F, obj9);
            FontRenderer.Face face3 = UiDrawing.face18;
            String str = (i5 + "°");
            int i7 = MenuTheme.mute();
            UiDrawing.measure10((GuiGraphicsExtractor)obj5, face3, str, 466.0F, obj8, 9.5F, i7);
            i5 -= 10;
        }
    }

    public static float calcScalar137(Object obj, Object obj2) {
        float obj3 = calcScalar51(obj);
        float f = ((RotationEditorScreen)obj).ratio630 / 2.0F + 0.0625F;
        float v = ((CustomRotationProfile.AimPoint)obj2).v;
        float f2 = ((RotationEditorScreen)obj).ratio630;
        float f3 = v * f2;
        float f4 = (f - f3) * 230.0F;
        return obj3 + f4;
    }

    public static float calcScalar17(Object obj, Object obj2, Object obj3, float f, float f2, float f3, float f4) {
        Object obj4 = resolveObject560(obj, obj3);
        boolean flag = evalCheck284(obj, obj3);
        Object obj5 = ((RotationEditorScreen)obj).state132;
        int i;
        if (obj5 == null) {
            i = 0;
        } else {
            Object obj6 = ((RotationEditorScreen)obj).state132;
            i = ((List)obj4).indexOf(obj6) + 1;
        }

        GuiShapeRenderer obj7 = guiShapeRenderer16;
        float f5 = f + 2.0F;
        float f6 = f2 + 2.0F;
        int i2 = UiDrawing.accent();
        obj7.dot((GuiGraphicsExtractor)obj2, f5, f6, 10.0F, i2);
        Object obj8 = ((RotationEditorScreen)obj).state132;
        String str;
        if (obj8 == null) {
            str = "Точка";
        } else {
            Object obj9 = resolveObject179(((CustomRotationProfile.AimPoint)((RotationEditorScreen)obj).state132).v);
            String[] strings = labelArray36;
            int i3 = ((RotationEditorScreen)obj).count296;
            Object obj10 = strings[i3];
            Locale root = Locale.ROOT;
            String str2 = ((String)obj10).toLowerCase(root);
            str = ("Точка " + i + " · " + obj9 + " · " + str2);
        }

        FontRenderer.Face obj11 = UiDrawing.face16;
        float f7 = f + 20.0F;
        float f8 = f2 + 7.0F;
        int i4 = UiDrawing.computeIndex47();
        UiDrawing.measure11((GuiGraphicsExtractor)obj2, "rc.ptitle", obj11, str, f7, f8, 15.0F, i4);
        float f9 = f2 + 24.0F;
        float f10 = 150.0F;
        GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
        int i5 = UiDrawing.computeIndex18();
        guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, f, f9, f3, f10, 12.0F, i5);
        GuiShapeRenderer guiShapeRenderer2 = guiShapeRenderer16;
        int i6 = UiDrawing.line();
        guiShapeRenderer2.outline((GuiGraphicsExtractor)obj2, f, f9, f3, f10, 12.0F, i6, 1.0F);
        if (((RotationEditorScreen)obj).state132 == null) {
            return f9 + f10;
        }

        float obj12 = guiShapeRenderer16.opacity();
        if (flag) {
            GuiShapeRenderer obj13 = guiShapeRenderer16;
            float f11 = obj12 * 0.5F;
            obj13.draw41(f11);
        }

        float obj14 = f + f3 - 16.0F - 70.0F - 14.0F - 180.0F;
        float f12 = 25.0F;
        float f13 = f9 + f12;
        FontRenderer.Face face = UiDrawing.face15;
        float f14 = f + 16.0F;
        float f15 = f13 - 7.0F;
        int i7 = UiDrawing.computeIndex47();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, "Вес", f14, f15, 13.0F, i7);
        FontRenderer.Face face2 = UiDrawing.face15;
        int i8 = ((List)obj4).size();
        String str3 = ("Как часто выбирается среди " + i8);
        float f16 = f + 16.0F;
        float f17 = f13 + 9.0F;
        int i9 = MenuTheme.mute();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face2, str3, f16, f17, 11.5F, i9);
        float weight = ((CustomRotationProfile.AimPoint)((RotationEditorScreen)obj).state132).weight;
        Object obj15 = ((RotationEditorScreen)obj).state132;
        String str4 = ((Math.round(CustomRotationProfile.AimPoint.normalizedWeightImpl(obj4, obj15) * 100.0F)) + "%");
        RotationEditorScreen.Drag weight2 = RotationEditorScreen.Drag.WEIGHT;
        execStep146(obj, obj2, "rc.w", obj14, f13, 180.0F, weight, str4, 70.0F, weight2, null, f4);
        GuiShapeRenderer guiShapeRenderer3 = guiShapeRenderer16;
        float f18 = f + 1.0F;
        float f19 = f9 + 50.0F;
        float f20 = f3 - 2.0F;
        int i10 = UiDrawing.line();
        guiShapeRenderer3.render191((GuiGraphicsExtractor)obj2, f18, f19, f20, 1.0F, 0.0F, i10);
        float f21 = 75.0F;
        float f22 = f9 + f21;
        FontRenderer.Face face3 = UiDrawing.face15;
        float f23 = f + 16.0F;
        float f24 = f22 - 7.0F;
        int i11 = UiDrawing.computeIndex47();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face3, "Разброс", f23, f24, 13.0F, i11);
        FontRenderer.Face face4 = UiDrawing.face15;
        float f25 = f + 16.0F;
        float f26 = f22 + 9.0F;
        int i12 = MenuTheme.mute();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face4, "Случайный сдвиг внутри круга", f25, f26, 11.5F, i12);
        float f27 = ((CustomRotationProfile.AimPoint)((RotationEditorScreen)obj).state132).spread / 0.3F;
        Locale root2 = Locale.ROOT;
        Object[] args = new Object[1];
        Float spread = ((CustomRotationProfile.AimPoint)((RotationEditorScreen)obj).state132).spread;
        args[0] = spread;
        String str5 = String.format(root2, "%.2f бл", args);
        RotationEditorScreen.Drag spread2 = RotationEditorScreen.Drag.SPREAD;
        execStep146(obj, obj2, "rc.s", obj14, f22, 180.0F, f27, str5, 70.0F, spread2, null, f4);
        GuiShapeRenderer guiShapeRenderer4 = guiShapeRenderer16;
        float f28 = f + 1.0F;
        float f29 = 100.0F;
        float f30 = f9 + f29;
        float f31 = f3 - 2.0F;
        int i13 = UiDrawing.line();
        guiShapeRenderer4.render191((GuiGraphicsExtractor)obj2, f28, f30, f31, 1.0F, 0.0F, i13);
        float f32 = 125.0F;
        float f33 = f9 + f32;
        FontRenderer.Face face5 = UiDrawing.face15;
        float f34 = f + 16.0F;
        float f35 = f33 - 7.0F;
        int i14 = UiDrawing.computeIndex47();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face5, "Смотреть сюда после удара", f34, f35, 13.0F, i14);
        FontRenderer.Face face6 = UiDrawing.face15;
        float f36 = f + 16.0F;
        float f37 = f33 + 9.0F;
        int i15 = MenuTheme.mute();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face6, "Иначе после удара выбирается новая точка", f36, f37, 11.5F, i15);
        boolean holdAfterHit = ((CustomRotationProfile.AimPoint)((RotationEditorScreen)obj).state132).holdAfterHit;
        float f38;
        if (holdAfterHit) {
            f38 = 1.0F;
        } else {
            f38 = 0.0F;
        }

        float obj16 = ((RotationEditorScreen)obj).animate("rc.hold", f38, f4, 14.0F);
        float f39 = f + f3 - 54.0F;
        float f40 = f33 - 10.0F;
        float f41 = ((RotationEditorScreen)obj).hover("rc.holdh", f39, f40, 38.0F, 20.0F, f4);
        float f42 = f + f3 - 54.0F;
        float f43 = f33 - 10.0F;
        UiDrawing.toggle((GuiGraphicsExtractor)obj2, f42, f43, 38.0F, 20.0F, obj16, f41);
        float f44 = 100.0F;
        float f45 = f9 + f44;
        Runnable task = resolveRunnable37((RotationEditorScreen)obj);
        ((RotationEditorScreen)obj).clickable(f, f45, f3, 50.0F, task, (Runnable)null);
        guiShapeRenderer16.draw41(obj12);
        return f9 + f10;
    }

    public static Object resolveObject179(float f) {
        int obj = f != 0.78F ? (!Float.isNaN(f) && !Float.isNaN(0.78F) ? Float.compare(f, 0.78F) : -1) : 0;
        String str;
        if (obj >= 0) {
            str = "Голова";
        } else {
            int obj2 = f != 0.55F ? (!Float.isNaN(f) && !Float.isNaN(0.55F) ? Float.compare(f, 0.55F) : -1) : 0;
            if (obj2 >= 0) {
                str = "Грудь";
            } else {
                int obj3 = f != 0.4F ? (!Float.isNaN(f) && !Float.isNaN(0.4F) ? Float.compare(f, 0.4F) : -1) : 0;
                if (obj3 >= 0) {
                    str = "Пояс";
                } else {
                    int obj4 = f != 0.15F ? (!Float.isNaN(f) && !Float.isNaN(0.15F) ? Float.compare(f, 0.15F) : -1) : 0;
                    if (obj4 >= 0) {
                        str = "Ноги";
                    } else {
                        str = "Ступни";
                    }
                }
            }
        }

        return str;
    }

    public static float calcScalar37(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, float f, float f2, float f3, float f4) {
        Object obj6 = obj;
        Object obj7 = obj2;
        Object obj8 = obj5;
        float f5 = f;
        float f6 = f3;
        float f7 = f4;
        FontRenderer.Face face = UiDrawing.face18;
        float f8 = f + 10.0F;
        float f9 = f2 + 8.0F;
        int i = MenuTheme.mute();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, (String)obj3, f8, f9, 10.0F, i);
        float f10 = f2 + 22.0F;

        for (Object obj9 : (List)obj4) {
            CustomRotationProfile obj10 = (CustomRotationProfile)obj9;
            int i2 = f10 != 930.0F ? (!Float.isNaN(f10) && !Float.isNaN(930.0F) ? Float.compare(f10, 930.0F) : -1) : 0;
            if (i2 > 0) {
                break;
            }

            boolean obj11 = obj10 == obj8;
            int i3 = System.identityHashCode(obj10);
            String str = ("rc.p." + i3);
            float f11 = ((RotationEditorScreen)obj6).hover(str, f5, f10, f6, 44.0F, f7);
            int i4 = System.identityHashCode(obj10);
            String str2 = ("rc.pill." + i4);
            float f12;
            if (obj11) {
                f12 = 1.0F;
            } else {
                f12 = 0.0F;
            }

            float obj12 = ((RotationEditorScreen)obj6).animate(str2, f12, f7, 14.0F);
            int i5 = obj12 != 0.01F ? (!Float.isNaN(obj12) && !Float.isNaN(0.01F) ? Float.compare(obj12, 0.01F) : -1) : 0;
            if (i5 > 0) {
                GuiShapeRenderer obj13 = guiShapeRenderer16;
                int i6 = MenuTheme.computeIndex11(UiDrawing.accent(), obj12);
                obj13.render191((GuiGraphicsExtractor)obj7, f5, f10, f6, 44.0F, 9.0F, i6);
            } else {
                int obj14 = f11 != 0.01F ? (!Float.isNaN(f11) && !Float.isNaN(0.01F) ? Float.compare(f11, 0.01F) : -1) : 0;
                if (obj14 > 0) {
                    GuiShapeRenderer obj15 = guiShapeRenderer16;
                    int i7 = tint(0.05F * f11);
                    obj15.render191((GuiGraphicsExtractor)obj7, f5, f10, f6, 44.0F, 9.0F, i7);
                }
            }

            int obj16 = UiDrawing.computeIndex47();
            int i8 = UiDrawing.computeIndex36();
            int i9 = UiDrawing.mix(obj16, i8, obj12);
            int i10 = MenuTheme.mute();
            int i11 = UiDrawing.computeIndex36();
            float f13 = obj12 * 0.7F;
            int i12 = UiDrawing.mix(i10, i11, f13);
            GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
            float f14 = f5 + 12.0F;
            float f15 = f10 + 18.0F;
            int i13 = tint(0.3F);
            int i14 = UiDrawing.computeIndex36();
            int i15 = UiDrawing.mix(i13, i14, obj12);
            guiShapeRenderer.dot((GuiGraphicsExtractor)obj7, f14, f15, 7.0F, i15);
            FontRenderer.Face face2 = UiDrawing.face16;
            FontRenderer.Face face3 = UiDrawing.face16;
            String name = obj10.name;
            float f16 = f6 - 40.0F;
            String str3 = UiDrawing.resolveLabel5(face3, name, 13.0F, f16);
            float f17 = f5 + 28.0F;
            float f18 = f10 + 15.0F;
            UiDrawing.text((GuiGraphicsExtractor)obj7, face2, str3, f17, f18, 13.0F, i9);
            int i16 = System.identityHashCode(obj10);
            String str4 = ("rc.sum." + i16);
            FontRenderer.Face face4 = UiDrawing.face15;
            Object obj17 = resolveObject366(obj10);
            float f19 = f5 + 28.0F;
            float f20 = f10 + 31.0F;
            UiDrawing.measure11((GuiGraphicsExtractor)obj7, str4, face4, (String)obj17, f19, f20, 11.0F, i12);
            Runnable task = resolveRunnable223((RotationEditorScreen)obj6, obj10);
            ((RotationEditorScreen)obj6).clickable(f5, f10, f6, 44.0F, task, (Runnable)null);
            f10 += 46.0F;
        }

        return f10;
    }

    public static float calcScalar40(Object obj) {
        return 776.0F;
    }

    public static void execStep341(Object obj, Object obj2, Object obj3, float f, float f2, float f3, float f4, float f5) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        float f6 = f;
        float f7 = f3;
        float f8 = f5;
        FontRenderer.Face face = UiDrawing.face18;
        int i = CustomRotationSettings.count();
        String str = ("НАСТРОЙКИ · " + i);
        float f9 = f + 2.0F;
        float f10 = f2 + 6.0F;
        int i2 = MenuTheme.mute();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, str, f9, f10, 10.0F, i2);
        float f11 = f2 + 18.0F;
        float f12 = f4 - 18.0F;
        ((RotationEditorScreen)obj).ratio632 = f11;
        float f13 = f11 + f12;
        ((RotationEditorScreen)obj).ratio633 = f13;
        float f14 = 0.0F;
        Object obj7 = "";

        for (Object obj8 : CustomRotationSettings.definitions()) {
            CustomRotationSettings.Def obj9 = (CustomRotationSettings.Def)obj8;
            if (!((String)CustomRotationSettings.Def.groupImpl(obj9)).equals(obj7)) {
                obj7 = CustomRotationSettings.Def.groupImpl(obj9);
                f14 += 34.0F;
            }

            f14 += 46.0F;
        }

        ((RotationEditorScreen)obj).scroll3.clamp(f14, f12);
        ((RotationEditorScreen)obj).scroll3.animate(f5);
        GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
        int i3 = UiDrawing.computeIndex18();
        guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, f, f11, f3, f12, 12.0F, i3);
        GuiShapeRenderer guiShapeRenderer2 = guiShapeRenderer16;
        int i4 = UiDrawing.line();
        guiShapeRenderer2.outline((GuiGraphicsExtractor)obj2, f, f11, f3, f12, 12.0F, i4, 1.0F);
        ScreenRectangle screenRectangle = guiShapeRenderer16.resolveScreenRectangle2();
        GuiShapeRenderer guiShapeRenderer3 = guiShapeRenderer16;
        float f15 = f + 1.0F;
        float f16 = f11 + 1.0F;
        float f17 = f3 - 2.0F;
        float f18 = f12 - 2.0F;
        guiShapeRenderer3.render185((GuiGraphicsExtractor)obj2, f15, f16, f17, f18);
        float f19 = ((RotationEditorScreen)obj).scroll3.ratio142;
        float f20 = f11 - f19;
        Object obj10 = "";
        float f21 = ((RotationEditorScreen)obj).ratio144;
        float f22 = ((RotationEditorScreen)obj).ratio145;
        boolean flag = MenuTheme.inside(f21, f22, f, f11, f3, f12);

        for (Object obj11 : CustomRotationSettings.definitions()) {
            CustomRotationSettings.Def obj12 = (CustomRotationSettings.Def)obj11;
            if (!((String)CustomRotationSettings.Def.groupImpl(obj12)).equals(obj10)) {
                obj10 = CustomRotationSettings.Def.groupImpl(obj12);
                float f23 = f20 + 34.0F;
                int i5 = f23 != f11 ? (!Float.isNaN(f23) && !Float.isNaN(f11) ? Float.compare(f23, f11) : -1) : 0;
                if (i5 > 0) {
                    float obj13 = f11 + f12;
                    int i6 = f20 != obj13 ? (!Float.isNaN(f20) && !Float.isNaN(obj13) ? Float.compare(f20, obj13) : 1) : 0;
                    if (i6 < 0) {
                        FontRenderer.Face obj14 = UiDrawing.face18;
                        float f24 = f6 + 16.0F;
                        float f25 = f20 + 21.0F;
                        int i7 = MenuTheme.mute();
                        UiDrawing.text((GuiGraphicsExtractor)obj5, obj14, (String)obj10, f24, f25, 10.0F, i7);
                    }
                }

                f20 += 34.0F;
            }

            float obj15 = f20 + 46.0F;
            int i8 = obj15 != f11 ? (!Float.isNaN(obj15) && !Float.isNaN(f11) ? Float.compare(obj15, f11) : -1) : 0;
            if (i8 > 0) {
                float obj16 = f11 + f12;
                int i9 = f20 != obj16 ? (!Float.isNaN(f20) && !Float.isNaN(obj16) ? Float.compare(f20, obj16) : 1) : 0;
                if (i9 < 0) {
                    execStep334(obj4, obj5, obj6, obj12, f6, f20, f7, flag, f8);
                }
            }

            f20 += 46.0F;
        }

        guiShapeRenderer16.draw40(screenRectangle);
    }

    public static float calcScalar51(Object obj) {
        return 455.0F;
    }

    public static float calcScalar62(float f) {
        float obj = (40.0F - f) / 50.0F * 112.0F;
        return 824.0F + obj;
    }

    public static float calcScalar80(Object obj) {
        float obj2 = calcScalar51(obj);
        float f = ((RotationEditorScreen)obj).ratio630 / 2.0F;
        float f2 = (0.0625F - f) * 230.0F;
        return obj2 + f2;
    }

    public static Object resolveObject428(Object obj, Object obj2) {
        Map obj3 = ((RotationEditorScreen)obj).table43;
        Function func = resolveFunction85((RotationEditorScreen)obj);
        Object obj4 = obj3.computeIfAbsent(obj2, func);
        float[] floats = (float[])obj4;
        float f = (float)Math.exp(-((RotationEditorScreen)obj).ratio631 * 18.0F);
        float f2 = 1.0F - f;
        float f3 = floats[0];
        float f4 = CustomRotationProfile.AimPoint.calcScalar78(obj, obj2);
        float f5 = floats[0];
        float f6 = (f4 - f5) * f2;
        float f7 = f3 + f6;
        floats[0] = f7;
        float f8 = floats[1];
        float f9 = calcScalar137(obj, obj2);
        float f10 = floats[1];
        float f11 = (f9 - f10) * f2;
        float f12 = f8 + f11;
        floats[1] = f12;
        float f13 = floats[2];
        float f14 = floats[2];
        float f15 = 1.0F - f14;
        float f16 = (float)Math.exp(-((RotationEditorScreen)obj).ratio631 * 14.0F);
        float f17 = 1.0F - f16;
        float f18 = f15 * f17;
        float f19 = f13 + f18;
        floats[2] = f19;
        return floats;
    }

    public static float calcScalar89(float f) {
        float obj = f / 12.0F * 630.0F;
        return 474.0F + obj;
    }

    public static float calcScalar98(float f) {
        float obj = (f - 824.0F) / 112.0F * 50.0F;
        return 40.0F - obj;
    }

    public static void execStep727(Object obj, Object obj2, float f) {
        float[] obj3 = ratioArray41;
        int i = ((RotationEditorScreen)obj).count296;
        float f2 = obj3[i];
        float bodyRot = ((RotationEditorScreen)obj).animate("rc.yaw", f2, f, 10.0F);
        if (((RotationEditorScreen)obj).minecraft.player != null) {
            EntityRenderDispatcher entityRenderDispatcher = ((RotationEditorScreen)obj).minecraft.getEntityRenderDispatcher();
            LocalPlayer player = ((RotationEditorScreen)obj).minecraft.player;
            EntityRenderState entityRenderState = entityRenderDispatcher.extractEntity(player, 1.0F);
            boolean flag = entityRenderState instanceof LivingEntityRenderState;
            if (flag) {
                LivingEntityRenderState obj4 = (LivingEntityRenderState)entityRenderState;
                obj4.bodyRot = bodyRot;
                obj4.yRot = 0.0F;
                obj4.xRot = 0.0F;
                float boundingBoxWidth = obj4.boundingBoxWidth;
                float scale = obj4.scale;
                float boundingBoxWidth2 = boundingBoxWidth / scale;
                obj4.boundingBoxWidth = boundingBoxWidth2;
                float boundingBoxHeight = obj4.boundingBoxHeight;
                float scale2 = obj4.scale;
                float boundingBoxHeight2 = boundingBoxHeight / scale2;
                obj4.boundingBoxHeight = boundingBoxHeight2;
                obj4.scale = 1.0F;
            }

            entityRenderState.nameTag = (Component)null;
            float boundingBoxHeight3 = entityRenderState.boundingBoxHeight;
            float f3 = Math.min(2.2F, boundingBoxHeight3);
            float f4 = Math.max(0.6F, f3);
            ((RotationEditorScreen)obj).ratio630 = f4;
            float f5 = calcScalar40(obj);
            float f6 = calcScalar51(obj);
            float f7 = Math.min(700.0F, 566.0F) / 2.0F - 20.0F;
            Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
            float f8 = f5 - f7;
            float f9 = f6 - f7;
            Vector2f vector2f = new Vector2f();
            Vector2f vector2f3 = matrix3x2fStack.transformPosition(f8, f9, vector2f);
            Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)obj2).pose();
            float f10 = f5 + f7;
            float f11 = f6 + f7;
            Vector2f vector2f2 = new Vector2f();
            Vector2f vector2f4 = matrix3x2fStack2.transformPosition(f10, f11, vector2f2);
            double d = ((GuiGraphicsExtractor)obj2).pose().m00();
            double d2 = ((GuiGraphicsExtractor)obj2).pose().m01();
            float f12 = (float)Math.hypot(d, d2);
            float f13 = 230.0F * f12;
            float f14 = entityRenderState.boundingBoxHeight / 2.0F + 0.0625F;
            Vector3f vector3f = new Vector3f(0.0F, f14, 0.0F);
            Quaternionf quaternionf = new Quaternionf();
            float pi = (float) Math.PI;
            Quaternionf quaternionf2 = quaternionf.rotateZ(pi);
            int i2 = Math.round(vector2f3.x);
            int i3 = Math.round(vector2f3.y);
            int i4 = Math.round(vector2f4.x);
            int i5 = Math.round(vector2f4.y);
            ((GuiGraphicsExtractor)obj2).entity(entityRenderState, f13, vector3f, quaternionf2, (Quaternionfc)null, i2, i3, i4, i5);
        } else {
            ((RotationEditorScreen)obj).ratio630 = 1.8F;
            User user = ((RotationEditorScreen)obj).minecraft.getUser();
            UUID profileId = user.getProfileId();
            String name = user.getName();
            PlayerSkin playerSkin = MenuTheme.skin(profileId, name);
            Identifier id = playerSkin.body().texturePath();
            float f15 = calcScalar80(obj);
            float f16 = (calcScalar105(obj) - f15) / 32.0F;
            float f17 = calcScalar40(obj);
            float f18 = 8.0F * f16;
            float f19 = f17 - f18;
            PlayerModelType playerModelType = playerSkin.model();
            PlayerModelType slim = PlayerModelType.SLIM;
            float f20;
            if (playerModelType == slim) {
                f20 = 3.0F;
            } else {
                f20 = 4.0F;
            }

            float obj5 = 4.0F * f16;
            float f21 = f19 + obj5;
            float f22 = 8.0F * f16;
            float f23 = f15 + f22;
            float f24 = 20.0F * f16;
            float f25 = f15 + f24;
            float f26 = (4.0F - f20) * f16;
            float f27 = f19 + f26;
            float f28 = f20 * f16;
            float f29 = 12.0F * f16;
            execStep326(obj2, id, f27, f23, f28, f29, 44, 20, f20, 12.0F);
            float f30 = 12.0F * f16;
            float f31 = f19 + f30;
            float f32 = f20 * f16;
            float f33 = 12.0F * f16;
            execStep326(obj2, id, f31, f23, f32, f33, 36, 52, f20, 12.0F);
            float f34 = 4.0F * f16;
            float f35 = 12.0F * f16;
            execStep326(obj2, id, f21, f25, f34, f35, 4, 20, 4.0F, 12.0F);
            float f36 = 4.0F * f16;
            float f37 = f21 + f36;
            float f38 = 4.0F * f16;
            float f39 = 12.0F * f16;
            execStep326(obj2, id, f37, f25, f38, f39, 20, 52, 4.0F, 12.0F);
            float f40 = 8.0F * f16;
            float f41 = 12.0F * f16;
            execStep326(obj2, id, f21, f23, f40, f41, 20, 20, 8.0F, 12.0F);
            float f42 = 8.0F * f16;
            float f43 = 8.0F * f16;
            execStep326(obj2, id, f21, f15, f42, f43, 8, 8, 8.0F, 8.0F);
            float f44 = 8.0F * f16;
            float f45 = 8.0F * f16;
            execStep326(obj2, id, f21, f15, f44, f45, 40, 8, 8.0F, 8.0F);
        }
    }

    public static float calcScalar105(Object obj) {
        float obj2 = calcScalar51(obj);
        float f = (((RotationEditorScreen)obj).ratio630 / 2.0F + 0.0625F) * 230.0F;
        return obj2 + f;
    }

    public static Object resolveObject584(Object obj, Object obj2, float f) {
        Object obj3 = obj;
        float f2 = (float)Math.exp(-f * 16.0F);
        float f3 = 1.0F - f2;
        Set set = ((RotationEditorScreen)obj).table44.keySet();
        List curve = ((CustomRotationProfile)obj2).curve;
        HashSet set2 = new HashSet(curve);
        set.retainAll(set2);
        int i = ((CustomRotationProfile)obj2).curve.size();
        ArrayList list = new ArrayList(i);

        for (Object obj4 : ((CustomRotationProfile)obj2).curve) {
            CustomRotationProfile.Key obj5 = (CustomRotationProfile.Key)obj4;
            Map map = ((RotationEditorScreen)obj3).table44;
            Function func = resolveFunction23();
            Object obj6 = map.computeIfAbsent(obj5, func);
            float[] floats = (float[])obj6;
            float f4 = floats[0];
            float t = obj5.t;
            float f5 = floats[0];
            float f6 = (t - f5) * f3;
            float f7 = f4 + f6;
            floats[0] = f7;
            float f8 = floats[1];
            float f9 = obj5.value;
            float f10 = floats[1];
            float f11 = (f9 - f10) * f3;
            float f12 = f8 + f11;
            floats[1] = f12;
            float f13 = floats[0];
            float f14 = floats[1];
            CustomRotationProfile.Key key = new CustomRotationProfile.Key(f13, f14);
            list.add(key);
        }

        Comparator obj7 = resolveComparator3();
        list.sort(obj7);
        return list;
    }

    public static void execStep757(Object obj, float f, float f2, float f3, float f4, int i) {
        Object obj2 = obj;
        float f5 = f;
        float f6 = f2;
        float f7 = f3;
        float f8 = f4;
        int i2 = i;
        float f9 = 0.0F;

        while (true) {
            int obj3 = f9 != f7 ? (!Float.isNaN(f9) && !Float.isNaN(f7) ? Float.compare(f9, f7) : 1) : 0;
            if (obj3 >= 0) {
                float obj5 = 0.0F;

                while (true) {
                    int obj6 = obj5 != f8 ? (!Float.isNaN(obj5) && !Float.isNaN(f8) ? Float.compare(obj5, f8) : 1) : 0;
                    if (obj6 >= 0) {
                        return;
                    }

                    float obj7 = f8 - obj5;
                    float f14 = Math.min(6.0F, obj7);
                    GuiShapeRenderer guiShapeRenderer3 = guiShapeRenderer16;
                    float f15 = f6 + obj5;
                    guiShapeRenderer3.render191((GuiGraphicsExtractor)obj2, f5, f15, 1.0F, f14, 0.0F, i2);
                    GuiShapeRenderer guiShapeRenderer4 = guiShapeRenderer16;
                    float f16 = f5 + f7 - 1.0F;
                    float f17 = f6 + obj5;
                    guiShapeRenderer4.render191((GuiGraphicsExtractor)obj2, f16, f17, 1.0F, f14, 0.0F, i2);
                    obj5 += 11.0F;
                }
            }

            float obj4 = f7 - f9;
            float f10 = Math.min(6.0F, obj4);
            GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
            float f11 = f5 + f9;
            guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, f11, f6, f10, 1.0F, 0.0F, i2);
            GuiShapeRenderer guiShapeRenderer2 = guiShapeRenderer16;
            float f12 = f5 + f9;
            float f13 = f6 + f8 - 1.0F;
            guiShapeRenderer2.render191((GuiGraphicsExtractor)obj2, f12, f13, f10, 1.0F, 0.0F, i2);
            f9 += 11.0F;
        }
    }

    public static Object resolveObject744(Object obj, Object obj2, float f, float f2) {
        Object obj3 = obj;
        float f3 = f;
        float f4 = f2;
        CustomRotationProfile.AimPoint aimPoint = null;
        float f5 = 196.0F;

        for (Object obj4 : (List)obj2) {
            CustomRotationProfile.AimPoint obj5 = (CustomRotationProfile.AimPoint)obj4;
            float f6 = CustomRotationProfile.AimPoint.calcScalar78(obj3, obj5) - f3;
            float f7 = calcScalar137(obj3, obj5) - f4;
            float f8 = f6 * f6;
            float f9 = f7 * f7;
            float f10 = f8 + f9;
            int i = f10 != f5 ? (!Float.isNaN(f10) && !Float.isNaN(f5) ? Float.compare(f10, f5) : 1) : 0;
            if (i <= 0) {
                aimPoint = obj5;
                f5 = f10;
            }
        }

        return aimPoint;
    }

    public static void execStep146(
        Object obj, Object obj2, Object obj3, float f, float f2, float f3, float f4, Object obj4, float f5, Object obj5, Object obj6, float f6
    ) {
        String obj7 = (obj3 + ".v");
        float f7 = calcScalar122(f4, 0.0F, 1.0F);
        float f8 = ((RotationEditorScreen)obj).animate(obj7, f7, f6, 22.0F);
        boolean flag;
        if (((RotationEditorScreen)obj).drag1 == obj5 && (obj6 == null || ((RotationEditorScreen)obj).state134 == obj6)) {
            flag = true;
        } else {
            flag = false;
        }

        float obj8;
        if (flag) {
            obj8 = 1.0F;
        } else {
            obj8 = 0.0F;
        }

        String obj9 = (obj3 + ".h");
        float f9 = f - 6.0F;
        float f10 = f2 - 10.0F;
        float f11 = f3 + 12.0F;
        float f12 = ((RotationEditorScreen)obj).hover(obj9, f9, f10, f11, 20.0F, f6);
        float f13 = Math.max(obj8, f12);
        UiDrawing.slider((GuiGraphicsExtractor)obj2, f, f2, f3, f8, f13, 4.0F, 14.0F);
        float f14 = f + f3;
        byte b;
        if (obj6 == null) {
            b = 14;
        } else {
            b = 12;
        }

        float obj10 = b;
        float f15 = f14 + obj10;
        GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
        float f16 = f2 - 12.0F;
        int i = tint(0.1F);
        guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, f15, f16, f5, 24.0F, 6.0F, i);
        String str = (obj3 + ".val");
        FontRenderer.Face face = UiDrawing.face18;
        float f17 = f5 / 2.0F;
        float f18 = f15 + f17;
        float f19 = UiDrawing.width(UiDrawing.face18, (String)obj4, 11.0F) / 2.0F;
        float f20 = f18 - f19;
        int i2 = UiDrawing.computeIndex47();
        UiDrawing.measure11((GuiGraphicsExtractor)obj2, str, face, (String)obj4, f20, f2, 11.0F, i2);
        float f21 = f - 6.0F;
        float f22 = f2 - 10.0F;
        float f23 = f3 + 12.0F;
        Runnable task = resolveRunnable28((RotationEditorScreen)obj, (RotationEditorScreen.Drag)obj5, (CustomRotationSettings.Def)obj6, f, f3);
        ((RotationEditorScreen)obj).clickable(f21, f22, f23, 20.0F, task, (Runnable)null);
    }

    public static void execStep326(
        Object obj, Object obj2, float f, float f2, float f3, float f4, int i, int i2, float f5, float f6
    ) {
        GuiShapeRenderer obj3 = guiShapeRenderer16;
        float f7 = i / 64.0F;
        float f8 = (i + f5) / 64.0F;
        float f9 = i2 / 64.0F;
        float f10 = (i2 + f6) / 64.0F;
        obj3.render190((GuiGraphicsExtractor)obj, (Identifier)obj2, f, f2, f3, f4, 0.0F, f7, f8, f9, f10, -1, true);
    }

    public static void execStep334(Object obj, Object obj2, Object obj3, Object obj4, float f, float f2, float f3, boolean flag, float f4) {
        boolean obj5 = flag;
        float f5 = f2 + 23.0F;
        float f6 = f + f3 - 18.0F;
        Object obj6 = CustomRotationSettings.Def.resolveObject441(obj4);
        String str = ("rc.set." + obj6);
        Object obj7 = CustomRotationSettings.Def.resolveObject441(obj4);
        float f7 = CustomRotationProfile.getImpl(obj3, obj7);
        Object hintResult = CustomRotationSettings.Def.hintImpl(obj4);
        boolean flag2 = hintResult != null;
        FontRenderer.Face face = UiDrawing.face15;
        FontRenderer.Face face2 = UiDrawing.face15;
        Object labelResult = CustomRotationSettings.Def.labelImpl(obj4);
        float f8 = f3 - 300.0F;
        String str2 = UiDrawing.resolveLabel5(face2, (String)labelResult, 12.5F, f8);
        float f9 = f + 16.0F;
        float f10;
        if (flag2) {
            f10 = f5 - 7.0F;
        } else {
            f10 = f5;
        }

        int obj8 = UiDrawing.computeIndex47();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face, str2, f9, f10, 12.5F, obj8);
        if (flag2) {
            FontRenderer.Face obj9 = UiDrawing.face15;
            FontRenderer.Face face3 = UiDrawing.face15;
            Object hintResult2 = CustomRotationSettings.Def.hintImpl(obj4);
            float f11 = f3 - 300.0F;
            String str3 = UiDrawing.resolveLabel5(face3, (String)hintResult2, 11.0F, f11);
            float f12 = f + 16.0F;
            float f13 = f5 + 8.0F;
            int i = MenuTheme.mute();
            UiDrawing.text((GuiGraphicsExtractor)obj2, obj9, str3, f12, f13, 11.0F, i);
        }

        int[] caseByOptionKind = RotationOptionKindSwitch.CASE_BY_OPTION_KIND;
        int i2 = ((CustomRotationSettings.Kind)CustomRotationSettings.Def.kindImpl(obj4)).ordinal();
        int i3 = caseByOptionKind[i2];
        switch (i3) {
            case 1:
                String obj10 = (str + ".t");
                int i4 = f7 != 0.5F ? (!Float.isNaN(f7) && !Float.isNaN(0.5F) ? Float.compare(f7, 0.5F) : -1) : 0;
                float f14;
                if (i4 >= 0) {
                    f14 = 1.0F;
                } else {
                    f14 = 0.0F;
                }

                float obj11 = ((RotationEditorScreen)obj).animate(obj10, f14, f4, 14.0F);
                float f17;
                if (obj5) {
                    String obj12 = (str + ".h");
                    float f15 = f6 - 38.0F;
                    float f16 = f5 - 10.0F;
                    f17 = ((RotationEditorScreen)obj).hover(obj12, f15, f16, 38.0F, 20.0F, f4);
                } else {
                    f17 = 0.0F;
                }

                float obj13 = f6 - 38.0F;
                float f18 = f5 - 10.0F;
                UiDrawing.toggle((GuiGraphicsExtractor)obj2, obj13, f18, 38.0F, 20.0F, obj11, f17);
                if (obj5) {
                    float obj14 = f3 - 12.0F;
                    Runnable task = resolveRunnable124((RotationEditorScreen)obj, (CustomRotationSettings.Def)obj4, f7);
                    ((RotationEditorScreen)obj).clickable(f, f2, obj14, 46.0F, task, (Runnable)null);
                }
                break;
            case 2:
                float obj15 = f6 - 74.0F - 12.0F - 150.0F;
                float minResult = CustomRotationSettings.Def.minImpl(obj4);
                float f19 = f7 - minResult;
                float maxResult = CustomRotationSettings.Def.maxImpl(obj4);
                float minResult2 = CustomRotationSettings.Def.minImpl(obj4);
                float f20 = maxResult - minResult2;
                float f21 = Math.max(1.0E-6F, f20);
                float f22 = f19 / f21;
                if (obj5) {
                    Object formatResult = CustomRotationSettings.Def.formatImpl(obj4, f7);
                    RotationEditorScreen.Drag setting = RotationEditorScreen.Drag.SETTING;
                    execStep146(obj, obj2, str, obj15, f5, 150.0F, f22, formatResult, 74.0F, setting, obj4, f4);
                } else {
                    Object formatResult2 = CustomRotationSettings.Def.formatImpl(obj4, f7);
                    UiDrawing.execStep578(obj, obj2, str, obj15, f5, 150.0F, f22, formatResult2, 74.0F, f4);
                }
                break;
            case 3:
                Object formatResult3 = CustomRotationSettings.Def.formatImpl(obj4, f7);
                float f23 = UiDrawing.calcScalar36(obj4);
                float f24 = f6 - f23;
                Object obj16 = ((RotationEditorScreen)obj).state135;
                boolean flag3 = obj16 == obj4;
                float f26;
                if (obj5) {
                    String obj17 = (str + ".c");
                    float f25 = f5 - 14.0F;
                    f26 = ((RotationEditorScreen)obj).hover(obj17, f24, f25, f23, 28.0F, f4);
                } else {
                    f26 = 0.0F;
                }

                String obj18 = (str + ".open");
                float f27;
                if (flag3) {
                    f27 = 1.0F;
                } else {
                    f27 = 0.0F;
                }

                float obj19 = ((RotationEditorScreen)obj).animate(obj18, f27, f4, 16.0F);
                GuiShapeRenderer guiShapeRenderer = guiShapeRenderer16;
                float f28 = f5 - 14.0F;
                float f29 = 0.06F * f26;
                int i5 = tint(0.08F + f29);
                int i6 = MenuTheme.computeIndex11(UiDrawing.accent(), 0.14F);
                int i7 = UiDrawing.mix(i5, i6, obj19);
                guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, f24, f28, f23, 28.0F, 8.0F, i7);
                int i8 = obj19 != 0.01F ? (!Float.isNaN(obj19) && !Float.isNaN(0.01F) ? Float.compare(obj19, 0.01F) : -1) : 0;
                if (i8 > 0) {
                    GuiShapeRenderer obj20 = guiShapeRenderer16;
                    float f30 = f5 - 14.0F;
                    int i9 = UiDrawing.accent();
                    float f31 = 0.5F * obj19;
                    int i10 = MenuTheme.computeIndex11(i9, f31);
                    obj20.outline((GuiGraphicsExtractor)obj2, f24, f30, f23, 28.0F, 8.0F, i10, 1.0F);
                }

                String obj21 = (str + ".txt");
                FontRenderer.Face face4 = UiDrawing.face16;
                float f32 = f24 + 12.0F;
                int i11 = UiDrawing.computeIndex47();
                UiDrawing.measure11((GuiGraphicsExtractor)obj2, obj21, face4, (String)formatResult3, f32, f5, 12.0F, i11);
                ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
                Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
                float f33 = f24 + f23 - 16.0F;
                matrix3x2fStack.translate(f33, f5);
                Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)obj2).pose();
                float f34 = (float) Math.PI * obj19;
                matrix3x2fStack2.rotate(f34);
                float f35 = -5.0F;
                float f36 = -5.0F;
                int i12 = MenuTheme.sub();
                UiDrawing.icon((GuiGraphicsExtractor)obj2, "chevd", f35, f36, 10.0F, i12);
                ((GuiGraphicsExtractor)obj2).pose().popMatrix();
                int length = Array.getLength(CustomRotationSettings.Def.optionsImpl(obj4));
                int i13 = Math.round(f7);
                if (obj5) {
                    float obj22 = f5 - 14.0F;
                    Runnable task2 = resolveRunnable198((RotationEditorScreen)obj, (CustomRotationSettings.Def)obj4, f23, f24, f5);
                    Runnable task3 = resolveRunnable24((RotationEditorScreen)obj, (CustomRotationSettings.Def)obj4, i13, length);
                    ((RotationEditorScreen)obj).clickable(f24, obj22, f23, 28.0F, task2, task3);
                }
        }

    }

    public static Object resolveObject366(Object obj) {
        int obj2 = ((CustomRotationProfile)obj).points.size();
        String str = plural(obj2, "точка", "точки", "точек");
        int i = Math.round(((CustomRotationProfile)obj).hitT);
        return (obj2 + " " + str + " · удар на " + i + " т");
    }

    public static Runnable makeReturn175(RotationEditorScreen rotationEditorScreen) {
        return () -> { rotationEditorScreen.onClose(); };
    }

    public static Runnable makeReturn176(RotationEditorScreen rotationEditorScreen, int i) {
        return () -> { RotationEditorScreen.writeValue252(rotationEditorScreen, i); };
    }

    public static Runnable makeReturn177(RotationEditorScreen rotationEditorScreen) {
        return () -> { RotationEditorScreen.writeValue253(rotationEditorScreen); };
    }

    public static Runnable makeReturn178(RotationEditorScreen rotationEditorScreen, CustomRotationProfile customRotationProfile) {
        return () -> { RotationEditorScreen.writeValue254(rotationEditorScreen, customRotationProfile); };
    }

    public static Function<CustomRotationProfile.AimPoint, float[]> makeReturn179(RotationEditorScreen rotationEditorScreen) {
        return (_p0) -> RotationEditorScreen.readValue412(rotationEditorScreen, (CustomRotationProfile.AimPoint)_p0);
    }

    public static Predicate<CustomRotationProfile.AimPoint> makeReturn180(List list, CustomRotationProfile customRotationProfile) {
        return (_p0) -> RotationEditorScreen.readValue413(list, customRotationProfile, (CustomRotationProfile.AimPoint)_p0);
    }

    public static Runnable makeReturn181(RotationEditorScreen rotationEditorScreen, int i) {
        return () -> { RotationEditorScreen.writeValue255(rotationEditorScreen, i); };
    }

    public static Runnable makeReturn182(RotationEditorScreen rotationEditorScreen) {
        return () -> { RotationEditorScreen.writeValue256(rotationEditorScreen); };
    }

    public static Runnable makeReturn183(RotationEditorScreen rotationEditorScreen) {
        return () -> { RotationEditorScreen.writeValue257(rotationEditorScreen); };
    }

    public static Runnable makeReturn184(RotationEditorScreen rotationEditorScreen) {
        return () -> { RotationEditorScreen.writeValue258(rotationEditorScreen); };
    }

    public static Runnable makeReturn185(RotationEditorScreen rotationEditorScreen) {
        return () -> { RotationEditorScreen.writeValue259(rotationEditorScreen); };
    }

    public static Runnable makeReturn186(RotationEditorScreen rotationEditorScreen) {
        return () -> { RotationEditorScreen.writeValue260(rotationEditorScreen); };
    }

    public static Runnable makeReturn187(RotationEditorScreen rotationEditorScreen) {
        return () -> { RotationEditorScreen.writeValue261(rotationEditorScreen); };
    }

    public static Runnable makeReturn188(RotationEditorScreen rotationEditorScreen) {
        return () -> { RotationEditorScreen.writeValue262(rotationEditorScreen); };
    }

    public static Runnable makeReturn189(RotationEditorScreen rotationEditorScreen) {
        return () -> { RotationEditorScreen.writeValue263(rotationEditorScreen); };
    }

    public static Runnable makeReturn190(RotationEditorScreen rotationEditorScreen) {
        return () -> { RotationEditorScreen.writeValue264(rotationEditorScreen); };
    }

    public static Runnable makeReturn191(RotationEditorScreen rotationEditorScreen, CustomRotationSettings.Def def, float f) {
        return () -> { RotationEditorScreen.writeValue265(rotationEditorScreen, def, f); };
    }

    public static Runnable makeReturn192(RotationEditorScreen rotationEditorScreen, CustomRotationSettings.Def def, float f, float f2, float f3) {
        return () -> { RotationEditorScreen.writeValue266(rotationEditorScreen, def, f, f2, f3); };
    }

    public static Runnable makeReturn193(RotationEditorScreen rotationEditorScreen, CustomRotationSettings.Def def, int i, int i2) {
        return () -> { RotationEditorScreen.writeValue267(rotationEditorScreen, def, i, i2); };
    }

    public static Runnable makeReturn194(RotationEditorScreen rotationEditorScreen, CustomRotationSettings.Def def, int i) {
        return () -> { RotationEditorScreen.writeValue268(rotationEditorScreen, def, i); };
    }

    public static Runnable makeReturn195(
        RotationEditorScreen rotationEditorScreen, RotationEditorScreen.Drag drag, CustomRotationSettings.Def def, float f, float f2
    ) {
        return () -> { RotationEditorScreen.writeValue269(rotationEditorScreen, drag, def, f, f2); };
    }

    public static void writeValue251() {
        lmb_new_0();
    }

    public static void writeValue252(RotationEditorScreen rotationEditorScreen, int i) {
        rotationEditorScreen.lmb_drawTop_0(i);
    }

    public static void writeValue253(RotationEditorScreen rotationEditorScreen) {
        rotationEditorScreen.lmb_drawPresets_0();
    }

    public static void writeValue254(RotationEditorScreen rotationEditorScreen, CustomRotationProfile customRotationProfile) {
        rotationEditorScreen.lmb_presetGroup_0(customRotationProfile);
    }

    public static float[] readValue412(RotationEditorScreen rotationEditorScreen, CustomRotationProfile.AimPoint aimPoint) {
        return rotationEditorScreen.lmb_shown_0(aimPoint);
    }

    public static boolean readValue413(List list, CustomRotationProfile customRotationProfile, CustomRotationProfile.AimPoint aimPoint) {
        return lmb_drawViewport_0(list, customRotationProfile, aimPoint);
    }

    public static void writeValue255(RotationEditorScreen rotationEditorScreen, int i) {
        rotationEditorScreen.lmb_drawViewport_1(i);
    }

    public static void writeValue256(RotationEditorScreen rotationEditorScreen) {
        rotationEditorScreen.mirror();
    }

    public static void writeValue257(RotationEditorScreen rotationEditorScreen) {
        rotationEditorScreen.process84();
    }

    public static void writeValue258(RotationEditorScreen rotationEditorScreen) {
        rotationEditorScreen.lmb_drawViewport_2();
    }

    public static void writeValue259(RotationEditorScreen rotationEditorScreen) {
        rotationEditorScreen.lmb_drawViewport_3();
    }

    public static void writeValue260(RotationEditorScreen rotationEditorScreen) {
        rotationEditorScreen.lmb_drawViewport_4();
    }

    public static float[] readValue415(CustomRotationProfile.Key key) {
        return lmb_shownCurve_0(key);
    }

    public static int readValue416(CustomRotationProfile.Key key, CustomRotationProfile.Key key2) {
        return lmb_shownCurve_1(key, key2);
    }

    public static void writeValue261(RotationEditorScreen rotationEditorScreen) {
        rotationEditorScreen.lmb_drawCurve_0();
    }

    public static void writeValue262(RotationEditorScreen rotationEditorScreen) {
        rotationEditorScreen.lmb_drawCurve_1();
    }

    public static int readValue417(CustomRotationProfile.Key key, CustomRotationProfile.Key key2) {
        return lmb_pressCurve_0(key, key2);
    }

    public static int readValue418(CustomRotationProfile.Key key, CustomRotationProfile.Key key2) {
        return lmb_moveKey_0(key, key2);
    }

    public static void writeValue263(RotationEditorScreen rotationEditorScreen) {
        rotationEditorScreen.process86();
    }

    public static void writeValue264(RotationEditorScreen rotationEditorScreen) {
        rotationEditorScreen.lmb_drawPoint_0();
    }

    public static void writeValue265(RotationEditorScreen rotationEditorScreen, CustomRotationSettings.Def def, float f) {
        rotationEditorScreen.lmb_drawSetting_0(def, f);
    }

    public static void writeValue266(RotationEditorScreen rotationEditorScreen, CustomRotationSettings.Def def, float f, float f2, float f3) {
        rotationEditorScreen.lmb_drawSetting_1(def, f, f2, f3);
    }

    public static void writeValue267(RotationEditorScreen rotationEditorScreen, CustomRotationSettings.Def def, int i, int i2) {
        rotationEditorScreen.lmb_drawSetting_2(def, i, i2);
    }

    public static void writeValue268(RotationEditorScreen rotationEditorScreen, CustomRotationSettings.Def def, int i) {
        rotationEditorScreen.lmb_drawDropdown_0(def, i);
    }

    public static void writeValue269(RotationEditorScreen rotationEditorScreen, RotationEditorScreen.Drag drag, CustomRotationSettings.Def def, float f, float f2) {
        rotationEditorScreen.lmb_slider_0(drag, def, f, f2);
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
    public boolean charTyped(CharacterEvent characterEvent) {
        return super.charTyped(characterEvent);
    }

    @Override
    public boolean mouseScrolled(double d3, double d, double d2, double d4) {
        return super.mouseScrolled(d3, d, d2, d4);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        super.extractRenderState(graphics, i, i2, f);
    }

    @Override
    public void added() {
        super.added();
    }

    static {
        String[] obj = new String[]{"Спереди", "Сбоку", "Сзади"};
        labelArray36 = obj;
        float[] floats = new float[]{180.0F, 90.0F, 0.0F};
        ratioArray41 = floats;
    }

    public enum Drag {
        NONE,
        POINT,
        KEY,
        HIT,
        WEIGHT,
        SPREAD,
        SETTING;

        public static Object resolveObject726(Object obj) {
            Enum obj2 = Enum.valueOf(RotationEditorScreen.Drag.class, (String)obj);
            return (RotationEditorScreen.Drag)obj2;
        }

        public static Object resolveObject195() {
            return (RotationEditorScreen.Drag[])values().clone();
        }

        public static Object resolveObject489() {
            RotationEditorScreen.Drag[] obj = new RotationEditorScreen.Drag[7];
            RotationEditorScreen.Drag none = NONE;
            obj[0] = none;
            RotationEditorScreen.Drag point = POINT;
            obj[1] = point;
            RotationEditorScreen.Drag key = KEY;
            obj[2] = key;
            RotationEditorScreen.Drag hit = HIT;
            obj[3] = hit;
            RotationEditorScreen.Drag weight = WEIGHT;
            obj[4] = weight;
            RotationEditorScreen.Drag spread = SPREAD;
            obj[5] = spread;
            RotationEditorScreen.Drag setting = SETTING;
            obj[6] = setting;
            return obj;
        }
    }

}

final class RotationEditorScreen$Preview {
    public final RotationEditorScreen this$0;
    private static final float ratio584;
    private final Random random1;
    private Object state130;
    private Object state131;
    private float ratio585;
    private float ratio586;
    private float ratio587;
    private float ratio588;
    private float ratio589;
    private float ratio590;
    private float ratio591;
    private float ratio592;
    private float ratio593;
    private float ratio594;
    private float ratio595;
    private float ratio596;
    private float ratio597;
    private float ratio598;
    private float ratio599;
    private float ratio600;
    private boolean enabled102;
    private boolean enabled103;
    private int count290;
    private int count291;
    private int count292;
    private int count293;
    private int count294;
    private int count295;
    private float ratio601;
    private final ArrayDeque arrayDeque5;
    private final List entries50;

    public RotationEditorScreen$Preview(RotationEditorScreen rotationEditorScreen) {
        Objects.requireNonNull(rotationEditorScreen);
        this.this$0 = rotationEditorScreen;
        super();
        this.random1 = new Random();
        this.ratio594 = 1.0F;
        this.arrayDeque5 = new ArrayDeque();
        this.entries50 = new ArrayList();
    }

    public void draw(GuiGraphicsExtractor graphics, CustomRotationProfile customRotationProfile, float f) {
        drawImpl(this, graphics, customRotationProfile, f);
    }

    public static void drawImpl(Object instance, Object obj, Object obj2, float f) {
        float obj3;
        Object obj4;
        Object obj5;
        label77: {
            obj4 = instance;
            obj5 = obj;
            obj3 = f;
            Object obj6 = ((RotationEditorScreen$Preview)instance).state130;
            if (obj2 == obj6 && ((RotationEditorScreen$Preview)instance).state131 != null) {
                int obj7 = RotationEditorScreen.readValue961(((RotationEditorScreen$Preview)instance).this$0);
                Object obj8 = CustomRotationProfile.effectivePointsImpl(obj2, obj7);
                Object obj9 = ((RotationEditorScreen$Preview)instance).state131;
                if (((List)obj8).contains(obj9)) {
                    break label77;
                }
            }

            execStep756(instance, obj2);
        }

        float obj10 = ((RotationEditorScreen$Preview)instance).ratio601;
        float f2 = Math.min(0.25F, f);
        float f3 = obj10 + f2;
        ((RotationEditorScreen$Preview)instance).ratio601 = f3;

        while (true) {
            float obj11 = ((RotationEditorScreen$Preview)obj4).ratio601;
            int i = obj11 != 0.05F ? (!Float.isNaN(obj11) && !Float.isNaN(0.05F) ? Float.compare(obj11, 0.05F) : -1) : 0;
            if (i < 0) {
                float obj13 = ((RotationEditorScreen$Preview)obj4).ratio601 / 0.05F;
                float f4 = ((RotationEditorScreen$Preview)obj4).ratio591;
                float f5 = ((RotationEditorScreen$Preview)obj4).ratio589;
                float f6 = ((RotationEditorScreen$Preview)obj4).ratio591;
                float f7 = (f5 - f6) * obj13;
                float f8 = f4 + f7;
                float f9 = ((RotationEditorScreen$Preview)obj4).ratio592;
                float f10 = ((RotationEditorScreen$Preview)obj4).ratio590;
                float f11 = ((RotationEditorScreen$Preview)obj4).ratio592;
                float f12 = (f10 - f11) * obj13;
                float f13 = f9 + f12;
                ArrayDeque arrayDeque = ((RotationEditorScreen$Preview)obj4).arrayDeque5;
                float[] floats = new float[]{f8, f13};
                arrayDeque.addFirst(floats);

                while (((RotationEditorScreen$Preview)obj4).arrayDeque5.size() > 18) {
                    ((RotationEditorScreen$Preview)obj4).arrayDeque5.removeLast();
                }

                ScreenRectangle obj14 = BaseMenuScreen.guiShapeRenderer16.resolveScreenRectangle2();
                BaseMenuScreen.guiShapeRenderer16.render185((GuiGraphicsExtractor)obj, 427.0F, 183.0F, 698.0F, 564.0F);
                int i2 = 0;

                for (Object obj15 : ((RotationEditorScreen$Preview)obj4).arrayDeque5) {
                    float[] obj16 = (float[])obj15;
                    float f14 = i2++ / 18.0F;
                    float f15 = 1.0F - f14;
                    float f16 = 4.0F * f15;
                    float f17 = 2.0F + f16;
                    GuiShapeRenderer guiShapeRenderer = BaseMenuScreen.guiShapeRenderer16;
                    float f18 = obj16[0];
                    float f19 = f17 / 2.0F;
                    float f20 = f18 - f19;
                    float f21 = obj16[1];
                    float f22 = f17 / 2.0F;
                    float f23 = f21 - f22;
                    float f24 = f17 / 2.0F;
                    int i3 = UiDrawing.accent();
                    float f25 = 0.35F * f15 * f15;
                    int i4 = MenuTheme.computeIndex11(i3, f25);
                    guiShapeRenderer.render191((GuiGraphicsExtractor)obj5, f20, f23, f17, f17, f24, i4);
                }

                int obj17 = ((RotationEditorScreen$Preview)obj4).entries50.size();

                for (int i5 = obj17 - 1; i5 >= 0; i5--) {
                    Object obj18 = ((RotationEditorScreen$Preview)obj4).entries50.get(i5);
                    float[] floats2 = (float[])obj18;
                    float f26 = floats2[2];
                    float f27 = obj3 / 0.4F;
                    float f28 = f26 + f27;
                    floats2[2] = f28;
                    float f29 = floats2[2];
                    int i6 = f29 != 1.0F ? (!Float.isNaN(f29) && !Float.isNaN(1.0F) ? Float.compare(f29, 1.0F) : -1) : 0;
                    if (i6 >= 0) {
                        ((RotationEditorScreen$Preview)obj4).entries50.remove(i5);
                    } else {
                        float obj19 = floats2[2];
                        float f30 = 26.0F * obj19;
                        float f31 = 8.0F + f30;
                        GuiShapeRenderer guiShapeRenderer2 = BaseMenuScreen.guiShapeRenderer16;
                        float f32 = floats2[0] - f31;
                        float f33 = floats2[1] - f31;
                        float f34 = f31 * 2.0F;
                        float f35 = f31 * 2.0F;
                        float f36 = floats2[2];
                        float f37 = 1.0F - f36;
                        float f38 = 0.8F * f37;
                        int i7 = MenuTheme.computeIndex11(-495247, f38);
                        guiShapeRenderer2.outline((GuiGraphicsExtractor)obj5, f32, f33, f34, f35, f31, i7, 2.0F);
                    }
                }

                GuiShapeRenderer obj20 = BaseMenuScreen.guiShapeRenderer16;
                float f39 = f8 - 7.0F;
                float f40 = f13 - 7.0F;
                int i8 = MenuTheme.computeIndex11(UiDrawing.computeIndex50(), 0.8F);
                obj20.render191((GuiGraphicsExtractor)obj5, f39, f40, 14.0F, 14.0F, 7.0F, i8);
                GuiShapeRenderer guiShapeRenderer3 = BaseMenuScreen.guiShapeRenderer16;
                float f41 = f8 - 6.0F;
                float f42 = f13 - 6.0F;
                int i9 = UiDrawing.computeIndex47();
                guiShapeRenderer3.outline((GuiGraphicsExtractor)obj5, f41, f42, 12.0F, 12.0F, 6.0F, i9, 1.5F);
                GuiShapeRenderer guiShapeRenderer4 = BaseMenuScreen.guiShapeRenderer16;
                float f43 = f8 - 2.5F;
                float f44 = f13 - 2.5F;
                int i10 = UiDrawing.accent();
                guiShapeRenderer4.render191((GuiGraphicsExtractor)obj5, f43, f44, 5.0F, 5.0F, 2.5F, i10);
                BaseMenuScreen.guiShapeRenderer16.draw40(obj14);
                return;
            }

            float obj12 = ((RotationEditorScreen$Preview)obj4).ratio601 - 0.05F;
            ((RotationEditorScreen$Preview)obj4).ratio601 = obj12;
            execStep825(obj4);
        }
    }

    public static void execStep756(Object obj, Object obj2) {
        ((RotationEditorScreen$Preview)obj).state130 = obj2;
        ((RotationEditorScreen$Preview)obj).count291 = 0;
        execStep883(obj);
        execStep212(obj);
    }

    public static void execStep825(Object obj) {
        int obj2 = ((RotationEditorScreen$Preview)obj).count293 + 1;
        ((RotationEditorScreen$Preview)obj).count293 = obj2;
        float f = ((RotationEditorScreen$Preview)obj).ratio589;
        ((RotationEditorScreen$Preview)obj).ratio591 = f;
        float f2 = ((RotationEditorScreen$Preview)obj).ratio590;
        ((RotationEditorScreen$Preview)obj).ratio592 = f2;
        if (((RotationEditorScreen$Preview)obj).state131 != null) {
            int obj3 = Math.round(CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "respread"));
            if (obj3 > 0) {
                int obj4 = ((RotationEditorScreen$Preview)obj).count295 + 1;
                ((RotationEditorScreen$Preview)obj).count295 = obj4;
                if (obj4 >= obj3) {
                    ((RotationEditorScreen$Preview)obj).count295 = 0;
                    execStep809(obj);
                }
            }

            float obj5 = calcScalar90(obj);
            float f3 = calcScalar46(obj);
            float f4 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "timeScale") / 100.0F;
            float f5 = ((RotationEditorScreen$Preview)obj).random1.nextFloat() * 2.0F - 1.0F;
            float f6 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "timeRandom");
            float f7 = f5 * f6 / 100.0F;
            float f8 = 1.0F + f7;
            float f9 = f4 * f8;
            boolean flag = ((RotationEditorScreen$Preview)obj).enabled102;
            float f25;
            float f26;
            if (!flag) {
                Object obj6 = ((RotationEditorScreen$Preview)obj).state130;
                float f10 = ((RotationEditorScreen$Preview)obj).ratio593;
                float hitT = ((CustomRotationProfile)((RotationEditorScreen$Preview)obj).state130).hitT;
                float f11 = Math.min(f10, hitT);
                float f12 = CustomRotationProfile.valueImpl(obj6, f11);
                float f13 = ((RotationEditorScreen$Preview)obj).ratio594;
                float f14 = f12 * f13;
                float f15 = ((RotationEditorScreen$Preview)obj).ratio587 - obj5;
                float f16 = ((RotationEditorScreen$Preview)obj).ratio588 - f3;
                double d = f15;
                double d2 = f16;
                float f17 = (float)Math.hypot(d, d2);
                float f18 = Math.max(0.001F, f17);
                float f19 = f15 / f18 * f14;
                float f20 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "yawFactor");
                float f21 = f19 * f20 / 100.0F;
                float f22 = f16 / f18 * f14;
                float f23 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "pitchFactor");
                float f24 = f22 * f23 / 100.0F;
                f25 = obj5 + f21;
                f26 = f3 + f24;
                float f27 = ((RotationEditorScreen$Preview)obj).ratio593;
                float hitT2 = ((CustomRotationProfile)((RotationEditorScreen$Preview)obj).state130).hitT;
                int i = f27 != hitT2 ? (!Float.isNaN(f27) && !Float.isNaN(hitT2) ? Float.compare(f27, hitT2) : 1) : 0;
                if (i < 0) {
                    float hitT3 = ((CustomRotationProfile)((RotationEditorScreen$Preview)obj).state130).hitT;
                    float f28 = ((RotationEditorScreen$Preview)obj).ratio593;
                    float f29 = Math.max(0.05F, f9);
                    float f30 = f28 + f29;
                    float f31 = Math.min(hitT3, f30);
                    ((RotationEditorScreen$Preview)obj).ratio593 = f31;
                } else {
                    if (!((RotationEditorScreen$Preview)obj).enabled103
                        && ((RotationEditorScreen$Preview)obj).count290 == 0
                        && CustomRotationProfile.enabledImpl(((RotationEditorScreen$Preview)obj).state130, "overshoot")) {
                        float obj7 = ((RotationEditorScreen$Preview)obj).random1.nextFloat() * 100.0F;
                        float f32 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "overshootChance");
                        int i2 = obj7 != f32 ? (!Float.isNaN(obj7) && !Float.isNaN(f32) ? Float.compare(obj7, f32) : 1) : 0;
                        if (i2 < 0) {
                            ((RotationEditorScreen$Preview)obj).enabled103 = true;
                            ((RotationEditorScreen$Preview)obj).count292 = 0;
                        }
                    }

                    if (((RotationEditorScreen$Preview)obj).enabled103) {
                        float obj8 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "overshootAmount");
                        float f33 = ratio584;
                        float f34 = obj8 * f33;
                        int i3 = Math.round(CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "overshootTicks"));
                        int i4 = Math.max(1, i3);
                        int i5 = ((RotationEditorScreen$Preview)obj).count292;
                        int i6 = i5 + 1;
                        ((RotationEditorScreen$Preview)obj).count292 = i6;
                        float f35;
                        if (i5 < 2) {
                            float obj9 = i5 + 1;
                            f35 = f34 * obj9 / 2.0F;
                        } else if (CustomRotationProfile.choiceImpl(((RotationEditorScreen$Preview)obj).state130, "overshootReturn") == 1) {
                            f35 = 0.0F;
                        } else {
                            float obj10 = i5 - 1;
                            float f36 = i4;
                            float f37 = obj10 / f36;
                            float f38 = Math.min(1.0F, f37);
                            float f39 = calcScalar108(obj, f38);
                            float f40 = 1.0F - f39;
                            f35 = f34 * f40;
                        }

                        float obj11 = f15 / f18 * f35;
                        f25 -= obj11;
                        float f41 = f16 / f18 * f35;
                        f26 -= f41;
                        if (i5 >= 2) {
                            int obj12 = f35 != 0.01F ? (!Float.isNaN(f35) && !Float.isNaN(0.01F) ? Float.compare(f35, 0.01F) : 1) : 0;
                            if (obj12 <= 0) {
                                ((RotationEditorScreen$Preview)obj).enabled103 = false;
                            }
                        }
                    } else {
                        execStep399(obj, obj5, f3);
                    }
                }
            } else {
                int obj13 = CustomRotationProfile.choiceImpl(((RotationEditorScreen$Preview)obj).state130, "afterHit");

                label228: {
                    float obj33 = switch (obj13) {
                        case 1 -> 0.0F;
                        case 2 -> {
                            float obj14 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "awayFixed");
                            double pi = Math.PI;
                            float f42 = ((RotationEditorScreen$Preview)obj).ratio593;
                            float hitT4 = ((CustomRotationProfile)((RotationEditorScreen$Preview)obj).state130).hitT;
                            float f43 = f42 - hitT4;
                            float hitT5 = ((CustomRotationProfile)((RotationEditorScreen$Preview)obj).state130).hitT;
                            float f44 = 12.0F - hitT5;
                            float f45 = Math.max(1.0F, f44);
                            float f46 = f43 / f45;
                            double d3 = Math.min(1.0F, f46);
                            float f47 = (float)Math.sin(pi * d3);
                            yield obj14 * f47;
                        }
                        case 3 -> 0.0F;
                        default -> {
                            Object obj15 = ((RotationEditorScreen$Preview)obj).state130;
                            float f48 = ((RotationEditorScreen$Preview)obj).ratio593;
                            float f49 = CustomRotationProfile.valueImpl(obj15, f48);
                            float f50 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "awayScale");
                            yield f49 * f50 / 100.0F;
                        }
                    };
                    float f51 = ratio584;
                    float f52 = obj33 * f51;
                    if (CustomRotationProfile.choiceImpl(((RotationEditorScreen$Preview)obj).state130, "afterHit") == 3) {
                        float obj16 = ((RotationEditorScreen$Preview)obj).ratio593;
                        int i7 = obj16 != 12.0F ? (!Float.isNaN(obj16) && !Float.isNaN(12.0F) ? Float.compare(obj16, 12.0F) : 1) : 0;
                        if (i7 < 0) {
                            f25 = ((RotationEditorScreen$Preview)obj).ratio587;
                            f26 = ((RotationEditorScreen$Preview)obj).ratio588;
                            break label228;
                        }
                    }

                    float obj17 = ((RotationEditorScreen$Preview)obj).ratio595 * f52;
                    f25 = obj5 + obj17;
                    float f53 = ((RotationEditorScreen$Preview)obj).ratio596 * f52;
                    f26 = f3 + f53;
                }

                float obj18 = ((RotationEditorScreen$Preview)obj).ratio593;
                int i8 = obj18 != 12.0F ? (!Float.isNaN(obj18) && !Float.isNaN(12.0F) ? Float.compare(obj18, 12.0F) : 1) : 0;
                if (i8 < 0) {
                    float obj19 = ((RotationEditorScreen$Preview)obj).ratio593;
                    float f54 = Math.max(0.05F, f9);
                    float f55 = obj19 + f54;
                    float f56 = Math.min(12.0F, f55);
                    ((RotationEditorScreen$Preview)obj).ratio593 = f56;
                } else {
                    int obj20 = ((RotationEditorScreen$Preview)obj).count290 + 1;
                    ((RotationEditorScreen$Preview)obj).count290 = obj20;
                    if (obj20 > 10) {
                        int obj21 = CustomRotationProfile.choiceImpl(((RotationEditorScreen$Preview)obj).state130, "newPoint");
                        if (obj21 == 1 || obj21 == 0 && !((CustomRotationProfile.AimPoint)((RotationEditorScreen$Preview)obj).state131).holdAfterHit) {
                            execStep883(obj);
                        }

                        if (((RotationEditorScreen$Preview)obj).count291 % 3 == 0) {
                            execStep212(obj);
                        } else {
                            float obj22 = ((RotationEditorScreen$Preview)obj).ratio589;
                            float f57 = ((RotationEditorScreen$Preview)obj).ratio590;
                            execStep232(obj, obj22, f57);
                        }
                    }
                }
            }

            boolean obj23 = CustomRotationProfile.enabledImpl(((RotationEditorScreen$Preview)obj).state130, "jitter");
            label157:
            if (obj23) {
                if (CustomRotationProfile.enabledImpl(((RotationEditorScreen$Preview)obj).state130, "jitterOnTarget") && !((RotationEditorScreen$Preview)obj).enabled102) {
                    float obj24 = ((RotationEditorScreen$Preview)obj).ratio593;
                    float hitT6 = ((CustomRotationProfile)((RotationEditorScreen$Preview)obj).state130).hitT;
                    int i9 = obj24 != hitT6 ? (!Float.isNaN(obj24) && !Float.isNaN(hitT6) ? Float.compare(obj24, hitT6) : -1) : 0;
                    if (i9 < 0) {
                        break label157;
                    }
                }

                int obj25 = Math.round(CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "jitterTicks"));
                int i10 = Math.max(1, obj25);
                float f58 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "jitterYaw");
                float f59 = ratio584;
                float f60 = f58 * f59;
                float f61 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "jitterPitch");
                float f62 = ratio584;
                float f63 = f61 * f62;
                if (CustomRotationProfile.choiceImpl(((RotationEditorScreen$Preview)obj).state130, "jitterShape") == 0) {
                    double obj26 = ((RotationEditorScreen$Preview)obj).count293;
                    double pi2 = Math.PI;
                    double d4 = obj26 * pi2 * 2.0;
                    double d5 = i10 * 4.0;
                    double d6 = d4 / d5;
                    float f64 = (float)Math.sin(d6);
                    float f65 = f60 * f64;
                    ((RotationEditorScreen$Preview)obj).ratio599 = f65;
                    float f66 = (float)Math.sin(d6 * 1.37 + 1.1);
                    float f67 = f63 * f66;
                    ((RotationEditorScreen$Preview)obj).ratio600 = f67;
                } else if (((RotationEditorScreen$Preview)obj).count293 % i10 == 0) {
                    float obj27 = (float)((RotationEditorScreen$Preview)obj).random1.nextGaussian();
                    float f68 = f60 * obj27 * 0.6F;
                    ((RotationEditorScreen$Preview)obj).ratio599 = f68;
                    float f69 = (float)((RotationEditorScreen$Preview)obj).random1.nextGaussian();
                    float f70 = f63 * f69 * 0.6F;
                    ((RotationEditorScreen$Preview)obj).ratio600 = f70;
                }

                int obj28 = CustomRotationProfile.choiceImpl(((RotationEditorScreen$Preview)obj).state130, "jitterShape");
                float f71;
                if (obj28 == 2) {
                    f71 = 1.0F;
                } else {
                    float obj29 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "jitterSmooth") / 100.0F * 0.85F;
                    f71 = 1.0F - obj29;
                }

                float obj30 = ((RotationEditorScreen$Preview)obj).ratio597;
                float f72 = ((RotationEditorScreen$Preview)obj).ratio599;
                float f73 = ((RotationEditorScreen$Preview)obj).ratio597;
                float f74 = (f72 - f73) * f71;
                float f75 = obj30 + f74;
                ((RotationEditorScreen$Preview)obj).ratio597 = f75;
                float f76 = ((RotationEditorScreen$Preview)obj).ratio598;
                float f77 = ((RotationEditorScreen$Preview)obj).ratio600;
                float f78 = ((RotationEditorScreen$Preview)obj).ratio598;
                float f79 = (f77 - f78) * f71;
                float f80 = f76 + f79;
                ((RotationEditorScreen$Preview)obj).ratio598 = f80;
                float f81 = ((RotationEditorScreen$Preview)obj).ratio597;
                f25 += f81;
                float f82 = ((RotationEditorScreen$Preview)obj).ratio598;
                f26 += f82;
            }

            if (CustomRotationProfile.enabledImpl(((RotationEditorScreen$Preview)obj).state130, "tremor")) {
                float obj31 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "tremorAmount");
                float f83 = ratio584;
                float f84 = obj31 * f83;
                float f85 = (float)((RotationEditorScreen$Preview)obj).random1.nextGaussian();
                float f86 = f84 * f85 * 0.5F;
                f25 += f86;
                float f87 = (float)((RotationEditorScreen$Preview)obj).random1.nextGaussian();
                float f88 = f84 * f87 * 0.5F;
                f26 += f88;
            }

            if (CustomRotationProfile.enabledImpl(((RotationEditorScreen$Preview)obj).state130, "drift")) {
                float obj32 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "driftAmount");
                float f89 = ratio584;
                float f90 = obj32 * f89;
                double d7 = ((RotationEditorScreen$Preview)obj).count293 * 0.05;
                double d8 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "driftSpeed");
                double d9 = d7 * d8 / 20.0;
                float f91 = (float)Math.sin(d9);
                float f92 = f90 * f91;
                f25 += f92;
                float f93 = f90 * 0.6F;
                float f94 = (float)Math.cos(d9 * 0.73);
                float f95 = f93 * f94;
                f26 += f95;
            }

            float obj33 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "maxYaw");
            float f96 = ratio584;
            float f97 = obj33 * f96;
            float f98 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "maxPitch");
            float f99 = ratio584;
            float f100 = f98 * f99;
            float f101 = ((RotationEditorScreen$Preview)obj).ratio589;
            float f102 = f25 - f101;
            float f103 = ((RotationEditorScreen$Preview)obj).ratio590;
            float f104 = f26 - f103;
            int i11 = f97 != 0.0F ? (!Float.isNaN(f97) && !Float.isNaN(0.0F) ? Float.compare(f97, 0.0F) : -1) : 0;
            if (i11 > 0) {
                float obj34 = -f97;
                float f105 = Math.min(f97, f102);
                f102 = Math.max(obj34, f105);
            }

            int obj35 = f100 != 0.0F ? (!Float.isNaN(f100) && !Float.isNaN(0.0F) ? Float.compare(f100, 0.0F) : -1) : 0;
            if (obj35 > 0) {
                float obj36 = -f100;
                float f106 = Math.min(f100, f104);
                f104 = Math.max(obj36, f106);
            }

            float obj37 = ((RotationEditorScreen$Preview)obj).ratio589 + f102;
            ((RotationEditorScreen$Preview)obj).ratio589 = obj37;
            float f107 = ((RotationEditorScreen$Preview)obj).ratio590 + f104;
            ((RotationEditorScreen$Preview)obj).ratio590 = f107;
        }
    }

    public static void execStep212(Object obj) {
        double obj2 = ((RotationEditorScreen$Preview)obj).random1.nextDouble();
        double pi = Math.PI;
        double d = obj2 * pi * 2.0;
        double d2 = ((RotationEditorScreen$Preview)obj).random1.nextDouble() * 70.0;
        double d3 = 150.0 + d2;
        float f = calcScalar90(obj);
        float f2 = calcScalar46(obj);
        double d4 = f;
        double d5 = Math.cos(d) * d3;
        float f3 = (float)(d4 + d5);
        ((RotationEditorScreen$Preview)obj).ratio591 = f3;
        ((RotationEditorScreen$Preview)obj).ratio589 = f3;
        double d6 = f2;
        double d7 = Math.sin(d) * d3 * 0.7;
        float f4 = (float)(d6 + d7);
        ((RotationEditorScreen$Preview)obj).ratio592 = f4;
        ((RotationEditorScreen$Preview)obj).ratio590 = f4;
        float f5 = ((RotationEditorScreen$Preview)obj).ratio589;
        float f6 = ((RotationEditorScreen$Preview)obj).ratio590;
        execStep232(obj, f5, f6);
    }

    public static void execStep232(Object obj, float f, float f2) {
        ((RotationEditorScreen$Preview)obj).ratio587 = f;
        ((RotationEditorScreen$Preview)obj).ratio588 = f2;
        ((RotationEditorScreen$Preview)obj).enabled102 = false;
        ((RotationEditorScreen$Preview)obj).enabled103 = false;
        ((RotationEditorScreen$Preview)obj).count290 = 0;
        ((RotationEditorScreen$Preview)obj).ratio593 = 0.0F;
        float f3 = CustomRotationProfile.valueImpl(((RotationEditorScreen$Preview)obj).state130, 0.0F);
        float f4 = ((RotationEditorScreen$Preview)obj).ratio587;
        float f5 = calcScalar90(obj);
        double d = f4 - f5;
        float f6 = ((RotationEditorScreen$Preview)obj).ratio588;
        float f7 = calcScalar46(obj);
        double d2 = f6 - f7;
        float f8 = (float)Math.hypot(d, d2);
        float f9 = Math.abs(f3);
        int i = f9 != 0.5F ? (!Float.isNaN(f9) && !Float.isNaN(0.5F) ? Float.compare(f9, 0.5F) : 1) : 0;
        float f10;
        if (i < 0) {
            f10 = ratio584;
        } else {
            f10 = f8 / f3;
        }

        ((RotationEditorScreen$Preview)obj).ratio594 = f10;
    }

    public static float calcScalar46(Object obj) {
        Object obj2 = ((RotationEditorScreen$Preview)obj).state131;
        float f;
        if (obj2 == null) {
            f = RotationEditorScreen.calcScalar51(((RotationEditorScreen$Preview)obj).this$0);
        } else {
            RotationEditorScreen obj3 = ((RotationEditorScreen$Preview)obj).this$0;
            Object obj4 = ((RotationEditorScreen$Preview)obj).state131;
            float f2 = RotationEditorScreen.calcScalar137(obj3, obj4);
            float f3 = ((RotationEditorScreen$Preview)obj).ratio586;
            f = f2 + f3;
        }

        return f;
    }

    public static void execStep399(Object obj, float f, float f2) {
        int obj2 = ((RotationEditorScreen$Preview)obj).count291 + 1;
        ((RotationEditorScreen$Preview)obj).count291 = obj2;
        List list = ((RotationEditorScreen$Preview)obj).entries50;
        float[] floats = new float[3];
        float f3 = ((RotationEditorScreen$Preview)obj).ratio589;
        floats[0] = f3;
        float f4 = ((RotationEditorScreen$Preview)obj).ratio590;
        floats[1] = f4;
        floats[2] = 0.0F;
        list.add(floats);
        ((RotationEditorScreen$Preview)obj).enabled102 = true;
        ((RotationEditorScreen$Preview)obj).count290 = 0;
        float hitT = ((CustomRotationProfile)((RotationEditorScreen$Preview)obj).state130).hitT;
        ((RotationEditorScreen$Preview)obj).ratio593 = hitT;
        int i = CustomRotationProfile.choiceImpl(((RotationEditorScreen$Preview)obj).state130, "awaySide");
        double d = Math.toRadians(CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "awayTilt"));
        double d2 = ((RotationEditorScreen$Preview)obj).random1.nextGaussian();
        double d3 = d * d2;
        switch (i) {
            case 1:
                float obj3 = -1.0F;
                ((RotationEditorScreen$Preview)obj).ratio595 = obj3;
                ((RotationEditorScreen$Preview)obj).ratio596 = 0.0F;
                break;
            case 2:
                ((RotationEditorScreen$Preview)obj).ratio595 = 1.0F;
                ((RotationEditorScreen$Preview)obj).ratio596 = 0.0F;
                break;
            case 3:
                ((RotationEditorScreen$Preview)obj).ratio595 = 0.0F;
                float f5 = -1.0F;
                ((RotationEditorScreen$Preview)obj).ratio596 = f5;
                break;
            case 4:
                ((RotationEditorScreen$Preview)obj).ratio595 = 0.0F;
                ((RotationEditorScreen$Preview)obj).ratio596 = 1.0F;
                break;
            default:
                boolean obj4 = ((RotationEditorScreen$Preview)obj).random1.nextBoolean();
                byte b;
                if (obj4) {
                    b = 1;
                } else {
                    b = -1;
                }

                float obj5 = b;
                float f6 = (float)Math.cos(d3);
                float f7 = obj5 * f6;
                ((RotationEditorScreen$Preview)obj).ratio595 = f7;
                float f8 = (float)Math.sin(d3);
                ((RotationEditorScreen$Preview)obj).ratio596 = f8;
        }
    }

    public static float calcScalar90(Object obj) {
        Object obj2 = ((RotationEditorScreen$Preview)obj).state131;
        float f;
        if (obj2 == null) {
            f = RotationEditorScreen.calcScalar40(((RotationEditorScreen$Preview)obj).this$0);
        } else {
            RotationEditorScreen obj3 = ((RotationEditorScreen$Preview)obj).this$0;
            Object obj4 = ((RotationEditorScreen$Preview)obj).state131;
            float f2 = CustomRotationProfile.AimPoint.calcScalar78(obj3, obj4);
            float f3 = ((RotationEditorScreen$Preview)obj).ratio585;
            f = f2 + f3;
        }

        return f;
    }

    public static float calcScalar108(Object obj, float f) {
        float obj2 = Math.min(1.0F, f);
        float f2 = Math.max(0.0F, obj2);
        float f3 = f2 * f2;
        float f4 = 2.0F * f2;
        float f5 = 3.0F - f4;
        return f3 * f5;
    }

    public static void execStep809(Object obj) {
        double obj2 = Math.sqrt(((RotationEditorScreen$Preview)obj).random1.nextDouble());
        double spread = ((CustomRotationProfile.AimPoint)((RotationEditorScreen$Preview)obj).state131).spread;
        double d = obj2 * spread;
        double d2 = CustomRotationProfile.getImpl(((RotationEditorScreen$Preview)obj).state130, "spreadScale");
        double d3 = d * d2 / 100.0 * 230.0;
        double d4 = ((RotationEditorScreen$Preview)obj).random1.nextDouble();
        double pi = Math.PI;
        double d5 = d4 * pi * 2.0;
        float f = (float)(Math.cos(d5) * d3);
        ((RotationEditorScreen$Preview)obj).ratio585 = f;
        float f2 = (float)(Math.sin(d5) * d3);
        ((RotationEditorScreen$Preview)obj).ratio586 = f2;
    }

    public static void execStep883(Object obj) {
        Object obj2 = obj;
        Object obj3 = ((RotationEditorScreen$Preview)obj).state130;
        int i = RotationEditorScreen.readValue961(((RotationEditorScreen$Preview)obj).this$0);
        Object obj4 = CustomRotationProfile.effectivePointsImpl(obj3, i);
        if (((List)obj4).isEmpty()) {
            ((RotationEditorScreen$Preview)obj).state131 = null;
        } else {
            label74: {
                int obj5 = CustomRotationProfile.choiceImpl(((RotationEditorScreen$Preview)obj).state130, "pick");
                float f6;
                Iterator it;
                switch (obj5) {
                    case 1:
                        int obj6 = ((RotationEditorScreen$Preview)obj).count294 + 1;
                        int i2 = ((List)obj4).size();
                        int i3 = obj6 % i2;
                        ((RotationEditorScreen$Preview)obj).count294 = i3;
                        int i4 = ((RotationEditorScreen$Preview)obj).count294;
                        Object obj7 = ((List)obj4).get(i4);
                        CustomRotationProfile.AimPoint aimPoint = (CustomRotationProfile.AimPoint)obj7;
                        ((RotationEditorScreen$Preview)obj).state131 = aimPoint;
                        break label74;
                    case 2:
                        Object first = ((List)obj4).getFirst();
                        CustomRotationProfile.AimPoint aimPoint2 = (CustomRotationProfile.AimPoint)first;
                        float maxValue = Float.MAX_VALUE;

                        for (Object obj8 : (List)obj4) {
                            CustomRotationProfile.AimPoint obj9 = (CustomRotationProfile.AimPoint)obj8;
                            float f = CustomRotationProfile.AimPoint.calcScalar78(((RotationEditorScreen$Preview)obj2).this$0, obj9);
                            float f2 = ((RotationEditorScreen$Preview)obj2).ratio589;
                            double d = f - f2;
                            float f3 = RotationEditorScreen.calcScalar137(((RotationEditorScreen$Preview)obj2).this$0, obj9);
                            float f4 = ((RotationEditorScreen$Preview)obj2).ratio590;
                            double d2 = f3 - f4;
                            float f5 = (float)Math.hypot(d, d2);
                            int i5 = f5 != maxValue ? (!Float.isNaN(f5) && !Float.isNaN(maxValue) ? Float.compare(f5, maxValue) : 1) : 0;
                            if (i5 < 0) {
                                maxValue = f5;
                                aimPoint2 = obj9;
                            }
                        }

                        ((RotationEditorScreen$Preview)obj2).state131 = aimPoint2;
                        break label74;
                    case 3:
                        Random obj10 = ((RotationEditorScreen$Preview)obj).random1;
                        int i6 = ((List)obj4).size();
                        int i7 = obj10.nextInt(i6);
                        Object obj11 = ((List)obj4).get(i7);
                        CustomRotationProfile.AimPoint aimPoint3 = (CustomRotationProfile.AimPoint)obj11;
                        ((RotationEditorScreen$Preview)obj).state131 = aimPoint3;
                        break label74;
                    default:
                        f6 = 0.0F;
                        it = ((List)obj4).iterator();
                }

                while (it.hasNext()) {
                    Object obj12 = it.next();
                    float weight2 = ((CustomRotationProfile.AimPoint)obj12).weight;
                    f6 += weight2;
                }

                float obj13 = ((RotationEditorScreen$Preview)obj).random1.nextFloat() * f6;
                Object last = ((List)obj4).getLast();
                CustomRotationProfile.AimPoint aimPoint4 = (CustomRotationProfile.AimPoint)last;
                ((RotationEditorScreen$Preview)obj).state131 = aimPoint4;

                for (Object obj14 : (List)obj4) {
                    CustomRotationProfile.AimPoint obj15 = (CustomRotationProfile.AimPoint)obj14;
                    float weight = obj15.weight;
                    obj13 -= weight;
                    int i8 = obj13 != 0.0F ? (!Float.isNaN(obj13) && !Float.isNaN(0.0F) ? Float.compare(obj13, 0.0F) : 1) : 0;
                    if (i8 <= 0) {
                        ((RotationEditorScreen$Preview)obj).state131 = obj15;
                        break;
                    }
                }
            }

            execStep809(obj2);
        }
    }

    static {
        float obj = (float)Math.tan(Math.toRadians(1.0)) * 3.0F * 230.0F;
        ratio584 = obj;
    }
}
