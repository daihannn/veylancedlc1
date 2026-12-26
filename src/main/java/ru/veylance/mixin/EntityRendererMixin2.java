package ru.veylance.mixin;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.UiComponent6;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin2 {
    @Inject(
        method = "extractNameTags(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;FDD)V",
        at = @At("TAIL")
    )
    private void ha6990(Entity entity, EntityRenderState entityRenderState, float f, double d, double d2, CallbackInfo ci) {
        if (UiComponent6.replacesVanilla(entity)) {
            entityRenderState.nameTag = null;
            entityRenderState.scoreText = null;
        }
    }
}
