package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.veylance.mixin.LocalPlayerAccessor1;

public final class BlockMiningController {
    private final InventoryHoldController toolSelector;
    private Object breakingPosition;

    public BlockMiningController() {
        this.toolSelector = new InventoryHoldController();
    }

    public void abort(Minecraft minecraft) {
        abortImpl(this, minecraft);
    }

    public boolean digging(Minecraft minecraft) {
        return diggingImpl(this, minecraft);
    }

    public BlockPos breaking() {
        return (BlockPos)breakingImpl(this);
    }

    public BlockMiningController.Result tick(Minecraft minecraft, BlockPos position) {
        return (BlockMiningController.Result)tickImpl(this, minecraft, position);
    }

    public static Vec3 aim_point(ClientLevel level_arg, LocalPlayer player_arg, BlockPos position_arg) {
        Object level = level_arg;
        Object player = player_arg;
        Object position = position_arg;
        Object obj = level;
        Object obj2 = player;
        Object obj3 = position;
        Vec3 eyePosition = ((LocalPlayer)player).getEyePosition();
        double d = ((LocalPlayer)player).blockInteractionRange();
        double d2 = Math.min(4.5, d) - 0.2;
        AABB box = new AABB((BlockPos)position).deflate(0.1);
        Vec3 vec = Vec3.atCenterOf((Vec3i)position);
        Vec3[] vecArr = new Vec3[8];
        Vec3 vec2 = InteractionPositionCandidates.closestPoint(box, eyePosition);
        vecArr[0] = vec2;
        vecArr[1] = vec;
        double d3 = -0.4;
        Vec3 vec3 = vec.add(0.0, d3, 0.0);
        vecArr[2] = vec3;
        Vec3 vec4 = vec.add(0.0, 0.4, 0.0);
        vecArr[3] = vec4;
        Vec3 vec5 = vec.add(0.4, 0.0, 0.0);
        vecArr[4] = vec5;
        double d4 = -0.4;
        Vec3 vec6 = vec.add(d4, 0.0, 0.0);
        vecArr[5] = vec6;
        Vec3 vec7 = vec.add(0.0, 0.0, 0.4);
        vecArr[6] = vec7;
        double d5 = -0.4;
        Vec3 vec8 = vec.add(0.0, 0.0, d5);
        vecArr[7] = vec8;
        int length = Array.getLength(vecArr);

        for (int i = 0; i < length; i++) {
            Object obj4 = vecArr[i];
            double d6 = eyePosition.distanceToSqr((Vec3)obj4);
            double d7 = d2 * d2;
            int i2 = d6 != d7 ? (!Double.isNaN(d6) && !Double.isNaN(d7) ? Double.compare(d6, d7) : -1) : 0;
            if (i2 <= 0) {
                Block outline = Block.OUTLINE;
                Fluid none = Fluid.NONE;
                ClipContext clipContext = new ClipContext(eyePosition, (Vec3)obj4, outline, none, (Entity)obj2);
                BlockHitResult blockHitResult = ((ClientLevel)obj).clip(clipContext);
                Type type = blockHitResult.getType();
                Type block = Type.BLOCK;
                if (type == block && blockHitResult.getBlockPos().equals(obj3)) {
                    return (Vec3)(obj4);
                }
            }
        }

        return null;

        }

    public static BlockPos first_in_way(ClientLevel level_arg, LocalPlayer player_arg, BlockPos position_arg) {
        Object level = level_arg;
        Object player = player_arg;
        Object position = position_arg;
        Object obj = position;
        Vec3 eyePosition = ((LocalPlayer)player).getEyePosition();
        Vec3 vec = Vec3.atCenterOf((Vec3i)position);
        Block outline = Block.OUTLINE;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext(eyePosition, vec, outline, none, (Entity)player);
        BlockHitResult blockHitResult = ((ClientLevel)level).clip(clipContext);
        Type type = blockHitResult.getType();
        Type block = Type.BLOCK;
        if (type == block) {
            obj = blockHitResult.getBlockPos();
        }

        return (BlockPos)(obj);
        }

    public static boolean has_debris_pickaxe(LocalPlayer player_arg) {
        Object player = player_arg;
        Predicate pred = debrisPickaxePredicate();
        int i = InventoryHoldController.find((LocalPlayer)player, pred);
        return i >= 0;
        }

    private static Predicate<ItemStack> debrisPickaxePredicate() {
        return ((Predicate)((_p0) -> AncientMiningRules.isUsableDebrisPickaxe((ItemStack)_p0)));
    }

    public static void abortImpl(Object instance, Object minecraft) {
        if (((BlockMiningController)instance).breakingPosition != null
            && ((Minecraft)minecraft).gameMode != null
            && ((Minecraft)minecraft).gameMode.isDestroying()) {
            ((Minecraft)minecraft).gameMode.stopDestroyBlock();
        }

        ((BlockMiningController)instance).breakingPosition = null;
    }

