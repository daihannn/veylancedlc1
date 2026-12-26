package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.movement.ElytraMotionModule;
import ru.veylance.client.module.visuals.FreeCameraModule;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin2 {
    @ModifyExpressionValue(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isControlledCamera()Z"))
    private boolean hd7b1c(boolean flag) {
        if (BackgroundClientManager.check6()) {
            return flag;
        }

        if (!flag) {
            return false;
        }

        ElytraMotionModule obj = ElytraMotionModule.active();
        return (obj == null || !obj.check217()) && FreeCameraModule.resolveFreeCameraModule() == null;
    }
}
