package zako.opt.mixin.entity;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.util.Exceptions;
import zako.opt.feature.Features;

@Mixin(LivingEntity.class)
public class LivingEntityScaleMixin {
    @Unique
    private long zakoopt$scaleTime = Long.MIN_VALUE;
    @Unique
    private float zakoopt$scale;

    @Inject(method = "getScale", at = @At("HEAD"), cancellable = true)
    private void zakoopt$cachedScale(CallbackInfoReturnable<Float> cir) {
        try {
            if (Features.LOOKUP_CACHES.on
                && this.zakoopt$scaleTime == ((LivingEntity)(Object)this).level().getGameTime()
                && ((LivingEntity)(Object)this).level().isClientSide()) {
                cir.setReturnValue(this.zakoopt$scale);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Inject(method = "getScale", at = @At("RETURN"))
    private void zakoopt$keepScale(CallbackInfoReturnable<Float> cir) {
        this.zakoopt$scale = cir.getReturnValueF();
        this.zakoopt$scaleTime = ((LivingEntity)(Object)this).level().getGameTime();
    }
}
