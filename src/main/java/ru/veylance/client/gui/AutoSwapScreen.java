package ru.veylance.client.gui;
import ru.veylance.client.module.combat.AutoSwapModule;

import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

public final class AutoSwapScreen extends Screen {
    private static final Object state40;
    private static final Object state41;
    private static final Object state42;
    private static final float ratio56 = 960.0F;
    private static final float ratio57 = 540.0F;
    private static final float ratio58 = 190.0F;
    private static final float ratio59 = 540.0F;
    private static final float ratio60 = 40.0F;
    private static final float ratio61 = 34.0F;
    private static final int count26 = 3;
    private static final float ratio62 = 56.0F;
    private static final float ratio63 = 8.0F;
    private static final float ratio64 = 24.0F;
    private static final float ratio65 = 616.0F;
    private static final float ratio66 = 70.0F;
    private static final float ratio67 = 14.0F;
    private final AutoSwapModule autoSwapModule1;
    private final float[] ratioArray2 = new float[3];
    private final float[] ratioArray3 = new float[3];
    private final float[] ratioArray4 = new float[3];
    private final float[] ratioArray5 = new float[3];
    private final boolean[] enabledArray2 = new boolean[3];
    private final float[] ratioArray6 = new float[36];
    private float ratio68;
    private float ratio69;
    private float ratio70;
    private float ratio71 = -1.0F;
    private float ratio72 = -1.0F;
    private int count27 = -1;
    private int count28 = -1;
    private int count29 = -1;
    private boolean enabled26;
    private long stamp8;

    public AutoSwapScreen(AutoSwapModule autoSwapModule) {
        super(Component.literal("AutoSwap"));
        this.autoSwapModule1 = autoSwapModule;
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
        if (!((AutoSwapScreen)instance).enabled26) {
            float obj2 = ((AutoSwapScreen)instance).ratio68;
            int i = obj2 != 0.5F ? (!Float.isNaN(obj2) && !Float.isNaN(0.5F) ? Float.compare(obj2, 0.5F) : 1) : 0;
            if (i >= 0) {
                int width = ((AutoSwapScreen)instance).width;
                int height = ((AutoSwapScreen)instance).height;
                MenuTheme.Layout layout2 = MenuTheme.layout(width, height);
                double d = ((MouseButtonEvent)obj).x();
                float f = layout2.x(d);
                double d2 = ((MouseButtonEvent)obj).y();
                float f2 = layout2.y(d2);
                int i2 = ((MouseButtonEvent)obj).button();
                boolean flag2 = i2 == 1;
                int i3 = ((MouseButtonEvent)obj).button();
                boolean flag3 = i3 == 3;
                if (((AutoSwapScreen)instance).count27 >= 0) {
                    if (flag2) {
                        execStep155(instance, f, f2);
                    } else if (flag3) {
                        ((AutoSwapScreen)instance).count27 = -1;
                    }

                    return true;
                }

                int obj3 = calcNum85(f, f2);
                if (obj3 < 0) {
                    if (flag2) {
                        onCloseImpl(instance);
                    }

                    return true;
                }

                if (!flag3 && (!flag2 || !((ItemStack)AutoSwapModule.resolveObject543(((AutoSwapScreen)instance).autoSwapModule1, obj3)).isEmpty())) {
                    if (flag2) {
                        execStep454(instance, obj3);
                    }

                    return true;
                }

                execStep675(instance, obj3);
                return true;
            }
        }

        return true;
        }

