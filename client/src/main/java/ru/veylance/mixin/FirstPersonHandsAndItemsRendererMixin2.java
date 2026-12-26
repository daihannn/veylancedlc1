package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.veylance.client.cosmetic.KnifeCosmeticRenderer;

@Mixin(value = FirstPersonHandsAndItemsRenderer.class, priority = 500)
public abstract class FirstPersonHandsAndItemsRendererMixin2 {
    @WrapWithCondition(
        method = "submitHandsWithItems",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;submitArmWithItem(Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"
        ),
        require = 2
    )
    private boolean hd12a0(
        FirstPersonHandsAndItemsRenderer firstPersonHandsAndItemsRenderer,
        PlayerRenderState playerRenderState,
        FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState,
        float f,
        float f2,
        InteractionHand interactionHand,
        float f3,
        ItemStack itemStack,
        float f4,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int i,
        @Share("knifeAttachedOffhand") LocalBooleanRef localBooleanRef
    ) {
        if (interactionHand == InteractionHand.OFF_HAND) {
            return !localBooleanRef.get();
        } else if (!firstPersonHandsAndItemsRenderState.isScoping && playerRenderState.avatarRenderState != null && KnifeCosmeticRenderer.replacesLocalStack(itemStack)) {
            localBooleanRef.set(KnifeCosmeticRenderer.submitFirstPersonHands(poseStack, submitNodeCollector, i, playerRenderState.avatarRenderState, firstPersonHandsAndItemsRenderState));
            return false;
        } else {
            return true;
        }
    }
}
