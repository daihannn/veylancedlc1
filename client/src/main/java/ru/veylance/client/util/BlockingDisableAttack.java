package ru.veylance.client.util;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleRegistry;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.phys.Vec3;
import ru.veylance.mixin.MultiPlayerGameModeAccessor1;

public final class BlockingDisableAttack {
    private static final int count514 = 4;
    private static Object state220;
    private static int count515;

    private BlockingDisableAttack() {
    }

    public static boolean check86(ItemStack stack) {
        return runStep213(stack);
    }

    public static boolean blocksMelee(LocalPlayer player, LivingEntity living) {
        return blocksMeleeImpl(player, living);
    }

    public static int computeIndex84(LocalPlayer player) {
        return runStep385(player);
    }

    public static boolean check87(LocalPlayer player, LivingEntity living) {
        return runStep120(player, living);
    }

    public static boolean hit(Minecraft var0_arg, LocalPlayer var1_arg, LivingEntity var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        if (((Minecraft)obj).gameMode == null) {
            return false;
        }

        if (!runStep120(obj2, obj3)) {
            return false;
        }

        int obj4 = runStep385(obj2);
        int selectedSlot = ((LocalPlayer)obj2).getInventory().getSelectedSlot();
        int i;
        if (obj4 < 9) {
            i = obj4;
        } else {
            i = selectedSlot;
        }

        Runnable obj5 = resolveRunnable131((Minecraft)obj, (LocalPlayer)obj2, i, (LivingEntity)obj3, selectedSlot);
        if (obj4 < 9) {
            obj5.run();
        } else {
            AbstractContainerMenu containerMenu = ((LocalPlayer)obj2).containerMenu;
            InventoryMenu inventoryMenu = ((LocalPlayer)obj2).inventoryMenu;
            if (containerMenu != inventoryMenu) {
                return false;
            }

            if (!((LocalPlayer)obj2).inventoryMenu.getCarried().isEmpty()) {
                return false;
            }

            Runnable obj6 = resolveRunnable57((Minecraft)obj, obj4, i, (LocalPlayer)obj2);
            ModuleRegistry instance = ModuleRegistry.INSTANCE;
            Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
            InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
            if (inventoryMoveModule != null) {
                if (!InventoryMoveModule.runStep143(inventoryMoveModule, obj, obj6, obj5, obj6)) {
                    return false;
                }
            } else {
                obj6.run();
                obj5.run();
                obj6.run();
                ContainerClickPackets.closeContainer((LocalPlayer)obj2, 0);
            }
        }

        state220 = obj2;
        int tickCount = ((LocalPlayer)obj2).tickCount;
        count515 = tickCount;
        return true;
        }

    private static void lmb_hit_1(Minecraft var0_arg, int i, int i2, LocalPlayer var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        ContainerInput swap = ContainerInput.SWAP;
        gameMode.handleContainerInput(0, i, i2, swap, (Player)obj2);
        }