    public static Object breakingImpl(Object instance) {
        return ((BlockMiningController)instance).breakingPosition;
    }

    public static boolean diggingImpl(Object instance, Object minecraft) {
        return ((BlockMiningController)instance).breakingPosition != null
            && ((Minecraft)minecraft).gameMode != null
            && ((Minecraft)minecraft).gameMode.isDestroying();
    }

    public static Object tickImpl(Object instance, Object minecraft, Object position) {
        LocalPlayer obj = ((Minecraft)minecraft).player;
        BlockState state = ((Minecraft)minecraft).level.getBlockState((BlockPos)position);
        boolean flag;
        if (((BlockMiningController)instance).breakingPosition != null
            && ((BlockPos)((BlockMiningController)instance).breakingPosition).equals(position)
            && ((Minecraft)minecraft).gameMode.isDestroying()) {
            flag = true;
        } else {
            flag = false;
        }

        if (!flag) {
            if (((BlockMiningController)instance).breakingPosition != null) {
                abortImpl(instance, minecraft);
            }

            int findBestToolSlotResult = AncientMiningRules.findBestToolSlotImpl(obj, state);
            if (findBestToolSlotResult < 0) {
                net.minecraft.world.level.block.Block ancientDebris = Blocks.ANCIENT_DEBRIS;
                if (state.is(ancientDebris)) {
                    return BlockMiningController.Result.no_tool;
                }
            }

            if (findBestToolSlotResult >= 0
                && !InventoryHoldController.runStep107(((BlockMiningController)instance).toolSelector, minecraft, obj, findBestToolSlotResult)) {
                return BlockMiningController.Result.tool;
            }
        }

        Vec3 eyePosition = obj.getEyePosition();
        LocalPlayerAccessor1 localPlayerAccessor1 = (LocalPlayerAccessor1)obj;
        float f = localPlayerAccessor1.veylance$lastSentPitch();
        float f2 = localPlayerAccessor1.veylance$lastSentYaw();
        Vec3 vec = Vec3.directionFromRotation(f, f2);
        ClientLevel level = ((Minecraft)minecraft).level;
        double d = obj.blockInteractionRange();
        Vec3 vec2 = vec.scale(d);
        Vec3 vec3 = eyePosition.add(vec2);
        Block outline = Block.OUTLINE;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext(eyePosition, vec3, outline, none, obj);
        BlockHitResult blockHitResult = level.clip(clipContext);
        Type type = blockHitResult.getType();
        Type block = Type.BLOCK;
        if (type == block && blockHitResult.getBlockPos().equals(position)) {
            boolean obj2;
            if (flag) {
                MultiPlayerGameMode gameMode = ((Minecraft)minecraft).gameMode;
                Direction direction = blockHitResult.getDirection();
                obj2 = gameMode.continueDestroyBlock((BlockPos)position, direction);
            } else {
                MultiPlayerGameMode gameMode2 = ((Minecraft)minecraft).gameMode;
                Direction direction2 = blockHitResult.getDirection();
                obj2 = gameMode2.startDestroyBlock((BlockPos)position, direction2);
            }

            BlockPos breakingPosition = ((BlockPos)position).immutable();
            ((BlockMiningController)instance).breakingPosition = breakingPosition;
            if (obj2) {
                InteractionHand mainHand = InteractionHand.MAIN_HAND;
                SwingAnimation attackAnimation = obj.getMainHandItem().getAttackAnimation();
                obj.swing(mainHand, attackAnimation, false);
                InteractionHand mainHand2 = InteractionHand.MAIN_HAND;
                BlockInteractionPackets.swing((Minecraft)minecraft, mainHand2);
            }

            return BlockMiningController.Result.breaking;
        } else {
            return BlockMiningController.Result.aiming;
        }
    }

    public enum Result {
        tool,
        no_tool,
        aiming,
        breaking;

        public static Object resolveObject530(Object obj) {
            Enum obj2 = Enum.valueOf(BlockMiningController.Result.class, (String)obj);
            return (BlockMiningController.Result)obj2;
        }

        public static Object resolveObject115() {
            return (BlockMiningController.Result[])values().clone();
        }

        public static Object resolveObject20() {
            BlockMiningController.Result[] obj = new BlockMiningController.Result[4];
            BlockMiningController.Result tool2 = tool;
            obj[0] = tool2;
            BlockMiningController.Result no_tool2 = no_tool;
            obj[1] = no_tool2;
            BlockMiningController.Result aiming2 = aiming;
            obj[2] = aiming2;
            BlockMiningController.Result breaking2 = breaking;
            obj[3] = breaking2;
            return obj;
        }
    }
}
