package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin2 {
    @Redirect(
        method = {"onMove", "handleAccumulatedMovement", "grabMouse"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isWindowActive()Z")
    )
    private boolean h60e65(Minecraft mc) {
        return mc.getWindow().isFocused();
    }
}
