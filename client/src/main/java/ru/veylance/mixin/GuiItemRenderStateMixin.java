package ru.veylance.mixin;

import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.util.ItemOpacityState;

@Mixin(GuiItemRenderState.class)
public abstract class GuiItemRenderStateMixin implements ItemOpacityState {
    @Unique
    public float veylance$opacity = 1.0F;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void h8b2e9(CallbackInfo ci) {
        this.veylance$opacity = GuiShapeRenderer.INSTANCE.opacity();
    }

    @Override
    public float veylance$itemOpacity() {
        return this.veylance$opacity;
    }
}
