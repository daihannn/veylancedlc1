package ru.veylance.client.module.visuals;
import ru.veylance.client.gui.TexturedArrowsGuiRenderer;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class ArrowsModule extends ClientModule {
    private static final float ratio1349 = 10.0F;
    private static final double coord253 = 20.0;
    private static final double coord254 = 2.0;
    private static final Comparator comparator7;
    private final BooleanSetting booleanSetting18 = new BooleanSetting("players", "Players", true);
    private final BooleanSetting nakedSetting = new BooleanSetting("naked", "Naked", true);
    private final BooleanSetting booleanSetting19 = new BooleanSetting("mobs", "Mobs", false);
    private final BooleanSetting booleanSetting20 = new BooleanSetting("animals", "Animals", false);
    private final BooleanSetting booleanSetting21 = new BooleanSetting("items", "Items", false);
    private final MultiSelectSetting multiSelectSetting1 = (MultiSelectSetting)this.addSetting(
        new MultiSelectSetting("targets", "Targets", List.of(this.booleanSetting18, this.nakedSetting, this.booleanSetting19, this.booleanSetting20, this.booleanSetting21))
    );
    private final ChoiceSetting designSetting = (ChoiceSetting)this.addSetting(
        new ChoiceSetting("design", "Тип", List.of("1", "2", "3"), "1")
    );
    private final SliderSetting sliderSetting11 = (SliderSetting)this.addSetting(new SliderSetting("distance", "Distance", 30, 250, 1, 78, "px"));
    private final SliderSetting sliderSetting12 = (SliderSetting)this.addSetting(new SliderSetting("size", "Size", 24, 160, 1, 88, "px"));
    private final Map table92 = new HashMap();
    private final List entries115 = new ArrayList();
    private final List entries116 = new ArrayList();
    private final double[] coordArray9 = new double[18];
    private Object state536;
    private long stamp405;
    private float ratio1350;
    private static final int count1081 = 7268264;

    public ArrowsModule() {
        super("arrows", "Arrows", ModuleCategory.VISUALS, "hud-arrow-up", 200.0F, false);
        this.addColorSettings(210, 260);
    }

    public MultiSelectSetting resolveMultiSelectSetting6() {
        return this.multiSelectSetting1;
    }

    public SliderSetting resolveSliderSetting25() {
        return this.sliderSetting11;
    }

    public SliderSetting resolveSliderSetting26() {
        return this.sliderSetting12;
    }

    public boolean isValid23(Minecraft mc, Entity entity) {
        if (entity instanceof net.minecraft.world.entity.player.Player friend && ru.veylance.client.util.FriendsManager.INSTANCE.contains(friend.getGameProfile().name())) return false;
        if (entity == mc.player || entity == mc.getCameraEntity() || !entity.isAlive()) {
            return false;
        } else if (entity instanceof ItemEntity) {
            return this.booleanSetting21.getValue();
        } else if (entity instanceof Player player2) {
            return !player2.isSpectator() && player2.getArmorValue() == 0 ? this.nakedSetting.getValue() : this.booleanSetting18.getValue();
        } else {
            return !(entity instanceof Animal) && !(entity instanceof WaterAnimal) && !(entity instanceof AgeableWaterCreature) && !(entity instanceof AmbientCreature)
                ? entity instanceof Mob && this.booleanSetting19.getValue()
                : this.booleanSetting20.getValue();
        }
    }

    public void render171(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            float f = this.stamp405 == 0L ? 0.016F : Math.min(0.05F, (float)(l - this.stamp405) / 1.0E9F);
            this.stamp405 = l;
            if (this.state536 != minecraft.level) {
                this.state536 = minecraft.level;
                this.table92.clear();
            }

            if (minecraft.level != null && minecraft.player != null && (this.isEnabled() || !this.table92.isEmpty())) {
                Camera obj = minecraft.gameRenderer.mainCamera();
                Vec3 vec = obj.position();
                Iterator it = this.table92.values().iterator();

                while (it.hasNext()) {
                    ArrowsModule.Pointer.writeValue593((ArrowsModule.Pointer)it.next(), false);
                }

                if (this.isEnabled()) {
                    this.track(minecraft, vec, deltaTracker.getGameTimeDeltaPartialTick(true));
                }

                double obj5 = Math.hypot(minecraft.player.getX() - minecraft.player.xo, minecraft.player.getZ() - minecraft.player.zo);
                this.ratio1350 = HudDrawing.approach(this.ratio1350, (float)Math.min(1.0, obj5 / 0.28) * 10.0F, f, 6.0F);
                this.entries116.clear();
                Iterator it2 = this.table92.values().iterator();

                while (it2.hasNext()) {
                    ArrowsModule.Pointer obj2 = (ArrowsModule.Pointer)it2.next();
                    ArrowsModule.Pointer.writeValue594(
                        obj2,
                        HudDrawing.approach(
                            ArrowsModule.Pointer.readValue965(obj2),
                            ArrowsModule.Pointer.readValue966(obj2) ? 1.0F : 0.0F,
                            f,
                            ArrowsModule.Pointer.readValue966(obj2) ? 9.0F : 7.0F
                        )
                    );
                    ArrowsModule.Pointer.writeValue595(
                        obj2,
                        HudDrawing.approach(ArrowsModule.Pointer.readValue967(obj2), ArrowsModule.Pointer.readValue968(obj2) ? 1.0F : 0.0F, f, 8.0F)
                    );
                    if (!ArrowsModule.Pointer.readValue966(obj2) && ArrowsModule.Pointer.readValue965(obj2) < 0.01F) {
                        it2.remove();
                    } else {
                        this.entries116.add(obj2);
                    }
                }

                this.entries116.sort(comparator7);
                int[] colors = this.getColors();
                int i2 = colors[0];
                double d4 = Math.toRadians(obj.yRot());
                double d = l / 1.0E9;
                float f2 = HudRenderer.scale(graphics.guiWidth(), graphics.guiHeight());
                graphics.pose().pushMatrix();
                graphics.pose().translate(graphics.guiWidth() / 2.0F, graphics.guiHeight() / 2.0F);
                graphics.pose().scale(f2, f2);

                for (ArrowsModule.Pointer pointer : (Iterable<ArrowsModule.Pointer>)(Object)(this.entries116)) {
                    double obj3 = ArrowsModule.Pointer.readValue969(pointer) - vec.x;
                    double d2 = ArrowsModule.Pointer.readValue970(pointer) - vec.z;
                    if (!(obj3 * obj3 + d2 * d2 < 1.0E-4)) {
                        double obj4 = Math.atan2(d2, obj3) - (Math.PI / 2) - d4;
                        float f3 = 1.0F - Mth.clamp((ArrowsModule.Pointer.readValue971(pointer) - 6.0F) / 58.0F, 0.0F, 1.0F);
                        float f4 = ArrowsModule.Pointer.readValue965(pointer)
                            * ArrowsModule.Pointer.readValue965(pointer)
                            * (3.0F - 2.0F * ArrowsModule.Pointer.readValue965(pointer));
                        float f5 = this.sliderSetting11.getValue().intValue() + this.ratio1350 + (1.0F - f4) * 16.0F;
                        int i = Math.round(255.0F * ArrowsModule.Pointer.readValue965(pointer) * (0.5F + 0.5F * f3));
                        double d3 = d / 2.0 - obj4 / (Math.PI * 2);
                        TexturedArrowsGuiRenderer.draw(
                            graphics,
                            (float)Math.sin(obj4) * f5,
                            (float)(-Math.cos(obj4)) * f5,
                            this.sliderSetting12.getValue().intValue() * (0.84F + 0.16F * f3) * (0.55F + 0.45F * f4),
                            (float)obj4,
                            i << 24
                                | (
                                    ArrowsModule.Pointer.readValue967(pointer) > 0.001F
                                        ? RenderColors.mix(i2, 7268264, ArrowsModule.Pointer.readValue967(pointer)) & 16777215
                                        : i2
                                ),
                            i << 24 | (ArrowsModule.Pointer.readValue967(pointer) > 0.001F
                                ? RenderColors.mix(colors[1], 7268264, ArrowsModule.Pointer.readValue967(pointer)) & 16777215
                                : colors[1]),
                            (float)(d3 - Math.floor(d3)),
                            this.designSetting.getSelectedIndex()
                        );
                    }
                }

                graphics.pose().popMatrix();
            }
        }
    }

    private void track(Minecraft mc, Vec3 vec, float f) {
        this.entries115.clear();

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (this.isValid23(mc, entity)) {
                this.entries115.add(entity);
            }
        }

        this.entries115.sort(Comparator.comparingDouble(makeToDoubleFunction(vec)));
        int i = 0;

        for (Entity entity2 : (Iterable<Entity>)(Object)(this.entries115)) {
            Vec3 position = entity2.getPosition(f);
            double d = Math.toDegrees(Math.atan2(position.z - vec.z, position.x - vec.x));
            if (!this.check294(d, i)) {
                this.coordArray9[i++] = d;
                ArrowsModule.Pointer pointer = (Pointer)(this.table92.computeIfAbsent(entity2.getId(), ((Function)((_p0) -> ArrowsModule.readValue373((Integer)_p0)))));
                ArrowsModule.Pointer.writeValue596(pointer, position.x);
                ArrowsModule.Pointer.writeValue597(pointer, position.z);
                ArrowsModule.Pointer.writeValue598(pointer, (float)position.distanceTo(vec));
                ArrowsModule.Pointer.writeValue593(pointer, true);
                boolean flag;
                if (entity2 instanceof Player player && FriendsManager.INSTANCE.contains(player.getGameProfile().name())) {
                    flag = true;
                } else {
                    flag = false;
                }

                ArrowsModule.Pointer.writeValue599(pointer, flag);
                if (i == this.coordArray9.length) {
                    return;
                }
            }
        }
    }

    private boolean check294(double d, int i) {
        for (int i2 = 0; i2 < i; i2++) {
            if (Math.abs(Mth.wrapDegrees(d - this.coordArray9[i2])) < 20.0) {
                return true;
            }
        }

        return false;
    }

    private static ArrowsModule.Pointer lmb_track_1(Integer i) {
        return new ArrowsModule.Pointer();
    }

    private static double lmb_track_0(Vec3 vec, Entity entity) {
        return entity.position().distanceToSqr(vec);
    }

    private static double lmb_static_0(ArrowsModule.Pointer pointer) {
        return ArrowsModule.Pointer.readValue971(pointer);
    }

    private static ToDoubleFunction resolveToDoubleFunction30() {
        return ((ToDoubleFunction)((_p0) -> ArrowsModule.readValue374((ArrowsModule.Pointer)_p0)));
    }

    public static ToDoubleFunction makeToDoubleFunction(Vec3 vec) {
        return (_p0) -> ArrowsModule.readValue372(vec, (Entity)_p0);
    }

    public static double readValue372(Vec3 vec, Entity entity) {
        return lmb_track_0(vec, entity);
    }

    public static ArrowsModule.Pointer readValue373(Integer i) {
        return lmb_track_1(i);
    }

    public static double readValue374(ArrowsModule.Pointer pointer) {
        return lmb_static_0(pointer);
    }

    static {
        Comparator obj = Comparator.comparingDouble(resolveToDoubleFunction30());
        Comparator comparator = obj.reversed();
        comparator7 = comparator;
    }

    public static final class Pointer {
        private double coord251;
        private double coord252;
        private float ratio1346;
        private float ratio1347;
        private float ratio1348;
        private boolean enabled436;
        private boolean enabled437;

        public static void writeValue593(ArrowsModule.Pointer pointer, boolean flag) {
            pointer.enabled436 = flag;
        }

        public static float readValue965(ArrowsModule.Pointer pointer) {
            return pointer.ratio1347;
        }

        public static boolean readValue966(ArrowsModule.Pointer pointer) {
            return pointer.enabled436;
        }

        public static void writeValue594(ArrowsModule.Pointer pointer, float f) {
            pointer.ratio1347 = f;
        }

        public static float readValue967(ArrowsModule.Pointer pointer) {
            return pointer.ratio1348;
        }

        public static boolean readValue968(ArrowsModule.Pointer pointer) {
            return pointer.enabled437;
        }

        public static void writeValue595(ArrowsModule.Pointer pointer, float f) {
            pointer.ratio1348 = f;
        }

        public static double readValue969(ArrowsModule.Pointer pointer) {
            return pointer.coord251;
        }

        public static double readValue970(ArrowsModule.Pointer pointer) {
            return pointer.coord252;
        }

        public static float readValue971(ArrowsModule.Pointer pointer) {
            return pointer.ratio1346;
        }

        public static void writeValue596(ArrowsModule.Pointer pointer, double d) {
            pointer.coord251 = d;
        }

        public static void writeValue597(ArrowsModule.Pointer pointer, double d) {
            pointer.coord252 = d;
        }

        public static void writeValue598(ArrowsModule.Pointer pointer, float f) {
            pointer.ratio1346 = f;
        }

        public static void writeValue599(ArrowsModule.Pointer pointer, boolean flag) {
            pointer.enabled437 = flag;
        }
    }

}
