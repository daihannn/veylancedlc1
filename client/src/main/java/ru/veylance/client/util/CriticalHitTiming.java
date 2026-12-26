package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class CriticalHitTiming {
    private static final Object state228;
    private static double coord108;
    private static final int count533 = 2;

    private CriticalHitTiming() {
    }

    public static boolean canCriticalNow(LocalPlayer player) {
        return player.fallDistance>0 && player.getDeltaMovement().y<0 && !player.onGround()
            && !player.onClimbable() && !player.isInWater() && !player.isPassenger()
            && !player.isMobilityRestricted() && !player.hasEffect(MobEffects.BLINDNESS);
    }

    public static boolean smartGroundAttackAllowed(Minecraft mc,LocalPlayer player) {
        boolean jumping=mc.options.keyJump.isDown()||player.input.keyPresses.jump();
        boolean cannotCrit=player.isInWater()||player.onClimbable()||player.isPassenger()
            ||player.isMobilityRestricted()||player.hasEffect(MobEffects.BLINDNESS);
        return cannotCrit || player.onGround()&&!jumping;
    }

    public static boolean check102(AttackAuraModule var0_arg, Minecraft var1_arg, LocalPlayer var2_arg, LivingEntity var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        return runStep259(obj, obj2, obj3, obj4, false);
        }

    public static boolean check103(AttackAuraModule var0_arg, Minecraft var1_arg, LocalPlayer var2_arg, LivingEntity var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        return runStep259(obj, obj2, obj3, obj4, true);
        }

    public static int ticksUntilCritical(AttackAuraModule var0_arg, Minecraft var1_arg, LocalPlayer var2_arg, int i) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = obj3;
        int i2 = i;
        Object obj5 = ((BooleanSetting)AttackAuraModule.resolveObject495(obj)).getValue();
        if ((Boolean)obj5 && !((LocalPlayer)obj3).isInWater() && !evalCheck359(obj3) && !runStep290(obj3)) {
            boolean obj6;
            if (!((Minecraft)obj2).options.keyJump.isDown() && !((LocalPlayer)obj3).input.keyPresses.jump()) {
                obj6 = false;
            } else {
                obj6 = true;
            }

            Object obj7 = ((BooleanSetting)AttackAuraModule.resolveObject206(obj)).getValue();
            if ((Boolean)obj7 && ((LocalPlayer)obj3).onGround() && !obj6) {
                return 0;
            }

            if (!((LocalPlayer)obj3).onClimbable() && !((LocalPlayer)obj3).isMobilityRestricted() && !((LocalPlayer)obj3).isPassenger()) {
                int obj8;
                for (obj8 = 0; obj8 < i2; obj8++) {
                    float obj9 = obj8 + 0.5F;
                    float attackStrengthScale = ((LocalPlayer)obj4).getAttackStrengthScale(obj9);
                    int i3 = attackStrengthScale != 0.9F
                        ? (!Float.isNaN(attackStrengthScale) && !Float.isNaN(0.9F) ? Float.compare(attackStrengthScale, 0.9F) : 1)
                        : 0;
                    if (i3 > 0) {
                        break;
                    }
                }

                int obj11;
                label138: {
                    boolean obj10 = CombatMovementOverrides.isActive((LocalPlayer)obj4);
                    label87:
                    if (!obj10) {
                        if (!((LocalPlayer)obj4).onGround()) {
                            double fallDistance = ((LocalPlayer)obj4).fallDistance;
                            double d = calcScalar23(obj, obj4);
                            int i4 = fallDistance != d
                                ? (!Double.isNaN(fallDistance) && !Double.isNaN(d) ? Double.compare(fallDistance, d) : -1)
                                : 0;
                            if (i4 > 0) {
                                break label87;
                            }
                        }

                        if (((LocalPlayer)obj4).onGround() && !obj6) {
                            obj11 = i2;
                            break label138;
                        }

                        boolean obj12 = ((LocalPlayer)obj4).onGround();
                        double d2;
                        if (obj12) {
                            Holder jumpStrength = Attributes.JUMP_STRENGTH;
                            double attributeValue = ((LocalPlayer)obj4).getAttributeValue(jumpStrength);
                            double jumpBoostPower = ((LocalPlayer)obj4).getJumpBoostPower();
                            d2 = attributeValue + jumpBoostPower;
                        } else {
                            d2 = ((LocalPlayer)obj4).getDeltaMovement().y;
                        }

                        double gravity = ((LocalPlayer)obj4).getGravity();
                        obj11 = 1;

                        while (true) {
                            int obj13 = d2 != 0.0 ? (!Double.isNaN(d2) && !Double.isNaN(0.0) ? Double.compare(d2, 0.0) : -1) : 0;
                            if (obj13 < 0 || obj11 >= i2) {
                                break label138;
                            }

                            d2 = (d2 - gravity) * 0.98;
                            obj11++;
                        }
                    }

                    obj11 = 0;
                }

                int obj14 = Math.max(obj8, obj11);
                return Math.min(i2, obj14);
            } else {
                return i;
            }
        } else {
            return 0;
        }
        }

    public static boolean shouldDelayCeilingJump(AttackAuraModule var0_arg, LocalPlayer var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = ((BooleanSetting)AttackAuraModule.resolveObject495(obj)).getValue();
        if (!(Boolean)obj3) {
            return false;
        }

        if (!((LocalPlayer)obj2).onGround()) {
            return false;
        }

        if (!((LocalPlayer)obj2).input.keyPresses.jump()) {
            return false;
        }

        if (((LocalPlayer)obj2).isInWater()) {
            return false;
        }

        if (((LocalPlayer)obj2).onClimbable()) {
            return false;
        }

        if (((LocalPlayer)obj2).isPassenger()) {
            return false;
        }

        if (((LocalPlayer)obj2).isMobilityRestricted()) {
            return false;
        }

        if (runStep290(obj2)) {
            return false;
        }

        ItemStack mainHandItem = ((LocalPlayer)obj2).getMainHandItem();
        Item mace = Items.MACE;
        if (mainHandItem.is(mace)) {
            return false;
        }

        if (evalCheck359(obj2)) {
            return false;
        }

        if (!hasLowCeilingImpl(obj2)) {
            return false;
        }

        float attackStrengthScale = ((LocalPlayer)obj2).getAttackStrengthScale(2.5F);
        int i = attackStrengthScale != 0.9F ? (!Float.isNaN(attackStrengthScale) && !Float.isNaN(0.9F) ? Float.compare(attackStrengthScale, 0.9F) : 1) : 0;
        if (i <= 0) {
            return true;
        }

        ItemStack mainHandItem2 = ((LocalPlayer)obj2).getMainHandItem();
        Object obj4 = ((ChoiceSetting)AttackAuraModule.resolveObject426(obj)).getValue();
        boolean flag = "SpookyTime".equals(obj4);
        return !CombatAttackCooldown.ready((LocalPlayer)obj2, mainHandItem2, 2, flag);
        }

    public static boolean hasLowCeiling(LocalPlayer player) {
        return hasLowCeilingImpl(player);
    }

    public static boolean hasMatch12(LocalPlayer var0_arg, LivingEntity var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return runStep23(obj, obj2, false, 0.0);
        }

    public static boolean hasMatch11(LocalPlayer player) {
        return runStep290(player);
    }

    public static boolean hasLowCeilingImpl(Object obj) {
        AABB obj2 = ((LocalPlayer)obj).getBoundingBox().deflate(0.001, 0.0, 0.001);
        double minX = obj2.minX;
        double maxY = obj2.maxY;
        double minZ = obj2.minZ;
        double maxX = obj2.maxX;
        double d = obj2.maxY + 0.42;
        double maxZ = obj2.maxZ;
        AABB aabb = new AABB(minX, maxY, minZ, maxX, d, maxZ);
        boolean flag = ((LocalPlayer)obj).level().noCollision((Entity)obj, aabb);
        return !flag;
    }

    public static boolean runStep290(Object obj) {
        Holder blindness = MobEffects.BLINDNESS;
        if (((LocalPlayer)obj).hasEffect(blindness)) {
            return true;
        }

        Holder slowFalling = MobEffects.SLOW_FALLING;
        if (((LocalPlayer)obj).hasEffect(slowFalling)) {
            return true;
        }

        Holder levitation = MobEffects.LEVITATION;
        return ((LocalPlayer)obj).hasEffect(levitation);
    }

    public static boolean runStep23(Object obj, Object obj2, boolean flag, double d) {
        float attackStrengthScale = ((LocalPlayer)obj).getAttackStrengthScale(0.5F);
        int i = attackStrengthScale != 0.9F ? (!Float.isNaN(attackStrengthScale) && !Float.isNaN(0.9F) ? Float.compare(attackStrengthScale, 0.9F) : -1) : 0;
        return i > 0 && evalCheck148(obj, obj2, flag, d);
    }

    public static double calcScalar23(Object obj, Object obj2) {
        Object obj3 = ((ChoiceSetting)AttackAuraModule.resolveObject426(obj)).getValue();
        if (!"SpookyTime".equals(obj3)) {
            return 0.0;
        }

        if (((LocalPlayer)obj2).onGround()) {
            double obj4 = calcScalar93();
            coord108 = obj4;
        }

        return coord108;
    }

    public static double calcScalar93() {
        double obj = ((Random)state228).nextDouble() * 0.38;
        return 0.03 + obj;
    }

    public static boolean runStep259(Object obj, Object obj2, Object obj3, Object obj4, boolean flag) {
        if (((LocalPlayer)obj3).getMainHandItem().is(Items.MACE)) {
            return MacePhysics.canSmash((LocalPlayer)obj3)
                && MacePhysics.inSmashWindow((LocalPlayer)obj3, (LivingEntity)obj4, 0);
        }

        Object obj5 = ((BooleanSetting)AttackAuraModule.resolveObject495(obj)).getValue();
        if (!(Boolean)obj5) {
            return true;
        }

        if((Boolean)((BooleanSetting)AttackAuraModule.resolveObject206(obj)).getValue()) {
            LocalPlayer player=(LocalPlayer)obj3;
            if(player.getAttackStrengthScale(0F)<.9F)return false;
            return smartGroundAttackAllowed((Minecraft)obj2,player)
                || canCriticalNow(player) && (flag || !player.isSprinting());
        }

        if (((LocalPlayer)obj3).isInWater()) {
            return true;
        }

        if (evalCheck359(obj3)) {
            return true;
        }

        if (runStep290(obj3)) {
            return true;
        }

        Object obj6 = ((BooleanSetting)AttackAuraModule.resolveObject206(obj)).getValue();
        if ((Boolean)obj6 && ((LocalPlayer)obj3).onGround() && !((Minecraft)obj2).options.keyJump.isDown() && !((LocalPlayer)obj3).input.keyPresses.jump()) {
            return true;
        }

        ItemStack mainHandItem = ((LocalPlayer)obj3).getMainHandItem();
        Item mace = Items.MACE;
        if (!mainHandItem.is(mace)) {
            boolean lowCeiling = hasLowCeilingImpl(obj3);
            double d;
            if (lowCeiling) {
                d = 0.0;
            } else {
                d = calcScalar23(obj, obj3);
            }

            return runStep23(obj3, obj4, flag, d);
        } else {
            return MaceItem.canSmashAttack((LivingEntity)obj3) && evalCheck148(obj3, obj4, flag, 0.0);
        }
    }

    public static boolean evalCheck359(Object obj) {
        Object obj2 = obj;
        AABB boundingBox = ((LocalPlayer)obj).getBoundingBox();
        int i = (int)Math.floor(boundingBox.minX);
        int i2 = (int)Math.floor(Math.nextDown(boundingBox.maxX));
        int i3 = (int)Math.floor(boundingBox.minY);
        int i4 = (int)Math.floor(Math.nextDown(boundingBox.maxY));
        int i5 = (int)Math.floor(boundingBox.minZ);
        double d = Math.floor(Math.nextDown(boundingBox.maxZ));
        int i6 = (int)d;

        while (i <= i2) {
            for (int i7 = i3; i7 <= i4; i7++) {
                for (int i8 = i5; i8 <= i6; i8++) {
                    BlockPos blockPos = new BlockPos(i, i7, i8);
                    BlockState blockState = ((LocalPlayer)obj2).level().getBlockState(blockPos);
                    Block cobweb = Blocks.COBWEB;
                    if (blockState.is(cobweb)) {
                        Level obj3 = ((LocalPlayer)obj2).level();
                        VoxelShape shape = blockState.getShape(obj3, blockPos);
                        if (!shape.isEmpty()) {
                            AABB obj4 = shape.bounds();
                            double d2 = i;
                            double d3 = i7;
                            double d4 = i8;
                            AABB box = obj4.move(d2, d3, d4);
                            if (boundingBox.intersects(box)) {
                                return true;
                            }
                        }
                    }
                }
            }

            i++;
        }

        return false;
    }

    public static boolean evalCheck148(Object obj, Object obj2, boolean flag, double d) {
        boolean obj3 = flag;
        if (obj2 == null) {
            return false;
        } else {
            double fallDistance = ((LocalPlayer)obj).fallDistance;
            int i = fallDistance != d ? (!Double.isNaN(fallDistance) && !Double.isNaN(d) ? Double.compare(fallDistance, d) : -1) : 0;
            if (i <= 0 && !CombatMovementOverrides.isActive((LocalPlayer)obj)) {
                return false;
            } else if (((LocalPlayer)obj).onGround()) {
                return false;
            } else if (((LocalPlayer)obj).onClimbable()) {
                return false;
            } else if (((LocalPlayer)obj).isInWater()) {
                return false;
            } else if (((LocalPlayer)obj).isMobilityRestricted()) {
                return false;
            } else if (((LocalPlayer)obj).isPassenger()) {
                return false;
            } else {
                return obj3 ? true : !((LocalPlayer)obj).isSprinting();
            }
        }
    }

    static {
        Random random = new Random();
        state228 = random;
        double d = calcScalar93();
        coord108 = d;
    }
}
