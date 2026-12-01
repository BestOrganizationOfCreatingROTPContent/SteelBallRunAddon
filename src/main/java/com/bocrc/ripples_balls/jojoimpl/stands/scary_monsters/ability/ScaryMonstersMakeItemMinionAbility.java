package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability;

//import com.bocrc.ripples_balls.init.AddonItemComponents;
//import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
//import com.github.standobyte.jojo.client.input.AbilityInputState;
//import com.github.standobyte.jojo.customobjects.EntityWithStandSkin;
//import com.github.standobyte.jojo.powersystem.Power;
//import com.github.standobyte.jojo.powersystem.ability.Ability;
//import com.github.standobyte.jojo.powersystem.ability.AbilityId;
//import com.github.standobyte.jojo.powersystem.ability.AbilityType;
//import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
//import com.github.standobyte.jojo.powersystem.standpower.StandPower;
//import com.github.standobyte.jojo.util.objects_mc.ContainerSlotInput;

//import net.minecraft.client.Minecraft;
//import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//import net.minecraft.core.component.DataComponents;
//import net.minecraft.network.FriendlyByteBuf;
//import net.minecraft.server.level.ServerLevel;
//import net.minecraft.world.entity.LivingEntity;
//import net.minecraft.world.entity.player.Player;
//import net.minecraft.world.inventory.Slot;
//import net.minecraft.world.item.ItemStack;
//import net.minecraft.world.level.Level;
//import net.minecraft.world.phys.Vec3;

//import javax.annotation.Nullable;

//public class ScaryMonstersMakeItemMinionAbility extends Ability {
//	public ScaryMonstersMakeItemMinionAbility(AbilityType<?> abilityType, AbilityId abilityId) {
//		super(abilityType, abilityId);
//		this.usageGroup = AbilityUsageGroup.INVENTORY;
//	}

//	@Override
//	public AbilityInputState cl_abilityInputState(Power<?> context) {
//		AbilityInputState state = super.cl_abilityInputState(context);
//		state.setFlag(AbilityInputState.ONLY_IN_CONTAINER, true);
//		state.setFlag(AbilityInputState.IS_ACTIVE, Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> screen
//				&& screen.getSlotUnderMouse() != null && screen.getSlotUnderMouse().hasItem());
//		return state;
//	}

//	@Override
//	public void writeExtraInput(FriendlyByteBuf serverboundBuf, LivingEntity user, boolean isClientPlayer) {
//		ContainerSlotInput hoveredSlot = isClientPlayer ? ContainerSlotInput.cl_HoveredSlot() : null;
//		if (hoveredSlot != null) {
//			ContainerSlotInput.STREAM_CODEC.encode(serverboundBuf, hoveredSlot);
//		}
//	}

//	@Override
//	public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
//		if (level.isClientSide() || extraClientInput == null || !(user instanceof Player player)) return;
//		ContainerSlotInput slotInput = ContainerSlotInput.STREAM_CODEC.decode(extraClientInput);
//		Slot slot = slotInput.getSlot(player);
//		if (slot == null || !slot.hasItem() || !slot.mayPickup(player)) return;

//		if (slot.getItem().has(AddonItemComponents.DINO_ITEM.get())) return;

//		ItemStack item = slot.remove(1);
//		item.set(AddonItemComponents.DINO_ITEM.get(), EntityWithStandSkin.StandSkinPath.from(StandPower.get(user)));
//		item.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
//		item.set(DataComponents.MAX_STACK_SIZE, 1);
//		if (!slot.hasItem() && slot.mayPlace(item)) {
//			slot.set(item);
//		}
//		else {
//			player.getInventory().placeItemBackInInventory(item);
//		}
//		slot.setChanged();
//	}

//	public static ScaryMonstersMinion spawnDinoItemMinion(ServerLevel level, @Nullable LivingEntity owner, ItemStack dinoItem, Vec3 pos) {
//		ItemStack item = toSourceItem(dinoItem);
//		ScaryMonstersMinion minion = ScaryMonstersMakeMinionAbility.createMinion(level, owner,
//				ScaryMonstersMakeMinionAbility.minionTypeFor(item), pos, owner != null ? owner.getYRot() + 180 : level.random.nextFloat() * 360);
//		minion.standSkin = dinoItem.get(AddonItemComponents.DINO_ITEM.get());
//		minion.sourceItem = item.copyWithCount(1);
//		ScaryMonstersMakeMinionAbility.scaleToItem(minion, item);
//		if (owner != null && !level.noCollision(minion)) {
//			minion.moveTo(owner.getX(), owner.getY(), owner.getZ());
//		}
//		level.addFreshEntity(minion);
//		return minion;
//	}

//	private static ItemStack toSourceItem(ItemStack dinoItem) {
//		ItemStack item = dinoItem.copy();
//		item.remove(AddonItemComponents.DINO_ITEM.get());
//		item.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, item.getPrototype().get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE));
//		item.set(DataComponents.MAX_STACK_SIZE, item.getPrototype().get(DataComponents.MAX_STACK_SIZE));
//		return item;
//	}
//}
