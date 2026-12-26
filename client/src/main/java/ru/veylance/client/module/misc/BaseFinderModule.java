package ru.veylance.client.module.misc;
import ru.veylance.client.module.ActionSetting;
import ru.veylance.client.util.AnarchyServerContext;
import ru.veylance.client.util.BaseDataset;
import ru.veylance.client.gui.BaseFinderScreen;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.util.ContainerItemIcons;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.util.WaypointManager;
import ru.veylance.client.gui.WidgetDrawing;
import ru.veylance.client.util.WorldProjection;

import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3x2fStack;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.Exceptions;

public final class BaseFinderModule extends ClientModule {
    private static final Object state294;
    private static final String label337 = "/assets/veylance/data/bases.json";
    private static final int count737 = 10;
    private static final int count738 = 25;
    private static final int count739 = 6;
    private static final int count740 = 16102724;
    private static final int count741 = 7268264;
    private static final float ratio1281 = 11.5F;
    private static final float ratio1282 = 10.0F;
    private static final float ratio1283 = 10.0F;
    private static final float ratio1284 = 14.0F;
    private static final float ratio1285 = 7.0F;
    private static final float ratio1286 = 1.2F;
    private static final float ratio1287 = 22.0F;
    private static final Object state295;
    private static final int[][] countArray32;
    private final KeyBindSetting guiBindSetting;
    private final ActionSetting openGuiSetting;
    private final BooleanSetting boxesSetting;
    private final WorldProjection worldProjection1;
    private final Vector3f vector3f12;
    private volatile Object state296;
    private volatile Object state297;
    private volatile int count742;
    private Object state298;
    private int count743;
    private int count744;
    private int count745;
    private List entries88;

