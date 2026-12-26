package ru.veylance.client.util;

import java.nio.file.Path;

public record ClientSupportSnapshot(Path gameDir, Path javaw, String version, String assetIndex, String mainClass, String classpath, String gameArguments) {
    public String mainCommand() {
        return (String)mainCommandImpl(this);
    }

    public String commandLine() {
        return (String)commandLineImpl(this);
    }

    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText46((ClientSupportSnapshot)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum280((ClientSupportSnapshot)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public Path gameDir() {
        return (Path)gameDirImpl(this);
    }

    public Path javaw() {
        return (Path)javawImpl(this);
    }

    public String version() {
        return (String)versionImpl(this);
    }

    public String assetIndex() {
        return (String)assetIndexImpl(this);
    }

    public String mainClass() {
        return (String)mainClassImpl(this);
    }

    public String classpath() {
        return (String)classpathImpl(this);
    }

    public String gameArguments() {
        return (String)gameArgumentsImpl(this);
    }

    private static String buildText46(ClientSupportSnapshot snapshot) {
        return RecordSupport.toString(
            snapshot,
            ClientSupportSnapshot.class,
            "gameDir;javaw;version;assetIndex;mainClass;classpath;gameArguments",
            "1:gameDir\n1:javaw\n1:version\n1:assetIndex\n1:mainClass\n1:classpath\n1:gameArguments"
        );
    }

    private static int calcNum280(ClientSupportSnapshot snapshot) {
        return RecordSupport.hashCode(
            snapshot,
            ClientSupportSnapshot.class,
            "gameDir;javaw;version;assetIndex;mainClass;classpath;gameArguments",
            "1:gameDir\n1:javaw\n1:version\n1:assetIndex\n1:mainClass\n1:classpath\n1:gameArguments"
        );
    }

    private static boolean evalCheck581(ClientSupportSnapshot snapshot, Object obj) {
        return RecordSupport.equals(
            snapshot,
            obj,
            ClientSupportSnapshot.class,
            "gameDir;javaw;version;assetIndex;mainClass;classpath;gameArguments",
            "1:gameDir\n1:javaw\n1:version\n1:assetIndex\n1:mainClass\n1:classpath\n1:gameArguments"
        );
    }

    public static Object assetIndexImpl(Object instance) {
        return ((ClientSupportSnapshot)instance).assetIndex;
    }

    public static Object classpathImpl(Object instance) {
        return ((ClientSupportSnapshot)instance).classpath;
    }

    public static Object commandLineImpl(Object instance) {
        return ClientSupport8.readValue964((ClientSupportSnapshot)instance);
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck581((ClientSupportSnapshot)instance, obj);
    }

    public static Object gameArgumentsImpl(Object instance) {
        return ((ClientSupportSnapshot)instance).gameArguments;
    }

    public static Object gameDirImpl(Object instance) {
        return ((ClientSupportSnapshot)instance).gameDir;
    }

    public static Object javawImpl(Object instance) {
        return ((ClientSupportSnapshot)instance).javaw;
    }

    public static Object mainClassImpl(Object instance) {
        return ((ClientSupportSnapshot)instance).mainClass;
    }

    public static Object mainCommandImpl(Object instance) {
        String mainClass = ((ClientSupportSnapshot)instance).mainClass;
        String gameArguments = ((ClientSupportSnapshot)instance).gameArguments;
        return (mainClass + " " + gameArguments);
    }

    public static Object versionImpl(Object instance) {
        return ((ClientSupportSnapshot)instance).version;
    }
}
