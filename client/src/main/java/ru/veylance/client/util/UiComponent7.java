package ru.veylance.client.util;
import ru.veylance.client.module.misc.AutoBuyModule;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.gui.WidgetDrawing;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import ru.veylance.mixin.AbstractContainerScreenAccessor1;

public final class UiComponent7 {
    private static final Object state95;
    private static final float ratio223 = 146.0F;
    private static final float ratio224 = 27.0F;
    private static final float ratio225 = 5.0F;
    private static final float ratio226 = 40.0F;
    private static final float ratio227 = 92.0F;
    private static final float ratio228 = 22.0F;
    private static final float ratio229 = 22.0F;
    private static final float ratio230 = 20.0F;
    private static final float ratio231 = 22.0F;
    private static final float ratio232 = 46.0F;
    private static final int count190 = 4577658;
    private static final int count191 = 16731486;
    private static final int count192 = 9141503;
    private static final int count193 = 16761421;
    private static final int count194 = 5941759;
    private static final int count195 = 1;
    private static final int count196 = 95;
    private static Object state96;
    private static long stamp59;
    private static float ratio233;
    private static float ratio234;
    private static float ratio235;
    private static float ratio236;
    private static float ratio237;
    private static float ratio238;
    private static float ratio239;
    private static float ratio240;
    private static float ratio241;
    private static float ratio242;
    private static float ratio243;
    private static boolean enabled64;
    private static double coord5;
    private static int count197;
    private static Object state97;
    private static Object state98;
    private static Object state99;
    private static Object state100;
    private static Object state101;
    private static float ratio244;
    private static float ratio245;
    private static float ratio246;
    private static float ratio247;
    private static float ratio248;
    private static final Object state102;
    private static final Object state103;
    private static final Object state104;

    private UiComponent7() {
    }

