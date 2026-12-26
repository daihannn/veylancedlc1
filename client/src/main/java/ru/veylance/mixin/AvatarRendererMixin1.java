package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.cosmetic.CosmeticRenderLayer;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin1 {
    @Inject(method = "renderHand", at = @At("TAIL"))
    private void h20a30(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, Identifier id, ModelPart modelPart, boolean flag, CallbackInfo ci) {
        boolean obj = modelPart == ((net.minecraft.client.model.player.PlayerModel)((AvatarRenderer)(Object)this).getModel()).rightArm;
        CosmeticRenderLayer.render115(poseStack, submitNodeCollector, i, modelPart, obj);
    }
}
