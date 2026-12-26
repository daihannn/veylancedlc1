package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(targets = "net.minecraft.client.gui.Hud$HeartType")
public abstract class HudHeartTypeMixin {
    @WrapOperation(
        method = "forPlayer",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;hasEffect(Lnet/minecraft/core/Holder;)Z")
    )
    private static boolean h82eb0(Player player, Holder<MobEffect> holder, Operation<Boolean> operation) {
        return ClientRuntimeAdapters.evalCheck544(player, holder, operation);
    }
}
