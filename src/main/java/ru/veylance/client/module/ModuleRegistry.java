package ru.veylance.client.module;
import ru.veylance.client.module.misc.AhHelperModule;
import ru.veylance.client.module.combat.AimAssistModule;
import ru.veylance.client.module.combat.AimBotModule;
import ru.veylance.client.module.movement.AirStuckModule;
import ru.veylance.client.module.visuals.AmbienceModule;
import ru.veylance.client.module.misc.AncientBotModule;
import ru.veylance.client.module.visuals.AnimationsModule;
import ru.veylance.client.module.misc.AppleFarmerModule;
import ru.veylance.client.module.visuals.ArrowsModule;
import ru.veylance.client.module.visuals.AtmosphereModule;
import ru.veylance.client.config.AtomicProperties;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.player.AutoAcceptModule;
import ru.veylance.client.module.player.AutoArmorModule;
import ru.veylance.client.module.player.AutoBrewModule;
import ru.veylance.client.module.misc.AutoBuyModule;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.module.misc.AutoDuelModule;
import ru.veylance.client.module.misc.AutoGlowstoneModule;
import ru.veylance.client.module.misc.AutoJoinModule;
import ru.veylance.client.module.player.AutoLeaveModule;
import ru.veylance.client.module.misc.AutoReznyaModule;
import ru.veylance.client.module.misc.AutoSellModule;
import ru.veylance.client.module.combat.AutoSwapModule;
import ru.veylance.client.module.player.AutoToolModule;
import ru.veylance.client.module.combat.AutoTotemModule;
import ru.veylance.client.module.misc.AutoVillagerModule;
import ru.veylance.client.module.misc.AutoWardenModule;
import ru.veylance.client.module.combat.BackTrackModule;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.util.BackgroundModule;
import ru.veylance.client.module.movement.BaggerModule;
import ru.veylance.client.module.misc.BaseFinderModule;
import ru.veylance.client.util.BikeRideController;
import ru.veylance.client.module.visuals.BlockBreakModule;
import ru.veylance.client.module.visuals.BlockESPModule;
import ru.veylance.client.module.visuals.BlockOverlayModule;
import ru.veylance.client.module.visuals.CameraSettingsModule;
import ru.veylance.client.module.misc.ChestStealerModule;
import ru.veylance.client.module.misc.ChestTrackerModule;
import ru.veylance.client.module.visuals.ChinaHatModule;
import ru.veylance.client.module.visuals.ChunkAnimationModule;
import ru.veylance.client.module.player.ClickActionModule;
import ru.veylance.client.module.visuals.ClickGuiModule;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.module.visuals.CrosshairModule;
import ru.veylance.client.module.visuals.CrystalGlowModule;
import ru.veylance.client.module.visuals.CustomFogModule;
import ru.veylance.client.module.visuals.DangerZoneModule;
import ru.veylance.client.module.misc.DiscordRPCModule;
import ru.veylance.client.module.visuals.DropViewerModule;
import ru.veylance.client.module.movement.ElytraAccelerationModule;
import ru.veylance.client.module.movement.ElytraBoosterModule;
import ru.veylance.client.module.player.ElytraHelperModule;
import ru.veylance.client.module.movement.ElytraMotionModule;
import ru.veylance.client.module.combat.ElytraTargetModule;
import ru.veylance.client.module.visuals.EnemyCooldownsModule;
import ru.veylance.client.module.misc.FPSBoosterModule;
import ru.veylance.client.module.misc.FakePlayerModule;
import ru.veylance.client.module.visuals.FirefliesModule;
import ru.veylance.client.module.movement.FlyModule;
import ru.veylance.client.module.visuals.FogBlurModule;
import ru.veylance.client.module.visuals.FreeCameraModule;
import ru.veylance.client.module.visuals.FreeLookModule;
import ru.veylance.client.module.visuals.FullBrightModule;
import ru.veylance.client.module.player.GodModeModule;
import ru.veylance.client.module.movement.GrimGlideModule;
import ru.veylance.client.module.visuals.GroundCubesModule;
import ru.veylance.client.module.visuals.HUDModule;
import ru.veylance.client.module.visuals.HitEffectModule;
import ru.veylance.client.module.combat.killaura.InteractionRotationState;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.player.InventoryPresetsModule;
import ru.veylance.client.module.visuals.ItemESPModule;
import ru.veylance.client.module.visuals.ItemPhysicsModule;
import ru.veylance.client.module.player.ItemScrollerModule;
import ru.veylance.client.module.visuals.JumpCircleModule;
import ru.veylance.client.module.player.KTLeaveModule;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.visuals.KillEffectModule;
import ru.veylance.client.cosmetic.KnifeCosmeticRenderer;
import ru.veylance.client.module.misc.LayoutFixerModule;
import ru.veylance.client.module.visuals.LineGlyphsModule;
import ru.veylance.client.module.player.LockSlotModule;
import ru.veylance.client.module.player.LootProtectModule;
import ru.veylance.client.module.visuals.LowHPModule;
import ru.veylance.client.module.combat.MaceExploitModule;
import ru.veylance.client.module.combat.MaceHelperModule;
import ru.veylance.client.util.ModulePreviewSelection;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.visuals.MotionBlurModule;
import ru.veylance.client.module.misc.NBTParserModule;
import ru.veylance.client.module.misc.NameProtectModule;
import ru.veylance.client.module.visuals.NameTagsModule;
import ru.veylance.client.module.visuals.NightGardenModule;
import ru.veylance.client.module.player.NoDelayModule;
import ru.veylance.client.module.movement.NoFallModule;
import ru.veylance.client.module.combat.NoFriendDamageModule;
import ru.veylance.client.module.player.NoPushModule;
import ru.veylance.client.module.visuals.NoRenderModule;
import ru.veylance.client.module.combat.NoSlotChangeModule;
import ru.veylance.client.module.movement.NoSlowModule;
import ru.veylance.client.module.movement.NoWebModule;
import ru.veylance.client.module.visuals.OrbitModule;
import ru.veylance.client.module.visuals.ParticlesModule;
import ru.veylance.client.module.misc.GlobalsModule;
import ru.veylance.client.module.visuals.PetModule;
import ru.veylance.client.module.visuals.PredictionModule;
import ru.veylance.client.module.visuals.ScanWorldModule;
import ru.veylance.client.module.visuals.SeeInvisibleModule;
import ru.veylance.client.module.player.ServerHelperModule;
import ru.veylance.client.module.visuals.ShaderESPModule;
import ru.veylance.client.module.visuals.ShaderHandModule;
import ru.veylance.client.module.visuals.ShockwaveModule;
import ru.veylance.client.module.visuals.SkyShaderModule;
import ru.veylance.client.module.visuals.SpatialModule;
import ru.veylance.client.module.movement.SpearBoostModule;
import ru.veylance.client.module.movement.SpeedModule;
import ru.veylance.client.module.movement.SpiderModule;
import ru.veylance.client.module.movement.SprintModule;
import ru.veylance.client.module.visuals.SvetochModule;
import ru.veylance.client.module.visuals.SwingAnimationModule;
import ru.veylance.client.module.visuals.TargetESPModule;
import ru.veylance.client.module.combat.TargetPearlModule;
import ru.veylance.client.module.movement.TimerModule;
import ru.veylance.client.module.visuals.TotemSpiritModule;
import ru.veylance.client.module.visuals.TrailsModule;
import ru.veylance.client.module.combat.TriggerBotModule;
import ru.veylance.client.module.misc.UnhookModule;
import ru.veylance.client.module.misc.UseTrackerModule;
import ru.veylance.client.module.visuals.ViewModelModule;
import ru.veylance.client.module.movement.WaterSpeedModule;
import ru.veylance.client.module.visuals.WetWorldModule;
import ru.veylance.client.module.visuals.WorldParticleModule;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.Exceptions;

