package ru.veylance.client.util;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@FunctionalInterface
public interface SegmentBoxPredicate {
    public boolean test(Vec3 vec, Vec3 vec2, AABB box);
}
