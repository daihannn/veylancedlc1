package dev.veylance.mixin;
import dev.veylance.misc.DoubleJoiner.RemoteBridge;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ClientPacketListener.class)
public class DoubleJoinerWorldMixin {
    @Inject(method="handleLevelChunkWithLight",at=@At("TAIL"))
    private void veylance$bridgeChunk(ClientboundLevelChunkWithLightPacket packet,CallbackInfo ci) { RemoteBridge.dirty(packet.x(),packet.z()); }
    @Inject(method="handleBlockUpdate",at=@At("TAIL"))
    private void veylance$bridgeBlock(ClientboundBlockUpdatePacket packet,CallbackInfo ci) { RemoteBridge.dirty(packet.getPos().getX()>>4,packet.getPos().getZ()>>4); }
    @Inject(method="handleChunkBlocksUpdate",at=@At("TAIL"))
    private void veylance$bridgeBlocks(ClientboundSectionBlocksUpdatePacket packet,CallbackInfo ci) { packet.runUpdates((pos,state)->RemoteBridge.dirty(pos.getX()>>4,pos.getZ()>>4)); }
}
