package ru.veylance.client.module.player;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.PvpStateTracker;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AutoLeaveModule extends ClientModule {
    private final ChoiceSetting commandSetting;
    private final BooleanSetting playerNearbySetting;
    private final SliderSetting playerDistanceSetting;
    private final BooleanSetting pvpEndedSetting;
    private long stamp356;
    private boolean enabled405;
    private boolean enabled406;
    private int count1017;

    public AutoLeaveModule() {
        super("autoleave", "AutoLeave", ModuleCategory.PLAYER, "hud-boot", 0.0F, false);
        List list = List.of("/hub", "/spawn", "/darena");
        this.commandSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("command", "Command", list, "/hub"));
        this.playerNearbySetting = (BooleanSetting)this.addSetting(new BooleanSetting("onplayer", "Player nearby", true));
        this.playerDistanceSetting = (SliderSetting)this.addSetting(new SliderSetting("range", "Player distance", 10, 50, 1, 20, "blocks"));
        this.pvpEndedSetting = (BooleanSetting)this.addSetting(new BooleanSetting("onpvpend", "PvP ended", false));
        SliderSetting playerDistanceSetting = this.playerDistanceSetting;
        BooleanSetting playerNearbySetting = this.playerNearbySetting;
        Objects.requireNonNull(playerNearbySetting);
        BooleanSupplier booleanSupplier = resolveBooleanSupplier16(playerNearbySetting);
        playerDistanceSetting.setVisibility(booleanSupplier);
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    private static BooleanSupplier resolveBooleanSupplier16(BooleanSetting booleanSetting) {
        return makeReturn425(booleanSetting);
    }

    public static void onDisableImpl(Object instance) {
        ((AutoLeaveModule)instance).enabled405 = false;
        ((AutoLeaveModule)instance).enabled406 = false;
        ((AutoLeaveModule)instance).count1017 = 0;
    }

    public static void tickImpl(Object instance, Object obj) {
        Object obj2 = instance;
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && ((Minecraft)obj).level != null && ((Minecraft)obj).getConnection() != null) {
            if (((AutoLeaveModule)instance).enabled405) {
                Object commandValue = ((AutoLeaveModule)instance).commandSetting.getValue();
                if (!"/darena".equals(commandValue)) {
                    double obj3 = Math.abs(player.getX());
                    int i = obj3 != 5.0 ? (!Double.isNaN(obj3) && !Double.isNaN(5.0) ? Double.compare(obj3, 5.0) : 1) : 0;
                    if (i <= 0) {
                        double obj4 = Math.abs(player.getZ());
                        int i2 = obj4 != 5.0 ? (!Double.isNaN(obj4) && !Double.isNaN(5.0) ? Double.compare(obj4, 5.0) : 1) : 0;
                        if (i2 <= 0) {
                            MutableComponent obj5 = Component.literal("§e[AutoLeave] §aТелепорт прошёл, выключаюсь.");
                            player.sendSystemMessage(obj5);
                            ((AutoLeaveModule)instance).enabled405 = false;
                            ((AutoLeaveModule)instance).setEnabled(false);
                            return;
                        }
                    }
                }
            }

            if (((AutoLeaveModule)instance).enabled406) {
                int obj6 = ((AutoLeaveModule)instance).count1017 + 1;
                ((AutoLeaveModule)instance).count1017 = obj6;
                Screen screen2 = ((Minecraft)obj).gui.screen();
                boolean flag = screen2 instanceof ContainerScreen;
                if (flag) {
                    ContainerScreen obj7 = (ContainerScreen)screen2;
                    if (((Minecraft)obj).gameMode != null) {
                        AbstractContainerMenu menu = obj7.getMenu();
                        ChestMenu chestMenu = (ChestMenu)menu;
                        int i3 = 0;

                        while (true) {
                            int obj8 = chestMenu.getRowCount() * 9;
                            if (i3 >= obj8) {
                                break;
                            }

                            ItemStack item = chestMenu.getSlot(i3).getItem();
                            Item pufferfish = Items.PUFFERFISH;
                            if (item.is(pufferfish)) {
                                MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
                                int containerId = chestMenu.containerId;
                                ContainerInput pickup = ContainerInput.PICKUP;
                                gameMode.handleContainerInput(containerId, i3, 0, pickup, player);
                                ((AutoLeaveModule)instance).enabled406 = false;
                                return;
                            }

                            i3++;
                        }
                    }
                }

                if (((AutoLeaveModule)instance).count1017 > 60) {
                    ((AutoLeaveModule)instance).enabled406 = false;
                }
            } else {
                long obj9 = System.currentTimeMillis();
                long l = ((AutoLeaveModule)instance).stamp356;
                if (Long.compare(obj9 - l, 10000L) >= 0) {
                    String obj10 = null;
                    Object playerNearbyValue = ((AutoLeaveModule)instance).playerNearbySetting.getValue();
                    if ((Boolean)playerNearbyValue) {
                        for (Object obj11 : ((Minecraft)obj).level.players()) {
                            Player obj12 = (Player)obj11;
                            if (obj12 != player && obj12.isAlive()) {
                                FriendsManager instance2 = FriendsManager.INSTANCE;
                                String str = obj12.getGameProfile().name();
                                if (!instance2.contains(str)) {
                                    double obj13 = player.distanceTo(obj12);
                                    Object playerDistanceValue = ((AutoLeaveModule)obj2).playerDistanceSetting.getValue();
                                    double d = ((Integer)playerDistanceValue).intValue();
                                    int i4 = obj13 != d ? (!Double.isNaN(obj13) && !Double.isNaN(d) ? Double.compare(obj13, d) : 1) : 0;
                                    if (i4 <= 0) {
                                        String obj14 = obj12.getGameProfile().name();
                                        int i5 = (int)obj13;
                                        obj10 = ("Игрок " + obj14 + " рядом (" + i5 + "м)");
                                        break;
                                    }
                                }
                            }
                        }
                    }

                    if (obj10 == null) {
                        Object pvpEndedValue = ((AutoLeaveModule)obj2).pvpEndedSetting.getValue();
                        if ((Boolean)pvpEndedValue && PvpStateTracker.consumeCombatEnded()) {
                            obj10 = "PvP закончился";
                        }
                    }

                    if (obj10 != null) {
                        execStep914(obj2, obj, player, obj10);
                    }
                }
            }
        }
    }

    public static void execStep914(Object obj, Object obj2, Object obj3, Object obj4) {
        long obj5 = System.currentTimeMillis();
        ((AutoLeaveModule)obj).stamp356 = obj5;
        Object commandValue = ((AutoLeaveModule)obj).commandSetting.getValue();
        String str = (String)commandValue;
        MutableComponent component = Component.literal(("§e[AutoLeave] §c" + obj4 + " §7→ §a" + str));
        ((LocalPlayer)obj3).sendSystemMessage(component);
        ClientPacketListener connection = ((Minecraft)obj2).getConnection();
        String str2 = str.substring(1);
        connection.sendCommand(str2);
        if ("/darena".equals(str)) {
            ((AutoLeaveModule)obj).enabled406 = true;
            ((AutoLeaveModule)obj).count1017 = 0;
        } else {
            ((AutoLeaveModule)obj).enabled405 = true;
        }
    }

    public static BooleanSupplier makeReturn425(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

}
