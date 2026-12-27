package dev.veylance.misc.DoubleJoiner;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/** Publishes only the local guest bridge. The owner's game connection is untouched. */
public final class VdsTunnel {
    public record Config(String host, int sshPort, String user, int remotePort, Path identity, Path knownHosts) {
        public Config {
            if (host == null || !host.matches("[A-Za-z0-9][A-Za-z0-9.-]{0,252}")
                || user == null || !user.matches("[a-z_][a-z0-9_-]{0,31}")
                || sshPort < 1 || sshPort > 65535 || remotePort != 0 && (remotePort < 1024 || remotePort > 65535)) {
                throw new IllegalArgumentException("Неверный адрес, пользователь или порт VDS");
            }
            if (identity == null || knownHosts == null) throw new IllegalArgumentException("Не заданы файлы SSH");
            identity = identity.toAbsolutePath().normalize();
            knownHosts = knownHosts.toAbsolutePath().normalize();
        }

        public static Config load(Path file) throws IOException {
            Properties properties = new Properties();
            try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) { properties.load(reader); }
            Path base = file.toAbsolutePath().getParent();
            try {
                return new Config(properties.getProperty("host", ""),
                    Integer.parseInt(properties.getProperty("sshPort", "22")),
                    properties.getProperty("user", ""),
                    Integer.parseInt(properties.getProperty("remotePort", "38473")),
                    base.resolve(required(properties, "identityFile")),
                    base.resolve(required(properties, "knownHostsFile")));
            } catch (IllegalArgumentException e) { throw new IOException("Неверный doublejoin-vds.properties: " + e.getMessage(), e); }
        }

        private static String required(Properties properties, String name) {
            String value = properties.getProperty(name, "").strip();
            if (value.isEmpty()) throw new IllegalArgumentException("Не задано " + name);
            return value;
        }

        public String address() { return host + ":" + remotePort; }

        public List<String> command(int localPort) throws IOException {
            if (localPort < 1024 || localPort > 65535) throw new IllegalArgumentException("Неверный локальный порт");
            if (!Files.isRegularFile(identity) || !Files.isRegularFile(knownHosts))
                throw new IOException("Не найден ключ SSH или файл закреплённого ключа VDS");
            String ssh = findSsh();
            return List.of(ssh, "-v", "-n", "-N", "-T", "-p", Integer.toString(sshPort),
                "-i", identity.toString(), "-o", "BatchMode=yes", "-o", "IdentitiesOnly=yes",
                "-o", "StrictHostKeyChecking=yes", "-o", "UserKnownHostsFile=" + knownHosts,
                "-o", "ExitOnForwardFailure=yes", "-o", "ConnectTimeout=12",
                "-o", "ConnectionAttempts=1", "-o", "ServerAliveInterval=15", "-o", "ServerAliveCountMax=3",
                "-R", "0.0.0.0:" + remotePort + ":127.0.0.1:" + localPort, user + "@" + host);
        }

        private static String findSsh() throws IOException {
            String windows = System.getenv("WINDIR");
            if (windows != null) {
                Path bundled = Path.of(windows, "System32", "OpenSSH", "ssh.exe");
                if (Files.isRegularFile(bundled)) return bundled.toString();
            }
            for (String candidate : List.of("ssh.exe", "ssh")) {
                try {
                    Process p = new ProcessBuilder(windows == null ? "which" : "where", candidate)
                        .redirectErrorStream(true).start();
                    String result = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
                    if (p.waitFor(2, TimeUnit.SECONDS) && p.exitValue() == 0 && !result.isBlank())
                        return result.lines().findFirst().orElse(result).strip();
                } catch (Exception ignored) { }
            }
            throw new IOException("OpenSSH Client не установлен");
        }

