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
import java.lang.foreign.ValueLayout.OfLong;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Array;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientSupport18 {
    private static final Object state400;
    private static final long stamp285 = 32L;
    private static final long stamp286 = 8L;
    private static final long stamp287 = 56L;
    private static final long stamp288 = 96L;
    private static final long stamp289 = 112L;
    private static final long stamp290 = 128L;
    private static final long stamp291 = 2L;
    private static final long stamp292 = 8L;
    private static final int count903 = 16384;
    private static final int count904 = 65536;
    private static final int count905 = 4096;
    private static final int count906 = 8192;
    private static final int count907 = 4;
    private static final Object state401;
    private Object state402;
    private Object state403;
    private Object state404;
    private Object state405;
    private Object state406;
    private Object state407;
    private Object state408;
    private Object state409;
    private boolean enabled281;
    private boolean enabled282;
    private final List entries99;
    private boolean enabled283;
    private long stamp293;
    private byte[] rawByteArray5;
    private long stamp294;
    private byte[] rawByteArray6;
    private long stamp295;
    private byte[] rawByteArray7;

    public ClientSupport18() {
        this.entries99 = new ArrayList();
    }

    public synchronized void mask(UnaryOperator unaryOperator, String str, String str2) {
        maskImpl(this, unaryOperator, str, str2);
    }

    public synchronized void unmask() {
        unmaskImpl(this);
    }

    private static String buildText56(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    private static MemorySegment resolveMemorySegment5(MethodHandle methodHandle, MemorySegment memorySegment, long l, int i, int i2) {
        try {
            return (MemorySegment)methodHandle.invoke((MemorySegment)memorySegment, (long)l, (int)i, (int)i2);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static MemorySegment resolveMemorySegment6(MethodHandle methodHandle) {
        try {
            return (MemorySegment)methodHandle.invoke();
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static MemorySegment resolveMemorySegment2(MethodHandle methodHandle) {
        try {
            return (MemorySegment)methodHandle.invoke();
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static MemorySegment resolveMemorySegment3(MethodHandle methodHandle) {
        try {
            return (MemorySegment)methodHandle.invoke();
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int calcNum307(MethodHandle methodHandle, MemorySegment memorySegment, int i, MemorySegment memorySegment2, int i2, MemorySegment memorySegment3) {
        try {
            return (int)methodHandle.invoke((MemorySegment)memorySegment, (int)i, (MemorySegment)memorySegment2, (int)i2, (MemorySegment)memorySegment3);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int calcNum195(MethodHandle methodHandle, MemorySegment memorySegment, MemorySegment memorySegment2, MemorySegment memorySegment3, long l, MemorySegment memorySegment4) {
        try {
            return (int)methodHandle.invoke((MemorySegment)memorySegment, (MemorySegment)memorySegment2, (MemorySegment)memorySegment3, (long)l, (MemorySegment)memorySegment4);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int calcNum306(MethodHandle methodHandle, MemorySegment memorySegment, MemorySegment memorySegment2, MemorySegment memorySegment3, long l, MemorySegment memorySegment4) {
        try {
            return (int)methodHandle.invoke((MemorySegment)memorySegment, (MemorySegment)memorySegment2, (MemorySegment)memorySegment3, (long)l, (MemorySegment)memorySegment4);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void maskImpl(Object instance, Object obj, Object obj2, Object obj3) {
        Object obj4 = instance;
        Object obj5 = obj;
        Object obj6 = obj2;
        Object obj7 = obj3;
        if (!((ClientSupport18)instance).enabled283 && evalCheck120() && obj != null) {
            try {
                if (!((ClientSupport18)obj4).enabled281) {
                    ((ClientSupport18)obj4).enabled281 = true;
                    execStep403(obj4);
                }

                if (((ClientSupport18)obj4).enabled282) {
                    long obj8 = calcNum151(obj4) + 32L;
                    long l = calcNum58(obj4, obj8);
                    long l2 = l + 112L;
                    Object obj9 = resolveObject362(obj4, l2, 16);
                    int i = calcNum131(obj9, 2);
                    long l3 = calcNum105(obj9, 8);
                    if (i >= 4 && Long.compare(l3, 0L) != 0) {
                        Object obj10 = resolveObject362(obj4, l3, i);
                        Charset charset = StandardCharsets.UTF_16LE;
                        Object obj11 = buildText56((byte[])obj10, charset).split("\u0000", 2)[0];
                        Object obj12 = ((UnaryOperator)obj5).apply(obj11);
                        String str = (String)obj12;
                        if (str != null && !str.isBlank()) {
                            execStep534(obj4);
                            execStep293(obj4, l);
                            execStep231(obj4, l2, str);
                            if (obj6 != null && !((String)obj6).isBlank()) {
                                long obj13 = l + 96L;
                                execStep231(obj4, obj13, obj6);
                            }

                            if (obj7 != null && !((String)obj7).isBlank()) {
                                long obj14 = l + 56L;
                                execStep231(obj4, obj14, obj7);
                            }

                            execStep186(obj4, str);
                            boolean flag = ((ClientSupport18)obj4).entries99.isEmpty();
                            boolean flag2 = !flag;
                            ((ClientSupport18)obj4).enabled283 = flag2;
                            ((Logger)state400).debug("Process identity masked");
                        }
                    }
                }
            } catch (Throwable err) {
                ((Logger)state400).debug("Command-line mask unavailable", err);
                boolean flag3 = ((ClientSupport18)instance).entries99.isEmpty();
                boolean flag4 = !flag3;
                ((ClientSupport18)instance).enabled283 = flag4;
            }
        }
    }

    public static void unmaskImpl(Object instance) {
        try {
            Object obj = instance;
            if (((ClientSupport18)instance).enabled283) {
                label73: {
                    try {
                        try {
                            for (Object obj2 : ((ClientSupport18)obj).entries99) {
                                ClientSupportPatch obj3 = (ClientSupportPatch)obj2;
                                if (ClientSupportPatch.textImpl(obj3) != null && Long.compare(ClientSupportPatch.bufferImpl(obj3), 0L) != 0) {
                                    long obj4 = ClientSupportPatch.bufferImpl(obj3);
                                    Object obj5 = ClientSupportPatch.textImpl(obj3);
                                    execStep216(obj, obj4, obj5);
                                }
                            }

                            for (Object obj6 : ((ClientSupport18)obj).entries99) {
                                ClientSupportPatch obj7 = (ClientSupportPatch)obj6;
                                long l = ClientSupportPatch.structImpl(obj7);
                                Object obj8 = ClientSupportPatch.headerImpl(obj7);
                                execStep216(obj, l, obj8);
                            }

                            if (((ClientSupport18)obj).rawByteArray5 != null && Long.compare(((ClientSupport18)obj).stamp293, 0L) != 0) {
                                long obj9 = ((ClientSupport18)obj).stamp293;
                                byte[] bytes = ((ClientSupport18)obj).rawByteArray5;
                                execStep216(obj, obj9, bytes);
                            }

                            if (((ClientSupport18)obj).rawByteArray6 != null && Long.compare(((ClientSupport18)obj).stamp294, 0L) != 0) {
                                long obj10 = ((ClientSupport18)obj).stamp294;
                                byte[] bytes2 = ((ClientSupport18)obj).rawByteArray6;
                                execStep216(obj, obj10, bytes2);
                            }

                            if (((ClientSupport18)obj).rawByteArray7 != null && Long.compare(((ClientSupport18)obj).stamp295, 0L) != 0) {
                                long obj11 = ((ClientSupport18)obj).stamp295;
                                byte[] bytes3 = ((ClientSupport18)obj).rawByteArray7;
                                execStep216(obj, obj11, bytes3);
                            }
                            break label73;
                        } catch (Throwable err) {
                            ((Logger)state400).debug("Command-line unmask failed", err);
                        }
                    } catch (Throwable err2) {
                        ((ClientSupport18)obj).entries99.clear();
                        ((ClientSupport18)obj).enabled283 = false;
                        execStep169(obj);
                        throw Exceptions.rethrow(err2);
                    }

                    ((ClientSupport18)obj).entries99.clear();
                    ((ClientSupport18)obj).enabled283 = false;
                    execStep169(obj);
                    return;
                }

                ((ClientSupport18)obj).entries99.clear();
                ((ClientSupport18)obj).enabled283 = false;
                execStep169(obj);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep169(Object obj) {
        ((ClientSupport18)obj).stamp293 = 0L;
        ((ClientSupport18)obj).rawByteArray5 = (byte[])null;
        ((ClientSupport18)obj).stamp294 = 0L;
        ((ClientSupport18)obj).rawByteArray6 = (byte[])null;
        ((ClientSupport18)obj).stamp295 = 0L;
        ((ClientSupport18)obj).rawByteArray7 = (byte[])null;
    }

    public static void execStep186(Object obj, Object obj2) {
        try {
            Object obj3 = obj;
            Object obj4 = obj2;
            if (((ClientSupport18)obj).rawByteArray5 != null && Long.compare(((ClientSupport18)obj).stamp293, 0L) != 0) {
                try {
                    long obj5 = ((ClientSupport18)obj3).stamp293;
                    int i = Array.getLength(((ClientSupport18)obj3).rawByteArray5);
                    execStep541(obj3, obj5, i, obj4);
                } catch (Throwable err2) {
                    ((Logger)state400).debug("Wide command line left as is", err2);
                }
            }

            if (((ClientSupport18)obj).rawByteArray6 != null && Long.compare(((ClientSupport18)obj).stamp294, 0L) != 0) {
                try {
                    Object obj6 = state401;
                    byte[] bytes = ((String)obj4).getBytes((Charset)obj6);
                    int i2 = Array.getLength(((ClientSupport18)obj3).rawByteArray6);
                    byte[] bytes2 = new byte[i2];
                    int i3 = Array.getLength(bytes);
                    int i4 = Array.getLength(bytes2) - 1;
                    int i5 = Math.max(0, i4);
                    int i6 = Math.min(i3, i5);
                    System.arraycopy(bytes, 0, bytes2, 0, i6);
                    long l = ((ClientSupport18)obj3).stamp294;
                    execStep216(obj3, l, bytes2);
                } catch (Throwable err) {
                    ((Logger)state400).debug("ANSI command line left as is", err);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep216(Object obj, long l, Object obj2) {
        try {
            try {
                Object obj3 = ((ClientSupport18)obj).state402;
                long l2 = Array.getLength(obj2);
                MemorySegment memorySegment = ((Arena)obj3).allocate(l2);
                OfByte ofByte = ValueLayout.JAVA_BYTE;
                int i = Array.getLength(obj2);
                MemorySegment.copy(obj2, 0, memorySegment, ofByte, 0L, i);
                Object obj4 = ((ClientSupport18)obj).state406;
                Object obj5 = ((ClientSupport18)obj).state403;
                MemorySegment memorySegment2 = MemorySegment.ofAddress(l);
                long l3 = Array.getLength(obj2);
                MemorySegment memorySegment3 = MemorySegment.NULL;
                if (calcNum306((MethodHandle)obj4, (MemorySegment)obj5, memorySegment2, memorySegment, l3, memorySegment3) == 0) {
                    String obj6 = Long.toHexString(l);
                    String str = ("WriteProcessMemory failed @0x" + obj6);
                    throw Exceptions.rethrow(new IllegalStateException(str));
                }
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep231(Object obj, long l, Object obj2) {
        try {
            Object obj3 = resolveObject362(obj, l, 16);
            int i = calcNum131(obj3, 0);
            int i2 = calcNum131(obj3, 2);
            long l2 = calcNum105(obj3, 8);
            Charset charset = StandardCharsets.UTF_16LE;
            byte[] bytes = ((String)obj2).getBytes(charset);
            int i3 = Array.getLength(bytes) + 2;
            Object obj4 = null;
            if (Long.compare(l2, 0L) != 0) {
                int obj5 = i + 2;
                int i4 = Math.min(i3, i2);
                int i5 = Math.max(obj5, i4);
                int i6 = Math.max(0, i5);
                int i7 = Math.min(i2, i6);
                if (i7 > 0) {
                    obj4 = resolveObject362(obj, l2, i7);
                }
            }

            int obj6 = Long.compare(l2, 0L);
            long l3;
            if (obj6 != 0 && i3 <= i2) {
                l3 = l2;
            } else {
                l3 = calcNum88(obj, i3);
                if (Long.compare(l3, 0L) != 0) {
                    i2 = i3;
                } else {
                    if (Long.compare(l2, 0L) == 0) {
                        return;
                    }

                    l3 = l2;
                }
            }

            int obj7 = Math.min(i3, i2);
            byte[] bytes2 = new byte[obj7];
            int i8 = Array.getLength(bytes);
            int i9 = obj7 - 2;
            int i10 = Math.max(0, i9);
            int i11 = Math.min(i8, i10);
            System.arraycopy(bytes, 0, bytes2, 0, i11);
            execStep216(obj, l3, bytes2);
            int i12 = Array.getLength(bytes);
            int i13 = obj7 - 2;
            int i14 = Math.max(0, i13);
            int i15 = Math.min(i12, i14);
            ByteBuffer byteBuffer = ByteBuffer.allocate(16);
            ByteOrder byteOrder = ByteOrder.LITTLE_ENDIAN;
            ByteBuffer byteBuffer2 = byteBuffer.order(byteOrder);
            short s = (short)i15;
            ByteBuffer byteBuffer3 = byteBuffer2.putShort(s);
            short s2 = (short)obj7;
            byte[] bytes3 = byteBuffer3.putShort(s2).putInt(0).putLong(l3).array();
            execStep216(obj, l, bytes3);
            List list = ((ClientSupport18)obj).entries99;
            ClientSupportPatch patch = new ClientSupportPatch(l, (byte[])obj3, l2, (byte[])obj4);
            list.add(patch);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean evalCheck120() {
        String obj = System.getProperty("os.name", "");
        Locale locale = Locale.ROOT;
        String str = obj.toLowerCase(locale);
        String str2 = System.getProperty("os.arch", "");
        Locale locale2 = Locale.ROOT;
        String str3 = str2.toLowerCase(locale2);
        if (!str.contains("win")) {
            return false;
        } else {
            return str3.contains("amd64") ? true : str3.contains("x86_64");
        }
    }

    public static void execStep293(Object obj, long l) {
        Object obj2 = obj;
        long l2 = l;

        try {
            long obj3 = l2 + 128L;
            long l3 = calcNum58(obj2, obj3);
            if (Long.compare(l3, 0L) != 0) {
                int obj4 = calcNum57(obj2, l3);
                if (obj4 >= 4 && obj4 <= 65536) {
                    Object obj5 = resolveObject362(obj2, l3, obj4);
                    byte[] bytes = ClientSupport22.scrubEnvironment((byte[])obj5);
                    if (bytes == null) {
                        return;
                    }

                    ((ClientSupport18)obj2).stamp295 = l3;
                    ((ClientSupport18)obj2).rawByteArray7 = (byte[])obj5;
                    execStep216(obj2, l3, bytes);
                    return;
                }
            }
        } catch (Throwable err) {
            ((Logger)state400).debug("Environment block left as is", err);
        }
    }

    public static long calcNum58(Object obj, long l) {
        return calcNum105(resolveObject362(obj, l, 8), 0);
    }

    public static void execStep403(Object obj) {
        Object obj2 = obj;

        try {
            Linker obj3 = Linker.nativeLinker();
            Arena arena = Arena.ofShared();
            ((ClientSupport18)obj2).state402 = arena;
            Object obj4 = ((ClientSupport18)obj2).state402;
            SymbolLookup symbolLookup = SymbolLookup.libraryLookup("ntdll", (Arena)obj4);
            Object obj5 = ((ClientSupport18)obj2).state402;
            SymbolLookup symbolLookup2 = SymbolLookup.libraryLookup("kernel32", (Arena)obj5);
            OfInt ofInt = ValueLayout.JAVA_INT;
            MemorySegment memorySegment = symbolLookup.findOrThrow("NtQueryInformationProcess");
            MemoryLayout[] memoryLayoutArr = new MemoryLayout[5];
            AddressLayout addressLayout = ValueLayout.ADDRESS;
            memoryLayoutArr[0] = addressLayout;
            memoryLayoutArr[1] = ofInt;
            AddressLayout addressLayout2 = ValueLayout.ADDRESS;
            memoryLayoutArr[2] = addressLayout2;
            memoryLayoutArr[3] = ofInt;
            AddressLayout addressLayout3 = ValueLayout.ADDRESS;
            memoryLayoutArr[4] = addressLayout3;
            FunctionDescriptor functionDescriptor = FunctionDescriptor.of(ofInt, memoryLayoutArr);
            Option[] optionArr = new Option[0];
            MethodHandle methodHandle = obj3.downcallHandle(memorySegment, functionDescriptor, optionArr);
            ((ClientSupport18)obj2).state404 = methodHandle;
            MemorySegment memorySegment2 = symbolLookup2.findOrThrow("ReadProcessMemory");
            MemoryLayout[] memoryLayoutArr2 = new MemoryLayout[5];
            AddressLayout addressLayout4 = ValueLayout.ADDRESS;
            memoryLayoutArr2[0] = addressLayout4;
            AddressLayout addressLayout5 = ValueLayout.ADDRESS;
            memoryLayoutArr2[1] = addressLayout5;
            AddressLayout addressLayout6 = ValueLayout.ADDRESS;
            memoryLayoutArr2[2] = addressLayout6;
            OfLong ofLong = ValueLayout.JAVA_LONG;
            memoryLayoutArr2[3] = ofLong;
            AddressLayout addressLayout7 = ValueLayout.ADDRESS;
            memoryLayoutArr2[4] = addressLayout7;
            FunctionDescriptor functionDescriptor2 = FunctionDescriptor.of(ofInt, memoryLayoutArr2);
            Option[] optionArr2 = new Option[0];
            MethodHandle methodHandle2 = obj3.downcallHandle(memorySegment2, functionDescriptor2, optionArr2);
            ((ClientSupport18)obj2).state405 = methodHandle2;
            MemorySegment memorySegment3 = symbolLookup2.findOrThrow("WriteProcessMemory");
            MemoryLayout[] memoryLayoutArr3 = new MemoryLayout[5];
            AddressLayout addressLayout8 = ValueLayout.ADDRESS;
            memoryLayoutArr3[0] = addressLayout8;
            AddressLayout addressLayout9 = ValueLayout.ADDRESS;
            memoryLayoutArr3[1] = addressLayout9;
            AddressLayout addressLayout10 = ValueLayout.ADDRESS;
            memoryLayoutArr3[2] = addressLayout10;
            OfLong ofLong2 = ValueLayout.JAVA_LONG;
            memoryLayoutArr3[3] = ofLong2;
            AddressLayout addressLayout11 = ValueLayout.ADDRESS;
            memoryLayoutArr3[4] = addressLayout11;
            FunctionDescriptor functionDescriptor3 = FunctionDescriptor.of(ofInt, memoryLayoutArr3);
            Option[] optionArr3 = new Option[0];
            MethodHandle methodHandle3 = obj3.downcallHandle(memorySegment3, functionDescriptor3, optionArr3);
            ((ClientSupport18)obj2).state406 = methodHandle3;
            MemorySegment memorySegment4 = symbolLookup2.findOrThrow("GetCommandLineW");
            AddressLayout addressLayout12 = ValueLayout.ADDRESS;
            MemoryLayout[] memoryLayoutArr4 = new MemoryLayout[0];
            FunctionDescriptor functionDescriptor4 = FunctionDescriptor.of(addressLayout12, memoryLayoutArr4);
            Option[] optionArr4 = new Option[0];
            MethodHandle methodHandle4 = obj3.downcallHandle(memorySegment4, functionDescriptor4, optionArr4);
            ((ClientSupport18)obj2).state407 = methodHandle4;
            MemorySegment memorySegment5 = symbolLookup2.findOrThrow("GetCommandLineA");
            AddressLayout addressLayout13 = ValueLayout.ADDRESS;
            MemoryLayout[] memoryLayoutArr5 = new MemoryLayout[0];
            FunctionDescriptor functionDescriptor5 = FunctionDescriptor.of(addressLayout13, memoryLayoutArr5);
            Option[] optionArr5 = new Option[0];
            MethodHandle methodHandle5 = obj3.downcallHandle(memorySegment5, functionDescriptor5, optionArr5);
            ((ClientSupport18)obj2).state408 = methodHandle5;
            MemorySegment memorySegment6 = symbolLookup2.findOrThrow("VirtualAlloc");
            AddressLayout addressLayout14 = ValueLayout.ADDRESS;
            MemoryLayout[] memoryLayoutArr6 = new MemoryLayout[4];
            AddressLayout addressLayout15 = ValueLayout.ADDRESS;
            memoryLayoutArr6[0] = addressLayout15;
            OfLong ofLong3 = ValueLayout.JAVA_LONG;
            memoryLayoutArr6[1] = ofLong3;
            memoryLayoutArr6[2] = ofInt;
            memoryLayoutArr6[3] = ofInt;
            FunctionDescriptor functionDescriptor6 = FunctionDescriptor.of(addressLayout14, memoryLayoutArr6);
            Option[] optionArr6 = new Option[0];
            MethodHandle methodHandle6 = obj3.downcallHandle(memorySegment6, functionDescriptor6, optionArr6);
            ((ClientSupport18)obj2).state409 = methodHandle6;
            MemorySegment memorySegment7 = symbolLookup2.findOrThrow("GetCurrentProcess");
            AddressLayout addressLayout16 = ValueLayout.ADDRESS;
            MemoryLayout[] memoryLayoutArr7 = new MemoryLayout[0];
            FunctionDescriptor functionDescriptor7 = FunctionDescriptor.of(addressLayout16, memoryLayoutArr7);
            Option[] optionArr7 = new Option[0];
            MemorySegment memorySegment8 = resolveMemorySegment3(obj3.downcallHandle(memorySegment7, functionDescriptor7, optionArr7));
            ((ClientSupport18)obj2).state403 = memorySegment8;
            ((ClientSupport18)obj2).enabled282 = true;
        } catch (Throwable err) {
            ((Logger)state400).debug("Native command-line access unavailable", err);
            ((ClientSupport18)obj).enabled282 = false;
        }
    }

    public static Object resolveObject362(Object obj, long l, int i) {
        try {
            try {
                Object obj2 = ((ClientSupport18)obj).state402;
                long l2 = i;
                MemorySegment memorySegment = ((Arena)obj2).allocate(l2);
                Object obj3 = ((ClientSupport18)obj).state405;
                Object obj4 = ((ClientSupport18)obj).state403;
                MemorySegment memorySegment2 = MemorySegment.ofAddress(l);
                long l3 = i;
                MemorySegment memorySegment3 = MemorySegment.NULL;
                if (calcNum195((MethodHandle)obj3, (MemorySegment)obj4, memorySegment2, memorySegment, l3, memorySegment3) == 0) {
                    String obj5 = Long.toHexString(l);
                    String str = ("ReadProcessMemory failed @0x" + obj5);
                    throw Exceptions.rethrow(new IllegalStateException(str));
                } else {
                    OfByte obj6 = ValueLayout.JAVA_BYTE;
                    return memorySegment.toArray(obj6);
                }
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep534(Object obj) {
        Object obj2 = obj;

        try {
            long obj3 = resolveMemorySegment6((MethodHandle)((ClientSupport18)obj2).state407).address();
            if (Long.compare(obj3, 0L) != 0) {
                int obj4 = calcNum118(obj2, obj3, true);
                if (obj4 >= 2) {
                    ((ClientSupport18)obj2).stamp293 = obj3;
                    Object obj5 = resolveObject362(obj2, obj3, obj4);
                    ((ClientSupport18)obj2).rawByteArray5 = (byte[])obj5;
                }
            }
        } catch (Throwable err2) {
            ((Logger)state400).debug("Wide command line left as is", err2);
        }

        try {
            long obj6 = resolveMemorySegment2((MethodHandle)((ClientSupport18)obj2).state408).address();
            if (Long.compare(obj6, 0L) != 0) {
                int obj7 = calcNum118(obj2, obj6, false);
                if (obj7 >= 1) {
                    ((ClientSupport18)obj2).stamp294 = obj6;
                    Object obj8 = resolveObject362(obj2, obj6, obj7);
                    ((ClientSupport18)obj2).rawByteArray6 = (byte[])obj8;
                }
            }
        } catch (Throwable err) {
            ((Logger)state400).debug("ANSI command line left as is", err);
        }
    }

    public static long calcNum105(Object obj, int i) {
        Object obj2 = obj;
        int i2 = i;
        long l = 0L;

        for (int i3 = 7; i3 >= 0; i3--) {
            long obj3 = l << 8;
            int i4 = i2 + i3;
            long l2 = ((byte[])obj2)[i4] & 255L;
            l = obj3 | l2;
        }

        return l;
    }

    public static int calcNum131(Object obj, int i) {
        int obj2 = ((byte[])obj)[i] & 255;
        int i2 = i + 1;
        int i3 = (((byte[])obj)[i2] & 255) << 8;
        return obj2 | i3;
    }

    public static Object resolveObject638() {
        try {
            return Charset.forName("windows-1252");
        } catch (RuntimeException runtimeException) {
            return StandardCharsets.US_ASCII;
        }
    }

    public static long calcNum151(Object obj) {
        try {
            try {
                MemorySegment obj2 = ((Arena)((ClientSupport18)obj).state402).allocate(48L);
                Object obj3 = ((ClientSupport18)obj).state404;
                Object obj4 = ((ClientSupport18)obj).state403;
                MemorySegment memorySegment = MemorySegment.NULL;
                int i = calcNum307((MethodHandle)obj3, (MemorySegment)obj4, 0, obj2, 48, memorySegment);
                if (i != 0) {
                    String obj5 = Integer.toHexString(i);
                    String str = ("NtQueryInformationProcess status 0x" + obj5);
                    throw Exceptions.rethrow(new IllegalStateException(str));
                } else {
                    OfLong obj6 = ValueLayout.JAVA_LONG;
                    return obj2.get(obj6, 8L);
                }
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int calcNum57(Object obj, long l) {
        try {
            Object obj2 = obj;
            long l2 = l;

            for (int i = 0; i + 512 <= 65536; i += 512) {
                long obj3 = i;
                long l3 = l2 + obj3;
                Object obj4 = resolveObject362(obj2, l3, 512);
                int i2 = 0;

                while (true) {
                    int obj5 = i2 + 3;
                    int i3 = Array.getLength(obj4);
                    if (obj5 >= i3) {
                        break;
                    }

                    if (((byte[])obj4)[i2] == 0) {
                        int obj6 = i2 + 1;
                        if (((byte[])obj4)[obj6] == 0) {
                            int obj7 = i2 + 2;
                            if (((byte[])obj4)[obj7] == 0) {
                                int obj8 = i2 + 3;
                                if (((byte[])obj4)[obj8] == 0) {
                                    return i + i2 + 2;
                                }
                            }
                        }
                    }

                    i2 += 2;
                }
            }

            return 65536;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static long calcNum88(Object obj, int i) {
        Object obj2 = obj;
        int i2 = i;

        try {
            Object obj3 = ((ClientSupport18)obj2).state409;
            MemorySegment memorySegment = MemorySegment.NULL;
            long l = i2;
            return resolveMemorySegment5((MethodHandle)obj3, memorySegment, l, 12288, 4).address();
        } catch (Throwable err) {
            return 0L;
        }
    }

    public static void execStep541(Object obj, long l, int i, Object obj2) {
        try {
            Charset obj3 = StandardCharsets.UTF_16LE;
            byte[] bytes = ((String)obj2).getBytes(obj3);
            byte[] bytes2 = new byte[i];
            int i2 = Array.getLength(bytes);
            int i3 = i - 2;
            int i4 = Math.min(i2, i3);
            System.arraycopy(bytes, 0, bytes2, 0, i4);
            execStep216(obj, l, bytes2);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int calcNum118(Object obj, long l, boolean flag) {
        try {
            Object obj2 = obj;
            long l2 = l;
            boolean flag2 = flag;
            byte b;
            if (flag2) {
                b = 2;
            } else {
                b = 1;
            }

            for (int i = 0; i + b <= 16384; i += 256) {
                long obj3 = i;
                long l3 = l2 + obj3;
                Object obj4 = resolveObject362(obj2, l3, 256);
                int i2 = 0;

                while (true) {
                    int obj5 = i2 + b;
                    int i3 = Array.getLength(obj4);
                    if (obj5 > i3) {
                        break;
                    }

                    boolean obj7;
                    label48:
                    if (flag2) {
                        if (((byte[])obj4)[i2] == 0) {
                            int obj6 = i2 + 1;
                            if (((byte[])obj4)[obj6] == 0) {
                                obj7 = true;
                                break label48;
                            }
                        }

                        obj7 = false;
                    } else {
                        obj7 = ((byte[])obj4)[i2] == 0;
                    }

                    if (obj7) {
                        return i + i2 + b;
                    }

                    i2 += b;
                }
            }

            return 16384;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    static {
        Logger obj = LoggerFactory.getLogger("veylance/mask");
        state400 = obj;
        Object obj2 = resolveObject638();
        state401 = obj2;
    }
}
