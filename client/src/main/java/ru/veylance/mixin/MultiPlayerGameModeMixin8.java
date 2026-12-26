package ru.veylance.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin8 {
    @Inject(method = {"useItemOn", "useItem", "interact"}, at = @At("HEAD"), cancellable = true)
    private void h64a4b(CallbackInfoReturnable<InteractionResult> cir) {
        ClientRuntimeAdapters.execStep975(this, cir);
    }

    @Inject(method = {"dropItem", "attack", "piercingAttack", "handlePickItemFromBlock", "handlePickItemFromEntity"}, at = @At("HEAD"), cancellable = true)
    private void h47f03(CallbackInfo ci) {
        ClientRuntimeAdapters.execStep996(this, ci);
    }

    @Inject(method = {"destroyBlock", "startDestroyBlock", "continueDestroyBlock"}, at = @At("HEAD"), cancellable = true)
    private void h6d0fc(CallbackInfoReturnable<Boolean> cir) {
        ClientRuntimeAdapters.execStep985(this, cir);
    }
}
