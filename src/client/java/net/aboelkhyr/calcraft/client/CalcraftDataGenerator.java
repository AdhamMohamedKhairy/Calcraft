package net.aboelkhyr.calcraft.client;

import net.aboelkhyr.calcraft.client.datagen.ModModelProvieder;
import net.aboelkhyr.calcraft.datagen.ModItemTagsProvider;
import net.aboelkhyr.calcraft.datagen.ModRecipeProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class CalcraftDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		var pack = fabricDataGenerator.createPack();
		pack.addProvider(ModModelProvieder::new);
		pack.addProvider(ModItemTagsProvider::new);
		pack.addProvider(ModRecipeProvider::new);
	}
}
