package zako.opt.mixin.entity;

import java.util.Map;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.util.Exceptions;
import zako.opt.entity.CachedRenderer;
import zako.opt.feature.Features;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRendererLookupMixin {
    @Shadow
    private Map<EntityType<?>, EntityRenderer<?, ?>> renderers;

    @Inject(
        method = "getRenderer(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/EntityRenderer;",
        at = @At("HEAD"),
        cancellable = true
    )
    private void zakoopt$cached(Entity entity, CallbackInfoReturnable<EntityRenderer<?, ?>> cir) {
        try {
            if (Features.LOOKUP_CACHES.on && ((CachedRenderer)entity).zakoopt$rendererMap() == this.renderers) {
                cir.setReturnValue((EntityRenderer<?, ?>)((CachedRenderer)entity).zakoopt$renderer());
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Inject(method = "getRenderer(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/EntityRenderer;", at = @At("RETURN"))
    private void zakoopt$keep(Entity entity, CallbackInfoReturnable<EntityRenderer<?, ?>> cir) {
        if (Features.LOOKUP_CACHES.on && this.renderers.get(entity.getType()) == cir.getReturnValue()) {
            ((CachedRenderer)entity).zakoopt$setRenderer(cir.getReturnValue(), this.renderers);
        }
    }
}
