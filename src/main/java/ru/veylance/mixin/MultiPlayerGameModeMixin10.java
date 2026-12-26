package ru.veylance.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.player.AutoBrewModule;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin10 {
    @Inject(method = "handleContainerInput", at = @At("HEAD"), cancellable = true)
    private void hc8494(int i, int i2, int i3, ContainerInput containerInput, Player player, CallbackInfo ci) {
        AutoBrewModule.onContainerClick();
    }
}
