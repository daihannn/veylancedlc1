package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {
    @WrapMethod(method = "extractRenderState")
    private void veylance$anarchyTab(GuiGraphicsExtractor graphics, int i, Scoreboard scoreboard, @Nullable Objective obj, Operation<Void> operation) {
        ClientRuntimeAdapters.execStep1005(this, graphics, i, scoreboard, obj, operation);
    }
}
