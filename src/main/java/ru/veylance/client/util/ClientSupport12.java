package ru.veylance.client.util;
import ru.veylance.client.api.EndpointBlockerController;

import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientSupport12 {
    private static final Object state355;
    private static final String label366 = "\\Device\\DfsClient";
    private static final int count888 = 1;
    private static final int count889 = 2;
    private static final int count890 = 4;
    private static final int count891 = 8;
    private static final int count892 = 134217728;
    private static final int count893 = 0;
    private static boolean enabled273;
    private static boolean enabled274;

    private ClientSupport12() {
    }

    public static synchronized boolean check170() {
        return enabled273;
        }

    public static synchronized boolean lock() {
        return lockImpl();
    }

    public static synchronized void unlock() {
        unlockImpl();
    }

    public static synchronized void process211() {
        if (enabled273 && evalCheck249()) {
            EndpointBlockerController.check173();
            execStep56();
        }
        }

    public static synchronized void process210() {
        if (enabled273 && evalCheck249()) {
            EndpointBlockerController.check172();
        }
        }

    private static void lmb_unlock_0() {
        execStep206(false);
        }

    private static Runnable resolveRunnable112() {
        return ((Runnable)(() -> { ClientSupport12.unlock(); }));
    }

    private static Runnable resolveRunnable11() {
        return ((Runnable)(() -> { ClientSupport12.writeValue321(); }));
    }

    public static boolean lockImpl() {
        if (enabled273) {
            return true;
        }

        if (!evalCheck249()) {
            return false;
        }

        if (!EndpointBlockerController.check172()) {
            return false;
        }

        enabled273 = true;
        if (!enabled274) {
            Runtime runtime = Runtime.getRuntime();
            Runnable task = resolveRunnable112();
            Thread thread = new Thread(task, "veylance-drive-restore");
            runtime.addShutdownHook(thread);
            enabled274 = true;
        }

        execStep607();
        execStep206(true);
        return true;
    }

    public static void unlockImpl() {
        if (evalCheck249()) {
            boolean obj = EndpointBlockerController.check173();
            execStep56();
            if (enabled273) {
                if (!obj) {
                    ((Logger)state355).warn("Helper drive unlock timed out; applied user-session fallback");
                }

                enabled273 = false;
                execStep607();
                Runnable task = resolveRunnable11();
                Thread thread = new Thread(task, "veylance-drive-refresh");
                thread.setDaemon(true);
                thread.start();
            }
        }
    }

    public static void execStep56() {
        try {
            NativeLibrary nativeLibrary = NativeLibrary.getInstance("kernel32");
            Function function = nativeLibrary.getFunction("QueryDosDeviceW");
            Function function2 = nativeLibrary.getFunction("DefineDosDeviceW");
            Memory memory = new Memory(2048L);
            WString wString = new WString("\\Device\\DfsClient");

            for (char ch = 'A'; ch <= 'Z'; ch++) {
                if (ch != 'C') {
                    String obj = (ch + ":");
                    WString wString2 = new WString(obj);

                    for (int i = 0; i < 4; i++) {
                        memory.clear(2048L);
                        Object[] args = new Object[]{wString2, memory, null};
                        Integer i2 = 1024;
                        args[2] = i2;
                        if (function.invokeInt(args) <= 0) {
                            break;
                        }

                        String wideString = memory.getWideString(0L);
                        if (!"\\Device\\DfsClient".equalsIgnoreCase(wideString)) {
                            break;
                        }

                        Object[] obj2 = new Object[3];
                        Integer i3 = 15;
                        obj2[0] = i3;
                        obj2[1] = wString2;
                        obj2[2] = wString;
                        if (function2.invokeInt(obj2) == 0) {
                            break;
                        }
                    }
                }
            }
        } catch (LinkageError | RuntimeException failure) {
            ((Logger)state355).debug("User-session drive fallback unavailable", failure);
        }
    }

    public static void execStep206(boolean flag) {
        boolean obj = flag;
        String str;
        if (obj) {
            str = "try { $s = New-Object -ComObject Shell.Application; foreach ($w in @($s.Windows())) { try { $u = [string]$w.LocationURL; if ($u -match '^file:///[abd-zABD-Z]:') { $w.Quit() } else { $w.Refresh() } } catch {} } } catch {}";
        } else {
            str = "try { $s = New-Object -ComObject Shell.Application; foreach ($w in @($s.Windows())) { try { $w.Refresh() } catch {} } } catch {}";
        }

        try {
            String[] obj2 = new String[]{"powershell.exe", "-NoProfile", "-NonInteractive", "-WindowStyle", "Hidden", "-Command", str};
            Process process = new ProcessBuilder(obj2).start();
            TimeUnit seconds = TimeUnit.SECONDS;
            if (!process.waitFor(3L, seconds)) {
                process.destroyForcibly();
            }
        } catch (Throwable failure) {
            if (!(failure instanceof InterruptedException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj3 = (Exception)failure;
            boolean flag2 = obj3 instanceof InterruptedException;
            if (flag2) {
                Thread.currentThread().interrupt();
            }

            ((Logger)state355).debug("Unable to synchronize Explorer windows", obj3);
        }

    }

    public static boolean evalCheck249() {
        String property = System.getProperty("os.name", "");
        Locale root = Locale.ROOT;
        return property.toLowerCase(root).contains("win");
    }

    public static void execStep607() {
        try {
            Function function = NativeLibrary.getInstance("shell32").getFunction("SHChangeNotify");
            Object[] args = new Object[4];
            Integer i = 134217728;
            args[0] = i;
            Integer i2 = 0;
            args[1] = i2;
            Pointer pointer = Pointer.NULL;
            args[2] = pointer;
            Pointer pointer2 = Pointer.NULL;
            args[3] = pointer2;
            function.invokeVoid(args);
        } catch (LinkageError | RuntimeException failure) {
            ((Logger)state355).debug("Unable to broadcast shell drive update", failure);
        }
    }

    public static void writeValue321() {
        lmb_unlock_0();
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/unhook/drives");
        state355 = logger;
    }
}
