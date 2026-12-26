package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.RotationController;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.veylance.mixin.LocalPlayerAccessor1;

public final class WardenExitController {
    private final MillisTimer millisTimer38;
    private final MillisTimer millisTimer39;
    private final MillisTimer millisTimer40;
    private final MillisTimer millisTimer41;
    private volatile WardenExitController.Stage stage;
    private Object state443;
    private Object state444;
    private Object state445;
    private Object state446;
    private int count927;
    private String statusMessage;
    private volatile boolean enabled315;
    private boolean enabled316;
    private int count928;
    private final MillisTimer millisTimer42;
    private final MillisTimer millisTimer43;
    private long stamp309;
    private boolean enabled317;
    private final List entries102;

    public WardenExitController() {
        this.millisTimer38 = new MillisTimer();
        this.millisTimer39 = new MillisTimer();
        this.millisTimer40 = new MillisTimer();
        this.millisTimer41 = new MillisTimer();
        this.stage = WardenExitController.Stage.idle;
        this.statusMessage = "";
        this.millisTimer42 = new MillisTimer();
        this.millisTimer43 = new MillisTimer();
        this.entries102 = new ArrayList();
    }

    public boolean leaving() {
        return leavingImpl(this);
    }

    public boolean collecting() {
        return collectingImpl(this);
    }

    public boolean check187() {
        return runStep14(this);
    }

    public Vec3 resolveVec39() {
        return (Vec3)resolveObject688(this);
    }

    public String resolveLabel53() {
        return (String)resolveObject529(this);
    }

    public void reset() {
        resetImpl(this);
    }

    public void process229(int i, Vec3 vec) {
        execStep68(this, i, vec);
    }

    public void leave(Minecraft mc) {
        leaveImpl(this, mc);
    }

    public boolean check188() {
        return runStep370(this);
    }

    public boolean left(Minecraft mc, int i) {
        return leftImpl(this, mc, i);
    }

    public void process228() {
        execStep771(this);
    }

    public void pause() {
        pauseImpl(this);
    }

    public void update124(Minecraft mc, Packet packet) {
        execStep519(this, mc, packet);
    }

    public WardenExitController.Pickup tick_pickup(Minecraft mc) {
        return (WardenExitController.Pickup)tick_pickupImpl(this, mc);
    }

    private boolean lmb_tick_pickup_0(ItemEntity var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (((ItemEntity)obj2).isRemoved()) {
            return false;
        }

        if (((ItemEntity)obj2).getItem().isEmpty()) {
            return false;
        }

        Stream obj3 = ((WardenExitController)obj).entries102.stream();
        Predicate pred = resolvePredicate42((ItemEntity)obj2);
        return obj3.anyMatch(pred);
        }

    private static boolean lmb_tick_pickup_1(ItemEntity var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        ItemStack item = ((ItemEntity)obj).getItem();
        return ItemStack.isSameItemSameComponents((ItemStack)obj2, item);
        }

    private void lmb_throw_some_0(List var1_arg, Minecraft var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = obj;
        Object obj5 = obj3;

        for (Object obj6 : (List)obj2) {
            int obj7 = (Integer)obj6;
            MultiPlayerGameMode gameMode = ((Minecraft)obj5).gameMode;
            ContainerInput containerInput = ContainerInput.THROW;
            Object obj8 = ((WardenExitController)obj4).state443;
            gameMode.handleContainerInput(0, obj7, 1, containerInput, (Player)obj8);
        }
        }

    private static Runnable resolveRunnable258(WardenExitController wardenExitController, List list, Minecraft mc) {
        return makeReturn295(wardenExitController, list, mc);
    }

    private static Predicate<ItemEntity> resolvePredicate32(WardenExitController wardenExitController) {
        return makeReturn296(wardenExitController);
    }

    private static Predicate<ItemStack> resolvePredicate42(ItemEntity itemEntity) {
        return makeReturn297(itemEntity);
    }

