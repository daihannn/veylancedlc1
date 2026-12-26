package ru.veylance.client.util;

import io.netty.channel.ChannelFutureListener;
import java.util.ArrayDeque;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.mixin.LivingEntityAccessor2;

public final class NoSlowUseSession {
    private static final Object LOGGER;
    private static final long SESSION_TIMEOUT_NANOS;
    private static final int MAX_QUEUED_PONGS = 128;
    private static final int CONSUMABLE_END_TICKS = 4;
    private static final int USING_ITEM_FLAG = 1;
    private final ArrayDeque pendingPongs;
    private NoSlowUseSession.Phase phase;
    private Object player;
    private Object level;
    private Object connection;
    private Object useHand;
    private Object lastServerPingId;
    private Object restartPingId;
    private boolean issuingSessionAction;
    private boolean releaseAccepted;
    private boolean restartUseAccepted;
    private boolean movementBoundaryReached;
    private boolean movementPacketAcceptedThisTick;
    private boolean nonBoundaryPacketSinceMovement;
    private boolean drainingPongs;
    private long deadlineNanos;

    public NoSlowUseSession() {
        this.pendingPongs = new ArrayDeque();
        this.phase = NoSlowUseSession.Phase.IDLE;
    }

    public synchronized boolean startUse(Minecraft minecraft, int prepareMillis) {
        return startUseImpl(this, minecraft, prepareMillis);
    }

    public synchronized boolean bypassesSlowdown(Minecraft minecraft) {
        return bypassesSlowdownImpl(this, minecraft);
    }

    public synchronized void incoming(Minecraft minecraft, Packet packet) {
        incomingImpl(this, minecraft, packet);
    }

    public synchronized boolean outgoing(Minecraft minecraft, Packet packet) {
        return outgoingImpl(this, minecraft, packet);
    }

    public synchronized void accepted(Minecraft minecraft, Packet packet) {
        acceptedImpl(this, minecraft, packet);
    }

    public synchronized void beforePlayerTick(Minecraft minecraft) {
        beforePlayerTickImpl(this, minecraft);
    }

    public synchronized void afterMovement(Minecraft minecraft) {
        afterMovementImpl(this, minecraft);
    }

    public synchronized void reset(boolean flushQueuedPongs) {
        resetImpl(this, flushQueuedPongs);
    }

    private boolean lmb_beforePlayerTick_0(ServerboundPongPacket var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        int id = ((ServerboundPongPacket)obj2).getId();
        int restartPingId = (Integer)((NoSlowUseSession)obj).restartPingId;
        return id == restartPingId;
        }

    private static Predicate<ServerboundPongPacket> resolvePredicate106(NoSlowUseSession noSlowUseSession) {
        return makeReturn301(noSlowUseSession);
    }

