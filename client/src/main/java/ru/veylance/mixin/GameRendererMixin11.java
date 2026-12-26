package ru.veylance.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.AncientBotModule;
import ru.veylance.client.module.misc.AutoGlowstoneModule;
import ru.veylance.client.module.misc.AutoWardenModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin11 {
    @Inject(method = "extract", at = @At("HEAD"))
    private void h07b53(DeltaTracker deltaTracker, boolean flag, CallbackInfo ci) {
        if (flag) {
            AutoWardenModule autoWardenModule = (AutoWardenModule)ModuleRegistry.INSTANCE.getByClass(AutoWardenModule.class);
            if (autoWardenModule != null) {
                autoWardenModule.frame(Minecraft.getInstance());
            }

            AutoGlowstoneModule autoGlowstoneModule = (AutoGlowstoneModule)ModuleRegistry.INSTANCE.getByClass(AutoGlowstoneModule.class);
            if (autoGlowstoneModule != null) {
                autoGlowstoneModule.frame(Minecraft.getInstance());
            }

            AncientBotModule ancientBotModule = (AncientBotModule)ModuleRegistry.INSTANCE.getByClass(AncientBotModule.class);
            if (ancientBotModule != null) {
                ancientBotModule.frame(Minecraft.getInstance());
            }
        }
    }
}
