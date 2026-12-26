package ru.veylance.client.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LegacyHostsMappingCleanup {
    private static final Object state410;
    private static final String label380 = "$ErrorActionPreference = 'Stop'\n$hostsPath = Join-Path $env:SystemRoot 'System32\\drivers\\etc\\hosts'\n$start = '# local access mapping begin'\n$end = '# local access mapping end'\n$oldStart = '# Veylance UnHook START'\n$oldEnd = '# Veylance UnHook END'\n$lines = [System.Collections.Generic.List[string]]::new()\n$inside = $false\nforeach ($line in [System.IO.File]::ReadAllLines($hostsPath)) {\n    if ($line -eq $start -or $line -eq $oldStart) { $inside = $true; continue }\n    if (($line -eq $end -or $line -eq $oldEnd) -and $inside) { $inside = $false; continue }\n    if (-not $inside) { $lines.Add($line) }\n}\n[System.IO.File]::WriteAllLines($hostsPath, $lines, [System.Text.UTF8Encoding]::new($false))\nipconfig /flushdns | Out-Null\n";

    private LegacyHostsMappingCleanup() {
    }

    public static synchronized void process215() {
        if (evalCheck396()) {
            evalCheck376();
        }
        }

    private static boolean lmb_hasMapping_0(String var0_arg) {
        Object obj = var0_arg;
        return ((String)obj).equals("# local access mapping begin") || ((String)obj).equals("# Veylance UnHook START");
        }

    private static Predicate<String> resolvePredicate111() {
        return ((Predicate)((_p0) -> LegacyHostsMappingCleanup.readValue818((String)_p0)));
    }

    private static String buildText60(byte[] bytes) {
        return new String(bytes);
    }

    public static boolean evalCheck376() {
        Path obj = null;

        label137: {
            boolean obj3;
            label135: {
                try {
                    try {
                        String obj2 = TemporaryClientPaths.nextName();
                        FileAttribute[] fileAttributeArr = new FileAttribute[0];
                        Path path = Files.createTempFile(obj2, ".ps1", fileAttributeArr);
                        obj = path;
                        OpenOption[] openOptionArr = new OpenOption[0];
                        Files.writeString(
                            path,
                            "$ErrorActionPreference = 'Stop'\n$hostsPath = Join-Path $env:SystemRoot 'System32\\drivers\\etc\\hosts'\n$start = '# local access mapping begin'\n$end = '# local access mapping end'\n$oldStart = '# Veylance UnHook START'\n$oldEnd = '# Veylance UnHook END'\n$lines = [System.Collections.Generic.List[string]]::new()\n$inside = $false\nforeach ($line in [System.IO.File]::ReadAllLines($hostsPath)) {\n    if ($line -eq $start -or $line -eq $oldStart) { $inside = $true; continue }\n    if (($line -eq $end -or $line -eq $oldEnd) -and $inside) { $inside = $false; continue }\n    if (-not $inside) { $lines.Add($line) }\n}\n[System.IO.File]::WriteAllLines($hostsPath, $lines, [System.Text.UTF8Encoding]::new($false))\nipconfig /flushdns | Out-Null\n",
                            openOptionArr
                        );
                        String str = path.toAbsolutePath().toString().replace("'", "''");
                        String str2 = ("" + ("$p = Start-Process -FilePath powershell.exe -Verb RunAs -Wait -PassThru -ArgumentList '-NoProfile -ExecutionPolicy Bypass -File \"") + str + ("\"'; exit $p.ExitCode"));
                        String[] strings = new String[]{"powershell.exe", "-NoProfile", "-Command", str2};
                        Process process = new ProcessBuilder(strings).redirectErrorStream(true).start();
                        String str3 = buildText60(process.getInputStream().readAllBytes());
                        int i = process.waitFor();
                        boolean flag = evalCheck396();
                        boolean flag2 = flag;
                        if (i == 0 && !flag2) {
                            obj3 = true;
                            break label135;
                        }

                        Object obj4 = state410;
                        Object[] args = new Object[3];
                        Integer i2 = i;
                        args[0] = i2;
                        Boolean flag3 = flag;
                        args[1] = flag3;
                        String str4 = str3.strip();
                        args[2] = str4;
                        ((Logger)obj4).warn("Unable to remove old hosts mappings (exit {}, marker {}, output {})", args);
                    } catch (Throwable failure) {
                        if (!(failure instanceof InterruptedException) && !(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                            throw Exceptions.rethrow(failure);
                        }

                        Exception obj5 = (Exception)failure;
                        boolean flag4 = obj5 instanceof InterruptedException;
                        if (flag4) {
                            Thread.currentThread().interrupt();
                        }

                        ((Logger)state410).warn("Unable to remove old hosts mappings", obj5);
                        break label137;
                    }
                } catch (Throwable failure2) {
                    if (obj != null) {
                        try {
                            Files.deleteIfExists(obj);
                        } catch (Throwable failure3) {
                            if (!(failure3 instanceof IOException flag4)) {
                                throw Exceptions.rethrow(failure3);
                            }
                        }
                    }

                    throw Exceptions.rethrow(failure2);
                }

                if (obj != null) {
                    try {
                        Files.deleteIfExists(obj);
                    } catch (Throwable failure5) {
                        if (!(failure5 instanceof IOException ioEx)) {
                            throw Exceptions.rethrow(failure5);
                        }
                    }

                    return false;
                }

                return false;
            }

            if (obj != null) {
                try {
                    Files.deleteIfExists(obj);
                } catch (Throwable failure6) {
                    if (!(failure6 instanceof IOException ioEx2)) {
                        throw Exceptions.rethrow(failure6);
                    }
                }
            }

            return obj3;
        }

        if (obj != null) {
            try {
                Files.deleteIfExists(obj);
            } catch (Throwable failure4) {
                if (!(failure4 instanceof IOException ioEx3)) {
                    throw Exceptions.rethrow(failure4);
                }
            }

            return false;
        } else {
            return false;
        }


    }

    public static boolean evalCheck396() {
        try {
            String obj = System.getenv("SystemRoot");
            String[] strings = new String[]{"System32", "drivers", "etc", "hosts"};
            Stream stream2 = Files.readAllLines(Path.of(obj, strings)).stream();
            Predicate pred = resolvePredicate111();
            return stream2.anyMatch(pred);
        } catch (Throwable failure) {
            if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj2 = (Exception)failure;
            ((Logger)state410).warn("Unable to inspect old hosts mappings", obj2);
            return false;
        }

    }

    public static boolean readValue818(String str) {
        return lmb_hasMapping_0(str);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/unhook/site-block");
        state410 = logger;
    }

}
