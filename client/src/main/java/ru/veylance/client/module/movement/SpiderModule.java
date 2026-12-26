package ru.veylance.client.module.movement;
import ru.veylance.client.util.AnarchyServerContext;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.SpiderMovementMath;
import ru.veylance.client.util.SpiderTraceLogger;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.veylance.mixin.LivingEntityAccessor1;
import ru.veylance.mixin.MultiPlayerGameModeAccessor1;
import ru.veylance.mixin.MultiPlayerGameModeAccessor2;
import ru.veylance.client.util.RecordSupport;

public final class SpiderModule extends ClientModule {
    private static final double coord225 = 0.1;
    private static final double coord226 = 0.05;
    private static final double coord227 = 0.5;
    private static final double coord228 = 0.5;
    private static final double coord229 = -0.1;
    private static final double coord230 = 0.5;
    private static final int count970 = 40;
    private static final int count971 = 20;
    private static final int count972 = 22;
    private static final int count973 = 40;
    private static SpiderModule spiderModule1;
    private static final float ratio1306 = 90.0F;
    private Object state492;
    private boolean enabled371;
    private boolean enabled372;
    private boolean enabled373;
    private boolean enabled374;
    private int count974;
    private int count975;
    private int count976;
    private double coord231 = Double.longBitsToDouble(9221120237041090560L);
    private int count977 = -1;
    private int count978;
    private boolean enabled375;
    private int count979;
    private float ratio1307;
    private float ratio1308;
    private float ratio1309;
    private long stamp337;
    private final SpiderTraceLogger spiderTraceLogger1;

