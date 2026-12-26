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
import ru.veylance.client.util.Exceptions;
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


public final class BackgroundClientManager$Parked implements InvocationHandler {
    public final BackgroundClientManager this$0;
    public final BackgroundClientManager.Bot bot1;
    public ClientPacketListener clientPacketListener1;
    public final Connection connection1;
    public final Frozen frozen1;
    public final AccountManager.SessionSnapshot sessionSnapshot1;
    public final ServerData serverData1;
    public final ClientGamePacketListener clientGamePacketListener1;
    public final ClientConfigurationPacketListener clientConfigurationPacketListener1;
    public final ConcurrentLinkedQueue concurrentLinkedQueue;
    public ClientLevel level1;
    public LocalPlayer player1;
    public MultiPlayerGameMode multiPlayerGameMode1;
    public volatile boolean enabled5;
    public boolean enabled6;
    public int count13;
    public Object state13;
    public Object state14;
    public final BossHealthOverlay bossHealthOverlay;
    private boolean enabled7;
    private int count14;
    public final List entries1;

    public BackgroundClientManager$Parked(BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot, Minecraft mc, ClientPacketListener clientPacketListener, ServerData serverData) {
        Objects.requireNonNull(backgroundClientManager);
        this.this$0 = backgroundClientManager;
        super();
        this.concurrentLinkedQueue = new ConcurrentLinkedQueue();
        Minecraft minecraft = Minecraft.getInstance();
        this.bossHealthOverlay = new BossHealthOverlay(minecraft);
        this.entries1 = new ArrayList();
        this.bot1 = bot;
        this.clientPacketListener1 = clientPacketListener;
        this.connection1 = clientPacketListener.getConnection();
        this.frozen1 = clientPacketListener.registryAccess();
        this.sessionSnapshot1 = (AccountManager.SessionSnapshot)AccountManager.resolveObject272(AccountManager.INSTANCE);
        this.serverData1 = serverData;
        this.level1 = mc.level;
        this.player1 = mc.player;
        this.multiPlayerGameMode1 = mc.gameMode;
        ClassLoader classLoader = BackgroundClientManager.class.getClassLoader();
        Class[] clazzArr = new Class[1];
        Class<ClientGamePacketListener> clazz = ClientGamePacketListener.class;
        clazzArr[0] = clazz;
        this.clientGamePacketListener1 = (ClientGamePacketListener)Proxy.newProxyInstance(classLoader, clazzArr, this);
        ClassLoader classLoader2 = BackgroundClientManager.class.getClassLoader();
        Class[] clazzArr2 = new Class[1];
        Class<ClientConfigurationPacketListener> clazz2 = ClientConfigurationPacketListener.class;
        clazzArr2[0] = clazz2;
        this.clientConfigurationPacketListener1 = (ClientConfigurationPacketListener)Proxy.newProxyInstance(classLoader2, clazzArr2, this);
    }

    @Override
    public Object invoke(Object obj, Method method, Object[] args) throws Throwable {
        return runStep361(this, obj, method, args);

    }

    public void process(Minecraft mc) {
        processImpl(this, mc);
    }

    public ClientModule run(Class clazz) {
        return (ClientModule)runImpl(this, clazz);
    }

    public void sync() {
        syncImpl(this);
    }

    private static int calcNum194(Packet packet, int i) {
        return runStep391(packet, i);
    }

    private static int calcNum202(Packet packet, int i) {
        return runStep392(packet, i);
    }

    private static int calcNum274(Packet packet, int i) {
        return runStep393(packet, i);
    }

    private static Consumer<Vec3> resolveConsumer9(LocalPlayer player) {
        return makeReturn476(player);
    }

