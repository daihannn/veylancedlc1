package ru.veylance.mixin;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import com.mojang.blaze3d.platform.FramerateLimitTracker.FramerateThrottleReason;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FramerateLimitTracker.class)
public abstract class FramerateLimitTrackerMixin2 {
    @Inject(method = "getThrottleReason", at = @At("RETURN"), cancellable = true)
    private void h08bb5(CallbackInfoReturnable<FramerateThrottleReason> cir) {
        FramerateThrottleReason returnValue = cir.getReturnValue();
        boolean flag = returnValue == FramerateThrottleReason.OUT_OF_LEVEL_MENU;
        boolean flag2 = returnValue == FramerateThrottleReason.SHORT_AFK || returnValue == FramerateThrottleReason.LONG_AFK;
        if (flag || flag2 && Minecraft.getInstance().level == null) {
            cir.setReturnValue(FramerateThrottleReason.NONE);
        }

    }
}
