package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import ru.veylance.client.module.misc.AncientBotModule;
import ru.veylance.client.module.misc.AutoGlowstoneModule;
import ru.veylance.client.module.misc.AutoWardenModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin6 {
    @ModifyArg(
        method = "move",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/AbstractClientPlayer;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"
        ),
        index = 1
    )
    private Vec3 h36845(Vec3 vec) {
        AutoWardenModule autoWardenModule = (AutoWardenModule)ModuleRegistry.INSTANCE.getByClass(AutoWardenModule.class);
        Vec3 vec2 = autoWardenModule == null ? vec : autoWardenModule.movement(Minecraft.getInstance(), vec);
        AutoGlowstoneModule autoGlowstoneModule = (AutoGlowstoneModule)ModuleRegistry.INSTANCE.getByClass(AutoGlowstoneModule.class);
        vec2 = autoGlowstoneModule == null ? vec2 : autoGlowstoneModule.movement(Minecraft.getInstance(), vec2);
        AncientBotModule ancientBotModule = (AncientBotModule)ModuleRegistry.INSTANCE.getByClass(AncientBotModule.class);
        return ancientBotModule == null ? vec2 : ancientBotModule.movement(Minecraft.getInstance(), vec2);
    }
}
