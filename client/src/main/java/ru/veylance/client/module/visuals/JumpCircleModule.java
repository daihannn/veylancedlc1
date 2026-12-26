package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModulePreviewSelection;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.gui.RingEffectRenderer;
import ru.veylance.client.gui.ScreenDistortionRenderer;
import ru.veylance.client.module.SliderSetting;

import java.util.ArrayDeque;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import ru.veylance.client.util.RecordSupport;

public final class JumpCircleModule extends ClientModule {
    private static final int count1135 = 16;
    private static final long stamp447 = 1100000000L;
    private static final float ratio1496 = 1.9F;
    private final ChoiceSetting choiceSetting18 = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", List.of("Blur", "Distortion"), "Blur"));
    private final SliderSetting sliderSetting41 = (SliderSetting)this.addSetting(new SliderSetting("strength", "Distortion strength", 10, 300, 10, 100, "%"));
    private final SliderSetting sliderSetting42 = (SliderSetting)this.addSetting(new SliderSetting("width", "Line width", 30, 300, 10, 100, "%"));
    private final SliderSetting sliderSetting43 = (SliderSetting)this.addSetting(new SliderSetting("brightness", "Ring brightness", 0, 300, 10, 100, "%"));
    private final ArrayDeque arrayDeque16 = new ArrayDeque();
    private boolean enabled459 = true;
    private long stamp448;
    private Object state545;

    public JumpCircleModule() {
        super("jumpcircle", "JumpCircle", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(210, 260);
        this.sliderSetting41.setVisibility(makeBooleanSupplier66(this));
        this.sliderSetting42.setVisibility(makeBooleanSupplier67(this));
        this.sliderSetting43.setVisibility(makeBooleanSupplier68(this));
    }

    @Override
    public void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (mc.level != this.state545) {
            this.state545 = mc.level;
            this.arrayDeque16.clear();
        }

        if (player != null) {
            boolean obj = player.onGround();
            boolean flag = this.enabled459 && !obj && player.getDeltaMovement().y > 0.05;
            this.enabled459 = obj;
            if (flag && !player.isSpectator() && !player.isPassenger() && !player.isInWater() && !player.onClimbable()) {
                this.arrayDeque16.addLast(new JumpCircleModule.Circle(player.getX(), player.yOld, player.getZ(), System.nanoTime()));

                while (this.arrayDeque16.size() > 16) {
                    this.arrayDeque16.removeFirst();
                }
            }
        }
    }