    public static void acceptedImpl(Object instance, Object minecraft, Object packet) {
        NoSlowUseSession.Phase phase = ((NoSlowUseSession)instance).phase;
        NoSlowUseSession.Phase idle = NoSlowUseSession.Phase.IDLE;
        if (phase != idle && runStep105(instance, minecraft)) {
            boolean obj = packet instanceof ServerboundPongPacket;
            if (!obj) {
                boolean obj2 = packet instanceof ServerboundMovePlayerPacket;
                if (obj2) {
                    ((NoSlowUseSession)instance).nonBoundaryPacketSinceMovement = false;
                    ((NoSlowUseSession)instance).movementPacketAcceptedThisTick = true;
                    ((NoSlowUseSession)instance).movementBoundaryReached = true;
                } else {
                    boolean obj3 = packet instanceof ServerboundClientTickEndPacket;
                    if (obj3) {
                        if (!((NoSlowUseSession)instance).movementPacketAcceptedThisTick) {
                            ((NoSlowUseSession)instance).nonBoundaryPacketSinceMovement = false;
                            ((NoSlowUseSession)instance).movementBoundaryReached = true;
                        }

                        ((NoSlowUseSession)instance).movementPacketAcceptedThisTick = false;
                    } else {
                        ((NoSlowUseSession)instance).nonBoundaryPacketSinceMovement = true;
                    }
                }

                boolean obj4 = packet instanceof ServerboundUseItemPacket;
                if (obj4) {
                    ServerboundUseItemPacket obj5 = (ServerboundUseItemPacket)packet;
                    NoSlowUseSession.Phase phase2 = ((NoSlowUseSession)instance).phase;
                    NoSlowUseSession.Phase waitUse = NoSlowUseSession.Phase.WAIT_USE;
                    if (phase2 == waitUse) {
                        Object player = ((NoSlowUseSession)instance).player;
                        InteractionHand interactionHand = obj5.hand();
                        if (evalCheck63(((LocalPlayer)player).getItemInHand(interactionHand))) {
                            InteractionHand useHand = obj5.hand();
                            ((NoSlowUseSession)instance).useHand = useHand;
                            ((NoSlowUseSession)instance).movementBoundaryReached = false;
                            NoSlowUseSession.Phase waitRelease = NoSlowUseSession.Phase.WAIT_RELEASE;
                            execStep942(instance, waitRelease);
                            return;
                        }
                    }

                    NoSlowUseSession.Phase phase3 = ((NoSlowUseSession)instance).phase;
                    NoSlowUseSession.Phase restart = NoSlowUseSession.Phase.RESTART;
                    if (phase3 == restart && ((NoSlowUseSession)instance).issuingSessionAction) {
                        InteractionHand obj6 = obj5.hand();
                        Object useHand2 = ((NoSlowUseSession)instance).useHand;
                        if (obj6 == useHand2) {
                            ((NoSlowUseSession)instance).restartUseAccepted = true;
                        }
                    }
                } else {
                    NoSlowUseSession.Phase phase4 = ((NoSlowUseSession)instance).phase;
                    NoSlowUseSession.Phase waitMetadata = NoSlowUseSession.Phase.WAIT_METADATA;
                    if (phase4 == waitMetadata && ((NoSlowUseSession)instance).issuingSessionAction) {
                        boolean obj7 = packet instanceof ServerboundPlayerActionPacket;
                        if (obj7) {
                            Action action = ((ServerboundPlayerActionPacket)packet).getAction();
                            Action releaseUseItem = Action.RELEASE_USE_ITEM;
                            if (action == releaseUseItem) {
                                ((NoSlowUseSession)instance).releaseAccepted = true;
                            }
                        }
                    }
                }

                return;
            }
        }
    }

    public static void afterMovementImpl(Object instance, Object minecraft) {
        NoSlowUseSession.Phase phase = ((NoSlowUseSession)instance).phase;
        NoSlowUseSession.Phase drain = NoSlowUseSession.Phase.DRAIN;
        if (phase != drain) {
            NoSlowUseSession.Phase phase2 = ((NoSlowUseSession)instance).phase;
            NoSlowUseSession.Phase waitBoundary = NoSlowUseSession.Phase.WAIT_BOUNDARY;
            if (phase2 != waitBoundary) {
                return;
            }
        }

        if (!runStep105(instance, minecraft)) {
            resetImpl(instance, false);
        } else {
            boolean obj;
            if (((NoSlowUseSession)instance).movementBoundaryReached && !((NoSlowUseSession)instance).nonBoundaryPacketSinceMovement) {
                obj = true;
            } else {
                obj = false;
            }

            NoSlowUseSession.Phase phase3 = ((NoSlowUseSession)instance).phase;
            NoSlowUseSession.Phase drain2 = NoSlowUseSession.Phase.DRAIN;
            if (phase3 == drain2) {
                if (!obj) {
                    long obj2 = System.nanoTime();
                    long deadlineNanos = ((NoSlowUseSession)instance).deadlineNanos;
                    if (Long.compare(obj2 - deadlineNanos, 0L) < 0) {
                        return;
                    }
                }

                execStep769(instance, true);
            } else if (obj) {
                Object restartPingId = ((NoSlowUseSession)instance).restartPingId;
                execStep318(instance, restartPingId);
                long l = System.nanoTime();
                long sessionTimeoutNanos = SESSION_TIMEOUT_NANOS;
                long deadlineNanos2 = l + sessionTimeoutNanos;
                ((NoSlowUseSession)instance).deadlineNanos = deadlineNanos2;
                NoSlowUseSession.Phase active = NoSlowUseSession.Phase.ACTIVE;
                execStep942(instance, active);
            }
        }
    }

