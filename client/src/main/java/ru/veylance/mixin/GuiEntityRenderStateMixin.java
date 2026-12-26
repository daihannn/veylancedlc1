package ru.veylance.mixin;

import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.joml.Matrix3x2fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.GuiEntityPoseState;

@Mixin(GuiEntityRenderState.class)
public abstract class GuiEntityRenderStateMixin implements PictureInPictureRenderState {
    @Unique
    public Matrix3x2fc veylance$pose;

    @Inject(
        method = "<init>(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lorg/joml/Vector3fc;Lorg/joml/Quaternionfc;Lorg/joml/Quaternionfc;IIIIFLnet/minecraft/client/gui/navigation/ScreenRectangle;Lnet/minecraft/client/gui/navigation/ScreenRectangle;)V",
        at = @At("RETURN")
    )
    private void h6a4b9(CallbackInfo ci) {
        this.veylance$pose = GuiEntityPoseState.matrix3x2fc;
    }

    @Override
    public Matrix3x2fc pose() {
        return this.veylance$pose != null ? this.veylance$pose : PictureInPictureRenderState.IDENTITY_POSE;
    }
}
