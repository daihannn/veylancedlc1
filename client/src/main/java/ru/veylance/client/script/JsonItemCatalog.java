package ru.veylance.client.script;
import ru.veylance.client.util.ItemStackRequirements;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import ru.veylance.client.util.Exceptions;

public final class JsonItemCatalog {
    private final Map entriesByItem;

    public JsonItemCatalog(String str) {
        String obj = str;
        this.entriesByItem = new HashMap();

        try {
            try (InputStream resourceAsStream = JsonItemCatalog.class.getResourceAsStream(obj)) {
                if (resourceAsStream == null) {
                    String obj2 = ("Missing item catalog: " + obj);
                    throw Exceptions.rethrow(new IllegalStateException(obj2));
                }

                Charset utf8 = StandardCharsets.UTF_8;

                for (Object obj3 : JsonParser.parseReader(new InputStreamReader(resourceAsStream, utf8)).getAsJsonObject().getAsJsonArray("entries")) {
                    Object readEntryResult = readEntryImpl(((JsonElement)obj3).getAsJsonObject());
                    Map entriesByItem = this.entriesByItem;
                    Item item = ((ItemStack)readEntryResult).getItem();
                    Function func = entryListFactory();
                    Object obj4 = entriesByItem.computeIfAbsent(item, func);
                    ((List)obj4).add(readEntryResult);
                }
            }
        } catch (Throwable failure3) {
            if (failure3 instanceof IOException ioEx) {
                String obj5 = ("Cannot read item catalog: " + str);
                throw Exceptions.rethrow(new IllegalStateException(obj5, ioEx));
            } else {
                throw Exceptions.rethrow(failure3);
            }
        }


    }

    public boolean matches(ItemStack stack) {
        return matchesImpl(this, stack);
    }

    private static ItemStack readEntry(JsonObject object) {
        return (ItemStack)readEntryImpl(object);
    }

    private static Style lmb_read_lore_0(Style var0_arg) {
        Object obj = var0_arg;
        Boolean flag = false;
        return (Style)(((Style)obj).withItalic(flag));
        }

    private static List lmb_new_0(Item var0_arg) {
        Object obj = var0_arg;
        return (List)(new ArrayList());
        }

    private static Function<Item, List> entryListFactory() {
        return ((Function)((_p0) -> JsonItemCatalog.readValue279((Item)_p0)));
    }

    private static UnaryOperator<Style> nonItalicStyleOperator() {
        return ((UnaryOperator)((_p0) -> JsonItemCatalog.readValue280((Style)_p0)));
    }

    public static boolean matchesImpl(Object instance, Object stack) {
        Object obj = stack;
        Map entriesByItem = ((JsonItemCatalog)instance).entriesByItem;
        Item item = ((ItemStack)stack).getItem();
        Object obj2 = entriesByItem.get(item);
        List list = (List)obj2;
        if (list == null) {
            return false;
        }

        for (Object obj3 : list) {
            ItemStack obj4 = (ItemStack)obj3;
            boolean flag = ItemStackRequirements.isSatisfiedBy((ItemStack)obj, obj4);
            if (flag) {
                return true;
            }
        }

        return false;
    }

    public static Object readEntryImpl(Object object) {
        Identifier obj = Identifier.parse(((JsonObject)object).get("item").getAsString());
        Object obj2 = BuiltInRegistries.ITEM.get(obj).orElseThrow();
        Object obj3 = ((Reference)obj2).value();
        Item item = (Item)obj3;
        ItemStack itemStack = new ItemStack(item);
        DataComponentType attributeModifiers = DataComponents.ATTRIBUTE_MODIFIERS;
        Object readAttributesResult = readAttributesImpl(((JsonObject)object).getAsJsonArray("attributes"));
        itemStack.set(attributeModifiers, readAttributesResult);
        DataComponentType lore = DataComponents.LORE;
        Object readLoreResult = readLoreImpl(((JsonObject)object).getAsJsonArray("lore"));
        itemStack.set(lore, readLoreResult);
        if (((JsonObject)object).has("data")) {
            DataComponentType customData = DataComponents.CUSTOM_DATA;
            CustomData customData2 = CustomData.of((CompoundTag)readCustomDataImpl(((JsonObject)object).getAsJsonObject("data")));
            itemStack.set(customData, customData2);
        }

        if (((JsonObject)object).has("effects")) {
            DataComponentType potionContents = DataComponents.POTION_CONTENTS;
            Object readPotionContentsResult = readPotionContentsImpl(((JsonObject)object).getAsJsonArray("effects"));
            itemStack.set(potionContents, readPotionContentsResult);
        }

        return itemStack;
    }

