package ru.veylance.mixin;

import java.util.function.Predicate;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.veylance.client.util.UiComponent4;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin3 {
    @ModifyVariable(method = "setVisibleMessageFilter", at = @At("HEAD"), argsOnly = true)
    private Predicate<GuiMessage> h9e0e3(Predicate<GuiMessage> pred) {
        return UiComponent4.wrap(pred);
    }

    @ModifyConstant(method = {"addMessageToQueue", "addMessageToDisplayQueue"}, constant = @Constant(intValue = 100))
    private int h4f5c9(int i) {
        return UiComponent4.computeIndex(i);
    }
}