    public static boolean collectingImpl(Object instance) {
        WardenExitController.Stage stage = ((WardenExitController)instance).stage;
        WardenExitController.Stage collecting = WardenExitController.Stage.collecting;
        return stage == collecting;
    }

    public static void leaveImpl(Object instance, Object obj) {
        Object obj2 = instance;
        AbstractContainerMenu containerMenu = ((Minecraft)obj).player.containerMenu;
        InventoryMenu inventoryMenu = ((Minecraft)obj).player.inventoryMenu;
        if (containerMenu != inventoryMenu) {
            ((WardenExitController)instance).statusMessage = "Инвентарь занят другим окном; выход через /hub отменён";
        } else {
            LocalPlayer player = ((Minecraft)obj).player;
            ((WardenExitController)instance).state443 = player;
            ClientLevel level = ((Minecraft)obj).level;
            ((WardenExitController)instance).state444 = level;
            WardenExitController.Stage stage = WardenExitController.Stage.leaving;
            ((WardenExitController)instance).stage = stage;
            MillisTimer.resetImpl(((WardenExitController)instance).millisTimer38);
            ((WardenExitController)instance).statusMessage = "";
            ((WardenExitController)instance).entries102.clear();
            ((WardenExitController)instance).enabled316 = false;
            ((WardenExitController)instance).count928 = 0;
            ((WardenExitController)instance).enabled317 = false;
            ((WardenExitController)instance).stamp309 = 0L;
            MillisTimer.resetImpl(((WardenExitController)instance).millisTimer42);
            ClientPacketDelayBuffer.resetImpl(ClientPacketDelayBuffer.INSTANCE);
            int i = 0;

            while (true) {
                int obj3 = ((LocalPlayer)((WardenExitController)obj2).state443).inventoryMenu.slots.size();
                if (i >= obj3) {
                    return;
                }

                ItemStack item = ((LocalPlayer)((WardenExitController)obj2).state443).inventoryMenu.getSlot(i).getItem();
                if (!item.isEmpty()) {
                    List obj4 = ((WardenExitController)obj2).entries102;
                    ItemStack stack = item.copy();
                    obj4.add(stack);
                }

                i++;
            }
        }
    }

    public static boolean leavingImpl(Object instance) {
        WardenExitController.Stage stage = ((WardenExitController)instance).stage;
        WardenExitController.Stage leaving = WardenExitController.Stage.leaving;
        return stage == leaving;
    }

