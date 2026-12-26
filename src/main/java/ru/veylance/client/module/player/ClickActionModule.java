package ru.veylance.client.module.player;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.util.ClickActionController;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.util.InventoryTransactions;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.hud.NotificationsHudWidget;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import ru.veylance.mixin.MultiPlayerGameModeAccessor1;

public final class ClickActionModule extends ClientModule {
    private final BooleanSetting windChargeSetting;
    private final BooleanSetting enderPearlSetting;
    private final BooleanSetting chorusFruitSetting;
    private final BooleanSetting experienceSetting;
    private final KeyBindSetting windChargeBindSetting;
    private final ChoiceSetting windModeSetting;
    private final ChoiceSetting windRotationSetting;
    private final BooleanSetting windJumpSetting;
    private final KeyBindSetting enderPearlBindSetting;
    private final KeyBindSetting chorusBindSetting;
    private final KeyBindSetting experienceBindSetting;
    private final KeyBindSetting addFriendBindSetting;
    private final ClickActionController clickActionController1;
    private final Set tracked29;
    private ClickActionModule.ChorusPhase chorusPhase1;
    private Object state510;
    private int count1021;
    private int count1022;
    private int count1023;
    private int count1024;
    private int count1025;

    public ClickActionModule() {
        super("clickaction", "ClickAction", ModuleCategory.PLAYER, "hud-user", 304.0F, false);
        this.windChargeSetting = new BooleanSetting("wind", "Wind charge", true);
        this.enderPearlSetting = new BooleanSetting("pearl", "Ender pearl", true);
        this.chorusFruitSetting = new BooleanSetting("chorus", "Chorus fruit", true);
        this.experienceSetting = new BooleanSetting("experience", "Experience", true);
        this.windChargeBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("windBind", "Wind charge bind"));
        List list = List.of("Auto", "Camera");
        this.windModeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("windMode", "Wind mode", list, "Auto"));
        List list2 = List.of("WindHop", "Neuro", "Silent");
        this.windRotationSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("windRotation", "Wind rotation", list2, "WindHop"));
        this.windJumpSetting = (BooleanSetting)this.addSetting(new BooleanSetting("windJump", "Wind charge jump", true));
        this.enderPearlBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("pearlBind", "Ender pearl bind"));
        this.chorusBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("chorusBind", "Chorus bind"));
        this.experienceBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("experienceBind", "Experience bind"));
        this.addFriendBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("friendBind", "Add friend bind"));
        this.clickActionController1 = new ClickActionController(this);
        this.tracked29 = new HashSet();
        this.chorusPhase1 = ClickActionModule.ChorusPhase.IDLE;
        this.count1021 = -1;
        this.count1022 = -1;
        this.count1023 = -1;
        this.count1025 = -100;
        ChoiceSetting windRotationSetting = this.windRotationSetting;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier80(this);
        windRotationSetting.setVisibility(booleanSupplier);
    }

    public BooleanSetting resolveBooleanSetting25() {
        Object obj = this;
        return (BooleanSetting)(((ClickActionModule)obj).windChargeSetting);
        }

    public BooleanSetting resolveBooleanSetting24() {
        Object obj = this;
        return (BooleanSetting)(((ClickActionModule)obj).enderPearlSetting);
        }

    public KeyBindSetting resolveKeyBindSetting5() {
        Object obj = this;
        return (KeyBindSetting)(((ClickActionModule)obj).windChargeBindSetting);
        }

    public ChoiceSetting resolveChoiceSetting8() {
        Object obj = this;
        return (ChoiceSetting)(((ClickActionModule)obj).windModeSetting);
        }

    public ChoiceSetting resolveChoiceSetting9() {
        Object obj = this;
        return (ChoiceSetting)(((ClickActionModule)obj).windRotationSetting);
        }

    public boolean windJump() { return windJumpSetting.getValue(); }

    public boolean neuroWindRotation() {
        return neuroWindRotationImpl(this);
    }

    public KeyBindSetting resolveKeyBindSetting4() {
        Object obj = this;
        return (KeyBindSetting)(((ClickActionModule)obj).enderPearlBindSetting);
        }

    public boolean check236() {
        return runStep208(this);
    }

    public boolean check237() {
        return runStep358(this);
    }

    public boolean check235() {
        return runStep309(this);
    }

    public static boolean check234() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        ClickActionModule clickActionModule;
        if (instance == null) {
            clickActionModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<ClickActionModule> clazz = ClickActionModule.class;
            clickActionModule = (ClickActionModule)instance2.getByClass(clazz);
        }

        return clickActionModule != null && runStep309(clickActionModule);
        }

    public long computeKey17() {
        Object obj = this;
        return ClickActionController.runStep336(((ClickActionModule)obj).clickActionController1);
        }

    public ClickActionController.Phase resolvePhase() {
        Object obj = this;
        return (ClickActionController.Phase)(ClickActionController.resolveObject61(((ClickActionModule)obj).clickActionController1));
        }

    public int computeIndex132() {
        Object obj = this;
        return ClickActionController.runStep300(((ClickActionModule)obj).clickActionController1);
        }

    public int computeIndex133() {
        Object obj = this;
        return ClickActionController.runStep296(((ClickActionModule)obj).clickActionController1);
        }

    public void update151(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        ClickActionController.execStep390(((ClickActionModule)obj).clickActionController1, obj2, obj3);
        }

    public void update148(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        ClickActionController.execStep305(((ClickActionModule)obj).clickActionController1, obj2, obj3);
        }

    public void update150(Minecraft var1_arg, ClientPacketListener var2_arg, Packet var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        ClickActionController.execStep861(((ClickActionModule)obj).clickActionController1, obj2, obj3, obj4);
        }

    public void update152(Minecraft mc) {
        execStep720(this, mc);
    }

    public boolean check243(Minecraft mc) {
        return runStep192(this, mc);
    }

    public boolean check242(Minecraft mc) {
        return runStep377(this, mc);
    }

    public boolean check238(Minecraft var1_arg, Item var2_arg, BooleanSupplier var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        ClickActionController clickActionController = ((ClickActionModule)obj).clickActionController1;
        ClickActionController.Action item = ClickActionController.Action.ITEM;
        return ClickActionController.runStep78(clickActionController, obj2, item, obj3, obj4);
        }

    public boolean check239(Minecraft mc, Item item, BooleanSupplier booleanSupplier, int i, int i2, int i3) {
        return runStep271(this, mc, item, booleanSupplier, i, i2, i3);
    }

    public boolean check240(Minecraft mc, Item item, Predicate pred, BooleanSupplier booleanSupplier, int i, int i2, int i3) {
        return runStep80(this, mc, item, pred, booleanSupplier, i, i2, i3);
    }

    public boolean check241(Minecraft mc, Item item, Predicate pred, BooleanSupplier booleanSupplier, int i, int i2, int i3, boolean flag) {
        return runStep2(this, mc, item, pred, booleanSupplier, i, i2, i3, flag);
    }

    public boolean requestExtractedItem(Minecraft mc, Item item, int i, Predicate pred, BooleanSupplier booleanSupplier, int i2, int i3, int i4) {
        return runStep210(this, mc, item, i, pred, booleanSupplier, i2, i3, i4);
    }

    public void useSilently() {
        Object instance = this;
        ClickActionController.setSilentImpl(((ClickActionModule)instance).clickActionController1, true);
        }

    public void holdInHand(int i, int i2) {
        holdInHandImpl(this, i, i2);
    }

    public boolean requestExtractedItem(Minecraft var1_arg, Item var2_arg, int i, Predicate var4_arg, BooleanSupplier var5_arg, int i2, int i3, int i4, boolean flag) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var4_arg;
        Object obj5 = var5_arg;
        if (!runStep210(obj, obj2, obj3, i, obj4, obj5, i2, i3, i4)) {
            return false;
        }

        ClickActionController.setThrowDownImpl(((ClickActionModule)obj).clickActionController1, flag);
        return true;
        }

    public boolean requestExperience(Minecraft mc) {
        return requestExperienceImpl(this, mc);
    }

    public boolean requestChorus(Minecraft mc) {
        return requestChorusImpl(this, mc);
    }

    public boolean check244(Minecraft mc) {
        return runStep187(this, mc);
    }

    public void update149(Minecraft var1_arg, int i, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (i2 == 0) {
            Set obj3 = ((ClickActionModule)obj).tracked29;
            Integer i3 = i;
            obj3.remove(i3);
        } else if (i2 == 1 && KeybindNames.isValidBind(i)) {
            Set obj4 = ((ClickActionModule)obj).tracked29;
            Integer i4 = i;
            if (obj4.add(i4) && ((ClickActionModule)obj).isEnabled() && ClickActionController.check245((Minecraft)obj2)) {
                int keyCode = ((ClickActionModule)obj).windChargeBindSetting.getKeyCode();
                if (i == keyCode) {
                    runStep192(obj, obj2);
                }

                int keyCode2 = ((ClickActionModule)obj).enderPearlBindSetting.getKeyCode();
                if (i == keyCode2) {
                    runStep377(obj, obj2);
                }

                int keyCode3 = ((ClickActionModule)obj).chorusBindSetting.getKeyCode();
                if (i == keyCode3) {
                    requestChorusImpl(obj, obj2);
                }

                int keyCode4 = ((ClickActionModule)obj).experienceBindSetting.getKeyCode();
                if (i == keyCode4) {
                    requestExperienceImpl(obj, obj2);
                }

                int keyCode5 = ((ClickActionModule)obj).addFriendBindSetting.getKeyCode();
                if (i == keyCode5) {
                    runStep187(obj, obj2);
                }

                return;
            }
        }
        }

    public boolean actionEnabled(ClickActionController.Action action) {
        return actionEnabledImpl(this, action);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        ((ClickActionModule)instance).tracked29.clear();
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    private static void lmb_finishChorus_0(Minecraft var0_arg, int i, int i2) {
        Object obj = var0_arg;
        int i3 = InventoryTransactions.toMenuSlot(i);
        ContainerInput swap = ContainerInput.SWAP;
        InventoryTransactions.click((Minecraft)obj, i3, i2, swap);
        }

    private static void lmb_requestChorus_0(Minecraft var0_arg, int i, int i2) {
        Object obj = var0_arg;
        int i3 = InventoryTransactions.toMenuSlot(i);
        ContainerInput swap = ContainerInput.SWAP;
        InventoryTransactions.click((Minecraft)obj, i3, i2, swap);
        }

    private boolean lmb_requestExperience_1() {
        Object obj = this;
        if (!((ClickActionModule)obj).isEnabled()) {
            return false;
        }

        Object experienceValue = ((ClickActionModule)obj).experienceSetting.getValue();
        return (Boolean)experienceValue;
        }

    private static boolean lmb_requestExperience_0(ItemStack var0_arg) {
        Object obj = var0_arg;
        return true;
        }

    private boolean lmb_request_0(ClickActionController.Action var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        return actionEnabledImpl(obj, obj2);
        }

    private boolean lmb_new_0() {
        Object obj = this;
        Object windModeValue = ((ClickActionModule)obj).windModeSetting.getValue();
        return "Auto".equals(windModeValue);
        }

    private static BooleanSupplier resolveBooleanSupplier80(ClickActionModule clickActionModule) {
        return makeReturn367(clickActionModule);
    }

    private static BooleanSupplier resolveBooleanSupplier43(ClickActionModule clickActionModule, ClickActionController.Action action) {
        return makeReturn368(clickActionModule, action);
    }

    private static Predicate<ItemStack> resolvePredicate29() {
        return ((Predicate)((_p0) -> ClickActionModule.readValue714((ItemStack)_p0)));
    }

    private static BooleanSupplier resolveBooleanSupplier18(ClickActionModule clickActionModule) {
        return makeReturn369(clickActionModule);
    }

    private static Runnable resolveRunnable188(Minecraft mc, int i, int i2) {
        return makeReturn370(mc, i, i2);
    }

    private static Runnable resolveRunnable21(Minecraft mc, int i, int i2) {
        return makeReturn371(mc, i, i2);
    }

    public static boolean actionEnabledImpl(Object instance, Object obj) {
        if (!((ClickActionModule)instance).isEnabled()) {
            return false;
        }

        ClickActionController.Action pearl = ClickActionController.Action.PEARL;
        Boolean flag;
        if (obj == pearl) {
            Object enderPearlValue = ((ClickActionModule)instance).enderPearlSetting.getValue();
            flag = (Boolean)enderPearlValue;
        } else {
            Object windChargeValue = ((ClickActionModule)instance).windChargeSetting.getValue();
            flag = (Boolean)windChargeValue;
        }

        return flag;
    }

    public static void holdInHandImpl(Object instance, int i, int i2) {
        ClickActionController.holdInHandImpl(((ClickActionModule)instance).clickActionController1, i, i2);
    }

    public static boolean neuroWindRotationImpl(Object instance) {
        Object windRotationValue = ((ClickActionModule)instance).windRotationSetting.getValue();
        return "Neuro".equals(windRotationValue);
    }

    public static void onDisableImpl(Object instance) {
        ((ClickActionModule)instance).tracked29.clear();
        ClickActionController clickActionController = ((ClickActionModule)instance).clickActionController1;
        Minecraft minecraft = Minecraft.getInstance();
        ClickActionController.cancelImpl(clickActionController, minecraft);
        Minecraft minecraft2 = Minecraft.getInstance();
        ClickActionModule.ChorusPhase chorusPhase = ((ClickActionModule)instance).chorusPhase1;
        ClickActionModule.ChorusPhase idle = ClickActionModule.ChorusPhase.IDLE;
        boolean flag = chorusPhase != idle;
        execStep668(instance, minecraft2, flag);
    }

    public static boolean runStep210(Object obj, Object obj2, Object obj3, int i, Object obj4, Object obj5, int i2, int i3, int i4) {
        return ClickActionController.requestExtractedItemImpl(((ClickActionModule)obj).clickActionController1, obj2, obj3, i, obj4, obj5, i2, i3, i4);
    }

    public static void tickImpl(Object instance, Object obj) {
        if (!((Minecraft)obj).getWindow().isFocused() || ((Minecraft)obj).player == null || ((Minecraft)obj).level == null) {
            ((ClickActionModule)instance).tracked29.clear();
        }

        ClickActionController.execStep434(((ClickActionModule)instance).clickActionController1, obj);
        execStep321(instance, obj);
        LocalPlayer player = ((Minecraft)obj).player;
        int keyCode = ((ClickActionModule)instance).experienceBindSetting.getKeyCode();
        if (player != null && ((ClickActionModule)instance).isEnabled()) {
            Object experienceValue = ((ClickActionModule)instance).experienceSetting.getValue();
            if ((Boolean)experienceValue && KeybindNames.isValidBind(keyCode)) {
                Set obj2 = ((ClickActionModule)instance).tracked29;
                Integer i = keyCode;
                if (obj2.contains(i) && !ClickActionController.runStep203(((ClickActionModule)instance).clickActionController1)) {
                    int tickCount = player.tickCount;
                    int i2 = ((ClickActionModule)instance).count1025;
                    if (tickCount - i2 >= 3 && ClickActionController.check245((Minecraft)obj)) {
                        requestExperienceImpl(instance, obj);
                    }
                }
            }
        }
    }

    public static boolean runStep309(Object obj) {
        return ClickActionController.runStep343(((ClickActionModule)obj).clickActionController1);
    }

    public static boolean runStep208(Object obj) {
        if (ClickActionController.runStep203(((ClickActionModule)obj).clickActionController1)) {
            return true;
        }

        ClickActionModule.ChorusPhase obj2 = ((ClickActionModule)obj).chorusPhase1;
        ClickActionModule.ChorusPhase idle = ClickActionModule.ChorusPhase.IDLE;
        return obj2 != idle;
    }

    public static boolean runStep358(Object obj) {
        return ClickActionController.runStep243(((ClickActionModule)obj).clickActionController1);
    }

    public static boolean requestChorusImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (!((ClickActionModule)instance).isEnabled()) {
            return false;
        }

        Object chorusFruitValue = ((ClickActionModule)instance).chorusFruitSetting.getValue();
        if (!(Boolean)chorusFruitValue) {
            return false;
        }

        ClickActionModule.ChorusPhase obj2 = ((ClickActionModule)instance).chorusPhase1;
        ClickActionModule.ChorusPhase idle = ClickActionModule.ChorusPhase.IDLE;
        if (obj2 != idle) {
            return false;
        }

        if (ClickActionController.runStep203(((ClickActionModule)instance).clickActionController1)) {
            return false;
        }

        if (!ClickActionController.check245((Minecraft)obj)) {
            return false;
        }

        ItemCooldowns cooldowns = player.getCooldowns();
        Item chorusFruit = Items.CHORUS_FRUIT;
        ItemStack itemStack = new ItemStack(chorusFruit);
        if (cooldowns.isOnCooldown(itemStack)) {
            return false;
        }

        Item chorusFruit2 = Items.CHORUS_FRUIT;
        int i = ClickActionController.computeIndex134(player, chorusFruit2);
        if (i < 0) {
            return false;
        }

        int selectedSlot = player.getInventory().getSelectedSlot();
        ((ClickActionModule)instance).count1021 = selectedSlot;
        ((ClickActionModule)instance).count1022 = -1;
        if (i < 9) {
            ((ClickActionModule)instance).count1023 = i;
        } else {
            int obj3 = ((ClickActionModule)instance).count1021;
            Runnable task = resolveRunnable188((Minecraft)obj, i, obj3);
            if (!InventoryTransactions.run((Minecraft)obj, task)) {
                return false;
            }

            ((ClickActionModule)instance).count1022 = i;
            ((ClickActionModule)instance).count1023 = obj3;
        }

        ((ClickActionModule)instance).state510 = player;
        int i2 = ((ClickActionModule)instance).count1023;
        execStep619(obj, player, i2);
        ClickActionModule.ChorusPhase eat = ClickActionModule.ChorusPhase.EAT;
        ((ClickActionModule)instance).chorusPhase1 = eat;
        int tickCount = player.tickCount;
        ((ClickActionModule)instance).count1024 = tickCount;
        ((Minecraft)obj).options.keyUse.setDown(true);
        return true;
    }

    public static boolean requestExperienceImpl(Object instance, Object obj) {
        if (((ClickActionModule)instance).isEnabled()) {
            Object experienceValue = ((ClickActionModule)instance).experienceSetting.getValue();
            if ((Boolean)experienceValue) {
                ClickActionModule.ChorusPhase obj2 = ((ClickActionModule)instance).chorusPhase1;
                ClickActionModule.ChorusPhase idle = ClickActionModule.ChorusPhase.IDLE;
                if (obj2 == idle && ((Minecraft)obj).player != null) {
                    boolean obj3 = evalCheck400();
                    int[] ints;
                    if (obj3) {
                        ints = ServerHelperModule.computeIndex141();
                    } else {
                        ints = new int[3];
                    }

                    int tickCount = ((Minecraft)obj).player.tickCount;
                    ((ClickActionModule)instance).count1025 = tickCount;
                    Item experienceBottle = Items.EXPERIENCE_BOTTLE;
                    Predicate pred = resolvePredicate29();
                    BooleanSupplier booleanSupplier = resolveBooleanSupplier18((ClickActionModule)instance);
                    int i = ints[0];
                    int i2 = ints[1];
                    int i3 = ints[2];
                    return runStep2(instance, obj, experienceBottle, pred, booleanSupplier, i, i2, i3, true);
                }
            }
        }

        return false;
    }

    public static boolean runStep271(Object obj, Object obj2, Object obj3, Object obj4, int i, int i2, int i3) {
        ClickActionController obj5 = ((ClickActionModule)obj).clickActionController1;
        ClickActionController.Action item = ClickActionController.Action.ITEM;
        return ClickActionController.runStep34(obj5, obj2, item, obj3, obj4, i, i2, i3);
    }

    public static boolean runStep80(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, int i, int i2, int i3) {
        ClickActionController obj6 = ((ClickActionModule)obj).clickActionController1;
        ClickActionController.Action item = ClickActionController.Action.ITEM;
        return ClickActionController.runStep114(obj6, obj2, item, obj3, obj4, obj5, i, i2, i3);
    }

    public static boolean runStep2(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, int i, int i2, int i3, boolean flag) {
        ClickActionModule.ChorusPhase obj6 = ((ClickActionModule)obj).chorusPhase1;
        ClickActionModule.ChorusPhase idle = ClickActionModule.ChorusPhase.IDLE;
        if (obj6 != idle) {
            return false;
        }

        if (!runStep80(obj, obj2, obj3, obj4, obj5, i, i2, i3)) {
            return false;
        }

        ClickActionController.setThrowDownImpl(((ClickActionModule)obj).clickActionController1, flag);
        return true;
    }

    public static boolean runStep377(Object obj, Object obj2) {
        if (!((ClickActionModule)obj).isEnabled()) {
            return false;
        }

        Object enderPearlValue = ((ClickActionModule)obj).enderPearlSetting.getValue();
        if (!(Boolean)enderPearlValue) {
            return false;
        }

        ClickActionController.Action pearl = ClickActionController.Action.PEARL;
        return runStep294(obj, obj2, pearl);
    }

    public static boolean runStep192(Object obj, Object obj2) {
        if (!((ClickActionModule)obj).isEnabled()) {
            return false;
        }

        Object windChargeValue = ((ClickActionModule)obj).windChargeSetting.getValue();
        if (!(Boolean)windChargeValue) {
            return false;
        }

        Object windModeValue = ((ClickActionModule)obj).windModeSetting.getValue();
        boolean flag = "Auto".equals(windModeValue);
        ClickActionController.Action action;
        if (flag) {
            action = ClickActionController.Action.WIND_AUTO;
        } else {
            action = ClickActionController.Action.WIND_CAMERA;
        }

        return runStep294(obj, obj2, action);
    }

    public static void execStep720(Object obj, Object obj2) {
        ClickActionController.execStep506(((ClickActionModule)obj).clickActionController1, obj2);
    }

    public static boolean runStep187(Object obj, Object obj2) {
        if (((ClickActionModule)obj).isEnabled()) {
            HitResult hitResult = ((Minecraft)obj2).hitResult;
            boolean flag = hitResult instanceof EntityHitResult;
            if (flag) {
                Entity entity = ((EntityHitResult)hitResult).getEntity();
                boolean flag2 = entity instanceof Player;
                if (flag2) {
                    Player obj4 = (Player)entity;
                    LocalPlayer player = ((Minecraft)obj2).player;
                    if (obj4 != player && obj4.isAlive()) {
                        String obj5 = obj4.getGameProfile().name();
                        FriendsManager instance = FriendsManager.INSTANCE;
                        boolean flag3 = instance.contains(obj5);
                        boolean flag4 = !flag3;
                        boolean flag5;
                        boolean flag6;
                        if (flag4) {
                            boolean obj3 = instance.add(obj5);
                            flag5 = obj3;
                            flag6 = obj3;
                        } else {
                            boolean obj8 = instance.remove(obj5);
                            flag5 = obj8;
                            flag6 = obj8;
                        }

                        if (flag6) {
                            String obj6;
                            if (flag4) {
                                obj6 = "Добавлен: ";
                            } else {
                                obj6 = "Удалён: ";
                            }

                            String obj7 = ("" + obj6 + obj5);
                            int i;
                            if (flag4) {
                                i = -9508952;
                            } else {
                                i = -39296;
                            }

                            NotificationsHudWidget.icon("Друзья", obj7, "", i, "user");
                        }

                        return flag5;
                    }
                }
            }
        }

        return false;
    }

    public static void execStep321(Object obj, Object obj2) {
        ClickActionModule.ChorusPhase obj3 = ((ClickActionModule)obj).chorusPhase1;
        ClickActionModule.ChorusPhase idle = ClickActionModule.ChorusPhase.IDLE;
        if (obj3 != idle) {
            LocalPlayer player = ((Minecraft)obj2).player;
            if (player != null) {
                Object obj4 = ((ClickActionModule)obj).state510;
                if (player == obj4 && !player.isDeadOrDying()) {
                    ClickActionModule.ChorusPhase obj5 = ((ClickActionModule)obj).chorusPhase1;
                    ClickActionModule.ChorusPhase restore = ClickActionModule.ChorusPhase.RESTORE;
                    if (obj5 == restore) {
                        execStep668(obj, obj2, true);
                        return;
                    }

                    int obj6;
                    boolean flag;
                    label44: {
                        int tickCount = player.tickCount;
                        int i = ((ClickActionModule)obj).count1024;
                        obj6 = tickCount - i;
                        Inventory inventory = player.getInventory();
                        int i2 = ((ClickActionModule)obj).count1023;
                        ItemStack item = inventory.getItem(i2);
                        Item chorusFruit = Items.CHORUS_FRUIT;
                        if (item.is(chorusFruit)) {
                            int selectedSlot = player.getInventory().getSelectedSlot();
                            int i3 = ((ClickActionModule)obj).count1023;
                            if (selectedSlot == i3) {
                                flag = true;
                                break label44;
                            }
                        }

                        flag = false;
                    }

                    if (flag && !player.isUsingItem() && obj6 < 6 && ((Minecraft)obj2).gui.screen() == null) {
                        MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                        InteractionHand mainHand = InteractionHand.MAIN_HAND;
                        gameMode.useItem(player, mainHand);
                    }

                    if ((obj6 <= 3 || player.isUsingItem()) && flag && obj6 <= 60) {
                        return;
                    }

                    ((Minecraft)obj2).options.keyUse.setDown(false);
                    ClickActionModule.ChorusPhase restore2 = ClickActionModule.ChorusPhase.RESTORE;
                    ((ClickActionModule)obj).chorusPhase1 = restore2;
                    return;
                }
            }

            execStep668(obj, obj2, false);
        }
    }

    public static void execStep619(Object obj, Object obj2, int i) {
        if (((LocalPlayer)obj2).getInventory().getSelectedSlot() != i) {
            ((LocalPlayer)obj2).getInventory().setSelectedSlot(i);
            ((MultiPlayerGameModeAccessor1)((Minecraft)obj).gameMode).veylance$syncSelectedSlot();
        }
    }

    public static void execStep668(Object obj, Object obj2, boolean flag) {
        boolean obj3 = flag;
        ((Minecraft)obj2).options.keyUse.setDown(false);
        LocalPlayer player = ((Minecraft)obj2).player;
        if (obj3 && player != null) {
            Object obj4 = ((ClickActionModule)obj).state510;
            if (player == obj4 && ((Minecraft)obj2).gameMode != null) {
                int obj5 = ((ClickActionModule)obj).count1022;
                label34:
                if (obj5 >= 0) {
                    AbstractContainerMenu containerMenu = player.containerMenu;
                    InventoryMenu inventoryMenu = player.inventoryMenu;
                    if (containerMenu != inventoryMenu) {
                        return;
                    }

                    if (!player.inventoryMenu.getCarried().isEmpty()) {
                        return;
                    }

                    int obj6 = ((ClickActionModule)obj).count1022;
                    int i = ((ClickActionModule)obj).count1023;
                    ItemStack item = player.getInventory().getItem(i);
                    if (!item.isEmpty()) {
                        Item chorusFruit = Items.CHORUS_FRUIT;
                        if (!item.is(chorusFruit)) {
                            break label34;
                        }
                    }

                    Runnable obj7 = resolveRunnable21((Minecraft)obj2, obj6, i);
                    if (!InventoryTransactions.run((Minecraft)obj2, obj7)) {
                        return;
                    }
                } else if (((ClickActionModule)obj).count1021 >= 0) {
                    int selectedSlot = player.getInventory().getSelectedSlot();
                    int i2 = ((ClickActionModule)obj).count1023;
                    if (selectedSlot == i2) {
                        int obj8 = ((ClickActionModule)obj).count1021;
                        execStep619(obj2, player, obj8);
                    }
                }
            }
        }

        ClickActionModule.ChorusPhase idle = ClickActionModule.ChorusPhase.IDLE;
        ((ClickActionModule)obj).chorusPhase1 = idle;
        ((ClickActionModule)obj).state510 = null;
        ((ClickActionModule)obj).count1021 = -1;
        ((ClickActionModule)obj).count1023 = -1;
        ((ClickActionModule)obj).count1022 = -1;
    }

    public static boolean runStep294(Object obj, Object obj2, Object obj3) {
        ClickActionModule.ChorusPhase obj4 = ((ClickActionModule)obj).chorusPhase1;
        ClickActionModule.ChorusPhase idle = ClickActionModule.ChorusPhase.IDLE;
        if (obj4 != idle) {
            return false;
        }

        if (!evalCheck400()) {
            return ClickActionController.requestImpl(((ClickActionModule)obj).clickActionController1, obj2, obj3);
        }

        int[] obj5 = ServerHelperModule.computeIndex141();
        ClickActionController clickActionController = ((ClickActionModule)obj).clickActionController1;
        ClickActionController.Action pearl = ClickActionController.Action.PEARL;
        Item item;
        if (obj3 == pearl) {
            item = Items.ENDER_PEARL;
        } else {
            item = Items.WIND_CHARGE;
        }

        BooleanSupplier obj6 = resolveBooleanSupplier43((ClickActionModule)obj, (ClickActionController.Action)obj3);
        int i = obj5[0];
        int i2 = obj5[1];
        int i3 = obj5[2];
        return ClickActionController.runStep34(clickActionController, obj2, obj3, item, obj6, i, i2, i3);
    }

    public static boolean evalCheck400() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<ServerHelperModule> clazz = ServerHelperModule.class;
        ServerHelperModule serverHelperModule = (ServerHelperModule)instance.getByClass(clazz);
        if (serverHelperModule == null) {
            return false;
        }

        Object obj = serverHelperModule.resolveChoiceSetting10().getValue();
        return "FunTime".equals(obj);
    }

    public static BooleanSupplier makeReturn367(ClickActionModule clickActionModule) {
        return () -> ClickActionModule.readValue712(clickActionModule);
    }

    public static BooleanSupplier makeReturn368(ClickActionModule clickActionModule, ClickActionController.Action action) {
        return () -> ClickActionModule.readValue713(clickActionModule, action);
    }

    public static BooleanSupplier makeReturn369(ClickActionModule clickActionModule) {
        return () -> ClickActionModule.readValue715(clickActionModule);
    }

    public static Runnable makeReturn370(Minecraft mc, int i, int i2) {
        return () -> { ClickActionModule.writeValue480(mc, i, i2); };
    }

    public static Runnable makeReturn371(Minecraft mc, int i, int i2) {
        return () -> { ClickActionModule.writeValue481(mc, i, i2); };
    }

    public static boolean readValue712(ClickActionModule clickActionModule) {
        return clickActionModule.lmb_new_0();
    }

    public static boolean readValue713(ClickActionModule clickActionModule, ClickActionController.Action action) {
        return clickActionModule.lmb_request_0(action);
    }

    public static boolean readValue714(ItemStack stack) {
        return lmb_requestExperience_0(stack);
    }

    public static boolean readValue715(ClickActionModule clickActionModule) {
        return clickActionModule.lmb_requestExperience_1();
    }

    public static void writeValue480(Minecraft mc, int i, int i2) {
        lmb_requestChorus_0(mc, i, i2);
    }

    public static void writeValue481(Minecraft mc, int i, int i2) {
        lmb_finishChorus_0(mc, i, i2);
    }

    public enum ChorusPhase {
        IDLE,
        EAT,
        RESTORE;

        public static Object resolveObject76(Object obj) {
            Enum obj2 = Enum.valueOf(ClickActionModule.ChorusPhase.class, (String)obj);
            return (ClickActionModule.ChorusPhase)obj2;
        }

        public static Object resolveObject11() {
            return (ClickActionModule.ChorusPhase[])values().clone();
        }

        public static Object resolveObject549() {
            ClickActionModule.ChorusPhase[] obj = new ClickActionModule.ChorusPhase[3];
            ClickActionModule.ChorusPhase idle = IDLE;
            obj[0] = idle;
            ClickActionModule.ChorusPhase eat = EAT;
            obj[1] = eat;
            ClickActionModule.ChorusPhase restore = RESTORE;
            obj[2] = restore;
            return obj;
        }
    }

}
