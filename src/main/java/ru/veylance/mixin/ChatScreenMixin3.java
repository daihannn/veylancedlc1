package ru.veylance.mixin;

import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin3 {
    @Inject(method = "handleChatInput", at = @At("HEAD"), cancellable = true)
    private void hda637(String str, boolean flag, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep1037(this, str, flag, ci);
    }
}
