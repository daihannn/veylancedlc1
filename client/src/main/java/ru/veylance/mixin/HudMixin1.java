package ru.veylance.mixin;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.client.gui.contextualbar.ExperienceBar;
import net.minecraft.client.gui.contextualbar.LocatorBar;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.UiComponent;
import ru.veylance.client.hud.HotbarHudWidget;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.hud.HudSettings;
import ru.veylance.client.hud.HudVitalsAnimation;

@Mixin(Hud.class)
public abstract class HudMixin1 {
    @Shadow
    @Final
    private RandomSource random;
    @Unique
    public boolean veylance$statsPositioned;
    @Unique
    public int veylance$foodRight;

    @Shadow
    private Player getCameraPlayer() {
        throw new AssertionError();
    }

    @Inject(method = "extractItemHotbar", at = @At("HEAD"), cancellable = true)
    private void hafcea(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (HudRenderer.INSTANCE.replacesVanillaHotbar()) {
            HudRenderer.INSTANCE.renderHotbar(graphics);
            ci.cancel();
        }

    }

    @Inject(method = "extractPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void h8573a(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (HotbarHudWidget.check63()) {
            ci.cancel();
        } else {
            UiComponent.process137(this.getCameraPlayer());
            this.veylance$statsPositioned = HotbarHudWidget.check62(graphics);
        }

    }

    @Redirect(
        method = "extractPlayerHealth",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAttributeValue(Lnet/minecraft/core/Holder;)D")
    )
    private double hdd63e(Player player, Holder<Attribute> holder) {
        return HudSettings.INSTANCE.active(HudSettings.Widget.HOTBAR) ? HudVitalsAnimation.INSTANCE.maxHealth() : player.getAttributeValue(holder);
    }

    @Redirect(method = "extractPlayerHealth", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAbsorptionAmount()F"))
    private float he2dfa(Player player) {
        return HudSettings.INSTANCE.active(HudSettings.Widget.HOTBAR) ? HudVitalsAnimation.INSTANCE.absorption() : player.getAbsorptionAmount();
    }

    @Inject(method = "extractHearts", at = @At("HEAD"), cancellable = true)
    private void h33dcf(
        GuiGraphicsExtractor graphics,
        Player player,
        int i,
        int i2,
        int i3,
        int i4,
        float f,
        int i5,
        int i6,
        int i7,
        boolean flag,
        CallbackInfo ci
    ) {
        if (HudSettings.INSTANCE.active(HudSettings.Widget.HOTBAR)) {
            UiComponent.render150(graphics, player, i, i2, i3, i4, f, i5, i6, flag, this.random);
            ci.cancel();
        }

    }

    @Inject(method = "extractFood", at = @At("HEAD"))
    private void h74b6d(GuiGraphicsExtractor graphics, Player player, int i, int i2, CallbackInfo ci) {
        this.veylance$foodRight = i2;
    }

    @Redirect(
        method = "extractFood",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
        )
    )
    private void h43645(GuiGraphicsExtractor graphics, RenderPipeline renderPipeline, Identifier id, int i, int i2, int i3, int i4) {
        if (!HudSettings.INSTANCE.active(HudSettings.Widget.HOTBAR)) {
            graphics.blitSprite(renderPipeline, id, i, i2, i3, i4);
        } else if (id.getPath().startsWith("hud/food_empty")) {
            graphics.blitSprite(renderPipeline, id, i, i2, i3, i4);
            int i5 = (this.veylance$foodRight - 9 - i) / 8;
            UiComponent.food(graphics, id, i, i2, i5, HudVitalsAnimation.INSTANCE.food());
        }
    }

    @Inject(method = "extractPlayerHealth", at = @At("RETURN"))
    private void h9e2c2(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (this.veylance$statsPositioned) {
            HotbarHudWidget.render153(graphics);
        }

        this.veylance$statsPositioned = false;
    }

    @Inject(method = "extractFood", at = @At("TAIL"))
    private void hd7163(GuiGraphicsExtractor graphics, Player player, int i, int i2, CallbackInfo ci) {
        HotbarHudWidget.render152(graphics, player, i, i2);
    }

    @Redirect(
        method = "extractHotbarAndDecorations",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractExperienceLevel(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;I)V"
        )
    )
    private void h918c9(GuiGraphicsExtractor graphics, Font font, int i) {
        if (!HotbarHudWidget.check63()) {
            boolean obj = HotbarHudWidget.check62(graphics);

            try {
                ContextualBar.extractExperienceLevel(graphics, font, i);
            } finally {
                if (obj) {
                    HotbarHudWidget.render153(graphics);
                }
            }
        }
    }

    @Redirect(
        method = "extractHotbarAndDecorations",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
        )
    )
    private void h7e29f(ContextualBar contextualBar, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!HotbarHudWidget.check63() || !(contextualBar instanceof ExperienceBar) && !(contextualBar instanceof LocatorBar)) {
            boolean obj = HotbarHudWidget.check62(graphics);

            try {
                contextualBar.extractBackground(graphics, deltaTracker);
            } finally {
                if (obj) {
                    HotbarHudWidget.render153(graphics);
                }
            }
        }
    }

    @Redirect(
        method = "extractHotbarAndDecorations",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
        )
    )
    private void h0016f(ContextualBar contextualBar, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!HotbarHudWidget.check63() || !(contextualBar instanceof ExperienceBar) && !(contextualBar instanceof LocatorBar)) {
            boolean obj = HotbarHudWidget.check62(graphics);

            try {
                contextualBar.extractRenderState(graphics, deltaTracker);
            } finally {
                if (obj) {
                    HotbarHudWidget.render153(graphics);
                }
            }
        }
    }
}
