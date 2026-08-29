package net.aboelkhyr.calcraft.client.datagen;

import net.aboelkhyr.calcraft.items.ModItems;
import net.aboelkhyr.calcraft.items.ModTools;
import net.aboelkhyr.calcraft.tags.ModTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;

import java.util.concurrent.CompletableFuture;

public class ModItemTagsProvider extends FabricTagsProvider.ItemTagsProvider {

    public ModItemTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> providerCompletableFuture){
        super(output, providerCompletableFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(ItemTags.SWORDS)
                .add(ModItems.DIFF_SWORD.builtInRegistryHolder().key());
    }
}
