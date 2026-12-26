package zako.opt.bench;

import net.minecraft.network.chat.Component;
import zako.opt.ZakoOptConfig;

public class MonitorScreen extends ProgressScreen {
    private static MonitorScreen shown;

    public static void pollKey() {
        shown = null;
    }

    public static void show() {
        Bench.resetFrames();
        MemoryGraph.reset();
        shown = new MonitorScreen();
    }

    public static MonitorScreen shown() {
        return shown;
    }

    @Override
    protected Component stage() {
        return Component.translatable(ZakoOptConfig.enabled ? "zakoopt.bench.compare.on" : "zakoopt.bench.compare.off");
    }

    @Override
    protected int percent() {
        return -1;
    }

    @Override
    protected Component hint() {
        return Component.empty();
    }
}
