package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.combat.NoFriendDamageModule;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin13 {
    @Shadow
    public HitResult hitResult;

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void hafdd3(CallbackInfoReturnable<Boolean> cir) {
        HitResult hitResult = this.hitResult;
        if (hitResult instanceof EntityHitResult && NoFriendDamageModule.blocks(((EntityHitResult)hitResult).getEntity())) {
            cir.setReturnValue(false);
        }

    }
}
