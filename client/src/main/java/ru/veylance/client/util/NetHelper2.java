package ru.veylance.client.util;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.HashedStack;
import net.minecraft.network.HashedPatchMap.HashGenerator;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class NetHelper2 {
    private NetHelper2() {
    }

    public static void process257(int i, int i2, ContainerInput var2_arg) {
        Object obj = var2_arg;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player != null && minecraft.getConnection() != null) {
            player.containerMenu.clicked(i, i2, (ContainerInput)obj, player);
            ItemStack stack = player.containerMenu.getCarried().copy();
            sendImpl(i, i2, obj, stack);
        }
        }

    public static void send(int i, int i2, ContainerInput containerInput, ItemStack stack) {
        sendImpl(i, i2, containerInput, stack);
    }

    public static void resync() {
        resyncImpl();
    }

    public static int computeIndex130(int i) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return -1;
        }

        InventoryMenu inventoryMenu = player.inventoryMenu;
        Inventory inventory = player.getInventory();
        return inventoryMenu.findSlot(inventory, i).orElse(-1);
        }

    private static int lmb_resync_1(Slot var0_arg) {
        Object obj = var0_arg;
        return ((Slot)obj).index;
        }

    private static boolean lmb_resync_0(Slot var0_arg) {
        Object obj = var0_arg;
        boolean empty = ((Slot)obj).getItem().isEmpty();
        return !empty;
        }

    private static Predicate<Slot> resolvePredicate124() {
        return ((Predicate)((_p0) -> NetHelper2.readValue454((Slot)_p0)));
    }

    private static ToIntFunction resolveToIntFunction4() {
        return ((ToIntFunction)((_p0) -> NetHelper2.readValue455((Slot)_p0)));
    }

    public static void sendImpl(int i, int i2, Object obj, Object obj2) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        ClientPacketListener connection = minecraft.getConnection();
        if (player != null && connection != null) {
            int containerId = player.containerMenu.containerId;
            short s = (short)i;
            byte b = (byte)i2;
            Int2ObjectMap int2ObjectMap = Int2ObjectMaps.emptyMap();
            HashGenerator hashGenerator = connection.decoratedHashOpsGenenerator();
            HashedStack hashedStack = HashedStack.create((ItemStack)obj2, hashGenerator);
            ServerboundContainerClickPacket serverboundContainerClickPacket = new ServerboundContainerClickPacket(
                containerId, 0, s, b, (ContainerInput)obj, int2ObjectMap, hashedStack
            );
            connection.send(serverboundContainerClickPacket);
            if (containerId == 0 && minecraft.gui.screen() == null) {
                ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(0);
                connection.send(serverboundContainerClosePacket);
            }
        }
    }

    public static void resyncImpl() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            DefaultedRegistry item = BuiltInRegistries.ITEM;
            int i = ThreadLocalRandom.current().nextInt(1, 101);
            Object obj = item.byId(i);
            ItemStack defaultInstance = ((Item)obj).getDefaultInstance();
            Stream stream2 = player.containerMenu.slots.stream();
            Predicate pred = resolvePredicate124();
            Stream stream3 = stream2.filter(pred);
            ToIntFunction toIntFunction = resolveToIntFunction4();
            int i2 = stream3.mapToInt(toIntFunction).findFirst().orElse(0);
            ContainerInput pickupAll = ContainerInput.PICKUP_ALL;
            sendImpl(i2, 0, pickupAll, defaultInstance);
        }
    }

    public static boolean readValue454(Slot slot) {
        return lmb_resync_0(slot);
    }

    public static int readValue455(Slot slot) {
        return lmb_resync_1(slot);
    }
}
