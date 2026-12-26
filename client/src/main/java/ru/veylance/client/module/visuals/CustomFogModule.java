package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class CustomFogModule extends ClientModule {
    private static final List entries125;
    private static final float[][] ratioArray107;
    private final ChoiceSetting styleSetting;
    private final SliderSetting startSetting;
    private final SliderSetting endSetting;
    private final BooleanSetting flowSetting;
    private final SliderSetting flowspeedSetting;
    private final SliderSetting strengthSetting;
    private final SliderSetting brightnessSetting;
    private final SliderSetting breatheSetting;
    private final BooleanSetting skySetting;
    private final BooleanSetting skyinfogSetting;
    private final BooleanSetting cloudsSetting;
    private final BooleanSetting fluidsSetting;
    private float ratio1422;
    private float ratio1423;
    private float ratio1424;
    private final Vector3f vector3f18;
    private long stamp427;
    private static final float[] ratioArray108;
    private static final int[] countArray58;

    public CustomFogModule() {
        super("customfog", "CustomFog", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.styleSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("style", "Style", entries125, "Haze"));
        this.startSetting = (SliderSetting)this.addSetting(new SliderSetting("start", "Start", 0, 100, 1, 10, "%"));
        this.endSetting = (SliderSetting)this.addSetting(new SliderSetting("end", "End", 2, 100, 1, 55, "%"));
        this.flowSetting = (BooleanSetting)this.addSetting(new BooleanSetting("flow", "Color flow", true));
        this.flowspeedSetting = (SliderSetting)this.addSetting(new SliderSetting("flowspeed", "Flow speed", 1, 20, 1, 6, "", 10));
        this.strengthSetting = (SliderSetting)this.addSetting(new SliderSetting("strength", "Color strength", 0, 100, 5, 85, "%"));
        this.brightnessSetting = (SliderSetting)this.addSetting(new SliderSetting("brightness", "Brightness", 20, 150, 5, 80, "%"));
        this.breatheSetting = (SliderSetting)this.addSetting(new SliderSetting("breathe", "Breathing", 0, 100, 5, 20, "%"));
        this.skySetting = (BooleanSetting)this.addSetting(new BooleanSetting("sky", "Tint sky", true));
        this.skyinfogSetting = (BooleanSetting)this.addSetting(new BooleanSetting("skyinfog", "Sky fades into fog", true));
        this.cloudsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("clouds", "Clouds in fog", true));
        this.fluidsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("fluids", "In water and lava", false));
        this.ratio1423 = Float.NaN;
        this.ratio1424 = Float.NaN;
        this.vector3f18 = new Vector3f(-1.0F);
        this.addColorSettings(195, 285, "Rainbow", "Day cycle");
        this.startSetting.setVisibility(makeBooleanSupplier3(this));
        this.endSetting.setVisibility(makeBooleanSupplier4(this));
        SliderSetting flowspeedSetting = this.flowspeedSetting;
        BooleanSetting flowSetting = this.flowSetting;
        Objects.requireNonNull(this.flowSetting);
        flowspeedSetting.setVisibility(makeBooleanSupplier5(flowSetting));
        BooleanSetting skyinfogSetting = this.skyinfogSetting;
        flowSetting = this.skySetting;
        Objects.requireNonNull(this.skySetting);
        skyinfogSetting.setVisibility(makeBooleanSupplier6(flowSetting));
    }

    private float compute209() {
        long obj = System.nanoTime();
        float f = this.stamp427 == 0L ? 0.016F : Math.min(0.1F, (float)(obj - this.stamp427) / 1.0E9F);
        this.stamp427 = obj;
        this.ratio1422 = this.ratio1422 + ((this.isEnabled() ? 1.0F : 0.0F) - this.ratio1422) * (1.0F - (float)Math.exp(-f * 2.8F));
        if (!this.isEnabled() && this.ratio1422 < 0.002F) {
            this.ratio1422 = 0.0F;
        }

        if (this.isEnabled() && this.ratio1422 > 0.998F) {
            this.ratio1422 = 1.0F;
        }

        return f;
    }

    private static float compute208() {
        return (float)(System.nanoTime() / 1.0E9 % 100000.0);
    }

    private static Vector3f resolveVector3f3(int i) {
        return new Vector3f((i >> 16 & 0xFF) / 255.0F, (i >> 8 & 0xFF) / 255.0F, (i & 0xFF) / 255.0F);
    }

    private static Vector3f resolveVector3f2(ClientLevel level) {
        float obj = (float)((level.getOverworldClockTime() + 6000L) % 24000L) / 24000.0F;

        for (int i = 0; i < ratioArray108.length - 1; i++) {
            if (!(obj > ratioArray108[i + 1])) {
                float obj2 = (obj - ratioArray108[i]) / (ratioArray108[i + 1] - ratioArray108[i]);
                obj2 = obj2 * obj2 * (3.0F - 2.0F * obj2);
                return resolveVector3f3(countArray58[i]).lerp(resolveVector3f3(countArray58[i + 1]), obj2);
            }
        }

        return resolveVector3f3(countArray58[0]);
    }

    private Vector3f resolveVector3f4(ClientLevel level) {
        Vector3f obj;
        if (this.colorMode("Rainbow")) {
            float obj2 = this.flowSetting.getValue() ? this.flowspeedSetting.getValue().intValue() / 10.0F : 0.6F;
            obj = resolveVector3f3(Mth.hsvToRgb(Mth.frac(compute208() * 0.04F * obj2), 0.55F, 1.0F));
        } else if (this.colorMode("Day cycle")) {
            obj = resolveVector3f2(level);
        } else {
            int[] colors = this.getColors();
            obj = resolveVector3f3(colors[0]);
            if (this.flowSetting.getValue()) {
                float obj3 = 0.5F + 0.5F * Mth.sin(compute208() * 0.6F * this.flowspeedSetting.getValue().intValue() / 10.0F);
                obj.lerp(resolveVector3f3(colors[1]), obj3 * obj3 * (3.0F - 2.0F * obj3));
            }
        }

        return obj.mul(this.brightnessSetting.getValue().intValue() / 100.0F);
    }

    public void apply(FogData fogData, Camera camera, ClientLevel level, float f) {
        float obj = this.compute209();
        if (this.ratio1422 <= 0.0F) {
            this.ratio1423 = Float.NaN;
            this.vector3f18.set(-1.0F);
        } else if (camera.getFluidInCamera() == FogType.NONE || this.fluidsSetting.getValue()) {
            int selectedIndex = this.styleSetting.getSelectedIndex();
            float f2 = selectedIndex < ratioArray107.length ? ratioArray107[selectedIndex][0] : this.startSetting.getValue().intValue();
            float f3 = selectedIndex < ratioArray107.length ? ratioArray107[selectedIndex][1] : Math.max(this.endSetting.getValue(), this.startSetting.getValue() + 2);
            float f4 = f * f2 / 100.0F;
            float f5 = f * f3 / 100.0F;
            if (this.breatheSetting.getValue() > 0) {
                float obj2 = (f5 - f4) * 0.18F * this.breatheSetting.getValue().intValue() / 100.0F;
                f5 += obj2 * Mth.sin(compute208() * 0.9F);
                f4 += obj2 * 0.5F * Mth.sin(compute208() * 0.9F - 0.6F);
            }

            float obj5 = 1.0F - (float)Math.exp(-obj * 5.0F);
            this.ratio1423 = Float.isNaN(this.ratio1423) ? f4 : this.ratio1423 + (f4 - this.ratio1423) * obj5;
            this.ratio1424 = Float.isNaN(this.ratio1424) ? f5 : this.ratio1424 + (f5 - this.ratio1424) * obj5;
            float f6 = Math.max(0.0F, this.ratio1423);
            float f7 = Math.max(f6 + 1.0F, this.ratio1424);
            float f8 = this.ratio1422 * this.ratio1422 * (3.0F - 2.0F * this.ratio1422);
            fogData.environmentalStart = Mth.lerp(f8, fogData.environmentalStart, f6);
            fogData.environmentalEnd = Mth.lerp(f8, fogData.environmentalEnd, f7);
            fogData.renderDistanceStart = Mth.lerp(f8, fogData.renderDistanceStart, Math.min(fogData.renderDistanceStart, f6));
            fogData.renderDistanceEnd = Mth.lerp(f8, fogData.renderDistanceEnd, Math.min(fogData.renderDistanceEnd, f7));
            if (this.skySetting.getValue() && this.skyinfogSetting.getValue()) {
                fogData.skyEnd = Mth.lerp(f8, fogData.skyEnd, f7);
            }

            if (this.cloudsSetting.getValue()) {
                fogData.cloudEnd = Mth.lerp(f8, fogData.cloudEnd, f7 * 1.6F);
            }

            Vector3f obj3 = this.resolveVector3f4(level);
            if (this.vector3f18.x < 0.0F) {
                this.vector3f18.set(obj3);
            } else {
                this.vector3f18.lerp(obj3, 1.0F - (float)Math.exp(-obj * 4.0F));
            }

            float obj4 = f8 * this.strengthSetting.getValue().intValue() / 100.0F;
            fogData.color
                .set(Mth.lerp(obj4, fogData.color.x, this.vector3f18.x), Mth.lerp(obj4, fogData.color.y, this.vector3f18.y), Mth.lerp(obj4, fogData.color.z, this.vector3f18.z), fogData.color.w);
        }
    }

    public Vector3fc resolveVector3fc(Vector3fc vector3fc) {
        if (!(this.ratio1422 <= 0.004F) && this.skySetting.getValue() && !(this.vector3f18.x < 0.0F)) {
            float obj = this.ratio1422 * this.ratio1422 * (3.0F - 2.0F * this.ratio1422) * this.strengthSetting.getValue().intValue() / 100.0F * 0.75F;
            return new Vector3f(Mth.lerp(obj, vector3fc.x(), this.vector3f18.x), Mth.lerp(obj, vector3fc.y(), this.vector3f18.y), Mth.lerp(obj, vector3fc.z(), this.vector3f18.z));
        } else {
            return null;
        }
    }

    private boolean lmb_new_1() {
        return "Custom".equals(this.styleSetting.getValue());
    }

    private boolean lmb_new_0() {
        return "Custom".equals(this.styleSetting.getValue());
    }

    public static BooleanSupplier makeBooleanSupplier3(CustomFogModule customFogModule) {
        return () -> CustomFogModule.readValue286(customFogModule);
    }

    public static BooleanSupplier makeBooleanSupplier4(CustomFogModule customFogModule) {
        return () -> CustomFogModule.readValue287(customFogModule);
    }

    public static BooleanSupplier makeBooleanSupplier5(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static BooleanSupplier makeBooleanSupplier6(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static boolean readValue286(CustomFogModule customFogModule) {
        return customFogModule.lmb_new_0();
    }

    public static boolean readValue287(CustomFogModule customFogModule) {
        return customFogModule.lmb_new_1();
    }

    static {
        List obj = List.of("Haze", "Dense", "Horizon", "Abyss", "Custom");
        entries125 = obj;
        float[][] floats = new float[4][];
        float[] floats2 = new float[]{8.0F, 70.0F};
        ((Object[])floats)[0] = floats2;
        float[] floats3 = new float[]{0.0F, 28.0F};
        ((Object[])floats)[1] = floats3;
        float[] floats4 = new float[]{55.0F, 100.0F};
        ((Object[])floats)[2] = floats4;
        float[] floats5 = new float[]{0.0F, 12.0F};
        ((Object[])floats)[3] = floats5;
        ratioArray107 = floats;
        float[] floats6 = new float[]{0.0F, 0.22F, 0.3F, 0.5F, 0.72F, 0.8F, 1.0F};
        ratioArray108 = floats6;
        int[] ints = new int[]{725040, 15764061, 12572914, 10275071, 14705290, 3811950, 725040};
        countArray58 = ints;
    }

}
