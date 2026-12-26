package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.ItemPhysicsModule;
import ru.veylance.client.util.ItemPhysicsState;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
    @Unique
    private static ItemEntityRenderState veylance$state;

    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V",
        at = @At("TAIL")
    )
    private void h8b0df(ItemEntity itemEntity, ItemEntityRenderState itemEntityRenderState, float f, CallbackInfo ci) {
        ((ItemPhysicsState)itemEntityRenderState).veylance$setPhysics(itemEntity.getId(), itemEntity.onGround() || itemEntity.getDeltaMovement().lengthSqr() < 1.0E-6);
    }

    @Inject(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At("HEAD")
    )
    private void h9e5c4(ItemEntityRenderState itemEntityRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, CallbackInfo ci) {
        veylance$state = itemEntityRenderState;
    }

    @Redirect(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V")
    )
    private void hbba7a(PoseStack poseStack, float f, float f2, float f3) {
        ItemPhysicsModule obj = ItemPhysicsModule.active();
        ItemEntityRenderState itemEntityRenderState = veylance$state;
        if (obj != null && itemEntityRenderState != null && !itemEntityRenderState.item.isEmpty()) {
            AABB modelBoundingBox = itemEntityRenderState.item.getModelBoundingBox();
            float f4 = -((float)modelBoundingBox.minY) + 0.0625F;
            float zsize = (float)modelBoundingBox.getZsize();
            ItemPhysicsState itemPhysicsState = (ItemPhysicsState)itemEntityRenderState;
            float f5 = itemEntityRenderState.bobOffset / (float) (Math.PI * 2) % 1.0F;
            obj.place(poseStack, itemPhysicsState.veylance$id(), itemPhysicsState.veylance$onGround(), itemEntityRenderState.ageInTicks, f5 < 0.0F ? f5 + 1.0F : f5, zsize <= 0.0626F, zsize, f4);
        } else {
            poseStack.translate(f, f2, f3);
        }
    }

    @Redirect(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;rotate(Lcom/mojang/math/Axis;F)V")
    )
    private void h583a1(PoseStack poseStack, Axis axis, float f) {
        if (ItemPhysicsModule.active() == null) {
            poseStack.rotate(axis, f);
        }
    }
}
