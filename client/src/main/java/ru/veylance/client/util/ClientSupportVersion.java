package ru.veylance.client.util;


public record ClientSupportVersion(String name, String group, Object handle) {
    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText119((ClientSupportVersion)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum269((ClientSupportVersion)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public String name() {
        return (String)nameImpl(this);
    }

    public String group() {
        return (String)groupImpl(this);
    }

    public Object handle() {
        return handleImpl(this);
    }

    private static String buildText119(ClientSupportVersion version) {
        return RecordSupport.toString(version, ClientSupportVersion.class, "name;group;handle", "1:name\n1:group\n1:handle");
    }

    private static int calcNum269(ClientSupportVersion version) {
        return RecordSupport.hashCode(version, ClientSupportVersion.class, "name;group;handle", "1:name\n1:group\n1:handle");
    }

    private static boolean evalCheck526(ClientSupportVersion version, Object obj) {
        return RecordSupport.equals(version, obj, ClientSupportVersion.class, "name;group;handle", "1:name\n1:group\n1:handle");
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck526((ClientSupportVersion)instance, obj);
    }

    public static Object groupImpl(Object instance) {
        return ((ClientSupportVersion)instance).group;
    }

    public static Object handleImpl(Object instance) {
        return ((ClientSupportVersion)instance).handle;
    }

    public static Object nameImpl(Object instance) {
        return ((ClientSupportVersion)instance).name;
    }

}
