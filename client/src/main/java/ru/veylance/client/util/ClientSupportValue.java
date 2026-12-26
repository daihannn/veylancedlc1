package ru.veylance.client.util;


public record ClientSupportValue(String name, int type, byte[] data) {
    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText16((ClientSupportValue)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum182((ClientSupportValue)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public String name() {
        return (String)nameImpl(this);
    }

    public int type() {
        return typeImpl(this);
    }

    public byte[] data() {
        return (byte[])dataImpl(this);
    }

    private static String buildText16(ClientSupportValue value) {
        return RecordSupport.toString(value, ClientSupportValue.class, "name;type;data", "1:name\n1:type\n1:data");
    }

    private static int calcNum182(ClientSupportValue value) {
        return RecordSupport.hashCode(value, ClientSupportValue.class, "name;type;data", "1:name\n1:type\n1:data");
    }

    private static boolean evalCheck574(ClientSupportValue value, Object obj) {
        return RecordSupport.equals(value, obj, ClientSupportValue.class, "name;type;data", "1:name\n1:type\n1:data");
    }

    public static Object dataImpl(Object instance) {
        return ((ClientSupportValue)instance).data;
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck574((ClientSupportValue)instance, obj);
    }

    public static Object nameImpl(Object instance) {
        return ((ClientSupportValue)instance).name;
    }

    public static int typeImpl(Object instance) {
        return ((ClientSupportValue)instance).type;
    }
}
