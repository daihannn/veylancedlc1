package ru.veylance.client.api;
import ru.veylance.client.util.TemporaryClientPaths;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.Shell32;
import com.sun.jna.platform.win32.ShellAPI.SHELLEXECUTEINFO;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.CopyOption;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.Exceptions;

public final class EndpointBlockerController {
    private static final Object state356;
    private static final String label367 = "/veylance/unhook/pidoras.exe";
    private static final String label368 = "/veylance/unhook/nxhide.dll";
    private static final String label369 = "/veylance/unhook/nxhide32.dll";
    private static final long stamp280;
    private static final long stamp281;
    private static Object state357;
    private static Object state358;
    private static Object state359;
    private static Object state360;
    private static Object state361;
    private static Object state362;
    private static Object state363;
    private static Object state364;
    private static Object state365;
    private static Object state366;
    private static final Object state367;
    private static boolean enabled275;
    private static volatile Object state368 = "";

    private EndpointBlockerController() {
    }

    public static String resolveLabel51() {
        return (String)(state368);
        }

    public static synchronized boolean start() {
        return startImpl();
    }

    public static synchronized boolean check171() {
        return runStep234();
    }

    public static synchronized boolean check172() {
        try {
            if (runStep234() && state364 != null && state365 != null) {
                try {
                    try {
                        Object obj = state364;
                        FileAttribute[] fileAttributeArr = new FileAttribute[0];
                        Files.createFile((Path)obj, fileAttributeArr);
                    } catch (Throwable failure) {
                        if (!(failure instanceof FileAlreadyExistsException fileAlreadyExistsException)) {
                            throw Exceptions.rethrow(failure);
                        }
                    }

                    return runStep228("LOCKED");
                } catch (Throwable $normalizedCaught27941) {
                    if (!($normalizedCaught27941 instanceof InterruptedException) && !($normalizedCaught27941 instanceof IOException)) {
                        throw Exceptions.rethrow($normalizedCaught27941);
                    }

                    Exception obj2 = (Exception)$normalizedCaught27941;
                    boolean flag = obj2 instanceof InterruptedException;
                    if (flag) {
                        Thread.currentThread().interrupt();
                    }

                    ((Logger)state356).warn("Unable to engage non-C drive block", obj2);
                    return false;
                }
            } else {
                return false;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    public static synchronized boolean check173() {
        try {
            if (state364 == null) {
                return true;
            }

            try {
                Files.deleteIfExists((Path)state364);
                return runStep234() && state365 != null ? runStep228("UNLOCKED") : true;
            } catch (Throwable $normalizedCaught29110) {
                if (!($normalizedCaught29110 instanceof InterruptedException) && !($normalizedCaught29110 instanceof IOException)) {
                    throw Exceptions.rethrow($normalizedCaught29110);
                }

                Exception obj = (Exception)$normalizedCaught29110;
                boolean flag = obj instanceof InterruptedException;
                if (flag) {
                    Thread.currentThread().interrupt();
                }

                ((Logger)state356).warn("Unable to release non-C drive block", obj);
                return false;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    public static synchronized boolean stop() {
        return stopImpl();
    }

    public static String resolveLabel50(String var0_arg, long l) {
        Object obj = var0_arg;
        try {
            Object obj2 = obj;
            long l2 = l;
            Object obj3;
            synchronized (EndpointBlockerController.class) {
                obj3 = state366;
                if (obj3 == null || !runStep234()) {
                    return (String)("");
                }
            }

            synchronized (state367) {
                String obj4 = ((String.valueOf(((Path)obj3).getFileName())) + ".out");
                Path path = ((Path)obj3).resolveSibling(obj4);
                String str = ((String.valueOf(((Path)obj3).getFileName())) + ".pending");
                Path path2 = ((Path)obj3).resolveSibling(str);

                try {
                    Files.deleteIfExists(path);
                    Files.deleteIfExists((Path)obj3);
                    Charset utf8 = StandardCharsets.UTF_8;
                    OpenOption[] openOptionArr = new OpenOption[0];
                    Files.writeString(path2, (CharSequence)obj2, utf8, openOptionArr);
                    CopyOption[] copyOptionArr = new CopyOption[1];
                    StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                    copyOptionArr[0] = replaceExisting;
                    Files.move(path2, (Path)obj3, copyOptionArr);
                } catch (Throwable failure) {
                    if (failure instanceof IOException ioEx) {
                        ((Logger)state356).debug("Unable to hand a command to the endpoint helper", ioEx);
                        return (String)("");
                    }

                    throw Exceptions.rethrow(failure);
                }

                long obj5 = System.nanoTime();
                long l3 = TimeUnit.MILLISECONDS.toNanos(l2);
                long l4 = obj5 + l3;

                while (Long.compare(System.nanoTime(), l4) < 0) {
                    LinkOption[] obj6 = new LinkOption[0];
                    if (Files.isRegularFile(path, obj6)) {
                        try {
                            Charset utf82 = StandardCharsets.UTF_8;
                            String str2 = Files.readString(path, utf82).strip();
                            Files.deleteIfExists(path);
                            return (String)(str2);
                        } catch (Throwable failure2) {
                            if (!(failure2 instanceof IOException)) {
                                throw Exceptions.rethrow(failure2);
                            }
                        }

                    }

                    if (!runStep234()) {
                        return (String)("");
                    }

                    try {
                        Thread.sleep(10L);
                    } catch (Throwable failure3) {
                        if (failure3 instanceof InterruptedException interruptedException) {
                            Thread.currentThread().interrupt();
                            return (String)("");
                        }

                        throw Exceptions.rethrow(failure3);
                    }
                }

                ((Logger)state356).debug("Endpoint helper did not answer: {}", obj2);
                return (String)("");
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    private static IOException lmb_start_0() {
        return (IOException)(new IOException("Elevated helper process unavailable"));
        }

    private static Supplier<IOException> resolveSupplier65() {
        return ((Supplier)(() -> EndpointBlockerController.readValue235()));
    }

    private static Runnable resolveRunnable100() {
        return ((Runnable)(() -> { EndpointBlockerController.stop(); }));
    }

    public static boolean startImpl() {
        try {
            if (runStep234()) {
                return true;
            }

            String property = System.getProperty("os.name", "");
            Locale root = Locale.ROOT;
            if (!property.toLowerCase(root).contains("win")) {
                state368 = "система не Windows";
                return false;
            }

            if (state357 != null && !stopImpl()) {
                state368 = "прошлый помощник ещё не завершился";
                return false;
            }

            state368 = "";

            try {
                Object obj = TemporaryClientPaths.createTempDirectoryImpl();
                state358 = obj;
                Path path = ((Path)state358).resolve("TLauncher.exe");
                state359 = path;
                Path path2 = ((Path)state358).resolve("dxgi.dll");
                state360 = path2;
                Path path3 = ((Path)state358).resolve("dxgi32.dll");
                state361 = path3;
                Object obj2 = state358;
                String str = (TemporaryClientPaths.nextName() + ".dat");
                Path path4 = ((Path)obj2).resolve(str);
                state362 = path4;
                Object obj3 = state358;
                String str2 = (TemporaryClientPaths.nextName() + ".dat");
                Path path5 = ((Path)obj3).resolve(str2);
                state363 = path5;
                Object obj4 = state358;
                String str3 = (TemporaryClientPaths.nextName() + ".dat");
                Path path6 = ((Path)obj4).resolve(str3);
                state364 = path6;
                Object obj5 = state358;
                String str4 = (TemporaryClientPaths.nextName() + ".dat");
                Path path7 = ((Path)obj5).resolve(str4);
                state365 = path7;
                Object obj6 = state358;
                String str5 = (TemporaryClientPaths.nextName() + ".dat");
                Path path8 = ((Path)obj6).resolve(str5);
                state366 = path8;

                try (InputStream resourceAsStream = EndpointBlockerController.class.getResourceAsStream("/veylance/unhook/pidoras.exe")) {
                    if (resourceAsStream == null) {
                        throw Exceptions.rethrow(new IOException("Missing native endpoint blocker: /veylance/unhook/pidoras.exe"));
                    }

                    Object obj7 = state359;
                    CopyOption[] copyOptionArr = new CopyOption[1];
                    StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                    copyOptionArr[0] = replaceExisting;
                    Files.copy(resourceAsStream, (Path)obj7, copyOptionArr);
                }

                try (InputStream resourceAsStream2 = EndpointBlockerController.class.getResourceAsStream("/veylance/unhook/nxhide.dll")) {
                    if (resourceAsStream2 != null) {
                        Object obj8 = state360;
                        CopyOption[] copyOptionArr2 = new CopyOption[1];
                        StandardCopyOption replaceExisting2 = StandardCopyOption.REPLACE_EXISTING;
                        copyOptionArr2[0] = replaceExisting2;
                        Files.copy(resourceAsStream2, (Path)obj8, copyOptionArr2);
                    } else {
                        ((Logger)state356).debug("Missing name shield: {}", "/veylance/unhook/nxhide.dll");
                    }
                }

                try (InputStream resourceAsStream3 = EndpointBlockerController.class.getResourceAsStream("/veylance/unhook/nxhide32.dll")) {
                    if (resourceAsStream3 != null) {
                        Object obj9 = state361;
                        CopyOption[] copyOptionArr3 = new CopyOption[1];
                        StandardCopyOption replaceExisting3 = StandardCopyOption.REPLACE_EXISTING;
                        copyOptionArr3[0] = replaceExisting3;
                        Files.copy(resourceAsStream3, (Path)obj9, copyOptionArr3);
                    } else {
                        ((Logger)state356).debug("Missing 32-bit name shield: {}", "/veylance/unhook/nxhide32.dll");
                    }
                }

                String obj10 = String.valueOf(state362);
                String str6 = String.valueOf(state363);
                long l = ProcessHandle.current().pid();
                String str7 = String.valueOf(state364);
                String str8 = String.valueOf(state365);
                String str9 = String.valueOf(state366);
                String lpParameters = ("" + ("\"") + obj10 + ("\" \"") + str6 + ("\" ") + l + (" \"") + str7 + ("\" \"") + str8 + ("\" \"") + str9 + ("\""));
                SHELLEXECUTEINFO shellexecuteinfo = new SHELLEXECUTEINFO();
                shellexecuteinfo.fMask = 1088;
                shellexecuteinfo.lpVerb = "runas";
                String lpFile = ((Path)state359).toString();
                shellexecuteinfo.lpFile = lpFile;
                shellexecuteinfo.lpParameters = lpParameters;
                shellexecuteinfo.nShow = 0;
                if (!Shell32.INSTANCE.ShellExecuteEx(shellexecuteinfo) || shellexecuteinfo.hProcess == null) {
                    int lastError = Native.getLastError();
                    String str10;
                    if (lastError == 1223) {
                        str10 = "запрос прав администратора отклонён";
                    } else {
                        str10 = ("не удалось запросить права администратора (код " + lastError + ")");
                    }

                    throw Exceptions.rethrow(new IOException(str10));
                }

                try {
                    Kernel32 instance = Kernel32.INSTANCE;
                    HANDLE hProcess = shellexecuteinfo.hProcess;
                    Optional opt = ProcessHandle.of(instance.GetProcessId(hProcess));
                    Supplier supplier = resolveSupplier65();
                    Object obj11 = opt.orElseThrow(supplier);
                    ProcessHandle processHandle = (ProcessHandle)obj11;
                    state357 = processHandle;
                } catch (Throwable failure7) {
                    Kernel32 instance2 = Kernel32.INSTANCE;
                    HANDLE hProcess2 = shellexecuteinfo.hProcess;
                    instance2.CloseHandle(hProcess2);
                    throw Exceptions.rethrow(failure7);
                }

                Kernel32 instance3 = Kernel32.INSTANCE;
                HANDLE hProcess3 = shellexecuteinfo.hProcess;
                instance3.CloseHandle(hProcess3);
                long l2 = System.nanoTime();
                long l3 = stamp280;
                long l4 = l2 + l3;

                while (Long.compare(System.nanoTime(), l4) < 0) {
                    Object obj12 = state362;
                    LinkOption[] linkOptionArr = new LinkOption[0];
                    if (Files.isRegularFile((Path)obj12, linkOptionArr)) {
                        Object obj13 = state362;
                        Charset usAscii = StandardCharsets.US_ASCII;
                        String str11 = Files.readString((Path)obj13, usAscii).strip();
                        if (str11.equals("READY 0") && ((ProcessHandle)state357).isAlive()) {
                            if (!enabled275) {
                                Runtime runtime = Runtime.getRuntime();
                                Runnable task = resolveRunnable100();
                                Thread thread = new Thread(task, "endpoint-block-stop");
                                runtime.addShutdownHook(thread);
                                enabled275 = true;
                            }

                            return true;
                        }

                        if (str11.startsWith("PARENT ")
                            || str11.startsWith("ENGINE ")
                            || str11.startsWith("UUID ")
                            || str11.startsWith("SUBLAYER ")
                            || str11.startsWith("FILTER ")) {
                            ((Logger)state356).warn("Endpoint blocker did not start: {}", str11);
                            String str12 = ("помощник сообщил " + str11);
                            state368 = str12;
                            break;
                        }
                    }

                    if (!((ProcessHandle)state357).isAlive()) {
                        state368 = "помощник завершился сразу после запуска (проверьте, не удалил ли его антивирус)";
                        break;
                    }

                    Thread.sleep(100L);
                }

                if (((String)state368).isEmpty()) {
                    state368 = "помощник не ответил READY за 60 секунд";
                }

                Object obj14 = state356;
                Object obj15 = state368;
                ((Logger)obj14).warn("Endpoint blocker startup did not complete: {}", obj15);
            } catch (Throwable failure8) {
                if (!(failure8 instanceof InterruptedException) && !(failure8 instanceof RuntimeException) && !(failure8 instanceof IOException)) {
                    throw Exceptions.rethrow(failure8);
                }

                Exception obj16 = (Exception)failure8;
                boolean flag = obj16 instanceof InterruptedException;
                if (flag) {
                    Thread.currentThread().interrupt();
                }

                if (((String)state368).isEmpty()) {
                    String message = obj16.getMessage();
                    String str13;
                    if (message == null) {
                        str13 = obj16.getClass().getSimpleName();
                    } else {
                        str13 = obj16.getMessage();
                    }

                    state368 = str13;
                }

                ((Logger)state356).warn("Unable to start endpoint blocker", obj16);
            }

            stopImpl();
            return false;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean stopImpl() {
        try {
            boolean obj = true;
            boolean flag = true;
            if (state364 != null) {
                try {
                    Files.deleteIfExists((Path)state364);
                } catch (Throwable failure) {
                    if (!(failure instanceof IOException ioEx2)) {
                        throw Exceptions.rethrow(failure);
                    }

                    ((Logger)state356).debug("Unable to clear drive gate before stop", ioEx2);
                }
            }

            if (state363 != null) {
                try {
                    Object obj2 = state363;
                    FileAttribute[] fileAttributeArr = new FileAttribute[0];
                    Files.createFile((Path)obj2, fileAttributeArr);
                } catch (Throwable failure2) {
                    if (!(failure2 instanceof FileAlreadyExistsException var10x)) {
                        if (!(failure2 instanceof IOException ioEx)) {
                            throw Exceptions.rethrow(failure2);
                        }

                        ((Logger)state356).warn("Unable to signal endpoint blocker", ioEx);
                        obj = false;
                        flag = false;
                    }
                }
            }

            if (state357 != null) {
                try {
                    CompletableFuture obj3 = ((ProcessHandle)state357).onExit();
                    TimeUnit seconds = TimeUnit.SECONDS;
                    obj3.get(5L, seconds);
                } catch (Throwable failure3) {
                    if (failure3 instanceof InterruptedException interruptedException) {
                        Thread.currentThread().interrupt();
                        obj = false;
                        flag = false;
                    } else {
                        if (!(failure3 instanceof TimeoutException) && !(failure3 instanceof ExecutionException)) {
                            throw Exceptions.rethrow(failure3);
                        }

                        Exception obj4 = (Exception)failure3;
                        obj = false;
                        flag = false;
                    }
                }
            }

            if (flag) {
                execStep886();
            }

            return obj;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean runStep234() {
        if (state357 == null) {
            return false;
        }

        if (!((ProcessHandle)state357).isAlive()) {
            return false;
        }

        if (state362 == null) {
            return false;
        }

        Object obj = state362;
        LinkOption[] linkOptionArr = new LinkOption[0];
        return Files.isRegularFile((Path)obj, linkOptionArr);
    }

    public static boolean runStep228(Object obj) {
        try {
            try {
                Object obj2 = obj;
                long l = System.nanoTime();
                long l2 = stamp281;
                long l3 = l + l2;

                while (Long.compare(System.nanoTime(), l3) < 0) {
                    Object obj3 = state365;
                    LinkOption[] linkOptionArr = new LinkOption[0];
                    if (Files.isRegularFile((Path)obj3, linkOptionArr)) {
                        try {
                            Object obj4 = state365;
                            Charset usAscii = StandardCharsets.US_ASCII;
                            String str = Files.readString((Path)obj4, usAscii).strip();
                            if (((String)obj2).equals(str)) {
                                return true;
                            }
                        } catch (Throwable failure) {
                            if (!(failure instanceof IOException var11x)) {
                                throw Exceptions.rethrow(failure);
                            }
                        }
                    }

                    if (state357 == null || !((ProcessHandle)state357).isAlive()) {
                        return false;
                    }

                    Thread.sleep(15L);
                }

                return false;
            } catch (Throwable failure2) {
                throw Exceptions.rethrow(failure2);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep886() {
        try {
            state357 = null;
            if (state358 != null) {
                Path[] obj = new Path[8];
                Object obj2 = state362;
                obj[0] = (Path)(obj2);
                Object obj3 = state363;
                obj[1] = (Path)(obj3);
                Object obj4 = state364;
                obj[2] = (Path)(obj4);
                Object obj5 = state365;
                obj[3] = (Path)(obj5);
                Object obj6 = state366;
                obj[4] = (Path)(obj6);
                Object obj7 = state359;
                obj[5] = (Path)(obj7);
                Object obj8 = state360;
                obj[6] = (Path)(obj8);
                Object obj9 = state361;
                obj[7] = (Path)(obj9);
                int length = Array.getLength(obj);

                for (int i = 0; i < length; i++) {
                    Object obj10 = obj[i];
                    if (obj10 != null) {
                        try {
                            Files.deleteIfExists((Path)obj10);
                        } catch (Throwable failure) {
                            if (!(failure instanceof IOException ioEx3)) {
                                throw Exceptions.rethrow(failure);
                            }

                            ((Logger)state356).debug("Unable to remove endpoint helper file {}", obj10, ioEx3);
                        }

                        try {
                            String obj11 = ((String.valueOf(((Path)obj10).getFileName())) + ".out");
                            Files.deleteIfExists(((Path)obj10).resolveSibling(obj11));
                        } catch (Throwable failure2) {
                            if (!(failure2 instanceof IOException ioEx)) {
                                throw Exceptions.rethrow(failure2);
                            }
                        }

                        try {
                            String obj12 = ((String.valueOf(((Path)obj10).getFileName())) + ".pending");
                            Files.deleteIfExists(((Path)obj10).resolveSibling(obj12));
                        } catch (Throwable failure3) {
                            if (!(failure3 instanceof IOException var22x)) {
                                throw Exceptions.rethrow(failure3);
                            }
                        }
                    }
                }

                try {
                    Files.deleteIfExists((Path)state358);
                } catch (Throwable failure4) {
                    if (!(failure4 instanceof IOException ioEx2)) {
                        throw Exceptions.rethrow(failure4);
                    }

                    ((Logger)state356).debug("Unable to remove endpoint helper folder", ioEx2);
                }
            }

            state358 = null;
            state359 = null;
            state360 = null;
            state361 = null;
            state362 = null;
            state363 = null;
            state364 = null;
            state365 = null;
            state366 = null;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static IOException readValue235() {
        return lmb_start_0();
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/unhook/endpoint");
        state356 = logger;
        long l = TimeUnit.SECONDS.toNanos(60L);
        stamp280 = l;
        long l2 = TimeUnit.SECONDS.toNanos(3L);
        stamp281 = l2;
        Object obj = new Object();
        state367 = obj;
    }

}
