package ru.veylance.mixin;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.SilentHeadState;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin1 {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("RETURN"))
    private void h92471(AvatarRenderState avatarRenderState, CallbackInfo ci) {
        if (((SilentHeadState)avatarRenderState).veylance$hasSilentHead() && (avatarRenderState.isFallFlying || !(avatarRenderState.swimAmount <= 0.0F))) {
            ModelPart head = ((PlayerModel)(Object)this).head;
            head.xRot = (float)Math.toRadians(avatarRenderState.xRot);
            head.yRot = (float)Math.toRadians(avatarRenderState.yRot);
        }
    }
}
