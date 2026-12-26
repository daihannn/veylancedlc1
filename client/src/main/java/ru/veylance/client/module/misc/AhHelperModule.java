package ru.veylance.client.module.misc;
import ru.veylance.client.gui.AuctionHelperOverlay;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ColorSetting;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.module.Setting;
import ru.veylance.client.module.SliderSetting;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class AhHelperModule extends ClientModule {
    private final ColorSetting colorSetting;
    private final ColorSetting lotcolorSetting;
    private final BooleanSetting highlightSetting;
    private final KeyBindSetting searchBindSetting;
    private final ColorSetting durablecolorSetting;
    private final ColorSetting matchcolorSetting;
    private final List entries79;

    public AhHelperModule() {
        super("ahhelper", "AhHelper", ModuleCategory.MISC, "hud-box", 0.0F, false);
        this.colorSetting = (ColorSetting)this.addSetting(new ColorSetting("color", "Цвет цены за единицу", 4577023));
        this.lotcolorSetting = (ColorSetting)this.addSetting(new ColorSetting("lotcolor", "Цвет самого дешёвого лота", 16731528));
        this.highlightSetting = (BooleanSetting)this.addSetting(new BooleanSetting("highlight", "Подсвечивать лоты", true));
        this.searchBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("searchBind", "Поиск предмета в руке"));
        this.durablecolorSetting = (ColorSetting)this.addSetting(new ColorSetting("durablecolor", "Цвет лота с прочностью 85%+", 16761421));
        this.matchcolorSetting = (ColorSetting)this.addSetting(new ColorSetting("matchcolor", "Цвет подходящих незеритовых вещей", 8191851));
        this.entries79 = new ArrayList();
        Item netheriteHelmet = Items.NETHERITE_HELMET;
        armorImpl(this, "helmet", "незер шлем", netheriteHelmet);
        Item netheriteChestplate = Items.NETHERITE_CHESTPLATE;
        armorImpl(this, "chestplate", "незер нагрудник", netheriteChestplate);
        Item netheriteLeggings = Items.NETHERITE_LEGGINGS;
        armorImpl(this, "leggings", "незер поножи", netheriteLeggings);
        Item netheriteBoots = Items.NETHERITE_BOOTS;
        armorImpl(this, "boots", "незер ботинки", netheriteBoots);
        List list = this.entries79;
        Item netheriteSword = Items.NETHERITE_SWORD;
        AhHelperModule$Filter filter = new AhHelperModule$Filter(this, "sword", "незер меч", netheriteSword);
        ResourceKey sharpness = Enchantments.SHARPNESS;
        Object enchantResult = AhHelperModule$Filter.enchantImpl(filter, "sword_sharpness", "незер меч: острота от", sharpness, 10);
        ResourceKey knockback = Enchantments.KNOCKBACK;
        Object enchantResult2 = AhHelperModule$Filter.enchantImpl(enchantResult, "sword_knockback", "незер меч: отдача от", knockback, 5);
        ResourceKey fireAspect = Enchantments.FIRE_ASPECT;
        Object enchantResult3 = AhHelperModule$Filter.enchantImpl(enchantResult2, "sword_fire", "незер меч: заговор огня от", fireAspect, 5);
        ResourceKey unbreaking = Enchantments.UNBREAKING;
        Object enchantResult4 = AhHelperModule$Filter.enchantImpl(enchantResult3, "sword_unbreaking", "незер меч: прочность (чар) от", unbreaking, 5);
        list.add(enchantResult4);
    }

    private void armor(String str, String str2, Item item) {
        armorImpl(this, str, str2, item);
    }

    public int computeIndex87() {
        return runStep270(this);
    }

    public int computeIndex89() {
        return runStep310(this);
    }

    public boolean check119(ItemStack stack) {
        return runStep328(this, stack);
    }

    public static int durability_percent(ItemStack var0_arg) {
        Object obj = var0_arg;
        if (((ItemStack)obj).isDamageableItem() && ((ItemStack)obj).getMaxDamage() > 0) {
            int maxDamage = ((ItemStack)obj).getMaxDamage();
            int damageValue = ((ItemStack)obj).getDamageValue();
            double d = (maxDamage - damageValue) * 100.0;
            double maxDamage2 = ((ItemStack)obj).getMaxDamage();
            return (int)Math.floor(d / maxDamage2);
        } else {
            return 100;
        }
        }

    private static int level(ItemStack stack, ResourceKey resourceKey) {
        return levelImpl(stack, resourceKey);
    }

    public int computeIndex90() {
        return runStep236(this);
    }

    public int computeIndex88() {
        return runStep305(this);
    }

    public boolean isValid6() {
        return runStep386(this);
    }

    public void update80(Minecraft var1_arg, int i, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (i2 == 1 && ((AhHelperModule)obj).isEnabled() && KeybindNames.isValidBind(i)) {
            int keyCode = ((AhHelperModule)obj).searchBindSetting.getKeyCode();
            if (i == keyCode) {
                if (((Minecraft)obj2).player != null
                    && ((Minecraft)obj2).level != null
                    && ((Minecraft)obj2).gui.screen() == null
                    && ((Minecraft)obj2).gui.overlay() == null) {
                    ItemStack mainHandItem = ((Minecraft)obj2).player.getMainHandItem();
                    if (mainHandItem.isEmpty()) {
                        NotificationsHudWidget.push("AhHelper: нет предмета в руке", "cart");
                        return;
                    }

                    Object searchNameResult = searchNameImpl(mainHandItem.getHoverName().getString());
                    AuctionHelperOverlay.search(mainHandItem, (String)searchNameResult);
                    ((Minecraft)obj2).player.connection.sendCommand("ah search");
                    return;
                }

                return;
            }
        }
        }

    public static String searchName(String str) {
        return (String)searchNameImpl(str);
    }

    public static AhHelperModule active() {
        return (AhHelperModule)activeImpl();
    }

    public static Setting access$000(AhHelperModule var0_arg, Setting var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return (Setting)(((AhHelperModule)obj).addSetting((Setting)obj2));
        }

    public static Setting access$100(AhHelperModule var0_arg, Setting var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return (Setting)(((AhHelperModule)obj).addSetting((Setting)obj2));
        }

    public static Setting access$200(AhHelperModule var0_arg, Setting var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return (Setting)(((AhHelperModule)obj).addSetting((Setting)obj2));
        }

    public static int readValue1107(ItemStack stack, ResourceKey resourceKey) {
        return level(stack, resourceKey);
    }

    public static Object activeImpl() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AhHelperModule> clazz = AhHelperModule.class;
        AhHelperModule ahHelperModule = (AhHelperModule)instance.getByClass(clazz);
        return ahHelperModule != null && ahHelperModule.isEnabled() ? ahHelperModule : null;
    }

    public static void armorImpl(Object instance, Object obj, Object obj2, Object obj3) {
        List obj4 = ((AhHelperModule)instance).entries79;
        AhHelperModule$Filter filter = new AhHelperModule$Filter((AhHelperModule)instance, (String)obj, (String)obj2, (Item)obj3);
        String str = (obj + "_protection");
        String str2 = (obj2 + ": защита от");
        ResourceKey protection = Enchantments.PROTECTION;
        Object enchantResult = AhHelperModule$Filter.enchantImpl(filter, str, str2, protection, 5);
        String str3 = (obj + "_unbreaking");
        String str4 = (obj2 + ": прочность (чар) от");
        ResourceKey unbreaking = Enchantments.UNBREAKING;
        Object enchantResult2 = AhHelperModule$Filter.enchantImpl(enchantResult, str3, str4, unbreaking, 5);
        obj4.add(enchantResult2);
    }

    public static int levelImpl(Object obj, Object obj2) {
        Object obj3 = obj2;

        for (Object obj4 : ((ItemStack)obj).getEnchantments().entrySet()) {
            Entry obj5 = (Entry)obj4;
            Object key = obj5.getKey();
            boolean flag = ((Holder)key).is((ResourceKey)obj3);
            if (flag) {
                return obj5.getIntValue();
            }
        }

        return 0;
    }

    public static Object searchNameImpl(Object obj) {
        return ((String)obj).replaceAll("§.", "").replaceAll("[^\\p{L}\\p{Nd}]+", " ").strip();
    }

    public static int runStep270(Object obj) {
        Object durablecolorValue = ((AhHelperModule)obj).durablecolorSetting.getValue();
        return (Integer)durablecolorValue;
    }

    public static boolean runStep386(Object obj) {
        Object highlightValue = ((AhHelperModule)obj).highlightSetting.getValue();
        return (Boolean)highlightValue;
    }

    public static int runStep305(Object obj) {
        Object lotcolorValue = ((AhHelperModule)obj).lotcolorSetting.getValue();
        return (Integer)lotcolorValue;
    }

    public static int runStep310(Object obj) {
        Object matchcolorValue = ((AhHelperModule)obj).matchcolorSetting.getValue();
        return (Integer)matchcolorValue;
    }

    public static int runStep236(Object obj) {
        Object colorValue = ((AhHelperModule)obj).colorSetting.getValue();
        return (Integer)colorValue;
    }

    public static boolean runStep328(Object obj, Object obj2) {
        Object obj3 = obj2;

        for (Object obj4 : ((AhHelperModule)obj).entries79) {
            boolean obj5 = AhHelperModule$Filter.matchesImpl((AhHelperModule$Filter)obj4, obj3);
            if (obj5) {
                return true;
            }
        }

        return false;
    }
}

