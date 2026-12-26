package ru.veylance.client.util;
import ru.veylance.client.gui.GuiShapeRenderer;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class AnimatedHudRows {
    private final Map rowsByKey = new LinkedHashMap();
    private final Function keyFunction;
    private final int maxActiveRows;

    public AnimatedHudRows(Function func) {
        this(func, 8);
    }

    public AnimatedHudRows(Function func, int i) {
        this.keyFunction = func;
        this.maxActiveRows = i;
    }

    public void update(List items, float deltaSeconds) {
        Iterator obj = this.rowsByKey.values().iterator();

        while (obj.hasNext()) {
            AnimatedHudRows.Row.writeValue600((AnimatedHudRows.Row)obj.next(), false);
        }

        int obj4 = 0;
        float f = 1.0F - (float)Math.exp(-Math.max(0.0F, deltaSeconds) * 12.0F);

        for (Object obj2 : items) {
            if (obj4 >= this.maxActiveRows) {
                break;
            }

            Object obj3 = this.keyFunction.apply(obj2);
            AnimatedHudRows.Row row = (AnimatedHudRows.Row)this.rowsByKey.get(obj3);
            if (row == null) {
                row = new AnimatedHudRows.Row(obj2, obj4);
                this.rowsByKey.put(obj3, row);
            }

            AnimatedHudRows.Row.writeValue601(row, obj2);
            AnimatedHudRows.Row.writeValue600(row, true);
            AnimatedHudRows.Row.readShown(row, AnimatedHudRows.Row.readPosition2(row) + (obj4 - AnimatedHudRows.Row.readPosition2(row)) * f);
            if (Math.abs(obj4 - AnimatedHudRows.Row.readPosition2(row)) < 0.001F) {
                AnimatedHudRows.Row.readShown(row, obj4);
            }

            obj4++;
        }

        for (AnimatedHudRows.Row row2 : (Iterable<AnimatedHudRows.Row>)(Object)(this.rowsByKey.values())) {
            AnimatedHudRows.Row.writeValue602(
                row2,
                AnimatedHudRows.Row.readShown2(row2)
                    + ((AnimatedHudRows.Row.readActive(row2) ? 1 : 0) - AnimatedHudRows.Row.readShown2(row2)) * f
            );
        }

        this.rowsByKey.values().removeIf(((Predicate)((_p0) -> AnimatedHudRows.readValue379((AnimatedHudRows.Row)_p0))));

        while (this.rowsByKey.size() > 16) {
            Object obj5 = null;

            for (Entry entry : (Iterable<Entry>)(Object)(this.rowsByKey.entrySet())) {
                if (!AnimatedHudRows.Row.readActive((AnimatedHudRows.Row)entry.getValue())) {
                    obj5 = entry.getKey();
                    break;
                }
            }

            if (obj5 == null) {
                break;
            }

            this.rowsByKey.remove(obj5);
        }
    }

    public Iterable rows() {
        return this.rowsByKey.values();
    }

    public boolean hasRows() {
        return !this.rowsByKey.isEmpty();
    }

    public boolean hasActiveRows() {
        Iterator obj = this.rowsByKey.values().iterator();

        while (obj.hasNext()) {
            if (AnimatedHudRows.Row.readActive((AnimatedHudRows.Row)obj.next())) {
                return true;
            }
        }

        return false;
    }

    public float shownRowExtent() {
        float obj = 0.0F;

        for (AnimatedHudRows.Row row : (Iterable<AnimatedHudRows.Row>)(Object)(this.rowsByKey.values())) {
            obj = Math.max(obj, AnimatedHudRows.Row.readPosition2(row) + AnimatedHudRows.Row.readShown2(row));
        }

        return obj;
    }

    public void clear() {
        this.rowsByKey.clear();
    }

    public static float beginRow(GuiGraphicsExtractor graphics, AnimatedHudRows.Row row, float x, float y, float width, float height) {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        float f = instance.opacity();
        float f2 = Math.clamp(AnimatedHudRows.Row.readShown2(row), 0.0F, 1.0F);
        float f3 = AnimatedHudRows.Row.readActive(row) ? 1.0F - (1.0F - f2) * (1.0F - f2) * (1.0F - f2) : f2 * f2;
        instance.draw41(f * (AnimatedHudRows.Row.readActive(row) ? f2 * f2 * (3.0F - 2.0F * f2) : f2));
        float f4 = AnimatedHudRows.Row.readActive(row) ? 0.92F + 0.08F * f3 : 0.95F + 0.05F * f3;
        float f5 = AnimatedHudRows.Row.readActive(row) ? 7.0F * (1.0F - f3) : -5.0F * (1.0F - f3);
        float f6 = x + 12.0F;
        float f7 = y + height / 2.0F;
        graphics.pose().pushMatrix();
        graphics.pose().translate(f6, f7 + f5);
        graphics.pose().scale(f4, f4);
        graphics.pose().translate(-f6, -f7);
        return f;
    }

    public static void end(GuiGraphicsExtractor graphics, float previousOpacity) {
        graphics.pose().popMatrix();
        GuiShapeRenderer.INSTANCE.draw41(previousOpacity);
    }

    private static boolean lmb_update_0(AnimatedHudRows.Row row) {
        return !AnimatedHudRows.Row.readActive(row) && AnimatedHudRows.Row.readShown2(row) < 0.002F;
    }

    public static boolean readValue379(AnimatedHudRows.Row row) {
        return lmb_update_0(row);
    }

    public static final class Row {
        private Object value;
        private float position;
        private float shown;
        private boolean active;

        public Row(Object obj, float f) {
            this.value = obj;
            this.position = f;
        }

        public Object value() {
            return this.value;
        }

        public float position() {
            return this.position;
        }

        public float shown() {
            return this.shown;
        }

        public boolean active() {
            return this.active;
        }

        public static void writeValue600(AnimatedHudRows.Row row, boolean flag) {
            row.active = flag;
        }

        public static void writeValue601(AnimatedHudRows.Row row, Object obj) {
            row.value = obj;
        }

        public static float readPosition2(AnimatedHudRows.Row row) {
            return row.position;
        }

        public static void readShown(AnimatedHudRows.Row row, float f) {
            row.position = f;
        }

        public static float readShown2(AnimatedHudRows.Row row) {
            return row.shown;
        }

        public static boolean readActive(AnimatedHudRows.Row row) {
            return row.active;
        }

        public static void writeValue602(AnimatedHudRows.Row row, float f) {
            row.shown = f;
        }
    }
}
