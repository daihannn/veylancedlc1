package ru.veylance.client.util;

import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class OtherProcessAudioMeter {
    public static final OtherProcessAudioMeter INSTANCE;
    private static final GUID CLSID_MMDEVICE_ENUMERATOR;
    private static final GUID IID_IMMDEVICE_ENUMERATOR;
    private static final GUID IID_IAUDIO_SESSION_MANAGER2;
    private static final GUID IID_IAUDIO_SESSION_CONTROL2;
    private static final GUID IID_IAUDIO_METER_INFORMATION;
    private static final int CLSCTX_ALL = 23;
    private static final int RENDER_FLOW = 0;
    private static final int MULTIMEDIA_ROLE = 1;
    private static final int QUERY_INTERFACE_SLOT = 0;
    private static final int RELEASE_SLOT = 2;
    private static final int GET_DEFAULT_AUDIO_ENDPOINT_SLOT = 4;
    private static final int ACTIVATE_SLOT = 3;
    private static final int GET_SESSION_ENUMERATOR_SLOT = 5;
    private static final int GET_SESSION_COUNT_SLOT = 3;
    private static final int GET_SESSION_SLOT = 4;
    private static final int GET_PROCESS_ID_SLOT = 14;
    private static final int GET_PEAK_VALUE_SLOT = 3;
    private volatile float peak;
    private volatile boolean ready;
    private volatile long updatedAtNanos;
    private Thread worker;

    private OtherProcessAudioMeter() {
    }

    public float peak() {
        this.ensureWorker();
        return this.ready && System.nanoTime() - this.updatedAtNanos < 500000000L ? this.peak : Float.NaN;
    }

    private synchronized void ensureWorker() {
        if (this.worker == null && Platform.isWindows()) {
            this.worker = new Thread(makeRunnable131(this), "Veylance audio meter");
            this.worker.setDaemon(true);
            this.worker.setPriority(5);
            this.worker.start();
        }
    }

    private void run() {
        try {
            invokeNative("ole32", "CoInitializeEx", Pointer.NULL, 0);
        } catch (Throwable failure) {
            return;
        }

        long excludedProcessId = ProcessHandle.current().pid();
        ArrayList meters = new ArrayList();
        Pointer sessionManager = null;
        Pointer[] endpointMeter = new Pointer[1];
        long lastRefreshNanos = 0L;
        Memory memory = new Memory(4L);

        while (true) {
            try {
                long nowNanos = System.nanoTime();
                if (sessionManager == null || nowNanos - lastRefreshNanos > 1000000000L) {
                    Iterator oldMeters = meters.iterator();

                    while (oldMeters.hasNext()) {
                        release((Pointer)oldMeters.next());
                    }

                    meters.clear();
                    if (sessionManager == null || nowNanos - lastRefreshNanos > 5000000000L) {
                        if (sessionManager != null) {
                            release(sessionManager);
                        }

                        if (endpointMeter[0] != null) {
                            release(endpointMeter[0]);
                        }

                        endpointMeter[0] = null;
                        sessionManager = acquireSessionManager(endpointMeter);
                    }

                    if (sessionManager != null) {
                        collectOtherProcessMeters(sessionManager, excludedProcessId, meters);
                    }

                    lastRefreshNanos = nowNanos;
                }

                float maximumPeak = 0.0F;
                Iterator meterIterator = meters.iterator();

                while (meterIterator.hasNext()) {
                    if (invokeCom((Pointer)meterIterator.next(), 3, memory) == 0) {
                        maximumPeak = Math.max(maximumPeak, memory.getFloat(0L));
                    }
                }

                if (endpointMeter[0] != null) {
                    invokeCom(endpointMeter[0], 3, memory);
                }

                this.peak = Math.max(0.0F, Math.min(1.0F, maximumPeak));
                this.ready = sessionManager != null;
                this.updatedAtNanos = System.nanoTime();
                Thread.sleep(5L);
            } catch (Throwable workerFailure) {
                if (workerFailure instanceof InterruptedException interruption) {
                    return;
                }

                if (!(workerFailure instanceof Throwable)) {
                    throw Exceptions.rethrow(workerFailure);
                }

                this.ready = false;
                Iterator failedMeters = meters.iterator();

                while (failedMeters.hasNext()) {
                    release((Pointer)failedMeters.next());
                }

                meters.clear();
                if (sessionManager != null) {
                    release(sessionManager);
                }

                sessionManager = null;
                if (endpointMeter[0] != null) {
                    release(endpointMeter[0]);
                }

                endpointMeter[0] = null;

                try {
                    Thread.sleep(2000L);
                } catch (Throwable failure3) {
                    if (failure3 instanceof InterruptedException retryInterruption) {
                        return;
                    }

                    throw Exceptions.rethrow(failure3);
                }
            }
        }

    }

    private static Pointer acquireSessionManager(Pointer[] endpointMeter) {
        PointerByReference enumeratorOut = new PointerByReference();
        if (invokeNative("ole32", "CoCreateInstance", CLSID_MMDEVICE_ENUMERATOR, Pointer.NULL, 23, IID_IMMDEVICE_ENUMERATOR, enumeratorOut) != 0) {
            return null;
        }

        Pointer enumerator = enumeratorOut.getValue();

        Object noManagerResult;
        try {
            PointerByReference endpointOut = new PointerByReference();
            if (invokeCom(enumerator, 4, 0, 1, endpointOut) != 0) {
                return null;
            }

            try {
                PointerByReference endpointMeterOut = new PointerByReference();
                if (invokeCom(endpointOut.getValue(), 3, IID_IAUDIO_METER_INFORMATION, 23, Pointer.NULL, endpointMeterOut) == 0) {
                    endpointMeter[0] = endpointMeterOut.getValue();
                }

                PointerByReference sessionManagerOut = new PointerByReference();
                if (invokeCom(endpointOut.getValue(), 3, IID_IAUDIO_SESSION_MANAGER2, 23, Pointer.NULL, sessionManagerOut) == 0) {
                    return sessionManagerOut.getValue();
                }

                noManagerResult = null;
            } finally {
                release(endpointOut.getValue());
            }
        } finally {
            release(enumerator);
        }

        return (Pointer)noManagerResult;
    }

    private static void collectOtherProcessMeters(Pointer sessionManager, long excludedProcessId, List meters) {
        PointerByReference sessionEnumeratorOut = new PointerByReference();
        if (invokeCom(sessionManager, 5, sessionEnumeratorOut) == 0) {
            Pointer sessionEnumerator = sessionEnumeratorOut.getValue();

            try {
                IntByReference sessionCount = new IntByReference();
                if (invokeCom(sessionEnumerator, 3, sessionCount) == 0) {
                    for (int sessionIndex = 0; sessionIndex < sessionCount.getValue(); sessionIndex++) {
                        PointerByReference sessionOut = new PointerByReference();
                        if (invokeCom(sessionEnumerator, 4, sessionIndex, sessionOut) == 0) {
                            Pointer sessionControl = sessionOut.getValue();

                            try {
                                PointerByReference control2Out = new PointerByReference();
                                if (invokeCom(sessionControl, 0, IID_IAUDIO_SESSION_CONTROL2, control2Out) == 0) {
                                    IntByReference processId = new IntByReference();
                                    int processIdStatus = invokeCom(control2Out.getValue(), 14, processId);
                                    release(control2Out.getValue());
                                    if (processIdStatus == 0 && processId.getValue() == excludedProcessId) {
                                        continue;
                                    }
                                }

                                PointerByReference meterOut = new PointerByReference();
                                if (invokeCom(sessionControl, 0, IID_IAUDIO_METER_INFORMATION, meterOut) == 0) {
                                    meters.add(meterOut.getValue());
                                }
                            } finally {
                                release(sessionControl);
                            }
                        }
                    }

                    return;
                }
            } finally {
                release(sessionEnumerator);
            }
        }
    }

    private static int invokeNative(String library, String function, Object... arguments) {
        return NativeLibrary.getInstance(library).getFunction(function, 63).invokeInt(arguments);
    }

    private static int invokeCom(Pointer instance, int slot, Object... arguments) {
        Function function = Function.getFunction(instance.getPointer(0L).getPointer((long)slot * Native.POINTER_SIZE), 63);
        Object[] callArguments = new Object[arguments.length + 1];
        callArguments[0] = instance;
        System.arraycopy(arguments, 0, callArguments, 1, arguments.length);
        return function.invokeInt(callArguments);
    }

    private static void release(Pointer instance) {
        if (instance != null) {
            invokeCom(instance, 2);
        }
    }

    public static Runnable makeRunnable131(OtherProcessAudioMeter otherProcessAudioMeter) {
        return () -> { OtherProcessAudioMeter.writeValue544(otherProcessAudioMeter); };
    }

    public static void writeValue544(OtherProcessAudioMeter otherProcessAudioMeter) {
        otherProcessAudioMeter.run();
    }

    static {
        OtherProcessAudioMeter instance = new OtherProcessAudioMeter();
        INSTANCE = instance;
        GUID guid = new GUID("{BCDE0395-E52F-467C-8E3D-C4579291692E}");
        CLSID_MMDEVICE_ENUMERATOR = guid;
        GUID guid2 = new GUID("{A95664D2-9614-4F35-A746-DE8DB63617E6}");
        IID_IMMDEVICE_ENUMERATOR = guid2;
        GUID guid3 = new GUID("{77AA99A0-1BD6-484F-8BC7-2C654C9A9B6F}");
        IID_IAUDIO_SESSION_MANAGER2 = guid3;
        GUID guid4 = new GUID("{BFB7FF88-7239-4FC9-8FA2-07C950BE9C6D}");
        IID_IAUDIO_SESSION_CONTROL2 = guid4;
        GUID guid5 = new GUID("{C02216F6-8C67-4B5B-9D00-D008E73E0064}");
        IID_IAUDIO_METER_INFORMATION = guid5;
    }

}
