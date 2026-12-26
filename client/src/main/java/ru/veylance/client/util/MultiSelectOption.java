package ru.veylance.client.util;
import ru.veylance.client.gui.LabelTranslations;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class MultiSelectOption {
    private final String label281;
    private final List entries59;
    private final Predicate predicate1;
    private final Consumer consumer3;

    public MultiSelectOption(String str, List list, Predicate pred, Consumer consumer) {
        this.label281 = str;
        this.entries59 = List.copyOf(list);
        this.predicate1 = pred;
        this.consumer3 = consumer;
    }

    public String label() {
        return LabelTranslations.label(this.label281);
    }

    public List values() {
        return this.entries59;
    }

    public boolean selected(Object obj) {
        return this.entries59.contains(obj) && this.predicate1.test(obj);
    }

    public void toggle(Object obj) {
        if (!this.entries59.contains(obj)) {
            throw new IllegalArgumentException("Unknown selection: " + obj);
        }

        this.consumer3.accept(obj);
    }
}