    @Override
    public boolean keyPressed(KeyEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (((KeyEvent)obj).key() == 41) {
            if (((AutoSwapScreen)instance).count27 >= 0) {
                ((AutoSwapScreen)instance).count27 = -1;
            } else {
                onCloseImpl(instance);
            }

            return true;
        } else if (((AutoSwapScreen)instance).count27 < 0 && ((KeyEvent)obj).key() >= 30 && ((KeyEvent)obj).key() < 33) {
            int obj2 = ((KeyEvent)obj).key() - 30;
            if (((ItemStack)AutoSwapModule.resolveObject543(((AutoSwapScreen)instance).autoSwapModule1, obj2)).isEmpty()) {
                execStep675(instance, obj2);
            } else {
                execStep454(instance, obj2);
            }

            return true;
        } else {
            return ((AutoSwapScreen)instance).evalCheck412((KeyEvent)obj);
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
        long obj2 = System.nanoTime();
        int i3 = Long.compare(((AutoSwapScreen)instance).stamp8, 0L);
        float f2;
        if (i3 == 0) {
            f2 = 0.016F;
        } else {
            long obj3 = ((AutoSwapScreen)instance).stamp8;
            float f3 = (float)(obj2 - obj3) / 1.0E9F;
            f2 = Math.min(0.1F, f3);
        }

        ((AutoSwapScreen)instance).stamp8 = obj2;
        float f4 = ((AutoSwapScreen)instance).ratio68;
        boolean flag = ((AutoSwapScreen)instance).enabled26;
        float f5;
        if (flag) {
            f5 = -f2 / 0.16F;
        } else {
            f5 = f2 / 0.36F;
        }

        float obj4 = f4 + f5;
        float f6 = Math.min(1.0F, obj4);
        float f7 = Math.max(0.0F, f6);
        ((AutoSwapScreen)instance).ratio68 = f7;
        if (((AutoSwapScreen)instance).enabled26) {
            float obj5 = ((AutoSwapScreen)instance).ratio68;
            int i4 = obj5 != 0.0F ? (!Float.isNaN(obj5) && !Float.isNaN(0.0F) ? Float.compare(obj5, 0.0F) : -1) : 0;
            if (i4 == 0) {
                ((AutoSwapScreen)instance).minecraft.gui.setScreen((Screen)null);
                return;
            }
        }

        float obj6 = ((AutoSwapScreen)instance).ratio69;
        int i5 = ((AutoSwapScreen)instance).count27;
        float f8;
        if (i5 >= 0) {
            f8 = 1.0F;
        } else {
            f8 = 0.0F;
        }

        float obj7 = MenuTheme.approach(obj6, f8, f2, 14.0F);
        ((AutoSwapScreen)instance).ratio69 = obj7;
        if (((AutoSwapScreen)instance).count27 >= 0) {
            int obj8 = ((AutoSwapScreen)instance).count27;
            ((AutoSwapScreen)instance).count28 = obj8;
        }

        float obj9 = MenuTheme.smooth(((AutoSwapScreen)instance).ratio68);
        int i6 = ((GuiGraphicsExtractor)obj).guiWidth();
        int i7 = ((GuiGraphicsExtractor)obj).guiHeight();
        float f9 = 0.32F * obj9;
        int i8 = MenuTheme.computeIndex11(329482, f9);
        float f10 = 0.5F * obj9;
        int i9 = MenuTheme.computeIndex11(329482, f10);
        ((GuiGraphicsExtractor)obj).fillGradient(0, 0, i6, i7, i8, i9);
        int i10 = ((GuiGraphicsExtractor)obj).guiWidth();
        int i11 = ((GuiGraphicsExtractor)obj).guiHeight();
        MenuTheme.Layout layout2 = MenuTheme.layout(i10, i11);
        MenuTheme.begin((GuiGraphicsExtractor)obj, layout2);
        double d = i;
        float f11 = layout2.x(d);
        ((AutoSwapScreen)instance).ratio71 = f11;
        double d2 = i2;
        float f12 = layout2.y(d2);
        ((AutoSwapScreen)instance).ratio72 = f12;
        float f13 = ((GuiShapeRenderer)state40).opacity();
        execStep580(instance, obj, f2, obj9);
        float f14 = ((AutoSwapScreen)instance).ratio69;
        int i12 = f14 != 0.01F ? (!Float.isNaN(f14) && !Float.isNaN(0.01F) ? Float.compare(f14, 0.01F) : -1) : 0;
        if (i12 > 0) {
            execStep916(instance, obj, f2);
        }

        ((GuiShapeRenderer)state40).draw41(f13);
        MenuTheme.end((GuiGraphicsExtractor)obj);
    }

    public boolean evalCheck412(KeyEvent keyEvent) {
        return super.keyPressed(keyEvent);
    }

    public static void onCloseImpl(Object instance) {
        ((AutoSwapScreen)instance).enabled26 = true;
    }

    public static void execStep155(Object obj, float f, float f2) {
        float obj2 = f;
        float f3 = f2;
        LocalPlayer player = ((AutoSwapScreen)obj).minecraft.player;
        if (player != null) {
            int obj3 = ((AutoSwapScreen)obj).count27;
            boolean empty = ((ItemStack)AutoSwapModule.resolveObject543(((AutoSwapScreen)obj).autoSwapModule1, obj3)).isEmpty();
            boolean flag = !empty;
            float f4 = 396.0F;
            byte b;
            if (flag) {
                b = 58;
            } else {
                b = 0;
            }

            float obj4 = b;
            float f5 = f4 + obj4;
            float f6 = f5 * 0.5F;
            float f7 = 540.0F - f6;
            if (flag) {
                float obj5 = f7 + f5 - 24.0F - 44.0F;
                if (MenuTheme.inside(f, f2, 870.0F, obj5, 180.0F, 44.0F)) {
                    AutoSwapModule obj6 = ((AutoSwapScreen)obj).autoSwapModule1;
                    ItemStack empty2 = ItemStack.EMPTY;
                    AutoSwapModule.execStep286(obj6, obj3, empty2);
                    ((AutoSwapScreen)obj).count27 = -1;
                    AutoSwapScreen.AbstractWidgetSound.click(((AutoSwapScreen)obj).minecraft);
                    return;
                }
            }

            for (int i = 0; i < 36; i++) {
                ItemStack item = player.getInventory().getItem(i);
                if (!item.isEmpty()) {
                    float obj7 = calcScalar61(652.0F, i);
                    float f8 = calcScalar77(f7, i);
                    if (MenuTheme.inside(obj2, f3, obj7, f8, 56.0F, 56.0F)) {
                        AutoSwapModule.execStep286(((AutoSwapScreen)obj).autoSwapModule1, obj3, item);
                        float[] floats = ((AutoSwapScreen)obj).ratioArray3;
                        floats[obj3] = 1.0F;
                        boolean[] flags = ((AutoSwapScreen)obj).enabledArray2;
                        flags[obj3] = false;
                        ((AutoSwapScreen)obj).count27 = -1;
                        AutoSwapScreen.AbstractWidgetSound.click(((AutoSwapScreen)obj).minecraft);
                        return;
                    }
                }
            }

            if (!MenuTheme.inside(obj2, f3, 652.0F, f7, 616.0F, f5)) {
                ((AutoSwapScreen)obj).count27 = -1;
            }
        }
    }

    public static int calcNum85(float f, float f2) {
        float obj = f;
        float f3 = f2;

        for (int i = 0; i < 3; i++) {
            float obj2 = calcScalar19(i);
            float f4 = Math.abs(obj - obj2);
            int i2 = f4 != 46.0F ? (!Float.isNaN(f4) && !Float.isNaN(46.0F) ? Float.compare(f4, 46.0F) : 1) : 0;
            if (i2 <= 0) {
                float obj3 = calcScalar84(i);
                float f5 = Math.abs(f3 - obj3);
                int i3 = f5 != 46.0F ? (!Float.isNaN(f5) && !Float.isNaN(46.0F) ? Float.compare(f5, 46.0F) : 1) : 0;
                if (i3 <= 0) {
                    return i;
                }
            }
        }

        float obj4 = obj - 960.0F;
        float f6 = f3 - 540.0F;
        double d = obj4;
        double d2 = f6;
        double d3 = Math.hypot(d, d2);
        int i4 = d3 != 34.0 ? (!Double.isNaN(d3) && !Double.isNaN(34.0) ? Double.compare(d3, 34.0) : 1) : 0;
        if (i4 >= 0) {
            int obj5 = f6 != 20.0F ? (!Float.isNaN(f6) && !Float.isNaN(20.0F) ? Float.compare(f6, 20.0F) : -1) : 0;
            if (obj5 <= 0) {
                double obj6 = obj4;
                double d4 = -f6;
                double d5 = Math.toDegrees(Math.atan2(obj6, d4));
                int i5 = -1;
                double d6 = 30.0;

                for (int i6 = 0; i6 < 3; i6++) {
                    double obj7 = (i6 - 1) * 40.0F;
                    double d7 = Math.abs(d5 - obj7);
                    int i7 = d7 != d6 ? (!Double.isNaN(d7) && !Double.isNaN(d6) ? Double.compare(d7, d6) : 1) : 0;
                    if (i7 < 0) {
                        i5 = i6;
                        d6 = d7;
                    }
                }

                return i5;
            }
        }

        return -1;
    }

    public static void execStep454(Object obj, int i) {
        LocalPlayer player = ((AutoSwapScreen)obj).minecraft.player;
        if (player != null) {
            if (AutoSwapModule.runStep136(((AutoSwapScreen)obj).autoSwapModule1, player, i)) {
                ((AutoSwapScreen)obj).minecraft.gui.setScreen((Screen)null);
            } else if (AutoSwapModule.runStep281(((AutoSwapScreen)obj).autoSwapModule1, player, i) == 0) {
                float[] obj2 = ((AutoSwapScreen)obj).ratioArray4;
                obj2[i] = 1.0F;
                float[] floats = ((AutoSwapScreen)obj).ratioArray3;
                floats[i] = 1.0F;
                boolean[] flags = ((AutoSwapScreen)obj).enabledArray2;
                flags[i] = true;
            } else {
                ((AutoSwapScreen)obj).minecraft.gui.setScreen((Screen)null);
                AutoSwapModule autoSwapModule = ((AutoSwapScreen)obj).autoSwapModule1;
                Minecraft minecraft = ((AutoSwapScreen)obj).minecraft;
                AutoSwapModule.runStep57(autoSwapModule, minecraft, i);
            }
        }
    }

    public static void execStep580(Object obj, Object obj2, float f, float f2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f3 = f;
        float f4 = ((GuiShapeRenderer)state40).opacity();
        float f5 = MenuTheme.smooth(((AutoSwapScreen)obj).ratio69);
        Object obj5 = state40;
        float f6 = 0.94F * f5;
        float f7 = 1.0F - f6;
        float f8 = f4 * f7;
        ((GuiShapeRenderer)obj5).draw41(f8);
        ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
        float f9 = -30.0F * f5;
        matrix3x2fStack.translate(0.0F, f9);
        int i;
        if (((AutoSwapScreen)obj).count27 < 0 && !((AutoSwapScreen)obj).enabled26) {
            float obj6 = ((AutoSwapScreen)obj).ratio71;
            float f10 = ((AutoSwapScreen)obj).ratio72;
            i = calcNum85(obj6, f10);
        } else {
            i = -1;
        }

        ((AutoSwapScreen)obj).count29 = i;
        LocalPlayer player = ((AutoSwapScreen)obj).minecraft.player;
        float f11 = ((AutoSwapScreen)obj).ratio68 / 0.5F;
        f6 = MenuTheme.smooth(Math.min(1.0F, f11));

        for (int i2 = 0; i2 <= 90; i2++) {
            double obj7 = -46.0;
            f9 = i2;
            double d = 92.0F * f9 / 90.0;
            double d2 = Math.toRadians(obj7 + d);
            float f12 = (float)Math.sin(d2);
            float f13 = 190.0F * f12;
            float f14 = 960.0F + f13;
            float f15 = (float)Math.cos(d2);
            float f16 = 190.0F * f15;
            float f17 = 540.0F - f16;
            Object obj8 = state40;
            float f18 = f14 - 1.0F;
            float f19 = f17 - 1.0F;
            float f20 = 0.12F * f6;
            int i3 = MenuTheme.computeIndex11(16777215, f20);
            ((GuiShapeRenderer)obj8).render191((GuiGraphicsExtractor)obj4, f18, f19, 2.0F, 2.0F, 1.0F, i3);
        }

        Object obj9 = state40;
        float f21 = 0.9F * f6;
        int i4 = MenuTheme.computeIndex11(16777215, f21);
        ((GuiShapeRenderer)obj9).render191((GuiGraphicsExtractor)obj4, 959.0F, 531.0F, 2.0F, 18.0F, 1.0F, i4);
        Object obj10 = state40;
        float f22 = 0.9F * f6;
        int i5 = MenuTheme.computeIndex11(16777215, f22);
        ((GuiShapeRenderer)obj10).render191((GuiGraphicsExtractor)obj4, 951.0F, 539.0F, 18.0F, 2.0F, 1.0F, i5);

        for (int i6 = 0; i6 < 3; i6++) {
            float[] obj11 = ((AutoSwapScreen)obj3).ratioArray5;
            float f23 = ((AutoSwapScreen)obj3).ratioArray5[i6];
            float f24 = ((AutoSwapScreen)obj3).ratio68;
            float f25 = i6 * 0.1F;
            float f26 = 0.2F + f25;
            int i7 = f24 != f26 ? (!Float.isNaN(f24) && !Float.isNaN(f26) ? Float.compare(f24, f26) : -1) : 0;
            float f27;
            if (i7 > 0) {
                f27 = 1.0F;
            } else {
                f27 = 0.0F;
            }

            boolean obj12 = ((AutoSwapScreen)obj3).enabled26;
            float f28;
            if (obj12) {
                f28 = 18.0F;
            } else {
                f28 = 11.0F;
            }

            float obj13 = MenuTheme.approach(f23, f27, f3, f28);
            obj11[i6] = obj13;
            float[] floats = ((AutoSwapScreen)obj3).ratioArray2;
            float f29 = ((AutoSwapScreen)obj3).ratioArray2[i6];
            int i8 = ((AutoSwapScreen)obj3).count29;
            float f30;
            if (i8 == i6) {
                f30 = 1.0F;
            } else {
                f30 = 0.0F;
            }

            float obj14 = MenuTheme.approach(f29, f30, f3, 16.0F);
            floats[i6] = obj14;
            float[] floats2 = ((AutoSwapScreen)obj3).ratioArray3;
            float f31 = MenuTheme.approach(((AutoSwapScreen)obj3).ratioArray3[i6], 0.0F, f3, 5.0F);
            floats2[i6] = f31;
            float[] floats3 = ((AutoSwapScreen)obj3).ratioArray4;
            float f32 = MenuTheme.approach(((AutoSwapScreen)obj3).ratioArray4[i6], 0.0F, f3, 7.0F);
            floats3[i6] = f32;
            float f33 = MenuTheme.smooth(((AutoSwapScreen)obj3).ratioArray5[i6]);
            float f34 = MenuTheme.smooth(((AutoSwapScreen)obj3).ratioArray2[i6]);
            int i9 = f33 != 0.01F ? (!Float.isNaN(f33) && !Float.isNaN(0.01F) ? Float.compare(f33, 0.01F) : 1) : 0;
            if (i9 > 0) {
                float obj15 = calcScalar19(i6);
                float f35 = (float)Math.sin(((AutoSwapScreen)obj3).ratioArray4[i6] * 30.0F) * 6.0F;
                float f36 = ((AutoSwapScreen)obj3).ratioArray4[i6];
                float f37 = f35 * f36;
                float f38 = obj15 + f37;
                float f39 = calcScalar84(i6);
                float f40 = (1.0F - f33) * 40.0F;
                float f41 = f39 + f40;
                int i10 = f34 != 0.01F ? (!Float.isNaN(f34) && !Float.isNaN(0.01F) ? Float.compare(f34, 0.01F) : -1) : 0;
                if (i10 > 0) {
                    float obj16 = f38 - 960.0F;
                    float f42 = f41 - 540.0F;
                    double d3 = obj16;
                    double d4 = f42;
                    float f43 = (float)Math.hypot(d3, d4);
                    float f44 = 18.0F;

                    while (true) {
                        float obj17 = f43 - 56.0F;
                        int i11 = f44 != obj17 ? (!Float.isNaN(f44) && !Float.isNaN(obj17) ? Float.compare(f44, obj17) : 1) : 0;
                        if (i11 >= 0) {
                            break;
                        }

                        float obj18 = f44 / f43;
                        Object obj19 = state40;
                        float f45 = obj16 * obj18;
                        float f46 = 960.0F + f45 - 1.0F;
                        float f47 = f42 * obj18;
                        float f48 = 540.0F + f47 - 1.0F;
                        float f49 = 0.7F * f34 * obj18;
                        int i12 = MenuTheme.computeIndex11(16777215, f49);
                        ((GuiShapeRenderer)obj19).render191((GuiGraphicsExtractor)obj4, f46, f48, 2.0F, 2.0F, 1.0F, i12);
                        f44 += 3.0F;
                    }
                }

                float obj20 = ((GuiShapeRenderer)state40).opacity();
                Object obj21 = state40;
                float f50 = obj20 * f33;
                ((GuiShapeRenderer)obj21).draw41(f50);
                float f51 = 16.0F * f34;
                float f52 = 76.0F + f51;
                float f53 = 4.0F * f34;
                float f54 = 18.0F + f53;
                float f55 = f52 / 2.0F;
                float f56 = f38 - f55;
                float f57 = f52 / 2.0F;
                float f58 = f41 - f57;
                boolean flag = AutoSwapModule.runStep136(((AutoSwapScreen)obj3).autoSwapModule1, player, i6);
                Object obj22 = state40;
                float f59 = f56 - 10.0F;
                float f60 = f58 - 2.0F;
                float f61 = f52 + 20.0F;
                float f62 = f52 + 24.0F;
                float f63 = f54 + 8.0F;
                int i13 = MenuTheme.computeIndex11(0, 0.45F);
                ((GuiShapeRenderer)obj22).render186((GuiGraphicsExtractor)obj4, f59, f60, f61, f62, f63, i13, 3);
                Object obj23 = state40;
                float f64 = 0.14F * f34;
                float f65 = 0.78F + f64;
                int i14 = MenuTheme.computeIndex11(789517, f65);
                ((GuiShapeRenderer)obj23).render191((GuiGraphicsExtractor)obj4, f56, f58, f52, f52, f54, i14);
                Object obj24 = state40;
                int i15;
                if (flag) {
                    i15 = 1090519039;
                } else {
                    i15 = 452984831;
                }

                int obj25 = MenuTheme.mix(i15, -419430401, f34);
                float f66 = 1.0F + f34;
                ((GuiShapeRenderer)obj24).outline((GuiGraphicsExtractor)obj4, f56, f58, f52, f52, f54, obj25, f66);
                float f67 = ((AutoSwapScreen)obj3).ratioArray3[i6];
                int i16 = f67 != 0.01F ? (!Float.isNaN(f67) && !Float.isNaN(0.01F) ? Float.compare(f67, 0.01F) : -1) : 0;
                if (i16 > 0) {
                    Object obj26 = state40;
                    boolean flag2 = ((AutoSwapScreen)obj3).enabledArray2[i6];
                    int i17;
                    if (flag2) {
                        i17 = -1546916;
                    } else {
                        i17 = -1;
                    }

                    float obj27 = ((AutoSwapScreen)obj3).ratioArray3[i6];
                    float f68 = 0.25F * obj27;
                    int i18 = MenuTheme.computeIndex11(i17, f68);
                    ((GuiShapeRenderer)obj26).render191((GuiGraphicsExtractor)obj4, f56, f58, f52, f52, f54, i18);
                }

                Object obj28 = AutoSwapModule.resolveObject543(((AutoSwapScreen)obj3).autoSwapModule1, i6);
                if (((ItemStack)obj28).isEmpty()) {
                    int obj29 = MenuTheme.mix(-10592666, -723723, f34);
                    UiDrawing.render37((GuiGraphicsExtractor)obj4, "plus", f38, f41, 20.0F, obj29);
                } else {
                    int obj30 = AutoSwapModule.runStep281(((AutoSwapScreen)obj3).autoSwapModule1, player, i6);
                    float f69 = 10.0F * f34;
                    float f70 = 42.0F + f69;
                    float f71 = ((GuiShapeRenderer)state40).opacity();
                    if (obj30 == 0) {
                        Object obj31 = state40;
                        float f72 = f71 * 0.35F;
                        ((GuiShapeRenderer)obj31).draw41(f72);
                    }

                    float obj32 = f70 * 0.5F;
                    float f73 = f38 - obj32;
                    float f74 = f70 * 0.5F;
                    float f75 = f41 - f74;
                    execStep317(obj3, obj4, obj28, f73, f75, f70);
                    ((GuiShapeRenderer)state40).draw41(f71);
                    String str = ("×" + obj30);
                    FontRenderer.Face face = UiDrawing.face18;
                    float f76 = f56 + f52 - 7.0F;
                    float f77 = f58 + f52 - 10.0F;
                    int i19;
                    if (obj30 == 0) {
                        i19 = -1546916;
                    } else {
                        i19 = -723723;
                    }

                    UiDrawing.measure10((GuiGraphicsExtractor)obj4, face, str, f76, f77, 11.0F, i19);
                }

                String obj33 = String.valueOf(i6 + 1);
                float f78 = UiDrawing.width(UiDrawing.face18, obj33, 9.5F) + 10.0F;
                Object obj34 = state40;
                float f79 = f56 + 6.0F;
                float f80 = f58 + 6.0F;
                int i20 = f34 != 0.5F ? (!Float.isNaN(f34) && !Float.isNaN(0.5F) ? Float.compare(f34, 0.5F) : -1) : 0;
                int i21;
                if (i20 > 0) {
                    i21 = -1;
                } else {
                    i21 = 452984831;
                }

                ((GuiShapeRenderer)obj34).render191((GuiGraphicsExtractor)obj4, f79, f80, f78, 16.0F, 5.0F, i21);
                FontRenderer.Face face2 = UiDrawing.face18;
                float f81 = f56 + 6.0F;
                float f82 = f78 / 2.0F;
                float f83 = f81 + f82;
                float f84 = f58 + 14.0F;
                int i22 = f34 != 0.5F ? (!Float.isNaN(f34) && !Float.isNaN(0.5F) ? Float.compare(f34, 0.5F) : -1) : 0;
                int i23;
                if (i22 > 0) {
                    i23 = -16119286;
                } else {
                    i23 = -6645086;
                }

                UiDrawing.measure8((GuiGraphicsExtractor)obj4, face2, obj33, f83, f84, 9.5F, i23);
                boolean empty = ((ItemStack)obj28).isEmpty();
                String str2;
                if (empty) {
                    str2 = "Пусто · ПКМ";
                } else {
                    str2 = ((ItemStack)obj28).getHoverName().getString();
                }

                int obj35 = f34 != 0.5F ? (!Float.isNaN(f34) && !Float.isNaN(0.5F) ? Float.compare(f34, 0.5F) : -1) : 0;
                FontRenderer.Face face3;
                if (obj35 > 0) {
                    face3 = UiDrawing.face16;
                } else {
                    face3 = UiDrawing.face15;
                }

                String obj36 = UiDrawing.resolveLabel5(UiDrawing.face15, str2, 12.0F, 150.0F);
                float f85 = f58 + f52 + 14.0F;
                float f86 = 12.0F + f34;
                int i24 = MenuTheme.mix(-6645086, -723723, f34);
                UiDrawing.measure8((GuiGraphicsExtractor)obj4, face3, obj36, f38, f85, f86, i24);
                ((GuiShapeRenderer)state40).draw41(obj20);
            }
        }

        execStep865(obj3, obj4, player);
        ((GuiGraphicsExtractor)obj4).pose().popMatrix();
        ((GuiShapeRenderer)state40).draw41(f4);
    }

    public static void execStep675(Object obj, int i) {
        ((AutoSwapScreen)obj).count27 = i;
        Arrays.fill(((AutoSwapScreen)obj).ratioArray6, 0.0F);
        AutoSwapScreen.AbstractWidgetSound.click(((AutoSwapScreen)obj).minecraft);
    }

    public static void execStep916(Object obj, Object obj2, float f) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        int i = ((AutoSwapScreen)obj).count28;
        if (i >= 0) {
            LocalPlayer player = ((AutoSwapScreen)obj).minecraft.player;
            if (player != null) {
                float obj5 = MenuTheme.smooth(((AutoSwapScreen)obj).ratio69);
                float f3 = ((GuiShapeRenderer)state40).opacity();
                boolean empty = ((ItemStack)AutoSwapModule.resolveObject543(((AutoSwapScreen)obj).autoSwapModule1, i)).isEmpty();
                boolean flag = !empty;
                float f4 = 396.0F;
                byte b;
                if (flag) {
                    b = 58;
                } else {
                    b = 0;
                }

                float obj6 = b;
                float f5 = f4 + obj6;
                float f6 = f5 * 0.5F;
                float f7 = 540.0F - f6;
                float f8 = (1.0F - obj5) * 24.0F;
                float f9 = f7 + f8;
                Object obj7 = state40;
                float f10 = f3 * obj5;
                ((GuiShapeRenderer)obj7).draw41(f10);
                ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
                float f11 = 0.05F * obj5;
                float f12 = 0.95F + f11;
                ((GuiGraphicsExtractor)obj2).pose().translate(960.0F, 540.0F);
                ((GuiGraphicsExtractor)obj2).pose().scale(f12, f12);
                Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
                float f13 = -960.0F;
                float f14 = -540.0F;
                matrix3x2fStack.translate(f13, f14);
                MenuTheme.glass((GuiGraphicsExtractor)obj2, 652.0F, f9, 616.0F, f5, 22.0F, -133428211);
                ((GuiShapeRenderer)state40).outline((GuiGraphicsExtractor)obj2, 652.0F, f9, 616.0F, f5, 22.0F, 352321535, 1.0F);
                FontRenderer.Face face = UiDrawing.face16;
                int i2 = i + 1;
                String str = ("Слот " + i2);
                float f15 = 676.0F;
                float f16 = f9 + 34.0F;
                UiDrawing.text((GuiGraphicsExtractor)obj2, face, str, f15, f16, 20.0F, -723723);
                FontRenderer.Face face2 = UiDrawing.face15;
                float f17 = 676.0F;
                float f18 = f9 + 54.0F;
                UiDrawing.text((GuiGraphicsExtractor)obj2, face2, "Выбери предмет из инвентаря", f17, f18, 12.0F, -6645086);
                int i3 = MenuTheme.accent();
                Object obj8 = AutoSwapModule.resolveObject543(((AutoSwapScreen)obj).autoSwapModule1, i);
                ItemStack empty2 = ItemStack.EMPTY;

                for (int i4 = 0; i4 < 36; i4++) {
                    float obj9;
                    float f19;
                    ItemStack stack;
                    boolean flag2;
                    label108: {
                        obj9 = calcScalar61(652.0F, i4);
                        f19 = calcScalar77(f9, i4);
                        stack = player.getInventory().getItem(i4);
                        if (((AutoSwapScreen)obj3).count27 >= 0) {
                            float obj10 = ((AutoSwapScreen)obj3).ratio71;
                            float f20 = ((AutoSwapScreen)obj3).ratio72;
                            if (MenuTheme.inside(obj10, f20, obj9, f19, 56.0F, 56.0F) && !stack.isEmpty()) {
                                flag2 = true;
                                break label108;
                            }
                        }

                        flag2 = false;
                    }

                    float[] obj11 = ((AutoSwapScreen)obj3).ratioArray6;
                    float f21 = ((AutoSwapScreen)obj3).ratioArray6[i4];
                    float f22;
                    if (flag2) {
                        f22 = 1.0F;
                    } else {
                        f22 = 0.0F;
                    }

                    float obj12 = MenuTheme.approach(f21, f22, f2, 18.0F);
                    obj11[i4] = obj12;
                    float f23 = ((AutoSwapScreen)obj3).ratioArray6[i4];
                    boolean flag3;
                    if (!((ItemStack)obj8).isEmpty() && ItemStack.isSameItemSameComponents(stack, (ItemStack)obj8)) {
                        flag3 = true;
                    } else {
                        flag3 = false;
                    }

                    label119: {
                        Object obj13 = state40;
                        int i5 = MenuTheme.mix(234881023, 486539263, f23);
                        ((GuiShapeRenderer)obj13).render191((GuiGraphicsExtractor)obj4, obj9, f19, 56.0F, 56.0F, 12.0F, i5);
                        if (!flag3) {
                            int obj14 = f23 != 0.01F ? (!Float.isNaN(f23) && !Float.isNaN(0.01F) ? Float.compare(f23, 0.01F) : -1) : 0;
                            if (obj14 <= 0) {
                                break label119;
                            }
                        }

                        Object obj15 = state40;
                        float f24;
                        if (flag3) {
                            f24 = 0.85F;
                        } else {
                            f24 = 0.7F * f23;
                        }

                        int obj16 = MenuTheme.computeIndex11(i3, f24);
                        ((GuiShapeRenderer)obj15).outline((GuiGraphicsExtractor)obj4, obj9, f19, 56.0F, 56.0F, 12.0F, obj16, 1.0F);
                    }

                    if (!stack.isEmpty()) {
                        obj12 = 4.0F * f23;
                        float f25 = 34.0F + obj12;
                        float f26 = (56.0F - f25) * 0.5F;
                        float f27 = obj9 + f26;
                        float f28 = (56.0F - f25) * 0.5F;
                        float f29 = f19 + f28;
                        execStep317(obj3, obj4, stack, f27, f29, f25);
                        if (stack.getCount() > 1) {
                            String obj17 = String.valueOf(stack.getCount());
                            Object obj18 = state42;
                            float f30 = obj9 + 56.0F - 7.0F;
                            Object obj19 = state41;
                            Object obj20 = state42;
                            float f31 = ((FontRenderer)obj19).width((FontRenderer.Face)obj20, obj17, 12.0F);
                            float f32 = f30 - f31;
                            float f33 = f19 + 56.0F - 6.0F;
                            MenuTheme.text((GuiGraphicsExtractor)obj4, (FontRenderer.Face)obj18, obj17, f32, f33, 12.0F, -657672);
                        }
                    }

                    if (flag2) {
                        empty2 = stack;
                    }
                }

                float obj21 = f9 + 70.0F + 262.0F + 36.0F;
                if (!empty2.isEmpty()) {
                    Component styledHoverName = empty2.getStyledHoverName();
                    TextColor color = styledHoverName.getStyle().getColor();
                    int i6;
                    if (color != null) {
                        int getColorValue = styledHoverName.getStyle().getColor().getValue();
                        i6 = 0xFF000000 | getColorValue;
                    } else {
                        i6 = -657672;
                    }

                    String string = styledHoverName.getString();
                    Object obj22 = state41;
                    Object obj23 = state42;
                    float f34 = ((FontRenderer)obj22).width((FontRenderer.Face)obj23, string, 15.0F);
                    float f35 = Math.min(568.0F, f34);
                    Object obj24 = state40;
                    float f36 = 676.0F;
                    float f37 = obj21 - 20.0F;
                    ((GuiShapeRenderer)obj24).render184((GuiGraphicsExtractor)obj4, f36, f37, 568.0F, 28.0F);
                    Object obj25 = state42;
                    float f38 = f35 * 0.5F;
                    float f39 = 960.0F - f38;
                    MenuTheme.text((GuiGraphicsExtractor)obj4, (FontRenderer.Face)obj25, string, f39, obj21, 15.0F, i6);
                    ((GuiShapeRenderer)state40).draw37();
                } else if (!((ItemStack)obj8).isEmpty()) {
                    String string2 = ((ItemStack)obj8).getHoverName().getString();
                    Object obj26 = state41;
                    FontRenderer.Face face3 = MenuTheme.face13;
                    float f40 = ((FontRenderer)obj26).width(face3, string2, 14.0F);
                    float f41 = Math.min(568.0F, f40);
                    Object obj27 = state40;
                    float f42 = 676.0F;
                    float f43 = obj21 - 20.0F;
                    ((GuiShapeRenderer)obj27).render184((GuiGraphicsExtractor)obj4, f42, f43, 568.0F, 28.0F);
                    FontRenderer.Face face4 = MenuTheme.face13;
                    float f44 = f41 * 0.5F;
                    float f45 = 960.0F - f44;
                    MenuTheme.text((GuiGraphicsExtractor)obj4, face4, string2, f45, obj21, 14.0F, -7432797);
                    ((GuiShapeRenderer)state40).draw37();
                }

                if (flag) {
                    float obj28;
                    float f46;
                    float f47;
                    float f49;
                    label79: {
                        obj28 = 870.0F;
                        f46 = f9 + f5 - 24.0F - 44.0F;
                        f47 = ((AutoSwapScreen)obj3).ratio70;
                        if (((AutoSwapScreen)obj3).count27 >= 0) {
                            float obj29 = ((AutoSwapScreen)obj3).ratio71;
                            float f48 = ((AutoSwapScreen)obj3).ratio72;
                            if (MenuTheme.inside(obj29, f48, obj28, f46, 180.0F, 44.0F)) {
                                f49 = 1.0F;
                                break label79;
                            }
                        }

                        f49 = 0.0F;
                    }

                    float obj30 = MenuTheme.approach(f47, f49, f2, 16.0F);
                    ((AutoSwapScreen)obj3).ratio70 = obj30;
                    Object obj31 = state40;
                    int i7 = MenuTheme.computeIndex11(-1546916, 0.22F);
                    float f50 = ((AutoSwapScreen)obj3).ratio70;
                    int i8 = MenuTheme.mix(352321535, i7, f50);
                    ((GuiShapeRenderer)obj31).render191((GuiGraphicsExtractor)obj4, obj28, f46, 180.0F, 44.0F, 13.0F, i8);
                    Object obj32 = state40;
                    IconRenderer.Set client = IconRenderer.Set.CLIENT;
                    float f51 = obj28 + 46.0F;
                    float f52 = f46 + 14.0F;
                    float f53 = ((AutoSwapScreen)obj3).ratio70;
                    int i9 = MenuTheme.mix(-7432797, -33422, f53);
                    ((GuiShapeRenderer)obj32).icon((GuiGraphicsExtractor)obj4, client, 87, f51, f52, 16.0F, i9);
                    Object obj33 = state42;
                    float f54 = obj28 + 70.0F;
                    float f55 = f46 + 27.0F;
                    MenuTheme.text((GuiGraphicsExtractor)obj4, (FontRenderer.Face)obj33, "Очистить", f54, f55, 14.0F, -657672);
                }

                ((GuiGraphicsExtractor)obj4).pose().popMatrix();
                ((GuiShapeRenderer)state40).draw41(f3);
                return;
            }
        }
    }

