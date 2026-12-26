package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.module.combat.BackTrackModule;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin8 {
    @Redirect(
        method = "pick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;raycastHitResult(FLnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/phys/HitResult;"
        )
    )
    private HitResult hb0913(LocalPlayer player, float f, Entity entity) {
        float[] obj = entity == player ? serverLook(player) : null;
        if (obj == null) {
            return player.raycastHitResult(f, entity);
        }

        float yRot = player.getYRot();
        float xRot = player.getXRot();
        float yRotO = player.yRotO;
        float xRotO = player.xRotO;

        HitResult hitResult;
        try {
            player.setYRot(obj[0]);
            player.setXRot(obj[1]);
            player.yRotO = obj[0];
            player.xRotO = obj[1];
            hitResult = throughEntities(player, player.raycastHitResult(f, entity), f);
        } finally {
            player.setYRot(yRot);
            player.setXRot(xRot);
            player.yRotO = yRotO;
            player.xRotO = xRotO;
        }

        return hitResult;
    }

    private static HitResult throughEntities(LocalPlayer player, HitResult hitResult, float f) {
        AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
        LivingEntity living = attackAuraModule != null && attackAuraModule.isEnabled() ? attackAuraModule.resolveLivingEntity4() : null;
        if (living != null && living.isAlive() && !living.isRemoved()) {
            if (hitResult instanceof EntityHitResult && ((EntityHitResult)hitResult).getEntity() == living) {
                return hitResult;
            } else {
                Vec3 eyePosition = player.getEyePosition(f);
                double d = player.entityInteractionRange();
                Vec3 vec = eyePosition.add(player.getViewVector(f).scale(d));
                AABB box = BackTrackModule.resolveAABB(living).inflate(living.getPickRadius());
                Vec3 vec2 = box.contains(eyePosition) ? eyePosition : box.clip(eyePosition, vec).orElse(null);
                if (vec2 == null) {
                    return hitResult;
                } else {
                    return hitResult.getType() == Type.BLOCK && eyePosition.distanceToSqr(hitResult.getLocation()) < eyePosition.distanceToSqr(vec2)
                        ? hitResult
                        : new EntityHitResult(living, vec2);
                }
            }
        } else {
            return hitResult;
        }
    }

    private static float[] serverLook(LocalPlayer player) {
        Minecraft minecraft = Minecraft.getInstance();
        AutoCrystallModule autoCrystallModule = (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
        if (autoCrystallModule != null && autoCrystallModule.check72(minecraft)) {
            return new float[]{autoCrystallModule.interpolate22(1.0F), autoCrystallModule.interpolate21(1.0F)};
        }

        AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
        return attackAuraModule != null && attackAuraModule.check69() ? new float[]{attackAuraModule.compute138(), attackAuraModule.compute136()} : null;
    }
}
