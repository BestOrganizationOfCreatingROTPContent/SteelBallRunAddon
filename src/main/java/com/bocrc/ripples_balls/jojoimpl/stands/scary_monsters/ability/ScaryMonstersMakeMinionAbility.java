package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersWalkableMinion;
import com.github.standobyte.jojo.client.input.ClientsideAim;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.entity.PartEntity;

import javax.annotation.Nullable;

public class ScaryMonstersMakeMinionAbility extends Ability {
	private static final byte NO_TARGET = 0;
	private static final byte FROM_ENTITY = 2;
	private static final byte FROM_BLOCK = 3;

	public boolean fullForm;

	public ScaryMonstersMakeMinionAbility(AbilityType<?> abilityType, AbilityId abilityId) {
		super(abilityType, abilityId);
	}

	public void initFullForm() {
		fullForm = true;
		spriteName = abilityId.nameInMoveset().replace("_full", "");
		nameTlKey = tlKey(spriteName);
	}

	@Override
	public boolean isAbilityAvailable(Power<?> context) {
		return super.isAbilityAvailable(context) && ScaryMonstersStandSummon.isInFullForm(context.getUser()) == fullForm;
	}

	@Override
	public void writeExtraInput(FriendlyByteBuf serverboundBuf, LivingEntity user, boolean isClientPlayer) {
		if (!isClientPlayer) {
			serverboundBuf.writeByte(NO_TARGET);
			return;
		}

		ActionTarget target = ClientsideAim.playerAim.getTarget();
		switch (target.getType()) {
			case ENTITY -> {
				serverboundBuf.writeByte(FROM_ENTITY);
				serverboundBuf.writeInt(target.getEntity().getId());
			}
			case BLOCK -> {
				serverboundBuf.writeByte(FROM_BLOCK);
				serverboundBuf.writeBlockPos(target.getBlockPos());
			}
			default -> serverboundBuf.writeByte(NO_TARGET);
		}
	}

	@Override
	public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
		if (level.isClientSide() || extraClientInput.readableBytes() < 1) return;
		ServerLevel serverLevel = (ServerLevel) level;

