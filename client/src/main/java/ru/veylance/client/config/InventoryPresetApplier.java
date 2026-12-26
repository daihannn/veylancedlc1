package ru.veylance.client.config;
import ru.veylance.client.hud.NotificationsHudWidget;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.BundleContents;
import ru.veylance.client.util.RecordSupport;

public final class InventoryPresetApplier {
    public static final InventoryPresetApplier INSTANCE;
    private static final int count1043 = 40;
    private static final int count1044 = 4;
    private Object state524;
    private Object screen;
    private Object state525;
    private InventoryPresetApplier.Match matchMode = InventoryPresetApplier.Match.ITEM;
    private int count1045;
    private boolean enabled423;
    private final int[] countArray51 = new int[37];
    private final List entries110;
    private final ArrayDeque arrayDeque13;
    private final List entries111;
    private int count1046;
    private int completedSlots;
    private int count1047;
    private int totalSlots;
    private int count1048;
    private int count1049;
    private long stamp382;
    private long stamp383;
    private boolean active;
    private String resultMessage;

    private InventoryPresetApplier() {
        this.entries110 = new ArrayList();
        this.arrayDeque13 = new ArrayDeque();
        this.entries111 = new ArrayList();
        this.count1048 = -1;
        this.resultMessage = "";
    }

    public boolean isActive() {
        return isActiveImpl(this);
    }

    public boolean isActiveFor(Screen screen) {
        return isActiveForImpl(this, screen);
    }

    public int done() {
        return doneImpl(this);
    }

    public int total() {
        return totalImpl(this);
    }

    public int computeIndex138() {
        return runStep188(this);
    }

    public float progress() {
        return progressImpl(this);
    }

    public String result() {
        return (String)resultImpl(this);
    }

    public long computeKey19() {
        return runStep202(this);
    }

    public String start(
        Minecraft mc, Screen screen2, AbstractContainerMenu abstractContainerMenu, InventoryPreset inventoryPreset, InventoryPresetApplier.Match match, int i, boolean flag
    ) {
        return (String)startImpl(this, mc, screen2, abstractContainerMenu, inventoryPreset, match, i, flag);
    }

    public void stop() {
        stopImpl(this);
    }

    public void tick(Minecraft minecraft) {
        tickImpl(this, minecraft);
    }

    public static boolean isBundle(ItemStack stack) {
        return isBundleImpl(stack);
    }

    public static boolean matchesItem(ItemStack first_arg, ItemStack second_arg) {
        Object first = first_arg;
        Object second = second_arg;
        InventoryPresetApplier.Match item = InventoryPresetApplier.Match.ITEM;
        return runStep130(first, second, item);
        }

    public static int doneImpl(Object instance) {
        return ((InventoryPresetApplier)instance).completedSlots;
    }

    public static Object resultImpl(Object instance) {
        return ((InventoryPresetApplier)instance).resultMessage;
    }

    public static Object startImpl(Object instance, Object obj, Object obj2, Object obj3, Object obj4, Object obj5, int i, boolean flag) {
        Object obj6 = instance;
        Object obj7 = obj4;
        boolean flag2 = flag;
        stopImpl(instance);
        if (((Minecraft)obj).player != null && ((Minecraft)obj).gameMode != null && obj3 != null && obj4 != null) {
            if (!((AbstractContainerMenu)obj3).getCarried().isEmpty()) {
                return "Освободите курсор";
            }

            Arrays.fill(((InventoryPresetApplier)instance).countArray51, -1);
            ((InventoryPresetApplier)instance).entries110.clear();
            boolean flag3 = obj3 instanceof InventoryMenu;

            for (Object obj8 : ((AbstractContainerMenu)obj3).slots) {
                Slot obj9 = (Slot)obj8;
                boolean flag4 = obj9.container instanceof Inventory;
                if (flag4) {
                    int containerSlot = obj9.getContainerSlot();
                    if (containerSlot >= 0 && containerSlot < 36) {
                        int[] obj10 = ((InventoryPresetApplier)obj6).countArray51;
                        int index = obj9.index;
                        obj10[containerSlot] = index;
                    } else if (containerSlot == 40) {
                        int[] obj11 = ((InventoryPresetApplier)obj6).countArray51;
                        int index2 = obj9.index;
                        obj11[36] = index2;
                    }
                } else if (!flag3) {
                    List obj12 = ((InventoryPresetApplier)obj6).entries110;
                    Integer index3 = obj9.index;
                    obj12.add(index3);
                }
            }

            ((InventoryPresetApplier)obj6).totalSlots = 0;

            for (int i2 = 0; i2 < 37; i2++) {
                if (evalCheck356(obj6, i2, flag2) && InventoryPreset.hasSlotImpl(obj7, i2)) {
                    int totalSlots = ((InventoryPresetApplier)obj6).totalSlots + 1;
                    ((InventoryPresetApplier)obj6).totalSlots = totalSlots;
                }
            }

            if (((InventoryPresetApplier)obj6).totalSlots == 0) {
                return "Пресет пуст";
            }

            ((InventoryPresetApplier)obj6).state524 = obj3;
            ((InventoryPresetApplier)obj6).screen = obj2;
            ((InventoryPresetApplier)obj6).state525 = obj7;
            ((InventoryPresetApplier)obj6).matchMode = (InventoryPresetApplier.Match)obj5;
            int i3 = Math.max(0, i);
            ((InventoryPresetApplier)obj6).count1045 = i3;
            ((InventoryPresetApplier)obj6).enabled423 = flag2;
            ((InventoryPresetApplier)obj6).count1049 = 0;
            ((InventoryPresetApplier)obj6).count1047 = 0;
            ((InventoryPresetApplier)obj6).completedSlots = 0;
            ((InventoryPresetApplier)obj6).count1046 = 0;
            ((InventoryPresetApplier)obj6).count1048 = -1;
            ((InventoryPresetApplier)obj6).entries111.clear();
            ((InventoryPresetApplier)obj6).resultMessage = "";
            ((InventoryPresetApplier)obj6).active = true;
            ((InventoryPresetApplier)obj6).stamp382 = 0L;
            return null;
        } else {
            return "Нет данных";
        }
    }

