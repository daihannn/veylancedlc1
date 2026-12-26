package zako.opt.mixin.gl;

import com.mojang.renderpearl.backend.opengl.GlStateManager;
import org.lwjgl.opengl.GL30;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.Exceptions;
import zako.opt.feature.Features;

@Mixin(GlStateManager.class)
public class GlStateManagerMixin {
    @Shadow
    private static int readFbo;
    @Shadow
    private static int writeFbo;

    @Inject(method = "_glBindFramebuffer", at = @At("HEAD"), cancellable = true)
    private static void zakoopt$singleBind(int target, int fbo, CallbackInfo ci) {
        try {
            if (target == 36160 && readFbo != fbo && writeFbo != fbo && Features.MICRO_OPTS.on) {
                GL30.glBindFramebuffer(36160, fbo);
                readFbo = fbo;
                writeFbo = fbo;
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
