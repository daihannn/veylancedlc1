package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin {
    @WrapOperation(
        method = "*",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;disconnectFromWorld(Lnet/minecraft/network/chat/Component;)V")
    )
    private void h91645(Minecraft mc, Component component, Operation<Void> operation) {
        BackgroundClientManager.INSTANCE.process7(() -> ClientRuntimeAdapters.execStep980(operation, mc, component));
    }
}
