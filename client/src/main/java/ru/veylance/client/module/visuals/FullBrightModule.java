package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;

public final class FullBrightModule extends ClientModule {
    private final ChoiceSetting choiceSetting15 = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", List.of("Static", "Dynamic", "Torch"), "Static"));
    private final SliderSetting sliderSetting35 = (SliderSetting)this.addSetting(new SliderSetting("radius", "Radius", 4, 40, 1, 16, "blocks"));
    private final SliderSetting sliderSetting36 = (SliderSetting)this.addSetting(new SliderSetting("strength", "Strength", 20, 100, 5, 85, "%"));
    private float ratio1480;
    private float ratio1481;
    private float ratio1482;
    private long stamp440;
    private String label399;

    public FullBrightModule() {
        super("fullbright", "FullBright", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.sliderSetting35.setVisibility(makeBooleanSupplier35(this));
        this.sliderSetting36.setVisibility(makeBooleanSupplier36(this));
    }

    public ChoiceSetting resolveChoiceSetting11() {
        return this.choiceSetting15;
    }

    public SliderSetting resolveSliderSetting32() {
        return this.sliderSetting35;
    }

    public SliderSetting resolveSliderSetting33() {
        return this.sliderSetting36;
    }

    public float compute220(float f) {
        this.reset34();
        boolean flag = this.isEnabled() && !"Torch".equals(this.choiceSetting15.getValue());
        this.ratio1480 = this.ratio1480 + ((flag ? 1.0F : 0.0F) - this.ratio1480) * 0.2F;
        if (this.ratio1480 < 0.004F) {
            this.ratio1480 = 0.0F;
            return 0.0F;
        }

        float obj = 1.0F;
        if ("Dynamic".equals(this.choiceSetting15.getValue())) {
            Minecraft minecraft = Minecraft.getInstance();
            float f2 = 0.0F;
            if (minecraft.player != null && minecraft.level != null) {
                BlockPos obj2 = minecraft.player.blockPosition();
                float brightness = minecraft.level.getBrightness(LightLayer.BLOCK, obj2);
                float f3 = minecraft.level.getBrightness(LightLayer.SKY, obj2) * Mth.clamp(f, 0.0F, 1.0F);
                f2 = Mth.clamp(1.0F - Math.max(brightness, f3) / 15.0F, 0.0F, 1.0F);
            }

            this.ratio1481 = this.ratio1481 + (f2 - this.ratio1481) * 0.1F;
            obj = this.ratio1481;
        }

        return obj * this.ratio1480;
    }

    private void reset34() {
        String obj = this.choiceSetting15.getValue();
        if (!obj.equals(this.label399)) {
            boolean obj2 = this.label399 == null;
            this.label399 = obj;
            if (!obj2 && this.isEnabled()) {
                boolean obj3 = "Torch".equals(obj);
                this.ratio1480 = obj3 ? 0.0F : 1.0F;
                this.ratio1482 = obj3 ? 1.0F : 0.0F;
                this.ratio1481 = "Dynamic".equals(obj) ? interpolate32() : 0.0F;
            }
        }
    }

    private static float interpolate32() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.level != null) {
            BlockPos obj = minecraft.player.blockPosition();
            float f = Math.max(minecraft.level.getBrightness(LightLayer.BLOCK, obj), minecraft.level.getBrightness(LightLayer.SKY, obj));
            return Mth.clamp(1.0F - f / 15.0F, 0.0F, 1.0F);
        } else {
            return 0.0F;
        }
    }

    public int packTorchUniformBits() {
        this.reset34();
        long l = System.nanoTime();
        float f = this.stamp440 == 0L ? 0.0F : Math.min(0.1F, (float)(l - this.stamp440) / 1.0E9F);
        this.stamp440 = l;
        boolean flag = this.isEnabled() && "Torch".equals(this.choiceSetting15.getValue());
        this.ratio1482 = this.ratio1482 + ((flag ? 1.0F : 0.0F) - this.ratio1482) * (1.0F - (float)Math.exp(-f * 4.0F));
        if (this.ratio1482 < 0.003F) {
            this.ratio1482 = 0.0F;
            return 0;
        } else {
            int obj = Math.round(this.ratio1482 * this.sliderSetting36.getValue().intValue() / 100.0F * 127.0F);
            int i = Mth.clamp(Math.round(this.sliderSetting35.getValue().intValue() * 4.0F), 0, 255);
            return obj <= 0 ? 0 : i << 16 | Mth.clamp(obj, 0, 127) << 24;
        }
    }

    private boolean lmb_new_1() {
        return "Torch".equals(this.choiceSetting15.getValue());
    }

    private boolean lmb_new_0() {
        return "Torch".equals(this.choiceSetting15.getValue());
    }

    public static BooleanSupplier makeBooleanSupplier35(FullBrightModule fullBrightModule) {
        return () -> FullBrightModule.readValue669(fullBrightModule);
    }

    public static BooleanSupplier makeBooleanSupplier36(FullBrightModule fullBrightModule) {
        return () -> FullBrightModule.readValue670(fullBrightModule);
    }

    public static boolean readValue669(FullBrightModule fullBrightModule) {
        return fullBrightModule.lmb_new_0();
    }

    public static boolean readValue670(FullBrightModule fullBrightModule) {
        return fullBrightModule.lmb_new_1();
    }

}
