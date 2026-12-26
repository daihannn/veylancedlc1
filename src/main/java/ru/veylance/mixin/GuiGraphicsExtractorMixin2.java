package ru.veylance.mixin;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiGraphicsExtractor.ScissorStack;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin2 {
    @Shadow
    @Final
    public ScissorStack scissorStack;

    @Inject(
        method = "blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void h8e26a(RenderPipeline renderPipeline, Identifier id, int i, int i2, int i3, int i4, int i5, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep1016(this, renderPipeline, id, i, i2, i3, i4, i5, ci);
    }
}
