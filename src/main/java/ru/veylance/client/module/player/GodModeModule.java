package ru.veylance.client.module.player;
import ru.veylance.client.module.movement.AirStuckModule;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.visuals.FreeCameraModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import ru.veylance.client.util.RecordSupport;

public final class GodModeModule extends ClientModule {
    private static final long stamp380 = 7000000000L;
    private Object state518;
    private Object state519;
    private Object state520;
    private Object state521;
    private float ratio1330;
    private float ratio1331;
    private double coord246;
    private boolean enabled419;
    private boolean enabled420;
    private boolean enabled421;
    private long stamp381;
    private Object state522;

    public GodModeModule() {
        super("godmode", "GodMode", ModuleCategory.PLAYER, "hud-user", 0.0F, false);
    }

    @Override
    public boolean isListed() {
        Object instance = this;
        return false;
        }

    @Override
    protected void onEnable() {
        Object instance = this;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.level != null) {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<AirStuckModule> clazz = AirStuckModule.class;
            AirStuckModule airStuckModule = (AirStuckModule)instance2.getByClass(clazz);
            if (airStuckModule != null && airStuckModule.isEnabled()) {
                airStuckModule.setEnabled(false);
            }

            ModuleRegistry instance3 = ModuleRegistry.INSTANCE;
            Class<FreeCameraModule> clazz2 = FreeCameraModule.class;
            FreeCameraModule freeCameraModule = (FreeCameraModule)instance3.getByClass(clazz2);
            if (freeCameraModule != null && freeCameraModule.isEnabled()) {
                freeCameraModule.setEnabled(false);
            }

            LocalPlayer player = minecraft.player;
            ((GodModeModule)instance).state518 = player;
            ClientLevel level = minecraft.level;
            ((GodModeModule)instance).state519 = level;
            Vec3 vec = ((LocalPlayer)((GodModeModule)instance).state518).position();
            ((GodModeModule)instance).state520 = vec;
            Vec3 deltaMovement = ((LocalPlayer)((GodModeModule)instance).state518).getDeltaMovement();
            ((GodModeModule)instance).state521 = deltaMovement;
            float yRot = ((LocalPlayer)((GodModeModule)instance).state518).getYRot();
            ((GodModeModule)instance).ratio1330 = yRot;
            float xRot = ((LocalPlayer)((GodModeModule)instance).state518).getXRot();
            ((GodModeModule)instance).ratio1331 = xRot;
            double fallDistance = ((LocalPlayer)((GodModeModule)instance).state518).fallDistance;
            ((GodModeModule)instance).coord246 = fallDistance;
            boolean flag = ((LocalPlayer)((GodModeModule)instance).state518).onGround();
            ((GodModeModule)instance).enabled419 = flag;
            boolean noPhysics = ((LocalPlayer)((GodModeModule)instance).state518).noPhysics;
            ((GodModeModule)instance).enabled420 = noPhysics;
            long l = System.nanoTime();
            ((GodModeModule)instance).stamp381 = l;
            ((GodModeModule)instance).enabled421 = false;
            ((GodModeModule)instance).state522 = null;
            Object obj = ((GodModeModule)instance).state518;
            Vec3 zero = Vec3.ZERO;
            ((LocalPlayer)obj).setDeltaMovement(zero);
            Object obj2 = ((GodModeModule)instance).state518;
            ((LocalPlayer)obj2).noPhysics = true;
        } else {
            ((GodModeModule)instance).setEnabled(false);
        }
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public void process260() {
        Object obj = this;
        if (evalCheck83(obj) && !((GodModeModule)obj).enabled421) {
            Minecraft minecraft = Minecraft.getInstance();
            Object obj2 = ((GodModeModule)obj).state518;
            ((LocalPlayer)obj2).noPhysics = true;
            Object obj3 = ((GodModeModule)obj).state518;
            ((LocalPlayer)obj3).fallDistance = 0.0;
            boolean down = minecraft.options.keyUp.isDown();
            byte b;
            if (down) {
                b = 1;
            } else {
                b = 0;
            }

            boolean down2 = minecraft.options.keyDown.isDown();
            byte b2;
            if (down2) {
                b2 = 1;
            } else {
                b2 = 0;
            }

            double obj4 = b - b2;
            boolean down3 = minecraft.options.keyLeft.isDown();
            byte b3;
            if (down3) {
                b3 = 1;
            } else {
                b3 = 0;
            }

            boolean down4 = minecraft.options.keyRight.isDown();
            byte b4;
            if (down4) {
                b4 = 1;
            } else {
                b4 = 0;
            }

            double obj5 = b3 - b4;
            boolean down5 = minecraft.options.keyJump.isDown();
            byte b5;
            if (down5) {
                b5 = 1;
            } else {
                b5 = 0;
            }

            boolean down6 = minecraft.options.keyShift.isDown();
            byte b6;
            if (down6) {
                b6 = 1;
            } else {
                b6 = 0;
            }

            double obj6 = b5 - b6;
            double d = Math.hypot(obj4, obj5);
            double d2 = Math.max(1.0, d);
            double d3 = obj4 / d2;
            double d4 = obj5 / d2;
            double d5 = Math.toRadians(((LocalPlayer)((GodModeModule)obj).state518).getYRot());
            double d6 = Math.toRadians(((LocalPlayer)((GodModeModule)obj).state518).getXRot());
            Object obj7 = ((GodModeModule)obj).state518;
            double d7 = -Math.sin(d5);
            double d8 = Math.cos(d6);
            double d9 = d7 * d8 * d3;
            double d10 = Math.cos(d5) * d4;
            double d11 = d9 + d10;
            double d12 = -Math.sin(d6) * d3 + obj6;
            double d13 = Math.cos(d5);
            double d14 = Math.cos(d6);
            double d15 = d13 * d14 * d3;
            double d16 = Math.sin(d5) * d4;
            double d17 = d15 + d16;
            Vec3 vec = new Vec3(d11, d12, d17).scale(1.5);
            ((LocalPlayer)obj7).setDeltaMovement(vec);
        }
        }

