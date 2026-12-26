package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.AutoGlowstoneModule;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin10 {
    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void h55f9b(boolean flag, CallbackInfo ci) {
        if (!flag && AutoGlowstoneModule.keeps_digging((Minecraft)(Object)this)) {
            ci.cancel();
        }

    }
}
