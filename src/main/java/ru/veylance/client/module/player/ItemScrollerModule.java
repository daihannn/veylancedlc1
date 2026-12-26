package ru.veylance.client.module.player;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.SliderSetting;


public final class ItemScrollerModule extends ClientModule {
    private final SliderSetting delaySetting;

    public ItemScrollerModule() {
        super("itemscroller", "ItemScroller", ModuleCategory.PLAYER, "hud-boot", 0.0F, false);
        this.delaySetting = (SliderSetting)this.addSetting(new SliderSetting("delay", "Задержка", 0, 100, 1, 50, "ms"));
    }

    public static ItemScrollerModule active() {
        return (ItemScrollerModule)activeImpl();
    }

    public long computeKey20() {
        return runStep84(this);
    }

    public static Object activeImpl() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        ItemScrollerModule itemScrollerModule;
        if (instance == null) {
            itemScrollerModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<ItemScrollerModule> clazz = ItemScrollerModule.class;
            itemScrollerModule = (ItemScrollerModule)instance2.getByClass(clazz);
        }

        return itemScrollerModule != null && itemScrollerModule.isEnabled() ? itemScrollerModule : null;
    }

    public static long runStep84(Object obj) {
        Object delayValue = ((ItemScrollerModule)obj).delaySetting.getValue();
        return Math.round(((Integer)delayValue).intValue());
    }
}