        public String cmdCommand(int localPort) throws IOException {
            var parts = new ArrayList<String>();
            for (String arg : command(localPort)) {
                if (arg.chars().anyMatch(c -> c == '"' || c == '%' || c == '!' || c == '^'
                    || c == '&' || c == '|' || c == '<' || c == '>' || Character.isISOControl(c))) {
                    throw new IOException("Путь содержит специальные символы CMD; используй кнопку запуска туннеля");
                }
                parts.add('"' + arg + '"');
            }
            return String.join(" ", parts);
        }
    }

    public record Event(long generation, String type, String address, String message) {}
    private static final class Session {
        final long generation;
        volatile Process process;
        volatile boolean cancelled, ready;
        Session(long generation) { this.generation = generation; }
    }
    private Session current;
    private long generation;

    public synchronized boolean active() { return current != null && !current.cancelled; }
    public synchronized boolean idle() { return current == null; }
    public synchronized boolean ready() { return active() && current.ready && current.process != null && current.process.isAlive(); }
    private synchronized boolean isCurrent(Session session) { return current == session && !session.cancelled; }

    public synchronized long start(Config config, int localPort, Consumer<Event> listener) {
        if (current != null) throw new IllegalStateException("Предыдущий SSH-туннель ещё закрывается");
        Session session = new Session(++generation);
        current = session;
        Thread.ofVirtual().name("DoubleJoiner-VDS").start(() -> run(session, config, localPort, listener));
        return session.generation;
    }

    public synchronized void stop() {
        Session session;
        session = current;
        if (session == null) return;
        session.cancelled = true;
        terminate(session.process);
        current = null;
    }

    private static void terminate(Process child) {
        if (child == null || !child.isAlive()) return;
        child.destroy();
        try { if (!child.waitFor(2, TimeUnit.SECONDS)) child.destroyForcibly(); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); child.destroyForcibly(); }
    }

    private void run(Session session, Config config, int localPort, Consumer<Event> listener) {
        String lastError = "SSH завершился до подтверждения туннеля";
        try {
            if (!isCurrent(session)) return;
            var builder = new ProcessBuilder(config.command(localPort))
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectInput(ProcessBuilder.Redirect.from(Path.of(System.getenv("WINDIR") == null ? "/dev/null" : "NUL").toFile()));
            Process child = builder.start();
            session.process = child;
            if (!isCurrent(session)) { terminate(child); return; }
            Thread.ofVirtual().name("DoubleJoiner-VDS-timeout").start(() -> {
                try {
                    Thread.sleep(20_000);
                    if (isCurrent(session) && !session.ready) terminate(child);
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
            try (var reader = child.errorReader(StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null && isCurrent(session)) {
                    if (line.length() > 4096) continue;
                    int assignedPort = config.remotePort();
                    boolean forwardConfirmed = config.remotePort() != 0
                        && line.contains("remote forward success for: listen 0.0.0.0:" + config.remotePort() + ",");
                    if (config.remotePort() == 0) {
                        var allocated = java.util.regex.Pattern.compile("Allocated port ([0-9]{1,5}) for remote forward to").matcher(line);
                        if (allocated.find()) {
                            assignedPort = Integer.parseInt(allocated.group(1));
                            forwardConfirmed = assignedPort >= 1024 && assignedPort <= 65535;
                        }
                    }
                    if (forwardConfirmed && !session.ready) {
                        if (!isCurrent(session) || !child.isAlive()) break;
                        session.ready = true;
                        listener.accept(new Event(session.generation, "ready", config.host() + ":" + assignedPort, ""));
                    }
                    if (!line.startsWith("debug")) lastError = line;
                }
            }
            if (isCurrent(session)) {
                int exit = child.waitFor();
                listener.accept(new Event(session.generation, "error", "", "SSH exit " + exit + ": " + lastError));
            }
        } catch (Exception e) {
            if (isCurrent(session)) listener.accept(new Event(session.generation, "error", "",
                e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
        } finally {
            terminate(session.process);
            synchronized (this) { if (current == session) current = null; }
            listener.accept(new Event(session.generation, "stopped", "", ""));
        }
    }
}
