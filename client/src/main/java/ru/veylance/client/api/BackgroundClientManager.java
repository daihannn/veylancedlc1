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

public final class BackgroundClientManager {
    private static final Object state15;
    public static final BackgroundClientManager INSTANCE;
    private final List entries3;
    private final Set tracked1;
    private final Map table;
    private final Set tracked2;
    private BackgroundClientManager.Mode mode1;
    private boolean enabled8;
    private boolean enabled9;
    private volatile Object state16;
    private volatile String label8;
    private boolean enabled10;
    private final Set tracked3;
    private int count15;
    private boolean enabled11;
    public static volatile boolean enabled12;
    private final Map table2;
    private volatile Object state17;
    private final Map table3;
    private boolean enabled13;
    private BackgroundClientManager.Phase phase1;
    private Object state18;
    private Object state19;
    private Object state20;
    private String label9;
    private int count16;
    private boolean enabled14;
    private int count17;

    private BackgroundClientManager() {
        this.entries3 = new CopyOnWriteArrayList();
        KeySetView keySetView = ConcurrentHashMap.newKeySet();
        this.tracked1 = keySetView;
        this.table = new ConcurrentHashMap();
        KeySetView keySetView2 = ConcurrentHashMap.newKeySet();
        this.tracked2 = keySetView2;
        this.mode1 = BackgroundClientManager.Mode.ROUND;
        this.enabled8 = true;
        this.enabled9 = true;
        this.label8 = "";
        KeySetView keySetView3 = ConcurrentHashMap.newKeySet();
        this.tracked3 = keySetView3;
        this.table2 = new ConcurrentHashMap();
        this.table3 = new ConcurrentHashMap();
        this.phase1 = BackgroundClientManager.Phase.NONE;
        this.label9 = "";
    }

    public static boolean hasMatch2(Object obj) {
        return INSTANCE.tracked1.contains(obj);
        }

    public List bots() {
        return (List)botsImpl(this);
    }

    public BackgroundClientManager.Mode mode() {
        return (BackgroundClientManager.Mode)modeImpl(this);
    }

    public void process10(BackgroundClientManager.Mode var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        execStep480(obj);
        ((BackgroundClientManager)obj).mode1 = (BackgroundClientManager.Mode)obj2;
        execStep797(obj);
        }

    public boolean check3() {
        Object obj = this;
        execStep480(obj);
        return ((BackgroundClientManager)obj).enabled8;
        }

    public void process8(boolean flag) {
        Object obj = this;
        execStep480(obj);
        ((BackgroundClientManager)obj).enabled8 = flag;
        execStep797(obj);
        }

    public boolean keepOnLeave() {
        Object instance = this;
        execStep480(instance);
        return ((BackgroundClientManager)instance).enabled9;
        }

    public void process9(boolean flag) {
        Object obj = this;
        execStep480(obj);
        ((BackgroundClientManager)obj).enabled9 = flag;
        execStep797(obj);
        }

    public static boolean hasMatch(Object obj) {
        return INSTANCE.tracked3.contains(obj);
        }

    public void process6() {
        Object obj = this;
        Object obj2 = obj;
        boolean flag = ((BackgroundClientManager)obj).enabled10;
        boolean flag2 = flag;
        ((BackgroundClientManager)obj).enabled10 = true;

        try {
            if (!flag2) {
                execStep672(obj2);
            }

            execStep402(obj2);
        } catch (Throwable failure) {
            ((BackgroundClientManager)obj).enabled10 = flag;
            throw Exceptions.rethrow(failure);
        }

        ((BackgroundClientManager)obj).enabled10 = flag;


        }

    public void process7(Runnable var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = obj;
        Object obj4 = obj2;
        ((BackgroundClientManager)obj).enabled10 = true;

        try {
            execStep672(obj3);
            ((Runnable)obj4).run();
        } catch (Throwable failure) {
            ((BackgroundClientManager)obj).enabled10 = false;
            throw Exceptions.rethrow(failure);
        }

        ((BackgroundClientManager)obj).enabled10 = false;


        }

    public void apply1() {
        execStep402(this);
    }

    public void release(String str) {
        releaseImpl(this, str);
    }

    public long online() {
        Object instance = this;
        Stream stream2 = ((List)botsImpl(instance)).stream();
        Predicate pred = resolvePredicate202();
        return stream2.filter(pred).count();
        }

    public List add(String str) {
        return (List)addImpl(this, str);
    }

    public BackgroundClientManager.Bot resolveBot2(String str) {
        return (BackgroundClientManager.Bot)resolveObject386(this, str);
    }

    public void remove(BackgroundClientManager.Bot bot) {
        removeImpl(this, bot);
    }

    public void process11(BackgroundClientManager.Bot var1_arg, ProxyManager.Proxy var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4;
        if (obj3 == null) {
            obj4 = "";
        } else {
            obj4 = keyImpl(obj3);
        }

        ((BackgroundClientManager.Bot)obj2).label2 = (String)obj4;
        execStep797(obj);
        }

    public static String key(ProxyManager.Proxy proxy) {
        return (String)keyImpl(proxy);
    }

    public ProxyManager.Proxy resolveProxy(BackgroundClientManager.Bot bot) {
        return (ProxyManager.Proxy)resolveObject509(this, bot);
    }

    public int computeIndex3(ProxyManager.Proxy proxy) {
        return runStep177(this, proxy);
    }

    public ProxyConnectivityTest.Result result(ProxyManager.Proxy proxy) {
        return (ProxyConnectivityTest.Result)resultImpl(this, proxy);
    }

    public boolean hasMatch3(ProxyManager.Proxy var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Set set = ((BackgroundClientManager)obj).tracked2;
        Object keyResult = keyImpl(obj2);
        return set.contains(keyResult);
        }

    public void test(ProxyManager.Proxy proxy) {
        testImpl(this, proxy);
    }

    public void process12() {
        Object obj = this;
        Object obj2 = obj;

        for (Object obj3 : (List)ProxyManager.proxiesImpl(ProxyManager.INSTANCE)) {
            ProxyManager.Proxy obj4 = (ProxyManager.Proxy)obj3;
            testImpl(obj2, obj4);
        }
        }

    public long aliveProxies() {
        Object instance = this;
        Stream stream2 = ((List)ProxyManager.proxiesImpl(ProxyManager.INSTANCE)).stream();
        Predicate pred = resolvePredicate80((BackgroundClientManager)instance);
        return stream2.filter(pred).count();
        }

    public long computeKey() {
        Object obj = this;
        Object obj2 = obj;
        long l = 0L;
        long l2 = 0L;

        for (Object obj3 : (List)ProxyManager.proxiesImpl(ProxyManager.INSTANCE)) {
            ProxyManager.Proxy obj4 = (ProxyManager.Proxy)obj3;
            Object resultResult = resultImpl(obj2, obj4);
            if (resultResult != null
                && ProxyConnectivityTest.Result.runStep318(resultResult)
                && Long.compare(ProxyConnectivityTest.Result.millisImpl(resultResult), 0L) >= 0) {
                long millisResult = ProxyConnectivityTest.Result.millisImpl(resultResult);
                l += millisResult;
                l2++;
            }
        }

        int obj5 = Long.compare(l2, 0L);
        long l3;
        if (obj5 == 0) {
            l3 = -1L;
        } else {
            l3 = l / l2;
        }

        return l3;
        }

    public int computeIndex4(String var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = obj;
        if (obj2 == null) {
            return 0;
        }

        int obj4 = ProxyManager.selectedIndexImpl(ProxyManager.INSTANCE);
        int i = 0;
        String[] strings = ((String)obj2).split("[\r\n,; ]+");
        int length = Array.getLength(strings);

        for (int i2 = 0; i2 < length; i2++) {
            String obj5 = strings[i2].trim();
            if (!obj5.isEmpty()) {
                Locale root = Locale.ROOT;
                String str = obj5.toLowerCase(root);
                boolean flag = str.startsWith("http");
                ProxyManager.Type type;
                if (flag) {
                    type = ProxyManager.Type.HTTP;
                } else if (str.startsWith("socks4")) {
                    type = ProxyManager.Type.SOCKS4;
                } else {
                    type = ProxyManager.Type.SOCKS5;
                }

                if (obj5.contains("://")) {
                    int obj6 = obj5.indexOf("://") + 3;
                    obj5 = obj5.substring(obj6);
                }

                Object obj7 = "";
                Object obj8 = "";
                int i3 = obj5.lastIndexOf(64);
                if (i3 >= 0) {
                    String obj9 = obj5.substring(0, i3);
                    int i4 = i3 + 1;
                    obj5 = obj5.substring(i4);
                    int i5 = obj9.indexOf(58);
                    if (i5 < 0) {
                        obj7 = obj9;
                    } else {
                        obj7 = obj9.substring(0, i5);
                    }

                    if (i5 < 0) {
                        obj8 = "";
                    } else {
                        int obj10 = i5 + 1;
                        obj8 = obj9.substring(obj10);
                    }
                } else {
                    String[] obj11 = obj5.split(":");
                    if (Array.getLength(obj11) == 4) {
                        Object obj12 = obj11[0];
                        Object obj13 = obj11[1];
                        obj5 = (obj12 + ":" + obj13);
                        obj7 = obj11[2];
                        obj8 = obj11[3];
                    }
                }

                ProxyManager.Proxy obj14 = ProxyManager.parse(type, obj5, (String)obj7, (String)obj8);
                if (obj14 != null) {
                    ProxyManager.addImpl(ProxyManager.INSTANCE, obj14);
                    testImpl(obj3, obj14);
                    i++;
                }
            }
        }

        if (obj4 >= 0) {
            ProxyManager.selectImpl(ProxyManager.INSTANCE, obj4);
        }

        return i;

        }

    public void process3() {
        Object obj = this;
        Object obj2 = obj;

        for (Object obj3 : (List)botsImpl(obj)) {
            BackgroundClientManager.Bot obj4 = (BackgroundClientManager.Bot)obj3;
            connectImpl(obj2, obj4);
        }
        }

    public void process5() {
        execStep672(this);
    }

    public String connect(BackgroundClientManager.Bot bot) {
        return (String)connectImpl(this, bot);
    }

    public void process4(BackgroundClientManager.Bot bot) {
        execStep490(this, bot);
    }

    public void reconnect(BackgroundClientManager.Bot var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        BackgroundClientManager.State state = ((BackgroundClientManager.Bot)obj).state11;
        BackgroundClientManager.State controlled = BackgroundClientManager.State.CONTROLLED;
        if (state != controlled) {
            Object obj2 = ((BackgroundClientManager.Bot)obj).state12;
            if (obj2 != null) {
                ((BackgroundClientManager)instance).tracked3.remove(obj2);
            }

            if (obj2 != null && ((Connection)obj2).isConnected()) {
                MutableComponent obj3 = Component.literal("Reconnect");
                ((Connection)obj2).disconnect(obj3);
            }

            ((BackgroundClientManager.Bot)obj).state12 = null;
            if (obj2 != null) {
                ((BackgroundClientManager)instance).tracked1.remove(obj2);
            }

            BackgroundClientManager.State offline = BackgroundClientManager.State.OFFLINE;
            ((BackgroundClientManager.Bot)obj).state11 = offline;
            connectImpl(instance, obj);
        }
        }

    public void update1(Minecraft mc) {
        execStep549(this, mc);
    }

    public int computeIndex5(BackgroundClientManager.Bot var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        int i = (((BackgroundClientManager.Bot)obj2).count10 + 19) / 20;
        return Math.max(0, i);
        }

    public static boolean check6() {
        return enabled12 && Minecraft.getInstance().isSameThread();
        }

    public static void trace(String str) {
        traceImpl(str);
    }

    private static void notice(String var0_arg) {
        Object obj = var0_arg;
        Minecraft minecraft = Minecraft.getInstance();
        Runnable task = resolveRunnable162(minecraft, (String)obj);
        minecraft.execute(task);
        }

    public boolean check5(Object obj) {
        return runStep226(this, obj);
    }

    public boolean check4(BackgroundClientManager.Bot bot) {
        return runStep249(this, bot);
    }

    public ClientModule resolveClientModule2(Object obj, Class clazz) {
        return (ClientModule)resolveObject570(this, obj, clazz);
    }

    public ClientModule resolveClientModule(Class var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = ((BackgroundClientManager)obj).state17;
        Object obj4;
        if (obj3 == null) {
            obj4 = null;
        } else {
            obj4 = BackgroundClientManager$Parked.runImpl(obj3, obj2);
        }

        return (ClientModule)(obj4);
        }

    public Component resolveComponent() {
        return (Component)resolveObject108(this);
    }

    public BossHealthOverlay resolveBossHealthOverlay(Object obj) {
        return (BossHealthOverlay)resolveObject95(this, obj);
    }

    public BackgroundClientManager.Bot resolveBot() {
        Object obj = this;
        BackgroundClientManager.Phase phase = ((BackgroundClientManager)obj).phase1;
        BackgroundClientManager.Phase none = BackgroundClientManager.Phase.NONE;
        Object obj2;
        if (phase == none) {
            obj2 = null;
        } else {
            obj2 = ((BackgroundClientManager)obj).state18;
        }

        return (BackgroundClientManager.Bot)(obj2);
        }

    public String resolveLabel2() {
        Object obj = this;
        return (String)(((BackgroundClientManager)obj).label9);
        }

    public String resolveLabel(BackgroundClientManager.Bot bot) {
        return (String)resolveObject59(this, bot);
    }

    public void back() {
        backImpl(this);
    }

    public boolean resume(Minecraft mc, ServerData serverData) {
        return resumeImpl(this, mc, serverData);
    }

    public void send(BackgroundClientManager.Bot bot, String str) {
        sendImpl(this, bot, str);
    }

