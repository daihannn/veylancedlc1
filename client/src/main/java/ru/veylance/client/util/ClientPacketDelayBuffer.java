package ru.veylance.client.util;

import io.netty.channel.ChannelFutureListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class ClientPacketDelayBuffer {
    public static final ClientPacketDelayBuffer INSTANCE;
    private final TickTaskScheduler delayTasks;
    private final MillisTimer teleportTimer;
    private final List inventorySnapshot;
    private final ConcurrentLinkedQueue pendingPackets;
    private volatile int delayTicks;
    private int delayProgressTicks;
    private Object lastPlayer;
    private Object lastLevel;

    private ClientPacketDelayBuffer() {
        this.delayTasks = new TickTaskScheduler();
        this.teleportTimer = new MillisTimer();
        ItemStack empty = ItemStack.EMPTY;
        List emptySlots = Collections.nCopies(46, empty);
        this.inventorySnapshot = new ArrayList(emptySlots);
        this.pendingPackets = new ConcurrentLinkedQueue();
    }

    public void updateWorld(Minecraft minecraft_arg) {
        Object buffer = this;
        Object minecraft = minecraft_arg;
        Object state = buffer;
        Object previousPlayer = ((ClientPacketDelayBuffer)buffer).lastPlayer;
        LocalPlayer player = ((Minecraft)minecraft).player;
        if (previousPlayer == player) {
            Object previousLevel = ((ClientPacketDelayBuffer)buffer).lastLevel;
            ClientLevel level = ((Minecraft)minecraft).level;
            if (previousLevel == level) {
                return;
            }
        }

        ((ClientPacketDelayBuffer)buffer).pendingPackets.clear();
        TickTaskScheduler.resetImpl(((ClientPacketDelayBuffer)buffer).delayTasks);
        ((ClientPacketDelayBuffer)buffer).delayTicks = 0;
        ((ClientPacketDelayBuffer)buffer).delayProgressTicks = 0;
        LocalPlayer player2 = ((Minecraft)minecraft).player;
        ((ClientPacketDelayBuffer)buffer).lastPlayer = player2;
        ClientLevel level2 = ((Minecraft)minecraft).level;
        ((ClientPacketDelayBuffer)buffer).lastLevel = level2;
        int slotIndex = 0;

        while (true) {
            int snapshotSize = ((ClientPacketDelayBuffer)state).inventorySnapshot.size();
            if (slotIndex >= snapshotSize) {
                return;
            }

            List snapshot = ((ClientPacketDelayBuffer)state).inventorySnapshot;
            Object observedPlayer = ((ClientPacketDelayBuffer)state).lastPlayer;
            ItemStack stack;
            if (observedPlayer == null) {
                stack = ItemStack.EMPTY;
            } else {
                stack = ((LocalPlayer)((ClientPacketDelayBuffer)state).lastPlayer).inventoryMenu.getSlot(slotIndex).getItem();
            }

            snapshot.set(slotIndex, stack);
            slotIndex++;
        }
        }

    public void set_delay(int delayTicks) {
        set_delayImpl(this, delayTicks);
    }

    public void reset() {
        resetImpl(this);
    }

    public boolean isActive() {
        return isActiveImpl(this);
    }

    public boolean isTimerDue() {
        Object buffer = this;
        return MillisTimer.isDueImpl(((ClientPacketDelayBuffer)buffer).teleportTimer);
        }

    public ItemStack snapshotStack(int slot) {
        Object buffer = this;
        Object stackValue = ((ClientPacketDelayBuffer)buffer).inventorySnapshot.get(slot);
        return (ItemStack)((ItemStack)stackValue);
        }

    public void tick(Minecraft minecraft) {
        tickImpl(this, minecraft);
    }

    public boolean outgoing(ClientPacketListener listener, Packet packet) {
        return outgoingImpl(this, listener, packet);
    }

    public boolean incoming(ClientPacketListener listener, Packet packet) {
        return incomingImpl(this, listener, packet);
    }

    private boolean lmb_apply_delay_0(Minecraft minecraft, long nowMillis, int delayTicks, ReceivedPacket received) {
        return releaseAtTickDelay(this, minecraft, nowMillis, delayTicks, received);
    }

    private static void lmb_incoming_0(Minecraft minecraft, ClientPacketListener listener, ClientboundExplodePacket explosion) {
        runExplosionEffects(minecraft, listener, explosion);
    }

    private void lmb_set_delay_0(int delayTicks) {
        assignDelayTicks(this, delayTicks);
    }

    private static Runnable createDelayTask(ClientPacketDelayBuffer buffer, int delayTicks) {
        return makeReturn68(buffer, delayTicks);
    }

    private static Runnable createExplosionEffectsTask(Minecraft minecraft, ClientPacketListener listener, ClientboundExplodePacket explosion) {
        return makeReturn69(minecraft, listener, explosion);
    }

    private static Predicate<ReceivedPacket> createReleasePredicate(ClientPacketDelayBuffer buffer, Minecraft minecraft, long nowMillis, int delayTicks) {
        return makeReturn70(buffer, minecraft, nowMillis, delayTicks);
    }

    private static int classifyPacket(Packet packet, int restartIndex) {
        return runStep390(packet, restartIndex);
    }

    private static Consumer<Vec3> createKnockbackConsumer(LocalPlayer player) {
        return makeReturn71(player);
    }

    public static boolean releaseAtTickDelay(Object buffer, Object minecraft, long nowMillis, int delayTicks, Object received) {
        long delayMillis = delayTicks * 50L;
        return releasePacket(buffer, minecraft, received, nowMillis, delayMillis);
    }

    public static void runExplosionEffects(Object minecraft, Object listener, Object explosion) {
        playExplosionEffects(minecraft, listener, explosion);
    }

    public static void assignDelayTicks(Object buffer, int delayTicks) {
        ((ClientPacketDelayBuffer)buffer).delayTicks = delayTicks;
    }

    public static void resetImpl(Object buffer) {
        TickTaskScheduler.resetImpl(((ClientPacketDelayBuffer)buffer).delayTasks);
        ((ClientPacketDelayBuffer)buffer).delayTicks = 0;
        Minecraft minecraft = Minecraft.getInstance();
        applyDelay(buffer, minecraft, 0);
    }

    public static boolean incomingImpl(Object instance, Object listener, Object packet) {
        if (!isActiveImpl(instance)) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        boolean contentPacketType = packet instanceof ClientboundContainerSetContentPacket;
        if (!contentPacketType) {
            boolean slotPacketType = packet instanceof ClientboundContainerSetSlotPacket;
            if (!slotPacketType) {
                boolean motionPacketType = packet instanceof ClientboundSetEntityMotionPacket;
                if (motionPacketType) {
                    ClientboundSetEntityMotionPacket motionPacket = (ClientboundSetEntityMotionPacket)packet;
                    if (minecraft.player == null) {
                        return false;
                    }

                    int entityId = motionPacket.id();
                    int id = minecraft.player.getId();
                    if (entityId != id) {
                        return false;
                    }
                }

                boolean motionType = packet instanceof ClientboundSetEntityMotionPacket;
                if (!motionType) {
                    boolean blockUpdateType = packet instanceof ClientboundBlockUpdatePacket;
                    if (!blockUpdateType) {
                        boolean sectionUpdateType = packet instanceof ClientboundSectionBlocksUpdatePacket;
                        if (!sectionUpdateType) {
                            boolean blockAckType = packet instanceof ClientboundBlockChangedAckPacket;
                            if (!blockAckType) {
                                boolean explosionType = packet instanceof ClientboundExplodePacket;
                                if (!explosionType) {
                                    return false;
                                }
                            }
                        }
                    }
                }

                boolean explosionPacketType = packet instanceof ClientboundExplodePacket;
                if (explosionPacketType) {
                    ClientboundExplodePacket explosion = (ClientboundExplodePacket)packet;
                    Runnable effectsTask = createExplosionEffectsTask(minecraft, (ClientPacketListener)listener, explosion);
                    minecraft.execute(effectsTask);
                }

                ConcurrentLinkedQueue queue = ((ClientPacketDelayBuffer)instance).pendingPackets;
                long receivedMillis = System.currentTimeMillis();
                ReceivedPacket receivedPacket = new ReceivedPacket((Packet<?>)packet, (ClientPacketListener)listener, receivedMillis);
                queue.add(receivedPacket);
                return true;
            }
        }

        ConcurrentLinkedQueue inventoryQueue = ((ClientPacketDelayBuffer)instance).pendingPackets;
        long inventoryReceivedMillis = System.currentTimeMillis();
        ReceivedPacket receivedPacket2 = new ReceivedPacket((Packet<?>)packet, (ClientPacketListener)listener, inventoryReceivedMillis);
        inventoryQueue.add(receivedPacket2);
        return false;
    }

    public static boolean isActiveImpl(Object buffer) {
        return ((ClientPacketDelayBuffer)buffer).delayTicks > 0 && MillisTimer.hasElapsedImpl(((ClientPacketDelayBuffer)buffer).teleportTimer, 100L);
    }

    public static boolean outgoingImpl(Object buffer, Object listener, Object packet) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean teleportPacketType = packet instanceof ServerboundAcceptTeleportationPacket;
        if (teleportPacketType) {
            applyDelay(buffer, minecraft, 0);
            MillisTimer.resetImpl(((ClientPacketDelayBuffer)buffer).teleportTimer);
            return false;
        }

        boolean pongPacketType = packet instanceof ServerboundPongPacket;
        if (!pongPacketType) {
            return false;
        }

        if (!isActiveImpl(buffer)) {
            return false;
        }

        ConcurrentLinkedQueue queue = ((ClientPacketDelayBuffer)buffer).pendingPackets;
        long receivedMillis = System.currentTimeMillis();
        ReceivedPacket receivedPacket = new ReceivedPacket((Packet<?>)packet, (ClientPacketListener)listener, receivedMillis);
        queue.add(receivedPacket);
        return true;
    }

    public static void set_delayImpl(Object instance, int i) {
        TickTaskScheduler.resetImpl(((ClientPacketDelayBuffer)instance).delayTasks);
        TickTaskScheduler tasks = ((ClientPacketDelayBuffer)instance).delayTasks;
        Runnable assignment = createDelayTask((ClientPacketDelayBuffer)instance, i);
        TickTaskScheduler.enqueueImpl(tasks, assignment);
    }

    public static void tickImpl(Object buffer, Object minecraft) {
        Object state = buffer;
        Object game = minecraft;
        if (((Minecraft)minecraft).player != null) {
            if (MillisTimer.hasElapsedImpl(((ClientPacketDelayBuffer)buffer).teleportTimer, 100L)) {
                TickTaskScheduler.tickImpl(((ClientPacketDelayBuffer)buffer).delayTasks);
                int configuredDelay = ((ClientPacketDelayBuffer)buffer).delayTicks;
                applyDelay(buffer, minecraft, configuredDelay);
            }

            if (!isActiveImpl(buffer)) {
                int slotIndex = 0;

                while (true) {
                    int inventorySize = ((Minecraft)game).player.inventoryMenu.slots.size();
                    if (slotIndex >= inventorySize) {
                        return;
                    }

                    List snapshot = ((ClientPacketDelayBuffer)state).inventorySnapshot;
                    ItemStack item = ((Minecraft)game).player.inventoryMenu.getSlot(slotIndex).getItem();
                    snapshot.set(slotIndex, item);
                    slotIndex++;
                }
            }
        }
    }

    public static boolean releasePacket(Object buffer, Object minecraft, Object received, long nowMillis, long delayMillis) {
        Object state = buffer;
        long receivedResult = ReceivedPacket.receivedImpl(received);
        if (Long.compare(nowMillis - receivedResult, delayMillis) < 0) {
            return false;
        }

        ClientPacketListener connection = ((Minecraft)minecraft).getConnection();
        Object listenerResult = ReceivedPacket.listenerImpl(received);
        if (connection == listenerResult && ((ClientPacketListener)ReceivedPacket.listenerImpl(received)).getConnection().isConnected()) {
            Object listenerResult2 = ReceivedPacket.listenerImpl(received);
            Object packetResult = ReceivedPacket.packetImpl(received);
            Objects.requireNonNull(packetResult);
            int packetKind = classifyPacket((Packet)packetResult, 0);
            switch (packetKind) {
                case 0:
                    ClientboundBlockUpdatePacket blockUpdate = (ClientboundBlockUpdatePacket)packetResult;
                    ((ClientPacketListener)listenerResult2).handleBlockUpdate(blockUpdate);
                    break;
                case 1:
                    ClientboundSectionBlocksUpdatePacket sectionUpdate = (ClientboundSectionBlocksUpdatePacket)packetResult;
                    ((ClientPacketListener)listenerResult2).handleChunkBlocksUpdate(sectionUpdate);
                    break;
                case 2:
                    ClientboundSetEntityMotionPacket entityMotion = (ClientboundSetEntityMotionPacket)packetResult;
                    ((ClientPacketListener)listenerResult2).handleSetEntityMotion(entityMotion);
                    break;
                case 3:
                    ClientboundBlockChangedAckPacket blockAck = (ClientboundBlockChangedAckPacket)packetResult;
                    ((ClientPacketListener)listenerResult2).handleBlockChangedAck(blockAck);
                    break;
                case 4:
                    ClientboundExplodePacket explosion = (ClientboundExplodePacket)packetResult;
                    if (((Minecraft)minecraft).player != null) {
                        Optional knockback = explosion.playerKnockback();
                        LocalPlayer player = ((Minecraft)minecraft).player;
                        Objects.requireNonNull(player);
                        Consumer applyKnockback = createKnockbackConsumer(player);
                        knockback.ifPresent(applyKnockback);
                    }
                    break;
                case 5:
                    ClientboundContainerSetContentPacket content = (ClientboundContainerSetContentPacket)packetResult;
                    if (content.containerId() == 0) {
                        int slotIndex = 0;

                        while (true) {
                            int bulkCopyLimit = ((ClientPacketDelayBuffer)state).inventorySnapshot.size() - 1;
                            if (slotIndex >= bulkCopyLimit) {
                                break;
                            }

                            List snapshot = ((ClientPacketDelayBuffer)state).inventorySnapshot;
                            Object stackValue = content.items().get(slotIndex);
                            ItemStack stack = (ItemStack)stackValue;
                            snapshot.set(slotIndex, stack);
                            slotIndex++;
                        }
                    }
                    break;
                case 6:
                    ClientboundContainerSetSlotPacket slotUpdate = (ClientboundContainerSetSlotPacket)packetResult;
                    if (slotUpdate.getContainerId() == 0) {
                        List slotSnapshot = ((ClientPacketDelayBuffer)buffer).inventorySnapshot;
                        int slot = slotUpdate.getSlot();
                        ItemStack item = slotUpdate.getItem();
                        slotSnapshot.set(slot, item);
                    }
                    break;
                case 7:
                    ServerboundPongPacket pong = (ServerboundPongPacket)packetResult;
                    sendPong(buffer, listenerResult2, pong);
            }

            return true;
        } else {
            return true;
        }
    }

    public static void applyDelay(Object buffer, Object minecraft, int delayTicks) {
        int clampedProgress = Mth.clamp(((ClientPacketDelayBuffer)buffer).delayProgressTicks + 1, 0, delayTicks);
        ((ClientPacketDelayBuffer)buffer).delayProgressTicks = clampedProgress;
        long nowMillis = System.currentTimeMillis();
        ConcurrentLinkedQueue queue = ((ClientPacketDelayBuffer)buffer).pendingPackets;
        Predicate releasePredicate = createReleasePredicate((ClientPacketDelayBuffer)buffer, (Minecraft)minecraft, nowMillis, delayTicks);
        queue.removeIf(releasePredicate);
    }

    public static void playExplosionEffects(Object minecraft, Object listener, Object explosion) {
        if (((Minecraft)minecraft).level != null && ((Minecraft)minecraft).getConnection() == listener) {
            Vec3 center = ((ClientboundExplodePacket)explosion).center();
            if (((ClientboundExplodePacket)explosion).playSound()) {
                float firstRandom = ((Minecraft)minecraft).level.getRandom().nextFloat();
                float secondRandom = ((Minecraft)minecraft).level.getRandom().nextFloat();
                float pitchJitter = (firstRandom - secondRandom) * 0.2F;
                float pitch = (1.0F + pitchJitter) * 0.7F;
                ClientLevel level = ((Minecraft)minecraft).level;
                double x = center.x;
                double y = center.y;
                double z = center.z;
                Object explosionSoundValue = ((ClientboundExplodePacket)explosion).explosionSound().value();
                SoundEvent sound = (SoundEvent)explosionSoundValue;
                SoundSource blocks = SoundSource.BLOCKS;
                level.playLocalSound(x, y, z, sound, blocks, 4.0F, pitch, false);
            }

            ClientLevel level2 = ((Minecraft)minecraft).level;
            ParticleOptions particle = ((ClientboundExplodePacket)explosion).explosionParticle();
            double x2 = center.x;
            double y2 = center.y;
            double z2 = center.z;
            level2.addParticle(particle, x2, y2, z2, 1.0, 0.0, 0.0);
            ClientLevel level3 = ((Minecraft)minecraft).level;
            float radius = ((ClientboundExplodePacket)explosion).radius();
            int blockCount = ((ClientboundExplodePacket)explosion).blockCount();
            WeightedList blockParticles = ((ClientboundExplodePacket)explosion).blockParticles();
            level3.trackExplosionEffects(center, radius, blockCount, blockParticles);
        }
    }

    public static void sendPong(Object buffer, Object listener, Object packet) {
        ((ClientPacketListener)listener).getConnection().send((Packet<?>)packet, (ChannelFutureListener)null, true);
    }

    private static int runStep390(Packet packet, int i) {
        if (packet == null) {
            return -1;
        } else if (i <= 0 && packet instanceof ClientboundBlockUpdatePacket) {
            return 0;
        } else if (i <= 1 && packet instanceof ClientboundSectionBlocksUpdatePacket) {
            return 1;
        } else if (i <= 2 && packet instanceof ClientboundSetEntityMotionPacket) {
            return 2;
        } else if (i <= 3 && packet instanceof ClientboundBlockChangedAckPacket) {
            return 3;
        } else if (i <= 4 && packet instanceof ClientboundExplodePacket) {
            return 4;
        } else if (i <= 5 && packet instanceof ClientboundContainerSetContentPacket) {
            return 5;
        } else if (i <= 6 && packet instanceof ClientboundContainerSetSlotPacket) {
            return 6;
        } else {
            return i <= 7 && packet instanceof ServerboundPongPacket ? 7 : 8;
        }
    }

    public static Runnable makeReturn68(ClientPacketDelayBuffer clientPacketDelayBuffer, int i) {
        return () -> { ClientPacketDelayBuffer.writeValue191(clientPacketDelayBuffer, i); };
    }

    public static Runnable makeReturn69(Minecraft mc, ClientPacketListener clientPacketListener, ClientboundExplodePacket clientboundExplodePacket) {
        return () -> { ClientPacketDelayBuffer.writeValue192(mc, clientPacketListener, clientboundExplodePacket); };
    }

    public static Predicate<ReceivedPacket> makeReturn70(ClientPacketDelayBuffer clientPacketDelayBuffer, Minecraft mc, long l, int i) {
        return (_p0) -> ClientPacketDelayBuffer.readValue277(clientPacketDelayBuffer, mc, l, i, (ReceivedPacket)_p0);
    }

    public static Consumer<Vec3> makeReturn71(LocalPlayer player) {
        return (_p0) -> { player.pushFromExplosion((Vec3)_p0); };
    }

    public static void writeValue191(ClientPacketDelayBuffer clientPacketDelayBuffer, int i) {
        clientPacketDelayBuffer.lmb_set_delay_0(i);
    }

    public static void writeValue192(Minecraft mc, ClientPacketListener clientPacketListener, ClientboundExplodePacket clientboundExplodePacket) {
        lmb_incoming_0(mc, clientPacketListener, clientboundExplodePacket);
    }

    public static boolean readValue277(ClientPacketDelayBuffer clientPacketDelayBuffer, Minecraft mc, long l, int i, ReceivedPacket receivedPacket) {
        return clientPacketDelayBuffer.lmb_apply_delay_0(mc, l, i, receivedPacket);
    }

    static {
        ClientPacketDelayBuffer obj = new ClientPacketDelayBuffer();
        INSTANCE = obj;
    }

}
