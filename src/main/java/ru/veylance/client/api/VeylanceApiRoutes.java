package ru.veylance.client.api;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandler;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.channels.UnresolvedAddressException;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SNIHostName;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class VeylanceApiRoutes {
    public static final String PRIMARY_BASE = "https://veylance.fun";
    public static final String PROXY_BASE = "https://144.31.222.194:84";
    private static final String PROXY_SNI_HOST = "cloud.veylance.fun";
    private static final String PROXY_CERTIFICATE_BASE64 = "MIIDUjCCAjqgAwIBAgIUOkDr8ucs6EKMUcjxcvFxcm4Sg2swDQYJKoZIhvcNAQELBQAwGTEXMBUGA1UEAwwOZHcubmlnaHRpeC5mdW4wHhcNMjYxMTI1MjExMTMwWhcNMzYxMTIyMjExMTMwWjAZMRcwFQYDVQQDDA5kdy5uaWdodGl4LmZ1bjCCASIwDQYJKoZIhvcNAQEBBQADggEPADCCAQoCggEBAMA5lKrFbT5EqhpDayIp1VG6dg2Yhph5GHLgzqKcNohH8lO9flgUtgXp7j9He/earyT4xy2S/uqfGDZ/pU3aZ2Zc5YQOLS49j9700dpINuWN7Q75o5ihWBpxr0IwHsfhjmqy5tcNQKs/+Hr6v305gzJV7GxKoeHkxI6jzwj0wMjYDyTg49sLJQGNG+dZitqLwHqOe+GbHC6w5CAIJYdnLqpu2EpUJLo/h0RWpzf6UkYmjjlKIEf+dI6qkVNddvYPmYihcAMXulAd5Nj2ibC7n2BtNu4lpUObbj/Pj/JlEN2I7ZOT9U+IzCk3qpBAh/8I/oHJ6rVZ1vAxFXq+/ihfcl0CAwEAAaOBkTCBjjAdBgNVHQ4EFgQUki3uDtH+CtghtZG4sUcmyQg4MYcwHwYDVR0jBBgwFoAUki3uDtH+CtghtZG4sUcmyQg4MYcwDwYDVR0TAQH/BAUwAwEB/zA7BgNVHREENDAygg5kdy5uaWdodGl4LmZ1boINKi5uaWdodGl4LmZ1boILbmlnaHRpeC5mdW6HBJAf3sIwDQYJKoZIhvcNAQELBQADggEBAHU28cLxl0OuKi/yjTTI9uOsHt0Du8wMsWgwgYjLPNsKFH8bT/YxiMV2DCqgLzOncHUr8bjcwZZhBHCmzvE5IKaHLFrDKmiWjYq1sX+pS8RIUtNLoGmHDdr2O9S1DRDNFH/cM+DJj267P+s+98CO5734lsu0Bls/Rcei0ndBDh+3H0UmAVY8+XO+aSkmSayxheRiHqJpZtlfQscqwrdQdROticrHbPMvDgHvzJD8jntqIWL0YSNSY7kLSQQX3chHLO2BRHmSk8IQgfM35fWozJ6K6qgghwhlsO/tX3JYLVxShQyeIMAe8QSRSMtXXrU3IQe5Eyrwh+wjHOv9RFmg44I=";
    private static final Object CONNECT_TIMEOUT;
    private static final Object REQUEST_TIMEOUT;
    private static final Object primaryHttp;
    private static volatile Object cachedDefaultRoutes;
    private static volatile int routeIndex;

    private VeylanceApiRoutes() {
    }

    public static List of(String base) {
        return (List)ofImpl(base);
    }

    public static List build(String primaryBase, String proxyBase) {
        return (List)buildImpl(primaryBase, proxyBase);
    }

    public static void startOver() {
        routeIndex = 0;
        }

    public static String current(String base) {
        return (String)currentImpl(base);
    }

    public static HttpResponse send(String base, String path, String json, String token, boolean allowReplay) throws IOException, InterruptedException {
        return (HttpResponse)sendImpl(base, path, json, token, allowReplay);

    }

    public static HttpResponse send(List routes, String path, String json, String token, boolean allowReplay) throws IOException, InterruptedException {
        return (HttpResponse)sendRoutesImpl(routes, path, json, token, allowReplay);

    }

    public static boolean neverSent(Throwable failure) {
        return neverSentImpl(failure);
    }

    public static Object buildImpl(Object primaryBase, Object proxyBase) {
        Object defaultHttp = primaryHttp;
        VeylanceApiRoutes.Route primaryRoute = new VeylanceApiRoutes.Route("site", (String)primaryBase, (HttpClient)defaultHttp);
        Object proxyHttp = createProxyHttpClient();
        List routes;
        if (proxyHttp == null) {
            routes = List.of(primaryRoute);
        } else {
            VeylanceApiRoutes.Route proxyRoute = new VeylanceApiRoutes.Route("ru-proxy", (String)proxyBase, (HttpClient)proxyHttp);
            routes = List.of(primaryRoute, proxyRoute);
        }

        return routes;
    }

    public static Object currentImpl(Object base) {
        Object routes = ofImpl(base);
        int storedIndex = routeIndex;
        int routeCount = ((List)routes).size();
        int selectedIndex = Math.floorMod(storedIndex, routeCount);
        Object selectedRoute = ((List)routes).get(selectedIndex);
        return VeylanceApiRoutes.Route.nameImpl((VeylanceApiRoutes.Route)selectedRoute);
    }

    public static boolean neverSentImpl(Object failure) {
        Object cause = failure;

        while (cause != null) {
            boolean connectFailure = cause instanceof ConnectException;
            if (!connectFailure) {
                boolean connectTimeout = cause instanceof HttpConnectTimeoutException;
                if (!connectTimeout) {
                    boolean unknownHost = cause instanceof UnknownHostException;
                    if (!unknownHost) {
                        boolean unresolvedAddress = cause instanceof UnresolvedAddressException;
                        if (!unresolvedAddress) {
                            boolean noRoute = cause instanceof NoRouteToHostException;
                            if (!noRoute) {
                                boolean handshakeFailure = cause instanceof SSLHandshakeException;
                                if (!handshakeFailure) {
                                    if (((Throwable)cause).getCause() != cause) {
                                        cause = ((Throwable)cause).getCause();
                                        continue;
                                    }
                                    break;
                                }
                            }
                        }
                    }
                }
            }

            return true;
        }

        return false;
    }

    public static Object ofImpl(Object base) {
        if (!"https://veylance.fun".equals(base)) {
            Object defaultHttp = primaryHttp;
            return List.of(new VeylanceApiRoutes.Route("custom", (String)base, (HttpClient)defaultHttp));
        }

        Object routes = cachedDefaultRoutes;
        if (routes == null) {
            Object defaultRoutes = buildImpl("https://veylance.fun", "https://144.31.222.194:84");
            routes = defaultRoutes;
            cachedDefaultRoutes = defaultRoutes;
        }

        return routes;
    }

    public static Object sendImpl(Object base, Object path, Object json, Object token, boolean allowReplay) throws IOException, InterruptedException {
        return sendRoutesImpl(ofImpl(base), path, json, token, allowReplay);

    }

    public static Object sendRoutesImpl(Object routes, Object path, Object json, Object token, boolean allowReplay) throws IOException, InterruptedException {
        Object routeList = routes;
        Object requestPath = path;
        Object requestJson = json;
        Object requestToken = token;
        boolean replayAllowed = allowReplay;
        int storedIndex = routeIndex;
        int routeCount = ((List)routes).size();
        int initialIndex = Math.floorMod(storedIndex, routeCount);
        IOException lastFailure = null;
        int attempt = 0;

        while (true) {
            int availableRoutes = ((List)routeList).size();
            if (attempt >= availableRoutes) {
                break;
            }

            int offsetIndex = initialIndex + attempt;
            int currentRouteCount = ((List)routeList).size();
            int selectedIndex = offsetIndex % currentRouteCount;
            Object selectedRoute = ((List)routeList).get(selectedIndex);
            VeylanceApiRoutes.Route route = (VeylanceApiRoutes.Route)selectedRoute;
            boolean possiblySent = true;

            try {
                Builder requestBuilder = HttpRequest.newBuilder(URI.create(("" + VeylanceApiRoutes.Route.baseImpl(route) + requestPath)));
                Object timeout = REQUEST_TIMEOUT;
                Builder jsonRequest = requestBuilder.timeout((Duration)timeout).header("Content-Type", "application/json");
                BodyPublisher bodyPublisher = BodyPublishers.ofString((String)requestJson);
                Builder postRequest = jsonRequest.POST(bodyPublisher);
                if (requestToken != null && !((String)requestToken).isEmpty()) {
                    postRequest.header("X-Token", (String)requestToken);
                }

                Object httpResult = VeylanceApiRoutes.Route.httpImpl(route);
                HttpRequest request = postRequest.build();
                BodyHandler bodyHandler = BodyHandlers.ofString();
                HttpResponse response = ((HttpClient)httpResult).send(request, bodyHandler);
                if (hasJsonImpl(response)) {
                    routeIndex = selectedIndex;
                    return response;
                }

                int status = response.statusCode();
                String statusMessage = ("HTTP " + status);
                lastFailure = new IOException(statusMessage);
            } catch (Throwable failure) {
                if (failure instanceof IOException ioFailure) {
                    lastFailure = ioFailure;
                    possiblySent = !neverSentImpl(ioFailure);
                } else {
                    if (!(failure instanceof IllegalArgumentException invalidRequest)) {
                        throw Exceptions.rethrow(failure);
                    }

                    String simpleName = invalidRequest.getClass().getSimpleName();
                    lastFailure = new IOException(simpleName, invalidRequest);
                    possiblySent = false;
                }
            }

            int nextIndex = selectedIndex + 1;
            int nextRouteCount = ((List)routeList).size();
            int wrappedNextIndex = nextIndex % nextRouteCount;
            routeIndex = wrappedNextIndex;
            if (possiblySent && !replayAllowed) {
                break;
            }

            attempt++;
        }

        throw Exceptions.rethrow(lastFailure);


    }

    public static Object createProxyHttpClient() {
        try {
            CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
            byte[] certificateBytes = Base64.getDecoder()
                .decode(
                    "MIIDUjCCAjqgAwIBAgIUOkDr8ucs6EKMUcjxcvFxcm4Sg2swDQYJKoZIhvcNAQELBQAwGTEXMBUGA1UEAwwOZHcubmlnaHRpeC5mdW4wHhcNMjYxMTI1MjExMTMwWhcNMzYxMTIyMjExMTMwWjAZMRcwFQYDVQQDDA5kdy5uaWdodGl4LmZ1bjCCASIwDQYJKoZIhvcNAQEBBQADggEPADCCAQoCggEBAMA5lKrFbT5EqhpDayIp1VG6dg2Yhph5GHLgzqKcNohH8lO9flgUtgXp7j9He/earyT4xy2S/uqfGDZ/pU3aZ2Zc5YQOLS49j9700dpINuWN7Q75o5ihWBpxr0IwHsfhjmqy5tcNQKs/+Hr6v305gzJV7GxKoeHkxI6jzwj0wMjYDyTg49sLJQGNG+dZitqLwHqOe+GbHC6w5CAIJYdnLqpu2EpUJLo/h0RWpzf6UkYmjjlKIEf+dI6qkVNddvYPmYihcAMXulAd5Nj2ibC7n2BtNu4lpUObbj/Pj/JlEN2I7ZOT9U+IzCk3qpBAh/8I/oHJ6rVZ1vAxFXq+/ihfcl0CAwEAAaOBkTCBjjAdBgNVHQ4EFgQUki3uDtH+CtghtZG4sUcmyQg4MYcwHwYDVR0jBBgwFoAUki3uDtH+CtghtZG4sUcmyQg4MYcwDwYDVR0TAQH/BAUwAwEB/zA7BgNVHREENDAygg5kdy5uaWdodGl4LmZ1boINKi5uaWdodGl4LmZ1boILbmlnaHRpeC5mdW6HBJAf3sIwDQYJKoZIhvcNAQELBQADggEBAHU28cLxl0OuKi/yjTTI9uOsHt0Du8wMsWgwgYjLPNsKFH8bT/YxiMV2DCqgLzOncHUr8bjcwZZhBHCmzvE5IKaHLFrDKmiWjYq1sX+pS8RIUtNLoGmHDdr2O9S1DRDNFH/cM+DJj267P+s+98CO5734lsu0Bls/Rcei0ndBDh+3H0UmAVY8+XO+aSkmSayxheRiHqJpZtlfQscqwrdQdROticrHbPMvDgHvzJD8jntqIWL0YSNSY7kLSQQX3chHLO2BRHmSk8IQgfM35fWozJ6K6qgghwhlsO/tX3JYLVxShQyeIMAe8QSRSMtXXrU3IQe5Eyrwh+wjHOv9RFmg44I="
                );
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(certificateBytes);
            Certificate certificate = certificateFactory.generateCertificate(byteArrayInputStream);
            KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
            keyStore.load((InputStream)null, (char[])null);
            keyStore.setCertificateEntry("veylance-ru-proxy", certificate);
            TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trustManagerFactory.init(keyStore);
            SSLContext sslContext = SSLContext.getInstance("TLS");
            TrustManager[] trustManagers = trustManagerFactory.getTrustManagers();
            sslContext.init((KeyManager[])null, trustManagers, (SecureRandom)null);
            SSLParameters sslParameters = new SSLParameters();
            List serverNames = List.of(new SNIHostName("cloud.veylance.fun"));
            sslParameters.setServerNames(serverNames);
            java.net.http.HttpClient.Builder clientBuilder = HttpClient.newBuilder().sslContext(sslContext).sslParameters(sslParameters);
            Object timeout = CONNECT_TIMEOUT;
            return clientBuilder.connectTimeout((Duration)timeout).build();
        } catch (Throwable unavailableFailure) {
            if (!(unavailableFailure instanceof LinkageError) && !(unavailableFailure instanceof Exception)) {
                throw Exceptions.rethrow(unavailableFailure);
            } else {
                return null;
            }
        }

    }

    public static boolean hasJsonImpl(Object response) {
        Object bodyValue = ((HttpResponse)response).body();
        String bodyText = (String)bodyValue;
        return bodyText != null && bodyText.stripLeading().startsWith("{");
    }

    static {
        Duration obj = Duration.ofSeconds(6L);
        CONNECT_TIMEOUT = obj;
        Duration duration = Duration.ofSeconds(10L);
        REQUEST_TIMEOUT = duration;
        java.net.http.HttpClient.Builder builder = HttpClient.newBuilder();
        Object obj2 = CONNECT_TIMEOUT;
        HttpClient httpClient = builder.connectTimeout((Duration)obj2).build();
        primaryHttp = httpClient;
    }

    public record Route(String name, String base, HttpClient http) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(recordString((VeylanceApiRoutes.Route)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return recordHash((VeylanceApiRoutes.Route)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public String name() {
            return (String)nameImpl(this);
        }

        public String base() {
            return (String)baseImpl(this);
        }

        public HttpClient http() {
            return (HttpClient)httpImpl(this);
        }

        private static String recordString(VeylanceApiRoutes.Route record) {
            return RecordSupport.toString(record, VeylanceApiRoutes.Route.class, "name;base;http", "1:name\n1:base\n1:http");
        }

        private static int recordHash(VeylanceApiRoutes.Route record) {
            return RecordSupport.hashCode(record, VeylanceApiRoutes.Route.class, "name;base;http", "1:name\n1:base\n1:http");
        }

        private static boolean recordEquals(VeylanceApiRoutes.Route record, Object other) {
            return RecordSupport.equals(record, other, VeylanceApiRoutes.Route.class, "name;base;http", "1:name\n1:base\n1:http");
        }

        public static Object baseImpl(Object instance) {
            return ((VeylanceApiRoutes.Route)instance).base;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((VeylanceApiRoutes.Route)instance, other);
        }

        public static Object httpImpl(Object instance) {
            return ((VeylanceApiRoutes.Route)instance).http;
        }

        public static Object nameImpl(Object instance) {
            return ((VeylanceApiRoutes.Route)instance).name;
        }

    }
}
