package ru.veylance.client.util;
import ru.veylance.client.gui.ArrowsGuiRenderer;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.hud.HudRenderer;
import ru.veylance.client.gui.UiDrawing;
import ru.veylance.client.command.WaypointCommands;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.Locale;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class UiComponent10 {
    public static final UiComponent10 INSTANCE;
    private static final GuiShapeRenderer guiShapeRenderer32;
    private static final double coord384 = 3.0;
    private static final double coord385 = 3.0;
    private static final float ratio1721 = 58.0F;
    private static final float ratio1722 = 54.0F;
    private static final float ratio1723 = 22.0F;
    private static final int count1271 = -674492;
    private static final int count1272 = -7697773;
    private final WorldProjection worldProjection8 = new WorldProjection();
    private final Vector3f vector3f31 = new Vector3f();
    private long stamp504;
    private float ratio1724;
    private float ratio1725;
    private boolean enabled497;
    private WaypointManager.Point point1;

    private UiComponent10() {
    }

    public void render198(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            float f = this.stamp504 == 0L ? 0.016F : Math.min(0.05F, (float)(l - this.stamp504) / 1.0E9F);
            this.stamp504 = l;
            if (minecraft.level != null && minecraft.player != null) {
                WaypointManager.Point obj = WaypointManager.INSTANCE.gps();
                if (obj != null && arrived(minecraft, obj)) {
                    WaypointManager.INSTANCE.clearGps();
                    ClientCommandManager.reply("GPS: ты на месте — " + obj.name() + ".", false);
                    obj = null;
                }

                float obj2 = HudRenderer.scale(graphics.guiWidth(), graphics.guiHeight());
                if (this.worldProjection8.capture(minecraft, graphics.guiWidth(), graphics.guiHeight())) {
                    for (WaypointManager.Point point : (Iterable<WaypointManager.Point>)(Object)(WaypointManager.INSTANCE.dimensionPoints())) {
                        this.render197(graphics, point, obj2, false);
                    }

                    if (obj != null && obj.dim().equals(WaypointManager.currentDimension()) && !check346(obj)) {
                        this.render197(graphics, obj, obj2, true);
                    }
                }

                if (obj != null) {
                    this.point1 = obj;
                }

                this.ratio1725 = approach(this.ratio1725, obj != null ? 1.0F : 0.0F, f, obj != null ? 9.0F : 7.0F);
                if (this.point1 != null && !(this.ratio1725 <= 0.003F)) {
                    this.render196(graphics, minecraft, this.point1, obj2, f, l);
                } else {
                    this.point1 = null;
                    this.enabled497 = false;
                }
            }
        }
    }

    private static boolean check346(WaypointManager.Point point) {
        WaypointManager.Point obj = WaypointManager.INSTANCE.find(point.name());
        return obj != null && obj.x() == point.x() && obj.y() == point.y() && obj.z() == point.z() && obj.dim().equals(point.dim());
    }

    private static boolean arrived(Minecraft mc, WaypointManager.Point point) {
        if (!point.dim().equals(WaypointManager.currentDimension())) {
            return false;
        }

        Vec3 obj = mc.player.position();
        double d = point.centerX() - obj.x;
        double d2 = point.centerZ() - obj.z;
        return d * d + d2 * d2 > 9.0 ? false : !point.hasY() || Math.abs(point.y() - obj.y) <= 3.0;
    }

    private void render197(GuiGraphicsExtractor graphics, WaypointManager.Point point, float f, boolean flag) {
        double obj = point.centerX();
        double d = point.y() + 1.2;
        double d2 = point.centerZ();
        if (this.worldProjection8.project(obj, d, d2, this.vector3f31)) {
            float obj2 = (float)Math.sqrt(this.worldProjection8.distanceSquared(obj, point.y(), d2));
            float f2 = f * Mth.clamp(1.1F - obj2 / 500.0F, 0.72F, 1.0F);
            int i = flag ? 0xFF000000 | ClientChatMessages.primaryRgb() : -674492;
            String str = point.name() + "  " + meters(obj2);
            float f3 = 26.0F + UiDrawing.width(UiDrawing.face16, str, 11.0F) + 9.0F;
            graphics.pose().pushMatrix();
            graphics.pose().translate(this.vector3f31.x, this.vector3f31.y);
            graphics.pose().scale(f2, f2);
            WidgetDrawing.drawPanel(graphics, -f3 / 2.0F, -22.0F, f3, 22.0F, 7.0F);
            UiDrawing.icon(graphics, "pin", -f3 / 2.0F + 8.0F, -17.0F, 12.0F, i);
            UiDrawing.text(graphics, UiDrawing.face16, str, -f3 / 2.0F + 26.0F, -11.0F, 11.0F, -1);
            guiShapeRenderer32.render191(graphics, -0.75F, 1.0F, 1.5F, 7.0F, 0.75F, computeIndex178(i, 170));
            guiShapeRenderer32.dot(graphics, -2.5F, 7.0F, 5.0F, i);
            graphics.pose().popMatrix();
        }
    }

    private void render196(GuiGraphicsExtractor graphics, Minecraft mc, WaypointManager.Point point, float f, float f2, long l) {
        boolean obj = point.dim().equals(WaypointManager.currentDimension());
        Camera camera = mc.gameRenderer.mainCamera();
        Vec3 vec = camera.position();
        double d = point.centerX() - vec.x;
        double d2 = point.centerZ() - vec.z;
        double d3 = Math.sqrt(d * d + d2 * d2);
        if (d3 > 0.001) {
            float obj2 = (float)(Math.atan2(d2, d) - (Math.PI / 2) - Math.toRadians(camera.yRot()));
            if (!this.enabled497) {
                this.ratio1724 = obj2;
                this.enabled497 = true;
            }

            float obj3 = Mth.wrapDegrees((float)Math.toDegrees(obj2 - this.ratio1724));
            this.ratio1724 = this.ratio1724 + (float)Math.toRadians(obj3) * (1.0F - (float)Math.exp(-f2 * 14.0F));
        }

        double y = mc.player.getY();
        int i = (int)Math.round(point.y() - y);
        double d4 = point.hasY() ? Math.sqrt(d3 * d3 + i * i) : d3;
        float f3 = this.ratio1725 * this.ratio1725 * (3.0F - 2.0F * this.ratio1725);
        int i2 = Math.round(255.0F * f3);
        int i3 = obj ? ClientChatMessages.primaryRgb() : 9079443;
        double d5 = l / 1.0E9;
        double d6 = d5 * (d3 < 30.0 ? 1.1 : 0.55);
        float f4 = d3 < 30.0 ? 0.12F * (float)Math.sin(d5 * 6.0) : 0.0F;
        graphics.pose().pushMatrix();
        graphics.pose().translate(graphics.guiWidth() / 2.0F, 22.0F * f + (1.0F - f3) * -14.0F * f);
        graphics.pose().scale(f * (0.6F + 0.4F * f3), f * (0.6F + 0.4F * f3));
        if (obj) {
            ArrowsGuiRenderer.draw(
                graphics, 0.0F, 29.0F, 54.0F * (0.7F + 0.3F * f3), this.ratio1724, i2 << 24 | i3, (float)(d6 - Math.floor(d6)), 0.9F + f4
            );
        } else {
            UiDrawing.render37(graphics, "pin", 0.0F, 29.0F, 18.0F, computeIndex178(-7697773, i2));
        }

        String obj4 = obj ? meters((float)d4) : WaypointCommands.shortDim(point.dim());
        float f5 = UiDrawing.width(UiDrawing.face16, obj4, 12.0F);
        UiDrawing.text(graphics, UiDrawing.face16, obj4, -f5 / 2.0F + 0.6F, 60.8F, 12.0F, computeIndex178(-16777216, Math.round(i2 * 0.45F)));
        UiDrawing.text(graphics, UiDrawing.face16, obj4, -f5 / 2.0F, 60.0F, 12.0F, computeIndex178(-1, i2));
        graphics.pose().popMatrix();
    }

    private static String formatText17(String str, float f) {
        String obj = str;

        while (obj.length() > 1 && UiDrawing.width(UiDrawing.face16, obj + "…", 11.0F) > f) {
            obj = obj.substring(0, obj.length() - 1);
        }

        return obj + "…";
    }

    public static String meters(float f) {
        return f >= 1000.0F ? String.format(Locale.ROOT, "%.1fkm", f / 1000.0F) : Math.round(f) + "m";
    }

    private static float approach(float f, float f2, float f3, float f4) {
        float obj = f + (f2 - f) * (1.0F - (float)Math.exp(-f3 * f4));
        return Math.abs(f2 - obj) < 0.003F ? f2 : obj;
    }

    private static int computeIndex178(int i, int i2) {
        return Mth.clamp(i2, 0, 255) << 24 | i & 16777215;
    }

    static {
        UiComponent10 instance = new UiComponent10();
        INSTANCE = instance;
        GuiShapeRenderer instance2 = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer32 = instance2;
    }
}