    public SpiderModule() {
        super("spider", "Spider", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
        this.spiderTraceLogger1 = new SpiderTraceLogger();
        spiderModule1 = this;
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        LocalPlayer player = ((Minecraft)resolveObject493()).player;
        execStep70(instance, player);
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    protected void onSuspend() {
        Object instance = this;
        onDisableImpl(instance);
        ((SpiderModule)instance).enabled375 = false;
        }

    public void process255(Packet packet) {
        execStep63(this, packet);
    }

    public void process253(ClientboundPlayerPositionPacket var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        LocalPlayer player = ((Minecraft)resolveObject493()).player;
        if (SpiderTraceLogger.activeImpl(((SpiderModule)obj).spiderTraceLogger1)) {
            SpiderTraceLogger obj3 = ((SpiderModule)obj).spiderTraceLogger1;
            int i = ((ClientboundPlayerPositionPacket)obj2).id();
            Object obj4 = resolveObject373(((ClientboundPlayerPositionPacket)obj2).change().position());
            Object obj5 = resolveObject373(((ClientboundPlayerPositionPacket)obj2).change().deltaMovement());
            Object obj6 = resolveObject22(((ClientboundPlayerPositionPacket)obj2).change().yRot());
            Object obj7 = resolveObject22(((ClientboundPlayerPositionPacket)obj2).change().xRot());
            String str = String.valueOf(((ClientboundPlayerPositionPacket)obj2).relatives());
            String str2;
            if (player == null) {
                str2 = "";
            } else {
                Object obj8 = resolveObject196(player.getX());
                Object obj9 = resolveObject196(player.getY());
                Object obj10 = resolveObject196(player.getZ());
                str2 = ("  (client was at " + obj8 + "," + obj9 + "," + obj10 + ")");
            }

            String obj11 = ("TELEPORT id=" + i + " pos=" + obj4 + " vel=" + obj5 + " rot=" + obj6 + "," + obj7 + " relative=" + str + str2);
            SpiderTraceLogger.lineImpl(obj3, "S", obj11);
        }

        Set obj12 = ((ClientboundPlayerPositionPacket)obj2).relatives();
        Relative yRot = Relative.Y_ROT;
        boolean flag = obj12.contains(yRot);
        Set set = ((ClientboundPlayerPositionPacket)obj2).relatives();
        Relative xRot = Relative.X_ROT;
        boolean flag2 = set.contains(xRot);
        float f2;
        if (flag) {
            float obj13 = ((SpiderModule)obj).ratio1308;
            float f = ((ClientboundPlayerPositionPacket)obj2).change().yRot();
            f2 = obj13 + f;
        } else {
            f2 = ((ClientboundPlayerPositionPacket)obj2).change().yRot();
        }

        ((SpiderModule)obj).ratio1308 = f2;
        float f4;
        if (flag2) {
            float obj14 = ((SpiderModule)obj).ratio1309;
            float f3 = ((ClientboundPlayerPositionPacket)obj2).change().xRot();
            f4 = obj14 + f3;
        } else {
            f4 = ((ClientboundPlayerPositionPacket)obj2).change().xRot();
        }

        ((SpiderModule)obj).ratio1309 = f4;
        LocalPlayer player2 = ((Minecraft)resolveObject493()).player;
        if (((SpiderModule)obj).isEnabled() && ((SpiderModule)obj).enabled371 && player2 != null) {
            Object obj15 = ((SpiderModule)obj).state492;
            if (player2 == obj15) {
                execStep172(obj, player2, "setback");
                ((SpiderModule)obj).count978 = 22;
                return;
            }
        }
        }

    public void process252() {
        execStep881(this);
    }

    public void process251() {
        Object obj = this;
        LocalPlayer player = ((Minecraft)resolveObject493()).player;
        if (player != null) {
            Object obj2 = ((SpiderModule)obj).state492;
            if (player == obj2 && ((Minecraft)resolveObject493()).level != null) {
                if (!((SpiderModule)obj).enabled372 && player.onGround()) {
                    double y = player.getY();
                    ((SpiderModule)obj).coord231 = y;
                }

                if (((SpiderModule)obj).isEnabled() && ((SpiderModule)obj).enabled371) {
                    if (((SpiderModule)obj).enabled372) {
                        execStep932(obj, player);
                    } else if (player.onGround() && !((SpiderModule)obj).enabled374) {
                        ((SpiderModule)obj).enabled373 = true;
                        ((SpiderModule)obj).count976 = 0;
                        int i = Mth.floor(player.getY() + 1.0E-4);
                        ((SpiderModule)obj).count975 = i;
                    }

                    execStep352(obj, player);
                }

                if (SpiderTraceLogger.activeImpl(((SpiderModule)obj).spiderTraceLogger1)) {
                    SpiderTraceLogger obj3 = ((SpiderModule)obj).spiderTraceLogger1;
                    Object obj4 = resolveObject82(player);
                    boolean flag = ((SpiderModule)obj).enabled371;
                    boolean flag2 = ((SpiderModule)obj).enabled373;
                    Object obj5 = resolveObject196(((SpiderModule)obj).coord231);
                    Object obj6 = resolveObject22(runStep108(player.getXRot()));
                    String str = ("tick " + obj4 + " engaged=" + flag + " jumpNext=" + flag2 + " ground=" + obj5 + " sendPitch=" + obj6);
                    SpiderTraceLogger.lineImpl(obj3, "SPIDER", str);
                }

                return;
            }
        }
        }

    public void process254(Packet packet) {
        execStep119(this, packet);
    }

    public void process256(Packet packet) {
        execStep517(this, packet);
    }

    public Boolean isValid18() {
        Object obj = this;
        LocalPlayer player = ((Minecraft)resolveObject493()).player;
        if (((SpiderModule)obj).isEnabled() && ((SpiderModule)obj).enabled371 && player != null) {
            Object obj2 = ((SpiderModule)obj).state492;
            if (player == obj2) {
                return (Boolean)(((SpiderModule)obj).enabled374);
            }
        }

        return null;
        }

    public boolean isValid17() {
        Object obj = this;
        LocalPlayer player = ((Minecraft)resolveObject493()).player;
        if (!((SpiderModule)obj).isEnabled()) {
            return false;
        } else if (((SpiderModule)obj).enabled371 && player != null) {
            Object obj2 = ((SpiderModule)obj).state492;
            return player != obj2 ? false : !((SpiderModule)obj).enabled374;
        } else {
            return false;
        }
        }

    public static boolean isValid16() {
        return spiderModule1 != null && spiderModule1.isEnabled() && spiderModule1.enabled371;
        }

    public static boolean check232() {
        return runStep204();
    }

    public static float compute183(float f) {
        return f;
        }

    public static float compute182(float f) {
        return runStep108(f);
    }

    public static float compute181() {
        return runStep321();
    }

    public static float compute180() {
        return runStep382();
    }

    public static float compute179() {
        return runStep321();
        }

    public static float compute178() {
        return runStep382();
        }

    private static Packet lmb_interact_0(BlockHitResult var0_arg, int i) {
        Object obj = var0_arg;
        InteractionHand mainHand = InteractionHand.MAIN_HAND;
        return (Packet)(new ServerboundUseItemOnPacket(mainHand, (BlockHitResult)obj, i));
        }

    private static PredictiveAction resolvePredictiveAction2(BlockHitResult blockHitResult) {
        return makeReturn426(blockHitResult);
    }

    public static void onDisableImpl(Object instance) {
        LocalPlayer player = ((Minecraft)resolveObject493()).player;
        if (player != null) {
            Object obj = ((SpiderModule)instance).state492;
            if (player == obj) {
                execStep172(instance, player, "module-off");
            }
        }

        ((SpiderModule)instance).enabled371 = false;
        ((SpiderModule)instance).enabled372 = false;
        ((SpiderModule)instance).enabled373 = false;
        ((SpiderModule)instance).enabled374 = false;
        ((SpiderModule)instance).count976 = 0;
    }

    public static void execStep881(Object obj) {
        Object obj2 = resolveObject493();
        LocalPlayer player = ((Minecraft)obj2).player;
        Object obj3 = ((SpiderModule)obj).state492;
        if (player != obj3) {
            execStep70(obj, player);
        }

        if (player != null && ((Minecraft)obj2).level != null && ((Minecraft)obj2).gameMode != null && !((Minecraft)obj2).isPaused()) {
            SpiderTraceLogger obj4 = ((SpiderModule)obj).spiderTraceLogger1;
            boolean flag = ((SpiderModule)obj).enabled371;
            SpiderTraceLogger.tickImpl(obj4, flag);
            ((SpiderModule)obj).enabled372 = false;
            boolean flag2 = ((SpiderModule)obj).enabled373;
            ((SpiderModule)obj).enabled374 = flag2;
            ((SpiderModule)obj).enabled373 = false;
            if (!((SpiderModule)obj).isEnabled()) {
                execStep910(obj, player);
            } else {
                if (((SpiderModule)obj).count978 > 0) {
                    int obj5 = ((SpiderModule)obj).count978 - 1;
                    ((SpiderModule)obj).count978 = obj5;
                }

                if (((SpiderModule)obj).enabled371 && !evalCheck102(obj, obj2, player)) {
                    Object obj6 = resolveObject92(obj, obj2, player);
                    execStep172(obj, player, obj6);
                }

                if (((SpiderModule)obj).enabled371) {
                    double y = player.getY();
                    double d = ((SpiderModule)obj).count975 - 0.5;
                    int i = y != d ? (!Double.isNaN(y) && !Double.isNaN(d) ? Double.compare(y, d) : 1) : 0;
                    if (i < 0) {
                        execStep172(obj, player, "falling");
                    }
                }

                if (!((SpiderModule)obj).enabled371 && ((SpiderModule)obj).count978 == 0) {
                    execStep276(obj, obj2, player);
                }

                if (((SpiderModule)obj).enabled371 && !((SpiderModule)obj).enabled374) {
                    boolean obj7 = player.onGround();
                    label57:
                    if (!obj7) {
                        double y2 = player.getY();
                        double y3 = player.getDeltaMovement().y;
                        int i2 = SpiderMovementMath.landingTop(y2, y3);
                        int minValue = Integer.MIN_VALUE;
                        if (i2 != minValue) {
                            int obj8 = ((SpiderModule)obj).count975;
                            if (i2 <= obj8) {
                                String obj9 = ("no-rise top=" + i2);
                                execStep172(obj, player, obj9);
                                break label57;
                            }
                        }

                        int minValue2 = Integer.MIN_VALUE;
                        if (i2 != minValue2) {
                            int obj10 = Mth.floor(player.getX());
                            int i3 = i2 - 1;
                            int i4 = Mth.floor(player.getZ());
                            BlockPos blockPos = new BlockPos(obj10, i3, i4);
                            double d2 = i2;
                            double d3 = calcScalar32(player);
                            String str = ("landing top=" + i2);
                            if (evalCheck327(obj, obj2, player, blockPos, d2, d3, str)) {
                                ((SpiderModule)obj).enabled372 = true;
                                ((SpiderModule)obj).count974 = i2;
                            }
                        }
                    }
                }

                if (!((SpiderModule)obj).enabled371) {
                    execStep910(obj, player);
                }
            }
        }
    }

    public static float runStep382() {
        LocalPlayer player = ((Minecraft)resolveObject493()).player;
        float f;
        if (player == null) {
            f = 0.0F;
        } else {
            f = ((Minecraft)resolveObject493()).player.getXRot();
        }

        return runStep108(f);
    }

    public static float runStep321() {
        LocalPlayer player = ((Minecraft)resolveObject493()).player;
        float f;
        if (player == null) {
            f = 0.0F;
        } else {
            f = ((Minecraft)resolveObject493()).player.getYRot();
        }

        return f;
    }

    public static boolean runStep204() {
        if (spiderModule1 == null) {
            return false;
        }

        if (!spiderModule1.enabled375) {
            return false;
        }

        if (spiderModule1.state492 == null) {
            return false;
        }

        Object obj = spiderModule1.state492;
        LocalPlayer player = ((Minecraft)resolveObject493()).player;
        return obj == player;
    }

    public static void execStep119(Object obj, Object obj2) {
        if (SpiderTraceLogger.activeImpl(((SpiderModule)obj).spiderTraceLogger1)) {
            LocalPlayer player = ((Minecraft)resolveObject493()).player;
            boolean flag = obj2 instanceof ClientboundSetEntityMotionPacket;
            if (flag) {
                ClientboundSetEntityMotionPacket obj3 = (ClientboundSetEntityMotionPacket)obj2;
                if (player != null) {
                    int obj4 = obj3.id();
                    int id = player.getId();
                    if (obj4 == id) {
                        SpiderTraceLogger obj5 = ((SpiderModule)obj).spiderTraceLogger1;
                        Object obj6 = resolveObject373(obj3.movement());
                        String str = ("VELOCITY " + obj6);
                        SpiderTraceLogger.lineImpl(obj5, "S", str);
                    }
                }
            } else {
                boolean obj7 = obj2 instanceof ClientboundBlockUpdatePacket;
                if (obj7) {
                    ClientboundBlockUpdatePacket obj8 = (ClientboundBlockUpdatePacket)obj2;
                    if (player != null) {
                        BlockPos pos = obj8.getPos();
                        Vec3 vec = player.position();
                        double d = pos.distToCenterSqr(vec);
                        int i = d != 25.0 ? (!Double.isNaN(d) && !Double.isNaN(25.0) ? Double.compare(d, 25.0) : 1) : 0;
                        if (i < 0) {
                            SpiderTraceLogger obj9 = ((SpiderModule)obj).spiderTraceLogger1;
                            Object obj10 = resolveObject535(obj8.getPos());
                            String str2 = String.valueOf(obj8.getBlockState());
                            String str3 = ("BLOCK " + obj10 + " " + str2);
                            SpiderTraceLogger.lineImpl(obj9, "S", str3);
                        }
                    }
                } else {
                    boolean obj11 = obj2 instanceof ClientboundBlockChangedAckPacket;
                    if (obj11) {
                        ClientboundBlockChangedAckPacket obj12 = (ClientboundBlockChangedAckPacket)obj2;
                        SpiderTraceLogger spiderTraceLogger = ((SpiderModule)obj).spiderTraceLogger1;
                        int i2 = obj12.sequence();
                        String str4 = ("BLOCK_ACK seq=" + i2);
                        SpiderTraceLogger.lineImpl(spiderTraceLogger, "S", str4);
                    } else {
                        boolean obj13 = obj2 instanceof ClientboundPingPacket;
                        if (obj13) {
                            ClientboundPingPacket obj14 = (ClientboundPingPacket)obj2;
                            SpiderTraceLogger spiderTraceLogger2 = ((SpiderModule)obj).spiderTraceLogger1;
                            int id2 = obj14.getId();
                            String str5 = ("PING " + id2);
                            SpiderTraceLogger.lineImpl(spiderTraceLogger2, "S", str5);
                        } else {
                            boolean obj15 = obj2 instanceof ClientboundContainerSetSlotPacket;
                            if (obj15) {
                                ClientboundContainerSetSlotPacket obj16 = (ClientboundContainerSetSlotPacket)obj2;
                                SpiderTraceLogger spiderTraceLogger3 = ((SpiderModule)obj).spiderTraceLogger1;
                                int containerId = obj16.getContainerId();
                                int slot = obj16.getSlot();
                                Object obj17 = resolveObject284(obj16.getItem());
                                String str6 = ("SET_SLOT container=" + containerId + " slot=" + slot + " item=" + obj17);
                                SpiderTraceLogger.lineImpl(spiderTraceLogger3, "S", str6);
                            }
                        }
                    }
                }
            }
        }
    }

    public static void execStep63(Object obj, Object obj2) {
        if (SpiderTraceLogger.activeImpl(((SpiderModule)obj).spiderTraceLogger1)) {
            execStep617(obj, obj2);
        }

        boolean obj3 = obj2 instanceof ServerboundMovePlayerPacket;
        if (obj3) {
            ServerboundMovePlayerPacket obj4 = (ServerboundMovePlayerPacket)obj2;
            if (obj4.hasRotation()) {
                float obj5 = ((SpiderModule)obj).ratio1308;
                float yRot = obj4.getYRot(obj5);
                ((SpiderModule)obj).ratio1308 = yRot;
                float f = ((SpiderModule)obj).ratio1309;
                float xRot = obj4.getXRot(f);
                ((SpiderModule)obj).ratio1309 = xRot;
                if (((SpiderModule)obj).enabled375) {
                    float obj6 = ((SpiderModule)obj).ratio1309;
                    ((SpiderModule)obj).ratio1307 = obj6;
                }

                return;
            }
        }
    }

    public static void execStep517(Object obj, Object obj2) {
        if (SpiderTraceLogger.activeImpl(((SpiderModule)obj).spiderTraceLogger1)) {
            boolean obj3 = obj2 instanceof ServerboundPongPacket;
            if (obj3) {
                ServerboundPongPacket obj4 = (ServerboundPongPacket)obj2;
                SpiderTraceLogger spiderTraceLogger = ((SpiderModule)obj).spiderTraceLogger1;
                int id = obj4.getId();
                String str = ("PONG " + id);
                SpiderTraceLogger.lineImpl(spiderTraceLogger, "C", str);
            }
        }
    }

    public static float runStep108(float f) {
        float obj = f;
        if (runStep204()) {
            obj = spiderModule1.ratio1307;
        }

        return obj;
    }

    public static Object resolveObject22(double d) {
        Locale root = Locale.ROOT;
        Object[] args = new Object[1];
        Double d2 = d;
        args[0] = d2;
        return String.format(root, "%.2f", args);
    }

    public static void execStep70(Object obj, Object obj2) {
        ((SpiderModule)obj).state492 = obj2;
        ((SpiderModule)obj).enabled371 = false;
        ((SpiderModule)obj).enabled372 = false;
        ((SpiderModule)obj).enabled373 = false;
        ((SpiderModule)obj).enabled374 = false;
        ((SpiderModule)obj).count976 = 0;
        ((SpiderModule)obj).count977 = -1;
        ((SpiderModule)obj).count978 = 0;
        double d = Double.longBitsToDouble(9221120237041090560L);
        ((SpiderModule)obj).coord231 = d;
        ((SpiderModule)obj).enabled375 = false;
        ((SpiderModule)obj).count979 = 0;
        if (obj2 != null) {
            float yRot = ((LocalPlayer)obj2).getYRot();
            ((SpiderModule)obj).ratio1308 = yRot;
            float xRot = ((LocalPlayer)obj2).getXRot();
            ((SpiderModule)obj).ratio1309 = xRot;
            float f = ((SpiderModule)obj).ratio1309;
            ((SpiderModule)obj).ratio1307 = f;
        }
    }

    public static Object resolveObject82(Object obj) {
        Object obj2 = resolveObject196(((LocalPlayer)obj).getY());
        Object obj3 = resolveObject373(((LocalPlayer)obj).getDeltaMovement());
        boolean flag = ((LocalPlayer)obj).onGround();
        boolean horizontalCollision = ((LocalPlayer)obj).horizontalCollision;
        Object obj4 = resolveObject196(((LocalPlayer)obj).getX());
        Object obj5 = resolveObject196(((LocalPlayer)obj).getZ());
        Object obj6 = resolveObject22(((LocalPlayer)obj).getYRot());
        Object obj7 = resolveObject22(((LocalPlayer)obj).getXRot());
        return ("y=" + obj2 + " vel=" + obj3 + " ground=" + flag + " hcol=" + horizontalCollision + " pos=" + obj4 + "," + obj5 + " camera=" + obj6 + "," + obj7);
    }

    public static Object resolveObject92(Object obj, Object obj2, Object obj3) {
        if (!((LocalPlayer)obj3).input.keyPresses.forward()) {
            return "no-forward";
        } else if (((LocalPlayer)obj3).input.keyPresses.shift()) {
            return "shift";
        } else if (((Minecraft)obj2).gui.screen() != null) {
            return "screen";
        } else if (((LocalPlayer)obj3).isInLiquid()) {
            return "liquid";
        } else {
            return ((LocalPlayer)obj3).onClimbable() ? "climbable" : "gate";
        }
    }

    public static void execStep172(Object obj, Object obj2, Object obj3) {
        if (((SpiderModule)obj).enabled371) {
            SpiderTraceLogger obj4 = ((SpiderModule)obj).spiderTraceLogger1;
            Object obj5 = resolveObject82(obj2);
            String str = ("stop reason=" + obj3 + " " + obj5);
            SpiderTraceLogger.lineImpl(obj4, "SPIDER", str);
        }

        ((SpiderModule)obj).enabled371 = false;
        ((SpiderModule)obj).enabled372 = false;
        ((SpiderModule)obj).enabled373 = false;
        ((SpiderModule)obj).enabled374 = false;
        ((SpiderModule)obj).count976 = 0;
        ((SpiderModule)obj).count979 = 0;
        if (((SpiderModule)obj).count977 >= 0 && ((Minecraft)resolveObject493()).gameMode != null) {
            int obj6 = ((SpiderModule)obj).count977;
            int selectedSlot = ((LocalPlayer)obj2).getInventory().getSelectedSlot();
            if (obj6 != selectedSlot) {
                Inventory inventory = ((LocalPlayer)obj2).getInventory();
                int i = ((SpiderModule)obj).count977;
                inventory.setSelectedSlot(i);
                ((MultiPlayerGameModeAccessor1)((Minecraft)resolveObject493()).gameMode).veylance$syncSelectedSlot();
            }
        }

        ((SpiderModule)obj).count977 = -1;
    }

    public static double calcScalar32(Object obj) {
        Object obj2 = obj;
        double d = ((LivingEntityAccessor1)obj).veylance$getJumpPower();
        double d2 = 0.0;

        for (int i = 0; i < 40; i++) {
            int obj3 = d != 0.0 ? (!Double.isNaN(d) && !Double.isNaN(0.0) ? Double.compare(d, 0.0) : -1) : 0;
            if (obj3 <= 0) {
                break;
            }

            d2 += d;
            double gravity = ((LocalPlayer)obj2).getGravity();
            d = (d - gravity) * 0.98F;
        }

        return d2;
    }

    public static boolean evalCheck102(Object obj, Object obj2, Object obj3) {
        if (!((LocalPlayer)obj3).isAlive()) {
            return false;
        } else if (((LocalPlayer)obj3).isPassenger()) {
            return false;
        } else if (((LocalPlayer)obj3).isSpectator()) {
            return false;
        } else if (((LocalPlayer)obj3).getAbilities().flying) {
            return false;
        } else if (((LocalPlayer)obj3).isFallFlying()) {
            return false;
        } else if (((LocalPlayer)obj3).isInLiquid()) {
            return false;
        } else if (((LocalPlayer)obj3).onClimbable()) {
            return false;
        } else if (((Minecraft)obj2).gui.screen() != null) {
            return false;
        } else {
            AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
            InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
            if (containerMenu != inventoryMenu) {
                return false;
            } else {
                return !((LocalPlayer)obj3).input.keyPresses.forward() ? false : !((LocalPlayer)obj3).input.keyPresses.shift();
            }
        }
    }

    public static Object resolveObject196(double d) {
        Locale root = Locale.ROOT;
        Object[] args = new Object[1];
        Double d2 = d;
        args[0] = d2;
        return String.format(root, "%.5f", args);
    }

    public static void execStep276(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj3;
        if (evalCheck102(obj, obj2, obj3)) {
            if (!((LocalPlayer)obj3).onGround()) {
                double y = ((LocalPlayer)obj3).getDeltaMovement().y;
                double d = -0.1;
                int i = y != d ? (!Double.isNaN(y) && !Double.isNaN(d) ? Double.compare(y, d) : 1) : 0;
                if (i < 0) {
                    return;
                }
            }

            ClientLevel level = ((Minecraft)obj2).level;
            double y2 = ((LocalPlayer)obj3).getY();
            Object obj5 = resolveObject235(obj3, y2);
            if (SpiderModule.Wall.resolveObject728(level, obj3, obj5) != null) {
                int obj6 = -1;
                if (calcNum80(obj3) < 0) {
                    boolean obj7 = false;

                    for (int i2 = 0; i2 < 9; i2++) {
                        boolean obj8 = evalCheck179(((LocalPlayer)obj4).getInventory().getItem(i2));
                        obj7 |= obj8;
                    }

                    if (!obj7) {
                        execStep853(obj, "Spider: нужна кувшинка в хотбаре");
                        return;
                    }

                    obj6 = calcNum16(obj4);
                    if (obj6 < 0) {
                        execStep853(obj, "Spider: нужен слот без блока в хотбаре (пустой или с предметом)");
                        return;
                    }
                }

                ((SpiderModule)obj).enabled371 = true;
                if (((LocalPlayer)obj4).onGround()) {
                    double y3 = ((LocalPlayer)obj4).getY();
                    ((SpiderModule)obj).coord231 = y3;
                }

                ((SpiderModule)obj).count979 = 0;
                int i3 = Mth.floor(((LocalPlayer)obj4).getY() + 1.0E-4);
                ((SpiderModule)obj).count975 = i3;
                ((SpiderModule)obj).count976 = 0;
                if (((LocalPlayer)obj4).onGround()) {
                    ((SpiderModule)obj).enabled374 = true;
                }

                SpiderTraceLogger obj9 = ((SpiderModule)obj).spiderTraceLogger1;
                Object obj10 = resolveObject737(obj, obj2, obj4);
                SpiderTraceLogger.beginImpl(obj9, obj2, obj10);
                SpiderTraceLogger spiderTraceLogger = ((SpiderModule)obj).spiderTraceLogger1;
                Object obj11 = resolveObject82(obj4);
                String str = ("engage " + obj11);
                SpiderTraceLogger.lineImpl(spiderTraceLogger, "SPIDER", str);
                if (obj6 >= 0) {
                    int selectedSlot = ((LocalPlayer)obj4).getInventory().getSelectedSlot();
                    ((SpiderModule)obj).count977 = selectedSlot;
                    ((LocalPlayer)obj4).getInventory().setSelectedSlot(obj6);
                    ((MultiPlayerGameModeAccessor1)((Minecraft)obj2).gameMode).veylance$syncSelectedSlot();
                }

                if (!((SpiderModule)obj).enabled375) {
                    float obj12 = ((SpiderModule)obj).ratio1309;
                    ((SpiderModule)obj).ratio1307 = obj12;
                    ((SpiderModule)obj).enabled375 = true;
                }
            }
        }
    }

    public static Object resolveObject284(Object obj) {
        boolean empty = ((ItemStack)obj).isEmpty();
        String str;
        if (empty) {
            str = "empty";
        } else {
            String obj2 = ((ItemStack)obj).getItem().toString().replace("minecraft:", "");
            int count = ((ItemStack)obj).getCount();
            str = (obj2 + "x" + count);
        }

        return str;
    }

    public static void execStep352(Object obj, Object obj2) {
        double y = ((LocalPlayer)obj2).getY();
        double d = ((LocalPlayer)obj2).getEyeY() - y;
        double y2 = ((LocalPlayer)obj2).getDeltaMovement().y;
        if (((SpiderModule)obj).enabled373) {
            y2 = Math.max(((LivingEntityAccessor1)obj2).veylance$getJumpPower(), y2);
        } else if (((LocalPlayer)obj2).onGround()) {
            return;
        }

        double gravity = ((LocalPlayer)obj2).getGravity();
        int minValue = Integer.MIN_VALUE;

        for (int i = 0; i < 40; i++) {
            int obj3 = SpiderMovementMath.landingTop(y, y2);
            int minValue2 = Integer.MIN_VALUE;
            if (obj3 != minValue2) {
                minValue = obj3;
                break;
            }

            y += y2;
            y2 = (y2 - gravity) * 0.98F;
        }

        int minValue3 = Integer.MIN_VALUE;
        if (minValue != minValue3) {
            int obj4 = minValue - 1;
            ClientLevel level = ((Minecraft)resolveObject493()).level;
            int i2 = Mth.floor(((LocalPlayer)obj2).getX());
            int i3 = Mth.floor(((LocalPlayer)obj2).getZ());
            BlockPos blockPos = new BlockPos(i2, obj4, i3);
            Object obj5 = SpiderModule.Wall.resolveObject728(level, obj2, blockPos);
            if (obj5 != null) {
                double obj6 = y + d;
                double d2 = obj4 + 0.5;
                double d3 = obj6 - d2;
                double travelResult = SpiderModule.Wall.travelImpl(obj5);
                float f = SpiderMovementMath.pitchForDrop(d3, travelResult);
                float f2 = ((SpiderModule)obj).ratio1307;
                float f3 = calcScalar92();
                float f4 = SpiderMovementMath.approachPitch(f2, f, 90.0F, f3);
                ((SpiderModule)obj).ratio1307 = f4;
            }
        }
    }

    public static Object resolveObject373(Object obj) {
        Object obj2 = resolveObject692(((Vec3)obj).x);
        Object obj3 = resolveObject692(((Vec3)obj).y);
        Object obj4 = resolveObject692(((Vec3)obj).z);
        return (obj2 + "," + obj3 + "," + obj4);
    }

    public static void execStep617(Object obj, Object obj2) {
        boolean obj3 = obj2 instanceof ServerboundMovePlayerPacket;
        if (obj3) {
            ServerboundMovePlayerPacket obj4 = (ServerboundMovePlayerPacket)obj2;
            StringBuilder stringBuilder = new StringBuilder("MOVE");
            if (obj4.hasPosition()) {
                StringBuilder obj5 = stringBuilder.append(" pos=");
                Object obj6 = resolveObject196(obj4.getX(0.0));
                StringBuilder sb = obj5.append((String)obj6).append(',');
                Object obj7 = resolveObject196(obj4.getY(0.0));
                StringBuilder sb2 = sb.append((String)obj7).append(',');
                Object obj8 = resolveObject196(obj4.getZ(0.0));
                sb2.append((String)obj8);
            }

            if (obj4.hasRotation()) {
                StringBuilder obj9 = stringBuilder.append(" rot=");
                Object obj10 = resolveObject22(obj4.getYRot(0.0F));
                StringBuilder sb3 = obj9.append((String)obj10).append(',');
                Object obj11 = resolveObject22(obj4.getXRot(0.0F));
                sb3.append((String)obj11);
            }

            StringBuilder obj12 = stringBuilder.append(" ground=");
            boolean onGround = obj4.isOnGround();
            StringBuilder sb4 = obj12.append(onGround).append(" hcol=");
            boolean flag = obj4.horizontalCollision();
            sb4.append(flag);
            SpiderTraceLogger spiderTraceLogger = ((SpiderModule)obj).spiderTraceLogger1;
            String str = stringBuilder.toString();
            SpiderTraceLogger.lineImpl(spiderTraceLogger, "C", str);
        } else {
            boolean obj13 = obj2 instanceof ServerboundUseItemOnPacket;
            if (obj13) {
                ServerboundUseItemOnPacket obj14 = (ServerboundUseItemOnPacket)obj2;
                BlockHitResult blockHitResult = obj14.hitResult();
                SpiderTraceLogger spiderTraceLogger2 = ((SpiderModule)obj).spiderTraceLogger1;
                String str2 = String.valueOf(obj14.hand());
                Object obj15 = resolveObject535(blockHitResult.getBlockPos());
                String str3 = String.valueOf(blockHitResult.getDirection());
                Object obj16 = resolveObject373(blockHitResult.getLocation());
                boolean inside = blockHitResult.isInside();
                int i = obj14.sequence();
                String str4 = ("USE_ON hand=" + str2 + " block=" + obj15 + " face=" + str3 + " at=" + obj16 + " inside=" + inside + " seq=" + i);
                SpiderTraceLogger.lineImpl(spiderTraceLogger2, "C", str4);
            } else {
                boolean obj17 = obj2 instanceof ServerboundPlayerInputPacket;
                if (obj17) {
                    ServerboundPlayerInputPacket obj18 = (ServerboundPlayerInputPacket)obj2;
                    SpiderTraceLogger spiderTraceLogger3 = ((SpiderModule)obj).spiderTraceLogger1;
                    String str5 = String.valueOf(obj18.input());
                    String str6 = ("INPUT " + str5);
                    SpiderTraceLogger.lineImpl(spiderTraceLogger3, "C", str6);
                } else {
                    boolean obj19 = obj2 instanceof ServerboundPlayerActionPacket;
                    if (obj19) {
                        ServerboundPlayerActionPacket obj20 = (ServerboundPlayerActionPacket)obj2;
                        SpiderTraceLogger spiderTraceLogger4 = ((SpiderModule)obj).spiderTraceLogger1;
                        String str7 = String.valueOf(obj20.getAction());
                        int sequence = obj20.getSequence();
                        String str8 = ("ACTION " + str7 + " seq=" + sequence);
                        SpiderTraceLogger.lineImpl(spiderTraceLogger4, "C", str8);
                    } else {
                        boolean obj21 = obj2 instanceof ServerboundSetCarriedItemPacket;
                        if (obj21) {
                            ServerboundSetCarriedItemPacket obj22 = (ServerboundSetCarriedItemPacket)obj2;
                            SpiderTraceLogger spiderTraceLogger5 = ((SpiderModule)obj).spiderTraceLogger1;
                            int slot = obj22.getSlot();
                            String str9 = ("HELD_SLOT " + slot);
                            SpiderTraceLogger.lineImpl(spiderTraceLogger5, "C", str9);
                        }
                    }
                }
            }
        }
    }

    public static Object resolveObject493() {
        return Minecraft.getInstance();
    }

    public static Object resolveObject535(Object obj) {
        int x = ((BlockPos)obj).getX();
        int y = ((BlockPos)obj).getY();
        int z = ((BlockPos)obj).getZ();
        return (x + "," + y + "," + z);
    }

    public static boolean evalCheck327(Object obj, Object obj2, Object obj3, Object obj4, double d, double d2, Object obj5) {
        ClientLevel level = ((Minecraft)obj2).level;
        Object obj6 = SpiderModule.Wall.resolveObject728(level, obj3, obj4);
        int i = calcNum80(obj3);
        if (obj6 != null && i >= 0 && evalCheck282(obj3, d, d2)) {
            Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
            float f = ((SpiderModule)obj).ratio1309;
            float f2 = ((SpiderModule)obj).ratio1308;
            Vec3 vec = Vec3.directionFromRotation(f, f2);
            double d3 = ((LocalPlayer)obj3).blockInteractionRange();
            Vec3 vec2 = vec.scale(d3);
            Vec3 vec3 = eyePosition.add(vec2);
            Block outline = Block.OUTLINE;
            Fluid none = Fluid.NONE;
            ClipContext clipContext = new ClipContext(eyePosition, vec3, outline, none, (Entity)obj3);
            BlockHitResult blockHitResult = level.clip(clipContext);
            Type type = blockHitResult.getType();
            Type block = Type.BLOCK;
            if (type == block) {
                BlockPos blockPos = blockHitResult.getBlockPos();
                Object posResult = SpiderModule.Wall.posImpl(obj6);
                if (blockPos.equals(posResult)) {
                    Direction direction = blockHitResult.getDirection();
                    Direction opposite = ((Direction)SpiderModule.Wall.sideImpl(obj6)).getOpposite();
                    if (direction == opposite) {
                        ClientPacketListener connection = ((Minecraft)obj2).getConnection();
                        if (connection == null) {
                            return false;
                        }

                        int selectedSlot = ((LocalPlayer)obj3).getInventory().getSelectedSlot();
                        SpiderTraceLogger spiderTraceLogger = ((SpiderModule)obj).spiderTraceLogger1;
                        Object obj13 = resolveObject535(SpiderModule.Wall.posImpl(obj6));
                        String str5 = String.valueOf(blockHitResult.getDirection());
                        Object obj14 = resolveObject284(((LocalPlayer)obj3).getInventory().getItem(i));
                        Object obj15 = resolveObject284(((LocalPlayer)obj3).getMainHandItem());
                        Object obj16 = resolveObject196(((LocalPlayer)obj3).getY());
                        Object obj17 = resolveObject692(((LocalPlayer)obj3).getDeltaMovement().y);
                        Object obj18 = resolveObject22(((SpiderModule)obj).ratio1308);
                        Object obj19 = resolveObject22(((SpiderModule)obj).ratio1309);
                        String str6 = ("click " + obj5 + " wall=" + obj13 + " face=" + str5 + " flick=" + i + ":" + obj14 + " back=" + selectedSlot + ":" + obj15 + " feetY=" + obj16 + " velYBefore=" + obj17 + " rot=" + obj18 + "," + obj19);
                        SpiderTraceLogger.lineImpl(spiderTraceLogger, "SPIDER", str6);
                        ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket = new ServerboundSetCarriedItemPacket(i);
                        connection.send(serverboundSetCarriedItemPacket);
                        MultiPlayerGameModeAccessor2 gameMode = (MultiPlayerGameModeAccessor2)((Minecraft)obj2).gameMode;
                        PredictiveAction predictiveAction = resolvePredictiveAction2(blockHitResult);
                        gameMode.veylance$startPrediction(level, predictiveAction);
                        ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket2 = new ServerboundSetCarriedItemPacket(selectedSlot);
                        connection.send(serverboundSetCarriedItemPacket2);
                        return true;
                    }
                }
            }

            SpiderTraceLogger obj8 = ((SpiderModule)obj).spiderTraceLogger1;
            Object obj9 = resolveObject535(SpiderModule.Wall.posImpl(obj6));
            String str = String.valueOf(((Direction)SpiderModule.Wall.sideImpl(obj6)).getOpposite());
            Type type2 = blockHitResult.getType();
            Type block2 = Type.BLOCK;
            String str3;
            if (type2 == block2) {
                Object obj10 = resolveObject535(blockHitResult.getBlockPos());
                String str2 = String.valueOf(blockHitResult.getDirection());
                str3 = (obj10 + "/" + str2);
            } else {
                str3 = "miss";
            }

            Object obj11 = resolveObject22(((SpiderModule)obj).ratio1308);
            Object obj12 = resolveObject22(((SpiderModule)obj).ratio1309);
            String str4 = ("skip reason=ray want=" + obj9 + "/" + str + " got=" + str3 + " rot=" + obj11 + "," + obj12);
            SpiderTraceLogger.lineImpl(obj8, "SPIDER", str4);
            return false;
        } else {
            String obj7;
            if (obj6 == null) {
                obj7 = "no-wall";
            } else if (i < 0) {
                obj7 = "no-item";
            } else {
                obj7 = "ceiling";
            }

            execStep172(obj, obj3, obj7);
            return false;
        }
    }

    public static void execStep910(Object obj, Object obj2) {
        if (((SpiderModule)obj).enabled375) {
            float obj3 = calcScalar92();
            float f = ((SpiderModule)obj).ratio1307;
            float xRot = ((LocalPlayer)obj2).getXRot();
            float f2 = SpiderMovementMath.approachPitch(f, xRot, 90.0F, obj3);
            ((SpiderModule)obj).ratio1307 = f2;
            float f3 = ((SpiderModule)obj).ratio1307;
            float xRot2 = ((LocalPlayer)obj2).getXRot();
            float f4 = Math.abs(f3 - xRot2);
            float f5 = obj3 * 0.5F;
            int i = f4 != f5 ? (!Float.isNaN(f4) && !Float.isNaN(f5) ? Float.compare(f4, f5) : 1) : 0;
            if (i >= 0) {
                int obj4 = ((SpiderModule)obj).count979 + 1;
                ((SpiderModule)obj).count979 = obj4;
                if (obj4 <= 40) {
                    return;
                }
            }

            ((SpiderModule)obj).enabled375 = false;
            ((SpiderModule)obj).count979 = 0;
        }
    }

    public static void execStep932(Object obj, Object obj2) {
        double y = ((LocalPlayer)obj2).getY();
        double d = ((SpiderModule)obj).count974 + 1.0E-4;
        int i = y != d ? (!Double.isNaN(y) && !Double.isNaN(d) ? Double.compare(y, d) : -1) : 0;
        if (i > 0 && !((LocalPlayer)obj2).onGround()) {
            SpiderTraceLogger obj3 = ((SpiderModule)obj).spiderTraceLogger1;
            Object obj4 = resolveObject196(y);
            int i2 = ((SpiderModule)obj).count974;
            String str = ("land-missed y=" + obj4 + " top=" + i2);
            SpiderTraceLogger.lineImpl(obj3, "SPIDER", str);
        } else {
            Vec3 deltaMovement = ((LocalPlayer)obj2).getDeltaMovement();
            double x = ((LocalPlayer)obj2).getX();
            double d2 = ((SpiderModule)obj).count974;
            double z = ((LocalPlayer)obj2).getZ();
            ((LocalPlayer)obj2).setPos(x, d2, z);
            double x2 = deltaMovement.x;
            double d3 = SpiderMovementMath.landedVelocity(((LocalPlayer)obj2).getGravity());
            double z2 = deltaMovement.z;
            ((LocalPlayer)obj2).setDeltaMovement(x2, d3, z2);
            ((LocalPlayer)obj2).setOnGround(true);
            ((LocalPlayer)obj2).resetFallDistance();
            int i3 = ((SpiderModule)obj).count974;
            ((SpiderModule)obj).count975 = i3;
            int i4 = ((SpiderModule)obj).count976 + 1;
            ((SpiderModule)obj).count976 = i4;
            ((SpiderModule)obj).enabled373 = true;
            double d4 = ((SpiderModule)obj).count974 - 1.0E-4;
            int i5 = y != d4 ? (!Double.isNaN(y) && !Double.isNaN(d4) ? Double.compare(y, d4) : -1) : 0;
            if (i5 >= 0) {
                double obj5 = ((SpiderModule)obj).count974;
                ((SpiderModule)obj).coord231 = obj5;
            }

            SpiderTraceLogger obj6 = ((SpiderModule)obj).spiderTraceLogger1;
            int i6 = ((SpiderModule)obj).count974;
            int i7 = ((SpiderModule)obj).count976;
            Object obj7 = resolveObject196(((SpiderModule)obj).coord231);
            Object obj8 = resolveObject196(y);
            Object obj9 = resolveObject692(deltaMovement.y);
            String str2 = ("land top=" + i6 + " landings=" + i7 + " ground=" + obj7 + " yAfterMove=" + obj8 + " velYAfterMove=" + obj9);
            SpiderTraceLogger.lineImpl(obj6, "SPIDER", str2);
        }
    }

    public static int calcNum16(Object obj) {
        Object obj2 = obj;

        for (int i = 0; i < 9; i++) {
            if (((LocalPlayer)obj2).getInventory().getItem(i).isEmpty()) {
                return i;
            }
        }

        for (int i2 = 0; i2 < 9; i2++) {
            boolean obj3 = ((LocalPlayer)obj2).getInventory().getItem(i2).getItem() instanceof BlockItem;
            if (!obj3) {
                return i2;
            }
        }

        return -1;
    }

    public static Object resolveObject235(Object obj, double d) {
        int obj2 = Mth.floor(((LocalPlayer)obj).getX());
        int i = SpiderMovementMath.wallLayer(d);
        int i2 = Mth.floor(((LocalPlayer)obj).getZ());
        return new BlockPos(obj2, i, i2);
    }

    public static boolean evalCheck179(Object obj) {
        if (((ItemStack)obj).isEmpty()) {
            return false;
        }

        Item lilyPad = Items.LILY_PAD;
        return ((ItemStack)obj).is(lilyPad);
    }

    public static int calcNum80(Object obj) {
        Object obj2 = obj;
        boolean flag = ((LocalPlayer)obj).getMainHandItem().getItem() instanceof BlockItem;
        if (flag) {
            return -1;
        }

        int selectedSlot = ((LocalPlayer)obj).getInventory().getSelectedSlot();

        for (int i = 0; i < 9; i++) {
            if (i != selectedSlot && evalCheck179(((LocalPlayer)obj2).getInventory().getItem(i))) {
                return i;
            }
        }

        return -1;
    }

    public static float calcScalar92() {
        Object obj = ((Minecraft)resolveObject493()).options.sensitivity().get();
        float f = ((Double)obj).floatValue() * 0.6F + 0.2F;
        return f * f * f * 8.0F * 0.15F;
    }

    public static boolean evalCheck282(Object obj, double d, double d2) {
        AABB boundingBox = ((LocalPlayer)obj).getBoundingBox();
        double y = ((LocalPlayer)obj).getY();
        double d3 = d - y;
        AABB box = boundingBox.move(0.0, d3, 0.0).deflate(1.0E-5, 0.0, 1.0E-5);
        Vec3 vec3 = new Vec3(0.0, d2, 0.0);
        Level level2 = ((LocalPlayer)obj).level();
        List list = List.of();
        double y2 = Entity.collideBoundingBox((Entity)obj, vec3, box, level2, list).y;
        double d4 = d2 - 1.0E-5;
        int i = y2 != d4 ? (!Double.isNaN(y2) && !Double.isNaN(d4) ? Double.compare(y2, d4) : -1) : 0;
        return i >= 0;
    }

    public static void execStep853(Object obj, Object obj2) {
        long obj3 = System.currentTimeMillis();
        LocalPlayer player = ((Minecraft)resolveObject493()).player;
        if (player != null) {
            long obj4 = ((SpiderModule)obj).stamp337;
            if (Long.compare(obj3, obj4) >= 0) {
                MutableComponent obj5 = Component.literal((String)obj2);
                player.sendOverlayMessage(obj5);
                long l = obj3 + 2000L;
                ((SpiderModule)obj).stamp337 = l;
            }
        }
    }

    public static Object resolveObject692(double d) {
        Locale root = Locale.ROOT;
        Object[] args = new Object[1];
        Double d2 = d;
        args[0] = d2;
        return String.format(root, "%.4f", args);
    }

    public static Object resolveObject737(Object obj, Object obj2, Object obj3) {
        ClientPacketListener connection = ((Minecraft)obj2).getConnection();
        ServerData serverData;
        if (connection == null) {
            serverData = null;
        } else {
            serverData = connection.getServerData();
        }

        Holder jumpBoost = MobEffects.JUMP_BOOST;
        MobEffectInstance effect = ((LocalPlayer)obj3).getEffect(jumpBoost);
        String str;
        if (serverData == null) {
            str = "local";
        } else {
            str = serverData.ip;
        }

        String obj4;
        if (connection == null) {
            obj4 = "-";
        } else {
            obj4 = connection.serverBrand();
        }

        boolean funtime = AnarchyServerContext.isFuntime();
        int i = AnarchyServerContext.anarchy();
        Object obj5 = resolveObject196(((SpiderModule)obj).coord231);
        Object obj6 = resolveObject692(calcScalar92());
        Object obj7 = resolveObject284(((LocalPlayer)obj3).getMainHandItem());
        Object obj8 = resolveObject284(((LocalPlayer)obj3).getOffhandItem());
        int selectedSlot = ((LocalPlayer)obj3).getInventory().getSelectedSlot();
        Object obj9 = resolveObject692(((LivingEntityAccessor1)obj3).veylance$getJumpPower());
        String str2;
        if (effect == null) {
            str2 = "none";
        } else {
            int obj10 = effect.getAmplifier() + 1;
            str2 = ("level" + obj10);
        }

        return ("server=" + str + " brand=" + obj4 + " funtime=" + funtime + " anarchy=" + i + " mode=Landing ground=" + obj5 + " rotSpeed=90.0 gcd=" + obj6 + " mainhand=" + obj7 + " offhand=" + obj8 + " selected=" + selectedSlot + " jumpPower=" + obj9 + " jumpBoost=" + str2);
    }

    public static PredictiveAction makeReturn426(BlockHitResult blockHitResult) {
        return (_p0) -> SpiderModule.readValue825(blockHitResult, _p0);
    }

    public static Packet readValue825(BlockHitResult blockHitResult, int i) {
        return lmb_interact_0(blockHitResult, i);
    }

    public record Wall(BlockPos pos, Direction side, double travel) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText38((SpiderModule.Wall)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum221((SpiderModule.Wall)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public BlockPos pos() {
            return (BlockPos)posImpl(this);
        }

        public Direction side() {
            return (Direction)sideImpl(this);
        }

        public double travel() {
            return travelImpl(this);
        }

        private static String buildText38(SpiderModule.Wall wall) {
            return RecordSupport.toString(wall, SpiderModule.Wall.class, "pos;side;travel", "1:pos\n1:side\n1:travel");
        }

        private static int calcNum221(SpiderModule.Wall wall) {
            return RecordSupport.hashCode(wall, SpiderModule.Wall.class, "pos;side;travel", "1:pos\n1:side\n1:travel");
        }

        private static boolean evalCheck485(SpiderModule.Wall wall, Object obj) {
            return RecordSupport.equals(wall, obj, SpiderModule.Wall.class, "pos;side;travel", "1:pos\n1:side\n1:travel");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck485((SpiderModule.Wall)instance, obj);
        }

        public static Object posImpl(Object instance) {
            return ((SpiderModule.Wall)instance).pos;
        }

        public static Object sideImpl(Object instance) {
            return ((SpiderModule.Wall)instance).side;
        }

        public static double travelImpl(Object instance) {
            return ((SpiderModule.Wall)instance).travel;
        }

        public static Object resolveObject728(Object obj, Object obj2, Object obj3) {
            Object obj4 = obj;
            Object obj5 = obj2;
            Object obj6 = obj3;
            if (!((ClientLevel)obj).getBlockState((BlockPos)obj3).canBeReplaced()) {
                return null;
            }

            float yRot = ((LocalPlayer)obj2).getYRot();
            float f = (float) (Math.PI / 180.0);
            float f2 = yRot * f;
            double d = -Mth.sin(f2);
            double d2 = Mth.cos(f2);
            double d3 = ((LocalPlayer)obj2).getBbWidth() * 0.5;
            SpiderModule.Wall wall = null;
            double d4 = 0.5;

            for (Object obj7 : Plane.HORIZONTAL) {
                Direction obj8 = (Direction)obj7;
                double stepX = obj8.getStepX();
                double d5 = d * stepX;
                double stepZ = obj8.getStepZ();
                double d6 = d2 * stepZ;
                double d7 = d5 + d6;
                int i = d7 != d4 ? (!Double.isNaN(d7) && !Double.isNaN(d4) ? Double.compare(d7, d4) : 1) : 0;
                if (i >= 0) {
                    BlockPos obj9 = ((BlockPos)obj6).relative(obj8);
                    if (evalCheck132(obj4, obj9)) {
                        Axis axis = obj8.getAxis();
                        Axis x = Axis.X;
                        double d8;
                        if (axis == x) {
                            if (obj8.getStepX() > 0) {
                                double x2 = obj9.getX();
                                double x3 = ((LocalPlayer)obj5).getX();
                                d8 = x2 - x3;
                            } else {
                                double x4 = ((LocalPlayer)obj5).getX();
                                double d9 = obj9.getX() + 1;
                                d8 = x4 - d9;
                            }
                        } else if (obj8.getStepZ() > 0) {
                            double z = obj9.getZ();
                            double z2 = ((LocalPlayer)obj5).getZ();
                            d8 = z - z2;
                        } else {
                            double z3 = ((LocalPlayer)obj5).getZ();
                            double d10 = obj9.getZ() + 1;
                            d8 = z3 - d10;
                        }

                        double obj10 = d8 - d3;
                        double d11 = -0.001;
                        int i2 = obj10 != d11 ? (!Double.isNaN(obj10) && !Double.isNaN(d11) ? Double.compare(obj10, d11) : 1) : 0;
                        if (i2 >= 0) {
                            int obj11 = obj10 != 0.1 ? (!Double.isNaN(obj10) && !Double.isNaN(0.1) ? Double.compare(obj10, 0.1) : -1) : 0;
                            if (obj11 <= 0) {
                                double obj12 = SpiderMovementMath.distanceToPlane(d8, d7);
                                if (!Double.isNaN(obj12)) {
                                    Axis axis2 = obj8.getAxis();
                                    Axis x5 = Axis.X;
                                    double d14;
                                    if (axis2 == x5) {
                                        double z4 = ((LocalPlayer)obj5).getZ();
                                        double d12 = d2 * obj12;
                                        double d13 = z4 + d12;
                                        double z5 = obj9.getZ();
                                        d14 = d13 - z5;
                                    } else {
                                        double x6 = ((LocalPlayer)obj5).getX();
                                        double d15 = d * obj12;
                                        double d16 = x6 + d15;
                                        double x7 = obj9.getX();
                                        d14 = d16 - x7;
                                    }

                                    int obj13 = d14 != 0.05 ? (!Double.isNaN(d14) && !Double.isNaN(0.05) ? Double.compare(d14, 0.05) : 1) : 0;
                                    if (obj13 >= 0) {
                                        int obj14 = d14 != 0.95 ? (!Double.isNaN(d14) && !Double.isNaN(0.95) ? Double.compare(d14, 0.95) : -1) : 0;
                                        if (obj14 <= 0) {
                                            wall = new SpiderModule.Wall(obj9, obj8, obj12);
                                            d4 = d7;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            return wall;
        }

        public static boolean evalCheck132(Object obj, Object obj2) {
            if (!((ClientLevel)obj).isLoaded((BlockPos)obj2)) {
                return false;
            }

            BlockState blockState = ((ClientLevel)obj).getBlockState((BlockPos)obj2);
            if (blockState.isAir() || !blockState.isCollisionShapeFullBlock((BlockGetter)obj, (BlockPos)obj2)) {
                return false;
            }

            if (!blockState.hasBlockEntity() && blockState.getMenuProvider((Level)obj, (BlockPos)obj2) == null) {
                net.minecraft.world.level.block.Block block = blockState.getBlock();
                boolean flag = block instanceof NoteBlock;
                if (flag) {
                    return false;
                }

                boolean obj3 = block instanceof RespawnAnchorBlock;
                return !obj3;
            } else {
                return false;
            }
        }
    }
}
