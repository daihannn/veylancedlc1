package ru.veylance.client.cosmetic;
import ru.veylance.client.util.AnimalHoodCosmetics;
import ru.veylance.client.util.BackAttachmentCosmetics;
import ru.veylance.client.util.BodyAccessoryCosmetics;
import ru.veylance.client.util.HeadAccessoryCosmetics;
import ru.veylance.client.util.ItemReplacementCosmetics;
import ru.veylance.client.util.WatchCosmetics;
import ru.veylance.client.util.WingCosmetics;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;
import ru.veylance.client.util.RecordSupport;

public final class CosmeticCatalog {
    private static final List entries;
    private static final Map entriesById;
    private static final Map modelsById;

    private CosmeticCatalog() {
    }

    private static void add(String id, CosmeticManager.Slot slot, String name, Supplier builder) {
        CosmeticCatalog.Entry entry = new CosmeticCatalog.Entry(id, slot, name, builder);
        entries.add(entry);
        entriesById.put(id, entry);
    }

    private static void pack(String id, CosmeticManager.Slot slot, String name) {
        add(id, slot, name, slot == CosmeticManager.Slot.PET ? BedrockCosmeticFactory.pet(id) : BedrockCosmeticFactory.worn(id));
    }

    public static List entries() {
        return List.copyOf(entries);
    }

    public static CosmeticMesh icon(String id) {
        CosmeticCatalog.Entry obj = id == null ? null : (CosmeticCatalog.Entry)entriesById.get(id);
        if (obj != null && obj.slot() == CosmeticManager.Slot.WATCH) {
            return WatchCosmetics.icon(id);
        }

        CosmeticModel obj2 = model(id);
        return obj2 == null ? null : obj2.bakeIconMesh(CosmeticPoseInputs.atTime(2.4F));
    }

    public static CosmeticModel model(String id) {
        CosmeticCatalog.Entry obj = id == null ? null : (CosmeticCatalog.Entry)entriesById.get(id);
        return obj == null ? null : (CosmeticModel)modelsById.computeIfAbsent(id, makeFunction6(obj));
    }

    private static CosmeticModel lmb_model_0(CosmeticCatalog.Entry entry, String str) {
        return entry.builder().get();
    }

    private static Supplier<CosmeticModel> resolveSupplier3() {
        return ((Supplier)(() -> HeadAccessoryCosmetics.halo()));
    }

    private static Supplier<CosmeticModel> resolveSupplier69() {
        return ((Supplier)(() -> HeadAccessoryCosmetics.crown()));
    }

    private static Supplier<CosmeticModel> resolveSupplier15() {
        return ((Supplier)(() -> HeadAccessoryCosmetics.horns()));
    }

    private static Supplier<CosmeticModel> resolveSupplier58() {
        return ((Supplier)(() -> HeadAccessoryCosmetics.catEars()));
    }

    private static Supplier<CosmeticModel> resolveSupplier49() {
        return ((Supplier)(() -> HeadAccessoryCosmetics.strawHat()));
    }

    private static Supplier<CosmeticModel> resolveSupplier82() {
        return ((Supplier)(() -> HeadAccessoryCosmetics.topHat()));
    }

    private static Supplier<CosmeticModel> resolveSupplier87() {
        return ((Supplier)(() -> HeadAccessoryCosmetics.witchHat()));
    }

    private static Supplier<CosmeticModel> resolveSupplier91() {
        return ((Supplier)(() -> HeadAccessoryCosmetics.headband()));
    }

    private static Supplier<CosmeticModel> resolveSupplier13() {
        return ((Supplier)(() -> HeadAccessoryCosmetics.headphones()));
    }

    private static Supplier<CosmeticModel> resolveSupplier100() {
        return ((Supplier)(() -> HeadAccessoryCosmetics.propellerCap()));
    }

    private static Supplier<CosmeticModel> resolveSupplier4() {
        return ((Supplier)(() -> HeadAccessoryCosmetics.mushroom()));
    }

    private static Supplier<CosmeticModel> resolveSupplier47() {
        return ((Supplier)(() -> HeadAccessoryCosmetics.sprout()));
    }

    private static Supplier<CosmeticModel> resolveSupplier93() {
        return ((Supplier)(() -> AnimalHoodCosmetics.bear()));
    }

