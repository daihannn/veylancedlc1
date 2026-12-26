package ru.veylance.client.util;

import java.util.Iterator;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.block.state.BlockState;

public final class NoSlowPacketQueue {
    private static final int LIVING_FLAGS_DATA_ID = 8;
    private static final int USING_ITEM_FLAG = 1;
    private static final long MAX_HOLD_MILLIS = 4000L;
    private static final int MAX_QUEUED_PACKETS = 128;
    private final ConcurrentHashMap metadataStatesByPingId;
    private final Queue pendingPongs;
    private final Queue pendingIncomingPackets;
    private volatile int pendingUseMetadataState;
    private volatile boolean holdingPongs;
    private volatile boolean replayingPackets;
    private volatile long holdStartedMillis;
    private volatile Object heldConnection;
    private int useSequence;
    private int heldUseSequence;
    private boolean restartRequested;
    private long lastUseRequestMillis;

    public NoSlowPacketQueue() {
        this.metadataStatesByPingId = new ConcurrentHashMap();
        this.pendingPongs = new ConcurrentLinkedQueue();
        this.pendingIncomingPackets = new ConcurrentLinkedQueue();
        this.heldUseSequence = -1;
    }

    public boolean incoming(Packet packet, Minecraft minecraft) {
        return incomingImpl(this, packet, minecraft);
    }

    public boolean outgoing(Packet packet, Minecraft minecraft) {
        return outgoingImpl(this, packet, minecraft);
    }

    public void tick(boolean active, Minecraft minecraft) {
        tickImpl(this, active, minecraft);
    }

    public boolean canBypass() {
        return canBypassImpl(this);
    }

    public boolean keepsSprint() {
        return keepsSprintImpl(this);
    }

    public void reset() {
        resetImpl(this);
    }

    private void release() {
        releaseImpl(this);
    }

    private void clear() {
        clearImpl(this);
    }

    private static void lmb_relevant_0(boolean[] var0_arg, LocalPlayer var1_arg, BlockPos var2_arg, BlockState var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        if (!((boolean[])obj)[0] && evalCheck36(obj3, obj2)) {
            ((boolean[])obj)[0] = true;
        }
        }

    private static Runnable resolveRunnable47(NoSlowPacketQueue noSlowPacketQueue) {
        return makeReturn458(noSlowPacketQueue);
    }

    private static Runnable resolveRunnable38(NoSlowPacketQueue noSlowPacketQueue) {
        return makeReturn459(noSlowPacketQueue);
    }

    private static Runnable resolveRunnable243(NoSlowPacketQueue noSlowPacketQueue) {
        return makeReturn460(noSlowPacketQueue);
    }

    private static BiConsumer<BlockPos, BlockState> resolveBiConsumer18(boolean[] flags, LocalPlayer player) {
        return makeReturn461(flags, player);
    }

    public static boolean canBypassImpl(Object instance) {
        if (!((NoSlowPacketQueue)instance).holdingPongs) {
            return false;
        }

        int heldUseSequence = ((NoSlowPacketQueue)instance).heldUseSequence;
        int useSequence = ((NoSlowPacketQueue)instance).useSequence;
        return heldUseSequence != useSequence ? false : evalCheck319(Minecraft.getInstance().player);
    }

    public static void clearImpl(Object instance) {
        ((NoSlowPacketQueue)instance).pendingPongs.clear();
        ((NoSlowPacketQueue)instance).pendingIncomingPackets.clear();
        ((NoSlowPacketQueue)instance).metadataStatesByPingId.clear();
        ((NoSlowPacketQueue)instance).pendingUseMetadataState = 0;
        ((NoSlowPacketQueue)instance).holdingPongs = false;
        ((NoSlowPacketQueue)instance).heldConnection = null;
        ((NoSlowPacketQueue)instance).heldUseSequence = -1;
        ((NoSlowPacketQueue)instance).useSequence = 0;
        ((NoSlowPacketQueue)instance).restartRequested = false;
    }

