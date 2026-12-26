package ru.veylance.client.gui;
import ru.veylance.client.util.BaseDataset;
import ru.veylance.client.module.misc.BaseFinderModule;
import ru.veylance.client.util.UiComponent2;
import ru.veylance.client.util.ContainerItemIcons;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.util.InlineTextField;
import ru.veylance.client.util.ThemeManager;
import ru.veylance.client.util.WaypointManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

public final class BaseFinderScreen extends Screen {
    private static final Object state112;
    private static final float ratio318 = 360.0F;
    private static final float ratio319 = 110.0F;
    private static final float ratio320 = 1200.0F;
    private static final float ratio321 = 860.0F;
    private static final float ratio322 = 1492.0F;
    private static final float ratio323 = 140.0F;
    private static final float ratio324 = 226.0F;
    private static final float ratio325 = 36.0F;
    private static final float ratio326 = 392.0F;
    private static final float ratio327 = 400.0F;
    private static final float ratio328 = 804.0F;
    private static final float ratio329 = 190.0F;
    private static final float ratio330 = 1006.0F;
    private static final float ratio331 = 392.0F;
    private static final float ratio332 = 280.0F;
    private static final float ratio333 = 1122.0F;
    private static final float ratio334 = 662.0F;
    private static final float ratio335 = 60.0F;
    private static final float ratio336 = 66.0F;
    private static final float ratio337 = 862.0F;
    private static final float ratio338 = 0.014F;
    private static final float ratio339 = 0.32F;
    private static final long stamp61 = 2500000000L;
    private final BaseFinderModule baseFinderModule1;
    private final InlineTextField inlineTextField5;
    private final InlineTextField inlineTextField6;
    private final List entries31;
    private final Map table25;
    private final Set tracked7;
    private List entries32;
    private boolean enabled69;
    private boolean enabled70;
    private boolean enabled71;
    private int count207;
    private int count208;
    private int count209;
    private int count210;
    private Object state113;
    private long stamp62;
    private long stamp63;
    private String label211;
    private float ratio340;
    private float ratio341;
    private float ratio342;
    private float ratio343;
    private float ratio344;
    private float ratio345;
    private float ratio346;
    private float ratio347;
    private float ratio348;
    private float ratio349;
    private float ratio350;
    private float ratio351;
    private float ratio352;
    private float ratio353;
    private float ratio354;
    private float ratio355;
    private float ratio356;
    private float ratio357;
    private float ratio358;
    private float ratio359;