    public static boolean leftImpl(Object instance, Object obj, int i) {
        if (!leavingImpl(instance)) {
            return true;
        }

        if (!((WardenExitController)instance).enabled316) {
            Object obj3 = ((WardenExitController)instance).state443;
            LocalPlayer player = ((Minecraft)obj).player;
            if (obj3 == player) {
                Object obj4 = ((WardenExitController)instance).state444;
                ClientLevel level = ((Minecraft)obj).level;
                if (obj4 == level) {
                    boolean obj2 = evalCheck364(instance);
                    boolean flag = obj2;
                    if (flag && !((WardenExitController)instance).enabled317) {
                        MillisTimer.resetImpl(((WardenExitController)instance).millisTimer43);
                    }

                    ((WardenExitController)instance).enabled317 = obj2;
                    boolean flag2;
                    if (flag && MillisTimer.hasElapsedImpl(((WardenExitController)instance).millisTimer43, 300L)) {
                        flag2 = true;
                    } else {
                        flag2 = false;
                    }

                    if (!flag2 && !MillisTimer.hasElapsedImpl(((WardenExitController)instance).millisTimer38, 8000L)) {
                        if (!flag && evalCheck16(obj) && evalCheck227(obj)) {
                            MillisTimer obj5 = ((WardenExitController)instance).millisTimer42;
                            long l = ((WardenExitController)instance).stamp309;
                            if (MillisTimer.hasElapsedImpl(obj5, l)) {
                                AbstractContainerMenu containerMenu = ((Minecraft)obj).player.containerMenu;
                                InventoryMenu inventoryMenu = ((Minecraft)obj).player.inventoryMenu;
                                if (containerMenu == inventoryMenu) {
                                    execStep21(instance, obj);
                                }
                            }
                        }

                        return false;
                    }

                    ((WardenExitController)instance).enabled316 = true;
                    execStep860(instance, obj);
                    MillisTimer.resetImpl(((WardenExitController)instance).millisTimer38);
                    return false;
                }
            }
        }

        Object obj6 = ((WardenExitController)instance).state443;
        LocalPlayer player2 = ((Minecraft)obj).player;
        if (obj6 == player2) {
            Object obj7 = ((WardenExitController)instance).state444;
            ClientLevel level2 = ((Minecraft)obj).level;
            if (obj7 == level2) {
                int obj8 = ((WardenExitController)instance).count927;
                if (i == obj8) {
                    Vec3 obj9 = ((Minecraft)obj).player.position();
                    Object obj10 = ((WardenExitController)instance).state445;
                    double d = obj9.distanceToSqr((Vec3)obj10);
                    int i2 = d != 256.0 ? (!Double.isNaN(d) && !Double.isNaN(256.0) ? Double.compare(d, 256.0) : -1) : 0;
                    if (i2 <= 0) {
                        if (MillisTimer.hasElapsedImpl(((WardenExitController)instance).millisTimer38, 15000L)) {
                            ((WardenExitController)instance).statusMessage = "Сервер не подтвердил выход через /hub";
                            return false;
                        }

                        if (MillisTimer.hasElapsedImpl(((WardenExitController)instance).millisTimer39, 1200L)) {
                            execStep860(instance, obj);
                        }

                        return false;
                    }
                }
            }
        }

        WardenExitController.Stage stage = WardenExitController.Stage.waiting;
        ((WardenExitController)instance).stage = stage;
        ((WardenExitController)instance).state443 = null;
        ((WardenExitController)instance).state444 = null;
        return true;
    }

    public static void pauseImpl(Object instance) {
        if (collectingImpl(instance)) {
            WardenExitController.Stage stage = WardenExitController.Stage.waiting;
            ((WardenExitController)instance).stage = stage;
        }

        ((WardenExitController)instance).state446 = null;
    }

    public static void resetImpl(Object instance) {
        WardenExitController.Stage stage = WardenExitController.Stage.idle;
        ((WardenExitController)instance).stage = stage;
        ((WardenExitController)instance).state443 = null;
        ((WardenExitController)instance).state444 = null;
        ((WardenExitController)instance).state445 = null;
        ((WardenExitController)instance).state446 = null;
        ((WardenExitController)instance).statusMessage = "";
        ((WardenExitController)instance).entries102.clear();
    }

    public static void execStep771(Object obj) {
        if (runStep14(obj)) {
            WardenExitController.Stage stage = WardenExitController.Stage.collecting;
            ((WardenExitController)obj).stage = stage;
            ((WardenExitController)obj).state446 = null;
            ((WardenExitController)obj).enabled315 = false;
            MillisTimer.resetImpl(((WardenExitController)obj).millisTimer38);
            MillisTimer.resetImpl(((WardenExitController)obj).millisTimer40);
            MillisTimer.resetImpl(((WardenExitController)obj).millisTimer41);
        }
    }

    public static Object resolveObject688(Object obj) {
        return ((WardenExitController)obj).state446;
    }

    public static Object resolveObject529(Object obj) {
        return ((WardenExitController)obj).statusMessage;
    }

    public static void execStep519(Object obj, Object obj2, Object obj3) {
        if (collectingImpl(obj)) {
            boolean obj4 = obj3 instanceof ClientboundTakeItemEntityPacket;
            if (obj4) {
                int playerId = ((ClientboundTakeItemEntityPacket)obj3).getPlayerId();
                int id = ((Minecraft)obj2).player.getId();
                if (playerId == id) {
                    MillisTimer.resetImpl(((WardenExitController)obj).millisTimer41);
                    MillisTimer.resetImpl(((WardenExitController)obj).millisTimer40);
                    ((WardenExitController)obj).enabled315 = true;
                }
            }
        }
    }

