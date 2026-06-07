package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.AddonItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ServerItemCooldowns;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ServerItemCooldowns.class)
public class ServerItemCooldownsMixin extends ItemCooldowns {
    @Shadow
    @Final
    private ServerPlayer player;

    @Override
    public void addCooldown(Item item, int ticks) {
        AttributeInstance instance = this.player.getAttribute(AddonItems.BASE_ITEM_COOLDOWN);
        if (instance != null) {
            ticks = (int)(ticks * instance.getValue());
        }
        super.addCooldown(item, ticks);
    }
}
