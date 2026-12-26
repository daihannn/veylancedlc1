package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.InteractionRotationState;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleRegistry;

import java.util.ArrayDeque;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import ru.veylance.mixin.LocalPlayerAccessor1;

public final class MovementFreezeController {
    private static final int count941 = 8;
    private static final int count942 = 10;
    private Object state460;
    private Object state461;
    private Object state462;
    private Object state463;
    private volatile boolean enabled333;
    private boolean enabled334;
    private Object state464;
    private float ratio1298;
    private float ratio1299;
    private Object state465;
    private Object state466;
    private Object state467;
    private Object state468;
    private boolean enabled335;
    private float ratio1300;
    private float ratio1301;
    private boolean enabled336;
    private long stamp310 = Long.MIN_VALUE;
    private int count943;
    private long stamp311 = Long.MIN_VALUE;
    private long stamp312 = Long.MIN_VALUE;
    private Object state469;
    private Object state470;
    private int count944;
    private boolean enabled337;
    private final ArrayDeque arrayDeque9;
    private Object state471;

    public MovementFreezeController() {
        this.arrayDeque9 = new ArrayDeque();
    }

    public boolean active() {
        return activeImpl(this);
    }

    public boolean check216() {
        return runStep121(this);
    }

    public boolean check213() {
        return runStep222(this);
    }

    public boolean check212() {
        return runStep360(this);
    }

    public void process242(boolean flag) {
        execStep355(this, flag);
    }

    public void freeze(LocalPlayer player, Vec3 vec) {
        freezeImpl(this, player, vec);
    }

    public void process240() {
        execStep243(this);
    }

    public void process241(float f, float f2) {
        execStep65(this, f, f2);
    }

    public boolean check214(Connection connection, Packet packet) {
        return runStep158(this, connection, packet);
    }

    public void process238(Packet packet) {
        execStep347(this, packet);
    }

    public boolean check215() {
        Object obj = this;
        return ((MovementFreezeController)obj).enabled336;
        }

    public void process239() {
        execStep599(this);
    }

    public void correction() {
        correctionImpl(this);
    }

    public void stop() {
        stopImpl(this);
    }

    private static boolean lmb_dropStaleAttacks_0(int i, MovementFreezeController.QueuedAction var1_arg) {
        Object obj = var1_arg;
        int tickResult = MovementFreezeController.QueuedAction.tickImpl(obj);
        int i2 = i - tickResult;
        return i2 > 1;
        }

    private static Predicate<MovementFreezeController.QueuedAction> resolvePredicate18(int i) {
        return makeReturn85(i);
    }

    public static boolean activeImpl(Object instance) {
        Object obj = resolveObject571();
        if (!((MovementFreezeController)instance).enabled333) {
            return false;
        }

        Object obj2 = ((MovementFreezeController)instance).state460;
        LocalPlayer player = ((Minecraft)obj).player;
        if (obj2 != player) {
            return false;
        }

        Object obj3 = ((MovementFreezeController)instance).state462;
        ClientLevel level = ((Minecraft)obj).level;
        return obj3 == level;
    }

    public static void correctionImpl(Object instance) {
        ((MovementFreezeController)instance).enabled336 = true;
        ((MovementFreezeController)instance).arrayDeque9.clear();
        if (activeImpl(instance)) {
            Object obj = ((MovementFreezeController)instance).state460;
            Object obj2 = ((MovementFreezeController)instance).state462;
            execStep533(instance, false);
            ((MovementFreezeController)instance).state461 = obj;
            ((MovementFreezeController)instance).state463 = obj2;
            int tickCount = ((LocalPlayer)obj).tickCount;
            ((MovementFreezeController)instance).count943 = tickCount;
        }
    }

    public static void freezeImpl(Object instance, Object obj, Object obj2) {
        ((MovementFreezeController)instance).state460 = obj;
        ClientLevel level = ((Minecraft)resolveObject571()).level;
        ((MovementFreezeController)instance).state462 = level;
        boolean noGravity = ((LocalPlayer)obj).isNoGravity();
        ((MovementFreezeController)instance).enabled334 = noGravity;
        ((MovementFreezeController)instance).state464 = obj2;
        if (!runStep222(instance)) {
            float yRot = ((LocalPlayer)obj).getYRot();
            ((MovementFreezeController)instance).ratio1298 = yRot;
            float xRot = ((LocalPlayer)obj).getXRot();
            ((MovementFreezeController)instance).ratio1299 = xRot;
        }

        ((MovementFreezeController)instance).state461 = null;
        ((MovementFreezeController)instance).state463 = null;
        ((MovementFreezeController)instance).enabled333 = true;
    }

