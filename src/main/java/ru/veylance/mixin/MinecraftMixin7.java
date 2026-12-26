package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin7 {
    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void h67ad6(boolean flag, CallbackInfo ci) {
        AutoCrystallModule obj = ModuleRegistry.INSTANCE == null ? null : (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
        if (obj != null && obj.isValid2() && !flag) {
            ci.cancel();
        }

    }
}
