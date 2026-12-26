package ru.veylance.mixin;

import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.cosmetic.CosmeticRenderLayer;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin4 {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void h004d2(Context context, boolean flag, CallbackInfo ci) {
        RenderLayerParent obj = (RenderLayerParent)this;
        ((LivingEntityRendererAccessor)this).veylance$addLayer(new CosmeticRenderLayer(obj, context.getModelSet()));
    }
}
