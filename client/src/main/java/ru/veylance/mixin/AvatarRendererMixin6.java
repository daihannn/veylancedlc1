package ru.veylance.mixin;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.cosmetic.CosmeticRenderLayer;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin6 {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
        at = @At("TAIL")
    )
    private void h32cc9(Avatar avatar, AvatarRenderState avatarRenderState, float f, CallbackInfo ci) {
        if (avatar instanceof Player player && !avatarRenderState.isSpectator && !avatarRenderState.isInvisible) {
            int obj = CosmeticRenderLayer.computeIndex68(player);
            if (obj != 0) {
                if ((obj & 1) != 0) {
                    avatarRenderState.showHat = false;
                }

                if ((obj & 2) != 0) {
                    avatarRenderState.showCape = false;
                }
            }
        }
    }
}
