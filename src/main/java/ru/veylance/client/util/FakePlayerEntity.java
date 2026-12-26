package ru.veylance.client.util;
import ru.veylance.client.module.misc.FakePlayerModule;

import com.mojang.authlib.GameProfile;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.TargetedConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantmentHelper.EnchantmentVisitor;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.item.enchantment.effects.Ignite;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class FakePlayerEntity extends RemotePlayer {
    public static final String label363 = "FakePlayer";
    public static final int count861 = -19996;
    private static final UUID uUID2;
    private static final EquipmentSlot[] equipmentSlotArray6;
    private static boolean enabled263;
    private final FakePlayerModule fakePlayerModule1;
    private Object state345;
    private ItemStack itemStack9 = ItemStack.EMPTY;
    private int count862;
    private int count863;

    public FakePlayerEntity(ClientLevel level, FakePlayerModule fakePlayerModule) {
        super(level, new GameProfile(uUID2, "FakePlayer"));
        this.fakePlayerModule1 = fakePlayerModule;
        this.setId(-19996);
    }

    public static boolean check156() {
        return enabled263;
        }

    public String resolveLabel49() {
        return (String)resolveObject39(this);
    }

    public int computeIndex111() {
        return runStep223(this);
    }

    @Override
    public PlayerSkin getSkin() {
        Object instance = this;
        LocalPlayer player = Minecraft.getInstance().player;
        PlayerSkin playerSkin;
        if (player != null) {
            playerSkin = player.getSkin();
        } else {
            playerSkin = ((FakePlayerEntity)instance).resolvePlayerSkin();
        }

        return (PlayerSkin)(playerSkin);
        }

    @Override
    public GameType gameMode() {
        Object instance = this;
        return (GameType)(GameType.SURVIVAL);
        }

    public void update107(LocalPlayer player) {
        execStep807(this, player);
    }

    public void update109(LocalPlayer player) {
        execStep616(this, player);
    }

    public void update108(String str, LocalPlayer player) {
        execStep614(this, str, player);
    }

    @Override
    public void tick() {
        tickImpl(this);
    }

    public void process207(Player player) {
        execStep303(this, player);
    }

    public float attackDamage(Player var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Holder attackDamage = Attributes.ATTACK_DAMAGE;
        AttributeInstance attribute = ((Player)obj).getAttribute(attackDamage);
        if (attribute == null) {
            return 0.0F;
        }

        Holder attackDamage2 = Attributes.ATTACK_DAMAGE;
        Consumer consumer = resolveConsumer28();
        AttributeInstance attributeInstance = new AttributeInstance(attackDamage2, consumer);
        attributeInstance.replaceFrom(attribute);
        if (!((FakePlayerEntity)instance).itemStack9.isEmpty() && !((FakePlayerEntity)instance).itemStack9.isBroken()) {
            ItemStack obj2 = ((FakePlayerEntity)instance).itemStack9;
            EquipmentSlot mainhand = EquipmentSlot.MAINHAND;
            BiConsumer biConsumer = resolveBiConsumer(attributeInstance);
            obj2.forEachModifier(mainhand, biConsumer);
        }

        for (Object obj3 : ((Player)obj).getActiveEffects()) {
            MobEffectInstance obj4 = (MobEffectInstance)obj3;
            Object getEffectValue = obj4.getEffect().value();
            MobEffect mobEffect = (MobEffect)getEffectValue;
            int amplifier = obj4.getAmplifier();
            BiConsumer biConsumer2 = resolveBiConsumer4(attributeInstance);
            mobEffect.createModifiers(amplifier, biConsumer2);
        }

        return (float)attributeInstance.getValue();
        }

    public float compute172(Player var1_arg, float f) {
        Object obj = this;
        Object obj2 = var1_arg;
        ItemStack weaponItem = ((Player)obj2).getWeaponItem();
        DataComponentType damage = EnchantmentEffectComponents.DAMAGE;
        return runStep172(obj, weaponItem, damage, f);
        }

    public float compute173(Player var1_arg, Item var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        boolean flag = obj3 instanceof MaceItem;
        if (flag && MaceItem.canSmashAttack((LivingEntity)obj2)) {
            ItemStack weaponItem = ((Player)obj2).getWeaponItem();
            DataComponentType smashDamagePerFallenBlock = EnchantmentEffectComponents.SMASH_DAMAGE_PER_FALLEN_BLOCK;
            float f = runStep172(obj, weaponItem, smashDamagePerFallenBlock, 0.0F);
            float fallDistance = (float)((Player)obj2).fallDistance;
            return f * fallDistance;
        } else {
            return 0.0F;
        }
        }

    public boolean check155(DamageSource var1_arg, float f) {
        Object obj = this;
        Object obj2 = var1_arg;
        boolean flag = evalCheck91(obj, obj2, f);
        if (flag) {
            ItemStack weaponItem = ((DamageSource)obj2).getWeaponItem();
            execStep780(obj, weaponItem);
        }

        return flag;
        }

    public void process208(Vec3 vec, float f) {
        execStep875(this, vec, f);
    }

    private static Integer lmb_enchantLevel_0(ItemStack var0_arg, Holder var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return (Integer)(EnchantmentHelper.getItemEnchantmentLevel((Holder<Enchantment>)obj2, (ItemInstance)obj));
        }

    private void lmb_enchantmentValue_0(DataComponentType var1_arg, float[] var2_arg, Holder var3_arg, int i) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = obj;
        Object obj6 = obj3;
        int i2 = i;
        Object obj7 = ((Holder)obj4).value();

        for (Object obj8 : ((Enchantment)obj7).getEffects((DataComponentType)obj2)) {
            ConditionalEffect obj9 = (ConditionalEffect)obj8;
            if (obj9.requirements().isEmpty()) {
                Object obj10 = obj9.effect();
                EnchantmentValueEffect enchantmentValueEffect = (EnchantmentValueEffect)obj10;
                RandomSource random = ((FakePlayerEntity)obj5).getRandom();
                float f = ((float[])obj6)[0];
                float f2 = enchantmentValueEffect.process(i2, random, f);
                ((float[])obj6)[0] = f2;
            }
        }
        }

    private void lmb_ignite_0(Holder var1_arg, int i) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = obj;
        int i2 = i;
        Object obj4 = ((Holder)obj2).value();
        Enchantment enchantment = (Enchantment)obj4;
        DataComponentType postAttack = EnchantmentEffectComponents.POST_ATTACK;

        for (Object obj5 : enchantment.getEffects(postAttack)) {
            TargetedConditionalEffect obj6 = (TargetedConditionalEffect)obj5;
            EnchantmentTarget enchantmentTarget = obj6.enchanted();
            EnchantmentTarget attacker = EnchantmentTarget.ATTACKER;
            if (enchantmentTarget == attacker) {
                EnchantmentTarget obj7 = obj6.affected();
                EnchantmentTarget victim = EnchantmentTarget.VICTIM;
                if (obj7 == victim) {
                    Object obj8 = obj6.effect();
                    boolean flag = obj8 instanceof Ignite;
                    if (flag) {
                        Ignite obj9 = (Ignite)obj8;
                        int i3 = ((FakePlayerEntity)obj3).count862;
                        int i4 = Mth.floor(obj9.duration().calculate(i2) * 20.0F);
                        int i5 = Math.max(i3, i4);
                        ((FakePlayerEntity)obj3).count862 = i5;
                    }
                }
            }
        }
        }

    private static void lmb_attackDamage_2(AttributeInstance var0_arg, Holder var1_arg, AttributeModifier var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Holder attackDamage = Attributes.ATTACK_DAMAGE;
        if (((Holder)obj2).equals(attackDamage)) {
            Identifier obj4 = ((AttributeModifier)obj3).id();
            ((AttributeInstance)obj).removeModifier(obj4);
            ((AttributeInstance)obj).addPermanentModifier((AttributeModifier)obj3);
        }
        }

    private static void lmb_attackDamage_1(AttributeInstance var0_arg, Holder var1_arg, AttributeModifier var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Holder attackDamage = Attributes.ATTACK_DAMAGE;
        if (((Holder)obj2).equals(attackDamage)) {
            Identifier obj4 = ((AttributeModifier)obj3).id();
            ((AttributeInstance)obj).removeModifier(obj4);
            ((AttributeInstance)obj).addTransientModifier((AttributeModifier)obj3);
        }
        }

    private static void lmb_attackDamage_0(AttributeInstance var0_arg) {
        Object obj = var0_arg;
        }

    private void lmb_wear_1(Holder var1_arg, AttributeModifier var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        AttributeInstance attributeInstance = ((FakePlayerEntity)obj).getAttributes().getInstance((Holder<Attribute>)obj2);
        if (attributeInstance != null) {
            Identifier obj4 = ((AttributeModifier)obj3).id();
            attributeInstance.removeModifier(obj4);
            attributeInstance.addTransientModifier((AttributeModifier)obj3);
        }
        }

    private void lmb_wear_0(Holder var1_arg, AttributeModifier var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        AttributeInstance attributeInstance = ((FakePlayerEntity)obj).getAttributes().getInstance((Holder<Attribute>)obj2);
        if (attributeInstance != null) {
            Identifier obj4 = ((AttributeModifier)obj3).id();
            attributeInstance.removeModifier(obj4);
        }
        }

    private static void lmb_netherite_0(ItemStack var0_arg, Holder var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        ((ItemStack)obj).enchant((Holder<Enchantment>)obj2, 4);
        }

    private static Consumer<Holder> resolveConsumer23(ItemStack stack) {
        return makeReturn270(stack);
    }

    private static BiConsumer<Holder, AttributeModifier> resolveBiConsumer12(FakePlayerEntity fakePlayerEntity) {
        return makeReturn271(fakePlayerEntity);
    }

    private static BiConsumer<Holder, AttributeModifier> resolveBiConsumer19(FakePlayerEntity fakePlayerEntity) {
        return makeReturn272(fakePlayerEntity);
    }

    private static Consumer<AttributeInstance> resolveConsumer28() {
        return ((Consumer)((_p0) -> { FakePlayerEntity.writeValue391((AttributeInstance)_p0); }));
    }

    private static BiConsumer<Holder, AttributeModifier> resolveBiConsumer(AttributeInstance attributeInstance) {
        return makeReturn273(attributeInstance);
    }

    private static BiConsumer<Holder, AttributeModifier> resolveBiConsumer4(AttributeInstance attributeInstance) {
        return makeReturn274(attributeInstance);
    }

    private static EnchantmentVisitor resolveEnchantmentVisitor2(FakePlayerEntity fakePlayerEntity) {
        return makeReturn275(fakePlayerEntity);
    }

    private static EnchantmentVisitor resolveEnchantmentVisitor(FakePlayerEntity fakePlayerEntity, DataComponentType dataComponentType, float[] floats) {
        return makeReturn276(fakePlayerEntity, dataComponentType, floats);
    }

    private static Function<Holder, Integer> resolveFunction81(ItemStack stack) {
        return makeReturn277(stack);
    }

    public PlayerSkin resolvePlayerSkin() {
        return super.getSkin();
    }

    public void execStep962() {
        super.tick();
    }

    public static void tickImpl(Object instance) {
        Object obj = instance;
        ((FakePlayerEntity)instance).execStep962();
        Vec3 zero = Vec3.ZERO;
        ((FakePlayerEntity)instance).setDeltaMovement(zero);
        if (((FakePlayerEntity)instance).isDeadOrDying()) {
            if (((FakePlayerEntity)instance).deathTime >= 20) {
                execStep99(instance);
            }
        } else {
            if (((FakePlayerEntity)instance).count862 > 0) {
                if (((FakePlayerEntity)instance).isInWaterOrRain()) {
                    ((FakePlayerEntity)instance).count862 = 0;
                } else {
                    if (((FakePlayerEntity)instance).count862 % 20 == 0 && !((FakePlayerEntity)instance).isInLava()) {
                        DamageSource obj2 = ((FakePlayerEntity)instance).damageSources().onFire();
                        evalCheck91(instance, obj2, 1.0F);
                    }

                    int obj3 = ((FakePlayerEntity)instance).count862 - 1;
                    ((FakePlayerEntity)instance).count862 = obj3;
                }
            }

            int obj4 = ((FakePlayerEntity)instance).count862;
            boolean flag = obj4 > 0;
            ((FakePlayerEntity)instance).setSharedFlagOnFire(flag);
            Holder regeneration = MobEffects.REGENERATION;
            MobEffectInstance effect = ((FakePlayerEntity)instance).getEffect(regeneration);
            if (effect != null) {
                int amplifier = effect.getAmplifier();
                int i = 50 >> amplifier;
                if (i <= 0 || effect.getDuration() % i == 0) {
                    float health = ((FakePlayerEntity)instance).getHealth();
                    float maxHealth = ((FakePlayerEntity)instance).getMaxHealth();
                    int i2 = health != maxHealth ? (!Float.isNaN(health) && !Float.isNaN(maxHealth) ? Float.compare(health, maxHealth) : 1) : 0;
                    if (i2 < 0) {
                        ((FakePlayerEntity)instance).heal(1.0F);
                    }
                }
            }

            for (Object obj5 : List.copyOf(((FakePlayerEntity)instance).getActiveEffectsMap().keySet())) {
                Holder obj6 = (Holder)obj5;
                Object obj7 = ((FakePlayerEntity)obj).getActiveEffectsMap().get(obj6);
                if (((MobEffectInstance)obj7).endsWithin(0)) {
                    ((FakePlayerEntity)obj).removeEffectNoUpdate(obj6);
                    Holder absorption = MobEffects.ABSORPTION;
                    if (obj6.equals(absorption)) {
                        execStep416(obj, 0.0);
                    }
                }
            }

            if (FakePlayerModule.runStep244(((FakePlayerEntity)obj).fakePlayerModule1) && ((FakePlayerEntity)obj).getOffhandItem().isEmpty()) {
                EquipmentSlot offhand = EquipmentSlot.OFFHAND;
                Item totemOfUndying = Items.TOTEM_OF_UNDYING;
                ItemStack itemStack = new ItemStack(totemOfUndying);
                execStep5(obj, offhand, itemStack);
            }
        }
    }

    public static void execStep303(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        enabled263 = true;

        try {
            ((Player)obj4).attack((Entity)obj3);
        } catch (Throwable failure) {
            enabled263 = false;
            throw Exceptions.rethrow(failure);
        }

        enabled263 = false;
        ((Player)obj2).resetAttackStrengthTicker();


    }

    public static void execStep807(Object obj, Object obj2) {
        double x = ((LocalPlayer)obj2).getX();
        double y = ((LocalPlayer)obj2).getY();
        double z = ((LocalPlayer)obj2).getZ();
        float yRot = ((LocalPlayer)obj2).getYRot();
        float xRot = ((LocalPlayer)obj2).getXRot();
        ((FakePlayerEntity)obj).snapTo(x, y, z, yRot, xRot);
        float yHeadRot = ((LocalPlayer)obj2).getYHeadRot();
        ((FakePlayerEntity)obj).setYHeadRot(yHeadRot);
        float yHeadRotO = ((FakePlayerEntity)obj).yHeadRot;
        ((FakePlayerEntity)obj).yHeadRotO = yHeadRotO;
        float yBodyRot = ((LocalPlayer)obj2).yBodyRot;
        ((FakePlayerEntity)obj).yBodyRot = yBodyRot;
        float yBodyRotO = ((FakePlayerEntity)obj).yBodyRot;
        ((FakePlayerEntity)obj).yBodyRotO = yBodyRotO;
        SynchedEntityData entityData = ((FakePlayerEntity)obj).getEntityData();
        EntityDataAccessor dataPlayerModeCustomisation = DATA_PLAYER_MODE_CUSTOMISATION;
        SynchedEntityData entityData2 = ((LocalPlayer)obj2).getEntityData();
        EntityDataAccessor dataPlayerModeCustomisation2 = DATA_PLAYER_MODE_CUSTOMISATION;
        Object obj3 = entityData2.get(dataPlayerModeCustomisation2);
        Byte b = (Byte)obj3;
        entityData.set(dataPlayerModeCustomisation, b);
        SynchedEntityData entityData3 = ((FakePlayerEntity)obj).getEntityData();
        EntityDataAccessor dataPlayerMainHand = DATA_PLAYER_MAIN_HAND;
        SynchedEntityData entityData4 = ((LocalPlayer)obj2).getEntityData();
        EntityDataAccessor dataPlayerMainHand2 = DATA_PLAYER_MAIN_HAND;
        Object obj4 = entityData4.get(dataPlayerMainHand2);
        HumanoidArm humanoidArm = (HumanoidArm)obj4;
        entityData3.set(dataPlayerMainHand, humanoidArm);
        EquipmentSlot mainhand = EquipmentSlot.MAINHAND;
        ItemStack stack = ((LocalPlayer)obj2).getMainHandItem().copy();
        execStep5(obj, mainhand, stack);
        EquipmentSlot offhand = EquipmentSlot.OFFHAND;
        Item totemOfUndying = Items.TOTEM_OF_UNDYING;
        ItemStack itemStack = new ItemStack(totemOfUndying);
        execStep5(obj, offhand, itemStack);
        ItemStack stack2 = ((LocalPlayer)obj2).getMainHandItem().copy();
        ((FakePlayerEntity)obj).itemStack9 = stack2;
    }

    public static void execStep614(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        ((FakePlayerEntity)obj).state345 = obj2;
        EquipmentSlot[] equipmentSlotArr = equipmentSlotArray6;
        int length = Array.getLength(equipmentSlotArr);

        for (int i = 0; i < length; i++) {
            Object obj7 = equipmentSlotArr[i];
            byte b = -1;
            int i2 = ((String)obj5).hashCode();
            switch (i2) {
                case -761867712:
                    if (((String)obj5).equals("No armor")) {
                        b = 1;
                    }
                    break;
                case 31393797:
                    if (((String)obj5).equals("Own armor")) {
                        b = 0;
                    }
            }
            execStep5(obj4, obj7, switch (b) {
                case 0 -> ((LocalPlayer)obj6).getItemBySlot((EquipmentSlot)obj7).copy();
                case 1 -> ItemStack.EMPTY;
                default -> resolveObject686(obj4, obj7);
            });
        }

    }

    public static void execStep875(Object obj, Object obj2, float f) {
        int obj3 = f != 1.0E-5F ? (!Float.isNaN(f) && !Float.isNaN(1.0E-5F) ? Float.compare(f, 1.0E-5F) : 1) : 0;
        if (obj3 >= 0) {
            float obj4 = f * 2.0F;
            double d = Math.sqrt(((FakePlayerEntity)obj).distanceToSqr((Vec3)obj2));
            double d2 = obj4;
            double d3 = d / d2;
            int i = d3 != 1.0 ? (!Double.isNaN(d3) && !Double.isNaN(1.0) ? Double.compare(d3, 1.0) : -1) : 0;
            if (i <= 0) {
                double obj5 = 1.0 - d3;
                double d4 = calcScalar107(obj, obj2);
                double d5 = obj5 * d4;
                double d6 = (d5 * d5 + d5) / 2.0 * 7.0;
                double d7 = obj4;
                float f2 = (float)(d6 * d7 + 1.0);
                DamageSource damageSource = ((FakePlayerEntity)obj).level().damageSources().explosion((Entity)null, (Entity)null);
                evalCheck91(obj, damageSource, f2);
            }
        }
    }

    public static Object resolveObject39(Object obj) {
        return ((FakePlayerEntity)obj).state345;
    }

    public static int runStep223(Object obj) {
        return ((FakePlayerEntity)obj).count863;
    }

    public static void execStep616(Object obj, Object obj2) {
        ItemStack mainHandItem = ((LocalPlayer)obj2).getMainHandItem();
        ItemStack stack = ((FakePlayerEntity)obj).itemStack9;
        if (!ItemStack.matches(mainHandItem, stack)) {
            ItemStack obj3 = ((LocalPlayer)obj2).getMainHandItem().copy();
            ((FakePlayerEntity)obj).itemStack9 = obj3;
        }
    }

    public static void execStep5(Object obj, Object obj2, Object obj3) {
        ItemStack itemBySlot = ((FakePlayerEntity)obj).getItemBySlot((EquipmentSlot)obj2);
        BiConsumer biConsumer = resolveBiConsumer12((FakePlayerEntity)obj);
        itemBySlot.forEachModifier((EquipmentSlot)obj2, biConsumer);
        ((FakePlayerEntity)obj).setItemSlot((EquipmentSlot)obj2, (ItemStack)obj3);
        BiConsumer biConsumer2 = resolveBiConsumer19((FakePlayerEntity)obj);
        ((ItemStack)obj3).forEachModifier((EquipmentSlot)obj2, biConsumer2);
    }

    public static void execStep99(Object obj) {
        execStep521(obj);
        ((FakePlayerEntity)obj).setAbsorptionAmount(0.0F);
        float maxHealth = ((FakePlayerEntity)obj).getMaxHealth();
        ((FakePlayerEntity)obj).setHealth(maxHealth);
        ((FakePlayerEntity)obj).deathTime = 0;
        ((FakePlayerEntity)obj).hurtTime = 0;
        ((FakePlayerEntity)obj).damageCooldownTime = 0;
        ((FakePlayerEntity)obj).lastHurt = 0.0F;
        ((FakePlayerEntity)obj).count862 = 0;
        ((FakePlayerEntity)obj).setSharedFlagOnFire(false);
        ((FakePlayerEntity)obj).count863 = 0;
        if (((FakePlayerEntity)obj).getOffhandItem().isEmpty()) {
            EquipmentSlot offhand = EquipmentSlot.OFFHAND;
            Item totemOfUndying = Items.TOTEM_OF_UNDYING;
            ItemStack itemStack = new ItemStack(totemOfUndying);
            execStep5(obj, offhand, itemStack);
        }
    }

    public static boolean evalCheck91(Object obj, Object obj2, float f) {
        float lastHurt = f;
        if (((FakePlayerEntity)obj).isDeadOrDying()) {
            return false;
        }

        if (((DamageSource)obj2).scalesWithDifficulty()) {
            int[] caseByDifficulty = FakePlayerEnumSwitches.CASE_BY_DIFFICULTY;
            int i = ((FakePlayerEntity)obj).level().getDifficulty().ordinal();
            int i2 = caseByDifficulty[i];
            switch (i2) {
                case 1:
                    lastHurt = 0.0F;
                    break;
                case 2:
                    lastHurt = Math.min(f / 2.0F + 1.0F, f);
                    break;
                case 3:
                    lastHurt = f * 3.0F / 2.0F;
            }
        }

        int obj3 = lastHurt != 0.0F ? (!Float.isNaN(lastHurt) && !Float.isNaN(0.0F) ? Float.compare(lastHurt, 0.0F) : -1) : 0;
        if (obj3 <= 0) {
            return false;
        }

        TagKey isFire = DamageTypeTags.IS_FIRE;
        if (((DamageSource)obj2).is(isFire)) {
            Holder fireResistance = MobEffects.FIRE_RESISTANCE;
            if (((FakePlayerEntity)obj).hasEffect(fireResistance)) {
                return false;
            }
        }

        if (Float.isInfinite(lastHurt)) {
            lastHurt = Float.MAX_VALUE;
        }

        boolean obj4;
        label64: {
            obj4 = true;
            if (((FakePlayerEntity)obj).damageCooldownTime > 10) {
                TagKey bypassesCooldown = DamageTypeTags.BYPASSES_COOLDOWN;
                if (!((DamageSource)obj2).is(bypassesCooldown)) {
                    float lastHurt2 = ((FakePlayerEntity)obj).lastHurt;
                    int i3 = lastHurt != lastHurt2 ? (!Float.isNaN(lastHurt) && !Float.isNaN(lastHurt2) ? Float.compare(lastHurt, lastHurt2) : 1) : 0;
                    if (i3 <= 0) {
                        return false;
                    }

                    float lastHurt3 = ((FakePlayerEntity)obj).lastHurt;
                    float f2 = lastHurt - lastHurt3;
                    execStep238(obj, obj2, f2);
                    ((FakePlayerEntity)obj).lastHurt = lastHurt;
                    obj4 = false;
                    break label64;
                }
            }

            ((FakePlayerEntity)obj).lastHurt = lastHurt;
            execStep238(obj, obj2, lastHurt);
            ((FakePlayerEntity)obj).handleDamageEvent((DamageSource)obj2);
        }

        if (((FakePlayerEntity)obj).isDeadOrDying()) {
            if (!evalCheck277(obj, obj2)) {
                execStep633(obj);
            }
        } else if (obj4) {
            SoundEvent hurtSound = ((FakePlayerEntity)obj).getHurtSound((DamageSource)obj2);
            execStep185(obj, hurtSound);
        }

        return true;
    }

    public static void execStep416(Object obj, double d) {
        Holder maxAbsorption = Attributes.MAX_ABSORPTION;
        AttributeInstance attribute = ((FakePlayerEntity)obj).getAttribute(maxAbsorption);
        if (attribute != null) {
            attribute.setBaseValue(d);
        }

        double absorptionAmount = ((FakePlayerEntity)obj).getAbsorptionAmount();
        int i = absorptionAmount != d ? (!Double.isNaN(absorptionAmount) && !Double.isNaN(d) ? Double.compare(absorptionAmount, d) : -1) : 0;
        if (i > 0) {
            float obj2 = (float)d;
            ((FakePlayerEntity)obj).setAbsorptionAmount(obj2);
        }
    }

    public static float runStep172(Object obj, Object obj2, Object obj3, float f) {
        float[] obj4 = new float[]{f};
        EnchantmentVisitor enchantmentVisitor = resolveEnchantmentVisitor((FakePlayerEntity)obj, (DataComponentType)obj3, obj4);
        EnchantmentHelper.runIterationOnItem((ItemStack)obj2, enchantmentVisitor);
        return obj4[0];
    }

    public static float calcScalar107(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        BlockPos pos = BlockPos.containing((Position)obj2);
        AABB boundingBox = ((FakePlayerEntity)obj).getBoundingBox();
        double maxX = boundingBox.maxX;
        double minX = boundingBox.minX;
        double d = (maxX - minX) * 2.0 + 1.0;
        double d2 = 1.0 / d;
        double maxY = boundingBox.maxY;
        double minY = boundingBox.minY;
        double d3 = (maxY - minY) * 2.0 + 1.0;
        double d4 = 1.0 / d3;
        double maxZ = boundingBox.maxZ;
        double minZ = boundingBox.minZ;
        double d5 = (maxZ - minZ) * 2.0 + 1.0;
        double d6 = 1.0 / d5;
        double d7 = Math.floor(1.0 / d2) * d2;
        double d8 = (1.0 - d7) / 2.0;
        double d9 = Math.floor(1.0 / d6) * d6;
        double d10 = (1.0 - d9) / 2.0;
        int i = 0;
        int i2 = 0;
        double d11 = 0.0;

        while (true) {
            int obj5 = d11 != 1.0 ? (!Double.isNaN(d11) && !Double.isNaN(1.0) ? Double.compare(d11, 1.0) : 1) : 0;
            if (obj5 > 0) {
                float obj10;
                if (i2 == 0) {
                    obj10 = 0.0F;
                } else {
                    float obj11 = i;
                    float f = i2;
                    obj10 = obj11 / f;
                }

                return obj10;
            }

            double obj6 = 0.0;

            while (true) {
                int obj7 = obj6 != 1.0 ? (!Double.isNaN(obj6) && !Double.isNaN(1.0) ? Double.compare(obj6, 1.0) : 1) : 0;
                if (obj7 > 0) {
                    d11 += d2;
                    break;
                }

                double obj8 = 0.0;

                while (true) {
                    int obj9 = obj8 != 1.0 ? (!Double.isNaN(obj8) && !Double.isNaN(1.0) ? Double.compare(obj8, 1.0) : 1) : 0;
                    if (obj9 > 0) {
                        obj6 += d4;
                        break;
                    }

                    double minX2 = boundingBox.minX;
                    double maxX2 = boundingBox.maxX;
                    double d12 = Mth.lerp(d11, minX2, maxX2) + d8;
                    double minY2 = boundingBox.minY;
                    double maxY2 = boundingBox.maxY;
                    double d13 = Mth.lerp(obj6, minY2, maxY2);
                    double minZ2 = boundingBox.minZ;
                    double maxZ2 = boundingBox.maxZ;
                    double d14 = Mth.lerp(obj8, minZ2, maxZ2) + d10;
                    Vec3 vec3 = new Vec3(d12, d13, d14);
                    Level level2 = ((FakePlayerEntity)obj3).level();
                    Block collider = Block.COLLIDER;
                    Fluid none = Fluid.NONE;
                    SourceExcludingClipContext sourceExcludingClipContext = new SourceExcludingClipContext(
                        (FakePlayerEntity)obj3, vec3, (Vec3)obj4, collider, none, (Entity)obj3, pos
                    );
                    Type type = level2.clip(sourceExcludingClipContext).getType();
                    Type miss = Type.MISS;
                    if (type == miss) {
                        i++;
                    }

                    i2++;
                    obj8 += d6;
                }
            }
        }
    }

    public static void execStep780(Object obj, Object obj2) {
        if (obj2 != null && !((ItemStack)obj2).isEmpty()) {
            EnchantmentVisitor obj3 = resolveEnchantmentVisitor2((FakePlayerEntity)obj);
            EnchantmentHelper.runIterationOnItem((ItemStack)obj2, obj3);
        }
    }

    public static Object resolveObject686(Object obj, Object obj2) {
        int[] caseByEquipmentSlot = FakePlayerEnumSwitches.CASE_BY_EQUIPMENT_SLOT;
        int i = ((EquipmentSlot)obj2).ordinal();
        int i2 = caseByEquipmentSlot[i];

        ItemStack itemStack = new ItemStack(switch (i2) {
            case 1 -> Items.NETHERITE_HELMET;
            case 2 -> Items.NETHERITE_CHESTPLATE;
            case 3 -> Items.NETHERITE_LEGGINGS;
            default -> Items.NETHERITE_BOOTS;
        });
        ResourceKey protection = Enchantments.PROTECTION;
        Object obj3 = resolveObject453(obj, protection);
        Consumer consumer = resolveConsumer23(itemStack);
        ((Optional)obj3).ifPresent(consumer);
        return itemStack;
    }

    public static void execStep185(Object obj, Object obj2) {
        if (obj2 != null) {
            Level obj3 = ((FakePlayerEntity)obj).level();
            boolean flag = obj3 instanceof ClientLevel;
            if (flag) {
                ClientLevel obj4 = (ClientLevel)obj3;
                double x = ((FakePlayerEntity)obj).getX();
                double y = ((FakePlayerEntity)obj).getY();
                double z = ((FakePlayerEntity)obj).getZ();
                SoundSource soundSource = ((FakePlayerEntity)obj).getSoundSource();
                float soundVolume = ((FakePlayerEntity)obj).getSoundVolume();
                float voicePitch = ((FakePlayerEntity)obj).getVoicePitch();
                obj4.playLocalSound(x, y, z, (SoundEvent)obj2, soundSource, soundVolume, voicePitch, false);
            }
        }
    }

    public static void execStep238(Object obj, Object obj2, float f) {
        float obj3 = f;
        TagKey bypassesArmor = DamageTypeTags.BYPASSES_ARMOR;
        if (!((DamageSource)obj2).is(bypassesArmor)) {
            obj3 = calcScalar54(obj, obj2, f);
        }

        int obj4 = obj3 != 0.0F ? (!Float.isNaN(obj3) && !Float.isNaN(0.0F) ? Float.compare(obj3, 0.0F) : -1) : 0;
        if (obj4 > 0) {
            TagKey bypassesEnchantments = DamageTypeTags.BYPASSES_ENCHANTMENTS;
            if (!((DamageSource)obj2).is(bypassesEnchantments)) {
                float obj5 = calcNum106(obj, obj2);
                obj3 = CombatRules.getDamageAfterMagicAbsorb(obj3, obj5);
            }
        }

        float obj6 = Math.min(((FakePlayerEntity)obj).getAbsorptionAmount(), obj3);
        float f2 = ((FakePlayerEntity)obj).getAbsorptionAmount() - obj6;
        ((FakePlayerEntity)obj).setAbsorptionAmount(f2);
        float f3 = obj3 - obj6;
        int i = f3 != 0.0F ? (!Float.isNaN(f3) && !Float.isNaN(0.0F) ? Float.compare(f3, 0.0F) : -1) : 0;
        if (i > 0) {
            float obj7 = ((FakePlayerEntity)obj).getHealth() - f3;
            ((FakePlayerEntity)obj).setHealth(obj7);
        }
    }

    public static void execStep521(Object obj) {
        Object obj2 = obj;

        for (Object obj3 : List.copyOf(((FakePlayerEntity)obj).getActiveEffectsMap().keySet())) {
            Holder obj4 = (Holder)obj3;
            ((FakePlayerEntity)obj2).removeEffectNoUpdate(obj4);
        }

        execStep416(obj2, 0.0);
    }

    public static Object resolveObject453(Object obj, Object obj2) {
        RegistryAccess obj3 = ((FakePlayerEntity)obj).level().registryAccess();
        ResourceKey enchantment = Registries.ENCHANTMENT;
        Registry registry = obj3.lookupOrThrow(enchantment);
        return registry.get((ResourceKey)obj2);
    }

    public static boolean evalCheck277(Object obj, Object obj2) {
        Object obj3 = obj;
        TagKey bypassesInvulnerability = DamageTypeTags.BYPASSES_INVULNERABILITY;
        if (((DamageSource)obj2).is(bypassesInvulnerability)) {
            return false;
        }

        InteractionHand[] obj4 = InteractionHand.values();
        int length = Array.getLength(obj4);

        for (int i = 0; i < length; i++) {
            Object obj5 = obj4[i];
            ItemStack itemInHand = ((FakePlayerEntity)obj3).getItemInHand((InteractionHand)obj5);
            DataComponentType deathProtection = DataComponents.DEATH_PROTECTION;
            if (itemInHand.has(deathProtection)) {
                itemInHand.shrink(1);
                ((FakePlayerEntity)obj3).setHealth(1.0F);
                execStep521(obj3);
                Holder regeneration = MobEffects.REGENERATION;
                MobEffectInstance mobEffectInstance = new MobEffectInstance(regeneration, 900, 1);
                ((FakePlayerEntity)obj3).forceAddEffect(mobEffectInstance, (Entity)null);
                Holder absorption = MobEffects.ABSORPTION;
                MobEffectInstance mobEffectInstance2 = new MobEffectInstance(absorption, 100, 1);
                ((FakePlayerEntity)obj3).forceAddEffect(mobEffectInstance2, (Entity)null);
                Holder fireResistance = MobEffects.FIRE_RESISTANCE;
                MobEffectInstance mobEffectInstance3 = new MobEffectInstance(fireResistance, 800, 0);
                ((FakePlayerEntity)obj3).forceAddEffect(mobEffectInstance3, (Entity)null);
                execStep416(obj3, 8.0);
                float f = Math.max(((FakePlayerEntity)obj3).getAbsorptionAmount(), 8.0F);
                ((FakePlayerEntity)obj3).setAbsorptionAmount(f);
                int i2 = ((FakePlayerEntity)obj3).count863 + 1;
                ((FakePlayerEntity)obj3).count863 = i2;
                ClientPacketListener connection = Minecraft.getInstance().getConnection();
                if (connection != null) {
                    ClientboundEntityEventPacket clientboundEntityEventPacket = new ClientboundEntityEventPacket((Entity)obj3, (byte)35);
                    connection.handleEntityEvent(clientboundEntityEventPacket);
                }

                FakePlayerModule.execStep342(((FakePlayerEntity)obj3).fakePlayerModule1, obj3);
                return true;
            }
        }

        return false;

    }

    public static void execStep633(Object obj) {
        ((FakePlayerEntity)obj).setHealth(0.0F);
        SoundEvent deathSound = ((FakePlayerEntity)obj).getDeathSound();
        execStep185(obj, deathSound);
        FakePlayerModule.execStep262(((FakePlayerEntity)obj).fakePlayerModule1, obj);
    }

    public static float calcScalar54(Object obj, Object obj2, float f) {
        float armorValue = ((FakePlayerEntity)obj).getArmorValue();
        Holder armorToughness = Attributes.ARMOR_TOUGHNESS;
        float f2 = (float)((FakePlayerEntity)obj).getAttributeValue(armorToughness) / 4.0F;
        float f3 = 2.0F + f2;
        float f4 = f / f3;
        float f5 = armorValue - f4;
        float f6 = armorValue * 0.2F;
        float f7 = Mth.clamp(f5, f6, 20.0F) / 25.0F;
        ItemStack weaponItem = ((DamageSource)obj2).getWeaponItem();
        if (weaponItem != null) {
            DataComponentType armorEffectiveness = EnchantmentEffectComponents.ARMOR_EFFECTIVENESS;
            f7 = Mth.clamp(runStep172(obj, weaponItem, armorEffectiveness, f7), 0.0F, 1.0F);
        }

        float obj3 = 1.0F - f7;
        return f * obj3;
    }

    public static int calcNum106(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i = 0;
        EquipmentSlot[] equipmentSlotArr = equipmentSlotArray6;
        int length = Array.getLength(equipmentSlotArr);

        for (int i2 = 0; i2 < length; i2++) {
            Object obj5 = equipmentSlotArr[i2];
            ItemStack itemBySlot = ((FakePlayerEntity)obj3).getItemBySlot((EquipmentSlot)obj5);
            TagKey bypassesInvulnerability = DamageTypeTags.BYPASSES_INVULNERABILITY;
            if (!((DamageSource)obj4).is(bypassesInvulnerability)) {
                ResourceKey protection = Enchantments.PROTECTION;
                int i3 = calcNum55(obj3, protection, itemBySlot);
                i += i3;
            }

            TagKey isExplosion = DamageTypeTags.IS_EXPLOSION;
            if (((DamageSource)obj4).is(isExplosion)) {
                ResourceKey blastProtection = Enchantments.BLAST_PROTECTION;
                int i4 = calcNum55(obj3, blastProtection, itemBySlot);
                int i5 = 2 * i4;
                i += i5;
            }

            TagKey isProjectile = DamageTypeTags.IS_PROJECTILE;
            if (((DamageSource)obj4).is(isProjectile)) {
                ResourceKey projectileProtection = Enchantments.PROJECTILE_PROTECTION;
                int i6 = calcNum55(obj3, projectileProtection, itemBySlot);
                int i7 = 2 * i6;
                i += i7;
            }

            TagKey isFire = DamageTypeTags.IS_FIRE;
            if (((DamageSource)obj4).is(isFire)) {
                ResourceKey fireProtection = Enchantments.FIRE_PROTECTION;
                int i8 = calcNum55(obj3, fireProtection, itemBySlot);
                int i9 = 2 * i8;
                i += i9;
            }

            TagKey isFall = DamageTypeTags.IS_FALL;
            if (((DamageSource)obj4).is(isFall)) {
                ResourceKey featherFalling = Enchantments.FEATHER_FALLING;
                int i10 = calcNum55(obj3, featherFalling, itemBySlot);
                int i11 = 3 * i10;
                i += i11;
            }
        }

        return Mth.clamp(i, 0, 20);

    }

    public static int calcNum55(Object obj, Object obj2, Object obj3) {
        boolean empty = ((ItemStack)obj3).isEmpty();
        int i;
        if (empty) {
            i = 0;
        } else {
            Object obj4 = resolveObject453(obj, obj2);
            Function func = resolveFunction81((ItemStack)obj3);
            Optional opt = ((Optional)obj4).map(func);
            Integer i2 = 0;
            Object obj5 = opt.orElse(i2);
            i = (Integer)obj5;
        }

        return i;
    }

    public static Consumer<Holder> makeReturn270(ItemStack stack) {
        return (_p0) -> { FakePlayerEntity.writeValue388(stack, (Holder)_p0); };
    }

    public static BiConsumer<Holder, AttributeModifier> makeReturn271(FakePlayerEntity fakePlayerEntity) {
        return (_p0, _p1) -> { FakePlayerEntity.writeValue389(fakePlayerEntity, (Holder)_p0, (AttributeModifier)_p1); };
    }

    public static BiConsumer<Holder, AttributeModifier> makeReturn272(FakePlayerEntity fakePlayerEntity) {
        return (_p0, _p1) -> { FakePlayerEntity.writeValue390(fakePlayerEntity, (Holder)_p0, (AttributeModifier)_p1); };
    }

    public static BiConsumer<Holder, AttributeModifier> makeReturn273(AttributeInstance attributeInstance) {
        return (_p0, _p1) -> { FakePlayerEntity.writeValue392(attributeInstance, (Holder)_p0, (AttributeModifier)_p1); };
    }

    public static BiConsumer<Holder, AttributeModifier> makeReturn274(AttributeInstance attributeInstance) {
        return (_p0, _p1) -> { FakePlayerEntity.writeValue393(attributeInstance, (Holder)_p0, (AttributeModifier)_p1); };
    }

    public static EnchantmentVisitor makeReturn275(FakePlayerEntity fakePlayerEntity) {
        return (_p0, _p1) -> { FakePlayerEntity.writeValue394(fakePlayerEntity, _p0, _p1); };
    }

    public static EnchantmentVisitor makeReturn276(FakePlayerEntity fakePlayerEntity, DataComponentType dataComponentType, float[] floats) {
        return (_p0, _p1) -> { FakePlayerEntity.writeValue395(fakePlayerEntity, dataComponentType, floats, _p0, _p1); };
    }

    public static Function<Holder, Integer> makeReturn277(ItemStack stack) {
        return (_p0) -> FakePlayerEntity.readUTF_8(stack, (Holder)_p0);
    }

    public static void writeValue388(ItemStack stack, Holder holder) {
        lmb_netherite_0(stack, holder);
    }

    public static void writeValue389(FakePlayerEntity fakePlayerEntity, Holder holder, AttributeModifier attributeModifier) {
        fakePlayerEntity.lmb_wear_0(holder, attributeModifier);
    }

    public static void writeValue390(FakePlayerEntity fakePlayerEntity, Holder holder, AttributeModifier attributeModifier) {
        fakePlayerEntity.lmb_wear_1(holder, attributeModifier);
    }

    public static void writeValue391(AttributeInstance attributeInstance) {
        lmb_attackDamage_0(attributeInstance);
    }

    public static void writeValue392(AttributeInstance attributeInstance, Holder holder, AttributeModifier attributeModifier) {
        lmb_attackDamage_1(attributeInstance, holder, attributeModifier);
    }

    public static void writeValue393(AttributeInstance attributeInstance, Holder holder, AttributeModifier attributeModifier) {
        lmb_attackDamage_2(attributeInstance, holder, attributeModifier);
    }

    public static void writeValue394(FakePlayerEntity fakePlayerEntity, Holder holder, int i) {
        fakePlayerEntity.lmb_ignite_0(holder, i);
    }

    public static void writeValue395(FakePlayerEntity fakePlayerEntity, DataComponentType dataComponentType, float[] floats, Holder holder, int i) {
        fakePlayerEntity.lmb_enchantmentValue_0(dataComponentType, floats, holder, i);
    }

    public static Integer readUTF_8(ItemStack stack, Holder holder) {
        return lmb_enchantLevel_0(stack, holder);
    }

    static {
        Charset utf8 = StandardCharsets.UTF_8;
        UUID uuid = UUID.nameUUIDFromBytes("veylance:fakeplayer".getBytes(utf8));
        uUID2 = uuid;
        EquipmentSlot[] equipmentSlotArr = new EquipmentSlot[4];
        EquipmentSlot head = EquipmentSlot.HEAD;
        equipmentSlotArr[0] = head;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        equipmentSlotArr[1] = chest;
        EquipmentSlot legs = EquipmentSlot.LEGS;
        equipmentSlotArr[2] = legs;
        EquipmentSlot feet = EquipmentSlot.FEET;
        equipmentSlotArr[3] = feet;
        equipmentSlotArray6 = equipmentSlotArr;
    }

}
