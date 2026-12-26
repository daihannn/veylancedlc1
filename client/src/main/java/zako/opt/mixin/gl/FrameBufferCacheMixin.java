package zako.opt.mixin.gl;

import com.mojang.renderpearl.backend.opengl.DirectStateAccess;
import com.mojang.renderpearl.backend.opengl.FrameBufferAttachment;
import com.mojang.renderpearl.backend.opengl.FrameBufferCache;
import com.mojang.renderpearl.backend.opengl.FrameBufferCache.CacheKey;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.List;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zako.opt.gl.SharedDepthFbos;

@Mixin(FrameBufferCache.class)
public class FrameBufferCacheMixin {
    @Shadow
    @Final
    private Object2IntMap<CacheKey> cache;

    @Inject(method = "getFbo", at = @At("RETURN"))
    private void zakoopt$rememberDepth(
        DirectStateAccess dsa, List<FrameBufferAttachment> colors, FrameBufferAttachment depth, CallbackInfoReturnable<Integer> cir
    ) {
        if (depth != null && depth.fboMipLevel() == 0) {
            SharedDepthFbos.remember(depth.glId(), cir.getReturnValueI());
        }
    }

    @Inject(method = "destroyFbo", at = @At("HEAD"))
    private void zakoopt$forget(CacheKey key, CallbackInfo ci) {
        if (this.cache.containsKey(key)) {
            SharedDepthFbos.forget(this.cache.getInt(key));
        }
    }
}