    public static void stopImpl(Object instance) {
        execStep533(instance, true);
    }

    public static void execStep347(Object obj, Object obj2) {
        Object obj3 = resolveObject571();
        if (((Minecraft)obj3).isSameThread()) {
            boolean obj4 = obj2 instanceof ServerboundMovePlayerPacket;
            if (obj4) {
                ServerboundMovePlayerPacket obj5 = (ServerboundMovePlayerPacket)obj2;
                if (obj5.hasRotation() && ((Minecraft)obj3).getConnection() != null) {
                    float yRot = obj5.getYRot(0.0F);
                    ((MovementFreezeController)obj).ratio1300 = yRot;
                    float xRot = obj5.getXRot(0.0F);
                    ((MovementFreezeController)obj).ratio1301 = xRot;
                    Connection connection = ((Minecraft)obj3).getConnection().getConnection();
                    ((MovementFreezeController)obj).state466 = connection;
                    LocalPlayer player = ((Minecraft)obj3).player;
                    ((MovementFreezeController)obj).state467 = player;
                    ClientLevel level = ((Minecraft)obj3).level;
                    ((MovementFreezeController)obj).state468 = level;
                    ((MovementFreezeController)obj).enabled335 = true;
                }
            }

            if (activeImpl(obj)) {
                boolean obj6 = obj2 instanceof ServerboundAttackPacket;
                if (obj6) {
                    long tickCount = ((LocalPlayer)((MovementFreezeController)obj).state460).tickCount;
                    ((MovementFreezeController)obj).stamp312 = tickCount;
                }

                if (((MovementFreezeController)obj).state465 != null) {
                    Object obj7 = ((MovementFreezeController)obj).state465;
                    if (obj2 == obj7) {
                        long tickCount2 = ((LocalPlayer)((MovementFreezeController)obj).state460).tickCount;
                        ((MovementFreezeController)obj).stamp310 = tickCount2;
                        LocalPlayerAccessor1 localPlayerAccessor1 = (LocalPlayerAccessor1)((MovementFreezeController)obj).state460;
                        double x = ((Vec3)((MovementFreezeController)obj).state464).x;
                        localPlayerAccessor1.veylance$setLastSentX(x);
                        double y = ((Vec3)((MovementFreezeController)obj).state464).y;
                        localPlayerAccessor1.veylance$setLastSentY(y);
                        double z = ((Vec3)((MovementFreezeController)obj).state464).z;
                        localPlayerAccessor1.veylance$setLastSentZ(z);
                        if (((ServerboundMovePlayerPacket)((MovementFreezeController)obj).state465).hasRotation()) {
                            float yRot2 = ((ServerboundMovePlayerPacket)((MovementFreezeController)obj).state465).getYRot(0.0F);
                            localPlayerAccessor1.veylance$setLastSentYaw(yRot2);
                            float xRot2 = ((ServerboundMovePlayerPacket)((MovementFreezeController)obj).state465).getXRot(0.0F);
                            localPlayerAccessor1.veylance$setLastSentPitch(xRot2);
                        }

                        return;
                    }
                }
            }
        }
    }

    public static boolean runStep360(Object obj) {
        LocalPlayer player = ((Minecraft)resolveObject571()).player;
        if (player == null) {
            return false;
        }

        long obj2 = ((MovementFreezeController)obj).stamp312;
        long tickCount = player.tickCount;
        return Long.compare(obj2, tickCount) == 0;
    }

