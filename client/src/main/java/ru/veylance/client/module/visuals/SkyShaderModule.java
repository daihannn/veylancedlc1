package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

public final class SkyShaderModule extends ClientModule {
    private static final int count1181 = 5;
    private static final float[][] ratioArray149;
    private final ChoiceSetting viewSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("view", "View", List.of("Patterns", "Skies"), "Patterns"));
    private final ChoiceSetting choiceSetting22 = (ChoiceSetting)this.addSetting(
        new ChoiceSetting("mode", "Mode", List.of("Plasma", "Smoke", "Electric", "Ripples"), "Plasma")
    );
    private final ChoiceSetting sceneSetting = (ChoiceSetting)this.addSetting(
        new ChoiceSetting("scene", "Scene", List.of("Aurora", "Galaxy", "Sunset", "Starfall"), "Aurora")
    );
    private final SliderSetting sliderSetting73 = (SliderSetting)this.addSetting(new SliderSetting("speed", "Speed", 1, 15, 1, 5, "", 5));
    private final SliderSetting sliderSetting74 = (SliderSetting)this.addSetting(new SliderSetting("scale", "Scale", 1, 15, 2, 5, ""));
    private final SliderSetting sliderSetting75 = (SliderSetting)this.addSetting(new SliderSetting("intensity", "Intensity", 20, 150, 5, 100, "%"));
    private final BooleanSetting hidecelestialsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("hideCelestials", "Hide sun, moon and stars", true));
    private float ratio1590;
    private long stamp477;
    private int count1182 = 1;

    public SkyShaderModule() {
        super("skyshader", "SkyShader", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.choiceSetting22.setVisibility(makeBooleanSupplier45(this));
        this.sceneSetting.setVisibility(makeBooleanSupplier46(this));
        this.addColorSettings(210, 260, "Rainbow").setVisibility(makeBooleanSupplier47(this));
    }

    private boolean isValid33() {
        return "Skies".equals(this.viewSetting.getValue());
    }

    public ChoiceSetting resolveChoiceSetting12() {
        return this.choiceSetting22;
    }

    public SliderSetting resolveSliderSetting40() {
        return this.sliderSetting75;
    }

    public boolean isValid32() {
        return this.isEnabled() && this.hidecelestialsSetting.getValue() && this.ratio1590 > 0.5F;
    }

    private int blendColor23() {
        return this.colorMode("Rainbow") ? Mth.hsvToRgb(Mth.frac((float)System.nanoTime() / 1.0E9F * 0.08F), 0.8F, 1.0F) & 16777215 : this.getColors()[0];
    }

    public Vector3fc resolveVector3fc2(Vector3fc vector3fc) {
        if (!(this.ratio1590 <= 0.004F) && this.count1182 < 5) {
            int obj = this.blendColor23();
            float f = Mth.clamp(this.ratio1590 * this.sliderSetting75.getValue().intValue() / 100.0F, 0.0F, 1.0F);
            return new Vector3f(
                Mth.lerp(f, vector3fc.x(), (obj >> 16 & 0xFF) / 255.0F),
                Mth.lerp(f, vector3fc.y(), (obj >> 8 & 0xFF) / 255.0F),
                Mth.lerp(f, vector3fc.z(), (obj & 0xFF) / 255.0F)
            );
        } else {
            return null;
        }
    }

    public void process338(Vector4f vector4f) {
        if (!(this.ratio1590 <= 0.004F)) {
            float obj = Mth.clamp(this.ratio1590 * this.sliderSetting75.getValue().intValue() / 100.0F, 0.0F, 1.0F);
            if (this.count1182 >= 5) {
                float[] obj3 = ratioArray149[Mth.clamp(this.count1182 - 5, 0, ratioArray149.length - 1)];
                vector4f.set(Mth.lerp(obj, vector4f.x, obj3[0]), Mth.lerp(obj, vector4f.y, obj3[1]), Mth.lerp(obj, vector4f.z, obj3[2]), vector4f.w);
            } else {
                int obj2 = this.blendColor23();
                vector4f.set(
                    Mth.lerp(obj, vector4f.x, (obj2 >> 16 & 0xFF) / 255.0F * 0.3F),
                    Mth.lerp(obj, vector4f.y, (obj2 >> 8 & 0xFF) / 255.0F * 0.3F),
                    Mth.lerp(obj, vector4f.z, (obj2 & 0xFF) / 255.0F * 0.3F),
                    vector4f.w
                );
            }
        }
    }

    public int computeIndex155() {
        long obj = System.nanoTime();
        float f = this.stamp477 == 0L ? 0.0F : Math.min(0.1F, (float)(obj - this.stamp477) / 1.0E9F);
        this.stamp477 = obj;
        this.ratio1590 = this.ratio1590 + ((this.isEnabled() ? 1.0F : 0.0F) - this.ratio1590) * (1.0F - (float)Math.exp(-f * 3.0F));
        if (this.ratio1590 < 0.004F) {
            this.ratio1590 = 0.0F;
            return 0;
        }

        if (this.isEnabled()) {
            this.count1182 = this.isValid33() ? 5 + this.sceneSetting.getSelectedIndex() : this.choiceSetting22.getSelectedIndex() + 1;
        }

        int obj2 = Mth.clamp(Math.round(this.ratio1590 * this.sliderSetting75.getValue().intValue() / 10.0F), 0, 15);
        if (obj2 == 0) {
            return 0;
        }

        int obj3 = Mth.clamp(this.sliderSetting73.getValue(), 1, 15);
        return Mth.clamp((this.sliderSetting74.getValue() - 1) / 2, 0, 7) << 1 | this.count1182 << 4 | obj2 << 8 | obj3 << 12;
    }

    private boolean lmb_new_1() {
        return !this.isValid33();
    }

    private boolean lmb_new_0() {
        return !this.isValid33();
    }

    public static BooleanSupplier makeBooleanSupplier45(SkyShaderModule skyShaderModule) {
        return () -> SkyShaderModule.readValue891(skyShaderModule);
    }

    public static BooleanSupplier makeBooleanSupplier46(SkyShaderModule skyShaderModule) {
        return () -> SkyShaderModule.readValue892(skyShaderModule);
    }

    public static BooleanSupplier makeBooleanSupplier47(SkyShaderModule skyShaderModule) {
        return () -> SkyShaderModule.readValue893(skyShaderModule);
    }

    public static boolean readValue891(SkyShaderModule skyShaderModule) {
        return skyShaderModule.lmb_new_0();
    }

    public static boolean readValue892(SkyShaderModule skyShaderModule) {
        return skyShaderModule.isValid33();
    }

    public static boolean readValue893(SkyShaderModule skyShaderModule) {
        return skyShaderModule.lmb_new_1();
    }

    static {
        float[][] obj = new float[4][];
        float[] floats = new float[]{0.04F, 0.075F, 0.11F};
        ((Object[])obj)[0] = floats;
        float[] floats2 = new float[]{0.024F, 0.03F, 0.06F};
        ((Object[])obj)[1] = floats2;
        float[] floats3 = new float[]{0.8F, 0.44F, 0.38F};
        ((Object[])obj)[2] = floats3;
        float[] floats4 = new float[]{0.24F, 0.16F, 0.34F};
        ((Object[])obj)[3] = floats4;
        ratioArray149 = obj;
    }

}
