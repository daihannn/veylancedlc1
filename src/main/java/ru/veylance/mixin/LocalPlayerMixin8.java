package ru.veylance.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.player.NoPushModule;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin8 {
    @Inject(method = "moveTowardsClosestSpace(DD)V", at = @At("HEAD"), cancellable = true)
    private void h82d5b(double d, double d2, CallbackInfo ci) {
        NoPushModule noPushModule = (NoPushModule)ModuleRegistry.INSTANCE.getByClass(NoPushModule.class);
        if (noPushModule != null && noPushModule.check270((LocalPlayer)(Object)this)) {
            ci.cancel();
        }

    }
}
