package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.module.player.ClickActionModule;
import ru.veylance.client.module.player.GodModeModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.movement.SpiderModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import ru.veylance.mixin.LocalPlayerAccessor1;
import ru.veylance.client.util.RecordSupport;

public final class InteractionRotationState {
    private static Object player;
    private static Object level;
    private static boolean hasCachedUseItemRotation;
    private static boolean movementPacketSeen;
    private static float cachedYaw;
    private static float cachedPitch;

    private InteractionRotationState() {
    }

    public static boolean hasCachedRotation(Minecraft minecraft, LocalPlayer player) {
        return hasCachedRotationImpl(minecraft, player);
    }

    public static boolean hasMatch21() {
        return runStep45();
    }

    public static boolean hasInteractionRotation(Minecraft minecraft_arg, LocalPlayer var1_arg) {
        Object minecraft = minecraft_arg;
        Object obj = var1_arg;
        return hasCachedRotationImpl(minecraft, obj) || runStep45() || RotationController.check280((LocalPlayer)obj);
        }

    public static InteractionRotationState.Rotation resolveRotation(Minecraft minecraft_arg, LocalPlayer var1_arg, float defaultYaw, float defaultPitch) {
        Object minecraft = minecraft_arg;
        Object obj = var1_arg;
        if (GodModeModule.check254((LocalPlayer)obj)) {
            float obj2 = GodModeModule.compute186();
            float f = GodModeModule.compute185();
            return (InteractionRotationState.Rotation)(new InteractionRotationState.Rotation(obj2, f));
        }

        if (hasCachedRotationImpl(minecraft, obj)) {
            float cachedYaw2 = cachedYaw;
            float cachedPitch2 = cachedPitch;
            return (InteractionRotationState.Rotation)(new InteractionRotationState.Rotation(cachedYaw2, cachedPitch2));
        }

        if (RotationController.check280((LocalPlayer)obj)) {
            float obj3 = RotationController.yaw();
            float f2 = RotationController.pitch();
            return (InteractionRotationState.Rotation)(new InteractionRotationState.Rotation(obj3, f2));
        }

        if (SpiderModule.check232()) {
            float obj4 = SpiderModule.compute181();
            float f3 = SpiderModule.compute180();
            return (InteractionRotationState.Rotation)(new InteractionRotationState.Rotation(obj4, f3));
        }

        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AttackAuraModule> clazz = AttackAuraModule.class;
        AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
        Object obj5;
        if (attackAuraModule == null) {
            obj5 = new InteractionRotationState.Rotation(defaultYaw, defaultPitch);
        } else {
            obj5 = AttackAuraModule.resolveObject309(attackAuraModule, minecraft, obj, defaultYaw, defaultPitch);
        }

        return (InteractionRotationState.Rotation)(obj5);
        }

    public static float yaw(LocalPlayer player) {
        return yawImpl(player);
    }

    public static float pitch(LocalPlayer player) {
        return pitchImpl(player);
    }

    public static void onOutboundPacket(Minecraft minecraft_arg, Packet packet_arg) {
        Object minecraft = minecraft_arg;
        Object packet = packet_arg;
        LocalPlayer player = ((Minecraft)minecraft).player;
        if (runStep153(minecraft, player)) {
            boolean obj = packet instanceof ServerboundUseItemPacket;
            if (obj) {
                ServerboundUseItemPacket obj2 = (ServerboundUseItemPacket)packet;
                if (!hasCachedUseItemRotation) {
                    float cachedYaw2 = obj2.yRot();
                    cachedYaw = cachedYaw2;
                    float cachedPitch2 = obj2.xRot();
                    cachedPitch = cachedPitch2;
                    hasCachedUseItemRotation = true;
                    movementPacketSeen = false;
                }
            } else {
                boolean obj3 = packet instanceof ServerboundMovePlayerPacket;
                if (obj3) {
                    movementPacketSeen = true;
                } else {
                    boolean obj4 = packet instanceof ServerboundClientTickEndPacket;
                    if (obj4) {
                        hasCachedUseItemRotation = false;
                        movementPacketSeen = false;
                    }
                }
            }
        }
        }

    public static void clearAfterMovement(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        if (runStep153(Minecraft.getInstance(), obj) && movementPacketSeen) {
            hasCachedUseItemRotation = false;
            movementPacketSeen = false;
        }
        }

