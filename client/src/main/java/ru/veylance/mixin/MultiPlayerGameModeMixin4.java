package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin4 {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void hcad18(LocalPlayer player, InteractionHand interactionHand, BlockHitResult blockHitResult, CallbackInfoReturnable<InteractionResult> cir) {
        ClientRuntimeAdapters.execStep1026(this, player, interactionHand, blockHitResult, cir);
    }
}