    public static Object runStep361(Object obj, Object obj2, Object obj3, Object obj4) throws Throwable {
        Object obj5 = obj;
        Object obj6 = obj2;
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
                ClientConfigurationPacketListener obj7 = ((BackgroundClientManager$Parked)obj).clientConfigurationPacketListener1;
                ConnectionProtocol connectionProtocol;
                if (obj2 == obj7) {
                    connectionProtocol = ConnectionProtocol.CONFIGURATION;
                } else {
                    connectionProtocol = ConnectionProtocol.PLAY;
                }

                return connectionProtocol;
            case 2:
                return ((BackgroundClientManager$Parked)obj).connection1.isConnected();
            case 3:
                return Boolean.TRUE;
            case 4:
                return null;
            case 5:
                return System.identityHashCode(obj2);
            case 6:
                Object obj8 = ((Object[])obj4)[0];
                boolean flag = obj2 == obj8;
                return flag;
            case 7:
                String obj9 = ((BackgroundClientManager$Parked)obj).bot1.label1;
                return ("NxParked[" + obj9 + "]");
            case 8:
                String obj11;
                label130: {
                    ((BackgroundClientManager$Parked)obj).enabled5 = true;
                    if (obj4 != null && Array.getLength(obj4) > 0) {
                        Object obj10 = ((Object[])obj4)[0];
                        boolean flag2 = obj10 instanceof DisconnectionDetails;
                        if (flag2) {
                            obj11 = ((DisconnectionDetails)obj10).reason().getString();
                            break label130;
                        }
                    }

                    obj11 = "?";
                }

                Object obj12 = BackgroundClientManager.readValue958();
                String str = ((BackgroundClientManager$Parked)obj).bot1.label1;
                ((Logger)obj12).warn("[NxPark] {} lost connection: {}", str, obj11);
                BackgroundClientManager.trace(((((BackgroundClientManager$Parked)obj).bot1.label1) + " lost connection: " + obj11));
                String str2 = ((BackgroundClientManager$Parked)obj).bot1.label1;
                BackgroundClientManager.writeValue886(("§c" + str2 + " отключён от сервера: " + obj11));
                return null;
            default:
                if (obj4 != null && Array.getLength(obj4) == 1) {
                    Object obj13 = ((Object[])obj4)[0];
                    boolean flag3 = obj13 instanceof Packet;
                    if (flag3) {
                        Packet obj14 = (Packet)obj13;

                        try {
                            ClientConfigurationPacketListener obj15 = ((BackgroundClientManager$Parked)obj5).clientConfigurationPacketListener1;
                            if (obj6 == obj15) {
                                execStep176(obj5, obj14);
                            } else {
                                BackgroundClientManager.execStep918(obj5, obj14);
                            }
                        } catch (Throwable failure) {
                            Object obj16 = BackgroundClientManager.readValue958();
                            Object[] args = new Object[3];
                            String str3 = ((BackgroundClientManager$Parked)obj).bot1.label1;
                            args[0] = str3;
                            args[1] = obj14;
                            args[2] = failure;
                            ((Logger)obj16).debug("Parked {} packet {} failed", args);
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
                            Class obj17 = void.class;
                            if (returnType != obj17) {
                                return 0;
                            }
                        }

                        return null;
                    }
                }
        }

    }

    public static void processImpl(Object instance, Object obj) {
        Object obj2 = instance;
        if (!((BackgroundClientManager$Parked)instance).enabled5) {
            if (!((BackgroundClientManager$Parked)instance).concurrentLinkedQueue.isEmpty()) {
                ClientLevel level = ((Minecraft)obj).level;
                LocalPlayer player = ((Minecraft)obj).player;
                MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
                Screen screen2 = ((Minecraft)obj).gui.screen();
                GuiAccessor gui = (GuiAccessor)((Minecraft)obj).gui;
                RotationController.State state = RotationController.save();
                LocalPlayer player5 = ((BackgroundClientManager$Parked)instance).player1;
                BackgroundClientManager.writeValue891(((BackgroundClientManager$Parked)instance).this$0, instance);
                BackgroundClientManager.enabled12 = true;
                gui.veylance$setScreenRaw((Screen)null);
                RotationController.restore((RotationController.State)((BackgroundClientManager$Parked)instance).state14);
                ClientLevel level2 = ((BackgroundClientManager$Parked)instance).level1;
                ((Minecraft)obj).level = level2;
                LocalPlayer player2 = ((BackgroundClientManager$Parked)instance).player1;
                ((Minecraft)obj).player = player2;
                MultiPlayerGameMode gameMode2 = ((BackgroundClientManager$Parked)instance).multiPlayerGameMode1;
                ((Minecraft)obj).gameMode = gameMode2;

                try {
                    int obj3 = 20000;

                    while (true) {
                        int obj4 = obj3--;
                        if (obj4 <= 0 || ((BackgroundClientManager$Parked)obj2).enabled5) {
                            break;
                        }

                        Object obj5 = ((BackgroundClientManager$Parked)obj2).concurrentLinkedQueue.poll();
                        Packet packet = (Packet)obj5;
                        if (packet == null) {
                            break;
                        }

                        execStep593(obj2, packet, false);
                    }
                } catch (Throwable failure) {
                    ClientLevel level3 = ((Minecraft)obj).level;
                    ((BackgroundClientManager$Parked)obj2).level1 = level3;
                    LocalPlayer player3 = ((Minecraft)obj).player;
                    ((BackgroundClientManager$Parked)obj2).player1 = player3;
                    MultiPlayerGameMode gameMode3 = ((Minecraft)obj).gameMode;
                    ((BackgroundClientManager$Parked)obj2).multiPlayerGameMode1 = gameMode3;
                    ((Minecraft)obj).level = level;
                    ((Minecraft)obj).player = player;
                    ((Minecraft)obj).gameMode = gameMode;
                    RotationController.State state3 = RotationController.save();
                    ((BackgroundClientManager$Parked)obj2).state14 = state3;
                    RotationController.restore(state);
                    gui.veylance$setScreenRaw(screen2);
                    BackgroundClientManager.enabled12 = false;
                    BackgroundClientManager.writeValue891(((BackgroundClientManager$Parked)obj2).this$0, null);
                    if (((BackgroundClientManager$Parked)obj2).player1 != null && ((BackgroundClientManager$Parked)obj2).player1 != player5) {
                        LocalPlayer obj7 = ((BackgroundClientManager$Parked)obj2).player1;
                        ClientInput input = new ClientInput();
                        obj7.input = input;
                    }

                    throw Exceptions.rethrow(failure);
                }

                ClientLevel level4 = ((Minecraft)obj).level;
                ((BackgroundClientManager$Parked)obj2).level1 = level4;
                LocalPlayer player4 = ((Minecraft)obj).player;
                ((BackgroundClientManager$Parked)obj2).player1 = player4;
                MultiPlayerGameMode gameMode4 = ((Minecraft)obj).gameMode;
                ((BackgroundClientManager$Parked)obj2).multiPlayerGameMode1 = gameMode4;
                ((Minecraft)obj).level = level;
                ((Minecraft)obj).player = player;
                ((Minecraft)obj).gameMode = gameMode;
                RotationController.State state2 = RotationController.save();
                ((BackgroundClientManager$Parked)obj2).state14 = state2;
                RotationController.restore(state);
                gui.veylance$setScreenRaw(screen2);
                BackgroundClientManager.enabled12 = false;
                BackgroundClientManager.writeValue891(((BackgroundClientManager$Parked)obj2).this$0, null);
                if (((BackgroundClientManager$Parked)obj2).player1 != null && ((BackgroundClientManager$Parked)obj2).player1 != player5) {
                    LocalPlayer obj6 = ((BackgroundClientManager$Parked)obj2).player1;
                    ClientInput input2 = new ClientInput();
                    obj6.input = input2;
                }
            }

            if (!((BackgroundClientManager$Parked)obj2).enabled5 && !((BackgroundClientManager$Parked)obj2).enabled6) {
                execStep9(obj2);
            }

            if (!((BackgroundClientManager$Parked)obj2).enabled5 && !((BackgroundClientManager$Parked)obj2).enabled6) {
                BackgroundClientManager.execStep898(obj2, obj);
            }

            if (!((BackgroundClientManager$Parked)obj2).enabled5
                && !((BackgroundClientManager$Parked)obj2).enabled6
                && ((BackgroundClientManager$Parked)obj2).connection1.isConnected()) {
                Connection obj8 = ((BackgroundClientManager$Parked)obj2).connection1;
                ServerboundClientTickEndPacket instance2 = ServerboundClientTickEndPacket.INSTANCE;
                obj8.send(instance2);
            }

            int obj9 = ((BackgroundClientManager$Parked)obj2).count13 + 1;
            ((BackgroundClientManager$Parked)obj2).count13 = obj9;
            if (obj9 >= 10) {
                ((BackgroundClientManager$Parked)obj2).count13 = 0;
                syncImpl(obj2);
            }
        }

    }

    public static Object runImpl(Object instance, Object obj) {
        Object obj2 = instance;
        Object obj3 = obj;

        for (Object obj4 : ((BackgroundClientManager$Parked)instance).entries1) {
            ClientModule obj5 = (ClientModule)obj4;
            if (((Class)obj3).isInstance(obj5) && evalCheck65(obj2, obj5)) {
                Object obj6 = ((Class)obj3).cast(obj5);
                return (ClientModule)obj6;
            }
        }

        return null;
    }

    public static void syncImpl(Object instance) {
        Object obj = instance;
        LocalPlayer player = ((BackgroundClientManager$Parked)instance).player1;
        if (player != null) {
            BackgroundClientManager.Bot obj2 = ((BackgroundClientManager$Parked)instance).bot1;
            double x = player.getX();
            obj2.coord = x;
            BackgroundClientManager.Bot bot = ((BackgroundClientManager$Parked)instance).bot1;
            double y = player.getY();
            bot.coord2 = y;
            BackgroundClientManager.Bot bot2 = ((BackgroundClientManager$Parked)instance).bot1;
            double z = player.getZ();
            bot2.coord3 = z;
            BackgroundClientManager.Bot bot3 = ((BackgroundClientManager$Parked)instance).bot1;
            float yRot = player.getYRot();
            bot3.ratio5 = yRot;
            BackgroundClientManager.Bot bot4 = ((BackgroundClientManager$Parked)instance).bot1;
            float xRot = player.getXRot();
            bot4.ratio6 = xRot;
            BackgroundClientManager.Bot bot5 = ((BackgroundClientManager$Parked)instance).bot1;
            float health = player.getHealth();
            bot5.ratio7 = health;
            BackgroundClientManager.Bot bot6 = ((BackgroundClientManager$Parked)instance).bot1;
            int foodLevel = player.getFoodData().getFoodLevel();
            bot6.count8 = foodLevel;
            BackgroundClientManager.Bot bot7 = ((BackgroundClientManager$Parked)instance).bot1;
            int selectedSlot = player.getInventory().getSelectedSlot();
            bot7.count9 = selectedSlot;
            int i = 0;

            while (true) {
                int length = Array.getLength(((BackgroundClientManager$Parked)obj).bot1.itemStackArray);
                if (i >= length) {
                    return;
                }

                ItemStack[] obj3 = ((BackgroundClientManager$Parked)obj).bot1.itemStackArray;
                ItemStack item = player.inventoryMenu.getSlot(i).getItem();
                obj3[i] = item;
                i++;
            }
        }

    }

    public static void execStep9(Object obj) {
        if (((BackgroundClientManager$Parked)obj).enabled7 && ((BackgroundClientManager$Parked)obj).player1 != null && ((BackgroundClientManager$Parked)obj).level1 != null
            )
         {
            ClientLevel obj2 = ((BackgroundClientManager$Parked)obj).level1;
            BlockPos pos = ((BackgroundClientManager$Parked)obj).player1.blockPosition();
            if (!obj2.hasChunkAt(pos)) {
                int obj3 = ((BackgroundClientManager$Parked)obj).count14 + 1;
                ((BackgroundClientManager$Parked)obj).count14 = obj3;
                if (obj3 < 600) {
                    return;
                }
            }

            ((BackgroundClientManager$Parked)obj).enabled7 = false;
            if (!((BackgroundClientManager$Parked)obj).clientPacketListener1.hasClientLoaded()) {
                Connection obj4 = ((BackgroundClientManager$Parked)obj).connection1;
                ServerboundPlayerLoadedPacket serverboundPlayerLoadedPacket = new ServerboundPlayerLoadedPacket();
                obj4.send(serverboundPlayerLoadedPacket);
                ((ClientPacketListenerAccessor)((BackgroundClientManager$Parked)obj).clientPacketListener1).veylance$setClientLoaded(true);
            }

            String obj5 = ((BackgroundClientManager$Parked)obj).bot1.label1;
            String str = String.valueOf(((BackgroundClientManager$Parked)obj).level1.dimension().identifier());
            BackgroundClientManager.trace((obj5 + " respawned in " + str + " and is loaded again"));
        }
    }

    public static boolean evalCheck65(Object obj, Object obj2) {
        return ((ClientModule)obj2).isEnabled() && ((BackgroundClientManager$Parked)obj).player1 != null;
    }

    public static void execStep176(Object obj, Object obj2) {
        if (!((BackgroundClientManager$Parked)obj).enabled5) {
            Objects.requireNonNull(obj2);
            int i = calcNum202((Packet)obj2, 0);
            switch (i) {
                case 0:
                    ClientboundKeepAlivePacket obj3 = (ClientboundKeepAlivePacket)obj2;
                    BackgroundClientManager.execStep918(obj, obj2);
                    break;
                case 1:
                    ClientboundDisconnectPacket obj4 = (ClientboundDisconnectPacket)obj2;
                    BackgroundClientManager.execStep918(obj, obj2);
                    break;
                case 2:
                    ClientboundPingPacket obj5 = (ClientboundPingPacket)obj2;
                    Connection connection = ((BackgroundClientManager$Parked)obj).connection1;
                    int id = obj5.getId();
                    ServerboundPongPacket serverboundPongPacket = new ServerboundPongPacket(id);
                    connection.send(serverboundPongPacket);
                    break;
                case 3:
                    ClientboundSelectKnownPacks obj6 = (ClientboundSelectKnownPacks)obj2;
                    Connection connection2 = ((BackgroundClientManager$Parked)obj).connection1;
                    List list = obj6.knownPacks();
                    ServerboundSelectKnownPacks serverboundSelectKnownPacks = new ServerboundSelectKnownPacks(list);
                    connection2.send(serverboundSelectKnownPacks);
                    break;
                case 4:
                    ClientboundCodeOfConductPacket obj7 = (ClientboundCodeOfConductPacket)obj2;
                    Connection connection3 = ((BackgroundClientManager$Parked)obj).connection1;
                    ServerboundAcceptCodeOfConductPacket instance = ServerboundAcceptCodeOfConductPacket.INSTANCE;
                    connection3.send(instance);
                    break;
                case 5:
                    ClientboundResourcePackPushPacket obj8 = (ClientboundResourcePackPushPacket)obj2;
                    Connection connection4 = ((BackgroundClientManager$Parked)obj).connection1;
                    UUID uuid = obj8.id();
                    Action accepted = Action.ACCEPTED;
                    ServerboundResourcePackPacket serverboundResourcePackPacket = new ServerboundResourcePackPacket(uuid, accepted);
                    connection4.send(serverboundResourcePackPacket);
                    Connection connection5 = ((BackgroundClientManager$Parked)obj).connection1;
                    UUID uuid2 = obj8.id();
                    Action successfullyLoaded = Action.SUCCESSFULLY_LOADED;
                    ServerboundResourcePackPacket serverboundResourcePackPacket2 = new ServerboundResourcePackPacket(uuid2, successfullyLoaded);
                    connection5.send(serverboundResourcePackPacket2);
                    break;
                case 6:
                    ClientboundCookieRequestPacket obj9 = (ClientboundCookieRequestPacket)obj2;
                    Connection connection6 = ((BackgroundClientManager$Parked)obj).connection1;
                    Identifier id2 = obj9.key();
                    Map map = ((ClientCommonPacketListenerImplAccessor)((BackgroundClientManager$Parked)obj).clientPacketListener1).veylance$serverCookies();
                    Identifier id3 = obj9.key();
                    Object obj10 = map.get(id3);
                    byte[] bytes = (byte[])obj10;
                    ServerboundCookieResponsePacket serverboundCookieResponsePacket = new ServerboundCookieResponsePacket(id2, bytes);
                    connection6.send(serverboundCookieResponsePacket);
                    break;
                case 7:
                    ClientboundTransferPacket obj11 = (ClientboundTransferPacket)obj2;
                    BackgroundClientManager.execStep22(obj, obj11, true);
                    break;
                case 8:
                    ClientboundFinishConfigurationPacket obj12 = (ClientboundFinishConfigurationPacket)obj2;
                    Connection connection7 = ((BackgroundClientManager$Parked)obj).connection1;
                    SimpleUnboundProtocol clientboundTemplate = GameProtocols.CLIENTBOUND_TEMPLATE;
                    Function func = RegistryFriendlyByteBuf.decorator(((BackgroundClientManager$Parked)obj).frozen1);
                    ProtocolInfo protocolInfo = clientboundTemplate.bind(func);
                    ClientGamePacketListener clientGamePacketListener = ((BackgroundClientManager$Parked)obj).clientGamePacketListener1;
                    connection7.setupInboundProtocol(protocolInfo, clientGamePacketListener);
                    Connection connection8 = ((BackgroundClientManager$Parked)obj).connection1;
                    ServerboundFinishConfigurationPacket instance2 = ServerboundFinishConfigurationPacket.INSTANCE;
                    connection8.send(instance2);
                    Connection connection9 = ((BackgroundClientManager$Parked)obj).connection1;
                    UnboundProtocol serverboundTemplate = GameProtocols.SERVERBOUND_TEMPLATE;
                    Function func2 = RegistryFriendlyByteBuf.decorator(((BackgroundClientManager$Parked)obj).frozen1);
                    ParkedGameProtocolContext parkedGameProtocolContext = new ParkedGameProtocolContext((BackgroundClientManager$Parked)obj);
                    ProtocolInfo protocolInfo2 = serverboundTemplate.bind(func2, parkedGameProtocolContext);
                    connection9.setupOutboundProtocol(protocolInfo2);
            }
        }
    }

    public static void execStep593(Object obj, Object obj2, boolean flag) {
        Object obj3 = obj;
        Object obj4 = obj2;
        boolean flag2 = flag;
        boolean flag3 = flag;
        boolean flag4 = obj2 instanceof ClientboundBundlePacket;
        if (flag4) {
            for (Object obj5 : ((ClientboundBundlePacket)obj2).subPackets()) {
                Packet obj6 = (Packet)obj5;
                execStep593(obj3, obj6, flag2);
            }
        } else if (flag3 || !evalCheck309(obj, obj2)) {
            for (Object obj7 : ((BackgroundClientManager$Parked)obj).entries1) {
                var obj8 = (ClientModule & BackgroundModule)obj7;
                Minecraft minecraft = Minecraft.getInstance();
                obj8.parkedPacket(minecraft, (Packet)obj4);
            }

            try {
                ClientPacketListener obj9 = ((BackgroundClientManager$Parked)obj3).clientPacketListener1;
                ((Packet)obj4).handle(obj9);
            } catch (Throwable failure) {
                Object obj10 = BackgroundClientManager.readValue958();
                Object[] args = new Object[3];
                String str = ((BackgroundClientManager$Parked)obj).bot1.label1;
                args[0] = str;
                args[1] = obj4;
                args[2] = failure;
                ((Logger)obj10).debug("Parked {} failed to apply {}", args);
            }

            if (!flag3) {
                boolean obj11 = obj4 instanceof ClientboundRespawnPacket;
                if (obj11) {
                    ((BackgroundClientManager$Parked)obj).count14 = 0;
                    ((BackgroundClientManager$Parked)obj).enabled7 = true;
                }
            }
        }
    }

    public static int readValue308(Packet packet, int i) {
        return calcNum194(packet, i);
    }

    public static void execStep16(Object obj) {
        Object obj2 = obj;
        if (((BackgroundClientManager$Parked)obj).player1 != null) {
            ModuleRegistry instance = ModuleRegistry.INSTANCE;
            Iterator it = instance.getModules().iterator();

            while (true) {
                ClientModule obj4;
                BackgroundModule backgroundModule;
                ClientModule clientModule;
                while (true) {
                    if (!it.hasNext()) {
                        return;
                    }

                    Object obj3 = it.next();
                    obj4 = (ClientModule)obj3;
                    boolean flag = obj4 instanceof BackgroundModule;
                    if (flag) {
                        backgroundModule = (BackgroundModule)obj4;
                        if (obj4.isConfiguredEnabled()) {
                            LocalPlayer obj5 = ((BackgroundClientManager$Parked)obj2).player1;
                            if (backgroundModule.canRunInBackground(obj5)) {
                                try {
                                    Class obj6 = obj4.getClass();
                                    Class[] clazzArr = new Class[0];
                                    Constructor declaredConstructor = obj6.getDeclaredConstructor(clazzArr);
                                    Object[] args = new Object[0];
                                    Object obj7 = declaredConstructor.newInstance(args);
                                    clientModule = (ClientModule)obj7;
                                    break;
                                } catch (Throwable failure) {
                                    if (!(failure instanceof RuntimeException) && !(failure instanceof ReflectiveOperationException)) {
                                        throw Exceptions.rethrow(failure);
                                    }

                                    Exception obj8 = (Exception)failure;
                                    String name = obj4.getName();
                                    String str = ((BackgroundClientManager$Parked)obj2).bot1.label1;
                                    String str2 = String.valueOf(obj8);
                                    BackgroundClientManager.traceImpl((name + " of " + str + " could not be split off: " + str2));
                                }
                            }
                        }
                    }
                }

                Setting.execStep505(obj4, clientModule);
                int keyBind = obj4.getKeyBind();
                clientModule.setKeyBind(keyBind);
                instance.replace(clientModule);
                backgroundModule.toBackground();
                ((BackgroundClientManager$Parked)obj2).entries1.add(obj4);
                String name2 = obj4.getName();
                String str3 = ((BackgroundClientManager$Parked)obj2).bot1.label1;
                BackgroundClientManager.traceImpl((name2 + " of " + str3 + " keeps running on its own"));
            }
        }

    }

    public static Object resolveObject452(Object obj) {
        Object obj2 = obj;
        int i = ((BackgroundClientManager$Parked)obj).entries1.size();
        ArrayList list = new ArrayList(i);

        for (Object obj3 : ((BackgroundClientManager$Parked)obj).entries1) {
            ClientModule obj4 = (ClientModule)obj3;
            if (evalCheck65(obj2, obj4)) {
                list.add(obj4);
            }
        }

        return list;
    }

    public static boolean evalCheck309(Object obj, Object obj2) {
        Objects.requireNonNull(obj2);
        int i = calcNum274((Packet)obj2, 0);
        switch (i) {
            case 0:
                ClientboundStartConfigurationPacket obj3 = (ClientboundStartConfigurationPacket)obj2;
                execStep925(obj);
                break;
            case 1:
                ClientboundLoginPacket obj4 = (ClientboundLoginPacket)obj2;
                execStep83(obj, obj4);
                break;
            case 2:
                ClientboundOpenScreenPacket obj5 = (ClientboundOpenScreenPacket)obj2;
                if (((BackgroundClientManager$Parked)obj).player1 != null && evalCheck325(obj)) {
                    return false;
                }

                Connection obj6 = ((BackgroundClientManager$Parked)obj).connection1;
                int containerId = obj5.getContainerId();
                ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(containerId);
                obj6.send(serverboundContainerClosePacket);
                break;
            case 3:
                ClientboundMountScreenOpenPacket obj7 = (ClientboundMountScreenOpenPacket)obj2;
                Connection connection = ((BackgroundClientManager$Parked)obj).connection1;
                int containerId2 = obj7.getContainerId();
                ServerboundContainerClosePacket serverboundContainerClosePacket2 = new ServerboundContainerClosePacket(containerId2);
                connection.send(serverboundContainerClosePacket2);
                break;
            case 4:
                ClientboundPlayerCombatKillPacket obj8 = (ClientboundPlayerCombatKillPacket)obj2;
                if (((BackgroundClientManager$Parked)obj).player1 != null) {
                    int obj9 = obj8.playerId();
                    int id = ((BackgroundClientManager$Parked)obj).player1.getId();
                    if (obj9 == id) {
                        Connection obj10 = ((BackgroundClientManager$Parked)obj).connection1;
                        net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action performRespawn = net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action.PERFORM_RESPAWN;
                        ServerboundClientCommandPacket serverboundClientCommandPacket = new ServerboundClientCommandPacket(performRespawn);
                        obj10.send(serverboundClientCommandPacket);
                    }
                }
                break;
            case 5:
                ClientboundResourcePackPushPacket obj11 = (ClientboundResourcePackPushPacket)obj2;
                Connection connection2 = ((BackgroundClientManager$Parked)obj).connection1;
                UUID uuid = obj11.id();
                Action accepted = Action.ACCEPTED;
                ServerboundResourcePackPacket serverboundResourcePackPacket = new ServerboundResourcePackPacket(uuid, accepted);
                connection2.send(serverboundResourcePackPacket);
                Connection connection3 = ((BackgroundClientManager$Parked)obj).connection1;
                UUID uuid2 = obj11.id();
                Action successfullyLoaded = Action.SUCCESSFULLY_LOADED;
                ServerboundResourcePackPacket serverboundResourcePackPacket2 = new ServerboundResourcePackPacket(uuid2, successfullyLoaded);
                connection3.send(serverboundResourcePackPacket2);
                break;
            case 6:
                ClientboundSystemChatPacket obj12 = (ClientboundSystemChatPacket)obj2;
                if (!obj12.overlay()) {
                    String string = obj12.content().getString();
                    BackgroundClientManager.Bot.logImpl(((BackgroundClientManager$Parked)obj).bot1, string);
                    BackgroundClientManager.Bot bot = ((BackgroundClientManager$Parked)obj).bot1;
                    Component component = obj12.content();
                    UiComponent4.receive(bot, component);

                    for (Object obj13 : (List)resolveObject452(obj)) {
                        ClientModule obj14 = (ClientModule)obj13;

                        try {
                            BackgroundModule obj15 = (BackgroundModule)obj14;
                            Minecraft minecraft = Minecraft.getInstance();
                            obj15.parkedChat(minecraft, string);
                        } catch (Throwable failure) {
                            String name = obj14.getName();
                            String str = String.valueOf(failure);
                            BackgroundClientManager.trace(("parked chat of " + name + " failed: " + str));
                        }
                    }
                }
                break;
            case 7:
                ClientboundPlayerChatPacket obj16 = (ClientboundPlayerChatPacket)obj2;
                Bound bound = obj16.chatType();
                Optional opt = obj16.unsignedContent();
                MutableComponent component2 = Component.literal(obj16.body().content());
                Object obj17 = opt.orElse(component2);
                Component component3 = (Component)obj17;
                Component component4 = bound.decorate(component3);
                BackgroundClientManager.Bot bot2 = ((BackgroundClientManager$Parked)obj).bot1;
                String string2 = component4.getString();
                BackgroundClientManager.Bot.logImpl(bot2, string2);
                UiComponent4.receive(((BackgroundClientManager$Parked)obj).bot1, component4);
                break;
            case 8:
                ClientboundDisguisedChatPacket obj18 = (ClientboundDisguisedChatPacket)obj2;
                Bound bound2 = obj18.chatType();
                Component component5 = obj18.message();
                Component component6 = bound2.decorate(component5);
                BackgroundClientManager.Bot bot3 = ((BackgroundClientManager$Parked)obj).bot1;
                String string3 = component6.getString();
                BackgroundClientManager.Bot.logImpl(bot3, string3);
                UiComponent4.receive(((BackgroundClientManager$Parked)obj).bot1, component6);
                break;
            case 9:
                Component obj19 = ((ClientboundTabListPacket)obj2).header();
                ((BackgroundClientManager$Parked)obj).state13 = obj19;
                break;
            case 10:
                Type event = ((ClientboundGameEventPacket)obj2).getEvent();
                Type winGame = ClientboundGameEventPacket.WIN_GAME;
                if (event != winGame) {
                    Type demoEvent = ClientboundGameEventPacket.DEMO_EVENT;
                    if (event != demoEvent) {
                        return false;
                    }
                }

                return true;
            case 11:
                ClientboundSoundPacket obj20 = (ClientboundSoundPacket)obj2;
                break;
            case 12:
                ClientboundSoundEntityPacket obj21 = (ClientboundSoundEntityPacket)obj2;
                break;
            case 13:
                ClientboundStopSoundPacket obj22 = (ClientboundStopSoundPacket)obj2;
                break;
            case 14:
                ClientboundLevelParticlesPacket obj23 = (ClientboundLevelParticlesPacket)obj2;
                break;
            case 15:
                ClientboundLevelEventPacket obj24 = (ClientboundLevelEventPacket)obj2;
                break;
            case 16:
                ClientboundBlockDestructionPacket obj25 = (ClientboundBlockDestructionPacket)obj2;
                break;
            case 17:
                ClientboundExplodePacket obj26 = (ClientboundExplodePacket)obj2;
                if (((BackgroundClientManager$Parked)obj).player1 != null) {
                    Optional obj27 = obj26.playerKnockback();
                    LocalPlayer player = ((BackgroundClientManager$Parked)obj).player1;
                    Objects.requireNonNull(player);
                    Consumer consumer = resolveConsumer9(player);
                    obj27.ifPresent(consumer);
                }
                break;
            case 18:
                ClientboundEntityEventPacket obj28 = (ClientboundEntityEventPacket)obj2;
                break;
            case 19:
                ClientboundHurtAnimationPacket obj29 = (ClientboundHurtAnimationPacket)obj2;
                break;
            case 20:
                ClientboundDamageEventPacket obj30 = (ClientboundDamageEventPacket)obj2;
                break;
            case 21:
                ClientboundTakeItemEntityPacket obj31 = (ClientboundTakeItemEntityPacket)obj2;
                break;
            case 22:
                ClientboundSetTitleTextPacket obj32 = (ClientboundSetTitleTextPacket)obj2;
                break;
            case 23:
                ClientboundSetSubtitleTextPacket obj33 = (ClientboundSetSubtitleTextPacket)obj2;
                break;
            case 24:
                ClientboundSetActionBarTextPacket obj34 = (ClientboundSetActionBarTextPacket)obj2;
                break;
            case 25:
                ClientboundSetTitlesAnimationPacket obj35 = (ClientboundSetTitlesAnimationPacket)obj2;
                break;
            case 26:
                ClientboundClearTitlesPacket obj36 = (ClientboundClearTitlesPacket)obj2;
                break;
            case 27:
                ClientboundBossEventPacket obj37 = (ClientboundBossEventPacket)obj2;
                ((BackgroundClientManager$Parked)obj).bossHealthOverlay.update(obj37);
                break;
            case 28:
                ClientboundSetCameraPacket obj38 = (ClientboundSetCameraPacket)obj2;
                break;
            case 29:
                ClientboundSetChunkCacheRadiusPacket obj39 = (ClientboundSetChunkCacheRadiusPacket)obj2;
                break;
            case 30:
                ClientboundUpdateAdvancementsPacket obj40 = (ClientboundUpdateAdvancementsPacket)obj2;
                break;
            case 31:
                ClientboundRecipeBookAddPacket obj41 = (ClientboundRecipeBookAddPacket)obj2;
                break;
            case 32:
                ClientboundOpenSignEditorPacket obj42 = (ClientboundOpenSignEditorPacket)obj2;
                break;
            case 33:
                ClientboundOpenBookPacket obj43 = (ClientboundOpenBookPacket)obj2;
                break;
            case 34:
                ClientboundContainerClosePacket obj44 = (ClientboundContainerClosePacket)obj2;
                if (((BackgroundClientManager$Parked)obj).player1 != null) {
                    AbstractContainerMenu containerMenu = ((BackgroundClientManager$Parked)obj).player1.containerMenu;
                    InventoryMenu inventoryMenu = ((BackgroundClientManager$Parked)obj).player1.inventoryMenu;
                    if (containerMenu != inventoryMenu) {
                        int containerId3 = ((BackgroundClientManager$Parked)obj).player1.containerMenu.containerId;
                        int containerId4 = obj44.getContainerId();
                        if (containerId3 == containerId4) {
                            AbstractContainerMenu containerMenu2 = ((BackgroundClientManager$Parked)obj).player1.containerMenu;
                            LocalPlayer player2 = ((BackgroundClientManager$Parked)obj).player1;
                            containerMenu2.removed(player2);
                            LocalPlayer player3 = ((BackgroundClientManager$Parked)obj).player1;
                            InventoryMenu containerMenu3 = ((BackgroundClientManager$Parked)obj).player1.inventoryMenu;
                            player3.containerMenu = containerMenu3;
                        }
                    }
                }
                break;
            case 35:
                ClientboundDeleteChatPacket obj45 = (ClientboundDeleteChatPacket)obj2;
                break;
            case 36:
                ClientboundShowDialogPacket obj46 = (ClientboundShowDialogPacket)obj2;
                break;
            case 37:
                ClientboundClearDialogPacket obj47 = (ClientboundClearDialogPacket)obj2;
                break;
            case 38:
                ClientboundResourcePackPopPacket obj48 = (ClientboundResourcePackPopPacket)obj2;
                break;
            default:
                return false;
        }

        return true;
    }

    public static void execStep83(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener clientPacketListener2 = ((BackgroundClientManager$Parked)obj).clientPacketListener1;
        ClientCommonPacketListenerImplAccessor clientCommonPacketListenerImplAccessor = (ClientCommonPacketListenerImplAccessor)clientPacketListener2;
        ((BackgroundClientManager$Parked)obj).enabled6 = false;

        try {
            Connection obj5 = ((BackgroundClientManager$Parked)obj3).connection1;
            GameProfile localGameProfile = clientPacketListener2.getLocalGameProfile();
            WorldSessionTelemetryManager worldSessionTelemetryManager = clientCommonPacketListenerImplAccessor.veylance$telemetryManager();
            Frozen frozen = ((BackgroundClientManager$Parked)obj3).frozen1;
            FeatureFlagSet featureFlagSet = clientPacketListener2.enabledFeatures();
            String str = clientPacketListener2.serverBrand();
            ServerData serverData = clientPacketListener2.getServerData();
            Screen screen = clientCommonPacketListenerImplAccessor.veylance$postDisconnectScreen();
            Map map = clientCommonPacketListenerImplAccessor.veylance$serverCookies();
            Map map2 = clientCommonPacketListenerImplAccessor.veylance$customReportDetails();
            ServerLinks serverLinks2 = clientPacketListener2.serverLinks();
            Map map3 = Map.of();
            CommonListenerCookie commonListenerCookie = new CommonListenerCookie(
                (LevelLoadTracker)null, localGameProfile, worldSessionTelemetryManager, frozen, featureFlagSet, str, serverData, screen, map, (State)null, map2, serverLinks2, map3, true
            );
            ClientPacketListener clientPacketListener = new ClientPacketListener(minecraft, obj5, commonListenerCookie);
            minecraft.player = (LocalPlayer)null;
            clientPacketListener.handleLogin((ClientboundLoginPacket)obj4);
            ((BackgroundClientManager$Parked)obj3).clientPacketListener1 = clientPacketListener;
        } catch (Throwable failure) {
            String obj6 = ((BackgroundClientManager$Parked)obj).bot1.label1;
            String str2 = String.valueOf(failure);
            BackgroundClientManager.trace((obj6 + " could not log in on the new server in the background: " + str2));
            BackgroundClientManager.execStep22(obj, obj2, false);
            return;
        }

        ((BackgroundClientManager$Parked)obj).state13 = null;
        ((BackgroundClientManager$Parked)obj).bossHealthOverlay.reset();
        ((BackgroundClientManager$Parked)obj).count14 = 0;
        ((BackgroundClientManager$Parked)obj).enabled7 = true;
        String str3 = ((BackgroundClientManager$Parked)obj).bot1.label1;
        String str4 = String.valueOf(minecraft.level.dimension().identifier());
        BackgroundClientManager.trace((str3 + " logged in on the new server in " + str4));
    }

    public static boolean evalCheck325(Object obj) {
        Object obj2 = obj;

        for (Object obj3 : ((BackgroundClientManager$Parked)obj).entries1) {
            ClientModule obj4 = (ClientModule)obj3;
            if (evalCheck65(obj2, obj4) && ((BackgroundModule)obj4).opensContainer()) {
                return true;
            }
        }

        return false;
    }

    public static void execStep925(Object obj) {
        ((BackgroundClientManager$Parked)obj).enabled6 = true;
        ((BackgroundClientManager$Parked)obj).enabled7 = false;
        BackgroundClientManager.trace(
            ((((BackgroundClientManager$Parked)obj).bot1.label1) + " is moved to another server, following it in the background")
        );
        Connection connection = ((BackgroundClientManager$Parked)obj).connection1;
        ProtocolInfo clientbound = ConfigurationProtocols.CLIENTBOUND;
        ClientConfigurationPacketListener clientConfigurationPacketListener = ((BackgroundClientManager$Parked)obj).clientConfigurationPacketListener1;
        connection.setupInboundProtocol(clientbound, clientConfigurationPacketListener);
        Connection connection2 = ((BackgroundClientManager$Parked)obj).connection1;
        ServerboundConfigurationAcknowledgedPacket instance = ServerboundConfigurationAcknowledgedPacket.INSTANCE;
        connection2.send(instance);
        Connection connection3 = ((BackgroundClientManager$Parked)obj).connection1;
        ProtocolInfo serverbound = ConfigurationProtocols.SERVERBOUND;
        connection3.setupOutboundProtocol(serverbound);
    }

    private static int runStep391(Packet packet, int i) {
        if (packet == null) {
            return -1;
        } else if (i <= 0 && packet instanceof ClientboundKeepAlivePacket) {
            return 0;
        } else if (i <= 1 && packet instanceof ClientboundDisconnectPacket) {
            return 1;
        } else {
            return i <= 2 && packet instanceof ClientboundTransferPacket ? 2 : 3;
        }
    }

    private static int runStep392(Packet packet, int i) {
        if (packet == null) {
            return -1;
        } else if (i <= 0 && packet instanceof ClientboundKeepAlivePacket) {
            return 0;
        } else if (i <= 1 && packet instanceof ClientboundDisconnectPacket) {
            return 1;
        } else if (i <= 2 && packet instanceof ClientboundPingPacket) {
            return 2;
        } else if (i <= 3 && packet instanceof ClientboundSelectKnownPacks) {
            return 3;
        } else if (i <= 4 && packet instanceof ClientboundCodeOfConductPacket) {
            return 4;
        } else if (i <= 5 && packet instanceof ClientboundResourcePackPushPacket) {
            return 5;
        } else if (i <= 6 && packet instanceof ClientboundCookieRequestPacket) {
            return 6;
        } else if (i <= 7 && packet instanceof ClientboundTransferPacket) {
            return 7;
        } else {
            return i <= 8 && packet instanceof ClientboundFinishConfigurationPacket ? 8 : 9;
        }
    }

    private static int runStep393(Packet packet, int i) {
        if (packet == null) {
            return -1;
        } else if (i <= 0 && packet instanceof ClientboundStartConfigurationPacket) {
            return 0;
        } else if (i <= 1 && packet instanceof ClientboundLoginPacket) {
            return 1;
        } else if (i <= 2 && packet instanceof ClientboundOpenScreenPacket) {
            return 2;
        } else if (i <= 3 && packet instanceof ClientboundMountScreenOpenPacket) {
            return 3;
        } else if (i <= 4 && packet instanceof ClientboundPlayerCombatKillPacket) {
            return 4;
        } else if (i <= 5 && packet instanceof ClientboundResourcePackPushPacket) {
            return 5;
        } else if (i <= 6 && packet instanceof ClientboundSystemChatPacket) {
            return 6;
        } else if (i <= 7 && packet instanceof ClientboundPlayerChatPacket) {
            return 7;
        } else if (i <= 8 && packet instanceof ClientboundDisguisedChatPacket) {
            return 8;
        } else if (i <= 9 && packet instanceof ClientboundTabListPacket) {
            return 9;
        } else if (i <= 10 && packet instanceof ClientboundGameEventPacket) {
            return 10;
        } else if (i <= 11 && packet instanceof ClientboundSoundPacket) {
            return 11;
        } else if (i <= 12 && packet instanceof ClientboundSoundEntityPacket) {
            return 12;
        } else if (i <= 13 && packet instanceof ClientboundStopSoundPacket) {
            return 13;
        } else if (i <= 14 && packet instanceof ClientboundLevelParticlesPacket) {
            return 14;
        } else if (i <= 15 && packet instanceof ClientboundLevelEventPacket) {
            return 15;
        } else if (i <= 16 && packet instanceof ClientboundBlockDestructionPacket) {
            return 16;
        } else if (i <= 17 && packet instanceof ClientboundExplodePacket) {
            return 17;
        } else if (i <= 18 && packet instanceof ClientboundEntityEventPacket) {
            return 18;
        } else if (i <= 19 && packet instanceof ClientboundHurtAnimationPacket) {
            return 19;
        } else if (i <= 20 && packet instanceof ClientboundDamageEventPacket) {
            return 20;
        } else if (i <= 21 && packet instanceof ClientboundTakeItemEntityPacket) {
            return 21;
        } else if (i <= 22 && packet instanceof ClientboundSetTitleTextPacket) {
            return 22;
        } else if (i <= 23 && packet instanceof ClientboundSetSubtitleTextPacket) {
            return 23;
        } else if (i <= 24 && packet instanceof ClientboundSetActionBarTextPacket) {
            return 24;
        } else if (i <= 25 && packet instanceof ClientboundSetTitlesAnimationPacket) {
            return 25;
        } else if (i <= 26 && packet instanceof ClientboundClearTitlesPacket) {
            return 26;
        } else if (i <= 27 && packet instanceof ClientboundBossEventPacket) {
            return 27;
        } else if (i <= 28 && packet instanceof ClientboundSetCameraPacket) {
            return 28;
        } else if (i <= 29 && packet instanceof ClientboundSetChunkCacheRadiusPacket) {
            return 29;
        } else if (i <= 30 && packet instanceof ClientboundUpdateAdvancementsPacket) {
            return 30;
        } else if (i <= 31 && packet instanceof ClientboundRecipeBookAddPacket) {
            return 31;
        } else if (i <= 32 && packet instanceof ClientboundOpenSignEditorPacket) {
            return 32;
        } else if (i <= 33 && packet instanceof ClientboundOpenBookPacket) {
            return 33;
        } else if (i <= 34 && packet instanceof ClientboundContainerClosePacket) {
            return 34;
        } else if (i <= 35 && packet instanceof ClientboundDeleteChatPacket) {
            return 35;
        } else if (i <= 36 && packet instanceof ClientboundShowDialogPacket) {
            return 36;
        } else if (i <= 37 && packet instanceof ClientboundClearDialogPacket) {
            return 37;
        } else {
            return i <= 38 && packet instanceof ClientboundResourcePackPopPacket ? 38 : 39;
        }
    }

    public static Consumer<Vec3> makeReturn476(LocalPlayer player) {
        return (_p0) -> { player.addDeltaMovement((Vec3)_p0); };
    }

}
