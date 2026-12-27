package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.util.BotPlayerClassifier;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;

public final class NameTagsModule extends ClientModule {
    public static final EquipmentSlot[] equipmentSlotArray8;
    private final BooleanSetting booleanSetting28 = new BooleanSetting("items", "Player items", true);
    private final BooleanSetting booleanSetting29 = new BooleanSetting("naked", "Naked", true);
    private final BooleanSetting booleanSetting30 = new BooleanSetting("mobs", "Mobs", false);
    private final BooleanSetting booleanSetting31 = new BooleanSetting("animals", "Animals", false);
    private final BooleanSetting wardenSetting = new BooleanSetting("warden", "Warden", true);
    private final BooleanSetting booleanSetting32 = new BooleanSetting("npc", "NPC", true);
    private final BooleanSetting droppedSetting = new BooleanSetting("dropped", "Dropped items", true);
    private final MultiSelectSetting multiSelectSetting4 = (MultiSelectSetting)this.addSetting(
        new MultiSelectSetting("show", "Show", List.of(this.booleanSetting28, this.booleanSetting29, this.booleanSetting30, this.booleanSetting31, this.wardenSetting, this.booleanSetting32, this.droppedSetting))
    );
    private final SliderSetting sliderSetting51 = this.resolveSliderSetting34("nameX", "Name X");
    private final SliderSetting sliderSetting52 = this.resolveSliderSetting34("nameY", "Name Y");
    private final SliderSetting sliderSetting53 = this.resolveSliderSetting34("armorX", "Armor X");
    private final SliderSetting sliderSetting54 = this.resolveSliderSetting34("armorY", "Armor Y");
    private final SliderSetting sliderSetting55 = this.resolveSliderSetting34("itemsX", "Items X");
    private final SliderSetting sliderSetting56 = this.resolveSliderSetting34("itemsY", "Items Y");
    private NameTagsModule.LayoutPart layoutPart1;
    private float ratio1524;
    private float ratio1525;
    private static final float ratio1526 = 22.0F;
    private final float[] ratioArray128 = new float[NameTagsModule.LayoutPart.values().length];
    private final float[] ratioArray129 = new float[NameTagsModule.LayoutPart.values().length];
    private final float[] ratioArray130 = new float[NameTagsModule.LayoutPart.values().length];
    private final float[] ratioArray131 = new float[NameTagsModule.LayoutPart.values().length];
    private boolean enabled464;

    public NameTagsModule() {
        super("nametags", "NameTags", ModuleCategory.VISUALS, "hud-user", 80.0F, true);

        for (SliderSetting sliderSetting : new SliderSetting[]{this.sliderSetting51, this.sliderSetting52, this.sliderSetting53, this.sliderSetting54, this.sliderSetting55, this.sliderSetting56}) {
            sliderSetting.setVisibility(((BooleanSupplier)(() -> NameTagsModule.readValue1025())));
        }
    }

    private SliderSetting resolveSliderSetting34(String str, String str2) {
        return (SliderSetting)this.addSetting(new SliderSetting(str, str2, -512, 512, 1, 0, "px"));
    }

    private SliderSetting resolveSliderSetting35(NameTagsModule.LayoutPart layoutPart) {
        return switch (layoutPart) {
            case NAME -> this.sliderSetting51;
            case ARMOR -> this.sliderSetting53;
            case ITEMS -> this.sliderSetting55;
        };
    }

    private SliderSetting resolveSliderSetting36(NameTagsModule.LayoutPart layoutPart) {
        return switch (layoutPart) {
            case NAME -> this.sliderSetting52;
            case ARMOR -> this.sliderSetting54;
            case ITEMS -> this.sliderSetting56;
        };
    }

    public float compute227(NameTagsModule.LayoutPart layoutPart) {
        return this.layoutPart1 == layoutPart ? this.ratio1524 : this.resolveSliderSetting35(layoutPart).getValue().intValue();
    }

    public float compute228(NameTagsModule.LayoutPart layoutPart) {
        return this.layoutPart1 == layoutPart ? this.ratio1525 : this.resolveSliderSetting36(layoutPart).getValue().intValue();
    }

    public float compute225(NameTagsModule.LayoutPart layoutPart) {
        this.process309();
        return this.ratioArray128[layoutPart.ordinal()];
    }

    public float compute226(NameTagsModule.LayoutPart layoutPart) {
        this.process309();
        return this.ratioArray129[layoutPart.ordinal()];
    }

    private void process309() {
        if (!this.enabled464) {
            for (NameTagsModule.LayoutPart layoutPart : NameTagsModule.LayoutPart.values()) {
                this.ratioArray128[layoutPart.ordinal()] = this.compute227(layoutPart);
                this.ratioArray129[layoutPart.ordinal()] = this.compute228(layoutPart);
            }

            this.enabled464 = true;
        }
    }