    public static boolean runStep222(Object obj) {
        if (activeImpl(obj)) {
            return true;
        }

        Object obj2 = resolveObject571();
        if (((MovementFreezeController)obj).state461 == null) {
            return false;
        }

        Object obj3 = ((MovementFreezeController)obj).state461;
        LocalPlayer player = ((Minecraft)obj2).player;
        if (obj3 != player) {
            return false;
        }

        Object obj4 = ((MovementFreezeController)obj).state463;
        ClientLevel level = ((Minecraft)obj2).level;
        if (obj4 != level) {
            return false;
        }

        int tickCount = ((Minecraft)obj2).player.tickCount;
        int i = ((MovementFreezeController)obj).count943;
        if (tickCount - i < 0) {
            return false;
        }

        int tickCount2 = ((Minecraft)obj2).player.tickCount;
        int i2 = ((MovementFreezeController)obj).count943;
        return tickCount2 - i2 > 1 ? false : evalCheck239(obj);
    }

    public static boolean runStep158(Object obj, Object obj2, Object obj3) {
        Object obj4 = resolveObject571();
        if (((Minecraft)obj4).getConnection() == null) {
            return false;
        }

        Connection connection = ((Minecraft)obj4).getConnection().getConnection();
        if (obj2 != connection) {
            return false;
        }

        if (((Minecraft)obj4).isSameThread()) {
            boolean obj5 = obj3 instanceof ServerboundUseItemPacket;
            if (obj5) {
                ServerboundUseItemPacket obj6 = (ServerboundUseItemPacket)obj3;
                if (activeImpl(obj)) {
                    long tickCount = ((Minecraft)obj4).player.tickCount;
                    ((MovementFreezeController)obj).stamp311 = tickCount;
                    int tickCount2 = ((Minecraft)obj4).player.tickCount;
                    execStep306(obj, tickCount2);
                    execStep371(obj, obj2);
                    ((MovementFreezeController)obj).arrayDeque9.clear();
                    float f = obj6.yRot();
                    float f2 = obj6.xRot();
                    execStep65(obj, f, f2);
                    LocalPlayer player = ((Minecraft)obj4).player;
                    InteractionHand interactionHand = obj6.hand();
                    ItemStack itemInHand = player.getItemInHand(interactionHand);
                    Item windCharge = Items.WIND_CHARGE;
                    if (itemInHand.is(windCharge)) {
                        Object obj7 = ((MovementFreezeController)obj).state460;
                        Object obj8 = ((MovementFreezeController)obj).state462;
                        stopImpl(obj);
                        ((MovementFreezeController)obj).state469 = obj7;
                        ((MovementFreezeController)obj).state470 = obj8;
                        int tickCount3 = ((LocalPlayer)obj7).tickCount;
                        ((MovementFreezeController)obj).count944 = tickCount3;
                        ((MovementFreezeController)obj).enabled337 = false;
                    }

                    return false;
                }
            }
        }

        if (!activeImpl(obj)) {
            return false;
        }

        boolean obj9 = obj3 instanceof ServerboundClientTickEndPacket;
        if (obj9) {
            if (((Minecraft)obj4).isSameThread()) {
                long obj10 = ((MovementFreezeController)obj).stamp310;
                long tickCount4 = ((LocalPlayer)((MovementFreezeController)obj).state460).tickCount;
                if (Long.compare(obj10, tickCount4) == 0) {
                    return false;
                }

                int tickCount5 = ((LocalPlayer)((MovementFreezeController)obj).state460).tickCount;
                execStep306(obj, tickCount5);
                execStep371(obj, obj2);
                if (runStep121(obj)) {
                    ((MovementFreezeController)obj).arrayDeque9.clear();
                }

                execStep842(obj);
            }

            return false;
        } else {
            Object obj11 = ((MovementFreezeController)obj).state471;
            if (obj3 == obj11) {
                return false;
            }

            label87: {
                if (((Minecraft)obj4).isSameThread()) {
                    boolean obj12 = obj3 instanceof ServerboundAttackPacket;
                    if (obj12) {
                        break label87;
                    }

                    boolean obj13 = obj3 instanceof ServerboundPunchPacket;
                    if (obj13 && !((MovementFreezeController)obj).arrayDeque9.isEmpty()) {
                        Object obj14 = ((MovementFreezeController)obj).arrayDeque9.peekLast();
                        int tickResult = MovementFreezeController.QueuedAction.tickImpl((MovementFreezeController.QueuedAction)obj14);
                        int tickCount6 = ((LocalPlayer)((MovementFreezeController)obj).state460).tickCount;
                        if (tickResult == tickCount6) {
                            break label87;
                        }
                    }
                }

                boolean obj16 = obj3 instanceof ServerboundMovePlayerPacket;
                if (!obj16) {
                    return false;
                }

                ServerboundMovePlayerPacket obj17 = (ServerboundMovePlayerPacket)obj3;
                Object obj18 = ((MovementFreezeController)obj).state465;
                if (obj3 == obj18) {
                    return false;
                }

                if (((Minecraft)obj4).isSameThread() && obj17.hasRotation()) {
                    float yRot = obj17.getYRot(0.0F);
                    float xRot = obj17.getXRot(0.0F);
                    execStep65(obj, yRot, xRot);
                }

                return true;
            }

            if (((MovementFreezeController)obj).arrayDeque9.size() < 8) {
                ArrayDeque obj15 = ((MovementFreezeController)obj).arrayDeque9;
                int tickCount7 = ((LocalPlayer)((MovementFreezeController)obj).state460).tickCount;
                MovementFreezeController.QueuedAction queuedAction = new MovementFreezeController.QueuedAction((Packet<?>)obj3, tickCount7);
                obj15.addLast(queuedAction);
            }

            return true;
        }
    }

