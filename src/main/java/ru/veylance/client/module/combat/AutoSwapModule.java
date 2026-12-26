package ru.veylance.client.module.combat;
import ru.veylance.client.util.AutoSwapCellStore;
import ru.veylance.client.gui.AutoSwapScreen;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.TotemPredicates;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AutoSwapModule extends ClientModule {
    public static final List entries76;
    public static final int count483 = 3;
    private static final int count484 = 40;
    private static final int count485 = 0;
    private final ChoiceSetting modeSetting;
    private final ChoiceSetting firstItemSetting;
    private final ChoiceSetting secondItemSetting;
    private final BooleanSetting enchantedTotemsOnlySetting;
    private final KeyBindSetting swapBindSetting;
    private final KeyBindSetting ringBindSetting;
    private final AutoSwapCellStore autoSwapCellStore;
    private final Set tracked16;
    private int count486;

    public AutoSwapModule() {
        super("autoswap", "AutoSwap", ModuleCategory.COMBAT, "hud-command", 304.0F, false);
        List list = List.of("Double", "Triple");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", list, "Double"));
        List list2 = entries76;
        this.firstItemSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("first", "First item", list2, "Sphere"));
        List list3 = entries76;
        this.secondItemSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("second", "Second item", list3, "Totem"));
        this.enchantedTotemsOnlySetting = (BooleanSetting)this.addSetting(new BooleanSetting("enchantedTotems", "Enchanted totems only", false));
        this.swapBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("swapBind", "Swap bind"));
        this.ringBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("ringBind", "Ring bind"));
        this.autoSwapCellStore = new AutoSwapCellStore(3);
        this.tracked16 = new HashSet();
        this.count486 = -1;
        ChoiceSetting firstItemSetting = this.firstItemSetting;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier56(this);
        firstItemSetting.setVisibility(booleanSupplier);
        ChoiceSetting secondItemSetting = this.secondItemSetting;
        BooleanSupplier booleanSupplier2 = resolveBooleanSupplier62(this);
        secondItemSetting.setVisibility(booleanSupplier2);
        KeyBindSetting swapBindSetting = this.swapBindSetting;
        BooleanSupplier booleanSupplier3 = resolveBooleanSupplier11(this);
        swapBindSetting.setVisibility(booleanSupplier3);
        BooleanSetting enchantedTotemsOnlySetting = this.enchantedTotemsOnlySetting;
        BooleanSupplier booleanSupplier4 = resolveBooleanSupplier7(this);
        enchantedTotemsOnlySetting.setVisibility(booleanSupplier4);
        KeyBindSetting ringBindSetting = this.ringBindSetting;
        BooleanSupplier booleanSupplier5 = resolveBooleanSupplier73(this);
        ringBindSetting.setVisibility(booleanSupplier5);
    }

    public boolean check76() {
        return runStep331(this);
    }

    public ChoiceSetting resolveChoiceSetting5() {
        Object obj = this;
        return (ChoiceSetting)(((AutoSwapModule)obj).modeSetting);
        }

    public KeyBindSetting resolveKeyBindSetting2() {
        Object obj = this;
        return (KeyBindSetting)(((AutoSwapModule)obj).swapBindSetting);
        }

    public KeyBindSetting resolveKeyBindSetting() {
        Object obj = this;
        return (KeyBindSetting)(((AutoSwapModule)obj).ringBindSetting);
        }

    public ItemStack resolveItemStack2(int i) {
        return (ItemStack)resolveObject543(this, i);
    }

    public void process149(int i, ItemStack stack) {
        execStep286(this, i, stack);
    }

    public void update49(Minecraft var1_arg, int i, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (i2 == 0) {
            Set obj3 = ((AutoSwapModule)obj).tracked16;
            Integer i3 = i;
            obj3.remove(i3);
        } else if (i2 == 1 && KeybindNames.isValidBind(i)) {
            Set obj4 = ((AutoSwapModule)obj).tracked16;
            Integer i4 = i;
            if (obj4.add(i4) && ((AutoSwapModule)obj).isEnabled()) {
                Screen obj5 = ((Minecraft)obj2).gui.screen();
                boolean flag = obj5 instanceof AutoSwapScreen;
                if (flag) {
                    AutoSwapScreen obj6 = (AutoSwapScreen)obj5;
                    int keyCode = ((AutoSwapModule)obj).ringBindSetting.getKeyCode();
                    if (i == keyCode) {
                        AutoSwapScreen.onCloseImpl(obj6);
                    }

                    return;
                }

                if (evalCheck135(obj2) && ((Minecraft)obj2).gui.screen() == null) {
                    if (runStep331(obj)) {
                        int keyCode2 = ((AutoSwapModule)obj).swapBindSetting.getKeyCode();
                        if (i == keyCode2) {
                            execStep223(obj, obj2);
                        }
                    }

                    if (!runStep331(obj)) {
                        int keyCode3 = ((AutoSwapModule)obj).ringBindSetting.getKeyCode();
                        if (i == keyCode3) {
                            Gui gui = ((Minecraft)obj2).gui;
                            AutoSwapScreen autoSwapScreen = new AutoSwapScreen((AutoSwapModule)obj);
                            gui.setScreen(autoSwapScreen);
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

    @Override
    protected void onEnable() {
        Object instance = this;
        ((AutoSwapModule)instance).tracked16.clear();
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public boolean check77(Minecraft mc, int i) {
        return runStep57(this, mc, i);
    }

    public int computeIndex82(LocalPlayer player, int i) {
        return runStep281(this, player, i);
    }

    public boolean check75(LocalPlayer player, int i) {
        return runStep136(this, player, i);
    }

    private static void lmb_swapIntoOffhand_0(Minecraft var0_arg, int i, LocalPlayer var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        ContainerInput swap = ContainerInput.SWAP;
        gameMode.handleContainerInput(0, i, 40, swap, (Player)obj2);
        }

    private boolean lmb_new_1() {
        Object obj = this;
        boolean flag = runStep331(obj);
        return !flag;
        }

    private boolean lmb_new_0() {
        Object obj = this;
        if (!runStep331(obj)) {
            return false;
        }

        Object firstItemValue = ((AutoSwapModule)obj).firstItemSetting.getValue();
        if ("Totem".equals(firstItemValue)) {
            return true;
        }

        Object secondItemValue = ((AutoSwapModule)obj).secondItemSetting.getValue();
        return "Totem".equals(secondItemValue);
        }

    private static BooleanSupplier resolveBooleanSupplier56(AutoSwapModule autoSwapModule) {
        return makeReturn96(autoSwapModule);
    }

    private static BooleanSupplier resolveBooleanSupplier62(AutoSwapModule autoSwapModule) {
        return makeReturn97(autoSwapModule);
    }

    private static BooleanSupplier resolveBooleanSupplier11(AutoSwapModule autoSwapModule) {
        return makeReturn98(autoSwapModule);
    }

    private static BooleanSupplier resolveBooleanSupplier7(AutoSwapModule autoSwapModule) {
        return makeReturn99(autoSwapModule);
    }

    private static BooleanSupplier resolveBooleanSupplier73(AutoSwapModule autoSwapModule) {
        return makeReturn100(autoSwapModule);
    }

    private static Runnable resolveRunnable7(Minecraft mc, int i, LocalPlayer player) {
        return makeReturn101(mc, i, player);
    }

    public static void onDisableImpl(Object instance) {
        ((AutoSwapModule)instance).tracked16.clear();
    }

    public static void tickImpl(Object instance, Object obj) {
        if (!((Minecraft)obj).getWindow().isFocused() || ((Minecraft)obj).player == null || ((Minecraft)obj).level == null) {
            ((AutoSwapModule)instance).tracked16.clear();
        }
    }

    public static void execStep286(Object obj, int i, Object obj2) {
        AutoSwapCellStore obj3 = ((AutoSwapModule)obj).autoSwapCellStore;
        Minecraft minecraft = Minecraft.getInstance();
        AutoSwapCellStore.setImpl(obj3, i, obj2, minecraft);
    }

    public static int runStep281(Object obj, Object obj2, int i) {
        Object obj3 = obj2;
        Object obj4 = resolveObject543(obj, i);
        if (!((ItemStack)obj4).isEmpty() && obj2 != null) {
            int obj5 = 0;

            for (int i2 = 0; i2 < 36; i2++) {
                ItemStack item = ((LocalPlayer)obj3).getInventory().getItem(i2);
                if (ItemStack.isSameItemSameComponents(item, (ItemStack)obj4)) {
                    int count2 = item.getCount();
                    obj5 += count2;
                }
            }

            ItemStack offhandItem = ((LocalPlayer)obj3).getOffhandItem();
            if (ItemStack.isSameItemSameComponents(offhandItem, (ItemStack)obj4)) {
                int count = offhandItem.getCount();
                obj5 += count;
            }

            return obj5;
        } else {
            return 0;
        }
    }

    public static Object resolveObject543(Object obj, int i) {
        AutoSwapCellStore obj2 = ((AutoSwapModule)obj).autoSwapCellStore;
        Minecraft minecraft = Minecraft.getInstance();
        return AutoSwapCellStore.getImpl(obj2, i, minecraft);
    }

    public static boolean runStep136(Object obj, Object obj2, int i) {
        Object obj3 = resolveObject543(obj, i);
        return obj2 != null && !((ItemStack)obj3).isEmpty() && ItemStack.isSameItemSameComponents(((LocalPlayer)obj2).getOffhandItem(), (ItemStack)obj3);
    }

    public static boolean runStep331(Object obj) {
        Object modeValue = ((AutoSwapModule)obj).modeSetting.getValue();
        return "Double".equals(modeValue);
    }

    public static boolean runStep57(Object obj, Object obj2, int i) {
        Object obj3 = resolveObject543(obj, i);
        if (!((ItemStack)obj3).isEmpty() && ((Minecraft)obj2).player != null) {
            if (ItemStack.isSameItemSameComponents(((Minecraft)obj2).player.getOffhandItem(), (ItemStack)obj3)) {
                return true;
            }

            int obj4 = calcNum29(((Minecraft)obj2).player, obj3);
            return obj4 >= 0 && evalCheck184(obj2, obj4);
        } else {
            return false;
        }
    }

    public static int calcNum29(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        for (int i = 0; i < 36; i++) {
            if (ItemStack.isSameItemSameComponents(((LocalPlayer)obj3).getInventory().getItem(i), (ItemStack)obj4)) {
                return i;
            }
        }

        return -1;
    }

    public static void execStep223(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        ItemStack offhandItem = player.getOffhandItem();
        Object firstItemValue = ((AutoSwapModule)obj).firstItemSetting.getValue();
        String str = (String)firstItemValue;
        Object secondItemValue = ((AutoSwapModule)obj).secondItemSetting.getValue();
        String str2 = (String)secondItemValue;
        boolean flag = str.equals(str2);
        String str3;
        if (flag) {
            str3 = str;
        } else if (evalCheck147(obj, str, offhandItem)) {
            str3 = str2;
        } else if (evalCheck147(obj, str2, offhandItem)) {
            str3 = str;
        } else {
            str3 = str;
        }

        int obj3 = calcNum97(obj, player, str3, offhandItem);
        if (obj3 < 0 && !str.equals(str2) && !evalCheck147(obj, str, offhandItem) && !evalCheck147(obj, str2, offhandItem)) {
            obj3 = calcNum97(obj, player, str2, offhandItem);
        }

        if (obj3 >= 0 && evalCheck184(obj2, obj3)) {
            ((AutoSwapModule)obj).count486 = obj3;
        }
    }

    public static boolean evalCheck135(Object obj) {
        return ((Minecraft)obj).level != null
            && ((Minecraft)obj).player != null
            && ((Minecraft)obj).gui.overlay() == null
            && !((Minecraft)obj).isPaused()
            && ((Minecraft)obj).isWindowActive()
            && ((Minecraft)obj).gameMode != null
            && !((Minecraft)obj).player.isSpectator();
    }

    public static boolean evalCheck184(Object obj, int i) {
        int obj2 = i;
        if (i < 0) {
            return false;
        }

        if (i >= 36) {
            return false;
        }

        if (!ModuleRegistry.evalCheck7(obj)) {
            return false;
        }

        LocalPlayer player = ((Minecraft)obj).player;
        if (i < 9) {
            obj2 = 36 + i;
        }

        if (!player.containerMenu.isValidSlotIndex(obj2)) {
            return false;
        }

        Runnable obj3 = resolveRunnable7((Minecraft)obj, obj2, player);
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        if (inventoryMoveModule != null) {
            return InventoryMoveModule.runStep353(inventoryMoveModule, obj, obj3);
        }

        obj3.run();
        return true;
    }

    public static boolean evalCheck147(Object obj, Object obj2, Object obj3) {
        if (((ItemStack)obj3).isEmpty()) {
            return false;
        }

        byte obj4 = -1;
        int i = ((String)obj2).hashCode();
        switch (i) {
            case -1819473015:
                if (((String)obj2).equals("Shield")) {
                    obj4 = 2;
                }
                break;
            case -1812114451:
                if (((String)obj2).equals("Sphere")) {
                    obj4 = 1;
                }
                break;
            case -1643104861:
                if (((String)obj2).equals("Golden apple")) {
                    obj4 = 3;
                }
                break;
            case 80997281:
                if (((String)obj2).equals("Totem")) {
                    obj4 = 0;
                }
        }
        return switch (obj4) {
            case 0 -> {
                Object enchantedTotemsOnlyValue = ((AutoSwapModule)obj).enchantedTotemsOnlySetting.getValue();
                if ((Boolean)enchantedTotemsOnlyValue) {
                    if (!TotemPredicates.isGlowingTotem((ItemStack)obj3) && !TotemPredicates.isCustomTotem((ItemStack)obj3)) {
                        yield false;
                    } else {
                        yield true;
                    }
                } else {
                    Item totemOfUndying = Items.TOTEM_OF_UNDYING;
                    yield ((ItemStack)obj3).is(totemOfUndying);
                }
            }
            case 1 -> {
                Item playerHead = Items.PLAYER_HEAD;
                yield ((ItemStack)obj3).is(playerHead);
            }
            case 2 -> {
                Item shield = Items.SHIELD;
                yield ((ItemStack)obj3).is(shield);
            }
            case 3 -> {
                Item goldenApple = Items.GOLDEN_APPLE;
                if (!((ItemStack)obj3).is(goldenApple)) {
                    Item enchantedGoldenApple = Items.ENCHANTED_GOLDEN_APPLE;
                    if (!((ItemStack)obj3).is(enchantedGoldenApple)) {
                        yield false;
                    }
                }

                yield true;
            }
            default -> false;
        };
    }

    public static int calcNum97(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj;
        Object obj6 = obj2;
        Object obj7 = obj3;
        Object obj8 = obj4;

        for (int i = 0; i < 2; i++) {
            for (int i2 = 1; i2 <= 36; i2++) {
                int obj9 = Math.floorMod(((AutoSwapModule)obj5).count486 + i2, 36);
                ItemStack item = ((LocalPlayer)obj6).getInventory().getItem(obj9);
                boolean flag;
                if (i == 0) {
                    flag = evalCheck147(obj5, obj7, item);
                } else {
                    label39: {
                        if ("Totem".equals(obj7)) {
                            Item totemOfUndying = Items.TOTEM_OF_UNDYING;
                            if (item.is(totemOfUndying)) {
                                flag = true;
                                break label39;
                            }
                        }

                        flag = false;
                    }
                }

                if (flag && !ItemStack.isSameItemSameComponents(item, (ItemStack)obj8)) {
                    return obj9;
                }
            }

            if (!"Totem".equals(obj7)) {
                return -1;
            }

            Object enchantedTotemsOnlyValue = ((AutoSwapModule)obj5).enchantedTotemsOnlySetting.getValue();
            if ((Boolean)enchantedTotemsOnlyValue) {
                return -1;
            }
        }

        return -1;
    }

    public static BooleanSupplier makeReturn96(AutoSwapModule autoSwapModule) {
        return () -> autoSwapModule.check76();
    }

    public static BooleanSupplier makeReturn97(AutoSwapModule autoSwapModule) {
        return () -> autoSwapModule.check76();
    }

    public static BooleanSupplier makeReturn98(AutoSwapModule autoSwapModule) {
        return () -> autoSwapModule.check76();
    }

    public static BooleanSupplier makeReturn99(AutoSwapModule autoSwapModule) {
        return () -> AutoSwapModule.readValue340(autoSwapModule);
    }

    public static BooleanSupplier makeReturn100(AutoSwapModule autoSwapModule) {
        return () -> AutoSwapModule.readValue341(autoSwapModule);
    }

    public static Runnable makeReturn101(Minecraft mc, int i, LocalPlayer player) {
        return () -> { AutoSwapModule.writeValue217(mc, i, player); };
    }

    public static boolean readValue340(AutoSwapModule autoSwapModule) {
        return autoSwapModule.lmb_new_0();
    }

    public static boolean readValue341(AutoSwapModule autoSwapModule) {
        return autoSwapModule.lmb_new_1();
    }

    public static void writeValue217(Minecraft mc, int i, LocalPlayer player) {
        lmb_swapIntoOffhand_0(mc, i, player);
    }

    static {
        List obj = List.of("Totem", "Sphere", "Shield", "Golden apple");
        entries76 = obj;
    }

}