    public static void beforePlayerTickImpl(Object instance, Object minecraft) {
        NoSlowUseSession.Phase phase = ((NoSlowUseSession)instance).phase;
        NoSlowUseSession.Phase idle = NoSlowUseSession.Phase.IDLE;
        if (phase != idle) {
            if (!runStep105(instance, minecraft)) {
                resetImpl(instance, false);
            } else {
                ((NoSlowUseSession)instance).movementPacketAcceptedThisTick = false;
                NoSlowUseSession.Phase phase2 = ((NoSlowUseSession)instance).phase;
                NoSlowUseSession.Phase drain = NoSlowUseSession.Phase.DRAIN;
                if (phase2 != drain) {
                    if (((Minecraft)minecraft).gameMode != null
                        && ((Minecraft)minecraft).gui.screen() == null
                        && ((LocalPlayer)((NoSlowUseSession)instance).player).isAlive()
                        && !((LocalPlayer)((NoSlowUseSession)instance).player).isPassenger()
                        && ((Minecraft)minecraft).options.keyUse.isDown()) {
                        long obj = System.nanoTime();
                        long deadlineNanos = ((NoSlowUseSession)instance).deadlineNanos;
                        if (Long.compare(obj - deadlineNanos, 0L) >= 0) {
                            execStep199(instance, minecraft);
                            return;
                        }

                        NoSlowUseSession.Phase phase3 = ((NoSlowUseSession)instance).phase;
                        NoSlowUseSession.Phase waitRelease = NoSlowUseSession.Phase.WAIT_RELEASE;
                        if (phase3 == waitRelease && ((NoSlowUseSession)instance).movementBoundaryReached && evalCheck121(instance)) {
                            execStep501(instance);
                            return;
                        }

                        NoSlowUseSession.Phase phase4 = ((NoSlowUseSession)instance).phase;
                        NoSlowUseSession.Phase restart = NoSlowUseSession.Phase.RESTART;
                        if (phase4 == restart) {
                            Stream obj2 = ((NoSlowUseSession)instance).pendingPongs.stream();
                            Predicate pred = resolvePredicate106((NoSlowUseSession)instance);
                            if (obj2.anyMatch(pred)) {
                                execStep697(instance, minecraft);
                                return;
                            }
                        }

                        NoSlowUseSession.Phase phase5 = ((NoSlowUseSession)instance).phase;
                        NoSlowUseSession.Phase active = NoSlowUseSession.Phase.ACTIVE;
                        if (phase5 == active) {
                            if (evalCheck121(instance) && !evalCheck139(instance)) {
                                return;
                            }

                            resetImpl(instance, true);
                        }

                        return;
                    }

                    resetImpl(instance, true);
                }
            }
        }
    }

    public static boolean bypassesSlowdownImpl(Object instance, Object minecraft) {
        NoSlowUseSession.Phase phase = ((NoSlowUseSession)instance).phase;
        NoSlowUseSession.Phase waitMetadata = NoSlowUseSession.Phase.WAIT_METADATA;
        if (phase != waitMetadata) {
            NoSlowUseSession.Phase phase2 = ((NoSlowUseSession)instance).phase;
            NoSlowUseSession.Phase restart = NoSlowUseSession.Phase.RESTART;
            if (phase2 != restart) {
                NoSlowUseSession.Phase phase3 = ((NoSlowUseSession)instance).phase;
                NoSlowUseSession.Phase active = NoSlowUseSession.Phase.ACTIVE;
                if (phase3 != active) {
                    return false;
                }
            }
        }

        return runStep105(instance, minecraft) && evalCheck121(instance);
    }

