package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.SliderSetting;

import java.util.List;

public final class MotionBlurModule extends ClientModule {
    private final ChoiceSetting choiceSetting19 = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", List.of("Camera", "Trails", "Both"), "Camera"));
    private final SliderSetting sliderSetting48 = (SliderSetting)this.addSetting(new SliderSetting("strength", "Strength", 10, 300, 5, 100, "%"));
    private final SliderSetting samplesSetting = (SliderSetting)this.addSetting(new SliderSetting("samples", "Quality", 4, 32, 1, 16, ""));
    private final SliderSetting sliderSetting49 = (SliderSetting)this.addSetting(new SliderSetting("length", "Max length", 10, 400, 10, 150, "px"));
    private final SliderSetting sliderSetting50 = (SliderSetting)this.addSetting(new SliderSetting("trail", "Trail", 10, 95, 1, 55, "%"));
    private final BooleanSetting fpsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("fps", "FPS independent", true));

    public MotionBlurModule() {
        super("motionblur", "MotionBlur", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
    }

    public boolean camera() {
        return !"Trails".equals(this.choiceSetting19.getValue());
    }

    public boolean trails() {
        return !"Camera".equals(this.choiceSetting19.getValue());
    }

    public float strength() {
        return this.sliderSetting48.getValue().intValue() / 100.0F;
    }

    public int samples() {
        return this.samplesSetting.getValue();
    }

    public float compute224() {
        return this.sliderSetting49.getValue().intValue();
    }

    public float trail() {
        return this.sliderSetting50.getValue().intValue() / 100.0F;
    }

    public boolean check318() {
        return this.fpsSetting.getValue();
    }
}
