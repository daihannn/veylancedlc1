package ru.veylance.client.module.misc;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.util.ClientChatMessages;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.MultiSelectSetting;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class UseTrackerModule extends ClientModule {
    public static final int count792 = 10;
    public static final int count793 = 3;
    public static final int count794 = 8;
    private static final int count795 = 3;
    private static final double coord190 = 64.0;
    private static final int count796 = 8;
    private final BooleanSetting enchantedApplesSetting;
    private final BooleanSetting goldenApplesSetting;
    private final BooleanSetting drunkPotionsSetting;
    private final BooleanSetting thrownPotionsSetting;
    private final BooleanSetting enderPearlsSetting;
    private final BooleanSetting chorusFruitSetting;
    private final BooleanSetting totemPopsSetting;
    private final BooleanSetting clearDustSetting;
    private final BooleanSetting disorientationSetting;
    private final BooleanSetting windChargesSetting;
    private final BooleanSetting fireworksSetting;
    private final BooleanSetting otherFoodSetting;
    private final MultiSelectSetting itemsSetting;
    private final BooleanSetting friendsSetting;
    private final Map table79;
    private final Set tracked26;
    private final List entries92;
    private final List entries93;
    private final List entries94;
    private boolean enabled254;
    private Object state328;
    private Object state329;
    private long stamp218;

    public UseTrackerModule() {
        super("usetracker", "UseTracker", ModuleCategory.MISC, "hud-chat", 0.0F, false);
        this.enchantedApplesSetting = new BooleanSetting("enchantedapple", "Enchanted apples", true);
        this.goldenApplesSetting = new BooleanSetting("goldenapple", "Golden apples", true);
        this.drunkPotionsSetting = new BooleanSetting("potion", "Drunk potions", true);
        this.thrownPotionsSetting = new BooleanSetting("thrownpotion", "Thrown potions", true);
        this.enderPearlsSetting = new BooleanSetting("pearl", "Ender pearls", true);
        this.chorusFruitSetting = new BooleanSetting("chorus", "Chorus fruit", true);
        this.totemPopsSetting = new BooleanSetting("totem", "Totem pops", true);
        this.clearDustSetting = new BooleanSetting("dust", "Clear dust", true);
        this.disorientationSetting = new BooleanSetting("disorientation", "Disorientation", true);
        this.windChargesSetting = new BooleanSetting("windcharge", "Wind charges", false);
        this.fireworksSetting = new BooleanSetting("firework", "Fireworks", false);
        this.otherFoodSetting = new BooleanSetting("food", "Other food", false);
        BooleanSetting[] booleanSettingArr = new BooleanSetting[12];
        BooleanSetting enchantedApplesSetting = this.enchantedApplesSetting;
        booleanSettingArr[0] = enchantedApplesSetting;
        BooleanSetting goldenApplesSetting = this.goldenApplesSetting;
        booleanSettingArr[1] = goldenApplesSetting;
        BooleanSetting drunkPotionsSetting = this.drunkPotionsSetting;
        booleanSettingArr[2] = drunkPotionsSetting;
        BooleanSetting thrownPotionsSetting = this.thrownPotionsSetting;
        booleanSettingArr[3] = thrownPotionsSetting;
        BooleanSetting enderPearlsSetting = this.enderPearlsSetting;
        booleanSettingArr[4] = enderPearlsSetting;
        BooleanSetting chorusFruitSetting = this.chorusFruitSetting;
        booleanSettingArr[5] = chorusFruitSetting;
        BooleanSetting totemPopsSetting = this.totemPopsSetting;
        booleanSettingArr[6] = totemPopsSetting;
        BooleanSetting clearDustSetting = this.clearDustSetting;
        booleanSettingArr[7] = clearDustSetting;
        BooleanSetting disorientationSetting = this.disorientationSetting;
        booleanSettingArr[8] = disorientationSetting;
        BooleanSetting windChargesSetting = this.windChargesSetting;
        booleanSettingArr[9] = windChargesSetting;
        BooleanSetting fireworksSetting = this.fireworksSetting;
        booleanSettingArr[10] = fireworksSetting;
        BooleanSetting otherFoodSetting = this.otherFoodSetting;
        booleanSettingArr[11] = otherFoodSetting;
        List list = List.of(booleanSettingArr);
        this.itemsSetting = (MultiSelectSetting)this.addSetting(new MultiSelectSetting("items", "Items", list));
        this.friendsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("friends", "Friends", false));
        this.table79 = new HashMap();
        this.tracked26 = new HashSet();
        this.entries92 = new ArrayList();
        this.entries93 = new ArrayList(2);
        this.entries94 = new ArrayList(2);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public void process204(Entity var1_arg, byte b) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (b == 35 && ((UseTrackerModule)obj).isEnabled()) {
            boolean obj3 = obj2 instanceof Player;
            if (obj3) {
                Player obj4 = (Player)obj2;
                LocalPlayer player = Minecraft.getInstance().player;
                if (obj4 != player) {
                    UseTrackerModule.Kind totem = UseTrackerModule.Kind.TOTEM;
                    Object obj5 = resolveObject395(obj, obj4);
                    execStep560(obj, obj4, totem, obj5, "потерял");
                    return;
                }
            }
        }
        }

    public static UseTrackerModule.Kind consumedKind(ItemStack stack) {
        return (UseTrackerModule.Kind)consumedKindImpl(stack);
    }

    public static UseTrackerModule.Kind instantKind(ItemStack stack) {
        return (UseTrackerModule.Kind)instantKindImpl(stack);
    }

    public static UseTrackerModule.Change change(ItemStack var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        if (((ItemStack)obj).isEmpty()) {
            boolean empty = ((ItemStack)obj2).isEmpty();
            UseTrackerModule.Change change2;
            if (empty) {
                change2 = UseTrackerModule.Change.NONE;
            } else {
                change2 = UseTrackerModule.Change.OTHER;
            }

            return (UseTrackerModule.Change)(change2);
        } else {
            Item item = ((ItemStack)obj2).getItem();
            Item item2 = ((ItemStack)obj).getItem();
            if (item == item2) {
                int count = ((ItemStack)obj2).getCount();
                int count2 = ((ItemStack)obj).getCount();
                if (count == count2) {
                    return (UseTrackerModule.Change)(UseTrackerModule.Change.NONE);
                }

                int count3 = ((ItemStack)obj2).getCount();
                int i = ((ItemStack)obj).getCount() - 1;
                UseTrackerModule.Change change3;
                if (count3 == i) {
                    change3 = UseTrackerModule.Change.DECREMENT;
                } else {
                    change3 = UseTrackerModule.Change.OTHER;
                }

                return (UseTrackerModule.Change)(change3);
            } else {
                if (((ItemStack)obj).getCount() != 1) {
                    return (UseTrackerModule.Change)(UseTrackerModule.Change.OTHER);
                }

                if (((ItemStack)obj2).isEmpty()) {
                    return (UseTrackerModule.Change)(UseTrackerModule.Change.EMPTIED);
                }

                DataComponentType useRemainder = DataComponents.USE_REMAINDER;
                Object obj3 = ((ItemStack)obj).get(useRemainder);
                UseRemainder useRemainder2 = (UseRemainder)obj3;
                if (useRemainder2 != null) {
                    Object itemValue = useRemainder2.convertInto().item().value();
                    Item item3 = ((ItemStack)obj2).getItem();
                    if (itemValue == item3) {
                        return (UseTrackerModule.Change)(UseTrackerModule.Change.REMAINDER);
                    }
                }

                return (UseTrackerModule.Change)(UseTrackerModule.Change.OTHER);
            }
        }
        }

    public static boolean confirmsUse(long l, int i, boolean flag) {
        boolean obj = flag;
        if (i <= 0) {
            return false;
        }

        byte obj2;
        if (obj) {
            obj2 = 10;
        } else {
            obj2 = 3;
        }

        long obj3 = i - obj2;
        return Long.compare(l, obj3) >= 0;
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    private static boolean lmb_droppedNear_0(Item var0_arg, ItemEntity var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((ItemEntity)obj2).tickCount <= 10 && ((ItemEntity)obj2).getItem().is((Item)obj);
        }

    private static int lmb_tick_1(Player var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((ItemStack)obj2).getUseDuration((LivingEntity)obj);
        }

    private static UseTrackerModule.Tracked lmb_tick_0(UUID var0_arg) {
        Object obj = var0_arg;
        return (UseTrackerModule.Tracked)(new UseTrackerModule.Tracked());
        }

    private static Function<UUID, UseTrackerModule.Tracked> resolveFunction86() {
        return ((Function)((_p0) -> UseTrackerModule.readValue477((UUID)_p0)));
    }

    private static ToIntFunction resolveToIntFunction16(Player player) {
        return makeReturn225(player);
    }

    private static Predicate<ItemEntity> resolvePredicate99(Item item) {
        return makeReturn226(item);
    }

    public static Object consumedKindImpl(Object obj) {
        if (((ItemStack)obj).isEmpty()) {
            return null;
        }

        Item enchantedGoldenApple = Items.ENCHANTED_GOLDEN_APPLE;
        if (((ItemStack)obj).is(enchantedGoldenApple)) {
            return UseTrackerModule.Kind.ENCHANTED_APPLE;
        }

        Item goldenApple = Items.GOLDEN_APPLE;
        if (((ItemStack)obj).is(goldenApple)) {
            return UseTrackerModule.Kind.GOLDEN_APPLE;
        }

        Item chorusFruit = Items.CHORUS_FRUIT;
        if (((ItemStack)obj).is(chorusFruit)) {
            return UseTrackerModule.Kind.CHORUS;
        }

        DataComponentType consumable = DataComponents.CONSUMABLE;
        if (!((ItemStack)obj).has(consumable)) {
            return null;
        }

        DataComponentType potionContents = DataComponents.POTION_CONTENTS;
        if (((ItemStack)obj).has(potionContents)) {
            ItemUseAnimation useAnimation = ((ItemStack)obj).getUseAnimation();
            ItemUseAnimation drink = ItemUseAnimation.DRINK;
            if (useAnimation == drink) {
                return UseTrackerModule.Kind.POTION;
            }
        }

        return UseTrackerModule.Kind.FOOD;
    }

    public static Object instantKindImpl(Object obj) {
        Item sugar = Items.SUGAR;
        if (((ItemStack)obj).is(sugar)) {
            return UseTrackerModule.Kind.DUST;
        }

        Item enderEye = Items.ENDER_EYE;
        return ((ItemStack)obj).is(enderEye) ? UseTrackerModule.Kind.DISORIENTATION : null;
    }

    public static void onDisableImpl(Object instance) {
        execStep867(instance);
    }

    public static void tickImpl(Object instance, Object obj) {
        Object obj2 = instance;
        LocalPlayer player = ((Minecraft)obj).player;
        if (((Minecraft)obj).level != null && player != null) {
            label45: {
                Object obj3 = ((UseTrackerModule)instance).state329;
                ClientPacketListener connection = ((Minecraft)obj).getConnection();
                if (obj3 == connection) {
                    Object obj4 = ((UseTrackerModule)instance).state328;
                    ClientLevel level = ((Minecraft)obj).level;
                    if (obj4 == level) {
                        break label45;
                    }
                }

                execStep867(instance);
                ClientPacketListener connection2 = ((Minecraft)obj).getConnection();
                ((UseTrackerModule)instance).state329 = connection2;
                ClientLevel level2 = ((Minecraft)obj).level;
                ((UseTrackerModule)instance).state328 = level2;
            }

            long obj5 = ((UseTrackerModule)instance).stamp218 + 1L;
            ((UseTrackerModule)instance).stamp218 = obj5;
            execStep890(instance, obj, player);
            HashSet set = new HashSet();

            for (Object obj6 : ((Minecraft)obj).level.players()) {
                Player obj7 = (Player)obj6;
                if (obj7 != player) {
                    UUID uuid = obj7.getUUID();
                    set.add(uuid);
                    Map map = ((UseTrackerModule)obj2).table79;
                    UUID uuid2 = obj7.getUUID();
                    Function func = resolveFunction86();
                    Object obj8 = map.computeIfAbsent(uuid2, func);
                    UseTrackerModule.Tracked tracked = (UseTrackerModule.Tracked)obj8;
                    ((UseTrackerModule)obj2).entries93.clear();
                    ((UseTrackerModule)obj2).entries94.clear();
                    long l = ((UseTrackerModule)obj2).stamp218;
                    boolean usingItem = obj7.isUsingItem();
                    InteractionHand usedItemHand = obj7.getUsedItemHand();
                    ItemStack mainHandItem = obj7.getMainHandItem();
                    ItemStack offhandItem = obj7.getOffhandItem();
                    ToIntFunction toIntFunction = resolveToIntFunction16(obj7);
                    List list = ((UseTrackerModule)obj2).entries93;
                    List list2 = ((UseTrackerModule)obj2).entries94;
                    UseTrackerModule.Tracked.stepImpl(tracked, l, usingItem, usedItemHand, mainHandItem, offhandItem, toIntFunction, list, list2);

                    for (Object obj9 : ((UseTrackerModule)obj2).entries93) {
                        ItemStack obj10 = (ItemStack)obj9;
                        Object consumedKindResult = consumedKindImpl(obj10);
                        Object obj11 = resolveObject184(obj10);
                        execStep560(obj2, obj7, consumedKindResult, obj10, obj11);
                    }

                    for (Object obj12 : ((UseTrackerModule)obj2).entries94) {
                        ItemStack obj13 = (ItemStack)obj12;
                        List list3 = ((UseTrackerModule)obj2).entries92;
                        UUID uuid3 = obj7.getUUID();
                        Object instantKindResult = instantKindImpl(obj13);
                        long l2 = ((UseTrackerModule)obj2).stamp218;
                        UseTrackerModule.Instant instant = new UseTrackerModule.Instant(uuid3, (UseTrackerModule.Kind)instantKindResult, obj13, l2);
                        list3.add(instant);
                    }
                }
            }

            ((UseTrackerModule)obj2).table79.keySet().retainAll(set);
            UseTrackerModule.Instant.execStep639(obj2, obj);
        } else {
            execStep867(instance);
        }
    }

    public static Object resolveObject184(Object obj) {
        ItemUseAnimation useAnimation = ((ItemStack)obj).getUseAnimation();
        ItemUseAnimation drink = ItemUseAnimation.DRINK;
        if (useAnimation == drink) {
            return "выпил";
        }

        ItemUseAnimation eat = ItemUseAnimation.EAT;
        return useAnimation == eat ? "съел" : "использовал";
    }

    public static Object resolveObject395(Object obj, Object obj2) {
        Map obj3 = ((UseTrackerModule)obj).table79;
        UUID uuid = ((Player)obj2).getUUID();
        Object obj4 = obj3.get(uuid);
        UseTrackerModule.Tracked tracked = (UseTrackerModule.Tracked)obj4;
        ArrayList list = new ArrayList(4);
        if (tracked != null) {
            Object obj5 = tracked.itemStackArray3[1];
            list.add(obj5);
            Object obj6 = tracked.itemStackArray3[0];
            list.add(obj6);
        }

        ItemStack offhandItem = ((Player)obj2).getOffhandItem();
        list.add(offhandItem);
        ItemStack mainHandItem = ((Player)obj2).getMainHandItem();
        list.add(mainHandItem);

        for (Object obj7 : list) {
            ItemStack obj8 = (ItemStack)obj7;
            if (!obj8.isEmpty()) {
                DataComponentType deathProtection = DataComponents.DEATH_PROTECTION;
                if (obj8.has(deathProtection)) {
                    return obj8.copy();
                }
            }
        }

        Item totemOfUndying = Items.TOTEM_OF_UNDYING;
        return new ItemStack(totemOfUndying);
    }

    public static void execStep560(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (obj3 != null && player != null && minecraft.level != null && obj2 != player && evalCheck308(obj, obj3)) {
            double obj6 = ((Player)obj2).distanceTo(player);
            String str = ((Player)obj2).getGameProfile().name();
            Object friendsValue = ((UseTrackerModule)obj).friendsSetting.getValue();
            if ((Boolean)friendsValue || !FriendsManager.INSTANCE.contains(str)) {
                int obj7 = ClientChatMessages.lightenRgb(ClientChatMessages.primaryRgb());
                MutableComponent component = ClientChatMessages.message("", false);
                MutableComponent component2 = Component.literal(str);
                Style style = Style.EMPTY.withColor(16777215);
                MutableComponent component3 = component2.setStyle(style);
                MutableComponent component4 = component.append(component3);
                MutableComponent component5 = Component.literal((" " + obj5 + " "));
                Style style2 = Style.EMPTY.withColor(obj7);
                MutableComponent component6 = component5.setStyle(style2);
                MutableComponent component7 = component4.append(component6);
                Component displayName = ((ItemStack)obj4).getDisplayName();
                MutableComponent component8 = component7.append(displayName);
                float f = minecraft.level.tickRateManager().tickrate();
                Object obj8 = resolveObject75(obj4, f);
                if (obj8 != null) {
                    MutableComponent obj9 = Component.literal(" ");
                    component8.append(obj9).append((Component)obj8);
                }

                Locale root = Locale.ROOT;
                Object[] args = new Object[1];
                Long l = Math.round(obj6);
                args[0] = l;
                MutableComponent component9 = Component.literal(String.format(root, " · %d м", args));
                Style style3 = Style.EMPTY.withColor(obj7);
                MutableComponent component10 = component9.setStyle(style3);
                component8.append(component10);
                ClientChatMessages.send(component8);
            }
        }
    }

    public static List readValue193(UseTrackerModule useTrackerModule) {
        return useTrackerModule.entries92;
    }

    public static long readValue198(UseTrackerModule useTrackerModule) {
        return useTrackerModule.stamp218;
    }

    public static void execStep867(Object obj) {
        ((UseTrackerModule)obj).table79.clear();
        ((UseTrackerModule)obj).tracked26.clear();
        ((UseTrackerModule)obj).entries92.clear();
        ((UseTrackerModule)obj).enabled254 = false;
        ((UseTrackerModule)obj).state328 = null;
        ((UseTrackerModule)obj).state329 = null;
    }

    public static void execStep890(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj3;
        HashSet set = new HashSet();

        for (Object obj6 : ((Minecraft)obj2).level.entitiesForRendering()) {
            Entity obj7 = (Entity)obj6;
            Object obj8 = UseTrackerModule.Kind.resolveObject178(obj7);
            if (obj8 != null) {
                Integer id = obj7.getId();
                set.add(id);
                Set set2 = ((UseTrackerModule)obj4).tracked26;
                Integer id2 = obj7.getId();
                if (set2.add(id2) && ((UseTrackerModule)obj4).enabled254) {
                    Entity owner = ((Projectile)obj7).getOwner();
                    boolean flag = owner instanceof Player;
                    if (flag) {
                        Player obj9 = (Player)owner;
                        if (obj9 != obj5) {
                            Vec3 eyePosition = obj9.getEyePosition();
                            double d = obj7.distanceToSqr(eyePosition);
                            int i = d != 64.0 ? (!Double.isNaN(d) && !Double.isNaN(64.0) ? Double.compare(d, 64.0) : -1) : 0;
                            if (i <= 0) {
                                Object obj10 = resolveObject607(obj7, obj8);
                                UseTrackerModule.Kind firework = UseTrackerModule.Kind.FIREWORK;
                                String str;
                                if (obj8 == firework) {
                                    str = "запустил";
                                } else {
                                    str = "кинул";
                                }

                                execStep560(obj4, obj9, obj8, obj10, str);
                            }
                        }
                    }
                }
            }
        }

        ((UseTrackerModule)obj4).tracked26.retainAll(set);
        ((UseTrackerModule)obj4).enabled254 = true;
    }

    public static Object resolveObject75(Object obj, float f) {
        float obj2 = f;
        DataComponentType potionContents = DataComponents.POTION_CONTENTS;
        Object obj3 = ((ItemStack)obj).get(potionContents);
        PotionContents potionContents2 = (PotionContents)obj3;
        if (potionContents2 == null) {
            return null;
        }

        DataComponentType potionDurationScale = DataComponents.POTION_DURATION_SCALE;
        Float f2 = 1.0F;
        Object orDefault = ((ItemStack)obj).getOrDefault(potionDurationScale, f2);
        float f3 = (Float)orDefault;
        MutableComponent component = Component.empty();
        int i = 0;

        for (Object obj4 : potionContents2.getAllEffects()) {
            MobEffectInstance obj5 = (MobEffectInstance)obj4;
            if (i == 8) {
                break;
            }

            Holder effect = obj5.getEffect();
            int amplifier = obj5.getAmplifier();
            MutableComponent potionDescription = PotionContents.getPotionDescription(effect, amplifier);
            if (!obj5.endsWithin(20)) {
                Object[] obj6 = new Object[]{potionDescription, null};
                Component component2 = MobEffectUtil.formatDuration(obj5, f3, obj2);
                obj6[1] = component2;
                potionDescription = Component.translatable("potion.withDuration", obj6);
            }

            String obj7;
            if (i == 0) {
                obj7 = "(";
            } else {
                obj7 = ", ";
            }

            MutableComponent obj8 = Component.literal(obj7);
            ChatFormatting gray = ChatFormatting.GRAY;
            MutableComponent component3 = obj8.withStyle(gray);
            MutableComponent component4 = component.append(component3);
            Object getEffectValue = obj5.getEffect().value();
            ChatFormatting tooltipFormatting = ((MobEffect)getEffectValue).getCategory().getTooltipFormatting();
            MutableComponent component5 = potionDescription.withStyle(tooltipFormatting);
            component4.append(component5);
            i++;
        }

        MutableComponent obj9;
        if (i == 0) {
            obj9 = null;
        } else {
            MutableComponent obj10 = Component.literal(")");
            ChatFormatting gray2 = ChatFormatting.GRAY;
            MutableComponent component6 = obj10.withStyle(gray2);
            obj9 = component.append(component6);
        }

        return obj9;
    }

    public static boolean evalCheck92(Object obj, Object obj2, Object obj3) {
        ClientLevel level = ((Minecraft)obj).level;
        Class<ItemEntity> clazz = ItemEntity.class;
        AABB box = ((Player)obj2).getBoundingBox().inflate(4.0);
        Predicate pred = resolvePredicate99((Item)obj3);
        List entitiesOfClass = level.getEntitiesOfClass(clazz, box, pred);
        boolean empty = entitiesOfClass.isEmpty();
        return !empty;
    }

    public static boolean evalCheck308(Object obj, Object obj2) {
        int obj3 = ((UseTrackerModule.Kind)obj2).ordinal();
        boolean flag;
        switch (obj3) {
            case 0:
                Object enchantedApplesValue = ((UseTrackerModule)obj).enchantedApplesSetting.getValue();
                flag = (Boolean)enchantedApplesValue;
                break;
            case 1:
                Object goldenApplesValue = ((UseTrackerModule)obj).goldenApplesSetting.getValue();
                flag = (Boolean)goldenApplesValue;
                break;
            case 2:
                Object drunkPotionsValue = ((UseTrackerModule)obj).drunkPotionsSetting.getValue();
                flag = (Boolean)drunkPotionsValue;
                break;
            case 3:
                Object thrownPotionsValue = ((UseTrackerModule)obj).thrownPotionsSetting.getValue();
                flag = (Boolean)thrownPotionsValue;
                break;
            case 4:
                Object enderPearlsValue = ((UseTrackerModule)obj).enderPearlsSetting.getValue();
                flag = (Boolean)enderPearlsValue;
                break;
            case 5:
                Object chorusFruitValue = ((UseTrackerModule)obj).chorusFruitSetting.getValue();
                flag = (Boolean)chorusFruitValue;
                break;
            case 6:
                Object totemPopsValue = ((UseTrackerModule)obj).totemPopsSetting.getValue();
                flag = (Boolean)totemPopsValue;
                break;
            case 7:
                Object clearDustValue = ((UseTrackerModule)obj).clearDustSetting.getValue();
                flag = (Boolean)clearDustValue;
                break;
            case 8:
                Object disorientationValue = ((UseTrackerModule)obj).disorientationSetting.getValue();
                flag = (Boolean)disorientationValue;
                break;
            case 9:
                Object windChargesValue = ((UseTrackerModule)obj).windChargesSetting.getValue();
                flag = (Boolean)windChargesValue;
                break;
            case 10:
                Object fireworksValue = ((UseTrackerModule)obj).fireworksSetting.getValue();
                flag = (Boolean)fireworksValue;
                break;
            case 11:
                Object otherFoodValue = ((UseTrackerModule)obj).otherFoodSetting.getValue();
                flag = (Boolean)otherFoodValue;
                break;
            default:
                throw Exceptions.rethrow(new MatchException((String)null, (Throwable)null));
        }

        return flag;


    }

    public static Object resolveObject607(Object obj, Object obj2) {
        boolean obj3 = obj instanceof ThrowableItemProjectile;
        ItemStack stack;
        if (obj3) {
            stack = ((ThrowableItemProjectile)obj).getItem();
        } else {
            boolean obj4 = obj instanceof FireworkRocketEntity;
            if (obj4) {
                stack = ((FireworkRocketEntity)obj).getItem();
            } else {
                stack = ItemStack.EMPTY;
            }
        }

        if (!stack.isEmpty()) {
            return stack.copy();
        }

        int obj5 = ((UseTrackerModule.Kind)obj2).ordinal();

        return new ItemStack(switch (obj5) {
            case 3 -> Items.SPLASH_POTION;
            case 4 -> Items.ENDER_PEARL;
            case 10 -> Items.FIREWORK_ROCKET;
            default -> Items.WIND_CHARGE;
        });
    }

    public static ToIntFunction makeReturn225(Player player) {
        return (_p0) -> UseTrackerModule.readValue478(player, (ItemStack)_p0);
    }

    public static Predicate<ItemEntity> makeReturn226(Item item) {
        return (_p0) -> UseTrackerModule.readValue479(item, (ItemEntity)_p0);
    }

    public static UseTrackerModule.Tracked readValue477(UUID uuid) {
        return lmb_tick_0(uuid);
    }

    public static int readValue478(Player player, ItemStack stack) {
        return lmb_tick_1(player, stack);
    }

    public static boolean readValue479(Item item, ItemEntity itemEntity) {
        return lmb_droppedNear_0(item, itemEntity);
    }

    public enum Change {
        NONE,
        DECREMENT,
        EMPTIED,
        REMAINDER,
        OTHER;

        public static Object resolveObject410(Object obj) {
            Enum obj2 = Enum.valueOf(UseTrackerModule.Change.class, (String)obj);
            return (UseTrackerModule.Change)obj2;
        }

        public static Object resolveObject80() {
            return (UseTrackerModule.Change[])values().clone();
        }

        public static boolean evalCheck371(Object obj) {
            UseTrackerModule.Change decrement = DECREMENT;
            if (obj == decrement) {
                return true;
            }

            UseTrackerModule.Change emptied = EMPTIED;
            if (obj == emptied) {
                return true;
            }

            UseTrackerModule.Change remainder = REMAINDER;
            return obj == remainder;
        }

        public static Object resolveObject667() {
            UseTrackerModule.Change[] obj = new UseTrackerModule.Change[5];
            UseTrackerModule.Change none = NONE;
            obj[0] = none;
            UseTrackerModule.Change decrement = DECREMENT;
            obj[1] = decrement;
            UseTrackerModule.Change emptied = EMPTIED;
            obj[2] = emptied;
            UseTrackerModule.Change remainder = REMAINDER;
            obj[3] = remainder;
            UseTrackerModule.Change other = OTHER;
            obj[4] = other;
            return obj;
        }
    }

    public record Instant(UUID player, UseTrackerModule.Kind kind, ItemStack stack, long tick) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText14((UseTrackerModule.Instant)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum292((UseTrackerModule.Instant)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public UUID player() {
            return (UUID)playerImpl(this);
        }

        public UseTrackerModule.Kind kind() {
            return (UseTrackerModule.Kind)kindImpl(this);
        }

        public ItemStack stack() {
            return (ItemStack)stackImpl(this);
        }

        public long tick() {
            return tickImpl(this);
        }

        private static String buildText14(UseTrackerModule.Instant instant) {
            return RecordSupport.toString(instant, UseTrackerModule.Instant.class, "player;kind;stack;tick", "1:player\n1:kind\n1:stack\n1:tick");
        }

        private static int calcNum292(UseTrackerModule.Instant instant) {
            return RecordSupport.hashCode(instant, UseTrackerModule.Instant.class, "player;kind;stack;tick", "1:player\n1:kind\n1:stack\n1:tick");
        }

        private static boolean evalCheck482(UseTrackerModule.Instant instant, Object obj) {
            return RecordSupport.equals(instant, obj, UseTrackerModule.Instant.class, "player;kind;stack;tick", "1:player\n1:kind\n1:stack\n1:tick");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck482((UseTrackerModule.Instant)instance, obj);
        }

        public static Object kindImpl(Object instance) {
            return ((UseTrackerModule.Instant)instance).kind;
        }

        public static Object playerImpl(Object instance) {
            return ((UseTrackerModule.Instant)instance).player;
        }

        public static Object stackImpl(Object instance) {
            return ((UseTrackerModule.Instant)instance).stack;
        }

        public static long tickImpl(Object instance) {
            return ((UseTrackerModule.Instant)instance).tick;
        }

        public static void execStep639(Object obj, Object obj2) {
            Object obj3 = obj;
            Object obj4 = obj2;
            Iterator it = UseTrackerModule.readValue193((UseTrackerModule)obj).iterator();

            while (it.hasNext()) {
                Object obj5 = it.next();
                UseTrackerModule.Instant instant = (UseTrackerModule.Instant)obj5;
                long l = UseTrackerModule.readValue198((UseTrackerModule)obj3);
                long tick = instant.tick;
                if (Long.compare(l - tick, 3L) >= 0) {
                    it.remove();
                    ClientLevel level = ((Minecraft)obj4).level;
                    UUID player = instant.player;
                    Player playerByUUID = level.getPlayerByUUID(player);
                    if (playerByUUID != null) {
                        Item item = instant.stack.getItem();
                        if (!UseTrackerModule.evalCheck92(obj4, playerByUUID, item)) {
                            UseTrackerModule.Kind kind = instant.kind;
                            ItemStack stack = instant.stack;
                            UseTrackerModule.execStep560(obj3, playerByUUID, kind, stack, "использовал");
                        }
                    }
                }
            }
        }
    }

    public enum Kind {
        ENCHANTED_APPLE,
        GOLDEN_APPLE,
        POTION,
        THROWN_POTION,
        PEARL,
        CHORUS,
        TOTEM,
        DUST,
        DISORIENTATION,
        WIND_CHARGE,
        FIREWORK,
        FOOD;

        public static Object resolveObject666(Object obj) {
            Enum obj2 = Enum.valueOf(UseTrackerModule.Kind.class, (String)obj);
            return (UseTrackerModule.Kind)obj2;
        }

        public static Object resolveObject576() {
            return (UseTrackerModule.Kind[])values().clone();
        }

        public static Object resolveObject572() {
            UseTrackerModule.Kind[] obj = new UseTrackerModule.Kind[12];
            UseTrackerModule.Kind enchantedApple = ENCHANTED_APPLE;
            obj[0] = enchantedApple;
            UseTrackerModule.Kind goldenApple = GOLDEN_APPLE;
            obj[1] = goldenApple;
            UseTrackerModule.Kind potion = POTION;
            obj[2] = potion;
            UseTrackerModule.Kind thrownPotion = THROWN_POTION;
            obj[3] = thrownPotion;
            UseTrackerModule.Kind pearl = PEARL;
            obj[4] = pearl;
            UseTrackerModule.Kind chorus = CHORUS;
            obj[5] = chorus;
            UseTrackerModule.Kind totem = TOTEM;
            obj[6] = totem;
            UseTrackerModule.Kind dust = DUST;
            obj[7] = dust;
            UseTrackerModule.Kind disorientation = DISORIENTATION;
            obj[8] = disorientation;
            UseTrackerModule.Kind windCharge = WIND_CHARGE;
            obj[9] = windCharge;
            UseTrackerModule.Kind firework = FIREWORK;
            obj[10] = firework;
            UseTrackerModule.Kind food = FOOD;
            obj[11] = food;
            return obj;
        }

        public static Object resolveObject178(Object obj) {
            boolean obj2 = obj instanceof ThrownEnderpearl;
            if (obj2) {
                return PEARL;
            }

            boolean obj3 = obj instanceof AbstractThrownPotion;
            if (obj3) {
                return THROWN_POTION;
            }

            boolean obj4 = obj instanceof WindCharge;
            if (obj4) {
                return WIND_CHARGE;
            }

            boolean obj5 = obj instanceof FireworkRocketEntity;
            return obj5 ? FIREWORK : null;
        }
    }

    public static final class Tracked {
        public final ItemStack[] itemStackArray3;
        private boolean enabled252;
        private boolean enabled253;
        private InteractionHand interactionHand1;
        private InteractionHand interactionHand3;
        private ItemStack itemStack7;
        private ItemStack itemStack8;
        private long stamp214;
        private long stamp215;
        private long stamp216;
        private long stamp217;

        public Tracked() {
            ItemStack[] obj = new ItemStack[2];
            ItemStack empty = ItemStack.EMPTY;
            obj[0] = empty;
            ItemStack empty2 = ItemStack.EMPTY;
            obj[1] = empty2;
            this.itemStackArray3 = obj;
            this.interactionHand1 = InteractionHand.MAIN_HAND;
            this.interactionHand3 = InteractionHand.MAIN_HAND;
            this.itemStack7 = ItemStack.EMPTY;
            this.itemStack8 = ItemStack.EMPTY;
            this.stamp217 = -4611686018427387904L;
        }

        public void step(long l, boolean flag, InteractionHand interactionHand, ItemStack stack, ItemStack stack2, ToIntFunction toIntFunction, List list, List list2) {
            stepImpl(this, l, flag, interactionHand, stack, stack2, toIntFunction, list, list2);
        }

        public static void stepImpl(Object instance, long l, boolean flag, Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6) {
            Object obj7 = instance;
            boolean flag2 = flag;
            Object obj8 = obj6;
            ItemStack[] stackArr = new ItemStack[2];
            stackArr[0] = (ItemStack)(obj2);
            stackArr[1] = (ItemStack)(obj3);
            if (!((UseTrackerModule.Tracked)instance).enabled252) {
                ((UseTrackerModule.Tracked)instance).enabled252 = true;
                if (flag2) {
                    int obj9 = ((InteractionHand)obj).ordinal();
                    if (UseTrackerModule.consumedKind(stackArr[obj9]) != null) {
                        int obj10 = ((InteractionHand)obj).ordinal();
                        Object obj11 = stackArr[obj10];
                        execStep66(instance, l, obj, obj11);
                    }
                }

                execStep389(instance, stackArr);
            } else {
                UseTrackerModule.Change[] obj12 = new UseTrackerModule.Change[2];
                Object obj13 = ((UseTrackerModule.Tracked)instance).itemStackArray3[0];
                Object obj14 = stackArr[0];
                UseTrackerModule.Change change2 = UseTrackerModule.change((ItemStack)obj13, (ItemStack)obj14);
                obj12[0] = change2;
                Object obj15 = ((UseTrackerModule.Tracked)instance).itemStackArray3[1];
                Object obj16 = stackArr[1];
                UseTrackerModule.Change change3 = UseTrackerModule.change((ItemStack)obj15, (ItemStack)obj16);
                obj12[1] = change3;
                boolean flag3 = false;
                if (!((UseTrackerModule.Tracked)instance).itemStack8.isEmpty()) {
                    int obj17 = ((UseTrackerModule.Tracked)instance).interactionHand3.ordinal();
                    if (UseTrackerModule.Change.evalCheck371(obj12[obj17])) {
                        Item item = ((UseTrackerModule.Tracked)instance).itemStackArray3[obj17].getItem();
                        Item item2 = ((UseTrackerModule.Tracked)instance).itemStack8.getItem();
                        if (item == item2) {
                            ItemStack obj18 = ((UseTrackerModule.Tracked)instance).itemStack8;
                            long l2 = ((UseTrackerModule.Tracked)instance).stamp215;
                            execStep98(instance, l, obj18, l2, true, obj4, obj5);
                            ItemStack empty = ItemStack.EMPTY;
                            ((UseTrackerModule.Tracked)instance).itemStack8 = empty;
                            flag3 = true;
                            if (((UseTrackerModule.Tracked)instance).enabled253 && ((UseTrackerModule.Tracked)instance).interactionHand1.ordinal() == obj17) {
                                ItemStack obj19 = stackArr[obj17].copy();
                                ((UseTrackerModule.Tracked)instance).itemStack7 = obj19;
                            }
                        }
                    }
                }

                if (!flag3 && ((UseTrackerModule.Tracked)instance).enabled253) {
                    int obj20 = ((UseTrackerModule.Tracked)instance).interactionHand1.ordinal();
                    if (UseTrackerModule.Change.evalCheck371(obj12[obj20])) {
                        Item item3 = ((UseTrackerModule.Tracked)instance).itemStackArray3[obj20].getItem();
                        Item item4 = ((UseTrackerModule.Tracked)instance).itemStack7.getItem();
                        if (item3 == item4) {
                            ItemStack obj21 = ((UseTrackerModule.Tracked)instance).itemStack7;
                            long l3 = ((UseTrackerModule.Tracked)instance).stamp214;
                            long l4 = l - l3;
                            execStep98(instance, l, obj21, l4, true, obj4, obj5);
                            ((UseTrackerModule.Tracked)instance).stamp214 = l;
                            ItemStack stack = stackArr[obj20].copy();
                            ((UseTrackerModule.Tracked)instance).itemStack7 = stack;
                        }
                    }
                }

                boolean obj22 = ((UseTrackerModule.Tracked)instance).enabled253;
                label81:
                if (obj22) {
                    if (flag2) {
                        InteractionHand obj23 = ((UseTrackerModule.Tracked)instance).interactionHand1;
                        if (obj == obj23) {
                            break label81;
                        }
                    }

                    long obj24 = ((UseTrackerModule.Tracked)instance).stamp214;
                    long l5 = l - obj24;
                    if (!((UseTrackerModule.Tracked)instance).itemStack7.isEmpty()) {
                        ItemStack obj25 = ((UseTrackerModule.Tracked)instance).itemStack7;
                        long l6 = ((ToIntFunction)obj4).applyAsInt(obj25) - 10;
                        if (Long.compare(l5, l6) >= 0) {
                            ItemStack obj26 = ((UseTrackerModule.Tracked)instance).itemStack7;
                            ((UseTrackerModule.Tracked)instance).itemStack8 = obj26;
                            InteractionHand interactionHand = ((UseTrackerModule.Tracked)instance).interactionHand1;
                            ((UseTrackerModule.Tracked)instance).interactionHand3 = interactionHand;
                            ((UseTrackerModule.Tracked)instance).stamp215 = l5;
                            long l7 = l + 8L;
                            ((UseTrackerModule.Tracked)instance).stamp216 = l7;
                        }
                    }

                    ((UseTrackerModule.Tracked)instance).enabled253 = false;
                }

                if (!((UseTrackerModule.Tracked)instance).enabled253 && flag2) {
                    int obj27 = ((InteractionHand)obj).ordinal();
                    if (UseTrackerModule.consumedKind(stackArr[obj27]) != null) {
                        int obj28 = ((InteractionHand)obj).ordinal();
                        Object obj29 = stackArr[obj28];
                        execStep66(instance, l, obj, obj29);
                    }
                }

                if (!((UseTrackerModule.Tracked)instance).itemStack8.isEmpty()) {
                    long obj30 = ((UseTrackerModule.Tracked)instance).stamp216;
                    if (Long.compare(l, obj30) >= 0) {
                        ItemStack obj31 = ((UseTrackerModule.Tracked)instance).itemStack8;
                        long l8 = ((UseTrackerModule.Tracked)instance).stamp215;
                        execStep98(instance, l, obj31, l8, false, obj4, obj5);
                        ItemStack empty2 = ItemStack.EMPTY;
                        ((UseTrackerModule.Tracked)instance).itemStack8 = empty2;
                    }
                }

                for (int i = 0; i < 2; i++) {
                    Object obj32 = obj12[i];
                    UseTrackerModule.Change decrement = UseTrackerModule.Change.DECREMENT;
                    if (obj32 != decrement) {
                        Object obj33 = obj12[i];
                        UseTrackerModule.Change emptied = UseTrackerModule.Change.EMPTIED;
                        if (obj33 != emptied) {
                            continue;
                        }
                    }

                    if (UseTrackerModule.instantKind(((UseTrackerModule.Tracked)obj7).itemStackArray3[i]) != null) {
                        ItemStack obj34 = ((UseTrackerModule.Tracked)obj7).itemStackArray3[i].copyWithCount(1);
                        ((List)obj8).add(obj34);
                    }
                }

                execStep389(obj7, stackArr);
            }
        }

        public static void execStep66(Object obj, long l, Object obj2, Object obj3) {
            ((UseTrackerModule.Tracked)obj).enabled253 = true;
            ((UseTrackerModule.Tracked)obj).interactionHand1 = (InteractionHand)obj2;
            ItemStack stack = ((ItemStack)obj3).copy();
            ((UseTrackerModule.Tracked)obj).itemStack7 = stack;
            ((UseTrackerModule.Tracked)obj).stamp214 = l;
        }

        public static void execStep98(Object obj, long l, Object obj2, long l2, boolean flag, Object obj3, Object obj4) {
            int obj5 = ((ToIntFunction)obj3).applyAsInt(obj2);
            if (UseTrackerModule.confirmsUse(l2, obj5, flag)) {
                long obj6 = ((UseTrackerModule.Tracked)obj).stamp217;
                long l3 = l - obj6;
                int i = obj5 / 2;
                long l4 = Math.max(8, i);
                if (Long.compare(l3, l4) >= 0) {
                    ((UseTrackerModule.Tracked)obj).stamp217 = l;
                    ItemStack stack = ((ItemStack)obj2).copyWithCount(1);
                    ((List)obj4).add(stack);
                    return;
                }
            }
        }

        public static void execStep389(Object obj, Object obj2) {
            ItemStack[] obj3 = ((UseTrackerModule.Tracked)obj).itemStackArray3;
            ItemStack stack = ((ItemStack)((Object[])obj2)[0]).copy();
            obj3[0] = stack;
            ItemStack[] stackArr = ((UseTrackerModule.Tracked)obj).itemStackArray3;
            ItemStack stack2 = ((ItemStack)((Object[])obj2)[1]).copy();
            stackArr[1] = stack2;
        }
    }
}
