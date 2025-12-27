package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.SteelBallRipplesAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public class AddonTags {
    public static class EntityTypes {

        public static final TagKey<EntityType<?>> NO_MEAT = TagKey.create(Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(SteelBallRipplesAddon.MOD_ID,"no_meat"));
    }
}