public final class ModuleRegistry {
    private static final Logger LOGGER;
    public static final ModuleRegistry INSTANCE;
    private final Path configPath = ClientPaths.resolvePath("veylance-modules.properties");
    private final Map<String, ClientModule> modulesById = new LinkedHashMap<>();
    private volatile List<ClientModule> modules;
    private volatile ModuleRegistry.TypeIndex lookupCache;
    private boolean loading;
    private final Set pressedKeys = new HashSet();

    private ModuleRegistry() {
        this.registerInternal(new HUDModule());
        this.registerInternal(new NameTagsModule());
        this.registerInternal(new ArrowsModule());
        this.registerInternal(new SprintModule());
        this.registerInternal(new SpeedModule());
        this.registerInternal(new SpearBoostModule());
        this.registerInternal(new ElytraMotionModule());
        this.registerInternal(new FlyModule());
        this.registerInternal(new SpiderModule());
        this.registerInternal(new AirStuckModule());
        this.registerInternal(new NoFallModule());
        this.registerInternal(new NoSlowModule());
        this.registerInternal(new TimerModule());
        this.registerInternal(new InventoryMoveModule());
        this.registerInternal(new AutoTotemModule());
        this.registerInternal(new AutoSwapModule());
        this.registerInternal(new AutoCrystallModule());
        this.registerInternal(new AttackAuraModule());
        this.registerInternal(new BackTrackModule());
        this.registerInternal(new TriggerBotModule());
        this.registerInternal(new AimAssistModule());
        this.registerInternal(new AimBotModule());
        this.registerInternal(new NoFriendDamageModule());
        this.registerInternal(new MaceHelperModule());
        this.registerInternal(new MaceExploitModule());
        this.registerInternal(new TargetPearlModule());
        this.registerInternal(new LootProtectModule());
        this.registerInternal(new NoDelayModule());
        this.registerInternal(new NoPushModule());
        this.registerInternal(new AutoAcceptModule());
        this.registerInternal(new ClickActionModule());
        this.registerInternal(new ServerHelperModule());
        this.registerInternal(new AutoBrewModule());
        this.registerInternal(new TrailsModule());
        this.registerInternal(new TargetESPModule());
        this.registerInternal(new ChinaHatModule());
        this.registerInternal(new SeeInvisibleModule());
        this.registerInternal(new JumpCircleModule());
        this.registerInternal(new HitEffectModule());
        this.registerInternal(new KillEffectModule());
        this.registerInternal(new TotemSpiritModule());
        this.registerInternal(new ShaderHandModule());
        this.registerInternal(new ShaderESPModule());
        this.registerInternal(new BlockOverlayModule());
        this.registerInternal(new BlockBreakModule());
        this.registerInternal(new ItemPhysicsModule());
        this.registerInternal(new CameraSettingsModule());
        this.registerInternal(new ru.veylance.client.module.visuals.AspectRatioModule());
        this.registerInternal(new FreeLookModule());
        this.registerInternal(new FreeCameraModule());
        this.registerInternal(new AnimationsModule());
        this.registerInternal(new GroundCubesModule());
        this.registerInternal(new CrosshairModule());
        this.registerInternal(new DangerZoneModule());
        this.registerInternal(new BlockESPModule());
        this.registerInternal(new LowHPModule());
        this.registerInternal(new EnemyCooldownsModule());
        this.registerInternal(new ElytraTargetModule());
        this.registerInternal(new ElytraBoosterModule());
        this.registerInternal(new GrimGlideModule());
        this.registerInternal(new ElytraAccelerationModule());
        this.registerInternal(new BaggerModule());
        this.registerInternal(new NoSlotChangeModule());
        this.registerInternal(new WaterSpeedModule());
        this.registerInternal(new NoWebModule());
        this.registerInternal(new ElytraHelperModule());
        this.registerInternal(new AutoToolModule());
        this.registerInternal(new LockSlotModule());
        this.registerInternal(new ItemScrollerModule());
        this.registerInternal(new InventoryPresetsModule());
        this.registerInternal(new AutoArmorModule());
        this.registerInternal(new AutoLeaveModule());
        this.registerInternal(new KTLeaveModule());
        this.registerInternal(new GodModeModule());
        this.registerInternal(new ChestStealerModule());
        this.registerInternal(new ChestTrackerModule());
        this.registerInternal(new BaseFinderModule());
        this.registerInternal(new UseTrackerModule());
        this.registerInternal(new AutoWardenModule());
        this.registerInternal(new AutoGlowstoneModule());
        this.registerInternal(new AncientBotModule());
        this.registerInternal(new AppleFarmerModule());
        this.registerInternal(new AutoVillagerModule());
        this.registerInternal(new AutoReznyaModule());
        this.registerInternal(new AutoJoinModule());
        this.registerInternal(new AutoDuelModule());
        this.registerInternal(new AhHelperModule());
        this.registerInternal(new AutoSellModule());
        this.registerInternal(new DiscordRPCModule());
        this.registerInternal(new AutoBuyModule());
        this.registerInternal(new GlobalsModule());
        this.registerInternal(new LayoutFixerModule());
        this.registerInternal(new NameProtectModule());
        this.registerInternal(new OrbitModule());
        this.registerInternal(new PetModule());
        this.registerInternal(new ShockwaveModule());
        this.registerInternal(new MotionBlurModule());
        this.registerInternal(new AtmosphereModule());
        this.registerInternal(new WetWorldModule());
        this.registerInternal(new ScanWorldModule());
        this.registerInternal(new WorldParticleModule());
        this.registerInternal(new ParticlesModule());
        this.registerInternal(new FirefliesModule());
        this.registerInternal(new NightGardenModule());
        this.registerInternal(new SvetochModule());
        this.registerInternal(new LineGlyphsModule());
        this.registerInternal(new AmbienceModule());
        this.registerInternal(new FullBrightModule());
        this.registerInternal(new SkyShaderModule());
        this.registerInternal(new ChunkAnimationModule());
        this.registerInternal(new CustomFogModule());
        this.registerInternal(new FogBlurModule());
        this.registerInternal(new PredictionModule());
        this.registerInternal(new ItemESPModule());
        this.registerInternal(new DropViewerModule());
        this.registerInternal(new SpatialModule());
        this.registerInternal(new CrystalGlowModule());
        this.registerInternal(new NoRenderModule());
        this.registerInternal(new SwingAnimationModule());
        this.registerInternal(new ViewModelModule());
        this.registerInternal(new FakePlayerModule());
        this.registerInternal(new NBTParserModule());
        this.registerInternal(new UnhookModule());
        this.registerInternal(new ru.veylance.client.module.misc.DoubleJoinerModule());
        this.registerInternal(new FPSBoosterModule());
        this.registerInternal(new ClickGuiModule());
        this.modules = List.copyOf(this.modulesById.values());
        this.load();
    }

