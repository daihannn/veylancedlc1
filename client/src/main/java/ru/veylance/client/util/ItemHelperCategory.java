package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public final class ItemHelperCategory {
    public final String label187;
    public final String label190;
    public final List entries24;
    private ItemHelperGoods goods1;

    public ItemHelperCategory(String str, String str2, ItemHelperGoods goods) {
        this.entries24 = new ArrayList();
        this.label187 = str;
        this.label190 = str2;
        this.goods1 = goods;
    }

    public ItemStack iconStack() {
        return (ItemStack)iconStackImpl(this);
    }

    public static Object iconStackImpl(Object instance) {
        ItemHelperGoods obj = ((ItemHelperCategory)instance).goods1;
        Object obj2;
        if (obj == null) {
            obj2 = ItemStack.EMPTY;
        } else {
            obj2 = ItemHelperGoods.stackImpl(((ItemHelperCategory)instance).goods1);
        }

        return obj2;
    }

    public static void execStep489(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj3;
        Object obj5 = ItemHelper.resolveObject714(obj2);
        ItemHelperCategory category = new ItemHelperCategory((String)obj, (String)null, (ItemHelperGoods)obj5);
        int i = Array.getLength(obj3);

        for (int i2 = 0; i2 < i; i2++) {
            Object obj6 = ItemHelper.resolveObject714(((Object[])obj4)[i2]);
            if (obj6 != null) {
                category.entries24.add(obj6);
            }
        }

        ItemHelper.entries27.add(category);

    }
}
