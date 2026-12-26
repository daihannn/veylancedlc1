package ru.veylance.mixin;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.misc.AppleFarmerModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(FramerateLimitTracker.class)
public abstract class FramerateLimitTrackerMixin1 {
    @Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
    private void hca67a(CallbackInfoReturnable<Integer> cir) {
        AppleFarmerModule appleFarmerModule = (AppleFarmerModule)ModuleRegistry.INSTANCE.getByClass(AppleFarmerModule.class);
        if (appleFarmerModule != null) {
            cir.setReturnValue(appleFarmerModule.computeIndex91(cir.getReturnValue()));
        }

    }
}
