package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.veylance.client.module.visuals.ChunkAnimationModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin2 {
    @WrapOperation(
        method = "extractVisibleBlockEntities",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/SectionRenderDispatcher$RenderSection;getVisibility(JJ)F")
    )
    private float hb4b25(RenderSection renderSection, long l, long l2, Operation<Float> operation) {
        float obj = operation.call(renderSection, l, l2);
        ChunkAnimationModule chunkAnimationModule = (ChunkAnimationModule)ModuleRegistry.INSTANCE.getByClass(ChunkAnimationModule.class);
        return chunkAnimationModule != null && chunkAnimationModule.hasMatch23(renderSection, l) ? 0.0F : obj;
    }

    @WrapOperation(
        method = "isEntityVisible",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;isSectionCompiledAndVisible(Lnet/minecraft/core/BlockPos;J)Z")
    )
    private boolean haf9f1(LevelRenderer levelRenderer, BlockPos blockPos, long arg, Operation<Boolean> op, @Local(argsOnly = true) Entity entity2) {
        if (!op.call(levelRenderer, blockPos, arg)) {
            return false;
        }

        ChunkAnimationModule chunkAnimationModule = (ChunkAnimationModule)ModuleRegistry.INSTANCE.getByClass(ChunkAnimationModule.class);
        return chunkAnimationModule == null || !chunkAnimationModule.hasMatch24(entity2, levelRenderer, blockPos);
    }
}
