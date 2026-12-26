package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.AimAssistModule;
import ru.veylance.client.module.combat.AimBotModule;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin1 {
    @Inject(method = "handleAccumulatedMovement", at = @At("HEAD"))
    private void h7917a(CallbackInfo ci) {
        AimBotModule.update30(Minecraft.getInstance());
        AimAssistModule.update28(Minecraft.getInstance());
    }

    @Inject(method = "handleAccumulatedMovement", at = @At("RETURN"))
    private void h1bbca(CallbackInfo ci) {
        AimBotModule.update29(Minecraft.getInstance());
        AimAssistModule.update27(Minecraft.getInstance());
    }
}
