package ru.veylance.client.api;
import ru.veylance.client.account.AccountManager;
import ru.veylance.client.gui.AccountSwitchOverlay;
import ru.veylance.client.util.BackgroundModule;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.util.UiComponent4;
import ru.veylance.client.gui.DisconnectedScreen;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ParkedGameProtocolContext;
import ru.veylance.client.account.ProxyChannelHandler;
import ru.veylance.client.account.ProxyConnectivityTest;
import ru.veylance.client.account.ProxyManager;
import ru.veylance.client.module.combat.killaura.RotationController;
import ru.veylance.client.util.SessionGameProtocolContext;
import ru.veylance.client.module.Setting;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.lang.reflect.Array;
import java.net.InetSocketAddress;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.time.Instant;
import java.time.LocalTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.resolver.ResolvedServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerNameResolver;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.SectionPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.RegistryAccess.Frozen;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.PacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.LastSeenMessages.Update;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ClientboundTransferPacket;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.configuration.ClientConfigurationPacketListener;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.login.ClientLoginPacketListener;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.server.network.EventLoopGroupHolder;
import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.slf4j.Logger;
import ru.veylance.mixin.BossHealthOverlayAccessor;
import ru.veylance.mixin.ClientPacketListenerAccessor;
import ru.veylance.mixin.ConnectionAccessor;
import ru.veylance.mixin.GuiAccessor;
import ru.veylance.mixin.PlayerTabOverlayAccessor;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.ChatComponent.State;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.ChatType.Bound;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.SimpleUnboundProtocol;
import net.minecraft.network.protocol.UnboundProtocol;
import net.minecraft.network.protocol.common.ClientboundClearDialogPacket;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPopPacket;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ClientboundShowDialogPacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket.Action;
import net.minecraft.network.protocol.configuration.ClientboundCodeOfConductPacket;
import net.minecraft.network.protocol.configuration.ClientboundFinishConfigurationPacket;
import net.minecraft.network.protocol.configuration.ClientboundSelectKnownPacks;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.configuration.ServerboundAcceptCodeOfConductPacket;
import net.minecraft.network.protocol.configuration.ServerboundFinishConfigurationPacket;
import net.minecraft.network.protocol.configuration.ServerboundSelectKnownPacks;
import net.minecraft.network.protocol.cookie.ClientboundCookieRequestPacket;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundDeleteChatPacket;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundMountScreenOpenPacket;
import net.minecraft.network.protocol.game.ClientboundOpenBookPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundRecipeBookAddPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheRadiusPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStartConfigurationPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundConfigurationAcknowledgedPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerLinks;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import ru.veylance.mixin.ClientCommonPacketListenerImplAccessor;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import net.minecraft.network.protocol.login.ClientboundHelloPacket;
import net.minecraft.network.protocol.login.ClientboundLoginCompressionPacket;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.network.protocol.login.ClientboundLoginFinishedPacket;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.network.protocol.login.ServerboundLoginAcknowledgedPacket;
import net.minecraft.network.protocol.login.custom.CustomQueryAnswerPayload;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.world.entity.PositionMoveRotation;


public final class BackgroundClientManager$Session implements InvocationHandler {
    public final BackgroundClientManager this$0;
    private final BackgroundClientManager.Bot bot19;
    private final Connection connection22;
    private final Frozen frozen2;
    private ConnectionProtocol connectionProtocol1;

    public BackgroundClientManager$Session(BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot, Connection connection, Frozen frozen) {
        Objects.requireNonNull(backgroundClientManager);
        this.this$0 = backgroundClientManager;
        super();
        this.connectionProtocol1 = ConnectionProtocol.LOGIN;
        this.bot19 = bot;
        this.connection22 = connection;
        this.frozen2 = frozen;
    }

    public Object listener(Class clazz, ConnectionProtocol connectionProtocol) {
        return listenerImpl(this, clazz, connectionProtocol);
    }

    @Override
    public Object invoke(Object obj, Method method, Object[] args) throws Throwable {
        return runStep232(this, obj, method, args);

    }

