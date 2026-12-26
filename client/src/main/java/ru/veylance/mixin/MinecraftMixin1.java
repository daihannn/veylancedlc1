package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin1 {
    @Inject(method = "tick", at = @At("HEAD"))
    private void h67f45(CallbackInfo ci) {
        AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
        if (attackAuraModule != null) {
            attackAuraModule.process148();
        }
    }

    @Inject(method = "pauseIfInactive", at = @At("HEAD"), cancellable = true)
    private void h63cee(CallbackInfo ci) {
        Minecraft obj = (Minecraft)(Object)this;
        AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
        if (!obj.getWindow().isFocused()
            && attackAuraModule != null
            && attackAuraModule.isEnabled()
            && obj.level != null
            && obj.player != null
            && obj.player.isAlive()
            && obj.player.connection.hasClientLoaded()) {
            ci.cancel();
        }

    }
}
