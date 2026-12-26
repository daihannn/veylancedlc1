package zako.opt.mixin.hud;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.DeltaTracker.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.hud.HudCache;
import zako.opt.hud.HudDelta;

@Mixin(Timer.class)
public class DeltaTrackerHudMixin {
    @ModifyReturnValue(method = "getGameTimeDeltaTicks", at = @At("RETURN"))
    private float zakoopt$hudDelta(float delta) {
        return HudCache.suppressLiveParts ? HudDelta.sinceRefresh() : delta;
    }
}
