package ru.veylance.mixin;

import com.mojang.blaze3d.audio.SoundBuffer;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.ClientRuntimeAdapters;
import ru.veylance.client.cosmetic.KnifeSounds;
import ru.veylance.client.util.Exceptions;

@Mixin(SoundBufferLibrary.class)
public abstract class SoundBufferLibraryMixin {
    @Shadow
    @Final
    private Map<Identifier, CompletableFuture<SoundBuffer>> cache;

    @Inject(method = "getCompleteBuffer", at = @At("HEAD"), cancellable = true)
    private void hcb1ea(Identifier id, CallbackInfoReturnable<CompletableFuture<SoundBuffer>> cir) {
        try {
            byte[] obj = KnifeSounds.readBytes(id);
            if (obj != null) {
                cir.setReturnValue(
                    this.cache
                        .computeIfAbsent(
                            id, var1x -> CompletableFuture.supplyAsync(() -> (SoundBuffer)ClientRuntimeAdapters.resolveObject749(obj), Util.nonCriticalIoPool())
                        )
                );
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
