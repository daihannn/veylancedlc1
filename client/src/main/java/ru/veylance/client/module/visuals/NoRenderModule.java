package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.MultiSelectSetting;

import java.util.List;

public final class NoRenderModule extends ClientModule {
    private final BooleanSetting fireSetting = new BooleanSetting("fire", "Fire", true);
    private final BooleanSetting lavaSetting = new BooleanSetting("lava", "Lava", true);
    private final BooleanSetting effectsSetting = new BooleanSetting("effects", "Effects", true);
    private final BooleanSetting blackheartsSetting = new BooleanSetting("blackHearts", "Black hearts", true);
    private final BooleanSetting shakeSetting = new BooleanSetting("shake", "Shake", true);
    private final BooleanSetting titlesSetting = new BooleanSetting("titles", "Titles", true);
    private final BooleanSetting bossbarSetting = new BooleanSetting("bossbar", "Bossbar", true);
    private final BooleanSetting scoreboardSetting = new BooleanSetting("scoreboard", "Scoreboard", true);
    private final BooleanSetting booleanSetting35 = new BooleanSetting("chat", "Chat", false);
    private final BooleanSetting wallsSetting = new BooleanSetting("walls", "Through walls", true);
    private final MultiSelectSetting hideSetting = (MultiSelectSetting)this.addSetting(
        new MultiSelectSetting("hide", "Hide", List.of(this.fireSetting, this.lavaSetting, this.effectsSetting, this.blackheartsSetting, this.shakeSetting, this.titlesSetting, this.bossbarSetting, this.scoreboardSetting, this.wallsSetting, this.booleanSetting35))
    );

    public NoRenderModule() {
        super("norender", "NoRender", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
    }

    public MultiSelectSetting resolveMultiSelectSetting8() {
        return this.hideSetting;
    }

    public BooleanSetting resolveBooleanSetting45() {
        return this.fireSetting;
    }

    public BooleanSetting resolveBooleanSetting44() {
        return this.effectsSetting;
    }

    public BooleanSetting resolveBooleanSetting42() {
        return this.blackheartsSetting;
    }

    public BooleanSetting resolveBooleanSetting47() {
        return this.shakeSetting;
    }

    public BooleanSetting resolveBooleanSetting48() {
        return this.titlesSetting;
    }

    public BooleanSetting resolveBooleanSetting43() {
        return this.bossbarSetting;
    }

    public BooleanSetting resolveBooleanSetting46() {
        return this.scoreboardSetting;
    }

    public boolean hides(NoRenderModule.Aspect aspect) {
        if (!this.isEnabled()) {
            return false;
        }

        return switch (aspect) {
            case FIRE -> this.fireSetting.getValue();
            case LAVA -> this.lavaSetting.getValue();
            case EFFECTS -> this.effectsSetting.getValue();
            case BLACK_HEARTS -> this.blackheartsSetting.getValue();
            case SHAKE -> this.shakeSetting.getValue();
            case TITLES -> this.titlesSetting.getValue();
            case BOSS_BAR -> this.bossbarSetting.getValue();
            case SCOREBOARD -> this.scoreboardSetting.getValue();
            case WALLS -> this.wallsSetting.getValue();
            case CHAT -> this.booleanSetting35.getValue();
        };
    }

    public static boolean hidden(NoRenderModule.Aspect aspect) {
        ClientModule byId = ModuleRegistry.INSTANCE.getById("norender");
        return byId instanceof NoRenderModule && ((NoRenderModule)byId).hides(aspect);
    }

    public enum Aspect {
        FIRE,
        LAVA,
        EFFECTS,
        BLACK_HEARTS,
        SHAKE,
        TITLES,
        BOSS_BAR,
        SCOREBOARD,
        WALLS,
        CHAT;

        private static NoRenderModule.Aspect[] $values() {
            return new NoRenderModule.Aspect[]{FIRE, LAVA, EFFECTS, BLACK_HEARTS, SHAKE, TITLES, BOSS_BAR, SCOREBOARD, WALLS, CHAT};
        }
    }
}
