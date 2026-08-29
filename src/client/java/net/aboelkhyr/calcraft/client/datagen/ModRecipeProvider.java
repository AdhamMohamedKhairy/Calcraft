package net.aboelkhyr.calcraft.client.datagen;

import net.aboelkhyr.calcraft.items.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> providerCompletableFuture){
        super(output, providerCompletableFuture);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        return new RecipeProvider(registries, output) {
            @Override
            public void buildRecipes() {
                shaped(RecipeCategory.COMBAT, ModItems.DIFF_SWORD)
                        .pattern(" E ")
                        .pattern("DED")
                        .pattern(" I ")
                        .define('E', ModItems.ESSENTIAL)
                        .define('D', ModItems.DIFFERENTIAL)
                        .define('I', ModItems.INTEGRAL)
                        .unlockedBy(getHasName(ModItems.INTEGRAL), has(ModItems.INTEGRAL))
                        .group("math")
                        .save(output);

                shaped(RecipeCategory.MISC, ModItems.ESSENTIAL)
                        .pattern("DDD")
                        .pattern("DDD")
                        .pattern("DDD")
                        .define('D', ModItems.DIFFERENTIAL)
                        .unlockedBy(getHasName(ModItems.DIFFERENTIAL), has(ModItems.DIFFERENTIAL))
                        .group("math")
                        .save(output);

                shaped(RecipeCategory.MISC, ModItems.INTEGRAL)
                        .pattern("EEE")
                        .pattern("EEE")
                        .pattern("EEE")
                        .define('E', ModItems.ESSENTIAL)
                        .unlockedBy(getHasName(ModItems.ESSENTIAL), has(ModItems.ESSENTIAL))
                        .group("math")
                        .save(output);
            }
        };
    }

    @Override
    public String getName() {
        return "Calcraft Recipes";
    }
}
