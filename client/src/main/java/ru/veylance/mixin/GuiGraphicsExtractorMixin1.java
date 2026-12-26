package ru.veylance.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.AnimationsModule;
import ru.veylance.client.util.GuiEntityPoseState;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin1 {
    @Inject(method = "entity", at = @At("HEAD"))
    private void h904dd(CallbackInfo ci) {
        GuiEntityPoseState.matrix3x2fc = AnimationsModule.resolveMatrix3x2f((GuiGraphicsExtractor)(Object)this);
    }

    @Inject(method = "entity", at = @At("RETURN"))
    private void h6365b(CallbackInfo ci) {
        GuiEntityPoseState.matrix3x2fc = null;
    }
}
