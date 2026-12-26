package ru.veylance.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.visuals.CrosshairModule;
import ru.veylance.client.module.visuals.DangerZoneModule;
import ru.veylance.client.module.movement.ElytraBoosterModule;
import ru.veylance.client.module.player.ElytraHelperModule;

@Mixin(Hud.class)
public abstract class HudMixin2 {
    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
    private void h42812(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.getCameraType().isFirstPerson() && minecraft.gameMode != null && minecraft.gameMode.getPlayerMode() != GameType.SPECTATOR) {
            graphics.nextStratum();
            AttackAuraModule.render157(graphics);
            DangerZoneModule.render176(graphics);
            ElytraBoosterModule.render163(graphics);
            ElytraHelperModule.render164(graphics);
            CrosshairModule crosshairModule = CrosshairModule.active();
            if (crosshairModule != null) {
                crosshairModule.draw(graphics);
                ci.cancel();
            }
        }

    }
}
