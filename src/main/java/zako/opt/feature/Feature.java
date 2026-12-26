package zako.opt.feature;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import lombok.Generated;
import ru.veylance.client.util.Exceptions;
import zako.opt.MixinPlugin;

public abstract class Feature {
    private final FeatureData data = this.getClass().getAnnotation(FeatureData.class);
    private final String property = "zakoopt." + this.data.key();
    private final List<Field> settings = Arrays.stream(this.getClass().getFields()).filter(((Predicate)((_p0) -> Feature.lmb_new_0((Field)_p0)))).toList();
    private final boolean available = this.data.mixins().length == 0 || Arrays.stream(this.data.mixins()).anyMatch(((Predicate)((_p0) -> MixinPlugin.applies((String)_p0))));
    public boolean value = this.data.enabled();
    public boolean on;
    public volatile boolean broken;

    public String blocked() {
        return null;
    }

    public void refresh() {
        this.on = this.flag(this.value) && this.blocked() == null && this.available() && !this.broken;
    }

    public String key() {
        return this.data.key();
    }

    protected boolean flag(boolean configured) {
        return this.flag0(this.property, configured);
    }

    protected boolean flag(String name, boolean configured) {
        return this.flag0("zakoopt." + name, configured);
    }

    private boolean flag0(String property, boolean configured) {
        if (!Features.active) {
            return false;
        }

        String p = System.getProperty(property);
        return p == null ? configured : Boolean.parseBoolean(p);
    }

    public Object get(Field setting) {
        try {
            try {
                return setting.get(this);
            } catch (Throwable failure) {
                if (failure instanceof IllegalAccessException) {
                    throw Exceptions.rethrow((IllegalAccessException)failure);
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public void set(Field setting, Object value) {
        try {
            try {
                setting.set(this, value);
            } catch (Throwable failure) {
                if (failure instanceof IllegalAccessException) {
                    throw Exceptions.rethrow((IllegalAccessException)failure);
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Generated
    public FeatureData data() {
        return this.data;
    }

    @Generated
    public String property() {
        return this.property;
    }

    @Generated
    public List<Field> settings() {
        return this.settings;
    }

    @Generated
    public boolean available() {
        return this.available;
    }

    @Generated
    public boolean value() {
        return this.value;
    }

    @Generated
    public boolean on() {
        return this.on;
    }

    @Generated
    public boolean broken() {
        return this.broken;
    }

    private static boolean lmb_new_0(Field f) {
        return f.isAnnotationPresent(Setting.class);
    }

}
