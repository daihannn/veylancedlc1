package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleCategory;

import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import ru.veylance.client.util.RecordSupport;

public final class FreeLookModule extends ClientModule {
    private static final float ratio1466 = 0.36F;
    private static final float ratio1467 = 0.38F;
    private final KeyBindSetting keyBindSetting4 = (KeyBindSetting)this.addSetting(new KeyBindSetting("lookBind", "Bind"));
    private final ChoiceSetting choiceSetting14 = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", List.of("Hold", "Toggle"), "Hold"));
    private static FreeLookModule freeLookModule1;
    private boolean enabled455;
    private boolean enabled456;
    private CameraType cameraType4;
    private float ratio1468;
    private float ratio1469;
    private long stamp439;
    private float ratio1470;
    private float ratio1471;
    private float ratio1472;
    private float ratio1473;
    private float ratio1474;
    private float ratio1475;
    private float ratio1476;
    private float ratio1477;
    private float ratio1478;
    private float ratio1479;

    public FreeLookModule() {
        super("freelook", "FreeLook", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        freeLookModule1 = this;
    }

    @Override
    protected void onDisable() {
        this.stop(Minecraft.getInstance());
    }

    public void update194(Minecraft mc, int i, int i2) {
        if (this.isEnabled() && this.keyBindSetting4.getKeyCode() >= 0 && i == this.keyBindSetting4.getKeyCode()) {
            boolean obj = "Hold".equals(this.choiceSetting14.getValue());
            if (i2 == 1 && KeybindNames.isValidBind(i)) {
                if (this.enabled455 && !obj) {
                    this.stop(mc);
                } else if (!this.enabled455 && mc.player != null && mc.gui.screen() == null) {
                    this.start(mc, mc.player);
                }
            } else if (i2 == 0 && obj) {
                this.stop(mc);
            }
        }
    }

    private void start(Minecraft mc, LocalPlayer player) {
        float obj;
        float f;
        float f2;
        if (this.enabled456 && this.cameraType4 != null) {
            obj = this.ratio1477;
            f = this.ratio1478;
            f2 = this.ratio1479;
        } else {
            this.cameraType4 = mc.options.getCameraType();
            float yRot = player.getYRot();
            float xRot = player.getXRot();
            obj = this.cameraType4.isMirrored() ? yRot + 180.0F : yRot;
            f = this.cameraType4.isMirrored() ? -xRot : xRot;
            f2 = this.cameraType4.isFirstPerson() ? 0.0F : 1.0F;
        }

        this.ratio1468 = player.getYRot();
        this.ratio1469 = player.getXRot();
        if (this.cameraType4 == CameraType.THIRD_PERSON_FRONT) {
            this.ratio1468 += 180.0F;
            this.ratio1469 = -this.ratio1469;
        }

        this.enabled455 = true;
        this.enabled456 = false;
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        AnimationsModule.reset32();
        if (AnimationsModule.check293()) {
            this.ratio1474 = Mth.wrapDegrees(obj - this.ratio1468);
            this.ratio1475 = f - this.ratio1469;
            this.ratio1473 = f2;
            float f3 = interpolate31(Math.abs(1.0F - this.ratio1473), this.ratio1474, this.ratio1475);
            this.stamp439 = System.nanoTime();
            this.ratio1470 = f3 < 0.01F ? 0.0F : interpolate30(0.36F, f3);
            this.ratio1477 = obj;
            this.ratio1478 = f;
            this.ratio1479 = f2;
        } else {
            this.ratio1474 = 0.0F;
            this.ratio1475 = 0.0F;
            this.ratio1473 = 1.0F;
            this.ratio1470 = 0.0F;
            this.ratio1477 = this.ratio1468;
            this.ratio1478 = this.ratio1469;
            this.ratio1479 = 1.0F;
        }
    }

    private void stop(Minecraft mc) {
        if (!this.enabled455) {
            if (this.enabled456 && !AnimationsModule.check293()) {
                this.update193(mc);
            }
        } else {
            long obj = System.nanoTime();
            float[] floats = this.interpolate29(obj);
            this.enabled455 = false;
            if (AnimationsModule.check293()
                && mc.player != null
                && mc.level != null
                && this.cameraType4 != null
                && mc.options.getCameraType() == CameraType.THIRD_PERSON_BACK) {
                float yRot = mc.player.getYRot();
                float xRot = mc.player.getXRot();
                float f = this.cameraType4.isMirrored() ? yRot + 180.0F : yRot;
                float f2 = this.cameraType4.isMirrored() ? -xRot : xRot;
                float f3 = this.cameraType4.isFirstPerson() ? 0.0F : 1.0F;
                float f4 = Mth.wrapDegrees(f - floats[0]);
                float f5 = f2 - floats[1];
                float f6 = interpolate31(Math.abs(floats[2] - f3), f4, f5);
                if (f6 < 0.01F) {
                    this.update193(mc);
                } else {
                    this.enabled456 = true;
                    this.ratio1471 = this.ratio1477 = floats[0];
                    this.ratio1472 = this.ratio1478 = floats[1];
                    this.ratio1473 = this.ratio1479 = floats[2];
                    this.ratio1476 = floats[0] + f4;
                    this.stamp439 = obj;
                    this.ratio1470 = interpolate30(0.38F, f6);
                }
            } else {
                this.update193(mc);
            }
        }
    }

    private void update193(Minecraft mc) {
        this.enabled456 = false;
        this.ratio1470 = 0.0F;
        if (this.cameraType4 != null && mc.options != null && mc.options.getCameraType() == CameraType.THIRD_PERSON_BACK) {
            mc.options.setCameraType(this.cameraType4);
            AnimationsModule.reset32();
        }

        this.cameraType4 = null;
    }

    private float[] interpolate29(long l) {
        if (AnimationsModule.check293() && !(this.ratio1470 <= 0.0F)) {
            float obj = Math.clamp((float)(l - this.stamp439) / 1.0E9F / this.ratio1470, 0.0F, 1.0F);
            if (obj >= 1.0F) {
                return new float[]{this.ratio1468, this.ratio1469, 1.0F};
            }

            float obj2 = easeOutCubic(obj);
            return new float[]{this.ratio1468 + this.ratio1474 * (1.0F - obj2), Mth.clamp(this.ratio1469 + this.ratio1475 * (1.0F - obj2), -90.0F, 90.0F), Mth.lerp(obj2, this.ratio1473, 1.0F)};
        } else {
            return new float[]{this.ratio1468, this.ratio1469, 1.0F};
        }
    }

    public static float easeOutCubic(float f) {
        float obj = 1.0F - Math.clamp(f, 0.0F, 1.0F);
        return 1.0F - obj * obj * obj;
    }

    public static float smoothStep(float f) {
        float obj = Math.clamp(f, 0.0F, 1.0F);
        return obj * obj * (3.0F - 2.0F * obj);
    }

    public static float unwrapNext(float f, float f2) {
        return f + Mth.wrapDegrees(f2 - f);
    }

    private static float interpolate31(float f, float f2, float f3) {
        return Math.max(f, Math.min(1.0F, (float)Math.hypot(f2, f3) / 90.0F));
    }

    private static float interpolate30(float f, float f2) {
        return f * (0.45F + 0.55F * Math.clamp(f2, 0.0F, 1.0F));
    }

    public static void process294() {
        FreeLookModule obj = freeLookModule1;
        if (obj != null && (obj.enabled455 || obj.enabled456)) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null && minecraft.level != null) {
                if (minecraft.options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
                    obj.enabled455 = false;
                    obj.enabled456 = false;
                    obj.cameraType4 = null;
                    obj.ratio1470 = 0.0F;
                } else {
                    if (obj.enabled455 && (!obj.isEnabled() || "Hold".equals(obj.choiceSetting14.getValue()) && !minecraft.isWindowActive())) {
                        obj.stop(minecraft);
                    }

                    if (obj.enabled456) {
                        if (!AnimationsModule.check293()) {
                            obj.update193(minecraft);
                            return;
                        }

                        float obj2 = (float)(System.nanoTime() - obj.stamp439) / 1.0E9F;
                        if (obj.ratio1470 <= 0.0F || obj2 >= obj.ratio1470) {
                            obj.update193(minecraft);
                        }
                    }
                }
            } else {
                obj.enabled455 = false;
                obj.update193(minecraft);
            }
        }
    }

    public static FreeLookModule.Pose resolvePose5(float f, float f2, float f3) {
        FreeLookModule obj = freeLookModule1;
        if (obj != null && (obj.enabled455 || obj.enabled456)) {
            long obj2 = System.nanoTime();
            if (obj.enabled455) {
                if (AnimationsModule.check293() && !(obj.ratio1470 <= 0.0F)) {
                    float obj4 = (float)(obj2 - obj.stamp439) / 1.0E9F / obj.ratio1470;
                    if (obj4 >= 1.0F) {
                        obj.ratio1470 = 0.0F;
                        obj.ratio1477 = obj.ratio1468;
                        obj.ratio1478 = obj.ratio1469;
                        obj.ratio1479 = 1.0F;
                        return null;
                    }

                    float obj5 = easeOutCubic(obj4);
                    float f12 = obj.ratio1468 + obj.ratio1474 * (1.0F - obj5);
                    float f13 = Mth.clamp(obj.ratio1469 + obj.ratio1475 * (1.0F - obj5), -90.0F, 90.0F);
                    float f14 = Mth.lerp(obj5, obj.ratio1473, 1.0F);
                    obj.ratio1477 = f12;
                    obj.ratio1478 = f13;
                    obj.ratio1479 = f14;
                    float f15 = f14 * f3;
                    if (obj.ratio1473 > 0.1F) {
                        f15 += f3 * 0.15F * (Math.min(180.0F, Math.abs(obj.ratio1474)) / 180.0F) * (float)Math.sin(Math.PI * obj5);
                    }

                    return new FreeLookModule.Pose(f12, f13, f15, obj.ratio1473 > 0.5F);
                } else {
                    obj.ratio1477 = obj.ratio1468;
                    obj.ratio1478 = obj.ratio1469;
                    obj.ratio1479 = 1.0F;
                    return null;
                }
            } else {
                if (obj.cameraType4 == null) {
                    return null;
                }

                float obj3 = obj.ratio1470 <= 0.0F ? 1.0F : Math.clamp((float)(obj2 - obj.stamp439) / 1.0E9F / obj.ratio1470, 0.0F, 1.0F);
                float f4 = smoothStep(obj3);
                float f5 = obj.cameraType4.isMirrored() ? f + 180.0F : f;
                float f6 = obj.cameraType4.isMirrored() ? -f2 : f2;
                float f7 = obj.cameraType4.isFirstPerson() ? 0.0F : 1.0F;
                obj.ratio1476 = unwrapNext(obj.ratio1476, f5);
                float f8 = Mth.lerp(f4, obj.ratio1471, obj.ratio1476);
                float f9 = Mth.clamp(Mth.lerp(f4, obj.ratio1472, f6), -90.0F, 90.0F);
                float f10 = Mth.lerp(f4, obj.ratio1473, f7);
                obj.ratio1477 = f8;
                obj.ratio1478 = f9;
                obj.ratio1479 = f10;
                float f11 = f10 * f3;
                if (obj.ratio1473 > 0.1F && f7 > 0.1F) {
                    f11 += f3 * 0.15F * (Math.min(180.0F, Math.abs(obj.ratio1476 - obj.ratio1471)) / 180.0F) * (float)Math.sin(Math.PI * f4);
                }

                return new FreeLookModule.Pose(f8, f9, f11, obj.ratio1473 > 0.5F && f7 > 0.5F);
            }
        } else {
            return null;
        }
    }

    public static boolean isValid26(double d, double d2) {
        FreeLookModule obj = freeLookModule1;
        if (obj != null && obj.enabled455) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null && obj.isEnabled()) {
                obj.ratio1468 += (float)d * 0.15F;
                obj.ratio1469 = Mth.clamp(obj.ratio1469 + (float)d2 * 0.15F, -90.0F, 90.0F);
                return true;
            } else {
                obj.stop(minecraft);
                return false;
            }
        } else {
            return false;
        }
    }

    public static boolean check309() {
        return freeLookModule1 != null && freeLookModule1.enabled455;
    }

    public static boolean isInRange() {
        return freeLookModule1 != null && (freeLookModule1.enabled455 || freeLookModule1.enabled456);
    }

    public static float compute219() {
        return freeLookModule1.ratio1468;
    }

    public static float compute218() {
        return freeLookModule1.ratio1469;
    }

    public record Pose(float yaw, float pitch, float distance, boolean keepDetached) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, FreeLookModule.Pose.class, "yaw;pitch;distance;keepDetached", "1:yaw\n1:pitch\n1:distance\n1:keepDetached");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, FreeLookModule.Pose.class, "yaw;pitch;distance;keepDetached", "1:yaw\n1:pitch\n1:distance\n1:keepDetached");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, FreeLookModule.Pose.class, "yaw;pitch;distance;keepDetached", "1:yaw\n1:pitch\n1:distance\n1:keepDetached");
        }
    }
}