    public static boolean runStep14(Object obj) {
        WardenExitController.Stage stage = ((WardenExitController)obj).stage;
        WardenExitController.Stage idle = WardenExitController.Stage.idle;
        return stage != idle;
    }

    public static void execStep68(Object obj, int i, Object obj2) {
        ((WardenExitController)obj).count927 = i;
        ((WardenExitController)obj).state445 = obj2;
        WardenExitController.Stage stage = WardenExitController.Stage.waiting;
        ((WardenExitController)obj).stage = stage;
        ((WardenExitController)obj).statusMessage = "";
    }

    public static boolean runStep370(Object obj) {
        return leavingImpl(obj) && !((WardenExitController)obj).enabled316;
    }

    public static Object tick_pickupImpl(Object instance, Object obj) {
        Object obj2 = obj;
        ((WardenExitController)instance).state446 = null;
        if (!collectingImpl(instance)) {
            return WardenExitController.Pickup.waiting;
        }

        if (((WardenExitController)instance).enabled315 && evalCheck255(instance, obj)) {
            return runStep43(instance);
        }

        ClientLevel level = ((Minecraft)obj).level;
        BlockPos pos = BlockPos.containing((Position)((WardenExitController)instance).state445);
        if (!level.hasChunkAt(pos)) {
            return WardenExitController.Pickup.waiting;
        }

        Object obj3 = ((WardenExitController)instance).state445;
        Object obj4 = ((WardenExitController)instance).state445;
        AABB box = new AABB((Vec3)obj3, (Vec3)obj4).inflate(8.0);
        ClientLevel level2 = ((Minecraft)obj).level;
        Class<ItemEntity> clazz = ItemEntity.class;
        Predicate pred = resolvePredicate32((WardenExitController)instance);
        List entitiesOfClass = level2.getEntitiesOfClass(clazz, box, pred);
        if (entitiesOfClass.isEmpty()) {
            if (((WardenExitController)instance).enabled315) {
                if (!MillisTimer.hasElapsedImpl(((WardenExitController)instance).millisTimer40, 250L)) {
                    return WardenExitController.Pickup.waiting;
                }
            } else if (!MillisTimer.hasElapsedImpl(((WardenExitController)instance).millisTimer38, 1200L)) {
                return WardenExitController.Pickup.waiting;
            }

            return runStep43(instance);
        } else {
            MillisTimer.resetImpl(((WardenExitController)instance).millisTimer40);
            ItemEntity itemEntity = null;
            double positiveInfinity = Double.POSITIVE_INFINITY;

            for (Object obj5 : entitiesOfClass) {
                ItemEntity obj6 = (ItemEntity)obj5;
                LocalPlayer player = ((Minecraft)obj2).player;
                ItemStack item = obj6.getItem();
                if (InventoryTransferHelpers.canAcceptStack(player, item)) {
                    Vec3 obj7 = ((Minecraft)obj2).player.position();
                    double d = obj6.distanceToSqr(obj7);
                    int i = d != positiveInfinity
                        ? (!Double.isNaN(d) && !Double.isNaN(positiveInfinity) ? Double.compare(d, positiveInfinity) : 1)
                        : 0;
                    if (i < 0) {
                        itemEntity = obj6;
                        positiveInfinity = d;
                    }
                }
            }

            if (itemEntity == null) {
                pauseImpl(instance);
                return WardenExitController.Pickup.full;
            } else {
                Vec3 obj8 = itemEntity.position();
                ((WardenExitController)instance).state446 = obj8;
                if (MillisTimer.hasElapsedImpl(((WardenExitController)instance).millisTimer41, 15000L)) {
                    ((WardenExitController)instance).statusMessage = "Не удалось подобрать оставшиеся ресурсы на точке дома";
                    return WardenExitController.Pickup.failed;
                } else {
                    return WardenExitController.Pickup.waiting;
                }
            }
        }
    }

