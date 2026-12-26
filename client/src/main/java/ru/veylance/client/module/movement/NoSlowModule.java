package ru.veylance.client.module.movement;
import ru.veylance.client.util.AnarchyServerContext;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.NoSlowPacketQueue;
import ru.veylance.client.util.NoSlowUseSession;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.item.CrossbowItem;

public final class NoSlowModule extends ClientModule {
    private static final String FUNTIME_MODE = "FunTime";
    private final ChoiceSetting modeSetting;
    private final SliderSetting slowTicksSetting;
    private final SliderSetting funtimePrepareSetting;
    private final NoSlowPacketQueue packetQueue;
    private final NoSlowUseSession useSession;

    public NoSlowModule() {
        super("noslow", "NoSlow", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
        List list = List.of("FunTime", "FunTime CrossBow", "SpookyTime", "Ticks", "Vanilla");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", list, "FunTime"));
        this.slowTicksSetting = (SliderSetting)this.addSetting(new SliderSetting("slowticks", "Slow ticks", 1, 5, 1, 2, ""));
        this.funtimePrepareSetting = (SliderSetting)this.addSetting(new SliderSetting("funTimePrepareMs", "FunTime Prepare", 100, 2000, 50, 500));
        this.packetQueue = new NoSlowPacketQueue();
        this.useSession = new NoSlowUseSession();
        SliderSetting slowTicksSetting = this.slowTicksSetting;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier64(this);
        slowTicksSetting.setVisibility(booleanSupplier);
        SliderSetting funtimePrepareSetting = this.funtimePrepareSetting;
        BooleanSupplier booleanSupplier2 = resolveBooleanSupplier21(this);
        funtimePrepareSetting.setVisibility(booleanSupplier2);
        ChoiceSetting modeSetting = this.modeSetting;
        Runnable task = resolveRunnable147(this);
        modeSetting.setChangeListener(task);
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public boolean interceptStartUse() {
        Object instance = this;
        if (!((NoSlowModule)instance).isEnabled()) {
            return false;
        }

        if (!runStep335(instance, "FunTime")) {
            return false;
        }

        if (!AnarchyServerContext.isFuntime()) {
            return false;
        }

        NoSlowUseSession useSession = ((NoSlowModule)instance).useSession;
        Minecraft minecraft = Minecraft.getInstance();
        Object funtimePrepareValue = ((NoSlowModule)instance).funtimePrepareSetting.getValue();
        int i = (Integer)funtimePrepareValue;
        return NoSlowUseSession.startUseImpl(useSession, minecraft, i);
        }

    public void beforePlayerTick() {
        beforePlayerTickImpl(this);
    }

    public void afterMovement() {
        afterMovementImpl(this);
    }

    public void onDisconnect() {
        Object instance = this;
        NoSlowUseSession.resetImpl(((NoSlowModule)instance).useSession, false);
        }

    public boolean bypassesUseSpeedMultiplier() {
        Object instance = this;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (((NoSlowModule)instance).isEnabled() && player != null && player.isUsingItem()) {
            Object modeValue = ((NoSlowModule)instance).modeSetting.getValue();
            String str = (String)modeValue;
            byte b = -1;
            int i = str.hashCode();
            switch (i) {
                case -912404296:
                    if (str.equals("SpookyTime")) {
                        b = 2;
                    }
                    break;
                case 80802390:
                    if (str.equals("Ticks")) {
                        b = 1;
                    }
                    break;
                case 144857694:
                    if (str.equals("FunTime CrossBow")) {
                        b = 4;
                    }
                    break;
                case 1154553036:
                    if (str.equals("FunTime")) {
                        b = 3;
                    }
                    break;
                case 1897755483:
                    if (str.equals("Vanilla")) {
                        b = 0;
                    }
            }
            return switch (b) {
                case 0 -> true;
                case 1 -> {
                    int ticksUsingItem = player.getTicksUsingItem();
                    Object slowTicksValue = ((NoSlowModule)instance).slowTicksSetting.getValue();
                    int i2 = (Integer)slowTicksValue + 1;
                    yield ticksUsingItem % i2 == 0;
                }
                case 2 -> NoSlowPacketQueue.canBypassImpl(((NoSlowModule)instance).packetQueue);
                case 3 -> {
                    if (!evalCheck183(player) && !NoSlowUseSession.bypassesSlowdownImpl(((NoSlowModule)instance).useSession, minecraft)) {
                        yield false;
                    } else {
                        yield true;
                    }
                }
                case 4 -> evalCheck183(player);
                default -> false;
            };
        } else {
            return false;
        }
        }

    public boolean suppressesUseSlowdown() {
        Object instance = this;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (((NoSlowModule)instance).isEnabled() && player != null && player.isUsingItem()) {
            Object modeValue = ((NoSlowModule)instance).modeSetting.getValue();
            String str = (String)modeValue;
            byte b = -1;
            int i = str.hashCode();
            switch (i) {
                case -912404296:
                    if (str.equals("SpookyTime")) {
                        b = 1;
                    }
                    break;
                case 80802390:
                    if (str.equals("Ticks")) {
                        b = 0;
                    }
                    break;
                case 1154553036:
                    if (str.equals("FunTime")) {
                        b = 2;
                    }
            }
            return switch (b) {
                case 0 -> false;
                case 1 -> NoSlowPacketQueue.keepsSprintImpl(((NoSlowModule)instance).packetQueue);
                case 2 -> {
                    if (!evalCheck183(player) && !NoSlowUseSession.bypassesSlowdownImpl(((NoSlowModule)instance).useSession, minecraft)) {
                        yield false;
                    } else {
                        yield true;
                    }
                }
                default -> true;
            };
        } else {
            return false;
        }
        }

    public boolean shouldQueueOutgoingPacket(Packet packet) {
        return shouldQueueOutgoingPacketImpl(this, packet);
    }

    public boolean shouldQueueIncomingPacket(Packet packet) {
        return shouldQueueIncomingPacketImpl(this, packet);
    }

    public boolean interceptOutgoingPacket(Packet packet) {
        return interceptOutgoingPacketImpl(this, packet);
    }

    public void onIncomingPacket(Packet packet) {
        onIncomingPacketImpl(this, packet);
    }

    public void onOutgoingPacketAccepted(Packet packet) {
        onOutgoingPacketAcceptedImpl(this, packet);
    }

    private void lmb_new_2() {
        Object obj = this;
        if (!runStep335(obj, "FunTime")) {
            NoSlowUseSession.resetImpl(((NoSlowModule)obj).useSession, true);
        }

        ((NoSlowModule)obj).notifyStateChanged();
        }

    private boolean lmb_new_1() {
        Object obj = this;
        return runStep335(obj, "FunTime");
        }

    private boolean lmb_new_0() {
        Object obj = this;
        return runStep335(obj, "Ticks");
        }

    private static BooleanSupplier resolveBooleanSupplier64(NoSlowModule noSlowModule) {
        return makeReturn441(noSlowModule);
    }

    private static BooleanSupplier resolveBooleanSupplier21(NoSlowModule noSlowModule) {
        return makeReturn442(noSlowModule);
    }

    private static Runnable resolveRunnable147(NoSlowModule noSlowModule) {
        return makeReturn443(noSlowModule);
    }

    public static void onDisableImpl(Object instance) {
        NoSlowPacketQueue.resetImpl(((NoSlowModule)instance).packetQueue);
        NoSlowUseSession.resetImpl(((NoSlowModule)instance).useSession, true);
    }

    public static void afterMovementImpl(Object instance) {
        NoSlowUseSession useSession = ((NoSlowModule)instance).useSession;
        Minecraft minecraft = Minecraft.getInstance();
        NoSlowUseSession.afterMovementImpl(useSession, minecraft);
    }

    public static void onIncomingPacketImpl(Object instance, Object packet) {
        NoSlowUseSession useSession = ((NoSlowModule)instance).useSession;
        Minecraft minecraft = Minecraft.getInstance();
        NoSlowUseSession.incomingImpl(useSession, minecraft, packet);
    }

    public static boolean interceptOutgoingPacketImpl(Object instance, Object packet) {
        NoSlowUseSession useSession = ((NoSlowModule)instance).useSession;
        Minecraft minecraft = Minecraft.getInstance();
        return NoSlowUseSession.outgoingImpl(useSession, minecraft, packet);
    }

    public static void onOutgoingPacketAcceptedImpl(Object instance, Object packet) {
        NoSlowUseSession useSession = ((NoSlowModule)instance).useSession;
        Minecraft minecraft = Minecraft.getInstance();
        NoSlowUseSession.acceptedImpl(useSession, minecraft, packet);
    }

    public static boolean shouldQueueIncomingPacketImpl(Object instance, Object packet) {
        if (!((NoSlowModule)instance).isEnabled()) {
            return false;
        }

        if (!runStep335(instance, "SpookyTime")) {
            return false;
        }

        NoSlowPacketQueue packetQueue = ((NoSlowModule)instance).packetQueue;
        Minecraft minecraft = Minecraft.getInstance();
        return NoSlowPacketQueue.incomingImpl(packetQueue, packet, minecraft);
    }

    public static boolean shouldQueueOutgoingPacketImpl(Object instance, Object packet) {
        if (!((NoSlowModule)instance).isEnabled()) {
            return false;
        }

        if (!runStep335(instance, "SpookyTime")) {
            return false;
        }

        NoSlowPacketQueue packetQueue = ((NoSlowModule)instance).packetQueue;
        Minecraft minecraft = Minecraft.getInstance();
        return NoSlowPacketQueue.outgoingImpl(packetQueue, packet, minecraft);
    }

    public static void beforePlayerTickImpl(Object instance) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft obj = Minecraft.getInstance();
            NoSlowPacketQueue noSlowPacketQueue = ((NoSlowModule)instance).packetQueue;
            boolean flag;
            if (((NoSlowModule)instance).isEnabled() && runStep335(instance, "SpookyTime")) {
                flag = true;
            } else {
                flag = false;
            }

            NoSlowPacketQueue.tickImpl(noSlowPacketQueue, flag, obj);
            NoSlowUseSession.beforePlayerTickImpl(((NoSlowModule)instance).useSession, obj);
        }
    }

    public static boolean evalCheck183(Object obj) {
        return ((LocalPlayer)obj).getUseItem().getItem() instanceof CrossbowItem;
    }

    public static boolean runStep335(Object obj, Object obj2) {
        Object modeValue = ((NoSlowModule)obj).modeSetting.getValue();
        return ((String)obj2).equals(modeValue);
    }

    public static BooleanSupplier makeReturn441(NoSlowModule noSlowModule) {
        return () -> NoSlowModule.readValue840(noSlowModule);
    }

    public static BooleanSupplier makeReturn442(NoSlowModule noSlowModule) {
        return () -> NoSlowModule.readValue841(noSlowModule);
    }

    public static Runnable makeReturn443(NoSlowModule noSlowModule) {
        return () -> { NoSlowModule.writeValue519(noSlowModule); };
    }

    public static boolean readValue840(NoSlowModule noSlowModule) {
        return noSlowModule.lmb_new_0();
    }

    public static boolean readValue841(NoSlowModule noSlowModule) {
        return noSlowModule.lmb_new_1();
    }

    public static void writeValue519(NoSlowModule noSlowModule) {
        noSlowModule.lmb_new_2();
    }

}
