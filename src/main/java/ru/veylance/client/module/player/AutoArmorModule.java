package ru.veylance.client.module.player;
import ru.veylance.client.util.ArmorSlotSwitch;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.InventoryTransactions;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.SliderSetting;

import java.lang.reflect.Array;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AutoArmorModule extends ClientModule {
    private final BooleanSetting replaceBeforeBreakingSetting;
    private final SliderSetting durabilityLeftSetting;
    private final SliderSetting delaySetting;
    private int count989;

    public AutoArmorModule() {
        super("autoarmor", "AutoArmor", ModuleCategory.PLAYER, "hud-boot", 0.0F, false);
        this.replaceBeforeBreakingSetting = (BooleanSetting)this.addSetting(new BooleanSetting("replace", "Replace before breaking", true));
        this.durabilityLeftSetting = (SliderSetting)this.addSetting(new SliderSetting("durability", "Durability left", 1, 15, 1, 2, "%"));
        this.delaySetting = (SliderSetting)this.addSetting(new SliderSetting("delay", "Delay", 1, 10, 1, 2, "ticks"));
        this.count989 = -100;
        SliderSetting durabilityLeftSetting = this.durabilityLeftSetting;
        BooleanSetting replaceBeforeBreakingSetting = this.replaceBeforeBreakingSetting;
        Objects.requireNonNull(replaceBeforeBreakingSetting);
        BooleanSupplier booleanSupplier = resolveBooleanSupplier78(replaceBeforeBreakingSetting);
        durabilityLeftSetting.setVisibility(booleanSupplier);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    private static void lmb_trySlot_1(int i, Minecraft var1_arg, int i2, int i3) {
        Object obj = var1_arg;
        if (i < 9) {
            ContainerInput swap = ContainerInput.SWAP;
            InventoryTransactions.click((Minecraft)obj, i2, i, swap);
        } else {
            ContainerInput swap2 = ContainerInput.SWAP;
            InventoryTransactions.click((Minecraft)obj, i, i3, swap2);
            ContainerInput swap3 = ContainerInput.SWAP;
            InventoryTransactions.click((Minecraft)obj, i2, i3, swap3);
            ContainerInput swap4 = ContainerInput.SWAP;
            InventoryTransactions.click((Minecraft)obj, i, i3, swap4);
        }
        }

    private int lmb_trySlot_0(EquipmentSlot var1_arg, ItemStack var2_arg, ItemStack var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        return runStep197(obj, obj2, obj4, obj3);
        }

    private static BooleanSupplier resolveBooleanSupplier78(BooleanSetting booleanSetting) {
        return makeReturn436(booleanSetting);
    }

    private static ToIntFunction resolveToIntFunction20(AutoArmorModule autoArmorModule, EquipmentSlot equipmentSlot, ItemStack stack) {
        return makeReturn437(autoArmorModule, equipmentSlot, stack);
    }

    private static Runnable resolveRunnable184(int i, Minecraft mc, int i2, int i3) {
        return makeReturn438(i, mc, i2, i3);
    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && ((Minecraft)obj).gameMode != null && ((Minecraft)obj).gui.screen() == null && !KTLeaveModule.check261()) {
            int tickCount = player.tickCount;
            int i = ((AutoArmorModule)instance).count989;
            int i2 = tickCount - i;
            Object delayValue = ((AutoArmorModule)instance).delaySetting.getValue();
            int i3 = (Integer)delayValue;
            if (i2 >= i3) {
                AbstractContainerMenu containerMenu = player.containerMenu;
                InventoryMenu inventoryMenu = player.inventoryMenu;
                if (containerMenu == inventoryMenu && player.inventoryMenu.getCarried().isEmpty()) {
                    EquipmentSlot head = EquipmentSlot.HEAD;
                    if (!evalCheck11(instance, obj, player, head, 5)) {
                        EquipmentSlot chest = EquipmentSlot.CHEST;
                        if (!evalCheck11(instance, obj, player, chest, 6)) {
                            EquipmentSlot legs = EquipmentSlot.LEGS;
                            if (!evalCheck11(instance, obj, player, legs, 7)) {
                                EquipmentSlot feet = EquipmentSlot.FEET;
                                evalCheck11(instance, obj, player, feet, 8);
                            }
                        }
                    }
                }
            }
        }
    }

    public static boolean evalCheck11(Object obj, Object obj2, Object obj3, Object obj4, int i) {
        ItemStack obj5;
        boolean flag2;
        boolean flag3;
        label38: {
            obj5 = ((LocalPlayer)obj3).getItemBySlot((EquipmentSlot)obj4);
            flag2 = obj5.isEmpty();
            if (!flag2) {
                Object replaceBeforeBreakingValue = ((AutoArmorModule)obj).replaceBeforeBreakingSetting.getValue();
                if ((Boolean)replaceBeforeBreakingValue && evalCheck205(obj, obj5)) {
                    flag3 = true;
                    break label38;
                }
            }

            flag3 = false;
        }

        if (!flag2 && !flag3) {
            return false;
        }

        EquipmentSlot chest = EquipmentSlot.CHEST;
        if (obj4 == chest) {
            Item elytra = Items.ELYTRA;
            if (obj5.is(elytra)) {
                return false;
            }
        }

        int obj6 = calcNum120(obj, obj3, obj4, obj5);
        if (obj6 < 0) {
            ToIntFunction obj7 = resolveToIntFunction20((AutoArmorModule)obj, (EquipmentSlot)obj4, obj5);
            boolean flag4 = InventoryTransactions.equipFromBundle((Minecraft)obj2, i, obj7);
            if (flag4) {
                int tickCount = ((LocalPlayer)obj3).tickCount;
                ((AutoArmorModule)obj).count989 = tickCount;
            }

            return flag4;
        } else {
            int selectedSlot = ((LocalPlayer)obj3).getInventory().getSelectedSlot();
            Runnable task = resolveRunnable184(obj6, (Minecraft)obj2, i, selectedSlot);
            boolean flag = InventoryTransactions.run((Minecraft)obj2, task);
            if (flag) {
                int tickCount2 = ((LocalPlayer)obj3).tickCount;
                ((AutoArmorModule)obj).count989 = tickCount2;
            }

            return flag;
        }
    }

    public static int runStep197(Object obj, Object obj2, Object obj3, Object obj4) {
        if (((ItemStack)obj3).isEmpty()) {
            return -1;
        }

        Item item = ((ItemStack)obj3).getItem();
        int i = calcNum161(obj2, item);
        if (i < 0) {
            return -1;
        }

        boolean damageableItem = ((ItemStack)obj3).isDamageableItem();
        int i5;
        if (damageableItem) {
            int maxDamage = ((ItemStack)obj3).getMaxDamage();
            int damageValue = ((ItemStack)obj3).getDamageValue();
            int i2 = maxDamage - damageValue;
            if (i2 <= 1) {
                return -1;
            }

            double obj5 = i2 * 100.0;
            int maxDamage2 = ((ItemStack)obj3).getMaxDamage();
            double d = Math.max(1, maxDamage2);
            int i3 = (int)(obj5 / d);
            int i4 = Math.min(99, i3);
            i5 = i + i4;
        } else {
            i5 = i + 100;
        }

        Item item2 = ((ItemStack)obj4).getItem();
        int i6 = calcNum161(obj2, item2);
        if (!((ItemStack)obj4).isEmpty()) {
            int obj6 = i5 / 100;
            int i7 = i6 / 100;
            if (obj6 < i7 && !evalCheck205(obj, obj4)) {
                i5 = -1;
            }
        }

        return i5;
    }

    public static boolean evalCheck205(Object obj, Object obj2) {
        if (((ItemStack)obj2).isDamageableItem() && ((ItemStack)obj2).getMaxDamage() > 0) {
            int maxDamage = ((ItemStack)obj2).getMaxDamage();
            int damageValue = ((ItemStack)obj2).getDamageValue();
            float f = (maxDamage - damageValue) * 100.0F;
            float maxDamage2 = ((ItemStack)obj2).getMaxDamage();
            float f2 = f / maxDamage2;
            Object durabilityLeftValue = ((AutoArmorModule)obj).durabilityLeftSetting.getValue();
            float f3 = ((Integer)durabilityLeftValue).intValue();
            int i = f2 != f3 ? (!Float.isNaN(f2) && !Float.isNaN(f3) ? Float.compare(f2, f3) : 1) : 0;
            return i <= 0;
        } else {
            return false;
        }
    }

    public static int calcNum120(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj;
        Object obj6 = obj2;
        Object obj7 = obj3;
        Object obj8 = obj4;
        int i = -1;
        int i2 = -1;

        for (int i3 = 0; i3 < 36; i3++) {
            ItemStack item = ((LocalPlayer)obj6).getInventory().getItem(i3);
            int i4 = runStep197(obj5, obj7, item, obj8);
            if (i4 > i2) {
                i2 = i4;
                i = i3;
            }
        }

        return i;
    }

    public static int calcNum161(Object obj, Object obj2) {
        Object obj3 = obj2;
        int[] slotCases = ArmorSlotSwitch.slotCases;
        int i = ((EquipmentSlot)obj).ordinal();
        int i2 = slotCases[i];
        Item[] itemArr;
        switch (i2) {
            case 1:
                itemArr = new Item[7];
                Item netheriteHelmet = Items.NETHERITE_HELMET;
                itemArr[0] = netheriteHelmet;
                Item diamondHelmet = Items.DIAMOND_HELMET;
                itemArr[1] = diamondHelmet;
                Item turtleHelmet = Items.TURTLE_HELMET;
                itemArr[2] = turtleHelmet;
                Item ironHelmet = Items.IRON_HELMET;
                itemArr[3] = ironHelmet;
                Item chainmailHelmet = Items.CHAINMAIL_HELMET;
                itemArr[4] = chainmailHelmet;
                Item goldenHelmet = Items.GOLDEN_HELMET;
                itemArr[5] = goldenHelmet;
                Item leatherHelmet = Items.LEATHER_HELMET;
                itemArr[6] = leatherHelmet;
                break;
            case 2:
                itemArr = new Item[6];
                Item netheriteChestplate = Items.NETHERITE_CHESTPLATE;
                itemArr[0] = netheriteChestplate;
                Item diamondChestplate = Items.DIAMOND_CHESTPLATE;
                itemArr[1] = diamondChestplate;
                Item ironChestplate = Items.IRON_CHESTPLATE;
                itemArr[2] = ironChestplate;
                Item chainmailChestplate = Items.CHAINMAIL_CHESTPLATE;
                itemArr[3] = chainmailChestplate;
                Item goldenChestplate = Items.GOLDEN_CHESTPLATE;
                itemArr[4] = goldenChestplate;
                Item leatherChestplate = Items.LEATHER_CHESTPLATE;
                itemArr[5] = leatherChestplate;
                break;
            case 3:
                itemArr = new Item[6];
                Item netheriteLeggings = Items.NETHERITE_LEGGINGS;
                itemArr[0] = netheriteLeggings;
                Item diamondLeggings = Items.DIAMOND_LEGGINGS;
                itemArr[1] = diamondLeggings;
                Item ironLeggings = Items.IRON_LEGGINGS;
                itemArr[2] = ironLeggings;
                Item chainmailLeggings = Items.CHAINMAIL_LEGGINGS;
                itemArr[3] = chainmailLeggings;
                Item goldenLeggings = Items.GOLDEN_LEGGINGS;
                itemArr[4] = goldenLeggings;
                Item leatherLeggings = Items.LEATHER_LEGGINGS;
                itemArr[5] = leatherLeggings;
                break;
            case 4:
                itemArr = new Item[6];
                Item netheriteBoots = Items.NETHERITE_BOOTS;
                itemArr[0] = netheriteBoots;
                Item diamondBoots = Items.DIAMOND_BOOTS;
                itemArr[1] = diamondBoots;
                Item ironBoots = Items.IRON_BOOTS;
                itemArr[2] = ironBoots;
                Item chainmailBoots = Items.CHAINMAIL_BOOTS;
                itemArr[3] = chainmailBoots;
                Item goldenBoots = Items.GOLDEN_BOOTS;
                itemArr[4] = goldenBoots;
                Item leatherBoots = Items.LEATHER_BOOTS;
                itemArr[5] = leatherBoots;
                break;
            default:
                itemArr = new Item[0];
        }

        int obj4 = 0;

        while (true) {
            int length = Array.getLength(itemArr);
            if (obj4 >= length) {
                return -1;
            }

            Object obj5 = itemArr[obj4];
            if (obj3 == obj5) {
                return (Array.getLength(itemArr) - obj4) * 100;
            }

            obj4++;
        }

    }

    public static BooleanSupplier makeReturn436(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static ToIntFunction makeReturn437(AutoArmorModule autoArmorModule, EquipmentSlot equipmentSlot, ItemStack stack) {
        return (_p0) -> AutoArmorModule.readValue833(autoArmorModule, equipmentSlot, stack, (ItemStack)_p0);
    }

    public static Runnable makeReturn438(int i, Minecraft mc, int i2, int i3) {
        return () -> { AutoArmorModule.writeValue516(i, mc, i2, i3); };
    }

    public static int readValue833(AutoArmorModule autoArmorModule, EquipmentSlot equipmentSlot, ItemStack stack, ItemStack stack2) {
        return autoArmorModule.lmb_trySlot_0(equipmentSlot, stack, stack2);
    }

    public static void writeValue516(int i, Minecraft mc, int i2, int i3) {
        lmb_trySlot_1(i, mc, i2, i3);
    }

}
