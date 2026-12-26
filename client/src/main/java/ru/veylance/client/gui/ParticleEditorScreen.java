package ru.veylance.client.gui;
import ru.veylance.client.util.EditableSprite;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ThemeManager;

import java.awt.Color;
import java.lang.reflect.Array;
import java.util.ArrayDeque;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fStack;

public final class ParticleEditorScreen extends Screen {
    private static final int count284 = 16;
    private static final Object state127;
    private static final float ratio552 = 672.0F;
    private static final float ratio553 = 513.0F;
    private static final float ratio554 = 51.0F;
    private static final float ratio555 = 416.0F;
    private static final float ratio556 = 26.0F;
    private static final int[] countArray15;
    private final Screen screen8;
    private final EditableSprite editableSprite1;
    private final int[] countArray16;
    private final ArrayDeque arrayDeque1;
    private final ArrayDeque arrayDeque4;
    private float ratio557;
    private float ratio558;
    private float ratio559;
    private float ratio560;
    private boolean enabled98;
    private int count285;
    private long stamp97;
    private long stamp98;
    private boolean enabled99;
    private static final float ratio561 = 23.0F;
    private static final float ratio562 = 74.0F;
    private static final float ratio563 = 474.0F;
    private static final float ratio564 = 77.0F;
    private static final float ratio565 = 153.0F;
    private static final float ratio566 = 275.0F;
    private static final float ratio567 = 334.0F;
    private static final float ratio568 = 413.0F;

    public ParticleEditorScreen(Screen screen, EditableSprite editableSprite) {
        super(Component.literal("Particle Editor"));
        this.arrayDeque1 = new ArrayDeque();
        this.arrayDeque4 = new ArrayDeque();
        this.ratio557 = 0.58F;
        this.ratio558 = 0.57F;
        this.ratio559 = 1.0F;
        this.ratio560 = 1.0F;
        this.count285 = -1;
        this.screen8 = screen;
        this.editableSprite1 = editableSprite;
        this.countArray16 = editableSprite.getArgbPixels();
        int i = ThemeManager.INSTANCE.primaryColor() | 0xFF000000;
        execStep661(this, i);
    }

    @Override
    protected void init() {
        Object instance = this;
        if (Long.compare(((ParticleEditorScreen)instance).stamp97, 0L) == 0) {
            long obj = System.nanoTime();
            ((ParticleEditorScreen)instance).stamp97 = obj;
        }
        }

    private void process82(int i) {
        execStep661(this, i);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        extractRenderStateImpl(this, graphics, i, i2, f);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent var1_arg, boolean flag) {
        Object instance = this;
        Object obj = var1_arg;
        if (Long.compare(((ParticleEditorScreen)instance).stamp98, 0L) != 0) {
            return true;
        }

        double obj2 = ((MouseButtonEvent)obj).x();
        float f = calcScalar21(instance, obj2);
        double d = ((MouseButtonEvent)obj).y();
        float f2 = calcScalar86(instance, d);
        int i = ((MouseButtonEvent)obj).button();
        boolean flag2 = evalCheck279(f, f2, 23.0F, 74.0F, 416.0F, 416.0F);
        if (flag2 && i == 2) {
            int[] obj3 = ((ParticleEditorScreen)instance).countArray16;
            int i2 = (int)((f2 - 74.0F) / 26.0F) * 16;
            int i3 = (int)((f - 23.0F) / 26.0F);
            int i4 = i2 + i3;
            int i5 = obj3[i4];
            if (i5 >>> 24 != 0) {
                execStep661(instance, i5);
                ((ParticleEditorScreen)instance).enabled98 = false;
            }

            return true;
        } else if (!flag2 || i != 1 && i != 3) {
            if (i != 1) {
                return false;
            }

            if (evalCheck279(f, f2, 632.0F, 10.0F, 30.0F, 30.0F)) {
                execStep284(instance, false);
                return true;
            }

            float obj4 = UiDrawing.width(UiDrawing.face16, "Сохранить", 11.5F);
            float f3 = 30.0F + obj4 + 14.0F;
            float f4 = 8.0F + f3;
            float f5 = 632.0F - f4;
            if (evalCheck279(f, f2, f5, 10.0F, f3, 30.0F)) {
                onCloseImpl(instance);
                return true;
            }

            float obj5 = f5 - 38.0F;
            if (evalCheck279(f, f2, obj5, 10.0F, 30.0F, 30.0F)) {
                ArrayDeque obj6 = ((ParticleEditorScreen)instance).arrayDeque4;
                ArrayDeque arrayDeque = ((ParticleEditorScreen)instance).arrayDeque1;
                execStep448(instance, obj6, arrayDeque);
                return true;
            }

            float obj7 = obj5 - 38.0F;
            if (evalCheck279(f, f2, obj7, 10.0F, 30.0F, 30.0F)) {
                ArrayDeque obj8 = ((ParticleEditorScreen)instance).arrayDeque1;
                ArrayDeque arrayDeque2 = ((ParticleEditorScreen)instance).arrayDeque4;
                execStep448(instance, obj8, arrayDeque2);
                return true;
            }

            if (evalCheck279(f, f2, 470.0F, 149.0F, 180.0F, 118.0F)) {
                ((ParticleEditorScreen)instance).count285 = -2;
                execStep31(instance, f, f2);
                ((ParticleEditorScreen)instance).enabled98 = false;
                return true;
            }

            if (evalCheck279(f, f2, 470.0F, 271.0F, 180.0F, 18.0F)) {
                ((ParticleEditorScreen)instance).count285 = -3;
                execStep498(instance, f);
                ((ParticleEditorScreen)instance).enabled98 = false;
                return true;
            }

            int obj9 = 0;

            while (true) {
                int length = Array.getLength(countArray15);
                if (obj9 >= length) {
                    if (evalCheck279(f, f2, 474.0F, 413.0F, 83.0F, 32.0F)) {
                        ((ParticleEditorScreen)instance).enabled98 = false;
                        return true;
                    } else if (evalCheck279(f, f2, 563.0F, 413.0F, 83.0F, 32.0F)) {
                        ((ParticleEditorScreen)instance).enabled98 = true;
                        return true;
                    } else {
                        return true;
                    }
                }

                float obj10 = obj9 % 6 * 29.6F;
                float f6 = 474.0F + obj10;
                float f7 = obj9 / 6 * 30;
                float f8 = 334.0F + f7;
                if (evalCheck279(f, f2, f6, f8, 24.0F, 24.0F)) {
                    float obj11 = ((ParticleEditorScreen)instance).ratio560;
                    int i6 = countArray15[obj9];
                    execStep661(instance, i6);
                    ((ParticleEditorScreen)instance).ratio560 = obj11;
                    ((ParticleEditorScreen)instance).enabled98 = false;
                    return true;
                }

                obj9++;
            }
        } else {
            execStep539(instance);
            byte b;
            if (i == 1 && !((ParticleEditorScreen)instance).enabled98) {
                b = 1;
            } else {
                b = 0;
            }

            ((ParticleEditorScreen)instance).count285 = b;
            execStep717(instance, f, f2);
            return true;
        }

        }

