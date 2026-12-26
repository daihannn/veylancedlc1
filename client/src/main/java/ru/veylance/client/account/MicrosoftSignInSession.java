package ru.veylance.client.account;

import com.mojang.blaze3d.Blaze3D;
import java.net.URI;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import ru.veylance.client.util.Exceptions;

public final class MicrosoftSignInSession {
    private volatile MicrosoftSignInSession.Stage stage;
    private volatile String message;
    private volatile Object deviceCode;
    private volatile boolean cancelled;

    public MicrosoftSignInSession() {
        this.stage = MicrosoftSignInSession.Stage.REQUESTING;
        this.message = "";

    }

    public MicrosoftSignInSession.Stage stage() {
        return (MicrosoftSignInSession.Stage)stageImpl(this);
    }

    public String message() {
        return (String)messageImpl(this);
    }

    public String userCode() {
        return (String)userCodeImpl(this);
    }

    public void cancel() {
        cancelImpl(this);
    }

    public long remaining() {
        return remainingImpl(this);
    }

    public String link() {
        return (String)linkImpl(this);
    }

    public void copyCode() {
        Object instance = this;
        Object code = ((MicrosoftSignInSession)instance).deviceCode;
        if (code != null) {
            KeyboardHandler keyboardHandler = Minecraft.getInstance().keyboardHandler;
            Object userCodeResult = MicrosoftAuthentication.DeviceCode.userCodeImpl(code);
            keyboardHandler.setClipboard((String)userCodeResult);
        }
        }

    public void start() {
        startImpl(this);
    }

    public void openPage() {
        openPageImpl(this);
    }

    private void runSignIn(String clientId_arg, Minecraft minecraft_arg) {
        Object instance = this;
        Object clientId = clientId_arg;
        Object minecraft = minecraft_arg;
        Object session = instance;
        Object applicationId = clientId;
        Object client = minecraft;

        try {
            MicrosoftAuthentication.progress = 0;
            MicrosoftAuthentication.DeviceCode requestedCode = MicrosoftAuthentication.deviceCode((String)applicationId);
            ((MicrosoftSignInSession)session).deviceCode = requestedCode;
            if (((MicrosoftSignInSession)session).cancelled) {
                return;
            }

            MicrosoftSignInSession.Stage waiting = MicrosoftSignInSession.Stage.WAITING;
            ((MicrosoftSignInSession)session).stage = waiting;
            Runnable pageTask = openPageTask((MicrosoftSignInSession)session);
            ((Minecraft)client).execute(pageTask);
            MicrosoftAuthentication.Profile profile = null;

            while (profile == null) {
                Thread.sleep(MicrosoftAuthentication.DeviceCode.intervalImpl(((MicrosoftSignInSession)session).deviceCode) * 1000L);
                if (((MicrosoftSignInSession)session).cancelled) {
                    return;
                }

                Object currentCode = ((MicrosoftSignInSession)session).deviceCode;
                profile = MicrosoftAuthentication.poll((String)applicationId, (MicrosoftAuthentication.DeviceCode)currentCode);
                if (profile != null) {
                    MicrosoftSignInSession.Stage signingIn = MicrosoftSignInSession.Stage.SIGNING_IN;
                    ((MicrosoftSignInSession)session).stage = signingIn;
                }
            }

            Runnable successTask = completionTask((MicrosoftSignInSession)session, profile);
            ((Minecraft)client).execute(successTask);
        } catch (Throwable failure) {
            if (failure instanceof MicrosoftAuthentication.AuthException) {
                String message = ((MicrosoftAuthentication.AuthException)failure).getMessage();
                failSignIn(session, message);
            } else {
                if (!(failure instanceof InterruptedException interruptedException)) {
                    throw Exceptions.rethrow(failure);
                }

                Thread.currentThread().interrupt();
            }
        }

        }

    private void completeSignIn(MicrosoftAuthentication.Profile profile_arg) {
        Object session = this;
        Object profile = profile_arg;
        if (!((MicrosoftSignInSession)session).cancelled) {
            AccountManager instance = AccountManager.INSTANCE;
            Object addMicrosoftResult = AccountManager.addMicrosoftImpl(instance, profile);
            if (addMicrosoftResult == null) {
                Object statusResult = AccountManager.statusImpl(instance);
                failSignIn(session, statusResult);
            } else {
                AccountManager.activateImpl(instance, addMicrosoftResult);
                MicrosoftAuthentication.progress = 4;
                MicrosoftSignInSession.Stage done = MicrosoftSignInSession.Stage.DONE;
                ((MicrosoftSignInSession)session).stage = done;
            }
        }
        }

    private static Runnable signInTask(MicrosoftSignInSession session, String clientId, Minecraft minecraft) {
        return makeReturn342(session, clientId, minecraft);
    }

    private static Runnable openPageTask(MicrosoftSignInSession session) {
        return makeReturn343(session);
    }

    private static Runnable completionTask(MicrosoftSignInSession session, MicrosoftAuthentication.Profile profile) {
        return makeReturn344(session, profile);
    }

