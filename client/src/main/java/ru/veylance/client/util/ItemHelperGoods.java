package ru.veylance.client.util;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ItemHelperGoods {
    public final String label203;
    public final String label204;
    public final List entries26;
    public final ItemHelperDonate donate1;
    private Object state88;
    private Object state89;
    private Object state90;
    private Object state91;
    private Object state92;

    public ItemHelperGoods(String str, String str2, List list) {
        this(str, str2, list, null);
    }

    public ItemHelperGoods(ItemHelperDonate donate) {
        this(donate.label192, "", List.of(), donate);
    }

    private ItemHelperGoods(String str, String str2, List list, ItemHelperDonate donate) {
        String obj = str2;
        this.label203 = str;
        if (str2 == null) {
            obj = "";
        }

        this.label204 = obj;
        List list2;
        if (list == null) {
            list2 = List.of();
        } else {
            list2 = List.copyOf(list);
        }

        this.entries26 = list2;
        this.donate1 = donate;
    }

    public String key() {
        return (String)keyImpl(this);
    }

    public ItemStack stack() {
        return (ItemStack)stackImpl(this);
    }

    public boolean valid() {
        return validImpl(this);
    }

    public String name() {
        return (String)nameImpl(this);
    }

    public String query() {
        return (String)queryImpl(this);
    }

    public String id() {
        return (String)resolveObject414(this);
    }

    public boolean matches(String str) {
        return matchesImpl(this, str);
    }

    public static Object resolveObject414(Object obj) {
        boolean obj2 = ((ItemHelperGoods)obj).label203.startsWith("minecraft:");
        String str;
        if (obj2) {
            String obj3 = ((ItemHelperGoods)obj).label203;
            int i = "minecraft:".length();
            str = obj3.substring(i);
        } else {
            str = ((ItemHelperGoods)obj).label203;
        }

        if (((ItemHelperGoods)obj).donate1 != null) {
            boolean obj4 = ((ItemHelperGoods)obj).donate1.label201.isEmpty();
            String str2;
            if (obj4) {
                str2 = "FunTime";
            } else {
                str2 = ((ItemHelperGoods)obj).donate1.label201;
            }

            return (str + " · " + str2);
        } else {
            boolean obj5 = ((ItemHelperGoods)obj).label204.isEmpty();
            String str3;
            if (obj5) {
                str3 = ((ItemHelperGoods)obj).label203;
            } else {
                String obj6 = ((ItemHelperGoods)obj).label203;
                String str4 = ((ItemHelperGoods)obj).label204;
                str3 = (obj6 + " · " + str4);
            }

            return str3;
        }
    }

    public static Object keyImpl(Object instance) {
        if (((ItemHelperGoods)instance).state91 == null) {
            ItemHelperDonate obj = ((ItemHelperGoods)instance).donate1;
            String str;
            if (obj != null) {
                String obj2 = ((ItemHelperGoods)instance).donate1.label191;
                str = ("ft:" + obj2);
            } else {
                String obj3 = ((ItemHelperGoods)instance).label203;
                String str2 = ((ItemHelperGoods)instance).label204;
                List list = ((ItemHelperGoods)instance).entries26;
                str = ItemHelper.key(obj3, str2, list);
            }

            ((ItemHelperGoods)instance).state91 = str;
        }

        return ((ItemHelperGoods)instance).state91;
    }

    public static boolean matchesImpl(Object instance, Object obj) {
        if (((ItemHelperGoods)instance).state92 == null) {
            Object obj2 = nameImpl(instance);
            String str = ((ItemHelperGoods)instance).label203;
            ItemHelperDonate donate = ((ItemHelperGoods)instance).donate1;
            String str2;
            if (donate != null) {
                String obj3 = ((ItemHelperGoods)instance).donate1.label191;
                str2 = (" " + obj3 + " funtime фантайм");
            } else {
                str2 = "";
            }

            String obj4 = ItemHelper.readValue957((obj2 + " " + str + str2));
            ((ItemHelperGoods)instance).state92 = obj4;
        }

        return ((String)((ItemHelperGoods)instance).state92).contains((CharSequence)obj);
    }

    public static Object nameImpl(Object instance) {
        if (((ItemHelperGoods)instance).state89 == null) {
            ItemHelperDonate obj = ((ItemHelperGoods)instance).donate1;
            String str;
            if (obj != null) {
                str = ((ItemHelperGoods)instance).donate1.label194;
            } else {
                Object obj2 = stackImpl(instance);
                String str2 = ((ItemHelperGoods)instance).label204;
                List list = ((ItemHelperGoods)instance).entries26;
                str = ItemHelper.name((ItemStack)obj2, str2, list);
            }

            ((ItemHelperGoods)instance).state89 = str;
        }

        return ((ItemHelperGoods)instance).state89;
    }

    public static Object queryImpl(Object instance) {
        if (((ItemHelperGoods)instance).state90 == null) {
            ItemHelperDonate obj = ((ItemHelperGoods)instance).donate1;
            String str;
            if (obj != null) {
                str = ((ItemHelperGoods)instance).donate1.label195;
            } else if (((ItemStack)stackImpl(instance)).isEmpty()) {
                str = ((ItemHelperGoods)instance).label203;
            } else {
                Item obj2 = ((ItemStack)stackImpl(instance)).getItem();
                Object obj3 = stackImpl(instance);
                str = obj2.getName((ItemStack)obj3).getString();
            }

            ((ItemHelperGoods)instance).state90 = str;
        }

        return ((ItemHelperGoods)instance).state90;
    }

    public static Object stackImpl(Object instance) {
        if (((ItemHelperGoods)instance).state88 == null) {
            ItemHelperDonate obj = ((ItemHelperGoods)instance).donate1;
            Object obj2;
            if (obj != null) {
                obj2 = ItemHelperDonate.stackImpl(((ItemHelperGoods)instance).donate1);
            } else {
                String obj3 = ((ItemHelperGoods)instance).label203;
                String str = ((ItemHelperGoods)instance).label204;
                List list = ((ItemHelperGoods)instance).entries26;
                obj2 = ItemHelper.stack(obj3, str, list);
            }

            ((ItemHelperGoods)instance).state88 = obj2;
        }

        return ((ItemHelperGoods)instance).state88;
    }

    public static boolean validImpl(Object instance) {
        boolean obj = ((ItemStack)stackImpl(instance)).isEmpty();
        return !obj;
    }
}
