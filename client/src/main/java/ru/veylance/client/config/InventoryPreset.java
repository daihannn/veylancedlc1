package ru.veylance.client.config;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.Base64.Decoder;
import java.util.Base64.Encoder;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class InventoryPreset {
    private static final Object LOGGER;
    public static final int MAIN_SLOT_COUNT = 36;
    public static final int OFFHAND_INDEX = 36;
    public static final int SLOT_COUNT = 37;
    public static final int INVENTORY_OFFHAND_SLOT = 40;
    private final String[] encodedSlots = new String[37];
    private final ItemStack[] decodedSlots = new ItemStack[37];
    private Object state523;
    private long savedAtMillis;
    public static final String SHARE_PREFIX = "NXP1:";
    private static final Object SHARED_COMPONENT_IDS;
    private static final int MAX_SHARE_BYTES = 1048576;

    private InventoryPreset() {
    }

    public static InventoryPreset capture(Minecraft minecraft_arg) {
        Object minecraft = minecraft_arg;
        LocalPlayer player = ((Minecraft)minecraft).player;
        if (player != null && ((Minecraft)minecraft).level != null) {
            RegistryAccess obj = ((Minecraft)minecraft).level.registryAccess();
            InventoryPreset inventoryPreset = new InventoryPreset();

            for (int i = 0; i < 36; i++) {
                ItemStack item = player.getInventory().getItem(i);
                execStep765(inventoryPreset, i, item, obj);
            }

            ItemStack offhandItem = player.getOffhandItem();
            execStep765(inventoryPreset, 36, offhandItem, obj);
            inventoryPreset.state523 = obj;
            long savedAtMillis = System.currentTimeMillis();
            inventoryPreset.savedAtMillis = savedAtMillis;
            return (InventoryPreset)(inventoryPreset);
        } else {
            return null;
        }
        }

    public ItemStack stack(int slot, Minecraft minecraft) {
        return (ItemStack)stackImpl(this, slot, minecraft);
    }

    public boolean hasSlot(int slot) {
        return hasSlotImpl(this, slot);
    }

    public int count() {
        return countImpl(this);
    }

    public long savedAtMillis() {
        Object instance = this;
        return ((InventoryPreset)instance).savedAtMillis;
        }

    public String exportShared(String name_arg) {
        Object instance = this;
        Object name = name_arg;
        Object obj = instance;
        String str = ((String)name).replace('\n', ' ').replace('\r', ' ');
        StringBuilder stringBuilder = new StringBuilder(str);

        for (int i = 0; i < 37; i++) {
            Object obj2 = ((InventoryPreset)obj).encodedSlots[i];
            Object obj3;
            if (obj2 == null) {
                obj3 = null;
            } else {
                obj3 = resolveObject661(((InventoryPreset)obj).encodedSlots[i]);
            }

            if (obj3 != null) {
                stringBuilder.append('\n').append(i).append('=').append((String)obj3);
            }
        }

        String obj4 = stringBuilder.toString();
        Charset utf8 = StandardCharsets.UTF_8;
        byte[] bytes = obj4.getBytes(utf8);
        Deflater deflater = new Deflater(9);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        try {
            deflater.setInput(bytes);
            deflater.finish();
            byte[] bytes2 = new byte[4096];

            while (!deflater.finished()) {
                int obj5 = deflater.deflate(bytes2);
                byteArrayOutputStream.write(bytes2, 0, obj5);
            }
        } catch (Throwable failure) {
            deflater.end();
            throw Exceptions.rethrow(failure);
        }

        deflater.end();
        Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        byte[] bytes3 = byteArrayOutputStream.toByteArray();
        String str2 = encoder.encodeToString(bytes3);
        return (String)(("NXP1:" + str2));

        }

    public static InventoryPreset.Shared importShared(String text_arg) {
        Object text = text_arg;
        if (text == null) {
            return null;
        }

        String obj = ((String)text).replaceAll("\\s+", "");
        int i = obj.indexOf("NXP1:");
        if (i < 0) {
            return null;
        }

        int obj2 = "NXP1:".length();
        int i2 = i + obj2;
        int i3 = i2;

        while (true) {
            int obj3 = obj.length();
            if (i3 >= obj3 || !evalCheck272(obj.charAt(i3))) {
                byte[] obj4;
                try {
                    Decoder urlDecoder = Base64.getUrlDecoder();
                    String str = obj.substring(i2, i3);
                    obj4 = urlDecoder.decode(str);
                } catch (IllegalArgumentException failure) {
                    return null;
                }

                Object obj5 = resolveObject497(obj4);
                if (obj5 == null) {
                    return null;
                }

                String[] obj6 = ((String)obj5).split("\n");
                InventoryPreset inventoryPreset = new InventoryPreset();
                int i4 = 1;

                while (true) {
                    int length = Array.getLength(obj6);
                    if (i4 >= length) {
                        if (countImpl(inventoryPreset) == 0) {
                            return null;
                        }

                        long savedAtMillis = System.currentTimeMillis();
                        inventoryPreset.savedAtMillis = savedAtMillis;
                        String str2 = obj6[0].replaceAll("[^\\p{L}\\p{N} _-]", "").replaceAll("\\s+", " ").strip();
                        if (str2.length() > 24) {
                            str2 = str2.substring(0, 24).strip();
                        }

                        return (InventoryPreset.Shared)(new InventoryPreset.Shared(str2, inventoryPreset));
                    }

                    int obj7 = obj6[i4].indexOf(61);
                    label69:
                    if (obj7 > 0) {
                        int obj8;
                        try {
                            obj8 = Integer.parseInt(obj6[i4].substring(0, obj7));
                        } catch (NumberFormatException failure2) {
                            break label69;
                        }

                        if (obj8 >= 0 && obj8 < 37) {
                            String[] encodedSlots = inventoryPreset.encodedSlots;
                            Object obj9 = obj6[i4];
                            int i5 = obj7 + 1;
                            Object obj10 = resolveObject661(((String)obj9).substring(i5));
                            encodedSlots[obj8] = (String)(obj10);
                        }
                    }

                    i4++;
                }
            }

            i3++;
        }

        }

    public Properties toProperties() {
        return (Properties)toPropertiesImpl(this);
    }

    public static InventoryPreset fromProperties(Properties properties_arg) {
        Object properties = properties_arg;
        Object obj = properties;
        InventoryPreset inventoryPreset = new InventoryPreset();

        for (int i = 0; i < 36; i++) {
            String obj2 = ("slot." + i);
            String str = ((Properties)obj).getProperty(obj2);
            String[] strings = inventoryPreset.encodedSlots;
            if (str == null || str.isBlank()) {
                str = null;
            }

            strings[i] = str;
        }

        String obj3 = ((Properties)obj).getProperty("offhand");
        String[] strings2 = inventoryPreset.encodedSlots;
        byte b = 36;
        if (obj3 == null || obj3.isBlank()) {
            obj3 = null;
        }

        strings2[b] = obj3;

        try {
            long savedAtMillis = Long.parseLong(((Properties)obj).getProperty("saved", "0").strip());
            inventoryPreset.savedAtMillis = savedAtMillis;
        } catch (NumberFormatException failure) {
            inventoryPreset.savedAtMillis = 0L;
        }

        return (InventoryPreset)(inventoryPreset);

        }

    public static int countImpl(Object instance) {
        int obj = 0;
        String[] encodedSlots = ((InventoryPreset)instance).encodedSlots;
        int length = Array.getLength(encodedSlots);

        for (int i = 0; i < length; i++) {
            if (encodedSlots[i] != null) {
                obj++;
            }
        }

        return obj;

    }

    public static Object toPropertiesImpl(Object instance) {
        Object obj = instance;
        Properties properties = new Properties();
        properties.setProperty("version", "1");
        String str = Long.toString(((InventoryPreset)instance).savedAtMillis);
        properties.setProperty("saved", str);

        for (int i = 0; i < 36; i++) {
            if (((InventoryPreset)obj).encodedSlots[i] != null) {
                String obj2 = ("slot." + i);
                Object obj3 = ((InventoryPreset)obj).encodedSlots[i];
                properties.setProperty(obj2, (String)obj3);
            }
        }

        if (((InventoryPreset)obj).encodedSlots[36] != null) {
            Object obj4 = ((InventoryPreset)obj).encodedSlots[36];
            properties.setProperty("offhand", (String)obj4);
        }

        return properties;
    }

    public static boolean hasSlotImpl(Object instance, int slot) {
        return slot >= 0 && slot < 37 && ((InventoryPreset)instance).encodedSlots[slot] != null;
    }

    public static Object stackImpl(Object instance, int slot, Object minecraft) {
        if (slot >= 0 && slot < 37 && ((InventoryPreset)instance).encodedSlots[slot] != null) {
            execStep264(instance, minecraft);
            Object obj = ((InventoryPreset)instance).decodedSlots[slot];
            if (obj == null) {
                obj = ItemStack.EMPTY;
            }

            return obj;
        } else {
            return ItemStack.EMPTY;
        }
    }

    public static void execStep264(Object obj, Object obj2) {
        Object obj3 = obj;
        if (((Minecraft)obj2).level != null) {
            RegistryAccess obj4 = ((Minecraft)obj2).level.registryAccess();
            Object obj5 = ((InventoryPreset)obj).state523;
            if (obj4 != obj5) {
                ((InventoryPreset)obj).state523 = obj4;

                for (int i = 0; i < 37; i++) {
                    ItemStack[] decodedSlots = ((InventoryPreset)obj3).decodedSlots;
                    ItemStack empty = ItemStack.EMPTY;
                    decodedSlots[i] = empty;
                    if (((InventoryPreset)obj3).encodedSlots[i] != null) {
                        try {
                            CompoundTag obj6 = TagParser.parseCompoundFully(((InventoryPreset)obj3).encodedSlots[i]);
                            ItemStack[] decodedSlots2 = ((InventoryPreset)obj3).decodedSlots;
                            Codec codec = ItemStack.CODEC;
                            NbtOps instance = NbtOps.INSTANCE;
                            RegistryOps registryOps = obj4.createSerializationContext(instance);
                            DataResult dataResult = codec.parse(registryOps, obj6);
                            Optional opt = dataResult.result();
                            ItemStack empty2 = ItemStack.EMPTY;
                            Object obj7 = opt.orElse(empty2);
                            ItemStack stack = (ItemStack)obj7;
                            decodedSlots2[i] = stack;
                        } catch (Throwable failure) {
                            if (!(failure instanceof Exception ex)) {
                                throw Exceptions.rethrow(failure);
                            }

                            Object logger = LOGGER;
                            Integer i2 = i;
                            ((Logger)logger).warn("Unable to read inventory preset slot {}", i2, ex);
                        }
                    }
                }

                return;
            }
        }

    }

    public static boolean evalCheck272(char ch) {
        if (ch >= 'A' && ch <= 'Z') {
            return true;
        } else if (ch >= 'a' && ch <= 'z') {
            return true;
        } else {
            return ch >= '0' && ch <= '9' ? true : ch == '-' || ch == '_';
        }
    }

    public static Object resolveObject497(Object obj) {
        Object obj2 = obj;
        Inflater inflater = new Inflater();

        Object obj7;
        label75: {
            String obj6;
            label74: {
                Object obj5;
                label73: {
                    Object obj4;
                    try {
                        try {
                            inflater.setInput((byte[])obj2);
                            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                            byte[] bytes = new byte[4096];

                            while (true) {
                                if (inflater.finished()) {
                                    Charset utf8 = StandardCharsets.UTF_8;
                                    obj6 = byteArrayOutputStream.toString(utf8);
                                    break label74;
                                }

                                int obj3 = inflater.inflate(bytes);
                                if (obj3 == 0 && (inflater.needsInput() || inflater.needsDictionary())) {
                                    obj4 = null;
                                    break;
                                }

                                byteArrayOutputStream.write(bytes, 0, obj3);
                                if (byteArrayOutputStream.size() > 1048576) {
                                    obj5 = null;
                                    break label73;
                                }
                            }
                        } catch (Throwable failure) {
                            if (!(failure instanceof DataFormatException dataFormatException)) {
                                throw Exceptions.rethrow(failure);
                            }

                            obj7 = null;
                            break label75;
                        }
                    } catch (Throwable failure2) {
                        inflater.end();
                        throw Exceptions.rethrow(failure2);
                    }

                    inflater.end();
                    return obj4;
                }

                inflater.end();
                return obj5;
            }

            inflater.end();
            return obj6;
        }

        inflater.end();
        return obj7;


    }

    public static void execStep765(Object obj, int i, Object obj2, Object obj3) {
        Object obj4 = obj;
        int i2 = i;
        Object obj5 = obj2;
        Object obj6 = obj3;
        if (obj2 != null && !((ItemStack)obj2).isEmpty()) {
            try {
                Codec codec = ItemStack.CODEC;
                NbtOps instance = NbtOps.INSTANCE;
                RegistryOps registryOps = ((RegistryAccess)obj6).createSerializationContext(instance);
                DataResult dataResult = codec.encodeStart(registryOps, obj5);
                Object orThrow = dataResult.getOrThrow();
                Tag tag = (Tag)orThrow;
                String[] encodedSlots = ((InventoryPreset)obj4).encodedSlots;
                String str = tag.toString();
                encodedSlots[i2] = str;
                ItemStack[] decodedSlots = ((InventoryPreset)obj4).decodedSlots;
                ItemStack stack = ((ItemStack)obj5).copy();
                decodedSlots[i2] = stack;
            } catch (RuntimeException failure) {
                Object logger = LOGGER;
                Integer i3 = i;
                ((Logger)logger).warn("Unable to remember inventory slot {}", i3, failure);
                String[] encodedSlots2 = ((InventoryPreset)obj).encodedSlots;
                encodedSlots2[i] = null;
                ItemStack[] decodedSlots2 = ((InventoryPreset)obj).decodedSlots;
                ItemStack empty = ItemStack.EMPTY;
                decodedSlots2[i] = empty;
            }
        } else {
            String[] encodedSlots3 = ((InventoryPreset)obj).encodedSlots;
            encodedSlots3[i] = null;
            ItemStack[] decodedSlots3 = ((InventoryPreset)obj).decodedSlots;
            ItemStack empty2 = ItemStack.EMPTY;
            decodedSlots3[i] = empty2;
        }
    }

    public static Object resolveObject661(Object obj) {
        Object obj2 = obj;

        try {
            CompoundTag obj3 = TagParser.parseCompoundFully((String)obj2);
            if (!obj3.contains("id")) {
                return null;
            }

            Object obj4 = obj3.getCompound("components").orElse(null);
            CompoundTag compoundTag2 = (CompoundTag)obj4;
            if (compoundTag2 != null) {
                CompoundTag compoundTag = new CompoundTag();

                for (Object obj5 : compoundTag2.keySet()) {
                    String obj6 = (String)obj5;
                    int i = obj6.indexOf(58);
                    String str;
                    if (i < 0) {
                        str = ("minecraft:" + obj6);
                    } else {
                        str = obj6;
                    }

                    if (((Set)SHARED_COMPONENT_IDS).contains(str)) {
                        Tag obj7 = compoundTag2.get(obj6).copy();
                        compoundTag.put(obj6, obj7);
                    }
                }

                if (compoundTag.isEmpty()) {
                    obj3.remove("components");
                } else {
                    obj3.put("components", compoundTag);
                }
            }

            return obj3.toString();
        } catch (Throwable failure) {
            if (failure instanceof Exception ex) {
                return null;
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    static {
        Logger logger = LogUtils.getLogger();
        LOGGER = logger;
        Set sharedComponentIds = Set.of(
            "minecraft:custom_name",
            "minecraft:item_name",
            "minecraft:potion_contents",
            "minecraft:enchantments",
            "minecraft:stored_enchantments",
            "minecraft:enchantment_glint_override",
            "minecraft:item_model",
            "minecraft:custom_model_data",
            "minecraft:dyed_color"
        );
        SHARED_COMPONENT_IDS = sharedComponentIds;
    }

    public record Shared(String name, InventoryPreset preset) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText12((InventoryPreset.Shared)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum244((InventoryPreset.Shared)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public String name() {
            return (String)nameImpl(this);
        }

        public InventoryPreset preset() {
            Object instance = this;
            return (InventoryPreset)(((InventoryPreset.Shared)instance).preset);
                }

        private static String buildText12(InventoryPreset.Shared shared) {
            return RecordSupport.toString(shared, InventoryPreset.Shared.class, "name;preset", "1:name\n1:preset");
        }

        private static int calcNum244(InventoryPreset.Shared shared) {
            return RecordSupport.hashCode(shared, InventoryPreset.Shared.class, "name;preset", "1:name\n1:preset");
        }

        private static boolean evalCheck529(InventoryPreset.Shared shared, Object obj) {
            return RecordSupport.equals(shared, obj, InventoryPreset.Shared.class, "name;preset", "1:name\n1:preset");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck529((InventoryPreset.Shared)instance, obj);
        }

        public static Object nameImpl(Object instance) {
            return ((InventoryPreset.Shared)instance).name;
        }

    }
}
