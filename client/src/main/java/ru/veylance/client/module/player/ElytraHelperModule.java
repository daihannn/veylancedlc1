package ru.veylance.client.module.player;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.combat.killaura.InteractionRotationState;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.util.InventoryTransactions;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.SliderSetting;

import java.lang.reflect.Array;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3x2fStack;

public final class ElytraHelperModule extends ClientModule {
    private static final int count1038 = 6;
    private static final Item[] itemArray3;
    private final KeyBindSetting swapBindSetting;
    private final KeyBindSetting fireworkBindSetting;
    private final BooleanSetting autoFlySetting;
    private final BooleanSetting chestplateInPvPSetting;
    private final BooleanSetting elytraUnderCrosshairSetting;
    private final BooleanSetting boostOnFlySetting;
    private final SliderSetting flySpeedSetting;
    private final Set tracked30;
    private Item item17;
    private long stamp377;
    private int count1039;
    private boolean enabled418;
    private static final long stamp378 = 700L;
    private static final int count1040 = 50;
    private static final int count1041 = 100;
    private long stamp379;

    public ElytraHelperModule() {
        super("elytrahelper", "ElytraHelper", ModuleCategory.PLAYER, "hud-boot", 0.0F, false);
        this.swapBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("swapbind", "Swap bind"));
        this.fireworkBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("fireworkbind", "Firework bind"));
        this.autoFlySetting = (BooleanSetting)this.addSetting(new BooleanSetting("autofly", "Auto /fly", false));
        this.chestplateInPvPSetting = (BooleanSetting)this.addSetting(new BooleanSetting("autopvpswap", "Chestplate in PvP", false));
        this.elytraUnderCrosshairSetting = (BooleanSetting)this.addSetting(new BooleanSetting("elytraicon", "Elytra under crosshair", false));
        this.boostOnFlySetting = (BooleanSetting)this.addSetting(new BooleanSetting("flyboost", "Boost on /fly", false));
        this.flySpeedSetting = (SliderSetting)this.addSetting(new SliderSetting("flyspeed", "Fly speed", 100, 700, 5, 700, "BPS", 10));
        this.tracked30 = new HashSet();
        this.item17 = Items.AIR;
        this.count1039 = -1;
        SliderSetting flySpeedSetting = this.flySpeedSetting;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier66(this);
        flySpeedSetting.setVisibility(booleanSupplier);
    }

    public static ElytraHelperModule active() {
        return (ElytraHelperModule)activeImpl();
    }

    public void update158(Minecraft var1_arg, int i, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (i2 == 0) {
            Set obj3 = ((ElytraHelperModule)obj).tracked30;
            Integer i3 = i;
            obj3.remove(i3);
        } else if (i2 == 1 && KeybindNames.isValidBind(i)) {
            Set obj4 = ((ElytraHelperModule)obj).tracked30;
            Integer i4 = i;
            if (obj4.add(i4) && ((ElytraHelperModule)obj).isEnabled()) {
                LocalPlayer player = ((Minecraft)obj2).player;
                if (player != null && ((Minecraft)obj2).gui.screen() == null) {
                    int keyCode = ((ElytraHelperModule)obj).swapBindSetting.getKeyCode();
                    if (i == keyCode) {
                        execStep936(obj, obj2, player);
                    } else {
                        int keyCode2 = ((ElytraHelperModule)obj).fireworkBindSetting.getKeyCode();
                        if (i == keyCode2 && !player.onGround()) {
                            ((ElytraHelperModule)obj).enabled418 = true;
                            long l = System.currentTimeMillis() + 700L;
                            ((ElytraHelperModule)obj).stamp379 = l;
                        }
                    }

                    return;
                }

                return;
            }
        }
        }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public void beforeActions(Minecraft var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        LocalPlayer player = ((Minecraft)obj).player;
        if (player == null || ((Minecraft)obj).gameMode == null) {
            ((ElytraHelperModule)instance).count1039 = -1;
            ((ElytraHelperModule)instance).enabled418 = false;
        } else if (!InteractionRotationState.hasMatch21()) {
            if (((ElytraHelperModule)instance).count1039 >= 0) {
                Inventory inventory = player.getInventory();
                int i = ((ElytraHelperModule)instance).count1039;
                inventory.setSelectedSlot(i);
                ((ElytraHelperModule)instance).count1039 = -1;
            }

            if (((ElytraHelperModule)instance).enabled418) {
                long obj2 = System.currentTimeMillis();
                long l = ((ElytraHelperModule)instance).stamp379;
                if (Long.compare(obj2, l) > 0 || player.onGround()) {
                    ((ElytraHelperModule)instance).enabled418 = false;
                } else if (player.isFallFlying()) {
                    ((ElytraHelperModule)instance).enabled418 = false;
                    ItemStack offhandItem = player.getOffhandItem();
                    Item fireworkRocket = Items.FIREWORK_ROCKET;
                    if (offhandItem.is(fireworkRocket)) {
                        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
                        InteractionHand offHand = InteractionHand.OFF_HAND;
                        gameMode.useItem(player, offHand);
                    } else {
                        Item fireworkRocket2 = Items.FIREWORK_ROCKET;
                        int i2 = calcNum63(player, fireworkRocket2);
                        if (i2 < 0) {
                            MutableComponent obj3 = Component.literal("§cФейерверк не найден");
                            player.sendOverlayMessage(obj3);
                        } else {
                            int selectedSlot = player.getInventory().getSelectedSlot();
                            if (i2 < 9) {
                                player.getInventory().setSelectedSlot(i2);
                                MultiPlayerGameMode gameMode2 = ((Minecraft)obj).gameMode;
                                InteractionHand mainHand = InteractionHand.MAIN_HAND;
                                gameMode2.useItem(player, mainHand);
                                if (i2 != selectedSlot) {
                                    ((ElytraHelperModule)instance).count1039 = selectedSlot;
                                }
                            } else {
                                ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
                                Class<ClickActionModule> clazz = ClickActionModule.class;
                                ClickActionModule clickActionModule = (ClickActionModule)instance2.getByClass(clazz);
                                if (clickActionModule != null) {
                                    Item fireworkRocket3 = Items.FIREWORK_ROCKET;
                                    BooleanSupplier booleanSupplier = resolveBooleanSupplier31((ElytraHelperModule)instance);
                                    if (!ClickActionModule.runStep271(clickActionModule, obj, fireworkRocket3, booleanSupplier, 0, 50, 100)) {
                                        ((ElytraHelperModule)instance).enabled418 = true;
                                    }
                                } else {
                                    Runnable obj4 = resolveRunnable64((Minecraft)obj, i2, selectedSlot);
                                    Runnable task = resolveRunnable171((Minecraft)obj, player);
                                    ModuleRegistry instance3 = ModuleRegistry.INSTANCE;
                                    Class<InventoryMoveModule> clazz2 = InventoryMoveModule.class;
                                    InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance3.getByClass(clazz2);
                                    if (inventoryMoveModule != null) {
                                        if (!InventoryMoveModule.runStep143(inventoryMoveModule, obj, obj4, task, obj4) && !player.onGround()) {
                                            ((ElytraHelperModule)instance).enabled418 = true;
                                        }
                                    } else {
                                        obj4.run();
                                        task.run();
                                        obj4.run();
                                        if (((Minecraft)obj).getConnection() != null) {
                                            ClientPacketListener connection = ((Minecraft)obj).getConnection();
                                            ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(0);
                                            connection.send(serverboundContainerClosePacket);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }

    public Vec3 resolveVec314(LocalPlayer var1_arg, Vec3 var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object boostOnFlyValue = ((ElytraHelperModule)obj).boostOnFlySetting.getValue();
        if ((Boolean)boostOnFlyValue && ((LocalPlayer)obj2).getAbilities().flying && !((LocalPlayer)obj2).isPassenger() && !((LocalPlayer)obj2).isSpectator()) {
            EquipmentSlot chest = EquipmentSlot.CHEST;
            ItemStack itemBySlot = ((LocalPlayer)obj2).getItemBySlot(chest);
            Item elytra = Items.ELYTRA;
            if (itemBySlot.is(elytra)) {
                Vec3 deltaMovement = ((LocalPlayer)obj2).getDeltaMovement();
                Vec2 moveVector = ((LocalPlayer)obj2).input.getMoveVector();
                float f = moveVector.lengthSquared();
                int i = f != 1.0E-4F ? (!Float.isNaN(f) && !Float.isNaN(1.0E-4F) ? Float.compare(f, 1.0E-4F) : -1) : 0;
                double d;
                if (i > 0) {
                    Object flySpeedValue = ((ElytraHelperModule)obj).flySpeedSetting.getValue();
                    d = ((Integer)flySpeedValue).intValue() / 10.0 / 20.0;
                } else {
                    d = 0.0;
                }

                float yRot = ((LocalPlayer)obj2).getYRot();
                float x = moveVector.x;
                float y = moveVector.y;
                Object horizontalResult = horizontalImpl(yRot, x, y, d);
                double x2 = ((Vec3)horizontalResult).x;
                double y2 = deltaMovement.y;
                double z = ((Vec3)horizontalResult).z;
                ((LocalPlayer)obj2).setDeltaMovement(x2, y2, z);
                double x3 = ((Vec3)horizontalResult).x;
                double y3 = ((Vec3)obj3).y;
                double z2 = ((Vec3)horizontalResult).z;
                return (Vec3)(new Vec3(x3, y3, z2));
            }
        }

        return (Vec3)(obj3);
        }

    public static Vec3 horizontal(float f, float f2, float f3, double d) {
        return (Vec3)horizontalImpl(f, f2, f3, d);
    }

    public static void render164(GuiGraphicsExtractor var0_arg) {
        Object obj = var0_arg;
        Object activeResult = activeImpl();
        Minecraft minecraft = Minecraft.getInstance();
        if (activeResult != null) {
            Object elytraUnderCrosshairValue = ((ElytraHelperModule)activeResult).elytraUnderCrosshairSetting.getValue();
            if ((Boolean)elytraUnderCrosshairValue && minecraft.player != null) {
                LocalPlayer player = minecraft.player;
                EquipmentSlot chest = EquipmentSlot.CHEST;
                ItemStack itemBySlot = player.getItemBySlot(chest);
                Item elytra = Items.ELYTRA;
                if (itemBySlot.is(elytra)) {
                    ((GuiGraphicsExtractor)obj).pose().pushMatrix();
                    Matrix3x2fStack matrix3x2fStack = ((GuiGraphicsExtractor)obj).pose();
                    float f = ((GuiGraphicsExtractor)obj).guiWidth() / 2.0F;
                    float f2 = ((GuiGraphicsExtractor)obj).guiHeight() / 2.0F + 16.0F;
                    matrix3x2fStack.translate(f, f2);
                    ((GuiGraphicsExtractor)obj).pose().scale(0.78F, 0.78F);
                    Item elytra2 = Items.ELYTRA;
                    ItemStack itemStack = new ItemStack(elytra2);
                    ((GuiGraphicsExtractor)obj).item(itemStack, -8, -8);
                    ((GuiGraphicsExtractor)obj).pose().popMatrix();
                    return;
                }
            }
        }
        }

    private static void lmb_swapChest_0(LocalPlayer var0_arg, int i, Minecraft var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        int selectedSlot = ((LocalPlayer)obj).getInventory().getSelectedSlot();
        if (i < 9) {
            ContainerInput swap = ContainerInput.SWAP;
            InventoryTransactions.click((Minecraft)obj2, 6, i, swap);
        } else {
            ContainerInput swap2 = ContainerInput.SWAP;
            InventoryTransactions.click((Minecraft)obj2, i, selectedSlot, swap2);
            ContainerInput swap3 = ContainerInput.SWAP;
            InventoryTransactions.click((Minecraft)obj2, 6, selectedSlot, swap3);
            ContainerInput swap4 = ContainerInput.SWAP;
            InventoryTransactions.click((Minecraft)obj2, i, selectedSlot, swap4);
        }
        }

    private static void lmb_beforeActions_1(Minecraft var0_arg, LocalPlayer var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        InteractionHand mainHand = InteractionHand.MAIN_HAND;
        gameMode.useItem((Player)obj2, mainHand);
        }

    private static void lmb_beforeActions_0(Minecraft var0_arg, int i, int i2) {
        Object obj = var0_arg;
        ContainerInput swap = ContainerInput.SWAP;
        InventoryTransactions.click((Minecraft)obj, i, i2, swap);
        }

    private boolean lmb_new_0() {
        Object obj = this;
        Object boostOnFlyValue = ((ElytraHelperModule)obj).boostOnFlySetting.getValue();
        return (Boolean)boostOnFlyValue;
        }

    private static BooleanSupplier resolveBooleanSupplier66(ElytraHelperModule elytraHelperModule) {
        return makeReturn505(elytraHelperModule);
    }

    private static BooleanSupplier resolveBooleanSupplier31(ElytraHelperModule elytraHelperModule) {
        return makeReturn506(elytraHelperModule);
    }

    private static Runnable resolveRunnable64(Minecraft mc, int i, int i2) {
        return makeReturn507(mc, i, i2);
    }

    private static Runnable resolveRunnable171(Minecraft mc, LocalPlayer player) {
        return makeReturn508(mc, player);
    }

    private static Runnable resolveRunnable84(LocalPlayer player, int i, Minecraft mc) {
        return makeReturn509(player, i, mc);
    }

    public static Object activeImpl() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        ElytraHelperModule elytraHelperModule;
        if (instance == null) {
            elytraHelperModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<ElytraHelperModule> clazz = ElytraHelperModule.class;
            elytraHelperModule = (ElytraHelperModule)instance2.getByClass(clazz);
        }

        return elytraHelperModule != null && elytraHelperModule.isEnabled() ? elytraHelperModule : null;
    }

    public static Object horizontalImpl(float f, float f2, float f3, double d) {
        float obj = f2 * f2;
        float f4 = f3 * f3;
        double d2 = Math.sqrt(obj + f4);
        int i = d != 0.0 ? (!Double.isNaN(d) && !Double.isNaN(0.0) ? Double.compare(d, 0.0) : 1) : 0;
        if (i > 0) {
            int obj2 = d2 != 1.0E-4 ? (!Double.isNaN(d2) && !Double.isNaN(1.0E-4) ? Double.compare(d2, 1.0E-4) : 1) : 0;
            if (obj2 >= 0) {
                double obj3 = f2 / d2;
                double d3 = f3 / d2;
                float f5 = (float) (Math.PI / 180.0);
                float f6 = f * f5;
                double d4 = Mth.sin(f6);
                double d5 = Mth.cos(f6);
                double d6 = obj3 * d5;
                double d7 = d3 * d4;
                double d8 = d6 - d7;
                double d9 = d3 * d5;
                double d10 = obj3 * d4;
                double d11 = d9 + d10;
                double d12 = Math.hypot(d8, d11);
                double d13 = d / d12;
                double d14 = d8 * d13;
                double d15 = d11 * d13;
                return new Vec3(d14, 0.0, d15);
            }
        }

        return Vec3.ZERO;
    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && ((Minecraft)obj).gameMode != null) {
            EquipmentSlot chest = EquipmentSlot.CHEST;
            Item item = player.getItemBySlot(chest).getItem();
            Item elytra = Items.ELYTRA;
            if (item == elytra) {
                Item obj2 = ((ElytraHelperModule)instance).item17;
                Item elytra2 = Items.ELYTRA;
                if (obj2 != elytra2) {
                    Object autoFlyValue = ((ElytraHelperModule)instance).autoFlySetting.getValue();
                    if ((Boolean)autoFlyValue) {
                        long obj3 = System.currentTimeMillis() + 400L;
                        ((ElytraHelperModule)instance).stamp377 = obj3;
                    }
                }
            }

            ((ElytraHelperModule)instance).item17 = item;
            if (Long.compare(((ElytraHelperModule)instance).stamp377, 0L) != 0) {
                long obj4 = System.currentTimeMillis();
                long l = ((ElytraHelperModule)instance).stamp377;
                if (Long.compare(obj4, l) >= 0) {
                    ((ElytraHelperModule)instance).stamp377 = 0L;
                    if (((Minecraft)obj).getConnection() != null) {
                        ((Minecraft)obj).getConnection().sendCommand("fly");
                    }
                }
            }

            Object chestplateInPvPValue = ((ElytraHelperModule)instance).chestplateInPvPSetting.getValue();
            if ((Boolean)chestplateInPvPValue) {
                Item elytra3 = Items.ELYTRA;
                if (item == elytra3 && ((Minecraft)obj).gui.screen() == null && FriendsManager.evalCheck321(instance, obj, player)) {
                    execStep936(instance, obj, player);
                }
            }
        }
    }

    public static int calcNum63(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        for (int i = 0; i < 36; i++) {
            if (((LocalPlayer)obj3).getInventory().getItem(i).is((Item)obj4)) {
                return i;
            }
        }

        return -1;
    }

    public static void execStep936(Object obj, Object obj2, Object obj3) {
        EquipmentSlot chest = EquipmentSlot.CHEST;
        ItemStack itemBySlot = ((LocalPlayer)obj3).getItemBySlot(chest);
        Item elytra = Items.ELYTRA;
        boolean flag = itemBySlot.is(elytra);
        int i;
        if (flag) {
            i = calcNum144(obj3);
        } else {
            Item elytra2 = Items.ELYTRA;
            i = calcNum63(obj3, elytra2);
        }

        if (i >= 0) {
            Runnable obj4 = resolveRunnable84((LocalPlayer)obj3, i, (Minecraft)obj2);
            InventoryTransactions.run((Minecraft)obj2, obj4);
            if (!flag) {
                Object autoFlyValue = ((ElytraHelperModule)obj).autoFlySetting.getValue();
                if ((Boolean)autoFlyValue) {
                    long obj5 = System.currentTimeMillis() + 400L;
                    ((ElytraHelperModule)obj).stamp377 = obj5;
                }
            }
        }
    }

    public static int calcNum144(Object obj) {
        Object obj2 = obj;
        Item[] itemArr = itemArray3;
        int length = Array.getLength(itemArr);

        for (int i = 0; i < length; i++) {
            Object obj3 = itemArr[i];
            int i2 = calcNum63(obj2, obj3);
            if (i2 >= 0) {
                return i2;
            }
        }

        return -1;

    }

    public static BooleanSupplier makeReturn505(ElytraHelperModule elytraHelperModule) {
        return () -> ElytraHelperModule.readValue1146(elytraHelperModule);
    }

    public static BooleanSupplier makeReturn506(ElytraHelperModule elytraHelperModule) {
        return () -> elytraHelperModule.isEnabled();
    }

    public static Runnable makeReturn507(Minecraft mc, int i, int i2) {
        return () -> { ElytraHelperModule.writeValue871(mc, i, i2); };
    }

    public static Runnable makeReturn508(Minecraft mc, LocalPlayer player) {
        return () -> { ElytraHelperModule.writeValue872(mc, player); };
    }

    public static Runnable makeReturn509(LocalPlayer player, int i, Minecraft mc) {
        return () -> { ElytraHelperModule.writeValue873(player, i, mc); };
    }

    public static boolean readValue1146(ElytraHelperModule elytraHelperModule) {
        return elytraHelperModule.lmb_new_0();
    }

    public static void writeValue871(Minecraft mc, int i, int i2) {
        lmb_beforeActions_0(mc, i, i2);
    }

    public static void writeValue872(Minecraft mc, LocalPlayer player) {
        lmb_beforeActions_1(mc, player);
    }

    public static void writeValue873(LocalPlayer player, int i, Minecraft mc) {
        lmb_swapChest_0(player, i, mc);
    }

    static {
        Item[] obj = new Item[6];
        Item netheriteChestplate = Items.NETHERITE_CHESTPLATE;
        obj[0] = netheriteChestplate;
        Item diamondChestplate = Items.DIAMOND_CHESTPLATE;
        obj[1] = diamondChestplate;
        Item chainmailChestplate = Items.CHAINMAIL_CHESTPLATE;
        obj[2] = chainmailChestplate;
        Item goldenChestplate = Items.GOLDEN_CHESTPLATE;
        obj[3] = goldenChestplate;
        Item ironChestplate = Items.IRON_CHESTPLATE;
        obj[4] = ironChestplate;
        Item leatherChestplate = Items.LEATHER_CHESTPLATE;
        obj[5] = leatherChestplate;
        itemArray3 = obj;
    }

}
