package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

public final class ItemESPModule extends ClientModule {
    private final ChoiceSetting choiceSetting17 = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", List.of("Glitch", "Ghost"), "Glitch"));
    private final SliderSetting sliderSetting39 = (SliderSetting)this.addSetting(new SliderSetting("intensity", "Brightness", 30, 300, 10, 120, "%"));
    private final SliderSetting sliderSetting40 = (SliderSetting)this.addSetting(new SliderSetting("fill", "Fill opacity", 0, 100, 5, 40, "%"));

    public ItemESPModule() {
        super("itemesp", "ItemESP", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(210, 260, "Item");
    }

    public static ItemESPModule active() {
        ItemESPModule obj = ModuleRegistry.INSTANCE == null ? null : (ItemESPModule)ModuleRegistry.INSTANCE.getByClass(ItemESPModule.class);
        return obj != null && obj.isEnabled() && !ModuleSuspension.isSuspended() ? obj : null;
    }

    public boolean isValid27(Entity entity) {
        return entity instanceof ItemEntity && ((ItemEntity)entity).isAlive() && Minecraft.getInstance().player != null;
    }

    public boolean check312() {
        return "Ghost".equals(this.choiceSetting17.getValue());
    }

    public float intensity() {
        return this.sliderSetting39.getValue().intValue() / 100.0F;
    }

    public float fillOpacity() {
        return this.sliderSetting40.getValue().intValue() / 100.0F;
    }

    public boolean check313() {
        return this.colorMode("Item");
    }
}
