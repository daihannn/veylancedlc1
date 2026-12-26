package zako.opt;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import lombok.Generated;
import ru.veylance.client.util.RecordSupport;
import zako.opt.feature.Feature;
import zako.opt.feature.FeatureGroup;
import zako.opt.feature.Features;
import zako.opt.feature.Range;
import zako.opt.feature.Setting;

public final class ZakoOptions {
    public static final String VERSION = Platform.loader().version("zakoopt");
    public static final List<ZakoOptions.Group> GROUPS = Arrays.stream(FeatureGroup.values()).map(ZakoOptions.FunctionHandler8.INSTANCE).toList();

    private static ZakoOptions.Group group(FeatureGroup group) {
        List<ZakoOptions.Option> options = new ArrayList<>();

        for (Feature f : Features.all()) {
            if (f.data().group() == group) {
                String[] requires = f.data().mixins();
                options.add(new ZakoOptions.Toggle(f.key(), makeConsumer9(f), makeSupplier13(f), requires));

                for (Field s : f.settings()) {
                    options.add(setting(f, s, requires));
                }
            }
        }

        return new ZakoOptions.Group(group, options);
    }

    private static ZakoOptions.Option setting(Feature f, Field s, String[] requires) {
        String key = s.getAnnotation(Setting.class).key();
        if (s.getType() == boolean.class) {
            return new ZakoOptions.Toggle(key, makeConsumer10(f, s), makeSupplier14(f, s), requires);
        } else {
            Range range = s.getAnnotation(Range.class);
            if (s.getType() == int.class && range != null) {
                return new ZakoOptions.Distance(
                    key, range.min(), range.max(), range.unit(), makeConsumer11(f, s), makeSupplier15(f, s), requires
                );
            } else {
                throw new IllegalStateException(
                    "Setting " + key + ": a " + s.getType().getSimpleName() + " field" + (s.getType() == int.class ? " needs @Range" : " is not supported")
                );
            }
        }
    }

    @Generated
    private ZakoOptions() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static Integer lmb_setting_3(Feature f, Field s) {
        return (Integer)f.get(s);
    }

    private static Boolean lmb_setting_1(Feature f, Field s) {
        return (Boolean)f.get(s);
    }

    private static Boolean lmb_group_1(Feature f) {
        return f.value;
    }

    private static void lmb_group_0(Feature f, Boolean b) {
        f.value = b;
    }

    public static Consumer<Boolean> makeConsumer9(Feature feature) {
        return new ZakoOptions.ConsumerHandler4(feature);
    }

    public static Supplier<Boolean> makeSupplier13(Feature feature) {
        return new ZakoOptions.SupplierHandler6(feature);
    }

    public static Consumer<Boolean> makeConsumer10(Feature feature, Field field) {
        return new ZakoOptions.ConsumerHandler5(feature, field);
    }

    public static Supplier<Boolean> makeSupplier14(Feature feature, Field field) {
        return new ZakoOptions.SupplierHandler7(feature, field);
    }

    public static Consumer<Integer> makeConsumer11(Feature feature, Field field) {
        return new ZakoOptions.ConsumerHandler6(feature, field);
    }

    public static Supplier<Integer> makeSupplier15(Feature feature, Field field) {
        return new ZakoOptions.SupplierHandler8(feature, field);
    }

