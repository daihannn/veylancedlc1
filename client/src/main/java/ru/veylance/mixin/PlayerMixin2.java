package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import ru.veylance.client.util.FakePlayerEntity;

@Mixin(Player.class)
public abstract class PlayerMixin2 {
    @WrapOperation(
        method = "attack",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getAttributeValue(Lnet/minecraft/core/Holder;)D")
    )
    private double h6820d(Player player2, Holder<Attribute> holder, Operation<Double> op, @Local(argsOnly = true) Entity entity2) {
        return entity2 instanceof FakePlayerEntity fakePlayerEntity2 && holder.equals(Attributes.ATTACK_DAMAGE) ? fakePlayerEntity2.attackDamage(player2) : op.call(player2, holder);
    }

    @WrapOperation(
        method = "attack",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;getEnchantedDamage(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)F"
        )
    )
    private float h503c1(Player player, Entity entity, float f, DamageSource damageSource, Operation<Float> operation) {
        float obj;
        if (entity instanceof FakePlayerEntity) {
            obj = ((FakePlayerEntity)entity).compute172(player, f);
        } else {
            obj = operation.call(player, entity, f, damageSource);
        }

        return obj;
    }

    @WrapOperation(
        method = "attack",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/Item;getAttackDamageBonus(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)F"
        )
    )
    private float h6176f(Item item, Entity entity, float f, DamageSource damageSource, Operation<Float> operation) {
        float obj = operation.call(item, entity, f, damageSource);
        float f2;
        if (entity instanceof FakePlayerEntity fakePlayerEntity) {
            f2 = obj + fakePlayerEntity.compute173((Player)(Object)this, item);
        } else {
            f2 = obj;
        }

        return f2;
    }

    @WrapOperation(
        method = "attack",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z")
    )
    private boolean h11959(Entity entity, DamageSource damageSource, float f, Operation<Boolean> operation) {
        boolean obj;
        if (entity instanceof FakePlayerEntity) {
            obj = ((FakePlayerEntity)entity).check155(damageSource, f);
        } else {
            obj = operation.call(entity, damageSource, f);
        }

        return obj;
    }

    @ModifyArg(
        method = "playServerSideSound",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"
        ),
        index = 0
    )
    private Entity h24cc3(Entity entity) {
        return FakePlayerEntity.check156() ? (Entity)(Object)this : entity;
    }
}