    public static boolean incomingImpl(Object instance, Object packet, Object minecraft) {
        Object obj = instance;
        boolean flag = packet instanceof ClientboundLoginPacket;
        if (flag) {
            Runnable obj2 = resolveRunnable47((NoSlowPacketQueue)instance);
            ((Minecraft)minecraft).execute(obj2);
            return false;
        }

        boolean obj3 = packet instanceof ClientboundPlayerPositionPacket;
        if (!obj3) {
            boolean obj4 = packet instanceof ClientboundRespawnPacket;
            if (!obj4) {
                LocalPlayer player = ((Minecraft)minecraft).player;
                if (player == null) {
                    return false;
                }

                label59: {
                    boolean obj6 = packet instanceof ClientboundSetEntityDataPacket;
                    if (obj6) {
                        ClientboundSetEntityDataPacket obj7 = (ClientboundSetEntityDataPacket)packet;
                        int i = obj7.id();
                        int id = player.getId();
                        if (i == id) {
                            Iterator obj8 = obj7.packedItems().iterator();

                            while (true) {
                                if (!obj8.hasNext()) {
                                    break label59;
                                }

                                Object obj9 = obj8.next();
                                DataValue dataValue = (DataValue)obj9;
                                if (dataValue.id() == 8) {
                                    Object obj10 = dataValue.value();
                                    boolean flag2 = obj10 instanceof Byte;
                                    if (flag2) {
                                        int obj11 = (Byte)obj10 & 1;
                                        byte pendingUseMetadataState;
                                        if (obj11 != 0) {
                                            pendingUseMetadataState = 1;
                                        } else {
                                            pendingUseMetadataState = 2;
                                        }

                                        ((NoSlowPacketQueue)obj).pendingUseMetadataState = pendingUseMetadataState;
                                    }
                                }
                            }
                        }
                    }

                    boolean obj12 = packet instanceof ClientboundPingPacket;
                    if (obj12) {
                        ClientboundPingPacket obj13 = (ClientboundPingPacket)packet;
                        int pendingUseMetadataState2 = ((NoSlowPacketQueue)instance).pendingUseMetadataState;
                        if (pendingUseMetadataState2 != 0) {
                            ((NoSlowPacketQueue)instance).pendingUseMetadataState = 0;
                            if (((NoSlowPacketQueue)instance).metadataStatesByPingId.size() > 64) {
                                ((NoSlowPacketQueue)instance).metadataStatesByPingId.clear();
                            }

                            ConcurrentHashMap metadataStatesByPingId = ((NoSlowPacketQueue)instance).metadataStatesByPingId;
                            Integer id2 = obj13.getId();
                            Integer i2 = pendingUseMetadataState2;
                            metadataStatesByPingId.put(id2, i2);
                        }
                    }
                }

                if (!((NoSlowPacketQueue)obj).holdingPongs) {
                    return false;
                }

                if (!evalCheck59(packet, player)) {
                    return false;
                }

                if (((NoSlowPacketQueue)obj).pendingIncomingPackets.size() >= 128) {
                    Runnable obj14 = resolveRunnable243((NoSlowPacketQueue)obj);
                    ((Minecraft)minecraft).execute(obj14);
                    return false;
                }

                ((NoSlowPacketQueue)obj).pendingIncomingPackets.add(packet);
                return true;
            }
        }

        Runnable obj5 = resolveRunnable38((NoSlowPacketQueue)instance);
        ((Minecraft)minecraft).execute(obj5);
        return false;
    }

    public static boolean keepsSprintImpl(Object instance) {
        LocalPlayer player = Minecraft.getInstance().player;
        return canBypassImpl(instance)
            && player != null
            && player.input != null
            && player.input.hasForwardImpulse()
            && !player.horizontalCollision
            && !player.minorHorizontalCollision
            && player.getFoodData().getFoodLevel() > 6
            && !player.isInWater()
            && !player.isUnderWater()
            && !player.isFallFlying()
            && !player.isPassenger();
    }

