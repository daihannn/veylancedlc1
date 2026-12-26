package ru.veylance.client.module.misc;
import ru.veylance.client.util.AutoBuyManager;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.util.QueuedCommandScheduler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class AutoSellModule extends ClientModule {
    private final KeyBindSetting sellBindSetting;
    private AutoSellModule.Stage stage3;
    private ItemStack itemStack4;
    private int count674;
    private String label326;
    private long stamp185;
    private int count675;

    public AutoSellModule() {
        super("autosell", "AutoSell", ModuleCategory.MISC, "cart", 0.0F, false);
        this.sellBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("sellBind", "Продать предмет в руке"));
        this.stage3 = AutoSellModule.Stage.idle;
        this.itemStack4 = ItemStack.EMPTY;
        this.label326 = "";
        this.count675 = -1;
    }

    public void handleKey(Minecraft var1_arg, int i, int i2) {
        Object instance = this;
        Object obj = var1_arg;
        if (i2 == 1 && ((AutoSellModule)instance).isEnabled() && KeybindNames.isValidBind(i)) {
            int keyCode = ((AutoSellModule)instance).sellBindSetting.getKeyCode();
            if (i == keyCode) {
                if (((Minecraft)obj).player != null && ((Minecraft)obj).gui.screen() == null && ((Minecraft)obj).gui.overlay() == null) {
                    AutoSellModule.Stage obj2 = ((AutoSellModule)instance).stage3;
                    AutoSellModule.Stage idle = AutoSellModule.Stage.idle;
                    if (obj2 == idle) {
                        ItemStack mainHandItem = ((Minecraft)obj).player.getMainHandItem();
                        if (mainHandItem.isEmpty()) {
                            execStep924("нет предмета в руке");
                            return;
                        }

                        ItemStack obj3 = mainHandItem.copy();
                        ((AutoSellModule)instance).itemStack4 = obj3;
                        int selectedSlot = ((Minecraft)obj).player.getInventory().getSelectedSlot();
                        ((AutoSellModule)instance).count674 = selectedSlot;
                        String str = AhHelperModule.searchName(mainHandItem.getHoverName().getString());
                        ((AutoSellModule)instance).label326 = str;
                        AutoSellModule.Stage queued = AutoSellModule.Stage.queued;
                        ((AutoSellModule)instance).stage3 = queued;
                        ((AutoSellModule)instance).count675 = -1;
                        ClientPacketListener connection = ((Minecraft)obj).player.connection;
                        BooleanSupplier booleanSupplier = resolveBooleanSupplier22((AutoSellModule)instance);
                        Runnable task = resolveRunnable133((AutoSellModule)instance);
                        QueuedCommandScheduler.enqueue(connection, "ah search", booleanSupplier, task);
                        return;
                    }
                }

                return;
            }
        }
        }

    public void process177(int i) {
        Object obj = this;
        Minecraft minecraft = Minecraft.getInstance();
        if (((AutoSellModule)obj).isEnabled()) {
            AutoSellModule.Stage obj2 = ((AutoSellModule)obj).stage3;
            AutoSellModule.Stage searching = AutoSellModule.Stage.searching;
            if (obj2 == searching && i != 0 && minecraft.player != null && minecraft.player.containerMenu.containerId == i) {
                ((AutoSellModule)obj).count675 = i;
                AutoSellModule.Stage reading = AutoSellModule.Stage.reading;
                ((AutoSellModule)obj).stage3 = reading;
            }
        }
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    private static void lmb_tick_1(String var0_arg, long l, long l2) {
        Object obj = var0_arg;
        NotificationsHudWidget.push(("AutoSell: " + obj + " за $" + l + " ($" + l2 + " / шт.)"), "cart");
        }

    private boolean lmb_tick_0(Minecraft var1_arg, int i, ItemStack var3_arg, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var3_arg;
        return ((AutoSellModule)obj).isEnabled()
            && ((Minecraft)obj2).player != null
            && ((Minecraft)obj2).player.getInventory().getSelectedSlot() == i
            && ItemStack.isSameItemSameComponents(((Minecraft)obj2).player.getMainHandItem(), (ItemStack)obj3)
            && ((Minecraft)obj2).player.getMainHandItem().getCount() == i2;
        }

    private void lmb_handleKey_1() {
        Object obj = this;
        AutoSellModule.Stage searching = AutoSellModule.Stage.searching;
        ((AutoSellModule)obj).stage3 = searching;
        long l = System.currentTimeMillis();
        ((AutoSellModule)obj).stamp185 = l;
        }

    private boolean lmb_handleKey_0() {
        Object obj = this;
        if (!((AutoSellModule)obj).isEnabled()) {
            return false;
        }

        AutoSellModule.Stage obj2 = ((AutoSellModule)obj).stage3;
        AutoSellModule.Stage queued = AutoSellModule.Stage.queued;
        return obj2 == queued;
        }

    private static BooleanSupplier resolveBooleanSupplier22(AutoSellModule autoSellModule) {
        return makeReturn162(autoSellModule);
    }

    private static Runnable resolveRunnable133(AutoSellModule autoSellModule) {
        return makeReturn163(autoSellModule);
    }

    private static BooleanSupplier resolveBooleanSupplier4(AutoSellModule autoSellModule, Minecraft mc, int i, ItemStack stack, int i2) {
        return makeReturn164(autoSellModule, mc, i, stack, i2);
    }

    private static Runnable resolveRunnable145(String str, long l, long l2) {
        return makeReturn165(str, l, l2);
    }

    public static void onDisableImpl(Object instance) {
        AutoSellModule.Stage idle = AutoSellModule.Stage.idle;
        ((AutoSellModule)instance).stage3 = idle;
        ItemStack empty = ItemStack.EMPTY;
        ((AutoSellModule)instance).itemStack4 = empty;
        ((AutoSellModule)instance).count675 = -1;
    }

    public static void tickImpl(Object instance, Object obj) {
        Object obj2 = instance;
        AutoSellModule.Stage stage = ((AutoSellModule)instance).stage3;
        AutoSellModule.Stage idle = AutoSellModule.Stage.idle;
        if (stage != idle) {
            if (((Minecraft)obj).player == null) {
                onDisableImpl(instance);
            } else {
                AutoSellModule.Stage obj3 = ((AutoSellModule)instance).stage3;
                AutoSellModule.Stage queued = AutoSellModule.Stage.queued;
                if (obj3 != queued) {
                    long obj4 = System.currentTimeMillis();
                    long l = ((AutoSellModule)instance).stamp185;
                    if (Long.compare(obj4 - l, 6000L) > 0) {
                        execStep924("аукцион не открылся или не загрузил лоты");
                        onDisableImpl(instance);
                    } else {
                        AutoSellModule.Stage obj5 = ((AutoSellModule)instance).stage3;
                        AutoSellModule.Stage reading = AutoSellModule.Stage.reading;
                        if (obj5 == reading) {
                            Screen obj6 = ((Minecraft)obj).gui.screen();
                            boolean flag = obj6 instanceof ContainerScreen;
                            if (flag) {
                                AbstractContainerMenu menu = ((ContainerScreen)obj6).getMenu();
                                boolean flag2 = menu instanceof ChestMenu;
                                if (flag2) {
                                    ChestMenu obj7 = (ChestMenu)menu;
                                    int containerId = obj7.containerId;
                                    int i = ((AutoSellModule)instance).count675;
                                    if (containerId == i) {
                                        BigDecimal obj8 = null;
                                        int i2 = obj7.getRowCount() * 9;
                                        int i3 = obj7.slots.size();
                                        int i4 = Math.min(i2, i3);

                                        for (int i5 = 0; i5 < i4; i5++) {
                                            ItemStack item = obj7.getSlot(i5).getItem();
                                            if (!item.isEmpty()) {
                                                Item item2 = ((AutoSellModule)obj2).itemStack4.getItem();
                                                if (item.is(item2) && !AutoBuyManager.check22(item)) {
                                                    String obj9 = AhHelperModule.searchName(item.getHoverName().getString());
                                                    String str = ((AutoSellModule)obj2).label326;
                                                    if (obj9.equalsIgnoreCase(str)) {
                                                        long obj10 = AutoBuyManager.price(item);
                                                        if (Long.compare(obj10, 0L) > 0) {
                                                            BigDecimal obj11 = BigDecimal.valueOf(obj10);
                                                            int count = item.getCount();
                                                            BigDecimal bigDecimal = BigDecimal.valueOf(Math.max(1, count));
                                                            RoundingMode halfUp = RoundingMode.HALF_UP;
                                                            BigDecimal bigDecimal2 = obj11.divide(bigDecimal, 4, halfUp);
                                                            if (obj8 == null || bigDecimal2.compareTo(obj8) < 0) {
                                                                obj8 = bigDecimal2;
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        ItemStack obj12 = ((AutoSellModule)obj2).itemStack4;
                                        ((Minecraft)obj).player.closeContainer();
                                        onDisableImpl(obj2);
                                        if (obj8 == null) {
                                            execStep924("на аукционе нет такого предмета, цену не с чем сравнить");
                                            return;
                                        }

                                        ItemStack mainHandItem = ((Minecraft)obj).player.getMainHandItem();
                                        int selectedSlot = ((Minecraft)obj).player.getInventory().getSelectedSlot();
                                        int i6 = ((AutoSellModule)obj2).count674;
                                        if (selectedSlot == i6 && ItemStack.isSameItemSameComponents(mainHandItem, obj12)) {
                                            RoundingMode ceiling = RoundingMode.CEILING;
                                            long l2 = obj8.setScale(0, ceiling).longValueExact() - 1L;
                                            if (Long.compare(l2, 1L) < 0) {
                                                execStep924("самый дешёвый лот уже по 1 монете за штуку");
                                                return;
                                            }

                                            int count2 = mainHandItem.getCount();
                                            int i7 = Math.max(1, count2);
                                            long l3 = Math.multiplyExact(l2, i7);
                                            int i8 = ((AutoSellModule)obj2).count674;
                                            int count3 = mainHandItem.getCount();
                                            String string = mainHandItem.getHoverName().getString();
                                            ClientPacketListener connection = ((Minecraft)obj).player.connection;
                                            String str2 = ("ah sell " + l3);
                                            BooleanSupplier booleanSupplier = resolveBooleanSupplier4((AutoSellModule)obj2, (Minecraft)obj, i8, obj12, count3);
                                            Runnable task = resolveRunnable145(string, l3, l2);
                                            QueuedCommandScheduler.enqueue(connection, str2, booleanSupplier, task);
                                            return;
                                        }

                                        execStep924("предмет в руке сменился, продажа отменена");
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static void execStep924(Object obj) {
        NotificationsHudWidget.push(("AutoSell: " + obj), "cart");
    }

    public static BooleanSupplier makeReturn162(AutoSellModule autoSellModule) {
        return () -> AutoSellModule.readValue400(autoSellModule);
    }

    public static Runnable makeReturn163(AutoSellModule autoSellModule) {
        return () -> { AutoSellModule.writeValue248(autoSellModule); };
    }

    public static BooleanSupplier makeReturn164(AutoSellModule autoSellModule, Minecraft mc, int i, ItemStack stack, int i2) {
        return () -> AutoSellModule.readValue402(autoSellModule, mc, i, stack, i2);
    }

    public static Runnable makeReturn165(String str, long l, long l2) {
        return () -> { AutoSellModule.writeValue249(str, l, l2); };
    }

    public static boolean readValue400(AutoSellModule autoSellModule) {
        return autoSellModule.lmb_handleKey_0();
    }

    public static void writeValue248(AutoSellModule autoSellModule) {
        autoSellModule.lmb_handleKey_1();
    }

    public static boolean readValue402(AutoSellModule autoSellModule, Minecraft mc, int i, ItemStack stack, int i2) {
        return autoSellModule.lmb_tick_0(mc, i, stack, i2);
    }

    public static void writeValue249(String str, long l, long l2) {
        lmb_tick_1(str, l, l2);
    }

    public enum Stage {
        idle,
        queued,
        searching,
        reading;

        public static Object resolveObject387(Object obj) {
            Enum obj2 = Enum.valueOf(AutoSellModule.Stage.class, (String)obj);
            return (AutoSellModule.Stage)obj2;
        }

        public static Object resolveObject276() {
            return (AutoSellModule.Stage[])values().clone();
        }

        public static Object resolveObject722() {
            AutoSellModule.Stage[] obj = new AutoSellModule.Stage[4];
            AutoSellModule.Stage idle2 = idle;
            obj[0] = idle2;
            AutoSellModule.Stage queued2 = queued;
            obj[1] = queued2;
            AutoSellModule.Stage searching2 = searching;
            obj[2] = searching2;
            AutoSellModule.Stage reading2 = reading;
            obj[3] = reading2;
            return obj;
        }
    }
}
