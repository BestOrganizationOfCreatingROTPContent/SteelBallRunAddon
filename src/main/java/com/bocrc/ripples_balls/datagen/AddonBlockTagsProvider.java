package com.bocrc.ripples_balls.datagen;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.init.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class AddonBlockTagsProvider extends BlockTagsProvider {
    public AddonBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, RipplesAddon.MOD_ID, existingFileHelper);
    }

    public static final TagKey<Block> CONTAINS_IRON = createBlockTag("contains_iron");
    // todo implement following tags
    public static final TagKey<Block> GOLDEN_RATIO_REFERENCE = createBlockTag("golden_ratio_reference");
    public static final TagKey<Block> HORIZONTAL = createBlockTag("horizontal");
    public static final TagKey<Block> VERTICAL = createBlockTag("vertical");

    @Override @SuppressWarnings("unchecked")
    protected void addTags(HolderLookup.Provider provider) {
        tag(CONTAINS_IRON)
                .addTags(Tags.Blocks.ORES_IRON, Tags.Blocks.STORAGE_BLOCKS_IRON, Tags.Blocks.STORAGE_BLOCKS_RAW_IRON)
                .addTags(BlockTags.SAND, BlockTags.SOUL_SPEED_BLOCKS, Tags.Blocks.GRAVELS, Tags.Blocks.SANDS, Tags.Blocks.SANDSTONE_BLOCKS, Tags.Blocks.SANDSTONE_SLABS, Tags.Blocks.SANDSTONE_STAIRS)
                .addTags(BlockTags.ANVIL, BlockTags.RAILS, BlockTags.CAULDRONS)
                .add(Blocks.IRON_BARS, Blocks.IRON_BLOCK, Blocks.IRON_DOOR, Blocks.IRON_TRAPDOOR, Blocks.ANCIENT_DEBRIS, Blocks.LODESTONE,
                        Blocks.HOPPER, Blocks.TRIPWIRE_HOOK, Blocks.HEAVY_CORE, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, Blocks.LANTERN,
                        Blocks.SOUL_LANTERN, Blocks.BLAST_FURNACE, Blocks.STONECUTTER, Blocks.SMITHING_TABLE, Blocks.VAULT, Blocks.SPAWNER, Blocks.TRIAL_SPAWNER)
                .add(ModBlocks.SEWING_MACHINE.getKey(), ModBlocks.METEORIC_IRON.getKey(), ModBlocks.METEORITE_CORE.getKey());
    }

    private static TagKey<Block> createBlockTag(String name) {
        return TagKey.create(Registries.BLOCK, RipplesAddon.resLoc(name));
    }
}
