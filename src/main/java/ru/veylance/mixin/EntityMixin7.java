package ru.veylance.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.killaura.MouseRotationQuantizer;

@Mixin(value = Entity.class, priority = 900)
public abstract class EntityMixin7 {
    @Inject(method = "turn", at = @At("HEAD"))
    private void h0e4c1(double d, double d2, CallbackInfo ci) {
        if ((Object)this instanceof LocalPlayer) {
            MouseRotationQuantizer.recordRotationDeltas(d, d2);
        }
    }
}
