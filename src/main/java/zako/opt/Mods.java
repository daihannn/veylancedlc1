package zako.opt;

import java.lang.StackWalker.StackFrame;
import java.nio.file.Path;
import java.security.CodeSource;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Generated;
import ru.veylance.client.util.Exceptions;

public final class Mods {
    private static final Set<String> OURS = Set.of("minecraft", "java", "fabricloader", "fabric-api", "mixinextras", "zakoopt", "veylance");
    private static final Pattern HANDLER = Pattern.compile("^[a-zA-Z]+\\$[a-z0-9]+\\$([a-z][a-z0-9_-]*)\\$");
    private static Map<Path, String> byPath;

    public static String owner(Class<?> type) {
        try {
            CodeSource source = type.getProtectionDomain().getCodeSource();
            if (source != null && source.getLocation() != null) {
                try {
                    return name(paths().get(normalize(Path.of(source.getLocation().toURI()))));
                } catch (Throwable failure) {
                    if (failure instanceof Exception ex) {
                        return null;
                    } else {
                        throw Exceptions.rethrow(failure);
                    }
                }
            } else {
                return null;
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static String owner(StackFrame frame) {
        String name = owner(frame.getDeclaringClass());
        if (name != null) {
            return name;
        }

        Matcher m = HANDLER.matcher(frame.getMethodName());
        return m.find() ? name(m.group(1)) : null;
    }

    private static String name(String mod) {
        if (mod == null) {
            return null;
        }

        String id = Platform.loader().root(mod);
        return !OURS.contains(id) && !id.startsWith("fabric-") ? Platform.loader().name(id) : null;
    }

    private static Map<Path, String> paths() {
        if (byPath == null) {
            byPath = Platform.loader().paths();
        }

        return byPath;
    }

    private static Path normalize(Path path) {
        return path.toAbsolutePath().normalize();
    }

    @Generated
    private Mods() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
