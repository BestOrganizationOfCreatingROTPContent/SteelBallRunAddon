package com.bocrc.ripples_balls.jojoimpl.body_parts;

import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

import javax.annotation.Nullable;

import org.jetbrains.annotations.ApiStatus;

import com.bocrc.ripples_balls.init.AddonEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SeveredPartEntity extends PathfinderMob {
	private static final EntityDataAccessor<Byte> PART_TYPE = SynchedEntityData.defineId(SeveredPartEntity.class, EntityDataSerializers.BYTE);
	private static final EntityDataAccessor<Boolean> RETURNING = SynchedEntityData.defineId(SeveredPartEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> CARRIED = SynchedEntityData.defineId(SeveredPartEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(SeveredPartEntity.class, EntityDataSerializers.OPTIONAL_UUID);
	private static final EntityDataAccessor<Integer> OWNER_ID = SynchedEntityData.defineId(SeveredPartEntity.class, EntityDataSerializers.INT);

	private final FlyingPathNavigation _flyingNavigation;
	private final FlyingMoveControl _flyingMoveControl;
	private final GroundPathNavigation _groundNavigation;
	private final MoveControl _groundMoveControl;

	public SeveredPartEntity(EntityType<? extends SeveredPartEntity> type, Level level) {
		super(type, level);
		_flyingNavigation = new FlyingPathNavigation(this, level);
		_flyingMoveControl = new FlyingMoveControl(this, 20, true);
		_groundNavigation = new GroundPathNavigation(this, level);
		_groundMoveControl = new MoveControl(this);
		moveControl = _groundMoveControl;
		navigation = _groundNavigation;
	}

	public SeveredPartEntity(Level level, LivingEntity owner, BodyPartType partType) {
		this(AddonEntityTypes.SEVERED_PART.get(), level);
		setOwner(owner);
		entityData.set(PART_TYPE, (byte) partType.ordinal());
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(PART_TYPE, (byte) 0);
		builder.define(RETURNING, false);
		builder.define(CARRIED, false);
		builder.define(OWNER_UUID, Optional.empty());
		builder.define(OWNER_ID, -1);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(1, new ReturnToOwnerGoal(this, 1.6));
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 10)
				.add(Attributes.FLYING_SPEED, 0.8)
				.add(Attributes.MOVEMENT_SPEED, 0.25);
	}

	public BodyPartType getPartType() {
		BodyPartType[] types = BodyPartType.values();
		int ordinal = entityData.get(PART_TYPE);
		return ordinal >= 0 && ordinal < types.length ? types[ordinal] : BodyPartType.HEAD;
	}

	private static final EntityDimensions HEAD_SIZE = EntityDimensions.scalable(0.5F, 0.5F);
	private static final EntityDimensions LIMB_SIZE = EntityDimensions.scalable(0.6F, 0.3F);
	@Override
	protected EntityDimensions getDefaultDimensions(Pose pose) {
		return getPartType() == BodyPartType.HEAD ? HEAD_SIZE : LIMB_SIZE;
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
		super.onSyncedDataUpdated(key);
		if (PART_TYPE.equals(key)) {
			refreshDimensions();
		}
	}

	@Override
	public AABB getBoundingBoxForCulling() {
		return super.getBoundingBoxForCulling().inflate(0.5);
	}


	public boolean isReturning() {
		return entityData.get(RETURNING);
	}

	private int _returnStartTick = -1;
	public void startReturning() {
		setReturning(true);
		_returnStartTick = tickCount;
	}

	private void setReturning(boolean returning) {
		entityData.set(RETURNING, returning);
		navigation = returning ? _flyingNavigation : _groundNavigation;
		moveControl = returning ? _flyingMoveControl : _groundMoveControl;
		setNoGravity(returning);
		if (!returning) {
			_returnStartTick = -1;
			_flyingNavigation.stop();
			setXxa(0);
			setYya(0);
			setZza(0);
		}
	}

	public boolean isCarried() {
		return entityData.get(CARRIED);
	}

	@Override
	public Vec3 getLightProbePosition(float partialTicks) {
		return getVehicle() != null && !isCarried() ? getVehicle().getLightProbePosition(partialTicks) : super.getLightProbePosition(partialTicks);
	}

	@Nullable
	public LivingEntity getOwner() {
		if (level().isClientSide()) {
			if (level().getEntity(entityData.get(OWNER_ID)) instanceof LivingEntity living) return living;
			return entityData.get(OWNER_UUID).map(uuid -> level().getPlayerByUUID(uuid)).orElse(null);
		}
		return entityData.get(OWNER_UUID)
				.map(uuid -> ((ServerLevel) level()).getEntity(uuid) instanceof LivingEntity living ? living : null)
				.orElse(null);
	}

	private void setOwner(LivingEntity owner) {
		entityData.set(OWNER_UUID, Optional.of(owner.getUUID()));
		entityData.set(OWNER_ID, owner.getId());
	}

	public void reattach() {
		LivingEntity owner = getOwner();
		if (owner == null) return;
		LivingBodyPartsData.get(owner).reattach(getPartType());
		discard();
	}


	@Nullable
	public LivingEntity getCarrier() {
		return isCarried() && getVehicle() instanceof LivingEntity living ? living : null;
	}

	@Override
	public void rideTick() {
		super.rideTick();
		LivingEntity carrier = getCarrier();
		if (carrier != null) {
			Vec3 offset = carryOffset(carrier);
			setPos(carrier.getX() + offset.x, carrier.getY() + offset.y, carrier.getZ() + offset.z);
			setYRot(carrier.yBodyRot);
			setYHeadRot(carrier.getYHeadRot());
		}
	}

	private static Vec3 carryOffset(LivingEntity carrier) {
		HumanoidArm offHand = carrier.getMainArm().getOpposite();
		float width = carrier.getBbWidth();
		return new Vec3(width * (offHand == HumanoidArm.LEFT ? 0.55 : -0.55), carrier.getBbHeight() * 0.35, width * 0.75)
				.yRot(-carrier.yBodyRot * Mth.DEG_TO_RAD);
	}

	public void releaseFromCarrier(@Nullable Vec3 throwMotion) {
		stopRiding();
		setDeltaMovement(throwMotion != null ? throwMotion : Vec3.ZERO);
		hasImpulse = true;
	}

	@Override
	public void stopRiding() {
		LivingEntity carrier = getCarrier();
		super.stopRiding();
		entityData.set(CARRIED, false);
		if (carrier instanceof ServerPlayer player) {
			player.connection.send(new ClientboundSetPassengersPacket(player));
		}
		if (carrier != null) {
			Vec3 pos = carrier.position().add(carryOffset(carrier));
			if (!level().noCollision(this, getDimensions(getPose()).makeBoundingBox(pos))) {
				pos = carrier.position();
			}
			moveTo(pos.x, pos.y, pos.z, carrier.yBodyRot, 0);
		}
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (player == getOwner()) {
			if (!level().isClientSide()) {
				reattach();
			}
			return InteractionResult.sidedSuccess(level().isClientSide());
		}

		if (hand != InteractionHand.MAIN_HAND || player.isShiftKeyDown() || isPassenger()) return super.mobInteract(player, hand);

		if (!LivingBodyPartsData.hasPart(player, BodyPartType.fromArm(player.getMainArm().getOpposite()))) {
			if (level().isClientSide()) {
				player.displayClientMessage(Component.translatable("ripples_balls.body_part.cant_pickup.no_arm"), true);
			}
			return InteractionResult.FAIL;
		}
		if (!player.getOffhandItem().isEmpty()) {
			if (level().isClientSide()) {
				player.displayClientMessage(Component.translatable("ripples_balls.body_part.carry.offhand", getDisplayName()), true);
			}
			return InteractionResult.FAIL;
		}
		if (startRiding(player, true)) {
			entityData.set(CARRIED, true);
			if (!level().isClientSide()) {
				player.displayClientMessage(Component.translatable("ripples_balls.body_part.hint.release",
						Component.keybind("key.swapOffhand"), getDisplayName()), true);
			}
			return InteractionResult.sidedSuccess(level().isClientSide());
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION)
				|| source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(DamageTypes.GENERIC_KILL)) {
			return super.hurt(source, amount);
		}
		LivingEntity owner = getOwner();
		if (owner != null && owner.isAlive() && !level().isClientSide()) {
			_hurtOwner = owner;
			_hurtPart = getPartType();
			try {
				return owner.hurt(source, amount);
			}
			finally {
				_hurtOwner = null;
				_hurtPart = null;
			}
		}
		return super.hurt(source, amount);
	}

	@ApiStatus.Internal 
	@Nullable 
	public static LivingEntity _hurtOwner;
	@ApiStatus.Internal
	@Nullable 
	public static BodyPartType _hurtPart;

	@Override
	public void tick() {
		super.tick();
		LivingEntity owner = getOwner();
		if (owner != null && getPartType() == BodyPartType.HEAD) {
			setAirSupply(owner.getAirSupply());
		}
		if (level().isClientSide()) return;

		if (owner == null) {
			if (entityData.get(OWNER_UUID).isEmpty() && tickCount > 6000) {
				discard();
				return;
			}
		}
		else if (isAlive()) {
			if (owner.isDeadOrDying()) {
				kill();
				return;
			}
			if (entityData.get(OWNER_ID) != owner.getId()) {
				entityData.set(OWNER_ID, owner.getId());
			}
			if (tickCount % 20 == 0 && !isLinkedTo(owner)) {
				discard();
				return;
			}
			if (isReturning() && distanceToSqr(owner) <= 2.5) {
				reattach();
				return;
			}
		}

		if (isReturning() && _returnStartTick >= 0 && tickCount - _returnStartTick > 40) {
			setReturning(false);
		}

		LivingEntity carrier = getCarrier();
		if (carrier != null) {
			if (!carrier.getOffhandItem().isEmpty() || carrier.isSpectator() || !carrier.isAlive()
					|| !LivingBodyPartsData.hasPart(carrier, BodyPartType.fromArm(carrier.getMainArm().getOpposite()))) {
				stopRiding();
			}
		}
		else if (isCarried()) {
			entityData.set(CARRIED, false);
		}
	}

	private boolean isLinkedTo(LivingEntity owner) {
		BodyPartType type = getPartType();
		LivingBodyPartsData data = LivingBodyPartsData.getExisting(owner);
		if (data == null || data.hasPart(type)) return false;
		UUID linkedUuid = data.parts.get(type).entityUuid;
		if (linkedUuid == null) {
			data.setPartStatus(type, BodyPartStatus.DETACHED, getUUID());
			return true;
		}
		return linkedUuid.equals(getUUID());
	}

	@Override
	protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
		if (isReturning()) return;
		super.checkFallDamage(y, onGround, state, pos);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putByte("PartType", entityData.get(PART_TYPE));
		nbt.putBoolean("Returning", isReturning());
		entityData.get(OWNER_UUID).ifPresent(uuid -> nbt.putUUID("Owner", uuid));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		entityData.set(PART_TYPE, nbt.getByte("PartType"));
		setReturning(nbt.getBoolean("Returning"));
		if (nbt.hasUUID("Owner")) {
			entityData.set(OWNER_UUID, Optional.of(nbt.getUUID("Owner")));
		}
	}


	public static class ReturnToOwnerGoal extends Goal {
		private final SeveredPartEntity _part;
		private final double _speed;
		@Nullable private LivingEntity _owner;

		public ReturnToOwnerGoal(SeveredPartEntity part, double speed) {
			_part = part;
			_speed = speed;
			setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (!_part.isReturning()) return false;
			_owner = _part.getOwner();
			return _owner != null && _owner.isAlive();
		}

		@Override
		public boolean canContinueToUse() {
			return _part.isReturning() && _owner != null && _owner.isAlive();
		}

		@Override
		public void tick() {
			_part.getNavigation().moveTo(_owner, _speed);
		}

		@Override
		public void stop() {
			_part.getNavigation().stop();
			_owner = null;
		}
	}


	@Nullable
	public static SeveredPartEntity getCarriedPart(LivingEntity carrier) {
		for (Entity passenger : carrier.getPassengers()) {
			if (passenger instanceof SeveredPartEntity part && part.isCarried()) return part;
		}
		return null;
	}

	public static boolean releaseOnKey(ServerPlayer player, ServerboundPlayerActionPacket.Action action) {
		boolean drop = action == ServerboundPlayerActionPacket.Action.DROP_ITEM || action == ServerboundPlayerActionPacket.Action.DROP_ALL_ITEMS;
		if (!drop && action != ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND) return false;
		SeveredPartEntity part = getCarriedPart(player);
		if (part == null) return false;

		part.releaseFromCarrier(drop ? player.getLookAngle().scale(1.2) : null);
		player.inventoryMenu.sendAllDataToRemote();
		return true;
	}
}
