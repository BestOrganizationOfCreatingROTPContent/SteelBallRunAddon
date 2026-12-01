package com.bocrc.ripples_balls.datagen;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.datagen.loot.AddonGlobalLootModifierProvider;
import com.bocrc.ripples_balls.datagen.loot.AddonLootTableSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableProvider.SubProviderEntry;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static com.bocrc.ripples_balls.init.AddonDamageType.DAMAGE_TYPES;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class DataGenerators {


    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        generator.addProvider(event.includeServer(), new AddonRecipeProvider(output, lookupProvider));
        generator.addProvider(event.includeServer(), new AddonAdvancementProvider(output, lookupProvider));
        generator.addProvider(event.includeServer(), DAMAGE_TYPES.makeTagsDatagenProvider(event));

        generator.addProvider(event.includeServer(), new AddonEntityTypeTagsProvider(output, lookupProvider, existingFileHelper));
        AddonBlockTagsProvider blockTags = new AddonBlockTagsProvider(output, lookupProvider, existingFileHelper);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(), new AddonItemTagsProvider(output, lookupProvider, blockTags.contentsGetter(), existingFileHelper));

        generator.addProvider(event.includeServer(), new AddonStandTypeTagsProvider(output, lookupProvider, existingFileHelper));

        generator.addProvider(event.includeServer(), new AddonGlobalLootModifierProvider(output, lookupProvider));
        List<SubProviderEntry> subProviders = List.of(
                new SubProviderEntry(AddonLootTableSubProvider::new, LootContextParamSets.EMPTY)
        );
        generator.addProvider(event.includeServer(), new LootTableProvider(output, Set.of(), subProviders, lookupProvider));
    }
}
