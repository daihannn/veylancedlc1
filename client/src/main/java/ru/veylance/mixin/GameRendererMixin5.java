package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ChatHandPicker;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.SwordPoseController;
import ru.veylance.client.util.TriggerSwingState;
import ru.veylance.client.util.ViewModelDragController;
import ru.veylance.client.module.visuals.ViewModelModule;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin5 {
    @Shadow
    @Final
    private Projection hudProjection;

    @Inject(method = "render", at = @At("HEAD"))
    private void h599c2(CallbackInfo ci) {
        ChatHandPicker.beginFrame();
        ViewModelModule viewModelModule = (ViewModelModule)ModuleRegistry.INSTANCE.getByClass(ViewModelModule.class);
        long l = System.nanoTime();
        if (viewModelModule != null) {
            viewModelModule.process362(l);
        }

        Minecraft minecraft = Minecraft.getInstance();
        SwordPoseController.beginFrame(l, minecraft.player, minecraft.level);
        TriggerSwingState.tick(l, minecraft.player);
        ViewModelDragController.updateDrag(minecraft);
    }

    @WrapOperation(
        method = "renderItemInHand",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;submitHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;)V"
        )
    )
    private void ha57f8(
        FirstPersonHandsAndItemsRenderer firstPersonHandsAndItemsRenderer,
        float f,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        PlayerRenderState playerRenderState,
        FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState,
        Operation<Void> operation
    ) {
        ChatHandPicker.captureProjection(Minecraft.getInstance(), this.hudProjection);
        operation.call(firstPersonHandsAndItemsRenderer, f, poseStack, submitNodeCollector, playerRenderState, firstPersonHandsAndItemsRenderState);
    }

    @Inject(method = "renderItemInHand", at = @At("RETURN"))
    private void h9471a(CallbackInfo ci) {
        ChatHandPicker.clearCapture();
    }
}
