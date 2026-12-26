package ru.veylance.client.util;


public record ClientSupportProfile(ClientSupportPose hold, ClientSupportKey[] draw, ClientSupportKey[] slashA, ClientSupportKey[] slashB, ClientSupportKey[] inspect) {
    @Override
    public final String toString() {
        return RecordSupport.toString(this, ClientSupportProfile.class, "hold;draw;slashA;slashB;inspect", "1:hold\n1:draw\n1:slashA\n1:slashB\n1:inspect");
    }

    @Override
    public final int hashCode() {
        return RecordSupport.hashCode(this, ClientSupportProfile.class, "hold;draw;slashA;slashB;inspect", "1:hold\n1:draw\n1:slashA\n1:slashB\n1:inspect");
    }

    @Override
    public final boolean equals(Object obj) {
        return RecordSupport.equals(this, obj, ClientSupportProfile.class, "hold;draw;slashA;slashB;inspect", "1:hold\n1:draw\n1:slashA\n1:slashB\n1:inspect");
    }
}