    @Override
    public boolean mouseDragged(MouseButtonEvent var1_arg, double d, double d2) {
        Object instance = this;
        Object obj = var1_arg;
        double d3 = ((MouseButtonEvent)obj).x();
        float f = calcScalar21(instance, d3);
        double d4 = ((MouseButtonEvent)obj).y();
        float f2 = calcScalar86(instance, d4);
        if (((ParticleEditorScreen)instance).count285 >= 0) {
            execStep717(instance, f, f2);
        } else if (((ParticleEditorScreen)instance).count285 == -2) {
            execStep31(instance, f, f2);
        } else if (((ParticleEditorScreen)instance).count285 == -3) {
            execStep498(instance, f);
        }

        return true;
        }

    @Override
    public boolean mouseReleased(MouseButtonEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        ((ParticleEditorScreen)instance).count285 = -1;
        return true;
        }

    @Override
    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        Object instance = this;
        float f = calcScalar21(instance, d);
        float f2 = calcScalar86(instance, d2);
        if (!evalCheck279(f, f2, 474.0F, 97.0F, 172.0F, 48.0F)) {
            return false;
        }

        float obj = ((ParticleEditorScreen)instance).ratio560;
        int i = d4 != 0.0 ? (!Double.isNaN(d4) && !Double.isNaN(0.0) ? Double.compare(d4, 0.0) : -1) : 0;
        float f3;
        if (i > 0) {
            f3 = 0.05F;
        } else {
            f3 = -0.05F;
        }

