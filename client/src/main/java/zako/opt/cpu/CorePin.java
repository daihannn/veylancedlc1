package zako.opt.cpu;

import com.sun.jna.Library;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.LongByReference;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.Exceptions;

public final class CorePin {
    @Generated
    private static final Logger log = LoggerFactory.getLogger("zakoopt");
    private static final int WINDOWS_CACHE_RELATION = 2;
    private static final int POWER_THROTTLING = 4;
    private static final ThreadLocal<int[]> APPLIED = ThreadLocal.withInitial(((Supplier)(() -> CorePin.lmb_static_0())));
    private static CorePin.Kernel32 kernel;
    private static CorePin.Libc libc;
    private static long best;
    private static long all;
    private static String why;
    private static volatile boolean on;
    private static volatile int generation = 1;

    public static boolean available() {
        return best != 0L;
    }

    public static void set(boolean pin) {
        if (pin != on) {
            on = pin;
            generation++;
            if (kernel != null) {
                powerThrottling(!pin);
            }
        }
    }

    public static void check() {
        int[] applied = APPLIED.get();
        int g = generation;
        if (applied[0] != g && best != 0L) {
            applied[0] = g;
            long mask = on ? best : all;
            if (kernel != null) {
                kernel.SetThreadAffinityMask(kernel.GetCurrentThread(), mask);
            } else if (libc != null) {
                libc.sched_setaffinity(0, 8L, new long[]{mask});
            }
        }
    }

    public static String status() {
        if (best == 0L) {
            return "n/a";
        }

        if (!on) {
            return "all (best " + mask(best) + ", " + why + ")";
        }

        int cpu = kernel != null ? kernel.GetCurrentProcessorNumber() : libc.sched_getcpu();
        return "best " + mask(best) + " (" + why + "), render on " + cpu;
    }

    private static void findWindows() {
        IntByReference length = new IntByReference();
        kernel.GetLogicalProcessorInformationEx(2, null, length);
        Memory buffer = new Memory(length.getValue());
        if (kernel.GetLogicalProcessorInformationEx(2, buffer, length)) {
            TreeMap<Long, Long> l3 = new TreeMap<>();

            for (long at = 0L; at < length.getValue(); at += buffer.getInt(at + 4L)) {
                if (buffer.getByte(at + 8L) == 3 && buffer.getShort(at + 48L) == 0) {
                    l3.merge(buffer.getInt(at + 12L) & 4294967295L, buffer.getLong(at + 40L), ((BiFunction)((_p0, _p1) -> CorePin.lmb_findWindows_0((Long)_p0, (Long)_p1))));
                }
            }

            if (l3.size() > 1) {
                Entry<Long, Long> biggest = l3.lastEntry();
                best = biggest.getValue();
                why = "L3 " + (biggest.getKey() >> 20) + " MB";
                return;
            }
        }

        IntByReference returned = new IntByReference();
        kernel.GetSystemCpuSetInformation(null, 0, returned, kernel.GetCurrentProcess(), 0);
        if (returned.getValue() != 0) {
            Memory sets = new Memory(returned.getValue());
            if (kernel.GetSystemCpuSetInformation(sets, returned.getValue(), returned, kernel.GetCurrentProcess(), 0)) {
                TreeMap<Integer, Long> classes = new TreeMap<>();

                for (long atx = 0L; atx < returned.getValue(); atx += sets.getInt(atx)) {
                    if (sets.getInt(atx + 4L) == 0 && sets.getShort(atx + 12L) == 0) {
                        classes.merge(sets.getByte(atx + 18L) & 255, 1L << sets.getByte(atx + 14L), ((BiFunction)((_p0, _p1) -> CorePin.lmb_findWindows_1((Long)_p0, (Long)_p1))));
                    }
                }

                if (classes.size() > 1) {
                    best = classes.lastEntry().getValue();
                    why = "performance cores";
                }
            }
        }
    }

