package ru.veylance.client.account;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Array;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class ProxyConnectivityTest {
    private static final String TEST_HOST = "api.ipify.org";

    private ProxyConnectivityTest() {
    }

    public static CompletableFuture test(ProxyManager.Proxy proxy_arg) {
        Object proxy = proxy_arg;
        return (CompletableFuture)(CompletableFuture.supplyAsync(testSupplier((ProxyManager.Proxy)proxy)));
        }

    private static ProxyConnectivityTest.Result lmb_test_0(ProxyManager.Proxy proxy_arg) {
        Object proxy = proxy_arg;
        Object obj = proxy;
        long l = System.nanoTime();

        try {

            try (Socket socket = new Socket()) {
                Object hostResult = ProxyManager.Proxy.hostImpl(obj);
                int portResult = ProxyManager.Proxy.portImpl(obj);
                InetSocketAddress inetSocketAddress = new InetSocketAddress((String)hostResult, portResult);
                socket.connect(inetSocketAddress, 8000);
                socket.setSoTimeout(8000);
                InputStream inputStream = socket.getInputStream();
                OutputStream outputStream = socket.getOutputStream();
                ProxyHandshake proxyHandshake = new ProxyHandshake((ProxyManager.Proxy)obj, "api.ipify.org", 80);
                Object startResult = ProxyHandshake.startImpl(proxyHandshake);
                outputStream.write((byte[])startResult);
                outputStream.flush();
                byte[] bytes2 = new byte[16384];
                int i = 0;
                boolean flag = false;

                while (!flag) {
                    Object stepResult = ProxyHandshake.stepImpl(proxyHandshake, bytes2, i);
                    ProxyHandshake.Step more = ProxyHandshake.Step.MORE;
                    if (stepResult == more) {
                        int obj2 = Array.getLength(bytes2) - i;
                        int i2 = inputStream.read(bytes2, i, obj2);
                        if (i2 < 0) {
                            throw Exceptions.rethrow(new IOException("прокси закрыл соединение"));
                        }

                        i += i2;
                    } else {
                        int consumedResult = ProxyHandshake.Step.consumedImpl(stepResult);
                        int consumedResult2 = ProxyHandshake.Step.consumedImpl(stepResult);
                        int i3 = i - consumedResult2;
                        System.arraycopy(bytes2, consumedResult, bytes2, 0, i3);
                        int consumedResult3 = ProxyHandshake.Step.consumedImpl(stepResult);
                        i -= consumedResult3;
                        if (ProxyHandshake.Step.sendImpl(stepResult) != null) {
                            Object sendResult = ProxyHandshake.Step.sendImpl(stepResult);
                            outputStream.write((byte[])sendResult);
                            outputStream.flush();
                        }

                        flag = ProxyHandshake.Step.doneImpl(stepResult);
                    }
                }

                long obj3 = (System.nanoTime() - l) / 1000000L;
                Charset iso88591 = StandardCharsets.ISO_8859_1;
                byte[] bytes = "GET / HTTP/1.1\r\nHost: api.ipify.org\r\nConnection: close\r\nUser-Agent: Veylance\r\n\r\n".getBytes(iso88591);
                outputStream.write(bytes);
                outputStream.flush();
                byte[] bytes3 = inputStream.readAllBytes();
                int length = Array.getLength(bytes3);
                int i4 = i + length;
                byte[] bytes4 = Arrays.copyOf(bytes2, i4);
                int length2 = Array.getLength(bytes3);
                System.arraycopy(bytes3, 0, bytes4, i, length2);
                Charset iso885912 = StandardCharsets.ISO_8859_1;
                String str = decodeResponse(bytes4, iso885912);
                int i5 = str.indexOf("\r\n\r\n");
                String str2;
                if (i5 < 0) {
                    str2 = "";
                } else {
                    int obj4 = i5 + 4;
                    str2 = str.substring(obj4).strip();
                }

                if ((str.startsWith("HTTP/1.1 200") || str.startsWith("HTTP/1.0 200")) && !str2.isEmpty() && str2.length() <= 64) {
                    String obj5 = ("Работает, IP " + str2);
                    return (ProxyConnectivityTest.Result)(new ProxyConnectivityTest.Result(true, obj5, obj3));
                } else {
                    return (ProxyConnectivityTest.Result)(new ProxyConnectivityTest.Result(true, "Работает", obj3));
                }
            }
        } catch (Throwable failure3) {
            if (failure3 instanceof UnknownHostException unknownHostException) {
                return (ProxyConnectivityTest.Result)(new ProxyConnectivityTest.Result(false, "Адрес прокси не найден", -1L));
            } else if (failure3 instanceof ConnectException connectException) {
                return (ProxyConnectivityTest.Result)(new ProxyConnectivityTest.Result(false, "Прокси не отвечает на этом порту", -1L));
            } else if (failure3 instanceof SocketTimeoutException socketTimeoutException) {
                return (ProxyConnectivityTest.Result)(new ProxyConnectivityTest.Result(false, "Нет ответа от прокси", -1L));
            } else if (!(failure3 instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure3);
            } else {
                String obj6 = ioEx.getMessage();
                boolean flag2 = false;
                if (obj6 == null || obj6.isBlank()) {
                    obj6 = "Не удалось подключиться";
                }

                return (ProxyConnectivityTest.Result)(new ProxyConnectivityTest.Result(flag2, obj6, -1L));
            }
        }


        }

    private static Supplier<ProxyConnectivityTest.Result> testSupplier(ProxyManager.Proxy proxy) {
        return makeReturn574(proxy);
    }

    private static String decodeResponse(byte[] bytes, Charset charset) {
        return new String(bytes, charset);
    }

    public static Supplier<ProxyConnectivityTest.Result> makeReturn574(ProxyManager.Proxy proxy) {
        return () -> ProxyConnectivityTest.readValue29(proxy);
    }

    public static ProxyConnectivityTest.Result readValue29(ProxyManager.Proxy proxy) {
        return lmb_test_0(proxy);
    }

    public record Result(boolean ok, String text, long millis) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(recordToString((ProxyConnectivityTest.Result)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return recordHashCode((ProxyConnectivityTest.Result)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public boolean ok() {
            return runStep318(this);
        }

        public String text() {
            return (String)textImpl(this);
        }

        public long millis() {
            return millisImpl(this);
        }

        private static String recordToString(ProxyConnectivityTest.Result result) {
            return RecordSupport.toString(result, ProxyConnectivityTest.Result.class, "ok;text;millis", "1:ok\n1:text\n1:millis");
        }

        private static int recordHashCode(ProxyConnectivityTest.Result result) {
            return RecordSupport.hashCode(result, ProxyConnectivityTest.Result.class, "ok;text;millis", "1:ok\n1:text\n1:millis");
        }

        private static boolean recordEquals(ProxyConnectivityTest.Result result, Object other) {
            return RecordSupport.equals(result, other, ProxyConnectivityTest.Result.class, "ok;text;millis", "1:ok\n1:text\n1:millis");
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((ProxyConnectivityTest.Result)instance, other);
        }

        public static long millisImpl(Object instance) {
            return ((ProxyConnectivityTest.Result)instance).millis;
        }

        public static boolean runStep318(Object obj) {
            return ((ProxyConnectivityTest.Result)obj).ok;
        }

        public static Object textImpl(Object instance) {
            return ((ProxyConnectivityTest.Result)instance).text;
        }

    }
}
