package zako.opt.mixin.block;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.block.CachedLight;
import zako.opt.feature.Features;

@Mixin(BlockEntityRenderState.class)
public class BlockEntityRenderStateMixin {
    @WrapOperation(
        method = "extractBase",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/LightCoordsUtil;getLightCoords(Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/core/BlockPos;)I"
        )
    )
    private static int zakoopt$cachedLight(
        BlockAndLightGetter level, BlockPos pos, Operation<Integer> original, BlockEntity blockEntity, BlockEntityRenderState state, CrumblingOverlay crumbling
    ) {
        if (Features.LOOKUP_CACHES.on && level instanceof Level world) {
            CachedLight cache = (CachedLight)blockEntity;
            long tick = world.getGameTime();
            if (cache.zakoopt$lightTick() != tick) {
                cache.zakoopt$setLight(original.call(level, pos), tick);
            }

            return cache.zakoopt$light();
        } else {
            return original.call(level, pos);
        }
    }
}
