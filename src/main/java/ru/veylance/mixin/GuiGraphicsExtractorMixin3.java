package ru.veylance.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiGraphicsExtractor.ScissorStack;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ClientScreen2;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin3 {
    @Shadow
    @Final
    public ScissorStack scissorStack;

    @Inject(method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V", at = @At("HEAD"), cancellable = true)
    private void veylance$text(Font font, FormattedCharSequence formattedCharSequence, int i, int i2, int i3, boolean flag, CallbackInfo ci) {
        if (ClientScreen2.active()) {
            ClientScreen2.text((GuiGraphicsExtractor)(Object)this, formattedCharSequence, i, i2, i3, this.scissorStack.peek());
            ci.cancel();
        }

    }

    @Inject(method = "centeredText(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void veylance$centeredString(Font font, String str, int i, int i2, int i3, CallbackInfo ci) {
        if (ClientScreen2.active() && str != null) {
            ClientScreen2.render32((GuiGraphicsExtractor)(Object)this, Component.literal(str).getVisualOrderText(), i, i2, i3, this.scissorStack.peek());
            ci.cancel();
        }

    }

    @Inject(method = "centeredText(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V", at = @At("HEAD"), cancellable = true)
    private void veylance$centeredComponent(Font font, Component component, int i, int i2, int i3, CallbackInfo ci) {
        if (ClientScreen2.active()) {
            ClientScreen2.render32((GuiGraphicsExtractor)(Object)this, component.getVisualOrderText(), i, i2, i3, this.scissorStack.peek());
            ci.cancel();
        }

    }

    @Inject(method = "centeredText(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;III)V", at = @At("HEAD"), cancellable = true)
    private void veylance$centeredSequence(Font font, FormattedCharSequence formattedCharSequence, int i, int i2, int i3, CallbackInfo ci) {
        if (ClientScreen2.active()) {
            ClientScreen2.render32((GuiGraphicsExtractor)(Object)this, formattedCharSequence, i, i2, i3, this.scissorStack.peek());
            ci.cancel();
        }

    }
}
