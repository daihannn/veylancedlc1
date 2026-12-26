package ru.veylance.client.util;

import java.lang.reflect.Array;

public class VehicleTypeSwitch {
    public static final int[] CASE_BY_VEHICLE_TYPE;

    static {
        int length = Array.getLength(VehicleModelFactory.Type.values());
        int[] caseByVehicleType = new int[length];
        CASE_BY_VEHICLE_TYPE = caseByVehicleType;

        try {
            int[] caseByVehicleType2 = CASE_BY_VEHICLE_TYPE;
            int i = VehicleModelFactory.Type.LAMBO.ordinal();
            caseByVehicleType2[i] = 1;
        } catch (NoSuchFieldError noSuchFieldError2) {
        }

        try {
            int[] caseByVehicleType3 = CASE_BY_VEHICLE_TYPE;
            int i2 = VehicleModelFactory.Type.BMW.ordinal();
            caseByVehicleType3[i2] = 2;
        } catch (NoSuchFieldError noSuchFieldError) {
        }

    }
}