    private void registerInternal(ClientModule clientModule) {
        if (this.modulesById.putIfAbsent(clientModule.getId(), clientModule) != null) {
            throw new IllegalArgumentException("Duplicate module id: " + clientModule.getId());
        }

        clientModule.setStateListener(makeRunnable25(this));
    }

    public List<ClientModule> getModules() {
        return this.modules;
    }

    public List<ClientModule> getModulesByCategory(ModuleCategory moduleCategory) {
        return this.modules.stream().filter(makePredicate12(moduleCategory)).toList();
    }

    public ClientModule getById(String str) {
        return this.modulesById.get(str);
    }

    public synchronized void register(ClientModule clientModule) {
        if (!UnhookModule.check149() && !this.modulesById.containsKey(clientModule.getId())) {
            this.registerInternal(clientModule);
            this.modules = List.copyOf(this.modulesById.values());
            this.load();
        }
    }

    public synchronized void replace(ClientModule clientModule) {
        if (this.modulesById.containsKey(clientModule.getId())) {
            this.modulesById.put(clientModule.getId(), clientModule);
            clientModule.setStateListener(makeRunnable26(this));
            this.modules = List.copyOf(this.modulesById.values());
        }
    }

    public synchronized void unregister(String str) {
        if (!UnhookModule.check149()) {
            ClientModule obj = this.modulesById.remove(str);
            if (obj != null) {
                if (obj.isEnabled()) {
                    obj.setEnabled(false);
                }

                this.modules = List.copyOf(this.modulesById.values());
            }
        }
    }

