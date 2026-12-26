package ru.veylance.client.util;
import ru.veylance.client.config.AtomicProperties;
import ru.veylance.client.config.ClientPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BlockEspConfig {
    private static final Logger LOGGER;
    public static final BlockEspConfig INSTANCE;
    public static final int AUTO_COLOR = -1;
    public static final int MAX_ENTRIES = 64;
    private static final Map DEFAULT_COLORS;
    private final Path configPath = ClientPaths.resolvePath("veylance-blockesp.properties");
    private final List entries = new ArrayList();
    private int version;

    private BlockEspConfig() {
        this.load();
    }

    public synchronized List entries() {
        return List.copyOf(this.entries);
    }

    public synchronized int version() {
        return this.version;
    }

    public synchronized BlockEspConfig.Entry find(Block block) {
        for (BlockEspConfig.Entry entry : (Iterable<BlockEspConfig.Entry>)(Object)(this.entries)) {
            Block obj = entry.block();
            if (obj != null && blockFamily(obj).contains(block)) {
                return entry;
            }
        }

        return null;
    }

    public synchronized BlockEspConfig.Change add(Block block, int color) {
        Identifier key = BuiltInRegistries.BLOCK.getKey(block);
        BlockEspConfig.Entry entry = this.find(block);
        if (entry != null) {
            if (color != -1 && color != entry.color()) {
                this.entries.set(this.entries.indexOf(entry), new BlockEspConfig.Entry(entry.id(), color));
                this.changed();
                return BlockEspConfig.Change.RECOLORED;
            } else {
                return BlockEspConfig.Change.ALREADY;
            }
        } else {
            if (this.entries.size() >= 64) {
                return BlockEspConfig.Change.FULL;
            }

            this.entries.add(new BlockEspConfig.Entry(key, color));
            this.changed();
            return BlockEspConfig.Change.ADDED;
        }
    }

    public synchronized BlockEspConfig.Entry remove(Block block) {
        BlockEspConfig.Entry obj = this.find(block);
        if (obj == null) {
            return null;
        }

        this.entries.remove(obj);
        this.changed();
        return obj;
    }

    public synchronized int clear() {
        int obj = this.entries.size();
        if (obj == 0) {
            return 0;
        }

        this.entries.clear();
        this.changed();
        return obj;
    }

    public static Set blockFamily(Block block) {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        linkedHashSet.add(block);
        if (block instanceof ShulkerBoxBlock && ((ShulkerBoxBlock)block).getColor() == null) {
            for (Block block2 : BuiltInRegistries.BLOCK) {
                if (block2 instanceof ShulkerBoxBlock) {
                    linkedHashSet.add(block2);
                }
            }

            return linkedHashSet;
        } else {
            Identifier key = BuiltInRegistries.BLOCK.getKey(block);
            String path = key.getPath();
            if (!path.endsWith("_ore")) {
                return linkedHashSet;
            }

            String obj = path.startsWith("deepslate_") ? path.substring("deepslate_".length()) : path;

            for (String str : new String[]{obj, "deepslate_" + obj}) {
                Optional optional = BuiltInRegistries.BLOCK.getOptional(Identifier.fromNamespaceAndPath(key.getNamespace(), str));
                Objects.requireNonNull(linkedHashSet);
                optional.ifPresent(makeConsumer39(linkedHashSet));
            }

            return linkedHashSet;
        }
    }

    public static String familyKey(Identifier id) {
        String path = id.getPath();
        if (path.startsWith("deepslate_") && path.endsWith("_ore")) {
            path = path.substring("deepslate_".length());
        }

        return id.getNamespace() + ":" + path;
    }

    public static int defaultColor(Block block) {
        if (block instanceof ShulkerBoxBlock) {
            DyeColor color = ((ShulkerBoxBlock)block).getColor();
            return color == null ? 10255318 : vivid(color.getTextureDiffuseColor() & 16777215);
        }

        Identifier key = BuiltInRegistries.BLOCK.getKey(block);
        if (key.getNamespace().equals("minecraft")) {
            String obj = familyKey(key);
            Integer i = (Integer)DEFAULT_COLORS.get(obj.substring(obj.indexOf(58) + 1));
            if (i != null) {
                return i;
            }
        }

        return vivid(block.defaultMapColor().col);
    }

    public static int vivid(int i) {
        float obj = (i >> 16 & 0xFF) / 255.0F;
        float f = (i >> 8 & 0xFF) / 255.0F;
        float f2 = (i & 0xFF) / 255.0F;
        float f3 = Math.max(obj, Math.max(f, f2));
        float f4 = Math.min(obj, Math.min(f, f2));
        float f5 = f3 - f4;
        float f6 = 0.0F;
        if (f5 > 1.0E-5F) {
            if (f3 == obj) {
                f6 = (f - f2) / f5 / 6.0F;
            } else if (f3 == f) {
                f6 = ((f2 - obj) / f5 + 2.0F) / 6.0F;
            } else {
                f6 = ((obj - f) / f5 + 4.0F) / 6.0F;
            }

            if (f6 < 0.0F) {
                f6++;
            }
        }

        float obj2 = f3 <= 0.0F ? 0.0F : f5 / f3;
        if (obj2 > 0.08F) {
            obj2 = Math.max(obj2, 0.55F);
        }

        return Mth.hsvToRgb(f6, obj2, Math.max(f3, 0.92F)) & 16777215;
    }

    public static int parseColor(String text) {
        if (text != null && text.startsWith("#")) {
            String obj = text.substring(1);
            if (obj.length() == 3) {
                obj = "" + obj.charAt(0) + obj.charAt(0) + obj.charAt(1) + obj.charAt(1) + obj.charAt(2) + obj.charAt(2);
            }

            if (obj.length() != 6) {
                return -2;
            }

            try {
                return Integer.parseInt(obj, 16);
            } catch (NumberFormatException failure) {
                return -2;
            }
        } else {
            return -2;
        }

    }

    public static String formatColor(int rgb) {
        return String.format(Locale.ROOT, "#%06X", rgb & 16777215);
    }

    private void changed() {
        this.version++;
        this.save();
    }

    private synchronized void load() {
        if (Files.isRegularFile(this.configPath)) {
            try {
                Properties obj = AtomicProperties.load(this.configPath);
                ArrayList list = new ArrayList<>(obj.stringPropertyNames());
                list.sort(Comparator.comparingInt(((ToIntFunction)((_p0) -> BlockEspConfig.readValue1153((String)_p0)))));

                for (String str : (Iterable<String>)(Object)(list)) {
                    String[] obj2 = obj.getProperty(str).split("\t", -1);
                    Identifier id = Identifier.tryParse(obj2[0].strip());
                    if (id != null && !this.entries.stream().anyMatch(makePredicate49(id))) {
                        int obj3 = obj2.length > 1 ? parseColor(obj2[1].strip()) : -2;
                        this.entries.add(new BlockEspConfig.Entry(id, obj3 < 0 ? -1 : obj3));
                        if (this.entries.size() >= 64) {
                            break;
                        }
                    }
                }

                this.version++;
            } catch (Throwable failure) {
                if (!(failure instanceof IllegalArgumentException) && !(failure instanceof IOException)) {
                    throw Exceptions.rethrow(failure);
                }

                Exception obj4 = (Exception)failure;
                LOGGER.warn("Unable to load the block highlight list", obj4);
            }
        }

    }

    private static int order(String str) {
        try {
            return Integer.parseInt(str.substring(1));
        } catch (IndexOutOfBoundsException | NumberFormatException failure) {
            return Integer.MAX_VALUE;
        }

    }

    private synchronized void save() {
        Properties properties = new Properties();

        for (int i = 0; i < this.entries.size(); i++) {
            BlockEspConfig.Entry obj = (BlockEspConfig.Entry)this.entries.get(i);
            properties.setProperty("b" + i, obj.id() + "\t" + (obj.color() == -1 ? "" : formatColor(obj.color())));
        }

        try {
            AtomicProperties.store(this.configPath, properties, "Block highlight list: id, colour");
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            LOGGER.warn("Unable to save the block highlight list", ioEx);
        }

    }

    private static boolean lmb_load_0(Identifier id2, BlockEspConfig.Entry entry) {
        return entry.id().equals(id2);
    }

    public static Consumer<Block> makeConsumer39(Set set) {
        return (_p0) -> { set.add((Block)_p0); };
    }

    public static Predicate<BlockEspConfig.Entry> makePredicate49(Identifier id) {
        return (_p0) -> BlockEspConfig.readValue1154(id, (BlockEspConfig.Entry)_p0);
    }

    public static int readValue1153(String str) {
        return order(str);
    }

    public static boolean readValue1154(Identifier id, BlockEspConfig.Entry entry) {
        return lmb_load_0(id, entry);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/blockesp");
        LOGGER = logger;
        BlockEspConfig instance = new BlockEspConfig();
        INSTANCE = instance;
        Map.Entry[] entryArr = new Map.Entry[47];
        Integer i = 4910553;
        Map.Entry entry2 = Map.entry("diamond_ore", i);
        entryArr[0] = entry2;
        Integer i2 = 3074170;
        Map.Entry entry3 = Map.entry("emerald_ore", i2);
        entryArr[1] = entry3;
        Integer i3 = 16767050;
        Map.Entry entry4 = Map.entry("gold_ore", i3);
        entryArr[2] = entry4;
        Integer i4 = 16767050;
        Map.Entry entry5 = Map.entry("nether_gold_ore", i4);
        entryArr[3] = entry5;
        Integer i5 = 15251604;
        Map.Entry entry6 = Map.entry("iron_ore", i5);
        entryArr[4] = entry6;
        Integer i6 = 16747084;
        Map.Entry entry7 = Map.entry("copper_ore", i6);
        entryArr[5] = entry7;
        Integer i7 = 12107462;
        Map.Entry entry8 = Map.entry("coal_ore", i7);
        entryArr[6] = entry8;
        Integer i8 = 4881919;
        Map.Entry entry9 = Map.entry("lapis_ore", i8);
        entryArr[7] = entry9;
        Integer i9 = 16726843;
        Map.Entry entry10 = Map.entry("redstone_ore", i9);
        entryArr[8] = entry10;
        Integer i10 = 15920356;
        Map.Entry entry11 = Map.entry("nether_quartz_ore", i10);
        entryArr[9] = entry11;
        Integer i11 = 13666926;
        Map.Entry entry12 = Map.entry("ancient_debris", i11);
        entryArr[10] = entry12;
        Integer i12 = 6087167;
        Map.Entry entry13 = Map.entry("spawner", i12);
        entryArr[11] = entry13;
        Integer i13 = 6087167;
        Map.Entry entry14 = Map.entry("trial_spawner", i13);
        entryArr[12] = entry14;
        Integer i14 = 9414911;
        Map.Entry entry15 = Map.entry("vault", i14);
        entryArr[13] = entry15;
        Integer i15 = 16757051;
        Map.Entry entry16 = Map.entry("chest", i15);
        entryArr[14] = entry16;
        Integer i16 = 16734779;
        Map.Entry entry17 = Map.entry("trapped_chest", i16);
        entryArr[15] = entry17;
        Integer i17 = 11820287;
        Map.Entry entry18 = Map.entry("ender_chest", i17);
        entryArr[16] = entry18;
        Integer i18 = 13208399;
        Map.Entry entry19 = Map.entry("barrel", i18);
        entryArr[17] = entry19;
        Integer i19 = 8388592;
        Map.Entry entry20 = Map.entry("beacon", i19);
        entryArr[18] = entry20;
        Integer i20 = 12619007;
        Map.Entry entry21 = Map.entry("budding_amethyst", i20);
        entryArr[19] = entry21;
        Integer i21 = 12619007;
        Map.Entry entry22 = Map.entry("amethyst_cluster", i21);
        entryArr[20] = entry22;
        Integer i22 = 15914634;
        Map.Entry entry23 = Map.entry("suspicious_sand", i22);
        entryArr[21] = entry23;
        Integer i23 = 12101786;
        Map.Entry entry24 = Map.entry("suspicious_gravel", i23);
        entryArr[22] = entry24;
        Integer i24 = 10217648;
        Map.Entry entry25 = Map.entry("end_portal_frame", i24);
        entryArr[23] = entry25;
        Integer i25 = 4910553;
        Map.Entry entry26 = Map.entry("diamond_block", i25);
        entryArr[24] = entry26;
        Integer i26 = 3074170;
        Map.Entry entry27 = Map.entry("emerald_block", i26);
        entryArr[25] = entry27;
        Integer i27 = 16767050;
        Map.Entry entry28 = Map.entry("gold_block", i27);
        entryArr[26] = entry28;
        Integer i28 = 15263976;
        Map.Entry entry29 = Map.entry("iron_block", i28);
        entryArr[27] = entry29;
        Integer i29 = 10849414;
        Map.Entry entry30 = Map.entry("netherite_block", i29);
        entryArr[28] = entry30;
        Integer i30 = 16730685;
        Map.Entry entry31 = Map.entry("tnt", i30);
        entryArr[29] = entry31;
        Integer i31 = 10134445;
        Map.Entry entry32 = Map.entry("hopper", i31);
        entryArr[30] = entry32;
        Integer i32 = 12765132;
        Map.Entry entry33 = Map.entry("dispenser", i32);
        entryArr[31] = entry33;
        Integer i33 = 12765132;
        Map.Entry entry34 = Map.entry("dropper", i33);
        entryArr[32] = entry34;
        Integer i34 = 16753226;
        Map.Entry entry35 = Map.entry("furnace", i34);
        entryArr[33] = entry35;
        Integer i35 = 16753226;
        Map.Entry entry36 = Map.entry("blast_furnace", i35);
        entryArr[34] = entry36;
        Integer i36 = 16753226;
        Map.Entry entry37 = Map.entry("smoker", i36);
        entryArr[35] = entry37;
        Integer i37 = 11820287;
        Map.Entry entry38 = Map.entry("enchanting_table", i37);
        entryArr[36] = entry38;
        Integer i38 = 10134445;
        Map.Entry entry39 = Map.entry("anvil", i38);
        entryArr[37] = entry39;
        Integer i39 = 16767050;
        Map.Entry entry40 = Map.entry("brewing_stand", i39);
        entryArr[38] = entry40;
        Integer i40 = 16757051;
        Map.Entry entry41 = Map.entry("crafter", i40);
        entryArr[39] = entry41;
        Integer i41 = 14714714;
        Map.Entry entry42 = Map.entry("decorated_pot", i41);
        entryArr[40] = entry42;
        Integer i42 = 16763196;
        Map.Entry entry43 = Map.entry("bee_nest", i42);
        entryArr[41] = entry43;
        Integer i43 = 16763196;
        Map.Entry entry44 = Map.entry("beehive", i43);
        entryArr[42] = entry44;
        Integer i44 = 11820287;
        Map.Entry entry45 = Map.entry("respawn_anchor", i44);
        entryArr[43] = entry45;
        Integer i45 = 12765132;
        Map.Entry entry46 = Map.entry("lodestone", i45);
        entryArr[44] = entry46;
        Integer i46 = 11820287;
        Map.Entry entry47 = Map.entry("nether_portal", i46);
        entryArr[45] = entry47;
        Integer i47 = 6087167;
        Map.Entry entry48 = Map.entry("end_portal", i47);
        entryArr[46] = entry48;
        Map defaultColors = Map.ofEntries(entryArr);
        DEFAULT_COLORS = defaultColors;
    }

    public enum Change {
        ADDED,
        RECOLORED,
        ALREADY,
        FULL;

        private static BlockEspConfig.Change[] $values() {
            return new BlockEspConfig.Change[]{ADDED, RECOLORED, ALREADY, FULL};
        }
    }

    public record Entry(Identifier id, int color) {
        public Block block() {
            return BuiltInRegistries.BLOCK.getOptional(this.id).orElse(null);
        }

        public int rgb() {
            Block obj = this.block();
            return this.color != -1 ? this.color : (obj == null ? 16777215 : BlockEspConfig.defaultColor(obj));
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, BlockEspConfig.Entry.class, "id;color", "1:id\n1:color");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, BlockEspConfig.Entry.class, "id;color", "1:id\n1:color");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, BlockEspConfig.Entry.class, "id;color", "1:id\n1:color");
        }
    }

}
