package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(value = LocalPlayer.class, priority = 900)
public abstract class LocalPlayerMixin14 {
    @Inject(method = "clientSideCloseContainer", at = @At("RETURN"))
    private void h11ed5(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
            if (inventoryMoveModule != null) {
                inventoryMoveModule.update137(Minecraft.getInstance());
            }
        }
    }

    @Inject(method = "sendChanges", at = @At("RETURN"))
    private void h32a0e(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
            if (inventoryMoveModule != null) {
                inventoryMoveModule.update139(Minecraft.getInstance(), (LocalPlayer)(Object)this);
            }
        }
    }

    @Inject(method = "sendChanges", at = @At("HEAD"))
    private void h1b270(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
            if (inventoryMoveModule != null) {
                inventoryMoveModule.update136((LocalPlayer)(Object)this);
            }
        }
    }

    @Inject(method = "canStartSprinting", at = @At("HEAD"), cancellable = true)
    private void h3e910(CallbackInfoReturnable<Boolean> cir) {
        if (!BackgroundClientManager.check6()) {
            InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
            if (inventoryMoveModule != null && inventoryMoveModule.check228((LocalPlayer)(Object)this)) {
                cir.setReturnValue(false);
            }
        }

    }
}
