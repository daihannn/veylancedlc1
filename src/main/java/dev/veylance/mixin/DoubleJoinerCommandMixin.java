package dev.veylance.mixin;

import dev.veylance.misc.DoubleJoiner.RemoteCommandContext;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets="net.fabricmc.fabric.impl.command.client.ClientCommandInternals",remap=false)
public abstract class DoubleJoinerCommandMixin {
    @Inject(method="executeCommand",at=@At("HEAD"),cancellable=true,remap=false)
    private static void doublejoin$serverCommand(String command,FabricClientCommandSource source,
            FabricClientCommandSource errorSource,CallbackInfoReturnable<Boolean> ci) {
        if(RemoteCommandContext.forwarding())ci.setReturnValue(false);
    }
}
