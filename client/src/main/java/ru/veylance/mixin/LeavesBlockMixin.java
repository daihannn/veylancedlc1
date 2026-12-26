package ru.veylance.mixin;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.misc.FPSBoosterModule;

@Mixin(LeavesBlock.class)
public abstract class LeavesBlockMixin {
    @Inject(method = "skipRendering", at = @At("HEAD"), cancellable = true)
    private void hebac3(BlockState state, BlockState state2, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (FPSBoosterModule.check126() && state2.getBlock() instanceof LeavesBlock) {
            cir.setReturnValue(true);
        }

    }
}