    public static void execStep21(Object obj, Object obj2) {
        Object obj3 = obj;
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        int i = threadLocalRandom.nextInt(10);
        byte b;
        if (i < 7) {
            b = 1;
        } else {
            b = 2;
        }

        ArrayList obj4 = new ArrayList();
        int i2 = 1;

        while (true) {
            int obj5 = ((LocalPlayer)((WardenExitController)obj3).state443).inventoryMenu.slots.size();
            if (i2 >= obj5 || obj4.size() >= b) {
                if (!obj4.isEmpty()) {
                    Runnable obj7 = resolveRunnable258((WardenExitController)obj3, obj4, (Minecraft)obj2);
                    if (InventoryTransactions.run((Minecraft)obj2, obj7)) {
                        int obj8 = ((WardenExitController)obj3).count928 + 1;
                        ((WardenExitController)obj3).count928 = obj8;
                        MillisTimer.resetImpl(((WardenExitController)obj3).millisTimer42);
                        int i3 = threadLocalRandom.nextInt(60);
                        long l = 55 + i3;
                        ((WardenExitController)obj3).stamp309 = l;
                    }
                }

                return;
            }

            if (!((LocalPlayer)((WardenExitController)obj3).state443).inventoryMenu.getSlot(i2).getItem().isEmpty()) {
                Integer obj6 = i2;
                obj4.add(obj6);
            }

            i2++;
        }
    }

    public static boolean evalCheck16(Object obj) {
        float obj2 = ((LocalPlayerAccessor1)((Minecraft)obj).player).veylance$lastSentPitch();
        int i = obj2 != 89.0F ? (!Float.isNaN(obj2) && !Float.isNaN(89.0F) ? Float.compare(obj2, 89.0F) : -1) : 0;
        return i >= 0 && RotationController.check282(((Minecraft)obj).player);
    }

    public static Object runStep43(Object obj) {
        WardenExitController.Stage stage = WardenExitController.Stage.idle;
        ((WardenExitController)obj).stage = stage;
        ((WardenExitController)obj).state445 = null;
        ((WardenExitController)obj).entries102.clear();
        return WardenExitController.Pickup.complete;
    }

    public static boolean evalCheck227(Object obj) {
        Vec3 deltaMovement = ((Minecraft)obj).player.getDeltaMovement();
        if (!((Minecraft)obj).player.onGround()) {
            return false;
        }

        if (((Minecraft)obj).player.getAbilities().flying) {
            return false;
        }

        double x = deltaMovement.x;
        double x2 = deltaMovement.x;
        double d = x * x2;
        double z = deltaMovement.z;
        double z2 = deltaMovement.z;
        double d2 = z * z2;
        double d3 = d + d2;
        int i = d3 != 1.0E-4 ? (!Double.isNaN(d3) && !Double.isNaN(1.0E-4) ? Double.compare(d3, 1.0E-4) : 1) : 0;
        return i < 0;
    }

    public static boolean evalCheck255(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        for (Object obj5 : ((WardenExitController)obj).entries102) {
            ItemStack obj6 = (ItemStack)obj5;
            int i = 0;
            int i2 = 0;

            for (Object obj7 : ((WardenExitController)obj3).entries102) {
                ItemStack obj8 = (ItemStack)obj7;
                if (ItemStack.isSameItemSameComponents(obj8, obj6)) {
                    int count2 = obj8.getCount();
                    i += count2;
                }
            }

            int obj9 = 0;

            while (true) {
                int obj10 = ((Minecraft)obj4).player.inventoryMenu.slots.size();
                if (obj9 >= obj10) {
                    if (i2 < i) {
                        return false;
                    }
                    break;
                }

                ItemStack item = ((Minecraft)obj4).player.inventoryMenu.getSlot(obj9).getItem();
                if (!item.isEmpty() && ItemStack.isSameItemSameComponents(item, obj6)) {
                    int count = item.getCount();
                    i2 += count;
                }

                obj9++;
            }
        }

        return true;
    }

