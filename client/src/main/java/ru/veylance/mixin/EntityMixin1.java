package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.BikeRideController;

@Mixin(Entity.class)
public abstract class EntityMixin1 {
    @Inject(method = "walkingStepSound", at = @At("HEAD"), cancellable = true)
    private void hc0ea9(BlockPos pos, BlockState state, CallbackInfo ci) {
        Entity obj = (Entity)(Object)this;
        if (obj.level().isClientSide()) {
            BikeRideController instance = BikeRideController.INSTANCE;
            if (obj == Minecraft.getInstance().player ? instance.check50() : instance.check49(obj.getId())) {
                ci.cancel();
            }
        }

    }
}
