package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;

import java.util.UUID;

public class DaSilentUtil {

    public static void renderSprite(GuiGraphics guiGraphics,DaSoundsWae soundsWae, int x, int y){
        switch (soundsWae){
            case NONE -> {guiGraphics.renderFakeItem(new ItemStack(Items.BARRIER),x,y);}
            case BURN -> {guiGraphics.renderFakeItem(new ItemStack(Items.FLINT_AND_STEEL),x,y);}
            case CUTTING -> {guiGraphics.renderFakeItem(new ItemStack(Items.DIAMOND_SWORD),x,y);}
            case MACE -> {guiGraphics.renderFakeItem(new ItemStack(Items.MACE),x,y);}
            case FREEZE -> {guiGraphics.renderFakeItem(new ItemStack(Items.POWDER_SNOW_BUCKET),x,y);}
            case SHRIEKER -> {guiGraphics.renderFakeItem(new ItemStack(Items.SCULK_SHRIEKER),x,y);}
            case EXPLOSION -> {guiGraphics.renderFakeItem(new ItemStack(Items.TNT_MINECART),x,y);}
            case LIGHTNING -> {guiGraphics.renderFakeItem(new ItemStack(Items.LIGHTNING_ROD),x,y);}
            case GRIND_STONE -> {guiGraphics.renderFakeItem(new ItemStack(Items.GRINDSTONE),x,y);}
            case WIND_CHARGE -> {guiGraphics.renderFakeItem(new ItemStack(Items.WIND_CHARGE),x,y);}
            case ELDER_GUARDIAN -> {guiGraphics.renderFakeItem(new ItemStack(Items.ELDER_GUARDIAN_SPAWN_EGG),x,y);}
        }
    }

    public enum DaSoundsWae{
        NONE,
        BURN,
        CUTTING,
        ELDER_GUARDIAN,
        SHRIEKER,
        FREEZE,
        WIND_CHARGE,
        MACE,
        EXPLOSION,
        LIGHTNING,
        GRIND_STONE;
        public static final Codec<DaSoundsWae> CODEC =
                Codec.STRING.xmap(DaSoundsWae::valueOf, Enum::name);
    }
}