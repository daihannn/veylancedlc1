package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.AncientBotModule;
import ru.veylance.client.module.misc.AutoGlowstoneModule;
import ru.veylance.client.module.misc.AutoWardenModule;
import ru.veylance.client.module.visuals.BlockESPModule;
import ru.veylance.client.module.movement.FlyModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin4 {
    @Inject(method = "setServerVerifiedBlockState", at = @At("HEAD"))
    private void hc524c(BlockPos pos, BlockState state, int i, CallbackInfo ci) {
        FlyModule flyModule = (FlyModule)ModuleRegistry.INSTANCE.getByClass(FlyModule.class);
        if (flyModule != null) {
            flyModule.process244(pos, state);
        }

        AutoWardenModule autoWardenModule = (AutoWardenModule)ModuleRegistry.INSTANCE.getByClass(AutoWardenModule.class);
        if (autoWardenModule != null) {
            autoWardenModule.block_changed(pos, state);
        }

        AutoGlowstoneModule autoGlowstoneModule = (AutoGlowstoneModule)ModuleRegistry.INSTANCE.getByClass(AutoGlowstoneModule.class);
        if (autoGlowstoneModule != null) {
            autoGlowstoneModule.block_changed(pos, state);
        }

        AncientBotModule ancientBotModule = (AncientBotModule)ModuleRegistry.INSTANCE.getByClass(AncientBotModule.class);
        if (ancientBotModule != null) {
            ancientBotModule.block_changed(pos, state);
        }

        BlockESPModule blockESPModule = (BlockESPModule)ModuleRegistry.INSTANCE.getByClass(BlockESPModule.class);
        if (blockESPModule != null) {
            blockESPModule.process279(pos, state);
        }
    }
}
