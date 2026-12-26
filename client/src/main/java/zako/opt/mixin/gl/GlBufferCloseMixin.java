package zako.opt.mixin.gl;

import com.mojang.renderpearl.backend.opengl.GlBuffer.Direct;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zako.opt.gl.TexBufferCache;

@Mixin(Direct.class)
public class GlBufferCloseMixin {
    @Inject(method = "close", at = @At("HEAD"))
    private void zakoopt$forget(CallbackInfo ci) {
        TexBufferCache.forget();
    }
}
