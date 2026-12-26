package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.ModuleRegistry;

import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import java.util.Objects;

public final class NavigationController {
    private static final Object INSTANCE;
    private static final boolean enabled378 = true;
    private static final boolean enabled379 = true;
    private static final boolean enabled380 = true;
    private static final boolean enabled381 = true;
    private static final boolean enabled382 = true;
    private static final boolean enabled383 = true;
    private static final boolean enabled384 = true;
    public static final int count983 = 5;
    private static final int count984 = 60;
    private boolean enabled;
    private final NavigationCostModel costModel;
    private final NavigationController$NavInput navigationInput;
    private final NavigationLookController lookController;
    private final CollisionPathPlanner collisionPlanner;
    private Object state497;
    private double requestedSteerSpeed;
    private double coord241;
    private static final double coord242 = 1.0;
    private Object savedInput;
    private int goalX;
    private int goalY;
    private int goalZ;
    private boolean autoGoalHeight;
    private boolean pathActive;
    private double goalRadius;
    private Object followedPlayerName;
    private Object search;
    private Object path;
    private boolean pathComplete;
    private Object steerOwner;
    private Object steerTarget;
    private boolean temporarilyEnabledForSteering;
    private Object pathOwner;
    private long lastOwnedPathStopMillis;
    private int pathIndex;
    private int ticks;
    private int searchStartedTick;
    private int count985;
    private int count986;
    private double coord243;
    private float ratio1310;
    private float ratio1311;
    private boolean enabled385;
    private boolean enabled386;
    private int count987;
    private boolean enabled387;
    private boolean enabled388;
    private int count988;
    private Object state498;
    private Object state499;
    private double coord244;

    private NavigationController() {
        this.costModel = new NavigationCostModel();
        this.navigationInput = new NavigationController$NavInput(this);
        this.lookController = new NavigationLookController();
        this.collisionPlanner = new CollisionPathPlanner();
        this.coord243 = Double.MAX_VALUE;
    }

    public static NavigationController get() {
        return (NavigationController)getImpl();
    }

    public boolean isActive() {
        return isActiveImpl(this);
    }

    public void goTo(int x, int y, int z, boolean autoHeight) {
        goToImpl(this, x, y, z, autoHeight);
    }

    public void follow(String playerName) {
        followImpl(this, playerName);
    }

    public void stop(String message) {
        stopImpl(this, message);
    }

    public boolean requestSteering(Object owner, Vec3 target) {
        return requestSteeringImpl(this, owner, target);
    }

    public boolean requestSteeringSpeed(Object owner, Vec3 target_arg, double speed) {
        Object instance = this;
        Object target = target_arg;
        if (!requestSteeringImpl(instance, owner, target)) {
            return false;
        }

        double requestedSteerSpeed = Math.max(0.0, speed);
        ((NavigationController)instance).requestedSteerSpeed = requestedSteerSpeed;
        return true;
        }

    public void releaseSteering(Object owner) {
        releaseSteeringImpl(this, owner);
    }

    public boolean requestPath(Object owner, BlockPos goal, double radius) {
        return requestPathImpl(this, owner, goal, radius);
    }

    public boolean ownsPath(Object owner) {
        return ownsPathImpl(this, owner);
    }

    public void releasePath(Object owner) {
        releasePathImpl(this, owner);
    }

    public boolean ownsSteering(Object owner) {
        Object instance = this;
        return owner != null && ((NavigationController)instance).steerOwner == owner && ((NavigationController)instance).steerTarget != null;
        }

    public void update147(Minecraft mc) {
        execStep820(this, mc);
    }

    public static BlockPos startPos(LocalPlayer player, NavigationWorldQueries world) {
        return (BlockPos)startPosImpl(player, world);
    }

    public void update146(Minecraft mc) {
        execStep795(this, mc);
    }

    public String status() {
        return (String)statusImpl(this);
    }

    public void render(LevelRenderContext context) {
        renderImpl(this, context);
    }

    public static void followImpl(Object instance, Object playerName) {
        Object obj = resolveObject627(playerName);
        if (obj == null) {
            execStep522(("Игрок " + playerName + " не найден рядом"));
        } else {
            String followedPlayerName = ((Player)obj).getGameProfile().name();
            ((NavigationController)instance).followedPlayerName = followedPlayerName;
            BlockPos pos = ((Player)obj).blockPosition();
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();
            execStep73(instance, x, y, z, false, 2.5);
            Object followedPlayerName2 = ((NavigationController)instance).followedPlayerName;
            execStep522(("Следую за " + followedPlayerName2));
        }
    }

    public static Object getImpl() {
        return INSTANCE;
    }

    public static Object startPosImpl(Object player, Object world) {
        double x = ((LocalPlayer)player).getX();
        double d = ((LocalPlayer)player).getY() + 0.25;
        double z = ((LocalPlayer)player).getZ();
        BlockPos pos = BlockPos.containing(x, d, z);
        int x2 = pos.getX();
        int y = pos.getY();
        int z2 = pos.getZ();
        if (!NavigationWorldQueries.standableImpl(world, x2, y, z2)) {
            int x3 = pos.getX();
            int i = pos.getY() + 1;
            int z3 = pos.getZ();
            if (NavigationWorldQueries.standableImpl(world, x3, i, z3)) {
                return pos.above();
            }
        }

        return pos;
    }

    public static Object statusImpl(Object instance) {
        LocalPlayer player = Minecraft.getInstance().player;
        Object search = ((NavigationController)instance).search;
        boolean flag = search != null;
        Object path = ((NavigationController)instance).path;
        int i;
        if (path == null) {
            i = -1;
        } else {
            i = ((List)((NavigationController)instance).path).size();
        }

        int obj;
        boolean flag2;
        boolean flag3;
        label47: {
            obj = ((NavigationController)instance).pathIndex;
            flag2 = ((NavigationController)instance).pathComplete;
            if (player != null) {
                ClientInput input = player.input;
                NavigationController$NavInput navigationInput = ((NavigationController)instance).navigationInput;
                if (input == navigationInput) {
                    flag3 = true;
                    break label47;
                }
            }

            flag3 = false;
        }

        String obj2 = ("search=" + flag + " path=" + i + " index=" + obj + " complete=" + flag2 + " input=" + flag3);
        StringBuilder stringBuilder = new StringBuilder(obj2);
        if (player != null && player.input != null) {
            StringBuilder obj3 = stringBuilder.append(" keys=");
            Input keyPresses = player.input.keyPresses;
            obj3.append(keyPresses);
        }

        if (((NavigationController)instance).path != null) {
            int obj4 = ((NavigationController)instance).pathIndex + 1;
            int i2 = ((List)((NavigationController)instance).path).size();
            if (obj4 < i2) {
                Object path2 = ((NavigationController)instance).path;
                int i3 = ((NavigationController)instance).pathIndex + 1;
                Object obj5 = ((List)path2).get(i3);
                NavigationPathSearch.Node node = (NavigationPathSearch.Node)obj5;
                StringBuilder sb = stringBuilder.append(" next=");
                int x = node.x;
                StringBuilder sb2 = sb.append(x).append(',');
                int y = node.y;
                StringBuilder sb3 = sb2.append(y).append(',');
                int z = node.z;
                StringBuilder sb4 = sb3.append(z).append(' ');
                NavigationMoveKind moveKind = node.moveKind;
                sb4.append(moveKind);
            }
        }

        if (((NavigationController)instance).path != null && ((List)((NavigationController)instance).path).size() < 80) {
            stringBuilder.append(" route=");

            for (Object obj6 : (List)((NavigationController)instance).path) {
                NavigationPathSearch.Node obj7 = (NavigationPathSearch.Node)obj6;
                int x2 = obj7.x;
                StringBuilder sb5 = stringBuilder.append(x2).append(',');
                int y2 = obj7.y;
                StringBuilder sb6 = sb5.append(y2).append(',');
                int z2 = obj7.z;
                sb6.append(z2).append(' ');
            }
        }

        return stringBuilder.toString();
    }

    public static void goToImpl(Object instance, int x, int y, int z, boolean autoHeight) {
        boolean obj = autoHeight;
        ((NavigationController)instance).followedPlayerName = null;
        execStep73(instance, x, y, z, autoHeight, 0.5);
        String str;
        if (obj) {
            str = "";
        } else {
            str = (" " + y);
        }

        execStep522(("Иду к " + x + str + " " + z));
    }

    public static boolean isActiveImpl(Object instance) {
        return ((NavigationController)instance).enabled && !ModuleSuspension.isSuspended();
    }

    public static boolean ownsPathImpl(Object instance, Object owner) {
        return owner != null && ((NavigationController)instance).pathOwner == owner && ((NavigationController)instance).pathActive;
    }

    public static void releaseSteeringImpl(Object instance, Object owner) {
        if (owner != null && ((NavigationController)instance).steerOwner == owner) {
            boolean temporarilyEnabledForSteering = ((NavigationController)instance).temporarilyEnabledForSteering;
            ((NavigationController)instance).coord241 = 0.0;
            ((NavigationController)instance).requestedSteerSpeed = 0.0;
            ((NavigationController)instance).steerOwner = null;
            ((NavigationController)instance).steerTarget = null;
            ((NavigationController)instance).temporarilyEnabledForSteering = false;
            CollisionPathPlanner.resetImpl(((NavigationController)instance).collisionPlanner);
            ((NavigationController)instance).enabled386 = false;
            ((NavigationController)instance).enabled385 = false;
            execStep456(instance);
            if (temporarilyEnabledForSteering && isActiveImpl(instance)) {
                execStep544(instance, false);
            }
        }
    }

    public static void releasePathImpl(Object instance, Object owner) {
        if (owner != null && ((NavigationController)instance).pathOwner == owner) {
            ((NavigationController)instance).pathOwner = null;
            ((NavigationController)instance).pathActive = false;
            ((NavigationController)instance).search = null;
            ((NavigationController)instance).path = null;
            execStep456(instance);
            if (isActiveImpl(instance) && ((NavigationController)instance).steerTarget == null) {
                execStep544(instance, false);
            }
        }
    }

