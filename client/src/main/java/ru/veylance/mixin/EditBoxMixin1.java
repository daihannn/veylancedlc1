package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(EditBox.class)
public abstract class EditBoxMixin1 {
    @WrapMethod(method = "extractWidgetRenderState")
    private void veylance$bypassRender(GuiGraphicsExtractor graphics, int i, int i2, float f, Operation<Void> operation) {
        ClientRuntimeAdapters.execStep968(this, graphics, i, i2, f, operation);
    }

    @WrapMethod(method = "updateTextPosition")
    private void veylance$bypassTextPos(Operation<Void> operation) {
        ClientRuntimeAdapters.execStep1004(this, operation);
    }

    @WrapMethod(method = "scrollTo")
    private void veylance$bypassScrollTo(int i, Operation<Void> operation) {
        ClientRuntimeAdapters.execStep969(this, i, operation);
    }

    @WrapMethod(method = "getScreenX")
    private int veylance$bypassScreenX(int i, Operation<Integer> operation) {
        return ClientRuntimeAdapters.calcNum222(this, i, operation);
    }

    @WrapMethod(method = "findClickedPositionInText")
    private int veylance$bypassClickPos(MouseButtonEvent mouseButtonEvent, Operation<Integer> operation) {
        return ClientRuntimeAdapters.calcNum176(this, mouseButtonEvent, operation);
    }
}
