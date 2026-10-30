package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import com.github.standobyte.jojo.client.input.AbilityInputState;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.util.objects_mc.ContainerSlotInput;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ScaryMonstersMakeItemMinionAbility extends Ability {
	public ScaryMonstersMakeItemMinionAbility(AbilityType<?> abilityType, AbilityId abilityId) {
		super(abilityType, abilityId);
		this.usageGroup = AbilityUsageGroup.INVENTORY;
	}

	@Override
	public AbilityInputState cl_abilityInputState(Power<?> context) {
		AbilityInputState state = super.cl_abilityInputState(context);
		state.setFlag(AbilityInputState.ONLY_IN_CONTAINER, true);
		state.setFlag(AbilityInputState.IS_ACTIVE, Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> screen
				&& screen.getSlotUnderMouse() != null && screen.getSlotUnderMouse().hasItem());
		return state;
	}

	@Override
	public void writeExtraInput(FriendlyByteBuf serverboundBuf, LivingEntity user, boolean isClientPlayer) {
		ContainerSlotInput hoveredSlot = isClientPlayer ? ContainerSlotInput.cl_HoveredSlot() : null;
		if (hoveredSlot != null) {
			ContainerSlotInput.STREAM_CODEC.encode(serverboundBuf, hoveredSlot);
		}
	}

	@Override
	public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
		if (level.isClientSide() || extraClientInput == null || !(user instanceof Player player)) return;
		ContainerSlotInput slotInput = ContainerSlotInput.STREAM_CODEC.decode(extraClientInput);
		Slot slot = slotInput.getSlot(player);
		if (slot == null || !slot.hasItem() || !slot.mayPickup(player)) return;

		ItemStack item = slot.remove(1);
		slot.setChanged();
		Vec3 inFront = user.position().add(Vec3.directionFromRotation(0, user.getYRot()).scale(1.5));
		ScaryMonstersMinion minion = ScaryMonstersMakeMinionAbility.createMinion((ServerLevel) level, user,
				ScaryMonstersMakeMinionAbility.minionTypeFor(item), inFront, user.getYRot() + 180);
		minion.sourceItem = item;
		ScaryMonstersMakeMinionAbility.scaleToItem(minion, item);
		if (!level.noCollision(minion)) {
			minion.moveTo(user.getX(), user.getY(), user.getZ());
		}
		level.addFreshEntity(minion);
	}
}
