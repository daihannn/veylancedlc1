package ru.veylance.client.account;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Array;
import java.net.InetAddress;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Base64.Encoder;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class ProxyHandshake {
    private final ProxyManager.Proxy proxy;
    private final String destinationHost;
    private final int destinationPort;
    private Object phase;

    public ProxyHandshake(ProxyManager.Proxy proxy, String destinationHost, int destinationPort) {
        this.proxy = proxy;
        this.destinationHost = destinationHost;
        this.destinationPort = destinationPort;
    }

    public byte[] start() throws IOException {
        try {
            return (byte[])startImpl(this);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public ProxyHandshake.Step step(byte[] response, int availableBytes) throws IOException {
        try {
            return (ProxyHandshake.Step)stepImpl(this, response, availableBytes);
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static String decodeResponse(byte[] bytes, int offset, int length, Charset charset) {
        return new String(bytes, offset, length, charset);
    }

    public static Object startImpl(Object instance) throws IOException {
        try {
            try {
                int[] caseByProxyType = ProxyTypeSwitch.CASE_BY_PROXY_TYPE;
                int i = ((ProxyManager.Type)ProxyManager.Proxy.typeImpl(((ProxyHandshake)instance).proxy)).ordinal();
                int i2 = caseByProxyType[i];
                Object obj;
                switch (i2) {
                    case 1:
                        ProxyHandshake.Phase socks5Method = ProxyHandshake.Phase.SOCKS5_METHOD;
                        ((ProxyHandshake)instance).phase = socks5Method;
                        if (ProxyManager.Proxy.hasLoginImpl(((ProxyHandshake)instance).proxy)) {
                            obj = new byte[4];
                            ((byte[])obj)[0] = 5;
                            ((byte[])obj)[1] = 2;
                            ((byte[])obj)[2] = 0;
                            ((byte[])obj)[3] = 2;
                        } else {
                            obj = new byte[3];
                            ((byte[])obj)[0] = 5;
                            ((byte[])obj)[1] = 1;
                            ((byte[])obj)[2] = 0;
                        }
                        break;
                    case 2:
                        ProxyHandshake.Phase socks4Connect = ProxyHandshake.Phase.SOCKS4_CONNECT;
                        ((ProxyHandshake)instance).phase = socks4Connect;
                        obj = socks4ConnectRequestImpl(instance);
                        break;
                    case 3:
                        ProxyHandshake.Phase httpConnect = ProxyHandshake.Phase.HTTP_CONNECT;
                        ((ProxyHandshake)instance).phase = httpConnect;
                        obj = httpConnectRequestImpl(instance);
                        break;
                    default:
                        throw Exceptions.rethrow(new MatchException((String)null, (Throwable)null));
                }

                return obj;
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object stepImpl(Object instance, Object response, int availableBytes) throws IOException {
        try {
            try {
                Object obj = response;
                int i = availableBytes;
                int i2 = ((ProxyHandshake.Phase)((ProxyHandshake)instance).phase).ordinal();
                switch (i2) {
                    case 0:
                        if (availableBytes < 2) {
                            return ProxyHandshake.Step.MORE;
                        } else if (((byte[])response)[0] != 5) {
                            throw Exceptions.rethrow(new IOException("это не SOCKS5-прокси"));
                        } else {
                            int obj2 = ((byte[])response)[1] & 255;
                            if (obj2 == 2 && ProxyManager.Proxy.hasLoginImpl(((ProxyHandshake)instance).proxy)) {
                                ProxyHandshake.Phase socks5Auth = ProxyHandshake.Phase.SOCKS5_AUTH;
                                ((ProxyHandshake)instance).phase = socks5Auth;
                                Object userResult = ProxyManager.Proxy.userImpl(((ProxyHandshake)instance).proxy);
                                Charset utf8 = StandardCharsets.UTF_8;
                                byte[] bytes = ((String)userResult).getBytes(utf8);
                                Object passwordResult = ProxyManager.Proxy.passwordImpl(((ProxyHandshake)instance).proxy);
                                Charset utf82 = StandardCharsets.UTF_8;
                                byte[] bytes2 = ((String)passwordResult).getBytes(utf82);
                                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                                byteArrayOutputStream.write(1);
                                int length = Array.getLength(bytes);
                                int i4 = Math.min(255, length);
                                byteArrayOutputStream.write(i4);
                                int length2 = Array.getLength(bytes);
                                int i5 = Math.min(255, length2);
                                byteArrayOutputStream.write(bytes, 0, i5);
                                int length3 = Array.getLength(bytes2);
                                int i6 = Math.min(255, length3);
                                byteArrayOutputStream.write(i6);
                                int length4 = Array.getLength(bytes2);
                                int i7 = Math.min(255, length4);
                                byteArrayOutputStream.write(bytes2, 0, i7);
                                byte[] bytes3 = byteArrayOutputStream.toByteArray();
                                return new ProxyHandshake.Step(2, bytes3, false);
                            } else {
                                if (obj2 == 0) {
                                    ProxyHandshake.Phase socks5Connect = ProxyHandshake.Phase.SOCKS5_CONNECT;
                                    ((ProxyHandshake)instance).phase = socks5Connect;
                                    Object socks5ConnectRequestResult = socks5ConnectRequestImpl(instance);
                                    return new ProxyHandshake.Step(2, (byte[])socks5ConnectRequestResult, false);
                                }

                                String obj3;
                                if (obj2 == 255) {
                                    obj3 = "прокси требует логин и пароль";
                                } else {
                                    obj3 = "неподдерживаемый способ входа";
                                }

                                throw Exceptions.rethrow(new IOException(obj3));
                            }
                        }
                    case 1:
                        if (availableBytes < 2) {
                            return ProxyHandshake.Step.MORE;
                        } else {
                            if (((byte[])response)[1] != 0) {
                                throw Exceptions.rethrow(new IOException("неверный логин или пароль"));
                            }

                            ProxyHandshake.Phase socks5Connect2 = ProxyHandshake.Phase.SOCKS5_CONNECT;
                            ((ProxyHandshake)instance).phase = socks5Connect2;
                            Object socks5ConnectRequestResult2 = socks5ConnectRequestImpl(instance);
                            return new ProxyHandshake.Step(2, (byte[])socks5ConnectRequestResult2, false);
                        }
                    case 2:
                        if (availableBytes < 5) {
                            return ProxyHandshake.Step.MORE;
                        } else {
                            int obj4 = ((byte[])response)[1] & 255;
                            if (obj4 != 0) {
                                Object socks5ReplyErrorResult = socks5ReplyErrorImpl(obj4);
                                throw Exceptions.rethrow(new IOException((String)socks5ReplyErrorResult));
                            } else {
                                byte obj5 = ((byte[])response)[3];

                                int i3 = switch (obj5) {
                                    case 1 -> 10;
                                    default -> {
                                        throw Exceptions.rethrow(new IOException("непонятный ответ прокси"));
                                    }
                                    case 3 -> {
                                        int obj6 = ((byte[])response)[4] & 255;
                                        yield 5 + obj6 + 2;
                                    }
                                    case 4 -> 22;
                                };
                                if (availableBytes < i3) {
                                    return ProxyHandshake.Step.MORE;
                                }

                                return new ProxyHandshake.Step(i3, (byte[])null, true);
                            }
                        }
                    case 3:
                        if (availableBytes < 8) {
                            return ProxyHandshake.Step.MORE;
                        } else {
                            if ((((byte[])response)[1] & 255) != 90) {
                                int obj7 = ((byte[])response)[1] & 255;
                                String str = ("прокси отказал в соединении (SOCKS4 код " + obj7 + ")");
                                throw Exceptions.rethrow(new IOException(str));
                            }

                            return new ProxyHandshake.Step(8, (byte[])null, true);
                        }
                    case 4:
                        int obj8 = -1;
                        int i8 = 3;

                        for (; i8 < i; i8++) {
                            int obj9 = i8 - 3;
                            if (((byte[])obj)[obj9] == 13) {
                                int obj10 = i8 - 2;
                                if (((byte[])obj)[obj10] == 10) {
                                    int obj11 = i8 - 1;
                                    if (((byte[])obj)[obj11] == 13 && ((byte[])obj)[i8] == 10) {
                                        obj8 = i8 + 1;
                                        break;
                                    }
                                }
                            }
                        }

                        if (obj8 < 0) {
                            if (i > 16384) {
                                throw Exceptions.rethrow(new IOException("слишком длинный ответ прокси"));
                            } else {
                                return ProxyHandshake.Step.MORE;
                            }
                        } else {
                            Charset iso88591 = StandardCharsets.ISO_8859_1;
                            Object obj12 = decodeResponse((byte[])obj, 0, obj8, iso88591).lines().findFirst().orElse("");
                            String str2 = (String)obj12;
                            String[] strings = str2.split(" ", 3);
                            if (Array.getLength(strings) >= 2 && strings[1].equals("200")) {
                                return new ProxyHandshake.Step(obj8, (byte[])null, true);
                            } else {
                                String obj13;
                                if (Array.getLength(strings) >= 2 && strings[1].equals("407")) {
                                    obj13 = "прокси требует логин и пароль";
                                } else {
                                    String obj14 = str2.strip();
                                    obj13 = ("прокси ответил: " + obj14);
                                }

                                throw Exceptions.rethrow(new IOException(obj13));
                            }
                        }
                    default:
                        throw Exceptions.rethrow(new IOException("неизвестный этап"));
                }
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object socks4ConnectRequestImpl(Object instance) {
        try {
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                byte[] bytes3 = new byte[]{4, 1, 0, 0};
                byte b = (byte)(((ProxyHandshake)instance).destinationPort >> 8);
                bytes3[2] = b;
                byte destinationPort = (byte)((ProxyHandshake)instance).destinationPort;
                bytes3[3] = destinationPort;
                byteArrayOutputStream.write(bytes3);
                Object numericAddressBytesResult = numericAddressBytesImpl(((ProxyHandshake)instance).destinationHost);
                if (numericAddressBytesResult != null && Array.getLength(numericAddressBytesResult) != 4) {
                    throw Exceptions.rethrow(new IOException("SOCKS4 не умеет IPv6"));
                }

                Object obj;
                if (numericAddressBytesResult != null) {
                    obj = numericAddressBytesResult;
                } else {
                    obj = new byte[4];
                    ((byte[])obj)[0] = 0;
                    ((byte[])obj)[1] = 0;
                    ((byte[])obj)[2] = 0;
                    ((byte[])obj)[3] = 1;
                }

                byteArrayOutputStream.write((byte[])obj);
                Object userResult = ProxyManager.Proxy.userImpl(((ProxyHandshake)instance).proxy);
                Charset utf8 = StandardCharsets.UTF_8;
                byte[] bytes = ((String)userResult).getBytes(utf8);
                byteArrayOutputStream.write(bytes);
                byteArrayOutputStream.write(0);
                if (numericAddressBytesResult == null) {
                    String destinationHost = ((ProxyHandshake)instance).destinationHost;
                    Charset usAscii = StandardCharsets.US_ASCII;
                    byte[] bytes2 = destinationHost.getBytes(usAscii);
                    byteArrayOutputStream.write(bytes2);
                    byteArrayOutputStream.write(0);
                }

                return byteArrayOutputStream.toByteArray();
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object socks5ConnectRequestImpl(Object instance) {
        try {
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                byte[] bytes2 = new byte[]{5, 1, 0};
                byteArrayOutputStream.write(bytes2);
                Object numericAddressBytesResult = numericAddressBytesImpl(((ProxyHandshake)instance).destinationHost);
                if (numericAddressBytesResult != null) {
                    int length = Array.getLength(numericAddressBytesResult);
                    byte b;
                    if (length == 4) {
                        b = 1;
                    } else {
                        b = 4;
                    }

                    byteArrayOutputStream.write(b);
                    byteArrayOutputStream.write((byte[])numericAddressBytesResult);
                } else {
                    String destinationHost = ((ProxyHandshake)instance).destinationHost;
                    Charset usAscii = StandardCharsets.US_ASCII;
                    byte[] bytes = destinationHost.getBytes(usAscii);
                    byteArrayOutputStream.write(3);
                    int length2 = Array.getLength(bytes);
                    int i = Math.min(255, length2);
                    byteArrayOutputStream.write(i);
                    int length3 = Array.getLength(bytes);
                    int i2 = Math.min(255, length3);
                    byteArrayOutputStream.write(bytes, 0, i2);
                }

                int obj = ((ProxyHandshake)instance).destinationPort >> 8;
                byteArrayOutputStream.write(obj);
                int destinationPort = ((ProxyHandshake)instance).destinationPort;
                byteArrayOutputStream.write(destinationPort);
                return byteArrayOutputStream.toByteArray();
            } catch (Throwable failure) {
                throw Exceptions.rethrow(failure);
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Object socks5ReplyErrorImpl(int replyCode) {
        return switch (replyCode) {
            case 1 -> "ошибка прокси-сервера";
            case 2 -> "прокси запрещает это соединение";
            case 3 -> "сеть недоступна через прокси";
            case 4 -> "сервер недоступен через прокси";
            case 5 -> "сервер отклонил соединение через прокси";
            case 6 -> "истекло время ожидания прокси";
            default -> ("прокси отказал (код " + replyCode + ")");
        };
    }

    public static Object httpConnectRequestImpl(Object instance) {
        boolean obj = ((ProxyHandshake)instance).destinationHost.contains(":");
        String str;
        if (obj) {
            String destinationHost = ((ProxyHandshake)instance).destinationHost;
            str = ("[" + destinationHost + "]");
        } else {
            str = ((ProxyHandshake)instance).destinationHost;
        }

        int destinationPort = ((ProxyHandshake)instance).destinationPort;
        String str2 = (str + ":" + destinationPort);
        StringBuilder sb = new StringBuilder("CONNECT ").append(str2).append(" HTTP/1.1\r\nHost: ").append(str2).append("\r\n");
        if (ProxyManager.Proxy.hasLoginImpl(((ProxyHandshake)instance).proxy)) {
            Encoder encoder = Base64.getEncoder();
            Object userResult = ProxyManager.Proxy.userImpl(((ProxyHandshake)instance).proxy);
            Object passwordResult = ProxyManager.Proxy.passwordImpl(((ProxyHandshake)instance).proxy);
            String str3 = (userResult + ":" + passwordResult);
            Charset utf8 = StandardCharsets.UTF_8;
            byte[] bytes = str3.getBytes(utf8);
            String str4 = encoder.encodeToString(bytes);
            sb.append("Proxy-Authorization: Basic ").append(str4).append("\r\n");
        }

        String obj2 = sb.append("\r\n").toString();
        Charset iso88591 = StandardCharsets.ISO_8859_1;
        return obj2.getBytes(iso88591);
    }

    public static Object numericAddressBytesImpl(Object host) {
        try {
            Object obj = host;
            boolean flag = ((String)host).matches("\\d{1,3}(\\.\\d{1,3}){3}");
            boolean flag2 = ((String)host).contains(":");
            if (!flag && !flag2) {
                return null;
            }

            try {
                return InetAddress.getByName((String)obj).getAddress();
            } catch (Throwable failure) {
                if (failure instanceof IOException ioEx) {
                    return null;
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public enum Phase {
        SOCKS5_METHOD,
        SOCKS5_AUTH,
        SOCKS5_CONNECT,
        SOCKS4_CONNECT,
        HTTP_CONNECT;

        public static Object resolveObject2(Object obj) {
            Enum obj2 = Enum.valueOf(ProxyHandshake.Phase.class, (String)obj);
            return (ProxyHandshake.Phase)obj2;
        }

        public static Object resolveObject616() {
            return (ProxyHandshake.Phase[])values().clone();
        }

        public static Object resolveObject147() {
            ProxyHandshake.Phase[] obj = new ProxyHandshake.Phase[5];
            ProxyHandshake.Phase socks5Method = SOCKS5_METHOD;
            obj[0] = socks5Method;
            ProxyHandshake.Phase socks5Auth = SOCKS5_AUTH;
            obj[1] = socks5Auth;
            ProxyHandshake.Phase socks5Connect = SOCKS5_CONNECT;
            obj[2] = socks5Connect;
            ProxyHandshake.Phase socks4Connect = SOCKS4_CONNECT;
            obj[3] = socks4Connect;
            ProxyHandshake.Phase httpConnect = HTTP_CONNECT;
            obj[4] = httpConnect;
            return obj;
        }
    }

    public record Step(int consumed, byte[] send, boolean done) {
        public static final ProxyHandshake.Step MORE;

        @Override
        public final String toString() {
            Object instance = this;
            return (String)(recordToString((ProxyHandshake.Step)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return recordHashCode((ProxyHandshake.Step)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public int consumed() {
            return consumedImpl(this);
        }

        public byte[] send() {
            return (byte[])sendImpl(this);
        }

        public boolean done() {
            return doneImpl(this);
        }

        private static String recordToString(ProxyHandshake.Step step) {
            return RecordSupport.toString(step, ProxyHandshake.Step.class, "consumed;send;done", "1:consumed\n1:send\n1:done");
        }

        private static int recordHashCode(ProxyHandshake.Step step) {
            return RecordSupport.hashCode(step, ProxyHandshake.Step.class, "consumed;send;done", "1:consumed\n1:send\n1:done");
        }

        private static boolean recordEquals(ProxyHandshake.Step step, Object other) {
            return RecordSupport.equals(step, other, ProxyHandshake.Step.class, "consumed;send;done", "1:consumed\n1:send\n1:done");
        }

        public static int consumedImpl(Object instance) {
            return ((ProxyHandshake.Step)instance).consumed;
        }

        public static boolean doneImpl(Object instance) {
            return ((ProxyHandshake.Step)instance).done;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((ProxyHandshake.Step)instance, other);
        }

        public static Object sendImpl(Object instance) {
            return ((ProxyHandshake.Step)instance).send;
        }

        static {
            ProxyHandshake.Step more = new ProxyHandshake.Step(0, (byte[])null, false);
            MORE = more;
        }
    }
}
