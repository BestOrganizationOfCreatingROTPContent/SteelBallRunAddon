package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersCarryAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersMakeItemMinionAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.ScaryMonstersHitboxPart;
import com.github.standobyte.jojo.powersystem.ability.cooldown.AbilityCooldownTracker;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class ScaryMonstersEvents {
	public static final EntityDimensions FULL_FORM_SIZE = EntityDimensions.scalable(1.0F, 2.0F).withEyeHeight(1.85F);
	public static final EntityDimensions FULL_FORM_CROUCH_SIZE = EntityDimensions.scalable(1.0F, 1.7F).withEyeHeight(1.55F);
	public static final EntityDimensions FULL_FORM_SWIM_SIZE = EntityDimensions.scalable(0.9F, 0.9F).withEyeHeight(0.6F);
	public static final EntityDimensions FULL_FORM_SLEEP_SIZE = EntityDimensions.scalable(1.0F, 0.6F).withEyeHeight(0.3F);

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void placeHitboxParts(EntityTickEvent.Post event) {
		if (event.getEntity() instanceof Player player && player.getParts() instanceof ScaryMonstersHitboxPart[] parts) {
			ScaryMonstersHitboxPart.tickParts(player, parts); // don't move this to PlayerMixin or ticks because of ROTP abilitties
		}
	}

	@SubscribeEvent
	public static void turnDinoItemsIntoMinions(EntityTickEvent.Post event) {
		if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        switch (event.getEntity()) {
            case ItemEntity itemEntity -> {
                if (!itemEntity.getItem().has(AddonItemComponents.DINO_ITEM.get())) {
					return;
				}
                var minion = ScaryMonstersMakeItemMinionAbility.spawnDinoItemMinion(level, itemEntity.getOwner() instanceof LivingEntity thrower ? thrower : null, itemEntity.getItem(), itemEntity.position());
                minion.setDeltaMovement(itemEntity.getDeltaMovement());
                itemEntity.discard();
            }
            case Projectile projectile -> {
                ItemStack stack = projectile instanceof AbstractArrow arrow ? arrow.getPickupItemStackOrigin() : projectile instanceof ItemSupplier supplier ? supplier.getItem() : ItemStack.EMPTY;
                if (!stack.has(AddonItemComponents.DINO_ITEM.get())) return;
                var minion = ScaryMonstersMakeItemMinionAbility.spawnDinoItemMinion(level, projectile.getOwner() instanceof LivingEntity shooter ? shooter : null, stack, projectile.position());
                minion.setDeltaMovement(projectile.getDeltaMovement());
                projectile.discard();
            }
            case LivingEntity holder -> {
                for (InteractionHand hand : InteractionHand.values()) {
                    ItemStack stack = holder.getItemInHand(hand);
                    if (!stack.has(AddonItemComponents.DINO_ITEM.get())) continue;
                    Vec3 inFront = holder.position().add(Vec3.directionFromRotation(0, holder.getYRot()).scale(1.5));
                    ScaryMonstersMakeItemMinionAbility.spawnDinoItemMinion(level, holder, stack, inFront);
                    stack.shrink(1);
                    holder.swing(hand, true);
                }
            }
            default -> {}
        }
	}

	@SubscribeEvent
	public static void syncCreativeFlying(PlayerTickEvent.Post event) {
		Player player = event.getEntity();
		if (player.level().isClientSide()) return;
		boolean flying = player.getAbilities().flying;
		if (player.getData(AddonDataAttachmentTypes.CREATIVE_FLYING) != flying)
			player.setData(AddonDataAttachmentTypes.CREATIVE_FLYING, flying);
	}

	@SubscribeEvent
	public static void fullFormSize(EntityEvent.Size event) {
		if (!(event.getEntity() instanceof Player player) || !player.isAddedToLevel()) return;
		if (!ScaryMonstersStandSummon.isInFullForm(player)) return;

		switch (event.getPose()) {
			case STANDING -> event.setNewSize(FULL_FORM_SIZE);
			case CROUCHING -> event.setNewSize(FULL_FORM_CROUCH_SIZE);
			case SWIMMING, FALL_FLYING, SPIN_ATTACK -> event.setNewSize(FULL_FORM_SWIM_SIZE);
			case SLEEPING -> event.setNewSize(FULL_FORM_SLEEP_SIZE);
			default -> {}
		}
	}

	@SubscribeEvent
	public static void fullFormMount(EntityMountEvent event) {
		if (event.getLevel().isClientSide()) return;

		if (event.isMounting() && event.getEntityMounting() instanceof LivingEntity rider && ScaryMonstersStandSummon.isInFullForm(rider)) {
			event.setCanceled(true);
		}
		else if (event.isDismounting() && event.getEntityBeingMounted() instanceof LivingEntity dino) {
			StandPower standPower = StandPower.get(dino);
			if (standPower != null && standPower.getAbility("sm_carry") instanceof ScaryMonstersCarryAbility carry) {
				AbilityCooldownTracker.setCooldown(dino, carry.getAbilityId(), 100);
			}
		}
	}
}
