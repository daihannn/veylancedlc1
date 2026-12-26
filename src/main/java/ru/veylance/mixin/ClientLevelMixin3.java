package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin3 {
    @Inject(method = "addEntity", at = @At("RETURN"))
    private void hc2f64(Entity entity, CallbackInfo ci) {
        AutoCrystallModule autoCrystallModule = (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
        if (autoCrystallModule != null) {
            autoCrystallModule.update44((ClientLevel)(Object)this, entity);
        }
    }

    @Inject(method = "handleBlockChangedAck", at = @At("RETURN"))
    private void hec64e(int i, CallbackInfo ci) {
        AutoCrystallModule autoCrystallModule = (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
        if (autoCrystallModule != null) {
            autoCrystallModule.update46((ClientLevel)(Object)this, i);
        }
    }
}
