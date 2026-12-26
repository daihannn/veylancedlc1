package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.UiComponent3;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.StartupSplash;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {
    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    @Final
    private ReloadInstance reload;
    @Shadow
    @Final
    private boolean fadeIn;
    @Shadow
    private long fadeOutStart;
    @Shadow
    private long fadeInStart;
    @Unique
    public float veylance$progress;
    @Unique
    public long veylance$lastFrame;
    @Unique private long veylance$logoStart;

    @Inject(method = "registerTextures", at = @At("TAIL"))
    private static void h29f9a(TextureManager textureManager, CallbackInfo ci) {
        UiComponent3.process20(textureManager);
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void h56fcc(GuiGraphicsExtractor graphics, int i, int i2, float f, CallbackInfo ci) {
        if (!ModuleSuspension.isSuspended()) {
            ci.cancel();
            long millis = Util.getMillis();
            if (this.veylance$logoStart == 0) this.veylance$logoStart = millis;
            if (this.fadeIn && this.fadeInStart == -1L) {
                this.fadeInStart = millis;
            }

            StartupSplash.update(!this.fadeIn);
            if (this.fadeOutStart > -1L && !StartupSplash.hasFinished()) {
                this.fadeOutStart = millis;
            }

            float obj = this.fadeOutStart > -1L ? (float)(millis - this.fadeOutStart) / 650.0F : -1.0F;
            float f2 = this.fadeInStart > -1L ? (float)(millis - this.fadeInStart) / 400.0F : -1.0F;
            Screen screen2 = this.minecraft.gui.screen();
            float f3;
            float f4;
            if (obj >= 0.0F) {
                if (screen2 != null) {
                    screen2.extractRenderStateWithTooltipAndSubtitles(graphics, 0, 0, f);
                } else {
                    this.minecraft.gui.hud.extractDeferredSubtitles();
                }

                graphics.nextStratum();
                f4 = 1.0F - UiComponent3.smooth(obj * 1.8F);
                f3 = 1.0F - UiComponent3.smooth((obj - 0.3F) / 0.7F);
            } else if (!this.fadeIn) {
                f3 = 1.0F;
                f4 = 1.0F;
                UiComponent3.process19();
            } else {
                boolean obj2 = screen2 != null && f2 < 1.0F;
                if (obj2) {
                    screen2.extractRenderStateWithTooltipAndSubtitles(graphics, i, i2, f);
                } else {
                    this.minecraft.gui.hud.extractDeferredSubtitles();
                }

                graphics.nextStratum();
                f3 = UiComponent3.smooth(f2);
                f4 = UiComponent3.smooth(f2 * 1.4F - 0.3F);
                if (!obj2) {
                    UiComponent3.process19();
                }
            }

            float obj3 = this.veylance$lastFrame == 0L ? 0.016F : Math.min(0.1F, (float)(millis - this.veylance$lastFrame) / 1000.0F);
            this.veylance$lastFrame = millis;
            float f5 = obj >= 0.0F ? 1.0F : this.reload.getActualProgress();
            this.veylance$progress = Math.max(
                this.veylance$progress, this.veylance$progress + (f5 - this.veylance$progress) * (1.0F - (float)Math.exp(-obj3 * 7.0F))
            );
            UiComponent3.draw(graphics, f3, f4, this.veylance$progress, this.minecraft.getWindow().getGuiScale(), (millis-this.veylance$logoStart)/1000F, Math.max(0F,obj));
            if (obj >= 1.0F) {
                StartupSplash.reset();
                this.minecraft.gui.setOverlay(null);
            }
        }

    }
}
