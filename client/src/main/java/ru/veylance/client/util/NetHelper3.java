package ru.veylance.client.util;

import io.netty.channel.ChannelFutureListener;
import java.util.ArrayDeque;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

public final class NetHelper3 {
    private static final long stamp338;
    private static final int count980 = 128;
    private final ArrayDeque arrayDeque10;
    private Object state493;
    private Object state494;
    private Object state495;
    private long stamp339;
    private boolean enabled376;

    public NetHelper3() {
        this.arrayDeque10 = new ArrayDeque();
    }

    public synchronized void begin(Minecraft mc) {
        beginImpl(this, mc);
    }

    public synchronized void afterInteraction() {
        Object instance = this;
        if (((NetHelper3)instance).state493 != null) {
            ((NetHelper3)instance).enabled376 = true;
        }
        }

    public synchronized void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public synchronized boolean outgoing(Minecraft mc, Packet packet) {
        return outgoingImpl(this, mc, packet);
    }

    public synchronized void accepted(Packet packet) {
        acceptedImpl(this, packet);
    }

    public synchronized void reset(boolean flag) {
        resetImpl(this, flag);
    }

    public static void acceptedImpl(Object instance, Object obj) {
        if (((NetHelper3)instance).enabled376) {
            boolean obj2 = obj instanceof ServerboundMovePlayerPacket;
            if (obj2) {
                resetImpl(instance, true);
            }
        }
    }

    public static void beginImpl(Object instance, Object obj) {
        resetImpl(instance, true);
        if (((Minecraft)obj).player != null && ((Minecraft)obj).level != null && ((Minecraft)obj).getConnection() != null) {
            ClientPacketListener connection = ((Minecraft)obj).getConnection();
            ((NetHelper3)instance).state493 = connection;
            LocalPlayer player = ((Minecraft)obj).player;
            ((NetHelper3)instance).state494 = player;
            ClientLevel level = ((Minecraft)obj).level;
            ((NetHelper3)instance).state495 = level;
            long l = System.nanoTime();
            long l2 = stamp338;
            long l3 = l + l2;
            ((NetHelper3)instance).stamp339 = l3;
        }
    }

    public static boolean outgoingImpl(Object instance, Object obj, Object obj2) {
        tickImpl(instance, obj);
        if (((NetHelper3)instance).state493 == null) {
            return false;
        } else {
            boolean obj3 = obj2 instanceof ServerboundPongPacket;
            if (!obj3) {
                return false;
            } else {
                ServerboundPongPacket obj4 = (ServerboundPongPacket)obj2;
                if (obj4.getId() < -32767) {
                    return false;
                } else if (obj4.getId() > 0) {
                    return false;
                } else if (((NetHelper3)instance).arrayDeque10.size() >= 128) {
                    resetImpl(instance, true);
                    return false;
                } else {
                    ((NetHelper3)instance).arrayDeque10.addLast(obj4);
                    return true;
                }
            }
        }
    }

    public static void resetImpl(Object instance, boolean flag) {
        Object obj;
        Object obj2;
        boolean flag3;
        label23: {
            obj = instance;
            boolean flag2 = flag;
            obj2 = ((NetHelper3)instance).state493;
            if (flag2) {
                Minecraft minecraft = Minecraft.getInstance();
                if (evalCheck134(instance, minecraft)) {
                    flag3 = true;
                    break label23;
                }
            }

            flag3 = false;
        }

        ((NetHelper3)instance).state493 = null;
        ((NetHelper3)instance).state494 = null;
        ((NetHelper3)instance).state495 = null;
        ((NetHelper3)instance).enabled376 = false;

        while (!((NetHelper3)obj).arrayDeque10.isEmpty()) {
            Object obj3 = ((NetHelper3)obj).arrayDeque10.removeFirst();
            ServerboundPongPacket serverboundPongPacket = (ServerboundPongPacket)obj3;
            if (flag3 && ((ClientPacketListener)obj2).getConnection().isConnected()) {
                ((ClientPacketListener)obj2).getConnection().send(serverboundPongPacket, (ChannelFutureListener)null);
            }
        }
    }

    public static void tickImpl(Object instance, Object obj) {
        if (((NetHelper3)instance).state493 != null) {
            if (!evalCheck134(instance, obj)) {
                resetImpl(instance, false);
            } else {
                long obj2 = System.nanoTime();
                long l = ((NetHelper3)instance).stamp339;
                if (Long.compare(obj2 - l, 0L) < 0
                    && ((LocalPlayer)((NetHelper3)instance).state494).isAlive()
                    && !((LocalPlayer)((NetHelper3)instance).state494).isPassenger()
                    && ((Minecraft)obj).gui.screen() == null) {
                    return;
                }

                resetImpl(instance, true);
            }
        }
    }

    public static boolean evalCheck134(Object obj, Object obj2) {
        if (((NetHelper3)obj).state493 == null) {
            return false;
        }

        Object obj3 = ((NetHelper3)obj).state493;
        ClientPacketListener connection = ((Minecraft)obj2).getConnection();
        if (obj3 != connection) {
            return false;
        }

        Object obj4 = ((NetHelper3)obj).state494;
        LocalPlayer player = ((Minecraft)obj2).player;
        if (obj4 != player) {
            return false;
        }

        Object obj5 = ((NetHelper3)obj).state495;
        ClientLevel level = ((Minecraft)obj2).level;
        return obj5 != level ? false : ((ClientPacketListener)((NetHelper3)obj).state493).getConnection().isConnected();
    }

    static {
        long obj = TimeUnit.MILLISECONDS.toNanos(500L);
        stamp338 = obj;
    }
}
