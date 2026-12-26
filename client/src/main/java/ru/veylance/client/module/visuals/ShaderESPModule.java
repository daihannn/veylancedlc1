package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModulePreviewAnimator;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.api.VeylanceApiClient;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

public final class ShaderESPModule extends ClientModule {
    public static final List entries141;
    private final ChoiceSetting modeSetting;
    private final BooleanSetting outlineSetting;
    private final SliderSetting glowSizeSetting;
    private final SliderSetting glowStrengthSetting;
    private final SliderSetting fillOpacitySetting;
    private final SliderSetting brightnessSetting;
    private final SliderSetting speedSetting;
    private final BooleanSetting mobsSetting;
    private final BooleanSetting throughArmorSetting;
    public static final int count1176 = 65280;

    public ShaderESPModule() {
        super("shaderesp", "ShaderESP", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", entries141, "Neon"));
        this.outlineSetting = (BooleanSetting)this.addSetting(new BooleanSetting("outline", "Outline", true));
        this.glowSizeSetting = (SliderSetting)this.addSetting(new SliderSetting("glowSize", "Glow size", 2, 40, 1, 16, "px"));
        this.glowStrengthSetting = (SliderSetting)this.addSetting(new SliderSetting("glowStrength", "Glow strength", 0, 30, 1, 15, "", 10));
        this.fillOpacitySetting = (SliderSetting)this.addSetting(new SliderSetting("fillOpacity", "Fill opacity", 0, 100, 5, 60, "%"));
        this.brightnessSetting = (SliderSetting)this.addSetting(new SliderSetting("brightness", "Brightness", 30, 300, 10, 100, "%"));
        this.speedSetting = (SliderSetting)this.addSetting(new SliderSetting("speed", "Animation speed", 0, 300, 10, 100, "%"));
        this.mobsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("mobs", "Mobs", false));
        this.throughArmorSetting = (BooleanSetting)this.addSetting(new BooleanSetting("throughArmor", "Through armor", false));
        this.addColorSettings(210, 260, "Team");
    }

    public static ShaderESPModule active() {
        ShaderESPModule shaderESPModule = (ShaderESPModule)ModuleRegistry.INSTANCE.getByClass(ShaderESPModule.class);
        return shaderESPModule != null && shaderESPModule.isActive() ? shaderESPModule : null;
    }

    public boolean isValid31(Entity entity) {
        Minecraft minecraft = Minecraft.getInstance();
        if (entity == null || !entity.isAlive()) {
            return false;
        } else if (entity == minecraft.player) {
            return ModulePreviewAnimator.INSTANCE.isCameraOutsidePlayer() && this.isActive();
        } else if (!this.isEnabled()) {
            return false;
        } else if (entity.getBbWidth() < 2.5F && entity.getBoundingBox().contains(minecraft.gameRenderer.mainCamera().position())) {
            return false;
        } else {
            return entity instanceof Player ? !((Player)entity).isSpectator() : this.mobsSetting.getValue() && entity instanceof Mob;
        }
    }

    public static boolean hasMatch25(Entity entity) {
        if (!(entity instanceof Player player2)) {
            return false;
        } else {
            Minecraft minecraft = Minecraft.getInstance();
            if (player2 == minecraft.player) {
                return false;
            }

            String obj = player2.getGameProfile().name();
            if (obj != null && FriendsManager.INSTANCE.contains(obj)) {
                return true;
            }

            VeylanceApiClient.Party obj2 = VeylanceApiClient.party();
            if (obj2 != null && obj != null) {
                for (VeylanceApiClient.Member member : obj2.members()) {
                    if (obj.equalsIgnoreCase(member.name())) {
                        return true;
                    }
                }
            }

            return minecraft.player != null && player2.getTeam() != null && player2.isAlliedTo(minecraft.player);
        }
    }

    public int blendColor22() {
        return Math.max(0, entries141.indexOf(this.modeSetting.getValue()));
    }

    public boolean check326() {
        return this.colorMode("Team");
    }

    public boolean outline() {
        return this.outlineSetting.getValue();
    }

    public float glowSize() {
        return this.glowSizeSetting.getValue().intValue();
    }

    public float glowStrength() {
        return this.glowStrengthSetting.getValue().intValue() / 10.0F;
    }

    public float fillOpacity() {
        return this.fillOpacitySetting.getValue().intValue() / 100.0F;
    }

    public float brightness() {
        return this.brightnessSetting.getValue().intValue() / 100.0F;
    }

    public float speed() {
        return this.speedSetting.getValue().intValue() / 100.0F;
    }

    public boolean throughArmor() {
        return this.throughArmorSetting.getValue();
    }

    static {
        List obj = List.of("Neon", "Aura", "Galaxy", "Comic");
        entries141 = obj;
    }
}
