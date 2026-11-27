package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.core.JojoMod;
import com.github.standobyte.jojo.init.ModDamageTypes;
import com.github.standobyte.jojo.init.TagHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.neoforge.common.Tags;

public class AddonDamageType {
    public static final TagHelper<DamageType> DAMAGE_TYPES = new TagHelper<>(RipplesAddon.MOD_ID, Registries.DAMAGE_TYPE);

    public static final ResourceKey<DamageType> ROTTEN = DAMAGE_TYPES.withTags(RipplesAddon.resLoc("rotten"),
            DamageTypeTags.ALWAYS_HURTS_ENDER_DRAGONS,
            DamageTypeTags.BYPASSES_ENCHANTMENTS,
            DamageTypeTags.PANIC_CAUSES,
            Tags.DamageTypes.IS_ENVIRONMENT);

    public static final ResourceKey<DamageType> STAND_EXPLOSION = DAMAGE_TYPES.withTags(RipplesAddon.resLoc("stand_explosion"),
            ModDamageTypes.CAN_HURT_STANDS,
            ModDamageTypes.ARMOR_BREAK_COOLDOWN,
            ModDamageTypes.ADDS_RESOLVE,
            DamageTypeTags.BYPASSES_COOLDOWN,
            DamageTypeTags.BYPASSES_ENCHANTMENTS,
            DamageTypeTags.ALWAYS_HURTS_ENDER_DRAGONS,
            DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES,
            DamageTypeTags.IS_EXPLOSION,
            Tags.DamageTypes.IS_ENVIRONMENT);

    public static final ResourceKey<DamageType> EXPLOSION = DAMAGE_TYPES.withTags(RipplesAddon.resLoc("explosion"),
            DamageTypeTags.BYPASSES_COOLDOWN,
            DamageTypeTags.IS_EXPLOSION,
            DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES,
            Tags.DamageTypes.IS_ENVIRONMENT);

    public static final ResourceKey<DamageType> INFINITE_ROTATION = DAMAGE_TYPES.withTags(RipplesAddon.resLoc("infinite_rotation"),
            ModDamageTypes.CAN_HURT_STANDS,
            DamageTypeTags.BYPASSES_INVULNERABILITY,
            DamageTypeTags.BYPASSES_ARMOR,
            DamageTypeTags.BYPASSES_SHIELD,
            DamageTypeTags.BYPASSES_COOLDOWN,
            DamageTypeTags.BYPASSES_ENCHANTMENTS,
            DamageTypeTags.BYPASSES_RESISTANCE,
            DamageTypeTags.BYPASSES_EFFECTS,
            DamageTypeTags.ALWAYS_HURTS_ENDER_DRAGONS);

    public static final ResourceKey<DamageType> SPIN = ResourceKey.create(Registries.DAMAGE_TYPE, RipplesAddon.resLoc("spin"));

    public static final ResourceKey<DamageType> GOLDEN_SPIN = ResourceKey.create(Registries.DAMAGE_TYPE, RipplesAddon.resLoc("golden_spin"));

    public static final ResourceKey<DamageType> RAIN = DAMAGE_TYPES.withTags(RipplesAddon.resLoc("rain"),
            DamageTypeTags.ALWAYS_HURTS_ENDER_DRAGONS,
            DamageTypeTags.BYPASSES_ENCHANTMENTS,
            DamageTypeTags.PANIC_CAUSES,
            Tags.DamageTypes.IS_ENVIRONMENT);

    public static final ResourceKey<DamageType> ABSORB = DAMAGE_TYPES.withTags(RipplesAddon.resLoc("absorb"),
            ModDamageTypes.ADDS_RESOLVE,
            ModDamageTypes.ARMOR_BREAK_COOLDOWN,
            ModDamageTypes.CAN_HURT_STANDS,
            DamageTypeTags.PANIC_CAUSES,
            DamageTypeTags.BYPASSES_SHIELD,
            DamageTypeTags.NO_KNOCKBACK,
            Tags.DamageTypes.IS_ENVIRONMENT);
}
