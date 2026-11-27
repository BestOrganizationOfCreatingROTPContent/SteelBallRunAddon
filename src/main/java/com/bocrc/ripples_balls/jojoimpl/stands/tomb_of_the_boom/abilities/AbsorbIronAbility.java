package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.AddonDamageType;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.TotBUtil;
import com.bocrc.ripples_balls.util.AddonUtil;
import com.github.standobyte.jojo.mechanics.JojoDefinitions;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.subsystems.target.ActionTargetAim;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class AbsorbIronAbility extends StandEntityAbility {
    public AbsorbIronAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, AbsorbIronAbility.AbsorbIron::new);
        setButtonHoldPhase(ActionPhase.PERFORM);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        if (power instanceof StandPower standPower) {
            LivingEntity aiming = standPower.getSummonedStandEntity() != null ? standPower.getSummonedStandEntity() : power.getUser();
            ActionTargetAim target = LivingComponentAction.getAim(aiming);
            if (target != null) {
                switch (target.getTarget().getType()) {
                    case ENTITY -> {
                        if (TotBUtil.entityContainsIron(target.getTarget().getEntity())) {
                            return ConditionCheck.POSITIVE;
                        }
                        if (target.getTarget().getEntity() instanceof LivingEntity livingEntity) {
                            if (livingEntity.getHealth() >= livingEntity.getMaxHealth()
                                    && !(livingEntity instanceof Player player && player.getAbilities().invulnerable)) {
                                return AddonUtil.createNegative("target_full_health");
                            }
                            if (!JojoDefinitions.canBleed(livingEntity))
                                return ConditionCheck.createNegative("cant_bleed");
                        }
                    }
                    case BLOCK -> {
                        if (!TotBUtil.blockContainsIron(aiming.level().getBlockState(target.getTarget().getBlockPos())))
                            return ConditionCheck.createNegative("contains_no_iron");
                    }
                    case EMPTY -> { return ConditionCheck.NEGATIVE; }
                }
                return super.checkSpecificConditions(power);
            }
        }
        return ConditionCheck.NEGATIVE;
    }

    public static class AbsorbIron extends EntityActionInstance {
        public AbsorbIron(EntityActionType ability) {
            super(ability);
            standRegensStamina = true;
        }

        @Override
        public void onButtonStopHold() {
            startRecovery();
        }

        @Override
        public boolean canBeCancelledInto(@Nullable EntityActionType cancellingAbility) {
            return true;
        }

        @Override
        public void actionTick() {
            //if (!level().isClientSide()) {
                StandEntity stand = performer instanceof StandEntity s ? s : null;
                if (stand == null) return;
                StandPower standPower = stand.getUserPower();
                if (standPower == null) return;
                ActionTarget aimTarget = LivingComponentAction.getAim(performer).getTarget();
                float staminaGain = 0.0f;
                if (aimTarget.getEntity() != null && ((aimTarget.getEntity() instanceof LivingEntity livingTarget
                        && JojoDefinitions.canBleed(livingTarget)) || TotBUtil.entityContainsIron(aimTarget.getEntity()))/* && curPhaseTick % 3 == 0*/) {
                    staminaGain = 4.5f;
                    DamageSource source = new DamageSource(DamageUtil.type(level(), AddonDamageType.ABSORB), getPerformer(), getPowerUser());
                    aimTarget.getEntity().hurt(source, 2.0f);
                } else if (aimTarget.getBlockPos() != null) {
                    BlockState blockState = level().getBlockState(aimTarget.getBlockPos());
                    if (TotBUtil.blockContainsIron(blockState)) {
                        staminaGain = 2.5f;
                    }
                }
                standPower.addStamina(staminaGain, true);
                if (!level().isClientSide())
                    standPower.addExp(staminaGain / 20 / 5 / 100);
            //}
        }
    }
}
