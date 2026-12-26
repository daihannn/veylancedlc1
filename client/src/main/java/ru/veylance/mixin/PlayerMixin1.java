package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.veylance.client.module.movement.WaterSpeedModule;

@Mixin(Player.class)
public abstract class PlayerMixin1 {
    @ModifyExpressionValue(
        method = "travel",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getLookAngle()Lnet/minecraft/world/phys/Vec3;")
    )
    private Vec3 ha4361(Vec3 vec) {
        if (!((Object)this instanceof LocalPlayer)) {
            return vec;
        }

        WaterSpeedModule obj = WaterSpeedModule.active();
        return obj == null ? vec : obj.resolveVec313(vec);
    }
}