    public static void execStep599(Object obj) {
        ((MovementFreezeController)obj).enabled336 = false;
    }

    public static void execStep243(Object obj) {
        if (activeImpl(obj) && ((MovementFreezeController)obj).state464 != null) {
            Object obj2 = ((MovementFreezeController)obj).state460;
            Object obj3 = ((MovementFreezeController)obj).state464;
            ((LocalPlayer)obj2).setPos((Vec3)obj3);
            ((LocalPlayer)((MovementFreezeController)obj).state460).setNoGravity(true);
            Object obj4 = ((MovementFreezeController)obj).state460;
            Vec3 zero = Vec3.ZERO;
            ((LocalPlayer)obj4).setDeltaMovement(zero);
        }
    }

    public static void execStep65(Object obj, float f, float f2) {
        if (Float.isFinite(f) && Float.isFinite(f2)) {
            ((MovementFreezeController)obj).ratio1298 = f;
            float f3 = -90.0F;
            float f4 = Mth.clamp(f2, f3, 90.0F);
            ((MovementFreezeController)obj).ratio1299 = f4;
        }
    }

    public static void execStep355(Object obj, boolean flag) {
        label100: {
            boolean obj2 = flag;
            Object obj3 = resolveObject571();
            if (((MovementFreezeController)obj).state469 != null) {
                Object obj4 = ((MovementFreezeController)obj).state469;
                LocalPlayer player = ((Minecraft)obj3).player;
                if (obj4 != player) {
                    break label100;
                }

                Object obj5 = ((MovementFreezeController)obj).state470;
                ClientLevel level = ((Minecraft)obj3).level;
                if (obj5 != level || !((LocalPlayer)((MovementFreezeController)obj).state469).isAlive()) {
                    break label100;
                }

                double y = ((LocalPlayer)((MovementFreezeController)obj).state469).getDeltaMovement().y;
                int i = y != 0.0 ? (!Double.isNaN(y) && !Double.isNaN(0.0) ? Double.compare(y, 0.0) : -1) : 0;
                if (i > 0) {
                    ((MovementFreezeController)obj).enabled337 = true;
                    return;
                }

                if (!((MovementFreezeController)obj).enabled337) {
                    int tickCount = ((LocalPlayer)((MovementFreezeController)obj).state469).tickCount;
                    int i2 = ((MovementFreezeController)obj).count944;
                    if (tickCount - i2 < 10) {
                        return;
                    }
                }

                ((MovementFreezeController)obj).state469 = null;
                ((MovementFreezeController)obj).state470 = null;
            }

            label81: {
                label102: {
                    if (((MovementFreezeController)obj).state460 != null) {
                        Object obj6 = ((MovementFreezeController)obj).state460;
                        LocalPlayer player2 = ((Minecraft)obj3).player;
                        if (obj6 != player2) {
                            break label102;
                        }

                        Object obj7 = ((MovementFreezeController)obj).state462;
                        ClientLevel level2 = ((Minecraft)obj3).level;
                        if (obj7 != level2) {
                            break label102;
                        }
                    }

                    if (((MovementFreezeController)obj).state461 == null) {
                        break label81;
                    }

                    Object obj8 = ((MovementFreezeController)obj).state461;
                    LocalPlayer player3 = ((Minecraft)obj3).player;
                    if (obj8 == player3) {
                        Object obj9 = ((MovementFreezeController)obj).state463;
                        ClientLevel level3 = ((Minecraft)obj3).level;
                        if (obj9 == level3) {
                            break label81;
                        }
                    }
                }

                stopImpl(obj);
            }

            if (!evalCheck239(obj)) {
                stopImpl(obj);
                return;
            }

            LocalPlayer player4 = ((Minecraft)obj3).player;
            if (!((MovementFreezeController)obj).enabled333) {
                if (!obj2) {
                    return;
                }

                double y2 = player4.getDeltaMovement().y;
                int i3 = y2 != 0.0 ? (!Double.isNaN(y2) && !Double.isNaN(0.0) ? Double.compare(y2, 0.0) : -1) : 0;
                if (i3 > 0) {
                    return;
                }

                Vec3 obj10 = player4.position();
                freezeImpl(obj, player4, obj10);
            }

            execStep243(obj);
            ClientPacketListener connection = player4.connection;
            Action startFallFlying = Action.START_FALL_FLYING;
            ServerboundPlayerCommandPacket serverboundPlayerCommandPacket = new ServerboundPlayerCommandPacket(player4, startFallFlying);
            connection.send(serverboundPlayerCommandPacket);
            return;
        }

        stopImpl(obj);
    }

