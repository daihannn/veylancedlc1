package ru.veylance.mixin;

import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.GuiItemAtlas.SlotView;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.util.ItemOpacityState;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin1 {
    @Unique
    public float veylance$itemOpacity = 1.0F;

    @Inject(method = "submitBlitFromItemAtlas", at = @At("HEAD"))
    private void h4042c(GuiItemRenderState guiItemRenderState, SlotView slotView, CallbackInfo ci) {
        this.veylance$itemOpacity = ((ItemOpacityState)(Object)guiItemRenderState).veylance$itemOpacity();
    }

    @ModifyArg(
        method = "submitBlitFromItemAtlas",
        index = 11,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/state/gui/BlitRenderState;<init>(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/client/gui/render/TextureSetup;Lorg/joml/Matrix3x2fc;IIIIFFFFILnet/minecraft/client/gui/navigation/ScreenRectangle;Lnet/minecraft/client/gui/navigation/ScreenRectangle;)V"
        )
    )
    private int h5d48f(int i) {
        if (this.veylance$itemOpacity >= 0.999F) {
            return i;
        }

        int obj = 0;

        for (int i2 = 0; i2 <= 24; i2 += 8) {
            obj |= Math.round((i >>> i2 & 0xFF) * this.veylance$itemOpacity) << i2;
        }

        return obj;
    }

    @ModifyVariable(method = "prepareItemAtlas", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int h6cae1(int i) {
        return Math.min(i * 2, 256);
    }

    @Inject(method = "draw", at = @At("HEAD"))
    private void h092ca(CallbackInfo ci) {
        GuiShapeRenderer.INSTANCE.process410();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void h6d2a2(CallbackInfo ci) {
        FontRenderer.INSTANCE.closeFontTextures();
        GuiShapeRenderer.INSTANCE.reset52();
    }
}
