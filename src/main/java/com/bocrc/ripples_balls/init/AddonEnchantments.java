package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

public class AddonEnchantments {
    // revolver-emperor
    public static final ResourceKey<Enchantment> DEADEYE = key("deadeye");
    // more knockback for shotgun
    public static final ResourceKey<Enchantment> KICKBACK = key("kickback");
    // fast reload for winchester
    public static final ResourceKey<Enchantment> FAST_RELOAD = key("fast_reload");

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, RipplesAddon.resLoc(name));
    }

    public static int getLevel(ItemStack stack, ResourceKey<Enchantment> enchantment, Level level) {
        return EnchantmentHelper.getItemEnchantmentLevel(level.registryAccess().holderOrThrow(enchantment), stack);
    }
}
