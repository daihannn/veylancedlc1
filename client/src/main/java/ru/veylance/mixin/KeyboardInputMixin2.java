package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin2 {
    @Inject(method = "tick", at = @At("HEAD"))
    private void hce8e1(CallbackInfo ci) {
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
        if (inventoryMoveModule != null) {
            inventoryMoveModule.update140(Minecraft.getInstance(), (ClientInput)(Object)this);
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void h5e309(CallbackInfo ci) {
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
        if (inventoryMoveModule != null) {
            inventoryMoveModule.update143(Minecraft.getInstance(), (ClientInput)(Object)this);
        }
    }
}