    public record Distance(String key, int min, int max, String unit, Consumer<Integer> set, Supplier<Integer> get, String... requires)
        implements ZakoOptions.Option {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, ZakoOptions.Distance.class, "key;min;max;unit;set;get;requires", "1:key\n1:min\n1:max\n1:unit\n1:set\n1:get\n1:requires"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, ZakoOptions.Distance.class, "key;min;max;unit;set;get;requires", "1:key\n1:min\n1:max\n1:unit\n1:set\n1:get\n1:requires"
            );
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(
                this, o, ZakoOptions.Distance.class, "key;min;max;unit;set;get;requires", "1:key\n1:min\n1:max\n1:unit\n1:set\n1:get\n1:requires"
            );
        }
    }

    public record Group(FeatureGroup type, List<ZakoOptions.Option> options) {
        public List<ZakoOptions.Option> available() {
            return this.options.stream().filter(ZakoOptions.Group.PredicateHandler11.INSTANCE).toList();
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, ZakoOptions.Group.class, "type;options", "1:type\n1:options");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ZakoOptions.Group.class, "type;options", "1:type\n1:options");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, ZakoOptions.Group.class, "type;options", "1:type\n1:options");
        }

        public static final class PredicateHandler11 implements Predicate {
            public static final ZakoOptions.Group.PredicateHandler11 INSTANCE = new ZakoOptions.Group.PredicateHandler11();

            @Override
            public boolean test(Object obj) {
                return ((ZakoOptions.Option)obj).available();
            }
        }
    }

    public sealed interface Option permits ZakoOptions.Toggle, ZakoOptions.Distance {
        String key();

        String[] requires();

        default boolean available() {
            return this.requires().length == 0 || Arrays.stream(this.requires()).anyMatch(makePredicate40());
        }

        static Predicate<String> makePredicate40() {
            return ZakoOptions.Option.PredicateHandler12.INSTANCE;
        }

        final class PredicateHandler12 implements Predicate {
            public static final ZakoOptions.Option.PredicateHandler12 INSTANCE = new ZakoOptions.Option.PredicateHandler12();

            @Override
            public boolean test(Object obj) {
                return MixinPlugin.applies((String)obj);
            }
        }
    }

    public static final class ConsumerHandler4 implements Consumer {
        private final Feature capture0;

        public ConsumerHandler4(Feature feature) {
            this.capture0 = feature;
        }

        @Override
        public void accept(Object obj) {
            ZakoOptions.lmb_group_0(this.capture0, (Boolean)obj);
        }
    }

    public static final class SupplierHandler6 implements Supplier {
        private final Feature capture0;

        public SupplierHandler6(Feature feature) {
            this.capture0 = feature;
        }

        @Override
        public Object get() {
            return ZakoOptions.lmb_group_1(this.capture0);
        }
    }

    public static final class ConsumerHandler5 implements Consumer {
        private final Feature capture0;
        private final Field capture1;

        public ConsumerHandler5(Feature feature, Field field) {
            this.capture0 = feature;
            this.capture1 = field;
        }

        @Override
        public void accept(Object obj) {
            this.capture0.set(this.capture1, (Boolean)obj);
        }
    }

    public static final class SupplierHandler7 implements Supplier {
        private final Feature capture0;
        private final Field capture1;

        public SupplierHandler7(Feature feature, Field field) {
            this.capture0 = feature;
            this.capture1 = field;
        }

        @Override
        public Object get() {
            return ZakoOptions.lmb_setting_1(this.capture0, this.capture1);
        }
    }

    public static final class ConsumerHandler6 implements Consumer {
        private final Feature capture0;
        private final Field capture1;

        public ConsumerHandler6(Feature feature, Field field) {
            this.capture0 = feature;
            this.capture1 = field;
        }

        @Override
        public void accept(Object obj) {
            this.capture0.set(this.capture1, (Integer)obj);
        }
    }

    public static final class SupplierHandler8 implements Supplier {
        private final Feature capture0;
        private final Field capture1;

        public SupplierHandler8(Feature feature, Field field) {
            this.capture0 = feature;
            this.capture1 = field;
        }

        @Override
        public Object get() {
            return ZakoOptions.lmb_setting_3(this.capture0, this.capture1);
        }
    }

    public static final class FunctionHandler8 implements Function {
        public static final ZakoOptions.FunctionHandler8 INSTANCE = new ZakoOptions.FunctionHandler8();

        @Override
        public Object apply(Object obj) {
            return ZakoOptions.group((FeatureGroup)obj);
        }
    }

    public record Toggle(String key, Consumer<Boolean> set, Supplier<Boolean> get, String... requires) implements ZakoOptions.Option {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ZakoOptions.Toggle.class, "key;set;get;requires", "1:key\n1:set\n1:get\n1:requires");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ZakoOptions.Toggle.class, "key;set;get;requires", "1:key\n1:set\n1:get\n1:requires");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, ZakoOptions.Toggle.class, "key;set;get;requires", "1:key\n1:set\n1:get\n1:requires");
        }
    }
}
