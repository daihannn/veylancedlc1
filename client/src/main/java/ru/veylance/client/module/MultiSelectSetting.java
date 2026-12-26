package ru.veylance.client.module;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public final class MultiSelectSetting extends Setting<String> {
    private final List<BooleanSetting> entries60;

    public MultiSelectSetting(String id, String displayName, List<BooleanSetting> options) {
        super(id, displayName, serializeDefaults(options));
        this.entries60 = List.copyOf(options);
        if (!options.isEmpty() && options.stream().map(((Function)((_p0) -> ((BooleanSetting)_p0).getId()))).distinct().count() == options.size()) {
            Iterator obj = this.entries60.iterator();

            while (obj.hasNext()) {
                ((BooleanSetting)obj.next()).setChangeListener(makeRunnable7(this));
            }

            this.updateSelection();
        } else {
            throw new IllegalArgumentException("Empty or duplicate multi-select options: " + id);
        }
    }

    public List<BooleanSetting> getOptions() {
        return this.entries60;
    }

    public int getSelectedCount() {
        return (int)this.entries60.stream().filter(((Predicate)((_p0) -> (Boolean)((BooleanSetting)_p0).getValue()))).count();
    }

    public boolean isSelected(BooleanSetting booleanSetting) {
        return this.entries60.contains(booleanSetting) && booleanSetting.getValue();
    }

    public void toggle(BooleanSetting booleanSetting) {
        if (this.entries60.contains(booleanSetting)) {
            booleanSetting.toggle();
        }
    }

    public void setValue(String str) {
        String obj = str == null ? this.getDefaultValue() : str;
        Set set = obj.isBlank()
            ? Set.of()
            : (Set)Arrays.stream(obj.split(",", -1)).map(((Function)((_p0) -> ((String)_p0).strip()))).collect(Collectors.toCollection(((Supplier)(() -> new HashSet()))));
        if (!((Set)this.entries60.stream().map(((Function)((_p0) -> ((BooleanSetting)_p0).getId()))).collect(Collectors.toSet())).containsAll(set)) {
            set = (Set)Arrays.stream(this.getDefaultValue().split(",")).filter(((Predicate)((_p0) -> MultiSelectSetting.readValue1048((String)_p0)))).collect(Collectors.toSet());
        }

        for (BooleanSetting booleanSetting : this.entries60) {
            booleanSetting.setValue(set.contains(booleanSetting.getId()));
        }

        this.updateSelection();
    }

    @Override
    public void load(String str) {
        this.setValue(str);
    }

    private void updateSelection() {
        this.updateValue((String)this.entries60.stream().filter(((Predicate)((_p0) -> (Boolean)((BooleanSetting)_p0).getValue()))).map(((Function)((_p0) -> ((BooleanSetting)_p0).getId()))).collect(Collectors.joining(",")));
    }

    private static String serializeDefaults(List<BooleanSetting> list) {
        Objects.requireNonNull(list);
        return (String)list.stream().filter(((Predicate)((_p0) -> (Boolean)((BooleanSetting)_p0).getDefaultValue()))).map(((Function)((_p0) -> ((BooleanSetting)_p0).getId()))).collect(Collectors.joining(","));
    }

    private static boolean lmb_setValue_0(String str) {
        return !str.isEmpty();
    }

    public static Runnable makeRunnable7(MultiSelectSetting multiSelectSetting) {
        return () -> { MultiSelectSetting.writeValue692(multiSelectSetting); };
    }

    public static void writeValue692(MultiSelectSetting multiSelectSetting) {
        multiSelectSetting.updateSelection();
    }

    public static boolean readValue1048(String str) {
        return lmb_setValue_0(str);
    }

}