    public static void incomingImpl(Object instance, Object minecraft, Object packet) {
        NoSlowUseSession.Phase phase = ((NoSlowUseSession)instance).phase;
        NoSlowUseSession.Phase idle = NoSlowUseSession.Phase.IDLE;
        if (phase != idle) {
            NoSlowUseSession.Phase phase2 = ((NoSlowUseSession)instance).phase;
            NoSlowUseSession.Phase drain = NoSlowUseSession.Phase.DRAIN;
            if (phase2 != drain) {
                if (!runStep105(instance, minecraft)) {
                    resetImpl(instance, false);
                    return;
                }

                boolean obj = packet instanceof ClientboundPlayerPositionPacket;
                if (!obj) {
                    boolean obj2 = packet instanceof ClientboundRespawnPacket;
                    label55:
                    if (!obj2) {
                        boolean obj3 = packet instanceof ClientboundDamageEventPacket;
                        if (obj3) {
                            int obj4 = ((ClientboundDamageEventPacket)packet).entityId();
                            int id = ((LocalPlayer)((NoSlowUseSession)instance).player).getId();
                            if (obj4 == id) {
                                break label55;
                            }
                        }

                        NoSlowUseSession.Phase phase3 = ((NoSlowUseSession)instance).phase;
                        NoSlowUseSession.Phase waitMetadata = NoSlowUseSession.Phase.WAIT_METADATA;
                        if (phase3 != waitMetadata) {
                            return;
                        }

                        boolean obj5 = packet instanceof ClientboundPingPacket;
                        if (obj5) {
                            ClientboundPingPacket obj6 = (ClientboundPingPacket)packet;
                            if (evalCheck137(obj6.getId())) {
                                Integer lastServerPingId = obj6.getId();
                                ((NoSlowUseSession)instance).lastServerPingId = lastServerPingId;
                                return;
                            }
                        }

                        boolean obj7 = packet instanceof ClientboundSetEntityDataPacket;
                        if (obj7) {
                            ClientboundSetEntityDataPacket obj8 = (ClientboundSetEntityDataPacket)packet;
                            int i = obj8.id();
                            int id2 = ((LocalPlayer)((NoSlowUseSession)instance).player).getId();
                            if (i == id2 && ((NoSlowUseSession)instance).lastServerPingId != null) {
                                int obj9 = LivingEntityAccessor2.veylance$livingFlags().id();

                                for (Object obj10 : obj8.packedItems()) {
                                    DataValue obj11 = (DataValue)obj10;
                                    if (obj11.id() == obj9) {
                                        Object obj12 = obj11.value();
                                        boolean flag = obj12 instanceof Byte;
                                        if (flag && ((Byte)obj12 & 1) == 0) {
                                            Object restartPingId = ((NoSlowUseSession)instance).lastServerPingId;
                                            ((NoSlowUseSession)instance).restartPingId = restartPingId;
                                            NoSlowUseSession.Phase restart = NoSlowUseSession.Phase.RESTART;
                                            execStep942(instance, restart);
                                            break;
                                        }
                                    }
                                }
                            }
                        }

                        return;
                    }
                }

                resetImpl(instance, true);
                return;
            }
        }
    }

