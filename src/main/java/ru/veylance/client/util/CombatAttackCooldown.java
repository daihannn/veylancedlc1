package ru.veylance.client.util;
import ru.veylance.client.module.combat.MaceHelperModule;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.level.Level;

public final class CombatAttackCooldown {
    private static long lastTimedAttackNanos;
    private static Object player;
    private static Object level;
    private static Object heldItem;
    private static int selectedSlot = -1;
    private static float swordCooldownThreshold;
    private static boolean maceAttackUsed;
    private static int elapsedTicks;
    private static int lastObservedTick = -1;
    private static int nextAttackTick;
    private static Object tickPlayer;

    private CombatAttackCooldown() {
    }

    public static void update(LocalPlayer player) {
        updateImpl(player);
    }

    public static boolean ready(LocalPlayer player, ItemStack stack, int lookaheadTicks, boolean enforceInterval) {
        return readyImpl(player, stack, lookaheadTicks, enforceInterval);
    }

    public static void onAttack(LocalPlayer player, ItemStack stack, boolean timed) {
        onAttackImpl(player, stack, timed);
    }

    public static void reset() {
        resetImpl();
    }

    public static boolean readyImpl(Object obj, Object stack, int lookaheadTicks, boolean enforceInterval) {
        boolean obj2 = enforceInterval;
        updateImpl(obj);
        if (obj2 && Long.compare(CombatAttackCooldown.lastTimedAttackNanos, 0L) != 0) {
            long obj3 = System.nanoTime();
            long lastTimedAttackNanos = CombatAttackCooldown.lastTimedAttackNanos;
            long l = (obj3 - lastTimedAttackNanos) / 1000000L;
            long l2 = lookaheadTicks * 50L;
            long l3 = l + l2;
            long l4 = CombatAttackIntervals.currentMillis();
            if (Long.compare(l3, l4) < 0) {
                return false;
            }
        }

        if (((LocalPlayer)obj).isInWater()) {
            float obj4 = lookaheadTicks;
            float attackStrengthScale = ((LocalPlayer)obj).getAttackStrengthScale(obj4);
            int i = attackStrengthScale != 1.0F
                ? (!Float.isNaN(attackStrengthScale) && !Float.isNaN(1.0F) ? Float.compare(attackStrengthScale, 1.0F) : -1)
                : 0;
            return i >= 0;
        }

        Item mace = Items.MACE;
        if (((ItemStack)stack).is(mace)) {
            if (maceAttackUsed) {
                return false;
            } else if (((LocalPlayer)obj).onGround()) {
                return false;
            } else {
                double y = ((LocalPlayer)obj).getDeltaMovement().y;
                int i2 = y != 0.0 ? (!Double.isNaN(y) && !Double.isNaN(0.0) ? Double.compare(y, 0.0) : 1) : 0;
                if (i2 >= 0 && !CombatMovementOverrides.isActive((LocalPlayer)obj)) {
                    return false;
                } else {
                    return !MaceItem.canSmashAttack((LivingEntity)obj) ? false : MaceHelperModule.isValid5((LocalPlayer)obj, lookaheadTicks);
                }
            }
        } else {
            int obj5 = elapsedTicks + lookaheadTicks;
            int nextAttackTick = CombatAttackCooldown.nextAttackTick;
            if (obj5 < nextAttackTick) {
                return false;
            }

            TagKey swords = ItemTags.SWORDS;
            boolean flag = ((ItemStack)stack).is(swords);
            float f;
            if (flag) {
                f = swordCooldownThreshold;
            } else {
                f = 1.0F;
            }

            float obj6 = lookaheadTicks;
            float attackStrengthScale2 = ((LocalPlayer)obj).getAttackStrengthScale(obj6);
            int i3 = attackStrengthScale2 != f
                ? (!Float.isNaN(attackStrengthScale2) && !Float.isNaN(f) ? Float.compare(attackStrengthScale2, f) : -1)
                : 0;
            return i3 >= 0;
        }
    }

