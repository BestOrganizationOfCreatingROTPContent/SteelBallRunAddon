package com.bocrc.ripples_balls.datagen.loot;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.item.CorpsePartItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.LimitCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

public class AddonLootTableSubProvider implements LootTableSubProvider {
    public AddonLootTableSubProvider(HolderLookup.Provider lookupProvider) {

    }

    @Override
    public void generate(@NotNull BiConsumer<ResourceKey<LootTable>, LootTable.Builder> biConsumer) {
        addCorpseLootTable(biConsumer, AddonItems.SAINTS_BODY);
        addCorpseLootTable(biConsumer, AddonItems.SAINTS_EYE);
        addCorpseLootTable(biConsumer, AddonItems.SAINTS_HEART);
        addCorpseLootTable(biConsumer, AddonItems.SAINTS_LEFT_ARM);
        addCorpseLootTable(biConsumer, AddonItems.SAINTS_LEFT_LEG);
        addCorpseLootTable(biConsumer, AddonItems.SAINTS_RIGHT_ARM);
        addCorpseLootTable(biConsumer, AddonItems.SAINTS_RIGHT_LEG);
        addCorpseLootTable(biConsumer, AddonItems.SAINTS_SKULL);
        addCorpseLootTable(biConsumer, AddonItems.SAINTS_SPINE);
    }

    private static void addLootTable(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> consumer, String name, LootTable.Builder lootTable) {
        consumer.accept(ResourceKey.create(Registries.LOOT_TABLE, RipplesAddon.resLoc(name)), lootTable);
    }

    private static void addCorpseLootTable(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> consumer, DeferredItem<CorpsePartItem> item) {
        int itemsCount = item == AddonItems.SAINTS_EYE? 2: 1;

        String prefix = "saints_corpse/";
        String postfix = itemsCount > 1? "s": "";
        String fullName = prefix + item.getId().getPath() + postfix;

        addLootTable(consumer, fullName,
                LootTable.lootTable()
                .withPool(LootPool.lootPool()
                    .add(
                        LootItem.lootTableItem(item.get())
                        .setQuality(2)
                        .setWeight(1)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, itemsCount)))
                        .apply(LimitCount.limitCount(IntRange.upperBound(itemsCount)))
                    )
                    .add(
                        EmptyLootItem.emptyItem()
                        .setWeight(10)
                    )
                ));
    }
}
