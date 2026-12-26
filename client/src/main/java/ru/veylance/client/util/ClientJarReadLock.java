package ru.veylance.client.util;

import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.platform.win32.WinBase.SECURITY_ATTRIBUTES;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import java.nio.file.Path;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientJarReadLock {
    private static final Object LOGGER;
    private static final int FILE_SHARE_READ = 1;
    private Object jarHandle;
    private Object lockedPath;
    private boolean unlockHookRegistered;

    public synchronized void lock(Path jarPath) {
        lockImpl(this, jarPath);
    }

    public synchronized void unlock() {
        unlockImpl(this);
    }

    private static Runnable unlockTask(ClientJarReadLock lock) {
        return makeReturn408(lock);
    }

    public static void lockImpl(Object instance, Object jarPath) {
        Object obj = instance;
        Object lockedPath = jarPath;
        if (((ClientJarReadLock)instance).jarHandle == null && jarPath != null) {
            String property = System.getProperty("os.name", "");
            Locale root = Locale.ROOT;
            if (property.toLowerCase(root).contains("win")) {
                Path fileName = ((Path)jarPath).getFileName();
                if (fileName != null) {
                    String obj2 = fileName.toString();
                    Locale root2 = Locale.ROOT;
                    if (obj2.toLowerCase(root2).endsWith(".jar")) {
                        try {
                            Kernel32 instance2 = Kernel32.INSTANCE;
                            String str = ((Path)lockedPath).toAbsolutePath().toString();
                            int minValue = Integer.MIN_VALUE;
                            HANDLE jarHandle = instance2.CreateFile(str, minValue, 1, (SECURITY_ATTRIBUTES)null, 3, 128, (HANDLE)null);
                            if (jarHandle != null && !WinNT.INVALID_HANDLE_VALUE.equals(jarHandle)) {
                                ((ClientJarReadLock)obj).jarHandle = jarHandle;
                                ((ClientJarReadLock)obj).lockedPath = lockedPath;
                                registerUnlockHookImpl(obj);
                                return;
                            }

                            Object logger = LOGGER;
                            Integer i = Kernel32.INSTANCE.GetLastError();
                            ((Logger)logger).debug("Unable to lock {} (error {})", lockedPath, i);
                            return;
                        } catch (LinkageError | RuntimeException failure) {
                            ((Logger)LOGGER).debug("Unable to lock client jar", failure);
                            return;
                        }
                    }
                }
            }
        }
    }

    public static void unlockImpl(Object instance) {
        Object obj = instance;
        if (((ClientJarReadLock)instance).jarHandle != null) {
            label29: {
                try {
                    try {
                        Kernel32 instance2 = Kernel32.INSTANCE;
                        Object jarHandle = ((ClientJarReadLock)obj).jarHandle;
                        instance2.CloseHandle((HANDLE)jarHandle);
                        break label29;
                    } catch (LinkageError | RuntimeException failure) {
                        ((Logger)LOGGER).debug("Unable to release the jar lock", failure);
                    }
                } catch (Throwable failure2) {
                    ((ClientJarReadLock)instance).jarHandle = null;
                    ((ClientJarReadLock)instance).lockedPath = null;
                    throw Exceptions.rethrow(failure2);
                }

                ((ClientJarReadLock)instance).jarHandle = null;
                ((ClientJarReadLock)instance).lockedPath = null;
                return;
            }

            ((ClientJarReadLock)instance).jarHandle = null;
            ((ClientJarReadLock)instance).lockedPath = null;
        }

    }

    public static void registerUnlockHookImpl(Object instance) {
        if (!((ClientJarReadLock)instance).unlockHookRegistered) {
            ((ClientJarReadLock)instance).unlockHookRegistered = true;
            Runtime runtime = Runtime.getRuntime();
            Runnable task = unlockTask((ClientJarReadLock)instance);
            Thread thread = new Thread(task, "veylance-lock-release");
            runtime.addShutdownHook(thread);
        }
    }

    public static Runnable makeReturn408(ClientJarReadLock clientJarReadLock) {
        return () -> { clientJarReadLock.unlock(); };
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/lock");
        LOGGER = logger;
    }

}
