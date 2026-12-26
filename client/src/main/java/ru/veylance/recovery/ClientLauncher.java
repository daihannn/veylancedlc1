package ru.veylance.recovery;

import java.io.PrintWriter;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ClientLauncher {
    private ClientLauncher() {
    }

    public static void main(String[] arguments) {
        try {
            RuntimeModuleProbe.start();
            Class.forName("net.fabricmc.loader.impl.launch.knot.KnotClient").getMethod("main", String[].class).invoke(null, arguments);
        } catch (Throwable err2) {
            Throwable failure = err2;

            while (failure instanceof InvocationTargetException) {
                InvocationTargetException wrapped = (InvocationTargetException)failure;
                if (wrapped.getCause() == null) {
                    break;
                }

                failure = wrapped.getCause();
            }

            Path report = Path.of("logs", "recovery-startup-error.log").toAbsolutePath();

            try {
                Files.createDirectories(report.getParent());

                try (PrintWriter output = new PrintWriter(Files.newBufferedWriter(report, StandardCharsets.UTF_8))) {
                    failure.printStackTrace(output);
                }
            } catch (Throwable writeFailure) {
                failure.addSuppressed(writeFailure);
            }

            failure.printStackTrace(System.err);
            System.err.println("Recovery startup report: " + report);
            System.exit(1);
        }
    }
}
