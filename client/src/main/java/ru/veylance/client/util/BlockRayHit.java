package ru.veylance.client.util;

import net.minecraft.world.phys.BlockHitResult;

public record BlockRayHit(BlockHitResult hit, InteractionRay ray) {
    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText83((BlockRayHit)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum286((BlockRayHit)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public BlockHitResult hit() {
        Object instance = this;
        return (BlockHitResult)(((BlockRayHit)instance).hit);
        }

    public InteractionRay ray() {
        return (InteractionRay)rayImpl(this);
    }

    private static String buildText83(BlockRayHit blockRayHit) {
        return RecordSupport.toString(blockRayHit, BlockRayHit.class, "hit;ray", "1:hit\n1:ray");
    }

    private static int calcNum286(BlockRayHit blockRayHit) {
        return RecordSupport.hashCode(blockRayHit, BlockRayHit.class, "hit;ray", "1:hit\n1:ray");
    }

    private static boolean evalCheck459(BlockRayHit blockRayHit, Object obj) {
        return RecordSupport.equals(blockRayHit, obj, BlockRayHit.class, "hit;ray", "1:hit\n1:ray");
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck459((BlockRayHit)instance, obj);
    }

    public static Object rayImpl(Object instance) {
        return ((BlockRayHit)instance).ray;
    }

}
