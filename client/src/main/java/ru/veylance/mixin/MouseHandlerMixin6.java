package ru.veylance.mixin;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.veylance.client.module.visuals.CameraSettingsModule;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin6 {
    @Redirect(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void hd6eda(LocalPlayer player, double d, double d2) {
        double[] obj = CameraSettingsModule.interpolate25(d, d2);
        player.turn(obj[0], obj[1]);
    }
}
