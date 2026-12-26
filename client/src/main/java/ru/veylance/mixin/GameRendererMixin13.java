package ru.veylance.mixin;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.visuals.BlockOverlayModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin13 {
    @Inject(method = "shouldRenderBlockOutline", at = @At("HEAD"), cancellable = true)
    private void hbb7be(CallbackInfoReturnable<Boolean> cir) {
        BlockOverlayModule blockOverlayModule = (BlockOverlayModule)ModuleRegistry.INSTANCE.getByClass(BlockOverlayModule.class);
        if (blockOverlayModule != null && blockOverlayModule.isValid24()) {
            cir.setReturnValue(false);
        }

    }
}