    public int computeIndex6(String var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = obj;
        Object obj4 = obj2;
        int i = 0;

        for (Object obj5 : (List)botsImpl(obj)) {
            BackgroundClientManager.Bot obj6 = (BackgroundClientManager.Bot)obj5;
            BackgroundClientManager.State state = obj6.state11;
            BackgroundClientManager.State online = BackgroundClientManager.State.ONLINE;
            if (state == online) {
                sendImpl(obj3, obj6, obj4);
                i++;
            }
        }

        return i;
        }

    private void lmb_unpark_0(BackgroundClientManager$Parked var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        execStep869(obj, obj2);
        }

    private static void lmb_notice_0(Minecraft var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        if (((Minecraft)obj).gui != null && ((Minecraft)obj).gui.hud != null) {
            ChatComponent chat = ((Minecraft)obj).gui.hud.getChat();
            MutableComponent component = Component.literal((String)obj2);
            chat.addClientSystemMessage(component);
        }
        }

    private void lmb_rejoin_0(BackgroundClientManager.Bot var1_arg, String var2_arg, Frozen var3_arg, ProxyManager.Proxy var4_arg, boolean flag) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = var4_arg;
        execStep207(obj, obj2, obj3, obj4, obj5, flag);
        }

    private void lmb_connect_0(BackgroundClientManager.Bot var1_arg, ServerData var2_arg, Frozen var3_arg, ProxyManager.Proxy var4_arg, boolean flag) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = var4_arg;
        String ip = ((ServerData)obj3).ip;
        execStep207(obj, obj2, ip, obj4, obj5, flag);
        }

    private boolean lmb_aliveProxies_0(ProxyManager.Proxy var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object resultResult = resultImpl(obj, obj2);
        return resultResult != null && ProxyConnectivityTest.Result.runStep318(resultResult);
        }

    private void lmb_test_0(String var1_arg, ProxyConnectivityTest.Result var2_arg, Throwable var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = obj3;
        Map map = ((BackgroundClientManager)obj).table;
        if (obj3 == null) {
            obj5 = new ProxyConnectivityTest.Result(false, "Ошибка проверки", -1L);
        }

        map.put(obj2, obj5);
        ((BackgroundClientManager)obj).tracked2.remove(obj2);
        }

    private static boolean lmb_online_0(BackgroundClientManager.Bot var0_arg) {
        Object obj = var0_arg;
        BackgroundClientManager.State state = ((BackgroundClientManager.Bot)obj).state11;
        BackgroundClientManager.State online = BackgroundClientManager.State.ONLINE;
        return state == online;
        }

    private static Predicate<BackgroundClientManager.Bot> resolvePredicate202() {
        return ((Predicate)((_p0) -> BackgroundClientManager.readValue542((BackgroundClientManager.Bot)_p0)));
    }

    private static BiConsumer<ProxyConnectivityTest.Result, Throwable> resolveBiConsumer2(BackgroundClientManager backgroundClientManager, String str) {
        return makeReturn284(backgroundClientManager, str);
    }

    private static Predicate<ProxyManager.Proxy> resolvePredicate80(BackgroundClientManager backgroundClientManager) {
        return makeReturn285(backgroundClientManager);
    }

    private static Runnable resolveRunnable142(
        BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot, ServerData serverData, Frozen frozen, ProxyManager.Proxy proxy, boolean flag
    ) {
        return makeReturn286(backgroundClientManager, bot, serverData, frozen, proxy, flag);
    }

    private static Function<ResolvedServerAddress, InetSocketAddress> resolveFunction46() {
        return ((Function)((_p0) -> ((ResolvedServerAddress)_p0).asInetSocketAddress()));
    }

    private static Runnable resolveRunnable235(BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot, String str, Frozen frozen, ProxyManager.Proxy proxy, boolean flag) {
        return makeReturn287(backgroundClientManager, bot, str, frozen, proxy, flag);
    }

    private static Runnable resolveRunnable162(Minecraft mc, String str) {
        return makeReturn288(mc, str);
    }

    private static Runnable resolveRunnable219(BackgroundClientManager backgroundClientManager, BackgroundClientManager$Parked parked) {
        return makeReturn289(backgroundClientManager, parked);
    }

    public static Object readValue958() {
        return state15;
    }

    public static Object addImpl(Object instance, Object obj) {
        Object obj2 = instance;
        execStep480(instance);
        ArrayList list = new ArrayList();
        String[] strings = ((String)obj).split("[,;\\s]+");
        int length = Array.getLength(strings);

        for (int i = 0; i < length; i++) {
            String obj3 = strings[i].trim();
            if (!obj3.isEmpty()) {
                StringBuilder stringBuilder = new StringBuilder();
                char[] chars = obj3.toCharArray();
                int length2 = Array.getLength(chars);

                for (int i2 = 0; i2 < length2; i2++) {
                    char obj4 = chars[i2];
                    if (obj4 == '#') {
                        int obj5 = ThreadLocalRandom.current().nextInt(10);
                        obj4 = (char)(48 + obj5);
                    }

                    stringBuilder.append(obj4);
                }

                String obj6 = stringBuilder.toString();
                if (obj6.matches("[A-Za-z0-9_]{3,16}") && resolveObject386(obj2, obj6) == null) {
                    BackgroundClientManager.Bot bot = new BackgroundClientManager.Bot(obj6);
                    Object obj7 = resolveObject104(obj2);
                    bot.label2 = (String)obj7;
                    ((BackgroundClientManager)obj2).entries3.add(bot);
                    list.add(bot);
                }
            }
        }

        if (!list.isEmpty()) {
            execStep797(obj2);
        }

        return list;

    }

    public static void backImpl(Object instance) {
        Minecraft obj = Minecraft.getInstance();
        Map map = ((BackgroundClientManager)instance).table2;
        Object obj2 = resolveObject618(((BackgroundClientManager)instance).label9);
        Object obj3 = map.get(obj2);
        BackgroundClientManager$Parked parked = (BackgroundClientManager$Parked)obj3;
        BackgroundClientManager.Bot bot;
        if (parked != null && !parked.enabled5) {
            bot = parked.bot1;
        } else {
            bot = null;
        }

        if (bot != null) {
            resolveObject59(instance, bot);
        } else {
            if (obj.player != null && obj.getConnection() != null) {
                String obj4 = ((BackgroundClientManager)instance).label9;
                obj2 = Component.literal(("Возвращаемся в " + obj4 + "…"));
                GenericMessageScreen genericMessageScreen = new GenericMessageScreen((Component)obj2);
                resolveObject74(instance, obj, genericMessageScreen);
            }

            if (((BackgroundClientManager)instance).state18 != null) {
                BackgroundClientManager.State obj5 = ((BackgroundClientManager.Bot)((BackgroundClientManager)instance).state18).state11;
                BackgroundClientManager.State controlled = BackgroundClientManager.State.CONTROLLED;
                if (obj5 == controlled) {
                    obj3 = ((BackgroundClientManager)instance).state18;
                    Object obj6 = ((BackgroundClientManager.Bot)((BackgroundClientManager)instance).state18).state12;
                    BackgroundClientManager.State state;
                    if (obj6 != null) {
                        state = BackgroundClientManager.State.ONLINE;
                    } else {
                        state = BackgroundClientManager.State.OFFLINE;
                    }

                    ((BackgroundClientManager.Bot)obj3).state11 = state;
                }
            }

            execStep384(instance);
            if (((BackgroundClientManager)instance).state19 == null) {
                BackgroundClientManager.Phase none = BackgroundClientManager.Phase.NONE;
                ((BackgroundClientManager)instance).phase1 = none;
                ((BackgroundClientManager)instance).state18 = null;
            } else {
                execStep527(instance, obj);
                BackgroundClientManager.Phase joiningSelf = BackgroundClientManager.Phase.JOINING_SELF;
                ((BackgroundClientManager)instance).phase1 = joiningSelf;
                ((BackgroundClientManager)instance).count16 = 0;
            }
        }
    }

    public static Object botsImpl(Object instance) {
        execStep480(instance);
        return Collections.unmodifiableList(((BackgroundClientManager)instance).entries3);
    }

    public static Object keyImpl(Object obj) {
        Object addressResult = ProxyManager.Proxy.addressImpl(obj);
        boolean login = ProxyManager.Proxy.hasLoginImpl(obj);
        String str;
        if (login) {
            Object userResult = ProxyManager.Proxy.userImpl(obj);
            str = ("@" + userResult);
        } else {
            str = "";
        }

        return ("" + addressResult + str);
    }

    public static Object modeImpl(Object instance) {
        execStep480(instance);
        return ((BackgroundClientManager)instance).mode1;
    }

    public static void releaseImpl(Object instance, Object obj) {
        Object obj2 = instance;
        Object obj3 = obj;

        for (Object obj4 : ((BackgroundClientManager)instance).entries3) {
            BackgroundClientManager.Bot obj5 = (BackgroundClientManager.Bot)obj4;
            Object obj6 = obj5.state12;
            if (obj6 != null && ((BackgroundClientManager)obj2).tracked3.contains(obj6) && obj5.label1.equalsIgnoreCase((String)obj3)) {
                execStep490(obj2, obj5);
            }
        }
    }

    public static void removeImpl(Object instance, Object obj) {
        BackgroundClientManager.State obj2 = ((BackgroundClientManager.Bot)obj).state11;
        BackgroundClientManager.State controlled = BackgroundClientManager.State.CONTROLLED;
        if (obj2 != controlled) {
            execStep490(instance, obj);
            ((BackgroundClientManager)instance).entries3.remove(obj);
            execStep797(instance);
        }
    }

    public static Object resultImpl(Object instance, Object obj) {
        Map obj2 = ((BackgroundClientManager)instance).table;
        Object keyResult = keyImpl(obj);
        Object obj3 = obj2.get(keyResult);
        return (ProxyConnectivityTest.Result)obj3;
    }

    public static boolean resumeImpl(Object instance, Object obj, Object obj2) {
        execStep480(instance);
        String name = ((Minecraft)obj).getUser().getName();
        Map map = ((BackgroundClientManager)instance).table2;
        Object obj3 = resolveObject618(name);
        Object obj4 = map.get(obj3);
        BackgroundClientManager$Parked parked = (BackgroundClientManager$Parked)obj4;
        if (parked != null && !parked.enabled5 && !parked.enabled6 && obj2 != null && ((Minecraft)obj).player == null) {
            String ip = parked.serverData1.ip;
            String ip2 = ((ServerData)obj2).ip;
            if (!ip.equalsIgnoreCase(ip2)) {
                releaseImpl(instance, name);
                return false;
            }

            AccountSwitchOverlay.start(name);
            execStep72(instance, obj, parked);
            if (!evalCheck367(instance, name)) {
                BackgroundClientManager.Phase obj5 = ((BackgroundClientManager)instance).phase1;
                BackgroundClientManager.Phase none = BackgroundClientManager.Phase.NONE;
                if (obj5 != none) {
                    return true;
                }
            }

            BackgroundClientManager.Phase none2 = BackgroundClientManager.Phase.NONE;
            ((BackgroundClientManager)instance).phase1 = none2;
            ((BackgroundClientManager)instance).state18 = null;
            ((BackgroundClientManager)instance).state20 = null;
            return true;
        } else {
            releaseImpl(instance, name);
            return false;
        }
    }

    public static void sendImpl(Object instance, Object obj, Object obj2) {
        Object obj3 = ((BackgroundClientManager.Bot)obj).state12;
        if (obj3 != null) {
            BackgroundClientManager.State obj4 = ((BackgroundClientManager.Bot)obj).state11;
            BackgroundClientManager.State online = BackgroundClientManager.State.ONLINE;
            if (obj4 == online && !((String)obj2).isBlank()) {
                String obj5 = ((String)obj2).trim();
                if (obj5.startsWith("/")) {
                    String obj6 = obj5.substring(1);
                    ServerboundChatCommandPacket serverboundChatCommandPacket = new ServerboundChatCommandPacket(obj6);
                    ((Connection)obj3).send(serverboundChatCommandPacket);
                } else {
                    Instant obj7 = Instant.now();
                    Optional opt = Optional.empty();
                    BitSet bitSet = new BitSet();
                    Update update = new Update(0, bitSet, (byte)0);
                    ServerboundChatPacket serverboundChatPacket = new ServerboundChatPacket(obj5, obj7, 0L, opt, update);
                    ((Connection)obj3).send(serverboundChatPacket);
                }

                return;
            }
        }
    }

    public static void traceImpl(Object obj) {
        Object obj2 = obj;

        try {
            Path obj3 = Minecraft.getInstance().gameDirectory.toPath().resolve("veylance-bots-trace.log");
            String str = String.valueOf(LocalTime.now().withNano(0));
            String str2 = System.lineSeparator();
            String str3 = (str + " " + obj2 + str2);
            Charset utf8 = StandardCharsets.UTF_8;
            OpenOption[] openOptionArr = new OpenOption[2];
            StandardOpenOption create = StandardOpenOption.CREATE;
            openOptionArr[0] = create;
            StandardOpenOption append = StandardOpenOption.APPEND;
            openOptionArr[1] = append;
            Files.writeString(obj3, str3, utf8, openOptionArr);
        } catch (Throwable failure) {
            if (!(failure instanceof Exception str)) {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static Object resolveObject95(Object obj, Object obj2) {
        Object obj3 = obj2;
        if (obj2 == null) {
            return null;
        }

        for (Object obj4 : ((BackgroundClientManager)obj).table2.values()) {
            BackgroundClientManager$Parked obj5 = (BackgroundClientManager$Parked)obj4;
            if (!obj5.enabled5 && obj5.player1 == obj3) {
                return obj5.bossHealthOverlay;
            }
        }

        return null;
    }

    public static int runStep177(Object obj, Object obj2) {
        Object keyResult = keyImpl(obj2);
        int i = 0;

        for (Object obj3 : (List)botsImpl(obj)) {
            if (((BackgroundClientManager.Bot)obj3).label2.equals(keyResult)) {
                i++;
            }
        }

        return i;
    }

    public static Object connectImpl(Object instance, Object obj) {
        BackgroundClientManager.State obj2 = ((BackgroundClientManager.Bot)obj).state11;
        BackgroundClientManager.State controlled = BackgroundClientManager.State.CONTROLLED;
        if (obj2 == controlled) {
            return "Вы сейчас играете за этого бота";
        }

        ((BackgroundClientManager.Bot)obj).enabled3 = true;
        BackgroundClientManager.State state = ((BackgroundClientManager.Bot)obj).state11;
        BackgroundClientManager.State connecting = BackgroundClientManager.State.CONNECTING;
        if (state != connecting) {
            BackgroundClientManager.State obj3 = ((BackgroundClientManager.Bot)obj).state11;
            BackgroundClientManager.State online = BackgroundClientManager.State.ONLINE;
            if (obj3 != online) {
                Minecraft minecraft = Minecraft.getInstance();
                ServerData currentServer = minecraft.getCurrentServer();
                ClientPacketListener connection = minecraft.getConnection();
                if (currentServer != null && connection != null && !minecraft.isLocalServer()) {
                    Frozen obj4 = connection.registryAccess();
                    Object obj5 = resolveObject509(instance, obj);
                    boolean flag = minecraft.options.useNativeTransport();
                    BackgroundClientManager.State connecting2 = BackgroundClientManager.State.CONNECTING;
                    ((BackgroundClientManager.Bot)obj).state11 = connecting2;
                    ((BackgroundClientManager.Bot)obj).label3 = "";
                    String ip = currentServer.ip;
                    ((BackgroundClientManager.Bot)obj).label4 = ip;
                    ((BackgroundClientManager.Bot)obj).enabled4 = false;
                    Runnable task = resolveRunnable142(
                        (BackgroundClientManager)instance, (BackgroundClientManager.Bot)obj, currentServer, obj4, (ProxyManager.Proxy)obj5, flag
                    );
                    String str = ((BackgroundClientManager.Bot)obj).label1;
                    String str2 = ("Veylance bot " + str);
                    Thread thread = new Thread(task, str2);
                    thread.setDaemon(true);
                    thread.start();
                    return null;
                }

                ((BackgroundClientManager.Bot)obj).enabled3 = false;
                return "Зайдите на сервер — боты подключаются туда же";
            }
        }

        return null;
    }

    public static void execStep490(Object obj, Object obj2) {
        Object obj3 = obj2;
        BackgroundClientManager.State state = ((BackgroundClientManager.Bot)obj2).state11;
        BackgroundClientManager.State controlled = BackgroundClientManager.State.CONTROLLED;
        if (state != controlled) {
            if (((BackgroundClientManager.Bot)obj2).state12 != null) {
                Object obj4 = state15;
                String str = ((BackgroundClientManager.Bot)obj2).label1;
                Throwable throwable = new Throwable("caller");
                ((Logger)obj4).info("[NxPark] disconnect({}) requested", str, throwable);
            }

            if (((BackgroundClientManager.Bot)obj2).state12 != null) {
                String obj5 = ((BackgroundClientManager.Bot)obj2).label1;
                Object[] args = Arrays.copyOfRange(new Throwable().getStackTrace(), 1, 6);
                String str2 = Arrays.toString(args);
                traceImpl(("disconnect(" + obj5 + ") requested by " + str2));
            }

            Object obj6;
            synchronized (obj2) {
                ((BackgroundClientManager.Bot)obj3).enabled3 = false;
                obj6 = ((BackgroundClientManager.Bot)obj3).state12;
            }

            if (obj6 != null) {
                ((BackgroundClientManager)obj).tracked3.remove(obj6);
            }

            if (obj6 != null && ((Connection)obj6).isConnected()) {
                MutableComponent obj7 = Component.literal("Disconnected");
                ((Connection)obj6).disconnect(obj7);
            }

            BackgroundClientManager.State offline = BackgroundClientManager.State.OFFLINE;
            ((BackgroundClientManager.Bot)obj2).state11 = offline;
            ((BackgroundClientManager.Bot)obj2).label3 = "";
        }
    }

    public static void execStep672(Object obj) {
        Object obj2 = obj;

        for (Object obj3 : (List)botsImpl(obj)) {
            BackgroundClientManager.Bot obj4 = (BackgroundClientManager.Bot)obj3;
            execStep490(obj2, obj4);
        }
    }

    public static Object resolveObject59(Object obj, Object obj2) {
        Minecraft minecraft = Minecraft.getInstance();
        BackgroundClientManager.Phase phase = ((BackgroundClientManager)obj).phase1;
        BackgroundClientManager.Phase leavingToBot = BackgroundClientManager.Phase.LEAVING_TO_BOT;
        if (phase != leavingToBot) {
            BackgroundClientManager.Phase obj3 = ((BackgroundClientManager)obj).phase1;
            BackgroundClientManager.Phase joiningSelf = BackgroundClientManager.Phase.JOINING_SELF;
            if (obj3 != joiningSelf) {
                BackgroundClientManager.State obj4 = ((BackgroundClientManager.Bot)obj2).state11;
                BackgroundClientManager.State controlled = BackgroundClientManager.State.CONTROLLED;
                if (obj4 == controlled) {
                    return "Вы уже за ним";
                }

                Map obj5 = ((BackgroundClientManager)obj).table2;
                Object obj6 = resolveObject618(((BackgroundClientManager.Bot)obj2).label1);
                Object obj7 = obj5.get(obj6);
                BackgroundClientManager$Parked parked = (BackgroundClientManager$Parked)obj7;
                if (parked != null && parked.enabled5) {
                    parked = null;
                }

                if (parked != null && parked.enabled6) {
                    return "Аккаунт переходит на другой сервер, подождите пару секунд";
                }

                boolean obj8;
                if (minecraft.player != null && minecraft.getConnection() != null && minecraft.level != null) {
                    obj8 = true;
                } else {
                    obj8 = false;
                }

                if (!obj8 && parked == null) {
                    return "Зайдите на сервер";
                }

                if (obj8 && minecraft.isLocalServer()) {
                    return "Зайдите на сервер";
                }

                if (parked == null && ((BackgroundClientManager.Bot)obj2).enabled2) {
                    return "Это ваш аккаунт — он и так на сервере";
                }

                BackgroundClientManager.Phase obj9 = ((BackgroundClientManager)obj).phase1;
                BackgroundClientManager.Phase none = BackgroundClientManager.Phase.NONE;
                if (obj9 == none && obj8) {
                    String name = minecraft.getUser().getName();
                    ((BackgroundClientManager)obj).label9 = name;
                    Object obj10 = AccountManager.resolveObject272(AccountManager.INSTANCE);
                    ((BackgroundClientManager)obj).state20 = obj10;
                    ServerData currentServer = minecraft.getCurrentServer();
                    ((BackgroundClientManager)obj).state19 = currentServer;
                }

                if (obj8) {
                    String obj11 = ((BackgroundClientManager.Bot)obj2).label1;
                    MutableComponent component = Component.literal(("Переключаемся на " + obj11 + "…"));
                    GenericMessageScreen genericMessageScreen = new GenericMessageScreen(component);
                    if (resolveObject74(obj, minecraft, genericMessageScreen) == null) {
                        return "Не удалось оставить аккаунт на сервере";
                    }
                }

                if (((BackgroundClientManager)obj).state18 != null) {
                    BackgroundClientManager.State obj12 = ((BackgroundClientManager.Bot)((BackgroundClientManager)obj).state18).state11;
                    BackgroundClientManager.State controlled2 = BackgroundClientManager.State.CONTROLLED;
                    if (obj12 == controlled2) {
                        Object obj13 = ((BackgroundClientManager)obj).state18;
                        BackgroundClientManager.State online = BackgroundClientManager.State.ONLINE;
                        ((BackgroundClientManager.Bot)obj13).state11 = online;
                    }
                }

                if (parked != null) {
                    AccountSwitchOverlay.start(((BackgroundClientManager.Bot)obj2).label1);
                    execStep72(obj, minecraft, parked);
                    String str = ((BackgroundClientManager.Bot)obj2).label1;
                    if (evalCheck367(obj, str)) {
                        BackgroundClientManager.Phase none2 = BackgroundClientManager.Phase.NONE;
                        ((BackgroundClientManager)obj).phase1 = none2;
                        ((BackgroundClientManager)obj).state18 = null;
                        ((BackgroundClientManager)obj).state20 = null;
                    } else {
                        BackgroundClientManager.Phase playingBot = BackgroundClientManager.Phase.PLAYING_BOT;
                        ((BackgroundClientManager)obj).phase1 = playingBot;
                        ((BackgroundClientManager)obj).state18 = obj2;
                        ((BackgroundClientManager)obj).enabled14 = true;
                    }

                    return null;
                }

                if (((BackgroundClientManager)obj).state19 == null) {
                    return "Зайдите на сервер";
                }

                execStep490(obj, obj2);
                BackgroundClientManager.State controlled3 = BackgroundClientManager.State.CONTROLLED;
                ((BackgroundClientManager.Bot)obj2).state11 = controlled3;
                ((BackgroundClientManager)obj).state18 = obj2;
                BackgroundClientManager.Phase leavingToBot2 = BackgroundClientManager.Phase.LEAVING_TO_BOT;
                ((BackgroundClientManager)obj).phase1 = leavingToBot2;
                ((BackgroundClientManager)obj).count16 = 0;
                return null;
            }
        }

        return "Идёт переключение…";
    }

    public static Object resolveObject386(Object obj, Object obj2) {
        Object obj3 = obj2;

        for (Object obj4 : ((BackgroundClientManager)obj).entries3) {
            BackgroundClientManager.Bot obj5 = (BackgroundClientManager.Bot)obj4;
            boolean flag = obj5.label1.equalsIgnoreCase((String)obj3);
            if (flag) {
                return obj5;
            }
        }

        return null;
    }

    public static void execStep402(Object obj) {
        execStep480(obj);
        Minecraft minecraft = Minecraft.getInstance();
        MutableComponent component = Component.empty();
        GenericMessageScreen genericMessageScreen = new GenericMessageScreen(component);
        BackgroundClientManager.Phase phase = ((BackgroundClientManager)obj).phase1;
        BackgroundClientManager.Phase playingBot = BackgroundClientManager.Phase.PLAYING_BOT;
        if (phase == playingBot) {
            Object obj2 = ((BackgroundClientManager)obj).state18;
            ((BackgroundClientManager)obj).state18 = null;
            BackgroundClientManager.Phase none = BackgroundClientManager.Phase.NONE;
            ((BackgroundClientManager)obj).phase1 = none;
            if (obj2 != null) {
                Object obj3 = ((BackgroundClientManager.Bot)obj2).state12;
                if (obj3 != null) {
                    ((BackgroundClientManager)obj).tracked3.remove(obj3);
                    ((BackgroundClientManager)obj).tracked1.remove(obj3);
                }

                ((BackgroundClientManager.Bot)obj2).enabled3 = false;
                ((BackgroundClientManager.Bot)obj2).state12 = null;
                BackgroundClientManager.State offline = BackgroundClientManager.State.OFFLINE;
                ((BackgroundClientManager.Bot)obj2).state11 = offline;
                ((BackgroundClientManager.Bot)obj2).label3 = "";
                ((BackgroundClientManager.Bot)obj2).stamp3 = -1L;
                Map map = ((BackgroundClientManager)obj).table2;
                Object obj4 = resolveObject618(((BackgroundClientManager.Bot)obj2).label1);
                map.remove(obj4);
                BackgroundClientManager.Bot.logImpl(obj2, "§7Вы вышли через меню — аккаунт покинул сервер");
            }

            execStep384(obj);
        } else if (!((BackgroundClientManager)obj).enabled10
            && ((BackgroundClientManager)obj).enabled9
            && resolveObject74(obj, minecraft, genericMessageScreen) != null) {
            BackgroundClientManager.Phase obj5 = ((BackgroundClientManager)obj).phase1;
            BackgroundClientManager.Phase none2 = BackgroundClientManager.Phase.NONE;
            if (obj5 != none2) {
                ((BackgroundClientManager)obj).state18 = null;
                BackgroundClientManager.Phase none3 = BackgroundClientManager.Phase.NONE;
                ((BackgroundClientManager)obj).phase1 = none3;
            }
        }
    }

    public static boolean runStep249(Object obj, Object obj2) {
        Map obj3 = ((BackgroundClientManager)obj).table2;
        Object obj4 = resolveObject618(((BackgroundClientManager.Bot)obj2).label1);
        Object obj5 = obj3.get(obj4);
        BackgroundClientManager$Parked parked = (BackgroundClientManager$Parked)obj5;
        return parked != null && !parked.enabled5;
    }

    public static boolean runStep226(Object obj, Object obj2) {
        Object obj3 = obj2;
        if (obj2 == null) {
            return false;
        }

        for (Object obj4 : ((BackgroundClientManager)obj).table2.values()) {
            BackgroundClientManager$Parked obj5 = (BackgroundClientManager$Parked)obj4;
            if (!obj5.enabled5 && obj5.player1 == obj3) {
                return true;
            }
        }

        return false;
    }

    public static Object resolveObject108(Object obj) {
        Object obj2 = ((BackgroundClientManager)obj).state17;
        Object obj3;
        if (obj2 == null) {
            obj3 = null;
        } else {
            obj3 = ((BackgroundClientManager$Parked)obj2).state13;
        }

        return obj3;
    }

    public static Object resolveObject509(Object obj, Object obj2) {
        Object obj3 = obj2;
        if (((BackgroundClientManager.Bot)obj2).label2.isEmpty()) {
            return null;
        }

        for (Object obj4 : (List)ProxyManager.proxiesImpl(ProxyManager.INSTANCE)) {
            ProxyManager.Proxy obj5 = (ProxyManager.Proxy)obj4;
            Object keyResult = keyImpl(obj5);
            String str = ((BackgroundClientManager.Bot)obj3).label2;
            boolean flag = ((String)keyResult).equals(str);
            if (flag) {
                return obj5;
            }
        }

        return null;
    }

    public static Object resolveObject570(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        if (obj2 == null) {
            return null;
        }

        for (Object obj5 : ((BackgroundClientManager)obj).table2.values()) {
            BackgroundClientManager$Parked obj6 = (BackgroundClientManager$Parked)obj5;
            if (!obj6.enabled5 && obj6.player1 == obj4) {
                return BackgroundClientManager$Parked.runImpl(obj6, obj3);
            }
        }

        return null;
    }

    public static void testImpl(Object instance, Object obj) {
        Object keyResult = keyImpl(obj);
        if (((BackgroundClientManager)instance).tracked2.add(keyResult)) {
            CompletableFuture obj2 = ProxyConnectivityTest.test((ProxyManager.Proxy)obj);
            BiConsumer biConsumer = resolveBiConsumer2((BackgroundClientManager)instance, (String)keyResult);
            obj2.whenComplete(biConsumer);
        }
    }

    public static void execStep549(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        if (((BackgroundClientManager)obj).enabled11) {
            execStep920(obj, obj2);
            ClientPacketListener connection = ((Minecraft)obj2).getConnection();
            ServerData currentServer = ((Minecraft)obj2).getCurrentServer();
            if (connection != null && currentServer != null && !((Minecraft)obj2).isLocalServer()) {
                Frozen obj5 = connection.registryAccess();
                ((BackgroundClientManager)obj).state16 = obj5;
                String ip = currentServer.ip;
                ((BackgroundClientManager)obj).label8 = ip;
            }

            for (Object obj6 : ((BackgroundClientManager)obj).entries3) {
                BackgroundClientManager.Bot obj7 = (BackgroundClientManager.Bot)obj6;
                Object obj8 = obj7.state12;
                if (obj8 != null) {
                    if (((Connection)obj8).isConnected()) {
                        try {
                            ((Connection)obj8).tick();
                        } catch (Throwable failure) {
                            ((Logger)state15).debug("Bot tick failed", failure);
                        }

                        BackgroundClientManager.State obj9 = obj7.state11;
                        BackgroundClientManager.State online = BackgroundClientManager.State.ONLINE;
                        if (obj9 == online && obj7.enabled4 && !runStep249(obj3, obj7)) {
                            int obj10 = obj7.count11 + 1;
                            obj7.count11 = obj10;
                            if (obj10 >= 20) {
                                obj7.count11 = 0;
                                double d = obj7.coord;
                                double d2 = obj7.coord2;
                                double d3 = obj7.coord3;
                                float f = obj7.ratio5;
                                float f2 = obj7.ratio6;
                                PosRot posRot = new PosRot(d, d2, d3, f, f2, true, false);
                                ((Connection)obj8).send(posRot);
                            }
                        }
                    } else if (!((Connection)obj8).isConnecting()) {
                        Object obj11 = state15;
                        Object[] args = new Object[3];
                        String str = obj7.label1;
                        args[0] = str;
                        Boolean flag = obj7.enabled2;
                        args[1] = flag;
                        String str2 = obj7.label3;
                        args[2] = str2;
                        ((Logger)obj11).info("[NxPark] connection of {} closed (background={}, reason={})", args);
                        String str3 = obj7.label1;
                        boolean flag2 = obj7.enabled2;
                        String str4 = obj7.label3;
                        traceImpl(("connection of " + str3 + " closed (background=" + flag2 + ", reason=" + str4 + ")"));
                        ((Connection)obj8).handleDisconnection();
                        ((BackgroundClientManager)obj3).tracked1.remove(obj8);
                        ((BackgroundClientManager)obj3).tracked3.remove(obj8);
                        Map map = ((BackgroundClientManager)obj3).table2;
                        Object obj12 = resolveObject618(obj7.label1);
                        Object obj13 = map.get(obj12);
                        BackgroundClientManager$Parked parked = (BackgroundClientManager$Parked)obj13;
                        if (parked != null && parked.connection1 == obj8) {
                            Map obj14 = ((BackgroundClientManager)obj3).table2;
                            Object obj15 = resolveObject618(obj7.label1);
                            obj14.remove(obj15);
                        }

                        obj7.state12 = null;
                        if (obj7.enabled2) {
                            ((BackgroundClientManager)obj3).entries3.remove(obj7);
                        } else {
                            BackgroundClientManager.State obj16 = obj7.state11;
                            BackgroundClientManager.State kicked = BackgroundClientManager.State.KICKED;
                            if (obj16 != kicked) {
                                BackgroundClientManager.State obj17 = obj7.state11;
                                BackgroundClientManager.State controlled = BackgroundClientManager.State.CONTROLLED;
                                if (obj17 != controlled) {
                                    if (obj7.enabled3) {
                                        boolean empty = obj7.label3.isEmpty();
                                        String str5;
                                        if (empty) {
                                            str5 = "Соединение потеряно";
                                        } else {
                                            str5 = obj7.label3;
                                        }

                                        BackgroundClientManager.Bot.execStep943(obj3, obj7, str5);
                                    } else {
                                        BackgroundClientManager.State offline = BackgroundClientManager.State.OFFLINE;
                                        obj7.state11 = offline;
                                    }
                                }
                            }
                        }
                    }
                } else {
                    BackgroundClientManager.State obj18 = obj7.state11;
                    BackgroundClientManager.State kicked2 = BackgroundClientManager.State.KICKED;
                    if (obj18 == kicked2 && obj7.enabled3 && ((BackgroundClientManager)obj3).enabled8) {
                        int obj19 = obj7.count10 - 1;
                        obj7.count10 = obj19;
                        if (obj19 <= 0) {
                            execStep512(obj3, obj4, obj7);
                        }
                    }
                }
            }
        }
    }

    public static void writeValue886(String str) {
        notice(str);
    }

    public static void writeValue891(BackgroundClientManager backgroundClientManager, Object obj) {
        backgroundClientManager.state17 = obj;
    }

    public static void execStep72(Object obj, Object obj2, Object obj3) {
        Object obj4 = state15;
        Object[] args = new Object[3];
        String str = ((BackgroundClientManager$Parked)obj3).bot1.label1;
        args[0] = str;
        Boolean connected = ((BackgroundClientManager$Parked)obj3).connection1.isConnected();
        args[1] = connected;
        Integer i = ((BackgroundClientManager$Parked)obj3).concurrentLinkedQueue.size();
        args[2] = i;
        ((Logger)obj4).info("[NxPark] unparking {} (connected={}, queued={})", args);
        String str2 = ((BackgroundClientManager$Parked)obj3).bot1.label1;
        boolean connected2 = ((BackgroundClientManager$Parked)obj3).connection1.isConnected();
        int i2 = ((BackgroundClientManager$Parked)obj3).concurrentLinkedQueue.size();
        traceImpl(("unparking " + str2 + " (connected=" + connected2 + ", queued=" + i2 + ")"));
        Map map = ((BackgroundClientManager)obj).table2;
        Object obj5 = resolveObject618(((BackgroundClientManager$Parked)obj3).bot1.label1);
        map.remove(obj5);
        AccountManager instance = AccountManager.INSTANCE;
        AccountManager.SessionSnapshot sessionSnapshot = ((BackgroundClientManager$Parked)obj3).sessionSnapshot1;
        AccountManager.execStep269(instance, sessionSnapshot);
        ChatComponent.State state = ((Minecraft)obj2).gui.hud.getChat().storeState();
        ClientPacketListenerAccessor clientPacketListenerAccessor = (ClientPacketListenerAccessor)((BackgroundClientManager$Parked)obj3).clientPacketListener1;
        ClientLevel level = ((BackgroundClientManager$Parked)obj3).level1;
        clientPacketListenerAccessor.veylance$setLevel(level);
        MultiPlayerGameMode gameMode = ((BackgroundClientManager$Parked)obj3).multiPlayerGameMode1;
        ((Minecraft)obj2).gameMode = gameMode;
        ClientLevel level2 = ((BackgroundClientManager$Parked)obj3).level1;
        ((Minecraft)obj2).setLevel(level2);
        LocalPlayer player = ((BackgroundClientManager$Parked)obj3).player1;
        ((Minecraft)obj2).player = player;
        if (((BackgroundClientManager$Parked)obj3).player1 != null) {
            LocalPlayer obj6 = ((BackgroundClientManager$Parked)obj3).player1;
            Options options = ((Minecraft)obj2).options;
            KeyboardInput input = new KeyboardInput(options);
            obj6.input = input;
        }

        LocalPlayer obj7 = ((BackgroundClientManager$Parked)obj3).player1;
        ((Minecraft)obj2).setCameraEntity(obj7);
        ClientLevel level3 = ((BackgroundClientManager$Parked)obj3).level1;
        LocalPlayer player2 = ((BackgroundClientManager$Parked)obj3).player1;
        execStep707(level3, player2);
        Set set = ((BackgroundClientManager)obj).tracked3;
        Connection connection = ((BackgroundClientManager$Parked)obj3).connection1;
        set.remove(connection);
        Set set2 = ((BackgroundClientManager)obj).tracked1;
        Connection connection2 = ((BackgroundClientManager$Parked)obj3).connection1;
        set2.remove(connection2);
        ConnectionAccessor connectionAccessor = (ConnectionAccessor)((BackgroundClientManager$Parked)obj3).connection1;
        ClientPacketListener clientPacketListener = ((BackgroundClientManager$Parked)obj3).clientPacketListener1;
        connectionAccessor.veylance$setPacketListener(clientPacketListener);
        ClientPacketListener clientPacketListener2 = ((BackgroundClientManager$Parked)obj3).clientPacketListener1;
        connectionAccessor.veylance$setDisconnectListener(clientPacketListener2);
        Map map2 = ((BossHealthOverlayAccessor)((Minecraft)obj2).gui.hud.getBossOverlay()).veylance$events();
        map2.clear();
        Map map3 = ((BossHealthOverlayAccessor)((BackgroundClientManager$Parked)obj3).bossHealthOverlay).veylance$events();
        map2.putAll(map3);
        execStep869(obj, obj3);
        Runnable task = resolveRunnable219((BackgroundClientManager)obj, (BackgroundClientManager$Parked)obj3);
        ((Minecraft)obj2).execute(task);
        ((Minecraft)obj2).gui.setScreen((Screen)null);
        ((Minecraft)obj2).gui.hud.getChat().restoreState(state);
        BackgroundClientManager.Bot bot = ((BackgroundClientManager$Parked)obj3).bot1;
        bot.state12 = null;
        if (bot.enabled2) {
            ((BackgroundClientManager)obj).entries3.remove(bot);
        } else {
            BackgroundClientManager.State controlled = BackgroundClientManager.State.CONTROLLED;
            bot.state11 = controlled;
        }

        String obj8 = bot.label1;
        execStep840(obj, obj8);
        ClientModule.execStep609(obj3);
        RotationController.restore((RotationController.State)((BackgroundClientManager$Parked)obj3).state14);
    }

    public static Object resolveObject74(Object obj, Object obj2, Object obj3) {
        ClientPacketListener connection = ((Minecraft)obj2).getConnection();
        LocalPlayer player = ((Minecraft)obj2).player;
        ServerData currentServer = ((Minecraft)obj2).getCurrentServer();
        if (connection != null && player != null && currentServer != null && ((Minecraft)obj2).level != null && !((Minecraft)obj2).isLocalServer()) {
            Connection connection2 = connection.getConnection();
            if (connection2 != null && connection2.isConnected() && !((BackgroundClientManager)obj).tracked1.contains(connection2)) {
                String name = ((Minecraft)obj2).getUser().getName();
                execStep767(obj, name);
                Object obj4 = resolveObject386(obj, name);
                if (obj4 == null) {
                    obj4 = new BackgroundClientManager.Bot(name);
                    ((BackgroundClientManager.Bot)obj4).enabled2 = true;
                    ((BackgroundClientManager)obj).entries3.addFirst(obj4);
                }

                BackgroundClientManager$Parked obj5 = new BackgroundClientManager$Parked(
                    (BackgroundClientManager)obj, (BackgroundClientManager.Bot)obj4, (Minecraft)obj2, connection, currentServer
                );
                Map map = ((BossHealthOverlayAccessor)obj5.bossHealthOverlay).veylance$events();
                Map map2 = ((BossHealthOverlayAccessor)((Minecraft)obj2).gui.hud.getBossOverlay()).veylance$events();
                map.putAll(map2);
                ConnectionAccessor connectionAccessor = (ConnectionAccessor)connection2;
                ClientGamePacketListener clientGamePacketListener = obj5.clientGamePacketListener1;
                connectionAccessor.veylance$setPacketListener(clientGamePacketListener);
                ClientGamePacketListener clientGamePacketListener2 = obj5.clientGamePacketListener1;
                connectionAccessor.veylance$setDisconnectListener(clientGamePacketListener2);
                ((Minecraft)obj2).packetProcessor().processQueuedPackets();
                ClientLevel level = ((Minecraft)obj2).level;
                obj5.level1 = level;
                LocalPlayer player2 = ((Minecraft)obj2).player;
                obj5.player1 = player2;
                MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                obj5.multiPlayerGameMode1 = gameMode;
                if (obj5.player1 != null) {
                    LocalPlayer obj6 = obj5.player1;
                    ClientInput input = new ClientInput();
                    obj6.input = input;
                }

                label35: {
                    BackgroundClientManager$Parked.execStep16(obj5);
                    RotationController.State state = RotationController.save();
                    obj5.state14 = state;
                    RotationController.restore((RotationController.State)null);
                    boolean flag = ((BackgroundClientManager.Bot)obj4).enabled2;
                    boolean flag2 = !flag;
                    ((BackgroundClientManager.Bot)obj4).enabled3 = flag2;
                    ((BackgroundClientManager.Bot)obj4).label3 = "";
                    String ip = currentServer.ip;
                    ((BackgroundClientManager.Bot)obj4).label4 = ip;
                    if (Long.compare(((BackgroundClientManager.Bot)obj4).stamp1, 0L) != 0) {
                        BackgroundClientManager.State obj7 = ((BackgroundClientManager.Bot)obj4).state11;
                        BackgroundClientManager.State controlled = BackgroundClientManager.State.CONTROLLED;
                        if (obj7 == controlled) {
                            break label35;
                        }
                    }

                    long obj8 = System.currentTimeMillis();
                    ((BackgroundClientManager.Bot)obj4).stamp1 = obj8;
                }

                UUID uuid = player.getUUID();
                PlayerInfo playerInfo = connection.getPlayerInfo(uuid);
                if (playerInfo != null) {
                    long latency = playerInfo.getLatency();
                    ((BackgroundClientManager.Bot)obj4).stamp3 = latency;
                }

                ((BackgroundClientManager.Bot)obj4).enabled4 = true;
                ((BackgroundClientManager.Bot)obj4).count11 = 0;
                ((BackgroundClientManager.Bot)obj4).state12 = connection2;
                BackgroundClientManager.State online = BackgroundClientManager.State.ONLINE;
                ((BackgroundClientManager.Bot)obj4).state11 = online;
                ((BackgroundClientManager)obj).tracked1.add(connection2);
                ((BackgroundClientManager)obj).tracked3.add(connection2);
                Map map3 = ((BackgroundClientManager)obj).table2;
                Object obj9 = resolveObject618(name);
                map3.put(obj9, obj5);
                BackgroundClientManager$Parked.syncImpl(obj5);
                ChatComponent.State state2 = ((Minecraft)obj2).gui.hud.getChat().storeState();
                ((Minecraft)obj2).clearClientLevel((Screen)obj3);
                ClientPacketListenerAccessor clientPacketListenerAccessor = (ClientPacketListenerAccessor)connection;
                ClientLevel level2 = obj5.level1;
                clientPacketListenerAccessor.veylance$setLevel(level2);
                ((Minecraft)obj2).gui.hud.getChat().restoreState(state2);
                BackgroundClientManager.Bot.logImpl(obj4, "§aНа паузе — аккаунт остался на сервере");
                Object obj10 = state15;
                Object[] args = new Object[]{name, null, null};
                String ip2 = currentServer.ip;
                args[1] = ip2;
                Boolean connected = connection2.isConnected();
                args[2] = connected;
                ((Logger)obj10).info("[NxPark] parked {} on {} (connected={})", args);
                String ip3 = currentServer.ip;
                boolean connected2 = connection2.isConnected();
                traceImpl(("parked " + name + " on " + ip3 + " (connected=" + connected2 + ")"));
                return obj5;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public static Object resolveObject104(Object obj) {
        Object obj2 = obj;
        Object proxiesResult = ProxyManager.proxiesImpl(ProxyManager.INSTANCE);
        if (!((List)proxiesResult).isEmpty()) {
            BackgroundClientManager.Mode obj3 = ((BackgroundClientManager)obj).mode1;
            BackgroundClientManager.Mode manual = BackgroundClientManager.Mode.MANUAL;
            if (obj3 != manual) {
                ArrayList obj4 = new ArrayList();

                for (Object obj5 : (List)proxiesResult) {
                    ProxyManager.Proxy obj6 = (ProxyManager.Proxy)obj5;
                    Object resultResult = resultImpl(obj2, obj6);
                    if (resultResult == null || ProxyConnectivityTest.Result.runStep318(resultResult)) {
                        obj4.add(obj6);
                    }
                }

                if (obj4.isEmpty()) {
                    return "";
                }

                BackgroundClientManager.Mode obj7 = ((BackgroundClientManager)obj2).mode1;
                BackgroundClientManager.Mode onePer = BackgroundClientManager.Mode.ONE_PER;
                if (obj7 != onePer) {
                    int obj10 = ((BackgroundClientManager)obj2).count15;
                    int i2 = obj10 + 1;
                    ((BackgroundClientManager)obj2).count15 = i2;
                    int i3 = obj4.size();
                    int i4 = Math.floorMod(obj10, i3);
                    Object obj11 = obj4.get(i4);
                    return keyImpl((ProxyManager.Proxy)obj11);
                }

                for (Object obj8 : obj4) {
                    ProxyManager.Proxy obj9 = (ProxyManager.Proxy)obj8;
                    int i = runStep177(obj2, obj9);
                    if (i == 0) {
                        return keyImpl(obj9);
                    }
                }

                return "";
            }
        }

        return "";
    }

    public static void execStep207(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, boolean flag) {
        Object obj6 = obj;
        Object obj7 = obj2;
        Object obj8 = obj3;
        Object obj9 = obj4;
        Object obj10 = obj5;
        boolean flag2 = flag;

        try {
            ServerAddress obj11 = ServerAddress.parseString((String)obj8);
            Optional opt = ServerNameResolver.DEFAULT.resolveAddress(obj11);
            Function func = resolveFunction46();
            Optional opt2 = opt.map(func);
            if (opt2.isEmpty()) {
                BackgroundClientManager.Bot.execStep943(obj6, obj7, "Адрес сервера не найден");
                return;
            }

            ThreadLocal obj12 = ProxyChannelHandler.PROXY_OVERRIDE;
            Optional opt3 = Optional.ofNullable(obj10);
            obj12.set(opt3);

            Connection connection;
            try {
                Object obj13 = opt2.get();
                InetSocketAddress inetSocketAddress = (InetSocketAddress)obj13;
                EventLoopGroupHolder eventLoopGroupHolder = EventLoopGroupHolder.remote(flag2);
                connection = Connection.connectToServer(inetSocketAddress, eventLoopGroupHolder, (LocalSampleLogger)null);
            } catch (Throwable failure) {
                ProxyChannelHandler.PROXY_OVERRIDE.remove();
                throw Exceptions.rethrow(failure);
            }

            ProxyChannelHandler.PROXY_OVERRIDE.remove();
            synchronized (obj7) {
                if (!((BackgroundClientManager.Bot)obj7).enabled3) {
                    MutableComponent obj14 = Component.literal("Disconnected");
                    connection.disconnect(obj14);
                    return;
                }

                ((BackgroundClientManager.Bot)obj7).state12 = connection;
            }

            ((BackgroundClientManager)obj6).tracked1.add(connection);
            BackgroundClientManager$Session session = new BackgroundClientManager$Session(
                (BackgroundClientManager)obj6, (BackgroundClientManager.Bot)obj7, connection, (Frozen)obj9
            );
            Object obj15 = opt2.get();
            String hostName = ((InetSocketAddress)obj15).getHostName();
            Object obj16 = opt2.get();
            int port = ((InetSocketAddress)obj16).getPort();
            Class<ClientLoginPacketListener> clazz = ClientLoginPacketListener.class;
            ConnectionProtocol login = ConnectionProtocol.LOGIN;
            ClientLoginPacketListener listenerResult = (ClientLoginPacketListener)BackgroundClientManager$Session.listenerImpl(session, clazz, login);
            connection.initiateServerboundPlayConnection(hostName, port, listenerResult);
            String str = ((BackgroundClientManager.Bot)obj7).label1;
            UUID uuid = ((BackgroundClientManager.Bot)obj7).uUID;
            ServerboundHelloPacket serverboundHelloPacket = new ServerboundHelloPacket(str, uuid);
            connection.send(serverboundHelloPacket);
        } catch (Throwable failure2) {
            Object obj17 = state15;
            String str2 = ((BackgroundClientManager.Bot)obj2).label1;
            ((Logger)obj17).warn("Bot {} failed to connect", str2, failure2);
            String message = failure2.getMessage();
            String str3;
            if (message == null) {
                str3 = "Не удалось подключиться";
            } else {
                str3 = failure2.getMessage();
            }

            BackgroundClientManager.Bot.execStep943(obj, obj2, str3);
        }

    }

    public static void execStep384(Object obj) {
        if (((BackgroundClientManager)obj).state20 != null) {
            AccountManager instance = AccountManager.INSTANCE;
            Object obj2 = ((BackgroundClientManager)obj).state20;
            AccountManager.execStep269(instance, obj2);
        }

        ((BackgroundClientManager)obj).state20 = null;
    }

    public static int calcNum69() {
        boolean obj = check6();
        Object obj2;
        if (obj) {
            obj2 = resolveObject108(INSTANCE);
        } else {
            obj2 = ((PlayerTabOverlayAccessor)Minecraft.getInstance().gui.hud.getTabList()).veylance$header();
        }

        if (obj2 == null) {
            return -1;
        }

        String[] obj3 = ((String)resolveObject100(((Component)obj2).getString())).split("-");
        if (Array.getLength(obj3) < 2) {
            return -1;
        }

        String obj4 = obj3[1].trim().replaceAll("[^0-9]", "");
        return !obj4.isEmpty() && obj4.length() <= 5 ? Integer.parseInt(obj4) : -1;

    }

    public static void execStep480(Object obj) {
        Object obj2 = obj;
        if (!((BackgroundClientManager)obj).enabled11) {
            ((BackgroundClientManager)obj).enabled11 = true;

            try {
                Object obj3 = resolveObject13(obj2);
                LinkOption[] linkOptionArr = new LinkOption[0];
                if (!Files.exists((Path)obj3, linkOptionArr)) {
                    return;
                }

                Charset utf8 = StandardCharsets.UTF_8;
                JsonObject asJsonObject = JsonParser.parseString(Files.readString((Path)obj3, utf8)).getAsJsonObject();
                if (asJsonObject.has("mode")) {
                    try {
                        BackgroundClientManager.Mode obj4 = BackgroundClientManager.Mode.valueOf(asJsonObject.get("mode").getAsString());
                        ((BackgroundClientManager)obj2).mode1 = obj4;
                    } catch (IllegalArgumentException illegalArgumentException) {
                    }
                }

                if (asJsonObject.has("reconnect")) {
                    boolean asBoolean = asJsonObject.get("reconnect").getAsBoolean();
                    ((BackgroundClientManager)obj2).enabled8 = asBoolean;
                }

                if (asJsonObject.has("keepOnLeave")) {
                    boolean asBoolean2 = asJsonObject.get("keepOnLeave").getAsBoolean();
                    ((BackgroundClientManager)obj2).enabled9 = asBoolean2;
                }

                if (asJsonObject.has("bots")) {
                    for (Object obj5 : asJsonObject.getAsJsonArray("bots")) {
                        JsonObject asJsonObject2 = ((JsonElement)obj5).getAsJsonObject();
                        String asString = asJsonObject2.get("name").getAsString();
                        BackgroundClientManager.Bot bot = new BackgroundClientManager.Bot(asString);
                        if (asJsonObject2.has("proxy")) {
                            String asString2 = asJsonObject2.get("proxy").getAsString();
                            bot.label2 = asString2;
                        }

                        ((BackgroundClientManager)obj2).entries3.add(bot);
                    }
                }
            } catch (Throwable failure2) {
                if (!(failure2 instanceof Exception ex)) {
                    throw Exceptions.rethrow(failure2);
                }

                ((Logger)state15).warn("Failed to load bots", ex);
            }
        }

    }

    public static void execStep512(Object obj, Object obj2, Object obj3) {
        String obj4;
        if (((BackgroundClientManager.Bot)obj3).label4 != null && !((BackgroundClientManager.Bot)obj3).label4.isEmpty()) {
            obj4 = ((BackgroundClientManager.Bot)obj3).label4;
        } else {
            obj4 = ((BackgroundClientManager)obj).label8;
        }

        ServerData currentServer = ((Minecraft)obj2).getCurrentServer();
        if (((Minecraft)obj2).getConnection() != null
            && currentServer != null
            && currentServer.ip.equalsIgnoreCase(obj4)
            && !((Minecraft)obj2).isLocalServer()) {
            BackgroundClientManager.State offline = BackgroundClientManager.State.OFFLINE;
            ((BackgroundClientManager.Bot)obj3).state11 = offline;
            Object connectResult = connectImpl(obj, obj3);
            if (connectResult != null) {
                ((BackgroundClientManager.Bot)obj3).enabled3 = true;
                BackgroundClientManager.Bot.execStep943(obj, obj3, connectResult);
            }
        } else {
            Object obj5 = ((BackgroundClientManager)obj).state16;
            if (obj5 != null && !obj4.isEmpty()) {
                Object obj6 = resolveObject509(obj, obj3);
                boolean flag = ((Minecraft)obj2).options.useNativeTransport();
                BackgroundClientManager.State connecting = BackgroundClientManager.State.CONNECTING;
                ((BackgroundClientManager.Bot)obj3).state11 = connecting;
                ((BackgroundClientManager.Bot)obj3).label3 = "";
                ((BackgroundClientManager.Bot)obj3).label4 = obj4;
                ((BackgroundClientManager.Bot)obj3).enabled4 = false;
                String str = ("§7Перезаход на " + obj4 + "…");
                BackgroundClientManager.Bot.logImpl(obj3, str);
                Runnable task = resolveRunnable235((BackgroundClientManager)obj, (BackgroundClientManager.Bot)obj3, obj4, (Frozen)obj5, (ProxyManager.Proxy)obj6, flag);
                String str2 = ((BackgroundClientManager.Bot)obj3).label1;
                String str3 = ("Veylance bot " + str2);
                Thread thread = new Thread(task, str3);
                thread.setDaemon(true);
                thread.start();
            } else {
                ((BackgroundClientManager.Bot)obj3).count10 = 100;
            }
        }
    }

    public static void execStep527(Object obj, Object obj2) {
        TitleScreen titleScreen = new TitleScreen();
        ServerAddress serverAddress = ServerAddress.parseString(((ServerData)((BackgroundClientManager)obj).state19).ip);
        Object obj3 = ((BackgroundClientManager)obj).state19;
        ConnectScreen.startConnecting(titleScreen, (Minecraft)obj2, serverAddress, (ServerData)obj3, false, (TransferState)null);
    }

    public static Object resolveObject618(Object obj) {
        Locale root = Locale.ROOT;
        return ((String)obj).toLowerCase(root);
    }

    public static void execStep797(Object obj) {
        Object obj2 = obj;

        try {
            JsonObject jsonObject = new JsonObject();
            String str = ((BackgroundClientManager)obj2).mode1.name();
            jsonObject.addProperty("mode", str);
            Boolean flag = ((BackgroundClientManager)obj2).enabled8;
            jsonObject.addProperty("reconnect", flag);
            Boolean flag2 = ((BackgroundClientManager)obj2).enabled9;
            jsonObject.addProperty("keepOnLeave", flag2);
            JsonArray jsonArray = new JsonArray();

            for (Object obj3 : ((BackgroundClientManager)obj2).entries3) {
                BackgroundClientManager.Bot obj4 = (BackgroundClientManager.Bot)obj3;
                if (!obj4.enabled2) {
                    JsonObject jsonObject2 = new JsonObject();
                    String str2 = obj4.label1;
                    jsonObject2.addProperty("name", str2);
                    String str3 = obj4.label2;
                    jsonObject2.addProperty("proxy", str3);
                    jsonArray.add(jsonObject2);
                }
            }

            jsonObject.add("bots", jsonArray);
            Object obj5 = resolveObject13(obj2);
            Path parent = ((Path)obj5).getParent();
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(parent, fileAttributeArr);
            String str4 = new GsonBuilder().setPrettyPrinting().create().toJson(jsonObject);
            Charset utf8 = StandardCharsets.UTF_8;
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString((Path)obj5, str4, utf8, openOptionArr);
        } catch (Throwable failure) {
            if (!(failure instanceof Exception ex)) {
                throw Exceptions.rethrow(failure);
            }

            ((Logger)state15).warn("Failed to save bots", ex);
        }

    }

    public static boolean evalCheck367(Object obj, Object obj2) {
        if (((BackgroundClientManager)obj).label9.isEmpty()) {
            return false;
        }

        String obj3 = ((BackgroundClientManager)obj).label9;
        return ((String)obj2).equalsIgnoreCase(obj3);
    }

    public static void execStep869(Object obj, Object obj2) {
        Object obj3 = obj2;

        while (true) {
            Object obj4 = ((BackgroundClientManager$Parked)obj3).concurrentLinkedQueue.poll();
            Packet packet = (Packet)obj4;
            if (packet == null) {
                return;
            }

            BackgroundClientManager$Parked.execStep593(obj3, packet, true);
        }
    }

    public static void execStep898(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        ClientLevel level = ((Minecraft)obj2).level;
        LocalPlayer player = ((Minecraft)obj2).player;
        MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
        Entity cameraEntity = ((Minecraft)obj2).getCameraEntity();
        Screen screen2 = ((Minecraft)obj2).gui.screen();
        Camera camera = ((Minecraft)obj2).gameRenderer.mainCamera();
        GuiAccessor gui = (GuiAccessor)((Minecraft)obj2).gui;
        RotationController.State state = RotationController.save();
        boolean mouseGrabbed = ((Minecraft)obj2).mouseHandler.isMouseGrabbed();
        BackgroundClientManager backgroundClientManager = ((BackgroundClientManager$Parked)obj).this$0;
        backgroundClientManager.state17 = obj;
        enabled12 = true;
        gui.veylance$setScreenRaw((Screen)null);
        RotationController.restore((RotationController.State)((BackgroundClientManager$Parked)obj).state14);
        ClientLevel level2 = ((BackgroundClientManager$Parked)obj).level1;
        ((Minecraft)obj2).level = level2;
        LocalPlayer player2 = ((BackgroundClientManager$Parked)obj).player1;
        ((Minecraft)obj2).player = player2;
        MultiPlayerGameMode gameMode2 = ((BackgroundClientManager$Parked)obj).multiPlayerGameMode1;
        ((Minecraft)obj2).gameMode = gameMode2;
        LocalPlayer player6 = ((BackgroundClientManager$Parked)obj).player1;
        camera.setEntity(player6);

        label105: {
            try {
                try {
                    Object obj5 = BackgroundClientManager$Parked.resolveObject452(obj3);

                    for (Object obj6 : (List)obj5) {
                        ClientModule obj7 = (ClientModule)obj6;

                        try {
                            ((BackgroundModule)obj7).beforeParkedTick((Minecraft)obj4);
                        } catch (Throwable failure2) {
                            String name2 = obj7.getName();
                            String str = ((BackgroundClientManager$Parked)obj3).bot1.label1;
                            String str2 = String.valueOf(failure2);
                            trace(("parked " + name2 + " of " + str + " failed before the tick: " + str2));
                        }
                    }

                    if (((BackgroundClientManager$Parked)obj3).multiPlayerGameMode1 != null) {
                        ((BackgroundClientManager$Parked)obj3).multiPlayerGameMode1.tick();
                    }

                    if (((BackgroundClientManager$Parked)obj3).player1 != null && !((BackgroundClientManager$Parked)obj3).player1.isRemoved()) {
                        ((BackgroundClientManager$Parked)obj3).player1.commonTick();
                        ((BackgroundClientManager$Parked)obj3).player1.tick();
                        ((BackgroundClientManager$Parked)obj3).player1.sendChanges();
                    }

                    Iterator obj8 = ((List)obj5).iterator();

                    while (true) {
                        if (!obj8.hasNext()) {
                            break label105;
                        }

                        Object obj9 = obj8.next();
                        ClientModule clientModule = (ClientModule)obj9;

                        try {
                            if (clientModule.isEnabled()) {
                                clientModule.tick((Minecraft)obj4);
                            }

                            if (clientModule.isEnabled()) {
                                ((BackgroundModule)clientModule).afterParkedTick((Minecraft)obj4);
                            }
                        } catch (Throwable failure) {
                            String name = clientModule.getName();
                            String str3 = ((BackgroundClientManager$Parked)obj3).bot1.label1;
                            String str4 = String.valueOf(failure);
                            trace(("parked " + name + " of " + str3 + " failed: " + str4));
                        }
                    }
                } catch (Throwable failure3) {
                    String obj10 = ((BackgroundClientManager$Parked)obj3).bot1.label1;
                    String str5 = String.valueOf(failure3);
                    trace(("parked tick of " + obj10 + " failed: " + str5));
                }
            } catch (Throwable failure4) {
                ClientLevel level3 = ((Minecraft)obj4).level;
                ((BackgroundClientManager$Parked)obj3).level1 = level3;
                LocalPlayer player3 = ((Minecraft)obj4).player;
                ((BackgroundClientManager$Parked)obj3).player1 = player3;
                MultiPlayerGameMode gameMode3 = ((Minecraft)obj4).gameMode;
                ((BackgroundClientManager$Parked)obj3).multiPlayerGameMode1 = gameMode3;
                ((Minecraft)obj4).level = level;
                ((Minecraft)obj4).player = player;
                ((Minecraft)obj4).gameMode = gameMode;
                camera.setEntity(cameraEntity);
                RotationController.State state4 = RotationController.save();
                ((BackgroundClientManager$Parked)obj3).state14 = state4;
                RotationController.restore(state);
                gui.veylance$setScreenRaw(screen2);
                if (((Minecraft)obj4).mouseHandler.isMouseGrabbed() != mouseGrabbed) {
                    if (mouseGrabbed) {
                        ((Minecraft)obj4).mouseHandler.grabMouse();
                    } else {
                        ((Minecraft)obj4).mouseHandler.releaseMouse();
                    }
                }

                enabled12 = false;
                BackgroundClientManager backgroundClientManager4 = ((BackgroundClientManager$Parked)obj3).this$0;
                backgroundClientManager4.state17 = null;
                throw Exceptions.rethrow(failure4);
            }

            ClientLevel level4 = ((Minecraft)obj4).level;
            ((BackgroundClientManager$Parked)obj3).level1 = level4;
            LocalPlayer player4 = ((Minecraft)obj4).player;
            ((BackgroundClientManager$Parked)obj3).player1 = player4;
            MultiPlayerGameMode gameMode4 = ((Minecraft)obj4).gameMode;
            ((BackgroundClientManager$Parked)obj3).multiPlayerGameMode1 = gameMode4;
            ((Minecraft)obj4).level = level;
            ((Minecraft)obj4).player = player;
            ((Minecraft)obj4).gameMode = gameMode;
            camera.setEntity(cameraEntity);
            RotationController.State state3 = RotationController.save();
            ((BackgroundClientManager$Parked)obj3).state14 = state3;
            RotationController.restore(state);
            gui.veylance$setScreenRaw(screen2);
            if (((Minecraft)obj4).mouseHandler.isMouseGrabbed() != mouseGrabbed) {
                if (mouseGrabbed) {
                    ((Minecraft)obj4).mouseHandler.grabMouse();
                } else {
                    ((Minecraft)obj4).mouseHandler.releaseMouse();
                }
            }

            enabled12 = false;
            BackgroundClientManager backgroundClientManager3 = ((BackgroundClientManager$Parked)obj3).this$0;
            backgroundClientManager3.state17 = null;
            return;
        }

        ClientLevel level5 = ((Minecraft)obj4).level;
        ((BackgroundClientManager$Parked)obj3).level1 = level5;
        LocalPlayer player5 = ((Minecraft)obj4).player;
        ((BackgroundClientManager$Parked)obj3).player1 = player5;
        MultiPlayerGameMode gameMode5 = ((Minecraft)obj4).gameMode;
        ((BackgroundClientManager$Parked)obj3).multiPlayerGameMode1 = gameMode5;
        ((Minecraft)obj4).level = level;
        ((Minecraft)obj4).player = player;
        ((Minecraft)obj4).gameMode = gameMode;
        camera.setEntity(cameraEntity);
        RotationController.State state2 = RotationController.save();
        ((BackgroundClientManager$Parked)obj3).state14 = state2;
        RotationController.restore(state);
        gui.veylance$setScreenRaw(screen2);
        if (((Minecraft)obj4).mouseHandler.isMouseGrabbed() != mouseGrabbed) {
            if (mouseGrabbed) {
                ((Minecraft)obj4).mouseHandler.grabMouse();
            } else {
                ((Minecraft)obj4).mouseHandler.releaseMouse();
            }
        }

        enabled12 = false;
        BackgroundClientManager backgroundClientManager2 = ((BackgroundClientManager$Parked)obj3).this$0;
        backgroundClientManager2.state17 = null;


    }

    public static void execStep918(Object obj, Object obj2) {
        if (!((BackgroundClientManager$Parked)obj).enabled5) {
            Objects.requireNonNull(obj2);
            int i = BackgroundClientManager$Parked.readValue308((Packet)obj2, 0);
            switch (i) {
                case 0:
                    ClientboundKeepAlivePacket obj3 = (ClientboundKeepAlivePacket)obj2;
                    Connection connection = ((BackgroundClientManager$Parked)obj).connection1;
                    long id = obj3.getId();
                    ServerboundKeepAlivePacket serverboundKeepAlivePacket = new ServerboundKeepAlivePacket(id);
                    connection.send(serverboundKeepAlivePacket);
                    long l = System.currentTimeMillis();
                    long id2 = obj3.getId();
                    long l2 = l - id2;
                    if (Long.compare(l2, 0L) >= 0 && Long.compare(l2, 60000L) < 0) {
                        BackgroundClientManager.Bot obj4 = ((BackgroundClientManager$Parked)obj).bot1;
                        obj4.stamp3 = l2;
                    }
                    break;
                case 1:
                    ClientboundDisconnectPacket obj5 = (ClientboundDisconnectPacket)obj2;
                    Object obj6 = state15;
                    String str = ((BackgroundClientManager$Parked)obj).bot1.label1;
                    String string = obj5.reason().getString();
                    ((Logger)obj6).warn("[NxPark] {} kicked by server: {}", str, string);
                    String str2 = ((BackgroundClientManager$Parked)obj).bot1.label1;
                    String string2 = obj5.reason().getString();
                    trace((str2 + " kicked by server: " + string2));
                    BackgroundClientManager.Bot bot = ((BackgroundClientManager$Parked)obj).bot1;
                    String string3 = obj5.reason().getString();
                    bot.label3 = string3;
                    BackgroundClientManager.Bot bot2 = ((BackgroundClientManager$Parked)obj).bot1;
                    String str3 = ((BackgroundClientManager$Parked)obj).bot1.label3;
                    String str4 = ("§c" + str3);
                    BackgroundClientManager.Bot.logImpl(bot2, str4);
                    ((BackgroundClientManager$Parked)obj).enabled5 = true;
                    Set set = ((BackgroundClientManager$Parked)obj).this$0.tracked3;
                    Connection connection2 = ((BackgroundClientManager$Parked)obj).connection1;
                    set.remove(connection2);
                    Connection connection3 = ((BackgroundClientManager$Parked)obj).connection1;
                    Component component = obj5.reason();
                    connection3.disconnect(component);
                    break;
                case 2:
                    ClientboundTransferPacket obj7 = (ClientboundTransferPacket)obj2;
                    execStep22(obj, obj7, false);
                    break;
                default:
                    ((BackgroundClientManager$Parked)obj).concurrentLinkedQueue.add(obj2);
            }
        }
    }

    public static void execStep920(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        for (Object obj5 : ((BackgroundClientManager)obj).table2.values()) {
            BackgroundClientManager$Parked obj6 = (BackgroundClientManager$Parked)obj5;
            if (obj6.enabled5) {
                Map obj7 = ((BackgroundClientManager)obj3).table2;
                Object obj8 = resolveObject618(obj6.bot1.label1);
                obj7.remove(obj8, obj6);
            } else {
                try {
                    BackgroundClientManager$Parked.processImpl(obj6, obj4);
                } catch (Throwable failure) {
                    Object obj9 = state15;
                    String str = obj6.bot1.label1;
                    ((Logger)obj9).warn("Parked game {} failed", str, failure);
                }
            }
        }

        BackgroundClientManager.Phase obj10 = ((BackgroundClientManager)obj3).phase1;
        BackgroundClientManager.Phase none = BackgroundClientManager.Phase.NONE;
        if (obj10 != none) {
            boolean obj11;
            if (((Minecraft)obj4).level == null && ((Minecraft)obj4).getConnection() == null) {
                obj11 = true;
            } else {
                obj11 = false;
            }

            boolean obj12;
            if (((Minecraft)obj4).player != null && ((Minecraft)obj4).getConnection() != null) {
                obj12 = true;
            } else {
                obj12 = false;
            }

            boolean obj16;
            label111: {
                Screen obj13 = ((Minecraft)obj4).gui.screen();
                boolean flag = obj13 instanceof net.minecraft.client.gui.screens.DisconnectedScreen;
                if (!flag) {
                    boolean obj14 = obj13 instanceof TitleScreen;
                    if (!obj14) {
                        boolean obj15 = obj13 instanceof JoinMultiplayerScreen;
                        if (!obj15) {
                            obj16 = false;
                            break label111;
                        }
                    }
                }

                obj16 = true;
            }

            int obj17;
            if (obj11 && obj16) {
                obj17 = ((BackgroundClientManager)obj3).count17 + 1;
            } else {
                obj17 = 0;
            }

            ((BackgroundClientManager)obj3).count17 = obj17;
            int i = ((BackgroundClientManager)obj3).count17;
            boolean flag2 = i > 20;
            int i2 = ((BackgroundClientManager)obj3).count16 + 1;
            ((BackgroundClientManager)obj3).count16 = i2;
            int i3 = ((BackgroundClientManager)obj3).phase1.ordinal();
            switch (i3) {
                case 1:
                    if (!obj11) {
                        return;
                    }

                    if (((BackgroundClientManager)obj3).count16 < 20) {
                        return;
                    }

                    AccountManager instance = AccountManager.INSTANCE;
                    String str2 = ((BackgroundClientManager.Bot)((BackgroundClientManager)obj3).state18).label1;
                    AccountManager.execStep833(instance, str2);
                    execStep527(obj3, obj4);
                    BackgroundClientManager.Phase playingBot = BackgroundClientManager.Phase.PLAYING_BOT;
                    ((BackgroundClientManager)obj3).phase1 = playingBot;
                    ((BackgroundClientManager)obj3).count16 = 0;
                    ((BackgroundClientManager)obj3).enabled14 = false;
                    break;
                case 2:
                    if (obj12 && !((BackgroundClientManager)obj3).enabled14 && ((BackgroundClientManager)obj3).state18 != null) {
                        String obj18 = ((BackgroundClientManager.Bot)((BackgroundClientManager)obj3).state18).label1;
                        execStep840(obj3, obj18);
                    }

                    if (obj12) {
                        ((BackgroundClientManager)obj3).enabled14 = true;
                    }

                    if (flag2 && ((BackgroundClientManager)obj3).state18 != null) {
                        if (((BackgroundClientManager.Bot)((BackgroundClientManager)obj3).state18).state12 == null) {
                            Object obj19 = ((BackgroundClientManager)obj3).state18;
                            boolean flag3 = ((BackgroundClientManager)obj3).enabled14;
                            BackgroundClientManager.State state;
                            if (flag3) {
                                state = BackgroundClientManager.State.KICKED;
                            } else {
                                state = BackgroundClientManager.State.OFFLINE;
                            }

                            ((BackgroundClientManager.Bot)obj19).state11 = state;
                            Object obj20 = ((BackgroundClientManager)obj3).state18;
                            long l = System.currentTimeMillis();
                            ((BackgroundClientManager.Bot)obj20).stamp2 = l;
                            Object obj21 = ((BackgroundClientManager)obj3).state18;
                            boolean flag4 = ((BackgroundClientManager)obj3).enabled14;
                            String str3;
                            if (flag4) {
                                str3 = "Кик, пока вы были за ним";
                            } else {
                                str3 = "Не удалось зайти за бота";
                            }

                            ((BackgroundClientManager.Bot)obj21).label3 = str3;
                        }

                        Object obj22 = ((BackgroundClientManager)obj3).state18;
                        ((BackgroundClientManager)obj3).state18 = null;
                        backImpl(obj3);
                        BackgroundClientManager.State state2 = ((BackgroundClientManager.Bot)obj22).state11;
                        BackgroundClientManager.State controlled = BackgroundClientManager.State.CONTROLLED;
                        if (state2 == controlled) {
                            BackgroundClientManager.State offline = BackgroundClientManager.State.OFFLINE;
                            ((BackgroundClientManager.Bot)obj22).state11 = offline;
                        }
                    }
                    break;
                case 3:
                    if (obj12 || flag2) {
                        if (((BackgroundClientManager)obj3).state18 != null) {
                            BackgroundClientManager.State obj23 = ((BackgroundClientManager.Bot)((BackgroundClientManager)obj3).state18).state11;
                            BackgroundClientManager.State controlled2 = BackgroundClientManager.State.CONTROLLED;
                            if (obj23 == controlled2) {
                                Object obj24 = ((BackgroundClientManager)obj3).state18;
                                BackgroundClientManager.State offline2 = BackgroundClientManager.State.OFFLINE;
                                ((BackgroundClientManager.Bot)obj24).state11 = offline2;
                            }
                        }

                        ((BackgroundClientManager)obj3).state18 = null;
                        BackgroundClientManager.Phase none2 = BackgroundClientManager.Phase.NONE;
                        ((BackgroundClientManager)obj3).phase1 = none2;
                    }
            }
        }
    }

    public static Object resolveObject13(Object obj) {
        String[] obj2 = new String[0];
        return ClientPaths.resolvePath("veylance-bots.json", obj2);
    }

    public static void execStep22(Object obj, Object obj2, boolean flag) {
        boolean obj3 = flag;
        Object obj4 = state15;
        String str = ((BackgroundClientManager$Parked)obj).bot1.label1;
        String simpleName = ((Packet)obj2).getClass().getSimpleName();
        ((Logger)obj4).warn("[NxPark] {} degraded to background session by {}", str, simpleName);
        String str2 = ((BackgroundClientManager$Parked)obj).bot1.label1;
        String simpleName2 = ((Packet)obj2).getClass().getSimpleName();
        trace((str2 + " degraded to background session by " + simpleName2));
        ((BackgroundClientManager$Parked)obj).enabled5 = true;
        ((BackgroundClientManager$Parked)obj).concurrentLinkedQueue.clear();
        BackgroundClientManager backgroundClientManager = ((BackgroundClientManager$Parked)obj).this$0;
        BackgroundClientManager.Bot bot = ((BackgroundClientManager$Parked)obj).bot1;
        Connection connection = ((BackgroundClientManager$Parked)obj).connection1;
        Frozen frozen = ((BackgroundClientManager$Parked)obj).frozen1;
        BackgroundClientManager$Session session = new BackgroundClientManager$Session(backgroundClientManager, bot, connection, frozen);
        PacketListener packetListener;
        if (obj3) {
            Class<ClientConfigurationPacketListener> obj5 = ClientConfigurationPacketListener.class;
            ConnectionProtocol configuration = ConnectionProtocol.CONFIGURATION;
            packetListener = (PacketListener)BackgroundClientManager$Session.listenerImpl(session, obj5, configuration);
        } else {
            Class<ClientGamePacketListener> obj6 = ClientGamePacketListener.class;
            ConnectionProtocol play = ConnectionProtocol.PLAY;
            packetListener = (PacketListener)BackgroundClientManager$Session.listenerImpl(session, obj6, play);
        }

        ConnectionAccessor obj7 = (ConnectionAccessor)((BackgroundClientManager$Parked)obj).connection1;
        obj7.veylance$setPacketListener(packetListener);
        obj7.veylance$setDisconnectListener(packetListener);
        BackgroundClientManager.Bot bot2 = ((BackgroundClientManager$Parked)obj).bot1;
        String str3 = ((BackgroundClientManager$Parked)obj).bot1.label1;
        String str4 = ("§eСервер пересоздал мир — " + str3 + " остаётся в игре, но без экрана");
        BackgroundClientManager.Bot.logImpl(bot2, str4);
        BackgroundClientManager$Session.execStep239(session, obj2);
    }

    public static Object resolveObject100(Object obj) {
        return ((String)obj).replace('–', '-').replace('—', '-');
    }

    public static void execStep707(Object obj, Object obj2) {
        if (obj != null && obj2 != null) {
            ClientChunkCache chunkSource = ((ClientLevel)obj).getChunkSource();
            LongOpenHashSet longOpenHashSet = chunkSource.addedLoadedChunks();
            LongOpenHashSet longOpenHashSet2 = chunkSource.removedLoadedChunks();
            LongOpenHashSet longOpenHashSet3 = chunkSource.addedEmptySections();
            LongOpenHashSet longOpenHashSet4 = chunkSource.removedEmptySections();
            int i = ((LocalPlayer)obj2).chunkPosition().x();
            int i2 = ((LocalPlayer)obj2).chunkPosition().z();
            int effectiveRenderDistance = Minecraft.getInstance().options.getEffectiveRenderDistance();
            int i3 = Math.max(2, effectiveRenderDistance) + 3;
            int i4 = 0;
            int i5 = i - i3;

            while (true) {
                int obj3 = i + i3;
                if (i5 > obj3) {
                    traceImpl(("re-announced " + i4 + " chunks to the renderer"));
                    return;
                }

                int obj4 = i2 - i3;

                while (true) {
                    int obj5 = i2 + i3;
                    if (obj4 > obj5) {
                        i5++;
                        break;
                    }

                    ChunkStatus full = ChunkStatus.FULL;
                    LevelChunk chunk = chunkSource.getChunk(i5, obj4, full, false);
                    boolean flag = chunk instanceof LevelChunk;
                    if (flag) {
                        long obj6 = chunk.getPos().pack();
                        longOpenHashSet2.remove(obj6);
                        longOpenHashSet.add(obj6);
                        LevelChunkSection[] sections = chunk.getSections();
                        int i6 = 0;

                        while (true) {
                            int length = Array.getLength(sections);
                            if (i6 >= length) {
                                i4++;
                                break;
                            }

                            int sectionYFromSectionIndex = chunk.getSectionYFromSectionIndex(i6);
                            long l = SectionPos.asLong(i5, sectionYFromSectionIndex, obj4);
                            if (sections[i6].hasOnlyAir()) {
                                longOpenHashSet4.remove(l);
                                longOpenHashSet3.add(l);
                            } else {
                                longOpenHashSet3.remove(l);
                                longOpenHashSet4.add(l);
                            }

                            i6++;
                        }
                    }

                    obj4++;
                }
            }
        }

    }

    public static void execStep767(Object obj, Object obj2) {
        if (obj2 != null && !((String)obj2).isEmpty()) {
            execStep714(obj);
            HashMap map = new HashMap();

            for (Object obj3 : ModuleRegistry.INSTANCE.getModules()) {
                ClientModule obj4 = (ClientModule)obj3;
                String id = obj4.getId();
                int[] ints = new int[2];
                boolean configuredEnabled = obj4.isConfiguredEnabled();
                byte b;
                if (configuredEnabled) {
                    b = 1;
                } else {
                    b = 0;
                }

                ints[0] = b;
                int keyBind = obj4.getKeyBind();
                ints[1] = keyBind;
                map.put(id, ints);
            }

            Map obj5 = ((BackgroundClientManager)obj).table3;
            Object obj6 = resolveObject618(obj2);
            obj5.put(obj6, map);
            execStep158(obj);
        }
    }

    public static void execStep840(Object obj, Object obj2) {
        if (obj2 != null && !((String)obj2).isEmpty()) {
            execStep714(obj);
            Map map = ((BackgroundClientManager)obj).table3;
            Object obj3 = resolveObject618(obj2);
            Object obj4 = map.get(obj3);
            Map map2 = (Map)obj4;
            if (map2 == null) {
                execStep767(obj, obj2);
            } else {
                for (Object obj5 : ModuleRegistry.INSTANCE.getModules()) {
                    ClientModule obj6 = (ClientModule)obj5;
                    String id = obj6.getId();
                    Object obj7 = map2.get(id);
                    int[] ints = (int[])obj7;
                    if (ints != null) {
                        int keyBind = obj6.getKeyBind();
                        int i = ints[1];
                        if (keyBind != i) {
                            int obj8 = ints[1];
                            obj6.setKeyBind(obj8);
                        }

                        if (!evalCheck35(obj6)) {
                            int obj9 = ints[0];
                            boolean flag;
                            boolean flag2;
                            if (obj9 == 1) {
                                flag = true;
                                flag2 = true;
                            } else {
                                flag = false;
                                flag2 = false;
                            }

                            if (obj6.isConfiguredEnabled() != flag2) {
                                try {
                                    obj6.setEnabled(flag);
                                } catch (Throwable failure) {
                                    String id2 = obj6.getId();
                                    String str = String.valueOf(failure);
                                    traceImpl(("module " + id2 + " failed to switch: " + str));
                                }
                            }
                        }
                    }
                }

                traceImpl(("applied modules of " + obj2));
            }
        }
    }

    public static boolean evalCheck35(Object obj) {
        return obj instanceof BackgroundModule;
    }

    public static void execStep158(Object obj) {
        Object obj2 = obj;

        try {
            JsonObject jsonObject = new JsonObject();

            for (Object obj3 : ((BackgroundClientManager)obj2).table3.entrySet()) {
                Entry obj4 = (Entry)obj3;
                JsonObject jsonObject2 = new JsonObject();
                Object obj5 = obj4.getValue();

                for (Object obj6 : ((Map)obj5).entrySet()) {
                    Entry obj7 = (Entry)obj6;
                    JsonArray jsonArray = new JsonArray();
                    Object obj8 = obj7.getValue();
                    Integer i = ((int[])obj8)[0];
                    jsonArray.add(i);
                    Object obj9 = obj7.getValue();
                    Integer i2 = ((int[])obj9)[1];
                    jsonArray.add(i2);
                    Object key2 = obj7.getKey();
                    String str = (String)key2;
                    jsonObject2.add(str, jsonArray);
                }

                Object key = obj4.getKey();
                String str2 = (String)key;
                jsonObject.add(str2, jsonObject2);
            }

            Object obj10 = resolveObject356(obj2);
            Path parent = ((Path)obj10).getParent();
            FileAttribute[] fileAttributeArr = new FileAttribute[0];
            Files.createDirectories(parent, fileAttributeArr);
            String str3 = new GsonBuilder().setPrettyPrinting().create().toJson(jsonObject);
            Charset utf8 = StandardCharsets.UTF_8;
            OpenOption[] openOptionArr = new OpenOption[0];
            Files.writeString((Path)obj10, str3, utf8, openOptionArr);
        } catch (Throwable failure) {
            if (!(failure instanceof Exception)) {
                throw Exceptions.rethrow(failure);
            }

            String obj11 = String.valueOf((Exception)failure);
            traceImpl(("failed to save account modules: " + obj11));
        }

    }

    public static void execStep714(Object obj) {
        Object obj2 = obj;
        if (!((BackgroundClientManager)obj).enabled13) {
            ((BackgroundClientManager)obj).enabled13 = true;

            try {
                Object obj3 = resolveObject356(obj2);
                LinkOption[] linkOptionArr = new LinkOption[0];
                if (!Files.exists((Path)obj3, linkOptionArr)) {
                    return;
                }

                Charset utf8 = StandardCharsets.UTF_8;

                for (Object obj4 : JsonParser.parseString(Files.readString((Path)obj3, utf8)).getAsJsonObject().entrySet()) {
                    Entry obj5 = (Entry)obj4;
                    HashMap map = new HashMap();
                    Object obj6 = obj5.getValue();

                    for (Object obj7 : ((JsonElement)obj6).getAsJsonObject().entrySet()) {
                        Entry obj8 = (Entry)obj7;
                        Object obj9 = obj8.getValue();
                        JsonArray asJsonArray = ((JsonElement)obj9).getAsJsonArray();
                        Object key2 = obj8.getKey();
                        String str = (String)key2;
                        int[] ints = new int[2];
                        int asInt = asJsonArray.get(0).getAsInt();
                        ints[0] = asInt;
                        int asInt2 = asJsonArray.get(1).getAsInt();
                        ints[1] = asInt2;
                        map.put(str, ints);
                    }

                    Map obj10 = ((BackgroundClientManager)obj2).table3;
                    Object key = obj5.getKey();
                    String str2 = (String)key;
                    obj10.put(str2, map);
                }
            } catch (Throwable failure) {
                if (!(failure instanceof Exception)) {
                    throw Exceptions.rethrow(failure);
                }

                String obj11 = String.valueOf((Exception)failure);
                traceImpl(("failed to load account modules: " + obj11));
            }
        }

    }

    public static Object resolveObject356(Object obj) {
        String[] obj2 = new String[0];
        return ClientPaths.resolvePath("veylance-account-modules.json", obj2);
    }

    public static BiConsumer<ProxyConnectivityTest.Result, Throwable> makeReturn284(BackgroundClientManager backgroundClientManager, String str) {
        return (_p0, _p1) -> { BackgroundClientManager.writeValue403(backgroundClientManager, str, (ProxyConnectivityTest.Result)_p0, (Throwable)_p1); };
    }

    public static Predicate<ProxyManager.Proxy> makeReturn285(BackgroundClientManager backgroundClientManager) {
        return (_p0) -> BackgroundClientManager.readValue543(backgroundClientManager, (ProxyManager.Proxy)_p0);
    }

    public static Runnable makeReturn286(
        BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot, ServerData serverData, Frozen frozen, ProxyManager.Proxy proxy, boolean flag
    ) {
        return () -> { BackgroundClientManager.writeValue404(backgroundClientManager, bot, serverData, frozen, proxy, flag); };
    }

    public static Runnable makeReturn287(
        BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot, String str, Frozen frozen, ProxyManager.Proxy proxy, boolean flag
    ) {
        return () -> { BackgroundClientManager.writeValue405(backgroundClientManager, bot, str, frozen, proxy, flag); };
    }

    public static Runnable makeReturn288(Minecraft mc, String str) {
        return () -> { BackgroundClientManager.writeValue406(mc, str); };
    }

    public static Runnable makeReturn289(BackgroundClientManager backgroundClientManager, BackgroundClientManager$Parked parked) {
        return () -> { BackgroundClientManager.writeValue407(backgroundClientManager, parked); };
    }

    public static boolean readValue542(BackgroundClientManager.Bot bot) {
        return lmb_online_0(bot);
    }

    public static void writeValue403(BackgroundClientManager backgroundClientManager, String str, ProxyConnectivityTest.Result result, Throwable err) {
        backgroundClientManager.lmb_test_0(str, result, err);
    }

    public static boolean readValue543(BackgroundClientManager backgroundClientManager, ProxyManager.Proxy proxy) {
        return backgroundClientManager.lmb_aliveProxies_0(proxy);
    }

    public static void writeValue404(
        BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot, ServerData serverData, Frozen frozen, ProxyManager.Proxy proxy, boolean flag
    ) {
        backgroundClientManager.lmb_connect_0(bot, serverData, frozen, proxy, flag);
    }

    public static void writeValue405(
        BackgroundClientManager backgroundClientManager, BackgroundClientManager.Bot bot, String str, Frozen frozen, ProxyManager.Proxy proxy, boolean flag
    ) {
        backgroundClientManager.lmb_rejoin_0(bot, str, frozen, proxy, flag);
    }

    public static void writeValue406(Minecraft mc, String str) {
        lmb_notice_0(mc, str);
    }

    public static void writeValue407(BackgroundClientManager backgroundClientManager, BackgroundClientManager$Parked parked) {
        backgroundClientManager.lmb_unpark_0(parked);
    }

    static {
        Logger logger = LogUtils.getLogger();
        state15 = logger;
        BackgroundClientManager instance = new BackgroundClientManager();
        INSTANCE = instance;
    }

    public static final class Bot {
        public final String label1;
        public final UUID uUID;
        public boolean enabled2;
        public volatile String label2 = "";
        public volatile BackgroundClientManager.State state11 = BackgroundClientManager.State.OFFLINE;
        public volatile String label3 = "";
        public volatile String label4 = "";
        public volatile long stamp1;
        public volatile long stamp2;
        public volatile long stamp3 = -1L;
        public volatile double coord;
        public volatile double coord2;
        public volatile double coord3;
        public volatile float ratio5;
        public volatile float ratio6;
        public volatile float ratio7 = 20.0F;
        public volatile int count8 = 20;
        public volatile int count9;
        public final ItemStack[] itemStackArray = new ItemStack[46];
        public final Deque deque1;
        public volatile Object state12;
        public volatile boolean enabled3;
        public volatile boolean enabled4;
        public int count10;
        public int count11;
        public int count12;

        public Bot(String str) {
            this.deque1 = new ArrayDeque();
            this.label1 = str;
            this.uUID = UUIDUtil.createOfflinePlayerUUID(str);
            ItemStack[] stackArr = this.itemStackArray;
            ItemStack empty = ItemStack.EMPTY;
            Arrays.fill(stackArr, empty);
        }

        public synchronized List chat() {
            return (List)chatImpl(this);
        }

        public synchronized void log(String str) {
            logImpl(this, str);
        }

        public int computeIndex7() {
            Object obj = this;
            Object obj2 = obj;
            int i = 0;

            for (int i2 = 9; i2 <= 44; i2++) {
                if (!((BackgroundClientManager.Bot)obj2).itemStackArray[i2].isEmpty()) {
                    i++;
                }
            }

            return i;
                }

        public long computeKey2() {
            Object obj = this;
            BackgroundClientManager.State state = ((BackgroundClientManager.Bot)obj).state11;
            BackgroundClientManager.State online = BackgroundClientManager.State.ONLINE;
            if (state == online && Long.compare(((BackgroundClientManager.Bot)obj).stamp1, 0L) > 0) {
                long obj2 = System.currentTimeMillis();
                long l = ((BackgroundClientManager.Bot)obj).stamp1;
                return (obj2 - l) / 1000L;
            } else {
                return 0L;
            }
                }

        public static Object chatImpl(Object instance) {
            Deque obj = ((BackgroundClientManager.Bot)instance).deque1;
            return new ArrayList(obj);
        }

        public static void logImpl(Object instance, Object obj) {
            Object obj2 = instance;
            Object obj3 = obj;
            if (obj != null && !((String)obj).isBlank()) {
                Deque obj4 = ((BackgroundClientManager.Bot)instance).deque1;
                if (((String)obj).length() > 120) {
                    obj3 = ((String)obj).substring(0, 120);
                }

                obj4.addLast(obj3);

                while (((BackgroundClientManager.Bot)obj2).deque1.size() > 8) {
                    ((BackgroundClientManager.Bot)obj2).deque1.removeFirst();
                }
            }
        }

        public static void execStep943(Object obj, Object obj2, Object obj3) {
            BackgroundClientManager.State obj4 = ((BackgroundClientManager.Bot)obj2).state11;
            BackgroundClientManager.State controlled = BackgroundClientManager.State.CONTROLLED;
            if (obj4 != controlled) {
                ((BackgroundClientManager.Bot)obj2).label3 = (String)obj3;
                boolean flag = ((BackgroundClientManager.Bot)obj2).enabled3;
                BackgroundClientManager.State state;
                if (flag) {
                    state = BackgroundClientManager.State.KICKED;
                } else {
                    state = BackgroundClientManager.State.OFFLINE;
                }

                ((BackgroundClientManager.Bot)obj2).state11 = state;
                long l = System.currentTimeMillis();
                ((BackgroundClientManager.Bot)obj2).stamp2 = l;
                int i = Math.min(((BackgroundClientManager.Bot)obj2).count12, 3);
                int i2 = 100 << i;
                int i3 = Math.min(600, i2);
                ((BackgroundClientManager.Bot)obj2).count10 = i3;
                int i4 = ((BackgroundClientManager.Bot)obj2).count12 + 1;
                ((BackgroundClientManager.Bot)obj2).count12 = i4;
                String str = ("§c" + obj3);
                logImpl(obj2, str);
            }
        }
    }

    public enum Mode {
        MANUAL("Вручную", "Прокси для каждого бота выбирается вручную в его карточке"),
        ROUND("По кругу", "Новые боты по очереди получают живые прокси — у каждого аккаунта свой IP"),
        ONE_PER("1 на прокси", "Каждый прокси достаётся только одному боту, остальные идут без прокси");

        public final String label5;
        public final String label6;

        Mode(String str, String str2) {
            this.label5 = str;
            this.label6 = str2;
        }

        public static Object resolveObject487(Object obj) {
            Enum obj2 = Enum.valueOf(BackgroundClientManager.Mode.class, (String)obj);
            return (BackgroundClientManager.Mode)obj2;
        }

        public static Object resolveObject377() {
            return (BackgroundClientManager.Mode[])values().clone();
        }

        public static Object resolveObject423() {
            BackgroundClientManager.Mode[] obj = new BackgroundClientManager.Mode[3];
            BackgroundClientManager.Mode manual = MANUAL;
            obj[0] = manual;
            BackgroundClientManager.Mode round = ROUND;
            obj[1] = round;
            BackgroundClientManager.Mode onePer = ONE_PER;
            obj[2] = onePer;
            return obj;
        }
    }

    public enum Phase {
        NONE,
        LEAVING_TO_BOT,
        PLAYING_BOT,
        JOINING_SELF;

        public static Object resolveObject126(Object obj) {
            Enum obj2 = Enum.valueOf(BackgroundClientManager.Phase.class, (String)obj);
            return (BackgroundClientManager.Phase)obj2;
        }

        public static Object resolveObject698() {
            return (BackgroundClientManager.Phase[])values().clone();
        }

        public static Object resolveObject101() {
            BackgroundClientManager.Phase[] obj = new BackgroundClientManager.Phase[4];
            BackgroundClientManager.Phase none = NONE;
            obj[0] = none;
            BackgroundClientManager.Phase leavingToBot = LEAVING_TO_BOT;
            obj[1] = leavingToBot;
            BackgroundClientManager.Phase playingBot = PLAYING_BOT;
            obj[2] = playingBot;
            BackgroundClientManager.Phase joiningSelf = JOINING_SELF;
            obj[3] = joiningSelf;
            return obj;
        }
    }

    public enum State {
        OFFLINE("Офлайн"),
        CONNECTING("Подключение…"),
        ONLINE("В игре"),
        KICKED("Кик"),
        CONTROLLED("Вы за ним");

        public final String label7;

        State(String str) {
            this.label7 = str;
        }

        public static Object resolveObject346(Object obj) {
            Enum obj2 = Enum.valueOf(BackgroundClientManager.State.class, (String)obj);
            return (BackgroundClientManager.State)obj2;
        }

        public static Object resolveObject602() {
            return (BackgroundClientManager.State[])values().clone();
        }

        public static Object resolveObject246() {
            BackgroundClientManager.State[] obj = new BackgroundClientManager.State[5];
            BackgroundClientManager.State offline = OFFLINE;
            obj[0] = offline;
            BackgroundClientManager.State connecting = CONNECTING;
            obj[1] = connecting;
            BackgroundClientManager.State online = ONLINE;
            obj[2] = online;
            BackgroundClientManager.State kicked = KICKED;
            obj[3] = kicked;
            BackgroundClientManager.State controlled = CONTROLLED;
            obj[4] = controlled;
            return obj;
        }
    }
}
