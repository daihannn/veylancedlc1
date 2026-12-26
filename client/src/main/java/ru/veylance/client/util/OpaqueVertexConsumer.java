package ru.veylance.client.util;

import com.mojang.blaze3d.vertex.VertexConsumer;

public final class OpaqueVertexConsumer implements VertexConsumer {
    private final VertexConsumer vertexConsumer1;
    private final int count328;

    public OpaqueVertexConsumer(VertexConsumer vertexConsumer, int i) {
        this.vertexConsumer1 = vertexConsumer;
        this.count328 = i | 0xFF000000;
    }

    @Override
    public VertexConsumer addVertex(float f, float f2, float f3) {
        this.vertexConsumer1.addVertex(f, f2, f3);
        return this;
    }

    @Override
    public VertexConsumer setColor(int i, int i2, int i3, int i4) {
        this.vertexConsumer1.setColor(this.count328);
        return this;
    }

    @Override
    public VertexConsumer setColor(int i) {
        this.vertexConsumer1.setColor(this.count328);
        return this;
    }

    @Override
    public VertexConsumer setUv(float f, float f2) {
        this.vertexConsumer1.setUv(f, f2);
        return this;
    }

    @Override
    public VertexConsumer setUv1(int i, int i2) {
        this.vertexConsumer1.setUv1(i, i2);
        return this;
    }

    @Override
    public VertexConsumer setUv2(int i, int i2) {
        this.vertexConsumer1.setUv2(i, i2);
        return this;
    }

    @Override
    public VertexConsumer setUv3(float f, float f2) {
        this.vertexConsumer1.setUv3(f, f2);
        return this;
    }

    @Override
    public VertexConsumer setNormal(float f, float f2, float f3) {
        this.vertexConsumer1.setNormal(f, f2, f3);
        return this;
    }

    @Override
    public VertexConsumer setLineWidth(float f) {
        this.vertexConsumer1.setLineWidth(f);
        return this;
    }
}
