package ru.veylance.client.gui;
import ru.veylance.client.module.player.AutoBrewModule;
import ru.veylance.client.util.BrewingRecipeChain;
import ru.veylance.client.util.VanillaWidgetSkin;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ItemLike;
import org.joml.Matrix3x2fStack;
import ru.veylance.client.util.Exceptions;

public final class AutoBrewScreen extends Screen {
    private static final Object state43;
    private static final Object state44;
    private static final Object state45;
    private static final Object state46;
    private static final Object state47;
    private static final Object state48;
    private static final Object state49;
    private static final float ratio73 = 960.0F;
    private static final float ratio74 = 540.0F;
    private static final float ratio75 = 2.0F;
    private static final int count30 = 176;
    private static final int count31 = 229;
    private static final int count32 = 18;
    private static final int count33 = 7;
    private static final int count34 = 8;
    private static final int count35 = 17;
    private static final int count36 = 14;
    private static final int count37 = 36;
    private static final int count38 = 46;
    private static final int count39 = 78;
    private static final int count40 = 26;
    private static final int count41 = 38;
    private static final int count42 = 111;
    private static final int count43 = 121;
    private static final int count44 = 4;
    private static final int count45 = 202;
    private static final int count46 = 20;
    private static final int count47 = 80;
    private static final int count48 = -12566464;
    private static final int count49 = -9737365;
    private static final int count50 = -5636096;
    private final AutoBrewModule autoBrewModule1;
    private final Screen screen3;
    private final float[] ratioArray7 = new float[36];
    private float ratio76;
    private float ratio77;
    private float ratio78;
    private float ratio79 = -1.0F;
    private float ratio80 = -1.0F;
    private int count51;
    private int count52;
    private String label94 = "";
    private boolean enabled27;
    private int count53;
    private long stamp9;

    public AutoBrewScreen(AutoBrewModule autoBrewModule, Screen screen) {
        super(Component.literal("AutoBrew"));
        this.autoBrewModule1 = autoBrewModule;
        this.screen3 = screen;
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
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        extractRenderStateImpl(this, graphics, i, i2, f);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent var1_arg, boolean flag) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = instance;
        if (!((AutoBrewScreen)instance).enabled27) {
            float obj3 = ((AutoBrewScreen)instance).ratio76;
            int i = obj3 != 0.5F ? (!Float.isNaN(obj3) && !Float.isNaN(0.5F) ? Float.compare(obj3, 0.5F) : 1) : 0;
            if (i >= 0) {
                int width = ((AutoBrewScreen)instance).width;
                int height = ((AutoBrewScreen)instance).height;
                MenuTheme.Layout layout2 = MenuTheme.layout(width, height);
                double d = ((MouseButtonEvent)obj).x();
                float f = layout2.x(d);
                float f2 = calcScalar56();
                float f3 = (f - f2) / 2.0F;
                ((AutoBrewScreen)instance).ratio79 = f3;
                double d2 = ((MouseButtonEvent)obj).y();
                float f4 = layout2.y(d2);
                float f5 = calcScalar70();
                float f6 = (f4 - f5) / 2.0F;
                ((AutoBrewScreen)instance).ratio80 = f6;
                int i2 = ((MouseButtonEvent)obj).button();
                boolean flag2 = i2 == 1;
                if (!evalCheck197(instance, 0, 0, 176, 229)) {
                    onCloseImpl(instance);
                    return true;
                }

                for (int i3 = 0; i3 < 2; i3++) {
                    if (flag2) {
                        int obj4 = calcNum26(obj2, i3);
                        int i4 = calcNum101(obj2, i3);
                        if (evalCheck197(obj2, obj4, 17, i4, 14)) {
                            if (i3 == 1 && ((List)AutoBrewModule.laidImpl(((AutoBrewScreen)obj2).autoBrewModule1, 0)).isEmpty()) {
                                return true;
                            }

                            if (((AutoBrewScreen)obj2).count53 != i3) {
                                ((AutoBrewScreen)obj2).count53 = i3;
                                execStep648(obj2);
                            }

                            return true;
                        }
                    }
                }

                AutoBrewModule obj5 = ((AutoBrewScreen)obj2).autoBrewModule1;
                int i5 = ((AutoBrewScreen)obj2).count53;
                Object chainResult = AutoBrewModule.chainImpl(obj5, i5);
                AutoBrewModule autoBrewModule = ((AutoBrewScreen)obj2).autoBrewModule1;
                int i6 = ((AutoBrewScreen)obj2).count53;
                Object laidResult = AutoBrewModule.laidImpl(autoBrewModule, i6);
                int i7 = 0;

                while (true) {
                    int obj6 = ((List)laidResult).size();
                    if (i7 >= obj6) {
                        if (flag2) {
                            int obj8 = calcNum72();
                            if (evalCheck197(obj2, obj8, 202, 80, 20)) {
                                execStep648(obj2);
                                onCloseImpl(obj2);
                                return true;
                            }
                        }

                        if (flag2 && !((List)laidResult).isEmpty()) {
                            int obj9 = calcNum170();
                            if (evalCheck197(obj2, obj9, 202, 80, 20)) {
                                AutoBrewModule obj10 = ((AutoBrewScreen)obj2).autoBrewModule1;
                                int i9 = ((AutoBrewScreen)obj2).count53;
                                List list = List.of();
                                AutoBrewModule.setLaidImpl(obj10, i9, list);
                                if (((AutoBrewScreen)obj2).count53 == 1 || ((List)AutoBrewModule.laidImpl(((AutoBrewScreen)obj2).autoBrewModule1, 0)).isEmpty()) {
                                    ((AutoBrewScreen)obj2).count53 = 0;
                                }

                                ((AutoBrewScreen)obj2).ratio77 = 1.0F;
                                execStep648(obj2);
                                return true;
                            }
                        }

                        LocalPlayer player = ((AutoBrewScreen)obj2).minecraft.player;
                        if (flag2 && player != null) {
                            for (int i10 = 0; i10 < 36; i10++) {
                                ItemStack item = player.getInventory().getItem(i10);
                                if (!item.isEmpty()) {
                                    int obj11 = calcNum46(i10);
                                    int i11 = calcNum50(i10);
                                    if (evalCheck197(obj2, obj11, i11, 18, 18)) {
                                        if (!BrewingRecipeChain.isReagent(item.getItem())) {
                                            execStep208(obj2, i10, "Это не ингредиент");
                                            return true;
                                        }

                                        Item item2 = item.getItem();
                                        execStep14(obj2, i10, item2);
                                        return true;
                                    }
                                }
                            }
                        }

                        return true;
                    }

                    boolean obj7 = BrewingRecipeChain.runStep291(chainResult);
                    int i8 = calcNum42(obj2, i7, obj7);
                    if (evalCheck197(obj2, i8, 46, 18, 18)) {
                        execStep866(obj2, i7);
                        return true;
                    }

                    i7++;
                }
            }
        }

