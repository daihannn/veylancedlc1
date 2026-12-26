package ru.veylance.client.gui;

import java.util.LinkedHashMap;
import java.util.Map.Entry;

public class MenuThemeCacheMap extends LinkedHashMap {
    public MenuThemeCacheMap(int i, float f, boolean flag) {
        super(i, f, flag);
    }

    @Override
    protected boolean removeEldestEntry(Entry eldest) {
        return this.size() > 128;
    }
}
