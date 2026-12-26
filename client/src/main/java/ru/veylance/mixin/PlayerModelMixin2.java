package ru.veylance.mixin;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.BikeRideController;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin2 {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("RETURN"))
    private void h1ce5c(AvatarRenderState avatarRenderState, CallbackInfo ci) {
        BikeRideController.INSTANCE.process125((PlayerModel)(Object)this, avatarRenderState);
    }
}