    public void process307(float f) {
        this.process309();
        if (Float.isFinite(f) && !(f <= 0.0F)) {
            float obj = Math.min(1.0F, f);
            double d = Math.exp(-22.0F * obj);

            for (NameTagsModule.LayoutPart layoutPart : NameTagsModule.LayoutPart.values()) {
                int obj2 = layoutPart.ordinal();
                process306(this.ratioArray128, this.ratioArray130, obj2, this.compute227(layoutPart), obj, d);
                process306(this.ratioArray129, this.ratioArray131, obj2, this.compute228(layoutPart), obj, d);
            }
        }
    }

    private static void process306(float[] floats, float[] floats2, int i, float f, float f2, double d) {
        double obj = floats[i] - f;
        double d2 = floats2[i] + 22.0 * obj;
        floats[i] = (float)(f + (obj + d2 * f2) * d);
        floats2[i] = (float)((floats2[i] - 22.0 * d2 * f2) * d);
        if (Math.abs(floats[i] - f) < 1.0E-4F && Math.abs(floats2[i]) < 0.001F) {
            floats[i] = f;
            floats2[i] = 0.0F;
        }
    }

    public void process308(NameTagsModule.LayoutPart layoutPart) {
        this.reset35();
        this.ratio1524 = this.compute225(layoutPart);
        this.ratio1525 = this.compute226(layoutPart);
        this.layoutPart1 = layoutPart;
    }

    public void process310(float f, float f2) {
        if (this.layoutPart1 != null && Float.isFinite(f) && Float.isFinite(f2)) {
            this.ratio1524 = Math.max(-512.0F, Math.min(512.0F, f));
            this.ratio1525 = Math.max(-512.0F, Math.min(512.0F, f2));
        }
    }

    public void reset35() {
        if (this.layoutPart1 != null) {
            NameTagsModule.LayoutPart obj = this.layoutPart1;
            this.layoutPart1 = null;
            this.resolveSliderSetting35(obj).setValue(Math.round(this.ratio1524));
            this.resolveSliderSetting36(obj).setValue(Math.round(this.ratio1525));
        }
    }

    public void reset36(NameTagsModule.LayoutPart layoutPart) {
        if (this.layoutPart1 == layoutPart) {
            this.layoutPart1 = null;
        }

        this.resolveSliderSetting35(layoutPart).setValue(0);
        this.resolveSliderSetting36(layoutPart).setValue(0);
    }

    public MultiSelectSetting resolveMultiSelectSetting7() {
        return this.multiSelectSetting4;
    }

    public BooleanSetting resolveBooleanSetting38() {
        return this.booleanSetting28;
    }

    public BooleanSetting resolveBooleanSetting40() {
        return this.booleanSetting29;
    }

    public BooleanSetting resolveBooleanSetting39() {
        return this.booleanSetting30;
    }

    public BooleanSetting resolveBooleanSetting37() {
        return this.booleanSetting31;
    }

    public BooleanSetting resolveBooleanSetting41() {
        return this.wardenSetting;
    }

    public boolean isValid30() {
        return this.booleanSetting28.getValue();
    }

    public boolean isValid29() {
        return this.droppedSetting.getValue();
    }

    public boolean isValid28(Minecraft mc, LivingEntity living) {
        if (living instanceof net.minecraft.world.entity.player.Player friend && ru.veylance.client.util.FriendsManager.INSTANCE.contains(friend.getGameProfile().name())) return false;
        if (living == null || living == mc.player || !living.isAlive() || living.isRemoved()) {
            return false;
        }

        if (living instanceof Mannequin) {
            return this.booleanSetting32.getValue();
        }

        if (living instanceof Player player2) {
            if (!player2.isSpectator() && mc.getConnection() != null) {
                return BotPlayerClassifier.isBot(mc, player2) ? this.booleanSetting32.getValue() : !check319(player2) || this.booleanSetting29.getValue();
            } else {
                return false;
            }
        } else if (living instanceof Warden) {
            return this.wardenSetting.getValue();
        } else {
            return !(living instanceof Animal) && !(living instanceof WaterAnimal) && !(living instanceof AgeableWaterCreature) && !(living instanceof AmbientCreature)
                ? living instanceof Mob && this.booleanSetting30.getValue()
                : this.booleanSetting31.getValue();
        }
    }

    public static boolean check319(LivingEntity living) {
        for (EquipmentSlot equipmentSlot : equipmentSlotArray8) {
            if (!living.getItemBySlot(equipmentSlot).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private static boolean lmb_new_0() {
        return false;
    }

    public static boolean readValue1025() {
        return lmb_new_0();
    }

    static {
        EquipmentSlot[] obj = new EquipmentSlot[4];
        EquipmentSlot head = EquipmentSlot.HEAD;
        obj[0] = head;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        obj[1] = chest;
        EquipmentSlot legs = EquipmentSlot.LEGS;
        obj[2] = legs;
        EquipmentSlot feet = EquipmentSlot.FEET;
        obj[3] = feet;
        equipmentSlotArray8 = obj;
    }

    public enum LayoutPart {
        NAME,
        ARMOR,
        ITEMS;

        private static NameTagsModule.LayoutPart[] $values() {
            return new NameTagsModule.LayoutPart[]{NAME, ARMOR, ITEMS};
        }
    }

}
