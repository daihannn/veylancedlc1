package ru.veylance.client.util;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.LongByReference;
import com.sun.jna.ptr.PointerByReference;
import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.IntBuffer;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import org.lwjgl.system.MemoryUtil;

public final class WindowsMediaFoundation {
    private static final int count77 = 131184;
    private static final int count78 = 0;
    private static final int count79 = -4;
    private static final int count80 = -3;
    private static final int count81 = -2;
    private static final int count82 = 2;
    private static final int count83 = 32;
    private static final GUID gUID1;
    private static final GUID gUID19;
    private static final Object state55;
    private static final Object state56;
    private static final Object state57;
    private static final Object state58;
    private static final Object state59;
    private static final GUID gUID20;
    private static final GUID gUID21;
    private static final GUID gUID22;
    private static final GUID gUID23;
    private static final GUID gUID24;
    private static final Object state60;
    private static final Object state61;
    private static final Object state62;
    private static final int count84 = 1;
    private static final int count85 = 7;
    private static final int count86 = 32;
    private static final int count87 = 2048;
    private static final int count88 = 0;
    private static final int count89 = 27;
    private static final int count90 = 5;
    private static final int count91 = 7;
    private static final int count92 = 40;
    private static final int count93 = 3;
    private static final int count94 = 4;
    private static final int count95 = 3;
    private static final int count96 = 4;
    private static final int count97 = 10;
    private static final int count98 = 5;
    private static final int count99 = 14;
    private static final int count100 = 15;
    private static final int count101 = 46;
    private static final int count102 = 3;
    private static final int count103 = 131072;
    private static final int count104 = 1;
    private static final int count105 = 87;
    private static final Object state63;
    private static final Object state64;
    private static final Object state65;
    private static final Object state66;
    private static final int count106 = 2;
    private static final int count107 = 7;
    private static final int count108 = 8;
    private static final int count109 = 21;
    private static final int count110 = 22;
    private static final int count111 = 24;
    private static final int count112 = 4;
    private static final int count113 = 5;
    private static final int count114 = 6;
    private static final int count115 = 7;
    private static final int count116 = 9;
    private static final int count117 = 41;
    private static final int count118 = 3;
    private static final int count119 = 4;
    private static final Object state67;

    public static boolean available() {
        return availableImpl();
    }

    private WindowsMediaFoundation() {
    }

