package ru.veylance.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockInteractionPosition {
    private BlockInteractionPosition() {
    }

    public static double cappedReach(Minecraft minecraft_arg) {
        Object minecraft = minecraft_arg;
        double d = ((Minecraft)minecraft).player.blockInteractionRange();
        return Math.min(3.0, d);
        }

    public static Vec3 position(Minecraft minecraft, BlockPos blockPosition, Vec3 origin, double reach) {
        return (Vec3)positionImpl(minecraft, blockPosition, origin, reach);
    }

    public static Object positionImpl(Object minecraft, Object blockPosition, Object origin, double reach) {
        Object obj = minecraft;
        Object obj2 = origin;
        BlockState blockState = ((Minecraft)minecraft).level.getBlockState((BlockPos)blockPosition);
        ClientLevel level = ((Minecraft)minecraft).level;
        VoxelShape shape = blockState.getShape(level, (BlockPos)blockPosition);
        if (shape.isEmpty()) {
            return origin;
        }

        double eyeHeight = ((Minecraft)minecraft).player.getEyeHeight();
        Vec3 vec = ((Vec3)origin).add(0.0, eyeHeight, 0.0);
        Vec3 vec2 = InteractionPositionCandidates.closestPoint(shape.bounds().move((BlockPos)blockPosition), vec);
        Vec3 vec3 = vec.subtract(vec2);
        double d = vec3.length();
        double d2 = reach - 0.25;
        double d3 = Math.max(0.5, d2);
        int i = d != d3 ? (!Double.isNaN(d) && !Double.isNaN(d3) ? Double.compare(d, d3) : 1) : 0;
        if (i <= 0) {
            return origin;
        }

        double obj3 = d3 / d;
        Vec3 vec4 = vec3.scale(obj3);
        Vec3 vec5 = vec2.add(vec4);
        double d4 = -eyeHeight;
        Vec3 vec6 = vec5.add(0.0, d4, 0.0);
        AABB boundingBox = ((Minecraft)minecraft).player.getBoundingBox();
        Vec3 vec7 = ((Minecraft)minecraft).player.position();
        Vec3 vec8 = ((Vec3)origin).subtract(vec7);
        AABB box = boundingBox.move(vec8);
        Vec3 vec9 = vec6.subtract((Vec3)origin);
        double d5 = vec9.length();
        int i2 = d5 != 0.0 ? (!Double.isNaN(d5) && !Double.isNaN(0.0) ? Double.compare(d5, 0.0) : -1) : 0;
        if (i2 == 0) {
            return origin;
        }

        double obj4 = Math.min(4.0, d5);
        int i3 = (int)Math.ceil(obj4 / 0.25);
        int i4 = Math.max(1, i3);
        Object obj5 = origin;

        for (int i5 = 1; i5 <= i4; i5++) {
            double obj6 = i5;
            double d6 = obj4 * obj6;
            double d7 = i4 * d5;
            double d8 = d6 / d7;
            Vec3 vec10 = vec9.scale(d8);
            ClientLevel level2 = ((Minecraft)obj).level;
            LocalPlayer player = ((Minecraft)obj).player;
            AABB box2 = box.move(vec10);
            if (!level2.noCollision(player, box2)) {
                break;
            }

            obj5 = ((Vec3)obj2).add(vec10);
        }

        return obj5;
    }

}
