package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.BackTrackModule;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin17 {
    @Inject(method = "runTick", at = @At("HEAD"))
    private void hae55f(boolean flag, CallbackInfo ci) {
        BackTrackModule.update50((Minecraft)(Object)this);
    }

}
