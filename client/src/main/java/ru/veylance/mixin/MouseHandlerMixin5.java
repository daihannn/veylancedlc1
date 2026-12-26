package ru.veylance.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.killaura.MouseRotationQuantizer;

@Mixin(value = MouseHandler.class, priority = 900)
public abstract class MouseHandlerMixin5 {
    @Shadow
    private double accumulatedDX;
    @Shadow
    private double accumulatedDY;

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void h1cb1b(double d, CallbackInfo ci) {
        MouseRotationQuantizer.recordMouseDeltas(this.accumulatedDX, this.accumulatedDY);
    }

    @Inject(method = "turnPlayer", at = @At("RETURN"))
    private void h34a23(double d, CallbackInfo ci) {
        MouseRotationQuantizer.clearMouseDeltas();
    }
}
