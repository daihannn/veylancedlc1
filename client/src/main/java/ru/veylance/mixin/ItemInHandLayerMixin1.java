package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.cosmetic.KnifeCosmeticRenderer;
import ru.veylance.client.cosmetic.RemoteCosmeticResolver;

@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin1 {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void h9e784(
        ArmedEntityRenderState armedEntityRenderState,
        ItemStackRenderState itemStackRenderState,
        ItemStack stack,
        HumanoidArm humanoidArm,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int i,
        CallbackInfo ci
    ) {
        if (armedEntityRenderState instanceof AvatarRenderState avatarRenderState) {
            KnifeCosmeticRenderer.captureThirdPersonItem(itemStackRenderState, stack, humanoidArm == HumanoidArm.LEFT, RemoteCosmeticResolver.playerFromRenderState(avatarRenderState));
        }
    }

    @Inject(method = "submitArmWithItem", at = @At("RETURN"))
    private void h84ebb(
        ArmedEntityRenderState armedEntityRenderState,
        ItemStackRenderState itemStackRenderState,
        ItemStack stack,
        HumanoidArm humanoidArm,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int i,
        CallbackInfo ci
    ) {
        KnifeCosmeticRenderer.clearThirdPersonItem();
    }
}