    public BaseFinderModule() {
        super("basefinder", "BaseFinder", ModuleCategory.MISC, "hud-compass", 0.0F, false);
        this.guiBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("guiBind", "Открыть список баз"));
        Runnable task = resolveRunnable173(this);
        this.openGuiSetting = (ActionSetting)this.addSetting(
            new ActionSetting("openGui", "Список баз", "Все базы из файла, поиск по нику и анархии", "pin", task)
        );
        this.boxesSetting = (BooleanSetting)this.addSetting(new BooleanSetting("boxes", "Подсветка блока", true));
        this.worldProjection1 = new WorldProjection();
        this.vector3f12 = new Vector3f();
        this.count743 = -1;
        this.count745 = -1;
        List list = List.of();
        this.entries88 = list;
    }

    public List resolveList21() {
        return (List)resolveObject105(this);
    }

    public String resolveLabel43() {
        return (String)resolveObject563(this);
    }

    public int computeIndex93() {
        return runStep283(this);
    }

    public static int computeIndex92() {
        return runStep178();
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        execStep170(instance);
        ((BaseFinderModule)instance).count745 = -1;
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    private void load() {
        loadImpl(this);
    }

    private void openFromMenu() {
        Object instance = this;
        Minecraft minecraft = Minecraft.getInstance();
        execStep170(instance);
        Runnable task = resolveRunnable170((BaseFinderModule)instance, minecraft);
        minecraft.execute(task);
        }

    public void update86(Minecraft var1_arg, int i, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (!UnhookModule.check149() && i2 == 1 && KeybindNames.isValidBind(i)) {
            if (((BaseFinderModule)obj).guiBindSetting.getKeyCode() >= 0) {
                int keyCode = ((BaseFinderModule)obj).guiBindSetting.getKeyCode();
                if (i == keyCode) {
                    if (((Minecraft)obj2).player != null
                        && ((Minecraft)obj2).level != null
                        && !((Minecraft)obj2).isPaused()
                        && ((Minecraft)obj2).isWindowActive()) {
                        Screen obj3 = ((Minecraft)obj2).gui.screen();
                        boolean flag = obj3 instanceof BaseFinderScreen;
                        if (flag) {
                            BaseFinderScreen obj4 = (BaseFinderScreen)obj3;
                            if (!BaseFinderScreen.runStep65(obj4)) {
                                BaseFinderScreen.onCloseImpl(obj4);
                            }

                            return;
                        }

                        if (((Minecraft)obj2).gui.screen() == null && ((Minecraft)obj2).gui.overlay() == null) {
                            execStep170(obj);
                            Gui gui = ((Minecraft)obj2).gui;
                            BaseFinderScreen baseFinderScreen = new BaseFinderScreen((BaseFinderModule)obj);
                            gui.setScreen(baseFinderScreen);
                        }

                        return;
                    }

                    return;
                }
            }
        }
        }

    public BaseDataset.Base resolveBase(List list) {
        return (BaseDataset.Base)resolveObject211(this, list);
    }

    public static boolean check122(BaseDataset.Base base) {
        return runStep288(base);
    }

    public static boolean check123(BaseDataset.Base var0_arg) {
        Object obj = var0_arg;
        String str = WaypointManager.currentServer();
        if (str == null) {
            return false;
        }

        int anarchyResult = BaseDataset.Base.anarchyImpl(obj);
        int i = runStep178();
        if (anarchyResult != i) {
            return false;
        }

        WaypointManager instance = WaypointManager.INSTANCE;
        Object nickResult = BaseDataset.Base.nickImpl(obj);
        int i2 = BaseDataset.Base.runStep60(obj);
        int i3 = BaseDataset.Base.runStep230(obj);
        int i4 = BaseDataset.Base.runStep242(obj);
        Object worldResult = BaseDataset.Base.worldImpl(obj);
        WaypointManager.Point point = new WaypointManager.Point((String)nickResult, i2, i3, i4, true, str, (String)worldResult);
        instance.setGps(point);
        return true;
        }

    public void process178(LevelRenderContext var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (((BaseFinderModule)obj).isEnabled()) {
            Object boxesValue = ((BaseFinderModule)obj).boxesSetting.getValue();
            if ((Boolean)boxesValue && !((BaseFinderModule)obj).entries88.isEmpty()) {
                Vec3 pos = ((LevelRenderContext)obj2).levelState().cameraRenderState.pos;
                List list = ((BaseFinderModule)obj).entries88;
                double x = pos.x;
                double y = pos.y;
                double z = pos.z;
                double positiveInfinity = Double.POSITIVE_INFINITY;
                List list2 = ((BaseFinderModule)obj).entries88;
                Object obj3 = resolveObject211(obj, list2);
                List list3 = BaseDataset.nearest(list, x, y, z, positiveInfinity, 25, (BaseDataset.Base)obj3);
                if (list3.isEmpty()) {
                    return;
                }

                int obj4 = list3.size() * 24 * 3;
                float[] floats = new float[obj4];
                int i = list3.size() * 24 * 2;
                float[] floats2 = new float[i];
                int i2 = list3.size() * 24;
                int[] ints = new int[i2];
                float f = (float)Math.sin(System.nanoTime() / 2.2E8);
                float f2 = 0.5F * f;
                float f3 = 0.5F + f2;
                float f4 = 0.22F * f3;
                float f5 = 0.78F + f4;
                int i3 = 0;

                for (Object obj5 : list3) {
                    BaseDataset.Base obj6 = (BaseDataset.Base)obj5;
                    float f6 = 0.55F * f5;
                    boolean flag = runStep288(obj6);
                    int i4;
                    if (flag) {
                        i4 = 7268264;
                    } else {
                        i4 = 16102724;
                    }

                    int obj7 = RenderColors.withOpacity(f6, i4);
                    double d = BaseDataset.Base.runStep60(obj6);
                    double x2 = pos.x;
                    double d2 = d - x2 - 0.02;
                    double d3 = BaseDataset.Base.runStep230(obj6);
                    double y2 = pos.y;
                    double d4 = d3 - y2 - 0.02;
                    double d5 = BaseDataset.Base.runStep242(obj6);
                    double z2 = pos.z;
                    double d6 = d5 - z2 - 0.02;
                    i3 = calcNum167(floats, floats2, ints, i3, d2, d4, d6, 1.04, obj7);
                }

                SubmitNodeCollector obj8 = ((LevelRenderContext)obj2).submitNodeCollector();
                PoseStack poseStack2 = ((LevelRenderContext)obj2).poseStack();
                RenderType renderType = ClientRenderTypes.glowCubeThrough();
                ClientRenderTypes.submitQuads(obj8, poseStack2, renderType, floats, floats2, ints, 0, i3);
                return;
            }
        }
        }

    public void render160(GuiGraphicsExtractor var1_arg, DeltaTracker var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = obj;
        Object obj5 = obj2;
        if (((BaseFinderModule)obj).isEnabled() && !((BaseFinderModule)obj).entries88.isEmpty()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level != null && minecraft.player != null) {
                WorldProjection obj6 = ((BaseFinderModule)obj).worldProjection1;
                int i = ((GuiGraphicsExtractor)obj2).guiWidth();
                int i2 = ((GuiGraphicsExtractor)obj2).guiHeight();
                if (obj6.capture(minecraft, i, i2)) {
                    Vec3 obj7 = minecraft.gameRenderer.mainCamera().position();
                    List list = ((BaseFinderModule)obj).entries88;
                    Object obj8 = resolveObject211(obj, list);
                    List list2 = ((BaseFinderModule)obj).entries88;
                    double x = obj7.x;
                    double y = obj7.y;
                    double z = obj7.z;
                    double positiveInfinity = Double.POSITIVE_INFINITY;
                    List list3 = BaseDataset.nearest(list2, x, y, z, positiveInfinity, 25, (BaseDataset.Base)obj8);
                    int i3 = ((GuiGraphicsExtractor)obj2).guiWidth();
                    int i4 = ((GuiGraphicsExtractor)obj2).guiHeight();
                    float f = HudRenderer.scale(i3, i4);
                    int i5 = list3.size();

                    for (int i6 = i5 - 1; i6 >= 0; i6--) {
                        Object obj9 = list3.get(i6);
                        BaseDataset.Base base = (BaseDataset.Base)obj9;
                        boolean flag;
                        boolean flag2;
                        if (base == obj8) {
                            flag = true;
                            flag2 = true;
                        } else {
                            flag = false;
                            flag2 = false;
                        }

                        double obj10;
                        if (flag2) {
                            obj10 = BaseDataset.Base.runStep230(base) + 1.2F;
                        } else {
                            obj10 = BaseDataset.Base.runStep230(base) + 0.5;
                        }

                        WorldProjection obj11 = ((BaseFinderModule)obj4).worldProjection1;
                        double d = BaseDataset.Base.runStep60(base) + 0.5;
                        double d2 = BaseDataset.Base.runStep242(base) + 0.5;
                        Vector3f vector3f = ((BaseFinderModule)obj4).vector3f12;
                        if (obj11.project(d, obj10, d2, vector3f)) {
                            WorldProjection obj12 = ((BaseFinderModule)obj4).worldProjection1;
                            double d3 = BaseDataset.Base.runStep60(base) + 0.5;
                            double d4 = BaseDataset.Base.runStep230(base) + 0.5;
                            double d5 = BaseDataset.Base.runStep242(base) + 0.5;
                            float f2 = (float)Math.sqrt(obj12.distanceSquared(d3, d4, d5));
                            execStep283(obj4, obj5, base, f2, f, flag);
                            ((GuiGraphicsExtractor)obj5).nextStratum();
                        }
                    }
                }
            }
        }
        }

    private void lmb_openFromMenu_0(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Gui gui = ((Minecraft)obj2).gui;
        BaseFinderScreen baseFinderScreen = new BaseFinderScreen((BaseFinderModule)obj);
        gui.setScreen(baseFinderScreen);
        }

    private static Runnable resolveRunnable173(BaseFinderModule baseFinderModule) {
        return makeReturn280(baseFinderModule);
    }

    private static Runnable resolveRunnable248(BaseFinderModule baseFinderModule) {
        return makeReturn281(baseFinderModule);
    }

    private static Runnable resolveRunnable170(BaseFinderModule baseFinderModule, Minecraft mc) {
        return makeReturn282(baseFinderModule, mc);
    }

    public static void loadImpl(Object instance) {
        Object obj = instance;

        try (InputStream resourceAsStream = BaseFinderModule.class.getResourceAsStream("/assets/veylance/data/bases.json")) {
            if (resourceAsStream == null) {
                throw Exceptions.rethrow(new IOException("the bundled base list is missing from the jar"));
            }

            Charset utf8 = StandardCharsets.UTF_8;
            BaseDataset.Result result = BaseDataset.parse(new InputStreamReader(resourceAsStream, utf8));
            execStep798(obj, result);
        } catch (Throwable failure3) {
            if (!(failure3 instanceof Exception ex)) {
                throw Exceptions.rethrow(failure3);
            }

            ((Logger)state294).warn("Unable to read the bundled base list", ex);
            String message = ex.getMessage();
            String str;
            if (message == null) {
                str = ex.getClass().getSimpleName();
            } else {
                str = ex.getMessage();
            }

            ((BaseFinderModule)instance).state297 = str;
        }

    }

    public static void onDisableImpl(Object instance) {
        List obj = List.of();
        ((BaseFinderModule)instance).entries88 = obj;
        ((BaseFinderModule)instance).count743 = -1;
    }

    public static void tickImpl(Object instance, Object obj) {
        execStep170(instance);
        int i = ((BaseFinderModule)instance).count744 + 1;
        ((BaseFinderModule)instance).count744 = i;
        if (i < 10) {
            int obj2 = ((BaseFinderModule)instance).count745;
            int i2 = ((BaseFinderModule)instance).count742;
            if (obj2 == i2) {
                return;
            }
        }

        ((BaseFinderModule)instance).count744 = 0;
        int i3 = ((BaseFinderModule)instance).count742;
        ((BaseFinderModule)instance).count745 = i3;
        Object obj3 = ((BaseFinderModule)instance).state296;
        int i4 = runStep178();
        ((BaseFinderModule)instance).count743 = i4;
        String str = WaypointManager.currentDimension();
        List list;
        if (obj3 != null && ((Minecraft)obj).player != null) {
            Object basesResult = BaseDataset.Result.basesImpl(obj3);
            int i5 = ((BaseFinderModule)instance).count743;
            list = BaseDataset.at((List)basesResult, i5, str);
        } else {
            list = List.of();
        }

        ((BaseFinderModule)instance).entries88 = list;
    }

    public static Object resolveObject105(Object obj) {
        execStep170(obj);
        Object obj2 = ((BaseFinderModule)obj).state296;
        Object obj3;
        if (obj2 == null) {
            obj3 = null;
        } else {
            obj3 = BaseDataset.Result.basesImpl(obj2);
        }

        return obj3;
    }

    public static int runStep178() {
        if (Minecraft.getInstance().level == null) {
            return -1;
        }

        int obj = AnarchyServerContext.anarchy();
        return obj >= 1 && obj <= 99999 ? obj : -1;
    }

    public static Object resolveObject211(Object obj, Object obj2) {
        WaypointManager.Point obj3 = WaypointManager.INSTANCE.gps();
        if (obj3 == null) {
            return null;
        }

        for (Object obj4 : (List)obj2) {
            BaseDataset.Base obj5 = (BaseDataset.Base)obj4;
            boolean flag = WaypointManager.Point.evalCheck253(obj5, obj3);
            if (flag) {
                return obj5;
            }
        }

        return null;
    }

    public static boolean runStep288(Object obj) {
        WaypointManager.Point obj2 = WaypointManager.INSTANCE.gps();
        return obj2 != null && WaypointManager.Point.evalCheck253(obj, obj2);
    }

    public static Object resolveObject563(Object obj) {
        return ((BaseFinderModule)obj).state297;
    }

    public static int runStep283(Object obj) {
        return ((BaseFinderModule)obj).count742;
    }

    public static void execStep170(Object obj) {
        if (((BaseFinderModule)obj).state298 == null) {
            CompletableFuture obj2 = CompletableFuture.runAsync(resolveRunnable248((BaseFinderModule)obj));
            ((BaseFinderModule)obj).state298 = obj2;
        }
    }

    public static void execStep283(Object obj, Object obj2, Object obj3, float f, float f2, boolean flag) {
        Object obj4 = obj2;
        boolean flag2 = flag;
        String str = BaseDataset.formatDistance(f);
        FontRenderer.Face face = UiDrawing.face16;
        Object nickResult = BaseDataset.Base.nickImpl(obj3);
        float f3 = UiDrawing.width(face, (String)nickResult, 11.5F);
        float f4 = UiDrawing.width(UiDrawing.face15, str, 10.0F);
        Object contentsResult = BaseDataset.Base.contentsImpl(obj3);
        int i = Math.min(((List)contentsResult).size(), 6);
        float f5 = 0.0F;

        for (int i2 = 0; i2 < i; i2++) {
            Object obj5 = ((List)contentsResult).get(i2);
            float f6 = UiDrawing.calcScalar13((BaseDataset.Content)obj5);
            float f7;
            if (i2 > 0) {
                f7 = 7.0F;
            } else {
                f7 = 0.0F;
            }

            float obj6 = f6 + f7;
            f5 += obj6;
        }

        int obj7 = ((List)contentsResult).size();
        String str2;
        if (obj7 > i) {
            int obj8 = ((List)contentsResult).size() - i;
            str2 = ("+" + obj8);
        } else {
            str2 = null;
        }

        if (str2 != null) {
            float obj9 = UiDrawing.width(UiDrawing.face15, str2, 10.0F);
            float f8 = 7.0F + obj9;
            f5 += f8;
        }

        float obj10 = Math.max(f3 + 7.0F + f4, f5) + 16.0F;
        float f9;
        if (i > 0) {
            f9 = 38.0F;
        } else {
            f9 = 21.0F;
        }

        float obj11 = f / 700.0F;
        float f10 = Mth.clamp(1.05F - obj11, 0.7F, 1.0F);
        float f11 = f2 * f10;
        int i3;
        if (flag2) {
            i3 = 7268264;
        } else {
            i3 = 16102724;
        }

        int obj12 = 0xFF000000 | i3;
        ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
        if (flag2) {
            float obj13 = f / 500.0F;
            float f12 = Mth.clamp(1.1F - obj13, 0.72F, 1.0F);
            float f13 = f2 * f12 * 22.0F;
            Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
            float x = ((BaseFinderModule)obj).vector3f12.x;
            float f14 = ((BaseFinderModule)obj).vector3f12.y - f13;
            float f15 = 4.0F * f11;
            float f16 = f14 - f15;
            matrix3x2fStack.translate(x, f16);
        } else {
            Matrix3x2fStack obj14 = ((GuiGraphicsExtractor)obj2).pose();
            float x2 = ((BaseFinderModule)obj).vector3f12.x;
            float y = ((BaseFinderModule)obj).vector3f12.y;
            float f17 = 9.0F * f11;
            float f18 = y - f17;
            obj14.translate(x2, f18);
        }

        ((GuiGraphicsExtractor)obj2).pose().scale(f11, f11);
        float f19 = -obj10 / 2.0F;
        float f20 = -f9;
        WidgetDrawing.drawPanel((GuiGraphicsExtractor)obj2, f19, f20, obj10, f9, 7.0F);
        float f21 = -obj10 / 2.0F + 8.0F;
        FontRenderer.Face face2 = UiDrawing.face16;
        Object nickResult2 = BaseDataset.Base.nickImpl(obj3);
        float f22 = -f9 + 10.5F;
        int i4;
        if (flag2) {
            i4 = obj12;
        } else {
            i4 = -1;
        }

        UiDrawing.text((GuiGraphicsExtractor)obj2, face2, (String)nickResult2, f21, f22, 11.5F, i4);
        FontRenderer.Face face3 = UiDrawing.face15;
        float f23 = f21 + f3 + 7.0F;
        float f24 = -f9 + 10.5F;
        UiDrawing.text((GuiGraphicsExtractor)obj2, face3, str, f23, f24, 10.0F, -5657674);
        float f25 = -11.0F;

        for (int i5 = 0; i5 < i; i5++) {
            Object obj15 = ((List)contentsResult).get(i5);
            BaseDataset.Content content = (BaseDataset.Content)obj15;
            ItemStack stack = ContainerItemIcons.icon((String)BaseDataset.Content.nameImpl(content));
            if (i5 > 0) {
                f21 += 7.0F;
            }

            if (!stack.isEmpty()) {
                float obj16 = f25 - 7.0F;
                HudDrawing.item((GuiGraphicsExtractor)obj4, stack, f21, obj16, 14.0F);
                f21 += 16.0F;
                if (BaseDataset.Content.countImpl(content) > 0) {
                    FontRenderer.Face obj17 = UiDrawing.face15;
                    String str3 = Integer.toString(BaseDataset.Content.countImpl(content));
                    float f26 = UiDrawing.text((GuiGraphicsExtractor)obj4, obj17, str3, f21, f25, 10.0F, -1775890);
                    f21 += f26;
                }
            } else {
                FontRenderer.Face obj18 = UiDrawing.face15;
                Object obj19 = resolveObject721(content);
                float f27 = UiDrawing.text((GuiGraphicsExtractor)obj4, obj18, (String)obj19, f21, f25, 10.0F, -1775890);
                f21 += f27;
            }
        }

        if (str2 != null) {
            FontRenderer.Face obj20 = UiDrawing.face15;
            float f28 = f21 + 7.0F;
            UiDrawing.text((GuiGraphicsExtractor)obj4, obj20, str2, f28, f25, 10.0F, -5657674);
        }

        if (!flag2) {
            Object obj21 = state295;
            float f29 = -0.75F;
            int i6 = obj12 & 16777215 | -1442840576;
            ((GuiShapeRenderer)obj21).render191((GuiGraphicsExtractor)obj4, f29, 1.0F, 1.5F, 7.0F, 0.75F, i6);
            Object obj22 = state295;
            float f30 = -2.5F;
            ((GuiShapeRenderer)obj22).dot((GuiGraphicsExtractor)obj4, f30, 7.0F, 5.0F, obj12);
        }

        ((GuiGraphicsExtractor)obj4).pose().popMatrix();
    }

    public static void execStep798(Object obj, Object obj2) {
        ((BaseFinderModule)obj).state296 = obj2;
        ((BaseFinderModule)obj).state297 = null;
        int i = ((BaseFinderModule)obj).count742 + 1;
        ((BaseFinderModule)obj).count742 = i;
        if (BaseDataset.Result.skippedImpl(obj2) > 0) {
            Object obj3 = state294;
            Integer skippedResult = BaseDataset.Result.skippedImpl(obj2);
            ((Logger)obj3).warn("Base list: {} entries skipped as broken", skippedResult);
        }
    }

    public static int calcNum167(Object obj, Object obj2, Object obj3, int i, double d, double d2, double d3, double d4, int i2) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        int i3 = i;
        double d5 = d;
        double d6 = d2;
        double d7 = d3;
        double d8 = d4;
        int i4 = i2;
        int[][] ints = countArray32;
        int length = Array.getLength(ints);

        for (int i5 = 0; i5 < length; i5++) {
            Object obj7 = ((Object[])ints)[i5];

            for (int i6 = 0; i6 < 4; i6++) {
                int obj8 = ((int[])obj7)[i6];
                int i7 = i3 * 3;
                int i8 = obj8 & 4;
                double d9;
                if (i8 != 0) {
                    d9 = d5 + d8;
                } else {
                    d9 = d5;
                }

                float obj9 = (float)d9;
                ((float[])obj4)[i7] = obj9;
                int i9 = i3 * 3 + 1;
                int i10 = obj8 & 2;
                double d10;
                if (i10 != 0) {
                    d10 = d6 + d8;
                } else {
                    d10 = d6;
                }

                float obj10 = (float)d10;
                ((float[])obj4)[i9] = obj10;
                int i11 = i3 * 3 + 2;
                int i12 = obj8 & 1;
                double d11;
                if (i12 != 0) {
                    d11 = d7 + d8;
                } else {
                    d11 = d7;
                }

                float obj11 = (float)d11;
                ((float[])obj4)[i11] = obj11;
                int i13 = i3 * 2;
                float f;
                if (i6 != 1 && i6 != 2) {
                    f = 0.0F;
                } else {
                    f = 1.0F;
                }

                ((float[])obj5)[i13] = f;
                int i14 = i3 * 2 + 1;
                float f2;
                if (i6 >= 2) {
                    f2 = 1.0F;
                } else {
                    f2 = 0.0F;
                }

                ((float[])obj5)[i14] = f2;
                int i15 = i3++;
                ((int[])obj6)[i15] = i4;
            }
        }

        return i3;

    }

    public static Object resolveObject721(Object obj) {
        int countResult = BaseDataset.Content.countImpl(obj);
        Object obj2;
        if (countResult > 0) {
            Object nameResult = BaseDataset.Content.nameImpl(obj);
            int countResult2 = BaseDataset.Content.countImpl(obj);
            obj2 = (nameResult + " ×" + countResult2);
        } else {
            obj2 = BaseDataset.Content.nameImpl(obj);
        }

        return obj2;
    }

    public static Runnable makeReturn280(BaseFinderModule baseFinderModule) {
        return () -> { BaseFinderModule.writeValue400(baseFinderModule); };
    }

    public static Runnable makeReturn281(BaseFinderModule baseFinderModule) {
        return () -> { BaseFinderModule.writeValue401(baseFinderModule); };
    }

    public static Runnable makeReturn282(BaseFinderModule baseFinderModule, Minecraft mc) {
        return () -> { BaseFinderModule.writeValue402(baseFinderModule, mc); };
    }

    public static void writeValue400(BaseFinderModule baseFinderModule) {
        baseFinderModule.openFromMenu();
    }

    public static void writeValue401(BaseFinderModule baseFinderModule) {
        baseFinderModule.load();
    }

    public static void writeValue402(BaseFinderModule baseFinderModule, Minecraft mc) {
        baseFinderModule.lmb_openFromMenu_0(mc);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/basefinder");
        state294 = logger;
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        state295 = instance;
        int[][] ints = new int[6][];
        int[] ints2 = new int[]{0, 1, 3, 2};
        ((Object[])ints)[0] = ints2;
        int[] ints3 = new int[]{4, 6, 7, 5};
        ((Object[])ints)[1] = ints3;
        int[] ints4 = new int[]{0, 4, 5, 1};
        ((Object[])ints)[2] = ints4;
        int[] ints5 = new int[]{2, 3, 7, 6};
        ((Object[])ints)[3] = ints5;
        int[] ints6 = new int[]{0, 2, 6, 4};
        ((Object[])ints)[4] = ints6;
        int[] ints7 = new int[]{1, 5, 7, 3};
        ((Object[])ints)[5] = ints7;
        countArray32 = ints;
    }

}
