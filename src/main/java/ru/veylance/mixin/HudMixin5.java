package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import ru.veylance.client.module.misc.NameProtectModule;

@Mixin(Hud.class)
public abstract class HudMixin5 {
    @WrapMethod(method = "displayScoreboardSidebar")
    private void veylance$anarchyScoreboard(GuiGraphicsExtractor graphics, Objective objective, Operation<Void> operation) {
        NameProtectModule.process192();

        try {
            operation.call(graphics, objective);
        } finally {
            NameProtectModule.process194();
        }
    }
}
