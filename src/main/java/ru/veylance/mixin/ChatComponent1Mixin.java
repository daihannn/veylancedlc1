package ru.veylance.mixin;

import net.minecraft.client.multiplayer.chat.GuiMessage.Line;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ChatLineRenderState;

@Mixin(targets = "net.minecraft.client.gui.components.ChatComponent$1")
public abstract class ChatComponent1Mixin {
    @Inject(method = "accept", at = @At("HEAD"))
    private void hba33a(Line line, int i, float f, CallbackInfo ci) {
        ChatLineRenderState.currentLine = line;
    }

    @Inject(method = "accept", at = @At("RETURN"))
    private void h0f924(Line line, int i, float f, CallbackInfo ci) {
        ChatLineRenderState.currentLine = null;
    }
}