    private static int calcNum263(Packet packet, int i) {
        return runStep389(packet, i);
    }

    public static Object runStep232(Object obj, Object obj2, Object obj3, Object obj4) throws Throwable {
        Object obj5 = obj;
        String name = ((Method)obj3).getName();
        byte b = -1;
        int i = name.hashCode();
        switch (i) {
            case -1776922004:
                if (name.equals("toString")) {
                    b = 7;
                }
                break;
            case -1437254340:
                if (name.equals("isAcceptingMessages")) {
                    b = 2;
                }
                break;
            case -1295482945:
                if (name.equals("equals")) {
                    b = 6;
                }
                break;
            case -989163880:
                if (name.equals("protocol")) {
                    b = 1;
                }
                break;
            case -423970853:
                if (name.equals("onDisconnect")) {
                    b = 8;
                }
                break;
            case -28663348:
                if (name.equals("shouldHandleMessage")) {
                    b = 3;
                }
                break;
            case 3146030:
                if (name.equals("flow")) {
                    b = 0;
                }
                break;
            case 147696667:
                if (name.equals("hashCode")) {
                    b = 5;
                }
                break;
            case 986624769:
                if (name.equals("onPacketError")) {
                    b = 4;
                }
        }

        switch (b) {
            case 0:
                return PacketFlow.CLIENTBOUND;
            case 1:
                return ((BackgroundClientManager$Session)obj).connectionProtocol1;
            case 2:
                return ((BackgroundClientManager$Session)obj).connection22.isConnected();
            case 3:
                return Boolean.TRUE;
            case 4:
                return null;
            case 5:
                return System.identityHashCode(obj2);
            case 6:
                Object obj6 = ((Object[])obj4)[0];
                boolean flag = obj2 == obj6;
                return flag;
            case 7:
                String obj7 = ((BackgroundClientManager$Session)obj).bot19.label1;
                return ("NxBot[" + obj7 + "]");
            case 8:
                DisconnectionDetails obj8 = (DisconnectionDetails)((Object[])obj4)[0];
                BackgroundClientManager.State state = ((BackgroundClientManager$Session)obj).bot19.state11;
                BackgroundClientManager.State kicked = BackgroundClientManager.State.KICKED;
                if (state != kicked) {
                    BackgroundClientManager.State obj9 = ((BackgroundClientManager$Session)obj).bot19.state11;
                    BackgroundClientManager.State offline = BackgroundClientManager.State.OFFLINE;
                    if (obj9 != offline) {
                        BackgroundClientManager.State obj10 = ((BackgroundClientManager$Session)obj).bot19.state11;
                        BackgroundClientManager.State controlled = BackgroundClientManager.State.CONTROLLED;
                        if (obj10 != controlled) {
                            if (((BackgroundClientManager$Session)obj).bot19.enabled3) {
                                BackgroundClientManager obj11 = ((BackgroundClientManager$Session)obj).this$0;
                                BackgroundClientManager.Bot bot = ((BackgroundClientManager$Session)obj).bot19;
                                String string = obj8.reason().getString();
                                BackgroundClientManager.Bot.execStep943(obj11, bot, string);
                            } else {
                                BackgroundClientManager.Bot obj12 = ((BackgroundClientManager$Session)obj).bot19;
                                BackgroundClientManager.State offline2 = BackgroundClientManager.State.OFFLINE;
                                obj12.state11 = offline2;
                            }
                        }
                    }
                }

                return null;
            default:
                if (obj4 != null && Array.getLength(obj4) == 1) {
                    Object obj13 = ((Object[])obj4)[0];
                    boolean flag2 = obj13 instanceof Packet;
                    if (flag2) {
                        Packet obj14 = (Packet)obj13;

                        try {
                            execStep239(obj5, obj14);
                        } catch (Throwable failure) {
                            Object obj15 = BackgroundClientManager.readValue958();
                            Object[] args = new Object[3];
                            String str = ((BackgroundClientManager$Session)obj).bot19.label1;
                            args[0] = str;
                            args[1] = obj14;
                            args[2] = failure;
                            ((Logger)obj15).debug("Bot {} packet {} failed", args);
                        }

                        return null;
                    }
                }

                if (((Method)obj3).isDefault()) {
                    return InvocationHandler.invokeDefault(obj2, (Method)obj3, (Object[])obj4);
                } else {
                    Class returnType = ((Method)obj3).getReturnType();
                    Class clazz = boolean.class;
                    if (returnType == clazz) {
                        return false;
                    } else {
                        if (returnType.isPrimitive()) {
                            Class obj16 = void.class;
                            if (returnType != obj16) {
                                return 0;
                            }
                        }

                        return null;
                    }
                }
        }

    }

