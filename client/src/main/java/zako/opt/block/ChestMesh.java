package zako.opt.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import lombok.Generated;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildBuffers;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.parameters.AlphaCutoffParameter;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.client.model.geom.ModelPart.Visitor;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.data.AtlasIds;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.joml.Vector3f;
import ru.veylance.client.util.RecordSupport;
import zako.opt.mixin.block.ChestRendererInvoker;

public final class ChestMesh {
    private static final Material CUTOUT = new Material(DefaultTerrainRenderPasses.CUTOUT, AlphaCutoffParameter.HALF, false);
    private static volatile ChestMesh.Models models;

    public static boolean bake(BlockEntity blockEntity, Object renderer, ChunkBuildBuffers buffers, LevelSlice level) {
        ChestMesh.Models m = models;
        if (m == null || m.owner != renderer) {
            models = m = new ChestMesh.Models(
                renderer, ChestRenderer.xmasTextures(), layer(ModelLayers.CHEST), layer(ModelLayers.DOUBLE_CHEST_LEFT), layer(ModelLayers.DOUBLE_CHEST_RIGHT)
            );
        }

        BlockState state = blockEntity.getBlockState();
        ChestType chest = state.hasProperty(ChestBlock.TYPE) ? state.getValue(ChestBlock.TYPE) : ChestType.SINGLE;
        TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
        TextureAtlasSprite sprite = atlas.getSprite(Sheets.chooseSprite(ChestRendererInvoker.zakoopt$material(blockEntity, m.xmas), chest).texture());
        if (sprite == atlas.missingSprite()) {
            return false;
        }

        BlockPos pos = blockEntity.getBlockPos();
        int light = LightCoordsUtil.pack(level.getBrightness(LightLayer.BLOCK, pos), level.getBrightness(LightLayer.SKY, pos));
        PoseStack poseStack = new PoseStack();
        poseStack.translate(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
        poseStack.mulPose(ChestRenderer.modelTransformation(state.getValue(ChestBlock.FACING)));
        VertexConsumer out = buffers.get(CUTOUT).asFallbackVertexConsumer(CUTOUT, null);
        Vector3f normal = new Vector3f();
        Vector3f p = new Vector3f();
        (chest == ChestType.LEFT ? m.left : (chest == ChestType.RIGHT ? m.right : m.single))
            .visit(poseStack, makeVisitor2(normal, p, out, sprite, light));
        return true;
    }

    public static void dirty(BlockPos pos) {
        int x = SectionPos.blockToSectionCoord(pos.getX());
        int y = SectionPos.blockToSectionCoord(pos.getY());
        int z = SectionPos.blockToSectionCoord(pos.getZ());
        Minecraft.getInstance().level.setSectionRangeDirty(x, y, z, x, y, z);
    }

    private static ModelPart layer(ModelLayerLocation layer) {
        return Minecraft.getInstance().getEntityModels().bakeLayer(layer);
    }

    @Generated
    private ChestMesh() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static void lmb_bake_0(
        Vector3f normal, Vector3f p, VertexConsumer out, TextureAtlasSprite sprite, int light, Pose pose, String name, int index, Cube cube
    ) {
        for (Polygon polygon : cube.polygons) {
            pose.transformNormal(polygon.normal(), normal);
            float shade = Math.min(normal.x * normal.x * 0.6F + normal.z * normal.z * 0.8F + normal.y * normal.y * (normal.y > 0.0F ? 1.0F : 0.5F), 1.0F);
            int color = ARGB.colorFromFloat(1.0F, shade, shade, shade);

            for (Vertex v : polygon.vertices()) {
                pose.pose().transformPosition(v.worldX(), v.worldY(), v.worldZ(), p);
                out.addVertex(p.x, p.y, p.z)
                    .setColor(color)
                    .setUv(sprite.getU(v.u()), sprite.getV(v.v()))
                    .setLight(light)
                    .setNormal(normal.x, normal.y, normal.z);
            }
        }
    }

    public static Visitor makeVisitor2(Vector3f vector3f, Vector3f vector3f2, VertexConsumer vertexConsumer, TextureAtlasSprite textureAtlasSprite, int i) {
        return new ChestMesh.VisitorHandler(vector3f, vector3f2, vertexConsumer, textureAtlasSprite, i);
    }

    private record Models(Object owner, boolean xmas, ModelPart single, ModelPart left, ModelPart right) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ChestMesh.Models.class, "owner;xmas;single;left;right", "1:owner\n1:xmas\n1:single\n1:left\n1:right");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ChestMesh.Models.class, "owner;xmas;single;left;right", "1:owner\n1:xmas\n1:single\n1:left\n1:right");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, ChestMesh.Models.class, "owner;xmas;single;left;right", "1:owner\n1:xmas\n1:single\n1:left\n1:right");
        }
    }

    public static final class VisitorHandler implements Visitor {
        private final Vector3f capture0;
        private final Vector3f capture1;
        private final VertexConsumer capture2;
        private final TextureAtlasSprite capture3;
        private final int capture4;

        public VisitorHandler(Vector3f vector3f, Vector3f vector3f2, VertexConsumer vertexConsumer, TextureAtlasSprite textureAtlasSprite, int i) {
            this.capture0 = vector3f;
            this.capture1 = vector3f2;
            this.capture2 = vertexConsumer;
            this.capture3 = textureAtlasSprite;
            this.capture4 = i;
        }

        @Override
        public void visit(Pose pose, String str, int i, Cube cube) {
            ChestMesh.lmb_bake_0(this.capture0, this.capture1, this.capture2, this.capture3, this.capture4, pose, str, i, cube);
        }
    }
}
