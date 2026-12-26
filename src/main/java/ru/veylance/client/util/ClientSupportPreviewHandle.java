package ru.veylance.client.util;
import ru.veylance.client.module.visuals.NameTagsModule;


public record ClientSupportPreviewHandle(
    NameTagsModule.LayoutPart part, float x, float y, float width, float height, float scale, float offsetScale, float offsetX, float offsetY
) {
    public boolean contains(double d, double d2) {
        return d >= this.x - 2.0F && d <= this.x + this.width + 2.0F && d2 >= this.y - 2.0F && d2 <= this.y + this.height + 2.0F;
    }

    @Override
    public final String toString() {
        return RecordSupport.toString(
            this,
            ClientSupportPreviewHandle.class,
            "part;x;y;width;height;scale;offsetScale;offsetX;offsetY",
            "1:part\n1:x\n1:y\n1:width\n1:height\n1:scale\n1:offsetScale\n1:offsetX\n1:offsetY"
        );
    }

    @Override
    public final int hashCode() {
        return RecordSupport.hashCode(
            this,
            ClientSupportPreviewHandle.class,
            "part;x;y;width;height;scale;offsetScale;offsetX;offsetY",
            "1:part\n1:x\n1:y\n1:width\n1:height\n1:scale\n1:offsetScale\n1:offsetX\n1:offsetY"
        );
    }

    @Override
    public final boolean equals(Object obj) {
        return RecordSupport.equals(
            this,
            obj,
            ClientSupportPreviewHandle.class,
            "part;x;y;width;height;scale;offsetScale;offsetX;offsetY",
            "1:part\n1:x\n1:y\n1:width\n1:height\n1:scale\n1:offsetScale\n1:offsetX\n1:offsetY"
        );
    }
}