    public static boolean outgoingImpl(Object instance, Object minecraft, Object packet) {
        NoSlowUseSession.Phase phase = ((NoSlowUseSession)instance).phase;
        NoSlowUseSession.Phase idle = NoSlowUseSession.Phase.IDLE;
        if (phase == idle || ((NoSlowUseSession)instance).drainingPongs) {
            return false;
        }

        if (!runStep105(instance, minecraft)) {
            resetImpl(instance, false);
            return false;
        }

        boolean obj = packet instanceof ServerboundPongPacket;
        if (obj) {
            ServerboundPongPacket obj2 = (ServerboundPongPacket)packet;
            if (evalCheck137(obj2.getId())) {
                if (((NoSlowUseSession)instance).pendingPongs.size() >= 128) {
                    execStep769(instance, true);
                    return false;
                }

                ((NoSlowUseSession)instance).pendingPongs.addLast(obj2);
                return true;
            }
        }

        NoSlowUseSession.Phase phase2 = ((NoSlowUseSession)instance).phase;
        NoSlowUseSession.Phase drain = NoSlowUseSession.Phase.DRAIN;
        if (phase2 != drain && !((NoSlowUseSession)instance).issuingSessionAction) {
            label39: {
                boolean obj3 = packet instanceof ServerboundUseItemPacket;
                if (obj3) {
                    NoSlowUseSession.Phase phase3 = ((NoSlowUseSession)instance).phase;
                    NoSlowUseSession.Phase waitUse = NoSlowUseSession.Phase.WAIT_USE;
                    if (phase3 != waitUse) {
                        break label39;
                    }
                }

                boolean obj4 = packet instanceof ServerboundSetCarriedItemPacket;
                if (!obj4) {
                    boolean obj5 = packet instanceof ServerboundPlayerActionPacket;
                    if (!obj5) {
                        return false;
                    }

                    ServerboundPlayerActionPacket obj6 = (ServerboundPlayerActionPacket)packet;
                    Action action = obj6.getAction();
                    Action releaseUseItem = Action.RELEASE_USE_ITEM;
                    if (action != releaseUseItem) {
                        Action action2 = obj6.getAction();
                        Action swapItemWithOffhand = Action.SWAP_ITEM_WITH_OFFHAND;
                        if (action2 != swapItemWithOffhand) {
                            return false;
                        }
                    }
                }
            }

            resetImpl(instance, true);
        }

        return false;
    }

    public static void resetImpl(Object instance, boolean flushQueuedPongs) {
        boolean obj;
        boolean flag;
        label26: {
            if (flushQueuedPongs && ((NoSlowUseSession)instance).connection != null) {
                Minecraft minecraft = Minecraft.getInstance();
                if (runStep105(instance, minecraft)) {
                    obj = true;
                    flag = true;
                    break label26;
                }
            }

            obj = false;
            flag = false;
        }

        if (flag && !((NoSlowUseSession)instance).pendingPongs.isEmpty() && ((NoSlowUseSession)instance).nonBoundaryPacketSinceMovement) {
            NoSlowUseSession.Phase phase = ((NoSlowUseSession)instance).phase;
            NoSlowUseSession.Phase drain = NoSlowUseSession.Phase.DRAIN;
            if (phase != drain) {
                long obj2 = System.nanoTime();
                long sessionTimeoutNanos = SESSION_TIMEOUT_NANOS;
                long deadlineNanos = obj2 + sessionTimeoutNanos;
                ((NoSlowUseSession)instance).deadlineNanos = deadlineNanos;
                NoSlowUseSession.Phase drain2 = NoSlowUseSession.Phase.DRAIN;
                execStep942(instance, drain2);
            }
        } else {
            execStep769(instance, obj);
        }
    }

    public static boolean startUseImpl(Object instance, Object minecraft, int prepareMillis) {
        if (((NoSlowUseSession)instance).issuingSessionAction) {
            return false;
        }

        NoSlowUseSession.Phase phase = ((NoSlowUseSession)instance).phase;
        NoSlowUseSession.Phase idle = NoSlowUseSession.Phase.IDLE;
        if (phase != idle && !runStep105(instance, minecraft)) {
            resetImpl(instance, false);
        }

        NoSlowUseSession.Phase phase2 = ((NoSlowUseSession)instance).phase;
        NoSlowUseSession.Phase idle2 = NoSlowUseSession.Phase.IDLE;
        if (phase2 != idle2) {
            return true;
        }

        LocalPlayer player = ((Minecraft)minecraft).player;
        if (player != null
            && ((Minecraft)minecraft).level != null
            && ((Minecraft)minecraft).getConnection() != null
            && ((Minecraft)minecraft).gameMode != null
            && ((Minecraft)minecraft).gui.screen() == null
            && !((Minecraft)minecraft).gameMode.isDestroying()
            && !player.isHandsBusy()
            && player.isAlive()
            && !player.isSpectator()
            && !player.isPassenger()
            && !player.isUsingItem()) {
            ItemStack mainHandItem = player.getMainHandItem();
            if (!evalCheck85(player, mainHandItem)) {
                if (!evalCheck63(player.getMainHandItem()) && !evalCheck63(player.getOffhandItem())) {
                    return false;
                }

                ((NoSlowUseSession)instance).player = player;
                ClientLevel level = ((Minecraft)minecraft).level;
                ((NoSlowUseSession)instance).level = level;
                ClientPacketListener connection = ((Minecraft)minecraft).getConnection();
                ((NoSlowUseSession)instance).connection = connection;
                long l = System.nanoTime();
                TimeUnit milliseconds = TimeUnit.MILLISECONDS;
                long l2 = prepareMillis;
                long l3 = milliseconds.toNanos(l2);
                long deadlineNanos = l + l3;
                ((NoSlowUseSession)instance).deadlineNanos = deadlineNanos;
                NoSlowUseSession.Phase waitUse = NoSlowUseSession.Phase.WAIT_USE;
                execStep942(instance, waitUse);
                return false;
            }
        }

        return false;
    }

