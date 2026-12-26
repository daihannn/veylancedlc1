package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.combat.killaura.AuraOffhandSwap;
import ru.veylance.client.module.combat.killaura.AuraWallChecks;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.module.combat.BackTrackModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.player.ClickActionModule;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.SliderSetting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.veylance.mixin.LocalPlayerAccessor1;

public final class CombatAttackRules {
    private CombatAttackRules() {
    }

    public static void update57(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        CombatAttackCooldown.update((LocalPlayer)obj);
        }

    public static void reset() {
        resetImpl();
    }

    public static boolean check91(AttackAuraModule attackAuraModule, Minecraft mc, LocalPlayer player, LivingEntity living) {
        return runStep231(attackAuraModule, mc, player, living);
    }

    public static boolean canPrepareAttack(AttackAuraModule attackAuraModule, Minecraft mc, LocalPlayer player, LivingEntity living, int i) {
        return canPrepareAttackImpl(attackAuraModule, mc, player, living, i);
    }

    public static boolean canPrepareAim(AttackAuraModule var0_arg, Minecraft var1_arg, LocalPlayer var2_arg, LivingEntity var3_arg, int i) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        return runStep375(obj, obj2, obj3, obj4, true, i, false);
        }

    public static boolean check95(AttackAuraModule var0_arg, Minecraft var1_arg, LocalPlayer var2_arg, LivingEntity var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = ((SliderSetting)AttackAuraModule.resolveObject110(obj)).getValue();
        double d = ((Integer)obj5).intValue() / 10.0;
        return !((LocalPlayer)obj3).isSprinting()
            && !runStep156(obj3)
            && runStep231(obj, obj2, obj3, obj4)
            && runStep94(obj, obj3, obj4, d);
        }

    public static boolean check96(LocalPlayer player) {
        return runStep156(player);
    }

    public static boolean check92(AttackAuraModule attackAuraModule, LocalPlayer player, LivingEntity living) {
        return runStep217(attackAuraModule, player, living);
    }

    public static boolean check93(AttackAuraModule var0_arg, LocalPlayer var1_arg, LivingEntity var2_arg, float f, float f2) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = ((SliderSetting)AttackAuraModule.resolveObject110(obj)).getValue();
        double d = ((Integer)obj4).intValue() / 10.0;
        Vec3 vec = Entity.calculateViewVector(f2, f);
        return runStep378(obj, obj2, obj3, d, vec);
        }

    public static boolean check89(AttackAuraModule var0_arg, Minecraft var1_arg, LocalPlayer var2_arg, LivingEntity var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        ItemStack mainHandItem = ((LocalPlayer)obj3).getMainHandItem();
        Object obj5 = ((SliderSetting)AttackAuraModule.resolveObject110(obj)).getValue();
        double d = ((Integer)obj5).intValue() / 10.0;
        if (((LocalPlayer)obj3).isSprinting()) {
            return false;
        }

        if (runStep156(obj3)) {
            return false;
        }

        if (!runStep375(obj, obj2, obj3, obj4, false, 0, true)) {
            return false;
        }

        if (!runStep94(obj, obj3, obj4, d)) {
            return false;
        }

        if (!AuraOffhandSwap.runStep98(AttackAuraModule.resolveObject156(obj), obj, obj3)) {
            return false;
        }

        double fallDistance = ((LocalPlayer)obj3).fallDistance;
        int i = fallDistance != 0.0 ? (!Double.isNaN(fallDistance) && !Double.isNaN(0.0) ? Double.compare(fallDistance, 0.0) : -1) : 0;
        if (i > 0 && !((LocalPlayer)obj3).onGround()) {
            TriggerSwingState.onAttack();
        }

        AuraOffhandSwap.execStep138(AttackAuraModule.resolveObject156(obj), obj, obj3);
        AutoCrystallModule.update45((LocalPlayer)obj3, (Entity)obj4);
        ((Minecraft)obj2).gameMode.attack((Player)obj3, (Entity)obj4);
        Object obj6 = ((ChoiceSetting)AttackAuraModule.resolveObject426(obj)).getValue();
        boolean flag = "SpookyTime".equals(obj6);
        CombatAttackCooldown.onAttack((LocalPlayer)obj3, mainHandItem, flag);
        AuraWallChecks.updateObstructionCooldown((AttackAuraModule)obj, (LocalPlayer)obj3, (LivingEntity)obj4);
        InteractionHand mainHand = InteractionHand.MAIN_HAND;
        SwingAnimation attackAnimation = mainHandItem.getAttackAnimation();
        ((LocalPlayer)obj3).swing(mainHand, attackAnimation, false);
        ClientPacketListener connection = ((LocalPlayer)obj3).connection;
        ServerboundPunchPacket instance = ServerboundPunchPacket.INSTANCE;
        connection.send(instance);
        AuraOffhandSwap.execStep166(AttackAuraModule.resolveObject156(obj), obj3);
        return true;
        }

    public static boolean check94(AttackAuraModule var0_arg, Minecraft var1_arg, LocalPlayer var2_arg, LivingEntity var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        ItemStack mainHandItem = ((LocalPlayer)obj3).getMainHandItem();
        if (!canMissImpl(obj2, obj3)) {
            return false;
        }

        if (((LocalPlayer)obj3).isHandsBusy()) {
            return false;
        }

        if (((LocalPlayer)obj3).isSprinting()) {
            return false;
        }

        if (runStep156(obj3)) {
            return false;
        }

        if (!runStep375(obj, obj2, obj3, obj4, false, 0, true)) {
            return false;
        }

        if (runStep217(obj, obj3, obj4)) {
            return false;
        }

        double obj5 = ((LocalPlayer)obj3).blockInteractionRange();
        HitResult hitResult = ((LocalPlayer)obj3).pick(obj5, 1.0F, false);
        boolean flag = hitResult instanceof BlockHitResult;
        if (flag) {
            BlockHitResult obj6 = (BlockHitResult)hitResult;
            Type type = hitResult.getType();
            Type block = Type.BLOCK;
            if (type == block) {
                Level obj7 = ((LocalPlayer)obj3).level();
                BlockPos blockPos = obj6.getBlockPos();
                if (!obj7.getBlockState(blockPos).isAir()) {
                    MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                    BlockPos blockPos2 = obj6.getBlockPos();
                    Direction direction = obj6.getDirection();
                    gameMode.startDestroyBlock(blockPos2, direction);
                }
            }
        }

        ((LocalPlayer)obj3).resetAttackStrengthTicker();
        Object obj8 = ((ChoiceSetting)AttackAuraModule.resolveObject426(obj)).getValue();
        boolean flag2 = "SpookyTime".equals(obj8);
        CombatAttackCooldown.onAttack((LocalPlayer)obj3, mainHandItem, flag2);
        InteractionHand mainHand = InteractionHand.MAIN_HAND;
        SwingAnimation attackAnimation = mainHandItem.getAttackAnimation();
        ((LocalPlayer)obj3).swing(mainHand, attackAnimation, false);
        ClientPacketListener connection = ((LocalPlayer)obj3).connection;
        ServerboundPunchPacket instance = ServerboundPunchPacket.INSTANCE;
        connection.send(instance);
        return true;
        }

    public static boolean canMiss(Minecraft mc, LocalPlayer player) {
        return canMissImpl(mc, player);
    }

    public static boolean check90(AttackAuraModule var0_arg, Minecraft var1_arg, LocalPlayer var2_arg, LivingEntity var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = ((BooleanSetting)AttackAuraModule.resolveObject342(obj)).getValue();
        if (!(Boolean)obj5) {
            return false;
        }

        if (!BlockingDisableAttack.check87((LocalPlayer)obj3, (LivingEntity)obj4)) {
            return false;
        }

        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<ClickActionModule> clazz = ClickActionModule.class;
        ClickActionModule clickActionModule = (ClickActionModule)instance.getByClass(clazz);
        ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz2 = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance2.getByClass(clazz2);
        if (clickActionModule != null && ClickActionModule.runStep208(clickActionModule)) {
            return false;
        }

        if (inventoryMoveModule != null && InventoryMoveModule.runStep384(inventoryMoveModule)) {
            return false;
        }

        if (((Minecraft)obj2).level == null) {
            return false;
        }

        if (((LivingEntity)obj4).isRemoved()) {
            return false;
        }

        if (!((LivingEntity)obj4).isAlive()) {
            return false;
        }

        if (!((LivingEntity)obj4).isAttackable()) {
            return false;
        }

        if (((LivingEntity)obj4).skipAttackInteraction((Entity)obj3)) {
            return false;
        }

        if (!CombatItemUseRules.canAttackWhileUsing((AttackAuraModule)obj, (LocalPlayer)obj3)) {
            return false;
        }

        Object obj6 = ((SliderSetting)AttackAuraModule.resolveObject110(obj)).getValue();
        double d = ((Integer)obj6).intValue() / 10.0;
        Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
        AABB box = BackTrackModule.resolveAABB((LivingEntity)obj4);
        double d2 = BackTrackGeometry.distanceToBoxSqr(eyePosition, box);
        double d3 = d * d;
        int i = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : -1) : 0;
        if (i > 0) {
            return false;
        }

        if (!AuraWallChecks.canAttack((AttackAuraModule)obj, (LocalPlayer)obj3, (LivingEntity)obj4)) {
            return false;
        }

        if (!runStep94(obj, obj3, obj4, d)) {
            return false;
        }

        if (!BlockingDisableAttack.hit((Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj4)) {
            return false;
        }

        ItemStack mainHandItem = ((LocalPlayer)obj3).getMainHandItem();
        Object obj7 = ((ChoiceSetting)AttackAuraModule.resolveObject426(obj)).getValue();
        boolean flag = "SpookyTime".equals(obj7);
        CombatAttackCooldown.onAttack((LocalPlayer)obj3, mainHandItem, flag);
        AuraWallChecks.updateObstructionCooldown((AttackAuraModule)obj, (LocalPlayer)obj3, (LivingEntity)obj4);
        return true;
        }

    public static boolean canMissImpl(Object obj, Object obj2) {
        if (((Minecraft)obj).gameMode == null) {
            return false;
        }

        if (!((Minecraft)obj).gameMode.hasMissTime()) {
            return false;
        }

        ItemStack mainHandItem = ((LocalPlayer)obj2).getMainHandItem();
        Item mace = Items.MACE;
        return !mainHandItem.is(mace);
    }

    public static boolean canPrepareAttackImpl(Object obj, Object obj2, Object obj3, Object obj4, int i) {
        return runStep375(obj, obj2, obj3, obj4, true, i, true);
    }

    public static void resetImpl() {
        CombatAttackCooldown.reset();
    }

    public static boolean runStep231(Object obj, Object obj2, Object obj3, Object obj4) {
        return canPrepareAttackImpl(obj, obj2, obj3, obj4, 0);
    }

    public static boolean runStep217(Object obj, Object obj2, Object obj3) {
        Object obj4 = ((SliderSetting)AttackAuraModule.resolveObject110(obj)).getValue();
        double d = ((Integer)obj4).intValue() / 10.0;
        return runStep94(obj, obj2, obj3, d);
    }

    public static boolean runStep156(Object obj) {
        return ((LocalPlayerAccessor1)obj).veylance$lastSentSprinting();
    }

    public static boolean runStep94(Object obj, Object obj2, Object obj3, double d) {
        Vec3 viewVector = ((LocalPlayer)obj2).getViewVector(1.0F);
        return runStep378(obj, obj2, obj3, d, viewVector);
    }

    public static boolean runStep375(Object obj, Object obj2, Object obj3, Object obj4, boolean flag, int i, boolean flag2) {
        boolean obj5 = flag;
        int i2 = i;
        boolean flag3 = flag2;
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<ClickActionModule> clazz = ClickActionModule.class;
        ClickActionModule clickActionModule = (ClickActionModule)instance.getByClass(clazz);
        ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz2 = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance2.getByClass(clazz2);
        if (clickActionModule != null && ClickActionModule.runStep208(clickActionModule)) {
            return false;
        }

        if (inventoryMoveModule != null && InventoryMoveModule.runStep384(inventoryMoveModule)) {
            return false;
        }

        if (((Minecraft)obj2).level != null
            && ((Minecraft)obj2).gameMode != null
            && obj4 != null
            && !((LivingEntity)obj4).isRemoved()
            && ((LivingEntity)obj4).isAlive()
            && ((LivingEntity)obj4).isAttackable()
            && !((LivingEntity)obj4).skipAttackInteraction((Entity)obj3)
            && CombatItemUseRules.canAttackWhileUsing((AttackAuraModule)obj, (LocalPlayer)obj3)) {
            ItemStack mainHandItem = ((LocalPlayer)obj3).getMainHandItem();
            Object obj6 = ((SliderSetting)AttackAuraModule.resolveObject110(obj)).getValue();
            double d = ((Integer)obj6).intValue() / 10.0;
            Object obj7 = ((ChoiceSetting)AttackAuraModule.resolveObject426(obj)).getValue();
            boolean flag4 = "SpookyTime".equals(obj7);
            if (!CombatAttackCooldown.ready((LocalPlayer)obj3, mainHandItem, i, flag4)) {
                return false;
            }

            if (mainHandItem.is(Items.MACE) && !ru.veylance.client.module.combat.MaceHelperModule.canAttack(
                (LocalPlayer)obj3, (LivingEntity)obj4, i, flag4)) return false;

            FeatureFlagSet obj8 = ((Minecraft)obj2).level.enabledFeatures();
            if (!mainHandItem.isItemEnabled(obj8)) {
                return false;
            }

            if (flag3) {
                i2 = 0;
            }

            if (((LocalPlayer)obj3).cannotAttackWithItem(mainHandItem, i2)) {
                return false;
            }

            DataComponentType piercingWeapon = DataComponents.PIERCING_WEAPON;
            if (mainHandItem.has(piercingWeapon)) {
                return false;
            }

            if (flag3) {
                if (obj5) {
                    if (!CriticalHitTiming.check103((AttackAuraModule)obj, (Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj4)) {
                        return false;
                    }
                } else if (!CriticalHitTiming.check102((AttackAuraModule)obj, (Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj4)) {
                    return false;
                }
            }

            Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
            AABB box = BackTrackModule.resolveAABB((LivingEntity)obj4);
            double d2 = BackTrackGeometry.distanceToBoxSqr(eyePosition, box);
            double d3 = d * d;
            int i3 = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : -1) : 0;
            return i3 > 0 ? false : AuraWallChecks.canAttack((AttackAuraModule)obj, (LocalPlayer)obj3, (LivingEntity)obj4);
        } else {
            return false;
        }
    }

    public static boolean runStep378(Object obj, Object obj2, Object obj3, double d, Object obj4) {
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition(1.0F);
        Vec3 vec = ((Vec3)obj4).scale(d);
        Vec3 vec2 = eyePosition.add(vec);
        AABB box = BackTrackModule.resolveAABB((LivingEntity)obj3);
        double pickRadius = ((LivingEntity)obj3).getPickRadius();
        AABB box2 = box.inflate(pickRadius);
        boolean flag = box2.contains(eyePosition);
        Vec3 vec3;
        if (flag) {
            vec3 = eyePosition;
        } else {
            Object obj5 = box2.clip(eyePosition, vec2).orElse(null);
            vec3 = (Vec3)obj5;
        }

        if (vec3 == null) {
            return false;
        }

        Level obj6 = ((LocalPlayer)obj2).level();
        Block outline = Block.OUTLINE;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext(eyePosition, vec2, outline, none, (Entity)obj2);
        BlockHitResult blockHitResult = obj6.clip(clipContext);
        Type type = blockHitResult.getType();
        Type miss = Type.MISS;
        if (type != miss) {
            Vec3 location = blockHitResult.getLocation();
            double d2 = eyePosition.distanceToSqr(location);
            double d3 = eyePosition.distanceToSqr(vec3);
            int i = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : -1) : 0;
            if (i < 0) {
                return AuraWallChecks.canTrace((AttackAuraModule)obj, (LocalPlayer)obj2, eyePosition, vec3);
            }
        }

        return true;
    }
}
