package ru.veylance.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.ParticlesModule;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin2 {
    @Inject(method = "attack", at = @At("HEAD"))
    private void hd7b4f(Player player, Entity entity, CallbackInfo ci) {
        ParticlesModule.apply25(player, entity);
        ru.veylance.client.module.combat.MaceHelperModule.onAttack(player, entity);
        ru.veylance.client.util.VisualTargetTracker.onAttack(player,entity);
    }
}
