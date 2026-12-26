package ru.veylance.client.module.player;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.util.PvpStateTracker;

import java.util.ArrayList;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ShulkerBoxBlock;

public final class LockSlotModule extends ClientModule {
    private final BooleanSetting[] booleanSettingArray = new BooleanSetting[9];
    private final BooleanSetting onlyInPvPSetting;
    private final BooleanSetting swordsSetting;
    private final BooleanSetting maceSetting;
    private final BooleanSetting shulkerBoxesSetting;

    public LockSlotModule() {
        super("lockslot", "LockSlot", ModuleCategory.PLAYER, "hud-boot", 0.0F, false);
        this.onlyInPvPSetting = (BooleanSetting)this.addSetting(new BooleanSetting("onlypvp", "Only in PvP", true));
        this.swordsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("swords", "Swords", false));
        this.maceSetting = (BooleanSetting)this.addSetting(new BooleanSetting("mace", "Mace", false));
        this.shulkerBoxesSetting = (BooleanSetting)this.addSetting(new BooleanSetting("shulkers", "Shulker boxes", false));
        ArrayList list = new ArrayList();

        for (int i = 0; i < 9; i++) {
            BooleanSetting[] obj = this.booleanSettingArray;
            int i2 = i + 1;
            String str = ("slot" + i2);
            int i3 = i + 1;
            String str2 = ("Slot " + i3);
            BooleanSetting booleanSetting = new BooleanSetting(str, str2, false);
            obj[i] = booleanSetting;
            Object obj2 = this.booleanSettingArray[i];
            list.add(obj2);
        }

        this.addSetting(new MultiSelectSetting("slots", "Locked slots", list));
    }

    public static LockSlotModule active() {
        return (LockSlotModule)activeImpl();
    }

    public boolean check262(ItemStack stack, int i) {
        return runStep59(this, stack, i);
    }

    public static Object activeImpl() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        LockSlotModule lockSlotModule;
        if (instance == null) {
            lockSlotModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<LockSlotModule> clazz = LockSlotModule.class;
            lockSlotModule = (LockSlotModule)instance2.getByClass(clazz);
        }

        return lockSlotModule != null && lockSlotModule.isEnabled() ? lockSlotModule : null;
    }

    public static boolean runStep59(Object obj, Object obj2, int i) {
        if (obj2 != null && !((ItemStack)obj2).isEmpty()) {
            if (i >= 0 && i < 9) {
                Object obj3 = ((LockSlotModule)obj).booleanSettingArray[i].getValue();
                if ((Boolean)obj3) {
                    return true;
                }
            }

            Object onlyInPvPValue = ((LockSlotModule)obj).onlyInPvPSetting.getValue();
            if ((Boolean)onlyInPvPValue && !PvpStateTracker.isInCombat()) {
                return false;
            }

            Item item = ((ItemStack)obj2).getItem();
            boolean flag = item instanceof BlockItem;
            if (flag) {
                boolean obj4 = ((BlockItem)item).getBlock() instanceof ShulkerBoxBlock;
                if (obj4) {
                    Object shulkerBoxesValue = ((LockSlotModule)obj).shulkerBoxesSetting.getValue();
                    return (Boolean)shulkerBoxesValue;
                }
            }

            Object maceValue = ((LockSlotModule)obj).maceSetting.getValue();
            if ((Boolean)maceValue) {
                Item mace = Items.MACE;
                if (((ItemStack)obj2).is(mace)) {
                    return true;
                }
            }

            Object swordsValue = ((LockSlotModule)obj).swordsSetting.getValue();
            if (!(Boolean)swordsValue) {
                return false;
            }

            DefaultedRegistry item2 = BuiltInRegistries.ITEM;
            Item item3 = ((ItemStack)obj2).getItem();
            return item2.getKey(item3).getPath().endsWith("_sword");
        } else {
            return false;
        }
    }
}
