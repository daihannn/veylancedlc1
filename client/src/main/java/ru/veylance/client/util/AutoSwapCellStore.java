package ru.veylance.client.util;
import ru.veylance.client.config.AtomicProperties;
import ru.veylance.client.config.ClientPaths;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

public final class AutoSwapCellStore {
    private static final Logger LOGGER;
    private final Path configPath;
    private final String[] encodedCells;
    private final ItemStack[] cachedStacks;
    private Object state211;

    public AutoSwapCellStore(int i) {
        int obj = i;
        String[] strings = new String[0];
        this.configPath = ClientPaths.resolvePath("veylance-autoswap.properties", strings);
        this.encodedCells = new String[i];
        this.cachedStacks = new ItemStack[i];
        Path configPath = this.configPath;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (Files.isRegularFile(configPath, linkOptionArr)) {
            Properties properties = new Properties();

            try {
                Path configPath2 = this.configPath;
                OpenOption[] openOptionArr = new OpenOption[0];

                try (InputStream inputStream = Files.newInputStream(configPath2, openOptionArr)) {
                    properties.load(inputStream);
                }
            } catch (Throwable failure3) {
                if (!(failure3 instanceof IllegalArgumentException) && !(failure3 instanceof IOException)) {
                    throw Exceptions.rethrow(failure3);
                }

                Exception obj3 = (Exception)failure3;
                LOGGER.warn("Unable to load AutoSwap cells", obj3);
                return;
            }

            for (int i2 = 0; i2 < obj; i2++) {
                String obj2 = ("cell" + i2);
                String str = properties.getProperty(obj2);
                String[] strings2 = this.encodedCells;
                if (str == null || str.isBlank()) {
                    str = null;
                }

                strings2[i2] = str;
            }
        }


    }

    public ItemStack get(int index, Minecraft minecraft) {
        return (ItemStack)getImpl(this, index, minecraft);
    }

    public void set(int index, ItemStack stack, Minecraft minecraft) {
        setImpl(this, index, stack, minecraft);
    }

    public static Object getImpl(Object instance, int index, Object minecraft) {
        if (index >= 0) {
            int length = Array.getLength(((AutoSwapCellStore)instance).encodedCells);
            if (index < length) {
                execStep339(instance, minecraft);
                Object obj = ((AutoSwapCellStore)instance).cachedStacks[index];
                if (obj == null) {
                    obj = ItemStack.EMPTY;
                }

                return obj;
            }
        }

        return ItemStack.EMPTY;

    }

    public static void setImpl(Object instance, int index, Object stack, Object minecraft) {
        Object obj = instance;
        int i = index;
        if (index >= 0) {
            int length = Array.getLength(((AutoSwapCellStore)instance).encodedCells);
            if (index < length && ((Minecraft)minecraft).level != null) {
                RegistryAccess obj2 = ((Minecraft)minecraft).level.registryAccess();
                if (stack != null && !((ItemStack)stack).isEmpty()) {
                    ItemStack obj3 = ((ItemStack)stack).copyWithCount(1);

                    try {
                        Codec codec = ItemStack.CODEC;
                        NbtOps instance2 = NbtOps.INSTANCE;
                        RegistryOps registryOps = obj2.createSerializationContext(instance2);
                        DataResult dataResult = codec.encodeStart(registryOps, obj3);
                        Object orThrow = dataResult.getOrThrow();
                        Tag tag = (Tag)orThrow;
                        String[] encodedCells = ((AutoSwapCellStore)obj).encodedCells;
                        String str = tag.toString();
                        encodedCells[i] = str;
                        ItemStack[] cachedStacks = ((AutoSwapCellStore)obj).cachedStacks;
                        cachedStacks[i] = obj3;
                    } catch (RuntimeException failure) {
                        LOGGER.warn("Unable to remember AutoSwap item", failure);
                        return;
                    }
                } else {
                    String[] encodedCells2 = ((AutoSwapCellStore)instance).encodedCells;
                    encodedCells2[index] = null;
                    ItemStack[] cachedStacks2 = ((AutoSwapCellStore)instance).cachedStacks;
                    ItemStack empty = ItemStack.EMPTY;
                    cachedStacks2[index] = empty;
                }

                ((AutoSwapCellStore)instance).state211 = obj2;
                execStep410(instance);
                return;
            }
        }

    }

    public static void execStep339(Object obj, Object obj2) {
        Object obj3 = obj;
        if (((Minecraft)obj2).level != null) {
            RegistryAccess obj4 = ((Minecraft)obj2).level.registryAccess();
            Object obj5 = ((AutoSwapCellStore)obj).state211;
            if (obj4 != obj5) {
                ((AutoSwapCellStore)obj).state211 = obj4;
                int i = 0;

                while (true) {
                    int length = Array.getLength(((AutoSwapCellStore)obj3).encodedCells);
                    if (i >= length) {
                        return;
                    }

                    ItemStack[] cachedStacks = ((AutoSwapCellStore)obj3).cachedStacks;
                    ItemStack empty = ItemStack.EMPTY;
                    cachedStacks[i] = empty;
                    if (((AutoSwapCellStore)obj3).encodedCells[i] != null) {
                        try {
                            CompoundTag obj6 = TagParser.parseCompoundFully(((AutoSwapCellStore)obj3).encodedCells[i]);
                            ItemStack[] cachedStacks2 = ((AutoSwapCellStore)obj3).cachedStacks;
                            Codec codec = ItemStack.CODEC;
                            NbtOps instance = NbtOps.INSTANCE;
                            RegistryOps registryOps = obj4.createSerializationContext(instance);
                            DataResult dataResult = codec.parse(registryOps, obj6);
                            Optional opt = dataResult.result();
                            ItemStack empty2 = ItemStack.EMPTY;
                            Object obj7 = opt.orElse(empty2);
                            ItemStack stack = (ItemStack)obj7;
                            cachedStacks2[i] = stack;
                        } catch (Throwable failure) {
                            if (!(failure instanceof Exception ex)) {
                                throw Exceptions.rethrow(failure);
                            }

                            Logger logger = LOGGER;
                            Integer i2 = i;
                            logger.warn("Unable to read AutoSwap cell {}", i2, ex);
                        }
                    }

                    i++;
                }
            }
        }

    }

    public static void execStep410(Object obj) {
        Object obj2 = obj;
        Properties properties = new Properties();
        int i = 0;

        while (true) {
            int length = Array.getLength(((AutoSwapCellStore)obj2).encodedCells);
            if (i >= length) {
                try {
                    AtomicProperties.store(((AutoSwapCellStore)obj2).configPath, properties, "Veylance AutoSwap ring cells");
                } catch (Throwable failure) {
                    if (!(failure instanceof IOException ioEx)) {
                        throw Exceptions.rethrow(failure);
                    }

                    LOGGER.warn("Unable to save AutoSwap cells", ioEx);
                }

                return;
            }

            if (((AutoSwapCellStore)obj2).encodedCells[i] != null) {
                String obj3 = ("cell" + i);
                Object obj4 = ((AutoSwapCellStore)obj2).encodedCells[i];
                properties.setProperty(obj3, (String)obj4);
            }

            i++;
        }

    }

    static {
        Logger logger = LogUtils.getLogger();
        LOGGER = logger;
    }
}
