package cn.adwadg.murasame.data;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class MurasameDataGen implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        generator.createPack().addProvider((FabricDataGenerator.Pack.Factory<MurasameDataProvider>) MurasameDataProvider::new);
    }
}
