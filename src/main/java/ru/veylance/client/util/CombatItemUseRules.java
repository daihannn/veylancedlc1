package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.BooleanSetting;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.EnderEyeItem;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.SpyglassItem;
import net.minecraft.world.item.TridentItem;

public final class CombatItemUseRules {
    private CombatItemUseRules() {
    }

    public static boolean isEatingOrDrinking(LocalPlayer player) {
        return isEatingOrDrinkingImpl(player);
    }

    public static boolean canAttackWhileUsing(AttackAuraModule aura_arg, LocalPlayer player_arg) {
        Object aura = aura_arg;
        Object player = player_arg;
        if (!((LocalPlayer)player).isUsingItem()) {
            return true;
        } else if (isEatingOrDrinkingImpl(player)) {
            Object obj = ((BooleanSetting)AttackAuraModule.resolveObject213(aura)).getValue();
            boolean flag = (Boolean)obj;
            return !flag;
        } else {
            boolean blocksAttackAnimationResult = blocksAttackAnimationImpl(((LocalPlayer)player).getUseItem().getUseAnimation());
            return !blocksAttackAnimationResult;
        }
        }

    public static boolean requiresUsePriority(ItemStack stack_arg) {
        Object stack = stack_arg;
        if (((ItemStack)stack).isEmpty()) {
            return false;
        }

        Item fireworkRocket = Items.FIREWORK_ROCKET;
        if (((ItemStack)stack).is(fireworkRocket)) {
            return false;
        }

        Item item = ((ItemStack)stack).getItem();
        boolean flag = item instanceof ProjectileItem;
        if (flag) {
            return true;
        }

        boolean obj = item instanceof ProjectileWeaponItem;
        if (obj) {
            return true;
        }

        boolean obj2 = item instanceof EnderpearlItem;
        if (obj2) {
            return true;
        }

        boolean obj3 = item instanceof FishingRodItem;
        if (obj3) {
            return true;
        }

        boolean obj4 = item instanceof TridentItem;
        if (obj4) {
            return true;
        }

        boolean obj5 = item instanceof BucketItem;
        if (obj5) {
            return true;
        }

        boolean obj6 = item instanceof BoatItem;
        if (obj6) {
            return true;
        }

        boolean obj7 = item instanceof EnderEyeItem;
        if (obj7) {
            return true;
        }

        boolean obj8 = item instanceof SpyglassItem;
        if (obj8) {
            return true;
        }

        boolean obj9 = item instanceof BrushItem;
        if (obj9) {
            return true;
        }

        DataComponentType kineticWeapon = DataComponents.KINETIC_WEAPON;
        if (((ItemStack)stack).has(kineticWeapon)) {
            return true;
        }

        DataComponentType piercingWeapon = DataComponents.PIERCING_WEAPON;
        return ((ItemStack)stack).has(piercingWeapon);
        }

    public static boolean isEatingOrDrinkingImpl(Object player) {
        if (!((LocalPlayer)player).isUsingItem()) {
            return false;
        }

        ItemUseAnimation useAnimation = ((LocalPlayer)player).getUseItem().getUseAnimation();
        ItemUseAnimation eat = ItemUseAnimation.EAT;
        if (useAnimation == eat) {
            return true;
        }

        ItemUseAnimation drink = ItemUseAnimation.DRINK;
        return useAnimation == drink;
    }

    public static boolean blocksAttackAnimationImpl(Object animation) {
        int[] caseByUseAnimation = ItemUseAnimationSwitch.CASE_BY_USE_ANIMATION;
        int i = ((ItemUseAnimation)animation).ordinal();
        int i2 = caseByUseAnimation[i];

        return switch (i2) {
            case 1, 2, 3, 4, 5, 6 -> true;
            default -> false;
        };
    }

    public static boolean holdsUsePriorityItemImpl(Object player) {
        return requiresUsePriority(((LocalPlayer)player).getMainHandItem()) || requiresUsePriority(((LocalPlayer)player).getOffhandItem());
    }
}
