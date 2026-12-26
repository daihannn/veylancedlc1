package ru.veylance.client.util;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Collision prediction ported from Recoin CombatV for Minecraft 26.3. */
public final class MacePhysics {
    private static final double DRAG = 0.9799995613681012;
    private MacePhysics() {}

    public static boolean restricted(LocalPlayer p) {
        return p.isInWater() || p.isInLava() || p.onClimbable() || p.isFallFlying()
            || p.isPassenger() || p.getAbilities().flying || p.isInPowderSnow
            || p.hasEffect(MobEffects.SLOW_FALLING) || p.hasEffect(MobEffects.LEVITATION);
    }

    public static boolean canSmash(LocalPlayer p) {
        return !p.onGround() && p.fallDistance >= 1.5 && !restricted(p);
    }

    public static boolean inSmashWindow(LocalPlayer p, LivingEntity target, int lead) {
        AABB box = target.getBoundingBox();
        double eye = p.getEyeY();
        double above = eye - Math.clamp(eye, box.minY, box.maxY);
        return above >= 0 && above < 1 || ticksToLanding(p) - lead <= 2;
    }

    public static int ticksToLanding(LocalPlayer p) {
        double gap = -Entity.collideBoundingBox(p, new Vec3(0, -64, 0),
            p.getBoundingBox(), p.level(), List.of()).y;
        if (gap >= 64) return Integer.MAX_VALUE;
        double velocity = p.getDeltaMovement().y, fallen = 0;
        for (int tick = 1; tick <= 100; tick++) {
            velocity = (velocity - .08) * .98;
            fallen -= velocity;
            if (fallen >= gap) return tick;
        }
        return Integer.MAX_VALUE;
    }

    public static Optional<Vec3> landing(LocalPlayer p) {
        if (p.onGround() || restricted(p) || p.isSwimming()) return Optional.empty();
        Level level = p.level();
        Vec3 position = p.position(), velocity = p.getDeltaMovement();
        AABB box = p.getBoundingBox();
        for (int tick = 0; tick < 400; tick++) {
            velocity = gravity(velocity);
            Vec3 moved = Entity.collideBoundingBox(p, velocity, box, level,
                level.getEntityCollisions(p, box.expandTowards(velocity)));
            if (velocity.y < 0 && moved.y > velocity.y) return Optional.of(position.add(moved));
            position = position.add(moved);
            box = box.move(moved);
            if (fluid(level, box)) return Optional.of(position);
            velocity = new Vec3(moved.x == velocity.x ? velocity.x : 0,
                moved.y == velocity.y ? velocity.y : 0, moved.z == velocity.z ? velocity.z : 0);
            if (velocity.lengthSqr() < 1.0E-7) break;
        }
        return Optional.empty();
    }

    public static boolean landingWithinTwoTicks(LocalPlayer p) {
        Vec3 velocity = p.getDeltaMovement();
        AABB box = p.getBoundingBox();
        Level level = p.level();
        for (int tick = 0; tick < 2; tick++) {
            velocity = gravity(velocity);
            Vec3 moved = Entity.collideBoundingBox(p, velocity, box, level,
                level.getEntityCollisions(p, box.expandTowards(velocity)));
            box = box.move(moved);
            if (moved.y > velocity.y || softLanding(level, box)) return true;
        }
        return false;
    }

    private static Vec3 gravity(Vec3 v) {
        return new Vec3(v.x * DRAG, (v.y - .08) * DRAG, v.z * DRAG);
    }

    private static boolean fluid(Level level, AABB box) {
        return BlockPos.betweenClosedStream(box.deflate(1.0E-7)).anyMatch(pos -> {
            var fluid = level.getFluidState(pos);
            return fluid.is(FluidTags.WATER) || fluid.is(FluidTags.LAVA);
        });
    }

    private static boolean softLanding(Level level, AABB box) {
        return BlockPos.betweenClosedStream(box.deflate(1.0E-7)).anyMatch(pos -> {
            var block = level.getBlockState(pos);
            return block.is(Blocks.COBWEB) || block.is(Blocks.POWDER_SNOW)
                || block.getFluidState().is(FluidTags.WATER) || block.getFluidState().is(FluidTags.LAVA);
        });
    }
}
