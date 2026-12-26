package ru.veylance.mixin;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.WidgetSoundSuppression;

@Mixin(AbstractWidget.class)
public abstract class AbstractWidgetMixin {
    @Inject(method = "playDownSound", at = @At("HEAD"), cancellable = true)
    private void h6974e(SoundManager soundManager, CallbackInfo ci) {
        if (WidgetSoundSuppression.isMuted(this)) {
            ci.cancel();
        }

    }
}