    public static Object readLoreImpl(Object array) {
        int obj = ((JsonArray)array).size();
        ArrayList list = new ArrayList(obj);

        for (Object obj2 : (JsonArray)array) {
            MutableComponent obj3 = Component.literal(((JsonElement)obj2).getAsString());
            UnaryOperator unaryOperator = nonItalicStyleOperator();
            MutableComponent component = obj3.withStyle(unaryOperator);
            list.add(component);
        }

        return new ItemLore(list);
    }

    public static Object readCustomDataImpl(Object object) {
        CompoundTag compoundTag = new CompoundTag();

        for (Object obj : ((JsonObject)object).entrySet()) {
            Entry obj2 = (Entry)obj;
            Object obj3 = obj2.getValue();
            if (((JsonElement)obj3).getAsJsonPrimitive().isNumber()) {
                Object key = obj2.getKey();
                String str = (String)key;
                Object obj4 = obj2.getValue();
                int asInt = ((JsonElement)obj4).getAsInt();
                compoundTag.putInt(str, asInt);
            } else {
                Object key2 = obj2.getKey();
                String str2 = (String)key2;
                Object obj5 = obj2.getValue();
                String asString = ((JsonElement)obj5).getAsString();
                compoundTag.putString(str2, asString);
            }
        }

        return compoundTag;
    }

    public static Object readAttributesImpl(Object array) {
        int obj = ((JsonArray)array).size();
        ArrayList list = new ArrayList(obj);

        for (Object obj2 : (JsonArray)array) {
            JsonObject asJsonObject = ((JsonElement)obj2).getAsJsonObject();
            Identifier id = Identifier.parse(asJsonObject.get("attribute").getAsString());
            Identifier id2 = Identifier.parse(asJsonObject.get("id").getAsString());
            Operation[] operationArr = Operation.values();
            int asInt = asJsonObject.get("operation").getAsInt();
            Object obj3 = operationArr[asInt];
            double asDouble = asJsonObject.get("amount").getAsDouble();
            AttributeModifier attributeModifier = new AttributeModifier(id2, asDouble, (Operation)obj3);
            EquipmentSlotGroup equipmentSlotGroup = EquipmentSlotGroup.valueOf(asJsonObject.get("slot").getAsString());
            Object obj4 = BuiltInRegistries.ATTRIBUTE.get(id).orElseThrow();
            Holder holder = (Holder)obj4;
            net.minecraft.world.item.component.ItemAttributeModifiers.Entry entry = new net.minecraft.world.item.component.ItemAttributeModifiers.Entry(
                holder, attributeModifier, equipmentSlotGroup
            );
            list.add(entry);
        }

        return new ItemAttributeModifiers(list);
    }

    public static Object readPotionContentsImpl(Object array) {
        int obj = ((JsonArray)array).size();
        ArrayList list = new ArrayList(obj);

        for (Object obj2 : (JsonArray)array) {
            JsonObject asJsonObject = ((JsonElement)obj2).getAsJsonObject();
            Identifier id = Identifier.parse(asJsonObject.get("effect").getAsString());
            Object obj3 = BuiltInRegistries.MOB_EFFECT.get(id).orElseThrow();
            Holder holder = (Holder)obj3;
            int asInt = asJsonObject.get("duration").getAsInt();
            int asInt2 = asJsonObject.get("amplifier").getAsInt();
            MobEffectInstance mobEffectInstance = new MobEffectInstance(holder, asInt, asInt2);
            list.add(mobEffectInstance);
        }

        Optional obj4 = Optional.empty();
        Optional opt = Optional.empty();
        Optional opt2 = Optional.empty();
        return new PotionContents(obj4, opt, list, opt2);
    }

    public static List readValue279(Item item) {
        return lmb_new_0(item);
    }

    public static Style readValue280(Style style) {
        return lmb_read_lore_0(style);
    }

}
