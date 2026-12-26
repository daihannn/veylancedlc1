package ru.veylance.client.module.misc;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.combat.killaura.RotationController;
import ru.veylance.client.module.SliderSetting;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class ChestStealerModule extends ClientModule {
    private final ChoiceSetting modeSetting;
    private final SliderSetting delaySetting;
    private final BooleanSetting closeWhenEmptySetting;
    private final BooleanSetting autoOpenSetting;
    private final BooleanSetting autoEcSetting;
    private final Set tracked25;
    private long stamp194;
    private long stamp195;
    private long stamp196;
    private int count746;
    private Object state299;
    private static final Object state300;

    public ChestStealerModule() {
        super("cheststealer", "ChestStealer", ModuleCategory.MISC, "hud-box", 0.0F, false);
        List list = List.of("Normal", "Warden", "Danj");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", list, "Normal"));
        this.delaySetting = (SliderSetting)this.addSetting(new SliderSetting("delay", "Delay", 0, 500, 10, 80, "ms"));
        this.closeWhenEmptySetting = (BooleanSetting)this.addSetting(new BooleanSetting("closeempty", "Close when empty", true));
        this.autoOpenSetting = (BooleanSetting)this.addSetting(new BooleanSetting("autoopen", "Auto open", true));
        this.autoEcSetting = (BooleanSetting)this.addSetting(new BooleanSetting("autoec", "Auto /ec", false));
        this.tracked25 = new HashSet();
        BooleanSetting autoOpenSetting = this.autoOpenSetting;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier79(this);
        autoOpenSetting.setVisibility(booleanSupplier);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        ((ChestStealerModule)instance).tracked25.clear();
        ((ChestStealerModule)instance).count746 = 0;
        }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    private static boolean lmb_hasTimer_0(ArmorStand var0_arg) {
        Object obj = var0_arg;
        return true;
        }

    private boolean lmb_new_0() {
        Object obj = this;
        Object modeValue = ((ChestStealerModule)obj).modeSetting.getValue();
        boolean flag = "Normal".equals(modeValue);
        return !flag;
        }

    private static BooleanSupplier resolveBooleanSupplier79(ChestStealerModule chestStealerModule) {
        return makeReturn290(chestStealerModule);
    }

    private static Predicate<ArmorStand> resolvePredicate128() {
        return ((Predicate)((_p0) -> ChestStealerModule.readValue547((ArmorStand)_p0)));
    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && ((Minecraft)obj).level != null && ((Minecraft)obj).gameMode != null) {
            ClientLevel level = ((Minecraft)obj).level;
            Object obj2 = ((ChestStealerModule)instance).state299;
            if (level != obj2) {
                ClientLevel level2 = ((Minecraft)obj).level;
                ((ChestStealerModule)instance).state299 = level2;
                ((ChestStealerModule)instance).tracked25.clear();
            }

            long obj3 = System.currentTimeMillis();
            if (((ChestStealerModule)instance).count746 != 0) {
                execStep790(instance, obj, player, obj3);
            } else {
                Screen obj4 = ((Minecraft)obj).gui.screen();
                boolean flag = obj4 instanceof ContainerScreen;
                if (!flag) {
                    if (evalCheck296(instance)) {
                        Object autoOpenValue = ((ChestStealerModule)instance).autoOpenSetting.getValue();
                        if ((Boolean)autoOpenValue && ((Minecraft)obj).gui.screen() == null && evalCheck131(player)) {
                            execStep692(instance, obj, player, obj3);
                        }
                    }
                } else {
                    ContainerScreen obj5 = (ContainerScreen)obj4;
                    AbstractContainerMenu menu = obj5.getMenu();
                    ChestMenu chestMenu = (ChestMenu)menu;
                    if (evalCheck296(instance)) {
                        if (!evalCheck131(player)) {
                            return;
                        }

                        if (chestMenu.getRowCount() == 6) {
                            return;
                        }

                        String string = obj5.getTitle().getString();
                        Object modeValue = ((ChestStealerModule)instance).modeSetting.getValue();
                        if ("Warden".equals(modeValue) && !string.contains("Сундук")) {
                            return;
                        }

                        Object modeValue2 = ((ChestStealerModule)instance).modeSetting.getValue();
                        if ("Danj".equals(modeValue2) && !string.contains("Бочка")) {
                            return;
                        }
                    }

                    long obj6 = ((ChestStealerModule)instance).stamp194;
                    if (Long.compare(obj3, obj6) >= 0) {
                        execStep88(instance, obj, player, chestMenu, obj3);
                    }
                }
            }
        }
    }

    public static void execStep88(Object obj, Object obj2, Object obj3, Object obj4, long l) {
        Object obj5 = obj;
        Object obj6 = obj4;
        int i = ((ChestMenu)obj4).getRowCount() * 9;
        boolean flag = true;

        for (int i2 = 0; i2 < i; i2++) {
            ItemStack item = ((ChestMenu)obj6).getSlot(i2).getItem();
            if (!item.isEmpty()) {
                flag = false;
                if (!evalCheck296(obj5) || evalCheck391(item)) {
                    MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                    int containerId = ((ChestMenu)obj6).containerId;
                    ContainerInput quickMove = ContainerInput.QUICK_MOVE;
                    gameMode.handleContainerInput(containerId, i2, 0, quickMove, (Player)obj3);
                    Object delayValue = ((ChestStealerModule)obj5).delaySetting.getValue();
                    long l2 = ((Integer)delayValue).intValue();
                    long l3 = l + l2;
                    Object delayValue2 = ((ChestStealerModule)obj5).delaySetting.getValue();
                    int i3 = (Integer)delayValue2;
                    int i4;
                    if (i3 > 0) {
                        i4 = ThreadLocalRandom.current().nextInt(0, 25);
                    } else {
                        i4 = 0;
                    }

                    long obj7 = i4;
                    long l4 = l3 + obj7;
                    ((ChestStealerModule)obj5).stamp194 = l4;
                    return;
                }
            }
        }

        if (!flag) {
            Object closeWhenEmptyValue = ((ChestStealerModule)obj5).closeWhenEmptySetting.getValue();
            if (!(Boolean)closeWhenEmptyValue) {
                return;
            }
        }

        ((LocalPlayer)obj3).closeContainer();
        Object autoEcValue = ((ChestStealerModule)obj5).autoEcSetting.getValue();
        if ((Boolean)autoEcValue && ((Minecraft)obj2).getConnection() != null) {
            ((Minecraft)obj2).getConnection().sendCommand("ec");
            ((ChestStealerModule)obj5).count746 = 1;
            ((ChestStealerModule)obj5).stamp196 = l;
        }
    }

    public static boolean evalCheck131(Object obj) {
        double obj2 = Math.abs(Math.abs(((LocalPlayer)obj).getX()) - 2000.0);
        int i = obj2 != 150.0 ? (!Double.isNaN(obj2) && !Double.isNaN(150.0) ? Double.compare(obj2, 150.0) : 1) : 0;
        if (i > 0) {
            return false;
        }

        double obj3 = Math.abs(Math.abs(((LocalPlayer)obj).getZ()) - 2000.0);
        int i2 = obj3 != 150.0 ? (!Double.isNaN(obj3) && !Double.isNaN(150.0) ? Double.compare(obj3, 150.0) : 1) : 0;
        return i2 <= 0;
    }

    public static boolean evalCheck296(Object obj) {
        Object modeValue = ((ChestStealerModule)obj).modeSetting.getValue();
        boolean flag = "Normal".equals(modeValue);
        return !flag;
    }

    public static void execStep692(Object obj, Object obj2, Object obj3, long l) {
        Object obj4 = resolveObject506(obj, obj2, obj3);
        if (obj4 != null) {
            Vec3 obj5 = Vec3.atCenterOf((Vec3i)obj4);
            Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
            Vec3 vec = obj5.subtract(eyePosition);
            double z = vec.z;
            double x = vec.x;
            float f = (float)Math.toDegrees(Math.atan2(z, x)) - 90.0F;
            double y = vec.y;
            double x2 = vec.x;
            double z2 = vec.z;
            double d = Math.hypot(x2, z2);
            float f2 = (float)(-Math.toDegrees(Math.atan2(y, d)));
            RotationController.setRotation((LocalPlayer)obj3, f, f2, 2);
            long l2 = ((ChestStealerModule)obj).stamp195;
            if (Long.compare(l, l2) >= 0 && RotationController.check282((LocalPlayer)obj3)) {
                double obj6 = ((LocalPlayer)obj3).distanceToSqr(obj5);
                int i = obj6 != 16.0 ? (!Double.isNaN(obj6) && !Double.isNaN(16.0) ? Double.compare(obj6, 16.0) : -1) : 0;
                if (i <= 0) {
                    MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                    InteractionHand mainHand = InteractionHand.MAIN_HAND;
                    Direction up = Direction.UP;
                    BlockHitResult blockHitResult = new BlockHitResult(obj5, up, (BlockPos)obj4, false);
                    gameMode.useItemOn((LocalPlayer)obj3, mainHand, blockHitResult);
                    InteractionHand mainHand2 = InteractionHand.MAIN_HAND;
                    SwingAnimation attackAnimation = ((LocalPlayer)obj3).getMainHandItem().getAttackAnimation();
                    ((LocalPlayer)obj3).swing(mainHand2, attackAnimation, false);
                    ((ChestStealerModule)obj).tracked25.add(obj4);
                    long l3 = l + 200L;
                    ((ChestStealerModule)obj).stamp195 = l3;
                    return;
                }
            }
        }
    }

    public static void execStep790(Object obj, Object obj2, Object obj3, long l) {
        if (((ChestStealerModule)obj).count746 == 1) {
            boolean obj4 = ((Minecraft)obj2).gui.screen() instanceof ContainerScreen;
            if (obj4) {
                ((ChestStealerModule)obj).count746 = 2;
                long l2 = l + 130L;
                ((ChestStealerModule)obj).stamp196 = l2;
            } else {
                long obj5 = ((ChestStealerModule)obj).stamp196;
                if (Long.compare(l - obj5, 5000L) > 0) {
                    ((ChestStealerModule)obj).count746 = 0;
                }
            }
        } else {
            Screen obj6 = ((Minecraft)obj2).gui.screen();
            boolean flag = obj6 instanceof ContainerScreen;
            if (flag) {
                ContainerScreen obj7 = (ContainerScreen)obj6;
                long l3 = ((ChestStealerModule)obj).stamp196;
                if (Long.compare(l, l3) >= 0) {
                    AbstractContainerMenu menu = obj7.getMenu();
                    ChestMenu chestMenu = (ChestMenu)menu;
                    int i = chestMenu.getRowCount() * 9;

                    while (true) {
                        int obj8 = chestMenu.slots.size();
                        if (i >= obj8) {
                            ((LocalPlayer)obj3).closeContainer();
                            ((ChestStealerModule)obj).count746 = 0;
                            return;
                        }

                        ItemStack item = chestMenu.getSlot(i).getItem();
                        if (!item.isEmpty() && evalCheck391(item)) {
                            MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                            int containerId = chestMenu.containerId;
                            ContainerInput quickMove = ContainerInput.QUICK_MOVE;
                            gameMode.handleContainerInput(containerId, i, 0, quickMove, (Player)obj3);
                            long l4 = l + 120L;
                            long l5 = ThreadLocalRandom.current().nextInt(0, 30);
                            long l6 = l4 + l5;
                            ((ChestStealerModule)obj).stamp196 = l6;
                            return;
                        }

                        i++;
                    }
                }
            } else {
                ((ChestStealerModule)obj).count746 = 0;
            }
        }
    }

    public static Object resolveObject506(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        BlockPos pos = ((LocalPlayer)obj3).blockPosition();
        BlockPos pos2 = null;
        double d = 36.0;
        Object modeValue = ((ChestStealerModule)obj).modeSetting.getValue();
        boolean flag = "Warden".equals(modeValue);
        BlockPos pos3 = pos.offset(-6, -6, -6);
        BlockPos pos4 = pos.offset(6, 6, 6);

        for (Object obj7 : BlockPos.betweenClosed(pos3, pos4)) {
            BlockPos obj8;
            boolean flag2;
            obj8 = (BlockPos)obj7;
            Block block = ((Minecraft)obj5).level.getBlockState(obj8).getBlock();
            label47:
            if (flag) {
                Block chest = Blocks.CHEST;
                if (block != chest) {
                    Block trappedChest = Blocks.TRAPPED_CHEST;
                    if (block != trappedChest) {
                        flag2 = false;
                        break label47;
                    }
                }

                flag2 = true;
            } else {
                Block barrel = Blocks.BARREL;
                flag2 = block == barrel;
            }

            if (flag2 && !((ChestStealerModule)obj4).tracked25.contains(obj8)) {
                Vec3 obj9 = Vec3.atCenterOf(obj8);
                Vec3 vec = ((LocalPlayer)obj6).position();
                double d2 = obj9.distanceToSqr(vec);
                int i = d2 != d ? (!Double.isNaN(d2) && !Double.isNaN(d) ? Double.compare(d2, d) : 1) : 0;
                if (i < 0 && !evalCheck38(obj5, obj8)) {
                    d = d2;
                    pos2 = obj8.immutable();
                }
            }
        }

        return pos2;
    }

    public static boolean evalCheck391(Object obj) {
        String string = ((ItemStack)obj).getHoverName().getString();
        Item arrow = Items.ARROW;
        if (((ItemStack)obj).is(arrow)) {
            return false;
        }

        if (string.contains("Стрела")) {
            return false;
        }

        if (string.contains("Хлопушка")) {
            return false;
        }

        if (string.contains("★")) {
            return true;
        }

        Object obj2 = state300;
        Item item = ((ItemStack)obj).getItem();
        return ((Set)obj2).contains(item);
    }

    public static boolean evalCheck38(Object obj, Object obj2) {
        ClientLevel level = ((Minecraft)obj).level;
        Class<ArmorStand> clazz = ArmorStand.class;
        AABB box = new AABB((BlockPos)obj2).inflate(0.0, 2.0, 0.0);
        Predicate pred = resolvePredicate128();

        for (Object obj3 : level.getEntitiesOfClass(clazz, box, pred)) {
            ArmorStand obj4 = (ArmorStand)obj3;
            if (obj4.hasCustomName() && obj4.getCustomName() != null) {
                String string = obj4.getCustomName().getString();
                if (string.matches(".*\\d.*") || string.contains(":")) {
                    return true;
                }
            }
        }

        return false;
    }

    public static BooleanSupplier makeReturn290(ChestStealerModule chestStealerModule) {
        return () -> ChestStealerModule.readValue546(chestStealerModule);
    }

    public static boolean readValue546(ChestStealerModule chestStealerModule) {
        return chestStealerModule.lmb_new_0();
    }

    public static boolean readValue547(ArmorStand armorStand) {
        return lmb_hasTimer_0(armorStand);
    }

    static {
        Item[] obj = new Item[28];
        Item splashPotion = Items.SPLASH_POTION;
        obj[0] = splashPotion;
        Item dragonHead = Items.DRAGON_HEAD;
        obj[1] = dragonHead;
        Item villagerSpawnEgg = Items.VILLAGER_SPAWN_EGG;
        obj[2] = villagerSpawnEgg;
        Item zombieVillagerSpawnEgg = Items.ZOMBIE_VILLAGER_SPAWN_EGG;
        obj[3] = zombieVillagerSpawnEgg;
        Item diamond = Items.DIAMOND;
        obj[4] = diamond;
        Item netheriteScrap = Items.NETHERITE_SCRAP;
        obj[5] = netheriteScrap;
        Item netheriteIngot = Items.NETHERITE_INGOT;
        obj[6] = netheriteIngot;
        Item netheriteUpgradeSmithingTemplate = Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE;
        obj[7] = netheriteUpgradeSmithingTemplate;
        Item enchantedGoldenApple = Items.ENCHANTED_GOLDEN_APPLE;
        obj[8] = enchantedGoldenApple;
        Item emeraldOre = Items.EMERALD_ORE;
        obj[9] = emeraldOre;
        Item enderEye = Items.ENDER_EYE;
        obj[10] = enderEye;
        Item tnt = Items.TNT;
        obj[11] = tnt;
        Item netherStar = Items.NETHER_STAR;
        obj[12] = netherStar;
        Item goldenApple = Items.GOLDEN_APPLE;
        obj[13] = goldenApple;
        Item witherSkeletonSkull = Items.WITHER_SKELETON_SKULL;
        obj[14] = witherSkeletonSkull;
        Item diamondBlock = Items.DIAMOND_BLOCK;
        obj[15] = diamondBlock;
        Item netheriteSword = Items.NETHERITE_SWORD;
        obj[16] = netheriteSword;
        Item netheriteHelmet = Items.NETHERITE_HELMET;
        obj[17] = netheriteHelmet;
        Item netheriteLeggings = Items.NETHERITE_LEGGINGS;
        obj[18] = netheriteLeggings;
        Item netheriteChestplate = Items.NETHERITE_CHESTPLATE;
        obj[19] = netheriteChestplate;
        Item netheriteBoots = Items.NETHERITE_BOOTS;
        obj[20] = netheriteBoots;
        Item tripwireHook = Items.TRIPWIRE_HOOK;
        obj[21] = tripwireHook;
        Item beacon = Items.BEACON;
        obj[22] = beacon;
        Item snowball = Items.SNOWBALL;
        obj[23] = snowball;
        Item ironNugget = Items.IRON_NUGGET;
        obj[24] = ironNugget;
        Item totemOfUndying = Items.TOTEM_OF_UNDYING;
        obj[25] = totemOfUndying;
        Item elytra = Items.ELYTRA;
        obj[26] = elytra;
        Item reinforcedDeepslate = Items.REINFORCED_DEEPSLATE;
        obj[27] = reinforcedDeepslate;
        Set set = Set.of(obj);
        state300 = set;
    }

}
