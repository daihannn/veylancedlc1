package ru.veylance.client.module;
import ru.veylance.client.gui.LabelTranslations;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class ChoiceSetting extends Setting<String> {
    private List<String> options;
    private List<String> localizedOptions;
    private final Map<String, String> aliases = new HashMap<>();

    public ChoiceSetting(String id, String displayName, List<String> options, String defaultValue) {
        super(id, displayName, defaultValue);
        this.setOptions(options);
    }

    public void setOptions(List<String> list) {
        List options = List.copyOf(list);
        if (!options.isEmpty()
            && !options.stream().anyMatch(((Predicate)((_p0) -> ((String)_p0).isBlank())))
            && options.stream().distinct().count() == options.size()
            && options.contains(this.getDefaultValue())) {
            this.options = options;
            this.localizedOptions = options.stream().map(((Function)((_p0) -> LabelTranslations.label((String)_p0)))).toList();
            if (this.getValue() != null && !options.contains(this.getValue())) {
                this.setValue(this.getValue());
            }
        } else {
            throw new IllegalArgumentException("Invalid choice options or default: " + this.getId());
        }
    }

    public List<String> getOptions() {
        return this.options;
    }

    public List<String> getLocalizedOptions() {
        return this.localizedOptions;
    }

    public String getLocalizedValue() {
        return this.localizedOptions.get(this.getSelectedIndex());
    }

    public int getSelectedIndex() {
        return this.options.indexOf(this.getValue());
    }

    public void setSelectedIndex(int i) {
        if (i >= 0 && i < this.options.size()) {
            this.setValue(this.options.get(i));
        }
    }

    public void cycle() {
        this.setSelectedIndex((this.getSelectedIndex() + 1) % this.options.size());
    }

    public ChoiceSetting addAlias(String str, String str2) {
        if (this.options.contains(str2)) {
            Stream obj = this.options.stream();
            Objects.requireNonNull(str);
            if (!obj.anyMatch(makePredicate10(str))) {
                this.aliases.put(str.strip().toLowerCase(Locale.ROOT), str2);
                return this;
            }
        }

        throw new IllegalArgumentException("Invalid choice alias: " + this.getId() + " " + str);
    }

    public void setValue(String str) {
        if (str != null) {
            for (String str2 : this.options) {
                if (str2.equalsIgnoreCase(str.strip())) {
                    this.updateValue(str2);
                    return;
                }
            }

            String obj = this.aliases.get(str.strip().toLowerCase(Locale.ROOT));
            if (obj != null) {
                this.updateValue(obj);
                return;
            }
        }

        this.updateValue(this.getDefaultValue());
    }

    @Override
    public void load(String str) {
        this.setValue(str);
    }

    public static Predicate<String> makePredicate10(String str) {
        return (_p0) -> str.equalsIgnoreCase((String)_p0);
    }

}
