package zako.opt.mixin.entity;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.Exceptions;
import zako.opt.feature.Features;

@Mixin(ItemEntity.class)
public abstract class ItemEntityRestMixin {
    @Unique
    private static final int ZAKOOPT$FULL_TICK = 20;
    @Shadow
    private int age;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void zakoopt$rest(CallbackInfo ci) {
        try {
            ItemEntity self = (ItemEntity)(Object)this;
            if ((self.tickCount + self.getId()) % 20 != 0
                && Features.RESTING_ITEMS.on
                && self.onGround()
                && !self.isInWater()
                && self.getDeltaMovement().horizontalDistanceSqr() <= 1.0E-5F
                && self.level() instanceof ClientLevel) {
                if (this.age != -32768) {
                    this.age++;
                }

                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