final class AhHelperModule$Filter {
    public final AhHelperModule this$0;
    public final Item item15;
    public final BooleanSetting booleanSetting1;
    public final SliderSetting sliderSetting3;
    public final List entries77;
    public final List entries78;

    public AhHelperModule$Filter(AhHelperModule ahHelperModule, String str, String str2, Item item) {
        Objects.requireNonNull(ahHelperModule);
        this.this$0 = ahHelperModule;
        super();
        this.entries77 = new ArrayList();
        this.entries78 = new ArrayList();
        this.item15 = item;
        String str3 = ("Подсвечивать " + str2);
        BooleanSetting booleanSetting = new BooleanSetting(str, str3, false);
        this.booleanSetting1 = (BooleanSetting)AhHelperModule.access$000(ahHelperModule, booleanSetting);
        String str4 = (str + "_durability");
        String str5 = (str2 + ": прочность предмета от");
        SliderSetting sliderSetting = new SliderSetting(str4, str5, 0, 100, 1, 0, "%");
        this.sliderSetting3 = (SliderSetting)AhHelperModule.access$100(ahHelperModule, sliderSetting);
        SliderSetting sliderSetting2 = this.sliderSetting3;
        BooleanSetting booleanSetting2 = this.booleanSetting1;
        Objects.requireNonNull(booleanSetting2);
        BooleanSupplier booleanSupplier = resolveBooleanSupplier72(booleanSetting2);
        sliderSetting2.setVisibility(booleanSupplier);
    }

