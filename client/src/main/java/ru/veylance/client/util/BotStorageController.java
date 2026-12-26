package ru.veylance.client.util;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BotStorageController {
    private static final int count885 = 6;
    private static final long stamp269 = 6000L;
    private static final long stamp270 = 25000L;
    private static final long stamp271 = 1500L;
    private static final long stamp272 = 400L;
    private static final long stamp273 = 1500L;
    private static final long stamp274 = 100L;
    private BotStorageController.Loadout loadout = BotStorageController.Loadout.GLOWSTONE;
    private int stockIndex;
    private final ContainerTransferSession transfer;
    private final Map containersByName;
    private final MillisTimer stageTimer;
    private final MillisTimer rescanTimer;
    private final MillisTimer transferTimer;
    private boolean transferPending;
    private final ArrayDeque pendingClicks;
    private final MillisTimer clickTimer;
    private boolean stockTransferStarted;
    private boolean missingFlightModifier;
    private BotStorageController.Stage stage;
    private Object container;
    private boolean started;
    private final Set triedContainers;
    private boolean equipPending;
    private int equipAttempts;
    private int depositRuns;
    private Object destination;
    private Object targetPosition;
    private String status;
    private String failure;
    private String warning;

    public BotStorageController() {
        this.transfer = new ContainerTransferSession();
        this.containersByName = new HashMap();
        this.stageTimer = new MillisTimer();
        this.rescanTimer = new MillisTimer();
        this.transferTimer = new MillisTimer();
        this.pendingClicks = new ArrayDeque();
        this.clickTimer = new MillisTimer();
        this.stage = BotStorageController.Stage.done;
        this.triedContainers = new HashSet();
        this.status = "";
        this.failure = "";
        this.warning = "";
    }

    public void begin() {
        beginImpl(this);
    }

    public void cancel(Minecraft minecraft) {
        cancelImpl(this, minecraft);
    }

    public void onPacket(Minecraft minecraft, Packet packet) {
        onPacketImpl(this, minecraft, packet);
    }

    public boolean transferring() {
        return transferringImpl(this);
    }

    public boolean complete() {
        return completeImpl(this);
    }

    public int depositRuns() {
        return depositRunsImpl(this);
    }

    public Vec3 destination() {
        return (Vec3)destinationImpl(this);
    }

    public BlockPos target() {
        return (BlockPos)targetImpl(this);
    }

    public String status() {
        return (String)statusImpl(this);
    }

    public String failure() {
        return (String)failureImpl(this);
    }

    public boolean missingFlightModifier() {
        return missingFlightModifierImpl(this);
    }

    public String warning() {
        return (String)warningImpl(this);
    }

    public void tick(Minecraft minecraft, String lootChestName, String supplyChestName, int minimumDurability, int potionCount) {
        tickImpl(this, minecraft, lootChestName, supplyChestName, minimumDurability, potionCount);
    }

    public void tickLoadout(
        Minecraft minecraft, String lootChestName, String supplyChestName, int minimumDurability, int potionCount, BotStorageController.Loadout loadout
    ) {
        tickLoadoutImpl(this, minecraft, lootChestName, supplyChestName, minimumDurability, potionCount, loadout);
    }

    public static List splitStackClicks(int sourceSlot, int destinationSlot, int stackCount, int wanted) {
        return (List)splitStackClicksImpl(sourceSlot, destinationSlot, stackCount, wanted);
    }

    public static boolean nearby(Minecraft minecraft_arg, String lootChestName_arg, String supplyChestName_arg, double radius) {
        Object minecraft = minecraft_arg;
        Object lootChestName = lootChestName_arg;
        Object supplyChestName = supplyChestName_arg;
        if (((Minecraft)minecraft).level != null && ((Minecraft)minecraft).player != null) {
            Vec3 eyePosition = ((Minecraft)minecraft).player.getEyePosition();
            double d = radius * radius;
            boolean[] flags = new boolean[2];
            ClientLevel level = ((Minecraft)minecraft).level;
            List list = LoadedChunkIndex.blockEntities(((Minecraft)minecraft).level);
            BiConsumer biConsumer = resolveBiConsumer9((Minecraft)minecraft, eyePosition, d, (String)lootChestName, flags, (String)supplyChestName);
            ContainerSignScanner.scan(level, list, eyePosition, biConsumer);
            return flags[0] && flags[1];
        } else {
            return false;
        }
        }

    private static double lmb_rescan_2(Vec3 var0_arg, RandomizableContainerBlockEntity var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Vec3 vec = Vec3.atCenterOf(((RandomizableContainerBlockEntity)obj2).getBlockPos());
        return ((Vec3)obj).distanceToSqr(vec);
        }

    private static void lmb_rescan_0(Minecraft var0_arg, Map var1_arg, RandomizableContainerBlockEntity var2_arg, String var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        ClientLevel level = ((Minecraft)obj).level;
        BlockPos blockPos = ((RandomizableContainerBlockEntity)obj3).getBlockPos();
        if (level.getBlockEntity(blockPos) == obj3) {
            String obj5 = ((String)obj4).strip();
            Function func = resolveFunction2();
            Object obj6 = ((Map)obj2).computeIfAbsent(obj5, func);
            List list = (List)obj6;
            if (!list.contains(obj3)) {
                list.add(obj3);
            }
        }
        }

    private static List lmb_rescan_1(String var0_arg) {
        Object obj = var0_arg;
        return (List)(new ArrayList());
        }

    private static void lmb_nearby_0(Minecraft var0_arg, Vec3 var1_arg, double d, String var4_arg, boolean[] var5_arg, String var6_arg, RandomizableContainerBlockEntity var7_arg, String var8_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var4_arg;
        Object obj4 = var5_arg;
        Object obj5 = var6_arg;
        Object obj6 = var7_arg;
        Object obj7 = var8_arg;
        ClientLevel level = ((Minecraft)obj).level;
        BlockPos blockPos = ((RandomizableContainerBlockEntity)obj6).getBlockPos();
        if (level.getBlockEntity(blockPos) == obj6) {
            Vec3 obj8 = Vec3.atCenterOf(((RandomizableContainerBlockEntity)obj6).getBlockPos());
            double d2 = ((Vec3)obj2).distanceToSqr(obj8);
            int i = d2 != d ? (!Double.isNaN(d2) && !Double.isNaN(d) ? Double.compare(d2, d) : -1) : 0;
            if (i <= 0) {
                String obj9 = ((String)obj7).strip();
                if (obj9.equals(obj3)) {
                    ((boolean[])obj4)[0] = true;
                }

                if (obj9.equals(obj5)) {
                    ((boolean[])obj4)[1] = true;
                }

                return;
            }
        }
        }

    private static void lmb_equip_0(Minecraft var0_arg, int i, LocalPlayer var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        ContainerInput pickup = ContainerInput.PICKUP;
        InventoryTransactions.click((Minecraft)obj, i, 0, pickup);
        ContainerInput pickup2 = ContainerInput.PICKUP;
        InventoryTransactions.click((Minecraft)obj, 6, 0, pickup2);
        if (!((LocalPlayer)obj2).inventoryMenu.getCarried().isEmpty()) {
            ContainerInput pickup3 = ContainerInput.PICKUP;
            InventoryTransactions.click((Minecraft)obj, i, 0, pickup3);
        }
        }

    private void lmb_take_stock_0(BotStorageController.Stock var1_arg, String var2_arg, Minecraft var3_arg, LocalPlayer var4_arg, AbstractContainerMenu var5_arg, int i) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = var4_arg;
        Object obj6 = var5_arg;
        Object nameResult = BotStorageController.Stock.nameImpl(obj2);
        String status = ("Беру " + nameResult + " из «" + obj3 + "»");
        ((BotStorageController)obj).status = status;
        if (!((BotStorageController)obj).pendingClicks.isEmpty()) {
            if (MillisTimer.hasElapsedImpl(((BotStorageController)obj).clickTimer, 100L)) {
                Object obj7 = ((BotStorageController)obj).pendingClicks.poll();
                int[] ints = (int[])obj7;
                MultiPlayerGameMode gameMode = ((Minecraft)obj4).gameMode;
                int containerId = ((AbstractContainerMenu)obj6).containerId;
                int i2 = ints[0];
                int i3 = ints[1];
                ContainerInput pickup = ContainerInput.PICKUP;
                gameMode.handleContainerInput(containerId, i2, i3, pickup, (Player)obj5);
                MillisTimer.resetImpl(((BotStorageController)obj).clickTimer);
                if (((BotStorageController)obj).pendingClicks.isEmpty()) {
                    ((BotStorageController)obj).transferPending = true;
                    MillisTimer.resetImpl(((BotStorageController)obj).transferTimer);
                }
            }
        } else {
            if (((BotStorageController)obj).transferPending) {
                if (!MillisTimer.hasElapsedImpl(((BotStorageController)obj).transferTimer, 400L)) {
                    return;
                }

                if (!((AbstractContainerMenu)obj6).getCarried().isEmpty()) {
                    if (MillisTimer.hasElapsedImpl(((BotStorageController)obj).transferTimer, 1500L)) {
                        Object nameResult2 = BotStorageController.Stock.nameImpl(obj2);
                        String failure = ("Сервер не подтвердил перенос: " + nameResult2);
                        ((BotStorageController)obj).failure = failure;
                    }

                    return;
                }

                ((BotStorageController)obj).transferPending = false;
            }

            int obj8 = ((AbstractContainerMenu)obj6).slots.size();
            Object itemResult = BotStorageController.Stock.itemImpl(obj2);
            int countItemsResult = countItemsImpl(obj6, i, obj8, itemResult);
            int wantedResult = BotStorageController.Stock.wantedImpl(obj2);
            if (countItemsResult >= wantedResult) {
                ContainerTransferSession.closeImpl(((BotStorageController)obj).transfer, obj4);
                nextStockImpl(obj);
            } else {
                Object itemResult2 = BotStorageController.Stock.itemImpl(obj2);
                int findSlotResult = findSlotImpl(obj6, 0, i, itemResult2);
                if (findSlotResult < 0) {
                    execStep753(obj, obj4);
                } else {
                    int obj9 = ((AbstractContainerMenu)obj6).slots.size();
                    int i4 = GlowstoneInventory.computeIndex122((AbstractContainerMenu)obj6, i, obj9);
                    if (i4 < 0) {
                        if (BotStorageController.Stock.requiredImpl(obj2) && countItemsResult == 0) {
                            Object nameResult3 = BotStorageController.Stock.nameImpl(obj2);
                            String failure2 = ("Нет свободного слота, чтобы взять: " + nameResult3);
                            ((BotStorageController)obj).failure = failure2;
                        } else {
                            Object nameResult4 = BotStorageController.Stock.nameImpl(obj2);
                            String warning = ("Нет места для: " + nameResult4 + ", взято " + countItemsResult);
                            ((BotStorageController)obj).warning = warning;
                            ContainerTransferSession.closeImpl(((BotStorageController)obj).transfer, obj4);
                            nextStockImpl(obj);
                        }
                    } else {
                        int obj10 = BotStorageController.Stock.wantedImpl(obj2) - countItemsResult;
                        int count = ((AbstractContainerMenu)obj6).getSlot(findSlotResult).getItem().getCount();
                        ((BotStorageController)obj).stockTransferStarted = true;
                        if (count <= obj10) {
                            ContainerTransferSession.quickMoveImpl(((BotStorageController)obj).transfer, obj4, findSlotResult);
                        } else {
                            ArrayDeque pendingClicks = ((BotStorageController)obj).pendingClicks;
                            Object splitStackClicksResult = splitStackClicksImpl(findSlotResult, i4, count, obj10);
                            pendingClicks.addAll((Collection)splitStackClicksResult);
                            MillisTimer.resetImpl(((BotStorageController)obj).clickTimer);
                            Object obj11 = ((BotStorageController)obj).pendingClicks.poll();
                            int[] ints2 = (int[])obj11;
                            MultiPlayerGameMode gameMode2 = ((Minecraft)obj4).gameMode;
                            int containerId2 = ((AbstractContainerMenu)obj6).containerId;
                            int i5 = ints2[0];
                            int i6 = ints2[1];
                            ContainerInput pickup2 = ContainerInput.PICKUP;
                            gameMode2.handleContainerInput(containerId2, i5, i6, pickup2, (Player)obj5);
                        }
                    }
                }
            }
        }
        }

    private void lmb_take_modifier_0(String var1_arg, Minecraft var2_arg, LocalPlayer var3_arg, AbstractContainerMenu var4_arg, int i) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = var4_arg;
        String status = ("Беру модификатор полёта из «" + obj2 + "»");
        ((BotStorageController)obj).status = status;
        if (((BotStorageController)obj).transferPending) {
            if (MillisTimer.hasElapsedImpl(((BotStorageController)obj).transferTimer, 400L)) {
                int obj6 = ((AbstractContainerMenu)obj5).slots.size();
                if (GlowstoneInventory.computeIndex127((AbstractContainerMenu)obj5, i, obj6) > 0 && ((AbstractContainerMenu)obj5).getCarried().isEmpty()) {
                    ContainerTransferSession.closeImpl(((BotStorageController)obj).transfer, obj3);
                    BotStorageController.Stage take_fire = BotStorageController.Stage.take_fire;
                    enterStageImpl(obj, take_fire);
                    return;
                }

                if (MillisTimer.hasElapsedImpl(((BotStorageController)obj).transferTimer, 1500L)) {
                    ((BotStorageController)obj).failure = "Сервер не подтвердил перенос модификатора полёта";
                }
            }
        } else {
            int obj7 = ((AbstractContainerMenu)obj5).slots.size();
            if (GlowstoneInventory.computeIndex127((AbstractContainerMenu)obj5, i, obj7) > 0) {
                ContainerTransferSession.closeImpl(((BotStorageController)obj).transfer, obj3);
                BotStorageController.Stage take_fire2 = BotStorageController.Stage.take_fire;
                enterStageImpl(obj, take_fire2);
            } else {
                Predicate obj8 = resolvePredicate123();
                int findSlotResult = findSlotImpl(obj5, 0, i, obj8);
                if (findSlotResult < 0) {
                    execStep753(obj, obj3);
                } else {
                    int obj9 = ((AbstractContainerMenu)obj5).slots.size();
                    int i2 = GlowstoneInventory.computeIndex122((AbstractContainerMenu)obj5, i, obj9);
                    if (i2 < 0) {
                        ((BotStorageController)obj).failure = "Нет свободного слота, чтобы взять модификатор полёта";
                    } else if (((AbstractContainerMenu)obj5).getSlot(findSlotResult).getItem().getCount() == 1) {
                        ContainerTransferSession.quickMoveImpl(((BotStorageController)obj).transfer, obj3, findSlotResult);
                    } else {
                        MultiPlayerGameMode gameMode = ((Minecraft)obj3).gameMode;
                        int containerId = ((AbstractContainerMenu)obj5).containerId;
                        ContainerInput pickup = ContainerInput.PICKUP;
                        gameMode.handleContainerInput(containerId, findSlotResult, 0, pickup, (Player)obj4);
                        MultiPlayerGameMode gameMode2 = ((Minecraft)obj3).gameMode;
                        int containerId2 = ((AbstractContainerMenu)obj5).containerId;
                        ContainerInput pickup2 = ContainerInput.PICKUP;
                        gameMode2.handleContainerInput(containerId2, i2, 1, pickup2, (Player)obj4);
                        MultiPlayerGameMode gameMode3 = ((Minecraft)obj3).gameMode;
                        int containerId3 = ((AbstractContainerMenu)obj5).containerId;
                        ContainerInput pickup3 = ContainerInput.PICKUP;
                        gameMode3.handleContainerInput(containerId3, findSlotResult, 0, pickup3, (Player)obj4);
                        ((BotStorageController)obj).transferPending = true;
                        MillisTimer.resetImpl(((BotStorageController)obj).transferTimer);
                    }
                }
            }
        }
        }

    private void lmb_tick_4(String var1_arg, int i, Minecraft var3_arg, AbstractContainerMenu var4_arg, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var3_arg;
        Object obj4 = var4_arg;
        String status = ("Возвращаю изношенные элитры в «" + obj2 + "»");
        ((BotStorageController)obj).status = status;
        int i3 = ((AbstractContainerMenu)obj4).slots.size();
        Predicate pred = resolvePredicate27(i);
        int findSlotResult = findSlotImpl(obj4, i2, i3, pred);
        if (findSlotResult < 0) {
            ContainerTransferSession.closeImpl(((BotStorageController)obj).transfer, obj3);
            BotStorageController.Stage done = BotStorageController.Stage.done;
            enterStageImpl(obj, done);
        } else {
            ItemStack item = ((AbstractContainerMenu)obj4).getSlot(findSlotResult).getItem();
            if (!evalCheck256(obj4, i2, item)) {
                String warning = ("Сундук «" + obj2 + "» заполнен, изношенные элитры остались в инвентаре");
                ((BotStorageController)obj).warning = warning;
                ContainerTransferSession.closeImpl(((BotStorageController)obj).transfer, obj3);
                BotStorageController.Stage done2 = BotStorageController.Stage.done;
                enterStageImpl(obj, done2);
            } else {
                ContainerTransferSession.quickMoveImpl(((BotStorageController)obj).transfer, obj3, findSlotResult);
            }
        }
        }

    private static boolean lmb_tick_5(int i, ItemStack var1_arg) {
        Object obj = var1_arg;
        return GlowstoneInventory.check169((ItemStack)obj, i);
        }

    private static boolean lmb_tick_3(int i, ItemStack var1_arg) {
        Object obj = var1_arg;
        return GlowstoneInventory.check169((ItemStack)obj, i);
        }

    private void lmb_tick_2(String var1_arg, int i, Minecraft var3_arg, AbstractContainerMenu var4_arg, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var3_arg;
        Object obj4 = var4_arg;
        String status = ("Беру зелья огнестойкости из «" + obj2 + "»");
        ((BotStorageController)obj).status = status;
        int i3 = ((AbstractContainerMenu)obj4).slots.size();
        if (GlowstoneInventory.computeIndex123((AbstractContainerMenu)obj4, i2, i3) >= i) {
            ContainerTransferSession.closeImpl(((BotStorageController)obj).transfer, obj3);
            BotStorageController.Stage take_stock = BotStorageController.Stage.take_stock;
            enterStageImpl(obj, take_stock);
        } else {
            Predicate obj5 = resolvePredicate28();
            int findSlotResult = findSlotImpl(obj4, 0, i2, obj5);
            if (findSlotResult < 0) {
                execStep753(obj, obj3);
            } else {
                int obj6 = ((AbstractContainerMenu)obj4).slots.size();
                if (GlowstoneInventory.computeIndex122((AbstractContainerMenu)obj4, i2, obj6) < 0) {
                    int obj7 = ((AbstractContainerMenu)obj4).slots.size();
                    int i4 = GlowstoneInventory.computeIndex123((AbstractContainerMenu)obj4, i2, obj7);
                    String warning = ("Нет места для зелий огнестойкости, взято " + i4);
                    ((BotStorageController)obj).warning = warning;
                    ContainerTransferSession.closeImpl(((BotStorageController)obj).transfer, obj3);
                    BotStorageController.Stage take_stock2 = BotStorageController.Stage.take_stock;
                    enterStageImpl(obj, take_stock2);
                } else {
                    ContainerTransferSession.quickMoveImpl(((BotStorageController)obj).transfer, obj3, findSlotResult);
                }
            }
        }
        }

    private void lmb_tick_1(String var1_arg, int i, Minecraft var3_arg, LocalPlayer var4_arg, AbstractContainerMenu var5_arg, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var3_arg;
        Object obj4 = var4_arg;
        Object obj5 = var5_arg;
        String status = ("Беру элитры из «" + obj2 + "»");
        ((BotStorageController)obj).status = status;
        int i3 = calcNum159(obj5, 0, i2, i);
        if (i3 < 0) {
            execStep753(obj, obj3);
        } else if (((LocalPlayer)obj4).getInventory().getFreeSlot() < 0) {
            ((BotStorageController)obj).failure = "Нет свободного слота, чтобы взять элитры";
        } else {
            ContainerTransferSession.quickMoveImpl(((BotStorageController)obj).transfer, obj3, i3);
        }
        }

    private void lmb_tick_0(String var1_arg, Minecraft var2_arg, AbstractContainerMenu var3_arg, int i) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = obj;
        Object obj6 = obj4;
        Object loot_nameResult = BotStorageController.Loadout.loot_nameImpl(((BotStorageController)obj).loadout);
        String status = ("Складываю " + loot_nameResult + " в «" + obj2 + "»");
        ((BotStorageController)obj).status = status;
        int i2 = i;

        while (true) {
            int obj7 = ((AbstractContainerMenu)obj6).slots.size();
            if (i2 >= obj7) {
                ContainerTransferSession.closeImpl(((BotStorageController)obj5).transfer, obj3);
                int depositRuns = ((BotStorageController)obj5).depositRuns + 1;
                ((BotStorageController)obj5).depositRuns = depositRuns;
                BotStorageController.Stage take_elytra = BotStorageController.Stage.take_elytra;
                enterStageImpl(obj5, take_elytra);
                return;
            }

            ItemStack item = ((AbstractContainerMenu)obj6).getSlot(i2).getItem();
            if (((Predicate)BotStorageController.Loadout.lootImpl(((BotStorageController)obj5).loadout)).test(item)) {
                if (!evalCheck256(obj6, i, item)) {
                    execStep753(obj5, obj3);
                    return;
                }

                ContainerTransferSession.quickMoveImpl(((BotStorageController)obj5).transfer, obj3, i2);
                return;
            }

            i2++;
        }
        }

    private static BotStorageController.MenuWork resolveMenuWork5(BotStorageController botStorageController, String str, Minecraft mc) {
        return makeReturn396(botStorageController, str, mc);
    }

    private static BotStorageController.MenuWork resolveMenuWork6(BotStorageController botStorageController, String str, int i, Minecraft mc, LocalPlayer player) {
        return makeReturn397(botStorageController, str, i, mc, player);
    }

    private static BotStorageController.MenuWork resolveMenuWork3(BotStorageController botStorageController, String str, int i, Minecraft mc) {
        return makeReturn398(botStorageController, str, i, mc);
    }

    private static Predicate<ItemStack> resolvePredicate230(int i) {
        return makeReturn399(i);
    }

    private static BotStorageController.MenuWork resolveMenuWork4(BotStorageController botStorageController, String str, int i, Minecraft mc) {
        return makeReturn400(botStorageController, str, i, mc);
    }

    private static BotStorageController.MenuWork resolveMenuWork2(BotStorageController botStorageController, String str, Minecraft mc, LocalPlayer player) {
        return makeReturn401(botStorageController, str, mc, player);
    }

    private static BotStorageController.MenuWork resolveMenuWork(BotStorageController botStorageController, BotStorageController.Stock stock, String str, Minecraft mc, LocalPlayer player) {
        return makeReturn402(botStorageController, stock, str, mc, player);
    }

    private static Runnable resolveRunnable169(Minecraft mc, int i, LocalPlayer player) {
        return makeReturn403(mc, i, player);
    }

    private static BiConsumer<RandomizableContainerBlockEntity, String> resolveBiConsumer9(Minecraft mc, Vec3 vec, double d, String str, boolean[] flags, String str2) {
        return makeReturn404(mc, vec, d, str, flags, str2);
    }

    private static BiConsumer<RandomizableContainerBlockEntity, String> resolveBiConsumer13(Minecraft mc, Map map) {
        return makeReturn405(mc, map);
    }

    private static ToDoubleFunction resolveToDoubleFunction34(Vec3 vec) {
        return makeReturn406(vec);
    }

    private static Function<String, List> resolveFunction2() {
        return BotStorageController.FunctionHandler6.INSTANCE;
    }

    private static Predicate<ItemStack> resolvePredicate123() {
        return BotStorageController.PredicateHandler7.INSTANCE;
    }

    private static Predicate<ItemStack> resolvePredicate27(int i) {
        return makeReturn407(i);
    }

    private static Predicate<ItemStack> resolvePredicate28() {
        return BotStorageController.PredicateHandler9.INSTANCE;
    }

    public static void cancelImpl(Object instance, Object minecraft) {
        ContainerTransferSession.resetImpl(((BotStorageController)instance).transfer, minecraft);
        ((BotStorageController)instance).started = false;
        ((BotStorageController)instance).container = null;
        ((BotStorageController)instance).destination = null;
        ((BotStorageController)instance).targetPosition = null;
    }

    public static boolean completeImpl(Object instance) {
        if (!((BotStorageController)instance).started) {
            return false;
        }

        BotStorageController.Stage stage = ((BotStorageController)instance).stage;
        BotStorageController.Stage done = BotStorageController.Stage.done;
        return stage == done;
    }

    public static Object statusImpl(Object instance) {
        return ((BotStorageController)instance).status;
    }

    public static void tickImpl(Object instance, Object minecraft, Object lootChestName, Object supplyChestName, int minimumDurability, int potionCount) {
        BotStorageController.Loadout glowstone = BotStorageController.Loadout.GLOWSTONE;
        tickLoadoutImpl(instance, minecraft, lootChestName, supplyChestName, minimumDurability, potionCount, glowstone);
    }

    public static boolean transferringImpl(Object instance) {
        return ((BotStorageController)instance).started && ContainerTransferSession.activeImpl(((BotStorageController)instance).transfer);
    }

    public static void beginImpl(Object instance) {
        BotStorageController.Stage deposit = BotStorageController.Stage.deposit;
        ((BotStorageController)instance).stage = deposit;
        ((BotStorageController)instance).stockIndex = 0;
        ((BotStorageController)instance).started = true;
        ((BotStorageController)instance).triedContainers.clear();
        ((BotStorageController)instance).equipPending = false;
        ((BotStorageController)instance).equipAttempts = 0;
        ((BotStorageController)instance).missingFlightModifier = false;
        ((BotStorageController)instance).failure = "";
        ((BotStorageController)instance).warning = "";
        ((BotStorageController)instance).containersByName.clear();
        MillisTimer.resetImpl(((BotStorageController)instance).stageTimer);
        MillisTimer.setElapsedMillisImpl(((BotStorageController)instance).rescanTimer, 1000L);
    }

    public static int depositRunsImpl(Object instance) {
        return ((BotStorageController)instance).depositRuns;
    }

    public static Object destinationImpl(Object instance) {
        return ((BotStorageController)instance).destination;
    }

    public static Object failureImpl(Object instance) {
        return ((BotStorageController)instance).failure;
    }

    public static boolean missingFlightModifierImpl(Object instance) {
        return ((BotStorageController)instance).missingFlightModifier;
    }

    public static Object warningImpl(Object instance) {
        return ((BotStorageController)instance).warning;
    }

    public static void onPacketImpl(Object instance, Object minecraft, Object packet) {
        ContainerTransferSession.onPacketImpl(((BotStorageController)instance).transfer, minecraft, packet);
    }

    public static Object targetImpl(Object instance) {
        return ((BotStorageController)instance).targetPosition;
    }

    public static Object splitStackClicksImpl(int sourceSlot, int destinationSlot, int stackCount, int wanted) {
        int obj = sourceSlot;
        int i = destinationSlot;
        int i2 = stackCount;
        int i3 = wanted;
        ArrayList list = new ArrayList();
        int[] ints = new int[]{sourceSlot, 0};
        list.add(ints);
        int i4 = stackCount - wanted;
        if (wanted <= i4) {
            for (int i5 = 0; i5 < i3; i5++) {
                int[] obj2 = new int[]{i, 1};
                list.add(obj2);
            }

            int[] obj3 = new int[]{sourceSlot, 0};
            list.add(obj3);
        } else {
            int obj4 = 0;

            while (true) {
                int obj5 = i2 - i3;
                if (obj4 >= obj5) {
                    int[] obj7 = new int[]{destinationSlot, 0};
                    list.add(obj7);
                    break;
                }

                int[] obj6 = new int[]{obj, 1};
                list.add(obj6);
                obj4++;
            }
        }

        return list;
    }

    public static void tickLoadoutImpl(
        Object instance, Object minecraft, Object lootChestName, Object supplyChestName, int minimumDurability, int potionCount, Object obj
    ) {
        LocalPlayer player = ((Minecraft)minecraft).player;
        ((BotStorageController)instance).loadout = (BotStorageController.Loadout)obj;
        ((BotStorageController)instance).destination = null;
        ((BotStorageController)instance).targetPosition = null;
        ContainerTransferSession.tickImpl(((BotStorageController)instance).transfer, minecraft);
        if (!((String)ContainerTransferSession.failureImpl(((BotStorageController)instance).transfer)).isEmpty()) {
            Object failure = ContainerTransferSession.failureImpl(((BotStorageController)instance).transfer);
            ((BotStorageController)instance).failure = (String)failure;
        } else {
            if (MillisTimer.pollImpl(((BotStorageController)instance).rescanTimer, 250L)) {
                execStep907(instance, minecraft);
            }

            int obj2 = ((BotStorageController)instance).stage.ordinal();
            switch (obj2) {
                case 0:
                    if (!ContainerTransferSession.activeImpl(((BotStorageController)instance).transfer)) {
                        InventoryMenu inventoryMenu = player.inventoryMenu;
                        Object lootResult = BotStorageController.Loadout.lootImpl(((BotStorageController)instance).loadout);
                        if (countItemsImpl(inventoryMenu, 9, 45, lootResult) == 0) {
                            BotStorageController.Stage take_elytra = BotStorageController.Stage.take_elytra;
                            enterStageImpl(instance, take_elytra);
                            return;
                        }
                    }

                    BotStorageController.MenuWork obj3 = resolveMenuWork5((BotStorageController)instance, (String)lootChestName, (Minecraft)minecraft);
                    execStep888(instance, minecraft, lootChestName, obj3);
                    break;
                case 1:
                    EquipmentSlot chest = EquipmentSlot.CHEST;
                    if (GlowstoneInventory.check166(player.getItemBySlot(chest), minimumDurability)) {
                        BotStorageController.Stage take_modifier = BotStorageController.Stage.take_modifier;
                        enterStageImpl(instance, take_modifier);
                        return;
                    }

                    if (calcNum159(player.inventoryMenu, 9, 45, minimumDurability) >= 0) {
                        ContainerTransferSession.closeImpl(((BotStorageController)instance).transfer, minecraft);
                        BotStorageController.Stage equip = BotStorageController.Stage.equip;
                        enterStageImpl(instance, equip);
                        return;
                    }

                    BotStorageController.MenuWork obj4 = resolveMenuWork6(
                        (BotStorageController)instance, (String)supplyChestName, minimumDurability, (Minecraft)minecraft, player
                    );
                    execStep888(instance, minecraft, supplyChestName, obj4);
                    break;
                case 2:
                    execStep373(instance, minecraft, player, minimumDurability);
                    break;
                case 3:
                    execStep688(instance, minecraft, player, supplyChestName);
                    break;
                case 4:
                    if (!ContainerTransferSession.activeImpl(((BotStorageController)instance).transfer)
                        && FireResistanceController.potions(player) >= potionCount) {
                        BotStorageController.Stage take_stock = BotStorageController.Stage.take_stock;
                        enterStageImpl(instance, take_stock);
                        return;
                    }

                    BotStorageController.MenuWork obj5 = resolveMenuWork3((BotStorageController)instance, (String)supplyChestName, potionCount, (Minecraft)minecraft);
                    execStep888(instance, minecraft, supplyChestName, obj5);
                    break;
                case 5:
                    execStep576(instance, minecraft, player, supplyChestName);
                    break;
                case 6:
                    if (!ContainerTransferSession.activeImpl(((BotStorageController)instance).transfer)) {
                        InventoryMenu inventoryMenu2 = player.inventoryMenu;
                        Predicate pred = resolvePredicate230(minimumDurability);
                        if (findSlotImpl(inventoryMenu2, 9, 45, pred) < 0) {
                            BotStorageController.Stage done = BotStorageController.Stage.done;
                            enterStageImpl(instance, done);
                            return;
                        }
                    }

                    BotStorageController.MenuWork obj6 = resolveMenuWork4((BotStorageController)instance, (String)supplyChestName, minimumDurability, (Minecraft)minecraft);
                    execStep888(instance, minecraft, supplyChestName, obj6);
                    break;
                case 7:
                    ((BotStorageController)instance).status = "Стеш обслужен";
            }
        }
    }

    public static void execStep373(Object obj, Object obj2, Object obj3, int i) {
        ((BotStorageController)obj).status = "Надеваю элитры";
        EquipmentSlot chest = EquipmentSlot.CHEST;
        if (GlowstoneInventory.check166(((LocalPlayer)obj3).getItemBySlot(chest), i)) {
            BotStorageController.Stage take_modifier = BotStorageController.Stage.take_modifier;
            enterStageImpl(obj, take_modifier);
        } else if (((BotStorageController)obj).equipPending) {
            if (MillisTimer.hasElapsedImpl(((BotStorageController)obj).stageTimer, 1500L)) {
                int equipAttempts = ((BotStorageController)obj).equipAttempts + 1;
                ((BotStorageController)obj).equipAttempts = equipAttempts;
                if (equipAttempts >= 5) {
                    ((BotStorageController)obj).failure = "Сервер не подтвердил надевание элитр";
                } else {
                    ((BotStorageController)obj).equipPending = false;
                    MillisTimer.resetImpl(((BotStorageController)obj).stageTimer);
                }
            }
        } else {
            MillisTimer stageTimer = ((BotStorageController)obj).stageTimer;
            int equipAttempts2 = ((BotStorageController)obj).equipAttempts;
            long l;
            if (equipAttempts2 == 0) {
                l = 0L;
            } else {
                l = 400L;
            }

            if (MillisTimer.hasElapsedImpl(stageTimer, l)) {
                int obj4 = calcNum159(((LocalPlayer)obj3).inventoryMenu, 9, 45, i);
                if (obj4 < 0) {
                    BotStorageController.Stage take_elytra = BotStorageController.Stage.take_elytra;
                    enterStageImpl(obj, take_elytra);
                } else {
                    AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
                    InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
                    if (containerMenu != inventoryMenu) {
                        ((LocalPlayer)obj3).closeContainer();
                    }

                    Runnable obj5 = resolveRunnable169((Minecraft)obj2, obj4, (LocalPlayer)obj3);
                    if (InventoryTransactions.run((Minecraft)obj2, obj5)) {
                        ((BotStorageController)obj).equipPending = true;
                        MillisTimer.resetImpl(((BotStorageController)obj).stageTimer);
                    }
                }
            }
        }
    }

    public static void execStep576(Object obj, Object obj2, Object obj3, Object obj4) {
        BotStorageController.Stock obj6;
        label27: {
            int stockIndex = ((BotStorageController)obj).stockIndex;
            int i = ((List)BotStorageController.Loadout.stockImpl(((BotStorageController)obj).loadout)).size();
            if (stockIndex >= i) {
                ContainerTransferSession.closeImpl(((BotStorageController)obj).transfer, obj2);
                BotStorageController.Stage return_worn = BotStorageController.Stage.return_worn;
                enterStageImpl(obj, return_worn);
            } else {
                Object stockResult = BotStorageController.Loadout.stockImpl(((BotStorageController)obj).loadout);
                int stockIndex2 = ((BotStorageController)obj).stockIndex;
                Object obj5 = ((List)stockResult).get(stockIndex2);
                obj6 = (BotStorageController.Stock)obj5;
                if (ContainerTransferSession.activeImpl(((BotStorageController)obj).transfer)) {
                    break label27;
                }

                InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
                Object itemResult = BotStorageController.Stock.itemImpl(obj6);
                int countItemsResult = countItemsImpl(inventoryMenu, 9, 45, itemResult);
                int wantedResult = BotStorageController.Stock.wantedImpl(obj6);
                if (countItemsResult < wantedResult
                    && (!BotStorageController.Stock.when_outImpl(obj6) || countItemsResult <= 0 || ((BotStorageController)obj).stockTransferStarted)) {
                    break label27;
                }

                nextStockImpl(obj);
            }

            return;
        }

        BotStorageController.MenuWork obj7 = resolveMenuWork((BotStorageController)obj, obj6, (String)obj4, (Minecraft)obj2, (LocalPlayer)obj3);
        execStep888(obj, obj2, obj4, obj7);
    }

    public static boolean evalCheck256(Object obj, int i, Object obj2) {
        Object obj3 = obj;
        int i2 = i;
        Object obj4 = obj2;
        int i3 = 0;

        while (true) {
            if (i3 >= i2) {
                return false;
            }

            ItemStack item = ((AbstractContainerMenu)obj3).getSlot(i3).getItem();
            if (item.isEmpty()) {
                break;
            }

            if (ItemStack.isSameItemSameComponents(item, (ItemStack)obj4)) {
                int count = item.getCount();
                int maxStackSize = ((AbstractContainerMenu)obj3).getSlot(i3).getMaxStackSize((ItemStack)obj4);
                if (count < maxStackSize) {
                    break;
                }
            }

            i3++;
        }

        return true;
    }

    public static void enterStageImpl(Object instance, Object stage) {
        ((BotStorageController)instance).stage = (BotStorageController.Stage)stage;
        MillisTimer.resetImpl(((BotStorageController)instance).stageTimer);
        ((BotStorageController)instance).triedContainers.clear();
        ((BotStorageController)instance).container = null;
        ((BotStorageController)instance).equipPending = false;
        ((BotStorageController)instance).equipAttempts = 0;
        ((BotStorageController)instance).transferPending = false;
        ((BotStorageController)instance).pendingClicks.clear();
        ((BotStorageController)instance).stockTransferStarted = false;
    }

    public static void execStep688(Object obj, Object obj2, Object obj3, Object obj4) {
        if (!ContainerTransferSession.activeImpl(((BotStorageController)obj).transfer) && GlowstoneInventory.computeIndex127(((LocalPlayer)obj3).inventoryMenu, 9, 45) > 0) {
            BotStorageController.Stage take_fire = BotStorageController.Stage.take_fire;
            enterStageImpl(obj, take_fire);
        } else {
            BotStorageController.MenuWork obj5 = resolveMenuWork2((BotStorageController)obj, (String)obj4, (Minecraft)obj2, (LocalPlayer)obj3);
            execStep888(obj, obj2, obj4, obj5);
        }
    }

    public static void execStep753(Object obj, Object obj2) {
        if (((BotStorageController)obj).container != null) {
            Set triedContainers = ((BotStorageController)obj).triedContainers;
            BlockPos blockPos = ((RandomizableContainerBlockEntity)((BotStorageController)obj).container).getBlockPos();
            triedContainers.add(blockPos);
        }

        ContainerTransferSession.closeImpl(((BotStorageController)obj).transfer, obj2);
        ((BotStorageController)obj).container = null;
        MillisTimer.resetImpl(((BotStorageController)obj).stageTimer);
    }

    public static int findSlotImpl(Object menu, int startSlot, int endSlot, Object predicate) {
        Object obj = menu;
        int i = startSlot;
        int i2 = endSlot;
        Object obj2 = predicate;

        while (i < i2) {
            ItemStack item = ((AbstractContainerMenu)obj).getSlot(i).getItem();
            if (((Predicate)obj2).test(item)) {
                return i;
            }

            i++;
        }

        return -1;
    }

    public static int calcNum159(Object obj, int i, int i2, int i3) {
        Object obj2 = obj;
        int i4 = i;
        int i5 = i2;
        int i6 = i3;
        int i7 = -1;
        int i8 = -1;

        while (i4 < i5) {
            ItemStack item = ((AbstractContainerMenu)obj2).getSlot(i4).getItem();
            if (GlowstoneInventory.check166(item, i6)) {
                int obj3 = GlowstoneInventory.computeIndex128(item);
                if (obj3 > i8) {
                    i8 = obj3;
                    i7 = i4;
                }
            }

            i4++;
        }

        return i7;
    }

    public static void execStep888(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj;
        LocalPlayer player2 = ((Minecraft)obj2).player;
        Map containersByName = ((BotStorageController)obj).containersByName;
        List list = List.of();
        Object orDefault = containersByName.getOrDefault(obj3, list);
        List list2 = (List)orDefault;
        Object container;
        if (ContainerTransferSession.activeImpl(((BotStorageController)obj).transfer) && ((BotStorageController)obj).container != null) {
            container = ((BotStorageController)obj).container;
        } else {
            container = null;
        }

        if (container == null) {
            for (Object obj6 : list2) {
                RandomizableContainerBlockEntity obj7 = (RandomizableContainerBlockEntity)obj6;
                Set triedContainers = ((BotStorageController)obj5).triedContainers;
                BlockPos blockPos = obj7.getBlockPos();
                if (!triedContainers.contains(blockPos)) {
                    container = obj7;
                    break;
                }
            }
        }

        if (container == null && !list2.isEmpty()) {
            execStep404(obj5, obj2, obj3);
        } else {
            if (container != null) {
                ClientLevel level = ((Minecraft)obj2).level;
                BlockPos blockPos2 = ((RandomizableContainerBlockEntity)container).getBlockPos();
                if (level.getBlockEntity(blockPos2) == container) {
                    ClientLevel level2 = ((Minecraft)obj2).level;
                    Vec3 eyePosition = player2.getEyePosition();
                    BlockPos targetPosition = ContainerSignScanner.nearestContainerHalf(level2, (RandomizableContainerBlockEntity)container, eyePosition);
                    double d = BlockInteractionPosition.cappedReach((Minecraft)obj2);
                    BlockState blockState = ((Minecraft)obj2).level.getBlockState(targetPosition);
                    ClientLevel level3 = ((Minecraft)obj2).level;
                    VoxelShape shape = blockState.getShape(level3, targetPosition);
                    boolean empty = shape.isEmpty();
                    AABB box;
                    if (empty) {
                        box = new AABB(targetPosition);
                    } else {
                        box = shape.bounds().move(targetPosition);
                    }

                    AABB obj8 = box.deflate(0.05);
                    Vec3 eyePosition2 = player2.getEyePosition();
                    Vec3 vec = InteractionPositionCandidates.closestPoint(obj8, eyePosition2);
                    if (!ContainerTransferSession.activeImpl(((BotStorageController)obj5).transfer)) {
                        Vec3 obj9 = player2.position();
                        Vec3 destination = BlockInteractionPosition.position((Minecraft)obj2, targetPosition, obj9, d);
                        ((BotStorageController)obj5).destination = destination;
                        String status = ("Подлетаю к сундуку «" + obj3 + "»");
                        ((BotStorageController)obj5).status = status;
                        double d2 = player2.getEyePosition().distanceToSqr(vec);
                        double d3 = d * d;
                        int i = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : -1) : 0;
                        if (i > 0) {
                            if (MillisTimer.hasElapsedImpl(((BotStorageController)obj5).stageTimer, 25000L)) {
                                String failure = ("Не получается подойти к сундуку «" + obj3 + "»");
                                ((BotStorageController)obj5).failure = failure;
                            }

                            return;
                        }

                        ContainerTransferSession.beginImpl(((BotStorageController)obj5).transfer);
                        ((BotStorageController)obj5).container = container;
                    }

                    Vec3 destination2 = player2.position();
                    ((BotStorageController)obj5).destination = destination2;
                    if (ContainerTransferSession.pollOpenRetryImpl(((BotStorageController)obj5).transfer)) {
                        ((BotStorageController)obj5).targetPosition = targetPosition;
                    }

                    if (!ContainerTransferSession.readyImpl(((BotStorageController)obj5).transfer)) {
                        String status2 = ("Жду ответ сундука «" + obj3 + "»");
                        ((BotStorageController)obj5).status = status2;
                        return;
                    }

                    AbstractContainerMenu containerMenu = player2.containerMenu;
                    int containerSlotsResult = ContainerTransferSession.containerSlotsImpl(((BotStorageController)obj5).transfer);
                    ((BotStorageController.MenuWork)obj4).run(containerMenu, containerSlotsResult);
                    return;
                }
            }

            String status3 = ("Ищу сундук с табличкой «" + obj3 + "»");
            ((BotStorageController)obj5).status = status3;
            if (MillisTimer.hasElapsedImpl(((BotStorageController)obj5).stageTimer, 6000L)) {
                String failure2 = ("Не найден сундук с табличкой «" + obj3 + "»");
                ((BotStorageController)obj5).failure = failure2;
            }
        }
    }

    public static void execStep907(Object obj, Object obj2) {
        Vec3 eyePosition = ((Minecraft)obj2).player.getEyePosition();
        HashMap map = new HashMap();
        ClientLevel level = ((Minecraft)obj2).level;
        List list = LoadedChunkIndex.blockEntities(((Minecraft)obj2).level);
        BiConsumer biConsumer = resolveBiConsumer13((Minecraft)obj2, map);
        ContainerSignScanner.scan(level, list, eyePosition, biConsumer);

        for (Object obj3 : map.values()) {
            List obj4 = (List)obj3;
            Comparator comparator = Comparator.comparingDouble(resolveToDoubleFunction34(eyePosition));
            obj4.sort(comparator);
        }

        ((BotStorageController)obj).containersByName.clear();
        ((BotStorageController)obj).containersByName.putAll(map);
    }

    public static void nextStockImpl(Object instance) {
        int stockIndex = ((BotStorageController)instance).stockIndex + 1;
        ((BotStorageController)instance).stockIndex = stockIndex;
        BotStorageController.Stage take_stock = BotStorageController.Stage.take_stock;
        enterStageImpl(instance, take_stock);
    }

    public static int countItemsImpl(Object menu, int startSlot, int endSlot, Object predicate) {
        Object obj = menu;
        int i = startSlot;
        int i2 = endSlot;
        Object obj2 = predicate;
        int i3 = 0;

        while (i < i2) {
            ItemStack item = ((AbstractContainerMenu)obj).getSlot(i).getItem();
            if (((Predicate)obj2).test(item)) {
                int count = item.getCount();
                i3 += count;
            }

            i++;
        }

        return i3;
    }

    public static void execStep404(Object obj, Object obj2, Object obj3) {
        LocalPlayer player = ((Minecraft)obj2).player;
        int i = ((BotStorageController)obj).stage.ordinal();
        switch (i) {
            case 0:
                String failure = ("Все сундуки «" + obj3 + "» заполнены");
                ((BotStorageController)obj).failure = failure;
                break;
            case 1:
                String failure2 = ("В сундуках «" + obj3 + "» нет элитр с прочностью выше порога");
                ((BotStorageController)obj).failure = failure2;
                break;
            case 2:
            default:
                String failure3 = ("Сундуки «" + obj3 + "» не подходят");
                ((BotStorageController)obj).failure = failure3;
                break;
            case 3:
                ((BotStorageController)obj).missingFlightModifier = true;
                String warning = ("В сундуках «" + obj3 + "» нет модификатора полёта, запасного не будет");
                ((BotStorageController)obj).warning = warning;
                BotStorageController.Stage take_fire = BotStorageController.Stage.take_fire;
                enterStageImpl(obj, take_fire);
                break;
            case 4:
                if (FireResistanceController.potions(player) == 0 && FireResistanceController.left(player) <= 1800) {
                    String failure4 = ("В сундуках «" + obj3 + "» нет зелий огнестойкости");
                    ((BotStorageController)obj).failure = failure4;
                    return;
                }

                int obj4 = FireResistanceController.potions(player);
                String warning2 = ("В сундуках «" + obj3 + "» кончились зелья огнестойкости, с собой " + obj4);
                ((BotStorageController)obj).warning = warning2;
                BotStorageController.Stage take_stock = BotStorageController.Stage.take_stock;
                enterStageImpl(obj, take_stock);
                break;
            case 5:
                Object stockResult = BotStorageController.Loadout.stockImpl(((BotStorageController)obj).loadout);
                int stockIndex = ((BotStorageController)obj).stockIndex;
                Object obj5 = ((List)stockResult).get(stockIndex);
                BotStorageController.Stock stock = (BotStorageController.Stock)obj5;
                InventoryMenu inventoryMenu = player.inventoryMenu;
                Object itemResult = BotStorageController.Stock.itemImpl(stock);
                int countItemsResult = countItemsImpl(inventoryMenu, 9, 45, itemResult);
                if (BotStorageController.Stock.requiredImpl(stock) && countItemsResult == 0) {
                    Object nameResult = BotStorageController.Stock.nameImpl(stock);
                    String failure5 = ("В сундуках «" + obj3 + "» нет: " + nameResult);
                    ((BotStorageController)obj).failure = failure5;
                    return;
                }

                Object nameResult2 = BotStorageController.Stock.nameImpl(stock);
                String warning3 = ("В сундуках «" + obj3 + "» не хватило: " + nameResult2 + ", с собой " + countItemsResult);
                ((BotStorageController)obj).warning = warning3;
                nextStockImpl(obj);
        }
    }

    public static BotStorageController.MenuWork makeReturn396(BotStorageController botStorageController, String str, Minecraft mc) {
        return new BotStorageController.MenuWorkHandler(botStorageController, str, mc);
    }

    public static BotStorageController.MenuWork makeReturn397(BotStorageController botStorageController, String str, int i, Minecraft mc, LocalPlayer player) {
        return new BotStorageController.MenuWorkHandler2(botStorageController, str, i, mc, player);
    }

    public static BotStorageController.MenuWork makeReturn398(BotStorageController botStorageController, String str, int i, Minecraft mc) {
        return new BotStorageController.MenuWorkHandler3(botStorageController, str, i, mc);
    }

    public static Predicate<ItemStack> makeReturn399(int i) {
        return new BotStorageController.PredicateHandler6(i);
    }

    public static BotStorageController.MenuWork makeReturn400(BotStorageController botStorageController, String str, int i, Minecraft mc) {
        return new BotStorageController.MenuWorkHandler4(botStorageController, str, i, mc);
    }

    public static BotStorageController.MenuWork makeReturn401(BotStorageController botStorageController, String str, Minecraft mc, LocalPlayer player) {
        return new BotStorageController.MenuWorkHandler5(botStorageController, str, mc, player);
    }

    public static BotStorageController.MenuWork makeReturn402(
        BotStorageController botStorageController, BotStorageController.Stock stock, String str, Minecraft mc, LocalPlayer player
    ) {
        return new BotStorageController.MenuWorkHandler6(botStorageController, stock, str, mc, player);
    }

    public static Runnable makeReturn403(Minecraft mc, int i, LocalPlayer player) {
        return new BotStorageController.RunnableHandler3(mc, i, player);
    }

    public static BiConsumer<RandomizableContainerBlockEntity, String> makeReturn404(
        Minecraft mc, Vec3 vec, double d, String str, boolean[] flags, String str2
    ) {
        return new BotStorageController.BiConsumerHandler(mc, vec, d, str, flags, str2);
    }

    public static BiConsumer<RandomizableContainerBlockEntity, String> makeReturn405(Minecraft mc, Map map) {
        return new BotStorageController.BiConsumerHandler2(mc, map);
    }

    public static ToDoubleFunction makeReturn406(Vec3 vec) {
        return new BotStorageController.ToDoubleFunctionHandler(vec);
    }

    public static Predicate<ItemStack> makeReturn407(int i) {
        return new BotStorageController.PredicateHandler8(i);
    }

    public static void writeValue498(BotStorageController botStorageController, String str, Minecraft mc, AbstractContainerMenu abstractContainerMenu, int i) {
        botStorageController.lmb_tick_0(str, mc, abstractContainerMenu, i);
    }

    public static void writeValue499(BotStorageController botStorageController, String str, int i, Minecraft mc, LocalPlayer player, AbstractContainerMenu abstractContainerMenu, int i2) {
        botStorageController.lmb_tick_1(str, i, mc, player, abstractContainerMenu, i2);
    }

    public static void writeValue500(BotStorageController botStorageController, String str, int i, Minecraft mc, AbstractContainerMenu abstractContainerMenu, int i2) {
        botStorageController.lmb_tick_2(str, i, mc, abstractContainerMenu, i2);
    }

    public static boolean readValue764(int i, ItemStack stack) {
        return lmb_tick_3(i, stack);
    }

    public static void writeValue501(BotStorageController botStorageController, String str, int i, Minecraft mc, AbstractContainerMenu abstractContainerMenu, int i2) {
        botStorageController.lmb_tick_4(str, i, mc, abstractContainerMenu, i2);
    }

    public static void writeValue502(BotStorageController botStorageController, String str, Minecraft mc, LocalPlayer player, AbstractContainerMenu abstractContainerMenu, int i) {
        botStorageController.lmb_take_modifier_0(str, mc, player, abstractContainerMenu, i);
    }

    public static void writeValue503(
        BotStorageController botStorageController, BotStorageController.Stock stock, String str, Minecraft mc, LocalPlayer player, AbstractContainerMenu abstractContainerMenu, int i
    ) {
        botStorageController.lmb_take_stock_0(stock, str, mc, player, abstractContainerMenu, i);
    }

    public static void writeValue504(Minecraft mc, int i, LocalPlayer player) {
        lmb_equip_0(mc, i, player);
    }

    public static void writeValue505(
        Minecraft mc, Vec3 vec, double d, String str, boolean[] flags, String str2, RandomizableContainerBlockEntity randomizableContainerBlockEntity, String str3
    ) {
        lmb_nearby_0(mc, vec, d, str, flags, str2, randomizableContainerBlockEntity, str3);
    }

    public static void writeValue506(Minecraft mc, Map map, RandomizableContainerBlockEntity randomizableContainerBlockEntity, String str) {
        lmb_rescan_0(mc, map, randomizableContainerBlockEntity, str);
    }

    public static double readValue765(Vec3 vec, RandomizableContainerBlockEntity randomizableContainerBlockEntity) {
        return lmb_rescan_2(vec, randomizableContainerBlockEntity);
    }

    public static List readValue766(String str) {
        return lmb_rescan_1(str);
    }

    public static boolean readValue767(int i, ItemStack stack) {
        return lmb_tick_5(i, stack);
    }

    public record Loadout(String loot_name, Predicate<ItemStack> loot, List<BotStorageController.Stock> stock) {
        public static final BotStorageController.Loadout GLOWSTONE;

        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public String loot_name() {
            return (String)loot_nameImpl(this);
        }

        public Predicate<ItemStack> loot() {
            return (Predicate<ItemStack>)lootImpl(this);
        }

        public List<BotStorageController.Stock> stock() {
            return (List<BotStorageController.Stock>)stockImpl(this);
        }

        private static String buildText20(BotStorageController.Loadout loadout2) {
            return RecordSupport.toString(loadout2, BotStorageController.Loadout.class, "loot_name;loot;stock", "1:loot_name\n1:loot\n1:stock");
        }

        private static int calcNum181(BotStorageController.Loadout loadout2) {
            return RecordSupport.hashCode(loadout2, BotStorageController.Loadout.class, "loot_name;loot;stock", "1:loot_name\n1:loot\n1:stock");
        }

        private static boolean evalCheck563(BotStorageController.Loadout loadout2, Object obj) {
            return RecordSupport.equals(loadout2, obj, BotStorageController.Loadout.class, "loot_name;loot;stock", "1:loot_name\n1:loot\n1:stock");
        }

        private static Predicate<ItemStack> resolvePredicate30() {
            return BotStorageController.Loadout.PredicateHandler.INSTANCE;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck563((BotStorageController.Loadout)instance, other);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum181((BotStorageController.Loadout)instance);
        }

        public static Object lootImpl(Object instance) {
            return ((BotStorageController.Loadout)instance).loot;
        }

        public static Object loot_nameImpl(Object instance) {
            return ((BotStorageController.Loadout)instance).loot_name;
        }

        public static Object stockImpl(Object instance) {
            return ((BotStorageController.Loadout)instance).stock;
        }

        public static Object toStringImpl(Object instance) {
            return buildText20((BotStorageController.Loadout)instance);
        }

        static {
            Predicate obj = resolvePredicate30();
            List list = List.of();
            BotStorageController.Loadout glowstone = new BotStorageController.Loadout("пыль", obj, list);
            GLOWSTONE = glowstone;
        }

        public static final class PredicateHandler implements Predicate {
            public static final BotStorageController.Loadout.PredicateHandler INSTANCE = new BotStorageController.Loadout.PredicateHandler();

            @Override
            public boolean test(Object obj) {
                return GlowstoneInventory.check167((ItemStack)obj);
            }
        }
    }

    public interface MenuWork {
        public void run(AbstractContainerMenu abstractContainerMenu, int i);
    }

    public static final class MenuWorkHandler implements BotStorageController.MenuWork {
        private final BotStorageController capture0;
        private final String capture1;
        private final Minecraft capture2;

        public MenuWorkHandler(BotStorageController botStorageController, String str, Minecraft mc) {
            this.capture0 = botStorageController;
            this.capture1 = str;
            this.capture2 = mc;
        }

        @Override
        public void run(AbstractContainerMenu menu, int containerSlots) {
            BotStorageController.writeValue498(this.capture0, this.capture1, this.capture2, menu, containerSlots);
        }
    }

    public static final class MenuWorkHandler2 implements BotStorageController.MenuWork {
        private final BotStorageController capture0;
        private final String capture1;
        private final int capture2;
        private final Minecraft capture3;
        private final LocalPlayer capture4;

        public MenuWorkHandler2(BotStorageController botStorageController, String str, int i, Minecraft mc, LocalPlayer player) {
            this.capture0 = botStorageController;
            this.capture1 = str;
            this.capture2 = i;
            this.capture3 = mc;
            this.capture4 = player;
        }

        @Override
        public void run(AbstractContainerMenu menu, int containerSlots) {
            BotStorageController.writeValue499(this.capture0, this.capture1, this.capture2, this.capture3, this.capture4, menu, containerSlots);
        }
    }

    public static final class MenuWorkHandler3 implements BotStorageController.MenuWork {
        private final BotStorageController capture0;
        private final String capture1;
        private final int capture2;
        private final Minecraft capture3;

        public MenuWorkHandler3(BotStorageController botStorageController, String str, int i, Minecraft mc) {
            this.capture0 = botStorageController;
            this.capture1 = str;
            this.capture2 = i;
            this.capture3 = mc;
        }

        @Override
        public void run(AbstractContainerMenu menu, int containerSlots) {
            BotStorageController.writeValue500(this.capture0, this.capture1, this.capture2, this.capture3, menu, containerSlots);
        }
    }

    public static final class PredicateHandler6 implements Predicate {
        private final int capture0;

        public PredicateHandler6(int i) {
            this.capture0 = i;
        }

        @Override
        public boolean test(Object obj) {
            return BotStorageController.readValue764(this.capture0, (ItemStack)obj);
        }
    }

    public static final class MenuWorkHandler4 implements BotStorageController.MenuWork {
        private final BotStorageController capture0;
        private final String capture1;
        private final int capture2;
        private final Minecraft capture3;

        public MenuWorkHandler4(BotStorageController botStorageController, String str, int i, Minecraft mc) {
            this.capture0 = botStorageController;
            this.capture1 = str;
            this.capture2 = i;
            this.capture3 = mc;
        }

        @Override
        public void run(AbstractContainerMenu menu, int containerSlots) {
            BotStorageController.writeValue501(this.capture0, this.capture1, this.capture2, this.capture3, menu, containerSlots);
        }
    }

    public static final class MenuWorkHandler5 implements BotStorageController.MenuWork {
        private final BotStorageController capture0;
        private final String capture1;
        private final Minecraft capture2;
        private final LocalPlayer capture3;

        public MenuWorkHandler5(BotStorageController botStorageController, String str, Minecraft mc, LocalPlayer player) {
            this.capture0 = botStorageController;
            this.capture1 = str;
            this.capture2 = mc;
            this.capture3 = player;
        }

        @Override
        public void run(AbstractContainerMenu menu, int containerSlots) {
            BotStorageController.writeValue502(this.capture0, this.capture1, this.capture2, this.capture3, menu, containerSlots);
        }
    }

    public static final class MenuWorkHandler6 implements BotStorageController.MenuWork {
        private final BotStorageController capture0;
        private final BotStorageController.Stock capture1;
        private final String capture2;
        private final Minecraft capture3;
        private final LocalPlayer capture4;

        public MenuWorkHandler6(BotStorageController botStorageController, BotStorageController.Stock stock, String str, Minecraft mc, LocalPlayer player) {
            this.capture0 = botStorageController;
            this.capture1 = stock;
            this.capture2 = str;
            this.capture3 = mc;
            this.capture4 = player;
        }

        @Override
        public void run(AbstractContainerMenu menu, int containerSlots) {
            BotStorageController.writeValue503(this.capture0, this.capture1, this.capture2, this.capture3, this.capture4, menu, containerSlots);
        }
    }

    public static final class RunnableHandler3 implements Runnable {
        private final Minecraft capture0;
        private final int capture1;
        private final LocalPlayer capture2;

        public RunnableHandler3(Minecraft mc, int i, LocalPlayer player) {
            this.capture0 = mc;
            this.capture1 = i;
            this.capture2 = player;
        }

        @Override
        public void run() {
            BotStorageController.writeValue504(this.capture0, this.capture1, this.capture2);
        }
    }

    public static final class BiConsumerHandler implements BiConsumer {
        private final Minecraft capture0;
        private final Vec3 capture1;
        private final double capture2;
        private final String capture3;
        private final boolean[] capture4;
        private final String capture5;

        public BiConsumerHandler(Minecraft mc, Vec3 vec, double d, String str, boolean[] flags, String str2) {
            this.capture0 = mc;
            this.capture1 = vec;
            this.capture2 = d;
            this.capture3 = str;
            this.capture4 = flags;
            this.capture5 = str2;
        }

        @Override
        public void accept(Object obj, Object obj2) {
            BotStorageController.writeValue505(
                this.capture0, this.capture1, this.capture2, this.capture3, this.capture4, this.capture5, (RandomizableContainerBlockEntity)obj, (String)obj2
            );
        }
    }

    public static final class BiConsumerHandler2 implements BiConsumer {
        private final Minecraft capture0;
        private final Map capture1;

        public BiConsumerHandler2(Minecraft mc, Map map) {
            this.capture0 = mc;
            this.capture1 = map;
        }

        @Override
        public void accept(Object obj, Object obj2) {
            BotStorageController.writeValue506(this.capture0, this.capture1, (RandomizableContainerBlockEntity)obj, (String)obj2);
        }
    }

    public static final class ToDoubleFunctionHandler implements ToDoubleFunction {
        private final Vec3 capture0;

        public ToDoubleFunctionHandler(Vec3 vec) {
            this.capture0 = vec;
        }

        @Override
        public double applyAsDouble(Object obj) {
            return BotStorageController.readValue765(this.capture0, (RandomizableContainerBlockEntity)obj);
        }
    }

    public static final class FunctionHandler6 implements Function {
        public static final BotStorageController.FunctionHandler6 INSTANCE = new BotStorageController.FunctionHandler6();

        @Override
        public Object apply(Object obj) {
            return BotStorageController.readValue766((String)obj);
        }
    }

    public static final class PredicateHandler7 implements Predicate {
        public static final BotStorageController.PredicateHandler7 INSTANCE = new BotStorageController.PredicateHandler7();

        @Override
        public boolean test(Object obj) {
            return GlowstoneInventory.check165((ItemStack)obj);
        }
    }

    public static final class PredicateHandler8 implements Predicate {
        private final int capture0;

        public PredicateHandler8(int i) {
            this.capture0 = i;
        }

        @Override
        public boolean test(Object obj) {
            return BotStorageController.readValue767(this.capture0, (ItemStack)obj);
        }
    }

    public static final class PredicateHandler9 implements Predicate {
        public static final BotStorageController.PredicateHandler9 INSTANCE = new BotStorageController.PredicateHandler9();

        @Override
        public boolean test(Object obj) {
            return GlowstoneInventory.check163((ItemStack)obj);
        }
    }

    public enum Stage {
        deposit,
        take_elytra,
        equip,
        take_modifier,
        take_fire,
        take_stock,
        return_worn,
        done;

        public static Object resolveObject459(Object obj) {
            Enum obj2 = Enum.valueOf(BotStorageController.Stage.class, (String)obj);
            return (BotStorageController.Stage)obj2;
        }

        public static Object resolveObject598() {
            return (BotStorageController.Stage[])values().clone();
        }

        public static Object resolveObject302() {
            BotStorageController.Stage[] obj = new BotStorageController.Stage[8];
            BotStorageController.Stage deposit2 = deposit;
            obj[0] = deposit2;
            BotStorageController.Stage take_elytra2 = take_elytra;
            obj[1] = take_elytra2;
            BotStorageController.Stage equip2 = equip;
            obj[2] = equip2;
            BotStorageController.Stage take_modifier2 = take_modifier;
            obj[3] = take_modifier2;
            BotStorageController.Stage take_fire2 = take_fire;
            obj[4] = take_fire2;
            BotStorageController.Stage take_stock2 = take_stock;
            obj[5] = take_stock2;
            BotStorageController.Stage return_worn2 = return_worn;
            obj[6] = return_worn2;
            BotStorageController.Stage done2 = done;
            obj[7] = done2;
            return obj;
        }
    }

    public record Stock(String name, Predicate<ItemStack> item, int wanted, boolean required, boolean when_out) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public String name() {
            return (String)nameImpl(this);
        }

        public Predicate<ItemStack> item() {
            return (Predicate<ItemStack>)itemImpl(this);
        }

        public int wanted() {
            return wantedImpl(this);
        }

        public boolean required() {
            return requiredImpl(this);
        }

        public boolean when_out() {
            return when_outImpl(this);
        }

        private static String buildText82(BotStorageController.Stock stock) {
            return RecordSupport.toString(
                stock, BotStorageController.Stock.class, "name;item;wanted;required;when_out", "1:name\n1:item\n1:wanted\n1:required\n1:when_out"
            );
        }

        private static int calcNum199(BotStorageController.Stock stock) {
            return RecordSupport.hashCode(
                stock, BotStorageController.Stock.class, "name;item;wanted;required;when_out", "1:name\n1:item\n1:wanted\n1:required\n1:when_out"
            );
        }

        private static boolean evalCheck518(BotStorageController.Stock stock, Object obj) {
            return RecordSupport.equals(
                stock, obj, BotStorageController.Stock.class, "name;item;wanted;required;when_out", "1:name\n1:item\n1:wanted\n1:required\n1:when_out"
            );
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck518((BotStorageController.Stock)instance, other);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum199((BotStorageController.Stock)instance);
        }

        public static Object itemImpl(Object instance) {
            return ((BotStorageController.Stock)instance).item;
        }

        public static Object nameImpl(Object instance) {
            return ((BotStorageController.Stock)instance).name;
        }

        public static boolean requiredImpl(Object instance) {
            return ((BotStorageController.Stock)instance).required;
        }

        public static Object toStringImpl(Object instance) {
            return buildText82((BotStorageController.Stock)instance);
        }

        public static int wantedImpl(Object instance) {
            return ((BotStorageController.Stock)instance).wanted;
        }

        public static boolean when_outImpl(Object instance) {
            return ((BotStorageController.Stock)instance).when_out;
        }
    }
}
