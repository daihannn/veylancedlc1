package ru.veylance.client.config;
import ru.veylance.client.util.AutoGlowstoneController;

import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.file.CopyOption;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.Exceptions;

public final class ClientPaths {
    private static final Object state180;
    private static final Object state181;

    private ClientPaths() {
    }

    public static Path resolvePath(String var0_arg, String... var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = obj2;
        Path path = ((Path)state181).resolve((String)obj);
        int length = Array.getLength(obj2);

        for (int i = 0; i < length; i++) {
            Object obj4 = ((Object[])obj3)[i];
            path = path.resolve((String)obj4);
        }

        return (Path)(path);

        }

    public static Path root() {
        return (Path)(state181);
        }

    public static Object resolveObject148() {
        Path obj = FabricLoader.getInstance().getGameDir().resolve(".cache");
        Path path = obj.resolve("data");
        LinkOption[] linkOptionArr = new LinkOption[0];
        boolean flag = Files.exists(path, linkOptionArr);
        boolean flag2 = !flag;

        try {
            FileAttribute[] obj2 = new FileAttribute[0];
            Files.createDirectories(path, obj2);
            execStep857(obj);
            execStep857(path);
        } catch (Throwable failure) {
            if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj3 = (Exception)failure;
            ((Logger)state180).warn("Unable to prepare the data folder, falling back to config/", obj3);
            return FabricLoader.getInstance().getConfigDir();
        }

        if (flag2) {
            execStep784(FabricLoader.getInstance().getConfigDir(), path);
        }

        return path;

    }

    public static Object resolveObject47(Object obj, Object obj2) {
        ServerData currentServer = ((Minecraft)obj).getCurrentServer();
        String str;
        if (currentServer != null) {
            str = currentServer.ip;
        } else {
            str = "local";
        }

        Locale root = Locale.ROOT;
        String str2 = str.toLowerCase(root);
        Object nether_homeResult = AutoGlowstoneController.Settings.nether_homeImpl(obj2);
        String str3 = (str2 + "|" + nether_homeResult);
        Object nether_homeResult2 = AutoGlowstoneController.Settings.nether_homeImpl(obj2);
        String str4 = (str + "-" + nether_homeResult2);
        Locale root2 = Locale.ROOT;
        String str5 = str4.toLowerCase(root2).replaceAll("[^a-z0-9._-]", "_");
        String[] strings = new String[1];
        String str6 = Integer.toHexString(str3.hashCode());
        String str7 = (str5 + "-" + str6 + ".bin");
        strings[0] = str7;
        return resolvePath("veylance-glowstone", strings);
    }

    public static void execStep784(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        LinkOption[] linkOptionArr = new LinkOption[0];
        if (Files.isDirectory((Path)obj, linkOptionArr)) {
            try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj3, "veylance*")) {
                for (Object obj5 : directoryStream) {
                    Path obj6 = (Path)obj5;
                    Path fileName = obj6.getFileName();
                    if (Files.isRegularFile(obj6.resolve("doublejoin-vds.properties"))
                        || Files.isDirectory(obj6.resolve("vds"))) {
                        continue;
                    }
                    if (fileName != null) {
                        String obj7 = fileName.toString();
                        Path path = ((Path)obj4).resolve(obj7);

                        try {
                            CopyOption[] obj8 = new CopyOption[1];
                            StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                            obj8[0] = replaceExisting;
                            Files.move(obj6, path, obj8);
                        } catch (Throwable failure) {
                            if (!(failure instanceof IOException ioEx)) {
                                throw Exceptions.rethrow(failure);
                            }

                            execStep848(obj6, path);
                        }
                    }
                }
            } catch (Throwable failure4) {
                if (!(failure4 instanceof RuntimeException) && !(failure4 instanceof IOException)) {
                    throw Exceptions.rethrow(failure4);
                }

                Exception obj9 = (Exception)failure4;
                ((Logger)state180).warn("Unable to carry the existing config over", obj9);
            }
        }


    }

    public static void execStep857(Object obj) {
        Object obj2 = obj;
        String[] strings = new String[]{"dos:hidden", "dos:system"};
        int length = Array.getLength(strings);

        for (int i = 0; i < length; i++) {
            Object obj3 = strings[i];

            try {
                Boolean obj4 = Boolean.TRUE;
                LinkOption[] linkOptionArr = new LinkOption[0];
                Files.setAttribute((Path)obj2, (String)obj3, obj4, linkOptionArr);
            } catch (Throwable failure) {
                if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                    throw Exceptions.rethrow(failure);
                }

                Exception linkOptionArr = (Exception)failure;
            }
        }

    }

    public static void execStep848(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        try {
            LinkOption[] obj5 = new LinkOption[0];
            if (Files.isDirectory((Path)obj3, obj5)) {
                FileAttribute[] obj6 = new FileAttribute[0];
                Files.createDirectories((Path)obj4, obj6);

                try (DirectoryStream directoryStream = Files.newDirectoryStream((Path)obj3)) {
                    for (Object obj7 : directoryStream) {
                        Path obj8 = (Path)obj7;
                        Path fileName = obj8.getFileName();
                        if (fileName != null) {
                            String obj9 = fileName.toString();
                            Path path = ((Path)obj4).resolve(obj9);
                            execStep848(obj8, path);
                        }
                    }
                }
            } else {
                CopyOption[] obj10 = new CopyOption[1];
                StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                obj10[0] = replaceExisting;
                Files.copy((Path)obj3, (Path)obj4, obj10);
            }
        } catch (Throwable failure3) {
            if (!(failure3 instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure3);
            }

            ((Logger)state180).debug("Unable to carry {} over", obj, ioEx);
        }


    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/paths");
        state180 = logger;
        Object obj = resolveObject148();
        state181 = obj;
    }
}
