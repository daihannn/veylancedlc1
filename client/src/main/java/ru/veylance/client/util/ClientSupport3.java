package ru.veylance.client.util;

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
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientSupport3 {
    private static final Object state419;
    public static final long stamp298 = 2147483649L;
    public static final long stamp299 = 2147483650L;
    public static final int count909 = 131097;
    public static final int count910 = 983103;
    public static final int count911 = 1;
    public static final int count912 = 2;
    public static final int count913 = 4;
    private static final int count914 = 0;
    private static final int count915 = 234;
    private static final int count916 = 259;
    private static final Object state420;
    private static final Object state421;
    private static final Object state422;
    private static final Object state423;
    private static final Object state424;
    private static final Object state425;
    private static final Object state426;
    private static final Object state427;

    private ClientSupport3() {
    }

    public static long open(long l, String str, int i) {
        return openImpl(l, str, i);
    }

    public static void close(long l) {
        closeImpl(l);
    }

    public static long openWritable(long l, String str) {
        return openWritableImpl(l, str);
    }

    public static List subKeys(long l) {
        try {
            long obj = l;
            ArrayList list = new ArrayList();
            if (state423 != null && Long.compare(l, 0L) != 0) {
                try (Arena arena = Arena.ofConfined()) {
                    MemorySegment obj2 = arena.allocate(1024L);
                    OfInt javaInt = ValueLayout.JAVA_INT;
                    MemorySegment memorySegment = arena.allocate(javaInt);

                    for (int i = 0; i < 4096; i++) {
                        OfInt javaInt2 = ValueLayout.JAVA_INT;
                        memorySegment.set(javaInt2, 0L, 511);
                        Object obj3 = state423;
                        MemorySegment memorySegment2 = MemorySegment.ofAddress(obj);
                        MemorySegment memorySegment3 = MemorySegment.NULL;
                        MemorySegment memorySegment4 = MemorySegment.NULL;
                        MemorySegment memorySegment5 = MemorySegment.NULL;
                        MemorySegment memorySegment6 = MemorySegment.NULL;
                        if (calcNum297((MethodHandle)obj3, memorySegment2, i, obj2, memorySegment, memorySegment3, memorySegment4, memorySegment5, memorySegment6) != 0) {
                            break;
                        }

                        OfInt javaInt3 = ValueLayout.JAVA_INT;
                        int i2 = memorySegment.get(javaInt3, 0L);
                        Object obj4 = resolveObject8(obj2, i2);
                        list.add(obj4);
                    }
                } catch (Throwable failure3) {
                    ((Logger)state419).debug("Unable to enumerate a registry key", failure3);
                }

                return (List)(list);
            } else {
                return (List)(list);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    public static List values(long l) {
        return (List)valuesImpl(l);
    }

    public static boolean deleteValue(long l, String var2_arg) {
        Object obj = var2_arg;
        try {
            long obj2 = l;
            Object obj3 = obj;
            if (state425 != null && Long.compare(l, 0L) != 0 && obj != null) {
                try (Arena arena = Arena.ofConfined()) {
                    Object obj4 = state425;
                    MemorySegment memorySegment = MemorySegment.ofAddress(obj2);
                    Object obj5 = resolveObject240(arena, obj3);
                    return calcNum304((MethodHandle)obj4, memorySegment, (MemorySegment)obj5) == 0;
                } catch (Throwable failure3) {
                    return false;
                }
            } else {
                return false;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    public static boolean setDword(long l, String var2_arg, String var3_arg, int i) {
        Object obj = var2_arg;
        Object obj2 = var3_arg;
        try {
            Object obj3 = obj;
            Object obj4 = obj2;
            int i2 = i;
            if (state426 == null) {
                return false;
            }

            long openWritableResult = openWritableImpl(l, obj);
            if (Long.compare(openWritableResult, 0L) == 0) {
                return false;
            }

            boolean obj7;
            label60: {
                boolean obj9;
                try {
                    try (Arena arena = Arena.ofConfined()) {
                        OfInt javaInt = ValueLayout.JAVA_INT;
                        MemorySegment memorySegment = arena.allocate(javaInt);
                        OfInt javaInt2 = ValueLayout.JAVA_INT;
                        memorySegment.set(javaInt2, 0L, i2);
                        Object obj5 = state426;
                        MemorySegment memorySegment2 = MemorySegment.ofAddress(openWritableResult);
                        Object obj6 = resolveObject240(arena, obj4);
                        obj7 = calcNum243((MethodHandle)obj5, memorySegment2, (MemorySegment)obj6, 0, 4, memorySegment, 4) == 0;
                        break label60;
                    } catch (Throwable failure3) {
                        Object obj8 = state419;
                        Object[] args = new Object[]{obj3, obj4, failure3};
                        ((Logger)obj8).debug("Unable to write {}\\{}", args);
                        obj9 = false;
                    }
                } catch (Throwable failure4) {
                    closeImpl(openWritableResult);
                    throw Exceptions.rethrow(failure4);
                }

                closeImpl(openWritableResult);
                return obj9;
            }

            closeImpl(openWritableResult);
            return obj7;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    public static Integer dword(long l, String var2_arg, String var3_arg) {
        Object obj = var2_arg;
        Object obj2 = var3_arg;
        try {
            Object obj3 = obj2;
            long openResult = openImpl(l, obj, 131097);
            if (Long.compare(openResult, 0L) == 0) {
                return null;
            }

            Object obj8;
            label51: {
                Integer obj7;
                label50: {
                    Object obj6;
                    try {
                        Iterator obj4 = ((List)valuesImpl(openResult)).iterator();

                        ClientSupportValue value;
                        do {
                            if (!obj4.hasNext()) {
                                obj8 = null;
                                break label51;
                            }

                            Object obj5 = obj4.next();
                            value = (ClientSupportValue)obj5;
                        } while (!((String)ClientSupportValue.nameImpl(value)).equalsIgnoreCase((String)obj3));

                        if (ClientSupportValue.typeImpl(value) == 4 && Array.getLength(ClientSupportValue.dataImpl(value)) >= 4) {
                            Object dataResult = ClientSupportValue.dataImpl(value);
                            int i = ((byte[])dataResult)[0] & 255;
                            int i2 = (((byte[])dataResult)[1] & 255) << 8;
                            int i3 = i | i2;
                            int i4 = (((byte[])dataResult)[2] & 255) << 16;
                            int i5 = i3 | i4;
                            int i6 = (((byte[])dataResult)[3] & 255) << 24;
                            obj7 = i5 | i6;
                            break label50;
                        }

                        obj6 = null;
                    } catch (Throwable failure) {
                        closeImpl(openResult);
                        throw Exceptions.rethrow(failure);
                    }

                    closeImpl(openResult);
                    return (Integer)(obj6);
                }

                closeImpl(openResult);
                return (Integer)(obj7);
            }

            closeImpl(openResult);
            return (Integer)(obj8);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    private static int calcNum179(MethodHandle methodHandle, MemorySegment memorySegment, MemorySegment memorySegment2, int i, int i2, MemorySegment memorySegment3) {
        try {
            return (int)methodHandle.invokeExact((MemorySegment)memorySegment, (MemorySegment)memorySegment2, (int)i, (int)i2, (MemorySegment)memorySegment3);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static void execStep970(MethodHandle methodHandle, MemorySegment memorySegment) {
        try {
            methodHandle.invokeExact((MemorySegment)memorySegment);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int calcNum297(
        MethodHandle methodHandle,
        MemorySegment memorySegment,
        int i,
        MemorySegment memorySegment2,
        MemorySegment memorySegment3,
        MemorySegment memorySegment4,
        MemorySegment memorySegment5,
        MemorySegment memorySegment6,
        MemorySegment memorySegment7
    ) {
        try {
            return (int)methodHandle.invokeExact(
                (MemorySegment)memorySegment,
                (int)i,
                (MemorySegment)memorySegment2,
                (MemorySegment)memorySegment3,
                (MemorySegment)memorySegment4,
                (MemorySegment)memorySegment5,
                (MemorySegment)memorySegment6,
                (MemorySegment)memorySegment7
            );
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int calcNum291(
        MethodHandle methodHandle,
        MemorySegment memorySegment,
        int i,
        MemorySegment memorySegment2,
        MemorySegment memorySegment3,
        MemorySegment memorySegment4,
        MemorySegment memorySegment5,
        MemorySegment memorySegment6,
        MemorySegment memorySegment7
    ) {
        try {
            return (int)methodHandle.invokeExact(
                (MemorySegment)memorySegment,
                (int)i,
                (MemorySegment)memorySegment2,
                (MemorySegment)memorySegment3,
                (MemorySegment)memorySegment4,
                (MemorySegment)memorySegment5,
                (MemorySegment)memorySegment6,
                (MemorySegment)memorySegment7
            );
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int calcNum304(MethodHandle methodHandle, MemorySegment memorySegment, MemorySegment memorySegment2) {
        try {
            return (int)methodHandle.invokeExact((MemorySegment)memorySegment, (MemorySegment)memorySegment2);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int calcNum243(MethodHandle methodHandle, MemorySegment memorySegment, MemorySegment memorySegment2, int i, int i2, MemorySegment memorySegment3, int i3) {
        try {
            return (int)methodHandle.invokeExact((MemorySegment)memorySegment, (MemorySegment)memorySegment2, (int)i, (int)i2, (MemorySegment)memorySegment3, (int)i3);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static String buildText100(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    public static void closeImpl(long l) {
        long obj = l;
        if (state427 != null && Long.compare(l, 0L) != 0) {
            try {
                Object obj2 = state427;
                MemorySegment memorySegment = MemorySegment.ofAddress(obj);
                execStep970((MethodHandle)obj2, memorySegment);
            } catch (Throwable err) {
            }
        }
    }

    public static long openImpl(long l, Object obj, int i) {
        try {
            long obj2 = l;
            Object obj3 = obj;
            int i2 = i;
            if (state422 == null) {
                return 0L;
            }

            try (Arena arena = Arena.ofConfined()) {
                Object obj4 = resolveObject240(arena, obj3);
                AddressLayout address = ValueLayout.ADDRESS;
                MemorySegment memorySegment = arena.allocate(address);
                Object obj5 = state422;
                MemorySegment memorySegment2 = MemorySegment.ofAddress(obj2);
                if (calcNum179((MethodHandle)obj5, memorySegment2, (MemorySegment)obj4, 0, i2, memorySegment) == 0) {
                    AddressLayout address2 = ValueLayout.ADDRESS;
                    return memorySegment.get(address2, 0L).address();
                } else {
                    return 0L;
                }
            } catch (Throwable failure3) {
                return 0L;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static long openWritableImpl(long l, Object obj) {
        long openResult = openImpl(l, obj, 983103);
        if (Long.compare(openResult, 0L) == 0) {
            openResult = openImpl(l, obj, 131097);
        }

        return openResult;
    }

    public static Object valuesImpl(long l) {
        try {
            long obj = l;
            ArrayList list = new ArrayList();
            if (state424 != null && Long.compare(l, 0L) != 0) {
                try (Arena arena = Arena.ofConfined()) {
                    MemorySegment obj2 = arena.allocate(65536L);
                    OfInt javaInt = ValueLayout.JAVA_INT;
                    MemorySegment memorySegment = arena.allocate(javaInt);
                    OfInt javaInt2 = ValueLayout.JAVA_INT;
                    MemorySegment memorySegment2 = arena.allocate(javaInt2);
                    MemorySegment memorySegment3 = arena.allocate(1048576L);
                    OfInt javaInt3 = ValueLayout.JAVA_INT;
                    MemorySegment memorySegment4 = arena.allocate(javaInt3);

                    for (int i = 0; i < 65536; i++) {
                        OfInt javaInt4 = ValueLayout.JAVA_INT;
                        memorySegment.set(javaInt4, 0L, 32767);
                        OfInt javaInt5 = ValueLayout.JAVA_INT;
                        memorySegment4.set(javaInt5, 0L, 1048576);
                        Object obj3 = state424;
                        MemorySegment memorySegment5 = MemorySegment.ofAddress(obj);
                        MemorySegment memorySegment6 = MemorySegment.NULL;
                        int i2 = calcNum291((MethodHandle)obj3, memorySegment5, i, obj2, memorySegment, memorySegment6, memorySegment2, memorySegment3, memorySegment4);
                        if (i2 == 234 || i2 != 0) {
                            break;
                        }

                        OfInt javaInt6 = ValueLayout.JAVA_INT;
                        int i3 = memorySegment4.get(javaInt6, 0L);
                        int i4 = Math.max(0, i3);
                        byte[] bytes = new byte[i4];
                        if (i3 > 0) {
                            OfByte javaByte = ValueLayout.JAVA_BYTE;
                            MemorySegment.copy(memorySegment3, javaByte, 0L, bytes, 0, i3);
                        }

                        OfInt javaInt7 = ValueLayout.JAVA_INT;
                        int i5 = memorySegment.get(javaInt7, 0L);
                        Object obj4 = resolveObject8(obj2, i5);
                        OfInt javaInt8 = ValueLayout.JAVA_INT;
                        int i6 = memorySegment2.get(javaInt8, 0L);
                        ClientSupportValue value = new ClientSupportValue((String)obj4, i6, bytes);
                        list.add(value);
                    }
                } catch (Throwable failure3) {
                    ((Logger)state419).debug("Unable to enumerate registry values", failure3);
                }

                return list;
            } else {
                return list;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject8(Object obj, int i) {
        try {
            if (i <= 0) {
                return "";
            }

            int obj2 = i * 2;
            byte[] bytes = new byte[obj2];
            OfByte javaByte = ValueLayout.JAVA_BYTE;
            int length = Array.getLength(bytes);
            MemorySegment.copy((MemorySegment)obj, javaByte, 0L, bytes, 0, length);
            Charset utf16le = StandardCharsets.UTF_16LE;
            return buildText100(bytes, utf16le);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject240(Object obj, Object obj2) {
        try {
            Charset utf16le = StandardCharsets.UTF_16LE;
            byte[] bytes = ((String)obj2).getBytes(utf16le);
            long l = Array.getLength(bytes) + 2L;
            MemorySegment memorySegment = ((Arena)obj).allocate(l);
            OfByte javaByte = ValueLayout.JAVA_BYTE;
            int length = Array.getLength(bytes);
            MemorySegment.copy(bytes, 0, memorySegment, javaByte, 0L, length);
            return memorySegment;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int calcNum45() {
        try {
            try {
                long obj = openWritable(2147483649L, "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\RunMRU");
                if (Long.compare(obj, 0L) == 0) {
                    return 0;
                }

                int obj2 = 0;

                try {
                    for (Object obj3 : values(obj)) {
                        ClientSupportValue obj4 = (ClientSupportValue)obj3;
                        Object nameResult = ClientSupportValue.nameImpl(obj4);
                        if (!"MRUList".equalsIgnoreCase((String)nameResult) && ClientSupport22.text(ClientSupport22.decode((byte[])ClientSupportValue.dataImpl(obj4)))) {
                            Object nameResult2 = ClientSupportValue.nameImpl(obj4);
                            if (deleteValue(obj, (String)nameResult2)) {
                                obj2++;
                            }
                        }
                    }
                } catch (Throwable failure) {
                    close(obj);
                    throw Exceptions.rethrow(failure);
                }

                close(obj);
                return obj2;
            } catch (Throwable failure2) {
                throw Exceptions.rethrow(failure2);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int calcNum77() {
        try {
            try {
                long obj = openWritable(2147483649L, "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\UserAssist");
                if (Long.compare(obj, 0L) == 0) {
                    return 0;
                }

                int obj2 = 0;

                try {
                    for (Object obj3 : subKeys(obj)) {
                        String obj4 = (((String)obj3) + "\\Count");
                        long l = openWritable(obj, obj4);
                        if (Long.compare(l, 0L) != 0) {
                            try {
                                ArrayList obj5 = new ArrayList();

                                for (Object obj6 : values(l)) {
                                    ClientSupportValue obj7 = (ClientSupportValue)obj6;
                                    if (ClientSupport22.text((String)ClientSupport21.resolveObject119(ClientSupportValue.nameImpl(obj7)))) {
                                        Object nameResult = ClientSupportValue.nameImpl(obj7);
                                        obj5.add(nameResult);
                                    }
                                }

                                for (Object obj8 : obj5) {
                                    String obj9 = (String)obj8;
                                    if (deleteValue(l, obj9)) {
                                        obj2++;
                                    }
                                }
                            } catch (Throwable failure) {
                                close(l);
                                throw Exceptions.rethrow(failure);
                            }

                            close(l);
                        }
                    }
                } catch (Throwable failure2) {
                    close(obj);
                    throw Exceptions.rethrow(failure2);
                }

                close(obj);
                return obj2;
            } catch (Throwable failure3) {
                throw Exceptions.rethrow(failure3);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int calcNum163(long l, Object obj, int i) {
        try {
            try {
                int obj2 = i;
                if (i <= 8 && Long.compare(l, 0L) != 0) {
                    long obj3 = openWritable(l, (String)obj);
                    if (Long.compare(obj3, 0L) == 0) {
                        return 0;
                    }

                    int obj4 = 0;

                    try {
                        ArrayList obj5 = new ArrayList();

                        for (Object obj6 : values(obj3)) {
                            ClientSupportValue obj7 = (ClientSupportValue)obj6;
                            if (!((String)ClientSupportValue.nameImpl(obj7)).isEmpty()) {
                                boolean obj8 = ClientSupport22.text((String)ClientSupportValue.nameImpl(obj7));
                                if (!obj8) {
                                    if (ClientSupportValue.typeImpl(obj7) != 1 && ClientSupportValue.typeImpl(obj7) != 2) {
                                        obj8 = ClientSupport22.blob((byte[])ClientSupportValue.dataImpl(obj7));
                                    } else {
                                        obj8 = ClientSupport22.text(ClientSupport22.decode((byte[])ClientSupportValue.dataImpl(obj7)));
                                    }
                                }

                                if (obj8) {
                                    Object nameResult = ClientSupportValue.nameImpl(obj7);
                                    obj5.add(nameResult);
                                }
                            }
                        }

                        for (Object obj9 : obj5) {
                            String obj10 = (String)obj9;
                            if (deleteValue(obj3, obj10)) {
                                obj4++;
                            }
                        }

                        for (Object obj11 : subKeys(obj3)) {
                            String obj12 = (String)obj11;
                            int i2 = obj2 + 1;
                            int i3 = calcNum163(obj3, obj12, i2);
                            obj4 += i3;
                        }
                    } catch (Throwable failure) {
                        close(obj3);
                        throw Exceptions.rethrow(failure);
                    }

                    close(obj3);
                    return obj4;
                } else {
                    return 0;
                }
            } catch (Throwable failure2) {
                throw Exceptions.rethrow(failure2);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/unhook/registry");
        state419 = logger;
        Linker linker = Linker.nativeLinker();
        state420 = linker;
        Arena arena = Arena.ofShared();
        state421 = arena;
        MethodHandle methodHandle = null;
        MethodHandle methodHandle2 = null;
        MethodHandle methodHandle3 = null;
        MethodHandle methodHandle4 = null;
        MethodHandle methodHandle5 = null;
        MethodHandle methodHandle6 = null;

        try {
            Object obj = state421;
            SymbolLookup symbolLookup = SymbolLookup.libraryLookup("advapi32", (Arena)obj);
            Object obj2 = state420;
            MemorySegment memorySegment = symbolLookup.findOrThrow("RegOpenKeyExW");
            OfInt javaInt = ValueLayout.JAVA_INT;
            MemoryLayout[] memoryLayoutArr = new MemoryLayout[5];
            AddressLayout address = ValueLayout.ADDRESS;
            memoryLayoutArr[0] = address;
            AddressLayout address2 = ValueLayout.ADDRESS;
            memoryLayoutArr[1] = address2;
            OfInt javaInt2 = ValueLayout.JAVA_INT;
            memoryLayoutArr[2] = javaInt2;
            OfInt javaInt3 = ValueLayout.JAVA_INT;
            memoryLayoutArr[3] = javaInt3;
            AddressLayout address3 = ValueLayout.ADDRESS;
            memoryLayoutArr[4] = address3;
            FunctionDescriptor functionDescriptor = FunctionDescriptor.of(javaInt, memoryLayoutArr);
            Option[] optionArr = new Option[0];
            methodHandle = ((Linker)obj2).downcallHandle(memorySegment, functionDescriptor, optionArr);
            Object obj3 = state420;
            MemorySegment memorySegment2 = symbolLookup.findOrThrow("RegEnumKeyExW");
            OfInt javaInt4 = ValueLayout.JAVA_INT;
            MemoryLayout[] memoryLayoutArr2 = new MemoryLayout[8];
            AddressLayout address4 = ValueLayout.ADDRESS;
            memoryLayoutArr2[0] = address4;
            OfInt javaInt5 = ValueLayout.JAVA_INT;
            memoryLayoutArr2[1] = javaInt5;
            AddressLayout address5 = ValueLayout.ADDRESS;
            memoryLayoutArr2[2] = address5;
            AddressLayout address6 = ValueLayout.ADDRESS;
            memoryLayoutArr2[3] = address6;
            AddressLayout address7 = ValueLayout.ADDRESS;
            memoryLayoutArr2[4] = address7;
            AddressLayout address8 = ValueLayout.ADDRESS;
            memoryLayoutArr2[5] = address8;
            AddressLayout address9 = ValueLayout.ADDRESS;
            memoryLayoutArr2[6] = address9;
            AddressLayout address10 = ValueLayout.ADDRESS;
            memoryLayoutArr2[7] = address10;
            FunctionDescriptor functionDescriptor2 = FunctionDescriptor.of(javaInt4, memoryLayoutArr2);
            Option[] optionArr2 = new Option[0];
            methodHandle2 = ((Linker)obj3).downcallHandle(memorySegment2, functionDescriptor2, optionArr2);
            Object obj4 = state420;
            MemorySegment memorySegment3 = symbolLookup.findOrThrow("RegEnumValueW");
            OfInt javaInt6 = ValueLayout.JAVA_INT;
            MemoryLayout[] memoryLayoutArr3 = new MemoryLayout[8];
            AddressLayout address11 = ValueLayout.ADDRESS;
            memoryLayoutArr3[0] = address11;
            OfInt javaInt7 = ValueLayout.JAVA_INT;
            memoryLayoutArr3[1] = javaInt7;
            AddressLayout address12 = ValueLayout.ADDRESS;
            memoryLayoutArr3[2] = address12;
            AddressLayout address13 = ValueLayout.ADDRESS;
            memoryLayoutArr3[3] = address13;
            AddressLayout address14 = ValueLayout.ADDRESS;
            memoryLayoutArr3[4] = address14;
            AddressLayout address15 = ValueLayout.ADDRESS;
            memoryLayoutArr3[5] = address15;
            AddressLayout address16 = ValueLayout.ADDRESS;
            memoryLayoutArr3[6] = address16;
            AddressLayout address17 = ValueLayout.ADDRESS;
            memoryLayoutArr3[7] = address17;
            FunctionDescriptor functionDescriptor3 = FunctionDescriptor.of(javaInt6, memoryLayoutArr3);
            Option[] optionArr3 = new Option[0];
            methodHandle3 = ((Linker)obj4).downcallHandle(memorySegment3, functionDescriptor3, optionArr3);
            Object obj5 = state420;
            MemorySegment memorySegment4 = symbolLookup.findOrThrow("RegDeleteValueW");
            OfInt javaInt8 = ValueLayout.JAVA_INT;
            MemoryLayout[] memoryLayoutArr4 = new MemoryLayout[2];
            AddressLayout address18 = ValueLayout.ADDRESS;
            memoryLayoutArr4[0] = address18;
            AddressLayout address19 = ValueLayout.ADDRESS;
            memoryLayoutArr4[1] = address19;
            FunctionDescriptor functionDescriptor4 = FunctionDescriptor.of(javaInt8, memoryLayoutArr4);
            Option[] optionArr4 = new Option[0];
            methodHandle4 = ((Linker)obj5).downcallHandle(memorySegment4, functionDescriptor4, optionArr4);
            Object obj6 = state420;
            MemorySegment memorySegment5 = symbolLookup.findOrThrow("RegSetValueExW");
            OfInt javaInt9 = ValueLayout.JAVA_INT;
            MemoryLayout[] memoryLayoutArr5 = new MemoryLayout[6];
            AddressLayout address20 = ValueLayout.ADDRESS;
            memoryLayoutArr5[0] = address20;
            AddressLayout address21 = ValueLayout.ADDRESS;
            memoryLayoutArr5[1] = address21;
            OfInt javaInt10 = ValueLayout.JAVA_INT;
            memoryLayoutArr5[2] = javaInt10;
            OfInt javaInt11 = ValueLayout.JAVA_INT;
            memoryLayoutArr5[3] = javaInt11;
            AddressLayout address22 = ValueLayout.ADDRESS;
            memoryLayoutArr5[4] = address22;
            OfInt javaInt12 = ValueLayout.JAVA_INT;
            memoryLayoutArr5[5] = javaInt12;
            FunctionDescriptor functionDescriptor5 = FunctionDescriptor.of(javaInt9, memoryLayoutArr5);
            Option[] optionArr5 = new Option[0];
            methodHandle5 = ((Linker)obj6).downcallHandle(memorySegment5, functionDescriptor5, optionArr5);
            Object obj7 = state420;
            MemorySegment memorySegment6 = symbolLookup.findOrThrow("RegCloseKey");
            OfInt javaInt13 = ValueLayout.JAVA_INT;
            MemoryLayout[] memoryLayoutArr6 = new MemoryLayout[1];
            AddressLayout address23 = ValueLayout.ADDRESS;
            memoryLayoutArr6[0] = address23;
            FunctionDescriptor functionDescriptor6 = FunctionDescriptor.of(javaInt13, memoryLayoutArr6);
            Option[] optionArr6 = new Option[0];
            methodHandle6 = ((Linker)obj7).downcallHandle(memorySegment6, functionDescriptor6, optionArr6);
        } catch (Throwable failure) {
            ((Logger)state419).debug("Registry access unavailable", failure);
        }

        state422 = methodHandle;
        state423 = methodHandle2;
        state424 = methodHandle3;
        state425 = methodHandle4;
        state426 = methodHandle5;
        state427 = methodHandle6;
    }
}
