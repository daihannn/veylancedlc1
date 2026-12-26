package ru.veylance.client.util;


public record ClientSupportRegistryValue(String type, String value) {
    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText39((ClientSupportRegistryValue)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum206((ClientSupportRegistryValue)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public String type() {
        return (String)typeImpl(this);
    }

    public String value() {
        return (String)valueImpl(this);
    }

    private static String buildText39(ClientSupportRegistryValue registryValue) {
        return RecordSupport.toString(registryValue, ClientSupportRegistryValue.class, "type;value", "1:type\n1:value");
    }

    private static int calcNum206(ClientSupportRegistryValue registryValue) {
        return RecordSupport.hashCode(registryValue, ClientSupportRegistryValue.class, "type;value", "1:type\n1:value");
    }

    private static boolean evalCheck495(ClientSupportRegistryValue registryValue, Object obj) {
        return RecordSupport.equals(registryValue, obj, ClientSupportRegistryValue.class, "type;value", "1:type\n1:value");
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck495((ClientSupportRegistryValue)instance, obj);
    }

    public static Object typeImpl(Object instance) {
        return ((ClientSupportRegistryValue)instance).type;
    }

    public static Object valueImpl(Object instance) {
        return ((ClientSupportRegistryValue)instance).value;
    }
}
