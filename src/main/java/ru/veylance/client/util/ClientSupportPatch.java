package ru.veylance.client.util;


public record ClientSupportPatch(long struct, byte[] header, long buffer, byte[] text) {
    @Override
    public final String toString() {
        Object instance = this;
        return (String)(buildText80((ClientSupportPatch)instance));
        }

    @Override
    public final int hashCode() {
        Object instance = this;
        return calcNum240((ClientSupportPatch)instance);
        }

    @Override
    public final boolean equals(Object obj) {
        return equalsImpl(this, obj);
    }

    public long struct() {
        return structImpl(this);
    }

    public byte[] header() {
        return (byte[])headerImpl(this);
    }

    public long buffer() {
        return bufferImpl(this);
    }

    public byte[] text() {
        return (byte[])textImpl(this);
    }

    private static String buildText80(ClientSupportPatch patch) {
        return RecordSupport.toString(patch, ClientSupportPatch.class, "struct;header;buffer;text", "1:struct\n1:header\n1:buffer\n1:text");
    }

    private static int calcNum240(ClientSupportPatch patch) {
        return RecordSupport.hashCode(patch, ClientSupportPatch.class, "struct;header;buffer;text", "1:struct\n1:header\n1:buffer\n1:text");
    }

    private static boolean evalCheck472(ClientSupportPatch patch, Object obj) {
        return RecordSupport.equals(patch, obj, ClientSupportPatch.class, "struct;header;buffer;text", "1:struct\n1:header\n1:buffer\n1:text");
    }

    public static long bufferImpl(Object instance) {
        return ((ClientSupportPatch)instance).buffer;
    }

    public static boolean equalsImpl(Object instance, Object obj) {
        return evalCheck472((ClientSupportPatch)instance, obj);
    }

    public static Object headerImpl(Object instance) {
        return ((ClientSupportPatch)instance).header;
    }

    public static long structImpl(Object instance) {
        return ((ClientSupportPatch)instance).struct;
    }

    public static Object textImpl(Object instance) {
        return ((ClientSupportPatch)instance).text;
    }

}
