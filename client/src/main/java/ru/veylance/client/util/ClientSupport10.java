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
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientSupport10 {
    private static final Object state393;
    private Object state394;
    private Object state395;
    private Object state396;
    private Object state397;
    private Object state398;
    private Object state399;
    private long stamp284;
    private byte[] rawByteArray4;

    public synchronized void mask(Path path) {
        maskImpl(this, path);
    }

    public synchronized void unmask() {
        unmaskImpl(this);
    }

    private static MemorySegment resolveMemorySegment(MethodHandle methodHandle) {
        try {
            return (MemorySegment)methodHandle.invoke();
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int calcNum249(MethodHandle methodHandle, MemorySegment memorySegment, int i, MemorySegment memorySegment2, int i2, MemorySegment memorySegment3) {
        try {
            return (int)methodHandle.invoke((MemorySegment)memorySegment, (int)i, (MemorySegment)memorySegment2, (int)i2, (MemorySegment)memorySegment3);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static MemorySegment resolveMemorySegment8(MethodHandle methodHandle, MemorySegment memorySegment) {
        try {
            return (MemorySegment)methodHandle.invoke((MemorySegment)memorySegment);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int calcNum283(MethodHandle methodHandle, MemorySegment memorySegment, MemorySegment memorySegment2, MemorySegment memorySegment3, long l, MemorySegment memorySegment4) {
        try {
            return (int)methodHandle.invoke((MemorySegment)memorySegment, (MemorySegment)memorySegment2, (MemorySegment)memorySegment3, (long)l, (MemorySegment)memorySegment4);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int calcNum290(MethodHandle methodHandle, MemorySegment memorySegment, MemorySegment memorySegment2, MemorySegment memorySegment3, long l, MemorySegment memorySegment4) {
        try {
            return (int)methodHandle.invoke((MemorySegment)memorySegment, (MemorySegment)memorySegment2, (MemorySegment)memorySegment3, (long)l, (MemorySegment)memorySegment4);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void maskImpl(Object instance, Object obj) {
        try {
            Object obj2 = instance;
            Object obj3 = obj;
            if (((ClientSupport10)instance).rawByteArray4 == null && obj != null && evalCheck3()) {
                LinkOption[] obj4 = new LinkOption[0];
                if (Files.isRegularFile((Path)obj, obj4)) {
                    try {
                        String obj5 = ((Path)obj3).toAbsolutePath().normalize().toString();
                        Charset utf16le = StandardCharsets.UTF_16LE;
                        byte[] bytes = obj5.getBytes(utf16le);
                        if (Array.getLength(bytes) != 0 && Array.getLength(bytes) <= 65532) {
                            Arena obj6 = Arena.ofShared();
                            ((ClientSupport10)obj2).state394 = obj6;
                            Linker linker = Linker.nativeLinker();
                            Object obj7 = ((ClientSupport10)obj2).state394;
                            SymbolLookup symbolLookup = SymbolLookup.libraryLookup("kernel32", (Arena)obj7);
                            Object obj8 = ((ClientSupport10)obj2).state394;
                            SymbolLookup symbolLookup2 = SymbolLookup.libraryLookup("ntdll", (Arena)obj8);
                            MemorySegment memorySegment = symbolLookup.findOrThrow("GetCurrentProcess");
                            AddressLayout address = ValueLayout.ADDRESS;
                            MemoryLayout[] memoryLayoutArr = new MemoryLayout[0];
                            FunctionDescriptor functionDescriptor = FunctionDescriptor.of(address, memoryLayoutArr);
                            Option[] optionArr = new Option[0];
                            MemorySegment memorySegment2 = resolveMemorySegment(linker.downcallHandle(memorySegment, functionDescriptor, optionArr));
                            ((ClientSupport10)obj2).state395 = memorySegment2;
                            MemorySegment memorySegment3 = symbolLookup.findOrThrow("GetModuleHandleW");
                            AddressLayout address2 = ValueLayout.ADDRESS;
                            MemoryLayout[] memoryLayoutArr2 = new MemoryLayout[1];
                            AddressLayout address3 = ValueLayout.ADDRESS;
                            memoryLayoutArr2[0] = address3;
                            FunctionDescriptor functionDescriptor2 = FunctionDescriptor.of(address2, memoryLayoutArr2);
                            Option[] optionArr2 = new Option[0];
                            MethodHandle methodHandle = linker.downcallHandle(memorySegment3, functionDescriptor2, optionArr2);
                            ((ClientSupport10)obj2).state399 = methodHandle;
                            MemorySegment memorySegment4 = symbolLookup2.findOrThrow("NtQueryInformationProcess");
                            OfInt javaInt = ValueLayout.JAVA_INT;
                            MemoryLayout[] memoryLayoutArr3 = new MemoryLayout[5];
                            AddressLayout address4 = ValueLayout.ADDRESS;
                            memoryLayoutArr3[0] = address4;
                            OfInt javaInt2 = ValueLayout.JAVA_INT;
                            memoryLayoutArr3[1] = javaInt2;
                            AddressLayout address5 = ValueLayout.ADDRESS;
                            memoryLayoutArr3[2] = address5;
                            OfInt javaInt3 = ValueLayout.JAVA_INT;
                            memoryLayoutArr3[3] = javaInt3;
                            AddressLayout address6 = ValueLayout.ADDRESS;
                            memoryLayoutArr3[4] = address6;
                            FunctionDescriptor functionDescriptor3 = FunctionDescriptor.of(javaInt, memoryLayoutArr3);
                            Option[] optionArr3 = new Option[0];
                            MethodHandle methodHandle2 = linker.downcallHandle(memorySegment4, functionDescriptor3, optionArr3);
                            ((ClientSupport10)obj2).state398 = methodHandle2;
                            MemorySegment memorySegment5 = symbolLookup.findOrThrow("ReadProcessMemory");
                            OfInt javaInt4 = ValueLayout.JAVA_INT;
                            MemoryLayout[] memoryLayoutArr4 = new MemoryLayout[5];
                            AddressLayout address7 = ValueLayout.ADDRESS;
                            memoryLayoutArr4[0] = address7;
                            AddressLayout address8 = ValueLayout.ADDRESS;
                            memoryLayoutArr4[1] = address8;
                            AddressLayout address9 = ValueLayout.ADDRESS;
                            memoryLayoutArr4[2] = address9;
                            OfLong javaLong = ValueLayout.JAVA_LONG;
                            memoryLayoutArr4[3] = javaLong;
                            AddressLayout address10 = ValueLayout.ADDRESS;
                            memoryLayoutArr4[4] = address10;
                            FunctionDescriptor functionDescriptor4 = FunctionDescriptor.of(javaInt4, memoryLayoutArr4);
                            Option[] optionArr4 = new Option[0];
                            MethodHandle methodHandle3 = linker.downcallHandle(memorySegment5, functionDescriptor4, optionArr4);
                            ((ClientSupport10)obj2).state396 = methodHandle3;
                            MemorySegment memorySegment6 = symbolLookup.findOrThrow("WriteProcessMemory");
                            OfInt javaInt5 = ValueLayout.JAVA_INT;
                            MemoryLayout[] memoryLayoutArr5 = new MemoryLayout[5];
                            AddressLayout address11 = ValueLayout.ADDRESS;
                            memoryLayoutArr5[0] = address11;
                            AddressLayout address12 = ValueLayout.ADDRESS;
                            memoryLayoutArr5[1] = address12;
                            AddressLayout address13 = ValueLayout.ADDRESS;
                            memoryLayoutArr5[2] = address13;
                            OfLong javaLong2 = ValueLayout.JAVA_LONG;
                            memoryLayoutArr5[3] = javaLong2;
                            AddressLayout address14 = ValueLayout.ADDRESS;
                            memoryLayoutArr5[4] = address14;
                            FunctionDescriptor functionDescriptor5 = FunctionDescriptor.of(javaInt5, memoryLayoutArr5);
                            Option[] optionArr5 = new Option[0];
                            MethodHandle methodHandle4 = linker.downcallHandle(memorySegment6, functionDescriptor5, optionArr5);
                            ((ClientSupport10)obj2).state397 = methodHandle4;
                            MemorySegment memorySegment7 = ((Arena)((ClientSupport10)obj2).state394).allocate(48L);
                            Object obj9 = ((ClientSupport10)obj2).state398;
                            Object obj10 = ((ClientSupport10)obj2).state395;
                            MemorySegment memorySegment8 = MemorySegment.NULL;
                            int i = calcNum249((MethodHandle)obj9, (MemorySegment)obj10, 0, memorySegment7, 48, memorySegment8);
                            if (i != 0) {
                                String obj11 = Integer.toHexString(i);
                                String str = ("NtQueryInformationProcess status 0x" + obj11);
                                throw Exceptions.rethrow(new IllegalStateException(str));
                            }

                            OfLong javaLong3 = ValueLayout.JAVA_LONG;
                            long l = memorySegment7.get(javaLong3, 8L) + 24L;
                            long l2 = calcNum104(resolveObject282(obj2, l, 8)) + 32L;
                            long l3 = calcNum104(resolveObject282(obj2, l2, 8)) - 16L;
                            Object obj12 = ((ClientSupport10)obj2).state399;
                            MemorySegment memorySegment9 = MemorySegment.NULL;
                            long l4 = resolveMemorySegment8((MethodHandle)obj12, memorySegment9).address();
                            if (Long.compare(l3, 65536L) >= 0) {
                                long obj13 = l3 + 48L;
                                if (Long.compare(calcNum104(resolveObject282(obj2, obj13, 8)), l4) == 0) {
                                    long obj14 = l3 + 72L;
                                    Object obj15 = resolveObject282(obj2, obj14, 16);
                                    Object obj16 = ((ClientSupport10)obj2).state394;
                                    long l5 = Array.getLength(bytes) + 2;
                                    MemorySegment memorySegment10 = ((Arena)obj16).allocate(l5, 2L);
                                    OfByte javaByte = ValueLayout.JAVA_BYTE;
                                    int length = Array.getLength(bytes);
                                    MemorySegment.copy(bytes, 0, memorySegment10, javaByte, 0L, length);
                                    ByteBuffer byteBuffer = ByteBuffer.allocate(16);
                                    ByteOrder littleEndian = ByteOrder.LITTLE_ENDIAN;
                                    ByteBuffer byteBuffer2 = byteBuffer.order(littleEndian);
                                    short length2 = (short)Array.getLength(bytes);
                                    ByteBuffer byteBuffer3 = byteBuffer2.putShort(length2);
                                    short s = (short)(Array.getLength(bytes) + 2);
                                    ByteBuffer byteBuffer4 = byteBuffer3.putShort(s).putInt(0);
                                    long l6 = memorySegment10.address();
                                    byte[] bytes2 = byteBuffer4.putLong(l6).array();
                                    execStep406(obj2, obj14, bytes2);
                                    ((ClientSupport10)obj2).stamp284 = obj14;
                                    ((ClientSupport10)obj2).rawByteArray4 = (byte[])obj15;
                                    ((Logger)state393).debug("Main module display path masked as {}", obj5);
                                    return;
                                }
                            }

                            throw Exceptions.rethrow(new IllegalStateException("Main module loader entry changed"));
                        }

                        return;
                    } catch (Throwable failure) {
                        ((Logger)state393).debug("Main module display path mask unavailable", failure);
                        execStep20(instance);
                        return;
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void unmaskImpl(Object instance) {
        Object obj = instance;
        if (((ClientSupport10)instance).rawByteArray4 != null) {
            try {
                long obj2 = ((ClientSupport10)obj).stamp284;
                byte[] bytes = ((ClientSupport10)obj).rawByteArray4;
                execStep406(obj, obj2, bytes);
            } catch (Throwable failure) {
                ((Logger)state393).warn("Unable to restore main module display path", failure);
                return;
            }
        }

        execStep20(instance);
    }

    public static boolean evalCheck3() {
        String property = System.getProperty("os.name", "");
        Locale root = Locale.ROOT;
        String str = property.toLowerCase(root);
        String property2 = System.getProperty("os.arch", "");
        Locale root2 = Locale.ROOT;
        String str2 = property2.toLowerCase(root2);
        if (!str.contains("win")) {
            return false;
        } else {
            return str2.contains("amd64") ? true : str2.contains("x86_64");
        }
    }

    public static void execStep20(Object obj) {
        ((ClientSupport10)obj).rawByteArray4 = (byte[])null;
        ((ClientSupport10)obj).stamp284 = 0L;
        if (((ClientSupport10)obj).state394 != null) {
            ((Arena)((ClientSupport10)obj).state394).close();
        }

        ((ClientSupport10)obj).state394 = null;
    }

    public static Object resolveObject282(Object obj, long l, int i) {
        try {
            try {
                if (Long.compare(l, 65536L) < 0) {
                    throw Exceptions.rethrow(new IllegalStateException("Invalid process address"));
                } else {
                    Object obj2 = ((ClientSupport10)obj).state394;
                    long l2 = i;
                    MemorySegment memorySegment = ((Arena)obj2).allocate(l2);
                    Object obj3 = ((ClientSupport10)obj).state396;
                    Object obj4 = ((ClientSupport10)obj).state395;
                    MemorySegment memorySegment2 = MemorySegment.ofAddress(l);
                    long l3 = i;
                    MemorySegment memorySegment3 = MemorySegment.NULL;
                    if (calcNum283((MethodHandle)obj3, (MemorySegment)obj4, memorySegment2, memorySegment, l3, memorySegment3) == 0) {
                        throw Exceptions.rethrow(new IllegalStateException("ReadProcessMemory failed"));
                    } else {
                        OfByte javaByte = ValueLayout.JAVA_BYTE;
                        return memorySegment.toArray(javaByte);
                    }
                }
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep406(Object obj, long l, Object obj2) {
        try {
            try {
                Object obj3 = ((ClientSupport10)obj).state394;
                long length = Array.getLength(obj2);
                MemorySegment memorySegment = ((Arena)obj3).allocate(length);
                OfByte javaByte = ValueLayout.JAVA_BYTE;
                int length2 = Array.getLength(obj2);
                MemorySegment.copy(obj2, 0, memorySegment, javaByte, 0L, length2);
                Object obj4 = ((ClientSupport10)obj).state397;
                Object obj5 = ((ClientSupport10)obj).state395;
                MemorySegment memorySegment2 = MemorySegment.ofAddress(l);
                long length3 = Array.getLength(obj2);
                MemorySegment memorySegment3 = MemorySegment.NULL;
                if (calcNum290((MethodHandle)obj4, (MemorySegment)obj5, memorySegment2, memorySegment, length3, memorySegment3) == 0) {
                    throw Exceptions.rethrow(new IllegalStateException("WriteProcessMemory failed"));
                }
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static long calcNum104(Object obj) {
        ByteBuffer obj2 = ByteBuffer.wrap((byte[])obj);
        ByteOrder littleEndian = ByteOrder.LITTLE_ENDIAN;
        return obj2.order(littleEndian).getLong();
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/image-mask");
        state393 = logger;
    }
}
