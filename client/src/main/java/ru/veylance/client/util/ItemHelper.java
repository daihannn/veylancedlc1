package ru.veylance.client.util;

import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Base64.Decoder;
import java.util.Base64.Encoder;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.FormattedText.StyledContentConsumer;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ResolvableProfile;

public final class ItemHelper {
    private static final int count189 = 320;
    public static final String label205 = "ft:";
    public static final List entries27;
    private static final Object state93;
    private static final Object state94;
    private static final String label206 = "blast_protection=5,fire_protection=5,mending=1,projectile_protection=5,protection=5,unbreaking=5";

    private ItemHelper() {
    }

    public static ItemHelperDonate donate(String var0_arg) {
        Object obj = var0_arg;
        ItemHelperDonate donate2;
        if (obj == null) {
            donate2 = null;
        } else {
            Object obj2 = ((Map)state93).get(obj);
            donate2 = (ItemHelperDonate)obj2;
        }

        return (ItemHelperDonate)(donate2);
        }

    public static ItemStack icon(String str) {
        return (ItemStack)iconImpl(str);
    }

    public static boolean sameKind(ItemStack var0_arg, Item var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        if (((ItemStack)obj).getItem() == obj2) {
            return true;
        } else {
            Item obj3 = Items.SHULKER_BOX;
            if (obj2 == obj3) {
                TagKey obj4 = ItemTags.SHULKER_BOXES;
                return ((ItemStack)obj).is(obj4);
            } else {
                Item obj5 = Items.BUNDLE;
                if (obj2 == obj5) {
                    TagKey obj6 = ItemTags.BUNDLES;
                    return ((ItemStack)obj).is(obj6);
                } else {
                    return false;
                }
            }
        }
        }

    public static List goods(int i) {
        ArrayList obj = new ArrayList();
        if (i >= 0) {
            int obj2 = entries27.size();
            if (i < obj2) {
                Object obj3 = entries27.get(i);

                for (Object obj4 : ((ItemHelperCategory)obj3).entries24) {
                    ItemHelperGoods obj5 = (ItemHelperGoods)obj4;
                    if (ItemHelperGoods.validImpl(obj5)) {
                        obj.add(obj5);
                    }
                }

                return (List)(obj);
            }
        }

        return (List)(obj);
        }

    public static List search(String var0_arg) {
        Object obj = var0_arg;
        Object obj2 = resolveObject490(((String)obj).strip());
        ArrayList list = new ArrayList();
        if (((String)obj2).isEmpty()) {
            return (List)(list);
        }

        Object obj3 = entries27.getFirst();

        for (Object obj4 : ((ItemHelperCategory)obj3).entries24) {
            ItemHelperGoods obj5 = (ItemHelperGoods)obj4;
            if (list.size() >= 320) {
                break;
            }

            if (ItemHelperGoods.validImpl(obj5) && ItemHelperGoods.matchesImpl(obj5, obj2)) {
                list.add(obj5);
            }
        }

        return (List)(list);
        }

    public static String key(String str, String str2, List list) {
        return (String)keyImpl(str, str2, list);
    }

    public static ItemStack stack(String str, String str2, List list) {
        return (ItemStack)stackImpl(str, str2, list);
    }

    public static Optional potion(String str) {
        return (Optional)potionImpl(str);
    }

    public static String name(ItemStack stack, String str, List list) {
        return (String)nameImpl(stack, str, list);
    }

    public static String enchantText(List list) {
        return (String)enchantTextImpl(list);
    }

    public static String serverId(ItemStack var0_arg) {
        Object obj = var0_arg;
        DataComponentType dataComponentType = DataComponents.CUSTOM_DATA;
        Object obj2 = ((ItemStack)obj).get(dataComponentType);
        CustomData customData = (CustomData)obj2;
        return (String)(customData != null && !customData.isEmpty() ? customData.copyTag().getCompoundOrEmpty("PublicBukkitValues").getStringOr("minecraft:ftid", "") : "");
        }

    private static String textures(ResolvableProfile var0_arg) {
        Object obj = var0_arg;
        StringBuilder sb = new StringBuilder();

        for (Object obj2 : ((ResolvableProfile)obj).partialProfile().properties().get("textures")) {
            Property obj3 = (Property)obj2;

            try {
                Decoder obj4 = Base64.getDecoder();
                String str = obj3.value();
                byte[] bytes = obj4.decode(str);
                Charset charset = StandardCharsets.UTF_8;
                String str2 = buildText98(bytes, charset);
                sb.append(str2);
            } catch (IllegalArgumentException illegalArgumentException) {
            }
        }

        return (String)(sb.toString());
        }

