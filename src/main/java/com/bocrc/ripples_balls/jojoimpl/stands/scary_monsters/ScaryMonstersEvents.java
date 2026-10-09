package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters;

import com.bocrc.ripples_balls.RipplesAddon;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class ScaryMonstersEvents {
	public static final EntityDimensions FULL_FORM_SIZE = EntityDimensions.scalable(1.0F, 2.0F).withEyeHeight(1.85F);
	public static final EntityDimensions FULL_FORM_CROUCH_SIZE = EntityDimensions.scalable(1.0F, 1.7F).withEyeHeight(1.55F);

	@SubscribeEvent
	public static void fullFormSize(EntityEvent.Size event) {
		if (!(event.getEntity() instanceof Player player) || !player.isAddedToLevel()) return;
		if (!ScaryMonstersStandSummon.isInFullForm(player)) return;

		switch (event.getPose()) {
			case STANDING -> event.setNewSize(FULL_FORM_SIZE);
			case CROUCHING -> event.setNewSize(FULL_FORM_CROUCH_SIZE);
			default -> {}
		}
	}
}
