package ru.veylance.client.module;

public enum ModuleCategory {
    COMBAT(0),
    MOVEMENT(1),
    PLAYER(2),
    VISUALS(3),
    MISC(4),
    EVENTS(7),
    BOTS(8),
    FRIENDS(9),
    SAFE_MODE(10);

    private final int index;

    ModuleCategory(int i) {
        this.index = i;
    }

    public int getIndex() {
        return this.index;
    }

    private static ModuleCategory[] $values() {
        return new ModuleCategory[]{COMBAT, MOVEMENT, PLAYER, VISUALS, MISC, EVENTS, BOTS, FRIENDS, SAFE_MODE};
    }
}
