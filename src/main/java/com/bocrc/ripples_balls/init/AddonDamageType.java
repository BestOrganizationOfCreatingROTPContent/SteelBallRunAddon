package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

public class AddonDamageType {
    public static final ResourceKey<DamageType> ROTTEN = ResourceKey.create(Registries.DAMAGE_TYPE, RipplesAddon.resLoc("rotten"));

    public static final ResourceKey<DamageType> SPIN = ResourceKey.create(Registries.DAMAGE_TYPE, RipplesAddon.resLoc("spin"));

    public static final ResourceKey<DamageType> GOLDEN_SPIN = ResourceKey.create(Registries.DAMAGE_TYPE, RipplesAddon.resLoc("golden_spin"));

}
