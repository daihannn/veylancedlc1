package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.movement.WaterSpeedModule;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin4 {
    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;canStartSprinting()Z"))
    private boolean h4bf58(boolean flag) {
        if (BackgroundClientManager.check6()) {
            return flag;
        }

        LocalPlayer obj = (LocalPlayer)(Object)this;
        WaterSpeedModule waterSpeedModule = WaterSpeedModule.active();
        return flag || waterSpeedModule != null && waterSpeedModule.hasMatch17(obj) && !obj.isSprinting();
    }

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSwimming()Z", ordinal = 1))
    private boolean h0d3ab(boolean flag) {
        if (BackgroundClientManager.check6()) {
            return flag;
        }

        WaterSpeedModule obj = WaterSpeedModule.active();
        return flag || obj != null && obj.hasMatch17((LocalPlayer)(Object)this);
    }
}
