package ru.veylance.client.util;

import java.util.List;

public record ClientSupportLine(List<ClientSupportSegment> segments, float width) {
    public static final ClientSupportLine EMPTY;

    public boolean isEmpty() {
        return this.segments.isEmpty();
    }

    @Override
    public final String toString() {
        return RecordSupport.toString(this, ClientSupportLine.class, "segments;width", "1:segments\n1:width");
    }

    @Override
    public final int hashCode() {
        return RecordSupport.hashCode(this, ClientSupportLine.class, "segments;width", "1:segments\n1:width");
    }

    @Override
    public final boolean equals(Object obj) {
        return RecordSupport.equals(this, obj, ClientSupportLine.class, "segments;width", "1:segments\n1:width");
    }

    static {
        List obj = List.of();
        ClientSupportLine empty = new ClientSupportLine(obj, 0.0F);
        EMPTY = empty;
    }
}
