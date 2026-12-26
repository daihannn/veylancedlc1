package ru.veylance.client.util;


public record ClientSupportKey(float t, ClientSupportPose pose) {
    @Override
    public final String toString() {
        return RecordSupport.toString(this, ClientSupportKey.class, "t;pose", "1:t\n1:pose");
    }

    @Override
    public final int hashCode() {
        return RecordSupport.hashCode(this, ClientSupportKey.class, "t;pose", "1:t\n1:pose");
    }

    @Override
    public final boolean equals(Object obj) {
        return RecordSupport.equals(this, obj, ClientSupportKey.class, "t;pose", "1:t\n1:pose");
    }
}
