package com.bocrc.ripples_balls.jojoimpl.body_parts;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.subsystems.entity_playerwrapper.EntityAsPlayerWrapper;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class BodyPartsEvents {
	@SubscribeEvent
	public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
		cancelWithoutHand(event, event.getEntity(), event.getHand());
	}

	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		cancelWithoutHand(event, event.getEntity(), event.getHand());
	}

	@SubscribeEvent
	public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
		cancelWithoutHand(event, event.getEntity(), event.getHand());
	}

	@SubscribeEvent
	public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
		cancelWithoutHand(event, event.getEntity(), event.getHand());
	}

	@SubscribeEvent
	public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
		cancelWithoutHand(event, event.getEntity(), InteractionHand.MAIN_HAND);
	}

	@SubscribeEvent
	public static void onPlayerAttack(AttackEntityEvent event) {
		cancelWithoutHand(event, event.getEntity(), InteractionHand.MAIN_HAND);
	}

	private static void cancelWithoutHand(ICancellableEvent event, Player player, InteractionHand hand) {
		LivingBodyPartsData data = LivingBodyPartsData.getExisting(player);
		if (data != null && data.isHandBlocked(hand)) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onPseudoPlayerItemPickup(ItemEntityPickupEvent.Pre event) {
		if (event.getPlayer() instanceof EntityAsPlayerWrapper wrapper && wrapper.getEntity() instanceof LivingEntity mob
				&& !LivingBodyPartsData.hasHand(mob, InteractionHand.MAIN_HAND)) {
			event.setCanPickup(TriState.FALSE);
		}
	}

	// TODO find a better way to stop jump
	@SubscribeEvent
	public static void onLivingJump(LivingEvent.LivingJumpEvent event) {
		LivingEntity entity = event.getEntity();
		LivingBodyPartsData data = LivingBodyPartsData.getExisting(entity);
		if (data == null) return;

		if (data.noLegs()) {
			entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.5, 0, 0.5));
		}
		else if (!data.hasPart(BodyPartType.LEFT_LEG) || !data.hasPart(BodyPartType.RIGHT_LEG)) {
			entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.8, 0.7, 0.8));
		}
	}

	@SubscribeEvent
	public static void onEntitySize(EntityEvent.Size event) {
		if (event.getPose() != Pose.SWIMMING || event.getEntity() instanceof Player || !(event.getEntity() instanceof LivingEntity entity)) return;
		LivingBodyPartsData data = LivingBodyPartsData.getExisting(entity);
		if (data == null || !data.noLegs()) return;

		EntityDimensions size = event.getNewSize();
		float height = Math.min(size.width(), size.height() * 0.5F);
		EntityDimensions lyingSize = size.fixed() ? EntityDimensions.fixed(size.width(), height) : EntityDimensions.scalable(size.width(), height);
		event.setNewSize(lyingSize.withEyeHeight(height * 0.85F));
	}
}