    public static void stopImpl(Object instance) {
        ((InventoryPresetApplier)instance).active = false;
        ((InventoryPresetApplier)instance).arrayDeque13.clear();
        ((InventoryPresetApplier)instance).state524 = null;
        ((InventoryPresetApplier)instance).screen = null;
        ((InventoryPresetApplier)instance).state525 = null;
    }

    public static long runStep202(Object obj) {
        return ((InventoryPresetApplier)obj).stamp383;
    }

    public static boolean isBundleImpl(Object stack) {
        if (stack == null) {
            return false;
        }

        if (((ItemStack)stack).isEmpty()) {
            return false;
        }

        boolean obj = ((ItemStack)stack).getItem() instanceof BundleItem;
        if (obj) {
            return true;
        }

        DataComponentType bundleContents = DataComponents.BUNDLE_CONTENTS;
        return ((ItemStack)stack).has(bundleContents);
    }

    public static float progressImpl(Object instance) {
        int totalSlots = ((InventoryPresetApplier)instance).totalSlots;
        float f;
        if (totalSlots == 0) {
            f = 0.0F;
        } else {
            float completedSlots = ((InventoryPresetApplier)instance).completedSlots;
            float totalSlots2 = ((InventoryPresetApplier)instance).totalSlots;
            float f2 = completedSlots / totalSlots2;
            f = Math.min(1.0F, f2);
        }

        return f;
    }

    public static boolean isActiveImpl(Object instance) {
        return ((InventoryPresetApplier)instance).active;
    }

    public static boolean isActiveForImpl(Object instance, Object obj) {
        return ((InventoryPresetApplier)instance).active && ((InventoryPresetApplier)instance).screen == obj;
    }

    public static int runStep188(Object obj) {
        return ((InventoryPresetApplier)obj).count1047;
    }

    public static void tickImpl(Object instance, Object minecraft) {
        Object obj = instance;
        Object obj2 = minecraft;
        if (((InventoryPresetApplier)instance).active) {
            LocalPlayer player = ((Minecraft)minecraft).player;
            if (player != null && ((Minecraft)minecraft).gameMode != null) {
                Screen obj3 = ((Minecraft)minecraft).gui.screen();
                Object screen = ((InventoryPresetApplier)instance).screen;
                if (obj3 == screen) {
                    AbstractContainerMenu containerMenu = player.containerMenu;
                    Object obj4 = ((InventoryPresetApplier)instance).state524;
                    if (containerMenu == obj4) {
                        long obj5 = System.currentTimeMillis();
                        long l = ((InventoryPresetApplier)instance).stamp382;
                        if (Long.compare(obj5, l) < 0) {
                            return;
                        }

                        int obj6 = ((InventoryPresetApplier)instance).count1045;
                        byte b;
                        if (obj6 > 0) {
                            b = 1;
                        } else {
                            b = 4;
                        }

                        int obj7 = 0;

                        while (obj7 < b || ((InventoryPresetApplier)obj).count1045 <= 0 && !((InventoryPresetApplier)obj).arrayDeque13.isEmpty()) {
                            if (!((InventoryPresetApplier)obj).arrayDeque13.isEmpty()) {
                                Object obj8 = ((InventoryPresetApplier)obj).arrayDeque13.pollFirst();
                                InventoryPresetApplier.Click click2 = (InventoryPresetApplier.Click)obj8;
                                MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                                int containerId = ((AbstractContainerMenu)((InventoryPresetApplier)obj).state524).containerId;
                                int slotResult = InventoryPresetApplier.Click.slotImpl(click2);
                                int buttonResult = InventoryPresetApplier.Click.buttonImpl(click2);
                                Object inputResult = InventoryPresetApplier.Click.inputImpl(click2);
                                gameMode.handleContainerInput(containerId, slotResult, buttonResult, (ContainerInput)inputResult, player);
                                obj7++;
                                if (((InventoryPresetApplier)obj).count1045 > 0) {
                                    long obj9 = ((InventoryPresetApplier)obj).count1045;
                                    long l2 = obj5 + obj9;
                                    ((InventoryPresetApplier)obj).stamp382 = l2;
                                    return;
                                }
                            } else if (!((AbstractContainerMenu)((InventoryPresetApplier)obj).state524).getCarried().isEmpty()) {
                                int obj10 = ((InventoryPresetApplier)obj).count1049 + 1;
                                ((InventoryPresetApplier)obj).count1049 = obj10;
                                if (obj10 > 4) {
                                    execStep251(obj, "Курсор занят");
                                    return;
                                }

                                int obj11 = calcNum8(obj);
                                if (obj11 < 0) {
                                    execStep251(obj, "Нет места");
                                    return;
                                }

                                ArrayDeque obj12 = ((InventoryPresetApplier)obj).arrayDeque13;
                                ContainerInput pickup = ContainerInput.PICKUP;
                                InventoryPresetApplier.Click click = new InventoryPresetApplier.Click(obj11, 0, pickup);
                                obj12.addLast(click);
                            } else {
                                ((InventoryPresetApplier)obj).count1049 = 0;
                                int i = b - obj7;
                                boolean flag = obj7 > 0;
                                if (!evalCheck257(obj, obj2, player, i, flag)) {
                                    return;
                                }
                            }
                        }

                        if (((InventoryPresetApplier)obj).arrayDeque13.isEmpty()
                            && ((AbstractContainerMenu)((InventoryPresetApplier)obj).state524).getCarried().isEmpty()
                            && ((InventoryPresetApplier)obj).count1046 >= 37) {
                            execStep808(obj);
                        }

                        return;
                    }
                }
            }

            stopImpl(instance);
        }
    }

