package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.DeltaTracker.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.movement.NoFallModule;
import ru.veylance.client.module.movement.TimerModule;

@Mixin(Timer.class)
public abstract class DeltaTrackerTimerMixin {
    @ModifyExpressionValue(method = "advanceGameTime", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/floats/FloatUnaryOperator;apply(F)F"))
    private float h7668a(float f) {
        NoFallModule noFallModule = (NoFallModule)ModuleRegistry.INSTANCE.getByClass(NoFallModule.class);
        if (noFallModule != null && noFallModule.compute177() < 1.0F) {
            return f / noFallModule.compute177();
        }

        TimerModule timerModule = (TimerModule)ModuleRegistry.INSTANCE.getByClass(TimerModule.class);
        return timerModule == null ? f : f / timerModule.compute184();
    }
}
