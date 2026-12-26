package ru.veylance.mixin;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;
import ru.veylance.client.util.TooltipAnimation;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin4 {
    @Inject(method = "tooltip", at = @At("HEAD"))
    private void h8ab1f(
        Font font, List<ClientTooltipComponent> list, int i, int i2, ClientTooltipPositioner clientTooltipPositioner, Identifier id, boolean flag, CallbackInfo ci
    ) {
        ClientRuntimeAdapters.execStep1032(this, font, list, i, i2, clientTooltipPositioner, id, flag, ci);
    }

    @Inject(method = "tooltip", at = @At("RETURN"))
    private void h1186c(
        Font font, List<ClientTooltipComponent> list, int i, int i2, ClientTooltipPositioner clientTooltipPositioner, Identifier id, boolean flag, CallbackInfo ci
    ) {
        TooltipAnimation.end((GuiGraphicsExtractor)(Object)this);
    }
}
