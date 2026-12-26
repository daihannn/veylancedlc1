package ru.veylance.client.util;

import com.sun.jna.Function;
import com.sun.jna.NativeLibrary;
import com.sun.jna.WString;
import java.lang.reflect.Array;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ExplorerHiddenFilesState {
    private static final Object state370;
    private static final String label371 = "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\Advanced";
    private static final String[] labelArray49;
    private static final int[] countArray47;
    private static final Integer[] countArray48;
    private static boolean enabled276;
    private static boolean enabled277;

    private ExplorerHiddenFilesState() {
    }

    public static synchronized boolean hide() {
        return hideImpl();
    }

    public static synchronized void process212() {
        if (enabled276) {
            int obj = 0;

            while (true) {
                int obj2 = Array.getLength(labelArray49);
                if (obj >= obj2) {
                    return;
                }

                label28: {
                    Object obj3 = labelArray49[obj];
                    Integer i = ClientSupport3.dword(2147483649L, "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\Advanced", (String)obj3);
                    if (i != null) {
                        int obj4 = i;
                        int i2 = countArray47[obj];
                        if (obj4 == i2) {
                            break label28;
                        }
                    }

                    Object obj5 = labelArray49[obj];
                    int i3 = countArray47[obj];
                    if (evalCheck211(obj5, i3)) {
                        execStep472();
                    }
                }

                obj++;
            }
        }

        }

    public static synchronized void process213() {
        if (enabled276) {
            int obj = 0;

            while (true) {
                int obj2 = Array.getLength(labelArray49);
                if (obj >= obj2) {
                    enabled276 = false;
                    execStep472();
                    return;
                }

                execStep887(obj);
                obj++;
            }
        }

        }

    private static Runnable resolveRunnable154() {
        return ((Runnable)(() -> { ExplorerHiddenFilesState.process213(); }));
    }

    public static boolean hideImpl() {
        if (enabled276) {
            return true;
        }

        String obj = System.getProperty("os.name", "");
        Locale locale = Locale.ROOT;
        if (!obj.toLowerCase(locale).contains("win")) {
            return false;
        }

        int obj2 = 0;

        while (true) {
            int obj3 = Array.getLength(labelArray49);
            if (obj2 >= obj3) {
                boolean obj6 = true;
                int i2 = 0;

                while (true) {
                    int obj7 = Array.getLength(labelArray49);
                    if (i2 >= obj7) {
                        if (obj6) {
                            enabled276 = true;
                            execStep472();
                            if (!enabled277) {
                                Runtime obj11 = Runtime.getRuntime();
                                Runnable task = resolveRunnable154();
                                Thread thread = new Thread(task, "veylance-explorer-restore");
                                obj11.addShutdownHook(thread);
                                enabled277 = true;
                            }

                            return true;
                        } else {
                            int obj9 = 0;

                            while (true) {
                                int obj10 = Array.getLength(labelArray49);
                                if (obj9 >= obj10) {
                                    ((Logger)state370).warn("Unable to turn off hidden-file display in Explorer");
                                    return false;
                                }

                                execStep887(obj9);
                                obj9++;
                            }
                        }
                    }

                    Object obj8 = labelArray49[i2];
                    int i3 = countArray47[i2];
                    if (!evalCheck211(obj8, i3)) {
                        obj6 = false;
                    }

                    i2++;
                }
            }

            Integer[] obj4 = countArray48;
            Object obj5 = labelArray49[obj2];
            Integer i = ClientSupport3.dword(2147483649L, "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\Advanced", (String)obj5);
            obj4[obj2] = i;
            obj2++;
        }

    }

    public static void execStep472() {
        try {
            Function obj = NativeLibrary.getInstance("user32").getFunction("SendNotifyMessageW");
            Object[] args = new Object[4];
            Integer i = 65535;
            args[0] = i;
            Integer i2 = 26;
            args[1] = i2;
            Integer i3 = 0;
            args[2] = i3;
            WString wString = new WString("ShellState");
            args[3] = wString;
            obj.invokeInt(args);
            Function func = NativeLibrary.getInstance("shell32").getFunction("SHChangeNotify");
            Object[] args2 = new Object[4];
            Integer i4 = 134217728;
            args2[0] = i4;
            Integer i5 = 0;
            args2[1] = i5;
            args2[2] = null;
            args2[3] = null;
            func.invokeVoid(args2);
        } catch (LinkageError | RuntimeException obj2) {
            ((Logger)state370).debug("Unable to refresh Explorer windows", obj2);
        }
    }

    public static boolean evalCheck211(Object obj, int i) {
        if (!ClientSupport3.setDword(2147483649L, "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\Advanced", (String)obj, i)) {
            return false;
        }

        Integer obj2 = ClientSupport3.dword(2147483649L, "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\Advanced", (String)obj);
        if (obj2 != null && obj2 == i) {
            return true;
        }

        Object obj3 = state370;
        Integer i2 = i;
        ((Logger)obj3).warn("Explorer setting {} did not take the value {}", obj, i2);
        return false;
    }

    public static void execStep887(int i) {
        int obj = i;
        Object obj2 = countArray48[i];
        Integer[] iArr = countArray48;
        iArr[i] = null;
        if (obj2 == null) {
            long obj3 = ClientSupport3.openWritable(2147483649L, "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\Advanced");
            if (Long.compare(obj3, 0L) != 0) {
                try {
                    Object obj4 = labelArray49[obj];
                    ClientSupport3.deleteValue(obj3, (String)obj4);
                } catch (Throwable err) {
                    ClientSupport3.close(obj3);
                    throw Exceptions.rethrow(err);
                }

                ClientSupport3.close(obj3);
            }
        } else {
            Object obj5 = labelArray49[i];
            int i2 = (Integer)obj2;
            if (!ClientSupport3.setDword(2147483649L, "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\Advanced", (String)obj5, i2)) {
                Object obj6 = state370;
                Object obj7 = labelArray49[i];
                ((Logger)obj6).warn("Unable to restore Explorer setting {}", obj7);
            }
        }


    }

    static {
        Logger obj = LoggerFactory.getLogger("veylance/unhook/explorer");
        state370 = obj;
        String[] strings = new String[]{"Hidden", "ShowSuperHidden"};
        labelArray49 = strings;
        int[] ints = new int[]{2, 0};
        countArray47 = ints;
        int i = Array.getLength(labelArray49);
        Integer[] iArr = new Integer[i];
        countArray48 = iArr;

    }

}
