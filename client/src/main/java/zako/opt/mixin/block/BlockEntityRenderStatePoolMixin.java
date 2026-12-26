package zako.opt.mixin.block;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.PistonHeadRenderer;
import net.minecraft.client.renderer.blockentity.SpawnerRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.SpawnerRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.entity.PooledState;
import zako.opt.feature.Features;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderStatePoolMixin {
    @WrapOperation(
        method = "tryExtractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;createRenderState()Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;"
        )
    )
    private BlockEntityRenderState zakoopt$pooled(
        BlockEntityRenderer<?, ?> renderer, Operation<BlockEntityRenderState> original, @Local(argsOnly = true) BlockEntity blockEntity
    ) {
        Class<?> type = renderer.getClass();
        if (Features.FEWER_ALLOCATIONS.on && (type == ChestRenderer.class || type == SpawnerRenderer.class || type == PistonHeadRenderer.class)) {
            PooledState pooled = (PooledState)blockEntity;
            if (pooled.zakoopt$stateOwner() == renderer) {
                BlockEntityRenderState state = (BlockEntityRenderState)pooled.zakoopt$state();
                if (state instanceof SpawnerRenderState spawner) {
                    spawner.displayEntity = null;
                }

                return state;
            } else {
                BlockEntityRenderState state = original.call(renderer);
                pooled.zakoopt$setState(state, renderer);
                return state;
            }
        } else {
            return original.call(renderer);
        }
    }
}
