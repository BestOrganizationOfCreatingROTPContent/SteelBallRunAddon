package com.bocrc.ripples_balls.datagen;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

import java.util.concurrent.CompletableFuture;

public class AddonRecipeProvider extends RecipeProvider implements IConditionBuilder {
    public AddonRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, AddonItems.EXPLOSIVE, 8)
                .requires(Items.TNT)
                .unlockedBy("has_tnt", has(Items.TNT))
                .save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, Items.TNT, 1)
                .pattern("III")
                .pattern("I I")
                .pattern("III")
                .define('I', AddonItems.EXPLOSIVE)
                .unlockedBy("has_explosives", has(AddonItems.EXPLOSIVE))
                .save(recipeOutput, RipplesAddon.resLoc("tnt")); // <- to be sure recipe won't be replaced

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, AddonItems.KAMIKAZE_BELT)
                .pattern("I I")
                .pattern("III")
                .pattern("III")
                .define('I', AddonItems.EXPLOSIVE)
                .unlockedBy("has_explosives", has(AddonItems.EXPLOSIVE))
                .save(recipeOutput);
    }
}