		switch (extraClientInput.readByte()) {
			case FROM_ENTITY -> {
				Entity entity = level.getEntity(extraClientInput.readInt());
				if (entity == null || entity == user || entity instanceof Player || entity instanceof ScaryMonstersMinion
						|| entity instanceof StandEntity || entity instanceof PartEntity<?>) return;
				if (entity.distanceToSqr(user) > 16 * 16) return;

				entity.stopRiding();
				entity.ejectPassengers();
				CompoundTag entityNbt = new CompoundTag();
				if (!entity.save(entityNbt)) return;

				ScaryMonstersMinion minion = createMinion(serverLevel, user, minionTypeFor(entity), entity.position(), entity.getYRot());
				minion.sourceEntity = entityNbt;
				if (entity instanceof LivingEntity living) {
					minion.copyAttributesFrom(living);
					if (entity instanceof Saddleable && minion instanceof ScaryMonstersWalkableMinion walkable) {
						walkable.makeRideable(living);
					}
				}
				if (entity instanceof ItemEntity itemEntity) {
					scaleToItem(minion, itemEntity.getItem());
				}
				else {
					minion.scaleToSource(entity.getBbWidth(), entity.getBbHeight());
				}
				if (entity instanceof Warden) {
					minion.getAttribute(Attributes.SCALE).setBaseValue(Math.min(minion.getAttribute(Attributes.SCALE).getBaseValue() * 1.6, 4));
				}
				entity.discard();
				level.addFreshEntity(minion);
			}
			case FROM_BLOCK -> {
				BlockPos pos = extraClientInput.readBlockPos();
				if (!user.blockPosition().closerThan(pos, 16)) return;
				BlockState state = level.getBlockState(pos);
				if (state.isAir() || state.getBlock() instanceof LiquidBlock || state.getDestroySpeed(level, pos) < 0) return;

				boolean inWater = !level.getFluidState(pos).isEmpty();
				ScaryMonstersMinion minion = createMinion(serverLevel, user,
						inWater ? AddonEntityTypes.SCARY_MONSTERS_SWIMMABLE_MINION.get() : AddonEntityTypes.SCARY_MONSTERS_WALKABLE_MINION.get(),
						Vec3.atBottomCenterOf(pos), user.getYRot() + 180);
				minion.sourceBlock = state;
				VoxelShape shape = state.getShape(level, pos);
				if (shape.isEmpty()) {
					minion.scaleToSource(0.5F, 0.5F);
				}
				else {
					AABB bounds = shape.bounds();
					minion.scaleToSource((float) Math.max(bounds.getXsize(), bounds.getZsize()), (float) bounds.getYsize());
				}
				BlockEntity blockEntity = level.getBlockEntity(pos);
				if (blockEntity != null) {
					if (blockEntity instanceof RandomizableContainerBlockEntity lootContainer) {
						lootContainer.unpackLootTable(user instanceof Player player ? player : null);
					}
					minion.sourceBlockEntity = blockEntity.saveWithoutMetadata(level.registryAccess());
					Clearable.tryClear(blockEntity);
				}
				BlockPos otherHalf = ScaryMonstersMinion.otherHalfPos(state, pos);
				if (otherHalf != null && level.getBlockState(otherHalf).is(state.getBlock())) {
					level.setBlock(otherHalf, level.getFluidState(otherHalf).createLegacyBlock(), ScaryMonstersMinion.SILENT_BLOCK_UPDATE);
				}
				level.setBlock(pos, level.getFluidState(pos).createLegacyBlock(), Block.UPDATE_ALL);
				level.addFreshEntity(minion);
			}
		}
	}

	public static ScaryMonstersMinion createMinion(ServerLevel level, @Nullable LivingEntity user, EntityType<? extends ScaryMonstersMinion> type, Vec3 pos, float yRot) {
		ScaryMonstersMinion minion = type.create(level);
		minion.moveTo(pos.x, pos.y, pos.z, yRot, 0);
		minion.setYHeadRot(yRot);
		minion.setYBodyRot(yRot);
		if (user != null) minion.setOwner(user);
		return minion;
	}

	public static void scaleToItem(ScaryMonstersMinion minion, ItemStack item) {
		if (item.is(ItemTags.FISHES) || item.getItem() instanceof MobBucketItem) {
			minion.scaleToSource(0.5F, 0.3F);
		}
		else {
			minion.scaleToSource(0.25F, 0.25F);
		}
	}

	private static EntityType<? extends ScaryMonstersMinion> minionTypeFor(Entity entity) {
		if (entity instanceof ItemEntity itemEntity) return minionTypeFor(itemEntity.getItem());
		if (entity instanceof FlyingAnimal || entity instanceof FlyingMob || entity instanceof Bat
				|| entity instanceof Allay || entity instanceof Vex || entity instanceof Blaze || entity instanceof WitherBoss) return AddonEntityTypes.SCARY_MONSTERS_FLYABLE_MINION.get();
		if (entity.getType().is(EntityTypeTags.AQUATIC)) return AddonEntityTypes.SCARY_MONSTERS_SWIMMABLE_MINION.get();
		return AddonEntityTypes.SCARY_MONSTERS_WALKABLE_MINION.get();
	}

	public static EntityType<? extends ScaryMonstersMinion> minionTypeFor(ItemStack item) {
		if (item.is(ItemTags.FISHES) || item.getItem() instanceof MobBucketItem) return AddonEntityTypes.SCARY_MONSTERS_SWIMMABLE_MINION.get();
		if (item.is(Items.FEATHER) || item.is(Items.ELYTRA) || item.is(Items.PHANTOM_MEMBRANE)) return AddonEntityTypes.SCARY_MONSTERS_FLYABLE_MINION.get();
		return AddonEntityTypes.SCARY_MONSTERS_WALKABLE_MINION.get();
	}
}
