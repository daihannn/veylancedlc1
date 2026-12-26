package zako.opt.mixin.block;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner.Combiner;
import net.minecraft.world.level.block.DoubleBlockCombiner.NeighborCombineResult;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.block.CachedLight;
import zako.opt.block.ChestFunctions;
import zako.opt.block.TickCached;
import zako.opt.feature.Features;

@Mixin(ChestRenderer.class)
public class ChestRendererMixin {
    @Unique
    private static final String EXTRACT = "extractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/client/renderer/blockentity/state/ChestRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V";
    @Unique
    private static final Float ZAKOOPT$SHUT = 0.0F;
    @Unique
    private static final Quaternionf ZAKOOPT$TURN = new Quaternionf();

    @WrapOperation(
        method = "extractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/client/renderer/blockentity/state/ChestRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/ChestBlock;combine(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Z)Lnet/minecraft/world/level/block/DoubleBlockCombiner$NeighborCombineResult;"
        )
    )
    private NeighborCombineResult<?> zakoopt$cachedCombine(
        ChestBlock block,
        BlockState state,
        Level level,
        BlockPos pos,
        boolean ignoreBlocked,
        Operation<NeighborCombineResult<?>> original,
        BlockEntity blockEntity,
        ChestRenderState renderState,
        float partialTick,
        Vec3 camera,
        CrumblingOverlay crumbling
    ) {
        if (!Features.BLOCK_ENTITY_CACHE.on) {
            return original.call(block, state, level, pos, ignoreBlocked);
        }

        TickCached cache = (TickCached)blockEntity;
        long tick = level.getGameTime();
        if (cache.zakoopt$cachedTick() != tick || cache.zakoopt$cached() == null) {
            cache.zakoopt$setCached(original.call(block, state, level, pos, ignoreBlocked), tick);
        }

        return (NeighborCombineResult<?>)cache.zakoopt$cached();
    }

    @WrapOperation(
        method = "extractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/client/renderer/blockentity/state/ChestRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
        at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/ints/Int2IntFunction;applyAsInt(I)I")
    )
    private int zakoopt$cachedPairLight(
        Int2IntFunction combiner,
        int light,
        Operation<Integer> original,
        BlockEntity blockEntity,
        ChestRenderState renderState,
        float partialTick,
        Vec3 camera,
        CrumblingOverlay crumbling
    ) {
        Level level = blockEntity.getLevel();
        if (Features.MICRO_OPTS.stableResults && level != null) {
            CachedLight cache = (CachedLight)blockEntity;
            long tick = level.getGameTime();
            if (cache.zakoopt$pairLightTick() != tick) {
                cache.zakoopt$setPairLight(original.call(combiner, light), tick);
            }

            return cache.zakoopt$pairLight();
        } else {
            return original.call(combiner, light);
        }
    }

    @WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Ljava/lang/Float;valueOf(F)Ljava/lang/Float;"))
    private Float zakoopt$lid(float value, Operation<Float> original) {
        return value == 0.0F && Features.FEWER_ALLOCATIONS.on ? ZAKOOPT$SHUT : original.call(value);
    }

    @WrapOperation(method = "submit", require = 0, at = @At(value = "INVOKE", target = "Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;"))
    private Quaternionf zakoopt$turn(Axis axis, float degrees, Operation<Quaternionf> original) {
        return Features.FEWER_ALLOCATIONS.on && axis == Axis.YP ? ZAKOOPT$TURN.rotationY(degrees * (float) (Math.PI / 180.0)) : original.call(axis, degrees);
    }

    @WrapOperation(
        method = "extractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/client/renderer/blockentity/state/ChestRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/ChestBlock;opennessCombiner(Lnet/minecraft/world/level/block/entity/LidBlockEntity;)Lnet/minecraft/world/level/block/DoubleBlockCombiner$Combiner;"
        )
    )
    private Combiner<?, ?> zakoopt$openCombiner(
        LidBlockEntity lid,
        Operation<Combiner<?, ?>> original,
        BlockEntity blockEntity,
        ChestRenderState renderState,
        float partialTick,
        Vec3 camera,
        CrumblingOverlay crumbling
    ) {
        Level level = blockEntity.getLevel();
        return Features.FEWER_ALLOCATIONS.on && level != null && ((ChestFunctions)blockEntity).zakoopt$openFn(level.getGameTime()) != null
            ? null
            : original.call(lid);
    }

    @WrapOperation(
        method = "extractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/client/renderer/blockentity/state/ChestRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
        at = @At(value = "NEW", target = "()Lnet/minecraft/client/renderer/blockentity/BrightnessCombiner;")
    )
    private BrightnessCombiner<?> zakoopt$lightCombiner(
        Operation<BrightnessCombiner<?>> original,
        BlockEntity blockEntity,
        ChestRenderState renderState,
        float partialTick,
        Vec3 camera,
        CrumblingOverlay crumbling
    ) {
        Level level = blockEntity.getLevel();
        return Features.FEWER_ALLOCATIONS.on && level != null && ((ChestFunctions)blockEntity).zakoopt$lightFn(level.getGameTime()) != null
            ? null
            : original.call();
    }

    @WrapOperation(
        method = "extractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/client/renderer/blockentity/state/ChestRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
        at = @At(
            value = "INVOKE",
            ordinal = 0,
            target = "Lnet/minecraft/world/level/block/DoubleBlockCombiner$NeighborCombineResult;apply(Lnet/minecraft/world/level/block/DoubleBlockCombiner$Combiner;)Ljava/lang/Object;"
        )
    )
    private Object zakoopt$openFn(
        NeighborCombineResult<?> result,
        Combiner<?, ?> combiner,
        Operation<Object> original,
        BlockEntity blockEntity,
        ChestRenderState renderState,
        float partialTick,
        Vec3 camera,
        CrumblingOverlay crumbling
    ) {
        ChestFunctions cache = (ChestFunctions)blockEntity;
        Level level = blockEntity.getLevel();
        if (combiner == null) {
            return cache.zakoopt$openFn(level.getGameTime());
        }

        Object fn = original.call(result, combiner);
        if (Features.FEWER_ALLOCATIONS.on && level != null) {
            cache.zakoopt$setOpenFn(fn, level.getGameTime());
        }

        return fn;
    }

    @WrapOperation(
        method = "extractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/client/renderer/blockentity/state/ChestRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
        at = @At(
            value = "INVOKE",
            ordinal = 1,
            target = "Lnet/minecraft/world/level/block/DoubleBlockCombiner$NeighborCombineResult;apply(Lnet/minecraft/world/level/block/DoubleBlockCombiner$Combiner;)Ljava/lang/Object;"
        )
    )
    private Object zakoopt$lightFn(
        NeighborCombineResult<?> result,
        Combiner<?, ?> combiner,
        Operation<Object> original,
        BlockEntity blockEntity,
        ChestRenderState renderState,
        float partialTick,
        Vec3 camera,
        CrumblingOverlay crumbling
    ) {
        ChestFunctions cache = (ChestFunctions)blockEntity;
        Level level = blockEntity.getLevel();
        if (combiner == null) {
            return cache.zakoopt$lightFn(level.getGameTime());
        }

        Object fn = original.call(result, combiner);
        if (Features.FEWER_ALLOCATIONS.on && level != null) {
            cache.zakoopt$setLightFn(fn, level.getGameTime());
        }

        return fn;
    }
}