    public static boolean check255(ClientPacketListener var0_arg, Packet var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = resolveObject513();
        if (obj3 == null) {
            return false;
        } else if (!evalCheck83(obj3)) {
            return false;
        } else {
            return Minecraft.getInstance().getConnection() != obj ? false : obj2 instanceof ServerboundMovePlayerPacket;
        }
        }

    public static void process261() {
        Object obj = resolveObject513();
        if (obj != null && evalCheck83(obj) && Minecraft.getInstance().isSameThread()) {
            Object obj2 = ((GodModeModule)obj).state518;
            GodModeModule.VisualState visualState = GodModeModule.VisualState.of((LocalPlayer)obj2);
            ((GodModeModule)obj).state522 = visualState;
            ((LocalPlayer)obj2).noPhysics = false;
            Object obj3 = ((GodModeModule)obj).state520;
            ((LocalPlayer)obj2).setPos((Vec3)obj3);
            Object obj4 = ((GodModeModule)obj).state521;
            ((LocalPlayer)obj2).setDeltaMovement((Vec3)obj4);
            float f = ((GodModeModule)obj).ratio1330;
            ((LocalPlayer)obj2).setYRot(f);
            float f2 = ((GodModeModule)obj).ratio1331;
            ((LocalPlayer)obj2).setXRot(f2);
            boolean flag = ((GodModeModule)obj).enabled419;
            ((LocalPlayer)obj2).setOnGround(flag);
            double fallDistance = ((GodModeModule)obj).coord246;
            ((LocalPlayer)obj2).fallDistance = fallDistance;
        }
        }