    public static boolean runStep121(Object obj) {
        Object obj2 = resolveObject571();
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        if (((Minecraft)obj2).player != null) {
            long obj3 = ((MovementFreezeController)obj).stamp311;
            long tickCount = ((Minecraft)obj2).player.tickCount;
            if (Long.compare(obj3, tickCount) == 0) {
                return true;
            }
        }

        LocalPlayer player = ((Minecraft)obj2).player;
        return InteractionRotationState.hasInteractionRotation((Minecraft)obj2, player)
            ? true
            : inventoryMoveModule != null && InventoryMoveModule.runStep384(inventoryMoveModule);
    }

    public static void execStep306(Object obj, int i) {
        ArrayDeque obj2 = ((MovementFreezeController)obj).arrayDeque9;
        Predicate pred = resolvePredicate18(i);
        obj2.removeIf(pred);
    }

    public static void execStep371(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        try {
            while (!((MovementFreezeController)obj3).arrayDeque9.isEmpty()) {
                Object obj5 = ((MovementFreezeController)obj3).arrayDeque9.peekFirst();
                long tickResult = MovementFreezeController.QueuedAction.tickImpl((MovementFreezeController.QueuedAction)obj5);
                long l = ((MovementFreezeController)obj3).stamp310;
                if (Long.compare(tickResult, l) > 0) {
                    break;
                }

                Object obj6 = ((MovementFreezeController)obj3).arrayDeque9.removeFirst();
                Object packetResult = MovementFreezeController.QueuedAction.packetImpl((MovementFreezeController.QueuedAction)obj6);
                ((MovementFreezeController)obj3).state471 = packetResult;
                Object obj7 = ((MovementFreezeController)obj3).state471;
                ((Connection)obj4).send((Packet<?>)obj7);
            }
        } catch (Throwable failure) {
            ((MovementFreezeController)obj3).state471 = null;
            throw Exceptions.rethrow(failure);
        }

        ((MovementFreezeController)obj3).state471 = null;


    }

