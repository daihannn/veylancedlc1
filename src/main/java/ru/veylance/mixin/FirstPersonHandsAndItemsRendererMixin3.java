package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity.SwingDescription;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.TridentItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.cosmetic.KnifeCosmeticRenderer;
import ru.veylance.client.module.visuals.SwingAnimationModule;
import ru.veylance.client.util.SwingPoseAnimations;
import ru.veylance.client.util.TriggerSwingState;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin3 {
    @Unique
    public LocalPlayer veylance$swingOwner;
    @Unique
    public SwingDescription veylance$lastSwing;
    @Unique
    public int[] veylance$directions = new int[]{-1, -1};
    @Unique
    public SwingPoseAnimations.SwapMotion veylance$swapMotion = new SwingPoseAnimations.SwapMotion();
    @Unique
    public boolean veylance$ordinaryPose;
    @Unique
    public boolean veylance$ordinarySwing;
    @Unique
    public int veylance$direction;

    @Inject(method = "submitHandsWithItems", at = @At("HEAD"))
    private void h8291a(
        float f, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, PlayerRenderState playerRenderState, FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState, CallbackInfo ci
    ) {
        if (this.veylance$directions == null) {
            this.veylance$directions = new int[]{-1, -1};
        }

        if (this.veylance$swapMotion == null) {
            this.veylance$swapMotion = new SwingPoseAnimations.SwapMotion();
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (player != this.veylance$swingOwner) {
            this.veylance$swingOwner = player;
            this.veylance$lastSwing = null;
            Arrays.fill(this.veylance$directions, -1);
            this.veylance$swapMotion.reset();
        }

        if (player != null) {
            this.veylance$swapMotion.update(player.getMainHandItem(), firstPersonHandsAndItemsRenderState.mainHandItem, (player.tickCount + Mth.clamp(f, 0.0F, 1.0F)) * 0.05F);
        }

        SwingDescription obj = player == null ? null : player.getCurrentSwing();
        if (obj != null && obj != this.veylance$lastSwing) {
            this.veylance$directions[obj.hand().ordinal()] = -this.veylance$directions[obj.hand().ordinal()];
            if (player.fallDistance > 0.0 && !player.onGround()) {
                TriggerSwingState.onAttack();
            }
        }

        this.veylance$lastSwing = obj;
    }

    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void h19330(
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
        this.veylance$ordinarySwing = false;
        this.veylance$ordinaryPose = false;
        if (SwingAnimationModule.isValid38() && !firstPersonHandsAndItemsRenderState.isScoping && playerRenderState.avatarRenderState != null && !KnifeCosmeticRenderer.isLocalKnifeActive()) {
            AvatarRenderState avatarRenderState = playerRenderState.avatarRenderState;
            SwingDescription currentSwing = avatarRenderState.currentSwing;
            boolean flag = avatarRenderState.isUsingItem && firstPersonHandsAndItemsRenderState.useItemRemainingTicks > 0 && avatarRenderState.useItemHand == interactionHand;
            this.veylance$ordinaryPose = interactionHand == InteractionHand.MAIN_HAND
                && !flag
                && !avatarRenderState.isAutoSpinAttack
                && !stack.isEmpty()
                && !stack.has(DataComponents.MAP_ID)
                && !(stack.getItem() instanceof ProjectileWeaponItem)
                && !(stack.getItem() instanceof TridentItem)
                && !stack.has(DataComponents.KINETIC_WEAPON)
                && (currentSwing == null || currentSwing.hand() != interactionHand || currentSwing.animation().type() == SwingAnimationType.WHACK);
            this.veylance$ordinarySwing = this.veylance$ordinaryPose
                && currentSwing != null
                && currentSwing.hand() == interactionHand
                && currentSwing.animation().type() == SwingAnimationType.WHACK;
            this.veylance$direction = this.veylance$directions[interactionHand.ordinal()];
        }
    }

    @Inject(method = "applyItemArmTransform", at = @At("HEAD"), cancellable = true)
    private void h8050d(PoseStack poseStack, HumanoidArm humanoidArm, float f, CallbackInfo ci) {
        if (SwingAnimationModule.isValid38() && this.veylance$ordinaryPose && !SwingPoseAnimations.isVanilla()) {
            SwingPoseAnimations.applyEquipTranslation(poseStack, humanoidArm, this.veylance$swapMotion.progress());
            ci.cancel();
        }

    }

    @Inject(method = "swingArm", at = @At("HEAD"), cancellable = true)
    private void h9bcfd(float f, PoseStack poseStack, int i, HumanoidArm humanoidArm, CallbackInfo ci) {
        if (SwingAnimationModule.isValid38() && this.veylance$ordinarySwing && !SwingPoseAnimations.isVanilla()) {
            SwingPoseAnimations.apply(poseStack, humanoidArm, this.veylance$direction, f);
            ci.cancel();
        }

    }
}
