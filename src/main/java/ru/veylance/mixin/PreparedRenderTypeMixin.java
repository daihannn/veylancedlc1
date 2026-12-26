package ru.veylance.mixin;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import ru.veylance.client.gui.EspOutlineRenderer;

@Mixin(PreparedRenderType.class)
public abstract class PreparedRenderTypeMixin {
    @ModifyArg(
        method = "draw",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;getCompiledPipeline(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;)Lcom/mojang/renderpearl/api/pipeline/CompiledRenderPipeline;"
        )
    )
    private RenderPipeline h9295d(RenderPipeline renderPipeline) {
        return EspOutlineRenderer.resolveRenderPipeline(renderPipeline);
    }
}
