package zako.opt.bench;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import lombok.Generated;
import ru.veylance.client.util.Exceptions;
import zako.opt.gl.GpuTimers;

public final class GpuLoad {
    private static volatile double value = -1.0;
    private static volatile boolean failed;
    private static boolean started;

    public static double get() {
        if (!started) {
            started = true;
            start();
        }

        return failed ? GpuTimers.utilization() : value;
    }

    private static void start() {
        if (!System.getProperty("os.name", "").startsWith("Windows")) {
            failed = true;
        } else {
            Thread t = new Thread(((Runnable)(() -> { GpuLoad.lmb_start_0(); })), "ZakoOpt GPU load");
            t.setDaemon(true);
            t.start();
        }
    }

    @Generated
    private GpuLoad() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static void lmb_start_0() {
        try {
            try {
                Process p = new ProcessBuilder(
                        "typeperf", "\\GPU Engine(pid_" + ProcessHandle.current().pid() + "_*engtype_3D)\\Utilization Percentage", "-si", "1"
                    )
                    .redirectErrorStream(true)
                    .start();
                Runtime runtime = Runtime.getRuntime();
                Objects.requireNonNull(p);
                runtime.addShutdownHook(new Thread(makeRunnable179(p)));

                String line;
                try (BufferedReader in = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                    while ((line = in.readLine()) != null) {
                        String[] cells = line.split("\",\"");
                        double sum = 0.0;
                        int parsed = 0;

                        for (int i = 1; i < cells.length; i++) {
                            try {
                                sum += Double.parseDouble(cells[i].replace("\"", "").trim());
                                parsed++;
                            } catch (NumberFormatException numberFormatException) {
                            }
                        }

                        if (parsed > 0) {
                            value = Math.min(100.0, sum);
                        }
                    }
                }
            } catch (Throwable failure2) {
                if (!(failure2 instanceof Exception runtime)) {
                    throw Exceptions.rethrow(failure2);
                }
            }

            failed = true;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static Runnable makeRunnable179(Process process) {
        return () -> { process.destroy(); };
    }

}