    private static Supplier<CosmeticModel> resolveSupplier25() {
        return ((Supplier)(() -> AnimalHoodCosmetics.fox()));
    }

    private static Supplier<CosmeticModel> resolveSupplier17() {
        return ((Supplier)(() -> AnimalHoodCosmetics.sheep()));
    }

    private static Supplier<CosmeticModel> resolveSupplier95() {
        return ((Supplier)(() -> AnimalHoodCosmetics.axolotl()));
    }

    private static Supplier<CosmeticModel> resolveSupplier55() {
        return ((Supplier)(() -> AnimalHoodCosmetics.frog()));
    }

    private static Supplier<CosmeticModel> resolveSupplier24() {
        return ((Supplier)(() -> AnimalHoodCosmetics.duck()));
    }

    private static Supplier<CosmeticModel> resolveSupplier81() {
        return ((Supplier)(() -> AnimalHoodCosmetics.slime()));
    }

    private static Supplier<CosmeticModel> resolveSupplier2() {
        return ((Supplier)(() -> HeadAccessoryCosmetics.glasses()));
    }

    private static Supplier<CosmeticModel> resolveSupplier106() {
        return ((Supplier)(() -> HeadAccessoryCosmetics.visor()));
    }

    private static Supplier<CosmeticModel> resolveSupplier30() {
        return ((Supplier)(() -> BodyAccessoryCosmetics.scarf()));
    }

    private static Supplier<CosmeticModel> resolveSupplier21() {
        return ((Supplier)(() -> BodyAccessoryCosmetics.chain()));
    }

    private static Supplier<CosmeticModel> resolveSupplier96() {
        return ((Supplier)(() -> BodyAccessoryCosmetics.bowTie()));
    }

    private static Supplier<CosmeticModel> resolveSupplier35() {
        return ((Supplier)(() -> BodyAccessoryCosmetics.katana()));
    }

    private static Supplier<CosmeticModel> resolveSupplier51() {
        return ((Supplier)(() -> BodyAccessoryCosmetics.jetpack()));
    }

    private static Supplier<CosmeticModel> resolveSupplier99() {
        return ((Supplier)(() -> BodyAccessoryCosmetics.backpack()));
    }

    private static Supplier<CosmeticModel> resolveSupplier85() {
        return ((Supplier)(() -> BackAttachmentCosmetics.panda()));
    }

    private static Supplier<CosmeticModel> resolveSupplier72() {
        return ((Supplier)(() -> BackAttachmentCosmetics.shulker()));
    }

    private static Supplier<CosmeticModel> resolveSupplier67() {
        return ((Supplier)(() -> BackAttachmentCosmetics.tactical()));
    }

    private static Supplier<CosmeticModel> resolveSupplier105() {
        return ((Supplier)(() -> BackAttachmentCosmetics.quiver()));
    }

    private static Supplier<CosmeticModel> resolveSupplier() {
        return ((Supplier)(() -> BackAttachmentCosmetics.guitar()));
    }

    private static Supplier<CosmeticModel> resolveSupplier62() {
        return ((Supplier)(() -> WingCosmetics.angel()));
    }

    private static Supplier<CosmeticModel> resolveSupplier6() {
        return ((Supplier)(() -> WingCosmetics.raven()));
    }

    private static Supplier<CosmeticModel> resolveSupplier43() {
        return ((Supplier)(() -> WingCosmetics.phoenix()));
    }

    private static Supplier<CosmeticModel> resolveSupplier8() {
        return ((Supplier)(() -> WingCosmetics.dragon()));
    }

    private static Supplier<CosmeticModel> resolveSupplier94() {
        return ((Supplier)(() -> WingCosmetics.ender()));
    }

    private static Supplier<CosmeticModel> resolveSupplier71() {
        return ((Supplier)(() -> WingCosmetics.demon()));
    }

    private static Supplier<CosmeticModel> resolveSupplier54() {
        return ((Supplier)(() -> WingCosmetics.morpho()));
    }

    private static Supplier<CosmeticModel> resolveSupplier59() {
        return ((Supplier)(() -> WingCosmetics.monarch()));
    }

    private static Supplier<CosmeticModel> resolveSupplier44() {
        return ((Supplier)(() -> WingCosmetics.fairy()));
    }