    public static boolean special(ItemStack var0_arg) {
        Object obj = var0_arg;
        Object obj2 = obj;
        DataComponentType dataComponentType = DataComponents.CUSTOM_MODEL_DATA;
        if (((ItemStack)obj).has(dataComponentType)) {
            return true;
        }

        DataComponentType obj3 = DataComponents.CUSTOM_NAME;
        Object obj4 = ((ItemStack)obj).get(obj3);
        Component component = (Component)obj4;
        if (component != null && colouredImpl(component)) {
            return true;
        }

        for (Object obj5 : ((Map)state93).values()) {
            boolean obj6 = ItemHelperDonate.matchesImpl((ItemHelperDonate)obj5, obj2);
            if (obj6) {
                return true;
            }
        }

        return false;
        }

    private static boolean coloured(Component component) {
        return colouredImpl(component);
    }

    private static String plainName(Component var0_arg) {
        Object obj = var0_arg;
        StringBuilder sb = new StringBuilder();
        StyledContentConsumer styledContentConsumer = resolveStyledContentConsumer(sb);
        Style style = Style.EMPTY;
        ((Component)obj).visit(styledContentConsumer, style);
        return (String)(sb.toString());
        }

    private static String formatText2(ItemStack var0_arg) {
        Object obj = var0_arg;
        DataComponentType dataComponentType = DataComponents.LORE;
        Object obj2 = ((ItemStack)obj).get(dataComponentType);
        ItemLore itemLore = (ItemLore)obj2;
        if (itemLore == null) {
            return (String)("");
        }

        StringBuilder obj3 = new StringBuilder();

        for (Object obj4 : itemLore.lines()) {
            Object obj5 = normImpl(((Component)obj4).getString());
            obj3.append((String)obj5).append(' ');
        }

        return (String)(obj3.toString().strip());
        }

    private static String resolveLabel6(String str) {
        return (String)resolveObject490(str);
    }

    public static String norm(String str) {
        return (String)normImpl(str);
    }

    private static boolean hasMatch4(String var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        if (((String)obj2).isEmpty()) {
            return true;
        }

        String obj3 = (" " + obj + " ");
        String str = (" " + obj2 + " ");
        return obj3.contains(str);
        }

    private static ResolvableProfile profile(String str) {
        return (ResolvableProfile)profileImpl(str);
    }

    private static Optional lmb_plainName_0(StringBuilder var0_arg, Style var1_arg, String var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        if (!((Style)obj2).isObfuscated()) {
            ((StringBuilder)obj).append((String)obj3);
        }

        return (Optional)(Optional.empty());
        }

    private static Optional lmb_coloured_0(Style var0_arg, String var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return (Optional)(!((String)obj2).isBlank() && ((Style)obj).getColor() != null ? Optional.of(Boolean.TRUE) : Optional.empty());
        }

    private static Holder lmb_potion_0(Reference var0_arg) {
        Object obj = var0_arg;
        return (Holder)(obj);
        }

    private static Function<Reference, Holder> resolveFunction54() {
        return ((Function)((_p0) -> ItemHelper.readValue538((Reference)_p0)));
    }

