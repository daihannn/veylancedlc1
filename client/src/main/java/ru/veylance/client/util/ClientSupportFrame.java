package ru.veylance.client.util;


public record ClientSupportFrame(float left, float top, float unit) {
    public float x(float f) {
        return this.left + f * this.unit;
    }

    public float y(float f) {
        return this.top + f * this.unit;
    }

    public ClientSupportFrame around(float f, float f2) {
        return new ClientSupportFrame(this.left + f * this.unit * -0.25F, this.top + f2 * this.unit * -0.25F, this.unit * 1.25F);
    }

    @Override
    public final String toString() {
        return RecordSupport.toString(this, ClientSupportFrame.class, "left;top;unit", "1:left\n1:top\n1:unit");
    }

    @Override
    public final int hashCode() {
        return RecordSupport.hashCode(this, ClientSupportFrame.class, "left;top;unit", "1:left\n1:top\n1:unit");
    }

    @Override
    public final boolean equals(Object obj) {
        return RecordSupport.equals(this, obj, ClientSupportFrame.class, "left;top;unit", "1:left\n1:top\n1:unit");
    }
}
