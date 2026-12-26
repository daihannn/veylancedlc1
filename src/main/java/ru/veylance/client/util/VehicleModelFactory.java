package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticMesh;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class VehicleModelFactory {
    private static final Map rigsByType;

    private VehicleModelFactory() {
    }

    public static VehicleModelFactory.Rig getRig(VehicleModelFactory.Type type) {
        return (Rig)(rigsByType.computeIfAbsent(type, ((Function)((_p0) -> VehicleModelFactory.readValue267((VehicleModelFactory.Type)_p0)))));
    }

    public static VehicleModelFactory.Rig getRig(String id) {
        VehicleModelFactory.Type obj = VehicleModelFactory.Type.fromId(id);
        return obj == null ? null : getRig(obj);
    }

    public static CosmeticMesh iconMesh(String id) {
        VehicleModelFactory.Rig obj = getRig(id);
        return obj == null ? null : obj.iconMesh();
    }

    private static synchronized VehicleModelFactory.Rig build(VehicleModelFactory.Type type) {
        return switch (type) {
            case PITBIKE -> buildPitbike();
            case GELIK -> buildGelik();
            case BMW -> buildBmw();
            case MERC -> buildMerc();
            case LAMBO -> buildLambo();
        };
    }

    private static VehicleModelFactory.Rig buildPitbike() {
        VehicleModelFactory.Type pitbike = VehicleModelFactory.Type.PITBIKE;
        VehicleMaterialAtlas.Paint obsidian = VehicleMaterialAtlas.Paint.OBSIDIAN;
        VehicleMaterialAtlas.Paint red = VehicleMaterialAtlas.Paint.RED;
        VehicleGeometryHelpers.paint(obsidian);
        CosmeticMesh body = VehicleGeometryHelpers.newVehicleMesh();
        CosmeticMesh frontFork = VehicleGeometryHelpers.newVehicleMesh();
        CosmeticMesh kickstand = VehicleGeometryHelpers.newVehicleMesh();
        CosmeticMesh frontWheel = VehicleGeometryHelpers.bikeWheel(pitbike.frontWheelRadius, 2.6F, true, false);
        CosmeticMesh rearWheel = VehicleGeometryHelpers.bikeWheel(pitbike.rearWheelRadius, 3.2F, true, true);
        VehicleGeometryHelpers.tube(body, 0.0F, -15.4F, -6.1F, 0.0F, -11.6F, -4.6F, 0.75F, 0.75F, 10, VehicleGeometryHelpers.count361, true);

        for (int i : new int[]{1, -1}) {
            VehicleGeometryHelpers.tube(body, i * 0.55F, -14.1F, -5.4F, i * 1.48F, -11.1F, 1.8F, 0.45F, 0.43F, 7, VehicleGeometryHelpers.count361, false);
            VehicleGeometryHelpers.tube(body, i * 0.45F, -12.6F, -4.9F, i * 1.58F, -9.3F, 1.0F, 0.35F, 0.35F, 6, VehicleGeometryHelpers.count362, false);
            VehicleGeometryHelpers.tube(body, i * 0.45F, -11.9F, -4.7F, i * 1.68F, -5.5F, -2.5F, 0.42F, 0.42F, 6, -15263200, false);
            VehicleGeometryHelpers.tube(body, i * 1.68F, -5.5F, -2.5F, i * 1.68F, -5.4F, 2.5F, 0.42F, 0.42F, 6, -15263200, false);
            VehicleGeometryHelpers.tube(body, i * 1.68F, -5.4F, 2.5F, i * 1.48F, -11.1F, 1.8F, 0.43F, 0.43F, 6, VehicleGeometryHelpers.count361, false);
            VehicleGeometryHelpers.tube(body, i * 1.38F, -11.1F, 1.8F, i * 1.18F, -12.9F, 9.6F, 0.35F, 0.3F, 6, -15263200, false);
            VehicleGeometryHelpers.tube(body, i * 1.48F, -7.3F, 2.3F, i * 1.18F, -12.5F, 9.0F, 0.28F, 0.26F, 6, -15263200, false);
        }

        VehicleGeometryHelpers.taperedBodyUV(
            body, -3.2F, -5.3F, -4.85F, 1.78F, 1.68F, 2.2F, -5.2F, -4.85F, 1.78F, 1.68F, VehicleMaterialAtlas.METAL_UV, -9734518, -9734518, -13946821
        );

        for (int i6 : new int[]{1, -1}) {
            VehicleGeometryHelpers.tube(body, i6 * 1.78F, -5.9F, 2.4F, i6 * 2.18F, -4.7F, pitbike.rearAxleZ, 0.54F, 0.44F, 7, -9734518, true);
            VehicleGeometryHelpers.box(body, i6 * 1.88F, -5.25F, pitbike.rearAxleZ - 0.65F, i6 * 2.48F, -4.15F, pitbike.rearAxleZ + 0.65F, -13946821);
        }

        VehicleGeometryHelpers.tube(body, -1.85F, -5.8F, 3.0F, 1.85F, -5.8F, 3.0F, 0.44F, 0.44F, 6, -9734518, false);
        VehicleGeometryHelpers.tube(body, 1.44F, -6.3F, 1.8F, 1.44F, -6.6F, pitbike.rearAxleZ, 0.18F, 0.18F, 4, -6905160, false);
        VehicleGeometryHelpers.tube(body, 1.44F, -5.2F, 2.0F, 1.44F, -2.9F, pitbike.rearAxleZ, 0.18F, 0.18F, 4, -6905160, false);
        VehicleGeometryHelpers.box(body, 1.18F, -4.4F, 6.8F, 1.78F, -3.3F, 8.6F, -15263200);
        VehicleGeometryHelpers.box(body, -1.78F, -6.2F, pitbike.rearAxleZ - 1.35F, -1.18F, -5.3F, pitbike.rearAxleZ - 0.35F, -13090996);
        VehicleGeometryHelpers.tube(body, 0.0F, -10.8F, 2.4F, 0.0F, -5.9F, 4.9F, 0.34F, 0.34F, 6, -6905160, false);

        for (int i3 = 0; i3 < 5; i3++) {
            float obj3 = 0.18F + i3 * 0.13F;
            float f3 = obj3 + 0.085F;
            VehicleGeometryHelpers.tube(
                body, 0.0F, -10.8F + 4.9F * obj3, 2.4F + 2.5F * obj3, 0.0F, -10.8F + 4.9F * f3, 2.4F + 2.5F * f3, 0.8F, 0.8F, 8, -2546898, true
            );
        }

        VehicleGeometryHelpers.tube(body, 0.88F, -10.2F, 3.2F, 0.88F, -8.5F, 4.0F, 0.42F, 0.42F, 8, -9734518, true);
        VehicleGeometryHelpers.boxUV(body, -2.18F, -8.3F, -1.7F, 2.18F, -5.1F, 2.1F, VehicleMaterialAtlas.METAL_UV, -13946821, -15263200, -15263200);
        VehicleGeometryHelpers.tube(body, -2.46F, -6.7F, 0.1F, -1.9F, -6.7F, 0.1F, 1.35F, 1.35F, 12, -9734518, true);
        VehicleGeometryHelpers.tube(body, -2.52F, -6.7F, 0.1F, -2.38F, -6.7F, 0.1F, 0.84F, 0.84F, 10, -13946821, true);
        VehicleGeometryHelpers.tube(body, 1.9F, -6.7F, 0.4F, 2.46F, -6.7F, 0.4F, 1.2F, 1.2F, 12, -13946821, true);
        VehicleGeometryHelpers.box(body, -1.35F, -10.8F, -3.8F, 1.35F, -8.2F, -1.4F, -13946821);

        for (int i4 = 0; i4 < 6; i4++) {
            float obj4 = -8.45F - i4 * 0.46F;
            float f4 = -2.0F - i4 * 0.28F;
            VehicleGeometryHelpers.boxUV(
                body, -1.8F, obj4 - 0.14F, f4 - 1.35F, 1.8F, obj4 + 0.08F, f4 + 1.15F, VehicleMaterialAtlas.METAL_UV, -9734518, -13946821, -15263200
            );
        }

        VehicleGeometryHelpers.tube(body, 0.0F, -10.6F, -2.5F, 0.0F, -10.1F, -0.3F, 0.48F, 0.48F, 7, -6905160, false);
        VehicleGeometryHelpers.box(body, -0.75F, -10.9F, -0.5F, 0.75F, -9.1F, 0.9F, -9734518);
        VehicleGeometryHelpers.tube(body, 0.0F, -10.0F, 0.8F, 0.0F, -10.1F, 2.2F, 0.65F, 0.86F, 8, -15263200, true);
        VehicleGeometryHelpers.tube(body, -2.2F, -6.4F, 1.5F, -3.2F, -7.9F, 1.7F, 0.2F, 0.18F, 5, -6905160, true);
        VehicleGeometryHelpers.tube(body, -3.2F, -7.9F, 1.7F, -3.2F, -7.9F, 0.7F, 0.2F, 0.2F, 5, -15263200, true);
        VehicleGeometryHelpers.tube(body, 2.1F, -5.6F, 0.9F, 3.1F, -5.4F, -0.3F, 0.16F, 0.16F, 5, -6905160, true);

        for (int i7 : new int[]{1, -1}) {
            VehicleGeometryHelpers.tube(body, i7 * 1.75F, -5.3F, 2.1F, i7 * 4.7F, -5.3F, 2.1F, 0.35F, 0.31F, 6, -6905160, true);
        }

        VehicleGeometryHelpers.tube(body, -1.1F, -9.9F, -3.6F, -2.68F, -8.4F, -3.9F, 0.42F, 0.42F, 8, -9734518, false);
        VehicleGeometryHelpers.tube(body, -2.68F, -8.4F, -3.9F, -2.78F, -7.8F, 1.5F, 0.42F, 0.44F, 8, -9734518, false);
        VehicleGeometryHelpers.tube(body, -2.96F, -7.95F, -1.6F, -2.98F, -7.85F, 1.0F, 0.32F, 0.32F, 6, -13354426, true);
        VehicleGeometryHelpers.tube(body, -2.78F, -7.8F, 1.5F, -2.48F, -10.6F, 5.5F, 0.44F, 0.5F, 8, -9734518, false);
        VehicleGeometryHelpers.tube(body, -2.48F, -10.7F, 5.3F, -2.38F, -12.9F, 11.4F, 0.96F, 0.92F, 6, -13354426, true);
        VehicleGeometryHelpers.hollowExhaustZ(body, -2.38F, -13.0F, 11.3F, 12.2F, 0.58F, 8);
        VehicleGeometryHelpers.paint(red);
        VehicleGeometryHelpers.Section[] sectionArr = new VehicleGeometryHelpers.Section[]{
            VehicleGeometryHelpers.Section.of(
                -5.2F,
                new float[]{0.0F, 2.85F, 2.35F, 1.45F, 0.0F},
                new float[]{-11.0F, -11.6F, -14.5F, -15.3F, -15.4F},
                new int[]{
                    VehicleGeometryHelpers.count363, VehicleGeometryHelpers.count362, VehicleGeometryHelpers.count361, VehicleGeometryHelpers.count360, VehicleGeometryHelpers.count359
                }
            ),
            VehicleGeometryHelpers.Section.of(
                -1.4F,
                new float[]{0.0F, 2.35F, 2.05F, 1.55F, 0.0F},
                new float[]{-10.3F, -10.9F, -13.1F, -13.5F, -13.6F},
                new int[]{VehicleGeometryHelpers.count363, VehicleGeometryHelpers.count362, -15000027, -15000027, -15000027}
            ),
            VehicleGeometryHelpers.Section.of(
                7.0F,
                new float[]{0.0F, 1.88F, 1.78F, 1.48F, 0.0F},
                new float[]{-11.2F, -11.5F, -12.9F, -13.2F, -13.3F},
                new int[]{VehicleGeometryHelpers.count363, VehicleGeometryHelpers.count362, -15000027, -15000027, -15000027}
            )
        };
        VehicleGeometryHelpers.loftSmoothSymmetric(body, VehicleGeometryHelpers.subdivide(sectionArr, 2), true, true, 0.76F, VehicleMaterialAtlas.PAINT_UV);
        VehicleGeometryHelpers.tube(body, 0.0F, -15.65F, -3.8F, 0.0F, -15.1F, -3.8F, 0.74F, 0.74F, 10, -9734518, true);

        for (int i5 = 0; i5 < 6; i5++) {
            float obj5 = -0.4F + i5 * 1.4F;
            VehicleGeometryHelpers.boxUV(
                body, -1.48F, -13.55F, obj5 - 0.18F, 1.48F, -13.2F, obj5 + 0.18F, VehicleMaterialAtlas.PERFORATED_UV, -12104618, -15263200, -15263200
            );
        }

        for (int i2 : new int[]{1, -1}) {
            float[][] obj = new float[][]{
                {i2 * 1.6F, -14.6F, -5.1F}, {i2 * 3.45F, -13.8F, -4.5F}, {i2 * 3.55F, -10.3F, -3.5F}, {i2 * 1.9F, -10.2F, -4.1F}
            };
            float[][] floats = new float[][]{
                {i2 * 1.5F, -13.2F, -0.2F}, {i2 * 2.55F, -12.4F, -0.1F}, {i2 * 2.35F, -9.9F, 0.0F}, {i2 * 1.5F, -9.7F, -0.2F}
            };
            VehicleGeometryHelpers.hex(
                body,
                obj,
                floats,
                VehicleGeometryHelpers.count359,
                VehicleGeometryHelpers.count361,
                VehicleGeometryHelpers.count363,
                VehicleGeometryHelpers.count362,
                VehicleGeometryHelpers.count362
            );
            float[][] floats2 = new float[][]{
                {i2 * 1.5F, -12.4F, 1.6F}, {i2 * 2.5F, -12.0F, 2.0F}, {i2 * 2.4F, -9.6F, 2.4F}, {i2 * 1.5F, -9.6F, 2.0F}
            };
            float[][] floats3 = new float[][]{
                {i2 * 1.4F, -12.9F, 8.8F}, {i2 * 2.2F, -12.6F, 8.6F}, {i2 * 2.0F, -10.9F, 8.4F}, {i2 * 1.4F, -10.9F, 8.6F}
            };
            VehicleGeometryHelpers.hex(
                body,
                floats2,
                floats3,
                VehicleGeometryHelpers.count360,
                VehicleGeometryHelpers.count362,
                VehicleGeometryHelpers.count363,
                VehicleGeometryHelpers.count362,
                VehicleGeometryHelpers.count362
            );
        }

        VehicleGeometryHelpers.fenderBlade(
            body,
            new float[][]{{6.4F, 1.7F, -13.15F}, {9.0F, 1.62F, -13.7F}, {11.5F, 1.45F, -14.2F}, {13.6F, 1.2F, -14.6F}, {15.2F, 0.8F, -14.75F}},
            0.4F,
            -pitbike.rearWheelRadius,
            pitbike.rearAxleZ,
            VehicleGeometryHelpers.count359,
            VehicleGeometryHelpers.count361,
            VehicleGeometryHelpers.count363
        );
        VehicleGeometryHelpers.paint(obsidian);
        body.glow();
        VehicleGeometryHelpers.box(body, -0.9F, -14.25F, 13.7F, 0.9F, -13.9F, 14.7F, -58585);
        body.solid();
        float pivotY = pitbike.steeringPivotY;
        float pivotZ = pitbike.steeringPivotZ;
        float frontWheelOffsetY = -pitbike.frontWheelRadius - pivotY;
        float frontWheelOffsetZ = pitbike.frontAxleZ - pivotZ;

        for (int i8 : new int[]{1, -1}) {
            float obj2 = i8 * 1.92F;
            float f = frontWheelOffsetY * 0.56F;
            float f2 = frontWheelOffsetZ * 0.56F;
            VehicleGeometryHelpers.tube(frontFork, obj2, -0.9F, -0.35F, obj2, f, f2, 0.56F, 0.52F, 8, VehicleGeometryHelpers.count361, true);
            VehicleGeometryHelpers.tube(frontFork, obj2, f, f2, obj2, frontWheelOffsetY, frontWheelOffsetZ, 0.36F, 0.34F, 8, -6905160, true);
            VehicleGeometryHelpers.box(
                frontFork,
                obj2 - 0.54F,
                f + 0.4F,
                f2 - 0.68F,
                obj2 + 0.54F,
                frontWheelOffsetY - 0.4F,
                frontWheelOffsetZ - 0.25F,
                VehicleGeometryHelpers.count362
            );
            VehicleGeometryHelpers.box(
                frontFork,
                obj2 - 0.44F,
                frontWheelOffsetY - 0.65F,
                frontWheelOffsetZ - 0.55F,
                obj2 + 0.44F,
                frontWheelOffsetY + 0.55F,
                frontWheelOffsetZ + 0.55F,
                -13946821
            );
        }

        VehicleGeometryHelpers.box(
            frontFork, -1.62F, frontWheelOffsetY - 1.3F, frontWheelOffsetZ + 0.55F, -1.05F, frontWheelOffsetY - 0.35F, frontWheelOffsetZ + 1.35F, -13090996
        );
        VehicleGeometryHelpers.tube(
            frontFork, -1.6F, frontWheelOffsetY - 1.2F, frontWheelOffsetZ + 0.8F, -1.9F, -1.0F, -0.5F, 0.12F, 0.12F, 4, -15263200, false
        );
        VehicleGeometryHelpers.box(frontFork, -2.5F, -0.75F, -0.88F, 2.5F, 0.1F, 0.58F, -9734518);
        VehicleGeometryHelpers.box(frontFork, -2.5F, 2.5F, -0.15F, 2.5F, 3.22F, 1.28F, -9734518);
        VehicleGeometryHelpers.paint(red);
        VehicleGeometryHelpers.fenderBlade(
            frontFork,
            new float[][]{{-9.6F, 0.9F, 3.05F}, {-7.5F, 1.35F, 2.6F}, {-4.5F, 1.75F, 2.35F}, {-1.5F, 1.9F, 2.45F}, {0.6F, 1.7F, 3.0F}, {1.6F, 1.3F, 4.1F}},
            0.4F,
            frontWheelOffsetY,
            frontWheelOffsetZ,
            VehicleGeometryHelpers.count359,
            VehicleGeometryHelpers.count361,
            VehicleGeometryHelpers.count363
        );
        VehicleGeometryHelpers.taperedImpl(
            frontFork,
            -1.88F,
            -2.2F,
            2.2F,
            1.94F,
            1.7F,
            -0.95F,
            -1.9F,
            2.4F,
            2.14F,
            1.9F,
            VehicleGeometryHelpers.count360,
            VehicleGeometryHelpers.count361,
            VehicleGeometryHelpers.count363
        );
        VehicleGeometryHelpers.paint(obsidian);
        VehicleGeometryHelpers.box(frontFork, -1.55F, -0.85F, -2.02F, 1.55F, 0.35F, -1.65F, -16382198);
        frontFork.glow();
        VehicleGeometryHelpers.box(frontFork, -1.3F, -0.62F, -2.08F, 1.3F, -0.18F, -1.88F, -525569);
        VehicleGeometryHelpers.box(frontFork, -0.74F, -0.05F, -2.06F, 0.74F, 0.22F, -1.88F, -3283713);
        frontFork.solid();
        VehicleGeometryHelpers.box(frontFork, -1.12F, -2.35F, -0.65F, 1.12F, -1.55F, 0.25F, -15263200);

        for (int i9 : new int[]{1, -1}) {
            VehicleGeometryHelpers.tube(frontFork, i9 * 0.95F, -0.5F, -0.1F, i9 * 1.15F, -2.35F, 0.15F, 0.33F, 0.33F, 6, -9734518, false);
            VehicleGeometryHelpers.tube(
                frontFork,
                0.0F,
                -2.35F,
                0.15F,
                i9 * 3.85F,
                pitbike.handlebarOffsetY - 0.1F,
                pitbike.handlebarOffsetZ - 0.45F,
                0.32F,
                0.29F,
                7,
                -9734518,
                false
            );
            VehicleGeometryHelpers.tube(
                frontFork,
                i9 * 3.85F,
                pitbike.handlebarOffsetY - 0.1F,
                pitbike.handlebarOffsetZ - 0.45F,
                i9 * (pitbike.handlebarHalfWidth + 1.15F),
                pitbike.handlebarOffsetY + 0.06F,
                pitbike.handlebarOffsetZ + 0.3F,
                0.4F,
                0.4F,
                8,
                -15263200,
                true
            );
            VehicleGeometryHelpers.tube(
                frontFork,
                i9 * 3.95F,
                pitbike.handlebarOffsetY - 0.08F,
                pitbike.handlebarOffsetZ - 0.85F,
                i9 * (pitbike.handlebarHalfWidth + 0.8F),
                pitbike.handlebarOffsetY - 0.02F,
                pitbike.handlebarOffsetZ - 0.55F,
                0.13F,
                0.11F,
                4,
                -6905160,
                true
            );
            VehicleGeometryHelpers.box(
                frontFork,
                i9 * 4.0F,
                pitbike.handlebarOffsetY - 0.55F,
                pitbike.handlebarOffsetZ - 1.32F,
                i9 * (pitbike.handlebarHalfWidth + 1.25F),
                pitbike.handlebarOffsetY + 0.45F,
                pitbike.handlebarOffsetZ - 0.92F,
                VehicleGeometryHelpers.count362
            );
        }

        VehicleGeometryHelpers.tube(frontFork, -1.88F, -2.55F, 0.24F, 1.88F, -2.55F, 0.24F, 0.48F, 0.48F, 8, -13354426, true);
        VehicleGeometryHelpers.tube(kickstand, 0.0F, 0.0F, 0.0F, 1.65F, 5.1F, 1.0F, 0.24F, 0.22F, 6, -15263200, true);
        VehicleGeometryHelpers.box(kickstand, 1.25F, 4.8F, 0.6F, 2.15F, 5.25F, 1.55F, -15263200);
        CosmeticMesh icon = VehicleGeometryHelpers.newVehicleMesh();
        icon.add(body);
        icon.add(transformMesh(rearWheel, 0.0F, -pitbike.rearWheelRadius, pitbike.rearAxleZ, 0.0F));
        icon.add(transformMesh(frontFork, 0.0F, pivotY, pivotZ, 11.0F));
        CosmeticMesh frontWheelInIcon = VehicleGeometryHelpers.newVehicleMesh();
        frontWheelInIcon.push().translate(0.0F, pivotY, pivotZ).rotateYDegrees(11.0F).translate(0.0F, frontWheelOffsetY, frontWheelOffsetZ);
        appendTransformedVertices(frontWheel, frontWheelInIcon);
        frontWheelInIcon.pop();
        icon.add(frontWheelInIcon);
        icon.add(transformMesh(kickstand, 2.1F, -5.0F, 2.0F, 0.0F));
        return new VehicleModelFactory.Rig(pitbike, body, frontFork, kickstand, frontWheel, frontWheel, rearWheel, rearWheel, icon);
    }

    private static VehicleModelFactory.Rig buildGelik() {
        VehicleModelFactory.Type gelik = VehicleModelFactory.Type.GELIK;
        VehicleGeometryHelpers.paint(VehicleMaterialAtlas.Paint.OBSIDIAN);
        CosmeticMesh body = VehicleGeometryHelpers.newVehicleMesh();
        CosmeticMesh leftWheel = VehicleGeometryHelpers.carWheel(gelik.frontWheelRadius, 5.2F, VehicleGeometryHelpers.WheelStyle.AMG_CROSS, -2546898, 1);
        CosmeticMesh rightWheel = VehicleGeometryHelpers.carWheel(gelik.frontWheelRadius, 5.2F, VehicleGeometryHelpers.WheelStyle.AMG_CROSS, -2546898, -1);
        VehicleGeometryHelpers.Section[] hullSections = new VehicleGeometryHelpers.Section[]{
            VehicleGeometryHelpers.Section.of(
                -36.6F,
                1.4F,
                new float[]{0.0F, 13.4F, 14.4F, 14.6F, 14.0F, 12.6F, 0.0F},
                new float[]{-4.8F, -5.0F, -7.6F, -14.2F, -18.2F, -19.0F, -19.2F},
                new int[]{
                    -15263200,
                    -15263200,
                    VehicleGeometryHelpers.count362,
                    VehicleGeometryHelpers.count361,
                    VehicleGeometryHelpers.count361,
                    VehicleGeometryHelpers.count359,
                    VehicleGeometryHelpers.count360
                }
            ),
            VehicleGeometryHelpers.Section.of(
                -33.5F,
                0.5F,
                new float[]{0.0F, 14.8F, 15.5F, 15.6F, 15.3F, 14.0F, 0.0F},
                new float[]{-4.4F, -4.6F, -7.8F, -14.8F, -18.7F, -19.4F, -19.6F},
                new int[]{
                    VehicleGeometryHelpers.count363,
                    VehicleGeometryHelpers.count363,
                    VehicleGeometryHelpers.count362,
                    VehicleGeometryHelpers.count361,
                    VehicleGeometryHelpers.count361,
                    VehicleGeometryHelpers.count359,
                    VehicleGeometryHelpers.count360
                }
            ),
            VehicleGeometryHelpers.Section.of(
                -14.0F,
                0.0F,
                new float[]{0.0F, 14.8F, 15.6F, 15.7F, 15.4F, 14.2F, 0.0F},
                new float[]{-4.4F, -4.6F, -7.8F, -15.0F, -18.9F, -19.6F, -19.75F},
                new int[]{
                    VehicleGeometryHelpers.count363,
                    VehicleGeometryHelpers.count363,
                    VehicleGeometryHelpers.count362,
                    VehicleGeometryHelpers.count361,
                    VehicleGeometryHelpers.count361,
                    VehicleGeometryHelpers.count359,
                    VehicleGeometryHelpers.count360
                }
            ),
            VehicleGeometryHelpers.Section.of(
                31.0F,
                -0.3F,
                new float[]{0.0F, 14.7F, 15.5F, 15.6F, 15.3F, 14.1F, 0.0F},
                new float[]{-4.5F, -4.7F, -7.8F, -15.0F, -18.9F, -19.6F, -19.7F},
                new int[]{
                    VehicleGeometryHelpers.count363,
                    VehicleGeometryHelpers.count363,
                    VehicleGeometryHelpers.count362,
                    VehicleGeometryHelpers.count361,
                    VehicleGeometryHelpers.count361,
                    VehicleGeometryHelpers.count359,
                    VehicleGeometryHelpers.count360
                }
            ),
            VehicleGeometryHelpers.Section.of(
                33.8F,
                -1.1F,
                new float[]{0.0F, 13.8F, 14.6F, 14.8F, 14.3F, 13.1F, 0.0F},
                new float[]{-4.8F, -5.0F, -7.8F, -14.8F, -18.6F, -19.3F, -19.4F},
                new int[]{
                    VehicleGeometryHelpers.count363,
                    VehicleGeometryHelpers.count363,
                    VehicleGeometryHelpers.count362,
                    VehicleGeometryHelpers.count361,
                    VehicleGeometryHelpers.count361,
                    VehicleGeometryHelpers.count359,
                    VehicleGeometryHelpers.count360
                }
            )
        };
        VehicleGeometryHelpers.loftCarHull(
            body, hullSections, gelik.frontAxleZ, gelik.rearAxleZ, gelik.frontWheelRadius, gelik.rearWheelRadius, 0.85F, 0.9F, true, 0.8F
        );
        VehicleGeometryHelpers.wheelWellPair(body, gelik.halfTrackWidth, gelik.frontAxleZ, gelik.frontWheelRadius, 0.85F, 6.2F);
        VehicleGeometryHelpers.wheelWellPair(body, gelik.halfTrackWidth, gelik.rearAxleZ, gelik.rearWheelRadius, 0.85F, 6.2F);
        VehicleGeometryHelpers.taperedImpl(
            body,
            -34.2F,
            -20.25F,
            -19.1F,
            8.8F,
            10.4F,
            -13.8F,
            -20.6F,
            -19.4F,
            10.4F,
            11.8F,
            VehicleGeometryHelpers.count360,
            VehicleGeometryHelpers.count359,
            VehicleGeometryHelpers.count362
        );
        VehicleGeometryHelpers.Section[] roofSections = new VehicleGeometryHelpers.Section[]{
            VehicleGeometryHelpers.Section.of(
                -11.2F,
                new float[]{0.0F, 13.6F, 12.6F, 0.0F},
                new float[]{-30.2F, -30.3F, -31.5F, -31.95F},
                new int[]{VehicleGeometryHelpers.count363, VehicleGeometryHelpers.count361, VehicleGeometryHelpers.count359, VehicleGeometryHelpers.count360}
            ),
            VehicleGeometryHelpers.Section.of(
                10.5F,
                new float[]{0.0F, 13.8F, 12.8F, 0.0F},
                new float[]{-30.2F, -30.3F, -31.65F, -32.1F},
                new int[]{VehicleGeometryHelpers.count363, VehicleGeometryHelpers.count361, VehicleGeometryHelpers.count359, VehicleGeometryHelpers.count360}
            ),
            VehicleGeometryHelpers.Section.of(
                32.5F,
                new float[]{0.0F, 13.7F, 12.7F, 0.0F},
                new float[]{-30.2F, -30.3F, -31.5F, -31.9F},
                new int[]{VehicleGeometryHelpers.count363, VehicleGeometryHelpers.count361, VehicleGeometryHelpers.count359, VehicleGeometryHelpers.count360}
            )
        };
        VehicleGeometryHelpers.loftSmoothSymmetric(body, VehicleGeometryHelpers.subdivide(roofSections, 2), true, true, 0.78F, VehicleMaterialAtlas.PAINT_UV);
        VehicleGeometryHelpers.pillarStripPair(body, 14.9F, -19.3F, -14.4F, -12.6F, 13.8F, -30.5F, -11.4F, -9.8F, 1.15F, VehicleGeometryHelpers.count361);

        for (int i : new int[]{1, -1}) {
            VehicleGeometryHelpers.box(body, i * 13.6F, -30.4F, 0.5F, i * 14.9F, -19.0F, 2.6F, VehicleGeometryHelpers.count362);
            VehicleGeometryHelpers.box(body, i * 13.6F, -30.4F, 16.5F, i * 14.9F, -19.0F, 18.6F, VehicleGeometryHelpers.count362);
            VehicleGeometryHelpers.box(body, i * 13.4F, -30.6F, 30.0F, i * 15.2F, -19.0F, 33.4F, VehicleGeometryHelpers.count361);
            VehicleGeometryHelpers.tube(body, i * 13.2F, -31.7F, -10.0F, i * 13.2F, -31.7F, 31.8F, 0.4F, 0.4F, 6, -15263200, true);

            for (float f : new float[]{-10.5F, 3.2F}) {
                VehicleGeometryHelpers.boxUV(
                    body, i * 15.3F, -17.8F, f - 0.6F, i * 16.2F, -17.0F, f + 0.6F, VehicleMaterialAtlas.METAL_UV, -9734518, -9734518, -15263200
                );
                VehicleGeometryHelpers.boxUV(
                    body, i * 15.3F, -11.4F, f - 0.6F, i * 16.2F, -10.6F, f + 0.6F, VehicleMaterialAtlas.METAL_UV, -9734518, -9734518, -15263200
                );
            }

            VehicleGeometryHelpers.box(body, i * 15.4F, -16.4F, -32.8F, i * 16.25F, -15.4F, 32.2F, -15263200);
            VehicleGeometryHelpers.boxUV(
                body, i * 14.8F, -5.6F, -14.2F, i * 17.4F, -4.3F, 13.0F, VehicleMaterialAtlas.METAL_UV, -9734518, -15263200, -15263200
            );
            VehicleGeometryHelpers.tube(body, i * 14.5F, -4.9F, 6.2F, i * 17.8F, -4.9F, 6.2F, 0.72F, 0.72F, 10, -9734518, true);
            VehicleGeometryHelpers.tube(body, i * 14.5F, -4.9F, 8.2F, i * 17.8F, -4.9F, 8.2F, 0.72F, 0.72F, 10, -9734518, true);
        }

        VehicleGeometryHelpers.doorHandles(body, 15.7F, -17.3F, -1.8F, 13.2F);
        VehicleGeometryHelpers.windowBeltTrim(body, 15.15F, -19.5F, -13.2F, 15.15F, -19.5F, 30.8F, -15263200);
        VehicleGeometryHelpers.panelSeams(body, 15.65F, -19.2F, -5.0F, new float[]{-12.8F, 1.4F, 15.6F}, 24.5F, -13.6F);
        VehicleGeometryHelpers.underbodyChassis(body, 12.2F, -4.4F, gelik.frontAxleZ, gelik.rearAxleZ, gelik.halfTrackWidth);
        VehicleGeometryHelpers.wipers(body, -19.8F, -14.2F, 11.2F);
        VehicleGeometryHelpers.glassPane(body, 12.9F, -30.3F, -11.2F, 14.0F, -19.6F, -14.2F, -1.0F);
        VehicleGeometryHelpers.glassPane(body, 12.6F, -29.8F, 33.4F, 13.1F, -20.2F, 33.6F, 1.0F);
        VehicleGeometryHelpers.glassSidePair(body, 13.8F, -30.0F, -10.5F, 13.8F, -30.0F, 30.4F, 15.0F, -19.5F, 30.4F, 15.0F, -19.5F, -13.0F);
        VehicleGeometryHelpers.grilleBox(body, -9.2F, -18.2F, -36.8F, 9.2F, -10.6F, -35.6F);
        VehicleGeometryHelpers.box(body, -9.6F, -18.5F, -36.9F, 9.6F, -18.0F, -36.0F, -9734518);
        VehicleGeometryHelpers.box(body, -9.6F, -10.8F, -36.9F, 9.6F, -10.3F, -36.0F, -9734518);

        for (int i2 = -6; i2 <= 6; i2++) {
            float obj = i2 * 1.36F;
            VehicleGeometryHelpers.boxUV(
                body, obj - 0.24F, -17.9F, -37.05F, obj + 0.24F, -11.0F, -36.4F, VehicleMaterialAtlas.METAL_UV, -9734518, -9734518, -15263200
            );
        }

        VehicleGeometryHelpers.threePointStar(body, -14.4F, -37.14F, 2.55F);

        for (int i3 : new int[]{1, -1}) {
            VehicleGeometryHelpers.box(body, i3 * 9.6F, -18.1F, -36.25F, i3 * 14.9F, -11.3F, -34.6F, -16382198);
            VehicleGeometryHelpers.box(body, i3 * 12.2F, -20.65F, -32.2F, i3 * 13.8F, -19.3F, -28.0F, -15263200);
        }

        VehicleGeometryHelpers.roundHeadlightUnit(body, 12.25F, -14.7F, -36.32F, 2.65F);
        VehicleGeometryHelpers.glowTubePair(body, 12.45F, -20.15F, -32.25F, 13.55F, -20.15F, -32.25F, 0.24F, -19928);
        VehicleGeometryHelpers.box(body, -16.6F, -10.0F, -38.1F, 16.6F, -4.4F, -34.2F, VehicleGeometryHelpers.count361, -15263200, VehicleGeometryHelpers.count363);
        VehicleGeometryHelpers.boxUV(body, -10.2F, -4.6F, -37.8F, 10.2F, -3.7F, -33.2F, VehicleMaterialAtlas.METAL_UV, -9734518, -13946821, -15263200);
        VehicleGeometryHelpers.grilleBox(body, -7.2F, -8.9F, -38.3F, 7.2F, -5.2F, -37.6F);

        for (int i4 : new int[]{1, -1}) {
            VehicleGeometryHelpers.grilleBox(body, i4 * 8.6F, -8.8F, -38.3F, i4 * 14.8F, -5.3F, -37.6F);
            VehicleGeometryHelpers.tube(body, i4 * 7.0F, -10.0F, -38.55F, i4 * 7.0F, -16.6F, -38.55F, 0.42F, 0.4F, 6, -15263200, true);
        }

        VehicleGeometryHelpers.tube(body, -7.4F, -16.4F, -38.55F, 7.4F, -16.4F, -38.55F, 0.4F, 0.4F, 6, -15263200, true);
        VehicleGeometryHelpers.tube(body, -7.4F, -12.6F, -38.55F, 7.4F, -12.6F, -38.55F, 0.36F, 0.36F, 6, -15263200, true);
        VehicleGeometryHelpers.licensePlate(body, -7.0F, -38.4F, 4.3F, 1.15F, -1.0F);
        VehicleGeometryHelpers.wheelArchPair(
            body, gelik.halfTrackWidth, gelik.frontAxleZ, gelik.frontWheelRadius, 0.85F, 1.65F, 2.8F, true, VehicleGeometryHelpers.count361
        );
        VehicleGeometryHelpers.wheelArchPair(
            body, gelik.halfTrackWidth, gelik.rearAxleZ, gelik.rearWheelRadius, 0.85F, 1.65F, 2.8F, true, VehicleGeometryHelpers.count361
        );
        VehicleGeometryHelpers.mirrors(body, 14.6F, -21.0F, -11.8F, 2.9F, VehicleGeometryHelpers.count361);
        VehicleGeometryHelpers.box(body, -16.6F, -10.0F, 32.0F, 16.6F, -4.5F, 35.4F, VehicleGeometryHelpers.count361, -15263200, VehicleGeometryHelpers.count363);
        VehicleGeometryHelpers.licensePlate(body, -7.3F, 35.6F, 4.3F, 1.15F, 1.0F);
        VehicleGeometryHelpers.tube(body, 0.0F, -19.0F, 33.3F, 0.0F, -19.0F, 38.6F, 7.5F, 7.3F, 24, VehicleGeometryHelpers.count361, true);
        VehicleGeometryHelpers.tube(body, 0.0F, -19.0F, 34.1F, 0.0F, -19.0F, 38.0F, 7.85F, 7.85F, 24, -9734518, false);
        VehicleGeometryHelpers.tube(body, 0.0F, -19.0F, 38.55F, 0.0F, -19.0F, 38.88F, 2.1F, 2.1F, 14, -9734518, true);
        VehicleGeometryHelpers.tube(body, 0.0F, -19.0F, 38.88F, 0.0F, -20.6F, 38.88F, 0.16F, 0.08F, 4, -6905160, false);
        VehicleGeometryHelpers.tube(body, 0.0F, -19.0F, 38.88F, 1.38F, -18.2F, 38.88F, 0.16F, 0.08F, 4, -6905160, false);
        VehicleGeometryHelpers.tube(body, 0.0F, -19.0F, 38.88F, -1.38F, -18.2F, 38.88F, 0.16F, 0.08F, 4, -6905160, false);
        body.glow();
        VehicleGeometryHelpers.box(body, -3.2F, -31.1F, 33.0F, 3.2F, -30.55F, 33.6F, -58585);
        body.solid();
        VehicleGeometryHelpers.glowPair(body, 10.0F, 14.9F, -13.0F, -11.3F, 34.02F, 1.0F, -58585);
        VehicleGeometryHelpers.glowPair(body, 10.8F, 14.1F, -11.2F, -10.65F, 34.02F, 1.0F, -525569);
        CosmeticMesh icon = assembleSharedWheelIcon(gelik, body, leftWheel, rightWheel);
        return new VehicleModelFactory.Rig(gelik, body, null, null, leftWheel, rightWheel, leftWheel, rightWheel, icon);
    }

    private static VehicleModelFactory.Rig buildBmw() {
        VehicleModelFactory.Type bmw = VehicleModelFactory.Type.BMW;
        VehicleGeometryHelpers.paint(VehicleMaterialAtlas.Paint.BLUE);
        CosmeticMesh body = VehicleGeometryHelpers.newVehicleMesh();
        CosmeticMesh leftWheel = VehicleGeometryHelpers.carWheel(bmw.frontWheelRadius, 4.6F, VehicleGeometryHelpers.WheelStyle.BMW_Y, -2546898, 1);
        CosmeticMesh rightWheel = VehicleGeometryHelpers.carWheel(bmw.frontWheelRadius, 4.6F, VehicleGeometryHelpers.WheelStyle.BMW_Y, -2546898, -1);
        VehicleGeometryHelpers.Section[] hullSections = new VehicleGeometryHelpers.Section[]{
            loftSection(
                -38.3F, 3.2F, new float[]{0.0F, 9.8F, 12.0F, 13.0F, 12.4F, 10.6F, 0.0F}, new float[]{-2.4F, -2.5F, -4.6F, -7.6F, -10.3F, -11.1F, -11.4F}
            ),
            loftSection(
                -33.5F, 1.6F, new float[]{0.0F, 13.6F, 14.6F, 15.0F, 14.5F, 12.6F, 0.0F}, new float[]{-2.5F, -2.7F, -5.4F, -9.4F, -12.0F, -12.6F, -12.9F}
            ),
            loftSection(
                -24.7F, 0.3F, new float[]{0.0F, 14.1F, 14.9F, 15.2F, 14.6F, 12.9F, 0.0F}, new float[]{-2.6F, -2.9F, -6.0F, -11.5F, -12.7F, -13.2F, -13.6F}
            ),
            loftSection(
                -13.0F, 0.0F, new float[]{0.0F, 14.2F, 14.8F, 15.0F, 14.5F, 13.4F, 0.0F}, new float[]{-2.6F, -2.9F, -6.2F, -10.0F, -14.2F, -14.9F, -15.1F}
            ),
            loftSection(
                4.0F, 0.0F, new float[]{0.0F, 14.3F, 14.9F, 15.1F, 14.6F, 13.6F, 0.0F}, new float[]{-2.6F, -2.9F, -6.4F, -10.2F, -14.7F, -15.3F, -15.4F}
            ),
            loftSection(
                21.0F, -0.3F, new float[]{0.0F, 14.6F, 15.5F, 15.9F, 15.3F, 13.4F, 0.0F}, new float[]{-2.7F, -3.0F, -6.6F, -11.7F, -15.3F, -15.9F, -16.1F}
            ),
            loftSection(
                33.5F, -1.4F, new float[]{0.0F, 13.8F, 14.8F, 15.2F, 14.6F, 12.6F, 0.0F}, new float[]{-3.4F, -3.8F, -6.8F, -10.8F, -15.5F, -16.2F, -16.5F}
            ),
            loftSection(
                38.4F, -2.4F, new float[]{0.0F, 11.6F, 13.0F, 13.6F, 13.1F, 11.2F, 0.0F}, new float[]{-4.2F, -4.5F, -6.9F, -10.2F, -14.6F, -15.7F, -16.0F}
            )
        };
        VehicleGeometryHelpers.loftCarHull(
            body, hullSections, bmw.frontAxleZ, bmw.rearAxleZ, bmw.frontWheelRadius, bmw.rearWheelRadius, 0.6F, 0.4F, false, 0.76F
        );
        VehicleGeometryHelpers.wheelWellPair(body, bmw.halfTrackWidth, bmw.frontAxleZ, bmw.frontWheelRadius, 0.6F, 5.5F);
        VehicleGeometryHelpers.wheelWellPair(body, bmw.halfTrackWidth, bmw.rearAxleZ, bmw.rearWheelRadius, 0.6F, 5.5F);
        float[][] hoodProfile = new float[][]{
            {-34.5F, -12.62F, 4.7F}, {-29.6F, -13.44F, 5.4F}, {-24.7F, -13.88F, 6.0F}, {-18.8F, -14.63F, 6.8F}, {-13.0F, -15.34F, 7.6F}
        };

        for (int i = 0; i < hoodProfile.length - 1; i++) {
            VehicleGeometryHelpers.taperedBodyUV(
                body,
                hoodProfile[i][0],
                hoodProfile[i][1],
                hoodProfile[i][1] + 0.9F,
                hoodProfile[i][2],
                hoodProfile[i][2] + 1.5F,
                hoodProfile[i + 1][0],
                hoodProfile[i + 1][1],
                hoodProfile[i + 1][1] + 0.9F,
                hoodProfile[i + 1][2],
                hoodProfile[i + 1][2] + 1.5F,
                VehicleMaterialAtlas.PAINT_UV,
                VehicleGeometryHelpers.count360,
                VehicleGeometryHelpers.count359,
                VehicleGeometryHelpers.count362
            );
        }

        VehicleGeometryHelpers.canopy(
            body,
            new VehicleGeometryHelpers.Cabin[]{
                new VehicleGeometryHelpers.Cabin(-12.4F, 13.3F, -14.8F, 13.0F, -14.9F, -15.3F),
                new VehicleGeometryHelpers.Cabin(1.0F, 13.8F, -15.2F, 10.6F, -20.6F, -21.5F),
                new VehicleGeometryHelpers.Cabin(9.0F, 13.9F, -15.4F, 10.8F, -21.2F, -22.3F),
                new VehicleGeometryHelpers.Cabin(19.5F, 13.7F, -15.7F, 10.4F, -20.5F, -21.5F),
                new VehicleGeometryHelpers.Cabin(33.2F, 12.4F, -16.2F, 11.6F, -16.3F, -16.8F)
            },
            1,
            3,
            true,
            false,
            9.6F,
            0.8F,
            -13354426,
            VehicleMaterialAtlas.CARBON_UV
        );
        VehicleGeometryHelpers.taperedImpl(body, 20.5F, -22.2F, -21.2F, 0.16F, 0.42F, 23.6F, -22.7F, -20.7F, 0.14F, 0.36F, -15263200, -15263200, -16382198);
        VehicleGeometryHelpers.wipers(body, -15.0F, -12.0F, 10.4F);
        VehicleGeometryHelpers.doorHandles(body, 14.75F, -13.3F, 5.6F, Float.NaN);
        VehicleGeometryHelpers.windowBeltTrim(body, 13.9F, -15.0F, -11.4F, 13.8F, -15.8F, 20.0F, -15263200);
        VehicleGeometryHelpers.panelSeams(body, 14.95F, -14.6F, -3.6F, new float[]{-12.2F, 9.2F}, 27.5F, -13.6F);
        VehicleGeometryHelpers.underbodyChassis(body, 11.6F, -2.6F, bmw.frontAxleZ, bmw.rearAxleZ, bmw.halfTrackWidth);
        VehicleGeometryHelpers.mirrors(body, 13.6F, -15.8F, -8.6F, 2.5F, VehicleGeometryHelpers.count361);

        for (int i2 : new int[]{1, -1}) {
            VehicleGeometryHelpers.boxUV(
                body, i2 * 14.0F, -3.5F, -17.4F, i2 * 15.7F, -2.4F, 14.2F, VehicleMaterialAtlas.CARBON_UV, -13354426, -13354426, -15263200
            );
            VehicleGeometryHelpers.box(body, i2 * 14.9F, -10.9F, -17.2F, i2 * 15.32F, -7.4F, -15.9F, -16382198);
            VehicleGeometryHelpers.box(body, i2 * 15.0F, -9.5F, -17.3F, i2 * 15.42F, -9.0F, -15.4F, VehicleGeometryHelpers.count359);
        }

        float frontZ = -38.3F;

        for (int i3 : new int[]{1, -1}) {
            float[][] obj = new float[][]{
                {i3 * 0.5F, -11.25F, frontZ - 0.5F},
                {i3 * 5.1F, -10.9F, frontZ - 0.3F},
                {i3 * 3.9F, -3.1F, frontZ - 0.3F},
                {i3 * 1.0F, -3.1F, frontZ - 0.5F}
            };
            float[][] floats = new float[][]{
                {i3 * 0.5F, -11.25F, frontZ + 1.6F},
                {i3 * 5.1F, -10.9F, frontZ + 1.6F},
                {i3 * 3.9F, -3.1F, frontZ + 1.6F},
                {i3 * 1.0F, -3.1F, frontZ + 1.6F}
            };
            VehicleGeometryHelpers.hexUV(body, obj, floats, VehicleMaterialAtlas.GRILLE_UV, -15263200, -15263200, -16382198, -13617858, -16382198);

            for (int i4 = 0; i4 < 8; i4++) {
                float obj2 = -10.4F + i4 * 0.94F;
                float f = (obj2 + 11.25F) / 8.15F;
                float f2 = 0.65F + 0.45F * f;
                float f3 = 4.95F - 1.15F * f;
                VehicleGeometryHelpers.boxUV(
                    body,
                    i3 * f2,
                    obj2 - 0.14F,
                    frontZ - 0.62F,
                    i3 * f3,
                    obj2 + 0.14F,
                    frontZ - 0.2F,
                    VehicleMaterialAtlas.METAL_UV,
                    -12828083,
                    -14012616,
                    -16382198
                );
            }

            emitSideQuad(body, i3, 6.3F, frontZ + 0.35F, 13.3F, frontZ + 3.0F, -7.5F, -3.2F, -1, VehicleMaterialAtlas.GRILLE_UV, -13881288, false);
            emitSideQuad(
                body, i3, 6.6F, frontZ + 0.2F, 13.0F, frontZ + 2.65F, -5.6F, -5.15F, -1, VehicleMaterialAtlas.PAINT_UV, VehicleGeometryHelpers.count360, false
            );
        }

        VehicleGeometryHelpers.licensePlate(body, -5.6F, frontZ - 0.75F, 3.9F, 0.9F, -1.0F);
        VehicleGeometryHelpers.taperedBodyUV(
            body,
            frontZ - 0.6F,
            -2.95F,
            -2.1F,
            9.4F,
            10.0F,
            frontZ + 5.0F,
            -3.05F,
            -2.1F,
            14.2F,
            14.4F,
            VehicleMaterialAtlas.CARBON_UV,
            -13354426,
            -13354426,
            -15263200
        );
        VehicleGeometryHelpers.headlightCavityPair(body, 6.1F, 13.6F, -11.0F, -11.5F, -9.0F, -9.5F, frontZ + 0.25F, frontZ + 3.2F, 2.0F);

        for (float f4 : new float[]{6.9F, 10.1F}) {
            float obj3 = frontZ + 0.12F + (f4 - 6.1F) * 0.39F;
            VehicleGeometryHelpers.glowTubePair(body, f4, -9.35F, obj3, f4 + 2.3F, -9.5F, obj3 + 0.9F, 0.2F, -525569);
            VehicleGeometryHelpers.glowTubePair(body, f4, -9.35F, obj3, f4 + 0.35F, -10.7F, obj3 + 0.14F, 0.18F, -525569);
            VehicleGeometryHelpers.projectorEyePair(body, f4 + 1.5F, -10.25F, obj3 + 0.75F, 0.62F, -1.0F);
        }

        VehicleGeometryHelpers.headlightGlassPair(body, 6.05F, 13.65F, -11.05F, -11.55F, -8.95F, -9.45F, frontZ + 0.08F, frontZ + 3.05F);
        VehicleGeometryHelpers.tube(body, 0.0F, -11.9F, frontZ + 0.55F, 0.0F, -11.6F, frontZ + 0.2F, 0.95F, 0.95F, 14, -9734518, true);
        VehicleGeometryHelpers.taperedBodyUV(
            body, 35.9F, -16.45F, -16.0F, 11.7F, 12.0F, 38.2F, -17.0F, -16.0F, 11.0F, 11.4F, VehicleMaterialAtlas.CARBON_UV, -13354426, -13354426, -15263200
        );

        for (int i6 : new int[]{1, -1}) {
            emitSideQuad(body, i6, 5.0F, 38.600002F, 12.9F, 36.300003F, -14.0F, -12.5F, 1, VehicleMaterialAtlas.WHITE_UV, -16382198, false);
            emitSideQuad(body, i6, 12.9F, 36.300003F, 14.5F, 33.2F, -14.1F, -12.7F, 1, VehicleMaterialAtlas.WHITE_UV, -16382198, false);
            emitSideQuad(body, i6, 5.4F, 38.72F, 12.9F, 36.45F, -13.75F, -13.3F, 1, VehicleMaterialAtlas.WHITE_UV, -58585, true);
            emitSideQuad(body, i6, 12.9F, 36.45F, 14.62F, 33.4F, -13.85F, -12.9F, 1, VehicleMaterialAtlas.WHITE_UV, -58585, true);
            emitSideQuad(body, i6, 9.6F, 37.5F, 12.9F, 36.45F, -13.3F, -12.75F, 1, VehicleMaterialAtlas.WHITE_UV, -58585, true);
            emitSideQuad(body, i6, 12.3F, 36.800003F, 13.4F, 35.5F, -8.6F, -6.4F, 1, VehicleMaterialAtlas.WHITE_UV, -5236704, false);
        }

        VehicleGeometryHelpers.tube(body, 0.0F, -14.4F, 38.15F, 0.0F, -14.4F, 38.600002F, 0.9F, 0.9F, 14, -9734518, true);
        VehicleGeometryHelpers.licensePlate(body, -10.4F, 38.5F, 4.3F, 1.1F, 1.0F);
        VehicleGeometryHelpers.taperedBodyUV(
            body, 35.4F, -6.7F, -3.6F, 12.2F, 12.0F, 38.7F, -6.5F, -3.5F, 9.6F, 9.4F, VehicleMaterialAtlas.CARBON_UV, -13354426, -13354426, -15263200
        );

        for (int i5 = -2; i5 <= 2; i5++) {
            VehicleGeometryHelpers.box(body, i5 * 1.9F - 0.2F, -6.3F, 37.800003F, i5 * 1.9F + 0.2F, -3.2F, 39.100002F, VehicleGeometryHelpers.count364);
        }

        for (int i7 : new int[]{1, -1}) {
            VehicleGeometryHelpers.hollowExhaustZ(body, i7 * 6.3F, -4.9F, 36.600002F, 39.350002F, 0.85F, 10);
            VehicleGeometryHelpers.hollowExhaustZ(body, i7 * 8.4F, -4.9F, 36.600002F, 39.350002F, 0.85F, 10);
        }

        CosmeticMesh icon = assembleSharedWheelIcon(bmw, body, leftWheel, rightWheel);
        return new VehicleModelFactory.Rig(bmw, body, null, null, leftWheel, rightWheel, leftWheel, rightWheel, icon);
    }

    private static VehicleModelFactory.Rig buildMerc() {
        VehicleModelFactory.Type merc = VehicleModelFactory.Type.MERC;
        VehicleGeometryHelpers.paint(VehicleMaterialAtlas.Paint.SILVER);
        CosmeticMesh body = VehicleGeometryHelpers.newVehicleMesh();
        CosmeticMesh frontLeft = VehicleGeometryHelpers.carWheel(merc.frontWheelRadius, 4.4F, VehicleGeometryHelpers.WheelStyle.AMG_TURBINE, -2546898, 1);
        CosmeticMesh frontRight = VehicleGeometryHelpers.carWheel(merc.frontWheelRadius, 4.4F, VehicleGeometryHelpers.WheelStyle.AMG_TURBINE, -2546898, -1);
        CosmeticMesh rearLeft = VehicleGeometryHelpers.carWheel(merc.rearWheelRadius, 4.9F, VehicleGeometryHelpers.WheelStyle.AMG_TURBINE, -2546898, 1);
        CosmeticMesh rearRight = VehicleGeometryHelpers.carWheel(merc.rearWheelRadius, 4.9F, VehicleGeometryHelpers.WheelStyle.AMG_TURBINE, -2546898, -1);
        float frontZ = -36.35F;
        VehicleGeometryHelpers.Section[] hullSections = new VehicleGeometryHelpers.Section[]{
            loftSection(frontZ, 3.4F, new float[]{0.0F, 9.6F, 11.8F, 12.8F, 12.0F, 9.8F, 0.0F}, new float[]{-2.3F, -2.4F, -4.4F, -7.0F, -9.2F, -9.9F, -10.2F}),
            loftSection(
                -31.5F, 1.6F, new float[]{0.0F, 13.4F, 14.6F, 15.0F, 14.4F, 12.2F, 0.0F}, new float[]{-2.4F, -2.6F, -5.2F, -8.6F, -11.0F, -11.6F, -12.0F}
            ),
            loftSection(
                -22.25F, 0.3F, new float[]{0.0F, 14.2F, 15.1F, 15.4F, 14.7F, 12.6F, 0.0F}, new float[]{-2.5F, -2.8F, -5.8F, -11.3F, -12.5F, -13.0F, -13.4F}
            ),
            loftSection(
                -12.0F, 0.0F, new float[]{0.0F, 14.2F, 14.9F, 15.1F, 14.5F, 12.9F, 0.0F}, new float[]{-2.5F, -2.8F, -6.0F, -9.8F, -13.4F, -14.0F, -14.3F}
            ),
            loftSection(
                0.0F, 0.0F, new float[]{0.0F, 14.3F, 15.0F, 15.2F, 14.6F, 13.3F, 0.0F}, new float[]{-2.5F, -2.8F, -6.2F, -10.0F, -14.0F, -14.6F, -14.8F}
            ),
            loftSection(
                10.0F, 0.0F, new float[]{0.0F, 14.5F, 15.3F, 15.6F, 15.0F, 13.4F, 0.0F}, new float[]{-2.5F, -2.8F, -6.3F, -10.4F, -14.4F, -15.0F, -15.1F}
            ),
            loftSection(
                19.85F, -0.3F, new float[]{0.0F, 14.8F, 15.7F, 16.0F, 15.4F, 13.2F, 0.0F}, new float[]{-2.6F, -2.9F, -6.5F, -11.7F, -14.6F, -15.3F, -15.5F}
            ),
            loftSection(
                30.5F, -1.2F, new float[]{0.0F, 14.0F, 15.0F, 15.4F, 14.6F, 12.2F, 0.0F}, new float[]{-3.2F, -3.6F, -6.6F, -10.2F, -13.6F, -14.6F, -15.0F}
            ),
            loftSection(
                36.35F, -3.0F, new float[]{0.0F, 11.2F, 12.8F, 13.4F, 12.6F, 10.2F, 0.0F}, new float[]{-4.2F, -4.5F, -6.8F, -9.4F, -11.8F, -12.6F, -13.0F}
            )
        };
        VehicleGeometryHelpers.loftCarHull(
            body, hullSections, merc.frontAxleZ, merc.rearAxleZ, merc.frontWheelRadius, merc.rearWheelRadius, 0.6F, 0.5F, false, 0.76F
        );
        VehicleGeometryHelpers.wheelWellPair(body, merc.halfTrackWidth, merc.frontAxleZ, merc.frontWheelRadius, 0.6F, 5.5F);
        VehicleGeometryHelpers.wheelWellPair(body, merc.halfTrackWidth, merc.rearAxleZ, merc.rearWheelRadius, 0.6F, 5.5F);
        float[][] hoodProfile = new float[][]{
            {-33.0F, -11.15F, 3.5F, 4.9F},
            {-30.0F, -12.32F, 3.4F, 5.1F},
            {-26.0F, -13.0F, 3.35F, 5.3F},
            {-22.25F, -13.54F, 3.3F, 5.45F},
            {-17.0F, -14.08F, 3.25F, 5.65F},
            {-12.0F, -14.48F, 3.2F, 5.85F},
            {-6.4F, -14.75F, 3.2F, 6.0F}
        };

        for (int i : new int[]{1, -1}) {
            for (int i2 = 0; i2 < hoodProfile.length - 1; i2++) {
                float[] obj = hoodProfile[i2];
                float[] floats = hoodProfile[i2 + 1];
                VehicleGeometryHelpers.hexUV(
                    body,
                    new float[][]{
                        {i * obj[2], obj[1], obj[0]},
                        {i * obj[3], obj[1], obj[0]},
                        {i * (obj[3] + 0.7F), obj[1] + 0.8F, obj[0]},
                        {i * (obj[2] - 0.7F), obj[1] + 0.8F, obj[0]}
                    },
                    new float[][]{
                        {i * floats[2], floats[1], floats[0]},
                        {i * floats[3], floats[1], floats[0]},
                        {i * (floats[3] + 0.7F), floats[1] + 0.8F, floats[0]},
                        {i * (floats[2] - 0.7F), floats[1] + 0.8F, floats[0]}
                    },
                    VehicleMaterialAtlas.PAINT_UV,
                    VehicleGeometryHelpers.count360,
                    VehicleGeometryHelpers.count359,
                    VehicleGeometryHelpers.count362,
                    VehicleGeometryHelpers.count359,
                    VehicleGeometryHelpers.count359
                );
            }
        }

        VehicleGeometryHelpers.canopy(
            body,
            new VehicleGeometryHelpers.Cabin[]{
                new VehicleGeometryHelpers.Cabin(-5.5F, 13.2F, -14.6F, 12.9F, -14.7F, -15.1F),
                new VehicleGeometryHelpers.Cabin(4.6F, 13.4F, -14.9F, 10.2F, -19.3F, -20.0F),
                new VehicleGeometryHelpers.Cabin(10.0F, 13.4F, -15.0F, 10.3F, -19.9F, -20.6F),
                new VehicleGeometryHelpers.Cabin(16.0F, 13.3F, -15.1F, 10.0F, -19.3F, -20.0F),
                new VehicleGeometryHelpers.Cabin(24.0F, 12.7F, -15.15F, 10.2F, -17.3F, -17.9F),
                new VehicleGeometryHelpers.Cabin(31.6F, 11.4F, -15.0F, 10.6F, -15.1F, -15.5F)
            },
            1,
            3,
            true,
            false,
            13.4F,
            0.7F,
            VehicleGeometryHelpers.count360,
            VehicleMaterialAtlas.PAINT_UV
        );
        VehicleGeometryHelpers.wipers(body, -14.9F, -5.0F, 10.2F);
        VehicleGeometryHelpers.doorHandles(body, 14.9F, -13.0F, 8.4F, Float.NaN);
        VehicleGeometryHelpers.windowBeltTrim(body, 13.3F, -14.7F, -4.6F, 13.2F, -15.2F, 17.2F, -9734518);
        VehicleGeometryHelpers.panelSeams(body, 15.1F, -14.2F, -3.6F, new float[]{-4.8F, 12.8F}, 25.6F, -13.0F);
        VehicleGeometryHelpers.underbodyChassis(body, 11.6F, -2.5F, merc.frontAxleZ, merc.rearAxleZ, merc.halfTrackWidth);
        VehicleGeometryHelpers.mirrors(body, 13.2F, -15.4F, -1.6F, 2.4F, VehicleGeometryHelpers.count361);

        for (int i5 : new int[]{1, -1}) {
            VehicleGeometryHelpers.boxUV(
                body, i5 * 14.0F, -3.4F, -15.4F, i5 * 15.6F, -2.3F, 13.2F, VehicleMaterialAtlas.CARBON_UV, -13354426, -13354426, -15263200
            );
            VehicleGeometryHelpers.box(body, i5 * 14.8F, -10.6F, -15.2F, i5 * 15.3F, -8.6F, -11.0F, -16382198);
            VehicleGeometryHelpers.boxUV(
                body, i5 * 14.9F, -9.8F, -15.6F, i5 * 15.42F, -9.4F, -10.4F, VehicleMaterialAtlas.METAL_UV, -6905160, -6905160, -9734518
            );
        }

        for (int i6 : new int[]{1, -1}) {
            float[][] obj3 = new float[][]{
                {0.0F, -8.4F, frontZ - 0.4F}, {i6 * 6.0F, -8.2F, frontZ + 0.45F}, {i6 * 7.3F, -3.5F, frontZ + 0.75F}, {0.0F, -3.5F, frontZ - 0.4F}
            };
            float[][] floats2 = new float[][]{
                {0.0F, -8.4F, frontZ + 2.0F}, {i6 * 6.0F, -8.2F, frontZ + 2.0F}, {i6 * 7.3F, -3.5F, frontZ + 2.0F}, {0.0F, -3.5F, frontZ + 2.0F}
            };
            VehicleGeometryHelpers.hexUV(body, obj3, floats2, VehicleMaterialAtlas.GRILLE_UV, -15263200, -15263200, -16382198, -14276047, -16382198);
            VehicleGeometryHelpers.tube(body, 0.0F, -6.0F, frontZ - 0.55F, i6 * 6.5F, -6.0F, frontZ + 0.45F, 0.17F, 0.15F, 4, -6905160, false);
            emitSideQuad(body, i6, 8.2F, frontZ + 1.0F, 13.3F, frontZ + 3.5F, -6.6F, -3.4F, -1, VehicleMaterialAtlas.GRILLE_UV, -13881288, false);
            emitSideQuad(
                body, i6, 8.4F, frontZ + 0.85F, 13.1F, frontZ + 3.2F, -5.2F, -4.85F, -1, VehicleMaterialAtlas.PAINT_UV, VehicleGeometryHelpers.count360, false
            );
        }

        for (int i3 = -7; i3 <= 7; i3++) {
            float obj2 = i3 * 0.76F;
            float f = i3 * 0.95F;
            VehicleGeometryHelpers.tube(
                body,
                obj2,
                -8.15F,
                frontZ - 0.5F + Math.abs(obj2) * 0.14F,
                f,
                -3.75F,
                frontZ - 0.5F + Math.abs(f) * 0.16F,
                0.12F,
                0.12F,
                4,
                -6905160,
                false
            );
        }

        VehicleGeometryHelpers.threePointStar(body, -6.0F, frontZ - 0.7F, 1.5F);
        VehicleGeometryHelpers.taperedBodyUV(
            body,
            frontZ - 0.5F,
            -2.9F,
            -2.1F,
            9.2F,
            9.8F,
            frontZ + 5.2F,
            -3.0F,
            -2.1F,
            14.0F,
            14.2F,
            VehicleMaterialAtlas.CARBON_UV,
            -13354426,
            -13354426,
            -15263200
        );
        VehicleGeometryHelpers.headlightCavityPair(body, 7.8F, 13.4F, -10.0F, -11.3F, -7.9F, -8.9F, frontZ + 1.15F, frontZ + 3.95F, 2.0F);
        VehicleGeometryHelpers.glowTubePair(body, 8.0F, -9.75F, frontZ + 1.05F, 13.2F, -11.05F, frontZ + 3.75F, 0.2F, -525569);
        VehicleGeometryHelpers.projectorEyePair(body, 9.6F, -8.95F, frontZ + 1.75F, 0.66F, -1.0F);
        VehicleGeometryHelpers.projectorEyePair(body, 11.7F, -9.5F, frontZ + 2.85F, 0.62F, -1.0F);
        VehicleGeometryHelpers.headlightGlassPair(body, 7.75F, 13.45F, -10.05F, -11.35F, -7.85F, -8.85F, frontZ + 0.98F, frontZ + 3.8F);

        for (int i7 : new int[]{1, -1}) {
            emitSideQuad(body, i7, 4.6F, 36.149998F, 12.7F, 33.8F, -11.6F, -10.4F, 1, VehicleMaterialAtlas.WHITE_UV, -16382198, false);
            emitSideQuad(body, i7, 12.7F, 33.8F, 14.2F, 30.949999F, -11.8F, -10.6F, 1, VehicleMaterialAtlas.WHITE_UV, -16382198, false);
            emitSideQuad(body, i7, 5.0F, 36.269997F, 12.7F, 33.949997F, -11.4F, -10.8F, 1, VehicleMaterialAtlas.WHITE_UV, -58585, true);
            emitSideQuad(body, i7, 12.7F, 33.949997F, 14.3F, 31.149998F, -11.6F, -11.0F, 1, VehicleMaterialAtlas.WHITE_UV, -58585, true);
            emitSideQuad(body, i7, 11.4F, 34.05F, 12.6F, 33.149998F, -8.4F, -6.6F, 1, VehicleMaterialAtlas.WHITE_UV, -5236704, false);
        }

        VehicleGeometryHelpers.threePointStar(body, -11.0F, 36.449997F, 1.15F);
        VehicleGeometryHelpers.licensePlate(body, -8.0F, 36.25F, 4.0F, 0.95F, 1.0F);
        VehicleGeometryHelpers.taperedBodyUV(
            body, 32.949997F, -6.3F, -3.9F, 12.4F, 12.2F, 36.6F, -6.1F, -3.8F, 9.4F, 9.2F, VehicleMaterialAtlas.CARBON_UV, -13354426, -13354426, -15263200
        );

        for (int i4 = -1; i4 <= 1; i4++) {
            VehicleGeometryHelpers.box(body, i4 * 1.7F - 0.2F, -5.9F, 35.75F, i4 * 1.7F + 0.2F, -3.6F, 36.949997F, VehicleGeometryHelpers.count364);
        }

        for (int i8 : new int[]{1, -1}) {
            VehicleGeometryHelpers.boxUV(
                body, i8 * 4.6F, -5.75F, 34.75F, i8 * 8.6F, -4.25F, 37.1F, VehicleMaterialAtlas.METAL_UV, -6905160, -9734518, -9734518
            );
            VehicleGeometryHelpers.box(body, i8 * 4.9F, -5.5F, 36.85F, i8 * 6.45F, -4.5F, 37.149998F, -16382198);
            VehicleGeometryHelpers.box(body, i8 * 6.75F, -5.5F, 36.85F, i8 * 8.3F, -4.5F, 37.149998F, -16382198);
        }

        CosmeticMesh icon = assembleCarIcon(merc, body, frontLeft, frontRight, rearLeft, rearRight);
        return new VehicleModelFactory.Rig(merc, body, null, null, frontLeft, frontRight, rearLeft, rearRight, icon);
    }

    private static VehicleModelFactory.Rig buildLambo() {
        VehicleModelFactory.Type lambo = VehicleModelFactory.Type.LAMBO;
        VehicleGeometryHelpers.paint(VehicleMaterialAtlas.Paint.ORANGE);
        CosmeticMesh body = VehicleGeometryHelpers.newVehicleMesh();
        CosmeticMesh frontLeft = VehicleGeometryHelpers.carWheel(lambo.frontWheelRadius, 4.2F, VehicleGeometryHelpers.WheelStyle.LAMBO_CENTERLOCK, -2546898, 1);
        CosmeticMesh frontRight = VehicleGeometryHelpers.carWheel(
            lambo.frontWheelRadius, 4.2F, VehicleGeometryHelpers.WheelStyle.LAMBO_CENTERLOCK, -2546898, -1
        );
        CosmeticMesh rearLeft = VehicleGeometryHelpers.carWheel(lambo.rearWheelRadius, 5.4F, VehicleGeometryHelpers.WheelStyle.LAMBO_CENTERLOCK, -2546898, 1);
        CosmeticMesh rearRight = VehicleGeometryHelpers.carWheel(lambo.rearWheelRadius, 5.4F, VehicleGeometryHelpers.WheelStyle.LAMBO_CENTERLOCK, -2546898, -1);
        float frontZ = -38.25F;
        VehicleGeometryHelpers.Section[] hullSections = new VehicleGeometryHelpers.Section[]{
            loftSection(frontZ, 4.5F, new float[]{0.0F, 9.0F, 11.6F, 12.6F, 11.8F, 9.0F, 0.0F}, new float[]{-1.9F, -2.0F, -3.2F, -4.6F, -5.6F, -6.0F, -6.2F}),
            loftSection(-32.0F, 2.0F, new float[]{0.0F, 13.2F, 14.6F, 15.0F, 14.2F, 11.6F, 0.0F}, new float[]{-2.0F, -2.2F, -4.0F, -6.2F, -7.7F, -8.0F, -8.0F}),
            loftSection(
                -20.25F, 0.4F, new float[]{0.0F, 14.2F, 15.2F, 15.6F, 14.8F, 12.2F, 0.0F}, new float[]{-2.0F, -2.3F, -4.8F, -10.9F, -11.4F, -11.0F, -10.2F}
            ),
            loftSection(
                -12.0F, 0.0F, new float[]{0.0F, 14.6F, 15.4F, 15.7F, 15.0F, 13.0F, 0.0F}, new float[]{-2.0F, -2.3F, -5.2F, -8.6F, -11.6F, -11.9F, -11.6F}
            ),
            loftSection(2.0F, 0.0F, new float[]{0.0F, 15.0F, 15.7F, 15.9F, 15.2F, 13.2F, 0.0F}, new float[]{-2.0F, -2.3F, -5.6F, -9.0F, -12.6F, -12.9F, -12.6F}),
            loftSection(
                13.0F, 0.0F, new float[]{0.0F, 15.2F, 15.9F, 16.1F, 15.6F, 13.6F, 0.0F}, new float[]{-2.1F, -2.4F, -5.9F, -9.6F, -13.6F, -14.0F, -13.6F}
            ),
            loftSection(
                22.95F, -0.3F, new float[]{0.0F, 15.3F, 16.0F, 16.2F, 15.8F, 13.8F, 0.0F}, new float[]{-2.2F, -2.5F, -6.2F, -11.7F, -13.9F, -14.3F, -13.8F}
            ),
            loftSection(
                33.0F, -1.0F, new float[]{0.0F, 14.8F, 15.7F, 16.0F, 15.5F, 13.4F, 0.0F}, new float[]{-3.0F, -3.4F, -6.6F, -10.2F, -13.4F, -13.9F, -13.5F}
            ),
            loftSection(
                38.25F, -2.2F, new float[]{0.0F, 13.2F, 14.8F, 15.4F, 14.8F, 12.6F, 0.0F}, new float[]{-3.8F, -4.2F, -6.8F, -9.6F, -12.6F, -13.2F, -12.9F}
            )
        };
        VehicleGeometryHelpers.loftCarHull(
            body, hullSections, lambo.frontAxleZ, lambo.rearAxleZ, lambo.frontWheelRadius, lambo.rearWheelRadius, 0.5F, 0.25F, false, 0.84F
        );
        VehicleGeometryHelpers.wheelWellPair(body, lambo.halfTrackWidth, lambo.frontAxleZ, lambo.frontWheelRadius, 0.5F, 2.6F);
        VehicleGeometryHelpers.wheelWellPair(body, lambo.halfTrackWidth, lambo.rearAxleZ, lambo.rearWheelRadius, 0.5F, 6.2F);
        VehicleGeometryHelpers.canopy(
            body,
            new VehicleGeometryHelpers.Cabin[]{
                new VehicleGeometryHelpers.Cabin(-14.5F, 13.0F, -11.4F, 12.7F, -11.5F, -11.9F),
                new VehicleGeometryHelpers.Cabin(0.5F, 13.4F, -12.7F, 9.4F, -17.5F, -18.0F),
                new VehicleGeometryHelpers.Cabin(5.0F, 13.5F, -13.0F, 9.5F, -17.7F, -18.2F),
                new VehicleGeometryHelpers.Cabin(10.5F, 13.4F, -13.5F, 9.2F, -17.2F, -17.7F),
                new VehicleGeometryHelpers.Cabin(20.0F, 12.8F, -13.8F, 9.6F, -15.6F, -16.0F),
                new VehicleGeometryHelpers.Cabin(31.5F, 12.0F, -13.6F, 10.6F, -13.8F, -14.1F)
            },
            1,
            3,
            true,
            false,
            9.2F,
            0.6F,
            VehicleGeometryHelpers.count360,
            VehicleMaterialAtlas.PAINT_UV
        );
        float[][] floats = new float[][]{{14.2F, -17.25F}, {18.2F, -16.45F}, {22.2F, -15.7F}, {26.2F, -15.0F}};

        for (float[] floats2 : floats) {
            VehicleGeometryHelpers.taperedBodyUV(
                body,
                floats2[0],
                floats2[1] - 0.05F,
                floats2[1] + 0.4F,
                7.9F,
                8.2F,
                floats2[0] + 3.0F,
                floats2[1] + 0.4F,
                floats2[1] + 0.85F,
                7.8F,
                8.1F,
                VehicleMaterialAtlas.CARBON_UV,
                -13354426,
                -13354426,
                -16382198
            );
        }

        VehicleGeometryHelpers.wipers(body, -11.7F, -14.0F, 9.6F);
        VehicleGeometryHelpers.windowBeltTrim(body, 13.2F, -11.5F, -13.6F, 13.5F, -13.5F, 10.4F, -15263200);
        VehicleGeometryHelpers.panelSeams(body, 15.95F, -12.0F, -3.0F, new float[]{-11.4F, 8.2F}, 18.6F, -12.3F);
        VehicleGeometryHelpers.underbodyChassis(body, 12.4F, -2.0F, lambo.frontAxleZ, lambo.rearAxleZ, lambo.halfTrackWidth);
        VehicleGeometryHelpers.mirrors(body, 13.3F, -13.3F, -8.6F, 2.6F, VehicleGeometryHelpers.count361);

        for (int i2 : new int[]{1, -1}) {
            VehicleGeometryHelpers.boxUV(
                body, i2 * 14.6F, -3.1F, -13.2F, i2 * 16.5F, -2.0F, 16.0F, VehicleMaterialAtlas.CARBON_UV, -13354426, -13354426, -15263200
            );
            VehicleGeometryHelpers.quadUV(
                body,
                i2 * 16.3F,
                -10.0F,
                10.4F,
                i2 * 16.5F,
                -10.6F,
                15.6F,
                i2 * 16.5F,
                -4.6F,
                15.0F,
                i2 * 16.3F,
                -4.9F,
                8.6F,
                i2,
                0.0F,
                0.0F,
                VehicleMaterialAtlas.GRILLE_UV,
                -14539219,
                -14539219,
                -14539219,
                -14539219
            );
            float[][] floats3 = new float[][]{
                {i2 * 12.0F, -15.5F, 11.4F}, {i2 * 14.8F, -15.0F, 11.8F}, {i2 * 15.2F, -13.3F, 11.8F}, {i2 * 12.0F, -13.5F, 11.4F}
            };
            float[][] floats4 = new float[][]{
                {i2 * 12.2F, -14.5F, 20.5F}, {i2 * 14.6F, -14.3F, 20.5F}, {i2 * 15.0F, -13.6F, 20.5F}, {i2 * 12.2F, -13.7F, 20.5F}
            };
            VehicleGeometryHelpers.hexUV(
                body,
                floats3,
                floats4,
                VehicleMaterialAtlas.PAINT_UV,
                VehicleGeometryHelpers.count360,
                VehicleGeometryHelpers.count361,
                VehicleGeometryHelpers.count363,
                -16382198,
                VehicleGeometryHelpers.count361
            );
        }

        for (int i3 : new int[]{1, -1}) {
            emitSideQuad(body, i3, 2.6F, frontZ + 0.6F, 11.4F, frontZ + 3.55F, -5.0F, -2.5F, -1, VehicleMaterialAtlas.GRILLE_UV, -14539219, false);
            emitSideQuad(body, i3, 2.9F, frontZ + 0.5F, 11.1F, frontZ + 3.25F, -3.9F, -3.55F, -1, VehicleMaterialAtlas.CARBON_UV, -13354426, false);
            emitSideQuad(body, i3, 6.8F, frontZ + 1.75F, 7.2F, frontZ + 1.9F, -5.0F, -2.5F, -1, VehicleMaterialAtlas.CARBON_UV, -13354426, false);
            float[][] floats8 = new float[][]{
                {i3 * 7.6F, -7.25F, -35.0F}, {i3 * 12.3F, -7.45F, -33.0F}, {i3 * 13.7F, -9.25F, -27.6F}, {i3 * 10.5F, -8.75F, -30.2F}
            };
            float[][] floats9 = new float[][]{
                {i3 * 7.6F, -6.2F, -35.0F}, {i3 * 12.3F, -6.4F, -33.0F}, {i3 * 13.7F, -8.2F, -27.6F}, {i3 * 10.5F, -7.7F, -30.2F}
            };
            VehicleGeometryHelpers.hexUV(body, floats8, floats9, VehicleMaterialAtlas.GLASS_UV, -15460579, -15460579, -16382198, -15460579, -15460579);
        }

        VehicleGeometryHelpers.glowTubePair(body, 8.3F, -7.45F, -34.3F, 11.0F, -8.0F, -31.9F, 0.19F, -525569);
        VehicleGeometryHelpers.glowTubePair(body, 11.0F, -8.0F, -31.9F, 13.1F, -9.2F, -28.4F, 0.18F, -525569);
        VehicleGeometryHelpers.glowTubePair(body, 11.0F, -8.0F, -31.9F, 11.0F, -8.85F, -30.0F, 0.18F, -525569);
        VehicleGeometryHelpers.projectorEyePair(body, 12.0F, -7.75F, -32.5F, 0.55F, -1.0F);
        VehicleGeometryHelpers.taperedBodyUV(
            body,
            frontZ - 0.4F,
            -2.5F,
            -1.8F,
            9.6F,
            10.2F,
            frontZ + 6.0F,
            -2.6F,
            -1.8F,
            14.4F,
            14.6F,
            VehicleMaterialAtlas.CARBON_UV,
            -13354426,
            -13354426,
            -15263200
        );
        VehicleGeometryHelpers.taperedBodyUV(
            body,
            frontZ + 0.9F,
            -6.5F,
            -6.2F,
            0.55F,
            0.55F,
            frontZ + 2.3F,
            -6.95F,
            -6.6F,
            0.7F,
            0.7F,
            VehicleMaterialAtlas.METAL_UV,
            -9734518,
            -9734518,
            -15263200
        );

        for (int i4 : new int[]{1, -1}) {
            emitSideQuad(body, i4, 0.0F, 38.37F, 12.6F, 36.9F, -12.3F, -9.2F, 1, VehicleMaterialAtlas.GRILLE_UV, -14539219, false);
            emitSideQuad(body, i4, 12.6F, 36.9F, 14.6F, 34.95F, -12.2F, -9.4F, 1, VehicleMaterialAtlas.GRILLE_UV, -14539219, false);
        }

        VehicleGeometryHelpers.glowTubePair(body, 5.4F, -10.75F, 38.45F, 9.2F, -10.75F, 37.5F, 0.24F, -58585);
        VehicleGeometryHelpers.glowTubePair(body, 9.2F, -10.75F, 37.5F, 12.9F, -11.8F, 36.85F, 0.22F, -58585);
        VehicleGeometryHelpers.glowTubePair(body, 9.2F, -10.75F, 37.5F, 12.9F, -9.75F, 36.85F, 0.22F, -58585);
        VehicleGeometryHelpers.licensePlate(body, -10.75F, 38.5F, 3.9F, 0.95F, 1.0F);
        VehicleGeometryHelpers.taperedBodyUV(
            body, 34.65F, -7.4F, -3.2F, 14.6F, 14.2F, 38.6F, -7.2F, -3.0F, 12.6F, 12.2F, VehicleMaterialAtlas.CARBON_UV, -13354426, -13354426, -15263200
        );

        for (int i = -3; i <= 3; i++) {
            if (i != 0) {
                VehicleGeometryHelpers.box(body, i * 2.9F - 0.22F, -6.6F, 37.45F, i * 2.9F + 0.22F, -2.6F, 39.35F, -13354426);
            }
        }

        float[][] obj = new float[][]{{-2.6F, -7.6F, 36.85F}, {2.6F, -7.6F, 36.85F}, {3.8F, -4.9F, 36.85F}, {-3.8F, -4.9F, 36.85F}};
        float[][] floats5 = new float[][]{{-2.6F, -7.6F, 39.15F}, {2.6F, -7.6F, 39.15F}, {3.8F, -4.9F, 39.15F}, {-3.8F, -4.9F, 39.15F}};
        VehicleGeometryHelpers.hexUV(body, obj, floats5, VehicleMaterialAtlas.METAL_UV, -6905160, -9734518, -9734518, -9734518, -9734518);
        float[][] floats6 = new float[][]{{-2.2F, -7.25F, 38.95F}, {2.2F, -7.25F, 38.95F}, {3.25F, -5.25F, 38.95F}, {-3.25F, -5.25F, 38.95F}};
        float[][] floats7 = new float[][]{{-2.2F, -7.25F, 39.21F}, {2.2F, -7.25F, 39.21F}, {3.25F, -5.25F, 39.21F}, {-3.25F, -5.25F, 39.21F}};
        VehicleGeometryHelpers.hexUV(body, floats6, floats7, VehicleMaterialAtlas.WHITE_UV, -16382198, -16382198, -16382198, -16382198, -16382198);
        CosmeticMesh icon = assembleCarIcon(lambo, body, frontLeft, frontRight, rearLeft, rearRight);
        return new VehicleModelFactory.Rig(lambo, body, null, null, frontLeft, frontRight, rearLeft, rearRight, icon);
    }

    private static VehicleGeometryHelpers.Section loftSection(float z, float planCurve, float[] halfWidths, float[] heights) {
        return VehicleGeometryHelpers.Section.of(
            z,
            planCurve,
            halfWidths,
            heights,
            new int[]{
                VehicleGeometryHelpers.count363,
                VehicleGeometryHelpers.count363,
                VehicleGeometryHelpers.count362,
                VehicleGeometryHelpers.count361,
                VehicleGeometryHelpers.count361,
                VehicleGeometryHelpers.count359,
                VehicleGeometryHelpers.count360
            }
        );
    }

    private static void emitSideQuad(
        CosmeticMesh mesh, int side, float x0, float z0, float x1, float z1, float y0, float y1, int normalZSign, float[] uvs, int argb, boolean glow
    ) {
        CosmeticMesh.Layer previousLayer = mesh.currentLayer();
        if (glow) {
            mesh.glow();
        }

        VehicleGeometryHelpers.quadUV(
            mesh,
            side * x0,
            y0,
            z0,
            side * x1,
            y0,
            z1,
            side * x1,
            y1,
            z1,
            side * x0,
            y1,
            z0,
            side * Math.abs(z1 - z0),
            0.0F,
            normalZSign * Math.abs(x1 - x0),
            uvs,
            argb,
            argb,
            argb,
            argb
        );
        mesh.layer(previousLayer);
    }

    private static CosmeticMesh assembleSharedWheelIcon(VehicleModelFactory.Type type, CosmeticMesh body, CosmeticMesh leftWheel, CosmeticMesh rightWheel) {
        return assembleCarIcon(type, body, leftWheel, rightWheel, leftWheel, rightWheel);
    }

    private static CosmeticMesh assembleCarIcon(
        VehicleModelFactory.Type type, CosmeticMesh body, CosmeticMesh frontLeft, CosmeticMesh frontRight, CosmeticMesh rearLeft, CosmeticMesh rearRight
    ) {
        CosmeticMesh icon = VehicleGeometryHelpers.newVehicleMesh();
        icon.add(body);
        icon.add(transformMesh(frontLeft, type.halfTrackWidth, -type.frontWheelRadius, type.frontAxleZ, -15.0F));
        icon.add(transformMesh(frontRight, -type.halfTrackWidth, -type.frontWheelRadius, type.frontAxleZ, -15.0F));
        icon.add(transformMesh(rearLeft, type.halfTrackWidth, -type.rearWheelRadius, type.rearAxleZ, 0.0F));
        icon.add(transformMesh(rearRight, -type.halfTrackWidth, -type.rearWheelRadius, type.rearAxleZ, 0.0F));
        return icon;
    }

    private static CosmeticMesh transformMesh(CosmeticMesh source, float x, float y, float z, float yawDegrees) {
        CosmeticMesh transformed = VehicleGeometryHelpers.newVehicleMesh();
        transformed.push().translate(x, y, z);
        if (yawDegrees != 0.0F) {
            transformed.rotateYDegrees(yawDegrees);
        }

        appendTransformedVertices(source, transformed);
        transformed.pop();
        return transformed;
    }

    private static void appendTransformedVertices(CosmeticMesh source, CosmeticMesh destination) {
        for (CosmeticMesh.Batch batch : (Iterable<CosmeticMesh.Batch>)(Object)(source.batches())) {
            destination.layer(batch.layer).texture(batch.texture);

            for (int vertexIndex = 0; vertexIndex < batch.vertexCount(); vertexIndex++) {
                destination.vertex(
                    batch.x(vertexIndex),
                    batch.y(vertexIndex),
                    batch.z(vertexIndex),
                    batch.normalX(vertexIndex),
                    batch.normalY(vertexIndex),
                    batch.normalZ(vertexIndex),
                    batch.u(vertexIndex),
                    batch.v(vertexIndex),
                    batch.color(vertexIndex)
                );
            }
        }

        destination.solid();
    }

    public static VehicleModelFactory.Rig readValue267(VehicleModelFactory.Type type) {
        return build(type);
    }

    static {
        ConcurrentHashMap concurrentHashMap = new ConcurrentHashMap();
        rigsByType = concurrentHashMap;
    }

    public record Rig(
        VehicleModelFactory.Type type,
        CosmeticMesh body,
        CosmeticMesh frontFork,
        CosmeticMesh kickstand,
        CosmeticMesh frontWheelLeft,
        CosmeticMesh frontWheelRight,
        CosmeticMesh rearWheelLeft,
        CosmeticMesh rearWheelRight,
        CosmeticMesh iconMesh
    ) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                VehicleModelFactory.Rig.class,
                "type;body;frontFork;kickstand;frontWheelLeft;frontWheelRight;rearWheelLeft;rearWheelRight;iconMesh",
                "1:type\n1:body\n1:frontFork\n1:kickstand\n1:frontWheelLeft\n1:frontWheelRight\n1:rearWheelLeft\n1:rearWheelRight\n1:iconMesh"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                VehicleModelFactory.Rig.class,
                "type;body;frontFork;kickstand;frontWheelLeft;frontWheelRight;rearWheelLeft;rearWheelRight;iconMesh",
                "1:type\n1:body\n1:frontFork\n1:kickstand\n1:frontWheelLeft\n1:frontWheelRight\n1:rearWheelLeft\n1:rearWheelRight\n1:iconMesh"
            );
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(
                this,
                other,
                VehicleModelFactory.Rig.class,
                "type;body;frontFork;kickstand;frontWheelLeft;frontWheelRight;rearWheelLeft;rearWheelRight;iconMesh",
                "1:type\n1:body\n1:frontFork\n1:kickstand\n1:frontWheelLeft\n1:frontWheelRight\n1:rearWheelLeft\n1:rearWheelRight\n1:iconMesh"
            );
        }
    }

    public enum Type {
        PITBIKE(
            "vehicle_pitbike",
            "Питбайк",
            "MYTHIC",
            true,
            0.46F,
            1.18F,
            1.0F,
            0.0F,
            5.1F,
            -10.2F,
            4.7F,
            10.2F,
            -12.8F,
            3.2F,
            -15.0F,
            -5.8F,
            5.3F,
            -2.6F,
            1.0F,
            0.85F
        ),
        GELIK(
            "vehicle_gelik",
            "Гелик G63",
            "LEGENDARY",
            false,
            1.12F,
            2.0F,
            2.48F,
            15.2F,
            6.5F,
            -22.5F,
            6.5F,
            21.5F,
            -19.4F,
            -25.8F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.38F
        ),
        BMW(
            "vehicle_bmw",
            "БМВ M4",
            "LEGENDARY",
            false,
            1.02F,
            1.4F,
            2.45F,
            13.1F,
            5.5F,
            -24.7F,
            5.5F,
            21.0F,
            -13.7F,
            -24.5F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.38F
        ),
        MERC(
            "vehicle_merc",
            "Мерс AMG GT",
            "LEGENDARY",
            false,
            1.0F,
            1.29F,
            2.28F,
            13.3F,
            5.4F,
            -22.25F,
            5.6F,
            19.85F,
            -13.9F,
            -20.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.37F
        ),
        LAMBO(
            "vehicle_lambo",
            "Ламба Aventador",
            "MYTHIC",
            false,
            1.03F,
            1.14F,
            2.39F,
            13.7F,
            5.3F,
            -20.25F,
            5.67F,
            22.95F,
            -10.3F,
            -21.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.0F,
            0.36F
        );

        public final String id;
        public final String displayName;
        public final String rarity;
        public final boolean motorcycle;
        public final float collisionHalfWidth;
        public final float collisionHeight;
        public final float collisionHalfLength;
        public final float halfTrackWidth;
        public final float frontWheelRadius;
        public final float frontAxleZ;
        public final float rearWheelRadius;
        public final float rearAxleZ;
        public final float seatY;
        public final float seatZ;
        public final float steeringPivotY;
        public final float steeringPivotZ;
        public final float handlebarHalfWidth;
        public final float handlebarOffsetY;
        public final float handlebarOffsetZ;
        public final float riderScale;

        Type(
            String id,
            String displayName,
            String rarity,
            boolean motorcycle,
            float collisionHalfWidth,
            float collisionHeight,
            float collisionHalfLength,
            float halfTrackWidth,
            float frontWheelRadius,
            float frontAxleZ,
            float rearWheelRadius,
            float rearAxleZ,
            float seatY,
            float seatZ,
            float steeringPivotY,
            float steeringPivotZ,
            float handlebarHalfWidth,
            float handlebarOffsetY,
            float handlebarOffsetZ,
            float riderScale
        ) {
            this.id = id;
            this.displayName = displayName;
            this.rarity = rarity;
            this.motorcycle = motorcycle;
            this.collisionHalfWidth = collisionHalfWidth;
            this.collisionHeight = collisionHeight;
            this.collisionHalfLength = collisionHalfLength;
            this.halfTrackWidth = halfTrackWidth;
            this.frontWheelRadius = frontWheelRadius;
            this.frontAxleZ = frontAxleZ;
            this.rearWheelRadius = rearWheelRadius;
            this.rearAxleZ = rearAxleZ;
            this.seatY = seatY;
            this.seatZ = seatZ;
            this.steeringPivotY = steeringPivotY;
            this.steeringPivotZ = steeringPivotZ;
            this.handlebarHalfWidth = handlebarHalfWidth;
            this.handlebarOffsetY = handlebarOffsetY;
            this.handlebarOffsetZ = handlebarOffsetZ;
            this.riderScale = riderScale;
        }

        public static VehicleModelFactory.Type fromId(String id) {
            if (id == null) {
                return null;
            }

            for (VehicleModelFactory.Type type : values()) {
                if (type.id.equals(id)) {
                    return type;
                }
            }

            return null;
        }

        private static VehicleModelFactory.Type[] $values() {
            return new VehicleModelFactory.Type[]{PITBIKE, GELIK, BMW, MERC, LAMBO};
        }
    }
}
