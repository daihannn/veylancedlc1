package ru.veylance.mixin;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;
import ru.veylance.client.util.GuiLayerGrid;

@Mixin(targets = "net.minecraft.client.renderer.state.gui.GuiRenderState$Node")
public abstract class GuiRenderStateNodeMixin implements GuiLayerGrid.Layer {
    @Unique
    public int veylance$depth;
    @Unique
    public Object veylance$root;
    @Unique
    public GuiLayerGrid veylance$grid;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void h18f4b(@Coerce Object obj, CallbackInfo ci) {
        ClientRuntimeAdapters.initializeGuiLayerNode(this, obj, ci);
    }

    @Inject(method = "addGuiElement", at = @At("TAIL"))
    private void hfafa3(GuiElementRenderState guiElementRenderState, CallbackInfo ci) {
        this.veylance$index(guiElementRenderState.bounds());
    }

    @Inject(method = "addItem", at = @At("TAIL"))
    private void h726db(GuiItemRenderState guiItemRenderState, CallbackInfo ci) {
        this.veylance$index(guiItemRenderState.bounds());
    }

    @Inject(method = "addText", at = @At("TAIL"))
    private void hfb19a(GuiTextRenderState guiTextRenderState, CallbackInfo ci) {
        this.veylance$index(guiTextRenderState.bounds());
    }

    @Inject(method = "addPicturesInPictureState", at = @At("TAIL"))
    private void h8f001(PictureInPictureRenderState pictureInPictureRenderState, CallbackInfo ci) {
        this.veylance$index(pictureInPictureRenderState.bounds());
    }

    @Unique
    private void veylance$index(ScreenRectangle screenRectangle) {
        ClientRuntimeAdapters.indexGuiLayerBounds(this, screenRectangle);
    }

    @Override
    public int veylance$depth() {
        return this.veylance$depth;
    }

    @Override
    public Object veylance$root() {
        return this.veylance$root;
    }

    @Override
    public GuiLayerGrid veylance$grid() {
        return this.veylance$grid;
    }

    @Override
    public void veylance$setGrid(GuiLayerGrid grid) {
        this.veylance$grid = grid;
    }
}
