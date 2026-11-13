package com.bocrc.ripples_balls.jojoimpl.body_parts;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.body_parts.client.BodyPartsModelParser;
import com.bocrc.ripples_balls.network.toClient.BodyPartsSyncPacket;
import com.github.standobyte.jojo.adventure.npc.PowerUserMobEntity;
import com.github.standobyte.jojo.entityattachment.SynchronizableEntityData;
import com.github.standobyte.jojo.entityattachment.TickingEntityData;
import com.github.standobyte.jojo.util.functions.ItemUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.*;

public class LivingBodyPartsData implements SynchronizableEntityData, TickingEntityData, INBTSerializable<CompoundTag> {
	private final LivingEntity _entity;
	public final Map<BodyPartType, PartEntry> parts = new EnumMap<>(BodyPartType.class);

	public static class PartEntry {
		public BodyPartStatus status = BodyPartStatus.ATTACHED;
		@Nullable public UUID entityUuid;
		public int clientEntityId = -1;
	}

	public LivingBodyPartsData(LivingEntity entity) {
		_entity = entity;
		for (BodyPartType type : BodyPartType.values()) {
			parts.put(type, new PartEntry());
		}
		addSynchronization(entity);
		addTicking(entity);
	}

	public boolean hasPart(BodyPartType part) {
		return parts.get(part).status == BodyPartStatus.ATTACHED;
	}

	public boolean noLegs() {
		return !hasPart(BodyPartType.LEFT_LEG) && !hasPart(BodyPartType.RIGHT_LEG);
	}

	public boolean hasMissingParts() {
		for (PartEntry entry : parts.values()) {
			if (entry.status != BodyPartStatus.ATTACHED) return true;
		}
		return false;
	}

	public boolean isHandBlocked(InteractionHand hand) {
		HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? _entity.getMainArm() : _entity.getMainArm().getOpposite();
		return !hasPart(BodyPartType.fromArm(arm));
	}

	public void setPartStatus(BodyPartType part, BodyPartStatus status, @Nullable UUID entityUuid) {
		PartEntry entry = parts.get(part);
		entry.status = status;
		entry.entityUuid = entityUuid;
		syncToSelfAndTracking();
	}