    public static void render44(Screen var0_arg, GuiGraphicsExtractor var1_arg, int i, int i2) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        AutoBuyManager instance = AutoBuyManager.INSTANCE;
        boolean flag = obj instanceof ContainerScreen;
        if (flag) {
            AbstractContainerMenu menu = ((ContainerScreen)obj).getMenu();
            boolean flag2 = menu instanceof ChestMenu;
            if (flag2) {
                ChestMenu obj3 = (ChestMenu)menu;
                if (obj3.getRowCount() == 6) {
                    long obj5;
                    boolean flag3;
                    label138: {
                        obj5 = System.nanoTime();
                        if (Long.compare(stamp59, 0L) != 0) {
                            long obj6 = stamp59;
                            if (Long.compare(obj5 - obj6, 300000000L) <= 0) {
                                flag3 = false;
                                break label138;
                            }
                        }

                        flag3 = true;
                    }

                    float obj7;
                    if (flag3) {
                        obj7 = 0.016F;
                    } else {
                        long obj8 = stamp59;
                        float f = (float)(obj5 - obj8) / 1.0E9F;
                        obj7 = Math.min(0.1F, f);
                    }

                    if (flag3) {
                        ratio243 = 0.0F;
                        ratio241 = 0.0F;
                        ratio240 = 0.0F;
                        ratio239 = 0.0F;
                        ratio237 = 0.0F;
                        ratio236 = 0.0F;
                        ratio235 = 0.0F;
                        ratio234 = 0.0F;
                        ratio233 = 0.0F;
                        boolean runningResult = AutoBuyManager.runningImpl(instance);
                        float f2;
                        if (runningResult) {
                            f2 = 1.0F;
                        } else {
                            f2 = 0.0F;
                        }

                        ratio238 = f2;
                        float f3 = -1.0F;
                        ratio242 = f3;
                        ratio248 = 0.0F;
                        ratio247 = 0.0F;
                        ratio246 = 0.0F;
                        ratio244 = 0.0F;
                        float f4 = -1.0F;
                        ratio245 = f4;
                        ((Map)state102).clear();
                        execStep528(instance);
                    }

                    stamp59 = obj5;
                    state96 = obj;
                    boolean flag4;
                    if (ModuleRegistry.evalCheck330()
                        && (AutoBuyManager.runningImpl(instance) || AutoBuyManager.parsingImpl(instance) || evalCheck233(obj3))) {
                        flag4 = true;
                    } else {
                        flag4 = false;
                    }

                    float obj9 = ratio233;
                    float f5;
                    if (flag4) {
                        f5 = 1.0F;
                    } else {
                        f5 = 0.0F;
                    }

                    float obj10 = UiDrawing.approach(obj9, f5, obj7, 9.0F);
                    ratio233 = obj10;
                    float f6 = ratio233;
                    int i3 = f6 != 0.005F ? (!Float.isNaN(f6) && !Float.isNaN(0.005F) ? Float.compare(f6, 0.005F) : 1) : 0;
                    if (i3 < 0) {
                        execStep528(instance);
                        state101 = null;
                        state100 = null;
                        state99 = null;
                        state98 = null;
                        state97 = null;
                        return;
                    }

                    AbstractContainerScreenAccessor1 obj11 = (AbstractContainerScreenAccessor1)obj;
                    float f7 = obj11.veylance$leftPos();
                    float f8 = obj11.veylance$topPos();
                    float f9 = obj11.veylance$imageWidth();
                    float f10 = obj11.veylance$imageHeight();
                    float f11 = f8 + f10;
                    float f12 = ratio233 * 1.4F;
                    float f13 = UiDrawing.smooth(Math.min(1.0F, f12));
                    float f14 = calcScalar101(ratio233, 0.15F);
                    float f15 = calcScalar101(ratio233, 0.3F);
                    float f16 = calcScalar101(ratio233, 0.45F);
                    float f17 = (f9 - 92.0F) / 2.0F;
                    float f18 = f7 + f17;
                    float f19 = f8 - 40.0F - 22.0F - 2.0F;
                    float f20 = Math.max(4.0F, f19);
                    float f21 = (1.0F - f13) * 8.0F;
                    float f22 = f20 - f21;
                    UiComponentRect rect = new UiComponentRect(f18, f22, 92.0F, 22.0F);
                    state97 = rect;
                    float f23 = f7 - 6.0F - 146.0F;
                    float f24 = Math.max(4.0F, f23);
                    float f25 = (1.0F - f14) * 14.0F;
                    float f26 = f24 - f25;
                    float f27 = Math.max(4.0F, f8);
                    UiComponentRect rect2 = new UiComponentRect(f26, f27, 146.0F, 27.0F);
                    state98 = rect2;
                    float f28 = (1.0F - f15) * 14.0F;
                    float f29 = f24 - f28;
                    float f30 = UiComponentRect.runStep79(state98) + 27.0F + 5.0F;
                    UiComponentRect rect3 = new UiComponentRect(f29, f30, 146.0F, 27.0F);
                    state99 = rect3;
                    float f31 = UiComponentRect.runStep50(state99) + 9.0F;
                    float f32 = UiComponentRect.runStep79(state99) + 18.0F;
                    float f33 = UiComponentRect.runStep151(state99) - 18.0F;
                    UiComponentRect rect4 = new UiComponentRect(f31, f32, f33, 3.0F);
                    state100 = rect4;
                    ArrayList list = new ArrayList();

                    for (Object obj12 : instance.entries20) {
                        AutoBuyManager.LogLine obj13 = (AutoBuyManager.LogLine)obj12;
                        if (!AutoBuyManager.LogLine.tooExpensiveImpl(obj13)) {
                            list.add(obj13);
                        }
                    }

                    float obj14 = UiComponentRect.runStep79(state99) + 27.0F + 5.0F;
                    int i4 = (int)((f11 - obj14 - 22.0F - 3.0F) / 22.0F);
                    int i5 = Math.max(2, i4);
                    boolean empty = list.isEmpty();
                    float f34;
                    if (empty) {
                        f34 = 46.0F;
                    } else {
                        float obj15 = Math.min(list.size(), i5) * 22.0F;
                        f34 = 22.0F + obj15 + 1.0F;
                    }

                    float obj16 = ratio245;
                    int i6 = obj16 != 0.0F ? (!Float.isNaN(obj16) && !Float.isNaN(0.0F) ? Float.compare(obj16, 0.0F) : 1) : 0;
                    if (i6 >= 0) {
                        f34 = UiDrawing.approach(ratio245, f34, obj7, 14.0F);
                    }

                    ratio245 = f34;
                    float f35 = ratio248 + obj7;
                    ratio248 = f35;
                    float f36 = (1.0F - f16) * 14.0F;
                    float f37 = f24 - f36;
                    float f38 = ratio245;
                    UiComponentRect rect5 = new UiComponentRect(f37, obj14, 146.0F, f38);
                    state101 = rect5;
                    if (enabled64) {
                        if (Minecraft.getInstance().mouseHandler.isLeftPressed()) {
                            int obj17 = calcNum145(i);
                            instance.count175 = obj17;
                        } else {
                            execStep528(instance);
                        }
                    }

                    float obj18 = ratio234;
                    Object obj19 = state97;
                    double d = i;
                    double d2 = i2;
                    boolean containsResult = UiComponentRect.containsImpl(obj19, d, d2);
                    float f39;
                    if (containsResult) {
                        f39 = 1.0F;
                    } else {
                        f39 = 0.0F;
                    }

                    float obj20 = UiDrawing.approach(obj18, f39, obj7, 16.0F);
                    ratio234 = obj20;
                    float f40 = ratio235;
                    Object obj21 = state98;
                    double d3 = i;
                    double d4 = i2;
                    boolean containsResult2 = UiComponentRect.containsImpl(obj21, d3, d4);
                    float f41;
                    if (containsResult2) {
                        f41 = 1.0F;
                    } else {
                        f41 = 0.0F;
                    }

                    float obj23;
                    float f42;
                    label98: {
                        float obj22 = UiDrawing.approach(f40, f41, obj7, 16.0F);
                        ratio235 = obj22;
                        obj23 = ratio236;
                        if (!enabled64) {
                            Object obj24 = state99;
                            double d5 = i;
                            double d6 = i2;
                            if (!UiComponentRect.containsImpl(obj24, d5, d6)) {
                                f42 = 0.0F;
                                break label98;
                            }
                        }

                        f42 = 1.0F;
                    }

                    float obj25 = UiDrawing.approach(obj23, f42, obj7, 16.0F);
                    ratio236 = obj25;
                    float f43 = UiDrawing.approach(ratio240, 0.0F, obj7, 10.0F);
                    ratio240 = f43;
                    float f44 = UiDrawing.approach(ratio241, 0.0F, obj7, 10.0F);
                    ratio241 = f44;
                    float f45 = ratio243;
                    boolean flag5 = enabled64;
                    float f46;
                    if (flag5) {
                        f46 = 1.0F;
                    } else {
                        f46 = 0.0F;
                    }

                    float obj26 = UiDrawing.approach(f45, f46, obj7, 18.0F);
                    ratio243 = obj26;
                    float f47 = ((GuiShapeRenderer)state95).opacity();
                    Object obj27 = state95;
                    float f48 = f47 * f13;
                    ((GuiShapeRenderer)obj27).draw41(f48);
                    execStep738(obj2, instance, obj7, obj5);
                    Object obj28 = state95;
                    float f49 = f47 * f14;
                    ((GuiShapeRenderer)obj28).draw41(f49);
                    execStep579(obj2, instance, obj7);
                    Object obj29 = state95;
                    float f50 = f47 * f15;
                    ((GuiShapeRenderer)obj29).draw41(f50);
                    execStep900(obj2, instance, obj7, i, i2);
                    Object obj30 = state95;
                    float f51 = f47 * f16;
                    ((GuiShapeRenderer)obj30).draw41(f51);
                    execStep358(obj2, instance, list, obj7, i, i2);
                    ((GuiShapeRenderer)state95).draw41(f47);
                    return;
                }
            }
        }

