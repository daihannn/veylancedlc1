package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.player.ClickActionModule;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(value = LocalPlayer.class, priority = 1100)
public abstract class LocalPlayerMixin5 {
    @Inject(method = "applyInput", at = @At("HEAD"))
    private void h75847(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            ClickActionModule clickActionModule = (ClickActionModule)ModuleRegistry.INSTANCE.getByClass(ClickActionModule.class);
            if (clickActionModule != null) {
                clickActionModule.update151(Minecraft.getInstance(), (LocalPlayer)(Object)this);
            }
        }
    }

    @Inject(method = "sendChanges", at = @At("HEAD"))
    private void hcad3d(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            ClickActionModule clickActionModule = (ClickActionModule)ModuleRegistry.INSTANCE.getByClass(ClickActionModule.class);
            if (clickActionModule != null) {
                clickActionModule.update148(Minecraft.getInstance(), (LocalPlayer)(Object)this);
            }

            InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
            if (inventoryMoveModule != null && (Object)(Object)this == Minecraft.getInstance().player) {
                inventoryMoveModule.update135(Minecraft.getInstance());
            }
        }
    }
}
