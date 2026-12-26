package zako.opt.mixin.hud;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.bench.MonitorScreen;
import zako.opt.hud.HudCache;

@Mixin(GameRenderer.class)
public class GameRendererHudMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render()V"))
    private void zakoopt$drawHud(GuiRenderer renderer, Operation<Void> original) {
        if (!HudCache.active()) {
            if (MonitorScreen.shown() != null && !this.minecraft.gui.hud.isHidden()) {
                MonitorScreen.shown().drawOver(new GuiGraphicsExtractor(this.minecraft, ((GameRenderer)(Object)this).gameRenderState().guiRenderState, 0, 0));
            }

            original.call(renderer);
        } else {
            if (!HudCache.skipExtraction()) {
                HudCache.drawIntoTexture(() -> original.call(renderer));
            }

            if (!this.minecraft.gui.hud.isHidden()) {
                GuiGraphicsExtractor graphics = new GuiGraphicsExtractor(this.minecraft, ((GameRenderer)(Object)this).gameRenderState().guiRenderState, 0, 0);
                HudInvoker hud = (HudInvoker)this.minecraft.gui.hud;
                DeltaTracker deltaTracker = this.minecraft.getDeltaTracker();
                hud.zakoopt$extractCameraOverlays(graphics, deltaTracker);
                hud.zakoopt$extractCrosshair(graphics, deltaTracker);
                if (MonitorScreen.shown() != null) {
                    MonitorScreen.shown().drawOver(graphics);
                }

                original.call(renderer);
            }

            HudCache.composite();
        }
    }
}