        Object obj4 = state96;
        if (obj != obj4) {
            state96 = null;
            execStep528(instance);
            state101 = null;
            state100 = null;
            state99 = null;
            state98 = null;
            state97 = null;
        }
        }

    public static boolean check23(Screen var0_arg, double d, double d2, int i) {
        Object obj = var0_arg;
        Object obj2 = state96;
        if (obj == obj2) {
            float obj3 = ratio233;
            int i2 = obj3 != 0.9F ? (!Float.isNaN(obj3) && !Float.isNaN(0.9F) ? Float.compare(obj3, 0.9F) : 1) : 0;
            if (i2 >= 0) {
                AutoBuyManager instance = AutoBuyManager.INSTANCE;
                boolean flag = i == 1;
                if (state97 != null && UiComponentRect.containsImpl(state97, d, d2)) {
                    if (flag) {
                        ratio240 = 1.0F;
                        AutoBuyModule.execStep271(instance);
                        UiSounds.play(UiSounds.Sound.MODULE_ON);
                    }

                    return true;
                }

                if (state98 != null && UiComponentRect.containsImpl(state98, d, d2)) {
                    if (flag) {
                        ratio241 = 1.0F;
                        if (AutoBuyManager.parsingImpl(instance)) {
                            AutoBuyManager.execStep689(instance);
                        } else {
                            AutoBuyManager.startParseImpl(instance);
                        }

                        UiSounds.play(UiSounds.Sound.MODULE_ON);
                    }

                    return true;
                }

                if (state99 != null && UiComponentRect.containsImpl(state99, d, d2)) {
                    if (flag && state100 != null) {
                        enabled64 = true;
                        coord5 = d;
                        int i3 = instance.count175;
                        count197 = i3;
                    }

                    return true;
                }

                return state101 != null && UiComponentRect.containsImpl(state101, d, d2);
            }
        }

        return false;
        }

    public static boolean check24(Screen var0_arg, double d, double d2, double d3) {
        Object obj = var0_arg;
        Object obj2 = state96;
        if (obj != obj2) {
            return false;
        }

        float obj3 = ratio233;
        int i = obj3 != 0.9F ? (!Float.isNaN(obj3) && !Float.isNaN(0.9F) ? Float.compare(obj3, 0.9F) : 1) : 0;
        if (i < 0) {
            return false;
        }

        if (state101 == null) {
            return false;
        }

        if (!UiComponentRect.containsImpl(state101, d, d2)) {
            return false;
        }

        float obj4 = ratio247;
        float f = (float)d3 * 22.0F;
        float f2 = obj4 - f;
        ratio247 = f2;
        return true;
        }

    private static float[] lmb_drawList_0(boolean flag, int i, AutoBuyManager.LogLine var2_arg) {
        Object obj = var2_arg;
        boolean flag2 = flag;
        float[] floats = new float[]{0.0F, 0.0F, 0.0F};
        float f2;
        if (flag2) {
            float obj2 = -0.25F;
            float f = Math.min(i, 8) * 0.045F;
            f2 = obj2 - f;
        } else {
            f2 = 0.0F;
        }

        floats[1] = f2;
        float f3 = i;
        floats[2] = f3;
        return (float[])(floats);
        }

    private static Function<AutoBuyManager.LogLine, float[]> resolveFunction68(boolean flag, int i) {
        return makeReturn394(flag, i);
    }

    public static void execStep358(Object obj, Object obj2, Object obj3, float f, int i, int i2) {
        Object obj4 = obj;
        Object obj5 = obj3;
        float f2 = f;
        int i3 = i;
        int i4 = i2;
        Object obj6 = state101;
        double d = i;
        double d2 = i2;
        boolean containsResult = UiComponentRect.containsImpl(obj6, d, d2);
        float f3 = ratio244;
        float f4;
        if (containsResult) {
            f4 = 1.0F;
        } else {
            f4 = 0.0F;
        }

        float obj7 = UiDrawing.approach(f3, f4, f, 16.0F);
        ratio244 = obj7;
        float f5 = ratio244;
        execStep575(obj, obj6, f5, 5941759);
        float f6 = (ratio233 - 0.45F) / 0.55F;
        float f7 = Math.min(1.0F, f6);
        float f8 = Math.max(0.0F, f7);
        FontRenderer.Face face = UiDrawing.face16;
        float f9 = UiComponentRect.runStep50(obj6) + 9.0F;
        float f10 = UiComponentRect.runStep79(obj6) + 11.0F;
        int i5 = UiDrawing.white(0.92F);
        calcScalar27(obj, face, "Купленные предметы", f9, f10, 8.3F, i5, f8);
        String str = String.valueOf(((List)obj3).size());
        float f11 = UiDrawing.width(UiDrawing.face20, str, 7.2F) + 10.0F;
        float f12 = UiComponentRect.runStep50(obj6);
        float f13 = UiComponentRect.runStep151(obj6);
        float f14 = f12 + f13 - 9.0F - f11;
        Object obj8 = state95;
        float f15 = UiComponentRect.runStep79(obj6) + 5.5F;
        int i6 = calcNum108(5941759, 0.16F);
        ((GuiShapeRenderer)obj8).render191((GuiGraphicsExtractor)obj, f14, f15, f11, 11.0F, 5.5F, i6);
        FontRenderer.Face face2 = UiDrawing.face20;
        float f16 = f14 + 5.0F;
        float f17 = UiComponentRect.runStep79(obj6) + 11.0F;
        int i7 = calcNum108(5941759, 0.95F);
        UiDrawing.measure11((GuiGraphicsExtractor)obj, "nxab.list.count", face2, str, f16, f17, 7.2F, i7);
        if (((List)obj3).isEmpty()) {
            ((Map)state102).clear();
            float f18 = (ratio248 - 0.2F) / 0.3F;
            float f19 = Math.min(1.0F, f18);
            float f20 = UiDrawing.smooth(Math.max(0.0F, f19));
            float f21 = ((GuiShapeRenderer)state95).opacity();
            Object obj9 = state95;
            float f22 = f21 * f20;
            ((GuiShapeRenderer)obj9).draw41(f22);
            FontRenderer.Face face3 = UiDrawing.face15;
            float f23 = UiComponentRect.runStep50(obj6);
            float f24 = UiComponentRect.runStep151(obj6) / 2.0F;
            float f25 = f23 + f24;
            float f26 = UiComponentRect.runStep79(obj6) + 27.0F;
            float f27 = (1.0F - f20) * 4.0F;
            float f28 = f26 + f27;
            int i8 = UiDrawing.white(0.6F);
            UiDrawing.measure8((GuiGraphicsExtractor)obj, face3, "Пока ничего не куплено", f25, f28, 7.4F, i8);
            FontRenderer.Face face4 = UiDrawing.face14;
            float f29 = UiComponentRect.runStep50(obj6);
            float f30 = UiComponentRect.runStep151(obj6) / 2.0F;
            float f31 = f29 + f30;
            float f32 = UiComponentRect.runStep79(obj6) + 37.0F;
            float f33 = (1.0F - f20) * 4.0F;
            float f34 = f32 + f33;
            int i9 = UiDrawing.white(0.36F);
            UiDrawing.measure8((GuiGraphicsExtractor)obj, face4, "Покупки AutoBuy появятся здесь", f31, f34, 6.4F, i9);
            ((GuiShapeRenderer)state95).draw41(f21);
        } else {
            Object obj10 = state95;
            float f35 = UiComponentRect.runStep50(obj6) + 9.0F;
            float f36 = UiComponentRect.runStep79(obj6) + 22.0F - 1.0F;
            float f37 = UiComponentRect.runStep151(obj6) - 18.0F;
            int i10 = UiDrawing.white(0.07F);
            ((GuiShapeRenderer)obj10).render191((GuiGraphicsExtractor)obj, f35, f36, f37, 1.0F, 0.0F, i10);
            float f38 = UiComponentRect.runStep79(obj6) + 22.0F + 1.0F;
            float f39 = UiComponentRect.runStep126(obj6) - 22.0F - 2.0F;
            int i11 = f39 != 2.0F ? (!Float.isNaN(f39) && !Float.isNaN(2.0F) ? Float.compare(f39, 2.0F) : 1) : 0;
            if (i11 >= 0) {
                float obj11;
                float f41;
                ScreenRectangle screenRectangle;
                boolean flag;
                boolean flag2;
                label122: {
                    obj11 = ((List)obj3).size() * 22.0F - 2.0F;
                    float f40 = obj11 - f39;
                    f41 = Math.max(0.0F, f40);
                    float f42 = Math.min(ratio247, f41);
                    float f43 = Math.max(0.0F, f42);
                    ratio247 = f43;
                    float f44 = ratio246;
                    float f45 = ratio247;
                    float f46 = UiDrawing.approach(f44, f45, f, 18.0F);
                    ratio246 = f46;
                    screenRectangle = ((GuiShapeRenderer)state95).resolveScreenRectangle2();
                    Object obj12 = state95;
                    float f47 = UiComponentRect.runStep50(obj6) + 1.0F;
                    float f48 = UiComponentRect.runStep151(obj6) - 2.0F;
                    ((GuiShapeRenderer)obj12).render184((GuiGraphicsExtractor)obj, f47, f38, f48, f39);
                    ScreenRectangle screenRectangle2 = ((GuiShapeRenderer)state95).resolveScreenRectangle2();
                    ((GuiGraphicsExtractor)obj).pose().pushMatrix();
                    ((GuiGraphicsExtractor)obj).pose().identity();
                    int i12 = screenRectangle2.left();
                    int i13 = screenRectangle2.top();
                    int i14 = screenRectangle2.right();
                    int i15 = screenRectangle2.bottom();
                    ((GuiGraphicsExtractor)obj).enableScissor(i12, i13, i14, i15);
                    ((GuiGraphicsExtractor)obj).pose().popMatrix();
                    Set set = Collections.newSetFromMap(new IdentityHashMap());
                    set.addAll((Collection)obj3);
                    ((Map)state102).keySet().retainAll(set);
                    flag = ((Map)state102).isEmpty();
                    if (containsResult) {
                        float obj13 = i;
                        float f49 = i2;
                        float f50 = UiComponentRect.runStep50(obj6);
                        float f51 = UiComponentRect.runStep151(obj6);
                        if (UiDrawing.check20(obj13, f49, f50, f38, f51, f39)) {
                            flag2 = true;
                            break label122;
                        }
                    }

                    flag2 = false;
                }

                LocalDate obj14 = LocalDate.now();
                int i16 = 0;

                while (true) {
                    int obj15 = ((List)obj5).size();
                    if (i16 >= obj15) {
                        int obj26 = f41 != 0.0F ? (!Float.isNaN(f41) && !Float.isNaN(0.0F) ? Float.compare(f41, 0.0F) : -1) : 0;
                        if (obj26 > 0) {
                            float obj27 = f39 * f39 / obj11;
                            float f70 = Math.max(10.0F, obj27);
                            float f71 = f39 - f70;
                            float f72 = ratio246 / f41;
                            float f73 = f71 * f72;
                            float f74 = f38 + f73;
                            Object obj28 = state95;
                            float f75 = UiComponentRect.runStep50(obj6);
                            float f76 = UiComponentRect.runStep151(obj6);
                            float f77 = f75 + f76 - 5.0F;
                            float f78 = ratio244;
                            float f79 = 0.12F * f78;
                            int i21 = UiDrawing.white(0.16F + f79);
                            ((GuiShapeRenderer)obj28).render191((GuiGraphicsExtractor)obj4, f77, f74, 2.0F, f70, 1.0F, i21);
                        }

                        ((GuiGraphicsExtractor)obj4).disableScissor();
                        ((GuiShapeRenderer)state95).draw40(screenRectangle);
                        return;
                    }

                    Object obj16 = ((List)obj5).get(i16);
                    AutoBuyManager.LogLine logLine = (AutoBuyManager.LogLine)obj16;
                    Object obj17 = state102;
                    Function func = resolveFunction68(flag, i16);
                    Object obj18 = ((Map)obj17).computeIfAbsent(logLine, func);
                    float[] floats = (float[])obj18;
                    float f52 = floats[1] + f2;
                    floats[1] = f52;
                    float f53 = floats[2];
                    float f54 = i16;
                    float f55 = UiDrawing.approach(f53, f54, f2, 14.0F);
                    floats[2] = f55;
                    float f56 = floats[2] * 22.0F;
                    float f57 = f38 + f56;
                    float f58 = ratio246;
                    float f59 = f57 - f58;
                    float f60 = UiComponentRect.runStep50(obj6) + 5.0F;
                    float f61 = UiComponentRect.runStep151(obj6) - 10.0F;
                    int i17 = f41 != 0.0F ? (!Float.isNaN(f41) && !Float.isNaN(0.0F) ? Float.compare(f41, 0.0F) : -1) : 0;
                    byte b;
                    if (i17 > 0) {
                        b = 3;
                    } else {
                        b = 0;
                    }

                    float obj20;
                    byte b2;
                    float f62;
                    float f64;
                    label107: {
                        float obj19 = b;
                        obj20 = f61 - obj19;
                        b2 = 0;
                        f62 = floats[0];
                        if (flag2) {
                            float obj21 = i3;
                            float f63 = i4;
                            if (UiDrawing.check20(obj21, f63, f60, f59, obj20, 20.0F)) {
                                f64 = 1.0F;
                                break label107;
                            }
                        }

                        f64 = 0.0F;
                    }

                    float obj22 = UiDrawing.approach(f62, f64, f2, 16.0F);
                    floats[b2] = obj22;
                    float f65 = f59 + 20.0F;
                    int i18 = f65 != f38 ? (!Float.isNaN(f65) && !Float.isNaN(f38) ? Float.compare(f65, f38) : 1) : 0;
                    if (i18 >= 0) {
                        float obj23 = f38 + f39;
                        int i19 = f59 != obj23 ? (!Float.isNaN(f59) && !Float.isNaN(obj23) ? Float.compare(f59, obj23) : -1) : 0;
                        if (i19 <= 0) {
                            float obj24 = floats[1] / 0.3F;
                            float f66 = Math.min(1.0F, obj24);
                            float f67 = UiDrawing.smooth(Math.max(0.0F, f66));
                            int i20 = f67 != 0.01F ? (!Float.isNaN(f67) && !Float.isNaN(0.01F) ? Float.compare(f67, 0.01F) : 1) : 0;
                            if (i20 >= 0) {
                                float obj25 = floats[0];
                                float f68 = (1.0F - f67) * 10.0F;
                                float f69 = f60 + f68;
                                execStep623(obj4, logLine, obj25, f69, f59, obj20, f67, obj14);
                            }
                        }
                    }

                    i16++;
                }
            }
        }
    }

    public static boolean evalCheck233(Object obj) {
        Object obj2 = obj;
        int i = ((ChestMenu)obj).getRowCount() * 9;
        int i2 = ((ChestMenu)obj).slots.size();
        int i3 = Math.min(i, i2);

        for (int i4 = 0; i4 < i3; i4++) {
            ItemStack item = ((ChestMenu)obj2).getSlot(i4).getItem();
            if (!item.isEmpty() && Long.compare(AutoBuyManager.price(item), 0L) > 0) {
                return true;
            }
        }

        return false;
    }

    public static void execStep528(Object obj) {
        if (enabled64) {
            enabled64 = false;
            AutoBuyManager.saveImpl(obj);
        }
    }

    public static void execStep579(Object obj, Object obj2, float f) {
        boolean parsingResult = AutoBuyManager.parsingImpl(obj2);
        int parseTotalResult = AutoBuyManager.parseTotalImpl(obj2);
        int parseDoneResult = AutoBuyManager.parseDoneImpl(obj2);
        float f2 = ratio239;
        float f4;
        if (parsingResult && parseTotalResult > 0) {
            float obj3 = parseDoneResult;
            float f3 = parseTotalResult;
            f4 = obj3 / f3;
        } else {
            f4 = 0.0F;
        }

        float obj4;
        if (parsingResult) {
            obj4 = 8.0F;
        } else {
            obj4 = 14.0F;
        }

        float obj5 = UiDrawing.approach(f2, f4, f, obj4);
        ratio239 = obj5;
        Object obj6 = state98;
        float f5 = UiComponentRect.runStep50(obj6);
        float f6 = UiComponentRect.runStep151(obj6) / 2.0F;
        float f7 = f5 + f6;
        float f8 = UiComponentRect.runStep79(obj6);
        float f9 = UiComponentRect.runStep126(obj6) / 2.0F;
        float f10 = f8 + f9;
        float f11 = ratio241;
        float f12 = 0.05F * f11;
        float f13 = 1.0F - f12;
        ((GuiGraphicsExtractor)obj).pose().pushMatrix();
        ((GuiGraphicsExtractor)obj).pose().translate(f7, f10);
        ((GuiGraphicsExtractor)obj).pose().scale(f13, f13);
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj).pose();
        float f14 = -f7;
        float f15 = -f10;
        matrix3x2fStack.translate(f14, f15);
        float f16 = ratio235;
        execStep575(obj, obj6, f16, 9141503);
        float f17 = ratio239;
        int i = f17 != 0.005F ? (!Float.isNaN(f17) && !Float.isNaN(0.005F) ? Float.compare(f17, 0.005F) : -1) : 0;
        if (i > 0) {
            Object obj7 = state95;
            float f18 = UiComponentRect.runStep50(obj6);
            float f19 = UiComponentRect.runStep79(obj6);
            float f20 = UiComponentRect.runStep151(obj6);
            float f21 = ratio239;
            float f22 = f20 * f21;
            float f23 = UiComponentRect.runStep126(obj6);
            int i2 = calcNum108(9141503, 0.14F);
            ((GuiShapeRenderer)obj7).render191((GuiGraphicsExtractor)obj, f18, f19, f22, f23, 6.0F, i2);
        }

        String obj8;
        if (parsingResult) {
            obj8 = "Стоп";
        } else {
            obj8 = "Старт";
        }

        float obj9 = UiDrawing.width(UiDrawing.face16, obj8, 7.6F);
        FontRenderer.Face face = UiDrawing.face16;
        float f24 = UiComponentRect.runStep50(obj6);
        float f25 = UiComponentRect.runStep151(obj6);
        float f26 = f24 + f25 - 9.0F - obj9;
        float f27 = UiComponentRect.runStep79(obj6) + 9.0F;
        float f28 = ratio235;
        float f29 = 0.3F * f28;
        float f30 = 0.7F + f29;
        int i3 = calcNum108(9141503, f30);
        UiDrawing.measure11((GuiGraphicsExtractor)obj, "nxab.parser.action", face, obj8, f26, f27, 7.6F, i3);
        FontRenderer.Face face2 = UiDrawing.face16;
        FontRenderer.Face face3 = UiDrawing.face16;
        float f31 = UiComponentRect.runStep151(obj6) - 24.0F - obj9;
        String str = UiDrawing.resolveLabel5(face3, "Парсер цен", 8.3F, f31);
        float f32 = UiComponentRect.runStep50(obj6) + 9.0F;
        float f33 = UiComponentRect.runStep79(obj6) + 9.0F;
        int i4 = UiDrawing.white(0.92F);
        float f34 = (ratio233 - 0.15F) / 0.85F;
        float f35 = Math.min(1.0F, f34);
        float f36 = Math.max(0.0F, f35);
        calcScalar27(obj, face2, str, f32, f33, 8.3F, i4, f36);
        Object obj10;
        if (parsingResult) {
            Object parseItemResult = AutoBuyManager.parseItemImpl(obj2);
            boolean empty = ((String)parseItemResult).isEmpty();
            String str2;
            if (empty) {
                str2 = "";
            } else {
                str2 = (" · " + parseItemResult);
            }

            obj10 = (parseDoneResult + "/" + parseTotalResult + str2);
        } else if (!((String)AutoBuyManager.parseResultImpl(obj2)).isEmpty()) {
            obj10 = AutoBuyManager.parseResultImpl(obj2);
        } else {
            int obj11 = ((AutoBuyManager)obj2).count175;
            obj10 = ("Цена = минимум − " + obj11 + "%");
        }

        FontRenderer.Face obj12 = UiDrawing.face15;
        FontRenderer.Face face4 = UiDrawing.face15;
        float f37 = UiComponentRect.runStep151(obj6) - 18.0F;
        String str3 = UiDrawing.resolveLabel5(face4, (String)obj10, 7.2F, f37);
        float f38 = UiComponentRect.runStep50(obj6) + 9.0F;
        float f39 = UiComponentRect.runStep79(obj6) + 19.0F;
        int i5 = UiDrawing.white(0.56F);
        UiDrawing.measure11((GuiGraphicsExtractor)obj, "nxab.parser.line", obj12, str3, f38, f39, 7.2F, i5);
        ((GuiGraphicsExtractor)obj).pose().popMatrix();
    }

    public static float calcScalar101(float f, float f2) {
        float obj = f - f2;
        float f3 = 1.0F - f2;
        float f4 = obj / f3;
        float f5 = Math.min(1.0F, f4);
        return UiDrawing.smooth(Math.max(0.0F, f5));
    }

    public static void execStep738(Object obj, Object obj2, float f, long l) {
        boolean runningResult = AutoBuyManager.runningImpl(obj2);
        float f2 = ratio238;
        float f3;
        if (runningResult) {
            f3 = 1.0F;
        } else {
            f3 = 0.0F;
        }

        float obj3 = UiDrawing.approach(f2, f3, f, 12.0F);
        ratio238 = obj3;
        float f4 = ratio238;
        int i = UiDrawing.mix(-45730, -12199558, f4) & 16777215;
        Object obj4 = state97;
        float f5 = UiComponentRect.runStep50(obj4);
        float f6 = UiComponentRect.runStep151(obj4) / 2.0F;
        float f7 = f5 + f6;
        float f8 = UiComponentRect.runStep79(obj4);
        float f9 = UiComponentRect.runStep126(obj4) / 2.0F;
        float f10 = f8 + f9;
        ((GuiGraphicsExtractor)obj).pose().pushMatrix();
        ((GuiGraphicsExtractor)obj).pose().translate(f7, f10);
        float f11 = ratio234;
        float f12 = 0.03F * f11;
        float f13 = 1.0F + f12;
        float f14 = ratio240;
        float f15 = 0.07F * f14;
        float f16 = f13 - f15;
        ((GuiGraphicsExtractor)obj).pose().scale(f16, f16);
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj).pose();
        float f17 = -f7;
        float f18 = -f10;
        matrix3x2fStack.translate(f17, f18);
        Object obj5 = state95;
        float f19 = UiComponentRect.runStep50(obj4);
        float f20 = UiComponentRect.runStep79(obj4);
        float f21 = UiComponentRect.runStep151(obj4);
        float f22 = UiComponentRect.runStep126(obj4);
        ((GuiShapeRenderer)obj5).render191((GuiGraphicsExtractor)obj, f19, f20, f21, f22, 7.0F, -435351788);
        Object obj6 = state95;
        float f23 = UiComponentRect.runStep50(obj4);
        float f24 = UiComponentRect.runStep79(obj4);
        float f25 = UiComponentRect.runStep151(obj4);
        float f26 = UiComponentRect.runStep126(obj4);
        float f27 = ratio234;
        float f28 = 0.1F * f27;
        float f29 = 0.16F + f28;
        int i2 = calcNum108(i, f29);
        ((GuiShapeRenderer)obj6).render191((GuiGraphicsExtractor)obj, f23, f24, f25, f26, 7.0F, i2);
        Object obj7 = state95;
        float f30 = UiComponentRect.runStep50(obj4);
        float f31 = UiComponentRect.runStep79(obj4);
        float f32 = UiComponentRect.runStep151(obj4);
        float f33 = UiComponentRect.runStep126(obj4);
        float f34 = ratio234;
        float f35 = 0.35F * f34;
        float f36 = 0.55F + f35;
        int i3 = calcNum108(i, f36);
        ((GuiShapeRenderer)obj7).outline((GuiGraphicsExtractor)obj, f30, f31, f32, f33, 7.0F, i3, 1.0F);
        float f37 = UiDrawing.width(UiDrawing.face16, "AutoBuy", 8.6F);
        FontRenderer.Face face = UiDrawing.face16;
        float f38 = f37 / 2.0F;
        float f39 = f7 - f38;
        float f40 = f10 + 0.5F;
        int i4 = UiDrawing.white(0.95F);
        float f41 = ratio233;
        calcScalar27(obj, face, "AutoBuy", f39, f40, 8.6F, i4, f41);
        ((GuiGraphicsExtractor)obj).pose().popMatrix();
    }

    public static int calcNum145(double d) {
        int obj = count197;
        double d2 = coord5;
        double d3 = d - d2;
        double d4 = UiComponentRect.runStep151(state100);
        int i = (int)Math.round(d3 / d4 * 94.0);
        int i2 = obj + i;
        int i3 = Math.min(95, i2);
        return Math.max(1, i3);
    }

    public static void execStep900(Object obj, Object obj2, float f, int i, int i2) {
        Object obj3 = state99;
        Object obj4 = state100;
        float f2 = ratio236;
        execStep575(obj, obj3, f2, 16761421);
        String str = ((((AutoBuyManager)obj2).count175) + "%");
        float f3 = UiDrawing.width(UiDrawing.face16, str, 8.3F);
        FontRenderer.Face face = UiDrawing.face16;
        float f4 = UiComponentRect.runStep50(obj3);
        float f5 = UiComponentRect.runStep151(obj3);
        float f6 = f4 + f5 - 9.0F - f3;
        float f7 = UiComponentRect.runStep79(obj3) + 9.0F;
        float f8 = ratio236;
        float f9 = 0.25F * f8;
        float f10 = 0.75F + f9;
        int i3 = calcNum108(16761421, f10);
        UiDrawing.compute16((GuiGraphicsExtractor)obj, "nxab.discount", face, str, f6, f7, 8.3F, i3);
        FontRenderer.Face face2 = UiDrawing.face16;
        FontRenderer.Face face3 = UiDrawing.face16;
        float f11 = UiComponentRect.runStep151(obj3) - 24.0F - f3;
        String str2 = UiDrawing.resolveLabel5(face3, "Скидка парсера", 8.3F, f11);
        float f12 = UiComponentRect.runStep50(obj3) + 9.0F;
        float f13 = UiComponentRect.runStep79(obj3) + 9.0F;
        int i4 = UiDrawing.white(0.92F);
        float f14 = (ratio233 - 0.3F) / 0.7F;
        float f15 = Math.min(1.0F, f14);
        float f16 = Math.max(0.0F, f15);
        calcScalar27(obj, face2, str2, f12, f13, 8.3F, i4, f16);
        float f17 = (((AutoBuyManager)obj2).count175 - 1) / 94.0F;
        float f18 = ratio242;
        int i5 = f18 != 0.0F ? (!Float.isNaN(f18) && !Float.isNaN(0.0F) ? Float.compare(f18, 0.0F) : 1) : 0;
        if (i5 >= 0) {
            float obj5 = ratio242;
            boolean flag = enabled64;
            float f19;
            if (flag) {
                f19 = 30.0F;
            } else {
                f19 = 14.0F;
            }

            f17 = UiDrawing.approach(obj5, f17, f, f19);
        }

        ratio242 = f17;
        float f20 = UiComponentRect.runStep50(obj4);
        float f21 = UiComponentRect.runStep151(obj4);
        float f22 = ratio242;
        float f23 = f21 * f22;
        float f24 = f20 + f23;
        float f25 = UiComponentRect.runStep79(obj4);
        float f26 = UiComponentRect.runStep126(obj4) / 2.0F;
        float f27 = f25 + f26;
        float f28 = ratio237;
        float f29 = i;
        float f30 = i2;
        float f31 = f24 - 6.0F;
        float f32 = f27 - 6.0F;
        boolean flag2 = UiDrawing.check20(f29, f30, f31, f32, 12.0F, 12.0F);
        float f33;
        if (flag2) {
            f33 = 1.0F;
        } else {
            f33 = 0.0F;
        }

        float obj6 = UiDrawing.approach(f28, f33, f, 18.0F);
        ratio237 = obj6;
        Object obj7 = state95;
        float f34 = UiComponentRect.runStep50(obj4);
        float f35 = UiComponentRect.runStep79(obj4);
        float f36 = UiComponentRect.runStep151(obj4);
        float f37 = UiComponentRect.runStep126(obj4);
        float f38 = UiComponentRect.runStep126(obj4) / 2.0F;
        float f39 = ratio236;
        float f40 = 0.04F * f39;
        int i6 = UiDrawing.white(0.12F + f40);
        ((GuiShapeRenderer)obj7).render191((GuiGraphicsExtractor)obj, f34, f35, f36, f37, f38, i6);
        float f41 = UiComponentRect.runStep50(obj4) + 0.5F;
        int i7 = f24 != f41 ? (!Float.isNaN(f24) && !Float.isNaN(f41) ? Float.compare(f24, f41) : -1) : 0;
        if (i7 > 0) {
            Object obj8 = state95;
            float f42 = UiComponentRect.runStep50(obj4);
            float f43 = UiComponentRect.runStep79(obj4);
            float f44 = UiComponentRect.runStep50(obj4);
            float f45 = f24 - f44;
            float f46 = UiComponentRect.runStep126(obj4);
            float f47 = UiComponentRect.runStep126(obj4) / 2.0F;
            int i8 = calcNum108(16761421, 0.8F);
            ((GuiShapeRenderer)obj8).render191((GuiGraphicsExtractor)obj, f42, f43, f45, f46, f47, i8);
        }

        float obj9 = ratio237;
        float f48 = 1.5F * obj9;
        float f49 = 7.0F + f48;
        float f50 = ratio243;
        float f51 = 2.0F * f50;
        float f52 = f49 + f51;
        float f53 = ratio243;
        int i9 = f53 != 0.01F ? (!Float.isNaN(f53) && !Float.isNaN(0.01F) ? Float.compare(f53, 0.01F) : -1) : 0;
        if (i9 > 0) {
            Object obj10 = state95;
            float f54 = f52 / 2.0F;
            float f55 = f24 - f54 - 3.0F;
            float f56 = f52 / 2.0F;
            float f57 = f27 - f56 - 3.0F;
            float f58 = f52 + 6.0F;
            float f59 = f52 + 6.0F;
            float f60 = f52 / 2.0F + 3.0F;
            float f61 = ratio243;
            float f62 = 0.18F * f61;
            int i10 = calcNum108(16761421, f62);
            ((GuiShapeRenderer)obj10).render191((GuiGraphicsExtractor)obj, f55, f57, f58, f59, f60, i10);
        }

        Object obj11 = state95;
        float f63 = f52 / 2.0F;
        float f64 = f24 - f63;
        float f65 = f52 / 2.0F;
        float f66 = f27 - f65;
        float f67 = f52 / 2.0F;
        ((GuiShapeRenderer)obj11).render191((GuiGraphicsExtractor)obj, f64, f66, f52, f52, f67, -1);
        Object obj12 = state95;
        float f68 = f52 / 2.0F;
        float f69 = f24 - f68;
        float f70 = f52 / 2.0F;
        float f71 = f27 - f70;
        float f72 = f52 / 2.0F;
        int i11 = calcNum108(16761421, 0.9F);
        ((GuiShapeRenderer)obj12).outline((GuiGraphicsExtractor)obj, f69, f71, f52, f52, f72, i11, 1.0F);
    }

    public static float calcScalar27(Object obj, Object obj2, Object obj3, float f, float f2, float f3, int i, float f4) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        float f5 = f2;
        float f6 = f3;
        int i2 = i;
        float f7 = f4;
        int i3 = f4 != 0.999F ? (!Float.isNaN(f4) && !Float.isNaN(0.999F) ? Float.compare(f4, 0.999F) : -1) : 0;
        if (i3 >= 0) {
            return UiDrawing.text((GuiGraphicsExtractor)obj, (FontRenderer.Face)obj2, (String)obj3, f, f2, f3, i);
        }

        float obj7 = ((GuiShapeRenderer)state95).opacity();
        float f8 = f;
        int i4 = ((String)obj3).length();
        float f9 = Math.max(1, i4);
        int i5 = 0;

        while (true) {
            int obj8 = ((String)obj6).length();
            if (i5 >= obj8) {
                ((GuiShapeRenderer)state95).draw41(obj7);
                return f8 - f;
            }

            String obj9 = String.valueOf(((String)obj6).charAt(i5));
            float f10 = f9 * 0.06F;
            float f11 = 1.0F + f10;
            float f12 = f7 * f11;
            float f13 = i5 * 0.06F;
            float f14 = (f12 - f13) / 1.0F;
            float f15 = Math.min(1.0F, f14);
            float f16 = Math.max(0.0F, f15);
            float f17 = 1.0F - f16;
            float f18 = 1.0F - f16;
            float f19 = f17 * f18;
            float f20 = 1.0F - f16;
            float f21 = f19 * f20;
            float f22 = 1.0F - f21;
            int i6 = f22 != 0.01F ? (!Float.isNaN(f22) && !Float.isNaN(0.01F) ? Float.compare(f22, 0.01F) : -1) : 0;
            if (i6 > 0) {
                Object obj10 = state95;
                float f23 = obj7 * f22;
                ((GuiShapeRenderer)obj10).draw41(f23);
                float f24 = f6 * 0.45F;
                float f25 = 1.0F - f22;
                float f26 = f24 * f25;
                float f27 = f5 + f26;
                UiDrawing.text((GuiGraphicsExtractor)obj4, (FontRenderer.Face)obj5, obj9, f8, f27, f6, i2);
            }

            float obj11 = UiDrawing.width((FontRenderer.Face)obj5, obj9, f6);
            f8 += obj11;
            i5++;
        }
    }

    public static void execStep575(Object obj, Object obj2, float f, int i) {
        float obj3 = UiComponentRect.runStep50(obj2);
        float f2 = UiComponentRect.runStep79(obj2);
        float f3 = UiComponentRect.runStep151(obj2);
        float f4 = UiComponentRect.runStep126(obj2);
        WidgetDrawing.drawPanel((GuiGraphicsExtractor)obj, obj3, f2, f3, f4, 6.0F);
        Object obj4 = state95;
        float f5 = UiComponentRect.runStep50(obj2);
        float f6 = UiComponentRect.runStep79(obj2);
        float f7 = UiComponentRect.runStep151(obj2);
        float f8 = UiComponentRect.runStep126(obj2);
        float f9 = 0.04F * f;
        float f10 = 0.055F + f9;
        int i2 = calcNum108(724244, f10);
        ((GuiShapeRenderer)obj4).render191((GuiGraphicsExtractor)obj, f5, f6, f7, f8, 6.0F, i2);
        Object obj5 = state95;
        float f11 = UiComponentRect.runStep50(obj2);
        float f12 = UiComponentRect.runStep79(obj2);
        float f13 = UiComponentRect.runStep151(obj2);
        float f14 = UiComponentRect.runStep126(obj2);
        float f15 = 0.42F * f;
        float f16 = 0.34F + f15;
        int i3 = calcNum108(i, f16);
        ((GuiShapeRenderer)obj5).outline((GuiGraphicsExtractor)obj, f11, f12, f13, f14, 6.0F, i3, 1.0F);
    }

    public static int calcNum108(int i, float f) {
        float obj = Math.min(1.0F, f);
        int i2 = Math.round(Math.max(0.0F, obj) * 255.0F) << 24;
        int i3 = i & 16777215;
        return i2 | i3;
    }

    public static void execStep623(Object obj, Object obj2, float f, float f2, float f3, float f4, float f5, Object obj3) {
        float obj4 = ((GuiShapeRenderer)state95).opacity();
        float f6 = f3 + 10.0F;
        Object obj5 = state95;
        float f7 = obj4 * f5;
        ((GuiShapeRenderer)obj5).draw41(f7);
        float f8 = ((GuiShapeRenderer)state95).opacity();
        int i = f8 != 0.55F ? (!Float.isNaN(f8) && !Float.isNaN(0.55F) ? Float.compare(f8, 0.55F) : -1) : 0;
        if (i > 0) {
            ItemStack obj6 = ItemHelper.icon((String)AutoBuyManager.LogLine.itemImpl(obj2));
            if (obj6.isEmpty()) {
                obj6 = AutoBuyManager.stackOf((String)AutoBuyManager.LogLine.itemImpl(obj2));
            }

            float obj7 = 0.12F * f;
            float f9 = 1.0F + obj7;
            float f10 = f2 + 6.0F;
            ((GuiGraphicsExtractor)obj).pose().pushMatrix();
            ((GuiGraphicsExtractor)obj).pose().translate(f10, f6);
            ((GuiGraphicsExtractor)obj).pose().scale(f9, f9);
            Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj).pose();
            float f11 = -f10;
            float f12 = -f6;
            matrix3x2fStack.translate(f11, f12);
            float f13 = f10 - 6.0F;
            float f14 = f6 - 6.0F;
            HudDrawing.item((GuiGraphicsExtractor)obj, obj6, f13, f14, 12.0F);
            ((GuiGraphicsExtractor)obj).pose().popMatrix();
        }

        Instant obj8 = Instant.ofEpochMilli(AutoBuyManager.LogLine.timeImpl(obj2));
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zonedDateTime = obj8.atZone(zoneId);
        boolean flag = zonedDateTime.toLocalDate().equals(obj3);
        Object obj9;
        if (flag) {
            obj9 = state103;
        } else {
            obj9 = state104;
        }

        String obj10 = ((DateTimeFormatter)obj9).format(zonedDateTime);
        float f15 = f2 + f4;
        float f16 = f2 + 17.0F;
        FontRenderer.Face face = UiDrawing.face18;
        float f17 = f6 - 3.6F;
        float f18 = 0.14F * f;
        int i2 = UiDrawing.white(0.36F + f18);
        float f19 = UiDrawing.measure10((GuiGraphicsExtractor)obj, face, obj10, f15, f17, 6.4F, i2);
        FontRenderer.Face face2 = UiDrawing.face16;
        FontRenderer.Face face3 = UiDrawing.face16;
        Object nameResult = AutoBuyManager.LogLine.nameImpl(obj2);
        float f20 = f15 - f19 - 5.0F - f16;
        float f21 = Math.max(10.0F, f20);
        String str = UiDrawing.resolveLabel5(face3, (String)nameResult, 7.4F, f21);
        float f22 = f6 - 3.6F;
        float f23 = 0.08F * f;
        int i3 = UiDrawing.white(0.88F + f23);
        UiDrawing.text((GuiGraphicsExtractor)obj, face2, str, f16, f22, 7.4F, i3);
        FontRenderer.Face face4 = UiDrawing.face18;
        FontRenderer.Face face5 = UiDrawing.face18;
        String str2 = AutoBuyManager.money(AutoBuyManager.LogLine.priceImpl(obj2));
        String str3 = ("за " + str2);
        float f24 = f15 - f16;
        String str4 = UiDrawing.resolveLabel5(face5, str3, 6.6F, f24);
        float f25 = f6 + 4.6F;
        int i4 = calcNum108(4577658, 0.9F);
        UiDrawing.text((GuiGraphicsExtractor)obj, face4, str4, f16, f25, 6.6F, i4);
        ((GuiShapeRenderer)state95).draw41(obj4);
    }

    public static Function<AutoBuyManager.LogLine, float[]> makeReturn394(boolean flag, int i) {
        return (_p0) -> UiComponent7.readINSTANCE14(flag, i, (AutoBuyManager.LogLine)_p0);
    }

    public static float[] readINSTANCE14(boolean flag, int i, AutoBuyManager.LogLine logLine) {
        return lmb_drawList_0(flag, i, logLine);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        state95 = instance;
        float f = -1.0F;
        ratio242 = f;
        float f2 = -1.0F;
        ratio245 = f2;
        IdentityHashMap identityHashMap = new IdentityHashMap();
        state102 = identityHashMap;
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        state103 = dateTimeFormatter;
        DateTimeFormatter dateTimeFormatter2 = DateTimeFormatter.ofPattern("dd.MM");
        state104 = dateTimeFormatter2;
    }
}
