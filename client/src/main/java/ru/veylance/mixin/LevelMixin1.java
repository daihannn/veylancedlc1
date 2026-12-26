package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.misc.AppleFarmerModule;

@Mixin(Level.class)
public abstract class LevelMixin1 {
    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("RETURN"))
    private void h44bbf(BlockPos pos, BlockState state, int i, int i2, CallbackInfoReturnable<Boolean> cir) {
        if ((Object)this instanceof ClientLevel level) {
            AppleFarmerModule obj = AppleFarmerModule.of(level);
            if (obj != null) {
                obj.update81(level, pos, state);
            }
        }
    }
}
