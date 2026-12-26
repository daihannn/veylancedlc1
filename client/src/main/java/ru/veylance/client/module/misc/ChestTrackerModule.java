package ru.veylance.client.module.misc;
import ru.veylance.client.module.ActionSetting;
import ru.veylance.client.config.AtomicProperties;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.util.ChestItemAccumulator;
import ru.veylance.client.util.ChestScanController;
import ru.veylance.client.gui.ChestTrackerScreen;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Position;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class ChestTrackerModule extends ClientModule {
    private static final Object state302;
    private static final long stamp198 = 2500L;
    private static final int count749 = 512;
    private static final int[][] countArray33;
    private final KeyBindSetting menuBindSetting;
    private final KeyBindSetting scanBindSetting;
    private final BooleanSetting throughWallsSetting;
    private final SliderSetting fillOpacitySetting;
    private final SliderSetting scanRadiusSetting;
    private final SliderSetting scanDelaySetting;
    private final ActionSetting openTrackerSetting;
    private final ActionSetting clearChestsSetting;
    private final Path path12;
    private final Map table77;
    private final ChestScanController chestScanController1;
    private boolean enabled227;
    private boolean enabled228;
    private long stamp199;
    private Object state303;
    private Object state304;
    private Object state305;
    private long stamp200;
    private int count750;
    private int count751;
    private int count752;
    private Object state306;
    private Object state307;
    private Object state308;
    private Object state309;

    public ChestTrackerModule() {
        super("chesttracker", "ChestTracker", ModuleCategory.MISC, "hud-box", 0.0F, false);
        this.menuBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("guiBind", "Menu bind"));
        this.scanBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("scanBind", "Scan bind"));
        this.throughWallsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("throughwalls", "Through walls", true));
        this.fillOpacitySetting = (SliderSetting)this.addSetting(new SliderSetting("opacity", "Fill opacity", 10, 100, 5, 45, "%"));
        this.scanRadiusSetting = (SliderSetting)this.addSetting(new SliderSetting("scanRadius", "Scan radius", 4, 32, 1, 20, "blocks"));
        this.scanDelaySetting = (SliderSetting)this.addSetting(new SliderSetting("scanDelay", "Scan delay", 0, 500, 10, 50, "ms"));
        Runnable task = resolveRunnable221(this);
        this.openTrackerSetting = (ActionSetting)this.addSetting(new ActionSetting("openGui", "Open tracker", "Open", "box", task));
        Runnable task2 = resolveRunnable138(this);
        this.clearChestsSetting = (ActionSetting)this.addSetting(new ActionSetting("clear", "Clear chests", "Reset", "trash", task2));
        String[] strings = new String[0];
        this.path12 = ClientPaths.resolvePath("veylance-chest-tracker.properties", strings);
        this.table77 = new LinkedHashMap();
        this.chestScanController1 = new ChestScanController(this);
        this.stamp199 = 1L;
        this.count750 = -1;
        this.count751 = -1;
        this.count752 = -1;
    }

    public static ChestTrackerModule active() {
        return (ChestTrackerModule)activeImpl();
    }

    public KeyBindSetting resolveKeyBindSetting3() {
        return (KeyBindSetting)resolveObject208(this);
    }

    public ChestTrackerModule.ItemKey resolveItemKey() {
        return (ChestTrackerModule.ItemKey)resolveObject422(this);
    }

    public long computeKey8() {
        return runStep69(this);
    }

    public void process183(ChestTrackerModule.ItemKey itemKey) {
        execStep130(this, itemKey);
    }

    public void process180() {
        execStep204(this);
    }

    public boolean check124(ItemStack stack) {
        return runStep251(this, stack);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        execStep233(instance);
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    private void openScreenFromMenu() {
        Object instance = this;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.level != null) {
            execStep233(instance);
            Runnable task = resolveRunnable98((ChestTrackerModule)instance, minecraft);
            minecraft.execute(task);
        }
        }

    public void process182() {
        Object obj = this;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.player != null && minecraft.level != null) {
            if (!((ChestTrackerModule)obj).isEnabled()) {
                ((ChestTrackerModule)obj).setEnabled(true);
            }

            execStep174(obj, minecraft);
        }
        }

    public void update88(Minecraft var1_arg, int i, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (!UnhookModule.check149() && i2 == 1 && KeybindNames.isValidBind(i)) {
            if (((ChestTrackerModule)obj).scanBindSetting.getKeyCode() >= 0) {
                int keyCode = ((ChestTrackerModule)obj).scanBindSetting.getKeyCode();
                if (i == keyCode) {
                    execStep282(obj, obj2);
                    return;
                }
            }

            boolean obj3;
            label66: {
                if (((ChestTrackerModule)obj).menuBindSetting.getKeyCode() >= 0) {
                    int keyCode2 = ((ChestTrackerModule)obj).menuBindSetting.getKeyCode();
                    if (i == keyCode2) {
                        obj3 = true;
                        break label66;
                    }
                }

                obj3 = false;
            }

            boolean obj4;
            label61: {
                if (((ChestTrackerModule)obj).getKeyBind() >= 0) {
                    int keyBind = ((ChestTrackerModule)obj).getKeyBind();
                    if (i == keyBind) {
                        obj4 = true;
                        break label61;
                    }
                }

                obj4 = false;
            }

            if (obj3 || obj4) {
                if (((Minecraft)obj2).player != null && ((Minecraft)obj2).level != null && !((Minecraft)obj2).isPaused() && ((Minecraft)obj2).isWindowActive()) {
                    Screen obj5 = ((Minecraft)obj2).gui.screen();
                    boolean flag = obj5 instanceof ChestTrackerScreen;
                    if (flag) {
                        ChestTrackerScreen obj6 = (ChestTrackerScreen)obj5;
                        if (ChestTrackerScreen.runStep315(obj6)) {
                            obj6.onClose();
                        }
                    } else {
                        if (obj3 && ((Minecraft)obj2).gui.screen() == null && ((Minecraft)obj2).gui.overlay() == null) {
                            if (!((ChestTrackerModule)obj).isEnabled()) {
                                ((ChestTrackerModule)obj).setEnabled(true);
                            }

                            execStep174(obj, obj2);
                        }
                    }
                }
            }
        }
        }

    public boolean scanCaptured(int i) {
        return scanCapturedImpl(this, i);
    }

    public boolean scanSynced(int i) {
        return scanSyncedImpl(this, i);
    }

    public BlockPos scanCapturedPrimary() {
        return (BlockPos)scanCapturedPrimaryImpl(this);
    }

    public int scanDelayMs() {
        return scanDelayMsImpl(this);
    }

    public void onScanEnded() {
        onScanEndedImpl(this);
    }

    public void update89(Minecraft mc, LocalPlayer player, BlockHitResult blockHitResult) {
        execStep148(this, mc, player, blockHitResult);
    }

    public void process181(int i) {
        Object obj = this;
        if (((ChestTrackerModule)obj).isEnabled() && !ModuleSuspension.isSuspended() && i > 0) {
            ((ChestTrackerModule)obj).count751 = i;
        }
        }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public static boolean isTrackableMenu(AbstractContainerMenu abstractContainerMenu) {
        return isTrackableMenuImpl(abstractContainerMenu);
    }

    public int computeIndex95(Minecraft mc) {
        return runStep317(this, mc);
    }

    public int computeIndex94(Minecraft mc, ChestTrackerModule.ItemKey itemKey) {
        return runStep238(this, mc, itemKey);
    }

    public List aggregatedItems(Minecraft mc, String str) {
        return (List)aggregatedItemsImpl(this, mc, str);
    }

    public void update87(Minecraft mc) {
        execStep27(this, mc);
    }

    private void process179() {
        Object obj = this;
        Minecraft minecraft = Minecraft.getInstance();
        execStep27(obj, minecraft);
        NotificationsHudWidget.push("ChestTracker: база сундуков очищена", "box");
        }

    public static void render161(Screen var0_arg, GuiGraphicsExtractor var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = obj2;
        Object activeResult = activeImpl();
        if (activeResult != null && ((ChestTrackerModule)activeResult).state309 != null) {
            boolean obj4 = obj instanceof AbstractContainerScreen;
            if (obj4) {
                AbstractContainerMenu menu = ((AbstractContainerScreen)obj).getMenu();
                if (!isTrackableMenuImpl(menu)) {
                    return;
                }

                LocalPlayer player = Minecraft.getInstance().player;
                if (player == null) {
                    return;
                }

                int obj5 = RenderColors.themeRgbPair()[0] & 16777215;
                float f = (float)Math.sin(System.nanoTime() / 1.8E8);
                float f2 = 0.5F * f;
                float f3 = 0.5F + f2;
                float f4 = 0.45F * f3;
                float f5 = 0.55F + f4;
                int i = Math.round(135.0F * f5) << 24 | obj5;

                for (Object obj6 : menu.slots) {
                    Slot obj7 = (Slot)obj6;
                    Container container = obj7.container;
                    Inventory inventory = player.getInventory();
                    if (container != inventory) {
                        ItemStack item = obj7.getItem();
                        if (runStep251(activeResult, item)) {
                            int x = obj7.x;
                            int y = obj7.y;
                            int i2 = obj7.x + 16;
                            int i3 = obj7.y + 16;
                            ((GuiGraphicsExtractor)obj3).fill(x, y, i2, i3, i);
                        }
                    }
                }

                return;
            }
        }
        }

    public static void render162(Screen var0_arg, GuiGraphicsExtractor var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = obj2;
        Object activeResult = activeImpl();
        if (activeResult != null && ((ChestTrackerModule)activeResult).state309 != null) {
            boolean obj4 = obj instanceof AbstractContainerScreen;
            if (obj4) {
                AbstractContainerMenu menu = ((AbstractContainerScreen)obj).getMenu();
                if (!isTrackableMenuImpl(menu)) {
                    return;
                }

                LocalPlayer player = Minecraft.getInstance().player;
                if (player == null) {
                    return;
                }

                int obj5 = RenderColors.themeRgbPair()[0] & 16777215;
                float f = (float)Math.sin(System.nanoTime() / 1.5E8);
                float f2 = 0.5F * f;
                float f3 = 0.5F + f2;
                float f4 = 0.3F * f3;
                float f5 = 0.7F + f4;
                int i = Math.round(255.0F * f5) << 24 | obj5;

                for (Object obj6 : menu.slots) {
                    Slot obj7 = (Slot)obj6;
                    Container container = obj7.container;
                    Inventory inventory = player.getInventory();
                    if (container != inventory) {
                        ItemStack item = obj7.getItem();
                        if (runStep251(activeResult, item)) {
                            int obj8 = obj7.x - 1;
                            int i2 = obj7.y - 1;
                            int i3 = obj7.x + 17;
                            int y = obj7.y;
                            ((GuiGraphicsExtractor)obj3).fill(obj8, i2, i3, y, i);
                            int i4 = obj7.x - 1;
                            int i5 = obj7.y + 16;
                            int i6 = obj7.x + 17;
                            int i7 = obj7.y + 17;
                            ((GuiGraphicsExtractor)obj3).fill(i4, i5, i6, i7, i);
                            int i8 = obj7.x - 1;
                            int y2 = obj7.y;
                            int x = obj7.x;
                            int i9 = obj7.y + 16;
                            ((GuiGraphicsExtractor)obj3).fill(i8, y2, x, i9, i);
                            int i10 = obj7.x + 16;
                            int y3 = obj7.y;
                            int i11 = obj7.x + 17;
                            int i12 = obj7.y + 16;
                            ((GuiGraphicsExtractor)obj3).fill(i10, y3, i11, i12, i);
                        }
                    }
                }

                return;
            }
        }
        }

    public void submit(LevelRenderContext levelRenderContext) {
        submitImpl(this, levelRenderContext);
    }

    public static BlockPos[] canonicalBounds(ClientLevel level, BlockPos pos) {
        return (BlockPos[])canonicalBoundsImpl(level, pos);
    }

    private static Map lmb_ensureLoaded_0(String var0_arg) {
        Object obj = var0_arg;
        return (Map)(new LinkedHashMap());
        }

    private static double lmb_submit_0(Vec3 var0_arg, ChestTrackerModule.TrackedChest var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((ChestTrackerModule.TrackedChest)obj2).blockPos8.distToCenterSqr((Position)obj);
        }

    private static String lmb_aggregatedItems_1(ChestTrackerModule.AggregatedItem var0_arg) {
        Object obj = var0_arg;
        return (String)(ChestTrackerModule.ItemKey.resolveObject222(ChestTrackerModule.AggregatedItem.keyImpl(obj)));
        }

    private ChestItemAccumulator lmb_aggregatedItems_0(Map var1_arg, ChestTrackerModule.ItemKey var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = ((Map)obj2).get(obj3);
        ItemStack stack = ((ItemStack)obj4).copyWithCount(1);
        return (ChestItemAccumulator)(new ChestItemAccumulator((ChestTrackerModule)obj, (ChestTrackerModule.ItemKey)obj3, stack));
        }

    private static Map lmb_captureMenu_0(String var0_arg) {
        Object obj = var0_arg;
        return (Map)(new LinkedHashMap());
        }

    private void lmb_openScreen_0(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (((Minecraft)obj2).player != null && ((Minecraft)obj2).level != null && ((Minecraft)obj2).gui.screen() == null) {
            Gui gui = ((Minecraft)obj2).gui;
            ChestTrackerScreen chestTrackerScreen = new ChestTrackerScreen((ChestTrackerModule)obj);
            gui.setScreen(chestTrackerScreen);
        }
        }

    private void lmb_openScreenFromMenu_0(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Gui gui = ((Minecraft)obj2).gui;
        ChestTrackerScreen chestTrackerScreen = new ChestTrackerScreen((ChestTrackerModule)obj);
        gui.setScreen(chestTrackerScreen);
        }

    private static Runnable resolveRunnable221(ChestTrackerModule chestTrackerModule) {
        return makeReturn427(chestTrackerModule);
    }

    private static Runnable resolveRunnable138(ChestTrackerModule chestTrackerModule) {
        return makeReturn428(chestTrackerModule);
    }

    private static Runnable resolveRunnable98(ChestTrackerModule chestTrackerModule, Minecraft mc) {
        return makeReturn429(chestTrackerModule, mc);
    }

    private static Runnable resolveRunnable144(ChestTrackerModule chestTrackerModule, Minecraft mc) {
        return makeReturn430(chestTrackerModule, mc);
    }

    private static Function<String, Map> resolveFunction69() {
        return ((Function)((_p0) -> ChestTrackerModule.readValue826((String)_p0)));
    }

    private static BiFunction<Integer, Integer, Integer> resolveBiFunction3() {
        return ((BiFunction)((_p0, _p1) -> new Integer(Integer.sum(((Integer)_p0).intValue(), ((Integer)_p1).intValue()))));
    }

    private static Function<ChestTrackerModule.ItemKey, ChestItemAccumulator> resolveFunction39(ChestTrackerModule chestTrackerModule, Map map) {
        return makeReturn431(chestTrackerModule, map);
    }

    private static ToIntFunction resolveToIntFunction13() {
        return ((ToIntFunction)((_p0) -> ((ChestTrackerModule.AggregatedItem)_p0).totalCount()));
    }

    private static Function<ChestTrackerModule.AggregatedItem, String> resolveFunction74() {
        return ((Function)((_p0) -> ChestTrackerModule.readValue828((ChestTrackerModule.AggregatedItem)_p0)));
    }

    private static ToDoubleFunction resolveToDoubleFunction25(Vec3 vec) {
        return makeReturn432(vec);
    }

    private static Function<String, Map> resolveFunction90() {
        return ((Function)((_p0) -> ChestTrackerModule.readValue830((String)_p0)));
    }

    public static Object activeImpl() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        ChestTrackerModule chestTrackerModule;
        if (instance == null) {
            chestTrackerModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<ChestTrackerModule> clazz = ChestTrackerModule.class;
            chestTrackerModule = (ChestTrackerModule)instance2.getByClass(clazz);
        }

        return chestTrackerModule != null && chestTrackerModule.isEnabled() && !ModuleSuspension.isSuspended() ? chestTrackerModule : null;
    }

    public static Object canonicalBoundsImpl(Object obj, Object obj2) {
        BlockState blockState = ((ClientLevel)obj).getBlockState((BlockPos)obj2);
        boolean flag = blockState.getBlock() instanceof ChestBlock;
        if (flag) {
            EnumProperty type = ChestBlock.TYPE;
            if (blockState.hasProperty(type)) {
                EnumProperty type2 = ChestBlock.TYPE;
                Comparable comparable = blockState.getValue(type2);
                ChestType chestType = (ChestType)comparable;
                ChestType single = ChestType.SINGLE;
                if (chestType != single) {
                    BlockPos connectedBlockPos = ChestBlock.getConnectedBlockPos((BlockPos)obj2, blockState);
                    Block block = ((ClientLevel)obj).getBlockState(connectedBlockPos).getBlock();
                    Block block2 = blockState.getBlock();
                    if (block == block2) {
                        int obj3 = calcNum110(obj2, connectedBlockPos);
                        BlockPos[] pos;
                        if (obj3 <= 0) {
                            pos = new BlockPos[2];
                            BlockPos pos2 = ((BlockPos)obj2).immutable();
                            pos[0] = pos2;
                            BlockPos pos3 = connectedBlockPos.immutable();
                            pos[1] = pos3;
                        } else {
                            pos = new BlockPos[2];
                            BlockPos pos4 = connectedBlockPos.immutable();
                            pos[0] = pos4;
                            BlockPos pos5 = ((BlockPos)obj2).immutable();
                            pos[1] = pos5;
                        }

                        return pos;
                    }
                }
            }
        }

        BlockPos[] obj4 = new BlockPos[2];
        BlockPos pos6 = ((BlockPos)obj2).immutable();
        obj4[0] = pos6;
        obj4[1] = null;
        return obj4;
    }

    public static boolean isTrackableMenuImpl(Object obj) {
        boolean obj2 = obj instanceof ChestMenu;
        return obj2 ? true : obj instanceof ShulkerBoxMenu;
    }

    public static void onDisableImpl(Object instance) {
        ChestScanController obj = ((ChestTrackerModule)instance).chestScanController1;
        Minecraft minecraft = Minecraft.getInstance();
        ChestScanController.abortImpl(obj, minecraft);
        execStep461(instance);
        execStep572(instance);
    }

    public static void onScanEndedImpl(Object instance) {
        execStep461(instance);
    }

    public static boolean scanCapturedImpl(Object instance, int i) {
        int obj = ((ChestTrackerModule)instance).count752;
        return obj == i;
    }

    public static Object scanCapturedPrimaryImpl(Object instance) {
        return ((ChestTrackerModule)instance).state306;
    }

    public static int scanDelayMsImpl(Object instance) {
        Object scanDelayValue = ((ChestTrackerModule)instance).scanDelaySetting.getValue();
        return (Integer)scanDelayValue;
    }

    public static boolean scanSyncedImpl(Object instance, int i) {
        int obj = ((ChestTrackerModule)instance).count751;
        return obj == i;
    }

    public static void tickImpl(Object instance, Object obj) {
        if (((ChestTrackerModule)instance).isEnabled() && !ModuleSuspension.isSuspended()) {
            execStep233(instance);
            LocalPlayer player = ((Minecraft)obj).player;
            ClientLevel level = ((Minecraft)obj).level;
            if (player != null && level != null) {
                Object obj2 = resolveObject542(obj);
                execStep620(instance, level, obj2);
                AbstractContainerMenu containerMenu = player.containerMenu;
                if (isTrackableMenuImpl(containerMenu) && containerMenu.containerId > 0) {
                    int obj3 = ((ChestTrackerModule)instance).count750;
                    int containerId = containerMenu.containerId;
                    label49:
                    if (obj3 != containerId) {
                        if (!ChestScanController.activeImpl(((ChestTrackerModule)instance).chestScanController1)) {
                            execStep461(instance);
                        }

                        if (((ChestTrackerModule)instance).state303 != null && Objects.equals(((ChestTrackerModule)instance).state305, obj2)) {
                            long obj4 = System.currentTimeMillis();
                            long l = ((ChestTrackerModule)instance).stamp200;
                            if (Long.compare(obj4 - l, 2500L) <= 0) {
                                int containerId2 = containerMenu.containerId;
                                ((ChestTrackerModule)instance).count750 = containerId2;
                                Object obj5 = ((ChestTrackerModule)instance).state303;
                                ((ChestTrackerModule)instance).state306 = obj5;
                                Object obj6 = ((ChestTrackerModule)instance).state304;
                                ((ChestTrackerModule)instance).state307 = obj6;
                                ((ChestTrackerModule)instance).state308 = obj2;
                                ((ChestTrackerModule)instance).state303 = null;
                                ((ChestTrackerModule)instance).state304 = null;
                                break label49;
                            }
                        }

                        ((ChestTrackerModule)instance).count750 = -1;
                        ((ChestTrackerModule)instance).state306 = null;
                        ((ChestTrackerModule)instance).state307 = null;
                        ((ChestTrackerModule)instance).state308 = null;
                    }

                    int obj7 = ((ChestTrackerModule)instance).count750;
                    int containerId3 = containerMenu.containerId;
                    if (obj7 == containerId3 && ((ChestTrackerModule)instance).state306 != null && Objects.equals(((ChestTrackerModule)instance).state308, obj2)) {
                        int obj8 = ((ChestTrackerModule)instance).count751;
                        int containerId4 = containerMenu.containerId;
                        if (obj8 == containerId4 || evalCheck334(containerMenu, player)) {
                            Object obj9 = ((ChestTrackerModule)instance).state306;
                            Object obj10 = ((ChestTrackerModule)instance).state307;
                            execStep708(instance, level, obj2, obj9, obj10, containerMenu, player);
                            int containerId5 = containerMenu.containerId;
                            ((ChestTrackerModule)instance).count752 = containerId5;
                        }
                    }
                } else if (((ChestTrackerModule)instance).count750 != -1) {
                    if (!ChestScanController.activeImpl(((ChestTrackerModule)instance).chestScanController1)) {
                        execStep461(instance);
                    }

                    ((ChestTrackerModule)instance).count750 = -1;
                    ((ChestTrackerModule)instance).count751 = -1;
                    ((ChestTrackerModule)instance).count752 = -1;
                    ((ChestTrackerModule)instance).state306 = null;
                    ((ChestTrackerModule)instance).state307 = null;
                    ((ChestTrackerModule)instance).state308 = null;
                }

                ChestScanController.tickImpl(((ChestTrackerModule)instance).chestScanController1, obj);
            } else {
                ChestScanController.abortImpl(((ChestTrackerModule)instance).chestScanController1, obj);
                execStep461(instance);
                execStep572(instance);
            }
        }
    }

    public static Object aggregatedItemsImpl(Object instance, Object obj, Object obj2) {
        Object obj3 = instance;
        execStep233(instance);
        if (((Minecraft)obj).level == null) {
            return List.of();
        }

        Map obj4 = ((ChestTrackerModule)instance).table77;
        Object obj5 = resolveObject542(obj);
        Object obj6 = obj4.get(obj5);
        Map map = (Map)obj6;
        if (map != null && !map.isEmpty()) {
            RegistryAccess obj7 = ((Minecraft)obj).level.registryAccess();
            LocalPlayer player = ((Minecraft)obj).player;
            Vec3 vec;
            if (player == null) {
                vec = Vec3.ZERO;
            } else {
                vec = ((Minecraft)obj).player.position();
            }

            String obj8;
            if (obj2 == null) {
                obj8 = "";
            } else {
                String obj9 = ((String)obj2).strip();
                Locale root = Locale.ROOT;
                obj8 = obj9.toLowerCase(root);
            }

            LinkedHashMap linkedHashMap = new LinkedHashMap();

            for (Object obj10 : map.values()) {
                ChestTrackerModule.TrackedChest obj11 = (ChestTrackerModule.TrackedChest)obj10;
                double nearestDistanceSqr2 = obj11.blockPos8.distToCenterSqr(vec);
                LinkedHashMap linkedHashMap2 = new LinkedHashMap();
                LinkedHashMap linkedHashMap3 = new LinkedHashMap();

                for (Object obj12 : obj11.entries89) {
                    Object resolveResult = ChestTrackerModule.StoredSlot.resolveImpl((ChestTrackerModule.StoredSlot)obj12, obj7);
                    if (!((ItemStack)resolveResult).isEmpty()) {
                        ChestTrackerModule.ItemKey itemKey = new ChestTrackerModule.ItemKey((ItemStack)resolveResult);
                        Integer count = ((ItemStack)resolveResult).getCount();
                        BiFunction biFunction = resolveBiFunction3();
                        linkedHashMap2.merge(itemKey, count, biFunction);
                        linkedHashMap3.putIfAbsent(itemKey, resolveResult);
                    }
                }

                for (Object obj13 : linkedHashMap2.entrySet()) {
                    Entry obj14 = (Entry)obj13;
                    Object key2 = obj14.getKey();
                    ChestTrackerModule.ItemKey itemKey2 = (ChestTrackerModule.ItemKey)key2;
                    if (obj8.isEmpty() || evalCheck230(itemKey2, obj8)) {
                        Function obj15 = resolveFunction39((ChestTrackerModule)obj3, linkedHashMap3);
                        Object obj16 = linkedHashMap.computeIfAbsent(itemKey2, obj15);
                        ChestItemAccumulator chestItemAccumulator = (ChestItemAccumulator)obj16;
                        int totalCount2 = chestItemAccumulator.totalCount;
                        Object obj17 = obj14.getValue();
                        int i = (Integer)obj17;
                        int totalCount3 = totalCount2 + i;
                        chestItemAccumulator.totalCount = totalCount3;
                        int chestCount2 = chestItemAccumulator.chestCount + 1;
                        chestItemAccumulator.chestCount = chestCount2;
                        double nearestDistanceSqr3 = chestItemAccumulator.nearestDistanceSqr;
                        int i2 = nearestDistanceSqr2 != nearestDistanceSqr3
                            ? (
                                !Double.isNaN(nearestDistanceSqr2) && !Double.isNaN(nearestDistanceSqr3)
                                    ? Double.compare(nearestDistanceSqr2, nearestDistanceSqr3)
                                    : 1
                            )
                            : 0;
                        if (i2 < 0) {
                            chestItemAccumulator.nearestDistanceSqr = nearestDistanceSqr2;
                            BlockPos nearestChest2 = obj11.blockPos8;
                            chestItemAccumulator.nearestChest = nearestChest2;
                        }
                    }
                }
            }

            int obj18 = linkedHashMap.size();
            ArrayList list = new ArrayList(obj18);

            for (Object obj19 : linkedHashMap.values()) {
                ChestItemAccumulator obj20 = (ChestItemAccumulator)obj19;
                ChestTrackerModule.ItemKey key = obj20.key;
                ItemStack representative = obj20.representative;
                int totalCount = obj20.totalCount;
                int chestCount = obj20.chestCount;
                Object nearestChest = obj20.nearestChest;
                double nearestDistanceSqr = obj20.nearestDistanceSqr;
                ChestTrackerModule.AggregatedItem aggregatedItem = new ChestTrackerModule.AggregatedItem(
                    key, representative, totalCount, chestCount, (BlockPos)nearestChest, nearestDistanceSqr
                );
                list.add(aggregatedItem);
            }

            Comparator obj21 = Comparator.comparingInt(resolveToIntFunction13());
            Comparator comparator = obj21.reversed();
            Function func = resolveFunction74();
            Comparator caseInsensitiveOrder = String.CASE_INSENSITIVE_ORDER;
            Comparator comparator2 = comparator.thenComparing(func, caseInsensitiveOrder);
            list.sort(comparator2);
            return list;
        } else {
            return List.of();
        }
    }

    public static void execStep27(Object obj, Object obj2) {
        execStep233(obj);
        if (((Minecraft)obj2).level != null) {
            Map obj3 = ((ChestTrackerModule)obj).table77;
            Object obj4 = resolveObject542(obj2);
            Object obj5 = obj3.remove(obj4);
            Map map = (Map)obj5;
            ((ChestTrackerModule)obj).state309 = null;
            if (map != null && !map.isEmpty()) {
                ((ChestTrackerModule)obj).enabled228 = true;
                long l = ((ChestTrackerModule)obj).stamp199 + 1L;
                ((ChestTrackerModule)obj).stamp199 = l;
                execStep461(obj);
            }
        }
    }

    public static void execStep204(Object obj) {
        if (((ChestTrackerModule)obj).state309 != null) {
            ((ChestTrackerModule)obj).state309 = null;
            long l = ((ChestTrackerModule)obj).stamp199 + 1L;
            ((ChestTrackerModule)obj).stamp199 = l;
        }
    }

    public static Object resolveObject208(Object obj) {
        return ((ChestTrackerModule)obj).menuBindSetting;
    }

    public static boolean runStep251(Object obj, Object obj2) {
        return ((ChestTrackerModule)obj).state309 != null && ChestTrackerModule.ItemKey.runStep74(((ChestTrackerModule)obj).state309, obj2);
    }

    public static int runStep238(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj3;
        if (obj3 != null && ((Minecraft)obj2).level != null) {
            execStep233(obj);
            Map map = ((ChestTrackerModule)obj).table77;
            Object obj5 = resolveObject542(obj2);
            Object obj6 = map.get(obj5);
            Map map2 = (Map)obj6;
            if (map2 != null && !map2.isEmpty()) {
                RegistryAccess obj7 = ((Minecraft)obj2).level.registryAccess();
                int i = 0;

                for (Object obj8 : map2.values()) {
                    if (evalCheck89((ChestTrackerModule.TrackedChest)obj8, obj4, obj7)) {
                        i++;
                    }
                }

                return i;
            } else {
                return 0;
            }
        } else {
            return 0;
        }
    }

    public static void execStep148(Object obj, Object obj2, Object obj3, Object obj4) {
        if (((ChestTrackerModule)obj).isEnabled() && !ModuleSuspension.isSuspended() && ((Minecraft)obj2).level != null && obj3 != null && obj4 != null) {
            BlockPos blockPos = ((BlockHitResult)obj4).getBlockPos();
            if (evalCheck208(((Minecraft)obj2).level.getBlockState(blockPos))) {
                if (((LocalPlayer)obj3).isSecondaryUseActive()) {
                    if (!((LocalPlayer)obj3).getMainHandItem().isEmpty()) {
                        return;
                    }

                    if (!((LocalPlayer)obj3).getOffhandItem().isEmpty()) {
                        return;
                    }
                }

                execStep233(obj);
                Object canonicalBoundsResult = canonicalBoundsImpl(((Minecraft)obj2).level, blockPos);
                Object obj5 = ((Object[])canonicalBoundsResult)[0];
                ((ChestTrackerModule)obj).state303 = obj5;
                Object obj6 = ((Object[])canonicalBoundsResult)[1];
                ((ChestTrackerModule)obj).state304 = obj6;
                Object obj7 = resolveObject542(obj2);
                ((ChestTrackerModule)obj).state305 = obj7;
                long l = System.currentTimeMillis();
                ((ChestTrackerModule)obj).stamp200 = l;
            }
        }
    }

    public static long runStep69(Object obj) {
        return ((ChestTrackerModule)obj).stamp199;
    }

    public static void execStep130(Object obj, Object obj2) {
        if (Objects.equals(((ChestTrackerModule)obj).state309, obj2)) {
            ((ChestTrackerModule)obj).state309 = null;
        } else {
            ((ChestTrackerModule)obj).state309 = obj2;
        }

        long obj3 = ((ChestTrackerModule)obj).stamp199 + 1L;
        ((ChestTrackerModule)obj).stamp199 = obj3;
    }

    public static Object resolveObject422(Object obj) {
        return ((ChestTrackerModule)obj).state309;
    }

    public static void submitImpl(Object instance, Object obj) {
        Object obj2 = instance;
        if (((ChestTrackerModule)instance).isEnabled() && !ModuleSuspension.isSuspended() && ((ChestTrackerModule)instance).state309 != null) {
            Minecraft minecraft = Minecraft.getInstance();
            ClientLevel level = minecraft.level;
            if (level != null) {
                execStep233(instance);
                Map map = ((ChestTrackerModule)instance).table77;
                Object obj3 = resolveObject542(minecraft);
                Object obj4 = map.get(obj3);
                Map map2 = (Map)obj4;
                if (map2 != null && !map2.isEmpty()) {
                    RegistryAccess obj5 = level.registryAccess();
                    Vec3 pos = ((LevelRenderContext)obj).levelState().cameraRenderState.pos;
                    ArrayList list = new ArrayList();

                    for (Object obj6 : map2.values()) {
                        ChestTrackerModule.TrackedChest obj7 = (ChestTrackerModule.TrackedChest)obj6;
                        Object obj8 = ((ChestTrackerModule)obj2).state309;
                        if (evalCheck89(obj7, obj8, obj5)) {
                            list.add(obj7);
                        }
                    }

                    if (!list.isEmpty()) {
                        Comparator obj9 = Comparator.comparingDouble(resolveToDoubleFunction25(pos));
                        list.sort(obj9);
                        int i = list.size();
                        int i2 = Math.min(512, i);
                        int i3 = i2 * 24 * 3;
                        float[] floats = new float[i3];
                        int i4 = i2 * 24 * 2;
                        float[] floats2 = new float[i4];
                        int i5 = i2 * 24;
                        int[] ints = new int[i5];
                        int i6 = 0;
                        float f = (float)Math.sin(System.nanoTime() / 2.2E8);
                        float f2 = 0.5F * f;
                        float f3 = 0.5F + f2;
                        float f4 = 0.22F * f3;
                        float f5 = 0.78F + f4;
                        Object fillOpacityValue = ((ChestTrackerModule)obj2).fillOpacitySetting.getValue();
                        float f6 = ((Integer)fillOpacityValue).intValue() / 100.0F * f5;
                        float f7 = Math.min(1.0F, f6);
                        int i7 = RenderColors.themeRgbPair()[0] & 16777215;
                        int i8 = RenderColors.withOpacity(f7, i7);

                        for (int i9 = 0; i9 < i2; i9++) {
                            Object obj10 = list.get(i9);
                            ChestTrackerModule.TrackedChest trackedChest = (ChestTrackerModule.TrackedChest)obj10;
                            Object obj11 = ChestTrackerModule.TrackedChest.resolveObject253(level, trackedChest);
                            double d = -pos.x;
                            double d2 = -pos.y;
                            double d3 = -pos.z;
                            AABB box = ((AABB)obj11).move(d, d2, d3);
                            Object throughWallsValue = ((ChestTrackerModule)obj2).throughWallsSetting.getValue();
                            if (!(Boolean)throughWallsValue) {
                                double obj12 = Math.sqrt(trackedChest.blockPos8.distToCenterSqr(pos)) * 6.0E-4;
                                double d4 = 0.004 + obj12;
                                box = box.inflate(d4);
                            }

                            i6 = calcNum56(floats, floats2, ints, i6, box, i8);
                        }

                        if (i6 != 0) {
                            Object throughWallsValue2 = ((ChestTrackerModule)obj2).throughWallsSetting.getValue();
                            boolean flag = (Boolean)throughWallsValue2;
                            Object obj13;
                            if (flag) {
                                obj13 = ChestTrackerModule.Through.state301;
                            } else {
                                obj13 = ClientRenderTypes.glowCube();
                            }

                            SubmitNodeCollector obj14 = ((LevelRenderContext)obj).submitNodeCollector();
                            PoseStack poseStack2 = ((LevelRenderContext)obj).poseStack();
                            ClientRenderTypes.submitQuads(obj14, poseStack2, (RenderType)obj13, floats, floats2, ints, 0, i6);
                        }
                    }
                }
            }
        }
    }

    public static int runStep317(Object obj, Object obj2) {
        execStep233(obj);
        if (((Minecraft)obj2).level == null) {
            return 0;
        }

        Map obj3 = ((ChestTrackerModule)obj).table77;
        Object obj4 = resolveObject542(obj2);
        Object obj5 = obj3.get(obj4);
        Map map = (Map)obj5;
        int i;
        if (map == null) {
            i = 0;
        } else {
            i = map.size();
        }

        return i;
    }

    public static void execStep174(Object obj, Object obj2) {
        execStep233(obj);
        Runnable task = resolveRunnable144((ChestTrackerModule)obj, (Minecraft)obj2);
        ((Minecraft)obj2).execute(task);
    }

    public static boolean evalCheck89(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Object obj5 = obj3;

        for (Object obj6 : ((ChestTrackerModule.TrackedChest)obj).entries89) {
            Object resolveResult = ChestTrackerModule.StoredSlot.resolveImpl((ChestTrackerModule.StoredSlot)obj6, obj5);
            boolean flag = ChestTrackerModule.ItemKey.runStep74(obj4, resolveResult);
            if (flag) {
                return true;
            }
        }

        return false;
    }

    public static void execStep233(Object obj) {
        Object obj2 = obj;
        if (!((ChestTrackerModule)obj).enabled227) {
            ((ChestTrackerModule)obj).enabled227 = true;
            Path path = ((ChestTrackerModule)obj).path12;
            LinkOption[] linkOptionArr = new LinkOption[0];
            if (Files.isRegularFile(path, linkOptionArr)) {
                try {
                    Properties obj3 = AtomicProperties.load(((ChestTrackerModule)obj2).path12);
                    int i = Integer.parseInt(obj3.getProperty("count", "0").strip());

                    for (int i2 = 0; i2 < i; i2++) {
                        String obj4 = ("c." + i2 + ".");
                        String str = (obj4 + "scope");
                        String property = obj3.getProperty(str);
                        String str2 = (obj4 + "pos");
                        String property2 = obj3.getProperty(str2);
                        if (property != null && property2 != null) {
                            Object obj5 = resolveObject160(property2);
                            if (obj5 != null) {
                                String obj6 = (obj4 + "sec");
                                Object obj7 = resolveObject160(obj3.getProperty(obj6));
                                long l = 0L;

                                try {
                                    String obj8 = (obj4 + "at");
                                    l = Long.parseLong(obj3.getProperty(obj8, "0").strip());
                                } catch (NumberFormatException numberFormatException2) {
                                }

                                int obj9 = 0;

                                try {
                                    String obj10 = (obj4 + "slots");
                                    obj9 = Integer.parseInt(obj3.getProperty(obj10, "0").strip());
                                } catch (NumberFormatException var29x) {
                                }

                                ChestTrackerModule.TrackedChest trackedChest = new ChestTrackerModule.TrackedChest(
                                    property, (BlockPos)obj5, (BlockPos)obj7, l
                                );

                                for (int i3 = 0; i3 < obj9; i3++) {
                                    String obj11 = (obj4 + "s." + i3 + ".i");
                                    String property3 = obj3.getProperty(obj11);
                                    String str3 = (obj4 + "s." + i3 + ".v");
                                    String property4 = obj3.getProperty(str3);
                                    if (property3 != null && property4 != null && !property4.isBlank()) {
                                        try {
                                            int obj12 = Integer.parseInt(property3.strip());
                                            List list = trackedChest.entries89;
                                            ItemStack empty = ItemStack.EMPTY;
                                            ChestTrackerModule.StoredSlot storedSlot = new ChestTrackerModule.StoredSlot(
                                                obj12, property4, empty, (RegistryAccess)null
                                            );
                                            list.add(storedSlot);
                                        } catch (NumberFormatException numberFormatException) {
                                        }
                                    }
                                }

                                Map obj13 = ((ChestTrackerModule)obj2).table77;
                                Function func = resolveFunction90();
                                Object obj14 = obj13.computeIfAbsent(property, func);
                                ((Map)obj14).put(obj5, trackedChest);
                            }
                        }
                    }
                } catch (Throwable failure4) {
                    if (!(failure4 instanceof NumberFormatException) && !(failure4 instanceof IOException)) {
                        throw Exceptions.rethrow(failure4);
                    }

                    Exception obj15 = (Exception)failure4;
                    ((Logger)state302).warn("Unable to read tracked chests", obj15);
                }
            }
        }

    }

    public static void execStep282(Object obj, Object obj2) {
        if (((Minecraft)obj2).player != null && ((Minecraft)obj2).level != null && !((Minecraft)obj2).isPaused() && ((Minecraft)obj2).isWindowActive()) {
            if (ChestScanController.activeImpl(((ChestTrackerModule)obj).chestScanController1)) {
                ChestScanController.stopImpl(((ChestTrackerModule)obj).chestScanController1, obj2, "осмотр остановлен");
            } else if (((Minecraft)obj2).gui.screen() == null && ((Minecraft)obj2).gui.overlay() == null) {
                if (!((ChestTrackerModule)obj).isEnabled()) {
                    ((ChestTrackerModule)obj).setEnabled(true);
                }

                if (((ChestTrackerModule)obj).isEnabled()) {
                    execStep233(obj);
                    ChestScanController chestScanController = ((ChestTrackerModule)obj).chestScanController1;
                    Object scanRadiusValue = ((ChestTrackerModule)obj).scanRadiusSetting.getValue();
                    int i = (Integer)scanRadiusValue;
                    ChestScanController.startImpl(chestScanController, obj2, i);
                }
            }
        }
    }

    public static int calcNum56(Object obj, Object obj2, Object obj3, int i, Object obj4, int i2) {
        Object obj5 = obj;
        Object obj6 = obj2;
        Object obj7 = obj3;
        int i3 = i;
        Object obj8 = obj4;
        int i4 = i2;
        int[][] ints = countArray33;
        int length = Array.getLength(ints);

        for (int i5 = 0; i5 < length; i5++) {
            Object obj9 = ((Object[])ints)[i5];

            for (int i6 = 0; i6 < 4; i6++) {
                int obj10 = ((int[])obj9)[i6];
                int i7 = i3 * 3;
                int i8 = obj10 & 4;
                double d;
                if (i8 != 0) {
                    d = ((AABB)obj8).maxX;
                } else {
                    d = ((AABB)obj8).minX;
                }

                float obj11 = (float)d;
                ((float[])obj5)[i7] = obj11;
                int i9 = i3 * 3 + 1;
                int i10 = obj10 & 2;
                double d2;
                if (i10 != 0) {
                    d2 = ((AABB)obj8).maxY;
                } else {
                    d2 = ((AABB)obj8).minY;
                }

                float obj12 = (float)d2;
                ((float[])obj5)[i9] = obj12;
                int i11 = i3 * 3 + 2;
                int i12 = obj10 & 1;
                double d3;
                if (i12 != 0) {
                    d3 = ((AABB)obj8).maxZ;
                } else {
                    d3 = ((AABB)obj8).minZ;
                }

                float obj13 = (float)d3;
                ((float[])obj5)[i11] = obj13;
                int i13 = i3 * 2;
                float f;
                if (i6 != 1 && i6 != 2) {
                    f = 0.0F;
                } else {
                    f = 1.0F;
                }

                ((float[])obj6)[i13] = f;
                int i14 = i3 * 2 + 1;
                float f2;
                if (i6 >= 2) {
                    f2 = 1.0F;
                } else {
                    f2 = 0.0F;
                }

                ((float[])obj6)[i14] = f2;
                int i15 = i3++;
                ((int[])obj7)[i15] = i4;
            }
        }

        return i3;

    }

    public static void execStep461(Object obj) {
        Object obj2 = obj;
        if (((ChestTrackerModule)obj).enabled228) {
            ((ChestTrackerModule)obj).enabled228 = false;
            Properties properties = new Properties();
            properties.setProperty("version", "1");
            int i = 0;

            for (Object obj3 : ((ChestTrackerModule)obj).table77.values()) {
                for (Object obj4 : ((Map)obj3).values()) {
                    ChestTrackerModule.TrackedChest obj5 = (ChestTrackerModule.TrackedChest)obj4;
                    String str = ("c." + i + ".");
                    String str2 = (str + "scope");
                    String str3 = obj5.label339;
                    properties.setProperty(str2, str3);
                    String str4 = (str + "pos");
                    Object obj6 = resolveObject112(obj5.blockPos8);
                    properties.setProperty(str4, (String)obj6);
                    if (obj5.blockPos9 != null) {
                        String obj7 = (str + "sec");
                        Object obj8 = resolveObject112(obj5.blockPos9);
                        properties.setProperty(obj7, (String)obj8);
                    }

                    String obj9 = (str + "at");
                    String str5 = Long.toString(obj5.stamp197);
                    properties.setProperty(obj9, str5);
                    String str6 = (str + "slots");
                    String str7 = Integer.toString(obj5.entries89.size());
                    properties.setProperty(str6, str7);
                    int i2 = 0;

                    while (true) {
                        int obj10 = obj5.entries89.size();
                        if (i2 >= obj10) {
                            i++;
                            break;
                        }

                        Object obj11 = obj5.entries89.get(i2);
                        ChestTrackerModule.StoredSlot storedSlot = (ChestTrackerModule.StoredSlot)obj11;
                        String str8 = (str + "s." + i2 + ".i");
                        String str9 = Integer.toString(storedSlot.count748);
                        properties.setProperty(str8, str9);
                        String str10 = (str + "s." + i2 + ".v");
                        String str11 = storedSlot.label338;
                        properties.setProperty(str10, str11);
                        i2++;
                    }
                }
            }

            String obj12 = Integer.toString(i);
            properties.setProperty("count", obj12);

            try {
                AtomicProperties.store(((ChestTrackerModule)obj2).path12, properties, "Veylance ChestTracker");
            } catch (Throwable failure) {
                if (!(failure instanceof IOException ioEx)) {
                    throw Exceptions.rethrow(failure);
                }

                ((Logger)state302).warn("Unable to save tracked chests", ioEx);
            }
        }

    }

    public static boolean evalCheck208(Object obj) {
        Block block = ((BlockState)obj).getBlock();
        boolean flag = block instanceof ChestBlock;
        if (flag) {
            return true;
        }

        boolean obj2 = block instanceof BarrelBlock;
        if (obj2) {
            return true;
        }

        boolean obj3 = block instanceof ShulkerBoxBlock;
        return obj3 ? true : block instanceof EnderChestBlock;
    }

    public static boolean evalCheck230(Object obj, Object obj2) {
        Object obj3 = ChestTrackerModule.ItemKey.resolveObject222(obj);
        Locale root = Locale.ROOT;
        if (((String)obj3).toLowerCase(root).contains((CharSequence)obj2)) {
            return true;
        }

        String path = ((Identifier)ChestTrackerModule.ItemKey.resolveObject72(obj)).getPath();
        Locale root2 = Locale.ROOT;
        return path.toLowerCase(root2).contains((CharSequence)obj2);
    }

    public static void execStep572(Object obj) {
        ((ChestTrackerModule)obj).state303 = null;
        ((ChestTrackerModule)obj).state304 = null;
        ((ChestTrackerModule)obj).state305 = null;
        ((ChestTrackerModule)obj).count750 = -1;
        ((ChestTrackerModule)obj).count751 = -1;
        ((ChestTrackerModule)obj).count752 = -1;
        ((ChestTrackerModule)obj).state306 = null;
        ((ChestTrackerModule)obj).state307 = null;
        ((ChestTrackerModule)obj).state308 = null;
    }

    public static int calcNum110(Object obj, Object obj2) {
        int x = ((BlockPos)obj).getX();
        int x2 = ((BlockPos)obj2).getX();
        int i = Integer.compare(x, x2);
        if (i != 0) {
            return i;
        }

        int y = ((BlockPos)obj).getY();
        int y2 = ((BlockPos)obj2).getY();
        int i2 = Integer.compare(y, y2);
        if (i2 == 0) {
            int z = ((BlockPos)obj).getZ();
            int z2 = ((BlockPos)obj2).getZ();
            i2 = Integer.compare(z, z2);
        }

        return i2;
    }

    public static void execStep620(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Object obj5 = ((ChestTrackerModule)obj).table77.get(obj3);
        Map map = (Map)obj5;
        if (map != null && !map.isEmpty()) {
            Iterator obj6 = map.entrySet().iterator();
            boolean flag = false;

            while (obj6.hasNext()) {
                Object obj7 = obj6.next();
                Object obj8 = ((Entry)obj7).getValue();
                ChestTrackerModule.TrackedChest trackedChest = (ChestTrackerModule.TrackedChest)obj8;
                BlockPos pos = trackedChest.blockPos8;
                if (((ClientLevel)obj4).hasChunkAt(pos)) {
                    BlockPos obj9 = trackedChest.blockPos8;
                    if (!evalCheck208(((ClientLevel)obj4).getBlockState(obj9))) {
                        obj6.remove();
                        flag = true;
                    }
                }
            }

            if (flag) {
                ((ChestTrackerModule)obj).enabled228 = true;
                long l = ((ChestTrackerModule)obj).stamp199 + 1L;
                ((ChestTrackerModule)obj).stamp199 = l;
            }
        }
    }

    public static Object resolveObject542(Object obj) {
        String obj2 = "local";
        if (((Minecraft)obj).getConnection() != null && ((Minecraft)obj).getConnection().getServerData() != null) {
            String ip = ((Minecraft)obj).getConnection().getServerData().ip;
            Locale root = Locale.ROOT;
            obj2 = ip.toLowerCase(root).strip();
        } else if (((Minecraft)obj).getSingleplayerServer() != null) {
            String levelName = ((Minecraft)obj).getSingleplayerServer().getWorldData().getLevelName();
            obj2 = ("sp:" + levelName);
        }

        ClientLevel level = ((Minecraft)obj).level;
        String str;
        if (level == null) {
            str = "overworld";
        } else {
            str = ((Minecraft)obj).level.dimension().identifier().toString();
        }

        return (obj2 + "|" + str);
    }

    public static void execStep708(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6, Object obj7) {
        Object obj8 = obj4;
        Object obj9 = obj5;
        Object obj10 = obj7;
        if (((ClientLevel)obj2).hasChunkAt((BlockPos)obj4)) {
            Object canonicalBoundsResult = canonicalBoundsImpl(obj2, obj4);
            obj8 = ((Object[])canonicalBoundsResult)[0];
            obj9 = ((Object[])canonicalBoundsResult)[1];
        }

        RegistryAccess obj11 = ((ClientLevel)obj2).registryAccess();
        ArrayList list = new ArrayList();
        int i = 0;

        for (Object obj12 : ((AbstractContainerMenu)obj6).slots) {
            Slot obj13 = (Slot)obj12;
            Container container = obj13.container;
            Inventory inventory = ((LocalPlayer)obj10).getInventory();
            if (container != inventory) {
                ItemStack item = obj13.getItem();
                if (!item.isEmpty()) {
                    Object obj14 = resolveObject315(item, obj11);
                    if (obj14 != null) {
                        ItemStack obj15 = item.copy();
                        ChestTrackerModule.StoredSlot storedSlot = new ChestTrackerModule.StoredSlot(i, (String)obj14, obj15, obj11);
                        list.add(storedSlot);
                    }
                }

                i++;
            }
        }

        Map obj16 = ((ChestTrackerModule)obj).table77;
        Function func = resolveFunction69();
        Object obj17 = obj16.computeIfAbsent(obj3, func);
        Map map = (Map)obj17;
        if (obj9 != null) {
            Object obj18 = map.remove(obj9);
            if (obj18 != null) {
                ((ChestTrackerModule)obj).enabled228 = true;
                long l = ((ChestTrackerModule)obj).stamp199 + 1L;
                ((ChestTrackerModule)obj).stamp199 = l;
            }
        }

        Object obj19 = map.get(obj8);
        ChestTrackerModule.TrackedChest trackedChest2 = (ChestTrackerModule.TrackedChest)obj19;
        if (trackedChest2 == null || !ChestTrackerModule.StoredSlot.evalCheck110(trackedChest2.entries89, list) || !Objects.equals(trackedChest2.blockPos9, obj9)) {
            long obj20 = System.currentTimeMillis();
            ChestTrackerModule.TrackedChest trackedChest = new ChestTrackerModule.TrackedChest((String)obj3, (BlockPos)obj8, (BlockPos)obj9, obj20);
            trackedChest.entries89 = list;
            map.put(obj8, trackedChest);
            ((ChestTrackerModule)obj).enabled228 = true;
            long l2 = ((ChestTrackerModule)obj).stamp199 + 1L;
            ((ChestTrackerModule)obj).stamp199 = l2;
        }
    }

    public static boolean evalCheck334(Object obj, Object obj2) {
        Object obj3 = obj2;

        for (Object obj4 : ((AbstractContainerMenu)obj).slots) {
            Slot obj5 = (Slot)obj4;
            Container container = obj5.container;
            Inventory inventory = ((LocalPlayer)obj3).getInventory();
            if (container != inventory && !obj5.getItem().isEmpty()) {
                return true;
            }
        }

        return false;
    }

    public static Object resolveObject112(Object obj) {
        int x = ((BlockPos)obj).getX();
        int y = ((BlockPos)obj).getY();
        int z = ((BlockPos)obj).getZ();
        return (x + "," + y + "," + z);
    }

    public static Object resolveObject160(Object obj) {
        if (obj != null && !((String)obj).isBlank()) {
            String[] obj2 = ((String)obj).split(",");
            if (Array.getLength(obj2) != 3) {
                return null;
            }

            try {
                int obj3 = Integer.parseInt(obj2[0].strip());
                int i = Integer.parseInt(obj2[1].strip());
                int i2 = Integer.parseInt(obj2[2].strip());
                return new BlockPos(obj3, i, i2);
            } catch (NumberFormatException failure) {
                return null;
            }
        } else {
            return null;
        }

    }

    public static Object resolveObject315(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        try {
            Codec codec = ItemStack.CODEC;
            NbtOps instance = NbtOps.INSTANCE;
            RegistryOps registryOps = ((RegistryAccess)obj4).createSerializationContext(instance);
            DataResult dataResult = codec.encodeStart(registryOps, obj3);
            Object orThrow = dataResult.getOrThrow();
            return ((Tag)orThrow).toString();
        } catch (RuntimeException failure) {
            ((Logger)state302).warn("Unable to encode tracked chest item {}", obj, failure);
            return null;
        }
    }

    public static Runnable makeReturn427(ChestTrackerModule chestTrackerModule) {
        return () -> { ChestTrackerModule.writeValue511(chestTrackerModule); };
    }

    public static Runnable makeReturn428(ChestTrackerModule chestTrackerModule) {
        return () -> { ChestTrackerModule.writeValue512(chestTrackerModule); };
    }

    public static Runnable makeReturn429(ChestTrackerModule chestTrackerModule, Minecraft mc) {
        return () -> { ChestTrackerModule.writeValue513(chestTrackerModule, mc); };
    }

    public static Runnable makeReturn430(ChestTrackerModule chestTrackerModule, Minecraft mc) {
        return () -> { ChestTrackerModule.writeValue514(chestTrackerModule, mc); };
    }

    public static Function<ChestTrackerModule.ItemKey, ChestItemAccumulator> makeReturn431(ChestTrackerModule chestTrackerModule, Map map) {
        return (_p0) -> ChestTrackerModule.readValue827(chestTrackerModule, map, (ChestTrackerModule.ItemKey)_p0);
    }

    public static ToDoubleFunction makeReturn432(Vec3 vec) {
        return (_p0) -> ChestTrackerModule.readValue829(vec, (ChestTrackerModule.TrackedChest)_p0);
    }

    public static void writeValue511(ChestTrackerModule chestTrackerModule) {
        chestTrackerModule.openScreenFromMenu();
    }

    public static void writeValue512(ChestTrackerModule chestTrackerModule) {
        chestTrackerModule.process179();
    }

    public static void writeValue513(ChestTrackerModule chestTrackerModule, Minecraft mc) {
        chestTrackerModule.lmb_openScreenFromMenu_0(mc);
    }

    public static void writeValue514(ChestTrackerModule chestTrackerModule, Minecraft mc) {
        chestTrackerModule.lmb_openScreen_0(mc);
    }

    public static Map readValue826(String str) {
        return lmb_captureMenu_0(str);
    }

    public static ChestItemAccumulator readValue827(ChestTrackerModule chestTrackerModule, Map map, ChestTrackerModule.ItemKey itemKey) {
        return chestTrackerModule.lmb_aggregatedItems_0(map, itemKey);
    }

    public static String readValue828(ChestTrackerModule.AggregatedItem aggregatedItem) {
        return lmb_aggregatedItems_1(aggregatedItem);
    }

    public static double readValue829(Vec3 vec, ChestTrackerModule.TrackedChest trackedChest) {
        return lmb_submit_0(vec, trackedChest);
    }

    public static Map readValue830(String str) {
        return lmb_ensureLoaded_0(str);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/chest-tracker");
        state302 = logger;
        int[][] ints = new int[6][];
        int[] ints2 = new int[]{0, 1, 3, 2};
        ((Object[])ints)[0] = ints2;
        int[] ints3 = new int[]{4, 6, 7, 5};
        ((Object[])ints)[1] = ints3;
        int[] ints4 = new int[]{0, 4, 5, 1};
        ((Object[])ints)[2] = ints4;
        int[] ints5 = new int[]{2, 3, 7, 6};
        ((Object[])ints)[3] = ints5;
        int[] ints6 = new int[]{0, 2, 6, 4};
        ((Object[])ints)[4] = ints6;
        int[] ints7 = new int[]{1, 5, 7, 3};
        ((Object[])ints)[5] = ints7;
        countArray33 = ints;
    }

    public record AggregatedItem(
        ChestTrackerModule.ItemKey key, ItemStack representative, int totalCount, int chestCount, BlockPos nearestChest, double nearestDistanceSqr
    ) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText70((ChestTrackerModule.AggregatedItem)instance));
                }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public ChestTrackerModule.ItemKey key() {
            return (ChestTrackerModule.ItemKey)keyImpl(this);
        }

        public ItemStack representative() {
            return (ItemStack)representativeImpl(this);
        }

        public int totalCount() {
            return totalCountImpl(this);
        }

        public int chestCount() {
            return chestCountImpl(this);
        }

        public BlockPos nearestChest() {
            return (BlockPos)nearestChestImpl(this);
        }

        public double nearestDistanceSqr() {
            Object instance = this;
            return ((ChestTrackerModule.AggregatedItem)instance).nearestDistanceSqr;
                }

        private static String buildText70(ChestTrackerModule.AggregatedItem aggregatedItem) {
            return RecordSupport.toString(
                aggregatedItem,
                ChestTrackerModule.AggregatedItem.class,
                "key;representative;totalCount;chestCount;nearestChest;nearestDistanceSqr",
                "1:key\n1:representative\n1:totalCount\n1:chestCount\n1:nearestChest\n1:nearestDistanceSqr"
            );
        }

        private static int calcNum293(ChestTrackerModule.AggregatedItem aggregatedItem) {
            return RecordSupport.hashCode(
                aggregatedItem,
                ChestTrackerModule.AggregatedItem.class,
                "key;representative;totalCount;chestCount;nearestChest;nearestDistanceSqr",
                "1:key\n1:representative\n1:totalCount\n1:chestCount\n1:nearestChest\n1:nearestDistanceSqr"
            );
        }

        private static boolean evalCheck580(ChestTrackerModule.AggregatedItem aggregatedItem, Object obj) {
            return RecordSupport.equals(
                aggregatedItem,
                obj,
                ChestTrackerModule.AggregatedItem.class,
                "key;representative;totalCount;chestCount;nearestChest;nearestDistanceSqr",
                "1:key\n1:representative\n1:totalCount\n1:chestCount\n1:nearestChest\n1:nearestDistanceSqr"
            );
        }

        public static int chestCountImpl(Object instance) {
            return ((ChestTrackerModule.AggregatedItem)instance).chestCount;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck580((ChestTrackerModule.AggregatedItem)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum293((ChestTrackerModule.AggregatedItem)instance);
        }

        public static Object keyImpl(Object instance) {
            return ((ChestTrackerModule.AggregatedItem)instance).key;
        }

        public static Object nearestChestImpl(Object instance) {
            return ((ChestTrackerModule.AggregatedItem)instance).nearestChest;
        }

        public static Object representativeImpl(Object instance) {
            return ((ChestTrackerModule.AggregatedItem)instance).representative;
        }

        public static int totalCountImpl(Object instance) {
            return ((ChestTrackerModule.AggregatedItem)instance).totalCount;
        }
    }

    public static final class ItemKey {
        private final ItemStack itemStack5;
        private final int count747;

        public ItemKey(ItemStack stack) {
            this.itemStack5 = stack.copyWithCount(1);
            this.count747 = ItemStack.hashItemAndComponents(this.itemStack5);
        }

        public Identifier resolveIdentifier2() {
            return (Identifier)resolveObject72(this);
        }

        public String resolveLabel44() {
            return (String)resolveObject222(this);
        }

        @Override
        public boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        @Override
        public int hashCode() {
            return hashCodeImpl(this);
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            if (instance != obj) {
                boolean obj2 = obj instanceof ChestTrackerModule.ItemKey;
                if (!obj2) {
                    return false;
                }

                ItemStack obj3 = ((ChestTrackerModule.ItemKey)obj).itemStack5;
                return runStep74(instance, obj3);
            } else {
                return true;
            }
        }

        public static int hashCodeImpl(Object instance) {
            return ((ChestTrackerModule.ItemKey)instance).count747;
        }

        public static Object resolveObject222(Object obj) {
            return ((ChestTrackerModule.ItemKey)obj).itemStack5.getHoverName().getString();
        }

        public static Object resolveObject72(Object obj) {
            DefaultedRegistry item = BuiltInRegistries.ITEM;
            Item item2 = ((ChestTrackerModule.ItemKey)obj).itemStack5.getItem();
            return item.getKey(item2);
        }

        public static boolean runStep74(Object obj, Object obj2) {
            return obj2 != null && !((ItemStack)obj2).isEmpty() && ItemStack.isSameItemSameComponents(((ChestTrackerModule.ItemKey)obj).itemStack5, (ItemStack)obj2);
        }
    }

    public static final class StoredSlot {
        public final int count748;
        public final String label338;
        public ItemStack itemStack6;
        public RegistryAccess registryAccess1;

        public StoredSlot(int i, String str, ItemStack stack, RegistryAccess registryAccess) {
            this.count748 = i;
            this.label338 = str;
            this.itemStack6 = stack;
            this.registryAccess1 = registryAccess;
        }

        public ItemStack resolve(RegistryAccess registryAccess) {
            return (ItemStack)resolveImpl(this, registryAccess);
        }

        public static Object resolveImpl(Object instance, Object obj) {
            Object obj2 = instance;
            Object obj3 = obj;
            if (((ChestTrackerModule.StoredSlot)instance).itemStack6 != null
                && !((ChestTrackerModule.StoredSlot)instance).itemStack6.isEmpty()
                && ((ChestTrackerModule.StoredSlot)instance).registryAccess1 == obj) {
                return ((ChestTrackerModule.StoredSlot)instance).itemStack6;
            }

            if (((ChestTrackerModule.StoredSlot)instance).label338 != null && !((ChestTrackerModule.StoredSlot)instance).label338.isBlank() && obj != null) {
                ((ChestTrackerModule.StoredSlot)instance).registryAccess1 = (RegistryAccess)obj;

                try {
                    CompoundTag obj4 = TagParser.parseCompoundFully(((ChestTrackerModule.StoredSlot)obj2).label338);
                    Codec codec = ItemStack.CODEC;
                    NbtOps instance2 = NbtOps.INSTANCE;
                    RegistryOps registryOps = ((RegistryAccess)obj3).createSerializationContext(instance2);
                    DataResult dataResult = codec.parse(registryOps, obj4);
                    Optional opt = dataResult.result();
                    ItemStack empty = ItemStack.EMPTY;
                    Object obj5 = opt.orElse(empty);
                    ItemStack stack = (ItemStack)obj5;
                    ((ChestTrackerModule.StoredSlot)obj2).itemStack6 = stack;
                } catch (Throwable failure) {
                    if (!(failure instanceof Exception ex)) {
                        throw Exceptions.rethrow(failure);
                    }

                    ItemStack empty2 = ItemStack.EMPTY;
                    ((ChestTrackerModule.StoredSlot)instance).itemStack6 = empty2;
                }

                return ((ChestTrackerModule.StoredSlot)instance).itemStack6;
            } else {
                return ItemStack.EMPTY;
            }

        }

        public static boolean evalCheck110(Object obj, Object obj2) {
            Object obj3 = obj;
            Object obj4 = obj2;
            int i = ((List)obj).size();
            int i2 = ((List)obj2).size();
            if (i != i2) {
                return false;
            }

            int obj5 = 0;

            while (true) {
                int obj6 = ((List)obj3).size();
                if (obj5 >= obj6) {
                    return true;
                }

                Object obj7 = ((List)obj3).get(obj5);
                ChestTrackerModule.StoredSlot storedSlot = (ChestTrackerModule.StoredSlot)obj7;
                Object obj8 = ((List)obj4).get(obj5);
                ChestTrackerModule.StoredSlot storedSlot2 = (ChestTrackerModule.StoredSlot)obj8;
                int i3 = storedSlot.count748;
                int i4 = storedSlot2.count748;
                if (i3 != i4) {
                    break;
                }

                String obj9 = storedSlot.label338;
                String str = storedSlot2.label338;
                if (!Objects.equals(obj9, str)) {
                    break;
                }

                obj5++;
            }

            return false;
        }
    }

    public static final class Through {
        public static final Object state301;

        private Through() {
        }

        static {
            RenderType obj = ClientRenderTypes.glowCubeThrough();
            state301 = obj;
        }
    }

    public static final class TrackedChest {
        public final String label339;
        public final BlockPos blockPos8;
        public BlockPos blockPos9;
        public long stamp197;
        public List entries89;

        public TrackedChest(String str, BlockPos pos, BlockPos pos2, long l) {
            this.entries89 = new ArrayList();
            this.label339 = str;
            this.blockPos8 = pos;
            this.blockPos9 = pos2;
            this.stamp197 = l;
        }

        public static Object resolveObject253(Object obj, Object obj2) {
            BlockPos obj3 = ((ChestTrackerModule.TrackedChest)obj2).blockPos8;
            Object obj4 = resolveObject565(obj, obj3);
            if (((ChestTrackerModule.TrackedChest)obj2).blockPos9 != null) {
                BlockPos obj5 = ((ChestTrackerModule.TrackedChest)obj2).blockPos9;
                Object obj6 = resolveObject565(obj, obj5);
                obj4 = ((AABB)obj4).minmax((AABB)obj6);
            }

            return obj4;
        }

        public static Object resolveObject565(Object obj, Object obj2) {
            if (!((ClientLevel)obj).hasChunkAt((BlockPos)obj2)) {
                return new AABB(0.0625, 0.0, 0.0625, 0.9375, 0.875, 0.9375).move((BlockPos)obj2);
            }

            VoxelShape shape = ((ClientLevel)obj).getBlockState((BlockPos)obj2).getShape((BlockGetter)obj, (BlockPos)obj2);
            boolean empty = shape.isEmpty();
            AABB box;
            if (empty) {
                box = new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else {
                box = shape.bounds();
            }

            return box.move((BlockPos)obj2);
        }
    }
}