    public static boolean evalCheck364(Object obj) {
        Object obj2 = obj;
        int i = 1;

        while (true) {
            int obj3 = ((LocalPlayer)((WardenExitController)obj2).state443).inventoryMenu.slots.size();
            if (i >= obj3) {
                return true;
            }

            if (!((LocalPlayer)((WardenExitController)obj2).state443).inventoryMenu.getSlot(i).getItem().isEmpty()) {
                return false;
            }

            i++;
        }
    }

    public static void execStep860(Object obj, Object obj2) {
        WardenCommandSender.send((Minecraft)obj2, "hub");
        ContainerClickPackets.closeContainer(((Minecraft)obj2).player, 0);
        MillisTimer.resetImpl(((WardenExitController)obj).millisTimer39);
    }

    public static Runnable makeReturn295(WardenExitController wardenExitController, List list, Minecraft mc) {
        return () -> { WardenExitController.writeValue410(wardenExitController, list, mc); };
    }

    public static Predicate<ItemEntity> makeReturn296(WardenExitController wardenExitController) {
        return (_p0) -> WardenExitController.readValue559(wardenExitController, (ItemEntity)_p0);
    }

    public static Predicate<ItemStack> makeReturn297(ItemEntity itemEntity) {
        return (_p0) -> WardenExitController.readValue560(itemEntity, (ItemStack)_p0);
    }

    public static void writeValue410(WardenExitController wardenExitController, List list, Minecraft mc) {
        wardenExitController.lmb_throw_some_0(list, mc);
    }

    public static boolean readValue559(WardenExitController wardenExitController, ItemEntity itemEntity) {
        return wardenExitController.lmb_tick_pickup_0(itemEntity);
    }

    public static boolean readValue560(ItemEntity itemEntity, ItemStack stack) {
        return lmb_tick_pickup_1(itemEntity, stack);
    }

    public enum Pickup {
        waiting,
        complete,
        full,
        failed;

        public static Object resolveObject316(Object obj) {
            Enum obj2 = Enum.valueOf(WardenExitController.Pickup.class, (String)obj);
            return (WardenExitController.Pickup)obj2;
        }

        public static Object resolveObject613() {
            return (WardenExitController.Pickup[])values().clone();
        }

        public static Object resolveObject117() {
            WardenExitController.Pickup[] obj = new WardenExitController.Pickup[4];
            WardenExitController.Pickup waiting2 = waiting;
            obj[0] = waiting2;
            WardenExitController.Pickup complete2 = complete;
            obj[1] = complete2;
            WardenExitController.Pickup full2 = full;
            obj[2] = full2;
            WardenExitController.Pickup failed2 = failed;
            obj[3] = failed2;
            return obj;
        }
    }

    public enum Stage {
        idle,
        leaving,
        waiting,
        collecting;

        public static Object resolveObject(Object obj) {
            Enum obj2 = Enum.valueOf(WardenExitController.Stage.class, (String)obj);
            return (WardenExitController.Stage)obj2;
        }

        public static Object resolveObject121() {
            return (WardenExitController.Stage[])values().clone();
        }

        public static Object resolveObject595() {
            WardenExitController.Stage[] obj = new WardenExitController.Stage[4];
            WardenExitController.Stage idle2 = idle;
            obj[0] = idle2;
            WardenExitController.Stage leaving2 = leaving;
            obj[1] = leaving2;
            WardenExitController.Stage waiting2 = waiting;
            obj[2] = waiting2;
            WardenExitController.Stage collecting2 = collecting;
            obj[3] = collecting2;
            return obj;
        }
    }
}
