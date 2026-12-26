package ru.veylance.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.AnimationsModule;

@Mixin(Hud.class)
public abstract class HudMixin6 {
    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    @Final
    private PlayerTabOverlay tabList;

    @Inject(method = "extractTabList", at = @At("HEAD"), cancellable = true)
    private void hc4ba4(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        Scoreboard scoreboard = this.minecraft.level.getScoreboard();
        Objective displayObjective = scoreboard.getDisplayObjective(DisplaySlot.LIST);
        Float f = AnimationsModule.compute195(
            this.minecraft.options.keyPlayerList.isDown()
                && (!this.minecraft.isLocalServer() || this.minecraft.player.connection.getListedOnlinePlayers().size() > 1 || displayObjective != null)
        );
        if (f != null) {
            ci.cancel();
            if (f <= 0.001F) {
                this.tabList.setVisible(false);
            } else {
                this.tabList.setVisible(true);
                graphics.nextStratum();
                float f2 = f * f * (3.0F - 2.0F * f);
                float f3 = graphics.guiWidth() / 2.0F;
                graphics.pose().pushMatrix();

                try {
                    graphics.pose().translate(f3, -(1.0F - f2) * 16.0F);
                    graphics.pose().scale(0.9F + 0.1F * f2, Math.max(0.05F, f2));
                    graphics.pose().translate(-f3, 0.0F);
                    this.tabList.extractRenderState(graphics, graphics.guiWidth(), scoreboard, displayObjective);
                } finally {
                    graphics.pose().popMatrix();
                }
            }
        }

    }
}
