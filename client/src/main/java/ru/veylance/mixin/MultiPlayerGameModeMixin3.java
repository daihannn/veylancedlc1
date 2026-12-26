package ru.veylance.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin3 {
    @Inject(method = "attack", at = @At("HEAD"))
    private void h9e489(Player player, Entity entity, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep1009(this, player, entity, ci);
    }
}
