package ru.veylance.client.util;
import ru.veylance.client.api.BackgroundClientManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;

public final class FireResistanceController {
    public static final int count870 = 900;
    public static final int count871 = 1800;
    private static final int count872 = 80;
    private static final int count873 = 20;
    private static final long stamp254 = 100L;
    private static final long stamp255 = 1500L;
    private final MillisTimer millisTimer16;
    private final MillisTimer millisTimer17;
    private boolean enabled270;
    private boolean enabled271;
    private int count874;
    private int count875;

    public FireResistanceController() {
        this.millisTimer16 = new MillisTimer();
        this.millisTimer17 = new MillisTimer();
    }

    public static int left(LocalPlayer player) {
        return leftImpl(player);
    }

    public static boolean check160(LocalPlayer player) {
        return runStep160(player);
    }

    public static int potions(LocalPlayer player_arg) {
        Object player = player_arg;
        return GlowstoneInventory.computeIndex123(((LocalPlayer)player).inventoryMenu, 9, 45);
        }

    public boolean check159() {
        return runStep246(this);
    }

    public boolean check161(Minecraft mc, LocalPlayer player) {
        return runStep301(this, mc, player);
    }

    public void update117(Minecraft mc) {
        execStep698(this, mc);
    }

    public void stop(Minecraft minecraft) {
        stopImpl(this, minecraft);
    }

    public static int leftImpl(Object player) {
        Holder fireResistance = MobEffects.FIRE_RESISTANCE;
        MobEffectInstance effect = ((LocalPlayer)player).getEffect(fireResistance);
        int i;
        if (effect == null) {
            i = 0;
        } else if (effect.isInfiniteDuration()) {
            i = Integer.MAX_VALUE;
        } else {
            i = effect.getDuration();
        }

        return i;
    }

    public static void stopImpl(Object instance, Object minecraft) {
        ((FireResistanceController)instance).enabled271 = false;
        if (((FireResistanceController)instance).enabled270) {
            ((FireResistanceController)instance).enabled270 = false;
            if (!BackgroundClientManager.check6()) {
                ((Minecraft)minecraft).options.keyUse.setDown(false);
            }

            if (((Minecraft)minecraft).player != null && ((Minecraft)minecraft).gameMode != null && ((Minecraft)minecraft).player.isUsingItem()) {
                MultiPlayerGameMode gameMode = ((Minecraft)minecraft).gameMode;
                LocalPlayer player = ((Minecraft)minecraft).player;
                gameMode.releaseUsingItem(player);
            }
        }
    }

    public static boolean runStep246(Object obj) {
        return ((FireResistanceController)obj).enabled270 || ((FireResistanceController)obj).enabled271;
    }

    public static boolean runStep160(Object obj) {
        Holder fireResistance = MobEffects.FIRE_RESISTANCE;
        MobEffectInstance effect = ((LocalPlayer)obj).getEffect(fireResistance);
        int i;
        if (effect == null) {
            i = 0;
        } else {
            i = effect.getDuration();
        }

        boolean obj2;
        if (effect != null && effect.isInfiniteDuration()) {
            obj2 = true;
        } else {
            obj2 = false;
        }

        return GlowstoneInventory.check164(i, obj2, 900);
    }

    public static boolean runStep301(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj3;
        if (((FireResistanceController)obj).enabled270) {
            if (((LocalPlayer)obj3).isUsingItem()) {
                int obj5 = ((FireResistanceController)obj).count874 + 1;
                ((FireResistanceController)obj).count874 = obj5;
                if (obj5 <= 80) {
                    execStep354(obj2);
                    return true;
                }
            }

            stopImpl(obj, obj2);
            ((FireResistanceController)obj).count875 = 20;
            return false;
        } else {
            if (((FireResistanceController)obj).count875 > 0) {
                int obj6 = ((FireResistanceController)obj).count875 - 1;
                ((FireResistanceController)obj).count875 = obj6;
                return false;
            }

            if (runStep160(obj3) && ((Minecraft)obj2).gameMode != null) {
                int obj7 = -1;

                for (int i = 9; i < 45 && obj7 < 0; i++) {
                    if (GlowstoneInventory.check163(((LocalPlayer)obj4).inventoryMenu.getSlot(i).getItem())) {
                        obj7 = i;
                    }
                }

                if (obj7 < 0) {
                    ((FireResistanceController)obj).enabled271 = false;
                    return false;
                }

                if (!((FireResistanceController)obj).enabled271) {
                    ((FireResistanceController)obj).enabled271 = true;
                    MillisTimer.resetImpl(((FireResistanceController)obj).millisTimer17);
                    MillisTimer.setElapsedMillisImpl(((FireResistanceController)obj).millisTimer16, 100L);
                }

                if (MillisTimer.hasElapsedImpl(((FireResistanceController)obj).millisTimer17, 1500L)) {
                    ((FireResistanceController)obj).enabled271 = false;
                    ((FireResistanceController)obj).count875 = 20;
                    return false;
                }

                AbstractContainerMenu containerMenu = ((LocalPlayer)obj4).containerMenu;
                InventoryMenu inventoryMenu = ((LocalPlayer)obj4).inventoryMenu;
                if (containerMenu != inventoryMenu) {
                    ((LocalPlayer)obj4).closeContainer();
                    return true;
                }

                if (((LocalPlayer)obj4).inventoryMenu.getCarried().isEmpty() && MillisTimer.hasElapsedImpl(((FireResistanceController)obj).millisTimer16, 100L)) {
                    int selectedSlot = ((LocalPlayer)obj4).getInventory().getSelectedSlot();
                    if (!GlowstoneInventory.check163(((LocalPlayer)obj4).getMainHandItem())) {
                        if (obj7 >= 36) {
                            Inventory inventory = ((LocalPlayer)obj4).getInventory();
                            int i2 = obj7 - 36;
                            inventory.setSelectedSlot(i2);
                            int i3 = obj7 - 36;
                            HotbarSlotSync.sync((Minecraft)obj2, i3);
                        } else {
                            MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                            ContainerInput swap = ContainerInput.SWAP;
                            gameMode.handleContainerInput(0, obj7, selectedSlot, swap, (Player)obj4);
                            ClientPacketListener connection = ((LocalPlayer)obj4).connection;
                            ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(0);
                            connection.send(serverboundContainerClosePacket);
                        }

                        MillisTimer.resetImpl(((FireResistanceController)obj).millisTimer16);
                        return true;
                    } else {
                        ((FireResistanceController)obj).enabled271 = false;
                        ((FireResistanceController)obj).enabled270 = true;
                        ((FireResistanceController)obj).count874 = 0;
                        execStep354(obj2);
                        MultiPlayerGameMode gameMode2 = ((Minecraft)obj2).gameMode;
                        InteractionHand mainHand = InteractionHand.MAIN_HAND;
                        gameMode2.useItem((Player)obj4, mainHand);
                        return true;
                    }
                } else {
                    return true;
                }
            } else {
                ((FireResistanceController)obj).enabled271 = false;
                return false;
            }
        }
    }

    public static void execStep698(Object obj, Object obj2) {
        if (((FireResistanceController)obj).enabled270) {
            ((Minecraft)obj2).options.keyUse.setDown(false);
        }
    }

    public static void execStep354(Object obj) {
        if (!BackgroundClientManager.check6()) {
            ((Minecraft)obj).options.keyUse.setDown(true);
        }
    }
}
