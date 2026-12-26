package zako.opt.gl;

import java.lang.reflect.Field;
import lombok.Generated;
import ru.veylance.client.util.Exceptions;
import zako.opt.feature.Features;

public final class LunarMultiDraw {
    private static final ClassValue<Field> FIELD = new ClassValue<Field>() {
        protected Field computeValue(Class<?> type) {
            try {
                try {
                    Field field = type.getDeclaredField("lunar$unroll");
                    field.setAccessible(true);
                    return field;
                } catch (Throwable failure) {
                    if (!(failure instanceof RuntimeException) && !(failure instanceof NoSuchFieldException)) {
                        throw Exceptions.rethrow(failure);
                    }

                    Exception obj = (Exception)failure;
                    return null;
                }
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }
    };

    public static void keep(Object owner) {
        try {
            Field field = Features.LUNAR_MULTIDRAW.on ? FIELD.get(owner.getClass()) : null;
            if (field != null) {
                try {
                    field.set(owner, Boolean.FALSE);
                } catch (Throwable failure) {
                    if (!(failure instanceof IllegalAccessException illegalAccessException)) {
                        throw Exceptions.rethrow(failure);
                    }
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Generated
    private LunarMultiDraw() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
