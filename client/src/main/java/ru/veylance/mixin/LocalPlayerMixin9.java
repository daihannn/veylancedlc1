package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.TriggerBotModule;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin9 {
    @Inject(method = "canStartSprinting", at = @At("HEAD"), cancellable = true)
    private void h35448(CallbackInfoReturnable<Boolean> cir) {
        if (!BackgroundClientManager.check6()) {
            AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
            if (attackAuraModule != null && attackAuraModule.check71((LocalPlayer)(Object)this)) {
                cir.setReturnValue(false);
            } else if (TriggerBotModule.check88((LocalPlayer)(Object)this)) {
                cir.setReturnValue(false);
            }
        }

    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void h8a0ca(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
            if (attackAuraModule != null) {
                attackAuraModule.update33(Minecraft.getInstance(), (LocalPlayer)(Object)this);
            }
        }
    }

    @Inject(method = "aiStep", at = @At("RETURN"))
    private void hc28df(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
            if (attackAuraModule != null) {
                attackAuraModule.update32(Minecraft.getInstance(), (LocalPlayer)(Object)this);
            }
        }
    }

    @Inject(method = "applyInput", at = @At("RETURN"))
    private void h44fad(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
            if (attackAuraModule != null) {
                attackAuraModule.update35(Minecraft.getInstance(), (LocalPlayer)(Object)this);
            }
        }
    }

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/ClientInput;tick()V", shift = Shift.AFTER))
    private void hbd5e6(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
            if (attackAuraModule != null) {
                attackAuraModule.update37(Minecraft.getInstance(), (LocalPlayer)(Object)this);
            }
        }
    }

    @Inject(method = "sendChanges", at = @At("HEAD"))
    private void h71495(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
            if (attackAuraModule != null) {
                attackAuraModule.update34(Minecraft.getInstance(), (LocalPlayer)(Object)this);
            }
        }
    }

    @Inject(method = "sendChanges", at = @At("RETURN"))
    private void h4b626(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
            if (attackAuraModule != null) {
                attackAuraModule.update31(Minecraft.getInstance(), (LocalPlayer)(Object)this);
            }
        }
    }
}
