package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class SeeInvisibleModule extends ClientModule {
    private final ChoiceSetting choiceSetting21 = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", List.of("Translucent", "Solid"), "Translucent"));
    private final SliderSetting sliderSetting70 = (SliderSetting)this.addSetting(new SliderSetting("opacity", "Opacity", 5, 100, 1, 35, "%"));
    private final BooleanSetting playersonlySetting = (BooleanSetting)this.addSetting(new BooleanSetting("playersOnly", "Players only", false));

    public SeeInvisibleModule() {
        super("seeinvisible", "SeeInvisible", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.sliderSetting70.setVisibility(makeBooleanSupplier23(this));
    }

    private static SeeInvisibleModule active() {
        SeeInvisibleModule seeInvisibleModule = (SeeInvisibleModule)ModuleRegistry.INSTANCE.getByClass(SeeInvisibleModule.class);
        return seeInvisibleModule != null && seeInvisibleModule.isEnabled() ? seeInvisibleModule : null;
    }

    public static void process337(LivingEntity living, LivingEntityRenderState livingEntityRenderState) {
        if (livingEntityRenderState.isInvisible && living == Minecraft.getInstance().player) {
            livingEntityRenderState.isInvisible = false;
            livingEntityRenderState.isInvisibleToPlayer = false;
        } else {
            SeeInvisibleModule obj = active();
            if (obj != null && livingEntityRenderState.isInvisible && (!obj.playersonlySetting.getValue() || living instanceof Player)) {
                if ("Solid".equals(obj.choiceSetting21.getValue())) {
                    livingEntityRenderState.isInvisible = false;
                }

                livingEntityRenderState.isInvisibleToPlayer = false;
            }
        }
    }

    public static int computeIndex154(int i) {
        SeeInvisibleModule obj = active();
        return obj == null ? i : Math.round(obj.sliderSetting70.getValue().intValue() / 100.0F * 255.0F) << 24 | i & 16777215;
    }

    private boolean lmb_new_0() {
        return "Translucent".equals(this.choiceSetting21.getValue());
    }

    public static BooleanSupplier makeBooleanSupplier23(SeeInvisibleModule seeInvisibleModule) {
        return () -> SeeInvisibleModule.readValue555(seeInvisibleModule);
    }

    public static boolean readValue555(SeeInvisibleModule seeInvisibleModule) {
        return seeInvisibleModule.lmb_new_0();
    }

}
