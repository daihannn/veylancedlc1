package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.FakePlayerModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin8 {
    @Inject(method = "handleExplosion", at = @At("TAIL"))
    private void hf637f(ClientboundExplodePacket clientboundExplodePacket, CallbackInfo ci) {
        FakePlayerModule fakePlayerModule = (FakePlayerModule)ModuleRegistry.INSTANCE.getByClass(FakePlayerModule.class);
        if (fakePlayerModule != null) {
            fakePlayerModule.update97(((ClientPacketListener)(Object)this).getLevel(), clientboundExplodePacket);
        }
    }
}
