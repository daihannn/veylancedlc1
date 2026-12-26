package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import org.apache.commons.lang3.StringUtils;

public final class WardenModifierTimers {
    private final Map timersByItem;
    private final Map durationSecondsByItem;
    private final List entries103;
    private final Set activatedItems;
    private Object pendingItem;

    public WardenModifierTimers() {
        this.timersByItem = new HashMap();
        Item item = Items.ENDER_PEARL;
        Integer i = 86400000;
        Item item2 = Items.FEATHER;
        Integer i2 = 10800000;
        Map map = Map.of(item, i, item2, i2);
        this.durationSecondsByItem = map;
        this.entries103 = new ArrayList();
        this.activatedItems = new HashSet();
        Map map2 = this.timersByItem;
        Item item3 = Items.ENDER_PEARL;
        MillisTimer millisTimer = new MillisTimer();
        map2.put(item3, millisTimer);
        Map map3 = this.timersByItem;
        Item item4 = Items.FEATHER;
        MillisTimer millisTimer2 = new MillisTimer();
        map3.put(item4, millisTimer2);
    }

    public MillisTimer timer(Item var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = ((WardenModifierTimers)instance).timersByItem.get(obj);
        return (MillisTimer)((MillisTimer)obj2);
        }

    public boolean active(Item item) {
        return activeImpl(this, item);
    }

    public void markPending(Item item) {
        markPendingImpl(this, item);
    }

    public void observeChat(String message) {
        observeChatImpl(this, message);
    }

    public void observe_slot(ItemStack stack, ItemStack stack2) {
        observe_slotImpl(this, stack, stack2);
    }

    public static boolean is_modifier(ItemStack stack) {
        return is_modifierImpl(stack);
    }

    private static boolean lmb_is_modifier_1(String var0_arg) {
        Object obj = var0_arg;
        return ((String)obj).startsWith("modificator");
        }

    private static Optional lmb_is_modifier_0(CompoundTag var0_arg) {
        Object obj = var0_arg;
        return (Optional)(((CompoundTag)obj).getString("minecraft:ftid"));
        }

    private static boolean lmb_observe_slot_1(MillisTimer var0_arg) {
        Object obj = var0_arg;
        boolean flag = MillisTimer.isDueImpl(obj);
        return !flag;
        }

    private static String lmb_observe_slot_0(Component var0_arg) {
        Object obj = var0_arg;
        return (String)(((Component)obj).getString());
        }

    private static Function<Component, String> resolveFunction26() {
        return ((Function)((_p0) -> WardenModifierTimers.readValue459((Component)_p0)));
    }

    private static Predicate<MillisTimer> resolvePredicate175() {
        return ((Predicate)((_p0) -> WardenModifierTimers.readValue460((MillisTimer)_p0)));
    }

    private static Function<CompoundTag, Optional> resolveFunction55() {
        return ((Function)((_p0) -> WardenModifierTimers.readValue461((CompoundTag)_p0)));
    }

    private static Predicate<String> resolvePredicate51() {
        return ((Predicate)((_p0) -> WardenModifierTimers.readValue462((String)_p0)));
    }

    public static boolean activeImpl(Object instance, Object obj) {
        if (!((WardenModifierTimers)instance).activatedItems.contains(obj)) {
            return false;
        }

        Object obj2 = ((WardenModifierTimers)instance).timersByItem.get(obj);
        return !MillisTimer.isDueImpl((MillisTimer)obj2);
    }

    public static void markPendingImpl(Object instance, Object item) {
        ((WardenModifierTimers)instance).pendingItem = item;
    }

    public static boolean is_modifierImpl(Object obj) {
        DataComponentType obj2 = DataComponents.CUSTOM_DATA;
        CustomData customData = CustomData.EMPTY;
        Object obj3 = ((ItemStack)obj).getOrDefault(obj2, customData);
        Optional opt = ((CustomData)obj3).copyTag().getCompound("PublicBukkitValues");
        Function func = resolveFunction55();
        Optional opt2 = opt.flatMap(func);
        Predicate pred = resolvePredicate51();
        return opt2.filter(pred).isPresent();
    }

