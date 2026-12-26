package ru.veylance.client.util;

import io.netty.channel.ChannelFutureListener;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import ru.veylance.mixin.MultiPlayerGameModeAccessor3;

public final class HotbarSlotSync {
    private HotbarSlotSync() {
    }

    public static void sync(Minecraft minecraft, int slot) {
        syncImpl(minecraft, slot);
    }

    public static void syncImpl(Object minecraft, int slot) {
        if (((Minecraft)minecraft).player != null && ((Minecraft)minecraft).gameMode != null) {
            MultiPlayerGameModeAccessor3 gameMode = (MultiPlayerGameModeAccessor3)((Minecraft)minecraft).gameMode;
            if (gameMode.get_carried_slot() != slot) {
                Connection connection = ((Minecraft)minecraft).player.connection.getConnection();
                ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket = new ServerboundSetCarriedItemPacket(slot);
                connection.send(serverboundSetCarriedItemPacket, (ChannelFutureListener)null, true);
                gameMode.set_carried_slot(slot);
            }
        }
    }

    public static boolean evalCheck116(Object obj, Object obj2) {
        Object obj3 = obj2;
        int i = -1;
        int i2 = 0;

        for (int i3 = 0; i3 < 9; i3++) {
            ItemStack item = ((LocalPlayer)obj3).getInventory().getItem(i3);
            int i4 = 0;

            for (Object obj4 : item.getEnchantments().entrySet()) {
                Entry obj5 = (Entry)obj4;
                Object key = obj5.getKey();
                Holder holder = (Holder)key;
                ResourceKey fortune = Enchantments.FORTUNE;
                if (holder.is(fortune)) {
                    int intValue = obj5.getIntValue();
                    int i5 = 10 + intValue;
                    i4 = Math.max(i4, i5);
                } else {
                    Object key2 = obj5.getKey();
                    Holder holder2 = (Holder)key2;
                    ResourceKey silkTouch = Enchantments.SILK_TOUCH;
                    if (holder2.is(silkTouch)) {
                        i4 = Math.max(i4, 5);
                    }
                }
            }

            if (i4 > i2) {
                i2 = i4;
                i = i3;
            }
        }

        if (i < 0) {
            return false;
        }

        if (((LocalPlayer)obj3).getInventory().getSelectedSlot() == i) {
            return false;
        }

        ((LocalPlayer)obj3).getInventory().setSelectedSlot(i);
        sync((Minecraft)obj, i);
        return true;
    }
}
