package ru.veylance.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ExperienceBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.hud.HotbarHudWidget;

@Mixin(ExperienceBar.class)
public abstract class ExperienceBarMixin {
    @Unique
    public boolean veylance$backgroundPositioned;

    @Inject(method = "extractBackground", at = @At("HEAD"))
    private void hf8c23(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        this.veylance$backgroundPositioned = HotbarHudWidget.check62(graphics);
    }

    @Inject(method = "extractBackground", at = @At("RETURN"))
    private void h40133(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (this.veylance$backgroundPositioned) {
            HotbarHudWidget.render153(graphics);
        }

        this.veylance$backgroundPositioned = false;
    }
}
