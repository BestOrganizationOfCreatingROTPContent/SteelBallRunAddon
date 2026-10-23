package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;

public class AddonTags {
    public static class EntityTypes {
        public static final TagKey<EntityType<?>> NO_MEAT = TagKey.create(Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(RipplesAddon.MOD_ID,"no_meat"));

        public static final TagKey<EntityType<?>> GOLDEN_RATIO_REFERENCE = TagKey.create(Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(RipplesAddon.MOD_ID,"golden_ratio_reference"));
    }

    public static class Blocks {

        public static final TagKey<Block> CS_HORIZONTAL = TagKey.create(Registries.BLOCK ,
                ResourceLocation.fromNamespaceAndPath(RipplesAddon.MOD_ID,"horizontal"));

        public static final TagKey<Block> CS_VERTICAL = TagKey.create(Registries.BLOCK ,
                ResourceLocation.fromNamespaceAndPath(RipplesAddon.MOD_ID,"vertical"));

        public static final TagKey<Block> GOLDEN_RATIO_REFERENCE = TagKey.create(Registries.BLOCK ,
                ResourceLocation.fromNamespaceAndPath(RipplesAddon.MOD_ID,"golden_ratio_reference"));

    }
}