    public static void resetImpl() {
        lastTimedAttackNanos = 0L;
        CombatAttackIntervals.reset();
        player = null;
        level = null;
        heldItem = null;
        selectedSlot = -1;
        maceAttackUsed = false;
        float swordCooldownThreshold = sampleSwordThresholdImpl();
        CombatAttackCooldown.swordCooldownThreshold = swordCooldownThreshold;
        nextAttackTick = 0;
    }

    public static void updateImpl(Object obj) {
        if (tickPlayer != obj) {
            tickPlayer = obj;
            CombatAttackCooldown.lastObservedTick = -1;
        }

        int tickCount = ((LocalPlayer)obj).tickCount;
        int lastObservedTick = CombatAttackCooldown.lastObservedTick;
        if (tickCount != lastObservedTick) {
            int tickCount2 = ((LocalPlayer)obj).tickCount;
            CombatAttackCooldown.lastObservedTick = tickCount2;
            int elapsedTicks = CombatAttackCooldown.elapsedTicks + 1;
            CombatAttackCooldown.elapsedTicks = elapsedTicks;
        }

        Item heldItem;
        int selectedSlot;
        label47: {
            heldItem = ((LocalPlayer)obj).getMainHandItem().getItem();
            selectedSlot = ((LocalPlayer)obj).getInventory().getSelectedSlot();
            if (player == obj) {
                Object level = CombatAttackCooldown.level;
                Level level3 = ((LocalPlayer)obj).level();
                if (level == level3) {
                    break label47;
                }
            }

            resetImpl();
            player = obj;
            Level level2 = ((LocalPlayer)obj).level();
            CombatAttackCooldown.level = level2;
        }

        if (CombatAttackCooldown.heldItem != heldItem || CombatAttackCooldown.selectedSlot != selectedSlot) {
            float swordCooldownThreshold = sampleSwordThresholdImpl();
            CombatAttackCooldown.swordCooldownThreshold = swordCooldownThreshold;
            CombatAttackCooldown.heldItem = heldItem;
            CombatAttackCooldown.selectedSlot = selectedSlot;
        }

        if (!((LocalPlayer)obj).isInWater() && !((LocalPlayer)obj).onGround()) {
            double y = ((LocalPlayer)obj).getDeltaMovement().y;
            int i = y != 0.0 ? (!Double.isNaN(y) && !Double.isNaN(0.0) ? Double.compare(y, 0.0) : -1) : 0;
            if (i < 0) {
                return;
            }
        }

        maceAttackUsed = false;
    }

    public static void onAttackImpl(Object obj, Object stack, boolean timed) {
        if (timed) {
            long lastTimedAttackNanos = System.nanoTime();
            CombatAttackCooldown.lastTimedAttackNanos = lastTimedAttackNanos;
            CombatAttackIntervals.advance();
        }

        Item mace = Items.MACE;
        if (((ItemStack)stack).is(mace) && !((LocalPlayer)obj).isInWater()) {
            maceAttackUsed = true;
        }

        TagKey swords = ItemTags.SWORDS;
        if (((ItemStack)stack).is(swords)) {
            float swordCooldownThreshold = sampleSwordThresholdImpl();
            CombatAttackCooldown.swordCooldownThreshold = swordCooldownThreshold;
        }

        int elapsedTicks = CombatAttackCooldown.elapsedTicks;
        int i = ThreadLocalRandom.current().nextInt(0, 4);
        int nextAttackTick = elapsedTicks + i;
        CombatAttackCooldown.nextAttackTick = nextAttackTick;
    }

    public static float sampleSwordThresholdImpl() {
        return ThreadLocalRandom.current().nextFloat(0.72F, 0.92F);
    }

    static {
        float swordCooldownThreshold = sampleSwordThresholdImpl();
        CombatAttackCooldown.swordCooldownThreshold = swordCooldownThreshold;
    }
}