    private static void lmb_hit_0(Minecraft var0_arg, LocalPlayer var1_arg, int i, LivingEntity var3_arg, int i2) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var3_arg;
        MultiPlayerGameModeAccessor1 gameMode = (MultiPlayerGameModeAccessor1)((Minecraft)obj).gameMode;
        ((LocalPlayer)obj2).getInventory().setSelectedSlot(i);
        gameMode.veylance$syncSelectedSlot();
        ItemStack mainHandItem = ((LocalPlayer)obj2).getMainHandItem();
        ((Minecraft)obj).gameMode.attack((Player)obj2, (Entity)obj3);
        InteractionHand mainHand = InteractionHand.MAIN_HAND;
        SwingAnimation attackAnimation = mainHandItem.getAttackAnimation();
        ((LocalPlayer)obj2).swing(mainHand, attackAnimation, false);
        ClientPacketListener connection = ((LocalPlayer)obj2).connection;
        ServerboundPunchPacket instance = ServerboundPunchPacket.INSTANCE;
        connection.send(instance);
        if (i != i2 && ((LocalPlayer)obj2).getInventory().getSelectedSlot() == i) {
            ((LocalPlayer)obj2).getInventory().setSelectedSlot(i2);
            gameMode.veylance$syncSelectedSlot();
        }
        }

    private static Boolean lmb_blocksMelee_0(DamageSource var0_arg, HolderSet var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Holder holder = ((DamageSource)obj).typeHolder();
        return (Boolean)(((HolderSet)obj2).contains(holder));
        }

    private static Function<HolderSet, Boolean> resolveFunction75(DamageSource damageSource) {
        return makeReturn466(damageSource);
    }

    private static Runnable resolveRunnable131(Minecraft mc, LocalPlayer player, int i, LivingEntity living, int i2) {
        return makeReturn467(mc, player, i, living, i2);
    }

    private static Runnable resolveRunnable57(Minecraft mc, int i, int i2, LocalPlayer player) {
        return makeReturn468(mc, i, i2, player);
    }

    public static boolean blocksMeleeImpl(Object obj, Object obj2) {
        boolean obj3 = obj2 instanceof Player;
        if (!obj3) {
            return false;
        }

        ItemStack itemBlockingWith = ((LivingEntity)obj2).getItemBlockingWith();
        BlocksAttacks blocksAttacks2;
        if (itemBlockingWith == null) {
            blocksAttacks2 = null;
        } else {
            DataComponentType blocksAttacks = DataComponents.BLOCKS_ATTACKS;
            Object obj4 = itemBlockingWith.get(blocksAttacks);
            blocksAttacks2 = (BlocksAttacks)obj4;
        }

        if (blocksAttacks2 == null) {
            return false;
        }

        DamageSource obj5 = ((LocalPlayer)obj).damageSources().playerAttack((Player)obj);
        Optional opt = blocksAttacks2.bypassedBy();
        Function func = resolveFunction75(obj5);
        Optional opt2 = opt.map(func);
        Boolean flag = false;
        Object obj6 = opt2.orElse(flag);
        if ((Boolean)obj6) {
            return false;
        }

        Vec3 obj7 = ((LocalPlayer)obj).position();
        Vec3 vec = ((LivingEntity)obj2).position();
        Vec3 vec2 = obj7.subtract(vec);
        double x = vec2.x;
        double z = vec2.z;
        Vec3 vec3 = new Vec3(x, 0.0, z);
        double d = vec3.lengthSqr();
        int i = d != 1.0E-8 ? (!Double.isNaN(d) && !Double.isNaN(1.0E-8) ? Double.compare(d, 1.0E-8) : 1) : 0;
        double d2;
        if (i < 0) {
            d2 = 0.0;
        } else {
            Vec3 obj8 = vec3.normalize();
            float yHeadRot = ((LivingEntity)obj2).getYHeadRot();
            Vec3 vec4 = Entity.calculateViewVector(0.0F, yHeadRot);
            double d3 = obj8.dot(vec4);
            double d4 = -1.0;
            d2 = Math.acos(Mth.clamp(d3, d4, 1.0));
        }

        float obj9 = blocksAttacks2.resolveBlockedDamage(obj5, 1.0F, d2);
        int i2 = obj9 != 0.0F ? (!Float.isNaN(obj9) && !Float.isNaN(0.0F) ? Float.compare(obj9, 0.0F) : -1) : 0;
        return i2 > 0;
    }

    public static boolean runStep213(Object obj) {
        DataComponentType weapon = DataComponents.WEAPON;
        Object obj2 = ((ItemStack)obj).get(weapon);
        Weapon weapon2 = (Weapon)obj2;
        if (weapon2 == null) {
            return false;
        }

        float obj3 = weapon2.disableBlockingForSeconds();
        int i = obj3 != 0.0F ? (!Float.isNaN(obj3) && !Float.isNaN(0.0F) ? Float.compare(obj3, 0.0F) : -1) : 0;
        return i > 0;
    }

    public static boolean runStep120(Object obj, Object obj2) {
        if (state220 == obj) {
            int tickCount = ((LocalPlayer)obj).tickCount;
            int i = count515;
            if (tickCount >= i) {
                int tickCount2 = ((LocalPlayer)obj).tickCount;
                int i2 = count515;
                if (tickCount2 - i2 < 4) {
                    boolean obj3 = true;
                    return !obj3
                        && !((LocalPlayer)obj).isUsingItem()
                        && !((LocalPlayer)obj).isHandsBusy()
                        && blocksMeleeImpl(obj, obj2)
                        && runStep385(obj) >= 0;
                }
            }
        }

        boolean obj3 = false;
        return !obj3
            && !((LocalPlayer)obj).isUsingItem()
            && !((LocalPlayer)obj).isHandsBusy()
            && blocksMeleeImpl(obj, obj2)
            && runStep385(obj) >= 0;
    }

    public static int runStep385(Object obj) {
        Object obj2 = obj;
        int selectedSlot = ((LocalPlayer)obj).getInventory().getSelectedSlot();
        if (runStep213(((LocalPlayer)obj).getMainHandItem())) {
            return selectedSlot;
        }

        for (int i = 0; i < 36; i++) {
            if (runStep213(((LocalPlayer)obj2).getInventory().getItem(i))) {
                return i;
            }
        }

        return -1;
    }

    public static Function<HolderSet, Boolean> makeReturn466(DamageSource damageSource) {
        return (_p0) -> BlockingDisableAttack.readValue896(damageSource, (HolderSet)_p0);
    }

    public static Runnable makeReturn467(Minecraft mc, LocalPlayer player, int i, LivingEntity living, int i2) {
        return () -> { BlockingDisableAttack.writeValue556(mc, player, i, living, i2); };
    }

    public static Runnable makeReturn468(Minecraft mc, int i, int i2, LocalPlayer player) {
        return () -> { BlockingDisableAttack.writeValue557(mc, i, i2, player); };
    }

    public static Boolean readValue896(DamageSource damageSource, HolderSet holderSet) {
        return lmb_blocksMelee_0(damageSource, holderSet);
    }

    public static void writeValue556(Minecraft mc, LocalPlayer player, int i, LivingEntity living, int i2) {
        lmb_hit_0(mc, player, i, living, i2);
    }

    public static void writeValue557(Minecraft mc, int i, int i2, LocalPlayer player) {
        lmb_hit_1(mc, i, i2, player);
    }

}
