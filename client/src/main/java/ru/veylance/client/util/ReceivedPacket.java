package ru.veylance.client.util;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;

public record ReceivedPacket(Packet<?> packet, ClientPacketListener listener, long received) {
    @Override
    public final String toString() {
        Object instance = this;
        return (String)(recordString((ReceivedPacket)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return recordHash((ReceivedPacket)instance);
        }

    @Override
    public final boolean equals(Object other) {
        return equalsImpl(this, other);
    }

    public Packet<?> packet() {
        return (Packet<?>)packetImpl(this);
    }

    public ClientPacketListener listener() {
        return (ClientPacketListener)listenerImpl(this);
    }

    public long received() {
        return receivedImpl(this);
    }

    private static String recordString(ReceivedPacket record) {
        return RecordSupport.toString(record, ReceivedPacket.class, "packet;listener;received", "1:packet\n1:listener\n1:received");
    }

    private static int recordHash(ReceivedPacket record) {
        return RecordSupport.hashCode(record, ReceivedPacket.class, "packet;listener;received", "1:packet\n1:listener\n1:received");
    }

    private static boolean recordEquals(ReceivedPacket record, Object other) {
        return RecordSupport.equals(record, other, ReceivedPacket.class, "packet;listener;received", "1:packet\n1:listener\n1:received");
    }

    public static boolean equalsImpl(Object instance, Object other) {
        return recordEquals((ReceivedPacket)instance, other);
    }

    public static Object listenerImpl(Object instance) {
        return ((ReceivedPacket)instance).listener;
    }

    public static Object packetImpl(Object instance) {
        return ((ReceivedPacket)instance).packet;
    }

    public static long receivedImpl(Object instance) {
        return ((ReceivedPacket)instance).received;
    }

}
