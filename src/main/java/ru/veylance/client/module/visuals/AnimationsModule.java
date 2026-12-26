package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.MultiSelectSetting;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.chat.GuiMessage.Line;
import org.joml.Matrix3x2f;
import ru.veylance.client.util.RecordSupport;

public final class AnimationsModule extends ClientModule {
    private final BooleanSetting inventorySetting = new BooleanSetting("inventory", "Inventory", true);
    private final BooleanSetting tabSetting = new BooleanSetting("tab", "Tab", true);
    private final BooleanSetting chatSetting = new BooleanSetting("chat", "Chat", true);
    private final BooleanSetting perspectiveSetting = new BooleanSetting("perspective", "F5", true);
    private final MultiSelectSetting partsSetting = (MultiSelectSetting)this.addSetting(
        new MultiSelectSetting("parts", "Animate", List.of(this.inventorySetting, this.tabSetting, this.chatSetting, this.perspectiveSetting))
    );
    private static Screen screen9;
    private static long stamp400;
    private static float ratio1339;
    private static long stamp401;
    private static CameraType cameraType1;
    private static long stamp402;
    private static boolean enabled434;
    private static boolean enabled435;
    private static float ratio1340 = 1.0F;
    private static float ratio1341;
    private static float ratio1342;
    private static float ratio1343 = 1.0F;
    private static final float ratio1344 = 0.36F;
    private static final float ratio1345 = 0.2F;
    private static Screen screen10;
    private static long stamp403;
    private static long stamp404;
    private static String label394 = "";
    private static final Map table91;
    private static CameraType cameraType2;

