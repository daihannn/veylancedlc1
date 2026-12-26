package ru.veylance.client.module.player;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.combat.killaura.InteractionRotationState;
import ru.veylance.client.util.InventoryTransactions;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ServerActionCooldown;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;

public final class AutoToolModule extends ClientModule {
    private final BooleanSetting fromInventorySetting;
    private final BooleanSetting returnSlotSetting;
    private int count1018;
    private int count1019;
    private int count1020;
    private long stamp357;
    private Object state507;

    public AutoToolModule() {
        super("autotool", "AutoTool", ModuleCategory.PLAYER, "hud-boot", 0.0F, false);
        this.fromInventorySetting = (BooleanSetting)this.addSetting(new BooleanSetting("frominventory", "From inventory", true));
        this.returnSlotSetting = (BooleanSetting)this.addSetting(new BooleanSetting("returnslot", "Return slot", true));
        this.count1018 = -1;
        this.count1019 = -1;
        this.count1020 = -1;
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    private static void lmb_restore_0(Minecraft var0_arg, int i, int i2) {
        Object obj = var0_arg;
        ContainerInput swap = ContainerInput.SWAP;
        InventoryTransactions.click((Minecraft)obj, i, i2, swap);
        }

    private static void lmb_tick_0(Minecraft var0_arg, int i, int i2) {
        Object obj = var0_arg;
        ContainerInput swap = ContainerInput.SWAP;
        InventoryTransactions.click((Minecraft)obj, i, i2, swap);
        }

    private static Runnable resolveRunnable86(Minecraft mc, int i, int i2) {
        return makeReturn423(mc, i, i2);
    }

    private static Runnable resolveRunnable239(Minecraft mc, int i, int i2) {
        return makeReturn424(mc, i, i2);
    }

    public static void onDisableImpl(Object instance) {
        Minecraft minecraft = Minecraft.getInstance();
        execStep516(instance, minecraft, true);
    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && ((Minecraft)obj).gameMode != null && ((Minecraft)obj).level != null) {
            if (((AutoToolModule)instance).state507 != player) {
                ((AutoToolModule)instance).state507 = player;
                ((AutoToolModule)instance).count1020 = -1;
                ((AutoToolModule)instance).count1019 = -1;
                ((AutoToolModule)instance).count1018 = -1;
                ((AutoToolModule)instance).stamp357 = 0L;
            }

            if (!InteractionRotationState.hasMatch21()) {
                BlockState obj3;
                label63: {
                    HitResult hitResult = ((Minecraft)obj).hitResult;
                    boolean flag = hitResult instanceof BlockHitResult;
                    if (flag) {
                        BlockHitResult obj2 = (BlockHitResult)hitResult;
                        Type type = obj2.getType();
                        Type block = Type.BLOCK;
                        if (type == block) {
                            ClientLevel level = ((Minecraft)obj).level;
                            BlockPos blockPos = obj2.getBlockPos();
                            obj3 = level.getBlockState(blockPos);
                            break label63;
                        }
                    }

                    obj3 = null;
                }

                boolean obj4;
                if (obj3 != null && ((Minecraft)obj).options.keyAttack.isDown() && ((Minecraft)obj).gui.screen() == null) {
                    obj4 = true;
                } else {
                    obj4 = false;
                }

                if (!obj4) {
                    if (Long.compare(((AutoToolModule)instance).stamp357, 0L) == 0) {
                        long obj5 = System.nanoTime();
                        ((AutoToolModule)instance).stamp357 = obj5;
                    }

                    execStep516(instance, obj, false);
                } else {
                    ((AutoToolModule)instance).stamp357 = 0L;
                    if (((AutoToolModule)instance).count1019 < 0) {
                        int obj6 = calcNum158(instance, player, obj3);
                        int selectedSlot = player.getInventory().getSelectedSlot();
                        if (obj6 >= 0 && obj6 != selectedSlot) {
                            if (((AutoToolModule)instance).count1018 < 0) {
                                ((AutoToolModule)instance).count1018 = selectedSlot;
                            }

                            if (obj6 < 9) {
                                player.getInventory().setSelectedSlot(obj6);
                            } else {
                                Object fromInventoryValue = ((AutoToolModule)instance).fromInventorySetting.getValue();
                                if ((Boolean)fromInventoryValue) {
                                    Runnable obj7 = resolveRunnable86((Minecraft)obj, obj6, selectedSlot);
                                    if (InventoryTransactions.run((Minecraft)obj, obj7)) {
                                        ((AutoToolModule)instance).count1019 = obj6;
                                        ((AutoToolModule)instance).count1020 = selectedSlot;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static void execStep516(Object obj, Object obj2, boolean flag) {
        boolean obj3 = flag;
        LocalPlayer player = ((Minecraft)obj2).player;
        if (player != null && ((Minecraft)obj2).gameMode != null) {
            Object obj4 = ((AutoToolModule)obj).state507;
            if (player == obj4) {
                if (((AutoToolModule)obj).count1019 >= 0) {
                    if (!obj3) {
                        long obj5 = ((AutoToolModule)obj).stamp357;
                        if (!ServerActionCooldown.isReady((Minecraft)obj2, obj5)) {
                            return;
                        }
                    }

                    int obj6 = ((AutoToolModule)obj).count1019;
                    int i = ((AutoToolModule)obj).count1020;
                    Runnable task = resolveRunnable239((Minecraft)obj2, obj6, i);
                    if (InventoryTransactions.run((Minecraft)obj2, task)) {
                        ((AutoToolModule)obj).count1019 = -1;
                    } else if (!obj3) {
                        return;
                    }
                }

                if (((AutoToolModule)obj).count1018 >= 0) {
                    Object returnSlotValue = ((AutoToolModule)obj).returnSlotSetting.getValue();
                    if ((Boolean)returnSlotValue) {
                        Inventory inventory = player.getInventory();
                        int i2 = ((AutoToolModule)obj).count1018;
                        inventory.setSelectedSlot(i2);
                    }
                }
            }
        }

        ((AutoToolModule)obj).count1018 = -1;
        ((AutoToolModule)obj).count1019 = -1;
        ((AutoToolModule)obj).count1020 = -1;
        ((AutoToolModule)obj).stamp357 = 0L;
    }

    public static int calcNum158(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Object obj5 = obj3;
        int selectedSlot = ((LocalPlayer)obj2).getInventory().getSelectedSlot();
        ItemStack item = ((LocalPlayer)obj2).getInventory().getItem(selectedSlot);
        if (!evalCheck37(item)) {
            selectedSlot = -1;
        }

        float obj6;
        if (selectedSlot < 0) {
            obj6 = 1.0F;
        } else {
            obj6 = item.getDestroySpeed((BlockState)obj3);
        }

        boolean obj7;
        if (selectedSlot >= 0 && (!((BlockState)obj3).requiresCorrectToolForDrops() || item.isCorrectToolForDrops((BlockState)obj3))) {
            obj7 = true;
        } else {
            obj7 = false;
        }

        Object fromInventoryValue = ((AutoToolModule)obj).fromInventorySetting.getValue();
        boolean flag = (Boolean)fromInventoryValue;
        byte b;
        if (flag) {
            b = 36;
        } else {
            b = 9;
        }

        for (int i = 0; i < b; i++) {
            ItemStack item2 = ((LocalPlayer)obj4).getInventory().getItem(i);
            if (evalCheck37(item2)) {
                float obj8 = item2.getDestroySpeed((BlockState)obj5);
                boolean flag2;
                if (((BlockState)obj5).requiresCorrectToolForDrops() && !item2.isCorrectToolForDrops((BlockState)obj5)) {
                    flag2 = false;
                } else {
                    flag2 = true;
                }

                if (!flag2 || obj7) {
                    if (flag2 != obj7) {
                        continue;
                    }

                    int obj9 = obj8 != obj6 ? (!Float.isNaN(obj8) && !Float.isNaN(obj6) ? Float.compare(obj8, obj6) : -1) : 0;
                    if (obj9 <= 0) {
                        continue;
                    }
                }

                selectedSlot = i;
                obj6 = obj8;
                obj7 = flag2;
            }
        }

        return selectedSlot;
    }

    public static boolean evalCheck37(Object obj) {
        if (((ItemStack)obj).isEmpty()) {
            return false;
        }

        if (!((ItemStack)obj).isDamageableItem()) {
            return true;
        }

        int maxDamage = ((ItemStack)obj).getMaxDamage();
        int damageValue = ((ItemStack)obj).getDamageValue();
        return maxDamage - damageValue > 1;
    }

    public static Runnable makeReturn423(Minecraft mc, int i, int i2) {
        return () -> { AutoToolModule.writeValue509(mc, i, i2); };
    }

    public static Runnable makeReturn424(Minecraft mc, int i, int i2) {
        return () -> { AutoToolModule.writeValue510(mc, i, i2); };
    }

    public static void writeValue509(Minecraft mc, int i, int i2) {
        lmb_tick_0(mc, i, i2);
    }

    public static void writeValue510(Minecraft mc, int i, int i2) {
        lmb_restore_0(mc, i, i2);
    }

}