    private static Supplier<CosmeticModel> resolveSupplier23() {
        return ((Supplier)(() -> WingCosmetics.blades()));
    }

    private static Supplier<CosmeticModel> resolveSupplier101() {
        return ((Supplier)(() -> WingCosmetics.frost()));
    }

    private static Supplier<CosmeticModel> resolveSupplier104() {
        return ((Supplier)(() -> WatchCosmetics.diver()));
    }

    private static Supplier<CosmeticModel> resolveSupplier79() {
        return ((Supplier)(() -> WatchCosmetics.emerald()));
    }

    private static Supplier<CosmeticModel> resolveSupplier34() {
        return ((Supplier)(() -> WatchCosmetics.ocean()));
    }

    private static Supplier<CosmeticModel> resolveSupplier52() {
        return ((Supplier)(() -> WatchCosmetics.chronograph()));
    }

    private static Supplier<CosmeticModel> resolveSupplier41() {
        return ((Supplier)(() -> WatchCosmetics.gold()));
    }

    private static Supplier<CosmeticModel> resolveSupplier57() {
        return ((Supplier)(() -> PetCosmetics.ghost()));
    }

    private static Supplier<CosmeticModel> resolveSupplier48() {
        return ((Supplier)(() -> PetCosmetics.drone()));
    }

    private static Supplier<CosmeticModel> resolveSupplier53() {
        return ((Supplier)(() -> PetCosmetics.star()));
    }

    private static Supplier<CosmeticModel> resolveSupplier37() {
        return ((Supplier)(() -> PetCosmetics.bat()));
    }

    private static Supplier<CosmeticModel> resolveSupplier18() {
        return ((Supplier)(() -> PetCosmetics.jellyfish()));
    }

    private static Supplier<CosmeticModel> resolveSupplier90() {
        return ((Supplier)(() -> PetCosmetics.bee()));
    }

    private static Supplier<CosmeticModel> resolveSupplier98() {
        return ((Supplier)(() -> PetCosmetics.owl()));
    }

    private static Supplier<CosmeticModel> resolveSupplier78() {
        return ((Supplier)(() -> PetCosmetics.dragon()));
    }

    private static Supplier<CosmeticModel> resolveSupplier46() {
        return ((Supplier)(() -> PetCosmetics.cloud()));
    }

    private static Supplier<CosmeticModel> resolveSupplier63() {
        return ((Supplier)(() -> PetCosmetics.magmaCube()));
    }

    private static Supplier<CosmeticModel> resolveSupplier102() {
        return ((Supplier)(() -> PetCosmetics.ember()));
    }

    private static Supplier<CosmeticModel> resolveSupplier20() {
        return ((Supplier)(() -> PetCosmetics.ufo()));
    }

    private static Supplier<CosmeticModel> resolveSupplier7() {
        return ((Supplier)(() -> ItemReplacementCosmetics.idol()));
    }

    private static Supplier<CosmeticModel> resolveSupplier9() {
        return ((Supplier)(() -> ItemReplacementCosmetics.heart()));
    }

    private static Supplier<CosmeticModel> resolveSupplier70() {
        return ((Supplier)(() -> ItemReplacementCosmetics.ankh()));
    }

    private static Supplier<CosmeticModel> resolveSupplier45() {
        return ((Supplier)(() -> ItemReplacementCosmetics.goldenApple()));
    }

    private static Supplier<CosmeticModel> resolveSupplier14() {
        return ((Supplier)(() -> ItemReplacementCosmetics.enchantedApple()));
    }

    private static Supplier<CosmeticModel> resolveSupplier83() {
        return ((Supplier)(() -> ItemReplacementCosmetics.crystal()));
    }

    private static Supplier<CosmeticModel> resolveSupplier60() {
        return ((Supplier)(() -> ItemReplacementCosmetics.anchor()));
    }

    public static Function<String, CosmeticModel> makeFunction6(CosmeticCatalog.Entry entry) {
        return (_p0) -> CosmeticCatalog.readValue1065(entry, (String)_p0);
    }

    public static CosmeticModel readValue1065(CosmeticCatalog.Entry entry, String str) {
        return lmb_model_0(entry, str);
    }

