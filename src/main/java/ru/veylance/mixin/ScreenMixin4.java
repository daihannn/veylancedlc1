package ru.veylance.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ClientScreen2;
import ru.veylance.client.util.TooltipAnimation;

@Mixin(Screen.class)
public abstract class ScreenMixin4 {
    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("HEAD"))
    private void h4558d(GuiGraphicsExtractor graphics, int i, int i2, float f, CallbackInfo ci) {
        ClientScreen2.render30((Screen)(Object)this, graphics);
    }

    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("RETURN"))
    private void h04879(GuiGraphicsExtractor graphics, int i, int i2, float f, CallbackInfo ci) {
        TooltipAnimation.finishFrame(graphics);
        ClientScreen2.end();
    }
}
