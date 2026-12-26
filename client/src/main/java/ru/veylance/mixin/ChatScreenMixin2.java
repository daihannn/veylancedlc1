package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin2 extends Screen {
    @Shadow
    protected EditBox input;

    protected ChatScreenMixin2(Component component) {
        super(component);
    }

    @WrapOperation(
        method = "extractRenderState",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V", ordinal = 0)
    )
    private void hb8c50(GuiGraphicsExtractor graphics, int i, int i2, int i3, int i4, int i5, Operation<Void> operation) {
        ClientRuntimeAdapters.execStep1011(this, graphics, i, i2, i3, i4, i5, operation);
    }

    @Inject(
        method = "extractRenderState",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V")
    )
    private void h85149(GuiGraphicsExtractor graphics, int i, int i2, float f, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep991(this, graphics, i, i2, f, ci);
    }

    @Inject(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            shift = Shift.AFTER,
            target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"
        )
    )
    private void h18604(GuiGraphicsExtractor graphics, int i, int i2, float f, CallbackInfo ci) {
        graphics.pose().popMatrix();
    }

    @WrapOperation(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/CommandSuggestions;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"
        )
    )
    private void h84bbb(CommandSuggestions commandSuggestions, GuiGraphicsExtractor graphics, int i, int i2, Operation<Void> operation) {
        ClientRuntimeAdapters.execStep1007(this, commandSuggestions, graphics, i, i2, operation);
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void h1a56e(CallbackInfo ci) {
        ClientRuntimeAdapters.execStep978(this, ci);
    }
}
