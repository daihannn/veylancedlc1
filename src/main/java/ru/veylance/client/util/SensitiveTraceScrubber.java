package ru.veylance.client.util;

import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/** Removes server/bridge address traces from client logs, traces and local configs. */
public final class SensitiveTraceScrubber {
    private static final Pattern IPV4 = Pattern.compile("(?<![0-9])(?:[0-9]{1,3}\\.){3}[0-9]{1,3}(?::[0-9]{1,5})?(?![0-9])");
    private static final Pattern HOST = Pattern.compile("(?i)\\b(?:funtime\\.su|spookytime\\.su|dexland\\.org)(?::\\d{1,5})?");
    private static final String[] SENSITIVE = {
        "doublejoiner", "doublejoin", "double join", "127.0.0.1", "38473",
        "funtime.su", "spookytime.su", "dexland.org"
    };
    private static final String[] TEXT_EXTENSIONS = {
        ".log", ".txt", ".json", ".jsonl", ".csv", ".properties", ".cfg", ".toml",
        ".yml", ".yaml", ".conf", ".ps1", ".ini"
    };

    private SensitiveTraceScrubber() {}

    public static boolean isSensitiveMessage(String text) {
        if (text == null || text.isEmpty()) return false;
        String lower = text.toLowerCase(Locale.ROOT);
        for (String word : SENSITIVE) {
            if (lower.contains(word)) return true;
        }
        return false;
    }

    public static String redact(String text) {
        if (text == null || text.isEmpty()) return text;
        String out = IPV4.matcher(text).replaceAll("[hidden]");
        return HOST.matcher(out).replaceAll("[hidden]");
    }

    public static String sanitizeLogLine(String line, boolean dropSensitive) {
        if (line == null) return null;
        if (dropSensitive && isSensitiveMessage(line)) return null;
        return redact(line);
    }

    public static void clearClipboard() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.keyboardHandler != null) mc.keyboardHandler.setClipboard("");
        } catch (Throwable ignored) {}
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(""), null);
        } catch (Throwable ignored) {}
    }

    public static void clearChat() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.gui != null && mc.gui.hud != null && mc.gui.hud.getChat() != null) {
                mc.gui.hud.getChat().clearMessages(true);
                mc.gui.hud.getChat().getRecentChat().clear();
            }
        } catch (Throwable ignored) {}
    }

    public static void scrubAll() {
        clearClipboard();
        clearChat();
        Path root = gameDir();
        if (root == null) return;
        try {
            Path veylance = root.resolve("config").resolve("veylance");
            Files.deleteIfExists(veylance.resolve("doublejoiner-tunnel.txt"));
            Files.deleteIfExists(veylance.resolve("doublejoiner-tunnel.json"));
            deleteTree(veylance.resolve("doublejoin-runtime"));
        } catch (Throwable ignored) {}

        scrubGzipDirectory(root.resolve("logs"));
        scrubTree(root.resolve("logs"), true, true);
        scrubTree(root.resolve("crash-reports"), true, true);
        scrubTree(root.resolve("config"), false, false);
        try {
            Files.deleteIfExists(root.resolve("veylance-bots-trace.log"));
        } catch (Throwable ignored) {}
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(root, "*.log")) {
            for (Path file : stream) scrubFile(file, true, true);
        } catch (Throwable ignored) {}
        for (String name : new String[]{"options.txt", "command_history.txt"}) {
            scrubFile(root.resolve(name), false, false);
        }
    }

    private static Path gameDir() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.gameDirectory != null) return mc.gameDirectory.toPath();
        } catch (Throwable ignored) {}
        try {
            return FabricLoader.getInstance().getGameDir();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void deleteTree(Path dir) {
        if (dir == null || !Files.exists(dir)) return;
        try (var walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder()).forEach(path -> {
                try { Files.deleteIfExists(path); } catch (IOException ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    private static void scrubTree(Path dir, boolean dropSensitiveLines, boolean includeGzip) {
        if (dir == null || !Files.isDirectory(dir)) return;
        try (var walk = Files.walk(dir)) {
            walk.filter(Files::isRegularFile).forEach(file -> {
                // Connection settings and pinned SSH host keys are operational data, not logs.
                Path relative = dir.relativize(file);
                if (!dropSensitiveLines && (relative.equals(Path.of("veylance", "doublejoin-vds.properties"))
                    || relative.startsWith(Path.of("veylance", "vds")))) return;
                String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
                if (name.endsWith(".gz")) {
                    if (includeGzip) scrubGzipFile(file, dropSensitiveLines);
                    return;
                }
                if (!name.endsWith(".log") && !hasTextExtension(name)) return;
                scrubFile(file, dropSensitiveLines, true);
            });
        } catch (Throwable ignored) {}
    }

    private static boolean hasTextExtension(String name) {
        for (String ext : TEXT_EXTENSIONS) if (name.endsWith(ext)) return true;
        return false;
    }

    private static void scrubFile(Path file, boolean dropSensitiveLines, boolean skipLarge) {
        if (file == null) return;
        try {
            if (!Files.isRegularFile(file)) return;
            if (skipLarge && Files.size(file) > 32L * 1024L * 1024L) return;
            String text = Files.readString(file, StandardCharsets.UTF_8);
            String cleaned = cleanText(text, dropSensitiveLines);
            if (!cleaned.equals(text)) {
                Files.writeString(file, cleaned, StandardCharsets.UTF_8,
                    StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
            }
        } catch (Throwable ignored) {}
    }

    private static String cleanText(String text, boolean dropSensitiveLines) {
        if (text == null) return "";
        String[] lines = text.split("\\r?\\n", -1);
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < lines.length; i++) {
            String cleaned = sanitizeLogLine(lines[i], dropSensitiveLines);
            if (cleaned == null) continue;
            if (out.length() > 0) out.append('\n');
            out.append(cleaned);
        }
        if (text.endsWith("\n") && out.length() > 0) out.append('\n');
        return out.toString();
    }

    private static void scrubGzipDirectory(Path dir) {
        if (dir == null || !Files.isDirectory(dir)) return;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, "*.log.gz")) {
            for (Path file : stream) scrubGzipFile(file, true);
        } catch (Throwable ignored) {}
    }

    private static void scrubGzipFile(Path file, boolean dropSensitiveLines) {
        try {
            if (!Files.isRegularFile(file) || Files.size(file) > 64L * 1024L * 1024L) return;
            byte[] compressed = Files.readAllBytes(file);
            String text;
            try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
                text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            String cleaned = cleanText(text, dropSensitiveLines);
            if (cleaned.equals(text)) return;
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (GZIPOutputStream out = new GZIPOutputStream(bytes)) {
                out.write(cleaned.getBytes(StandardCharsets.UTF_8));
            }
            Files.write(file, bytes.toByteArray(), StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        } catch (Throwable ignored) {}
    }
}