    public static int totalImpl(Object instance) {
        return ((InventoryPresetApplier)instance).totalSlots;
    }

    public static int calcNum8(Object obj) {
        Object obj2 = obj;
        int i = calcNum155(obj, true);
        if (i >= 0) {
            return i;
        }

        if (((InventoryPresetApplier)obj).count1048 >= 0) {
            int obj3 = ((InventoryPresetApplier)obj).count1048;
            int i2 = ((AbstractContainerMenu)((InventoryPresetApplier)obj).state524).slots.size();
            if (obj3 < i2) {
                Object obj4 = ((InventoryPresetApplier)obj).state524;
                int i3 = ((InventoryPresetApplier)obj).count1048;
                if (((AbstractContainerMenu)obj4).getSlot(i3).getItem().isEmpty()) {
                    return ((InventoryPresetApplier)obj).count1048;
                }
            }
        }

        int obj5 = calcNum155(obj, false);
        if (obj5 >= 0) {
            return obj5;
        }

        for (Object obj6 : ((InventoryPresetApplier)obj).entries110) {
            int obj7 = (Integer)obj6;
            boolean flag = ((AbstractContainerMenu)((InventoryPresetApplier)obj2).state524).getSlot(obj7).getItem().isEmpty();
            if (flag) {
                return obj7;
            }
        }

        return -1;
    }

    public static void execStep251(Object obj, Object obj2) {
        ((InventoryPresetApplier)obj).active = false;
        long l = System.currentTimeMillis();
        ((InventoryPresetApplier)obj).stamp383 = l;
        ((InventoryPresetApplier)obj).resultMessage = (String)obj2;
        NotificationsHudWidget.icon("Раскладка", (String)obj2, "", -39296, "layout");
        stopImpl(obj);
    }

    public static boolean runStep130(Object obj, Object obj2, Object obj3) {
        if (obj != null && !((ItemStack)obj).isEmpty() && obj2 != null && !((ItemStack)obj2).isEmpty()) {
            InventoryPresetApplier.Match item = InventoryPresetApplier.Match.ITEM;
            return obj3 == item
                ? ItemStack.isSameItem((ItemStack)obj, (ItemStack)obj2)
                : ItemStack.isSameItemSameComponents((ItemStack)obj, (ItemStack)obj2) || evalCheck50(obj, obj2);
        } else {
            return false;
        }
    }

    public static boolean evalCheck257(Object obj, Object obj2, Object obj3, int i, boolean flag) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        boolean flag2 = flag;

