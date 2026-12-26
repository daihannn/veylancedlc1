package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.SliderSetting;

public final class AmbienceModule extends ClientModule {
    private final SliderSetting timeSetting = (SliderSetting)this.addSetting(new SliderSetting("time", "Time", 0, 24000, 250, 6000, "ticks"));
    private final SliderSetting sliderSetting10 = (SliderSetting)this.addSetting(new SliderSetting("speed", "Cycle speed", 0, 100, 1, 0, "", 10));
    private double coord249;
    private double coord250;
    private long stamp398;
    private long stamp399;

    public AmbienceModule() {
        super("ambience", "Ambience", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
    }

    public SliderSetting resolveSliderSetting24() {
        return this.timeSetting;
    }

    public SliderSetting resolveSliderSetting23() {
        return this.sliderSetting10;
    }

    private double compute191() {
        long obj = System.nanoTime();
        if (this.stamp398 != 0L && obj - this.stamp398 < 2000000L) {
            return this.coord250;
        }

        double obj2 = this.stamp399 == 0L ? 0.0 : Math.min(0.25, (obj - this.stamp399) / 1.0E9);
        this.stamp399 = obj;
        this.coord249 = this.coord249 + obj2 * 20.0 * this.sliderSetting10.getValue().intValue() / 10.0;
        this.coord250 = (this.timeSetting.getValue().intValue() + this.coord249) % 24000.0;
        this.stamp398 = obj;
        return this.coord250;
    }

    public long computeKey21() {
        return (long)Math.floor(this.compute191());
    }

    public float compute189() {
        double obj = this.compute191();
        return (float)(obj - Math.floor(obj));
    }

    public boolean check290() {
        return this.sliderSetting10.getValue() == 0;
    }

    public float compute190() {
        return this.sliderSetting10.getValue().intValue() / 10.0F;
    }

    @Override
    protected void onEnable() {
        this.coord249 = 0.0;
        this.stamp399 = 0L;
        this.stamp398 = 0L;
    }
}
