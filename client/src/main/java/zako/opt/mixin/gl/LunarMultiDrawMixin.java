package zako.opt.mixin.gl;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zako.opt.gl.LunarMultiDraw;

@Mixin(targets = "com.mojang.renderpearl.backend.opengl.GlCommandEncoder")
public class LunarMultiDrawMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void zakoopt$keepMultiDraw(CallbackInfo ci) {
        LunarMultiDraw.keep(this);
    }
}