    public BaseFinderScreen(BaseFinderModule baseFinderModule) {
        super(Component.literal("BaseFinder"));
        Runnable task = resolveRunnable104(this);
        this.inlineTextField5 = new InlineTextField("Ник игрока", 32, task);
        Runnable task2 = resolveRunnable125(this);
        this.inlineTextField6 = new InlineTextField("Анархия", 6, task2);
        this.entries31 = new ArrayList();
        this.table25 = new IdentityHashMap();
        Set set = Collections.newSetFromMap(new IdentityHashMap());
        this.tracked7 = set;
        List list = List.of();
        this.entries32 = list;
        this.enabled69 = true;
        this.count207 = -1;
        this.count208 = -1;
        this.count209 = -1;
        this.label211 = "";
        Object obj = Objects.requireNonNull(baseFinderModule);
        this.baseFinderModule1 = (BaseFinderModule)obj;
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

    public boolean check26() {
        return runStep65(this);
    }

    private void process42() {
        Object obj = this;
        ((BaseFinderScreen)obj).enabled69 = true;
        ((BaseFinderScreen)obj).ratio356 = 0.0F;
        ((BaseFinderScreen)obj).ratio355 = 0.0F;
        }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        extractRenderStateImpl(this, graphics, i, i2, f);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent var1_arg, boolean flag) {
        Object instance = this;
        Object obj = var1_arg;
        if (!((BaseFinderScreen)instance).enabled70) {
            float obj2 = ((BaseFinderScreen)instance).ratio342;
            int i = obj2 != 0.6F ? (!Float.isNaN(obj2) && !Float.isNaN(0.6F) ? Float.compare(obj2, 0.6F) : 1) : 0;
            if (i >= 0) {
                int width = ((BaseFinderScreen)instance).width;
                int height = ((BaseFinderScreen)instance).height;
                MenuTheme.Layout layout2 = MenuTheme.layout(width, height);
                double d = ((MouseButtonEvent)obj).x();
                float f = layout2.x(d);
                double d2 = ((MouseButtonEvent)obj).y();
                float f2 = layout2.y(d2);
                int i2 = ((MouseButtonEvent)obj).button();
                boolean flag2;
                boolean flag3;
                if (i2 == 1) {
                    flag2 = true;
                    flag3 = true;
                } else {
                    flag2 = false;
                    flag3 = false;
                }

                int obj3 = ((MouseButtonEvent)obj).button();
                boolean flag4 = obj3 == 3;
                if (!flag3 || !UiDrawing.check20(f, f2, 1492.0F, 140.0F, 36.0F, 36.0F) && UiDrawing.check20(f, f2, 360.0F, 110.0F, 1200.0F, 860.0F)) {
                    if (flag3 && UiDrawing.check20(f, f2, 392.0F, 226.0F, 400.0F, 36.0F)) {
                        InlineTextField obj4 = ((BaseFinderScreen)instance).inlineTextField6;
                        obj4.focused = false;
                        if (!((BaseFinderScreen)instance).inlineTextField5.text.isEmpty()) {
                            int obj5 = f != 758.0F ? (!Float.isNaN(f) && !Float.isNaN(758.0F) ? Float.compare(f, 758.0F) : -1) : 0;
                            if (obj5 >= 0) {
                                ((BaseFinderScreen)instance).inlineTextField5.clear();
                            }
                        }

                        InlineTextField obj6 = ((BaseFinderScreen)instance).inlineTextField5;
                        obj6.focused = true;
                        ((BaseFinderScreen)instance).inlineTextField5.press(f);
                        return true;
                    }

                    if (flag3 && UiDrawing.check20(f, f2, 804.0F, 226.0F, 190.0F, 36.0F)) {
                        InlineTextField obj7 = ((BaseFinderScreen)instance).inlineTextField5;
                        obj7.focused = false;
                        if (!((BaseFinderScreen)instance).inlineTextField6.text.isEmpty()) {
                            int obj8 = f != 960.0F ? (!Float.isNaN(f) && !Float.isNaN(960.0F) ? Float.compare(f, 960.0F) : -1) : 0;
                            if (obj8 >= 0) {
                                ((BaseFinderScreen)instance).inlineTextField6.clear();
                            }
                        }

                        InlineTextField obj9 = ((BaseFinderScreen)instance).inlineTextField6;
                        obj9.focused = true;
                        ((BaseFinderScreen)instance).inlineTextField6.press(f);
                        return true;
                    }

                    InlineTextField obj10 = ((BaseFinderScreen)instance).inlineTextField5;
                    obj10.focused = false;
                    InlineTextField inlineTextField = ((BaseFinderScreen)instance).inlineTextField6;
                    inlineTextField.focused = false;
                    if (flag3 && ((BaseFinderScreen)instance).count209 != -1) {
                        FontRenderer.Face obj11 = UiDrawing.face15;
                        int i3 = ((BaseFinderScreen)instance).count209;
                        String str = ("Эта анархия · " + i3);
                        float f3 = UiDrawing.width(obj11, str, 12.0F) + 28.0F;
                        if (UiDrawing.check20(f, f2, 1006.0F, 226.0F, f3, 36.0F)) {
                            ((BaseFinderScreen)instance).ratio348 = 1.0F;
                            InlineTextField inlineTextField2 = ((BaseFinderScreen)instance).inlineTextField6;
                            Integer i4 = BaseDataset.parseAnarchy(((BaseFinderScreen)instance).inlineTextField6.text);
                            Integer i5 = ((BaseFinderScreen)instance).count209;
                            boolean flag5 = Objects.equals(i4, i5);
                            String str2;
                            if (flag5) {
                                str2 = "";
                            } else {
                                str2 = Integer.toString(((BaseFinderScreen)instance).count209);
                            }

                            inlineTextField2.set(str2);
                            return true;
                        }
                    }

                    if ((flag3 || flag4) && UiDrawing.check20(f, f2, 392.0F, 280.0F, 1122.0F, 662.0F)) {
                        for (Object obj12 : ((BaseFinderScreen)instance).entries31) {
                            Object[] obj13 = (Object[])obj12;
                            float f4 = (Float)obj13[1];
                            if (UiDrawing.check20(f, f2, 392.0F, f4, 1122.0F, 60.0F)) {
                                BaseDataset.Base obj14 = (BaseDataset.Base)obj13[0];
                                execStep837(instance, obj14, flag2);
                                return true;
                            }
                        }
                    }

                    return true;
                }

                execStep8(instance);
                return true;
            }
        }

        return true;
        }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        Object instance = this;
        float f = ((BaseFinderScreen)instance).ratio356;
        float f2 = (float)d4 * 66.0F * 2.0F;
        float f3 = f - f2;
        ((BaseFinderScreen)instance).ratio356 = f3;
        return true;
        }

    @Override
    public boolean keyPressed(KeyEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (((BaseFinderScreen)instance).enabled70) {
            return true;
        }

        int obj2 = ((KeyEvent)obj).key();
        boolean flag;
        if (obj2 != 40 && obj2 != 88) {
            flag = false;
        } else {
            flag = true;
        }

        boolean focused = ((BaseFinderScreen)instance).inlineTextField5.focused;
        InlineTextField inlineTextField;
        if (focused) {
            inlineTextField = ((BaseFinderScreen)instance).inlineTextField5;
        } else if (((BaseFinderScreen)instance).inlineTextField6.focused) {
            inlineTextField = ((BaseFinderScreen)instance).inlineTextField6;
        } else {
            inlineTextField = null;
        }

        if (inlineTextField != null) {
            if (obj2 == 41) {
                if (inlineTextField.text.isEmpty()) {
                    inlineTextField.focused = false;
                } else {
                    inlineTextField.clear();
                }

                return true;
            } else if (flag) {
                inlineTextField.focused = false;
                return true;
            } else if (obj2 == 43) {
                InlineTextField obj3 = ((BaseFinderScreen)instance).inlineTextField5;
                InlineTextField inlineTextField2 = ((BaseFinderScreen)instance).inlineTextField6;
                boolean focused2 = inlineTextField == inlineTextField2;
                obj3.focused = focused2;
                InlineTextField inlineTextField3 = ((BaseFinderScreen)instance).inlineTextField6;
                InlineTextField inlineTextField4 = ((BaseFinderScreen)instance).inlineTextField5;
                boolean focused3 = inlineTextField == inlineTextField4;
                inlineTextField3.focused = focused3;
                return true;
            } else {
                InlineTextField obj4 = ((BaseFinderScreen)instance).inlineTextField6;
                if (inlineTextField == obj4 && ((KeyEvent)obj).isPaste()) {
                    InlineTextField obj5 = ((BaseFinderScreen)instance).inlineTextField6;
                    Object obj6 = resolveObject4(((BaseFinderScreen)instance).minecraft.keyboardHandler.getClipboard());
                    obj5.set((String)obj6);
                    return true;
                } else {
                    Minecraft minecraft = ((BaseFinderScreen)instance).minecraft;
                    inlineTextField.keyPressed((KeyEvent)obj, minecraft);
                    return true;
                }
            }
        } else {
            if (obj2 == 9 && ((KeyEvent)obj).hasControlDown()) {
                InlineTextField obj7 = ((BaseFinderScreen)instance).inlineTextField5;
                obj7.focused = true;
                return true;
            }

            if (obj2 == 43) {
                InlineTextField obj8 = ((BaseFinderScreen)instance).inlineTextField5;
                obj8.focused = true;
                return true;
            }

            if (obj2 != 41) {
                if (obj2 == 78) {
                    float obj9 = ((BaseFinderScreen)instance).ratio356 + 596.0F;
                    ((BaseFinderScreen)instance).ratio356 = obj9;
                    return true;
                } else if (obj2 == 75) {
                    float obj10 = ((BaseFinderScreen)instance).ratio356 - 596.0F;
                    ((BaseFinderScreen)instance).ratio356 = obj10;
                    return true;
                } else if (obj2 == 74) {
                    ((BaseFinderScreen)instance).ratio356 = 0.0F;
                    return true;
                } else {
                    return ((BaseFinderScreen)instance).evalCheck446((KeyEvent)obj);
                }
            } else if (((BaseFinderScreen)instance).inlineTextField5.text.isEmpty() && ((BaseFinderScreen)instance).inlineTextField6.text.isEmpty()) {
                execStep8(instance);
                return true;
            } else {
                ((BaseFinderScreen)instance).inlineTextField5.clear();
                ((BaseFinderScreen)instance).inlineTextField6.clear();
                return true;
            }
        }
        }

    @Override
    public boolean charTyped(CharacterEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (((BaseFinderScreen)instance).enabled70 || Long.compare(((BaseFinderScreen)instance).stamp62, 0L) == 0) {
            return true;
        } else if (((BaseFinderScreen)instance).inlineTextField6.focused) {
            int obj2 = ((CharacterEvent)obj).codepoint();
            return obj2 >= 48 && obj2 <= 57 || obj2 == 45 && ((BaseFinderScreen)instance).inlineTextField6.text.isEmpty()
                ? ((BaseFinderScreen)instance).inlineTextField6.charTyped((CharacterEvent)obj)
                : true;
        } else if (((BaseFinderScreen)instance).inlineTextField5.focused) {
            return ((BaseFinderScreen)instance).inlineTextField5.charTyped((CharacterEvent)obj);
        } else if (((CharacterEvent)obj).isAllowedChatCharacter() && !Character.isWhitespace(((CharacterEvent)obj).codepoint())) {
            InlineTextField obj3 = ((BaseFinderScreen)instance).inlineTextField5;
            obj3.focused = true;
            return ((BaseFinderScreen)instance).inlineTextField5.charTyped((CharacterEvent)obj);
        } else {
            return ((BaseFinderScreen)instance).evalCheck445((CharacterEvent)obj);
        }
        }

    @Override
    public void onClose() {
        onCloseImpl(this);
    }

    @Override
    public void removed() {
        Object instance = this;
        if (((BaseFinderScreen)instance).enabled71
            && ((BaseFinderScreen)instance).minecraft != null
            && ((BaseFinderScreen)instance).minecraft.textInputManager() != null) {
            ((BaseFinderScreen)instance).enabled71 = false;
            ((BaseFinderScreen)instance).minecraft.onTextInputFocusChange((GuiEventListener)instance, false);
        }
        }

    private static boolean lmb_digits_0(int i) {
        return i >= 48 && i <= 57;
        }

    private static float[] lmb_list_0(boolean flag, BaseDataset.Base var1_arg) {
        Object obj = var1_arg;
        boolean flag2 = flag;
        float[] floats = new float[]{0.0F, 0.0F, 0.0F};
        float f;
        if (flag2) {
            f = 1.0F;
        } else {
            f = 0.0F;
        }

        floats[1] = f;
        floats[2] = 0.0F;
        return (float[])(floats);
        }

    private static Runnable resolveRunnable104(BaseFinderScreen baseFinderScreen) {
        return makeReturn197(baseFinderScreen);
    }

    private static Runnable resolveRunnable125(BaseFinderScreen baseFinderScreen) {
        return makeReturn198(baseFinderScreen);
    }

    private static Function<BaseDataset.Base, float[]> resolveFunction47(boolean flag) {
        return makeReturn199(flag);
    }

    private static IntPredicate resolveIntPredicate8() {
        return ((IntPredicate)((_p0) -> BaseFinderScreen.readINSTANCE8(_p0)));
    }

    private static IntConsumer resolveIntConsumer(StringBuilder sb) {
        return makeReturn200(sb);
    }

    public boolean evalCheck445(CharacterEvent characterEvent) {
        return super.charTyped(characterEvent);
    }

    public static void extractRenderStateImpl(Object instance, Object obj, int i, int i2, float f) {
        boolean obj2;
        boolean flag;
        if (runStep65(instance) && !((BaseFinderScreen)instance).enabled70) {
            obj2 = true;
            flag = true;
        } else {
            obj2 = false;
            flag = false;
        }

        boolean obj3 = ((BaseFinderScreen)instance).enabled71;
        if (flag != obj3
            && ((BaseFinderScreen)instance).minecraft != null
            && ((BaseFinderScreen)instance).minecraft.getWindow() != null
            && ((BaseFinderScreen)instance).minecraft.textInputManager() != null) {
            ((BaseFinderScreen)instance).enabled71 = obj2;
            ((BaseFinderScreen)instance).minecraft.onTextInputFocusChange((GuiEventListener)instance, obj2);
        }

        long obj4 = System.nanoTime();
        int i3 = Long.compare(((BaseFinderScreen)instance).stamp62, 0L);
        float f2;
        if (i3 == 0) {
            f2 = 0.016F;
        } else {
            long obj5 = ((BaseFinderScreen)instance).stamp62;
            float f3 = (float)(obj4 - obj5) / 1.0E9F;
            f2 = Math.min(0.1F, f3);
        }

        ((BaseFinderScreen)instance).stamp62 = obj4;
        if (!((BaseFinderScreen)instance).enabled70) {
            float obj6 = ((BaseFinderScreen)instance).ratio340 + f2;
            ((BaseFinderScreen)instance).ratio340 = obj6;
        }

        float obj7 = ((BaseFinderScreen)instance).ratio341 + f2;
        ((BaseFinderScreen)instance).ratio341 = obj7;
        execStep154(instance);
        if (!ThemeManager.INSTANCE.animations()) {
            float obj8 = Math.max(((BaseFinderScreen)instance).ratio340, 10.0F);
            ((BaseFinderScreen)instance).ratio340 = obj8;
            float f4 = Math.max(((BaseFinderScreen)instance).ratio341, 10.0F);
            ((BaseFinderScreen)instance).ratio341 = f4;
        }

        float obj9 = ((BaseFinderScreen)instance).ratio342;
        boolean flag2 = ((BaseFinderScreen)instance).enabled70;
        float f5;
        if (flag2) {
            f5 = -f2 / 0.18F;
        } else {
            f5 = f2 / 0.3F;
        }

        float obj10 = obj9 + f5;
        float f6 = Math.min(1.0F, obj10);
        float f7 = Math.max(0.0F, f6);
        ((BaseFinderScreen)instance).ratio342 = f7;
        if (((BaseFinderScreen)instance).enabled70) {
            float obj11 = ((BaseFinderScreen)instance).ratio342;
            int i4 = obj11 != 0.0F ? (!Float.isNaN(obj11) && !Float.isNaN(0.0F) ? Float.compare(obj11, 0.0F) : -1) : 0;
            if (i4 == 0) {
                ((BaseFinderScreen)instance).minecraft.gui.setScreen((Screen)null);
                return;
            }
        }

        float obj12 = MenuTheme.smooth(((BaseFinderScreen)instance).ratio342);
        float f8 = 0.85F * obj12;
        UiComponent2.dim((GuiGraphicsExtractor)obj, f8);
        int i5 = ((GuiGraphicsExtractor)obj).guiWidth();
        int i6 = ((GuiGraphicsExtractor)obj).guiHeight();
        MenuTheme.Layout layout2 = MenuTheme.layout(i5, i6);
        MenuTheme.begin((GuiGraphicsExtractor)obj, layout2);
        double d = i;
        float f9 = layout2.x(d);
        ((BaseFinderScreen)instance).ratio343 = f9;
        double d2 = i2;
        float f10 = layout2.y(d2);
        ((BaseFinderScreen)instance).ratio344 = f10;
        float f11 = ((GuiShapeRenderer)state112).opacity();
        Object obj13 = state112;
        float f12 = f11 * obj12;
        ((GuiShapeRenderer)obj13).draw41(f12);
        ((GuiGraphicsExtractor)obj).pose().pushMatrix();
        ((GuiGraphicsExtractor)obj).pose().translate(960.0F, 540.0F);
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj).pose();
        float f13 = 0.06F * obj12;
        float f14 = 0.94F + f13;
        float f15 = 0.06F * obj12;
        float f16 = 0.94F + f15;
        matrix3x2fStack.scale(f14, f16);
        Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)obj).pose();
        float f17 = -960.0F;
        float f18 = -540.0F;
        float f19 = (1.0F - obj12) * 14.0F;
        float f20 = f18 + f19;
        matrix3x2fStack2.translate(f17, f20);
        WidgetDrawing.drawPanel((GuiGraphicsExtractor)obj, 360.0F, 110.0F, 1200.0F, 860.0F, 18.0F);
        execStep210(instance, obj, f2, obj4);
        float f21 = calcScalar31(instance, 0.08F);
        Object obj14 = state112;
        float f22 = 1.0F - f21;
        float f23 = 1136.0F * f22 / 2.0F;
        float f24 = 392.0F + f23;
        float f25 = 1136.0F * f21;
        int i7 = UiDrawing.white(0.06F);
        ((GuiShapeRenderer)obj14).render191((GuiGraphicsExtractor)obj, f24, 206.0F, f25, 1.0F, 0.0F, i7);
        execStep821(instance, obj, f2, obj4);
        int i8 = obj12 != 0.6F ? (!Float.isNaN(obj12) && !Float.isNaN(0.6F) ? Float.compare(obj12, 0.6F) : -1) : 0;
        boolean flag3 = i8 > 0;
        execStep131(instance, obj, f2, flag3);
        ((GuiGraphicsExtractor)obj).pose().popMatrix();
        ((GuiShapeRenderer)state112).draw41(f11);
        MenuTheme.end((GuiGraphicsExtractor)obj);
    }

    public boolean evalCheck446(KeyEvent keyEvent) {
        return super.keyPressed(keyEvent);
    }

    public static void onCloseImpl(Object instance) {
        execStep8(instance);
    }

    public static boolean runStep65(Object obj) {
        return ((BaseFinderScreen)obj).inlineTextField5.focused || ((BaseFinderScreen)obj).inlineTextField6.focused;
    }

    public static Object resolveObject4(Object obj) {
        StringBuilder stringBuilder = new StringBuilder();
        if (obj != null) {
            IntStream obj2 = ((String)obj).chars();
            IntPredicate intPredicate = resolveIntPredicate8();
            IntStream intStream = obj2.filter(intPredicate).limit(6L);
            Objects.requireNonNull(stringBuilder);
            IntConsumer intConsumer = resolveIntConsumer(stringBuilder);
            intStream.forEach(intConsumer);
        }

        return stringBuilder.toString();
    }

    public static void execStep8(Object obj) {
        InlineTextField obj2 = ((BaseFinderScreen)obj).inlineTextField5;
        obj2.focused = false;
        InlineTextField inlineTextField = ((BaseFinderScreen)obj).inlineTextField6;
        inlineTextField.focused = false;
        ((BaseFinderScreen)obj).enabled70 = true;
    }

    public static void execStep131(Object obj, Object obj2, float f, boolean flag) {
        Object obj4 = obj;
        Object obj5 = obj2;
        float f2 = f;
        boolean flag2 = flag;
        ((BaseFinderScreen)obj).entries31.clear();
        float f3 = ((BaseFinderScreen)obj).entries32.size() * 66.0F - 6.0F;
        float f4 = Math.max(0.0F, f3);
        float f5 = ((BaseFinderScreen)obj).ratio356;
        float f6 = f4 - 662.0F;
        float f7 = Math.max(0.0F, f6);
        float f8 = Math.min(f5, f7);
        float f9 = Math.max(0.0F, f8);
        ((BaseFinderScreen)obj).ratio356 = f9;
        float f10 = ((BaseFinderScreen)obj).ratio355;
        float f11 = ((BaseFinderScreen)obj).ratio356;
        float f12 = UiDrawing.approach(f10, f11, f, 18.0F);
        ((BaseFinderScreen)obj).ratio355 = f12;
        boolean empty = ((BaseFinderScreen)obj).entries32.isEmpty();
        float f13;
        if (empty) {
            f13 = UiDrawing.approach(((BaseFinderScreen)obj).ratio357, 1.0F, f, 9.0F);
        } else {
            f13 = 0.0F;
        }

        ((BaseFinderScreen)obj).ratio357 = f13;
        if (empty) {
            ((BaseFinderScreen)obj).table25.clear();
            if (BaseFinderModule.resolveObject105(((BaseFinderScreen)obj).baseFinderModule1) == null) {
                Object obj6 = BaseFinderModule.resolveObject563(((BaseFinderScreen)obj).baseFinderModule1);
                if (obj6 != null) {
                    float obj7 = ((BaseFinderScreen)obj).ratio357;
                    execStep755(obj, obj2, "alert", "Список баз не загрузился", obj6, obj7, 0.0F);
                } else {
                    float obj8 = ((BaseFinderScreen)obj).ratio357;
                    float f14 = ((BaseFinderScreen)obj).ratio340 * 5.0F;
                    execStep755(obj, obj2, "refresh", "Загрузка…", "Читаю bases.json", obj8, f14);
                }
            } else {
                float obj9 = ((BaseFinderScreen)obj).ratio357;
                execStep755(obj, obj2, "search", "Ничего не нашлось", "Проверьте ник и номер анархии", obj9, 0.0F);
            }
        } else {
            float obj10 = ((BaseFinderScreen)obj).ratio343;
            float f15 = ((BaseFinderScreen)obj).ratio344;
            boolean flag3 = UiDrawing.check20(obj10, f15, 392.0F, 280.0F, 1122.0F, 662.0F);
            execStep144(obj, obj2, 388.0F, 280.0F, 1130.0F, 662.0F);
            Minecraft minecraft = ((BaseFinderScreen)obj).minecraft;
            LocalPlayer player2;
            if (minecraft == null) {
                player2 = null;
            } else {
                player2 = ((BaseFinderScreen)obj).minecraft.player;
            }

            String obj11 = WaypointManager.currentDimension();
            float f16 = ((GuiShapeRenderer)state112).opacity();
            int i = (int)(((BaseFinderScreen)obj).ratio355 / 66.0F);
            int i2 = Math.max(0, i);
            ((BaseFinderScreen)obj).tracked7.clear();
            int i3 = i2;

            while (true) {
                int obj12 = ((BaseFinderScreen)obj4).entries32.size();
                if (i3 >= obj12) {
                    break;
                }

                float obj13 = i3 * 66.0F;
                float f17 = 280.0F + obj13;
                float f18 = ((BaseFinderScreen)obj4).ratio355;
                float f19 = f17 - f18;
                int i4 = f19 != 942.0F ? (!Float.isNaN(f19) && !Float.isNaN(942.0F) ? Float.compare(f19, 942.0F) : -1) : 0;
                if (i4 > 0) {
                    break;
                }

                boolean obj3;
                BaseDataset.Base base;
                boolean flag4;
                boolean flag5;
                label103: {
                    Object obj14 = ((BaseFinderScreen)obj4).entries32.get(i3);
                    base = (BaseDataset.Base)obj14;
                    obj3 = BaseFinderModule.check122(base);
                    flag4 = obj3;
                    if (flag3) {
                        float obj15 = ((BaseFinderScreen)obj4).ratio343;
                        float f20 = ((BaseFinderScreen)obj4).ratio344;
                        if (UiDrawing.check20(obj15, f20, 392.0F, f19, 1122.0F, 60.0F)) {
                            flag5 = true;
                            break label103;
                        }
                    }

                    flag5 = false;
                }

                Map obj16 = ((BaseFinderScreen)obj4).table25;
                Function func = resolveFunction47(obj3);
                Object obj17 = obj16.computeIfAbsent(base, func);
                float[] floats = (float[])obj17;
                ((BaseFinderScreen)obj4).tracked7.add(base);
                float f21 = floats[0];
                float f22;
                if (flag5) {
                    f22 = 1.0F;
                } else {
                    f22 = 0.0F;
                }

                float obj18 = UiDrawing.approach(f21, f22, f2, 16.0F);
                floats[0] = obj18;
                float f23 = floats[1];
                float f24;
                if (flag4) {
                    f24 = 1.0F;
                } else {
                    f24 = 0.0F;
                }

                float obj19 = UiDrawing.approach(f23, f24, f2, 12.0F);
                floats[1] = obj19;
                float f25 = UiDrawing.approach(floats[2], 0.0F, f2, 8.0F);
                floats[2] = f25;
                float f26 = ((BaseFinderScreen)obj4).ratio341;
                float f27 = Math.min(i3 - i2, 14) * 0.028F;
                float f28 = calcScalar7((f26 - f27) / 0.3F);
                float f29 = UiDrawing.smooth(f28);
                int i5 = f29 != 0.001F ? (!Float.isNaN(f29) && !Float.isNaN(0.001F) ? Float.compare(f29, 0.001F) : 1) : 0;
                if (i5 > 0) {
                    List obj20 = ((BaseFinderScreen)obj4).entries31;
                    Object[] args = new Object[]{base, null};
                    Float f30 = f19;
                    args[1] = f30;
                    obj20.add(args);
                    String str = null;
                    if (player2 != null) {
                        int anarchyResult = BaseDataset.Base.anarchyImpl(base);
                        int i6 = ((BaseFinderScreen)obj4).count209;
                        if (anarchyResult == i6 && ((String)BaseDataset.Base.worldImpl(base)).equals(obj11)) {
                            double x = player2.getX();
                            double y = player2.getY();
                            double z = player2.getZ();
                            str = BaseDataset.formatDistance(Math.sqrt(BaseDataset.Base.distanceSqrImpl(base, x, y, z)));
                        }
                    }

                    boolean obj23;
                    float f41;
                    float f42;
                    float f43;
                    label88: {
                        Object obj21 = state112;
                        float f31 = f16 * f29;
                        ((GuiShapeRenderer)obj21).draw41(f31);
                        ((GuiGraphicsExtractor)obj5).pose().pushMatrix();
                        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj5).pose();
                        float f32 = (1.0F - f29) * 18.0F;
                        matrix3x2fStack.translate(f32, 0.0F);
                        float f33 = f19 + 30.0F;
                        float f34 = calcScalar114(f28);
                        float f35 = 0.03F * f34;
                        float f36 = 0.97F + f35;
                        float f37 = floats[2];
                        float f38 = 0.015F * f37;
                        float f39 = 1.0F - f38;
                        float f40 = f36 * f39;
                        execStep137(obj5, 953.0F, f33, f40, 0.0F);
                        f41 = floats[0];
                        f42 = floats[1];
                        f43 = floats[2];
                        if (flag2) {
                            int obj22 = f28 != 0.45F ? (!Float.isNaN(f28) && !Float.isNaN(0.45F) ? Float.compare(f28, 0.45F) : -1) : 0;
                            if (obj22 > 0) {
                                obj23 = true;
                                break label88;
                            }
                        }

                        obj23 = false;
                    }

                    execStep140(obj4, obj5, base, f19, f41, f42, f43, str, obj23);
                    ((GuiGraphicsExtractor)obj5).pose().popMatrix();
                    ((GuiGraphicsExtractor)obj5).pose().popMatrix();
                }

                i3++;
            }

            ((GuiShapeRenderer)state112).draw41(f16);
            Set set = ((BaseFinderScreen)obj4).table25.keySet();
            Set set2 = ((BaseFinderScreen)obj4).tracked7;
            set.retainAll(set2);
            execStep703(obj4, obj5);
            execStep538(obj4, obj5, f4, f2);
        }
    }

    public static void execStep154(Object obj) {
        Object obj2 = obj;
        Object obj3 = BaseFinderModule.resolveObject105(((BaseFinderScreen)obj).baseFinderModule1);
        if (obj3 == null) {
            List obj4 = List.of();
            ((BaseFinderScreen)obj).entries32 = obj4;
        } else {
            int obj5 = BaseFinderModule.computeIndex92();
            ((BaseFinderScreen)obj).count209 = obj5;
            String str = WaypointManager.currentDimension();
            if (!((BaseFinderScreen)obj).enabled69) {
                int obj6 = ((BaseFinderScreen)obj).count207;
                int i = BaseFinderModule.runStep283(((BaseFinderScreen)obj).baseFinderModule1);
                if (obj6 == i) {
                    int obj7 = ((BaseFinderScreen)obj).count208;
                    int i2 = ((BaseFinderScreen)obj).count209;
                    if (obj7 == i2 && Objects.equals(((BaseFinderScreen)obj).state113, str)) {
                        return;
                    }
                }
            }

            Minecraft minecraft = ((BaseFinderScreen)obj).minecraft;
            LocalPlayer player2;
            if (minecraft == null) {
                player2 = null;
            } else {
                player2 = ((BaseFinderScreen)obj).minecraft.player;
            }

            String text = ((BaseFinderScreen)obj).inlineTextField5.text;
            String text2 = ((BaseFinderScreen)obj).inlineTextField6.text;
            List list = BaseDataset.resolveList23((List)obj3, text, text2);
            if (player2 != null) {
                int obj8 = ((BaseFinderScreen)obj).count209;
                double x = player2.getX();
                double y = player2.getY();
                double z = player2.getZ();
                list = BaseDataset.order(list, obj8, str, x, y, z);
            }

            ((BaseFinderScreen)obj).entries32 = list;
            ((BaseFinderScreen)obj).count210 = 0;
            if (((BaseFinderScreen)obj).count209 != -1) {
                for (Object obj9 : (List)obj3) {
                    int anarchyResult = BaseDataset.Base.anarchyImpl((BaseDataset.Base)obj9);
                    int i3 = ((BaseFinderScreen)obj2).count209;
                    if (anarchyResult == i3) {
                        int obj10 = ((BaseFinderScreen)obj2).count210 + 1;
                        ((BaseFinderScreen)obj2).count210 = obj10;
                    }
                }
            }

            ((BaseFinderScreen)obj2).enabled69 = false;
            int i4 = BaseFinderModule.runStep283(((BaseFinderScreen)obj2).baseFinderModule1);
            ((BaseFinderScreen)obj2).count207 = i4;
            int i5 = ((BaseFinderScreen)obj2).count209;
            ((BaseFinderScreen)obj2).count208 = i5;
            ((BaseFinderScreen)obj2).state113 = str;
            ((BaseFinderScreen)obj2).ratio341 = 0.0F;
        }
    }

    public static float calcScalar31(Object obj, float f) {
        return UiDrawing.smooth(calcScalar7((((BaseFinderScreen)obj).ratio340 - f) / 0.32F));
    }

    public static void execStep210(Object obj, Object obj2, float f, long l) {
        boolean obj5;
        label53: {
            FontRenderer.Face obj3 = UiDrawing.face16;
            int i = UiDrawing.computeIndex47();
            calcScalar25(obj, obj2, obj3, "Базы", 392.0F, 149.0F, 20.0F, i, 0.04F);
            if (!((BaseFinderScreen)obj).label211.isEmpty()) {
                long obj4 = ((BaseFinderScreen)obj).stamp63;
                if (Long.compare(l - obj4, 2500000000L) < 0) {
                    obj5 = true;
                    break label53;
                }
            }

            obj5 = false;
        }

        Object obj6 = BaseFinderModule.resolveObject105(((BaseFinderScreen)obj).baseFinderModule1);
        String str;
        if (obj5) {
            str = ((BaseFinderScreen)obj).label211;
        } else if (obj6 == null) {
            if (BaseFinderModule.resolveObject563(((BaseFinderScreen)obj).baseFinderModule1) != null) {
                Object obj7 = BaseFinderModule.resolveObject563(((BaseFinderScreen)obj).baseFinderModule1);
                str = ("Список баз не загрузился: " + obj7);
            } else {
                str = "Загрузка списка баз…";
            }
        } else if (((BaseFinderScreen)obj).count209 == -1) {
            int obj8 = ((List)obj6).size();
            str = ("Анархия не определена · баз в файле: " + obj8);
        } else {
            int obj9 = ((BaseFinderScreen)obj).count209;
            int i2 = ((BaseFinderScreen)obj).count210;
            int i3 = ((List)obj6).size();
            str = ("Вы на анархии " + obj9 + " · баз здесь: " + i2 + " · всего: " + i3);
        }

        String obj10 = UiDrawing.resolveLabel5(UiDrawing.face14, str, 12.5F, 1060.0F);
        int i4;
        if (obj5) {
            i4 = UiDrawing.computeIndex47();
        } else {
            i4 = MenuTheme.sub();
        }

        float obj11 = ((BaseFinderScreen)obj).ratio340;
        int i5 = obj11 != 0.8F ? (!Float.isNaN(obj11) && !Float.isNaN(0.8F) ? Float.compare(obj11, 0.8F) : 1) : 0;
        if (i5 < 0) {
            float obj12 = ((GuiShapeRenderer)state112).opacity();
            ((GuiShapeRenderer)state112).draw41(0.0F);
            FontRenderer.Face face = UiDrawing.face14;
            UiDrawing.measure11((GuiGraphicsExtractor)obj2, "basefinder.status", face, obj10, 392.0F, 172.0F, 12.5F, i4);
            ((GuiShapeRenderer)state112).draw41(obj12);
            FontRenderer.Face face2 = UiDrawing.face14;
            calcScalar25(obj, obj2, face2, obj10, 392.0F, 172.0F, 12.5F, i4, 0.1F);
        } else {
            FontRenderer.Face obj13 = UiDrawing.face14;
            UiDrawing.measure11((GuiGraphicsExtractor)obj2, "basefinder.status", obj13, obj10, 392.0F, 172.0F, 12.5F, i4);
        }

        float obj14 = ((BaseFinderScreen)obj).ratio345;
        float f2 = ((BaseFinderScreen)obj).ratio343;
        float f3 = ((BaseFinderScreen)obj).ratio344;
        boolean flag = UiDrawing.check20(f2, f3, 1492.0F, 140.0F, 36.0F, 36.0F);
        float f4;
        if (flag) {
            f4 = 1.0F;
        } else {
            f4 = 0.0F;
        }

        float obj15 = UiDrawing.approach(obj14, f4, f, 16.0F);
        ((BaseFinderScreen)obj).ratio345 = obj15;
        float f5 = calcScalar114(calcScalar31(obj, 0.12F));
        float f6 = 0.4F * f5;
        float f7 = 0.6F + f6;
        execStep137(obj2, 1510.0F, 158.0F, f7, 0.0F);
        Object obj16 = state112;
        float f8 = ((BaseFinderScreen)obj).ratio345;
        float f9 = 0.06F * f8;
        int i6 = UiDrawing.white(0.05F + f9);
        ((GuiShapeRenderer)obj16).render191((GuiGraphicsExtractor)obj2, 1492.0F, 140.0F, 36.0F, 36.0F, 10.0F, i6);
        ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
        ((GuiGraphicsExtractor)obj2).pose().translate(1510.0F, 158.0F);
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
        double d = Math.PI / 2;
        double d2 = UiDrawing.smooth(((BaseFinderScreen)obj).ratio345);
        float f10 = (float)(d * d2);
        matrix3x2fStack.rotate(f10);
        float f11 = ((BaseFinderScreen)obj).ratio345;
        float f12 = 2.0F * f11;
        float f13 = 14.0F + f12;
        int i7 = MenuTheme.sub();
        int i8 = UiDrawing.computeIndex47();
        float f14 = ((BaseFinderScreen)obj).ratio345;
        int i9 = UiDrawing.mix(i7, i8, f14);
        UiDrawing.render37((GuiGraphicsExtractor)obj2, "x", 0.0F, 0.0F, f13, i9);
        ((GuiGraphicsExtractor)obj2).pose().popMatrix();
        ((GuiGraphicsExtractor)obj2).pose().popMatrix();
    }

    public static void execStep821(Object obj, Object obj2, float f, long l) {
        float obj3 = ((BaseFinderScreen)obj).ratio351;
        boolean focused = ((BaseFinderScreen)obj).inlineTextField5.focused;
        float f2;
        if (focused) {
            f2 = 1.0F;
        } else {
            f2 = 0.0F;
        }

        float obj4 = UiDrawing.approach(obj3, f2, f, 14.0F);
        ((BaseFinderScreen)obj).ratio351 = obj4;
        float f3 = ((BaseFinderScreen)obj).ratio352;
        boolean focused2 = ((BaseFinderScreen)obj).inlineTextField6.focused;
        float f4;
        if (focused2) {
            f4 = 1.0F;
        } else {
            f4 = 0.0F;
        }

        float obj5 = UiDrawing.approach(f3, f4, f, 14.0F);
        ((BaseFinderScreen)obj).ratio352 = obj5;
        float f5 = ((BaseFinderScreen)obj).ratio349;
        float f6 = ((BaseFinderScreen)obj).ratio343;
        float f7 = ((BaseFinderScreen)obj).ratio344;
        boolean flag = UiDrawing.check20(f6, f7, 392.0F, 226.0F, 400.0F, 36.0F);
        float f8;
        if (flag) {
            f8 = 1.0F;
        } else {
            f8 = 0.0F;
        }

        float obj6 = UiDrawing.approach(f5, f8, f, 16.0F);
        ((BaseFinderScreen)obj).ratio349 = obj6;
        float f9 = ((BaseFinderScreen)obj).ratio350;
        float f10 = ((BaseFinderScreen)obj).ratio343;
        float f11 = ((BaseFinderScreen)obj).ratio344;
        boolean flag2 = UiDrawing.check20(f10, f11, 804.0F, 226.0F, 190.0F, 36.0F);
        float f12;
        if (flag2) {
            f12 = 1.0F;
        } else {
            f12 = 0.0F;
        }

        float obj7 = UiDrawing.approach(f9, f12, f, 16.0F);
        ((BaseFinderScreen)obj).ratio350 = obj7;
        float f13 = ((BaseFinderScreen)obj).ratio353;
        boolean empty = ((BaseFinderScreen)obj).inlineTextField5.text.isEmpty();
        float f14;
        if (empty) {
            f14 = 0.0F;
        } else {
            f14 = 1.0F;
        }

        float obj8 = UiDrawing.approach(f13, f14, f, 16.0F);
        ((BaseFinderScreen)obj).ratio353 = obj8;
        float f15 = ((BaseFinderScreen)obj).ratio354;
        boolean empty2 = ((BaseFinderScreen)obj).inlineTextField6.text.isEmpty();
        float f16;
        if (empty2) {
            f16 = 0.0F;
        } else {
            f16 = 1.0F;
        }

        float obj9 = UiDrawing.approach(f15, f16, f, 16.0F);
        ((BaseFinderScreen)obj).ratio354 = obj9;
        float f17 = ((GuiShapeRenderer)state112).opacity();
        float f18 = calcScalar31(obj, 0.14F);
        Object obj10 = state112;
        float f19 = f17 * f18;
        ((GuiShapeRenderer)obj10).draw41(f19);
        InlineTextField inlineTextField = ((BaseFinderScreen)obj).inlineTextField5;
        float f20 = ((BaseFinderScreen)obj).ratio351;
        float f21 = ((BaseFinderScreen)obj).ratio349;
        float f22 = ((BaseFinderScreen)obj).ratio353;
        float f23 = (1.0F - f18) * 10.0F;
        execStep665(obj, obj2, inlineTextField, "search", 392.0F, 400.0F, f20, f21, f22, f23, f, l);
        float f24 = calcScalar31(obj, 0.19F);
        Object obj11 = state112;
        float f25 = f17 * f24;
        ((GuiShapeRenderer)obj11).draw41(f25);
        InlineTextField inlineTextField2 = ((BaseFinderScreen)obj).inlineTextField6;
        float f26 = ((BaseFinderScreen)obj).ratio352;
        float f27 = ((BaseFinderScreen)obj).ratio350;
        float f28 = ((BaseFinderScreen)obj).ratio354;
        float f29 = (1.0F - f24) * 10.0F;
        execStep665(obj, obj2, inlineTextField2, "hash", 804.0F, 190.0F, f26, f27, f28, f29, f, l);
        int i = ((BaseFinderScreen)obj).count209;
        boolean flag3 = i != -1;
        String str;
        if (flag3) {
            int obj12 = ((BaseFinderScreen)obj).count209;
            str = ("Эта анархия · " + obj12);
        } else {
            str = "Анархия не определена";
        }

        boolean obj14;
        float f30;
        label112: {
            f30 = UiDrawing.width(UiDrawing.face15, str, 12.0F) + 28.0F;
            if (flag3) {
                Integer obj13 = BaseDataset.parseAnarchy(((BaseFinderScreen)obj).inlineTextField6.text);
                Integer i2 = ((BaseFinderScreen)obj).count209;
                if (Objects.equals(obj13, i2)) {
                    obj14 = true;
                    break label112;
                }
            }

            obj14 = false;
        }

        float obj15;
        float f32;
        label107: {
            obj15 = ((BaseFinderScreen)obj).ratio346;
            if (flag3) {
                float obj16 = ((BaseFinderScreen)obj).ratio343;
                float f31 = ((BaseFinderScreen)obj).ratio344;
                if (UiDrawing.check20(obj16, f31, 1006.0F, 226.0F, f30, 36.0F)) {
                    f32 = 1.0F;
                    break label107;
                }
            }

            f32 = 0.0F;
        }

        float obj17 = UiDrawing.approach(obj15, f32, f, 16.0F);
        ((BaseFinderScreen)obj).ratio346 = obj17;
        float f33 = ((BaseFinderScreen)obj).ratio347;
        float f34;
        if (obj14) {
            f34 = 1.0F;
        } else {
            f34 = 0.0F;
        }

        float obj18 = UiDrawing.approach(f33, f34, f, 14.0F);
        ((BaseFinderScreen)obj).ratio347 = obj18;
        float f35 = UiDrawing.approach(((BaseFinderScreen)obj).ratio348, 0.0F, f, 9.0F);
        ((BaseFinderScreen)obj).ratio348 = f35;
        float f36 = calcScalar31(obj, 0.24F);
        Object obj19 = state112;
        float f37 = f17 * f36;
        ((GuiShapeRenderer)obj19).draw41(f37);
        float f38 = f30 / 2.0F;
        float f39 = 1006.0F + f38;
        float f40 = ((BaseFinderScreen)obj).ratio348;
        float f41 = 0.06F * f40;
        float f42 = 1.0F - f41;
        float f43 = (1.0F - f36) * 10.0F;
        execStep137(obj2, f39, 244.0F, f42, f43);
        Object obj20 = state112;
        float f44 = ((BaseFinderScreen)obj).ratio346;
        float f45 = 0.04F * f44;
        int i3 = UiDrawing.white(0.04F + f45);
        int i4 = UiDrawing.accent(0.18F);
        float f46 = ((BaseFinderScreen)obj).ratio347;
        int i5 = UiDrawing.mix(i3, i4, f46);
        ((GuiShapeRenderer)obj20).render191((GuiGraphicsExtractor)obj2, 1006.0F, 226.0F, f30, 36.0F, 10.0F, i5);
        float f47 = ((BaseFinderScreen)obj).ratio347;
        int i6 = f47 != 0.01F ? (!Float.isNaN(f47) && !Float.isNaN(0.01F) ? Float.compare(f47, 0.01F) : -1) : 0;
        if (i6 > 0) {
            Object obj21 = state112;
            float f48 = ((BaseFinderScreen)obj).ratio347;
            int i7 = UiDrawing.accent(0.4F * f48);
            ((GuiShapeRenderer)obj21).outline((GuiGraphicsExtractor)obj2, 1006.0F, 226.0F, f30, 36.0F, 10.0F, i7, 1.0F);
        }

        int obj23;
        if (flag3) {
            int obj22 = MenuTheme.sub();
            int i8 = UiDrawing.computeIndex47();
            float f49 = ((BaseFinderScreen)obj).ratio347;
            float f50 = ((BaseFinderScreen)obj).ratio346;
            float f51 = Math.max(f49, f50);
            obj23 = UiDrawing.mix(obj22, i8, f51);
        } else {
            obj23 = MenuTheme.mute();
        }

        FontRenderer.Face obj24 = UiDrawing.face15;
        UiDrawing.measure11((GuiGraphicsExtractor)obj2, "basefinder.here", obj24, str, 1020.0F, 244.0F, 12.0F, obj23);
        ((GuiGraphicsExtractor)obj2).pose().popMatrix();
        if (BaseFinderModule.resolveObject105(((BaseFinderScreen)obj).baseFinderModule1) != null) {
            float obj25 = calcScalar31(obj, 0.3F);
            Object obj26 = state112;
            float f52 = f17 * obj25;
            ((GuiShapeRenderer)obj26).draw41(f52);
            boolean flag4 = ThemeManager.INSTANCE.animations();
            float f54;
            if (flag4) {
                float obj27 = ((BaseFinderScreen)obj).ratio359;
                float f53 = ((BaseFinderScreen)obj).entries32.size();
                f54 = UiDrawing.approach(obj27, f53, f, 12.0F);
            } else {
                f54 = ((BaseFinderScreen)obj).entries32.size();
            }

            ((BaseFinderScreen)obj).ratio359 = f54;
            float f55 = ((BaseFinderScreen)obj).ratio359;
            float f56 = ((BaseFinderScreen)obj).entries32.size();
            float f57 = Math.abs(f55 - f56);
            int i9 = f57 != 0.5F ? (!Float.isNaN(f57) && !Float.isNaN(0.5F) ? Float.compare(f57, 0.5F) : 1) : 0;
            if (i9 < 0) {
                float obj28 = ((BaseFinderScreen)obj).entries32.size();
                ((BaseFinderScreen)obj).ratio359 = obj28;
            }

            FontRenderer.Face obj29 = UiDrawing.face15;
            int i10 = Math.round(((BaseFinderScreen)obj).ratio359);
            String str2 = ("Найдено: " + i10);
            float f58 = (1.0F - obj25) * 10.0F;
            float f59 = 244.0F + f58;
            int i11 = MenuTheme.sub();
            UiDrawing.measure10((GuiGraphicsExtractor)obj2, obj29, str2, 1528.0F, f59, 12.0F, i11);
        }

        ((GuiShapeRenderer)state112).draw41(f17);
    }

    public static void execStep837(Object obj, Object obj2, boolean flag) {
        boolean obj3 = flag;
        Object obj4 = ((BaseFinderScreen)obj).table25.get(obj2);
        float[] floats = (float[])obj4;
        if (floats != null) {
            floats[2] = 1.0F;
        }

        if (!obj3) {
            KeyboardHandler keyboardHandler = ((BaseFinderScreen)obj).minecraft.keyboardHandler;
            int i = BaseDataset.Base.runStep60(obj2);
            int i2 = BaseDataset.Base.runStep230(obj2);
            int i3 = BaseDataset.Base.runStep242(obj2);
            String str = (i + " " + i2 + " " + i3);
            keyboardHandler.setClipboard(str);
            int i4 = BaseDataset.Base.runStep60(obj2);
            int i5 = BaseDataset.Base.runStep230(obj2);
            int i6 = BaseDataset.Base.runStep242(obj2);
            Object nickResult = BaseDataset.Base.nickImpl(obj2);
            String str2 = ("Скопировано: " + i4 + " " + i5 + " " + i6 + " (" + nickResult + ")");
            execStep17(obj, str2);
        } else if (BaseFinderModule.check122((BaseDataset.Base)obj2)) {
            WaypointManager.INSTANCE.clearGps();
            execStep17(obj, "GPS выключен");
        } else if (BaseFinderModule.check123((BaseDataset.Base)obj2)) {
            Object nickResult2 = BaseDataset.Base.nickImpl(obj2);
            int i7 = BaseDataset.Base.runStep60(obj2);
            int i8 = BaseDataset.Base.runStep230(obj2);
            int i9 = BaseDataset.Base.runStep242(obj2);
            String str3 = ("GPS → база " + nickResult2 + " · " + i7 + " " + i8 + " " + i9);
            execStep17(obj, str3);
        } else if (BaseDataset.Base.anarchyImpl(obj2) == -1) {
            execStep17(obj, "Эта база не на анархии — GPS не ставится");
        } else {
            Object nickResult3 = BaseDataset.Base.nickImpl(obj2);
            int anarchyResult = BaseDataset.Base.anarchyImpl(obj2);
            int anarchyResult2 = BaseDataset.Base.anarchyImpl(obj2);
            String str4 = ("База " + nickResult3 + " на анархии " + anarchyResult + ": зайдите туда (/an" + anarchyResult2 + "), чтобы включить GPS");
            execStep17(obj, str4);
        }
    }

    public static void execStep17(Object obj, Object obj2) {
        ((BaseFinderScreen)obj).label211 = (String)obj2;
        long l = System.nanoTime();
        ((BaseFinderScreen)obj).stamp63 = l;
    }

    public static float calcScalar7(float f) {
        float obj = Math.min(1.0F, f);
        return Math.max(0.0F, obj);
    }

    public static void execStep137(Object obj, float f, float f2, float f3, float f4) {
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

    public static void execStep140(Object obj, Object obj2, Object obj3, float f, float f2, float f3, float f4, Object obj4, boolean flag) {
        Object obj5 = obj2;
        float f5 = f;
        float f6 = f2;
        boolean flag2 = flag;
        int anarchyResult = BaseDataset.Base.anarchyImpl(obj3);
        int i = ((BaseFinderScreen)obj).count209;
        boolean flag3;
        if (anarchyResult == i && ((BaseFinderScreen)obj).count209 != -1) {
            flag3 = true;
        } else {
            flag3 = false;
        }

        Object obj6 = state112;
        float f7 = 0.025F * f2;
        int i2 = UiDrawing.white(0.03F + f7);
        int i3 = UiDrawing.accent(0.12F);
        int i4 = UiDrawing.mix(i2, i3, f3);
        ((GuiShapeRenderer)obj6).render191((GuiGraphicsExtractor)obj2, 392.0F, f, 1122.0F, 60.0F, 12.0F, i4);
        int i5 = f4 != 0.01F ? (!Float.isNaN(f4) && !Float.isNaN(0.01F) ? Float.compare(f4, 0.01F) : -1) : 0;
        if (i5 > 0) {
            Object obj7 = state112;
            int i6 = UiDrawing.accent(0.12F * f4);
            ((GuiShapeRenderer)obj7).render191((GuiGraphicsExtractor)obj2, 392.0F, f, 1122.0F, 60.0F, 12.0F, i6);
        }

        label157: {
            int obj8 = f2 != 0.01F ? (!Float.isNaN(f2) && !Float.isNaN(0.01F) ? Float.compare(f2, 0.01F) : -1) : 0;
            if (obj8 <= 0) {
                int obj9 = f3 != 0.01F ? (!Float.isNaN(f3) && !Float.isNaN(0.01F) ? Float.compare(f3, 0.01F) : -1) : 0;
                if (obj9 <= 0) {
                    break label157;
                }
            }

            Object obj10 = state112;
            int i7 = UiDrawing.white(0.07F * f2);
            int i8 = UiDrawing.accent(0.5F);
            int i9 = UiDrawing.mix(i7, i8, f3);
            ((GuiShapeRenderer)obj10).outline((GuiGraphicsExtractor)obj2, 392.0F, f, 1122.0F, 60.0F, 12.0F, i9, 1.0F);
        }

        float obj11 = f + 30.0F;
        float f8 = 0.08F * f2;
        float f9 = 1.0F + f8;
        execStep137(obj2, 422.0F, obj11, f9, 0.0F);
        Object obj12 = state112;
        float f10 = f + 12.0F;
        float f11 = 0.03F * f2;
        int i10 = UiDrawing.white(0.05F + f11);
        int i11 = UiDrawing.accent(0.16F);
        int i12 = UiDrawing.mix(i10, i11, f3);
        ((GuiShapeRenderer)obj12).render191((GuiGraphicsExtractor)obj2, 404.0F, f10, 36.0F, 36.0F, 9.0F, i12);
        ItemStack stack = ContainerItemIcons.main((List)BaseDataset.Base.contentsImpl(obj3));
        if (flag2 && !stack.isEmpty()) {
            float obj13 = f + 18.0F;
            HudDrawing.item((GuiGraphicsExtractor)obj2, stack, 410.0F, obj13, 24.0F);
        } else if (stack.isEmpty()) {
            float obj14 = f + 30.0F;
            int i13 = MenuTheme.mute();
            int i14 = UiDrawing.accent();
            int i15 = UiDrawing.mix(i13, i14, f3);
            UiDrawing.render37((GuiGraphicsExtractor)obj2, "pin", 422.0F, obj14, 15.0F, i15);
        }

        ((GuiGraphicsExtractor)obj2).pose().popMatrix();
        Object obj15;
        if (obj4 != null) {
            obj15 = obj4;
        } else if (BaseDataset.Base.anarchyImpl(obj3) == -1) {
            obj15 = "вне анархий";
        } else {
            int anarchyResult2 = BaseDataset.Base.anarchyImpl(obj3);
            obj15 = ("/an" + anarchyResult2);
        }

        f8 = UiDrawing.width(UiDrawing.face18, (String)obj15, 12.0F) + 22.0F;
        f9 = 1500.0F - f8;
        obj12 = state112;
        f10 = f + 16.0F;
        int i16;
        if (obj4 != null) {
            i16 = UiDrawing.white(0.07F);
        } else {
            i16 = UiDrawing.white(0.035F);
        }

        i10 = UiDrawing.accent(0.25F);
        i11 = UiDrawing.mix(i16, i10, f3);
        ((GuiShapeRenderer)obj12).render191((GuiGraphicsExtractor)obj2, f9, f10, f8, 28.0F, 8.0F, i11);
        FontRenderer.Face face = UiDrawing.face18;
        float f12 = f9 + 11.0F;
        float f13 = f + 30.0F;
        int i17;
        if (obj4 != null) {
            i17 = UiDrawing.computeIndex47();
        } else {
            i17 = MenuTheme.sub();
        }

        UiDrawing.text((GuiGraphicsExtractor)obj2, face, (String)obj15, f12, f13, 12.0F, i17);
        float f14 = 862.0F;
        float f15 = f9 - 14.0F;
        Object contentsResult = BaseDataset.Base.contentsImpl(obj3);
        int i18 = 0;

        while (true) {
            int obj16 = ((List)contentsResult).size();
            if (i18 >= obj16) {
                break;
            }

            Object obj17 = ((List)contentsResult).get(i18);
            BaseDataset.Content content = (BaseDataset.Content)obj17;
            ItemStack stack2 = ContainerItemIcons.icon((String)BaseDataset.Content.nameImpl(content));
            int countResult = BaseDataset.Content.countImpl(content);
            Object obj18;
            if (countResult > 0) {
                int countResult2 = BaseDataset.Content.countImpl(content);
                obj18 = ("×" + countResult2);
            } else {
                obj18 = "";
            }

            if (stack2.isEmpty()) {
                if (((String)obj18).isEmpty()) {
                    obj18 = BaseDataset.Content.nameImpl(content);
                } else {
                    obj18 = (BaseDataset.Content.nameImpl(content) + " " + obj18);
                }
            }

            boolean empty = stack2.isEmpty();
            byte b;
            if (empty) {
                b = 0;
            } else {
                b = 22;
            }

            float obj19 = b;
            float f16 = UiDrawing.width(UiDrawing.face15, (String)obj18, 11.0F);
            float f17 = obj19 + f16 + 16.0F;
            int i19 = ((List)contentsResult).size() - i18;
            String str = ("+" + i19);
            float f18 = f14 + f17;
            int i20 = ((List)contentsResult).size() - 1;
            float f19;
            if (i18 < i20) {
                f19 = UiDrawing.width(UiDrawing.face15, str, 11.0F) + 8.0F;
            } else {
                f19 = 0.0F;
            }

            float obj20 = f15 - f19;
            int i21 = f18 != obj20 ? (!Float.isNaN(f18) && !Float.isNaN(obj20) ? Float.compare(f18, obj20) : -1) : 0;
            if (i21 > 0) {
                FontRenderer.Face obj21 = UiDrawing.face15;
                float f20 = f5 + 30.0F;
                int i22 = MenuTheme.mute();
                UiDrawing.text((GuiGraphicsExtractor)obj5, obj21, str, f14, f20, 11.0F, i22);
                break;
            }

            Object obj22 = state112;
            float f21 = f5 + 17.0F;
            float f22 = 0.015F * f6;
            int i23 = UiDrawing.white(0.04F + f22);
            ((GuiShapeRenderer)obj22).render191((GuiGraphicsExtractor)obj5, f14, f21, f17, 26.0F, 8.0F, i23);
            float f23 = f14 + 8.0F;
            if (!stack2.isEmpty()) {
                float obj23 = f6 * 1.6F;
                float f24 = i18 * 0.15F;
                float f25 = UiDrawing.smooth(calcScalar7(obj23 - f24));
                if (flag2) {
                    float obj24 = f5 + 21.0F;
                    float f26 = 1.5F * f25;
                    float f27 = obj24 - f26;
                    HudDrawing.item((GuiGraphicsExtractor)obj5, stack2, f23, f27, 18.0F);
                }

                f23 += 22.0F;
            }

            FontRenderer.Face obj25 = UiDrawing.face15;
            float f28 = f5 + 30.0F;
            int i24 = UiDrawing.computeIndex47();
            UiDrawing.text((GuiGraphicsExtractor)obj5, obj25, (String)obj18, f23, f28, 11.0F, i24);
            float f29 = f17 + 6.0F;
            f14 += f29;
            i18++;
        }

        float obj26 = 394.0F;
        String str2 = BaseDataset.worldLabel((String)BaseDataset.Base.worldImpl(obj3));
        int anarchyResult3 = BaseDataset.Base.anarchyImpl(obj3);
        String str3;
        if (anarchyResult3 == -1) {
            str3 = "—";
        } else {
            str3 = Integer.toString(BaseDataset.Base.anarchyImpl(obj3));
        }

        float obj27 = UiDrawing.width(UiDrawing.face18, str3, 10.0F) + 12.0F;
        boolean empty2 = str2.isEmpty();
        float f30;
        if (empty2) {
            f30 = 0.0F;
        } else {
            f30 = UiDrawing.width(UiDrawing.face15, str2, 10.0F) + 12.0F;
        }

        FontRenderer.Face obj28 = UiDrawing.face16;
        Object nickResult = BaseDataset.Base.nickImpl(obj3);
        float f31 = obj26 - obj27 - f30 - 12.0F;
        String str4 = UiDrawing.resolveLabel5(obj28, (String)nickResult, 13.5F, f31);
        FontRenderer.Face face2 = UiDrawing.face16;
        float f32 = 2.0F * f6;
        float f33 = 454.0F + f32;
        float f34 = f5 + 21.0F;
        int i25 = UiDrawing.computeIndex47();
        int i26 = UiDrawing.accent();
        float f35 = 0.6F * f3;
        int i27 = UiDrawing.mix(i25, i26, f35);
        float f36 = UiDrawing.text((GuiGraphicsExtractor)obj5, face2, str4, f33, f34, 13.5F, i27);
        float f37 = 2.0F * f6;
        float f38 = 454.0F + f37 + f36 + 8.0F;
        Object obj29 = state112;
        float f39 = f5 + 13.0F;
        int i28;
        if (flag3) {
            i28 = UiDrawing.accent(0.22F);
        } else {
            i28 = UiDrawing.white(0.06F);
        }

        ((GuiShapeRenderer)obj29).render191((GuiGraphicsExtractor)obj5, f38, f39, obj27, 16.0F, 5.0F, i28);
        FontRenderer.Face face3 = UiDrawing.face18;
        float f40 = f38 + 6.0F;
        float f41 = f5 + 21.0F;
        int i29;
        if (flag3) {
            i29 = UiDrawing.computeIndex47();
        } else {
            i29 = MenuTheme.sub();
        }

        UiDrawing.text((GuiGraphicsExtractor)obj5, face3, str3, f40, f41, 10.0F, i29);
        if (!str2.isEmpty()) {
            float obj30 = obj27 + 4.0F;
            float f42 = f38 + obj30;
            Object obj31 = state112;
            float f43 = f5 + 13.0F;
            int i30 = UiDrawing.white(0.06F);
            ((GuiShapeRenderer)obj31).render191((GuiGraphicsExtractor)obj5, f42, f43, f30, 16.0F, 5.0F, i30);
            FontRenderer.Face face4 = UiDrawing.face15;
            float f44 = f42 + 6.0F;
            float f45 = f5 + 21.0F;
            int i31 = MenuTheme.sub();
            UiDrawing.text((GuiGraphicsExtractor)obj5, face4, str2, f44, f45, 10.0F, i31);
        }

        int obj32 = BaseDataset.Base.runStep60(obj3);
        int i32 = BaseDataset.Base.runStep230(obj3);
        int i33 = BaseDataset.Base.runStep242(obj3);
        String str5 = (obj32 + "  " + i32 + "  " + i33);
        FontRenderer.Face face5 = UiDrawing.face18;
        float f46 = 2.0F * f6;
        float f47 = 454.0F + f46;
        float f48 = f5 + 41.0F;
        int i34 = MenuTheme.sub();
        float f49 = UiDrawing.text((GuiGraphicsExtractor)obj5, face5, str5, f47, f48, 10.5F, i34);
        Object othersResult = BaseDataset.Base.othersImpl(obj3);
        if (!((List)othersResult).isEmpty()) {
            String obj33 = String.join(", ", (Iterable<? extends CharSequence>)othersResult);
            String str6 = ("· " + obj33);
            FontRenderer.Face face6 = UiDrawing.face14;
            FontRenderer.Face face7 = UiDrawing.face14;
            float f50 = obj26 - f49 - 8.0F;
            String str7 = UiDrawing.resolveLabel5(face7, str6, 11.0F, f50);
            float f51 = 2.0F * f6;
            float f52 = 454.0F + f51 + f49 + 8.0F;
            float f53 = f5 + 41.0F;
            int i35 = MenuTheme.mute();
            UiDrawing.text((GuiGraphicsExtractor)obj5, face6, str7, f52, f53, 11.0F, i35);
        }
    }

    public static void execStep144(Object obj, Object obj2, float f, float f2, float f3, float f4) {
        ((GuiShapeRenderer)state112).render184((GuiGraphicsExtractor)obj2, f, f2, f3, f4);
        ScreenRectangle screenRectangle = ((GuiShapeRenderer)state112).resolveScreenRectangle2();
        ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
        ((GuiGraphicsExtractor)obj2).pose().identity();
        int i = screenRectangle.left();
        int i2 = screenRectangle.top();
        int i3 = screenRectangle.right();
        int i4 = screenRectangle.bottom();
        ((GuiGraphicsExtractor)obj2).enableScissor(i, i2, i3, i4);
        ((GuiGraphicsExtractor)obj2).pose().popMatrix();
    }

    public static float calcScalar25(Object obj, Object obj2, Object obj3, Object obj4, float f, float f2, float f3, int i, float f4) {
        Object obj5 = obj2;
        Object obj6 = obj3;
        Object obj7 = obj4;
        float f5 = f2;
        float f6 = f3;
        int i2 = i;
        float f7 = ((BaseFinderScreen)obj).ratio340 - f4;
        float f8 = ((String)obj4).length() * 0.014F + 0.32F;
        int i3 = f7 != f8 ? (!Float.isNaN(f7) && !Float.isNaN(f8) ? Float.compare(f7, f8) : -1) : 0;
        if (i3 >= 0) {
            return UiDrawing.text((GuiGraphicsExtractor)obj2, (FontRenderer.Face)obj3, (String)obj4, f, f2, f3, i);
        }

        float obj8 = ((GuiShapeRenderer)state112).opacity();
        float f9 = f;
        int i4 = 0;

        while (true) {
            int obj9 = ((String)obj7).length();
            if (i4 >= obj9) {
                ((GuiShapeRenderer)state112).draw41(obj8);
                return f9 - f;
            }

            String obj10 = String.valueOf(((String)obj7).charAt(i4));
            float f10 = i4 * 0.014F;
            float f11 = calcScalar7((f7 - f10) / 0.32F);
            float f12 = 1.0F - f11;
            float f13 = 1.0F - f11;
            float f14 = f12 * f13;
            float f15 = 1.0F - f11;
            float f16 = f14 * f15;
            float f17 = 1.0F - f16;
            int i5 = f17 != 0.01F ? (!Float.isNaN(f17) && !Float.isNaN(0.01F) ? Float.compare(f17, 0.01F) : -1) : 0;
            if (i5 > 0) {
                Object obj11 = state112;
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

    public static void execStep538(Object obj, Object obj2, float f, float f2) {
        int obj3 = f != 662.0F ? (!Float.isNaN(f) && !Float.isNaN(662.0F) ? Float.compare(f, 662.0F) : 1) : 0;
        if (obj3 > 0) {
            float obj4;
            float f3;
            float f8;
            label33: {
                obj4 = 1522.0F;
                f3 = ((BaseFinderScreen)obj).ratio358;
                float f4 = ((BaseFinderScreen)obj).ratio343;
                float f5 = ((BaseFinderScreen)obj).ratio344;
                if (!UiDrawing.check20(f4, f5, 392.0F, 280.0F, 1142.0F, 662.0F)) {
                    float obj5 = ((BaseFinderScreen)obj).ratio356;
                    float f6 = ((BaseFinderScreen)obj).ratio355;
                    float f7 = Math.abs(obj5 - f6);
                    int i = f7 != 1.0F ? (!Float.isNaN(f7) && !Float.isNaN(1.0F) ? Float.compare(f7, 1.0F) : -1) : 0;
                    if (i <= 0) {
                        f8 = 0.0F;
                        break label33;
                    }
                }

                f8 = 1.0F;
            }

            float obj6 = UiDrawing.approach(f3, f8, f2, 10.0F);
            ((BaseFinderScreen)obj).ratio358 = obj6;
            float f9 = 438244.0F / f;
            float f10 = Math.max(28.0F, f9);
            float f11 = 662.0F - f10;
            float f12 = ((BaseFinderScreen)obj).ratio355;
            float f13 = f - 662.0F;
            float f14 = Math.max(1.0F, f13);
            float f15 = f12 / f14;
            float f16 = f11 * f15;
            float f17 = 280.0F + f16;
            float f18 = ((BaseFinderScreen)obj).ratio358;
            float f19 = 2.0F * f18;
            float f20 = 3.0F + f19;
            Object obj7 = state112;
            float f21 = (5.0F - f20) / 2.0F;
            float f22 = obj4 + f21;
            float f23 = f20 / 2.0F;
            float f24 = ((BaseFinderScreen)obj).ratio358;
            float f25 = 0.02F * f24;
            int i2 = UiDrawing.white(0.03F + f25);
            ((GuiShapeRenderer)obj7).render191((GuiGraphicsExtractor)obj2, f22, 280.0F, f20, 662.0F, f23, i2);
            Object obj8 = state112;
            float f26 = (5.0F - f20) / 2.0F;
            float f27 = obj4 + f26;
            float f28 = f20 / 2.0F;
            float f29 = ((BaseFinderScreen)obj).ratio358;
            float f30 = 0.14F * f29;
            int i3 = UiDrawing.white(0.12F + f30);
            ((GuiShapeRenderer)obj8).render191((GuiGraphicsExtractor)obj2, f27, f17, f20, f10, f28, i3);
        }
    }

    public static void execStep665(
        Object obj, Object obj2, Object obj3, Object obj4, float f, float f2, float f3, float f4, float f5, float f6, float f7, long l
    ) {
        float obj5 = 226.0F + f6;
        Object obj6 = state112;
        float f8 = 0.02F * f4;
        float f9 = 0.04F + f8;
        float f10 = 0.02F * f3;
        int i = UiDrawing.white(f9 + f10);
        ((GuiShapeRenderer)obj6).render191((GuiGraphicsExtractor)obj2, f, obj5, f2, 36.0F, 10.0F, i);
        int i2 = f3 != 0.01F ? (!Float.isNaN(f3) && !Float.isNaN(0.01F) ? Float.compare(f3, 0.01F) : -1) : 0;
        if (i2 > 0) {
            Object obj7 = state112;
            int i3 = UiDrawing.accent(0.45F * f3);
            ((GuiShapeRenderer)obj7).outline((GuiGraphicsExtractor)obj2, f, obj5, f2, 36.0F, 10.0F, i3, 1.0F);
        }

        float obj8 = f + 19.0F;
        float f11 = obj5 + 18.0F;
        float f12 = 14.0F + f3;
        int i4 = MenuTheme.mute();
        int i5 = UiDrawing.accent();
        int i6 = UiDrawing.mix(i4, i5, f3);
        UiDrawing.render37((GuiGraphicsExtractor)obj2, (String)obj4, obj8, f11, f12, i6);
        float f13 = f + 34.0F;
        float f14 = obj5 + 18.0F;
        float f15 = f2 - 34.0F - 34.0F;
        int i7 = UiDrawing.computeIndex47();
        int i8 = MenuTheme.mute();
        ((InlineTextField)obj3).draw((GuiGraphicsExtractor)obj2, f13, f14, f15, 13.0F, i7, i8, f7, l);
        int i9 = f5 != 0.01F ? (!Float.isNaN(f5) && !Float.isNaN(0.01F) ? Float.compare(f5, 0.01F) : -1) : 0;
        if (i9 > 0) {
            float obj9 = ((BaseFinderScreen)obj).ratio343;
            float f16 = ((BaseFinderScreen)obj).ratio344;
            float f17 = f + f2 - 34.0F;
            boolean flag = UiDrawing.check20(obj9, f16, f17, 226.0F, 34.0F, 36.0F);
            float f18 = f + f2 - 17.0F;
            float f19 = obj5 + 18.0F;
            float f20 = calcScalar114(f5);
            execStep137(obj2, f18, f19, f20, 0.0F);
            float f21 = f + f2 - 17.0F;
            float f22 = obj5 + 18.0F;
            int i10;
            if (flag) {
                i10 = UiDrawing.computeIndex47();
            } else {
                i10 = MenuTheme.mute();
            }

            UiDrawing.render37((GuiGraphicsExtractor)obj2, "x", f21, f22, 12.0F, i10);
            ((GuiGraphicsExtractor)obj2).pose().popMatrix();
        }
    }

    public static void execStep703(Object obj, Object obj2) {
        ((GuiGraphicsExtractor)obj2).disableScissor();
        ((GuiShapeRenderer)state112).draw37();
    }

    public static void execStep755(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, float f, float f2) {
        float obj6 = UiDrawing.smooth(f);
        float f3 = ((GuiShapeRenderer)state112).opacity();
        float f4 = (1.0F - obj6) * 10.0F;
        float f5 = 480.0F + f4;
        Object obj7 = state112;
        float f6 = f3 * obj6;
        ((GuiShapeRenderer)obj7).draw41(f6);
        ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
        float f7 = f5 - 30.0F;
        matrix3x2fStack.translate(953.0F, f7);
        int i = f2 != 0.0F ? (!Float.isNaN(f2) && !Float.isNaN(0.0F) ? Float.compare(f2, 0.0F) : -1) : 0;
        if (i != 0) {
            ((GuiGraphicsExtractor)obj2).pose().rotate(f2);
        }

        float obj8 = calcScalar114(f);
        float f8 = 4.0F * obj8;
        float f9 = 24.0F + f8;
        int i2 = UiDrawing.white(0.14F);
        UiDrawing.render37((GuiGraphicsExtractor)obj2, (String)obj3, 0.0F, 0.0F, f9, i2);
        ((GuiGraphicsExtractor)obj2).pose().popMatrix();
        FontRenderer.Face face = UiDrawing.face15;
        float f10 = f5 + 6.0F;
        int i3 = MenuTheme.sub();
        UiDrawing.measure8((GuiGraphicsExtractor)obj2, face, (String)obj4, 953.0F, f10, 13.0F, i3);
        FontRenderer.Face face2 = UiDrawing.face14;
        String str = UiDrawing.resolveLabel5(UiDrawing.face14, (String)obj5, 11.5F, 1042.0F);
        float f11 = f5 + 26.0F;
        int i4 = MenuTheme.mute();
        UiDrawing.measure8((GuiGraphicsExtractor)obj2, face2, str, 953.0F, f11, 11.5F, i4);
        ((GuiShapeRenderer)state112).draw41(f3);
    }

    public static float calcScalar114(float f) {
        float obj = 2.2F;
        float f2 = calcScalar7(f) - 1.0F;
        float f3 = obj * f2 * f2 * f2;
        float f4 = 1.0F + f3;
        float f5 = 1.2F * f2 * f2;
        return f4 + f5;
    }

    public static Runnable makeReturn197(BaseFinderScreen baseFinderScreen) {
        return () -> { BaseFinderScreen.writeValue273(baseFinderScreen); };
    }

    public static Runnable makeReturn198(BaseFinderScreen baseFinderScreen) {
        return () -> { BaseFinderScreen.writeValue273(baseFinderScreen); };
    }

    public static Function<BaseDataset.Base, float[]> makeReturn199(boolean flag) {
        return (_p0) -> BaseFinderScreen.readValue433(flag, (BaseDataset.Base)_p0);
    }

    public static IntConsumer makeReturn200(StringBuilder sb) {
        return (_p0) -> { sb.appendCodePoint(_p0); };
    }

    public static void writeValue273(BaseFinderScreen baseFinderScreen) {
        baseFinderScreen.process42();
    }

    public static float[] readValue433(boolean flag, BaseDataset.Base base) {
        return lmb_list_0(flag, base);
    }

    public static boolean readINSTANCE8(int i) {
        return lmb_digits_0(i);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        state112 = instance;
    }

}
