package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ChatHandPicker;
import ru.veylance.client.cosmetic.KnifeCosmeticRenderer;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.SwordPoseController;
import ru.veylance.client.util.TriggerSwingState;
import ru.veylance.client.module.visuals.ViewModelModule;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin4 {
    @WrapMethod(method = "submitArmWithItem")
    private void veylance$identifyHand(
        PlayerRenderState playerRenderState,
        FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState,
        float f,
        float f2,
        InteractionHand interactionHand,
        float f3,
        ItemStack stack,
        float f4,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int i,
        Operation<Void> operation
    ) {
        HumanoidArm obj = ChatHandPicker.setCapturedArm(playerRenderState.avatarRenderState == null ? null : veylance$arm(playerRenderState, interactionHand));

        try {
            operation.call(playerRenderState, firstPersonHandsAndItemsRenderState, f, f2, interactionHand, f3, stack, f4, poseStack, submitNodeCollector, i);
        } finally {
            ChatHandPicker.setCapturedArm(obj);
        }
    }

    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = Shift.AFTER))
    private void h1a6a3(
        PlayerRenderState playerRenderState,
        FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState,
        float f,
        float f2,
        InteractionHand interactionHand,
        float f3,
        ItemStack stack,
        float f4,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int i,
        CallbackInfo ci
    ) {
        ViewModelModule viewModelModule = (ViewModelModule)ModuleRegistry.INSTANCE.getByClass(ViewModelModule.class);
        if (viewModelModule != null && playerRenderState.avatarRenderState != null) {
            viewModelModule.render178(poseStack, veylance$arm(playerRenderState, interactionHand));
        }

        if (playerRenderState.avatarRenderState != null && !firstPersonHandsAndItemsRenderState.isScoping && !KnifeCosmeticRenderer.isLocalKnifeActive()) {
            TriggerSwingState.apply(poseStack, veylance$arm(playerRenderState, interactionHand), Minecraft.getInstance().player);
        }
    }

    @Inject(
        method = "submitArmWithItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"
        )
    )
    private void h8ac74(
        PlayerRenderState playerRenderState,
        FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState,
        float f,
        float f2,
        InteractionHand interactionHand,
        float f3,
        ItemStack stack,
        float f4,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int i,
        CallbackInfo ci
    ) {
        if (!KnifeCosmeticRenderer.isLocalKnifeActive() && playerRenderState.avatarRenderState != null) {
            HumanoidArm obj = veylance$arm(playerRenderState, interactionHand);
            ItemStackRenderState itemStackRenderState = interactionHand == InteractionHand.MAIN_HAND ? firstPersonHandsAndItemsRenderState.mainHandRenderState : firstPersonHandsAndItemsRenderState.offHandRenderState;
            SwordPoseController.applySwordPose(poseStack, Minecraft.getInstance().player, stack, obj, f, SwordPoseController.itemTransform(itemStackRenderState, obj));
            veylance$item(poseStack, obj);
        }
    }

    @Inject(
        method = "renderOneHandedMap",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;renderMap(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/world/item/ItemStack;ZLnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;)V"
        )
    )
    private void h0e0cf(
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int i,
        float f,
        HumanoidArm humanoidArm,
        float f2,
        ItemStack stack,
        PlayerRenderState playerRenderState,
        FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState,
        CallbackInfo ci
    ) {
        if (!KnifeCosmeticRenderer.isLocalKnifeActive()) {
            veylance$item(poseStack, humanoidArm);
        }
    }

    @Inject(
        method = "renderTwoHandedMap",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;renderMap(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/world/item/ItemStack;ZLnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;)V"
        )
    )
    private void h76f9d(
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int i,
        float f,
        float f2,
        float f3,
        PlayerRenderState playerRenderState,
        FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState,
        CallbackInfo ci
    ) {
        if (playerRenderState.avatarRenderState != null && !KnifeCosmeticRenderer.isLocalKnifeActive()) {
            veylance$item(poseStack, playerRenderState.avatarRenderState.mainArm);
        }
    }

    @Unique
    private static HumanoidArm veylance$arm(PlayerRenderState playerRenderState, InteractionHand interactionHand) {
        HumanoidArm mainArm = playerRenderState.avatarRenderState.mainArm;
        return interactionHand == InteractionHand.MAIN_HAND ? mainArm : mainArm.getOpposite();
    }

    @Unique
    private static void veylance$item(PoseStack poseStack, HumanoidArm humanoidArm) {
        ViewModelModule viewModelModule = (ViewModelModule)ModuleRegistry.INSTANCE.getByClass(ViewModelModule.class);
        if (viewModelModule != null) {
            viewModelModule.render177(poseStack, humanoidArm);
        }
    }
}
