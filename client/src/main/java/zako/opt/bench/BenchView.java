package zako.opt.bench;

import java.util.Locale;

public enum BenchView {
    NONE,
    TERRAIN,
    OVERVIEW,
    CROWD,
    ITEMS,
    BLOCKS,
    PISTONS,
    HOLOGRAMS;

    public String key() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    private static BenchView[] $values() {
        return new BenchView[]{NONE, TERRAIN, OVERVIEW, CROWD, ITEMS, BLOCKS, PISTONS, HOLOGRAMS};
    }
}
