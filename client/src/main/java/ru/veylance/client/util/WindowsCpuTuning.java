package ru.veylance.client.util;

import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WindowsCpuTuning {
    private static final Logger LOGGER;
    private static final int count1223 = 4;
    private static final int count1224 = 1;
    private static final int count1225 = 4;
    private static final int count1226 = 32;
    private static final int count1227 = 32768;
    private static final int count1228 = 128;
    private static final int count1229 = 0;
    private static final int count1230 = 2;
    private static NativeLibrary kernel32;

    private WindowsCpuTuning() {
    }

    public static boolean isAvailable() {
        return Platform.isWindows() && !Boolean.getBoolean("veylance.noCpuTuning");
    }

    public static String apply(boolean preferPerformanceCores, boolean dedicatedRenderCore, boolean disablePowerThrottling, int priorityLevel) {
        if (!isAvailable()) {
            return "";
        }

        try {
            Pointer obj = function("GetCurrentProcess").invokePointer(new Object[0]);
            Pointer pointer = function("GetCurrentThread").invokePointer(new Object[0]);
            ArrayList list = new ArrayList();
            List list2 = cpuSets(obj);
            if (!list2.isEmpty()) {
                int obj2 = list2.stream().mapToInt(((ToIntFunction)((_p0) -> ((WindowsCpuTuning.CpuSet)_p0).efficiency()))).max().orElse(0);
                int i = list2.stream().mapToInt(((ToIntFunction)((_p0) -> ((WindowsCpuTuning.CpuSet)_p0).efficiency()))).min().orElse(0);
                boolean flag = obj2 > i;
                List list3 = list2.stream().filter(makePredicate57(flag, obj2)).toList();
                TreeMap treeMap = new TreeMap();

                for (WindowsCpuTuning.CpuSet cpuSet : (Iterable<WindowsCpuTuning.CpuSet>)(Object)(list3)) {
                    ((java.util.List)treeMap.computeIfAbsent(cpuSet.core(), ((java.util.function.Function)((_p0) -> WindowsCpuTuning.readValue155((Integer)_p0))))).add(cpuSet);
                }

                int obj6 = -1;
                int i2 = -1;

                for (Entry entry : (Iterable<Entry>)(Object)(treeMap.entrySet())) {
                    if (treeMap.size() <= 1 || !((Integer)entry.getKey()).equals(treeMap.firstKey())) {
                        int obj3 = ((List)entry.getValue()).stream().mapToInt(((ToIntFunction)((_p0) -> ((WindowsCpuTuning.CpuSet)_p0).scheduling()))).max().orElse(0);
                        if (obj3 > i2) {
                            i2 = obj3;
                            obj6 = (Integer)entry.getKey();
                        }
                    }
                }

                boolean obj7 = dedicatedRenderCore && treeMap.size() >= 3 && obj6 >= 0;
                List list4 = list3.stream().filter(makePredicate58(obj7, obj6)).toList();
                if (preferPerformanceCores && (flag || obj7)) {
                    int[] obj4 = list4.stream().mapToInt(((ToIntFunction)((_p0) -> ((WindowsCpuTuning.CpuSet)_p0).id()))).toArray();
                    if (ok(function("SetProcessDefaultCpuSets").invokeInt(new Object[]{obj, obj4, obj4.length}))) {
                        list.add(flag ? "P-ядра: " + list3.size() + " потоков" : "ядра: " + list4.size() + " потоков");
                    }
                } else {
                    function("SetProcessDefaultCpuSets").invokeInt(new Object[]{obj, null, 0});
                    if (flag && !preferPerformanceCores) {
                        list.add("все ядра");
                    }
                }

                if (obj7) {
                    int[] obj8 = ((List)treeMap.get(obj6)).stream().mapToInt(((ToIntFunction)((_p0) -> ((WindowsCpuTuning.CpuSet)_p0).id()))).toArray();
                    if (ok(function("SetThreadSelectedCpuSets").invokeInt(new Object[]{pointer, obj8, obj8.length}))) {
                        list.add("рендер на ядре " + obj6);
                    }
                } else {
                    function("SetThreadSelectedCpuSets").invokeInt(new Object[]{pointer, null, 0});
                }
            }

            Memory memory = new Memory(12L);
            memory.setInt(0L, 1);
            memory.setInt(4L, disablePowerThrottling ? 5 : 0);
            memory.setInt(8L, 0);
            if (ok(function("SetProcessInformation").invokeInt(new Object[]{obj, 4, memory, 12})) && disablePowerThrottling) {
                list.add("без энергосбережения");
            }

            int obj5 = priorityLevel >= 2 ? 128 : (priorityLevel == 1 ? 32768 : 32);
            if (ok(function("SetPriorityClass").invokeInt(new Object[]{obj, obj5})) && priorityLevel > 0) {
                list.add(priorityLevel >= 2 ? "высокий приоритет" : "приоритет выше обычного");
            }

            function("SetThreadPriority").invokeInt(new Object[]{pointer, dedicatedRenderCore ? 2 : 0});
            return String.join(" · ", list);
        } catch (Throwable failure) {
            LOGGER.warn("CPU tuning failed", failure);
            return "";
        }
    }

    public static void reset() {
        if (isAvailable()) {
            try {
                Pointer obj = function("GetCurrentProcess").invokePointer(new Object[0]);
                Pointer pointer = function("GetCurrentThread").invokePointer(new Object[0]);
                function("SetProcessDefaultCpuSets").invokeInt(new Object[]{obj, null, 0});
                function("SetThreadSelectedCpuSets").invokeInt(new Object[]{pointer, null, 0});
                Memory memory = new Memory(12L);
                memory.setInt(0L, 1);
                memory.setInt(4L, 0);
                memory.setInt(8L, 0);
                function("SetProcessInformation").invokeInt(new Object[]{obj, 4, memory, 12});
                function("SetPriorityClass").invokeInt(new Object[]{obj, 32});
                function("SetThreadPriority").invokeInt(new Object[]{pointer, 0});
            } catch (Throwable failure) {
                LOGGER.warn("CPU tuning reset failed", failure);
            }
        }
    }

    private static List cpuSets(Pointer process) {
        ArrayList obj = new ArrayList();
        IntByReference intByReference = new IntByReference();
        Function func = function("GetSystemCpuSetInformation");
        func.invokeInt(new Object[]{null, 0, intByReference, process, 0});
        if (intByReference.getValue() <= 0) {
            return obj;
        }

        Memory memory = new Memory(intByReference.getValue());
        if (!ok(func.invokeInt(new Object[]{memory, intByReference.getValue(), intByReference, process, 0}))) {
            return obj;
        }

        long obj2 = 0L;

        while (obj2 + 32L <= intByReference.getValue()) {
            int obj3 = memory.getInt(obj2);
            int i = memory.getInt(obj2 + 4L);
            if (obj3 <= 0) {
                break;
            }

            if (i == 0) {
                int obj4 = memory.getInt(obj2 + 8L);
                int i2 = memory.getByte(obj2 + 15L) & 255;
                int i3 = memory.getByte(obj2 + 18L) & 255;
                int i4 = memory.getByte(obj2 + 19L) & 255;
                int i5 = memory.getByte(obj2 + 20L) & 255;
                obj.add(new WindowsCpuTuning.CpuSet(obj4, i2, i3, i5, (i4 & 1) != 0));
            }

            obj2 += obj3;
        }

        return obj;
    }

    private static Function function(String name) {
        if (kernel32 == null) {
            kernel32 = NativeLibrary.getInstance("kernel32");
        }

        return kernel32.getFunction(name);
    }

    private static boolean ok(int result) {
        return result != 0;
    }

    private static boolean lmb_apply_2(boolean flag, int i, WindowsCpuTuning.CpuSet cpuSet) {
        return !flag || cpuSet.core() != i;
    }

    private static List lmb_apply_1(Integer i) {
        return new ArrayList();
    }

    private static boolean lmb_apply_0(boolean flag, int i, WindowsCpuTuning.CpuSet cpuSet) {
        return !flag || cpuSet.efficiency() == i;
    }

    public static Predicate<WindowsCpuTuning.CpuSet> makePredicate57(boolean flag, int i) {
        return (_p0) -> WindowsCpuTuning.readValue154(flag, i, (WindowsCpuTuning.CpuSet)_p0);
    }

    public static Predicate<WindowsCpuTuning.CpuSet> makePredicate58(boolean flag, int i) {
        return (_p0) -> WindowsCpuTuning.readValue156(flag, i, (WindowsCpuTuning.CpuSet)_p0);
    }

    public static boolean readValue154(boolean flag, int i, WindowsCpuTuning.CpuSet cpuSet) {
        return lmb_apply_0(flag, i, cpuSet);
    }

    public static List readValue155(Integer i) {
        return lmb_apply_1(i);
    }

    public static boolean readValue156(boolean flag, int i, WindowsCpuTuning.CpuSet cpuSet) {
        return lmb_apply_2(flag, i, cpuSet);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/cpu");
        LOGGER = logger;
    }

    public record CpuSet(int id, int core, int efficiency, int scheduling, boolean parked) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, WindowsCpuTuning.CpuSet.class, "id;core;efficiency;scheduling;parked", "1:id\n1:core\n1:efficiency\n1:scheduling\n1:parked"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, WindowsCpuTuning.CpuSet.class, "id;core;efficiency;scheduling;parked", "1:id\n1:core\n1:efficiency\n1:scheduling\n1:parked"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, WindowsCpuTuning.CpuSet.class, "id;core;efficiency;scheduling;parked", "1:id\n1:core\n1:efficiency\n1:scheduling\n1:parked"
            );
        }
    }

}