    public ClientModule getByClass(Class clazz) {
        if (BackgroundClientManager.check6() && BackgroundModule.class.isAssignableFrom(clazz)) {
            return BackgroundClientManager.INSTANCE.resolveClientModule(clazz);
        }

        List modules = this.modules;
        ModuleRegistry.TypeIndex lookupCache = this.lookupCache;
        if (lookupCache == null || lookupCache.entries72 != modules) {
            this.lookupCache = lookupCache = new ModuleRegistry.TypeIndex(modules);
        }

        Object obj = lookupCache.table65.get(clazz);
        if (obj == null) {
            ClientModule obj2 = null;

            for (ClientModule clientModule : (Iterable<ClientModule>)(Object)(modules)) {
                if (clazz.isInstance(clientModule)) {
                    obj2 = clientModule;
                    break;
                }
            }

            obj = obj2 == null ? ModuleRegistry.TypeIndex.state193 : obj2;
            lookupCache.table65.put(clazz, obj);
        }

        return obj == ModuleRegistry.TypeIndex.state193 ? null : (ClientModule)clazz.cast(obj);
    }

    public void tick(Minecraft mc) {
        if (ModuleSuspension.isSuspended()) {
            this.pressedKeys.clear();
        } else {
            if (!mc.getWindow().isFocused() || mc.level == null) {
                this.pressedKeys.clear();
            }

            for (ClientModule clientModule : this.modules) {
                if (clientModule.isEnabled()
                    || ModulePreviewSelection.isSelectedAndVisible(clientModule)
                    || clientModule instanceof ClickActionModule clickActionModule && (clickActionModule.check236() || clickActionModule.check237())
                    || clientModule instanceof ServerHelperModule && ((ServerHelperModule)clientModule).isValid20()
                    || clientModule instanceof GodModeModule && ((GodModeModule)clientModule).check252()) {
                    clientModule.tick(mc);
                }
            }
        }
    }

