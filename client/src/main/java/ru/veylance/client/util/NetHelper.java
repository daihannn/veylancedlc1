package ru.veylance.client.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NetHelper {
    private static final Object state411;
    private static final String label381 = "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Internet Settings";
    private static final String[] labelArray54;
    private static final Object state412;
    private static final Object state413;
    private static Object state414;
    private static Object state415;
    private static ClientSupportRegistryValue[] registryValueArray;
    private static volatile boolean enabled284;
    private static boolean enabled285;
    private static Object state416 = "DIRECT";

    private NetHelper() {
    }

    public static synchronized boolean start() {
        return startImpl();
    }

    public static synchronized void stop() {
        stopImpl();
    }

    private static void accept() {
        try {
            while (enabled284) {
                try {
                    Socket obj = ((ServerSocket)state414).accept();
                    ((List)state412).add(obj);
                    Runnable task = resolveRunnable17(obj);
                    Thread thread = new Thread(task, "veylance-site-tunnel");
                    thread.setDaemon(true);
                    thread.start();
                } catch (Throwable failure) {
                    if (!(failure instanceof IOException ioEx)) {
                        throw Exceptions.rethrow(failure);
                    }

                    if (enabled284) {
                        ((Logger)state411).warn("Site proxy accept failed", ioEx);
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
        }

    private static void lmb_serve_0(InputStream var0_arg, Socket var1_arg, ClientSupportLimiter var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = resolveObject566(obj2);
        execStep621(obj, obj4, obj3);
        }

    private static void lmb_accept_0(Socket var0_arg) {
        Object obj = var0_arg;
        execStep811(obj);
        }

    private static Runnable resolveRunnable213() {
        return ((Runnable)(() -> { NetHelper.writeValue228(); }));
    }

    private static Runnable resolveRunnable255() {
        return ((Runnable)(() -> { NetHelper.stop(); }));
    }

    private static Runnable resolveRunnable17(Socket socket) {
        return makeReturn132(socket);
    }

    private static Runnable resolveRunnable143(InputStream inputStream, Socket socket, ClientSupportLimiter limiter) {
        return makeReturn133(inputStream, socket, limiter);
    }

    private static String buildText122(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    public static boolean startImpl() {
        try {
            if (enabled284) {
                return true;
            }

            try {
                InetAddress byName = InetAddress.getByName("127.0.0.1");
                ServerSocket serverSocket = new ServerSocket(0, 32, byName);
                state414 = serverSocket;
                int length = Array.getLength(labelArray54);
                ClientSupportRegistryValue[] registryValueArr = new ClientSupportRegistryValue[length];
                int i = 0;

                while (true) {
                    int length2 = Array.getLength(labelArray54);
                    if (i >= length2) {
                        if (registryValueArr[2] != null && !((String)ClientSupportRegistryValue.valueImpl(registryValueArr[2])).isBlank()) {
                            ((Logger)state411).warn("Existing proxy auto-configuration is active; site proxy cannot replace it safely");
                            ((ServerSocket)state414).close();
                            state414 = null;
                            return false;
                        }

                        state416 = "DIRECT";
                        if (registryValueArr[0] != null
                            && !((String)ClientSupportRegistryValue.valueImpl(registryValueArr[0])).equals("0x0")
                            && !((String)ClientSupportRegistryValue.valueImpl(registryValueArr[0])).equals("0")) {
                            Object obj2 = registryValueArr[1];
                            Object obj3;
                            if (obj2 == null) {
                                obj3 = "";
                            } else {
                                obj3 = ClientSupportRegistryValue.valueImpl(registryValueArr[1]);
                            }

                            if (!((String)obj3).matches("[A-Za-z0-9.\\-]+:[0-9]{1,5}")) {
                                ((Logger)state411).warn("Existing proxy format cannot be preserved by site proxy");
                                ((ServerSocket)state414).close();
                                state414 = null;
                                return false;
                            }

                            String obj4 = ("PROXY " + obj3);
                            state416 = obj4;
                        }

                        int localPort = ((ServerSocket)state414).getLocalPort();
                        String str = ("http://127.0.0.1:" + localPort + "/proxy.pac");
                        if (evalCheck397("AutoConfigURL", "REG_SZ", str) && evalCheck397("ProxyEnable", "REG_DWORD", "0")) {
                            registryValueArray = registryValueArr;
                            ClientSupportLimiter.resetImpl(state413);
                            enabled284 = true;
                            Runnable task = resolveRunnable213();
                            Thread thread = new Thread(task, "veylance-site-proxy");
                            state415 = thread;
                            ((Thread)state415).setDaemon(true);
                            ((Thread)state415).start();
                            if (!enabled285) {
                                Runtime runtime = Runtime.getRuntime();
                                Runnable task2 = resolveRunnable255();
                                Thread thread2 = new Thread(task2, "veylance-proxy-restore");
                                runtime.addShutdownHook(thread2);
                                enabled285 = true;
                            }

                            return true;
                        } else {
                            execStep931(registryValueArr);
                            ((ServerSocket)state414).close();
                            state414 = null;
                            return false;
                        }
                    }

                    Object obj = resolveObject177(labelArray54[i]);
                    registryValueArr[i] = (ClientSupportRegistryValue)(obj);
                    i++;
                }
            } catch (Throwable failure) {
                if (failure instanceof IOException ioEx) {
                    ((Logger)state411).warn("Unable to start site proxy", ioEx);
                    if (state414 != null) {
                        try {
                            ((ServerSocket)state414).close();
                        } catch (Throwable failure2) {
                            if (!(failure2 instanceof IOException registryValueArr)) {
                                throw Exceptions.rethrow(failure2);
                            }
                        }
                    }

                    state414 = null;
                    return false;
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void stopImpl() {
        try {
            if (enabled284) {
                enabled284 = false;
                ClientSupportLimiter.wakeImpl(state413);
                execStep931(registryValueArray);
                registryValueArray = (ClientSupportRegistryValue[])null;

                try {
                    ((ServerSocket)state414).close();
                } catch (Throwable failure) {
                    if (!(failure instanceof IOException ioEx2)) {
                        throw Exceptions.rethrow(failure);
                    }
                }

                state414 = null;

                for (Object ioEx2 : (List)state412) {
                    Socket obj = (Socket)ioEx2;

                    try {
                        obj.close();
                    } catch (Throwable failure2) {
                        if (!(failure2 instanceof IOException ioEx)) {
                            throw Exceptions.rethrow(failure2);
                        }
                    }
                }

                ((List)state412).clear();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean readValue1003() {
        return enabled284;
    }

    public static Object resolveObject177(Object obj) {
        try {
            try {
                Object obj2 = obj;
                String[] strings = new String[]{"reg.exe", "query", "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Internet Settings", "/v", null};
                strings[4] = (String)(obj);
                Process process = new ProcessBuilder(strings).start();
                byte[] bytes = process.getInputStream().readAllBytes();
                Charset utf8 = StandardCharsets.UTF_8;
                String str = buildText122(bytes, utf8);

                try {
                    if (process.waitFor() != 0) {
                        return null;
                    }
                } catch (Throwable failure) {
                    if (failure instanceof InterruptedException interruptedException) {
                        Thread.currentThread().interrupt();
                        throw Exceptions.rethrow(new IOException(interruptedException));
                    }

                    throw Exceptions.rethrow(failure);
                }

                String[] obj3 = str.split("\\R");
                int length = Array.getLength(obj3);

                for (int i = 0; i < length; i++) {
                    String[] obj4 = obj3[i].strip().split("\\s+", 3);
                    if (Array.getLength(obj4) == 3 && obj4[0].equalsIgnoreCase((String)obj2)) {
                        Object obj5 = obj4[1];
                        Object obj6 = obj4[2];
                        return new ClientSupportRegistryValue((String)obj5, (String)obj6);
                    }
                }

                return null;
            } catch (Throwable failure2) {
                throw Exceptions.rethrow(failure2);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep621(Object obj, Object obj2, Object obj3) {
        try {
            Object obj4 = obj;
            Object obj5 = obj2;
            Object obj6 = obj3;
            byte[] bytes = new byte[1024];

            try {
                while (enabled284) {
                    int obj7 = ((InputStream)obj4).read(bytes);
                    if (obj7 < 0) {
                        break;
                    }

                    if (obj6 != null) {
                        ClientSupportLimiter.execStep419(obj6, obj7);
                    }

                    if (!enabled284) {
                        break;
                    }

                    ((OutputStream)obj5).write(bytes, 0, obj7);
                    ((OutputStream)obj5).flush();
                }
            } catch (Throwable failure) {
                if (failure instanceof InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                } else if (!(failure instanceof IOException interruptedException)) {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject566(Object obj) {
        try {
            Object obj2 = obj;

            try {
                return ((Socket)obj2).getOutputStream();
            } catch (Throwable failure) {
                if (failure instanceof IOException ioEx) {
                    return OutputStream.nullOutputStream();
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep811(Object obj) {
        try {
            try {
                Object obj2 = obj;
                Socket socket2 = null;

                label349: {
                    label373: {
                        label374: {
                            label375: {
                                label353: {
                                    label376: {
                                        try {
                                            try {
                                                Object obj3 = obj2;

                                                label333: {
                                                    label332: {
                                                        label331: {
                                                            label330: {
                                                                try {
                                                                    ((Socket)obj2).setSoTimeout(15000);
                                                                    InputStream inputStream = ((Socket)obj2).getInputStream();
                                                                    OutputStream outputStream = ((Socket)obj2).getOutputStream();
                                                                    Object obj4 = resolveObject482(inputStream);
                                                                    if (obj4 == null) {
                                                                        break label332;
                                                                    }

                                                                    StringBuilder stringBuilder = new StringBuilder();

                                                                    boolean flag;
                                                                    do {
                                                                        Object obj5 = resolveObject482(inputStream);
                                                                        if (obj5 != null && !((String)obj5).isEmpty()) {
                                                                            stringBuilder.append((String)obj5).append("\r\n");
                                                                        }

                                                                        if (obj5 == null) {
                                                                            break;
                                                                        }

                                                                        flag = ((String)obj5).isEmpty();
                                                                    } while (!flag);

                                                                    if (((String)obj4).startsWith("GET /proxy.pac ")) {
                                                                        int localPort = ((ServerSocket)state414).getLocalPort();
                                                                        Object obj6 = state416;
                                                                        String str = ("function FindProxyForURL(url, host) { host = host.toLowerCase(); if (host == 'funpay.com' || dnsDomainIs(host, '.funpay.com')) return 'PROXY 127.0.0.1:" + localPort + "'; return '" + obj6 + "'; }");
                                                                        Charset usAscii = StandardCharsets.US_ASCII;
                                                                        byte[] bytes = str.getBytes(usAscii);
                                                                        int length = Array.getLength(bytes);
                                                                        String str2 = ("HTTP/1.1 200 OK\r\nContent-Type: application/x-ns-proxy-autoconfig\r\nContent-Length: " + length + "\r\nConnection: close\r\n\r\n");
                                                                        Charset usAscii2 = StandardCharsets.US_ASCII;
                                                                        byte[] bytes2 = str2.getBytes(usAscii2);
                                                                        outputStream.write(bytes2);
                                                                        outputStream.write(bytes);
                                                                        break label331;
                                                                    }

                                                                    String[] obj7 = ((String)obj4).split(" ", 3);
                                                                    if (Array.getLength(obj7) < 2) {
                                                                        break label330;
                                                                    }

                                                                    Object obj8 = obj7[1];
                                                                    Object obj9 = obj7[0];
                                                                    if (!"CONNECT".equals(obj9)) {
                                                                        try {
                                                                            obj8 = URI.create(obj7[1]).getAuthority();
                                                                        } catch (RuntimeException runtimeException) {
                                                                        }
                                                                    }

                                                                    if (obj8 == null) {
                                                                        break label333;
                                                                    }

                                                                    int obj10 = ((String)obj8).lastIndexOf(58);
                                                                    Object obj11;
                                                                    if (obj10 < 0) {
                                                                        obj11 = obj8;
                                                                    } else {
                                                                        obj11 = ((String)obj8).substring(0, obj10);
                                                                    }

                                                                    Locale root = Locale.ROOT;
                                                                    String str3 = ((String)obj11).toLowerCase(root);
                                                                    Object obj12 = obj7[0];
                                                                    boolean flag2 = "CONNECT".equals(obj12);
                                                                    int i;
                                                                    if (obj10 < 0) {
                                                                        if (flag2) {
                                                                            i = 443;
                                                                        } else {
                                                                            i = 80;
                                                                        }
                                                                    } else {
                                                                        int obj13 = obj10 + 1;
                                                                        i = Integer.parseInt(((String)obj8).substring(obj13));
                                                                    }

                                                                    Object obj14;
                                                                    if (!str3.equals("funpay.com") && !str3.endsWith(".funpay.com")) {
                                                                        obj14 = null;
                                                                    } else {
                                                                        obj14 = state413;
                                                                    }

                                                                    Socket socket = new Socket(str3, i);
                                                                    socket2 = socket;
                                                                    socket.setSoTimeout(0);
                                                                    ((Socket)obj2).setSoTimeout(0);
                                                                    ((List)state412).add(socket);
                                                                    if (flag2) {
                                                                        Charset usAscii3 = StandardCharsets.US_ASCII;
                                                                        byte[] bytes3 = "HTTP/1.1 200 Connection Established\r\n\r\n".getBytes(usAscii3);
                                                                        outputStream.write(bytes3);
                                                                    } else {
                                                                        URI obj15 = URI.create(obj7[1]);
                                                                        boolean empty = obj15.getRawPath().isEmpty();
                                                                        String str4;
                                                                        if (empty) {
                                                                            str4 = "/";
                                                                        } else {
                                                                            str4 = obj15.getRawPath();
                                                                        }

                                                                        if (obj15.getRawQuery() != null) {
                                                                            String rawQuery = obj15.getRawQuery();
                                                                            str4 = (str4 + "?" + rawQuery);
                                                                        }

                                                                        Object obj16 = obj7[0];
                                                                        Object obj17 = obj7[2];
                                                                        String str5 = String.valueOf(stringBuilder);
                                                                        String str6 = (obj16 + " " + str4 + " " + obj17 + "\r\n" + str5 + "Connection: close\r\n\r\n");
                                                                        Charset iso88591 = StandardCharsets.ISO_8859_1;
                                                                        byte[] bytes4 = str6.getBytes(iso88591);
                                                                        if (obj14 != null) {
                                                                            int length2 = Array.getLength(bytes4);
                                                                            ClientSupportLimiter.execStep419(obj14, length2);
                                                                        }

                                                                        socket.getOutputStream().write(bytes4);
                                                                    }

                                                                    Runnable obj18 = resolveRunnable143(inputStream, socket, (ClientSupportLimiter)obj14);
                                                                    Thread thread = new Thread(obj18, "veylance-site-upload");
                                                                    thread.setDaemon(true);
                                                                    thread.start();
                                                                    execStep621(socket.getInputStream(), outputStream, obj14);
                                                                } catch (Throwable failure2) {
                                                                    if (obj2 != null) {
                                                                        try {
                                                                            ((Socket)obj3).close();
                                                                        } catch (Throwable failure3) {
                                                                            failure2.addSuppressed(failure3);
                                                                        }
                                                                    }

                                                                    throw Exceptions.rethrow(failure2);
                                                                }

                                                                if (obj2 != null) {
                                                                    ((Socket)obj2).close();
                                                                }
                                                                break label376;
                                                            }

                                                            if (obj2 != null) {
                                                                ((Socket)obj2).close();
                                                            }
                                                            break label353;
                                                        }

                                                        if (obj2 != null) {
                                                            ((Socket)obj2).close();
                                                        }
                                                        break label375;
                                                    }

                                                    if (obj2 != null) {
                                                        ((Socket)obj2).close();
                                                    }
                                                    break label374;
                                                }

                                                if (obj2 != null) {
                                                    ((Socket)obj2).close();
                                                }
                                            } catch (Throwable failure4) {
                                                if (failure4 instanceof InterruptedException interruptedException) {
                                                    Thread.currentThread().interrupt();
                                                    break label349;
                                                }

                                                if (!(failure4 instanceof RuntimeException) && !(failure4 instanceof IOException)) {
                                                    throw Exceptions.rethrow(failure4);
                                                }

                                                Exception obj19 = (Exception)failure4;
                                                break label373;
                                            }
                                        } catch (Throwable failure5) {
                                            ((List)state412).remove(obj);
                                            if (socket2 != null) {
                                                ((List)state412).remove(socket2);

                                                try {
                                                    socket2.close();
                                                } catch (Throwable failure6) {
                                                    if (!(failure6 instanceof IOException failure3)) {
                                                        throw Exceptions.rethrow(failure6);
                                                    }
                                                }
                                            }

                                            throw Exceptions.rethrow(failure5);
                                        }

                                        ((List)state412).remove(obj);
                                        if (socket2 != null) {
                                            ((List)state412).remove(socket2);

                                            try {
                                                socket2.close();
                                            } catch (Throwable failure10) {
                                                if (!(failure10 instanceof IOException ioEx3)) {
                                                    throw Exceptions.rethrow(failure10);
                                                }
                                            }
                                        }

                                        return;
                                    }

                                    ((List)state412).remove(obj);
                                    if (socket2 != null) {
                                        ((List)state412).remove(socket2);

                                        try {
                                            socket2.close();
                                        } catch (Throwable failure8) {
                                            if (!(failure8 instanceof IOException ioEx2)) {
                                                throw Exceptions.rethrow(failure8);
                                            }
                                        }

                                        return;
                                    }

                                    return;
                                }

                                ((List)state412).remove(obj);
                                if (socket2 != null) {
                                    ((List)state412).remove(socket2);

                                    try {
                                        socket2.close();
                                    } catch (Throwable failure11) {
                                        if (!(failure11 instanceof IOException ioEx4)) {
                                            throw Exceptions.rethrow(failure11);
                                        }
                                    }
                                }

                                return;
                            }

                            ((List)state412).remove(obj);
                            if (socket2 != null) {
                                ((List)state412).remove(socket2);

                                try {
                                    socket2.close();
                                } catch (Throwable failure12) {
                                    if (!(failure12 instanceof IOException ioEx5)) {
                                        throw Exceptions.rethrow(failure12);
                                    }
                                }
                            }

                            return;
                        }

                        ((List)state412).remove(obj);
                        if (socket2 != null) {
                            ((List)state412).remove(socket2);

                            try {
                                socket2.close();
                            } catch (Throwable failure13) {
                                if (!(failure13 instanceof IOException ioEx6)) {
                                    throw Exceptions.rethrow(failure13);
                                }
                            }
                        }

                        return;
                    }

                    ((List)state412).remove(obj);
                    if (socket2 != null) {
                        ((List)state412).remove(socket2);

                        try {
                            socket2.close();
                        } catch (Throwable failure9) {
                            if (!(failure9 instanceof IOException ioEx)) {
                                throw Exceptions.rethrow(failure9);
                            }
                        }

                        return;
                    }

                    return;
                }

                ((List)state412).remove(obj);
                if (socket2 != null) {
                    ((List)state412).remove(socket2);

                    try {
                        socket2.close();
                    } catch (Throwable failure7) {
                        if (!(failure7 instanceof IOException ioEx7)) {
                            throw Exceptions.rethrow(failure7);
                        }
                    }
                }
            } catch (Throwable failure14) {
                throw Exceptions.rethrow(failure14);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static boolean evalCheck397(Object obj, Object obj2, Object obj3) {
        try {
            try {
                String[] obj4 = new String[10];
                obj4[0] = "reg.exe";
                obj4[1] = "add";
                obj4[2] = "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Internet Settings";
                obj4[3] = "/v";
                obj4[4] = (String)(obj);
                obj4[5] = "/t";
                obj4[6] = (String)(obj2);
                obj4[7] = "/d";
                obj4[8] = (String)(obj3);
                obj4[9] = "/f";
                Process process = new ProcessBuilder(obj4).start();

                try {
                    int obj5 = process.waitFor();
                    return obj5 == 0;
                } catch (Throwable failure) {
                    if (failure instanceof InterruptedException interruptedException) {
                        Thread.currentThread().interrupt();
                        throw Exceptions.rethrow(new IOException(interruptedException));
                    } else {
                        throw Exceptions.rethrow(failure);
                    }
                }
            } catch (Throwable failure2) {
                throw Exceptions.rethrow(failure2);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static void execStep931(Object obj) {
        try {
            Object obj2 = obj;
            if (obj != null) {
                int obj3 = 0;

                while (true) {
                    int length = Array.getLength(labelArray54);
                    if (obj3 >= length) {
                        return;
                    }

                    try {
                        if (((Object[])obj2)[obj3] != null) {
                            Object obj4 = labelArray54[obj3];
                            Object typeResult = ClientSupportRegistryValue.typeImpl(((Object[])obj2)[obj3]);
                            Object RegistryValueValue = ClientSupportRegistryValue.valueImpl(((Object[])obj2)[obj3]);
                            evalCheck397(obj4, typeResult, RegistryValueValue);
                        } else {
                            String[] obj5 = new String[]{
                                "reg.exe", "delete", "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Internet Settings", "/v", null, null
                            };
                            Object obj6 = labelArray54[obj3];
                            obj5[4] = (String)(obj6);
                            obj5[5] = "/f";
                            new ProcessBuilder(obj5).start().waitFor();
                        }
                    } catch (Throwable failure) {
                        if (!(failure instanceof InterruptedException) && !(failure instanceof IOException)) {
                            throw Exceptions.rethrow(failure);
                        }

                        Exception obj9 = (Exception)failure;
                        Object obj7 = state411;
                        Object obj8 = labelArray54[obj3];
                        ((Logger)obj7).warn("Unable to restore proxy setting {}", obj8, obj9);
                    }

                    obj3++;
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object resolveObject482(Object obj) {
        try {
            try {
                Object obj2 = obj;
                StringBuilder stringBuilder = new StringBuilder();

                while (true) {
                    int obj3 = ((InputStream)obj2).read();
                    if (obj3 < 0) {
                        return null;
                    }

                    if (obj3 == 10) {
                        return stringBuilder.toString().replace("\r", "");
                    }

                    if (stringBuilder.length() >= 8192) {
                        throw Exceptions.rethrow(new IOException("Proxy header too long"));
                    }

                    char obj4 = (char)obj3;
                    stringBuilder.append(obj4);
                }
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Runnable makeReturn132(Socket socket) {
        return () -> { NetHelper.writeValue229(socket); };
    }

    public static Runnable makeReturn133(InputStream inputStream, Socket socket, ClientSupportLimiter limiter) {
        return () -> { NetHelper.writeValue230(inputStream, socket, limiter); };
    }

    public static void writeValue228() {
        accept();
    }

    public static void writeValue229(Socket socket) {
        lmb_accept_0(socket);
    }

    public static void writeValue230(InputStream inputStream, Socket socket, ClientSupportLimiter limiter) {
        lmb_serve_0(inputStream, socket, limiter);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/unhook/site-proxy");
        state411 = logger;
        String[] strings = new String[]{"ProxyEnable", "ProxyServer", "AutoConfigURL"};
        labelArray54 = strings;
        CopyOnWriteArrayList copyOnWriteArrayList = new CopyOnWriteArrayList();
        state412 = copyOnWriteArrayList;
        ClientSupportLimiter limiter = new ClientSupportLimiter();
        state413 = limiter;
    }
}
