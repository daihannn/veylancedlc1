package zako.opt;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.Filter.Result;
import org.apache.logging.log4j.core.appender.FileAppender;
import org.apache.logging.log4j.core.appender.FileAppender.Builder;
import org.apache.logging.log4j.core.appender.rewrite.RewriteAppender;
import org.apache.logging.log4j.core.appender.rewrite.RewritePolicy;
import org.apache.logging.log4j.core.config.AppenderRef;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.apache.logging.log4j.core.filter.AbstractFilter;
import org.apache.logging.log4j.core.impl.Log4jLogEvent;
import org.apache.logging.log4j.core.layout.PatternLayout;
import org.apache.logging.log4j.message.Message;
import org.apache.logging.log4j.message.SimpleMessage;
import ru.veylance.client.util.Exceptions;
import ru.veylance.client.util.SensitiveTraceScrubber;

public final class LogSanitizer {
    private static final AtomicBoolean INSTALLED = new AtomicBoolean();
    private static final Pattern LOADING_MODS = Pattern.compile("^(.*Loading )(\\d+)( mods:.*)$");
    private static final Pattern PATH_VEYLANCE = Pattern.compile("(?i)[a-z]:[/\\\\]veylance[/\\\\][^/\\\\\\s]+[/\\\\](?:game[/\\\\])?");
    private static final String[] BLOCKED_LOGGER_PREFIXES = new String[]{
        "veylance",
        "zakoopt",
        "client.ru.veylance",
        "zako.opt",
        "viafabricplus",
        "com.viaversion",
        "de.florianreuth",
        "net.raphimc",
        "viaversion",
        "viabackwards",
        "vialegacy",
        "viaaprilfools"
    };
    private static final String[] BLOCKED_MESSAGE_SUBSTRINGS = new String[]{
        "nxguard",
        "nxguaard",
        "veylance",
        "zakoopt",
        "jvm.dll",
        "nvm.dll",
        "nxruntime",
        "nxseal",
        "nxboot",
        "nbvmrun",
        "vmstructs",
        "signaldispatcher",
        "unsafeaccess",
        "client.ru.veylance",
        "client/ru/veylance",
        "zako.opt.",
        "zako/opt/",
        "cpu tuning:",
        "gpu tuning:",
        "best cores:",
        "monitor refresh rate",
        "occlusion culling",
        "immediate ring test",
        "python launcher unavailable",
        "veylance-music-covers",
        "uniformbuffermanager$globaluniforms",
        "duplicate sprite minecraft:entity/chest/",
        "loading block connection mappings",
        "viaversion detected",
        "highest supported version by the proxy",
        "finished mapping loading",
        "viafabricplus",
        "loading translations...",
        "registering protocols..."
    };
    private static final String[] HIDDEN_PACK_IDS = new String[]{
        "veylance",
        "viafabricplus",
        "com_viaversion_viaaprilfools-common",
        "com_viaversion_viabackwards-common",
        "com_viaversion_viaversion-common",
        "net_raphimc_vialegacy"
    };

    private LogSanitizer() {
    }

