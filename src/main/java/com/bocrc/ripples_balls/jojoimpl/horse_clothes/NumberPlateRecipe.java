package com.bocrc.ripples_balls.jojoimpl.horse_clothes;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.WoolCarpetBlock;

import java.util.ArrayList;
import java.util.List;

public class NumberPlateRecipe extends ShapedRecipe {
    public NumberPlateRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification) {
        super(group, category, pattern, result, showNotification);
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack result = super.assemble(input, registries);
        List<DyeColor> carpets = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            if (input.getItem(i).getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof WoolCarpetBlock carpet) {
                carpets.add(carpet.getColor());
            }
        }
        if (carpets.isEmpty()) return result;

        NumberPlate plate = result.getOrDefault(AddonItemComponents.NUMBER_PLATE, NumberPlate.DEFAULT);
        result.set(AddonItemComponents.NUMBER_PLATE, new NumberPlate(plate.number(), NumberPlateDyeRecipe.mixDyes(carpets), plate.plate(), plate.text()));
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AddonItems.NUMBER_PLATE_RECIPE.get();
    }

    public static class Serializer implements RecipeSerializer<NumberPlateRecipe> {
        public static final MapCodec<NumberPlateRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(NumberPlateRecipe::getGroup),
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(NumberPlateRecipe::category),
                ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.pattern),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(recipe -> recipe.getResultItem(null)),
                Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(NumberPlateRecipe::showNotification)
        ).apply(instance, NumberPlateRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, NumberPlateRecipe> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, NumberPlateRecipe::getGroup,
                CraftingBookCategory.STREAM_CODEC, NumberPlateRecipe::category,
                ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.pattern,
                ItemStack.STREAM_CODEC, recipe -> recipe.getResultItem(null),
                ByteBufCodecs.BOOL, NumberPlateRecipe::showNotification,
                NumberPlateRecipe::new);

        @Override
        public MapCodec<NumberPlateRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, NumberPlateRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
