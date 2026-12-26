package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRenderer.class)
public interface GameRendererAccessor {
    @Invoker("bobHurt")
    void veylance$bobHurt(CameraRenderState cameraRenderState, PoseStack poseStack);

    @Invoker("bobView")
    void veylance$bobView(CameraRenderState cameraRenderState, PoseStack poseStack);
}
