package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntityRenderer.class)
public interface LivingEntityRendererAccessor {
    @Invoker("setupRotations")
    void veylance$setupRotations(LivingEntityRenderState livingEntityRenderState, PoseStack poseStack, float f, float f2);

    @Invoker("scale")
    void veylance$scale(LivingEntityRenderState livingEntityRenderState, PoseStack poseStack);

    @Invoker("addLayer")
    boolean veylance$addLayer(RenderLayer renderLayer);
}
