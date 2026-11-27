package com.bocrc.ripples_balls.datagen;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import com.github.standobyte.jojo.init.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class AddonItemTagsProvider extends ItemTagsProvider {
    public AddonItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagLookup<Block>> blockTags, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, RipplesAddon.MOD_ID, existingFileHelper);
    }

    public static final TagKey<Item> CONTAINS_IRON = createItemTag("contains_iron");
    // todo implement following tags
    public static final TagKey<Item> GUN = createItemTag("gun");
    // and for this too
    public static final TagKey<Item> ENCHANTABLE_REVOLVER = createEnchantableItemTag("revolver");
    public static final TagKey<Item> ENCHANTABLE_SHOTGUN = createEnchantableItemTag("shotgun");
    public static final TagKey<Item> ENCHANTABLE_WINCHESTER = createEnchantableItemTag("winchester");

    @Override @SuppressWarnings("unchecked")
    protected void addTags(HolderLookup.Provider provider) {
        tag(CONTAINS_IRON)
                .addTags(Tags.Items.INGOTS_IRON, Tags.Items.NUGGETS_IRON, Tags.Items.RAW_MATERIALS_IRON, Tags.Items.BUCKETS, Tags.Items.TOOLS_SHEAR)
                .add(Items.IRON_AXE, Items.IRON_HOE, Items.IRON_PICKAXE, Items.IRON_PICKAXE, Items.IRON_SHOVEL, Items.IRON_SWORD, Items.CROSSBOW, Items.MACE)
                .add(Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, Items.IRON_HORSE_ARMOR)
                .add(Items.COMPASS, Items.FLINT_AND_STEEL, Items.FLINT)
                .add(Items.MINECART, Items.COMMAND_BLOCK_MINECART, Items.FURNACE_MINECART, Items.CHEST_MINECART, Items.HOPPER_MINECART, Items.TNT_MINECART)
                .addTags(Tags.Items.INGOTS_NETHERITE, Tags.Items.ORES_NETHERITE_SCRAP, Tags.Items.CHAINS)
                .add(Items.NETHERITE_AXE, Items.NETHERITE_HOE, Items.NETHERITE_PICKAXE, Items.NETHERITE_PICKAXE, Items.NETHERITE_SHOVEL, Items.NETHERITE_SWORD, Items.NETHERITE_SCRAP)
                .add(Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS)
                .add(Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS)
                .add(ModItems.TOMMY_GUN.getKey(), ModItems.SEWING_NEEDLE.getKey(), ModItems.KNIFE.getKey(), ModItems.METAL_BALL_CROSSBOW.getKey(), ModItems.METAL_BALL.getKey(), ModItems.POLAROID.getKey(), ModItems.WALKMAN.getKey(), ModItems.CASSETTE_BLANK.getKey(), ModItems.CASSETTE_RECORDED.getKey())
                .add(AddonItems.STEEL_BALL.getKey())
                .addTag(ItemTags.ARROWS)
                .addTag(AddonItemTagsProvider.GUN);
    }

    private static TagKey<Item> createItemTag(String name) {
        return TagKey.create(Registries.ITEM, RipplesAddon.resLoc(name));
    }

    private static TagKey<Item> createEnchantableItemTag(String name) {
        return TagKey.create(Registries.ITEM, RipplesAddon.resLoc("enchantable/" + name));
    }
}
