package ru.veylance.client.module.movement;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.InventoryTransactions;
import ru.veylance.client.module.ModuleCategory;

import java.lang.reflect.Array;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.mixin.LivingEntityAccessor3;

public final class BaggerModule extends ClientModule {
    private static final Object state472;
    private BaggerModule.Stage stage6 = BaggerModule.Stage.IDLE;
    private Object state473;
    private long stamp313;
    private long stamp314;
    private boolean enabled338;
    private boolean enabled339;
    private boolean enabled340;
    private int count945 = -1;
    private int count946;
    private int count947;
    private long stamp315;
    private long stamp316;
    private boolean enabled341;
    private Object state474;
    private long stamp317;
    private int count948 = -1;
    private float ratio1302;
    private float ratio1303;
    private boolean enabled342;

    public BaggerModule() {
        super("bagger", "Bagger", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
    }

    public boolean isValid9() {
        Object obj = this;
        if (!((BaggerModule)obj).isEnabled()) {
            return false;
        }

        BaggerModule.Stage obj2 = ((BaggerModule)obj).stage6;
        BaggerModule.Stage idle = BaggerModule.Stage.IDLE;
        return obj2 != idle;
        }

    public boolean isValid10() {
        Object obj = this;
        if (!((BaggerModule)obj).isEnabled()) {
            return false;
        } else {
            BaggerModule.Stage obj2 = ((BaggerModule)obj).stage6;
            BaggerModule.Stage takeoff = BaggerModule.Stage.TAKEOFF;
            if (obj2 != takeoff) {
                return false;
            } else {
                return ((BaggerModule)obj).state473 == null ? false : ((LocalPlayer)((BaggerModule)obj).state473).onGround();
            }
        }
        }

    @Override
    protected void onEnable() {
        Object instance = this;
        ((BaggerModule)instance).state473 = null;
        BaggerModule.Stage idle = BaggerModule.Stage.IDLE;
        ((BaggerModule)instance).stage6 = idle;
        ((BaggerModule)instance).stamp313 = 0L;
        ((BaggerModule)instance).stamp314 = 0L;
        ((BaggerModule)instance).enabled338 = false;
        ((BaggerModule)instance).enabled339 = false;
        ((BaggerModule)instance).count947 = 0;
        ((BaggerModule)instance).stamp315 = 0L;
        ((BaggerModule)instance).stamp316 = 0L;
        ((BaggerModule)instance).enabled341 = false;
        ((BaggerModule)instance).state474 = null;
        ((BaggerModule)instance).stamp317 = 0L;
        ((BaggerModule)instance).count948 = -1;
        ((BaggerModule)instance).enabled342 = false;
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public void process243() {
        Object obj = this;
        if (((BaggerModule)obj).isEnabled()) {
            BaggerModule.Stage obj2 = ((BaggerModule)obj).stage6;
            BaggerModule.Stage waitTeleport = BaggerModule.Stage.WAIT_TELEPORT;
            if (obj2 == waitTeleport) {
                ((BaggerModule)obj).enabled341 = true;
            }
        }

        if (((BaggerModule)obj).isEnabled()) {
            BaggerModule.Stage obj3 = ((BaggerModule)obj).stage6;
            BaggerModule.Stage waitFinish = BaggerModule.Stage.WAIT_FINISH;
            if (obj3 == waitFinish && Long.compare(((BaggerModule)obj).stamp316, 0L) == 0) {
                long obj4 = System.nanoTime() + 500000000L;
                ((BaggerModule)obj).stamp316 = obj4;
            }
        }
        }

    public boolean isValid11(Component var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (((BaggerModule)obj).isEnabled()) {
            BaggerModule.Stage obj3 = ((BaggerModule)obj).stage6;
            BaggerModule.Stage idle = BaggerModule.Stage.IDLE;
            if (obj3 != idle && obj2 != null) {
                String obj4 = ((Component)obj2).getString().strip();
                boolean flag;
                boolean flag2;
                if (!obj4.contains("Вы были успешно телепортированы, приятной игры!") && !obj4.contains("Ваши координаты:")) {
                    flag = false;
                    flag2 = false;
                } else {
                    flag = true;
                    flag2 = true;
                }

                if (flag2) {
                    BaggerModule.Stage obj5 = ((BaggerModule)obj).stage6;
                    BaggerModule.Stage waitFinish = BaggerModule.Stage.WAIT_FINISH;
                    if (obj5 == waitFinish && Long.compare(((BaggerModule)obj).stamp316, 0L) == 0) {
                        long obj6 = System.nanoTime() + 500000000L;
                        ((BaggerModule)obj).stamp316 = obj6;
                    }
                }

                return flag;
            }
        }

        return false;
        }

    public static void onDisableImpl(Object instance) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (((BaggerModule)instance).enabled340) {
            minecraft.options.keyJump.setDown(false);
        }

        ((BaggerModule)instance).enabled340 = false;
        if (((BaggerModule)instance).enabled342 && player != null) {
            Object obj = ((BaggerModule)instance).state473;
            if (player == obj) {
                float obj2 = ((BaggerModule)instance).ratio1302;
                player.setYRot(obj2);
                float f = ((BaggerModule)instance).ratio1303;
                player.setXRot(f);
            }
        }

        ((BaggerModule)instance).enabled342 = false;
        if (player != null) {
            Object obj3 = ((BaggerModule)instance).state473;
            if (player == obj3 && ((BaggerModule)instance).count945 >= 0) {
                Inventory inventory = player.getInventory();
                int i = ((BaggerModule)instance).count945;
                inventory.setSelectedSlot(i);
            }
        }

        ((BaggerModule)instance).count945 = -1;
        ((BaggerModule)instance).state473 = null;
        ((BaggerModule)instance).state474 = null;
        BaggerModule.Stage idle = BaggerModule.Stage.IDLE;
        ((BaggerModule)instance).stage6 = idle;
        ((BaggerModule)instance).enabled338 = false;
        ((BaggerModule)instance).enabled339 = false;
        ((BaggerModule)instance).count947 = 0;
        ((BaggerModule)instance).count948 = -1;
    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        long l = System.nanoTime();
        BaggerModule.Stage stage = ((BaggerModule)instance).stage6;
        BaggerModule.Stage idle = BaggerModule.Stage.IDLE;
        if (stage == idle) {
            if (player != null && ((Minecraft)obj).level != null && ((Minecraft)obj).gameMode != null && player.connection != null) {
                if (((Minecraft)obj).gui.screen() != null) {
                    return;
                }

                ServerData currentServer = ((Minecraft)obj).getCurrentServer();
                String str;
                if (currentServer != null && currentServer.ip != null) {
                    String ip = currentServer.ip;
                    Locale root = Locale.ROOT;
                    str = ip.toLowerCase(root);
                } else {
                    str = "";
                }

                if (!str.contains("reallyworld")) {
                    execStep333("Bagger работает только на ReallyWorld.");
                    ((BaggerModule)instance).setEnabled(false);
                    return;
                }

                label138: {
                    EquipmentSlot chest = EquipmentSlot.CHEST;
                    ItemStack itemBySlot = player.getItemBySlot(chest);
                    Item elytra = Items.ELYTRA;
                    if (!itemBySlot.is(elytra)) {
                        Item elytra2 = Items.ELYTRA;
                        if (calcNum102(player, elytra2) < 0) {
                            break label138;
                        }
                    }

                    if (calcNum37(player) != 0) {
                        ((BaggerModule)instance).state473 = player;
                        Vec3 vec = player.position();
                        ((BaggerModule)instance).state474 = vec;
                        ((BaggerModule)instance).stamp313 = l;
                        ((BaggerModule)instance).stamp314 = l;
                        BaggerModule.Stage waitTeleport = BaggerModule.Stage.WAIT_TELEPORT;
                        ((BaggerModule)instance).stage6 = waitTeleport;
                        ((BaggerModule)instance).enabled341 = false;
                        player.connection.sendCommand("rtpdefault");
                        return;
                    }
                }

                execStep333("AutoBag: нужны элитры и фейерверк.");
                ((BaggerModule)instance).setEnabled(false);
                return;
            }
        } else {
            if (player != null) {
                Object obj2 = ((BaggerModule)instance).state473;
                if (player == obj2 && ((Minecraft)obj).level != null && ((Minecraft)obj).gameMode != null && player.connection != null && player.isAlive()) {
                    BaggerModule.Stage obj3 = ((BaggerModule)instance).stage6;
                    BaggerModule.Stage waitSpawn = BaggerModule.Stage.WAIT_SPAWN;
                    if (obj3 != waitSpawn) {
                        BaggerModule.Stage obj4 = ((BaggerModule)instance).stage6;
                        BaggerModule.Stage waitFinish = BaggerModule.Stage.WAIT_FINISH;
                        if (obj4 != waitFinish) {
                            long obj5 = ((BaggerModule)instance).stamp313;
                            if (Long.compare(l - obj5, 15000000000L) >= 0) {
                                Object obj6 = state472;
                                Object[] args = new Object[6];
                                BaggerModule.Stage stage2 = ((BaggerModule)instance).stage6;
                                args[0] = stage2;
                                Integer i = ((BaggerModule)instance).count947;
                                args[1] = i;
                                Integer i2 = ((BaggerModule)instance).count946;
                                args[2] = i2;
                                Integer i3 = calcNum37(player);
                                args[3] = i3;
                                Boolean flag = player.onGround();
                                args[4] = flag;
                                Boolean fallFlying = player.isFallFlying();
                                args[5] = fallFlying;
                                ((Logger)obj6)
                                    .warn("AutoBag timed out: stage={}, rocketAttempts={}, rocketsBefore={}, rocketsNow={}, onGround={}, fallFlying={}", args);
                                ((BaggerModule)instance).setEnabled(false);
                                return;
                            }
                        }
                    }

                    int obj7 = ((BaggerModule)instance).stage6.ordinal();
                    switch (obj7) {
                        case 1:
                            if (!((BaggerModule)instance).enabled341) {
                                if (((BaggerModule)instance).state474 == null) {
                                    break;
                                }

                                Vec3 obj8 = player.position();
                                Object obj9 = ((BaggerModule)instance).state474;
                                double d = obj8.distanceToSqr((Vec3)obj9);
                                int i4 = d != 4.0 ? (!Double.isNaN(d) && !Double.isNaN(4.0) ? Double.compare(d, 4.0) : -1) : 0;
                                if (i4 <= 0) {
                                    break;
                                }
                            }

                            long obj10 = ((BaggerModule)instance).stamp314;
                            if (Long.compare(l - obj10, 2000000000L) >= 0) {
                                BaggerModule.Stage waitEquip = BaggerModule.Stage.WAIT_EQUIP;
                                ((BaggerModule)instance).stage6 = waitEquip;
                                ((BaggerModule)instance).stamp314 = l;
                            }
                            break;
                        case 2:
                            EquipmentSlot chest2 = EquipmentSlot.CHEST;
                            ItemStack itemBySlot2 = player.getItemBySlot(chest2);
                            Item elytra3 = Items.ELYTRA;
                            if (itemBySlot2.is(elytra3)) {
                                EquipmentSlot chest3 = EquipmentSlot.CHEST;
                                ItemStack itemBySlot3 = player.getItemBySlot(chest3);
                                if (player.isInWater()) {
                                    return;
                                }

                                if (player.isInLava()) {
                                    return;
                                }

                                if (itemBySlot3.getMaxDamage() <= 0) {
                                    return;
                                }

                                int damageValue = itemBySlot3.getDamageValue();
                                int i5 = itemBySlot3.getMaxDamage() - 1;
                                if (damageValue >= i5) {
                                    return;
                                }

                                long obj11 = ((BaggerModule)instance).stamp317;
                                if (Long.compare(l - obj11, 250000000L) < 0) {
                                    return;
                                }

                                ((BaggerModule)instance).stamp317 = l;
                                float yRot = player.getYRot();
                                float xRot = player.getXRot();
                                if (!evalCheck29(obj, player)) {
                                    return;
                                }

                                ((BaggerModule)instance).ratio1302 = yRot;
                                ((BaggerModule)instance).ratio1303 = xRot;
                                ((BaggerModule)instance).enabled342 = true;
                                BaggerModule.Stage takeoff = BaggerModule.Stage.TAKEOFF;
                                ((BaggerModule)instance).stage6 = takeoff;
                                ((BaggerModule)instance).stamp314 = l;
                                break;
                            } else {
                                if (((BaggerModule)instance).enabled338) {
                                    break;
                                }

                                AbstractContainerMenu containerMenu = player.containerMenu;
                                InventoryMenu inventoryMenu = player.inventoryMenu;
                                if (containerMenu != inventoryMenu) {
                                    break;
                                }

                                Item elytra4 = Items.ELYTRA;
                                int i6 = calcNum102(player, elytra4);
                                if (i6 >= 0 && InventoryTransactions.evalCheck145(obj, player, i6)) {
                                    ((BaggerModule)instance).enabled338 = true;
                                    break;
                                }

                                ((BaggerModule)instance).setEnabled(false);
                                return;
                            }
                        case 3:
                            float obj12 = -55.0F;
                            player.setXRot(obj12);
                            if (player.onGround()) {
                                ((LivingEntityAccessor3)player).veylance$setNoJumpDelay(0);
                                player.jumpFromGround();
                                ((Minecraft)obj).options.keyJump.setDown(true);
                                ((BaggerModule)instance).enabled340 = true;
                            } else {
                                if (((BaggerModule)instance).enabled340) {
                                    ((Minecraft)obj).options.keyJump.setDown(false);
                                }

                                ((BaggerModule)instance).enabled340 = false;
                                if (!player.isFallFlying()) {
                                    ((BaggerModule)instance).count948 = -1;
                                    ClientPacketListener connection = player.connection;
                                    Action startFallFlying = Action.START_FALL_FLYING;
                                    ServerboundPlayerCommandPacket serverboundPlayerCommandPacket = new ServerboundPlayerCommandPacket(player, startFallFlying);
                                    connection.send(serverboundPlayerCommandPacket);
                                    player.startFallFlying();
                                }

                                if (player.isFallFlying() && ((BaggerModule)instance).count947 < 3) {
                                    if (Long.compare(((BaggerModule)instance).stamp315, 0L) != 0) {
                                        long obj13 = ((BaggerModule)instance).stamp315;
                                        if (Long.compare(l - obj13, 500000000L) < 0) {
                                            break;
                                        }
                                    }

                                    if (((BaggerModule)instance).count948 < 0) {
                                        ((BaggerModule)instance).count948 = 2;
                                    }

                                    int obj14 = ((BaggerModule)instance).count948;
                                    int i7 = obj14 - 1;
                                    ((BaggerModule)instance).count948 = i7;
                                    if (obj14 > 0) {
                                        return;
                                    }

                                    int obj15 = calcNum37(player);
                                    ((BaggerModule)instance).count946 = obj15;
                                    int i8 = ((BaggerModule)instance).count947 + 1;
                                    ((BaggerModule)instance).count947 = i8;
                                    ((BaggerModule)instance).stamp315 = l;
                                    if (evalCheck45(instance, obj, player)) {
                                        BaggerModule.Stage waitConsume = BaggerModule.Stage.WAIT_CONSUME;
                                        ((BaggerModule)instance).stage6 = waitConsume;
                                    }
                                }
                            }
                            break;
                        case 4:
                            int obj16 = calcNum37(player);
                            int i9 = ((BaggerModule)instance).count946;
                            if (obj16 < i9) {
                                ((BaggerModule)instance).enabled339 = true;
                                BaggerModule.Stage waitSpawn2 = BaggerModule.Stage.WAIT_SPAWN;
                                ((BaggerModule)instance).stage6 = waitSpawn2;
                                ((BaggerModule)instance).stamp314 = l;
                            } else {
                                long obj17 = ((BaggerModule)instance).stamp315;
                                if (Long.compare(l - obj17, 500000000L) >= 0 && ((BaggerModule)instance).count947 < 3) {
                                    BaggerModule.Stage takeoff2 = BaggerModule.Stage.TAKEOFF;
                                    ((BaggerModule)instance).stage6 = takeoff2;
                                }
                            }
                            break;
                        case 5:
                            long obj18 = ((BaggerModule)instance).stamp314;
                            if (Long.compare(l - obj18, 1000000000L) >= 0) {
                                player.connection.sendCommand("spawn");
                                BaggerModule.Stage waitFinish2 = BaggerModule.Stage.WAIT_FINISH;
                                ((BaggerModule)instance).stage6 = waitFinish2;
                                ((BaggerModule)instance).stamp314 = l;
                            }
                            break;
                        case 6:
                            label154: {
                                if (Long.compare(((BaggerModule)instance).stamp316, 0L) != 0) {
                                    long obj19 = ((BaggerModule)instance).stamp316;
                                    if (Long.compare(l, obj19) >= 0) {
                                        break label154;
                                    }
                                }

                                long obj20 = ((BaggerModule)instance).stamp314;
                                if (Long.compare(l - obj20, 3000000000L) < 0) {
                                    return;
                                }
                            }

                            ((BaggerModule)instance).setEnabled(false);
                    }

                    return;
                }
            }

            ((BaggerModule)instance).setEnabled(false);
        }
    }

    public static boolean evalCheck29(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        Vec3 center = ((LocalPlayer)obj2).getBoundingBox().getCenter();
        float[] floats = new float[8];
        floats[0] = 0.0F;
        floats[1] = 45.0F;
        float f = -45.0F;
        floats[2] = f;
        floats[3] = 90.0F;
        float f2 = -90.0F;
        floats[4] = f2;
        floats[5] = 135.0F;
        float f3 = -135.0F;
        floats[6] = f3;
        floats[7] = 180.0F;
        int length = Array.getLength(floats);

        for (int i = 0; i < length; i++) {
            float obj5 = floats[i];
            float f4 = Mth.wrapDegrees(((LocalPlayer)obj4).getYRot() + obj5);
            Vec3 vec = Vec3.directionFromRotation(-55.0F, f4).scale(12.0);
            float f5 = f4 + 90.0F;
            Vec3 vec2 = Vec3.directionFromRotation(0.0F, f5).scale(0.35);
            boolean flag = true;
            Vec3[] vecArr = new Vec3[]{eyePosition, center, null, null};
            Vec3 vec3 = center.add(vec2);
            vecArr[2] = vec3;
            Vec3 vec4 = center.subtract(vec2);
            vecArr[3] = vec4;
            int length2 = Array.getLength(vecArr);

            for (int i2 = 0; i2 < length2; i2++) {
                Object obj6 = vecArr[i2];
                ClientLevel level = ((Minecraft)obj3).level;
                Vec3 vec5 = ((Vec3)obj6).add(vec);
                Block collider = Block.COLLIDER;
                Fluid none = Fluid.NONE;
                ClipContext clipContext = new ClipContext((Vec3)obj6, vec5, collider, none, (Entity)obj4);
                Type type = level.clip(clipContext).getType();
                Type miss = Type.MISS;
                if (type != miss) {
                    flag = false;
                    break;
                }
            }

            if (flag) {
                ((LocalPlayer)obj4).setYRot(f4);
                return true;
            }
        }

        return false;

    }

    public static boolean evalCheck45(Object obj, Object obj2, Object obj3) {
        ItemStack mainHandItem = ((LocalPlayer)obj3).getMainHandItem();
        Item fireworkRocket = Items.FIREWORK_ROCKET;
        if (mainHandItem.is(fireworkRocket)) {
            MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
            InteractionHand mainHand = InteractionHand.MAIN_HAND;
            gameMode.useItem((Player)obj3, mainHand);
            return true;
        } else {
            ItemStack offhandItem = ((LocalPlayer)obj3).getOffhandItem();
            Item fireworkRocket2 = Items.FIREWORK_ROCKET;
            if (offhandItem.is(fireworkRocket2)) {
                MultiPlayerGameMode gameMode2 = ((Minecraft)obj2).gameMode;
                InteractionHand offHand = InteractionHand.OFF_HAND;
                gameMode2.useItem((Player)obj3, offHand);
                return true;
            } else {
                Item fireworkRocket3 = Items.FIREWORK_ROCKET;
                int i = calcNum102(obj3, fireworkRocket3);
                if (i < 0) {
                    return false;
                } else if (i < 9) {
                    int selectedSlot = ((LocalPlayer)obj3).getInventory().getSelectedSlot();
                    ((BaggerModule)obj).count945 = selectedSlot;
                    ((LocalPlayer)obj3).getInventory().setSelectedSlot(i);
                    ClientPacketListener connection = ((LocalPlayer)obj3).connection;
                    ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket = new ServerboundSetCarriedItemPacket(i);
                    connection.send(serverboundSetCarriedItemPacket);
                    MultiPlayerGameMode gameMode3 = ((Minecraft)obj2).gameMode;
                    InteractionHand mainHand2 = InteractionHand.MAIN_HAND;
                    gameMode3.useItem((Player)obj3, mainHand2);
                    Inventory inventory = ((LocalPlayer)obj3).getInventory();
                    int i2 = ((BaggerModule)obj).count945;
                    inventory.setSelectedSlot(i2);
                    ClientPacketListener connection2 = ((LocalPlayer)obj3).connection;
                    int i3 = ((BaggerModule)obj).count945;
                    ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket2 = new ServerboundSetCarriedItemPacket(i3);
                    connection2.send(serverboundSetCarriedItemPacket2);
                    ((BaggerModule)obj).count945 = -1;
                    return true;
                } else {
                    int selectedSlot2 = ((LocalPlayer)obj3).getInventory().getSelectedSlot();
                    int i4 = InventoryTransactions.toMenuSlot(i);
                    ContainerInput swap = ContainerInput.SWAP;
                    InventoryTransactions.click((Minecraft)obj2, i4, selectedSlot2, swap);
                    MultiPlayerGameMode gameMode4 = ((Minecraft)obj2).gameMode;
                    InteractionHand mainHand3 = InteractionHand.MAIN_HAND;
                    gameMode4.useItem((Player)obj3, mainHand3);
                    int i5 = InventoryTransactions.toMenuSlot(i);
                    ContainerInput swap2 = ContainerInput.SWAP;
                    InventoryTransactions.click((Minecraft)obj2, i5, selectedSlot2, swap2);
                    return true;
                }
            }
        }
    }

    public static int calcNum37(Object obj) {
        Object obj2 = obj;
        ItemStack offhandItem = ((LocalPlayer)obj).getOffhandItem();
        Item fireworkRocket = Items.FIREWORK_ROCKET;
        boolean flag = offhandItem.is(fireworkRocket);
        int i;
        if (flag) {
            i = ((LocalPlayer)obj).getOffhandItem().getCount();
        } else {
            i = 0;
        }

        for (int i2 = 0; i2 < 36; i2++) {
            ItemStack item = ((LocalPlayer)obj2).getInventory().getItem(i2);
            Item fireworkRocket2 = Items.FIREWORK_ROCKET;
            if (item.is(fireworkRocket2)) {
                int count = item.getCount();
                i += count;
            }
        }

        return i;
    }

    public static void execStep333(Object obj) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            MutableComponent obj2 = Component.literal((String)obj);
            player.sendOverlayMessage(obj2);
        }
    }

    public static int calcNum102(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        for (int i = 0; i < 36; i++) {
            if (((LocalPlayer)obj3).getInventory().getItem(i).is((Item)obj4)) {
                return i;
            }
        }

        return -1;
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/bagger");
        state472 = logger;
    }

    public enum Stage {
        IDLE,
        WAIT_TELEPORT,
        WAIT_EQUIP,
        TAKEOFF,
        WAIT_CONSUME,
        WAIT_SPAWN,
        WAIT_FINISH;

        public static Object resolveObject330(Object obj) {
            Enum obj2 = Enum.valueOf(BaggerModule.Stage.class, (String)obj);
            return (BaggerModule.Stage)obj2;
        }

        public static Object resolveObject239() {
            return (BaggerModule.Stage[])values().clone();
        }

        public static Object resolveObject636() {
            BaggerModule.Stage[] obj = new BaggerModule.Stage[7];
            BaggerModule.Stage idle = IDLE;
            obj[0] = idle;
            BaggerModule.Stage waitTeleport = WAIT_TELEPORT;
            obj[1] = waitTeleport;
            BaggerModule.Stage waitEquip = WAIT_EQUIP;
            obj[2] = waitEquip;
            BaggerModule.Stage takeoff = TAKEOFF;
            obj[3] = takeoff;
            BaggerModule.Stage waitConsume = WAIT_CONSUME;
            obj[4] = waitConsume;
            BaggerModule.Stage waitSpawn = WAIT_SPAWN;
            obj[5] = waitSpawn;
            BaggerModule.Stage waitFinish = WAIT_FINISH;
            obj[6] = waitFinish;
            return obj;
        }
    }
}
