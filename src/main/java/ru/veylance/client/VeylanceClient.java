package ru.veylance.client;
import ru.veylance.client.gui.AccountSwitchOverlay;
import ru.veylance.client.module.movement.AirStuckModule;
import ru.veylance.client.module.misc.AncientBotModule;
import ru.veylance.client.module.visuals.AnimationsModule;
import ru.veylance.client.module.misc.AppleFarmerModule;
import ru.veylance.client.module.visuals.ArrowsModule;
import ru.veylance.client.module.visuals.AtmosphereModule;
import ru.veylance.client.module.player.AutoAcceptModule;
import ru.veylance.client.module.player.AutoBrewModule;
import ru.veylance.client.util.AutoBuyManager;
import ru.veylance.client.module.misc.AutoDuelModule;
import ru.veylance.client.module.misc.AutoGlowstoneModule;
import ru.veylance.client.module.misc.AutoReznyaModule;
import ru.veylance.client.module.misc.AutoVillagerModule;
import ru.veylance.client.module.misc.AutoWardenModule;
import ru.veylance.client.module.combat.BackTrackModule;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.misc.BaseFinderModule;
import ru.veylance.client.util.BikeRideController;
import ru.veylance.client.module.visuals.BlockBreakModule;
import ru.veylance.client.module.visuals.BlockESPModule;
import ru.veylance.client.module.visuals.BlockOverlayModule;
import ru.veylance.client.util.BlockPreviewAnimation;
import ru.veylance.client.module.misc.ChestTrackerModule;
import ru.veylance.client.module.visuals.ChinaHatModule;
import ru.veylance.client.util.ClientActionQueue;
import ru.veylance.client.util.ClientOnlineServices;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.util.ClientSessionStats;
import ru.veylance.client.util.UiComponent6;
import ru.veylance.client.util.UiComponent10;
import ru.veylance.client.gui.CrystalBurstRenderer;
import ru.veylance.client.module.visuals.CrystalGlowModule;
import ru.veylance.client.module.visuals.DangerZoneModule;
import ru.veylance.client.module.visuals.DropViewerModule;
import ru.veylance.client.module.combat.ElytraTargetModule;
import ru.veylance.client.module.visuals.EnemyCooldownsModule;
import ru.veylance.client.module.misc.FakePlayerModule;
import ru.veylance.client.module.visuals.FirefliesModule;
import ru.veylance.client.module.movement.FlyModule;
import ru.veylance.client.module.visuals.GroundCubesModule;
import ru.veylance.client.module.visuals.HitEffectModule;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.module.visuals.JumpCircleModule;
import ru.veylance.client.module.visuals.KillEffectModule;
import ru.veylance.client.module.misc.LayoutFixerModule;
import ru.veylance.client.module.visuals.LineGlyphsModule;
import ru.veylance.client.util.LoadedChunkIndex;
import ru.veylance.client.module.visuals.LowHPModule;
import ru.veylance.client.script.LuaScriptRuntime;
import ru.veylance.client.module.combat.MaceExploitModule;
import ru.veylance.client.util.MacroManager;
import ru.veylance.client.gui.MainMenuScreen;
import ru.veylance.client.util.ModulePreviewAnimator;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.MusicHistory;
import ru.veylance.client.util.NavigationController;
import ru.veylance.client.neuro.NeuralRotationService;
import ru.veylance.client.neuro.NeuroRotationService;
import ru.veylance.client.module.visuals.NightGardenModule;
import ru.veylance.client.module.visuals.OrbitModule;
import ru.veylance.client.module.visuals.ParticlesModule;
import ru.veylance.client.gui.PauseMenuScreen;
import ru.veylance.client.cosmetic.PetFollowerRenderer;
import ru.veylance.client.module.visuals.PetModule;
import ru.veylance.client.util.PostFogVisuals;
import ru.veylance.client.util.PredictionHud;
import ru.veylance.client.module.visuals.PredictionModule;
import ru.veylance.client.util.PvpStateTracker;
import ru.veylance.client.script.ScriptRepository;
import ru.veylance.client.module.visuals.ShockwaveModule;
import ru.veylance.client.module.movement.SpiderModule;
import ru.veylance.client.util.StartupSounds;
import ru.veylance.client.module.visuals.SvetochModule;
import ru.veylance.client.module.visuals.TargetESPModule;
import ru.veylance.client.module.visuals.TotemSpiritModule;
import ru.veylance.client.module.visuals.TrailsModule;
import ru.veylance.client.module.misc.UnhookModule;
import ru.veylance.client.module.visuals.WetWorldModule;
import ru.veylance.client.module.visuals.WorldParticleModule;

