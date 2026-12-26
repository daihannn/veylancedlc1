package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.veylance.client.module.movement.FlyModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin3 {
    @ModifyExpressionValue(method = "tick", at = @At(value = "NEW", target = "(ZZZZZZZ)Lnet/minecraft/world/entity/player/Input;"))
    private Input h4e7ff(Input input) {
        FlyModule flyModule = (FlyModule)ModuleRegistry.INSTANCE.getByClass(FlyModule.class);
        return flyModule == null ? input : flyModule.resolveInput(input);
    }
}
