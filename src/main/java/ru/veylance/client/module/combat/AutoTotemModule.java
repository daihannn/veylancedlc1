package ru.veylance.client.module.combat;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.player.KTLeaveModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.TotemPredicates;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class AutoTotemModule extends ClientModule {
    private static final int count487 = 40;
    private static final int count488 = 0;
    private static final int count489 = 2;
    private final SliderSetting healthSetting;
    private final SliderSetting healthInElytraSetting;
    private final SliderSetting fallDistanceSetting;
    private final SliderSetting hazardRangeSetting;
    private final BooleanSetting endCrystalsSetting;
    private final BooleanSetting maceSmashSetting;
    private final BooleanSetting respawnAnchorsSetting;
    private final BooleanSetting fallSetting;
    private final MultiSelectSetting hazardsSetting;
    private final BooleanSetting saveTalismansSetting;
    private Object state212;
    private Object state213;
    private int count490;
    private ItemStack itemStack1;
    private boolean enabled166;
    private int count491;
    private int count492;

    public AutoTotemModule() {
        super("autototem", "AutoTotem", ModuleCategory.COMBAT, "hud-heart", 304.0F, false);
        this.healthSetting = (SliderSetting)this.addSetting(new SliderSetting("health", "Health", 0, 20, 1, 8, "HP"));
        this.healthInElytraSetting = (SliderSetting)this.addSetting(new SliderSetting("elytraHealth", "Health in elytra", 0, 20, 1, 12, "HP"));
        this.fallDistanceSetting = (SliderSetting)this.addSetting(new SliderSetting("fallDistance", "Fall distance", 3, 40, 1, 8, "blocks"));
        this.hazardRangeSetting = (SliderSetting)this.addSetting(new SliderSetting("hazardRange", "Hazard range", 2, 12, 1, 6, "blocks"));
        this.endCrystalsSetting = new BooleanSetting("crystals", "End crystals", true);
        this.maceSmashSetting = new BooleanSetting("mace", "Mace smash", true);
        this.respawnAnchorsSetting = new BooleanSetting("anchors", "Respawn anchors", true);
        this.fallSetting = new BooleanSetting("fall", "Fall", true);
        BooleanSetting endCrystalsSetting = this.endCrystalsSetting;
        BooleanSetting maceSmashSetting = this.maceSmashSetting;
        BooleanSetting respawnAnchorsSetting = this.respawnAnchorsSetting;
        BooleanSetting fallSetting = this.fallSetting;
        List list = List.of(endCrystalsSetting, maceSmashSetting, respawnAnchorsSetting, fallSetting);
        this.hazardsSetting = (MultiSelectSetting)this.addSetting(new MultiSelectSetting("hazards", "Hazards", list));
        this.saveTalismansSetting = (BooleanSetting)this.addSetting(new BooleanSetting("saveTalismans", "Save talismans", true));
        this.count490 = -1;
        this.itemStack1 = ItemStack.EMPTY;
        this.count492 = -1;
        SliderSetting fallDistanceSetting = this.fallDistanceSetting;
        BooleanSetting fallSetting2 = this.fallSetting;
        Objects.requireNonNull(fallSetting2);
        BooleanSupplier booleanSupplier = resolveBooleanSupplier57(fallSetting2);
        fallDistanceSetting.setVisibility(booleanSupplier);
    }

    public SliderSetting resolveSliderSetting17() {
        Object obj = this;
        return (SliderSetting)(((AutoTotemModule)obj).healthSetting);
        }

    public SliderSetting resolveSliderSetting14() {
        Object obj = this;
        return (SliderSetting)(((AutoTotemModule)obj).healthInElytraSetting);
        }

    public SliderSetting resolveSliderSetting15() {
        Object obj = this;
        return (SliderSetting)(((AutoTotemModule)obj).fallDistanceSetting);
        }

    public SliderSetting resolveSliderSetting16() {
        Object obj = this;
        return (SliderSetting)(((AutoTotemModule)obj).hazardRangeSetting);
        }

    public BooleanSetting resolveBooleanSetting20() {
        Object obj = this;
        return (BooleanSetting)(((AutoTotemModule)obj).endCrystalsSetting);
        }

    public BooleanSetting resolveBooleanSetting22() {
        Object obj = this;
        return (BooleanSetting)(((AutoTotemModule)obj).maceSmashSetting);
        }

    public BooleanSetting resolveBooleanSetting19() {
        Object obj = this;
        return (BooleanSetting)(((AutoTotemModule)obj).respawnAnchorsSetting);
        }

    public BooleanSetting resolveBooleanSetting21() {
        Object obj = this;
        return (BooleanSetting)(((AutoTotemModule)obj).fallSetting);
        }

    public MultiSelectSetting resolveMultiSelectSetting3() {
        Object obj = this;
        return (MultiSelectSetting)(((AutoTotemModule)obj).hazardsSetting);
        }

    public boolean check78() {
        Object obj = this;
        return ((AutoTotemModule)obj).enabled166;
        }

    public int computeIndex83() {
        Object obj = this;
        return ((AutoTotemModule)obj).count490;
        }

    public ItemStack resolveItemStack3() {
        Object obj = this;
        return (ItemStack)(((AutoTotemModule)obj).itemStack1.copy());
        }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        execStep215(instance);
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    private void lmb_swapWithOffhand_0(Minecraft var1_arg, int i) {
        Object obj = this;
        Object obj2 = var1_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
        ContainerInput swap = ContainerInput.SWAP;
        Object obj3 = ((AutoTotemModule)obj).state212;
        gameMode.handleContainerInput(0, i, 40, swap, (Player)obj3);
        }

    private static boolean lmb_nearbyCrystal_0(Entity var0_arg) {
        Object obj = var0_arg;
        boolean flag = obj instanceof EndCrystal;
        return flag && ((Entity)obj).isAlive() && !((Entity)obj).isRemoved();
        }

    private static BooleanSupplier resolveBooleanSupplier57(BooleanSetting booleanSetting) {
        return makeReturn471(booleanSetting);
    }

    private static Predicate<Entity> resolvePredicate190() {
        return ((Predicate)((_p0) -> AutoTotemModule.readValue915((Entity)_p0)));
    }

    private static Runnable resolveRunnable164(AutoTotemModule autoTotemModule, Minecraft mc, int i) {
        return makeReturn472(autoTotemModule, mc, i);
    }

    public static void onDisableImpl(Object instance) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null) {
            LocalPlayer player = minecraft.player;
            Object obj = ((AutoTotemModule)instance).state212;
            if (player == obj && evalCheck39(instance, minecraft)) {
                boolean obj2 = minecraft.gui.screen() instanceof InventoryScreen;
                if (!obj2) {
                    execStep187(instance, minecraft);
                }
            }
        }

        execStep215(instance);
    }

    public static void tickImpl(Object instance, Object obj) {
        execStep345(instance, obj);
        if (((AutoTotemModule)instance).isEnabled()
            && ((AutoTotemModule)instance).state212 != null
            && ((AutoTotemModule)instance).state213 != null
            && ((Minecraft)obj).gameMode != null
            && !((LocalPlayer)((AutoTotemModule)instance).state212).isDeadOrDying()
            && !((LocalPlayer)((AutoTotemModule)instance).state212).isSpectator()
            && ((Minecraft)obj).isWindowActive()
            && !((Minecraft)obj).isPaused()
            && ((Minecraft)obj).gui.screen() == null
            && ((Minecraft)obj).gui.overlay() == null
            && evalCheck39(instance, obj)
            && !KTLeaveModule.check261()) {
            if (((AutoTotemModule)instance).enabled166 && !((LocalPlayer)((AutoTotemModule)instance).state212).getOffhandItem().isEmpty()) {
                ItemStack offhandItem = ((LocalPlayer)((AutoTotemModule)instance).state212).getOffhandItem();
                Item totemOfUndying = Items.TOTEM_OF_UNDYING;
                if (!offhandItem.is(totemOfUndying)) {
                    execStep827(instance);
                    return;
                }
            }

            if (evalCheck62(instance)) {
                ((AutoTotemModule)instance).count491 = 0;
                execStep323(instance, obj);
            } else if (((AutoTotemModule)instance).enabled166) {
                int obj2 = ((AutoTotemModule)instance).count491 + 1;
                ((AutoTotemModule)instance).count491 = obj2;
                if (((AutoTotemModule)instance).count491 >= 2) {
                    execStep187(instance, obj);
                }
            }
        }
    }

    public static boolean evalCheck39(Object obj, Object obj2) {
        if (((AutoTotemModule)obj).state212 != null && ((Minecraft)obj2).gameMode != null) {
            AbstractContainerMenu containerMenu = ((LocalPlayer)((AutoTotemModule)obj).state212).containerMenu;
            InventoryMenu inventoryMenu = ((LocalPlayer)((AutoTotemModule)obj).state212).inventoryMenu;
            if (containerMenu == inventoryMenu
                && ((LocalPlayer)((AutoTotemModule)obj).state212).inventoryMenu.getCarried().isEmpty()
                && !((LocalPlayer)((AutoTotemModule)obj).state212).isDeadOrDying()
                && ((LocalPlayer)((AutoTotemModule)obj).state212).connection.hasClientLoaded()
                && ((LocalPlayer)((AutoTotemModule)obj).state212).connection.getConnection().isConnected()) {
                ModuleRegistry instance = ModuleRegistry.INSTANCE;
                Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
                InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
                return inventoryMoveModule == null || !InventoryMoveModule.runStep384(inventoryMoveModule);
            }
        }

        return false;
    }

    public static boolean evalCheck62(Object obj) {
        if (((AutoTotemModule)obj).state212 != null && ((AutoTotemModule)obj).state213 != null) {
            Object healthValue = ((AutoTotemModule)obj).healthSetting.getValue();
            int i = (Integer)healthValue;
            int max = ((AutoTotemModule)obj).healthSetting.getMax();
            if (i >= max) {
                return true;
            }

            boolean obj3;
            label113: {
                if (!((LocalPlayer)((AutoTotemModule)obj).state212).isFallFlying()) {
                    Object obj2 = ((AutoTotemModule)obj).state212;
                    EquipmentSlot chest = EquipmentSlot.CHEST;
                    ItemStack itemBySlot = ((LocalPlayer)obj2).getItemBySlot(chest);
                    Item elytra = Items.ELYTRA;
                    if (!itemBySlot.is(elytra)) {
                        obj3 = false;
                        break label113;
                    }
                }

                obj3 = true;
            }

            if (obj3) {
                Object healthInElytraValue = ((AutoTotemModule)obj).healthInElytraSetting.getValue();
                int i2 = (Integer)healthInElytraValue;
                int max2 = ((AutoTotemModule)obj).healthInElytraSetting.getMax();
                if (i2 >= max2) {
                    return true;
                }
            }

            float health = ((LocalPlayer)((AutoTotemModule)obj).state212).getHealth();
            float absorptionAmount = ((LocalPlayer)((AutoTotemModule)obj).state212).getAbsorptionAmount();
            float f = health + absorptionAmount;
            Object healthValue2 = ((AutoTotemModule)obj).healthSetting.getValue();
            float f2 = ((Integer)healthValue2).intValue();
            int i3 = f != f2 ? (!Float.isNaN(f) && !Float.isNaN(f2) ? Float.compare(f, f2) : 1) : 0;
            if (i3 <= 0) {
                return true;
            }

            if (obj3) {
                Object healthInElytraValue2 = ((AutoTotemModule)obj).healthInElytraSetting.getValue();
                float f3 = ((Integer)healthInElytraValue2).intValue();
                int i4 = f != f3 ? (!Float.isNaN(f) && !Float.isNaN(f3) ? Float.compare(f, f3) : 1) : 0;
                if (i4 <= 0) {
                    return true;
                }
            }

            Object fallValue = ((AutoTotemModule)obj).fallSetting.getValue();
            if ((Boolean)fallValue
                && !((LocalPlayer)((AutoTotemModule)obj).state212).onGround()
                && !((LocalPlayer)((AutoTotemModule)obj).state212).isFallFlying()
                && !((LocalPlayer)((AutoTotemModule)obj).state212).getAbilities().flying
                && !((LocalPlayer)((AutoTotemModule)obj).state212).isInWater()
                && !((LocalPlayer)((AutoTotemModule)obj).state212).isInLava()
                && !((LocalPlayer)((AutoTotemModule)obj).state212).onClimbable()
                && !((LocalPlayer)((AutoTotemModule)obj).state212).isIgnoringFallDamageFromCurrentImpulse()) {
                double fallDistance = ((LocalPlayer)((AutoTotemModule)obj).state212).fallDistance;
                Object fallDistanceValue = ((AutoTotemModule)obj).fallDistanceSetting.getValue();
                double d = ((Integer)fallDistanceValue).intValue();
                int i5 = fallDistance != d ? (!Double.isNaN(fallDistance) && !Double.isNaN(d) ? Double.compare(fallDistance, d) : -1) : 0;
                if (i5 >= 0) {
                    return true;
                }
            }

            Object hazardRangeValue = ((AutoTotemModule)obj).hazardRangeSetting.getValue();
            double d2 = ((Integer)hazardRangeValue).intValue();
            Object endCrystalsValue = ((AutoTotemModule)obj).endCrystalsSetting.getValue();
            if ((Boolean)endCrystalsValue && evalCheck43(obj, d2)) {
                return true;
            }

            Object maceSmashValue = ((AutoTotemModule)obj).maceSmashSetting.getValue();
            if ((Boolean)maceSmashValue && evalCheck240(obj, d2)) {
                return true;
            }

            Object respawnAnchorsValue = ((AutoTotemModule)obj).respawnAnchorsSetting.getValue();
            return (Boolean)respawnAnchorsValue && evalCheck115(obj, d2);
        } else {
            return false;
        }
    }

    public static void execStep187(Object obj, Object obj2) {
        if (((AutoTotemModule)obj).enabled166) {
            ItemStack offhandItem = ((LocalPlayer)((AutoTotemModule)obj).state212).getOffhandItem();
            if (!offhandItem.isEmpty()) {
                Item totemOfUndying = Items.TOTEM_OF_UNDYING;
                if (!offhandItem.is(totemOfUndying)) {
                    execStep827(obj);
                    return;
                }
            }

            int obj3 = calcNum160(obj);
            if (obj3 < 0) {
                if (!((AutoTotemModule)obj).itemStack1.isEmpty()) {
                    execStep827(obj);
                }
            } else if (evalCheck241(obj, obj2, obj3)) {
                ItemStack offhandItem2 = ((LocalPlayer)((AutoTotemModule)obj).state212).getOffhandItem();
                ItemStack stack = ((AutoTotemModule)obj).itemStack1;
                if (ItemStack.matches(offhandItem2, stack)) {
                    execStep827(obj);
                }
            }
        }
    }

    public static void execStep215(Object obj) {
        execStep827(obj);
        ((AutoTotemModule)obj).count492 = -1;
    }

    public static void execStep323(Object obj, Object obj2) {
        ItemStack offhandItem = ((LocalPlayer)((AutoTotemModule)obj).state212).getOffhandItem();
        Item totemOfUndying = Items.TOTEM_OF_UNDYING;
        if (offhandItem.is(totemOfUndying)) {
            Object saveTalismansValue = ((AutoTotemModule)obj).saveTalismansSetting.getValue();
            if (!(Boolean)saveTalismansValue) {
                return;
            }

            if (!TotemPredicates.isCustomTotem(offhandItem)) {
                return;
            }
        }

        Object obj3 = ((AutoTotemModule)obj).state212;
        Object saveTalismansValue2 = ((AutoTotemModule)obj).saveTalismansSetting.getValue();
        boolean flag = (Boolean)saveTalismansValue2;
        int i = TotemPredicates.calcNum78(obj3, flag);
        if (i >= 0) {
            Item totemOfUndying2 = Items.TOTEM_OF_UNDYING;
            if (offhandItem.is(totemOfUndying2) && !TotemPredicates.isPlainTotem(((LocalPlayer)((AutoTotemModule)obj).state212).getInventory().getItem(i))) {
                return;
            }

            ItemStack obj4 = offhandItem.copy();
            if (evalCheck241(obj, obj2, i)) {
                ItemStack offhandItem2 = ((LocalPlayer)((AutoTotemModule)obj).state212).getOffhandItem();
                Item totemOfUndying3 = Items.TOTEM_OF_UNDYING;
                if (offhandItem2.is(totemOfUndying3)) {
                    String name = ((AutoTotemModule)obj).getName();
                    ItemStack offhandItem3 = ((LocalPlayer)((AutoTotemModule)obj).state212).getOffhandItem();
                    String str;
                    if (i < 9) {
                        str = Integer.toString(i + 1);
                    } else {
                        str = "Инв";
                    }

                    NotificationsHudWidget.process141(name, obj4, offhandItem3, str, "Off");
                    if (!((AutoTotemModule)obj).enabled166) {
                        ((AutoTotemModule)obj).count490 = i;
                        ((AutoTotemModule)obj).itemStack1 = obj4;
                        ((AutoTotemModule)obj).enabled166 = true;
                    }
                }
            }
        }
    }

    public static void execStep345(Object obj, Object obj2) {
        Object obj3 = ((AutoTotemModule)obj).state212;
        LocalPlayer player = ((Minecraft)obj2).player;
        if (obj3 == player) {
            Object obj4 = ((AutoTotemModule)obj).state213;
            ClientLevel level = ((Minecraft)obj2).level;
            if (obj4 == level) {
                return;
            }
        }

        execStep215(obj);
        LocalPlayer player2 = ((Minecraft)obj2).player;
        ((AutoTotemModule)obj).state212 = player2;
        ClientLevel level2 = ((Minecraft)obj2).level;
        ((AutoTotemModule)obj).state213 = level2;
    }

    public static void execStep827(Object obj) {
        ((AutoTotemModule)obj).count490 = -1;
        ItemStack empty = ItemStack.EMPTY;
        ((AutoTotemModule)obj).itemStack1 = empty;
        ((AutoTotemModule)obj).enabled166 = false;
        ((AutoTotemModule)obj).count491 = 0;
    }

    public static boolean evalCheck43(Object obj, double d) {
        Object obj2 = obj;
        double d2 = d;
        AABB box = ((LocalPlayer)((AutoTotemModule)obj).state212).getBoundingBox().inflate(d);
        Object obj3 = ((AutoTotemModule)obj).state213;
        Object obj4 = ((AutoTotemModule)obj).state212;
        Predicate pred = resolvePredicate190();

        for (Object obj5 : ((ClientLevel)obj3).getEntities((Entity)obj4, box, pred)) {
            Entity obj6 = (Entity)obj5;
            Object obj7 = ((AutoTotemModule)obj2).state212;
            double d3 = obj6.distanceToSqr((Entity)obj7);
            double d4 = d2 * d2;
            int i = d3 != d4 ? (!Double.isNaN(d3) && !Double.isNaN(d4) ? Double.compare(d3, d4) : 1) : 0;
            if (i <= 0) {
                return true;
            }
        }

        return false;
    }

    public static boolean evalCheck115(Object obj, double d) {
        Object obj2 = obj;
        double d2 = d;
        int i = (int)Math.ceil(d);
        BlockPos pos = ((LocalPlayer)((AutoTotemModule)obj).state212).blockPosition();

        for (int i2 = -i; i2 <= i; i2++) {
            for (int i3 = -i; i3 <= i; i3++) {
                for (int i4 = -i; i4 <= i; i4++) {
                    int obj3 = i2 * i2;
                    int i5 = i3 * i3;
                    int i6 = obj3 + i5;
                    int i7 = i4 * i4;
                    double d3 = i6 + i7;
                    double d4 = d2 * d2;
                    int i8 = d3 != d4 ? (!Double.isNaN(d3) && !Double.isNaN(d4) ? Double.compare(d3, d4) : -1) : 0;
                    if (i8 <= 0) {
                        BlockPos obj4 = pos.offset(i2, i3, i4);
                        BlockState blockState = ((ClientLevel)((AutoTotemModule)obj2).state213).getBlockState(obj4);
                        Block respawnAnchor = Blocks.RESPAWN_ANCHOR;
                        if (blockState.is(respawnAnchor)) {
                            IntegerProperty charge = RespawnAnchorBlock.CHARGE;
                            if (blockState.hasProperty(charge)) {
                                IntegerProperty charge2 = RespawnAnchorBlock.CHARGE;
                                Comparable comparable = blockState.getValue(charge2);
                                if ((Integer)comparable > 0) {
                                    EnvironmentAttributeSystem obj5 = ((ClientLevel)((AutoTotemModule)obj2).state213).environmentAttributes();
                                    EnvironmentAttribute respawnAnchorWorks = EnvironmentAttributes.RESPAWN_ANCHOR_WORKS;
                                    Object obj6 = obj5.getValue(respawnAnchorWorks, obj4);
                                    if (!(Boolean)obj6) {
                                        return true;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public static boolean evalCheck240(Object obj, double d) {
        Object obj2 = obj;
        double d2 = Math.max(d, 6.0);

        for (Object obj3 : ((ClientLevel)((AutoTotemModule)obj).state213).players()) {
            Player obj4 = (Player)obj3;
            Object obj5 = ((AutoTotemModule)obj2).state212;
            if (obj4 != obj5 && obj4.isAlive() && !obj4.isSpectator() && !FriendsManager.evalCheck343(obj4)) {
                Object obj6 = ((AutoTotemModule)obj2).state212;
                double d3 = obj4.distanceToSqr((Entity)obj6);
                double d4 = d2 * d2;
                int i = d3 != d4 ? (!Double.isNaN(d3) && !Double.isNaN(d4) ? Double.compare(d3, d4) : -1) : 0;
                if (i <= 0) {
                    ItemStack mainHandItem = obj4.getMainHandItem();
                    Item mace = Items.MACE;
                    if (mainHandItem.is(mace)) {
                        double obj7;
                        boolean flag;
                        label91: {
                            double y = obj4.getY();
                            double y2 = ((LocalPlayer)((AutoTotemModule)obj2).state212).getY();
                            obj7 = y - y2;
                            double y3 = obj4.getDeltaMovement().y;
                            double d5 = -0.01;
                            int i2 = y3 != d5 ? (!Double.isNaN(y3) && !Double.isNaN(d5) ? Double.compare(y3, d5) : 1) : 0;
                            if (i2 >= 0) {
                                double y4 = obj4.getY();
                                double yOld = obj4.yOld;
                                double d6 = y4 - yOld;
                                double d7 = -0.01;
                                int i3 = d6 != d7 ? (!Double.isNaN(d6) && !Double.isNaN(d7) ? Double.compare(d6, d7) : 1) : 0;
                                if (i3 >= 0) {
                                    flag = false;
                                    break label91;
                                }
                            }

                            flag = true;
                        }

                        Vec3 obj8 = obj4.position();
                        Vec3 vec = ((LocalPlayer)((AutoTotemModule)obj2).state212).position();
                        double d8 = obj8.subtract(vec).horizontalDistanceSqr();
                        int i4 = obj7 != 3.0 ? (!Double.isNaN(obj7) && !Double.isNaN(3.0) ? Double.compare(obj7, 3.0) : -1) : 0;
                        if (i4 > 0 && !obj4.onGround() && flag) {
                            int obj9 = d8 != 16.0 ? (!Double.isNaN(d8) && !Double.isNaN(16.0) ? Double.compare(d8, 16.0) : 1) : 0;
                            if (obj9 <= 0) {
                                int obj10 = ((LocalPlayer)((AutoTotemModule)obj2).state212).tickCount + 8;
                                ((AutoTotemModule)obj2).count492 = obj10;
                                return true;
                            }
                        }
                    }
                }
            }
        }

        int tickCount = ((LocalPlayer)((AutoTotemModule)obj2).state212).tickCount;
        int i5 = ((AutoTotemModule)obj2).count492;
        return tickCount < i5;
    }

    public static boolean evalCheck241(Object obj, Object obj2, int i) {
        if (i < 0) {
            return false;
        }

        if (i >= 36) {
            return false;
        }

        if (!evalCheck39(obj, obj2)) {
            return false;
        }

        int obj3 = calcNum81(i);
        if (!((LocalPlayer)((AutoTotemModule)obj).state212).containerMenu.isValidSlotIndex(obj3)) {
            return false;
        }

        Runnable obj4 = resolveRunnable164((AutoTotemModule)obj, (Minecraft)obj2, obj3);
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        if (inventoryMoveModule != null) {
            return InventoryMoveModule.runStep353(inventoryMoveModule, obj2, obj4);
        }

        obj4.run();
        return true;
    }

    public static int calcNum160(Object obj) {
        Object obj2 = obj;
        if (((AutoTotemModule)obj).count490 >= 0 && ((AutoTotemModule)obj).count490 < 36) {
            Inventory inventory = ((LocalPlayer)((AutoTotemModule)obj).state212).getInventory();
            int i = ((AutoTotemModule)obj).count490;
            ItemStack item = inventory.getItem(i);
            ItemStack stack = ((AutoTotemModule)obj).itemStack1;
            if (ItemStack.matches(item, stack)) {
                return ((AutoTotemModule)obj).count490;
            }
        }

        for (int i2 = 0; i2 < 36; i2++) {
            ItemStack item2 = ((LocalPlayer)((AutoTotemModule)obj2).state212).getInventory().getItem(i2);
            ItemStack stack2 = ((AutoTotemModule)obj2).itemStack1;
            if (ItemStack.matches(item2, stack2)) {
                return i2;
            }
        }

        return -1;
    }

    public static int calcNum81(int i) {
        int obj = i;
        if (i < 9) {
            obj = 36 + i;
        }

        return obj;
    }

    public static BooleanSupplier makeReturn471(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static Runnable makeReturn472(AutoTotemModule autoTotemModule, Minecraft mc, int i) {
        return () -> { AutoTotemModule.writeValue579(autoTotemModule, mc, i); };
    }

    public static boolean readValue915(Entity entity) {
        return lmb_nearbyCrystal_0(entity);
    }

    public static void writeValue579(AutoTotemModule autoTotemModule, Minecraft mc, int i) {
        autoTotemModule.lmb_swapWithOffhand_0(mc, i);
    }

}
