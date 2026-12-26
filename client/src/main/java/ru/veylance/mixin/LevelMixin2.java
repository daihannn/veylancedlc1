package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.visuals.AtmosphereModule;

@Mixin(Level.class)
public abstract class LevelMixin2 {
    @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
    private void h7ea89(float f, CallbackInfoReturnable<Float> cir) {
        if ((Object)this instanceof ClientLevel) {
            float obj = AtmosphereModule.compute197();
            if (obj >= 0.0F) {
                cir.setReturnValue(obj);
            }
        }

    }

    @Inject(method = "getThunderLevel", at = @At("HEAD"), cancellable = true)
    private void h72a7b(float f, CallbackInfoReturnable<Float> cir) {
        if ((Object)this instanceof ClientLevel) {
            float obj = AtmosphereModule.compute198();
            if (obj >= 0.0F) {
                cir.setReturnValue(obj);
            }
        }

    }
}
