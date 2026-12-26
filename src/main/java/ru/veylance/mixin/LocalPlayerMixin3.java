package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.movement.SprintModule;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin3 {
    @Shadow
    @Final
    protected Minecraft minecraft;

    @Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Input;sprint()Z"), require = 1)
    private boolean h5a6d6(Input input) {
        if (BackgroundClientManager.check6()) {
            return input.sprint();
        }

        if (input.sprint()) {
            return true;
        }

        ClientModule byId = ModuleRegistry.INSTANCE.getById("sprint");
        return byId instanceof SprintModule && ((SprintModule)byId).isValid19(this.minecraft, (LocalPlayer)(Object)this);
    }
}
