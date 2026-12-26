package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModulePreviewSelection;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.gui.WorldScanRenderer;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class ScanWorldModule extends ClientModule {
    private static final List entries140;
    private static final long stamp473 = 6500L;
    private final ChoiceSetting modeSetting;
    private final BooleanSetting periodicSetting;
    private final SliderSetting intervalSetting;
    private final BooleanSetting ontotemSetting;
    private final BooleanSetting onkillSetting;
    private final SliderSetting durationSetting;
    private final SliderSetting widthSetting;
    private final SliderSetting radiusSetting;
    private long stamp474;
    private long stamp475;
    private int count1175;
    private Object state551;

    public ScanWorldModule() {
        super("scanworld", "ScanWorld", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", entries140, "Pulse"));
        this.periodicSetting = (BooleanSetting)this.addSetting(new BooleanSetting("periodic", "Periodic", true));
        this.intervalSetting = (SliderSetting)this.addSetting(new SliderSetting("interval", "Interval", 10, 150, 5, 30, "s", 10));
        this.ontotemSetting = (BooleanSetting)this.addSetting(new BooleanSetting("ontotem", "On totem", true));
        this.onkillSetting = (BooleanSetting)this.addSetting(new BooleanSetting("onkill", "On kill", true));
        this.durationSetting = (SliderSetting)this.addSetting(new SliderSetting("duration", "Duration", 5, 80, 1, 25, "s", 10));
        this.widthSetting = (SliderSetting)this.addSetting(new SliderSetting("width", "Width", 1, 32, 1, 10, "blocks"));
        this.radiusSetting = (SliderSetting)this.addSetting(new SliderSetting("radius", "Radius", 10, 256, 2, 80, "blocks"));
        this.count1175 = -1;
        this.addColorSettings(210, 260);
        SliderSetting intervalSetting = this.intervalSetting;
        BooleanSetting periodicSetting = this.periodicSetting;
        Objects.requireNonNull(this.periodicSetting);
        intervalSetting.setVisibility(makeBooleanSupplier37(periodicSetting));
    }

    public int mode() {
        return Math.max(0, entries140.indexOf(this.modeSetting.getValue()));
    }

    public float duration() {
        return this.durationSetting.getValue().intValue() / 10.0F;
    }

    public float width() {
        return this.widthSetting.getValue().intValue();
    }

    public float radius() {
        return this.radiusSetting.getValue().intValue();
    }

    public int color() {
        return this.getColors()[0];
    }

    @Override
    protected void onEnable() {
        this.count1175 = -1;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            this.stamp474 = System.currentTimeMillis();
            WorldScanRenderer.start(minecraft.player.position());
        }
    }

    @Override
    public void tick(Minecraft mc) {
        if (mc.level != this.state551) {
            this.state551 = mc.level;
            this.count1175 = -1;
            WorldScanRenderer.stop();
        }

        boolean selectedAndVisible = ModulePreviewSelection.isSelectedAndVisible(this);
        if (this.isActive() && mc.player != null && mc.level != null && (this.periodicSetting.getValue() || selectedAndVisible)) {
            long obj = System.currentTimeMillis();
            if (obj - this.stamp474 >= this.intervalSetting.getValue().intValue() * 100L) {
                WorldScanRenderer.start(mc.player.position());
                this.stamp474 = obj;
            }
        }
    }

    public void process335(Player player2, Entity entity) {
        if (player2 == Minecraft.getInstance().player && entity instanceof LivingEntity living && living != player2) {
            this.count1175 = living.getId();
            this.stamp475 = System.currentTimeMillis();
        }
    }

    public void process336(Entity entity, byte b) {
        if (this.isEnabled() && entity != null) {
            if (b == 35 && this.ontotemSetting.getValue()) {
                WorldScanRenderer.start(entity.position());
            } else if (b == 3
                && this.onkillSetting.getValue()
                && entity instanceof LivingEntity
                && entity.getId() == this.count1175
                && System.currentTimeMillis() - this.stamp475 <= 6500L) {
                this.count1175 = -1;
                WorldScanRenderer.start(entity.position());
            }
        }
    }

    public static BooleanSupplier makeBooleanSupplier37(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    static {
        List obj = List.of("Pulse", "Hologram", "Sonar", "Voxels");
        entries140 = obj;
    }

}
