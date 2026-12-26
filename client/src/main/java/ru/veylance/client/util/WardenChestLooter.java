package ru.veylance.client.util;

import java.lang.reflect.Array;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WardenChestLooter {
    private static final Object state451;
    private final MillisTimer millisTimer46;
    private final MillisTimer millisTimer47;
    private final MillisTimer millisTimer48;
    private final MillisTimer millisTimer49;
    private final MillisTimer millisTimer50;
    private final MillisTimer millisTimer51;
    private volatile boolean active;
    private volatile int count931;
    private int count932;
    private long[] stampArray5;
    private int count933;
    private int count934;
    private boolean enabled320;
    private boolean enabled321;
    private boolean enabled322;
    private boolean enabled323;
    private Object chestPosition;
    private int targetAnarchy;
    private int openingCycle;
    private int count935;
    private String statusMessage;

    public WardenChestLooter() {
        this.millisTimer46 = new MillisTimer();
        this.millisTimer47 = new MillisTimer();
        this.millisTimer48 = new MillisTimer();
        this.millisTimer49 = new MillisTimer();
        this.millisTimer50 = new MillisTimer();
        this.millisTimer51 = new MillisTimer();
        this.count931 = -1;
        this.count933 = -1;
        this.statusMessage = "";
    }

    public void start(Vec3 chestPosition, int anarchy, int openingCycle) {
        startImpl(this, chestPosition, anarchy, openingCycle);
    }

    public boolean active() {
        return activeImpl(this);
    }

    public boolean check198() {
        return runStep93(this);
    }

    public boolean check193() {
        return runStep258(this);
    }

    public boolean check191(int i) {
        return runStep297(this, i);
    }

    public boolean check196() {
        return runStep388(this);
    }

    public boolean check195() {
        return runStep344(this);
    }

    public boolean check194() {
        return runStep205(this);
    }

    public String status() {
        return (String)statusImpl(this);
    }

    public void process230(boolean flag) {
        execStep938(this, flag);
    }

    public boolean check192() {
        return runStep363(this);
    }

    public Vec3 chestPosition() {
        return (Vec3)chestPositionImpl(this);
    }

    public int anarchy() {
        return anarchyImpl(this);
    }

    public int openingCycle() {
        return openingCycleImpl(this);
    }

    public void update126(Minecraft mc, Packet packet) {
        execStep752(this, mc, packet);
    }

    public boolean check197(Minecraft mc) {
        return runStep277(this, mc);
    }

    public void cancel(Minecraft mc) {
        cancelImpl(this, mc);
    }

    public static boolean activeImpl(Object instance) {
        return ((WardenChestLooter)instance).active;
    }

    public static int anarchyImpl(Object instance) {
        return ((WardenChestLooter)instance).targetAnarchy;
    }

    public static void cancelImpl(Object instance, Object obj) {
        if (((WardenChestLooter)instance).active) {
            runStep166(instance, obj);
        }

        ((WardenChestLooter)instance).chestPosition = null;
        ((WardenChestLooter)instance).stampArray5 = (long[])null;
    }

    public static void startImpl(Object instance, Object obj, int i, int i2) {
        ((WardenChestLooter)instance).chestPosition = obj;
        ((WardenChestLooter)instance).targetAnarchy = i;
        ((WardenChestLooter)instance).openingCycle = i2;
        ((WardenChestLooter)instance).count931 = -1;
        ((WardenChestLooter)instance).count932 = 0;
        ((WardenChestLooter)instance).count933 = -1;
        ((WardenChestLooter)instance).enabled320 = false;
        ((WardenChestLooter)instance).enabled321 = false;
        ((WardenChestLooter)instance).enabled322 = false;
        ((WardenChestLooter)instance).enabled323 = false;
        ((WardenChestLooter)instance).count935 = 0;
        ((WardenChestLooter)instance).statusMessage = "";
        MillisTimer.resetImpl(((WardenChestLooter)instance).millisTimer46);
        MillisTimer.resetImpl(((WardenChestLooter)instance).millisTimer49);
        MillisTimer.setElapsedMillisImpl(((WardenChestLooter)instance).millisTimer51, 60L);
        ((WardenChestLooter)instance).active = true;
    }

    public static int openingCycleImpl(Object instance) {
        return ((WardenChestLooter)instance).openingCycle;
    }

    public static boolean runStep297(Object obj, int i) {
        return ((WardenChestLooter)obj).active && ((WardenChestLooter)obj).count935 > 0 && i > 0;
    }

    public static Object statusImpl(Object instance) {
        return ((WardenChestLooter)instance).statusMessage;
    }

    public static boolean runStep363(Object obj) {
        return ((WardenChestLooter)obj).enabled322;
    }

    public static Object chestPositionImpl(Object instance) {
        return ((WardenChestLooter)instance).chestPosition;
    }

    public static boolean runStep258(Object obj) {
        return ((WardenChestLooter)obj).active;
    }

    public static void execStep752(Object obj, Object obj2, Object obj3) {
        if (((WardenChestLooter)obj).active && ((Minecraft)obj2).player != null) {
            boolean obj4 = obj3 instanceof ClientboundOpenScreenPacket;
            if (obj4) {
                ClientboundOpenScreenPacket obj5 = (ClientboundOpenScreenPacket)obj3;
                AbstractContainerMenu containerMenu = ((Minecraft)obj2).player.containerMenu;
                InventoryMenu inventoryMenu = ((Minecraft)obj2).player.inventoryMenu;
                int i;
                if (containerMenu != inventoryMenu) {
                    i = containerMenu.slots.size() - 36;
                } else {
                    i = 0;
                }

                int containerId = obj5.getContainerId();
                int i2 = ((WardenChestLooter)obj).count931;
                if (containerId != i2 && i > 0) {
                    if (((WardenChestLooter)obj).count933 < 0) {
                        int obj6 = calcNum67(obj2);
                        ((WardenChestLooter)obj).count933 = obj6;
                        int i3 = ((WardenChestLooter)obj).count933;
                        ((WardenChestLooter)obj).count934 = i3;
                    }

                    ((WardenChestLooter)obj).count932 = i;
                    int i4 = ((WardenChestLooter)obj).count932;
                    long[] longs = new long[i4];
                    ((WardenChestLooter)obj).stampArray5 = longs;
                    ((WardenChestLooter)obj).enabled320 = false;
                    ((WardenChestLooter)obj).enabled323 = false;
                    MillisTimer.resetImpl(((WardenChestLooter)obj).millisTimer50);
                    MillisTimer.resetImpl(((WardenChestLooter)obj).millisTimer47);
                    MillisTimer.resetImpl(((WardenChestLooter)obj).millisTimer48);
                    int containerId2 = obj5.getContainerId();
                    ((WardenChestLooter)obj).count931 = containerId2;
                }
            } else {
                boolean obj7 = obj3 instanceof ClientboundContainerSetContentPacket;
                if (obj7) {
                    ClientboundContainerSetContentPacket obj8 = (ClientboundContainerSetContentPacket)obj3;
                    int i5 = obj8.containerId();
                    int i6 = ((WardenChestLooter)obj).count931;
                    if (i5 == i6) {
                        int obj9 = obj8.items().size();
                        int i7 = ((WardenChestLooter)obj).count932;
                        if (obj9 < i7) {
                            return;
                        }

                        if (!((WardenChestLooter)obj).enabled320) {
                            MillisTimer.resetImpl(((WardenChestLooter)obj).millisTimer48);
                            MillisTimer.resetImpl(((WardenChestLooter)obj).millisTimer50);
                        }

                        ((WardenChestLooter)obj).enabled320 = true;
                        MillisTimer.resetImpl(((WardenChestLooter)obj).millisTimer47);
                        execStep310(obj, obj2);
                        return;
                    }
                }

                boolean obj10 = obj3 instanceof ClientboundContainerSetSlotPacket;
                if (obj10) {
                    ClientboundContainerSetSlotPacket obj11 = (ClientboundContainerSetSlotPacket)obj3;
                    int containerId3 = obj11.getContainerId();
                    int i8 = ((WardenChestLooter)obj).count931;
                    if (containerId3 == i8) {
                        if (obj11.getSlot() >= 0) {
                            int slot = obj11.getSlot();
                            int i9 = ((WardenChestLooter)obj).count932;
                            if (slot < i9) {
                                if (!((WardenChestLooter)obj).enabled320) {
                                    ((WardenChestLooter)obj).enabled320 = true;
                                    MillisTimer.resetImpl(((WardenChestLooter)obj).millisTimer48);
                                    MillisTimer.resetImpl(((WardenChestLooter)obj).millisTimer50);
                                }

                                if (((WardenChestLooter)obj).stampArray5 != null) {
                                    int slot2 = obj11.getSlot();
                                    int length = Array.getLength(((WardenChestLooter)obj).stampArray5);
                                    if (slot2 < length) {
                                        long[] obj12 = ((WardenChestLooter)obj).stampArray5;
                                        int slot3 = obj11.getSlot();
                                        obj12[slot3] = 0L;
                                    }
                                }
                            }
                        }

                        MillisTimer.resetImpl(((WardenChestLooter)obj).millisTimer47);
                        execStep310(obj, obj2);
                    } else if (obj11.getContainerId() == 0) {
                        execStep310(obj, obj2);
                    }
                }

                boolean obj13 = obj3 instanceof ClientboundSetPlayerInventoryPacket;
                if (obj13) {
                    execStep310(obj, obj2);
                }
            }
        }

    }

    public static void execStep938(Object obj, boolean flag) {
        if (flag) {
            int obj2 = ((WardenChestLooter)obj).count935 + 1;
            ((WardenChestLooter)obj).count935 = obj2;
            MillisTimer.resetImpl(((WardenChestLooter)obj).millisTimer49);
        }
    }

    public static boolean runStep205(Object obj) {
        return ((WardenChestLooter)obj).enabled320;
    }

    public static boolean runStep344(Object obj) {
        return ((WardenChestLooter)obj).enabled321;
    }

    public static boolean runStep388(Object obj) {
        return runStep93(obj)
            && !MillisTimer.hasElapsedImpl(((WardenChestLooter)obj).millisTimer46, 2000L)
            && MillisTimer.pollImpl(((WardenChestLooter)obj).millisTimer49, 300L);
    }

    public static boolean runStep277(Object obj, Object obj2) {
        Object obj3 = obj;
        if (!((WardenChestLooter)obj).active) {
            return false;
        }

        if (runStep93(obj) && MillisTimer.hasElapsedImpl(((WardenChestLooter)obj).millisTimer46, 2000L)) {
            return runStep166(obj, obj2);
        }

        if (((WardenChestLooter)obj).count931 >= 0 && !((WardenChestLooter)obj).enabled320 && MillisTimer.hasElapsedImpl(((WardenChestLooter)obj).millisTimer50, 1500L)) {
            return runStep166(obj, obj2);
        }

        if (((WardenChestLooter)obj).count931 >= 0) {
            int containerId = ((Minecraft)obj2).player.containerMenu.containerId;
            int i = ((WardenChestLooter)obj).count931;
            if (containerId != i) {
                execStep310(obj, obj2);
                return runStep166(obj, obj2);
            }
        }

        AbstractContainerMenu containerMenu = ((Minecraft)obj2).player.containerMenu;
        if (((WardenChestLooter)obj).enabled320) {
            InventoryMenu inventoryMenu = ((Minecraft)obj2).player.inventoryMenu;
            if (containerMenu != inventoryMenu) {
                int obj4 = containerMenu.slots.size();
                int i2 = ((WardenChestLooter)obj).count932 + 36;
                if (obj4 >= i2) {
                    execStep310(obj, obj2);
                    boolean flag = false;
                    boolean flag2 = false;
                    long l = System.currentTimeMillis();
                    int i3 = 0;

                    while (true) {
                        int obj5 = ((WardenChestLooter)obj3).count932;
                        if (i3 >= obj5) {
                            break;
                        }

                        ItemStack item = containerMenu.getSlot(i3).getItem();
                        if (!item.isEmpty() && !WardenLootFilter.shouldDiscard(item)) {
                            flag = true;
                            int i4 = ((WardenChestLooter)obj3).count932;
                            if (evalCheck311(containerMenu, i4, item)) {
                                flag2 = true;
                                long l2 = ((WardenChestLooter)obj3).stampArray5[i3];
                                if (Long.compare(l, l2) >= 0 && MillisTimer.hasElapsedImpl(((WardenChestLooter)obj3).millisTimer51, 45L)) {
                                    long[] obj6 = ((WardenChestLooter)obj3).stampArray5;
                                    long l3 = l + 250L;
                                    obj6[i3] = l3;
                                    MillisTimer.resetImpl(((WardenChestLooter)obj3).millisTimer51);
                                    MillisTimer.resetImpl(((WardenChestLooter)obj3).millisTimer47);
                                    ((WardenChestLooter)obj3).enabled323 = true;
                                    if (((Minecraft)obj2).gameMode != null) {
                                        MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                                        int i5 = ((WardenChestLooter)obj3).count931;
                                        ContainerInput quickMove = ContainerInput.QUICK_MOVE;
                                        LocalPlayer player = ((Minecraft)obj2).player;
                                        gameMode.handleContainerInput(i5, i3, 0, quickMove, player);
                                    }
                                    break;
                                }
                            }
                        }

                        i3++;
                    }

                    if (flag) {
                        if (!flag2) {
                            ((WardenChestLooter)obj3).enabled322 = true;
                            return runStep166(obj3, obj2);
                        }

                        if (MillisTimer.hasElapsedImpl(((WardenChestLooter)obj3).millisTimer48, 5000L)) {
                            ((WardenChestLooter)obj3).statusMessage = "Сервер не подтвердил перенос предметов из сундука";
                            return runStep166(obj3, obj2);
                        }

                        return true;
                    }

                    if (MillisTimer.hasElapsedImpl(((WardenChestLooter)obj3).millisTimer50, 200L) && MillisTimer.hasElapsedImpl(((WardenChestLooter)obj3).millisTimer47, 150L)) {
                        return runStep166(obj3, obj2);
                    }

                    return true;
                }
            }
        }

        return true;
    }

    public static boolean runStep93(Object obj) {
        return ((WardenChestLooter)obj).active && ((WardenChestLooter)obj).count931 < 0;
    }

    public static void execStep310(Object obj, Object obj2) {
        if (((WardenChestLooter)obj).enabled320 && ((Minecraft)obj2).player != null) {
            int obj3;
            label20: {
                label19: {
                    obj3 = calcNum67(obj2);
                    if (((WardenChestLooter)obj).count933 >= 0) {
                        int obj4 = ((WardenChestLooter)obj).count933;
                        if (obj3 > obj4) {
                            break label19;
                        }
                    }

                    int obj5 = ((WardenChestLooter)obj).count934;
                    if (obj3 <= obj5) {
                        break label20;
                    }
                }

                ((WardenChestLooter)obj).enabled321 = true;
                MillisTimer.resetImpl(((WardenChestLooter)obj).millisTimer48);
            }

            ((WardenChestLooter)obj).count934 = obj3;
        }
    }

    public static int calcNum67(Object obj) {
        Object obj2 = obj;
        int i = 0;

        for (int i2 = 9; i2 < 45; i2++) {
            int count = ((Minecraft)obj2).player.inventoryMenu.getSlot(i2).getItem().getCount();
            i += count;
        }

        return i;
    }

    public static boolean runStep166(Object obj, Object obj2) {
        if (((WardenChestLooter)obj).count933 >= 0 && ((Minecraft)obj2).player != null) {
            int obj3 = calcNum67(obj2);
            int i = ((WardenChestLooter)obj).count933;
            boolean flag = obj3 > i;
            ((WardenChestLooter)obj).enabled321 = flag;
        } else {
            execStep310(obj, obj2);
        }

        ((WardenChestLooter)obj).active = false;
        if (!((WardenChestLooter)obj).enabled320) {
            Object obj4 = state451;
            Object[] args = new Object[3];
            Object chestPosition = ((WardenChestLooter)obj).chestPosition;
            args[0] = chestPosition;
            Integer targetAnarchy = ((WardenChestLooter)obj).targetAnarchy;
            args[1] = targetAnarchy;
            Integer i2 = ((WardenChestLooter)obj).count935;
            args[2] = i2;
            ((Logger)obj4).info("Сундук {} на анархии {}: отправлено попыток открытия {}, содержимое от сервера не получено", args);
        }

        if (((Minecraft)obj2).player != null && ((WardenChestLooter)obj).count931 >= 0) {
            int containerId = ((Minecraft)obj2).player.containerMenu.containerId;
            int i3 = ((WardenChestLooter)obj).count931;
            if (containerId == i3) {
                ((Minecraft)obj2).player.closeContainer();
            }
        }

        return false;
    }

    public static boolean evalCheck311(Object obj, int i, Object obj2) {
        Object obj3 = obj;
        int i2 = i;
        Object obj4 = obj2;
        if (((ItemStack)obj2).isEmpty()) {
            return false;
        }

        while (true) {
            int obj5 = ((AbstractContainerMenu)obj3).slots.size();
            if (i2 >= obj5) {
                return false;
            }

            Slot slot = ((AbstractContainerMenu)obj3).getSlot(i2);
            ItemStack item = slot.getItem();
            if (item.isEmpty()) {
                break;
            }

            if (ItemStack.isSameItemSameComponents(item, (ItemStack)obj4)) {
                int count = item.getCount();
                int maxStackSize = slot.getMaxStackSize((ItemStack)obj4);
                if (count < maxStackSize) {
                    break;
                }
            }

            i2++;
        }

        return true;
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/auto-warden");
        state451 = logger;
    }
}
