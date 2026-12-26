package zako.opt.text;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import lombok.Generated;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import zako.opt.feature.Features;

public final class StableText implements FormattedCharSequence {
    private static final Set<FormattedCharSequence> STABLE = Collections.newSetFromMap(new WeakHashMap<>());
    private final FormattedCharSequence text;
    private volatile Object prepared;

    public static FormattedCharSequence mark(FormattedCharSequence text) {
        StableText stable = new StableText(text);
        synchronized (STABLE) {
            STABLE.add(stable);
            return stable;
        }
    }

    public static boolean isStable(FormattedCharSequence text) {
        if (Features.MICRO_OPTS.stableResults) {
            return text instanceof StableText;
        }

        synchronized (STABLE) {
            return STABLE.contains(text);
        }
    }

    @Override
    public boolean accept(FormattedCharSink sink) {
        return this.text.accept(sink);
    }

    @Generated
    StableText(FormattedCharSequence text) {
        this.text = text;
    }

    @Generated
    public Object getPrepared() {
        return this.prepared;
    }

    @Generated
    public void setPrepared(Object prepared) {
        this.prepared = prepared;
    }
}