    public static Object listenerImpl(Object instance, Object obj, Object obj2) {
        ((BackgroundClientManager$Session)instance).connectionProtocol1 = (ConnectionProtocol)obj2;
        ClassLoader classLoader = BackgroundClientManager.class.getClassLoader();
        Class[] clazzArr = new Class[1];
        clazzArr[0] = (Class)(obj);
        return Proxy.newProxyInstance(classLoader, clazzArr, (InvocationHandler)instance);
    }

    public static void execStep239(Object obj, Object obj2) {
        Object obj3 = obj;
        Objects.requireNonNull(obj2);
        int i = calcNum263((Packet)obj2, 0);
        switch (i) {
            case 0:
                ClientboundHelloPacket obj4 = (ClientboundHelloPacket)obj2;
                Connection connection = ((BackgroundClientManager$Session)obj).connection22;
                MutableComponent component = Component.literal("Сервер в онлайн-режиме — нужен лицензионный аккаунт");
                connection.disconnect(component);
                break;
            case 1:
                ClientboundLoginCompressionPacket obj5 = (ClientboundLoginCompressionPacket)obj2;
                if (!((BackgroundClientManager$Session)obj).connection22.isMemoryConnection()) {
                    Connection obj6 = ((BackgroundClientManager$Session)obj).connection22;
                    int compressionThreshold = obj5.getCompressionThreshold();
                    obj6.setupCompression(compressionThreshold, false);
                }
                break;
            case 2:
                ClientboundLoginDisconnectPacket obj7 = (ClientboundLoginDisconnectPacket)obj2;
                BackgroundClientManager backgroundClientManager = ((BackgroundClientManager$Session)obj).this$0;
                BackgroundClientManager.Bot bot = ((BackgroundClientManager$Session)obj).bot19;
                String string = obj7.reason().getString();
                BackgroundClientManager.Bot.execStep943(backgroundClientManager, bot, string);
                break;
            case 3:
                ClientboundCustomQueryPacket obj8 = (ClientboundCustomQueryPacket)obj2;
                Connection connection2 = ((BackgroundClientManager$Session)obj).connection22;
                int i2 = obj8.transactionId();
                ServerboundCustomQueryAnswerPacket serverboundCustomQueryAnswerPacket = new ServerboundCustomQueryAnswerPacket(
                    i2, (CustomQueryAnswerPayload)null
                );
                connection2.send(serverboundCustomQueryAnswerPacket);
                break;
            case 4:
                ClientboundLoginFinishedPacket obj9 = (ClientboundLoginFinishedPacket)obj2;
                Connection connection3 = ((BackgroundClientManager$Session)obj).connection22;
                ProtocolInfo clientbound = ConfigurationProtocols.CLIENTBOUND;
                Class<ClientConfigurationPacketListener> clazz = ClientConfigurationPacketListener.class;
                ConnectionProtocol configuration = ConnectionProtocol.CONFIGURATION;
                ClientConfigurationPacketListener listenerResult = (ClientConfigurationPacketListener)listenerImpl(obj, clazz, configuration);
                connection3.setupInboundProtocol(clientbound, listenerResult);
                Connection connection4 = ((BackgroundClientManager$Session)obj).connection22;
                ServerboundLoginAcknowledgedPacket instance = ServerboundLoginAcknowledgedPacket.INSTANCE;
                connection4.send(instance);
                Connection connection5 = ((BackgroundClientManager$Session)obj).connection22;
                ProtocolInfo serverbound = ConfigurationProtocols.SERVERBOUND;
                connection5.setupOutboundProtocol(serverbound);
                Connection connection6 = ((BackgroundClientManager$Session)obj).connection22;
                ClientInformation clientInformation = ClientInformation.createDefault();
                ServerboundClientInformationPacket serverboundClientInformationPacket = new ServerboundClientInformationPacket(clientInformation);
                connection6.send(serverboundClientInformationPacket);
                break;
            case 5:
                ClientboundSelectKnownPacks obj10 = (ClientboundSelectKnownPacks)obj2;
                Connection connection7 = ((BackgroundClientManager$Session)obj).connection22;
                List list = obj10.knownPacks();
                ServerboundSelectKnownPacks serverboundSelectKnownPacks = new ServerboundSelectKnownPacks(list);
                connection7.send(serverboundSelectKnownPacks);
                break;
            case 6:
                ClientboundCodeOfConductPacket obj11 = (ClientboundCodeOfConductPacket)obj2;
                Connection connection8 = ((BackgroundClientManager$Session)obj).connection22;
                ServerboundAcceptCodeOfConductPacket instance2 = ServerboundAcceptCodeOfConductPacket.INSTANCE;
                connection8.send(instance2);
                break;
            case 7:
                ClientboundFinishConfigurationPacket obj12 = (ClientboundFinishConfigurationPacket)obj2;
                Connection connection9 = ((BackgroundClientManager$Session)obj).connection22;
                SimpleUnboundProtocol clientboundTemplate = GameProtocols.CLIENTBOUND_TEMPLATE;
                Function func = RegistryFriendlyByteBuf.decorator(((BackgroundClientManager$Session)obj).frozen2);
                ProtocolInfo protocolInfo = clientboundTemplate.bind(func);
                Class<ClientGamePacketListener> clazz2 = ClientGamePacketListener.class;
                ConnectionProtocol play = ConnectionProtocol.PLAY;
                ClientGamePacketListener listenerResult2 = (ClientGamePacketListener)listenerImpl(obj, clazz2, play);
                connection9.setupInboundProtocol(protocolInfo, listenerResult2);
                Connection connection10 = ((BackgroundClientManager$Session)obj).connection22;
                ServerboundFinishConfigurationPacket instance3 = ServerboundFinishConfigurationPacket.INSTANCE;
                connection10.send(instance3);
                Connection connection11 = ((BackgroundClientManager$Session)obj).connection22;
                UnboundProtocol serverboundTemplate = GameProtocols.SERVERBOUND_TEMPLATE;
                Function func2 = RegistryFriendlyByteBuf.decorator(((BackgroundClientManager$Session)obj).frozen2);
                SessionGameProtocolContext sessionGameProtocolContext = new SessionGameProtocolContext((BackgroundClientManager$Session)obj);
                ProtocolInfo protocolInfo2 = serverboundTemplate.bind(func2, sessionGameProtocolContext);
                connection11.setupOutboundProtocol(protocolInfo2);
                break;
            case 8:
                ClientboundKeepAlivePacket obj13 = (ClientboundKeepAlivePacket)obj2;
                Connection connection12 = ((BackgroundClientManager$Session)obj).connection22;
                long id = obj13.getId();
                ServerboundKeepAlivePacket serverboundKeepAlivePacket = new ServerboundKeepAlivePacket(id);
                connection12.send(serverboundKeepAlivePacket);
                long l = System.currentTimeMillis();
                long id2 = obj13.getId();
                long l2 = l - id2;
                if (Long.compare(l2, 0L) >= 0 && Long.compare(l2, 60000L) < 0) {
                    BackgroundClientManager.Bot obj14 = ((BackgroundClientManager$Session)obj).bot19;
                    obj14.stamp3 = l2;
                }
                break;
            case 9:
                ClientboundPingPacket obj15 = (ClientboundPingPacket)obj2;
                Connection connection13 = ((BackgroundClientManager$Session)obj).connection22;
                int id3 = obj15.getId();
                ServerboundPongPacket serverboundPongPacket = new ServerboundPongPacket(id3);
                connection13.send(serverboundPongPacket);
                break;
            case 10:
                ClientboundDisconnectPacket obj16 = (ClientboundDisconnectPacket)obj2;
                BackgroundClientManager backgroundClientManager2 = ((BackgroundClientManager$Session)obj).this$0;
                BackgroundClientManager.Bot bot2 = ((BackgroundClientManager$Session)obj).bot19;
                String string2 = obj16.reason().getString();
                BackgroundClientManager.Bot.execStep943(backgroundClientManager2, bot2, string2);
                break;
            case 11:
                ClientboundResourcePackPushPacket obj17 = (ClientboundResourcePackPushPacket)obj2;
                Connection connection14 = ((BackgroundClientManager$Session)obj).connection22;
                UUID uuid = obj17.id();
                Action accepted = Action.ACCEPTED;
                ServerboundResourcePackPacket serverboundResourcePackPacket = new ServerboundResourcePackPacket(uuid, accepted);
                connection14.send(serverboundResourcePackPacket);
                Connection connection15 = ((BackgroundClientManager$Session)obj).connection22;
                UUID uuid2 = obj17.id();
                Action successfullyLoaded = Action.SUCCESSFULLY_LOADED;
                ServerboundResourcePackPacket serverboundResourcePackPacket2 = new ServerboundResourcePackPacket(uuid2, successfullyLoaded);
                connection15.send(serverboundResourcePackPacket2);
                break;
            case 12:
                ClientboundStartConfigurationPacket obj18 = (ClientboundStartConfigurationPacket)obj2;
                Connection connection16 = ((BackgroundClientManager$Session)obj).connection22;
                ProtocolInfo clientbound2 = ConfigurationProtocols.CLIENTBOUND;
                Class<ClientConfigurationPacketListener> clazz3 = ClientConfigurationPacketListener.class;
                ConnectionProtocol configuration2 = ConnectionProtocol.CONFIGURATION;
                ClientConfigurationPacketListener listenerResult3 = (ClientConfigurationPacketListener)listenerImpl(obj, clazz3, configuration2);
                connection16.setupInboundProtocol(clientbound2, listenerResult3);
                Connection connection17 = ((BackgroundClientManager$Session)obj).connection22;
                ServerboundConfigurationAcknowledgedPacket instance4 = ServerboundConfigurationAcknowledgedPacket.INSTANCE;
                connection17.send(instance4);
                Connection connection18 = ((BackgroundClientManager$Session)obj).connection22;
                ProtocolInfo serverbound2 = ConfigurationProtocols.SERVERBOUND;
                connection18.setupOutboundProtocol(serverbound2);
                break;
            case 13:
                ClientboundLoginPacket obj19 = (ClientboundLoginPacket)obj2;
                BackgroundClientManager.Bot bot3 = ((BackgroundClientManager$Session)obj).bot19;
                BackgroundClientManager.State online = BackgroundClientManager.State.ONLINE;
                bot3.state11 = online;
                BackgroundClientManager.Bot bot4 = ((BackgroundClientManager$Session)obj).bot19;
                bot4.count12 = 0;
                BackgroundClientManager.Bot bot5 = ((BackgroundClientManager$Session)obj).bot19;
                long l3 = System.currentTimeMillis();
                bot5.stamp1 = l3;
                BackgroundClientManager.Bot bot6 = ((BackgroundClientManager$Session)obj).bot19;
                bot6.label3 = "";
                BackgroundClientManager.Bot bot7 = ((BackgroundClientManager$Session)obj).bot19;
                String str = ((BackgroundClientManager$Session)obj).bot19.label4;
                String str2 = ("§aПодключён к " + str);
                BackgroundClientManager.Bot.logImpl(bot7, str2);
                break;
            case 14:
                ClientboundPlayerPositionPacket obj20 = (ClientboundPlayerPositionPacket)obj2;
                double d = ((BackgroundClientManager$Session)obj).bot19.coord;
                double d2 = ((BackgroundClientManager$Session)obj).bot19.coord2;
                double d3 = ((BackgroundClientManager$Session)obj).bot19.coord3;
                Vec3 vec3 = new Vec3(d, d2, d3);
                Vec3 zero = Vec3.ZERO;
                float f = ((BackgroundClientManager$Session)obj).bot19.ratio5;
                float f2 = ((BackgroundClientManager$Session)obj).bot19.ratio6;
                PositionMoveRotation positionMoveRotation = new PositionMoveRotation(vec3, zero, f, f2);
                PositionMoveRotation positionMoveRotation2 = obj20.change();
                Set set = obj20.relatives();
                PositionMoveRotation positionMoveRotation3 = PositionMoveRotation.calculateAbsolute(positionMoveRotation, positionMoveRotation2, set);
                BackgroundClientManager.Bot bot8 = ((BackgroundClientManager$Session)obj).bot19;
                double x = positionMoveRotation3.position().x;
                bot8.coord = x;
                BackgroundClientManager.Bot bot9 = ((BackgroundClientManager$Session)obj).bot19;
                double y = positionMoveRotation3.position().y;
                bot9.coord2 = y;
                BackgroundClientManager.Bot bot10 = ((BackgroundClientManager$Session)obj).bot19;
                double z = positionMoveRotation3.position().z;
                bot10.coord3 = z;
                BackgroundClientManager.Bot bot11 = ((BackgroundClientManager$Session)obj).bot19;
                float f3 = positionMoveRotation3.yRot();
                bot11.ratio5 = f3;
                BackgroundClientManager.Bot bot12 = ((BackgroundClientManager$Session)obj).bot19;
                float f4 = positionMoveRotation3.xRot();
                bot12.ratio6 = f4;
                Connection connection19 = ((BackgroundClientManager$Session)obj).connection22;
                int i3 = obj20.id();
                double d4 = ((BackgroundClientManager$Session)obj).bot19.coord;
                double d5 = ((BackgroundClientManager$Session)obj).bot19.coord2;
                double d6 = ((BackgroundClientManager$Session)obj).bot19.coord3;
                float f5 = ((BackgroundClientManager$Session)obj).bot19.ratio5;
                float f6 = ((BackgroundClientManager$Session)obj).bot19.ratio6;
                ServerboundAcceptTeleportationPacket serverboundAcceptTeleportationPacket = new ServerboundAcceptTeleportationPacket(
                    i3, d4, d5, d6, f5, f6
                );
                connection19.send(serverboundAcceptTeleportationPacket);
                Connection connection20 = ((BackgroundClientManager$Session)obj).connection22;
                double d7 = ((BackgroundClientManager$Session)obj).bot19.coord;
                double d8 = ((BackgroundClientManager$Session)obj).bot19.coord2;
                double d9 = ((BackgroundClientManager$Session)obj).bot19.coord3;
                float f7 = ((BackgroundClientManager$Session)obj).bot19.ratio5;
                float f8 = ((BackgroundClientManager$Session)obj).bot19.ratio6;
                PosRot posRot = new PosRot(d7, d8, d9, f7, f8, false, false);
                connection20.send(posRot);
                if (!((BackgroundClientManager$Session)obj).bot19.enabled4) {
                    BackgroundClientManager.Bot obj21 = ((BackgroundClientManager$Session)obj).bot19;
                    obj21.enabled4 = true;
                    Connection connection21 = ((BackgroundClientManager$Session)obj).connection22;
                    ServerboundPlayerLoadedPacket serverboundPlayerLoadedPacket = new ServerboundPlayerLoadedPacket();
                    connection21.send(serverboundPlayerLoadedPacket);
                }
                break;
            case 15:
                ClientboundSetHealthPacket obj22 = (ClientboundSetHealthPacket)obj2;
                BackgroundClientManager.Bot bot13 = ((BackgroundClientManager$Session)obj).bot19;
                float health = obj22.getHealth();
                bot13.ratio7 = health;
                BackgroundClientManager.Bot bot14 = ((BackgroundClientManager$Session)obj).bot19;
                int food = obj22.getFood();
                bot14.count8 = food;
                float health2 = obj22.getHealth();
                int i4 = health2 != 0.0F ? (!Float.isNaN(health2) && !Float.isNaN(0.0F) ? Float.compare(health2, 0.0F) : 1) : 0;
                if (i4 <= 0) {
                    Connection obj23 = ((BackgroundClientManager$Session)obj).connection22;
                    net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action performRespawn = net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action.PERFORM_RESPAWN;
                    ServerboundClientCommandPacket serverboundClientCommandPacket = new ServerboundClientCommandPacket(performRespawn);
                    obj23.send(serverboundClientCommandPacket);
                }
                break;
            case 16:
                ClientboundContainerSetContentPacket obj24 = (ClientboundContainerSetContentPacket)obj2;
                if (obj24.containerId() != 0) {
                    return;
                }

                List obj25 = obj24.items();
                int i5 = 0;

                while (true) {
                    int length = Array.getLength(((BackgroundClientManager$Session)obj3).bot19.itemStackArray);
                    if (i5 >= length) {
                        return;
                    }

                    ItemStack[] obj26 = ((BackgroundClientManager$Session)obj3).bot19.itemStackArray;
                    int i6 = obj25.size();
                    ItemStack stack;
                    if (i5 < i6) {
                        Object obj27 = obj25.get(i5);
                        stack = (ItemStack)obj27;
                    } else {
                        stack = ItemStack.EMPTY;
                    }

                    obj26[i5] = stack;
                    i5 += 1;
                }
            case 17:
                ClientboundContainerSetSlotPacket obj28 = (ClientboundContainerSetSlotPacket)obj2;
                if (obj28.getContainerId() == 0 && obj28.getSlot() >= 0) {
                    int slot = obj28.getSlot();
                    int length2 = Array.getLength(((BackgroundClientManager$Session)obj).bot19.itemStackArray);
                    if (slot < length2) {
                        ItemStack[] obj29 = ((BackgroundClientManager$Session)obj).bot19.itemStackArray;
                        int slot2 = obj28.getSlot();
                        ItemStack item = obj28.getItem();
                        obj29[slot2] = item;
                    }
                }
                break;
            case 18:
                ClientboundSetPlayerInventoryPacket obj30 = (ClientboundSetPlayerInventoryPacket)obj2;
                int i7 = obj30.slot();
                if (i7 < 9) {
                    i7 += 36;
                } else if (i7 >= 36) {
                    if (i7 == 40) {
                        i7 = 45;
                    } else {
                        i7 = -1;
                    }
                }

                if (i7 >= 0) {
                    ItemStack[] obj31 = ((BackgroundClientManager$Session)obj).bot19.itemStackArray;
                    ItemStack stack2 = obj30.contents();
                    obj31[i7] = stack2;
                }
                break;
            case 19:
                ClientboundSetHeldSlotPacket obj32 = (ClientboundSetHeldSlotPacket)obj2;
                BackgroundClientManager.Bot bot15 = ((BackgroundClientManager$Session)obj).bot19;
                int i8 = obj32.slot();
                bot15.count9 = i8;
                break;
            case 20:
                ClientboundSystemChatPacket obj33 = (ClientboundSystemChatPacket)obj2;
                if (!obj33.overlay()) {
                    BackgroundClientManager.Bot obj34 = ((BackgroundClientManager$Session)obj).bot19;
                    String string3 = obj33.content().getString();
                    BackgroundClientManager.Bot.logImpl(obj34, string3);
                    BackgroundClientManager.Bot bot16 = ((BackgroundClientManager$Session)obj).bot19;
                    Component component2 = obj33.content();
                    UiComponent4.receive(bot16, component2);
                }
                break;
            case 21:
                ClientboundPlayerChatPacket obj35 = (ClientboundPlayerChatPacket)obj2;
                Bound bound = obj35.chatType();
                Optional opt = obj35.unsignedContent();
                MutableComponent component3 = Component.literal(obj35.body().content());
                Object obj36 = opt.orElse(component3);
                Component component4 = (Component)obj36;
                Component component5 = bound.decorate(component4);
                BackgroundClientManager.Bot bot17 = ((BackgroundClientManager$Session)obj).bot19;
                String string4 = component5.getString();
                BackgroundClientManager.Bot.logImpl(bot17, string4);
                UiComponent4.receive(((BackgroundClientManager$Session)obj).bot19, component5);
                break;
            case 22:
                ClientboundDisguisedChatPacket obj37 = (ClientboundDisguisedChatPacket)obj2;
                Bound bound2 = obj37.chatType();
                Component component6 = obj37.message();
                Component component7 = bound2.decorate(component6);
                BackgroundClientManager.Bot bot18 = ((BackgroundClientManager$Session)obj).bot19;
                String string5 = component7.getString();
                BackgroundClientManager.Bot.logImpl(bot18, string5);
                UiComponent4.receive(((BackgroundClientManager$Session)obj).bot19, component7);
        }

    }

