package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.api.BackgroundClientManager;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin2 {
    @Inject(
        method = {
                "sendBlockUpdated",
                "setBlocksDirty",
                "setSectionDirtyWithNeighbors",
                "setSectionRangeDirty",
                "destroyBlockProgress",
                "levelEvent",
                "globalLevelEvent",
                "playSeededSound",
                "playLocalSound",
                "playPlayerSound",
                "addParticle",
                "addAlwaysVisibleParticle"
        },
        at = @At("HEAD"),
        cancellable = true
    )
    private void h2becb(CallbackInfo ci) {
        if (BackgroundClientManager.check6()) {
            ci.cancel();
        }

    }
}
