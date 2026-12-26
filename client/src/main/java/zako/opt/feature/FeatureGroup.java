package zako.opt.feature;

import lombok.Generated;
import net.minecraft.network.chat.Component;

public enum FeatureGroup {
    RENDER("render"),
    ITEMS("items"),
    SPAWNERS("spawners"),
    BLOCKS("blocks"),
    CREATE("create"),
    PARTICLES("particles"),
    INTERFACE("interface"),
    MEMORY("memory");

    private final String key;

    public Component title() {
        return Component.translatable("zakoopt.group." + this.key);
    }

    public Component description() {
        return Component.translatable("zakoopt.group." + this.key + ".description");
    }

    @Generated
    public String key() {
        return this.key;
    }

    @Generated
    FeatureGroup(final String key) {
        this.key = key;
    }

    private static FeatureGroup[] $values() {
        return new FeatureGroup[]{RENDER, ITEMS, SPAWNERS, BLOCKS, CREATE, PARTICLES, INTERFACE, MEMORY};
    }
}
