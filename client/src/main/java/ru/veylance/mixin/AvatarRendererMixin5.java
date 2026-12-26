package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.BikeRideController;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin5 {
    @Inject(
        method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void h495cc(AvatarRenderState avatarRenderState, PoseStack poseStack, float f, float f2, CallbackInfo ci) {
        if (BikeRideController.INSTANCE.check45(avatarRenderState, poseStack)) {
            ci.cancel();
        }

    }
}
