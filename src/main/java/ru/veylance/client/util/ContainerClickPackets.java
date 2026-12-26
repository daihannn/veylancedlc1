package ru.veylance.client.util;

import com.google.common.primitives.Shorts;
import com.google.common.primitives.SignedBytes;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.HashedStack;
import net.minecraft.network.HashedPatchMap.HashGenerator;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class ContainerClickPackets {
    private ContainerClickPackets() {
    }

    public static void click(LocalPlayer player, Slot slot, int button, ContainerInput input, boolean applyLocally) {
        clickImpl(player, slot, button, input, applyLocally);
    }

    public static void swapOffhand(LocalPlayer player_arg, Slot slot_arg, boolean applyLocally) {
        Object player = player_arg;
        Object slot = slot_arg;
        ContainerInput swap = ContainerInput.SWAP;
        clickImpl(player, slot, 40, swap, applyLocally);
        }

    public static void swapSlots(LocalPlayer player_arg, Slot var1_arg, int targetSlot, boolean applyLocally) {
        Object player = player_arg;
        Object obj = var1_arg;
        if (obj != null && ((Slot)obj).index != targetSlot) {
            AbstractContainerMenu containerMenu = ((LocalPlayer)player).containerMenu;
            int i = containerMenu.slots.size() - 10;
            Slot slot = containerMenu.getSlot(targetSlot);
            if (((Slot)obj).index >= i && i == 36) {
                int obj2 = ((Slot)obj).index - i;
                ContainerInput swap = ContainerInput.SWAP;
                clickImpl(player, slot, obj2, swap, applyLocally);
            } else {
                ContainerInput swap2 = ContainerInput.SWAP;
                clickImpl(player, obj, 8, swap2, applyLocally);
                ContainerInput swap3 = ContainerInput.SWAP;
                clickImpl(player, slot, 8, swap3, applyLocally);
                ContainerInput swap4 = ContainerInput.SWAP;
                clickImpl(player, obj, 8, swap4, applyLocally);
            }
        }
        }

    public static void sendClick(LocalPlayer player_arg, int containerId, int slot, int button, ContainerInput input_arg) {
        Object player = player_arg;
        Object input = input_arg;
        ClientPacketListener connection = ((LocalPlayer)player).connection;
        ItemStack carried = ((LocalPlayer)player).containerMenu.getCarried();
        Object clickPacketResult = clickPacketImpl(player, containerId, slot, button, input, carried);
        connection.send((Packet<?>)clickPacketResult);
        }

    public static void sendClickWithState(LocalPlayer player_arg, int containerId, int stateId, int slot, int button, ContainerInput input_arg) {
        Object player = player_arg;
        Object input = input_arg;
        ClientPacketListener connection = ((LocalPlayer)player).connection;
        ItemStack carried = ((LocalPlayer)player).containerMenu.getCarried();
        Object clickPacketWithStateResult = clickPacketWithStateImpl(player, containerId, stateId, slot, button, input, carried);
        connection.send((Packet<?>)clickPacketWithStateResult);
        }

    public static ServerboundContainerClickPacket clickPacket(
        LocalPlayer player, int containerId, int slot, int button, ContainerInput input, ItemStack carried
    ) {
        return (ServerboundContainerClickPacket)clickPacketImpl(player, containerId, slot, button, input, carried);
    }

    public static ServerboundContainerClickPacket clickPacketWithState(
        LocalPlayer player, int containerId, int stateId, int slot, int button, ContainerInput input, ItemStack carried
    ) {
        return (ServerboundContainerClickPacket)clickPacketWithStateImpl(player, containerId, stateId, slot, button, input, carried);
    }

    public static void closeContainer(LocalPlayer player_arg, int containerId) {
        Object player = player_arg;
        ClientPacketListener connection = ((LocalPlayer)player).connection;
        ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(containerId);
        connection.send(serverboundContainerClosePacket);
        }

    public static void clickImpl(Object player, Object slot, int button, Object input, boolean applyLocally) {
        boolean obj = applyLocally;
        if (slot != null) {
            AbstractContainerMenu containerMenu = ((LocalPlayer)player).containerMenu;
            if (obj) {
                int index = ((Slot)slot).index;
                containerMenu.clicked(index, button, (ContainerInput)input, (Player)player);
            }

            ClientPacketListener connection = ((LocalPlayer)player).connection;
            int containerId = containerMenu.containerId;
            int index2 = ((Slot)slot).index;
            ItemStack carried = containerMenu.getCarried();
            Object clickPacketResult = clickPacketImpl(player, containerId, index2, button, input, carried);
            connection.send((Packet<?>)clickPacketResult);
        }
    }

    public static Object clickPacketWithStateImpl(Object player, int containerId, int stateId, int slot, int button, Object input, Object carried) {
        HashGenerator obj = ((LocalPlayer)player).connection.decoratedHashOpsGenenerator();
        HashedStack hashedStack = HashedStack.create((ItemStack)carried, obj);
        short s = Shorts.checkedCast(slot);
        byte b = SignedBytes.checkedCast(button);
        Int2ObjectMap int2ObjectMap = Int2ObjectMaps.emptyMap();
        return new ServerboundContainerClickPacket(containerId, stateId, s, b, (ContainerInput)input, int2ObjectMap, hashedStack);
    }

    public static Object clickPacketImpl(Object player, int containerId, int slot, int button, Object input, Object carried) {
        return clickPacketWithStateImpl(player, containerId, 0, slot, button, input, carried);
    }

}
