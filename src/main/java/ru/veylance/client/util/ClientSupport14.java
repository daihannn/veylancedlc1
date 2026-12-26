package ru.veylance.client.util;

import java.io.IOException;
import java.lang.foreign.AddressLayout;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.foreign.Linker.Option;
import java.lang.foreign.ValueLayout.OfByte;
import java.lang.foreign.ValueLayout.OfInt;
import java.lang.foreign.ValueLayout.OfLong;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientSupport14 {
    private static final Object state384;
    private static final String[] labelArray53;
    private static final byte[] rawByteArray3;
    private static final int count894 = 64;
    private final Map table82;
    private Object state385;
    private Object state386;
    private Object state387;
    private Object state388;
    private Object state389;
    private Object state390;

    public ClientSupport14() {
        this.table82 = new LinkedHashMap();
    }

    public synchronized void hide() {
        hideImpl(this);
    }

    public synchronized void reveal() {
        revealImpl(this);
    }

    private static Function<ProcessHandle, Boolean> resolveFunction20() {
        return ((Function)((_p0) -> new Boolean(((ProcessHandle)_p0).isAlive())));
    }

    private static MemorySegment resolveMemorySegment7(MethodHandle methodHandle, MemorySegment memorySegment) {
        try {
            return (MemorySegment)methodHandle.invokeExact((MemorySegment)memorySegment);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static MemorySegment resolveMemorySegment4(MethodHandle methodHandle, MemorySegment memorySegment, MemorySegment memorySegment2) {
        try {
            return (MemorySegment)methodHandle.invokeExact((MemorySegment)memorySegment, (MemorySegment)memorySegment2);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int calcNum264(MethodHandle methodHandle, MemorySegment memorySegment, long l, int i, MemorySegment memorySegment2) {
        try {
            return (int)methodHandle.invokeExact((MemorySegment)memorySegment, (long)l, (int)i, (MemorySegment)memorySegment2);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int calcNum218(MethodHandle methodHandle, MemorySegment memorySegment, long l, int i, MemorySegment memorySegment2) {
        try {
            return (int)methodHandle.invokeExact((MemorySegment)memorySegment, (long)l, (int)i, (MemorySegment)memorySegment2);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int calcNum272(MethodHandle methodHandle, MemorySegment memorySegment, MemorySegment memorySegment2, long l) {
        try {
            return (int)methodHandle.invokeExact((MemorySegment)memorySegment, (MemorySegment)memorySegment2, (long)l);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static MemorySegment resolveMemorySegment9(MethodHandle methodHandle) {
        try {
            return (MemorySegment)methodHandle.invokeExact();
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void hideImpl(Object instance) {
        if (ClientSupport22.platformWindows()) {
            int obj = calcNum133(instance);
            boolean empty = ((ClientSupport14)instance).table82.isEmpty();
            int i;
            if (empty) {
                i = calcNum9(instance);
            } else {
                i = ((ClientSupport14)instance).table82.size();
            }

            Object obj2 = state384;
            Integer i2 = obj;
            Integer i3 = i;
            ((Logger)obj2).info("Perf data masked: {} files removed, {} attach entry points stubbed", i2, i3);
        }
    }

    public static void revealImpl(Object instance) {
        Object obj = instance;
        if (!((ClientSupport14)instance).table82.isEmpty()) {
            for (Object obj2 : ((ClientSupport14)instance).table82.entrySet()) {
                Entry obj3 = (Entry)obj2;
                Object key = obj3.getKey();
                long l = (Long)key;
                Object obj4 = obj3.getValue();
                byte[] bytes = (byte[])obj4;
                if (!evalCheck42(obj, l, bytes)) {
                    Object obj5 = state384;
                    Object key2 = obj3.getKey();
                    String str = Long.toHexString((Long)key2);
                    ((Logger)obj5).warn("Unable to restore the attach entry point at {}", str);
                }
            }

            ((ClientSupport14)obj).table82.clear();
        }
    }

    public static int calcNum9(Object obj) {
        try {
            Object obj2 = obj;
            if (!evalCheck177(obj)) {
                return 0;
            }

            int obj3 = 0;
            String[] strings = labelArray53;
            int length = Array.getLength(strings);

            for (int i = 0; i < length; i++) {
                Object obj4 = strings[i];
                long l = calcNum20(obj2, "jvm.dll", obj4);
                if (Long.compare(l, 0L) != 0) {
                    int length2 = Array.getLength(rawByteArray3);
                    Object obj5 = resolveObject207(obj2, l, length2);
                    if (obj5 != null) {
                        byte[] obj6 = rawByteArray3;
                        if (evalCheck42(obj2, l, obj6)) {
                            Map obj7 = ((ClientSupport14)obj2).table82;
                            Long l2 = l;
                            obj7.put(l2, obj5);
                            obj3++;
                        }
                    }
                }
            }

            if (obj3 == 0) {
                ((Logger)state384).warn("Unable to stub the JVM attach entry points");
            }

            return obj3;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean evalCheck42(Object obj, long l, Object obj2) {
        try {
            Object obj3 = obj;
            long l2 = l;
            Object obj4 = obj2;
            if (!evalCheck177(obj)) {
                return false;
            }

            try (Arena arena = Arena.ofConfined()) {
                OfInt javaInt = ValueLayout.JAVA_INT;
                MemorySegment memorySegment = arena.allocate(javaInt);
                Object obj5 = ((ClientSupport14)obj3).state388;
                MemorySegment memorySegment2 = MemorySegment.ofAddress(l2);
                long length = Array.getLength(obj4);
                if (calcNum264((MethodHandle)obj5, memorySegment2, length, 64, memorySegment) != 0) {
                    MemorySegment obj6 = MemorySegment.ofAddress(l2);
                    long length2 = Array.getLength(obj4);
                    MemorySegment memorySegment3 = obj6.reinterpret(length2);
                    OfByte javaByte = ValueLayout.JAVA_BYTE;
                    int length3 = Array.getLength(obj4);
                    MemorySegment.copy(obj4, 0, memorySegment3, javaByte, 0L, length3);
                    OfInt javaInt2 = ValueLayout.JAVA_INT;
                    int i = memorySegment.get(javaInt2, 0L);
                    OfInt javaInt3 = ValueLayout.JAVA_INT;
                    MemorySegment memorySegment4 = arena.allocate(javaInt3);
                    Object obj7 = ((ClientSupport14)obj3).state388;
                    MemorySegment memorySegment5 = MemorySegment.ofAddress(l2);
                    long length4 = Array.getLength(obj4);
                    int i2 = calcNum218((MethodHandle)obj7, memorySegment5, length4, i, memorySegment4);
                    Object obj8 = ((ClientSupport14)obj3).state389;
                    Object obj9 = ((ClientSupport14)obj3).state390;
                    MemorySegment memorySegment6 = MemorySegment.ofAddress(l2);
                    long length5 = Array.getLength(obj4);
                    int i3 = calcNum272((MethodHandle)obj8, (MemorySegment)obj9, memorySegment6, length5);
                    if (i2 == 0 || i3 == 0) {
                        Object obj10 = state384;
                        String str = Long.toHexString(l2);
                        ((Logger)obj10).debug("Page protection or cache flush incomplete at {}", str);
                    }

                    return true;
                } else {
                    return false;
                }
            } catch (Throwable failure3) {
                Object obj11 = state384;
                String str2 = Long.toHexString(l);
                ((Logger)obj11).debug("Unable to patch the code at {}", str2, failure3);
                return false;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int calcNum133(Object obj) {
        try {
            try {
                Object obj2 = resolveObject605();
                if (obj2 != null) {
                    LinkOption[] obj3 = new LinkOption[0];
                    if (Files.isDirectory((Path)obj2, obj3)) {
                        long obj4 = ProcessHandle.current().pid();
                        int i = 0;
                        ArrayList list = new ArrayList();

                        try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj2)) {
                            for (Object obj5 : directoryStream) {
                                Path obj6 = (Path)obj5;
                                list.add(obj6);
                            }
                        } catch (Throwable failure3) {
                            if (!(failure3 instanceof RuntimeException) && !(failure3 instanceof IOException)) {
                                throw Exceptions.rethrow(failure3);
                            }

                            Exception obj13 = (Exception)failure3;
                            ((Logger)state384).debug("Unable to list {}", obj2, obj13);
                            return 0;
                        }

                        Iterator obj7 = list.iterator();

                        while (true) {
                            Object obj11;
                            Path path;
                            do {
                                long obj9;
                                while (true) {
                                    if (!obj7.hasNext()) {
                                        return i;
                                    }

                                    Object obj8 = obj7.next();
                                    path = (Path)obj8;
                                    Path fileName = path.getFileName();
                                    if (fileName != null) {
                                        try {
                                            obj9 = Long.parseLong(fileName.toString());
                                            break;
                                        } catch (NumberFormatException numberFormatException) {
                                        }
                                    }
                                }

                                if (Long.compare(obj9, obj4) == 0) {
                                    break;
                                }

                                Optional obj10 = ProcessHandle.of(obj9);
                                Function func = resolveFunction20();
                                Optional opt = obj10.map(func);
                                Boolean flag = false;
                                obj11 = opt.orElse(flag);
                            } while ((Boolean)obj11);

                            try {
                                if (Files.deleteIfExists(path)) {
                                    i++;
                                }
                            } catch (Throwable failure5) {
                                if (!(failure5 instanceof RuntimeException) && !(failure5 instanceof IOException)) {
                                    throw Exceptions.rethrow(failure5);
                                }

                                Exception obj12 = (Exception)failure5;
                                ((Logger)state384).debug("Unable to remove {}", path, obj12);
                            }
                        }
                    }
                }

                return 0;
            } catch (Throwable failure6) {
                throw Exceptions.rethrow(failure6);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static long calcNum20(Object obj, Object obj2, Object obj3) {
        try {
            Object obj4 = obj;
            Object obj5 = obj2;
            Object obj6 = obj3;

            try (Arena arena = Arena.ofConfined()) {
                Charset utf16le = StandardCharsets.UTF_16LE;
                MemorySegment memorySegment = arena.allocateFrom((String)obj5, utf16le);
                MemorySegment memorySegment2 = resolveMemorySegment7((MethodHandle)((ClientSupport14)obj4).state386, memorySegment);
                if (Long.compare(memorySegment2.address(), 0L) != 0) {
                    MemorySegment obj7 = arena.allocateFrom((String)obj6);
                    return resolveMemorySegment4((MethodHandle)((ClientSupport14)obj4).state387, memorySegment2, obj7).address();
                } else {
                    return 0L;
                }
            } catch (Throwable failure3) {
                Object obj8 = state384;
                Object[] args = new Object[]{obj2, obj3, failure3};
                ((Logger)obj8).debug("Unable to resolve {}!{}", args);
                return 0L;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject207(Object obj, long l, int i) {
        long obj2 = l;
        int i2 = i;

        try {
            MemorySegment obj3 = MemorySegment.ofAddress(obj2);
            long l2 = i2;
            MemorySegment memorySegment = obj3.reinterpret(l2);
            byte[] bytes = new byte[i2];
            OfByte javaByte = ValueLayout.JAVA_BYTE;
            MemorySegment.copy(memorySegment, javaByte, 0L, bytes, 0, i2);
            return bytes;
        } catch (RuntimeException failure) {
            Object obj4 = state384;
            String str = Long.toHexString(l);
            ((Logger)obj4).debug("Unable to read the code at {}", str, failure);
            return null;
        }
    }

    public static boolean evalCheck177(Object obj) {
        Object obj2 = obj;
        if (((ClientSupport14)obj).state387 != null) {
            return true;
        }

        try {
            Arena obj3 = Arena.ofShared();
            ((ClientSupport14)obj2).state385 = obj3;
            Linker linker = Linker.nativeLinker();
            Object obj4 = ((ClientSupport14)obj2).state385;
            SymbolLookup symbolLookup = SymbolLookup.libraryLookup("kernel32", (Arena)obj4);
            MemorySegment memorySegment = symbolLookup.findOrThrow("GetModuleHandleW");
            AddressLayout address = ValueLayout.ADDRESS;
            MemoryLayout[] memoryLayoutArr = new MemoryLayout[1];
            AddressLayout address2 = ValueLayout.ADDRESS;
            memoryLayoutArr[0] = address2;
            FunctionDescriptor functionDescriptor = FunctionDescriptor.of(address, memoryLayoutArr);
            Option[] optionArr = new Option[0];
            MethodHandle methodHandle = linker.downcallHandle(memorySegment, functionDescriptor, optionArr);
            ((ClientSupport14)obj2).state386 = methodHandle;
            MemorySegment memorySegment2 = symbolLookup.findOrThrow("GetProcAddress");
            AddressLayout address3 = ValueLayout.ADDRESS;
            MemoryLayout[] memoryLayoutArr2 = new MemoryLayout[2];
            AddressLayout address4 = ValueLayout.ADDRESS;
            memoryLayoutArr2[0] = address4;
            AddressLayout address5 = ValueLayout.ADDRESS;
            memoryLayoutArr2[1] = address5;
            FunctionDescriptor functionDescriptor2 = FunctionDescriptor.of(address3, memoryLayoutArr2);
            Option[] optionArr2 = new Option[0];
            MethodHandle methodHandle2 = linker.downcallHandle(memorySegment2, functionDescriptor2, optionArr2);
            ((ClientSupport14)obj2).state387 = methodHandle2;
            MemorySegment memorySegment3 = symbolLookup.findOrThrow("VirtualProtect");
            OfInt javaInt = ValueLayout.JAVA_INT;
            MemoryLayout[] memoryLayoutArr3 = new MemoryLayout[4];
            AddressLayout address6 = ValueLayout.ADDRESS;
            memoryLayoutArr3[0] = address6;
            OfLong javaLong = ValueLayout.JAVA_LONG;
            memoryLayoutArr3[1] = javaLong;
            OfInt javaInt2 = ValueLayout.JAVA_INT;
            memoryLayoutArr3[2] = javaInt2;
            AddressLayout address7 = ValueLayout.ADDRESS;
            memoryLayoutArr3[3] = address7;
            FunctionDescriptor functionDescriptor3 = FunctionDescriptor.of(javaInt, memoryLayoutArr3);
            Option[] optionArr3 = new Option[0];
            MethodHandle methodHandle3 = linker.downcallHandle(memorySegment3, functionDescriptor3, optionArr3);
            ((ClientSupport14)obj2).state388 = methodHandle3;
            MemorySegment memorySegment4 = symbolLookup.findOrThrow("FlushInstructionCache");
            OfInt javaInt3 = ValueLayout.JAVA_INT;
            MemoryLayout[] memoryLayoutArr4 = new MemoryLayout[3];
            AddressLayout address8 = ValueLayout.ADDRESS;
            memoryLayoutArr4[0] = address8;
            AddressLayout address9 = ValueLayout.ADDRESS;
            memoryLayoutArr4[1] = address9;
            OfLong javaLong2 = ValueLayout.JAVA_LONG;
            memoryLayoutArr4[2] = javaLong2;
            FunctionDescriptor functionDescriptor4 = FunctionDescriptor.of(javaInt3, memoryLayoutArr4);
            Option[] optionArr4 = new Option[0];
            MethodHandle methodHandle4 = linker.downcallHandle(memorySegment4, functionDescriptor4, optionArr4);
            ((ClientSupport14)obj2).state389 = methodHandle4;
            MemorySegment memorySegment5 = symbolLookup.findOrThrow("GetCurrentProcess");
            AddressLayout address10 = ValueLayout.ADDRESS;
            MemoryLayout[] memoryLayoutArr5 = new MemoryLayout[0];
            FunctionDescriptor functionDescriptor5 = FunctionDescriptor.of(address10, memoryLayoutArr5);
            Option[] optionArr5 = new Option[0];
            MemorySegment memorySegment6 = resolveMemorySegment9(linker.downcallHandle(memorySegment5, functionDescriptor5, optionArr5));
            ((ClientSupport14)obj2).state390 = memorySegment6;
            return true;
        } catch (Throwable failure) {
            ((Logger)state384).debug("Unable to bind the patching helpers", failure);
            ((ClientSupport14)obj).state387 = null;
            return false;
        }
    }

    public static Object resolveObject605() {
        String obj = System.getProperty("java.io.tmpdir");
        if (obj == null || obj.isBlank()) {
            obj = System.getenv("TEMP");
        }

        if (obj != null && !obj.isBlank()) {
            String property = System.getProperty("user.name", "");
            if (property.isBlank()) {
                return null;
            }

            try {
                String[] obj2 = new String[1];
                String str = ("hsperfdata_" + property);
                obj2[0] = str;
                return Path.of(obj, obj2);
            } catch (RuntimeException failure) {
                return null;
            }
        } else {
            return null;
        }
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/unhook/perfdata");
        state384 = logger;
        String[] strings = new String[]{"JVM_EnqueueOperation", "JVM_EnqueueOperation_v2"};
        labelArray53 = strings;
        byte[] bytes = new byte[]{-72, -1, -1, -1, -1, -61};
        rawByteArray3 = bytes;
    }
}