import com.mojang.authlib.GameProfile;
import java.lang.reflect.Array;
import java.time.Instant;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Unload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStarted;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartTick;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.Chat;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.Game;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents.EndExtraction;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.CollectSubmits;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.ChatType.Bound;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.chunk.LevelChunk;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VeylanceClient implements ClientModInitializer {
    private static final Object LOGGER;

    @Override
    public void onInitializeClient() {
        Object instance = this;
        StartupSounds.preload();
        Event clientStopping = ClientLifecycleEvents.CLIENT_STOPPING;
        ClientStopping clientStopping2 = resolveClientStopping();
        clientStopping.register(clientStopping2);
        Event clientStarted = ClientLifecycleEvents.CLIENT_STARTED;
        ClientStarted clientStarted3 = resolveClientStarted();
        clientStarted.register(clientStarted3);
        ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
        LoadedChunkIndex.initialize();
        Identifier chat = VanillaHudElements.CHAT;
        Identifier id = Identifier.fromNamespaceAndPath("veylance", "hud");
        HudRenderer instance3 = HudRenderer.INSTANCE;
        HudElementRegistry.attachElementBefore(chat, id, instance3);
        Identifier chat2 = VanillaHudElements.CHAT;
        Identifier id2 = Identifier.fromNamespaceAndPath("veylance", "chat_close");
        HudElement hudElement5 = resolveHudElement9();
        HudElementRegistry.attachElementAfter(chat2, id2, hudElement5);
        Identifier id3 = Identifier.fromNamespaceAndPath("veylance", "account_switch");
        HudElement hudElement6 = resolveHudElement8();
        HudElementRegistry.addLast(id3, hudElement6);
        Identifier id4 = Identifier.fromNamespaceAndPath("veylance", "inventory_close");
        HudElement hudElement7 = resolveHudElement10();
        HudElementRegistry.addLast(id4, hudElement7);
        Identifier id5 = Identifier.fromNamespaceAndPath("veylance", "autowarden");
        HudElement hudElement8 = resolveHudElement3(instance2);
        HudElementRegistry.addLast(id5, hudElement8);
        Identifier id6 = Identifier.fromNamespaceAndPath("veylance", "autoglowstone");
        HudElement hudElement9 = resolveHudElement11(instance2);
        HudElementRegistry.addLast(id6, hudElement9);
        Identifier id7 = Identifier.fromNamespaceAndPath("veylance", "ancientbot");
        HudElement hudElement10 = resolveHudElement6(instance2);
        HudElementRegistry.addLast(id7, hudElement10);
        Identifier id8 = Identifier.fromNamespaceAndPath("veylance", "autobuy_frame");
        HudElement hudElement11 = resolveHudElement7();
        HudElementRegistry.addLast(id8, hudElement11);
        execStep909();
        Event clientStarted2 = ClientLifecycleEvents.CLIENT_STARTED;
        ClientStarted clientStarted4 = resolveClientStarted2();
        clientStarted2.register(clientStarted4);
        LayoutFixerModule.register();
        Event game = ClientReceiveMessageEvents.GAME;
        Game game2 = resolveGame();
        game.register(game2);
        Event chat3 = ClientReceiveMessageEvents.CHAT;
        Chat chat4 = resolveChat();
        chat3.register(chat4);
        Identifier crosshair = VanillaHudElements.CROSSHAIR;
        Identifier id9 = Identifier.fromNamespaceAndPath("veylance", "arrows");
        Class<ArrowsModule> clazz = ArrowsModule.class;
        ArrowsModule arrowsModule = (ArrowsModule)instance2.getByClass(clazz);
        Objects.requireNonNull(arrowsModule);
        HudElement hudElement12 = resolveHudElement4(arrowsModule);
        HudElementRegistry.attachElementAfter(crosshair, id9, hudElement12);
        Identifier crosshair2 = VanillaHudElements.CROSSHAIR;
        Identifier id10 = Identifier.fromNamespaceAndPath("veylance", "waypoints");
        UiComponent10 instance4 = UiComponent10.INSTANCE;
        Objects.requireNonNull(instance4);
        HudElement hudElement13 = resolveHudElement(instance4);
        HudElementRegistry.attachElementAfter(crosshair2, id10, hudElement13);
        Identifier crosshair3 = VanillaHudElements.CROSSHAIR;
        Identifier id11 = Identifier.fromNamespaceAndPath("veylance", "blockesp_labels");
        Class<BlockESPModule> clazz2 = BlockESPModule.class;
        BlockESPModule blockESPModule = (BlockESPModule)instance2.getByClass(clazz2);
        Objects.requireNonNull(blockESPModule);
        HudElement hudElement14 = resolveHudElement5(blockESPModule);
        HudElementRegistry.attachElementAfter(crosshair3, id11, hudElement14);
        Class<TrailsModule> clazz3 = TrailsModule.class;
        TrailsModule trailsModule = (TrailsModule)instance2.getByClass(clazz3);
        Event endExtraction = LevelExtractionEvents.END_EXTRACTION;
        Objects.requireNonNull(trailsModule);
        EndExtraction endExtraction9 = resolveEndExtraction7(trailsModule);
        endExtraction.register(endExtraction9);
        Event collectSubmits = LevelRenderEvents.COLLECT_SUBMITS;
        CollectSubmits collectSubmits42 = resolveCollectSubmits40();
        collectSubmits.register(collectSubmits42);
        Event collectSubmits2 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<FlyModule> clazz4 = FlyModule.class;
        FlyModule flyModule = (FlyModule)instance2.getByClass(clazz4);
        Objects.requireNonNull(flyModule);
        CollectSubmits collectSubmits43 = resolveCollectSubmits10(flyModule);
        collectSubmits2.register(collectSubmits43);
        Event collectSubmits3 = LevelRenderEvents.COLLECT_SUBMITS;
        CollectSubmits collectSubmits44 = resolveCollectSubmits16(instance2);
        collectSubmits3.register(collectSubmits44);
        Event collectSubmits4 = LevelRenderEvents.COLLECT_SUBMITS;
        CollectSubmits collectSubmits45 = resolveCollectSubmits21(instance2);
        collectSubmits4.register(collectSubmits45);
        Event collectSubmits5 = LevelRenderEvents.COLLECT_SUBMITS;
        CollectSubmits collectSubmits46 = resolveCollectSubmits15(instance2);
        collectSubmits5.register(collectSubmits46);
        Event chunkUnload = ClientChunkEvents.CHUNK_UNLOAD;
        Unload unload = resolveUnload2();
        chunkUnload.register(unload);
        Event collectSubmits6 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<AutoVillagerModule> clazz5 = AutoVillagerModule.class;
        AutoVillagerModule autoVillagerModule = (AutoVillagerModule)instance2.getByClass(clazz5);
        Objects.requireNonNull(autoVillagerModule);
        CollectSubmits collectSubmits47 = resolveCollectSubmits11(autoVillagerModule);
        collectSubmits6.register(collectSubmits47);
        Event collectSubmits7 = LevelRenderEvents.COLLECT_SUBMITS;
        Objects.requireNonNull(trailsModule);
        CollectSubmits collectSubmits48 = PostFogVisuals.deferSubmits(resolveCollectSubmits33(trailsModule));
        collectSubmits7.register(collectSubmits48);
        Class<ChinaHatModule> clazz6 = ChinaHatModule.class;
        ChinaHatModule chinaHatModule = (ChinaHatModule)instance2.getByClass(clazz6);
        Event endExtraction2 = LevelExtractionEvents.END_EXTRACTION;
        Objects.requireNonNull(chinaHatModule);
        EndExtraction endExtraction10 = resolveEndExtraction(chinaHatModule);
        endExtraction2.register(endExtraction10);
        Event collectSubmits8 = LevelRenderEvents.COLLECT_SUBMITS;
        Objects.requireNonNull(chinaHatModule);
        CollectSubmits collectSubmits49 = PostFogVisuals.deferSubmits(resolveCollectSubmits37(chinaHatModule));
        collectSubmits8.register(collectSubmits49);
        Event collectSubmits9 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<JumpCircleModule> clazz7 = JumpCircleModule.class;
        JumpCircleModule jumpCircleModule = (JumpCircleModule)instance2.getByClass(clazz7);
        Objects.requireNonNull(jumpCircleModule);
        CollectSubmits collectSubmits50 = PostFogVisuals.deferSubmits(resolveCollectSubmits23(jumpCircleModule));
        collectSubmits9.register(collectSubmits50);
        Event collectSubmits10 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<HitEffectModule> clazz8 = HitEffectModule.class;
        HitEffectModule hitEffectModule = (HitEffectModule)instance2.getByClass(clazz8);
        Objects.requireNonNull(hitEffectModule);
        CollectSubmits collectSubmits51 = PostFogVisuals.deferSubmits(resolveCollectSubmits35(hitEffectModule));
        collectSubmits10.register(collectSubmits51);
        Event collectSubmits11 = LevelRenderEvents.COLLECT_SUBMITS;
        NavigationController navigationController = NavigationController.get();
        Objects.requireNonNull(navigationController);
        CollectSubmits collectSubmits52 = PostFogVisuals.deferSubmits(resolveCollectSubmits20(navigationController));
        collectSubmits11.register(collectSubmits52);
        Event collectSubmits12 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<FirefliesModule> clazz9 = FirefliesModule.class;
        FirefliesModule firefliesModule = (FirefliesModule)instance2.getByClass(clazz9);
        Objects.requireNonNull(firefliesModule);
        CollectSubmits collectSubmits53 = PostFogVisuals.deferSubmits(resolveCollectSubmits29(firefliesModule));
        collectSubmits12.register(collectSubmits53);
        Event collectSubmits13 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<NightGardenModule> clazz10 = NightGardenModule.class;
        NightGardenModule nightGardenModule = (NightGardenModule)instance2.getByClass(clazz10);
        Objects.requireNonNull(nightGardenModule);
        CollectSubmits collectSubmits54 = PostFogVisuals.deferSubmits(resolveCollectSubmits24(nightGardenModule));
        collectSubmits13.register(collectSubmits54);
        Event collectSubmits14 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<SvetochModule> clazz11 = SvetochModule.class;
        SvetochModule svetochModule = (SvetochModule)instance2.getByClass(clazz11);
        Objects.requireNonNull(svetochModule);
        CollectSubmits collectSubmits55 = PostFogVisuals.deferSubmits(resolveCollectSubmits12(svetochModule));
        collectSubmits14.register(collectSubmits55);
        Event collectSubmits15 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<LineGlyphsModule> clazz12 = LineGlyphsModule.class;
        LineGlyphsModule lineGlyphsModule = (LineGlyphsModule)instance2.getByClass(clazz12);
        Objects.requireNonNull(lineGlyphsModule);
        CollectSubmits collectSubmits56 = PostFogVisuals.deferSubmits(resolveCollectSubmits30(lineGlyphsModule));
        collectSubmits15.register(collectSubmits56);
        Class<KillEffectModule> clazz13 = KillEffectModule.class;
        KillEffectModule killEffectModule = (KillEffectModule)instance2.getByClass(clazz13);
        Event collectSubmits16 = LevelRenderEvents.COLLECT_SUBMITS;
        Objects.requireNonNull(killEffectModule);
        CollectSubmits collectSubmits57 = PostFogVisuals.deferSubmits(resolveCollectSubmits4(killEffectModule));
        collectSubmits16.register(collectSubmits57);
        Event collectSubmits17 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<TotemSpiritModule> clazz14 = TotemSpiritModule.class;
        TotemSpiritModule totemSpiritModule = (TotemSpiritModule)instance2.getByClass(clazz14);
        Objects.requireNonNull(totemSpiritModule);
        CollectSubmits collectSubmits58 = PostFogVisuals.deferSubmits(resolveCollectSubmits19(totemSpiritModule));
        collectSubmits17.register(collectSubmits58);
        Event collectSubmits18 = LevelRenderEvents.COLLECT_SUBMITS;
        LuaScriptRuntime instance5 = LuaScriptRuntime.INSTANCE;
        Objects.requireNonNull(instance5);
        CollectSubmits collectSubmits59 = PostFogVisuals.deferSubmits(resolveCollectSubmits6(instance5));
        collectSubmits18.register(collectSubmits59);
        Event collectSubmits19 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<BlockOverlayModule> clazz15 = BlockOverlayModule.class;
        BlockOverlayModule blockOverlayModule = (BlockOverlayModule)instance2.getByClass(clazz15);
        Objects.requireNonNull(blockOverlayModule);
        CollectSubmits collectSubmits60 = PostFogVisuals.deferSubmits(resolveCollectSubmits31(blockOverlayModule));
        collectSubmits19.register(collectSubmits60);
        Event collectSubmits20 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<BackTrackModule> clazz16 = BackTrackModule.class;
        BackTrackModule backTrackModule = (BackTrackModule)instance2.getByClass(clazz16);
        Objects.requireNonNull(backTrackModule);
        CollectSubmits collectSubmits61 = PostFogVisuals.deferSubmits(resolveCollectSubmits17(backTrackModule));
        collectSubmits20.register(collectSubmits61);
        Event collectSubmits21 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<BlockBreakModule> clazz17 = BlockBreakModule.class;
        BlockBreakModule blockBreakModule = (BlockBreakModule)instance2.getByClass(clazz17);
        Objects.requireNonNull(blockBreakModule);
        CollectSubmits collectSubmits62 = PostFogVisuals.deferSubmits(resolveCollectSubmits18(blockBreakModule));
        collectSubmits21.register(collectSubmits62);
        Event collectSubmits22 = LevelRenderEvents.COLLECT_SUBMITS;
        CollectSubmits collectSubmits63 = PostFogVisuals.deferSubmits(resolveCollectSubmits13());
        collectSubmits22.register(collectSubmits63);
        Event collectSubmits23 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<GroundCubesModule> clazz18 = GroundCubesModule.class;
        GroundCubesModule groundCubesModule = (GroundCubesModule)instance2.getByClass(clazz18);
        Objects.requireNonNull(groundCubesModule);
        CollectSubmits collectSubmits64 = PostFogVisuals.deferSubmits(resolveCollectSubmits25(groundCubesModule));
        collectSubmits23.register(collectSubmits64);
        Event collectSubmits24 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<DangerZoneModule> clazz19 = DangerZoneModule.class;
        DangerZoneModule dangerZoneModule = (DangerZoneModule)instance2.getByClass(clazz19);
        Objects.requireNonNull(dangerZoneModule);
        CollectSubmits collectSubmits65 = PostFogVisuals.deferSubmits(resolveCollectSubmits(dangerZoneModule));
        collectSubmits24.register(collectSubmits65);
        Event collectSubmits25 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<BlockESPModule> clazz20 = BlockESPModule.class;
        BlockESPModule blockESPModule2 = (BlockESPModule)instance2.getByClass(clazz20);
        Objects.requireNonNull(blockESPModule2);
        CollectSubmits collectSubmits66 = PostFogVisuals.deferSubmits(resolveCollectSubmits34(blockESPModule2));
        collectSubmits25.register(collectSubmits66);
        Event collectSubmits26 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<ChestTrackerModule> clazz21 = ChestTrackerModule.class;
        ChestTrackerModule chestTrackerModule = (ChestTrackerModule)instance2.getByClass(clazz21);
        Objects.requireNonNull(chestTrackerModule);
        CollectSubmits collectSubmits67 = PostFogVisuals.deferSubmits(resolveCollectSubmits8(chestTrackerModule));
        collectSubmits26.register(collectSubmits67);
        Class<BaseFinderModule> clazz22 = BaseFinderModule.class;
        BaseFinderModule baseFinderModule = (BaseFinderModule)instance2.getByClass(clazz22);
        Event collectSubmits27 = LevelRenderEvents.COLLECT_SUBMITS;
        Objects.requireNonNull(baseFinderModule);
        CollectSubmits collectSubmits68 = PostFogVisuals.deferSubmits(resolveCollectSubmits22(baseFinderModule));
        collectSubmits27.register(collectSubmits68);
        Identifier crosshair4 = VanillaHudElements.CROSSHAIR;
        Identifier id12 = Identifier.fromNamespaceAndPath("veylance", "basefinder");
        Objects.requireNonNull(baseFinderModule);
        HudElement hudElement15 = resolveHudElement2(baseFinderModule);
        HudElementRegistry.attachElementAfter(crosshair4, id12, hudElement15);
        Event collectSubmits28 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<ElytraTargetModule> clazz23 = ElytraTargetModule.class;
        ElytraTargetModule elytraTargetModule = (ElytraTargetModule)instance2.getByClass(clazz23);
        Objects.requireNonNull(elytraTargetModule);
        CollectSubmits collectSubmits69 = PostFogVisuals.deferSubmits(resolveCollectSubmits36(elytraTargetModule));
        collectSubmits28.register(collectSubmits69);
        Identifier id13 = Identifier.fromNamespaceAndPath("veylance", "low_hp");
        Class<LowHPModule> clazz24 = LowHPModule.class;
        HudElement hudElement = (HudElement)instance2.getByClass(clazz24);
        HudElementRegistry.addFirst(id13, hudElement);
        Identifier crosshair5 = VanillaHudElements.CROSSHAIR;
        Identifier id14 = Identifier.fromNamespaceAndPath("veylance", "enemy_cooldowns");
        Class<EnemyCooldownsModule> clazz25 = EnemyCooldownsModule.class;
        HudElement hudElement2 = (HudElement)instance2.getByClass(clazz25);
        HudElementRegistry.attachElementAfter(crosshair5, id14, hudElement2);
        Class<AutoBrewModule> clazz26 = AutoBrewModule.class;
        AutoBrewModule autoBrewModule = (AutoBrewModule)instance2.getByClass(clazz26);
        Event collectSubmits29 = LevelRenderEvents.COLLECT_SUBMITS;
        Objects.requireNonNull(autoBrewModule);
        CollectSubmits collectSubmits70 = PostFogVisuals.deferSubmits(resolveCollectSubmits32(autoBrewModule));
        collectSubmits29.register(collectSubmits70);
        HudElementRegistry.addFirst(Identifier.fromNamespaceAndPath("veylance", "autobrew_timers"), autoBrewModule);
        Identifier id15 = Identifier.fromNamespaceAndPath("veylance", "autoreznya");
        Class<AutoReznyaModule> clazz27 = AutoReznyaModule.class;
        HudElement hudElement3 = (HudElement)instance2.getByClass(clazz27);
        HudElementRegistry.addFirst(id15, hudElement3);
        Identifier id16 = Identifier.fromNamespaceAndPath("veylance", "autovillager");
        Class<AutoVillagerModule> clazz28 = AutoVillagerModule.class;
        HudElement hudElement4 = (HudElement)instance2.getByClass(clazz28);
        HudElementRegistry.addFirst(id16, hudElement4);
        Event collectSubmits30 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<OrbitModule> clazz29 = OrbitModule.class;
        OrbitModule orbitModule = (OrbitModule)instance2.getByClass(clazz29);
        Objects.requireNonNull(orbitModule);
        CollectSubmits collectSubmits71 = PostFogVisuals.deferSubmits(resolveCollectSubmits7(orbitModule));
        collectSubmits30.register(collectSubmits71);
        Class<PetModule> clazz30 = PetModule.class;
        PetModule petModule = (PetModule)instance2.getByClass(clazz30);
        Event endExtraction3 = LevelExtractionEvents.END_EXTRACTION;
        Objects.requireNonNull(petModule);
        EndExtraction endExtraction11 = resolveEndExtraction2(petModule);
        endExtraction3.register(endExtraction11);
        Event collectSubmits31 = LevelRenderEvents.COLLECT_SUBMITS;
        Objects.requireNonNull(petModule);
        CollectSubmits collectSubmits72 = PostFogVisuals.deferSubmits(resolveCollectSubmits14(petModule));
        collectSubmits31.register(collectSubmits72);
        BikeRideController instance6 = BikeRideController.INSTANCE;
        Event endExtraction4 = LevelExtractionEvents.END_EXTRACTION;
        Objects.requireNonNull(instance6);
        EndExtraction endExtraction12 = resolveEndExtraction8(instance6);
        endExtraction4.register(endExtraction12);
        Event collectSubmits32 = LevelRenderEvents.COLLECT_SUBMITS;
        Objects.requireNonNull(instance6);
        CollectSubmits collectSubmits73 = resolveCollectSubmits3(instance6);
        collectSubmits32.register(collectSubmits73);
        PetFollowerRenderer instance7 = PetFollowerRenderer.INSTANCE;
        Event endExtraction5 = LevelExtractionEvents.END_EXTRACTION;
        Objects.requireNonNull(instance7);
        EndExtraction endExtraction13 = resolveEndExtraction6(instance7);
        endExtraction5.register(endExtraction13);
        Event collectSubmits33 = LevelRenderEvents.COLLECT_SUBMITS;
        Objects.requireNonNull(instance7);
        CollectSubmits collectSubmits74 = PostFogVisuals.deferSubmits(resolveCollectSubmits26(instance7));
        collectSubmits33.register(collectSubmits74);
        Class<ShockwaveModule> clazz31 = ShockwaveModule.class;
        ShockwaveModule shockwaveModule = (ShockwaveModule)instance2.getByClass(clazz31);
        Event collectSubmits34 = LevelRenderEvents.COLLECT_SUBMITS;
        Objects.requireNonNull(shockwaveModule);
        CollectSubmits collectSubmits75 = PostFogVisuals.deferSubmits(resolveCollectSubmits28(shockwaveModule));
        collectSubmits34.register(collectSubmits75);
        HudElementRegistry.addFirst(Identifier.fromNamespaceAndPath("veylance", "shockwave_blur"), shockwaveModule);
        Event collectSubmits35 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<AtmosphereModule> clazz32 = AtmosphereModule.class;
        AtmosphereModule atmosphereModule = (AtmosphereModule)instance2.getByClass(clazz32);
        Objects.requireNonNull(atmosphereModule);
        CollectSubmits collectSubmits76 = PostFogVisuals.deferSubmits(resolveCollectSubmits39(atmosphereModule));
        collectSubmits35.register(collectSubmits76);
        Event collectSubmits36 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<WetWorldModule> clazz33 = WetWorldModule.class;
        WetWorldModule wetWorldModule = (WetWorldModule)instance2.getByClass(clazz33);
        Objects.requireNonNull(wetWorldModule);
        CollectSubmits collectSubmits77 = resolveCollectSubmits38(wetWorldModule);
        collectSubmits36.register(collectSubmits77);
        Event collectSubmits37 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<WorldParticleModule> clazz34 = WorldParticleModule.class;
        WorldParticleModule worldParticleModule = (WorldParticleModule)instance2.getByClass(clazz34);
        Objects.requireNonNull(worldParticleModule);
        CollectSubmits collectSubmits78 = PostFogVisuals.deferSubmits(resolveCollectSubmits9(worldParticleModule));
        collectSubmits37.register(collectSubmits78);
        Event collectSubmits38 = LevelRenderEvents.COLLECT_SUBMITS;
        Class<ParticlesModule> clazz35 = ParticlesModule.class;
        ParticlesModule particlesModule = (ParticlesModule)instance2.getByClass(clazz35);
        Objects.requireNonNull(particlesModule);
        CollectSubmits collectSubmits79 = PostFogVisuals.deferSubmits(resolveCollectSubmits2(particlesModule));
        collectSubmits38.register(collectSubmits79);
        HudElementRegistry.addFirst(Identifier.fromNamespaceAndPath("veylance", "kill_effect"), killEffectModule);
        Class<TargetESPModule> clazz36 = TargetESPModule.class;
        TargetESPModule targetESPModule = (TargetESPModule)instance2.getByClass(clazz36);
        Event endExtraction6 = LevelExtractionEvents.END_EXTRACTION;
        Objects.requireNonNull(targetESPModule);
        EndExtraction endExtraction14 = resolveEndExtraction3(targetESPModule);
        endExtraction6.register(endExtraction14);
        Event collectSubmits39 = LevelRenderEvents.COLLECT_SUBMITS;
        Objects.requireNonNull(targetESPModule);
        CollectSubmits collectSubmits80 = PostFogVisuals.deferSubmits(resolveCollectSubmits5(targetESPModule));
        collectSubmits39.register(collectSubmits80);
        Class<PredictionModule> clazz37 = PredictionModule.class;
        PredictionModule predictionModule = (PredictionModule)instance2.getByClass(clazz37);
        Event endExtraction7 = LevelExtractionEvents.END_EXTRACTION;
        Objects.requireNonNull(predictionModule);
        EndExtraction endExtraction15 = resolveEndExtraction5(predictionModule);
        endExtraction7.register(endExtraction15);
        Event collectSubmits40 = LevelRenderEvents.COLLECT_SUBMITS;
        Objects.requireNonNull(predictionModule);
        CollectSubmits collectSubmits81 = PostFogVisuals.deferSubmits(resolveCollectSubmits41(predictionModule));
        collectSubmits40.register(collectSubmits81);
        Class<CrystalGlowModule> clazz38 = CrystalGlowModule.class;
        CrystalGlowModule crystalGlowModule = (CrystalGlowModule)instance2.getByClass(clazz38);
        Event endExtraction8 = LevelExtractionEvents.END_EXTRACTION;
        Objects.requireNonNull(crystalGlowModule);
        EndExtraction endExtraction16 = resolveEndExtraction4(crystalGlowModule);
        endExtraction8.register(endExtraction16);
        Event collectSubmits41 = LevelRenderEvents.COLLECT_SUBMITS;
        Objects.requireNonNull(crystalGlowModule);
        CollectSubmits collectSubmits82 = PostFogVisuals.deferSubmits(resolveCollectSubmits27(crystalGlowModule));
        collectSubmits41.register(collectSubmits82);
        Identifier crosshair6 = VanillaHudElements.CROSSHAIR;
        Identifier id17 = Identifier.fromNamespaceAndPath("veylance", "prediction");
        PredictionHud predictionHud = predictionModule.resolvePredictionHud();
        HudElementRegistry.attachElementAfter(crosshair6, id17, predictionHud);
        Event startClientTick = ClientTickEvents.START_CLIENT_TICK;
        StartTick startTick = resolveStartTick(instance2);
        startClientTick.register(startTick);
        NavigationController navigationController2 = NavigationController.get();
        MacroManager instance8 = MacroManager.INSTANCE;
        AutoBuyManager instance9 = AutoBuyManager.INSTANCE;
        BackgroundClientManager instance10 = BackgroundClientManager.INSTANCE;
        NeuralRotationService neuralRotationService = NeuralRotationService.get();
        NeuroRotationService neuroRotationService = NeuroRotationService.get();
        Consumer consumer = resolveConsumer25();
        Event endClientTick = ClientTickEvents.END_CLIENT_TICK;
        EndTick endTick = resolveEndTick(instance2, consumer, navigationController2, instance8, instance9, instance10, neuralRotationService, neuroRotationService);
        endClientTick.register(endTick);
        }

    private static HudElement lmb_registerNameTags_3(HudElement var0_arg) {
        Object obj = var0_arg;
        return (HudElement)(ModulePreviewAnimator.slideAway((HudElement)obj, 0.45F, 0.0F));
        }

    private static HudElement lmb_registerNameTags_2(HudElement var0_arg) {
        Object obj = var0_arg;
        return (HudElement)(ModulePreviewAnimator.slideAway((HudElement)obj, 0.3F, 0.0F));
        }

    private static HudElement lmb_registerNameTags_1(HudElement var0_arg) {
        Object obj = var0_arg;
        float f = -0.25F;
        return (HudElement)(ModulePreviewAnimator.slideAway((HudElement)obj, 0.0F, f));
        }

    private static HudElement lmb_registerNameTags_0(HudElement var0_arg) {
        Object obj = var0_arg;
        return (HudElement)(ModulePreviewAnimator.slideAway((HudElement)obj, 0.0F, 0.35F));
        }

    private static void lmb_onInitializeClient_13(ModuleRegistry var0_arg, Consumer var1_arg, NavigationController var2_arg, MacroManager var3_arg, AutoBuyManager var4_arg, BackgroundClientManager var5_arg, NeuralRotationService var6_arg, NeuroRotationService var7_arg, Minecraft var8_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = var4_arg;
        Object obj6 = var5_arg;
        Object obj7 = var6_arg;
        Object obj8 = var7_arg;
        Object obj9 = var8_arg;
        CrystalBurstRenderer.update205((Minecraft)obj9);
        ((ModuleRegistry)obj).tick((Minecraft)obj9);
        ClientOnlineServices.tick(var8_arg);
        ((Consumer)obj2).accept(obj9);
        if (NavigationController.isActiveImpl(obj3)) {
            NavigationController.execStep795(obj3, obj9);
        }

        NavigationController.execStep820(obj3, obj9);
        MacroManager.tickImpl(obj4, obj9);
        AutoBuyManager.execStep64(obj5, obj9);
        BackgroundClientManager.execStep549(obj6, obj9);
        NeuralRotationService.tickRecordingImpl(obj7, obj9);
        NeuroRotationService.tickImpl(obj8, obj9);
        HudRenderer.INSTANCE.tick();
        MusicHistory.observeImpl(MusicHistory.INSTANCE);
        ScriptRepository.execStep151(ScriptRepository.INSTANCE);
        PauseMenuScreen.track((Minecraft)obj9);
        ClientSessionStats.tick((Minecraft)obj9);
        PvpStateTracker.update((Minecraft)obj9);
        if (((Minecraft)obj9).player != null) {
            LuaScriptRuntime.tickImpl(LuaScriptRuntime.INSTANCE);
        }

        UnhookModule.update99((Minecraft)obj9);
        boolean flag = ((Minecraft)obj9).gui.screen() instanceof TitleScreen;
        if (flag && !ModuleSuspension.isSuspended()) {
            Gui gui = ((Minecraft)obj9).gui;
            MainMenuScreen mainMenuScreen = new MainMenuScreen();
            gui.setScreen(mainMenuScreen);
        }
        }

    private static void lmb_onInitializeClient_12(ModuleRegistry var0_arg, Minecraft var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Class<SpiderModule> clazz = SpiderModule.class;
        SpiderModule.execStep881((SpiderModule)((ModuleRegistry)obj).getByClass(clazz));
        if (!ModuleSuspension.isSuspended()) {
            Class<AirStuckModule> obj3 = AirStuckModule.class;
            AirStuckModule.execStep77((AirStuckModule)((ModuleRegistry)obj).getByClass(obj3), obj2);
            Class<MaceExploitModule> clazz2 = MaceExploitModule.class;
            MaceExploitModule.execStep272((MaceExploitModule)((ModuleRegistry)obj).getByClass(clazz2), obj2);
        }

        if (((Minecraft)obj2).player == null) {
            ClientActionQueue.reset();
        } else if (!((Minecraft)obj2).isPaused() && ((Minecraft)obj2).level != null) {
            Class<FakePlayerModule> obj4 = FakePlayerModule.class;
            FakePlayerModule.execStep280((FakePlayerModule)((ModuleRegistry)obj).getByClass(obj4), obj2);
        }
        }

    private static void lmb_onInitializeClient_11(ModuleRegistry var0_arg, LevelRenderContext var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Class<AncientBotModule> clazz = AncientBotModule.class;
        AncientBotModule ancientBotModule = (AncientBotModule)((ModuleRegistry)obj).getByClass(clazz);
        if (ancientBotModule != null) {
            AncientBotModule.submitImpl(ancientBotModule, obj2);
        }
        }

    private static void lmb_onInitializeClient_10(ModuleRegistry var0_arg, LevelRenderContext var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Class<AutoGlowstoneModule> clazz = AutoGlowstoneModule.class;
        AutoGlowstoneModule autoGlowstoneModule = (AutoGlowstoneModule)((ModuleRegistry)obj).getByClass(clazz);
        if (autoGlowstoneModule != null) {
            AutoGlowstoneModule.submitImpl(autoGlowstoneModule, obj2);
        }
        }

    private static void lmb_onInitializeClient_9(ModuleRegistry var0_arg, LevelRenderContext var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Class<AutoWardenModule> clazz = AutoWardenModule.class;
        AutoWardenModule autoWardenModule = (AutoWardenModule)((ModuleRegistry)obj).getByClass(clazz);
        if (autoWardenModule != null) {
            AutoWardenModule.submitImpl(autoWardenModule, obj2);
        }
        }

    private static void lmb_onInitializeClient_8(Component var0_arg, PlayerChatMessage var1_arg, GameProfile var2_arg, Bound var3_arg, Instant var4_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = var4_arg;
        LuaScriptRuntime instance = LuaScriptRuntime.INSTANCE;
        String string = ((Component)obj).getString();
        LuaScriptRuntime.chatImpl(instance, string);
        AutoAcceptModule.process258((Component)obj);
        }

    private static void lmb_onInitializeClient_7(Component var0_arg, boolean flag) {
        Object obj = var0_arg;
        boolean flag2 = flag;
        if (!flag2) {
            LuaScriptRuntime instance = LuaScriptRuntime.INSTANCE;
            String string = ((Component)obj).getString();
            LuaScriptRuntime.chatImpl(instance, string);
        }

        if (!flag2) {
            AutoAcceptModule.process258((Component)obj);
        }

        if (!flag2) {
            AutoWardenModule.onChat(((Component)obj).getString());
        }

        if (!flag2) {
            AutoGlowstoneModule.onChat(((Component)obj).getString());
        }

        if (!flag2) {
            AncientBotModule.onChat(((Component)obj).getString());
        }

        if (!flag2) {
            AutoBuyManager instance2 = AutoBuyManager.INSTANCE;
            String string2 = ((Component)obj).getString();
            AutoBuyManager.onChatImpl(instance2, string2);
        }

        AutoDuelModule obj2 = AutoDuelModule.active();
        if (obj2 != null && !flag2) {
            String string3 = ((Component)obj).getString();
            AutoDuelModule.onChatImpl(obj2, string3);
        }
        }

    private static void lmb_onInitializeClient_6(Minecraft var0_arg) {
        Object obj = var0_arg;
        ClientOnlineServices.initialize();
        }

    private static void lmb_onInitializeClient_5(GuiGraphicsExtractor var0_arg, DeltaTracker var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        AutoBuyManager instance = AutoBuyManager.INSTANCE;
        Minecraft minecraft = Minecraft.getInstance();
        AutoBuyManager.execStep681(instance, minecraft);
        }

    private static void lmb_onInitializeClient_4(ModuleRegistry var0_arg, GuiGraphicsExtractor var1_arg, DeltaTracker var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Class<AncientBotModule> clazz = AncientBotModule.class;
        AncientBotModule ancientBotModule = (AncientBotModule)((ModuleRegistry)obj).getByClass(clazz);
        if (ancientBotModule != null) {
            AncientBotModule.extractRenderStateImpl(ancientBotModule, obj2, obj3);
        }
        }

    private static void lmb_onInitializeClient_3(ModuleRegistry var0_arg, GuiGraphicsExtractor var1_arg, DeltaTracker var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Class<AutoGlowstoneModule> clazz = AutoGlowstoneModule.class;
        AutoGlowstoneModule autoGlowstoneModule = (AutoGlowstoneModule)((ModuleRegistry)obj).getByClass(clazz);
        if (autoGlowstoneModule != null) {
            AutoGlowstoneModule.extractRenderStateImpl(autoGlowstoneModule, obj2, obj3);
        }
        }

    private static void lmb_onInitializeClient_2(ModuleRegistry var0_arg, GuiGraphicsExtractor var1_arg, DeltaTracker var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Class<AutoWardenModule> clazz = AutoWardenModule.class;
        AutoWardenModule autoWardenModule = (AutoWardenModule)((ModuleRegistry)obj).getByClass(clazz);
        if (autoWardenModule != null) {
            AutoWardenModule.extractRenderStateImpl(autoWardenModule, obj2, obj3);
        }
        }

    private static void lmb_onInitializeClient_1(Minecraft var0_arg) {
        Object obj = var0_arg;
        String languageCode = ((Minecraft)obj).options.languageCode;
        if ("ru_ru".equals(languageCode)) {
            String selected = ((Minecraft)obj).getLanguageManager().getSelected();
            if ("ru_ru".equals(selected)) {
                return;
            }
        }

        Options options = ((Minecraft)obj).options;
        options.languageCode = "ru_ru";
        ((Minecraft)obj).getLanguageManager().setSelected("ru_ru");
        ((Minecraft)obj).options.save();
        ((Minecraft)obj).reloadResourcePacks();
        }

    private static void lmb_onInitializeClient_0(Minecraft var0_arg) {
        Object obj = var0_arg;
        UnhookModule.process201();
        }

    private static ClientStopping resolveClientStopping() {
        return ((ClientStopping)((_p0) -> { VeylanceClient.writeValue116(_p0); }));
    }

    private static ClientStarted resolveClientStarted() {
        return ((ClientStarted)((_p0) -> { VeylanceClient.writeValue117(_p0); }));
    }

    private static HudElement resolveHudElement9() {
        return ((HudElement)((_p0, _p1) -> { AnimationsModule.render167(_p0, _p1); }));
    }

    private static HudElement resolveHudElement8() {
        return ((HudElement)((_p0, _p1) -> { AccountSwitchOverlay.draw(_p0, _p1); }));
    }

    private static HudElement resolveHudElement10() {
        return ((HudElement)((_p0, _p1) -> { AnimationsModule.render168(_p0, _p1); }));
    }

    private static HudElement resolveHudElement3(ModuleRegistry moduleRegistry) {
        return makeReturn675(moduleRegistry);
    }

    private static HudElement resolveHudElement11(ModuleRegistry moduleRegistry) {
        return makeReturn676(moduleRegistry);
    }

    private static HudElement resolveHudElement6(ModuleRegistry moduleRegistry) {
        return makeReturn677(moduleRegistry);
    }

    private static HudElement resolveHudElement7() {
        return ((HudElement)((_p0, _p1) -> { VeylanceClient.writeValue121(_p0, _p1); }));
    }

    private static ClientStarted resolveClientStarted2() {
        return ((ClientStarted)((_p0) -> { VeylanceClient.writeValue122(_p0); }));
    }

    private static Game resolveGame() {
        return ((Game)((_p0, _p1) -> { VeylanceClient.writeValue123(_p0, _p1); }));
    }

    private static Chat resolveChat() {
        return ((Chat)((_p0, _p1, _p2, _p3, _p4) -> { VeylanceClient.writeValue124(_p0, _p1, _p2, _p3, _p4); }));
    }

    private static HudElement resolveHudElement4(ArrowsModule arrowsModule) {
        return makeReturn678(arrowsModule);
    }

    private static HudElement resolveHudElement(UiComponent10 cls_0360) {
        return makeReturn679(cls_0360);
    }

    private static HudElement resolveHudElement5(BlockESPModule blockESPModule) {
        return makeReturn680(blockESPModule);
    }

    private static EndExtraction resolveEndExtraction7(TrailsModule trailsModule) {
        return makeReturn682(trailsModule);
    }

    private static CollectSubmits resolveCollectSubmits40() {
        return ((CollectSubmits)((_p0) -> { ClientRenderTypes.captureCamera(_p0); }));
    }

    private static CollectSubmits resolveCollectSubmits10(FlyModule flyModule) {
        return makeReturn683(flyModule);
    }

    private static CollectSubmits resolveCollectSubmits16(ModuleRegistry moduleRegistry) {
        return makeReturn684(moduleRegistry);
    }

    private static CollectSubmits resolveCollectSubmits21(ModuleRegistry moduleRegistry) {
        return makeReturn685(moduleRegistry);
    }

    private static CollectSubmits resolveCollectSubmits15(ModuleRegistry moduleRegistry) {
        return makeReturn686(moduleRegistry);
    }

    private static Unload resolveUnload2() {
        return ((Unload)((_p0, _p1) -> { AppleFarmerModule.update82(_p0, _p1); }));
    }

    private static CollectSubmits resolveCollectSubmits11(AutoVillagerModule autoVillagerModule) {
        return makeReturn687(autoVillagerModule);
    }

    private static CollectSubmits resolveCollectSubmits33(TrailsModule trailsModule) {
        return makeReturn688(trailsModule);
    }

    private static EndExtraction resolveEndExtraction(ChinaHatModule chinaHatModule) {
        return makeReturn689(chinaHatModule);
    }

    private static CollectSubmits resolveCollectSubmits37(ChinaHatModule chinaHatModule) {
        return makeReturn691(chinaHatModule);
    }

    private static CollectSubmits resolveCollectSubmits23(JumpCircleModule jumpCircleModule) {
        return makeReturn692(jumpCircleModule);
    }

    private static CollectSubmits resolveCollectSubmits35(HitEffectModule hitEffectModule) {
        return makeReturn693(hitEffectModule);
    }

    private static CollectSubmits resolveCollectSubmits20(NavigationController navigationController) {
        return makeReturn694(navigationController);
    }

    private static CollectSubmits resolveCollectSubmits29(FirefliesModule firefliesModule) {
        return makeReturn695(firefliesModule);
    }

    private static CollectSubmits resolveCollectSubmits24(NightGardenModule nightGardenModule) {
        return makeReturn696(nightGardenModule);
    }

    private static CollectSubmits resolveCollectSubmits12(SvetochModule svetochModule) {
        return makeReturn697(svetochModule);
    }

    private static CollectSubmits resolveCollectSubmits30(LineGlyphsModule lineGlyphsModule) {
        return makeReturn698(lineGlyphsModule);
    }

    private static CollectSubmits resolveCollectSubmits4(KillEffectModule killEffectModule) {
        return makeReturn699(killEffectModule);
    }

    private static CollectSubmits resolveCollectSubmits19(TotemSpiritModule totemSpiritModule) {
        return makeReturn700(totemSpiritModule);
    }

    private static CollectSubmits resolveCollectSubmits6(LuaScriptRuntime luaScriptRuntime) {
        return makeReturn702(luaScriptRuntime);
    }

    private static CollectSubmits resolveCollectSubmits31(BlockOverlayModule blockOverlayModule) {
        return makeReturn703(blockOverlayModule);
    }

    private static CollectSubmits resolveCollectSubmits17(BackTrackModule backTrackModule) {
        return makeReturn704(backTrackModule);
    }

    private static CollectSubmits resolveCollectSubmits18(BlockBreakModule blockBreakModule) {
        return makeReturn705(blockBreakModule);
    }

    private static CollectSubmits resolveCollectSubmits13() {
        return ((CollectSubmits)((_p0) -> { BlockPreviewAnimation.submit(_p0); }));
    }

    private static CollectSubmits resolveCollectSubmits25(GroundCubesModule groundCubesModule) {
        return makeReturn706(groundCubesModule);
    }

    private static CollectSubmits resolveCollectSubmits(DangerZoneModule dangerZoneModule) {
        return makeReturn707(dangerZoneModule);
    }

    private static CollectSubmits resolveCollectSubmits34(BlockESPModule blockESPModule) {
        return makeReturn708(blockESPModule);
    }

    private static CollectSubmits resolveCollectSubmits8(ChestTrackerModule chestTrackerModule) {
        return makeReturn709(chestTrackerModule);
    }

    private static CollectSubmits resolveCollectSubmits22(BaseFinderModule baseFinderModule) {
        return makeReturn710(baseFinderModule);
    }

    private static HudElement resolveHudElement2(BaseFinderModule baseFinderModule) {
        return makeReturn2(baseFinderModule);
    }

    private static CollectSubmits resolveCollectSubmits36(ElytraTargetModule elytraTargetModule) {
        return makeReturn3(elytraTargetModule);
    }

    private static CollectSubmits resolveCollectSubmits32(AutoBrewModule autoBrewModule) {
        return makeReturn4(autoBrewModule);
    }

    private static CollectSubmits resolveCollectSubmits7(OrbitModule orbitModule) {
        return makeReturn5(orbitModule);
    }

    private static EndExtraction resolveEndExtraction2(PetModule petModule) {
        return makeReturn6(petModule);
    }

    private static CollectSubmits resolveCollectSubmits14(PetModule petModule) {
        return makeReturn7(petModule);
    }

    private static EndExtraction resolveEndExtraction8(BikeRideController bikeRideController) {
        return makeReturn8(bikeRideController);
    }

    private static CollectSubmits resolveCollectSubmits3(BikeRideController bikeRideController) {
        return makeReturn9(bikeRideController);
    }

    private static EndExtraction resolveEndExtraction6(PetFollowerRenderer petFollowerRenderer) {
        return makeReturn10(petFollowerRenderer);
    }

    private static CollectSubmits resolveCollectSubmits26(PetFollowerRenderer petFollowerRenderer) {
        return makeReturn11(petFollowerRenderer);
    }

    private static CollectSubmits resolveCollectSubmits28(ShockwaveModule shockwaveModule) {
        return makeReturn13(shockwaveModule);
    }

    private static CollectSubmits resolveCollectSubmits39(AtmosphereModule atmosphereModule) {
        return makeReturn14(atmosphereModule);
    }

    private static CollectSubmits resolveCollectSubmits38(WetWorldModule wetWorldModule) {
        return makeReturn15(wetWorldModule);
    }

    private static CollectSubmits resolveCollectSubmits9(WorldParticleModule worldParticleModule) {
        return makeReturn16(worldParticleModule);
    }

    private static CollectSubmits resolveCollectSubmits2(ParticlesModule particlesModule) {
        return makeReturn17(particlesModule);
    }

    private static EndExtraction resolveEndExtraction3(TargetESPModule targetESPModule) {
        return makeReturn18(targetESPModule);
    }

    private static CollectSubmits resolveCollectSubmits5(TargetESPModule targetESPModule) {
        return makeReturn19(targetESPModule);
    }

    private static EndExtraction resolveEndExtraction5(PredictionModule predictionModule) {
        return makeReturn20(predictionModule);
    }

    private static CollectSubmits resolveCollectSubmits41(PredictionModule predictionModule) {
        return makeReturn21(predictionModule);
    }

    private static EndExtraction resolveEndExtraction4(CrystalGlowModule crystalGlowModule) {
        return makeReturn22(crystalGlowModule);
    }

    private static CollectSubmits resolveCollectSubmits27(CrystalGlowModule crystalGlowModule) {
        return makeReturn24(crystalGlowModule);
    }

    private static StartTick resolveStartTick(ModuleRegistry moduleRegistry) {
        return makeReturn25(moduleRegistry);
    }

    private static Consumer<Minecraft> resolveConsumer25() {
        return ((Consumer)((_p0) -> { AutoBrewModule.recordTick((Minecraft)_p0); }));
    }

    private static EndTick resolveEndTick(
        ModuleRegistry moduleRegistry,
        Consumer consumer,
        NavigationController navigationController,
        MacroManager macroManager,
        AutoBuyManager autoBuyManager,
        BackgroundClientManager backgroundClientManager,
        NeuralRotationService neuralRotationService,
        NeuroRotationService neuroRotationService
    ) {
        return makeReturn26(moduleRegistry, consumer, navigationController, macroManager, autoBuyManager, backgroundClientManager, neuralRotationService, neuroRotationService);
    }

    private static Function<HudElement, HudElement> resolveFunction13() {
        return ((Function)((_p0) -> ModulePreviewAnimator.hideDuringPreview((HudElement)_p0)));
    }

    private static Function<HudElement, HudElement> resolveFunction82() {
        return ((Function)((_p0) -> VeylanceClient.readValue194((HudElement)_p0)));
    }

    private static Function<HudElement, HudElement> resolveFunction() {
        return ((Function)((_p0) -> VeylanceClient.readValue195((HudElement)_p0)));
    }

    private static Function<HudElement, HudElement> resolveFunction87() {
        return ((Function)((_p0) -> VeylanceClient.readValue196((HudElement)_p0)));
    }

    private static Function<HudElement, HudElement> resolveFunction64() {
        return ((Function)((_p0) -> VeylanceClient.readValue197((HudElement)_p0)));
    }

    public static void execStep909() {
        Identifier obj = Identifier.fromNamespaceAndPath("veylance", "nametags");
        UiComponent6 instance = UiComponent6.INSTANCE;
        HudElementRegistry.addFirst(obj, instance);
        Identifier id = Identifier.fromNamespaceAndPath("veylance", "drop_viewer");
        ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
        Class<DropViewerModule> clazz = DropViewerModule.class;
        HudElement hudElement = (HudElement)instance2.getByClass(clazz);
        HudElementRegistry.attachElementAfter(obj, id, hudElement);
        Identifier crosshair = VanillaHudElements.CROSSHAIR;
        Function func = resolveFunction13();
        HudElementRegistry.replaceElement(crosshair, func);
        Identifier[] idArr = new Identifier[9];
        Identifier hotbar = VanillaHudElements.HOTBAR;
        idArr[0] = hotbar;
        Identifier armorBar = VanillaHudElements.ARMOR_BAR;
        idArr[1] = armorBar;
        Identifier healthBar = VanillaHudElements.HEALTH_BAR;
        idArr[2] = healthBar;
        Identifier foodBar = VanillaHudElements.FOOD_BAR;
        idArr[3] = foodBar;
        Identifier airBar = VanillaHudElements.AIR_BAR;
        idArr[4] = airBar;
        Identifier mountHealth = VanillaHudElements.MOUNT_HEALTH;
        idArr[5] = mountHealth;
        Identifier infoBar = VanillaHudElements.INFO_BAR;
        idArr[6] = infoBar;
        Identifier experienceLevel = VanillaHudElements.EXPERIENCE_LEVEL;
        idArr[7] = experienceLevel;
        Identifier heldItemTooltip = VanillaHudElements.HELD_ITEM_TOOLTIP;
        idArr[8] = heldItemTooltip;
        int length = Array.getLength(idArr);

        for (int i = 0; i < length; i++) {
            Object obj2 = idArr[i];
            Function func2 = resolveFunction82();
            HudElementRegistry.replaceElement((Identifier)obj2, func2);
        }

        Identifier bossBar = VanillaHudElements.BOSS_BAR;
        Function func3 = resolveFunction();
        HudElementRegistry.replaceElement(bossBar, func3);
        Identifier mobEffects = VanillaHudElements.MOB_EFFECTS;
        Function func4 = resolveFunction87();
        HudElementRegistry.replaceElement(mobEffects, func4);
        Identifier scoreboard = VanillaHudElements.SCOREBOARD;
        Function func5 = resolveFunction64();
        HudElementRegistry.replaceElement(scoreboard, func5);

    }

    public static HudElement makeReturn675(ModuleRegistry moduleRegistry) {
        return (_p0, _p1) -> { VeylanceClient.writeValue118(moduleRegistry, _p0, _p1); };
    }

    public static HudElement makeReturn676(ModuleRegistry moduleRegistry) {
        return (_p0, _p1) -> { VeylanceClient.writeValue119(moduleRegistry, _p0, _p1); };
    }

    public static HudElement makeReturn677(ModuleRegistry moduleRegistry) {
        return (_p0, _p1) -> { VeylanceClient.writeValue120(moduleRegistry, _p0, _p1); };
    }

    public static HudElement makeReturn678(ArrowsModule arrowsModule) {
        return (_p0, _p1) -> { arrowsModule.render171(_p0, _p1); };
    }

    public static HudElement makeReturn679(UiComponent10 cls_0360) {
        return (_p0, _p1) -> { cls_0360.render198(_p0, _p1); };
    }

    public static HudElement makeReturn680(BlockESPModule blockESPModule) {
        return (_p0, _p1) -> { blockESPModule.render173(_p0, _p1); };
    }

    public static EndExtraction makeReturn682(TrailsModule trailsModule) {
        return (_p0) -> { trailsModule.process357(_p0); };
    }

    public static CollectSubmits makeReturn683(FlyModule flyModule) {
        return (_p0) -> { flyModule.process245(_p0); };
    }

    public static CollectSubmits makeReturn684(ModuleRegistry moduleRegistry) {
        return (_p0) -> { VeylanceClient.writeValue125(moduleRegistry, _p0); };
    }

    public static CollectSubmits makeReturn685(ModuleRegistry moduleRegistry) {
        return (_p0) -> { VeylanceClient.writeValue126(moduleRegistry, _p0); };
    }

    public static CollectSubmits makeReturn686(ModuleRegistry moduleRegistry) {
        return (_p0) -> { VeylanceClient.writeValue127(moduleRegistry, _p0); };
    }

    public static CollectSubmits makeReturn687(AutoVillagerModule autoVillagerModule) {
        return (_p0) -> { autoVillagerModule.submit(_p0); };
    }

    public static CollectSubmits makeReturn688(TrailsModule trailsModule) {
        return (_p0) -> { trailsModule.process359(_p0); };
    }

    public static EndExtraction makeReturn689(ChinaHatModule chinaHatModule) {
        return (_p0) -> { chinaHatModule.process284(_p0); };
    }

    public static CollectSubmits makeReturn691(ChinaHatModule chinaHatModule) {
        return (_p0) -> { chinaHatModule.process285(_p0); };
    }

    public static CollectSubmits makeReturn692(JumpCircleModule jumpCircleModule) {
        return (_p0) -> { jumpCircleModule.process304(_p0); };
    }

    public static CollectSubmits makeReturn693(HitEffectModule hitEffectModule) {
        return (_p0) -> { hitEffectModule.process298(_p0); };
    }

    public static CollectSubmits makeReturn694(NavigationController navigationController) {
        return (_p0) -> { navigationController.render(_p0); };
    }

    public static CollectSubmits makeReturn695(FirefliesModule firefliesModule) {
        return (_p0) -> { firefliesModule.process293(_p0); };
    }

    public static CollectSubmits makeReturn696(NightGardenModule nightGardenModule) {
        return (_p0) -> { nightGardenModule.process314(_p0); };
    }

    public static CollectSubmits makeReturn697(SvetochModule svetochModule) {
        return (_p0) -> { svetochModule.process340(_p0); };
    }

    public static CollectSubmits makeReturn698(LineGlyphsModule lineGlyphsModule) {
        return (_p0) -> { lineGlyphsModule.process305(_p0); };
    }

    public static CollectSubmits makeReturn699(KillEffectModule killEffectModule) {
        return (_p0) -> { killEffectModule.submit(_p0); };
    }

    public static CollectSubmits makeReturn700(TotemSpiritModule totemSpiritModule) {
        return (_p0) -> { totemSpiritModule.reset43(_p0); };
    }

    public static CollectSubmits makeReturn702(LuaScriptRuntime luaScriptRuntime) {
        return (_p0) -> { luaScriptRuntime.render3D(_p0); };
    }

    public static CollectSubmits makeReturn703(BlockOverlayModule blockOverlayModule) {
        return (_p0) -> { blockOverlayModule.reset33(_p0); };
    }

    public static CollectSubmits makeReturn704(BackTrackModule backTrackModule) {
        return (_p0) -> { backTrackModule.process153(_p0); };
    }

    public static CollectSubmits makeReturn705(BlockBreakModule blockBreakModule) {
        return (_p0) -> { blockBreakModule.process278(_p0); };
    }

    public static CollectSubmits makeReturn706(GroundCubesModule groundCubesModule) {
        return (_p0) -> { groundCubesModule.process296(_p0); };
    }

    public static CollectSubmits makeReturn707(DangerZoneModule dangerZoneModule) {
        return (_p0) -> { dangerZoneModule.process289(_p0); };
    }

    public static CollectSubmits makeReturn708(BlockESPModule blockESPModule) {
        return (_p0) -> { blockESPModule.process282(_p0); };
    }

    public static CollectSubmits makeReturn709(ChestTrackerModule chestTrackerModule) {
        return (_p0) -> { chestTrackerModule.submit(_p0); };
    }

    public static CollectSubmits makeReturn710(BaseFinderModule baseFinderModule) {
        return (_p0) -> { baseFinderModule.process178(_p0); };
    }

    public static HudElement makeReturn2(BaseFinderModule baseFinderModule) {
        return (_p0, _p1) -> { baseFinderModule.render160(_p0, _p1); };
    }

    public static CollectSubmits makeReturn3(ElytraTargetModule elytraTargetModule) {
        return (_p0) -> { elytraTargetModule.process155(_p0); };
    }

    public static CollectSubmits makeReturn4(AutoBrewModule autoBrewModule) {
        return (_p0) -> { autoBrewModule.submit(_p0); };
    }

    public static CollectSubmits makeReturn5(OrbitModule orbitModule) {
        return (_p0) -> { orbitModule.process316(_p0); };
    }

    public static EndExtraction makeReturn6(PetModule petModule) {
        return (_p0) -> { petModule.process326(_p0); };
    }

    public static CollectSubmits makeReturn7(PetModule petModule) {
        return (_p0) -> { petModule.process328(_p0); };
    }

    public static EndExtraction makeReturn8(BikeRideController bikeRideController) {
        return (_p0) -> { bikeRideController.process121(_p0); };
    }

    public static CollectSubmits makeReturn9(BikeRideController bikeRideController) {
        return (_p0) -> { bikeRideController.process129(_p0); };
    }

    public static EndExtraction makeReturn10(PetFollowerRenderer petFollowerRenderer) {
        return (_p0) -> { petFollowerRenderer.extract(_p0); };
    }

    public static CollectSubmits makeReturn11(PetFollowerRenderer petFollowerRenderer) {
        return (_p0) -> { petFollowerRenderer.submit(_p0); };
    }

    public static CollectSubmits makeReturn13(ShockwaveModule shockwaveModule) {
        return (_p0) -> { shockwaveModule.submit(_p0); };
    }

    public static CollectSubmits makeReturn14(AtmosphereModule atmosphereModule) {
        return (_p0) -> { atmosphereModule.process273(_p0); };
    }

    public static CollectSubmits makeReturn15(WetWorldModule wetWorldModule) {
        return (_p0) -> { wetWorldModule.process363(_p0); };
    }

    public static CollectSubmits makeReturn16(WorldParticleModule worldParticleModule) {
        return (_p0) -> { worldParticleModule.process365(_p0); };
    }

    public static CollectSubmits makeReturn17(ParticlesModule particlesModule) {
        return (_p0) -> { particlesModule.process324(_p0); };
    }

    public static EndExtraction makeReturn18(TargetESPModule targetESPModule) {
        return (_p0) -> { targetESPModule.process341(_p0); };
    }

    public static CollectSubmits makeReturn19(TargetESPModule targetESPModule) {
        return (_p0) -> { targetESPModule.process347(_p0); };
    }

    public static EndExtraction makeReturn20(PredictionModule predictionModule) {
        return (_p0) -> { predictionModule.process333(_p0); };
    }

    public static CollectSubmits makeReturn21(PredictionModule predictionModule) {
        return (_p0) -> { predictionModule.process334(_p0); };
    }

    public static EndExtraction makeReturn22(CrystalGlowModule crystalGlowModule) {
        return (_p0) -> { crystalGlowModule.process287(_p0); };
    }

    public static CollectSubmits makeReturn24(CrystalGlowModule crystalGlowModule) {
        return (_p0) -> { crystalGlowModule.process288(_p0); };
    }

    public static StartTick makeReturn25(ModuleRegistry moduleRegistry) {
        return (_p0) -> { VeylanceClient.writeValue128(moduleRegistry, _p0); };
    }

    public static EndTick makeReturn26(
        ModuleRegistry moduleRegistry,
        Consumer consumer,
        NavigationController navigationController,
        MacroManager macroManager,
        AutoBuyManager autoBuyManager,
        BackgroundClientManager backgroundClientManager,
        NeuralRotationService neuralRotationService,
        NeuroRotationService neuroRotationService
    ) {
        return (_p0) -> {
            VeylanceClient.writeValue129(
            moduleRegistry, consumer, navigationController, macroManager, autoBuyManager, backgroundClientManager, neuralRotationService, neuroRotationService, _p0
            );
        };
    }

    public static void writeValue116(Minecraft mc) {
        lmb_onInitializeClient_0(mc);
    }

    public static void writeValue117(Minecraft mc) {
        lmb_onInitializeClient_1(mc);
    }

    public static void writeValue118(ModuleRegistry moduleRegistry, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        lmb_onInitializeClient_2(moduleRegistry, graphics, deltaTracker);
    }

    public static void writeValue119(ModuleRegistry moduleRegistry, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        lmb_onInitializeClient_3(moduleRegistry, graphics, deltaTracker);
    }

    public static void writeValue120(ModuleRegistry moduleRegistry, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        lmb_onInitializeClient_4(moduleRegistry, graphics, deltaTracker);
    }

    public static void writeValue121(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        lmb_onInitializeClient_5(graphics, deltaTracker);
    }

    public static void writeValue122(Minecraft mc) {
        lmb_onInitializeClient_6(mc);
    }

    public static void writeValue123(Component component, boolean flag) {
        lmb_onInitializeClient_7(component, flag);
    }

    public static void writeValue124(Component component, PlayerChatMessage playerChatMessage, GameProfile gameProfile, Bound bound, Instant instant) {
        lmb_onInitializeClient_8(component, playerChatMessage, gameProfile, bound, instant);
    }

    public static void writeValue125(ModuleRegistry moduleRegistry, LevelRenderContext levelRenderContext) {
        lmb_onInitializeClient_9(moduleRegistry, levelRenderContext);
    }

    public static void writeValue126(ModuleRegistry moduleRegistry, LevelRenderContext levelRenderContext) {
        lmb_onInitializeClient_10(moduleRegistry, levelRenderContext);
    }

    public static void writeValue127(ModuleRegistry moduleRegistry, LevelRenderContext levelRenderContext) {
        lmb_onInitializeClient_11(moduleRegistry, levelRenderContext);
    }

    public static void writeValue128(ModuleRegistry moduleRegistry, Minecraft mc) {
        lmb_onInitializeClient_12(moduleRegistry, mc);
    }

    public static void writeValue129(
        ModuleRegistry moduleRegistry,
        Consumer consumer,
        NavigationController navigationController,
        MacroManager macroManager,
        AutoBuyManager autoBuyManager,
        BackgroundClientManager backgroundClientManager,
        NeuralRotationService neuralRotationService,
        NeuroRotationService neuroRotationService,
        Minecraft mc
    ) {
        lmb_onInitializeClient_13(moduleRegistry, consumer, navigationController, macroManager, autoBuyManager, backgroundClientManager, neuralRotationService, neuroRotationService, mc);
    }

    public static HudElement readValue194(HudElement hudElement) {
        return lmb_registerNameTags_0(hudElement);
    }

    public static HudElement readValue195(HudElement hudElement) {
        return lmb_registerNameTags_1(hudElement);
    }

    public static HudElement readValue196(HudElement hudElement) {
        return lmb_registerNameTags_2(hudElement);
    }

    public static HudElement readValue197(HudElement hudElement) {
        return lmb_registerNameTags_3(hudElement);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance");
        LOGGER = logger;
    }

}
