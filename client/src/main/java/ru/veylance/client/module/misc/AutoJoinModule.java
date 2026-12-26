package ru.veylance.client.module.misc;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.veylance.mixin.MultiPlayerGameModeAccessor1;

public final class AutoJoinModule extends ClientModule {
    private static final int count665 = 32;
    private static final int count666 = 88;
    private static final Object state261;
    private static final Object state262;
    private final ChoiceSetting modeSetting;
    private final SliderSetting griefSetting;
    private final SliderSetting intervalSetting;
    private final AtomicBoolean atomicBoolean;
    private Object state263;
    private Object state264;
    private Object state265;
    private long stamp180;
    private long stamp181;
    private int count667;

    public AutoJoinModule() {
        super("autojoin", "AutoJoin", ModuleCategory.MISC, "hud-user", 0.0F, false);
        List list = List.of("ReallyWorld");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", list, "ReallyWorld"));
        this.griefSetting = (SliderSetting)this.addSetting(new SliderSetting("grief", "Гриф", 1, 88, 1, 1, ""));
        this.intervalSetting = (SliderSetting)this.addSetting(new SliderSetting("interval", "Клик каждые", 10, 200, 5, 25, "мс"));
        this.atomicBoolean = new AtomicBoolean();
        this.count667 = -1;
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        ((AutoJoinModule)instance).state264 = level;
        LocalPlayer player = minecraft.player;
        ((AutoJoinModule)instance).state265 = player;
        ((AutoJoinModule)instance).stamp181 = 0L;
        ((AutoJoinModule)instance).stamp180 = 0L;
        ((AutoJoinModule)instance).count667 = -1;
        ((AutoJoinModule)instance).atomicBoolean.set(false);
        Object intervalValue = ((AutoJoinModule)instance).intervalSetting.getValue();
        int i = (Integer)intervalValue;
        long l = Math.max(5, i);
        Object obj = state262;
        Runnable task = resolveRunnable161((AutoJoinModule)instance, minecraft);
        TimeUnit milliseconds = TimeUnit.MILLISECONDS;
        ScheduledFuture scheduledFuture = ((ScheduledExecutorService)obj).scheduleAtFixedRate(task, 0L, l, milliseconds);
        ((AutoJoinModule)instance).state263 = scheduledFuture;
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    private void lmb_onEnable_0(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (((AutoJoinModule)obj).atomicBoolean.compareAndSet(false, true)) {
            Runnable obj3 = resolveRunnable256((AutoJoinModule)obj, (Minecraft)obj2);
            ((Minecraft)obj2).execute(obj3);
        }
        }

    private void lmb_onEnable_1(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ((AutoJoinModule)obj).atomicBoolean.set(false);
        execStep413(obj, obj2);
        }

    private static Thread lmb_static_0(Runnable var0_arg) {
        Object obj = var0_arg;
        Thread thread = new Thread((Runnable)obj, "Veylance AutoJoin");
        thread.setDaemon(true);
        return (Thread)(thread);
        }

    private static Runnable resolveRunnable161(AutoJoinModule autoJoinModule, Minecraft mc) {
        return makeReturn77(autoJoinModule, mc);
    }

    private static Runnable resolveRunnable256(AutoJoinModule autoJoinModule, Minecraft mc) {
        return makeReturn78(autoJoinModule, mc);
    }

    private static ThreadFactory resolveThreadFactory2() {
        return ((ThreadFactory)((_p0) -> AutoJoinModule.readValue285(_p0)));
    }

    public static void onDisableImpl(Object instance) {
        if (((AutoJoinModule)instance).state263 != null) {
            ((ScheduledFuture)((AutoJoinModule)instance).state263).cancel(false);
        }

        ((AutoJoinModule)instance).state263 = null;
        ((AutoJoinModule)instance).state264 = null;
        ((AutoJoinModule)instance).state265 = null;
    }

    public static void execStep413(Object obj, Object obj2) {
        if (((AutoJoinModule)obj).isEnabled()) {
            LocalPlayer player = ((Minecraft)obj2).player;
            if (player != null && ((Minecraft)obj2).level != null && ((Minecraft)obj2).gameMode != null) {
                if (((AutoJoinModule)obj).state264 == null) {
                    ClientLevel level = ((Minecraft)obj2).level;
                    ((AutoJoinModule)obj).state264 = level;
                    ((AutoJoinModule)obj).state265 = player;
                }

                label75: {
                    if (((AutoJoinModule)obj).state264 != null) {
                        ClientLevel level2 = ((Minecraft)obj2).level;
                        Object obj3 = ((AutoJoinModule)obj).state264;
                        if (level2 != obj3) {
                            break label75;
                        }

                        Object obj4 = ((AutoJoinModule)obj).state265;
                        if (player != obj4) {
                            break label75;
                        }
                    }

                    long obj5 = System.currentTimeMillis();
                    AbstractContainerMenu containerMenu = player.containerMenu;
                    InventoryMenu inventoryMenu = player.inventoryMenu;
                    if (containerMenu != inventoryMenu) {
                        Screen obj7 = ((Minecraft)obj2).gui.screen();
                        String str3;
                        if (obj7 != null) {
                            String string = ((Minecraft)obj2).gui.screen().getTitle().getString();
                            Locale root = Locale.ROOT;
                            str3 = string.toLowerCase(root);
                        } else {
                            str3 = "";
                        }

                        if (str3.contains("грифа")) {
                            execStep566(obj, obj2, player, containerMenu, str3, obj5);
                            return;
                        }

                        long obj8 = ((AutoJoinModule)obj).stamp181;
                        if (Long.compare(obj5, obj8) < 0) {
                            return;
                        }

                        for (Object obj9 : containerMenu.slots) {
                            Slot obj10 = (Slot)obj9;
                            boolean flag = obj10.container instanceof Inventory;
                            if (!flag && obj10.hasItem()) {
                                ItemStack item = obj10.getItem();
                                Item craftingTable = Items.CRAFTING_TABLE;
                                if (item.is(craftingTable)) {
                                    int index = obj10.index;
                                    execStep923(obj2, player, containerMenu, index);
                                    long l3 = obj5 + 300L;
                                    ((AutoJoinModule)obj).stamp181 = l3;
                                    return;
                                }
                            }
                        }

                        return;
                    }

                    ((AutoJoinModule)obj).count667 = -1;
                    long l = ((AutoJoinModule)obj).stamp180;
                    if (Long.compare(obj5, l) >= 0) {
                        if (((Minecraft)obj2).gui.screen() != null) {
                            boolean obj6 = ((Minecraft)obj2).gui.screen() instanceof AbstractContainerScreen;
                            if (!obj6) {
                                return;
                            }
                        }

                        execStep241(obj, obj2, player);
                        long l2 = obj5 + 1000L;
                        ((AutoJoinModule)obj).stamp180 = l2;
                        return;
                    }

                    return;
                }

                Object griefValue = ((AutoJoinModule)obj).griefSetting.getValue();
                String str = String.valueOf(griefValue);
                String str2 = ("Зашёл на гриф " + str);
                execStep307(obj, str2);
                return;
            }
        }
    }

    public static void execStep241(Object obj, Object obj2, Object obj3) {
        Inventory inventory = ((LocalPlayer)obj3).getInventory();
        int i = -1;

        for (int i2 = 0; i2 < 9; i2++) {
            ItemStack item = inventory.getItem(i2);
            Item compass = Items.COMPASS;
            boolean flag = item.is(compass);
            if (flag) {
                if (i >= 0) {
                    String string = item.getHoverName().getString();
                    Locale root = Locale.ROOT;
                    if (!string.toLowerCase(root).contains("выбор")) {
                        continue;
                    }
                }

                i = i2;
            }
        }

        if (i >= 0) {
            if (inventory.getSelectedSlot() != i) {
                inventory.setSelectedSlot(i);
                ((MultiPlayerGameModeAccessor1)((Minecraft)obj2).gameMode).veylance$syncSelectedSlot();
            }

            MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
            InteractionHand mainHand = InteractionHand.MAIN_HAND;
            gameMode.useItem((Player)obj3, mainHand);
        }
    }

    public static void execStep307(Object obj, Object obj2) {
        NotificationsHudWidget.icon("AutoJoin", (String)obj2, "", -9508952, "spark");
        ((AutoJoinModule)obj).setEnabled(false);
    }

    public static void execStep566(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, long l) {
        Matcher obj6 = ((Pattern)state261).matcher((CharSequence)obj5);
        boolean flag = obj6.find();
        int i;
        if (flag) {
            i = Integer.parseInt(obj6.group(1));
        } else {
            i = 1;
        }

        Object griefValue = ((AutoJoinModule)obj).griefSetting.getValue();
        int i2 = (Integer)griefValue;
        int i3 = (i2 - 1) / 32 + 1;
        if (i != i3) {
            long obj7 = ((AutoJoinModule)obj).stamp181;
            if (Long.compare(l, obj7) >= 0) {
                byte obj8;
                if (i < i3) {
                    obj8 = 44;
                } else {
                    obj8 = 36;
                }

                int obj9 = ((AbstractContainerMenu)obj4).slots.size();
                if (obj8 < obj9 && evalCheck312(((AbstractContainerMenu)obj4).getSlot(obj8).getItem())) {
                    execStep923(obj2, obj3, obj4, obj8);
                    int containerId = ((AbstractContainerMenu)obj4).containerId;
                    ((AutoJoinModule)obj).count667 = containerId;
                    long l2 = l + 250L;
                    ((AutoJoinModule)obj).stamp181 = l2;
                }
            }
        } else {
            int obj10 = (i2 - 1) % 32;
            int i4 = obj10 / 8;
            int i5 = obj10 % 8;
            int i6 = i4 * 9;
            if (i5 >= 4) {
                i5++;
            }

            int obj11 = i6 + i5;
            int i7 = ((AbstractContainerMenu)obj4).slots.size();
            if (obj11 < i7 && ((AbstractContainerMenu)obj4).getSlot(obj11).hasItem()) {
                boolean obj12 = ((AbstractContainerMenu)obj4).getSlot(obj11).container instanceof Inventory;
                if (!obj12) {
                    execStep923(obj2, obj3, obj4, obj11);
                    return;
                }
            }
        }

    }

    public static void execStep923(Object obj, Object obj2, Object obj3, int i) {
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        int containerId = ((AbstractContainerMenu)obj3).containerId;
        ContainerInput pickup = ContainerInput.PICKUP;
        gameMode.handleContainerInput(containerId, i, 0, pickup, (Player)obj2);
    }

    public static boolean evalCheck312(Object obj) {
        Item arrow = Items.ARROW;
        if (((ItemStack)obj).is(arrow)) {
            return true;
        }

        Item spectralArrow = Items.SPECTRAL_ARROW;
        if (((ItemStack)obj).is(spectralArrow)) {
            return true;
        }

        Item tippedArrow = Items.TIPPED_ARROW;
        return ((ItemStack)obj).is(tippedArrow);
    }

    public static Runnable makeReturn77(AutoJoinModule autoJoinModule, Minecraft mc) {
        return () -> { AutoJoinModule.writeValue197(autoJoinModule, mc); };
    }

    public static Runnable makeReturn78(AutoJoinModule autoJoinModule, Minecraft mc) {
        return () -> { AutoJoinModule.writeValue198(autoJoinModule, mc); };
    }

    public static void writeValue197(AutoJoinModule autoJoinModule, Minecraft mc) {
        autoJoinModule.lmb_onEnable_0(mc);
    }

    public static void writeValue198(AutoJoinModule autoJoinModule, Minecraft mc) {
        autoJoinModule.lmb_onEnable_1(mc);
    }

    public static Thread readValue285(Runnable task) {
        return lmb_static_0(task);
    }

    static {
        Pattern obj = Pattern.compile("(\\d+)\\s*/\\s*(\\d+)");
        state261 = obj;
        ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor(resolveThreadFactory2());
        state262 = scheduledExecutorService;
    }

}
