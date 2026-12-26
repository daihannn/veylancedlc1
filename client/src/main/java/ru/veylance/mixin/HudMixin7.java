package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.player.KTLeaveModule;

@Mixin(Hud.class)
public abstract class HudMixin7 {
    @ModifyExpressionValue(method = "extractPlayerHealth", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getHealth()F"))
    private float h300f2(float f) {
        return KTLeaveModule.check258() ? KTLeaveModule.compute188() : f;
    }

    @Inject(method = "setTitle", at = @At("HEAD"), cancellable = true)
    private void hc7272(Component component, CallbackInfo ci) {
        if (KTLeaveModule.check258()) {
            ci.cancel();
        }

    }

    @Inject(method = "setSubtitle", at = @At("HEAD"), cancellable = true)
    private void h5cb33(Component component, CallbackInfo ci) {
        if (KTLeaveModule.check258()) {
            ci.cancel();
        }

    }
}
