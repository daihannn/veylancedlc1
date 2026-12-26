package ru.veylance.client.hud;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import ru.veylance.client.util.RecordSupport;

public record HudPartOption(String id, String label, boolean locked) {
    private static final Map VISIBILITY_BY_PART;

    public static List ordered(HudSettings.Widget widget, List parts) {
        List order = HudSettings.INSTANCE.style(widget).order;
        ArrayList list = new ArrayList();

        for (String str : (Iterable<String>)(Object)(order)) {
            for (HudPartOption hudPartOption : (Iterable<HudPartOption>)(Object)(parts)) {
                if (hudPartOption.id.equals(str)) {
                    list.add(hudPartOption);
                }
            }
        }

        for (HudPartOption hudPartOption2 : (Iterable<HudPartOption>)(Object)(parts)) {
            if (!list.contains(hudPartOption2)) {
                list.add(hudPartOption2);
            }
        }

        return list;
    }

    public static boolean visible(HudSettings.Widget widget, HudPartOption part) {
        return part.locked || !HudSettings.INSTANCE.style(widget).hidden.contains(part.id);
    }

    public static float shown(HudSettings.Widget widget, HudPartOption part) {
        float[] obj = (float[])(VISIBILITY_BY_PART.computeIfAbsent(widget.name() + "." + part.id, makeFunction12(widget, part)));
        long l = WidgetDrawing.frameNanos();
        if (obj[1] != (float)(l % 1000000007L)) {
            obj[1] = (float)(l % 1000000007L);
            float f = visible(widget, part) ? 1.0F : 0.0F;
            obj[0] += (f - obj[0]) * 0.18F;
            if (Math.abs(f - obj[0]) < 0.003F) {
                obj[0] = f;
            }
        }

        float obj2 = obj[0];
        return obj2 * obj2 * (3.0F - 2.0F * obj2);
    }

    @Override
    public final String toString() {
        return RecordSupport.toString(this, HudPartOption.class, "id;label;locked", "1:id\n1:label\n1:locked");
    }

    @Override
    public final int hashCode() {
        return RecordSupport.hashCode(this, HudPartOption.class, "id;label;locked", "1:id\n1:label\n1:locked");
    }

    @Override
    public final boolean equals(Object obj) {
        return RecordSupport.equals(this, obj, HudPartOption.class, "id;label;locked", "1:id\n1:label\n1:locked");
    }

    private static float[] lmb_shown_0(HudSettings.Widget widget, HudPartOption hudPartOption, String str) {
        return new float[]{visible(widget, hudPartOption) ? 1.0F : 0.0F, 0.0F};
    }

    public static Function<String, float[]> makeFunction12(HudSettings.Widget widget, HudPartOption hudPartOption) {
        return (_p0) -> HudPartOption.readValue530(widget, hudPartOption, (String)_p0);
    }

    public static float[] readValue530(HudSettings.Widget widget, HudPartOption hudPartOption, String str) {
        return lmb_shown_0(widget, hudPartOption, str);
    }

    static {
        HashMap visibilityByPart = new HashMap();
        VISIBILITY_BY_PART = visibilityByPart;
    }

}
