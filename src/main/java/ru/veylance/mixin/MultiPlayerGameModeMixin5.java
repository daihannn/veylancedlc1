package ru.veylance.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin5 {
    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void h55c56(Player player, Entity entity, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep973(this, player, entity, ci);
    }

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void h86be4(Player player, Entity entity, EntityHitResult entityHitResult, InteractionHand interactionHand, CallbackInfoReturnable<InteractionResult> cir) {
        ClientRuntimeAdapters.execStep987(this, player, entity, entityHitResult, interactionHand, cir);
    }

    @Inject(method = "handlePickItemFromEntity", at = @At("HEAD"), cancellable = true)
    private void hed397(Entity entity, boolean flag, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep994(this, entity, flag, ci);
    }
}
