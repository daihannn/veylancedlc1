package ru.veylance.client.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

public final class HttpProxyDiscovery {
    private static volatile Object cachedSelector;

    private HttpProxyDiscovery() {
    }

    public static ProxySelector selector() {
        Object cachedSelector2 = cachedSelector;
        if (cachedSelector2 != null) {
            return (ProxySelector)(cachedSelector2);
        }

        Object cachedSelector3 = discoverSelectorImpl();
        cachedSelector = cachedSelector3;
        return (ProxySelector)(cachedSelector3);
        }

    public static Object discoverSelectorImpl() {
        String[] obj = new String[]{"HTTPS_PROXY", "https_proxy", "HTTP_PROXY", "http_proxy"};
        int length = Array.getLength(obj);

        for (int i = 0; i < length; i++) {
            Object parseSelectorResult = parseSelectorImpl(System.getenv(obj[i]));
            if (parseSelectorResult != null) {
                return parseSelectorResult;
            }
        }

        String property = System.getProperty("os.name", "");
        Locale root = Locale.ROOT;
        if (property.toLowerCase(root).contains("win")) {
            try {
                String[] obj2 = new String[]{"reg", "query", "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Internet Settings"};
                Process process = new ProcessBuilder(obj2).redirectErrorStream(true).start();
                boolean flag = false;
                Object obj3 = null;
                InputStream inputStream = process.getInputStream();
                Charset utf8 = StandardCharsets.UTF_8;
                InputStreamReader inputStreamReader = new InputStreamReader(inputStream, utf8);
                BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

                try {
                    while (true) {
                        String obj4 = bufferedReader.readLine();
                        if (obj4 == null) {
                            break;
                        }

                        String[] obj5 = obj4.trim().split("\\s+");
                        if (Array.getLength(obj5) >= 3) {
                            if (obj5[0].equalsIgnoreCase("ProxyEnable")) {
                                flag = obj5[2].endsWith("1");
                            }

                            if (obj5[0].equalsIgnoreCase("ProxyServer")) {
                                obj3 = obj5[2];
                            }
                        }
                    }
                } catch (Throwable failure) {
                    try {
                        bufferedReader.close();
                    } catch (Throwable failure2) {
                        failure.addSuppressed(failure2);
                    }

                    throw Exceptions.rethrow(failure);
                }

                bufferedReader.close();
                process.waitFor();
                if (flag && obj3 != null) {
                    Object obj6 = obj3;
                    String[] strings = ((String)obj3).split(";");
                    int length2 = Array.getLength(strings);

                    for (int i2 = 0; i2 < length2; i2++) {
                        Object obj7 = strings[i2];
                        if (((String)obj7).startsWith("https=")) {
                            obj6 = ((String)obj7).substring(6);
                            break;
                        }

                        if (((String)obj7).startsWith("http=")) {
                            obj6 = ((String)obj7).substring(5);
                        }
                    }

                    Object parseSelectorResult2 = parseSelectorImpl(obj6);
                    if (parseSelectorResult2 != null) {
                        return parseSelectorResult2;
                    }
                }
            } catch (Throwable failure3) {
                if (!(failure3 instanceof Exception process)) {
                    throw Exceptions.rethrow(failure3);
                }
            }
        }

        return HttpProxyDiscovery.HttpClientDirect.INSTANCE;


    }

    public static Object parseSelectorImpl(Object value) {
        Object obj = value;
        if (value != null && !((String)value).isBlank()) {
            try {
                if (!((String)obj).contains("://")) {
                    obj = ("http://" + obj);
                }

                URI obj2 = URI.create(((String)obj).strip());
                if (obj2.getHost() != null && obj2.getPort() > 0) {
                    String host = obj2.getHost();
                    int port = obj2.getPort();
                    return ProxySelector.of(new InetSocketAddress(host, port));
                } else {
                    return null;
                }
            } catch (RuntimeException failure) {
                return null;
            }
        } else {
            return null;
        }
    }

    public static final class HttpClientDirect extends ProxySelector {
        public static final Object INSTANCE;

        private HttpClientDirect() {
        }

        @Override
        public List select(URI uri) {
            return (List)selectImpl(this, uri);
        }

        @Override
        public void connectFailed(URI uri_arg, SocketAddress address_arg, IOException failure_arg) {
            Object instance = this;
            Object uri = uri_arg;
            Object address = address_arg;
            Object failure = failure_arg;
                }

        public static Object selectImpl(Object instance, Object uri) {
            return List.of(Proxy.NO_PROXY);
        }

        static {
            HttpProxyDiscovery.HttpClientDirect instance = new HttpProxyDiscovery.HttpClientDirect();
            INSTANCE = instance;
        }
    }
}
