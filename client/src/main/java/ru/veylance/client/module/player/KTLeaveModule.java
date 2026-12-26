package ru.veylance.client.module.player;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.InventoryTransactions;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.combat.killaura.RotationController;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class KTLeaveModule extends ClientModule {
    private static final String label391 = "FunTime";
    private final ChoiceSetting serverSetting;
    private static final String label392 = "Лук";
    private static final String label393 = "Моментальный урон";
    private final ChoiceSetting modeSetting;
    private static final int count1050 = 3;
    private static final int count1051 = 4;
    private static final int count1052 = 12;
    private static final double coord247 = 8.0;
    private static final int count1053 = 100;
    private static volatile Object state526;
    private int count1054;
    private volatile int count1055;
    private volatile long stamp384;
    private long stamp385;
    private static final long stamp386 = 1000L;
    private static final long stamp387 = 3000L;
    private boolean enabled424;
    private volatile boolean enabled425;
    private boolean enabled426;
    private int count1056;
    private int count1057;
    private volatile boolean enabled427;
    private int count1058;
    private float ratio1336;
    private KTLeaveModule.Stage stage7;
    private int count1059;
    private static final int count1060 = 40;
    private static final int count1061 = 3;
    private static final int count1062 = 2;
    private int count1063;
    private final Set tracked31;
    private static final String[] labelArray61;
    private static volatile Object state527;
    private static volatile float ratio1337;

    public KTLeaveModule() {
        super("ktleave", "KTLeave", ModuleCategory.PLAYER, "hud-box", 0.0F, false);
        List list = List.of("FunTime");
        this.serverSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("server", "Режим", list, "FunTime"));
        List list2 = List.of("Лук", "Моментальный урон");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Способ", list2, "Лук"));
        this.count1056 = -1;
        this.ratio1336 = Float.intBitsToFloat(2143289344);
        this.stage7 = KTLeaveModule.Stage.SAVE;
        this.tracked31 = new HashSet();
        ChoiceSetting modeSetting = this.modeSetting;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier63(this);
        modeSetting.setVisibility(booleanSupplier);
    }

    @Override
    public boolean isListed() {
        Object instance = this;
        return false;
        }

    public static void process262(Packet var0_arg) {
        Object obj = var0_arg;
        Object obj2 = state526;
        if (obj2 != null) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
                boolean obj3 = obj instanceof ClientboundSetEntityMotionPacket;
                if (obj3) {
                    int obj4 = ((ClientboundSetEntityMotionPacket)obj).id();
                    int id = player.getId();
                    if (obj4 == id) {
                        ((KTLeaveModule)obj2).enabled425 = true;
                    }
                } else {
                    boolean obj5 = obj instanceof ClientboundTakeItemEntityPacket;
                    if (obj5) {
                        int playerId = ((ClientboundTakeItemEntityPacket)obj).getPlayerId();
                        int id2 = player.getId();
                        if (playerId == id2) {
                            execStep627(obj2);
                        }
                    }
                }
            }
        }
        }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        ((KTLeaveModule)instance).count1055 = 0;
        ((KTLeaveModule)instance).enabled424 = false;
        ((KTLeaveModule)instance).count1057 = 0;
        state527 = null;
        KTLeaveModule.Stage unequip = KTLeaveModule.Stage.UNEQUIP;
        ((KTLeaveModule)instance).stage7 = unequip;
        ((KTLeaveModule)instance).enabled427 = false;
        ((KTLeaveModule)instance).count1058 = 0;
        float f = Float.intBitsToFloat(2143289344);
        ((KTLeaveModule)instance).ratio1336 = f;
        ((KTLeaveModule)instance).tracked31.clear();
        ((KTLeaveModule)instance).count1059 = 0;
        LocalPlayer player = Minecraft.getInstance().player;
        float f2;
        if (player == null) {
            f2 = 20.0F;
        } else {
            f2 = player.getHealth();
        }

        ratio1337 = f2;
        execStep329(instance);
        state526 = instance;
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public static boolean hasMatch20(String var0_arg) {
        Object obj = var0_arg;
        Object obj2 = obj;
        Object obj3 = state526;
        if (obj3 == null) {
            return false;
        }

        if (((String)obj).contains("Вы погибли") || ((String)obj).contains("Вас убил")) {
            ((KTLeaveModule)obj3).enabled427 = true;
        }

        if (((String)obj).contains("Вы подобрали")) {
            execStep627(obj3);
        }

        String[] obj4 = labelArray61;
        int length = Array.getLength(obj4);

        for (int i = 0; i < length; i++) {
            Object obj5 = obj4[i];
            if (((String)obj2).contains((CharSequence)obj5)) {
                return true;
            }
        }

        return false;

        }

    public static boolean check260(Identifier var0_arg) {
        Object obj = var0_arg;
        if (state526 == null) {
            return false;
        }

        String path = ((Identifier)obj).getPath();
        return path.equals("entity.splash_potion.throw")
            || path.equals("entity.splash_potion.break")
            || path.equals("entity.lingering_potion.throw")
            || path.equals("entity.player.hurt")
            || path.equals("entity.player.death");
        }

    public static boolean check258() {
        Object obj = state526;
        return obj != null;
        }

    public static boolean check261() {
        Object obj = state526;
        return obj != null;
        }

    public static float compute188() {
        return ratio1337;
        }

    public static boolean check257(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        return state526 != null && RotationController.check280((LocalPlayer)obj);
        }

    public static Vec3 resolveVec315() {
        Object obj = state526;
        Object obj2;
        if (obj == null) {
            obj2 = null;
        } else {
            obj2 = state527;
        }

        return (Vec3)(obj2);
        }

    public static boolean check259(ItemStack stack) {
        return runStep263(stack);
    }

    private static void lmb_takeFromBundle_0(LocalPlayer var0_arg, int i, int i2, Minecraft var3_arg, int i3) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        ((LocalPlayer)obj).inventoryMenu.setSelectedBundleItemIndex(i, i2);
        ClientPacketListener connection = ((LocalPlayer)obj).connection;
        ServerboundSelectBundleItemPacket serverboundSelectBundleItemPacket = new ServerboundSelectBundleItemPacket(i, i2);
        connection.send(serverboundSelectBundleItemPacket);
        ContainerInput pickup = ContainerInput.PICKUP;
        InventoryTransactions.click((Minecraft)obj2, i, 1, pickup);
        ContainerInput pickup2 = ContainerInput.PICKUP;
        InventoryTransactions.click((Minecraft)obj2, i3, 0, pickup2);
        }

    private static void lmb_throwPotion_0(Minecraft var0_arg, int i, int i2) {
        Object obj = var0_arg;
        ContainerInput swap = ContainerInput.SWAP;
        InventoryTransactions.click((Minecraft)obj, i, i2, swap);
        }

    private static void lmb_armorOff_0(List var0_arg, Minecraft var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = obj2;

        for (Object obj4 : (List)obj) {
            int obj5 = (Integer)obj4;
            ContainerInput quickMove = ContainerInput.QUICK_MOVE;
            InventoryTransactions.click((Minecraft)obj3, obj5, 0, quickMove);
        }
        }

    private static void lmb_unequip_0(int i, Minecraft var1_arg, List var2_arg) {
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        Object obj3 = obj;
        if (i >= 0) {
            ContainerInput pickup = ContainerInput.PICKUP;
            InventoryTransactions.click((Minecraft)obj, 45, 0, pickup);
            ContainerInput pickup2 = ContainerInput.PICKUP;
            InventoryTransactions.click((Minecraft)obj, i, 0, pickup2);
        }

        for (Object obj4 : (List)obj2) {
            int obj5 = (Integer)obj4;
            ContainerInput quickMove = ContainerInput.QUICK_MOVE;
            InventoryTransactions.click((Minecraft)obj3, obj5, 0, quickMove);
        }
        }

    private boolean lmb_new_0() {
        Object obj = this;
        Object serverValue = ((KTLeaveModule)obj).serverSetting.getValue();
        return "FunTime".equals(serverValue);
        }

    private static BooleanSupplier resolveBooleanSupplier63(KTLeaveModule kTLeaveModule) {
        return makeReturn378(kTLeaveModule);
    }

    private static Runnable resolveRunnable140(int i, Minecraft mc, List list) {
        return makeReturn380(i, mc, list);
    }

    private static Runnable resolveRunnable114(List list, Minecraft mc) {
        return makeReturn381(list, mc);
    }

    private static Predicate<ItemEntity> resolvePredicate2() {
        return ((Predicate)((_p0) -> ((ItemEntity)_p0).isAlive()));
    }

    private static Runnable resolveRunnable56(Minecraft mc, int i, int i2) {
        return makeReturn382(mc, i, i2);
    }

    private static Runnable resolveRunnable196(LocalPlayer player, int i, int i2, Minecraft mc, int i3) {
        return makeReturn383(player, i, i2, mc, i3);
    }

    public static void onDisableImpl(Object instance) {
        state526 = null;
        state527 = null;
        if (Minecraft.getInstance().player != null && RotationController.check280(Minecraft.getInstance().player)) {
            RotationController.update175(Minecraft.getInstance().player);
        }

        Minecraft minecraft = Minecraft.getInstance();
        minecraft.options.keyJump.setDown(false);
        minecraft.options.keyUse.setDown(false);
        if (minecraft.player != null && ((KTLeaveModule)instance).count1056 >= 0) {
            Inventory inventory = minecraft.player.getInventory();
            int i = ((KTLeaveModule)instance).count1056;
            inventory.setSelectedSlot(i);
        }

        ((KTLeaveModule)instance).count1056 = -1;
        ((KTLeaveModule)instance).count1055 = 0;
        ((KTLeaveModule)instance).enabled424 = false;
        execStep329(instance);
    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null) {
            if (evalCheck209(player)) {
                ((KTLeaveModule)instance).setEnabled(false);
            } else {
                if (!player.isDeadOrDying()) {
                    boolean obj2 = ((Minecraft)obj).gui.screen() instanceof DeathScreen;
                    if (!obj2) {
                        ((KTLeaveModule)instance).count1058 = 0;
                        KTLeaveModule.Stage stage = ((KTLeaveModule)instance).stage7;
                        KTLeaveModule.Stage save = KTLeaveModule.Stage.SAVE;
                        if (stage != save) {
                            execStep478(instance, obj, player);
                            return;
                        }

                        long obj3 = System.currentTimeMillis();
                        if (!((KTLeaveModule)instance).enabled424) {
                            int obj4 = ((KTLeaveModule)instance).count1055;
                            label65:
                            if (obj4 > 0) {
                                if (evalCheck159(player)) {
                                    long obj5 = ((KTLeaveModule)instance).stamp384;
                                    if (Long.compare(obj3 - obj5, 1000L) <= 0) {
                                        break label65;
                                    }
                                }

                                ((KTLeaveModule)instance).enabled424 = true;
                                ((KTLeaveModule)instance).stamp385 = 0L;
                                ((Minecraft)obj).options.keyJump.setDown(false);
                                ((Minecraft)obj).options.keyUse.setDown(false);
                                if (player.isUsingItem() && ((Minecraft)obj).gameMode != null) {
                                    ((Minecraft)obj).gameMode.releaseUsingItem(player);
                                }
                            }
                        }

                        if (((KTLeaveModule)instance).enabled424) {
                            long obj6 = ((KTLeaveModule)instance).stamp385;
                            if (Long.compare(obj3 - obj6, 3000L) > 0) {
                                ((KTLeaveModule)instance).stamp385 = obj3;
                                player.connection.sendCommand("hub");
                            }

                            return;
                        }

                        execStep602(instance, player);
                        ((Minecraft)obj).options.keyJump.setDown(true);
                        Object modeValue = ((KTLeaveModule)instance).modeSetting.getValue();
                        if ("Моментальный урон".equals(modeValue)) {
                            execStep220(instance, obj, player);
                        } else {
                            execStep189(instance, obj, player);
                        }

                        if (!player.isFallFlying() && !player.onGround()) {
                            int obj7 = ((KTLeaveModule)instance).count1054 + 1;
                            ((KTLeaveModule)instance).count1054 = obj7;
                            boolean flag = ((KTLeaveModule)instance).enabled426;
                            if (!flag && (((KTLeaveModule)instance).enabled425 || ((KTLeaveModule)instance).count1054 >= 3)) {
                                ((KTLeaveModule)instance).enabled426 = true;
                            }

                            if (((KTLeaveModule)instance).enabled426) {
                                ClientPacketListener connection = player.connection;
                                Action startFallFlying = Action.START_FALL_FLYING;
                                ServerboundPlayerCommandPacket serverboundPlayerCommandPacket = new ServerboundPlayerCommandPacket(player, startFallFlying);
                                connection.send(serverboundPlayerCommandPacket);
                            }

                            return;
                        }

                        execStep329(instance);
                        return;
                    }
                }

                ((KTLeaveModule)instance).enabled427 = true;
                float f = Float.intBitsToFloat(2143289344);
                ((KTLeaveModule)instance).ratio1336 = f;
                int i = ((KTLeaveModule)instance).count1058;
                int i2 = i + 1;
                ((KTLeaveModule)instance).count1058 = i2;
                if (i % 20 == 0) {
                    player.respawn();
                }
            }
        }
    }

    public static boolean runStep263(Object obj) {
        Item splashPotion = Items.SPLASH_POTION;
        if (!((ItemStack)obj).is(splashPotion)) {
            Item lingeringPotion = Items.LINGERING_POTION;
            if (!((ItemStack)obj).is(lingeringPotion)) {
                return false;
            }
        }

        DataComponentType potionContents = DataComponents.POTION_CONTENTS;
        Object obj2 = ((ItemStack)obj).get(potionContents);
        PotionContents potionContents2 = (PotionContents)obj2;
        if (potionContents2 == null) {
            return false;
        }

        boolean obj3 = false;

        for (Object obj4 : potionContents2.getAllEffects()) {
            MobEffectInstance obj5 = (MobEffectInstance)obj4;
            Holder instantDamage = MobEffects.INSTANT_DAMAGE;
            if (!obj5.is(instantDamage)) {
                return false;
            }

            obj3 = true;
        }

        return obj3;
    }

    public static void execStep189(Object obj, Object obj2, Object obj3) {
        Inventory inventory = ((LocalPlayer)obj3).getInventory();
        Item bow = Items.BOW;
        int i = calcNum100(inventory, bow);
        if (((Minecraft)obj2).gameMode != null && i >= 0 && evalCheck243(inventory)) {
            if (((KTLeaveModule)obj).count1056 < 0) {
                int selectedSlot = inventory.getSelectedSlot();
                ((KTLeaveModule)obj).count1056 = selectedSlot;
            }

            if (inventory.getSelectedSlot() != i) {
                inventory.setSelectedSlot(i);
            }

            float yRot = ((LocalPlayer)obj3).getYRot();
            float f = -90.0F;
            RotationController.setRotation((LocalPlayer)obj3, yRot, f, 2);
            if (!((LocalPlayer)obj3).isUsingItem()) {
                ((Minecraft)obj2).options.keyUse.setDown(true);
                MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                InteractionHand mainHand = InteractionHand.MAIN_HAND;
                gameMode.useItem((Player)obj3, mainHand);
            } else if (((LocalPlayer)obj3).getTicksUsingItem() >= 4) {
                ((Minecraft)obj2).options.keyUse.setDown(false);
                ((Minecraft)obj2).gameMode.releaseUsingItem((Player)obj3);
            } else {
                ((Minecraft)obj2).options.keyUse.setDown(true);
            }
        }
    }

    public static void execStep220(Object obj, Object obj2, Object obj3) {
        if (((KTLeaveModule)obj).count1057 > 0) {
            int obj4 = ((KTLeaveModule)obj).count1057 - 1;
            ((KTLeaveModule)obj).count1057 = obj4;
        } else if (((Minecraft)obj2).gameMode != null) {
            AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
            InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
            if (containerMenu == inventoryMenu) {
                Inventory inventory = ((LocalPlayer)obj3).getInventory();
                int i = -1;

                for (int i2 = 0; i2 < 9 && i < 0; i2++) {
                    if (runStep263(inventory.getItem(i2))) {
                        i = i2;
                    }
                }

                if (i < 0) {
                    int obj5 = -1;

                    for (int i3 = 9; i3 < 36 && obj5 < 0; i3++) {
                        if (runStep263(inventory.getItem(i3))) {
                            obj5 = i3;
                        }
                    }

                    if (obj5 < 0) {
                        execStep671(obj, obj2, obj3);
                        return;
                    }

                    int obj6 = calcNum41(inventory);
                    Runnable task = resolveRunnable56((Minecraft)obj2, obj5, obj6);
                    InventoryTransactions.run((Minecraft)obj2, task);
                    return;
                }

                if (Float.isNaN(((KTLeaveModule)obj).ratio1336)) {
                    double obj7 = calcScalar99(obj3, true);
                    double d = calcScalar99(obj3, false);
                    int i4 = obj7 != d ? (!Double.isNaN(obj7) && !Double.isNaN(d) ? Double.compare(obj7, d) : -1) : 0;
                    float f;
                    if (i4 > 0) {
                        f = -90.0F;
                    } else {
                        f = 90.0F;
                    }

                    ((KTLeaveModule)obj).ratio1336 = f;
                }

                float obj8 = ((KTLeaveModule)obj).ratio1336;
                float yRot = ((LocalPlayer)obj3).getYRot();
                RotationController.update173((LocalPlayer)obj3, yRot, obj8, 2);
                if (!RotationController.check282((LocalPlayer)obj3)) {
                    return;
                }

                int selectedSlot = inventory.getSelectedSlot();
                float yRot2 = ((LocalPlayer)obj3).getYRot();
                float xRot = ((LocalPlayer)obj3).getXRot();
                float yRotO = ((LocalPlayer)obj3).yRotO;
                float xRotO = ((LocalPlayer)obj3).xRotO;
                inventory.setSelectedSlot(i);
                float f2 = RotationController.yaw();
                ((LocalPlayer)obj3).setYRot(f2);
                float f3 = RotationController.pitch();
                ((LocalPlayer)obj3).setXRot(f3);
                MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                InteractionHand mainHand = InteractionHand.MAIN_HAND;
                gameMode.useItem((Player)obj3, mainHand);
                ((LocalPlayer)obj3).setYRot(yRot2);
                ((LocalPlayer)obj3).setXRot(xRot);
                ((LocalPlayer)obj3).yRotO = yRotO;
                ((LocalPlayer)obj3).xRotO = xRotO;
                inventory.setSelectedSlot(selectedSlot);
                ((KTLeaveModule)obj).count1057 = 12;
                float f4 = Float.intBitsToFloat(2143289344);
                ((KTLeaveModule)obj).ratio1336 = f4;
                return;
            }
        }
    }

    public static void execStep329(Object obj) {
        ((KTLeaveModule)obj).count1054 = 0;
        ((KTLeaveModule)obj).enabled425 = false;
        ((KTLeaveModule)obj).enabled426 = false;
    }

    public static boolean evalCheck159(Object obj) {
        AABB obj2 = ((LocalPlayer)obj).getBoundingBox().inflate(8.0);
        Level level2 = ((LocalPlayer)obj).level();
        Class<ItemEntity> clazz = ItemEntity.class;
        Predicate pred = resolvePredicate2();
        List entitiesOfClass = level2.getEntitiesOfClass(clazz, obj2, pred);
        boolean empty = entitiesOfClass.isEmpty();
        return !empty;
    }

    public static boolean evalCheck194(Object obj) {
        Object obj2 = obj;
        boolean flag = false;
        boolean flag2 = false;

        for (int i = 0; i < 36; i++) {
            ItemStack item = ((LocalPlayer)obj2).getInventory().getItem(i);
            if (check259(item)) {
                return true;
            }

            boolean obj3;
            label41: {
                if (i < 9) {
                    Item bow = Items.BOW;
                    if (item.is(bow)) {
                        obj3 = true;
                        break label41;
                    }
                }

                obj3 = false;
            }

            boolean obj4;
            label36: {
                flag |= obj3;
                Item arrow = Items.ARROW;
                if (!item.is(arrow)) {
                    Item spectralArrow = Items.SPECTRAL_ARROW;
                    if (!item.is(spectralArrow)) {
                        Item tippedArrow = Items.TIPPED_ARROW;
                        if (!item.is(tippedArrow)) {
                            obj4 = false;
                            break label36;
                        }
                    }
                }

                obj4 = true;
            }

            flag2 |= obj4;
        }

        return flag && flag2;
    }

    public static boolean evalCheck209(Object obj) {
        double obj2 = Math.abs(((LocalPlayer)obj).getX());
        int i = obj2 != 3.0 ? (!Double.isNaN(obj2) && !Double.isNaN(3.0) ? Double.compare(obj2, 3.0) : -1) : 0;
        if (i <= 0) {
            double obj3 = Math.abs(((LocalPlayer)obj).getZ());
            int i2 = obj3 != 3.0 ? (!Double.isNaN(obj3) && !Double.isNaN(3.0) ? Double.compare(obj3, 3.0) : -1) : 0;
            if (i2 <= 0) {
                double obj4 = Math.abs(((LocalPlayer)obj).getY() - 70.0);
                int i3 = obj4 != 3.0 ? (!Double.isNaN(obj4) && !Double.isNaN(3.0) ? Double.compare(obj4, 3.0) : -1) : 0;
                if (i3 <= 0) {
                    Inventory inventory = ((LocalPlayer)obj).getInventory();
                    int i4 = 0;

                    while (true) {
                        int containerSize = inventory.getContainerSize();
                        if (i4 >= containerSize) {
                            return false;
                        }

                        ItemStack item = inventory.getItem(i4);
                        Item compass = Items.COMPASS;
                        if (item.is(compass) && item.getHoverName().getString().contains("Выбор сервера")) {
                            return true;
                        }

                        i4++;
                    }
                }
            }
        }

        return false;
    }

    public static void execStep478(Object obj, Object obj2, Object obj3) {
        if (((Minecraft)obj2).gameMode != null) {
            int obj4 = ((KTLeaveModule)obj).count1059 + 1;
            ((KTLeaveModule)obj).count1059 = obj4;
            int i = ((KTLeaveModule)obj).stage7.ordinal();
            switch (i) {
                case 0:
                    execStep906(obj, obj2, obj3);
                    break;
                case 1:
                    execStep385(obj, obj2, obj3);
                    break;
                case 2:
                    execStep87(obj, obj2, obj3);
                    break;
                case 3:
                    execStep463(obj, obj2, obj3);
            }
        }
    }

    public static void execStep602(Object obj, Object obj2) {
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        if (state527 != null) {
            double obj3 = ((Vec3)state527).distanceToSqr(eyePosition);
            int i = obj3 != 64.0 ? (!Double.isNaN(obj3) && !Double.isNaN(64.0) ? Double.compare(obj3, 64.0) : -1) : 0;
            if (i <= 0) {
                return;
            }
        }

        state527 = eyePosition;
    }

    public static void execStep627(Object obj) {
        if (((KTLeaveModule)obj).enabled427) {
            int obj2 = ((KTLeaveModule)obj).count1055 + 1;
            ((KTLeaveModule)obj).count1055 = obj2;
            long l = System.currentTimeMillis();
            ((KTLeaveModule)obj).stamp384 = l;
        }
    }

    public static void execStep87(Object obj, Object obj2, Object obj3) {
        if (evalCheck185(obj3)) {
            execStep770(obj, obj2, obj3);
        } else if (((KTLeaveModule)obj).count1059 >= 40) {
            ((LocalPlayer)obj3).closeContainer();
            KTLeaveModule.Stage armor = KTLeaveModule.Stage.ARMOR;
            execStep896(obj, armor);
        }
    }

    public static int calcNum41(Object obj) {
        Object obj2 = obj;
        int selectedSlot = ((Inventory)obj).getSelectedSlot();

        for (int i = 0; i < 9; i++) {
            if (i != selectedSlot && ((Inventory)obj2).getItem(i).isEmpty()) {
                return i;
            }
        }

        byte obj3;
        if (selectedSlot == 8) {
            obj3 = 7;
        } else {
            obj3 = 8;
        }

        return obj3;
    }

    public static void execStep385(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj3;
        if (evalCheck185(obj3)) {
            execStep770(obj, obj2, obj3);
        } else {
            AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
            InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
            if (containerMenu == inventoryMenu && ((LocalPlayer)obj3).inventoryMenu.getCarried().isEmpty()) {
                if (!((KTLeaveModule)obj).tracked31.isEmpty() && ((KTLeaveModule)obj).count1059 <= 2) {
                    return;
                }

                boolean obj6 = ((Minecraft)obj2).gui.screen() instanceof InventoryScreen;
                if (!obj6) {
                    Gui gui = ((Minecraft)obj2).gui;
                    InventoryScreen inventoryScreen = new InventoryScreen((Player)obj3);
                    gui.setScreen(inventoryScreen);
                    int i = ((KTLeaveModule)obj).count1059;
                    ((KTLeaveModule)obj).count1063 = i;
                    return;
                }

                int obj7 = ((KTLeaveModule)obj).count1059;
                int i2 = ((KTLeaveModule)obj).count1063;
                if (obj7 - i2 < 2) {
                    return;
                }

                int obj8 = -1;
                long maxValue = Long.MAX_VALUE;

                for (int i3 = 0; i3 < 36; i3++) {
                    ItemStack item = ((LocalPlayer)obj5).getInventory().getItem(i3);
                    if (evalCheck304(item)) {
                        Set obj9 = ((KTLeaveModule)obj4).tracked31;
                        Integer i4 = i3;
                        if (!obj9.contains(i4)) {
                            DataComponentType container = DataComponents.CONTAINER;
                            Object obj10 = item.get(container);
                            ItemContainerContents itemContainerContents = (ItemContainerContents)obj10;
                            long l;
                            if (itemContainerContents == null) {
                                l = 0L;
                            } else {
                                l = itemContainerContents.nonEmptyItemCopyStream().count();
                            }

                            if (Long.compare(l, maxValue) < 0) {
                                maxValue = l;
                                obj8 = i3;
                            }
                        }
                    }
                }

                if (obj8 >= 0 && ((KTLeaveModule)obj4).tracked31.size() < 3) {
                    Set obj11 = ((KTLeaveModule)obj4).tracked31;
                    Integer i5 = obj8;
                    obj11.add(i5);
                    int i6 = InventoryTransactions.toMenuSlot(obj8);
                    ContainerInput pickup = ContainerInput.PICKUP;
                    InventoryTransactions.click((Minecraft)obj2, i6, 1, pickup);
                    KTLeaveModule.Stage waitOpen = KTLeaveModule.Stage.WAIT_OPEN;
                    execStep896(obj4, waitOpen);
                    return;
                }

                ((Minecraft)obj2).gui.setScreen((Screen)null);
                KTLeaveModule.Stage armor = KTLeaveModule.Stage.ARMOR;
                execStep896(obj4, armor);
                return;
            }

            if (((KTLeaveModule)obj).count1059 > 20) {
                KTLeaveModule.Stage armor2 = KTLeaveModule.Stage.ARMOR;
                execStep896(obj, armor2);
            }
        }
    }

    public static void execStep463(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj3;
        AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
        if (containerMenu != inventoryMenu) {
            ((LocalPlayer)obj3).closeContainer();
        }

        boolean obj5 = ((Minecraft)obj2).gui.screen() instanceof InventoryScreen;
        if (obj5) {
            ((Minecraft)obj2).gui.setScreen((Screen)null);
        }

        ArrayList obj6 = new ArrayList();

        for (int i = 5; i <= 8; i++) {
            if (((LocalPlayer)obj4).inventoryMenu.getSlot(i).hasItem()) {
                Integer obj7 = i;
                obj6.add(obj7);
            }
        }

        if (!obj6.isEmpty() && ((KTLeaveModule)obj).count1059 <= 20) {
            boolean obj8 = false;

            for (int i2 = 9; i2 < 45 && !obj8; i2++) {
                obj8 = !((LocalPlayer)obj4).inventoryMenu.getSlot(i2).hasItem();
            }

            if (!obj8) {
                KTLeaveModule.Stage save = KTLeaveModule.Stage.SAVE;
                execStep896(obj, save);
            } else {
                Runnable obj9 = resolveRunnable114(obj6, (Minecraft)obj2);
                InventoryTransactions.run((Minecraft)obj2, obj9);
            }
        } else {
            KTLeaveModule.Stage save2 = KTLeaveModule.Stage.SAVE;
            execStep896(obj, save2);
        }
    }

    public static int calcNum100(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        for (int i = 0; i < 9; i++) {
            if (((Inventory)obj3).getItem(i).is((Item)obj4)) {
                return i;
            }
        }

        return -1;
    }

    public static boolean evalCheck243(Object obj) {
        Object obj2 = obj;
        int i = 0;

        while (true) {
            int containerSize = ((Inventory)obj2).getContainerSize();
            if (i >= containerSize) {
                return false;
            }

            ItemStack item = ((Inventory)obj2).getItem(i);
            Item arrow = Items.ARROW;
            if (item.is(arrow)) {
                break;
            }

            Item spectralArrow = Items.SPECTRAL_ARROW;
            if (item.is(spectralArrow)) {
                break;
            }

            Item tippedArrow = Items.TIPPED_ARROW;
            if (item.is(tippedArrow)) {
                break;
            }

            i++;
        }

        return true;
    }

    public static void execStep671(Object obj, Object obj2, Object obj3) {
        if (((LocalPlayer)obj3).inventoryMenu.getCarried().isEmpty()) {
            Inventory inventory = ((LocalPlayer)obj3).getInventory();
            int i = -1;
            int selectedSlot = inventory.getSelectedSlot();

            for (int i2 = 0; i2 < 9 && i < 0; i2++) {
                if (i2 != selectedSlot && inventory.getItem(i2).isEmpty()) {
                    i = i2;
                }
            }

            for (int i3 = 9; i3 < 36 && i < 0; i3++) {
                if (inventory.getItem(i3).isEmpty()) {
                    i = i3;
                }
            }

            if (i >= 0) {
                for (int i4 = 0; i4 < 36; i4++) {
                    ItemStack item = inventory.getItem(i4);
                    DataComponentType bundleContents = DataComponents.BUNDLE_CONTENTS;
                    Object obj4 = item.get(bundleContents);
                    BundleContents bundleContents2 = (BundleContents)obj4;
                    if (bundleContents2 != null) {
                        List obj5 = bundleContents2.items();
                        int i5 = 0;

                        while (true) {
                            int obj6 = obj5.size();
                            if (i5 >= obj6) {
                                break;
                            }

                            Object obj7 = obj5.get(i5);
                            if (runStep263(((ItemStackTemplate)obj7).create())) {
                                int obj8 = InventoryTransactions.toMenuSlot(i4);
                                int i6 = InventoryTransactions.toMenuSlot(i);
                                Runnable task = resolveRunnable196((LocalPlayer)obj3, obj8, i5, (Minecraft)obj2, i6);
                                InventoryTransactions.run((Minecraft)obj2, task);
                                return;
                            }

                            i5++;
                        }
                    }
                }
            }
        }
    }

    public static double calcScalar99(Object obj, boolean flag) {
        Object obj2 = obj;
        boolean flag2 = flag;
        Vec3 deltaMovement = ((LocalPlayer)obj).getDeltaMovement();
        double x = ((LocalPlayer)obj).getX();
        double d = ((LocalPlayer)obj).getEyeY() - 0.1;
        double z = ((LocalPlayer)obj).getZ();
        Vec3 vec3 = new Vec3(x, d, z);
        double x2 = deltaMovement.x;
        double d2;
        if (flag2) {
            d2 = 0.5;
        } else {
            d2 = -0.5;
        }

        boolean obj3 = ((LocalPlayer)obj).onGround();
        double d3;
        if (obj3) {
            d3 = 0.0;
        } else {
            d3 = deltaMovement.y;
        }

        double obj4 = d2 + d3;
        double z2 = deltaMovement.z;
        Vec3 vec32 = new Vec3(x2, obj4, z2);
        Vec3 vec = ((LocalPlayer)obj).position();
        boolean flag3 = ((LocalPlayer)obj).onGround();
        AABB boundingBox = ((LocalPlayer)obj).getBoundingBox();
        boolean flag4 = false;

        for (int i = 0; i < 100; i++) {
            Vec3 obj5 = vec3.add(vec32);
            if (!flag3) {
                Vec3 obj6 = vec.add(deltaMovement);
                Level level2 = ((LocalPlayer)obj2).level();
                Block collider = Block.COLLIDER;
                Fluid none = Fluid.NONE;
                ClipContext clipContext = new ClipContext(vec, obj6, collider, none, (Entity)obj2);
                BlockHitResult blockHitResult = level2.clip(clipContext);
                Type type = blockHitResult.getType();
                Type block = Type.BLOCK;
                if (type == block) {
                    obj6 = blockHitResult.getLocation();
                    flag3 = true;
                    deltaMovement = Vec3.ZERO;
                } else {
                    double obj7 = deltaMovement.x * 0.91;
                    double d4 = (deltaMovement.y - 0.08) * 0.98;
                    double d5 = deltaMovement.z * 0.91;
                    deltaMovement = new Vec3(obj7, d4, d5);
                }

                Vec3 obj8 = obj6.subtract(vec);
                boundingBox = boundingBox.move(obj8);
                vec = obj6;
            }

            double obj9 = obj5.x - 0.125;
            double y = obj5.y;
            double d6 = obj5.z - 0.125;
            double d7 = obj5.x + 0.125;
            double d8 = obj5.y + 0.25;
            double d9 = obj5.z + 0.125;
            AABB aabb = new AABB(obj9, y, d6, d7, d8, d9);
            if (flag4 && aabb.intersects(boundingBox)) {
                return 1.0;
            }

            if (!aabb.intersects(boundingBox)) {
                flag4 = true;
            }

            Level obj10 = ((LocalPlayer)obj2).level();
            Block collider2 = Block.COLLIDER;
            Fluid none2 = Fluid.NONE;
            ClipContext clipContext2 = new ClipContext(vec3, obj5, collider2, none2, (Entity)obj2);
            BlockHitResult blockHitResult2 = obj10.clip(clipContext2);
            Type type2 = blockHitResult2.getType();
            Type block2 = Type.BLOCK;
            if (type2 == block2) {
                return calcScalar106(blockHitResult2.getLocation(), boundingBox);
            }

            vec3 = obj5;
            double d10 = vec32.x * 0.99;
            double d11 = vec32.y * 0.99 - 0.05;
            double d12 = vec32.z * 0.99;
            vec32 = new Vec3(d10, d11, d12);
        }

        return 0.0;
    }

    public static void execStep906(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj3;
        AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
        if (containerMenu != inventoryMenu) {
            KTLeaveModule.Stage open = KTLeaveModule.Stage.OPEN;
            execStep896(obj, open);
            execStep385(obj, obj2, obj3);
        } else {
            ArrayList obj5 = new ArrayList();

            for (int i = 5; i <= 8; i++) {
                if (((LocalPlayer)obj4).inventoryMenu.getSlot(i).hasItem()) {
                    Integer obj6 = i;
                    obj5.add(obj6);
                }
            }

            boolean item = ((LocalPlayer)obj4).inventoryMenu.getSlot(45).hasItem();
            int i2 = -1;

            for (int i3 = 9; i3 < 45 && i2 < 0 && item; i3++) {
                if (!((LocalPlayer)obj4).inventoryMenu.getSlot(i3).hasItem()) {
                    i2 = i3;
                }
            }

            boolean obj8;
            label64: {
                if (!obj5.isEmpty() || item) {
                    Runnable obj7 = resolveRunnable140(i2, (Minecraft)obj2, obj5);
                    if (!InventoryTransactions.run((Minecraft)obj2, obj7)) {
                        obj8 = false;
                        break label64;
                    }
                }

                obj8 = true;
            }

            if (obj8 || ((KTLeaveModule)obj).count1059 > 20) {
                KTLeaveModule.Stage open2 = KTLeaveModule.Stage.OPEN;
                execStep896(obj, open2);
                execStep385(obj, obj2, obj4);
            }
        }
    }

    public static boolean evalCheck185(Object obj) {
        AbstractContainerMenu containerMenu = ((LocalPlayer)obj).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)obj).inventoryMenu;
        return containerMenu != inventoryMenu && ((LocalPlayer)obj).containerMenu.slots.size() > 36;
    }

    public static boolean evalCheck304(Object obj) {
        Item item = ((ItemStack)obj).getItem();
        boolean flag = item instanceof BlockItem;
        return !flag ? false : ((BlockItem)item).getBlock() instanceof ShulkerBoxBlock;
    }

    public static double calcScalar106(Object obj, Object obj2) {
        double obj3 = ((Vec3)obj).x - 0.125;
        double y = ((Vec3)obj).y;
        double d = ((Vec3)obj).z - 0.125;
        double d2 = ((Vec3)obj).x + 0.125;
        double d3 = ((Vec3)obj).y + 0.25;
        double d4 = ((Vec3)obj).z + 0.125;
        AABB aabb = new AABB(obj3, y, d, d2, d3, d4);
        if (!aabb.inflate(4.0, 2.0, 4.0).intersects((AABB)obj2)) {
            return 0.0;
        }

        double obj4 = aabb.distanceToSqr((AABB)obj2);
        int i = obj4 != 16.0 ? (!Double.isNaN(obj4) && !Double.isNaN(16.0) ? Double.compare(obj4, 16.0) : 1) : 0;
        double d5;
        if (i < 0) {
            double obj5 = Math.sqrt(obj4) / 4.0;
            d5 = 1.0 - obj5;
        } else {
            d5 = 0.0;
        }

        return d5;
    }

    public static void execStep770(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
        int i = containerMenu.slots.size() - 36;
        int i2 = i;

        while (true) {
            int obj7 = containerMenu.slots.size();
            if (i2 >= obj7) {
                boolean obj8 = false;

                while (true) {
                    int obj9 = containerMenu.slots.size();
                    if (i >= obj9 || obj8) {
                        ((LocalPlayer)obj6).closeContainer();
                        KTLeaveModule.Stage stage;
                        if (obj8 && ((KTLeaveModule)obj4).tracked31.size() < 3) {
                            stage = KTLeaveModule.Stage.OPEN;
                        } else {
                            stage = KTLeaveModule.Stage.ARMOR;
                        }

                        execStep896(obj4, stage);
                        return;
                    }

                    label44: {
                        Slot slot = containerMenu.getSlot(i);
                        Container container = slot.container;
                        Inventory inventory = ((LocalPlayer)obj6).getInventory();
                        if (container == inventory && slot.hasItem()) {
                            ItemStack item = slot.getItem();
                            if (!evalCheck270(obj4, item)) {
                                obj8 = true;
                                break label44;
                            }
                        }

                        obj8 = false;
                    }

                    i++;
                }
            }

            Slot slot2 = containerMenu.getSlot(i2);
            Container container2 = slot2.container;
            Inventory inventory2 = ((LocalPlayer)obj6).getInventory();
            if (container2 == inventory2) {
                ItemStack item2 = slot2.getItem();
                if (!item2.isEmpty() && !evalCheck270(obj4, item2) && evalCheck140(containerMenu, i, item2)) {
                    MultiPlayerGameMode gameMode = ((Minecraft)obj5).gameMode;
                    int containerId = containerMenu.containerId;
                    ContainerInput quickMove = ContainerInput.QUICK_MOVE;
                    gameMode.handleContainerInput(containerId, i2, 0, quickMove, (Player)obj6);
                }
            }

            i2++;
        }
    }

    public static void execStep896(Object obj, Object obj2) {
        ((KTLeaveModule)obj).stage7 = (KTLeaveModule.Stage)obj2;
        ((KTLeaveModule)obj).count1059 = 0;
    }

    public static boolean evalCheck140(Object obj, int i, Object obj2) {
        Object obj3 = obj;
        int i2 = i;
        Object obj4 = obj2;

        for (int i3 = 0; i3 < i2; i3++) {
            Slot slot = ((AbstractContainerMenu)obj3).getSlot(i3);
            ItemStack item = slot.getItem();
            if (item.isEmpty()) {
                return slot.mayPlace((ItemStack)obj4);
            }

            if (ItemStack.isSameItemSameComponents(item, (ItemStack)obj4)) {
                int count = item.getCount();
                int maxStackSize = item.getMaxStackSize();
                if (count < maxStackSize) {
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean evalCheck270(Object obj, Object obj2) {
        if (evalCheck304(obj2)) {
            return true;
        }

        if (runStep263(obj2)) {
            return true;
        }

        DataComponentType bundleContents = DataComponents.BUNDLE_CONTENTS;
        Object obj3 = ((ItemStack)obj2).get(bundleContents);
        if (obj3 != null) {
            return true;
        }

        Object modeValue = ((KTLeaveModule)obj).modeSetting.getValue();
        if (!"Лук".equals(modeValue)) {
            return false;
        }

        Item bow = Items.BOW;
        if (((ItemStack)obj2).is(bow)) {
            return true;
        }

        Item arrow = Items.ARROW;
        if (((ItemStack)obj2).is(arrow)) {
            return true;
        }

        Item spectralArrow = Items.SPECTRAL_ARROW;
        if (((ItemStack)obj2).is(spectralArrow)) {
            return true;
        }

        Item tippedArrow = Items.TIPPED_ARROW;
        return ((ItemStack)obj2).is(tippedArrow);
    }

    public static BooleanSupplier makeReturn378(KTLeaveModule kTLeaveModule) {
        return () -> KTLeaveModule.readValue743(kTLeaveModule);
    }

    public static Runnable makeReturn380(int i, Minecraft mc, List list) {
        return () -> { KTLeaveModule.writeValue484(i, mc, list); };
    }

    public static Runnable makeReturn381(List list, Minecraft mc) {
        return () -> { KTLeaveModule.writeValue485(list, mc); };
    }

    public static Runnable makeReturn382(Minecraft mc, int i, int i2) {
        return () -> { KTLeaveModule.writeValue486(mc, i, i2); };
    }

    public static Runnable makeReturn383(LocalPlayer player, int i, int i2, Minecraft mc, int i3) {
        return () -> { KTLeaveModule.writeValue487(player, i, i2, mc, i3); };
    }

    public static boolean readValue743(KTLeaveModule kTLeaveModule) {
        return kTLeaveModule.lmb_new_0();
    }

    public static void writeValue484(int i, Minecraft mc, List list) {
        lmb_unequip_0(i, mc, list);
    }

    public static void writeValue485(List list, Minecraft mc) {
        lmb_armorOff_0(list, mc);
    }

    public static void writeValue486(Minecraft mc, int i, int i2) {
        lmb_throwPotion_0(mc, i, i2);
    }

    public static void writeValue487(LocalPlayer player, int i, int i2, Minecraft mc, int i3) {
        lmb_takeFromBundle_0(player, i, i2, mc, i3);
    }

    static {
        String[] obj = new String[]{"Помянем", "Вы погибли", "Вас убил", "Смерть на координатах", "Вы подобрали"};
        labelArray61 = obj;
    }

    public enum Stage {
        UNEQUIP,
        OPEN,
        WAIT_OPEN,
        ARMOR,
        SAVE;

        public static Object resolveObject297(Object obj) {
            Enum obj2 = Enum.valueOf(KTLeaveModule.Stage.class, (String)obj);
            return (KTLeaveModule.Stage)obj2;
        }

        public static Object resolveObject403() {
            return (KTLeaveModule.Stage[])values().clone();
        }

        public static Object resolveObject501() {
            KTLeaveModule.Stage[] obj = new KTLeaveModule.Stage[5];
            KTLeaveModule.Stage unequip = UNEQUIP;
            obj[0] = unequip;
            KTLeaveModule.Stage open = OPEN;
            obj[1] = open;
            KTLeaveModule.Stage waitOpen = WAIT_OPEN;
            obj[2] = waitOpen;
            KTLeaveModule.Stage armor = ARMOR;
            obj[3] = armor;
            KTLeaveModule.Stage save = SAVE;
            obj[4] = save;
            return obj;
        }
    }
}
