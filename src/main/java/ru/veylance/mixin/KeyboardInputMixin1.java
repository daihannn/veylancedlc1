package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.movement.BaggerModule;
import ru.veylance.client.util.ClientActionQueue;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.movement.NoFallModule;
import ru.veylance.client.module.movement.SpiderModule;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin1 extends ClientInput {
    @Inject(method = "tick", at = @At("HEAD"))
    private void hc615f(CallbackInfo ci) {
        BaggerModule baggerModule = (BaggerModule)ModuleRegistry.INSTANCE.getByClass(BaggerModule.class);
        if (baggerModule != null && baggerModule.isValid10()) {
            Minecraft.getInstance().options.keyJump.setDown(true);
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void h09704(CallbackInfo ci) {
        SpiderModule spiderModule = (SpiderModule)ModuleRegistry.INSTANCE.getByClass(SpiderModule.class);
        Boolean flag = spiderModule == null ? null : spiderModule.isValid18();
        if (flag != null && flag != this.keyPresses.jump()) {
            Input keyPresses = this.keyPresses;
            this.keyPresses = new Input(
                keyPresses.forward(), keyPresses.backward(), keyPresses.left(), keyPresses.right(), flag, keyPresses.shift(), keyPresses.sprint()
            );
        }

        NoFallModule noFallModule = (NoFallModule)ModuleRegistry.INSTANCE.getByClass(NoFallModule.class);
        if (noFallModule != null) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
                this.keyPresses = noFallModule.resolveInput3(player, this.keyPresses);
            }
        }

        if (ClientActionQueue.hasActiveLocks()) {
            this.keyPresses = Input.EMPTY;
            this.moveVector = Vec2.ZERO;
            LocalPlayer player2 = Minecraft.getInstance().player;
            if (player2 != null) {
                player2.setSprinting(false);
            }
        }
    }
}
