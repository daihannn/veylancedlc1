package zako.opt.text;

public class HitRate {
    private static final int WINDOW = 4096;
    private static final long REST_NS = 2000000000L;
    private int lookups;
    private int hits;
    private long restUntil;

    public boolean resting() {
        return System.nanoTime() < this.restUntil;
    }

    public void count(boolean hit) {
        if (hit) {
            this.hits++;
        }

        if (++this.lookups >= 4096) {
            if (this.hits * 2 < this.lookups) {
                this.restUntil = System.nanoTime() + 2000000000L;
            }

            this.lookups = this.hits = 0;
        }
    }
}
