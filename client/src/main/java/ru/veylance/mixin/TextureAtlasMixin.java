package ru.veylance.mixin;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.FPSBoosterModule;
import ru.veylance.client.util.Exceptions;

@Mixin(TextureAtlas.class)
public abstract class TextureAtlasMixin {
    @Shadow
    @Final
    private Identifier location;

    @Inject(method = "cycleAnimationFrames", at = @At("HEAD"), cancellable = true)
    private void hde528(CallbackInfo ci) {
        try {
            if (TextureAtlas.LOCATION_BLOCKS.equals(this.location) && FPSBoosterModule.check132()) {
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