    public AnimationsModule() {
        super("animations", "Animations", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
    }

    private static AnimationsModule active() {
        AnimationsModule obj = ModuleRegistry.INSTANCE == null ? null : (AnimationsModule)ModuleRegistry.INSTANCE.getByClass(AnimationsModule.class);
        return obj != null && obj.isEnabled() && !ModuleSuspension.isSuspended() ? obj : null;
    }

    public static boolean check293() {
        return active() != null;
    }

    public static void render166(GuiGraphicsExtractor graphics, Screen screen) {
        long obj = System.nanoTime();
        if (screen != screen9) {
            screen9 = screen;
            stamp400 = obj;
        }

        enabled434 = false;
        enabled435 = false;
        AnimationsModule animationsModule = active();
        if (animationsModule != null && screen != null) {
            float obj2 = (float)(obj - stamp400) / 1.0E9F;
            if (screen instanceof AbstractContainerScreen && animationsModule.inventorySetting.getValue() && !(obj2 >= 0.36F)) {
                float obj3 = Math.min(1.0F, obj2 / 0.36F);
                float f = obj3 - 1.0F;
                float f2 = 1.0F + 2.25F * f * f * f + 1.25F * f * f;
                ratio1340 = 0.82F + 0.18F * f2;
                ratio1342 = (1.0F - f2) * -6.0F;
                ratio1341 = (1.0F - Math.min(1.0F, obj3 * 1.4F)) * -14.0F;
                ratio1343 = obj3 * obj3 * (3.0F - 2.0F * obj3);
                enabled434 = true;
            }
        }
    }

    public static void process268(Screen screen) {
        AnimationsModule obj = active();
        if (obj != null && obj.inventorySetting.getValue() && screen instanceof AbstractContainerScreen) {
            screen10 = screen;
            stamp403 = System.nanoTime();
        }
    }

    public static void render168(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Screen obj = screen10;
        if (obj != null) {
            Minecraft minecraft = Minecraft.getInstance();
            float f = (float)(System.nanoTime() - stamp403) / 1.0E9F / 0.2F;
            if (!(f >= 1.0F) && minecraft.gui.screen() == null && minecraft.level != null) {
                float obj2 = f * f;
                ratio1340 = 1.0F - 0.12F * obj2;
                ratio1342 = 4.0F * obj2;
                ratio1341 = 18.0F * obj2;
                ratio1343 = 1.0F - f * (2.0F - f);
                enabled434 = true;
                enabled435 = false;

                try {
                    obj.extractRenderStateWithTooltipAndSubtitles(graphics, -10000, -10000, deltaTracker.getGameTimeDeltaPartialTick(true));
                } catch (RuntimeException failure) {
                    screen10 = null;
                } finally {
                    render169(graphics);
                }
            } else {
                screen10 = null;
            }
        }
    }

    public static boolean check292() {
        return enabled434 && !enabled435;
    }

    public static float compute194() {
        return ratio1343;
    }

    public static void render170(GuiGraphicsExtractor graphics) {
        if (enabled434 && !enabled435) {
            float obj = graphics.guiWidth() / 2.0F;
            float f = graphics.guiHeight() / 2.0F;
            graphics.pose().pushMatrix();
            graphics.pose().translate(obj, f + ratio1341);
            graphics.pose().rotate((float)Math.toRadians(ratio1342));
            graphics.pose().scale(ratio1340, ratio1340);
            graphics.pose().translate(-obj, -f);
            enabled435 = true;
        }
    }

    public static void render169(GuiGraphicsExtractor graphics) {
        if (enabled435) {
            graphics.pose().popMatrix();
        }

        enabled435 = false;
        enabled434 = false;
    }

    public static Matrix3x2f resolveMatrix3x2f(GuiGraphicsExtractor graphics) {
        return enabled435 ? new Matrix3x2f(graphics.pose()) : null;
    }

    public static Float compute195(boolean flag) {
        AnimationsModule obj = active();
        if (obj != null && obj.tabSetting.getValue()) {
            long obj2 = System.nanoTime();
            float f = stamp401 == 0L ? 0.016666668F : Math.min(0.1F, (float)(obj2 - stamp401) / 1.0E9F);
            stamp401 = obj2;
            ratio1339 = ratio1339 + ((flag ? 1 : 0) - ratio1339) * (1.0F - (float)Math.exp(-f * 14.0F));
            if (!flag && ratio1339 < 0.01F) {
                ratio1339 = 0.0F;
            }

            return ratio1339;
        } else {
            return null;
        }
    }

    private static boolean check291() {
        AnimationsModule obj = active();
        return obj != null && obj.chatSetting.getValue();
    }

    public static float compute192(Screen screen) {
        if (check291() && screen == screen9) {
            float obj = Math.min(1.0F, (float)(System.nanoTime() - stamp400) / 1.0E9F / 0.24F);
            float f = 1.0F - (1.0F - obj) * (1.0F - obj) * (1.0F - obj);
            return (1.0F - f) * 18.0F;
        } else {
            return 0.0F;
        }
    }

    public static void process266(String str) {
        if (check291()) {
            stamp404 = System.nanoTime();
            label394 = str == null ? "" : str;
        }
    }

    public static void render167(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (stamp404 != 0L) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.gui.screen() instanceof ChatScreen) {
                stamp404 = 0L;
            } else {
                float obj = (float)(System.nanoTime() - stamp404) / 1.0E9F / 0.2F;
                if (obj >= 1.0F) {
                    stamp404 = 0L;
                } else {
                    float obj2 = obj * obj;
                    int i = Math.round((1.0F - obj2) * 255.0F);
                    int i2 = graphics.guiHeight();
                    int i3 = graphics.guiWidth();
                    graphics.pose().pushMatrix();
                    graphics.pose().translate(0.0F, obj2 * 18.0F);
                    int backgroundColor = minecraft.options.getBackgroundColor(Integer.MIN_VALUE);
                    int i4 = Math.round((backgroundColor >>> 24) * (1.0F - obj2));
                    graphics.fill(2, i2 - 14, i3 - 2, i2 - 2, i4 << 24 | backgroundColor & 16777215);
                    if (!label394.isEmpty()) {
                        graphics.text(minecraft.font, label394, 4, i2 - 12, i << 24 | 14737632, true);
                    }

                    graphics.pose().popMatrix();
                }
            }
        }
    }

    public static float[] compute193(Line line) {
        if (line != null && check291()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            int i = minecraft.gui.hud.getGuiTicks() - line.addedTime();
            Long l2 = (Long)table91.get(line.parent());
            if (l2 == null) {
                l2 = i <= 3 ? l : 0L;
                table91.put(line.parent(), l2);
            }

            float obj = l2 == 0L ? 1.0F : Math.min(1.0F, (float)(l - l2) / 1.0E9F / 0.32F);
            float f5 = 1.0F - (1.0F - obj) * (1.0F - obj) * (1.0F - obj) * (1.0F - obj);
            float f = -(1.0F - f5) * 52.0F;
            float f2 = f5;
            if (!(minecraft.gui.screen() instanceof ChatScreen)) {
                float gameTimeDeltaPartialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);
                float f3 = fade(i + gameTimeDeltaPartialTick);
                float f4 = fade(i);
                if (f4 > 0.001F) {
                    f2 = f5 * Math.min(1.5F, f3 / f4);
                }

                float obj2 = 1.0F - f3;
                f -= obj2 * obj2 * 40.0F;
            }

            return new float[]{f, f2};
        } else {
            return null;
        }
    }

    private static float fade(float f) {
        float obj = Math.max(0.0F, Math.min(1.0F, (1.0F - f / 200.0F) * 10.0F));
        return obj * obj;
    }

    public static void process267() {
        CameraType cameraType = Minecraft.getInstance().options.getCameraType();
        if (cameraType != cameraType1) {
            if (cameraType1 != null) {
                cameraType2 = cameraType1;
                stamp402 = System.nanoTime();
            }

            cameraType1 = cameraType;
        }
    }

    public static void reset32() {
        cameraType1 = Minecraft.getInstance().options.getCameraType();
        cameraType2 = null;
    }

    public static AnimationsModule.Transition resolveTransition() {
        AnimationsModule obj = active();
        if (obj != null && obj.perspectiveSetting.getValue() && cameraType2 != null && cameraType1 != null) {
            float obj2 = (float)(System.nanoTime() - stamp402) / 1.0E9F / 0.42F;
            if (obj2 >= 1.0F) {
                return null;
            }

            float obj3 = obj2 < 0.5F ? 4.0F * obj2 * obj2 * obj2 : 1.0F - (float)Math.pow(-2.0F * obj2 + 2.0F, 3.0) / 2.0F;
            return new AnimationsModule.Transition(cameraType2, cameraType1, obj3);
        } else {
            return null;
        }
    }

    static {
        WeakHashMap weakHashMap = new WeakHashMap();
        table91 = weakHashMap;
    }

    public record Transition(CameraType from, CameraType to, float progress) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, AnimationsModule.Transition.class, "from;to;progress", "1:from\n1:to\n1:progress");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, AnimationsModule.Transition.class, "from;to;progress", "1:from\n1:to\n1:progress");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, AnimationsModule.Transition.class, "from;to;progress", "1:from\n1:to\n1:progress");
        }
    }
}
