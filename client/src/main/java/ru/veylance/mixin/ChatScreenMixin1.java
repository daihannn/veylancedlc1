package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ChatComponent.DisplayMode;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.ClientRuntimeAdapters;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.util.ViewModelDragController;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin1 {
    @Shadow
    private DisplayMode displayMode;
    @Shadow
    protected EditBox input;

    @Unique
    private boolean veylance$overChatLink(MouseButtonEvent mouseButtonEvent) {
        return ClientRuntimeAdapters.evalCheck530(this, mouseButtonEvent);
    }

    @Unique
    private boolean veylance$overChat(Minecraft mc, double d, double d2) {
        return ClientRuntimeAdapters.evalCheck527(this, mc, d, d2);
    }

    @Inject(
        method = "mouseClicked",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z"),
        cancellable = true
    )
    private void h306d6(MouseButtonEvent mouseButtonEvent, boolean flag, CallbackInfoReturnable<Boolean> cir) {
        if (!this.veylance$overChatLink(mouseButtonEvent)) {
            Minecraft minecraft = Minecraft.getInstance();
            double d = mouseButtonEvent.x();
            double d2 = mouseButtonEvent.y();
            if (HudRenderer.INSTANCE.editorClick(d, d2, mouseButtonEvent.button())
                || mouseButtonEvent.button() == 1
                    && (
                        HudRenderer.INSTANCE.beginDrag(d, d2)
                            || !this.veylance$overChat(minecraft, d, d2)
                                && ViewModelDragController.beginDrag(minecraft, d, d2, mouseButtonEvent.hasShiftDown())
                    )) {
                cir.setReturnValue(true);
            }
        }

    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void h7f26d(double d, double d2, double d3, double d4, CallbackInfoReturnable<Boolean> cir) {
        ClientRuntimeAdapters.execStep1014(this, d, d2, d3, d4, cir);
    }

    @WrapOperation(method = "mouseScrolled", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/CommandSuggestions;mouseScrolled(D)Z"))
    private boolean hda7f2(
        CommandSuggestions commandSuggestions,
        double d5,
        Operation<Boolean> op,
        @Local(argsOnly = true, ordinal = 0) double d6,
        @Local(argsOnly = true, ordinal = 1) double d7
    ) {
        if (op.call(commandSuggestions, d5)) {
            return true;
        }

        Minecraft minecraft = Minecraft.getInstance();
        return !this.veylance$overChat(minecraft, d6, d7) && ViewModelDragController.scroll(minecraft, d6, d7, d5);
    }
}