    static {
        ArrayList entries2 = new ArrayList();
        entries = entries2;
        ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap();
        entriesById = concurrentHashMap;
        ConcurrentHashMap concurrentHashMap2 = new ConcurrentHashMap();
        modelsById = concurrentHashMap2;
        CosmeticManager.Slot head = CosmeticManager.Slot.HEAD;
        Supplier supplier = resolveSupplier3();
        add("halo", head, "Нимб", supplier);
        CosmeticManager.Slot head2 = CosmeticManager.Slot.HEAD;
        Supplier supplier2 = resolveSupplier69();
        add("crown", head2, "Корона", supplier2);
        CosmeticManager.Slot head3 = CosmeticManager.Slot.HEAD;
        Supplier supplier3 = resolveSupplier15();
        add("horns", head3, "Рога", supplier3);
        CosmeticManager.Slot head4 = CosmeticManager.Slot.HEAD;
        Supplier supplier4 = resolveSupplier58();
        add("cat_ears", head4, "Кошачьи уши", supplier4);
        CosmeticManager.Slot head5 = CosmeticManager.Slot.HEAD;
        Supplier supplier5 = resolveSupplier49();
        add("straw_hat", head5, "Соломенная шляпа", supplier5);
        CosmeticManager.Slot head6 = CosmeticManager.Slot.HEAD;
        Supplier supplier6 = resolveSupplier82();
        add("top_hat", head6, "Цилиндр", supplier6);
        CosmeticManager.Slot head7 = CosmeticManager.Slot.HEAD;
        Supplier supplier7 = resolveSupplier87();
        add("witch_hat", head7, "Шляпа ведьмы", supplier7);
        CosmeticManager.Slot head8 = CosmeticManager.Slot.HEAD;
        Supplier supplier8 = resolveSupplier91();
        add("headband", head8, "Повязка", supplier8);
        CosmeticManager.Slot head9 = CosmeticManager.Slot.HEAD;
        Supplier supplier9 = resolveSupplier13();
        add("headphones", head9, "Наушники", supplier9);
        CosmeticManager.Slot head10 = CosmeticManager.Slot.HEAD;
        Supplier supplier10 = resolveSupplier100();
        add("hat_propeller", head10, "Кепка с пропеллером", supplier10);
        CosmeticManager.Slot head11 = CosmeticManager.Slot.HEAD;
        Supplier supplier11 = resolveSupplier4();
        add("hat_mushroom", head11, "Мухомор", supplier11);
        CosmeticManager.Slot head12 = CosmeticManager.Slot.HEAD;
        Supplier supplier12 = resolveSupplier47();
        add("hat_sprout", head12, "Росток", supplier12);
        CosmeticManager.Slot head13 = CosmeticManager.Slot.HEAD;
        Supplier supplier13 = resolveSupplier93();
        add("hat_bear", head13, "Мишка", supplier13);
        CosmeticManager.Slot head14 = CosmeticManager.Slot.HEAD;
        Supplier supplier14 = resolveSupplier25();
        add("hat_fox", head14, "Лиса", supplier14);
        CosmeticManager.Slot head15 = CosmeticManager.Slot.HEAD;
        Supplier supplier15 = resolveSupplier17();
        add("hat_sheep", head15, "Овечка", supplier15);
        CosmeticManager.Slot head16 = CosmeticManager.Slot.HEAD;
        Supplier supplier16 = resolveSupplier95();
        add("hat_axolotl", head16, "Аксолотль", supplier16);
        CosmeticManager.Slot head17 = CosmeticManager.Slot.HEAD;
        Supplier supplier17 = resolveSupplier55();
        add("hat_frog", head17, "Лягушка", supplier17);
        CosmeticManager.Slot head18 = CosmeticManager.Slot.HEAD;
        Supplier supplier18 = resolveSupplier24();
        add("hat_duck", head18, "Уточка", supplier18);
        CosmeticManager.Slot head19 = CosmeticManager.Slot.HEAD;
        Supplier supplier19 = resolveSupplier81();
        add("hat_slime", head19, "Слайм", supplier19);
        CosmeticManager.Slot head20 = CosmeticManager.Slot.HEAD;
        pack("hat_moon", head20, "Лунная кепка");
        CosmeticManager.Slot head21 = CosmeticManager.Slot.HEAD;
        pack("hat_nimbus", head21, "Нимб");
        CosmeticManager.Slot head22 = CosmeticManager.Slot.HEAD;
        pack("hat_leaf", head22, "Кепка с листком");
        CosmeticManager.Slot head23 = CosmeticManager.Slot.HEAD;
        pack("hat_froggy", head23, "Лягушонок");
        CosmeticManager.Slot head24 = CosmeticManager.Slot.HEAD;
        pack("hat_penguin", head24, "Пингвинёнок");
        CosmeticManager.Slot head25 = CosmeticManager.Slot.HEAD;
        pack("hat_panama", head25, "Панама");
        CosmeticManager.Slot head26 = CosmeticManager.Slot.HEAD;
        pack("hat_teddy", head26, "Плюшевый мишка");
        CosmeticManager.Slot head27 = CosmeticManager.Slot.HEAD;
        pack("hat_armadillo", head27, "Броненосец");
        CosmeticManager.Slot head28 = CosmeticManager.Slot.HEAD;
        pack("hat_camel", head28, "Верблюд");
        CosmeticManager.Slot head29 = CosmeticManager.Slot.HEAD;
        pack("hat_chicken", head29, "Курица");
        CosmeticManager.Slot head30 = CosmeticManager.Slot.HEAD;
        pack("hat_toad", head30, "Жаба");
        CosmeticManager.Slot head31 = CosmeticManager.Slot.HEAD;
        pack("hat_lamb", head31, "Барашек");
        CosmeticManager.Slot face = CosmeticManager.Slot.FACE;
        Supplier supplier20 = resolveSupplier2();
        add("glasses", face, "Пиксельные очки", supplier20);
        CosmeticManager.Slot face2 = CosmeticManager.Slot.FACE;
        Supplier supplier21 = resolveSupplier106();
        add("visor", face2, "Визор", supplier21);
        CosmeticManager.Slot face3 = CosmeticManager.Slot.FACE;
        pack("mask_diamond", face3, "Алмазная маска");
        CosmeticManager.Slot neck = CosmeticManager.Slot.NECK;
        Supplier supplier22 = resolveSupplier30();
        add("scarf", neck, "Шарф", supplier22);
        CosmeticManager.Slot neck2 = CosmeticManager.Slot.NECK;
        Supplier supplier23 = resolveSupplier21();
        add("chain", neck2, "Цепь", supplier23);
        CosmeticManager.Slot neck3 = CosmeticManager.Slot.NECK;
        Supplier supplier24 = resolveSupplier96();
        add("bow_tie", neck3, "Бабочка", supplier24);
        CosmeticManager.Slot back = CosmeticManager.Slot.BACK;
        Supplier supplier25 = resolveSupplier35();
        add("katana", back, "Катана", supplier25);
        CosmeticManager.Slot back2 = CosmeticManager.Slot.BACK;
        Supplier supplier26 = resolveSupplier51();
        add("jetpack", back2, "Джетпак", supplier26);
        CosmeticManager.Slot back3 = CosmeticManager.Slot.BACK;
        Supplier supplier27 = resolveSupplier99();
        add("backpack", back3, "Рюкзак", supplier27);
        CosmeticManager.Slot back4 = CosmeticManager.Slot.BACK;
        Supplier supplier28 = resolveSupplier85();
        add("backpack_panda", back4, "Панда", supplier28);
        CosmeticManager.Slot back5 = CosmeticManager.Slot.BACK;
        Supplier supplier29 = resolveSupplier72();
        add("backpack_shulker", back5, "Шалкер", supplier29);
        CosmeticManager.Slot back6 = CosmeticManager.Slot.BACK;
        Supplier supplier30 = resolveSupplier67();
        add("backpack_tactical", back6, "Тактический рюкзак", supplier30);
        CosmeticManager.Slot back7 = CosmeticManager.Slot.BACK;
        Supplier supplier31 = resolveSupplier105();
        add("quiver", back7, "Колчан", supplier31);
        CosmeticManager.Slot back8 = CosmeticManager.Slot.BACK;
        Supplier supplier32 = resolveSupplier();
        add("guitar", back8, "Гитара", supplier32);
        CosmeticManager.Slot back9 = CosmeticManager.Slot.BACK;
        pack("back_katana", back9, "Катана за спиной");
        CosmeticManager.Slot back10 = CosmeticManager.Slot.BACK;
        pack("backpack_frog", back10, "Рюкзак-лягушка");
        CosmeticManager.Slot back11 = CosmeticManager.Slot.BACK;
        pack("backpack_leather", back11, "Кожаный рюкзак");
        CosmeticManager.Slot back12 = CosmeticManager.Slot.BACK;
        pack("backpack_black", back12, "Чёрный рюкзак");
        CosmeticManager.Slot back13 = CosmeticManager.Slot.BACK;
        pack("backpack_emblem", back13, "Рюкзак с эмблемой");
        CosmeticManager.Slot back14 = CosmeticManager.Slot.BACK;
        pack("backpack_sport", back14, "Спортивный рюкзак");
        CosmeticManager.Slot back15 = CosmeticManager.Slot.BACK;
        pack("backpack_red", back15, "Красный рюкзак");
        CosmeticManager.Slot back16 = CosmeticManager.Slot.BACK;
        pack("backpack_orange", back16, "Чёрно-оранжевый рюкзак");
        CosmeticManager.Slot back17 = CosmeticManager.Slot.BACK;
        pack("backpack_camo", back17, "Камуфляжный рюкзак");
        CosmeticManager.Slot back18 = CosmeticManager.Slot.BACK;
        pack("backpack_print", back18, "Рюкзак с принтом");
        CosmeticManager.Slot back19 = CosmeticManager.Slot.BACK;
        pack("backpack_graffiti", back19, "Рюкзак с граффити");
        CosmeticManager.Slot wings = CosmeticManager.Slot.WINGS;
        Supplier supplier33 = resolveSupplier62();
        add("wings_angel", wings, "Крылья ангела", supplier33);
        CosmeticManager.Slot wings2 = CosmeticManager.Slot.WINGS;
        Supplier supplier34 = resolveSupplier6();
        add("wings_raven", wings2, "Крылья ворона", supplier34);
        CosmeticManager.Slot wings3 = CosmeticManager.Slot.WINGS;
        Supplier supplier35 = resolveSupplier43();
        add("wings_phoenix", wings3, "Крылья феникса", supplier35);
        CosmeticManager.Slot wings4 = CosmeticManager.Slot.WINGS;
        Supplier supplier36 = resolveSupplier8();
        add("wings_dragon", wings4, "Крылья дракона", supplier36);
        CosmeticManager.Slot wings5 = CosmeticManager.Slot.WINGS;
        Supplier supplier37 = resolveSupplier94();
        add("wings_ender", wings5, "Крылья Края", supplier37);
        CosmeticManager.Slot wings6 = CosmeticManager.Slot.WINGS;
        Supplier supplier38 = resolveSupplier71();
        add("wings_demon", wings6, "Крылья демона", supplier38);
        CosmeticManager.Slot wings7 = CosmeticManager.Slot.WINGS;
        Supplier supplier39 = resolveSupplier54();
        add("wings_morpho", wings7, "Морфо", supplier39);
        CosmeticManager.Slot wings8 = CosmeticManager.Slot.WINGS;
        Supplier supplier40 = resolveSupplier59();
        add("wings_monarch", wings8, "Монарх", supplier40);
        CosmeticManager.Slot wings9 = CosmeticManager.Slot.WINGS;
        Supplier supplier41 = resolveSupplier44();
        add("wings_fairy", wings9, "Крылья феи", supplier41);
        CosmeticManager.Slot wings10 = CosmeticManager.Slot.WINGS;
        Supplier supplier42 = resolveSupplier23();
        add("wings_blades", wings10, "Клинки", supplier42);
        CosmeticManager.Slot wings11 = CosmeticManager.Slot.WINGS;
        Supplier supplier43 = resolveSupplier101();
        add("wings_frost", wings11, "Ледяные осколки", supplier43);
        CosmeticManager.Slot wings12 = CosmeticManager.Slot.WINGS;
        pack("wings_gilded", wings12, "Позолоченные крылья");
        CosmeticManager.Slot wings13 = CosmeticManager.Slot.WINGS;
        pack("wings_dusk", wings13, "Сумеречные крылья");
        CosmeticManager.Slot wings14 = CosmeticManager.Slot.WINGS;
        pack("wings_ghoul", wings14, "Крылья гуля");
        CosmeticManager.Slot wings15 = CosmeticManager.Slot.WINGS;
        pack("wings_rocker", wings15, "Крылья рокера");
        CosmeticManager.Slot wings16 = CosmeticManager.Slot.WINGS;
        pack("wings_water", wings16, "Водяные крылья");
        CosmeticManager.Slot wings17 = CosmeticManager.Slot.WINGS;
        pack("wings_chains", wings17, "Цепи");
        CosmeticManager.Slot wings18 = CosmeticManager.Slot.WINGS;
        pack("wings_trident", wings18, "Трезубцы");
        CosmeticManager.Slot wings19 = CosmeticManager.Slot.WINGS;
        pack("wings_easter", wings19, "Пасхальные крылья");
        CosmeticManager.Slot wings20 = CosmeticManager.Slot.WINGS;
        pack("wings_seraph", wings20, "Крылья серафима");
        CosmeticManager.Slot wings21 = CosmeticManager.Slot.WINGS;
        pack("wings_imp", wings21, "Крылья дракончика");
        CosmeticManager.Slot wings22 = CosmeticManager.Slot.WINGS;
        pack("wings_azure", wings22, "Лазурный дракон");
        CosmeticManager.Slot wings23 = CosmeticManager.Slot.WINGS;
        pack("wings_spider", wings23, "Паучьи крылья");
        CosmeticManager.Slot wings24 = CosmeticManager.Slot.WINGS;
        pack("wings_volcano", wings24, "Вулканические крылья");
        CosmeticManager.Slot watch = CosmeticManager.Slot.WATCH;
        Supplier supplier44 = resolveSupplier104();
        add("watch_diver", watch, "Дайвер", supplier44);
        CosmeticManager.Slot watch2 = CosmeticManager.Slot.WATCH;
        Supplier supplier45 = resolveSupplier79();
        add("watch_emerald", watch2, "Изумрудный дайвер", supplier45);
        CosmeticManager.Slot watch3 = CosmeticManager.Slot.WATCH;
        Supplier supplier46 = resolveSupplier34();
        add("watch_ocean", watch3, "Океан", supplier46);
        CosmeticManager.Slot watch4 = CosmeticManager.Slot.WATCH;
        Supplier supplier47 = resolveSupplier52();
        add("watch_chronograph", watch4, "Хронограф", supplier47);
        CosmeticManager.Slot watch5 = CosmeticManager.Slot.WATCH;
        Supplier supplier48 = resolveSupplier41();
        add("watch_gold", watch5, "Золотые", supplier48);
        CosmeticManager.Slot pet = CosmeticManager.Slot.PET;
        Supplier supplier49 = resolveSupplier57();
        add("pet_ghost", pet, "Призрак", supplier49);
        CosmeticManager.Slot pet2 = CosmeticManager.Slot.PET;
        Supplier supplier50 = resolveSupplier48();
        add("pet_drone", pet2, "Дрон", supplier50);
        CosmeticManager.Slot pet3 = CosmeticManager.Slot.PET;
        Supplier supplier51 = resolveSupplier53();
        add("pet_star", pet3, "Звёздочка", supplier51);
        CosmeticManager.Slot pet4 = CosmeticManager.Slot.PET;
        Supplier supplier52 = resolveSupplier37();
        add("pet_bat", pet4, "Летучая мышь", supplier52);
        CosmeticManager.Slot pet5 = CosmeticManager.Slot.PET;
        Supplier supplier53 = resolveSupplier18();
        add("pet_jellyfish", pet5, "Медуза", supplier53);
        CosmeticManager.Slot pet6 = CosmeticManager.Slot.PET;
        Supplier supplier54 = resolveSupplier90();
        add("pet_bee", pet6, "Пчела", supplier54);
        CosmeticManager.Slot pet7 = CosmeticManager.Slot.PET;
        Supplier supplier55 = resolveSupplier98();
        add("pet_owl", pet7, "Сова", supplier55);
        CosmeticManager.Slot pet8 = CosmeticManager.Slot.PET;
        Supplier supplier56 = resolveSupplier78();
        add("pet_dragon", pet8, "Дракончик", supplier56);
        CosmeticManager.Slot pet9 = CosmeticManager.Slot.PET;
        Supplier supplier57 = resolveSupplier46();
        add("pet_cloud", pet9, "Тучка", supplier57);
        CosmeticManager.Slot pet10 = CosmeticManager.Slot.PET;
        Supplier supplier58 = resolveSupplier63();
        add("pet_magma", pet10, "Магмовый куб", supplier58);
        CosmeticManager.Slot pet11 = CosmeticManager.Slot.PET;
        Supplier supplier59 = resolveSupplier102();
        add("pet_ember", pet11, "Огонёк", supplier59);
        CosmeticManager.Slot pet12 = CosmeticManager.Slot.PET;
        Supplier supplier60 = resolveSupplier20();
        add("pet_ufo", pet12, "НЛО", supplier60);
        CosmeticManager.Slot pet13 = CosmeticManager.Slot.PET;
        pack("pet_creeper", pet13, "Крипер");
        CosmeticManager.Slot pet14 = CosmeticManager.Slot.PET;
        pack("pet_swordsman", pet14, "Мечник");
        CosmeticManager.Slot pet15 = CosmeticManager.Slot.PET;
        pack("pet_shadow", pet15, "Тень");
        CosmeticManager.Slot pet16 = CosmeticManager.Slot.PET;
        pack("pet_leopard", pet16, "Леопард");
        CosmeticManager.Slot pet17 = CosmeticManager.Slot.PET;
        pack("pet_cake", pet17, "Тортик");
        CosmeticManager.Slot pet18 = CosmeticManager.Slot.PET;
        pack("pet_honeybee", pet18, "Медовая пчела");
        CosmeticManager.Slot pet19 = CosmeticManager.Slot.PET;
        pack("pet_penguin", pet19, "Пингвин");
        CosmeticManager.Slot pet20 = CosmeticManager.Slot.PET;
        pack("pet_emblem", pet20, "Эмблема");
        CosmeticManager.Slot pet21 = CosmeticManager.Slot.PET;
        pack("pet_diamond", pet21, "Алмаз");
        CosmeticManager.Slot pet22 = CosmeticManager.Slot.PET;
        pack("pet_radish", pet22, "Редиска");
        CosmeticManager.Slot pet23 = CosmeticManager.Slot.PET;
        pack("pet_imp", pet23, "Чертёнок");
        CosmeticManager.Slot pet24 = CosmeticManager.Slot.PET;
        pack("pet_cherub", pet24, "Ангелочек");
        CosmeticManager.Slot totem = CosmeticManager.Slot.TOTEM;
        Supplier supplier61 = resolveSupplier7();
        add("totem_idol", totem, "Идол", supplier61);
        CosmeticManager.Slot totem2 = CosmeticManager.Slot.TOTEM;
        Supplier supplier62 = resolveSupplier9();
        add("totem_heart", totem2, "Сердце", supplier62);
        CosmeticManager.Slot totem3 = CosmeticManager.Slot.TOTEM;
        Supplier supplier63 = resolveSupplier70();
        add("totem_ankh", totem3, "Анкх", supplier63);
        CosmeticManager.Slot gapple = CosmeticManager.Slot.GAPPLE;
        Supplier supplier64 = resolveSupplier45();
        add("gapple_cube", gapple, "Золотой куб", supplier64);
        CosmeticManager.Slot enchantedGapple = CosmeticManager.Slot.ENCHANTED_GAPPLE;
        Supplier supplier65 = resolveSupplier14();
        add("egapple_cube", enchantedGapple, "Зачарованный куб", supplier65);
        CosmeticManager.Slot crystal = CosmeticManager.Slot.CRYSTAL;
        Supplier supplier66 = resolveSupplier83();
        add("crystal_shard", crystal, "Осколок", supplier66);
        CosmeticManager.Slot anchor = CosmeticManager.Slot.ANCHOR;
        Supplier supplier67 = resolveSupplier60();
        add("anchor_rune", anchor, "Рунный якорь", supplier67);
    }

    public record Entry(String id, CosmeticManager.Slot slot, String name, Supplier<CosmeticModel> builder) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, CosmeticCatalog.Entry.class, "id;slot;name;builder", "1:id\n1:slot\n1:name\n1:builder");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, CosmeticCatalog.Entry.class, "id;slot;name;builder", "1:id\n1:slot\n1:name\n1:builder");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, CosmeticCatalog.Entry.class, "id;slot;name;builder", "1:id\n1:slot\n1:name\n1:builder");
        }
    }

}