	@Nullable
	public SeveredPartEntity detach(BodyPartType part, boolean spawnEntity, boolean canReattach) {
		if (_entity.level().isClientSide() || !canDetach(_entity, part)) return null;

		if (!spawnEntity) {
			setPartStatus(part, canReattach ? BodyPartStatus.DETACHED : BodyPartStatus.MISSING, null);
			return null;
		}
		SeveredPartEntity partEntity = new SeveredPartEntity(_entity.level(), _entity, part);
		double yOffset = _entity.getBbHeight() * (part == BodyPartType.HEAD ? 0.8 : 0.3);
		partEntity.moveTo(_entity.getX(), _entity.getY() + yOffset, _entity.getZ(), _entity.getYRot(), _entity.getXRot());
		_entity.level().addFreshEntity(partEntity);
		setPartStatus(part, BodyPartStatus.DETACHED, partEntity.getUUID());
		playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value());
		return partEntity;
	}

	public void reattach(BodyPartType part) {
		PartEntry entry = parts.get(part);
		if (entry.status == BodyPartStatus.ATTACHED) return;

		if (entry.entityUuid != null && _entity.level() instanceof ServerLevel serverLevel) {
			Entity partEntity = serverLevel.getEntity(entry.entityUuid);
			if (partEntity != null) partEntity.discard();
		}
		setPartStatus(part, BodyPartStatus.ATTACHED, null);
		playSound(SoundEvents.ARMOR_EQUIP_GENERIC.value());
	}

	public void recallParts() {
		if (!(_entity.level() instanceof ServerLevel serverLevel)) return;
		for (PartEntry entry : parts.values()) {
			if (entry.entityUuid != null && serverLevel.getEntity(entry.entityUuid) instanceof SeveredPartEntity partEntity) {
				partEntity.startReturning();
			}
		}
	}

	public boolean heal() {
		if (!(_entity.level() instanceof ServerLevel serverLevel)) return false;
		boolean healed = false;
		for (var entry : parts.entrySet()) {
			PartEntry part = entry.getValue();
			if (part.status == BodyPartStatus.ATTACHED) continue;

			if (part.entityUuid != null) {
				if (serverLevel.getEntity(part.entityUuid) instanceof SeveredPartEntity partEntity) {
					partEntity.startReturning();
					healed = true;
				}
			}
			else if (_entity.getHealth() >= _entity.getMaxHealth() * 0.9F) {
				reattach(entry.getKey());
				return true;
			}
		}
		return healed;
	}

	private void playSound(SoundEvent sound) {
		_entity.level().playSound(null, _entity.getX(), _entity.getY(), _entity.getZ(), sound, SoundSource.PLAYERS, 1, 1);
	}


	@Override
	public void tick() {
		tickLegs();
		if (_entity.level().isClientSide()) return;
		dropItemsFromMissingHands();
		checkPartEntities();
	}

	private void tickLegs() {
		if (noLegs()) {
			if (_entity instanceof Player player) {
				player.setSwimming(true);
				player.setForcedPose(Pose.SWIMMING);
			}
			else {
				_entity.setPose(Pose.SWIMMING);
			}
			_entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 3, false, false, false));
			Vec3 motion = _entity.getDeltaMovement();
			if (motion.y > 0) {
				_entity.setDeltaMovement(motion.x, motion.y * 0.5, motion.z);
			}
			return;
		}

		if (_entity instanceof Player player) {
			if (player.getForcedPose() == Pose.SWIMMING) {
				player.setForcedPose(null);
			}
		}
		else if (_entity.getPose() == Pose.SWIMMING) {
			_entity.setPose(Pose.STANDING);
		}
		if (!hasPart(BodyPartType.LEFT_LEG) || !hasPart(BodyPartType.RIGHT_LEG)) {
			_entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1, false, false, false));
		}
	}

	private void dropItemsFromMissingHands() {
		if (_entity instanceof Player) return;
		for (InteractionHand hand : InteractionHand.values()) {
			if (!isHandBlocked(hand)) continue;
			ItemStack stack = _entity.getItemInHand(hand);
			if (stack.isEmpty()) continue;

			_entity.setItemInHand(hand, ItemStack.EMPTY);
			if (_entity instanceof PowerUserMobEntity mob && mob.playerWrapper != null) {
				mob.asPlayer().getInventory().removeItem(stack);
			}
			ItemEntity item = ItemUtil.dropItem(_entity, stack, true, true);
			if (item != null) _entity.level().addFreshEntity(item);
		}
	}

	private void checkPartEntities() {
		if (_entity.tickCount % 20 != 0) return;
		ServerLevel serverLevel = (ServerLevel) _entity.level();
		boolean changed = false;
		for (PartEntry entry : parts.values()) {
			if (entry.status == BodyPartStatus.DETACHED && entry.entityUuid != null) {
				Entity partEntity = serverLevel.getEntity(entry.entityUuid);
				if (partEntity == null || !partEntity.isAlive()) {
					entry.status = BodyPartStatus.MISSING;
					entry.entityUuid = null;
					changed = true;
				}
			}
		}
		if (changed) {
			syncToSelfAndTracking();
		}
	}


	public void syncToSelfAndTracking() {
		if (_entity.level().isClientSide()) return;
		PacketDistributor.sendToPlayersTrackingEntityAndSelf(_entity, createPacket());
	}

	@Override
	public void syncToTracking(ServerPlayer trackingPlayer) {
		PacketDistributor.sendToPlayer(trackingPlayer, createPacket());
	}

	private BodyPartsSyncPacket createPacket() {
		ServerLevel serverLevel = (ServerLevel) _entity.level();
		BodyPartType[] types = BodyPartType.values();
		BodyPartStatus[] statuses = new BodyPartStatus[types.length];
		int[] partEntityIds = new int[types.length];
		for (BodyPartType type : types) {
			PartEntry entry = parts.get(type);
			statuses[type.ordinal()] = entry.status;
			Entity partEntity = entry.entityUuid != null ? serverLevel.getEntity(entry.entityUuid) : null;
			partEntityIds[type.ordinal()] = partEntity != null ? partEntity.getId() : -1;
		}
		return new BodyPartsSyncPacket(_entity.getId(), statuses, partEntityIds);
	}

	public void cl_update(BodyPartStatus[] statuses, int[] partEntityIds) {
		for (BodyPartType type : BodyPartType.values()) {
			PartEntry entry = parts.get(type);
			entry.status = statuses[type.ordinal()];
			entry.clientEntityId = partEntityIds[type.ordinal()];
		}
		_entity.refreshDimensions();
	}


	@Override
	public CompoundTag serializeNBT(HolderLookup.Provider provider) {
		CompoundTag nbt = new CompoundTag();
		for (var entry : parts.entrySet()) {
			PartEntry part = entry.getValue();
			if (part.status == BodyPartStatus.ATTACHED) continue;

			String name = entry.getKey().name();
			nbt.putByte(name, (byte) part.status.ordinal());
			if (part.entityUuid != null) {
				nbt.putUUID(name + "Entity", part.entityUuid);
			}
		}
		return nbt;
	}

	@Override
	public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
		BodyPartStatus[] statuses = BodyPartStatus.values();
		for (var entry : parts.entrySet()) {
			PartEntry part = entry.getValue();
			String name = entry.getKey().name();
			int status = nbt.getByte(name);
			part.status = status >= 0 && status < statuses.length ? statuses[status] : BodyPartStatus.ATTACHED;
			part.entityUuid = nbt.hasUUID(name + "Entity") ? nbt.getUUID(name + "Entity") : null;
		}
	}


	public static Set<BodyPartType> getDetachableParts(LivingEntity entity) {
		if (entity instanceof SeveredPartEntity) return EnumSet.noneOf(BodyPartType.class);
		if (entity instanceof Player) return EnumSet.allOf(BodyPartType.class);
		if (entity.level().isClientSide()) return BodyPartsModelParser.getDetachableParts(entity);
		return BodyPartsServerData.get(entity.getServer()).getDetachableParts(entity.getType());
	}

	public static boolean canDetach(LivingEntity entity, BodyPartType part) {
		return getDetachableParts(entity).contains(part) && hasPart(entity, part);
	}

	public static boolean hasPart(LivingEntity entity, BodyPartType part) {
		LivingBodyPartsData data = getExisting(entity);
		return data == null || data.hasPart(part);
	}

	public static boolean hasHand(LivingEntity entity, InteractionHand hand) {
		LivingBodyPartsData data = getExisting(entity);
		return data == null || !data.isHandBlocked(hand);
	}

	@Nullable
	public static LivingBodyPartsData getExisting(@Nullable LivingEntity entity) {
		return entity != null && entity.hasData(AddonDataAttachmentTypes.BODY_PARTS) ? entity.getData(AddonDataAttachmentTypes.BODY_PARTS) : null;
	}

	public static LivingBodyPartsData get(LivingEntity entity) {
		return entity.getData(AddonDataAttachmentTypes.BODY_PARTS);
	}
}
