package ru.veylance.client.util;
import ru.veylance.client.module.misc.UnhookModule;

import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinDef.LPARAM;
import com.sun.jna.platform.win32.WinDef.LRESULT;
import com.sun.jna.platform.win32.WinDef.WPARAM;
import com.sun.jna.platform.win32.WinUser.GUITHREADINFO;
import com.sun.jna.platform.win32.WinUser.WNDENUMPROC;
import com.sun.jna.ptr.IntByReference;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.StringSelection;
import java.lang.reflect.Array;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import java.util.function.Function;

public final class PidHandoffController {
    private static final int count895 = 12;
    private static final int count896 = 256;
    private static final int count897 = 257;
    private static final int count898 = 258;
    private static final int count899 = 8;
    private static final int count900 = 13;
    private static final long stamp283 = 900000000000L;
    private static final int count901 = 400;
    private static final int count902 = 20;
    private static final Object state391;
    private static volatile Object state392;

    private PidHandoffController() {
    }

    public static long computeKey12() {
        long obj = ProcessHandle.current().pid();
        ((Set)state391).clear();

        try {
            Clipboard systemClipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            String str = Long.toString(obj);
            StringSelection stringSelection = new StringSelection(str);
            systemClipboard.setContents(stringSelection, (ClipboardOwner)null);
        } catch (Throwable err) {
        }

        execStep337();
        return obj;

        }

    public static void stop() {
        stopImpl();
    }

    private static void process214() {
        long obj = System.nanoTime() + 900000000000L;

        while (Long.compare(System.nanoTime(), obj) < 0 && UnhookModule.check150()) {
            try {
                execStep479();
            } catch (Throwable failure) {
                return;
            }

            try {
                Thread.sleep(400L);
            } catch (Throwable failure2) {
                if (failure2 instanceof InterruptedException interruptedException) {
                    return;
                }

                throw Exceptions.rethrow(failure2);
            }
        }

        }

    private static boolean lmb_pidField_0(User32 var0_arg, int[] var1_arg, HWND[] var2_arg, HWND var3_arg, Pointer var4_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = var4_arg;
        if (((User32)obj).IsWindowVisible((HWND)obj4) && ((User32)obj).IsWindowEnabled((HWND)obj4)) {
            char[] obj6 = new char[128];
            int length = Array.getLength(obj6);
            int i = ((User32)obj).GetClassName((HWND)obj4, obj6, length);
            if (i <= 0) {
                return true;
            }

            String obj7 = buildText77(obj6, 0, i);
            Locale root = Locale.ROOT;
            String str = obj7.toLowerCase(root);
            boolean flag = str.contains("richedit");
            byte b;
            if (flag) {
                b = 1;
            } else if (str.contains("edit")) {
                b = 2;
            } else {
                b = 0;
            }

            int obj8 = ((int[])obj2)[0];
            if (b > obj8) {
                ((int[])obj2)[0] = b;
                ((Object[])obj3)[0] = obj4;
            }

            return true;
        } else {
            return true;
        }

        }

    private static String lmb_isChecker_1(String var0_arg) {
        Object obj = var0_arg;
        int i = ((String)obj).lastIndexOf(92);
        int i2 = ((String)obj).lastIndexOf(47);
        int i3 = Math.max(i, i2) + 1;
        return (String)(((String)obj).substring(i3));
        }

    private static Optional lmb_isChecker_0(ProcessHandle var0_arg) {
        Object obj = var0_arg;
        return (Optional)(((ProcessHandle)obj).info().command());
        }

    private static boolean lmb_fill_0(User32 var0_arg, long l, String var3_arg, HWND var4_arg, Pointer var5_arg) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        Object obj3 = var4_arg;
        Object obj4 = var5_arg;
        long l2 = Pointer.nativeValue(((HWND)obj3).getPointer());
        Object obj5 = state391;
        Long l3 = l2;
        if (((Set)obj5).contains(l3)) {
            return true;
        }