    private static void ensureStarted() throws IOException {
        try {
            execStep444();
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static int evenDimension(int size) {
        int obj = size & -2;
        return Math.max(2, obj);
        }

    private static int invokeLibraryInt(String library, String function, Object... arguments) {
        return invokeLibraryIntImpl(library, function, arguments);
    }

    private static int invokeComInt(Pointer instance, int vtableSlot, Object... arguments) {
        return invokeComIntImpl(instance, vtableSlot, arguments);
    }

    private static void release(Pointer instance) {
        releaseImpl(instance);
    }

    private static void check(int i, String str, boolean flag) throws IOException {
        try {
            execStep558(i, str, flag);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static Function<String, NativeLibrary> resolveFunction48() {
        return ((Function)((_p0) -> NativeLibrary.getInstance((String)_p0)));
    }

    public static void writeValue() {
        try {
            ensureStarted();
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue951(String str, String str2, Object[] args) {
        return invokeLibraryInt(str, str2, args);
    }

    public static void writeValue607(int i, String str, boolean flag) {
        try {
            check(i, str, flag);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int readValue1008(Pointer pointer, int i, Object[] args) {
        return invokeComInt(pointer, i, args);
    }

    public static GUID readValue1046() {
        return gUID1;
    }

    public static GUID readValue1085() {
        return gUID20;
    }

    public static GUID readValue1110() {
        return gUID19;
    }

    public static GUID readValue1155() {
        return gUID21;
    }

    public static GUID readValue2() {
        return gUID24;
    }

    public static void writeValue40(Pointer pointer) {
        release(pointer);
    }

    public static GUID readValue125() {
        return gUID22;
    }

    public static GUID readValue192() {
        return gUID23;
    }

    public static boolean availableImpl() {
        return Platform.isWindows() && Platform.is64Bit();
    }

    public static void execStep558(int i, Object obj, boolean flag) throws IOException {
        try {
            try {
                boolean obj2 = flag;
                if (i < 0) {
                    if (!obj2 || i != -2147417850) {
                        Object[] obj3 = new Object[1];
                        Integer i2 = i;
                        obj3[0] = i2;
                        String str = String.format(" (0x%08X)", obj3);
                        String str2 = ("" + obj + str);
                        throw Exceptions.rethrow(new IOException(str2));
                    }
                }
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void releaseImpl(Object instance) {
        if (instance != null) {
            Object[] obj = new Object[0];
            invokeComIntImpl(instance, 2, obj);
        }
    }

    public static int invokeLibraryIntImpl(Object library, Object function, Object arguments) {
        try {
            try {
                Object obj = library;
                Object obj2 = function;
                Object obj3 = arguments;

                try {
                    Object obj4 = state67;
                    Function func = resolveFunction48();
                    Object obj5 = ((Map)obj4).computeIfAbsent(obj, func);
                    return ((NativeLibrary)obj5).getFunction((String)obj2, 63).invokeInt((Object[])obj3);
                } catch (UnsatisfiedLinkError unsatisfiedLinkError) {
                    String obj6 = ("Media Foundation недоступен: " + library);
                    throw Exceptions.rethrow(new IllegalStateException(obj6, unsatisfiedLinkError));
                }
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep444() throws IOException {
        try {
            try {
                if (!availableImpl()) {
                    throw Exceptions.rethrow(new IOException("Видео поддерживается только в Windows"));
                }

                Object[] obj = new Object[2];
                Pointer pointer = Pointer.NULL;
                obj[0] = pointer;
                Integer i = 0;
                obj[1] = i;
                execStep558(invokeLibraryIntImpl("ole32", "CoInitializeEx", obj), "COM", true);
                Object[] args = new Object[2];
                Integer i2 = 131184;
                args[0] = i2;
                Integer i3 = 0;
                args[1] = i3;
                execStep558(invokeLibraryIntImpl("mfplat", "MFStartup", args), "MFStartup", false);
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static int invokeComIntImpl(Object instance, int vtableSlot, Object arguments) {
        try {
            Pointer obj = ((Pointer)instance).getPointer(0L);
            long l = vtableSlot;
            long l2 = Native.POINTER_SIZE;
            long l3 = l * l2;
            com.sun.jna.Function func = com.sun.jna.Function.getFunction(obj.getPointer(l3), 63);
            int i = Array.getLength(arguments) + 1;
            Object[] args = new Object[i];
            args[0] = instance;
            int i2 = Array.getLength(arguments);
            System.arraycopy(arguments, 0, args, 1, i2);
            return func.invokeInt(args);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object readValue1113() {
        return state66;
    }

    public static Object readValue1114() {
        return state60;
    }

    public static Object readValue1115() {
        return state61;
    }

    public static void execStep150(Object obj, int i) {
        try {
            try {
                Object obj2 = obj;
                Object obj3 = WindowsMediaFoundation.Reader.readValue17((WindowsMediaFoundation.Reader)obj);
                Object[] args = new Object[2];
                Integer i2 = -2;
                args[0] = i2;
                Integer i3 = 0;
                args[1] = i3;
                check(invokeComInt((Pointer)obj3, 4, args), "streams", false);
                Object obj4 = WindowsMediaFoundation.Reader.readValue17((WindowsMediaFoundation.Reader)obj);
                Object[] args2 = new Object[2];
                Integer i4 = -4;
                args2[0] = i4;
                Integer i5 = 1;
                args2[1] = i5;
                check(invokeComInt((Pointer)obj4, 4, args2), "в файле нет видео", false);
                long l = calcNum40(obj);
                int i6 = (int)(l >>> 32);
                int i7 = (int)l;
                if (i6 > 0 && i7 > 0) {
                    float obj5 = i6;
                    float f = i7 * 16.0F / 9.0F;
                    float f2 = Math.min(obj5, f);
                    float f3 = i;
                    int i8 = f2 != f3 ? (!Float.isNaN(f2) && !Float.isNaN(f3) ? Float.compare(f2, f3) : -1) : 0;
                    float f4;
                    if (i8 > 0) {
                        f4 = i / f2;
                    } else {
                        f4 = 1.0F;
                    }

                    int obj6 = evenDimension(Math.round(i6 * f4));
                    int i9 = evenDimension(Math.round(i7 * f4));
                    boolean flag = false;
                    GUID[] gUIDArr = new GUID[2];
                    Object obj7 = state56;
                    gUIDArr[0] = (GUID)(obj7);
                    Object obj8 = state57;
                    gUIDArr[1] = (GUID)(obj8);
                    int i10 = Array.getLength(gUIDArr);

                    for (int i11 = 0; i11 < i10; i11++) {
                        Object obj9 = gUIDArr[i11];
                        PointerByReference pointerByReference = new PointerByReference();
                        Object[] args3 = new Object[]{pointerByReference};
                        check(invokeLibraryInt("mfplat", "MFCreateMediaType", args3), "MFCreateMediaType", false);

                        label72: {
                            try {
                                Pointer obj10 = pointerByReference.getValue();
                                Object[] args4 = new Object[2];
                                GUID gUID = gUID1;
                                args4[0] = gUID;
                                Object obj11 = state55;
                                args4[1] = obj11;
                                invokeComInt(obj10, 24, args4);
                                Pointer pointer = pointerByReference.getValue();
                                Object[] args5 = new Object[2];
                                GUID gUID2 = gUID19;
                                args5[0] = gUID2;
                                args5[1] = obj9;
                                invokeComInt(pointer, 24, args5);
                                int i12 = f4 != 1.0F ? (!Float.isNaN(f4) && !Float.isNaN(1.0F) ? Float.compare(f4, 1.0F) : 1) : 0;
                                if (i12 < 0) {
                                    Pointer obj12 = pointerByReference.getValue();
                                    Object[] args6 = new Object[2];
                                    Object obj13 = state58;
                                    args6[0] = obj13;
                                    long l2 = (long)obj6 << 32;
                                    long l3 = i9;
                                    Long l4 = l2 | l3;
                                    args6[1] = l4;
                                    invokeComInt(obj12, 22, args6);
                                }

                                Object obj14 = WindowsMediaFoundation.Reader.readValue17((WindowsMediaFoundation.Reader)obj2);
                                Object[] args7 = new Object[3];
                                Integer i13 = -4;
                                args7[0] = i13;
                                Pointer pointer2 = Pointer.NULL;
                                args7[1] = pointer2;
                                Pointer pointer3 = pointerByReference.getValue();
                                args7[2] = pointer3;
                                if (invokeComInt((Pointer)obj14, 7, args7) < 0) {
                                    break label72;
                                }

                                Object obj15 = state57;
                                boolean flag2 = obj9 == obj15;
                                WindowsMediaFoundation.Reader.writeValue10((WindowsMediaFoundation.Reader)obj2, flag2);
                                flag = true;
                            } catch (Throwable err) {
                                release(pointerByReference.getValue());
                                throw Exceptions.rethrow(err);
                            }

                            release(pointerByReference.getValue());
                            break;
                        }

                        release(pointerByReference.getValue());
                    }

                    if (!flag) {
                        throw Exceptions.rethrow(new IOException("кодек видео не поддерживается"));
                    }

                    execStep417(obj2);
                    int i14 = WindowsMediaFoundation.Reader.readValue32((WindowsMediaFoundation.Reader)obj2);
                    int i15 = Math.round(WindowsMediaFoundation.Reader.readValue42((WindowsMediaFoundation.Reader)obj2) * 16.0F / 9.0F);
                    int i16 = Math.min(i14, i15);
                    int i17 = Math.max(2, i16);
                    WindowsMediaFoundation.Reader.writeValue21((WindowsMediaFoundation.Reader)obj2, i17);
                    int i18 = WindowsMediaFoundation.Reader.readValue42((WindowsMediaFoundation.Reader)obj2);
                    int i19 = Math.round(WindowsMediaFoundation.Reader.readFrameWidth((WindowsMediaFoundation.Reader)obj2) * 9.0F / 16.0F);
                    int i20 = Math.min(i18, i19);
                    int i21 = Math.max(2, i20);
                    WindowsMediaFoundation.Reader.writeValue27((WindowsMediaFoundation.Reader)obj2, i21);
                    int i22 = WindowsMediaFoundation.Reader.readValue32((WindowsMediaFoundation.Reader)obj2);
                    int i23 = WindowsMediaFoundation.Reader.readFrameWidth((WindowsMediaFoundation.Reader)obj2);
                    int i24 = (i22 - i23) / 2;
                    WindowsMediaFoundation.Reader.writeValue35((WindowsMediaFoundation.Reader)obj2, i24);
                    int i25 = WindowsMediaFoundation.Reader.readValue42((WindowsMediaFoundation.Reader)obj2);
                    int i26 = WindowsMediaFoundation.Reader.readFrameHeight((WindowsMediaFoundation.Reader)obj2);
                    int i27 = (i25 - i26) / 2;
                    WindowsMediaFoundation.Reader.writeValue45((WindowsMediaFoundation.Reader)obj2, i27);
                } else {
                    throw Exceptions.rethrow(new IOException("пустое видео"));
                }
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep417(Object obj) {
        try {
            try {
                Object obj2 = obj;
                PointerByReference pointerByReference = new PointerByReference();
                Object obj3 = WindowsMediaFoundation.Reader.readValue17((WindowsMediaFoundation.Reader)obj);
                Object[] args = new Object[2];
                Integer i = -4;
                args[0] = i;
                args[1] = pointerByReference;
                check(invokeComInt((Pointer)obj3, 6, args), "media type", false);

                try {
                    LongByReference obj4 = new LongByReference();
                    Pointer pointer = pointerByReference.getValue();
                    Object[] args2 = new Object[2];
                    Object obj5 = state58;
                    args2[0] = obj5;
                    args2[1] = obj4;
                    check(invokeComInt(pointer, 8, args2), "frame size", false);
                    int i2 = (int)(obj4.getValue() >>> 32);
                    WindowsMediaFoundation.Reader.writeValue87((WindowsMediaFoundation.Reader)obj2, i2);
                    int i3 = (int)obj4.getValue();
                    WindowsMediaFoundation.Reader.writeValue89((WindowsMediaFoundation.Reader)obj2, i3);
                    IntByReference intByReference = new IntByReference();
                    Pointer pointer2 = pointerByReference.getValue();
                    Object[] args3 = new Object[2];
                    Object obj6 = state59;
                    args3[0] = obj6;
                    args3[1] = intByReference;
                    int i4 = invokeComInt(pointer2, 7, args3);
                    int i5;
                    if (i4 >= 0) {
                        i5 = intByReference.getValue();
                    } else {
                        i5 = WindowsMediaFoundation.Reader.readValue32((WindowsMediaFoundation.Reader)obj2) * 4;
                    }

                    WindowsMediaFoundation.Reader.writeValue90((WindowsMediaFoundation.Reader)obj2, i5);
                } catch (Throwable err) {
                    release(pointerByReference.getValue());
                    throw Exceptions.rethrow(err);
                }

                release(pointerByReference.getValue());
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep565(Object obj, Object obj2, long l) {
        try {
            try {
                PointerByReference obj4;
                label73: {
                    Object obj3 = obj;
                    long l2 = l;
                    obj4 = new PointerByReference();
                    Object[] args = new Object[2];
                    Integer i = 0;
                    args[0] = i;
                    args[1] = obj4;
                    if (invokeComInt((Pointer)obj2, 40, args) >= 0) {
                        label62: {
                            try {
                                label70: {
                                    if (WindowsMediaFoundation.Reader.readValue130((WindowsMediaFoundation.Reader)obj3) != null) {
                                        Pointer obj5 = obj4.getValue();
                                        if (WindowsMediaFoundation.Reader.evalCheck258(obj3, obj5, l2)) {
                                            break label70;
                                        }
                                    }

                                    PointerByReference obj6 = new PointerByReference();
                                    Pointer pointer = obj4.getValue();
                                    Object[] args2 = new Object[2];
                                    Object obj7 = state65;
                                    args2[0] = obj7;
                                    args2[1] = obj6;
                                    if (invokeComInt(pointer, 0, args2) < 0) {
                                        break label62;
                                    }

                                    try {
                                        PointerByReference obj8 = new PointerByReference();
                                        IntByReference intByReference = new IntByReference();
                                        Pointer pointer2 = obj6.getValue();
                                        Object[] args3 = new Object[]{obj8, intByReference};
                                        check(invokeComInt(pointer2, 3, args3), "Lock2D", false);

                                        try {
                                            long obj9 = Pointer.nativeValue(obj8.getValue());
                                            int i2 = intByReference.getValue();
                                            int i3 = WindowsMediaFoundation.Reader.readValue42((WindowsMediaFoundation.Reader)obj3);
                                            WindowsMediaFoundation.Reader.execStep574(obj3, obj9, i2, i3, l2);
                                        } catch (Throwable err) {
                                            Pointer obj11 = obj6.getValue();
                                            Object[] args5 = new Object[0];
                                            invokeComInt(obj11, 4, args5);
                                            throw Exceptions.rethrow(err);
                                        }

                                        Pointer obj10 = obj6.getValue();
                                        Object[] args4 = new Object[0];
                                        invokeComInt(obj10, 4, args4);
                                    } catch (Throwable err2) {
                                        release(obj6.getValue());
                                        throw Exceptions.rethrow(err2);
                                    }

                                    release(obj6.getValue());
                                    break label73;
                                }
                            } catch (Throwable err3) {
                                release(obj4.getValue());
                                throw Exceptions.rethrow(err3);
                            }

                            release(obj4.getValue());
                            return;
                        }

                        release(obj4.getValue());
                    }

                    WindowsMediaFoundation.Reader.execStep497(obj, obj2, l);
                    return;
                }

                release(obj4.getValue());
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep862(Object obj) {
        try {
            try {
                PointerByReference obj2 = new PointerByReference();
                PointerByReference pointerByReference = new PointerByReference();
                IntByReference intByReference = new IntByReference();
                Object[] args = new Object[10];
                Pointer pointer = Pointer.NULL;
                args[0] = pointer;
                Integer i = 1;
                args[1] = i;
                Pointer pointer2 = Pointer.NULL;
                args[2] = pointer2;
                Integer i2 = 2080;
                args[3] = i2;
                Pointer pointer3 = Pointer.NULL;
                args[4] = pointer3;
                Integer i3 = 0;
                args[5] = i3;
                Integer i4 = 7;
                args[6] = i4;
                args[7] = obj2;
                args[8] = intByReference;
                args[9] = pointerByReference;
                check(invokeLibraryInt("d3d11", "D3D11CreateDevice", args), "D3D11CreateDevice", false);
                Pointer pointer4 = obj2.getValue();
                WindowsMediaFoundation.Reader.writeValue145((WindowsMediaFoundation.Reader)obj, pointer4);
                Pointer pointer5 = pointerByReference.getValue();
                WindowsMediaFoundation.Reader.writeValue152((WindowsMediaFoundation.Reader)obj, pointer5);
                PointerByReference pointerByReference2 = new PointerByReference();
                Object obj3 = WindowsMediaFoundation.Reader.readValue240((WindowsMediaFoundation.Reader)obj);
                Object[] args2 = new Object[2];
                Object obj4 = state62;
                args2[0] = obj4;
                args2[1] = pointerByReference2;
                if (invokeComInt((Pointer)obj3, 0, args2) >= 0) {
                    Pointer obj5 = pointerByReference2.getValue();
                    Object[] args3 = new Object[1];
                    Integer i5 = 1;
                    args3[0] = i5;
                    invokeComInt(obj5, 5, args3);
                    release(pointerByReference2.getValue());
                }

                IntByReference obj6 = new IntByReference();
                PointerByReference pointerByReference3 = new PointerByReference();
                Object[] args4 = new Object[2];
                args4[0] = obj6;
                args4[1] = pointerByReference3;
                check(invokeLibraryInt("mfplat", "MFCreateDXGIDeviceManager", args4), "MFCreateDXGIDeviceManager", false);
                Pointer pointer6 = pointerByReference3.getValue();
                WindowsMediaFoundation.Reader.writeValue162((WindowsMediaFoundation.Reader)obj, pointer6);
                Object obj7 = WindowsMediaFoundation.Reader.readValue247((WindowsMediaFoundation.Reader)obj);
                Object[] args5 = new Object[2];
                Object obj8 = WindowsMediaFoundation.Reader.readValue240((WindowsMediaFoundation.Reader)obj);
                args5[0] = obj8;
                Integer i6 = obj6.getValue();
                args5[1] = i6;
                check(invokeComInt((Pointer)obj7, 7, args5), "ResetDevice", false);
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static long calcNum40(Object obj) {
        try {
            try {
                PointerByReference obj2 = new PointerByReference();
                Object obj3 = WindowsMediaFoundation.Reader.readValue17((WindowsMediaFoundation.Reader)obj);
                Object[] args = new Object[3];
                Integer i = -4;
                args[0] = i;
                Integer i2 = 0;
                args[1] = i2;
                args[2] = obj2;
                check(invokeComInt((Pointer)obj3, 5, args), "native type", false);

                long l;
                try {
                    LongByReference obj4 = new LongByReference();
                    Pointer pointer = obj2.getValue();
                    Object[] args2 = new Object[2];
                    Object obj5 = state58;
                    args2[0] = obj5;
                    args2[1] = obj4;
                    check(invokeComInt(pointer, 8, args2), "frame size", false);
                    l = obj4.getValue();
                } catch (Throwable err) {
                    release(obj2.getValue());
                    throw Exceptions.rethrow(err);
                }

                release(obj2.getValue());
                return l;
            } catch (Throwable $normalizedFailure) {
                throw Exceptions.rethrow($normalizedFailure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object readValue448() {
        return state63;
    }

    public static Object readValue450() {
        return state64;
    }

    static {
        GUID obj = new GUID("{48eba18e-f8c9-4687-bf11-0a74c9f96a8f}");
        gUID1 = obj;
        GUID gUID = new GUID("{f7e34c9a-42e8-4714-b74b-cb29d72c35e5}");
        gUID19 = gUID;
        GUID gUID2 = new GUID("{73646976-0000-0010-8000-00AA00389B71}");
        state55 = gUID2;
        GUID gUID3 = new GUID("{00000020-0000-0010-8000-00AA00389B71}");
        state56 = gUID3;
        GUID gUID4 = new GUID("{00000016-0000-0010-8000-00AA00389B71}");
        state57 = gUID4;
        GUID gUID5 = new GUID("{1652c33d-d6b2-4012-b834-72030849a37d}");
        state58 = gUID5;
        GUID gUID6 = new GUID("{644b4e48-1e02-4516-b0eb-c01ca9d49ac6}");
        state59 = gUID6;
        GUID gUID7 = new GUID("{73647561-0000-0010-8000-00AA00389B71}");
        gUID20 = gUID7;
        GUID gUID8 = new GUID("{00000001-0000-0010-8000-00AA00389B71}");
        gUID21 = gUID8;
        GUID gUID9 = new GUID("{37e48bf5-645e-4c5b-89de-ada9e29b696a}");
        gUID22 = gUID9;
        GUID gUID10 = new GUID("{5faeeae7-0290-4c31-9e8a-c534f68d9dba}");
        gUID23 = gUID10;
        GUID gUID11 = new GUID("{f2deb57f-40fa-4764-aa33-ed4f2d1ff669}");
        gUID24 = gUID11;
        GUID gUID12 = new GUID("{EC822DA2-E1E9-4B29-A0D8-563C719F5269}");
        state60 = gUID12;
        GUID gUID13 = new GUID("{A634A91C-822B-41B9-A494-4DE4643612B0}");
        state61 = gUID13;
        GUID gUID14 = new GUID("{9B7E4E00-342C-4106-A19F-4F2704F689F0}");
        state62 = gUID14;
        GUID gUID15 = new GUID("{E7174CFA-1C9E-48B1-8866-626226BFC258}");
        state63 = gUID15;
        GUID gUID16 = new GUID("{6F15AAF2-D208-4E89-9AB4-489535D34F9C}");
        state64 = gUID16;
        GUID gUID17 = new GUID("{7DC9D5F9-9ED9-44EC-9BBF-0600BB589FBB}");
        state65 = gUID17;
        GUID gUID18 = new GUID("{0f81da2c-b537-4672-a8b2-a681b17307a3}");
        state66 = gUID18;
        ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap();
        state67 = concurrentHashMap;
    }

    public static final class AudioReader implements AutoCloseable {
        private Pointer sourceReader;
        public final int channels;
        public final int sampleRate;

        public AudioReader(Path path) throws IOException {
            try {
                try {
                    WindowsMediaFoundation.writeValue();
                    PointerByReference pointerByReference = new PointerByReference();
                    Object[] args = new Object[3];
                    String str = path.toAbsolutePath().toString();
                    WString wString = new WString(str);
                    args[0] = wString;
                    Pointer pointer = Pointer.NULL;
                    args[1] = pointer;
                    args[2] = pointerByReference;
                    WindowsMediaFoundation.writeValue607(
                        WindowsMediaFoundation.readValue951("mfreadwrite", "MFCreateSourceReaderFromURL", args), "не удалось открыть видео", false
                    );
                    this.sourceReader = pointerByReference.getValue();

                    try {
                        Pointer obj = this.sourceReader;
                        Object[] args2 = new Object[2];
                        Integer i = -2;
                        args2[0] = i;
                        Integer i2 = 0;
                        args2[1] = i2;
                        WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008(obj, 4, args2), "streams", false);
                        Pointer pointer2 = this.sourceReader;
                        Object[] args3 = new Object[2];
                        Integer i3 = -3;
                        args3[0] = i3;
                        Integer i4 = 1;
                        args3[1] = i4;
                        WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008(pointer2, 4, args3), "в видео нет звука", false);
                        PointerByReference pointerByReference2 = new PointerByReference();
                        Object[] args4 = new Object[]{pointerByReference2};
                        WindowsMediaFoundation.writeValue607(
                            WindowsMediaFoundation.readValue951("mfplat", "MFCreateMediaType", args4), "MFCreateMediaType", false
                        );

                        try {
                            Pointer obj2 = pointerByReference2.getValue();
                            Object[] args5 = new Object[2];
                            GUID gUID = WindowsMediaFoundation.readValue1046();
                            args5[0] = gUID;
                            GUID gUID2 = WindowsMediaFoundation.readValue1085();
                            args5[1] = gUID2;
                            WindowsMediaFoundation.readValue1008(obj2, 24, args5);
                            Pointer pointer3 = pointerByReference2.getValue();
                            Object[] args6 = new Object[2];
                            GUID gUID3 = WindowsMediaFoundation.readValue1110();
                            args6[0] = gUID3;
                            GUID gUID4 = WindowsMediaFoundation.readValue1155();
                            args6[1] = gUID4;
                            WindowsMediaFoundation.readValue1008(pointer3, 24, args6);
                            Pointer pointer4 = pointerByReference2.getValue();
                            Object[] args7 = new Object[2];
                            GUID gUID5 = WindowsMediaFoundation.readValue2();
                            args7[0] = gUID5;
                            Integer i5 = 16;
                            args7[1] = i5;
                            WindowsMediaFoundation.readValue1008(pointer4, 21, args7);
                            Pointer pointer5 = this.sourceReader;
                            Object[] args8 = new Object[3];
                            Integer i6 = -3;
                            args8[0] = i6;
                            Pointer pointer6 = Pointer.NULL;
                            args8[1] = pointer6;
                            Pointer pointer7 = pointerByReference2.getValue();
                            args8[2] = pointer7;
                            WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008(pointer5, 7, args8), "звук не поддерживается", false);
                        } catch (Throwable err2) {
                            WindowsMediaFoundation.writeValue40(pointerByReference2.getValue());
                            throw Exceptions.rethrow(err2);
                        }

                        WindowsMediaFoundation.writeValue40(pointerByReference2.getValue());
                        PointerByReference pointerByReference3 = new PointerByReference();
                        Pointer pointer8 = this.sourceReader;
                        Object[] args9 = new Object[2];
                        Integer i7 = -3;
                        args9[0] = i7;
                        args9[1] = pointerByReference3;
                        WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008(pointer8, 6, args9), "audio type", false);

                        try {
                            IntByReference obj3 = new IntByReference();
                            Pointer pointer9 = pointerByReference3.getValue();
                            Object[] args10 = new Object[2];
                            GUID gUID6 = WindowsMediaFoundation.readValue125();
                            args10[0] = gUID6;
                            args10[1] = obj3;
                            WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008(pointer9, 7, args10), "channels", false);
                            this.channels = obj3.getValue();
                            Pointer pointer10 = pointerByReference3.getValue();
                            Object[] args11 = new Object[2];
                            GUID gUID7 = WindowsMediaFoundation.readValue192();
                            args11[0] = gUID7;
                            args11[1] = obj3;
                            WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008(pointer10, 7, args11), "sample rate", false);
                            this.sampleRate = obj3.getValue();
                        } catch (Throwable err) {
                            WindowsMediaFoundation.writeValue40(pointerByReference3.getValue());
                            throw Exceptions.rethrow(err);
                        }

                        WindowsMediaFoundation.writeValue40(pointerByReference3.getValue());
                        if (this.channels <= 0 || this.sampleRate <= 0) {
                            throw Exceptions.rethrow(new IOException("пустой звук"));
                        }
                    } catch (Throwable $normalizedCaught38901) {
                        if (!($normalizedCaught38901 instanceof RuntimeException) && !($normalizedCaught38901 instanceof IOException)) {
                            throw Exceptions.rethrow($normalizedCaught38901);
                        }

                        Exception obj4 = (Exception)$normalizedCaught38901;
                        closeImpl(this);
                        throw Exceptions.rethrow(obj4);
                    }
                } catch (Throwable $normalizedFailure) {
                    throw Exceptions.rethrow($normalizedFailure);
                }
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }

        public byte[] read() throws IOException {
            try {
                return (byte[])resolveObject262(this);
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }

        @Override
        public void close() {
            closeImpl(this);
        }

        public static void closeImpl(Object instance) {
            if (((WindowsMediaFoundation.AudioReader)instance).sourceReader != null) {
                WindowsMediaFoundation.writeValue40(((WindowsMediaFoundation.AudioReader)instance).sourceReader);
                ((WindowsMediaFoundation.AudioReader)instance).sourceReader = (Pointer)null;
            }
        }

        public static Object resolveObject262(Object obj) throws IOException {
            try {
                try {
                    Object obj2 = obj;

                    PointerByReference pointerByReference;
                    Pointer pointer2;
                    do {
                        IntByReference obj3 = new IntByReference();
                        IntByReference intByReference = new IntByReference();
                        LongByReference longByReference = new LongByReference();
                        pointerByReference = new PointerByReference();
                        Pointer pointer = ((WindowsMediaFoundation.AudioReader)obj2).sourceReader;
                        Object[] args = new Object[6];
                        Integer i = -3;
                        args[0] = i;
                        Integer i2 = 0;
                        args[1] = i2;
                        args[2] = obj3;
                        args[3] = intByReference;
                        args[4] = longByReference;
                        args[5] = pointerByReference;
                        WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008(pointer, 9, args), "ReadSample", false);
                        if ((intByReference.getValue() & 2) != 0) {
                            WindowsMediaFoundation.writeValue40(pointerByReference.getValue());
                            return null;
                        }

                        pointer2 = pointerByReference.getValue();
                    } while (pointer2 == null);

                    byte[] bytes;
                    try {
                        PointerByReference obj4 = new PointerByReference();
                        Pointer pointer3 = pointerByReference.getValue();
                        Object[] args2 = new Object[]{obj4};
                        WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008(pointer3, 41, args2), "buffer", false);

                        try {
                            PointerByReference obj5 = new PointerByReference();
                            IntByReference intByReference2 = new IntByReference();
                            IntByReference intByReference3 = new IntByReference();
                            Pointer pointer4 = obj4.getValue();
                            Object[] args3 = new Object[]{obj5, intByReference2, intByReference3};
                            WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008(pointer4, 3, args3), "lock", false);

                            try {
                                Pointer obj6 = obj5.getValue();
                                int i3 = intByReference3.getValue();
                                bytes = obj6.getByteArray(0L, i3);
                            } catch (Throwable err) {
                                Pointer obj8 = obj4.getValue();
                                Object[] args5 = new Object[0];
                                WindowsMediaFoundation.readValue1008(obj8, 4, args5);
                                throw Exceptions.rethrow(err);
                            }

                            Pointer obj7 = obj4.getValue();
                            Object[] args4 = new Object[0];
                            WindowsMediaFoundation.readValue1008(obj7, 4, args4);
                        } catch (Throwable err2) {
                            WindowsMediaFoundation.writeValue40(obj4.getValue());
                            throw Exceptions.rethrow(err2);
                        }

                        WindowsMediaFoundation.writeValue40(obj4.getValue());
                    } catch (Throwable err3) {
                        WindowsMediaFoundation.writeValue40(pointerByReference.getValue());
                        throw Exceptions.rethrow(err3);
                    }

                    WindowsMediaFoundation.writeValue40(pointerByReference.getValue());
                    return bytes;
                } catch (Throwable $normalizedFailure) {
                    throw Exceptions.rethrow($normalizedFailure);
                }
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }
    }

    public static final class Reader implements AutoCloseable {
        private Object state50;
        private int count72;
        private int count73;
        private int count74;
        private boolean swizzled;
        private boolean enabled37;
        private int count75;
        private int count76;
        private int frameWidth;
        private int frameHeight;
        private Object state51;
        private Object state52;
        private Object state53;
        private Object state54;
        private final Memory memory1;
        private final Memory memory7;
        private final Memory memory8;

        public Reader(Path path, int i) throws IOException { this(path, i, true); }

        public Reader(Path path, int i, boolean preferHardware) throws IOException {
            try {
                Path obj = path;
                int i2 = i;
                this.memory1 = new Memory(24L);
                this.memory7 = new Memory(44L);
                this.memory8 = new Memory(16L);
                WindowsMediaFoundation.writeValue();

                try {
                    execStep245(this, obj, i2, preferHardware);
                } catch (Throwable $normalizedCaught51422) {
                    if (!($normalizedCaught51422 instanceof RuntimeException) && !($normalizedCaught51422 instanceof IOException)) {
                        throw Exceptions.rethrow($normalizedCaught51422);
                    }

                    Exception obj2 = (Exception)$normalizedCaught51422;
                    closeImpl(this);
                    execStep245(this, path, i, false);
                }
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }

        public boolean hardware() {
            Object instance = this;
            Object obj = ((WindowsMediaFoundation.Reader)instance).state53;
            return obj != null;
                }

        private void open(Path path, int targetWidth, boolean hardware) throws IOException {
            try {
                execStep245(this, path, targetWidth, hardware);
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }

        public int frameWidth() {
            Object instance = this;
            return ((WindowsMediaFoundation.Reader)instance).frameWidth;
                }

        public int frameHeight() {
            Object instance = this;
            return ((WindowsMediaFoundation.Reader)instance).frameHeight;
                }

        public boolean swizzled() {
            Object instance = this;
            return ((WindowsMediaFoundation.Reader)instance).swizzled;
                }

        public long read(long destinationAddress) throws IOException {
            try {
                return runStep72(this, destinationAddress);
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }

        @Override
        public void close() {
            closeImpl(this);
        }

        public static void closeImpl(Object instance) {
            if (((WindowsMediaFoundation.Reader)instance).state50 != null) {
                WindowsMediaFoundation.writeValue40((Pointer)((WindowsMediaFoundation.Reader)instance).state50);
                ((WindowsMediaFoundation.Reader)instance).state50 = null;
            }

            if (((WindowsMediaFoundation.Reader)instance).state54 != null) {
                WindowsMediaFoundation.writeValue40((Pointer)((WindowsMediaFoundation.Reader)instance).state54);
                ((WindowsMediaFoundation.Reader)instance).state54 = null;
            }

            if (((WindowsMediaFoundation.Reader)instance).state53 != null) {
                WindowsMediaFoundation.writeValue40((Pointer)((WindowsMediaFoundation.Reader)instance).state53);
                ((WindowsMediaFoundation.Reader)instance).state53 = null;
            }

            if (((WindowsMediaFoundation.Reader)instance).state52 != null) {
                WindowsMediaFoundation.writeValue40((Pointer)((WindowsMediaFoundation.Reader)instance).state52);
                ((WindowsMediaFoundation.Reader)instance).state52 = null;
            }

            if (((WindowsMediaFoundation.Reader)instance).state51 != null) {
                WindowsMediaFoundation.writeValue40((Pointer)((WindowsMediaFoundation.Reader)instance).state51);
                ((WindowsMediaFoundation.Reader)instance).state51 = null;
            }
        }

        public static long runStep72(Object obj, long l) throws IOException {
            try {
                try {
                    Object obj2 = obj;
                    long l2 = l;

                    LongByReference longByReference;
                    PointerByReference pointerByReference;
                    Pointer pointer;
                    do {
                        IntByReference obj3 = new IntByReference();
                        IntByReference intByReference = new IntByReference();
                        longByReference = new LongByReference();
                        pointerByReference = new PointerByReference();
                        Object obj4 = ((WindowsMediaFoundation.Reader)obj2).state50;
                        Object[] args = new Object[6];
                        Integer i = -4;
                        args[0] = i;
                        Integer i2 = 0;
                        args[1] = i2;
                        args[2] = obj3;
                        args[3] = intByReference;
                        args[4] = longByReference;
                        args[5] = pointerByReference;
                        WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008((Pointer)obj4, 9, args), "ReadSample", false);
                        if ((intByReference.getValue() & 2) != 0) {
                            WindowsMediaFoundation.writeValue40(pointerByReference.getValue());
                            return -1L;
                        }

                        if ((intByReference.getValue() & 32) != 0) {
                            WindowsMediaFoundation.execStep417(obj2);
                        }

                        pointer = pointerByReference.getValue();
                    } while (pointer == null);

                    try {
                        Pointer obj5 = pointerByReference.getValue();
                        WindowsMediaFoundation.execStep565(obj2, obj5, l2);
                    } catch (Throwable err) {
                        WindowsMediaFoundation.writeValue40(pointerByReference.getValue());
                        throw Exceptions.rethrow(err);
                    }

                    WindowsMediaFoundation.writeValue40(pointerByReference.getValue());
                    return longByReference.getValue() * 100L;
                } catch (Throwable $normalizedFailure) {
                    throw Exceptions.rethrow($normalizedFailure);
                }
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }

        public static void execStep245(Object obj, Object obj2, int i, boolean flag) throws IOException {
            try {
                try {
                    Object obj3 = obj;
                    Object obj4 = obj2;
                    int i2 = i;
                    boolean flag2 = flag;
                    PointerByReference pointerByReference = new PointerByReference();
                    Object[] args = new Object[]{pointerByReference, null};
                    Integer i3 = 3;
                    args[1] = i3;
                    WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue951("mfplat", "MFCreateAttributes", args), "MFCreateAttributes", false);
                    Pointer pointer = pointerByReference.getValue();

                    try {
                        Object[] obj5 = new Object[2];
                        Object obj6 = WindowsMediaFoundation.readValue1113();
                        obj5[0] = obj6;
                        Integer i4 = 1;
                        obj5[1] = i4;
                        WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008(pointer, 21, obj5), "video processing", false);
                        if (flag2) {
                            WindowsMediaFoundation.execStep862(obj3);
                            Object[] args2 = new Object[2];
                            Object obj7 = WindowsMediaFoundation.readValue1114();
                            args2[0] = obj7;
                            Object obj8 = ((WindowsMediaFoundation.Reader)obj3).state53;
                            args2[1] = obj8;
                            WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008(pointer, 27, args2), "D3D manager", false);
                            Object[] args3 = new Object[2];
                            Object obj9 = WindowsMediaFoundation.readValue1115();
                            args3[0] = obj9;
                            Integer i5 = 1;
                            args3[1] = i5;
                            WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008(pointer, 21, args3), "hardware transforms", false);
                        }

                        PointerByReference obj10 = new PointerByReference();
                        Object[] args4 = new Object[3];
                        String str = ((Path)obj4).toAbsolutePath().toString();
                        WString wString = new WString(str);
                        args4[0] = wString;
                        args4[1] = pointer;
                        args4[2] = obj10;
                        WindowsMediaFoundation.writeValue607(
                            WindowsMediaFoundation.readValue951("mfreadwrite", "MFCreateSourceReaderFromURL", args4), "не удалось открыть видео", false
                        );
                        Pointer pointer2 = obj10.getValue();
                        ((WindowsMediaFoundation.Reader)obj3).state50 = pointer2;
                    } catch (Throwable err) {
                        WindowsMediaFoundation.writeValue40(pointer);
                        throw Exceptions.rethrow(err);
                    }

                    WindowsMediaFoundation.writeValue40(pointer);

                    try {
                        WindowsMediaFoundation.execStep150(obj3, i2);
                    } catch (Throwable $normalizedCaught61511) {
                        if (!($normalizedCaught61511 instanceof RuntimeException) && !($normalizedCaught61511 instanceof IOException)) {
                            throw Exceptions.rethrow($normalizedCaught61511);
                        }

                        Exception obj11 = (Exception)$normalizedCaught61511;
                        closeImpl(obj);
                        throw Exceptions.rethrow(obj11);
                    }
                } catch (Throwable $normalizedFailure) {
                    throw Exceptions.rethrow($normalizedFailure);
                }
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }

        public static Object readValue17(WindowsMediaFoundation.Reader reader) {
            return reader.state50;
        }

        public static void writeValue10(WindowsMediaFoundation.Reader reader, boolean flag) {
            reader.swizzled = flag;
        }

        public static int readValue32(WindowsMediaFoundation.Reader reader) {
            return reader.count72;
        }

        public static int readValue42(WindowsMediaFoundation.Reader reader) {
            return reader.count73;
        }

        public static void writeValue21(WindowsMediaFoundation.Reader reader, int i) {
            reader.frameWidth = i;
        }

        public static int readFrameWidth(WindowsMediaFoundation.Reader reader) {
            return reader.frameWidth;
        }

        public static void writeValue27(WindowsMediaFoundation.Reader reader, int i) {
            reader.frameHeight = i;
        }

        public static void writeValue35(WindowsMediaFoundation.Reader reader, int i) {
            reader.count75 = i;
        }

        public static int readFrameHeight(WindowsMediaFoundation.Reader reader) {
            return reader.frameHeight;
        }

        public static void writeValue45(WindowsMediaFoundation.Reader reader, int i) {
            reader.count76 = i;
        }

        public static void writeValue87(WindowsMediaFoundation.Reader reader, int i) {
            reader.count72 = i;
        }

        public static void writeValue89(WindowsMediaFoundation.Reader reader, int i) {
            reader.count73 = i;
        }

        public static void writeValue90(WindowsMediaFoundation.Reader reader, int i) {
            reader.count74 = i;
        }

        public static Object readValue130(WindowsMediaFoundation.Reader reader) {
            return reader.state52;
        }

        public static void writeValue145(WindowsMediaFoundation.Reader reader, Object obj) {
            reader.state51 = obj;
        }

        public static void writeValue152(WindowsMediaFoundation.Reader reader, Object obj) {
            reader.state52 = obj;
        }

        public static Object readValue240(WindowsMediaFoundation.Reader reader) {
            return reader.state51;
        }

        public static void writeValue162(WindowsMediaFoundation.Reader reader, Object obj) {
            reader.state53 = obj;
        }

        public static Object readValue247(WindowsMediaFoundation.Reader reader) {
            return reader.state53;
        }

        public static void execStep497(Object obj, Object obj2, long l) {
            try {
                try {
                    Object obj3 = obj;
                    long l2 = l;
                    PointerByReference pointerByReference = new PointerByReference();
                    Object[] args = new Object[]{pointerByReference};
                    WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008((Pointer)obj2, 41, args), "buffer", false);

                    try {
                        PointerByReference obj4 = new PointerByReference();
                        IntByReference intByReference = new IntByReference();
                        IntByReference intByReference2 = new IntByReference();
                        Pointer pointer = pointerByReference.getValue();
                        Object[] args2 = new Object[]{obj4, intByReference, intByReference2};
                        WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008(pointer, 3, args2), "lock", false);

                        try {
                            long obj5 = Pointer.nativeValue(obj4.getValue());
                            int i = Math.abs(((WindowsMediaFoundation.Reader)obj3).count74);
                            int i2 = ((WindowsMediaFoundation.Reader)obj3).count73;
                            int i3 = intByReference2.getValue();
                            int i4 = Math.max(1, i);
                            int i5 = i3 / i4;
                            int i6 = Math.min(i2, i5);
                            int i7 = ((WindowsMediaFoundation.Reader)obj3).frameHeight;
                            int i8 = ((WindowsMediaFoundation.Reader)obj3).count76;
                            int i9 = i6 - i8;
                            int i10 = Math.min(i7, i9);
                            int i11 = ((WindowsMediaFoundation.Reader)obj3).frameWidth;
                            int i12 = ((WindowsMediaFoundation.Reader)obj3).count72;
                            int i13 = ((WindowsMediaFoundation.Reader)obj3).count75;
                            int i14 = i12 - i13;
                            int i15 = Math.min(i11, i14);

                            for (int i16 = 0; i16 < i10; i16++) {
                                int obj6 = ((WindowsMediaFoundation.Reader)obj3).count74;
                                int i19;
                                if (obj6 < 0) {
                                    int obj7 = i6 - 1;
                                    int i17 = ((WindowsMediaFoundation.Reader)obj3).count76;
                                    int i18 = i16 + i17;
                                    i19 = obj7 - i18;
                                } else {
                                    int obj8 = ((WindowsMediaFoundation.Reader)obj3).count76;
                                    i19 = i16 + obj8;
                                }

                                long obj9 = i19;
                                long l3 = i;
                                long l4 = obj9 * l3;
                                long l5 = obj5 + l4;
                                long l6 = ((WindowsMediaFoundation.Reader)obj3).count75 * 4L;
                                long l7 = l5 + l6;
                                long l8 = i16;
                                long l9 = ((WindowsMediaFoundation.Reader)obj3).frameWidth;
                                long l10 = l8 * l9 * 4L;
                                long l11 = l2 + l10;
                                long l12 = i15 * 4L;
                                MemoryUtil.memCopy(l7, l11, l12);
                            }

                            execStep870(obj3, l2, i10, i15);
                        } catch (Throwable err) {
                            Pointer obj11 = pointerByReference.getValue();
                            Object[] args4 = new Object[0];
                            WindowsMediaFoundation.readValue1008(obj11, 4, args4);
                            throw Exceptions.rethrow(err);
                        }

                        Pointer obj10 = pointerByReference.getValue();
                        Object[] args3 = new Object[0];
                        WindowsMediaFoundation.readValue1008(obj10, 4, args3);
                    } catch (Throwable err2) {
                        WindowsMediaFoundation.writeValue40(pointerByReference.getValue());
                        throw Exceptions.rethrow(err2);
                    }

                    WindowsMediaFoundation.writeValue40(pointerByReference.getValue());
                } catch (Throwable $normalizedFailure) {
                    throw Exceptions.rethrow($normalizedFailure);
                }
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }

        public static void execStep574(Object obj, long l, int i, int i2, long l2) {
            Object obj2 = obj;
            long l3 = l;
            int i3 = i;
            long l4 = l2;
            int i4 = ((WindowsMediaFoundation.Reader)obj).frameHeight;
            int i5 = ((WindowsMediaFoundation.Reader)obj).count76;
            int i6 = i2 - i5;
            int i7 = Math.min(i4, i6);
            int i8 = ((WindowsMediaFoundation.Reader)obj).frameWidth;
            int i9 = ((WindowsMediaFoundation.Reader)obj).count72;
            int i10 = ((WindowsMediaFoundation.Reader)obj).count75;
            int i11 = i9 - i10;
            int i12 = Math.min(i8, i11);

            for (int i13 = 0; i13 < i7; i13++) {
                int obj3 = ((WindowsMediaFoundation.Reader)obj2).count76;
                long l5 = i13 + obj3;
                long l6 = i3;
                long l7 = l5 * l6;
                long l8 = l3 + l7;
                long l9 = ((WindowsMediaFoundation.Reader)obj2).count75 * 4L;
                long l10 = l8 + l9;
                long l11 = i13;
                long l12 = ((WindowsMediaFoundation.Reader)obj2).frameWidth;
                long l13 = l11 * l12 * 4L;
                long l14 = l4 + l13;
                long l15 = i12 * 4L;
                MemoryUtil.memCopy(l10, l14, l15);
            }

            execStep870(obj2, l4, i7, i12);
        }

        public static boolean evalCheck258(Object obj, Object obj2, long l) {
            try {
                try {
                    Object obj3 = obj;
                    long l2 = l;
                    PointerByReference pointerByReference = new PointerByReference();
                    Object[] args = new Object[2];
                    Object obj4 = WindowsMediaFoundation.readValue448();
                    args[0] = obj4;
                    args[1] = pointerByReference;
                    if (WindowsMediaFoundation.readValue1008((Pointer)obj2, 0, args) < 0) {
                        return false;
                    }

                    boolean obj22;
                    label65: {
                        boolean obj7;
                        try {
                            PointerByReference obj5 = new PointerByReference();
                            Pointer pointer = pointerByReference.getValue();
                            Object[] args2 = new Object[2];
                            Object obj6 = WindowsMediaFoundation.readValue450();
                            args2[0] = obj6;
                            args2[1] = obj5;
                            if (WindowsMediaFoundation.readValue1008(pointer, 3, args2) >= 0) {
                                try {
                                    IntByReference obj8 = new IntByReference();
                                    Pointer pointer2 = pointerByReference.getValue();
                                    Object[] args3 = new Object[]{obj8};
                                    WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008(pointer2, 4, args3), "subresource", false);
                                    if (((WindowsMediaFoundation.Reader)obj3).state54 == null) {
                                        Pointer obj9 = obj5.getValue();
                                        execStep666(obj3, obj9);
                                    }

                                    Memory obj10 = ((WindowsMediaFoundation.Reader)obj3).memory1;
                                    int i = ((WindowsMediaFoundation.Reader)obj3).count75;
                                    obj10.setInt(0L, i);
                                    Memory memory = ((WindowsMediaFoundation.Reader)obj3).memory1;
                                    int i2 = ((WindowsMediaFoundation.Reader)obj3).count76;
                                    memory.setInt(4L, i2);
                                    ((WindowsMediaFoundation.Reader)obj3).memory1.setInt(8L, 0);
                                    Memory memory2 = ((WindowsMediaFoundation.Reader)obj3).memory1;
                                    int i3 = ((WindowsMediaFoundation.Reader)obj3).count75;
                                    int i4 = ((WindowsMediaFoundation.Reader)obj3).frameWidth;
                                    int i5 = i3 + i4;
                                    memory2.setInt(12L, i5);
                                    Memory memory3 = ((WindowsMediaFoundation.Reader)obj3).memory1;
                                    int i6 = ((WindowsMediaFoundation.Reader)obj3).count76;
                                    int i7 = ((WindowsMediaFoundation.Reader)obj3).frameHeight;
                                    int i8 = i6 + i7;
                                    memory3.setInt(16L, i8);
                                    ((WindowsMediaFoundation.Reader)obj3).memory1.setInt(20L, 1);
                                    Object obj11 = ((WindowsMediaFoundation.Reader)obj3).state52;
                                    Object[] args4 = new Object[8];
                                    Object obj12 = ((WindowsMediaFoundation.Reader)obj3).state54;
                                    args4[0] = obj12;
                                    Integer i9 = 0;
                                    args4[1] = i9;
                                    Integer i10 = 0;
                                    args4[2] = i10;
                                    Integer i11 = 0;
                                    args4[3] = i11;
                                    Integer i12 = 0;
                                    args4[4] = i12;
                                    Pointer pointer3 = obj5.getValue();
                                    args4[5] = pointer3;
                                    Integer i13 = obj8.getValue();
                                    args4[6] = i13;
                                    Memory memory4 = ((WindowsMediaFoundation.Reader)obj3).memory1;
                                    args4[7] = memory4;
                                    WindowsMediaFoundation.readValue1008((Pointer)obj11, 46, args4);
                                    Object obj13 = ((WindowsMediaFoundation.Reader)obj3).state52;
                                    Object[] args5 = new Object[5];
                                    Object obj14 = ((WindowsMediaFoundation.Reader)obj3).state54;
                                    args5[0] = obj14;
                                    Integer i14 = 0;
                                    args5[1] = i14;
                                    Integer i15 = 1;
                                    args5[2] = i15;
                                    Integer i16 = 0;
                                    args5[3] = i16;
                                    Memory memory5 = ((WindowsMediaFoundation.Reader)obj3).memory8;
                                    args5[4] = memory5;
                                    WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008((Pointer)obj13, 14, args5), "Map", false);

                                    try {
                                        long obj15 = Pointer.nativeValue(((WindowsMediaFoundation.Reader)obj3).memory8.getPointer(0L));
                                        Memory memory6 = ((WindowsMediaFoundation.Reader)obj3).memory8;
                                        long l3 = Native.POINTER_SIZE;
                                        int i17 = memory6.getInt(l3);
                                        int i18 = 0;

                                        while (true) {
                                            int obj16 = ((WindowsMediaFoundation.Reader)obj3).frameHeight;
                                            if (i18 >= obj16) {
                                                break;
                                            }

                                            long obj17 = i18;
                                            long l4 = i17;
                                            long l5 = obj17 * l4;
                                            long l6 = obj15 + l5;
                                            long l7 = i18;
                                            long l8 = ((WindowsMediaFoundation.Reader)obj3).frameWidth;
                                            long l9 = l7 * l8 * 4L;
                                            long l10 = l2 + l9;
                                            long l11 = ((WindowsMediaFoundation.Reader)obj3).frameWidth * 4L;
                                            MemoryUtil.memCopy(l6, l10, l11);
                                            i18++;
                                        }
                                    } catch (Throwable err) {
                                        Object obj20 = ((WindowsMediaFoundation.Reader)obj3).state52;
                                        Object[] args7 = new Object[2];
                                        Object obj21 = ((WindowsMediaFoundation.Reader)obj3).state54;
                                        args7[0] = obj21;
                                        Integer i20 = 0;
                                        args7[1] = i20;
                                        WindowsMediaFoundation.readValue1008((Pointer)obj20, 15, args7);
                                        throw Exceptions.rethrow(err);
                                    }

                                    Object obj18 = ((WindowsMediaFoundation.Reader)obj3).state52;
                                    Object[] args6 = new Object[2];
                                    Object obj19 = ((WindowsMediaFoundation.Reader)obj3).state54;
                                    args6[0] = obj19;
                                    Integer i19 = 0;
                                    args6[1] = i19;
                                    WindowsMediaFoundation.readValue1008((Pointer)obj18, 15, args6);
                                    int i21 = ((WindowsMediaFoundation.Reader)obj3).frameHeight;
                                    int i22 = ((WindowsMediaFoundation.Reader)obj3).frameWidth;
                                    execStep870(obj3, l2, i21, i22);
                                    obj22 = true;
                                } catch (Throwable err2) {
                                    WindowsMediaFoundation.writeValue40(obj5.getValue());
                                    throw Exceptions.rethrow(err2);
                                }

                                WindowsMediaFoundation.writeValue40(obj5.getValue());
                                break label65;
                            }

                            obj7 = false;
                        } catch (Throwable err3) {
                            WindowsMediaFoundation.writeValue40(pointerByReference.getValue());
                            throw Exceptions.rethrow(err3);
                        }

                        WindowsMediaFoundation.writeValue40(pointerByReference.getValue());
                        return obj7;
                    }

                    WindowsMediaFoundation.writeValue40(pointerByReference.getValue());
                    return obj22;
                } catch (Throwable $normalizedFailure) {
                    throw Exceptions.rethrow($normalizedFailure);
                }
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }

        public static void execStep666(Object obj, Object obj2) {
            try {
                Object obj3 = obj;
                Object[] args = new Object[1];
                Memory memory = ((WindowsMediaFoundation.Reader)obj).memory7;
                args[0] = memory;
                WindowsMediaFoundation.readValue1008((Pointer)obj2, 10, args);
                int i = ((WindowsMediaFoundation.Reader)obj).memory7.getInt(16L);
                int[] ints = new int[11];
                int i2 = ((WindowsMediaFoundation.Reader)obj).frameWidth;
                ints[0] = i2;
                int i3 = ((WindowsMediaFoundation.Reader)obj).frameHeight;
                ints[1] = i3;
                ints[2] = 1;
                ints[3] = 1;
                ints[4] = i;
                ints[5] = 1;
                ints[6] = 0;
                ints[7] = 3;
                ints[8] = 0;
                ints[9] = 131072;
                ints[10] = 0;
                int i4 = 0;

                while (true) {
                    int obj4 = Array.getLength(ints);
                    if (i4 >= obj4) {
                        PointerByReference obj6 = new PointerByReference();
                        Object obj7 = ((WindowsMediaFoundation.Reader)obj3).state51;
                        Object[] args2 = new Object[3];
                        Memory memory2 = ((WindowsMediaFoundation.Reader)obj3).memory7;
                        args2[0] = memory2;
                        Pointer pointer = Pointer.NULL;
                        args2[1] = pointer;
                        args2[2] = obj6;
                        WindowsMediaFoundation.writeValue607(WindowsMediaFoundation.readValue1008((Pointer)obj7, 5, args2), "staging texture", false);
                        Pointer pointer2 = obj6.getValue();
                        ((WindowsMediaFoundation.Reader)obj3).state54 = pointer2;
                        boolean flag = i == 87;
                        ((WindowsMediaFoundation.Reader)obj3).swizzled = flag;
                        return;
                    }

                    Memory obj5 = ((WindowsMediaFoundation.Reader)obj3).memory7;
                    long l = i4 * 4L;
                    int i5 = ints[i4];
                    obj5.setInt(l, i5);
                    i4++;
                }
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }

        public static void execStep870(Object obj, long l, int i, int i2) {
            Object obj2 = obj;
            int i3 = i;
            int i4 = i2;
            int i5 = ((WindowsMediaFoundation.Reader)obj).frameWidth;
            int i6 = ((WindowsMediaFoundation.Reader)obj).frameHeight;
            int i7 = i5 * i6;
            IntBuffer intBuffer = MemoryUtil.memIntBuffer(l, i7);
            if (!((WindowsMediaFoundation.Reader)obj).swizzled && !((WindowsMediaFoundation.Reader)obj).enabled37 && i > 0 && i2 > 0) {
                ((WindowsMediaFoundation.Reader)obj).enabled37 = true;

                for (int i8 = 0; i8 < 64 && ((WindowsMediaFoundation.Reader)obj2).enabled37; i8++) {
                    long obj3 = i8;
                    int i9 = ((WindowsMediaFoundation.Reader)obj2).frameWidth;
                    long l2 = i3 * i9 - 1;
                    int i10 = (int)(obj3 * l2 / 63L);
                    int i11 = intBuffer.get(i10) >>> 24;
                    boolean flag = i11 == 255;
                    ((WindowsMediaFoundation.Reader)obj2).enabled37 = flag;
                }
            }

            if (((WindowsMediaFoundation.Reader)obj2).swizzled || !((WindowsMediaFoundation.Reader)obj2).enabled37) {
                for (int i12 = 0; i12 < i3; i12++) {
                    int obj4 = ((WindowsMediaFoundation.Reader)obj2).frameWidth;
                    int i13 = i12 * obj4;

                    for (int i14 = 0; i14 < i4; i14++) {
                        int obj5 = i13 + i14;
                        int i15 = intBuffer.get(obj5);
                        int i16 = i13 + i14;
                        boolean flag2 = ((WindowsMediaFoundation.Reader)obj2).swizzled;
                        int i21;
                        if (flag2) {
                            int obj6 = (i15 & 0xFF) << 16;
                            int i17 = 0xFF000000 | obj6;
                            int i18 = i15 & 0xFF00;
                            int i19 = i17 | i18;
                            int i20 = i15 >> 16 & 0xFF;
                            i21 = i19 | i20;
                        } else {
                            i21 = i15 | 0xFF000000;
                        }

                        intBuffer.put(i16, i21);
                    }
                }
            }
        }
    }

}
