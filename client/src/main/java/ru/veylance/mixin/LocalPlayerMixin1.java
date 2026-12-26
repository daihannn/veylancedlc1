package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(value = LocalPlayer.class, priority = 1100)
public abstract class LocalPlayerMixin1 {
    @WrapMethod(method = "aiStep")
    private void veylance$crystalPhysicsScope(Operation<Void> operation) {
        if (BackgroundClientManager.check6()) {
            operation.call();
        } else {
            AutoCrystallModule autoCrystallModule = (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
            LocalPlayer player = (LocalPlayer)(Object)this;
            Minecraft minecraft = Minecraft.getInstance();
            if (autoCrystallModule != null) {
                autoCrystallModule.update41(minecraft, player);
            }

            try {
                operation.call();
            } finally {
                if (autoCrystallModule != null) {
                    autoCrystallModule.update38(minecraft, player);
                }
            }
        }
    }

    @WrapMethod(method = "sendChanges")
    private void veylance$crystalNetworkScope(Operation<Void> operation) {
        if (BackgroundClientManager.check6()) {
            operation.call();
        } else {
            AutoCrystallModule autoCrystallModule = (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
            LocalPlayer player = (LocalPlayer)(Object)this;
            Minecraft minecraft = Minecraft.getInstance();
            if (autoCrystallModule != null) {
                autoCrystallModule.update42(minecraft, player);
            }

            try {
                operation.call();
            } finally {
                if (autoCrystallModule != null) {
                    autoCrystallModule.update39(minecraft, player);
                }
            }
        }
    }

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/ClientInput;tick()V", shift = Shift.AFTER))
    private void hb23d0(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            AutoCrystallModule autoCrystallModule = (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
            if (autoCrystallModule != null) {
                autoCrystallModule.update48(Minecraft.getInstance(), (LocalPlayer)(Object)this);
            }
        }
    }

    @Inject(method = "applyInput", at = @At("RETURN"))
    private void h62655(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            AutoCrystallModule autoCrystallModule = (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
            if (autoCrystallModule != null) {
                autoCrystallModule.update43(Minecraft.getInstance(), (LocalPlayer)(Object)this);
            }
        }
    }
}