        IntByReference intByReference = new IntByReference();
        int i = ((User32)obj).GetWindowThreadProcessId((HWND)obj3, intByReference);
        int i2 = intByReference.getValue();
        if (i2 > 0) {
            int obj6 = (int)l;
            if (i2 != obj6) {
                if (!evalCheck225(i2)) {
                    return true;
                }

                if (evalCheck398(obj, i, obj2)) {
                    Object obj7 = state391;
                    Long l4 = l2;
                    ((Set)obj7).add(l4);
                    return true;
                }

                Object obj8 = resolveObject251(obj, obj3);
                if (obj8 != null && evalCheck369(obj, obj8, obj2)) {
                    Object obj9 = state391;
                    Long l5 = l2;
                    ((Set)obj9).add(l5);
                }

                return true;
            }
        }

        return true;
        }

    private static Runnable resolveRunnable242() {
        return ((Runnable)(() -> { PidHandoffController.writeValue387(); }));
    }

    private static WNDENUMPROC resolveWNDENUMPROC(User32 user32, long l, String str) {
        return makeReturn268(user32, l, str);
    }

    private static Function<ProcessHandle, Optional> resolveFunction71() {
        return ((Function)((_p0) -> PidHandoffController.readValue527((ProcessHandle)_p0)));
    }

    private static Function<String, String> resolveFunction72() {
        return ((Function)((_p0) -> PidHandoffController.readValue528((String)_p0)));
    }

    private static WNDENUMPROC resolveWNDENUMPROC2(User32 user32, int[] ints, HWND[] hWNDArr) {
        return makeReturn269(user32, ints, hWNDArr);
    }

    private static String buildText77(char[] chars, int i, int i2) {
        return new String(chars, i, i2);
    }

    public static void stopImpl() {
        Object obj = state392;
        state392 = null;
        if (obj != null) {
            ((Thread)obj).interrupt();
        }
    }

    public static Object resolveObject251(Object obj, Object obj2) {
        if (!((User32)obj).IsWindowVisible((HWND)obj2)) {
            return null;
        }

        HWND[] obj3 = new HWND[1];
        int[] ints = new int[1];
        WNDENUMPROC wNDENUMPROC = resolveWNDENUMPROC2((User32)obj, ints, obj3);
        ((User32)obj).EnumChildWindows((HWND)obj2, wNDENUMPROC, (Pointer)null);
        return obj3[0];
    }

    public static void execStep337() {
        stopImpl();
        Runnable task = resolveRunnable242();
        Thread thread = new Thread(task, "veylance-pid-handoff");
        thread.setDaemon(true);
        state392 = thread;
        thread.start();
    }

    public static void execStep479() {
        User32 instance = User32.INSTANCE;
        long l = ProcessHandle.current().pid();
        String str = Long.toString(l);
        WNDENUMPROC wNDENUMPROC = resolveWNDENUMPROC(instance, l, str);
        instance.EnumWindows(wNDENUMPROC, (Pointer)null);
    }

    public static boolean evalCheck225(int i) {
        Optional obj = ProcessHandle.of(i);
        Function func = resolveFunction71();
        Optional opt = obj.flatMap(func);
        Function func2 = resolveFunction72();
        Optional opt2 = opt.map(func2);
        Object obj2 = opt2.orElse("");
        String str = (String)obj2;
        Locale root = Locale.ROOT;
        String str2 = str.toLowerCase(root);
        return str2.startsWith("error") && str2.endsWith(".exe");
    }

    public static boolean evalCheck369(Object obj, Object obj2, Object obj3) {
        long obj4 = (((String)obj3).length() + 1) * 2L;
        Memory memory = new Memory(obj4);
        memory.setWideString(0L, (String)obj3);
        WPARAM wparam = new WPARAM(0L);
        long l = Pointer.nativeValue(memory);
        LPARAM lparam = new LPARAM(l);
        LRESULT lRESULT = ((User32)obj).SendMessage((HWND)obj2, 12, wparam, lparam);
        return lRESULT != null && lRESULT.intValue() != 0;
    }

    public static boolean evalCheck398(Object obj, int i, Object obj2) {
        Object obj3 = obj;
        int i2 = i;
        Object obj4 = obj2;
        if (resolveObject532(obj, i) == null) {
            return false;
        }

        int obj5 = 0;

        while (true) {
            int obj6 = ((String)obj4).length() + 4;
            if (obj5 >= obj6) {
                boolean obj8 = false;
                boolean flag = false;
                int i3 = 0;

                while (true) {
                    int obj9 = ((String)obj4).length();
                    if (i3 >= obj9) {
                        if (flag) {
                            Object obj12 = resolveObject532(obj3, i2);
                            execStep366(obj3, obj12, 13, '\r');
                        }

                        return obj8;
                    }

                    Object obj10 = resolveObject532(obj3, i2);
                    if (obj10 != null) {
                        char obj11 = ((String)obj4).charAt(i3);
                        char ch = obj11;
                        execStep366(obj3, obj10, obj11, ch);
                        obj8 = true;
                        flag = true;
                    }

                    i3++;
                }
            }

            Object obj7 = resolveObject532(obj3, i2);
            execStep366(obj3, obj7, 8, '\b');
            obj5++;
        }
    }

    public static void execStep366(Object obj, Object obj2, int i, char ch) {
        if (obj2 != null) {
            LPARAM lparam = new LPARAM(1L);
            LPARAM lparam2 = new LPARAM(3221225473L);
            long l = i;
            WPARAM wparam = new WPARAM(l);
            ((User32)obj).PostMessage((HWND)obj2, 256, wparam, lparam);
            long l2 = ch;
            WPARAM wparam2 = new WPARAM(l2);
            ((User32)obj).PostMessage((HWND)obj2, 258, wparam2, lparam);
            long l3 = i;
            WPARAM wparam3 = new WPARAM(l3);
            ((User32)obj).PostMessage((HWND)obj2, 257, wparam3, lparam2);

            try {
                Thread.sleep(20L);
            } catch (Throwable failure) {
                if (!(failure instanceof InterruptedException interruptedException)) {
                    throw Exceptions.rethrow(failure);
                }

                Thread.currentThread().interrupt();
            }
        }

    }

    public static Object resolveObject532(Object obj, int i) {
        GUITHREADINFO guithreadinfo = new GUITHREADINFO();
        int cbSize = guithreadinfo.size();
        guithreadinfo.cbSize = cbSize;
        return !((User32)obj).GetGUIThreadInfo(i, guithreadinfo) ? null : guithreadinfo.hwndFocus;
    }

    public static WNDENUMPROC makeReturn268(User32 user32, long l, String str) {
        return (_p0, _p1) -> PidHandoffController.readValue526(user32, l, str, _p0, _p1);
    }

    public static WNDENUMPROC makeReturn269(User32 user32, int[] ints, HWND[] hWNDArr) {
        return (_p0, _p1) -> PidHandoffController.readValue529(user32, ints, hWNDArr, _p0, _p1);
    }

    public static void writeValue387() {
        process214();
    }

    public static boolean readValue526(User32 user32, long l, String str, HWND hWND, Pointer pointer) {
        return lmb_fill_0(user32, l, str, hWND, pointer);
    }

    public static Optional readValue527(ProcessHandle processHandle) {
        return lmb_isChecker_0(processHandle);
    }

    public static String readValue528(String str) {
        return lmb_isChecker_1(str);
    }

    public static boolean readValue529(User32 user32, int[] ints, HWND[] hWNDArr, HWND hWND, Pointer pointer) {
        return lmb_pidField_0(user32, ints, hWNDArr, hWND, pointer);
    }

    static {
        KeySetView obj = ConcurrentHashMap.newKeySet();
        state391 = obj;
    }

}
