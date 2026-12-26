package ru.veylance.client.module.player;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.combat.killaura.InteractionRotationState;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.combat.killaura.RotationController;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.veylance.mixin.LocalPlayerAccessor1;
import ru.veylance.client.util.Exceptions;

public final class LootProtectModule extends ClientModule {
    private final BooleanSetting fireUnderMeSetting;
    private final BooleanSetting fireNearLootSetting;
    private Object state528;
    private float[] ratioArray94;

    public LootProtectModule() {
        super("lootprotect", "Loot Protect", ModuleCategory.PLAYER, "hud-boot", 0.0F, false);
        this.fireUnderMeSetting = (BooleanSetting)this.addSetting(new BooleanSetting("underMe", "Fire under me", true));
        this.fireNearLootSetting = (BooleanSetting)this.addSetting(new BooleanSetting("nearLoot", "Fire near loot", true));
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void update160(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        LocalPlayer player = ((Minecraft)obj2).player;
        if (player == null || ((Minecraft)obj2).level == null || ((Minecraft)obj2).gameMode == null) {
            ((LootProtectModule)obj).state528 = null;
        } else if (((LootProtectModule)obj).isEnabled()
            && ((Minecraft)obj2).gui.screen() == null
            && !((Minecraft)obj2).gameMode.isDestroying()
            && !player.isUsingItem()
            && !player.isSpectator()
            && player.isAlive()
            && !InteractionRotationState.hasMatch21()) {
            Object obj5;
            label43: {
                double obj3 = player.blockInteractionRange();
                if (((LootProtectModule)obj).state528 != null) {
                    Object obj4 = ((LootProtectModule)obj).state528;
                    if (evalCheck267(obj2, player, obj4, obj3)) {
                        obj5 = ((LootProtectModule)obj).state528;
                        break label43;
                    }
                }

                obj5 = resolveObject689(obj, obj2, player);
            }

            if (obj5 == null) {
                ((LootProtectModule)obj).state528 = null;
            } else {
                float obj6 = ((LocalPlayerAccessor1)player).veylance$lastSentYaw();
                float f = ((LocalPlayerAccessor1)player).veylance$lastSentPitch();
                if (evalCheck112(obj2, player, obj5, obj6, f)) {
                    float[] obj7 = new float[]{obj6, f};
                    execStep427(obj, obj2, player, obj5, obj7);
                } else {
                    Object obj10;
                    label35: {
                        Object obj8 = ((LootProtectModule)obj).state528;
                        if (((BlockPos)obj5).equals(obj8) && ((LootProtectModule)obj).ratioArray94 != null) {
                            float obj9 = ((LootProtectModule)obj).ratioArray94[0];
                            float f2 = ((LootProtectModule)obj).ratioArray94[1];
                            if (evalCheck112(obj2, player, obj5, obj9, f2)) {
                                obj10 = ((LootProtectModule)obj).ratioArray94;
                                break label35;
                            }
                        }

                        obj10 = resolveObject361(player, obj5);
                    }

                    ((LootProtectModule)obj).state528 = obj5;
                    ((LootProtectModule)obj).ratioArray94 = (float[])obj10;
                    float f3 = ((float[])obj10)[0];
                    float f4 = ((float[])obj10)[1];
                    RotationController.update174(player, f3, f4, 1);
                }
            }
        } else {
            ((LootProtectModule)obj).state528 = null;
        }
        }

    private static Predicate<ItemEntity> resolvePredicate157() {
        return ((Predicate)((_p0) -> AutoCrystallModule.isValid3((ItemEntity)_p0)));
    }

    public static void onDisableImpl(Object instance) {
        ((LootProtectModule)instance).state528 = null;
        ((LootProtectModule)instance).ratioArray94 = (float[])null;
    }

    public static boolean evalCheck112(Object obj, Object obj2, Object obj3, float f, float f2) {
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        Vec3 vec = Vec3.directionFromRotation(f2, f);
        double d = ((LocalPlayer)obj2).blockInteractionRange();
        Vec3 vec2 = vec.scale(d);
        Vec3 vec3 = eyePosition.add(vec2);
        ClientLevel level = ((Minecraft)obj).level;
        Block outline = Block.OUTLINE;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext(eyePosition, vec3, outline, none, (Entity)obj2);
        BlockHitResult blockHitResult = level.clip(clipContext);
        Type type = blockHitResult.getType();
        Type block = Type.BLOCK;
        return type == block && blockHitResult.getBlockPos().equals(obj3);
    }

    public static void execStep427(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        Object obj6 = obj2;
        Object obj7 = obj3;
        Object obj8 = obj4;
        Object obj9 = obj5;
        Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
        float f = ((float[])obj5)[1];
        float f2 = ((float[])obj5)[0];
        Vec3 vec = Vec3.directionFromRotation(f, f2);
        double d = ((LocalPlayer)obj3).blockInteractionRange();
        Vec3 vec2 = vec.scale(d);
        Vec3 vec3 = eyePosition.add(vec2);
        ClientLevel level = ((Minecraft)obj2).level;
        Block outline = Block.OUTLINE;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext(eyePosition, vec3, outline, none, (Entity)obj3);
        BlockHitResult blockHitResult = level.clip(clipContext);
        Type type = blockHitResult.getType();
        Type block = Type.BLOCK;
        if (type == block && blockHitResult.getBlockPos().equals(obj4)) {
            float yRot = ((LocalPlayer)obj3).getYRot();
            float xRot = ((LocalPlayer)obj3).getXRot();

            try {
                float obj10 = ((float[])obj9)[0];
                ((LocalPlayer)obj7).setYRot(obj10);
                float f3 = ((float[])obj9)[1];
                ((LocalPlayer)obj7).setXRot(f3);
                MultiPlayerGameMode gameMode = ((Minecraft)obj6).gameMode;
                Direction direction = blockHitResult.getDirection();
                if (gameMode.startDestroyBlock((BlockPos)obj8, direction)) {
                    InteractionHand mainHand = InteractionHand.MAIN_HAND;
                    SwingAnimation attackAnimation = ((LocalPlayer)obj7).getMainHandItem().getAttackAnimation();
                    ((LocalPlayer)obj7).swing(mainHand, attackAnimation, false);
                }

                if (((Minecraft)obj6).gameMode.isDestroying()) {
                    ((Minecraft)obj6).gameMode.stopDestroyBlock();
                }
            } catch (Throwable failure) {
                ((LocalPlayer)obj3).setYRot(yRot);
                ((LocalPlayer)obj3).setXRot(xRot);
                throw Exceptions.rethrow(failure);
            }

            ((LocalPlayer)obj3).setYRot(yRot);
            ((LocalPlayer)obj3).setXRot(xRot);
            ((LootProtectModule)obj).state528 = null;
            ((LootProtectModule)obj).ratioArray94 = (float[])null;
        }


    }

    public static Object resolveObject361(Object obj, Object obj2) {
        Object obj3 = resolveObject398(obj2);
        Vec3 eyePosition = ((LocalPlayer)obj).getEyePosition();
        Vec3 vec = ((Vec3)obj3).subtract(eyePosition);
        double z = vec.z;
        double x = vec.x;
        float f = (float)Math.toDegrees(Math.atan2(z, x)) - 90.0F;
        double y = vec.y;
        double x2 = vec.x;
        double x3 = vec.x;
        double d = x2 * x3;
        double z2 = vec.z;
        double z3 = vec.z;
        double d2 = z2 * z3;
        double d3 = Math.sqrt(d + d2);
        float f2 = (float)(-Math.toDegrees(Math.atan2(y, d3)));
        return new float[]{f, f2};
    }

    public static boolean evalCheck267(Object obj, Object obj2, Object obj3, double d) {
        boolean obj4 = ((Minecraft)obj).level.getBlockState((BlockPos)obj3).getBlock() instanceof BaseFireBlock;
        if (!obj4) {
            return false;
        }

        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        Object obj5 = resolveObject398(obj3);
        double d2 = eyePosition.distanceToSqr((Vec3)obj5);
        double d3 = d * d;
        int i = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : -1) : 0;
        if (i > 0) {
            return false;
        }

        ClientLevel level = ((Minecraft)obj).level;
        Block outline = Block.OUTLINE;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext(eyePosition, (Vec3)obj5, outline, none, (Entity)obj2);
        BlockHitResult blockHitResult = level.clip(clipContext);
        Type type = blockHitResult.getType();
        Type block = Type.BLOCK;
        return type == block && blockHitResult.getBlockPos().equals(obj3);
    }