    public static float calcScalar19(int i) {
        float obj = (float)Math.sin(Math.toRadians((i - 1) * 40.0F));
        float f = 190.0F * obj;
        return 960.0F + f;
    }

    public static void execStep317(Object obj, Object obj2, Object obj3, float f, float f2, float f3) {
        ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
        ((GuiGraphicsExtractor)obj2).pose().translate(f, f2);
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
        float f4 = f3 / 16.0F;
        float f5 = f3 / 16.0F;
        matrix3x2fStack.scale(f4, f5);
        ((GuiGraphicsExtractor)obj2).item((ItemStack)obj3, 0, 0);
        ((GuiGraphicsExtractor)obj2).pose().popMatrix();
    }

    public static float calcScalar61(float f, int i) {
        int obj = i % 9;
        float f2 = f + 24.0F;
        float f3 = obj * 64.0F;
        return f2 + f3;
    }

    public static float calcScalar77(float f, int i) {
        int obj;
        if (i < 9) {
            obj = 3;
        } else {
            obj = i / 9 - 1;
        }

        float obj2 = f + 70.0F;
        float f2 = obj * 64.0F;
        float f3 = obj2 + f2;
        float f4;
        if (i < 9) {
            f4 = 14.0F;
        } else {
            f4 = 0.0F;
        }

        return f3 + f4;
    }

