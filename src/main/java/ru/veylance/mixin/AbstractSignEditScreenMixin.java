package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import org.joml.Vector2f;
import org.spongepowered.asm.mixin.Mixin;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenMixin {
    @WrapMethod(method = "extractSignText")
    private void veylance$bypassSignEdit(GuiGraphicsExtractor graphics, Vector2f vector2f, Operation<Void> operation) {
        ClientRuntimeAdapters.execStep1003(this, graphics, vector2f, operation);
    }
}