    public static Object resolveObject689(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Object obj5 = obj3;
        double d = ((LocalPlayer)obj3).blockInteractionRange();
        Object fireUnderMeValue = ((LootProtectModule)obj).fireUnderMeSetting.getValue();
        if ((Boolean)fireUnderMeValue) {
            BlockPos obj6 = ((LocalPlayer)obj3).blockPosition();
            if (evalCheck267(obj2, obj3, obj6, d)) {
                return obj6;
            }

            for (Object obj7 : Plane.HORIZONTAL) {
                Direction obj8 = (Direction)obj7;
                BlockPos pos = obj6.relative(obj8);
                if (evalCheck267(obj4, obj5, pos, d)) {
                    return pos;
                }
            }

            BlockPos obj9 = obj6.below();
            if (evalCheck267(obj4, obj5, obj9, d)) {
                return obj6.below();
            }
        }

        Object fireNearLootValue = ((LootProtectModule)obj).fireNearLootSetting.getValue();
        if (!(Boolean)fireNearLootValue) {
            return null;
        }

        ClientLevel level = ((Minecraft)obj4).level;
        Class<ItemEntity> clazz = ItemEntity.class;
        AABB boundingBox = ((LocalPlayer)obj5).getBoundingBox();
        double d2 = d + 2.0;
        AABB box = boundingBox.inflate(d2);
        Predicate pred = resolvePredicate157();
        List entitiesOfClass = level.getEntitiesOfClass(clazz, box, pred);
        BlockPos pos2 = null;
        double maxValue = Double.MAX_VALUE;

        for (Object obj10 : entitiesOfClass) {
            BlockPos obj11 = ((ItemEntity)obj10).blockPosition();
            BlockPos pos3 = obj11.offset(-1, -1, -1);
            BlockPos pos4 = obj11.offset(1, 1, 1);

            for (Object obj12 : BlockPos.betweenClosed(pos3, pos4)) {
                BlockPos obj13 = (BlockPos)obj12;
                Vec3 eyePosition = ((LocalPlayer)obj5).getEyePosition();
                Vec3 vec = Vec3.atCenterOf(obj13);
                double d3 = eyePosition.distanceToSqr(vec);
                int i = d3 != maxValue ? (!Double.isNaN(d3) && !Double.isNaN(maxValue) ? Double.compare(d3, maxValue) : 1) : 0;
                if (i < 0 && evalCheck267(obj4, obj5, obj13, d)) {
                    pos2 = obj13.immutable();
                    maxValue = d3;
                }
            }
        }

        return pos2;
    }

    public static Object resolveObject398(Object obj) {
        double obj2 = ((BlockPos)obj).getX() + 0.5;
        double d = ((BlockPos)obj).getY() + 0.05;
        double d2 = ((BlockPos)obj).getZ() + 0.5;
        return new Vec3(obj2, d, d2);
    }

}