    public static void process259() {
        Object obj = resolveObject513();
        if (obj != null && ((GodModeModule)obj).state522 != null && Minecraft.getInstance().isSameThread()) {
            Object obj2 = ((GodModeModule)obj).state518;
            if (obj2 != null) {
                LocalPlayer player = Minecraft.getInstance().player;
                if (obj2 == player) {
                    Vec3 obj3 = ((LocalPlayer)obj2).position();
                    ((GodModeModule)obj).state520 = obj3;
                    Vec3 deltaMovement = ((LocalPlayer)obj2).getDeltaMovement();
                    ((GodModeModule)obj).state521 = deltaMovement;
                    float yRot = ((LocalPlayer)obj2).getYRot();
                    ((GodModeModule)obj).ratio1330 = yRot;
                    float xRot = ((LocalPlayer)obj2).getXRot();
                    ((GodModeModule)obj).ratio1331 = xRot;
                    boolean flag = ((LocalPlayer)obj2).onGround();
                    ((GodModeModule)obj).enabled419 = flag;
                    double fallDistance = ((LocalPlayer)obj2).fallDistance;
                    ((GodModeModule)obj).coord246 = fallDistance;
                    GodModeModule.VisualState.restoreImpl(((GodModeModule)obj).state522, obj2);
                    ((GodModeModule)obj).state522 = null;
                    return;
                }
            }
        }
        }

    public static boolean check253(Entity var0_arg) {
        Object obj = var0_arg;
        return false;
        }

    public static boolean check250() {
        Object obj = resolveObject513();
        return obj != null && evalCheck83(obj);
        }

    public static boolean check251() {
        return false;
        }

    public static boolean check254(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        return false;
        }

    public static float compute186() {
        Object obj = resolveObject513();
        float f;
        if (obj == null) {
            f = 0.0F;
        } else {
            f = ((GodModeModule)obj).ratio1330;
        }

        return f;
        }

    public static float compute185() {
        Object obj = resolveObject513();
        float f;
        if (obj == null) {
            f = 0.0F;
        } else {
            f = ((GodModeModule)obj).ratio1331;
        }

        return f;
        }

    public static void render165(GuiGraphicsExtractor var0_arg, float f, float f2) {
        Object obj = var0_arg;
        }

    public void update159(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        }

    public boolean check252() {
        Object obj = this;
        return false;
        }

    public static void onDisableImpl(Object instance) {
        Object obj = ((GodModeModule)instance).state518;
        ((GodModeModule)instance).state518 = null;
        ((GodModeModule)instance).state522 = null;
        if (obj != null) {
            boolean noPhysics = ((GodModeModule)instance).enabled420;
            ((LocalPlayer)obj).noPhysics = noPhysics;
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer player = minecraft.player;
            if (obj == player) {
                Object obj2 = ((GodModeModule)instance).state519;
                ClientLevel level = minecraft.level;
                if (obj2 == level && ((LocalPlayer)obj).isAlive() && ((GodModeModule)instance).state520 != null) {
                    Object obj3 = ((GodModeModule)instance).state520;
                    ((LocalPlayer)obj).setPos((Vec3)obj3);
                    Object obj4 = ((GodModeModule)instance).state521;
                    ((LocalPlayer)obj).setDeltaMovement((Vec3)obj4);
                    float f = ((GodModeModule)instance).ratio1330;
                    ((LocalPlayer)obj).setYRot(f);
                    float f2 = ((GodModeModule)instance).ratio1331;
                    ((LocalPlayer)obj).setXRot(f2);
                    float yRotO = ((GodModeModule)instance).ratio1330;
                    ((LocalPlayer)obj).yRotO = yRotO;
                    float xRotO = ((GodModeModule)instance).ratio1331;
                    ((LocalPlayer)obj).xRotO = xRotO;
                    double fallDistance = ((GodModeModule)instance).coord246;
                    ((LocalPlayer)obj).fallDistance = fallDistance;
                    boolean flag = ((GodModeModule)instance).enabled419;
                    ((LocalPlayer)obj).setOnGround(flag);
                }
            }
        }

        ((GodModeModule)instance).state519 = null;
        ((GodModeModule)instance).state520 = null;
    }

