package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.LookRotation;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.veylance.mixin.MultiPlayerGameModeAccessor2;

public final class BlockInteractionPackets {
    private BlockInteractionPackets() {
    }

    public static void place(Minecraft mc, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        placeImpl(mc, interactionHand, blockHitResult);
    }

    public static void swing(Minecraft var0_arg, InteractionHand var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        if (((Minecraft)obj).player != null) {
            InteractionHand mainHand = InteractionHand.MAIN_HAND;
            if (obj2 == mainHand) {
                ClientPacketListener connection = ((Minecraft)obj).player.connection;
                ServerboundPunchPacket instance = ServerboundPunchPacket.INSTANCE;
                connection.send(instance);
            }
        }
        }

    public static void update177(Minecraft var0_arg) {
        Object obj = var0_arg;
        if (((Minecraft)obj).player != null) {
            ClientPacketListener connection = ((Minecraft)obj).player.connection;
            Action swapItemWithOffhand = Action.SWAP_ITEM_WITH_OFFHAND;
            BlockPos zero = BlockPos.ZERO;
            Direction down = Direction.DOWN;
            ServerboundPlayerActionPacket serverboundPlayerActionPacket = new ServerboundPlayerActionPacket(swapItemWithOffhand, zero, down);
            connection.send(serverboundPlayerActionPacket);
        }
        }

    public static boolean check286(Minecraft var0_arg, BlockPos var1_arg, double d, LookRotation var4_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var4_arg;
        if (((Minecraft)obj).player == null) {
            return false;
        }

        if (((Minecraft)obj).level == null) {
            return false;
        }

        if (((Minecraft)obj).gameMode == null) {
            return false;
        }

        Vec3 eyePosition = ((Minecraft)obj).player.getEyePosition();
        BlockState blockState = ((Minecraft)obj).level.getBlockState((BlockPos)obj2);
        ClientLevel level = ((Minecraft)obj).level;
        VoxelShape shape = blockState.getShape(level, (BlockPos)obj2);
        if (shape.isEmpty()) {
            return false;
        }

        Vec3 obj4 = ((Vec3)LookRotation.directionImpl(obj3, 0.0)).scale(d);
        Vec3 vec = eyePosition.add(obj4);
        BlockHitResult blockHitResult = shape.clip(eyePosition, vec, (BlockPos)obj2);
        if (blockHitResult == null) {
            return false;
        }

        InteractionHand mainHand = InteractionHand.MAIN_HAND;
        placeImpl(obj, mainHand, blockHitResult);
        return true;
        }

    public static boolean check287(Minecraft var0_arg, BlockPos var1_arg, double d, LookRotation var4_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var4_arg;
        if (((Minecraft)obj).player == null) {
            return false;
        }

        if (((Minecraft)obj).level == null) {
            return false;
        }

        if (((Minecraft)obj).gameMode == null) {
            return false;
        }

        Vec3 eyePosition = ((Minecraft)obj).player.getEyePosition();
        AABB aabb = new AABB((BlockPos)obj2);
        Vec3 vec = ((Vec3)LookRotation.directionImpl(obj3, 0.0)).scale(d);
        Vec3 vec2 = eyePosition.add(vec);
        Object obj4 = aabb.clip(eyePosition, vec2).orElse(null);
        Vec3 vec3 = (Vec3)obj4;
        if (vec3 == null) {
            return false;
        }

        Object obj5 = resolveObject415(aabb, vec3);
        InteractionHand mainHand = InteractionHand.MAIN_HAND;
        BlockHitResult blockHitResult = new BlockHitResult(vec3, (Direction)obj5, (BlockPos)obj2, false);
        placeImpl(obj, mainHand, blockHitResult);
        return true;
        }

    public static void use_item(Minecraft var0_arg, LookRotation var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        if (((Minecraft)obj).gameMode != null && ((Minecraft)obj).level != null) {
            MultiPlayerGameModeAccessor2 gameMode = (MultiPlayerGameModeAccessor2)((Minecraft)obj).gameMode;
            ClientLevel level = ((Minecraft)obj).level;
            PredictiveAction predictiveAction = resolvePredictiveAction((LookRotation)obj2);
            gameMode.veylance$startPrediction(level, predictiveAction);
        }
        }

    private static Packet lmb_use_item_0(LookRotation var0_arg, int i) {
        Object obj = var0_arg;
        InteractionHand mainHand = InteractionHand.MAIN_HAND;
        float yawResult = LookRotation.yawImpl(obj);
        float pitchResult = LookRotation.pitchImpl(obj);
        return (Packet)(new ServerboundUseItemPacket(mainHand, i, yawResult, pitchResult));
        }

