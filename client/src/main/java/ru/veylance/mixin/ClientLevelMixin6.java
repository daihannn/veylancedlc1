package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.api.BackgroundClientManager;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin6 {
    @Inject(method = "disconnect", at = @At("HEAD"))
    private void hfba37(Component component, CallbackInfo ci) {
        Screen obj = Minecraft.getInstance().gui.screen();
        if (!(obj instanceof PauseScreen) && !(obj instanceof ConfirmScreen)) {
            BackgroundClientManager.INSTANCE.apply1();
        } else {
            BackgroundClientManager.INSTANCE.process6();
        }
    }
}