    public AhHelperModule$Filter enchant(String str, String str2, ResourceKey resourceKey, int i) {
        return (AhHelperModule$Filter)enchantImpl(this, str, str2, resourceKey, i);
    }

    public boolean matches(ItemStack stack) {
        return matchesImpl(this, stack);
    }

    private static BooleanSupplier resolveBooleanSupplier72(BooleanSetting booleanSetting) {
        return makeReturn320(booleanSetting);
    }

    private static BooleanSupplier resolveBooleanSupplier25(BooleanSetting booleanSetting) {
        return makeReturn321(booleanSetting);
    }

    public static Object enchantImpl(Object instance, Object obj, Object obj2, Object obj3, int i) {
        AhHelperModule obj4 = ((AhHelperModule$Filter)instance).this$0;
        SliderSetting sliderSetting = new SliderSetting((String)obj, (String)obj2, 0, i, 1, 0);
        SliderSetting sliderSetting2 = (SliderSetting)AhHelperModule.access$200(obj4, sliderSetting);
        BooleanSetting booleanSetting = ((AhHelperModule$Filter)instance).booleanSetting1;
        Objects.requireNonNull(booleanSetting);
        BooleanSupplier booleanSupplier = resolveBooleanSupplier25(booleanSetting);
        sliderSetting2.setVisibility(booleanSupplier);
        ((AhHelperModule$Filter)instance).entries77.add(obj3);
        ((AhHelperModule$Filter)instance).entries78.add(sliderSetting2);
        return instance;
    }

    public static boolean matchesImpl(Object instance, Object obj) {
        Object obj2 = instance;
        Object obj3 = obj;
        Object obj4 = ((AhHelperModule$Filter)instance).booleanSetting1.getValue();
        if ((Boolean)obj4) {
            Item obj5 = ((AhHelperModule$Filter)instance).item15;
            if (((ItemStack)obj).is(obj5)) {
                int obj6 = AhHelperModule.durability_percent((ItemStack)obj);
                Object obj7 = ((AhHelperModule$Filter)instance).sliderSetting3.getValue();
                int i = (Integer)obj7;
                if (obj6 < i) {
                    return false;
                }

                int obj8 = 0;

                while (true) {
                    int obj9 = ((AhHelperModule$Filter)obj2).entries77.size();
                    if (obj8 >= obj9) {
                        return true;
                    }

                    Object obj10 = ((AhHelperModule$Filter)obj2).entries78.get(obj8);
                    Object obj11 = ((SliderSetting)obj10).getValue();
                    int i2 = (Integer)obj11;
                    if (i2 > 0) {
                        Object obj12 = ((AhHelperModule$Filter)obj2).entries77.get(obj8);
                        ResourceKey resourceKey = (ResourceKey)obj12;
                        if (AhHelperModule.readValue1107((ItemStack)obj3, resourceKey) < i2) {
                            return false;
                        }
                    }

                    obj8++;
                }
            }
        }

        return false;
    }

    public static BooleanSupplier makeReturn320(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static BooleanSupplier makeReturn321(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

}
