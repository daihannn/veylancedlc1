package ru.veylance.client.module.player;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.MultiSelectSetting;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

public final class NoPushModule extends ClientModule {
    private final BooleanSetting fluidsSetting;
    private final BooleanSetting blocksSetting;
    private final BooleanSetting entitiesSetting;
    private final BooleanSetting fishingHookSetting;
    private final MultiSelectSetting sourcesSetting;

    public NoPushModule() {
        super("nopush", "NoPush", ModuleCategory.PLAYER, "hud-user", 80.0F, false);
        this.fluidsSetting = new BooleanSetting("fluids", "Fluids", true);
        this.blocksSetting = new BooleanSetting("blocks", "Blocks", true);
        this.entitiesSetting = new BooleanSetting("entities", "Entities", true);
        this.fishingHookSetting = new BooleanSetting("fishingHook", "Fishing hook", true);
        BooleanSetting fluidsSetting = this.fluidsSetting;
        BooleanSetting blocksSetting = this.blocksSetting;
        BooleanSetting entitiesSetting = this.entitiesSetting;
        BooleanSetting fishingHookSetting = this.fishingHookSetting;
        List list = List.of(fluidsSetting, blocksSetting, entitiesSetting, fishingHookSetting);
        this.sourcesSetting = (MultiSelectSetting)this.addSetting(new MultiSelectSetting("sources", "Sources", list));
    }

    public BooleanSetting resolveBooleanSetting32() {
        Object obj = this;
        return (BooleanSetting)(((NoPushModule)obj).fluidsSetting);
        }

    public BooleanSetting resolveBooleanSetting29() {
        Object obj = this;
        return (BooleanSetting)(((NoPushModule)obj).blocksSetting);
        }

    public BooleanSetting resolveBooleanSetting30() {
        Object obj = this;
        return (BooleanSetting)(((NoPushModule)obj).entitiesSetting);
        }

    public BooleanSetting resolveBooleanSetting31() {
        Object obj = this;
        return (BooleanSetting)(((NoPushModule)obj).fishingHookSetting);
        }

    public MultiSelectSetting resolveMultiSelectSetting5() {
        Object obj = this;
        return (MultiSelectSetting)(((NoPushModule)obj).sourcesSetting);
        }

    public boolean check273(Entity entity) {
        return runStep112(this, entity);
    }

    public boolean check270(Entity var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        BooleanSetting blocksSetting = ((NoPushModule)obj).blocksSetting;
        return runStep346(obj, obj2, blocksSetting);
        }

    public boolean check271(Entity entity) {
        return runStep322(this, entity);
    }

    public boolean check272(Entity entity) {
        return runStep255(this, entity);
    }

    public static boolean runStep322(Object obj, Object obj2) {
        BooleanSetting entitiesSetting = ((NoPushModule)obj).entitiesSetting;
        return runStep346(obj, obj2, entitiesSetting);
    }

    public static boolean runStep255(Object obj, Object obj2) {
        BooleanSetting fishingHookSetting = ((NoPushModule)obj).fishingHookSetting;
        return runStep346(obj, obj2, fishingHookSetting);
    }

    public static boolean runStep112(Object obj, Object obj2) {
        BooleanSetting fluidsSetting = ((NoPushModule)obj).fluidsSetting;
        return runStep346(obj, obj2, fluidsSetting);
    }

    public static boolean runStep346(Object obj, Object obj2, Object obj3) {
        if (((NoPushModule)obj).isEnabled()) {
            Object obj4 = ((BooleanSetting)obj3).getValue();
            if ((Boolean)obj4 && obj2 != null) {
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft == null) {
                    return false;
                }

                LocalPlayer player = minecraft.player;
                return obj2 == player;
            }
        }

        return false;
    }
}
