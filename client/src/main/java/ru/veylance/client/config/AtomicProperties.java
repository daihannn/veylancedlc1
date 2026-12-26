package ru.veylance.client.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Properties;
import ru.veylance.client.util.Exceptions;

public final class AtomicProperties {
    private AtomicProperties() {
    }

    public static Properties load(Path path) throws IOException {
        return (Properties)resolveObject557(path);

    }

    public static void store(Path path, Properties properties, String comment) throws IOException {
        execStep854(path, properties, comment);

    }

    public static Object resolveObject557(Object obj) throws IOException {
        Properties properties = new Properties();
        OpenOption[] openOptionArr = new OpenOption[0];

        try (InputStream inputStream = Files.newInputStream((Path)obj, openOptionArr)) {
            properties.load(inputStream);
        }

        return properties;


    }

    public static void execStep854(Object obj, Object obj2, Object obj3) throws IOException {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        Path parent = ((Path)obj).getParent();
        FileAttribute[] fileAttributeArr = new FileAttribute[0];
        Files.createDirectories(parent, fileAttributeArr);
        Path parent2 = ((Path)obj).getParent();
        FileAttribute[] fileAttributeArr2 = new FileAttribute[0];
        Path path = Files.createTempFile(parent2, ".cfg-", ".tmp", fileAttributeArr2);

        try {
            OpenOption[] obj7 = new OpenOption[0];

            try (OutputStream outputStream = Files.newOutputStream(path, obj7)) {
                ((Properties)obj5).store(outputStream, (String)obj6);
            }

            try {
                CopyOption[] obj8 = new CopyOption[2];
                StandardCopyOption replaceExisting = StandardCopyOption.REPLACE_EXISTING;
                obj8[0] = replaceExisting;
                StandardCopyOption atomicMove = StandardCopyOption.ATOMIC_MOVE;
                obj8[1] = atomicMove;
                Files.move(path, (Path)obj4, obj8);
            } catch (Throwable failure3) {
                if (!(failure3 instanceof AtomicMoveNotSupportedException atomicMoveNotSupportedException)) {
                    throw Exceptions.rethrow(failure3);
                }

                CopyOption[] obj9 = new CopyOption[1];
                StandardCopyOption replaceExisting2 = StandardCopyOption.REPLACE_EXISTING;
                obj9[0] = replaceExisting2;
                Files.move(path, (Path)obj4, obj9);
            }
        } catch (Throwable failure4) {
            Files.deleteIfExists(path);
            throw Exceptions.rethrow(failure4);
        }

        Files.deleteIfExists(path);


    }
}
