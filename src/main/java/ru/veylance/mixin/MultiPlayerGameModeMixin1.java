package ru.veylance.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin1 {
    @Inject(method = "destroyBlock", at = @At("HEAD"))
    private void hc7b36(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        ClientRuntimeAdapters.execStep1029(this, pos, cir);
    }
}
