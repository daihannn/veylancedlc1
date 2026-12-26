package ru.veylance.client.account;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.lang.reflect.Array;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandler;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.function.BiConsumer;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class MicrosoftAuthentication {
    public static final String DEFAULT_CLIENT_ID = "00000000402b5328";
    private static final String LEGACY_SCOPE = "service::user.auth.xboxlive.com::MBI_SSL";
    private static final String CONSUMER_SCOPE = "XboxLive.signin offline_access";
    private static final String CONSUMER_ENDPOINT_BASE = "https://login.microsoftonline.com/consumers/oauth2/v2.0/";
    private static final Object httpClient;
    public static volatile int progress;

    private MicrosoftAuthentication() {
    }

    public static MicrosoftAuthentication.DeviceCode deviceCode(String clientId) throws MicrosoftAuthentication.AuthException {
        return (MicrosoftAuthentication.DeviceCode)deviceCodeImpl(clientId);

    }

    public static MicrosoftAuthentication.Profile poll(String clientId, MicrosoftAuthentication.DeviceCode code) throws MicrosoftAuthentication.AuthException {
        return (MicrosoftAuthentication.Profile)pollImpl(clientId, code);

    }

    public static MicrosoftAuthentication.Profile refresh(String clientId, String refreshToken) throws MicrosoftAuthentication.AuthException {
        return (MicrosoftAuthentication.Profile)refreshImpl(clientId, refreshToken);

    }

    private static void appendFormEntry(StringJoiner form_arg, String key_arg, String value_arg) {
        Object form = form_arg;
        Object key = key_arg;
        Object value = value_arg;
        Charset utf8 = StandardCharsets.UTF_8;
        String encodedKey = URLEncoder.encode((String)key, utf8);
        Charset utf82 = StandardCharsets.UTF_8;
        String encodedValue = URLEncoder.encode((String)value, utf82);
        String entry = (encodedKey + "=" + encodedValue);
        ((StringJoiner)form).add(entry);
        }

    private static BiConsumer<String, String> formEntryConsumer(StringJoiner form) {
        return makeReturn386(form);
    }

    public static Object deviceCodeImpl(Object clientId) throws MicrosoftAuthentication.AuthException {
        Object endpoint = deviceCodeEndpoint(clientId);
        boolean legacy = isLegacyClientId(clientId);
        Map fields;
        if (legacy) {
            fields = Map.of("client_id", clientId, "scope", "service::user.auth.xboxlive.com::MBI_SSL", "response_type", "device_code");
        } else {
            fields = Map.of("client_id", clientId, "scope", "XboxLive.signin offline_access");
        }

        Object response = postForm(endpoint, fields);
        if (!((JsonObject)response).has("user_code")) {
            Object failureMessage = errorMessage(response, "Microsoft не выдал код входа");
            throw Exceptions.rethrow(new MicrosoftAuthentication.AuthException((String)failureMessage));
        }

        boolean hasExpiry = ((JsonObject)response).has("expires_in");
        int expiresInSeconds;
        if (hasExpiry) {
            expiresInSeconds = ((JsonObject)response).get("expires_in").getAsInt();
        } else {
            expiresInSeconds = 900;
        }

        String userCode = ((JsonObject)response).get("user_code").getAsString();
        String deviceCode = ((JsonObject)response).get("device_code").getAsString();
        boolean hasInterval = ((JsonObject)response).has("interval");
        int intervalSeconds;
        if (hasInterval) {
            intervalSeconds = ((JsonObject)response).get("interval").getAsInt();
        } else {
            intervalSeconds = 5;
        }

        int pollInterval = Math.max(1, intervalSeconds);
        long nowMillis = System.currentTimeMillis();
        long validityMillis = expiresInSeconds * 1000L;
        long expiresAt = nowMillis + validityMillis;
        return new MicrosoftAuthentication.DeviceCode(userCode, deviceCode, pollInterval, expiresAt);


    }

    public static Object pollImpl(Object clientId, Object code) throws MicrosoftAuthentication.AuthException {
        long nowMillis = System.currentTimeMillis();
        long expiresAtResult = MicrosoftAuthentication.DeviceCode.expiresAtImpl(code);
        if (Long.compare(nowMillis, expiresAtResult) > 0) {
            throw Exceptions.rethrow(new MicrosoftAuthentication.AuthException("Код истёк, начните вход заново"));
        }

        Object endpoint = tokenEndpoint(clientId);
        Object deviceCodeResult = MicrosoftAuthentication.DeviceCode.deviceCodeImpl(code);
        Map fields = Map.of("client_id", clientId, "device_code", deviceCodeResult, "grant_type", "urn:ietf:params:oauth:grant-type:device_code");
        Object response = postForm(endpoint, fields);
        if (((JsonObject)response).has("access_token")) {
            String accessToken = ((JsonObject)response).get("access_token").getAsString();
            String refreshToken = ((JsonObject)response).get("refresh_token").getAsString();
            boolean legacy = isLegacyClientId(clientId);
            return MicrosoftAuthentication.AuthException.exchangeProfile(accessToken, refreshToken, legacy);
        }

        boolean hasError = ((JsonObject)response).has("error");
        String error;
        if (hasError) {
            error = ((JsonObject)response).get("error").getAsString();
        } else {
            error = "";
        }

        if (error.equals("authorization_pending") || error.equals("slow_down")) {
            return null;
        } else if (error.equals("authorization_declined")) {
            throw Exceptions.rethrow(new MicrosoftAuthentication.AuthException("Вход отменён в браузере"));
        } else if (error.equals("expired_token")) {
            throw Exceptions.rethrow(new MicrosoftAuthentication.AuthException("Код истёк, начните вход заново"));
        } else {
            Object failureMessage = errorMessage(response, "Microsoft отклонил вход");
            throw Exceptions.rethrow(new MicrosoftAuthentication.AuthException((String)failureMessage));
        }


    }

    public static Object refreshImpl(Object clientId, Object refreshToken) throws MicrosoftAuthentication.AuthException {
        Object retainedRefreshToken = refreshToken;
        Object endpoint = tokenEndpoint(clientId);
        Object requestedScope = scope(clientId);
        Map fields = Map.of("client_id", clientId, "refresh_token", refreshToken, "grant_type", "refresh_token", "scope", requestedScope);
        Object response = postForm(endpoint, fields);
        if (!((JsonObject)response).has("access_token")) {
            throw Exceptions.rethrow(new MicrosoftAuthentication.AuthException("Сессия Microsoft устарела, войдите заново"));
        }

        if (((JsonObject)response).has("refresh_token")) {
            retainedRefreshToken = ((JsonObject)response).get("refresh_token").getAsString();
        }

        String accessToken = ((JsonObject)response).get("access_token").getAsString();
        boolean legacy = isLegacyClientId(clientId);
        return MicrosoftAuthentication.AuthException.exchangeProfile(accessToken, retainedRefreshToken, legacy);


    }

    public static Object tokenEndpoint(Object clientId) {
        boolean legacy = isLegacyClientId(clientId);
        String endpoint;
        if (legacy) {
            endpoint = "https://login.live.com/oauth20_token.srf";
        } else {
            endpoint = "https://login.microsoftonline.com/consumers/oauth2/v2.0/token";
        }

        return endpoint;
    }

    public static Object errorMessage(Object response, Object fallback) {
        Object message = fallback;
        boolean hasError = ((JsonObject)response).has("error");
        String error;
        if (hasError) {
            error = ((JsonObject)response).get("error").getAsString();
        } else {
            error = "";
        }

        if (!error.isEmpty()) {
            message = (fallback + " (" + error + ")");
        }

        return message;
    }

    public static Object postForm(Object endpoint, Object fields) {
        StringJoiner stringJoiner = new StringJoiner("&");
        BiConsumer entryConsumer = formEntryConsumer(stringJoiner);
        ((Map)fields).forEach(entryConsumer);
        Builder requestBuilder = HttpRequest.newBuilder(URI.create((String)endpoint)).header("Content-Type", "application/x-www-form-urlencoded");
        BodyPublisher formBody = BodyPublishers.ofString(stringJoiner.toString());
        return MicrosoftAuthentication.Response.bodyImpl(sendRequest(requestBuilder.POST(formBody), endpoint));
    }

    public static boolean isLegacyClientId(Object clientId) {
        boolean containsHyphen = ((String)clientId).contains("-");
        return !containsHyphen;
    }

    public static Object scope(Object clientId) {
        boolean legacy = isLegacyClientId(clientId);
        String scope;
        if (legacy) {
            scope = "service::user.auth.xboxlive.com::MBI_SSL";
        } else {
            scope = "XboxLive.signin offline_access";
        }

        return scope;
    }

    public static Object deviceCodeEndpoint(Object clientId) {
        boolean legacy = isLegacyClientId(clientId);
        String endpoint;
        if (legacy) {
            endpoint = "https://login.live.com/oauth20_connect.srf";
        } else {
            endpoint = "https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode";
        }

        return endpoint;
    }

    public static Object sendRequest(Object requestBuilder, Object endpoint) {
        Object builder = requestBuilder;

        try {
            Object client = httpClient;
            Duration timeout = Duration.ofSeconds(20L);
            HttpRequest request = ((Builder)builder).timeout(timeout).build();
            BodyHandler bodyHandler = BodyHandlers.ofString(StandardCharsets.UTF_8);
            HttpResponse response = ((HttpClient)client).send(request, bodyHandler);
            Object bodyValue = response.body();
            String bodyText = (String)bodyValue;
            JsonObject jsonBody;
            if (bodyText == null || bodyText.isBlank()) {
                jsonBody = new JsonObject();
            } else if (JsonParser.parseString(bodyText).isJsonObject()) {
                jsonBody = JsonParser.parseString(bodyText).getAsJsonObject();
            } else {
                jsonBody = new JsonObject();
            }

            int status = response.statusCode();
            return new MicrosoftAuthentication.Response(status, jsonBody);
        } catch (Throwable failure) {
            if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                if (failure instanceof InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw Exceptions.rethrow(new MicrosoftAuthentication.AuthException("Вход прерван"));
                } else {
                    throw Exceptions.rethrow(failure);
                }
            } else {
                Exception obj = (Exception)failure;
                String host = URI.create((String)endpoint).getHost();
                String failureMessage = ("Нет связи с " + host);
                throw Exceptions.rethrow(new MicrosoftAuthentication.AuthException(failureMessage));
            }
        }


    }

    public static BiConsumer<String, String> makeReturn386(StringJoiner stringJoiner) {
        return (_p0, _p1) -> { MicrosoftAuthentication.writeValue488(stringJoiner, (String)_p0, (String)_p1); };
    }

    public static void writeValue488(StringJoiner stringJoiner, String str, String str2) {
        appendFormEntry(stringJoiner, str, str2);
    }

    static {
        java.net.http.HttpClient.Builder obj = HttpClient.newBuilder();
        Duration duration = Duration.ofSeconds(15L);
        HttpClient httpClient2 = obj.connectTimeout(duration).build();
        httpClient = httpClient2;
    }

    public static final class AuthException extends Exception {
        public AuthException(String message) {
            super(message);
        }

        public static Object exchangeProfile(Object accessToken, Object refreshToken, boolean legacy) {
            boolean useLegacyTickets = legacy;
            MicrosoftAuthentication.progress = 1;
            Object xboxResponse = null;
            String[] tickets;
            if (useLegacyTickets) {
                tickets = new String[3];
                tickets[0] = (String)accessToken;
                String prefixedTicket = ("t=" + accessToken);
                tickets[1] = prefixedTicket;
                String deviceTicket = ("d=" + accessToken);
                tickets[2] = deviceTicket;
            } else {
                tickets = new String[1];
                String consumerTicket = ("d=" + accessToken);
                tickets[0] = consumerTicket;
            }

            int length = Array.getLength(tickets);

            for (int ticketIndex = 0; ticketIndex < length; ticketIndex++) {
                Object ticket = tickets[ticketIndex];
                JsonObject xboxRequest = new JsonObject();
                JsonObject xboxProperties = new JsonObject();
                xboxProperties.addProperty("AuthMethod", "RPS");
                xboxProperties.addProperty("SiteName", "user.auth.xboxlive.com");
                xboxProperties.addProperty("RpsTicket", (String)ticket);
                xboxRequest.add("Properties", xboxProperties);
                xboxRequest.addProperty("RelyingParty", "http://auth.xboxlive.com");
                xboxRequest.addProperty("TokenType", "JWT");
                xboxResponse = postJson("https://user.auth.xboxlive.com/user/authenticate", xboxRequest, null);
                if (MicrosoftAuthentication.Response.statusImpl(xboxResponse) == 200
                    && ((JsonObject)MicrosoftAuthentication.Response.bodyImpl(xboxResponse)).has("Token")) {
                    break;
                }
            }

            if (MicrosoftAuthentication.Response.statusImpl(xboxResponse) == 200
                && ((JsonObject)MicrosoftAuthentication.Response.bodyImpl(xboxResponse)).has("Token")) {
                String userHash = ((JsonObject)MicrosoftAuthentication.Response.bodyImpl(xboxResponse))
                    .getAsJsonObject("DisplayClaims")
                    .getAsJsonArray("xui")
                    .get(0)
                    .getAsJsonObject()
                    .get("uhs")
                    .getAsString();
                MicrosoftAuthentication.progress = 2;
                JsonObject xstsRequest = new JsonObject();
                JsonObject xstsProperties = new JsonObject();
                JsonArray userTokens = new JsonArray();
                String xboxToken = ((JsonObject)MicrosoftAuthentication.Response.bodyImpl(xboxResponse)).get("Token").getAsString();
                userTokens.add(xboxToken);
                xstsProperties.addProperty("SandboxId", "RETAIL");
                xstsProperties.add("UserTokens", userTokens);
                xstsRequest.add("Properties", xstsProperties);
                xstsRequest.addProperty("RelyingParty", "rp://api.minecraftservices.com/");
                xstsRequest.addProperty("TokenType", "JWT");
                Object xstsResponse = postJson("https://xsts.auth.xboxlive.com/xsts/authorize", xstsRequest, null);
                if (MicrosoftAuthentication.Response.statusImpl(xstsResponse) == 401) {
                    Object failureMessage = xstsErrorMessage(MicrosoftAuthentication.Response.bodyImpl(xstsResponse));
                    throw Exceptions.rethrow(new MicrosoftAuthentication.AuthException((String)failureMessage));
                }

                if (MicrosoftAuthentication.Response.statusImpl(xstsResponse) == 200
                    && ((JsonObject)MicrosoftAuthentication.Response.bodyImpl(xstsResponse)).has("Token")) {
                    MicrosoftAuthentication.progress = 3;
                    JsonObject minecraftRequest = new JsonObject();
                    String xstsToken = ((JsonObject)MicrosoftAuthentication.Response.bodyImpl(xstsResponse)).get("Token").getAsString();
                    String identityToken = ("XBL3.0 x=" + userHash + ";" + xstsToken);
                    minecraftRequest.addProperty("identityToken", identityToken);
                    Object minecraftResponse = postJson("https://api.minecraftservices.com/authentication/login_with_xbox", minecraftRequest, null);
                    if (MicrosoftAuthentication.Response.statusImpl(minecraftResponse) == 403) {
                        throw Exceptions.rethrow(
                            new MicrosoftAuthentication.AuthException("Mojang не пускает это приложение входа (client id)")
                        );
                    }

                    if (MicrosoftAuthentication.Response.statusImpl(minecraftResponse) == 200
                        && ((JsonObject)MicrosoftAuthentication.Response.bodyImpl(minecraftResponse)).has("access_token")) {
                        String minecraftToken = ((JsonObject)MicrosoftAuthentication.Response.bodyImpl(minecraftResponse))
                            .get("access_token")
                            .getAsString();
                        long nowMillis = System.currentTimeMillis();
                        long validityMillis = ((JsonObject)MicrosoftAuthentication.Response.bodyImpl(minecraftResponse)).get("expires_in").getAsLong()
                            * 1000L;
                        long expiresAt = nowMillis + validityMillis;
                        Object profileResponse = getJson("https://api.minecraftservices.com/minecraft/profile", minecraftToken);
                        if (MicrosoftAuthentication.Response.statusImpl(profileResponse) == 404) {
                            throw Exceptions.rethrow(new MicrosoftAuthentication.AuthException("На этом аккаунте нет Minecraft"));
                        } else if (MicrosoftAuthentication.Response.statusImpl(profileResponse) == 200
                            && ((JsonObject)MicrosoftAuthentication.Response.bodyImpl(profileResponse)).has("id")) {
                            UUID profileId = UUID.fromString(
                                ((JsonObject)MicrosoftAuthentication.Response.bodyImpl(profileResponse))
                                    .get("id")
                                    .getAsString()
                                    .replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5")
                            );
                            String profileName = ((JsonObject)MicrosoftAuthentication.Response.bodyImpl(profileResponse)).get("name").getAsString();
                            MicrosoftAuthentication.Secret secret = new MicrosoftAuthentication.Secret((String)refreshToken, minecraftToken, expiresAt);
                            return new MicrosoftAuthentication.Profile(profileId, profileName, secret);
                        } else {
                            throw Exceptions.rethrow(new MicrosoftAuthentication.AuthException("Не удалось получить профиль Minecraft"));
                        }
                    } else {
                        throw Exceptions.rethrow(new MicrosoftAuthentication.AuthException("Сервер Minecraft не принял вход"));
                    }
                } else {
                    throw Exceptions.rethrow(new MicrosoftAuthentication.AuthException("Xbox не выдал доступ к Minecraft"));
                }
            } else {
                throw Exceptions.rethrow(new MicrosoftAuthentication.AuthException("Xbox Live не принял вход"));
            }


        }

        public static Object xstsErrorMessage(Object response) {
            boolean hasErrorCode = ((JsonObject)response).has("XErr");
            long errorCode;
            if (hasErrorCode) {
                errorCode = ((JsonObject)response).get("XErr").getAsLong();
            } else {
                errorCode = 0L;
            }

            if (Long.compare(errorCode, 2148916233L) == 0) {
                return "У Microsoft-аккаунта нет профиля Xbox";
            } else if (Long.compare(errorCode, 2148916235L) == 0) {
                return "Xbox Live недоступен в этой стране";
            } else if (Long.compare(errorCode, 2148916236L) == 0 || Long.compare(errorCode, 2148916237L) == 0) {
                return "Аккаунт требует подтверждения возраста";
            } else {
                return Long.compare(errorCode, 2148916238L) == 0 ? "Детский аккаунт: добавьте его в семью Microsoft" : "Xbox отказал в доступе";
            }
        }

        public static Object postJson(Object endpoint, Object body, Object bearerToken) {
            Builder requestBuilder = HttpRequest.newBuilder(URI.create((String)endpoint))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");
            BodyPublisher bodyPublisher = BodyPublishers.ofString(((JsonObject)body).toString());
            Builder postRequest = requestBuilder.POST(bodyPublisher);
            if (bearerToken != null) {
                String authorization = ("Bearer " + bearerToken);
                postRequest.header("Authorization", authorization);
            }

            return MicrosoftAuthentication.sendRequest(postRequest, endpoint);
        }

        public static Object getJson(Object endpoint, Object bearerToken) {
            Builder requestBuilder = HttpRequest.newBuilder(URI.create((String)endpoint));
            String authorization = ("Bearer " + bearerToken);
            return MicrosoftAuthentication.sendRequest(requestBuilder.header("Authorization", authorization).GET(), endpoint);
        }
    }

    public record DeviceCode(String userCode, String deviceCode, int interval, long expiresAt) {
        public URI page() {
            return (URI)pageImpl(this);
        }

        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public String userCode() {
            return (String)userCodeImpl(this);
        }

        public String deviceCode() {
            return (String)deviceCodeImpl(this);
        }

        public int interval() {
            return intervalImpl(this);
        }

        public long expiresAt() {
            return expiresAtImpl(this);
        }

        private static String recordString(MicrosoftAuthentication.DeviceCode record) {
            return RecordSupport.toString(
                record, MicrosoftAuthentication.DeviceCode.class, "userCode;deviceCode;interval;expiresAt", "1:userCode\n1:deviceCode\n1:interval\n1:expiresAt"
            );
        }

        private static int recordHash(MicrosoftAuthentication.DeviceCode record) {
            return RecordSupport.hashCode(
                record, MicrosoftAuthentication.DeviceCode.class, "userCode;deviceCode;interval;expiresAt", "1:userCode\n1:deviceCode\n1:interval\n1:expiresAt"
            );
        }

        private static boolean recordEquals(MicrosoftAuthentication.DeviceCode record, Object other) {
            return RecordSupport.equals(
                record,
                other,
                MicrosoftAuthentication.DeviceCode.class,
                "userCode;deviceCode;interval;expiresAt",
                "1:userCode\n1:deviceCode\n1:interval\n1:expiresAt"
            );
        }

        public static Object deviceCodeImpl(Object instance) {
            return ((MicrosoftAuthentication.DeviceCode)instance).deviceCode;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((MicrosoftAuthentication.DeviceCode)instance, other);
        }

        public static long expiresAtImpl(Object instance) {
            return ((MicrosoftAuthentication.DeviceCode)instance).expiresAt;
        }

        public static int hashCodeImpl(Object instance) {
            return recordHash((MicrosoftAuthentication.DeviceCode)instance);
        }

        public static int intervalImpl(Object instance) {
            return ((MicrosoftAuthentication.DeviceCode)instance).interval;
        }

        public static Object pageImpl(Object instance) {
            String userCode = ((MicrosoftAuthentication.DeviceCode)instance).userCode;
            return URI.create(("https://www.microsoft.com/link?otc=" + userCode));
        }

        public static Object toStringImpl(Object instance) {
            return recordString((MicrosoftAuthentication.DeviceCode)instance);
        }

        public static Object userCodeImpl(Object instance) {
            return ((MicrosoftAuthentication.DeviceCode)instance).userCode;
        }
    }

    public record Profile(UUID id, String name, MicrosoftAuthentication.Secret secret) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public UUID id() {
            return (UUID)idImpl(this);
        }

        public String name() {
            return (String)nameImpl(this);
        }

        public MicrosoftAuthentication.Secret secret() {
            return (MicrosoftAuthentication.Secret)secretImpl(this);
        }

        private static String recordString(MicrosoftAuthentication.Profile record) {
            return RecordSupport.toString(record, MicrosoftAuthentication.Profile.class, "id;name;secret", "1:id\n1:name\n1:secret");
        }

        private static int recordHash(MicrosoftAuthentication.Profile record) {
            return RecordSupport.hashCode(record, MicrosoftAuthentication.Profile.class, "id;name;secret", "1:id\n1:name\n1:secret");
        }

        private static boolean recordEquals(MicrosoftAuthentication.Profile record, Object other) {
            return RecordSupport.equals(record, other, MicrosoftAuthentication.Profile.class, "id;name;secret", "1:id\n1:name\n1:secret");
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((MicrosoftAuthentication.Profile)instance, other);
        }

        public static int hashCodeImpl(Object instance) {
            return recordHash((MicrosoftAuthentication.Profile)instance);
        }

        public static Object idImpl(Object instance) {
            return ((MicrosoftAuthentication.Profile)instance).id;
        }

        public static Object nameImpl(Object instance) {
            return ((MicrosoftAuthentication.Profile)instance).name;
        }

        public static Object secretImpl(Object instance) {
            return ((MicrosoftAuthentication.Profile)instance).secret;
        }

        public static Object toStringImpl(Object instance) {
            return recordString((MicrosoftAuthentication.Profile)instance);
        }
    }

    public record Response(int status, JsonObject body) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public int status() {
            return statusImpl(this);
        }

        public JsonObject body() {
            return (JsonObject)bodyImpl(this);
        }

        private static String recordString(MicrosoftAuthentication.Response record) {
            return RecordSupport.toString(record, MicrosoftAuthentication.Response.class, "status;body", "1:status\n1:body");
        }

        private static int recordHash(MicrosoftAuthentication.Response record) {
            return RecordSupport.hashCode(record, MicrosoftAuthentication.Response.class, "status;body", "1:status\n1:body");
        }

        private static boolean recordEquals(MicrosoftAuthentication.Response record, Object other) {
            return RecordSupport.equals(record, other, MicrosoftAuthentication.Response.class, "status;body", "1:status\n1:body");
        }

        public static Object bodyImpl(Object instance) {
            return ((MicrosoftAuthentication.Response)instance).body;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((MicrosoftAuthentication.Response)instance, other);
        }

        public static int hashCodeImpl(Object instance) {
            return recordHash((MicrosoftAuthentication.Response)instance);
        }

        public static int statusImpl(Object instance) {
            return ((MicrosoftAuthentication.Response)instance).status;
        }

        public static Object toStringImpl(Object instance) {
            return recordString((MicrosoftAuthentication.Response)instance);
        }
    }

    public record Secret(String refreshToken, String accessToken, long expiresAt) {
        public boolean fresh() {
            return freshImpl(this);
        }

        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public String refreshToken() {
            return (String)refreshTokenImpl(this);
        }

        public String accessToken() {
            return (String)accessTokenImpl(this);
        }

        public long expiresAt() {
            return expiresAtImpl(this);
        }

        private static String recordString(MicrosoftAuthentication.Secret record) {
            return RecordSupport.toString(
                record, MicrosoftAuthentication.Secret.class, "refreshToken;accessToken;expiresAt", "1:refreshToken\n1:accessToken\n1:expiresAt"
            );
        }

        private static int recordHash(MicrosoftAuthentication.Secret record) {
            return RecordSupport.hashCode(
                record, MicrosoftAuthentication.Secret.class, "refreshToken;accessToken;expiresAt", "1:refreshToken\n1:accessToken\n1:expiresAt"
            );
        }

        private static boolean recordEquals(MicrosoftAuthentication.Secret record, Object other) {
            return RecordSupport.equals(
                record, other, MicrosoftAuthentication.Secret.class, "refreshToken;accessToken;expiresAt", "1:refreshToken\n1:accessToken\n1:expiresAt"
            );
        }

        public static Object accessTokenImpl(Object instance) {
            return ((MicrosoftAuthentication.Secret)instance).accessToken;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((MicrosoftAuthentication.Secret)instance, other);
        }

        public static long expiresAtImpl(Object instance) {
            return ((MicrosoftAuthentication.Secret)instance).expiresAt;
        }

        public static boolean freshImpl(Object instance) {
            long nowMillis = System.currentTimeMillis();
            long refreshDeadline = ((MicrosoftAuthentication.Secret)instance).expiresAt - 300000L;
            int comparison = Long.compare(nowMillis, refreshDeadline);
            return comparison < 0;
        }

        public static int hashCodeImpl(Object instance) {
            return recordHash((MicrosoftAuthentication.Secret)instance);
        }

        public static Object refreshTokenImpl(Object instance) {
            return ((MicrosoftAuthentication.Secret)instance).refreshToken;
        }

        public static Object toStringImpl(Object instance) {
            return recordString((MicrosoftAuthentication.Secret)instance);
        }
    }
}
