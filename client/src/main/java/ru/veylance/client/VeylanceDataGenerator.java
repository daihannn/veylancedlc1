package ru.veylance.client;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator.Pack;

public class VeylanceDataGenerator implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Pack pack = ((FabricDataGenerator)obj).createPack();
        }

}
