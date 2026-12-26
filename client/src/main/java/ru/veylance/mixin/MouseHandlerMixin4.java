package ru.veylance.mixin;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.visuals.SpatialModule;
import ru.veylance.client.util.Exceptions;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin4 {
    @Shadow
    private double xpos;
    @Shadow
    private double ypos;

    @Inject(method = "getScaledXPos(Lcom/mojang/blaze3d/platform/Window;)D", at = @At("RETURN"), cancellable = true)
    private void h14d9a(Window window, CallbackInfoReturnable<Double> cir) {
        try {
            if (SpatialModule.active()) {
                cir.setReturnValue((double)SpatialModule.resolveVector3f6(MouseHandler.getScaledXPos(window, this.xpos), MouseHandler.getScaledYPos(window, this.ypos)).x);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Inject(method = "getScaledYPos(Lcom/mojang/blaze3d/platform/Window;)D", at = @At("RETURN"), cancellable = true)
    private void h53f6a(Window window, CallbackInfoReturnable<Double> cir) {
        try {
            if (SpatialModule.active()) {
                cir.setReturnValue((double)SpatialModule.resolveVector3f6(MouseHandler.getScaledXPos(window, this.xpos), MouseHandler.getScaledYPos(window, this.ypos)).y);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
