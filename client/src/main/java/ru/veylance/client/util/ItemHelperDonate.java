package ru.veylance.client.util;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class ItemHelperDonate {
    public final String label191;
    public final String label192;
    public final String label194;
    public String label195;
    public String label196;
    public String label197;
    public String label201;
    public final List entries25;
    public boolean enabled62;
    public boolean enabled63;
    public int count188;
    public float ratio222;
    public Object state86;
    private Object state87;

    public ItemHelperDonate(String str, String str2, String str3, boolean flag) {
        String obj = str;
        boolean flag2 = flag;
        this.label197 = "";
        this.entries25 = new ArrayList();
        this.count188 = -1;
        this.ratio222 = -1.0F;
        this.label191 = str;
        this.label192 = str2;
        this.label194 = str3;
        this.label195 = str3;
        this.label196 = ItemHelper.norm(str3);
        if (!flag2) {
            obj = "";
        }

        this.label201 = obj;
    }

    public ItemHelperDonate query(String str) {
        return (ItemHelperDonate)queryImpl(this, str);
    }

    public ItemHelperDonate match(String str) {
        return (ItemHelperDonate)matchImpl(this, str);
    }

    public ItemHelperDonate lore(String str) {
        return (ItemHelperDonate)loreImpl(this, str);
    }

    public ItemHelperDonate server(String str) {
        return (ItemHelperDonate)serverImpl(this, str);
    }

    public ItemHelperDonate glint() {
        return (ItemHelperDonate)glintImpl(this);
    }

    public ItemHelperDonate model(float f) {
        return (ItemHelperDonate)modelImpl(this, f);
    }

    public ItemHelperDonate head(String str) {
        return (ItemHelperDonate)headImpl(this, str);
    }

    public ItemHelperDonate unbreakable() {
        return (ItemHelperDonate)unbreakableImpl(this);
    }

    public ItemHelperDonate color(int i) {
        return (ItemHelperDonate)colorImpl(this, i);
    }

    public ItemHelperDonate ench(String str) {
        return (ItemHelperDonate)enchImpl(this, str);
    }

    public Item itemType() {
        return (Item)itemTypeImpl(this);
    }

    public ItemStack stack() {
        return (ItemStack)stackImpl(this);
    }

    public boolean matches(ItemStack stack) {
        return matchesImpl(this, stack);
    }

    private Boolean lmb_marked_0(Integer var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        int i = (Integer)obj2 & 16777215;
        int i2 = ((ItemHelperDonate)obj).count188;
        boolean flag = i != i2;
        return (Boolean)(flag);
        }

    private static Function<Integer, Boolean> resolveFunction60(ItemHelperDonate donate) {
        return makeReturn557(donate);
    }

    public static Object colorImpl(Object instance, int i) {
        ((ItemHelperDonate)instance).count188 = i;
        return instance;
    }

    public static Object enchImpl(Object instance, Object obj) {
        List obj2 = ((ItemHelperDonate)instance).entries25;
        List list = Arrays.asList(((String)obj).split(","));
        obj2.addAll(list);
        ((ItemHelperDonate)instance).enabled62 = true;
        return instance;
    }

    public static Object glintImpl(Object instance) {
        ((ItemHelperDonate)instance).enabled62 = true;
        return instance;
    }

    public static Object headImpl(Object instance, Object obj) {
        ((ItemHelperDonate)instance).state86 = obj;
        return instance;
    }

    public static Object itemTypeImpl(Object instance) {
        Identifier obj = Identifier.tryParse(((ItemHelperDonate)instance).label192);
        Item item;
        if (obj == null) {
            item = Items.AIR;
        } else {
            Object obj2 = BuiltInRegistries.ITEM.getValue(obj);
            item = (Item)obj2;
        }

        return item;
    }

    public static Object loreImpl(Object instance, Object obj) {
        String obj2 = ItemHelper.norm((String)obj);
        ((ItemHelperDonate)instance).label197 = obj2;
        return instance;
    }

    public static Object matchImpl(Object instance, Object obj) {
        String obj2 = ItemHelper.norm((String)obj);
        ((ItemHelperDonate)instance).label196 = obj2;
        return instance;
    }

    public static boolean matchesImpl(Object instance, Object obj) {
        if (!((ItemStack)obj).isEmpty()) {
            Item obj2 = ((ItemStack)obj).getItem();
            Object obj3 = itemTypeImpl(instance);
            if (obj2 == obj3) {
                String obj4 = ItemHelper.serverId((ItemStack)obj);
                if (!obj4.isEmpty() && !((ItemHelperDonate)instance).label201.isEmpty()) {
                    String obj5 = ((ItemHelperDonate)instance).label201;
                    return obj4.equals(obj5) && ItemHelper.evalCheck96(instance, obj) && evalCheck348(instance, obj);
                }

                if (evalCheck348(instance, obj) && ItemHelper.evalCheck96(instance, obj) && evalCheck317(instance, obj)) {
                    if (evalCheck362(instance)) {
                        return true;
                    }

                    DataComponentType obj6 = DataComponents.CUSTOM_NAME;
                    Object obj7 = ((ItemStack)obj).get(obj6);
                    Component component = (Component)obj7;
                    if (component == null) {
                        return false;
                    }

                    if (!ItemHelper.readValue940(component)) {
                        return false;
                    }

                    String obj8 = ItemHelper.norm(ItemHelper.readValue943(component));
                    String str = ((ItemHelperDonate)instance).label196;
                    return ItemHelper.readValue944(obj8, str);
                }

                return false;
            }
        }

        return false;
    }

    public static Object modelImpl(Object instance, float f) {
        ((ItemHelperDonate)instance).ratio222 = f;
        return instance;
    }

    public static Object queryImpl(Object instance, Object obj) {
        ((ItemHelperDonate)instance).label195 = (String)obj;
        return instance;
    }

    public static Object serverImpl(Object instance, Object obj) {
        ((ItemHelperDonate)instance).label201 = (String)obj;
        return instance;
    }

    public static Object stackImpl(Object instance) {
        if (((ItemHelperDonate)instance).state87 != null) {
            return ((ItemHelperDonate)instance).state87;
        }

        ItemStack obj = AutoBuyManager.stackOf(((ItemHelperDonate)instance).label192);
        if (obj.isEmpty()) {
            return obj;
        }

        if (((ItemHelperDonate)instance).count188 >= 0) {
            DataComponentType obj2 = DataComponents.POTION_CONTENTS;
            Optional opt = Optional.empty();
            Optional opt2 = Optional.of(((ItemHelperDonate)instance).count188);
            List list = List.of();
            Optional opt3 = Optional.empty();
            PotionContents potionContents = new PotionContents(opt, opt2, list, opt3);
            obj.set(obj2, potionContents);
        }

        if (((ItemHelperDonate)instance).enabled62) {
            DataComponentType obj3 = DataComponents.ENCHANTMENT_GLINT_OVERRIDE;
            Boolean flag = true;
            obj.set(obj3, flag);
        }

        float obj4 = ((ItemHelperDonate)instance).ratio222;
        int i = obj4 != 0.0F ? (!Float.isNaN(obj4) && !Float.isNaN(0.0F) ? Float.compare(obj4, 0.0F) : -1) : 0;
        if (i >= 0) {
            DataComponentType obj5 = DataComponents.CUSTOM_MODEL_DATA;
            List list2 = List.of(((ItemHelperDonate)instance).ratio222);
            List list3 = List.of();
            List list4 = List.of();
            List list5 = List.of();
            CustomModelData customModelData = new CustomModelData(list2, list3, list4, list5);
            obj.set(obj5, customModelData);
        }

        if (((ItemHelperDonate)instance).state86 != null) {
            DataComponentType obj6 = DataComponents.PROFILE;
            ResolvableProfile resolvableProfile = ItemHelper.readValue952((String)((ItemHelperDonate)instance).state86);
            obj.set(obj6, resolvableProfile);
        }

        ((ItemHelperDonate)instance).state87 = obj;
        return obj;
    }

    public static Object unbreakableImpl(Object instance) {
        ((ItemHelperDonate)instance).enabled63 = true;
        ((ItemHelperDonate)instance).enabled62 = true;
        return instance;
    }

    public static boolean evalCheck317(Object obj, Object obj2) {
        if (((ItemHelperDonate)obj).enabled63) {
            DataComponentType obj3 = DataComponents.UNBREAKABLE;
            if (!((ItemStack)obj2).has(obj3)) {
                return false;
            }
        }

        if (!((ItemHelperDonate)obj).entries25.isEmpty()) {
            DataComponentType obj4 = DataComponents.ENCHANTMENTS;
            Object obj5 = ((ItemStack)obj2).get(obj4);
            ItemEnchantments itemEnchantments = (ItemEnchantments)obj5;
            if (itemEnchantments == null) {
                return false;
            }

            for (Object obj6 : ((ItemHelperDonate)obj).entries25) {
                String[] obj7 = ((String)obj6).split("=");
                boolean flag = obj7[0].contains(":");
                Object obj8;
                if (flag) {
                    obj8 = obj7[0];
                } else {
                    Object obj9 = obj7[0];
                    obj8 = ("minecraft:" + obj9);
                }

                int obj10 = Array.getLength(obj7);
                int i;
                if (obj10 > 1) {
                    i = Integer.parseInt(obj7[1]);
                } else {
                    i = 1;
                }

                boolean obj11 = false;

                for (Object obj12 : itemEnchantments.entrySet()) {
                    Entry obj13 = (Entry)obj12;
                    Object obj14 = obj13.getKey();
                    Optional opt = ((Holder)obj14).unwrapKey();
                    if (opt.isPresent()) {
                        Object obj15 = opt.get();
                        if (((ResourceKey)obj15).identifier().toString().equals(obj8) && obj13.getIntValue() >= i) {
                            obj11 = true;
                            break;
                        }
                    }
                }

                if (!obj11) {
                    return false;
                }
            }
        }

        label106: {
            Item obj16 = Items.TOTEM_OF_UNDYING;
            if (!((ItemStack)obj2).is(obj16)) {
                Item obj17 = Items.PLAYER_HEAD;
                if (!((ItemStack)obj2).is(obj17)) {
                    break label106;
                }
            }

            DataComponentType obj18 = DataComponents.ATTRIBUTE_MODIFIERS;
            Object obj19 = ((ItemStack)obj2).get(obj18);
            ItemAttributeModifiers itemAttributeModifiers = (ItemAttributeModifiers)obj19;
            if (itemAttributeModifiers == null) {
                return false;
            }

            if (itemAttributeModifiers.modifiers().isEmpty()) {
                return false;
            }
        }

        if (((ItemHelperDonate)obj).count188 < 0) {
            return true;
        }

        DataComponentType obj20 = DataComponents.POTION_CONTENTS;
        Object obj21 = ((ItemStack)obj2).get(obj20);
        PotionContents potionContents = (PotionContents)obj21;
        return potionContents == null ? false : !potionContents.customEffects().isEmpty();

    }

    public static boolean evalCheck348(Object obj, Object obj2) {
        float obj3 = ((ItemHelperDonate)obj).ratio222;
        int i = obj3 != 0.0F ? (!Float.isNaN(obj3) && !Float.isNaN(0.0F) ? Float.compare(obj3, 0.0F) : -1) : 0;
        if (i >= 0) {
            DataComponentType obj4 = DataComponents.CUSTOM_MODEL_DATA;
            Object obj5 = ((ItemStack)obj2).get(obj4);
            CustomModelData customModelData = (CustomModelData)obj5;
            if (customModelData == null) {
                return false;
            }

            if (customModelData.floats().isEmpty()) {
                return false;
            }

            Object obj6 = customModelData.floats().getFirst();
            float f = (Float)obj6;
            float f2 = ((ItemHelperDonate)obj).ratio222;
            float f3 = Math.abs(f - f2);
            int i2 = f3 != 0.001F ? (!Float.isNaN(f3) && !Float.isNaN(0.001F) ? Float.compare(f3, 0.001F) : -1) : 0;
            if (i2 > 0) {
                return false;
            }
        }

        if (((ItemHelperDonate)obj).state86 != null) {
            DataComponentType obj7 = DataComponents.PROFILE;
            Object obj8 = ((ItemStack)obj2).get(obj7);
            ResolvableProfile resolvableProfile = (ResolvableProfile)obj8;
            if (resolvableProfile == null) {
                return false;
            }

            String obj9 = ItemHelper.readValue210(resolvableProfile);
            Object obj10 = ((ItemHelperDonate)obj).state86;
            if (!obj9.contains((CharSequence)obj10)) {
                return false;
            }
        }

        if (((ItemHelperDonate)obj).count188 < 0) {
            return true;
        }

        DataComponentType obj11 = DataComponents.POTION_CONTENTS;
        Object obj12 = ((ItemStack)obj2).get(obj11);
        PotionContents potionContents = (PotionContents)obj12;
        if (potionContents == null) {
            return false;
        }

        Optional obj13 = potionContents.customColor();
        Function func = resolveFunction60((ItemHelperDonate)obj);
        Optional opt = obj13.map(func);
        Boolean flag = true;
        Object obj14 = opt.orElse(flag);
        return !(Boolean)obj14;
    }

    public static boolean evalCheck362(Object obj) {
        float obj2 = ((ItemHelperDonate)obj).ratio222;
        int i = obj2 != 0.0F ? (!Float.isNaN(obj2) && !Float.isNaN(0.0F) ? Float.compare(obj2, 0.0F) : -1) : 0;
        return i >= 0 || ((ItemHelperDonate)obj).state86 != null || ((ItemHelperDonate)obj).count188 >= 0 || !((ItemHelperDonate)obj).label197.isEmpty();
    }

    public static Function<Integer, Boolean> makeReturn557(ItemHelperDonate donate) {
        return new LambdaAdapterCallback4(donate);
    }

    public static Boolean readValue1206(ItemHelperDonate donate, Integer i) {
        return donate.lmb_marked_0(i);
    }
}
