package ru.veylance.client.util;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.phys.Vec3;

public final class TeleportCommandController {
    public static final int count886 = 4;
    private static final long stamp275 = 7000L;
    private static final long stamp276 = 15000L;
    private static final long stamp277 = 1500L;
    private static final long stamp278 = 1200L;
    private static final long stamp279 = 3000L;
    private static final double coord212 = 16.0;
    private static final int count887 = 90;
    private final MillisTimer attemptTimer;
    private final MillisTimer settleTimer;
    private final MillisTimer chatArrivalTimer;
    private Object pendingCommand;
    private BooleanSupplier arrivalCheck;
    private Object startLevel;
    private Object startPosition;
    private int attempts;
    private volatile boolean positionChanged;
    private volatile boolean correctionSeen;
    private volatile boolean attemptCorrectionSeen;
    private volatile boolean teleportAnnounced;
    private volatile boolean arrivalAnnounced;
    private volatile boolean cancelAnnounced;
    private volatile String lastChat;
    private boolean settling;
    private String failure;

    public TeleportCommandController() {
        this.attemptTimer = new MillisTimer();
        this.settleTimer = new MillisTimer();
        this.chatArrivalTimer = new MillisTimer();
        this.arrivalCheck = neverArrivedSupplier();
        this.lastChat = "";
        this.failure = "";
    }

    public void begin(Minecraft minecraft, String command, BooleanSupplier arrivalCheck) {
        beginImpl(this, minecraft, command, arrivalCheck);
    }

    public void cancel() {
        cancelImpl(this);
    }

    public boolean active() {
        return activeImpl(this);
    }

    public String failure() {
        return (String)failureImpl(this);
    }

    public String command() {
        return (String)commandImpl(this);
    }

    public int attempts() {
        return attemptsImpl(this);
    }

    public String lastChat() {
        return (String)lastChatImpl(this);
    }

    public void onPositionCorrection(Vec3 position) {
        onPositionCorrectionImpl(this, position);
    }

    public void chat(String message) {
        chatImpl(this, message);
    }

    public boolean tick(Minecraft minecraft) {
        return tickImpl(this, minecraft);
    }

    public static boolean arrived(
        boolean levelChanged, boolean positionChanged, boolean arrivalAnnounced, boolean correctionSeen, boolean chatWaitElapsed, boolean customArrival
    ) {
        return arrivedImpl(levelChanged, positionChanged, arrivalAnnounced, correctionSeen, chatWaitElapsed, customArrival);
    }

    private static boolean lmb_new_0() {
        return false;
        }

    private static BooleanSupplier neverArrivedSupplier() {
        return ((BooleanSupplier)(() -> TeleportCommandController.readValue248()));
    }

    public static boolean activeImpl(Object instance) {
        Object pendingCommand = ((TeleportCommandController)instance).pendingCommand;
        return pendingCommand != null;
    }

    public static boolean arrivedImpl(boolean levelChanged, boolean flag, boolean flag2, boolean flag3, boolean chatWaitElapsed, boolean customArrival) {
        boolean obj = levelChanged;
        boolean flag4 = flag;
        boolean flag5 = flag2;
        boolean flag6 = flag3;
        boolean flag7 = chatWaitElapsed;
        boolean flag8 = customArrival;
        return obj || flag4 || flag5 && (flag6 || flag7) || flag8;
    }

    public static void cancelImpl(Object instance) {
        ((TeleportCommandController)instance).pendingCommand = null;
        ((TeleportCommandController)instance).settling = false;
    }

    public static void chatImpl(Object instance, Object message) {
        if (((TeleportCommandController)instance).pendingCommand != null) {
            String obj = ((String)message).strip();
            if (!obj.isEmpty()) {
                int obj2 = obj.length();
                String lastChat;
                if (obj2 > 90) {
                    lastChat = (obj.substring(0, 90) + "…");
                } else {
                    lastChat = obj;
                }

                ((TeleportCommandController)instance).lastChat = lastChat;
            }

            Locale root = Locale.ROOT;
            String str = obj.toLowerCase(root);
            if (str.contains("отмен")) {
                ((TeleportCommandController)instance).cancelAnnounced = true;
                ((TeleportCommandController)instance).teleportAnnounced = false;
                MillisTimer.resetImpl(((TeleportCommandController)instance).attemptTimer);
            } else if (str.contains("телепортирован")) {
                ((TeleportCommandController)instance).arrivalAnnounced = true;
                ((TeleportCommandController)instance).teleportAnnounced = true;
                MillisTimer.resetImpl(((TeleportCommandController)instance).chatArrivalTimer);
            } else if (str.contains("телепортац")) {
                ((TeleportCommandController)instance).teleportAnnounced = true;
                MillisTimer.resetImpl(((TeleportCommandController)instance).attemptTimer);
            }
        }
    }

    public static Object commandImpl(Object instance) {
        Object pendingCommand = ((TeleportCommandController)instance).pendingCommand;
        Object obj;
        if (pendingCommand == null) {
            obj = "";
        } else {
            obj = ((TeleportCommandController)instance).pendingCommand;
        }

        return obj;
    }

    public static int attemptsImpl(Object instance) {
        return ((TeleportCommandController)instance).attempts;
    }

