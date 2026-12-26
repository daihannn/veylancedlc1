package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin9 {
    @WrapMethod(method = "useItem")
    private InteractionResult veylance$matchNativeUseRotation(Player player, InteractionHand interactionHand, Operation<InteractionResult> operation) {
        return (InteractionResult)ClientRuntimeAdapters.resolveObject748(this, player, interactionHand, operation);
    }
}
