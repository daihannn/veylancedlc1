package ru.veylance.mixin;

import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.QueuedCommandScheduler;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin4 {
    @Inject(method = "handleChatInput", at = @At("HEAD"))
    private void h667f5(String str, boolean flag, CallbackInfo ci) {
        QueuedCommandScheduler.setInterceptCooldown(true);
    }

    @Inject(method = "handleChatInput", at = @At("RETURN"))
    private void hfd6c9(String str, boolean flag, CallbackInfo ci) {
        QueuedCommandScheduler.setInterceptCooldown(false);
    }
}