    public void apply14(int i, int i2, boolean flag) {
        if (i2 == 0) {
            this.pressedKeys.remove(i);
        } else if (i2 == 1 && KeybindNames.isValidBind(i) && this.pressedKeys.add(i) && flag && !UnhookModule.check149()) {
            for (ClientModule clientModule : this.modules) {
                if (clientModule.getKeyBind() == i) {
                    if (clientModule instanceof ChestTrackerModule) {
                        ((ChestTrackerModule)clientModule).process182();
                    } else {
                        clientModule.toggle();
                    }
                }
            }
        }
    }

    public void update25(Minecraft mc, int i, int i2) {
        if (UnhookModule.check149()) {
            this.apply14(i, i2, false);
        } else {
            this.apply14(
                i,
                i2,
                mc.level != null
                    && mc.player != null
                    && mc.gui.screen() == null
                    && mc.gui.overlay() == null
                    && !mc.isPaused()
                    && mc.isWindowActive()
            );
            ClickActionModule clickActionModule = (ClickActionModule)this.getByClass(ClickActionModule.class);
            if (clickActionModule != null) {
                clickActionModule.update149(mc, i, i2);
            }

            ServerHelperModule serverHelperModule = (ServerHelperModule)this.getByClass(ServerHelperModule.class);
            if (serverHelperModule != null) {
                serverHelperModule.update163(mc, i, i2);
            }

            AutoSwapModule autoSwapModule = (AutoSwapModule)this.getByClass(AutoSwapModule.class);
            if (autoSwapModule != null) {
                autoSwapModule.update49(mc, i, i2);
            }

            SpearBoostModule spearBoostModule = (SpearBoostModule)this.getByClass(SpearBoostModule.class);
            if (spearBoostModule != null) {
                spearBoostModule.update145(mc, i, i2);
            }

            FreeLookModule freeLookModule = (FreeLookModule)this.getByClass(FreeLookModule.class);
            if (freeLookModule != null) {
                freeLookModule.update194(mc, i, i2);
            }

            CameraSettingsModule cameraSettingsModule = (CameraSettingsModule)this.getByClass(CameraSettingsModule.class);
            if (cameraSettingsModule != null) {
                cameraSettingsModule.update189(mc, i, i2);
            }

            ElytraHelperModule elytraHelperModule = (ElytraHelperModule)this.getByClass(ElytraHelperModule.class);
            if (elytraHelperModule != null) {
                elytraHelperModule.update158(mc, i, i2);
            }

            ElytraTargetModule elytraTargetModule = (ElytraTargetModule)this.getByClass(ElytraTargetModule.class);
            if (elytraTargetModule != null) {
                elytraTargetModule.update51(mc, i, i2);
            }

            KnifeCosmeticRenderer.handleInspectKey(mc, i, i2);
            BikeRideController.update5(mc, i, i2);
            NBTParserModule nbtParserModule = (NBTParserModule)this.getByClass(NBTParserModule.class);
            if (nbtParserModule != null) {
                nbtParserModule.update98(mc, i, i2);
            }

            AhHelperModule ahHelperModule = (AhHelperModule)this.getByClass(AhHelperModule.class);
            if (ahHelperModule != null) {
                ahHelperModule.update80(mc, i, i2);
            }

            AutoSellModule autoSellModule = (AutoSellModule)this.getByClass(AutoSellModule.class);
            if (autoSellModule != null) {
                autoSellModule.handleKey(mc, i, i2);
            }

            AutoBuyModule autoBuyModule = (AutoBuyModule)this.getByClass(AutoBuyModule.class);
            if (autoBuyModule != null) {
                autoBuyModule.update85(mc, i, i2);
            }

            GlobalsModule globals = (GlobalsModule)this.getByClass(GlobalsModule.class);
            if (globals != null) globals.handleKey(mc, i, i2);
            ChestTrackerModule chestTrackerModule = (ChestTrackerModule)this.getByClass(ChestTrackerModule.class);
            if (chestTrackerModule != null) {
                chestTrackerModule.update88(mc, i, i2);
            }

            BaseFinderModule baseFinderModule = (BaseFinderModule)this.getByClass(BaseFinderModule.class);
            if (baseFinderModule != null) {
                baseFinderModule.update86(mc, i, i2);
            }
        }
    }

    public void update26(Minecraft mc, int i, int i2) {
        this.update25(mc, KeybindNames.encodeMouseButton(i), i2);
    }

    public String resolveLabel40(ClientModule clientModule) {
        return KeybindNames.bind(clientModule.getKeyBind());
    }

    public void load() {
        if (!UnhookModule.check149() && Files.isRegularFile(this.configPath)) {
            Properties properties = new Properties();

            try (InputStream inputStream = Files.newInputStream(this.configPath)) {
                properties.load(inputStream);
            } catch (Throwable failure) {
                if (!(failure instanceof IllegalArgumentException) && !(failure instanceof IOException)) {
                    throw Exceptions.rethrow(failure);
                }

                Exception obj = (Exception)failure;
                LOGGER.warn("Unable to load module settings", obj);
                return;
            }

            this.process146(properties, false);
        }

    }