    public static boolean requestSteeringImpl(Object instance, Object owner, Object target) {
        if (owner == null
            || target == null
            || !Double.isFinite(((Vec3)target).x)
            || !Double.isFinite(((Vec3)target).y)
            || !Double.isFinite(((Vec3)target).z)
            || ((NavigationController)instance).pathActive
            || ((NavigationController)instance).path != null
            || ((NavigationController)instance).search != null) {
            return false;
        }

        if (((NavigationController)instance).steerOwner != null && ((NavigationController)instance).steerOwner != owner) {
            return false;
        }

        boolean active = isActiveImpl(instance);
        if (((NavigationController)instance).steerOwner != owner) {
            CollisionPathPlanner.resetImpl(((NavigationController)instance).collisionPlanner);
        }

        ((NavigationController)instance).steerOwner = owner;
        ((NavigationController)instance).steerTarget = target;
        if (!active) {
            ((NavigationController)instance).temporarilyEnabledForSteering = true;
            ((NavigationController)instance).enabled386 = false;
            ((NavigationController)instance).enabled385 = false;
            NavigationLookController.resetImpl(((NavigationController)instance).lookController);
            execStep544(instance, true);
        }

        return isActiveImpl(instance) && ((NavigationController)instance).steerOwner == owner;
    }

    public static boolean requestPathImpl(Object instance, Object owner, Object goal, double radius) {
        if (owner == null || goal == null) {
            return false;
        }

        if (((NavigationController)instance).steerTarget != null && ((NavigationController)instance).steerOwner != owner) {
            return false;
        }

        if (((NavigationController)instance).pathActive && ((NavigationController)instance).pathOwner != owner) {
            return false;
        }

        if (((NavigationController)instance).steerOwner == owner) {
            releaseSteeringImpl(instance, owner);
        }

        if (((NavigationController)instance).pathActive && ((NavigationController)instance).pathOwner == owner) {
            int x = ((BlockPos)goal).getX();
            int goalX = ((NavigationController)instance).goalX;
            int i = Math.abs(x - goalX);
            int z = ((BlockPos)goal).getZ();
            int goalZ = ((NavigationController)instance).goalZ;
            int i2 = Math.abs(z - goalZ);
            int i3 = i + i2;
            int y = ((BlockPos)goal).getY();
            int goalY = ((NavigationController)instance).goalY;
            int i4 = Math.abs(y - goalY);
            if (i3 + i4 <= 1) {
                return true;
            }
        } else {
            long obj = System.currentTimeMillis();
            long lastOwnedPathStopMillis = ((NavigationController)instance).lastOwnedPathStopMillis;
            if (Long.compare(obj - lastOwnedPathStopMillis, 2000L) < 0) {
                return false;
            }
        }

        ((NavigationController)instance).followedPlayerName = null;
        int x2 = ((BlockPos)goal).getX();
        int y2 = ((BlockPos)goal).getY();
        int z2 = ((BlockPos)goal).getZ();
        execStep73(instance, x2, y2, z2, false, radius);
        ((NavigationController)instance).pathOwner = owner;
        return true;
    }

    public static void stopImpl(Object instance, Object message) {
        Object obj = message;
        if (((NavigationController)instance).pathOwner != null) {
            if (!"Прибыл на место".equals(message)) {
                long lastOwnedPathStopMillis = System.currentTimeMillis();
                ((NavigationController)instance).lastOwnedPathStopMillis = lastOwnedPathStopMillis;
            }

            ((NavigationController)instance).pathOwner = null;
            obj = null;
        }

        ((NavigationController)instance).pathActive = false;
        ((NavigationController)instance).followedPlayerName = null;
        ((NavigationController)instance).search = null;
        ((NavigationController)instance).path = null;
        ((NavigationController)instance).steerOwner = null;
        ((NavigationController)instance).steerTarget = null;
        ((NavigationController)instance).temporarilyEnabledForSteering = false;
        execStep456(instance);
        if (isActiveImpl(instance)) {
            execStep544(instance, false);
        }

        if (obj != null) {
            execStep522(obj);
        }
    }

    public static void renderImpl(Object instance, Object context) {
        Object obj = instance;
        if (isActiveImpl(instance) && ((NavigationController)instance).path != null && ((List)((NavigationController)instance).path).size() >= 2) {
            Vec3 pos = ((LevelRenderContext)context).levelState().cameraRenderState.pos;
            int i = ((NavigationController)instance).pathIndex - 1;
            int i2 = Math.max(0, i);
            int i3 = ((List)((NavigationController)instance).path).size() - 1 - i2;
            if (i3 > 0) {
                int obj2 = i3 * 12;
                float[] floats = new float[obj2];
                int i4 = i3 * 8;
                float[] floats2 = new float[i4];
                int i5 = i3 * 4;
                int[] ints = new int[i5];
                int i6 = RenderColors.themeRgbPair()[0];
                int i7 = 0;

                while (true) {
                    int obj3 = ((List)((NavigationController)obj).path).size() - 1;
                    if (i2 >= obj3) {
                        SubmitNodeCollector obj8 = ((LevelRenderContext)context).submitNodeCollector();
                        PoseStack poseStack2 = ((LevelRenderContext)context).poseStack();
                        RenderType renderType = ClientRenderTypes.line();
                        ClientRenderTypes.submitQuads(obj8, poseStack2, renderType, floats, floats2, ints, 0, i7);
                        return;
                    }

                    Object obj4 = ((List)((NavigationController)obj).path).get(i2);
                    NavigationPathSearch.Node node = (NavigationPathSearch.Node)obj4;
                    Object path = ((NavigationController)obj).path;
                    int i8 = i2 + 1;
                    Object obj5 = ((List)path).get(i8);
                    NavigationPathSearch.Node node2 = (NavigationPathSearch.Node)obj5;
                    double d = node.x + 0.5;
                    double x = pos.x;
                    float f = (float)(d - x);
                    double d2 = node.y + 0.08;
                    double y = pos.y;
                    float f2 = (float)(d2 - y);
                    double d3 = node.z + 0.5;
                    double z = pos.z;
                    float f3 = (float)(d3 - z);
                    Vector3f vector3f = new Vector3f(f, f2, f3);
                    double d4 = node2.x + 0.5;
                    double x2 = pos.x;
                    float f4 = (float)(d4 - x2);
                    double d5 = node2.y + 0.08;
                    double y2 = pos.y;
                    float f5 = (float)(d5 - y2);
                    double d6 = node2.z + 0.5;
                    double z2 = pos.z;
                    float f6 = (float)(d6 - z2);
                    Vector3f vector3f2 = new Vector3f(f4, f5, f6);
                    Vector3f vector3f4 = new Vector3f(vector3f2).sub(vector3f);
                    Vector3f vector3f5 = new Vector3f(vector3f).add(vector3f2);
                    float f7 = -0.5F;
                    Vector3f vector3f6 = vector3f5.mul(f7);
                    Vector3f vector3f3 = new Vector3f();
                    Vector3f vector3f7 = vector3f4.cross(vector3f6, vector3f3);
                    float f8 = vector3f7.lengthSquared();
                    int i9 = f8 != 1.0E-6F ? (!Float.isNaN(f8) && !Float.isNaN(1.0E-6F) ? Float.compare(f8, 1.0E-6F) : 1) : 0;
                    if (i9 < 0) {
                        vector3f7.set(0.0F, 0.0F, 1.0F);
                    }

                    vector3f7.normalize().mul(0.06F);
                    int pathIndex = ((NavigationController)obj).pathIndex;
                    float f9;
                    if (i2 < pathIndex) {
                        f9 = 0.35F;
                    } else {
                        f9 = 1.0F;
                    }

                    int obj6 = RenderColors.withOpacity(0.85F * f9, i6);
                    float[][] floats3 = new float[4][];
                    float[] floats4 = new float[3];
                    float x3 = vector3f.x;
                    float x4 = vector3f7.x;
                    float f10 = x3 - x4;
                    floats4[0] = f10;
                    float y3 = vector3f.y;
                    float y4 = vector3f7.y;
                    float f11 = y3 - y4;
                    floats4[1] = f11;
                    float z3 = vector3f.z;
                    float z4 = vector3f7.z;
                    float f12 = z3 - z4;
                    floats4[2] = f12;
                    ((Object[])floats3)[0] = floats4;
                    float[] floats5 = new float[3];
                    float x5 = vector3f.x;
                    float x6 = vector3f7.x;
                    float f13 = x5 + x6;
                    floats5[0] = f13;
                    float y5 = vector3f.y;
                    float y6 = vector3f7.y;
                    float f14 = y5 + y6;
                    floats5[1] = f14;
                    float z5 = vector3f.z;
                    float z6 = vector3f7.z;
                    float f15 = z5 + z6;
                    floats5[2] = f15;
                    ((Object[])floats3)[1] = floats5;
                    float[] floats6 = new float[3];
                    float x7 = vector3f2.x;
                    float x8 = vector3f7.x;
                    float f16 = x7 + x8;
                    floats6[0] = f16;
                    float y7 = vector3f2.y;
                    float y8 = vector3f7.y;
                    float f17 = y7 + y8;
                    floats6[1] = f17;
                    float z7 = vector3f2.z;
                    float z8 = vector3f7.z;
                    float f18 = z7 + z8;
                    floats6[2] = f18;
                    ((Object[])floats3)[2] = floats6;
                    float[] floats7 = new float[3];
                    float x9 = vector3f2.x;
                    float x10 = vector3f7.x;
                    float f19 = x9 - x10;
                    floats7[0] = f19;
                    float y9 = vector3f2.y;
                    float y10 = vector3f7.y;
                    float f20 = y9 - y10;
                    floats7[1] = f20;
                    float z9 = vector3f2.z;
                    float z10 = vector3f7.z;
                    float f21 = z9 - z10;
                    floats7[2] = f21;
                    ((Object[])floats3)[3] = floats7;
                    float[][] floats8 = new float[4][];
                    float[] floats9 = new float[]{0.0F, 0.0F};
                    ((Object[])floats8)[0] = floats9;
                    float[] floats10 = new float[]{0.0F, 1.0F};
                    ((Object[])floats8)[1] = floats10;
                    float[] floats11 = new float[]{1.0F, 1.0F};
                    ((Object[])floats8)[2] = floats11;
                    float[] floats12 = new float[]{1.0F, 0.0F};
                    ((Object[])floats8)[3] = floats12;

                    for (int i10 = 0; i10 < 4; i10++) {
                        int obj7 = i7 * 3;
                        float f22 = ((float[])((Object[])floats3)[i10])[0];
                        floats[obj7] = f22;
                        int i11 = i7 * 3 + 1;
                        float f23 = ((float[])((Object[])floats3)[i10])[1];
                        floats[i11] = f23;
                        int i12 = i7 * 3 + 2;
                        float f24 = ((float[])((Object[])floats3)[i10])[2];
                        floats[i12] = f24;
                        int i13 = i7 * 2;
                        float f25 = ((float[])((Object[])floats8)[i10])[0];
                        floats2[i13] = f25;
                        int i14 = i7 * 2 + 1;
                        float f26 = ((float[])((Object[])floats8)[i10])[1];
                        floats2[i14] = f26;
                        int i15 = i7++;
                        ints[i15] = obj6;
                    }

                    i2++;
                }
            }
        }
    }

