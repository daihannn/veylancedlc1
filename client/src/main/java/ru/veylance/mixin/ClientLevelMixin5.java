package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity.RemovalReason;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.gui.CrystalBurstRenderer;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin5 {
    @Inject(method = "removeEntity", at = @At("HEAD"))
    private void ha10ff(int i, RemovalReason removalReason, CallbackInfo ci) {
        CrystalBurstRenderer.update202((ClientLevel)(Object)this, i, removalReason);
    }
}