    public static boolean evalCheck63(Object obj) {
        if (((ItemStack)obj).isEmpty()) {
            return false;
        }

        int[] caseByUseAnimation = NoSlowUseAnimationSwitch.CASE_BY_USE_ANIMATION;
        int i = ((ItemStack)obj).getUseAnimation().ordinal();
        int i2 = caseByUseAnimation[i];

        return switch (i2) {
            case 1, 2, 3 -> true;
            default -> false;
        };
    }

    public static boolean evalCheck85(Object obj, Object obj2) {
        boolean obj3 = ((ItemStack)obj2).getItem() instanceof CrossbowItem;
        if (!obj3) {
            return false;
        } else {
            return CrossbowItem.isCharged((ItemStack)obj2) ? true : !((LocalPlayer)obj).getProjectile((ItemStack)obj2).isEmpty();
        }
    }

    public static void execStep199(Object obj, Object obj2) {
        boolean obj3;
        label25: {
            boolean releaseAccepted = ((NoSlowUseSession)obj).releaseAccepted;
            label24:
            if (releaseAccepted) {
                NoSlowUseSession.Phase phase = ((NoSlowUseSession)obj).phase;
                NoSlowUseSession.Phase waitMetadata = NoSlowUseSession.Phase.WAIT_METADATA;
                if (phase != waitMetadata) {
                    NoSlowUseSession.Phase phase2 = ((NoSlowUseSession)obj).phase;
                    NoSlowUseSession.Phase restart = NoSlowUseSession.Phase.RESTART;
                    if (phase2 != restart) {
                        break label24;
                    }
                }

                if (evalCheck121(obj)) {
                    Object player = ((NoSlowUseSession)obj).player;
                    Object useHand = ((NoSlowUseSession)obj).useHand;
                    if (evalCheck63(((LocalPlayer)player).getItemInHand((InteractionHand)useHand))) {
                        obj3 = true;
                        break label25;
                    }
                }
            }

            obj3 = false;
        }

        Object player2 = ((NoSlowUseSession)obj).player;
        Object useHand2 = ((NoSlowUseSession)obj).useHand;
        resetImpl(obj, true);
        if (obj3) {
            ((LocalPlayer)player2).stopUsingItem();
            ((Minecraft)obj2).gameMode.useItem((Player)player2, (InteractionHand)useHand2);
        }
    }

    public static boolean evalCheck121(Object obj) {
        if (!((LocalPlayer)((NoSlowUseSession)obj).player).isUsingItem()) {
            return false;
        }

        InteractionHand usedItemHand = ((LocalPlayer)((NoSlowUseSession)obj).player).getUsedItemHand();
        Object useHand = ((NoSlowUseSession)obj).useHand;
        return usedItemHand == useHand;
    }

    public static boolean runStep105(Object obj, Object obj2) {
        if (((NoSlowUseSession)obj).player == null) {
            return false;
        }

        Object player = ((NoSlowUseSession)obj).player;
        LocalPlayer player2 = ((Minecraft)obj2).player;
        if (player != player2) {
            return false;
        }

        Object level = ((NoSlowUseSession)obj).level;
        ClientLevel level2 = ((Minecraft)obj2).level;
        if (level != level2) {
            return false;
        }

        Object connection = ((NoSlowUseSession)obj).connection;
        ClientPacketListener connection2 = ((Minecraft)obj2).getConnection();
        return connection != connection2 ? false : ((ClientPacketListener)((NoSlowUseSession)obj).connection).getConnection().isConnected();
    }