    public static void execStep795(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        int ticks = ((NavigationController)obj).ticks + 1;
        ((NavigationController)obj).ticks = ticks;
        if (player != null) {
            ClientLevel level = ((Minecraft)obj2).level;
            if (level != null && (((NavigationController)obj).pathActive || ((NavigationController)obj).steerTarget != null)) {
                if (!((Minecraft)obj2).options.keyUp.isDown()
                    && !((Minecraft)obj2).options.keyDown.isDown()
                    && !((Minecraft)obj2).options.keyLeft.isDown()
                    && !((Minecraft)obj2).options.keyRight.isDown()) {
                    if (((NavigationController)obj).steerTarget != null) {
                        ClientInput input = player.input;
                        NavigationController$NavInput navigationInput = ((NavigationController)obj).navigationInput;
                        if (input != navigationInput) {
                            ClientInput input2 = player.input;
                            ((NavigationController)obj).savedInput = input2;
                            NavigationController$NavInput input3 = ((NavigationController)obj).navigationInput;
                            player.input = input3;
                        }

                        if (((NavigationController)obj).enabled385) {
                            NavigationLookController lookController = ((NavigationController)obj).lookController;
                            float f = ((NavigationController)obj).ratio1310;
                            float f2 = ((NavigationController)obj).ratio1311;
                            NavigationLookController.turnImpl(lookController, player, f, f2);
                        }

                        return;
                    }

                    NavigationCostModel costModel = ((NavigationController)obj).costModel;
                    long l = System.currentTimeMillis();
                    NavigationCostModel.decayImpl(costModel, l);
                    if (((NavigationController)obj).followedPlayerName != null) {
                        int ticks2 = ((NavigationController)obj).ticks;
                        int i = ((NavigationController)obj).count986;
                        if (ticks2 - i >= 20) {
                            int ticks3 = ((NavigationController)obj).ticks;
                            ((NavigationController)obj).count986 = ticks3;
                            Object obj3 = resolveObject627(((NavigationController)obj).followedPlayerName);
                            if (obj3 == null) {
                                String obj4 = ((((NavigationController)obj).followedPlayerName) + " пропал из виду");
                                stopImpl(obj, obj4);
                                return;
                            }

                            BlockPos obj5 = ((Player)obj3).blockPosition();
                            int x = obj5.getX();
                            int goalX = ((NavigationController)obj).goalX;
                            int i2 = Math.abs(x - goalX);
                            int z = obj5.getZ();
                            int goalZ = ((NavigationController)obj).goalZ;
                            int i3 = Math.abs(z - goalZ);
                            int i4 = i2 + i3;
                            int y = obj5.getY();
                            int goalY = ((NavigationController)obj).goalY;
                            int i5 = Math.abs(y - goalY);
                            if (i4 + i5 > 3) {
                                int x2 = obj5.getX();
                                ((NavigationController)obj).goalX = x2;
                                int y2 = obj5.getY();
                                ((NavigationController)obj).goalY = y2;
                                int z2 = obj5.getZ();
                                ((NavigationController)obj).goalZ = z2;
                                execStep470(obj);
                            }
                        }
                    }

                    if (((NavigationController)obj).search != null && NavigationPathSearch.stepImpl(((NavigationController)obj).search, 6000)) {
                        Object pathResult = NavigationPathSearch.pathImpl(((NavigationController)obj).search);
                        ((NavigationController)obj).path = pathResult;
                        boolean reachedResult = NavigationPathSearch.reachedImpl(((NavigationController)obj).search);
                        ((NavigationController)obj).pathComplete = reachedResult;
                        ((NavigationController)obj).search = null;
                        ((NavigationController)obj).pathIndex = 0;
                        int ticks4 = ((NavigationController)obj).ticks;
                        ((NavigationController)obj).count985 = ticks4;
                        int searchStartedTick = ((NavigationController)obj).ticks;
                        ((NavigationController)obj).searchStartedTick = searchStartedTick;
                        double maxValue = Double.MAX_VALUE;
                        ((NavigationController)obj).coord243 = maxValue;
                        if (((List)((NavigationController)obj).path).size() <= 1
                            && !((NavigationController)obj).pathComplete
                            && ((NavigationController)obj).followedPlayerName == null) {
                            stopImpl(obj, "Путь не найден");
                            return;
                        }
                    }

                    ClientInput input4 = player.input;
                    NavigationController$NavInput navigationInput2 = ((NavigationController)obj).navigationInput;
                    if (input4 != navigationInput2 && ((NavigationController)obj).path != null) {
                        ClientInput input5 = player.input;
                        ((NavigationController)obj).savedInput = input5;
                        NavigationController$NavInput input6 = ((NavigationController)obj).navigationInput;
                        player.input = input6;
                    }

                    if (((NavigationController)obj).path == null) {
                        return;
                    }

                    Vec3 obj6 = player.position();
                    if (((NavigationController)obj).enabled385) {
                        NavigationLookController lookController2 = ((NavigationController)obj).lookController;
                        float f3 = ((NavigationController)obj).ratio1310;
                        float f4 = ((NavigationController)obj).ratio1311;
                        NavigationLookController.turnImpl(lookController2, player, f3, f4);
                    }

                    if (((NavigationController)obj).enabled387 && ((NavigationController)obj).state499 != null && player.isSprinting() && !player.horizontalCollision) {
                        int obj7 = ((NavigationController)obj).count988 + 1;
                        ((NavigationController)obj).count988 = obj7;
                        if (obj7 > 8) {
                            NavigationCostModel costModel2 = ((NavigationController)obj).costModel;
                            Object obj8 = ((NavigationController)obj).state498;
                            boolean flag = ((NavigationController)obj).enabled388;
                            double x3 = obj6.x;
                            double x4 = ((Vec3)((NavigationController)obj).state499).x;
                            double d = x3 - x4;
                            double z3 = obj6.z;
                            double z4 = ((Vec3)((NavigationController)obj).state499).z;
                            double d2 = z3 - z4;
                            float f5 = (float)Math.hypot(d, d2);
                            NavigationCostModel.observeGaitImpl(costModel2, obj8, flag, f5);
                        }
                    }

                    ((NavigationController)obj).state499 = obj6;
                    Object path = ((NavigationController)obj).path;
                    int i6 = ((List)((NavigationController)obj).path).size() - 1;
                    Object obj9 = ((List)path).get(i6);
                    NavigationPathSearch.Node node = (NavigationPathSearch.Node)obj9;
                    double x5 = obj6.x;
                    double d3 = node.x + 0.5;
                    double d4 = x5 - d3;
                    double z5 = obj6.z;
                    double d5 = node.z + 0.5;
                    double d6 = z5 - d5;
                    double d7 = Math.hypot(d4, d6);
                    int pathIndex = ((NavigationController)obj).pathIndex;
                    int i7 = ((List)((NavigationController)obj).path).size() - 1;
                    if (pathIndex >= i7) {
                        int obj10 = d7 != 0.6 ? (!Double.isNaN(d7) && !Double.isNaN(0.6) ? Double.compare(d7, 0.6) : 1) : 0;
                        if (obj10 < 0) {
                            double y3 = obj6.y;
                            double y5 = node.y;
                            double d8 = Math.abs(y3 - y5);
                            int i8 = d8 != 1.2 ? (!Double.isNaN(d8) && !Double.isNaN(1.2) ? Double.compare(d8, 1.2) : 1) : 0;
                            if (i8 < 0) {
                                if (((NavigationController)obj).pathComplete) {
                                    if (((NavigationController)obj).followedPlayerName != null) {
                                        ((NavigationController)obj).path = null;
                                        return;
                                    }

                                    stopImpl(obj, "Прибыл на место");
                                } else if (((NavigationController)obj).search == null) {
                                    execStep470(obj);
                                }

                                return;
                            }
                        }
                    }

                    Object path2 = ((NavigationController)obj).path;
                    int i9 = ((NavigationController)obj).pathIndex + 1;
                    int i10 = ((List)((NavigationController)obj).path).size() - 1;
                    int i11 = Math.min(i9, i10);
                    Object obj11 = ((List)path2).get(i11);
                    NavigationPathSearch.Node node2 = (NavigationPathSearch.Node)obj11;
                    double d9 = node2.x + 0.5;
                    double y6 = node2.y;
                    double d10 = node2.z + 0.5;
                    Vec3 vec3 = new Vec3(d9, y6, d10);
                    double d11 = obj6.distanceTo(vec3);
                    double d12 = ((NavigationController)obj).coord243 - 0.1;
                    int i12 = d11 != d12 ? (!Double.isNaN(d11) && !Double.isNaN(d12) ? Double.compare(d11, d12) : 1) : 0;
                    if (i12 < 0) {
                        ((NavigationController)obj).coord243 = d11;
                        int searchStartedTick2 = ((NavigationController)obj).ticks;
                        ((NavigationController)obj).searchStartedTick = searchStartedTick2;
                    }

                    boolean obj13;
                    label145: {
                        int obj12 = d11 != 4.0 ? (!Double.isNaN(d11) && !Double.isNaN(4.0) ? Double.compare(d11, 4.0) : -1) : 0;
                        if (obj12 <= 0) {
                            double y4 = obj6.y;
                            double d13 = node2.y - 3.5;
                            int i13 = y4 != d13 ? (!Double.isNaN(y4) && !Double.isNaN(d13) ? Double.compare(y4, d13) : 1) : 0;
                            if (i13 >= 0) {
                                obj13 = false;
                                break label145;
                            }
                        }

                        obj13 = true;
                    }

                    if (((NavigationController)obj).search == null) {
                        int ticks5 = ((NavigationController)obj).ticks;
                        int searchStartedTick3 = ((NavigationController)obj).searchStartedTick;
                        if (ticks5 - searchStartedTick3 > 40 || obj13) {
                            if (!obj13) {
                                NavigationCostModel costModel3 = ((NavigationController)obj).costModel;
                                long keyResult = NavigationPathSearch.Node.keyImpl(node2);
                                NavigationCostModel.stuckImpl(costModel3, keyResult);
                                NavigationCostModel costModel4 = ((NavigationController)obj).costModel;
                                Object path3 = ((NavigationController)obj).path;
                                int pathIndex2 = ((NavigationController)obj).pathIndex;
                                Object obj14 = ((List)path3).get(pathIndex2);
                                long keyResult2 = NavigationPathSearch.Node.keyImpl((NavigationPathSearch.Node)obj14);
                                NavigationCostModel.stuckImpl(costModel4, keyResult2);
                            }

                            execStep470(obj);
                        }
                    }

                    return;
                }

                stopImpl(obj, "Навигатор остановлен");
                return;
            }
        }

        execStep456(obj);
    }

