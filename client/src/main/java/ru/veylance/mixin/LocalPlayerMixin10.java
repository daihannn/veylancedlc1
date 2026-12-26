package ru.veylance.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.AppleFarmerModule;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin10 {
    @Inject(method = "tick", at = @At("HEAD"))
    private void h14d5c(CallbackInfo ci) {
        AppleFarmerModule obj = AppleFarmerModule.of((LocalPlayer)(Object)this);
        if (obj != null) {
            obj.update83((LocalPlayer)(Object)this);
        }
    }
}