    public static void tickImpl(Object instance, Object obj) {
        if (((GodModeModule)instance).state518 != null) {
            Object obj2 = ((GodModeModule)instance).state518;
            LocalPlayer player = ((Minecraft)obj).player;
            if (obj2 == player) {
                Object obj3 = ((GodModeModule)instance).state519;
                ClientLevel level = ((Minecraft)obj).level;
                if (obj3 == level && ((LocalPlayer)((GodModeModule)instance).state518).isAlive()) {
                    if (!((GodModeModule)instance).enabled421) {
                        long obj4 = System.nanoTime();
                        long l = ((GodModeModule)instance).stamp381;
                        if (Long.compare(obj4 - l, 7000000000L) >= 0) {
                            ((GodModeModule)instance).enabled421 = true;
                            Object obj5 = ((GodModeModule)instance).state518;
                            boolean noPhysics = ((GodModeModule)instance).enabled420;
                            ((LocalPlayer)obj5).noPhysics = noPhysics;
                            Object obj6 = ((GodModeModule)instance).state518;
                            Vec3 zero = Vec3.ZERO;
                            ((LocalPlayer)obj6).setDeltaMovement(zero);
                            Object obj7 = ((GodModeModule)instance).state518;
                            MutableComponent component = Component.literal("GodMode: визуальная ходьба. Перемещения не отправляются.");
                            ((LocalPlayer)obj7).sendSystemMessage(component);
                        }
                    }

                    return;
                }
            }
        }

        if (((GodModeModule)instance).isEnabled()) {
            ((GodModeModule)instance).setEnabled(false);
        }
    }