    public static void cancelImpl(Object instance) {
        ((MicrosoftSignInSession)instance).cancelled = true;
    }

    public static Object linkImpl(Object instance) {
        Object code = ((MicrosoftSignInSession)instance).deviceCode;
        String link;
        if (code == null) {
            link = "";
        } else {
            link = ((URI)MicrosoftAuthentication.DeviceCode.pageImpl(code)).toString();
        }

        return link;
    }

    public static Object messageImpl(Object instance) {
        return ((MicrosoftSignInSession)instance).message;
    }

    public static void openPageImpl(Object instance) {
        Object code = ((MicrosoftSignInSession)instance).deviceCode;
        if (code != null) {
            KeyboardHandler keyboardHandler = Minecraft.getInstance().keyboardHandler;
            Object userCodeResult = MicrosoftAuthentication.DeviceCode.userCodeImpl(code);
            keyboardHandler.setClipboard((String)userCodeResult);
            Blaze3D.openUri((URI)MicrosoftAuthentication.DeviceCode.pageImpl(code));
        }
    }

    public static long remainingImpl(Object instance) {
        Object code = ((MicrosoftSignInSession)instance).deviceCode;
        long remainingMillis;
        if (code == null) {
            remainingMillis = -1L;
        } else {
            long expiresAtResult = MicrosoftAuthentication.DeviceCode.expiresAtImpl(code);
            long nowMillis = System.currentTimeMillis();
            long untilExpiry = expiresAtResult - nowMillis;
            remainingMillis = Math.max(0L, untilExpiry);
        }

        return remainingMillis;
    }

    public static Object stageImpl(Object instance) {
        return ((MicrosoftSignInSession)instance).stage;
    }

    public static void startImpl(Object instance) {
        Minecraft minecraft = Minecraft.getInstance();
        Object clientIdResult = AccountManager.clientIdImpl(AccountManager.INSTANCE);
        Runnable workerTask = signInTask((MicrosoftSignInSession)instance, (String)clientIdResult, minecraft);
        Thread thread = new Thread(workerTask, "Veylance Microsoft sign-in");
        thread.setDaemon(true);
        thread.start();
    }

    public static Object userCodeImpl(Object instance) {
        Object code = ((MicrosoftSignInSession)instance).deviceCode;
        Object userCode;
        if (code == null) {
            userCode = "";
        } else {
            userCode = MicrosoftAuthentication.DeviceCode.userCodeImpl(code);
        }

        return userCode;
    }

    public static void failSignIn(Object instance, Object message) {
        if (!((MicrosoftSignInSession)instance).cancelled) {
            ((MicrosoftSignInSession)instance).message = (String)message;
            MicrosoftSignInSession.Stage failed = MicrosoftSignInSession.Stage.FAILED;
            ((MicrosoftSignInSession)instance).stage = failed;
        }
    }

    public static Runnable makeReturn342(MicrosoftSignInSession microsoftSignInSession, String str, Minecraft mc) {
        return () -> { MicrosoftSignInSession.writeValue462(microsoftSignInSession, str, mc); };
    }

    public static Runnable makeReturn343(MicrosoftSignInSession microsoftSignInSession) {
        return () -> { microsoftSignInSession.openPage(); };
    }

    public static Runnable makeReturn344(MicrosoftSignInSession microsoftSignInSession, MicrosoftAuthentication.Profile profile) {
        return () -> { MicrosoftSignInSession.writeValue463(microsoftSignInSession, profile); };
    }

    public static void writeValue462(MicrosoftSignInSession microsoftSignInSession, String str, Minecraft mc) {
        microsoftSignInSession.runSignIn(str, mc);
    }

    public static void writeValue463(MicrosoftSignInSession microsoftSignInSession, MicrosoftAuthentication.Profile profile) {
        microsoftSignInSession.completeSignIn(profile);
    }

    public enum Stage {
        REQUESTING,
        WAITING,
        SIGNING_IN,
        DONE,
        FAILED;

        public static Object resolveObject579(Object obj) {
            Enum obj2 = Enum.valueOf(MicrosoftSignInSession.Stage.class, (String)obj);
            return (MicrosoftSignInSession.Stage)obj2;
        }

        public static Object resolveObject409() {
            return (MicrosoftSignInSession.Stage[])values().clone();
        }

        public static Object resolveObject587() {
            MicrosoftSignInSession.Stage[] obj = new MicrosoftSignInSession.Stage[5];
            MicrosoftSignInSession.Stage requesting = REQUESTING;
            obj[0] = requesting;
            MicrosoftSignInSession.Stage waiting = WAITING;
            obj[1] = waiting;
            MicrosoftSignInSession.Stage signingIn = SIGNING_IN;
            obj[2] = signingIn;
            MicrosoftSignInSession.Stage done = DONE;
            obj[3] = done;
            MicrosoftSignInSession.Stage failed = FAILED;
            obj[4] = failed;
            return obj;
        }
    }
}
