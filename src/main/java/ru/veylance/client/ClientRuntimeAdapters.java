package ru.veylance.client;
import ru.veylance.client.account.AccountManager;
import ru.veylance.client.module.movement.AirStuckModule;
import ru.veylance.client.module.visuals.AmbienceModule;
import ru.veylance.client.module.visuals.AnimationsModule;
import ru.veylance.client.module.misc.AppleFarmerModule;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.gui.AuctionHelperOverlay;
import ru.veylance.client.util.AudioPlaybackActivity;
import ru.veylance.client.module.player.AutoBrewModule;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.module.misc.AutoWardenModule;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.visuals.BlockBreakModule;
import ru.veylance.client.util.ChatLineRenderState;
import ru.veylance.client.module.misc.ChestTrackerModule;
import ru.veylance.client.module.visuals.ChunkAnimationModule;
import ru.veylance.client.gui.ClickGuiModuleScreen;
import ru.veylance.client.gui.ClickGuiScreen;
import ru.veylance.client.util.ClientCommandManager;
import ru.veylance.client.util.ClientPacketDelayBuffer;
import ru.veylance.client.util.ClientSessionStats;
import ru.veylance.client.util.UiComponent2;
import ru.veylance.client.util.UiComponent4;
import ru.veylance.client.util.ClientScreen2;
import ru.veylance.client.util.UiComponent7;
import ru.veylance.client.util.ConnectionLookState;
import ru.veylance.client.module.visuals.CrosshairModule;
import ru.veylance.client.util.FakePlayerEntity;
import ru.veylance.client.module.movement.FlyModule;
import ru.veylance.client.module.player.GodModeModule;
import ru.veylance.client.util.GuiLayerGrid;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.module.visuals.HitEffectModule;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.module.combat.killaura.InteractionRotationState;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.gui.InventoryPresetOverlay;
import ru.veylance.client.module.player.ItemScrollerModule;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.visuals.KillEffectModule;
import ru.veylance.client.module.player.LockSlotModule;
import ru.veylance.client.module.combat.killaura.LookRotation;
import ru.veylance.client.script.LuaScriptRuntime;
import ru.veylance.client.module.combat.MaceExploitModule;
import ru.veylance.client.util.MacroManager;
import ru.veylance.client.gui.MenuTheme;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.misc.NameProtectModule;
import ru.veylance.client.neuro.NeuralRotationService;
import ru.veylance.client.neuro.NeuroRotationService;
import ru.veylance.client.module.movement.NoFallModule;
import ru.veylance.client.module.player.NoPushModule;
import ru.veylance.client.module.visuals.NoRenderModule;
import ru.veylance.client.module.movement.NoSlowModule;
import ru.veylance.client.module.movement.NoWebModule;
import ru.veylance.client.account.ProxyChannelHandler;
import ru.veylance.client.account.ProxyManager;
import ru.veylance.client.util.PvpStateTracker;
import ru.veylance.client.module.visuals.ScanWorldModule;
import ru.veylance.client.module.movement.SpiderModule;
import ru.veylance.client.util.TooltipAnimation;
import ru.veylance.client.util.UiSounds;
import ru.veylance.client.module.misc.UnhookModule;
import ru.veylance.client.util.VanillaWidgetSkin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.services.ProfileResult;
import com.mojang.blaze3d.audio.SoundBuffer;
import com.mojang.blaze3d.platform.TextInputManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.util.Attribute;
import io.netty.util.AttributeKey;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.ActiveTextCollector.ClickableStyleFinder;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.TextCursorUtils;
import net.minecraft.client.gui.components.ChatComponent.DisplayMode;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.MenuTabBar.MenuTabButton;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.LevelLoadingScreen.Reason;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState.Node;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.sounds.SoundEngine.PlayResult;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult.Pass;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2i;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import oshi.util.GlobalConfig;
import ru.veylance.mixin.AbstractContainerScreenAccessor1;
import ru.veylance.mixin.ChatComponentAccessor;
import ru.veylance.mixin.EditBoxStaticFieldsAccessor;
import ru.veylance.mixin.LocalPlayerAccessor1;
import ru.veylance.mixin.LocalPlayerAccessor2;
import ru.veylance.mixin.MinecraftAccessor;
import ru.veylance.mixin.PlayerSocialManagerAccessor;
import ru.veylance.client.util.Exceptions;

public final class ClientRuntimeAdapters {
    public static void execStep1020(Object obj, double d, double d2, Object obj2) {
        if (AuctionHelperOverlay.hasMatch13((Screen)obj, d, d2)) {
            ((CallbackInfoReturnable)obj2).setReturnValue(null);
        }

        }

    public static void execStep998(Object obj, int i, int i2, int i3, int i4, int i5, int i6, Object obj2) {
        Object returnValue = ((CallbackInfoReturnable)obj2).getReturnValue();
        boolean flag = returnValue instanceof Vector2i;
        if (flag) {
            AuctionHelperOverlay.process176((Vector2i)returnValue, i3, i5, i6);
        }
        }

