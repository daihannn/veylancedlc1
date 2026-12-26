package ru.veylance.mixin;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.SilentHeadState;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin2 {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
        at = @At("RETURN")
    )
    private void h84e3f(Avatar avatar, AvatarRenderState avatarRenderState, float f, CallbackInfo ci) {
        if (((SilentHeadState)avatarRenderState).veylance$hasSilentHead() && avatarRenderState.isFallFlying && avatarRenderState.shouldApplyFlyingYRot) {
            avatarRenderState.yRot = Mth.wrapDegrees(avatarRenderState.yRot + (float)Math.toDegrees(avatarRenderState.flyingYRot) * (avatarRenderState.isUpsideDown ? -1 : 1));
        }
    }

    @Redirect(
        method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;xRot:F")
    )
    private float ha4ac0(AvatarRenderState avatarRenderState) {
        SilentHeadState obj = (SilentHeadState)avatarRenderState;
        return obj.veylance$hasSilentHead() ? obj.veylance$nativeBodyPitch() : avatarRenderState.xRot;
    }
}
