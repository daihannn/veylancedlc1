package ru.veylance.client.module.movement;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.SliderSetting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

public final class SpearBoostModule extends ClientModule {
    private final KeyBindSetting boostBindSetting;
    private final SliderSetting intervalSetting;
    private boolean enabled367;
    private Object state490;
    private Object state491;
    private boolean enabled368;
    private int count965;
    private int count966;
    private boolean enabled369;
    private int count967;

    public SpearBoostModule() {
        super("spearboost", "SpearBoost", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
        this.boostBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("boostBind", "Boost bind"));
        this.intervalSetting = (SliderSetting)this.addSetting(new SliderSetting("interval", "Interval", 1, 20, 1, 4, "ticks"));
        this.count965 = -1;
        this.count966 = -1073741824;
        this.count967 = -1;
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void update145(Minecraft var1_arg, int i, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (((SpearBoostModule)obj).boostBindSetting.getKeyCode() >= 0) {
            int keyCode = ((SpearBoostModule)obj).boostBindSetting.getKeyCode();
            if (i == keyCode) {
                if (i2 == 1 && KeybindNames.isValidBind(i)) {
                    ((SpearBoostModule)obj).enabled367 = true;
                    ((SpearBoostModule)obj).enabled368 = false;
                    return;
                }

                if (i2 == 0) {
                    ((SpearBoostModule)obj).enabled367 = false;
                }

                return;
            }
        }
        }

    public void update144(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        LocalPlayer player2;
        label87: {
            player2 = ((Minecraft)obj2).player;
            Object obj3 = ((SpearBoostModule)obj).state490;
            if (player2 == obj3) {
                ClientPacketListener connection = ((Minecraft)obj2).getConnection();
                Object obj4 = ((SpearBoostModule)obj).state491;
                if (connection == obj4) {
                    break label87;
                }
            }

            ((SpearBoostModule)obj).state490 = player2;
            ClientPacketListener connection2 = ((Minecraft)obj2).getConnection();
            ((SpearBoostModule)obj).state491 = connection2;
            ((SpearBoostModule)obj).count965 = -1;
            ((SpearBoostModule)obj).count966 = -1073741824;
            ((SpearBoostModule)obj).enabled369 = false;
            ((SpearBoostModule)obj).count967 = -1;
        }

        if (((SpearBoostModule)obj).isEnabled()
            && ((SpearBoostModule)obj).enabled367
            && player2 != null
            && ((Minecraft)obj2).gameMode != null
            && ((Minecraft)obj2).gui.screen() == null
            && player2.isAlive()
            && !player2.isSpectator()
            && !player2.isUsingItem()) {
            int obj5 = calcNum142(obj2, player2);
            if (obj5 < 0) {
                execStep523(obj, player2, "нужно копьё с зачарованием «Тычок» (Lunge) в хотбаре — без него сервер не толкает");
                execStep92(obj, obj2);
                execStep35(obj, obj2);
            } else {
                if (player2.getFoodData().getFoodLevel() <= 6) {
                    execStep523(obj, player2, "еды должно быть больше 6 — иначе сервер не даёт рывок");
                }

                Connection connection3 = player2.connection.getConnection();
                if (((SpearBoostModule)obj).enabled369) {
                    int obj6 = ((SpearBoostModule)obj).count967;
                    ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket = new ServerboundSetCarriedItemPacket(obj6);
                    connection3.send(serverboundSetCarriedItemPacket);
                    ((SpearBoostModule)obj).enabled369 = false;
                } else {
                    Inventory inventory = player2.getInventory();
                    int selectedSlot = inventory.getSelectedSlot();
                    if (selectedSlot != obj5) {
                        double obj7 = calcScalar135(inventory.getItem(selectedSlot));
                        int i = obj7 != 3.999999 ? (!Double.isNaN(obj7) && !Double.isNaN(3.999999) ? Double.compare(obj7, 3.999999) : 1) : 0;
                        if (i >= 0) {
                            if (player2.getFoodData().getFoodLevel() > 6 && !player2.isInWater() && !player2.isFallFlying() && !player2.isPassenger()) {
                                int tickCount = player2.tickCount;
                                int i2 = ((SpearBoostModule)obj).count966;
                                int i3 = tickCount - i2;
                                Object intervalValue = ((SpearBoostModule)obj).intervalSetting.getValue();
                                int i4 = Math.round(((Integer)intervalValue).intValue());
                                int i5 = Math.max(2, i4);
                                if (i3 < i5) {
                                    return;
                                }

                                ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket2 = new ServerboundSetCarriedItemPacket(obj5);
                                connection3.send(serverboundSetCarriedItemPacket2);
                                Action stab = Action.STAB;
                                BlockPos zero = BlockPos.ZERO;
                                Direction down = Direction.DOWN;
                                ServerboundPlayerActionPacket serverboundPlayerActionPacket = new ServerboundPlayerActionPacket(stab, zero, down);
                                connection3.send(serverboundPlayerActionPacket);
                                ServerboundPunchPacket instance = ServerboundPunchPacket.INSTANCE;
                                connection3.send(instance);
                                ((SpearBoostModule)obj).enabled369 = true;
                                ((SpearBoostModule)obj).count967 = selectedSlot;
                                int tickCount2 = player2.tickCount;
                                ((SpearBoostModule)obj).count966 = tickCount2;
                                ItemStack item = inventory.getItem(obj5);
                                InteractionHand mainHand = InteractionHand.MAIN_HAND;
                                SwingAnimation attackAnimation = inventory.getItem(selectedSlot).getAttackAnimation();
                                player2.swing(mainHand, attackAnimation, false);
                                DataComponentType piercingWeapon = DataComponents.PIERCING_WEAPON;
                                Object obj9 = item.get(piercingWeapon);
                                PiercingWeapon piercingWeapon2 = (PiercingWeapon)obj9;
                                if (piercingWeapon2 != null) {
                                    piercingWeapon2.makeSound(player2);
                                }

                                return;
                            }

                            return;
                        }
                    }

                    int obj8 = calcNum124(player2, obj5);
                    if (obj8 >= 0) {
                        if (((SpearBoostModule)obj).count965 < 0) {
                            ((SpearBoostModule)obj).count965 = selectedSlot;
                        }

                        inventory.setSelectedSlot(obj8);
                    }
                }
            }
        } else {
            execStep92(obj, obj2);
            execStep35(obj, obj2);
        }
        }

    public static void onDisableImpl(Object instance) {
        ((SpearBoostModule)instance).enabled367 = false;
        Minecraft minecraft = Minecraft.getInstance();
        execStep35(instance, minecraft);
        Minecraft minecraft2 = Minecraft.getInstance();
        execStep92(instance, minecraft2);
    }

    public static void execStep35(Object obj, Object obj2) {
        if (((SpearBoostModule)obj).enabled369) {
            ((SpearBoostModule)obj).enabled369 = false;
            LocalPlayer player = ((Minecraft)obj2).player;
            if (player != null && player.connection != null) {
                Connection connection = player.connection.getConnection();
                int selectedSlot = player.getInventory().getSelectedSlot();
                ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket = new ServerboundSetCarriedItemPacket(selectedSlot);
                connection.send(serverboundSetCarriedItemPacket);
                return;
            }
        }
    }

    public static void execStep92(Object obj, Object obj2) {
        if (((SpearBoostModule)obj).count965 >= 0) {
            if (((Minecraft)obj2).player != null) {
                Inventory inventory = ((Minecraft)obj2).player.getInventory();
                int i = ((SpearBoostModule)obj).count965;
                inventory.setSelectedSlot(i);
            }

            ((SpearBoostModule)obj).count965 = -1;
        }
    }

    public static void execStep523(Object obj, Object obj2, Object obj3) {
        if (!((SpearBoostModule)obj).enabled368) {
            ((SpearBoostModule)obj).enabled368 = true;
            MutableComponent component = Component.literal(("§e[SpearBoost] §c" + obj3));
            ((LocalPlayer)obj2).sendSystemMessage(component);
        }
    }

    public static int calcNum124(Object obj, int i) {
        Object obj2 = obj;
        int i2 = i;

        for (int i3 = 0; i3 < 9; i3++) {
            if (i3 != i2) {
                double obj3 = calcScalar135(((LocalPlayer)obj2).getInventory().getItem(i3));
                int i4 = obj3 != 3.999999 ? (!Double.isNaN(obj3) && !Double.isNaN(3.999999) ? Double.compare(obj3, 3.999999) : -1) : 0;
                if (i4 >= 0) {
                    return i3;
                }
            }
        }

        return -1;
    }

    public static int calcNum142(Object obj, Object obj2) {
        Object obj3 = obj2;
        RegistryAccess registryAccess2 = ((Minecraft)obj).level.registryAccess();
        ResourceKey enchantment = Registries.ENCHANTMENT;
        Registry registry = registryAccess2.lookupOrThrow(enchantment);
        ResourceKey lunge = Enchantments.LUNGE;
        Object obj4 = registry.get(lunge).orElse(null);
        Reference reference = (Reference)obj4;
        int i = -1;
        int i2 = 0;
        double d = 0.0;

        for (int i3 = 0; i3 < 9; i3++) {
            ItemStack item = ((LocalPlayer)obj3).getInventory().getItem(i3);
            DataComponentType piercingWeapon = DataComponents.PIERCING_WEAPON;
            boolean flag = item.has(piercingWeapon);
            if (flag) {
                int obj5;
                if (reference == null) {
                    obj5 = 0;
                } else {
                    obj5 = EnchantmentHelper.getItemEnchantmentLevel(reference, item);
                }

                double obj6 = calcScalar135(item);
                if (obj5 <= i2) {
                    if (obj5 != i2 || obj5 <= 0) {
                        continue;
                    }

                    double obj7 = d + 1.0E-6;
                    int i4 = obj6 != obj7 ? (!Double.isNaN(obj6) && !Double.isNaN(obj7) ? Double.compare(obj6, obj7) : -1) : 0;
                    if (i4 <= 0) {
                        continue;
                    }
                }

                i = i3;
                i2 = obj5;
                d = obj6;
            }
        }

        return i;
    }

    public static double calcScalar135(Object obj) {
        DataComponentType attributeModifiers = DataComponents.ATTRIBUTE_MODIFIERS;
        ItemAttributeModifiers empty = ItemAttributeModifiers.EMPTY;
        Object orDefault = ((ItemStack)obj).getOrDefault(attributeModifiers, empty);
        ItemAttributeModifiers itemAttributeModifiers = (ItemAttributeModifiers)orDefault;
        double d = 4.0;

        for (Object obj2 : itemAttributeModifiers.modifiers()) {
            Entry obj3 = (Entry)obj2;
            Holder holder = obj3.attribute();
            Holder attackSpeed = Attributes.ATTACK_SPEED;
            if (holder.is(attackSpeed)) {
                double obj4 = obj3.modifier().amount();
                d += obj4;
            }
        }

        return d;
    }
}
