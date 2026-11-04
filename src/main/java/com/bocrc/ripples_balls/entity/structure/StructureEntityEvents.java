package com.bocrc.ripples_balls.entity.structure;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class StructureEntityEvents {
	@SubscribeEvent
	public static void onPlace(BlockEvent.EntityPlaceEvent event) {
		if (event.getLevel() instanceof Level level && StructureEntity.isEditBlocked(level, event.getPos())) event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onBreak(BlockEvent.BreakEvent event) {
		if (StructureEntity.isEditBlocked(event.getPlayer().level(), event.getPos())) event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
		if (!StructureEntity.isEditBlocked(event.getLevel(), event.getPos()) && !StructureEntity.isEditBlocked(event.getLevel(), event.getPos().relative(event.getFace()))) return;
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.FAIL);
	}

	@SubscribeEvent
	public static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
		if (StructureEntity.isEditBlocked(event.getLevel(), event.getPos())) event.setCanceled(true);
	}
}
