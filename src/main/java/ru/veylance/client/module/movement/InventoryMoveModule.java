package ru.veylance.client.module.movement;
import ru.veylance.client.gui.AutoSwapScreen;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.gui.ClickGuiScreen;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.InventoryActionSequence;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.gui.PotionSelectionScreen;
import ru.veylance.client.gui.RotationEditorScreen;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import java.lang.reflect.Array;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.network.HashedStack;
import net.minecraft.network.HashedPatchMap.HashGenerator;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec2;
import org.lwjgl.sdl.SDLMouse;
import ru.veylance.mixin.ClientInputAccessor;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class InventoryMoveModule extends ClientModule {
    private static final int count951 = -65536;
    private static final int count952 = 1073741824;
    private static final long stamp321 = 5000000000L;
    private static final long stamp322 = 250000000L;
    private static final int count953 = 64;
    private static final int count954 = 3;
    private static final long stamp323 = 150000000L;
    private static final long stamp324 = 2000000000L;
    private final ChoiceSetting modeSetting;
    private final Deque deque4;
    private final Deque deque5;
    private final Deque deque6;
    private boolean enabled346;
    private int count955;
    private boolean enabled347;
    private long stamp325;
    private Object state482;
    private boolean enabled348;
    private long stamp326;
    private long stamp327;
    private boolean enabled349;
    private boolean enabled350;
    private long stamp328;
    private long stamp329;
    private long stamp330;
    private Object state483;
    private int count956;
    private Object state484;
    private Object state485;
    private Object state486;
    private Object state487;
    private boolean enabled351;
    private boolean enabled352;
    private boolean enabled353;
    private boolean enabled354;
    private boolean enabled355;
    private int count957;
    private boolean enabled356;
    private long stamp331;
    private long stamp332;
    private long stamp333;
    private boolean enabled357;
    private long stamp334;

    public InventoryMoveModule() {
        super("inventorymove", "InventoryMove", ModuleCategory.MOVEMENT, "hud-boot", 80.0F, false);
        List list = List.of("FunTime", "HolyWorld", "Spooky", "Grim", "DonutSMP");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", list, "FunTime"));
        this.deque4 = new ArrayDeque();
        this.deque5 = new ArrayDeque();
        this.deque6 = new ArrayDeque();
        this.count957 = -1;
        this.stamp334 = System.nanoTime();
    }

    public ChoiceSetting resolveChoiceSetting7() {
        Object obj = this;
        return (ChoiceSetting)(((InventoryMoveModule)obj).modeSetting);
        }

    public boolean check223(Minecraft mc) {
        return runStep264(this, mc);
    }

    public boolean check228(LocalPlayer player) {
        return runStep33(this, player);
    }

    public void update138(Minecraft mc) {
        execStep235(this, mc);
    }

    public void update141(Minecraft mc) {
        execStep484(this, mc);
    }

    public boolean check227() {
        return runStep384(this);
    }

    public long computeKey15() {
        Object obj = this;
        return ((InventoryMoveModule)obj).stamp331;
        }

    public long computeKey14() {
        return runStep122(this);
    }

    public long computeKey16() {
        return runStep96(this);
    }

    public boolean check230(Minecraft mc, Runnable task) {
        return runStep353(this, mc, task);
    }

    public boolean check231(Minecraft mc, Runnable task) {
        return runStep36(this, mc, task);
    }

    public boolean check224(Minecraft mc) {
        return runStep102(this, mc);
    }

    public boolean check229(Minecraft mc, Runnable task, Runnable task2, Runnable task3) {
        return runStep143(this, mc, task, task2, task3);
    }

    public boolean isValid13(Minecraft mc, Runnable task, Runnable task2, Runnable task3, boolean flag) {
        return runStep109(this, mc, task, task2, task3, flag);
    }

    public boolean isValid12(Minecraft var1_arg, ClientPacketListener var2_arg, Packet var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        if (!((InventoryMoveModule)obj).enabled351 && ((InventoryMoveModule)obj).isEnabled()) {
            execStep120(obj, obj2);
            Object obj5 = ((InventoryMoveModule)obj).state487;
            if (obj3 == obj5 && ((InventoryMoveModule)obj).state485 != null && !((LocalPlayer)((InventoryMoveModule)obj).state485).isDeadOrDying()) {
                if (evalCheck200(obj)) {
                    boolean obj6 = obj4 instanceof ServerboundContainerClickPacket;
                    if (obj6 && ((ServerboundContainerClickPacket)obj4).containerId() == 0) {
                        AbstractContainerMenu containerMenu = ((LocalPlayer)((InventoryMoveModule)obj).state485).containerMenu;
                        InventoryMenu inventoryMenu = ((LocalPlayer)((InventoryMoveModule)obj).state485).inventoryMenu;
                        if (containerMenu == inventoryMenu) {
                            execStep322(obj);
                        }
                    }
                }

                if (((InventoryMoveModule)obj).enabled353) {
                    ((InventoryMoveModule)obj).deque4.addLast(obj4);
                    return true;
                }

                boolean obj7 = obj4 instanceof ServerboundPongPacket;
                if (obj7) {
                    int id = ((ServerboundPongPacket)obj4).getId();
                    execStep557(obj, id);
                    return false;
                }

                if (!((InventoryMoveModule)obj).deque5.isEmpty()) {
                    boolean obj8 = obj4 instanceof ServerboundPlayerActionPacket;
                    if (obj8) {
                        Action action = ((ServerboundPlayerActionPacket)obj4).getAction();
                        Action swapItemWithOffhand = Action.SWAP_ITEM_WITH_OFFHAND;
                        if (action == swapItemWithOffhand) {
                            return true;
                        }
                    }
                }

                boolean obj9 = obj4 instanceof ServerboundContainerClosePacket;
                if (obj9) {
                    ServerboundContainerClosePacket obj10 = (ServerboundContainerClosePacket)obj4;
                    if (obj10.getContainerId() == 0) {
                        if (((InventoryMoveModule)obj).deque4.isEmpty()) {
                            if (!((InventoryMoveModule)obj).enabled357) {
                                return true;
                            }

                            ((InventoryMoveModule)obj).enabled357 = false;
                            execStep878(obj);
                            return false;
                        }

                        ((InventoryMoveModule)obj).enabled357 = false;
                        Deque deque = ((InventoryMoveModule)obj).deque5;
                        Deque deque2 = ((InventoryMoveModule)obj).deque4;
                        Object obj11 = resolveObject43(obj);
                        boolean flag = ((LocalPlayer)((InventoryMoveModule)obj).state485).onGround();
                        boolean inWater = ((LocalPlayer)((InventoryMoveModule)obj).state485).isInWater();
                        InventoryActionSequence inventoryActionSequence = new InventoryActionSequence(
                            deque2, obj10, (InventoryActionSequence.Mode)obj11, flag, inWater
                        );
                        deque.addLast(inventoryActionSequence);
                        ((InventoryMoveModule)obj).deque4.clear();
                        ((InventoryMoveModule)obj).enabled355 = false;
                        ((InventoryMoveModule)obj).enabled354 = true;
                        return true;
                    }
                }

                boolean obj15;
                label120: {
                    label149: {
                        boolean obj12 = obj4 instanceof ServerboundContainerClickPacket;
                        if (!obj12 || ((ServerboundContainerClickPacket)obj4).containerId() != 0) {
                            boolean obj13 = obj4 instanceof ServerboundPlaceRecipePacket;
                            if (!obj13 || ((ServerboundPlaceRecipePacket)obj4).containerId() != 0) {
                                if (!((InventoryMoveModule)obj).enabled352) {
                                    break label149;
                                }

                                boolean obj14 = obj4 instanceof ServerboundSelectBundleItemPacket;
                                if (!obj14) {
                                    break label149;
                                }
                            }
                        }

                        obj15 = true;
                        break label120;
                    }

                    obj15 = false;
                }

                label105:
                if (obj15) {
                    if (!((InventoryMoveModule)obj).enabled352) {
                        boolean obj16 = ((Minecraft)obj2).gui.screen() instanceof InventoryScreen;
                        if (!obj16) {
                            break label105;
                        }
                    }

                    AbstractContainerMenu containerMenu2 = ((LocalPlayer)((InventoryMoveModule)obj).state485).containerMenu;
                    InventoryMenu inventoryMenu2 = ((LocalPlayer)((InventoryMoveModule)obj).state485).inventoryMenu;
                    if (containerMenu2 == inventoryMenu2) {
                        if (!((InventoryMoveModule)obj).enabled352 && ((InventoryMoveModule)obj).deque4.isEmpty() && ((InventoryMoveModule)obj).deque5.isEmpty()) {
                            boolean obj17 = evalCheck41(obj, obj2);
                            if (obj17 && (!evalCheck200(obj) || evalCheck193(obj, obj4))) {
                                ((InventoryMoveModule)obj).enabled357 = true;
                                boolean flag2 = obj4 instanceof ServerboundContainerClickPacket;
                                if (flag2) {
                                    ((InventoryMoveModule)obj).state482 = obj4;
                                }

                                return false;
                            }
                        }

                        ((InventoryMoveModule)obj).deque4.addLast(obj4);
                        return true;
                    }
                }

                if (obj15 && ((InventoryMoveModule)obj).deque4.isEmpty()) {
                    ((InventoryMoveModule)obj).enabled357 = true;
                }

                boolean obj18 = obj4 instanceof ServerboundContainerClickPacket;
                if (obj18 && ((ServerboundContainerClickPacket)obj4).containerId() == 0) {
                    ((InventoryMoveModule)obj).state482 = obj4;
                }

                return false;
            } else {
                return false;
            }
        } else {
            return false;
        }
        }

    public void reset30(Packet var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = ((InventoryMoveModule)obj).state482;
        if (obj2 == obj3) {
            ((InventoryMoveModule)obj).state482 = null;
            execStep710(obj);
        }
        }

    public boolean check226(ClientboundContainerSetContentPacket var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = obj;
        ((InventoryMoveModule)obj).enabled348 = false;
        long l = System.nanoTime();
        ((InventoryMoveModule)obj).stamp330 = l;
        List list = ((ClientboundContainerSetContentPacket)obj2).items();
        boolean flag = evalCheck313(obj, list);
        if (!flag) {
            ((InventoryMoveModule)obj).state483 = null;
        } else if (((InventoryMoveModule)obj).enabled350) {
            int obj4 = ((ClientboundContainerSetContentPacket)obj2).items().size();
            ArrayList list2 = new ArrayList(obj4);
            ((InventoryMoveModule)obj).state483 = list2;

            for (Object obj5 : ((ClientboundContainerSetContentPacket)obj2).items()) {
                ItemStack obj6 = (ItemStack)obj5;
                Object obj7 = ((InventoryMoveModule)obj3).state483;
                ItemStack stack = obj6.copy();
                ((List)obj7).add(stack);
            }

            int obj8 = ((ClientboundContainerSetContentPacket)obj2).stateId();
            ((InventoryMoveModule)obj3).count956 = obj8;
            ((InventoryMoveModule)obj3).state484 = null;
        }

        return flag;
        }

    public boolean check225(ItemStack var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (!((InventoryMoveModule)obj).enabled348) {
            return false;
        }

        ((InventoryMoveModule)obj).enabled348 = false;
        long l = System.nanoTime();
        long l2 = ((InventoryMoveModule)obj).stamp326;
        if (Long.compare(l - l2, 0L) >= 0) {
            return false;
        }

        if (((InventoryMoveModule)obj).state483 != null) {
            ItemStack obj3 = ((ItemStack)obj2).copy();
            ((InventoryMoveModule)obj).state484 = obj3;
        }

        return true;
        }

    public void update137(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (((InventoryMoveModule)obj).isEnabled()) {
            execStep120(obj, obj2);
            ((InventoryMoveModule)obj).enabled354 = false;
            execStep159(obj, obj2);
        }
        }

    public void update142(Minecraft mc) {
        execStep159(this, mc);
    }

    public void update135(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        execStep408(obj, obj2, true);
        }

    public void update136(LocalPlayer var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (runStep33(obj, obj2)) {
            execStep465(obj, obj2);
        }
        }

    public void update139(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        boolean flag;
        label32: {
            execStep120(obj, obj2);
            if (((InventoryMoveModule)obj).enabled355) {
                int obj4 = ((InventoryMoveModule)obj).count957;
                int tickCount = ((LocalPlayer)obj3).tickCount;
                if (obj4 == tickCount) {
                    flag = true;
                    break label32;
                }
            }

            flag = false;
        }

        ((InventoryMoveModule)obj).enabled355 = false;
        ((InventoryMoveModule)obj).count957 = -1;
        if (((InventoryMoveModule)obj).state485 == obj3
            && runStep33(obj, obj3)
            && flag
            && ((InventoryMoveModule)obj).state487 != null
            && ((ClientPacketListener)((InventoryMoveModule)obj).state487).hasClientLoaded()) {
            Object obj5 = ((InventoryMoveModule)obj).deque5.peekFirst();
            InventoryActionSequence inventoryActionSequence = (InventoryActionSequence)obj5;
            if (inventoryActionSequence != null && !((InventoryMoveModule)obj).enabled354 && !InventoryActionSequence.hasStartedImpl(inventoryActionSequence)) {
                long obj6 = System.nanoTime();
                InventoryActionSequence.startImpl(inventoryActionSequence, obj6);
            }
        }
        }

    public void update140(Minecraft var1_arg, ClientInput var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        if (((InventoryMoveModule)obj).enabled356) {
            LocalPlayer player = ((Minecraft)obj2).player;
            Object obj4 = ((InventoryMoveModule)obj).state485;
            if (player == obj4 && ((InventoryMoveModule)obj).state485 != null && ((LocalPlayer)((InventoryMoveModule)obj).state485).input == obj3) {
                ((InventoryMoveModule)obj).enabled356 = false;
                boolean flag;
                if ((((Minecraft)obj2).gui.screen() == null || runStep264(obj, obj2))
                    && ((Minecraft)obj2).isWindowActive()
                    && !((Minecraft)obj2).isPaused()
                    && ((Minecraft)obj2).gui.overlay() == null) {
                    flag = true;
                } else {
                    flag = false;
                }

                Options options = ((Minecraft)obj2).options;
                KeyMapping keyUp = options.keyUp;
                KeyMapping keyDown = options.keyDown;
                KeyMapping keyLeft = options.keyLeft;
                KeyMapping keyRight = options.keyRight;
                KeyMapping keyJump = options.keyJump;
                KeyMapping keyShift = options.keyShift;
                KeyMapping keySprint = options.keySprint;

                for (Object obj5 : List.of(keyUp, keyDown, keyLeft, keyRight, keyJump, keyShift, keySprint)) {
                    KeyMapping obj6 = (KeyMapping)obj5;
                    Type type = InputConstants.getKey(obj6.saveString()).getType();
                    Type mouse = Type.MOUSE;
                    if (type == mouse) {
                        boolean obj9;
                        label55: {
                            label54: {
                                label78: {
                                    KeyMapping keyShift2 = options.keyShift;
                                    if (obj6 == keyShift2) {
                                        Object obj7 = options.toggleCrouch().get();
                                        if ((Boolean)obj7) {
                                            break label78;
                                        }
                                    }

                                    KeyMapping keySprint2 = options.keySprint;
                                    if (obj6 != keySprint2) {
                                        break label54;
                                    }

                                    Object obj8 = options.toggleSprint().get();
                                    if (!(Boolean)obj8) {
                                        break label54;
                                    }
                                }

                                obj9 = true;
                                break label55;
                            }

                            obj9 = false;
                        }

                        if (!obj9) {
                            boolean obj10;
                            if (flag && evalCheck338(obj6)) {
                                obj10 = true;
                            } else {
                                obj10 = false;
                            }

                            obj6.setDown(obj10);
                        }
                    }
                }

                return;
            }
        }
        }

    public void update143(Minecraft var1_arg, ClientInput var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        if (((Minecraft)obj2).player != null && ((Minecraft)obj2).player.input == obj3) {
            label44: {
                label37: {
                    boolean obj4 = ((Minecraft)obj2).gui.screen() instanceof AutoSwapScreen;
                    if (!obj4) {
                        boolean obj5 = ((Minecraft)obj2).gui.screen() instanceof PotionSelectionScreen;
                        if (!obj5) {
                            break label37;
                        }
                    }

                    if (((Minecraft)obj2).isWindowActive()) {
                        Object obj6 = resolveObject17(obj2);
                        execStep469(obj3, obj6);
                        break label44;
                    }
                }

                boolean obj7 = ((Minecraft)obj2).gui.screen() instanceof ClickGuiScreen;
                if (!obj7) {
                    boolean obj8 = ((Minecraft)obj2).gui.screen() instanceof RotationEditorScreen;
                    if (!obj8) {
                        if (runStep264(obj, obj2)) {
                            Object obj11 = resolveObject285(resolveObject17(obj2));
                            execStep469(obj3, obj11);
                        }
                        break label44;
                    }
                }

                boolean obj9 = runStep264(obj, obj2);
                Object obj10;
                if (obj9) {
                    obj10 = resolveObject285(resolveObject17(obj2));
                } else {
                    obj10 = Input.EMPTY;
                }

                execStep469(obj3, obj10);
            }

            LocalPlayer player = ((Minecraft)obj2).player;
            if (runStep33(obj, player)) {
                LocalPlayer player2 = ((Minecraft)obj2).player;
                execStep465(obj, player2);
                ((InventoryMoveModule)obj).enabled355 = true;
                int tickCount = ((Minecraft)obj2).player.tickCount;
                ((InventoryMoveModule)obj).count957 = tickCount;
            }
        }
        }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void process246() {
        Object obj = this;
        long l = ((InventoryMoveModule)obj).stamp331 + 1L;
        ((InventoryMoveModule)obj).stamp331 = l;
        execStep701(obj);
        }

    private void send(Packet packet) {
        sendImpl(this, packet);
    }

    private static boolean lmb_clear_0(InventoryActionSequence var0_arg) {
        Object obj = var0_arg;
        boolean finishedSending = InventoryActionSequence.hasFinishedSendingImpl(obj);
        return !finishedSending;
        }

    private boolean lmb_update_0(boolean flag, boolean flag2, Packet var3_arg) {
        Object obj = this;
        Object obj2 = var3_arg;
        boolean flag3 = flag;
        boolean flag4 = flag2;
        if (!flag3 && evalCheck111(obj2)) {
            return false;
        } else {
            return !flag4 ? true : evalCheck193(obj, obj2) & true;
        }
        }

    private static Consumer<Packet> resolveConsumer15(InventoryMoveModule inventoryMoveModule) {
        return makeReturn477(inventoryMoveModule);
    }

    private static Predicate<Packet> resolvePredicate121(InventoryMoveModule inventoryMoveModule, boolean flag, boolean flag2) {
        return makeReturn478(inventoryMoveModule, flag, flag2);
    }

    private static Consumer<Packet> resolveConsumer8(InventoryMoveModule inventoryMoveModule) {
        return makeReturn479(inventoryMoveModule);
    }

    private static Predicate<InventoryActionSequence> resolvePredicate107() {
        return ((Predicate)((_p0) -> InventoryMoveModule.readValue924((InventoryActionSequence)_p0)));
    }

    public static void onDisableImpl(Object instance) {
        Object obj = instance;
        Minecraft minecraft = Minecraft.getInstance();
        execStep120(instance, minecraft);
        boolean empty = ((InventoryMoveModule)instance).deque5.isEmpty();
        boolean flag = !empty;
        if (((InventoryMoveModule)instance).state485 != null
            && ((InventoryMoveModule)instance).state487 != null
            && ((ClientPacketListener)((InventoryMoveModule)instance).state487).getConnection().isConnected()) {
            AbstractContainerMenu containerMenu = ((LocalPlayer)((InventoryMoveModule)instance).state485).containerMenu;
            InventoryMenu inventoryMenu = ((LocalPlayer)((InventoryMoveModule)instance).state485).inventoryMenu;
            if (containerMenu == inventoryMenu && !((LocalPlayer)((InventoryMoveModule)instance).state485).isDeadOrDying()) {
                while (!((InventoryMoveModule)obj).deque5.isEmpty()) {
                    Object obj2 = ((InventoryMoveModule)obj).deque5.removeFirst();
                    InventoryActionSequence inventoryActionSequence = (InventoryActionSequence)obj2;
                    Consumer consumer = resolveConsumer8((InventoryMoveModule)obj);
                    InventoryActionSequence.drainImpl(inventoryActionSequence, consumer);
                }

                while (!((InventoryMoveModule)obj).deque4.isEmpty()) {
                    Object obj3 = ((InventoryMoveModule)obj).deque4.removeFirst();
                    Packet packet = (Packet)obj3;
                    sendImpl(obj, packet);
                }
            }
        }

        execStep701(obj);
        if (flag) {
            ((InventoryMoveModule)obj).enabled356 = true;
        }
    }

    public static void sendImpl(Object instance, Object obj) {
        Object obj2 = instance;
        Object obj3 = obj;
        boolean flag = obj instanceof ServerboundContainerClosePacket;
        if (flag && ((ServerboundContainerClosePacket)obj).getContainerId() == 0) {
            execStep878(instance);
        }

        ((InventoryMoveModule)instance).enabled351 = true;

        try {
            ((ClientPacketListener)((InventoryMoveModule)obj2).state487).send((Packet<?>)obj3);
            long l = System.nanoTime();
            ((InventoryMoveModule)obj2).stamp333 = l;
        } catch (Throwable failure) {
            ((InventoryMoveModule)instance).enabled351 = false;
            throw Exceptions.rethrow(failure);
        }

        ((InventoryMoveModule)instance).enabled351 = false;
        boolean flag2 = obj instanceof ServerboundContainerClickPacket;
        if (flag2 && ((ServerboundContainerClickPacket)obj).containerId() == 0) {
            execStep710(instance);
        }

    }

    public static void tickImpl(Object instance, Object obj) {
        execStep159(instance, obj);
    }

    public static boolean runStep264(Object obj, Object obj2) {
        if (((Minecraft)obj2).player != null
            && ((Minecraft)obj2).level != null
            && ((Minecraft)obj2).gui.overlay() == null
            && ((Minecraft)obj2).isWindowActive()
            && !((Minecraft)obj2).isPaused()) {
            Screen obj3 = ((Minecraft)obj2).gui.screen();
            boolean flag = obj3 instanceof ClickGuiScreen;
            if (flag) {
                return ((ClickGuiScreen)obj3).check28();
            }

            Screen obj4 = ((Minecraft)obj2).gui.screen();
            boolean flag2 = obj4 instanceof RotationEditorScreen;
            if (flag2) {
                return RotationEditorScreen.runStep195((RotationEditorScreen)obj4);
            }

            if (!((InventoryMoveModule)obj).isEnabled()) {
                return false;
            }

            boolean obj5 = ((Minecraft)obj2).gui.screen() instanceof InventoryScreen;
            if (!obj5) {
                return false;
            }

            AbstractContainerMenu containerMenu = ((Minecraft)obj2).player.containerMenu;
            InventoryMenu inventoryMenu = ((Minecraft)obj2).player.inventoryMenu;
            return containerMenu == inventoryMenu;
        } else {
            return false;
        }
    }

    public static boolean runStep102(Object obj, Object obj2) {
        execStep120(obj, obj2);
        if (!((InventoryMoveModule)obj).deque4.isEmpty()) {
            return false;
        }

        if (((InventoryMoveModule)obj).deque5.size() != 1) {
            return false;
        }

        Object obj3 = ((InventoryMoveModule)obj).deque5.peekFirst();
        if (!InventoryActionSequence.isBeforeSendingImpl((InventoryActionSequence)obj3)) {
            return false;
        }

        ((InventoryMoveModule)obj).deque5.clear();
        ((InventoryMoveModule)obj).deque6.clear();
        ((InventoryMoveModule)obj).enabled354 = false;
        ((InventoryMoveModule)obj).enabled355 = false;
        ((InventoryMoveModule)obj).count957 = -1;
        long l = System.nanoTime();
        ((InventoryMoveModule)obj).stamp334 = l;
        ((InventoryMoveModule)obj).enabled356 = true;
        return true;
    }

    public static long runStep122(Object obj) {
        return ((InventoryMoveModule)obj).stamp332;
    }

    public static long runStep96(Object obj) {
        return ((InventoryMoveModule)obj).stamp333;
    }

    public static boolean runStep384(Object obj) {
        return ((InventoryMoveModule)obj).isEnabled() && !((InventoryMoveModule)obj).deque5.isEmpty();
    }

    public static boolean runStep33(Object obj, Object obj2) {
        if (((InventoryMoveModule)obj).state485 != obj2) {
            return false;
        }

        if (((InventoryMoveModule)obj).isEnabled() && !((InventoryMoveModule)obj).deque5.isEmpty() && !((InventoryMoveModule)obj).enabled354) {
            return true;
        }

        long obj3 = System.nanoTime();
        long l = ((InventoryMoveModule)obj).stamp334;
        return Long.compare(obj3 - l, 0L) < 0;
    }

    public static void execStep235(Object obj, Object obj2) {
        execStep120(obj, obj2);
        if (((InventoryMoveModule)obj).state485 != null) {
            long obj3 = System.nanoTime() + 75000000L;
            ((InventoryMoveModule)obj).stamp334 = obj3;
        }
    }

    public static void execStep484(Object obj, Object obj2) {
        execStep120(obj, obj2);
        long l = System.nanoTime();
        ((InventoryMoveModule)obj).stamp334 = l;
    }

    public static boolean runStep143(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        return runStep109(obj, obj2, obj3, obj4, obj5, true);
    }

    public static boolean runStep109(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, boolean flag) {
        Object obj6 = obj;
        Object obj7 = obj3;
        Object obj8 = obj4;
        Object obj9 = obj5;
        boolean flag2 = flag;
        execStep120(obj, obj2);
        if (((InventoryMoveModule)obj).state485 == null) {
            return false;
        }

        if (((InventoryMoveModule)obj).state487 == null) {
            return false;
        }

        if (((LocalPlayer)((InventoryMoveModule)obj).state485).isDeadOrDying()) {
            return false;
        }

        if (!((ClientPacketListener)((InventoryMoveModule)obj).state487).hasClientLoaded()) {
            return false;
        }

        if (!((ClientPacketListener)((InventoryMoveModule)obj).state487).getConnection().isConnected()) {
            return false;
        }

        AbstractContainerMenu containerMenu = ((LocalPlayer)((InventoryMoveModule)obj).state485).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)((InventoryMoveModule)obj).state485).inventoryMenu;
        if (containerMenu != inventoryMenu) {
            return false;
        }

        if (!((LocalPlayer)((InventoryMoveModule)obj).state485).inventoryMenu.getCarried().isEmpty()) {
            return false;
        }

        if (((Minecraft)obj2).gui.screen() != null) {
            return false;
        }

        if (!((InventoryMoveModule)obj).deque4.isEmpty()) {
            return false;
        }

        if (!((InventoryMoveModule)obj).deque5.isEmpty()) {
            return false;
        }

        if (!((InventoryMoveModule)obj).isEnabled()) {
            ((Runnable)obj3).run();
            if (flag2) {
                ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(0);
                sendImpl(obj, serverboundContainerClosePacket);
            }

            ((Runnable)obj4).run();
            ((Runnable)obj5).run();
            ServerboundContainerClosePacket serverboundContainerClosePacket2 = new ServerboundContainerClosePacket(0);
            sendImpl(obj, serverboundContainerClosePacket2);
            return true;
        } else {
            ((InventoryMoveModule)obj).enabled352 = true;
            ((InventoryMoveModule)obj).enabled353 = true;

            try {
                ((Runnable)obj7).run();
                if (flag2 && !((InventoryMoveModule)obj6).deque4.isEmpty()) {
                    Deque obj10 = ((InventoryMoveModule)obj6).deque4;
                    ServerboundContainerClosePacket serverboundContainerClosePacket3 = new ServerboundContainerClosePacket(0);
                    obj10.addLast(serverboundContainerClosePacket3);
                }

                ((Runnable)obj8).run();
                ((Runnable)obj9).run();
            } catch (Throwable failure) {
                ((InventoryMoveModule)obj).enabled352 = false;
                ((InventoryMoveModule)obj).enabled353 = false;
                if (!((InventoryMoveModule)obj).deque4.isEmpty()) {
                    Deque obj13 = ((InventoryMoveModule)obj).deque5;
                    Deque deque2 = ((InventoryMoveModule)obj).deque4;
                    ServerboundContainerClosePacket serverboundContainerClosePacket4 = new ServerboundContainerClosePacket(0);
                    Object obj14 = resolveObject43(obj);
                    boolean flag4 = ((LocalPlayer)((InventoryMoveModule)obj).state485).onGround();
                    boolean inWater = ((LocalPlayer)((InventoryMoveModule)obj).state485).isInWater();
                    InventoryActionSequence inventoryActionSequence = new InventoryActionSequence(
                        deque2, serverboundContainerClosePacket4, (InventoryActionSequence.Mode)obj14, flag4, inWater
                    );
                    obj13.addLast(inventoryActionSequence);
                    ((InventoryMoveModule)obj).deque4.clear();
                    ((InventoryMoveModule)obj).enabled354 = false;
                    ((InventoryMoveModule)obj).enabled355 = false;
                }

                throw Exceptions.rethrow(failure);
            }

            ((InventoryMoveModule)obj).enabled352 = false;
            ((InventoryMoveModule)obj).enabled353 = false;
            if (!((InventoryMoveModule)obj).deque4.isEmpty()) {
                Deque obj11 = ((InventoryMoveModule)obj).deque5;
                Deque deque = ((InventoryMoveModule)obj).deque4;
                ServerboundContainerClosePacket serverboundContainerClosePacket5 = new ServerboundContainerClosePacket(0);
                Object obj12 = resolveObject43(obj);
                boolean flag3 = ((LocalPlayer)((InventoryMoveModule)obj).state485).onGround();
                boolean inWater2 = ((LocalPlayer)((InventoryMoveModule)obj).state485).isInWater();
                InventoryActionSequence inventoryActionSequence2 = new InventoryActionSequence(
                    deque, serverboundContainerClosePacket5, (InventoryActionSequence.Mode)obj12, flag3, inWater2
                );
                obj11.addLast(inventoryActionSequence2);
                ((InventoryMoveModule)obj).deque4.clear();
                ((InventoryMoveModule)obj).enabled354 = false;
                ((InventoryMoveModule)obj).enabled355 = false;
            }

            return true;
        }


    }

    public static boolean runStep353(Object obj, Object obj2, Object obj3) {
        return runStep285(obj, obj2, obj3, false);
    }

    public static boolean runStep36(Object obj, Object obj2, Object obj3) {
        return runStep285(obj, obj2, obj3, true);
    }

    public static void execStep159(Object obj, Object obj2) {
        execStep408(obj, obj2, false);
    }

    public static Object resolveObject17(Object obj) {
        Options options = ((Minecraft)obj).options;
        boolean flag = evalCheck338(options.keyUp);
        boolean flag2 = evalCheck338(options.keyDown);
        boolean flag3 = evalCheck338(options.keyLeft);
        boolean flag4 = evalCheck338(options.keyRight);
        boolean flag5 = evalCheck338(options.keyJump);
        boolean flag6 = evalCheck338(options.keyShift);
        boolean flag7 = evalCheck338(options.keySprint);
        return new Input(flag, flag2, flag3, flag4, flag5, flag6, flag7);
    }

    public static Object resolveObject43(Object obj) {
        Object modeValue = ((InventoryMoveModule)obj).modeSetting.getValue();
        String str = (String)modeValue;
        byte b = -1;
        int i = str.hashCode();
        switch (i) {
            case -1811896501:
                if (str.equals("Spooky")) {
                    b = 1;
                }
                break;
            case -495240450:
                if (str.equals("HolyWorld")) {
                    b = 0;
                }
                break;
            case 2228079:
                if (str.equals("Grim")) {
                    b = 2;
                }
                break;
            case 1241475828:
                if (str.equals("DonutSMP")) {
                    b = 3;
                }
        }
        return switch (b) {
            case 0 -> InventoryActionSequence.Mode.HOLYWORLD;
            case 1 -> InventoryActionSequence.Mode.SPOOKY;
            case 2 -> InventoryActionSequence.Mode.GRIM;
            case 3 -> InventoryActionSequence.Mode.DONUT;
            default -> InventoryActionSequence.Mode.FUNTIME;
        };
    }

    public static boolean evalCheck41(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        if (player != null && player.onGround() && !player.isInWater() && !player.isPassenger()) {
            double obj3 = player.getDeltaMovement().horizontalDistanceSqr();
            int i = obj3 != 1.0E-4 ? (!Double.isNaN(obj3) && !Double.isNaN(1.0E-4) ? Double.compare(obj3, 1.0E-4) : -1) : 0;
            if (i <= 0) {
                double obj4 = player.getKnownMovement().horizontalDistanceSqr();
                int i2 = obj4 != 1.0E-4 ? (!Double.isNaN(obj4) && !Double.isNaN(1.0E-4) ? Double.compare(obj4, 1.0E-4) : -1) : 0;
                if (i2 <= 0) {
                    Object obj5 = resolveObject17(obj2);
                    return !((Input)obj5).forward()
                        && !((Input)obj5).backward()
                        && !((Input)obj5).left()
                        && !((Input)obj5).right()
                        && !((Input)obj5).jump();
                }
            }

            return false;
        } else {
            return false;
        }
    }

    public static void execStep120(Object obj, Object obj2) {
        Object obj3 = ((InventoryMoveModule)obj).state485;
        LocalPlayer player = ((Minecraft)obj2).player;
        if (obj3 == player) {
            Object obj4 = ((InventoryMoveModule)obj).state486;
            ClientLevel level = ((Minecraft)obj2).level;
            if (obj4 == level) {
                Object obj5 = ((InventoryMoveModule)obj).state487;
                ClientPacketListener connection = ((Minecraft)obj2).getConnection();
                if (obj5 == connection) {
                    return;
                }
            }
        }

        long obj6 = ((InventoryMoveModule)obj).stamp331 + 1L;
        ((InventoryMoveModule)obj).stamp331 = obj6;
        execStep701(obj);
        ((InventoryMoveModule)obj).enabled347 = false;
        Object obj7 = ((InventoryMoveModule)obj).state487;
        ClientPacketListener connection2 = ((Minecraft)obj2).getConnection();
        if (obj7 != connection2) {
            ((InventoryMoveModule)obj).enabled346 = false;
            ((InventoryMoveModule)obj).count955 = 0;
            ((InventoryMoveModule)obj).enabled349 = false;
            ((InventoryMoveModule)obj).enabled350 = false;
            ((InventoryMoveModule)obj).state483 = null;
            ((InventoryMoveModule)obj).state484 = null;
        }

        LocalPlayer player2 = ((Minecraft)obj2).player;
        ((InventoryMoveModule)obj).state485 = player2;
        ClientLevel level2 = ((Minecraft)obj2).level;
        ((InventoryMoveModule)obj).state486 = level2;
        ClientPacketListener connection3 = ((Minecraft)obj2).getConnection();
        ((InventoryMoveModule)obj).state487 = connection3;
    }

    public static boolean evalCheck111(Object obj) {
        boolean obj2 = obj instanceof ServerboundSetCarriedItemPacket;
        if (obj2) {
            return true;
        }

        boolean obj3 = obj instanceof ServerboundUseItemPacket;
        if (obj3) {
            return true;
        }

        boolean obj4 = obj instanceof ServerboundUseItemOnPacket;
        if (obj4) {
            return true;
        }

        boolean obj5 = obj instanceof ServerboundInteractPacket;
        if (obj5) {
            return true;
        }

        boolean obj6 = obj instanceof ServerboundAttackPacket;
        if (obj6) {
            return true;
        }

        boolean obj7 = obj instanceof ServerboundPlayerActionPacket;
        if (obj7) {
            return true;
        }

        boolean obj8 = obj instanceof ServerboundPlayerCommandPacket;
        return obj8 ? true : obj instanceof ServerboundPlayerAbilitiesPacket;
    }

    public static void execStep322(Object obj) {
        Object obj2 = obj;
        NonNullList slots = ((LocalPlayer)((InventoryMoveModule)obj).state485).inventoryMenu.slots;
        int i = slots.size();
        ItemStack[] stackArr = new ItemStack[i];
        int i2 = 0;

        while (true) {
            int length = Array.getLength(stackArr);
            if (i2 >= length) {
                Deque obj4 = ((InventoryMoveModule)obj).deque6;
                long l = System.nanoTime();
                InventoryMoveModule.InventorySnapshot inventorySnapshot = new InventoryMoveModule.InventorySnapshot(stackArr, l);
                obj4.addLast(inventorySnapshot);
                long l2 = ((InventoryMoveModule)obj).stamp327 + 1L;
                ((InventoryMoveModule)obj).stamp327 = l2;

                while (((InventoryMoveModule)obj2).deque6.size() > 64) {
                    ((InventoryMoveModule)obj2).deque6.removeFirst();
                }

                return;
            }

            Object obj3 = slots.get(i2);
            ItemStack stack = ((Slot)obj3).getItem().copy();
            stackArr[i2] = stack;
            i2++;
        }

    }

    public static Object resolveObject285(Object obj) {
        boolean obj2 = ((Input)obj).forward();
        boolean flag = ((Input)obj).backward();
        boolean flag2 = ((Input)obj).left();
        boolean flag3 = ((Input)obj).right();
        boolean flag4 = ((Input)obj).jump();
        boolean flag5 = ((Input)obj).sprint();
        return new Input(obj2, flag, flag2, flag3, flag4, false, flag5);
    }

    public static void execStep408(Object obj, Object obj2, boolean flag) {
        execStep120(obj, obj2);
        if (((InventoryMoveModule)obj).isEnabled() && ((InventoryMoveModule)obj).state485 != null && ((InventoryMoveModule)obj).state487 != null) {
            execStep546(obj);
            if (((InventoryMoveModule)obj).state486 != null
                && ((ClientPacketListener)((InventoryMoveModule)obj).state487).getConnection().isConnected()
                && ((ClientPacketListener)((InventoryMoveModule)obj).state487).hasClientLoaded()
                && !((LocalPlayer)((InventoryMoveModule)obj).state485).isDeadOrDying()) {
                AbstractContainerMenu containerMenu = ((LocalPlayer)((InventoryMoveModule)obj).state485).containerMenu;
                InventoryMenu inventoryMenu = ((LocalPlayer)((InventoryMoveModule)obj).state485).inventoryMenu;
                if (containerMenu == inventoryMenu) {
                    Object obj4 = ((InventoryMoveModule)obj).deque5.peekFirst();
                    InventoryActionSequence inventoryActionSequence = (InventoryActionSequence)obj4;
                    if (inventoryActionSequence != null && !((InventoryMoveModule)obj).enabled354) {
                        if (!InventoryActionSequence.hasStartedImpl(inventoryActionSequence)) {
                            return;
                        }

                        Object modeResult = InventoryActionSequence.modeImpl(inventoryActionSequence);
                        InventoryActionSequence.Mode holyworld = InventoryActionSequence.Mode.HOLYWORLD;
                        boolean flag2 = modeResult == holyworld;
                        long l = System.nanoTime();
                        Consumer consumer = resolveConsumer15((InventoryMoveModule)obj);
                        Predicate pred = resolvePredicate121((InventoryMoveModule)obj, flag, flag2);
                        InventoryActionSequence.execStep704(inventoryActionSequence, l, consumer, pred);
                        if (InventoryActionSequence.isDoneImpl(inventoryActionSequence)) {
                            ((InventoryMoveModule)obj).deque5.removeFirst();
                            ((InventoryMoveModule)obj).enabled355 = false;
                            if (((InventoryMoveModule)obj).deque5.isEmpty()) {
                                ((InventoryMoveModule)obj).enabled356 = true;
                            }
                        }

                        return;
                    }

                    return;
                }
            }

            long obj3 = ((InventoryMoveModule)obj).stamp331 + 1L;
            ((InventoryMoveModule)obj).stamp331 = obj3;
            execStep701(obj);
        }
    }

    public static boolean evalCheck193(Object obj, Object obj2) {
        if (!((InventoryMoveModule)obj).enabled346 && ((InventoryMoveModule)obj).count955 < 3 && ((InventoryMoveModule)obj).enabled347) {
            boolean obj3 = obj2 instanceof ServerboundContainerClickPacket;
            if (obj3) {
                long obj4 = System.nanoTime();
                long l = ((InventoryMoveModule)obj).stamp325;
                long l2 = obj4 - l;
                long l3 = calcNum65(obj);
                if (Long.compare(l2, l3) < 0) {
                    return false;
                }

                ((InventoryMoveModule)obj).enabled347 = false;
                int i = ((InventoryMoveModule)obj).count955 + 1;
                ((InventoryMoveModule)obj).count955 = i;
                return true;
            }
        }

        return true;
    }

    public static boolean evalCheck200(Object obj) {
        Object obj2 = resolveObject43(obj);
        InventoryActionSequence.Mode holyworld = InventoryActionSequence.Mode.HOLYWORLD;
        return obj2 == holyworld;
    }

    public static void execStep465(Object obj, Object obj2) {
        ClientInput input = ((LocalPlayer)obj2).input;
        Input empty = Input.EMPTY;
        execStep469(input, empty);
        ((LocalPlayer)obj2).setSprinting(false);
    }

    public static void execStep469(Object obj, Object obj2) {
        ((ClientInput)obj).keyPresses = (Input)obj2;
        boolean flag = ((Input)obj2).forward();
        byte b;
        if (flag) {
            b = 1;
        } else {
            b = 0;
        }

        boolean obj3 = ((Input)obj2).backward();
        byte b2;
        if (obj3) {
            b2 = 1;
        } else {
            b2 = 0;
        }

        float obj4 = b - b2;
        boolean flag2 = ((Input)obj2).left();
        byte b3;
        if (flag2) {
            b3 = 1;
        } else {
            b3 = 0;
        }

        boolean obj5 = ((Input)obj2).right();
        byte b4;
        if (obj5) {
            b4 = 1;
        } else {
            b4 = 0;
        }

        float obj6 = b3 - b4;
        ClientInputAccessor clientInputAccessor = (ClientInputAccessor)obj;
        Vec2 vec2 = new Vec2(obj6, obj4).normalized();
        clientInputAccessor.veylance$setMoveVector(vec2);
    }

    public static void execStep557(Object obj, int i) {
        if ((i & -65536) == 1073741824) {
            if (!((InventoryMoveModule)obj).enabled346 && ((InventoryMoveModule)obj).enabled347 && evalCheck200(obj)) {
                execStep261(obj);
            }

            ((InventoryMoveModule)obj).enabled346 = true;
            ((InventoryMoveModule)obj).enabled347 = false;
        }
    }

    public static void execStep701(Object obj) {
        label12: {
            if (((InventoryMoveModule)obj).deque4.isEmpty()) {
                Stream obj2 = ((InventoryMoveModule)obj).deque5.stream();
                Predicate pred = resolvePredicate107();
                if (!obj2.anyMatch(pred)) {
                    break label12;
                }
            }

            long obj3 = ((InventoryMoveModule)obj).stamp332 + 1L;
            ((InventoryMoveModule)obj).stamp332 = obj3;
        }

        ((InventoryMoveModule)obj).enabled357 = false;
        ((InventoryMoveModule)obj).enabled352 = false;
        ((InventoryMoveModule)obj).deque4.clear();
        ((InventoryMoveModule)obj).deque5.clear();
        ((InventoryMoveModule)obj).deque6.clear();
        ((InventoryMoveModule)obj).state482 = null;
        ((InventoryMoveModule)obj).enabled348 = false;
        ((InventoryMoveModule)obj).enabled354 = false;
        ((InventoryMoveModule)obj).enabled355 = false;
        ((InventoryMoveModule)obj).count957 = -1;
        ((InventoryMoveModule)obj).enabled356 = false;
        long l = System.nanoTime();
        ((InventoryMoveModule)obj).stamp334 = l;
    }

    public static void execStep710(Object obj) {
        if (((InventoryMoveModule)obj).enabled346 && evalCheck200(obj)) {
            execStep261(obj);
            ((InventoryMoveModule)obj).enabled349 = true;
        } else {
            ((InventoryMoveModule)obj).enabled347 = true;
            long l = System.nanoTime();
            ((InventoryMoveModule)obj).stamp325 = l;
        }
    }

    public static boolean evalCheck313(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        if (((InventoryMoveModule)obj).isEnabled() && !((InventoryMoveModule)obj).deque6.isEmpty()) {
            long obj5 = System.nanoTime();

            while (!((InventoryMoveModule)obj3).deque6.isEmpty()) {
                Object obj6 = ((InventoryMoveModule)obj3).deque6.peekFirst();
                long l = InventoryMoveModule.InventorySnapshot.runStep41((InventoryMoveModule.InventorySnapshot)obj6);
                if (Long.compare(obj5 - l, 5000000000L) <= 0) {
                    break;
                }

                ((InventoryMoveModule)obj3).deque6.removeFirst();
            }

            int obj7 = 0;
            int i = -1;

            for (Object obj8 : ((InventoryMoveModule)obj3).deque6) {
                if (InventoryMoveModule.InventorySnapshot.matchesImpl((InventoryMoveModule.InventorySnapshot)obj8, obj4)) {
                    i = obj7;
                }

                obj7++;
            }

            if (i < 0) {
                ((InventoryMoveModule)obj3).deque6.clear();
                return false;
            }

            for (int i2 = 0; i2 < i; i2++) {
                ((InventoryMoveModule)obj3).deque6.removeFirst();
            }

            if (((InventoryMoveModule)obj3).deque6.size() == 1) {
                return false;
            }

            ((InventoryMoveModule)obj3).enabled348 = true;
            long l2 = obj5 + 250000000L;
            ((InventoryMoveModule)obj3).stamp326 = l2;
            return true;
        } else {
            return false;
        }
    }

    public static boolean runStep285(Object obj, Object obj2, Object obj3, boolean flag) {
        Object obj4 = obj3;
        boolean flag2 = flag;
        execStep120(obj, obj2);
        boolean flag3;
        if (flag2) {
            flag3 = ((Minecraft)obj2).gui.screen() instanceof AbstractContainerScreen;
        } else {
            flag3 = ((Minecraft)obj2).gui.screen() != null;
        }

        if (((InventoryMoveModule)obj).state485 == null) {
            return false;
        }

        if (((InventoryMoveModule)obj).state487 == null) {
            return false;
        }

        if (((LocalPlayer)((InventoryMoveModule)obj).state485).isDeadOrDying()) {
            return false;
        }

        if (!((ClientPacketListener)((InventoryMoveModule)obj).state487).hasClientLoaded()) {
            return false;
        }

        if (!((ClientPacketListener)((InventoryMoveModule)obj).state487).getConnection().isConnected()) {
            return false;
        }

        AbstractContainerMenu containerMenu = ((LocalPlayer)((InventoryMoveModule)obj).state485).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)((InventoryMoveModule)obj).state485).inventoryMenu;
        if (containerMenu != inventoryMenu) {
            return false;
        }

        if (!((LocalPlayer)((InventoryMoveModule)obj).state485).inventoryMenu.getCarried().isEmpty() || flag3) {
            return false;
        }

        if (!((InventoryMoveModule)obj).deque4.isEmpty()) {
            return false;
        }

        if (!((InventoryMoveModule)obj).deque5.isEmpty()) {
            return false;
        }

        if (!((InventoryMoveModule)obj).isEnabled()) {
            ((Runnable)obj3).run();
            ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(0);
            sendImpl(obj, serverboundContainerClosePacket);
            return true;
        }

        ((InventoryMoveModule)obj).enabled352 = true;

        try {
            ((Runnable)obj4).run();
        } catch (Throwable failure) {
            ((InventoryMoveModule)obj).enabled352 = false;
            if (!((InventoryMoveModule)obj).deque4.isEmpty()) {
                Deque obj7 = ((InventoryMoveModule)obj).deque5;
                Deque deque2 = ((InventoryMoveModule)obj).deque4;
                ServerboundContainerClosePacket serverboundContainerClosePacket2 = new ServerboundContainerClosePacket(0);
                Object obj8 = resolveObject43(obj);
                boolean flag5 = ((LocalPlayer)((InventoryMoveModule)obj).state485).onGround();
                boolean inWater = ((LocalPlayer)((InventoryMoveModule)obj).state485).isInWater();
                InventoryActionSequence inventoryActionSequence = new InventoryActionSequence(
                    deque2, serverboundContainerClosePacket2, (InventoryActionSequence.Mode)obj8, flag5, inWater
                );
                obj7.addLast(inventoryActionSequence);
                ((InventoryMoveModule)obj).deque4.clear();
                ((InventoryMoveModule)obj).enabled354 = false;
                int i2 = ((InventoryMoveModule)obj).count957;
                int tickCount = ((LocalPlayer)((InventoryMoveModule)obj).state485).tickCount;
                if (i2 != tickCount) {
                    ((InventoryMoveModule)obj).enabled355 = false;
                }
            }

            throw Exceptions.rethrow(failure);
        }

        ((InventoryMoveModule)obj).enabled352 = false;
        if (!((InventoryMoveModule)obj).deque4.isEmpty()) {
            Deque obj5 = ((InventoryMoveModule)obj).deque5;
            Deque deque = ((InventoryMoveModule)obj).deque4;
            ServerboundContainerClosePacket serverboundContainerClosePacket3 = new ServerboundContainerClosePacket(0);
            Object obj6 = resolveObject43(obj);
            boolean flag4 = ((LocalPlayer)((InventoryMoveModule)obj).state485).onGround();
            boolean inWater2 = ((LocalPlayer)((InventoryMoveModule)obj).state485).isInWater();
            InventoryActionSequence inventoryActionSequence2 = new InventoryActionSequence(
                deque, serverboundContainerClosePacket3, (InventoryActionSequence.Mode)obj6, flag4, inWater2
            );
            obj5.addLast(inventoryActionSequence2);
            ((InventoryMoveModule)obj).deque4.clear();
            ((InventoryMoveModule)obj).enabled354 = false;
            int i = ((InventoryMoveModule)obj).count957;
            int tickCount2 = ((LocalPlayer)((InventoryMoveModule)obj).state485).tickCount;
            if (i != tickCount2) {
                ((InventoryMoveModule)obj).enabled355 = false;
            }
        }

        return true;


    }

    public static boolean evalCheck338(Object obj) {
        if (((KeyMapping)obj).isUnbound()) {
            return false;
        }

        Key key = InputConstants.getKey(((KeyMapping)obj).saveString());
        Type type = key.getType();
        Type mouse = Type.MOUSE;
        if (type == mouse) {
            int keyValue = key.getValue();

            int i = SDLMouse.nSDL_GetMouseState(0L, 0L) & switch (keyValue) {
                case 1 -> SDLMouse.SDL_BUTTON_LMASK;
                case 2 -> SDLMouse.SDL_BUTTON_MMASK;
                case 3 -> SDLMouse.SDL_BUTTON_RMASK;
                case 4 -> SDLMouse.SDL_BUTTON_X1MASK;
                case 5 -> SDLMouse.SDL_BUTTON_X2MASK;
                default -> 0;
            };
            return i != 0;
        } else {
            return key.getValue() >= 0 && InputConstants.isKeyDown(key.getValue());
        }
    }

    public static void execStep878(Object obj) {
        Object obj2 = obj;
        if (((InventoryMoveModule)obj).enabled349
            && ((InventoryMoveModule)obj).enabled346
            && evalCheck200(obj)
            && ((InventoryMoveModule)obj).state487 != null
            && ((InventoryMoveModule)obj).state485 != null
            && ((LocalPlayer)((InventoryMoveModule)obj).state485).inventoryMenu.getCarried().isEmpty()) {
            ((InventoryMoveModule)obj).enabled349 = false;
            int stateId = ((LocalPlayer)((InventoryMoveModule)obj).state485).inventoryMenu.getStateId();
            ContainerInput pickup = ContainerInput.PICKUP;
            Int2ObjectMap int2ObjectMap = Int2ObjectMaps.emptyMap();
            Item stone = Items.STONE;
            ItemStack itemStack = new ItemStack(stone);
            HashGenerator hashGenerator = ((ClientPacketListener)((InventoryMoveModule)obj).state487).decoratedHashOpsGenenerator();
            HashedStack hashedStack = HashedStack.create(itemStack, hashGenerator);
            ServerboundContainerClickPacket serverboundContainerClickPacket = new ServerboundContainerClickPacket(
                0, stateId, (short)-999, (byte)0, pickup, int2ObjectMap, hashedStack
            );
            boolean flag = ((InventoryMoveModule)obj).enabled351;
            ((InventoryMoveModule)obj).enabled351 = true;

            try {
                ((ClientPacketListener)((InventoryMoveModule)obj2).state487).send(serverboundContainerClickPacket);
            } catch (Throwable failure) {
                ((InventoryMoveModule)obj).enabled351 = flag;
                throw Exceptions.rethrow(failure);
            }

            ((InventoryMoveModule)obj).enabled351 = flag;
            execStep261(obj);
            ((InventoryMoveModule)obj).enabled350 = true;
            long l = System.nanoTime();
            ((InventoryMoveModule)obj).stamp328 = l;
            long l2 = ((InventoryMoveModule)obj).stamp327;
            ((InventoryMoveModule)obj).stamp329 = l2;
            ((InventoryMoveModule)obj).state483 = null;
            ((InventoryMoveModule)obj).state484 = null;
        }


    }

    public static void execStep261(Object obj) {
        Object obj2 = obj;
        boolean flag = ((InventoryMoveModule)obj).enabled351;
        ((InventoryMoveModule)obj).enabled351 = true;

        try {
            Object obj3 = ((InventoryMoveModule)obj2).state487;
            ServerboundPongPacket serverboundPongPacket = new ServerboundPongPacket(1073741824);
            ((ClientPacketListener)obj3).send(serverboundPongPacket);
        } catch (Throwable failure) {
            ((InventoryMoveModule)obj).enabled351 = flag;
            throw Exceptions.rethrow(failure);
        }

        ((InventoryMoveModule)obj).enabled351 = flag;


    }

    public static long calcNum65(Object obj) {
        long obj2 = 0L;
        PlayerInfo playerInfo;
        if (((InventoryMoveModule)obj).state487 != null && ((InventoryMoveModule)obj).state485 != null) {
            Object obj3 = ((InventoryMoveModule)obj).state487;
            UUID uuid = ((LocalPlayer)((InventoryMoveModule)obj).state485).getUUID();
            playerInfo = ((ClientPacketListener)obj3).getPlayerInfo(uuid);
        } else {
            playerInfo = null;
        }

        if (playerInfo != null) {
            int latency = playerInfo.getLatency();
            obj2 = Math.max(0, latency) + 100L;
        }

        long obj4 = Math.min(600L, obj2);
        return Math.max(120L, obj4) * 1000000L;
    }

    public static void execStep546(Object obj) {
        if (((InventoryMoveModule)obj).enabled350) {
            long obj2 = System.nanoTime();
            long l = ((InventoryMoveModule)obj).stamp328;
            if (Long.compare(obj2 - l, 2000000000L) < 0) {
                long obj3 = ((InventoryMoveModule)obj).stamp328;
                long l2 = obj2 - obj3;
                long l3 = calcNum65(obj);
                if (Long.compare(l2, l3) < 0) {
                    return;
                }

                long obj4 = ((InventoryMoveModule)obj).stamp330;
                if (Long.compare(obj2 - obj4, 150000000L) < 0) {
                    return;
                }
            }

            ((InventoryMoveModule)obj).enabled350 = false;
            if (((InventoryMoveModule)obj).state483 != null) {
                long obj5 = ((InventoryMoveModule)obj).stamp327;
                long l4 = ((InventoryMoveModule)obj).stamp329;
                if (Long.compare(obj5, l4) == 0) {
                    InventoryMenu inventoryMenu = ((LocalPlayer)((InventoryMoveModule)obj).state485).inventoryMenu;
                    int i = ((InventoryMoveModule)obj).count956;
                    Object obj6 = ((InventoryMoveModule)obj).state483;
                    Object obj7 = ((InventoryMoveModule)obj).state484;
                    Object obj8;
                    if (obj7 == null) {
                        obj8 = ItemStack.EMPTY;
                    } else {
                        obj8 = ((InventoryMoveModule)obj).state484;
                    }

                    inventoryMenu.initializeContents(i, (List<ItemStack>)obj6, (ItemStack)obj8);
                    ((InventoryMoveModule)obj).deque6.clear();
                }
            }

            ((InventoryMoveModule)obj).state483 = null;
            ((InventoryMoveModule)obj).state484 = null;
        }
    }

    public static Consumer<Packet> makeReturn477(InventoryMoveModule inventoryMoveModule) {
        return (_p0) -> { InventoryMoveModule.writeValue581(inventoryMoveModule, (Packet)_p0); };
    }

    public static Predicate<Packet> makeReturn478(InventoryMoveModule inventoryMoveModule, boolean flag, boolean flag2) {
        return (_p0) -> InventoryMoveModule.readValue923(inventoryMoveModule, flag, flag2, (Packet)_p0);
    }

    public static Consumer<Packet> makeReturn479(InventoryMoveModule inventoryMoveModule) {
        return (_p0) -> { InventoryMoveModule.writeValue581(inventoryMoveModule, (Packet)_p0); };
    }

    public static void writeValue581(InventoryMoveModule inventoryMoveModule, Packet packet) {
        inventoryMoveModule.send(packet);
    }

    public static boolean readValue923(InventoryMoveModule inventoryMoveModule, boolean flag, boolean flag2, Packet packet) {
        return inventoryMoveModule.lmb_update_0(flag, flag2, packet);
    }

    public static boolean readValue924(InventoryActionSequence inventoryActionSequence) {
        return lmb_clear_0(inventoryActionSequence);
    }

    public record InventorySnapshot(ItemStack[] slots, long at) {
        public boolean matches(List list) {
            return matchesImpl(this, list);
        }

        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText50((InventoryMoveModule.InventorySnapshot)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum259((InventoryMoveModule.InventorySnapshot)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public ItemStack[] slots() {
            Object instance = this;
            return (ItemStack[])(((InventoryMoveModule.InventorySnapshot)instance).slots);
                }

        public long at() {
            return runStep41(this);
        }

        private static String buildText50(InventoryMoveModule.InventorySnapshot inventorySnapshot) {
            return RecordSupport.toString(inventorySnapshot, InventoryMoveModule.InventorySnapshot.class, "slots;at", "1:slots\n1:at");
        }

        private static int calcNum259(InventoryMoveModule.InventorySnapshot inventorySnapshot) {
            return RecordSupport.hashCode(inventorySnapshot, InventoryMoveModule.InventorySnapshot.class, "slots;at", "1:slots\n1:at");
        }

        private static boolean evalCheck572(InventoryMoveModule.InventorySnapshot inventorySnapshot, Object obj) {
            return RecordSupport.equals(inventorySnapshot, obj, InventoryMoveModule.InventorySnapshot.class, "slots;at", "1:slots\n1:at");
        }

        public static long runStep41(Object obj) {
            return ((InventoryMoveModule.InventorySnapshot)obj).at;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck572((InventoryMoveModule.InventorySnapshot)instance, obj);
        }

        public static boolean matchesImpl(Object instance, Object obj) {
            Object obj2 = instance;
            Object obj3 = obj;
            int i = ((List)obj).size();
            int length = Array.getLength(((InventoryMoveModule.InventorySnapshot)instance).slots);
            if (i != length) {
                return false;
            }

            int obj4 = 0;

            while (true) {
                int length2 = Array.getLength(((InventoryMoveModule.InventorySnapshot)obj2).slots);
                if (obj4 >= length2) {
                    return true;
                }

                if (obj4 != 0) {
                    Object obj5 = ((InventoryMoveModule.InventorySnapshot)obj2).slots[obj4];
                    Object obj6 = ((List)obj3).get(obj4);
                    ItemStack stack = (ItemStack)obj6;
                    if (!ItemStack.matches((ItemStack)obj5, stack)) {
                        return false;
                    }
                }

                obj4++;
            }

        }

    }

}