    public static void execStep533(Object obj, boolean flag) {
        boolean obj2 = flag;
        if (activeImpl(obj)) {
            Object obj3 = ((MovementFreezeController)obj).state460;
            boolean flag2 = ((MovementFreezeController)obj).enabled334;
            ((LocalPlayer)obj3).setNoGravity(flag2);
        }

        if (obj2) {
            execStep588(obj);
            ((MovementFreezeController)obj).enabled335 = false;
            ((MovementFreezeController)obj).state466 = null;
            ((MovementFreezeController)obj).state467 = null;
            ((MovementFreezeController)obj).state468 = null;
            ((MovementFreezeController)obj).enabled336 = false;
            ((MovementFreezeController)obj).state469 = null;
            ((MovementFreezeController)obj).state470 = null;
            ((MovementFreezeController)obj).enabled337 = false;
            ((MovementFreezeController)obj).arrayDeque9.clear();
        }

        ((MovementFreezeController)obj).state471 = null;
        ((MovementFreezeController)obj).enabled333 = false;
        ((MovementFreezeController)obj).state460 = null;
        ((MovementFreezeController)obj).state462 = null;
        ((MovementFreezeController)obj).state464 = null;
        ((MovementFreezeController)obj).state465 = null;
        ((MovementFreezeController)obj).state461 = null;
        ((MovementFreezeController)obj).state463 = null;
    }

    public static boolean evalCheck239(Object obj) {
        Object obj2 = resolveObject571();
        LocalPlayer player = ((Minecraft)obj2).player;
        return player != null
            && ((Minecraft)obj2).level != null
            && ((Minecraft)obj2).getConnection() != null
            && ((Minecraft)obj2).gui.screen() == null
            && player.isAlive()
            && !player.onGround()
            && !player.isInWater()
            && !player.isInLava()
            && !player.onClimbable()
            && !player.isPassenger()
            && !player.isSpectator()
            && !player.getAbilities().flying
            && !player.isFallFlying();
    }

    public static Object resolveObject571() {
        return Minecraft.getInstance();
    }

    public static void execStep842(Object obj) {
        Object obj2 = obj;
        if (activeImpl(obj) && ((MovementFreezeController)obj).state464 != null && ((MovementFreezeController)obj).state465 == null) {
            long obj3 = ((MovementFreezeController)obj).stamp310;
            long tickCount = ((LocalPlayer)((MovementFreezeController)obj).state460).tickCount;
            if (Long.compare(obj3, tickCount) != 0) {
                label72: {
                    Connection connection = ((LocalPlayer)((MovementFreezeController)obj).state460).connection.getConnection();
                    if (((MovementFreezeController)obj).enabled335 && ((MovementFreezeController)obj).state466 == connection) {
                        Object obj4 = ((MovementFreezeController)obj).state467;
                        Object obj5 = ((MovementFreezeController)obj).state460;
                        if (obj4 == obj5) {
                            Object obj6 = ((MovementFreezeController)obj).state468;
                            Object obj7 = ((MovementFreezeController)obj).state462;
                            if (obj6 == obj7) {
                                break label72;
                            }
                        }
                    }

                    LocalPlayerAccessor1 obj8 = (LocalPlayerAccessor1)((MovementFreezeController)obj).state460;
                    float f = obj8.veylance$lastSentYaw();
                    ((MovementFreezeController)obj).ratio1300 = f;
                    float f2 = obj8.veylance$lastSentPitch();
                    ((MovementFreezeController)obj).ratio1301 = f2;
                    ((MovementFreezeController)obj).enabled335 = true;
                    ((MovementFreezeController)obj).state466 = connection;
                    Object obj9 = ((MovementFreezeController)obj).state460;
                    ((MovementFreezeController)obj).state467 = obj9;
                    Object obj10 = ((MovementFreezeController)obj).state462;
                    ((MovementFreezeController)obj).state468 = obj10;
                }

                Object obj13;
                label59: {
                    float obj11 = ((MovementFreezeController)obj).ratio1298;
                    float f3 = ((MovementFreezeController)obj).ratio1300;
                    int i = obj11 != f3 ? (!Float.isNaN(obj11) && !Float.isNaN(f3) ? Float.compare(obj11, f3) : -1) : 0;
                    if (i == 0) {
                        float obj12 = ((MovementFreezeController)obj).ratio1299;
                        float f4 = ((MovementFreezeController)obj).ratio1301;
                        int i2 = obj12 != f4 ? (!Float.isNaN(obj12) && !Float.isNaN(f4) ? Float.compare(obj12, f4) : -1) : 0;
                        if (i2 == 0) {
                            double x = ((Vec3)((MovementFreezeController)obj).state464).x;
                            double y = ((Vec3)((MovementFreezeController)obj).state464).y;
                            double z = ((Vec3)((MovementFreezeController)obj).state464).z;
                            boolean flag = ((LocalPlayer)((MovementFreezeController)obj).state460).onGround();
                            boolean horizontalCollision = ((LocalPlayer)((MovementFreezeController)obj).state460).horizontalCollision;
                            obj13 = new Pos(x, y, z, flag, horizontalCollision);
                            break label59;
                        }
                    }

                    double x2 = ((Vec3)((MovementFreezeController)obj).state464).x;
                    double y2 = ((Vec3)((MovementFreezeController)obj).state464).y;
                    double z2 = ((Vec3)((MovementFreezeController)obj).state464).z;
                    float f5 = ((MovementFreezeController)obj).ratio1298;
                    float f6 = ((MovementFreezeController)obj).ratio1299;
                    boolean flag2 = ((LocalPlayer)((MovementFreezeController)obj).state460).onGround();
                    boolean horizontalCollision2 = ((LocalPlayer)((MovementFreezeController)obj).state460).horizontalCollision;
                    obj13 = new PosRot(x2, y2, z2, f5, f6, flag2, horizontalCollision2);
                }

                ((MovementFreezeController)obj).state465 = obj13;

                try {
                    ClientPacketListener connection2 = ((LocalPlayer)((MovementFreezeController)obj2).state460).connection;
                    Object obj14 = ((MovementFreezeController)obj2).state465;
                    connection2.send((Packet<?>)obj14);
                } catch (Throwable failure) {
                    ((MovementFreezeController)obj).state465 = null;
                    throw Exceptions.rethrow(failure);
                }

                ((MovementFreezeController)obj).state465 = null;
                return;
            }
        }


    }

