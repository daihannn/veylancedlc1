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
import java.nio.file.Path;

public final class WindowsAlternateStreams {
    private static final Object LINKER;
    private static final Object SHARED_ARENA;
    private static final Object DELETE_FILE_W;

    private WindowsAlternateStreams() {
    }

    public static boolean deleteStream(Path path_arg, String streamName_arg) {
        Object path = path_arg;
        Object streamName = streamName_arg;
        try {
            Object obj = path;
            Object obj2 = streamName;
            if (DELETE_FILE_W != null && path != null && streamName != null) {
                try (Arena arena = Arena.ofConfined()) {
                    String obj3 = (String.valueOf(obj) + ":" + obj2);
                    Charset utf16le = StandardCharsets.UTF_16LE;
                    byte[] bytes = obj3.getBytes(utf16le);
                    long l = Array.getLength(bytes) + 2L;
                    MemorySegment memorySegment = arena.allocate(l);
                    OfByte javaByte = ValueLayout.JAVA_BYTE;
                    int length = Array.getLength(bytes);
                    MemorySegment.copy(bytes, 0, memorySegment, javaByte, 0L, length);
                    return invokeDeleteFile((MethodHandle)DELETE_FILE_W, memorySegment) != 0;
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

    private static int invokeDeleteFile(MethodHandle deleteFile, MemorySegment widePath) {
        try {
            return (int)deleteFile.invokeExact((MemorySegment)widePath);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    static {
        Linker linker = Linker.nativeLinker();
        LINKER = linker;
        Arena sharedArena = Arena.ofShared();
        SHARED_ARENA = sharedArena;
        MethodHandle deleteFileW = null;

        try {
            Object sharedArena2 = SHARED_ARENA;
            SymbolLookup symbolLookup = SymbolLookup.libraryLookup("kernel32", (Arena)sharedArena2);
            Object linker2 = LINKER;
            MemorySegment memorySegment = symbolLookup.findOrThrow("DeleteFileW");
            OfInt javaInt = ValueLayout.JAVA_INT;
            MemoryLayout[] memoryLayoutArr = new MemoryLayout[1];
            AddressLayout address = ValueLayout.ADDRESS;
            memoryLayoutArr[0] = address;
            FunctionDescriptor functionDescriptor = FunctionDescriptor.of(javaInt, memoryLayoutArr);
            Option[] optionArr = new Option[0];
            deleteFileW = ((Linker)linker2).downcallHandle(memorySegment, functionDescriptor, optionArr);
        } catch (Throwable throwable) {
        }

        DELETE_FILE_W = deleteFileW;
    }
}