    public static void beginImpl(Object instance, Object minecraft, Object obj, Object obj2) {
        ((TeleportCommandController)instance).pendingCommand = obj;
        ((TeleportCommandController)instance).arrivalCheck = (BooleanSupplier)obj2;
        ClientLevel level = ((Minecraft)minecraft).level;
        ((TeleportCommandController)instance).startLevel = level;
        Vec3 startPosition = ((Minecraft)minecraft).player.position();
        ((TeleportCommandController)instance).startPosition = startPosition;
        ((TeleportCommandController)instance).attempts = 0;
        ((TeleportCommandController)instance).positionChanged = false;
        ((TeleportCommandController)instance).correctionSeen = false;
        ((TeleportCommandController)instance).lastChat = "";
        ((TeleportCommandController)instance).failure = "";
        sendAttemptImpl(instance, minecraft);
    }

    public static Object failureImpl(Object instance) {
        return ((TeleportCommandController)instance).failure;
    }

    public static void onPositionCorrectionImpl(Object instance, Object position) {
        if (((TeleportCommandController)instance).pendingCommand != null && ((TeleportCommandController)instance).startPosition != null) {
            ((TeleportCommandController)instance).attemptCorrectionSeen = true;
            ((TeleportCommandController)instance).correctionSeen = true;
            Object startPosition = ((TeleportCommandController)instance).startPosition;
            double d = ((Vec3)position).distanceToSqr((Vec3)startPosition);
            int i = d != 16.0 ? (!Double.isNaN(d) && !Double.isNaN(16.0) ? Double.compare(d, 16.0) : -1) : 0;
            if (i > 0) {
                ((TeleportCommandController)instance).positionChanged = true;
            }
        }
    }

    public static Object lastChatImpl(Object instance) {
        return ((TeleportCommandController)instance).lastChat;
    }

    public static boolean tickImpl(Object instance, Object minecraft) {
        if (((TeleportCommandController)instance).pendingCommand == null) {
            return false;
        }

        if (!((TeleportCommandController)instance).settling) {
            ClientLevel level = ((Minecraft)minecraft).level;
            Object startLevel = ((TeleportCommandController)instance).startLevel;
            boolean flag = level != startLevel;
            boolean flag2 = ((TeleportCommandController)instance).positionChanged;
            boolean flag3 = ((TeleportCommandController)instance).arrivalAnnounced;
            boolean flag4 = ((TeleportCommandController)instance).attemptCorrectionSeen;
            boolean flag5 = MillisTimer.hasElapsedImpl(((TeleportCommandController)instance).chatArrivalTimer, 3000L);
            boolean flag6;
            if (((TeleportCommandController)instance).correctionSeen && ((TeleportCommandController)instance).arrivalCheck.getAsBoolean()) {
                flag6 = true;
            } else {
                flag6 = false;
            }

            if (!arrivedImpl(flag, flag2, flag3, flag4, flag5, flag6)) {
                boolean cancelAnnounced = ((TeleportCommandController)instance).cancelAnnounced;
                boolean flag7;
                if (cancelAnnounced) {
                    flag7 = MillisTimer.hasElapsedImpl(((TeleportCommandController)instance).attemptTimer, 1500L);
                } else {
                    MillisTimer attemptTimer = ((TeleportCommandController)instance).attemptTimer;
                    boolean teleportAnnounced = ((TeleportCommandController)instance).teleportAnnounced;
                    long l;
                    if (teleportAnnounced) {
                        l = 15000L;
                    } else {
                        l = 7000L;
                    }

                    flag7 = MillisTimer.hasElapsedImpl(attemptTimer, l);
                }

                if (!flag7) {
                    return false;
                }

                if (((TeleportCommandController)instance).attempts >= 4) {
                    Object pendingCommand = ((TeleportCommandController)instance).pendingCommand;
                    boolean empty = ((TeleportCommandController)instance).lastChat.isEmpty();
                    String str;
                    if (empty) {
                        str = "";
                    } else {
                        String lastChat = ((TeleportCommandController)instance).lastChat;
                        str = (" (ответ: «" + lastChat + "»)");
                    }

                    String failure = ("Сервер не телепортировал по /" + pendingCommand + str);
                    ((TeleportCommandController)instance).failure = failure;
                    ((TeleportCommandController)instance).pendingCommand = null;
                    return false;
                }

                sendAttemptImpl(instance, minecraft);
                return false;
            }
        }

        if (!((TeleportCommandController)instance).settling) {
            ((TeleportCommandController)instance).settling = true;
            MillisTimer.resetImpl(((TeleportCommandController)instance).settleTimer);
        }

        if (!MillisTimer.hasElapsedImpl(((TeleportCommandController)instance).settleTimer, 1200L)) {
            return false;
        }

        ((TeleportCommandController)instance).pendingCommand = null;
        ((TeleportCommandController)instance).settling = false;
        return true;
    }

    public static void sendAttemptImpl(Object instance, Object minecraft) {
        ((TeleportCommandController)instance).attemptCorrectionSeen = false;
        ((TeleportCommandController)instance).teleportAnnounced = false;
        ((TeleportCommandController)instance).arrivalAnnounced = false;
        ((TeleportCommandController)instance).cancelAnnounced = false;
        ((TeleportCommandController)instance).settling = false;
        int attempts = ((TeleportCommandController)instance).attempts + 1;
        ((TeleportCommandController)instance).attempts = attempts;
        MillisTimer.resetImpl(((TeleportCommandController)instance).attemptTimer);
        ClientPacketListener connection = ((Minecraft)minecraft).player.connection;
        Object pendingCommand = ((TeleportCommandController)instance).pendingCommand;
        QueuedCommandScheduler.sendDirect(connection, (String)pendingCommand, (Runnable)null);
    }

    public static boolean readValue248() {
        return lmb_new_0();
    }

}
