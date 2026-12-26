package zako.opt.mixin.block;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.block.BlockEntityDistance;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherCullWrapMixin {
    @Shadow
    private Vec3 cameraPos;

    @WrapOperation(
        method = "tryExtractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderDispatcher;getRenderer(Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;"
        )
    )
    private BlockEntityRenderer<?, ?> zakoopt$earlyCullRenderer(
        BlockEntityRenderDispatcher self, BlockEntity blockEntity, Operation<BlockEntityRenderer<?, ?>> original
    ) {
        BlockEntityRenderer<?, ?> renderer = original.call(self, blockEntity);
        return BlockEntityDistance.culled(renderer, blockEntity, this.cameraPos) ? null : renderer;
    }
}
