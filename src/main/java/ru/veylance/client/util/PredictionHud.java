package ru.veylance.client.util;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.hud.HudDrawing;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.module.visuals.PredictionModule;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.gui.WidgetDrawing;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import ru.veylance.mixin.GameRendererAccessor;

public final class PredictionHud implements HudElement {
    private static final GuiShapeRenderer shapeRenderer;
    private static final float ratio1684 = 24.0F;
    private static final float ratio1685 = 16.0F;
    private static final float ratio1686 = 5.0F;
    private static final float ratio1687 = 34.0F;
    private static final float ratio1688 = 4.0F;
    private final PredictionModule module;
    private final Matrix4f viewProjection = new Matrix4f();
    private final Vector4f clipScratch = new Vector4f();
    private final Map states = new HashMap();
    private List badges = List.of();
    private long lastFrameNanos;

    public PredictionHud(PredictionModule predictionModule) {
        this.module = predictionModule;
    }

    public List getBadges() {
        return this.badges;
    }

    public void clear() {
        this.badges = List.of();
    }

    public static String flightTime(int ticks) {
        return String.format(Locale.ROOT, "%.1f", ticks / 20.0F).replace('.', ',') + " сек";
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        this.clear();
        long lastFrameNanos = System.nanoTime();
        float f = this.lastFrameNanos == 0L ? 0.016666668F : Math.min(0.1F, (float)(lastFrameNanos - this.lastFrameNanos) / 1.0E9F);
        this.lastFrameNanos = lastFrameNanos;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null
            && minecraft.level != null
            && this.module.isEnabled()
            && minecraft.options.getCameraType().isFirstPerson()
            && !minecraft.gui.hud.isHidden()) {
            GameRenderState obj = minecraft.gameRenderer.gameRenderState();
            CameraRenderState cameraRenderState = obj.levelRenderState.cameraRenderState;
            if (cameraRenderState.initialized) {
                PoseStack poseStack = new PoseStack();
                GameRendererAccessor gameRenderer = (GameRendererAccessor)minecraft.gameRenderer;
                gameRenderer.veylance$bobHurt(cameraRenderState, poseStack);
                if (obj.optionsRenderState.bobView) {
                    gameRenderer.veylance$bobView(cameraRenderState, poseStack);
                }

                this.viewProjection.set(cameraRenderState.projectionMatrix).mul(poseStack.last().pose()).mul(cameraRenderState.viewRotationMatrix);
                float f2 = HudRenderer.scale(graphics.guiWidth(), graphics.guiHeight()) * 1.0F;
                if (!(f2 <= 0.0F)) {
                    float obj2 = graphics.guiWidth() / f2;
                    float f3 = graphics.guiHeight() / f2;

                    for (PredictionHud.State state : (Iterable<PredictionHud.State>)(Object)(this.states.values())) {
                        state.enabled484 = false;
                    }

                    ArrayList obj8 = new ArrayList();

                    for (PredictionModule.FlightView flightView : (Iterable<PredictionModule.FlightView>)(Object)(this.module.resolveList28())) {
                        if (!flightView.preview()
                            && flightView.flight().points().size() >= 2
                            && (flightView.kind() != ProjectilePrediction.Kind.ITEM || flightView.flight().ticks() > 2)) {
                            PredictionHud.State obj3 = (State)(this.states.computeIfAbsent(flightView.id(), ((Function)((_p0) -> PredictionHud.readValue338((Long)_p0)))));
                            obj3.enabled484 = true;
                            Vec3 last = flightView.flight().points().getLast();
                            if (obj3.position15 != null && !(obj3.position15.distanceToSqr(last) > 16.0)) {
                                obj3.position15 = obj3.position15.lerp(last, 1.0 - Math.exp(-f * 14.0F));
                            } else {
                                obj3.position15 = last;
                            }

                            Vec3 obj4 = obj3.position15.subtract(cameraRenderState.pos);
                            this.clipScratch.set((float)obj4.x, (float)obj4.y, (float)obj4.z, 1.0F).mul(this.viewProjection);
                            boolean flag = this.clipScratch.w <= 0.05F;
                            float f4;
                            float f5;
                            if (!flag) {
                                f4 = (this.clipScratch.x / this.clipScratch.w * 0.5F + 0.5F) * obj2;
                                f5 = (0.5F - this.clipScratch.y / this.clipScratch.w * 0.5F) * f3;
                            } else {
                                float obj5 = Math.max(Math.abs(this.clipScratch.w), 0.05F);
                                f4 = (-this.clipScratch.x / obj5 * 0.5F + 0.5F) * obj2;
                                f5 = (0.5F + this.clipScratch.y / obj5 * 0.5F) * f3;
                            }

                            boolean obj11 = flag || f4 < 34.0F || f4 > obj2 - 34.0F || f5 < 58.0F || f5 > f3 - 34.0F;
                            if (obj11 && !this.module.resolveBooleanSetting50().getValue()) {
                                obj3.enabled484 = false;
                            } else {
                                float obj6 = 0.0F;
                                if (obj11) {
                                    float obj7 = obj2 / 2.0F;
                                    float f6 = f3 / 2.0F;
                                    float f7 = f4 - obj7;
                                    float f8 = f5 - f6;
                                    if (flag && Math.abs(f8) < 1.0F && Math.abs(f7) < 1.0F) {
                                        f8 = f3;
                                    }

                                    obj6 = (float)Math.atan2(f8, f7);
                                    float f9 = obj7 - 34.0F - 40.0F;
                                    float f10 = f6 - 34.0F - 24.0F;
                                    float f11 = Math.min(f9 / Math.max(0.001F, Math.abs(f7)), f10 / Math.max(0.001F, Math.abs(f8)));
                                    f4 = obj7 + f7 * f11;
                                    f5 = f6 + f8 * f11 + 12.0F;
                                }

                                int obj12 = flightView.flight().ticks();
                                obj3.ratio1683 = Math.max(obj3.ratio1683, obj12);
                                float f16 = obj3.ratio1683 <= 0.0F ? 0.0F : obj12 / obj3.ratio1683;
                                String str = String.format(Locale.ROOT, "%.1f", obj12 / 20.0F).replace('.', ',') + "с";
                                double d = minecraft.player.position().distanceTo(last);
                                String str2 = Math.round(d) + "м";
                                boolean flag3 = this.module.resolveBooleanSetting57().getValue()
                                    && flightView.kind() == ProjectilePrediction.Kind.PEARL
                                    && flightView.ownerId() != null
                                    && !flightView.ownerName().equals("Unknown")
                                    && !flightView.ownerName().equals("You");
                                boolean flag2 = d <= 4.0 && !"You".equals(flightView.ownerName());
                                float f12 = width(flightView, str, str2, flag3, obj11);
                                obj8.add(new PredictionHud.Placed(flightView, obj3, f4, f5, f12, obj11, obj6, str, str2, flag3, flag2, f16));
                            }
                        }
                    }

                    Vec3 obj9 = minecraft.player.position();
                    obj8.sort(makeComparator(obj9));
                    ArrayList list = new ArrayList();
                    float f13 = shapeRenderer.opacity();
                    graphics.pose().pushMatrix();

                    try {
                        graphics.pose().scale(f2, f2);

                        for (PredictionHud.Placed placed : (Iterable<PredictionHud.Placed>)(Object)(obj8)) {
                            float obj10 = PredictionHud.Placed.readX3(placed) - PredictionHud.Placed.readW(placed) / 2.0F;
                            float f14 = PredictionHud.Placed.readEdge(placed)
                                ? PredictionHud.Placed.readY4(placed) - 12.0F
                                : PredictionHud.Placed.readY4(placed) - 24.0F - 9.0F;
                            PredictionHud.State state2 = PredictionHud.Placed.readState(placed);
                            state2.ratio1679 = HudDrawing.approach(state2.ratio1679, 1.0F, f, 9.0F);
                            state2.ratio1680 = HudDrawing.approach(state2.ratio1680, PredictionHud.Placed.readEdge(placed) ? 1.0F : 0.0F, f, 10.0F);
                            state2.ratio1681 = HudDrawing.approach(state2.ratio1681, PredictionHud.Placed.readDanger(placed) ? 1.0F : 0.0F, f, 10.0F);
                            state2.ratio1682 = PredictionHud.Placed.readAngle(placed);
                            float f15 = Math.min(1.0F, PredictionHud.Placed.readView(placed).opacity()) * smooth(state2.ratio1679);
                            if (!(f15 < 0.02F)) {
                                shapeRenderer.draw41(f13 * f15);
                                this.draw(graphics, minecraft, placed, state2, obj10, f14);
                                shapeRenderer.draw41(f13);
                                list.add(
                                    new PredictionHud.Badge(
                                        PredictionHud.Placed.readView(placed).id(),
                                        flightTime(PredictionHud.Placed.readView(placed).flight().ticks()),
                                        PredictionHud.Placed.readView(placed).ownerName(),
                                        PredictionHud.Placed.readOwner(placed),
                                        (obj10 + PredictionHud.Placed.readW(placed) / 2.0F) * f2,
                                        (f14 + 24.0F) * f2
                                    )
                                );
                            }
                        }
                    } finally {
                        shapeRenderer.draw41(f13);
                        graphics.pose().popMatrix();
                    }

                    this.states.values().removeIf(((Predicate)((_p0) -> PredictionHud.readINSTANCE6((PredictionHud.State)_p0))));
                    this.badges = List.copyOf(list);
                }
            }
        } else {
            this.states.clear();
        }
    }

    private static float width(PredictionModule.FlightView flightView, String str, String str2, boolean flag, boolean flag2) {
        float obj = 27.0F + UiDrawing.width(WidgetDrawing.face24, str, 11.0F) + 6.0F + UiDrawing.width(WidgetDrawing.face23, str2, 9.5F) + 5.0F + 2.0F;
        if (flag) {
            obj += 23.0F + UiDrawing.width(WidgetDrawing.face23, WidgetDrawing.ellipsize(WidgetDrawing.face23, flightView.ownerName(), 9.5F, 80.0F), 9.5F);
        }

        if (flag2) {
            obj += 12.0F;
        }

        return obj;
    }

    private void draw(GuiGraphicsExtractor graphics, Minecraft mc, PredictionHud.Placed placed, PredictionHud.State state, float f, float f2) {
        float obj = 0.85F + 0.15F * smooth(state.ratio1679);
        float f3 = f + PredictionHud.Placed.readW(placed) / 2.0F;
        float f4 = f2 + 12.0F;
        graphics.pose().pushMatrix();

        try {
            graphics.pose().translate(f3, f4);
            graphics.pose().scale(obj, obj);
            graphics.pose().translate(-f3, -f4);
            int i = UiDrawing.mix(WidgetDrawing.accent(), UiDrawing.computeIndex25(), state.ratio1681);
            if (state.ratio1681 > 0.01F) {
                shapeRenderer.render186(
                    graphics,
                    f - 6.0F,
                    f2 - 6.0F,
                    PredictionHud.Placed.readW(placed) + 12.0F,
                    36.0F,
                    18.0F,
                    PredictionHud.MenuAlpha.of(UiDrawing.computeIndex25(), 0.35F * state.ratio1681),
                    3
                );
            }

            WidgetDrawing.drawPanel(graphics, f, f2, PredictionHud.Placed.readW(placed), 24.0F, 12.0F);
            if (state.ratio1681 > 0.01F) {
                shapeRenderer.outline(
                    graphics,
                    f,
                    f2,
                    PredictionHud.Placed.readW(placed),
                    24.0F,
                    12.0F,
                    PredictionHud.MenuAlpha.of(UiDrawing.computeIndex25(), 0.55F * state.ratio1681),
                    1.25F
                );
            }

            float obj2 = f + 5.0F;
            shapeRenderer.render191(graphics, obj2 - 2.0F, f4 - 10.0F, 20.0F, 20.0F, 10.0F, UiDrawing.white(0.06F));
            WidgetDrawing.spinner(graphics, obj2 - 2.0F, f4 - 10.0F, 20.0F, PredictionHud.Placed.readProgress(placed));
            HudDrawing.item(graphics, PredictionHud.Placed.readView(placed).icon(), obj2 + 2.0F, f4 - 6.0F, 12.0F);
            float f5 = obj2 + 16.0F + 6.0F;
            f5 += WidgetDrawing.value(
                    graphics,
                    "prediction.time." + PredictionHud.Placed.readView(placed).id(),
                    PredictionHud.Placed.readTime3(placed),
                    f5,
                    f4,
                    11.0F,
                    state.ratio1681 > 0.5F ? UiDrawing.computeIndex25() : WidgetDrawing.white(0.95F),
                    WidgetDrawing.face24,
                    false
                )
                + 6.0F;
            float f7 = f5
                + WidgetDrawing.text(graphics, WidgetDrawing.face23, PredictionHud.Placed.readDistance(placed), f5, f4, 9.5F, WidgetDrawing.white(0.45F));
            if (PredictionHud.Placed.readOwner(placed)) {
                f5 = f7 + 4.0F;
                shapeRenderer.render191(graphics, f5, f4 - 5.0F, 1.25F, 10.0F, 0.6F, UiDrawing.white(0.12F));
                f5 += 5.0F;
                head(graphics, mc, PredictionHud.Placed.readView(placed), f5, f4 - 6.0F, 12.0F);
                f5 += 16.0F;
                WidgetDrawing.text(
                    graphics,
                    WidgetDrawing.face23,
                    WidgetDrawing.ellipsize(WidgetDrawing.face23, PredictionHud.Placed.readView(placed).ownerName(), 9.5F, 80.0F),
                    f5,
                    f4,
                    9.5F,
                    WidgetDrawing.white(0.8F)
                );
            }

            if (state.ratio1680 > 0.01F) {
                float obj3 = shapeRenderer.opacity();
                shapeRenderer.draw41(obj3 * state.ratio1680);
                float f6 = f + PredictionHud.Placed.readW(placed) - 5.0F - 9.0F;
                graphics.pose().pushMatrix();
                graphics.pose().translate(f6 + 4.5F, f4);
                graphics.pose().rotate(state.ratio1682);
                UiDrawing.icon(graphics, "arrow", -4.5F, -4.5F, 9.0F, i);
                graphics.pose().popMatrix();
                shapeRenderer.draw41(obj3);
            } else {
                float obj4 = shapeRenderer.opacity();
                shapeRenderer.draw41(obj4 * (1.0F - state.ratio1680));
                shapeRenderer.render191(graphics, f3 - 0.75F, f2 + 24.0F, 1.5F, 5.0F, 0.75F, PredictionHud.MenuAlpha.of(i, 0.5F));
                shapeRenderer.render186(graphics, f3 - 6.0F, f2 + 24.0F + 3.0F, 12.0F, 12.0F, 6.0F, PredictionHud.MenuAlpha.of(i, 0.6F), 3);
                shapeRenderer.render191(graphics, f3 - 2.5F, f2 + 24.0F + 6.5F, 5.0F, 5.0F, 2.5F, i);
                shapeRenderer.draw41(obj4);
            }
        } finally {
            graphics.pose().popMatrix();
        }
    }

    private static void head(GuiGraphicsExtractor graphics, Minecraft mc, PredictionModule.FlightView flightView, float f, float f2, float f3) {
        PlayerInfo obj = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(flightView.ownerId());
        if (obj == null) {
            UiDrawing.icon(graphics, "user", f, f2, f3, WidgetDrawing.white(0.8F));
        } else {
            graphics.pose().pushMatrix();

            try {
                graphics.pose().translate(f, f2);
                graphics.pose().scale(f3 / 8.0F, f3 / 8.0F);
                int i = Math.round(shapeRenderer.opacity() * 255.0F) << 24 | 16777215;
                PlayerFaceExtractor.extractRenderState(graphics, obj.getSkin(), 0, 0, 8, i);
            } finally {
                graphics.pose().popMatrix();
            }
        }
    }

    private static float smooth(float f) {
        float obj = Math.max(0.0F, Math.min(1.0F, f));
        return obj * obj * (3.0F - 2.0F * obj);
    }

    private static boolean lmb_extractRenderState_2(PredictionHud.State state) {
        return !state.enabled484;
    }

    private static int lmb_extractRenderState_1(Vec3 vec, PredictionHud.Placed placed, PredictionHud.Placed placed2) {
        return Double.compare(
            vec.distanceToSqr(PredictionHud.Placed.readView(placed2).flight().points().getLast()),
            vec.distanceToSqr(PredictionHud.Placed.readView(placed).flight().points().getLast())
        );
    }

    private static PredictionHud.State lmb_extractRenderState_0(Long l) {
        return new PredictionHud.State();
    }

    public static Comparator<PredictionHud.Placed> makeComparator(Vec3 vec) {
        return (_p0, _p1) -> PredictionHud.readValue339(vec, (PredictionHud.Placed)_p0, (PredictionHud.Placed)_p1);
    }

    public static PredictionHud.State readValue338(Long l) {
        return lmb_extractRenderState_0(l);
    }

    public static int readValue339(Vec3 vec, PredictionHud.Placed placed, PredictionHud.Placed placed2) {
        return lmb_extractRenderState_1(vec, placed, placed2);
    }

    public static boolean readINSTANCE6(PredictionHud.State state) {
        return lmb_extractRenderState_2(state);
    }

    static {
        GuiShapeRenderer shapeRenderer2 = GuiShapeRenderer.INSTANCE;
        shapeRenderer = shapeRenderer2;
    }

    public record Badge(long flightId, String time, String ownerName, boolean ownerVisible, float x, float y) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, PredictionHud.Badge.class, "flightId;time;ownerName;ownerVisible;x;y", "1:flightId\n1:time\n1:ownerName\n1:ownerVisible\n1:x\n1:y"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, PredictionHud.Badge.class, "flightId;time;ownerName;ownerVisible;x;y", "1:flightId\n1:time\n1:ownerName\n1:ownerVisible\n1:x\n1:y"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, PredictionHud.Badge.class, "flightId;time;ownerName;ownerVisible;x;y", "1:flightId\n1:time\n1:ownerName\n1:ownerVisible\n1:x\n1:y"
            );
        }
    }

    public static final class MenuAlpha {
        private MenuAlpha() {
        }

        public static int of(int i, float f) {
            return Math.round(Math.max(0.0F, Math.min(1.0F, f)) * 255.0F) << 24 | i & 16777215;
        }
    }

    public record Placed(
        PredictionModule.FlightView view,
        PredictionHud.State state,
        float x,
        float y,
        float w,
        boolean edge,
        float angle,
        String time,
        String distance,
        boolean owner,
        boolean danger,
        float progress
    ) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                PredictionHud.Placed.class,
                "view;state;x;y;w;edge;angle;time;distance;owner;danger;progress",
                "1:view\n1:state\n1:x\n1:y\n1:w\n1:edge\n1:angle\n1:time\n1:distance\n1:owner\n1:danger\n1:progress"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                PredictionHud.Placed.class,
                "view;state;x;y;w;edge;angle;time;distance;owner;danger;progress",
                "1:view\n1:state\n1:x\n1:y\n1:w\n1:edge\n1:angle\n1:time\n1:distance\n1:owner\n1:danger\n1:progress"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                PredictionHud.Placed.class,
                "view;state;x;y;w;edge;angle;time;distance;owner;danger;progress",
                "1:view\n1:state\n1:x\n1:y\n1:w\n1:edge\n1:angle\n1:time\n1:distance\n1:owner\n1:danger\n1:progress"
            );
        }

        public static float readX3(PredictionHud.Placed placed) {
            return placed.x;
        }

        public static float readW(PredictionHud.Placed placed) {
            return placed.w;
        }

        public static boolean readEdge(PredictionHud.Placed placed) {
            return placed.edge;
        }

        public static float readY4(PredictionHud.Placed placed) {
            return placed.y;
        }

        public static PredictionHud.State readState(PredictionHud.Placed placed) {
            return placed.state;
        }

        public static boolean readDanger(PredictionHud.Placed placed) {
            return placed.danger;
        }

        public static float readAngle(PredictionHud.Placed placed) {
            return placed.angle;
        }

        public static PredictionModule.FlightView readView(PredictionHud.Placed placed) {
            return placed.view;
        }

        public static boolean readOwner(PredictionHud.Placed placed) {
            return placed.owner;
        }

        public static float readProgress(PredictionHud.Placed placed) {
            return placed.progress;
        }

        public static String readTime3(PredictionHud.Placed placed) {
            return placed.time;
        }

        public static String readDistance(PredictionHud.Placed placed) {
            return placed.distance;
        }
    }

    public static final class State {
        public float ratio1679;
        public float ratio1680;
        public float ratio1681;
        public float ratio1682;
        public float ratio1683;
        public Vec3 position15;
        public boolean enabled484;
    }
}
