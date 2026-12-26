package ru.veylance.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin({Entity.class, AbstractMinecart.class})
public abstract class EntityMixin2 {
    @Redirect(
        method = "push(Lnet/minecraft/world/entity/Entity;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;push(DDD)V"),
        require = 1
    )
    private void h413f9(Entity entity, double d, double d2, double d3) {
        ClientRuntimeAdapters.execStep995(this, entity, d, d2, d3);
    }
}
