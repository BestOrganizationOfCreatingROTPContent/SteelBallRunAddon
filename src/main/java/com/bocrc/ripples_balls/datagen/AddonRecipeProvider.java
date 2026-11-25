package com.bocrc.ripples_balls.datagen;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.NumberPlateDyeRecipe;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.NumberPlateRecipe;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.tags.ItemTags;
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
                .save(recipeOutput, RipplesAddon.resLoc("explosives_from_tnt"));
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, Items.TNT, 1)
                .pattern("III")
                .pattern("I I")
                .pattern("III")
                .define('I', AddonItems.EXPLOSIVE)
                .unlockedBy("has_explosives", has(AddonItems.EXPLOSIVE))
                .save(recipeOutput, RipplesAddon.resLoc("tnt")); // <- to be sure recipe won't be replaced

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, AddonItems.KAMIKAZE_BELT)
                .pattern("IAI")
                .pattern("III")
                .pattern("III")
                .define('I', AddonItems.EXPLOSIVE)
                .define('A', Items.AMETHYST_SHARD)
                .unlockedBy("has_explosives", has(AddonItems.EXPLOSIVE))
                .save(recipeOutput, RipplesAddon.resLoc("kamikaze_belt"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, AddonItems.EXPLOSIVE, 8)
                .requires(AddonItems.KAMIKAZE_BELT)
                .unlockedBy("has_kamikaze_belt", has(AddonItems.KAMIKAZE_BELT))
                .save(recipeOutput, RipplesAddon.resLoc("explosives_from_belt"));

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, AddonItems.DETONATOR)
                .pattern("^*^")
                .pattern("#@#")
                .pattern(" A ")
                .define('^', Items.REDSTONE)
                .define('*', ItemTags.BUTTONS)
                .define('#', ItemTags.STONE_CRAFTING_MATERIALS)
                .define('@', Items.CLOCK)
                .define('A', Items.AMETHYST_SHARD)
                .unlockedBy("has_kamikaze_belt", has(AddonItems.KAMIKAZE_BELT))
                .save(recipeOutput, RipplesAddon.resLoc("detonator"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AddonItems.DETONATOR)
                .requires(AddonItems.DETONATOR)
                .unlockedBy("has_detonator", has(AddonItems.DETONATOR))
                .save(recipeOutput, RipplesAddon.resLoc("detonator_reset"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AddonItems.CIGARETTE)
                .requires(Items.PAPER)
                .requires(Items.DRIED_KELP)
                .unlockedBy("has_dried_kelp", has(Items.DRIED_KELP))
                .save(recipeOutput, RipplesAddon.resLoc("cigarette"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AddonItems.CIGARETTE_PACK)
                .requires(Items.PAPER, 2)
                .requires(Items.RED_DYE)
                .unlockedBy("has_cigarette", has(AddonItems.CIGARETTE))
                .save(recipeOutput, RipplesAddon.resLoc("cigarette_pack"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AddonItems.NUMBER_PLATE)
                .pattern(" P ")
                .pattern("WWW")
                .define('P', Items.PAPER)
                .define('W', ItemTags.WOOL_CARPETS)
                .unlockedBy("has_saddle", has(Items.SADDLE))
                .save(new RecipeOutput() {
                    @Override
                    public Advancement.Builder advancement() {
                        return recipeOutput.advancement();
                    }

                    @Override
                    public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) {
                        ShapedRecipe shaped = (ShapedRecipe) recipe;
                        recipeOutput.accept(id, new NumberPlateRecipe(shaped.getGroup(), shaped.category(), shaped.pattern, shaped.getResultItem(null), shaped.showNotification()), advancement, conditions);
                    }
                }, RipplesAddon.resLoc("number_plate"));
        SpecialRecipeBuilder.special(NumberPlateDyeRecipe::new)
                .save(recipeOutput, RipplesAddon.resLoc("number_plate_dye"));
    }
}