    public void process145(Properties properties) {
        this.process146(properties, true);
    }

    private void process146(Properties properties, boolean flag) {
        if (!UnhookModule.check149()) {
            Properties obj3 = SwingAnimationModule.resolveProperties3(properties);
            this.loading = true;

            try {
                for (ClientModule clientModule : this.modules) {
                    int obj = -1;

                    try {
                        obj = Integer.parseInt(obj3.getProperty(clientModule.getId() + ".bind", "-1"));
                    } catch (NumberFormatException var16x) {
                    }

                    if (clientModule instanceof FreeLookModule && obj >= 0 && obj3.getProperty(clientModule.getId() + ".lookBind") == null) {
                        obj3.setProperty(clientModule.getId() + ".lookBind", Integer.toString(obj));
                        obj = -1;
                    }

                    clientModule.setKeyBind(obj);
                    if (clientModule.isStatePersistent()) {
                        String property = obj3.getProperty(clientModule.getId() + ".enabled");
                        boolean enabledByDefault = clientModule.isEnabledByDefault();
                        if ("true".equalsIgnoreCase(property)) {
                            enabledByDefault = true;
                        } else if ("false".equalsIgnoreCase(property)) {
                            enabledByDefault = false;
                        }

                        for (Setting setting : clientModule.getSettings()) {
                            String obj2 = resolveLabel41(obj3, clientModule, setting);
                            if (obj2 == null) {
                                process147(setting);
                            } else {
                                setting.load(obj2);
                            }
                        }

                        clientModule.setEnabled(enabledByDefault);
                    }
                }
            } finally {
                this.loading = false;
            }

            if (flag) {
                this.save();
            }
        }

    }

    private static String resolveLabel41(Properties properties, ClientModule clientModule, Setting setting) {
        String obj = clientModule.getId() + ".";
        String property = properties.getProperty(obj + setting.getId());
        if (clientModule instanceof GlobalsModule && "mark".equals(setting.getId()) && (property == null || "-1".equals(property))) {
            property = properties.getProperty("party.mark", property);
        }
        return property == null && setting instanceof MultiSelectSetting
            ? ((MultiSelectSetting)setting)
                .getOptions()
                .stream()
                .filter(makePredicate13(properties, obj))
                .map(((Function)((_p0) -> ((BooleanSetting)_p0).getId())))
                .collect(Collectors.joining(",")).toString()
            : property;
    }

    private static void process147(Setting setting) {
        if (!(setting instanceof ActionSetting)) {
            setting.setValue(setting.getDefaultValue());
        }
    }

    public Properties resolveProperties() {
        Properties properties = new Properties();

        for (ClientModule clientModule : this.modules) {
            if (clientModule.getKeyBind() != -1) {
                properties.setProperty(clientModule.getId() + ".bind", Integer.toString(clientModule.getKeyBind()));
            }

            if (clientModule.isStatePersistent()) {
                if (clientModule.isConfiguredEnabled() != clientModule.isEnabledByDefault()) {
                    properties.setProperty(clientModule.getId() + ".enabled", Boolean.toString(clientModule.isConfiguredEnabled()));
                }

                for (Setting setting : clientModule.getSettings()) {
                    if (!(setting instanceof ActionSetting) && !Objects.equals(setting.getValue(), setting.getDefaultValue())) {
                        properties.setProperty(clientModule.getId() + "." + setting.getId(), setting.serialize());
                    }
                }
            }
        }

        return properties;
    }

    public Properties resolveProperties2() {
        Properties properties = new Properties();

        for (ClientModule clientModule : this.modules) {
            properties.setProperty(clientModule.getId() + ".bind", Integer.toString(clientModule.getKeyBind()));
            if (clientModule.isStatePersistent()) {
                properties.setProperty(clientModule.getId() + ".enabled", Boolean.toString(clientModule.isConfiguredEnabled()));

                for (Setting setting : clientModule.getSettings()) {
                    properties.setProperty(clientModule.getId() + "." + setting.getId(), setting.serialize());
                }
            }
        }

        return properties;
    }

    public void save() {
        Properties obj = this.resolveProperties2();

        try {
            AtomicProperties.store(this.configPath, obj, "Veylance modules");
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            LOGGER.warn("Unable to save module settings", ioEx);
        }

    }

