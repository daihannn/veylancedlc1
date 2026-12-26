package ru.veylance.client.gui;
import ru.veylance.client.util.AutoBuyManager;
import ru.veylance.client.util.UiComponent2;
import ru.veylance.client.util.ItemHelperCategory;
import ru.veylance.client.util.ItemHelperGoods;
import ru.veylance.client.util.ItemHelper;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.util.InlineTextField;

import java.lang.reflect.Array;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

public final class AutoBuyScreen extends Screen {
    private static final Object state105;
    private static final float ratio249 = 290.0F;
    private static final float ratio250 = 140.0F;
    private static final float ratio251 = 1340.0F;
    private static final float ratio252 = 800.0F;
    private static final float ratio253 = 1562.0F;
    private static final float ratio254 = 170.0F;
    private static final float ratio255 = 1546.0F;
    private static final float ratio256 = 168.0F;
    private static final float ratio257 = 322.0F;
    private static final float ratio258 = 260.0F;
    private static final float ratio259 = 72.0F;
    private static final float ratio260 = 648.0F;
    private static final float ratio261 = 56.0F;
    private static final float ratio262 = 64.0F;
    private static final float ratio263 = 418.0F;
    private static final float ratio264 = 260.0F;
    private static final float ratio265 = 600.0F;
    private static final float ratio266 = 280.0F;
    private static final float ratio267 = 738.0F;
    private static final float ratio268 = 34.0F;
    private static final float ratio269 = 308.0F;
    private static final float ratio270 = 600.0F;
    private static final float ratio271 = 68.0F;
    private static final float ratio272 = 76.0F;
    private static final int count198 = 8;
    private static final float ratio273 = 1058.0F;
    private static final float ratio274 = 260.0F;
    private static final float ratio275 = 540.0F;
    private static final float ratio276 = 206.0F;
    private static final float ratio277 = 1392.0F;
    private static final float ratio278 = 308.0F;
    private static final float ratio279 = 600.0F;
    private static final float ratio280 = 60.0F;
    private static final float ratio281 = 78.0F;
    private static final float ratio282 = 8.0F;
    private static final float ratio283 = 52.0F;
    private static final float ratio284 = 58.0F;
    private static final float ratio285 = 224.0F;
    private static final float ratio286 = 112.0F;
    private static final int count199 = -15263198;
    private static final int count200 = -669845;
    private static final AutoBuyManager.Server[] serverArray;
    private static final Object state106;
    private static final Object state107;
    private final AutoBuyManager autoBuyManager1;
    private final InlineTextField inlineTextField1;
    private final Map table22;
    private final Map table23;
    private final List entries28;
    private final Map table24;
    private final float[] ratioArray20;
    private final float[] ratioArray21;
    private final float[] ratioArray22;
    private final float[] ratioArray23;
    private final float[] ratioArray24;
    private final float[] ratioArray25;
    private final List entries29;
    private List entries30;
    private int count201;
    private int count202;
    private int count203;
    private String label208;
    private long stamp60;
    private float ratio287;
    private float ratio288;
    private float ratio289;
    private float ratio290;
    private float ratio291;
    private float ratio292;
    private float ratio293;
    private float ratio294;
    private float ratio295;
    private float ratio296;
    private float ratio297;
    private float ratio298;
    private float ratio299;
    private float ratio300;
    private float ratio301;
    private float ratio302;
    private float ratio303;
    private float ratio304;
    private float ratio305;
    private float ratio306;
    private float ratio307;
    private float ratio308;
    private float ratio309;
    private float ratio310;
    private float ratio311;
    private float ratio312;
    private float ratio313;
    private float ratio314;
    private float ratio315;
    private int count204;
    private boolean enabled65;
    private Object state108;
    private Object state109;
    private int count205;
    private int count206;
    private Object state110;
    private Object state111;
    private boolean enabled66;
    private boolean enabled67;
    private boolean enabled68;
    private String label209;
    private static final float ratio316 = 0.014F;
    private static final float ratio317 = 0.32F;

    public AutoBuyScreen() {
        super(Component.literal("AutoBuy"));

        this.autoBuyManager1 = AutoBuyManager.INSTANCE;
        Runnable task = resolveRunnable120();
        this.inlineTextField1 = new InlineTextField("Поиск любого предмета", 40, task);
        this.table22 = new HashMap();
        this.table23 = new IdentityHashMap();
        this.entries28 = new ArrayList();
        this.table24 = new HashMap();
        int i = ItemHelper.entries27.size();
        this.ratioArray20 = new float[i];
        int i2 = ItemHelper.entries27.size();
        this.ratioArray21 = new float[i2];
        int i3 = ItemHelper.entries27.size();
        this.ratioArray22 = new float[i3];
        int length = Array.getLength(serverArray);
        this.ratioArray23 = new float[length];
        int length2 = Array.getLength(serverArray);
        this.ratioArray24 = new float[length2];
        int length3 = Array.getLength(serverArray);
        this.ratioArray25 = new float[length3];
        this.entries29 = new ArrayList();
        List list = List.of();
        this.entries30 = list;
        this.count202 = -1;
        this.label208 = "";
        this.ratio293 = -1.0F;
        this.ratio294 = -1.0F;
        this.count204 = -1;
        this.count205 = -1;
        this.count206 = -1;
        this.label209 = "";
        this.ratio293 = runStep28(0) + 16.0F;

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
        }

    @Override
    public boolean shouldCloseOnEsc() {
        Object instance = this;
        return false;
        }

    public boolean check25() {
        return runStep240(this);
    }

    private static float compute17(int i) {
        return runStep28(i);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        extractRenderStateImpl(this, graphics, i, i2, f);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent var1_arg, boolean flag) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = instance;
        if (!((AutoBuyScreen)instance).enabled66) {
            float obj3 = ((AutoBuyScreen)instance).ratio287;
            int i = obj3 != 0.6F ? (!Float.isNaN(obj3) && !Float.isNaN(0.6F) ? Float.compare(obj3, 0.6F) : 1) : 0;
            if (i >= 0) {
                int width = ((AutoBuyScreen)instance).width;
                int height = ((AutoBuyScreen)instance).height;
                MenuTheme.Layout layout2 = MenuTheme.layout(width, height);
                double d = ((MouseButtonEvent)obj).x();
                float f = layout2.x(d);
                double d2 = ((MouseButtonEvent)obj).y();
                float f2 = layout2.y(d2);
                int i2 = ((MouseButtonEvent)obj).button();
                boolean flag2 = i2 == 1;
                int i3 = ((MouseButtonEvent)obj).button();
                boolean flag3 = i3 == 3;
                if (!flag2 || !UiDrawing.check20(f, f2, 1562.0F, 170.0F, 36.0F, 36.0F) && UiDrawing.check20(f, f2, 290.0F, 140.0F, 1340.0F, 800.0F)) {
                    if (flag2 && UiDrawing.check20(f, f2, 738.0F, 260.0F, 280.0F, 34.0F)) {
                        execStep937(instance);
                        if (!((AutoBuyScreen)instance).inlineTextField1.text.isEmpty()) {
                            int obj4 = f != 984.0F ? (!Float.isNaN(f) && !Float.isNaN(984.0F) ? Float.compare(f, 984.0F) : -1) : 0;
                            if (obj4 >= 0) {
                                ((AutoBuyScreen)instance).inlineTextField1.clear();
                                InlineTextField inlineTextField = ((AutoBuyScreen)instance).inlineTextField1;
                                inlineTextField.focused = true;
                                return true;
                            }
                        }

                        InlineTextField obj5 = ((AutoBuyScreen)instance).inlineTextField1;
                        obj5.focused = true;
                        ((AutoBuyScreen)instance).inlineTextField1.press(f);
                        return true;
                    }

                    InlineTextField obj6 = ((AutoBuyScreen)instance).inlineTextField1;
                    obj6.focused = false;
                    if (!flag2 && !flag3) {
                        return true;
                    }

                    int obj7 = 0;

                    while (true) {
                        int length = Array.getLength(serverArray);
                        if (obj7 >= length) {
                            int obj11 = 0;

                            while (true) {
                                int obj12 = ItemHelper.entries27.size();
                                if (obj11 >= obj12) {
                                    if (flag2 && UiDrawing.check20(f, f2, 1392.0F, 261.0F, 206.0F, 32.0F)) {
                                        execStep937(obj2);
                                        int i4 = f != 1482.0F
                                            ? (!Float.isNaN(f) && !Float.isNaN(1482.0F) ? Float.compare(f, 1482.0F) : 1)
                                            : 0;
                                        byte b;
                                        if (i4 < 0) {
                                            b = 0;
                                        } else {
                                            b = 1;
                                        }

                                        ((AutoBuyScreen)obj2).count203 = b;
                                        return true;
                                    }

                                    if (UiDrawing.check20(f, f2, 418.0F, 308.0F, 600.0F, 600.0F)) {
                                        if (flag2 && ((AutoBuyScreen)obj2).state108 != null) {
                                            execStep937(obj2);
                                            Map map = ((AutoBuyScreen)obj2).table22;
                                            Object keyResult = ItemHelperGoods.keyImpl(((AutoBuyScreen)obj2).state108);
                                            Object obj14 = map.get(keyResult);
                                            float[] floats2 = (float[])obj14;
                                            if (floats2 != null) {
                                                floats2[2] = 1.0F;
                                            }

                                            AutoBuyManager obj15 = ((AutoBuyScreen)obj2).autoBuyManager1;
                                            Object obj16 = ((AutoBuyScreen)obj2).state108;
                                            Object obj17 = AutoBuyManager.resolveObject216(obj15, obj16);
                                            if (obj17 != null) {
                                                ((AutoBuyScreen)obj2).count203 = 0;
                                                ((AutoBuyScreen)obj2).state111 = obj17;
                                                execStep249(obj2, obj17);
                                            } else if (((AutoBuyScreen)obj2).state110 != null && !((AutoBuyManager.Entry)((AutoBuyScreen)obj2).state110).enabled50) {
                                                ((AutoBuyScreen)obj2).state110 = null;
                                            }
                                        }

                                        return true;
                                    }

                                    if (((AutoBuyScreen)obj2).count203 == 0 && UiDrawing.check20(f, f2, 1058.0F, 308.0F, 540.0F, 600.0F)) {
                                        for (Object obj18 : ((AutoBuyScreen)obj2).entries29) {
                                            Object[] obj19 = (Object[])obj18;
                                            AutoBuyManager.Entry entry = (AutoBuyManager.Entry)obj19[0];
                                            float f4 = (Float)obj19[1];
                                            float f5 = (Float)obj19[2];
                                            if (UiDrawing.check20(f, f2, 1058.0F, f4, 540.0F, f5)) {
                                                if (flag3) {
                                                    Object obj20 = ((AutoBuyScreen)obj2).state110;
                                                    if (entry == obj20) {
                                                        ((AutoBuyScreen)obj2).enabled68 = false;
                                                        ((AutoBuyScreen)obj2).state110 = null;
                                                    }

                                                    AutoBuyManager.disableImpl(((AutoBuyScreen)obj2).autoBuyManager1, entry);
                                                    return true;
                                                }

                                                Object obj21 = ((AutoBuyScreen)obj2).state110;
                                                if (entry == obj21) {
                                                    float obj22 = f4 + 90.0F;
                                                    if (UiDrawing.check20(f, f2, 1072.0F, obj22, 512.0F, 34.0F)) {
                                                        if (!((AutoBuyScreen)obj2).enabled68) {
                                                            execStep249(obj2, entry);
                                                        }

                                                        return true;
                                                    }
                                                }

                                                execStep937(obj2);
                                                Object obj23 = ((AutoBuyScreen)obj2).state110;
                                                if (entry == obj23) {
                                                    ((AutoBuyScreen)obj2).state110 = null;
                                                } else {
                                                    execStep249(obj2, entry);
                                                }

                                                return true;
                                            }
                                        }
                                    }

                                    execStep937(obj2);
                                    return true;
                                }

                                if (flag2) {
                                    float obj13 = runStep28(obj11);
                                    if (UiDrawing.check20(f, f2, 330.0F, obj13, 56.0F, 56.0F)) {
                                        execStep937(obj2);
                                        float[] floats = ((AutoBuyScreen)obj2).ratioArray20;
                                        floats[obj11] = 1.0F;
                                        ((AutoBuyScreen)obj2).count201 = obj11;
                                        ((AutoBuyScreen)obj2).inlineTextField1.clear();
                                        return true;
                                    }
                                }

                                obj11++;
                            }
                        }

                        if (flag2) {
                            float obj8 = ((AutoBuyScreen)obj2).ratioArray23[obj7];
                            float f3 = ((AutoBuyScreen)obj2).ratioArray24[obj7];
                            if (UiDrawing.check20(f, f2, obj8, 172.0F, f3, 32.0F)) {
                                AutoBuyManager obj9 = ((AutoBuyScreen)obj2).autoBuyManager1;
                                Object obj10 = serverArray[obj7];
                                AutoBuyManager.serverImpl(obj9, obj10);
                                return true;
                            }
                        }

                        obj7++;
                    }
                }

                execStep244(instance);
                return true;
            }
        }

