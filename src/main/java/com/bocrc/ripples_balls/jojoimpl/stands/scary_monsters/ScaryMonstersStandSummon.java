package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters;

import java.util.Arrays;
import java.util.Optional;

import javax.annotation.Nullable;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client.ReplacePlayerModelWithDino;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.ScaryMonstersHitboxPart;
import com.bocrc.ripples_balls.network.toServer.ScaryMonstersHitboxSyncPacket;
import com.github.standobyte.jojo.entityattachment.syncheddata.DataParameter;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.SummonedStand.SyncableSummonedStand;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class ScaryMonstersStandSummon extends SyncableSummonedStand {
	public static DataParameter<Boolean> FULL_FORM = DataParameter.defineId(ScaryMonstersStandSummon.class, EntityDataSerializers.BOOLEAN, false);

	@Override
	public void defineSynchedData(Builder builder) {
		super.defineSynchedData(builder);
		FULL_FORM.define(builder);
	}

	@Override
	public void nonEntityStandDataToBuf(RegistryFriendlyByteBuf buf) {
		super.nonEntityStandDataToBuf(buf);
		buf.writeBoolean(isFullForm());
	}

	@Override
	public void nonEntityStandDataFromBuf(RegistryFriendlyByteBuf buf) {
		super.nonEntityStandDataFromBuf(buf);
		FULL_FORM.set(synchedData, buf.readBoolean());
	}

	public boolean isFullForm() {
		return FULL_FORM.get(synchedData);
	}

	public void setFullForm(boolean fullForm) {
		Level level = user.level();
		if (level.isClientSide()) return;

		FULL_FORM.set(synchedData, fullForm);
		var effectType = AddonStandAbilities.EFFECT_SM_SELF_FULL_TRANSFORM.get();
		Optional<ScaryMonstersFullSelfTransformEffect> curTransformation = power.userStandEffects.getEffectOfType(effectType);
		if (fullForm) {
			user.stopRiding();
			if (curTransformation.isEmpty()) {
				ScaryMonstersFullSelfTransformEffect transformation = effectType.create(level);
				transformation.withTarget(user);
				power.userStandEffects.addEffect(transformation);
			}
		}
		else {
			curTransformation.ifPresent(ScaryMonstersFullSelfTransformEffect::remove);
			user.ejectPassengers();
		}
	}

	@Override public boolean unsummonCommand() { return true; }

	@Override
	public <T> void onSyncedDataUpdated(T oldValue, T newValue, EntityDataAccessor<T> dataAccessor) {
		super.onSyncedDataUpdated(oldValue, newValue, dataAccessor);
		if (dataAccessor == FULL_FORM.param && user != null) {
			user.refreshDimensions();
		}
	}


	public float tailYaw;
	public float tailYawO;

	public float getTailYaw(float partialTick) {
		return Mth.lerp(partialTick, tailYawO, tailYaw);
	}

	@Override
	public void tickStand(LivingEntity user, StandPower userStand) {
		super.tickStand(user, userStand);
		tailYawO = tailYaw;
		tailYaw = Mth.clamp(tailYaw * 0.85F - Mth.wrapDegrees(user.yBodyRot - user.yBodyRotO), -70, 70);
	}

	public static final double MAX_CLIENT_PART_OFFSET = 5;
	@Nullable public Vec3[] clientPartOffsets;

	public void setClientPartOffsets(Vec3[] offsets) {
		for (int i = 0; i < offsets.length; i++) {
			if (offsets[i].lengthSqr() > MAX_CLIENT_PART_OFFSET * MAX_CLIENT_PART_OFFSET) {
				offsets[i] = offsets[i].normalize().scale(MAX_CLIENT_PART_OFFSET);
			}
		}
		clientPartOffsets = offsets;
	}

	public void placeHitboxParts(Player user, ScaryMonstersHitboxPart[] parts) {
		Vec3[] offsets = clientPartOffsets;
		if (user.level().isClientSide()) {
			offsets = ReplacePlayerModelWithDino.calcPartOffsets(user, parts);
			if (offsets != null && user.isLocalPlayer()) {
				PacketDistributor.sendToServer(new ScaryMonstersHitboxSyncPacket(Arrays.stream(offsets).map(Vec3::toVector3f).toList()));
			}
		}

		for (int i = 0; i < parts.length; i++) {
			parts[i].placeAt(user.position().add(offsets != null && i < offsets.length ? offsets[i] : Vec3.ZERO));
		}
	}

	public static boolean isInHybridForm(LivingEntity entity) {
		StandPower standPower = StandPower.get(entity);
		return standPower != null && standPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand && !stand.isFullForm();
	}

	public static boolean isInFullForm(LivingEntity entity) {
		StandPower standPower = StandPower.get(entity);
		return standPower != null && standPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand && stand.isFullForm();
	}
}
