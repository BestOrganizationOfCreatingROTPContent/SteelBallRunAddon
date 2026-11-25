package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSet;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class AddonTags {
    public static class EntityTypes {
        public static final TagKey<EntityType<?>> NO_MEAT = TagKey.create(Registries.ENTITY_TYPE,
                RipplesAddon.resLoc("no_meat"));

        public static final TagKey<EntityType<?>> GOLDEN_RATIO_REFERENCE = TagKey.create(Registries.ENTITY_TYPE,
                RipplesAddon.resLoc("golden_ratio_reference"));

        public static final TagKey<EntityType<?>> WIND_CHARGE = TagKey.create(Registries.ENTITY_TYPE,
                RipplesAddon.resLoc("wind_charge"));

        public static final TagKey<EntityType<?>> CONTAINS_IRON = TagKey.create(Registries.ENTITY_TYPE,
                RipplesAddon.resLoc("contains_iron"));
    }

    public static class Clothes {
        public static final TagKey<ClothesSet> HORSE = TagKey.create(JojoRegistries.CLOTHES_SETS_REG_KEY,
                RipplesAddon.resLoc("horse"));
        public static final TagKey<ClothesSet> MULE = TagKey.create(JojoRegistries.CLOTHES_SETS_REG_KEY,
                RipplesAddon.resLoc("mule"));
        public static final TagKey<ClothesSet> CAMEL = TagKey.create(JojoRegistries.CLOTHES_SETS_REG_KEY,
                RipplesAddon.resLoc("camel"));
        public static final TagKey<ClothesSet> PIG = TagKey.create(JojoRegistries.CLOTHES_SETS_REG_KEY,
                RipplesAddon.resLoc("pig"));
    }

    public static class Blocks{

        public static final TagKey<Block> CS_HORIZONTAL = TagKey.create(Registries.BLOCK ,
                RipplesAddon.resLoc("horizontal"));

        public static final TagKey<Block> CS_VERTICAL = TagKey.create(Registries.BLOCK ,
                RipplesAddon.resLoc("vertical"));

        public static final TagKey<Block> GOLDEN_RATIO_REFERENCE = TagKey.create(Registries.BLOCK ,
                RipplesAddon.resLoc("golden_ratio_reference"));

        public static final TagKey<Block> CONTAINS_IRON = TagKey.create(Registries.BLOCK,
                RipplesAddon.resLoc("contains_iron"));
    }
    
    public static class Items {
        public static final TagKey<Item> GUN = TagKey.create(Registries.ITEM,
                RipplesAddon.resLoc("gun"));

        public static final TagKey<Item> CONTAINS_IRON = TagKey.create(Registries.ITEM,
                RipplesAddon.resLoc("contains_iron"));
    }
}