        while (((InventoryPresetApplier)obj4).count1046 < 37) {
            int obj7 = ((InventoryPresetApplier)obj4).count1046;
            int i2 = obj7 + 1;
            ((InventoryPresetApplier)obj4).count1046 = i2;
            if (InventoryPreset.hasSlotImpl(((InventoryPresetApplier)obj4).state525, obj7)) {
                boolean obj8 = ((InventoryPresetApplier)obj4).enabled423;
                if (evalCheck356(obj4, obj7, obj8)) {
                    Object stackResult = InventoryPreset.stackImpl(((InventoryPresetApplier)obj4).state525, obj7, obj5);
                    if (((ItemStack)stackResult).isEmpty()) {
                        int completedSlots = ((InventoryPresetApplier)obj4).completedSlots + 1;
                        ((InventoryPresetApplier)obj4).completedSlots = completedSlots;
                    } else {
                        Object obj9 = resolveObject474(obj4, obj6, obj7);
                        InventoryPresetApplier.Match matchMode = ((InventoryPresetApplier)obj4).matchMode;
                        boolean flag3 = runStep130(obj9, stackResult, matchMode);
                        if (flag3) {
                            int count = ((ItemStack)obj9).getCount();
                            int count2 = ((ItemStack)stackResult).getCount();
                            if (count >= count2) {
                                int completedSlots2 = ((InventoryPresetApplier)obj4).completedSlots + 1;
                                ((InventoryPresetApplier)obj4).completedSlots = completedSlots2;
                                continue;
                            }
                        }

                        int obj10;
                        if (flag3) {
                            obj10 = ((ItemStack)obj9).getCount();
                        } else {
                            obj10 = 0;
                        }

                        int obj11 = calcNum116(obj4, obj5, obj7, stackResult, obj10);
                        if (obj11 < 0) {
                            int completedSlots3 = ((InventoryPresetApplier)obj4).completedSlots + 1;
                            ((InventoryPresetApplier)obj4).completedSlots = completedSlots3;
                            if (!flag3) {
                                int obj12 = ((InventoryPresetApplier)obj4).count1047 + 1;
                                ((InventoryPresetApplier)obj4).count1047 = obj12;
                                String string = ((ItemStack)stackResult).getHoverName().getString();
                                if (!((InventoryPresetApplier)obj4).entries111.contains(string)) {
                                    ((InventoryPresetApplier)obj4).entries111.add(string);
                                }
                            }
                        } else {
                            Object obj13 = InventoryPresetApplier.Click.resolveObject217(obj4, obj6, obj7, obj11);
                            if (!((List)obj13).isEmpty()) {
                                if (flag2 && ((List)obj13).size() > i) {
                                    int obj15 = ((InventoryPresetApplier)obj4).count1046 - 1;
                                    ((InventoryPresetApplier)obj4).count1046 = obj15;
                                    return false;
                                }

                                ((InventoryPresetApplier)obj4).arrayDeque13.addAll((Collection)obj13);
                                int completedSlots4 = ((InventoryPresetApplier)obj4).completedSlots + 1;
                                ((InventoryPresetApplier)obj4).completedSlots = completedSlots4;
                                return true;
                            }

                            int completedSlots5 = ((InventoryPresetApplier)obj4).completedSlots + 1;
                            ((InventoryPresetApplier)obj4).completedSlots = completedSlots5;
                            if (!flag3) {
                                int obj14 = ((InventoryPresetApplier)obj4).count1047 + 1;
                                ((InventoryPresetApplier)obj4).count1047 = obj14;
                                String string2 = ((ItemStack)stackResult).getHoverName().getString();
                                if (!((InventoryPresetApplier)obj4).entries111.contains(string2)) {
                                    ((InventoryPresetApplier)obj4).entries111.add(string2);
                                }
                            }
                        }
                    }
                }
            }
        }

