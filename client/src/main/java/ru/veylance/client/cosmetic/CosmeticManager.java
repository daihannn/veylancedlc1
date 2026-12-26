package ru.veylance.client.cosmetic;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.util.ModelIconRasterizer;
import ru.veylance.client.util.VehicleModelFactory;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3f;
import org.slf4j.Logger;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class CosmeticManager {
    private static final Logger logger4;
    public static final List entries41;
    private static final Map table39;
    public static final CosmeticManager INSTANCE;
    private final Path path10 = ClientPaths.resolvePath("veylance-cosmetics.txt");
    private final Set tracked10 = new LinkedHashSet();
    private final Set tracked11 = new LinkedHashSet();
    private volatile List entries42;
    private String label232 = "fade";
    private int count263 = 71;
    private int count264 = 25;
    private boolean enabled86 = true;
    private boolean enabled87 = true;
    private boolean enabled88 = true;

    private static List resolveList7() {
        ArrayList obj = new ArrayList();

        for (CosmeticCatalog.Entry entry : (Iterable<CosmeticCatalog.Entry>)(Object)(CosmeticCatalog.entries())) {
            obj.add(new CosmeticManager.Item(entry.id(), entry.name(), category(entry.slot()), entry.slot(), null));
        }

        for (KnifeCatalog.Knife knife : (Iterable<KnifeCatalog.Knife>)(Object)(KnifeCatalog.KNIVES)) {
            obj.add(new CosmeticManager.Item("knife_" + knife.id(), knife.name(), "Ножи", CosmeticManager.Slot.KNIFE, null));
        }

        for (VehicleModelFactory.Type type : VehicleModelFactory.Type.values()) {
            obj.add(new CosmeticManager.Item(type.id, type.displayName, "Транспорт", CosmeticManager.Slot.VEHICLE, null, type.rarity));
        }

        return List.copyOf(obj);
    }

    public static String category(CosmeticManager.Slot slot) {
        return switch (slot) {
            case HEAD, FACE -> "Голова";
            case NECK -> "Аксессуары";
            case BACK -> "Спина";
            case WINGS -> "Крылья";
            case WATCH -> "Часы";
            case PET -> "Питомцы";
            case VEHICLE -> "Транспорт";
            case KNIFE -> "Ножи";
            case TOTEM, GAPPLE, ENCHANTED_GAPPLE, ANCHOR, CRYSTAL -> "Предметы";
        };
    }

    private CosmeticManager() {
        try {
            if (Files.isRegularFile(this.path10)) {
                Iterator obj = Files.readAllLines(this.path10, StandardCharsets.UTF_8).iterator();

                while (obj.hasNext()) {
                    String obj2 = ((String)obj.next()).strip();
                    if (obj2.startsWith("skin=")) {
                        this.label232 = ProceduralKnifeModels.findSkinOrDefault(obj2.substring(5)).id();
                    } else if (obj2.startsWith("inspect=")) {
                        try {
                            this.count263 = Integer.parseInt(obj2.substring(8));
                        } catch (NumberFormatException numberFormatException2) {
                        }
                    } else if (obj2.startsWith("vehicle_key=")) {
                        try {
                            this.count264 = Integer.parseInt(obj2.substring(12));
                        } catch (NumberFormatException numberFormatException) {
                        }

                        if (this.count264 == 86) {
                            this.count264 = 25;
                        }
                    } else if (obj2.startsWith("self=")) {
                        this.enabled86 = !"false".equals(obj2.substring(5));
                    } else if (obj2.startsWith("others=")) {
                        this.enabled87 = !"false".equals(obj2.substring(7));
                    } else if (obj2.startsWith("walking=")) {
                        this.enabled88 = !"false".equals(obj2.substring(8));
                    } else if (obj2.startsWith("fav=")) {
                        if (item(obj2.substring(4)) != null) {
                            this.tracked11.add(obj2.substring(4));
                        }
                    } else if (item(obj2) != null) {
                        this.tracked10.add(obj2);
                    }
                }
            }
        } catch (Throwable failure3) {
            if (!(failure3 instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure3);
            }

            logger4.warn("Unable to read cosmetics", ioEx);
        }

        this.process74();

    }

    public static CosmeticManager.Item item(String str) {
        return str == null ? null : (CosmeticManager.Item)table39.get(str);
    }

    public List resolveList9() {
        return this.entries42;
    }

    private void process74() {
        this.entries42 = this.resolveList8().stream().map(makeFunction2(this)).toList();
    }

    public boolean hasMatch6(CosmeticManager.Item item) {
        return this.tracked10.contains(item.id());
    }

    public CosmeticManager.Item resolveItem(CosmeticManager.Slot slot2) {
        Iterator obj = this.tracked10.iterator();

        while (obj.hasNext()) {
            CosmeticManager.Item obj2 = item((String)obj.next());
            if (obj2 != null && obj2.slot() == slot2) {
                return obj2;
            }
        }

        return null;
    }

    public List resolveList8() {
        return this.tracked10.stream().map(((Function)((_p0) -> CosmeticManager.item((String)_p0)))).filter(((Predicate)((_p0) -> Objects.nonNull((CosmeticManager.Item)_p0)))).toList();
    }

    public void toggle(CosmeticManager.Item item) {
        if (!this.tracked10.remove(item.id())) {
            this.tracked10.removeIf(makePredicate(item));
            this.tracked10.add(item.id());
        }

        this.save();
    }

    public void remove(CosmeticManager.Item item) {
        if (this.tracked10.remove(item.id())) {
            this.save();
        }
    }

    public String resolveLabel17() {
        return this.label232;
    }

    public void process75(String str) {
        this.label232 = ProceduralKnifeModels.findSkinOrDefault(str).id();
        this.save();
    }

    public int computeIndex61() {
        return this.count263;
    }

    public void apply5(int i) {
        this.count263 = i;
        this.save();
    }

    public boolean hasMatch7(CosmeticManager.Item item) {
        return this.tracked11.contains(item.id());
    }

    public void apply8(CosmeticManager.Item item) {
        if (!this.tracked11.remove(item.id())) {
            this.tracked11.add(item.id());
        }

        this.save();
    }

    public int computeIndex60() {
        return this.tracked11.size();
    }

    public boolean check35() {
        return this.enabled86;
    }

    public void process77(boolean flag) {
        this.enabled86 = flag;
        this.save();
    }

    public boolean check34() {
        return this.enabled87;
    }

    public void process76(boolean flag) {
        this.enabled87 = flag;
        this.save();
    }

    public boolean walking() {
        return this.enabled88;
    }

    public void apply7(boolean flag) {
        this.enabled88 = flag;
        this.save();
    }

    public int computeIndex62() {
        return this.count264;
    }

    public void apply6(int i) {
        this.count264 = i;
        this.save();
    }

    private void save() {
        this.process74();
        ArrayList list = new ArrayList(this.tracked10);
        list.add("skin=" + this.label232);
        list.add("inspect=" + this.count263);
        list.add("vehicle_key=" + this.count264);
        list.add("self=" + this.enabled86);
        list.add("others=" + this.enabled87);
        list.add("walking=" + this.enabled88);

        for (String str : (Iterable<String>)(Object)(this.tracked11)) {
            list.add("fav=" + str);
        }

        try {
            Files.write(this.path10, list, StandardCharsets.UTF_8);
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            logger4.warn("Unable to save cosmetics", ioEx);
        }

    }

    private static boolean lmb_toggle_0(CosmeticManager.Item item2, String str) {
        CosmeticManager.Item obj = item(str);
        return obj != null && obj.slot() == item2.slot();
    }

    private String lmb_publishEquipment_0(CosmeticManager.Item item) {
        return item.slot() == CosmeticManager.Slot.KNIFE ? item.id() + ":" + this.label232 : item.id();
    }

    private static CosmeticManager.Item lmb_static_0(CosmeticManager.Item item, CosmeticManager.Item item2) {
        return item;
    }

    private static Function<CosmeticManager.Item, String> resolveFunction44() {
        return ((Function)((_p0) -> ((CosmeticManager.Item)_p0).id()));
    }

    private static BinaryOperator resolveBinaryOperator() {
        return ((BinaryOperator)((_p0, _p1) -> CosmeticManager.readValue230((CosmeticManager.Item)_p0, (CosmeticManager.Item)_p1)));
    }

    public static Function<CosmeticManager.Item, String> makeFunction2(CosmeticManager cosmeticManager) {
        return (_p0) -> CosmeticManager.readValue228(cosmeticManager, (CosmeticManager.Item)_p0);
    }

    public static Predicate<String> makePredicate(CosmeticManager.Item item) {
        return (_p0) -> CosmeticManager.readValue229(item, (String)_p0);
    }

    public static String readValue228(CosmeticManager cosmeticManager, CosmeticManager.Item item) {
        return cosmeticManager.lmb_publishEquipment_0(item);
    }

    public static boolean readValue229(CosmeticManager.Item item, String str) {
        return lmb_toggle_0(item, str);
    }

    public static CosmeticManager.Item readValue230(CosmeticManager.Item item, CosmeticManager.Item item2) {
        return lmb_static_0(item, item2);
    }

    static {
        Logger logger = LogUtils.getLogger();
        logger4 = logger;
        List list = resolveList7();
        entries41 = list;
        Stream stream2 = entries41.stream();
        Function function = resolveFunction44();
        Function function2 = Function.identity();
        BinaryOperator binaryOperator = resolveBinaryOperator();
        Collector collector = Collectors.toUnmodifiableMap(function, function2, binaryOperator);
        Object obj = stream2.collect(collector);
        Map map = (Map)obj;
        table39 = map;
        CosmeticManager instance = new CosmeticManager();
        INSTANCE = instance;
    }

    public record Item(String id, String name, String category, CosmeticManager.Slot slot, String image, String rarity) {
        public Item(String str, String str2, String str3, CosmeticManager.Slot slot, String str4) {
            this(str, str2, str3, slot, str4, "");
        }

        public Identifier texture() {
            return Identifier.fromNamespaceAndPath("veylance", "textures/cosmetics/" + (this.image == null ? "white" : this.image) + ".png");
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, CosmeticManager.Item.class, "id;name;category;slot;image;rarity", "1:id\n1:name\n1:category\n1:slot\n1:image\n1:rarity"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, CosmeticManager.Item.class, "id;name;category;slot;image;rarity", "1:id\n1:name\n1:category\n1:slot\n1:image\n1:rarity"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, CosmeticManager.Item.class, "id;name;category;slot;image;rarity", "1:id\n1:name\n1:category\n1:slot\n1:image\n1:rarity"
            );
        }

        public static Object resolveObject419(Object obj) {
            CosmeticManager.Item obj2 = ((CosmeticIconCache.Icon)obj).item;
            CosmeticManager.Slot slot2 = obj2.slot();
            CosmeticManager.Slot knife = CosmeticManager.Slot.KNIFE;
            CosmeticMesh cosmeticMesh;
            Matrix3f matrix3f;
            if (slot2 == knife) {
                String obj3 = obj2.id();
                int i = "knife_".length();
                KnifeCatalog.Model model2 = KnifeCatalog.model(obj3.substring(i));
                if (model2 == null) {
                    return null;
                }

                String obj4 = ((CosmeticIconCache.Icon)obj).skinId;
                cosmeticMesh = KnifeCatalog.iconMesh(model2, obj4);
                matrix3f = new Matrix3f();
            } else {
                CosmeticManager.Slot obj5 = obj2.slot();
                CosmeticManager.Slot vehicle = CosmeticManager.Slot.VEHICLE;
                if (obj5 == vehicle) {
                    cosmeticMesh = VehicleModelFactory.iconMesh(obj2.id());
                    if (cosmeticMesh == null) {
                        return null;
                    }

                    matrix3f = ModelIconRasterizer.view(38.0F, 17.0F);
                } else {
                    cosmeticMesh = CosmeticCatalog.icon(obj2.id());
                    if (cosmeticMesh == null) {
                        return null;
                    }

                    int[] caseBySlot = CosmeticSlotSwitch.CASE_BY_SLOT;
                    int i2 = obj2.slot().ordinal();
                    int i3 = caseBySlot[i2];

                    Matrix3f var11x = switch (i3) {
                        case 1 -> ModelIconRasterizer.view(-24.0F, 18.0F);
                        case 2, 3 -> ModelIconRasterizer.view(160.0F, 12.0F);
                        default -> ModelIconRasterizer.view(28.0F, 16.0F);
                    };
                    float f = -1.0F;
                    float f2 = -1.0F;
                    matrix3f = var11x.scale(1.0F, f, f2);
                }
            }

            if (cosmeticMesh.isEmpty()) {
                return null;
            }

            CosmeticManager.Slot obj6 = obj2.slot();
            CosmeticManager.Slot knife2 = CosmeticManager.Slot.KNIFE;
            float f3;
            if (obj6 == knife2) {
                f3 = 0.98F;
            } else {
                CosmeticManager.Slot obj7 = obj2.slot();
                CosmeticManager.Slot vehicle2 = CosmeticManager.Slot.VEHICLE;
                if (obj7 == vehicle2) {
                    f3 = 0.92F;
                } else {
                    f3 = 0.86F;
                }
            }

            return ModelIconRasterizer.computeIndex69(cosmeticMesh, 256, matrix3f, f3, 2);
        }
    }

    public enum Slot {
        HEAD,
        FACE,
        NECK,
        BACK,
        WINGS,
        WATCH,
        PET,
        VEHICLE,
        KNIFE,
        TOTEM,
        GAPPLE,
        ENCHANTED_GAPPLE,
        ANCHOR,
        CRYSTAL;

        private static CosmeticManager.Slot[] $values() {
            return new CosmeticManager.Slot[]{HEAD, FACE, NECK, BACK, WINGS, WATCH, PET, VEHICLE, KNIFE, TOTEM, GAPPLE, ENCHANTED_GAPPLE, ANCHOR, CRYSTAL};
        }
    }
}
