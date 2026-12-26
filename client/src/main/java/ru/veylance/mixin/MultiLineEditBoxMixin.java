package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(MultiLineEditBox.class)
public abstract class MultiLineEditBoxMixin {
    @WrapMethod(method = "extractContents")
    private void veylance$bypassContents(GuiGraphicsExtractor graphics, int i, int i2, float f, Operation<Void> operation) {
        ClientRuntimeAdapters.execStep1034(this, graphics, i, i2, f, operation);
    }

    @WrapMethod(method = "seekCursorScreen")
    private void veylance$bypassSeek(double d, double d2, Operation<Void> operation) {
        ClientRuntimeAdapters.execStep1013(this, d, d2, operation);
    }

    @WrapMethod(method = "keyPressed")
    private boolean veylance$bypassKey(KeyEvent keyEvent, Operation<Boolean> operation) {
        return ClientRuntimeAdapters.evalCheck470(this, keyEvent, operation);
    }

    @WrapMethod(method = "charTyped")
    private boolean veylance$bypassChar(CharacterEvent characterEvent, Operation<Boolean> operation) {
        return ClientRuntimeAdapters.evalCheck466(this, characterEvent, operation);
    }
}
