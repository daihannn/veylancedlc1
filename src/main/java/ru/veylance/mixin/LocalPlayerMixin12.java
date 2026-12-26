package ru.veylance.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.combat.killaura.InteractionRotationState;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin12 {
    @Redirect(method = {"sendChanges", "sendPosition"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getYRot()F"))
    private float hc4e89(LocalPlayer player) {
        return BackgroundClientManager.check6() ? player.getYRot() : InteractionRotationState.yaw(player);
    }

    @Redirect(method = {"sendChanges", "sendPosition"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getXRot()F"))
    private float h7acb2(LocalPlayer player) {
        return BackgroundClientManager.check6() ? player.getXRot() : InteractionRotationState.pitch(player);
    }

    @Inject(method = "sendChanges", at = @At("RETURN"))
    private void hae33d(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            InteractionRotationState.clearAfterMovement((LocalPlayer)(Object)this);
        }
    }
}
