package com.bocrc.ripples_balls.jojoimpl.horse_clothes;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class NumberPlateDyeRecipe extends CustomRecipe {

    public NumberPlateDyeRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !assemble(input, null).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack plateItem = ItemStack.EMPTY;
        ItemStack part = ItemStack.EMPTY;
        List<DyeColor> dyes = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            ItemStack item = input.getItem(i);
            if (item.isEmpty()) continue;
            if (item.is(AddonItems.NUMBER_PLATE)) {
                if (!plateItem.isEmpty()) return ItemStack.EMPTY;
                plateItem = item;
            } else if (item.is(Items.PAPER) || item.is(Items.FEATHER)) {
                if (!part.isEmpty()) return ItemStack.EMPTY;
                part = item;
            } else if (item.getItem() instanceof DyeItem dye) {
                dyes.add(dye.getDyeColor());
            } else {
                return ItemStack.EMPTY;
            }
        }
        if (plateItem.isEmpty() || dyes.isEmpty()) return ItemStack.EMPTY;

        NumberPlate plate = plateItem.getOrDefault(AddonItemComponents.NUMBER_PLATE, NumberPlate.DEFAULT);
        int color = mixDyes(dyes);
        if (part.is(Items.PAPER)) {
            plate = new NumberPlate(plate.number(), plate.cloth(), color, plate.text());
        } else if (part.is(Items.FEATHER)) {
            plate = new NumberPlate(plate.number(), plate.cloth(), plate.plate(), color);
        } else {
            plate = new NumberPlate(plate.number(), color, plate.plate(), plate.text());
        }
        ItemStack result = plateItem.copyWithCount(1);
        result.set(AddonItemComponents.NUMBER_PLATE, plate);
        return result;
    }

    static int mixDyes(List<DyeColor> dyes) {
        int r = 0;
        int g = 0;
        int b = 0;
        int max = 0;
        for (DyeColor dye : dyes) {
            int color = NumberPlate.color(dye);
            int dr = color >> 16 & 255;
            int dg = color >> 8 & 255;
            int db = color & 255;
            r += dr;
            g += dg;
            b += db;
            max += Math.max(dr, Math.max(dg, db));
        }
        r /= dyes.size();
        g /= dyes.size();
        b /= dyes.size();
        float scale = (float) max / dyes.size() / Math.max(1, Math.max(r, Math.max(g, b)));
        return (int) (r * scale) << 16 | (int) (g * scale) << 8 | (int) (b * scale);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AddonItems.NUMBER_PLATE_DYE.get();
    }

}