        float obj2 = Math.round((obj + f3) * 20.0F) / 20.0F;
        float f4 = Math.min(1.0F, obj2);
        float f5 = Math.max(0.05F, f4);
        ((ParticleEditorScreen)instance).ratio560 = f5;
        return true;
        }

    @Override
    public boolean keyPressed(KeyEvent var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (Long.compare(((ParticleEditorScreen)instance).stamp98, 0L) != 0) {
            return true;
        } else {
            boolean controlDownWithQuirk = ((KeyEvent)obj).hasControlDownWithQuirk();
            if (controlDownWithQuirk && ((KeyEvent)obj).key() == 29) {
                ArrayDeque obj2 = ((ParticleEditorScreen)instance).arrayDeque1;
                ArrayDeque arrayDeque = ((ParticleEditorScreen)instance).arrayDeque4;
                execStep448(instance, obj2, arrayDeque);
                return true;
            } else if (controlDownWithQuirk && ((KeyEvent)obj).key() == 28) {
                ArrayDeque obj3 = ((ParticleEditorScreen)instance).arrayDeque4;
                ArrayDeque arrayDeque2 = ((ParticleEditorScreen)instance).arrayDeque1;
                execStep448(instance, obj3, arrayDeque2);
                return true;
            } else if (((KeyEvent)obj).key() == 6) {
                execStep539(instance);
                Arrays.fill(((ParticleEditorScreen)instance).countArray16, 0);
                return true;
            } else if (((KeyEvent)obj).key() == 8) {
                boolean obj4 = ((ParticleEditorScreen)instance).enabled98;
                boolean flag = !obj4;
                ((ParticleEditorScreen)instance).enabled98 = flag;
                return true;
            } else {
                return ((ParticleEditorScreen)instance).evalCheck411((KeyEvent)obj);
            }
        }
        }

    @Override
    public void onClose() {
        onCloseImpl(this);
    }

    @Override
    public boolean isPauseScreen() {
        Object instance = this;
        return false;
        }

    private void lmb_extractRenderState_0() {
        Object obj = this;
        if (((ParticleEditorScreen)obj).minecraft.gui.screen() == obj) {
            Gui gui = ((ParticleEditorScreen)obj).minecraft.gui;
            Screen screen2 = ((ParticleEditorScreen)obj).screen8;
            gui.setScreen(screen2);
        }
        }

    private static Runnable resolveRunnable249(ParticleEditorScreen particleEditorScreen) {
        return makeReturn495(particleEditorScreen);
    }

    public static void extractRenderStateImpl(Object instance, Object obj, int i, int i2, float f) {
        long obj2 = System.nanoTime();
        long l = ((ParticleEditorScreen)instance).stamp97;
        float f2 = (float)(obj2 - l) / 2.6E8F;
        float f3 = Math.min(1.0F, f2);
        float f4 = f3 * f3;
        float f5 = 2.0F * f3;
        float f6 = 3.0F - f5;
        float f7 = f4 * f6;
        if (Long.compare(((ParticleEditorScreen)instance).stamp98, 0L) != 0) {
            long obj3 = ((ParticleEditorScreen)instance).stamp98;
            float f8 = (float)(obj2 - obj3) / 2.0E8F;
            float f9 = Math.min(1.0F, f8);
            int i3 = f9 != 1.0F ? (!Float.isNaN(f9) && !Float.isNaN(1.0F) ? Float.compare(f9, 1.0F) : -1) : 0;
            if (i3 >= 0) {
                if (!((ParticleEditorScreen)instance).enabled99) {
                    ((ParticleEditorScreen)instance).enabled99 = true;
                    Minecraft minecraft = ((ParticleEditorScreen)instance).minecraft;
                    Runnable task = resolveRunnable249((ParticleEditorScreen)instance);
                    minecraft.execute(task);
                }

                return;
            }

            float obj4 = f9 * f9;
            float f10 = 2.0F * f9;
            float f11 = 3.0F - f10;
            float f12 = obj4 * f11;
            float f13 = 1.0F - f12;
            f7 *= f13;
        }

        Object obj5 = state127;
        float width = ((ParticleEditorScreen)instance).width;
        float height = ((ParticleEditorScreen)instance).height;
        int i4 = (int)(166.0F * f7) << 24 | 329746;
        ((GuiShapeRenderer)obj5).render191((GuiGraphicsExtractor)obj, 0.0F, 0.0F, width, height, 0.0F, i4);
        float f14 = calcScalar79(instance);
        float f15 = calcScalar59(instance);
        float f16 = calcScalar24(instance);
        float f17 = ((GuiShapeRenderer)state127).opacity();
        Object obj6 = state127;
        float f18 = f17 * f7;
        ((GuiShapeRenderer)obj6).draw41(f18);
        ((GuiGraphicsExtractor)obj).pose().pushMatrix();
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj).pose();
        float f19 = 672.0F * f14 / 2.0F;
        float f20 = f15 + f19;
        float f21 = 513.0F * f14 / 2.0F;
        float f22 = f16 + f21;
        float f23 = (1.0F - f7) * 12.0F;
        float f24 = f22 + f23;
        matrix3x2fStack.translate(f20, f24);
        float f25 = 0.04F * f7;
        float f26 = 0.96F + f25;
        float f27 = f14 * f26;
        ((GuiGraphicsExtractor)obj).pose().scale(f27, f27);
        Matrix3x2fStack matrix3x2fStack2 = ((GuiGraphicsExtractor)obj).pose();
        float f28 = -336.0F;
        float f29 = -256.5F;
        matrix3x2fStack2.translate(f28, f29);
        double d = i;
        float f30 = calcScalar21(instance, d);
        double d2 = i2;
        float f31 = calcScalar86(instance, d2);
        execStep543(instance, obj, f30, f31);
        ((GuiGraphicsExtractor)obj).pose().popMatrix();
        ((GuiShapeRenderer)state127).draw41(f17);
    }

    public boolean evalCheck411(KeyEvent keyEvent) {
        return super.keyPressed(keyEvent);
    }

    public static void onCloseImpl(Object instance) {
        execStep284(instance, true);
    }

    public static void execStep661(Object obj, int i) {
        int obj2 = i >> 16 & 0xFF;
        int i2 = i >> 8 & 0xFF;
        int i3 = i & 0xFF;
        float[] floats = Color.RGBtoHSB(obj2, i2, i3, (float[])null);
        float f = floats[1];
        int i4 = f != 0.001F ? (!Float.isNaN(f) && !Float.isNaN(0.001F) ? Float.compare(f, 0.001F) : -1) : 0;
        if (i4 > 0) {
            float obj3 = floats[2];
            int i5 = obj3 != 0.001F ? (!Float.isNaN(obj3) && !Float.isNaN(0.001F) ? Float.compare(obj3, 0.001F) : -1) : 0;
            if (i5 > 0) {
                float obj4 = floats[0];
                ((ParticleEditorScreen)obj).ratio557 = obj4;
            }
        }

        float obj5 = floats[1];
        ((ParticleEditorScreen)obj).ratio558 = obj5;
        float f2 = floats[2];
        ((ParticleEditorScreen)obj).ratio559 = f2;
        float f3 = (i >>> 24) / 255.0F;
        float f4 = Math.max(0.05F, f3);
        ((ParticleEditorScreen)obj).ratio560 = f4;
    }

    public static void execStep31(Object obj, float f, float f2) {
        float obj2 = (f - 474.0F) / 172.0F;
        float f3 = Math.min(1.0F, obj2);
        float f4 = Math.max(0.0F, f3);
        ((ParticleEditorScreen)obj).ratio558 = f4;
        float f5 = (f2 - 153.0F) / 110.0F;
        float f6 = 1.0F - f5;
        float f7 = Math.min(1.0F, f6);
        float f8 = Math.max(0.0F, f7);
        ((ParticleEditorScreen)obj).ratio559 = f8;
    }

    public static float calcScalar21(Object obj, double d) {
        double obj2 = calcScalar59(obj);
        double d2 = d - obj2;
        double d3 = calcScalar79(obj);
        return (float)(d2 / d3);
    }

    public static float calcScalar24(Object obj) {
        float height = ((ParticleEditorScreen)obj).height;
        float f = calcScalar79(obj);
        float f2 = 513.0F * f;
        return (height - f2) / 2.0F;
    }

    public static void execStep284(Object obj, boolean flag) {
        boolean obj2 = flag;
        if (Long.compare(((ParticleEditorScreen)obj).stamp98, 0L) == 0) {
            ((ParticleEditorScreen)obj).count285 = -1;
            if (obj2) {
                EditableSprite obj3 = ((ParticleEditorScreen)obj).editableSprite1;
                int[] ints = ((ParticleEditorScreen)obj).countArray16;
                obj3.setArgbPixels(ints);
                ModuleRegistry.INSTANCE.save();
            }

            long obj4 = System.nanoTime();
            ((ParticleEditorScreen)obj).stamp98 = obj4;
        }
    }

    public static float calcScalar59(Object obj) {
        float width = ((ParticleEditorScreen)obj).width;
        float f = calcScalar79(obj);
        float f2 = 672.0F * f;
        return (width - f2) / 2.0F;
    }

    public static void execStep448(Object obj, Object obj2, Object obj3) {
        if (!((ArrayDeque)obj2).isEmpty()) {
            int[] obj4 = (int[])((ParticleEditorScreen)obj).countArray16.clone();
            ((ArrayDeque)obj3).push(obj4);
            Object obj5 = ((ArrayDeque)obj2).pop();
            int[] ints = ((ParticleEditorScreen)obj).countArray16;
            int length = Array.getLength(((ParticleEditorScreen)obj).countArray16);
            System.arraycopy(obj5, 0, ints, 0, length);
        }

    }

    public static void execStep498(Object obj, float f) {
        float obj2 = (f - 474.0F) / 172.0F;
        float f2 = Math.min(0.999F, obj2);
        float f3 = Math.max(0.0F, f2);
        ((ParticleEditorScreen)obj).ratio557 = f3;
    }

    public static float calcScalar79(Object obj) {
        float obj2 = ((ParticleEditorScreen)obj).width * 0.94F / 672.0F;
        float f = ((ParticleEditorScreen)obj).height * 0.94F / 513.0F;
        float f2 = Math.min(obj2, f);
        return Math.min(1.0F, f2) / 1.2F;
    }

    public static void execStep539(Object obj) {
        Object obj2 = obj;
        ArrayDeque arrayDeque = ((ParticleEditorScreen)obj).arrayDeque1;
        int[] ints = (int[])((ParticleEditorScreen)obj).countArray16.clone();
        arrayDeque.push(ints);

        while (((ParticleEditorScreen)obj2).arrayDeque1.size() > 64) {
            ((ParticleEditorScreen)obj2).arrayDeque1.removeLast();
        }

        ((ParticleEditorScreen)obj2).arrayDeque4.clear();
    }

    public static void execStep543(Object obj, Object obj2, float f, float f2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f3 = f;
        float f4 = f2;
        int i = ThemeManager.INSTANCE.primaryColor() | 0xFF000000;
        ((GuiShapeRenderer)state127).render191((GuiGraphicsExtractor)obj2, 0.0F, 0.0F, 672.0F, 513.0F, 14.0F, -787804908);
        UiDrawing.icon((GuiGraphicsExtractor)obj2, "spark", 14.0F, 18.0F, 14.0F, i);
        FontRenderer.Face face = UiDrawing.face16;
        String str = ((ParticleEditorScreen)obj).editableSprite1.editorTitle();
        float f5 = UiDrawing.text((GuiGraphicsExtractor)obj2, face, str, 36.0F, 25.5F, 13.0F, -218103809) + 8.0F;
        float f6 = 36.0F + f5;
        FontRenderer.Face face2 = UiDrawing.face15;
        UiDrawing.text((GuiGraphicsExtractor)obj2, face2, "16 × 16", f6, 25.5F, 10.5F, 1509949439);
        ((GuiShapeRenderer)state127).render191((GuiGraphicsExtractor)obj2, 0.0F, 50.0F, 672.0F, 1.0F, 0.0F, 268435455);
        execStep38(obj2, 632.0F, 10.0F, "x", f, f2);
        float f7 = UiDrawing.width(UiDrawing.face16, "Сохранить", 11.5F);
        float f8 = 30.0F + f7 + 14.0F;
        float f9 = 8.0F + f8;
        float f10 = 632.0F - f9;
        boolean flag = evalCheck279(f, f2, f10, 10.0F, f8, 30.0F);
        Object obj5 = state127;
        int i2;
        if (flag) {
            i2 = UiDrawing.mix(i, -1, 0.12F);
        } else {
            i2 = i;
        }

        ((GuiShapeRenderer)obj5).render191((GuiGraphicsExtractor)obj2, f10, 10.0F, f8, 30.0F, 8.0F, i2);
        float f11 = f10 + 12.0F;
        UiDrawing.icon((GuiGraphicsExtractor)obj2, "save", f11, 19.0F, 12.0F, -16052972);
        FontRenderer.Face face3 = UiDrawing.face16;
        float f12 = f10 + 30.0F;
        UiDrawing.text((GuiGraphicsExtractor)obj2, face3, "Сохранить", f12, 25.0F, 11.5F, -16052972);
        float f13 = f10 - 38.0F;
        execStep38(obj2, f13, 10.0F, "refresh", f, f2);
        float f14 = f13 - 38.0F;
        execStep38(obj2, f14, 10.0F, "reset", f, f2);
        ((GuiShapeRenderer)state127).render191((GuiGraphicsExtractor)obj2, 14.0F, 65.0F, 434.0F, 434.0F, 12.0F, -1291450355);
        ((GuiShapeRenderer)state127).render191((GuiGraphicsExtractor)obj2, 23.0F, 74.0F, 416.0F, 416.0F, 8.0F, -15592163);
        ScreenRectangle screenRectangle = ((GuiShapeRenderer)state127).resolveScreenRectangle2();
        ((GuiShapeRenderer)state127).render185((GuiGraphicsExtractor)obj2, 23.0F, 74.0F, 416.0F, 416.0F);

        for (int i3 = 0; i3 < 16; i3++) {
            for (int i4 = 0; i4 < 16; i4++) {
                if ((i4 + i3) % 2 == 1) {
                    Object obj6 = state127;
                    float f15 = i4 * 26.0F;
                    float f16 = 23.0F + f15;
                    float f17 = i3 * 26.0F;
                    float f18 = 74.0F + f17;
                    ((GuiShapeRenderer)obj6).render191((GuiGraphicsExtractor)obj4, f16, f18, 26.0F, 26.0F, 0.0F, -15262939);
                }

                int[] obj7 = ((ParticleEditorScreen)obj3).countArray16;
                int i5 = i3 * 16 + i4;
                int i6 = obj7[i5];
                if (i6 >>> 24 != 0) {
                    Object obj8 = state127;
                    float f19 = i4 * 26.0F;
                    float f20 = 23.0F + f19;
                    float f21 = i3 * 26.0F;
                    float f22 = 74.0F + f21;
                    ((GuiShapeRenderer)obj8).render191((GuiGraphicsExtractor)obj4, f20, f22, 26.0F, 26.0F, 0.0F, i6);
                }
            }
        }

        for (int i7 = 1; i7 < 16; i7++) {
            Object obj9 = state127;
            float f23 = i7 * 26.0F;
            float f24 = 23.0F + f23;
            ((GuiShapeRenderer)obj9).render191((GuiGraphicsExtractor)obj4, f24, 74.0F, 1.0F, 416.0F, 0.0F, 234881023);
            Object obj10 = state127;
            float f25 = i7 * 26.0F;
            float f26 = 74.0F + f25;
            ((GuiShapeRenderer)obj10).render191((GuiGraphicsExtractor)obj4, 23.0F, f26, 416.0F, 1.0F, 0.0F, 234881023);
        }

        int obj11 = (int)Math.floor((f - 23.0F) / 26.0F);
        int i8 = (int)Math.floor((f2 - 74.0F) / 26.0F);
        if (obj11 >= 0 && i8 >= 0 && obj11 < 16 && i8 < 16) {
            Object obj12 = state127;
            float f27 = obj11 * 26.0F;
            float f28 = 23.0F + f27;
            float f29 = i8 * 26.0F;
            float f30 = 74.0F + f29;
            boolean flag2 = ((ParticleEditorScreen)obj3).enabled98;
            int i9;
            if (flag2) {
                i9 = 1090519039;
            } else {
                int obj13 = calcNum109(obj3) & 16777215;
                i9 = 1493172224 | obj13;
            }

            ((GuiShapeRenderer)obj12).render191((GuiGraphicsExtractor)obj4, f28, f30, 26.0F, 26.0F, 0.0F, i9);
            Object obj14 = state127;
            float f31 = obj11 * 26.0F;
            float f32 = 23.0F + f31;
            float f33 = i8 * 26.0F;
            float f34 = 74.0F + f33;
            ((GuiShapeRenderer)obj14).outline((GuiGraphicsExtractor)obj4, f32, f34, 26.0F, 26.0F, 0.0F, -1, 1.5F);
        }

        ((GuiShapeRenderer)state127).draw40(screenRectangle);
        ((GuiShapeRenderer)state127).render191((GuiGraphicsExtractor)obj4, 462.0F, 65.0F, 196.0F, 434.0F, 12.0F, 150994943);
        FontRenderer.Face face4 = UiDrawing.face16;
        UiDrawing.text((GuiGraphicsExtractor)obj4, face4, "ЦВЕТ", 474.0F, 83.0F, 9.5F, 1509949439);
        int i10 = calcNum109(obj3);
        ((GuiShapeRenderer)state127).render191((GuiGraphicsExtractor)obj4, 474.0F, 101.0F, 40.0F, 40.0F, 9.0F, i10);
        FontRenderer.Face face5 = UiDrawing.face16;
        Object[] args = new Object[1];
        Integer i11 = i10 & 16777215;
        args[0] = i11;
        String str2 = String.format("#%06X", args);
        UiDrawing.text((GuiGraphicsExtractor)obj4, face5, str2, 524.0F, 113.0F, 13.0F, -218103809);
        FontRenderer.Face face6 = UiDrawing.face15;
        int i12 = Math.round(((ParticleEditorScreen)obj3).ratio560 * 100.0F);
        String str3 = ("Альфа " + i12 + "%");
        UiDrawing.text((GuiGraphicsExtractor)obj4, face6, str3, 524.0F, 130.0F, 10.0F, 1728053247);
        byte b = 43;
        byte b2 = 22;
        float f35 = b;
        float f36 = 172.0F / f35;
        float f37 = b2;
        float f38 = 110.0F / f37;

        for (int i13 = 0; i13 < b2; i13++) {
            for (int i14 = 0; i14 < b; i14++) {
                Object obj15 = state127;
                float f39 = i14 * f36;
                float f40 = 474.0F + f39;
                float f41 = i13 * f38;
                float f42 = 153.0F + f41;
                float f43 = f36 + 0.4F;
                float f44 = f38 + 0.4F;
                float f45 = ((ParticleEditorScreen)obj3).ratio557;
                float f46 = i14 + 0.5F;
                float f47 = b;
                float f48 = f46 / f47;
                float f49 = i13 + 0.5F;
                float f50 = b2;
                float f51 = f49 / f50;
                float f52 = 1.0F - f51;
                int i15 = Color.HSBtoRGB(f45, f48, f52) | 0xFF000000;
                ((GuiShapeRenderer)obj15).render191((GuiGraphicsExtractor)obj4, f40, f42, f43, f44, 0.0F, i15);
            }
        }

        float obj16 = ((ParticleEditorScreen)obj3).ratio558 * 172.0F;
        float f53 = 474.0F + obj16;
        float f54 = ((ParticleEditorScreen)obj3).ratio559;
        float f55 = (1.0F - f54) * 110.0F;
        float f56 = 153.0F + f55;
        Object obj17 = state127;
        float f57 = f53 - 4.5F;
        float f58 = f56 - 4.5F;
        ((GuiShapeRenderer)obj17).render191((GuiGraphicsExtractor)obj4, f57, f58, 9.0F, 9.0F, 4.5F, -1);
        Object obj18 = state127;
        float f59 = f53 - 3.0F;
        float f60 = f56 - 3.0F;
        int i16 = i10 | 0xFF000000;
        ((GuiShapeRenderer)obj18).render191((GuiGraphicsExtractor)obj4, f59, f60, 6.0F, 6.0F, 3.0F, i16);

        for (int i17 = 0; i17 < 86; i17++) {
            Object obj19 = state127;
            float f61 = i17 * 2;
            float f62 = 474.0F + f61;
            int i18 = Color.HSBtoRGB(i17 / 86.0F, 1.0F, 1.0F) | 0xFF000000;
            ((GuiShapeRenderer)obj19).render191((GuiGraphicsExtractor)obj4, f62, 275.0F, 2.4F, 10.0F, 0.0F, i18);
        }

        float obj20 = ((ParticleEditorScreen)obj3).ratio557 * 172.0F;
        float f63 = 474.0F + obj20;
        Object obj21 = state127;
        float f64 = f63 - 5.0F;
        ((GuiShapeRenderer)obj21).render191((GuiGraphicsExtractor)obj4, f64, 275.0F, 10.0F, 10.0F, 5.0F, -1);
        Object obj22 = state127;
        float f65 = f63 - 3.0F;
        int i19 = Color.HSBtoRGB(((ParticleEditorScreen)obj3).ratio557, 1.0F, 1.0F) | 0xFF000000;
        ((GuiShapeRenderer)obj22).render191((GuiGraphicsExtractor)obj4, f65, 277.0F, 6.0F, 6.0F, 3.0F, i19);
        ((GuiShapeRenderer)state127).render191((GuiGraphicsExtractor)obj4, 474.0F, 297.0F, 172.0F, 1.0F, 0.0F, 268435455);
        FontRenderer.Face face7 = UiDrawing.face16;
        UiDrawing.text((GuiGraphicsExtractor)obj4, face7, "ПАЛИТРА", 474.0F, 316.0F, 9.5F, 1509949439);
        int i20 = 0;

        while (true) {
            int length = Array.getLength(countArray15);
            if (i20 >= length) {
                ((GuiShapeRenderer)state127).render191((GuiGraphicsExtractor)obj4, 474.0F, 394.0F, 172.0F, 1.0F, 0.0F, 268435455);
                boolean flag4 = ((ParticleEditorScreen)obj3).enabled98;
                boolean flag5 = !flag4;
                execStep641(obj4, 474.0F, 413.0F, 83.0F, "edit", "Кисть", flag5, i, f3, f4);
                boolean flag6 = ((ParticleEditorScreen)obj3).enabled98;
                execStep641(obj4, 563.0F, 413.0F, 83.0F, "trash", "Ластик", flag6, i, f3, f4);
                return;
            }

            float obj23 = i20 % 6 * 29.6F;
            float f66 = 474.0F + obj23;
            float f67 = i20 / 6 * 30;
            float f68 = 334.0F + f67;
            int i21 = countArray15[i20] & 16777215;
            int i22 = i10 & 16777215;
            boolean flag3 = i21 == i22;
            if (flag3) {
                Object obj24 = state127;
                float f69 = f66 - 2.0F;
                float f70 = f68 - 2.0F;
                ((GuiShapeRenderer)obj24).render191((GuiGraphicsExtractor)obj4, f69, f70, 28.0F, 28.0F, 7.0F, -1);
            }

            Object obj25 = state127;
            int i23 = countArray15[i20];
            ((GuiShapeRenderer)obj25).render191((GuiGraphicsExtractor)obj4, f66, f68, 24.0F, 24.0F, 6.0F, i23);
            if (!flag3 && evalCheck279(f3, f4, f66, f68, 24.0F, 24.0F)) {
                ((GuiShapeRenderer)state127).render191((GuiGraphicsExtractor)obj4, f66, f68, 24.0F, 24.0F, 6.0F, 587202559);
            }

            i20++;
        }

    }

    public static float calcScalar86(Object obj, double d) {
        double obj2 = calcScalar24(obj);
        double d2 = d - obj2;
        double d3 = calcScalar79(obj);
        return (float)(d2 / d3);
    }

    public static boolean evalCheck279(float f, float f2, float f3, float f4, float f5, float f6) {
        int obj = f != f3 ? (!Float.isNaN(f) && !Float.isNaN(f3) ? Float.compare(f, f3) : -1) : 0;
        if (obj < 0) {
            return false;
        }

        int obj2 = f2 != f4 ? (!Float.isNaN(f2) && !Float.isNaN(f4) ? Float.compare(f2, f4) : -1) : 0;
        if (obj2 < 0) {
            return false;
        }

        float obj3 = f3 + f5;
        int i = f != obj3 ? (!Float.isNaN(f) && !Float.isNaN(obj3) ? Float.compare(f, obj3) : 1) : 0;
        if (i >= 0) {
            return false;
        }

        float obj4 = f4 + f6;
        int i2 = f2 != obj4 ? (!Float.isNaN(f2) && !Float.isNaN(obj4) ? Float.compare(f2, obj4) : 1) : 0;
        return i2 < 0;
    }

    public static void execStep717(Object obj, float f, float f2) {
        int obj2 = (int)Math.floor((f - 23.0F) / 26.0F);
        int i = (int)Math.floor((f2 - 74.0F) / 26.0F);
        if (obj2 >= 0 && i >= 0 && obj2 < 16 && i < 16) {
            int[] obj3 = ((ParticleEditorScreen)obj).countArray16;
            int i2 = i * 16 + obj2;
            int i3 = ((ParticleEditorScreen)obj).count285;
            int i4;
            if (i3 == 1) {
                i4 = calcNum109(obj);
            } else {
                i4 = 0;
            }

            obj3[i2] = i4;
        }
    }

    public static void execStep38(Object obj, float f, float f2, Object obj2, float f3, float f4) {
        Object obj3 = state127;
        boolean flag = evalCheck279(f3, f4, f, f2, 30.0F, 30.0F);
        int i;
        if (flag) {
            i = 352321535;
        } else {
            i = 234881023;
        }

        ((GuiShapeRenderer)obj3).render191((GuiGraphicsExtractor)obj, f, f2, 30.0F, 30.0F, 7.0F, i);
        float f5 = f + 8.5F;
        float f6 = f2 + 8.5F;
        UiDrawing.icon((GuiGraphicsExtractor)obj, (String)obj2, f5, f6, 13.0F, -637534209);
    }

    public static int calcNum109(Object obj) {
        int obj2 = (Math.round(((ParticleEditorScreen)obj).ratio560 * 255.0F) & 0xFF) << 24;
        float f = ((ParticleEditorScreen)obj).ratio557;
        float f2 = ((ParticleEditorScreen)obj).ratio558;
        float f3 = ((ParticleEditorScreen)obj).ratio559;
        int i = Color.HSBtoRGB(f, f2, f3) & 16777215;
        return obj2 | i;
    }

    public static void execStep641(
        Object obj, float f, float f2, float f3, Object obj2, Object obj3, boolean flag, int i, float f4, float f5
    ) {
        boolean obj4 = flag;
        int i2 = i;
        Object obj5 = state127;
        int i3;
        if (obj4) {
            int obj6 = i & 16777215;
            i3 = 687865856 | obj6;
        } else if (evalCheck279(f4, f5, f, f2, f3, 32.0F)) {
            i3 = 285212671;
        } else {
            i3 = 184549375;
        }

        ((GuiShapeRenderer)obj5).render191((GuiGraphicsExtractor)obj, f, f2, f3, 32.0F, 8.0F, i3);
        if (obj4) {
            Object obj7 = state127;
            int minValue = Integer.MIN_VALUE;
            int i4 = i & 16777215;
            int i5 = minValue | i4;
            ((GuiShapeRenderer)obj7).outline((GuiGraphicsExtractor)obj, f, f2, f3, 32.0F, 8.0F, i5, 1.0F);
        }

        FontRenderer.Face obj8;
        if (obj4) {
            obj8 = UiDrawing.face16;
        } else {
            obj8 = UiDrawing.face15;
        }

        float obj9 = UiDrawing.width(obj8, (String)obj3, 11.0F);
        float f6 = 19.0F + obj9;
        float f7 = (f3 - f6) / 2.0F;
        float f8 = f + f7;
        if (!obj4) {
            i2 = -1493172225;
        }

        float obj10 = f2 + 9.5F;
        UiDrawing.icon((GuiGraphicsExtractor)obj, (String)obj2, f8, obj10, 13.0F, i2);
        float f9 = f8 + 19.0F;
        float f10 = f2 + 16.0F;
        UiDrawing.text((GuiGraphicsExtractor)obj, obj8, (String)obj3, f9, f10, 11.0F, i2);
    }

    public static Runnable makeReturn495(ParticleEditorScreen particleEditorScreen) {
        return () -> { ParticleEditorScreen.writeValue857(particleEditorScreen); };
    }

    public static void writeValue857(ParticleEditorScreen particleEditorScreen) {
        particleEditorScreen.lmb_extractRenderState_0();
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        state127 = instance;
        int[] ints = new int[]{-1, -3281153, -9586689, -11568129, -13676593, -5796870, -757066, -39296, -19129, -11413, -9508952, -16777216};
        countArray15 = ints;
    }

}