    public static float calcScalar84(int i) {
        float obj = (float)Math.cos(Math.toRadians((i - 1) * 40.0F));
        float f = 190.0F * obj;
        return 540.0F - f;
    }

    public static void execStep865(Object obj, Object obj2, Object obj3) {
        if (obj3 != null) {
            ItemStack offhandItem = ((LocalPlayer)obj3).getOffhandItem();
            int i = ((AutoSwapScreen)obj).count29;
            Object obj5;
            if (i >= 0) {
                AutoSwapModule obj4 = ((AutoSwapScreen)obj).autoSwapModule1;
                int i2 = ((AutoSwapScreen)obj).count29;
                obj5 = AutoSwapModule.resolveObject543(obj4, i2);
            } else {
                obj5 = ItemStack.EMPTY;
            }

            boolean empty = offhandItem.isEmpty();
            String str;
            if (empty) {
                str = "пусто";
            } else {
                str = offhandItem.getHoverName().getString();
            }

            if (!((ItemStack)obj5).isEmpty()) {
                String string = ((ItemStack)obj5).getHoverName().getString();
                str = (str + " → " + string);
            }

            String obj6 = UiDrawing.resolveLabel5(UiDrawing.face15, str, 11.0F, 260.0F);
            float f = UiDrawing.width(UiDrawing.face16, "Левая рука", 12.0F);
            float f2 = UiDrawing.width(UiDrawing.face15, obj6, 11.0F);
            float f3 = Math.max(f, f2);
            boolean empty2 = ((ItemStack)obj5).isEmpty();
            float f4;
            if (empty2) {
                f4 = 26.0F;
            } else {
                f4 = 74.0F;
            }

            float obj7 = 10.0F + f4 + 10.0F + f3 + 14.0F;
            float f5 = obj7 / 2.0F;
            float f6 = 960.0F - f5;
            Object obj8 = state40;
            int i3 = MenuTheme.computeIndex11(789517, 0.8F);
            ((GuiShapeRenderer)obj8).render191((GuiGraphicsExtractor)obj2, f6, 574.0F, obj7, 44.0F, 12.0F, i3);
            ((GuiShapeRenderer)state40).outline((GuiGraphicsExtractor)obj2, f6, 574.0F, obj7, 44.0F, 12.0F, 352321535, 1.0F);
            float f7 = f6 + 10.0F;
            if (!offhandItem.isEmpty()) {
                float obj9 = 583.0F;
                execStep317(obj, obj2, offhandItem, f7, obj9, 26.0F);
            } else {
                Object obj10 = state40;
                float f8 = f7 + 4.0F;
                float f9 = 587.0F;
                ((GuiShapeRenderer)obj10).render191((GuiGraphicsExtractor)obj2, f8, f9, 18.0F, 18.0F, 5.0F, 352321535);
            }

            float obj11 = f7 + 26.0F;
            if (!((ItemStack)obj5).isEmpty()) {
                FontRenderer.Face obj12 = UiDrawing.face15;
                float f10 = obj11 + 11.0F;
                float f11 = 22.0F;
                float f12 = 574.0F + f11;
                UiDrawing.measure8((GuiGraphicsExtractor)obj2, obj12, "→", f10, f12, 12.0F, -6645086);
                float f13 = obj11 + 22.0F;
                float f14 = 583.0F;
                execStep317(obj, obj2, obj5, f13, f14, 26.0F);
                obj11 += 48.0F;
            }

            FontRenderer.Face obj13 = UiDrawing.face16;
            float f15 = obj11 + 10.0F;
            float f16 = 589.0F;
            UiDrawing.text((GuiGraphicsExtractor)obj2, obj13, "Левая рука", f15, f16, 12.0F, -723723);
            FontRenderer.Face face = UiDrawing.face15;
            float f17 = obj11 + 10.0F;
            float f18 = 604.0F;
            UiDrawing.text((GuiGraphicsExtractor)obj2, face, obj6, f17, f18, 11.0F, -10592666);
        }
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        state40 = instance;
        FontRenderer instance2 = FontRenderer.INSTANCE;
        state41 = instance2;
        FontRenderer.Face sfMedium = FontRenderer.Face.SF_MEDIUM;
        state42 = sfMedium;
    }

    public static final class AbstractWidgetSound {
        private AbstractWidgetSound() {
        }

        public static void click(Minecraft var0_arg) {
            Object obj = var0_arg;
                }

    }
}
