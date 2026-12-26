package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.veylance.client.module.visuals.ChunkAnimationModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin2 {
    @WrapOperation(
        method = "extractSectionDrawGroups",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/SectionRenderDispatcher$RenderSection;getVisibility(JJ)F")
    )
    private float h994f1(RenderSection renderSection, long l, long l2, Operation<Float> operation) {
        float obj = operation.call(renderSection, l, l2);
        ChunkAnimationModule chunkAnimationModule = (ChunkAnimationModule)ModuleRegistry.INSTANCE.getByClass(ChunkAnimationModule.class);
        return chunkAnimationModule == null ? obj : chunkAnimationModule.interpolate26(renderSection, l, obj);
    }
}
