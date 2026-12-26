package ru.veylance.client.module.visuals;

import java.util.List;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.ModuleSuspension;

/** AspectRatio presets and custom range ported from the user-designated Recoin client. */
public final class AspectRatioModule extends ClientModule {
    private final ChoiceSetting ratio=(ChoiceSetting)addSetting(new ChoiceSetting("ratio","Ratio",
        List.of("16:9","4:3","1:1","16:10","21:9","32:9","5:4","2:1","Custom"),"16:9"));
    private final SliderSetting custom=(SliderSetting)addSetting(new SliderSetting("customRatio","Custom Ratio",100,400,5,200,"",100));
    public AspectRatioModule() {
        super("aspectratio","AspectRatio",ModuleCategory.VISUALS,"hud-eye",0,false);
        custom.setVisibility(()->"Custom".equals(ratio.getValue()));
    }
    public float ratio() { return value(ratio.getValue(),custom.getValue()/100F); }
    public static float value(String mode,float custom) {
        return switch(mode) {
            case "4:3" -> 4F/3; case "1:1" -> 1;
            case "16:10" -> 1.6F; case "21:9" -> 21F/9;
            case "32:9" -> 32F/9; case "5:4" -> 1.25F; case "2:1" -> 2;
            case "Custom" -> Float.isFinite(custom)?Math.clamp(custom,1,4):2;
            default -> 16F/9;
        };
    }
    public static float activeRatio() {
        if(ModuleRegistry.INSTANCE==null || ModuleSuspension.isSuspended())return 0;
        AspectRatioModule module=(AspectRatioModule)ModuleRegistry.INSTANCE.getByClass(AspectRatioModule.class);
        return module!=null && module.isEnabled()?module.ratio():0;
    }
    @Override protected void onDisable() { CameraSettingsModule.resetAspectOverride(); }
}
