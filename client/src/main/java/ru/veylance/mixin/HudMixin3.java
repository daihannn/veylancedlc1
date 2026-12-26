package ru.veylance.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.NoRenderModule;

@Mixin(Hud.class)
public abstract class HudMixin3 {
    @Inject(method = "extractEffects", at = @At("HEAD"), cancellable = true)
    private void h1906b(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (NoRenderModule.hidden(NoRenderModule.Aspect.EFFECTS)) {
            ci.cancel();
        }

    }

    @Inject(method = "extractTitle", at = @At("HEAD"), cancellable = true)
    private void h7af16(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (NoRenderModule.hidden(NoRenderModule.Aspect.TITLES)) {
            ci.cancel();
        }

    }

    @Inject(method = "extractBossOverlay", at = @At("HEAD"), cancellable = true)
    private void h16b64(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (NoRenderModule.hidden(NoRenderModule.Aspect.BOSS_BAR)) {
            ci.cancel();
        }

    }

    @Inject(method = "extractScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void h8ffb6(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (NoRenderModule.hidden(NoRenderModule.Aspect.SCOREBOARD)) {
            ci.cancel();
        }

    }

    @Inject(method = "extractConfusionOverlay", at = @At("HEAD"), cancellable = true)
    private void had852(GuiGraphicsExtractor graphics, float f, CallbackInfo ci) {
        if (NoRenderModule.hidden(NoRenderModule.Aspect.EFFECTS)) {
            ci.cancel();
        }

    }

    @Inject(method = "extractChat", at = @At("HEAD"), cancellable = true)
    private void h20dc4(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (NoRenderModule.hidden(NoRenderModule.Aspect.CHAT) && !(Minecraft.getInstance().gui.screen() instanceof ChatScreen)) {
            ci.cancel();
        }

    }
}
