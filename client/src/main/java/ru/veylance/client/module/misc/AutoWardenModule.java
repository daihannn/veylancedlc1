package ru.veylance.client.module.misc;
import ru.veylance.client.util.AnarchyServerContext;
import ru.veylance.client.util.AutoWardenController;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.util.BackgroundModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ContainerLocationTracker;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.module.player.KTLeaveModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.module.StringSetting;
import ru.veylance.client.util.WardenAnarchyPresets;
import ru.veylance.client.util.WardenAnarchySwitcher;
import ru.veylance.client.util.WardenChestLooter;
import ru.veylance.client.util.WardenChestRoutes;
import ru.veylance.client.util.WardenChestScanner;
import ru.veylance.client.util.WardenChestState;
import ru.veylance.client.util.WardenChestTimerStore;
import ru.veylance.client.util.WardenExitController;
import ru.veylance.client.util.WardenHomeDiscovery;
import ru.veylance.client.util.WardenModifierTimers;
import ru.veylance.client.util.WardenRouteConfig;
import ru.veylance.client.util.WardenRouteSelector;
import ru.veylance.client.util.WardenSupplyController;
import ru.veylance.client.util.WardenWorldState;
import ru.veylance.client.gui.WidgetDrawing;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AutoWardenModule extends ClientModule implements HudElement, BackgroundModule {
    private static final Object state290;
    private final StringSetting stringSetting9;
    private final StringSetting storage_clan_homeSetting;
    private final StringSetting return_homeSetting;
    private final StringSetting equipment_containerSetting;
    private final StringSetting loot_containerSetting;
    private final SliderSetting flight_speedSetting;
    private final BooleanSetting showhudSetting;
    private final BooleanSetting show_chestsSetting;
    private final AutoWardenController autoWardenController1;
    private final WardenChestScanner wardenChestScanner;
    private final ContainerLocationTracker containerLocationTracker3;
    private final WardenChestTimerStore wardenChestTimerStore1;
    private volatile int count734;
    private Object state291;
    private Object state292;
    private int count735;
    private String label335;
    private Object state293;
    private long stamp193;
    private volatile boolean enabled226;
    private volatile int count736;
    private String label336;

    public AutoWardenModule() {
        super("autowarden", "AutoWarden", ModuleCategory.MISC, "hud-box", 0.0F, false);
        this.stringSetting9 = (StringSetting)this.addSetting(new StringSetting("anarchy", "Анархия", "215").setMaxLength(400));
        this.storage_clan_homeSetting = (StringSetting)this.addSetting(new StringSetting("storage_clan_home", "Клан хом склада", "storage"));
        this.return_homeSetting = (StringSetting)this.addSetting(new StringSetting("return_home", "Хом для вардена", "home"));
        this.equipment_containerSetting = (StringSetting)this.addSetting(new StringSetting("equipment_container", "Сундук снабжения", "priv"));
        this.loot_containerSetting = (StringSetting)this.addSetting(new StringSetting("loot_container", "Сундук для добычи", "home"));
        this.flight_speedSetting = (SliderSetting)this.addSetting(new SliderSetting("flight_speed", "Скорость полёта", 1, 43, 1, 43, "", 10));
        this.showhudSetting = (BooleanSetting)this.addSetting(new BooleanSetting("showhud", "Информация на экране", true));
        this.show_chestsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("show_chests", "Сундуки с табличками", true));
        Consumer consumer = resolveConsumer37(this);
        this.autoWardenController1 = new AutoWardenController(consumer);
        this.wardenChestScanner = new WardenChestScanner();
        this.containerLocationTracker3 = new ContainerLocationTracker();
        this.wardenChestTimerStore1 = new WardenChestTimerStore();
        this.count735 = Integer.MIN_VALUE;
        this.label335 = "Нет данных";
        this.count736 = -1;
        this.label336 = "";
        StringSetting stringSetting = this.stringSetting9;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier55();
        stringSetting.setVisibility(booleanSupplier);
        StringSetting storage_clan_homeSetting = this.storage_clan_homeSetting;
        BooleanSupplier booleanSupplier2 = resolveBooleanSupplier6();
        storage_clan_homeSetting.setVisibility(booleanSupplier2);
        StringSetting return_homeSetting = this.return_homeSetting;
        BooleanSupplier booleanSupplier3 = resolveBooleanSupplier59();
        return_homeSetting.setVisibility(booleanSupplier3);
        StringSetting equipment_containerSetting = this.equipment_containerSetting;
        BooleanSupplier booleanSupplier4 = resolveBooleanSupplier33();
        equipment_containerSetting.setVisibility(booleanSupplier4);
        StringSetting loot_containerSetting = this.loot_containerSetting;
        BooleanSupplier booleanSupplier5 = resolveBooleanSupplier19();
        loot_containerSetting.setVisibility(booleanSupplier5);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        int i = ((AutoWardenModule)instance).count734 + 1;
        ((AutoWardenModule)instance).count734 = i;
        ((AutoWardenModule)instance).state293 = null;
        ((AutoWardenModule)instance).count736 = -1;
        ((AutoWardenModule)instance).enabled226 = false;
        WardenChestScanner.resetImpl(((AutoWardenModule)instance).wardenChestScanner);
        ContainerLocationTracker.clearImpl(((AutoWardenModule)instance).containerLocationTracker3);
        AutoWardenController autoWardenController = ((AutoWardenModule)instance).autoWardenController1;
        Minecraft minecraft = Minecraft.getInstance();
        AutoWardenController.execStep224(autoWardenController, minecraft);
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void before_tick(Minecraft mc) {
        before_tickImpl(this, mc);
    }

    public void after_tick(Minecraft mc) {
        after_tickImpl(this, mc);
    }

    public Vec3 movement(Minecraft var1_arg, Vec3 var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        if (((AutoWardenModule)instance).isEnabled()
            && ((Minecraft)obj).player != null
            && ((Minecraft)obj).player.isAlive()
            && AnarchyServerContext.isFuntime()) {
            AutoWardenController obj3 = ((AutoWardenModule)instance).autoWardenController1;
            LocalPlayer player = ((Minecraft)obj).player;
            Object flight_speedValue = ((AutoWardenModule)instance).flight_speedSetting.getValue();
            double d = ((Integer)flight_speedValue).intValue() / 10.0;
            return (Vec3)(AutoWardenController.resolveObject378(obj3, player, obj2, d));
        } else {
            return (Vec3)(obj2);
        }
        }

    public void outgoing(Minecraft mc, Packet packet) {
        outgoingImpl(this, mc, packet);
    }

    public boolean incoming(Minecraft mc, Packet packet) {
        return incomingImpl(this, mc, packet);
    }

    public boolean requires_inventory_updates() {
        Object instance = this;
        if (!((AutoWardenModule)instance).isEnabled()) {
            return false;
        } else if (!AnarchyServerContext.isFuntime()) {
            return false;
        } else if (WardenChestLooter.activeImpl(((AutoWardenModule)instance).autoWardenController1.chestLooter)) {
            return true;
        } else {
            return WardenSupplyController.activeImpl(((AutoWardenModule)instance).autoWardenController1.supplyController)
                ? true
                : WardenExitController.runStep14(((AutoWardenModule)instance).autoWardenController1.exitController);
        }
        }

    public boolean hide_loot_screen(ContainerScreen var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (!((AutoWardenModule)instance).isEnabled()) {
            return false;
        }

        if (!AnarchyServerContext.isFuntime()) {
            return false;
        }

        WardenChestLooter chestLooter = ((AutoWardenModule)instance).autoWardenController1.chestLooter;
        AbstractContainerMenu menu = ((ContainerScreen)obj).getMenu();
        int containerId = ((ChestMenu)menu).containerId;
        return WardenChestLooter.runStep297(chestLooter, containerId);
        }

    public void packet_applied(Minecraft var1_arg, Packet var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        if (((AutoWardenModule)instance).isEnabled() && ((Minecraft)obj).player != null && ((Minecraft)obj).level != null && AnarchyServerContext.isFuntime()
            )
         {
            label68: {
                WardenChestLooter.execStep752(((AutoWardenModule)instance).autoWardenController1.chestLooter, obj, obj2);
                WardenSupplyController.execStep405(((AutoWardenModule)instance).autoWardenController1.supplyController, obj, obj2);
                WardenExitController.execStep519(((AutoWardenModule)instance).autoWardenController1.exitController, obj, obj2);
                boolean flag = obj2 instanceof ClientboundSetHealthPacket;
                if (flag) {
                    float health = ((ClientboundSetHealthPacket)obj2).getHealth();
                    int i = health != 0.0F ? (!Float.isNaN(health) && !Float.isNaN(0.0F) ? Float.compare(health, 0.0F) : 1) : 0;
                    if (i <= 0) {
                        break label68;
                    }
                }

                boolean obj3 = obj2 instanceof ClientboundPlayerCombatKillPacket;
                if (obj3) {
                    int obj4 = ((ClientboundPlayerCombatKillPacket)obj2).playerId();
                    int id = ((Minecraft)obj).player.getId();
                    if (obj4 == id) {
                        break label68;
                    }
                }

                boolean obj5 = obj2 instanceof ClientboundCommandSuggestionsPacket;
                if (obj5) {
                    ClientboundCommandSuggestionsPacket obj6 = (ClientboundCommandSuggestionsPacket)obj2;
                    WardenHomeDiscovery.suggestionsImpl(((AutoWardenModule)instance).autoWardenController1.homeDiscovery, obj, obj6);
                    return;
                }

                boolean obj7 = obj2 instanceof ClientboundPlayerAbilitiesPacket;
                if (obj7) {
                    ClientboundPlayerAbilitiesPacket obj8 = (ClientboundPlayerAbilitiesPacket)obj2;
                    AutoWardenController autoWardenController = ((AutoWardenModule)instance).autoWardenController1;
                    boolean fly = obj8.canFly();
                    autoWardenController.enabled293 = fly;
                    return;
                }

                boolean obj9 = obj2 instanceof ClientboundRespawnPacket;
                if (obj9) {
                    WardenChestScanner.resetImpl(((AutoWardenModule)instance).wardenChestScanner);
                    ContainerLocationTracker.clearImpl(((AutoWardenModule)instance).containerLocationTracker3);
                    AutoWardenController.execStep468(((AutoWardenModule)instance).autoWardenController1, obj);
                    return;
                }

                boolean obj10 = obj2 instanceof ClientboundSetEntityDataPacket;
                if (obj10) {
                    WardenChestScanner.invalidateImpl(((AutoWardenModule)instance).wardenChestScanner);
                    return;
                }

                boolean obj11 = obj2 instanceof ClientboundPlayerPositionPacket;
                if (obj11
                    && ((Minecraft)obj).player.isAlive()
                    && !WardenHomeDiscovery.runStep10(((AutoWardenModule)instance).autoWardenController1.homeDiscovery, obj)) {
                    AutoWardenController obj12 = ((AutoWardenModule)instance).autoWardenController1;
                    Vec3 vec = ((Minecraft)obj).player.position();
                    int i2 = AnarchyServerContext.anarchy();
                    AutoWardenController.runStep275(obj12, vec, i2);
                    return;
                }

                return;
            }

            AutoWardenController.diedImpl(((AutoWardenModule)instance).autoWardenController1, obj);
        }
        }

    public void block_changed(BlockPos pos, BlockState state) {
        block_changedImpl(this, pos, state);
    }

    public void submit(LevelRenderContext levelRenderContext) {
        submitImpl(this, levelRenderContext);
    }

    public void frame(Minecraft mc) {
        frameImpl(this, mc);
    }

    public static void onChat(String str) {
        onChatImpl(str);
    }

    @Override
    public void beforeParkedTick(Minecraft var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        frameImpl(instance, obj);
        before_tickImpl(instance, obj);
        }

    @Override
    public void afterParkedTick(Minecraft var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        after_tickImpl(instance, obj);
        }

    @Override
    public void parkedChat(Minecraft var1_arg, String var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        execStep127(instance, obj2);
        }

    @Override
    public void parkedPacket(Minecraft var1_arg, Packet var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        incomingImpl(instance, obj, obj2);
        }

    @Override
    public boolean opensContainer() {
        Object instance = this;
        if (!((AutoWardenModule)instance).isEnabled()) {
            return false;
        } else if (!AnarchyServerContext.isFuntime()) {
            return false;
        } else {
            return WardenChestLooter.activeImpl(((AutoWardenModule)instance).autoWardenController1.chestLooter)
                ? true
                : WardenSupplyController.runStep85(((AutoWardenModule)instance).autoWardenController1.supplyController);
        }
        }

    private void stop(String str) {
        stopImpl(this, str);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        extractRenderStateImpl(this, graphics, deltaTracker);
    }

    private void lmb_execute_if_enabled_0(int i, LocalPlayer var2_arg, ClientLevel var3_arg, Minecraft var4_arg, ClientPacketListener var5_arg, Runnable var6_arg) {
        Object obj = this;
        Object obj2 = var2_arg;
        Object obj3 = var3_arg;
        Object obj4 = var4_arg;
        Object obj5 = var5_arg;
        Object obj6 = var6_arg;
        int i2 = ((AutoWardenModule)obj).count734;
        if (i == i2
            && ((AutoWardenModule)obj).isEnabled()
            && obj2 != null
            && obj3 != null
            && ((Minecraft)obj4).player == obj2
            && ((Minecraft)obj4).level == obj3
            && ((Minecraft)obj4).getConnection() == obj5
            && AnarchyServerContext.isFuntime()) {
            ((Runnable)obj6).run();
        }
        }

    private void lmb_incoming_0(Minecraft var1_arg, ClientboundContainerSetSlotPacket var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        execStep25(obj, obj2, obj3);
        }

    private void lmb_outgoing_0(ServerboundChatCommandPacket var1_arg, Minecraft var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        WardenWorldState worldState = ((AutoWardenModule)obj).autoWardenController1.worldState;
        String str = ((ServerboundChatCommandPacket)obj2).command();
        Vec3 vec = ((Minecraft)obj3).player.position();
        int i = AnarchyServerContext.anarchy();
        WardenWorldState.observe_commandImpl(worldState, str, vec, i);
        }

    private static boolean lmb_new_4() {
        return true;
        }

    private static boolean lmb_new_3() {
        return true;
        }

    private static boolean lmb_new_2() {
        return true;
        }

    private static boolean lmb_new_1() {
        return true;
        }

    private static boolean lmb_new_0() {
        return true;
        }

    private static Consumer<String> resolveConsumer37(AutoWardenModule autoWardenModule) {
        return makeReturn105(autoWardenModule);
    }

    private static BooleanSupplier resolveBooleanSupplier55() {
        return ((BooleanSupplier)(() -> AutoWardenModule.readValue345()));
    }

    private static BooleanSupplier resolveBooleanSupplier6() {
        return ((BooleanSupplier)(() -> AutoWardenModule.readValue346()));
    }

    private static BooleanSupplier resolveBooleanSupplier59() {
        return ((BooleanSupplier)(() -> AutoWardenModule.readValue347()));
    }

    private static BooleanSupplier resolveBooleanSupplier33() {
        return ((BooleanSupplier)(() -> AutoWardenModule.readValue348()));
    }

    private static BooleanSupplier resolveBooleanSupplier19() {
        return ((BooleanSupplier)(() -> AutoWardenModule.readValue349()));
    }

    private static Runnable resolveRunnable176(AutoWardenModule autoWardenModule, ServerboundChatCommandPacket serverboundChatCommandPacket, Minecraft mc) {
        return makeReturn106(autoWardenModule, serverboundChatCommandPacket, mc);
    }

    private static Runnable resolveRunnable67(AutoWardenModule autoWardenModule, Minecraft mc, ClientboundContainerSetSlotPacket clientboundContainerSetSlotPacket) {
        return makeReturn107(autoWardenModule, mc, clientboundContainerSetSlotPacket);
    }

    private static IntPredicate resolveIntPredicate6() {
        return ((IntPredicate)((_p0) -> Character.isWhitespace(_p0)));
    }

    private static IntPredicate resolveIntPredicate5() {
        return ((IntPredicate)((_p0) -> Character.isWhitespace(_p0)));
    }

    private static Runnable resolveRunnable39(AutoWardenModule autoWardenModule, int i, LocalPlayer player, ClientLevel level, Minecraft mc, ClientPacketListener clientPacketListener, Runnable task) {
        return makeReturn108(autoWardenModule, i, player, level, mc, clientPacketListener, task);
    }

    public static void after_tickImpl(Object obj, Object obj2) {
        if (((AutoWardenModule)obj).isEnabled()
            && ((Minecraft)obj2).player != null
            && ((Minecraft)obj2).level != null
            && ((Minecraft)obj2).player.isAlive()
            && AnarchyServerContext.isFuntime()) {
            WardenAnarchySwitcher.tickImpl(((AutoWardenModule)obj).autoWardenController1.anarchySwitcher, obj2);
            AutoWardenController.execStep421(((AutoWardenModule)obj).autoWardenController1, obj2);
        }
    }

    public static void before_tickImpl(Object instance, Object obj) {
        if (((AutoWardenModule)instance).isEnabled() && ((Minecraft)obj).player != null && ((Minecraft)obj).level != null && AnarchyServerContext.isFuntime()
            )
         {
            WardenAnarchySwitcher.execStep494(((AutoWardenModule)instance).autoWardenController1.anarchySwitcher, obj);
            WardenChestTimerStore wardenChestTimerStore = ((AutoWardenModule)instance).wardenChestTimerStore1;
            WardenWorldState worldState = ((AutoWardenModule)instance).autoWardenController1.worldState;
            WardenChestTimerStore.loadImpl(wardenChestTimerStore, obj, worldState);
            Object obj2 = resolveObject353(instance);
            if (obj2 != null) {
                WardenAnarchySwitcher anarchySwitcher = ((AutoWardenModule)instance).autoWardenController1.anarchySwitcher;
                Object anarchiesResult = WardenRouteConfig.anarchiesImpl(obj2);
                WardenAnarchySwitcher.setAllowedAnarchiesImpl(anarchySwitcher, anarchiesResult);
                int i = AnarchyServerContext.anarchy();
                long l = System.currentTimeMillis();
                ClientLevel level = ((Minecraft)obj).level;
                Object obj3 = ((AutoWardenModule)instance).state293;
                if (level != obj3) {
                    ClientLevel level2 = ((Minecraft)obj).level;
                    ((AutoWardenModule)instance).state293 = level2;
                    ((AutoWardenModule)instance).stamp193 = l;
                }

                boolean obj5;
                label38: {
                    int anarchyResult = WardenRouteConfig.anarchyImpl(obj2);
                    if (i != anarchyResult) {
                        long obj4 = ((AutoWardenModule)instance).stamp193;
                        if (Long.compare(l - obj4, 250L) < 0) {
                            obj5 = false;
                            break label38;
                        }
                    }

                    obj5 = true;
                }

                ((AutoWardenModule)instance).enabled226 = obj5;
                if (!((AutoWardenModule)instance).enabled226) {
                    AutoWardenController.execStep683(((AutoWardenModule)instance).autoWardenController1, "Жду данные нового мира");
                } else {
                    WardenChestScanner obj6 = ((AutoWardenModule)instance).wardenChestScanner;
                    WardenWorldState worldState2 = ((AutoWardenModule)instance).autoWardenController1.worldState;
                    WardenChestScanner.scanImpl(obj6, obj, worldState2, i);
                    WardenWorldState.execStep608(((AutoWardenModule)instance).autoWardenController1.worldState);
                    int anarchyResult2 = WardenRouteConfig.anarchyImpl(obj2);
                    ((AutoWardenModule)instance).count736 = anarchyResult2;
                    int i2 = ((AutoWardenModule)instance).count736;
                    execStep618(instance, i2);
                    AutoWardenController autoWardenController = ((AutoWardenModule)instance).autoWardenController1;
                    Object flight_speedValue = ((AutoWardenModule)instance).flight_speedSetting.getValue();
                    double d = ((Integer)flight_speedValue).intValue() / 10.0;
                    AutoWardenController.execStep643(autoWardenController, obj, obj2, d);
                    if (((AutoWardenModule)instance).isEnabled()) {
                        String obj7 = ((String)AutoWardenController.statusImpl(((AutoWardenModule)instance).autoWardenController1)).replaceAll("[0-9]+", "#");
                        String str = ((AutoWardenModule)instance).label336;
                        if (!obj7.equals(str)) {
                            ((AutoWardenModule)instance).label336 = obj7;
                            Vec3 vec = ((Minecraft)obj).player.position();
                            Object obj8 = state290;
                            Object[] args = new Object[5];
                            Object statusResult = AutoWardenController.statusImpl(((AutoWardenModule)instance).autoWardenController1);
                            args[0] = statusResult;
                            Integer i3 = i;
                            args[1] = i3;
                            Double d2 = Math.round(vec.x * 10.0) / 10.0;
                            args[2] = d2;
                            Double d3 = Math.round(vec.y * 10.0) / 10.0;
                            args[3] = d3;
                            Double d4 = Math.round(vec.z * 10.0) / 10.0;
                            args[4] = d4;
                            ((Logger)obj8).info("Статус: {} (анархия {}, позиция {} {} {})", args);
                        }

                        AutoWardenController.execStep457(((AutoWardenModule)instance).autoWardenController1, obj);
                        Object show_chestsValue = ((AutoWardenModule)instance).show_chestsSetting.getValue();
                        if ((Boolean)show_chestsValue) {
                            ContainerLocationTracker.updateImpl(((AutoWardenModule)instance).containerLocationTracker3, obj);
                        }
                    }
                }
            }
        }
    }

    public static void block_changedImpl(Object instance, Object obj, Object obj2) {
        if (((AutoWardenModule)instance).isEnabled() && ((AutoWardenModule)instance).enabled226 && AnarchyServerContext.isFuntime()) {
            WardenWorldState worldState = ((AutoWardenModule)instance).autoWardenController1.worldState;
            int i = AnarchyServerContext.anarchy();
            WardenWorldState.observe_blockImpl(worldState, i, obj, obj2, false);
        }
    }

    public static void extractRenderStateImpl(Object instance, Object obj, Object obj2) {
        Minecraft minecraft = Minecraft.getInstance();
        if (((AutoWardenModule)instance).isEnabled()
            && minecraft.player != null
            && minecraft.level != null
            && !minecraft.gui.hud.isHidden()
            && AnarchyServerContext.isFuntime()) {
            Object showhudValue = ((AutoWardenModule)instance).showhudSetting.getValue();
            if ((Boolean)showhudValue) {
                FontRenderer.Face obj3 = WidgetDrawing.face24;
                int i = WidgetDrawing.accent();
                WidgetDrawing.text((GuiGraphicsExtractor)obj, obj3, "AutoWarden", 6.0F, 10.0F, 10.0F, i);
                FontRenderer.Face face = WidgetDrawing.face23;
                Object statusResult = AutoWardenController.statusImpl(((AutoWardenModule)instance).autoWardenController1);
                int i2 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face, (String)statusResult, 6.0F, 22.0F, 10.0F, i2);
                FontRenderer.Face face2 = WidgetDrawing.face23;
                int i3 = ((AutoWardenModule)instance).autoWardenController1.worldState.count940;
                String str = ("Залутал сундуков: " + i3);
                int i4 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face2, str, 6.0F, 34.0F, 10.0F, i4);
                int i5 = ((AutoWardenModule)instance).count736;
                FontRenderer.Face face3 = WidgetDrawing.face23;
                int i6 = ((List)WardenWorldState.homesImpl(((AutoWardenModule)instance).autoWardenController1.worldState, i5)).size();
                int timer_countResult = WardenWorldState.timer_countImpl(((AutoWardenModule)instance).autoWardenController1.worldState, i5);
                String str2 = ("Точки: " + i6 + " · Таймеры: " + timer_countResult);
                int i7 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face3, str2, 6.0F, 46.0F, 10.0F, i7);
                FontRenderer.Face face4 = WidgetDrawing.face23;
                int visitedCountResult = WardenRouteSelector.visitedCountImpl(((AutoWardenModule)instance).autoWardenController1.routeSelector, i5);
                int i8 = WardenChestRoutes.ROUTES.size();
                String str3 = ("Проверено точек: " + visitedCountResult + "/" + i8);
                int i9 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face4, str3, 6.0F, 58.0F, 10.0F, i9);
                FontRenderer.Face face5 = WidgetDrawing.face23;
                String str4 = ((AutoWardenModule)instance).label335;
                String str5 = ("До ближайшего сундука: " + str4);
                int i10 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face5, str5, 6.0F, 70.0F, 10.0F, i10);
            }
        }
    }

    public static void frameImpl(Object instance, Object obj) {
        if (((AutoWardenModule)instance).isEnabled()
            && ((Minecraft)obj).player != null
            && ((Minecraft)obj).level != null
            && ((Minecraft)obj).player.isAlive()
            && AnarchyServerContext.isFuntime()) {
            AutoWardenController.execStep46(((AutoWardenModule)instance).autoWardenController1, obj);
        }
    }

    public static boolean incomingImpl(Object obj, Object obj2, Object obj3) {
        if (((AutoWardenModule)obj).isEnabled() && ((Minecraft)obj2).player != null && ((Minecraft)obj2).level != null && AnarchyServerContext.isFuntime()) {
            boolean obj4 = obj3 instanceof ClientboundOpenScreenPacket;
            if (!obj4) {
                boolean obj5 = obj3 instanceof ClientboundContainerSetSlotPacket;
                if (obj5) {
                    ClientboundContainerSetSlotPacket obj6 = (ClientboundContainerSetSlotPacket)obj3;
                    Runnable task = resolveRunnable67((AutoWardenModule)obj, (Minecraft)obj2, obj6);
                    execStep324(obj, obj2, task);
                }

                return false;
            } else {
                return !KTLeaveModule.check261()
                    && !WardenChestLooter.activeImpl(((AutoWardenModule)obj).autoWardenController1.chestLooter)
                    && !WardenSupplyController.runStep85(((AutoWardenModule)obj).autoWardenController1.supplyController);
            }
        } else {
            return false;
        }
    }

    public static void onChatImpl(Object obj) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AutoWardenModule> clazz = AutoWardenModule.class;
        AutoWardenModule autoWardenModule = (AutoWardenModule)instance.getByClass(clazz);
        if (autoWardenModule != null) {
            execStep127(autoWardenModule, obj);
        }
    }

    public static void onDisableImpl(Object instance) {
        int obj = ((AutoWardenModule)instance).count734 + 1;
        ((AutoWardenModule)instance).count734 = obj;
        ((AutoWardenModule)instance).autoWardenController1.worldState.chestsByAnarchy.clear();
        WardenChestState.reset29();
        WardenChestTimerStore wardenChestTimerStore = ((AutoWardenModule)instance).wardenChestTimerStore1;
        WardenWorldState worldState = ((AutoWardenModule)instance).autoWardenController1.worldState;
        WardenChestTimerStore.saveImpl(wardenChestTimerStore, worldState);
        int minValue = Integer.MIN_VALUE;
        ((AutoWardenModule)instance).count735 = minValue;
        ((AutoWardenModule)instance).label335 = "Нет данных";
        AutoWardenController.execStep89(((AutoWardenModule)instance).autoWardenController1);
        WardenChestScanner.resetImpl(((AutoWardenModule)instance).wardenChestScanner);
        ContainerLocationTracker.clearImpl(((AutoWardenModule)instance).containerLocationTracker3);
    }

    public static void outgoingImpl(Object instance, Object obj, Object obj2) {
        if (((AutoWardenModule)instance).isEnabled() && ((Minecraft)obj).player != null && AnarchyServerContext.isFuntime()) {
            boolean obj3 = obj2 instanceof ServerboundChatCommandPacket;
            if (obj3) {
                ServerboundChatCommandPacket obj4 = (ServerboundChatCommandPacket)obj2;
                Runnable task = resolveRunnable176((AutoWardenModule)instance, obj4, (Minecraft)obj);
                execStep324(instance, obj, task);
            }
        }
    }

    public static void stopImpl(Object instance, Object obj) {
        Minecraft minecraft = Minecraft.getInstance();
        Object obj2 = state290;
        Object statusResult = AutoWardenController.statusImpl(((AutoWardenModule)instance).autoWardenController1);
        ((Logger)obj2).info("Остановлен: {} (статус: {})", obj, statusResult);
        if (minecraft.player != null) {
            LocalPlayer player = minecraft.player;
            MutableComponent component = Component.literal(("AutoWarden: " + obj));
            player.sendOverlayMessage(component);
        }

        ((AutoWardenModule)instance).setEnabled(false);
    }

    public static void submitImpl(Object instance, Object obj) {
        Minecraft minecraft = Minecraft.getInstance();
        if (((AutoWardenModule)instance).isEnabled()) {
            Object show_chestsValue = ((AutoWardenModule)instance).show_chestsSetting.getValue();
            if ((Boolean)show_chestsValue && minecraft.level != null && AnarchyServerContext.isFuntime()) {
                ContainerLocationTracker.renderImpl(((AutoWardenModule)instance).containerLocationTracker3, obj);
                return;
            }
        }
    }

    public static void execStep25(Object obj, Object obj2, Object obj3) {
        if (((Minecraft)obj2).player != null) {
            ItemStack obj5;
            label14: {
                int slot = ((ClientboundContainerSetSlotPacket)obj3).getSlot();
                if (slot >= 0) {
                    int obj4 = ((Minecraft)obj2).player.containerMenu.slots.size();
                    if (slot < obj4) {
                        obj5 = ((Minecraft)obj2).player.containerMenu.getSlot(slot).getItem();
                        break label14;
                    }
                }

                obj5 = ItemStack.EMPTY;
            }

            WardenModifierTimers modifierTimers = ((AutoWardenModule)obj).autoWardenController1.modifierTimers;
            ItemStack item = ((ClientboundContainerSetSlotPacket)obj3).getItem();
            WardenModifierTimers.observe_slotImpl(modifierTimers, obj5, item);
        }
    }

    public static void execStep127(Object obj, Object obj2) {
        if (((AutoWardenModule)obj).isEnabled() && AnarchyServerContext.isFuntime()) {
            WardenWorldState worldState = ((AutoWardenModule)obj).autoWardenController1.worldState;
            int i = AnarchyServerContext.anarchy();
            WardenWorldState.observe_home_messageImpl(worldState, obj2, i);
            WardenModifierTimers.observeChatImpl(((AutoWardenModule)obj).autoWardenController1.modifierTimers, obj2);
            int i2 = WardenAnarchySwitcher.runStep186(((AutoWardenModule)obj).autoWardenController1.anarchySwitcher, obj2);
            if (i2 != 0) {
                String obj3 = ("Сервер отклонил переход на анархию " + i2 + ". Проверь её номер");
                stopImpl(obj, obj3);
            } else {
                AutoWardenController.execStep450(((AutoWardenModule)obj).autoWardenController1, obj2);
            }
        }
    }

    public static void execStep324(Object obj, Object obj2, Object obj3) {
        if (BackgroundClientManager.check6()) {
            if (((AutoWardenModule)obj).isEnabled() && ((Minecraft)obj2).player != null && ((Minecraft)obj2).level != null && AnarchyServerContext.isFuntime()
                )
             {
                ((Runnable)obj3).run();
            }
        } else {
            int obj4 = ((AutoWardenModule)obj).count734;
            ClientPacketListener connection = ((Minecraft)obj2).getConnection();
            LocalPlayer player = ((Minecraft)obj2).player;
            ClientLevel level = ((Minecraft)obj2).level;
            Runnable task = resolveRunnable39((AutoWardenModule)obj, obj4, player, level, (Minecraft)obj2, connection, (Runnable)obj3);
            ((Minecraft)obj2).execute(task);
        }
    }

    public static Object resolveObject353(Object obj) {
        Object obj2 = resolveObject534(obj);
        Object obj3;
        if (obj2 == null) {
            obj3 = null;
        } else {
            AutoWardenController obj4 = ((AutoWardenModule)obj).autoWardenController1;
            Object anarchiesResult = WardenRouteConfig.anarchiesImpl(obj2);
            int i = AutoWardenController.runStep92(obj4, anarchiesResult);
            obj3 = WardenRouteConfig.with_anarchyImpl(obj2, i);
        }

        return obj3;
    }

    public static void execStep618(Object obj, int i) {
        double next_opening_secondsResult = WardenWorldState.next_opening_secondsImpl(((AutoWardenModule)obj).autoWardenController1.worldState, i);
        boolean naN = Double.isNaN(next_opening_secondsResult);
        int i2;
        if (naN) {
            i2 = -1;
        } else {
            i2 = (int)Math.ceil(next_opening_secondsResult);
        }

        int obj2 = ((AutoWardenModule)obj).count735;
        if (i2 != obj2) {
            ((AutoWardenModule)obj).count735 = i2;
            String str;
            if (i2 < 0) {
                str = "Нет данных";
            } else if (i2 == 0) {
                str = "Готов";
            } else {
                int obj3 = i2 / 60;
                int i3 = i2 % 60;
                String str2;
                if (i3 < 10) {
                    str2 = "0";
                } else {
                    str2 = "";
                }

                int obj4 = i2 % 60;
                str = (obj3 + ":" + str2 + obj4);
            }

            ((AutoWardenModule)obj).label335 = str;
        }
    }

    public static Object resolveObject534(Object obj) {
        Object obj2 = obj;
        Object obj3 = ((AutoWardenModule)obj).stringSetting9.getValue();
        String str = ((String)obj3).strip();
        Object storage_clan_homeValue = ((AutoWardenModule)obj).storage_clan_homeSetting.getValue();
        String str2 = ((String)storage_clan_homeValue).strip();
        Object return_homeValue = ((AutoWardenModule)obj).return_homeSetting.getValue();
        String str3 = ((String)return_homeValue).strip();
        Object loot_containerValue = ((AutoWardenModule)obj).loot_containerSetting.getValue();
        String str4 = ((String)loot_containerValue).strip();
        Locale root = Locale.ROOT;
        String str5 = str4.toLowerCase(root);
        Object equipment_containerValue = ((AutoWardenModule)obj).equipment_containerSetting.getValue();
        String str6 = ((String)equipment_containerValue).strip();
        Locale root2 = Locale.ROOT;
        String str7 = str6.toLowerCase(root2);
        if (((AutoWardenModule)obj).state291 != null) {
            Object obj4 = ((AutoWardenModule)obj).state292;
            if (str.equals(obj4)) {
                Object storage_clan_homeResult = WardenRouteConfig.storage_clan_homeImpl(((AutoWardenModule)obj).state291);
                if (str2.equals(storage_clan_homeResult)) {
                    Object warden_homeResult = WardenRouteConfig.warden_homeImpl(((AutoWardenModule)obj).state291);
                    if (str3.equals(warden_homeResult)) {
                        Object loot_containerResult = WardenRouteConfig.loot_containerImpl(((AutoWardenModule)obj).state291);
                        if (str5.equals(loot_containerResult)) {
                            Object supply_containerResult = WardenRouteConfig.supply_containerImpl(((AutoWardenModule)obj).state291);
                            if (str7.equals(supply_containerResult)) {
                                return ((AutoWardenModule)obj).state291;
                            }
                        }
                    }
                }
            }
        }

        try {
            ArrayList obj5 = new ArrayList();
            String[] strings = str.split("[\\s,;]+");
            int length = Array.getLength(strings);

            for (int i = 0; i < length; i++) {
                Object obj6 = strings[i];
                if (!((String)obj6).isEmpty()) {
                    int obj7 = Integer.parseInt((String)obj6);
                    List anarchies = WardenAnarchyPresets.ANARCHIES;
                    Integer i2 = obj7;
                    if (!anarchies.contains(i2)) {
                        String obj8 = ("Анархия " + obj7 + " отсутствует в списке AutoWarden");
                        stopImpl(obj2, obj8);
                        return null;
                    }

                    Integer obj9 = obj7;
                    if (!obj5.contains(obj9)) {
                        Integer obj10 = obj7;
                        obj5.add(obj10);
                    }
                }
            }

            if (obj5.isEmpty()) {
                stopImpl(obj2, "Укажи номер анархии");
                return null;
            }

            Object first = obj5.getFirst();
            int i3 = (Integer)first;
            if (!str2.isEmpty()) {
                IntStream obj11 = str2.chars();
                IntPredicate intPredicate = resolveIntPredicate6();
                if (!obj11.anyMatch(intPredicate) && !str2.contains("/")) {
                    if (!str3.isEmpty()) {
                        IntStream obj12 = str3.chars();
                        IntPredicate intPredicate2 = resolveIntPredicate5();
                        if (!obj12.anyMatch(intPredicate2) && !str3.contains("/")) {
                            if (!str5.isEmpty() && !str7.isEmpty() && !str5.equals(str7)) {
                                List obj13 = List.copyOf(obj5);
                                WardenRouteConfig wardenRouteConfig = new WardenRouteConfig(obj13, i3, i3, i3, str2, str3, str7, str5);
                                ((AutoWardenModule)obj2).state291 = wardenRouteConfig;
                                ((AutoWardenModule)obj2).state292 = str;
                                return ((AutoWardenModule)obj2).state291;
                            }

                            stopImpl(obj2, "Укажи подписи для сундука снабжения и сундука добычи");
                            return null;
                        }
                    }

                    stopImpl(obj2, "Укажи имя дома без /home и пробелов");
                    return null;
                }
            }

            stopImpl(obj2, "Укажи имя клан хома без /clan home и пробелов");
            return null;
        } catch (NumberFormatException failure) {
            stopImpl(obj, "Укажи номер анархии");
            return null;
        }

    }

    public static Consumer<String> makeReturn105(AutoWardenModule autoWardenModule) {
        return (_p0) -> { AutoWardenModule.writeValue218(autoWardenModule, (String)_p0); };
    }

    public static Runnable makeReturn106(AutoWardenModule autoWardenModule, ServerboundChatCommandPacket serverboundChatCommandPacket, Minecraft mc) {
        return () -> { AutoWardenModule.writeValue219(autoWardenModule, serverboundChatCommandPacket, mc); };
    }

    public static Runnable makeReturn107(AutoWardenModule autoWardenModule, Minecraft mc, ClientboundContainerSetSlotPacket clientboundContainerSetSlotPacket) {
        return () -> { AutoWardenModule.writeValue220(autoWardenModule, mc, clientboundContainerSetSlotPacket); };
    }

    public static Runnable makeReturn108(
        AutoWardenModule autoWardenModule, int i, LocalPlayer player, ClientLevel level, Minecraft mc, ClientPacketListener clientPacketListener, Runnable task
    ) {
        return () -> { AutoWardenModule.writeValue221(autoWardenModule, i, player, level, mc, clientPacketListener, task); };
    }

    public static void writeValue218(AutoWardenModule autoWardenModule, String str) {
        autoWardenModule.stop(str);
    }

    public static boolean readValue345() {
        return lmb_new_0();
    }

    public static boolean readValue346() {
        return lmb_new_1();
    }

    public static boolean readValue347() {
        return lmb_new_2();
    }

    public static boolean readValue348() {
        return lmb_new_3();
    }

    public static boolean readValue349() {
        return lmb_new_4();
    }

    public static void writeValue219(AutoWardenModule autoWardenModule, ServerboundChatCommandPacket serverboundChatCommandPacket, Minecraft mc) {
        autoWardenModule.lmb_outgoing_0(serverboundChatCommandPacket, mc);
    }

    public static void writeValue220(AutoWardenModule autoWardenModule, Minecraft mc, ClientboundContainerSetSlotPacket clientboundContainerSetSlotPacket) {
        autoWardenModule.lmb_incoming_0(mc, clientboundContainerSetSlotPacket);
    }

    public static void writeValue221(
        AutoWardenModule autoWardenModule, int i, LocalPlayer player, ClientLevel level, Minecraft mc, ClientPacketListener clientPacketListener, Runnable task
    ) {
        autoWardenModule.lmb_execute_if_enabled_0(i, player, level, mc, clientPacketListener, task);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/auto-warden");
        state290 = logger;
    }

}
