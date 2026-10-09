package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters;

import java.util.Optional;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.github.standobyte.jojo.entityattachment.syncheddata.DataParameter;
import com.github.standobyte.jojo.powersystem.standpower.type.SummonedStand.SyncableSummonedStand;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.level.Level;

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
			if (curTransformation.isEmpty()) {
				ScaryMonstersFullSelfTransformEffect transformation = effectType.create(level);
				transformation.withTarget(user);
				power.userStandEffects.addEffect(transformation);
			}
		}
		else {
			curTransformation.ifPresent(ScaryMonstersFullSelfTransformEffect::remove);
		}
	}

	@Override public boolean unsummonCommand() { return true; }
}