    public static void observeChatImpl(Object instance, Object message) {
        if (((String)message).equals("[✔]  Модификатор активирован успешно!")) {
            MillisTimer obj = new MillisTimer();
            MillisTimer.setElapsedMillisImpl(obj, -100L);
            ((WardenModifierTimers)instance).entries103.add(obj);
            if (((WardenModifierTimers)instance).pendingItem != null) {
                Map obj2 = ((WardenModifierTimers)instance).timersByItem;
                Object obj3 = ((WardenModifierTimers)instance).pendingItem;
                Object obj4 = obj2.get(obj3);
                MillisTimer millisTimer = (MillisTimer)obj4;
                Map map = ((WardenModifierTimers)instance).durationSecondsByItem;
                Object obj5 = ((WardenModifierTimers)instance).pendingItem;
                Object obj6 = map.get(obj5);
                long l = -(Integer)obj6;
                MillisTimer.setElapsedMillisImpl(millisTimer, l);
                Set set = ((WardenModifierTimers)instance).activatedItems;
                Object obj7 = ((WardenModifierTimers)instance).pendingItem;
                set.add(obj7);
                ((WardenModifierTimers)instance).pendingItem = null;
            }
        } else if (((String)message).startsWith("● ")) {
            String obj8 = StringUtils.substringBetween((String)message, " Модификатор ", " - осталось: ");
            if (obj8 != null) {
                byte obj9 = -1;
                int i = obj8.hashCode();
                switch (i) {
                    case 1534864644:
                        if (obj8.equals("телепортации")) {
                            obj9 = 0;
                        }
                        break;
                    case 2091420291:
                        if (obj8.equals("полёта")) {
                            obj9 = 1;
                        }
                }
                Item obj4 = switch (obj9) {
                    case 0 -> Items.ENDER_PEARL;
                    case 1 -> Items.FEATHER;
                    default -> null;
                };
                if (obj4 != null) {
                    String obj10 = StringUtils.substringBetween((String)message, " - осталось:", "с");
                    if (obj10 != null) {
                        String[] obj11 = obj10.replace("д", "").replace("ч", "").replace("м", "").replace("с", "").strip().split("\\s+");
                        int i2 = calcNum15(obj11, 4) * 24;
                        int i3 = calcNum15(obj11, 3);
                        int i4 = (i2 + i3) * 60;
                        int i5 = calcNum15(obj11, 2);
                        int i6 = (i4 + i5) * 60;
                        int i7 = calcNum15(obj11, 1);
                        int i8 = i6 + i7;
                        Object obj12 = ((WardenModifierTimers)instance).timersByItem.get(obj4);
                        MillisTimer millisTimer2 = (MillisTimer)obj12;
                        long l2 = -i8 * 1000;
                        MillisTimer.setElapsedMillisImpl(millisTimer2, l2);
                        if (i8 > 0) {
                            ((WardenModifierTimers)instance).activatedItems.add(obj4);
                        } else {
                            ((WardenModifierTimers)instance).activatedItems.remove(obj4);
                        }
                    }
                }
            }
        }
    }

    public static void observe_slotImpl(Object instance, Object obj, Object obj2) {
        Map obj3 = ((WardenModifierTimers)instance).timersByItem;
        Item item = ((ItemStack)obj2).getItem();
        if (obj3.containsKey(item) && is_modifierImpl(obj2)) {
            DataComponentType obj4 = DataComponents.LORE;
            ItemLore itemLore = ItemLore.EMPTY;
            Object obj5 = ((ItemStack)obj2).getOrDefault(obj4, itemLore);
            Stream stream2 = ((ItemLore)obj5).lines().stream();
            Function func = resolveFunction26();
            Stream stream3 = stream2.map(func);
            List list = stream3.toList();
            if (list.size() >= 13) {
                Object obj6 = list.getLast();
                String str = (String)obj6;
                if (str.startsWith("Осталось: ")) {
                    String obj7 = StringUtils.substringBetween(str, " ", "д");
                    String str2;
                    if (obj7 == null) {
                        str2 = "";
                    } else {
                        str2 = obj7;
                    }

                    String obj8 = (str2 + " ");
                    String str3 = StringUtils.substringBetween(str, obj8, "ч");
                    String str4;
                    if (str3 == null) {
                        str4 = "";
                    } else {
                        str4 = str3;
                    }

                    String obj9 = (str4 + " ");
                    String str5 = StringUtils.substringBetween(str, obj9, "м");
                    int i = calcNum6(obj7) * 1440;
                    int i2 = calcNum6(str3) * 60;
                    int i3 = i + i2;
                    int i4 = calcNum6(str5);
                    int i5 = i3 + i4;
                    Map map2 = ((WardenModifierTimers)instance).timersByItem;
                    Item item2 = ((ItemStack)obj2).getItem();
                    Object obj10 = map2.get(item2);
                    MillisTimer millisTimer = (MillisTimer)obj10;
                    long l = -i5 * 60000;
                    MillisTimer.setElapsedMillisImpl(millisTimer, l);
                }
            }
        } else {
            if (((ItemStack)obj2).isEmpty() && is_modifierImpl(obj)) {
                List obj11 = ((WardenModifierTimers)instance).entries103;
                Predicate pred = resolvePredicate175();
                if (obj11.removeIf(pred)) {
                    Map obj12 = ((WardenModifierTimers)instance).timersByItem;
                    Item item3 = ((ItemStack)obj).getItem();
                    Object obj13 = obj12.get(item3);
                    MillisTimer millisTimer2 = (MillisTimer)obj13;
                    if (millisTimer2 != null) {
                        Map obj14 = ((WardenModifierTimers)instance).durationSecondsByItem;
                        Item item4 = ((ItemStack)obj).getItem();
                        Object obj15 = obj14.get(item4);
                        long l2 = -(Integer)obj15;
                        MillisTimer.setElapsedMillisImpl(millisTimer2, l2);
                    }

                    return;
                }
            }
        }
    }

    public static int calcNum6(Object obj) {
        return obj != null && !((String)obj).isEmpty() ? Integer.parseInt((String)obj) : 0;

    }

    public static int calcNum15(Object obj, int i) {
        int obj2 = Array.getLength(obj);
        int i2;
        if (obj2 >= i) {
            int obj3 = Array.getLength(obj) - i;
            i2 = Integer.parseInt((String)((Object[])obj)[obj3]);
        } else {
            i2 = 0;
        }

        return i2;

    }

    public static String readValue459(Component component) {
        return lmb_observe_slot_0(component);
    }

    public static boolean readValue460(MillisTimer millisTimer) {
        return lmb_observe_slot_1(millisTimer);
    }

    public static Optional readValue461(CompoundTag compoundTag) {
        return lmb_is_modifier_0(compoundTag);
    }

    public static boolean readValue462(String str) {
        return lmb_is_modifier_1(str);
    }

}
