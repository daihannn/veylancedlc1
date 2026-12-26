package ru.veylance.client.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import ru.veylance.client.util.RecordSupport;

public final class AnimatedListRows {
    private final Map shownByKey = new HashMap();
    private final Map delayByKey = new HashMap();
    private static final float ENTER_STAGGER_SECONDS = 0.045F;
    private List previousRows = new ArrayList();
    private boolean firstUpdate = true;

    public List update(List items, Function keyFunction, float deltaSeconds) {
        HashMap obj = new HashMap();

        for (Object obj2 : items) {
            obj.put((String)keyFunction.apply(obj2), obj2);
        }

        ArrayList previousRows = new ArrayList();
        int i2 = 0;

        for (AnimatedListRows.Row row : (Iterable<AnimatedListRows.Row>)(Object)(this.previousRows)) {
            if (!obj.containsKey(row.key())) {
                float obj3 = UiDrawing.approach((Float)this.shownByKey.getOrDefault(row.key(), 0.0F), 0.0F, deltaSeconds, 12.0F);
                if (obj3 < 0.01F) {
                    this.shownByKey.remove(row.key());
                } else {
                    this.shownByKey.put(row.key(), obj3);
                    previousRows.add(
                        Math.min(previousRows.size(), this.previousIndex(row.key())), new AnimatedListRows.Row<>(row.item(), row.key(), obj3, true)
                    );
                }
            }
        }

        int obj6 = 0;

        for (Object obj7 : items) {
            String obj4 = (String)keyFunction.apply(obj7);
            if (!this.firstUpdate && !this.shownByKey.containsKey(obj4)) {
                this.delayByKey.put(obj4, 0.045F * obj6++);
            }

            float orDefault = (Float)(this.delayByKey.getOrDefault(obj4, 0.0F));
            if (orDefault > 0.0F) {
                this.delayByKey.put(obj4, orDefault - deltaSeconds);
            } else {
                this.delayByKey.remove(obj4);
            }

            float obj5 = orDefault > 0.0F
                ? (Float)this.shownByKey.getOrDefault(obj4, 0.0F)
                : ((Float)UiDrawing.approach((Float)this.shownByKey.getOrDefault(obj4, this.firstUpdate ? 1.0F : 0.0F), 1.0F, deltaSeconds, 12.0F));
            this.shownByKey.put(obj4, obj5);
            int i = Math.min(previousRows.size(), i2);

            while (
                i < previousRows.size()
                    && ((AnimatedListRows.Row)previousRows.get(i)).leaving()
                    && this.previousIndex(((AnimatedListRows.Row)previousRows.get(i)).key()) <= i2
            ) {
                i++;
            }

            previousRows.add(i, new AnimatedListRows.Row<>(obj7, obj4, obj5, false));
            i2 = i + 1;
        }

        this.firstUpdate = false;
        this.previousRows = previousRows;
        return previousRows;
    }

    private int previousIndex(String key) {
        for (int i = 0; i < this.previousRows.size(); i++) {
            if (((AnimatedListRows.Row)this.previousRows.get(i)).key().equals(key)) {
                return i;
            }
        }

        return this.previousRows.size();
    }

    public record Row<T>(T item, String key, float shown, boolean leaving) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, AnimatedListRows.Row.class, "item;key;shown;leaving", "1:item\n1:key\n1:shown\n1:leaving");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, AnimatedListRows.Row.class, "item;key;shown;leaving", "1:item\n1:key\n1:shown\n1:leaving");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, AnimatedListRows.Row.class, "item;key;shown;leaving", "1:item\n1:key\n1:shown\n1:leaving");
        }
    }
}
