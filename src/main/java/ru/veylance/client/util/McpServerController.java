package ru.veylance.client.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Controls the optional local Streamable HTTP MCP bridge for the Scripts screen. */
public final class McpServerController {
    public static final String ENDPOINT = "http://127.0.0.1:8765/mcp";
    private static Process process;
    private static String lastMessage = "MCP выключен";

    private McpServerController() {}

    public static synchronized boolean running() {
        return process != null && process.isAlive();
    }

    public static synchronized String message() {
        if (running()) return "MCP: " + ENDPOINT;
        return lastMessage;
    }

    public static synchronized void start() {
        if (running()) {
            lastMessage = "MCP уже запущен: " + ENDPOINT;
            return;
        }
        Path script = findScript();
        if (script == null) {
            lastMessage = "MCP: server.py не найден";
            return;
        }
        try {
            process = new ProcessBuilder(List.of("python", script.toString(), "--http"))
                .directory(script.getParent().getParent().getParent().toFile())
                .redirectErrorStream(true)
                .start();
            lastMessage = "MCP запущен: " + ENDPOINT;
        } catch (IOException error) {
            lastMessage = "MCP: не удалось запустить Python";
            process = null;
        }
    }

    private static Path findScript() {
        Path current = Path.of(System.getProperty("user.dir", ".")).toAbsolutePath();
        for (Path p = current; p != null; p = p.getParent()) {
            Path candidate = p.resolve("tools/mcp/server.py");
            if (Files.isRegularFile(candidate)) return candidate;
        }
        return null;
    }
}