    public static void execStep820(Object obj, Object obj2) {
        if (((Minecraft)obj2).player != null) {
            if (isActiveImpl(obj)) {
                if (((NavigationController)obj).pathActive) {
                    return;
                }

                if (((NavigationController)obj).steerTarget != null) {
                    return;
                }
            }

            NavigationLookController lookController = ((NavigationController)obj).lookController;
            LocalPlayer player = ((Minecraft)obj2).player;
            NavigationLookController.watchImpl(lookController, player);
        }
    }

    public static Object readSteerTarget(NavigationController navigationController) {
        return navigationController.steerTarget;
    }

    public static void writeValue868(NavigationController navigationController, Object obj) {
        navigationController.state497 = obj;
    }

    public static Object readValue1147(NavigationController navigationController) {
        return navigationController.state497;
    }

    public static Object readPath(NavigationController navigationController) {
        return navigationController.path;
    }

    public static boolean readPathActive(NavigationController navigationController) {
        return navigationController.pathActive;
    }

    public static void execStep73(Object obj, int i, int i2, int i3, boolean flag, double d) {
        if (((NavigationController)obj).steerTarget != null) {
            ((NavigationController)obj).steerOwner = null;
            ((NavigationController)obj).steerTarget = null;
            ((NavigationController)obj).temporarilyEnabledForSteering = false;
        }

        ((NavigationController)obj).goalX = i;
        ((NavigationController)obj).goalY = i2;
        ((NavigationController)obj).goalZ = i3;
        ((NavigationController)obj).autoGoalHeight = flag;
        ((NavigationController)obj).goalRadius = d;
        ((NavigationController)obj).pathActive = true;
        NavigationLookController.resetImpl(((NavigationController)obj).lookController);
        ((NavigationController)obj).enabled387 = false;
        ((NavigationController)obj).enabled386 = false;
        ((NavigationController)obj).enabled385 = false;
        double d2 = Math.random();
        double pi = Math.PI;
        double d3 = d2 * pi * 2.0;
        ((NavigationController)obj).coord244 = d3;
        if (!isActiveImpl(obj)) {
            execStep544(obj, true);
        }

        execStep470(obj);
    }

