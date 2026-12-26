package zako.opt.mixin;

import java.util.Map;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugScreenEntryList.class)
public abstract class DebugScreenEntryListMixin {
    @Shadow
    private Map<Identifier, DebugScreenEntryStatus> allStatuses;

    @Shadow
    public abstract void rebuildCurrentList();

    @Inject(method = {"load", "loadProfile"}, at = @At("RETURN"))
    private void zakoopt$showByDefault(CallbackInfo ci) {
        if (this.allStatuses.putIfAbsent(Identifier.fromNamespaceAndPath("zakoopt", "status"), DebugScreenEntryStatus.IN_OVERLAY) == null) {
            this.rebuildCurrentList();
        }
    }
}
