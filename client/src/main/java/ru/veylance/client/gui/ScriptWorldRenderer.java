package ru.veylance.client.gui;
import ru.veylance.client.util.ClientRenderTypes;

import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Array;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ScriptWorldRenderer {
    private static final Object RENDER_TYPE;
    private static final int[][] BOX_FACE_INDICES;
    private static final int MAX_BOXES = 4096;
    private final float[] positions = new float[294912];
    private final float[] uvs = new float[196608];
    private final int[] colors = new int[98304];
    private int vertexCount;
    private Vec3 cameraPosition = Vec3.ZERO;
    private float partialTick;

    public void begin(LevelRenderContext context) {
        beginImpl(this, context);
    }

    public void end(LevelRenderContext context) {
        endImpl(this, context);
    }

    public void box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int color, boolean outline) {
        boxImpl(this, minX, minY, minZ, maxX, maxY, maxZ, color, outline);
    }

    public void entity(Entity entity, int color, boolean outline) {
        entityImpl(this, entity, color, outline);
    }

    public void line(double startX, double startY, double startZ, double endX, double endY, double endZ, int color) {
        lineImpl(this, startX, startY, startZ, endX, endY, endZ, color);
    }

    public void tracer(Entity entity, int color) {
        tracerImpl(this, entity, color);
    }

    public static Entity entityById(int id) {
        ClientLevel level = Minecraft.getInstance().level;
        Entity entity;
        if (level == null) {
            entity = null;
        } else {
            entity = level.getEntity(id);
        }

        return (Entity)(entity);
        }

    public static void beginImpl(Object instance, Object context) {
        ((ScriptWorldRenderer)instance).vertexCount = 0;
        Vec3 pos = ((LevelRenderContext)context).levelState().cameraRenderState.pos;
        ((ScriptWorldRenderer)instance).cameraPosition = pos;
        float gameTimeDeltaPartialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        ((ScriptWorldRenderer)instance).partialTick = gameTimeDeltaPartialTick;
    }

    public static void boxImpl(Object instance, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int color, boolean outline) {
        Object obj = instance;
        double d = minX;
        double d2 = minY;
        double d3 = minZ;
        double d4 = maxX;
        double d5 = maxY;
        double d6 = maxZ;
        int i = color;
        boolean flag = outline;
        int i2 = ((ScriptWorldRenderer)instance).vertexCount + 24;
        int i3 = Array.getLength(((ScriptWorldRenderer)instance).positions) / 3;
        if (i2 <= i3) {
            float[] obj2 = new float[24];

            for (int i4 = 0; i4 < 8; i4++) {
                int obj3 = i4 * 3;
                int i5 = i4 & 4;
                double d7;
                if (i5 == 0) {
                    d7 = d;
                } else {
                    d7 = d4;
                }

                double x = ((ScriptWorldRenderer)obj).cameraPosition.x;
                float f = (float)(d7 - x);
                obj2[obj3] = f;
                int i6 = i4 * 3 + 1;
                int i7 = i4 & 2;
                double d8;
                if (i7 == 0) {
                    d8 = d2;
                } else {
                    d8 = d5;
                }

                double y = ((ScriptWorldRenderer)obj).cameraPosition.y;
                float f2 = (float)(d8 - y);
                obj2[i6] = f2;
                int i8 = i4 * 3 + 2;
                int i9 = i4 & 1;
                double d9;
                if (i9 == 0) {
                    d9 = d3;
                } else {
                    d9 = d6;
                }

                double z = ((ScriptWorldRenderer)obj).cameraPosition.z;
                float f3 = (float)(d9 - z);
                obj2[i8] = f3;
            }

            float obj4;
            if (flag) {
                obj4 = 2.0F;
            } else {
                obj4 = 0.0F;
            }

            int[][] boxFaceIndices = BOX_FACE_INDICES;
            int length = Array.getLength(boxFaceIndices);

            for (int i10 = 0; i10 < length; i10++) {
                Object obj5 = ((Object[])boxFaceIndices)[i10];

                for (int i11 = 0; i11 < 4; i11++) {
                    int obj6 = ((int[])obj5)[i11];
                    float[] positions = ((ScriptWorldRenderer)obj).positions;
                    int i12 = ((ScriptWorldRenderer)obj).vertexCount * 3;
                    int i13 = obj6 * 3;
                    float f4 = obj2[i13];
                    positions[i12] = f4;
                    float[] positions2 = ((ScriptWorldRenderer)obj).positions;
                    int i14 = ((ScriptWorldRenderer)obj).vertexCount * 3 + 1;
                    int i15 = obj6 * 3 + 1;
                    float f5 = obj2[i15];
                    positions2[i14] = f5;
                    float[] positions3 = ((ScriptWorldRenderer)obj).positions;
                    int i16 = ((ScriptWorldRenderer)obj).vertexCount * 3 + 2;
                    int i17 = obj6 * 3 + 2;
                    float f6 = obj2[i17];
                    positions3[i16] = f6;
                    float[] floats = ((ScriptWorldRenderer)obj).uvs;
                    int i18 = ((ScriptWorldRenderer)obj).vertexCount * 2;
                    byte b;
                    if (i11 != 1 && i11 != 2) {
                        b = 0;
                    } else {
                        b = 1;
                    }

                    float obj7 = b;
                    float f7 = obj4 + obj7;
                    floats[i18] = f7;
                    float[] uvs = ((ScriptWorldRenderer)obj).uvs;
                    i13 = ((ScriptWorldRenderer)obj).vertexCount * 2 + 1;
                    if (i11 >= 2) {
                        f4 = 1.0F;
                    } else {
                        f4 = 0.0F;
                    }

                    uvs[i13] = f4;
                    int[] colors = ((ScriptWorldRenderer)obj).colors;
                    i14 = ((ScriptWorldRenderer)obj).vertexCount;
                    i15 = i14 + 1;
                    ((ScriptWorldRenderer)obj).vertexCount = i15;
                    colors[i14] = i;
                }
            }
        }

    }

    public static void endImpl(Object instance, Object context) {
        if (((ScriptWorldRenderer)instance).vertexCount > 0) {
            SubmitNodeCollector obj = ((LevelRenderContext)context).submitNodeCollector();
            PoseStack poseStack2 = ((LevelRenderContext)context).poseStack();
            Object renderType = RENDER_TYPE;
            float[] positions = ((ScriptWorldRenderer)instance).positions;
            float[] uvs = ((ScriptWorldRenderer)instance).uvs;
            int[] colors = ((ScriptWorldRenderer)instance).colors;
            int vertexCount = ((ScriptWorldRenderer)instance).vertexCount;
            ClientRenderTypes.submitQuads(obj, poseStack2, (RenderType)renderType, positions, uvs, colors, 0, vertexCount);
        }
    }

    public static void entityImpl(Object instance, Object obj, int color, boolean outline) {
        AABB boundingBox = ((Entity)obj).getBoundingBox();
        double xo = ((Entity)obj).xo;
        double x = ((Entity)obj).getX();
        double d = xo - x;
        float partialTick = ((ScriptWorldRenderer)instance).partialTick;
        double d2 = 1.0F - partialTick;
        double d3 = d * d2;
        double yo = ((Entity)obj).yo;
        double y = ((Entity)obj).getY();
        double d4 = yo - y;
        float partialTick2 = ((ScriptWorldRenderer)instance).partialTick;
        double d5 = 1.0F - partialTick2;
        double d6 = d4 * d5;
        double zo = ((Entity)obj).zo;
        double z = ((Entity)obj).getZ();
        double d7 = zo - z;
        float partialTick3 = ((ScriptWorldRenderer)instance).partialTick;
        double d8 = 1.0F - partialTick3;
        double d9 = d7 * d8;
        double d10 = boundingBox.minX + d3;
        double d11 = boundingBox.minY + d6;
        double d12 = boundingBox.minZ + d9;
        double d13 = boundingBox.maxX + d3;
        double d14 = boundingBox.maxY + d6;
        double d15 = boundingBox.maxZ + d9;
        boxImpl(instance, d10, d11, d12, d13, d14, d15, color, outline);
    }

    public static void lineImpl(Object instance, double startX, double startY, double startZ, double endX, double endY, double endZ, int color) {
        Object obj = instance;
        double d = startX;
        double d2 = startY;
        double d3 = startZ;
        double d4 = endX;
        double d5 = endY;
        double d6 = endZ;
        int i = color;
        double d7 = endX - startX;
        double d8 = endX - startX;
        double d9 = d7 * d8;
        double d10 = endY - startY;
        double d11 = endY - startY;
        double d12 = d10 * d11;
        double d13 = d9 + d12;
        double d14 = endZ - startZ;
        double d15 = endZ - startZ;
        double d16 = d14 * d15;
        double d17 = Math.sqrt(d13 + d16) / 0.12;
        double d18 = Math.min(256.0, d17);
        int i2 = (int)Math.max(1.0, d18);

        for (int i3 = 0; i3 < i2; i3++) {
            double obj2 = i3;
            double d19 = i2;
            double d20 = obj2 / d19;
            double d21 = i3 + 1;
            double d22 = i2;
            double d23 = d21 / d22;
            double d24 = (d4 - d) * d20;
            double d25 = d + d24;
            double d26 = (d5 - d2) * d20;
            double d27 = d2 + d26;
            double d28 = (d6 - d3) * d20;
            double d29 = d3 + d28;
            double d30 = (d4 - d) * d23;
            double d31 = d + d30;
            double d32 = (d5 - d2) * d23;
            double d33 = d2 + d32;
            double d34 = (d6 - d3) * d23;
            double d35 = d3 + d34;
            double d36 = Math.min(d25, d31) - 0.012;
            double d37 = Math.min(d27, d33) - 0.012;
            double d38 = Math.min(d29, d35) - 0.012;
            double d39 = Math.max(d25, d31) + 0.012;
            double d40 = Math.max(d27, d33) + 0.012;
            double d41 = Math.max(d29, d35) + 0.012;
            boxImpl(obj, d36, d37, d38, d39, d40, d41, i, true);
        }
    }

    public static void tracerImpl(Object instance, Object obj, int color) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            LocalPlayer player = minecraft.player;
            float partialTick = ((ScriptWorldRenderer)instance).partialTick;
            Vec3 viewVector = player.getViewVector(partialTick);
            Vec3 cameraPosition = ((ScriptWorldRenderer)instance).cameraPosition;
            Vec3 vec = viewVector.scale(0.6);
            Vec3 vec2 = cameraPosition.add(vec);
            AABB boundingBox = ((Entity)obj).getBoundingBox();
            double xo = ((Entity)obj).xo;
            double x = ((Entity)obj).getX();
            double d = xo - x;
            float partialTick2 = ((ScriptWorldRenderer)instance).partialTick;
            double d2 = 1.0F - partialTick2;
            double d3 = d * d2;
            double zo = ((Entity)obj).zo;
            double z = ((Entity)obj).getZ();
            double d4 = zo - z;
            float partialTick3 = ((ScriptWorldRenderer)instance).partialTick;
            double d5 = 1.0F - partialTick3;
            double d6 = d4 * d5;
            double x2 = vec2.x;
            double y = vec2.y;
            double z2 = vec2.z;
            double minX = boundingBox.minX;
            double maxX = boundingBox.maxX;
            double d7 = (minX + maxX) / 2.0 + d3;
            double minY = boundingBox.minY;
            double maxY = boundingBox.maxY;
            double d8 = (minY + maxY) / 2.0;
            double minZ = boundingBox.minZ;
            double maxZ = boundingBox.maxZ;
            double d9 = (minZ + maxZ) / 2.0 + d6;
            lineImpl(instance, x2, y, z2, d7, d8, d9, color);
        }
    }

    static {
        RenderType renderType = ClientRenderTypes.type("block_overlay", true, true);
        RENDER_TYPE = renderType;
        int[][] boxFaceIndices = new int[6][];
        int[] ints = new int[]{0, 1, 3, 2};
        ((Object[])boxFaceIndices)[0] = ints;
        int[] ints2 = new int[]{4, 6, 7, 5};
        ((Object[])boxFaceIndices)[1] = ints2;
        int[] ints3 = new int[]{0, 4, 5, 1};
        ((Object[])boxFaceIndices)[2] = ints3;
        int[] ints4 = new int[]{2, 3, 7, 6};
        ((Object[])boxFaceIndices)[3] = ints4;
        int[] ints5 = new int[]{0, 2, 6, 4};
        ((Object[])boxFaceIndices)[4] = ints5;
        int[] ints6 = new int[]{1, 5, 7, 3};
        ((Object[])boxFaceIndices)[5] = ints6;
        BOX_FACE_INDICES = boxFaceIndices;
    }
}
