package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.api.BackgroundClientManager;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin14 {
    @Inject(method = "setLevel", at = @At("HEAD"), cancellable = true)
    private void h3e791(ClientLevel level2, CallbackInfo ci) {
        if (BackgroundClientManager.check6()) {
            ((Minecraft)(Object)this).level = level2;
            ci.cancel();
        }

    }

    @Inject(method = "setCameraEntity", at = @At("HEAD"), cancellable = true)
    private void hae43a(Entity entity, CallbackInfo ci) {
        if (BackgroundClientManager.check6()) {
            ci.cancel();
        }

    }

    @Inject(method = "setScreenAndShow", at = @At("HEAD"), cancellable = true)
    private void h8c2fe(Screen screen, CallbackInfo ci) {
        if (BackgroundClientManager.check6()) {
            ci.cancel();
        }

    }
}