    public static Object resolveObject755() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AmbienceModule> clazz = AmbienceModule.class;
        AmbienceModule ambienceModule = (AmbienceModule)instance.getByClass(clazz);
        return ambienceModule != null && ambienceModule.isEnabled() ? ambienceModule : null;
        }

    public static void execStep983(Object obj, Object obj2, Object obj3) {
        if (AnimationsModule.check292()) {
            ((CallbackInfo)obj3).cancel();
            float f = AnimationsModule.compute194();
            Screen screen = (Screen)obj;
            int i = Math.round(192.0F * f);
            int i2 = Math.round(208.0F * f);
            int width = screen.width;
            int height = screen.height;
            int i3 = i << 24 | 1052688;
            int i4 = i2 << 24 | 1052688;
            ((GuiGraphicsExtractor)obj2).fillGradient(0, 0, width, height, i3, i4);
            AnimationsModule.render170((GuiGraphicsExtractor)obj2);
        }

        }

    public static Object resolveObject750(Object obj) {
        ConnectionLookState.Glide obj2 = ((ConnectionLookState.Glide)nxGetObj(obj, "veylance$sentLook"));
        Object obj3;
        if (obj2 == null) {
            obj3 = null;
        } else {
            obj3 = ConnectionLookState.Glide.targetImpl(obj2);
        }

        return obj3;
        }

    public static Object resolveObject751(Object obj, long l) {
        ConnectionLookState.Glide obj2 = ((ConnectionLookState.Glide)nxGetObj(obj, "veylance$sentLook"));
        Object obj3;
        if (obj2 == null) {
            obj3 = null;
        } else {
            obj3 = ConnectionLookState.Glide.resolveObject197(obj2, l);
        }

        return obj3;
        }

    public static void execStep979(Object obj, Object obj2, Object obj3, boolean flag, Object obj4) {
        LookRotation obj5 = ConnectionLookState.resolveLookRotation4((Packet)obj2);
        if (obj5 != null) {
            ConnectionLookState.Glide obj6 = ((ConnectionLookState.Glide)nxGetObj(obj, "veylance$sentLook"));
            long l = System.nanoTime();
            boolean flag2 = obj2 instanceof ServerboundAcceptTeleportationPacket;
            ConnectionLookState.Glide glide = ConnectionLookState.Glide.update(obj6, obj5, l, flag2);
            nxSet(obj, "veylance$sentLook", glide);
        }
        }

    public static void execStep988(Object obj, Object obj2, Object obj3, Object obj4) {
        boolean obj5 = obj3 instanceof ClientboundLoginPacket;
        if (!obj5) {
            boolean obj6 = obj3 instanceof ClientboundRespawnPacket;
            if (!obj6) {
                return;
            }
        }

        nxSet(obj, "veylance$sentLook", (ConnectionLookState.Glide)null);
        }

    public static void execStep1030(Object obj, Object obj2, Object obj3, boolean flag, Object obj4) {
        if (!BackgroundClientManager.check6()) {
            boolean obj5 = obj2 instanceof ServerboundMovePlayerPacket;
            if (!obj5) {
                boolean obj6 = obj2 instanceof ServerboundAcceptTeleportationPacket;
                if (!obj6) {
                    return;
                }
            }

            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer player = minecraft.player;
            if (minecraft.isSameThread() && player != null && player.connection.getConnection() == obj) {
                boolean obj7 = obj2 instanceof ServerboundMovePlayerPacket;
                float f;
                float f2;
                if (obj7) {
                    ServerboundMovePlayerPacket obj8 = (ServerboundMovePlayerPacket)obj2;
                    if (!obj8.hasRotation()) {
                        return;
                    }

                    float yRot = player.getYRot();
                    f = obj8.getYRot(yRot);
                    float xRot = player.getXRot();
                    f2 = obj8.getXRot(xRot);
                } else {
                    f = ((ServerboundAcceptTeleportationPacket)obj2).yRot();
                    f2 = ((ServerboundAcceptTeleportationPacket)obj2).xRot();
                }

                ModuleRegistry instance = ModuleRegistry.INSTANCE;
                Class<AttackAuraModule> clazz = AttackAuraModule.class;
                AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
                if (attackAuraModule != null) {
                    AttackAuraModule.execStep783(attackAuraModule, minecraft, player, f);
                }

                ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
                Class<AutoCrystallModule> clazz2 = AutoCrystallModule.class;
                AutoCrystallModule autoCrystallModule = (AutoCrystallModule)instance2.getByClass(clazz2);
                if (autoCrystallModule != null) {
                    AutoCrystallModule.execStep567(autoCrystallModule, minecraft, player, f, f2);
                }

                ModuleRegistry instance3 = ModuleRegistry.INSTANCE;
                Class<AutoBrewModule> clazz3 = AutoBrewModule.class;
                AutoBrewModule autoBrewModule = (AutoBrewModule)instance3.getByClass(clazz3);
                if (autoBrewModule != null) {
                    AutoBrewModule.onRotationSentImpl(autoBrewModule, minecraft, player, f, f2);
                }

                return;
            }
        }
        }

    public static void execStep1029(Object obj, Object obj2, Object obj3) {
        Minecraft minecraft = Minecraft.getInstance();
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<BlockBreakModule> clazz = BlockBreakModule.class;
        BlockBreakModule blockBreakModule = (BlockBreakModule)instance.getByClass(clazz);
        if (blockBreakModule != null && minecraft.level != null) {
            BlockPos obj4 = ((BlockPos)obj2).immutable();
            BlockState blockState = minecraft.level.getBlockState((BlockPos)obj2);
            blockBreakModule.process276(obj4, blockState);
        }
        }

    public static void execStep971(Object obj, Object obj2, Object obj3, Object obj4, boolean flag, Object obj5, Object obj6) {
        if (obj5 == null && BackgroundClientManager.resumeImpl(BackgroundClientManager.INSTANCE, obj2, obj4)) {
            ((CallbackInfo)obj6).cancel();
        }

        }

    public static float calcScalar146(Object obj, float f) {
        float obj2 = f;
        float[] floats = AnimationsModule.compute193(ChatLineRenderState.currentLine);
        if (floats != null) {
            float obj3 = floats[1];
            obj2 = f * obj3;
        }

        return obj2;
        }

    public static void execStep1011(Object obj, Object obj2, int i, int i2, int i3, int i4, int i5, Object obj3) {
        float obj4 = AnimationsModule.compute192((Screen)obj);
        ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
        ((GuiGraphicsExtractor)obj2).pose().translate(0.0F, obj4);
        Object[] args = new Object[6];
        args[0] = obj2;
        Integer i6 = i;
        args[1] = i6;
        Integer i7 = i2;
        args[2] = i7;
        Integer i8 = i3;
        args[3] = i8;
        Integer i9 = i4;
        args[4] = i9;
        Integer i10 = i5;
        args[5] = i10;
        ((Operation)obj3).call(args);
        ((GuiGraphicsExtractor)obj2).pose().popMatrix();
        }

    public static void execStep991(Object obj, Object obj2, int i, int i2, float f, Object obj3) {
        ((GuiGraphicsExtractor)obj2).pose().pushMatrix();
        Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj2).pose();
        float f2 = AnimationsModule.compute192((Screen)obj);
        matrix3x2fStack.translate(0.0F, f2);
        }

    public static void execStep1007(Object obj, Object obj2, Object obj3, int i, int i2, Object obj4) {
        float obj5 = AnimationsModule.compute192((Screen)obj);
        ((GuiGraphicsExtractor)obj3).pose().pushMatrix();
        ((GuiGraphicsExtractor)obj3).pose().translate(0.0F, obj5);
        Object[] args = new Object[]{obj2, obj3, null, null};
        Integer i3 = i;
        args[2] = i3;
        Integer i4 = i2;
        args[3] = i4;
        ((Operation)obj4).call(args);
        ((GuiGraphicsExtractor)obj3).pose().popMatrix();
        }

    public static void execStep978(Object obj, Object obj2) {
        EditBox input = ((ChatScreen)obj).input;
        String str;
        if (input != null) {
            str = ((ChatScreen)obj).input.getValue();
        } else {
            str = "";
        }

        AnimationsModule.process266(str);
        }

    public static boolean evalCheck530(Object obj, Object obj2) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        int i = (int)((MouseButtonEvent)obj2).x();
        int i2 = (int)((MouseButtonEvent)obj2).y();
        ClickableStyleFinder clickableStyleFinder = new ClickableStyleFinder(font, i, i2);
        boolean shiftDown = ((MouseButtonEvent)obj2).hasShiftDown();
        ClickableStyleFinder clickableStyleFinder2 = clickableStyleFinder.includeInsertions(shiftDown);
        ChatComponent chat = minecraft.gui.hud.getChat();
        int guiScaledHeight = minecraft.getWindow().getGuiScaledHeight();
        int guiTicks = minecraft.gui.hud.getGuiTicks();
        DisplayMode displayMode = ((ChatScreen)obj).displayMode;
        chat.captureClickableText(clickableStyleFinder2, guiScaledHeight, guiTicks, displayMode);
        Style style = clickableStyleFinder2.result();
        return style != null;
        }

    public static boolean evalCheck527(Object obj, Object obj2, double d, double d2) {
        if (((ChatScreen)obj).input.isMouseOver(d, d2)) {
            return true;
        }

        ChatComponent chat = ((Minecraft)obj2).gui.hud.getChat();
        ChatComponentAccessor chatComponentAccessor = (ChatComponentAccessor)chat;
        int linesPerPage = chat.getLinesPerPage();
        int i = chatComponentAccessor.veylance$getTrimmedMessages().size();
        int i2 = chatComponentAccessor.veylance$getChatScrollbarPos();
        int i3 = i - i2;
        int i4 = Math.min(linesPerPage, i3);
        Object obj3 = ((Minecraft)obj2).options.chatLineSpacing().get();
        double d3 = (Double)obj3;
        double d4 = 1.0 + d3;
        int i5 = (int)(9.0 * d4);
        int i6 = Long.compare(((Minecraft)obj2).gui.chatListener().queueSize(), 0L);
        boolean flag = i6 > 0;
        if (i4 == 0 && !flag && !((ChatScreen)obj).displayMode.showRestrictedPrompt) {
            return false;
        }

        Object obj4 = ((Minecraft)obj2).options.chatScale().get();
        double d5 = (Double)obj4;
        int i7 = Mth.floor((((Minecraft)obj2).getWindow().getGuiScaledHeight() - 40) / d5);
        boolean showRestrictedPrompt = ((ChatScreen)obj).displayMode.showRestrictedPrompt;
        byte b;
        if (showRestrictedPrompt) {
            b = 1;
        } else {
            b = 0;
        }

        int obj5 = (i4 + b) * i5;
        int i8 = i7 - obj5;
        Object obj6 = ((Minecraft)obj2).options.chatWidth().get();
        int i9 = Mth.ceil(ChatComponent.getWidth((Double)obj6) / d5) + 8;
        int i10 = d != 0.0 ? (!Double.isNaN(d) && !Double.isNaN(0.0) ? Double.compare(d, 0.0) : -1) : 0;
        if (i10 < 0) {
            return false;
        }

        double obj7 = i9 * d5;
        int i11 = d != obj7 ? (!Double.isNaN(d) && !Double.isNaN(obj7) ? Double.compare(d, obj7) : 1) : 0;
        if (i11 >= 0) {
            return false;
        }

        double obj8 = i8 * d5;
        int i12 = d2 != obj8 ? (!Double.isNaN(d2) && !Double.isNaN(obj8) ? Double.compare(d2, obj8) : -1) : 0;
        if (i12 < 0) {
            return false;
        }

        byte obj9;
        if (flag) {
            obj9 = 9;
        } else {
            obj9 = 0;
        }

        double obj10 = (i7 + obj9) * d5;
        int i13 = d2 != obj10 ? (!Double.isNaN(d2) && !Double.isNaN(obj10) ? Double.compare(d2, obj10) : 1) : 0;
        return i13 < 0;
        }

    public static void execStep1014(Object obj, double d, double d2, double d3, double d4, Object obj2) {
        if (HudRenderer.INSTANCE.editorScroll(d, d2, d4)) {
            Boolean obj3 = true;
            ((CallbackInfoReturnable)obj2).setReturnValue(obj3);
        }

        }

    public static void execStep1026(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<ChestTrackerModule> clazz = ChestTrackerModule.class;
        ChestTrackerModule chestTrackerModule = (ChestTrackerModule)instance.getByClass(clazz);
        if (chestTrackerModule != null) {
            Minecraft minecraft = ((MultiPlayerGameMode)obj).minecraft;
            ChestTrackerModule.execStep148(chestTrackerModule, minecraft, obj2, obj4);
        }
        }

    public static void execStep1037(Object obj, Object obj2, boolean flag, Object obj3) {
        boolean obj4 = flag;
        String str = ((ChatScreen)obj).normalizeChatMessage((String)obj2);
        if (ModuleSuspension.isSuspended() && UnhookModule.check151(str)) {
            ((CallbackInfo)obj3).cancel();
        } else {
            if (!ModuleSuspension.isSuspended()) {
                if (!ClientCommandManager.isLocal(str)) {
                    if (UiComponent4.check2(str)) {
                        ((CallbackInfo)obj3).cancel();
                        if (obj4) {
                            Minecraft.getInstance().gui.hud.getChat().addRecentChat(str);
                        }
                    }
                } else {
                    ((CallbackInfo)obj3).cancel();
                    if (obj4) {
                        Minecraft.getInstance().gui.hud.getChat().addRecentChat(str);
                    }

                    ClientCommandManager.executeImpl(ClientCommandManager.INSTANCE, str);
                }
            }
        }

        }

    public static boolean evalCheck491(Object obj) {
        return !ModuleSuspension.isSuspended() && ClientCommandManager.isLocal(((CommandSuggestions)obj).input.getValue());
        }

    public static void execStep1022(Object obj, Object obj2) {
        if (!ModuleSuspension.isSuspended() && ClientCommandManager.isLocal(((CommandSuggestions)obj).input.getValue())) {
            Boolean obj3 = true;
            ((CallbackInfoReturnable)obj2).setReturnValue(obj3);
        }

        }

    public static void execStep986(Object obj, Object obj2, Object obj3) {
        if (BackgroundClientManager.check6()) {
            ModuleRegistry instance = ModuleRegistry.INSTANCE;
            Class<AutoWardenModule> clazz = AutoWardenModule.class;
            AutoWardenModule autoWardenModule = (AutoWardenModule)instance.getByClass(clazz);
            if (autoWardenModule != null) {
                Minecraft minecraft = Minecraft.getInstance();
                AutoWardenModule.outgoingImpl(autoWardenModule, minecraft, obj2);
            }
        } else {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection != null && connection.getConnection() == obj) {
                label81: {
                    ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
                    Class<AirStuckModule> clazz2 = AirStuckModule.class;
                    AirStuckModule airStuckModule = (AirStuckModule)instance2.getByClass(clazz2);
                    ModuleRegistry instance3 = ModuleRegistry.INSTANCE;
                    Class<MaceExploitModule> clazz3 = MaceExploitModule.class;
                    MaceExploitModule maceExploitModule = (MaceExploitModule)instance3.getByClass(clazz3);
                    if (airStuckModule != null) {
                        Connection obj4 = (Connection)obj;
                        if (AirStuckModule.runStep299(airStuckModule, obj4, obj2)) {
                            break label81;
                        }
                    }

                    if (maceExploitModule != null) {
                        Connection obj5 = (Connection)obj;
                        if (MaceExploitModule.runStep30(maceExploitModule, obj5, obj2)) {
                            break label81;
                        }
                    }

                    ModuleRegistry instance4 = ModuleRegistry.INSTANCE;
                    Class<FlyModule> clazz4 = FlyModule.class;
                    FlyModule flyModule = (FlyModule)instance4.getByClass(clazz4);
                    ModuleRegistry instance5 = ModuleRegistry.INSTANCE;
                    Class<AutoWardenModule> clazz5 = AutoWardenModule.class;
                    AutoWardenModule autoWardenModule2 = (AutoWardenModule)instance5.getByClass(clazz5);
                    if (autoWardenModule2 != null) {
                        Minecraft minecraft2 = Minecraft.getInstance();
                        AutoWardenModule.outgoingImpl(autoWardenModule2, minecraft2, obj2);
                    }

                    if ((flyModule == null || !FlyModule.runStep320(flyModule, obj2))
                        && !GodModeModule.check255(connection, (Packet)obj2)
                        && !ClientPacketDelayBuffer.outgoingImpl(ClientPacketDelayBuffer.INSTANCE, connection, obj2)) {
                        ModuleRegistry instance6 = ModuleRegistry.INSTANCE;
                        Class<NoSlowModule> clazz6 = NoSlowModule.class;
                        NoSlowModule noSlowModule = (NoSlowModule)instance6.getByClass(clazz6);
                        if (noSlowModule != null && NoSlowModule.shouldQueueOutgoingPacketImpl(noSlowModule, obj2)) {
                            ((CallbackInfo)obj3).cancel();
                            return;
                        }

                        ModuleRegistry instance7 = ModuleRegistry.INSTANCE;
                        Class<NoFallModule> clazz7 = NoFallModule.class;
                        NoFallModule noFallModule = (NoFallModule)instance7.getByClass(clazz7);
                        if (noFallModule != null && NoFallModule.runStep274(noFallModule, obj2)) {
                            ((CallbackInfo)obj3).cancel();
                            return;
                        }

                        ModuleRegistry instance8 = ModuleRegistry.INSTANCE;
                        Class<SpiderModule> clazz8 = SpiderModule.class;
                        SpiderModule spiderModule = (SpiderModule)instance8.getByClass(clazz8);
                        if (spiderModule != null) {
                            SpiderModule.execStep63(spiderModule, obj2);
                        }

                        return;
                    }

                    ((CallbackInfo)obj3).cancel();
                    return;
                }

                ((CallbackInfo)obj3).cancel();
                return;
            }
        }

        }

    public static void execStep1021(Object obj, Object obj2, Object obj3, Object obj4, boolean flag, Object obj5) {
        if (BackgroundClientManager.check6()) {
            Object[] obj6 = new Object[]{obj2, obj3, obj4, null};
            Boolean flag2 = flag;
            obj6[3] = flag2;
            ((Operation)obj5).call(obj6);
        } else {
            ClientPacketListener obj7 = Minecraft.getInstance().getConnection();
            NoSlowModule noSlowModule;
            if (obj7 != null && obj7.getConnection() == obj2) {
                ModuleRegistry instance = ModuleRegistry.INSTANCE;
                Class<NoSlowModule> clazz = NoSlowModule.class;
                noSlowModule = (NoSlowModule)instance.getByClass(clazz);
            } else {
                noSlowModule = null;
            }

            if (noSlowModule != null && NoSlowModule.interceptOutgoingPacketImpl(noSlowModule, obj3)) {
                return;
            }

            Object[] obj8 = new Object[]{obj2, obj3, obj4, null};
            Boolean flag3 = flag;
            obj8[3] = flag3;
            ((Operation)obj5).call(obj8);
            if (noSlowModule != null) {
                NoSlowModule.onOutgoingPacketAcceptedImpl(noSlowModule, obj3);
            }

            if (obj7 != null && obj7.getConnection() == obj2) {
                ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
                Class<AirStuckModule> clazz2 = AirStuckModule.class;
                AirStuckModule airStuckModule = (AirStuckModule)instance2.getByClass(clazz2);
                if (airStuckModule != null) {
                    AirStuckModule.execStep885(airStuckModule, obj3);
                }

                ModuleRegistry instance3 = ModuleRegistry.INSTANCE;
                Class<MaceExploitModule> clazz3 = MaceExploitModule.class;
                MaceExploitModule maceExploitModule = (MaceExploitModule)instance3.getByClass(clazz3);
                if (maceExploitModule != null) {
                    MaceExploitModule.execStep369(maceExploitModule, obj3);
                }
            }

            if (obj7 != null && obj7.getConnection() == obj2) {
                ModuleRegistry instance4 = ModuleRegistry.INSTANCE;
                Class<SpiderModule> clazz4 = SpiderModule.class;
                SpiderModule spiderModule = (SpiderModule)instance4.getByClass(clazz4);
                if (spiderModule != null) {
                    SpiderModule.execStep517(spiderModule, obj3);
                }
            }
        }
        }

    public static void execStep1006(Object obj, Object obj2, Object obj3) {
        if (!BackgroundClientManager.check6()) {
            boolean obj4 = obj2 instanceof ClientPacketListener;
            if (obj4) {
                ClientPacketListener obj5 = (ClientPacketListener)obj2;
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.getConnection() == obj5) {
                    ModuleRegistry instance = ModuleRegistry.INSTANCE;
                    Class<SpiderModule> clazz = SpiderModule.class;
                    SpiderModule spiderModule = (SpiderModule)instance.getByClass(clazz);
                    if (spiderModule != null) {
                        SpiderModule.execStep119(spiderModule, obj);
                    }

                    ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
                    Class<AppleFarmerModule> clazz2 = AppleFarmerModule.class;
                    AppleFarmerModule appleFarmerModule = (AppleFarmerModule)instance2.getByClass(clazz2);
                    if (appleFarmerModule != null && AppleFarmerModule.runStep118(appleFarmerModule, minecraft, obj)) {
                        ((CallbackInfo)obj3).cancel();
                        return;
                    }

                    ModuleRegistry instance3 = ModuleRegistry.INSTANCE;
                    Class<FlyModule> clazz3 = FlyModule.class;
                    FlyModule flyModule = (FlyModule)instance3.getByClass(clazz3);
                    ModuleRegistry instance4 = ModuleRegistry.INSTANCE;
                    Class<AutoWardenModule> clazz4 = AutoWardenModule.class;
                    AutoWardenModule autoWardenModule = (AutoWardenModule)instance4.getByClass(clazz4);
                    if ((autoWardenModule == null || !AutoWardenModule.incomingImpl(autoWardenModule, minecraft, obj))
                        && (flyModule == null || !FlyModule.runStep75(flyModule, minecraft, obj))
                        && !ClientPacketDelayBuffer.incomingImpl(ClientPacketDelayBuffer.INSTANCE, obj5, obj)) {
                        ModuleRegistry instance5 = ModuleRegistry.INSTANCE;
                        Class<NoSlowModule> clazz5 = NoSlowModule.class;
                        NoSlowModule noSlowModule = (NoSlowModule)instance5.getByClass(clazz5);
                        if (noSlowModule != null) {
                            NoSlowModule.onIncomingPacketImpl(noSlowModule, obj);
                            if (NoSlowModule.shouldQueueIncomingPacketImpl(noSlowModule, obj)) {
                                ((CallbackInfo)obj3).cancel();
                            }
                        }

                        return;
                    }

                    ((CallbackInfo)obj3).cancel();
                }
            }
        }

        }

    public static void execStep1035(Object obj, Object obj2, int i, int i2, float f, Object obj3) {
        Object obj4;
        Screen screen;
        String str;
        label61: {
            obj4 = obj;
            screen = (Screen)obj;
            if (((ConnectScreen)obj).status != null) {
                ComponentContents contents = ((ConnectScreen)obj).status.getContents();
                boolean flag = contents instanceof TranslatableContents;
                if (flag) {
                    str = ((TranslatableContents)contents).getKey();
                    break label61;
                }
            }

            str = "";
        }

        byte obj5 = -1;
        int i3 = str.hashCode();
        switch (i3) {
            case -1649377505:
                if (str.equals("connect.configuring")) {
                    obj5 = 5;
                }
                break;
            case -1046785012:
                if (str.equals("connect.reconfiguring")) {
                    obj5 = 4;
                }
                break;
            case -1012867359:
                if (str.equals("connect.encrypting")) {
                    obj5 = 0;
                }
                break;
            case -964563102:
                if (str.equals("connect.authorizing")) {
                    obj5 = 1;
                }
                break;
            case 880390516:
                if (str.equals("connect.joining")) {
                    obj5 = 2;
                }
                break;
            case 1508285623:
                if (str.equals("connect.negotiating")) {
                    obj5 = 3;
                }
        }
        byte obj6 = switch (obj5) {
            case 0 -> 1;
            case 1 -> 2;
            case 2, 3, 4, 5 -> 3;
            default -> 0;
        };
        float f2 = i;
        float f3 = i2;
        float[] floats = UiComponent2.compute70((GuiGraphicsExtractor)obj2, obj6, f2, f3);

        for (Object obj7 : screen.children()) {
            GuiEventListener obj8 = (GuiEventListener)obj7;
            boolean flag2 = obj8 instanceof Button;
            if (flag2) {
                Button obj9 = (Button)obj8;
                Button button = ((Button)nxGetObj(obj4, "veylance$copy"));
                byte b;
                if (obj9 == button) {
                    b = 4;
                } else {
                    b = 0;
                }

                int obj10 = Math.round(floats[b]);
                obj9.setX(obj10);
                int i4 = b + 1;
                int i5 = Math.round(floats[i4]);
                obj9.setY(i5);
                int i6 = b + 2;
                int i7 = Math.round(floats[i6]);
                int i8 = Math.max(1, i7);
                obj9.setWidth(i8);
                int i9 = b + 3;
                int i10 = Math.round(floats[i9]);
                int i11 = Math.max(1, i10);
                obj9.setHeight(i11);
            }
        }

        ((CallbackInfo)obj3).cancel();

        }

    public static void execStep972(Object obj) {
        ServerData obj2 = UiComponent2.serverData4;
        if (obj2 != null && obj2.ip != null) {
            KeyboardHandler keyboardHandler = Minecraft.getInstance().keyboardHandler;
            String ip = obj2.ip;
            keyboardHandler.setClipboard(ip);
        }
        }

    public static void execStep1025(Object obj) {
        AbstractContainerScreenAccessor1 obj2 = (AbstractContainerScreenAccessor1)obj;
        Button button = ((Button)nxGetObj(obj, "veylance$dropAll"));
        int i = obj2.veylance$leftPos();
        int i2 = obj2.veylance$imageWidth();
        int width = ((Button)nxGetObj(obj, "veylance$dropAll")).getWidth();
        int i3 = (i2 - width) / 2;
        int i4 = i + i3;
        button.setX(i4);
        Button button2 = ((Button)nxGetObj(obj, "veylance$dropAll"));
        int i5 = obj2.veylance$topPos() - 20;
        button2.setY(i5);
        }

    public static void execStep984(Object obj, Object obj2) {
        if (!ModuleSuspension.isSuspended()) {
            int obj3 = nxGetInt(obj, "veylance$next");
            byte b;
            if (obj3 < 0) {
                b = 9;
            } else {
                b = -1;
            }

            nxSet(obj, "veylance$next", b);
        }
        }

    public static Object resolveObject753(Object obj, Object obj2) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (obj != player) {
            return obj2;
        } else {
            ModuleRegistry instance = ModuleRegistry.INSTANCE;
            Class<AttackAuraModule> clazz = AttackAuraModule.class;
            AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
            if (attackAuraModule != null && AttackAuraModule.runStep368(attackAuraModule)) {
                float obj3 = AttackAuraModule.runStep125(attackAuraModule);
                float f = AttackAuraModule.runStep342(attackAuraModule);
                return Vec3.directionFromRotation(obj3, f);
            } else {
                return obj2;
            }
        }
        }

    public static void execStep973(Object obj, Object obj2, Object obj3, Object obj4) {
        if (GodModeModule.check253((Entity)obj3)) {
            ((CallbackInfo)obj4).cancel();
        } else {
            boolean obj5 = obj3 instanceof FakePlayerEntity;
            if (obj5) {
                FakePlayerEntity obj6 = (FakePlayerEntity)obj3;
                ((CallbackInfo)obj4).cancel();
                FakePlayerEntity.execStep303(obj6, obj2);
            }
        }

        }

    public static void execStep987(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6) {
        boolean obj7 = obj3 instanceof FakePlayerEntity;
        if (obj7 || GodModeModule.check253((Entity)obj3)) {
            Pass pass = InteractionResult.PASS;
            ((CallbackInfoReturnable)obj6).setReturnValue(pass);
        }

        }

    public static void execStep994(Object obj, Object obj2, boolean flag, Object obj3) {
        boolean obj4 = obj2 instanceof FakePlayerEntity;
        if (obj4 || GodModeModule.check253((Entity)obj2)) {
            ((CallbackInfo)obj3).cancel();
        }

        }

    public static boolean evalCheck520(Object obj) {
        ComponentContents contents = ((Screen)obj).getTitle().getContents();
        boolean flag = contents instanceof TranslatableContents;
        return flag && ((TranslatableContents)contents).getKey().equals("createWorld.preparing");
        }

    public static void resetGuiLayerGrid(Object renderState, Object callback) {
        if (GuiLayerGrid.isAvailable()) {
            if (((GuiLayerGrid)nxGetObj(renderState, "veylance$grid")) == null) {
                GuiLayerGrid guiLayerGrid = new GuiLayerGrid();
                nxSet(renderState, "veylance$grid", guiLayerGrid);
            }

            Minecraft minecraft = Minecraft.getInstance();
            Window window;
            if (minecraft != null) {
                window = minecraft.getWindow();
            } else {
                window = null;
            }

            Object last = ((GuiRenderState)renderState).strata.getLast();
            GuiLayerGrid guiLayerGrid2 = ((GuiLayerGrid)nxGetObj(renderState, "veylance$grid"));
            int i;
            if (window != null) {
                i = window.getGuiScaledWidth();
            } else {
                i = 640;
            }

            int obj;
            if (window != null) {
                obj = window.getGuiScaledHeight();
            } else {
                obj = 360;
            }

            guiLayerGrid2.reset(last, i, obj);
            GuiLayerGrid.Layer layer = (GuiLayerGrid.Layer)last;
            GuiLayerGrid guiLayerGrid3 = ((GuiLayerGrid)nxGetObj(renderState, "veylance$grid"));
            layer.veylance$setGrid(guiLayerGrid3);
        }
        }

    public static void navigateGuiAboveIntersectingLayer(Object renderState, Object bounds, Object callback) {
        GuiLayerGrid obj = ((GuiLayerGrid)nxGetObj(renderState, "veylance$grid"));
        Object last = ((GuiRenderState)renderState).strata.getLast();
        if (obj != null && obj.isForRoot(last)) {
            Object obj2 = obj.findTopIntersecting((ScreenRectangle)bounds);
            GuiRenderState guiRenderState = (GuiRenderState)renderState;
            if (obj2 != null) {
                last = obj2;
            }

            GuiLayerGrid.setCurrentNode(guiRenderState, last);
            if (obj2 != null) {
                ((GuiRenderState)renderState).up();
            }

            ((CallbackInfo)callback).cancel();
        }

        }

    public static void initializeGuiLayerNode(Object node, Object parent, Object callback) {
        boolean obj = parent instanceof GuiLayerGrid.Layer;
        if (obj) {
            GuiLayerGrid.Layer obj2 = (GuiLayerGrid.Layer)parent;
            int i = obj2.veylance$depth() + 1;
            nxSet(node, "veylance$depth", i);
            Object obj3 = obj2.veylance$root();
            nxSet(node, "veylance$root", obj3);
        } else {
            nxSet(node, "veylance$root", node);
        }
        }

    public static void indexGuiLayerBounds(Object node, Object bounds) {
        GuiLayerGrid obj = ((GuiLayerGrid.Layer)((Object)nxGetObj(node, "veylance$root"))).veylance$grid();
        if (obj != null) {
            int obj2 = nxGetInt(node, "veylance$depth");
            Object obj3 = ((Object)nxGetObj(node, "veylance$root"));
            obj.add((ScreenRectangle)bounds, node, obj2, obj3);
        }
        }

    public static void execStep1009(Object obj, Object obj2, Object obj3, Object obj4) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<HitEffectModule> clazz = HitEffectModule.class;
        HitEffectModule hitEffectModule = (HitEffectModule)instance.getByClass(clazz);
        if (hitEffectModule != null) {
            hitEffectModule.apply24((Player)obj2, (Entity)obj3);
        }

        ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
        Class<KillEffectModule> clazz2 = KillEffectModule.class;
        KillEffectModule killEffectModule = (KillEffectModule)instance2.getByClass(clazz2);
        if (killEffectModule != null) {
            killEffectModule.onAttack((Player)obj2, (Entity)obj3);
        }

        NeuralRotationService.recordAttackImpl(NeuralRotationService.get(), obj3);
        NeuroRotationService.onAttackImpl(NeuroRotationService.get(), obj3);
        ModuleRegistry instance3 = ModuleRegistry.INSTANCE;
        Class<ScanWorldModule> clazz3 = ScanWorldModule.class;
        ScanWorldModule scanWorldModule = (ScanWorldModule)instance3.getByClass(clazz3);
        if (scanWorldModule != null) {
            scanWorldModule.process335((Player)obj2, (Entity)obj3);
        }
        }

    public static void execStep975(Object obj, Object obj2) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        if (inventoryMoveModule != null && InventoryMoveModule.runStep384(inventoryMoveModule)) {
            Pass pass = InteractionResult.PASS;
            ((CallbackInfoReturnable)obj2).setReturnValue(pass);
        }

        }

    public static void execStep996(Object obj, Object obj2) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        if (inventoryMoveModule != null && InventoryMoveModule.runStep384(inventoryMoveModule)) {
            ((CallbackInfo)obj2).cancel();
        }

        }

    public static void execStep985(Object obj, Object obj2) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        if (inventoryMoveModule != null && InventoryMoveModule.runStep384(inventoryMoveModule)) {
            Boolean obj3 = false;
            ((CallbackInfoReturnable)obj2).setReturnValue(obj3);
        }

        }

    public static void execStep1015(Object obj, Object obj2, boolean flag, Object obj3) {
        Screen obj4 = (Screen)obj;
        double d = ((MouseButtonEvent)obj2).x();
        double d2 = ((MouseButtonEvent)obj2).y();
        int i = ((MouseButtonEvent)obj2).button();
        if (!UiComponent7.check23(obj4, d, d2, i)) {
            double obj5 = ((MouseButtonEvent)obj2).x();
            double d3 = ((MouseButtonEvent)obj2).y();
            int i2 = ((MouseButtonEvent)obj2).button();
            if (!AuctionHelperOverlay.check120(obj4, obj5, d3, i2)) {
                double obj6 = ((MouseButtonEvent)obj2).x();
                double d4 = ((MouseButtonEvent)obj2).y();
                int i3 = ((MouseButtonEvent)obj2).button();
                if (!InventoryPresetOverlay.onMouseClick(obj4, obj6, d4, i3)) {
                    return;
                }
            }
        }

        Boolean obj7 = true;
        ((CallbackInfoReturnable)obj3).setReturnValue(obj7);

        }

    public static void execStep1002(Object obj, double d, double d2, double d3, double d4, Object obj2) {
        Screen obj3 = (Screen)obj;
        if (UiComponent7.check24(obj3, d, d2, d4) || InventoryPresetOverlay.onMouseScroll(obj3, d, d2, d4)) {
            Boolean obj4 = true;
            ((CallbackInfoReturnable)obj2).setReturnValue(obj4);
        }

        }

    public static void execStep1023(Object obj, Object obj2, int i, int i2, Object obj3) {
        Screen obj4 = (Screen)obj;
        InventoryPresetOverlay.renderSlotHighlights(obj4, (GuiGraphicsExtractor)obj2);
        ChestTrackerModule.render161(obj4, (GuiGraphicsExtractor)obj2);
        }

    public static void execStep1017(Object obj, Object obj2, int i, int i2, Object obj3) {
        Screen obj4 = (Screen)obj;
        boolean isQuickCrafting = ((AbstractContainerScreen)obj).isQuickCrafting;
        Set quickCraftSlots = ((AbstractContainerScreen)obj).quickCraftSlots;
        InventoryPresetOverlay.renderGhostItems(obj4, (GuiGraphicsExtractor)obj2, isQuickCrafting, quickCraftSlots);
        ChestTrackerModule.render162(obj4, (GuiGraphicsExtractor)obj2);
        }

    public static void execStep977(Object obj, Object obj2, int i, int i2, Object obj3) {
        Screen obj4 = (Screen)obj;
        Slot hoveredSlot = ((AbstractContainerScreen)obj).hoveredSlot;
        InventoryPresetOverlay.renderMissingSlotTooltip(obj4, (GuiGraphicsExtractor)obj2, hoveredSlot, i, i2);
        }

    public static void execStep1008(Object obj, Object obj2, int i, int i2, float f, Object obj3) {
        Screen obj4 = (Screen)obj;
        boolean flag = obj4 instanceof AbstractContainerScreen;
        if (flag) {
            InventoryPresetOverlay.render(obj4, (GuiGraphicsExtractor)obj2, i, i2);
            AuctionHelperOverlay.render158(obj4, (GuiGraphicsExtractor)obj2, i, i2);
            UiComponent7.render44(obj4, (GuiGraphicsExtractor)obj2, i, i2);
        }
        }

    public static void execStep999(Object obj, Object obj2, Object obj3) {
        if (((MouseButtonEvent)obj2).button() == 1) {
            nxSet(obj, "veylance$dragging", false);
            nxSet(obj, "veylance$slot", -1);
        }
        }

    public static boolean evalCheck539(Object obj) {
        return ItemScrollerModule.active() != null && Minecraft.getInstance().hasShiftDown();
        }

    public static boolean evalCheck490(Object obj, boolean flag) {
        boolean obj2 = flag;
        AbstractContainerScreenAccessor1 abstractContainerScreenAccessor1 = (AbstractContainerScreenAccessor1)obj;
        double d = nxGetDouble(obj, "veylance$mouseX");
        double d2 = nxGetDouble(obj, "veylance$mouseY");
        Slot slot = abstractContainerScreenAccessor1.veylance$getHoveredSlot(d, d2);
        int i;
        if (slot == null) {
            i = -1;
        } else {
            i = slot.index;
        }

        int obj3 = nxGetInt(obj, "veylance$slot");
        if (i != obj3) {
            nxSet(obj, "veylance$slot", i);
            nxSet(obj, "veylance$done", false);
        }

        if (slot == null) {
            return false;
        }

        if (!slot.hasItem()) {
            return false;
        }

        if (nxGetBool(obj, "veylance$done")) {
            return false;
        }

        ItemScrollerModule obj4 = ItemScrollerModule.active();
        long l = System.currentTimeMillis();
        if (!obj2 && obj4 != null) {
            long obj5 = nxGetLong(obj, "veylance$lastClick");
            long l2 = l - obj5;
            long l3 = ItemScrollerModule.runStep84(obj4);
            if (Long.compare(l2, l3) < 0) {
                return false;
            }
        }

        int index = slot.index;
        ContainerInput quickMove = ContainerInput.QUICK_MOVE;
        ((AbstractContainerScreen)obj).slotClicked(slot, index, 0, quickMove);
        nxSet(obj, "veylance$lastClick", l);
        nxSet(obj, "veylance$done", true);
        return true;
        }

    public static void execStep990(Object obj, long l, int i, Object obj2, Object obj3) {
        if (Long.compare(l, 0L) != 0 && ((KeyboardHandler)obj).minecraft.getWindow() != null) {
            long obj4 = ((KeyboardHandler)obj).minecraft.getWindow().handle();
            if (Long.compare(l, obj4) == 0) {
                if (ModuleSuspension.isSuspended()) {
                    ModuleRegistry instance = ModuleRegistry.INSTANCE;
                    Minecraft minecraft = ((KeyboardHandler)obj).minecraft;
                    int i2 = ((KeyEvent)obj2).key();
                    instance.update25(minecraft, i2, i);
                    return;
                }

                int obj5 = ((KeyEvent)obj2).key();
                label69:
                if (obj5 == 229) {
                    Screen obj6 = ((KeyboardHandler)obj).minecraft.gui.screen();
                    boolean flag = obj6 instanceof ClickGuiScreen;
                    if (flag) {
                        ClickGuiScreen obj7 = (ClickGuiScreen)obj6;
                        if (!obj7.capturesInput()) {
                            if (i == 1) {
                                obj7.onClose();
                            }

                            if (i == 1 || i == -1) {
                                ((CallbackInfo)obj3).cancel();
                                return;
                            }
                            break label69;
                        }
                    }

                    if (i == 1
                        && obj6 == null
                        && ((KeyboardHandler)obj).minecraft.level != null
                        && ((KeyboardHandler)obj).minecraft.player != null
                        && ((KeyboardHandler)obj).minecraft.gui.overlay() == null
                        && !((KeyboardHandler)obj).minecraft.isPaused()
                        && ((KeyboardHandler)obj).minecraft.isWindowActive()) {
                        Gui gui = ((KeyboardHandler)obj).minecraft.gui;
                        ClickGuiModuleScreen clickGuiModuleScreen = new ClickGuiModuleScreen();
                        gui.setScreen(clickGuiModuleScreen);
                        UiSounds.play(UiSounds.Sound.GUI_OPEN);
                        ((CallbackInfo)obj3).cancel();
                        return;
                    }
                }

                ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
                Minecraft minecraft2 = ((KeyboardHandler)obj).minecraft;
                int i3 = ((KeyEvent)obj2).key();
                instance2.update25(minecraft2, i3, i);
                MacroManager instance3 = MacroManager.INSTANCE;
                Minecraft minecraft3 = ((KeyboardHandler)obj).minecraft;
                int i4 = ((KeyEvent)obj2).key();
                boolean shiftDown = ((KeyEvent)obj2).hasShiftDown();
                boolean controlDown = ((KeyEvent)obj2).hasControlDown();
                boolean altDown = ((KeyEvent)obj2).hasAltDown();
                MacroManager.keyImpl(instance3, minecraft3, i4, i, shiftDown, controlDown, altDown);
                if (((KeyboardHandler)obj).minecraft.gui.screen() == null && i != -1) {
                    LuaScriptRuntime instance4 = LuaScriptRuntime.INSTANCE;
                    String str = KeybindNames.bind(((KeyEvent)obj2).key());
                    boolean flag2 = i == 1;
                    LuaScriptRuntime.keyImpl(instance4, str, flag2);
                }

                return;
            }
        }

        }

    public static Object resolveObject749(byte[] var0_arg) {
        Object obj = var0_arg;
        Object obj2 = obj;

        try {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream((byte[])obj2);

            try (JOrbisAudioStream jOrbisAudioStream = new JOrbisAudioStream(byteArrayInputStream)) {
                ByteBuffer obj3 = jOrbisAudioStream.readAll();
                AudioFormat format = jOrbisAudioStream.getFormat();
                return new SoundBuffer(obj3, format);
            }
        } catch (Throwable failure3) {
            if (failure3 instanceof IOException ioEx) {
                throw Exceptions.rethrow(new CompletionException(ioEx));
            } else {
                throw Exceptions.rethrow(failure3);
            }
        }


        }

    public static void execStep1019(Object obj, Object obj2, int i, int i2, float f, Object obj3) {
        Reason reason = ((LevelLoadingScreen)obj).reason;
        Reason other = Reason.OTHER;
        if (reason == other) {
            VanillaWidgetSkin.backdrop((GuiGraphicsExtractor)obj2);
            int i3 = ((GuiGraphicsExtractor)obj2).guiWidth();
            int i4 = ((GuiGraphicsExtractor)obj2).guiHeight();
            VanillaWidgetSkin.tint((GuiGraphicsExtractor)obj2, 0, 0, i3, i4);
            ((CallbackInfo)obj3).cancel();
        }

        }

    public static void execStep1000(Object obj, Object obj2, boolean flag, Object obj3) {
        LockSlotModule obj4 = LockSlotModule.active();
        int selectedSlot = ((LocalPlayer)obj2).getInventory().getSelectedSlot();
        if (obj4 != null) {
            ItemStack item = ((LocalPlayer)obj2).getInventory().getItem(selectedSlot);
            if (LockSlotModule.runStep59(obj4, item, selectedSlot)) {
                ((CallbackInfo)obj3).cancel();
            }
        }

        }

    public static void execStep1018(Object obj, Object obj2, Object obj3) {
        LockSlotModule obj4 = LockSlotModule.active();
        Minecraft minecraft = Minecraft.getInstance();
        if (obj4 != null
            && ((AbstractContainerScreen)obj).hoveredSlot != null
            && ((AbstractContainerScreen)obj).hoveredSlot.hasItem()
            && minecraft.options.keyDrop.matches((KeyEvent)obj2)) {
            boolean obj5 = ((AbstractContainerScreen)obj).hoveredSlot.container instanceof Inventory;
            int i;
            if (obj5) {
                i = ((AbstractContainerScreen)obj).hoveredSlot.getContainerSlot();
            } else {
                i = -1;
            }

            ItemStack item = ((AbstractContainerScreen)obj).hoveredSlot.getItem();
            if (LockSlotModule.runStep59(obj4, item, i)) {
                Boolean obj6 = true;
                ((CallbackInfoReturnable)obj3).setReturnValue(obj6);
            }
        }

        }

    public static void execStep976(Object obj, Object obj2) {
        if (System.getProperty("os.name", "").startsWith("Windows")) {
            Integer obj3 = 2000;
            GlobalConfig.set("oshi.util.wmi.timeout", obj3);
        }
        }

    public static void execStep1027(Object obj, Object obj2, Object obj3) {
        if (((AbstractSelectionList)obj).minecraft.level == null) {
            AbstractSelectionList obj4 = (AbstractSelectionList)obj;
            int x = obj4.getX();
            int y = obj4.getY();
            int right = obj4.getRight();
            int bottom = obj4.getBottom();
            VanillaWidgetSkin.fillListBackground((GuiGraphicsExtractor)obj2, x, y, right, bottom);
            ((CallbackInfo)obj3).cancel();
        }

        }

    public static void execStep1028(Object obj, Object obj2, Object obj3) {
        if (((AbstractSelectionList)obj).minecraft.level == null) {
            AbstractSelectionList obj4 = (AbstractSelectionList)obj;
            int x = obj4.getX();
            int y = obj4.getY();
            int right = obj4.getRight();
            int bottom = obj4.getBottom();
            VanillaWidgetSkin.drawListBorders((GuiGraphicsExtractor)obj2, x, y, right, bottom);
            ((CallbackInfo)obj3).cancel();
        }

        }

    public static void execStep989(Object obj, Object obj2, float f, Object obj3) {
        if (((Screen)obj).minecraft.level == null && !ModuleSuspension.isSuspended()) {
            VanillaWidgetSkin.backdrop((GuiGraphicsExtractor)obj2);
            ((CallbackInfo)obj3).cancel();
        }

        }

    public static void execStep1033(Object obj, Object obj2, Object obj3) {
        boolean obj4 = obj instanceof ConnectScreen;
        if (!obj4) {
            boolean obj5 = obj instanceof LevelLoadingScreen;
            if (!obj5) {
                boolean obj6 = obj instanceof GenericMessageScreen;
                if (!obj6) {
                    return;
                }
            }
        }

        ((CallbackInfo)obj3).cancel();

        }

    public static void execStep1010(Object obj, Object obj2, int i, int i2, int i3, int i4, Object obj3) {
        if (((Screen)obj).minecraft.level == null && !ModuleSuspension.isSuspended()) {
            VanillaWidgetSkin.tint((GuiGraphicsExtractor)obj2, i, i2, i3, i4);
            ((CallbackInfo)obj3).cancel();
        }

        }

    public static void execStep1016(Object obj, Object obj2, Object obj3, int i, int i2, int i3, int i4, int i5, Object obj4) {
        GuiGraphicsExtractor obj5 = (GuiGraphicsExtractor)obj;
        ScreenRectangle screenRectangle = ((GuiGraphicsExtractor)obj).scissorStack.peek();
        if (VanillaWidgetSkin.sprite(obj5, (Identifier)obj3, i, i2, i3, i4, i5, screenRectangle)) {
            ((CallbackInfo)obj4).cancel();
        }

        }

    public static void execStep1024(Object obj, Object obj2, Object obj3) {
        if (((SoundInstance)obj2).isRelative()) {
            Identifier identifier = ((SoundInstance)obj2).getIdentifier();
            Object UI_BUTTON_CLICKValue = SoundEvents.UI_BUTTON_CLICK.value();
            Identifier id = ((SoundEvent)UI_BUTTON_CLICKValue).location();
            if (identifier.equals(id) && UiSounds.click()) {
                PlayResult started = PlayResult.STARTED;
                ((CallbackInfoReturnable)obj3).setReturnValue(started);
            }
        }

        }

    public static void execStep1012(Object obj, Object obj2, int i, int i2, float f, Object obj3) {
        Object obj4 = obj2;
        int i3 = i;
        int i4 = i2;
        float f2 = f;
        if (ClientScreen2.active()) {
            ((CallbackInfo)obj3).cancel();
            GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
            int y = ((MenuTabBar)obj).layout.getY();
            int height = ((MenuTabBar)obj).layout.getHeight();
            int i5 = y + height;
            float f3 = i5 - 1;
            float f4 = ((GuiGraphicsExtractor)obj2).guiWidth();
            instance.render191((GuiGraphicsExtractor)obj2, 0.0F, f3, f4, 1.0F, 0.0F, 452984831);
            TabButton tabButton = null;

            for (Object obj5 : ((MenuTabBar)obj).tabButtons) {
                TabButton obj6 = (TabButton)obj5;
                obj6.extractRenderState((GuiGraphicsExtractor)obj4, i3, i4, f2);
                if (obj6.isSelected()) {
                    tabButton = obj6;
                }
            }

            if (tabButton != null) {
                long obj7 = System.nanoTime();
                int i6 = Long.compare(nxGetLong(obj, "veylance$last"), 0L);
                float f5;
                if (i6 == 0) {
                    f5 = 0.016F;
                } else {
                    long obj8 = nxGetLong(obj, "veylance$last");
                    float f6 = (float)(obj7 - obj8) / 1.0E9F;
                    f5 = Math.min(0.1F, f6);
                }

                nxSet(obj, "veylance$last", obj7);
                float f7 = ClientScreen2.width(tabButton.getMessage().getVisualOrderText(), false) + 10.0F;
                float f8 = Math.min(tabButton.getWidth() - 8, f7);
                float x = tabButton.getX();
                float f9 = (tabButton.getWidth() - f8) * 0.5F;
                float f10 = x + f9;
                if (Float.isNaN(nxGetFloat(obj, "veylance$lineX"))) {
                    nxSet(obj, "veylance$lineX", f10);
                    nxSet(obj, "veylance$lineW", f8);
                }

                float obj9 = MenuTheme.approach(nxGetFloat(obj, "veylance$lineX"), f10, f5, 14.0F);
                nxSet(obj, "veylance$lineX", obj9);
                float f11 = MenuTheme.approach(nxGetFloat(obj, "veylance$lineW"), f8, f5, 14.0F);
                nxSet(obj, "veylance$lineW", f11);
                float f12 = nxGetFloat(obj, "veylance$lineX");
                float f13 = i5 - 2.5F;
                float f14 = nxGetFloat(obj, "veylance$lineW");
                int i7 = MenuTheme.accent();
                instance.render191((GuiGraphicsExtractor)obj4, f12, f13, f14, 2.5F, 1.25F, i7);
            }
        }

        }

    public static void execStep982(Object obj, Object obj2, int i, int i2, float f, Object obj3) {
        if (ClientScreen2.active()) {
            ((CallbackInfo)obj3).cancel();
            long l = System.nanoTime();
            int i3 = Long.compare(nxGetLong(obj, "veylance$last"), 0L);
            float f2;
            if (i3 == 0) {
                f2 = 0.016F;
            } else {
                long obj4 = nxGetLong(obj, "veylance$last");
                float f3 = (float)(l - obj4) / 1.0E9F;
                f2 = Math.min(0.1F, f3);
            }

            nxSet(obj, "veylance$last", l);
            boolean flag;
            if (((MenuTabButton)obj).active && ((MenuTabButton)obj).isHovered()) {
                flag = true;
            } else {
                flag = false;
            }

            float obj5 = nxGetFloat(obj, "veylance$hover");
            float f4;
            if (flag) {
                f4 = 1.0F;
            } else {
                f4 = 0.0F;
            }

            float obj6 = MenuTheme.approach(obj5, f4, f2, 16.0F);
            nxSet(obj, "veylance$hover", obj6);
            float f5 = nxGetFloat(obj, "veylance$selected");
            int i4 = f5 != 0.0F ? (!Float.isNaN(f5) && !Float.isNaN(0.0F) ? Float.compare(f5, 0.0F) : 1) : 0;
            if (i4 < 0) {
                boolean selected = ((MenuTabButton)obj).isSelected();
                float f6;
                if (selected) {
                    f6 = 1.0F;
                } else {
                    f6 = 0.0F;
                }

                nxSet(obj, "veylance$selected", f6);
            }

            float obj7 = nxGetFloat(obj, "veylance$selected");
            boolean selected2 = ((MenuTabButton)obj).isSelected();
            float f7;
            if (selected2) {
                f7 = 1.0F;
            } else {
                f7 = 0.0F;
            }

            float obj8 = MenuTheme.approach(obj7, f7, f2, 12.0F);
            nxSet(obj, "veylance$selected", obj8);
            GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
            float f8 = nxGetFloat(obj, "veylance$hover") * 0.6F;
            float f9 = nxGetFloat(obj, "veylance$selected") * 0.35F;
            float f10 = Math.max(f8, f9);
            int i5 = f10 != 0.01F ? (!Float.isNaN(f10) && !Float.isNaN(0.01F) ? Float.compare(f10, 0.01F) : -1) : 0;
            if (i5 > 0) {
                float obj9 = ((MenuTabButton)obj).getX() + 3;
                float f11 = ((MenuTabButton)obj).getY() + 3;
                float f12 = ((MenuTabButton)obj).getWidth() - 6;
                float f13 = ((MenuTabButton)obj).getHeight() - 6;
                float f14 = 0.08F * f10;
                int i6 = MenuTheme.computeIndex11(16777215, f14);
                instance.render191((GuiGraphicsExtractor)obj2, obj9, f11, f12, f13, 6.0F, i6);
            }

            boolean active = ((MenuTabButton)obj).active;
            int i7;
            if (active) {
                float obj10 = nxGetFloat(obj, "veylance$hover");
                float f15 = nxGetFloat(obj, "veylance$selected");
                float f16 = Math.max(obj10, f15);
                i7 = MenuTheme.mix(-7432797, -657672, f16);
            } else {
                i7 = -10590861;
            }

            FormattedCharSequence visualOrderText = ((MenuTabButton)obj).getMessage().getVisualOrderText();
            int x = ((MenuTabButton)obj).getX();
            int i8 = ((MenuTabButton)obj).getWidth() / 2;
            int i9 = x + i8;
            int y = ((MenuTabButton)obj).getY();
            int i10 = (((MenuTabButton)obj).getHeight() - 8) / 2;
            int i11 = y + i10;
            ClientScreen2.render32((GuiGraphicsExtractor)obj2, visualOrderText, i9, i11, i7, (ScreenRectangle)null);
            ((MenuTabButton)obj).handleCursor((GuiGraphicsExtractor)obj2);
        }

        }

    public static void execStep992(Object obj, Object obj2, int i, int i2, float f, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        if (ClientScreen2.active() && ((EditBox)obj).preeditOverlay == null) {
            ((CallbackInfo)obj3).cancel();
            if (((EditBox)obj).isVisible()) {
                if (((EditBox)obj).isBordered()) {
                    RenderPipeline guiTextured = RenderPipelines.GUI_TEXTURED;
                    boolean focused = ((EditBox)obj).isFocused();
                    Identifier id;
                    if (focused) {
                        id = EditBoxStaticFieldsAccessor.recovery$get$veylance$FIELD_FOCUSED();
                    } else {
                        id = EditBoxStaticFieldsAccessor.recovery$get$veylance$FIELD();
                    }

                    int x = ((EditBox)obj).getX();
                    int y = ((EditBox)obj).getY();
                    int width = ((EditBox)obj).getWidth();
                    int height = ((EditBox)obj).getHeight();
                    ((GuiGraphicsExtractor)obj2).blitSprite(guiTextured, id, x, y, width, height);
                }

                boolean isEditable = ((EditBox)obj).isEditable;
                int i3;
                if (isEditable) {
                    i3 = ((EditBox)obj).textColor;
                } else {
                    i3 = ((EditBox)obj).textColorUneditable;
                }

                int innerWidth = ((EditBox)obj).getInnerWidth();
                String str = ((EditBox)obj).value;
                int cursorPos = ((EditBox)obj).cursorPos;
                int i4 = ((EditBox)obj).value.length();
                int i5 = Math.min(cursorPos, i4);
                float f2 = ClientScreen2.width(str.substring(0, i5));
                float f3 = ClientScreen2.width(((EditBox)obj).value);
                float f4 = nxGetFloat(obj, "veylance$scroll");
                float f5 = f2 - f4;
                float f6 = innerWidth - 2;
                int i6 = f5 != f6 ? (!Float.isNaN(f5) && !Float.isNaN(f6) ? Float.compare(f5, f6) : -1) : 0;
                if (i6 > 0) {
                    float obj6 = innerWidth;
                    float f7 = f2 - obj6 + 2.0F;
                    nxSet(obj, "veylance$scroll", f7);
                }

                float obj7 = nxGetFloat(obj, "veylance$scroll");
                float f8 = f2 - obj7;
                int i7 = f8 != 0.0F ? (!Float.isNaN(f8) && !Float.isNaN(0.0F) ? Float.compare(f8, 0.0F) : 1) : 0;
                if (i7 < 0) {
                    nxSet(obj, "veylance$scroll", f2);
                }

                float obj8 = nxGetFloat(obj, "veylance$scroll");
                float f9 = innerWidth;
                float f10 = f3 - f9 + 2.0F;
                float f11 = Math.max(0.0F, f10);
                float f12 = Math.min(obj8, f11);
                float f13 = Math.max(0.0F, f12);
                nxSet(obj, "veylance$scroll", f13);
                float textX = ((EditBox)obj).textX;
                float f14 = nxGetFloat(obj, "veylance$scroll");
                float f15 = textX - f14;
                float f16 = ClientScreen2.measure2(((EditBox)obj).textY);
                int i8 = ((EditBox)obj).textX - 1;
                int y2 = ((EditBox)obj).getY();
                int i9 = ((EditBox)obj).textX + innerWidth + 1;
                int y3 = ((EditBox)obj).getY();
                int height2 = ((EditBox)obj).getHeight();
                int i10 = y3 + height2;
                ((GuiGraphicsExtractor)obj2).enableScissor(i8, y2, i9, i10);

                try {
                    int highlightPos = ((EditBox)obj4).highlightPos;
                    int cursorPos2 = ((EditBox)obj4).cursorPos;
                    if (highlightPos != cursorPos2) {
                        int highlightPos2 = ((EditBox)obj4).highlightPos;
                        int cursorPos3 = ((EditBox)obj4).cursorPos;
                        int i11 = Math.min(highlightPos2, cursorPos3);
                        int highlightPos3 = ((EditBox)obj4).highlightPos;
                        int cursorPos4 = ((EditBox)obj4).cursorPos;
                        int i12 = Math.max(highlightPos3, cursorPos4);
                        String str2 = ((EditBox)obj4).value;
                        int i13 = ((EditBox)obj4).value.length();
                        int i14 = Math.min(i11, i13);
                        float f17 = ClientScreen2.width(str2.substring(0, i14));
                        String str3 = ((EditBox)obj4).value;
                        int i15 = ((EditBox)obj4).value.length();
                        int i16 = Math.min(i12, i15);
                        float f18 = ClientScreen2.width(str3.substring(0, i16));
                        int i17 = (int)Math.floor(f15 + f17);
                        int i18 = ((EditBox)obj4).textY - 1;
                        int i19 = (int)Math.ceil(f15 + f18);
                        int i20 = ((EditBox)obj4).textY + 9;
                        int i21 = ClientScreen2.accent(0.4F);
                        ((GuiGraphicsExtractor)obj5).fill(i17, i18, i19, i20, i21);
                    }

                    if (!((EditBox)obj4).value.isEmpty()) {
                        String obj9 = ((EditBox)obj4).value;
                        ClientScreen2.render33((GuiGraphicsExtractor)obj5, obj9, f15, f16, i3);
                    } else if (((EditBox)obj4).hint != null && !((EditBox)obj4).isFocused()) {
                        FormattedCharSequence visualOrderText = ((EditBox)obj4).hint.getVisualOrderText();
                        float textX2 = ((EditBox)obj4).textX;
                        int textY = ((EditBox)obj4).textY;
                        ClientScreen2.left((GuiGraphicsExtractor)obj5, visualOrderText, textX2, textY, i3);
                    }

                    if (((EditBox)obj4).suggestion != null) {
                        int cursorPos5 = ((EditBox)obj4).cursorPos;
                        int i22 = ((EditBox)obj4).value.length();
                        if (cursorPos5 >= i22) {
                            String suggestion = ((EditBox)obj4).suggestion;
                            float f19 = f15 + f3 + 1.0F;
                            ClientScreen2.render33((GuiGraphicsExtractor)obj5, suggestion, f19, f16, -8355712);
                        }
                    }
                } catch (Throwable failure) {
                    ((GuiGraphicsExtractor)obj2).disableScissor();
                    throw Exceptions.rethrow(failure);
                }

                ((GuiGraphicsExtractor)obj2).disableScissor();
                float f20 = f15 + f2;
                if (((EditBox)obj).isFocused()) {
                    long millis = Util.getMillis();
                    long focusedTime = ((EditBox)obj).focusedTime;
                    if (TextCursorUtils.isCursorVisible(millis - focusedTime)) {
                        int obj10 = (int)Math.floor(f20);
                        int i23 = ((EditBox)obj).textY - 1;
                        int i24 = (int)Math.floor(f20) + 1;
                        int i25 = ((EditBox)obj).textY + 9;
                        ((GuiGraphicsExtractor)obj2).fill(obj10, i23, i24, i25, i3);
                    }
                }

                if (((EditBox)obj).isHovered()) {
                    boolean isEditable2 = ((EditBox)obj).isEditable;
                    CursorType cursorType;
                    if (isEditable2) {
                        cursorType = CursorTypes.IBEAM;
                    } else {
                        cursorType = CursorTypes.NOT_ALLOWED;
                    }

                    ((GuiGraphicsExtractor)obj2).requestCursor(cursorType);
                }

                if (((EditBox)obj).canConsumeInput()) {
                    TextInputManager obj11 = Minecraft.getInstance().textInputManager();
                    int i26 = (int)f20;
                    int textY2 = ((EditBox)obj).textY;
                    int i27 = (int)f20 + 1;
                    int i28 = ((EditBox)obj).textY + 10;
                    obj11.setTextInputArea(i26, textY2, i27, i28);
                }
            }
        }


        }

    public static boolean evalCheck513(Object obj) {
        return ClientScreen2.check16(Minecraft.getInstance().gui.screen()) && ((EditBox)obj).preeditOverlay == null;
        }

    public static void execStep1032(Object obj, Object obj2, Object obj3, int i, int i2, Object obj4, Object obj5, boolean flag, Object obj6) {
        TooltipAnimation.begin((GuiGraphicsExtractor)obj, (Font)obj2, (List)obj3, i, i2, (ClientTooltipPositioner)obj4, (Identifier)obj5, flag);
        }

    public static void execStep1036(Object obj, Object obj2) {
        Gui gui = Minecraft.getInstance().gui;
        Overlay overlay2;
        if (gui == null) {
            overlay2 = null;
        } else {
            overlay2 = Minecraft.getInstance().gui.overlay();
        }

        if (overlay2 != null || AudioPlaybackActivity.active()) {
            if (((MusicManager)obj).currentMusic != null) {
                ((MusicManager)obj).stopPlaying();
            }

            ((CallbackInfo)obj2).cancel();
        }

        }

    public static void execStep968(Object obj, Object obj2, int i, int i2, float f, Object obj3) {
        Object obj4 = obj2;
        int i3 = i;
        int i4 = i2;
        float f2 = f;
        Object obj5 = obj3;
        NameProtectModule.process193();

        try {
            Object[] obj6 = new Object[4];
            obj6[0] = obj4;
            Integer i5 = i3;
            obj6[1] = i5;
            Integer i6 = i4;
            obj6[2] = i6;
            Float f3 = f2;
            obj6[3] = f3;
            ((Operation)obj5).call(obj6);
        } catch (Throwable failure) {
            NameProtectModule.process195();
            throw Exceptions.rethrow(failure);
        }

        NameProtectModule.process195();


        }

    public static void execStep1004(Object obj, Object obj2) {
        Object obj3 = obj2;
        NameProtectModule.process193();

        try {
            Object[] obj4 = new Object[0];
            ((Operation)obj3).call(obj4);
        } catch (Throwable failure) {
            NameProtectModule.process195();
            throw Exceptions.rethrow(failure);
        }

        NameProtectModule.process195();


        }

    public static void execStep969(Object obj, int i, Object obj2) {
        int obj3 = i;
        Object obj4 = obj2;
        NameProtectModule.process193();

        try {
            Object[] obj5 = new Object[1];
            Integer i2 = obj3;
            obj5[0] = i2;
            ((Operation)obj4).call(obj5);
        } catch (Throwable failure) {
            NameProtectModule.process195();
            throw Exceptions.rethrow(failure);
        }

        NameProtectModule.process195();


        }

    public static int calcNum222(Object obj, int i, Object obj2) {
        int obj3 = i;
        Object obj4 = obj2;
        NameProtectModule.process193();

        int i3;
        try {
            Object[] obj5 = new Object[1];
            Integer i2 = obj3;
            obj5[0] = i2;
            Object obj6 = ((Operation)obj4).call(obj5);
            i3 = (Integer)obj6;
        } catch (Throwable failure) {
            NameProtectModule.process195();
            throw Exceptions.rethrow(failure);
        }

        NameProtectModule.process195();
        return i3;


        }

    public static int calcNum176(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Object obj5 = obj3;
        NameProtectModule.process193();

        int i;
        try {
            Object[] obj6 = new Object[]{obj4};
            Object obj7 = ((Operation)obj5).call(obj6);
            i = (Integer)obj7;
        } catch (Throwable failure) {
            NameProtectModule.process195();
            throw Exceptions.rethrow(failure);
        }

        NameProtectModule.process195();
        return i;


        }

    public static void execStep1034(Object obj, Object obj2, int i, int i2, float f, Object obj3) {
        Object obj4 = obj2;
        int i3 = i;
        int i4 = i2;
        float f2 = f;
        Object obj5 = obj3;
        NameProtectModule.process193();

        try {
            Object[] obj6 = new Object[4];
            obj6[0] = obj4;
            Integer i5 = i3;
            obj6[1] = i5;
            Integer i6 = i4;
            obj6[2] = i6;
            Float f3 = f2;
            obj6[3] = f3;
            ((Operation)obj5).call(obj6);
        } catch (Throwable failure) {
            NameProtectModule.process195();
            throw Exceptions.rethrow(failure);
        }

        NameProtectModule.process195();


        }

    public static void execStep1013(Object obj, double d, double d2, Object obj2) {
        double obj3 = d;
        double d3 = d2;
        Object obj4 = obj2;
        NameProtectModule.process193();

        try {
            Object[] obj5 = new Object[2];
            Double d4 = obj3;
            obj5[0] = d4;
            Double d5 = d3;
            obj5[1] = d5;
            ((Operation)obj4).call(obj5);
        } catch (Throwable failure) {
            NameProtectModule.process195();
            throw Exceptions.rethrow(failure);
        }

        NameProtectModule.process195();


        }

    public static boolean evalCheck470(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Object obj5 = obj3;
        NameProtectModule.process193();

        boolean flag;
        try {
            Object[] obj6 = new Object[]{obj4};
            Object obj7 = ((Operation)obj5).call(obj6);
            flag = (Boolean)obj7;
        } catch (Throwable failure) {
            NameProtectModule.process195();
            throw Exceptions.rethrow(failure);
        }

        NameProtectModule.process195();
        return flag;


        }

    public static boolean evalCheck466(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Object obj5 = obj3;
        NameProtectModule.process193();

        boolean flag;
        try {
            Object[] obj6 = new Object[]{obj4};
            Object obj7 = ((Operation)obj5).call(obj6);
            flag = (Boolean)obj7;
        } catch (Throwable failure) {
            NameProtectModule.process195();
            throw Exceptions.rethrow(failure);
        }

        NameProtectModule.process195();
        return flag;


        }

    public static void execStep1003(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj2;
        Object obj6 = obj3;
        Object obj7 = obj4;
        NameProtectModule.process193();

        try {
            Object[] obj8 = new Object[]{obj5, obj6};
            ((Operation)obj7).call(obj8);
        } catch (Throwable failure) {
            NameProtectModule.process195();
            throw Exceptions.rethrow(failure);
        }

        NameProtectModule.process195();


        }

    public static void execStep1005(Object obj, Object obj2, int i, Object obj3, Object obj4, Object obj5) {
        Object obj6 = obj2;
        int i2 = i;
        Object obj7 = obj3;
        Object obj8 = obj4;
        Object obj9 = obj5;
        NameProtectModule.process192();

        try {
            Object[] obj10 = new Object[4];
            obj10[0] = obj6;
            Integer i3 = i2;
            obj10[1] = i3;
            obj10[2] = obj7;
            obj10[3] = obj8;
            ((Operation)obj9).call(obj10);
        } catch (Throwable failure) {
            NameProtectModule.process194();
            throw Exceptions.rethrow(failure);
        }

        NameProtectModule.process194();


        }

    public static void execStep995(Object obj, Object obj2, double d, double d2, double d3) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<NoPushModule> clazz = NoPushModule.class;
        NoPushModule noPushModule = (NoPushModule)instance.getByClass(clazz);
        if (noPushModule == null || !NoPushModule.runStep322(noPushModule, obj2)) {
            ((Entity)obj2).push(d, d2, d3);
        }
        }

    public static void execStep1031(Object obj, Object obj2, Object obj3) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<NoPushModule> clazz = NoPushModule.class;
        NoPushModule noPushModule = (NoPushModule)instance.getByClass(clazz);
        if (noPushModule != null && NoPushModule.runStep255(noPushModule, obj2)) {
            ((CallbackInfo)obj3).cancel();
        }

        }

    public static void execStep997(Object obj, Object obj2, Object obj3, double d, Object obj4) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<NoPushModule> clazz = NoPushModule.class;
        NoPushModule noPushModule = (NoPushModule)instance.getByClass(clazz);
        if (FluidTags.WATER.equals(obj2) || FluidTags.LAVA.equals(obj2)) {
            if (noPushModule != null && NoPushModule.runStep112(noPushModule, obj3)) {
                ((CallbackInfo)obj4).cancel();
            }
        }

        }

    public static boolean evalCheck544(Object obj, Object obj2, Object obj3) {
        if (MobEffects.WITHER.equals(obj2) && NoRenderModule.hidden(NoRenderModule.Aspect.BLACK_HEARTS)) {
            return false;
        }

        Object[] obj4 = new Object[]{obj, obj2};
        Object obj5 = ((Operation)obj3).call(obj4);
        return (Boolean)obj5;
        }

    public static void execStep1001(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6, boolean flag, Object obj7) {
        NoWebModule obj8 = NoWebModule.active();
        if (obj8 != null) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (obj5 == player) {
                ((CallbackInfo)obj7).cancel();
                NoWebModule.execStep768(obj8, obj4);
                return;
            }
        }

        }

    public static void execStep981(Object obj, Object obj2, Object obj3, Object obj4) {
        ClientSessionStats.recordAttack((Entity)obj3);
        boolean flag = obj3 instanceof Player;
        if (flag) {
            PvpStateTracker.markCombat();
        }

        CrosshairModule.process286((Entity)obj3);
        }

    public static void execStep980(Object obj, Object obj2, Object obj3) {
        Object[] obj4 = new Object[]{obj2, obj3};
        ((Operation)obj).call(obj4);
        }

    public static void execStep993(Object obj, Object obj2, Object obj3) {
        AttributeKey obj4 = ProxyChannelHandler.PROXY_ATTRIBUTE;
        Attribute attribute = ((Channel)obj2).attr(obj4);
        Object andSet = attribute.getAndSet(null);
        ProxyChannelHandler proxyChannelHandler = (ProxyChannelHandler)andSet;
        if (proxyChannelHandler != null) {
            ((Channel)obj2).pipeline().addFirst("veylance_proxy", proxyChannelHandler);
        }
        }

    public static Object resolveObject752(Object obj, Object obj2, int i, Object obj3) {
        Object obj4 = ProxyChannelHandler.PROXY_OVERRIDE.get();
        Optional opt = (Optional)obj4;
        Object obj6;
        if (opt != null) {
            Object obj5 = opt.orElse(null);
            obj6 = (ProxyManager.Proxy)obj5;
        } else {
            obj6 = ProxyManager.activeImpl(ProxyManager.INSTANCE);
        }

        if (obj6 != null && obj2 != null && !((InetAddress)obj2).isLoopbackAddress()) {
            Object hostResult = ProxyManager.Proxy.hostImpl(obj6);
            int portResult = ProxyManager.Proxy.portImpl(obj6);
            InetSocketAddress inetSocketAddress = new InetSocketAddress((String)hostResult, portResult);
            if (inetSocketAddress.isUnresolved()) {
                return ((Bootstrap)obj).connect(inetSocketAddress);
            }

            AttributeKey obj9 = ProxyChannelHandler.PROXY_ATTRIBUTE;
            String hostAddress = ((InetAddress)obj2).getHostAddress();
            ProxyChannelHandler proxyChannelHandler = new ProxyChannelHandler((ProxyManager.Proxy)obj6, hostAddress, i);
            ((Bootstrap)obj).attr(obj9, proxyChannelHandler);
            Object[] args = new Object[]{obj, null, null};
            InetAddress address = inetSocketAddress.getAddress();
            args[1] = address;
            Integer port = inetSocketAddress.getPort();
            args[2] = port;
            Object obj10 = ((Operation)obj3).call(args);
            return (ChannelFuture)obj10;
        } else {
            Object[] obj7 = new Object[]{obj, obj2, null};
            Integer i2 = i;
            obj7[2] = i2;
            Object obj8 = ((Operation)obj3).call(obj7);
            return (ChannelFuture)obj8;
        }
        }

    public static double calcScalar147(Object obj, double d) {
        double obj2 = d;
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<ChunkAnimationModule> clazz = ChunkAnimationModule.class;
        ChunkAnimationModule chunkAnimationModule = (ChunkAnimationModule)instance.getByClass(clazz);
        if (chunkAnimationModule != null && chunkAnimationModule.isValid25()) {
            obj2 = -1.0;
        }

        return obj2;
        }

    public static Object resolveObject748(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj2;
        Object obj6 = obj3;
        Object obj7 = obj4;
        Minecraft minecraft = Minecraft.getInstance();
        boolean flag = obj2 instanceof LocalPlayer;
        if (flag) {
            LocalPlayer obj8 = (LocalPlayer)obj2;
            if (minecraft.player == obj8) {
                float yRot = obj8.getYRot();
                float xRot = obj8.getXRot();

                InteractionResult interactionResult;
                try {
                    InteractionRotationState.Rotation obj11 = InteractionRotationState.resolveRotation(minecraft, obj8, yRot, xRot);
                    float yawResult = InteractionRotationState.Rotation.yawImpl(obj11);
                    obj8.setYRot(yawResult);
                    float pitchResult = InteractionRotationState.Rotation.pitchImpl(obj11);
                    obj8.setXRot(pitchResult);
                    Object[] args = new Object[]{obj5, obj6};
                    Object obj12 = ((Operation)obj7).call(args);
                    interactionResult = (InteractionResult)obj12;
                } catch (Throwable failure) {
                    obj8.setYRot(yRot);
                    obj8.setXRot(xRot);
                    throw Exceptions.rethrow(failure);
                }

                obj8.setYRot(yRot);
                obj8.setXRot(xRot);
                return interactionResult;
            }
        }

        Object[] obj9 = new Object[]{obj2, obj3};
        Object obj10 = ((Operation)obj4).call(obj9);
        return (InteractionResult)obj10;


        }

    public static Object resolveObject754(Object obj) {
        float obj4;
        float f;
        label25: {
            boolean obj2 = obj instanceof ServerboundMovePlayerPacket;
            if (obj2) {
                ServerboundMovePlayerPacket obj3 = (ServerboundMovePlayerPacket)obj;
                if (obj3.hasRotation()) {
                    obj4 = obj3.getYRot(0.0F);
                    f = obj3.getXRot(0.0F);
                    break label25;
                }
            }

            boolean obj5 = obj instanceof ServerboundUseItemPacket;
            if (obj5) {
                ServerboundUseItemPacket obj6 = (ServerboundUseItemPacket)obj;
                obj4 = obj6.yRot();
                f = obj6.xRot();
            } else {
                boolean obj7 = obj instanceof ServerboundAcceptTeleportationPacket;
                if (!obj7) {
                    return null;
                }

                ServerboundAcceptTeleportationPacket obj8 = (ServerboundAcceptTeleportationPacket)obj;
                obj4 = obj8.yRot();
                f = obj8.xRot();
            }
        }

        if (Float.isFinite(obj4) && Float.isFinite(f)) {
            return new LookRotation(f, obj4);
        } else {
            return null;
        }
        }

    public static void execStep445(Object obj, Object obj2) {
        ((LocalPlayer)obj).connection.send((Packet<?>)obj2);
        LocalPlayerAccessor1 localPlayerAccessor1 = (LocalPlayerAccessor1)obj;
        if (((ServerboundMovePlayerPacket)obj2).hasPosition()) {
            double x = ((LocalPlayer)obj).getX();
            double x2 = ((ServerboundMovePlayerPacket)obj2).getX(x);
            localPlayerAccessor1.veylance$setLastSentX(x2);
            double y = ((LocalPlayer)obj).getY();
            double y2 = ((ServerboundMovePlayerPacket)obj2).getY(y);
            localPlayerAccessor1.veylance$setLastSentY(y2);
            double z = ((LocalPlayer)obj).getZ();
            double z2 = ((ServerboundMovePlayerPacket)obj2).getZ(z);
            localPlayerAccessor1.veylance$setLastSentZ(z2);
            localPlayerAccessor1.veylance$setPositionReminder(0);
        }

        if (((ServerboundMovePlayerPacket)obj2).hasRotation()) {
            float obj3 = localPlayerAccessor1.veylance$lastSentYaw();
            float yRot = ((ServerboundMovePlayerPacket)obj2).getYRot(obj3);
            localPlayerAccessor1.veylance$setLastSentYaw(yRot);
            float f = localPlayerAccessor1.veylance$lastSentPitch();
            float xRot = ((ServerboundMovePlayerPacket)obj2).getXRot(f);
            localPlayerAccessor1.veylance$setLastSentPitch(xRot);
        }

        LocalPlayerAccessor2 obj4 = (LocalPlayerAccessor2)obj;
        boolean onGround = ((ServerboundMovePlayerPacket)obj2).isOnGround();
        obj4.veylance$setLastOnGround(onGround);
        boolean flag = ((ServerboundMovePlayerPacket)obj2).horizontalCollision();
        obj4.veylance$setLastHorizontalCollision(flag);
    }

    public static void execStep597(Object obj, Object obj2, Object obj3) {
        MinecraftAccessor obj4 = (MinecraftAccessor)obj2;
        Object nameResult = AccountManager.Account.nameImpl(obj3);
        Object obj5 = AccountManager.Account.resolveObject249(obj3);
        Optional opt = Optional.empty();
        Optional opt2 = Optional.empty();
        User user = new User((String)nameResult, (UUID)obj5, "", opt, opt2);
        obj4.veylance$setUser(user);
        Object obj6 = AccountManager.Account.resolveObject249(obj3);
        Object nameResult2 = AccountManager.Account.nameImpl(obj3);
        GameProfile gameProfile = new GameProfile((UUID)obj6, (String)nameResult2);
        CompletableFuture completableFuture = CompletableFuture.completedFuture(new ProfileResult(gameProfile));
        obj4.veylance$setProfileFuture(completableFuture);
        UserApiService offline = UserApiService.OFFLINE;
        obj4.veylance$setUserApiService(offline);
        CompletableFuture completableFuture2 = CompletableFuture.completedFuture(UserApiService.OFFLINE_PROPERTIES);
        obj4.veylance$setUserPropertiesFuture(completableFuture2);
        ProfileKeyPairManager emptyKeyManager = ProfileKeyPairManager.EMPTY_KEY_MANAGER;
        obj4.veylance$setProfileKeyPairManager(emptyKeyManager);
        ReportEnvironment reportEnvironment = ReportEnvironment.local();
        UserApiService offline2 = UserApiService.OFFLINE;
        ReportingContext reportingContext = ReportingContext.create(reportEnvironment, offline2);
        obj4.veylance$setReportingContext(reportingContext);
        if (((Minecraft)obj2).getPlayerSocialManager() != null) {
            PlayerSocialManagerAccessor playerSocialManager = (PlayerSocialManagerAccessor)((Minecraft)obj2).getPlayerSocialManager();
            UserApiService offline3 = UserApiService.OFFLINE;
            playerSocialManager.veylance$setUserApiService(offline3);
            ((Minecraft)obj2).getPlayerSocialManager().setFriendListEnabled(false);
            ((Minecraft)obj2).getPlayerSocialManager().setAllowFriendRequests(false);
        }
    }

    private static final java.util.concurrent.ConcurrentHashMap<String, java.lang.reflect.Field> NX_FIELD_CACHE = new java.util.concurrent.ConcurrentHashMap<>();

    private static java.lang.reflect.Field nxField(Object obj, String name) {
        Class<?> c = obj.getClass();
        String key = c.getName() + "#" + name;
        return NX_FIELD_CACHE.computeIfAbsent(key, k -> {
            for (Class<?> cur = c; cur != null; cur = cur.getSuperclass()) {
                try {
                    java.lang.reflect.Field f = cur.getDeclaredField(name);
                    f.setAccessible(true);
                    return f;
                } catch (NoSuchFieldException ignored) {}
            }
            throw new RuntimeException("Missing mixin field: " + key);
        });
    }

    private static Object nxGetObj(Object obj, String name) {
        try { return nxField(obj, name).get(obj); } catch (IllegalAccessException e) { throw new RuntimeException(e); }
    }
    private static int nxGetInt(Object obj, String name) {
        try { return nxField(obj, name).getInt(obj); } catch (IllegalAccessException e) { throw new RuntimeException(e); }
    }
    private static float nxGetFloat(Object obj, String name) {
        try { return nxField(obj, name).getFloat(obj); } catch (IllegalAccessException e) { throw new RuntimeException(e); }
    }
    private static double nxGetDouble(Object obj, String name) {
        try { return nxField(obj, name).getDouble(obj); } catch (IllegalAccessException e) { throw new RuntimeException(e); }
    }
    private static long nxGetLong(Object obj, String name) {
        try { return nxField(obj, name).getLong(obj); } catch (IllegalAccessException e) { throw new RuntimeException(e); }
    }
    private static boolean nxGetBool(Object obj, String name) {
        try { return nxField(obj, name).getBoolean(obj); } catch (IllegalAccessException e) { throw new RuntimeException(e); }
    }
    private static void nxSet(Object obj, String name, Object val) {
        try { nxField(obj, name).set(obj, val); } catch (IllegalAccessException e) { throw new RuntimeException(e); }
    }

}