    public static boolean outgoingImpl(Object instance, Object packet, Object minecraft) {
        if (((NoSlowPacketQueue)instance).replayingPackets) {
            return false;
        }

        LocalPlayer player = ((Minecraft)minecraft).player;
        if (player == null) {
            return false;
        }

        boolean obj = packet instanceof ServerboundUseItemPacket;
        if (obj) {
            InteractionHand obj2 = ((ServerboundUseItemPacket)packet).hand();
            if (evalCheck34(player.getItemInHand(obj2).getUseAnimation())) {
                int useSequence = ((NoSlowPacketQueue)instance).useSequence + 1;
                ((NoSlowPacketQueue)instance).useSequence = useSequence;
                long lastUseRequestMillis = System.currentTimeMillis();
                ((NoSlowPacketQueue)instance).lastUseRequestMillis = lastUseRequestMillis;
                return false;
            }
        }

        label50: {
            boolean obj3 = packet instanceof ServerboundPlayerActionPacket;
            if (obj3) {
                Action action = ((ServerboundPlayerActionPacket)packet).getAction();
                Action releaseUseItem = Action.RELEASE_USE_ITEM;
                if (action == releaseUseItem) {
                    break label50;
                }
            }

            boolean obj4 = packet instanceof ServerboundAcceptTeleportationPacket;
            if (!obj4) {
                boolean obj5 = packet instanceof ServerboundPongPacket;
                if (!obj5) {
                    return false;
                }

                ServerboundPongPacket obj6 = (ServerboundPongPacket)packet;
                ConcurrentHashMap metadataStatesByPingId = ((NoSlowPacketQueue)instance).metadataStatesByPingId;
                Integer id = obj6.getId();
                Object obj7 = metadataStatesByPingId.remove(id);
                Integer i = (Integer)obj7;
                if (i != null && i == 1 && evalCheck319(player)) {
                    if (((NoSlowPacketQueue)instance).holdingPongs) {
                        releaseImpl(instance);
                    }

                    ((NoSlowPacketQueue)instance).holdingPongs = true;
                    ClientPacketListener heldConnection = ((Minecraft)minecraft).getConnection();
                    ((NoSlowPacketQueue)instance).heldConnection = heldConnection;
                    int heldUseSequence = ((NoSlowPacketQueue)instance).useSequence;
                    ((NoSlowPacketQueue)instance).heldUseSequence = heldUseSequence;
                    long holdStartedMillis = System.currentTimeMillis();
                    ((NoSlowPacketQueue)instance).holdStartedMillis = holdStartedMillis;
                    ((NoSlowPacketQueue)instance).pendingPongs.add(obj6);
                    return true;
                }

                if (i != null && ((NoSlowPacketQueue)instance).holdingPongs) {
                    releaseImpl(instance);
                    return false;
                }

                if (!((NoSlowPacketQueue)instance).holdingPongs) {
                    return false;
                }

                ((NoSlowPacketQueue)instance).pendingPongs.add(obj6);
                return true;
            }
        }

        releaseImpl(instance);
        return false;
    }

    public static void releaseImpl(Object instance) {
        Object obj = instance;
        if (((NoSlowPacketQueue)instance).holdingPongs
            || !((NoSlowPacketQueue)instance).pendingPongs.isEmpty()
            || !((NoSlowPacketQueue)instance).pendingIncomingPackets.isEmpty()) {
            ((NoSlowPacketQueue)instance).holdingPongs = false;
            Object heldConnection = ((NoSlowPacketQueue)instance).heldConnection;
            ((NoSlowPacketQueue)instance).replayingPackets = true;

            try {
                label45:
                while (true) {
                    Object obj2 = ((NoSlowPacketQueue)obj).pendingPongs.poll();
                    ServerboundPongPacket serverboundPongPacket = (ServerboundPongPacket)obj2;
                    if (serverboundPongPacket == null) {
                        while (true) {
                            Object obj3 = ((NoSlowPacketQueue)obj).pendingIncomingPackets.poll();
                            Packet packet = (Packet)obj3;
                            if (packet == null) {
                                break label45;
                            }

                            if (heldConnection != null) {
                                ClientPacketListener connection = Minecraft.getInstance().getConnection();
                                if (heldConnection == connection) {
                                    execStep475(packet, heldConnection);
                                }
                            }
                        }
                    }

                    if (heldConnection != null) {
                        ClientPacketListener connection2 = Minecraft.getInstance().getConnection();
                        if (heldConnection == connection2) {
                            ((ClientPacketListener)heldConnection).send(serverboundPongPacket);
                        }
                    }
                }
            } catch (Throwable failure) {
                ((NoSlowPacketQueue)obj).replayingPackets = false;
                ((NoSlowPacketQueue)obj).heldConnection = null;
                throw Exceptions.rethrow(failure);
            }

            ((NoSlowPacketQueue)obj).replayingPackets = false;
            ((NoSlowPacketQueue)obj).heldConnection = null;
        }

    }