    public static boolean evalCheck137(int i) {
        return i >= -32767 && i <= 0;
    }

    public static boolean evalCheck139(Object obj) {
        ItemUseAnimation useAnimation = ((LocalPlayer)((NoSlowUseSession)obj).player).getUseItem().getUseAnimation();
        ItemUseAnimation eat = ItemUseAnimation.EAT;
        if (useAnimation != eat) {
            ItemUseAnimation drink = ItemUseAnimation.DRINK;
            if (useAnimation != drink) {
                return false;
            }
        }

        return ((LocalPlayer)((NoSlowUseSession)obj).player).getUseItemRemainingTicks() <= 4 & true;
    }

    public static void execStep318(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        ((NoSlowUseSession)obj).drainingPongs = true;

        try {
            while (
                !((NoSlowUseSession)obj3).pendingPongs.isEmpty()
                    && ((ClientPacketListener)((NoSlowUseSession)obj3).connection).getConnection().isConnected()
            ) {
                Object obj5 = ((NoSlowUseSession)obj3).pendingPongs.removeFirst();
                ServerboundPongPacket serverboundPongPacket = (ServerboundPongPacket)obj5;
                ((ClientPacketListener)((NoSlowUseSession)obj3).connection).getConnection().send(serverboundPongPacket, (ChannelFutureListener)null);
                if (obj4 != null) {
                    int id = serverboundPongPacket.getId();
                    int i = (Integer)obj4;
                    if (id == i) {
                        break;
                    }
                }
            }
        } catch (Throwable failure) {
            ((NoSlowUseSession)obj3).drainingPongs = false;
            throw Exceptions.rethrow(failure);
        }

        ((NoSlowUseSession)obj3).drainingPongs = false;


    }

    public static void execStep501(Object obj) {
        Object obj2 = obj;
        NoSlowUseSession.Phase waitMetadata = NoSlowUseSession.Phase.WAIT_METADATA;
        execStep942(obj, waitMetadata);
        ((NoSlowUseSession)obj).issuingSessionAction = true;

        try {
            Object connection = ((NoSlowUseSession)obj2).connection;
            Action releaseUseItem = Action.RELEASE_USE_ITEM;
            BlockPos zero = BlockPos.ZERO;
            Direction down = Direction.DOWN;
            ServerboundPlayerActionPacket serverboundPlayerActionPacket = new ServerboundPlayerActionPacket(releaseUseItem, zero, down);
            ((ClientPacketListener)connection).send(serverboundPlayerActionPacket);
        } catch (Throwable failure) {
            ((NoSlowUseSession)obj).issuingSessionAction = false;
            throw Exceptions.rethrow(failure);
        }

        ((NoSlowUseSession)obj).issuingSessionAction = false;
        if (!((NoSlowUseSession)obj).releaseAccepted) {
            resetImpl(obj, true);
        }


    }

    public static void execStep697(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        ((LocalPlayer)((NoSlowUseSession)obj).player).stopUsingItem();
        ((NoSlowUseSession)obj).issuingSessionAction = true;

        try {
            MultiPlayerGameMode gameMode = ((Minecraft)obj4).gameMode;
            Object player = ((NoSlowUseSession)obj3).player;
            Object useHand = ((NoSlowUseSession)obj3).useHand;
            gameMode.useItem((Player)player, (InteractionHand)useHand);
        } catch (Throwable failure) {
            ((NoSlowUseSession)obj).issuingSessionAction = false;
            throw Exceptions.rethrow(failure);
        }

        ((NoSlowUseSession)obj).issuingSessionAction = false;
        if (((NoSlowUseSession)obj).restartUseAccepted && evalCheck121(obj)) {
            ((NoSlowUseSession)obj).movementBoundaryReached = false;
            NoSlowUseSession.Phase waitBoundary = NoSlowUseSession.Phase.WAIT_BOUNDARY;
            execStep942(obj, waitBoundary);
        } else {
            resetImpl(obj, true);
        }


    }