    private static void findLinux() {
        TreeMap<Long, Long> l3 = new TreeMap<>();
        TreeMap<Long, Long> clock = new TreeMap<>();

        for (int cpu = 0; cpu < 64; cpu++) {
            Path dir = Path.of("/sys/devices/system/cpu/cpu" + cpu);
            if (Files.isDirectory(dir)) {
                long size = number(dir.resolve("cache/index3/size"));
                long freq = number(dir.resolve("cpufreq/cpuinfo_max_freq"));
                if (size > 0L) {
                    l3.merge(size, 1L << cpu, ((BiFunction)((_p0, _p1) -> CorePin.lmb_findLinux_0((Long)_p0, (Long)_p1))));
                }

                if (freq > 0L) {
                    clock.merge(freq, 1L << cpu, ((BiFunction)((_p0, _p1) -> CorePin.lmb_findLinux_1((Long)_p0, (Long)_p1))));
                }
            }
        }

        if (l3.size() > 1) {
            best = l3.lastEntry().getValue();
            why = "L3 " + (l3.lastKey() >> 10) + " MB";
        } else if (clock.size() > 1) {
            best = all & ~clock.firstEntry().getValue();
            why = "big cores";
        }
    }

    private static long number(Path file) {
        try {
            try {
                String s = Files.readString(file).trim().toUpperCase();
                return s.endsWith("K") ? Long.parseLong(s.substring(0, s.length() - 1)) : Long.parseLong(s);
            } catch (Throwable failure) {
                if (failure instanceof Exception ex) {
                    return 0L;
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static void powerThrottling(boolean allowed) {
        Memory state = new Memory(12L);
        state.setInt(0L, 1);
        state.setInt(4L, allowed ? 0 : 1);
        state.setInt(8L, 0);
        kernel.SetProcessInformation(kernel.GetCurrentProcess(), 4, state, 12);
    }

    private static String mask(long mask) {
        StringBuilder s = new StringBuilder();

        for (int i = 0; i < 64; i++) {
            if ((mask >> i & 1L) != 0L) {
                int j = i;

                while (j < 63 && (mask >> j + 1 & 1L) != 0L) {
                    j++;
                }

                s.append(s.isEmpty() ? "" : ",").append(i == j ? String.valueOf(i) : i + "-" + j);
                i = j;
            }
        }

        return s.toString();
    }

    @Generated
    private CorePin() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static Long lmb_findLinux_1(Long a, Long b) {
        return a | b;
    }

    private static Long lmb_findLinux_0(Long a, Long b) {
        return a | b;
    }

    private static Long lmb_findWindows_1(Long a, Long b) {
        return a | b;
    }

    private static Long lmb_findWindows_0(Long a, Long b) {
        return a | b;
    }

    private static int[] lmb_static_0() {
        return new int[]{0};
    }

    static {
        try {
            try {
                if (Platform.isWindows()) {
                    kernel = Native.load("kernel32", CorePin.Kernel32.class);
                    LongByReference process = new LongByReference();
                    LongByReference system = new LongByReference();
                    if (!kernel.GetProcessAffinityMask(kernel.GetCurrentProcess(), process, system)) {
                        throw new IllegalStateException("GetProcessAffinityMask failed, error " + Native.getLastError());
                    }

                    all = process.getValue();
                    findWindows();
                } else if (Platform.isLinux() || Platform.isAndroid()) {
                    libc = Native.load("c", CorePin.Libc.class);
                    long[] mask = new long[16];
                    if (libc.sched_getaffinity(0, mask.length * 8L, mask) != 0) {
                        throw new IllegalStateException("sched_getaffinity failed, errno " + Native.getLastError());
                    }

                    all = mask[0];
                    findLinux();
                }

                String forced = System.getProperty("zakoopt.corepin.mask");
                if (forced != null) {
                    best = Long.decode(forced);
                    why = "set by hand";
                }

                best = best & all;
                if (best == 0L || best == all) {
                    best = 0L;
                }
            } catch (Throwable failure) {
                log.warn("Can't read the CPU layout, best-core pinning is off", failure);
                best = 0L;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    interface Kernel32 extends Library {
        Pointer GetCurrentThread();

        Pointer GetCurrentProcess();

        long SetThreadAffinityMask(Pointer pointer, long l);

        int GetCurrentProcessorNumber();

        boolean GetProcessAffinityMask(Pointer pointer, LongByReference longByReference, LongByReference longByReference2);

        boolean GetLogicalProcessorInformationEx(int i, Pointer pointer, IntByReference intByReference);

        boolean GetSystemCpuSetInformation(Pointer pointer, int i, IntByReference intByReference, Pointer pointer2, int i2);

        boolean SetProcessInformation(Pointer pointer, int i, Pointer pointer2, int i2);
    }

    interface Libc extends Library {
        int sched_setaffinity(int i, long l, long[] longs);

        int sched_getaffinity(int i, long l, long[] longs);

        int sched_getcpu();
    }

}