    public static void install() {
        if (INSTALLED.compareAndSet(false, true)) {
            try {
                LoggerContext ctx = (LoggerContext)LogManager.getContext(false);
                if (ctx == null) {
                    return;
                }

                Configuration cfg = ctx.getConfiguration();
                if (cfg == null) {
                    return;
                }

                LoggerConfig root = cfg.getRootLogger();
                if (root == null) {
                    return;
                }

                Map<String, Appender> existing = root.getAppenders();
                List<String> oldNames = new ArrayList<>(existing.keySet());
                List<String> keptTargets = new ArrayList<>();
                Appender origFile = existing.get("File");
                if (origFile != null) {
                    root.removeAppender("File");

                    try {
                        origFile.stop();
                    } catch (Throwable err) {
                    }
                }

                Path mainLog = Path.of("logs", "latest.log");
                Path gameDir = Path.of("game");
                Path gameLog = Files.isDirectory(gameDir) ? gameDir.resolve("logs").resolve("latest.log") : null;
                sanitizeExistingStartupHeader(mainLog, gameLog);
                PatternLayout layout = PatternLayout.newBuilder()
                    .withPattern("[%d{HH:mm:ss}] [%t/%level]: %msg{nolookups}%n")
                    .withCharset(StandardCharsets.UTF_8)
                    .withConfiguration(cfg)
                    .build();
                FileAppender cleanFile = ((Builder)((Builder)((Builder)((Builder)FileAppender.newBuilder().setName("CleanFile"))
                                .withFileName(mainLog.toString())
                                .withAppend(true)
                                .withImmediateFlush(true))
                            .setLayout(layout))
                        .setConfiguration(cfg))
                    .build();
                cleanFile.start();
                cfg.addAppender(cleanFile);
                keptTargets.add("CleanFile");
                if (gameLog != null) {
                    FileAppender cleanGameFile = ((Builder)((Builder)((Builder)((Builder)FileAppender.newBuilder().setName("CleanGameFile"))
                                    .withFileName(gameLog.toString())
                                    .withAppend(true)
                                    .withImmediateFlush(true))
                                .setLayout(layout))
                            .setConfiguration(cfg))
                        .build();
                    cleanGameFile.start();
                    cfg.addAppender(cleanGameFile);
                    keptTargets.add("CleanGameFile");
                }

                for (String name : oldNames) {
                    if (!"File".equals(name) && !"CleanRewrite".equals(name)) {
                        Appender app = existing.get(name);
                        if (app != null) {
                            root.removeAppender(name);
                            if (cfg.getAppender(name) == null) {
                                cfg.addAppender(app);
                            }

                            keptTargets.add(name);
                        }
                    }
                }

                LogSanitizer.SanitizingFilter filter = new LogSanitizer.SanitizingFilter();
                filter.start();
                AppenderRef[] refs = new AppenderRef[keptTargets.size()];

                for (int i = 0; i < keptTargets.size(); i++) {
                    refs[i] = AppenderRef.createAppenderRef(keptTargets.get(i), null, null);
                }

                RewriteAppender rewrite = RewriteAppender.createAppender("CleanRewrite", "true", refs, cfg, new LogSanitizer.SanitizingPolicy(), filter);
                if (rewrite != null) {
                    rewrite.start();
                    cfg.addAppender(rewrite);
                    root.addAppender(rewrite, null, null);
                }

                root.addFilter(filter);
                ctx.updateLoggers();
            } catch (Throwable err2) {
            }
        }
    }

