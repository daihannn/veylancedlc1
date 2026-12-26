package ru.veylance.client.util;

import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.file.AccessDeniedException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;

public final class WindowsFileVisibility {
    private WindowsFileVisibility() {
    }

    public static Path hiddenFolder(Path directory) throws IOException {
        return (Path)createHiddenFolderImpl(directory);

    }

    public static boolean move(Path source_arg, Path destination_arg) {
        Object source = source_arg;
        Object destination = destination_arg;
        Object obj = source;
        Object obj2 = destination;

        try {
            try {
                CopyOption[] obj3 = new CopyOption[2];
                StandardCopyOption atomicMove = StandardCopyOption.ATOMIC_MOVE;
                obj3[0] = atomicMove;
                StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                obj3[1] = replaceExisting;
                Files.move((Path)obj, (Path)obj2, obj3);
            } catch (Throwable failure) {
                if (!(failure instanceof AccessDeniedException) && !(failure instanceof AtomicMoveNotSupportedException)) {
                    throw Exceptions.rethrow(failure);
                }

                FileSystemException obj4 = (FileSystemException)failure;
                CopyOption[] copyOptionArr = new CopyOption[1];
                StandardCopyOption replaceExisting2 = StandardCopyOption.REPLACE_EXISTING;
                copyOptionArr[0] = replaceExisting2;
                Files.move((Path)obj, (Path)obj2, copyOptionArr);
            }

            return true;
        } catch (Throwable failure2) {
            if (!(failure2 instanceof RuntimeException) && !(failure2 instanceof IOException)) {
                throw Exceptions.rethrow(failure2);
            }

            Exception obj5 = (Exception)failure2;
            return false;
        }

        }

    public static boolean conceal(Path path) {
        return concealImpl(path);
    }

    public static void reveal(Path path) {
        revealImpl(path);
    }

    public static boolean concealImpl(Object path) {
        return setDosVisibilityImpl(path, true);
    }

    public static Object createHiddenFolderImpl(Object directory) throws IOException {
        FileAttribute[] obj = new FileAttribute[0];
        Files.createDirectories((Path)directory, obj);
        concealImpl(directory);
        return directory;

    }

    public static void revealImpl(Object path) {
        setDosVisibilityImpl(path, false);
    }

    public static boolean setDosVisibilityImpl(Object path, boolean concealed) {
        Object obj = path;
        boolean flag = concealed;
        boolean flag2 = false;
        String[] strings = new String[]{"dos:hidden", "dos:system"};
        int length = Array.getLength(strings);

        for (int i = 0; i < length; i++) {
            Object obj2 = strings[i];

            try {
                Boolean obj3 = flag;
                LinkOption[] linkOptionArr = new LinkOption[0];
                Files.setAttribute((Path)obj, (String)obj2, obj3, linkOptionArr);
                flag2 = true;
            } catch (Throwable failure) {
                if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                    throw Exceptions.rethrow(failure);
                }

                Exception linkOptionArr = (Exception)failure;
            }
        }

        return flag2;

    }
}