    public void process304(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()) {
            long obj = System.nanoTime();
            LocalPlayer player = Minecraft.getInstance().player;
            if (ModulePreviewSelection.isSelectedAndVisible(this) && player != null && obj - this.stamp448 > 1300000000L) {
                this.stamp448 = obj;
                this.arrayDeque16.addLast(new JumpCircleModule.Circle(player.getX(), player.getY(), player.getZ(), obj));
            }

            while (!this.arrayDeque16.isEmpty() && obj - ((JumpCircleModule.Circle)this.arrayDeque16.peekFirst()).start() >= 1100000000L) {
                this.arrayDeque16.removeFirst();
            }

            if (!this.arrayDeque16.isEmpty()) {
                Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
                int i = RenderColors.mix(this.getColors()[0], 16777215, 0.2F);
                float[] floats = new float[this.arrayDeque16.size() * 12];
                float[] floats2 = new float[this.arrayDeque16.size() * 8];
                int[] ints = new int[this.arrayDeque16.size() * 4];
                int i2 = 0;

                for (JumpCircleModule.Circle circle : (Iterable<JumpCircleModule.Circle>)(Object)(this.arrayDeque16)) {
                    float obj2 = (float)(obj - circle.start()) / 1.1E9F;
                    float f = 1.9F * Math.max(0.03F, 1.0F - (1.0F - obj2) * (1.0F - obj2));
                    float f2 = Math.min(1.0F, obj2 / 0.3F);
                    float f3 = f2 * f2 * (3.0F - 2.0F * f2) * (float)Math.pow(1.0F - obj2, 1.3);
                    i2 = RingEffectRenderer.appendOrientedQuad(
                        floats,
                        floats2,
                        ints,
                        i2,
                        (float)(circle.x() - pos.x),
                        (float)(circle.y() + 0.02 - pos.y),
                        (float)(circle.z() - pos.z),
                        1.0F,
                        0.0F,
                        0.0F,
                        0.0F,
                        0.0F,
                        1.0F,
                        f,
                        obj2,
                        RenderColors.withOpacity(f3, i)
                    );
                }

                if (!"Distortion".equals(this.choiceSetting18.getValue())) {
                    RingEffectRenderer.submitBlurredRing(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), floats, floats2, ints, i2);
                } else {
                    int obj3 = Math.max(0, this.arrayDeque16.size() - 4);
                    int i3 = 0;

                    for (JumpCircleModule.Circle circle2 : (Iterable<JumpCircleModule.Circle>)(Object)(this.arrayDeque16)) {
                        if (i3++ >= obj3) {
                            float obj5 = (float)(obj - circle2.start()) / 1.1E9F;
                            float f5 = 1.9F * Math.max(0.03F, 1.0F - (1.0F - obj5) * (1.0F - obj5)) * 0.62F;
                            float f4 = Math.min(1.0F, obj5 / 0.2F) * (float)Math.pow(1.0F - obj5, 1.1) * 1.6F * this.sliderSetting41.getValue().intValue() / 100.0F;
                            ScreenDistortionRenderer.ring(
                                circle2.x(),
                                circle2.y(),
                                circle2.z(),
                                f5,
                                (0.22 + 0.25 * obj5) * this.sliderSetting42.getValue().intValue() / 100.0,
                                f4,
                                this.sliderSetting43.getValue().intValue() / 100.0F
                            );
                        }
                    }

                    float obj4 = this.sliderSetting43.getValue().intValue() / 100.0F;
                    if (obj4 > 0.01F) {
                        for (int i4 = 0; i4 < i2; i4++) {
                            int obj6 = Math.min(255, Math.round((ints[i4] >>> 24) * obj4 * 0.6F));
                            ints[i4] = obj6 << 24 | ints[i4] & 16777215;
                        }

                        RingEffectRenderer.submitRing(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), floats, floats2, ints, i2);
                    }
                }
            }
        }
    }

    private boolean lmb_new_2() {
        return "Distortion".equals(this.choiceSetting18.getValue());
    }

    private boolean lmb_new_1() {
        return "Distortion".equals(this.choiceSetting18.getValue());
    }

    private boolean lmb_new_0() {
        return "Distortion".equals(this.choiceSetting18.getValue());
    }

    public static BooleanSupplier makeBooleanSupplier66(JumpCircleModule jumpCircleModule) {
        return () -> JumpCircleModule.readValue115(jumpCircleModule);
    }

    public static BooleanSupplier makeBooleanSupplier67(JumpCircleModule jumpCircleModule) {
        return () -> JumpCircleModule.readValue116(jumpCircleModule);
    }

    public static BooleanSupplier makeBooleanSupplier68(JumpCircleModule jumpCircleModule) {
        return () -> JumpCircleModule.readValue117(jumpCircleModule);
    }

    public static boolean readValue115(JumpCircleModule jumpCircleModule) {
        return jumpCircleModule.lmb_new_0();
    }

    public static boolean readValue116(JumpCircleModule jumpCircleModule) {
        return jumpCircleModule.lmb_new_1();
    }

    public static boolean readValue117(JumpCircleModule jumpCircleModule) {
        return jumpCircleModule.lmb_new_2();
    }

    public record Circle(double x, double y, double z, long start) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, JumpCircleModule.Circle.class, "x;y;z;start", "1:x\n1:y\n1:z\n1:start");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, JumpCircleModule.Circle.class, "x;y;z;start", "1:x\n1:y\n1:z\n1:start");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, JumpCircleModule.Circle.class, "x;y;z;start", "1:x\n1:y\n1:z\n1:start");
        }
    }

}