    public static void resetImpl(Object instance) {
        releaseImpl(instance);
        clearImpl(instance);
    }

    public static void tickImpl(Object instance, boolean active, Object minecraft) {
        if (active && ((Minecraft)minecraft).player != null) {
            ClientPacketListener connection = ((Minecraft)minecraft).getConnection();
            label48:
            if (connection != null) {
                if (((NoSlowPacketQueue)instance).heldConnection != null) {
                    Object heldConnection = ((NoSlowPacketQueue)instance).heldConnection;
                    ClientPacketListener connection2 = ((Minecraft)minecraft).getConnection();
                    if (heldConnection != connection2) {
                        break label48;
                    }
                }

                LocalPlayer player = ((Minecraft)minecraft).player;
                if (!player.isUsingItem()) {
                    ((NoSlowPacketQueue)instance).restartRequested = false;
                }

                long obj = System.currentTimeMillis();
                if (((NoSlowPacketQueue)instance).holdingPongs) {
                    long holdStartedMillis = ((NoSlowPacketQueue)instance).holdStartedMillis;
                    if (Long.compare(obj - holdStartedMillis, 4000L) > 0) {
                        releaseImpl(instance);
                    } else if (keepsSprintImpl(instance)) {
                        player.setSprinting(true);
                    }
                } else if (!((NoSlowPacketQueue)instance).restartRequested) {
                    int heldUseSequence = ((NoSlowPacketQueue)instance).heldUseSequence;
                    int useSequence = ((NoSlowPacketQueue)instance).useSequence;
                    if (heldUseSequence != useSequence
                        && evalCheck319(player)
                        && ((Minecraft)minecraft).options.keyUse.isDown()
                        && ((Minecraft)minecraft).gameMode != null) {
                        ClientPacketListener connection3 = ((Minecraft)minecraft).getConnection();
                        UUID uuid = player.getUUID();
                        PlayerInfo playerInfo = connection3.getPlayerInfo(uuid);
                        long l;
                        if (playerInfo == null) {
                            l = 100L;
                        } else {
                            l = playerInfo.getLatency();
                        }

                        long lastUseRequestMillis = ((NoSlowPacketQueue)instance).lastUseRequestMillis;
                        long l2 = obj - lastUseRequestMillis;
                        long l3 = l + 150L;
                        if (Long.compare(l2, l3) > 0) {
                            ((NoSlowPacketQueue)instance).restartRequested = true;
                            InteractionHand usedItemHand = player.getUsedItemHand();
                            ((Minecraft)minecraft).gameMode.releaseUsingItem(player);
                            ((Minecraft)minecraft).gameMode.useItem(player, usedItemHand);
                        }
                    }
                }

                return;
            }
        }

        resetImpl(instance);
    }

    public static boolean evalCheck34(Object obj) {
        ItemUseAnimation eat = ItemUseAnimation.EAT;
        if (obj == eat) {
            return true;
        }

        ItemUseAnimation drink = ItemUseAnimation.DRINK;
        if (obj == drink) {
            return true;
        }

        ItemUseAnimation bow = ItemUseAnimation.BOW;
        if (obj == bow) {
            return true;
        }

        ItemUseAnimation crossbow = ItemUseAnimation.CROSSBOW;
        return obj == crossbow;
    }

    public static boolean evalCheck36(Object obj, Object obj2) {
        double obj3 = ((BlockPos)obj).getX() + 0.5;
        double d = ((BlockPos)obj).getY() + 0.5;
        double d2 = ((BlockPos)obj).getZ() + 0.5;
        double d3 = ((LocalPlayer)obj2).distanceToSqr(obj3, d, d2);
        int i = d3 != 16.0 ? (!Double.isNaN(d3) && !Double.isNaN(16.0) ? Double.compare(d3, 16.0) : 1) : 0;
        return i <= 0;
    }

