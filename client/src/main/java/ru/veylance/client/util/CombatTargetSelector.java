package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.combat.killaura.AuraWallChecks;
import ru.veylance.client.module.combat.BackTrackModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.combat.ElytraTargetModule;
import ru.veylance.client.module.player.GodModeModule;
import ru.veylance.client.module.SliderSetting;

import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EquipmentSlot.Type;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class CombatTargetSelector {
    private CombatTargetSelector() {
    }

    public static boolean canAttack(AttackAuraModule aura, Minecraft minecraft, LivingEntity target) {
        return canAttackEntityImpl(aura, minecraft, target);
    }

    public static boolean canAttackFrom(AttackAuraModule aura_arg, Minecraft minecraft_arg, LocalPlayer player_arg, LivingEntity target_arg) {
        Object aura = aura_arg;
        Object minecraft = minecraft_arg;
        Object player = player_arg;
        Object target = target_arg;
        Object obj = ((SliderSetting)AttackAuraModule.resolveObject110(aura)).getValue();
        int i = (Integer)obj;
        Object obj2 = ((SliderSetting)AttackAuraModule.resolveObject24(aura)).getValue();
        int i2 = (Integer)obj2;
        double d = (i + i2) / 10.0 + ru.veylance.client.module.combat.MaceHelperModule.aimRangeAddition((LocalPlayer)player);
        double d2 = ElytraTargetModule.range((LocalPlayer)player, (LivingEntity)target, d);
        if (!canAttackEntityImpl(aura, minecraft, target)) {
            return false;
        }

        Vec3 eyePosition = ((LocalPlayer)player).getEyePosition();
        AABB box = BackTrackModule.resolveAABB((LivingEntity)target);
        double d3 = BackTrackGeometry.distanceToBoxSqr(eyePosition, box);
        double d4 = d2 * d2;
        int i3 = d3 != d4 ? (!Double.isNaN(d3) && !Double.isNaN(d4) ? Double.compare(d3, d4) : 1) : 0;
        return i3 > 0 ? false : AuraWallChecks.canAttack((AttackAuraModule)aura, (LocalPlayer)player, (LivingEntity)target);
        }

    public static LivingEntity findByFov(AttackAuraModule aura_arg, Minecraft minecraft_arg, LocalPlayer player_arg) {
        Object aura = aura_arg;
        Object minecraft = minecraft_arg;
        Object player = player_arg;
        Object obj = ((SliderSetting)AttackAuraModule.resolveObject110(aura)).getValue();
        int i = (Integer)obj;
        Object obj2 = ((SliderSetting)AttackAuraModule.resolveObject24(aura)).getValue();
        int i2 = (Integer)obj2;
        double d = (i + i2) / 10.0 + ru.veylance.client.module.combat.MaceHelperModule.aimRangeAddition((LocalPlayer)player);
        double d2 = ElytraTargetModule.range((LocalPlayer)player, (LivingEntity)player, d);
        Vec3 eyePosition = ((LocalPlayer)player).getEyePosition();
        Vec3 viewVector = ((LocalPlayer)player).getViewVector(1.0F);
        ClientLevel level = ((Minecraft)minecraft).level;
        Class<LivingEntity> clazz = LivingEntity.class;
        AABB boundingBox = ((LocalPlayer)player).getBoundingBox();
        double d3 = d2 + 8.0;
        AABB box = boundingBox.inflate(d3);
        Predicate pred = resolvePredicate23((AttackAuraModule)aura, (Minecraft)minecraft, eyePosition, (LocalPlayer)player, d);
        List entitiesOfClass = level.getEntitiesOfClass(clazz, box, pred);
        Stream stream2 = entitiesOfClass.stream();
        Comparator comparator = Comparator.comparingDouble(resolveToDoubleFunction4(eyePosition, viewVector));
        ToDoubleFunction toDoubleFunction = resolveToDoubleFunction28(eyePosition);
        Comparator comparator2 = comparator.thenComparingDouble(toDoubleFunction);
        ToIntFunction toIntFunction = resolveToIntFunction17();
        Comparator comparator3 = comparator2.thenComparingInt(toIntFunction);
        Object obj3 = stream2.min(comparator3).orElse(null);
        return (LivingEntity)((LivingEntity)obj3);
        }

    private static double lmb_findByFov_2(Vec3 eyePosition_arg, LivingEntity target_arg) {
        Object eyePosition = eyePosition_arg;
        Object target = target_arg;
        AABB box = BackTrackModule.resolveAABB((LivingEntity)target);
        return BackTrackGeometry.distanceToBoxSqr((Vec3)eyePosition, box);
        }

    private static double lmb_findByFov_1(Vec3 eyePosition_arg, Vec3 viewVector_arg, LivingEntity target_arg) {
        Object eyePosition = eyePosition_arg;
        Object viewVector = viewVector_arg;
        Object target = target_arg;
        return BackTrackModule.calcScalar97(eyePosition, viewVector, target);
        }

    private static boolean lmb_findByFov_0(AttackAuraModule aura_arg, Minecraft minecraft_arg, Vec3 eyePosition_arg, LocalPlayer player_arg, double range, LivingEntity target_arg) {
        Object aura = aura_arg;
        Object minecraft = minecraft_arg;
        Object eyePosition = eyePosition_arg;
        Object player = player_arg;
        Object target = target_arg;
        if (!canAttackEntityImpl(aura, minecraft, target)) {
            return false;
        }

        AABB obj = BackTrackModule.resolveAABB((LivingEntity)target);
        double d = BackTrackGeometry.distanceToBoxSqr((Vec3)eyePosition, obj);
        double d2 = Math.pow(ElytraTargetModule.range((LocalPlayer)player, (LivingEntity)target, range), 2.0);
        int i = d != d2 ? (!Double.isNaN(d) && !Double.isNaN(d2) ? Double.compare(d, d2) : 1) : 0;
        return i > 0 ? false : AuraWallChecks.canAttack((AttackAuraModule)aura, (LocalPlayer)player, (LivingEntity)target);
        }

    private static void lmb_isArmored_0(boolean[] armoredFlag_arg, Holder attribute_arg, AttributeModifier modifier_arg) {
        Object armoredFlag = armoredFlag_arg;
        Object attribute = attribute_arg;
        Object modifier = modifier_arg;
        Object attributeValue = ((Holder)attribute).value();
        Object ARMORValue = Attributes.ARMOR.value();
        if (attributeValue == ARMORValue) {
            double obj = ((AttributeModifier)modifier).amount();
            int i = obj != 0.0 ? (!Double.isNaN(obj) && !Double.isNaN(0.0) ? Double.compare(obj, 0.0) : -1) : 0;
            if (i > 0) {
                ((boolean[])armoredFlag)[0] = true;
            }
        }
        }

    private static BiConsumer<Holder, AttributeModifier> resolveBiConsumer14(boolean[] flags) {
        return makeReturn158(flags);
    }

    private static Predicate<LivingEntity> resolvePredicate23(AttackAuraModule attackAuraModule, Minecraft mc, Vec3 vec, LocalPlayer player, double d) {
        return makeReturn159(attackAuraModule, mc, vec, player, d);
    }

    private static ToDoubleFunction resolveToDoubleFunction4(Vec3 vec, Vec3 vec2) {
        return makeReturn160(vec, vec2);
    }

    private static ToDoubleFunction resolveToDoubleFunction28(Vec3 vec) {
        return makeReturn161(vec);
    }

    private static ToIntFunction resolveToIntFunction17() {
        return ((ToIntFunction)((_p0) -> ((LivingEntity)_p0).getId()));
    }

    public static boolean canAttackEntityImpl(Object aura, Object minecraft, Object target) {
        if (target != null && ((Minecraft)minecraft).player != null && ((Minecraft)minecraft).level != null) {
            LocalPlayer player = ((Minecraft)minecraft).player;
            if (target != player
                && !GodModeModule.check253((Entity)target)
                && !((LivingEntity)target).isRemoved()
                && ((LivingEntity)target).isAlive()
                && !((LivingEntity)target).isSpectator()
                && ((LivingEntity)target).isAttackable()
                && ((LivingEntity)target).isPickable()) {
                Level obj = ((LivingEntity)target).level();
                ClientLevel level = ((Minecraft)minecraft).level;
                if (obj == level) {
                    ClientLevel level2 = ((Minecraft)minecraft).level;
                    int id = ((LivingEntity)target).getId();
                    if (level2.getEntity(id) == target) {
                        if (((LivingEntity)target).isInvisible()) {
                            Object obj2 = ((BooleanSetting)AttackAuraModule.resolveObject209(aura)).getValue();
                            if (!(Boolean)obj2) {
                                return false;
                            }
                        }

                        if (BotPlayerClassifier.isBot((Minecraft)minecraft, (Entity)target)) {
                            Object obj3 = ((BooleanSetting)AttackAuraModule.resolveObject283(aura)).getValue();
                            return (Boolean)obj3;
                        }

                        boolean obj4 = target instanceof Player;
                        if (obj4) {
                            Player obj5 = (Player)target;
                            FriendsManager instance = FriendsManager.INSTANCE;
                            String str = obj5.getGameProfile().name();
                            if (instance.contains(str)) {
                                return false;
                            }

                            boolean obj6 = evalCheck246(obj5);
                            Boolean flag;
                            if (obj6) {
                                Object obj7 = ((BooleanSetting)AttackAuraModule.resolveObject657(aura)).getValue();
                                flag = (Boolean)obj7;
                            } else {
                                Object obj8 = ((BooleanSetting)AttackAuraModule.resolveObject391(aura)).getValue();
                                flag = (Boolean)obj8;
                            }

                            return flag;
                        }

                        boolean obj9 = target instanceof AbstractVillager;
                        if (obj9) {
                            Object obj10 = ((BooleanSetting)AttackAuraModule.resolveObject528(aura)).getValue();
                            return (Boolean)obj10;
                        }

                        boolean obj11 = target instanceof Animal;
                        if (!obj11) {
                            boolean obj12 = target instanceof WaterAnimal;
                            if (!obj12) {
                                boolean obj13 = target instanceof AgeableWaterCreature;
                                if (!obj13) {
                                    boolean obj14 = target instanceof AmbientCreature;
                                    if (!obj14) {
                                        boolean obj16 = target instanceof Mob;
                                        if (!obj16) {
                                            return false;
                                        }

                                        Object obj17 = ((BooleanSetting)AttackAuraModule.resolveObject143(aura)).getValue();
                                        return (Boolean)obj17;
                                    }
                                }
                            }
                        }

                        Object obj15 = ((BooleanSetting)AttackAuraModule.resolveObject620(aura)).getValue();
                        return (Boolean)obj15;
                    }
                }
            }
        }

        return false;
    }

    public static boolean evalCheck246(Object obj) {
        Object obj2 = obj;
        if (((Player)obj).getArmorValue() > 0) {
            return true;
        }

        boolean[] obj3 = new boolean[]{false};
        BiConsumer biConsumer = resolveBiConsumer14(obj3);

        for (Object obj4 : EquipmentSlot.VALUES) {
            EquipmentSlot obj5 = (EquipmentSlot)obj4;
            Type type = obj5.getType();
            Type humanoidArmor = Type.HUMANOID_ARMOR;
            if (type == humanoidArmor) {
                ItemStack itemBySlot = ((Player)obj2).getItemBySlot(obj5);
                if (!itemBySlot.isEmpty()) {
                    itemBySlot.forEachModifier(obj5, biConsumer);
                    DataComponentMap prototype = itemBySlot.getPrototype();
                    DataComponentType attributeModifiers = DataComponents.ATTRIBUTE_MODIFIERS;
                    ItemAttributeModifiers empty = ItemAttributeModifiers.EMPTY;
                    Object orDefault = prototype.getOrDefault(attributeModifiers, empty);
                    ((ItemAttributeModifiers)orDefault).forEach(obj5, biConsumer);
                    if (obj3[0]) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static BiConsumer<Holder, AttributeModifier> makeReturn158(boolean[] flags) {
        return (_p0, _p1) -> { CombatTargetSelector.writeValue246(flags, (Holder)_p0, (AttributeModifier)_p1); };
    }

    public static Predicate<LivingEntity> makeReturn159(AttackAuraModule attackAuraModule, Minecraft mc, Vec3 vec, LocalPlayer player, double d) {
        return (_p0) -> CombatTargetSelector.readValue392(attackAuraModule, mc, vec, player, d, (LivingEntity)_p0);
    }

    public static ToDoubleFunction makeReturn160(Vec3 vec, Vec3 vec2) {
        return (_p0) -> CombatTargetSelector.readValue393(vec, vec2, (LivingEntity)_p0);
    }

    public static ToDoubleFunction makeReturn161(Vec3 vec) {
        return (_p0) -> CombatTargetSelector.readValue394(vec, (LivingEntity)_p0);
    }

    public static void writeValue246(boolean[] flags, Holder holder, AttributeModifier attributeModifier) {
        lmb_isArmored_0(flags, holder, attributeModifier);
    }

    public static boolean readValue392(AttackAuraModule attackAuraModule, Minecraft mc, Vec3 vec, LocalPlayer player, double d, LivingEntity living) {
        return lmb_findByFov_0(attackAuraModule, mc, vec, player, d, living);
    }

    public static double readValue393(Vec3 vec, Vec3 vec2, LivingEntity living) {
        return lmb_findByFov_1(vec, vec2, living);
    }

    public static double readValue394(Vec3 vec, LivingEntity living) {
        return lmb_findByFov_2(vec, living);
    }

}
