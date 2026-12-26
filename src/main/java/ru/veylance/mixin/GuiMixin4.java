package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.AnimationsModule;

@Mixin(Gui.class)
public abstract class GuiMixin4 {
    @Inject(method = "setScreen", at = @At("HEAD"))
    private void h8b004(Screen screen2, CallbackInfo ci) {
        Screen obj = ((Gui)(Object)this).screen();
        if (obj != null && screen2 == null && obj != screen2) {
            AnimationsModule.process268(obj);
        }
    }

    @WrapOperation(
        method = "extractRenderState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"
        )
    )
    private void h07c94(Screen screen, GuiGraphicsExtractor graphics, int i, int i2, float f, Operation<Void> operation) {
        AnimationsModule.render166(graphics, screen);

        try {
            operation.call(screen, graphics, i, i2, f);
        } finally {
            AnimationsModule.render169(graphics);
        }
    }
}
