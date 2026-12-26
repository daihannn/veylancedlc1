package ru.veylance.client.util;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ContainerItemIcons {
    private static final Object itemIdByLabel;
    private static final Object iconCache;

    private ContainerItemIcons() {
    }

    public static ItemStack icon(String label) {
        return (ItemStack)iconImpl(label);
    }

    public static ItemStack main(List contents_arg) {
        Object contents = contents_arg;
        Object empty = ItemStack.EMPTY;
        int i = -1;

        for (Object obj : (List)contents) {
            BaseDataset.Content obj2 = (BaseDataset.Content)obj;
            Object iconResult = iconImpl(BaseDataset.Content.nameImpl(obj2));
            if (!((ItemStack)iconResult).isEmpty() && BaseDataset.Content.countImpl(obj2) > i) {
                empty = iconResult;
                i = BaseDataset.Content.countImpl(obj2);
            }
        }

        return (ItemStack)(empty);
        }

    private static ItemStack lmb_icon_0(String var0_arg) {
        Object obj = var0_arg;
        Object obj2 = ((Map)itemIdByLabel).get(obj);
        String str = (String)obj2;
        if (str == null) {
            return (ItemStack)(ItemStack.EMPTY);
        }

        DefaultedRegistry item = BuiltInRegistries.ITEM;
        Identifier id = Identifier.withDefaultNamespace(str);
        Object obj3 = item.getValue(id);
        Item item2 = (Item)obj3;
        if (item2 != null) {
            Item air = Items.AIR;
            if (item2 != air) {
                return (ItemStack)(new ItemStack(item2));
            }
        }

        return (ItemStack)(ItemStack.EMPTY);
        }

    private static Function<String, ItemStack> resolveFunction50() {
        return ((Function)((_p0) -> ContainerItemIcons.readValue524((String)_p0)));
    }

    public static Object iconImpl(Object label) {
        Object iconCache2 = iconCache;
        Function func = resolveFunction50();
        Object obj = ((Map)iconCache2).computeIfAbsent(label, func);
        return (ItemStack)obj;
    }

    public static ItemStack readValue524(String str) {
        return lmb_icon_0(str);
    }

    static {
        Entry[] obj = new Entry[20];
        Entry entry2 = Map.entry("Сундук", "chest");
        obj[0] = entry2;
        Entry entry3 = Map.entry("Сундук-ловушка", "trapped_chest");
        obj[1] = entry3;
        Entry entry4 = Map.entry("Окисленный медный сундук", "oxidized_copper_chest");
        obj[2] = entry4;
        Entry entry5 = Map.entry("Шалкеровый ящик", "shulker_box");
        obj[3] = entry5;
        Entry entry6 = Map.entry("Бочка", "barrel");
        obj[4] = entry6;
        Entry entry7 = Map.entry("Воронка", "hopper");
        obj[5] = entry7;
        Entry entry8 = Map.entry("Зельеварка", "brewing_stand");
        obj[6] = entry8;
        Entry entry9 = Map.entry("Печь", "furnace");
        obj[7] = entry9;
        Entry entry10 = Map.entry("Плавильная печь", "blast_furnace");
        obj[8] = entry10;
        Entry entry11 = Map.entry("Коптильня", "smoker");
        obj[9] = entry11;
        Entry entry12 = Map.entry("Поршень", "piston");
        obj[10] = entry12;
        Entry entry13 = Map.entry("Липкий поршень", "sticky_piston");
        obj[11] = entry13;
        Entry entry14 = Map.entry("Наблюдатель", "observer");
        obj[12] = entry14;
        Entry entry15 = Map.entry("Раздатчик", "dispenser");
        obj[13] = entry15;
        Entry entry16 = Map.entry("Выбрасыватель", "dropper");
        obj[14] = entry16;
        Entry entry17 = Map.entry("Сборщик", "crafter");
        obj[15] = entry17;
        Entry entry18 = Map.entry("Рассадник монстров", "spawner");
        obj[16] = entry18;
        Entry entry19 = Map.entry("Крестьянин", "villager_spawn_egg");
        obj[17] = entry19;
        Entry entry20 = Map.entry("Кошка", "cat_spawn_egg");
        obj[18] = entry20;
        Entry entry21 = Map.entry("Железный голем", "iron_golem_spawn_egg");
        obj[19] = entry21;
        Map itemIdByLabel2 = Map.ofEntries(obj);
        itemIdByLabel = itemIdByLabel2;
        HashMap iconCache2 = new HashMap();
        iconCache = iconCache2;
    }

}
