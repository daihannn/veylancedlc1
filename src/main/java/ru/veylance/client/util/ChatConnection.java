package ru.veylance.client.util;

import com.google.gson.Gson;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.List;
import javax.net.ssl.*;

final class ChatConnection implements AutoCloseable {
    static final String HOST = "51.68.179.68";
    record Request(String nick, String channel, String to, String text, IrcPresence.Info profile) {
        Request(String nick, String channel, String to, String text) { this(nick,channel,to,text,null); }
    }
    record Event(long id, String channel, String sender, String to, String text, long at) {}
    record Reply(List<String> users, List<Event> events, String error, java.util.Map<String,IrcPresence.Info> profiles) {}
    private static final Gson JSON = new Gson();
    private final SSLSocket socket;
    private final BufferedReader reader;
    private final Writer writer;

    ChatConnection() throws Exception {
        this(8443);
    }

    private static SSLContext cached;

    private static synchronized SSLContext tls() throws Exception {
        if (cached != null) return cached;
        KeyStore trust = KeyStore.getInstance("PKCS12");
        trust.load(null, null);
        try (InputStream in = ChatConnection.class.getResourceAsStream("/veylance-chat.pem")) {
            var cert = (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(in);
            cert.checkValidity();
            trust.setCertificateEntry("chat", cert);
        }
        var manager = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        manager.init(trust);
        var context = SSLContext.getInstance("TLS");
        context.init(null, manager.getTrustManagers(), null);
        cached = context;
        return context;
    }

    ChatConnection(int port) throws Exception {
        socket = (SSLSocket) tls().getSocketFactory().createSocket();
        try {
            socket.connect(new InetSocketAddress(HOST, port), 5000);
            socket.setSoTimeout(port == 8444 ? 2500 : 7000);
            socket.startHandshake();
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            writer = new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            socket.close();
            throw e;
        }
    }

    Reply exchange(Request request) throws IOException {
        Reply result = exchange(request, Reply.class);
        if (result.users == null) throw new IOException(result.error);
        return result;
    }

    <T> T exchange(Object request, Class<T> type) throws IOException {
        writer.write(JSON.toJson(request) + "\n");
        writer.flush();
        String line = reader.readLine();
        if (line == null) throw new EOFException("VDS disconnected");
        return JSON.fromJson(line, type);
    }

    public void close() throws IOException {
        socket.close();
    }
}
