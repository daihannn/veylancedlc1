package ru.veylance.mixin;

import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.FreeCameraModule;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin4 extends ClientInput {
    @Inject(method = "tick", at = @At("RETURN"))
    private void haadfc(CallbackInfo ci) {
        if (FreeCameraModule.invoke11()) {
            this.keyPresses = Input.EMPTY;
            this.moveVector = Vec2.ZERO;
        }
    }
}