    private static String buildText98(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    private static StyledContentConsumer resolveStyledContentConsumer2() {
        return ((StyledContentConsumer)((_p0, _p1) -> ItemHelper.readValue539(_p0, _p1)));
    }

    private static StyledContentConsumer resolveStyledContentConsumer(StringBuilder sb) {
        return makeReturn283(sb);
    }

    public static boolean readValue940(Component component) {
        return coloured(component);
    }

    public static String readValue943(Component component) {
        return plainName(component);
    }

    public static boolean readValue944(String str, String str2) {
        return hasMatch4(str, str2);
    }

    public static ResolvableProfile readValue952(String str) {
        return profile(str);
    }

    public static String readValue957(String str) {
        return resolveLabel6(str);
    }

    public static Object enchantTextImpl(Object obj) {
        ArrayList obj2 = new ArrayList();

        for (Object obj3 : (List)obj) {
            String[] obj4 = ((String)obj3).split("=");
            boolean flag = obj4[0].contains(":");
            Object obj6;
            if (flag) {
                Object obj5 = obj4[0];
                int i = obj4[0].indexOf(58) + 1;
                obj6 = ((String)obj5).substring(i);
            } else {
                obj6 = obj4[0];
            }

            int obj7 = 1;

            try {
                if (Array.getLength(obj4) > 1) {
                    obj7 = Integer.parseInt(obj4[1].strip());
                }
            } catch (NumberFormatException numberFormatException) {
            }

            String obj8 = Component.translatable(("enchantment.minecraft." + obj6)).getString();
            if (obj7 > 1) {
                String obj9 = Component.translatable(("enchantment.level." + obj7)).getString();
                obj8 = (obj8 + " " + obj9);
            }

            obj2.add(obj8);
        }

        return String.join(", ", obj2);

    }

    public static Object iconImpl(Object obj) {
        if (obj != null && !((String)obj).isEmpty()) {
            Object obj2 = ((Map)state94).get(obj);
            ItemStack stack = (ItemStack)obj2;
            if (stack != null) {
                return stack;
            }

            boolean obj3 = ((String)obj).startsWith("ft:");
            Object obj6;
            if (obj3) {
                Object obj4 = state93;
                int i = "ft:".length();
                String str = ((String)obj).substring(i);
                Object obj5 = ((Map)obj4).get(str);
                ItemHelperDonate donate = (ItemHelperDonate)obj5;
                if (donate == null) {
                    obj6 = ItemStack.EMPTY;
                } else {
                    obj6 = ItemHelperDonate.stackImpl(donate);
                }
            } else {
                Object obj7 = obj;
                String str2 = "";
                List list = List.of();
                int i2 = ((String)obj).indexOf(64);
                if (i2 >= 0) {
                    int obj8 = i2 + 1;
                    list = Arrays.asList(((String)obj).substring(obj8).split(","));
                    obj7 = ((String)obj).substring(0, i2);
                }

                int obj9 = ((String)obj7).indexOf(35);
                if (obj9 >= 0) {
                    int obj10 = obj9 + 1;
                    str2 = ((String)obj7).substring(obj10);
                    obj7 = ((String)obj7).substring(0, obj9);
                }

                obj6 = stackImpl(obj7, str2, list);
            }

            if (!((ItemStack)obj6).isEmpty()) {
                ((Map)state94).put(obj, obj6);
            }

            return obj6;
        } else {
            return ItemStack.EMPTY;
        }
    }

    public static Object keyImpl(Object obj, Object obj2, Object obj3) {
        StringBuilder obj4 = new StringBuilder((String)obj);
        if (obj2 != null && !((String)obj2).isEmpty()) {
            obj4.append('#').append((String)obj2);
        }

        if (obj3 != null && !((List)obj3).isEmpty()) {
            ArrayList obj5 = new ArrayList((Collection)obj3);
            obj5.sort((Comparator)null);
            StringBuilder sb = obj4.append('@');
            String str = String.join(",", obj5);
            sb.append(str);
        }

        return obj4.toString();
    }

    public static Object nameImpl(Object obj, Object obj2, Object obj3) {
        if (((ItemStack)obj).isEmpty()) {
            return "";
        }

        boolean obj4;
        if (obj3 != null && !((List)obj3).isEmpty()) {
            obj4 = false;
        } else {
            obj4 = true;
        }

        if (obj4) {
            Item obj5 = Items.SHULKER_BOX;
            if (((ItemStack)obj).is(obj5)) {
                return "Шалкер (любой цвет)";
            }
        }

        if (obj4) {
            Item obj6 = Items.BUNDLE;
            if (((ItemStack)obj).is(obj6)) {
                return "Мешок (любой цвет)";
            }
        }

        String obj7 = ((ItemStack)obj).getHoverName().getString();
        if (obj2 != null && ((String)obj2).startsWith("strong_")) {
            obj7 = (obj7 + " II");
        } else if (obj2 != null && ((String)obj2).startsWith("long_")) {
            obj7 = (obj7 + " (долгое)");
        }

        if (obj4) {
            return obj7;
        }

        Object obj8 = enchantTextImpl(obj3);
        Item item = Items.ENCHANTED_BOOK;
        boolean flag = ((ItemStack)obj).is(item);
        String str;
        if (flag) {
            str = ("Книга «" + obj8 + "»");
        } else {
            str = (obj7 + " · " + obj8);
        }

        return str;
    }

    public static Object normImpl(Object obj) {
        return ((String)resolveObject490(obj)).replaceAll("[^\\p{L}\\p{N}]+", " ").strip();
    }

    public static Object potionImpl(Object obj) {
        Object obj2 = obj;
        if (!((String)obj).contains(":")) {
            obj2 = ("minecraft:" + obj);
        }

        Identifier obj3 = Identifier.tryParse((String)obj2);
        if (obj3 == null) {
            return Optional.empty();
        }

        Optional obj4 = BuiltInRegistries.POTION.get(obj3);
        Function func = resolveFunction54();
        return obj4.map(func);
    }

    public static Object profileImpl(Object obj) {
        String obj2 = ("" + ("{\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/") + obj + ("\"}}}"));
        Encoder encoder = Base64.getEncoder();
        Charset charset = StandardCharsets.UTF_8;
        byte[] bytes = obj2.getBytes(charset);
        String str = encoder.encodeToString(bytes);
        Property property = new Property("textures", str);
        ImmutableMultimap immutableMultimap = ImmutableMultimap.of("textures", property);
        PropertyMap propertyMap = new PropertyMap(immutableMultimap);
        Charset charset2 = StandardCharsets.UTF_8;
        UUID uuid = UUID.nameUUIDFromBytes(((String)obj).getBytes(charset2));
        return ResolvableProfile.createResolved(new GameProfile(uuid, "", propertyMap));
    }

    public static Object stackImpl(Object obj, Object obj2, Object obj3) {
        ItemStack obj4 = AutoBuyManager.stackOf((String)obj);
        if (obj4.isEmpty()) {
            return obj4;
        }

        if (obj2 != null && !((String)obj2).isEmpty()) {
            Object obj5 = potionImpl(obj2);
            if (((Optional)obj5).isEmpty()) {
                return ItemStack.EMPTY;
            }

            Item obj6 = obj4.getItem();
            Object obj7 = ((Optional)obj5).get();
            Holder holder = (Holder)obj7;
            obj4 = PotionContents.createItemStack(obj6, holder);
        }

        if (obj3 != null && !((List)obj3).isEmpty()) {
            DataComponentType obj8 = DataComponents.ENCHANTMENT_GLINT_OVERRIDE;
            Boolean flag = true;
            obj4.set(obj8, flag);
        }

        return obj4;
    }

    public static boolean colouredImpl(Object obj) {
        StyledContentConsumer obj2 = resolveStyledContentConsumer2();
        Style style = Style.EMPTY;
        Optional opt = ((Component)obj).visit(obj2, style);
        return opt.isPresent();
    }

    public static Object resolveObject490(Object obj) {
        Locale obj2 = Locale.ROOT;
        return ((String)obj).toLowerCase(obj2).replace('ё', 'е');
    }

    public static boolean evalCheck96(Object obj, Object obj2) {
        if (((ItemHelperDonate)obj).label197.isEmpty()) {
            return true;
        }

        String obj3 = formatText2((ItemStack)obj2);
        String str = ((ItemHelperDonate)obj).label197;
        return hasMatch4(obj3, str);
    }

    public static Object resolveObject322(Object obj, Object obj2, Object obj3) {
        String obj4 = ("minecraft:" + obj2);
        ItemHelperDonate donate = new ItemHelperDonate((String)obj, obj4, (String)obj3, false);
        ((Map)state93).put(obj, donate);
        return donate;
    }

    public static Object resolveObject334(Object obj, Object obj2, Object obj3) {
        String obj4 = ("minecraft:" + obj2);
        ItemHelperDonate donate = new ItemHelperDonate((String)obj, obj4, (String)obj3, true);
        ((Map)state93).put(obj, donate);
        return donate;
    }

    public static String readValue210(ResolvableProfile resolvableProfile) {
        return textures(resolvableProfile);
    }

    public static Object resolveObject714(Object obj) {
        if (((String)obj).startsWith("ft:")) {
            Object obj2 = state93;
            int i = "ft:".length();
            String str = ((String)obj).substring(i);
            Object obj3 = ((Map)obj2).get(str);
            ItemHelperDonate donate = (ItemHelperDonate)obj3;
            ItemHelperGoods goods;
            if (donate == null) {
                goods = null;
            } else {
                goods = new ItemHelperGoods(donate);
            }

            return goods;
        } else {
            Object obj4 = obj;
            String str2 = "";
            List list = List.of();
            int i2 = ((String)obj).indexOf(64);
            int i3 = ((String)obj).indexOf(35);
            if (i2 >= 0) {
                obj4 = ((String)obj).substring(0, i2);
                int i4 = i2 + 1;
                list = Arrays.asList(((String)obj).substring(i4).split(","));
            } else if (i3 >= 0) {
                obj4 = ((String)obj).substring(0, i3);
                int i5 = i3 + 1;
                str2 = ((String)obj).substring(i5);
            }

            String obj5 = ("minecraft:" + obj4);
            return new ItemHelperGoods(obj5, str2, list);
        }
    }

    public static StyledContentConsumer makeReturn283(StringBuilder sb) {
        return (_p0, _p1) -> ItemHelper.readValue540(sb, _p0, _p1);
    }

    public static Holder readValue538(Reference reference) {
        return lmb_potion_0(reference);
    }

    public static Optional readValue539(Style style, String str) {
        return lmb_coloured_0(style, str);
    }

    public static Optional readValue540(StringBuilder sb, Style style, String str) {
        return lmb_plainName_0(sb, style, str);
    }

    static {
        ArrayList obj = new ArrayList();
        entries27 = obj;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        state93 = linkedHashMap;
        HashMap hashMap = new HashMap();
        state94 = hashMap;
        ItemHelperDonate.enchImpl(
            resolveObject334("krush-sword", "netherite_sword", "Меч Крушителя"),
            "bane_of_arthropods=7,fire_aspect=2,looting=5,mending=1,sharpness=7,smite=7,sweeping_edge=3,unbreaking=5"
        );
        ItemHelperDonate.enchImpl(
            resolveObject334("satan-sword", "netherite_sword", "Меч Сатаны"), "fire_aspect=2,looting=5,sharpness=7,sweeping_edge=3,unbreaking=5"
        );
        ItemHelperDonate.enchImpl(
            resolveObject334("katana", "netherite_sword", "Катана"),
            "bane_of_arthropods=5,fire_aspect=2,looting=3,mending=1,sharpness=5,smite=5,sweeping_edge=3,unbreaking=3"
        );
        ItemHelperDonate.enchImpl(
            resolveObject334("krush-mace", "mace", "Булава Крушителя"),
            "bane_of_arthropods=7,breach=3,density=5,fire_aspect=2,looting=5,mending=1,sharpness=7,smite=7,sweeping_edge=3,unbreaking=5"
        );
        ItemHelperDonate.enchImpl(
            resolveObject334("krush-trident", "trident", "Трезубец Крушителя"),
            "channeling=1,fire_aspect=2,impaling=5,loyalty=3,mending=1,sharpness=7,unbreaking=5"
        );
        ItemHelperDonate.enchImpl(resolveObject334("krush-bow", "bow", "Лук Крушителя"), "flame=1,infinity=1,mending=1,power=5,unbreaking=5");
        ItemHelperDonate.enchImpl(
            resolveObject334("krush-crossbow", "crossbow", "Арбалет Крушителя"), "mending=1,multishot=1,piercing=5,quick_charge=3,unbreaking=3"
        );
        ItemHelperDonate.enchImpl(
            resolveObject334("krush-helmet", "netherite_helmet", "Шлем Крушителя"),
            "aqua_affinity=1,respiration=3,blast_protection=5,fire_protection=5,mending=1,projectile_protection=5,protection=5,unbreaking=5"
        );
        ItemHelperDonate.enchImpl(
            resolveObject334("krush-chestplate", "netherite_chestplate", "Нагрудник Крушителя"),
            "blast_protection=5,fire_protection=5,mending=1,projectile_protection=5,protection=5,unbreaking=5"
        );
        ItemHelperDonate.enchImpl(
            resolveObject334("krush-leggings", "netherite_leggings", "Поножи Крушителя"),
            "blast_protection=5,fire_protection=5,mending=1,projectile_protection=5,protection=5,unbreaking=5"
        );
        ItemHelperDonate.enchImpl(
            resolveObject334("krush-boots", "netherite_boots", "Ботинки Крушителя"),
            "depth_strider=3,feather_falling=4,soul_speed=3,blast_protection=5,fire_protection=5,mending=1,projectile_protection=5,protection=5,unbreaking=5"
        );
        ItemHelperDonate.unbreakableImpl(resolveObject334("elytra-unbreak", "elytra", "Нерушимые элитры"));
        ItemHelperDonate.modelImpl(ItemHelperDonate.glintImpl(resolveObject334("tal-krush", "totem_of_undying", "Талисман Крушителя")), 6.0F);
        ItemHelperDonate.modelImpl(ItemHelperDonate.glintImpl(resolveObject322("tal-karatel", "totem_of_undying", "Талисман Карателя")), 7.0F);
        ItemHelperDonate.modelImpl(ItemHelperDonate.glintImpl(resolveObject322("tal-nish", "totem_of_undying", "Нишевый Талисман")), 12.0F);
        ItemHelperDonate.modelImpl(ItemHelperDonate.glintImpl(resolveObject334("tal-razdora", "totem_of_undying", "Талисман Раздора")), 4.0F);
        ItemHelperDonate.modelImpl(ItemHelperDonate.glintImpl(resolveObject334("tal-tirana", "totem_of_undying", "Талисман Тирана")), 8.0F);
        ItemHelperDonate.modelImpl(ItemHelperDonate.glintImpl(resolveObject334("tal-yarosti", "totem_of_undying", "Талисман Ярости")), 5.0F);
        ItemHelperDonate.modelImpl(ItemHelperDonate.glintImpl(resolveObject334("tal-vihrya", "totem_of_undying", "Талисман Вихря")), 2.0F);
        ItemHelperDonate.modelImpl(ItemHelperDonate.glintImpl(resolveObject334("tal-mraka", "totem_of_undying", "Талисман Мрака")), 1.0F);
        ItemHelperDonate.modelImpl(ItemHelperDonate.glintImpl(resolveObject334("tal-demona", "totem_of_undying", "Талисман Демона")), 3.0F);
        ItemHelperDonate.headImpl(
            resolveObject334("sphere-haosa", "player_head", "Сфера Хаоса"), "e7a7ae7cdcf616e8b7a4221a621b2435753c60ed6a258ea060dae3002ffe9e28"
        );
        ItemHelperDonate.headImpl(
            resolveObject334("sphere-satira", "player_head", "Сфера Сатира"), "771a9a498b4fa5ec49362f9bc88eda4f52b04de49d75aa3ca332a1fea1aa0e57"
        );
        ItemHelperDonate.headImpl(
            resolveObject334("sphere-bestia", "player_head", "Сфера Бестии"), "5411ac17381b9fce9bab3c72afdb7f198570daf4732bd811d31c227d80fa39b1"
        );
        ItemHelperDonate.headImpl(
            resolveObject334("sphere-aresa", "player_head", "Сфера Ареса"), "c16adc6bafcb57fd707dee7dd6a736fe126711d53a1fd6ce789da41b3be13f2a"
        );
        ItemHelperDonate.headImpl(
            resolveObject334("sphere-gidra", "player_head", "Сфера Гидры"), "3e3c118d696d910e54de02ca4d807543f9b18c008c9838d2ff69377622fb1d32"
        );
        ItemHelperDonate.headImpl(
            resolveObject334("sphere-ikara", "player_head", "Сфера Икара"), "c6803e6d5667a2d610628bc3b32f863cda495c465616de655cb329933b61af77"
        );
        ItemHelperDonate.headImpl(
            resolveObject334("sphere-erida", "player_head", "Сфера Эрида"), "6e4e2f1047f3ec6e9e459184739e33b7c1fc63ad8202bdab9f024508add23e5b"
        );
        ItemHelperDonate.glintImpl(ItemHelperDonate.colorImpl(resolveObject334("potion-holy-water", "splash_potion", "Святая вода"), 16777215));
        ItemHelperDonate.glintImpl(ItemHelperDonate.colorImpl(resolveObject334("potion-rage", "splash_potion", "Зелье Гнева"), 10040115));
        ItemHelperDonate.glintImpl(ItemHelperDonate.colorImpl(resolveObject334("potion-paladin", "splash_potion", "Зелье Палладина"), 65535));
        ItemHelperDonate.glintImpl(ItemHelperDonate.colorImpl(resolveObject334("potion-assassin", "splash_potion", "Зелье Ассасина"), 3355443));
        ItemHelperDonate.glintImpl(ItemHelperDonate.colorImpl(resolveObject334("potion-popper", "splash_potion", "Хлопушка"), 16738740));
        ItemHelperDonate.glintImpl(ItemHelperDonate.colorImpl(resolveObject334("potion-radiation", "splash_potion", "Зелье Радиации"), 3329330));
        ItemHelperDonate.glintImpl(ItemHelperDonate.colorImpl(resolveObject334("potion-drowsiness", "splash_potion", "Снотворное"), 255));
        ItemHelperDonate.colorImpl(resolveObject334("arrow-agony", "tipped_arrow", "Мучительная стрела"), 0);
        ItemHelperDonate.colorImpl(resolveObject334("arrow-zeus", "tipped_arrow", "Стрела Зевса"), 16776960);
        ItemHelperDonate.colorImpl(resolveObject334("arrow-blood", "tipped_arrow", "Кровавая стрела"), 16711680);
        ItemHelperDonate.colorImpl(resolveObject334("arrow-freeze", "tipped_arrow", "Стрела обледенения"), 65535);
        ItemHelperDonate.colorImpl(resolveObject334("arrow-light", "tipped_arrow", "Световая стрела"), 16777215);
        ItemHelperDonate.colorImpl(resolveObject334("arrow-rejuvenation", "tipped_arrow", "Стрела терапии"), 65280);
        resolveObject334("trap", "netherite_scrap", "Трапка");
        resolveObject334("stratum", "dried_kelp", "Пласт");
        resolveObject334("desorientation", "ender_eye", "Дезориентация");
        resolveObject334("sheerdust", "sugar", "Явная пыль");
        resolveObject334("godsaura", "phantom_membrane", "Божья аура");
        resolveObject334("freezeball", "snowball", "Снежок заморозка");
        resolveObject334("fireball", "fire_charge", "Огненный шар");
        resolveObject334("block-damager", "jigsaw", "Блок дамагер");
        ItemHelperDonate.queryImpl(ItemHelperDonate.matchImpl(resolveObject334("tnt-tier-white", "tnt", "TNT · Tier White"), "tnt tier white"), "TNT");
        ItemHelperDonate.queryImpl(ItemHelperDonate.matchImpl(resolveObject322("tnt-tier-black", "tnt", "TNT · Tier Black"), "tnt tier black"), "TNT");
        resolveObject322("silver", "iron_nugget", "Серебро");
        ItemHelperDonate.glintImpl(resolveObject322("cursed-soul", "soul_lantern", "Проклятая душа"));
        ItemHelperDonate.enchImpl(resolveObject322("god-touch", "golden_pickaxe", "Божье касание"), "funtime:spawner=1");
        ItemHelperDonate.queryImpl(resolveObject334("block-chunker-1x1", "structure_block", "Прогрузчик чанков [1x1]"), "Прогрузчик чанков");
        ItemHelperDonate.queryImpl(resolveObject334("block-chunker-3x3", "structure_block", "Прогрузчик чанков [3x3]"), "Прогрузчик чанков");
        ItemHelperDonate.queryImpl(resolveObject334("block-chunker-5x5", "structure_block", "Прогрузчик чанков [5x5]"), "Прогрузчик чанков");
        ItemHelperDonate.queryImpl(resolveObject334("region-chain", "chain_command_block", "Регион 25x25"), "Регион");
        resolveObject334("altar_undead_activator", "end_portal_frame", "Алтарь Нежити");
        resolveObject322("airdrop", "redstone_torch", "Аирдроп");
        ItemHelperDonate.glintImpl(
            ItemHelperDonate.queryImpl(
                ItemHelperDonate.loreImpl(
                    ItemHelperDonate.matchImpl(resolveObject334("mystic-loot1", "campfire", "Сигнальный огонь · Обычный"), "Сигнальный огонь"),
                    "Вид: Обычный"
                ),
                "Сигнальный огонь"
            )
        );
        ItemHelperDonate.glintImpl(
            ItemHelperDonate.queryImpl(
                ItemHelperDonate.loreImpl(
                    ItemHelperDonate.matchImpl(resolveObject334("mystic-loot3", "campfire", "Сигнальный огонь · Богатый"), "Сигнальный огонь"),
                    "Вид: Богатый"
                ),
                "Сигнальный огонь"
            )
        );
        ItemHelperDonate.glintImpl(
            ItemHelperDonate.queryImpl(
                ItemHelperDonate.loreImpl(
                    ItemHelperDonate.matchImpl(
                        ItemHelperDonate.serverImpl(resolveObject334("mystic-loot5-random", "soul_campfire", "Сигнальный огонь · Случайный"), "mystic-loot5"),
                        "Сигнальный огонь"
                    ),
                    "Вид: Случайный"
                ),
                "Сигнальный огонь"
            )
        );
        ItemHelperDonate.glintImpl(
            ItemHelperDonate.queryImpl(
                ItemHelperDonate.loreImpl(
                    ItemHelperDonate.matchImpl(
                        ItemHelperDonate.serverImpl(
                            resolveObject334("mystic-loot5-legend", "soul_campfire", "Сигнальный огонь · Легендарный"), "mystic-loot5"
                        ),
                        "Сигнальный огонь"
                    ),
                    "Вид: Легендарный"
                ),
                "Сигнальный огонь"
            )
        );
        ItemHelperDonate.modelImpl(resolveObject334("modificator-cooldown-teleport", "ender_pearl", "Модификатор телепортации"), 1.0F);
        ItemHelperDonate.modelImpl(resolveObject334("modificator-fly", "feather", "Модификатор полёта"), 1.0F);
        ItemHelperDonate.modelImpl(resolveObject334("modificator-fix", "amethyst_shard", "Модификатор починки"), 1.0F);
        ItemHelperDonate.modelImpl(resolveObject322("case-key-privileges", "trial_key", "Ключ от кейса с Привилегиями"), 5.0F);
        ItemHelperDonate.modelImpl(resolveObject322("case-key-tokens", "trial_key", "Ключ от кейса с Токенами"), 4.0F);
        ItemHelperDonate.modelImpl(
            ItemHelperDonate.glintImpl(
                ItemHelperDonate.queryImpl(
                    ItemHelperDonate.loreImpl(
                        ItemHelperDonate.matchImpl(
                            resolveObject322("lootbox-space", "name_tag", "Билет к лутбоксу · Космические просторы"), "Билет к лутбоксу"
                        ),
                        "Открывает: Космические просторы"
                    ),
                    "Билет к лутбоксу"
                )
            ),
            4.0F
        );
        ItemHelperDonate.modelImpl(
            ItemHelperDonate.glintImpl(
                ItemHelperDonate.queryImpl(
                    ItemHelperDonate.loreImpl(
                        ItemHelperDonate.matchImpl(resolveObject322("lootbox-mother", "name_tag", "Билет к лутбоксу · Мать наказала"), "Билет к лутбоксу"),
                        "Открывает: Мать наказала"
                    ),
                    "Билет к лутбоксу"
                )
            ),
            2.0F
        );
        ItemHelperDonate.glintImpl(resolveObject322("skin-dragon", "paper", "Драконий скин"));
        ItemHelperDonate.glintImpl(resolveObject322("skin-inevitable", "paper", "Неизбежный скин"));
        ItemHelperDonate.queryImpl(
            ItemHelperDonate.loreImpl(resolveObject322("exp-bottle-15", "experience_bottle", "Пузырёк опыта [15 Ур.]"), "Содержит: 15 Ур. опыта"),
            "Пузырёк опыта"
        );
        ItemHelperDonate.queryImpl(
            ItemHelperDonate.loreImpl(resolveObject322("exp-bottle-30", "experience_bottle", "Пузырёк опыта [30 Ур.]"), "Содержит: 30 Ур. опыта"),
            "Пузырёк опыта"
        );
        ItemHelperDonate.queryImpl(
            ItemHelperDonate.loreImpl(resolveObject334("exp-bottle-50", "experience_bottle", "Пузырёк опыта [50 Ур.]"), "Содержит: 50 Ур. опыта"),
            "Пузырёк опыта"
        );
        ItemHelperDonate.queryImpl(
            ItemHelperDonate.loreImpl(resolveObject322("exp-bottle-100", "experience_bottle", "Пузырёк опыта [100 Ур.]"), "Содержит: 100 Ур. опыта"),
            "Пузырёк опыта"
        );
        ItemHelperCategory category = new ItemHelperCategory("Все предметы", "grid", (ItemHelperGoods)null);
        entries27.add(category);
        String[] strings = new String[]{
            "ft:krush-sword", "ft:satan-sword", "ft:katana", "ft:krush-mace", "ft:krush-trident", "ft:krush-bow", "ft:krush-crossbow"
        };
        ItemHelperCategory.execStep489("Оружие", "ft:krush-sword", strings);
        String[] strings2 = new String[]{"ft:krush-helmet", "ft:krush-chestplate", "ft:krush-leggings", "ft:krush-boots", "ft:elytra-unbreak"};
        ItemHelperCategory.execStep489("Броня", "ft:krush-chestplate", strings2);
        String[] strings3 = new String[]{
            "ft:tal-krush",
            "ft:tal-karatel",
            "ft:tal-nish",
            "ft:tal-razdora",
            "ft:tal-tirana",
            "ft:tal-yarosti",
            "ft:tal-vihrya",
            "ft:tal-mraka",
            "ft:tal-demona"
        };
        ItemHelperCategory.execStep489("Талисманы", "ft:tal-krush", strings3);
        String[] strings4 = new String[]{
            "ft:sphere-haosa",
            "ft:sphere-satira",
            "ft:sphere-bestia",
            "ft:sphere-aresa",
            "ft:sphere-gidra",
            "ft:sphere-ikara",
            "ft:sphere-erida",
            "wither_skeleton_skull",
            "dragon_head"
        };
        ItemHelperCategory.execStep489("Сферы", "ft:sphere-haosa", strings4);
        String[] strings5 = new String[]{
            "ft:potion-holy-water",
            "ft:potion-rage",
            "ft:potion-paladin",
            "ft:potion-assassin",
            "ft:potion-popper",
            "ft:potion-radiation",
            "ft:potion-drowsiness",
            "ft:arrow-agony",
            "ft:arrow-zeus",
            "ft:arrow-blood",
            "ft:arrow-freeze",
            "ft:arrow-light",
            "ft:arrow-rejuvenation"
        };
        ItemHelperCategory.execStep489("Зелья", "ft:potion-rage", strings5);
        String[] strings6 = new String[]{
            "ft:trap",
            "ft:stratum",
            "ft:desorientation",
            "ft:sheerdust",
            "ft:godsaura",
            "ft:freezeball",
            "ft:fireball",
            "ft:block-damager",
            "ft:tnt-tier-white",
            "ft:tnt-tier-black",
            "wind_charge",
            "enchanted_golden_apple",
            "golden_apple",
            "golden_carrot",
            "chorus_fruit"
        };
        ItemHelperCategory.execStep489("Расходники", "enchanted_golden_apple", strings6);
        String[] strings7 = new String[]{
            "netherite_ingot",
            "netherite_scrap",
            "ancient_debris",
            "reinforced_deepslate",
            "nether_star",
            "diamond",
            "diamond_block",
            "gold_ingot",
            "gold_block",
            "obsidian",
            "crying_obsidian",
            "gunpowder",
            "glowstone_dust",
            "ft:silver",
            "ft:cursed-soul"
        };
        ItemHelperCategory.execStep489("Ресурсы", "netherite_ingot", strings7);
        String[] strings8 = new String[]{
            "ft:block-chunker-1x1",
            "ft:block-chunker-3x3",
            "ft:block-chunker-5x5",
            "ft:region-chain",
            "ft:altar_undead_activator",
            "ft:mystic-loot1",
            "ft:mystic-loot3",
            "ft:mystic-loot5-random",
            "ft:mystic-loot5-legend",
            "ft:airdrop",
            "ft:modificator-cooldown-teleport",
            "ft:modificator-fly",
            "ft:modificator-fix",
            "ft:case-key-privileges",
            "ft:case-key-tokens",
            "ft:lootbox-space",
            "ft:lootbox-mother",
            "ft:skin-dragon",
            "ft:skin-inevitable",
            "ft:god-touch",
            "ft:exp-bottle-15",
            "ft:exp-bottle-30",
            "ft:exp-bottle-50",
            "ft:exp-bottle-100",
            "experience_bottle",
            "spawner",
            "beacon",
            "shulker_box",
            "bundle",
            "trial_key",
            "ominous_trial_key",
            "enchanted_book@mending=1"
        };
        ItemHelperCategory.execStep489("Разное", "beacon", strings8);
        HashSet hashSet = new HashSet();
        int i = 1;

        while (true) {
            int obj2 = entries27.size();
            if (i >= obj2) {
                break;
            }

            Object obj3 = entries27.get(i);

            for (Object obj4 : ((ItemHelperCategory)obj3).entries24) {
                ItemHelperGoods obj5 = (ItemHelperGoods)obj4;
                Object obj6 = ItemHelperGoods.keyImpl(obj5);
                if (hashSet.add(obj6)) {
                    category.entries24.add(obj5);
                }
            }

            i++;
        }
    }
}
