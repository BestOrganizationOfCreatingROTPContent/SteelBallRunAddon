package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.ScaryMonstersHitboxPart;
import com.github.standobyte.jojo.client.input.ClientsideAim;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

import java.util.List;

public class ScaryMonstersCarryAbility extends ScaryMonstersPlaceholderAbility {
	public static Vec3 RIDER_SEAT = new Vec3(0, 1.45, -0.35);

	public ScaryMonstersCarryAbility(AbilityType<?> abilityType, AbilityId abilityId) {
		super(abilityType, abilityId, true);
	}

	@Override
	public void writeExtraInput(FriendlyByteBuf serverboundBuf, LivingEntity user, boolean isClientPlayer) {
		ActionTarget target = isClientPlayer ? ClientsideAim.playerAim.getTarget() : ActionTarget.EMPTY;
		serverboundBuf.writeInt(target.getType() == ActionTarget.TargetType.ENTITY && target.getEntity() != null ? target.getEntity().getId() : -1);
	}

	@Override
	public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
		if (level.isClientSide()) return;
		if (!user.getPassengers().isEmpty()) {
			for (Entity passenger : List.copyOf(user.getPassengers())) {
				if (EventHooks.canMountEntity(passenger, user, false)) passenger.stopRiding();
			}
			return;
		}

		if (extraClientInput.readableBytes() < 4) return;
		Entity entity = level.getEntity(extraClientInput.readInt());
		if (entity instanceof ScaryMonstersHitboxPart || !(entity instanceof LivingEntity) || entity == user) return;
		if (entity.isPassenger() || entity.distanceToSqr(user) > 4 * 4) return;

		entity.startRiding(user, true);
	}
}
