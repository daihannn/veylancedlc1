package zako.opt.mixin.entity;

import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.util.Exceptions;
import zako.opt.feature.Features;

@Mixin(Display.class)
public abstract class DisplayCullMixin {
    @Shadow
    private boolean noCulling;

    @Inject(method = "affectedByCulling", at = @At("HEAD"), cancellable = true)
    private void zakoopt$cull(CallbackInfoReturnable<Boolean> cir) {
        try {
            if (this.noCulling && Features.DISPLAY_CULL.on) {
                cir.setReturnValue(true);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Inject(method = {"getBoundingBoxForCulling", "getInterpolatedBoundingBox"}, at = @At("HEAD"), cancellable = true)
    private void zakoopt$box(CallbackInfoReturnable<AABB> cir) {
        try {
            if (this.noCulling && Features.DISPLAY_CULL.on) {
                Display self = (Display)(Object)this;
                cir.setReturnValue(new AABB(self.getX() - 4.0, self.getY() - 4.0, self.getZ() - 4.0, self.getX() + 4.0, self.getY() + 4.0, self.getZ() + 4.0));
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
