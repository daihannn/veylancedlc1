package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.SliderSetting;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class FreeCameraModule extends ClientModule {
    private final SliderSetting sliderSetting34 = (SliderSetting)this.addSetting(new SliderSetting("speed", "Speed", 1, 60, 1, 14, "blocks"));
    private final BooleanSetting freezeSetting = (BooleanSetting)this.addSetting(new BooleanSetting("freeze", "Freeze", false));
    private static FreeCameraModule freeCameraModule1;
    private boolean enabled452;
    private LocalPlayer player10;
    private Vec3 position6 = Vec3.ZERO;
    private Vec3 position7 = Vec3.ZERO;
    private double coord291;
    private boolean enabled453;
    private LocalPlayer player11;
    private CameraType cameraType3;
    private Vec3 position8 = Vec3.ZERO;
    private Vec3 position9 = Vec3.ZERO;
    private float ratio1461;
    private float ratio1462;
    private Vec3 position12 = Vec3.ZERO;
    private boolean enabled454;
    private long stamp438;
    private Vec3 position13 = Vec3.ZERO;
    private float ratio1463;
    private float ratio1464;
    private static final float ratio1465 = 3.8E8F;

    public FreeCameraModule() {
        super("freecamera", "FreeCamera", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        freeCameraModule1 = this;
    }

    @Override
    protected void onDisable() {
        Minecraft minecraft = Minecraft.getInstance();
        if (this.enabled452 && minecraft.player != null && minecraft.level != null && this.player11 == minecraft.player) {
            this.enabled454 = true;
            this.stamp438 = System.nanoTime();
            this.position13 = this.position8;
            this.ratio1463 = this.ratio1461;
            this.ratio1464 = this.ratio1462;
            this.update192(minecraft.player, false);
        } else {
            this.stop(minecraft);
        }
    }

    @Override
    protected void onEnable() {
        this.enabled454 = false;
    }

    private static float compute216() {
        float obj = Math.min(1.0F, (float)(System.nanoTime() - freeCameraModule1.stamp438) / 3.8E8F);
        return obj * obj * (3.0F - 2.0F * obj);
    }

    @Override
    public void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player != null && mc.level != null) {
            if (!this.enabled452 || this.player11 != player) {
                this.start(mc, player);
            }

            this.update192(player, this.freezeSetting.getValue() && player.isAlive());
            this.position9 = this.position8;
            if (mc.gui.screen() != null) {
                this.position12 = this.position12.scale(0.7);
                this.position8 = this.position8.add(this.position12);
            } else {
                Options options = mc.options;
                float f = interpolate27(options.keyUp.isDown(), options.keyDown.isDown());
                float f2 = interpolate27(options.keyLeft.isDown(), options.keyRight.isDown());
                float f3 = interpolate27(options.keyJump.isDown(), options.keyShift.isDown());
                double d = this.sliderSetting34.getValue().intValue() / 20.0 * (options.keySprint.isDown() ? 2 : 1);
                float f4 = this.ratio1461 * (float) (Math.PI / 180.0);
                Vec3 vec3 = new Vec3(f2 * Mth.cos(f4) - f * Mth.sin(f4), f3, f * Mth.cos(f4) + f2 * Mth.sin(f4));
                Vec3 vec = f == 0.0F && f2 == 0.0F && f3 == 0.0F ? Vec3.ZERO : vec3.normalize().scale(d);
                this.position12 = this.position12.lerp(vec, 0.3);
                if (this.position12.lengthSqr() < 1.0E-6) {
                    this.position12 = Vec3.ZERO;
                }

                this.position8 = this.position8.add(this.position12);
            }
        } else {
            this.stop(mc);
        }
    }

    private void start(Minecraft mc, LocalPlayer player) {
        if (!this.enabled452) {
            this.cameraType3 = mc.options.getCameraType();
        }

        this.enabled452 = true;
        this.player11 = player;
        this.position8 = this.position9 = player.getEyePosition();
        this.ratio1461 = player.getYRot();
        this.ratio1462 = player.getXRot();
        this.enabled454 = false;
        this.position12 = player.getLookAngle().scale(-0.55);
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        AnimationsModule.reset32();
    }

    private void stop(Minecraft mc) {
        if (this.enabled452) {
            this.enabled452 = false;
            this.enabled454 = false;
            this.position12 = Vec3.ZERO;
            this.player11 = null;
            this.update192(mc.player, false);
            if (this.cameraType3 != null && mc.options.getCameraType() == CameraType.THIRD_PERSON_BACK) {
                mc.options.setCameraType(this.cameraType3);
            }

            this.cameraType3 = null;
            AnimationsModule.reset32();
        }
    }

    private void update192(LocalPlayer player, boolean flag) {
        if (this.player10 != null && (!flag || this.player10 != player)) {
            if (this.player10 == player) {
                this.player10.setPos(this.position6);
                this.player10.setDeltaMovement(this.position7);
            }

            this.player10 = null;
        }

        if (flag && player != null) {
            if (this.player10 == null) {
                this.player10 = player;
                this.position6 = player.position();
                this.position7 = player.getDeltaMovement();
                this.coord291 = player.fallDistance;
                this.enabled453 = player.onGround();
            }

            player.setPos(this.position6);
            player.xo = player.xOld = this.position6.x;
            player.yo = player.yOld = this.position6.y;
            player.zo = player.zOld = this.position6.z;
            player.setDeltaMovement(Vec3.ZERO);
            player.fallDistance = this.coord291;
            player.setOnGround(this.enabled453);
        }
    }

    public boolean check307() {
        return invoke11() && this.player10 != null && this.player10 == Minecraft.getInstance().player;
    }

    public static FreeCameraModule resolveFreeCameraModule() {
        return freeCameraModule1 != null && freeCameraModule1.check307() ? freeCameraModule1 : null;
    }

    public void release() {
        this.player10 = null;
    }

    public void apply22(Vec3 vec) {
        this.position7 = vec;
    }

    public void push(Vec3 vec) {
        this.position7 = this.position7.add(vec);
    }

    private static float interpolate27(boolean flag, boolean flag2) {
        return flag == flag2 ? 0.0F : (flag ? 1.0F : -1.0F);
    }

    public static boolean check308(double d, double d2) {
        FreeCameraModule obj = freeCameraModule1;
        if (invoke11() && !obj.enabled454) {
            obj.ratio1461 += (float)d * 0.15F;
            obj.ratio1462 = Mth.clamp(obj.ratio1462 + (float)d2 * 0.15F, -90.0F, 90.0F);
            return true;
        } else {
            return false;
        }
    }

    public static boolean invoke11() {
        FreeCameraModule obj = freeCameraModule1;
        if (obj == null || !obj.enabled452) {
            return false;
        }

        if (obj.enabled454) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null && minecraft.player == obj.player11 && !((float)(System.nanoTime() - obj.stamp438) >= 3.8E8F)) {
                return true;
            }

            obj.stop(minecraft);
            return false;
        } else {
            return obj.isEnabled();
        }
    }

    public static float compute217() {
        FreeCameraModule obj = freeCameraModule1;
        return obj.enabled454 && obj.player11 != null ? obj.ratio1463 + Mth.wrapDegrees(obj.player11.getYRot() - obj.ratio1463) * compute216() : obj.ratio1461;
    }

    public static float interpolate28() {
        FreeCameraModule obj = freeCameraModule1;
        return obj.enabled454 && obj.player11 != null ? obj.ratio1464 + (obj.player11.getXRot() - obj.ratio1464) * compute216() : obj.ratio1462;
    }

    public static Vec3 position(float f) {
        FreeCameraModule obj = freeCameraModule1;
        return obj.enabled454 && obj.player11 != null ? obj.position13.lerp(obj.player11.getEyePosition(f), compute216()) : obj.position9.lerp(obj.position8, f);
    }
}
