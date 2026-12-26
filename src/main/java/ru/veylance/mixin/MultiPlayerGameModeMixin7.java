package ru.veylance.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.NoFriendDamageModule;
import ru.veylance.client.util.Exceptions;

@Mixin(value = MultiPlayerGameMode.class, priority = 500)
public abstract class MultiPlayerGameModeMixin7 {
    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void h4cac8(Player player, Entity entity, CallbackInfo ci) {
        try {
            if (NoFriendDamageModule.blocks(entity)) {
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
