package ru.veylance.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.ActiveTextCollector.Parameters;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.module.visuals.AnimationsModule;
import ru.veylance.client.util.ChatLineRenderState;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(
    targets = {
            "net.minecraft.client.gui.components.ChatComponent$DrawingBackgroundGraphicsAccess",
            "net.minecraft.client.gui.components.ChatComponent$DrawingFocusedGraphicsAccess"
    },
    remap = false
)
public abstract class ChatComponentDrawingBackgroundGraphicsAccessMixin {
    @Shadow(remap = false)
    @Final
    private GuiGraphicsExtractor graphics;
    @Shadow(remap = false)
    private Parameters parameters;
    @Unique
    public Parameters veylance$saved;
    @Unique
    public boolean veylance$tagShifted;

    @Inject(method = "fill", at = @At("HEAD"), cancellable = true)
    private void hd8ea5(int i, int i2, int i3, int i4, int i5, CallbackInfo ci) {
        float[] obj = AnimationsModule.compute193(ChatLineRenderState.currentLine);
        if (obj != null && (obj[0] != 0.0F || !(obj[1] >= 1.0F))) {
            ci.cancel();
            int i6 = Math.round((i5 >>> 24) * obj[1]);
            if (i6 > 0) {
                this.graphics.pose().pushMatrix();
                this.graphics.pose().translate(obj[0], 0.0F);
                this.graphics.fill(i, i2, i3, i4, i6 << 24 | i5 & 16777215);
                this.graphics.pose().popMatrix();
            }
        }

    }

    @Inject(method = "handleMessage", at = @At("HEAD"))
    private void h2c517(int i, float f, FormattedCharSequence formattedCharSequence, CallbackInfoReturnable<Boolean> cir) {
        this.veylance$saved = null;
        float[] floats = AnimationsModule.compute193(ChatLineRenderState.currentLine);
        if (floats != null && floats[0] != 0.0F) {
            this.veylance$saved = this.parameters;
            this.parameters = this.parameters.withPose(new Matrix3x2f(this.parameters.pose()).translate(floats[0], 0.0F));
        }
    }

    @ModifyVariable(method = "handleMessage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float he14be(float f) {
        return ClientRuntimeAdapters.calcScalar146(this, f);
    }

    @Inject(method = "handleMessage", at = @At("RETURN"))
    private void h944b8(int i, float f, FormattedCharSequence formattedCharSequence, CallbackInfoReturnable<Boolean> cir) {
        if (this.veylance$saved != null) {
            this.parameters = this.veylance$saved;
        }

        this.veylance$saved = null;
    }

    @Inject(method = "handleTag", at = @At("HEAD"))
    private void h33c4c(int i, int i2, int i3, int i4, float f, GuiMessageTag guiMessageTag, CallbackInfo ci) {
        float[] obj = AnimationsModule.compute193(ChatLineRenderState.currentLine);
        this.veylance$tagShifted = obj != null && obj[0] != 0.0F;
        if (this.veylance$tagShifted) {
            this.graphics.pose().pushMatrix();
            this.graphics.pose().translate(obj[0], 0.0F);
        }
    }

    @Inject(method = "handleTag", at = @At("RETURN"))
    private void hb4354(int i, int i2, int i3, int i4, float f, GuiMessageTag guiMessageTag, CallbackInfo ci) {
        if (this.veylance$tagShifted) {
            this.graphics.pose().popMatrix();
        }

        this.veylance$tagShifted = false;
    }
}