    private static boolean lmb_settingValue_0(Properties properties, String str, BooleanSetting booleanSetting) {
        String property = properties.getProperty(str + booleanSetting.getId());
        return "true".equalsIgnoreCase(property) || !"false".equalsIgnoreCase(property) && booleanSetting.getDefaultValue();
    }

    private void lmb_replace_0() {
        if (!this.loading) {
            this.save();
        }
    }

    private static boolean lmb_getModules_0(ModuleCategory moduleCategory, ClientModule clientModule) {
        return clientModule.getCategory() == moduleCategory && clientModule.isListed();
    }

    private void lmb_register_0() {
        if (!this.loading) {
            this.save();
        }
    }

    public static boolean evalCheck31(Object obj) {
        ModuleRegistry instance = INSTANCE;
        Class<AirStuckModule> clazz = AirStuckModule.class;
        AirStuckModule airStuckModule = (AirStuckModule)instance.getByClass(clazz);
        double y = ((LocalPlayer)obj).getDeltaMovement().y;
        int i = y != 0.0 ? (!Double.isNaN(y) && !Double.isNaN(0.0) ? Double.compare(y, 0.0) : 1) : 0;
        if (i >= 0) {
            return false;
        } else {
            double fallDistance = ((LocalPlayer)obj).fallDistance;
            int i2 = fallDistance != 2.0 ? (!Double.isNaN(fallDistance) && !Double.isNaN(2.0) ? Double.compare(fallDistance, 2.0) : -1) : 0;
            if (i2 < 0) {
                return false;
            } else if (((LocalPlayer)obj).isFallFlying()) {
                return false;
            } else if (((LocalPlayer)obj).isPassenger()) {
                return false;
            } else if (((LocalPlayer)obj).getAbilities().flying) {
                return false;
            } else {
                return airStuckModule != null && AirStuckModule.runStep56(airStuckModule) ? false : evalCheck269();
            }
        }
    }

    public static boolean evalCheck242(Object obj, Object obj2, Object obj3) {
        ModuleRegistry instance = INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        if (!AutoCrystallModule.runStep323(obj, obj2, obj3)) {
            return false;
        } else {
            return inventoryMoveModule == null ? true : !InventoryMoveModule.runStep384(inventoryMoveModule);
        }
    }

    public static boolean evalCheck269() {
        ModuleRegistry instance = INSTANCE;
        Class<AttackAuraModule> clazz = AttackAuraModule.class;
        AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
        return attackAuraModule != null && attackAuraModule.isEnabled() && AttackAuraModule.resolveObject236(attackAuraModule) != null;
    }

    public static Object resolveObject575(Object obj) {
        ModuleRegistry instance = INSTANCE;
        Class<AttackAuraModule> clazz = AttackAuraModule.class;
        AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
        if (attackAuraModule != null && AttackAuraModule.runStep368(attackAuraModule)) {
            float obj2 = AttackAuraModule.runStep125(attackAuraModule);
            float f = AttackAuraModule.runStep342(attackAuraModule);
            return Vec3.directionFromRotation(obj2, f);
        } else {
            return ((LocalPlayer)obj).getLookAngle();
        }
    }

    public static boolean evalCheck330() {
        ModuleRegistry instance = INSTANCE;
        Class<AutoBuyModule> clazz = AutoBuyModule.class;
        AutoBuyModule autoBuyModule = (AutoBuyModule)instance.getByClass(clazz);
        return autoBuyModule == null || autoBuyModule.isEnabled();
    }

    public static boolean evalCheck337(Object obj, Object obj2, Object obj3) {
        ModuleRegistry instance = INSTANCE;
        Class<AttackAuraModule> clazz = AttackAuraModule.class;
        AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
        if (attackAuraModule != null && attackAuraModule.isEnabled() && AttackAuraModule.resolveObject236(attackAuraModule) != null) {
            return true;
        }

        ModuleRegistry instance2 = INSTANCE;
        Class<AutoCrystallModule> clazz2 = AutoCrystallModule.class;
        AutoCrystallModule autoCrystallModule = (AutoCrystallModule)instance2.getByClass(clazz2);
        return autoCrystallModule != null && AutoCrystallModule.runStep329(autoCrystallModule, obj2)
            ? true
            : InteractionRotationState.hasMatch21() || ((LocalPlayer)obj3).isUsingItem();
    }

    public static boolean evalCheck7(Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && ((Minecraft)obj).gameMode != null) {
            AbstractContainerMenu containerMenu = player.containerMenu;
            InventoryMenu inventoryMenu = player.inventoryMenu;
            if (containerMenu == inventoryMenu
                && player.inventoryMenu.getCarried().isEmpty()
                && !player.isDeadOrDying()
                && player.connection.hasClientLoaded()
                && player.connection.getConnection().isConnected()) {
                ModuleRegistry instance = INSTANCE;
                Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
                InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
                return inventoryMoveModule == null || !InventoryMoveModule.runStep384(inventoryMoveModule);
            }
        }