    public static boolean evalCheck83(Object obj) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!((GodModeModule)obj).isEnabled()) {
            return false;
        }

        if (((GodModeModule)obj).state518 == null) {
            return false;
        }

        Object obj2 = ((GodModeModule)obj).state518;
        LocalPlayer player = minecraft.player;
        if (obj2 != player) {
            return false;
        }

        Object obj3 = ((GodModeModule)obj).state519;
        ClientLevel level = minecraft.level;
        return obj3 == level;
    }

    public static Object resolveObject513() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<GodModeModule> clazz = GodModeModule.class;
        return (GodModeModule)instance.getByClass(clazz);
    }

    public record VisualState(
        Vec3 position, Vec3 velocity, float yaw, float pitch, float oldYaw, float oldPitch, double fallDistance, boolean onGround, boolean noPhysics
    ) {
        public static GodModeModule.VisualState of(LocalPlayer var0_arg) {
            Object obj = var0_arg;
            Vec3 vec = ((LocalPlayer)obj).position();
            Vec3 deltaMovement = ((LocalPlayer)obj).getDeltaMovement();
            float yRot = ((LocalPlayer)obj).getYRot();
            float xRot = ((LocalPlayer)obj).getXRot();
            float yRotO = ((LocalPlayer)obj).yRotO;
            float xRotO = ((LocalPlayer)obj).xRotO;
            double fallDistance = ((LocalPlayer)obj).fallDistance;
            boolean flag = ((LocalPlayer)obj).onGround();
            boolean noPhysics = ((LocalPlayer)obj).noPhysics;
            return (GodModeModule.VisualState)(new GodModeModule.VisualState(vec, deltaMovement, yRot, xRot, yRotO, xRotO, fallDistance, flag, noPhysics));
                }

        public void restore(LocalPlayer player) {
            restoreImpl(this, player);
        }

        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText129((GodModeModule.VisualState)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum210((GodModeModule.VisualState)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public Vec3 position() {
            return (Vec3)positionImpl(this);
        }

        public Vec3 velocity() {
            Object instance = this;
            return (Vec3)(((GodModeModule.VisualState)instance).velocity);
                }

        public float yaw() {
            return yawImpl(this);
        }

        public float pitch() {
            return pitchImpl(this);
        }

        public float oldYaw() {
            Object instance = this;
            return ((GodModeModule.VisualState)instance).oldYaw;
                }

        public float oldPitch() {
            Object instance = this;
            return ((GodModeModule.VisualState)instance).oldPitch;
                }

        public double fallDistance() {
            Object instance = this;
            return ((GodModeModule.VisualState)instance).fallDistance;
                }

        public boolean onGround() {
            Object instance = this;
            return ((GodModeModule.VisualState)instance).onGround;
                }

        public boolean noPhysics() {
            Object instance = this;
            return ((GodModeModule.VisualState)instance).noPhysics;
                }

        private static String buildText129(GodModeModule.VisualState visualState) {
            return RecordSupport.toString(
                visualState,
                GodModeModule.VisualState.class,
                "position;velocity;yaw;pitch;oldYaw;oldPitch;fallDistance;onGround;noPhysics",
                "1:position\n1:velocity\n1:yaw\n1:pitch\n1:oldYaw\n1:oldPitch\n1:fallDistance\n1:onGround\n1:noPhysics"
            );
        }

        private static int calcNum210(GodModeModule.VisualState visualState) {
            return RecordSupport.hashCode(
                visualState,
                GodModeModule.VisualState.class,
                "position;velocity;yaw;pitch;oldYaw;oldPitch;fallDistance;onGround;noPhysics",
                "1:position\n1:velocity\n1:yaw\n1:pitch\n1:oldYaw\n1:oldPitch\n1:fallDistance\n1:onGround\n1:noPhysics"
            );
        }

        private static boolean evalCheck488(GodModeModule.VisualState visualState, Object obj) {
            return RecordSupport.equals(
                visualState,
                obj,
                GodModeModule.VisualState.class,
                "position;velocity;yaw;pitch;oldYaw;oldPitch;fallDistance;onGround;noPhysics",
                "1:position\n1:velocity\n1:yaw\n1:pitch\n1:oldYaw\n1:oldPitch\n1:fallDistance\n1:onGround\n1:noPhysics"
            );
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck488((GodModeModule.VisualState)instance, obj);
        }

        public static float pitchImpl(Object instance) {
            return ((GodModeModule.VisualState)instance).pitch;
        }

        public static Object positionImpl(Object instance) {
            return ((GodModeModule.VisualState)instance).position;
        }

        public static void restoreImpl(Object instance, Object obj) {
            Vec3 position = ((GodModeModule.VisualState)instance).position;
            ((LocalPlayer)obj).setPos(position);
            Vec3 velocity = ((GodModeModule.VisualState)instance).velocity;
            ((LocalPlayer)obj).setDeltaMovement(velocity);
            float yaw = ((GodModeModule.VisualState)instance).yaw;
            ((LocalPlayer)obj).setYRot(yaw);
            float pitch = ((GodModeModule.VisualState)instance).pitch;
            ((LocalPlayer)obj).setXRot(pitch);
            float yRotO = ((GodModeModule.VisualState)instance).oldYaw;
            ((LocalPlayer)obj).yRotO = yRotO;
            float xRotO = ((GodModeModule.VisualState)instance).oldPitch;
            ((LocalPlayer)obj).xRotO = xRotO;
            double fallDistance = ((GodModeModule.VisualState)instance).fallDistance;
            ((LocalPlayer)obj).fallDistance = fallDistance;
            boolean onGround = ((GodModeModule.VisualState)instance).onGround;
            ((LocalPlayer)obj).setOnGround(onGround);
            boolean noPhysics = ((GodModeModule.VisualState)instance).noPhysics;
            ((LocalPlayer)obj).noPhysics = noPhysics;
        }

        public static float yawImpl(Object instance) {
            return ((GodModeModule.VisualState)instance).yaw;
        }
    }
}
