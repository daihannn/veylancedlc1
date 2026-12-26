package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BlockNameIndex {
    private static final Logger LOGGER;
    private static final String ENGLISH_KEYS = "qwertyuiop[]asdfghjkl;'zxcvbnm,.`";
    private static final String RUSSIAN_KEYS = "йцукенгшщзхъфывапролджэячсмитьбюё";
    private static final int MAX_AMBIGUOUS_OPTIONS = 8;
    private static final int MAX_SUGGESTIONS = 60;
    public static final Map ALIASES;
    private static List cachedIndex;

    private BlockNameIndex() {
    }

    public static synchronized List index() {
        if (cachedIndex == null) {
            UnaryOperator obj = language("en_us");
            UnaryOperator unaryOperator = language("ru_ru");
            DefaultedRegistry block = BuiltInRegistries.BLOCK;
            DefaultedRegistry block2 = BuiltInRegistries.BLOCK;
            Objects.requireNonNull(BuiltInRegistries.BLOCK);
            cachedIndex = build(block, makeFunction7(block2), obj, unaryOperator, ((Function)((_p0) -> BlockNameIndex.readValue425((Block)_p0))));
        }

        return cachedIndex;
    }

    public static BlockNameIndex.Resolution resolveQuery(String query) {
        return resolve(index(), query);
    }

    public static String displayName(Block block) {
        for (BlockNameIndex.Named named : (Iterable<BlockNameIndex.Named>)(Object)(index())) {
            if (named.block() == block) {
                return named.display();
            }
        }

        return block.getName().getString();
    }

    public static List suggestions(String prefix) {
        String obj = prefix == null ? "" : prefix.stripLeading().toLowerCase(Locale.ROOT).replace('ё', 'е');
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        List list = index();

        for (BlockNameIndex.Named named : (Iterable<BlockNameIndex.Named>)(Object)(list)) {
            if (named.display().toLowerCase(Locale.ROOT).replace('ё', 'е').startsWith(obj)) {
                linkedHashSet.add(named.display());
            }

            if (linkedHashSet.size() >= 60) {
                return List.copyOf(linkedHashSet);
            }
        }

        for (BlockNameIndex.Named named2 : (Iterable<BlockNameIndex.Named>)(Object)(list)) {
            String obj2 = named2.id().getNamespace().equals("minecraft") ? named2.id().getPath() : named2.id().toString();
            if (obj2.startsWith(obj)) {
                linkedHashSet.add(obj2);
            }

            if (linkedHashSet.size() >= 60) {
                break;
            }
        }

        return List.copyOf(linkedHashSet);
    }

    public static List build(Iterable blocks, Function identifierOf, UnaryOperator englishTranslation, UnaryOperator russianTranslation, Function currentDisplayName) {
        ArrayList obj = new ArrayList();

        for (Block block : (Iterable<Block>)(Object)(blocks)) {
            if (!block.defaultBlockState().isAir()) {
                Identifier obj2 = (Identifier)identifierOf.apply(block);
                if (obj2 != null) {
                    String descriptionId = block.getDescriptionId();
                    String str = (String)(englishTranslation.apply(descriptionId));
                    String str2 = (String)(russianTranslation.apply(descriptionId));
                    String str3 = (String)currentDisplayName.apply(block);
                    if (descriptionId.equals(str3)) {
                        str3 = null;
                    }

                    LinkedHashSet linkedHashSet = new LinkedHashSet();
                    linkedHashSet.add(normalize(obj2.getPath()));
                    if (!obj2.getNamespace().equals("minecraft")) {
                        linkedHashSet.add(normalize(obj2.toString()));
                    }

                    for (String str4 : new String[]{str, str2, str3}) {
                        if (str4 != null && !str4.isBlank()) {
                            linkedHashSet.add(normalize(str4));
                        }
                    }

                    linkedHashSet.remove("");
                    String str5 = str3 != null ? str3 : (str2 != null ? str2 : (str != null ? str : obj2.getPath()));
                    obj.add(new BlockNameIndex.Named(block, obj2, str5, List.copyOf(linkedHashSet)));
                }
            }
        }

        return List.copyOf(obj);
    }

    public static BlockNameIndex.Resolution resolve(List index, String query) {
        String obj = query == null ? "" : query.strip();
        if (obj.isEmpty()) {
            return BlockNameIndex.Resolution.MISSING;
        }

        if (obj.indexOf(58) > 0) {
            Identifier obj2 = Identifier.tryParse(obj.toLowerCase(Locale.ROOT));
            if (obj2 != null) {
                for (BlockNameIndex.Named named : (Iterable<BlockNameIndex.Named>)(Object)(index)) {
                    if (named.id().equals(obj2)) {
                        return new BlockNameIndex.Resolution(named, List.of(), 1);
                    }
                }
            }
        }

        if (obj.toLowerCase(Locale.ROOT).startsWith("minecraft:")) {
            obj = obj.substring("minecraft:".length());
        }

        BlockNameIndex.Resolution obj3 = match(index, normalize(obj));
        if (obj3.found() == null && obj3.total() <= 0) {
            String obj4 = swapLayout(obj);
            return obj4.equals(obj) ? obj3 : match(index, normalize(obj4));
        } else {
            return obj3;
        }
    }

    public static BlockNameIndex.Resolution match(List index, String normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            return BlockNameIndex.Resolution.MISSING;
        }

        ArrayList obj = new ArrayList();

        for (BlockNameIndex.Named named : (Iterable<BlockNameIndex.Named>)(Object)(index)) {
            if (named.names().contains(normalizedQuery)) {
                obj.add(named);
            }
        }

        if (!obj.isEmpty()) {
            return pick(obj, normalizedQuery);
        }

        String obj2 = (String)ALIASES.get(normalizedQuery);
        if (obj2 != null) {
            for (BlockNameIndex.Named named2 : (Iterable<BlockNameIndex.Named>)(Object)(index)) {
                if (named2.id().getNamespace().equals("minecraft") && named2.id().getPath().equals(obj2)) {
                    return new BlockNameIndex.Resolution(named2, List.of(), 1);
                }
            }
        }

        for (int i = 0; i < 2; i++) {
            for (BlockNameIndex.Named named3 : (Iterable<BlockNameIndex.Named>)(Object)(index)) {
                if (matchesName(named3, normalizedQuery, i)) {
                    obj.add(named3);
                }
            }

            if (!obj.isEmpty()) {
                return pick(obj, normalizedQuery);
            }
        }

        return BlockNameIndex.Resolution.MISSING;
    }

    private static boolean matchesName(BlockNameIndex.Named entry, String query, int pass) {
        for (String str : entry.names()) {
            if (pass == 0 ? wordsMatch(str, query) : str.contains(query)) {
                return true;
            }
        }

        return false;
    }

    public static boolean wordsMatch(String name, String query) {
        String[] obj = name.split(" ");

        for (String str : query.split(" ")) {
            boolean obj2 = false;

            for (String str2 : obj) {
                if (str2.startsWith(str)) {
                    obj2 = true;
                    break;
                }
            }

            if (!obj2) {
                return false;
            }
        }

        return true;
    }

    private static BlockNameIndex.Resolution pick(List matches, String normalizedQuery) {
        if (matches.size() == 1) {
            return new BlockNameIndex.Resolution((BlockNameIndex.Named)matches.getFirst(), List.of(), 1);
        }

        String obj = BlockEspConfig.familyKey(((BlockNameIndex.Named)matches.getFirst()).id());
        if (matches.stream().allMatch(makePredicate14(obj))) {
            for (BlockNameIndex.Named named : (Iterable<BlockNameIndex.Named>)(Object)(matches)) {
                if (named.id().toString().equals(obj)) {
                    return new BlockNameIndex.Resolution(named, List.of(), 1);
                }
            }

            return new BlockNameIndex.Resolution((BlockNameIndex.Named)matches.getFirst(), List.of(), 1);
        } else {
            ArrayList obj2 = new ArrayList(matches);
            obj2.sort(
                Comparator.comparingInt(makeToIntFunction(normalizedQuery))
                    .thenComparingInt(((ToIntFunction)((_p0) -> BlockNameIndex.readValue428((BlockNameIndex.Named)_p0))))
                    .thenComparing(((Function)((_p0) -> ((BlockNameIndex.Named)_p0).display())))
            );
            return new BlockNameIndex.Resolution(null, List.copyOf(obj2.subList(0, Math.min(8, obj2.size()))), obj2.size());
        }
    }

    public static String normalize(String value) {
        StringBuilder stringBuilder = new StringBuilder(value.length());
        boolean flag = false;

        for (int i = 0; i < value.length(); i++) {
            char obj = Character.toLowerCase(value.charAt(i));
            if (obj == 1105) {
                obj = 1077;
            }

            if (Character.isLetterOrDigit(obj)) {
                if (flag && !stringBuilder.isEmpty()) {
                    stringBuilder.append(' ');
                }

                stringBuilder.append(obj);
                flag = false;
            } else {
                flag = true;
            }
        }

        return stringBuilder.toString();
    }

    public static String swapLayout(String value) {
        boolean obj = value.chars().anyMatch(((IntPredicate)((_p0) -> BlockNameIndex.readValue429(_p0))));
        String str = obj ? "йцукенгшщзхъфывапролджэячсмитьбюё" : "qwertyuiop[]asdfghjkl;'zxcvbnm,.`";
        String str2 = obj ? "qwertyuiop[]asdfghjkl;'zxcvbnm,.`" : "йцукенгшщзхъфывапролджэячсмитьбюё";
        StringBuilder stringBuilder = new StringBuilder(value.length());

        for (int i = 0; i < value.length(); i++) {
            char obj2 = Character.toLowerCase(value.charAt(i));
            int i2 = str.indexOf(obj2);
            stringBuilder.append(i2 >= 0 ? str2.charAt(i2) : obj2);
        }

        return stringBuilder.toString();
    }

    private static UnaryOperator<String> language(String languageCode) {
        try {
            return makeUnaryOperator(ClientLanguage.loadFrom(Minecraft.getInstance().getResourceManager(), List.of(languageCode), false));
        } catch (RuntimeException failure) {
            LOGGER.warn("Block names: no {} translations", languageCode, failure);
            return ((UnaryOperator)((_p0) -> BlockNameIndex.readValue431((String)_p0)));
        }
    }

    private static String lmb_language_1(String key) {
        return null;
    }

    private static String lmb_language_0(ClientLanguage language, String key) {
        return language.has(key) ? language.getOrDefault(key, key) : null;
    }

    private static boolean lmb_swapLayout_0(int codePoint) {
        return "йцукенгшщзхъфывапролджэячсмитьбюё".indexOf(Character.toLowerCase(codePoint)) >= 0;
    }

    private static int lmb_pick_2(BlockNameIndex.Named entry) {
        return entry.display().length();
    }

    private static int lmb_pick_1(String query, BlockNameIndex.Named entry) {
        return normalize(entry.display()).startsWith(query) ? 0 : 1;
    }

    private static boolean lmb_pick_0(String family, BlockNameIndex.Named entry) {
        return BlockEspConfig.familyKey(entry.id()).equals(family);
    }

    private static String lmb_index_0(Block block) {
        return block.getName().getString();
    }

    public static Function<Block, Identifier> makeFunction7(DefaultedRegistry defaultedRegistry) {
        return (_p0) -> defaultedRegistry.getKey((Block)_p0);
    }

    public static Predicate<BlockNameIndex.Named> makePredicate14(String str) {
        return (_p0) -> BlockNameIndex.readValue426(str, (BlockNameIndex.Named)_p0);
    }

    public static ToIntFunction makeToIntFunction(String str) {
        return (_p0) -> BlockNameIndex.readValue427(str, (BlockNameIndex.Named)_p0);
    }

    public static UnaryOperator<String> makeUnaryOperator(ClientLanguage clientLanguage) {
        return (_p0) -> BlockNameIndex.readValue430(clientLanguage, (String)_p0);
    }

    public static String readValue425(Block block) {
        return lmb_index_0(block);
    }

    public static boolean readValue426(String str, BlockNameIndex.Named named) {
        return lmb_pick_0(str, named);
    }

    public static int readValue427(String str, BlockNameIndex.Named named) {
        return lmb_pick_1(str, named);
    }

    public static int readValue428(BlockNameIndex.Named named) {
        return lmb_pick_2(named);
    }

    public static boolean readValue429(int i) {
        return lmb_swapLayout_0(i);
    }

    public static String readValue430(ClientLanguage clientLanguage, String str) {
        return lmb_language_0(clientLanguage, str);
    }

    public static String readValue431(String str) {
        return lmb_language_1(str);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/blockesp");
        LOGGER = logger;
        Entry[] entryArr = new Entry[45];
        Entry entry2 = Map.entry("алмаз", "diamond_ore");
        entryArr[0] = entry2;
        Entry entry3 = Map.entry("алмазы", "diamond_ore");
        entryArr[1] = entry3;
        Entry entry4 = Map.entry("алмазка", "diamond_ore");
        entryArr[2] = entry4;
        Entry entry5 = Map.entry("изумруд", "emerald_ore");
        entryArr[3] = entry5;
        Entry entry6 = Map.entry("изумруды", "emerald_ore");
        entryArr[4] = entry6;
        Entry entry7 = Map.entry("золото", "gold_ore");
        entryArr[5] = entry7;
        Entry entry8 = Map.entry("железо", "iron_ore");
        entryArr[6] = entry8;
        Entry entry9 = Map.entry("уголь", "coal_ore");
        entryArr[7] = entry9;
        Entry entry10 = Map.entry("медь", "copper_ore");
        entryArr[8] = entry10;
        Entry entry11 = Map.entry("лазурит", "lapis_ore");
        entryArr[9] = entry11;
        Entry entry12 = Map.entry("редстоун", "redstone_ore");
        entryArr[10] = entry12;
        Entry entry13 = Map.entry("кварц", "nether_quartz_ore");
        entryArr[11] = entry13;
        Entry entry14 = Map.entry("незерит", "ancient_debris");
        entryArr[12] = entry14;
        Entry entry15 = Map.entry("обломки", "ancient_debris");
        entryArr[13] = entry15;
        Entry entry16 = Map.entry("спавнер", "spawner");
        entryArr[14] = entry16;
        Entry entry17 = Map.entry("спавнеры", "spawner");
        entryArr[15] = entry17;
        Entry entry18 = Map.entry("спаунер", "spawner");
        entryArr[16] = entry18;
        Entry entry19 = Map.entry("спаунеры", "spawner");
        entryArr[17] = entry19;
        Entry entry20 = Map.entry("шалкер", "shulker_box");
        entryArr[18] = entry20;
        Entry entry21 = Map.entry("шалкеры", "shulker_box");
        entryArr[19] = entry21;
        Entry entry22 = Map.entry("шулкер", "shulker_box");
        entryArr[20] = entry22;
        Entry entry23 = Map.entry("шулкеры", "shulker_box");
        entryArr[21] = entry23;
        Entry entry24 = Map.entry("шалкер бокс", "shulker_box");
        entryArr[22] = entry24;
        Entry entry25 = Map.entry("эндерсундук", "ender_chest");
        entryArr[23] = entry25;
        Entry entry26 = Map.entry("эндер сундуки", "ender_chest");
        entryArr[24] = entry26;
        Entry entry27 = Map.entry("сундуки", "chest");
        entryArr[25] = entry27;
        Entry entry28 = Map.entry("бочки", "barrel");
        entryArr[26] = entry28;
        Entry entry29 = Map.entry("diamond", "diamond_ore");
        entryArr[27] = entry29;
        Entry entry30 = Map.entry("diamonds", "diamond_ore");
        entryArr[28] = entry30;
        Entry entry31 = Map.entry("emerald", "emerald_ore");
        entryArr[29] = entry31;
        Entry entry32 = Map.entry("emeralds", "emerald_ore");
        entryArr[30] = entry32;
        Entry entry33 = Map.entry("gold", "gold_ore");
        entryArr[31] = entry33;
        Entry entry34 = Map.entry("iron", "iron_ore");
        entryArr[32] = entry34;
        Entry entry35 = Map.entry("coal", "coal_ore");
        entryArr[33] = entry35;
        Entry entry36 = Map.entry("copper", "copper_ore");
        entryArr[34] = entry36;
        Entry entry37 = Map.entry("lapis", "lapis_ore");
        entryArr[35] = entry37;
        Entry entry38 = Map.entry("redstone", "redstone_ore");
        entryArr[36] = entry38;
        Entry entry39 = Map.entry("quartz", "nether_quartz_ore");
        entryArr[37] = entry39;
        Entry entry40 = Map.entry("netherite", "ancient_debris");
        entryArr[38] = entry40;
        Entry entry41 = Map.entry("debris", "ancient_debris");
        entryArr[39] = entry41;
        Entry entry42 = Map.entry("shulker", "shulker_box");
        entryArr[40] = entry42;
        Entry entry43 = Map.entry("shulkers", "shulker_box");
        entryArr[41] = entry43;
        Entry entry44 = Map.entry("echest", "ender_chest");
        entryArr[42] = entry44;
        Entry entry45 = Map.entry("chests", "chest");
        entryArr[43] = entry45;
        Entry entry46 = Map.entry("spawners", "spawner");
        entryArr[44] = entry46;
        Map aliases = Map.ofEntries(entryArr);
        ALIASES = aliases;
    }

    public record Named(Block block, Identifier id, String display, List<String> names) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, BlockNameIndex.Named.class, "block;id;display;names", "1:block\n1:id\n1:display\n1:names");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, BlockNameIndex.Named.class, "block;id;display;names", "1:block\n1:id\n1:display\n1:names");
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(this, other, BlockNameIndex.Named.class, "block;id;display;names", "1:block\n1:id\n1:display\n1:names");
        }
    }

    public record Resolution(BlockNameIndex.Named found, List<BlockNameIndex.Named> options, int total) {
        public static final BlockNameIndex.Resolution MISSING;

        @Override
        public final String toString() {
            return RecordSupport.toString(this, BlockNameIndex.Resolution.class, "found;options;total", "1:found\n1:options\n1:total");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, BlockNameIndex.Resolution.class, "found;options;total", "1:found\n1:options\n1:total");
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(this, other, BlockNameIndex.Resolution.class, "found;options;total", "1:found\n1:options\n1:total");
        }

        static {
            List obj = List.of();
            BlockNameIndex.Resolution missing = new BlockNameIndex.Resolution((BlockNameIndex.Named)null, obj, 0);
            MISSING = missing;
        }
    }
}
