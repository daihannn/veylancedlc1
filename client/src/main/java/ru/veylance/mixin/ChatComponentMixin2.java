package ru.veylance.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage.Line;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ChatLineRenderState;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin2 {
    @Inject(method = "lambda$extractRenderState$1", at = @At("HEAD"))
    private static void h12b86(CallbackInfo ci2, @Local(argsOnly = true) Line line) {
        ChatLineRenderState.currentLine = line;
    }

    @Inject(method = "lambda$extractRenderState$1", at = @At("RETURN"))
    private static void h66800(CallbackInfo ci) {
        ChatLineRenderState.currentLine = null;
    }
}
