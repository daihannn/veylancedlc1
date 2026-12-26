package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TextValueAnimator {
    private static final long TRANSITION_DURATION_NANOS = 200000000L;
    private static final long QUEUED_CHANGE_DELAY_NANOS = 32000000L;
    private static final long MAX_IDLE_NANOS = 1000000000L;
    private static final int MAX_STATES = 256;
    private final Map states = new LinkedHashMap(32, 0.75F, true);
    private int sampleCalls;

    public TextValueAnimator.Snapshot sample(String key, String value, long nowNanos) {
        TextValueAnimator.State obj = (TextValueAnimator.State)this.states.get(key);
        if (obj != null && nowNanos - TextValueAnimator.State.readLastSeenNanos(obj) <= 1000000000L && nowNanos >= TextValueAnimator.State.readLastSeenNanos(obj)) {
            if (TextValueAnimator.State.readLastSampleNanos(obj) == nowNanos) {
                return TextValueAnimator.State.readSnapshot2(obj);
            }

            if (TextValueAnimator.State.readTransitioning(obj) && nowNanos - TextValueAnimator.State.readTransitionStartedNanos(obj) >= 200000000L) {
                TextValueAnimator.State.writeValue608(obj, "");
                TextValueAnimator.State.writeValue609(obj, false);
                if (TextValueAnimator.State.readPendingValue(obj) != null) {
                    TextValueAnimator.State.writeValue610(obj, TextValueAnimator.State.readTransitionStartedNanos(obj) + 200000000L + 32000000L);
                }
            }

            if (!TextValueAnimator.State.readTransitioning(obj) && nowNanos >= TextValueAnimator.State.readNextChangeNanos(obj)) {
                if (!TextValueAnimator.State.readValue996(obj).equals(value)) {
                    TextValueAnimator.State.writeValue608(obj, TextValueAnimator.State.readValue996(obj));
                    TextValueAnimator.State.writeValue612(obj, value);
                    TextValueAnimator.State.writeValue611(obj, null);
                    TextValueAnimator.State.writeValue613(obj, nowNanos);
                    TextValueAnimator.State.writeValue609(obj, true);
                } else {
                    TextValueAnimator.State.writeValue611(obj, null);
                }
            } else {
                TextValueAnimator.State.writeValue611(obj, TextValueAnimator.State.readValue996(obj).equals(value) ? null : value);
            }
        } else {
            obj = new TextValueAnimator.State(value, nowNanos);
            this.states.put(key, obj);
        }

        TextValueAnimator.State.writeValue614(obj, nowNanos);
        TextValueAnimator.State.writeValue615(obj, nowNanos);
        float f = transitionProgress(obj, nowNanos);
        if (TextValueAnimator.State.readSnapshot2(obj) == null
            || TextValueAnimator.State.readTransitioning(obj)
            || !TextValueAnimator.Snapshot.readValue997(TextValueAnimator.State.readSnapshot2(obj)).equals(TextValueAnimator.State.readValue996(obj))
            || !TextValueAnimator.Snapshot.readPrevious(TextValueAnimator.State.readSnapshot2(obj)).equals(TextValueAnimator.State.readPrevious2(obj))) {
            TextValueAnimator.State.writeValue616(
                obj, new TextValueAnimator.Snapshot(TextValueAnimator.State.readValue996(obj), TextValueAnimator.State.readPrevious2(obj), f)
            );
        }

        if ((++this.sampleCalls & 63) == 0 || this.states.size() > 256) {
            this.prune(nowNanos);
        }

        return TextValueAnimator.State.readSnapshot2(obj);
    }

    public TextValueAnimator.TextLayout layout(String key, float fontSize, TextValueAnimator.Measure measure) {
        TextValueAnimator.State obj = (TextValueAnimator.State)this.states.get(key);
        if (obj == null) {
            throw new IllegalStateException("Sample the value before measuring its layout");
        }

        boolean obj2 = TextValueAnimator.State.readPrimaryLayout(obj) == null || TextValueAnimator.State.readPrimaryFontSize(obj) == fontSize;
        TextValueAnimator.TextLayout textLayout;
        if (obj2) {
            textLayout = TextValueAnimator.State.readPrimaryLayout(obj);
        } else {
            textLayout = TextValueAnimator.State.readSecondaryFontSize(obj) == fontSize ? TextValueAnimator.State.readSecondaryLayout(obj) : null;
        }

        if (textLayout == null
            || !TextValueAnimator.TextLayout.readValue998(textLayout).equals(TextValueAnimator.State.readValue996(obj))
            || !TextValueAnimator.TextLayout.readPrevious3(textLayout).equals(TextValueAnimator.State.readPrevious2(obj))) {
            textLayout = TextValueAnimator.TextLayout.readValue999(
                TextValueAnimator.State.readValue996(obj), TextValueAnimator.State.readPrevious2(obj), fontSize, measure
            );
            if (obj2) {
                TextValueAnimator.State.writeValue617(obj, textLayout);
                TextValueAnimator.State.writeValue618(obj, fontSize);
            } else {
                TextValueAnimator.State.writeValue619(obj, textLayout);
                TextValueAnimator.State.writeValue620(obj, fontSize);
            }
        }

        return textLayout;
    }

    public int size() {
        return this.states.size();
    }

    public void clear() {
        this.states.clear();
    }

    public void remove(String key) {
        this.states.remove(key);
    }

    private void prune(long nowNanos) {
        Iterator obj = this.states.values().iterator();

        while (obj.hasNext()) {
            TextValueAnimator.State obj2 = (TextValueAnimator.State)obj.next();
            if (nowNanos - TextValueAnimator.State.readLastSeenNanos(obj2) > 1000000000L || this.states.size() > 256) {
                obj.remove();
            }
        }
    }

    private static float transitionProgress(TextValueAnimator.State state, long nowNanos) {
        if (!TextValueAnimator.State.readTransitioning(state)) {
            return 1.0F;
        }

        float obj = Math.max(0.0F, Math.min(1.0F, (float)(nowNanos - TextValueAnimator.State.readTransitionStartedNanos(state)) / 2.0E8F));
        return obj * obj * (3.0F - 2.0F * obj);
    }

    public static float animatedWidth(TextValueAnimator.Snapshot snapshot, TextValueAnimator.TextLayout layout) {
        if (snapshot.transitioning() && !layout.previous().isEmpty()) {
            float obj = snapshot.progress();
            return layout.previousWidth() + (layout.valueWidth() - layout.previousWidth()) * obj;
        } else {
            return layout.valueWidth();
        }
    }

    @FunctionalInterface
    public interface Measure {
        public float width(String str, float f);
    }

    public record Run(String value, String previous, float offset, float previousOffset, boolean changed) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, TextValueAnimator.Run.class, "value;previous;offset;previousOffset;changed", "1:value\n1:previous\n1:offset\n1:previousOffset\n1:changed"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, TextValueAnimator.Run.class, "value;previous;offset;previousOffset;changed", "1:value\n1:previous\n1:offset\n1:previousOffset\n1:changed"
            );
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(
                this,
                other,
                TextValueAnimator.Run.class,
                "value;previous;offset;previousOffset;changed",
                "1:value\n1:previous\n1:offset\n1:previousOffset\n1:changed"
            );
        }
    }

    public record Snapshot(String value, String previous, float progress) {
        public boolean transitioning() {
            return this.progress < 1.0F;
        }

        public float incomingOffset(float height) {
            return this.transitioning() ? height * (1.0F - this.progress) : 0.0F;
        }

        public float outgoingOffset(float height) {
            return -height * this.progress;
        }

        public float incomingAlpha() {
            return 1.0F;
        }

        public float outgoingAlpha() {
            return this.transitioning() ? 1.0F : 0.0F;
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, TextValueAnimator.Snapshot.class, "value;previous;progress", "1:value\n1:previous\n1:progress");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, TextValueAnimator.Snapshot.class, "value;previous;progress", "1:value\n1:previous\n1:progress");
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(this, other, TextValueAnimator.Snapshot.class, "value;previous;progress", "1:value\n1:previous\n1:progress");
        }

        public static String readValue997(TextValueAnimator.Snapshot snapshot2) {
            return snapshot2.value;
        }

        public static String readPrevious(TextValueAnimator.Snapshot snapshot2) {
            return snapshot2.previous;
        }
    }

    public static final class State {
        private String value;
        private String previous = "";
        private String pendingValue;
        private boolean transitioning;
        private long transitionStartedNanos;
        private long lastSeenNanos;
        private long lastSampleNanos = Long.MIN_VALUE;
        private long nextChangeNanos;
        private TextValueAnimator.Snapshot snapshot;
        private TextValueAnimator.TextLayout primaryLayout;
        private float primaryFontSize;
        private TextValueAnimator.TextLayout secondaryLayout;
        private float secondaryFontSize;

        public State(String str, long l) {
            this.value = str;
            this.transitionStartedNanos = this.lastSeenNanos = l;
        }

        public static long readLastSeenNanos(TextValueAnimator.State state) {
            return state.lastSeenNanos;
        }

        public static long readLastSampleNanos(TextValueAnimator.State state) {
            return state.lastSampleNanos;
        }

        public static TextValueAnimator.Snapshot readSnapshot2(TextValueAnimator.State state) {
            return state.snapshot;
        }

        public static boolean readTransitioning(TextValueAnimator.State state) {
            return state.transitioning;
        }

        public static long readTransitionStartedNanos(TextValueAnimator.State state) {
            return state.transitionStartedNanos;
        }

        public static void writeValue608(TextValueAnimator.State state, String str) {
            state.previous = str;
        }

        public static void writeValue609(TextValueAnimator.State state, boolean flag) {
            state.transitioning = flag;
        }

        public static String readPendingValue(TextValueAnimator.State state) {
            return state.pendingValue;
        }

        public static void writeValue610(TextValueAnimator.State state, long l) {
            state.nextChangeNanos = l;
        }

        public static long readNextChangeNanos(TextValueAnimator.State state) {
            return state.nextChangeNanos;
        }

        public static String readValue996(TextValueAnimator.State state) {
            return state.value;
        }

        public static void writeValue611(TextValueAnimator.State state, String str) {
            state.pendingValue = str;
        }

        public static void writeValue612(TextValueAnimator.State state, String str) {
            state.value = str;
        }

        public static void writeValue613(TextValueAnimator.State state, long l) {
            state.transitionStartedNanos = l;
        }

        public static void writeValue614(TextValueAnimator.State state, long l) {
            state.lastSampleNanos = l;
        }

        public static void writeValue615(TextValueAnimator.State state, long l) {
            state.lastSeenNanos = l;
        }

        public static String readPrevious2(TextValueAnimator.State state) {
            return state.previous;
        }

        public static void writeValue616(TextValueAnimator.State state, TextValueAnimator.Snapshot snapshot2) {
            state.snapshot = snapshot2;
        }

        public static TextValueAnimator.TextLayout readPrimaryLayout(TextValueAnimator.State state) {
            return state.primaryLayout;
        }

        public static float readPrimaryFontSize(TextValueAnimator.State state) {
            return state.primaryFontSize;
        }

        public static float readSecondaryFontSize(TextValueAnimator.State state) {
            return state.secondaryFontSize;
        }

        public static TextValueAnimator.TextLayout readSecondaryLayout(TextValueAnimator.State state) {
            return state.secondaryLayout;
        }

        public static void writeValue617(TextValueAnimator.State state, TextValueAnimator.TextLayout textLayout) {
            state.primaryLayout = textLayout;
        }

        public static void writeValue618(TextValueAnimator.State state, float f) {
            state.primaryFontSize = f;
        }

        public static void writeValue619(TextValueAnimator.State state, TextValueAnimator.TextLayout textLayout) {
            state.secondaryLayout = textLayout;
        }

        public static void writeValue620(TextValueAnimator.State state, float f) {
            state.secondaryFontSize = f;
        }
    }

    public record TextLayout(String value, String previous, float width, float valueWidth, float previousWidth, List<TextValueAnimator.Run> runs) {
        private static TextValueAnimator.TextLayout create(String value, String previous, float fontSize, TextValueAnimator.Measure measure) {
            float obj = measure.width(value, fontSize);
            float f = previous.isEmpty() ? 0.0F : measure.width(previous, fontSize);
            if (!numericPair(value, previous)) {
                return new TextValueAnimator.TextLayout(value, previous, Math.max(obj, f), obj, f, List.of());
            }

            ArrayList obj2 = new ArrayList();
            int i = 0;

            while (i < value.length()) {
                boolean obj3 = value.charAt(i) != previous.charAt(i);
                int i2 = i + 1;

                while (i2 < value.length() && value.charAt(i2) != previous.charAt(i2) == obj3) {
                    i2++;
                }

                float obj4 = i == 0 ? 0.0F : measure.width(value.substring(0, i), fontSize);
                float f2 = i == 0 ? 0.0F : measure.width(previous.substring(0, i), fontSize);
                obj2.add(new TextValueAnimator.Run(value.substring(i, i2), previous.substring(i, i2), obj4, f2, obj3));
                i = i2;
            }

            return new TextValueAnimator.TextLayout(value, previous, Math.max(obj, f), obj, f, List.copyOf(obj2));
        }

        private static boolean numericPair(String value, String previous) {
            if (value.length() != previous.length()) {
                return false;
            }

            int obj = 0;

            while (obj < value.length() && value.charAt(obj) == ' ') {
                obj++;
            }

            if (obj == value.length()) {
                return false;
            }

            char obj2 = value.charAt(obj);
            if (!Character.isDigit(obj2) && obj2 != '-') {
                return false;
            }

            boolean obj3 = false;

            for (int i = 0; i < value.length(); i++) {
                char obj4 = value.charAt(i);
                char ch = previous.charAt(i);
                if (obj4 > 127 || ch > 127) {
                    return false;
                }

                if (obj4 >= '0' && obj4 <= '9') {
                    obj3 = true;
                }
            }

            return obj3;
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                TextValueAnimator.TextLayout.class,
                "value;previous;width;valueWidth;previousWidth;runs",
                "1:value\n1:previous\n1:width\n1:valueWidth\n1:previousWidth\n1:runs"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                TextValueAnimator.TextLayout.class,
                "value;previous;width;valueWidth;previousWidth;runs",
                "1:value\n1:previous\n1:width\n1:valueWidth\n1:previousWidth\n1:runs"
            );
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(
                this,
                other,
                TextValueAnimator.TextLayout.class,
                "value;previous;width;valueWidth;previousWidth;runs",
                "1:value\n1:previous\n1:width\n1:valueWidth\n1:previousWidth\n1:runs"
            );
        }

        public static String readValue998(TextValueAnimator.TextLayout textLayout) {
            return textLayout.value;
        }

        public static String readPrevious3(TextValueAnimator.TextLayout textLayout) {
            return textLayout.previous;
        }

        public static TextValueAnimator.TextLayout readValue999(String str, String str2, float f, TextValueAnimator.Measure measure) {
            return create(str, str2, f, measure);
        }
    }
}