    private static void sanitizeExistingStartupHeader(Path mainLog, Path gameLog) {
        try {
            try {
                if (!Files.isRegularFile(mainLog)) {
                    return;
                }

                String cleaned = sanitizeStartupText(Files.readString(mainLog, StandardCharsets.UTF_8));
                Files.createDirectories(mainLog.getParent());
                Files.writeString(mainLog, cleaned, StandardCharsets.UTF_8);
                if (gameLog != null) {
                    Files.createDirectories(gameLog.getParent());
                    Files.writeString(gameLog, cleaned, StandardCharsets.UTF_8);
                }
            } catch (Throwable err) {
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    static String sanitizeStartupText(String raw) {
        try {
            if (raw != null && !raw.isEmpty()) {
                String[] lines = raw.split("\\r?\\n", -1);
                List<String> out = new ArrayList<>(lines.length);
                boolean inModList = false;
                boolean skippingModSubtree = false;
                int modHeaderIdx = -1;
                int origModCount = 0;
                int removedModCount = 0;

                for (int i = 0; i < lines.length; i++) {
                    String line = lines[i];
                    if (i != lines.length - 1 || !line.isEmpty()) {
                        if (inModList) {
                            if (line.startsWith("\t- ")) {
                                String lower = line.toLowerCase(Locale.ROOT);
                                if (!lower.contains("veylance") && !lower.contains("zakoopt")) {
                                    skippingModSubtree = false;
                                    out.add(line);
                                } else {
                                    skippingModSubtree = true;
                                    removedModCount++;
                                }
                                continue;
                            }

                            if (line.startsWith("\t")) {
                                if (skippingModSubtree) {
                                    removedModCount++;
                                } else {
                                    out.add(line);
                                }
                                continue;
                            }

                            inModList = false;
                            skippingModSubtree = false;
                            patchModHeader(out, modHeaderIdx, origModCount, removedModCount);
                        }

                        Matcher lm = LOADING_MODS.matcher(line);
                        if (lm.matches()) {
                            inModList = true;
                            skippingModSubtree = false;
                            modHeaderIdx = out.size();
                            origModCount = Integer.parseInt(lm.group(2));
                            removedModCount = 0;
                            out.add(line);
                        } else {
                            String sanitized = sanitizeLine(line);
                            if (sanitized != null) {
                                out.add(sanitized);
                            }
                        }
                    }
                }

                if (inModList) {
                    patchModHeader(out, modHeaderIdx, origModCount, removedModCount);
                }

                StringBuilder sb = new StringBuilder(raw.length());

                for (String l : out) {
                    sb.append(l).append(System.lineSeparator());
                }

                return sb.toString();
            } else {
                return "";
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static void patchModHeader(List<String> out, int idx, int origCount, int removed) {
        if (idx >= 0 && idx < out.size() && removed > 0) {
            int kept = Math.max(1, origCount - removed);
            Matcher m = LOADING_MODS.matcher(out.get(idx));
            if (m.matches()) {
                out.set(idx, m.group(1) + kept + m.group(3));
            }
        }
    }

    private static String sanitizeLine(String line) {
        if (line == null) {
            return null;
        } else if (SensitiveTraceScrubber.isSensitiveMessage(line)) {
            return null;
        } else {
            String lower = line.toLowerCase(Locale.ROOT);
            if (lower.contains("spongepowered mixin subsystem")) {
                return SensitiveTraceScrubber.redact(cleanPaths(line));
            } else if (lower.contains("reloading resourcemanager:")) {
                return SensitiveTraceScrubber.redact(cleanResourceManagerLine(line));
            } else {
                return isBlockedMessage(lower) ? null : SensitiveTraceScrubber.redact(cleanPaths(line));
            }
        }
    }

    private static boolean isBlockedLogger(String loggerName) {
        if (loggerName != null && !loggerName.isEmpty()) {
            String lower = loggerName.toLowerCase(Locale.ROOT);

            for (String prefix : BLOCKED_LOGGER_PREFIXES) {
                if (lower.startsWith(prefix)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private static boolean isBlockedMessage(String lower) {
        if (lower != null && !lower.isEmpty()) {
            for (String needle : BLOCKED_MESSAGE_SUBSTRINGS) {
                if (lower.contains(needle)) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private static boolean hasBlockedThrowableFrame(Throwable t) {
        if (t == null) {
            return false;
        }

        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());

        for (Throwable cur = t; cur != null && seen.add(cur); cur = cur.getCause()) {
            String msg = cur.getMessage();
            if (msg != null && isBlockedMessage(msg.toLowerCase(Locale.ROOT))) {
                return true;
            }

            for (StackTraceElement ste : cur.getStackTrace()) {
                String cls = ste.getClassName();
                if (cls.startsWith("client.ru.veylance.") || cls.startsWith("zako.opt.")) {
                    return true;
                }
            }
        }

        return false;
    }

    private static boolean stripBootFrames(Throwable t) {
        if (t == null) {
            return false;
        }

        boolean changed = false;
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());

        for (Throwable cur = t; cur != null && seen.add(cur); cur = cur.getCause()) {
            StackTraceElement[] trace = cur.getStackTrace();
            if (trace != null && trace.length > 0) {
                List<StackTraceElement> kept = null;

                for (int i = 0; i < trace.length; i++) {
                    if (trace[i].getClassName().startsWith("jdk.internal.boot.")) {
                        if (kept == null) {
                            kept = new ArrayList<>(trace.length);

                            for (int j = 0; j < i; j++) {
                                kept.add(trace[j]);
                            }
                        }
                    } else if (kept != null) {
                        kept.add(trace[i]);
                    }
                }

                if (kept != null) {
                    cur.setStackTrace(kept.toArray(new StackTraceElement[0]));
                    changed = true;
                }
            }
        }

        return changed;
    }

    private static String cleanResourceManagerLine(String msg) {
        int colon = msg.indexOf("Reloading ResourceManager:");
        if (colon < 0) {
            return msg;
        }

        String prefix = msg.substring(0, colon + "Reloading ResourceManager:".length());
        String rest = msg.substring(colon + "Reloading ResourceManager:".length()).trim();
        if (rest.isEmpty()) {
            return msg;
        }

        String[] parts = rest.split(",\\s*");
        StringBuilder sb = new StringBuilder(msg.length());
        sb.append(prefix).append(' ');
        boolean seenVanilla = false;
        boolean first = true;

        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                String lower = trimmed.toLowerCase(Locale.ROOT);
                if ("vanilla".equals(lower)) {
                    if (seenVanilla) {
                        continue;
                    }

                    seenVanilla = true;
                }

                boolean skip = false;

                for (String hidden : HIDDEN_PACK_IDS) {
                    if (lower.equals(hidden) || lower.contains("veylance") || lower.contains("zakoopt")) {
                        skip = true;
                        break;
                    }
                }

                if (!skip) {
                    if (!first) {
                        sb.append(", ");
                    }

                    sb.append(trimmed);
                    first = false;
                }
            }
        }

        return sb.toString();
    }

    private static String cleanPaths(String text) {
        if (text != null && !text.isEmpty()) {
            return !text.toLowerCase(Locale.ROOT).contains("veylance") ? text : PATH_VEYLANCE.matcher(text).replaceAll(".minecraft/");
        } else {
            return text;
        }
    }

    private static final class SanitizingFilter extends AbstractFilter {
        SanitizingFilter() {
            super(Result.DENY, Result.NEUTRAL);
        }

        private Result check(String loggerName, String msg, Throwable t) {
            if (LogSanitizer.isBlockedLogger(loggerName)) {
                return Result.DENY;
            }

            if (msg != null) {
                if (SensitiveTraceScrubber.isSensitiveMessage(msg)) {
                    return Result.DENY;
                }
                String lower = msg.toLowerCase(Locale.ROOT);
                if (!lower.contains("reloading resourcemanager:") && !lower.contains("spongepowered mixin subsystem") && LogSanitizer.isBlockedMessage(lower)) {
                    return Result.DENY;
                }
            }

            return t != null && LogSanitizer.hasBlockedThrowableFrame(t) ? Result.DENY : Result.NEUTRAL;
        }

        @Override
        public Result filter(LogEvent event) {
            if (event == null) {
                return Result.NEUTRAL;
            }

            Message m = event.getMessage();
            return this.check(event.getLoggerName(), m != null ? m.getFormattedMessage() : null, event.getThrown());
        }

        @Override
        public Result filter(Logger logger, Level level, Marker marker, Message msg, Throwable t) {
            return this.check(logger != null ? logger.getName() : null, msg != null ? msg.getFormattedMessage() : null, t);
        }

        @Override
        public Result filter(Logger logger, Level level, Marker marker, Object msg, Throwable t) {
            return this.check(logger != null ? logger.getName() : null, msg != null ? msg.toString() : null, t);
        }

        @Override
        public Result filter(Logger logger, Level level, Marker marker, String msg, Object... params) {
            if (LogSanitizer.isBlockedLogger(logger != null ? logger.getName() : null)) {
                return Result.DENY;
            }

            if (msg != null) {
                if (SensitiveTraceScrubber.isSensitiveMessage(msg)) {
                    return Result.DENY;
                }
                String lower = msg.toLowerCase(Locale.ROOT);
                if (!lower.contains("reloading resourcemanager:") && !lower.contains("spongepowered mixin subsystem") && LogSanitizer.isBlockedMessage(lower)) {
                    return Result.DENY;
                }
            }

            return Result.NEUTRAL;
        }
    }

    private static final class SanitizingPolicy implements RewritePolicy {
        @Override
        public LogEvent rewrite(LogEvent source) {
            if (source == null) {
                return null;
            }

            Message origMsg = source.getMessage();
            String formatted = origMsg != null ? origMsg.getFormattedMessage() : null;
            String rewritten = formatted;
            if (formatted != null) {
                String lower = formatted.toLowerCase(Locale.ROOT);
                if (lower.contains("reloading resourcemanager:")) {
                    rewritten = LogSanitizer.cleanResourceManagerLine(formatted);
                } else if (lower.contains("veylance")) {
                    rewritten = LogSanitizer.cleanPaths(formatted);
                }
                rewritten = SensitiveTraceScrubber.redact(rewritten);
            }

            Throwable thrown = source.getThrown();
            boolean traceChanged = thrown != null && LogSanitizer.stripBootFrames(thrown);
            boolean msgChanged = formatted != null && !formatted.equals(rewritten);
            if (!msgChanged && !traceChanged) {
                return source;
            }

            org.apache.logging.log4j.core.impl.Log4jLogEvent.Builder obj;
            if (source instanceof Log4jLogEvent) {
                obj = ((Log4jLogEvent)source).asBuilder();
            } else {
                obj = Log4jLogEvent.newBuilder()
                    .setLoggerName(source.getLoggerName())
                    .setMarker(source.getMarker())
                    .setLoggerFqcn(source.getLoggerFqcn())
                    .setLevel(source.getLevel())
                    .setThreadName(source.getThreadName())
                    .setTimeMillis(source.getTimeMillis());
            }

            org.apache.logging.log4j.core.impl.Log4jLogEvent.Builder b = obj;
            if (msgChanged) {
                b.setMessage(new SimpleMessage(rewritten));
            }

            if (traceChanged) {
                b.setThrown(thrown);
                b.setThrownProxy(null);
            }

            return b.build();
        }
    }
}
