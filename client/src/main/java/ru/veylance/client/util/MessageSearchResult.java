package ru.veylance.client.util;


public record MessageSearchResult(String open, String where, String from, String text, String time) {
    @Override
    public final String toString() {
        return RecordSupport.toString(this, MessageSearchResult.class, "open;where;from;text;time", "1:open\n1:where\n1:from\n1:text\n1:time");
    }

    @Override
    public final int hashCode() {
        return RecordSupport.hashCode(this, MessageSearchResult.class, "open;where;from;text;time", "1:open\n1:where\n1:from\n1:text\n1:time");
    }

    @Override
    public final boolean equals(Object other) {
        return RecordSupport.equals(this, other, MessageSearchResult.class, "open;where;from;text;time", "1:open\n1:where\n1:from\n1:text\n1:time");
    }
}
