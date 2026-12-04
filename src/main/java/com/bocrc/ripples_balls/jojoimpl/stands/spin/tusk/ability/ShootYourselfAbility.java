package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.WormholeEntity;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.github.standobyte.jojo.init.ModStatusEffects;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.StandTypePersistentData;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ShootYourselfAbility extends TuskAbility {
    public ShootYourselfAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ShootYourself::new);
        setDefaultPhaseLength(ActionPhase.WINDUP,14);
        setDefaultPhaseLength(ActionPhase.RECOVERY,10);
    }

    @Override
    public int requiredAct() {
        return 1;
    }

    @Override
    public boolean isAbilityAvailable(Power<?> context) {
        return super.isAbilityAvailable(context) && context.getUser().hasEffect(ModStatusEffects.RESOLVE);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (!context.getUser().getData(AddonDataAttachmentTypes.NAILS.get()).hasNailToShoot()) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.no_nails"));
        }
        return super.checkSpecificConditions(context);
    }

    public static class ShootYourself extends EntityActionInstance {
        public ShootYourself(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (!level().isClientSide()) {
                if (getPowerUser().getData(AddonDataAttachmentTypes.NAILS.get()).nailToShoot() == null) return;

                getPowerUser().hurt(getPowerUser().damageSources().generic(), Math.min(4, getPowerUser().getHealth() - 1));

                var standPower = StandPower.get(getPowerUser());
                if (standPower == null || standPower.getPowerType() != AddonStands.TUSK.get()) return;
                StandTypePersistentData standData = standPower.getCurTypeData();
                if (standData != null) {
                    boolean act3 = standData._setSkillUnlocked("act_3", true);
                    boolean wormhole = standData._setSkillUnlocked("create_wormhole", true);
                    if (act3 || wormhole) {
                        standData.syncUnlockedSkills(getPowerUser());
                    }
                }

                BlockHitResult ground = HitResultUtil.clipBlocks(new ClipContext(getPowerUser().position().add(0, 0.5, 0), getPowerUser().position().add(0, -3, 0),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, getPowerUser()), level());
                if (ground.getType() == HitResult.Type.BLOCK) {
                    WormholeEntity.openWormhole(getPowerUser(), ground.getLocation().add(Vec3.atLowerCornerOf(ground.getDirection().getNormal()).scale(0.02)), ground.getDirection());
                }
                ActDataStandEffect actData = ActDataStandEffect.get(StandPower.get(getPowerUser()));
                if (actData != null) {
                    if (ActDataStandEffect.canChangeAct(StandPower.get(getPowerUser()))) {
                        actData.setCurrentAct(2);
                    }
                    actData.resync();
                }
            }
        }
    }
}
