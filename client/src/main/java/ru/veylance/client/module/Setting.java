package ru.veylance.client.module;
import ru.veylance.client.gui.LabelTranslations;

import java.util.Objects;
import java.util.function.BooleanSupplier;

public abstract class Setting<T> {
    private final String id;
    private final String displayName;
    private final T defaultValue;
    private T value;
    private Runnable changeListener = ((Runnable)(() -> { Setting.writeValue153(); }));
    private BooleanSupplier visibility = ((BooleanSupplier)(() -> Setting.readValue234()));

    protected Setting(String id, String displayName, T defaultValue) {
        this.id = Objects.requireNonNull(id);
        this.displayName = Objects.requireNonNull(displayName);
        this.defaultValue = Objects.requireNonNull(defaultValue);
        this.value = defaultValue;
    }

    public final String getId() {
        return this.id;
    }

    public final String getName() {
        return LabelTranslations.label(this.displayName);
    }

    public final T getValue() {
        return this.value;
    }

    public final T getDefaultValue() {
        return this.defaultValue;
    }

    public abstract void setValue(T val);

    public abstract void load(String str);

    public String serialize() {
        return this.value.toString();
    }

    public final boolean isVisible() {
        return this.visibility.getAsBoolean();
    }

    public final void setVisibility(BooleanSupplier booleanSupplier) {
        this.visibility = Objects.requireNonNull(booleanSupplier);
    }

    public final void requireVisibility(BooleanSupplier condition) {
        BooleanSupplier existing=this.visibility;
        this.visibility=()->condition.getAsBoolean()&&existing.getAsBoolean();
    }

    protected final void updateValue(T val) {
        if (!Objects.equals(this.value, val)) {
            this.value = Objects.requireNonNull(val);
            this.changeListener.run();
        }
    }

    public final void setChangeListener(Runnable task) {
        this.changeListener = Objects.requireNonNull(task);
    }

    private static boolean lmb_new_1() {
        return true;
    }

    private static void lmb_new_0() {
    }

    public static void execStep505(Object obj, Object obj2) {
        Object obj3 = obj;
        if (obj != obj2) {
            for (Object obj4 : ((ClientModule)obj2).getSettings()) {
                Setting obj5 = (Setting)obj4;
                boolean flag = obj5 instanceof ActionSetting;
                if (!flag) {
                    for (Object obj6 : ((ClientModule)obj3).getSettings()) {
                        Setting obj7 = (Setting)obj6;
                        String id = obj7.getId();
                        String id2 = obj5.getId();
                        boolean flag2 = id.equals(id2);
                        if (flag2) {
                            String obj8 = obj7.serialize();
                            obj5.load(obj8);
                            break;
                        }
                    }
                }
            }
        }
    }

    public static void writeValue153() {
        lmb_new_0();
    }

    public static boolean readValue234() {
        return lmb_new_1();
    }

}
