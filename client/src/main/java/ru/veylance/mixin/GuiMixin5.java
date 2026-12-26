package ru.veylance.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.veylance.client.util.ScreenReplacementRouter;

@Mixin(Gui.class)
public abstract class GuiMixin5 {
    @ModifyVariable(method = "setScreen", argsOnly = true, at = @At("HEAD"))
    private Screen h97da9(Screen screen) {
        return ScreenReplacementRouter.replace(screen);
    }
}