        execStep808(obj4);
        return false;
    }

    public static void execStep808(Object obj) {
        ((InventoryPresetApplier)obj).active = false;
        long l = System.currentTimeMillis();
        ((InventoryPresetApplier)obj).stamp383 = l;
        if (((InventoryPresetApplier)obj).count1047 == 0) {
            ((InventoryPresetApplier)obj).resultMessage = "Готово";
            NotificationsHudWidget.icon("Раскладка", "Инвентарь разложен", "", -9508952, "layout");
        } else {
            int obj2 = ((InventoryPresetApplier)obj).count1047;
            String resultMessage = ("Пропущено: " + obj2);
            ((InventoryPresetApplier)obj).resultMessage = resultMessage;
            int i = ((InventoryPresetApplier)obj).entries111.size();
            String str;
            if (i > 3) {
                List obj3 = ((InventoryPresetApplier)obj).entries111.subList(0, 3);
                str = (String.join(", ", obj3) + "…");
            } else {
                List obj4 = ((InventoryPresetApplier)obj).entries111;
                str = String.join(", ", obj4);
            }

            NotificationsHudWidget.icon("Раскладка", "Не хватило: ", str, -11413, "layout");
        }

        stopImpl(obj);
    }

    public static boolean evalCheck356(Object obj, int i, boolean flag) {
        boolean obj2 = flag;
        if (i != 36) {
            obj2 = ((InventoryPresetApplier)obj).countArray51[i] >= 0;
        }

        return obj2;
    }

    public static boolean evalCheck50(Object obj, Object obj2) {
        if (isBundleImpl(obj) && isBundleImpl(obj2)) {
            Item item = ((ItemStack)obj2).getItem();
            if (((ItemStack)obj).is(item)) {
                DataComponentType customName = DataComponents.CUSTOM_NAME;
                Object obj3 = ((ItemStack)obj).get(customName);
                DataComponentType customName2 = DataComponents.CUSTOM_NAME;
                Object obj4 = ((ItemStack)obj2).get(customName2);
                if (!Objects.equals(obj3, obj4)) {
                    return false;
                }

                DataComponentType customData = DataComponents.CUSTOM_DATA;
                Object obj5 = ((ItemStack)obj).get(customData);
                DataComponentType customData2 = DataComponents.CUSTOM_DATA;
                Object obj6 = ((ItemStack)obj2).get(customData2);
                return Objects.equals(obj5, obj6);
            }
        }

        return false;
    }

    public static void writeValue227(InventoryPresetApplier inventoryPresetApplier, int i) {
        inventoryPresetApplier.count1048 = i;
    }

    public static List readValue378(InventoryPresetApplier inventoryPresetApplier) {
        return inventoryPresetApplier.entries110;
    }

    public static Object readValue382(InventoryPresetApplier inventoryPresetApplier) {
        return inventoryPresetApplier.state524;
    }

    public static int[] readValue390(InventoryPresetApplier inventoryPresetApplier) {
        return inventoryPresetApplier.countArray51;
    }

    public static Object resolveObject474(Object obj, Object obj2, int i) {
        if (i == 36) {
            return ((LocalPlayer)obj2).getOffhandItem();
        }

        Object obj3 = ((InventoryPresetApplier)obj).state524;
        int i2 = ((InventoryPresetApplier)obj).countArray51[i];
        return ((AbstractContainerMenu)obj3).getSlot(i2).getItem();
    }

    public static int calcNum116(Object obj, Object obj2, int i, Object obj3, int i2) {
        Object obj4 = obj;
        Object obj5 = obj2;
        int i3 = i;
        Object obj6 = obj3;
        int i4 = i2;
        int i5 = -1;
        int minValue = Integer.MIN_VALUE;

        for (int i6 = 0; i6 < 36; i6++) {
            int obj7 = ((InventoryPresetApplier)obj4).countArray51[i6];
            if (obj7 >= 0 && i6 != i3) {
                ItemStack item2 = ((AbstractContainerMenu)((InventoryPresetApplier)obj4).state524).getSlot(obj7).getItem();
                InventoryPresetApplier.Match matchMode2 = ((InventoryPresetApplier)obj4).matchMode;
                if (runStep130(item2, obj6, matchMode2)) {
                    int count = item2.getCount();
                    if (count > i4) {
                        if (InventoryPreset.hasSlotImpl(((InventoryPresetApplier)obj4).state525, i6)) {
                            Object stackResult = InventoryPreset.stackImpl(((InventoryPresetApplier)obj4).state525, i6, obj5);
                            InventoryPresetApplier.Match matchMode3 = ((InventoryPresetApplier)obj4).matchMode;
                            if (runStep130(item2, stackResult, matchMode3)) {
                                continue;
                            }
                        }

                        int obj8 = calcNum152(item2, obj6);
                        int i7 = 1000 + obj8;
                        if (i7 > minValue) {
                            minValue = i7;
                            i5 = obj7;
                        }
                    }
                }
            }
        }

        for (Object obj9 : ((InventoryPresetApplier)obj4).entries110) {
            int obj10 = (Integer)obj9;
            ItemStack item = ((AbstractContainerMenu)((InventoryPresetApplier)obj4).state524).getSlot(obj10).getItem();
            InventoryPresetApplier.Match matchMode = ((InventoryPresetApplier)obj4).matchMode;
            if (runStep130(item, obj6, matchMode) && item.getCount() > i4) {
                int obj11 = calcNum152(item, obj6);
                if (obj11 > minValue) {
                    minValue = obj11;
                    i5 = obj10;
                }
            }
        }

        return i5;
    }

    public static int calcNum155(Object obj, boolean flag) {
        Object obj2 = obj;
        boolean flag2 = flag;

        for (int i = 0; i < 36; i++) {
            int obj3 = ((InventoryPresetApplier)obj2).countArray51[i];
            if (obj3 >= 0
                && (!flag2 || !InventoryPreset.hasSlotImpl(((InventoryPresetApplier)obj2).state525, i))
                && ((AbstractContainerMenu)((InventoryPresetApplier)obj2).state524).getSlot(obj3).getItem().isEmpty()) {
                return obj3;
            }
        }

        return -1;
    }

    public static int calcNum11(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        int i = -1;

        for (int i2 = 8; i2 >= 0; i2--) {
            if (((InventoryPresetApplier)obj4).countArray51[i2] >= 0) {
                ItemStack item = ((LocalPlayer)obj5).getInventory().getItem(i2);
                if (((Slot)obj6).mayPlace(item)) {
                    if (!InventoryPreset.hasSlotImpl(((InventoryPresetApplier)obj4).state525, i2)) {
                        return i2;
                    }

                    if (i < 0) {
                        i = i2;
                    }
                }
            }
        }

        return i;
    }

    public static int calcNum24(Object obj) {
        Object obj2 = obj;
        int i = -1;

        for (int i2 = 0; i2 < 9; i2++) {
            int obj3 = ((InventoryPresetApplier)obj2).countArray51[i2];
            if (obj3 >= 0 && ((AbstractContainerMenu)((InventoryPresetApplier)obj2).state524).getSlot(obj3).getItem().isEmpty()) {
                if (!InventoryPreset.hasSlotImpl(((InventoryPresetApplier)obj2).state525, i2)) {
                    return i2;
                }

                if (i < 0) {
                    i = i2;
                }
            }
        }

        return i;
    }

    public static int calcNum73(Object obj) {
        Object obj2 = obj;
        int i = -1;

        for (int i2 = 8; i2 >= 0; i2--) {
            if (((InventoryPresetApplier)obj2).countArray51[i2] >= 0) {
                if (!InventoryPreset.hasSlotImpl(((InventoryPresetApplier)obj2).state525, i2)) {
                    return i2;
                }

                if (i < 0) {
                    i = i2;
                }
            }
        }

        return i;
    }

    public static int calcNum84(Object obj, int i) {
        Object obj2 = obj;
        int i2 = i;

        for (int i3 = 0; i3 < 9; i3++) {
            if (((InventoryPresetApplier)obj2).countArray51[i3] == i2) {
                return i3;
            }
        }

        return -1;
    }

    public static int calcNum152(Object obj, Object obj2) {
        int obj3 = 0;
        if (ItemStack.isSameItemSameComponents((ItemStack)obj, (ItemStack)obj2)) {
            obj3 += 500;
        } else {
            DataComponentType customName = DataComponents.CUSTOM_NAME;
            if (((ItemStack)obj2).has(customName)) {
                DataComponentType customName2 = DataComponents.CUSTOM_NAME;
                Object obj4 = ((ItemStack)obj).get(customName2);
                DataComponentType customName3 = DataComponents.CUSTOM_NAME;
                Object obj5 = ((ItemStack)obj2).get(customName3);
                if (Objects.equals(obj4, obj5)) {
                    obj3 += 200;
                }
            }

            DataComponentType potionContents = DataComponents.POTION_CONTENTS;
            if (((ItemStack)obj2).has(potionContents)) {
                DataComponentType potionContents2 = DataComponents.POTION_CONTENTS;
                Object obj6 = ((ItemStack)obj).get(potionContents2);
                DataComponentType potionContents3 = DataComponents.POTION_CONTENTS;
                Object obj7 = ((ItemStack)obj2).get(potionContents3);
                if (Objects.equals(obj6, obj7)) {
                    obj3 += 150;
                }
            }

            DataComponentType storedEnchantments = DataComponents.STORED_ENCHANTMENTS;
            if (((ItemStack)obj2).has(storedEnchantments)) {
                DataComponentType storedEnchantments2 = DataComponents.STORED_ENCHANTMENTS;
                Object obj8 = ((ItemStack)obj).get(storedEnchantments2);
                DataComponentType storedEnchantments3 = DataComponents.STORED_ENCHANTMENTS;
                Object obj9 = ((ItemStack)obj2).get(storedEnchantments3);
                if (Objects.equals(obj8, obj9)) {
                    obj3 += 150;
                }
            }

            if (isBundleImpl(obj2) && evalCheck323(obj, obj2)) {
                obj3 += 150;
            }
        }

        int count = ((ItemStack)obj).getCount();
        int count2 = ((ItemStack)obj2).getCount();
        if (count >= count2) {
            obj3 += 100;
        }

        int count3 = ((ItemStack)obj).getCount();
        int count4 = ((ItemStack)obj2).getCount();
        int i = Math.abs(count3 - count4);
        return obj3 - i;
    }

    public static boolean evalCheck323(Object obj, Object obj2) {
        DataComponentType bundleContents = DataComponents.BUNDLE_CONTENTS;
        Object obj3 = ((ItemStack)obj).get(bundleContents);
        BundleContents bundleContents3 = (BundleContents)obj3;
        DataComponentType bundleContents2 = DataComponents.BUNDLE_CONTENTS;
        Object obj4 = ((ItemStack)obj2).get(bundleContents2);
        BundleContents bundleContents4 = (BundleContents)obj4;
        if (bundleContents3 == null || bundleContents4 == null) {
            return false;
        }

        if (!bundleContents3.isEmpty() && !bundleContents4.isEmpty()) {
            HashSet obj5 = new HashSet();

            for (Object obj6 : bundleContents3.items()) {
                Item item2 = ((ItemStackTemplate)obj6).create().getItem();
                obj5.add(item2);
            }

            HashSet obj7 = new HashSet();

            for (Object obj8 : bundleContents4.items()) {
                Item item = ((ItemStackTemplate)obj8).create().getItem();
                obj7.add(item);
            }

            return obj5.equals(obj7);
        } else {
            return bundleContents3.isEmpty() && bundleContents4.isEmpty();
        }
    }

    static {
        InventoryPresetApplier instance = new InventoryPresetApplier();
        INSTANCE = instance;
    }

    public record Click(int slot, int button, ContainerInput input) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText104((InventoryPresetApplier.Click)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum225((InventoryPresetApplier.Click)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public int slot() {
            return slotImpl(this);
        }

        public int button() {
            return buttonImpl(this);
        }

        public ContainerInput input() {
            return (ContainerInput)inputImpl(this);
        }

        private static String buildText104(InventoryPresetApplier.Click click) {
            return RecordSupport.toString(click, InventoryPresetApplier.Click.class, "slot;button;input", "1:slot\n1:button\n1:input");
        }

        private static int calcNum225(InventoryPresetApplier.Click click) {
            return RecordSupport.hashCode(click, InventoryPresetApplier.Click.class, "slot;button;input", "1:slot\n1:button\n1:input");
        }

        private static boolean evalCheck468(InventoryPresetApplier.Click click, Object obj) {
            return RecordSupport.equals(click, obj, InventoryPresetApplier.Click.class, "slot;button;input", "1:slot\n1:button\n1:input");
        }

        public static int buttonImpl(Object instance) {
            return ((InventoryPresetApplier.Click)instance).button;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck468((InventoryPresetApplier.Click)instance, obj);
        }

        public static Object inputImpl(Object instance) {
            return ((InventoryPresetApplier.Click)instance).input;
        }

        public static int slotImpl(Object instance) {
            return ((InventoryPresetApplier.Click)instance).slot;
        }

        public static Object resolveObject217(Object obj, Object obj2, int i, int i2) {
            InventoryPresetApplier.writeValue227((InventoryPresetApplier)obj, i2);
            List list = InventoryPresetApplier.readValue378((InventoryPresetApplier)obj);
            Integer i3 = i2;
            boolean flag = list.contains(i3);
            ItemStack item = ((AbstractContainerMenu)InventoryPresetApplier.readValue382((InventoryPresetApplier)obj)).getSlot(i2).getItem();
            Object obj3 = InventoryPresetApplier.resolveObject474(obj, obj2, i);
            boolean flag2;
            if (!InventoryPresetApplier.isBundleImpl(item) && !InventoryPresetApplier.isBundleImpl(obj3)) {
                flag2 = false;
            } else {
                flag2 = true;
            }

            Slot slot = ((AbstractContainerMenu)InventoryPresetApplier.readValue382((InventoryPresetApplier)obj)).getSlot(i2);
            if (i == 36) {
                if (flag && !((ItemStack)obj3).isEmpty()) {
                    int obj4 = InventoryPresetApplier.calcNum155(obj, true);
                    if (obj4 < 0) {
                        obj4 = InventoryPresetApplier.calcNum155(obj, false);
                    }

                    if (obj4 >= 0) {
                        ContainerInput swap = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click = new InventoryPresetApplier.Click(obj4, 40, swap);
                        ContainerInput swap2 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click2 = new InventoryPresetApplier.Click(i2, 40, swap2);
                        return List.of(click, click2);
                    }

                    if (!slot.mayPlace((ItemStack)obj3)) {
                        return List.of();
                    }
                }

                ContainerInput swap3 = ContainerInput.SWAP;
                return List.of(new InventoryPresetApplier.Click(i2, 40, swap3));
            } else if (i < 9) {
                if (flag && !((ItemStack)obj3).isEmpty()) {
                    int obj5 = InventoryPresetApplier.calcNum155(obj, true);
                    if (obj5 < 0) {
                        obj5 = InventoryPresetApplier.calcNum155(obj, false);
                    }

                    if (obj5 >= 0) {
                        ContainerInput swap4 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click3 = new InventoryPresetApplier.Click(obj5, i, swap4);
                        ContainerInput swap5 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click4 = new InventoryPresetApplier.Click(i2, i, swap5);
                        return List.of(click3, click4);
                    }

                    if (!slot.mayPlace((ItemStack)obj3)) {
                        return List.of();
                    }
                }

                ContainerInput swap6 = ContainerInput.SWAP;
                return List.of(new InventoryPresetApplier.Click(i2, i, swap6));
            } else {
                int obj6 = InventoryPresetApplier.readValue390((InventoryPresetApplier)obj)[i];
                int i4 = InventoryPresetApplier.calcNum84(obj, i2);
                if (i4 >= 0) {
                    ContainerInput swap7 = ContainerInput.SWAP;
                    return List.of(new InventoryPresetApplier.Click(obj6, i4, swap7));
                }

                int obj7 = InventoryPresetApplier.calcNum24(obj);
                if (obj7 >= 0) {
                    if (!((ItemStack)obj3).isEmpty() && !flag) {
                        ContainerInput swap8 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click5 = new InventoryPresetApplier.Click(i2, obj7, swap8);
                        ContainerInput swap9 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click6 = new InventoryPresetApplier.Click(obj6, obj7, swap9);
                        ContainerInput swap10 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click7 = new InventoryPresetApplier.Click(i2, obj7, swap10);
                        return List.of(click5, click6, click7);
                    } else {
                        ContainerInput swap11 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click8 = new InventoryPresetApplier.Click(i2, obj7, swap11);
                        ContainerInput swap12 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click9 = new InventoryPresetApplier.Click(obj6, obj7, swap12);
                        return List.of(click8, click9);
                    }
                } else if (!flag) {
                    if (!flag2 && ((ItemStack)obj3).isEmpty()) {
                        ContainerInput pickup = ContainerInput.PICKUP;
                        InventoryPresetApplier.Click click10 = new InventoryPresetApplier.Click(i2, 0, pickup);
                        ContainerInput pickup2 = ContainerInput.PICKUP;
                        InventoryPresetApplier.Click click11 = new InventoryPresetApplier.Click(obj6, 0, pickup2);
                        return List.of(click10, click11);
                    }

                    int obj8 = InventoryPresetApplier.calcNum73(obj);
                    if (obj8 >= 0) {
                        ContainerInput swap13 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click12 = new InventoryPresetApplier.Click(i2, obj8, swap13);
                        ContainerInput swap14 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click13 = new InventoryPresetApplier.Click(obj6, obj8, swap14);
                        ContainerInput swap15 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click14 = new InventoryPresetApplier.Click(i2, obj8, swap15);
                        return List.of(click12, click13, click14);
                    }

                    if (flag2) {
                        return List.of();
                    }

                    ContainerInput pickup3 = ContainerInput.PICKUP;
                    InventoryPresetApplier.Click click15 = new InventoryPresetApplier.Click(i2, 0, pickup3);
                    ContainerInput pickup4 = ContainerInput.PICKUP;
                    InventoryPresetApplier.Click click16 = new InventoryPresetApplier.Click(obj6, 0, pickup4);
                    ContainerInput pickup5 = ContainerInput.PICKUP;
                    InventoryPresetApplier.Click click17 = new InventoryPresetApplier.Click(i2, 0, pickup5);
                    return List.of(click15, click16, click17);
                } else if (((ItemStack)obj3).isEmpty()) {
                    if (!flag2) {
                        ContainerInput pickup6 = ContainerInput.PICKUP;
                        InventoryPresetApplier.Click click18 = new InventoryPresetApplier.Click(i2, 0, pickup6);
                        ContainerInput pickup7 = ContainerInput.PICKUP;
                        InventoryPresetApplier.Click click19 = new InventoryPresetApplier.Click(obj6, 0, pickup7);
                        return List.of(click18, click19);
                    }

                    int obj9 = InventoryPresetApplier.calcNum73(obj);
                    if (obj9 < 0) {
                        return List.of();
                    }

                    ContainerInput swap16 = ContainerInput.SWAP;
                    InventoryPresetApplier.Click click20 = new InventoryPresetApplier.Click(obj6, obj9, swap16);
                    ContainerInput swap17 = ContainerInput.SWAP;
                    InventoryPresetApplier.Click click21 = new InventoryPresetApplier.Click(i2, obj9, swap17);
                    ContainerInput swap18 = ContainerInput.SWAP;
                    InventoryPresetApplier.Click click22 = new InventoryPresetApplier.Click(obj6, obj9, swap18);
                    return List.of(click20, click21, click22);
                } else {
                    int obj10 = InventoryPresetApplier.calcNum155(obj, true);
                    if (obj10 < 0) {
                        obj10 = InventoryPresetApplier.calcNum155(obj, false);
                    }

                    if (obj10 >= 0) {
                        if (!flag2) {
                            ContainerInput pickup8 = ContainerInput.PICKUP;
                            InventoryPresetApplier.Click click23 = new InventoryPresetApplier.Click(i2, 0, pickup8);
                            ContainerInput pickup9 = ContainerInput.PICKUP;
                            InventoryPresetApplier.Click click24 = new InventoryPresetApplier.Click(obj6, 0, pickup9);
                            ContainerInput pickup10 = ContainerInput.PICKUP;
                            InventoryPresetApplier.Click click25 = new InventoryPresetApplier.Click(obj10, 0, pickup10);
                            return List.of(click23, click24, click25);
                        }

                        int obj11 = InventoryPresetApplier.calcNum73(obj);
                        if (obj11 < 0) {
                            return List.of();
                        }

                        ContainerInput swap19 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click26 = new InventoryPresetApplier.Click(obj10, obj11, swap19);
                        ContainerInput swap20 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click27 = new InventoryPresetApplier.Click(i2, obj11, swap20);
                        ContainerInput swap21 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click28 = new InventoryPresetApplier.Click(obj6, obj11, swap21);
                        ContainerInput swap22 = ContainerInput.SWAP;
                        InventoryPresetApplier.Click click29 = new InventoryPresetApplier.Click(obj10, obj11, swap22);
                        return List.of(click26, click27, click28, click29);
                    } else {
                        if (!slot.mayPlace((ItemStack)obj3)) {
                            return List.of();
                        }

                        int obj12 = InventoryPresetApplier.calcNum11(obj, obj2, slot);
                        if (obj12 >= 0) {
                            ContainerInput swap23 = ContainerInput.SWAP;
                            InventoryPresetApplier.Click click30 = new InventoryPresetApplier.Click(i2, obj12, swap23);
                            ContainerInput swap24 = ContainerInput.SWAP;
                            InventoryPresetApplier.Click click31 = new InventoryPresetApplier.Click(obj6, obj12, swap24);
                            ContainerInput swap25 = ContainerInput.SWAP;
                            InventoryPresetApplier.Click click32 = new InventoryPresetApplier.Click(i2, obj12, swap25);
                            return List.of(click30, click31, click32);
                        }

                        if (flag2) {
                            return List.of();
                        }

                        ContainerInput pickup11 = ContainerInput.PICKUP;
                        InventoryPresetApplier.Click click33 = new InventoryPresetApplier.Click(i2, 0, pickup11);
                        ContainerInput pickup12 = ContainerInput.PICKUP;
                        InventoryPresetApplier.Click click34 = new InventoryPresetApplier.Click(obj6, 0, pickup12);
                        ContainerInput pickup13 = ContainerInput.PICKUP;
                        InventoryPresetApplier.Click click35 = new InventoryPresetApplier.Click(i2, 0, pickup13);
                        return List.of(click33, click34, click35);
                    }
                }
            }
        }
    }

    public enum Match {
        ITEM,
        EXACT;

        public static Object resolveObject248(Object obj) {
            Enum obj2 = Enum.valueOf(InventoryPresetApplier.Match.class, (String)obj);
            return (InventoryPresetApplier.Match)obj2;
        }

        public static Object resolveObject68() {
            return (InventoryPresetApplier.Match[])values().clone();
        }

        public static Object resolveObject678() {
            InventoryPresetApplier.Match[] obj = new InventoryPresetApplier.Match[2];
            InventoryPresetApplier.Match item = ITEM;
            obj[0] = item;
            InventoryPresetApplier.Match exact = EXACT;
            obj[1] = exact;
            return obj;
        }
    }
}