    public static void execStep456(Object obj) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            ClientInput input = player.input;
            NavigationController$NavInput navigationInput = ((NavigationController)obj).navigationInput;
            if (input == navigationInput && ((NavigationController)obj).savedInput != null) {
                Object input2 = ((NavigationController)obj).savedInput;
                player.input = (ClientInput)input2;
            }
        }

        ((NavigationController)obj).savedInput = null;
    }

    public static void execStep470(Object obj) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && ((NavigationController)obj).pathActive) {
            NavigationWorldQueries obj3;
            int i;
            label24: {
                Level obj2 = player.level();
                obj3 = new NavigationWorldQueries(obj2);
                if (((NavigationController)obj).autoGoalHeight) {
                    int goalX = ((NavigationController)obj).goalX;
                    int goalZ = ((NavigationController)obj).goalZ;
                    if (NavigationWorldQueries.loadedImpl(obj3, goalX, goalZ)) {
                        Level obj4 = player.level();
                        Types motionBlockingNoLeaves = Types.MOTION_BLOCKING_NO_LEAVES;
                        int goalX2 = ((NavigationController)obj).goalX;
                        int goalZ2 = ((NavigationController)obj).goalZ;
                        i = obj4.getHeight(motionBlockingNoLeaves, goalX2, goalZ2);
                        break label24;
                    }
                }

                i = ((NavigationController)obj).goalY;
            }

            Object obj5;
            NavigationCostModel navigationCostModel;
            int i2;
            int i3;
            boolean flag;
            label19: {
                obj5 = startPosImpl(player, obj3);
                navigationCostModel = ((NavigationController)obj).costModel;
                i2 = ((NavigationController)obj).goalX;
                i3 = ((NavigationController)obj).goalZ;
                if (((NavigationController)obj).autoGoalHeight) {
                    int goalX3 = ((NavigationController)obj).goalX;
                    int goalZ3 = ((NavigationController)obj).goalZ;
                    if (!NavigationWorldQueries.loadedImpl(obj3, goalX3, goalZ3)) {
                        flag = true;
                        break label19;
                    }
                }

                flag = false;
            }

            double goalRadius = ((NavigationController)obj).goalRadius;
            NavigationPathSearch search = new NavigationPathSearch(obj3, navigationCostModel, (BlockPos)obj5, i2, i, i3, flag, goalRadius, 5, true);
            ((NavigationController)obj).search = search;
            double maxValue = Double.MAX_VALUE;
            ((NavigationController)obj).coord243 = maxValue;
            int searchStartedTick = ((NavigationController)obj).ticks;
            ((NavigationController)obj).searchStartedTick = searchStartedTick;
        }
    }

    public static void execStep522(Object obj) {
        ClientCommandManager.reply((String)obj, false);
    }

    public static void execStep544(Object obj, boolean flag) {
        boolean obj2 = flag;
        if (((NavigationController)obj).enabled != obj2) {
            ((NavigationController)obj).enabled = flag;
            if (obj2) {
                execStep426(obj);
            } else {
                execStep596(obj);
            }
        }
    }

    public static Object resolveObject614(Object obj, Object obj2) {
        Object steerTarget = ((NavigationController)obj).steerTarget;
        if (steerTarget == null) {
            return null;
        }

        Vec3 obj3 = ((LocalPlayer)obj2).position();
        double d = ((Vec3)steerTarget).subtract(obj3).lengthSqr();
        int i = d != 0.12249999999999998
            ? (!Double.isNaN(d) && !Double.isNaN(0.12249999999999998) ? Double.compare(d, 0.12249999999999998) : 1)
            : 0;
        if (i < 0) {
            float yRot = ((LocalPlayer)obj2).getYRot();
            ((NavigationController)obj).ratio1310 = yRot;
            float xRot = ((LocalPlayer)obj2).getXRot();
            ((NavigationController)obj).ratio1311 = xRot;
            ((NavigationController)obj).enabled385 = true;
            ((NavigationController)obj).enabled386 = false;
            Vec3 zero = Vec3.ZERO;
            ((NavigationController)obj).state497 = zero;
            ((NavigationController)obj).coord241 = 0.0;
            Input empty = Input.EMPTY;
            Vec2 zero2 = Vec2.ZERO;
            return new NavigationController.Steer(empty, zero2);
        }

        Object aimResult = CollisionPathPlanner.aimImpl(((NavigationController)obj).collisionPlanner, obj2, steerTarget);
        Vec3 vec = ((LocalPlayer)obj2).position();
        Vec3 vec2 = ((Vec3)aimResult).subtract(vec);
        double x = vec2.x;
        double z = vec2.z;
        double d2 = Math.hypot(x, z);
        double d3 = vec2.length();
        double requestedSteerSpeed = ((NavigationController)obj).requestedSteerSpeed;
        int i2 = requestedSteerSpeed != 0.0 ? (!Double.isNaN(requestedSteerSpeed) && !Double.isNaN(0.0) ? Double.compare(requestedSteerSpeed, 0.0) : -1) : 0;
        double d4;
        if (i2 > 0) {
            d4 = ((NavigationController)obj).requestedSteerSpeed;
        } else {
            d4 = 60.0;
        }

        double obj4 = d4 / 20.0;
        if (((LocalPlayer)obj2).horizontalCollision || ((LocalPlayer)obj2).verticalCollision && !((LocalPlayer)obj2).onGround()) {
            double obj5 = Math.min(((NavigationController)obj).coord241, 0.5);
            ((NavigationController)obj).coord241 = obj5;
        }

        double obj6 = ((NavigationController)obj).coord241 + 1.0;
        double d5 = Math.min(obj4, obj6);
        ((NavigationController)obj).coord241 = d5;
        int i3 = d3 != 0.001 ? (!Double.isNaN(d3) && !Double.isNaN(0.001) ? Double.compare(d3, 0.001) : 1) : 0;
        Vec3 vec4;
        if (i3 < 0) {
            vec4 = Vec3.ZERO;
        } else {
            double obj7 = Math.min(((NavigationController)obj).coord241, d3) / d3;
            vec4 = vec2.scale(obj7);
        }

        ((NavigationController)obj).state497 = vec4;
        Abilities abilities = ((LocalPlayer)obj2).getAbilities();
        if (((LocalPlayer)obj2).onGround() && abilities.mayfly && !abilities.flying) {
            int obj8 = d3 != 2.0 ? (!Double.isNaN(d3) && !Double.isNaN(2.0) ? Double.compare(d3, 2.0) : -1) : 0;
            if (obj8 > 0) {
                double y = ((Vec3)((NavigationController)obj).state497).y;
                int i4 = y != 0.42 ? (!Double.isNaN(y) && !Double.isNaN(0.42) ? Double.compare(y, 0.42) : 1) : 0;
                if (i4 < 0) {
                    double x2 = ((Vec3)((NavigationController)obj).state497).x;
                    double z2 = ((Vec3)((NavigationController)obj).state497).z;
                    Vec3 vec3 = new Vec3(x2, 0.42, z2);
                    ((NavigationController)obj).state497 = vec3;
                }
            }
        }

        int obj9 = d2 != 0.2 ? (!Double.isNaN(d2) && !Double.isNaN(0.2) ? Double.compare(d2, 0.2) : -1) : 0;
        if (obj9 > 0) {
            double x3 = ((Vec3)aimResult).x;
            double z3 = ((Vec3)aimResult).z;
            float f = calcScalar104(obj2, x3, z3);
            ((NavigationController)obj).ratio1310 = f;
        }

        double y2 = vec2.y;
        double d6 = Math.max(0.2, d2);
        float f2 = (float)(-Math.toDegrees(Math.atan2(y2, d6)));
        float f3 = -70.0F;
        float f4 = Mth.clamp(f2, f3, 70.0F);
        ((NavigationController)obj).ratio1311 = f4;
        ((NavigationController)obj).enabled385 = true;
        int i5 = d2 != 0.35 ? (!Double.isNaN(d2) && !Double.isNaN(0.35) ? Double.compare(d2, 0.35) : 1) : 0;
        if (i5 < 0) {
            ((NavigationController)obj).enabled386 = false;
            Input empty2 = Input.EMPTY;
            Vec2 zero3 = Vec2.ZERO;
            return new NavigationController.Steer(empty2, zero3);
        }

        double x4 = ((Vec3)aimResult).x;
        double z4 = ((Vec3)aimResult).z;
        float f5 = calcScalar104(obj2, x4, z4);
        float f6 = calcScalar142(obj2);
        float f7 = Mth.wrapDegrees(f5 - f6);
        int i6 = Math.round(f7 / 45.0F);
        if (i6 == -4) {
            i6 = 4;
        }

        if (((NavigationController)obj).enabled386) {
            float obj10 = ((NavigationController)obj).count987 * 45.0F;
            float f8 = Math.abs(Mth.wrapDegrees(f7 - obj10));
            int i7 = f8 != 31.0F ? (!Float.isNaN(f8) && !Float.isNaN(31.0F) ? Float.compare(f8, 31.0F) : 1) : 0;
            if (i7 < 0) {
                i6 = ((NavigationController)obj).count987;
            }
        }

        ((NavigationController)obj).count987 = i6;
        ((NavigationController)obj).enabled386 = true;
        int i8 = Math.abs(i6);
        boolean flag = i8 <= 1;
        int i9 = Math.abs(i6);
        boolean flag2 = i9 >= 3;
        boolean flag3;
        if (i6 <= -1 && i6 >= -3) {
            flag3 = true;
        } else {
            flag3 = false;
        }

        boolean obj11;
        if (i6 >= 1 && i6 <= 3) {
            obj11 = true;
        } else {
            obj11 = false;
        }

        Input input = new Input(flag, flag2, flag3, obj11, false, false, false);
        Vec2 zero4 = Vec2.ZERO;
        return new NavigationController.Steer(input, zero4);
    }

    public static Object resolveObject627(Object obj) {
        Object obj2 = obj;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return null;
        }

        for (Object obj3 : minecraft.level.players()) {
            Player obj4 = (Player)obj3;
            boolean flag = obj4.getGameProfile().name().equalsIgnoreCase((String)obj2);
            if (flag) {
                return obj4;
            }
        }

        return null;
    }

    public static Object resolveObject652(Object obj, Object obj2) {
        execStep603(obj, obj2);
        Vec3 vec = ((LocalPlayer)obj2).position();
        double d = ((LocalPlayer)obj2).getDeltaMovement().horizontalDistance();
        int pathIndex = ((NavigationController)obj).pathIndex;
        int i = ((List)((NavigationController)obj).path).size() - 1;
        Object obj4;
        if (pathIndex < i) {
            double obj3 = d * 5.5;
            double d2 = 1.1 + obj3;
            obj4 = resolveObject78(obj, obj2, d2);
        } else {
            obj4 = null;
        }

        execStep926(obj, obj2, obj4);
        if (obj4 == null) {
            NavigationPathSearch.Node obj6;
            boolean flag;
            label119: {
                ((NavigationController)obj).enabled387 = false;
                Object path = ((NavigationController)obj).path;
                int i2 = ((List)((NavigationController)obj).path).size() - 1;
                Object obj5 = ((List)path).get(i2);
                obj6 = (NavigationPathSearch.Node)obj5;
                double d3 = obj6.x + 0.5;
                double x = vec.x;
                double d4 = d3 - x;
                double d5 = obj6.z + 0.5;
                double z = vec.z;
                double d6 = d5 - z;
                double d7 = Math.hypot(d4, d6);
                int i3 = d7 != 0.2 ? (!Double.isNaN(d7) && !Double.isNaN(0.2) ? Double.compare(d7, 0.2) : 1) : 0;
                if (i3 >= 0) {
                    double obj7 = d * 2.5;
                    int i4 = d7 != obj7 ? (!Double.isNaN(d7) && !Double.isNaN(obj7) ? Double.compare(d7, obj7) : 1) : 0;
                    if (i4 >= 0) {
                        flag = false;
                        break label119;
                    }
                }

                flag = true;
            }

            double obj8 = obj6.x + 0.5;
            double d8 = obj6.z + 0.5;
            return runStep27(obj, obj2, obj8, d8, false, false, flag);
        } else {
            Object path2 = ((NavigationController)obj).path;
            int pathIndex2 = ((NavigationController)obj).pathIndex;
            Object obj9 = ((List)path2).get(pathIndex2);
            NavigationPathSearch.Node node = (NavigationPathSearch.Node)obj9;
            Object path3 = ((NavigationController)obj).path;
            int i5 = ((NavigationController)obj).pathIndex + 1;
            Object obj10 = ((List)path3).get(i5);
            NavigationPathSearch.Node node2 = (NavigationPathSearch.Node)obj10;
            double d9 = node2.x + 0.5;
            double x2 = vec.x;
            double d10 = d9 - x2;
            double d11 = node2.z + 0.5;
            double z2 = vec.z;
            double d12 = d11 - z2;
            double d13 = Math.hypot(d10, d12);
            int[] caseByMoveKind = NavigationMoveKindSwitch.CASE_BY_MOVE_KIND;
            int i6 = node2.moveKind.ordinal();
            int i7 = caseByMoveKind[i6];

            boolean flag2 = switch (i7) {
                case 1 -> {
                    if (((LocalPlayer)obj2).onGround()) {
                        int obj11 = d13 != 1.45 ? (!Double.isNaN(d13) && !Double.isNaN(1.45) ? Double.compare(d13, 1.45) : 1) : 0;
                        if (obj11 < 0) {
                            double y = vec.y;
                            double d14 = node2.y - 0.4;
                            int i8 = y != d14 ? (!Double.isNaN(y) && !Double.isNaN(d14) ? Double.compare(y, d14) : 1) : 0;
                            if (i8 < 0) {
                                yield true;
                            }
                        }
                    }

                    yield false;
                }
                case 2 -> {
                    double x3 = vec.x;
                    double d15 = node.x + 0.5;
                    double d16 = x3 - d15;
                    int x4 = node2.x;
                    int x5 = node.x;
                    double d17 = Integer.signum(x4 - x5);
                    double d18 = d16 * d17;
                    double z3 = vec.z;
                    double d19 = node.z + 0.5;
                    double d20 = z3 - d19;
                    int z4 = node2.z;
                    int z5 = node.z;
                    double d21 = Integer.signum(z4 - z5);
                    double d22 = d20 * d21;
                    double d23 = d18 + d22;
                    if (((LocalPlayer)obj2).onGround()) {
                        int obj12 = d23 != 0.25 ? (!Double.isNaN(d23) && !Double.isNaN(0.25) ? Double.compare(d23, 0.25) : -1) : 0;
                        if (obj12 > 0) {
                            yield true;
                        }
                    }

                    yield false;
                }
                case 3 -> {
                    if (((LocalPlayer)obj2).isInWater()) {
                        double y2 = node2.y;
                        double d24 = Math.floor(vec.y);
                        int i9 = y2 != d24 ? (!Double.isNaN(y2) && !Double.isNaN(d24) ? Double.compare(y2, d24) : -1) : 0;
                        if (i9 >= 0) {
                            yield true;
                        }
                    }

                    yield false;
                }
                default -> {
                    if (((LocalPlayer)obj2).isInWater()) {
                        double y3 = node2.y;
                        double d25 = Math.floor(vec.y) - 0.2;
                        int i10 = y3 != d25 ? (!Double.isNaN(y3) && !Double.isNaN(d25) ? Double.compare(y3, d25) : -1) : 0;
                        if (i10 >= 0) {
                            yield true;
                        }
                    }

                    yield false;
                }
            };
            NavigationMoveKind moveKind = node2.moveKind;
            NavigationMoveKind swim = NavigationMoveKind.SWIM;
            boolean flag3;
            boolean flag4;
            if (moveKind != swim && !((LocalPlayer)obj2).isInWater()) {
                flag3 = true;
                flag4 = true;
            } else {
                flag3 = false;
                flag4 = false;
            }

            boolean obj13;
            if (flag4
                && NavigationMoveKind.evalCheck103(node2.moveKind)
                && !((LocalPlayer)obj2).onClimbable()
                && evalCheck355(obj, obj2, d)) {
                obj13 = true;
            } else {
                obj13 = false;
            }

            if (obj13 && !((NavigationController)obj).enabled387) {
                ((NavigationController)obj).enabled387 = true;
                ((NavigationController)obj).count988 = 0;
                Level level2 = ((LocalPlayer)obj2).level();
                BlockPos blockPosBelowThatAffectsMyMovement = ((LocalPlayer)obj2).getBlockPosBelowThatAffectsMyMovement();
                Block block = level2.getBlockState(blockPosBelowThatAffectsMyMovement).getBlock();
                ((NavigationController)obj).state498 = block;
                NavigationCostModel costModel = ((NavigationController)obj).costModel;
                Object obj14 = ((NavigationController)obj).state498;
                boolean chooseJumpResult = NavigationCostModel.chooseJumpImpl(costModel, obj14);
                ((NavigationController)obj).enabled388 = chooseJumpResult;
            } else if (!obj13 && ((LocalPlayer)obj2).onGround()) {
                ((NavigationController)obj).enabled387 = false;
            }

            double obj15 = ((double[])obj4)[0];
            double d26 = ((double[])obj4)[1];
            Object obj16 = runStep27(obj, obj2, obj15, d26, flag2, flag3, false);
            Input input2 = NavigationController.Steer.readKeys((NavigationController.Steer)obj16);
            if (obj13
                && ((NavigationController)obj).enabled388
                && ((LocalPlayer)obj2).onGround()
                && ((LocalPlayer)obj2).isSprinting()
                && input2.forward()
                && !input2.left()
                && !input2.right()) {
                double obj17 = ((double[])obj4)[0];
                double d27 = ((double[])obj4)[1];
                float f = calcScalar104(obj2, obj17, d27);
                float f2 = calcScalar142(obj2);
                float f3 = Math.abs(Mth.wrapDegrees(f - f2));
                int i11 = f3 != 12.0F ? (!Float.isNaN(f3) && !Float.isNaN(12.0F) ? Float.compare(f3, 12.0F) : 1) : 0;
                if (i11 < 0) {
                    boolean obj18 = input2.forward();
                    boolean flag5 = input2.backward();
                    boolean flag6 = input2.left();
                    boolean flag7 = input2.right();
                    boolean flag8 = input2.shift();
                    boolean flag9 = input2.sprint();
                    Input input = new Input(obj18, flag5, flag6, flag7, true, flag8, flag9);
                    Vec2 vec2 = NavigationController.Steer.readMove((NavigationController.Steer)obj16);
                    obj16 = new NavigationController.Steer(input, vec2);
                }
            }

            return obj16;
        }
    }

    public static Object runStep27(Object obj, Object obj2, double d, double d2, boolean flag, boolean flag2, boolean flag3) {
        boolean obj3 = flag2;
        boolean flag4 = flag3;
        double x = ((LocalPlayer)obj2).getX();
        double d3 = d - x;
        double z = ((LocalPlayer)obj2).getZ();
        double d4 = d2 - z;
        if (!flag4) {
            double obj4 = Math.hypot(d3, d4);
            int i = obj4 != 0.001 ? (!Double.isNaN(obj4) && !Double.isNaN(0.001) ? Double.compare(obj4, 0.001) : 1) : 0;
            if (i >= 0) {
                float obj5 = calcScalar104(obj2, d, d2);
                float f = calcScalar142(obj2);
                float f2 = Mth.wrapDegrees(obj5 - f);
                int i2 = Math.round(f2 / 45.0F);
                if (i2 == -4) {
                    i2 = 4;
                }

                if (((NavigationController)obj).enabled386) {
                    float obj6 = ((NavigationController)obj).count987 * 45.0F;
                    float f3 = Math.abs(Mth.wrapDegrees(f2 - obj6));
                    int i3 = f3 != 31.0F ? (!Float.isNaN(f3) && !Float.isNaN(31.0F) ? Float.compare(f3, 31.0F) : 1) : 0;
                    if (i3 < 0) {
                        i2 = ((NavigationController)obj).count987;
                    }
                }

                ((NavigationController)obj).count987 = i2;
                ((NavigationController)obj).enabled386 = true;
                int i4 = Math.abs(i2);
                boolean flag5;
                boolean flag6;
                if (i4 <= 1) {
                    flag5 = true;
                    flag6 = true;
                } else {
                    flag5 = false;
                    flag6 = false;
                }

                int obj7 = Math.abs(i2);
                boolean flag7;
                boolean flag8;
                if (obj7 >= 3) {
                    flag7 = true;
                    flag8 = true;
                } else {
                    flag7 = false;
                    flag8 = false;
                }

                boolean obj8;
                boolean flag9;
                if (i2 <= -1 && i2 >= -3) {
                    obj8 = true;
                    flag9 = true;
                } else {
                    obj8 = false;
                    flag9 = false;
                }

                boolean obj9;
                boolean flag10;
                if (i2 >= 1 && i2 <= 3) {
                    obj9 = true;
                    flag10 = true;
                } else {
                    obj9 = false;
                    flag10 = false;
                }

                float obj10;
                if (flag9) {
                    obj10 = 1.0F;
                } else if (flag10) {
                    obj10 = -1.0F;
                } else {
                    obj10 = 0.0F;
                }

                float obj11;
                if (flag6) {
                    obj11 = 1.0F;
                } else if (flag8) {
                    obj11 = -1.0F;
                } else {
                    obj11 = 0.0F;
                }

                Vec2 obj12 = new Vec2(obj10, obj11).normalized();
                boolean flag11 = obj3 && flag6;
                Input input = new Input(flag5, flag7, obj8, obj9, flag, false, flag11);
                return new NavigationController.Steer(input, obj12);
            }
        }

        ((NavigationController)obj).enabled386 = false;
        Input input2 = new Input(false, false, false, false, flag, false, false);
        Vec2 zero = Vec2.ZERO;
        return new NavigationController.Steer(input2, zero);
    }

    public static Object resolveObject78(Object obj, Object obj2, double d) {
        Object obj3 = obj;
        Object obj4 = obj2;
        Vec3 vec = ((LocalPlayer)obj2).position();
        Object path = ((NavigationController)obj).path;
        int pathIndex = ((NavigationController)obj).pathIndex;
        Object obj5 = ((List)path).get(pathIndex);
        NavigationPathSearch.Node node = (NavigationPathSearch.Node)obj5;
        Object path2 = ((NavigationController)obj).path;
        int i = ((NavigationController)obj).pathIndex + 1;
        Object obj6 = ((List)path2).get(i);
        NavigationPathSearch.Node node2 = (NavigationPathSearch.Node)obj6;
        double d2 = node.x + 0.5;
        double d3 = node.z + 0.5;
        double d4 = node2.x + 0.5 - d2;
        double d5 = node2.z + 0.5 - d3;
        double d6 = d4 * d4;
        double d7 = d5 * d5;
        double d8 = d6 + d7;
        int i2 = d8 != 1.0E-6 ? (!Double.isNaN(d8) && !Double.isNaN(1.0E-6) ? Double.compare(d8, 1.0E-6) : 1) : 0;
        double d9;
        if (i2 < 0) {
            d9 = 1.0;
        } else {
            double obj7 = (vec.x - d2) * d4;
            double d10 = (vec.z - d3) * d5;
            d9 = Mth.clamp((obj7 + d10) / d8, 0.0, 1.0);
        }

        double[] obj8 = new double[]{d, 0.0, 0.0};
        double d11 = d * 0.6;
        obj8[1] = d11;
        double d12 = d * 0.3;
        obj8[2] = d12;
        int length = Array.getLength(obj8);
        int i3 = 0;

        double d14;
        double d16;
        double d17;
        double d18;
        double d19;
        while (true) {
            if (i3 >= length) {
                double[] obj21 = new double[2];
                double d45 = node2.x + 0.5;
                obj21[0] = d45;
                double d46 = node2.z + 0.5;
                obj21[1] = d46;
                return obj21;
            }

            double obj9 = obj8[i3];
            double d13 = d4 * d9;
            d14 = d2 + d13;
            double d15 = d5 * d9;
            d16 = d3 + d15;
            d17 = 0.0;
            d18 = 0.0;
            d19 = 0.0;
            int i4 = ((NavigationController)obj3).pathIndex + 1;

            while (true) {
                NavigationPathSearch.Node obj11;
                double d20;
                double d21;
                double d24;
                boolean flag;
                label95: {
                    Object obj10 = ((List)((NavigationController)obj3).path).get(i4);
                    obj11 = (NavigationPathSearch.Node)obj10;
                    d20 = obj11.x + 0.5;
                    d21 = obj11.z + 0.5;
                    double d22 = d20 - d14;
                    double d23 = d21 - d16;
                    d24 = Math.hypot(d22, d23);
                    int i5 = i4 + 1;
                    int i6 = ((List)((NavigationController)obj3).path).size();
                    if (i5 < i6 && NavigationMoveKind.evalCheck103(obj11.moveKind)) {
                        Object path3 = ((NavigationController)obj3).path;
                        int i7 = i4 + 1;
                        Object obj12 = ((List)path3).get(i7);
                        if (NavigationMoveKind.evalCheck103(((NavigationPathSearch.Node)obj12).moveKind)) {
                            Object path4 = ((NavigationController)obj3).path;
                            int i8 = i4 + 1;
                            Object obj13 = ((List)path4).get(i8);
                            int y = ((NavigationPathSearch.Node)obj13).y;
                            int y2 = obj11.y;
                            if (y == y2) {
                                flag = false;
                                break label95;
                            }
                        }
                    }

                    flag = true;
                }

                int obj14 = d24 != 1.0E-6 ? (!Double.isNaN(d24) && !Double.isNaN(1.0E-6) ? Double.compare(d24, 1.0E-6) : -1) : 0;
                if (obj14 > 0) {
                    d17 = (d20 - d14) / d24;
                    d18 = (d21 - d16) / d24;
                }

                int obj15 = obj9 != d24 ? (!Double.isNaN(obj9) && !Double.isNaN(d24) ? Double.compare(obj9, d24) : 1) : 0;
                if (obj15 <= 0) {
                    double obj16 = d17 * obj9;
                    d14 += obj16;
                    double d25 = d18 * obj9;
                    d16 += d25;
                    if (!NavigationMoveKind.evalCheck103(obj11.moveKind)) {
                        d19 = 0.0;
                    } else if (flag) {
                        d19 = d24 - obj9;
                    } else {
                        d19 = 9.0;
                    }
                    break;
                }

                obj9 -= d24;
                d14 = d20;
                d16 = d21;
                if (flag) {
                    break;
                }

                i4++;
            }

            int obj17 = ((NavigationController)obj3).pathIndex + 1;
            if (i4 == obj17) {
                break;
            }

            int y3 = node2.y;
            if (runStep194(obj4, vec, d14, d16, y3)) {
                break;
            }

            i3++;
        }

        double obj18 = d14 * 0.8;
        double d26 = d16 * 0.6;
        double d27 = obj18 + d26;
        double d28 = d27 * 0.55;
        double d29 = ((NavigationController)obj3).coord244;
        double d30 = Math.sin(d28 + d29);
        double d31 = 0.2 * d30;
        double d32 = d27 * 1.27;
        double d33 = ((NavigationController)obj3).coord244 * 1.7;
        double d34 = Math.sin(d32 + d33);
        double d35 = 0.1 * d34;
        double d36 = d31 + d35;
        double d37 = Mth.clamp(d19 / 1.5, 0.0, 1.0);
        double d38 = d36 * d37;
        double d39 = -d18 * d38;
        double d40 = d17 * d38;
        double d41 = Math.abs(d38);
        int i9 = d41 != 0.01 ? (!Double.isNaN(d41) && !Double.isNaN(0.01) ? Double.compare(d41, 0.01) : -1) : 0;
        if (i9 > 0) {
            double obj19 = d14 + d39;
            double d42 = d16 + d40;
            int y4 = node2.y;
            if (runStep194(obj4, vec, obj19, d42, y4)) {
                double[] obj20 = new double[2];
                double d43 = d14 + d39;
                obj20[0] = d43;
                double d44 = d16 + d40;
                obj20[1] = d44;
                return obj20;
            }
        }

        return new double[]{d14, d16};

    }

    public static void execStep426(Object obj) {
        if (!((NavigationController)obj).pathActive && ((NavigationController)obj).steerTarget == null) {
            execStep522("Навигатор: #goto x y z · #goto x z · #follow ник · #stop");
            execStep544(obj, false);
        }
    }

    public static void execStep596(Object obj) {
        ((NavigationController)obj).pathActive = false;
        ((NavigationController)obj).search = null;
        ((NavigationController)obj).path = null;
        ((NavigationController)obj).steerOwner = null;
        ((NavigationController)obj).steerTarget = null;
        ((NavigationController)obj).temporarilyEnabledForSteering = false;
        execStep456(obj);
    }

    public static void execStep603(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        Vec3 vec = ((LocalPlayer)obj2).position();

        while (true) {
            int pathIndex = ((NavigationController)obj3).pathIndex;
            int i = ((List)((NavigationController)obj3).path).size() - 1;
            if (pathIndex >= i) {
                break;
            }

            Object path = ((NavigationController)obj3).path;
            int i2 = ((NavigationController)obj3).pathIndex + 1;
            Object obj5 = ((List)path).get(i2);
            NavigationPathSearch.Node node = (NavigationPathSearch.Node)obj5;
            boolean playerArrived = NavigationPathSearch.Node.hasPlayerArrivedImpl(obj4, node);
            if (!playerArrived) {
                int obj6 = ((NavigationController)obj3).pathIndex + 2;
                int i3 = ((List)((NavigationController)obj3).path).size();
                if (obj6 < i3 && NavigationMoveKind.evalCheck103(node.moveKind)) {
                    Object path2 = ((NavigationController)obj3).path;
                    int i4 = ((NavigationController)obj3).pathIndex + 2;
                    Object obj7 = ((List)path2).get(i4);
                    boolean flag = NavigationMoveKind.evalCheck103(((NavigationPathSearch.Node)obj7).moveKind);
                    label68:
                    if (flag) {
                        Object path3 = ((NavigationController)obj3).path;
                        int i5 = ((NavigationController)obj3).pathIndex + 2;
                        Object obj8 = ((List)path3).get(i5);
                        NavigationPathSearch.Node node2 = (NavigationPathSearch.Node)obj8;
                        int x2 = node2.x;
                        int x3 = node.x;
                        double d = x2 - x3;
                        int z2 = node2.z;
                        int z3 = node.z;
                        double d2 = z2 - z3;
                        double d3 = Math.hypot(d, d2);
                        double x = vec.x;
                        double d4 = node.x + 0.5;
                        double d5 = x - d4;
                        double z = vec.z;
                        double d6 = node.z + 0.5;
                        double d7 = z - d6;
                        double d8 = d5 * d;
                        double d9 = d7 * d2;
                        double d10 = (d8 + d9) / d3;
                        double d11 = d5 * d2;
                        double d12 = d7 * d;
                        double d13 = Math.abs(d11 - d12) / d3;
                        int i6 = d10 != 0.05 ? (!Double.isNaN(d10) && !Double.isNaN(0.05) ? Double.compare(d10, 0.05) : -1) : 0;
                        if (i6 > 0) {
                            int obj9 = d13 != 0.7 ? (!Double.isNaN(d13) && !Double.isNaN(0.7) ? Double.compare(d13, 0.7) : 1) : 0;
                            if (obj9 < 0) {
                                double y = vec.y;
                                double y2 = node.y;
                                double d14 = Math.abs(y - y2);
                                int i7 = d14 != 0.6 ? (!Double.isNaN(d14) && !Double.isNaN(0.6) ? Double.compare(d14, 0.6) : 1) : 0;
                                if (i7 < 0) {
                                    playerArrived = true;
                                    break label68;
                                }
                            }
                        }

                        playerArrived = false;
                    }
                }
            }

            if (!playerArrived) {
                break;
            }

            int pathIndex2 = ((NavigationController)obj3).pathIndex + 1;
            ((NavigationController)obj3).pathIndex = pathIndex2;
            Object path4 = ((NavigationController)obj3).path;
            int pathIndex3 = ((NavigationController)obj3).pathIndex;
            Object obj10 = ((List)path4).get(pathIndex3);
            NavigationPathSearch.Node node3 = (NavigationPathSearch.Node)obj10;
            NavigationCostModel costModel = ((NavigationController)obj3).costModel;
            NavigationMoveKind moveKind = node3.moveKind;
            float cost = node3.moveKind.cost;
            int ticks = ((NavigationController)obj3).ticks;
            int i8 = ((NavigationController)obj3).count985;
            float f = ticks - i8;
            NavigationCostModel.observeImpl(costModel, moveKind, cost, f);
            int ticks2 = ((NavigationController)obj3).ticks;
            ((NavigationController)obj3).count985 = ticks2;
            double maxValue = Double.MAX_VALUE;
            ((NavigationController)obj3).coord243 = maxValue;
            int searchStartedTick = ((NavigationController)obj3).ticks;
            ((NavigationController)obj3).searchStartedTick = searchStartedTick;
        }
    }

    public static float calcScalar104(Object obj, double d, double d2) {
        double x = ((LocalPlayer)obj).getX();
        double d3 = -(d - x);
        double z = ((LocalPlayer)obj).getZ();
        double d4 = d2 - z;
        return (float)Math.toDegrees(Math.atan2(d3, d4));
    }

    public static boolean evalCheck355(Object obj, Object obj2, double d) {
        Object obj3 = obj;
        Vec3 vec = ((LocalPlayer)obj2).position();
        Object path = ((NavigationController)obj).path;
        int pathIndex = ((NavigationController)obj).pathIndex;
        Object obj4 = ((List)path).get(pathIndex);
        NavigationPathSearch.Node node = (NavigationPathSearch.Node)obj4;
        double d2 = Mth.clamp(d * 13.0 + 0.8, 3.6, 8.0) + 1.0;
        double[] doubles = null;
        double d3 = 0.0;
        double x = vec.x;
        double z = vec.z;
        ArrayList list = new ArrayList();
        int i = ((NavigationController)obj).pathIndex + 1;

        while (true) {
            int obj5 = ((List)((NavigationController)obj3).path).size();
            if (i < obj5) {
                Object obj6 = ((List)((NavigationController)obj3).path).get(i);
                NavigationPathSearch.Node node2 = (NavigationPathSearch.Node)obj6;
                if (!NavigationMoveKind.evalCheck103(node2.moveKind)) {
                    break;
                }

                int y = node2.y;
                int y2 = node.y;
                if (y != y2) {
                    break;
                }

                double obj7 = node2.x + 0.5;
                double d4 = node2.z + 0.5;
                double d5 = obj7 - x;
                double d6 = d4 - z;
                double d7 = Math.hypot(d5, d6);
                double d8 = d3 + d7;
                int i2 = d8 != d2 ? (!Double.isNaN(d8) && !Double.isNaN(d2) ? Double.compare(d8, d2) : -1) : 0;
                if (i2 < 0) {
                    d3 += d7;
                    x = obj7;
                    z = d4;
                    double[] doubles2 = new double[]{obj7, d4};
                    list.add(doubles2);
                    i++;
                    continue;
                }

                double obj8 = d2 - d3;
                double d9 = Math.max(d7, 1.0E-6);
                double d10 = obj8 / d9;
                doubles = new double[2];
                double d11 = (obj7 - x) * d10;
                double d12 = x + d11;
                doubles[0] = d12;
                double d13 = (d4 - z) * d10;
                double d14 = z + d13;
                doubles[1] = d14;
            }

            if (doubles == null) {
                return false;
            }

            double obj9 = doubles[0];
            double x2 = vec.x;
            double d15 = obj9 - x2;
            double d16 = doubles[1];
            double z2 = vec.z;
            double d17 = d16 - z2;
            double d18 = Math.hypot(d15, d17);
            int i3 = d18 != 3.0 ? (!Double.isNaN(d18) && !Double.isNaN(3.0) ? Double.compare(d18, 3.0) : 1) : 0;
            if (i3 < 0) {
                return false;
            }

            for (Object obj10 : list) {
                double[] obj11 = (double[])obj10;
                double d19 = obj11[0];
                double x4 = vec.x;
                double d20 = (d19 - x4) * d17;
                double d21 = obj11[1];
                double z4 = vec.z;
                double d22 = (d21 - z4) * d15;
                double d23 = Math.abs(d20 - d22) / d18;
                int i4 = d23 != 0.45 ? (!Double.isNaN(d23) && !Double.isNaN(0.45) ? Double.compare(d23, 0.45) : -1) : 0;
                if (i4 > 0) {
                    return false;
                }
            }

            Level obj12 = ((LocalPlayer)obj2).level();
            NavigationWorldQueries navigationWorldQueries = new NavigationWorldQueries(obj12);
            int i5 = (int)Math.ceil(d18 / 0.3);
            int i6 = 1;

            while (true) {
                if (i6 > i5) {
                    double obj15 = doubles[0];
                    double d28 = doubles[1];
                    int y3 = node.y;
                    return runStep194(obj2, vec, obj15, d28, y3);
                }

                double obj13 = i6;
                double d24 = i5;
                double d25 = obj13 / d24;
                double x3 = vec.x;
                double d26 = d15 * d25;
                int i7 = Mth.floor(x3 + d26);
                double z3 = vec.z;
                double d27 = d17 * d25;
                int i8 = Mth.floor(z3 + d27);
                int y4 = node.y;
                if (NavigationWorldQueries.waterImpl(navigationWorldQueries, i7, y4, i8)) {
                    break;
                }

                int obj14 = node.y + 2;
                if (!NavigationWorldQueries.freeImpl(navigationWorldQueries, i7, obj14, i8)) {
                    break;
                }

                i6++;
            }

            return false;
        }

        return false;
    }

    public static void execStep926(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Vec3 vec = ((LocalPlayer)obj2).position();
        Object path = ((NavigationController)obj).path;
        int i = ((List)((NavigationController)obj).path).size() - 1;
        Object obj5 = ((List)path).get(i);
        NavigationPathSearch.Node node = (NavigationPathSearch.Node)obj5;
        double d;
        if (obj3 != null) {
            d = ((double[])obj3)[0];
        } else {
            d = node.x + 0.5;
        }

        double obj6;
        if (obj3 != null) {
            obj6 = ((double[])obj3)[1];
        } else {
            obj6 = node.z + 0.5;
        }

        double x = vec.x;
        double d2 = d - x;
        double z = vec.z;
        double d3 = obj6 - z;
        double d4 = Math.hypot(d2, d3);
        int i2 = d4 != 0.35 ? (!Double.isNaN(d4) && !Double.isNaN(0.35) ? Double.compare(d4, 0.35) : -1) : 0;
        if (i2 > 0) {
            float obj7 = calcScalar104(obj2, d, obj6);
            ((NavigationController)obj).ratio1310 = obj7;
        } else if (!((NavigationController)obj).enabled385) {
            float yRot = ((LocalPlayer)obj2).getYRot();
            ((NavigationController)obj).ratio1310 = yRot;
        }

        double x2 = vec.x;
        double z2 = vec.z;
        double y = vec.y;
        double d5 = 6.0;
        int i3 = ((NavigationController)obj).pathIndex + 1;
        int i4 = ((List)((NavigationController)obj).path).size() - 1;
        int i5 = Math.min(i3, i4);

        while (true) {
            int obj8 = ((List)((NavigationController)obj4).path).size();
            if (i5 >= obj8) {
                break;
            }

            int obj9 = d5 != 0.0 ? (!Double.isNaN(d5) && !Double.isNaN(0.0) ? Double.compare(d5, 0.0) : -1) : 0;
            if (obj9 <= 0) {
                break;
            }

            Object obj10 = ((List)((NavigationController)obj4).path).get(i5);
            NavigationPathSearch.Node node2 = (NavigationPathSearch.Node)obj10;
            double d6 = node2.x + 0.5;
            double d7 = node2.z + 0.5;
            double d8 = d6 - x2;
            double d9 = d7 - z2;
            double d10 = Math.hypot(d8, d9);
            int i6 = d5 != d10 ? (!Double.isNaN(d5) && !Double.isNaN(d10) ? Double.compare(d5, d10) : 1) : 0;
            if (i6 <= 0) {
                double obj11 = d5 / d10;
                double d11 = (d6 - x2) * obj11;
                x2 += d11;
                double d12 = (d7 - z2) * obj11;
                z2 += d12;
                double d13 = (node2.y - y) * obj11;
                y += d13;
                break;
            }

            d5 -= d10;
            x2 = d6;
            z2 = d7;
            y = node2.y;
            i5++;
        }

        double x3 = vec.x;
        double d14 = x2 - x3;
        double z3 = vec.z;
        double d15 = z2 - z3;
        double d16 = Math.hypot(d14, d15);
        double d17 = Math.max(1.5, d16);
        double y2 = vec.y;
        Object path2 = ((NavigationController)obj4).path;
        int pathIndex = ((NavigationController)obj4).pathIndex;
        Object obj12 = ((List)path2).get(pathIndex);
        double d18 = ((NavigationPathSearch.Node)obj12).y + 0.2;
        double d19 = Math.min(y2, d18);
        double eyeHeight = ((LocalPlayer)obj2).getEyeHeight();
        double d20 = d19 + eyeHeight;
        double d21 = y + 0.6;
        float f = (float)Math.toDegrees(Math.atan2(d20 - d21, d17));
        float f2 = -20.0F;
        float f3 = Mth.clamp(f, f2, 55.0F);
        ((NavigationController)obj4).ratio1311 = f3;
        ((NavigationController)obj4).enabled385 = true;
    }

    public static float calcScalar142(Object obj) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AttackAuraModule> clazz = AttackAuraModule.class;
        AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
        return attackAuraModule != null && attackAuraModule.isEnabled()
            ? AttackAuraModule.runStep52(attackAuraModule, obj)
            : ((LocalPlayer)obj).getYRot();
    }

    public static boolean runStep194(Object obj, Object obj2, double d, double d2, int i) {
        Object obj3 = obj2;
        double d3 = d;
        double d4 = d2;
        int i2 = i;
        Level level2 = ((LocalPlayer)obj).level();
        NavigationWorldQueries navigationWorldQueries = new NavigationWorldQueries(level2);
        double x = ((Vec3)obj2).x;
        double d5 = d - x;
        double z = ((Vec3)obj2).z;
        double d6 = d2 - z;
        double d7 = Math.hypot(d5, d6);
        int i3 = d7 != 0.001 ? (!Double.isNaN(d7) && !Double.isNaN(0.001) ? Double.compare(d7, 0.001) : 1) : 0;
        if (i3 < 0) {
            return true;
        }

        int obj4 = (int)Math.ceil(d7 / 0.3);

        for (int i4 = 1; i4 <= obj4; i4++) {
            double obj5 = i4;
            double d8 = obj4;
            double d9 = obj5 / d8;
            double x2 = ((Vec3)obj3).x;
            double x3 = ((Vec3)obj3).x;
            double d10 = (d3 - x3) * d9;
            double d11 = x2 + d10;
            double z2 = ((Vec3)obj3).z;
            double z3 = ((Vec3)obj3).z;
            double d12 = (d4 - z3) * d9;
            double d13 = z2 + d12;
            double[] doubles = new double[3];
            double d14 = -0.3;
            doubles[0] = d14;
            doubles[1] = 0.0;
            doubles[2] = 0.3;
            int length = Array.getLength(doubles);

            for (int i5 = 0; i5 < length; i5++) {
                double obj6 = doubles[i5];
                double z4 = ((Vec3)obj3).z;
                double d15 = -(d4 - z4) / d7 * obj6;
                double x4 = ((Vec3)obj3).x;
                double d16 = (d3 - x4) / d7 * obj6;
                int i6 = Mth.floor(d11 + d15);
                int i7 = Mth.floor(d13 + d16);
                if (!NavigationWorldQueries.standableImpl(navigationWorldQueries, i6, i2, i7)) {
                    return false;
                }
            }
        }

        return true;

    }

    static {
        NavigationController instance = new NavigationController();
        INSTANCE = instance;
    }

    public record Steer(Input keys, Vec2 move) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(recordToString((NavigationController.Steer)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return recordHashCode((NavigationController.Steer)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public Input keys() {
            return (Input)keysImpl(this);
        }

        public Vec2 move() {
            Object instance = this;
            return (Vec2)(((NavigationController.Steer)instance).move);
                }

        private static String recordToString(NavigationController.Steer steer) {
            return RecordSupport.toString(steer, NavigationController.Steer.class, "keys;move", "1:keys\n1:move");
        }

        private static int recordHashCode(NavigationController.Steer steer) {
            return RecordSupport.hashCode(steer, NavigationController.Steer.class, "keys;move", "1:keys\n1:move");
        }

        private static boolean recordEquals(NavigationController.Steer steer, Object other) {
            return RecordSupport.equals(steer, other, NavigationController.Steer.class, "keys;move", "1:keys\n1:move");
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((NavigationController.Steer)instance, other);
        }

        public static Object keysImpl(Object instance) {
            return ((NavigationController.Steer)instance).keys;
        }

        public static Input readKeys(NavigationController.Steer steer) {
            return steer.keys;
        }

        public static Vec2 readMove(NavigationController.Steer steer) {
            return steer.move;
        }
    }
}

final class NavigationController$NavInput extends ClientInput {
    public final NavigationController this$0;
    public NavigationController$NavInput(NavigationController controller) {
        Objects.requireNonNull(controller);
        this.this$0 = controller;
        super();
    }

    @Override
    public void tick() {
        tickImpl(this);
    }

    public static void tickImpl(Object instance) {
        Input keyPresses = Input.EMPTY;
        Vec2 moveVector = Vec2.ZERO;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && NavigationController.readSteerTarget(((NavigationController$NavInput)instance).this$0) != null) {
            NavigationController.writeValue868(((NavigationController$NavInput)instance).this$0, null);
            Object obj = NavigationController.resolveObject614(((NavigationController$NavInput)instance).this$0, player);
            if (obj != null) {
                keyPresses = NavigationController.Steer.readKeys((NavigationController.Steer)obj);
                moveVector = NavigationController.Steer.readMove((NavigationController.Steer)obj);
            }

            if (NavigationController.readValue1147(((NavigationController$NavInput)instance).this$0) != null) {
                Object obj2 = NavigationController.readValue1147(((NavigationController$NavInput)instance).this$0);
                player.setDeltaMovement((Vec3)obj2);
            }
        } else if (player != null
            && NavigationController.readPath(((NavigationController$NavInput)instance).this$0) != null
            && NavigationController.readPathActive(((NavigationController$NavInput)instance).this$0)) {
            Object obj3 = NavigationController.resolveObject652(((NavigationController$NavInput)instance).this$0, player);
            if (obj3 != null) {
                keyPresses = NavigationController.Steer.readKeys((NavigationController.Steer)obj3);
                moveVector = NavigationController.Steer.readMove((NavigationController.Steer)obj3);
            }
        }

        ((NavigationController$NavInput)instance).keyPresses = keyPresses;
        ((NavigationController$NavInput)instance).moveVector = moveVector;
    }
}
