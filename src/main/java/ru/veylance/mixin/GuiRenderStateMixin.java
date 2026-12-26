package ru.veylance.mixin;

import java.util.List;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;
import ru.veylance.client.util.GuiLayerGrid;

@Mixin(GuiRenderState.class)
public abstract class GuiRenderStateMixin {
    @Shadow
    @Final
    private List<Object> strata;
    @Unique
    public GuiLayerGrid veylance$grid;

    @Shadow
    public abstract void up();

    @Inject(method = "nextStratum", at = @At("TAIL"))
    private void h0b9e5(CallbackInfo ci) {
        ClientRuntimeAdapters.resetGuiLayerGrid(this, ci);
    }

    @Inject(method = "navigateToAboveHighestElementWithIntersectingBounds", at = @At("HEAD"), cancellable = true)
    private void h2f06b(ScreenRectangle screenRectangle, CallbackInfo ci) {
        ClientRuntimeAdapters.navigateGuiAboveIntersectingLayer(this, screenRectangle, ci);
    }
}