    public static void execStep769(Object obj, boolean flag) {
        boolean obj2 = flag;
        NoSlowUseSession.Phase idle = NoSlowUseSession.Phase.IDLE;
        execStep942(obj, idle);
        if (obj2) {
            execStep318(obj, null);
        }

        ((NoSlowUseSession)obj).pendingPongs.clear();
        ((NoSlowUseSession)obj).player = null;
        ((NoSlowUseSession)obj).level = null;
        ((NoSlowUseSession)obj).connection = null;
        ((NoSlowUseSession)obj).useHand = null;
        ((NoSlowUseSession)obj).restartPingId = null;
        ((NoSlowUseSession)obj).lastServerPingId = null;
        ((NoSlowUseSession)obj).nonBoundaryPacketSinceMovement = false;
        ((NoSlowUseSession)obj).movementPacketAcceptedThisTick = false;
        ((NoSlowUseSession)obj).movementBoundaryReached = false;
        ((NoSlowUseSession)obj).restartUseAccepted = false;
        ((NoSlowUseSession)obj).releaseAccepted = false;
        ((NoSlowUseSession)obj).issuingSessionAction = false;
    }

    public static void execStep942(Object obj, Object obj2) {
        if (((NoSlowUseSession)obj).phase != obj2) {
            Object logger = LOGGER;
            Object[] args = new Object[3];
            NoSlowUseSession.Phase phase = ((NoSlowUseSession)obj).phase;
            args[0] = phase;
            args[1] = obj2;
            Integer i = ((NoSlowUseSession)obj).pendingPongs.size();
            args[2] = i;
            ((Logger)logger).debug("FunTime {} -> {} ({} queued)", args);
        }

        ((NoSlowUseSession)obj).phase = (NoSlowUseSession.Phase)obj2;
    }

    public static Predicate<ServerboundPongPacket> makeReturn301(NoSlowUseSession noSlowUseSession) {
        return (_p0) -> NoSlowUseSession.readValue564(noSlowUseSession, (ServerboundPongPacket)_p0);
    }

    public static boolean readValue564(NoSlowUseSession noSlowUseSession, ServerboundPongPacket serverboundPongPacket) {
        return noSlowUseSession.lmb_beforePlayerTick_0(serverboundPongPacket);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/noslow");
        LOGGER = logger;
        long sessionTimeoutNanos = TimeUnit.MILLISECONDS.toNanos(2500L);
        SESSION_TIMEOUT_NANOS = sessionTimeoutNanos;
    }

    public enum Phase {
        IDLE,
        WAIT_USE,
        WAIT_RELEASE,
        WAIT_METADATA,
        RESTART,
        WAIT_BOUNDARY,
        ACTIVE,
        DRAIN;

        public static Object resolveObject408(Object obj) {
            Enum obj2 = Enum.valueOf(NoSlowUseSession.Phase.class, (String)obj);
            return (NoSlowUseSession.Phase)obj2;
        }

        public static Object resolveObject709() {
            return (NoSlowUseSession.Phase[])values().clone();
        }

        public static Object resolveObject129() {
            NoSlowUseSession.Phase[] obj = new NoSlowUseSession.Phase[8];
            NoSlowUseSession.Phase idle = IDLE;
            obj[0] = idle;
            NoSlowUseSession.Phase waitUse = WAIT_USE;
            obj[1] = waitUse;
            NoSlowUseSession.Phase waitRelease = WAIT_RELEASE;
            obj[2] = waitRelease;
            NoSlowUseSession.Phase waitMetadata = WAIT_METADATA;
            obj[3] = waitMetadata;
            NoSlowUseSession.Phase restart = RESTART;
            obj[4] = restart;
            NoSlowUseSession.Phase waitBoundary = WAIT_BOUNDARY;
            obj[5] = waitBoundary;
            NoSlowUseSession.Phase active = ACTIVE;
            obj[6] = active;
            NoSlowUseSession.Phase drain = DRAIN;
            obj[7] = drain;
            return obj;
        }
    }

}
