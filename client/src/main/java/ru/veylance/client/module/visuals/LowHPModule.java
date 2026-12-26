package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.SliderSetting;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;

public final class LowHPModule extends ClientModule implements HudElement {
    private final SliderSetting thresholdSetting = (SliderSetting)this.addSetting(new SliderSetting("threshold", "Threshold", 10, 70, 5, 35, "%"));
    private final SliderSetting sliderSetting47 = (SliderSetting)this.addSetting(new SliderSetting("intensity", "Intensity", 20, 100, 5, 70, "%"));
    private final BooleanSetting heartbeatSetting = (BooleanSetting)this.addSetting(new BooleanSetting("heartbeat", "Heartbeat", true));
    private final BooleanSetting hurtflashSetting = (BooleanSetting)this.addSetting(new BooleanSetting("hurtflash", "Hurt flash", true));
    private float ratio1520;
    private float ratio1521;
    private float ratio1522;
    private float ratio1523 = -1.0F;
    private long stamp458;

    public LowHPModule() {
        super("lowhp", "LowHP", ModuleCategory.VISUALS, "hud-heart", 0.0F, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        LocalPlayer player = Minecraft.getInstance().player;
        long l = System.nanoTime();
        float f = this.stamp458 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp458) / 1.0E9F);
        this.stamp458 = l;
        if (player != null && !ModuleSuspension.isSuspended()) {
            float obj = Math.max(1.0F, player.getMaxHealth());
            float f2 = player.getHealth() + player.getAbsorptionAmount();
            float f3 = obj * this.thresholdSetting.getValue().intValue() / 100.0F;
            boolean flag = this.isEnabled() && !player.isCreative() && !player.isSpectator() && player.isAlive();
            float f4 = flag && f2 < f3 ? 1.0F - f2 / f3 : 0.0F;
            this.ratio1520 = this.ratio1520 + (f4 - this.ratio1520) * (1.0F - (float)Math.exp(-f * (f4 > this.ratio1520 ? 6.0F : 2.2F)));
            if (flag && this.hurtflashSetting.getValue() && this.ratio1523 >= 0.0F && player.getHealth() < this.ratio1523 - 0.01F) {
                this.ratio1521 = 1.0F;
            }

            this.ratio1523 = player.getHealth();
            this.ratio1521 = Math.max(0.0F, this.ratio1521 - f * 2.6F);
            float f5 = 1.0F;
            if (this.heartbeatSetting.getValue() && this.ratio1520 > 0.01F) {
                float obj2 = 1.15F - 0.6F * this.ratio1520;
                this.ratio1522 = (this.ratio1522 + f / obj2) % 1.0F;
                f5 = 0.55F + 0.45F * Math.max(bump(this.ratio1522, 0.0F), 0.7F * bump(this.ratio1522, 0.2F));
            }

            float obj4 = Math.min(1.0F, (this.ratio1520 * (0.45F + 0.55F * this.ratio1520) * f5 + this.ratio1521 * 0.6F) * this.sliderSetting47.getValue().intValue() / 100.0F);
            if (!(obj4 < 0.01F)) {
                int obj3 = Math.round(obj4 * 235.0F) << 24 | 12587036;
                float f6 = graphics.guiWidth();
                float f7 = graphics.guiHeight();
                float f8 = Math.min(f6, f7) * (0.22F + 0.16F * obj4);
                GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;

                for (int i = 0; i < 2; i++) {
                    graphics.pose().pushMatrix();
                    if (i == 1) {
                        graphics.pose().translate(f6, f7);
                        graphics.pose().rotate((float) Math.PI);
                    }

                    instance.render186(graphics, 0.0F, 0.0F, f6, f8, 0.0F, obj3, 1);
                    instance.render186(graphics, 0.0F, 0.0F, f8, f7, 0.0F, obj3, 2);
                    graphics.pose().popMatrix();
                }
            }
        } else {
            this.ratio1520 = this.ratio1521 = 0.0F;
            this.ratio1523 = -1.0F;
        }
    }

    private static float bump(float f, float f2) {
        float obj = f - f2;
        if (!(obj < 0.0F) && !(obj > 0.28F)) {
            return obj < 0.06F ? obj / 0.06F : 1.0F - (obj - 0.06F) / 0.22F;
        } else {
            return 0.0F;
        }
    }
}