    public static boolean runStep45() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<ClickActionModule> clazz = ClickActionModule.class;
        ClickActionModule clickActionModule = (ClickActionModule)instance.getByClass(clazz);
        return clickActionModule != null && ClickActionModule.runStep208(clickActionModule);
    }

    public static boolean hasCachedRotationImpl(Object minecraft, Object obj) {
        return runStep153(minecraft, obj) && hasCachedUseItemRotation;
    }

    public static float pitchImpl(Object obj) {
        if (hasCachedRotationImpl(Minecraft.getInstance(), obj)) {
            return cachedPitch;
        } else {
            return RotationController.check280((LocalPlayer)obj) ? RotationController.pitch() : SpiderModule.compute182(((LocalPlayer)obj).getXRot());
        }
    }

    public static float yawImpl(Object obj) {
        if (hasCachedRotationImpl(Minecraft.getInstance(), obj)) {
            return cachedYaw;
        } else {
            return RotationController.check280((LocalPlayer)obj) ? RotationController.yaw() : SpiderModule.compute183(((LocalPlayer)obj).getYRot());
        }
    }

    public static boolean runStep153(Object obj, Object obj2) {
        label25: {
            Object player2 = player;
            LocalPlayer player3 = ((Minecraft)obj).player;
            if (player2 == player3) {
                Object level2 = level;
                ClientLevel level3 = ((Minecraft)obj).level;
                if (level2 == level3) {
                    break label25;
                }
            }

            LocalPlayer player4 = ((Minecraft)obj).player;
            player = player4;
            ClientLevel level4 = ((Minecraft)obj).level;
            level = level4;
            hasCachedUseItemRotation = false;
            movementPacketSeen = false;
        }

        if (obj2 == null) {
            return false;
        }

        Object player5 = player;
        return obj2 != player5 ? false : level != null;
    }

    public static Object resolveObject372(Object obj, double d) {
        float obj3;
        float f;
        boolean flag;
        label36: {
            LocalPlayerAccessor1 obj2 = (LocalPlayerAccessor1)obj;
            obj3 = yaw((LocalPlayer)obj);
            f = pitch((LocalPlayer)obj);
            float f2 = obj2.veylance$lastSentYaw();
            int i = obj3 != f2 ? (!Float.isNaN(obj3) && !Float.isNaN(f2) ? Float.compare(obj3, f2) : -1) : 0;
            if (i == 0) {
                float obj4 = obj2.veylance$lastSentPitch();
                int i2 = f != obj4 ? (!Float.isNaN(f) && !Float.isNaN(obj4) ? Float.compare(f, obj4) : -1) : 0;
                if (i2 == 0) {
                    flag = false;
                    break label36;
                }
            }

            flag = true;
        }

        Object obj5;
        if (flag) {
            double x = ((LocalPlayer)obj).getX();
            double z = ((LocalPlayer)obj).getZ();
            boolean horizontalCollision = ((LocalPlayer)obj).horizontalCollision;
            obj5 = new PosRot(x, d, z, obj3, f, true, horizontalCollision);
        } else {
            double x2 = ((LocalPlayer)obj).getX();
            double z2 = ((LocalPlayer)obj).getZ();
            boolean horizontalCollision2 = ((LocalPlayer)obj).horizontalCollision;
            obj5 = new Pos(x2, d, z2, true, horizontalCollision2);
        }

        return obj5;
    }

    public record Rotation(float yaw, float pitch) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText127((InteractionRotationState.Rotation)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum232((InteractionRotationState.Rotation)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public float yaw() {
            return yawImpl(this);
        }

        public float pitch() {
            return pitchImpl(this);
        }

        private static String buildText127(InteractionRotationState.Rotation rotation) {
            return RecordSupport.toString(rotation, InteractionRotationState.Rotation.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        private static int calcNum232(InteractionRotationState.Rotation rotation) {
            return RecordSupport.hashCode(rotation, InteractionRotationState.Rotation.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        private static boolean evalCheck508(InteractionRotationState.Rotation rotation, Object obj) {
            return RecordSupport.equals(rotation, obj, InteractionRotationState.Rotation.class, "yaw;pitch", "1:yaw\n1:pitch");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck508((InteractionRotationState.Rotation)instance, obj);
        }

        public static float pitchImpl(Object instance) {
            return ((InteractionRotationState.Rotation)instance).pitch;
        }

        public static float yawImpl(Object instance) {
            return ((InteractionRotationState.Rotation)instance).yaw;
        }
    }
}
