package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.AncientBotModule;
import ru.veylance.client.module.misc.AutoGlowstoneModule;
import ru.veylance.client.module.misc.AutoWardenModule;
import ru.veylance.client.util.ClientPacketDelayBuffer;
import ru.veylance.client.module.movement.FlyModule;
import ru.veylance.client.module.player.GodModeModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin6 {
    @Inject(method = "tick", at = @At("HEAD"))
    private void h54d89(CallbackInfo ci) {
        Minecraft obj = (Minecraft)(Object)this;
        ClientPacketDelayBuffer.INSTANCE.updateWorld(obj);
        AutoWardenModule autoWardenModule = (AutoWardenModule)ModuleRegistry.INSTANCE.getByClass(AutoWardenModule.class);
        if (autoWardenModule != null) {
            autoWardenModule.before_tick(obj);
        }

        AutoGlowstoneModule autoGlowstoneModule = (AutoGlowstoneModule)ModuleRegistry.INSTANCE.getByClass(AutoGlowstoneModule.class);
        if (autoGlowstoneModule != null) {
            autoGlowstoneModule.before_tick(obj);
        }

        AncientBotModule ancientBotModule = (AncientBotModule)ModuleRegistry.INSTANCE.getByClass(AncientBotModule.class);
        if (ancientBotModule != null) {
            ancientBotModule.before_tick(obj);
        }

        ClientPacketDelayBuffer.INSTANCE.tick(obj);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void h2a64f(CallbackInfo ci) {
        FlyModule flyModule = (FlyModule)ModuleRegistry.INSTANCE.getByClass(FlyModule.class);
        if (flyModule != null) {
            flyModule.update131((Minecraft)(Object)this);
        }

        AutoWardenModule autoWardenModule = (AutoWardenModule)ModuleRegistry.INSTANCE.getByClass(AutoWardenModule.class);
        if (autoWardenModule != null) {
            autoWardenModule.after_tick((Minecraft)(Object)this);
        }

        AutoGlowstoneModule autoGlowstoneModule = (AutoGlowstoneModule)ModuleRegistry.INSTANCE.getByClass(AutoGlowstoneModule.class);
        if (autoGlowstoneModule != null) {
            autoGlowstoneModule.after_tick((Minecraft)(Object)this);
        }

        AncientBotModule ancientBotModule = (AncientBotModule)ModuleRegistry.INSTANCE.getByClass(AncientBotModule.class);
        if (ancientBotModule != null) {
            ancientBotModule.after_tick((Minecraft)(Object)this);
        }

        GodModeModule godModeModule = (GodModeModule)ModuleRegistry.INSTANCE.getByClass(GodModeModule.class);
        if (godModeModule != null) {
            godModeModule.update159((Minecraft)(Object)this);
        }
    }
}