    private static Packet lmb_place_0(InteractionHand var0_arg, BlockHitResult var1_arg, int i) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return (Packet)(new ServerboundUseItemOnPacket((InteractionHand)obj, (BlockHitResult)obj2, i));
        }

    private static PredictiveAction resolvePredictiveAction3(InteractionHand interactionHand, BlockHitResult blockHitResult) {
        return makeReturn336(interactionHand, blockHitResult);
    }

    private static PredictiveAction resolvePredictiveAction(LookRotation lookRotation) {
        return makeReturn337(lookRotation);
    }

    public static void placeImpl(Object obj, Object obj2, Object obj3) {
        if (((Minecraft)obj).player != null && ((Minecraft)obj).level != null && ((Minecraft)obj).gameMode != null && obj3 != null) {
            MultiPlayerGameModeAccessor2 gameMode = (MultiPlayerGameModeAccessor2)((Minecraft)obj).gameMode;
            ClientLevel level = ((Minecraft)obj).level;
            PredictiveAction predictiveAction = resolvePredictiveAction3((InteractionHand)obj2, (BlockHitResult)obj3);
            gameMode.veylance$startPrediction(level, predictiveAction);
        }
    }

    public static boolean evalCheck126(Object obj, Object obj2, double d, Object obj3) {
        boolean obj6;
        boolean flag;
        label16: {
            double obj4 = d + 0.5;
            if (!check286((Minecraft)obj, (BlockPos)obj2, obj4, (LookRotation)obj3)) {
                double obj5 = d + 0.5;
                if (!check287((Minecraft)obj, (BlockPos)obj2, obj5, (LookRotation)obj3)) {
                    obj6 = false;
                    flag = false;
                    break label16;
                }
            }

            obj6 = true;
            flag = true;
        }

        if (flag) {
            InteractionHand mainHand = InteractionHand.MAIN_HAND;
            swing((Minecraft)obj, mainHand);
        }

        return obj6;
    }

    public static Object resolveObject415(Object obj, Object obj2) {
        double x = ((Vec3)obj2).x;
        double minX = ((AABB)obj).minX;
        double d = Math.abs(x - minX);
        double x2 = ((Vec3)obj2).x;
        double maxX = ((AABB)obj).maxX;
        double d2 = Math.abs(x2 - maxX);
        double y = ((Vec3)obj2).y;
        double minY = ((AABB)obj).minY;
        double d3 = Math.abs(y - minY);
        double y2 = ((Vec3)obj2).y;
        double maxY = ((AABB)obj).maxY;
        double d4 = Math.abs(y2 - maxY);
        double z = ((Vec3)obj2).z;
        double minZ = ((AABB)obj).minZ;
        double d5 = Math.abs(z - minZ);
        double z2 = ((Vec3)obj2).z;
        double maxZ = ((AABB)obj).maxZ;
        double d6 = Math.abs(z2 - maxZ);
        double d7 = Math.min(d, d2);
        double d8 = Math.min(d3, d4);
        double d9 = Math.min(d7, d8);
        double d10 = Math.min(d5, d6);
        double d11 = Math.min(d9, d10);
        int i = d11 != d ? (!Double.isNaN(d11) && !Double.isNaN(d) ? Double.compare(d11, d) : -1) : 0;
        if (i == 0) {
            return Direction.WEST;
        }

        int obj3 = d11 != d2 ? (!Double.isNaN(d11) && !Double.isNaN(d2) ? Double.compare(d11, d2) : -1) : 0;
        if (obj3 == 0) {
            return Direction.EAST;
        }

        int obj4 = d11 != d3 ? (!Double.isNaN(d11) && !Double.isNaN(d3) ? Double.compare(d11, d3) : -1) : 0;
        if (obj4 == 0) {
            return Direction.DOWN;
        }

        int obj5 = d11 != d4 ? (!Double.isNaN(d11) && !Double.isNaN(d4) ? Double.compare(d11, d4) : -1) : 0;
        if (obj5 == 0) {
            return Direction.UP;
        }

        int obj6 = d11 != d5 ? (!Double.isNaN(d11) && !Double.isNaN(d5) ? Double.compare(d11, d5) : -1) : 0;
        return obj6 == 0 ? Direction.NORTH : Direction.SOUTH;
    }

    public static PredictiveAction makeReturn336(InteractionHand interactionHand, BlockHitResult blockHitResult) {
        return (_p0) -> BlockInteractionPackets.readValue667(interactionHand, blockHitResult, _p0);
    }

    public static PredictiveAction makeReturn337(LookRotation lookRotation) {
        return (_p0) -> BlockInteractionPackets.readValue668(lookRotation, _p0);
    }

    public static Packet readValue667(InteractionHand interactionHand, BlockHitResult blockHitResult, int i) {
        return lmb_place_0(interactionHand, blockHitResult, i);
    }

    public static Packet readValue668(LookRotation lookRotation, int i) {
        return lmb_use_item_0(lookRotation, i);
    }

}