        return true;
        }

    @Override
    public boolean keyPressed(KeyEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (((KeyEvent)obj).key() == 41) {
            onCloseImpl(instance);
            return true;
        } else {
            return ((AutoBrewScreen)instance).evalCheck433((KeyEvent)obj);
        }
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

    public static void extractRenderStateImpl(Object instance, Object obj, int i, int i2, float f) {
        Object obj2 = instance;
        Object obj3 = obj;
        long l = System.nanoTime();
        int i3 = Long.compare(((AutoBrewScreen)instance).stamp9, 0L);
        float f2;
        if (i3 == 0) {
            f2 = 0.016F;
        } else {
            long obj4 = ((AutoBrewScreen)instance).stamp9;
            float f3 = (float)(l - obj4) / 1.0E9F;
            f2 = Math.min(0.1F, f3);
        }

        ((AutoBrewScreen)instance).stamp9 = l;
        float f4 = ((AutoBrewScreen)instance).ratio76;
        boolean flag = ((AutoBrewScreen)instance).enabled27;
        float f5;
        if (flag) {
            f5 = -f2 / 0.16F;
        } else {
            f5 = f2 / 0.3F;
        }

        float obj5 = f4 + f5;
        float f6 = Math.min(1.0F, obj5);
        float f7 = Math.max(0.0F, f6);
        ((AutoBrewScreen)instance).ratio76 = f7;
        if (((AutoBrewScreen)instance).enabled27) {
            float obj6 = ((AutoBrewScreen)instance).ratio76;
            int i4 = obj6 != 0.0F ? (!Float.isNaN(obj6) && !Float.isNaN(0.0F) ? Float.compare(obj6, 0.0F) : -1) : 0;
            if (i4 == 0) {
                Gui gui = ((AutoBrewScreen)instance).minecraft.gui;
                Screen screen = ((AutoBrewScreen)instance).screen3;
                gui.setScreen(screen);
                return;
            }
        }

        float obj7 = MenuTheme.smooth(((AutoBrewScreen)instance).ratio76);
        int i5 = ((GuiGraphicsExtractor)obj).guiWidth();
        int i6 = ((GuiGraphicsExtractor)obj).guiHeight();
        float f8 = 0.4F * obj7;
        int i7 = MenuTheme.computeIndex11(329482, f8);
        float f9 = 0.6F * obj7;
        int i8 = MenuTheme.computeIndex11(329482, f9);
        ((GuiGraphicsExtractor)obj).fillGradient(0, 0, i5, i6, i7, i8);
        int i9 = ((GuiGraphicsExtractor)obj).guiWidth();
        int i10 = ((GuiGraphicsExtractor)obj).guiHeight();
        MenuTheme.Layout layout2 = MenuTheme.layout(i9, i10);
        ((AutoBrewScreen)instance).count51 = i;
        ((AutoBrewScreen)instance).count52 = i2;
        double d = i;
        float f10 = layout2.x(d);
        float f11 = calcScalar56();
        float f12 = (f10 - f11) / 2.0F;
        ((AutoBrewScreen)instance).ratio79 = f12;
        double d2 = i2;
        float f13 = layout2.y(d2);
        float f14 = calcScalar70();
        float f15 = (f13 - f14) / 2.0F;
        ((AutoBrewScreen)instance).ratio80 = f15;
        float f16 = ((AutoBrewScreen)instance).ratio77;
        float f17 = f2 * 4.0F;
        float f18 = f16 - f17;
        float f19 = Math.max(0.0F, f18);
        ((AutoBrewScreen)instance).ratio77 = f19;
        float f20 = ((AutoBrewScreen)instance).ratio78;
        float f21 = f2 / 2.5F;
        float f22 = f20 - f21;
        float f23 = Math.max(0.0F, f22);
        ((AutoBrewScreen)instance).ratio78 = f23;
        int i11 = 0;

        while (true) {
            int length = Array.getLength(((AutoBrewScreen)obj2).ratioArray7);
            if (i11 >= length) {
                MenuTheme.begin((GuiGraphicsExtractor)obj, layout2);
                ((GuiGraphicsExtractor)obj).pose().pushMatrix();
                float f28 = 0.05F * obj7;
                float f29 = 0.95F + f28;
                ((GuiGraphicsExtractor)obj).pose().translate(960.0F, 540.0F);
                ((GuiGraphicsExtractor)obj).pose().scale(f29, f29);
                Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj).pose();
                float f30 = -960.0F;
                float f31 = -540.0F;
                float f32 = (1.0F - obj7) * 20.0F;
                float f33 = f31 + f32;
                matrix3x2fStack.translate(f30, f33);
                Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)obj).pose();
                float f34 = calcScalar56();
                float f35 = calcScalar70();
                matrix3x2fStack2.translate(f34, f35);
                ((GuiGraphicsExtractor)obj).pose().scale(2.0F, 2.0F);
                VanillaWidgetSkin.suppressed = true;

                try {
                    execStep684(obj2, obj3);
                } catch (Throwable failure) {
                    VanillaWidgetSkin.suppressed = false;
                    throw Exceptions.rethrow(failure);
                }

                VanillaWidgetSkin.suppressed = false;
                ((GuiGraphicsExtractor)obj).pose().popMatrix();
                MenuTheme.end((GuiGraphicsExtractor)obj);
                return;
            }

            float[] obj8 = ((AutoBrewScreen)obj2).ratioArray7;
            float f24 = ((AutoBrewScreen)obj2).ratioArray7[i11];
            float f25 = f2 * 4.0F;
            float f26 = f24 - f25;
            float f27 = Math.max(0.0F, f26);
            obj8[i11] = f27;
            i11++;
        }

    }

    public boolean evalCheck433(KeyEvent keyEvent) {
        return super.keyPressed(keyEvent);
    }

    public static void onCloseImpl(Object instance) {
        ((AutoBrewScreen)instance).enabled27 = true;
    }

    public static void execStep14(Object obj, int i, Object obj2) {
        AutoBrewModule obj3 = ((AutoBrewScreen)obj).autoBrewModule1;
        int i2 = ((AutoBrewScreen)obj).count53;
        Object laidResult = AutoBrewModule.laidImpl(obj3, i2);
        ArrayList list = new ArrayList((Collection)laidResult);
        AutoBrewModule autoBrewModule = ((AutoBrewScreen)obj).autoBrewModule1;
        int i3 = ((AutoBrewScreen)obj).count53;
        Object chainResult = AutoBrewModule.chainImpl(autoBrewModule, i3);
        if (BrewingRecipeChain.stepCountImpl(chainResult) >= 8) {
            execStep208(obj, i, "Не больше 8 шагов");
        } else {
            list.add(obj2);
            BrewingRecipeChain brewingRecipeChain = BrewingRecipeChain.build(list);
            int i4 = BrewingRecipeChain.runStep349(brewingRecipeChain);
            int i5 = BrewingRecipeChain.runStep349(chainResult);
            if (i4 > i5) {
                int obj4 = BrewingRecipeChain.runStep349(brewingRecipeChain);
                int i6 = list.size();
                if (obj4 == i6) {
                    AutoBrewModule obj5 = ((AutoBrewScreen)obj).autoBrewModule1;
                    int i7 = ((AutoBrewScreen)obj).count53;
                    AutoBrewModule.setLaidImpl(obj5, i7, list);
                    ((AutoBrewScreen)obj).ratio77 = 1.0F;
                    execStep648(obj);
                    return;
                }
            }

            execStep208(obj, i, "Не сварится с этим зельем");
        }
    }

    public static int calcNum26(Object obj, int i) {
        int obj2;
        if (i == 0) {
            obj2 = 7;
        } else {
            int obj3 = calcNum101(obj, 0);
            obj2 = 7 + obj3 + 2;
        }

        return obj2;
    }

    public static void execStep208(Object obj, int i, Object obj2) {
        float[] obj3 = ((AutoBrewScreen)obj).ratioArray7;
        obj3[i] = 1.0F;
        ((AutoBrewScreen)obj).label94 = (String)obj2;
        ((AutoBrewScreen)obj).ratio78 = 1.0F;
    }

    public static int calcNum42(Object obj, int i, boolean flag) {
        boolean obj2 = flag;
        byte b;
        if (obj2) {
            b = 1;
        } else {
            b = 0;
        }

        int obj3 = (i + b) * 18;
        return 7 + obj3;
    }

    public static int calcNum46(int i) {
        int obj = i % 9 * 18;
        return 7 + obj;
    }

    public static int calcNum50(int i) {
        int obj;
        if (i < 9) {
            obj = 3;
        } else {
            obj = i / 9 - 1;
        }

        int obj2 = obj * 18;
        int i2 = 121 + obj2;
        byte b;
        if (i < 9) {
            b = 4;
        } else {
            b = 0;
        }

        return i2 + b;
    }

    public static float calcScalar56() {
        return 784.0F;
    }

    public static int calcNum72() {
        return 89;
    }

    public static boolean evalCheck197(Object obj, int i, int i2, int i3, int i4) {
        float obj2 = ((AutoBrewScreen)obj).ratio79;
        float f = i;
        int i5 = obj2 != f ? (!Float.isNaN(obj2) && !Float.isNaN(f) ? Float.compare(obj2, f) : -1) : 0;
        if (i5 < 0) {
            return false;
        }

        float obj3 = ((AutoBrewScreen)obj).ratio80;
        float f2 = i2;
        int i6 = obj3 != f2 ? (!Float.isNaN(obj3) && !Float.isNaN(f2) ? Float.compare(obj3, f2) : -1) : 0;
        if (i6 < 0) {
            return false;
        }

        float obj4 = ((AutoBrewScreen)obj).ratio79;
        float f3 = i + i3;
        int i7 = obj4 != f3 ? (!Float.isNaN(obj4) && !Float.isNaN(f3) ? Float.compare(obj4, f3) : 1) : 0;
        if (i7 >= 0) {
            return false;
        }

        float obj5 = ((AutoBrewScreen)obj).ratio80;
        float f4 = i2 + i4;
        int i8 = obj5 != f4 ? (!Float.isNaN(obj5) && !Float.isNaN(f4) ? Float.compare(obj5, f4) : 1) : 0;
        return i8 < 0;
    }

    public static float calcScalar70() {
        return 311.0F;
    }

    public static int calcNum101(Object obj, int i) {
        Font font = ((AutoBrewScreen)obj).font;
        Object obj2 = resolveObject599(obj, i);
        return font.width((String)obj2) + 12;
    }

    public static void execStep648(Object obj) {
    }

    public static void execStep684(Object obj, Object obj2) {
        execStep201(obj2);
        Font font = ((AutoBrewScreen)obj).font;
        ((GuiGraphicsExtractor)obj2).text(font, "Свой рецепт", 8, 6, -12566464, false);
        execStep19(obj, obj2);
        AutoBrewModule autoBrewModule = ((AutoBrewScreen)obj).autoBrewModule1;
        int i = ((AutoBrewScreen)obj).count53;
        Object obj3 = AutoBrewModule.chainImpl(autoBrewModule, i);
        AutoBrewModule autoBrewModule2 = ((AutoBrewScreen)obj).autoBrewModule1;
        int i2 = ((AutoBrewScreen)obj).count53;
        Object obj4 = AutoBrewModule.laidImpl(autoBrewModule2, i2);
        boolean flag;
        if (BrewingRecipeChain.readyImpl(AutoBrewModule.chainImpl(((AutoBrewScreen)obj).autoBrewModule1, 0))
            && BrewingRecipeChain.readyImpl(AutoBrewModule.chainImpl(((AutoBrewScreen)obj).autoBrewModule1, 1))) {
            flag = true;
        } else {
            flag = false;
        }

        font = ((AutoBrewScreen)obj).font;
        ((GuiGraphicsExtractor)obj2).text(font, "Порядок варки", 8, 36, -12566464, false);
        String str;
        if (flag) {
            str = "стойки поровну";
        } else if (((List)obj4).isEmpty()) {
            str = "";
        } else {
            str = "клик — убрать";
        }

        Font font3 = ((AutoBrewScreen)obj).font;
        int i3 = ((AutoBrewScreen)obj).font.width(str);
        i2 = 168 - i3;
        ((GuiGraphicsExtractor)obj2).text(font3, str, i2, 36, -9737365, false);
        execStep725(obj, obj2, obj3, obj4);
        execStep285(obj, obj2, obj3);
        float f = ((AutoBrewScreen)obj).ratio78;
        int i4 = f != 0.0F ? (!Float.isNaN(f) && !Float.isNaN(0.0F) ? Float.compare(f, 0.0F) : -1) : 0;
        if (i4 > 0) {
            Font font4 = ((AutoBrewScreen)obj).font;
            ((GuiGraphicsExtractor)obj2).text(font4, "Инвентарь", 8, 111, -12566464, false);
            Font font5 = ((AutoBrewScreen)obj).font;
            String str2 = ((AutoBrewScreen)obj).label94;
            int i5 = ((AutoBrewScreen)obj).font.width("Инвентарь");
            int i6 = 160 - i5 - 6;
            String str3 = font5.plainSubstrByWidth(str2, i6);
            Font font6 = ((AutoBrewScreen)obj).font;
            int i7 = ((AutoBrewScreen)obj).font.width(str3);
            int i8 = 168 - i7;
            ((GuiGraphicsExtractor)obj2).text(font6, str3, i8, 111, -5636096, false);
        } else {
            Font font7 = ((AutoBrewScreen)obj).font;
            ((GuiGraphicsExtractor)obj2).text(font7, "Инвентарь", 8, 111, -12566464, false);
            Font font8 = ((AutoBrewScreen)obj).font;
            int i9 = ((AutoBrewScreen)obj).font.width("клик — добавить");
            int i10 = 168 - i9;
            ((GuiGraphicsExtractor)obj2).text(font8, "клик — добавить", i10, 111, -9737365, false);
        }

        execStep488(obj, obj2);
        execStep477(obj, obj2, obj4);
    }

    public static void execStep866(Object obj, int i) {
        AutoBrewModule obj2 = ((AutoBrewScreen)obj).autoBrewModule1;
        int i2 = ((AutoBrewScreen)obj).count53;
        Object laidResult = AutoBrewModule.laidImpl(obj2, i2);
        ArrayList list = new ArrayList((Collection)laidResult);
        if (i >= 0) {
            int obj3 = list.size();
            if (i < obj3) {
                list.remove(i);
                BrewingRecipeChain brewingRecipeChain = BrewingRecipeChain.build(list);
                AutoBrewModule autoBrewModule = ((AutoBrewScreen)obj).autoBrewModule1;
                int i3 = ((AutoBrewScreen)obj).count53;
                int i4 = BrewingRecipeChain.runStep349(brewingRecipeChain);
                int i5 = Math.max(0, i4);
                List list2 = list.subList(0, i5);
                ArrayList list3 = new ArrayList(list2);
                AutoBrewModule.setLaidImpl(autoBrewModule, i3, list3);
                ((AutoBrewScreen)obj).ratio77 = 1.0F;
                execStep648(obj);
                return;
            }
        }
    }

    public static int calcNum170() {
        return 7;
    }

    public static void execStep19(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        for (int i = 0; i < 2; i++) {
            int obj5 = calcNum26(obj3, i);
            int i2 = calcNum101(obj3, i);
            boolean flag;
            if (i == 1 && ((List)AutoBrewModule.laidImpl(((AutoBrewScreen)obj3).autoBrewModule1, 0)).isEmpty()) {
                flag = true;
            } else {
                flag = false;
            }

            boolean obj6;
            if (!flag && evalCheck197(obj3, obj5, 17, i2, 14)) {
                obj6 = true;
            } else {
                obj6 = false;
            }

            Object obj7 = resolveObject599(obj3, i);
            boolean flag2 = !flag;
            boolean flag3;
            if (!obj6 && ((AutoBrewScreen)obj3).count53 != i) {
                flag3 = false;
            } else {
                flag3 = true;
            }

            int obj8 = ((AutoBrewScreen)obj3).count53;
            byte b;
            if (obj8 == i) {
                b = -96;
            } else {
                b = -1;
            }

            execStep812(obj3, obj4, obj5, 17, i2, 14, obj7, flag2, flag3, b);
        }
    }

    public static void execStep201(Object obj) {
        RenderPipeline guiTextured = RenderPipelines.GUI_TEXTURED;
        Object obj2 = state43;
        ((GuiGraphicsExtractor)obj).blit(guiTextured, (Identifier)obj2, 0, 0, 0.0F, 0.0F, 4, 4, 4, 4, 256, 256);
        RenderPipeline guiTextured2 = RenderPipelines.GUI_TEXTURED;
        Object obj3 = state43;
        int i = 172;
        float f = 172.0F;
        ((GuiGraphicsExtractor)obj).blit(guiTextured2, (Identifier)obj3, i, 0, f, 0.0F, 4, 4, 4, 4, 256, 256);
        RenderPipeline guiTextured3 = RenderPipelines.GUI_TEXTURED;
        Object obj4 = state43;
        int i2 = 225;
        float f2 = 162.0F;
        ((GuiGraphicsExtractor)obj).blit(guiTextured3, (Identifier)obj4, 0, i2, 0.0F, f2, 4, 4, 4, 4, 256, 256);
        RenderPipeline guiTextured4 = RenderPipelines.GUI_TEXTURED;
        Object obj5 = state43;
        int i3 = 172;
        int i4 = 225;
        float f3 = 172.0F;
        float f4 = 162.0F;
        ((GuiGraphicsExtractor)obj).blit(guiTextured4, (Identifier)obj5, i3, i4, f3, f4, 4, 4, 4, 4, 256, 256);
        RenderPipeline guiTextured5 = RenderPipelines.GUI_TEXTURED;
        Object obj6 = state43;
        float f5 = 4.0F;
        int i5 = 8;
        int i6 = 176 - i5;
        ((GuiGraphicsExtractor)obj).blit(guiTextured5, (Identifier)obj6, 4, 0, f5, 0.0F, i6, 4, 1, 4, 256, 256);
        RenderPipeline guiTextured6 = RenderPipelines.GUI_TEXTURED;
        Object obj7 = state43;
        int i7 = 225;
        float f6 = 4.0F;
        float f7 = 162.0F;
        int i8 = 8;
        int i9 = 176 - i8;
        ((GuiGraphicsExtractor)obj).blit(guiTextured6, (Identifier)obj7, 4, i7, f6, f7, i9, 4, 1, 4, 256, 256);
        RenderPipeline guiTextured7 = RenderPipelines.GUI_TEXTURED;
        Object obj8 = state43;
        float f8 = 4.0F;
        int i10 = 8;
        int i11 = 229 - i10;
        ((GuiGraphicsExtractor)obj).blit(guiTextured7, (Identifier)obj8, 0, 4, 0.0F, f8, 4, i11, 4, 1, 256, 256);
        RenderPipeline guiTextured8 = RenderPipelines.GUI_TEXTURED;
        Object obj9 = state43;
        int i12 = 172;
        float f9 = 172.0F;
        float f10 = 4.0F;
        int i13 = 8;
        int i14 = 229 - i13;
        ((GuiGraphicsExtractor)obj).blit(guiTextured8, (Identifier)obj9, i12, 4, f9, f10, 4, i14, 4, 1, 256, 256);
        int i15 = 172;
        int i16 = 225;
        ((GuiGraphicsExtractor)obj).fill(4, 4, i15, i16, -3750202);
    }

    public static void execStep285(Object obj, Object obj2, Object obj3) {
        execStep106(obj2, 7, 78, 26, 26);
        if (!BrewingRecipeChain.readyImpl(obj3)) {
            Font font = ((AutoBrewScreen)obj).font;
            int i = 82;
            ((GuiGraphicsExtractor)obj2).text(font, "Итог появится здесь", 38, i, -12566464, false);
            Font font2 = ((AutoBrewScreen)obj).font;
            String str = ((AutoBrewScreen)obj).font.plainSubstrByWidth("сахар → светопыль → порох", 130);
            int i2 = 93;
            ((GuiGraphicsExtractor)obj2).text(font2, str, 38, i2, -9737365, false);
        } else {
            Object resultStackResult = BrewingRecipeChain.resultStackImpl(obj3);
            int i3 = 12;
            int i4 = 83;
            ((GuiGraphicsExtractor)obj2).item((ItemStack)resultStackResult, i3, i4);
            float f = ((AutoBrewScreen)obj).ratio77;
            int i5 = f != 0.0F ? (!Float.isNaN(f) && !Float.isNaN(0.0F) ? Float.compare(f, 0.0F) : -1) : 0;
            if (i5 > 0) {
                int obj4 = 8;
                int i6 = 79;
                int i7 = 32;
                int i8 = 103;
                int i9 = Math.round(((AutoBrewScreen)obj).ratio77 * 96.0F) << 24 | 16777215;
                ((GuiGraphicsExtractor)obj2).fill(obj4, i6, i7, i8, i9);
            }

            if (evalCheck197(obj, 7, 78, 26, 26)) {
                Font font3 = ((AutoBrewScreen)obj).font;
                int i10 = ((AutoBrewScreen)obj).count51;
                int i11 = ((AutoBrewScreen)obj).count52;
                ((GuiGraphicsExtractor)obj2).setTooltipForNextFrame(font3, (ItemStack)resultStackResult, i10, i11);
            }

            Object obj5 = AutoBrewModule.estimateImpl(((AutoBrewScreen)obj).autoBrewModule1);
            byte b;
            if (((AutoBrewScreen)obj).count53 == 1 && BrewingRecipeChain.readyImpl(AutoBrewModule.chainImpl(((AutoBrewScreen)obj).autoBrewModule1, 0))) {
                b = 1;
            } else {
                b = 0;
            }

            int length = Array.getLength(obj5);
            int i12;
            if (b < length) {
                i12 = ((int[])obj5)[b];
            } else {
                i12 = 0;
            }

            String obj6 = ("≈" + i12 + " шт.");
            Font font4 = ((AutoBrewScreen)obj).font;
            int i13 = ((AutoBrewScreen)obj).font.width(obj6);
            int i14 = 168 - i13;
            int i15;
            if (i12 > 0) {
                i15 = -12566464;
            } else {
                i15 = -5636096;
            }

            ((GuiGraphicsExtractor)obj2).text(font4, obj6, i14, 78, i15, false);
            Font font5 = ((AutoBrewScreen)obj).font;
            String string = ((ItemStack)resultStackResult).getHoverName().getString();
            int i16 = ((AutoBrewScreen)obj).font.width(obj6);
            int i17 = 130 - i16 - 4;
            String str2 = font5.plainSubstrByWidth(string, i17);
            Font font6 = ((AutoBrewScreen)obj).font;
            ((GuiGraphicsExtractor)obj2).text(font6, str2, 38, 78, -12566464, false);
            Font font7 = ((AutoBrewScreen)obj).font;
            Font font8 = ((AutoBrewScreen)obj).font;
            Object obj7 = resolveObject162(resultStackResult);
            String str3 = font8.plainSubstrByWidth((String)obj7, 130);
            int i18 = 88;
            ((GuiGraphicsExtractor)obj2).text(font7, str3, 38, i18, -9737365, false);
            int stepCountResult = BrewingRecipeChain.stepCountImpl(obj3);
            Object obj8 = resolveObject258(BrewingRecipeChain.stepCountImpl(obj3), "варка", "варки", "варок");
            String str4;
            if (i12 > 0) {
                str4 = "хватит";
            } else {
                str4 = "не хватает";
            }

            String obj9 = (stepCountResult + " " + obj8 + " · " + str4);
            Font font9 = ((AutoBrewScreen)obj).font;
            String str5 = ((AutoBrewScreen)obj).font.plainSubstrByWidth(obj9, 130);
            int i19 = 98;
            int i20;
            if (i12 > 0) {
                i20 = -9737365;
            } else {
                i20 = -5636096;
            }

            ((GuiGraphicsExtractor)obj2).text(font9, str5, 38, i19, i20, false);
        }

    }

    public static void execStep477(Object obj, Object obj2, Object obj3) {
        boolean empty = ((List)obj3).isEmpty();
        boolean flag;
        boolean flag2;
        if (!empty) {
            flag = true;
            flag2 = true;
        } else {
            flag = false;
            flag2 = false;
        }

        int obj4;
        short s;
        byte b;
        byte b2;
        String str;
        boolean flag3;
        label16: {
            obj4 = calcNum170();
            s = 202;
            b = 80;
            b2 = 20;
            str = "Очистить";
            if (flag2) {
                int obj5 = calcNum170();
                if (evalCheck197(obj, obj5, 202, 80, 20)) {
                    flag3 = true;
                    break label16;
                }
            }

            flag3 = false;
        }

        execStep812(obj, obj2, obj4, s, b, b2, str, flag, flag3, -1);
        int i = calcNum72();
        int i2 = calcNum72();
        boolean flag4 = evalCheck197(obj, i2, 202, 80, 20);
        execStep812(obj, obj2, i, 202, 80, 20, "Готово", true, flag4, -1);
    }

    public static void execStep488(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        LocalPlayer player = ((AutoBrewScreen)obj).minecraft.player;
        if (player != null) {
            for (int i = 0; i < 36; i++) {
                int obj5 = calcNum46(i);
                int i2 = calcNum50(i);
                ItemStack stack = player.getInventory().getItem(i);
                boolean flag;
                if (!stack.isEmpty() && BrewingRecipeChain.isReagent(stack.getItem())) {
                    flag = true;
                } else {
                    flag = false;
                }

                float obj6 = (float)Math.sin(((AutoBrewScreen)obj3).ratioArray7[i] * 30.0F) * 2.0F;
                float f = ((AutoBrewScreen)obj3).ratioArray7[i];
                float f2 = obj6 * f;
                ((GuiGraphicsExtractor)obj4).pose().pushMatrix();
                ((GuiGraphicsExtractor)obj4).pose().translate(f2, 0.0F);
                execStep428(obj4, obj5, i2);
                boolean flag2 = evalCheck197(obj3, obj5, i2, 18, 18);
                if (flag2 && flag) {
                    RenderPipeline guiTextured = RenderPipelines.GUI_TEXTURED;
                    Object obj7 = state45;
                    int i3 = obj5 - 3;
                    int i4 = i2 - 3;
                    ((GuiGraphicsExtractor)obj4).blitSprite(guiTextured, (Identifier)obj7, i3, i4, 24, 24);
                }

                if (!stack.isEmpty()) {
                    int obj8 = obj5 + 1;
                    int i5 = i2 + 1;
                    ((GuiGraphicsExtractor)obj4).item(stack, obj8, i5);
                    Font font = ((AutoBrewScreen)obj3).font;
                    int i6 = obj5 + 1;
                    int i7 = i2 + 1;
                    ((GuiGraphicsExtractor)obj4).itemDecorations(font, stack, i6, i7);
                    if (!flag) {
                        int obj9 = obj5 + 1;
                        int i8 = i2 + 1;
                        int i9 = obj5 + 17;
                        int i10 = i2 + 17;
                        ((GuiGraphicsExtractor)obj4).fill(obj9, i8, i9, i10, -1333032053);
                    }
                }

                if (flag2 && flag) {
                    RenderPipeline guiTextured2 = RenderPipelines.GUI_TEXTURED;
                    Object obj10 = state46;
                    int i11 = obj5 - 3;
                    int i12 = i2 - 3;
                    ((GuiGraphicsExtractor)obj4).blitSprite(guiTextured2, (Identifier)obj10, i11, i12, 24, 24);
                }

                float obj11 = ((AutoBrewScreen)obj3).ratioArray7[i];
                int i13 = obj11 != 0.0F ? (!Float.isNaN(obj11) && !Float.isNaN(0.0F) ? Float.compare(obj11, 0.0F) : -1) : 0;
                if (i13 > 0) {
                    int obj12 = obj5 + 1;
                    int i14 = i2 + 1;
                    int i15 = obj5 + 17;
                    int i16 = i2 + 17;
                    int i17 = Math.round(((AutoBrewScreen)obj3).ratioArray7[i] * 112.0F) << 24 | 16719904;
                    ((GuiGraphicsExtractor)obj4).fill(obj12, i14, i15, i16, i17);
                }

                ((GuiGraphicsExtractor)obj4).pose().popMatrix();
                if (flag2 && flag) {
                    Font font2 = ((AutoBrewScreen)obj3).font;
                    int i18 = ((AutoBrewScreen)obj3).count51;
                    int i19 = ((AutoBrewScreen)obj3).count52;
                    ((GuiGraphicsExtractor)obj4).setTooltipForNextFrame(font2, stack, i18, i19);
                }
            }
        }
    }

    public static void execStep725(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj;
        Object obj6 = obj2;
        Object obj7 = obj4;
        boolean flag = BrewingRecipeChain.runStep291(obj3);
        boolean flag2 = flag;
        boolean flag3 = flag;
        byte b;
        if (flag3) {
            b = 1;
        } else {
            b = 0;
        }

        int obj8 = 8 - b;
        int i = ((List)obj4).size();
        int i2 = Math.min(obj8, i);
        if (flag3) {
            int obj9 = calcNum42(obj, -1, true);
            execStep428(obj2, obj9, 46);
            Item netherWart = Items.NETHER_WART;
            ItemStack itemStack = new ItemStack(netherWart);
            int i3 = obj9 + 1;
            ((GuiGraphicsExtractor)obj2).item(itemStack, i3, 47);
            int i4 = obj9 + 1;
            int i5 = obj9 + 17;
            ((GuiGraphicsExtractor)obj2).fill(i4, 47, i5, 63, -2138338421);
            int i6 = obj9 + 9;
            execStep663(obj, obj2, "*", i6, 66, -9737365);
            if (evalCheck197(obj, obj9, 46, 18, 18)) {
                MutableComponent obj10 = Component.literal("Адский нарост");
                Object obj11 = resolveObject545("добавляется сам");
                List list = List.of(obj10, (MutableComponent)obj11);
                execStep772(obj, obj2, list);
            }
        }

        for (int i7 = 0; i7 < obj8; i7++) {
            int obj12 = calcNum42(obj5, i7, flag2);
            execStep428(obj6, obj12, 46);
            if (i7 < i2) {
                Object obj13 = ((List)obj7).get(i7);
                ItemLike itemLike = (ItemLike)obj13;
                ItemStack itemStack2 = new ItemStack(itemLike);
                boolean flag4 = evalCheck197(obj5, obj12, 46, 18, 18);
                if (flag4) {
                    RenderPipeline guiTextured = RenderPipelines.GUI_TEXTURED;
                    Object obj14 = state45;
                    int i8 = obj12 - 3;
                    ((GuiGraphicsExtractor)obj6).blitSprite(guiTextured, (Identifier)obj14, i8, 43, 24, 24);
                }

                int obj15 = obj12 + 1;
                ((GuiGraphicsExtractor)obj6).item(itemStack2, obj15, 47);
                if (flag4) {
                    RenderPipeline guiTextured2 = RenderPipelines.GUI_TEXTURED;
                    Object obj16 = state46;
                    int i9 = obj12 - 3;
                    ((GuiGraphicsExtractor)obj6).blitSprite(guiTextured2, (Identifier)obj16, i9, 43, 24, 24);
                    int i10 = obj12 + 1;
                    int i11 = obj12 + 17;
                    ((GuiGraphicsExtractor)obj6).fill(i10, 47, i11, 63, 1090465840);
                    Component hoverName = itemStack2.getHoverName();
                    int i12 = i7 + 1;
                    Object obj17 = resolveObject545(("Шаг " + i12 + " · клик — убрать"));
                    List list2 = List.of(hoverName, (Component)obj17);
                    execStep772(obj5, obj6, list2);
                }

                String obj18 = String.valueOf(i7 + 1);
                int i13 = obj12 + 9;
                execStep663(obj5, obj6, obj18, i13, 66, -12566464);
            }
        }
    }

    public static Object resolveObject599(Object obj, int i) {
        boolean obj2;
        if (((List)AutoBrewModule.laidImpl(((AutoBrewScreen)obj).autoBrewModule1, 1)).isEmpty() && ((AutoBrewScreen)obj).count53 != 1) {
            obj2 = false;
        } else {
            obj2 = true;
        }

        String obj3;
        if (i == 1 && !obj2) {
            obj3 = "+ Второе";
        } else {
            int obj4 = i + 1;
            obj3 = ("Зелье " + obj4);
        }

        return obj3;
    }

    public static void execStep106(Object obj, int i, int i2, int i3, int i4) {
        int obj2 = i + i3;
        int i5 = i2 + i4;
        ((GuiGraphicsExtractor)obj).fill(i, i2, obj2, i5, -7631989);
        int i6 = i + i3 - 1;
        int i7 = i2 + 1;
        ((GuiGraphicsExtractor)obj).fill(i, i2, i6, i7, -13158601);
        int i8 = i + 1;
        int i9 = i2 + i4 - 1;
        ((GuiGraphicsExtractor)obj).fill(i, i2, i8, i9, -13158601);
        int i10 = i + 1;
        int i11 = i2 + i4 - 1;
        int i12 = i + i3;
        int i13 = i2 + i4;
        ((GuiGraphicsExtractor)obj).fill(i10, i11, i12, i13, -1);
        int i14 = i + i3 - 1;
        int i15 = i2 + 1;
        int i16 = i + i3;
        int i17 = i2 + i4;
        ((GuiGraphicsExtractor)obj).fill(i14, i15, i16, i17, -1);
    }

    public static Object resolveObject162(Object obj) {
        Object obj2 = obj;
        DataComponentType potionContents = DataComponents.POTION_CONTENTS;
        Object obj3 = ((ItemStack)obj).get(potionContents);
        PotionContents potionContents2 = (PotionContents)obj3;
        if (potionContents2 == null) {
            return "";
        }

        ArrayList obj4 = new ArrayList();

        for (Object obj5 : potionContents2.getAllEffects()) {
            MobEffectInstance obj6 = (MobEffectInstance)obj5;
            Object getEffectValue = obj6.getEffect().value();
            String string = ((MobEffect)getEffectValue).getDisplayName().getString();
            if (obj6.getAmplifier() > 0) {
                Object obj7 = resolveObject653(obj6.getAmplifier() + 1);
                string = (string + " " + obj7);
            }

            Object getEffectValue2 = obj6.getEffect().value();
            if (!((MobEffect)getEffectValue2).isInstantaneous()) {
                int obj8 = obj6.getDuration() / 20;
                Item lingeringPotion = Items.LINGERING_POTION;
                if (((ItemStack)obj2).is(lingeringPotion)) {
                    obj8 /= 4;
                }

                int obj9 = obj8 / 60;
                Object[] args = new Object[1];
                Integer i = obj8 % 60;
                args[0] = i;
                String str = String.format("%02d", args);
                string = (string + " · " + obj9 + ":" + str);
            }

            obj4.add(string);
        }

        boolean empty = obj4.isEmpty();
        String str2;
        if (empty) {
            str2 = "без эффекта";
        } else {
            str2 = String.join(", ", obj4);
        }

        return str2;
    }

    public static Object resolveObject258(int i, Object obj, Object obj2, Object obj3) {
        int obj4 = i % 10;
        int i2 = i % 100;
        if (obj4 == 1 && i2 != 11) {
            return obj;
        }

        if (obj4 >= 2 && obj4 <= 4) {
            if (i2 < 12) {
                return obj2;
            }

            if (i2 > 14) {
                return obj2;
            }
        }

        return obj3;
    }

    public static void execStep428(Object obj, int i, int i2) {
        RenderPipeline guiTextured = RenderPipelines.GUI_TEXTURED;
        Object obj2 = state44;
        ((GuiGraphicsExtractor)obj).blitSprite(guiTextured, (Identifier)obj2, i, i2, 18, 18);
    }

    public static void execStep663(Object obj, Object obj2, Object obj3, int i, int i2, int i3) {
        Font font = ((AutoBrewScreen)obj).font;
        int i4 = ((AutoBrewScreen)obj).font.width((String)obj3) / 2;
        int i5 = i - i4;
        ((GuiGraphicsExtractor)obj2).text(font, (String)obj3, i5, i2, i3, false);
    }

    public static Object resolveObject545(Object obj) {
        MutableComponent obj2 = Component.literal((String)obj);
        ChatFormatting gray = ChatFormatting.GRAY;
        return obj2.withStyle(gray);
    }

    public static void execStep772(Object obj, Object obj2, Object obj3) {
        Font font = ((AutoBrewScreen)obj).font;
        int i = ((AutoBrewScreen)obj).count51;
        int i2 = ((AutoBrewScreen)obj).count52;
        ((GuiGraphicsExtractor)obj2).setComponentTooltipForNextFrame(font, (List<Component>)obj3, i, i2);
    }

    public static void execStep812(Object obj, Object obj2, int i, int i2, int i3, int i4, Object obj3, boolean flag, boolean flag2, int i5) {
        boolean obj4 = flag;
        boolean flag3 = flag2;
        int i6 = i5;
        RenderPipeline guiTextured = RenderPipelines.GUI_TEXTURED;
        Object obj5;
        if (!obj4) {
            obj5 = state49;
        } else if (flag3) {
            obj5 = state48;
        } else {
            obj5 = state47;
        }

        ((GuiGraphicsExtractor)obj2).blitSprite(guiTextured, (Identifier)obj5, i, i2, i3, i4);
        Font font = ((AutoBrewScreen)obj).font;
        int i7 = ((AutoBrewScreen)obj).font.width((String)obj3);
        int i8 = (i3 - i7) / 2;
        int i9 = i + i8;
        int i10 = (i4 - 8) / 2;
        int i11 = i2 + i10;
        if (!obj4) {
            i6 = -6250336;
        }

        ((GuiGraphicsExtractor)obj2).text(font, (String)obj3, i9, i11, i6, true);
    }

    public static Object resolveObject653(int i) {
        return switch (i) {
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            default -> String.valueOf(i);
        };
    }

    static {
        Identifier obj = Identifier.withDefaultNamespace("textures/gui/container/brewing_stand.png");
        state43 = obj;
        Identifier id = Identifier.withDefaultNamespace("container/slot");
        state44 = id;
        Identifier id2 = Identifier.withDefaultNamespace("container/slot_highlight_back");
        state45 = id2;
        Identifier id3 = Identifier.withDefaultNamespace("container/slot_highlight_front");
        state46 = id3;
        Identifier id4 = Identifier.withDefaultNamespace("widget/button");
        state47 = id4;
        Identifier id5 = Identifier.withDefaultNamespace("widget/button_highlighted");
        state48 = id5;
        Identifier id6 = Identifier.withDefaultNamespace("widget/button_disabled");
        state49 = id6;
    }
}
