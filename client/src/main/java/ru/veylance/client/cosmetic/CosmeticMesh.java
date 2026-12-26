package ru.veylance.client.cosmetic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class CosmeticMesh {
    private final List batches = new ArrayList();
    private CosmeticMesh.Batch currentBatch;
    private CosmeticMesh.Layer currentLayer = CosmeticMesh.Layer.SOLID;
    private CosmeticMesh.Tex currentTexture;
    private Matrix4f transform = new Matrix4f();
    private final Matrix3f normalTransform = new Matrix3f();
    private final Deque transformStack = new ArrayDeque();
    private final Vector3f transformedPosition = new Vector3f();
    private final Vector3f transformedNormal = new Vector3f();
    private final Vector3f surfaceTangentU = new Vector3f();
    private final Vector3f surfaceTangentV = new Vector3f();
    private final Vector3f surfaceLowerSample = new Vector3f();
    private final Vector3f sampledNormal = new Vector3f();

    public List batches() {
        return this.batches;
    }

    public boolean isEmpty() {
        Iterator obj = this.batches.iterator();

        while (obj.hasNext()) {
            if (((CosmeticMesh.Batch)obj.next()).vertexCount > 0) {
                return false;
            }
        }

        return true;
    }

    public CosmeticMesh layer(CosmeticMesh.Layer layer) {
        this.currentLayer = layer;
        this.currentBatch = null;
        return this;
    }

    public CosmeticMesh.Layer currentLayer() {
        return this.currentLayer;
    }

    public CosmeticMesh solid() {
        return this.layer(CosmeticMesh.Layer.SOLID);
    }

    public CosmeticMesh glow() {
        return this.layer(CosmeticMesh.Layer.GLOW);
    }

    public CosmeticMesh translucent() {
        return this.layer(CosmeticMesh.Layer.TRANSLUCENT);
    }

    public CosmeticMesh texture(CosmeticMesh.Tex texture) {
        this.currentTexture = texture;
        this.currentBatch = null;
        return this;
    }

    private CosmeticMesh.Batch getOrCreateBatch() {
        if (this.currentBatch == null) {
            for (CosmeticMesh.Batch currentBatch : (Iterable<CosmeticMesh.Batch>)(Object)(this.batches)) {
                if (currentBatch.layer == this.currentLayer && currentBatch.texture == this.currentTexture) {
                    this.currentBatch = currentBatch;
                    break;
                }
            }

            if (this.currentBatch == null) {
                this.currentBatch = new CosmeticMesh.Batch(this.currentLayer, this.currentTexture);
                this.batches.add(this.currentBatch);
            }
        }

        return this.currentBatch;
    }

    public CosmeticMesh push() {
        this.transformStack.push(new Matrix4f(this.transform));
        return this;
    }

    public CosmeticMesh pop() {
        this.transform = (Matrix4f)this.transformStack.pop();
        this.updateNormalTransform();
        return this;
    }

    public CosmeticMesh translate(float x, float y, float z) {
        this.transform.translate(x, y, z);
        return this;
    }

    public CosmeticMesh rotateXDegrees(float degrees) {
        this.transform.rotateX((float)Math.toRadians(degrees));
        this.updateNormalTransform();
        return this;
    }

    public CosmeticMesh rotateYDegrees(float degrees) {
        this.transform.rotateY((float)Math.toRadians(degrees));
        this.updateNormalTransform();
        return this;
    }

    public CosmeticMesh rotateZDegrees(float degrees) {
        this.transform.rotateZ((float)Math.toRadians(degrees));
        this.updateNormalTransform();
        return this;
    }

    public CosmeticMesh transform(Matrix4f matrix) {
        this.transform.mul(matrix);
        this.updateNormalTransform();
        return this;
    }

    public CosmeticMesh scale(float x, float y, float z) {
        this.transform.scale(x, y, z);
        this.updateNormalTransform();
        return this;
    }

    private void updateNormalTransform() {
        this.transform.normal(this.normalTransform);
    }

    public CosmeticMesh add(CosmeticMesh mesh) {
        for (CosmeticMesh.Batch batch : (Iterable<CosmeticMesh.Batch>)(Object)(mesh.batches)) {
            CosmeticMesh.Layer currentLayer = this.currentLayer;
            CosmeticMesh.Tex currentTexture = this.currentTexture;
            this.layer(batch.layer).texture(batch.texture);
            CosmeticMesh.Batch orCreateBatch = this.getOrCreateBatch();

            for (int i = 0; i < batch.vertexCount; i++) {
                orCreateBatch.add(
                    batch.x(i),
                    batch.y(i),
                    batch.z(i),
                    batch.normalX(i),
                    batch.normalY(i),
                    batch.normalZ(i),
                    batch.u(i),
                    batch.v(i),
                    batch.vertexColors[i]
                );
            }

            this.layer(currentLayer).texture(currentTexture);
        }

        return this;
    }

    public void vertex(float x, float y, float z, float normalX, float normalY, float normalZ, float u, float v, int color) {
        this.transform.transformPosition(x, y, z, this.transformedPosition);
        this.normalTransform.transform(normalX, normalY, normalZ, this.transformedNormal);
        float f = this.transformedNormal.length();
        if (f > 1.0E-6F) {
            this.transformedNormal.div(f);
        }

        this.getOrCreateBatch()
            .add(
                this.transformedPosition.x,
                this.transformedPosition.y,
                this.transformedPosition.z,
                this.transformedNormal.x,
                this.transformedNormal.y,
                this.transformedNormal.z,
                u,
                v,
                color
            );
    }

    public static CosmeticMesh.Paint flatPaint(int argb) {
        return makeReturn470(argb);
    }

    public CosmeticMesh surface(int uSegments, int vSegments, CosmeticMesh.Surface surface, CosmeticMesh.Paint paint) {
        return this.orientedSurface(uSegments, vSegments, surface, paint, 0.0F, 0.0F, 0.0F);
    }

    public CosmeticMesh orientedSurface(
        int uSegments, int vSegments, CosmeticMesh.Surface surface, CosmeticMesh.Paint paint, float normalHintX, float normalHintY, float normalHintZ
    ) {
        int obj = uSegments + 1;
        int i = vSegments + 1;
        float[] floats = new float[obj * i * 3];
        float[] floats2 = new float[obj * i * 3];
        int[] ints = new int[obj * i];
        Vector3f vector3f = new Vector3f();

        for (int i2 = 0; i2 < i; i2++) {
            for (int i3 = 0; i3 < obj; i3++) {
                float obj2 = (float)i3 / uSegments;
                float f = (float)i2 / vSegments;
                surface.at(obj2, f, vector3f);
                int i4 = (i2 * obj + i3) * 3;
                floats[i4] = vector3f.x;
                floats[i4 + 1] = vector3f.y;
                floats[i4 + 2] = vector3f.z;
                this.normal(surface, obj2, f, uSegments, vSegments, this.sampledNormal);
                floats2[i4] = this.sampledNormal.x;
                floats2[i4 + 1] = this.sampledNormal.y;
                floats2[i4 + 2] = this.sampledNormal.z;
                ints[i2 * obj + i3] = paint.at(obj2, f, vector3f);
            }
        }

        float obj4 = 0.0F;
        float f2 = 0.0F;
        float f4 = 0.0F;
        int i10 = obj * i;

        for (int i11 = 0; i11 < i10; i11++) {
            obj4 += floats[i11 * 3];
            f2 += floats[i11 * 3 + 1];
            f4 += floats[i11 * 3 + 2];
        }

        float obj5 = obj4 / i10;
        float f3 = f2 / i10;
        float f5 = f4 / i10;
        double d = 0.0;
        boolean flag = normalHintX != 0.0F || normalHintY != 0.0F || normalHintZ != 0.0F;

        for (int i5 = 0; i5 < i10; i5++) {
            d += flag
                ? floats2[i5 * 3] * normalHintX + floats2[i5 * 3 + 1] * normalHintY + floats2[i5 * 3 + 2] * normalHintZ
                : floats2[i5 * 3] * (floats[i5 * 3] - obj5)
                    + floats2[i5 * 3 + 1] * (floats[i5 * 3 + 1] - f3)
                    + floats2[i5 * 3 + 2] * (floats[i5 * 3 + 2] - f5);
        }

        if (d < 0.0) {
            for (int i12 = 0; i12 < floats2.length; i12++) {
                floats2[i12] = -floats2[i12];
            }
        }

        for (int i13 = 0; i13 < vSegments; i13++) {
            for (int i6 = 0; i6 < uSegments; i6++) {
                int obj3 = i13 * obj + i6;
                int i7 = obj3 + 1;
                int i8 = obj3 + obj + 1;
                int i9 = obj3 + obj;
                this.emitGridVertex(floats, floats2, ints, obj3, (float)i6 / uSegments, (float)i13 / vSegments);
                this.emitGridVertex(floats, floats2, ints, i7, (float)(i6 + 1) / uSegments, (float)i13 / vSegments);
                this.emitGridVertex(floats, floats2, ints, i8, (float)(i6 + 1) / uSegments, (float)(i13 + 1) / vSegments);
                this.emitGridVertex(floats, floats2, ints, obj3, (float)i6 / uSegments, (float)i13 / vSegments);
                this.emitGridVertex(floats, floats2, ints, i8, (float)(i6 + 1) / uSegments, (float)(i13 + 1) / vSegments);
                this.emitGridVertex(floats, floats2, ints, i9, (float)i6 / uSegments, (float)(i13 + 1) / vSegments);
            }
        }

        return this;
    }

    private void emitGridVertex(float[] positions, float[] normals, int[] colors, int index, float u, float v) {
        int obj = index * 3;
        this.vertex(positions[obj], positions[obj + 1], positions[obj + 2], normals[obj], normals[obj + 1], normals[obj + 2], u, v, colors[index]);
    }

    private void normal(CosmeticMesh.Surface surface, float u, float v, int uSegments, int vSegments, Vector3f result) {
        float obj = 0.25F / uSegments;
        float f = 0.25F / vSegments;
        float f2 = Math.max(obj, Math.min(1.0F - obj, u));
        float f3 = Math.max(f * 0.4F, Math.min(1.0F - f * 0.4F, v));
        surface.at(f2 + obj, f3, this.surfaceTangentU);
        surface.at(f2 - obj, f3, this.surfaceTangentV);
        this.surfaceTangentU.sub(this.surfaceTangentV);
        surface.at(f2, Math.min(1.0F, f3 + f), this.surfaceTangentV);
        surface.at(f2, Math.max(0.0F, f3 - f), this.surfaceLowerSample);
        this.surfaceTangentV.sub(this.surfaceLowerSample);
        this.surfaceTangentU.cross(this.surfaceTangentV, result);
        float f4 = result.length();
        if (f4 < 1.0E-9F) {
            result.set(0.0F, -1.0F, 0.0F);
        } else {
            result.div(f4);
        }
    }

    public CosmeticMesh sphere(float centerX, float centerY, float centerZ, float radiusX, float radiusY, float radiusZ, int color) {
        return this.paintedSphere(centerX, centerY, centerZ, radiusX, radiusY, radiusZ, 20, 12, flatPaint(color));
    }

    public CosmeticMesh paintedSphere(
        float centerX, float centerY, float centerZ, float radiusX, float radiusY, float radiusZ, int uSegments, int vSegments, CosmeticMesh.Paint paint
    ) {
        return this.surface(uSegments, vSegments, makeSurface5(centerX, radiusX, centerY, radiusY, centerZ, radiusZ), paint);
    }

    public CosmeticMesh roundBox(float centerX, float centerY, float centerZ, float radiusX, float radiusY, float radiusZ, float exponent, int color) {
        return this.paintedRoundBox(centerX, centerY, centerZ, radiusX, radiusY, radiusZ, exponent, flatPaint(color));
    }

    public CosmeticMesh paintedRoundBox(
        float centerX, float centerY, float centerZ, float radiusX, float radiusY, float radiusZ, float exponent, CosmeticMesh.Paint paint
    ) {
        float obj = Math.max(0.08F, Math.min(1.0F, exponent));
        return this.surface(28, 18, makeSurface6(obj, centerX, radiusX, centerY, radiusY, centerZ, radiusZ), paint);
    }

    private static float signedPower(double value, float exponent) {
        return (float)(Math.signum(value) * Math.pow(Math.abs(value), exponent));
    }

    public CosmeticMesh torus(
        float centerX, float centerY, float centerZ, float majorRadius, float radialRadius, float verticalRadius, CosmeticMesh.Paint paint
    ) {
        return this.tessellatedTorus(centerX, centerY, centerZ, majorRadius, radialRadius, verticalRadius, 36, 10, paint);
    }

    public CosmeticMesh tessellatedTorus(
        float centerX,
        float centerY,
        float centerZ,
        float majorRadius,
        float radialRadius,
        float verticalRadius,
        int uSegments,
        int vSegments,
        CosmeticMesh.Paint paint
    ) {
        return this.surface(uSegments, vSegments, makeSurface7(majorRadius, radialRadius, centerX, centerY, verticalRadius, centerZ), paint);
    }

    public CosmeticMesh lathe(float centerX, float centerZ, float[] profile, int radialSegments, CosmeticMesh.Paint paint) {
        int obj = profile.length / 2;
        return this.surface(radialSegments, (obj - 1) * 4, makeSurface8(obj, profile, centerX, centerZ), paint);
    }

    public static float spline(float[] profile, int component, float position) {
        int obj = profile.length / 2;
        int i = Math.max(0, Math.min(obj - 2, (int)Math.floor(position)));
        float f = position - i;
        float f2 = profile[Math.max(0, i - 1) * 2 + component];
        float f3 = profile[i * 2 + component];
        float f4 = profile[(i + 1) * 2 + component];
        float f5 = profile[Math.min(obj - 1, i + 2) * 2 + component];
        float f6 = f * f;
        float f7 = f6 * f;
        return 0.5F
            * (
                2.0F * f3
                    + (-f2 + f4) * f
                    + (2.0F * f2 - 5.0F * f3 + 4.0F * f4 - f5) * f6
                    + (-f2 + 3.0F * f3 - 3.0F * f4 + f5) * f7
            );
    }

    public CosmeticMesh tube(float[] path, CosmeticMesh.Radius radius, float radialScale, CosmeticMesh.Paint paint) {
        return this.tessellatedTube(path, radius, radialScale, 14, Math.max(8, path.length / 3 * 6), paint);
    }

    public CosmeticMesh tessellatedTube(
        float[] path, CosmeticMesh.Radius radius, float radialScale, int radialSegments, int pathSegments, CosmeticMesh.Paint paint
    ) {
        return this.scaledTube(path, radius, radialScale, radialSegments, pathSegments, paint, 1.0F, 1.0F);
    }

    public CosmeticMesh scaledTube(
        float[] path,
        CosmeticMesh.Radius radius,
        float radialScale,
        int radialSegments,
        int pathSegments,
        CosmeticMesh.Paint paint,
        float startCapScale,
        float endCapScale
    ) {
        int obj = path.length / 3;
        int i = pathSegments + 1;
        float[][] floats = new float[i][3];
        float[][] floats2 = new float[i][3];
        float[][] floats3 = new float[i][3];
        Vector3f vector3f = null;

        for (int i2 = 0; i2 < i; i2++) {
            float obj2 = (float)i2 / pathSegments * (obj - 1);
            floats[i2] = new float[]{pathSpline(path, 0, obj2), pathSpline(path, 1, obj2), pathSpline(path, 2, obj2)};
            float f = Math.min(obj - 1, obj2 + 0.01F);
            float f2 = Math.max(0.0F, obj2 - 0.01F);
            Vector3f vector3f2 = new Vector3f(
                    pathSpline(path, 0, f) - pathSpline(path, 0, f2),
                    pathSpline(path, 1, f) - pathSpline(path, 1, f2),
                    pathSpline(path, 2, f) - pathSpline(path, 2, f2)
                )
                .normalize();
            Vector3f vector3f3 = vector3f == null ? (Math.abs(vector3f2.z) < 0.9F ? new Vector3f(0.0F, 0.0F, 1.0F) : new Vector3f(1.0F, 0.0F, 0.0F)) : vector3f;
            Vector3f vector3f4 = new Vector3f(vector3f2).cross(vector3f3).normalize();
            Vector3f vector3f5 = new Vector3f(vector3f4).cross(vector3f2).normalize();
            vector3f = vector3f5;
            floats2[i2] = new float[]{vector3f4.x, vector3f4.y, vector3f4.z};
            floats3[i2] = new float[]{vector3f5.x, vector3f5.y, vector3f5.z};
        }

        return this.surface(
            radialSegments,
            pathSegments + 2,
            makeSurface9(pathSegments, radius, startCapScale, endCapScale, radialScale, floats, floats2, floats3),
            makePaint4(paint, pathSegments)
        );
    }

    private static float pathSpline(float[] path, int component, float position) {
        int obj = path.length / 3;
        int i = Math.max(0, Math.min(obj - 2, (int)Math.floor(position)));
        float f = position - i;
        float f2 = path[Math.max(0, i - 1) * 3 + component];
        float f3 = path[i * 3 + component];
        float f4 = path[(i + 1) * 3 + component];
        float f5 = path[Math.min(obj - 1, i + 2) * 3 + component];
        if (i == 0) {
            f2 = 2.0F * f3 - f4;
        }

        if (i + 2 > obj - 1) {
            f5 = 2.0F * f4 - f3;
        }

        float obj2 = f * f;
        float f6 = obj2 * f;
        return 0.5F
            * (
                2.0F * f3
                    + (-f2 + f4) * f
                    + (2.0F * f2 - 5.0F * f3 + 4.0F * f4 - f5) * obj2
                    + (-f2 + 3.0F * f3 - 3.0F * f4 + f5) * f6
            );
    }

    private static float[] lerpPoint(float[] start, float[] end, float progress) {
        return new float[]{start[0] + (end[0] - start[0]) * progress, start[1] + (end[1] - start[1]) * progress, start[2] + (end[2] - start[2]) * progress};
    }

    public CosmeticMesh roundedFrustum(float centerX, float centerZ, float startY, float endY, float startRadius, float endRadius, CosmeticMesh.Paint paint) {
        float obj = Math.min(Math.abs(endY - startY) * 0.15F, Math.max(startRadius, endRadius) * 0.15F);
        float f = Math.signum(endY - startY);
        float[] floats = new float[]{
            0.001F,
            startY,
            startRadius - obj,
            startY,
            startRadius,
            startY + obj * f,
            endRadius,
            endY - obj * f,
            Math.max(0.001F, endRadius - obj),
            endY,
            0.001F,
            endY
        };
        return this.latheSegments(centerX, centerZ, floats, 28, paint);
    }

    public CosmeticMesh latheSegments(float centerX, float centerZ, float[] profile, int radialSegments, CosmeticMesh.Paint paint) {
        int obj = profile.length / 2;
        float f = profile[(obj - 1) * 2 + 1] >= profile[1] ? 1.0F : -1.0F;
        Vector3f vector3f = new Vector3f();

        for (int i = 0; i < obj - 1; i++) {
            float obj2 = profile[i * 2];
            float f2 = profile[i * 2 + 1];
            float f3 = profile[i * 2 + 2];
            float f4 = profile[i * 2 + 3];
            float f5 = f3 - obj2;
            float f6 = f4 - f2;
            float f7 = (float)Math.hypot(f5, f6);
            if (!(f7 < 1.0E-6F)) {
                float obj3 = f6 / f7 * f;
                float f8 = -f5 / f7 * f;

                for (int i2 = 0; i2 < radialSegments; i2++) {
                    double obj4 = i2 * Math.PI * 2.0 / radialSegments;
                    double d = (i2 + 1) * Math.PI * 2.0 / radialSegments;
                    float f9 = (float)Math.cos(obj4);
                    float f10 = (float)Math.sin(obj4);
                    float f11 = (float)Math.cos(d);
                    float f12 = (float)Math.sin(d);
                    float f13 = (float)i2 / radialSegments;
                    float f14 = (float)(i2 + 1) / radialSegments;
                    float f15 = (float)i / (obj - 1);
                    float f16 = (float)(i + 1) / (obj - 1);
                    int i3 = paint.at(f13, f15, vector3f.set(centerX + f9 * obj2, f2, centerZ + f10 * obj2));
                    int i4 = paint.at(f14, f15, vector3f.set(centerX + f11 * obj2, f2, centerZ + f12 * obj2));
                    int i5 = paint.at(f13, f16, vector3f.set(centerX + f9 * f3, f4, centerZ + f10 * f3));
                    int i6 = paint.at(f14, f16, vector3f.set(centerX + f11 * f3, f4, centerZ + f12 * f3));
                    this.vertex(centerX + f9 * obj2, f2, centerZ + f10 * obj2, f9 * obj3, f8, f10 * obj3, f13, f15, i3);
                    this.vertex(centerX + f11 * obj2, f2, centerZ + f12 * obj2, f11 * obj3, f8, f12 * obj3, f14, f15, i4);
                    this.vertex(centerX + f11 * f3, f4, centerZ + f12 * f3, f11 * obj3, f8, f12 * obj3, f14, f16, i6);
                    this.vertex(centerX + f9 * obj2, f2, centerZ + f10 * obj2, f9 * obj3, f8, f10 * obj3, f13, f15, i3);
                    this.vertex(centerX + f11 * f3, f4, centerZ + f12 * f3, f11 * obj3, f8, f12 * obj3, f14, f16, i6);
                    this.vertex(centerX + f9 * f3, f4, centerZ + f10 * f3, f9 * obj3, f8, f10 * obj3, f13, f16, i5);
                }
            }
        }

        return this;
    }

    public CosmeticMesh extrudePolygon(float[] polygon, float thickness, CosmeticMesh.Paint paint) {
        int obj = polygon.length / 2;
        float f = 0.0F;
        float f2 = 0.0F;

        for (int i = 0; i < obj; i++) {
            f += polygon[i * 2];
            f2 += polygon[i * 2 + 1];
        }

        float obj4 = f / obj;
        float f11 = f2 / obj;
        float f12 = thickness / 2.0F;
        Vector3f vector3f = new Vector3f();

        for (int i2 = -1; i2 <= 1; i2 += 2) {
            float obj2 = i2 * f12;

            for (int i3 = 0; i3 < obj; i3++) {
                int obj3 = (i3 + 1) % obj;
                float f3 = polygon[i3 * 2];
                float f4 = polygon[i3 * 2 + 1];
                float f5 = polygon[obj3 * 2];
                float f6 = polygon[obj3 * 2 + 1];
                int i4 = paint.at(0.0F, 0.0F, vector3f.set(f3, f4, obj2));
                int i5 = paint.at(0.0F, 0.0F, vector3f.set(f5, f6, obj2));
                int i6 = paint.at(0.0F, 0.0F, vector3f.set(obj4, f11, obj2));
                this.vertex(obj4, f11, obj2, 0.0F, 0.0F, i2, 0.0F, 0.0F, i6);
                if (i2 > 0) {
                    this.vertex(f3, f4, obj2, 0.0F, 0.0F, i2, 0.0F, 0.0F, i4);
                    this.vertex(f5, f6, obj2, 0.0F, 0.0F, i2, 0.0F, 0.0F, i5);
                } else {
                    this.vertex(f5, f6, obj2, 0.0F, 0.0F, i2, 0.0F, 0.0F, i5);
                    this.vertex(f3, f4, obj2, 0.0F, 0.0F, i2, 0.0F, 0.0F, i4);
                }
            }
        }

        float[] obj5 = new float[obj];
        float[] floats = new float[obj];

        for (int i7 = 0; i7 < obj; i7++) {
            int obj7 = (i7 + obj - 1) % obj;
            int i9 = (i7 + 1) % obj;
            float f13 = polygon[i9 * 2] - polygon[obj7 * 2];
            float f15 = polygon[i9 * 2 + 1] - polygon[obj7 * 2 + 1];
            float f17 = (float)Math.hypot(f13, f15);
            obj5[i7] = f17 > 0.0F ? f15 / f17 : 0.0F;
            floats[i7] = f17 > 0.0F ? -f13 / f17 : 0.0F;
        }

        float obj6 = area(polygon) > 0.0F ? 1.0F : -1.0F;

        for (int i8 = 0; i8 < obj; i8++) {
            int obj8 = (i8 + 1) % obj;
            float f14 = polygon[i8 * 2];
            float f16 = polygon[i8 * 2 + 1];
            float f18 = polygon[obj8 * 2];
            float f19 = polygon[obj8 * 2 + 1];
            int i10 = paint.at(0.0F, 0.0F, vector3f.set(f14, f16, 0.0F));
            int i11 = paint.at(0.0F, 0.0F, vector3f.set(f18, f19, 0.0F));
            float f7 = obj5[i8] * obj6;
            float f8 = floats[i8] * obj6;
            float f9 = obj5[obj8] * obj6;
            float f10 = floats[obj8] * obj6;
            this.vertex(f14, f16, -f12, f7, f8, 0.0F, 0.0F, 0.0F, i10);
            this.vertex(f18, f19, -f12, f9, f10, 0.0F, 0.0F, 0.0F, i11);
            this.vertex(f18, f19, f12, f9, f10, 0.0F, 0.0F, 0.0F, i11);
            this.vertex(f14, f16, -f12, f7, f8, 0.0F, 0.0F, 0.0F, i10);
            this.vertex(f18, f19, f12, f9, f10, 0.0F, 0.0F, 0.0F, i11);
            this.vertex(f14, f16, f12, f7, f8, 0.0F, 0.0F, 0.0F, i10);
        }

        return this;
    }

    private static float area(float[] polygon) {
        int obj = polygon.length / 2;
        float f = 0.0F;

        for (int i = 0; i < obj; i++) {
            int obj2 = (i + 1) % obj;
            f += polygon[i * 2] * polygon[obj2 * 2 + 1] - polygon[obj2 * 2] * polygon[i * 2 + 1];
        }

        return f / 2.0F;
    }

    public static float[] star(float outerRadius, float innerRadius, int points) {
        float[] obj = new float[points * 4];

        for (int i = 0; i < points * 2; i++) {
            double obj2 = (-Math.PI / 2) + i * Math.PI / points;
            float f = i % 2 == 0 ? outerRadius : innerRadius;
            obj[i * 2] = (float)Math.cos(obj2) * f;
            obj[i * 2 + 1] = (float)Math.sin(obj2) * f;
        }

        return obj;
    }

    public static float[] heart(float radius, int segments) {
        float[] obj = new float[segments * 2];

        for (int i = 0; i < segments; i++) {
            double obj2 = i * Math.PI * 2.0 / segments;
            double d = 16.0 * Math.pow(Math.sin(obj2), 3.0);
            double d2 = 13.0 * Math.cos(obj2) - 5.0 * Math.cos(2.0 * obj2) - 2.0 * Math.cos(3.0 * obj2) - Math.cos(4.0 * obj2);
            obj[i * 2] = (float)(d / 17.0 * radius);
            obj[i * 2 + 1] = (float)(-d2 / 17.0 * radius) - 0.1F * radius;
        }

        return obj;
    }

    public static float[] roundedRectangle(float halfWidth, float halfHeight, float radius, int cornerSegments) {
        float[] obj = new float[cornerSegments * 4 * 2];
        int i = 0;
        float[][] floats = new float[][]{
            {halfWidth - radius, halfHeight - radius},
            {-halfWidth + radius, halfHeight - radius},
            {-halfWidth + radius, -halfHeight + radius},
            {halfWidth - radius, -halfHeight + radius}
        };

        for (int i2 = 0; i2 < 4; i2++) {
            for (int i3 = 0; i3 < cornerSegments; i3++) {
                double obj2 = (i2 + (double)i3 / (cornerSegments - 1)) * Math.PI / 2.0;
                obj[i++] = floats[i2][0] + (float)Math.cos(obj2) * radius;
                obj[i++] = floats[i2][1] + (float)Math.sin(obj2) * radius;
            }
        }

        return obj;
    }

    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight) {
        this.submitWithOpacity(poseStack, collector, packedLight, 1.0F);
    }

    public void submitWithOpacity(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, float opacity) {
        for (CosmeticMesh.Batch batch : (Iterable<CosmeticMesh.Batch>)(Object)(this.batches)) {
            if (batch.vertexCount != 0) {
                RenderType obj = CosmeticMesh.Types.of(batch.layer, batch.texture == null ? null : batch.texture.id());
                int i = batch.layer == CosmeticMesh.Layer.GLOW ? 15728880 : packedLight;
                collector.submitCustomGeometry(poseStack, obj, makeCustomGeometryRenderer10(batch, i, opacity));
            }
        }
    }

    private static void emitTrianglesAsQuads(CosmeticMesh.Batch batch, Pose pose, VertexConsumer consumer, int packedLight, float opacity) {
        for (int i = 0; i + 2 < batch.vertexCount; i += 3) {
            emitVertex(batch, i, pose, consumer, packedLight, opacity);
            emitVertex(batch, i + 1, pose, consumer, packedLight, opacity);
            emitVertex(batch, i + 2, pose, consumer, packedLight, opacity);
            emitVertex(batch, i + 2, pose, consumer, packedLight, opacity);
        }
    }

    private static void emitVertex(CosmeticMesh.Batch batch, int index, Pose pose, VertexConsumer consumer, int packedLight, float opacity) {
        consumer.addVertex(pose, batch.x(index) / 16.0F, batch.y(index) / 16.0F, batch.z(index) / 16.0F)
            .setColor(multiplyAlpha(batch.vertexColors[index], opacity))
            .setUv(batch.u(index), batch.v(index))
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(packedLight)
            .setNormal(pose, batch.normalX(index), batch.normalY(index), batch.normalZ(index));
    }

    public static int multiplyAlpha(int argb, float opacity) {
        return opacity >= 1.0F ? argb : Math.round((argb >>> 24 & 0xFF) * Math.max(0.0F, Math.min(1.0F, opacity))) << 24 | argb & 16777215;
    }

    public static int mix(int startArgb, int endArgb, float progress) {
        progress = Math.max(0.0F, Math.min(1.0F, progress));
        int i = startArgb >>> 24;
        int i2 = startArgb >> 16 & 0xFF;
        int i3 = startArgb >> 8 & 0xFF;
        int i4 = startArgb & 0xFF;
        int i5 = endArgb >>> 24;
        int i6 = endArgb >> 16 & 0xFF;
        int i7 = endArgb >> 8 & 0xFF;
        int i8 = endArgb & 0xFF;
        return Math.round(i + (i5 - i) * progress) << 24
            | Math.round(i2 + (i6 - i2) * progress) << 16
            | Math.round(i3 + (i7 - i3) * progress) << 8
            | Math.round(i4 + (i8 - i4) * progress);
    }

    public static int multiplyRgb(int argb, float brightness) {
        int obj = Math.min(255, Math.round((argb >> 16 & 0xFF) * brightness));
        int i = Math.min(255, Math.round((argb >> 8 & 0xFF) * brightness));
        int i2 = Math.min(255, Math.round((argb & 0xFF) * brightness));
        return argb & 0xFF000000 | obj << 16 | i << 8 | i2;
    }

    private static void lmb_submit_0(CosmeticMesh.Batch batch, int i, float f, Pose pose, VertexConsumer vertexConsumer) {
        emitTrianglesAsQuads(batch, pose, vertexConsumer, i, f);
    }

    private static int lmb_tube_1(CosmeticMesh.Paint paint, int i, float f, float f2, Vector3f vector3f) {
        return paint.at(f, Math.max(0.0F, Math.min(1.0F, (f2 * (i + 2) - 1.0F) / i)), vector3f);
    }

    private static void lmb_tube_0(
        int i,
        CosmeticMesh.Radius radius,
        float f,
        float f2,
        float f3,
        float[][] floats,
        float[][] floats2,
        float[][] floats3,
        float f4,
        float f5,
        Vector3f vector3f
    ) {
        float obj = f5 * (i + 2);
        float f6;
        int i2;
        float f7;
        if (obj < 1.0F) {
            i2 = 0;
            f7 = 0.0F;
            f6 = obj;
        } else if (obj > i + 1) {
            i2 = i;
            f7 = 0.0F;
            f6 = i + 2 - obj;
        } else {
            float obj2 = obj - 1.0F;
            i2 = Math.min(i - 1, (int)obj2);
            f7 = obj2 - i2;
            f6 = 1.0F;
        }

        int obj3 = Math.min(i, i2 + 1);
        float f8 = (i2 + f7) / i;
        float f9 = radius.at(Math.max(0.0F, Math.min(1.0F, f8))) * (float)Math.sin(Math.min(1.0F, f6) * Math.PI / 2.0);
        float f10 = f6 < 1.0F ? (float)Math.cos(f6 * Math.PI / 2.0) * radius.at(obj < 1.0F ? 0.0F : 1.0F) * (obj < 1.0F ? -f : f2) : 0.0F;
        double d = -f4 * Math.PI * 2.0;
        float f11 = (float)Math.cos(d) * f9 * f3;
        float f12 = (float)Math.sin(d) * f9;
        float[] floats4 = lerpPoint(floats[i2], floats[obj3], f7);
        float[] floats5 = lerpPoint(floats2[i2], floats2[obj3], f7);
        float[] floats6 = lerpPoint(floats3[i2], floats3[obj3], f7);
        float[] floats7 = new float[]{floats[obj3][0] - floats[i2][0], floats[obj3][1] - floats[i2][1], floats[obj3][2] - floats[i2][2]};
        float f13 = (float)Math.sqrt(floats7[0] * floats7[0] + floats7[1] * floats7[1] + floats7[2] * floats7[2]);
        if (f13 > 1.0E-6F) {
            floats7[0] /= f13;
            floats7[1] /= f13;
            floats7[2] /= f13;
        }

        vector3f.set(
            floats4[0] + floats5[0] * f11 + floats6[0] * f12 + floats7[0] * f10,
            floats4[1] + floats5[1] * f11 + floats6[1] * f12 + floats7[1] * f10,
            floats4[2] + floats5[2] * f11 + floats6[2] * f12 + floats7[2] * f10
        );
    }

    private static void lmb_lathe_0(int i, float[] floats, float f, float f2, float f3, float f4, Vector3f vector3f) {
        float obj = f4 * (i - 1);
        float f5 = spline(floats, 0, obj);
        float f6 = spline(floats, 1, obj);
        double d = f3 * Math.PI * 2.0;
        vector3f.set(f + (float)Math.cos(d) * f5, f6, f2 + (float)Math.sin(d) * f5);
    }

    private static void lmb_torus_0(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, Vector3f vector3f) {
        double obj = f7 * Math.PI * 2.0;
        double d = f8 * Math.PI * 2.0;
        float f9 = f + (float)Math.cos(d) * f2;
        vector3f.set(f3 + (float)Math.cos(obj) * f9, f4 - (float)Math.sin(d) * f5, f6 + (float)Math.sin(obj) * f9);
    }

    private static void lmb_roundBox_0(
        float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, Vector3f vector3f
    ) {
        double obj = f8 * Math.PI * 2.0;
        double d = f9 * Math.PI;
        float f10 = signedPower(Math.sin(d), f);
        float f11 = signedPower(Math.cos(d), f);
        float f12 = signedPower(Math.cos(obj), f);
        float f13 = signedPower(Math.sin(obj), f);
        vector3f.set(f2 + f10 * f12 * f3, f4 - f11 * f5, f6 + f10 * f13 * f7);
    }

    private static void lmb_sphere_0(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, Vector3f vector3f) {
        double obj = f7 * Math.PI * 2.0;
        double d = f8 * Math.PI;
        vector3f.set(
            f + (float)(Math.sin(d) * Math.cos(obj)) * f2,
            f3 - (float)Math.cos(d) * f4,
            f5 + (float)(Math.sin(d) * Math.sin(obj)) * f6
        );
    }

    private static int lmb_flat_0(int i, float f, float f2, Vector3f vector3f) {
        return i;
    }

    public static CosmeticMesh.Paint makeReturn470(int i) {
        return (_p0, _p1, _p2) -> CosmeticMesh.readValue905(i, _p0, _p1, _p2);
    }

    public static CosmeticMesh.Surface makeSurface5(float f, float f2, float f3, float f4, float f5, float f6) {
        return (_p0, _p1, _p2) -> { CosmeticMesh.writeValue558(f, f2, f3, f4, f5, f6, _p0, _p1, _p2); };
    }

    public static CosmeticMesh.Surface makeSurface6(float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        return (_p0, _p1, _p2) -> { CosmeticMesh.writeValue559(f, f2, f3, f4, f5, f6, f7, _p0, _p1, _p2); };
    }

    public static CosmeticMesh.Surface makeSurface7(float f, float f2, float f3, float f4, float f5, float f6) {
        return (_p0, _p1, _p2) -> { CosmeticMesh.writeValue560(f, f2, f3, f4, f5, f6, _p0, _p1, _p2); };
    }

    public static CosmeticMesh.Surface makeSurface8(int i, float[] floats, float f, float f2) {
        return (_p0, _p1, _p2) -> { CosmeticMesh.writeValue561(i, floats, f, f2, _p0, _p1, _p2); };
    }

    public static CosmeticMesh.Surface makeSurface9(
        int i, CosmeticMesh.Radius radius, float f, float f2, float f3, float[][] floats, float[][] floats2, float[][] floats3
    ) {
        return (_p0, _p1, _p2) -> {
            CosmeticMesh.writeValue562(
            i, radius, f, f2, f3, floats, floats2, floats3, _p0, _p1, _p2
            );
        };
    }

    public static CosmeticMesh.Paint makePaint4(CosmeticMesh.Paint paint, int i) {
        return (_p0, _p1, _p2) -> CosmeticMesh.readValue907(paint, i, _p0, _p1, _p2);
    }

    public static CustomGeometryRenderer makeCustomGeometryRenderer10(CosmeticMesh.Batch batch, int i, float f) {
        return (_p0, _p1) -> { CosmeticMesh.writeValue563(batch, i, f, _p0, _p1); };
    }

    public static int readValue905(int i, float f, float f2, Vector3f vector3f) {
        return lmb_flat_0(i, f, f2, vector3f);
    }

    public static void writeValue558(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, Vector3f vector3f) {
        lmb_sphere_0(f, f2, f3, f4, f5, f6, f7, f8, vector3f);
    }

    public static void writeValue559(
        float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, Vector3f vector3f
    ) {
        lmb_roundBox_0(f, f2, f3, f4, f5, f6, f7, f8, f9, vector3f);
    }

    public static void writeValue560(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, Vector3f vector3f) {
        lmb_torus_0(f, f2, f3, f4, f5, f6, f7, f8, vector3f);
    }

    public static void writeValue561(int i, float[] floats, float f, float f2, float f3, float f4, Vector3f vector3f) {
        lmb_lathe_0(i, floats, f, f2, f3, f4, vector3f);
    }

    public static void writeValue562(
        int i,
        CosmeticMesh.Radius radius,
        float f,
        float f2,
        float f3,
        float[][] floats,
        float[][] floats2,
        float[][] floats3,
        float f4,
        float f5,
        Vector3f vector3f
    ) {
        lmb_tube_0(i, radius, f, f2, f3, floats, floats2, floats3, f4, f5, vector3f);
    }

    public static int readValue907(CosmeticMesh.Paint paint, int i, float f, float f2, Vector3f vector3f) {
        return lmb_tube_1(paint, i, f, f2, vector3f);
    }

    public static void writeValue563(CosmeticMesh.Batch batch, int i, float f, Pose pose, VertexConsumer vertexConsumer) {
        lmb_submit_0(batch, i, f, pose, vertexConsumer);
    }

    public static final class Batch {
        public final CosmeticMesh.Layer layer;
        public final CosmeticMesh.Tex texture;
        public float[] vertexData = new float[768];
        public int[] vertexColors = new int[96];
        public int vertexCount;

        public Batch(CosmeticMesh.Layer layer2, CosmeticMesh.Tex tex) {
            this.layer = layer2;
            this.texture = tex;
        }

        public int vertexCount() {
            return this.vertexCount;
        }

        public float x(int index) {
            return this.vertexData[index * 8];
        }

        public float y(int index) {
            return this.vertexData[index * 8 + 1];
        }

        public float z(int index) {
            return this.vertexData[index * 8 + 2];
        }

        public float normalX(int index) {
            return this.vertexData[index * 8 + 3];
        }

        public float normalY(int index) {
            return this.vertexData[index * 8 + 4];
        }

        public float normalZ(int index) {
            return this.vertexData[index * 8 + 5];
        }

        public float u(int index) {
            return this.vertexData[index * 8 + 6];
        }

        public float v(int index) {
            return this.vertexData[index * 8 + 7];
        }

        public int color(int index) {
            return this.vertexColors[index];
        }

        public void add(float x, float y, float z, float normalX, float normalY, float normalZ, float u, float v, int color) {
            if (this.vertexCount == this.vertexColors.length) {
                this.vertexData = Arrays.copyOf(this.vertexData, this.vertexData.length * 2);
                this.vertexColors = Arrays.copyOf(this.vertexColors, this.vertexColors.length * 2);
            }

            int obj = this.vertexCount * 8;
            this.vertexData[obj] = x;
            this.vertexData[obj + 1] = y;
            this.vertexData[obj + 2] = z;
            this.vertexData[obj + 3] = normalX;
            this.vertexData[obj + 4] = normalY;
            this.vertexData[obj + 5] = normalZ;
            this.vertexData[obj + 6] = u;
            this.vertexData[obj + 7] = v;
            this.vertexColors[this.vertexCount++] = color;
        }
    }

    public enum Layer {
        SOLID,
        GLOW,
        TRANSLUCENT;

        private static CosmeticMesh.Layer[] $values() {
            return new CosmeticMesh.Layer[]{SOLID, GLOW, TRANSLUCENT};
        }
    }

    public interface Paint {
        public int at(float f, float f2, Vector3f vector3f);
    }

    public interface Radius {
        public float at(float f);
    }

    public interface Surface {
        public void at(float f, float f2, Vector3f vector3f);
    }

    public interface Tex {
        public int width();

        public int height();

        public int[] pixels();

        public Identifier id();

        default boolean usesNearestSampling() {
            return false;
        }
    }

    public static final class Types {
        public static final Identifier WHITE_TEXTURE;

        public Types() {
        }

        public static RenderType of(CosmeticMesh.Layer layer, Identifier texture) {
            Identifier obj = texture == null ? WHITE_TEXTURE : texture;

            return switch (layer) {
                case SOLID -> RenderTypes.entityCutout(obj);
                case GLOW -> RenderTypes.entityTranslucentEmissive(obj);
                case TRANSLUCENT -> RenderTypes.entityTranslucent(obj);
            };
        }

        static {
            Identifier whiteTexture = Identifier.fromNamespaceAndPath("veylance", "textures/cosmetics/white.png");
            WHITE_TEXTURE = whiteTexture;
        }
    }
}