        return false;
    }

    public static int calcNum12() {
        ModuleRegistry instance = INSTANCE;
        Class<MaceExploitModule> clazz = MaceExploitModule.class;
        MaceExploitModule maceExploitModule = (MaceExploitModule)instance.getByClass(clazz);
        ModuleRegistry instance2 = INSTANCE;
        Class<AttackAuraModule> clazz2 = AttackAuraModule.class;
        AttackAuraModule attackAuraModule = (AttackAuraModule)instance2.getByClass(clazz2);
        return maceExploitModule != null
                && maceExploitModule.isEnabled()
                && attackAuraModule != null
                && AttackAuraModule.resolveObject236(attackAuraModule) != null
            ? 40
            : 0;
    }

    public static Object resolveObject333() {
        ModuleRegistry instance = INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        return (InventoryMoveModule)instance.getByClass(clazz);
    }

    public static int calcNum103(Object obj) {
        ModuleRegistry instance = INSTANCE;
        Class<BackTrackModule> clazz = BackTrackModule.class;
        BackTrackModule backTrackModule = (BackTrackModule)instance.getByClass(clazz);
        int i;
        if (backTrackModule != null && backTrackModule.isEnabled()) {
            Object obj2 = ((SliderSetting)BackTrackModule.resolveObject690(backTrackModule)).getValue();
            i = (Integer)obj2 / 50 + 1;
        } else {
            i = 0;
        }

        return AutoCrystallModule.calcNum79(obj) + 6 + i;
    }

    public static Object resolveObject318(Object obj, Object obj2, Object obj3, double d) {
        ModuleRegistry instance = INSTANCE;
        Class<AttackAuraModule> clazz = AttackAuraModule.class;
        AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
        Object obj4;
        if (attackAuraModule != null && attackAuraModule.isEnabled()) {
            obj4 = AttackAuraModule.resolveObject236(attackAuraModule);
        } else {
            obj4 = null;
        }

        boolean obj5 = obj4 instanceof Player;
        if (obj5) {
            Player obj6 = (Player)obj4;
            if (evalCheck88(obj2, obj3, obj6, d)) {
                return obj6;
            }
        }

        return null;
    }

    public static boolean evalCheck88(Object obj, Object obj2, Object obj3, double d) {
        if (!BackTrackModule.runStep352(obj, obj2, obj3)) {
            return false;
        }

        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        AABB boundingBox = ((Player)obj3).getBoundingBox();
        double d2 = BackTrackModule.calcScalar9(eyePosition, boundingBox);
        int i = d2 != d ? (!Double.isNaN(d2) && !Double.isNaN(d) ? Double.compare(d2, d) : 1) : 0;
        return i <= 0;
    }

    public static Runnable makeRunnable25(ModuleRegistry moduleRegistry) {
        return () -> { ModuleRegistry.writeValue270(moduleRegistry); };
    }

    public static Predicate<ClientModule> makePredicate12(ModuleCategory moduleCategory) {
        return (_p0) -> ModuleRegistry.readValue422(moduleCategory, (ClientModule)_p0);
    }

    public static Runnable makeRunnable26(ModuleRegistry moduleRegistry) {
        return () -> { ModuleRegistry.writeValue271(moduleRegistry); };
    }

    public static Predicate<BooleanSetting> makePredicate13(Properties properties, String str) {
        return (_p0) -> ModuleRegistry.readValue423(properties, str, (BooleanSetting)_p0);
    }

    public static void writeValue270(ModuleRegistry moduleRegistry) {
        moduleRegistry.lmb_register_0();
    }

    public static boolean readValue422(ModuleCategory moduleCategory, ClientModule clientModule) {
        return lmb_getModules_0(moduleCategory, clientModule);
    }

    public static void writeValue271(ModuleRegistry moduleRegistry) {
        moduleRegistry.lmb_replace_0();
    }

    public static boolean readValue423(Properties properties, String str, BooleanSetting booleanSetting) {
        return lmb_settingValue_0(properties, str, booleanSetting);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/modules");
        LOGGER = logger;
        ModuleRegistry instance = new ModuleRegistry();
        INSTANCE = instance;
    }

    public static final class TypeIndex {
        public static final Object state193;
        public final List entries72;
        public final Map table65 = new ConcurrentHashMap();

        public TypeIndex(List list) {
            this.entries72 = list;
        }

        static {
            Object obj = new Object();
            state193 = obj;
        }
    }
}