    public static void execStep588(Object obj) {
        Object obj2 = resolveObject571();
        LocalPlayer player = ((Minecraft)obj2).player;
        if (!((MovementFreezeController)obj).arrayDeque9.isEmpty() && ((Minecraft)obj2).isSameThread() && player != null && ((Minecraft)obj2).getConnection() != null
            )
         {
            if (((MovementFreezeController)obj).state460 == null || ((MovementFreezeController)obj).state460 == player) {
                int tickCount = player.tickCount;
                execStep306(obj, tickCount);
                Connection connection = ((Minecraft)obj2).getConnection().getConnection();
                execStep371(obj, connection);
            }
        }
    }

    public static Predicate<MovementFreezeController.QueuedAction> makeReturn85(int i) {
        return (_p0) -> MovementFreezeController.readValue302(i, (MovementFreezeController.QueuedAction)_p0);
    }

    public static boolean readValue302(int i, MovementFreezeController.QueuedAction queuedAction) {
        return lmb_dropStaleAttacks_0(i, queuedAction);
    }

    public record QueuedAction(Packet<?> packet, int tick) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText115((MovementFreezeController.QueuedAction)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum198((MovementFreezeController.QueuedAction)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public Packet<?> packet() {
            return (Packet<?>)packetImpl(this);
        }

        public int tick() {
            return tickImpl(this);
        }

        private static String buildText115(MovementFreezeController.QueuedAction queuedAction) {
            return RecordSupport.toString(queuedAction, MovementFreezeController.QueuedAction.class, "packet;tick", "1:packet\n1:tick");
        }

        private static int calcNum198(MovementFreezeController.QueuedAction queuedAction) {
            return RecordSupport.hashCode(queuedAction, MovementFreezeController.QueuedAction.class, "packet;tick", "1:packet\n1:tick");
        }

        private static boolean evalCheck522(MovementFreezeController.QueuedAction queuedAction, Object obj) {
            return RecordSupport.equals(queuedAction, obj, MovementFreezeController.QueuedAction.class, "packet;tick", "1:packet\n1:tick");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck522((MovementFreezeController.QueuedAction)instance, obj);
        }

        public static Object packetImpl(Object instance) {
            return ((MovementFreezeController.QueuedAction)instance).packet;
        }

        public static int tickImpl(Object instance) {
            return ((MovementFreezeController.QueuedAction)instance).tick;
        }

    }

}
