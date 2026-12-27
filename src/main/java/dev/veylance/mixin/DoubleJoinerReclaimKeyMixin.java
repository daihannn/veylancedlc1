package dev.veylance.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.veylance.misc.DoubleJoiner.DoubleJoiner;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=KeyboardHandler.class, priority=2000)
public abstract class DoubleJoinerReclaimKeyMixin {
    @Inject(method="keyPress", at=@At("HEAD"), cancellable=true)
    private void doublejoin$reclaim(long window,int action,KeyEvent key,CallbackInfo ci) {
        Minecraft client=Minecraft.getInstance();
        if(client.getWindow()!=null && window==client.getWindow().handle() && client.isWindowActive()
            && action==InputConstants.PRESS && key.key()==InputConstants.KEY_F10 && DoubleJoiner.controlActive()) {
            DoubleJoiner.reclaim();
            ci.cancel();
        }
    }
}
