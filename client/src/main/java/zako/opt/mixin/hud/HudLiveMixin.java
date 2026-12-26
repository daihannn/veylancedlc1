package zako.opt.mixin.hud;

import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.Exceptions;
import zako.opt.hud.HudCache;

@Mixin(Hud.class)
public class HudLiveMixin {
    @Inject(method = {"extractCameraOverlays", "extractCrosshair"}, at = @At("HEAD"), cancellable = true)
    private void zakoopt$live(CallbackInfo ci) {
        try {
            if (HudCache.suppressLiveParts) {
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }
}
