package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.gui.CrystalBurstRenderer;
import ru.veylance.client.gui.CrystalGlowRenderer;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.SliderSetting;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public final class CrystalGlowModule extends ClientModule {
    private final SliderSetting sliderSetting20 = (SliderSetting)this.addSetting(new SliderSetting("intensity", "Intensity", 0, 200, 5, 140, "", 100));
    private final SliderSetting sliderSetting21 = (SliderSetting)this.addSetting(new SliderSetting("speed", "Shimmer speed", 5, 60, 1, 15, "", 10));
    private final SliderSetting sliderSetting22 = (SliderSetting)this.addSetting(new SliderSetting("opacity", "Opacity", 20, 100, 5, 85, "%"));
    private final SliderSetting sliderSetting23 = (SliderSetting)this.addSetting(new SliderSetting("distance", "Distance", 16, 128, 8, 64, "blocks"));
    private final BooleanSetting auraSetting = (BooleanSetting)this.addSetting(new BooleanSetting("aura", "Glow aura", true));
    private final BooleanSetting explosionSetting = (BooleanSetting)this.addSetting(new BooleanSetting("explosion", "Crystal explosion", true));
    private final BooleanSetting shockwaveSetting = (BooleanSetting)this.addSetting(new BooleanSetting("shockwave", "Shockwave distortion", true));
    private final BooleanSetting boomSetting = (BooleanSetting)this.addSetting(new BooleanSetting("boom", "Camera boom", true));
    private final SliderSetting burstscaleSetting = (SliderSetting)this.addSetting(new SliderSetting("burstScale", "Explosion size", 50, 200, 5, 110, "", 100));
    private float ratio1421;
    private long stamp426;
    private Object state539;

    public CrystalGlowModule() {
        super("crystalglow", "CrystalGlow", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(210, 260, "Rainbow");
        SliderSetting sliderSetting = this.burstscaleSetting;
        BooleanSetting booleanSetting3 = this.explosionSetting;
        Objects.requireNonNull(this.explosionSetting);
        sliderSetting.setVisibility(makeBooleanSupplier18(booleanSetting3));
        BooleanSetting booleanSetting = this.shockwaveSetting;
        booleanSetting3 = this.explosionSetting;
        Objects.requireNonNull(this.explosionSetting);
        booleanSetting.setVisibility(makeBooleanSupplier19(booleanSetting3));
        BooleanSetting booleanSetting2 = this.boomSetting;
        booleanSetting3 = this.explosionSetting;
        Objects.requireNonNull(this.explosionSetting);
        booleanSetting2.setVisibility(makeBooleanSupplier20(booleanSetting3));
    }

    public boolean check306() {
        return this.colorMode("Rainbow");
    }

    public SliderSetting resolveSliderSetting29() {
        return this.sliderSetting20;
    }

    public SliderSetting resolveSliderSetting31() {
        return this.sliderSetting21;
    }

    public SliderSetting resolveSliderSetting30() {
        return this.sliderSetting22;
    }

    public SliderSetting resolveSliderSetting28() {
        return this.sliderSetting23;
    }

    public BooleanSetting resolveBooleanSetting33() {
        return this.auraSetting;
    }

    public BooleanSetting resolveBooleanSetting35() {
        return this.explosionSetting;
    }

    public SliderSetting resolveSliderSetting27() {
        return this.burstscaleSetting;
    }

    public BooleanSetting resolveBooleanSetting36() {
        return this.shockwaveSetting;
    }

    public BooleanSetting resolveBooleanSetting34() {
        return this.boomSetting;
    }

    public float compute207() {
        return this.ratio1421;
    }

    public void process287(LevelExtractionContext levelExtractionContext) {
        CrystalGlowRenderer.process379();
        ClientLevel level = Minecraft.getInstance().level;
        long l = System.nanoTime();
        if (level != this.state539) {
            this.state539 = level;
            this.ratio1421 = 0.0F;
            this.stamp426 = l;
        }

        float obj = this.stamp426 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp426) / 1.0E9F);
        this.stamp426 = l;
        float f = this.isEnabled() && level != null ? 1.0F : 0.0F;
        this.ratio1421 = this.ratio1421 + (f - this.ratio1421) * (1.0F - (float)Math.exp(-obj * 10.0F));
        if (Math.abs(f - this.ratio1421) < 0.001F) {
            this.ratio1421 = f;
        }

        CrystalBurstRenderer.reset44(levelExtractionContext, this);
    }

    public void process288(LevelRenderContext levelRenderContext) {
        CrystalBurstRenderer.process372(levelRenderContext, this);
    }

    public static BooleanSupplier makeBooleanSupplier18(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static BooleanSupplier makeBooleanSupplier19(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static BooleanSupplier makeBooleanSupplier20(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

}
