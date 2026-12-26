package zako.opt.mixin.gl;

import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.backend.opengl.GlTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.Exceptions;
import zako.opt.feature.Features;
import zako.opt.gl.SharedDepthFbos;

@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlCommandEncoder")
public class GlCommandEncoderDepthClearMixin {
    @Inject(method = "clearDepthTexture", at = @At("HEAD"), cancellable = true)
    private void zakoopt$clearInPlace(GpuTexture depth, double value, CallbackInfo ci) {
        try {
            if (Features.FBO_SHARE.on && depth instanceof GlTexture gl && !gl.isClosed() && SharedDepthFbos.clear(gl.glId(), value)) {
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
