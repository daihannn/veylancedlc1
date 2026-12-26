package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.SliderSetting;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class FogBlurModule extends ClientModule {
    private final SliderSetting sliderSetting31 = (SliderSetting)this.addSetting(new SliderSetting("start", "Start distance", 4, 128, 2, 24, "blocks"));
    private final SliderSetting sliderSetting32 = (SliderSetting)this.addSetting(new SliderSetting("end", "Full blur distance", 16, 254, 2, 96, "blocks"));
    private final SliderSetting sliderSetting33 = (SliderSetting)this.addSetting(new SliderSetting("strength", "Strength", 1, 15, 1, 8, ""));
    private float ratio1460;
    private long stamp437;

    public FogBlurModule() {
        super("fogblur", "FogBlur", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
    }

    public boolean isActiveOrFading() {
        return this.isEnabled() || this.ratio1460 > 0.004F;
    }

    public int pack(int i) {
        long obj = System.nanoTime();
        float f = this.stamp437 == 0L ? 0.0F : Math.min(0.1F, (float)(obj - this.stamp437) / 1.0E9F);
        this.stamp437 = obj;
        this.ratio1460 = this.ratio1460 + ((this.isEnabled() ? 1.0F : 0.0F) - this.ratio1460) * (1.0F - (float)Math.exp(-f * 4.0F));
        if (this.ratio1460 < 0.004F) {
            this.ratio1460 = 0.0F;
            return i;
        }

        int obj2 = Mth.clamp(Math.round(this.ratio1460 * this.sliderSetting33.getValue().intValue()), 0, 15);
        if (obj2 == 0) {
            return i;
        }

        Minecraft minecraft = Minecraft.getInstance();
        int i2 = Mth.clamp(
            Math.round(Math.max(minecraft.options.getEffectiveRenderDistance() * 16 * 4.0F, minecraft.options.cloudRange().get().intValue() * 16.0F) / 64.0F),
            1,
            31
        );
        int i3 = Mth.clamp(Math.round(this.sliderSetting31.getValue().intValue() / 2.0F), 0, 127);
        int i4 = Mth.clamp(Math.max(Math.round(this.sliderSetting32.getValue().intValue() / 2.0F), i3 + 1), 0, 127);
        int i5 = Mth.clamp(Math.round((minecraft.gameRenderer.mainCamera().getFov() - 20.0F) / 8.0F), 0, 15);
        boolean zZeroToOne = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
        return i & 15 | i3 << 4 | i4 << 11 | obj2 << 18 | i2 << 22 | i5 << 27 | (zZeroToOne ? Integer.MIN_VALUE : 0);
    }
}
