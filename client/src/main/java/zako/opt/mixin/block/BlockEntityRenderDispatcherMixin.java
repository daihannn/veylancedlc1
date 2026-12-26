package zako.opt.mixin.block;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.block.CachedValidity;
import zako.opt.feature.Features;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin {
    @WrapOperation(
        method = "tryExtractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/entity/BlockEntityType;isValid(Lnet/minecraft/world/level/block/state/BlockState;)Z"
        )
    )
    private boolean zakoopt$cachedValid(
        BlockEntityType<?> type, BlockState state, Operation<Boolean> original, BlockEntity blockEntity, float partialTick, CrumblingOverlay crumbling
    ) {
        if (!Features.SIGN_CACHE.on) {
            return original.call(type, state);
        }

        CachedValidity cache = (CachedValidity)blockEntity;
        if (cache.zakoopt$validState() != state) {
            cache.zakoopt$setValid(state, original.call(type, state));
        }

        return cache.zakoopt$valid();
    }

    @WrapOperation(
        method = "tryExtractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;shouldRender(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/phys/Vec3;)Z"
        )
    )
    private boolean zakoopt$cachedDistance(BlockEntityRenderer<BlockEntity, ?> renderer, BlockEntity blockEntity, Vec3 camera, Operation<Boolean> original) {
        if (Features.MICRO_OPTS.fewerChecks && blockEntity.getLevel() != null) {
            CachedValidity cache = (CachedValidity)blockEntity;
            long tick = blockEntity.getLevel().getGameTime();
            if (cache.zakoopt$distanceTick() != tick) {
                cache.zakoopt$setInDistance(original.call(renderer, blockEntity, camera), tick);
            }

            return cache.zakoopt$inDistance();
        } else {
            return original.call(renderer, blockEntity, camera);
        }
    }
}
