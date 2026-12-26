package ru.veylance.client.util;


public record ClientSupportProfile2(String version, String assetIndex, String mainClass, String classpath) {
    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText8((ClientSupportProfile2)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum262((ClientSupportProfile2)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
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

    private static String buildText8(ClientSupportProfile2 profile) {
        return RecordSupport.toString(
            profile, ClientSupportProfile2.class, "version;assetIndex;mainClass;classpath", "1:version\n1:assetIndex\n1:mainClass\n1:classpath"
        );
    }

    private static int calcNum262(ClientSupportProfile2 profile) {
        return RecordSupport.hashCode(
            profile, ClientSupportProfile2.class, "version;assetIndex;mainClass;classpath", "1:version\n1:assetIndex\n1:mainClass\n1:classpath"
        );
    }

    private static boolean evalCheck536(ClientSupportProfile2 profile, Object obj) {
        return RecordSupport.equals(
            profile, obj, ClientSupportProfile2.class, "version;assetIndex;mainClass;classpath", "1:version\n1:assetIndex\n1:mainClass\n1:classpath"
        );
    }

    public static Object assetIndexImpl(Object instance) {
        return ((ClientSupportProfile2)instance).assetIndex;
    }

    public static Object classpathImpl(Object instance) {
        return ((ClientSupportProfile2)instance).classpath;
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck536((ClientSupportProfile2)instance, obj);
    }

    public static Object mainClassImpl(Object instance) {
        return ((ClientSupportProfile2)instance).mainClass;
    }

    public static Object versionImpl(Object instance) {
        return ((ClientSupportProfile2)instance).version;
    }
}
