package ru.veylance.client.hud;

import java.util.Set;
import ru.veylance.client.util.RecordSupport;

public record HudFlipOption(String id, String label, boolean defaultOn) {
    public boolean on(HudSettings.Widget widget) {
        return HudSettings.INSTANCE.style(widget).flipped.contains(this.id) != this.defaultOn;
    }

    public void toggle(HudSettings.Widget widget) {
        Set flipped = HudSettings.INSTANCE.style(widget).flipped;
        if (!flipped.remove(this.id)) {
            flipped.add(this.id);
        }

        HudSettings.INSTANCE.save();
    }

    @Override
    public final String toString() {
        return RecordSupport.toString(this, HudFlipOption.class, "id;label;defaultOn", "1:id\n1:label\n1:defaultOn");
    }

    @Override
    public final int hashCode() {
        return RecordSupport.hashCode(this, HudFlipOption.class, "id;label;defaultOn", "1:id\n1:label\n1:defaultOn");
    }

    @Override
    public final boolean equals(Object obj) {
        return RecordSupport.equals(this, obj, HudFlipOption.class, "id;label;defaultOn", "1:id\n1:label\n1:defaultOn");
    }
}
