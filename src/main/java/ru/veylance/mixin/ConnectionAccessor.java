package ru.veylance.mixin;

import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Connection.class)
public interface ConnectionAccessor {
    @Accessor("packetListener")
    @Mutable
    void veylance$setPacketListener(PacketListener packetListener);

    @Accessor("disconnectListener")
    @Mutable
    void veylance$setDisconnectListener(PacketListener packetListener);
}
