package zako.opt;

import lombok.Generated;
import net.minecraft.network.chat.Component;
import zako.opt.feature.Feature;
import zako.opt.feature.Features;

public final class Blocked {
    public static Component reason(String key) {
        Feature feature = Features.byKey(key);
        String cause = feature == null ? null : feature.blocked();
        return cause == null
            ? null
            : Component.translatable("zakoopt.blocked", cause.startsWith("zakoopt.") ? Component.translatable(cause) : Component.literal(cause));
    }

    @Generated
    private Blocked() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
