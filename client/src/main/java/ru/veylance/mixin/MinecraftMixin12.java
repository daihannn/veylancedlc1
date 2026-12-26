package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin12 {
    @Inject(method = "pauseIfInactive", at = @At("HEAD"), cancellable = true)
    private void h28d4c(CallbackInfo ci) {
        ci.cancel();

    }

    @Inject(method = "isWindowActive", at = @At("HEAD"), cancellable = true)
    private void hda36c(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);

    }
}
