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
import ru.veylance.client.module.player.AutoBrewModule;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(value = LocalPlayer.class, priority = 1050)
public abstract class LocalPlayerMixin13 {
    @WrapMethod(method = "aiStep")
    private void veylance$brewPhysicsScope(Operation<Void> operation) {
        if (BackgroundClientManager.check6()) {
            operation.call();
        } else {
            AutoBrewModule autoBrewModule = (AutoBrewModule)ModuleRegistry.INSTANCE.getByClass(AutoBrewModule.class);
            LocalPlayer player = (LocalPlayer)(Object)this;
            Minecraft minecraft = Minecraft.getInstance();
            if (autoBrewModule != null) {
                autoBrewModule.beforeMovement(minecraft, player);
            }

            try {
                operation.call();
            } finally {
                if (autoBrewModule != null) {
                    autoBrewModule.afterPhysics(minecraft, player);
                }
            }
        }
    }

    @WrapMethod(method = "sendChanges")
    private void veylance$brewNetworkScope(Operation<Void> operation) {
        if (BackgroundClientManager.check6()) {
            operation.call();
        } else {
            AutoBrewModule autoBrewModule = (AutoBrewModule)ModuleRegistry.INSTANCE.getByClass(AutoBrewModule.class);
            LocalPlayer player = (LocalPlayer)(Object)this;
            Minecraft minecraft = Minecraft.getInstance();
            if (autoBrewModule != null) {
                autoBrewModule.beforeSync(minecraft, player);
            }

            try {
                operation.call();
            } finally {
                if (autoBrewModule != null) {
                    autoBrewModule.afterSync(minecraft, player);
                }
            }
        }
    }

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/ClientInput;tick()V", shift = Shift.AFTER))
    private void hb22ed(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            AutoBrewModule autoBrewModule = (AutoBrewModule)ModuleRegistry.INSTANCE.getByClass(AutoBrewModule.class);
            if (autoBrewModule != null) {
                autoBrewModule.prepareMovementInput(Minecraft.getInstance(), (LocalPlayer)(Object)this);
            }
        }
    }

    @Inject(method = "applyInput", at = @At("RETURN"))
    private void hb96b7(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            AutoBrewModule autoBrewModule = (AutoBrewModule)ModuleRegistry.INSTANCE.getByClass(AutoBrewModule.class);
            if (autoBrewModule != null) {
                autoBrewModule.correctMovementInput(Minecraft.getInstance(), (LocalPlayer)(Object)this);
            }
        }
    }
}