        return true;

        }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        Object instance = this;
        int width = ((AutoBuyScreen)instance).width;
        int height = ((AutoBuyScreen)instance).height;
        MenuTheme.Layout layout2 = MenuTheme.layout(width, height);
        float f = layout2.x(d);
        float f2 = layout2.y(d2);
        if (UiDrawing.check20(f, f2, 408.0F, 308.0F, 620.0F, 600.0F)) {
            float obj = ((AutoBuyScreen)instance).ratio298;
            float f3 = (float)d4 * 76.0F;
            float f4 = obj - f3;
            ((AutoBuyScreen)instance).ratio298 = f4;
        } else if (UiDrawing.check20(f, f2, 1048.0F, 308.0F, 560.0F, 600.0F)) {
            if (((AutoBuyScreen)instance).count203 == 0) {
                float obj2 = ((AutoBuyScreen)instance).ratio301;
                float f5 = (float)d4 * 68.0F;
                float f6 = obj2 - f5;
                ((AutoBuyScreen)instance).ratio301 = f6;
            } else {
                float obj3 = ((AutoBuyScreen)instance).ratio303;
                float f7 = (float)d4 * 58.0F;
                float f8 = obj3 - f7;
                ((AutoBuyScreen)instance).ratio303 = f8;
            }
        }

        return true;
        }

    @Override
    public boolean keyPressed(KeyEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (((AutoBuyScreen)instance).enabled66) {
            return true;
        }

        int obj2 = ((KeyEvent)obj).key();
        boolean flag;
        if (obj2 != 40 && obj2 != 88) {
            flag = false;
        } else {
            flag = true;
        }

        if (!((AutoBuyScreen)instance).enabled68) {
            if (((AutoBuyScreen)instance).inlineTextField1.focused) {
                if (obj2 == 41) {
                    if (((AutoBuyScreen)instance).inlineTextField1.text.isEmpty()) {
                        InlineTextField obj5 = ((AutoBuyScreen)instance).inlineTextField1;
                        obj5.focused = false;
                    } else {
                        ((AutoBuyScreen)instance).inlineTextField1.clear();
                    }

                    return true;
                } else if (flag) {
                    InlineTextField obj6 = ((AutoBuyScreen)instance).inlineTextField1;
                    obj6.focused = false;
                    return true;
                } else {
                    InlineTextField obj7 = ((AutoBuyScreen)instance).inlineTextField1;
                    Minecraft minecraft = ((AutoBuyScreen)instance).minecraft;
                    obj7.keyPressed((KeyEvent)obj, minecraft);
                    return true;
                }
            } else {
                if (obj2 == 9 && ((KeyEvent)obj).hasControlDown()) {
                    InlineTextField obj8 = ((AutoBuyScreen)instance).inlineTextField1;
                    obj8.focused = true;
                    return true;
                }

                if (obj2 == 41) {
                    if (!((AutoBuyScreen)instance).inlineTextField1.text.isEmpty()) {
                        ((AutoBuyScreen)instance).inlineTextField1.clear();
                    } else if (((AutoBuyScreen)instance).state110 != null) {
                        ((AutoBuyScreen)instance).state110 = null;
                    } else {
                        execStep244(instance);
                    }

                    return true;
                } else {
                    return ((AutoBuyScreen)instance).evalCheck425((KeyEvent)obj);
                }
            }
        } else {
            if (obj2 == 41 || flag || obj2 == 43) {
                execStep937(instance);
                return true;
            }

            if (obj2 != 42) {
                if (((KeyEvent)obj).isPaste()) {
                    String clipboard = ((AutoBuyScreen)instance).minecraft.keyboardHandler.getClipboard();
                    execStep585(instance, clipboard);
                    return true;
                } else {
                    return true;
                }
            } else {
                String obj3;
                if (!((KeyEvent)obj).hasControlDown() && !((AutoBuyScreen)instance).label209.isEmpty()) {
                    String obj4 = ((AutoBuyScreen)instance).label209;
                    int i = ((AutoBuyScreen)instance).label209.length() - 1;
                    obj3 = obj4.substring(0, i);
                } else {
                    obj3 = "";
                }

                ((AutoBuyScreen)instance).label209 = obj3;
                return true;
            }
        }
        }

    @Override
    public boolean charTyped(CharacterEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (((AutoBuyScreen)instance).enabled66 || Long.compare(((AutoBuyScreen)instance).stamp60, 0L) == 0) {
            return true;
        } else if (((AutoBuyScreen)instance).enabled68) {
            String obj2 = ((CharacterEvent)obj).codepointAsString();
            execStep585(instance, obj2);
            return true;
        } else if (((AutoBuyScreen)instance).inlineTextField1.focused) {
            return ((AutoBuyScreen)instance).inlineTextField1.charTyped((CharacterEvent)obj);
        } else if (((CharacterEvent)obj).isAllowedChatCharacter() && !Character.isWhitespace(((CharacterEvent)obj).codepoint())) {
            InlineTextField obj3 = ((AutoBuyScreen)instance).inlineTextField1;
            obj3.focused = true;
            return ((AutoBuyScreen)instance).inlineTextField1.charTyped((CharacterEvent)obj);
        } else {
            return ((AutoBuyScreen)instance).evalCheck424((CharacterEvent)obj);
        }
        }

    @Override
    public void onClose() {
        onCloseImpl(this);
    }

    @Override
    public void removed() {
        Object instance = this;
        execStep937(instance);
        AutoBuyManager.saveImpl(((AutoBuyScreen)instance).autoBuyManager1);
        if (((AutoBuyScreen)instance).enabled67 && ((AutoBuyScreen)instance).minecraft != null && ((AutoBuyScreen)instance).minecraft.textInputManager() != null) {
            ((AutoBuyScreen)instance).enabled67 = false;
            ((AutoBuyScreen)instance).minecraft.onTextInputFocusChange((GuiEventListener)instance, false);
        }
        }

    private static float[] lmb_logList_0(boolean flag, int i, int i2, AutoBuyManager.LogLine var3_arg) {
        Object obj = var3_arg;
        boolean flag2 = flag;
        float[] floats = new float[2];
        float f;
        if (flag2) {
            int obj2 = i - i2;
            f = -Math.min(Math.max(0, obj2), 10) * 0.04F;
        } else {
            f = 0.0F;
        }

        floats[0] = f;
        float f2 = i;
        floats[1] = f2;
        return (float[])(floats);
        }

    private boolean lmb_buyList_0(List var1_arg, AutoBuyManager.Entry var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        boolean flag;
        boolean flag2;
        label41: {
            Object obj4 = ((AutoBuyScreen)obj).table23.get(obj3);
            float[] floats = (float[])obj4;
            label25:
            if (!((List)obj2).contains(obj3)) {
                if (floats != null) {
                    float obj5 = floats[2];
                    int i = obj5 != 0.01F ? (!Float.isNaN(obj5) && !Float.isNaN(0.01F) ? Float.compare(obj5, 0.01F) : 1) : 0;
                    if (i >= 0) {
                        break label25;
                    }
                }

                flag = true;
                flag2 = true;
                break label41;
            }

            flag = false;
            flag2 = false;
        }

        if (flag2) {
            ((AutoBuyScreen)obj).table23.remove(obj3);
        }

        return flag;
        }

    private static float[] lmb_catalog_0(AutoBuyManager.Entry var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        float[] floats = new float[]{0.0F, 0.0F, 0.0F};
        byte b = 1;
        float f;
        if (obj != null && ((AutoBuyManager.Entry)obj).enabled50) {
            f = 1.0F;
        } else {
            f = 0.0F;
        }

        floats[b] = f;
        floats[2] = 0.0F;
        return (float[])(floats);
        }

    private static void lmb_new_0() {
        }

    private static Runnable resolveRunnable120() {
        return ((Runnable)(() -> { AutoBuyScreen.writeValue169(); }));
    }

    private static Function<String, float[]> resolveFunction70(AutoBuyManager.Entry entry) {
        return makeReturn43(entry);
    }

    private static Predicate<AutoBuyManager.Entry> resolvePredicate187(AutoBuyScreen autoBuyScreen, List list) {
        return makeReturn44(autoBuyScreen, list);
    }

    private static Function<AutoBuyManager.LogLine, float[]> resolveFunction31(boolean flag, int i, int i2) {
        return makeReturn45(flag, i, i2);
    }

    public boolean evalCheck424(CharacterEvent characterEvent) {
        return super.charTyped(characterEvent);
    }

    public static void extractRenderStateImpl(Object instance, Object obj, int i, int i2, float f) {
        boolean obj2;
        boolean flag;
        if (runStep240(instance) && !((AutoBuyScreen)instance).enabled66) {
            obj2 = true;
            flag = true;
        } else {
            obj2 = false;
            flag = false;
        }

        boolean obj3 = ((AutoBuyScreen)instance).enabled67;
        if (flag != obj3
            && ((AutoBuyScreen)instance).minecraft != null
            && ((AutoBuyScreen)instance).minecraft.getWindow() != null
            && ((AutoBuyScreen)instance).minecraft.textInputManager() != null) {
            ((AutoBuyScreen)instance).enabled67 = obj2;
            ((AutoBuyScreen)instance).minecraft.onTextInputFocusChange((GuiEventListener)instance, obj2);
        }

        long obj4 = System.nanoTime();
        int i3 = Long.compare(((AutoBuyScreen)instance).stamp60, 0L);
        float f2;
        if (i3 == 0) {
            f2 = 0.016F;
        } else {
            long obj5 = ((AutoBuyScreen)instance).stamp60;
            float f3 = (float)(obj4 - obj5) / 1.0E9F;
            f2 = Math.min(0.1F, f3);
        }

        ((AutoBuyScreen)instance).stamp60 = obj4;
        if (!((AutoBuyScreen)instance).enabled66) {
            float obj6 = ((AutoBuyScreen)instance).ratio309 + f2;
            ((AutoBuyScreen)instance).ratio309 = obj6;
        }

        execStep164(instance);
        float f4 = ((AutoBuyScreen)instance).ratio287;
        boolean flag2 = ((AutoBuyScreen)instance).enabled66;
        float f5;
        if (flag2) {
            f5 = -f2 / 0.18F;
        } else {
            f5 = f2 / 0.32F;
        }

        float obj7 = f4 + f5;
        float f6 = Math.min(1.0F, obj7);
        float f7 = Math.max(0.0F, f6);
        ((AutoBuyScreen)instance).ratio287 = f7;
        if (((AutoBuyScreen)instance).enabled66) {
            float obj8 = ((AutoBuyScreen)instance).ratio287;
            int i4 = obj8 != 0.0F ? (!Float.isNaN(obj8) && !Float.isNaN(0.0F) ? Float.compare(obj8, 0.0F) : -1) : 0;
            if (i4 == 0) {
                ((AutoBuyScreen)instance).minecraft.gui.setScreen((Screen)null);
                return;
            }
        }

        float obj9 = MenuTheme.smooth(((AutoBuyScreen)instance).ratio287);
        float f8 = 0.85F * obj9;
        UiComponent2.dim((GuiGraphicsExtractor)obj, f8);
        int i5 = ((GuiGraphicsExtractor)obj).guiWidth();
        int i6 = ((GuiGraphicsExtractor)obj).guiHeight();
        MenuTheme.Layout layout2 = MenuTheme.layout(i5, i6);
        MenuTheme.begin((GuiGraphicsExtractor)obj, layout2);
        double d = i;
        float f9 = layout2.x(d);
        ((AutoBuyScreen)instance).ratio288 = f9;
        double d2 = i2;
        float f10 = layout2.y(d2);
        ((AutoBuyScreen)instance).ratio289 = f10;
        int i7 = obj9 != 0.6F ? (!Float.isNaN(obj9) && !Float.isNaN(0.6F) ? Float.compare(obj9, 0.6F) : -1) : 0;
        boolean flag3 = i7 > 0;
        float f11 = ((GuiShapeRenderer)state105).opacity();
        Object obj10 = state105;
        float f12 = f11 * obj9;
        ((GuiShapeRenderer)obj10).draw41(f12);
        ((GuiGraphicsExtractor)obj).pose().pushMatrix();
        ((GuiGraphicsExtractor)obj).pose().translate(960.0F, 540.0F);
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj).pose();
        float f13 = 0.06F * obj9;
        float f14 = 0.94F + f13;
        float f15 = 0.06F * obj9;
        float f16 = 0.94F + f15;
        matrix3x2fStack.scale(f14, f16);
        Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)obj).pose();
        float f17 = -960.0F;
        float f18 = -540.0F;
        float f19 = (1.0F - obj9) * 14.0F;
        float f20 = f18 + f19;
        matrix3x2fStack2.translate(f17, f20);
        WidgetDrawing.drawPanel((GuiGraphicsExtractor)obj, 290.0F, 140.0F, 1340.0F, 800.0F, 18.0F);
        execStep552(instance, obj, f2);
        Object obj11 = state105;
        int i8 = UiDrawing.white(0.06F);
        ((GuiShapeRenderer)obj11).render191((GuiGraphicsExtractor)obj, 322.0F, 236.0F, 1276.0F, 1.0F, 0.0F, i8);
        execStep669(instance, obj, f2, flag3);
        execStep377(instance, obj, f2, obj4, flag3);
        ((GuiGraphicsExtractor)obj).nextStratum();
        Object obj12 = state105;
        int i9 = UiDrawing.white(0.06F);
        ((GuiShapeRenderer)obj12).render191((GuiGraphicsExtractor)obj, 1034.0F, 260.0F, 1.0F, 648.0F, 0.0F, i9);
        execStep569(instance, obj, f2, obj4, flag3);
        ((GuiGraphicsExtractor)obj).nextStratum();
        execStep362(instance, obj, f2, flag3);
        execStep147(instance, obj, f2);
        ((GuiGraphicsExtractor)obj).pose().popMatrix();
        ((GuiShapeRenderer)state105).draw41(f11);
        MenuTheme.end((GuiGraphicsExtractor)obj);
    }

    public boolean evalCheck425(KeyEvent keyEvent) {
        return super.keyPressed(keyEvent);
    }

    public static void onCloseImpl(Object instance) {
        execStep244(instance);
    }

    public static float runStep28(int i) {
        float obj = i * 64.0F;
        return 268.0F + obj;
    }

    public static boolean runStep240(Object obj) {
        return ((AutoBuyScreen)obj).inlineTextField1.focused || ((AutoBuyScreen)obj).enabled68;
    }

    public static void execStep147(Object obj, Object obj2, float f) {
        if (((AutoBuyScreen)obj).count205 >= 0) {
            int obj3 = ((AutoBuyScreen)obj).count205;
            ((AutoBuyScreen)obj).count206 = obj3;
            float f2 = runStep28(((AutoBuyScreen)obj).count205) + 28.0F;
            ((AutoBuyScreen)obj).ratio308 = f2;
        }

        float obj4 = ((AutoBuyScreen)obj).ratio307;
        int i = ((AutoBuyScreen)obj).count205;
        float f3;
        if (i >= 0) {
            f3 = 1.0F;
        } else {
            f3 = 0.0F;
        }

        float obj5 = UiDrawing.approach(obj4, f3, f, 16.0F);
        ((AutoBuyScreen)obj).ratio307 = obj5;
        float f4 = ((AutoBuyScreen)obj).ratio307;
        int i2 = f4 != 0.01F ? (!Float.isNaN(f4) && !Float.isNaN(0.01F) ? Float.compare(f4, 0.01F) : 1) : 0;
        if (i2 >= 0 && ((AutoBuyScreen)obj).count206 >= 0) {
            List obj6 = ItemHelper.entries27;
            int i3 = ((AutoBuyScreen)obj).count206;
            Object obj7 = obj6.get(i3);
            String str = ((ItemHelperCategory)obj7).label187;
            float f5 = UiDrawing.smooth(((AutoBuyScreen)obj).ratio307);
            float f6 = UiDrawing.width(UiDrawing.face15, str, 12.0F) + 24.0F;
            float f7 = (1.0F - f5) * 6.0F;
            float f8 = 402.0F - f7;
            float f9 = ((GuiShapeRenderer)state105).opacity();
            Object obj8 = state105;
            float f10 = f9 * f5;
            ((GuiShapeRenderer)obj8).draw41(f10);
            Object obj9 = state105;
            float f11 = ((AutoBuyScreen)obj).ratio308 - 15.0F;
            ((GuiShapeRenderer)obj9).render191((GuiGraphicsExtractor)obj2, f8, f11, f6, 30.0F, 9.0F, -15263198);
            FontRenderer.Face face = UiDrawing.face15;
            float f12 = f8 + 12.0F;
            float f13 = ((AutoBuyScreen)obj).ratio308;
            int i4 = UiDrawing.computeIndex47();
            UiDrawing.measure11((GuiGraphicsExtractor)obj2, "autobuy.railtip", face, str, f12, f13, 12.0F, i4);
            ((GuiShapeRenderer)state105).draw41(f9);
        }
    }

    public static void execStep164(Object obj) {
        String obj2 = ((AutoBuyScreen)obj).inlineTextField1.text.strip();
        int i = ((AutoBuyScreen)obj).count201;
        int i2 = ((AutoBuyScreen)obj).count202;
        if (i == i2) {
            String obj3 = ((AutoBuyScreen)obj).label208;
            if (obj2.equals(obj3)) {
                return;
            }
        }

        boolean empty = obj2.isEmpty();
        List list;
        if (empty) {
            list = ItemHelper.goods(((AutoBuyScreen)obj).count201);
        } else {
            list = ItemHelper.search(obj2);
        }

        ((AutoBuyScreen)obj).entries30 = list;
        int i3 = ((AutoBuyScreen)obj).count201;
        ((AutoBuyScreen)obj).count202 = i3;
        ((AutoBuyScreen)obj).label208 = obj2;
        ((AutoBuyScreen)obj).ratio298 = 0.0F;
        ((AutoBuyScreen)obj).ratio297 = 0.0F;
        ((AutoBuyScreen)obj).ratio310 = 0.0F;
    }

    public static void execStep244(Object obj) {
        execStep937(obj);
        InlineTextField inlineTextField = ((AutoBuyScreen)obj).inlineTextField1;
        inlineTextField.focused = false;
        ((AutoBuyScreen)obj).enabled66 = true;
    }

    public static void execStep249(Object obj, Object obj2) {
        ((AutoBuyScreen)obj).state110 = obj2;
        ((AutoBuyScreen)obj).enabled68 = true;
        int i = Long.compare(((AutoBuyManager.Entry)obj2).stamp27, 0L);
        String str;
        if (i > 0) {
            str = Long.toString(((AutoBuyManager.Entry)obj2).stamp27);
        } else {
            str = "";
        }

        ((AutoBuyScreen)obj).label209 = str;
    }

    public static void execStep362(Object obj, Object obj2, float f, boolean flag) {
        boolean obj3 = flag;
        if (((AutoBuyScreen)obj).state108 != null) {
            Object obj4 = ((AutoBuyScreen)obj).state108;
            ((AutoBuyScreen)obj).state109 = obj4;
        }

        float obj5 = ((AutoBuyScreen)obj).ratio304;
        Object obj6 = ((AutoBuyScreen)obj).state108;
        float f2;
        if (obj6 != null) {
            f2 = 1.0F;
        } else {
            f2 = 0.0F;
        }

        Object obj7 = ((AutoBuyScreen)obj).state108;
        float f3;
        if (obj7 != null) {
            f3 = 14.0F;
        } else {
            f3 = 20.0F;
        }

        float obj8 = UiDrawing.approach(obj5, f2, f, f3);
        ((AutoBuyScreen)obj).ratio304 = obj8;
        float f4 = ((AutoBuyScreen)obj).ratio304;
        int i = f4 != 0.01F ? (!Float.isNaN(f4) && !Float.isNaN(0.01F) ? Float.compare(f4, 0.01F) : 1) : 0;
        if (i >= 0 && ((AutoBuyScreen)obj).state109 != null) {
            float obj9 = ((AutoBuyScreen)obj).ratio305 + 40.0F;
            float f5 = ((AutoBuyScreen)obj).ratio306 + 56.0F;
            float f6 = obj9 + 224.0F;
            int i2 = f6 != 1614.0F ? (!Float.isNaN(f6) && !Float.isNaN(1614.0F) ? Float.compare(f6, 1614.0F) : -1) : 0;
            if (i2 > 0) {
                obj9 = ((AutoBuyScreen)obj).ratio305 + 28.0F - 224.0F;
            }

            float obj10 = f5 + 112.0F;
            int i3 = obj10 != 924.0F ? (!Float.isNaN(obj10) && !Float.isNaN(924.0F) ? Float.compare(obj10, 924.0F) : -1) : 0;
            if (i3 > 0) {
                f5 = ((AutoBuyScreen)obj).ratio306 + 12.0F - 112.0F;
            }

            float obj11 = UiDrawing.smooth(((AutoBuyScreen)obj).ratio304);
            float f7 = ((GuiShapeRenderer)state105).opacity();
            float f8 = (1.0F - obj11) * 4.0F;
            float f9 = f5 + f8;
            Object obj12 = state105;
            float f10 = f7 * obj11;
            ((GuiShapeRenderer)obj12).draw41(f10);
            Object obj13 = state105;
            float f11 = obj9 - 2.0F;
            float f12 = f9 + 6.0F;
            ((GuiShapeRenderer)obj13).render191((GuiGraphicsExtractor)obj2, f11, f12, 228.0F, 118.0F, 16.0F, 805306368);
            ((GuiShapeRenderer)state105).render191((GuiGraphicsExtractor)obj2, obj9, f9, 224.0F, 112.0F, 12.0F, -15263198);
            Object obj14 = state105;
            float f13 = obj9 + 12.0F;
            float f14 = f9 + 12.0F;
            int i4 = UiDrawing.white(0.05F);
            ((GuiShapeRenderer)obj14).render191((GuiGraphicsExtractor)obj2, f13, f14, 36.0F, 36.0F, 9.0F, i4);
            if (obj3) {
                int obj15 = obj11 != 0.6F ? (!Float.isNaN(obj11) && !Float.isNaN(0.6F) ? Float.compare(obj11, 0.6F) : -1) : 0;
                if (obj15 > 0) {
                    Object stackResult = ItemHelperGoods.stackImpl(((AutoBuyScreen)obj).state109);
                    float f15 = obj9 + 18.0F;
                    float f16 = f9 + 18.0F;
                    HudDrawing.item((GuiGraphicsExtractor)obj2, (ItemStack)stackResult, f15, f16, 24.0F);
                }
            }

            FontRenderer.Face obj16 = UiDrawing.face16;
            FontRenderer.Face face = UiDrawing.face16;
            Object nameResult = ItemHelperGoods.nameImpl(((AutoBuyScreen)obj).state109);
            String str = UiDrawing.resolveLabel5(face, (String)nameResult, 13.0F, 154.0F);
            float f17 = obj9 + 58.0F;
            float f18 = f9 + 21.5F;
            int i5 = UiDrawing.computeIndex47();
            UiDrawing.measure11((GuiGraphicsExtractor)obj2, "autobuy.tip.name", obj16, str, f17, f18, 13.0F, i5);
            Object obj17 = ItemHelperGoods.resolveObject414(((AutoBuyScreen)obj).state109);
            FontRenderer.Face face2 = UiDrawing.face18;
            String str2 = UiDrawing.resolveLabel5(UiDrawing.face18, (String)obj17, 10.0F, 154.0F);
            float f19 = obj9 + 58.0F;
            float f20 = f9 + 37.5F;
            int i6 = MenuTheme.mute();
            UiDrawing.measure11((GuiGraphicsExtractor)obj2, "autobuy.tip.id", face2, str2, f19, f20, 10.0F, i6);
            Object obj18 = state105;
            float f21 = obj9 + 12.0F;
            float f22 = f9 + 58.0F;
            int i7 = UiDrawing.white(0.06F);
            ((GuiShapeRenderer)obj18).render191((GuiGraphicsExtractor)obj2, f21, f22, 200.0F, 1.0F, 0.0F, i7);
            FontRenderer.Face face3 = UiDrawing.face14;
            float f23 = obj9 + 12.0F;
            float f24 = f9 + 76.0F;
            int i8 = MenuTheme.sub();
            UiDrawing.text((GuiGraphicsExtractor)obj2, face3, "Средняя цена", f23, f24, 11.0F, i8);
            AutoBuyManager autoBuyManager = ((AutoBuyScreen)obj).autoBuyManager1;
            Object keyResult = ItemHelperGoods.keyImpl(((AutoBuyScreen)obj).state109);
            long marketResult = AutoBuyManager.marketImpl(autoBuyManager, keyResult);
            int i9 = Long.compare(marketResult, 0L);
            String str3;
            if (i9 > 0) {
                str3 = AutoBuyManager.money(marketResult);
            } else {
                str3 = "нет данных";
            }

            int obj19 = Long.compare(marketResult, 0L);
            FontRenderer.Face face4;
            if (obj19 > 0) {
                face4 = UiDrawing.face18;
            } else {
                face4 = UiDrawing.face14;
            }

            int obj20 = Long.compare(marketResult, 0L);
            float f25;
            if (obj20 > 0) {
                f25 = 12.0F;
            } else {
                f25 = 11.0F;
            }

            float obj21 = obj9 + 224.0F - 12.0F;
            float f26 = UiDrawing.width(face4, str3, f25);
            float f27 = obj21 - f26;
            float f28 = f9 + 76.0F;
            int i10 = Long.compare(marketResult, 0L);
            int i11;
            if (i10 > 0) {
                i11 = UiDrawing.computeIndex47();
            } else {
                i11 = MenuTheme.mute();
            }

            UiDrawing.measure11((GuiGraphicsExtractor)obj2, "autobuy.tip.market", face4, str3, f27, f28, f25, i11);
            AutoBuyManager autoBuyManager2 = ((AutoBuyScreen)obj).autoBuyManager1;
            Object keyResult2 = ItemHelperGoods.keyImpl(((AutoBuyScreen)obj).state109);
            Object findResult = AutoBuyManager.findImpl(autoBuyManager2, keyResult2);
            String str4;
            if (findResult != null && ((AutoBuyManager.Entry)findResult).enabled50) {
                str4 = "Нажмите, чтобы убрать из списка";
            } else {
                str4 = "Нажмите, чтобы добавить в список";
            }

            FontRenderer.Face obj22 = UiDrawing.face14;
            keyResult2 = obj9 + 12.0F;
            float f29 = f9 + 96.0F;
            int i12 = MenuTheme.mute();
            UiDrawing.measure11((GuiGraphicsExtractor)obj2, "autobuy.tip.hint", obj22, str4, (float)keyResult2, f29, 11.0F, i12);
            ((GuiShapeRenderer)state105).draw41(f7);
        }
    }

    public static void execStep377(Object obj, Object obj2, float f, long l, boolean flag) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        boolean flag2 = flag;
        boolean blank = ((AutoBuyScreen)obj).inlineTextField1.text.isBlank();
        boolean flag3 = !blank;
        String str;
        if (flag3) {
            str = "Поиск";
        } else {
            List obj5 = ItemHelper.entries27;
            int i = ((AutoBuyScreen)obj).count201;
            Object obj6 = obj5.get(i);
            str = ((ItemHelperCategory)obj6).label187;
        }

        float obj7 = ((AutoBuyScreen)obj).ratio309;
        int i2 = obj7 != 0.7F ? (!Float.isNaN(obj7) && !Float.isNaN(0.7F) ? Float.compare(obj7, 0.7F) : 1) : 0;
        if (i2 < 0) {
            FontRenderer.Face obj8 = UiDrawing.face16;
            int i3 = UiDrawing.computeIndex47();
            calcScalar20(obj, obj2, obj8, str, 418.0F, 277.0F, 17.0F, i3, 0.14F);
        } else {
            FontRenderer.Face obj9 = UiDrawing.face16;
            int i4 = UiDrawing.computeIndex47();
            UiDrawing.measure11((GuiGraphicsExtractor)obj2, "autobuy.title", obj9, str, 418.0F, 277.0F, 17.0F, i4);
        }

        float obj10 = ((AutoBuyScreen)obj).ratio292;
        boolean focused = ((AutoBuyScreen)obj).inlineTextField1.focused;
        float f3;
        if (focused) {
            f3 = 1.0F;
        } else {
            float obj11 = ((AutoBuyScreen)obj).ratio288;
            float f4 = ((AutoBuyScreen)obj).ratio289;
            if (UiDrawing.check20(obj11, f4, 738.0F, 260.0F, 280.0F, 34.0F)) {
                f3 = 0.5F;
            } else {
                f3 = 0.0F;
            }
        }

        float obj12 = UiDrawing.approach(obj10, f3, f, 16.0F);
        ((AutoBuyScreen)obj).ratio292 = obj12;
        float f5 = ((AutoBuyScreen)obj).ratio314;
        boolean focused2 = ((AutoBuyScreen)obj).inlineTextField1.focused;
        float f6;
        if (focused2) {
            f6 = 1.0F;
        } else {
            f6 = 0.0F;
        }

        float obj13 = UiDrawing.approach(f5, f6, f, 14.0F);
        ((AutoBuyScreen)obj).ratio314 = obj13;
        Object obj14 = state105;
        float f7 = ((AutoBuyScreen)obj).ratio292;
        float f8 = 0.03F * f7;
        int i5 = UiDrawing.white(0.04F + f8);
        ((GuiShapeRenderer)obj14).render191((GuiGraphicsExtractor)obj2, 738.0F, 260.0F, 280.0F, 34.0F, 10.0F, i5);
        float f9 = ((AutoBuyScreen)obj).ratio314;
        int i6 = f9 != 0.01F ? (!Float.isNaN(f9) && !Float.isNaN(0.01F) ? Float.compare(f9, 0.01F) : -1) : 0;
        if (i6 > 0) {
            Object obj15 = state105;
            float f10 = ((AutoBuyScreen)obj).ratio314;
            int i7 = UiDrawing.accent(0.45F * f10);
            ((GuiShapeRenderer)obj15).outline((GuiGraphicsExtractor)obj2, 738.0F, 260.0F, 280.0F, 34.0F, 10.0F, i7, 1.0F);
        }

        float obj16 = ((AutoBuyScreen)obj).ratio314;
        float f11 = 14.0F + obj16;
        int i8 = MenuTheme.mute();
        int i9 = UiDrawing.accent();
        float f12 = ((AutoBuyScreen)obj).ratio314;
        int i10 = UiDrawing.mix(i8, i9, f12);
        UiDrawing.render37((GuiGraphicsExtractor)obj2, "search", 757.0F, 277.0F, f11, i10);
        InlineTextField inlineTextField = ((AutoBuyScreen)obj).inlineTextField1;
        int i11 = UiDrawing.computeIndex47();
        int i12 = MenuTheme.mute();
        inlineTextField.draw((GuiGraphicsExtractor)obj2, 772.0F, 277.0F, 194.0F, 13.0F, i11, i12, f, l);
        if (((AutoBuyScreen)obj).inlineTextField1.text.isEmpty()) {
            if (!((AutoBuyScreen)obj).inlineTextField1.focused) {
                FontRenderer.Face obj17 = UiDrawing.face18;
                float f13 = UiDrawing.width(UiDrawing.face18, "Ctrl F", 10.0F);
                float f14 = 1004.0F - f13;
                int i13 = MenuTheme.sub();
                calcScalar20(obj, obj2, obj17, "Ctrl F", f14, 277.5F, 10.0F, i13, 0.3F);
            }
        } else {
            float obj18 = ((AutoBuyScreen)obj).ratio291;
            float f15 = ((AutoBuyScreen)obj).ratio288;
            float f16 = ((AutoBuyScreen)obj).ratio289;
            boolean flag4 = UiDrawing.check20(f15, f16, 984.0F, 260.0F, 34.0F, 34.0F);
            float f17;
            if (flag4) {
                f17 = 1.0F;
            } else {
                f17 = 0.0F;
            }

            float obj19 = UiDrawing.approach(obj18, f17, f, 16.0F);
            ((AutoBuyScreen)obj).ratio291 = obj19;
            int i14 = MenuTheme.mute();
            int i15 = UiDrawing.computeIndex47();
            float f18 = ((AutoBuyScreen)obj).ratio291;
            int i16 = UiDrawing.mix(i14, i15, f18);
            UiDrawing.render37((GuiGraphicsExtractor)obj2, "x", 1001.0F, 277.0F, 12.0F, i16);
        }

        float obj20 = (((AutoBuyScreen)obj).entries30.size() + 8 - 1) / 8 * 76.0F - 8.0F;
        float f19 = Math.max(0.0F, obj20);
        ((AutoBuyScreen)obj).ratio299 = f19;
        float f20 = ((AutoBuyScreen)obj).ratio298;
        float f21 = ((AutoBuyScreen)obj).ratio299 - 600.0F;
        float f22 = Math.max(0.0F, f21);
        float f23 = Math.min(f20, f22);
        float f24 = Math.max(0.0F, f23);
        ((AutoBuyScreen)obj).ratio298 = f24;
        float f25 = ((AutoBuyScreen)obj).ratio297;
        float f26 = ((AutoBuyScreen)obj).ratio298;
        float f27 = UiDrawing.approach(f25, f26, f, 18.0F);
        ((AutoBuyScreen)obj).ratio297 = f27;
        float f28 = ((AutoBuyScreen)obj).ratio288;
        float f29 = ((AutoBuyScreen)obj).ratio289;
        boolean flag5 = UiDrawing.check20(f28, f29, 418.0F, 308.0F, 600.0F, 600.0F);
        ((AutoBuyScreen)obj).state108 = null;
        float f30 = ((AutoBuyScreen)obj).ratio310 + f;
        ((AutoBuyScreen)obj).ratio310 = f30;
        float f31 = ((GuiShapeRenderer)state105).opacity();
        execStep93(obj, obj2, 414.0F, 308.0F, 608.0F, 600.0F);
        int i17 = 0;

        while (true) {
            int obj21 = ((AutoBuyScreen)obj3).entries30.size();
            if (i17 >= obj21) {
                ((GuiShapeRenderer)state105).draw41(f31);
                execStep640(obj3, obj4);
                boolean empty = ((AutoBuyScreen)obj3).entries30.isEmpty();
                float f82;
                if (empty) {
                    f82 = UiDrawing.approach(((AutoBuyScreen)obj3).ratio311, 1.0F, f2, 9.0F);
                } else {
                    f82 = 0.0F;
                }

                ((AutoBuyScreen)obj3).ratio311 = f82;
                float f83 = ((AutoBuyScreen)obj3).ratio311;
                int i28 = f83 != 0.01F ? (!Float.isNaN(f83) && !Float.isNaN(0.01F) ? Float.compare(f83, 0.01F) : -1) : 0;
                if (i28 > 0) {
                    float obj38 = ((AutoBuyScreen)obj3).ratio311;
                    execStep502(obj4, "search", "Ничего не нашлось", "Попробуйте другое название", 718.0F, 488.0F, obj38);
                }

                return;
            }

            Object obj22 = ((AutoBuyScreen)obj3).entries30.get(i17);
            ItemHelperGoods goods = (ItemHelperGoods)obj22;
            int i18 = i17 % 8;
            int i19 = i17 / 8;
            float f32 = i18 * 76.0F;
            float f33 = 418.0F + f32;
            float f34 = i19 * 76.0F;
            float f35 = 308.0F + f34;
            float f36 = ((AutoBuyScreen)obj3).ratio297;
            float f37 = f35 - f36;
            float f38 = f37 + 68.0F;
            int i20 = f38 != 308.0F ? (!Float.isNaN(f38) && !Float.isNaN(308.0F) ? Float.compare(f38, 308.0F) : 1) : 0;
            if (i20 >= 0) {
                int obj23 = f37 != 908.0F ? (!Float.isNaN(f37) && !Float.isNaN(908.0F) ? Float.compare(f37, 908.0F) : -1) : 0;
                if (obj23 <= 0) {
                    Object obj25;
                    boolean flag6;
                    label177: {
                        AutoBuyManager obj24 = ((AutoBuyScreen)obj3).autoBuyManager1;
                        Object keyResult = ItemHelperGoods.keyImpl(goods);
                        obj25 = AutoBuyManager.findImpl(obj24, keyResult);
                        if (flag5) {
                            float obj26 = ((AutoBuyScreen)obj3).ratio288;
                            float f39 = ((AutoBuyScreen)obj3).ratio289;
                            if (UiDrawing.check20(obj26, f39, f33, f37, 68.0F, 68.0F)) {
                                flag6 = true;
                                break label177;
                            }
                        }

                        flag6 = false;
                    }

                    if (flag6) {
                        ((AutoBuyScreen)obj3).state108 = goods;
                        ((AutoBuyScreen)obj3).ratio305 = f33;
                        ((AutoBuyScreen)obj3).ratio306 = f37;
                    }

                    Map obj27 = ((AutoBuyScreen)obj3).table22;
                    Object keyResult2 = ItemHelperGoods.keyImpl(goods);
                    Function func = resolveFunction70((AutoBuyManager.Entry)obj25);
                    Object obj28 = obj27.computeIfAbsent(keyResult2, func);
                    float[] floats = (float[])obj28;
                    float f40 = floats[0];
                    float f41;
                    if (flag6) {
                        f41 = 1.0F;
                    } else {
                        f41 = 0.0F;
                    }

                    float obj29 = UiDrawing.approach(f40, f41, f2, 18.0F);
                    floats[0] = obj29;
                    byte b = 1;
                    float f42 = floats[1];
                    float f43;
                    if (obj25 != null && ((AutoBuyManager.Entry)obj25).enabled50) {
                        f43 = 1.0F;
                    } else {
                        f43 = 0.0F;
                    }

                    obj29 = UiDrawing.approach(f42, f43, f2, 14.0F);
                    floats[b] = obj29;
                    float f44 = UiDrawing.approach(floats[2], 0.0F, f2, 8.0F);
                    floats[2] = f44;
                    float f45 = ((AutoBuyScreen)obj3).ratio310;
                    float f46 = Math.min(i18 + i19, 16) * 0.022F;
                    float f47 = calcScalar102((f45 - f46) / 0.26F);
                    float f48 = UiDrawing.smooth(f47);
                    int i21 = f48 != 0.001F ? (!Float.isNaN(f48) && !Float.isNaN(0.001F) ? Float.compare(f48, 0.001F) : 1) : 0;
                    if (i21 > 0) {
                        float obj30 = f33 + 34.0F;
                        float f49 = f37 + 34.0F;
                        Object obj31 = state105;
                        float f50 = f31 * f48;
                        ((GuiShapeRenderer)obj31).draw41(f50);
                        float f51 = calcScalar118(f47);
                        float f52 = 0.16F * f51;
                        float f53 = 0.84F + f52;
                        float f54 = floats[2];
                        float f55 = 0.08F * f54;
                        float f56 = 1.0F - f55;
                        float f57 = f53 * f56;
                        float f58 = (1.0F - f48) * 10.0F;
                        execStep287(obj4, obj30, f49, f57, f58);
                        Object obj32 = state105;
                        float f59 = floats[0];
                        float f60 = 0.04F * f59;
                        int i22 = UiDrawing.white(0.04F + f60);
                        float f61 = floats[0];
                        float f62 = 0.07F * f61;
                        int i23 = UiDrawing.accent(0.17F + f62);
                        float f63 = floats[1];
                        int i24 = UiDrawing.mix(i22, i23, f63);
                        ((GuiShapeRenderer)obj32).render191((GuiGraphicsExtractor)obj4, f33, f37, 68.0F, 68.0F, 12.0F, i24);
                        float f64 = floats[1];
                        int i25 = f64 != 0.01F ? (!Float.isNaN(f64) && !Float.isNaN(0.01F) ? Float.compare(f64, 0.01F) : -1) : 0;
                        if (i25 > 0) {
                            float obj33 = calcScalar118(floats[1]);
                            Object obj34 = state105;
                            float f65 = floats[1];
                            int i26 = UiDrawing.accent(0.5F * f65);
                            ((GuiShapeRenderer)obj34).outline((GuiGraphicsExtractor)obj4, f33, f37, 68.0F, 68.0F, 12.0F, i26, 1.0F);
                            Object obj35 = state105;
                            float f66 = f33 + 68.0F - 11.0F;
                            float f67 = 3.0F * obj33;
                            float f68 = f66 - f67;
                            float f69 = f37 + 8.0F;
                            float f70 = 3.0F * obj33;
                            float f71 = f69 - f70 + 3.0F;
                            float f72 = 6.0F * obj33;
                            float f73 = 6.0F * obj33;
                            float f74 = 3.0F * obj33;
                            int i27 = UiDrawing.accent();
                            ((GuiShapeRenderer)obj35).render191((GuiGraphicsExtractor)obj4, f68, f71, f72, f73, f74, i27);
                        }

                        if (flag2) {
                            int obj36 = f47 != 0.35F ? (!Float.isNaN(f47) && !Float.isNaN(0.35F) ? Float.compare(f47, 0.35F) : -1) : 0;
                            if (obj36 > 0) {
                                float obj37 = floats[0];
                                float f75 = 0.1F * obj37;
                                float f76 = 1.0F + f75;
                                float f77 = -2.0F;
                                float f78 = floats[0];
                                float f79 = f77 * f78;
                                execStep287(obj4, obj30, f49, f76, f79);
                                Object stackResult = ItemHelperGoods.stackImpl(goods);
                                float f80 = f33 + 14.0F;
                                float f81 = f37 + 14.0F;
                                HudDrawing.item((GuiGraphicsExtractor)obj4, (ItemStack)stackResult, f80, f81, 40.0F);
                                ((GuiGraphicsExtractor)obj4).pose().popMatrix();
                            }
                        }

                        ((GuiGraphicsExtractor)obj4).pose().popMatrix();
                    }
                }
            }

            i17++;
        }
    }

    public static void execStep552(Object obj, Object obj2, float f) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        FontRenderer.Face face = UiDrawing.face16;
        int i = UiDrawing.computeIndex47();
        calcScalar20(obj, obj2, face, "Автобай", 322.0F, 179.0F, 20.0F, i, 0.04F);
        FontRenderer.Face face2 = UiDrawing.face14;
        int i2 = MenuTheme.sub();
        calcScalar20(obj, obj2, face2, "Скупает предметы на аукционе, как только они дешевле вашей цены", 322.0F, 202.0F, 12.5F, i2, 0.1F);
        float f3 = ((AutoBuyScreen)obj).ratio290;
        float f4 = ((AutoBuyScreen)obj).ratio288;
        float f5 = ((AutoBuyScreen)obj).ratio289;
        boolean flag = UiDrawing.check20(f4, f5, 1562.0F, 170.0F, 36.0F, 36.0F);
        float f6;
        if (flag) {
            f6 = 1.0F;
        } else {
            f6 = 0.0F;
        }

        float obj5 = UiDrawing.approach(f3, f6, f, 16.0F);
        ((AutoBuyScreen)obj).ratio290 = obj5;
        Object obj6 = state105;
        float f7 = ((AutoBuyScreen)obj).ratio290;
        float f8 = 0.06F * f7;
        int i3 = UiDrawing.white(0.05F + f8);
        ((GuiShapeRenderer)obj6).render191((GuiGraphicsExtractor)obj2, 1562.0F, 170.0F, 36.0F, 36.0F, 10.0F, i3);
        float f9 = ((AutoBuyScreen)obj).ratio290;
        float f10 = 2.0F * f9;
        float f11 = 14.0F + f10;
        int i4 = MenuTheme.sub();
        int i5 = UiDrawing.computeIndex47();
        float f12 = ((AutoBuyScreen)obj).ratio290;
        int i6 = UiDrawing.mix(i4, i5, f12);
        UiDrawing.render37((GuiGraphicsExtractor)obj2, "x", 1580.0F, 188.0F, f11, i6);
        int i7 = Array.getLength(serverArray) - 1;
        int i8 = 2 * i7;
        float f13 = 8 + i8;
        int i9 = 0;

        while (true) {
            int length = Array.getLength(serverArray);
            if (i9 >= length) {
                float obj8 = 1546.0F - f13;
                Object obj9 = state105;
                int i10 = UiDrawing.white(0.04F);
                ((GuiShapeRenderer)obj9).render191((GuiGraphicsExtractor)obj2, obj8, 168.0F, f13, 40.0F, 12.0F, i10);
                float f17 = obj8 + 4.0F;
                int i11 = 0;
                int i12 = 0;

                while (true) {
                    int length2 = Array.getLength(serverArray);
                    if (i12 >= length2) {
                        float obj13 = ((AutoBuyScreen)obj3).ratio294;
                        int i13 = obj13 != 0.0F ? (!Float.isNaN(obj13) && !Float.isNaN(0.0F) ? Float.compare(obj13, 0.0F) : 1) : 0;
                        float f18;
                        if (i13 < 0) {
                            f18 = ((AutoBuyScreen)obj3).ratioArray23[i11];
                        } else {
                            float obj14 = ((AutoBuyScreen)obj3).ratio294;
                            float f19 = ((AutoBuyScreen)obj3).ratioArray23[i11];
                            f18 = UiDrawing.approach(obj14, f19, f, 16.0F);
                        }

                        ((AutoBuyScreen)obj3).ratio294 = f18;
                        float f20 = ((AutoBuyScreen)obj3).ratio295;
                        int i14 = f20 != 0.0F ? (!Float.isNaN(f20) && !Float.isNaN(0.0F) ? Float.compare(f20, 0.0F) : 1) : 0;
                        float f21;
                        if (i14 <= 0) {
                            f21 = ((AutoBuyScreen)obj3).ratioArray24[i11];
                        } else {
                            float obj15 = ((AutoBuyScreen)obj3).ratio295;
                            float f22 = ((AutoBuyScreen)obj3).ratioArray24[i11];
                            f21 = UiDrawing.approach(obj15, f22, f, 16.0F);
                        }

                        ((AutoBuyScreen)obj3).ratio295 = f21;
                        Object obj16 = state105;
                        float f23 = ((AutoBuyScreen)obj3).ratio294;
                        float f24 = ((AutoBuyScreen)obj3).ratio295;
                        int i15 = UiDrawing.accent(0.18F);
                        ((GuiShapeRenderer)obj16).render191((GuiGraphicsExtractor)obj2, f23, 172.0F, f24, 32.0F, 9.0F, i15);
                        int i16 = 0;

                        while (true) {
                            int length3 = Array.getLength(serverArray);
                            if (i16 >= length3) {
                                return;
                            }

                            float obj17 = ((AutoBuyScreen)obj3).ratio288;
                            float f25 = ((AutoBuyScreen)obj3).ratio289;
                            float f26 = ((AutoBuyScreen)obj3).ratioArray23[i16];
                            float f27 = ((AutoBuyScreen)obj3).ratioArray24[i16];
                            boolean flag2 = UiDrawing.check20(obj17, f25, f26, 172.0F, f27, 32.0F);
                            float[] floats = ((AutoBuyScreen)obj3).ratioArray25;
                            float f28 = ((AutoBuyScreen)obj3).ratioArray25[i16];
                            float f29;
                            if (i16 == i11) {
                                f29 = 1.0F;
                            } else if (flag2) {
                                f29 = 0.5F;
                            } else {
                                f29 = 0.0F;
                            }

                            float obj18 = UiDrawing.approach(f28, f29, f2, 14.0F);
                            floats[i16] = obj18;
                            float f30 = ((AutoBuyScreen)obj3).ratioArray23[i16] + 20.0F;
                            float f31 = ((AutoBuyScreen)obj3).ratioArray25[i16];
                            float f32 = 0.06F * f31;
                            float f33 = 1.0F + f32;
                            execStep287(obj4, f30, 188.0F, f33, 0.0F);
                            Object obj19 = state105;
                            String str2 = serverArray[i16].label182;
                            String str3 = ("textures/gui/servers/" + str2 + ".png");
                            Identifier id = Identifier.fromNamespaceAndPath("veylance", str3);
                            float f34 = ((AutoBuyScreen)obj3).ratioArray23[i16] + 10.0F;
                            ((GuiShapeRenderer)obj19)
                                .render190((GuiGraphicsExtractor)obj4, id, f34, 178.0F, 20.0F, 20.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1, false);
                            ((GuiGraphicsExtractor)obj4).pose().popMatrix();
                            FontRenderer.Face face4 = UiDrawing.face15;
                            String str4 = serverArray[i16].label181;
                            float f35 = ((AutoBuyScreen)obj3).ratioArray23[i16] + 38.0F;
                            int i17 = MenuTheme.sub();
                            int i18 = UiDrawing.computeIndex47();
                            float f36 = ((AutoBuyScreen)obj3).ratioArray25[i16];
                            int i19 = UiDrawing.mix(i17, i18, f36);
                            float f37 = i16;
                            float f38 = 0.05F * f37;
                            float f39 = 0.08F + f38;
                            calcScalar20(obj3, obj4, face4, str4, f35, 188.0F, 12.5F, i19, f39);
                            i16++;
                        }
                    }

                    float[] obj10 = ((AutoBuyScreen)obj3).ratioArray23;
                    obj10[i12] = f17;
                    Object obj11 = serverArray[i12];
                    AutoBuyManager.Server server = ((AutoBuyScreen)obj3).autoBuyManager1.server1;
                    if (obj11 == server) {
                        i11 = i12;
                    }

                    float obj12 = ((AutoBuyScreen)obj3).ratioArray24[i12] + 2.0F;
                    f17 += obj12;
                    i12++;
                }
            }

            float[] obj7 = ((AutoBuyScreen)obj3).ratioArray24;
            FontRenderer.Face face3 = UiDrawing.face15;
            String str = serverArray[i9].label181;
            float f14 = UiDrawing.width(face3, str, 12.5F);
            float f15 = 38.0F + f14 + 14.0F;
            obj7[i9] = f15;
            float f16 = ((AutoBuyScreen)obj3).ratioArray24[i9];
            f13 += f16;
            i9++;
        }

    }

    public static void execStep569(Object obj, Object obj2, float f, long l, boolean flag) {
        boolean obj3 = flag;
        FontRenderer.Face face = UiDrawing.face16;
        int i = UiDrawing.computeIndex47();
        calcScalar20(obj, obj2, face, "Список покупок", 1058.0F, 277.0F, 17.0F, i, 0.18F);
        float f2 = ((AutoBuyScreen)obj).ratio296;
        float f3 = ((AutoBuyScreen)obj).count203;
        float f4 = UiDrawing.approach(f2, f3, f, 16.0F);
        ((AutoBuyScreen)obj).ratio296 = f4;
        float f5 = UiDrawing.smooth(((AutoBuyScreen)obj).ratio296);
        Object obj4 = state105;
        int i2 = UiDrawing.white(0.04F);
        ((GuiShapeRenderer)obj4).render191((GuiGraphicsExtractor)obj2, 1392.0F, 261.0F, 206.0F, 32.0F, 10.0F, i2);
        Object obj5 = state105;
        float f6 = 89.0F * f5;
        float f7 = 1395.0F + f6;
        float f8 = 25.0F * f5;
        float f9 = 86.0F + f8;
        int i3 = UiDrawing.accent(0.18F);
        ((GuiShapeRenderer)obj5).render191((GuiGraphicsExtractor)obj2, f7, 264.0F, f9, 26.0F, 8.0F, i3);
        FontRenderer.Face face2 = UiDrawing.face15;
        int i4 = UiDrawing.computeIndex47();
        int i5 = MenuTheme.sub();
        int i6 = UiDrawing.mix(i4, i5, f5);
        calcScalar47(obj, obj2, face2, "Список", 1438.0F, 277.0F, 12.0F, i6, 0.24F);
        FontRenderer.Face face3 = UiDrawing.face15;
        int i7 = MenuTheme.sub();
        int i8 = UiDrawing.computeIndex47();
        int i9 = UiDrawing.mix(i7, i8, f5);
        calcScalar47(obj, obj2, face3, "Лог покупок", 1539.5F, 277.0F, 12.0F, i9, 0.28F);
        int i10 = ((AutoBuyScreen)obj).count203;
        int i11 = ((AutoBuyScreen)obj).count204;
        if (i10 != i11) {
            if (((AutoBuyScreen)obj).count203 == 1) {
                ((AutoBuyScreen)obj).table24.clear();
            }

            int obj6 = ((AutoBuyScreen)obj).count203;
            ((AutoBuyScreen)obj).count204 = obj6;
        }

        float obj7 = ((GuiShapeRenderer)state105).opacity();
        ((AutoBuyScreen)obj).entries29.clear();
        int i12 = f5 != 0.99F ? (!Float.isNaN(f5) && !Float.isNaN(0.99F) ? Float.compare(f5, 0.99F) : 1) : 0;
        if (i12 < 0) {
            boolean obj10;
            label78: {
                Object obj8 = state105;
                float f10 = 1.0F - f5;
                float f11 = obj7 * f10;
                ((GuiShapeRenderer)obj8).draw41(f11);
                if (obj3) {
                    int obj9 = f5 != 0.5F ? (!Float.isNaN(f5) && !Float.isNaN(0.5F) ? Float.compare(f5, 0.5F) : 1) : 0;
                    if (obj9 < 0) {
                        obj10 = true;
                        break label78;
                    }
                }

                obj10 = false;
            }

            execStep586(obj, obj2, f, l, obj10);
        }

        int obj11 = f5 != 0.01F ? (!Float.isNaN(f5) && !Float.isNaN(0.01F) ? Float.compare(f5, 0.01F) : -1) : 0;
        if (obj11 > 0) {
            boolean obj14;
            label58: {
                Object obj12 = state105;
                float f12 = obj7 * f5;
                ((GuiShapeRenderer)obj12).draw41(f12);
                if (obj3) {
                    int obj13 = f5 != 0.5F ? (!Float.isNaN(f5) && !Float.isNaN(0.5F) ? Float.compare(f5, 0.5F) : -1) : 0;
                    if (obj13 >= 0) {
                        obj14 = true;
                        break label58;
                    }
                }

                obj14 = false;
            }

            execStep462(obj, obj2, f, obj14);
        }

        ((GuiShapeRenderer)state105).draw41(obj7);
    }

    public static void execStep585(Object obj, Object obj2) {
        String obj3 = ((AutoBuyScreen)obj).label209;
        StringBuilder stringBuilder = new StringBuilder(obj3);
        char[] chars = ((String)obj2).toCharArray();
        int length = Array.getLength(chars);

        for (int i = 0; i < length; i++) {
            char obj4 = chars[i];
            if (obj4 >= '0' && obj4 <= '9' && (stringBuilder.length() > 0 || obj4 != '0')) {
                stringBuilder.append(obj4);
            }
        }

        int obj5 = stringBuilder.length();
        String str;
        if (obj5 > 12) {
            str = stringBuilder.substring(0, 12);
        } else {
            str = stringBuilder.toString();
        }

        ((AutoBuyScreen)obj).label209 = str;

    }

    public static void execStep669(Object obj, Object obj2, float f, boolean flag) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        boolean flag2 = flag;
        Object obj5 = state105;
        int i = UiDrawing.white(0.03F);
        ((GuiShapeRenderer)obj5).render191((GuiGraphicsExtractor)obj2, 322.0F, 260.0F, 72.0F, 648.0F, 14.0F, i);
        ((AutoBuyScreen)obj).count205 = -1;
        List list = ItemHelper.entries27;
        boolean blank = ((AutoBuyScreen)obj).inlineTextField1.text.isBlank();
        int i2;
        if (blank) {
            i2 = ((AutoBuyScreen)obj).count201;
        } else {
            i2 = -1;
        }

        int obj6 = 0;

        while (true) {
            int obj7 = list.size();
            if (obj6 >= obj7) {
                float obj15;
                if (i2 < 0) {
                    obj15 = -1.0F;
                } else {
                    obj15 = runStep28(i2) + 16.0F;
                }

                int obj16 = obj15 != 0.0F ? (!Float.isNaN(obj15) && !Float.isNaN(0.0F) ? Float.compare(obj15, 0.0F) : -1) : 0;
                if (obj16 >= 0) {
                    float obj17 = ((AutoBuyScreen)obj3).ratio293;
                    int i9 = obj17 != 0.0F ? (!Float.isNaN(obj17) && !Float.isNaN(0.0F) ? Float.compare(obj17, 0.0F) : 1) : 0;
                    if (i9 >= 0) {
                        obj15 = UiDrawing.approach(((AutoBuyScreen)obj3).ratio293, obj15, f2, 16.0F);
                    }

                    ((AutoBuyScreen)obj3).ratio293 = obj15;
                    Object obj18 = state105;
                    float f31 = ((AutoBuyScreen)obj3).ratio293;
                    int i10 = UiDrawing.accent();
                    ((GuiShapeRenderer)obj18).render191((GuiGraphicsExtractor)obj4, 322.0F, f31, 3.0F, 24.0F, 2.0F, i10);
                }

                return;
            }

            float obj8 = runStep28(obj6);
            float f3 = ((AutoBuyScreen)obj3).ratio288;
            float f4 = ((AutoBuyScreen)obj3).ratio289;
            boolean flag3 = UiDrawing.check20(f3, f4, 330.0F, obj8, 56.0F, 56.0F);
            if (flag3) {
                ((AutoBuyScreen)obj3).count205 = obj6;
            }

            float[] obj9 = ((AutoBuyScreen)obj3).ratioArray21;
            float f5 = ((AutoBuyScreen)obj3).ratioArray21[obj6];
            float f6;
            if (flag3) {
                f6 = 1.0F;
            } else {
                f6 = 0.0F;
            }

            float obj10 = UiDrawing.approach(f5, f6, f2, 16.0F);
            obj9[obj6] = obj10;
            float[] floats = ((AutoBuyScreen)obj3).ratioArray22;
            float f7 = ((AutoBuyScreen)obj3).ratioArray22[obj6];
            float f8;
            if (obj6 == i2) {
                f8 = 1.0F;
            } else {
                f8 = 0.0F;
            }

            float obj11 = UiDrawing.approach(f7, f8, f2, 14.0F);
            floats[obj6] = obj11;
            float[] floats2 = ((AutoBuyScreen)obj3).ratioArray20;
            float f9 = UiDrawing.approach(((AutoBuyScreen)obj3).ratioArray20[obj6], 0.0F, f2, 9.0F);
            floats2[obj6] = f9;
            float f10 = 358.0F;
            float f11 = obj8 + 28.0F;
            float f12 = ((AutoBuyScreen)obj3).ratioArray20[obj6];
            float f13 = 0.08F * f12;
            float f14 = 1.0F - f13;
            execStep287(obj4, f10, f11, f14, 0.0F);
            Object obj12 = state105;
            float f15 = ((AutoBuyScreen)obj3).ratioArray21[obj6];
            int i3 = UiDrawing.white(0.06F * f15);
            int i4 = UiDrawing.accent(0.18F);
            float f16 = ((AutoBuyScreen)obj3).ratioArray22[obj6];
            int i5 = UiDrawing.mix(i3, i4, f16);
            ((GuiShapeRenderer)obj12).render191((GuiGraphicsExtractor)obj4, 330.0F, obj8, 56.0F, 56.0F, 12.0F, i5);
            float f17 = 358.0F;
            float f18 = obj8 + 28.0F;
            float f19 = ((AutoBuyScreen)obj3).ratioArray21[obj6];
            float f20 = 0.1F * f19;
            float f21 = 1.0F + f20;
            float f22 = ((AutoBuyScreen)obj3).ratioArray22[obj6];
            float f23 = 0.04F * f22;
            float f24 = f21 + f23;
            execStep287(obj4, f17, f18, f24, 0.0F);
            if (obj6 == 0) {
                float obj13 = 358.0F;
                float f25 = obj8 + 28.0F;
                int i6 = MenuTheme.sub();
                int i7 = UiDrawing.computeIndex47();
                float f26 = ((AutoBuyScreen)obj3).ratioArray22[obj6];
                float f27 = ((AutoBuyScreen)obj3).ratioArray21[obj6];
                float f28 = Math.max(f26, f27);
                int i8 = UiDrawing.mix(i6, i7, f28);
                UiDrawing.render37((GuiGraphicsExtractor)obj4, "grid", obj13, f25, 16.0F, i8);
            } else if (flag2) {
                Object obj14 = list.get(obj6);
                Object iconStackResult = ItemHelperCategory.iconStackImpl((ItemHelperCategory)obj14);
                float f29 = 342.0F;
                float f30 = obj8 + 12.0F;
                HudDrawing.item((GuiGraphicsExtractor)obj4, (ItemStack)iconStackResult, f29, f30, 32.0F);
            }

            ((GuiGraphicsExtractor)obj4).pose().popMatrix();
            ((GuiGraphicsExtractor)obj4).pose().popMatrix();
            obj6++;
        }
    }

    public static void execStep937(Object obj) {
        if (((AutoBuyScreen)obj).enabled68) {
            ((AutoBuyScreen)obj).enabled68 = false;
            if (((AutoBuyScreen)obj).state110 != null) {
                Object obj2 = ((AutoBuyScreen)obj).state110;
                boolean empty = ((AutoBuyScreen)obj).label209.isEmpty();
                long l;
                if (empty) {
                    l = 0L;
                } else {
                    l = Long.parseLong(((AutoBuyScreen)obj).label209);
                }

                ((AutoBuyManager.Entry)obj2).stamp27 = l;
                AutoBuyManager.saveImpl(((AutoBuyScreen)obj).autoBuyManager1);
            }
        }

    }

    public static void execStep93(Object obj, Object obj2, float f, float f2, float f3, float f4) {
        ((GuiShapeRenderer)state105).render184((GuiGraphicsExtractor)obj2, f, f2, f3, f4);
        ScreenRectangle screenRectangle = ((GuiShapeRenderer)state105).resolveScreenRectangle2();
        ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
        ((GuiGraphicsExtractor)obj2).pose().identity();
        int i = screenRectangle.left();
        int i2 = screenRectangle.top();
        int i3 = screenRectangle.right();
        int i4 = screenRectangle.bottom();
        ((GuiGraphicsExtractor)obj2).enableScissor(i, i2, i3, i4);
        ((GuiGraphicsExtractor)obj2).pose().popMatrix();
    }

    public static float calcScalar20(Object obj, Object obj2, Object obj3, Object obj4, float f, float f2, float f3, int i, float f4) {
        Object obj5 = obj2;
        Object obj6 = obj3;
        Object obj7 = obj4;
        float f5 = f2;
        float f6 = f3;
        int i2 = i;
        float f7 = ((AutoBuyScreen)obj).ratio309 - f4;
        float f8 = ((String)obj4).length() * 0.014F + 0.32F;
        int i3 = f7 != f8 ? (!Float.isNaN(f7) && !Float.isNaN(f8) ? Float.compare(f7, f8) : -1) : 0;
        if (i3 >= 0) {
            return UiDrawing.text((GuiGraphicsExtractor)obj2, (FontRenderer.Face)obj3, (String)obj4, f, f2, f3, i);
        }

        float obj8 = ((GuiShapeRenderer)state105).opacity();
        float f9 = f;
        int i4 = 0;

        while (true) {
            int obj9 = ((String)obj7).length();
            if (i4 >= obj9) {
                ((GuiShapeRenderer)state105).draw41(obj8);
                return f9 - f;
            }

            String obj10 = String.valueOf(((String)obj7).charAt(i4));
            float f10 = i4 * 0.014F;
            float f11 = calcScalar102((f7 - f10) / 0.32F);
            float f12 = 1.0F - f11;
            float f13 = 1.0F - f11;
            float f14 = f12 * f13;
            float f15 = 1.0F - f11;
            float f16 = f14 * f15;
            float f17 = 1.0F - f16;
            int i5 = f17 != 0.01F ? (!Float.isNaN(f17) && !Float.isNaN(0.01F) ? Float.compare(f17, 0.01F) : -1) : 0;
            if (i5 > 0) {
                Object obj11 = state105;
                float f18 = obj8 * f17;
                ((GuiShapeRenderer)obj11).draw41(f18);
                float f19 = f6 * 0.45F;
                float f20 = 1.0F - f17;
                float f21 = f19 * f20;
                float f22 = f5 + f21;
                UiDrawing.text((GuiGraphicsExtractor)obj5, (FontRenderer.Face)obj6, obj10, f9, f22, f6, i2);
            }

            float obj12 = UiDrawing.width((FontRenderer.Face)obj6, obj10, f6);
            f9 += obj12;
            i4++;
        }
    }

    public static void execStep287(Object obj, float f, float f2, float f3, float f4) {
        ((GuiGraphicsExtractor)obj).pose().pushMatrix();
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj).pose();
        float f5 = f2 + f4;
        matrix3x2fStack.translate(f, f5);
        ((GuiGraphicsExtractor)obj).pose().scale(f3, f3);
        Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)obj).pose();
        float f6 = -f;
        float f7 = -f2;
        matrix3x2fStack2.translate(f6, f7);
    }

    public static float calcScalar47(Object obj, Object obj2, Object obj3, Object obj4, float f, float f2, float f3, int i, float f4) {
        float obj5 = UiDrawing.width((FontRenderer.Face)obj3, (String)obj4, f3) / 2.0F;
        float f5 = f - obj5;
        return calcScalar20(obj, obj2, obj3, obj4, f5, f2, f3, i, f4);
    }

    public static void execStep462(Object obj, Object obj2, float f, boolean flag) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        boolean flag2 = flag;
        List list = ((AutoBuyScreen)obj).autoBuyManager1.entries20;
        float f3 = list.size() * 58.0F - 6.0F;
        float f4 = Math.max(0.0F, f3);
        float f5 = ((AutoBuyScreen)obj).ratio303;
        float f6 = f4 - 600.0F;
        float f7 = Math.max(0.0F, f6);
        float f8 = Math.min(f5, f7);
        float f9 = Math.max(0.0F, f8);
        ((AutoBuyScreen)obj).ratio303 = f9;
        float f10 = ((AutoBuyScreen)obj).ratio302;
        float f11 = ((AutoBuyScreen)obj).ratio303;
        float f12 = UiDrawing.approach(f10, f11, f, 18.0F);
        ((AutoBuyScreen)obj).ratio302 = f12;
        boolean empty = list.isEmpty();
        float f13;
        if (empty) {
            f13 = UiDrawing.approach(((AutoBuyScreen)obj).ratio313, 1.0F, f, 9.0F);
        } else {
            f13 = 0.0F;
        }

        ((AutoBuyScreen)obj).ratio313 = f13;
        if (list.isEmpty()) {
            ((AutoBuyScreen)obj).table24.clear();
            float f14 = ((AutoBuyScreen)obj).ratio313;
            execStep502(obj2, "cart", "Покупок пока нет", "Включите модуль AutoBuy, и покупки появятся здесь", 1328.0F, 488.0F, f14);
        } else {
            Set obj5 = ((AutoBuyScreen)obj).table24.keySet();
            HashSet set = new HashSet(list);
            obj5.retainAll(set);
            boolean empty2 = ((AutoBuyScreen)obj).table24.isEmpty();
            execStep93(obj, obj2, 1054.0F, 308.0F, 548.0F, 600.0F);
            LocalDate localDate = LocalDate.now();
            float f15 = ((GuiShapeRenderer)state105).opacity();
            float f16 = ((AutoBuyScreen)obj).ratio302 / 58.0F;
            int i = (int)Math.max(0.0F, f16);
            int i2 = 0;

            while (true) {
                int obj6 = list.size();
                if (i2 >= obj6) {
                    ((GuiShapeRenderer)state105).draw41(f15);
                    execStep640(obj3, obj4);
                    return;
                }

                Object obj7 = list.get(i2);
                AutoBuyManager.LogLine logLine = (AutoBuyManager.LogLine)obj7;
                Map map = ((AutoBuyScreen)obj3).table24;
                Function func = resolveFunction31(empty2, i2, i);
                Object obj8 = map.computeIfAbsent(logLine, func);
                float[] floats = (float[])obj8;
                float f17 = floats[0] + f2;
                floats[0] = f17;
                float f18 = floats[1];
                float f19 = i2;
                float f20 = UiDrawing.approach(f18, f19, f2, 14.0F);
                floats[1] = f20;
                float f21 = floats[1] * 58.0F;
                float f22 = 308.0F + f21;
                float f23 = ((AutoBuyScreen)obj3).ratio302;
                float f24 = f22 - f23;
                float f25 = f24 + 52.0F;
                int i3 = f25 != 308.0F ? (!Float.isNaN(f25) && !Float.isNaN(308.0F) ? Float.compare(f25, 308.0F) : 1) : 0;
                if (i3 >= 0) {
                    int obj9 = f24 != 908.0F ? (!Float.isNaN(f24) && !Float.isNaN(908.0F) ? Float.compare(f24, 908.0F) : -1) : 0;
                    if (obj9 <= 0) {
                        float obj10 = UiDrawing.smooth(calcScalar102(floats[0] / 0.3F));
                        int i4 = obj10 != 0.001F ? (!Float.isNaN(obj10) && !Float.isNaN(0.001F) ? Float.compare(obj10, 0.001F) : 1) : 0;
                        if (i4 > 0) {
                            Object obj11 = state105;
                            float f26 = f15 * obj10;
                            ((GuiShapeRenderer)obj11).draw41(f26);
                            ((GuiGraphicsExtractor)obj4).pose().pushMatrix();
                            Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj4).pose();
                            float f27 = (1.0F - obj10) * 18.0F;
                            matrix3x2fStack.translate(f27, 0.0F);
                            Object obj12 = state105;
                            int i5 = UiDrawing.white(0.03F);
                            ((GuiShapeRenderer)obj12).render191((GuiGraphicsExtractor)obj4, 1058.0F, f24, 540.0F, 52.0F, 12.0F, i5);
                            ItemStack stack = ItemHelper.icon((String)AutoBuyManager.LogLine.itemImpl(logLine));
                            if (stack.isEmpty()) {
                                stack = AutoBuyManager.stackOf((String)AutoBuyManager.LogLine.itemImpl(logLine));
                            }

                            if (flag2) {
                                int obj13 = obj10 != 0.5F ? (!Float.isNaN(obj10) && !Float.isNaN(0.5F) ? Float.compare(obj10, 0.5F) : -1) : 0;
                                if (obj13 > 0) {
                                    float obj14 = f24 + 12.0F;
                                    HudDrawing.item((GuiGraphicsExtractor)obj4, stack, 1072.0F, obj14, 28.0F);
                                }
                            }

                            Instant obj15 = Instant.ofEpochMilli(AutoBuyManager.LogLine.timeImpl(logLine));
                            ZoneId zoneId = ZoneId.systemDefault();
                            ZonedDateTime zonedDateTime = obj15.atZone(zoneId);
                            boolean flag3 = zonedDateTime.toLocalDate().equals(localDate);
                            Object obj16;
                            if (flag3) {
                                obj16 = state106;
                            } else {
                                obj16 = state107;
                            }

                            String obj17 = ((DateTimeFormatter)obj16).format(zonedDateTime);
                            String str = AutoBuyManager.money(AutoBuyManager.LogLine.priceImpl(logLine));
                            FontRenderer.Face face = UiDrawing.face18;
                            float f28 = f24 + 26.0F;
                            boolean tooExpensiveResult = AutoBuyManager.LogLine.tooExpensiveImpl(logLine);
                            int i6;
                            if (tooExpensiveResult) {
                                i6 = MenuTheme.mute();
                            } else {
                                i6 = UiDrawing.computeIndex29();
                            }

                            float obj18 = UiDrawing.measure10((GuiGraphicsExtractor)obj4, face, str, 1582.0F, f28, 12.0F, i6);
                            float f29 = 486.0F - obj18 - 32.0F;
                            FontRenderer.Face face2 = UiDrawing.face16;
                            FontRenderer.Face face3 = UiDrawing.face16;
                            Object nameResult = AutoBuyManager.LogLine.nameImpl(logLine);
                            String str2 = UiDrawing.resolveLabel5(face3, (String)nameResult, 12.5F, f29);
                            float f30 = f24 + 19.0F;
                            int i7 = UiDrawing.computeIndex47();
                            UiDrawing.text((GuiGraphicsExtractor)obj4, face2, str2, 1112.0F, f30, 12.5F, i7);
                            FontRenderer.Face face4 = UiDrawing.face14;
                            boolean tooExpensiveResult2 = AutoBuyManager.LogLine.tooExpensiveImpl(logLine);
                            String str3;
                            if (tooExpensiveResult2) {
                                str3 = " · дороже вашей цены";
                            } else {
                                str3 = " · куплено";
                            }

                            String obj19 = ("" + obj17 + str3);
                            float f31 = f24 + 36.0F;
                            int i8 = MenuTheme.mute();
                            UiDrawing.text((GuiGraphicsExtractor)obj4, face4, obj19, 1112.0F, f31, 11.0F, i8);
                            ((GuiGraphicsExtractor)obj4).pose().popMatrix();
                        }
                    }
                }

                i2++;
            }
        }
    }

    public static void execStep502(Object obj, Object obj2, Object obj3, Object obj4, float f, float f2, float f3) {
        float obj5 = UiDrawing.smooth(f3);
        float f4 = ((GuiShapeRenderer)state105).opacity();
        Object obj6 = state105;
        float f5 = f4 * obj5;
        ((GuiShapeRenderer)obj6).draw41(f5);
        float f6 = (1.0F - obj5) * 10.0F;
        float f7 = f2 + f6;
        float f8 = f7 - 30.0F;
        float f9 = calcScalar118(f3);
        float f10 = 4.0F * f9;
        float f11 = 24.0F + f10;
        int i = UiDrawing.white(0.14F);
        UiDrawing.render37((GuiGraphicsExtractor)obj, (String)obj2, f, f8, f11, i);
        FontRenderer.Face face = UiDrawing.face15;
        float f12 = f7 + 6.0F;
        int i2 = MenuTheme.sub();
        UiDrawing.measure8((GuiGraphicsExtractor)obj, face, (String)obj3, f, f12, 13.0F, i2);
        FontRenderer.Face face2 = UiDrawing.face14;
        float f13 = f7 + 26.0F;
        int i3 = MenuTheme.mute();
        UiDrawing.measure8((GuiGraphicsExtractor)obj, face2, (String)obj4, f, f13, 11.5F, i3);
        ((GuiShapeRenderer)state105).draw41(f4);
    }

    public static void execStep586(Object obj, Object obj2, float f, long l, boolean flag) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        long l2 = l;
        boolean flag2 = flag;
        Object obj5 = resolveObject139(obj);
        List list = ((AutoBuyScreen)obj).entries28;
        Predicate pred = resolvePredicate187((AutoBuyScreen)obj, (List)obj5);
        list.removeIf(pred);
        int i = 0;

        while (true) {
            int obj6 = ((List)obj5).size();
            if (i >= obj6) {
                ((AutoBuyScreen)obj3).enabled65 = true;
                if (((AutoBuyScreen)obj3).state110 != null) {
                    Object obj11 = ((AutoBuyScreen)obj3).state110;
                    if (!((List)obj5).contains(obj11)) {
                        ((AutoBuyScreen)obj3).state110 = null;
                        ((AutoBuyScreen)obj3).enabled68 = false;
                    }
                }

                int obj12 = ((AutoBuyScreen)obj3).entries28.size();
                float[] floats2 = new float[obj12];
                float f5 = 0.0F;
                float f6 = -1.0F;
                float f7 = 0.0F;
                int i4 = 0;

                while (true) {
                    int obj13 = ((AutoBuyScreen)obj3).entries28.size();
                    if (i4 >= obj13) {
                        float obj23 = f5 - 8.0F;
                        float f22 = Math.max(0.0F, obj23);
                        if (((AutoBuyScreen)obj3).state111 != null) {
                            int obj24 = f6 != 0.0F ? (!Float.isNaN(f6) && !Float.isNaN(0.0F) ? Float.compare(f6, 0.0F) : -1) : 0;
                            if (obj24 >= 0) {
                                float obj25 = ((AutoBuyScreen)obj3).ratio301;
                                int i6 = f6 != obj25 ? (!Float.isNaN(f6) && !Float.isNaN(obj25) ? Float.compare(f6, obj25) : 1) : 0;
                                if (i6 < 0) {
                                    ((AutoBuyScreen)obj3).ratio301 = f6;
                                } else {
                                    float obj26 = f6 + f7;
                                    float f23 = ((AutoBuyScreen)obj3).ratio301 + 600.0F;
                                    int i7 = obj26 != f23 ? (!Float.isNaN(obj26) && !Float.isNaN(f23) ? Float.compare(obj26, f23) : -1) : 0;
                                    if (i7 > 0) {
                                        float obj27 = f6 + f7 - 600.0F;
                                        ((AutoBuyScreen)obj3).ratio301 = obj27;
                                    }
                                }

                                ((AutoBuyScreen)obj3).state111 = null;
                            }
                        }

                        float obj28 = ((AutoBuyScreen)obj3).ratio301;
                        float f24 = f22 - 600.0F;
                        float f25 = Math.max(0.0F, f24);
                        float f26 = Math.min(obj28, f25);
                        float f27 = Math.max(0.0F, f26);
                        ((AutoBuyScreen)obj3).ratio301 = f27;
                        float f28 = ((AutoBuyScreen)obj3).ratio300;
                        float f29 = ((AutoBuyScreen)obj3).ratio301;
                        float f30 = UiDrawing.approach(f28, f29, f2, 18.0F);
                        ((AutoBuyScreen)obj3).ratio300 = f30;
                        boolean empty = ((AutoBuyScreen)obj3).entries28.isEmpty();
                        float f31;
                        if (empty) {
                            f31 = UiDrawing.approach(((AutoBuyScreen)obj3).ratio312, 1.0F, f2, 9.0F);
                        } else {
                            f31 = 0.0F;
                        }

                        ((AutoBuyScreen)obj3).ratio312 = f31;
                        if (((AutoBuyScreen)obj3).entries28.isEmpty()) {
                            float obj29 = ((AutoBuyScreen)obj3).ratio312;
                            execStep502(obj2, "cart", "Список пуст", "Нажмите на предмет слева, чтобы добавить его", 1328.0F, 488.0F, obj29);
                            return;
                        }

                        float obj30 = ((AutoBuyScreen)obj3).ratio288;
                        float f32 = ((AutoBuyScreen)obj3).ratio289;
                        boolean flag6 = UiDrawing.check20(obj30, f32, 1058.0F, 308.0F, 540.0F, 600.0F);
                        execStep93(obj3, obj2, 1054.0F, 308.0F, 548.0F, 600.0F);
                        float f33 = ((AutoBuyScreen)obj3).ratio300;
                        float f34 = 308.0F - f33;
                        int i8 = 0;

                        while (true) {
                            int obj31 = ((AutoBuyScreen)obj3).entries28.size();
                            if (i8 >= obj31) {
                                execStep640(obj3, obj4);
                                return;
                            }

                            Object obj32 = ((AutoBuyScreen)obj3).entries28.get(i8);
                            AutoBuyManager.Entry entry3 = (AutoBuyManager.Entry)obj32;
                            Object obj33 = ((AutoBuyScreen)obj3).table23.get(entry3);
                            float[] floats4 = (float[])obj33;
                            float f35 = floats2[i8];
                            float f36 = f34;
                            float f37 = UiDrawing.smooth(floats4[2]);
                            float f38 = 8.0F * f37;
                            float f39 = f35 + f38;
                            f34 += f39;
                            int i9 = f35 != 0.5F ? (!Float.isNaN(f35) && !Float.isNaN(0.5F) ? Float.compare(f35, 0.5F) : 1) : 0;
                            if (i9 >= 0) {
                                float obj34 = f36 + f35;
                                int i10 = obj34 != 308.0F ? (!Float.isNaN(obj34) && !Float.isNaN(308.0F) ? Float.compare(obj34, 308.0F) : 1) : 0;
                                if (i10 >= 0) {
                                    int obj35 = f36 != 908.0F ? (!Float.isNaN(f36) && !Float.isNaN(908.0F) ? Float.compare(f36, 908.0F) : -1) : 0;
                                    if (obj35 <= 0) {
                                        boolean obj36 = ((List)obj5).contains(entry3);
                                        if (obj36) {
                                            List obj37 = ((AutoBuyScreen)obj3).entries29;
                                            Object[] args = new Object[]{entry3, null, null};
                                            Float f40 = f36;
                                            args[1] = f40;
                                            Float f41 = f35;
                                            args[2] = f41;
                                            obj37.add(args);
                                        }

                                        byte obj38;
                                        float f42;
                                        float f44;
                                        label139: {
                                            obj38 = 1;
                                            f42 = floats4[1];
                                            if (obj36 && flag6) {
                                                float obj39 = ((AutoBuyScreen)obj3).ratio288;
                                                float f43 = ((AutoBuyScreen)obj3).ratio289;
                                                if (UiDrawing.check20(obj39, f43, 1058.0F, f36, 540.0F, f35)) {
                                                    f44 = 1.0F;
                                                    break label139;
                                                }
                                            }

                                            f44 = 0.0F;
                                        }

                                        float obj40 = UiDrawing.approach(f42, f44, f2, 16.0F);
                                        floats4[obj38] = obj40;
                                        float f45 = UiDrawing.smooth(calcScalar102(floats4[3]));
                                        float f46 = UiDrawing.smooth(calcScalar102((floats4[2] - 0.35F) / 0.65F));
                                        float f47 = f45 * f46;
                                        float f48 = UiDrawing.smooth(floats4[0]);
                                        float f49 = floats4[1];
                                        execStep786(obj3, obj4, entry3, f36, f35, f48, f49, f47, floats4, f2, l2, flag2);
                                    }
                                }
                            }

                            i8++;
                        }
                    }

                    Object obj14 = ((AutoBuyScreen)obj3).entries28.get(i4);
                    AutoBuyManager.Entry entry2 = (AutoBuyManager.Entry)obj14;
                    Object obj15 = ((AutoBuyScreen)obj3).table23.get(entry2);
                    float[] floats3 = (float[])obj15;
                    boolean flag5 = ((List)obj5).contains(entry2);
                    float f8 = floats3[0];
                    Object obj16 = ((AutoBuyScreen)obj3).state110;
                    float f9;
                    if (entry2 == obj16) {
                        f9 = 1.0F;
                    } else {
                        f9 = 0.0F;
                    }

                    float obj17 = UiDrawing.approach(f8, f9, f2, 14.0F);
                    floats3[0] = obj17;
                    float f10 = floats3[2];
                    float f11;
                    if (flag5) {
                        f11 = 1.0F;
                    } else {
                        f11 = 0.0F;
                    }

                    float obj18;
                    if (flag5) {
                        obj18 = 9.0F;
                    } else {
                        obj18 = 11.0F;
                    }

                    float obj19 = UiDrawing.approach(f10, f11, f2, obj18);
                    floats3[2] = obj19;
                    float f12 = floats3[3];
                    int i5 = f12 != 0.0F ? (!Float.isNaN(f12) && !Float.isNaN(0.0F) ? Float.compare(f12, 0.0F) : 1) : 0;
                    float f13;
                    if (i5 < 0) {
                        f13 = floats3[3] + f2;
                    } else {
                        float obj20 = floats3[3];
                        float f14 = f2 / 0.28F;
                        float f15 = obj20 + f14;
                        f13 = Math.min(1.0F, f15);
                    }

                    floats3[3] = f13;
                    float f16 = UiDrawing.smooth(floats3[2]);
                    float f17 = UiDrawing.smooth(floats3[0]);
                    float f18 = 78.0F * f17;
                    float f19 = (60.0F + f18) * f16;
                    floats2[i4] = f19;
                    Object obj21 = ((AutoBuyScreen)obj3).state111;
                    if (entry2 == obj21) {
                        f6 = f5;
                        f7 = 138.0F;
                    }

                    float obj22 = floats2[i4];
                    float f20 = 8.0F * f16;
                    float f21 = obj22 + f20;
                    f5 += f21;
                    i4++;
                }
            }

            Object obj7 = ((List)obj5).get(i);
            AutoBuyManager.Entry entry = (AutoBuyManager.Entry)obj7;
            if (!((AutoBuyScreen)obj3).entries28.contains(entry)) {
                List obj8 = ((AutoBuyScreen)obj3).entries28;
                int i2;
                if (i == 0) {
                    i2 = 0;
                } else {
                    List obj9 = ((AutoBuyScreen)obj3).entries28;
                    int i3 = i - 1;
                    Object obj10 = ((List)obj5).get(i3);
                    i2 = obj9.indexOf(obj10) + 1;
                }

                obj8.add(i2, entry);
                float[] floats = new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F};
                boolean flag3 = ((AutoBuyScreen)obj3).enabled65;
                float f3;
                if (flag3) {
                    f3 = 0.0F;
                } else {
                    f3 = 1.0F;
                }

                floats[2] = f3;
                boolean flag4 = ((AutoBuyScreen)obj3).enabled65;
                float f4;
                if (flag4) {
                    f4 = 0.0F;
                } else {
                    f4 = -Math.min(i, 10) * 0.045F;
                }

                floats[3] = f4;
                floats[4] = 0.0F;
                ((AutoBuyScreen)obj3).table23.put(entry, floats);
            }

            i++;
        }
    }

    public static void execStep640(Object obj, Object obj2) {
        ((GuiGraphicsExtractor)obj2).disableScissor();
        ((GuiShapeRenderer)state105).draw37();
    }

    public static float calcScalar102(float f) {
        float obj = Math.min(1.0F, f);
        return Math.max(0.0F, obj);
    }

    public static float calcScalar118(float f) {
        float obj = 2.2F;
        float f2 = Math.min(1.0F, f);
        float f3 = Math.max(0.0F, f2) - 1.0F;
        float f4 = obj * f3 * f3 * f3;
        float f5 = 1.0F + f4;
        float f6 = 1.2F * f3 * f3;
        return f5 + f6;
    }

    public static Object resolveObject139(Object obj) {
        ArrayList obj2 = new ArrayList();

        for (Object obj3 : ((AutoBuyScreen)obj).autoBuyManager1.entries19) {
            AutoBuyManager.Entry obj4 = (AutoBuyManager.Entry)obj3;
            if (obj4.enabled50) {
                obj2.add(obj4);
            }
        }

        return obj2;
    }

    public static void execStep786(
        Object obj, Object obj2, Object obj3, float f, float f2, float f3, float f4, float f5, Object obj4, float f6, long l, boolean flag
    ) {
        boolean obj5 = flag;
        float f7 = ((GuiShapeRenderer)state105).opacity();
        ScreenRectangle screenRectangle = ((GuiShapeRenderer)state105).resolveScreenRectangle2();
        ((GuiShapeRenderer)state105).render185((GuiGraphicsExtractor)obj2, 1054.0F, f, 548.0F, f2);
        Object obj6 = state105;
        float f8 = Math.max(f5, 0.0F);
        float f9 = f7 * f8;
        ((GuiShapeRenderer)obj6).draw41(f9);
        float f10 = (1.0F - f5) * 14.0F;
        float f11 = 1058.0F + f10;
        ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
        float f12 = f11 - 1058.0F;
        matrix3x2fStack.translate(f12, 0.0F);
        Object obj7 = state105;
        float f13 = 0.02F * f4;
        int i = UiDrawing.white(0.03F + f13);
        int i2 = UiDrawing.accent(0.07F);
        int i3 = UiDrawing.mix(i, i2, f3);
        ((GuiShapeRenderer)obj7).render191((GuiGraphicsExtractor)obj2, 1058.0F, f, 540.0F, f2, 12.0F, i3);
        int i4 = f4 != 0.01F ? (!Float.isNaN(f4) && !Float.isNaN(0.01F) ? Float.compare(f4, 0.01F) : -1) : 0;
        if (i4 > 0) {
            Object obj8 = state105;
            int i5 = UiDrawing.white(0.06F * f4);
            ((GuiShapeRenderer)obj8).outline((GuiGraphicsExtractor)obj2, 1058.0F, f, 540.0F, f2, 12.0F, i5, 1.0F);
        }

        if (obj5) {
            int obj9 = f5 != 0.6F ? (!Float.isNaN(f5) && !Float.isNaN(0.6F) ? Float.compare(f5, 0.6F) : -1) : 0;
            if (obj9 > 0) {
                float obj10 = f + 30.0F;
                float f14 = 0.08F * f4;
                float f15 = 1.0F + f14;
                execStep287(obj2, 1088.0F, obj10, f15, 0.0F);
                Object iconResult = AutoBuyManager.Entry.iconImpl(obj3);
                float f16 = f + 16.0F;
                HudDrawing.item((GuiGraphicsExtractor)obj2, (ItemStack)iconResult, 1074.0F, f16, 28.0F);
                ((GuiGraphicsExtractor)obj2).pose().popMatrix();
            }
        }

        int obj11 = Long.compare(((AutoBuyManager.Entry)obj3).stamp27, 0L);
        boolean flag2 = obj11 > 0;
        String str;
        if (flag2) {
            str = AutoBuyManager.money(((AutoBuyManager.Entry)obj3).stamp27);
        } else {
            str = "—";
        }

        float obj12 = UiDrawing.width(UiDrawing.face18, str, 12.0F) + 20.0F;
        float f17 = ((float[])obj4)[4];
        int i6 = f17 != 0.0F ? (!Float.isNaN(f17) && !Float.isNaN(0.0F) ? Float.compare(f17, 0.0F) : 1) : 0;
        float f18;
        if (i6 <= 0) {
            f18 = obj12;
        } else {
            f18 = UiDrawing.approach(((float[])obj4)[4], obj12, f6, 16.0F);
        }

        ((float[])obj4)[4] = f18;
        float f19 = ((float[])obj4)[4];
        float f20 = 1584.0F - f19;
        Object obj13 = state105;
        float f21 = f + 16.0F;
        int i7 = UiDrawing.white(0.05F);
        int i8 = UiDrawing.accent(0.16F);
        float f22 = Math.abs(obj12 - f19) / 24.0F;
        float f23 = Math.min(1.0F, f22);
        int i9 = UiDrawing.mix(i7, i8, f23);
        ((GuiShapeRenderer)obj13).render191((GuiGraphicsExtractor)obj2, f20, f21, f19, 28.0F, 8.0F, i9);
        int i10 = System.identityHashCode(obj3);
        String str2 = ("autobuy.row." + i10);
        String str3 = (str2 + ".price");
        FontRenderer.Face face = UiDrawing.face18;
        float f24 = f20 + 10.0F;
        float f25 = f + 30.0F;
        int i11;
        if (flag2) {
            i11 = UiDrawing.computeIndex47();
        } else {
            i11 = MenuTheme.mute();
        }

        UiDrawing.compute16((GuiGraphicsExtractor)obj2, str3, face, str, f24, f25, 12.0F, i11);
        float f26 = f20 - 1120.0F - 12.0F;
        FontRenderer.Face face2 = UiDrawing.face16;
        FontRenderer.Face face3 = UiDrawing.face16;
        String str4 = ((AutoBuyManager.Entry)obj3).label175;
        String str5 = UiDrawing.resolveLabel5(face3, str4, 13.0F, f26);
        float f27 = f + 20.5F;
        int i12 = UiDrawing.computeIndex47();
        UiDrawing.text((GuiGraphicsExtractor)obj2, face2, str5, 1120.0F, f27, 13.0F, i12);
        String str6 = (str2 + ".sub");
        FontRenderer.Face face4 = UiDrawing.face14;
        FontRenderer.Face face5 = UiDrawing.face14;
        Object obj14 = AutoBuyManager.Entry.resolveObject562(obj, obj3);
        String str7 = UiDrawing.resolveLabel5(face5, (String)obj14, 11.0F, f26);
        float f28 = f + 39.0F;
        int i13 = MenuTheme.mute();
        UiDrawing.measure11((GuiGraphicsExtractor)obj2, str6, face4, str7, 1120.0F, f28, 11.0F, i13);
        int i14 = f3 != 0.01F ? (!Float.isNaN(f3) && !Float.isNaN(0.01F) ? Float.compare(f3, 0.01F) : -1) : 0;
        if (i14 > 0) {
            float obj16;
            boolean flag3;
            label128: {
                Object obj15 = state105;
                float f29 = f7 * f5 * f3;
                ((GuiShapeRenderer)obj15).draw41(f29);
                obj16 = (1.0F - f3) * 8.0F;
                Object obj17 = state105;
                float f30 = f + 60.0F;
                int i15 = UiDrawing.white(0.07F);
                ((GuiShapeRenderer)obj17).render191((GuiGraphicsExtractor)obj2, 1072.0F, f30, 512.0F, 1.0F, 0.0F, i15);
                FontRenderer.Face face6 = UiDrawing.face14;
                float f31 = f + 79.0F + obj16;
                int i16 = MenuTheme.sub();
                UiDrawing.text((GuiGraphicsExtractor)obj2, face6, "Макс. цена", 1072.0F, f31, 11.0F, i16);
                float f32 = f + 78.5F + obj16;
                execStep715(obj, obj2, obj3, f32);
                if (((AutoBuyScreen)obj).enabled68) {
                    Object obj18 = ((AutoBuyScreen)obj).state110;
                    if (obj3 == obj18) {
                        flag3 = true;
                        break label128;
                    }
                }

                flag3 = false;
            }

            float obj19;
            if (flag3) {
                obj19 = UiDrawing.approach(((AutoBuyScreen)obj).ratio315, 1.0F, f6, 12.0F);
            } else {
                Object obj20 = ((AutoBuyScreen)obj).state110;
                if (obj3 == obj20) {
                    obj19 = UiDrawing.approach(((AutoBuyScreen)obj).ratio315, 0.0F, f6, 12.0F);
                } else {
                    obj19 = ((AutoBuyScreen)obj).ratio315;
                }
            }

            ((AutoBuyScreen)obj).ratio315 = obj19;
            Object obj21 = ((AutoBuyScreen)obj).state110;
            float f33;
            if (obj3 == obj21) {
                f33 = ((AutoBuyScreen)obj).ratio315;
            } else {
                f33 = 0.0F;
            }

            Object obj22 = state105;
            float f34 = f + 90.0F + obj16;
            float f35 = 0.02F * f33;
            int i17 = UiDrawing.white(0.05F + f35);
            ((GuiShapeRenderer)obj22).render191((GuiGraphicsExtractor)obj2, 1072.0F, f34, 512.0F, 34.0F, 9.0F, i17);
            int i18 = f33 != 0.01F ? (!Float.isNaN(f33) && !Float.isNaN(0.01F) ? Float.compare(f33, 0.01F) : -1) : 0;
            if (i18 > 0) {
                Object obj23 = state105;
                float f36 = f + 90.0F + obj16;
                int i19 = UiDrawing.accent(0.45F * f33);
                ((GuiShapeRenderer)obj23).outline((GuiGraphicsExtractor)obj2, 1072.0F, f36, 512.0F, 34.0F, 9.0F, i19, 1.0F);
            }

            String obj24;
            if (flag3) {
                if (((AutoBuyScreen)obj).label209.isEmpty()) {
                    obj24 = "";
                } else {
                    obj24 = AutoBuyManager.money(Long.parseLong(((AutoBuyScreen)obj).label209));
                }
            } else if (flag2) {
                obj24 = AutoBuyManager.money(((AutoBuyManager.Entry)obj3).stamp27);
            } else {
                obj24 = "";
            }

            boolean empty = obj24.isEmpty();
            float f37;
            if (empty) {
                f37 = 0.0F;
            } else if (flag3) {
                FontRenderer.Face obj25 = UiDrawing.face18;
                float f38 = f + 107.0F + obj16;
                int i20 = UiDrawing.computeIndex47();
                f37 = UiDrawing.compute16((GuiGraphicsExtractor)obj2, "autobuy.price.input", obj25, obj24, 1084.0F, f38, 13.0F, i20);
            } else {
                FontRenderer.Face obj26 = UiDrawing.face18;
                float f39 = f + 107.0F + obj16;
                int i21 = UiDrawing.computeIndex47();
                f37 = UiDrawing.text((GuiGraphicsExtractor)obj2, obj26, obj24, 1084.0F, f39, 13.0F, i21);
            }

            if (obj24.isEmpty()) {
                FontRenderer.Face obj27 = UiDrawing.face14;
                byte b;
                if (flag3) {
                    b = 6;
                } else {
                    b = 0;
                }

                float obj28 = b;
                float f40 = 1084.0F + obj28;
                float f41 = f + 107.0F + obj16;
                int i22 = MenuTheme.mute();
                UiDrawing.text((GuiGraphicsExtractor)obj2, obj27, "Цена за штуку", f40, f41, 13.0F, i22);
            }

            if (flag3) {
                double obj29 = l / 1.0E9;
                double pi = Math.PI;
                float f42 = (float)Math.cos(obj29 * pi * 2.0 / 1.1);
                float f43 = 0.45F * f42;
                float f44 = 0.55F + f43;
                Object obj30 = state105;
                float f45 = 1084.0F + f37 + 2.0F;
                float f46 = f + 99.0F + obj16;
                int i23 = UiDrawing.accent(Math.max(0.15F, f44));
                ((GuiShapeRenderer)obj30).render191((GuiGraphicsExtractor)obj2, f45, f46, 1.5F, 16.0F, 0.75F, i23);
            }
        }

        ((GuiGraphicsExtractor)obj2).pose().popMatrix();
        ((GuiShapeRenderer)state105).draw40(screenRectangle);
        ((GuiShapeRenderer)state105).draw41(f7);

    }

    public static void execStep715(Object obj, Object obj2, Object obj3, float f) {
        AutoBuyManager obj4 = ((AutoBuyScreen)obj).autoBuyManager1;
        Object keyResult = AutoBuyManager.Entry.keyImpl(obj3);
        long marketResult = AutoBuyManager.marketImpl(obj4, keyResult);
        if (Long.compare(marketResult, 0L) <= 0) {
            FontRenderer.Face obj5 = UiDrawing.face18;
            int i = MenuTheme.mute();
            UiDrawing.measure10((GuiGraphicsExtractor)obj2, obj5, "рынок: нет данных", 1584.0F, f, 10.0F, i);
        } else {
            long obj7;
            label44: {
                if (((AutoBuyScreen)obj).enabled68) {
                    Object obj6 = ((AutoBuyScreen)obj).state110;
                    if (obj3 == obj6) {
                        if (((AutoBuyScreen)obj).label209.isEmpty()) {
                            obj7 = 0L;
                        } else {
                            obj7 = Long.parseLong(((AutoBuyScreen)obj).label209);
                        }
                        break label44;
                    }
                }

                obj7 = ((AutoBuyManager.Entry)obj3).stamp27;
            }

            float obj8 = 0.0F;
            if (Long.compare(obj7, 0L) > 0) {
                double obj9 = (obj7 - marketResult) * 100.0;
                double d = marketResult;
                long l = Math.round(obj9 / d);
                int i2 = Long.compare(l, 0L);
                String str;
                if (i2 == 0) {
                    str = "0%";
                } else {
                    int obj10 = Long.compare(l, 0L);
                    String str2;
                    if (obj10 < 0) {
                        str2 = "−";
                    } else {
                        str2 = "+";
                    }

                    long obj11 = Math.abs(l);
                    str = ("" + str2 + obj11 + "%");
                }

                float obj12 = UiDrawing.width(UiDrawing.face20, str, 10.0F);
                FontRenderer.Face face = UiDrawing.face20;
                float f2 = 1584.0F - obj12;
                int i3 = Long.compare(l, 0L);
                int i4;
                if (i3 < 0) {
                    i4 = UiDrawing.computeIndex29();
                } else if (Long.compare(l, 0L) == 0) {
                    i4 = MenuTheme.sub();
                } else {
                    i4 = UiDrawing.computeIndex49();
                }

                UiDrawing.measure11((GuiGraphicsExtractor)obj2, "autobuy.market.pct", face, str, f2, f, 10.0F, i4);
                obj8 = obj12 + 6.0F;
            }

            FontRenderer.Face obj13 = UiDrawing.face18;
            String str3 = AutoBuyManager.money(marketResult);
            String str4 = ("рынок ≈ " + str3);
            float f3 = 1584.0F - obj8;
            int i5 = MenuTheme.mute();
            UiDrawing.measure10((GuiGraphicsExtractor)obj2, obj13, str4, f3, f, 10.0F, i5);
        }

    }

    public static Function<String, float[]> makeReturn43(AutoBuyManager.Entry entry) {
        return (_p0) -> AutoBuyScreen.readValue245(entry, (String)_p0);
    }

    public static Predicate<AutoBuyManager.Entry> makeReturn44(AutoBuyScreen autoBuyScreen, List list) {
        return (_p0) -> AutoBuyScreen.readValue246(autoBuyScreen, list, (AutoBuyManager.Entry)_p0);
    }

    public static Function<AutoBuyManager.LogLine, float[]> makeReturn45(boolean flag, int i, int i2) {
        return (_p0) -> AutoBuyScreen.readINSTANCE4(flag, i, i2, (AutoBuyManager.LogLine)_p0);
    }

    public static void writeValue169() {
        lmb_new_0();
    }

    public static float[] readValue245(AutoBuyManager.Entry entry, String str) {
        return lmb_catalog_0(entry, str);
    }

    public static boolean readValue246(AutoBuyScreen autoBuyScreen, List list, AutoBuyManager.Entry entry) {
        return autoBuyScreen.lmb_buyList_0(list, entry);
    }

    public static float[] readINSTANCE4(boolean flag, int i, int i2, AutoBuyManager.LogLine logLine) {
        return lmb_logList_0(flag, i, i2, logLine);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        state105 = instance;
        AutoBuyManager.Server[] serverArr = new AutoBuyManager.Server[3];
        AutoBuyManager.Server funtime = AutoBuyManager.Server.FUNTIME;
        serverArr[0] = funtime;
        AutoBuyManager.Server holyworld = AutoBuyManager.Server.HOLYWORLD;
        serverArr[1] = holyworld;
        AutoBuyManager.Server spookytime = AutoBuyManager.Server.SPOOKYTIME;
        serverArr[2] = spookytime;
        serverArray = serverArr;
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        state106 = dateTimeFormatter;
        DateTimeFormatter dateTimeFormatter2 = DateTimeFormatter.ofPattern("dd.MM HH:mm");
        state107 = dateTimeFormatter2;
    }

}
