package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.Submit;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ChatHandPicker;

@Mixin(SubmitNodeCollection.class)
public abstract class SubmitNodeCollectionMixin {
    @ModifyExpressionValue(
        method = "submitModel",
        at = @At(value = "NEW", target = "net/minecraft/client/renderer/feature/ModelFeatureRenderer$Submit", ordinal = 0)
    )
    private Submit<?> h9c154(Submit<?> submit) {
        ChatHandPicker.tagModelSubmit(submit);
        return submit;
    }

    @Inject(method = "submitItem", at = @At("HEAD"))
    private void h30112(PoseStack poseStack, ItemDisplayContext itemDisplayContext, int i, int i2, int i3, int[] ints, ItemQuads itemQuads, FoilType foilType, CallbackInfo ci) {
        ChatHandPicker.item(poseStack, itemQuads);
    }

    @ModifyArg(
        method = "submitCustomGeometry",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/CustomFeatureRenderer$Submit;<init>(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer;)V"
        ),
        index = 2
    )
    private CustomGeometryRenderer hfa320(CustomGeometryRenderer customGeometryRenderer, @Local(argsOnly = true) RenderType renderType) {
        return ChatHandPicker.wrapCustomGeometry(renderType, customGeometryRenderer);
    }
}