    private static int runStep389(Packet packet, int i) {
        if (packet == null) {
            return -1;
        } else if (i <= 0 && packet instanceof ClientboundHelloPacket) {
            return 0;
        } else if (i <= 1 && packet instanceof ClientboundLoginCompressionPacket) {
            return 1;
        } else if (i <= 2 && packet instanceof ClientboundLoginDisconnectPacket) {
            return 2;
        } else if (i <= 3 && packet instanceof ClientboundCustomQueryPacket) {
            return 3;
        } else if (i <= 4 && packet instanceof ClientboundLoginFinishedPacket) {
            return 4;
        } else if (i <= 5 && packet instanceof ClientboundSelectKnownPacks) {
            return 5;
        } else if (i <= 6 && packet instanceof ClientboundCodeOfConductPacket) {
            return 6;
        } else if (i <= 7 && packet instanceof ClientboundFinishConfigurationPacket) {
            return 7;
        } else if (i <= 8 && packet instanceof ClientboundKeepAlivePacket) {
            return 8;
        } else if (i <= 9 && packet instanceof ClientboundPingPacket) {
            return 9;
        } else if (i <= 10 && packet instanceof ClientboundDisconnectPacket) {
            return 10;
        } else if (i <= 11 && packet instanceof ClientboundResourcePackPushPacket) {
            return 11;
        } else if (i <= 12 && packet instanceof ClientboundStartConfigurationPacket) {
            return 12;
        } else if (i <= 13 && packet instanceof ClientboundLoginPacket) {
            return 13;
        } else if (i <= 14 && packet instanceof ClientboundPlayerPositionPacket) {
            return 14;
        } else if (i <= 15 && packet instanceof ClientboundSetHealthPacket) {
            return 15;
        } else if (i <= 16 && packet instanceof ClientboundContainerSetContentPacket) {
            return 16;
        } else if (i <= 17 && packet instanceof ClientboundContainerSetSlotPacket) {
            return 17;
        } else if (i <= 18 && packet instanceof ClientboundSetPlayerInventoryPacket) {
            return 18;
        } else if (i <= 19 && packet instanceof ClientboundSetHeldSlotPacket) {
            return 19;
        } else if (i <= 20 && packet instanceof ClientboundSystemChatPacket) {
            return 20;
        } else if (i <= 21 && packet instanceof ClientboundPlayerChatPacket) {
            return 21;
        } else {
            return i <= 22 && packet instanceof ClientboundDisguisedChatPacket ? 22 : 23;
        }
    }
}
