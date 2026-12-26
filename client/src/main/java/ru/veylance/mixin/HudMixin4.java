package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ClientScreen2;
import ru.veylance.client.hud.HotbarHudWidget;

@Mixin(Hud.class)
public abstract class HudMixin4 {
    @Unique
    public boolean veylance$itemNameMoved;

    @WrapMethod(method = {"extractOverlayMessage", "extractTitle", "extractBossOverlay"})
    private void veylance$hudText(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> operation) {
        ClientScreen2.render31(graphics);

        try {
            operation.call(graphics, deltaTracker);
        } finally {
            ClientScreen2.reset1();
        }
    }

    @Inject(method = "extractSelectedItemName", at = @At("HEAD"))
    private void ha6874(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ClientScreen2.render31(graphics);
        this.veylance$itemNameMoved = HotbarHudWidget.check61(graphics);
    }

    @Inject(method = "extractSelectedItemName", at = @At("RETURN"))
    private void hb01da(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (this.veylance$itemNameMoved) {
            HotbarHudWidget.render153(graphics);
        }

        this.veylance$itemNameMoved = false;
        ClientScreen2.reset1();
    }

    @Inject(method = "extractSubtitleOverlay", at = @At("HEAD"))
    private void he3f19(GuiGraphicsExtractor graphics, boolean flag, CallbackInfo ci) {
        ClientScreen2.render31(graphics);
    }

    @Inject(method = "extractSubtitleOverlay", at = @At("RETURN"))
    private void h9f03f(GuiGraphicsExtractor graphics, boolean flag, CallbackInfo ci) {
        ClientScreen2.reset1();
    }
}
