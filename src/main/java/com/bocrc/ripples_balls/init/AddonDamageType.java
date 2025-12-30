package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

public class AddonDamageType {
    public static final ResourceKey<DamageType> ROTTEN = ResourceKey.create(Registries.DAMAGE_TYPE, RipplesAddon.resLoc("rotten"));

}
