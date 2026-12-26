package ru.veylance.mixin;

import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.ActiveTextCollector.Parameters;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ClientScreen2;

@Mixin(targets = "net.minecraft.client.gui.GuiGraphicsExtractor$RenderingTextCollector")
public abstract class GuiGraphicsExtractorRenderingTextCollectorMixin {
    @Inject(
        method = "accept(Lnet/minecraft/client/gui/TextAlignment;IILnet/minecraft/client/gui/ActiveTextCollector$Parameters;Lnet/minecraft/util/FormattedCharSequence;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void veylance$aligned(TextAlignment textAlignment, int i, int i2, Parameters parameters, FormattedCharSequence formattedCharSequence, CallbackInfo ci) {
        if (ClientScreen2.active() && ClientScreen2.resolveGuiGraphicsExtractor() != null) {
            ClientScreen2.process35(textAlignment, i, i2, parameters, formattedCharSequence);
            ci.cancel();
        }

    }

    @Inject(
        method = "acceptScrolling(Lnet/minecraft/network/chat/Component;IIIIILnet/minecraft/client/gui/ActiveTextCollector$Parameters;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void veylance$scrolling(Component component, int i, int i2, int i3, int i4, int i5, Parameters parameters, CallbackInfo ci) {
        if (ClientScreen2.active() && ClientScreen2.resolveGuiGraphicsExtractor() != null) {
            ClientScreen2.process36(component, i, i2, i3, i4, i5, parameters);
            ci.cancel();
        }

    }
}
