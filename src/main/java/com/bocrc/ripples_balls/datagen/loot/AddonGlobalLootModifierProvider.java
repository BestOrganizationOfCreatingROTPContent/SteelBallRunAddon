package com.bocrc.ripples_balls.datagen.loot;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.AddTableLootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import java.util.concurrent.CompletableFuture;

public class AddonGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public AddonGlobalLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, RipplesAddon.MOD_ID);
    }

    @Override
    protected void start() {
        // Moved to gameplayEventHandler
        // addCorpseItem(AddonItems.SAINTS_LEFT_ARM.getId().getPath(), BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY);
        // addCorpseItem(AddonItems.SAINTS_LEFT_ARM.getId().getPath(), BuiltInLootTables.DESERT_WELL_ARCHAEOLOGY);

        addCorpseItem(AddonItems.SAINTS_HEART.getId().getPath(), BuiltInLootTables.DESERT_PYRAMID);

        addCorpseItem(AddonItems.SAINTS_EYE.getId().getPath() + "s", BuiltInLootTables.RUINED_PORTAL);

        addCorpseItem(AddonItems.SAINTS_SPINE.getId().getPath(), BuiltInLootTables.PILLAGER_OUTPOST);

        // moved to HeroGiftMixing or however it is named
        // addCorpseItem(AddonItems.SAINTS_RIGHT_ARM.getId().getPath(), BuiltInLootTables.CLERIC_GIFT); // ts doesn't work, perhaps luck attribute doesn't allow generation when there is no player's luck
        addCorpseItem(AddonItems.SAINTS_RIGHT_ARM.getId().getPath(), BuiltInLootTables.TRIAL_CHAMBERS_REWARD_RARE);

        addCorpseItem(AddonItems.SAINTS_LEFT_LEG.getId().getPath(), BuiltInLootTables.WOODLAND_MANSION);
        addCorpseItem(AddonItems.SAINTS_LEFT_LEG.getId().getPath(), BuiltInLootTables.ABANDONED_MINESHAFT);

        addCorpseItem(AddonItems.SAINTS_BODY.getId().getPath(), BuiltInLootTables.BASTION_HOGLIN_STABLE);
        addCorpseItem(AddonItems.SAINTS_BODY.getId().getPath(), BuiltInLootTables.BASTION_BRIDGE);
        addCorpseItem(AddonItems.SAINTS_BODY.getId().getPath(), BuiltInLootTables.BASTION_OTHER);
        addCorpseItem(AddonItems.SAINTS_BODY.getId().getPath(), BuiltInLootTables.BASTION_TREASURE);

        addCorpseItem(AddonItems.SAINTS_SKULL.getId().getPath(), BuiltInLootTables.ANCIENT_CITY);

        addCorpseItem(AddonItems.SAINTS_RIGHT_LEG.getId().getPath(), BuiltInLootTables.JUNGLE_TEMPLE);
    }

    private void addCorpseItem(String name, ResourceKey<LootTable> lootTable) {
        String prefix = "saints_corpse/";
        LootItemCondition[] conditions = new LootItemCondition[] { LootTableIdCondition.builder(lootTable.location()).build() };
        ResourceKey<LootTable> registry = ResourceKey.create(Registries.LOOT_TABLE, RipplesAddon.resLoc(prefix + name));
        add(prefix + name, new AddTableLootModifier(conditions, registry));
    }
}
