package zako.opt.block;

import lombok.Generated;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import zako.opt.feature.Features;

public final class BlockEntityDistance {
    public static boolean inDistance(BlockEntityRenderer renderer, BlockEntity blockEntity, Vec3 camera) {
        if (Features.MICRO_OPTS.fewerChecks && blockEntity.getLevel() != null) {
            CachedValidity cache = (CachedValidity)blockEntity;
            long tick = blockEntity.getLevel().getGameTime();
            if (cache.zakoopt$distanceTick() != tick) {
                cache.zakoopt$setInDistance(renderer.shouldRender(blockEntity, camera), tick);
            }

            return cache.zakoopt$inDistance();
        } else {
            return renderer.shouldRender(blockEntity, camera);
        }
    }

    public static boolean culledEarly(BlockEntityRenderDispatcher dispatcher, BlockEntity blockEntity, Vec3 camera) {
        return camera != null && culled(dispatcher.getRenderer(blockEntity), blockEntity, camera);
    }

    public static boolean culled(BlockEntityRenderer renderer, BlockEntity blockEntity, Vec3 camera) {
        return Features.BLOCK_ENTITY_EARLY_CULL.on
            && renderer != null
            && camera != null
            && (!inDistance(renderer, blockEntity, camera) || BlockEntityOcclusion.hidden(blockEntity, camera));
    }

    @Generated
    private BlockEntityDistance() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
