package ru.veylance.client.hud;

import java.util.ArrayList;
import java.util.List;
import ru.veylance.client.util.RecordSupport;

public final class HudSnapSolver {
    private HudSnapSolver() {
    }

    public static List overlayGuides(HudSnapSolver.Result result, float x, float y, float width, float height, float mergeTolerance) {
        ArrayList obj = new ArrayList(4);
        obj.add(new HudSnapSolver.OverlayGuide(true, x + width / 2.0F, false));
        obj.add(new HudSnapSolver.OverlayGuide(false, y + height / 2.0F, false));
        if (result == null) {
            return List.copyOf(obj);
        }

        float obj2 = Float.isFinite(mergeTolerance) ? Math.max(0.0F, mergeTolerance) : 0.0F;

        for (HudSnapSolver.Guide guide : result.guides()) {
            HudSnapSolver.OverlayGuide overlayGuide = new HudSnapSolver.OverlayGuide(guide.vertical(), guide.position(), true);
            int i = -1;

            for (int i2 = 0; i2 < obj.size(); i2++) {
                HudSnapSolver.OverlayGuide obj3 = (HudSnapSolver.OverlayGuide)obj.get(i2);
                if (obj3.vertical() == overlayGuide.vertical() && Math.abs(obj3.position() - overlayGuide.position()) <= obj2) {
                    i = i2;
                    break;
                }
            }

            if (i < 0) {
                obj.add(overlayGuide);
            } else {
                obj.set(i, overlayGuide);
            }
        }

        return List.copyOf(obj);
    }

    public static HudSnapSolver.Result snap(
        HudSnapSolver.Rect dragged,
        float requestedX,
        float requestedY,
        float viewportWidth,
        float viewportHeight,
        List peers,
        float threshold,
        boolean snapToGrid
    ) {
        float obj = Math.max(0.0F, viewportWidth - dragged.width());
        float f = Math.max(0.0F, viewportHeight - dragged.height());
        float f2 = clampPosition(requestedX, obj);
        float f3 = clampPosition(requestedY, f);
        HudSnapSolver.Match match = nearestAxisMatch(f2, dragged.width(), viewportWidth, obj, peers, dragged.id(), true, Math.max(0.0F, threshold));
        HudSnapSolver.Match match2 = nearestAxisMatch(f3, dragged.height(), viewportHeight, f, peers, dragged.id(), false, Math.max(0.0F, threshold));
        float f4 = match == null ? clampPosition(snapToGrid ? Math.round(f2 / 8.0F) * 8 : f2, obj) : match.position();
        float f5 = match2 == null ? clampPosition(snapToGrid ? Math.round(f3 / 8.0F) * 8 : f3, f) : match2.position();
        ArrayList list = new ArrayList(2);
        if (match != null) {
            list.add(new HudSnapSolver.Guide(true, match.guide()));
        }

        if (match2 != null) {
            list.add(new HudSnapSolver.Guide(false, match2.guide()));
        }

        return new HudSnapSolver.Result(f4, f5, List.copyOf(list));
    }

    private static HudSnapSolver.Match nearestAxisMatch(
        float position, float extent, float viewportExtent, float maxPosition, List peers, int draggedId, boolean horizontalAxis, float threshold
    ) {
        HudSnapSolver.Match obj = null;

        for (float f : new float[]{0.0F, viewportExtent / 2.0F, viewportExtent}) {
            obj = considerGuide(obj, position, extent, f, maxPosition, threshold);
        }

        for (HudSnapSolver.Rect rect : (Iterable<HudSnapSolver.Rect>)(Object)(peers)) {
            if (rect.active() && rect.id() != draggedId) {
                float obj2 = horizontalAxis ? rect.x() : rect.y();
                float f3 = horizontalAxis ? rect.width() : rect.height();

                for (float f2 : new float[]{obj2, obj2 + f3 / 2.0F, obj2 + f3}) {
                    obj = considerGuide(obj, position, extent, f2, maxPosition, threshold);
                }
            }
        }

        return obj;
    }

    private static HudSnapSolver.Match considerGuide(
        HudSnapSolver.Match best, float position, float extent, float guidePosition, float maxPosition, float threshold
    ) {
        for (float f : new float[]{0.0F, extent / 2.0F, extent}) {
            float obj = guidePosition - f;
            if (!(obj < 0.0F) && !(obj > maxPosition)) {
                float obj2 = Math.abs(obj - position);
                if (obj2 <= threshold && (best == null || obj2 < best.distance())) {
                    best = new HudSnapSolver.Match(obj, guidePosition, obj2);
                }
            }
        }

        return best;
    }

    private static float clampPosition(float position, float maxPosition) {
        return Math.max(0.0F, Math.min(maxPosition, position));
    }

    public record Guide(boolean vertical, float position) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, HudSnapSolver.Guide.class, "vertical;position", "1:vertical\n1:position");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, HudSnapSolver.Guide.class, "vertical;position", "1:vertical\n1:position");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, HudSnapSolver.Guide.class, "vertical;position", "1:vertical\n1:position");
        }
    }

    public record Match(float position, float guide, float distance) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, HudSnapSolver.Match.class, "position;guide;distance", "1:position\n1:guide\n1:distance");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, HudSnapSolver.Match.class, "position;guide;distance", "1:position\n1:guide\n1:distance");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, HudSnapSolver.Match.class, "position;guide;distance", "1:position\n1:guide\n1:distance");
        }
    }

    public record OverlayGuide(boolean vertical, float position, boolean snapped) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, HudSnapSolver.OverlayGuide.class, "vertical;position;snapped", "1:vertical\n1:position\n1:snapped");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, HudSnapSolver.OverlayGuide.class, "vertical;position;snapped", "1:vertical\n1:position\n1:snapped");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, HudSnapSolver.OverlayGuide.class, "vertical;position;snapped", "1:vertical\n1:position\n1:snapped");
        }
    }

    public record Rect(int id, float x, float y, float width, float height, boolean active) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, HudSnapSolver.Rect.class, "id;x;y;width;height;active", "1:id\n1:x\n1:y\n1:width\n1:height\n1:active");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, HudSnapSolver.Rect.class, "id;x;y;width;height;active", "1:id\n1:x\n1:y\n1:width\n1:height\n1:active");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, HudSnapSolver.Rect.class, "id;x;y;width;height;active", "1:id\n1:x\n1:y\n1:width\n1:height\n1:active");
        }
    }

    public record Result(float x, float y, List<HudSnapSolver.Guide> guides) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, HudSnapSolver.Result.class, "x;y;guides", "1:x\n1:y\n1:guides");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, HudSnapSolver.Result.class, "x;y;guides", "1:x\n1:y\n1:guides");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, HudSnapSolver.Result.class, "x;y;guides", "1:x\n1:y\n1:guides");
        }
    }
}