    public static boolean evalCheck59(Object obj, Object obj2) {
        int id = ((LocalPlayer)obj2).getId();
        boolean flag = obj instanceof ClientboundSetEntityMotionPacket;
        if (flag) {
            int obj3 = ((ClientboundSetEntityMotionPacket)obj).id();
            return obj3 == id;
        }

        boolean obj4 = obj instanceof ClientboundExplodePacket;
        if (!obj4) {
            boolean obj5 = obj instanceof ClientboundPlayerAbilitiesPacket;
            if (!obj5) {
                boolean obj6 = obj instanceof ClientboundUpdateMobEffectPacket;
                if (obj6) {
                    ClientboundUpdateMobEffectPacket obj7 = (ClientboundUpdateMobEffectPacket)obj;
                    return obj7.getEntityId() == id && evalCheck203(obj7.getEffect());
                }

                boolean obj8 = obj instanceof ClientboundRemoveMobEffectPacket;
                if (!obj8) {
                    boolean obj10 = obj instanceof ClientboundBlockUpdatePacket;
                    if (obj10) {
                        return evalCheck36(((ClientboundBlockUpdatePacket)obj).getPos(), obj2);
                    }

                    boolean obj11 = obj instanceof ClientboundSectionBlocksUpdatePacket;
                    if (obj11) {
                        ClientboundSectionBlocksUpdatePacket obj12 = (ClientboundSectionBlocksUpdatePacket)obj;
                        boolean[] flags = new boolean[]{false};
                        BiConsumer biConsumer = resolveBiConsumer18(flags, (LocalPlayer)obj2);
                        obj12.runUpdates(biConsumer);
                        return flags[0];
                    }

                    return false;
                }

                ClientboundRemoveMobEffectPacket obj9 = (ClientboundRemoveMobEffectPacket)obj;
                return obj9.entityId() == id && evalCheck203(obj9.effect());
            }
        }

        return true;
    }

    public static void execStep475(Object obj, Object obj2) {
        ((Packet)obj).handle((PacketListener)obj2);
    }

    public static boolean evalCheck319(Object obj) {
        return obj != null && ((LocalPlayer)obj).isUsingItem() && evalCheck34(((LocalPlayer)obj).getUseItem().getUseAnimation());
    }

    public static boolean evalCheck203(Object obj) {
        Holder speed = MobEffects.SPEED;
        if (obj == speed) {
            return true;
        }

        Holder slowness = MobEffects.SLOWNESS;
        if (obj == slowness) {
            return true;
        }

        Holder jumpBoost = MobEffects.JUMP_BOOST;
        if (obj == jumpBoost) {
            return true;
        }

        Holder levitation = MobEffects.LEVITATION;
        if (obj == levitation) {
            return true;
        }

        Holder slowFalling = MobEffects.SLOW_FALLING;
        if (obj == slowFalling) {
            return true;
        }

        Holder dolphinsGrace = MobEffects.DOLPHINS_GRACE;
        if (obj == dolphinsGrace) {
            return true;
        }

        Holder blindness = MobEffects.BLINDNESS;
        return obj == blindness;
    }

    public static Runnable makeReturn458(NoSlowPacketQueue noSlowPacketQueue) {
        return () -> { NoSlowPacketQueue.writeValue552(noSlowPacketQueue); };
    }

    public static Runnable makeReturn459(NoSlowPacketQueue noSlowPacketQueue) {
        return () -> { NoSlowPacketQueue.writeValue553(noSlowPacketQueue); };
    }

    public static Runnable makeReturn460(NoSlowPacketQueue noSlowPacketQueue) {
        return () -> { NoSlowPacketQueue.writeValue553(noSlowPacketQueue); };
    }

    public static BiConsumer<BlockPos, BlockState> makeReturn461(boolean[] flags, LocalPlayer player) {
        return (_p0, _p1) -> { NoSlowPacketQueue.writeValue554(flags, player, (BlockPos)_p0, (BlockState)_p1); };
    }

    public static void writeValue552(NoSlowPacketQueue noSlowPacketQueue) {
        noSlowPacketQueue.clear();
    }

    public static void writeValue553(NoSlowPacketQueue noSlowPacketQueue) {
        noSlowPacketQueue.release();
    }

    public static void writeValue554(boolean[] flags, LocalPlayer player, BlockPos pos, BlockState state) {
        lmb_relevant_0(flags, player, pos, state);
    }

}
